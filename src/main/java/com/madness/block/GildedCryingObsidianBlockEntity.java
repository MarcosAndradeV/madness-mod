package com.madness.block;

import com.madness.entity.ModEntities;
import com.madness.entity.custom.MadEyeEntity;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class GildedCryingObsidianBlockEntity extends BlockEntity {

    private static final Map<ServerWorld, Set<BlockPos>> ACTIVE_BLOCKS = new ConcurrentHashMap<>();
    private int spawnCooldown = 120;

    static {
        ServerWorldEvents.UNLOAD.register((server, world) -> ACTIVE_BLOCKS.remove(world));
    }

    public GildedCryingObsidianBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.GILDED_CRYING_OBSIDIAN_ENTITY, pos, state);
    }

    @Override
    public void setWorld(World world) {
        super.setWorld(world);
        if (world instanceof ServerWorld serverWorld) {
            ACTIVE_BLOCKS
                .computeIfAbsent(serverWorld, w -> ConcurrentHashMap.newKeySet())
                .add(this.pos.toImmutable());
        }
    }

    @Override
    public void markRemoved() {
        if (this.world instanceof ServerWorld serverWorld) {
            Set<BlockPos> positions = ACTIVE_BLOCKS.get(serverWorld);
            if (positions != null) {
                positions.remove(this.pos);
            }
        }
        super.markRemoved();
    }

    public static boolean hasNearbyWardingBlock(ServerWorld world, BlockPos checkPos, int radius) {
        Set<BlockPos> positions = ACTIVE_BLOCKS.get(world);
        if (positions == null || positions.isEmpty()) {
            return false;
        }
        double maxSq = (double) radius * radius;
        for (BlockPos blockPos : positions) {
            if (blockPos.getSquaredDistance(checkPos) <= maxSq) {
                return true;
            }
        }
        return false;
    }

    public static void tick(
        World world,
        BlockPos pos,
        BlockState state,
        GildedCryingObsidianBlockEntity be
    ) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }

        // Ensure registration if loaded from chunk
        ACTIVE_BLOCKS
            .computeIfAbsent(serverWorld, w -> ConcurrentHashMap.newKeySet())
            .add(pos.toImmutable());

        if (be.spawnCooldown > 0) {
            be.spawnCooldown--;
            return;
        }
        be.spawnCooldown = 240;

        // Attract nearby idle Mad Eyes
        List<MadEyeEntity> nearbyEyes = serverWorld.getEntitiesByClass(
            MadEyeEntity.class,
            new Box(pos).expand(24.0),
            e -> e.isAlive() && !e.isHallucination()
        );
        for (MadEyeEntity eye : nearbyEyes) {
            if (eye.getTarget() == null && eye.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 2.0, pos.getZ() + 0.5) > 25.0) {
                eye.getMoveControl().moveTo(
                    pos.getX() + 0.5,
                    pos.getY() + 2.5,
                    pos.getZ() + 0.5,
                    0.9
                );
            }
        }

        if (serverWorld.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        if (serverWorld.getClosestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 48.0, false) == null) {
            return;
        }

        long eyesInArea = nearbyEyes.stream()
            .filter(e -> e.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 256.0)
            .count();
        if (eyesInArea >= 3) {
            return;
        }

        if (serverWorld.getLightLevel(pos.up()) > 7) {
            return;
        }

        for (int attempt = 0; attempt < 5; attempt++) {
            double angle = serverWorld.random.nextDouble() * Math.PI * 2.0;
            double dist = 2.0 + serverWorld.random.nextDouble() * 3.0;
            double sx = pos.getX() + 0.5 + Math.cos(angle) * dist;
            double sz = pos.getZ() + 0.5 + Math.sin(angle) * dist;
            double sy = pos.getY() + 1.5 + serverWorld.random.nextDouble() * 2.0;

            BlockPos spawnPos = BlockPos.ofFloored(sx, sy, sz);
            if (serverWorld.getBlockState(spawnPos).getCollisionShape(serverWorld, spawnPos).isEmpty()
                && serverWorld.getLightLevel(spawnPos) <= 7) {
                MadEyeEntity eye = ModEntities.MADEYE.create(serverWorld);
                if (eye != null) {
                    eye.refreshPositionAndAngles(sx, sy, sz, serverWorld.random.nextFloat() * 360.0f, 0.0f);
                    serverWorld.spawnEntity(eye);
                }
                break;
            }
        }
    }
}
