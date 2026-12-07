package com.madness.item;

import com.madness.Madness;
import com.madness.block.ModBlocks;
import com.madness.entity.ModEntities;
import com.madness.item.custom.DarkEssenceItem;
import com.madness.item.custom.MadCoreItem;
import com.madness.item.custom.MadnessMaulItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class ModItems {

    public static final Item MAD_CORE = registerItem(
        "mad_core",
        new MadCoreItem(new Item.Settings().rarity(Rarity.RARE))
    );

    public static final Item DARK_ESSENCE = registerItem(
        "dark_essence",
        new DarkEssenceItem(new Item.Settings().rarity(Rarity.COMMON))
    );

    public static final Item MADNESS_MAUL = registerItem(
        "madness_maul",
        new MadnessMaulItem(
            new Item.Settings()
                .maxDamage(1561)
                .rarity(Rarity.EPIC)
                .fireproof()
                .attributeModifiers(MadnessMaulItem.createMaulAttributeModifiers())
        )
    );

    public static final Item MAD_EYE_SPAWN_EGG = registerItem(
        "mad_eye_spawn_egg",
        new SpawnEggItem(
            ModEntities.MADEYE,
            0x111018,
            0xE5C158,
            new Item.Settings()
        )
    );

    public static final Item MAD_MAN_SPAWN_EGG = registerItem(
        "mad_man_spawn_egg",
        new SpawnEggItem(
            ModEntities.MADMAN,
            0x2D1342,
            0xFF9F1C,
            new Item.Settings()
        )
    );

    public static final ItemGroup MADNESS_GROUP = Registry.register(
        Registries.ITEM_GROUP,
        Identifier.of(Madness.MOD_ID, "madness"),
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(MAD_CORE))
            .displayName(Text.translatable("itemGroup.madness.madness"))
            .entries((displayContext, entries) -> {
                entries.add(DARK_ESSENCE);
                entries.add(MAD_CORE);
                entries.add(MADNESS_MAUL);
                entries.add(ModBlocks.GILDED_CRYING_OBSIDIAN);
                entries.add(MAD_EYE_SPAWN_EGG);
                entries.add(MAD_MAN_SPAWN_EGG);
            })
            .build()
    );

    private static Item registerItem(String name, Item item) {
        return Registry.register(
            Registries.ITEM,
            Identifier.of(Madness.MOD_ID, name),
            item
        );
    }

    public static void registerModItems() {
        Madness.LOGGER.info("Registering Mod Items for " + Madness.MOD_ID);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(MAD_CORE);
            entries.add(DARK_ESSENCE);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries ->
            entries.add(ModBlocks.GILDED_CRYING_OBSIDIAN)
        );
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries ->
            entries.add(MADNESS_MAUL)
        );
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> {
            entries.add(MAD_EYE_SPAWN_EGG);
            entries.add(MAD_MAN_SPAWN_EGG);
        });
    }
}
