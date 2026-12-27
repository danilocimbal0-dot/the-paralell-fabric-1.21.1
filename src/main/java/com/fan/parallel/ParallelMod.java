package com.fan.parallel;

import com.fan.parallel.entity.ModEntities;
import com.fan.parallel.world.ParallelSpawner;
import com.fan.parallel.world.VirusEvent;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameRules;

public class ParallelMod implements ModInitializer {
    public static final String MOD_ID = "parallel";

    public static final GameRules.Key<GameRules.BooleanRule> SPAWNING = GameRuleRegistry.register(
            "parallelSpawning", GameRules.Category.SPAWNING, GameRuleFactory.createBooleanRule(true));

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModEntities.register();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ParallelSpawner.tick(server);
            VirusEvent.tick(server);
        });
    }
}
