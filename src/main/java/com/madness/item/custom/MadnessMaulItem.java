package com.madness.item.custom;

import com.madness.component.ModComponents;
import com.madness.effect.InsanityHelper;
import com.madness.effect.ModEffects;
import com.madness.entity.custom.MadEyeEntity;
import java.util.List;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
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

public class MadnessMaulItem extends MaceItem {

    private static final int SLAM_COOLDOWN_TICKS = 120;
    private static final double BASE_SLAM_RADIUS = 5.5;

    public MadnessMaulItem(Settings settings) {
        super(settings);
    }

    public static AttributeModifiersComponent createMaulAttributeModifiers() {
        return AttributeModifiersComponent.builder()
            .add(
                EntityAttributes.GENERIC_ATTACK_DAMAGE,
                new EntityAttributeModifier(
                    Item.BASE_ATTACK_DAMAGE_MODIFIER_ID,
                    9.0,
                    EntityAttributeModifier.Operation.ADD_VALUE
                ),
                AttributeModifierSlot.MAINHAND
            )
            .add(
                EntityAttributes.GENERIC_ATTACK_SPEED,
                new EntityAttributeModifier(
                    Item.BASE_ATTACK_SPEED_MODIFIER_ID,
                    -3.1,
                    EntityAttributeModifier.Operation.ADD_VALUE
                ),
                AttributeModifierSlot.MAINHAND
            )
            .build();
    }

    public static int getGildedEdgeLevel(ItemStack stack) {
        Integer lvl = stack.get(ModComponents.GILDED_EDGE);
        return lvl == null ? 0 : Math.max(0, Math.min(3, lvl));
    }

    @Override
    public boolean canRepair(ItemStack stack, ItemStack ingredient) {
        return ingredient.isOf(Items.GOLD_INGOT)
            || ingredient.isOf(Items.CRYING_OBSIDIAN)
            || super.canRepair(stack, ingredient);
    }

    @Override
    public float getBonusAttackDamage(
        Entity target,
        float baseAttackDamage,
        DamageSource damageSource
    ) {
        float bonus = super.getBonusAttackDamage(target, baseAttackDamage, damageSource);
        Entity attacker = damageSource.getAttacker();
        if (attacker instanceof LivingEntity livingAttacker
            && target instanceof LivingEntity livingTarget
            && livingTarget.hasStatusEffect(ModEffects.INSANITY)) {
            int level = getGildedEdgeLevel(livingAttacker.getMainHandStack());
            if (level > 0) {
                bonus += 2.0f * level;
            }
        }
        return bonus;
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.postHit(stack, target, attacker);
        if (!MaceItem.shouldDealAdditionalDamage(attacker)) {
            target.addVelocity(0.0, 0.35, 0.0);
            target.velocityModified = true;
        }
        int gildedLevel = getGildedEdgeLevel(stack);
        if (gildedLevel > 0) {
            InsanityHelper.addLevel(target, 1);
        }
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

        int gildedLevel = getGildedEdgeLevel(stack);
        double radius = BASE_SLAM_RADIUS + 0.5 * gildedLevel;
        boolean sneakLaunch = user.isSneaking();

        if (sneakLaunch) {
            user.addVelocity(0.0, 1.15, 0.0);
            user.velocityModified = true;
            user.fallDistance = 0.0f;
        }

        if (world instanceof ServerWorld serverWorld) {
            InsanityHelper.addBuildup(user, 35.0f);

            serverWorld.playSound(
                null,
                user.getBlockPos(),
                SoundEvents.ITEM_MACE_SMASH_GROUND_HEAVY,
                SoundCategory.PLAYERS,
                1.2f,
                sneakLaunch ? 1.05f : 0.85f
            );

            for (int i = 0; i < 36; i++) {
                double angle = (i / 36.0) * Math.PI * 2.0;
                for (double r = 1.5; r <= radius; r += 1.5) {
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

            Box area = user.getBoundingBox().expand(radius, 2.5, radius);
            List<LivingEntity> targets = serverWorld.getEntitiesByClass(
                LivingEntity.class,
                area,
                e -> e.isAlive()
                    && e != user
                    && !(e instanceof TameableEntity tame && tame.isOwner(user))
                    && user.squaredDistanceTo(e) <= radius * radius
            );

            for (LivingEntity target : targets) {
                float extra = (gildedLevel > 0 && target.hasStatusEffect(ModEffects.INSANITY))
                    ? 2.0f * gildedLevel
                    : 0.0f;
                target.damage(user.getDamageSources().playerAttack(user), 10.0f + extra);
                if (gildedLevel > 0) {
                    InsanityHelper.addLevel(target, 1);
                }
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
        int gildedLevel = getGildedEdgeLevel(stack);
        if (gildedLevel > 0) {
            String roman = switch (gildedLevel) {
                case 1 -> "I";
                case 2 -> "II";
                default -> "III";
            };
            tooltip.add(
                Text.translatable("item.madness.madness_maul.gilded_edge", roman)
                    .formatted(Formatting.YELLOW)
            );
        }
        tooltip.add(Text.translatable("item.madness.madness_maul.tooltip").formatted(Formatting.GOLD));
        tooltip.add(
            Text.translatable("item.madness.madness_maul.sneak_tooltip")
                .formatted(Formatting.DARK_PURPLE)
        );
    }
}
