package com.fan.parallel.client;

import com.fan.parallel.ParallelMod;
import com.fan.parallel.entity.CrawlerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.util.Identifier;

public class CrawlerRenderer extends MobEntityRenderer<CrawlerEntity, CrawlerModel> {
    private static final Identifier TEXTURE = ParallelMod.id("textures/entity/quadrupedal_stalker.png");
    private static final RenderLayer EYES =
            RenderLayer.getEyes(ParallelMod.id("textures/entity/quadrupedal_stalker_eyes.png"));

    public CrawlerRenderer(EntityRendererFactory.Context context) {
        super(context, new CrawlerModel(context.getPart(ParallelClient.CRAWLER)), 0.6f);
        addFeature(new EyesFeatureRenderer<CrawlerEntity, CrawlerModel>(this) {
            @Override
            public RenderLayer getEyesTexture() {
                return EYES;
            }
        });
    }

    @Override
    public Identifier getTexture(CrawlerEntity entity) {
        return TEXTURE;
    }
}
