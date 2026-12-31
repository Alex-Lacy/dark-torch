package darktorch.garden.dim.client;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.client.Shaders;
import darktorch.client.abyss.AbyssSky;
import darktorch.garden.dim.Dim;
import darktorch.garden.dim.DimNet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/**
 * How a Run is shown (the Dark Room spec, section 17.2), worked out from the hops every client already has: which side of the lane each of the two
 * runners keeps to, where in a cell each is, who goes over whom, and who is ahead. A runner rests at the far edge of the cell it has crossed, so that
 * what stands in the next one is met in the middle of the next hop. First draft art; needs Astra review.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class DimRun {
    private DimRun() {}

    /** How far from the middle of the last cell before a wall a runner stops, and how near to each other two are when one goes over the other, in cells. */
    private static final float LAST = 0.14f, NEAR = 0.98f;
    /** Two abreast are drawn this far apart, whoever leads in front, so that a change of the lead is always a leap and never a muddle; and how far to each side of their cell the two stand before and after. */
    private static final float SPREAD = 0.62f, ASIDE = 0.3f;
    /** How much further on the other must be before it is said to lead, so that two abreast don't flicker. */
    private static final float CLEAR = 0.12f;
    /** How long after the end the runners go back into their cells, in ticks. */
    private static final float ENDS = 60;
    /** How long the lead takes to change hands on the glass, in ticks, and how long the marks stay after the end. */
    private static final float CHANGES = 12;

    /** One runner: where its hop began and ends along the window, to the viewer's right; how far it has run; and which way. */
    private static final class Runner {
        float from, to, before, now, ran, shown;
        int hop, way, ready;
        /** Where it turned, if it has, and how far it had run by then. */
        float turned = -1, turn;
    }

    /** The two of a race, and what their glass shows. */
    private static final class Race {
        Dim a, b;
        Dim leads;
        float changed = -1000;
        /** Whether the lead has been somebody else's, and not only just taken from nobody. */
        boolean changes;
        /** Whoever was ahead when a pane was last passed, by its place along the window. */
        final Map<Integer, Dim> first = new java.util.HashMap<>();
    }

    private static final Map<Dim, Runner> RUNNERS = new WeakHashMap<>();
    private static final List<Race> RACES = new ArrayList<>();

    static boolean runs(Dim e) {
        return e.act() == Dim.RUN_READY || e.act() == Dim.RUN_CELL || e.act() == Dim.RUN_END;
    }

    private static float along(BlockPos p, Vec3 right) {
        return (float) Vec3.atCenterOf(p).dot(right);
    }

    /** Whether a runner can go on into a cell: it is no wall and holds no full block, and it isn't where the note block stands. */
    private static boolean open(Level level, BlockPos p) {
        return !level.getBlockState(p).isCollisionShapeFullBlock(level, p);
    }

    /**
     * How far out of its cell a runner is. The glass is a block thick and empty, so the track is in it, before everything the course is made of: yours goes next
     * to the room, and the other half a step behind.
     */
    static float lane(Dim e, DimPose.Of o) {
        float k = e.act() == Dim.RUN_READY ? Mth.smoothstep(Mth.clamp(o.into / 10, 0, 1)) : e.act() == Dim.RUN_END ? 1 - Mth.smoothstep(Mth.clamp((o.into - ENDS) / 10, 0, 1)) : 1;
        return k * (o.front ? 1 : 0.62f);
    }

    /**
     * Called for each Dim drawn that is in a race. Gives where along the window it is, measured from the middle of the cell its hop goes to, and fills in how it
     * meets the other: {@code o.over} and {@code o.under}.
     */
    static float place(Dim e, DimPose.Of o, Vec3 right, float partial) {
        Runner r = RUNNERS.computeIfAbsent(e, d -> new Runner());
        BlockPos to = DimRenderer.cell(e);
        float mid = along(to, right), t = e.now() + partial;
        Dim mate = mate(e);
        // Whichever of the Pair waits at the far end takes over what the other has run.
        if (mate != null && e.act() == Dim.RUN_CELL && r.ran == 0 && RUNNERS.get(mate) instanceof Runner m && m.ran > 0 && r.to != 0) {
            r.before = r.turned = m.ran;
            r.ran = m.ran;
            r.turn = m.to;
            r.from = r.to = r.now = m.to;
            for (Race q : RACES) {
                if (q.b == mate) q.b = e;
                if (q.a == mate) q.a = e;
                if (q.leads == mate) q.leads = e;
                q.first.replaceAll((k, d) -> d == mate ? e : d);
            }
        }
        if (e.act() == Dim.RUN_READY && r.ready != e.actTick() && (mate == null || r.ran == 0)) {
            r.ready = e.actTick();
            r.from = r.to = r.now = mid;
            r.ran = r.before = 0;
            r.turned = -1;
            r.hop = e.hopTick();
            r.way = 0;
        } else if (r.way == 0 && r.ran == 0 && r.to == 0 && r.hop == 0) {
            r.from = r.to = r.now = mid;
            r.hop = e.act() == Dim.RUN_CELL ? 0 : e.hopTick();
        }
        if (e.act() == Dim.RUN_CELL && e.hopTick() != 0 && e.hopTick() != r.hop) {
            r.hop = e.hopTick();
            BlockPos step = to.subtract(e.from());
            int way = (int) Math.signum(step.getX() * right.x + step.getZ() * right.z);
            r.before += Math.abs(r.to - r.from);
            r.from = r.to;
            if (r.way != 0 && way != r.way) {
                r.turned = r.before;
                r.turn = r.from;
            }
            r.way = way;
            // Its feet are on the far edge of the cell when it has crossed it, or as far in as there is room.
            r.to = mid + r.way * (open(e.level(), to.relative(e.front().getCounterClockWise(), r.way)) ? 0.5f : LAST);
        }
        float f = r.hop == 0 || e.hopLength() == 0 ? 1 : Mth.clamp((t - r.hop) / e.hopLength(), 0, 1), whole = Math.abs(r.to - r.from);
        // Out of the end of the window there is more than a cell to go. The first of it is only getting under way.
        float extra = Math.max(0, whole - 1), start = extra > 0 ? 0.22f * Math.min(1, extra / 0.3f) : 0;
        float gone = f < start ? extra * f / start : extra + (whole - extra) * DimPose.crosses(o.arg & 15, (f - start) / (1 - start));
        if (e.act() != Dim.RUN_CELL) gone = whole;
        r.now = r.from + Math.signum(r.to - r.from) * gone;
        r.ran = r.before + gone;
        o.crossing = e.act() == Dim.RUN_CELL && f < 1 ? Mth.clamp((f - start) / (1 - start), 0, 1) : -1;
        o.way = r.way;
        o.front = !e.is(Dim.CALLER);

        o.over = o.under = o.sprung = 0;
        r.shown = r.now;
        Race race = race(e, t);
        if (race != null) {
            Dim d = race.a == e ? race.b : race.a;
            Runner q = RUNNERS.get(d);
            // Two of one owner's, or of two owners': one of them has to take the back.
            if (!e.is(Dim.CALLER) && !d.is(Dim.CALLER)) o.front = e.getId() < d.getId();
            if (q != null) meet(e, d, r, q, race, o, t);
        }
        // Lined up, and home again, they stand side by side.
        float aside = e.act() == Dim.RUN_READY ? 1 : e.act() == Dim.RUN_END ? Mth.clamp(o.into / 8, 0, 1) : r.ran < 1 ? 1 - r.ran : 0;
        float side = o.front ? -ASIDE : ASIDE;
        if (e.act() == Dim.RUN_END && race != null) {
            // One that was still a cell behind stops there, and stays on that side of the other.
            float far = mid - along(DimRenderer.cell(race.a == e ? race.b : race.a), right);
            if (Math.abs(far) > 0.5f) side = Math.signum(far) * ASIDE;
        }
        return r.shown - mid + side * aside;
    }

    private static void meet(Dim e, Dim d, Runner r, Runner q, Race race, DimPose.Of o, float t) {
        count(race, t);
        if (race.leads == null || e.act() == Dim.RUN_END || d.act() == Dim.RUN_END) return;
        boolean mine = race.leads == e;
        float changing = Mth.clamp((t - race.changed) / CHANGES, 0, 1), k = Mth.smoothstep(changing);
        // Whoever is behind is drawn clear of the one ahead, and they change over while the lead does.
        float back = Math.min(0, q.ran - SPREAD - r.ran), shift = !mine ? k * back : race.changes ? (1 - k) * back : 0;
        if (r.turned < 0 || r.ran + shift < r.turned - 3) r.shown = r.now + r.way * shift;
        else r.shown = r.turn + r.way * Math.abs(r.ran + shift - r.turned);
        float leap = race.changes && changing < 1 ? Mth.sin(Mth.PI * changing) : 0;
        if (mine) o.over = leap;
        else o.under = leap;
        // One on the way home over one on the way out.
        if (r.way != q.way) {
            float near = Mth.smoothstep(Mth.clamp((NEAR - Math.abs(r.shown - q.shown)) / 0.4f, 0, 1));
            if (r.ran > q.ran) o.over = Math.max(o.over, near);
            else o.under = Math.max(o.under, near);
        }
        o.underSide = Mth.clamp((q.shown - r.shown) * 1.6f, -1, 1);
    }

    /** Whoever watches looks at the one in front. */
    static void watch(Dim e, DimPose.Of o, Vec3 right) {
        for (Race q : RACES) {
            if (q.a.isRemoved() || q.a.level() != e.level() || q.a.front() != e.front() || q.a.blockPosition().getY() != e.blockPosition().getY()) continue;
            Runner a = RUNNERS.get(q.a), b = RUNNERS.get(q.b);
            if (a == null || b == null) continue;
            float mine = along(DimRenderer.cell(e), right), far = (q.leads == q.b ? b.shown : a.shown) - mine, near = Math.min(Math.abs(a.shown - mine), Math.abs(b.shown - mine));
            o.looksAtSpot = true;
            o.looksAtPlayer = false;
            o.lookX = Mth.clamp(far * 0.8f, -1.15f, 1.15f);
            o.lookY = 0.2f;
            o.passes = Mth.clamp(1.6f - near, 0, 1);
            return;
        }
    }

    /** The other of the Pair, or null. */
    private static Dim mate(Dim e) {
        if (e.caller() != Dim.PAIR) return null;
        for (Dim d : RUNNERS.keySet()) if (d != e && d.caller() == Dim.PAIR && !d.isRemoved() && d.level() == e.level() && d.front() == e.front() && d.distanceToSqr(e) < 1600) return d;
        return null;
    }

    /** Whether it is the one of the Pair that runs home, and only waits so far. */
    private static boolean second(Dim e) {
        Dim m = mate(e);
        return m != null && m.getId() < e.getId();
    }

    private static boolean over(Race q, Level level) {
        return q.a.isRemoved() || q.b.isRemoved() || q.a.level() != level || !runs(q.a) && !runs(q.b);
    }

    /** The race a Dim is in, or null if nobody runs against it. */
    private static Race race(Dim e, float t) {
        RACES.removeIf(q -> over(q, e.level()));
        for (Race q : RACES) if (q.a == e || q.b == e) return q;
        if (mate(e) != null && (second(e) || RUNNERS.get(e).ran > 0)) return null;
        for (Dim d : RUNNERS.keySet()) {
            if (d == e || d.isRemoved() || !runs(d) || second(d) || d.is(Dim.CALLER) == e.is(Dim.CALLER) && d.is(Dim.CALLER) || d.level() != e.level() || d.front() != e.front()) continue;
            BlockPos far = DimRenderer.cell(d).subtract(DimRenderer.cell(e));
            Direction right = e.front().getCounterClockWise();
            if (far.getY() != 0 || Math.abs(far.getX() * right.getStepX() + far.getZ() * right.getStepZ()) != Math.abs(far.getX()) + Math.abs(far.getZ())) continue;
            Race q = new Race();
            q.a = e;
            q.b = d;
            RACES.add(q);
            return q;
        }
        return null;
    }

    // ---- On the glass ----

    @SubscribeEvent
    static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (RACES.isEmpty() || mc.level == null) return;
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        PoseStack pose = event.getPoseStack();
        RACES.removeIf(q -> over(q, mc.level));
        List<Race> now = List.copyOf(RACES);
        for (Race q : now) count(q, q.a.now() + part);
        event.getSubmitNodeCollector().order(DimFx.LAST).submitCustomGeometry(pose, AbyssSky.CLOUD, (p, out) -> {
            for (Race q : now) marks(new DimFx.Ink(p, out, eye, true), q, q.a.now() + part);
        });
        Shaders.light(event.getSubmitNodeCollector().order(DimFx.LAST), pose, (p, out) -> {
            for (Race q : now) marks(new DimFx.Ink(p, out, eye, false), q, q.a.now() + part);
        });
    }

    /** Who is ahead, and who was first over each pane. */
    private static void count(Race q, float t) {
        Runner a = RUNNERS.get(q.a), b = RUNNERS.get(q.b);
        if (a == null || b == null) return;
        if (q.a.act() == Dim.RUN_READY && a.ran == 0 || q.b.act() == Dim.RUN_READY && b.ran == 0) {
            q.leads = null;
            q.first.clear();
            return;
        }
        Dim ahead = a.ran > b.ran + CLEAR ? q.a : b.ran > a.ran + CLEAR ? q.b : q.leads;
        if (ahead != q.leads && q.a.act() != Dim.RUN_END && q.b.act() != Dim.RUN_END) {
            q.changes = q.leads != null;
            q.leads = ahead;
            q.changed = t;
        }
        if (q.leads != null && q.leads.act() == Dim.RUN_CELL) q.first.put(Mth.floor((q.leads == q.a ? a : b).now), q.leads);
        // Won: all of it is the winner's.
        for (Dim d : new Dim[] {q.a, q.b}) if (d.act() == Dim.RUN_END && d.actArg() == 1 && t - d.actTick() < 100) for (var e : q.first.entrySet()) if (t - d.actTick() > 2 * Math.abs(e.getKey() - (d == q.a ? a : b).now)) e.setValue(d);
    }

    /** Along the foot of the glass, each pane in the colour of whoever was first over it. */
    private static void strip(DimFx.Ink ink, Race q, Direction front, Vec3 right, Vec3 up, double floor) {
        if (!ink.laid()) return;
        Vec3 from = Vec3.atCenterOf(DimRenderer.cell(q.a)).add(Vec3.atLowerCornerOf(front.getUnitVec3i()).scale(PROUD));
        for (var e : q.first.entrySet()) {
            Vec3 at = from.add(right.scale(e.getKey() - from.dot(right)));
            ink.square(new Vec3(at.x, floor + 0.015, at.z).add(right.scale(0.04)), right.scale(0.92), up.scale(0.07), e.getValue().belly(), 1);
        }
    }

    private static void marks(DimFx.Ink ink, Race q, float t) {
        Runner a = RUNNERS.get(q.a), b = RUNNERS.get(q.b);
        if (q.leads == null || a == null || b == null) return;
        Runner lead = q.leads == q.a ? a : b, last = lead == a ? b : a;
        Direction front = q.leads.front();
        Vec3 right = Vec3.atLowerCornerOf(front.getCounterClockWise().getUnitVec3i()), up = new Vec3(0, 1, 0);
        // Flies from the one who led to the one who leads now.
        float k = Mth.smoothstep(Mth.clamp((t - q.changed) / CHANGES, 0, 1)), x = q.changes ? Mth.lerp(k, last.shown, lead.shown) : lead.shown;
        BlockPos cell = DimRenderer.cell(q.leads);
        Vec3 mid = Vec3.atCenterOf(cell), at = mid.add(right.scale(x - mid.dot(right))).add(Vec3.atLowerCornerOf(front.getUnitVec3i()).scale(PROUD));
        double floor = cell.getY();
        pennant(ink, new Vec3(at.x, floor + 0.83 + 0.1 * Mth.sin(Mth.PI * k), at.z), right, up, lead.way == 0 ? 1 : -lead.way, q.leads.belly(), t, 1 + 0.5f * DimPose.during(t - q.changed, 0, CHANGES + 6, 5));
    }

    /** Just before the glass. */
    private static final double PROUD = 1.506;

    /** A little flag, its pole at the leader and its tail flying behind it. */
    private static void pennant(DimFx.Ink ink, Vec3 at, Vec3 right, Vec3 up, int behind, int rgb, float t, float big) {
        double px = big / 32;
        if (!ink.laid()) {
            DimFx.disc(ink, at.add(right.scale(behind * 5 * px)).add(0, 1 * px, 0), right, up, (float) (11 * px), rgb, 0.3f);
            return;
        }
        for (int j = -7; j <= 5; j++) ink.square(at.add(right.scale(-px)).add(0, j * px, 0), right.scale(2 * px), up.scale(px), 0xFFF6DC, 1);
        for (int i = 1; i <= 12; i++) {
            int half = (int) Math.ceil((13 - i) * 0.36);
            double wave = Math.round(1.2 * Mth.sin(i * 0.55f - t * 0.5f) * i / 12);
            for (int j = -half; j <= half; j++) ink.square(at.add(right.scale((behind * i - 0.5) * px)).add(0, (j + 1 + wave) * px, 0), right.scale(px), up.scale(px), Math.abs(j) == half ? DimLook.lit(rgb, 0.7f) & 0xFFFFFF : DimFx.pale(rgb, 0.1f), 1);
        }
    }
}
