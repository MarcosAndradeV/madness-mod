package com.madness.item.custom;

import com.madness.entity.custom.MadEyeEntity;
import com.madness.item.ModItems;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class MadnessMaulItem extends SwordItem {

    private static final int SLAM_COOLDOWN_TICKS = 120;
    private static final double SLAM_RADIUS = 5.5;

    public MadnessMaulItem(ToolMaterial toolMaterial, Settings settings) {
        super(toolMaterial, settings);
    }

    @Override
    public boolean canRepair(ItemStack stack, ItemStack ingredient) {
        return ingredient.isOf(Items.GOLD_INGOT)
            || ingredient.isOf(Items.CRYING_OBSIDIAN)
            || ingredient.isOf(ModItems.MAD_CORE)
            || super.canRepair(stack, ingredient);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.postHit(stack, target, attacker);
        target.addVelocity(0.0, 0.35, 0.0);
        target.velocityModified = true;
        if (attacker.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(
                MadEyeEntity.GOLD_DUST,
                target.getX(),
                target.getBodyY(0.5),
                target.getZ(),
                8,
                0.25,
                0.25,
                0.25,
                0.06
            );
        }
        return result;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.getItemCooldownManager().isCoolingDown(this)) {
            return TypedActionResult.fail(stack);
        }

        user.getItemCooldownManager().set(this, SLAM_COOLDOWN_TICKS);
        user.swingHand(hand, true);

        if (world instanceof ServerWorld serverWorld) {
            serverWorld.playSound(
                null,
                user.getBlockPos(),
                SoundEvents.ITEM_MACE_SMASH_GROUND_HEAVY,
                SoundCategory.PLAYERS,
                1.2f,
                0.85f
            );

            for (int i = 0; i < 36; i++) {
                double angle = (i / 36.0) * Math.PI * 2.0;
                for (double r = 1.5; r <= SLAM_RADIUS; r += 1.5) {
                    serverWorld.spawnParticles(
                        (i % 2 == 0) ? MadEyeEntity.GOLD_DUST : MadEyeEntity.VOID_DUST,
                        user.getX() + Math.cos(angle) * r,
                        user.getY() + 0.25,
                        user.getZ() + Math.sin(angle) * r,
                        1,
                        0.08,
                        0.12,
                        0.08,
                        0.03
                    );
                }
            }
            serverWorld.spawnParticles(
                ParticleTypes.EXPLOSION,
                user.getX(),
                user.getY() + 0.5,
                user.getZ(),
                2,
                0.4,
                0.2,
                0.4,
                0.0
            );

            Box area = user.getBoundingBox().expand(SLAM_RADIUS, 2.5, SLAM_RADIUS);
            List<LivingEntity> targets = serverWorld.getEntitiesByClass(
                LivingEntity.class,
                area,
                e -> e.isAlive()
                    && e != user
                    && !(e instanceof TameableEntity tame && tame.isOwner(user))
                    && user.squaredDistanceTo(e) <= SLAM_RADIUS * SLAM_RADIUS
            );

            for (LivingEntity target : targets) {
                target.damage(user.getDamageSources().playerAttack(user), 10.0f);
                Vec3d push = target.getPos().subtract(user.getPos());
                double horizLen = Math.hypot(push.x, push.z);
                double nx = horizLen > 0.001 ? push.x / horizLen : 0.0;
                double nz = horizLen > 0.001 ? push.z / horizLen : 0.0;
                target.addVelocity(nx * 0.45, 1.25, nz * 0.45);
                target.velocityModified = true;
            }

            stack.damage(2, user, LivingEntity.getSlotForHand(hand));
        }

        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(
        ItemStack stack,
        TooltipContext context,
        List<Text> tooltip,
        TooltipType type
    ) {
        tooltip.add(Text.translatable("item.madness.madness_maul.tooltip").formatted(Formatting.GOLD));
    }
}
