package com.fan.parallel.client;

import com.fan.parallel.ParallelMod;
import com.fan.parallel.entity.AnguishEntity;
import com.fan.parallel.entity.ParallelEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class LankyRenderer<T extends ParallelEntity> extends MobEntityRenderer<T, LankyModel<T>> {
    private static final Identifier CRACKED = ParallelMod.id("textures/entity/anguish_cracked.png");

    private final Identifier texture;
    private final float scale;

    public LankyRenderer(EntityRendererFactory.Context context, String name, float scale, boolean horns) {
        super(context, new LankyModel<>(context.getPart(ParallelClient.HUMANOID), horns), 0.4f * scale);
        this.texture = ParallelMod.id("textures/entity/" + name + ".png");
        this.scale = scale;
        RenderLayer eyes = RenderLayer.getEyes(ParallelMod.id("textures/entity/" + name + "_eyes.png"));
        addFeature(new EyesFeatureRenderer<T, LankyModel<T>>(this) {
            @Override
            public RenderLayer getEyesTexture() {
                return eyes;
            }
        });
    }

    @Override
    public Identifier getTexture(T entity) {
        if (entity instanceof AnguishEntity anguish && anguish.isCracked()) {
            return CRACKED;
        }
        return texture;
    }

    @Override
    protected void scale(T entity, MatrixStack matrices, float amount) {
        matrices.scale(scale, scale, scale);
    }
}
