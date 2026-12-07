package com.madness.block;

import com.madness.Madness;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public class ModBlocks {

    public static final Block GILDED_CRYING_OBSIDIAN = registerBlock(
        "gilded_crying_obsidian",
        new GildedCryingObsidianBlock(
            AbstractBlock.Settings.copy(Blocks.CRYING_OBSIDIAN)
                .strength(50.0f, 1200.0f)
                .requiresTool()
                .luminance(state -> 10)
                .sounds(BlockSoundGroup.STONE)
        )
    );

    public static final BlockEntityType<GildedCryingObsidianBlockEntity> GILDED_CRYING_OBSIDIAN_ENTITY =
        Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(Madness.MOD_ID, "gilded_crying_obsidian"),
            BlockEntityType.Builder.create(
                GildedCryingObsidianBlockEntity::new,
                GILDED_CRYING_OBSIDIAN
            ).build()
        );

    private static Block registerBlock(String name, Block block) {
        Identifier id = Identifier.of(Madness.MOD_ID, name);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return Registry.register(Registries.BLOCK, id, block);
    }

    public static void registerModBlocks() {
        Madness.LOGGER.info("Registering Mod Blocks for " + Madness.MOD_ID);
    }
}
