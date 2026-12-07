package com.madness.entity.client;

import com.madness.entity.custom.MadnessRitualEntity;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;

public class MadnessRitualRenderer extends EntityRenderer<MadnessRitualEntity> {

    public MadnessRitualRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public boolean shouldRender(
        MadnessRitualEntity entity,
        Frustum frustum,
        double x,
        double y,
        double z
    ) {
        return false;
    }

    @Override
    public Identifier getTexture(MadnessRitualEntity entity) {
        return null;
    }
}
