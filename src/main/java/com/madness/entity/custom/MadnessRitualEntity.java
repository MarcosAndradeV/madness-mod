package com.madness.entity.custom;

import com.madness.entity.ModEntities;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MadnessRitualEntity extends Entity {

    private static final int TOTAL_TICKS = 80;
    private static final int[][] PILLAR_OFFSETS = {
        {-1, 0, -1},
        {1, 0, -1},
        {-1, 0, 1},
        {1, 0, 1}
    };

    private int ritualTicks;
    private int corruptedPillars;
    private float summonYaw;

    private final ServerBossBar ritualBar = (ServerBossBar) new ServerBossBar(
        Text.translatable("entity.madness.ritual"),
        BossBar.Color.PURPLE,
        BossBar.Style.PROGRESS
    ).setDarkenSky(true);

    public MadnessRitualEntity(EntityType<? extends MadnessRitualEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    public void setSummonYaw(float yaw) {
        this.summonYaw = yaw;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {}

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        this.ritualBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.ritualBar.removePlayer(player);
    }

    @Override
    public void remove(RemovalReason reason) {
        this.ritualBar.clearPlayers();
        super.remove(reason);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }

        this.ritualTicks++;
        this.ritualBar.setPercent(Math.min(1.0f, (float) this.ritualTicks / TOTAL_TICKS));

        // Converging golden & void spiral particles
        for (int i = 0; i < 6; i++) {
            double angle = (this.ritualTicks * 0.25) + (i * Math.PI / 3.0);
            double radius = Math.max(0.2, 2.2 * (1.0 - (double) this.ritualTicks / TOTAL_TICKS));
            double py = this.getY() + 0.3 + ((double) this.ritualTicks / TOTAL_TICKS) * 2.2;
            serverWorld.spawnParticles(
                (i % 2 == 0) ? MadEyeEntity.GOLD_DUST : MadEyeEntity.VOID_DUST,
                this.getX() + Math.cos(angle) * radius,
                py,
                this.getZ() + Math.sin(angle) * radius,
                1,
                0.04,
                0.04,
                0.04,
                0.01
            );
        }

        // Strike the 4 corner pillars at ticks 20, 35, 50, 65
        if (this.ritualTicks == 20 || this.ritualTicks == 35 || this.ritualTicks == 50 || this.ritualTicks == 65) {
            int pillarIndex = (this.ritualTicks - 20) / 15;
            this.strikePillar(serverWorld, pillarIndex);
        }

        if (this.ritualTicks >= TOTAL_TICKS) {
            this.completeRitual(serverWorld);
        }
    }

    private void strikePillar(ServerWorld serverWorld, int index) {
        int[] off = PILLAR_OFFSETS[index];
        BlockPos pillarPos = this.getBlockPos().add(off[0], off[1], off[2]);

        LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(serverWorld);
        if (lightning != null) {
            lightning.refreshPositionAfterTeleport(
                pillarPos.getX() + 0.5,
                pillarPos.getY() + 1.0,
                pillarPos.getZ() + 0.5
            );
            lightning.setCosmetic(true);
            serverWorld.spawnEntity(lightning);
        }

        // Corrupt 2 to 3 Gold Blocks into Gilded Blackstone
        boolean shouldCorrupt = false;
        int remaining = 3 - index;
        if (this.corruptedPillars + remaining < 2) {
            shouldCorrupt = true;
        } else if (this.corruptedPillars < 3 && (this.corruptedPillars < 2 && index >= 2 || serverWorld.random.nextFloat() < 0.70f)) {
            shouldCorrupt = true;
        }

        if (shouldCorrupt && serverWorld.getBlockState(pillarPos).isOf(Blocks.GOLD_BLOCK)) {
            serverWorld.setBlockState(pillarPos, Blocks.GILDED_BLACKSTONE.getDefaultState());
            this.corruptedPillars++;
        }

        serverWorld.playSound(
            null,
            pillarPos,
            SoundEvents.BLOCK_RESPAWN_ANCHOR_CHARGE,
            SoundCategory.HOSTILE,
            1.0f,
            0.8f + index * 0.1f
        );
        serverWorld.spawnParticles(
            ParticleTypes.SOUL_FIRE_FLAME,
            pillarPos.getX() + 0.5,
            pillarPos.getY() + 1.1,
            pillarPos.getZ() + 0.5,
            14,
            0.3,
            0.3,
            0.3,
            0.05
        );
    }

    private void completeRitual(ServerWorld serverWorld) {
        MadmanEntity madman = ModEntities.MADMAN.create(serverWorld);
        if (madman != null) {
            madman.refreshPositionAndAngles(
                this.getX(),
                this.getY(),
                this.getZ(),
                this.summonYaw,
                0.0f
            );
            madman.beginEmergence();
            serverWorld.spawnEntity(madman);
        }

        serverWorld.playSound(
            null,
            this.getBlockPos(),
            SoundEvents.ENTITY_WITHER_SPAWN,
            SoundCategory.HOSTILE,
            1.4f,
            0.75f
        );
        serverWorld.spawnParticles(
            ParticleTypes.EXPLOSION_EMITTER,
            this.getX(),
            this.getY() + 1.0,
            this.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0
        );

        this.ritualBar.clearPlayers();
        this.discard();
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.ritualTicks = nbt.getInt("RitualTicks");
        this.corruptedPillars = nbt.getInt("CorruptedPillars");
        this.summonYaw = nbt.getFloat("SummonYaw");
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("RitualTicks", this.ritualTicks);
        nbt.putInt("CorruptedPillars", this.corruptedPillars);
        nbt.putFloat("SummonYaw", this.summonYaw);
    }
}
