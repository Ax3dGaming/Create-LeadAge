package com.axedgaming.leadage.common.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class LeadSoldierEntity extends Zombie {

    private static final EntityDimensions PLAYER_DIMENSIONS =
            EntityDimensions.fixed(0.6F, 1.8F).withEyeHeight(1.62F);

    public LeadSoldierEntity(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        this.setBaby(false);
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        this.setDropChance(EquipmentSlot.CHEST, 0.0F);
        this.refreshDimensions();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.1D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.removeAllGoals(goal -> true);
        this.targetSelector.addGoal(
                1,
                new NearestAttackableTargetGoal<>(
                        this,
                        LivingEntity.class,
                        10,
                        true,
                        false,
                        this::isValidTarget
                )
        );
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return PLAYER_DIMENSIONS;
    }

    @Override
    public void setBaby(boolean baby) {
        super.setBaby(false);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        // Prevent random vanilla zombie armor/weapons
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType reason,
            @Nullable SpawnGroupData spawnData
    ) {
        SpawnGroupData data = super.finalizeSpawn(
                level,
                difficulty,
                reason,
                new Zombie.ZombieGroupData(false, false)
        );
        this.setBaby(false);
        this.setCanBreakDoors(false);
        this.setCanPickUpLoot(false);
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        this.setDropChance(EquipmentSlot.CHEST, 0.0F);
        this.refreshDimensions();
        return data;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (stack.isEmpty() && player.isShiftKeyDown()) {
            ItemStack chest = getItemBySlot(EquipmentSlot.CHEST);
            if (!chest.isEmpty()) {
                if (!level().isClientSide) {
                    setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                    spawnAtLocation(chest);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }

            ItemStack mainHand = getMainHandItem();
            if (!mainHand.isEmpty()) {
                if (!level().isClientSide) {
                    setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                    spawnAtLocation(mainHand);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
        }

        if (stack.getItem() instanceof SwordItem && getMainHandItem().isEmpty()) {
            if (!level().isClientSide) {
                setItemSlot(EquipmentSlot.MAINHAND, stack.copyWithCount(1));
                setDropChance(EquipmentSlot.MAINHAND, 0.0F);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        if (isDyeableTunic(stack) && getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            if (!level().isClientSide) {
                setItemSlot(EquipmentSlot.CHEST, stack.copyWithCount(1));
                setDropChance(EquipmentSlot.CHEST, 0.0F);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        return super.mobInteract(player, hand);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);

        ItemStack mainHand = getMainHandItem();
        if (!mainHand.isEmpty()) {
            setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            spawnAtLocation(mainHand);
        }

        ItemStack chest = getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.isEmpty()) {
            setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            spawnAtLocation(chest);
        }
    }

    private static boolean isDyeableTunic(ItemStack stack) {
        return !stack.isEmpty()
                && stack.is(ItemTags.DYEABLE)
                && stack.getItem() instanceof ArmorItem armor
                && armor.getType() == ArmorItem.Type.CHESTPLATE;
    }

    private boolean isValidTarget(LivingEntity target) {
        if (target == this) return false;
        if (!target.isAlive()) return false;
        if (target instanceof Player) return false;

        boolean hasSword = getMainHandItem().getItem() instanceof SwordItem;
        boolean hasTunic = getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArmorItem;

        // Check LeadSoldierEntity BEFORE Monster (since LeadSoldierEntity extends Zombie -> Monster)
        if (target instanceof LeadSoldierEntity other) {
            if (!hasSword) return false;

            ItemStack a = getItemBySlot(EquipmentSlot.CHEST);
            ItemStack b = other.getItemBySlot(EquipmentSlot.CHEST);

            if (isDyeableTunic(a) && isDyeableTunic(b)) {
                int colorA = DyedItemColor.getOrDefault(a, DyedItemColor.LEATHER_COLOR);
                int colorB = DyedItemColor.getOrDefault(b, DyedItemColor.LEATHER_COLOR);
                return colorA != colorB;
            }
            return false;
        }

        if (hasSword && target instanceof Animal) return true;
        if (hasTunic && target instanceof Monster) return true;

        return false;
    }
}
