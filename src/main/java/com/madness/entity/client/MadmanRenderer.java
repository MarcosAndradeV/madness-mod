package com.madness.entity.client;

import com.madness.Madness;
import com.madness.entity.custom.MadmanEntity;
import com.madness.entity.custom.MadmanModel;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.util.Identifier;

public class MadmanRenderer extends MobEntityRenderer<MadmanEntity, MadmanModel> {

    private static final Identifier TEXTURE = Identifier.of(
        Madness.MOD_ID,
        "textures/entity/mad_man.png"
    );
    private static final RenderLayer EYES_LAYER = RenderLayer.getEyes(
        Identifier.of(Madness.MOD_ID, "textures/entity/mad_man_glow.png")
    );

    public MadmanRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new MadmanModel(ctx.getPart(MadmanModel.MADMAN)), 1.3f);
        this.addFeature(new EyesFeatureRenderer<>(this) {
            @Override
            public RenderLayer getEyesTexture() {
                return EYES_LAYER;
            }
        });
    }

    @Override
    public Identifier getTexture(MadmanEntity entity) {
        return TEXTURE;
    }
}
