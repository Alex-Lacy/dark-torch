package darktorch.garden.fledge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.client.Shaders;
import darktorch.garden.fledge.Flair;
import darktorch.garden.fledge.FledgeBird;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * How well a bird flies, as it's drawn: what {@link Flair} says of its wings and the rest of it, the two ribbons behind one that flourishes, and the down that a
 * rough one loses. All of it is laid over what {@link Motion} makes of the bird. The ribbons and the down are shapes in the bird's own light, and no particles.
 */
final class Flourish {
    private static final Map<FledgeBird, Flourish> ALL = new WeakHashMap<>();

    /** The ribbons are as long as the tips have come in this time (ticks), or this far (blocks), whichever is less; so wide at the wing (blocks); and gone so soon after they stop. */
    private static final float LASTS = 10, WIDE = 3 / 16f, GOES = 6;
    private static final double LONGEST = 10;
    /** This much of the width is in the full colour, and the edge in so much of it. */
    private static final float BRIGHT = 2 / 3f, EDGE = 0.55f;
    /** Where the tips were is kept this often (ticks). One that moved further than this at once was put somewhere else (blocks). */
    private static final double EVERY = 0.5, JUMPS = 6;
    /** A puff: how many flat bits, how wide (blocks), how fast they sink (blocks a tick), how long they last. */
    private static final int BITS = 9;
    private static final float BIT = 5 / 16f, SINKS = 0.02f, STAYS = 24;

    private record Tips(double time, Vec3 left, Vec3 right) {}

    private record Puff(double time, List<Vec3> bits, int colour) {}

    /** What is to be drawn, from where the bird is. */
    record Drawn(List<Vec3> left, List<Vec3> right, List<Float> wide, int ribbon, List<Vec3> bits, List<Float> sizes, int down) {}

    private final Deque<Tips> tips = new ArrayDeque<>();
    private final List<Puff> puffs = new ArrayList<>();
    private double off = -1000;
    private boolean on, mirrored;
    private int shed, side = 1, colour;

    static void forget() {
        ALL.clear();
    }

    /** Something of it may still be in sight when the bird isn't. */
    static boolean trails(FledgeBird bird) {
        Flourish f = ALL.get(bird);
        return f != null && (f.on || !f.tips.isEmpty() || !f.puffs.isEmpty());
    }

    static void extract(FledgeBird bird, BirdState s, float partial, BirdArt art) {
        Flair flair = bird.flair(partial);
        s.grade = bird.flown();
        Flourish f = ALL.get(bird);
        if (f == null) {
            if (flair.equals(Flair.NONE)) return;
            ALL.put(bird, f = new Flourish());
        }
        f.extract(bird, flair, s, partial, art);
    }

    private void extract(FledgeBird bird, Flair flair, BirdState s, float partial, BirdArt art) {
        double now = bird.level().getGameTime() + (double) partial;
        // It rolls the way it already leans.
        if (flair.roll() <= 0) side = s.bank < 0 ? -1 : 1;
        // The wing that gets away from it first is the one that whoever looks can see: the other is behind the rest of it, seen from the side.
        Vec3 left = Vec3.directionFromRotation(0, s.bodyRot - 90);
        if (flair.left() == 0 && flair.right() == 0 && flair.bank() == 0) mirrored = left.dot(Minecraft.getInstance().gameRenderer.mainCamera().position().subtract(s.x, s.y, s.z)) < 0;
        if (mirrored) flair = flair.mirrored();
        s.flair = flair;
        float gone = Math.abs(flair.left() + flair.right());
        // It loses the turn it was leaning into.
        s.bank = s.bank * (1 - gone) + flair.bank() + side * 360 * flair.roll();
        // While one wing has got away the other is held out and still, or a beat would hide it.
        s.glide = Math.max(s.glide, Math.max(flair.glide(), gone));
        // Across the way it flies, so that it shows from the side as well as from the front, however steeply it comes.
        s.slides = left.scale(flair.aside()).add(Vec3.directionFromRotation(90 - s.pitch, s.bodyRot).scale(flair.drop()));
        Vec3 at = new Vec3(s.x, s.y, s.z);
        if (flair.shed() > shed) puffs.add(puff(at.add(s.slides).add(0, 0.45, 0), now, s.look.body(), bird.getRandom()));
        shed = flair.shed();
        puffs.removeIf(p -> now - p.time > STAYS || now < p.time);
        ribbons(flair, s, at, now, art);
        s.flourish = drawn(at, now);
    }

    private static Puff puff(Vec3 at, double now, int colour, RandomSource random) {
        List<Vec3> bits = new ArrayList<>();
        for (int i = 0; i < BITS; i++) bits.add(at.add(random.nextGaussian() * 0.26, random.nextGaussian() * 0.22, random.nextGaussian() * 0.26));
        return new Puff(now, bits, colour);
    }

    private void ribbons(Flair flair, BirdState s, Vec3 at, double now, BirdArt art) {
        if (flair.ribbon()) {
            colour = Palette.of(s.ribbon).body();
            Vec3[] local = art.tips(s);
            Tips t = new Tips(now, at.add(local[0]), at.add(local[1]));
            if (!on || !tips.isEmpty() && (now < tips.getLast().time || tips.getLast().left.distanceTo(t.left) > JUMPS)) tips.clear();
            // The last is always where they are now. It stays when it's old enough, or makes way for the next.
            if (tips.size() > 1) {
                Tips last = tips.removeLast();
                if (last.time - tips.getLast().time >= EVERY) tips.add(last);
            }
            tips.add(t);
            on = true;
        } else if (on) {
            on = false;
            off = now;
        }
        double from = on ? now - LASTS : off - LASTS * (1 - (now - off) / GOES);
        while (!tips.isEmpty() && (tips.getFirst().time < from || now - off > GOES && !on)) tips.removeFirst();
    }

