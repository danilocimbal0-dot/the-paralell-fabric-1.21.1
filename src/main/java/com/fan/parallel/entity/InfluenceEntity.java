package com.fan.parallel.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

/** Сущность влияния: сама не убивает, но приводит других тварей в бешенство. */
public class InfluenceEntity extends ParallelEntity {
    private int whisperCooldown;

    public InfluenceEntity(EntityType<? extends InfluenceEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (whisperCooldown > 0) {
            whisperCooldown--;
        }
        if (age % 40 != 0) {
            return;
        }
        for (ParallelEntity other : getWorld().getEntitiesByClass(ParallelEntity.class,
                getBoundingBox().expand(80.0), e -> e != this && !(e instanceof InfluenceEntity))) {
            other.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 100, 1));
            other.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 100, 1));
        }
        for (PlayerEntity player : getWorld().getPlayers()) {
            if (whisperCooldown == 0 && squaredDistanceTo(player) < 64 * 64 && isSeenBy(player)) {
                whisperCooldown = 600;
                player.sendMessage(Text.translatable("message.parallel.influence")
                        .formatted(Formatting.DARK_PURPLE, Formatting.ITALIC), false);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 160, 0));
                soundAt(player, SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE, 0.8f, 0.5f);
            }
        }
    }
}
