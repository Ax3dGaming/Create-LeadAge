package com.axedgaming.leadage.common.blocks.entity;

import com.axedgaming.leadage.common.ModBlockEntities;
import com.axedgaming.leadage.common.ModItems;
import com.axedgaming.leadage.common.ModRecipes;
import com.axedgaming.leadage.common.handlers.SaturnismHandler;
import com.axedgaming.leadage.common.items.StainedGlassPatternItem;
import com.axedgaming.leadage.common.recipe.StainedGlassAssemblyRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class StainedGlassTableBlockEntity extends BlockEntity {

    public static final int INGREDIENT_SLOTS = 4;
    public static final int REQUIRED_GLASS_PANES = 2;
    public static final int REQUIRED_LEAD_CANES = 2;

    private final ItemStackHandler ingredients = new ItemStackHandler(INGREDIENT_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            sync();
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };

    private ItemStack patternStack = ItemStack.EMPTY;
    private ItemStack outputStack = ItemStack.EMPTY;

    /**
     * Automation handler (Mechanical Arm, Hopper, Funnel, Chute):
     * - Slots 0..3: insert-only for glass panes (max 2) and lead canes (max 2)
     * - Slot 4: extract-only for the finished stained glass output
     */
    private final IItemHandler automationHandler = new IItemHandler() {
        @Override
        public int getSlots() {
            return INGREDIENT_SLOTS + 1;
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            if (slot == INGREDIENT_SLOTS) {
                return outputStack;
            }
            return ingredients.getStackInSlot(slot);
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            if (slot < 0 || slot >= INGREDIENT_SLOTS || stack.isEmpty() || !outputStack.isEmpty()) {
                return stack;
            }
            if (!ingredients.getStackInSlot(slot).isEmpty()) {
                return stack;
            }
            if (!canAcceptIngredient(stack)) {
                return stack;
            }

            if (!simulate) {
                ItemStack single = stack.copy();
                single.setCount(1);
                ingredients.setStackInSlot(slot, single);
            }

            ItemStack remainder = stack.copy();
            remainder.shrink(1);
            return remainder;
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != INGREDIENT_SLOTS || outputStack.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }

            int toExtract = Math.min(amount, outputStack.getCount());
            ItemStack extracted = outputStack.copy();
            extracted.setCount(toExtract);

            if (!simulate) {
                outputStack.shrink(toExtract);
                if (outputStack.isEmpty()) {
                    outputStack = ItemStack.EMPTY;
                }
                sync();
            }

            return extracted;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot >= 0 && slot < INGREDIENT_SLOTS && outputStack.isEmpty() && canAcceptIngredient(stack);
        }
    };

    private LazyOptional<IItemHandler> itemHandler = LazyOptional.of(() -> automationHandler);

    public StainedGlassTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STAINED_GLASS_TABLE_BE.get(), pos, state);
    }

    public static boolean isGlassPane(ItemStack stack) {
        return !stack.isEmpty() && stack.is(Tags.Items.GLASS_PANES);
    }

    public static boolean isLeadCane(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModItems.LEAD_CANE.get());
    }

    public int countGlassPanes() {
        int count = 0;
        for (int i = 0; i < INGREDIENT_SLOTS; i++) {
            if (isGlassPane(ingredients.getStackInSlot(i))) {
                count++;
            }
        }
        return count;
    }

    public int countLeadCanes() {
        int count = 0;
        for (int i = 0; i < INGREDIENT_SLOTS; i++) {
            if (isLeadCane(ingredients.getStackInSlot(i))) {
                count++;
            }
        }
        return count;
    }

    public boolean canAcceptIngredient(ItemStack stack) {
        if (isGlassPane(stack)) {
            return countGlassPanes() < REQUIRED_GLASS_PANES;
        }
        if (isLeadCane(stack)) {
            return countLeadCanes() < REQUIRED_LEAD_CANES;
        }
        return false;
    }

    public boolean tryInsertIngredient(ItemStack stack, @Nullable Player player) {
        if (!outputStack.isEmpty() || !canAcceptIngredient(stack)) {
            return false;
        }

        for (int i = 0; i < INGREDIENT_SLOTS; i++) {
            if (ingredients.getStackInSlot(i).isEmpty()) {
                ItemStack single = stack.copy();
                single.setCount(1);
                ingredients.setStackInSlot(i, single);

                if (player == null || !player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                if (level != null) {
                    level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7F, 1.1F);
                }
                return true;
            }
        }
        return false;
    }

    public ItemStack removeLastIngredient() {
        for (int i = INGREDIENT_SLOTS - 1; i >= 0; i--) {
            ItemStack stack = ingredients.getStackInSlot(i);
            if (!stack.isEmpty()) {
                ingredients.setStackInSlot(i, ItemStack.EMPTY);
                if (level != null) {
                    level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.7F, 1.0F);
                }
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public ItemStack getIngredient(int slot) {
        return ingredients.getStackInSlot(slot);
    }

    public ItemStack getPatternStack() {
        return patternStack;
    }

    public boolean hasPattern() {
        return !patternStack.isEmpty();
    }

    public ItemStack setPattern(ItemStack newPattern, @Nullable Player player) {
        ItemStack previous = this.patternStack;

        if (!newPattern.isEmpty() && newPattern.getItem() instanceof StainedGlassPatternItem) {
            ItemStack single = newPattern.copy();
            single.setCount(1);
            this.patternStack = single;

            if (player == null || !player.getAbilities().instabuild) {
                newPattern.shrink(1);
            }
        } else {
            this.patternStack = ItemStack.EMPTY;
        }

        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.8F, 1.0F);
        }

        sync();
        return previous;
    }

    public ItemStack getOutputStack() {
        return outputStack;
    }

    public boolean hasOutput() {
        return !outputStack.isEmpty();
    }

    public ItemStack takeOutput() {
        ItemStack result = this.outputStack;
        this.outputStack = ItemStack.EMPTY;
        if (!result.isEmpty()) {
            sync();
        }
        return result;
    }

    private SimpleContainer buildRecipeContainer() {
        SimpleContainer container = new SimpleContainer(INGREDIENT_SLOTS + 1);
        for (int i = 0; i < INGREDIENT_SLOTS; i++) {
            container.setItem(i, ingredients.getStackInSlot(i));
        }
        container.setItem(INGREDIENT_SLOTS, patternStack);
        return container;
    }

    public Optional<StainedGlassAssemblyRecipe> findMatchingRecipe() {
        if (level == null) {
            return Optional.empty();
        }
        return level.getRecipeManager().getRecipeFor(
                ModRecipes.STAINED_GLASS_ASSEMBLY_TYPE.get(),
                buildRecipeContainer(),
                level
        );
    }

    public boolean canCraft() {
        return outputStack.isEmpty() && findMatchingRecipe().isPresent();
    }

    /**
     * Finalizes the stained glass craft using the matching datapack recipe.
     * - For real players: returns the crafted item directly.
     * - For FakePlayers (Create Deployer): stores the item in the output slot so a Mechanical Arm or Funnel can extract it.
     */
    public ItemStack tryCraft(@Nullable Player player) {
        if (!outputStack.isEmpty() || level == null) {
            return ItemStack.EMPTY;
        }

        SimpleContainer container = buildRecipeContainer();
        Optional<StainedGlassAssemblyRecipe> match = level.getRecipeManager().getRecipeFor(
                ModRecipes.STAINED_GLASS_ASSEMBLY_TYPE.get(),
                container,
                level
        );

        if (match.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack result = match.get().assemble(container, level.registryAccess());

        for (int i = 0; i < INGREDIENT_SLOTS; i++) {
            ingredients.setStackInSlot(i, ItemStack.EMPTY);
        }

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, worldPosition, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.9F, 1.15F);
            serverLevel.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    worldPosition.getX() + 0.5D,
                    worldPosition.getY() + 1.05D,
                    worldPosition.getZ() + 0.5D,
                    6,
                    0.25D, 0.1D, 0.25D,
                    0.02D
            );
        }

        if (player == null || player instanceof FakePlayer) {
            this.outputStack = result;
            sync();
            return ItemStack.EMPTY;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            SaturnismHandler.onStainedGlassTableCraft(serverPlayer);
        }

        sync();
        return result;
    }

    public void dropAllContents() {
        if (level == null || level.isClientSide) {
            return;
        }

        for (int i = 0; i < INGREDIENT_SLOTS; i++) {
            ItemStack stack = ingredients.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
                ingredients.setStackInSlot(i, ItemStack.EMPTY);
            }
        }

        if (!patternStack.isEmpty()) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), patternStack);
            patternStack = ItemStack.EMPTY;
        }

        if (!outputStack.isEmpty()) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), outputStack);
            outputStack = ItemStack.EMPTY;
        }
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 3);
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
        itemHandler = LazyOptional.of(() -> automationHandler);
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return itemHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Ingredients")) {
            ingredients.deserializeNBT(tag.getCompound("Ingredients"));
        }
        this.patternStack = tag.contains("Pattern") ? ItemStack.of(tag.getCompound("Pattern")) : ItemStack.EMPTY;
        this.outputStack = tag.contains("Output") ? ItemStack.of(tag.getCompound("Output")) : ItemStack.EMPTY;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Ingredients", ingredients.serializeNBT());
        if (!patternStack.isEmpty()) {
            tag.put("Pattern", patternStack.save(new CompoundTag()));
        }
        if (!outputStack.isEmpty()) {
            tag.put("Output", outputStack.save(new CompoundTag()));
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
