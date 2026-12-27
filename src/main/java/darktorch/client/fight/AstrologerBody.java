package darktorch.client.fight;

import darktorch.client.AstrologerAnimations;
import darktorch.client.AstrologerModel;
import darktorch.fight.Astrologer;
import darktorch.fight.Astrologer.Act;
import darktorch.fight.Astrologer.Figure;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** The Astrologer: which movement goes with what he's drawing. And his sky. */
@EventBusSubscriber(modid = "darktorch", value = Dist.CLIENT)
final class AstrologerBody {
    private AstrologerBody() {}

    private static final String ROBE = "blue_wool", DEEP = "black_wool", TRIM = "gold_block", SKIN = "bone_block_side", BURNT = "black_concrete", BEARD = "white_wool", ROD = "copper_block", GLOW = "white_concrete";

    static void read(Astrologer e, FightState s) {
        s.more[0] = e.draws().ordinal();
        s.more[1] = e.swings() ? 1 : 0;
        s.more[2] = e.lit() ? 1 : 0;
        s.more[3] = e.taken();
        s.more[4] = e.left();
        s.lightCoords = DragonBody.lit(s.lightCoords, 9);
    }

    private static boolean draws(FightState s, Figure of) {
        return s.more[0] == of.ordinal();
    }

    static final Played.Look<Astrologer> LOOK = new Played.Look<Astrologer>("chokmah/astrologer", AstrologerModel::createBodyLayer).sized(1, 0.6)
            .stands(AstrologerAnimations.READS, AstrologerAnimations.READS, 0).later(AstrologerAnimations.LISTENS, AstrologerAnimations.LISTENS)
            .on(Act.STANDS, AstrologerAnimations.LENS).on(Act.WAKES, AstrologerAnimations.WAKES, Astrologer.WAKE, 3.5).on(Act.TURNS, AstrologerAnimations.TURN, Astrologer.GRIND, 1.5, Astrologer.TURN, 2.3)
            .on(Act.DRAWS, s -> draws(s, Figure.BELT) && s.more[1] > 0, AstrologerAnimations.SWORD).on(Act.DRAWS, s -> draws(s, Figure.BELT), AstrologerAnimations.BELT)
            .on(Act.DRAWS, s -> draws(s, Figure.BEAR), AstrologerAnimations.BEAR).on(Act.DRAWS, s -> draws(s, Figure.CHAMBERS), AstrologerAnimations.CHAMBERS).on(Act.DRAWS, AstrologerAnimations.SEVEN)
            .on(Act.LOST, AstrologerAnimations.LOST, Astrologer.LOSS, 4).on(Act.RODS, AstrologerAnimations.ROD, Astrologer.ROD, 0.8).on(Act.HANDS, AstrologerAnimations.HAND, Astrologer.HAND, 1)
            .on(Act.SOUNDS, AstrologerAnimations.SOUNDS).on(Act.LOOSENS, AstrologerAnimations.LOOSENS, Astrologer.LOOSEN, 3).on(Act.PULLS, AstrologerAnimations.PULL, Astrologer.PULL, 1.2)
            .on(Act.JOINS, AstrologerAnimations.JOINS).on(Act.SIGNS, AstrologerAnimations.JOINS).on(Act.FEELS, AstrologerAnimations.FEELS, Astrologer.FEEL, 1.2).on(Act.FALLS, AstrologerAnimations.FALLS, Astrologer.FALL, 4.5).on(Act.LIES, AstrologerAnimations.FALLS, 0, 4.5)
            .reads(AstrologerBody::read).bends((p, s) -> {
                // Near his end the long arm is too heavy for him: whenever he isn't using it, it hangs and drags behind.
                if (s.form != 1 || !s.is(Act.RESTS)) return;
                float w = Mth.clamp(1.3f - s.more[4] * 4, 0.3f, 1), sway = Mth.sin(s.ageInTicks * 0.07f) * 0.06f;
                hangs(p.apply("arm_right"), w, 0.3f + sway, 0, 0.26f);
                hangs(p.apply("fore_right"), w, 0.05f + sway * 0.5f, 0, 0);
                hangs(p.apply("hand_right"), w, 0.25f, 0, 0);
                // It pulls that shoulder down with it.
                p.apply("arm_right").y += 5 * w;
                p.apply("chest").zRot -= 0.12f * w;
            }).shape((p, s) -> {
                p.apply("rod").visible = s.is(Act.RODS) || s.is(Act.SOUNDS) || s.is(Act.RESTS) && s.form == 1;
                if (s.more[3] <= 0) return;
                // He goes into it like a coat into a drain.
                float left = Math.max(0.01f, 1 - s.more[3]);
                for (String part : new String[] {"body", "hem"}) {
                    p.apply(part).xScale *= left * left;
                    p.apply(part).yScale *= left;
                    p.apply(part).zScale *= left * left;
                }
            });

