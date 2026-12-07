package com.madness.component;

import com.madness.Madness;
import com.mojang.serialization.Codec;
import net.minecraft.component.ComponentType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModComponents {

    public static final ComponentType<Integer> GILDED_EDGE = Registry.register(
        Registries.DATA_COMPONENT_TYPE,
        Identifier.of(Madness.MOD_ID, "gilded_edge"),
        ComponentType.<Integer>builder()
            .codec(Codec.INT)
            .packetCodec(PacketCodecs.VAR_INT)
            .build()
    );

    public static void registerModComponents() {
        Madness.LOGGER.info("Registering Mod Components for " + Madness.MOD_ID);
    }
}
