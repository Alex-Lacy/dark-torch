package darktorch.client.fight;

import darktorch.fight.Astrologer;
import darktorch.fight.Astrologer.Act;
import darktorch.fight.Astrologer.Figure;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** The Astrologer, put together out of blocks until he has a body of his own: thin, his head tipped back, and one arm too long. */
@EventBusSubscriber(modid = "darktorch", value = Dist.CLIENT)
final class AstrologerBody {
    private AstrologerBody() {}

    private static final String ROBE = "blue_wool", DEEP = "black_wool", TRIM = "gold_block", SKIN = "bone_block_side", BURNT = "black_concrete", BEARD = "white_wool", ROD = "copper_block", GLOW = "white_concrete";

    static void read(Astrologer e, FightState s) {
        s.more[0] = e.draws().ordinal();
        s.more[1] = e.swings() ? 1 : 0;
        s.more[2] = e.lit() ? 1 : 0;
        s.lightCoords = DragonBody.lit(s.lightCoords, 9);
    }

    static void draw(Rig r, FightState s) {
        float t = s.ageInTicks, back = 34, bow = 0, kneel = 0, sway = Mth.sin(t * 0.05f) * 2, twist = 0;
        // His hands, from his feet: his left at +x. The right one is the long one.
        Vec3 left = new Vec3(0.75, 1.5, 0.35), right = new Vec3(-0.75, 1.0, 0.4), rod = null;
        boolean holds = true;
        Figure f = Figure.values()[(int) s.more[0]];
        if (s.is(Act.STANDS)) {
            left = new Vec3(0.5, 2.7, 0.9);
            right = new Vec3(-0.4, 2.7, 1);
            back = 20;
        } else if (s.is(Act.DRAWS)) {
            float k = s.t(0, f == Figure.BELT ? 30 : f == Figure.SEVEN ? 70 : 40), ease = s.t(0, 6), fall = s.t(shut(f), shut(f) + 6);
            holds = false;
            switch (f) {
                case BELT -> {
                    // One arm, level, right across him.
                    right = new Vec3(-1.9 + 3.6 * k, 2.1, 0.9 + 0.8 * Mth.sin(k * 3.14f)).add(0, s.more[1] > 0 ? 0 : -1.1 * fall, 0);
                    twist = -26 + 52 * k;
                }
                case BEAR -> {
                    // Low, and round, and heavy.
                    double g = -0.6 + 3.4 * k;
                    right = new Vec3(-1.5 * Math.cos(g), 0.9 + 0.5 * k, 0.5 + 1.2 * Math.sin(g));
                    left = right.add(0.5, 0.3, 0);
                    bow = 24 * (1 - k);
                    twist = 34 * (k - 0.5f);
                }
                case CHAMBERS -> {
                    double up = k < 0.5 ? 3.6 : 1;
                    left = new Vec3(1.2, up, 0.9);
                    right = new Vec3(-1.5, up, 0.9);
                    if (fall > 0) left = right = new Vec3(0, 2, 1);
                }
                case SEVEN -> {
                    right = new Vec3(-0.5, 3.4 + 0.9 * k, 0.4 + (fall > 0 ? 0.8 : 0));
                    back = 34 + 14 * k;
                }
            }
            left = new Vec3(0.75, 1.5, 0.35).lerp(left, ease);
            right = new Vec3(-0.75, 1, 0.4).lerp(right, ease);
        } else if (s.is(Act.TURNS)) {
            // Hand over hand on a ring nobody can see.
            float pull = s.t(0, Astrologer.TURN);
            left = new Vec3(0.5, 3.6 - 1.2 * (pull * 3 % 1), 0.7);
            right = new Vec3(-0.6, 3.6 - 1.2 * ((pull * 3 + 0.5) % 1), 0.7);
            twist = 20 * Mth.sin(pull * 9.4f);
            holds = false;
        } else if (s.is(Act.LOST)) {
            left = new Vec3(0.2, 2.9, 0.65);
            right = new Vec3(-1.4 + 0.3 * Mth.sin(t * 0.2f), 3.4, 1.2);
            back = -12;
            bow = 14;
            holds = false;
        } else if (s.is(Act.RODS)) {
            float back2 = s.t(0, 10), go = s.t(Astrologer.ROD - 3, Astrologer.ROD + 2);
            right = new Vec3(-1.6 + 2.8 * go, 1.7, 0.2 + 1.2 * go);
            twist = -50 * back2 + 100 * go;
            back = 16;
        } else if (s.is(Act.HANDS)) {
            right = new Vec3(-0.3, 2.3, 0.6 + 1.7 * s.t(4, Astrologer.HAND));
            back = 4;
            bow = 10;
            holds = false;
        } else if (s.is(Act.SOUNDS)) {
            right = new Vec3(-0.9, 1 + 0.35 * Math.max(0, Mth.sin(s.age * 0.48f)), 1);
            sway = 14;
        } else if (s.is(Act.LOOSENS)) {
            float apart = s.t(24, 44);
            left = new Vec3(0.2 + 1.4 * apart, 2.6, 1);
            right = new Vec3(-0.2 - 1.8 * apart, 2.6, 1);
            holds = false;
        } else if (s.is(Act.PULLS)) {
            right = new Vec3(-0.6, 4 - 2.8 * s.t(Astrologer.PULL - 8, Astrologer.PULL), 0.7);
            holds = false;
        } else if (s.is(Act.JOINS) || s.is(Act.SIGNS)) {
            right = new Vec3(-0.8 + Mth.sin(s.age * 0.22f), 3.1 + 0.4 * Mth.cos(s.age * 0.31f), 0.9);
            left = new Vec3(0.7, 3 + 0.3 * Mth.sin(s.age * 0.27f), 0.8);
            holds = false;
        } else if (s.is(Act.FEELS)) {
            kneel = s.t(0, 8) * (1 - s.t(Astrologer.FEEL + 10, Astrologer.FEEL + 22));
            float go = s.t(Astrologer.FEEL - 4, Astrologer.FEEL + 3);
            right = new Vec3(-2 + 4.2 * go, 0.3 + 0.9 * kneel, 0.4 + 1.5 * Mth.sin(go * 3.14f));
            bow = 40 * kneel;
            back = 10;
            holds = false;
        } else if (s.is(Act.ENDS)) {
            back = 44;
            left = new Vec3(0.75, 1.3, 0.2);
            right = new Vec3(-0.75, 0.9, 0.2);
            sway = 0;
            // From the hem up.
            float stone = s.t(50, Astrologer.END - 10);
            int c = (int) (255 - 95 * stone);
            r.tint(0xFF000000 | c << 16 | Math.min(255, c + 12) << 8 | c);
        } else if (s.form == 0) {
            // His fingers on the chart.
            bow = 8;
            right = new Vec3(-0.7, 0.9, 0.7 + 0.08 * Mth.sin(t * 0.3f));
        }
        r.push().move(0, -0.9 * kneel, 0).turn(twist);
        // The robe, wide at the hem.
        r.stand(DEEP, 1.25, 0.24, 1.05).push().move(0, 0.2, 0).stand(ROBE, 1.05, 0.7, 0.85).move(0, 0.65, 0).stand(ROBE, 0.86, 0.75, 0.68).pop();
        r.push().move(0, 1.45, 0).stand(TRIM, 0.84, 0.1, 0.66).pop();
        r.push().move(0, 1.5, 0).nod(bow).lean(sway * 0.4f);
        r.stand(ROBE, 0.8, 1.05, 0.55).push().move(0, 0.95, 0).stand(DEEP, 1.05, 0.22, 0.62).pop();
        r.box(TRIM, -0.06, 0.05, 0.27, 0.06, 1, 0.31);
        head(r, back, sway, s, t);
        r.pop();
        double b = Math.toRadians(bow);
        Vec3 up = new Vec3(0, 1.5 + 1.02 * Math.cos(b), 1.02 * Math.sin(b));
        arm(r, up.add(0.5, 0, 0), left, 0.2, 1);
        arm(r, up.add(-0.5, 0, 0), right, 0.22, -1);
        if (holds) {
            // The sighting rod.
            r.push().move(right.x, right.y, right.z + 0.1);
            if (s.is(Act.RODS)) r.nod(82).move(0, 0.5, 0);
            r.box(ROD, -0.05, -1, -0.05, 0.05, 1.3, 0.05).box(TRIM, -0.12, 1.25, -0.04, 0.12, 1.49, 0.04).box(BURNT, -0.05, 1.31, -0.05, 0.05, 1.43, 0.05).pop();
        }
        r.pop();
        r.plain();
    }

