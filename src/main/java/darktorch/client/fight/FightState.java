package darktorch.client.fight;

import darktorch.fight.Fight;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.jspecify.annotations.Nullable;

/** What a boss's picture needs to know: what it's doing and for how long, what it did before, and how far gone it is. */
public class FightState extends LivingEntityRenderState {
    public Enum<?> act, before;
    /** Ticks into this act, and how long the last one ran. */
    public float age, beforeFor;
    public int form;
    /** From 0 to 1 as it dies; under 0 while it lives. */
    public float dying = -1;
    /** How it stood when it was last drawn. */
    Played.@Nullable Last last;
    /** Whatever else its own picture reads. */
    public final float[] more = new float[24];

    public boolean is(Enum<?> what) {
        return act == what;
    }

    void read(Fight<?> e, float partial, int dies) {
        act = e.act();
        before = e.before();
        beforeFor = e.beforeFor();
        age = e.age(partial);
        form = e.form();
        dying = e.deathTime > 0 ? Math.min(1, (e.deathTime + partial) / dies) : -1;
        // Each has an end of its own, so the game doesn't tip it over.
        deathTime = 0;
    }

    /** From 0 to 1 between two ticks of this act, eased. */
    public float t(float from, float to) {
        float x = Math.clamp((age - from) / Math.max(0.01f, to - from), 0, 1);
        return x * x * (3 - 2 * x);
    }

    /** Up from 0 to 1 and down again over four ticks of this act. */
    public float t(float up, float held, float falls, float down) {
        return t(up, held) * (1 - t(falls, down));
    }
}
