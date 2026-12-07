package com.madness.entity.custom;

import com.madness.entity.ModEntities;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class MadmanEntity extends HostileEntity {

    private static final TrackedData<Integer> EMERGENCE_TICKS = DataTracker.registerData(
        MadmanEntity.class,
        TrackedDataHandlerRegistry.INTEGER
    );
    private static final TrackedData<Integer> SLAM_TICKS = DataTracker.registerData(
        MadmanEntity.class,
        TrackedDataHandlerRegistry.INTEGER
    );
    private static final TrackedData<Integer> ATTACK_TICKS = DataTracker.registerData(
        MadmanEntity.class,
        TrackedDataHandlerRegistry.INTEGER
    );
    private static final TrackedData<Boolean> ENRAGED = DataTracker.registerData(
        MadmanEntity.class,
        TrackedDataHandlerRegistry.BOOLEAN
    );
    private static final TrackedData<Boolean> SHIELDED = DataTracker.registerData(
        MadmanEntity.class,
        TrackedDataHandlerRegistry.BOOLEAN
    );
    private static final TrackedData<Integer> STAGGER_TICKS = DataTracker.registerData(
        MadmanEntity.class,
        TrackedDataHandlerRegistry.INTEGER
    );
    private static final TrackedData<Integer> PULL_TICKS = DataTracker.registerData(
        MadmanEntity.class,
        TrackedDataHandlerRegistry.INTEGER
    );

    private final List<UUID> summonedMinions = new ArrayList<>();
    private boolean lastHitCharged;

    private final ServerBossBar bossBar = (ServerBossBar) new ServerBossBar(
        this.getDisplayName(),
        BossBar.Color.PURPLE,
        BossBar.Style.NOTCHED_10
    ).setThickenFog(false);

    public MadmanEntity(
        EntityType<? extends HostileEntity> entityType,
        World world
    ) {
        super(entityType, world);
        this.experiencePoints = 150;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 250.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 12.0)
            .add(EntityAttributes.GENERIC_ARMOR, 6.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.85)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(EMERGENCE_TICKS, 0);
        builder.add(SLAM_TICKS, 0);
        builder.add(ATTACK_TICKS, 0);
        builder.add(ENRAGED, false);
        builder.add(SHIELDED, false);
        builder.add(STAGGER_TICKS, 0);
        builder.add(PULL_TICKS, 0);
    }

    public int getEmergenceTicks() {
        return this.dataTracker.get(EMERGENCE_TICKS);
    }

    public void setEmergenceTicks(int ticks) {
        this.dataTracker.set(EMERGENCE_TICKS, ticks);
    }

    public void beginEmergence() {
        this.setEmergenceTicks(35);
    }

    public int getSlamTicks() {
        return this.dataTracker.get(SLAM_TICKS);
    }

    public void setSlamTicks(int ticks) {
        this.dataTracker.set(SLAM_TICKS, ticks);
    }

    public int getAttackTicks() {
        return this.dataTracker.get(ATTACK_TICKS);
    }

    public void setAttackTicks(int ticks) {
        this.dataTracker.set(ATTACK_TICKS, ticks);
    }

    public boolean isEnraged() {
        return this.dataTracker.get(ENRAGED);
    }

    public void setEnraged(boolean enraged) {
        this.dataTracker.set(ENRAGED, enraged);
    }

    public boolean isShielded() {
        return this.dataTracker.get(SHIELDED);
    }

    public void setShielded(boolean shielded) {
        this.dataTracker.set(SHIELDED, shielded);
    }

    public int getStaggerTicks() {
        return this.dataTracker.get(STAGGER_TICKS);
    }

    public void setStaggerTicks(int ticks) {
        this.dataTracker.set(STAGGER_TICKS, ticks);
    }

    public int getPullTicks() {
        return this.dataTracker.get(PULL_TICKS);
    }

    public void setPullTicks(int ticks) {
        this.dataTracker.set(PULL_TICKS, ticks);
    }

    public void enterStagger() {
        this.setSlamTicks(0);
        this.setPullTicks(0);
        this.setStaggerTicks(40);
        this.getNavigation().stop();
        this.playSound(SoundEvents.BLOCK_ANVIL_LAND, 1.3f, 0.65f);
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(
                ParticleTypes.CRIT,
                this.getX(),
                this.getEyeY(),
                this.getZ(),
                24,
                0.8,
                0.6,
                0.8,
                0.2
            );
            serverWorld.spawnParticles(
                MadEyeEntity.GOLD_DUST,
                this.getX(),
                this.getBodyY(0.6),
                this.getZ(),
                20,
                0.9,
                0.5,
                0.9,
                0.08
            );
        }
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new GroundSlamGoal(this));
        this.goalSelector.add(2, new GravityPullGoal(this));
        this.goalSelector.add(3, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.add(4, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(5, new LookAtEntityGoal(this, PlayerEntity.class, 24.0f));
        this.goalSelector.add(6, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean handleFallDamage(
        float fallDistance,
        float damageMultiplier,
        DamageSource damageSource
    ) {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (this.getEmergenceTicks() > 0 && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean handleAttack(Entity attacker) {
        this.lastHitCharged = attacker instanceof PlayerEntity p
            && p.getAttackCooldownProgress(0.5f) >= 0.9f;
        return super.handleAttack(attacker);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean bypasses = source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
        float adjusted = amount;

        if (!bypasses && this.isShielded()) {
            adjusted *= 0.5f;
            if (!this.getWorld().isClient) {
                this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 0.9f, 0.65f);
            }
        }

        if (!bypasses && this.getStaggerTicks() > 0) {
            adjusted *= 1.5f;
            if (this.getWorld() instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(
                    ParticleTypes.CRIT,
                    this.getX(),
                    this.getBodyY(0.6),
                    this.getZ(),
                    10,
                    0.5,
                    0.5,
                    0.5,
                    0.15
                );
            }
        }

        boolean wasWindingSlam = this.getSlamTicks() > 8 && this.getSlamTicks() <= 26;
        boolean charged = this.lastHitCharged;
        this.lastHitCharged = false;

        boolean hit = super.damage(source, adjusted);
        if (hit && !this.getWorld().isClient && wasWindingSlam && charged) {
            this.enterStagger();
        }
        return hit;
    }

    @Override
    public void setCustomName(Text name) {
        super.setCustomName(name);
        this.bossBar.setName(this.getDisplayName());
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    protected void mobTick() {
        super.mobTick();

        int emerge = this.getEmergenceTicks();
        if (emerge > 0) {
            this.setVelocity(0.0, Math.min(0.0, this.getVelocity().y), 0.0);
            this.setEmergenceTicks(emerge - 1);
            if (this.getWorld() instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(
                    MadEyeEntity.GOLD_DUST,
                    this.getX(),
                    this.getY() + (35 - emerge) * 0.14,
                    this.getZ(),
                    10,
                    1.1,
                    0.5,
                    1.1,
                    0.05
                );
                serverWorld.spawnParticles(
                    MadEyeEntity.VOID_DUST,
                    this.getX(),
                    this.getY() + 1.5,
                    this.getZ(),
                    8,
                    1.3,
                    1.8,
                    1.3,
                    0.05
                );
                if (emerge == 1) {
                    this.playSound(SoundEvents.ENTITY_WARDEN_ROAR, 1.4f, 0.7f);
                }
            }
        }

        int stagger = this.getStaggerTicks();
        if (stagger > 0) {
            this.setVelocity(0.0, Math.min(0.0, this.getVelocity().y), 0.0);
            this.getNavigation().stop();
            this.setStaggerTicks(stagger - 1);
        }

        int pull = this.getPullTicks();
        if (pull > 0) {
            this.setPullTicks(pull - 1);
        }

        int atk = this.getAttackTicks();
        if (atk > 0) {
            this.setAttackTicks(atk - 1);
        }

        // Phase 2 Enrage at <= 50% HP
        if (!this.isEnraged() && this.getHealth() <= this.getMaxHealth() * 0.5f && this.isAlive()) {
            this.triggerEnrage();
        }

        // Phase 2 Minion Shield tracking + golden tether beams
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            this.updateMinionShield(serverWorld);
        }

        this.bossBar.setPercent(this.getHealth() / this.getMaxHealth());
    }

    private void updateMinionShield(ServerWorld serverWorld) {
        if (this.summonedMinions.isEmpty()) {
            if (this.isShielded()) {
                this.setShielded(false);
            }
            return;
        }

        Iterator<UUID> it = this.summonedMinions.iterator();
        List<MadEyeEntity> aliveMinions = new ArrayList<>();
        while (it.hasNext()) {
            UUID id = it.next();
            Entity entity = serverWorld.getEntity(id);
            if (entity instanceof MadEyeEntity eye && eye.isAlive() && !eye.isHallucination()) {
                aliveMinions.add(eye);
            } else {
                it.remove();
            }
        }

        boolean shielded = !aliveMinions.isEmpty();
        if (this.isShielded() != shielded) {
            this.setShielded(shielded);
        }

        if (shielded && this.age % 4 == 0) {
            Vec3d bossCenter = new Vec3d(this.getX(), this.getBodyY(0.6), this.getZ());
            for (MadEyeEntity eye : aliveMinions) {
                Vec3d start = new Vec3d(eye.getX(), eye.getEyeY(), eye.getZ());
                Vec3d delta = bossCenter.subtract(start);
                int steps = Math.max(4, Math.min(14, (int) (delta.length() * 1.5)));
                for (int i = 0; i <= steps; i++) {
                    Vec3d p = start.add(delta.multiply((double) i / steps));
                    serverWorld.spawnParticles(
                        MadEyeEntity.GOLD_DUST,
                        p.x,
                        p.y,
                        p.z,
                        1,
                        0.02,
                        0.02,
                        0.02,
                        0.0
                    );
                }
            }
        }
    }

    private void triggerEnrage() {
        this.setEnraged(true);
        this.applyEnragedBuffs();

        if (this.getWorld() instanceof ServerWorld serverWorld) {
            this.playSound(SoundEvents.ENTITY_WITHER_SPAWN, 1.2f, 0.75f);
            serverWorld.spawnParticles(
                MadEyeEntity.GOLD_DUST,
                this.getX(),
                this.getY() + 2.4,
                this.getZ(),
                45,
                1.5,
                1.5,
                1.5,
                0.15
            );
            serverWorld.spawnParticles(
                MadEyeEntity.VOID_DUST,
                this.getX(),
                this.getY() + 2.4,
                this.getZ(),
                45,
                1.5,
                1.5,
                1.5,
                0.15
            );

            // Summon 2 Mad Eye minions flanking the boss and bind shield to them
            this.summonedMinions.clear();
            for (int side : new int[]{-1, 1}) {
                MadEyeEntity minion = ModEntities.MADEYE.create(serverWorld);
                if (minion != null) {
                    minion.refreshPositionAndAngles(
                        this.getX() + side * 3.0,
                        this.getY() + 2.5,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 2.0,
                        this.getYaw(),
                        0.0f
                    );
                    if (this.getTarget() != null) {
                        minion.setTarget(this.getTarget());
                    }
                    serverWorld.spawnEntity(minion);
                    this.summonedMinions.add(minion.getUuid());
                }
            }
            this.setShielded(!this.summonedMinions.isEmpty());
        }
    }

    private void applyEnragedBuffs() {
        this.bossBar.setColor(BossBar.Color.YELLOW);
        this.bossBar.setDarkenSky(true);
        if (!this.hasCustomName()) {
            this.bossBar.setName(Text.translatable("entity.madness.mad_man.enraged"));
        }
        EntityAttributeInstance speed = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (speed != null) {
            speed.setBaseValue(0.33);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            if (this.isShielded() && this.age % 2 == 0) {
                double angle = this.age * 0.25;
                this.getWorld().addParticle(
                    MadEyeEntity.GOLD_DUST,
                    this.getX() + Math.cos(angle) * 1.8,
                    this.getY() + 2.2 + Math.sin(angle * 2.0) * 0.8,
                    this.getZ() + Math.sin(angle) * 1.8,
                    0.0,
                    0.02,
                    0.0
                );
            }
            if (this.isEnraged() && this.random.nextInt(2) == 0) {
                this.getWorld().addParticle(
                    this.random.nextBoolean() ? MadEyeEntity.GOLD_DUST : MadEyeEntity.VOID_DUST,
                    this.getX() + (this.random.nextDouble() - 0.5) * 2.2,
                    this.getY() + this.random.nextDouble() * 4.2,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 2.2,
                    0.0,
                    0.04,
                    0.0
                );
            }
        }
    }

    @Override
    public boolean tryAttack(Entity target) {
        if (this.getEmergenceTicks() > 0 || this.getSlamTicks() > 0 || this.getStaggerTicks() > 0) {
            return false;
        }
        this.setAttackTicks(12);
        this.playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1.1f, 0.7f);
        boolean hit = super.tryAttack(target);
        if (hit) {
            target.addVelocity(0.0, 1.65, 0.0);
            target.velocityModified = true;
            if (this.getWorld() instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(
                    MadEyeEntity.GOLD_DUST,
                    target.getX(),
                    target.getY() + 0.5,
                    target.getZ(),
                    16,
                    0.4,
                    0.3,
                    0.4,
                    0.1
                );
            }
        }
        return hit;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("Enraged", this.isEnraged());
        NbtList list = new NbtList();
        for (UUID uuid : this.summonedMinions) {
            list.add(NbtHelper.fromUuid(uuid));
        }
        nbt.put("SummonedMinions", list);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.summonedMinions.clear();
        if (nbt.contains("SummonedMinions", NbtElement.LIST_TYPE)) {
            NbtList list = nbt.getList("SummonedMinions", NbtElement.INT_ARRAY_TYPE);
            for (int i = 0; i < list.size(); i++) {
                this.summonedMinions.add(NbtHelper.toUuid(list.get(i)));
            }
        }
        if (nbt.getBoolean("Enraged")) {
            this.setEnraged(true);
            this.applyEnragedBuffs();
        }
        if (this.hasCustomName()) {
            this.bossBar.setName(this.getDisplayName());
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_WITHER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.ENTITY_IRON_GOLEM_STEP, 0.9f, 0.65f);
    }

    @Override
    public float getSoundPitch() {
        return 0.7f + (this.random.nextFloat() - 0.5f) * 0.1f;
    }

    private static class GroundSlamGoal extends Goal {
        private final MadmanEntity boss;
        private int cooldownTicks = 100;

        GroundSlamGoal(MadmanEntity boss) {
            this.boss = boss;
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            if (this.boss.getEmergenceTicks() > 0
                || this.boss.getStaggerTicks() > 0
                || !this.boss.isOnGround()) {
                return false;
            }
            if (this.cooldownTicks > 0) {
                this.cooldownTicks--;
                return false;
            }
            LivingEntity target = this.boss.getTarget();
            return target != null && target.isAlive() && this.boss.squaredDistanceTo(target) <= 56.25;
        }

        @Override
        public boolean shouldContinue() {
            return this.boss.getSlamTicks() > 0 && this.boss.getStaggerTicks() <= 0;
        }

        @Override
        public void start() {
            this.boss.setSlamTicks(30);
            this.boss.getNavigation().stop();
            this.boss.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 1.3f, 0.65f);
        }

        @Override
        public void stop() {
            this.boss.setSlamTicks(0);
            this.cooldownTicks = this.boss.isEnraged() ? 110 : 160;
        }

        @Override
        public void tick() {
            this.boss.getNavigation().stop();
            LivingEntity target = this.boss.getTarget();
            if (target != null) {
                this.boss.getLookControl().lookAt(target, 30.0f, 30.0f);
            }

            int slam = this.boss.getSlamTicks();
            if (slam <= 0) {
                return;
            }

            if (this.boss.getWorld() instanceof ServerWorld serverWorld) {
                if (slam > 8) {
                    double radius = 6.5;
                    for (int i = 0; i < 14; i++) {
                        double angle = (i / 14.0) * Math.PI * 2.0 + slam * 0.15;
                        serverWorld.spawnParticles(
                            (i % 2 == 0) ? MadEyeEntity.GOLD_DUST : MadEyeEntity.VOID_DUST,
                            this.boss.getX() + Math.cos(angle) * radius,
                            this.boss.getY() + 0.15,
                            this.boss.getZ() + Math.sin(angle) * radius,
                            1,
                            0.05,
                            0.1,
                            0.05,
                            0.0
                        );
                    }
                } else if (slam == 8) {
                    this.executeShockwave(serverWorld);
                    if (this.boss.getStaggerTicks() > 0) {
                        return;
                    }
                }
            }

            this.boss.setSlamTicks(slam - 1);
        }

        private void executeShockwave(ServerWorld serverWorld) {
            this.boss.playSound(SoundEvents.ITEM_MACE_SMASH_GROUND_HEAVY, 1.5f, 0.75f);
            this.boss.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.1f, 0.7f);

            double radius = 6.5;
            for (int i = 0; i < 40; i++) {
                double angle = (i / 40.0) * Math.PI * 2.0;
                for (double r = 1.5; r <= radius; r += 1.6) {
                    serverWorld.spawnParticles(
                        (i % 2 == 0) ? MadEyeEntity.GOLD_DUST : MadEyeEntity.VOID_DUST,
                        this.boss.getX() + Math.cos(angle) * r,
                        this.boss.getY() + 0.25,
                        this.boss.getZ() + Math.sin(angle) * r,
                        2,
                        0.1,
                        0.15,
                        0.1,
                        0.05
                    );
                }
            }
            serverWorld.spawnParticles(
                ParticleTypes.EXPLOSION_EMITTER,
                this.boss.getX(),
                this.boss.getY() + 0.5,
                this.boss.getZ(),
                1,
                0.0,
                0.0,
                0.0,
                0.0
            );

            Box area = this.boss.getBoundingBox().expand(radius, 3.0, radius);
            List<LivingEntity> victims = serverWorld.getEntitiesByClass(
                LivingEntity.class,
                area,
                e -> e.isAlive()
                    && e != this.boss
                    && !(e instanceof MadmanEntity)
                    && !(e instanceof MadEyeEntity)
                    && this.boss.squaredDistanceTo(e) <= radius * radius
            );

            boolean parried = false;
            float damage = this.boss.isEnraged() ? 17.0f : 14.0f;
            for (LivingEntity victim : victims) {
                if (victim instanceof PlayerEntity player && player.isBlocking()) {
                    parried = true;
                    Hand hand = player.getActiveHand();
                    player.getActiveItem().damage(
                        3,
                        player,
                        LivingEntity.getSlotForHand(hand)
                    );
                    player.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.2f, 0.9f);
                    continue;
                }
                victim.damage(this.boss.getDamageSources().mobAttack(this.boss), damage);
                Vec3d push = victim.getPos().subtract(this.boss.getPos());
                double horizLen = Math.hypot(push.x, push.z);
                double nx = horizLen > 0.001 ? push.x / horizLen : 0.0;
                double nz = horizLen > 0.001 ? push.z / horizLen : 0.0;
                victim.addVelocity(nx * 0.6, 1.35, nz * 0.6);
                victim.velocityModified = true;
            }

            if (parried) {
                this.boss.enterStagger();
            }
        }
    }

    private static class GravityPullGoal extends Goal {
        private final MadmanEntity boss;
        private int cooldownTicks = 80;

        GravityPullGoal(MadmanEntity boss) {
            this.boss = boss;
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            if (this.boss.getEmergenceTicks() > 0
                || this.boss.getStaggerTicks() > 0
                || this.boss.getSlamTicks() > 0
                || !this.boss.isOnGround()) {
                return false;
            }
            if (this.cooldownTicks > 0) {
                this.cooldownTicks--;
                return false;
            }
            LivingEntity target = this.boss.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            double distSq = this.boss.squaredDistanceTo(target);
            return distSq >= 81.0 && distSq <= 324.0; // 9 to 18 blocks away
        }

        @Override
        public boolean shouldContinue() {
            return this.boss.getPullTicks() > 0 && this.boss.getStaggerTicks() <= 0;
        }

        @Override
        public void start() {
            this.boss.setPullTicks(18);
            this.boss.getNavigation().stop();
            this.boss.playSound(SoundEvents.ENTITY_WARDEN_SONIC_BOOM, 1.0f, 0.55f);

            if (this.boss.getWorld() instanceof ServerWorld serverWorld) {
                double radius = 14.0;
                for (int i = 0; i < 42; i++) {
                    double angle = (i / 42.0) * Math.PI * 2.0;
                    double px = this.boss.getX() + Math.cos(angle) * radius * 0.85;
                    double pz = this.boss.getZ() + Math.sin(angle) * radius * 0.85;
                    serverWorld.spawnParticles(
                        (i % 2 == 0) ? MadEyeEntity.VOID_DUST : MadEyeEntity.GOLD_DUST,
                        px,
                        this.boss.getY() + 0.6,
                        pz,
                        2,
                        0.2,
                        0.3,
                        0.2,
                        0.05
                    );
                }

                Box area = this.boss.getBoundingBox().expand(radius, 5.0, radius);
                List<LivingEntity> targets = serverWorld.getEntitiesByClass(
                    LivingEntity.class,
                    area,
                    e -> e.isAlive()
                        && e != this.boss
                        && !(e instanceof MadmanEntity)
                        && !(e instanceof MadEyeEntity)
                        && this.boss.squaredDistanceTo(e) <= radius * radius
                );
                for (LivingEntity victim : targets) {
                    Vec3d toBoss = this.boss.getPos().subtract(victim.getPos());
                    double len = toBoss.length();
                    if (len > 1.5) {
                        Vec3d pull = toBoss.normalize().multiply(1.35);
                        victim.addVelocity(pull.x, 0.30, pull.z);
                        victim.velocityModified = true;
                    }
                }
            }
        }

        @Override
        public void stop() {
            this.boss.setPullTicks(0);
            this.cooldownTicks = this.boss.isEnraged() ? 100 : 140;
        }

        @Override
        public void tick() {
            this.boss.getNavigation().stop();
            LivingEntity target = this.boss.getTarget();
            if (target != null) {
                this.boss.getLookControl().lookAt(target, 30.0f, 30.0f);
            }
        }
    }
}
