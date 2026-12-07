package com.madness.item.custom;

import com.madness.block.ModBlocks;
import com.madness.entity.ModEntities;
import com.madness.entity.custom.MadnessRitualEntity;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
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

        if (!isValidAltarBase(state)) {
            if (player != null && !world.isClient) {
                player.sendMessage(
                    Text.translatable("item.madness.mad_core.wrong_altar").formatted(Formatting.GOLD),
                    true
                );
            }
            return ActionResult.PASS;
        }

        if (!hasValidAltarStructure(world, pos)) {
            if (player != null && !world.isClient) {
                player.sendMessage(
                    Text.translatable("item.madness.mad_core.wrong_altar").formatted(Formatting.GOLD),
                    true
                );
            }
            return ActionResult.FAIL;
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
            List<MadnessRitualEntity> active = serverWorld.getEntitiesByClass(
                MadnessRitualEntity.class,
                new Box(pos).expand(3.0),
                e -> e.isAlive()
            );
            if (!active.isEmpty()) {
                if (player != null) {
                    player.sendMessage(
                        Text.translatable("item.madness.mad_core.ritual_active").formatted(Formatting.GOLD),
                        true
                    );
                }
                return ActionResult.FAIL;
            }

            MadnessRitualEntity ritual = ModEntities.RITUAL.create(serverWorld);
            if (ritual == null) {
                return ActionResult.FAIL;
            }

            ritual.refreshPositionAndAngles(
                pos.getX() + 0.5,
                pos.getY() + 1.0,
                pos.getZ() + 0.5,
                0.0f,
                0.0f
            );
            if (player != null) {
                ritual.setSummonYaw(player.getYaw() + 180.0f);
            }
            serverWorld.spawnEntity(ritual);

            serverWorld.playSound(
                null,
                pos,
                SoundEvents.BLOCK_RESPAWN_ANCHOR_CHARGE,
                SoundCategory.HOSTILE,
                1.2f,
                0.7f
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

    private static boolean isValidAltarBase(BlockState state) {
        return state.isOf(Blocks.CRYING_OBSIDIAN) || state.isOf(ModBlocks.GILDED_CRYING_OBSIDIAN);
    }

    private static boolean hasValidAltarStructure(World world, BlockPos center) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!isValidAltarBase(world.getBlockState(center.add(dx, 0, dz)))) {
                    return false;
                }
            }
        }
        int[][] corners = {{-1, -1}, {1, -1}, {-1, 1}, {1, 1}};
        for (int[] c : corners) {
            if (!world.getBlockState(center.add(c[0], 1, c[1])).isOf(Blocks.GOLD_BLOCK)) {
                return false;
            }
        }
        return true;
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
