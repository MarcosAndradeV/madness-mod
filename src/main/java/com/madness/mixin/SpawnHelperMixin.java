package com.madness.mixin;

import com.madness.block.GildedCryingObsidianBlockEntity;
import com.madness.entity.ModEntities;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.SpawnHelper;
import net.minecraft.world.biome.SpawnSettings;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpawnHelper.class)
public class SpawnHelperMixin {

    @Inject(method = "canSpawn", at = @At("HEAD"), cancellable = true)
    private static void madness$blockMonstersNearGildedObsidian(
        ServerWorld world,
        SpawnGroup group,
        StructureAccessor structureAccessor,
        ChunkGenerator chunkGenerator,
        SpawnSettings.SpawnEntry spawnEntry,
        BlockPos.Mutable pos,
        double squaredDistance,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (group == SpawnGroup.MONSTER
            && spawnEntry.type != ModEntities.MADEYE
            && GildedCryingObsidianBlockEntity.hasNearbyWardingBlock(world, pos, 16)) {
            cir.setReturnValue(false);
        }
    }
}
