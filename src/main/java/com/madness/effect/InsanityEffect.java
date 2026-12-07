package com.madness.effect;

import com.madness.Madness;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.util.Identifier;

public class InsanityEffect extends StatusEffect {

    public static final Identifier FRENZY_MODIFIER_ID = Identifier.of(
        Madness.MOD_ID,
        "insanity_frenzy"
    );
    private static final EntityAttributeModifier FRENZY_MODIFIER = new EntityAttributeModifier(
        FRENZY_MODIFIER_ID,
        0.35,
        EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
    );

    public InsanityEffect() {
        super(StatusEffectCategory.HARMFUL, 0x9C4DCC);
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return amplifier >= 3 && duration % 40 == 0;
    }

    @Override
    public boolean applyUpdateEffect(LivingEntity entity, int amplifier) {
        if (amplifier >= 3 && !entity.getWorld().isClient && entity.getHealth() > 2.0f) {
            float dmg = Math.min(1.0f, entity.getHealth() - 2.0f);
            if (dmg > 0.0f) {
                entity.damage(entity.getDamageSources().magic(), dmg);
            }
        }
        return true;
    }

    @Override
    public void onApplied(LivingEntity entity, int amplifier) {
        super.onApplied(entity, amplifier);
        syncFrenzyModifier(entity, amplifier >= 3);
    }

    @Override
    public void onRemoved(AttributeContainer attributeContainer) {
        super.onRemoved(attributeContainer);
        EntityAttributeInstance instance = attributeContainer.getCustomInstance(
            EntityAttributes.GENERIC_ATTACK_DAMAGE
        );
        if (instance != null) {
            instance.removeModifier(FRENZY_MODIFIER_ID);
        }
    }

    public static void syncFrenzyModifier(LivingEntity entity, boolean active) {
        EntityAttributeInstance instance = entity.getAttributeInstance(
            EntityAttributes.GENERIC_ATTACK_DAMAGE
        );
        if (instance == null) {
            return;
        }
        if (active) {
            if (!instance.hasModifier(FRENZY_MODIFIER_ID)) {
                instance.addTemporaryModifier(FRENZY_MODIFIER);
            }
        } else {
            instance.removeModifier(FRENZY_MODIFIER_ID);
        }
    }
}
