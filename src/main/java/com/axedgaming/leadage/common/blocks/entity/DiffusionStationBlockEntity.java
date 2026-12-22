package com.axedgaming.leadage.common.blocks.entity;

import com.axedgaming.leadage.common.handlers.radio.RadioMessageBus;
import com.axedgaming.leadage.common.handlers.radio.diffusion.DiffusionAction;
import com.axedgaming.leadage.common.handlers.radio.diffusion.DiffusionVariableRegistry;
import com.axedgaming.leadage.common.menu.DiffusionStationMenu;
import com.axedgaming.leadage.common.utils.RadioConstants;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DiffusionStationBlockEntity extends KineticBlockEntity implements MenuProvider {

    public static final int SLOT_COUNT = 4;
    public static final int MAX_ACTIONS = 12;

    private int frequency = RadioConstants.DEFAULT_FREQUENCY;
    private final List<DiffusionAction> actions = new ArrayList<>();
    private int currentActionIndex = 0;
    private int waitTicksRemaining = 0;
    private int sendCooldown = 0;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            notifyUpdate();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return DiffusionVariableRegistry.isValidItem(stack);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };

    private LazyOptional<ItemStackHandler> itemHandler = LazyOptional.of(() -> inventory);

    public DiffusionStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public int getFrequency() {
        return frequency;
    }

    public List<DiffusionAction> getActions() {
        return Collections.unmodifiableList(actions);
    }

    public int getCurrentActionIndex() {
        return currentActionIndex;
    }

    public boolean isRotating() {
        return Math.abs(getSpeed()) > 0.0F && !isOverStressed();
    }

    public void applySettings(int newFrequency, List<DiffusionAction> newActions) {
        this.frequency = RadioConstants.clampFrequency(newFrequency);
        this.actions.clear();

        if (newActions != null) {
            int limit = Math.min(newActions.size(), MAX_ACTIONS);
            for (int i = 0; i < limit; i++) {
                this.actions.add(newActions.get(i).copy());
            }
        }

        this.currentActionIndex = 0;
        this.waitTicksRemaining = 0;
        this.sendCooldown = 0;

        setChanged();
        notifyUpdate();
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null || level.isClientSide) {
            return;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        // Only advance timers and actions while receiving rotational power
        if (!isRotating() || actions.isEmpty()) {
            return;
        }

        if (sendCooldown > 0) {
            sendCooldown--;
            return;
        }

        if (currentActionIndex >= actions.size()) {
            currentActionIndex = 0;
        }

        DiffusionAction current = actions.get(currentActionIndex);

        if (current.getType() == DiffusionAction.Type.WAIT) {
            if (waitTicksRemaining <= 0) {
                waitTicksRemaining = current.getDurationTicks();
            }

            waitTicksRemaining--;

            if (waitTicksRemaining <= 0) {
                advanceAction();

                if (!actions.isEmpty() && actions.get(currentActionIndex).getType() == DiffusionAction.Type.SEND_MESSAGE) {
                    executeSendMessage(serverLevel, actions.get(currentActionIndex));
                    advanceAction();
                    if (!actions.isEmpty() && actions.get(currentActionIndex).getType() == DiffusionAction.Type.SEND_MESSAGE) {
                        sendCooldown = 20;
                    }
                }
            }
        } else if (current.getType() == DiffusionAction.Type.SEND_MESSAGE) {
            executeSendMessage(serverLevel, current);
            advanceAction();
            if (!actions.isEmpty() && actions.get(currentActionIndex).getType() == DiffusionAction.Type.SEND_MESSAGE) {
                sendCooldown = 20;
            }
        }
    }

    private void executeSendMessage(ServerLevel serverLevel, DiffusionAction action) {
        String rawMessage = action.getMessage();
        if (rawMessage != null && !rawMessage.isBlank()) {
            String resolved = DiffusionVariableRegistry.resolveVariables(
                    rawMessage,
                    serverLevel,
                    worldPosition,
                    inventory
            );
            RadioMessageBus.broadcastStationRadioMessage(
                    serverLevel.getServer(),
                    frequency,
                    Component.translatable("block.leadage.diffusion_station").getString(),
                    resolved
            );
        }
    }

    private void advanceAction() {
        if (actions.isEmpty()) {
            currentActionIndex = 0;
            waitTicksRemaining = 0;
            return;
        }
        currentActionIndex = (currentActionIndex + 1) % actions.size();
        waitTicksRemaining = 0;
        setChanged();
        notifyUpdate();
    }

    @Override
    public void destroy() {
        super.destroy();

        if (level != null && !level.isClientSide) {
            for (int i = 0; i < inventory.getSlots(); i++) {
                ItemStack stack = inventory.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
                    inventory.setStackInSlot(i, ItemStack.EMPTY);
                }
            }
        }
    }

    @Override
    protected void write(CompoundTag compound, boolean clientPacket) {
        super.write(compound, clientPacket);
        compound.putInt(RadioConstants.NBT_FREQUENCY, frequency);
        compound.putInt("CurrentActionIndex", currentActionIndex);
        compound.putInt("WaitTicksRemaining", waitTicksRemaining);
        compound.put("Inventory", inventory.serializeNBT());

        ListTag actionList = new ListTag();
        for (DiffusionAction action : actions) {
            actionList.add(action.save());
        }
        compound.put("Actions", actionList);
    }

    @Override
    protected void read(CompoundTag compound, boolean clientPacket) {
        super.read(compound, clientPacket);
        this.frequency = RadioConstants.clampFrequency(
                compound.contains(RadioConstants.NBT_FREQUENCY)
                        ? compound.getInt(RadioConstants.NBT_FREQUENCY)
                        : RadioConstants.DEFAULT_FREQUENCY
        );
        this.currentActionIndex = compound.getInt("CurrentActionIndex");
        this.waitTicksRemaining = compound.getInt("WaitTicksRemaining");

        if (compound.contains("Inventory")) {
            inventory.deserializeNBT(compound.getCompound("Inventory"));
        }

        this.actions.clear();
        if (compound.contains("Actions", Tag.TAG_LIST)) {
            ListTag actionList = compound.getList("Actions", Tag.TAG_COMPOUND);
            int limit = Math.min(actionList.size(), MAX_ACTIONS);
            for (int i = 0; i < limit; i++) {
                this.actions.add(DiffusionAction.load(actionList.getCompound(i)));
            }
        }
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemHandler.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        itemHandler = LazyOptional.of(() -> inventory);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return itemHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.leadage.diffusion_station");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new DiffusionStationMenu(containerId, playerInventory, this);
    }
}
