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

public class MadmanModel extends SinglePartEntityModel<MadmanEntity> {

    public static final EntityModelLayer MADMAN = new EntityModelLayer(
        Identifier.of(Madness.MOD_ID, "mad_man"),
        "main"
    );

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public MadmanModel(ModelPart root) {
        this.root = root.getChild("root");
        this.head = this.root.getChild("head");
        this.body = this.root.getChild("body");
        this.leftArm = this.root.getChild("left_arm");
        this.rightArm = this.root.getChild("right_arm");
        this.leftLeg = this.root.getChild("left_leg");
        this.rightLeg = this.root.getChild("right_leg");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();

        ModelPartData root = modelPartData.addChild(
            "root",
            ModelPartBuilder.create(),
            ModelTransform.NONE
        );

        root.addChild(
            "head",
            ModelPartBuilder.create()
                .uv(0, 52)
                .cuboid(-12.0F, -24.0F, -12.0F, 24.0F, 24.0F, 24.0F, new Dilation(0.0F))
                .uv(64, 100)
                .cuboid(8.0F, -32.0F, -4.0F, 8.0F, 12.0F, 8.0F, new Dilation(0.0F))
                .uv(160, 32)
                .cuboid(-16.0F, -32.0F, -4.0F, 8.0F, 12.0F, 8.0F, new Dilation(0.0F))
                .uv(96, 152)
                .cuboid(-8.0F, -4.0F, -16.0F, 16.0F, 12.0F, 8.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, -24.0F, 0.0F)
        );

        root.addChild(
            "body",
            ModelPartBuilder.create()
                .uv(0, 0)
                .cuboid(-16.0F, 0.0F, -8.0F, 32.0F, 32.0F, 20.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, -24.0F, 0.0F)
        );

        root.addChild(
            "left_arm",
            ModelPartBuilder.create()
                .uv(96, 52)
                .cuboid(0.0F, -10.0F, -12.0F, 12.0F, 16.0F, 24.0F, new Dilation(0.0F))
                .uv(64, 120)
                .cuboid(4.0F, -18.0F, -4.0F, 4.0F, 8.0F, 4.0F, new Dilation(0.0F))
                .uv(80, 120)
                .cuboid(4.0F, -18.0F, 4.0F, 4.0F, 8.0F, 4.0F, new Dilation(0.0F))
                .uv(0, 132)
                .cuboid(0.0F, 6.0F, -6.0F, 12.0F, 24.0F, 12.0F, new Dilation(0.0F))
                .uv(0, 168)
                .cuboid(16.0F, -6.0F, -2.0F, 4.0F, 32.0F, 4.0F, new Dilation(0.0F))
                .uv(0, 100)
                .cuboid(16.0F, -14.0F, -8.0F, 16.0F, 16.0F, 16.0F, new Dilation(0.0F)),
            ModelTransform.pivot(16.0F, -22.0F, 0.0F)
        );

        root.addChild(
            "right_arm",
            ModelPartBuilder.create()
                .uv(96, 92)
                .cuboid(-12.0F, -10.0F, -12.0F, 12.0F, 16.0F, 24.0F, new Dilation(0.0F))
                .uv(168, 0)
                .cuboid(-8.0F, -18.0F, -4.0F, 4.0F, 8.0F, 4.0F, new Dilation(0.0F))
                .uv(168, 12)
                .cuboid(-8.0F, -18.0F, 4.0F, 4.0F, 8.0F, 4.0F, new Dilation(0.0F))
                .uv(48, 132)
                .cuboid(-12.0F, 6.0F, -6.0F, 12.0F, 24.0F, 12.0F, new Dilation(0.0F))
                .uv(16, 168)
                .cuboid(-20.0F, -6.0F, -2.0F, 4.0F, 32.0F, 4.0F, new Dilation(0.0F))
                .uv(104, 0)
                .cuboid(-32.0F, -14.0F, -8.0F, 16.0F, 16.0F, 16.0F, new Dilation(0.0F)),
            ModelTransform.pivot(-16.0F, -22.0F, 0.0F)
        );

        root.addChild(
            "left_leg",
            ModelPartBuilder.create()
                .uv(152, 132)
                .cuboid(-4.0F, 0.0F, -6.0F, 8.0F, 12.0F, 12.0F, new Dilation(0.0F))
                .uv(104, 32)
                .cuboid(-6.0F, 12.0F, -12.0F, 12.0F, 4.0F, 16.0F, new Dilation(0.0F)),
            ModelTransform.pivot(8.0F, 8.0F, 0.0F)
        );

        root.addChild(
            "right_leg",
            ModelPartBuilder.create()
                .uv(144, 156)
                .cuboid(-4.0F, 0.0F, -6.0F, 8.0F, 12.0F, 12.0F, new Dilation(0.0F))
                .uv(96, 132)
                .cuboid(-6.0F, 12.0F, -12.0F, 12.0F, 4.0F, 16.0F, new Dilation(0.0F)),
            ModelTransform.pivot(-8.0F, 8.0F, 0.0F)
        );

        return TexturedModelData.of(modelData, 256, 256);
    }