    private Drawn drawn(Vec3 at, double now) {
        if (tips.size() < 2 && puffs.isEmpty()) return null;
        List<Vec3> left = new ArrayList<>(), right = new ArrayList<>(), bits = new ArrayList<>();
        List<Float> wide = new ArrayList<>(), sizes = new ArrayList<>();
        if (tips.size() > 1) {
            double far = 0, head = tips.getLast().time;
            Tips was = null;
            float shrinks = on ? 1 : (float) Mth.clamp(1 - (now - off) / GOES, 0, 1);
            for (Tips t : tips.reversed()) {
                if (was != null) far += t.left.distanceTo(was.left);
                was = t;
                left.add(t.left.subtract(at));
                right.add(t.right.subtract(at));
                float gone = (float) Math.max((head - t.time) / LASTS / Math.max(shrinks, 0.01f), far / LONGEST / Math.max(shrinks, 0.01f));
                wide.add(WIDE * Math.max(0, 1 - gone));
                if (gone >= 1) break;
            }
            rounded(left);
            rounded(right);
            List<Float> each = List.copyOf(wide);
            wide.clear();
            for (int i = 0; i < each.size(); i++) for (int k = 0; k < (i + 1 < each.size() ? BETWEEN : 1); k++) wide.add(k == 0 ? each.get(i) : Mth.lerp((float) k / BETWEEN, each.get(i), each.get(i + 1)));
        }
        int down = -1;
        for (Puff p : puffs) {
            float age = (float) (now - p.time);
            down = p.colour;
            for (Vec3 b : p.bits) {
                bits.add(b.subtract(at).add(0, -SINKS * age, 0));
                sizes.add(BIT * (1 - age / STAYS));
            }
        }
        return new Drawn(left, right, wide, colour, bits, sizes, down);
    }

    /** So many short pieces from one place that was kept to the next, so that a roll is no polygon where few frames are drawn. */
    private static final int BETWEEN = 3;

    private static void rounded(List<Vec3> way) {
        List<Vec3> at = List.copyOf(way);
        way.clear();
        for (int i = 0; i + 1 < at.size(); i++) {
            Vec3 a = at.get(Math.max(0, i - 1)), b = at.get(i), c = at.get(i + 1), d = at.get(Math.min(at.size() - 1, i + 2));
            for (int k = 0; k < BETWEEN; k++) {
                float t = (float) k / BETWEEN;
                way.add(new Vec3(Mth.catmullrom(t, (float) a.x, (float) b.x, (float) c.x, (float) d.x), Mth.catmullrom(t, (float) a.y, (float) b.y, (float) c.y, (float) d.y),
                        Mth.catmullrom(t, (float) a.z, (float) b.z, (float) c.z, (float) d.z)));
            }
        }
        way.add(at.getLast());
    }

    // ---- Drawing it ----

    /** @param camera from where the bird is */
    static void submit(Drawn d, PoseStack pose, SubmitNodeCollector to, int light, Vec3 camera) {
        to.submitCustomGeometry(pose, RenderTypes.entityCutout(Shaders.WHITE), (p, out) -> {
            strip(d.left, d.wide, d.ribbon, p, out, light, camera);
            strip(d.right, d.wide, d.ribbon, p, out, light, camera);
            for (int i = 0; i < d.bits.size(); i++) {
                Vec3 at = d.bits.get(i), eye = camera.subtract(at).normalize(), across = eye.cross(new Vec3(0, 1, 0)).normalize().scale(d.sizes.get(i) / 2), up = across.cross(eye).normalize().scale(d.sizes.get(i) / 2);
                quad(p, out, d.down, light, at.subtract(across).subtract(up), at.add(across).subtract(up), at.add(across).add(up), at.subtract(across).add(up));
            }
        });
    }

    /** One ribbon, turned everywhere to face whoever looks. */
    private static void strip(List<Vec3> at, List<Float> wide, int colour, PoseStack.Pose p, VertexConsumer out, int light, Vec3 camera) {
        int dark = ARGB.color(255, (int) (ARGB.red(colour) * EDGE), (int) (ARGB.green(colour) * EDGE), (int) (ARGB.blue(colour) * EDGE));
        Vec3 side = null;
        Vec3[] was = null;
        for (int i = 0; i < at.size(); i++) {
            Vec3 along = at.get(Math.min(i + 1, at.size() - 1)).subtract(at.get(Math.max(i - 1, 0))), across = along.cross(camera.subtract(at.get(i)));
            if (across.lengthSqr() > 1.0E-8) {
                across = across.normalize();
                // It doesn't flip over where it turns.
                side = side != null && side.dot(across) < 0 ? across.scale(-1) : across;
            }
            if (side == null) continue;
            float w = wide.get(i);
            Vec3 mid = at.get(i);
            Vec3[] now = {mid.subtract(side.scale(w / 2)), mid.add(side.scale(w * (BRIGHT - 0.5))), mid.add(side.scale(w / 2))};
            if (was != null) {
                quad(p, out, colour, light, was[0], was[1], now[1], now[0]);
                quad(p, out, dark, light, was[1], was[2], now[2], now[1]);
            }
            was = now;
        }
    }

    private static void quad(PoseStack.Pose p, VertexConsumer out, int colour, int light, Vec3... corners) {
        for (int i = 0; i < 4; i++) {
            Vec3 c = corners[i];
            out.addVertex(p, (float) c.x, (float) c.y, (float) c.z).setColor(colour).setUv(i == 1 || i == 2 ? 1 : 0, i > 1 ? 1 : 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
        }
    }
}
