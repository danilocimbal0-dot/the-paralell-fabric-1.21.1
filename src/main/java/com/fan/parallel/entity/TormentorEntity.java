package com.fan.parallel.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * Мучитель: нападает на всё живое, неуязвим для людей.
 * Игрока сначала долго не добивает, потом заканчивает дело.
 */
public class TormentorEntity extends ParallelEntity {
    private static final int TORMENT_TIME = 400;

    private UUID victim;
    private int tormentStart;

    public TormentorEntity(EntityType<? extends TormentorEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        goalSelector.add(1, new FleeEntityGoal<>(this, InfluenceEntity.class, 40.0f, 1.0, 1.3));
        goalSelector.add(2, new MeleeAttackGoal(this, 1.25, true));
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        targetSelector.add(2, new ActiveTargetGoal<>(this, LivingEntity.class, 10, true, false,
                e -> !(e instanceof ArmorStandEntity
                        || e instanceof InfluenceEntity
                        || e instanceof AnguishEntity
                        || e instanceof CullerEntity)));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        // Зрительный контакт приводит мучителя в ярость
        if (age % 10 == 0 && getTarget() instanceof PlayerEntity player && isSeenBy(player)) {
            addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 1));
            soundAt(player, SoundEvents.ENTITY_ENDERMAN_STARE, 0.7f, 0.5f);
        }
    }

    @Override
    public boolean tryAttack(Entity target) {
        if (!(target instanceof PlayerEntity player)) {
            return super.tryAttack(target);
        }
        if (!player.getUuid().equals(victim) || age - tormentStart > TORMENT_TIME * 2) {
            victim = player.getUuid();
            tormentStart = age;
        }
        if (age - tormentStart >= TORMENT_TIME) {
            return super.tryAttack(target);
        }
        swingHand(getActiveHand());
        float damage = Math.min(6.0f, player.getHealth() - 4.0f);
        if (damage > 0) {
            player.damage(getDamageSources().mobAttack(this), damage);
        }
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 0));
        return true;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        // Ранить его могут только другие сущности (и команда /kill)
        if (!source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && !(source.getAttacker() instanceof ParallelEntity)) {
            return false;
        }
        return super.damage(source, amount);
    }
}
