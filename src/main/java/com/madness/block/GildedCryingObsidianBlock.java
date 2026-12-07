package com.madness.block;

import com.madness.entity.custom.MadEyeEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public class GildedCryingObsidianBlock extends BlockWithEntity {

    public static final MapCodec<GildedCryingObsidianBlock> CODEC = createCodec(
        GildedCryingObsidianBlock::new
    );

    public GildedCryingObsidianBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new GildedCryingObsidianBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        World world,
        BlockState state,
        BlockEntityType<T> type
    ) {
        if (world.isClient) {
            return null;
        }
        return validateTicker(
            type,
            ModBlocks.GILDED_CRYING_OBSIDIAN_ENTITY,
            GildedCryingObsidianBlockEntity::tick
        );
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (random.nextInt(3) == 0) {
            world.addParticle(
                MadEyeEntity.GOLD_DUST,
                pos.getX() + random.nextDouble(),
                pos.getY() + 1.05,
                pos.getZ() + random.nextDouble(),
                0.0,
                0.03,
                0.0
            );
        }
        if (random.nextInt(5) == 0) {
            world.addParticle(
                ParticleTypes.DRIPPING_OBSIDIAN_TEAR,
                pos.getX() + random.nextDouble(),
                pos.getY() - 0.05,
                pos.getZ() + random.nextDouble(),
                0.0,
                0.0,
                0.0
            );
        }
    }
}
