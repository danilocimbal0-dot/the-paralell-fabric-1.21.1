package com.fan.parallel.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.EnumSet;

/**
 * Жнец отчаяния: приходит к измученному игроку и говорит, что жизнь прекрасна.
 * Восстановите здоровье за минуту, и он уйдёт. Иначе нападёт.
 */
public class CullerEntity extends ParallelEntity {
    private static final int ANSWER_TIME = 1200;

    private PlayerEntity listener;
    private int timer;
    private boolean angry;

    public CullerEntity(EntityType<? extends CullerEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        goalSelector.add(2, new MeleeAttackGoal(this, 1.3, true));
        goalSelector.add(3, new ApproachGoal());
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, false, false,
                e -> angry));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (angry) {
            return;
        }
        if (listener == null) {
            PlayerEntity player = getWorld().getClosestPlayer(this, 8.0);
            if (player != null && !player.isCreative() && !player.isSpectator() && canSee(player)) {
                listener = player;
                timer = ANSWER_TIME;
                say(player, "message.parallel.culler.hello");
                soundAt(player, SoundEvents.ENTITY_WARDEN_NEARBY_CLOSEST, 0.6f, 1.4f);
            }
            return;
        }
        if (!listener.isAlive() || squaredDistanceTo(listener) > 64 * 64) {
            listener = null;
            return;
        }
        getLookControl().lookAt(listener, 30.0f, 30.0f);
        timer--;
        if (timer == ANSWER_TIME / 2) {
            say(listener, "message.parallel.culler.gift");
        }
        if (timer <= 0) {
            if (listener.getHealth() >= listener.getMaxHealth() * 0.8f) {
                say(listener, "message.parallel.culler.good");
                discard();
            } else {
                becomeAngry(listener);
            }
        }
    }

    private void becomeAngry(PlayerEntity player) {
        angry = true;
        setTarget(player);
        say(player, "message.parallel.culler.angry");
        soundAt(player, SoundEvents.BLOCK_SCULK_SHRIEKER_SHRIEK, 1.0f, 0.6f);
    }

    private void say(PlayerEntity player, String key) {
        player.sendMessage(Text.translatable(key).formatted(Formatting.YELLOW), false);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && !angry && !getWorld().isClient && source.getAttacker() instanceof PlayerEntity player
                && !player.isCreative()) {
            becomeAngry(player);
        }
        return hurt;
    }

    private class ApproachGoal extends Goal {
        ApproachGoal() {
            setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            return !angry && findWeakPlayer() != null;
        }

        private PlayerEntity findWeakPlayer() {
            PlayerEntity player = getWorld().getClosestPlayer(CullerEntity.this, 48.0);
            if (player == null || player.isCreative() || player.isSpectator()) {
                return null;
            }
            return player.getHealth() < player.getMaxHealth() || player.getHungerManager().getFoodLevel() < 18
                    ? player : null;
        }

        @Override
        public void tick() {
            PlayerEntity player = findWeakPlayer();
            if (player == null) {
                return;
            }
            getLookControl().lookAt(player, 30.0f, 30.0f);
            if (squaredDistanceTo(player) > 16.0) {
                getNavigation().startMovingTo(player, 0.9);
            } else {
                getNavigation().stop();
            }
        }
    }
}