    private static void hangs(ModelPart of, float w, float x, float y, float z) {
        of.xRot = Mth.lerp(w, of.xRot, x);
        of.yRot = Mth.lerp(w, of.yRot, y);
        of.zRot = Mth.lerp(w, of.zRot, z);
    }

    private static void limb(Rig r, Vec3 from, Vec3 to, String of, double w) {
        Vec3 d = to.subtract(from);
        r.push().move(from.x, from.y, from.z).turn((float) Math.toDegrees(Math.atan2(d.x, d.z))).nod((float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
        r.box(of, -w / 2, -w / 2, 0, w / 2, w / 2, d.length()).pop();
    }

    // ---- His sky ----

    static void prop(Rig r, FightRenderers.PropState s) {
        s.lightCoords = DragonBody.lit(s.lightCoords, 9);
        switch (s.kind) {
            case "star" -> star(r, s, 1);
            case "brow" -> gem(r, 0.32, s.age, 0xFFFFF2C0);
            case "cup" -> {
                r.stand("chiseled_copper", 0.7, 0.14, 0.7).push().move(0, 0.14, 0).stand("copper_block", 0.2, 0.7, 0.2).move(0, 0.6, 0).stand("exposed_copper", 0.8, 0.3, 0.8);
                if (s.state > 0) {
                    r.bright(true).tint(0xFFFFC070);
                    for (int k = 0; k < 3; k++) r.push().move(0, 0.26, 0).turn(k * 60 + s.age * 4).stand("ochre_froglight_side", 0.42 - k * 0.1, 0.24 + 0.16 * k + 0.06 * Mth.sin(s.age * 0.4f + k), 0.42 - k * 0.1).pop();
                    r.plain();
                }
                r.pop();
            }
            case "house" -> {
                if (s.state == 0) return;
                int a = (int) (90 + 40 * Mth.sin(s.age * 0.12f));
                r.bright(true).tint(a << 24 | 0x9CC4FF);
                // The house's own edge, laid over the lines on the floor.
                for (int k = -2; k <= 2; k++) r.push().turn(k * 5.6f).box(GLOW, -0.68, 0, 13.35, 0.68, 0.02, 13.65).pop();
                for (int k = -1; k < 2; k += 2) r.push().turn(15 * k).box(GLOW, -0.1, 0, 4.2, 0.1, 0.02, 13.5).pop();
                r.plain();
            }
            case "studs" -> {
                // Three iron pins to a house: gold ones look like candles, and a light on the chart means something here. They lean to whatever's heavy, or away from it.
                double lean = (s.state - 128) / 100.0;
                if (s.tied == null || s.state == 0) return;
                for (int k = 0; k < 36; k++) {
                    double g = Math.toRadians(k / 3 * 30 + 15), out = 5.5 + 3.4 * (k % 3), x = Math.cos(g) * out, z = Math.sin(g) * out, dx = s.tied.x - x, dz = s.tied.z - z;
                    float by = (float) (lean * 62 + 2.5 * lean * Mth.sin(s.age * 0.9f + k * 2));
                    r.push().move(x, 0, z).turn((float) Math.toDegrees(Math.atan2(dx, dz))).nod(by).box("polished_blackstone", -0.04, 0, -0.04, 0.04, 0.5, 0.04).box("iron_block", -0.09, 0.5, -0.09, 0.09, 0.6, 0.09).pop();
                }
            }
            case "bar" -> {
                double run = (s.state & 0xFF) / 8.0, w = (s.state >> 8) / 2.0;
                r.bright(true).tint(0xFFE4EEFF).box(GLOW, -w * 0.5, 0.2, -run, w * 0.5, 0.8, run).tint(0x60A8C8FF).box(GLOW, -w, 0, -run, w, 1.2, run).plain();
            }
            case "fall" -> {
                double w = s.state / 8.0;
                gem(r, w * 0.9, s.age * 3, 0xFFE4EEFF);
                r.bright(true).tint(0x50A8C8FF).box(GLOW, -w * 0.5, 0, -w * 0.5, w * 0.5, 7, w * 0.5).plain();
            }
            case "wall" -> {
                double run = s.state / 16.0;
                float up = Mth.clamp(s.age / 5, 0, 1);
                int a = (int) (70 + 14 * Mth.sin(s.age * 0.3f));
                r.bright(true).tint(a << 24 | 0xBCD6FF).box(GLOW, -0.08, 0, -run, 0.08, 8 * up, run).tint(0xE0F0F6FF);
                for (int k = -1; k < 2; k += 2) r.box(GLOW, -0.12, 0, run * k - 0.12, 0.12, 8 * up, run * k + 0.12);
                r.box(GLOW, -0.12, 0, -run, 0.12, 0.1, run).box(GLOW, -0.12, 8 * up - 0.1, -run, 0.12, 8 * up, run).plain();
            }
            default -> {}
        }
    }

    private static void gem(Rig r, double w, float age, int colour) {
        double y = Math.max(0.4, w / 2);
        r.bright(true).tint(colour).push().move(0, y, 0).turn(age * 2).round(GLOW, w * 0.62, w * 0.62, w * 0.62).turn(45).round(GLOW, w * 0.62, w * 0.62, w * 0.62).nod(45).round(GLOW, w * 0.55, w * 0.55, w * 0.55).pop();
        // Rays, not a halo: a pale box round it only looks like a box.
        double far = w * (0.78 + 0.05 * Mth.sin(age * 0.17f)), thin = w * 0.022;
        r.tint(colour).push().move(0, y, 0).turn(-age).nod(20);
        r.box(GLOW, -far, -thin, -thin, far, thin, thin).box(GLOW, -thin, -far, -thin, thin, far, thin).box(GLOW, -thin, -thin, -far, thin, thin, far).pop().plain();
    }

    static void star(Rig r, FightRenderers.PropState s, float size) {
        int is = s.state & 7;
        double up = (s.state >> 3) / 4.0;
        // What it hangs by, and its glass.
        if (is < 4 && up > 5) r.box("copper_block", -0.03, 0.9, -0.03, 0.03, 2.6, 0.03);
        r.push().move(0, 0.4, 0).size(size, size, size).move(0, -0.4, 0);
        for (int k = 0; k < 4; k++) r.push().move(0, 0.4, 0).turn(k * 90 + 45).box(TRIM, 0.5, -0.45, -0.03, 0.56, 0.45, 0.03).pop();
        r.box(TRIM, -0.3, 0.86, -0.3, 0.3, 0.92, 0.3).box(TRIM, -0.3, -0.1, -0.3, 0.3, -0.04, 0.3);
        if (is == 2) r.push().move(0, 0.4, 0).round(BURNT, 0.4, 0.4, 0.4).pop();
        else {
            float beat = is == 3 ? 1.35f : is == 1 ? 0.8f : 1 + 0.06f * Mth.sin(s.age * 0.13f + (float) up);
            gem(r, 0.66 * beat, s.age, is == 1 || is == 4 ? 0xFFB4A888 : is == 3 ? 0xFFFFFFFF : 0xFFFFEFB8);
            r.push().move(0, 0.41, 0).turn(45).box("glass", -0.36, -0.45, -0.36, 0.36, 0.45, 0.36).pop();
        }
        r.pop();
        if (is != 2) {
            // Its stud in the chart, right under it.
            if (up > 1 && size == 1) {
                int a = is == 3 ? 230 : is == 1 ? 200 : 120;
                r.bright(true).tint(a << 24 | (is == 1 ? 0xFFC070 : 0xE8F0FF)).push().move(0, -up + 0.03, 0).turn(45);
                double w = is == 3 ? 0.55 : 0.36;
                r.box(GLOW, -w, 0, -w, w, 0.02, w).turn(45).box(GLOW, -w * 0.85, 0.005, -w * 0.85, w * 0.85, 0.025, w * 0.85).pop().plain();
                if (is == 1) r.bright(true).tint(0x40FFD090).box(GLOW, -0.05, -up, -0.05, 0.05, 0, 0.05).plain();
            }
        }
        if (s.tied != null) {
            Vec3 d = s.tied.add(0, 0.2, 0);
            // To what was in him it's a thin gold thread, so nobody takes it for one of the lines that cut.
            boolean thread = size != 1;
            r.push().move(0, 0.4, 0).bright(true).tint(thread ? 0xFFFFC860 : 0xFFF4F8FF);
            limb(r, Vec3.ZERO, d, GLOW, thread ? 0.035 : 0.09);
            r.tint(thread ? 0x38FFB040 : 0x50A8C8FF);
            limb(r, Vec3.ZERO, d, GLOW, thread ? 0.1 : 0.26);
            r.plain().pop();
        }
    }

    // ---- The dark ----

    /** Every star that's out takes a block off how far anybody in there can see. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void fog(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 eye = event.getCamera().position();
        for (Astrologer a : mc.level.getEntitiesOfClass(Astrologer.class, new net.minecraft.world.phys.AABB(eye, eye).inflate(20), Astrologer::lit)) {
            if (a.position().subtract(eye).horizontalDistance() > 17) continue;
            float far = Math.max(7, 24 - a.dark());
            event.setFarPlaneDistance(Math.min(event.getFarPlaneDistance(), far + 8));
            event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(), far * 0.755f));
            return;
        }
    }
}
