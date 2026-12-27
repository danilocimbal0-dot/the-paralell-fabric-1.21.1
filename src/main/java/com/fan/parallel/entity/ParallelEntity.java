package com.fan.parallel.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Общий предок всех сущностей из параллельного мира. */
public abstract class ParallelEntity extends HostileEntity {
    protected ParallelEntity(EntityType<? extends ParallelEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes(double health, double speed, double damage, double range) {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, health)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, speed)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, damage)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, range)
                .add(EntityAttributes.GENERIC_STEP_HEIGHT, 1.0);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(7, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 32.0f));
        goalSelector.add(9, new LookAroundGoal(this));
    }

    /** Смотрит ли игрок прямо на голову сущности (и видит ли её). */
    public boolean isSeenBy(PlayerEntity player) {
        Vec3d look = player.getRotationVec(1.0f).normalize();
        Vec3d toHead = new Vec3d(getX() - player.getX(), getEyeY() - player.getEyeY(), getZ() - player.getZ());
        return look.dotProduct(toHead.normalize()) > 0.97 && player.canSee(this);
    }

    /** Звук, который слышно у конкретного места (например, рядом с жертвой). */
    protected void soundAt(PlayerEntity player, SoundEvent sound, float volume, float pitch) {
        getWorld().playSound(null, player.getBlockPos(), sound, SoundCategory.HOSTILE, volume, pitch);
    }
}
