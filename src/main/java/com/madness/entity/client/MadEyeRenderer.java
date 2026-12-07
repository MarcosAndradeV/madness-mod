package com.madness.entity.client;

import com.madness.Madness;
import com.madness.entity.custom.MadEyeEntity;
import com.madness.entity.custom.MadEyeModel;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.util.Identifier;

public class MadEyeRenderer extends MobEntityRenderer<MadEyeEntity, MadEyeModel> {

    private static final Identifier TEXTURE = Identifier.of(
        Madness.MOD_ID,
        "textures/entity/mad_eye.png"
    );
    private static final RenderLayer EYES_LAYER = RenderLayer.getEyes(
        Identifier.of(Madness.MOD_ID, "textures/entity/mad_eye_glow.png")
    );

    public MadEyeRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new MadEyeModel(ctx.getPart(MadEyeModel.MADEYE)), 0.35f);
        this.addFeature(new EyesFeatureRenderer<>(this) {
            @Override
            public RenderLayer getEyesTexture() {
                return EYES_LAYER;
            }
        });
    }

    @Override
    protected RenderLayer getRenderLayer(
        MadEyeEntity entity,
        boolean showBody,
        boolean translucent,
        boolean showOutline
    ) {
        if (entity.isHallucination() && showBody) {
            return RenderLayer.getItemEntityTranslucentCull(this.getTexture(entity));
        }
        return super.getRenderLayer(entity, showBody, translucent, showOutline);
    }

    @Override
    public Identifier getTexture(MadEyeEntity entity) {
        return TEXTURE;
    }
}
