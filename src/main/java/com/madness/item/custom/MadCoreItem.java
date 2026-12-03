package com.madness.item.custom;

import com.madness.entity.ModEntities;
import com.madness.entity.custom.MadEyeEntity;
import com.madness.entity.custom.MadmanEntity;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class MadCoreItem extends Item {

    public MadCoreItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        PlayerEntity player = context.getPlayer();
        BlockState state = world.getBlockState(pos);

        if (!state.isOf(Blocks.CRYING_OBSIDIAN) && !state.isOf(Blocks.GOLD_BLOCK)) {
            if (player != null && !world.isClient) {
                player.sendMessage(
                    Text.translatable("item.madness.mad_core.wrong_block").formatted(Formatting.GOLD),
                    true
                );
            }
            return ActionResult.PASS;
        }

        if (world.getDifficulty() == Difficulty.PEACEFUL) {
            if (player != null && !world.isClient) {
                player.sendMessage(
                    Text.translatable("item.madness.mad_core.peaceful").formatted(Formatting.RED),
                    true
                );
            }
            return ActionResult.FAIL;
        }

        if (!hasClearance(world, pos)) {
            if (player != null && !world.isClient) {
                player.sendMessage(
                    Text.translatable("item.madness.mad_core.no_space").formatted(Formatting.RED),
                    true
                );
            }
            return ActionResult.FAIL;
        }

        if (world instanceof ServerWorld serverWorld) {
            MadmanEntity madman = ModEntities.MADMAN.create(serverWorld);
            if (madman == null) {
                return ActionResult.FAIL;
            }

            float yaw = player != null ? player.getYaw() + 180.0f : 0.0f;
            madman.refreshPositionAndAngles(
                pos.getX() + 0.5,
                pos.getY() + 1.0,
                pos.getZ() + 0.5,
                yaw,
                0.0f
            );
            madman.beginEmergence();
            serverWorld.spawnEntity(madman);

            serverWorld.playSound(
                null,
                pos,
                SoundEvents.ENTITY_WITHER_SPAWN,
                SoundCategory.HOSTILE,
                1.3f,
                0.75f
            );
            serverWorld.playSound(
                null,
                pos,
                SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                SoundCategory.WEATHER,
                1.0f,
                0.9f
            );

            for (int y = 1; y <= 5; y++) {
                serverWorld.spawnParticles(
                    MadEyeEntity.GOLD_DUST,
                    pos.getX() + 0.5,
                    pos.getY() + y,
                    pos.getZ() + 0.5,
                    14,
                    0.7,
                    0.4,
                    0.7,
                    0.05
                );
                serverWorld.spawnParticles(
                    MadEyeEntity.VOID_DUST,
                    pos.getX() + 0.5,
                    pos.getY() + y,
                    pos.getZ() + 0.5,
                    12,
                    0.8,
                    0.4,
                    0.8,
                    0.05
                );
            }
            serverWorld.spawnParticles(
                ParticleTypes.SOUL_FIRE_FLAME,
                pos.getX() + 0.5,
                pos.getY() + 1.2,
                pos.getZ() + 0.5,
                25,
                0.9,
                0.8,
                0.9,
                0.08
            );

            if (player != null) {
                player.getItemCooldownManager().set(this, 40);
                if (!player.isCreative()) {
                    context.getStack().decrement(1);
                }
            }
        }

        return ActionResult.success(world.isClient);
    }

    private static boolean hasClearance(World world, BlockPos altarPos) {
        for (int dy = 1; dy <= 3; dy++) {
            BlockPos check = altarPos.up(dy);
            if (!world.getBlockState(check).getCollisionShape(world, check).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void appendTooltip(
        ItemStack stack,
        TooltipContext context,
        List<Text> tooltip,
        TooltipType type
    ) {
        tooltip.add(Text.translatable("item.madness.mad_core.tooltip").formatted(Formatting.GOLD));
    }
}
