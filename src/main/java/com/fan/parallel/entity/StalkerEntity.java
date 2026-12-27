package com.fan.parallel.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

import java.util.EnumSet;

/**
 * Сталкер: выслеживает жертву, долго смотрит и нападает, когда она одна.
 * Выстрел в голову ненадолго парализует.
 */
public class StalkerEntity extends ParallelEntity {
    private int watchTicks = 600;
    private int stunTicks;

    public StalkerEntity(EntityType<? extends StalkerEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        goalSelector.add(1, new FleeEntityGoal<>(this, InfluenceEntity.class, 40.0f, 1.0, 1.3));
        goalSelector.add(2, new WatchGoal());
        goalSelector.add(3, new MeleeAttackGoal(this, 1.2, true));
        targetSelector.add(1, new RevengeGoal(this));
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, false));
        targetSelector.add(3, new ActiveTargetGoal<>(this, VillagerEntity.class, true));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (stunTicks > 0) {
            stunTicks--;
            getNavigation().stop();
        }
    }

    @Override
    public boolean tryAttack(Entity target) {
        return stunTicks <= 0 && super.tryAttack(target);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt) {
            watchTicks = 0;
            if (source.getSource() instanceof PersistentProjectileEntity projectile
                    && projectile.getY() > getY() + getHeight() * 0.72) {
                stunTicks = 100;
                addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 9));
            }
        }
        return hurt;
    }

    /** Жертва считается одинокой, если рядом нет других игроков и жителей. */
    private boolean isAlone(LivingEntity victim) {
        return getWorld().getEntitiesByClass(LivingEntity.class, victim.getBoundingBox().expand(12.0),
                other -> other != victim && other.isAlive()
                        && (other instanceof PlayerEntity || other instanceof VillagerEntity)).isEmpty();
    }

    private class WatchGoal extends Goal {
        WatchGoal() {
            setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            LivingEntity target = getTarget();
            return target instanceof PlayerEntity && watchTicks > 0 && squaredDistanceTo(target) > 100.0;
        }

        @Override
        public void start() {
            getNavigation().stop();
        }

        @Override
        public boolean shouldRunEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target == null) {
                return;
            }
            getLookControl().lookAt(target, 30.0f, 30.0f);
            if (isAlone(target)) {
                watchTicks--;
            }
            if (watchTicks % 100 == 0 && target instanceof PlayerEntity player) {
                soundAt(player, SoundEvents.ENTITY_WARDEN_HEARTBEAT, 0.8f, 0.8f);
            }
        }
    }
}
