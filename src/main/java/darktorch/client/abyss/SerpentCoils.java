package darktorch.client.abyss;

import darktorch.abyss.kin.TreeSerpent;
import java.util.function.Consumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Lays the tree serpent's lengths round its tree. It goes round always the same way, up to the boughs and down to the roots again. */
final class SerpentCoils implements Actors.Tweak<TreeSerpent> {
    private static final int COILS = 26;
    /** How far apart its lengths are, how long the whole way round is, and how much of it goes by in a tick, in blocks. */
    private static final float APART = 0.25f, WAY = 26, PACE = 0.012f;

    /** Where the way is, so far along it. */
    private static Vec3 way(double along, boolean winds) {
        double part = along / WAY * Mth.TWO_PI, turn = along / (winds ? 0.8 : 1.3);
        // Up close to the bark and down a little off it, so it never goes through itself where it turns.
        double out = winds ? 0.72 + 0.1 * Math.sin(part) : 1.3 + 0.1 * Math.sin(part * 2);
        double c = Math.cos(turn), s = Math.sin(turn);
        // Rounder than the trunk and squarer than a ring.
        if (winds) out /= Math.pow(Math.pow(c, 4) + Math.pow(s, 4), 0.25);
        return new Vec3(c * out, winds ? 3 - 1.7 * Math.cos(part) : 0.12, s * out);
    }

    @Override
    public Consumer<ModelPart> of(TreeSerpent e, float partial) {
        double age = e.tickCount + partial;
        // It rests as it goes.
        double head = age * PACE + 0.9 * Math.sin(age * 0.013) * 0.9 + e.getId() * 3.7;
        float minds = Mth.smoothstep(Mth.lerp(partial, e.minded, e.minds));
        boolean winds = e.winds();
        var near = minds > 0.01f ? e.level().getNearestPlayer(e, 14) : null;
        Vec3 look = near == null ? null : near.getEyePosition(partial).subtract(e.getPosition(partial));
        Vec3[] at = new Vec3[COILS + 2];
        for (int i = 0; i < at.length; i++) {
            // The head is the first of them, and the last is only for the tail to point from.
            Vec3 p = way(head - (i - 1) * APART, winds);
            if (look != null && i < 7) {
                float w = Mth.square((7 - i) / 7f) * minds;
                Vec3 to = look.subtract(p);
                p = p.add(new Vec3(p.x, 0, p.z).normalize().scale(0.3 * w)).add(to.normalize().scale(0.75 * w)).add(0, 0.2 * w, 0);
            }
            at[i] = p;
        }
        Vec3 face = look == null ? Vec3.ZERO : look.subtract(at[0]).normalize().scale(minds * 2);
        return root -> {
            for (int i = 0; i < COILS; i++) lay(root.getChild("coil_" + i), at[i + 1], at[i].subtract(at[i + 2 < at.length ? i + 2 : i + 1]));
            lay(root.getChild("head"), at[0], at[0].subtract(at[1]).normalize().add(face));
        };
    }

    /** The model hangs upside down and faces the other way. */
    private static void lay(ModelPart part, Vec3 at, Vec3 to) {
        part.setPos((float) at.x * 16, 24 - (float) at.y * 16, (float) -at.z * 16);
        Vec3 d = new Vec3(to.x, -to.y, -to.z).normalize();
        part.xScale = part.yScale = 1.35f;
        part.setRotation((float) Math.asin(Mth.clamp(d.y, -1, 1)), (float) Math.atan2(-d.x, -d.z), 0);
    }
}
