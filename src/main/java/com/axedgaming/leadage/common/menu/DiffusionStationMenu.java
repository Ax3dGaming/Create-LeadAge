package com.axedgaming.leadage.common.menu;

import com.axedgaming.leadage.common.ModBlocks;
import com.axedgaming.leadage.common.ModMenus;
import com.axedgaming.leadage.common.blocks.entity.DiffusionStationBlockEntity;
import com.axedgaming.leadage.common.handlers.radio.diffusion.DiffusionVariableRegistry;
import com.axedgaming.leadage.common.utils.SablePositionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;

public class DiffusionStationMenu extends AbstractContainerMenu {

    public static final int STATION_SLOT_START_X = 18;
    public static final int STATION_SLOT_Y = 133;
    public static final int PLAYER_INV_START_X = 4;
    public static final int PLAYER_INV_START_Y = 178;
    public static final int PLAYER_HOTBAR_Y = 236;

    private final DiffusionStationBlockEntity blockEntity;

    public DiffusionStationMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntityFromBuffer(playerInventory, extraData));
    }

    public DiffusionStationMenu(int containerId, Inventory playerInventory, DiffusionStationBlockEntity blockEntity) {
        super(ModMenus.DIFFUSION_STATION.get(), containerId);
        this.blockEntity = blockEntity;

        if (blockEntity != null) {
            for (int i = 0; i < DiffusionStationBlockEntity.SLOT_COUNT; i++) {
                addSlot(new SlotItemHandler(
                        blockEntity.getInventory(),
                        i,
                        STATION_SLOT_START_X + i * 20,
                        STATION_SLOT_Y
                ));
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(
                        playerInventory,
                        col + row * 9 + 9,
                        PLAYER_INV_START_X + col * 18,
                        PLAYER_INV_START_Y + row * 18
                ));
            }
        }

        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(
                    playerInventory,
                    col,
                    PLAYER_INV_START_X + col * 18,
                    PLAYER_HOTBAR_Y
            ));
        }
    }

    private static DiffusionStationBlockEntity getBlockEntityFromBuffer(Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        BlockPos pos = extraData.readBlockPos();
        BlockEntity be = playerInventory.player.level().getBlockEntity(pos);
        return be instanceof DiffusionStationBlockEntity stationBe ? stationBe : null;
    }

    public DiffusionStationBlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public boolean stillValid(Player player) {
        if (blockEntity == null || blockEntity.isRemoved()) {
            return false;
        }
        Level level = blockEntity.getLevel();
        if (level == null || !level.getBlockState(blockEntity.getBlockPos()).is(ModBlocks.DIFFUSION_STATION.get())) {
            return false;
        }
        return SablePositionHelper.isWithinRange(level, blockEntity.getBlockPos(), player.position(), 8.0D);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        result = stack.copy();

        int stationSlots = DiffusionStationBlockEntity.SLOT_COUNT;
        int totalSlots = this.slots.size();

        if (index < stationSlots) {
            if (!moveItemStackTo(stack, stationSlots, totalSlots, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!DiffusionVariableRegistry.isValidItem(stack)) {
                return ItemStack.EMPTY;
            }
            if (!moveItemStackTo(stack, 0, stationSlots, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        return result;
    }
}
