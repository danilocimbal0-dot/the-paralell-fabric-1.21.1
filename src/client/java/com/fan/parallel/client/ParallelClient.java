package com.fan.parallel.client;

import com.fan.parallel.ParallelMod;
import com.fan.parallel.entity.ModEntities;
import com.fan.parallel.entity.ParallelEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.entity.EntityType;

public class ParallelClient implements ClientModInitializer {
    public static final EntityModelLayer HUMANOID = new EntityModelLayer(ParallelMod.id("humanoid"), "main");
    public static final EntityModelLayer CRAWLER = new EntityModelLayer(ParallelMod.id("crawler"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(HUMANOID, LankyModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(CRAWLER, CrawlerModel::getTexturedModelData);

        lanky(ModEntities.STALKER, "stalker", 0.92f, false);
        lanky(ModEntities.TORMENTOR, "tormentor", 1.48f, true);
        lanky(ModEntities.INFLUENCE, "entity_of_influence", 4.0f, true);
        lanky(ModEntities.CULLER, "despair_culler", 1.04f, false);
        lanky(ModEntities.ANGUISH, "anguish", 0.88f, false);

        EntityRendererRegistry.register(ModEntities.CRAWLER, context -> new CrawlerRenderer(context));
    }

    private static <T extends ParallelEntity> void lanky(EntityType<T> type, String name, float scale, boolean horns) {
        EntityRendererRegistry.register(type, context -> new LankyRenderer<>(context, name, scale, horns));
    }
}
