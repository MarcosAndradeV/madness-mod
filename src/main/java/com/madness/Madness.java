package com.madness;

import com.madness.block.ModBlocks;
import com.madness.component.ModComponents;
import com.madness.effect.InsanityHelper;
import com.madness.effect.ModEffects;
import com.madness.entity.ModEntities;
import com.madness.item.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Madness implements ModInitializer {
	public static final String MOD_ID = "madness";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModComponents.registerModComponents();
		ModEffects.registerModEffects();
		ModBlocks.registerModBlocks();
		ModEntities.registerModEntities();
		ModItems.registerModItems();
		InsanityHelper.register();
		LOGGER.info("Hello Fabric world!");
	}
}
