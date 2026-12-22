package com.axedgaming.leadage.common.menu;

import com.axedgaming.leadage.common.ModBlocks;
import com.axedgaming.leadage.common.ModMenus;
import com.axedgaming.leadage.common.blocks.entity.DiffusionStationBlockEntity;
import com.axedgaming.leadage.common.handlers.radio.diffusion.DiffusionVariableRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

public class DiffusionStationMenu extends AbstractContainerMenu {

    public static final int STATION_SLOT_START_X = 14;
    public static final int STATION_SLOT_START_Y = 158;
    public static final int PLAYER_INV_START_X = 74;
    public static final int PLAYER_INV_START_Y = 152;
    public static final int PLAYER_HOTBAR_Y = 210;

    private final DiffusionStationBlockEntity blockEntity;
    private final ContainerLevelAccess levelAccess;

    public DiffusionStationMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntityFromBuffer(playerInventory, extraData));
    }

    public DiffusionStationMenu(int containerId, Inventory playerInventory, DiffusionStationBlockEntity blockEntity) {
        super(ModMenus.DIFFUSION_STATION.get(), containerId);
        this.blockEntity = blockEntity;
        this.levelAccess = blockEntity != null && blockEntity.getLevel() != null
                ? ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                : ContainerLevelAccess.NULL;

        // 4 Diffusion Station item slots (2x2 grid)
        if (blockEntity != null) {
            for (int i = 0; i < DiffusionStationBlockEntity.SLOT_COUNT; i++) {
                int col = i % 2;
                int row = i / 2;
                addSlot(new SlotItemHandler(
                        blockEntity.getInventory(),
                        i,
                        STATION_SLOT_START_X + col * 18,
                        STATION_SLOT_START_Y + row * 18
                ) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return DiffusionVariableRegistry.isValidItem(stack);
                    }
                });
            }
        }

        // Player inventory (3 rows x 9)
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

        // Player hotbar (1 row x 9)
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(
                    playerInventory,
                    col,
                    PLAYER_INV_START_X + col * 18,
                    PLAYER_HOTBAR_Y
            ));
        }
    }

    private static DiffusionStationBlockEntity getBlockEntityFromBuffer(Inventory playerInventory, FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        BlockEntity be = playerInventory.player.level().getBlockEntity(pos);
        return be instanceof DiffusionStationBlockEntity station ? station : null;
    }

    public DiffusionStationBlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(levelAccess, player, ModBlocks.DIFFUSION_STATION.get());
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
