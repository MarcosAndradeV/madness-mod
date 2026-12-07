package com.madness.effect;

import com.madness.Madness;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public class ModEffects {

    public static final RegistryEntry<StatusEffect> INSANITY = Registry.registerReference(
        Registries.STATUS_EFFECT,
        Identifier.of(Madness.MOD_ID, "insanity"),
        new InsanityEffect()
    );

    public static void registerModEffects() {
        Madness.LOGGER.info("Registering Mod Effects for " + Madness.MOD_ID);
    }
}
