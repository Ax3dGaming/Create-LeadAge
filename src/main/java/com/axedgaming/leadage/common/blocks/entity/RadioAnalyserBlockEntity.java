package com.axedgaming.leadage.common.blocks.entity;

import com.axedgaming.leadage.common.blocks.radio.RadioAnalyserBlock;
import com.axedgaming.leadage.common.handlers.radio.RadioWorldRegistry;
import com.axedgaming.leadage.common.items.TicketItem;
import com.axedgaming.leadage.common.utils.RadioConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public class RadioAnalyserBlockEntity extends BlockEntity {

    private int frequency = RadioConstants.DEFAULT_FREQUENCY;
    private int pulseTicks = 0;
    private boolean allFormatting = true;
    private boolean allContent = true;

    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide) {
                BlockState state = getBlockState();
                level.sendBlockUpdated(worldPosition, state, state, 3);
            }
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof TicketItem;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };

    public RadioAnalyserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ItemStack getStoredTicket() {
        return inventory.getStackInSlot(0);
    }

    public boolean hasTicket() {
        return !inventory.getStackInSlot(0).isEmpty();
    }

    public ItemStack tryInsertTicket(ItemStack stack, @Nullable Player player) {
        if (stack.isEmpty() || !(stack.getItem() instanceof TicketItem)) {
            return stack;
        }

        ItemStack current = inventory.getStackInSlot(0);
        if (!current.isEmpty()) {
            return stack;
        }

        ItemStack toInsert = stack.copyWithCount(1);
        inventory.setStackInSlot(0, toInsert);

        if (player != null && player.getAbilities().instabuild) {
            return stack;
        }

        ItemStack remainder = stack.copy();
        remainder.shrink(1);
        return remainder;
    }

    public ItemStack removeTicket() {
        ItemStack current = inventory.getStackInSlot(0);
        if (current.isEmpty()) {
            return ItemStack.EMPTY;
        }

        inventory.setStackInSlot(0, ItemStack.EMPTY);
        return current;
    }

    public boolean isAllFormatting() {
        return allFormatting;
    }

    public boolean isAllContent() {
        return allContent;
    }

    public void setMatchingOptions(boolean allFormatting, boolean allContent) {
        this.allFormatting = allFormatting;
        this.allContent = allContent;
        setChanged();

        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 3);
        }
    }

    public int getFrequency() {
        return frequency;
    }

    public void setFrequency(int frequency) {
        int clamped = RadioConstants.clampFrequency(frequency);
        this.frequency = clamped;
        setChanged();

        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 3);
        }
    }

    public void triggerPulse() {
        if (level == null || level.isClientSide) {
            return;
        }

        pulseTicks = RadioConstants.ANALYSER_PULSE_TICKS;

        BlockState state = getBlockState();
        if (state.hasProperty(RadioAnalyserBlock.POWERED) && !state.getValue(RadioAnalyserBlock.POWERED)) {
            level.setBlock(worldPosition, state.setValue(RadioAnalyserBlock.POWERED, true), 3);
        } else {
            level.sendBlockUpdated(worldPosition, state, state, 3);
        }

        level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        setChanged();
    }

    public void onRadioMessageReceived(String incomingMessage) {
        if (level == null || level.isClientSide) {
            return;
        }

        if (matchesTicketMessage(incomingMessage)) {
            triggerPulse();
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RadioAnalyserBlockEntity be) {
        if (level.isClientSide || be.pulseTicks <= 0) {
            return;
        }

        be.pulseTicks--;

        if (be.pulseTicks == 0) {
            BlockState currentState = be.getBlockState();
            if (currentState.hasProperty(RadioAnalyserBlock.POWERED)
                    && currentState.getValue(RadioAnalyserBlock.POWERED)) {
                level.setBlock(pos, currentState.setValue(RadioAnalyserBlock.POWERED, false), 3);
                level.updateNeighborsAt(pos, currentState.getBlock());
            } else {
                level.sendBlockUpdated(pos, currentState, currentState, 3);
            }
            be.setChanged();
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel serverLevel) {
            RadioWorldRegistry.addAnalyser(serverLevel, this);
        }
    }

    @Override
    public void setRemoved() {
        if (this.level instanceof ServerLevel serverLevel) {
            RadioWorldRegistry.removeAnalyser(serverLevel, this);
        }
        super.setRemoved();
    }

    @Override
    public void onChunkUnloaded() {
        if (this.level instanceof ServerLevel serverLevel) {
            RadioWorldRegistry.removeAnalyser(serverLevel, this);
        }
        super.onChunkUnloaded();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.frequency = tag.contains(RadioConstants.NBT_FREQUENCY)
                ? RadioConstants.clampFrequency(tag.getInt(RadioConstants.NBT_FREQUENCY))
                : RadioConstants.DEFAULT_FREQUENCY;
        this.pulseTicks = tag.getInt(RadioConstants.NBT_PULSE_TICKS);
        this.allFormatting = !tag.contains(RadioConstants.NBT_ALL_FORMATTING) || tag.getBoolean(RadioConstants.NBT_ALL_FORMATTING);
        this.allContent = !tag.contains(RadioConstants.NBT_ALL_CONTENT) || tag.getBoolean(RadioConstants.NBT_ALL_CONTENT);

        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(RadioConstants.NBT_FREQUENCY, frequency);
        tag.putInt(RadioConstants.NBT_PULSE_TICKS, pulseTicks);
        tag.putBoolean(RadioConstants.NBT_ALL_FORMATTING, allFormatting);
        tag.putBoolean(RadioConstants.NBT_ALL_CONTENT, allContent);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public String getTicketMessage() {
        ItemStack stack = inventory.getStackInSlot(0);
        if (stack.isEmpty() || !(stack.getItem() instanceof TicketItem)) {
            return "";
        }
        return TicketItem.getMessage(stack);
    }

    public boolean matchesTicketMessage(String incomingMessage) {
        String expected = getTicketMessage();
        if (expected == null || expected.trim().isEmpty()) {
            return false;
        }

        String received = incomingMessage == null ? "" : incomingMessage;

        expected = expected.trim();
        received = received.trim();

        if (allFormatting) {
            expected = expected.toLowerCase(Locale.ROOT);
            received = received.toLowerCase(Locale.ROOT);
        }

        if (allContent) {
            return received.contains(expected);
        }

        return expected.equals(received);
    }
}
