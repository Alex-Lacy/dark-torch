package io.github.alexlacy.darktorch.entity;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;

/**
 * The creeper's swell goal (vanilla SwellGoal) with its own fuse distances: the fuse starts when the
 * target comes within {@code start} blocks and stops if it gets beyond {@code stop}, or out of sight.
 */
public class FuseGoal extends Goal {
    private final Creeper creeper;
    private final double startSqr, stopSqr;
    private LivingEntity target;

    public FuseGoal(Creeper creeper, double start, double stop) {
        this.creeper = creeper;
        this.startSqr = start * start;
        this.stopSqr = stop * stop;
        setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    public double startDistance() {
        return Math.sqrt(startSqr);
    }

    @Override
    public boolean canUse() {
        LivingEntity t = creeper.getTarget();
        return creeper.getSwellDir() > 0 || t != null && !t.isDeadOrDying() && creeper.distanceToSqr(t) < startSqr;
    }

    @Override
    public void start() {
        creeper.getNavigation().stop();
        target = creeper.getTarget();
    }

    @Override
    public void stop() {
        target = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (target == null || target.isDeadOrDying() || creeper.distanceToSqr(target) > stopSqr || !creeper.getSensing().hasLineOfSight(target)) {
            creeper.setSwellDir(-1);
        } else {
            creeper.setSwellDir(1);
        }
    }
}
