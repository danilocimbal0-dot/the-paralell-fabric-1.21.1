package com.fan.parallel.world;

import com.fan.parallel.ParallelMod;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.Difficulty;

/**
 * Вирус никогда не появляется во плоти: изредка он «сливает» в чат
 * игровые данные (координаты и предмет в руке). Настоящие данные не читаются.
 */
public final class VirusEvent {
    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 1200 != 600) {
            return;
        }
        ServerWorld world = server.getOverworld();
        if (!world.getGameRules().getBoolean(ParallelMod.SPAWNING)
                || world.getDifficulty() == Difficulty.PEACEFUL
                || !world.isNight()) {
            return;
        }
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (world.random.nextFloat() > 0.03f) {
                continue;
            }
            Text leak = Text.translatable("message.parallel.virus",
                            player.getName(),
                            player.getBlockX(), player.getBlockY(), player.getBlockZ(),
                            player.getMainHandStack().getName())
                    .formatted(Formatting.GREEN);
            server.getPlayerManager().broadcast(leak, false);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE,
                    SoundCategory.HOSTILE, 0.4f, 1.8f);
        }
    }
}
