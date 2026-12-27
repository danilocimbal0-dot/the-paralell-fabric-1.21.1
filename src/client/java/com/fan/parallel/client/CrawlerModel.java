package com.fan.parallel.client;

import com.fan.parallel.entity.CrawlerEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

public class CrawlerModel extends SinglePartEntityModel<CrawlerEntity> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightFront;
    private final ModelPart leftFront;
    private final ModelPart rightBack;
    private final ModelPart leftBack;

    public CrawlerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightFront = root.getChild("right_front");
        this.leftFront = root.getChild("left_front");
        this.rightBack = root.getChild("right_back");
        this.leftBack = root.getChild("left_back");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("head",
                ModelPartBuilder.create().uv(0, 0).cuboid(-4f, -4f, -8f, 8f, 8f, 8f),
                ModelTransform.pivot(0f, 9f, -9f));
        root.addChild("body",
                ModelPartBuilder.create().uv(0, 16).cuboid(-4f, -3f, -9f, 8f, 6f, 18f),
                ModelTransform.pivot(0f, 10f, 0f));
        leg(root, "right_front", -5f, -7f);
        leg(root, "left_front", 5f, -7f);
        leg(root, "right_back", -5f, 7f);
        leg(root, "left_back", 5f, 7f);
        return TexturedModelData.of(data, 64, 64);
    }

    private static void leg(ModelPartData root, String name, float x, float z) {
        root.addChild(name,
                ModelPartBuilder.create().uv(52, 0).cuboid(-1f, 0f, -1f, 2f, 14f, 2f),
                ModelTransform.pivot(x, 10f, z));
    }

    @Override
    public ModelPart getPart() {
        return root;
    }

    @Override
    public void setAngles(CrawlerEntity entity, float limbAngle, float limbDistance, float animationProgress,
                          float headYaw, float headPitch) {
        head.yaw = headYaw * MathHelper.RADIANS_PER_DEGREE;
        head.pitch = headPitch * MathHelper.RADIANS_PER_DEGREE;
        float swing = MathHelper.cos(limbAngle * 0.8f) * limbDistance;
        rightFront.pitch = swing;
        leftBack.pitch = swing;
        leftFront.pitch = -swing;
        rightBack.pitch = -swing;
    }
}
