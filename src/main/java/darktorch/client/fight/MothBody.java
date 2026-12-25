package darktorch.client.fight;

import darktorch.client.LampEaterAnimations;
import darktorch.client.LampEaterModel;
import darktorch.fight.LampEater;
import darktorch.fight.LampEater.Act;
import net.minecraft.util.Mth;

/** The Lamp-eater, the shadow it throws, and the shutters on its lamp. */
final class MothBody {
    private MothBody() {}

    static final Played.Look<LampEater> LOOK = new Played.Look<LampEater>("yesod/lamp_eater", LampEaterModel::createBodyLayer).sized(1, 2.6)
            .stands(LampEaterAnimations.IDLE, LampEaterAnimations.IDLE, 1).dies(LampEaterAnimations.DEATH, 80)
            .on(Act.COMES, LampEaterAnimations.MOVE).on(Act.SPIRALS, LampEaterAnimations.SPIRAL).on(Act.HUNTS, LampEaterAnimations.MOVE).on(Act.DUSTS, LampEaterAnimations.DUST, LampEater.DUST, 0.9)
            .on(Act.DRINKS, LampEaterAnimations.DRINK, LampEater.DRINK, 1.25).on(Act.SETTLES, LampEaterAnimations.SETTLE, 16, 0.9).on(Act.CLAPS, LampEaterAnimations.CLAP, LampEater.CLAP, 0.78)
            .on(Act.STOOPS, LampEaterAnimations.STOOP, LampEater.STOOP, 0.98, LampEater.STOOP + LampEater.DIVE, 1.12).on(Act.STUNNED, LampEaterAnimations.STUNNED).on(Act.LOST, LampEaterAnimations.MOVE)
            .on(Act.CHANGES, LampEaterAnimations.SETTLE, 20, 0.9, LampEater.CHANGE, 5.2).on(Act.SHINES, LampEaterAnimations.MOVE).on(Act.BLINKS, LampEaterAnimations.BLINK)
            .reads((e, s) -> {
                s.isInvisible = s.is(Act.AWAY) || s.is(Act.RINGS);
                boolean dark = s.is(Act.BLINKS) && s.age >= LampEater.BLINK;
                // It's its own light.
                if (s.form > 0 && !dark) s.lightCoords = 0xF000F0;
            }).tint(s -> s.form == 0 || s.dying >= 0 ? -1 : s.is(Act.BLINKS) && s.age >= LampEater.BLINK ? 0xFF6E6A78 : 0xFFFFF6DC);

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "wedge" -> {
                // A quarter of the yard, darkest under it.
                double in = Math.max(1, s.state / 10.0 - 1), out = LampEater.YARD;
                int bands = 7, cuts = 14;
                for (int b = 0; b < bands; b++) {
                    double r0 = Mth.lerp(b / (double) bands, in, out), r1 = Mth.lerp((b + 1) / (double) bands, in, out);
                    r.tint((int) (215 - 90.0 * b / bands) << 24 | 0x06040E);
                    for (int k = 0; k < cuts; k++) {
                        float a = -45 + 90f * (k + 0.5f) / cuts;
                        double wide = r1 * Math.toRadians(90.0 / cuts);
                        r.push().turn(a).box("black_concrete", -wide / 2, 0.02, r0, wide / 2, 0.035, r1).pop();
                    }
                }
                r.plain();
            }
            case "chain" -> {
                float shuts = s.state == 1 ? Math.min(1, s.since / 5) : s.state == 2 ? 1 - Math.min(1, s.since / 8) : 0;
                r.tint(0xFFF4F0E8).push().move(0, 1.1 - shuts * 0.25, 0).stand("iron_chain", 0.12, 4.2, 0.12).round("iron_block", 0.22, 0.08, 0.22).pop();
                // Two leaves to each side of the lamp, standing open until somebody pulls.
                r.push().move(-0.75, LampEater.UP + 0.5, 0);
                for (int k = 0; k < 4; k++) for (int side : new int[] {1, -1}) r.push().turn(k * 90).move(side * 0.62, 0, 0.62).turn(side * (180 - 180 * shuts) * -1).box("darktorch:abyss/lead_sheet", side > 0 ? -0.62 : 0, -0.6, -0.03, side > 0 ? 0 : 0.62, 0.6, 0.03).pop();
                r.pop().plain();
            }
            default -> {}
        }
    }
}
