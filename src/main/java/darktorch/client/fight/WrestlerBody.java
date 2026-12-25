package darktorch.client.fight;

import darktorch.client.WrestlerAnimations;
import darktorch.client.WrestlerModel;
import darktorch.fight.Wrestler;
import darktorch.fight.Wrestler.Act;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The Wrestler, the seam that somebody has hold of him by, and the three lamps that are how long the night is. */
final class WrestlerBody {
    private WrestlerBody() {}

    static final Played.Look<Wrestler> LOOK = new Played.Look<Wrestler>("tiferet/wrestler", WrestlerModel::createBodyLayer).sized(1.15, 0.5)
            .stands(WrestlerAnimations.IDLE, WrestlerAnimations.WALK, 1.4)
            .on(Act.LOCKED, s -> s.walkAnimationSpeed > 0.08f, WrestlerAnimations.CIRCLE)
            .on(Act.THROWS, WrestlerAnimations.THROW, Wrestler.THROW, 1).on(Act.HIPS, WrestlerAnimations.HIP_THROW, Wrestler.THROW, 1.02)
            .on(Act.SHRUGS, WrestlerAnimations.SHRUG, Wrestler.SHRUG, 0.82).on(Act.STRIDES, s -> s.age < 24, WrestlerAnimations.SHRUG, Wrestler.SHRUG, 0.82, 24, 1.3)
            .on(Act.TOUCHES, WrestlerAnimations.TOUCH, Wrestler.TOUCH, 1.04).on(Act.SWEEPS, WrestlerAnimations.STAND_TOUCH, Wrestler.TOUCH, 1.06)
            .on(Act.WRENCHES, WrestlerAnimations.THROW, Wrestler.WRENCH, 0.5, Wrestler.WRENCH_ENDS, 0.18)
            .on(Act.SETS, WrestlerAnimations.SHOULDERS, Wrestler.SET, 1.5).on(Act.STOOPS, WrestlerAnimations.STOOP, Wrestler.STOOP, 2.1).on(Act.BLESSES, WrestlerAnimations.BLESS)
            .shape((parts, s) -> {
                parts.apply("hood").visible = !s.is(Act.LEAVES) && !(s.is(Act.BLESSES) && s.age > 12);
                if (s.is(Act.PLUCKS)) {
                    // Up, as far as he can.
                    float up = s.t(0, 8) * (1 - s.t(Wrestler.PLUCK, Wrestler.PLUCK_ENDS)), down = s.t(Wrestler.PLUCK - 3, Wrestler.PLUCK);
                    for (String side : new String[] {"left", "right"}) {
                        parts.apply("arm_" + side).xRot = Mth.lerp(up, parts.apply("arm_" + side).xRot, Mth.lerp(down, -3.1f, -1.2f));
                        parts.apply("fore_" + side).xRot *= 1 - up;
                    }
                    parts.apply("head").xRot -= up * (1 - down) * 0.6f;
                }
            })
            .reads((e, s) -> s.isInvisible = s.is(Act.WAITS) || s.is(Act.LIES))
            .thin(s -> s.is(Act.LEAVES) ? s.t(6, Wrestler.LEAVE - 4) : s.is(Act.GONE) ? s.t(0, 20) : s.is(Act.RISES) ? 1 - s.t(0, 16) : 0);

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "pillow" -> {
                r.stand("smooth_stone", 1.1, 0.26, 0.62).move(0, 0.26, 0).stand("smooth_stone", 1, 0.1, 0.5);
                // Worn, where a head has been.
                r.move(0, 0.1, 0).tint(0xFFB8B4A8).stand("smooth_stone", 0.44, 0.012, 0.36).plain();
            }
            case "lamp" -> {
                float left = s.state / 100f, flick = 1 + 0.06f * Mth.sin(s.age * 0.7f) + 0.05f * Mth.sin(s.age * 1.9f);
                if (left <= 0) return;
                r.move(0, 0.1, 0.75).bright(true);
                r.tint(0xFFFFE9B0).stand("ochre_froglight_side", 0.34 * (0.4 + 0.6 * left), (0.25 + 0.85 * left) * flick, 0.2);
                r.tint(0x60FFD070).stand("white_concrete", 0.62 * (0.4 + 0.6 * left), (0.4 + 1.1 * left) * flick, 0.32).plain();
            }
            case "seam" -> {
                if (s.tied == null) return;
                float left = s.state / 100f;
                Vec3 to = s.tied.add(0, 1.55, 0);
                int parts = 14;
                double sag = 0.35 * left;
                // It draws tight as it thins, and what's left of it trembles.
                float shakes = left < 0.5f ? (0.5f - left) * 0.14f : 0;
                Vec3 was = Vec3.ZERO;
                for (int k = 1; k <= parts; k++) {
                    double t = k / (double) parts;
                    Vec3 at = to.scale(t).add(Mth.sin(s.age * 2.3f + k) * shakes, -Math.sin(Math.PI * t) * sag + Mth.cos(s.age * 2.9f + k * 1.7f) * shakes, 0);
                    Vec3 d = at.subtract(was);
                    double flat = Math.sqrt(d.x * d.x + d.z * d.z), thick = 0.025 + 0.085 * left;
                    r.push().move(was.x, was.y, was.z).turn((float) Math.toDegrees(Math.atan2(d.x, d.z))).nod((float) -Math.toDegrees(Math.atan2(d.y, flat)));
                    r.bright(true).tint(left < 0.35f ? 0xFFFFB050 : 0xFFFFE08A).box("gold_block", -thick / 2, -thick / 2, 0, thick / 2, thick / 2, d.length() + 0.02).pop();
                    was = at;
                }
                r.plain();
            }
            default -> {}
        }
    }
}
