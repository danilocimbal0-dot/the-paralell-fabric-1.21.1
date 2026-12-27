package com.fan.parallel.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/** Четвероногий сталкер: быстрее и сильнее, не выжидает, прыгает на жертву. */
public class CrawlerEntity extends ParallelEntity {
    public CrawlerEntity(EntityType<? extends CrawlerEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        goalSelector.add(1, new FleeEntityGoal<>(this, InfluenceEntity.class, 40.0f, 1.0, 1.3));
        goalSelector.add(2, new PounceAtTargetGoal(this, 0.5f));
        goalSelector.add(3, new MeleeAttackGoal(this, 1.25, true));
        targetSelector.add(1, new RevengeGoal(this));
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }
}
