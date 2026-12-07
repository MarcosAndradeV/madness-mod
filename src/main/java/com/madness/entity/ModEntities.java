package com.madness.entity;

import com.madness.Madness;
import com.madness.entity.custom.MadEyeEntity;
import com.madness.entity.custom.MadmanEntity;
import com.madness.entity.custom.MadnessRitualEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.BiomeKeys;

public class ModEntities {

    public static final EntityType<MadmanEntity> MADMAN = Registry.register(
        Registries.ENTITY_TYPE,
        Identifier.of(Madness.MOD_ID, "mad_man"),
        EntityType.Builder.<MadmanEntity>create(
            MadmanEntity::new,
            SpawnGroup.MONSTER
        )
            .dimensions(2.2f, 4.8f)
            .makeFireImmune()
            .build()
    );

    public static final EntityType<MadEyeEntity> MADEYE = Registry.register(
        Registries.ENTITY_TYPE,
        Identifier.of(Madness.MOD_ID, "mad_eye"),
        EntityType.Builder.<MadEyeEntity>create(
            MadEyeEntity::new,
            SpawnGroup.MONSTER
        )
            .dimensions(0.85f, 0.85f)
            .makeFireImmune()
            .build()
    );

    public static final EntityType<MadnessRitualEntity> RITUAL = Registry.register(
        Registries.ENTITY_TYPE,
        Identifier.of(Madness.MOD_ID, "ritual"),
        EntityType.Builder.<MadnessRitualEntity>create(
            MadnessRitualEntity::new,
            SpawnGroup.MISC
        )
            .dimensions(0.5f, 0.5f)
            .makeFireImmune()
            .build()
    );

    public static void registerModEntities() {
        Madness.LOGGER.info("Registering Mod Entities for " + Madness.MOD_ID);

        FabricDefaultAttributeRegistry.register(MADEYE, MadEyeEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(MADMAN, MadmanEntity.createAttributes());

        SpawnRestriction.register(
            MADEYE,
            SpawnLocationTypes.UNRESTRICTED,
            Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
            MadEyeEntity::canMadEyeSpawn
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.foundInOverworld(),
            SpawnGroup.MONSTER,
            MADEYE,
            18,
            1,
            2
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.includeByKey(BiomeKeys.NETHER_WASTES, BiomeKeys.SOUL_SAND_VALLEY),
            SpawnGroup.MONSTER,
            MADEYE,
            8,
            1,
            2
        );
    }
}
