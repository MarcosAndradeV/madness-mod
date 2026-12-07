package com.madness.effect;

import com.madness.entity.ModEntities;
import com.madness.entity.custom.MadEyeEntity;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

public class InsanityHelper {

    private static final int EFFECT_DURATION = 400; // 20s refreshed per level change
    private static final Map<UUID, Float> BUILDUP = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> CALM_TICKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> WHISPER_TICKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> HALLUCINATION_TICKS = new ConcurrentHashMap<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(InsanityHelper::tickServer);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
            clearTracking(handler.getPlayer().getUuid())
        );
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            BUILDUP.clear();
            CALM_TICKS.clear();
            WHISPER_TICKS.clear();
            HALLUCINATION_TICKS.clear();
        });
    }

    private static void clearTracking(UUID id) {
        BUILDUP.remove(id);
        CALM_TICKS.remove(id);
        WHISPER_TICKS.remove(id);
        HALLUCINATION_TICKS.remove(id);
    }

    public static void addBuildup(LivingEntity target, float amount) {
        if (target.getWorld().isClient || !target.isAlive() || amount <= 0.0f) {
            return;
        }
        if (target instanceof ServerPlayerEntity player && (player.isCreative() || player.isSpectator())) {
            return;
        }
        UUID id = target.getUuid();
        float total = BUILDUP.getOrDefault(id, 0.0f) + amount;
        int levels = (int) (total / 100.0f);
        if (levels > 0) {
            BUILDUP.put(id, total % 100.0f);
            addLevel(target, levels);
        } else {
            BUILDUP.put(id, total);
        }
    }

    public static void addLevel(LivingEntity target, int levels) {
        if (target.getWorld().isClient || !target.isAlive() || levels <= 0) {
            return;
        }
        if (target instanceof ServerPlayerEntity player && (player.isCreative() || player.isSpectator())) {
            return;
        }
        StatusEffectInstance current = target.getStatusEffect(ModEffects.INSANITY);
        int nextAmp = current == null
            ? Math.min(3, levels - 1)
            : Math.min(3, current.getAmplifier() + levels);
        target.addStatusEffect(new StatusEffectInstance(ModEffects.INSANITY, EFFECT_DURATION, nextAmp));
        InsanityEffect.syncFrenzyModifier(target, nextAmp >= 3);
    }

    public static void clearInsanity(LivingEntity target) {
        if (target.getWorld().isClient) {
            return;
        }
        clearTracking(target.getUuid());
        target.removeStatusEffect(ModEffects.INSANITY);
        InsanityEffect.syncFrenzyModifier(target, false);
    }

    private static void tickServer(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            tickPlayer(player);
        }
    }

    private static void tickPlayer(ServerPlayerEntity player) {
        if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
            InsanityEffect.syncFrenzyModifier(player, false);
            return;
        }

        ServerWorld world = player.getServerWorld();
        UUID id = player.getUuid();
        boolean staring = isStaringAtMadEye(player, world);
        if (staring) {
            addBuildup(player, 2.5f);
            CALM_TICKS.put(id, 0);
        }

        StatusEffectInstance effect = player.getStatusEffect(ModEffects.INSANITY);
        if (effect == null) {
            InsanityEffect.syncFrenzyModifier(player, false);
            CALM_TICKS.remove(id);
            WHISPER_TICKS.remove(id);
            HALLUCINATION_TICKS.remove(id);
            return;
        }

        int amp = effect.getAmplifier();
        InsanityEffect.syncFrenzyModifier(player, amp >= 3);

        // Gradual decay near Gold Blocks or bright light (>= 13) when not staring
        if (!staring && isInCalmEnvironment(player, world)) {
            int calm = CALM_TICKS.getOrDefault(id, 0) + 1;
            if (calm >= 60) {
                CALM_TICKS.put(id, 0);
                float rem = Math.max(0.0f, BUILDUP.getOrDefault(id, 0.0f) - 25.0f);
                BUILDUP.put(id, rem);
                player.removeStatusEffect(ModEffects.INSANITY);
                if (amp > 0) {
                    player.addStatusEffect(
                        new StatusEffectInstance(ModEffects.INSANITY, EFFECT_DURATION, amp - 1)
                    );
                    InsanityEffect.syncFrenzyModifier(player, (amp - 1) >= 3);
                } else {
                    InsanityEffect.syncFrenzyModifier(player, false);
                }
                return;
            }
            CALM_TICKS.put(id, calm);
        } else {
            CALM_TICKS.put(id, 0);
        }

        // Level I-II+: spatial whispers behind player
        int whisperTimer = WHISPER_TICKS.getOrDefault(id, 100) - 1;
        if (whisperTimer <= 0) {
            sendSpatialWhisper(player, world.random);
            WHISPER_TICKS.put(id, 90 + world.random.nextInt(80));
        } else {
            WHISPER_TICKS.put(id, whisperTimer);
        }

        // Level III+: hallucination phantom Mad Eyes
        if (amp >= 2) {
            int halTimer = HALLUCINATION_TICKS.getOrDefault(id, 140) - 1;
            if (halTimer <= 0) {
                spawnHallucinationIfNeeded(player, world);
                HALLUCINATION_TICKS.put(id, 160 + world.random.nextInt(80));
            } else {
                HALLUCINATION_TICKS.put(id, halTimer);
            }
        }
    }

    private static boolean isStaringAtMadEye(ServerPlayerEntity player, ServerWorld world) {
        Box box = player.getBoundingBox().expand(20.0);
        List<MadEyeEntity> eyes = world.getEntitiesByClass(
            MadEyeEntity.class,
            box,
            e -> e.isAlive() && !e.isHallucination() && player.squaredDistanceTo(e) <= 400.0
        );
        Vec3d look = player.getRotationVec(1.0f).normalize();
        Vec3d eyePos = player.getEyePos();
        for (MadEyeEntity eye : eyes) {
            Vec3d toEye = eye.getEyePos().subtract(eyePos).normalize();
            if (look.dotProduct(toEye) > 0.94 && player.canSee(eye)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isInCalmEnvironment(ServerPlayerEntity player, ServerWorld world) {
        BlockPos origin = player.getBlockPos();
        if (world.getLightLevel(origin) >= 13) {
            return true;
        }
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    if (world.getBlockState(origin.add(dx, dy, dz)).isOf(Blocks.GOLD_BLOCK)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static void sendSpatialWhisper(ServerPlayerEntity player, Random random) {
        Vec3d look = player.getRotationVec(1.0f);
        Vec3d horiz = new Vec3d(look.x, 0.0, look.z);
        if (horiz.lengthSquared() < 0.001) {
            horiz = new Vec3d(0.0, 0.0, 1.0);
        } else {
            horiz = horiz.normalize();
        }
        double side = (random.nextDouble() - 0.5) * 3.0;
        Vec3d perp = new Vec3d(-horiz.z, 0.0, horiz.x);
        Vec3d pos = player.getPos().subtract(horiz.multiply(3.2)).add(perp.multiply(side));

        int pick = random.nextInt(3);
        SoundEvent sound = switch (pick) {
            case 0 -> SoundEvents.BLOCK_STONE_STEP;
            case 1 -> SoundEvents.BLOCK_STONE_BREAK;
            default -> SoundEvents.ENTITY_ENDERMAN_AMBIENT;
        };
        float vol = pick == 2 ? 0.35f : 0.45f;
        float pitch = pick == 2 ? 0.65f : (0.85f + random.nextFloat() * 0.25f);

        player.networkHandler.sendPacket(
            new PlaySoundS2CPacket(
                Registries.SOUND_EVENT.getEntry(sound),
                SoundCategory.AMBIENT,
                pos.x,
                pos.y,
                pos.z,
                vol,
                pitch,
                random.nextLong()
            )
        );
    }

    private static void spawnHallucinationIfNeeded(ServerPlayerEntity player, ServerWorld world) {
        List<MadEyeEntity> existing = world.getEntitiesByClass(
            MadEyeEntity.class,
            player.getBoundingBox().expand(18.0),
            e -> e.isAlive() && e.isHallucination()
        );
        if (existing.size() >= 2) {
            return;
        }
        double angle = player.getYaw() * (Math.PI / 180.0) + (world.random.nextDouble() - 0.5) * 1.4;
        double dist = 6.0 + world.random.nextDouble() * 3.0;
        double sx = player.getX() - Math.sin(angle) * dist;
        double sz = player.getZ() + Math.cos(angle) * dist;
        double sy = player.getY() + 1.5 + world.random.nextDouble() * 1.5;

        BlockPos checkPos = BlockPos.ofFloored(sx, sy, sz);
        if (!world.getBlockState(checkPos).getCollisionShape(world, checkPos).isEmpty()) {
            return;
        }

        MadEyeEntity phantom = ModEntities.MADEYE.create(world);
        if (phantom != null) {
            phantom.setHallucination(true);
            phantom.refreshPositionAndAngles(sx, sy, sz, player.getYaw() + 180.0f, 0.0f);
            phantom.setTarget(player);
            world.spawnEntity(phantom);
        }
    }
}
