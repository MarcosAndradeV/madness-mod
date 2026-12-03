package com.madness.entity.custom;

import com.madness.Madness;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class MadEyeModel extends SinglePartEntityModel<MadEyeEntity> {

    public static final EntityModelLayer MADEYE = new EntityModelLayer(
        Identifier.of(Madness.MOD_ID, "mad_eye"),
        "main"
    );

    private final ModelPart root;
    private final ModelPart eyeCore;
    private final ModelPart outerRing;
    private final ModelPart orbitShards;

    public MadEyeModel(ModelPart root) {
        this.root = root.getChild("root");
        this.eyeCore = this.root.getChild("eye_core");
        this.outerRing = this.root.getChild("outer_ring");
        this.orbitShards = this.root.getChild("orbit_shards");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();

        ModelPartData root = modelPartData.addChild(
            "root",
            ModelPartBuilder.create(),
            ModelTransform.pivot(0.0F, 14.0F, 0.0F)
        );

        root.addChild(
            "eye_core",
            ModelPartBuilder.create()
                .uv(0, 0)
                .cuboid(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F, new Dilation(0.0F)),
            ModelTransform.NONE
        );

        root.addChild(
            "outer_ring",
            ModelPartBuilder.create()
                .uv(0, 22)
                .cuboid(-8.0F, -1.0F, -8.0F, 16.0F, 2.0F, 2.0F, new Dilation(0.0F))
                .uv(0, 22)
                .cuboid(-8.0F, -1.0F, 6.0F, 16.0F, 2.0F, 2.0F, new Dilation(0.0F))
                .uv(0, 28)
                .cuboid(-8.0F, -1.0F, -8.0F, 2.0F, 2.0F, 16.0F, new Dilation(0.0F))
                .uv(0, 28)
                .cuboid(6.0F, -1.0F, -8.0F, 2.0F, 2.0F, 16.0F, new Dilation(0.0F)),
            ModelTransform.NONE
        );

        root.addChild(
            "orbit_shards",
            ModelPartBuilder.create()
                .uv(42, 0)
                .cuboid(7.5F, -4.5F, 7.5F, 3.0F, 5.0F, 3.0F, new Dilation(0.0F))
                .uv(42, 0)
                .cuboid(-10.5F, -1.0F, 7.5F, 3.0F, 5.0F, 3.0F, new Dilation(0.0F))
                .uv(42, 0)
                .cuboid(7.5F, -1.0F, -10.5F, 3.0F, 5.0F, 3.0F, new Dilation(0.0F))
                .uv(42, 0)
                .cuboid(-10.5F, -4.5F, -10.5F, 3.0F, 5.0F, 3.0F, new Dilation(0.0F)),
            ModelTransform.NONE
        );

        return TexturedModelData.of(modelData, 64, 64);
    }

    @Override
    public void setAngles(
        MadEyeEntity entity,
        float limbSwing,
        float limbSwingAmount,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        this.root.pivotY = 14.0F + MathHelper.sin(ageInTicks * 0.12F) * 1.6F;

        this.eyeCore.yaw = netHeadYaw * ((float) Math.PI / 180.0F);
        this.eyeCore.pitch = headPitch * ((float) Math.PI / 180.0F);

        this.outerRing.yaw = ageInTicks * 0.04F;
        this.outerRing.roll = 0.25F + MathHelper.sin(ageInTicks * 0.07F) * 0.15F;

        float shardSpeed = entity.isCharging() ? 0.24F : 0.08F;
        this.orbitShards.yaw = -ageInTicks * shardSpeed;
        this.orbitShards.pitch = MathHelper.cos(ageInTicks * 0.09F) * 0.12F;
    }

    @Override
    public void render(
        MatrixStack matrices,
        VertexConsumer vertexConsumer,
        int light,
        int overlay,
        int color
    ) {
        this.root.render(matrices, vertexConsumer, light, overlay, color);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }
}
