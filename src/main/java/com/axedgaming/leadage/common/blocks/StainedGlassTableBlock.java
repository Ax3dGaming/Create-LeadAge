package com.axedgaming.leadage.common.blocks;

import com.axedgaming.leadage.common.blocks.entity.StainedGlassTableBlockEntity;
import com.axedgaming.leadage.common.items.StainedGlassPatternItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class StainedGlassTableBlock extends BaseEntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public StainedGlassTableBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StainedGlassTableBlockEntity(pos, state);
    }

    @Override
    public void onRemove(BlockState oldState, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (oldState.getBlock() != newState.getBlock()) {
            if (level.getBlockEntity(pos) instanceof StainedGlassTableBlockEntity tableBe) {
                tableBe.dropAllContents();
            }
        }
        super.onRemove(oldState, level, pos, newState, isMoving);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof StainedGlassTableBlockEntity tableBe)) {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);

        // 1. Placing or swapping a Stained Glass Pattern
        if (held.getItem() instanceof StainedGlassPatternItem) {
            if (!level.isClientSide) {
                ItemStack previous = tableBe.setPattern(held, player);
                if (!previous.isEmpty()) {
                    if (held.isEmpty()) {
                        player.setItemInHand(hand, previous);
                    } else if (!player.getInventory().add(previous)) {
                        player.drop(previous, false);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // 2. Inserting a glass pane or lead cane (works for both players and Deployers)
        if (StainedGlassTableBlockEntity.isGlassPane(held) || StainedGlassTableBlockEntity.isLeadCane(held)) {
            if (tableBe.hasOutput() || !tableBe.canAcceptIngredient(held)) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide) {
                tableBe.tryInsertIngredient(held, player);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // 3. Empty hand interactions
        if (held.isEmpty()) {
            // Clicking the pattern corner removes the pattern
            if (tableBe.hasPattern() && isClickOnPatternCorner(state, pos, hit)) {
                if (!level.isClientSide) {
                    ItemStack removed = tableBe.setPattern(ItemStack.EMPTY, player);
                    if (!removed.isEmpty()) {
                        player.setItemInHand(hand, removed);
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }

            // Pick up finished stained glass output if present
            if (tableBe.hasOutput()) {
                if (!level.isClientSide) {
                    ItemStack output = tableBe.takeOutput();
                    if (!output.isEmpty()) {
                        player.setItemInHand(hand, output);
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }

            // Finalize craft if 2 glass panes + 2 lead canes are on the table (works for Players & Deployers!)
            if (tableBe.canCraft()) {
                if (!level.isClientSide) {
                    ItemStack crafted = tableBe.tryCraft(player);
                    if (!crafted.isEmpty()) {
                        if (!player.getInventory().add(crafted)) {
                            player.drop(crafted, false);
                        }
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }

            // Shift + empty hand removes the last placed ingredient
            if (player.isShiftKeyDown()) {
                if (!level.isClientSide) {
                    ItemStack removed = tableBe.removeLastIngredient();
                    if (!removed.isEmpty()) {
                        player.setItemInHand(hand, removed);
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        return InteractionResult.PASS;
    }

    /**
     * Checks if the player clicked the pattern corner on top of the table (back-right corner relative to facing).
     */
    public static boolean isClickOnPatternCorner(BlockState state, BlockPos pos, BlockHitResult hit) {
        double localX = hit.getLocation().x - pos.getX();
        double localY = hit.getLocation().y - pos.getY();
        double localZ = hit.getLocation().z - pos.getZ();

        if (localY < 0.85D) {
            return false;
        }

        // Convert to local space relative to facing (NORTH = default)
        Direction facing = state.getValue(FACING);
        double rx = localX;
        double rz = localZ;

        switch (facing) {
            case SOUTH -> {
                rx = 1.0D - localX;
                rz = 1.0D - localZ;
            }
            case EAST -> {
                rx = localZ;
                rz = 1.0D - localX;
            }
            case WEST -> {
                rx = 1.0D - localZ;
                rz = localX;
            }
            default -> {}
        }

        // Right-side pattern zone matching the BER (x in [0.62, 1.0], z in [0.22, 0.78])
        return rx >= 0.62D && rz >= 0.22D && rz <= 0.78D;
    }
}