    private static int shut(Figure f) {
        return new int[] {30, 40, 50, 70}[f.ordinal()];
    }

    private static void head(Rig r, float back, float sway, FightState s, float t) {
        r.push().move(0, 1.12, 0).nod(-back).lean(sway);
        r.stand(SKIN, 0.2, 0.12, 0.2).move(0, 0.1, 0).stand(SKIN, 0.52, 0.56, 0.52);
        for (int k = -1; k < 2; k += 2) r.box(BURNT, 0.13 * k - 0.09, 0.27, 0.23, 0.13 * k + 0.09, 0.44, 0.275).box(BURNT, 0.13 * k - 0.03, 0.05, 0.255, 0.13 * k + 0.03, 0.28, 0.27);
        r.box(BEARD, -0.2, -0.5, 0.17, 0.2, 0.13, 0.31).box(BEARD, -0.11, -0.78, 0.18, 0.11, -0.5, 0.28).box(BURNT, -0.08, 0.1, 0.25, 0.08, s.is(Act.DRAWS) ? 0.2 : 0.14, 0.32);
        // A flat cap, with the sky's pole sticking out of it.
        r.box(ROBE, -0.34, 0.5, -0.34, 0.34, 0.66, 0.34).box(TRIM, -0.35, 0.5, -0.35, 0.35, 0.55, 0.35).box(TRIM, -0.03, 0.66, -0.03, 0.03, 0.95, 0.03);
        r.pop();
    }

