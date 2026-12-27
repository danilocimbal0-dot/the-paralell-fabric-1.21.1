package com.fan.parallel.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * Мука: пока на неё смотришь, её лицо раскалывается, а разум разрушается.
 * Здоровья у неё мало: отвернитесь или быстро убейте.
 */
public class AnguishEntity extends ParallelEntity {
    private static final TrackedData<Boolean> CRACKED =
            DataTracker.registerData(AnguishEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public AnguishEntity(EntityType<? extends AnguishEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(CRACKED, false);
    }

    public boolean isCracked() {
        return dataTracker.get(CRACKED);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (age % 10 != 0) {
            return;
        }
        boolean seen = false;
        for (PlayerEntity player : getWorld().getPlayers()) {
            if (player.isCreative() || player.isSpectator() || squaredDistanceTo(player) > 48 * 48
                    || !isSeenBy(player)) {
                continue;
            }
            seen = true;
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 80, 0));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 120, 0));
            player.damage(getDamageSources().magic(), 1.0f);
            soundAt(player, SoundEvents.ENTITY_GHAST_SCREAM, 0.5f, 0.5f);
        }
        dataTracker.set(CRACKED, seen);
        // Мучители тоже не выдерживают её взгляда
        for (TormentorEntity tormentor : getWorld().getEntitiesByClass(TormentorEntity.class,
                getBoundingBox().expand(16.0), this::canSee)) {
            tormentor.damage(getDamageSources().mobAttack(this), 10.0f);
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        // Тело исчезает сразу
        if (!getWorld().isClient) {
            discard();
        }
    }
}
