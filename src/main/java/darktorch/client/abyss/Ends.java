package darktorch.client.abyss;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** A creature's own way of dying, and the one small thing it does now and then while it thinks nobody is there. */
final class Ends {
    /** Ticks between one small habit and the next. */
    private static final int EVERY = 420;
    /** Milliseconds a habit takes to come and to go. */
    private static final float EASE = 200;

    /** The part of a creature's look that these need. The times are milliseconds into it, or less than 0 if it isn't. */
    static class State extends LivingEntityRenderState {
        long dying = -1, habit = -1;

        boolean stands() { return walkAnimationSpeed < 0.05f; }

        /** Call this once the rest has been filled in. Each creature has its habit at its own time, and never with someone to fight. */
        void readEnds(Mob e, boolean idle) {
            dying = deathTime > 0 ? (long) (deathTime * 50) : -1;
            // It has an end of its own, so the game doesn't tip it over.
            deathTime = 0;
            habit = idle && dying < 0 && !e.isAggressive() ? (long) ((ageInTicks + e.getId() * 137) % EVERY * 50) : -1;
        }
    }

    private final KeyframeAnimation death, habit;
    private final float lasts;

    Ends(ModelPart root, AnimationDefinition death, AnimationDefinition habit) {
        this.death = death.bake(root);
        this.habit = habit.bake(root);
        lasts = habit.lengthInSeconds() * 1000;
    }

    /** Plays its death, if it is dying. Nothing else moves it then. */
    boolean dies(State s) {
        if (s.dying >= 0) death.apply(s.dying, 1);
        return s.dying >= 0;
    }

    /** Plays its habit, if this is the time for it, and gives the share that is left for how it rests. */
    float rests(State s) {
        if (s.habit < 0 || s.habit >= lasts) return 1;
        float share = Mth.clamp(Math.min(s.habit, lasts - s.habit) / EASE, 0, 1);
        habit.apply(s.habit, share);
        return 1 - share;
    }
}
