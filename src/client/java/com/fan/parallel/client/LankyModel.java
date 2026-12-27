package com.fan.parallel.client;

import com.fan.parallel.entity.ParallelEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

/** Высокая худая фигура с длинными руками. */
public class LankyModel<T extends ParallelEntity> extends SinglePartEntityModel<T> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public LankyModel(ModelPart root, boolean horns) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        head.getChild("right_horn").visible = horns;
        head.getChild("left_horn").visible = horns;
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData head = root.addChild("head",
                ModelPartBuilder.create().uv(0, 0).cuboid(-4f, -8f, -4f, 8f, 8f, 8f),
                ModelTransform.pivot(0f, -8f, 0f));
        head.addChild("right_horn",
                ModelPartBuilder.create().uv(32, 0).cuboid(-1f, -5f, -1f, 2f, 5f, 2f),
                ModelTransform.of(-3f, -8f, 0f, 0f, 0f, -0.4f));
        head.addChild("left_horn",
                ModelPartBuilder.create().uv(32, 0).cuboid(-1f, -5f, -1f, 2f, 5f, 2f),
                ModelTransform.of(3f, -8f, 0f, 0f, 0f, 0.4f));
        root.addChild("body",
                ModelPartBuilder.create().uv(0, 16).cuboid(-4f, 0f, -2f, 8f, 14f, 4f),
                ModelTransform.pivot(0f, -8f, 0f));
        root.addChild("right_arm",
                ModelPartBuilder.create().uv(24, 16).cuboid(-2f, -1f, -1f, 2f, 22f, 2f),
                ModelTransform.pivot(-4f, -7f, 0f));
        root.addChild("left_arm",
                ModelPartBuilder.create().uv(24, 16).cuboid(0f, -1f, -1f, 2f, 22f, 2f),
                ModelTransform.pivot(4f, -7f, 0f));
        root.addChild("right_leg",
                ModelPartBuilder.create().uv(32, 16).cuboid(-1f, 0f, -1f, 2f, 18f, 2f),
                ModelTransform.pivot(-2f, 6f, 0f));
        root.addChild("left_leg",
                ModelPartBuilder.create().uv(32, 16).cuboid(-1f, 0f, -1f, 2f, 18f, 2f),
                ModelTransform.pivot(2f, 6f, 0f));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public ModelPart getPart() {
        return root;
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress,
                          float headYaw, float headPitch) {
        head.yaw = headYaw * MathHelper.RADIANS_PER_DEGREE;
        head.pitch = headPitch * MathHelper.RADIANS_PER_DEGREE;
        head.roll = MathHelper.sin(animationProgress * 0.03f) * 0.12f;

        float swing = MathHelper.cos(limbAngle * 0.6f) * limbDistance;
        rightLeg.pitch = swing;
        leftLeg.pitch = -swing;

        float reach = entity.isAttacking() ? -1.3f : 0f;
        float breathe = MathHelper.sin(animationProgress * 0.07f) * 0.05f;
        rightArm.pitch = reach - swing * 0.7f;
        leftArm.pitch = reach + swing * 0.7f;
        rightArm.roll = 0.08f + breathe;
        leftArm.roll = -0.08f - breathe;
    }
}
