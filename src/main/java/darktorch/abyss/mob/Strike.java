package darktorch.abyss.mob;

import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/** A blow you can see coming: the whole body draws back first, and whoever sees that has time to step away. */
final class Strike extends Goal {
    /** What the client is told when one begins. */
    static final byte EVENT = 90;

    private final Mob by;
    private final double reach, stillReaches;
    private int lands, done;
    private final int again;
    private final SoundEvent sound;
    private final float pitch;
    private int at, next;

    Strike(Mob by, double reach, double stillReaches, int lands, int done, int again, SoundEvent sound, float pitch) {
        this.by = by;
        this.reach = reach;
        this.stillReaches = stillReaches;
        this.lands = lands;
        this.done = done;
        this.again = again;
        this.sound = sound;
        this.pitch = pitch;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** The blow is felt this many ticks after it's seen to land. */
    Strike late(int ticks) {
        lands += ticks;
        if (ticks > 0) done = Math.max(done, lands + 2);
        return this;
    }

    /** How far its mouth has to go to reach someone. */
    private double gap(LivingEntity to) {
        return Math.sqrt(to.getBoundingBox().distanceToSqr(by.getEyePosition()));
    }

    @Override
    public boolean canUse() {
        LivingEntity to = by.getTarget();
        return to != null && to.isAlive() && by.tickCount >= next && gap(to) < reach && by.getSensing().hasLineOfSight(to);
    }

    @Override
    public boolean canContinueToUse() {
        return at < done;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        at = 0;
        by.getNavigation().stop();
        by.level().broadcastEntityEvent(by, EVENT);
        by.playSound(sound, 0.8f, pitch);
    }

    @Override
    public void stop() {
        next = by.tickCount + again;
    }

    @Override
    public void tick() {
        LivingEntity to = by.getTarget();
        if (to != null && at < lands) {
            by.getLookControl().setLookAt(to, 60, 60);
            by.lookAt(to, 40, 40);
            by.yBodyRot = by.getYRot();
        }
        if (++at == lands && to != null && by.level() instanceof ServerLevel level && gap(to) < stillReaches && by.getSensing().hasLineOfSight(to)) by.doHurtTarget(level, to);
    }

    /** Goes after its target, and leaves the hitting to the strike. */
    static final class Chase extends MeleeAttackGoal {
        Chase(PathfinderMob by, double speed, boolean longMemory) {
            super(by, speed, longMemory);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {}
    }
}
