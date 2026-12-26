package com.majesticwolves.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import javax.annotation.Nullable;

public class DirewolfEntity extends TamableAnimal {
    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(DirewolfEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> MAJESTIC_SLEEPING =
            SynchedEntityData.defineId(DirewolfEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SADDLED =
            SynchedEntityData.defineId(DirewolfEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> WOLF_LEVEL =
            SynchedEntityData.defineId(DirewolfEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WOLF_XP =
            SynchedEntityData.defineId(DirewolfEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> HAS_STORAGE =
            SynchedEntityData.defineId(DirewolfEntity.class, EntityDataSerializers.BOOLEAN);
    private final SimpleContainer storage = new SimpleContainer(9);

    public DirewolfEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        this.setTame(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 70.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.JUMP_STRENGTH, 1.0D);
    }

    @Override protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.1D, 5.0F, 2.0F));
        this.goalSelector.addGoal(5, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VARIANT, 0);
        this.entityData.define(MAJESTIC_SLEEPING, false);
        this.entityData.define(SADDLED, false);
        this.entityData.define(WOLF_LEVEL, 1);
        this.entityData.define(WOLF_XP, 0);
        this.entityData.define(HAS_STORAGE, false);
    }

    public int getVariant() { return this.entityData.get(VARIANT); }
    public void setVariant(int variant) { this.entityData.set(VARIANT, Math.floorMod(variant, 6)); }
    public boolean isMajesticSleeping() { return this.entityData.get(MAJESTIC_SLEEPING); }
    public boolean isSaddled() { return this.entityData.get(SADDLED); }
    public void setSaddled(boolean value) { this.entityData.set(SADDLED, value); }
    public int getWolfLevel() { return this.entityData.get(WOLF_LEVEL); }
    public int getWolfXp() { return this.entityData.get(WOLF_XP); }
    public boolean hasStorage() { return this.entityData.get(HAS_STORAGE); }

    public void addWolfXp(int amount) {
        if (level().isClientSide || amount <= 0 || getWolfLevel() >= 20) return;
        int xp = getWolfXp() + amount;
        int level = getWolfLevel();
        while (level < 20 && xp >= level * 10) {
            xp -= level * 10;
            level++;
            heal(2.0F);
        }
        if (level >= 20) xp = 0;
        this.entityData.set(WOLF_LEVEL, level);
        this.entityData.set(WOLF_XP, xp);
        applyLevelBonuses();
    }

    private void applyLevelBonuses() {
        int level = getWolfLevel();
        if (getAttribute(Attributes.MAX_HEALTH) != null) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(70.0D + (level - 1) * 1.5D);
            setHealth(Math.min(getHealth(), getMaxHealth()));
        }
        if (getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(12.0D + (level - 1) * 0.35D);
        }
    }

    public void setMajesticSleeping(boolean sleeping) {
        this.entityData.set(MAJESTIC_SLEEPING, sleeping);
        if (sleeping) setOrderedToSit(true);
    }