    @Override
    public void setAngles(
        MadmanEntity entity,
        float limbAngle,
        float limbDistance,
        float animationProgress,
        float headYaw,
        float headPitch
    ) {
        this.head.yaw = headYaw * ((float) Math.PI / 180.0F);
        this.head.pitch = headPitch * ((float) Math.PI / 180.0F);
        this.head.roll = 0.0F;

        float stride = MathHelper.cos(limbAngle * 0.55F) * 0.75F * limbDistance;
        this.leftLeg.pitch = -stride;
        this.rightLeg.pitch = stride;

        float breathe = MathHelper.sin(animationProgress * 0.08F) * 0.04F;
        this.leftArm.pitch = stride * 0.6F + breathe;
        this.rightArm.pitch = -stride * 0.6F - breathe;
        this.leftArm.roll = -0.05F - breathe * 0.5F;
        this.rightArm.roll = 0.05F + breathe * 0.5F;
        this.body.pitch = 0.0F;

        int emerge = entity.getEmergenceTicks();
        if (emerge > 0) {
            float t = emerge / 35.0F;
            this.head.pitch = -0.45F * t;
            this.leftArm.roll = -0.55F * t;
            this.rightArm.roll = 0.55F * t;
            this.leftArm.pitch = -0.8F * t;
            this.rightArm.pitch = -0.8F * t;
            return;
        }

        int stagger = entity.getStaggerTicks();
        if (stagger > 0) {
            float wobble = MathHelper.sin(animationProgress * 0.5F) * 0.08F;
            this.head.pitch = 0.55F;
            this.head.roll = wobble;
            this.body.pitch = 0.25F;
            this.leftArm.pitch = 0.45F + wobble;
            this.rightArm.pitch = 0.45F - wobble;
            this.leftArm.roll = -0.25F;
            this.rightArm.roll = 0.25F;
            return;
        }

        int pull = entity.getPullTicks();
        if (pull > 0) {
            float p = pull / 18.0F;
            this.rightArm.pitch = -1.6F * MathHelper.sin(p * (float) Math.PI);
            this.leftArm.pitch = -0.6F * p;
            this.body.pitch = 0.12F * p;
            return;
        }

        int slam = entity.getSlamTicks();
        if (slam > 0) {
            if (slam > 8) {
                float windup = MathHelper.clamp((30 - slam) / 14.0F, 0.0F, 1.0F);
                this.leftArm.pitch = -2.35F * windup;
                this.rightArm.pitch = -2.35F * windup;
                this.body.pitch = -0.12F * windup;
            } else {
                float impact = slam / 8.0F;
                this.leftArm.pitch = MathHelper.lerp(impact, 0.0F, 0.75F);
                this.rightArm.pitch = MathHelper.lerp(impact, 0.0F, 0.75F);
                this.body.pitch = 0.18F * impact;
            }
            return;
        }

        int atk = entity.getAttackTicks();
        if (atk > 0) {
            float progress = 1.0F - (atk / 12.0F);
            float swing = MathHelper.sin(progress * (float) Math.PI);
            this.rightArm.pitch = -2.1F * swing;
            this.leftArm.pitch = -0.6F * swing;
        }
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