    private static void arm(Rig r, Vec3 from, Vec3 to, double w, int side) {
        Vec3 mid = from.lerp(to, 0.5).add(0.28 * side, -0.12, -0.12);
        limb(r, from, mid, ROBE, w + 0.12);
        limb(r, mid, to, ROBE, w);
        limb(r, to, to.add(to.subtract(mid).normalize().scale(0.3)), SKIN, w * 0.75);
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
            case "star" -> star(r, s);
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
        r.tint(colour & 0xFFFFFF | 0x48000000).push().move(0, y, 0).turn(-age).round(GLOW, w * 1.35, w * 1.35, w * 1.35).pop().plain();
    }

    private static void star(Rig r, FightRenderers.PropState s) {
        int is = s.state & 7;
        double up = (s.state >> 3) / 4.0;
        // What it hangs by, and its glass.
        if (is < 4 && up > 5) r.box("copper_block", -0.03, 0.9, -0.03, 0.03, 2.6, 0.03);
        for (int k = 0; k < 4; k++) r.push().move(0, 0.4, 0).turn(k * 90 + 45).box(TRIM, 0.5, -0.45, -0.03, 0.56, 0.45, 0.03).pop();
        r.box(TRIM, -0.3, 0.86, -0.3, 0.3, 0.92, 0.3).box(TRIM, -0.3, -0.1, -0.3, 0.3, -0.04, 0.3);
        if (is == 2) r.push().move(0, 0.4, 0).round(BURNT, 0.4, 0.4, 0.4).pop();
        else {
            float beat = is == 3 ? 1.35f : is == 1 ? 0.8f : 1 + 0.06f * Mth.sin(s.age * 0.13f + (float) up);
            gem(r, 0.95 * beat, s.age, is == 1 || is == 4 ? 0xFFB4A888 : is == 3 ? 0xFFFFFFFF : 0xFFFFEFB8);
            // Its stud in the chart, right under it.
            if (up > 1) {
                int a = is == 3 ? 230 : is == 1 ? 200 : 120;
                r.bright(true).tint(a << 24 | (is == 1 ? 0xFFC070 : 0xE8F0FF)).push().move(0, -up + 0.03, 0).turn(45);
                double w = is == 3 ? 0.55 : 0.36;
                r.box(GLOW, -w, 0, -w, w, 0.02, w).turn(45).box(GLOW, -w * 0.85, 0.005, -w * 0.85, w * 0.85, 0.025, w * 0.85).pop().plain();
                if (is == 1) r.bright(true).tint(0x40FFD090).box(GLOW, -0.05, -up, -0.05, 0.05, 0, 0.05).plain();
            }
        }
        if (s.tied != null) {
            Vec3 d = s.tied.add(0, 0.2, 0);
            r.push().move(0, 0.4, 0).bright(true).tint(0xFFF4F8FF);
            limb(r, Vec3.ZERO, d, GLOW, 0.09);
            r.tint(0x50A8C8FF);
            limb(r, Vec3.ZERO, d, GLOW, 0.26);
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
            event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(), far * 0.75f));
            return;
        }
    }
}
