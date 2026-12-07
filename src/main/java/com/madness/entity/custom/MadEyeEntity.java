package com.madness.entity.custom;

import com.madness.block.ModBlocks;
import com.madness.effect.InsanityHelper;
import java.util.EnumSet;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.control.FlightMoveControl;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.FlyGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.pathing.BirdNavigation;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.joml.Vector3f;

public class MadEyeEntity extends HostileEntity {

    private static final TrackedData<Boolean> CHARGING = DataTracker.registerData(
        MadEyeEntity.class,
        TrackedDataHandlerRegistry.BOOLEAN
    );
    private static final TrackedData<Boolean> HALLUCINATION = DataTracker.registerData(
        MadEyeEntity.class,
        TrackedDataHandlerRegistry.BOOLEAN
    );

    public static final DustParticleEffect GOLD_DUST = new DustParticleEffect(
        new Vector3f(0.90f, 0.76f, 0.35f),
        1.1f
    );
    public static final DustParticleEffect VOID_DUST = new DustParticleEffect(
        new Vector3f(0.42f, 0.11f, 0.60f),
        1.1f
    );

    private int hallucinationTicks;
    private int teleportCooldown;
    private int synergyScanCooldown;
    private boolean nearCryingObsidian;

    public MadEyeEntity(
        EntityType<? extends HostileEntity> entityType,
        World world
    ) {
        super(entityType, world);
        this.moveControl = new FlightMoveControl(this, 20, true);
        this.experiencePoints = 10;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0)
            .add(EntityAttributes.GENERIC_FLYING_SPEED, 0.45)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28.0);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(CHARGING, false);
        builder.add(HALLUCINATION, false);
    }

    public boolean isCharging() {
        return this.dataTracker.get(CHARGING);
    }

    public void setCharging(boolean charging) {
        this.dataTracker.set(CHARGING, charging);
    }

    public boolean isHallucination() {
        return this.dataTracker.get(HALLUCINATION);
    }

    public void setHallucination(boolean hallucination) {
        this.dataTracker.set(HALLUCINATION, hallucination);
        if (hallucination) {
            this.experiencePoints = 0;
        }
    }

    public boolean isNearCryingObsidian() {
        return this.nearCryingObsidian;
    }

    @Override
    protected boolean shouldDropLoot() {
        return !this.isHallucination() && super.shouldDropLoot();
    }

    @Override
    public boolean shouldDropXp() {
        return !this.isHallucination() && super.shouldDropXp();
    }

    @Override
    protected EntityNavigation createNavigation(World world) {
        BirdNavigation navigation = new BirdNavigation(this, world);
        navigation.setCanPathThroughDoors(false);
        navigation.setCanSwim(true);
        navigation.setCanEnterOpenDoors(true);
        return navigation;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MadnessGazeGoal(this));
        this.goalSelector.add(2, new FlyGoal(this, 0.8));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 16.0f));
        this.goalSelector.add(4, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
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
    public boolean damage(DamageSource source, float amount) {
        if (this.isHallucination()) {
            if (this.getWorld() instanceof ServerWorld serverWorld) {
                this.poofPhantom(serverWorld);
                this.discard();
            }
            return true;
        }
        boolean hit = super.damage(source, amount);
        if (hit && !this.getWorld().isClient && this.isAlive() && this.teleportCooldown <= 0) {
            Entity attacker = source.getAttacker();
            if (attacker != null && this.squaredDistanceTo(attacker) < 25.0) {
                this.tryCorneredTeleport(attacker.getPos());
            }
        }
        return hit;
    }

    private void poofPhantom(ServerWorld serverWorld) {
        serverWorld.spawnParticles(
            VOID_DUST,
            this.getX(),
            this.getBodyY(0.5),
            this.getZ(),
            14,
            0.35,
            0.35,
            0.35,
            0.04
        );
        serverWorld.spawnParticles(
            GOLD_DUST,
            this.getX(),
            this.getBodyY(0.5),
            this.getZ(),
            8,
            0.25,
            0.25,
            0.25,
            0.03
        );
        this.playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 0.4f, 1.6f);
    }

    private boolean tryCorneredTeleport(Vec3d threatPos) {
        if (!(this.getWorld() instanceof ServerWorld serverWorld)) {
            return false;
        }
        for (int attempt = 0; attempt < 8; attempt++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double dist = 5.0 + this.random.nextDouble() * 4.0;
            double tx = this.getX() + Math.cos(angle) * dist;
            double tz = this.getZ() + Math.sin(angle) * dist;
            double ty = this.getY() + 1.0 + this.random.nextDouble() * 2.5;

            if (tx * tx + tz * tz > 0 && new Vec3d(tx, ty, tz).squaredDistanceTo(threatPos) < 25.0) {
                continue;
            }

            BlockPos check = BlockPos.ofFloored(tx, ty, tz);
            if (serverWorld.getBlockState(check).getCollisionShape(serverWorld, check).isEmpty()
                && serverWorld.getBlockState(check.up()).getCollisionShape(serverWorld, check.up()).isEmpty()) {
                serverWorld.spawnParticles(
                    VOID_DUST,
                    this.getX(),
                    this.getBodyY(0.5),
                    this.getZ(),
                    12,
                    0.3,
                    0.3,
                    0.3,
                    0.05
                );
                this.playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 0.7f, 1.3f);
                this.refreshPositionAndAngles(tx, ty, tz, this.getYaw(), this.getPitch());
                this.teleportCooldown = 100;
                return true;
            }
        }
        return false;
    }

    @Override
    protected void mobTick() {
        super.mobTick();

        if (this.isHallucination()) {
            this.hallucinationTicks++;
            if (this.hallucinationTicks >= 160 && this.getWorld() instanceof ServerWorld serverWorld) {
                this.poofPhantom(serverWorld);
                this.discard();
            }
            return;
        }

        if (this.teleportCooldown > 0) {
            this.teleportCooldown--;
        }

        LivingEntity target = this.getTarget();
        if (target != null && this.teleportCooldown <= 0 && this.squaredDistanceTo(target) < 16.0) {
            this.tryCorneredTeleport(target.getPos());
        }

        if (this.synergyScanCooldown > 0) {
            this.synergyScanCooldown--;
        } else {
            this.synergyScanCooldown = 20;
            this.nearCryingObsidian = this.scanForCryingObsidian();
        }

        if (this.nearCryingObsidian && this.age % 40 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(1.0f);
            if (this.getWorld() instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(
                    GOLD_DUST,
                    this.getX(),
                    this.getBodyY(0.5),
                    this.getZ(),
                    5,
                    0.3,
                    0.3,
                    0.3,
                    0.02
                );
            }
        }
    }

    private boolean scanForCryingObsidian() {
        BlockPos origin = this.getBlockPos();
        World world = this.getWorld();
        for (int dx = -6; dx <= 6; dx++) {
            for (int dy = -6; dy <= 6; dy++) {
                for (int dz = -6; dz <= 6; dz++) {
                    BlockState state = world.getBlockState(origin.add(dx, dy, dz));
                    if (state.isOf(Blocks.CRYING_OBSIDIAN)
                        || state.isOf(ModBlocks.GILDED_CRYING_OBSIDIAN)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            boolean charging = this.isCharging();
            if (charging || this.random.nextInt(4) == 0) {
                double ox = (this.random.nextDouble() - 0.5) * 0.9;
                double oy = this.random.nextDouble() * 0.8 + 0.1;
                double oz = (this.random.nextDouble() - 0.5) * 0.9;
                this.getWorld().addParticle(
                    charging ? GOLD_DUST : VOID_DUST,
                    this.getX() + ox,
                    this.getY() + oy,
                    this.getZ() + oz,
                    0.0,
                    0.02,
                    0.0
                );
            }
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("Hallucination", this.isHallucination());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.getBoolean("Hallucination")) {
            this.setHallucination(true);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isHallucination() ? null : SoundEvents.ENTITY_ENDERMAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_VEX_DEATH;
    }

    @Override
    public float getSoundPitch() {
        return 1.25f + (this.random.nextFloat() - 0.5f) * 0.15f;
    }

    /**
     * Allows natural spawning in dark Overworld locations (night & caves) or in the Nether.
     */
    public static boolean canMadEyeSpawn(
        EntityType<? extends HostileEntity> type,
        ServerWorldAccess world,
        SpawnReason spawnReason,
        BlockPos pos,
        Random random
    ) {
        if (world.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (world.getDimension().ultrawarm()) {
            return HostileEntity.canSpawnIgnoreLightLevel(type, world, spawnReason, pos, random);
        }
        return HostileEntity.canSpawnInDark(type, world, spawnReason, pos, random);
    }

    private static class MadnessGazeGoal extends Goal {
        private final MadEyeEntity eye;
        private int chargeTicks;
        private int cooldownTicks;

        MadnessGazeGoal(MadEyeEntity eye) {
            this.eye = eye;
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            LivingEntity target = this.eye.getTarget();
            return target != null && target.isAlive() && this.eye.squaredDistanceTo(target) <= 400.0;
        }

        @Override
        public boolean shouldContinue() {
            LivingEntity target = this.eye.getTarget();
            return target != null && target.isAlive() && this.eye.squaredDistanceTo(target) <= 484.0;
        }

        @Override
        public void start() {
            this.chargeTicks = 0;
            this.cooldownTicks = 15;
            this.eye.setCharging(false);
        }

        @Override
        public void stop() {
            this.eye.setCharging(false);
            this.chargeTicks = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = this.eye.getTarget();
            if (target == null) {
                return;
            }

            this.eye.getLookControl().lookAt(target, 30.0f, 30.0f);
            double distSq = this.eye.squaredDistanceTo(target);
            boolean canSee = this.eye.getVisibilityCache().canSee(target);

            // Hover ~2.5 blocks above target's feet at 6-12 blocks distance
            double hoverY = target.getY() + 2.5;
            if (!canSee || distSq > 144.0) {
                this.eye.getMoveControl().moveTo(target.getX(), hoverY, target.getZ(), 1.1);
            } else if (distSq < 36.0) {
                Vec3d away = this.eye.getPos().subtract(target.getPos()).normalize();
                this.eye.getMoveControl().moveTo(
                    this.eye.getX() + away.x * 4.5,
                    hoverY,
                    this.eye.getZ() + away.z * 4.5,
                    1.05
                );
            } else if (Math.abs(this.eye.getY() - hoverY) > 1.2) {
                this.eye.getMoveControl().moveTo(this.eye.getX(), hoverY, this.eye.getZ(), 0.9);
            }

            // Hallucinations only hover and stare without firing beams
            if (this.eye.isHallucination()) {
                this.eye.setCharging(false);
                return;
            }

            if (!canSee || distSq > 400.0) {
                this.chargeTicks = 0;
                this.eye.setCharging(false);
                return;
            }

            if (this.cooldownTicks > 0) {
                this.cooldownTicks--;
                this.eye.setCharging(false);
                return;
            }

            this.chargeTicks++;
            this.eye.setCharging(true);

            if (this.chargeTicks == 1) {
                this.eye.playSound(SoundEvents.ENTITY_ENDERMAN_STARE, 0.55f, 1.5f);
            }

            int requiredCharge = this.eye.isNearCryingObsidian() ? 21 : 35;

            if (this.eye.getWorld() instanceof ServerWorld serverWorld) {
                if (this.chargeTicks % 3 == 0) {
                    serverWorld.spawnParticles(
                        GOLD_DUST,
                        this.eye.getX(),
                        this.eye.getEyeY(),
                        this.eye.getZ(),
                        3,
                        0.35,
                        0.35,
                        0.35,
                        0.02
                    );
                }

                if (this.chargeTicks >= requiredCharge) {
                    this.fireMadnessGaze(serverWorld, target);
                    this.chargeTicks = 0;
                    this.cooldownTicks = this.eye.isNearCryingObsidian() ? 40 : 50;
                    this.eye.setCharging(false);
                }
            }
        }

        private void fireMadnessGaze(ServerWorld serverWorld, LivingEntity target) {
            Vec3d start = new Vec3d(this.eye.getX(), this.eye.getEyeY(), this.eye.getZ());
            Vec3d end = new Vec3d(target.getX(), target.getEyeY() - 0.2, target.getZ());
            Vec3d delta = end.subtract(start);
            int steps = Math.max(8, (int) (delta.length() * 3.0));
            for (int i = 0; i <= steps; i++) {
                double t = (double) i / steps;
                Vec3d p = start.add(delta.multiply(t));
                serverWorld.spawnParticles(
                    (i % 2 == 0) ? GOLD_DUST : VOID_DUST,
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
            serverWorld.spawnParticles(
                ParticleTypes.ENCHANTED_HIT,
                end.x,
                end.y,
                end.z,
                10,
                0.25,
                0.25,
                0.25,
                0.1
            );

            target.damage(this.eye.getDamageSources().magic(), 5.0f);
            InsanityHelper.addLevel(target, 1);
            this.eye.playSound(SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE, 0.45f, 1.7f);
        }
    }
}
