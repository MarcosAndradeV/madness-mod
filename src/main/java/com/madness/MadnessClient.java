package com.madness;

import com.madness.client.MadnessHudOverlay;
import com.madness.entity.ModEntities;
import com.madness.entity.client.MadEyeRenderer;
import com.madness.entity.client.MadmanRenderer;
import com.madness.entity.client.MadnessRitualRenderer;
import com.madness.entity.custom.MadEyeModel;
import com.madness.entity.custom.MadmanModel;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class MadnessClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(ModEntities.MADEYE, MadEyeRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(MadEyeModel.MADEYE, MadEyeModel::getTexturedModelData);

		EntityRendererRegistry.register(ModEntities.MADMAN, MadmanRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(MadmanModel.MADMAN, MadmanModel::getTexturedModelData);

		EntityRendererRegistry.register(ModEntities.RITUAL, MadnessRitualRenderer::new);
		HudRenderCallback.EVENT.register(new MadnessHudOverlay());
	}
}
