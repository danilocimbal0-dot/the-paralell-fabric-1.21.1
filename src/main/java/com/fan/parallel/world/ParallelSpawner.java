package com.fan.parallel.world;

import com.fan.parallel.ParallelMod;
import com.fan.parallel.entity.ModEntities;
import com.fan.parallel.entity.ParallelEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;

/** Редкий ночной спавн вдали от игрока. В холодных биомах твари не появляются. */
public final class ParallelSpawner {
    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 600 != 0) {
            return;
        }
        ServerWorld world = server.getOverworld();
        if (!world.getGameRules().getBoolean(ParallelMod.SPAWNING)
                || world.getDifficulty() == Difficulty.PEACEFUL
                || !world.isNight()
                || world.getTimeOfDay() < 24000) { // первая ночь спокойная
            return;
        }
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isCreative() || player.isSpectator() || world.random.nextFloat() > 0.2f) {
                continue;
            }
            if (!world.getEntitiesByClass(ParallelEntity.class, player.getBoundingBox().expand(96.0),
                    e -> true).isEmpty()) {
                continue;
            }
            spawnNear(world, player, pick(world.random));
        }
    }

    private static EntityType<? extends MobEntity> pick(Random random) {
        int roll = random.nextInt(100);
        if (roll < 45) return ModEntities.STALKER;
        if (roll < 65) return ModEntities.CRAWLER;
        if (roll < 77) return ModEntities.CULLER;
        if (roll < 87) return ModEntities.ANGUISH;
        if (roll < 96) return ModEntities.TORMENTOR;
        return ModEntities.INFLUENCE;
    }

    private static void spawnNear(ServerWorld world, ServerPlayerEntity player,
                                  EntityType<? extends MobEntity> type) {
        for (int attempt = 0; attempt < 10; attempt++) {
            double angle = world.random.nextDouble() * Math.PI * 2;
            double distance = 32 + world.random.nextInt(17);
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
            if (!world.isChunkLoaded(x >> 4, z >> 4)) {
                continue;
            }
            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (world.getBiome(pos).value().getTemperature() < 0.3f
                    || !world.getFluidState(pos.down()).isEmpty()
                    || !world.isSpaceEmpty(type.getDimensions().getBoxAt(x + 0.5, y, z + 0.5))) {
                continue;
            }
            MobEntity entity = type.create(world);
            if (entity == null) {
                return;
            }
            entity.refreshPositionAndAngles(x + 0.5, y, z + 0.5, world.random.nextFloat() * 360f, 0f);
            world.spawnEntity(entity);
            return;
        }
    }
}