    @Override public void finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, tag);
        if (reason == MobSpawnType.NATURAL) setVariant(this.random.nextInt(6));
        return result;
    }

    @Override public boolean isFood(ItemStack stack) {
        return stack.is(Items.BEEF) || stack.is(Items.COOKED_BEEF)
                || stack.is(Items.PORKCHOP) || stack.is(Items.COOKED_PORKCHOP)
                || stack.is(Items.MUTTON) || stack.is(Items.COOKED_MUTTON)
                || stack.is(Items.CHICKEN) || stack.is(Items.COOKED_CHICKEN)
                || stack.is(Items.RABBIT) || stack.is(Items.COOKED_RABBIT);
    }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isTame() && stack.is(Items.BONE)) {
            if (!level().isClientSide) {
                if (random.nextInt(3) == 0) {
                    tame(player);
                    setOwnerUUID(player.getUUID());
                    setOrderedToSit(false);
                    playSound(SoundEvents.WOLF_AMBIENT, 1.0F, 1.0F);
                } else {
                    playSound(SoundEvents.WOLF_PANT, 1.0F, 1.0F);
                }
                if (!player.getAbilities().instabuild) stack.shrink(1);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isTame() && isOwnedBy(player)) {
            // Meat is breeding food first; it should not be consumed as ordinary healing food.
            if (isFood(stack) && !isBaby() && !isInLove()) {
                if (!level().isClientSide) {
                    setInLove(player);
                    addWolfXp(2);
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (stack.is(Items.CHEST) && !hasStorage()) {
                if (!level().isClientSide) {
                    this.entityData.set(HAS_STORAGE, true);
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                    player.displayClientMessage(Component.literal("Сумка установлена. Пустой рукой нажми ПКМ по волку, чтобы открыть хранилище."), true);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (hasStorage() && stack.isEmpty() && player.isShiftKeyDown()) {
                if (!level().isClientSide && player instanceof ServerPlayer serverPlayer) {
                    NetworkHooks.openScreen(serverPlayer,
                            new SimpleMenuProvider((id, inventory, p) -> ChestMenu.oneRow(id, inventory, storage),
                                    Component.literal("Хранилище великого волка")));
                    serverPlayer.displayClientMessage(Component.literal("Уровень " + getWolfLevel() + " · Опыт " + getWolfXp() + "/" + (getWolfLevel() * 10)), true);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (stack.isEdible() && getHealth() < getMaxHealth()) {
                if (!level().isClientSide) {
                    float healAmount = Math.max(2.0F, stack.getFoodProperties(this).getNutrition() * 1.5F);
                    heal(healAmount);
                    addWolfXp(2);
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (stack.is(Items.SADDLE) && !isSaddled()) {
                if (!level().isClientSide) {
                    setSaddled(true);
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (isSaddled() && !player.isShiftKeyDown() && !isBaby()) {
                if (!level().isClientSide) {
                    setOrderedToSit(false);
                    player.startRiding(this);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (stack.isEmpty() && player.isShiftKeyDown() && !hasStorage()) {
                if (!level().isClientSide) {
                    if (isMajesticSleeping()) {
                        setMajesticSleeping(false);
                        setOrderedToSit(false);
                    } else if (isOrderedToSit()) {
                        setMajesticSleeping(true);
                    } else {
                        setOrderedToSit(true);
                    }
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", getVariant());
        tag.putBoolean("Saddled", isSaddled());
        tag.putInt("MajesticLevel", getWolfLevel());
        tag.putInt("MajesticXp", getWolfXp());
        tag.putBoolean("MajesticSleeping", isMajesticSleeping());
        tag.putBoolean("HasStorage", hasStorage());
        ContainerHelper.saveAllItems(tag, storage.getItems());
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setVariant(tag.getInt("Variant"));
        setSaddled(tag.getBoolean("Saddled"));
        this.entityData.set(HAS_STORAGE, tag.getBoolean("HasStorage"));
        ContainerHelper.loadAllItems(tag, storage.getItems());
        this.entityData.set(WOLF_LEVEL, net.minecraft.util.Mth.clamp(tag.getInt("MajesticLevel"), 1, 20));
        this.entityData.set(WOLF_XP, Math.max(0, tag.getInt("MajesticXp")));
        applyLevelBonuses();
        setMajesticSleeping(tag.getBoolean("MajesticSleeping"));
    }

    @Override public void travel(Vec3 travelVector) {
        if (isAlive() && isVehicle() && getControllingPassenger() instanceof Player rider && isTame() && isSaddled()) {
            setYRot(rider.getYRot());
            yRotO = getYRot();
            setXRot(rider.getXRot() * 0.5F);
            setRot(getYRot(), getXRot());
            yBodyRot = getYRot();
            yHeadRot = getYRot();
            float forward = rider.zza;
            float strafe = rider.xxa * 0.5F;
            if (forward < 0) forward *= 0.25F;
            float speed = (float)getAttributeValue(Attributes.MOVEMENT_SPEED);
            setSpeed(speed);
            super.travel(new Vec3(strafe, travelVector.y, forward));
            return;
        }
        super.travel(travelVector);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !level().isClientSide && isTame()) addWolfXp(1);
        return hit;
    }

    @Nullable @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        DirewolfEntity baby = com.majesticwolves.registry.ModEntities.DIREWOLF.get().create(level);
        if (baby != null) baby.setVariant(random.nextInt(6));
        return baby;
    }

    @Override public boolean canBeLeashed(Player player) { return isTame() && super.canBeLeashed(player); }
    @Nullable @Override public LivingEntity getControllingPassenger() {
        return getPassengers().isEmpty() ? null : (LivingEntity) getPassengers().get(0);
    }
    @Override protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty() && passenger instanceof Player;
    }
    @Override public double getPassengersRidingOffset() { return 1.85D; }

    @Override public void tick() {
        super.tick();
        if (!level().isClientSide && isTame() && tickCount % 1200 == 0 && getWolfLevel() < 20) {
            // A small passive bond bonus rewards keeping a tamed direwolf.
            addWolfXp(1);
        }
    }
}
