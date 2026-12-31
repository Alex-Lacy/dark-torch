package darktorch.garden.dim.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.Shaders;
import darktorch.garden.dim.Dim;
import darktorch.garden.dim.DimNet;
import darktorch.garden.dim.Kind;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Draws a Dim (the Dark Room spec, sections 2 and 8.2) from its synced data: where it is in its hop, how it holds itself, the light it
 * throws behind it and on its floor, and then the body itself, which {@link DimLook} puts together.
 */
final class DimRenderer extends EntityRenderer<Dim, DimRenderer.State> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("garden_dim_dim"), "main");
    /** The body is lit at least this much, or it is a hole in the dark. */
    private static final int LEAST = 7;
    /** How bright a belly gets from a sip: more than this and it would be white. */
    private static final float BRIM = 1.45f;
    /** How long an outline takes to fill with colour, and when in that its tuft lights. */
    static final int FILLS = 36, TUFT_LIGHTS = 30;
    /** How far behind the middle of the body its halo hangs, and its slices. */
    private static final float BEHIND = 0.36f;
    private static final int SLICES = 28;
    /** The game's time is cut to this, so that it fits a float with room for parts of a tick. */
    private static final int DAY = 144000;

    private final DimLook look;
    /** For each Dim: the stage it is changing from, the one it is changing to, and when that began, so that no change is a jump. */
    private final Map<Dim, float[]> stages = new WeakHashMap<>();

    /** For each Dim: how far it leans for a light, to the right and toward the glass, and when that was. */
    private final Map<Dim, float[]> leans = new WeakHashMap<>();

    /** Every Dim drawn lately, by which each can tell when another is hopping over it. */
    private static final java.util.Set<Dim> SEEN = java.util.Collections.newSetFromMap(new WeakHashMap<>());

    static final class State extends EntityRenderState {
        final DimPose.Of of = new DimPose.Of();
        DimPose p = new DimPose();
        float stage, yaw, bright, iris, socket, halo, fill;
        int belly, tuft, sparks;
        /** Which of its sparks a star-counter in the window points at now, or -1. */
        int counted;
        boolean outline, eyesOnly, blackout, asleep, yours, filling, hiding, loose, guest;
        /** If it is the head of the one long sleeper, everyone in that; and whether it is itself taken into one already, with nothing of its own to draw. */
        List<DimSleeper.Length> sleeper = List.of();
        boolean taken;
        /** Its belly's pattern, the moon's phase for the one that follows it, and which side of a Dim at the edge of a light is lit: 1 the viewer's right, -1 the left. */
        int pattern, moon, half;
        double atX, atY, atZ;
        /** Raised (section 17): its grown body and flame, its lives, its elder's colour, what it would become and which way that is thrown, whether it is an elder, and which caller it is, or -1. */
        int body, flame, lives, streak, shadow, caller = -1, spill;
        boolean elder, ghost;
        float glow, level = -1, throwsAt, thrown;
        /** How far through a flare it is, or -1. */
        float flare = -1;
    }

    DimRenderer(EntityRendererProvider.Context context) {
        super(context);
        look = new DimLook(context.bakeLayer(LAYER));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected AABB getBoundingBoxForCulling(Dim e, float partial) {
        BlockPos a = e.from(), b = e.to();
        // The head of the long sleeper draws all of it.
        if (DimSleeper.head(e)) return super.getBoundingBoxForCulling(e, partial).inflate(16, 1, 16);
        AABB box = super.getBoundingBoxForCulling(e, partial).inflate(1);
        return a.equals(BlockPos.ZERO) || a.distSqr(b) > 400 ? box : box.minmax(new AABB(a)).minmax(new AABB(b));
    }

    /** The stage a body is at now, easing over from the last one. */
    private float stage(Dim e, float now) {
        float[] m = stages.computeIfAbsent(e, d -> new float[] {d.stage(), d.stage(), -100});
        if (m[1] != e.stage()) {
            m[0] = Mth.lerp(Mth.clamp((now - m[2]) / 6, 0, 1), m[0], m[1]);
            m[1] = e.stage();
            m[2] = now;
        }
        return Mth.lerp(Mth.smoothstep(Mth.clamp((now - m[2]) / 6, 0, 1)), m[0], m[1]);
    }

    @Override
    public void extractRenderState(Dim e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        int tick = e.now();
        DimPose.Of o = s.of;
        o.now = tick % DAY + partial;
        o.id = e.getId();
        o.kind = e.kind();
        o.act = e.act();
        o.arg = e.actArg();
        o.into = Math.max(0, tick - e.actTick() + partial);
        // The moon-calf sleeps the day away unless something is asked of it (section 10).
        o.asleep = s.asleep = e.is(Dim.ASLEEP) || o.kind == Kind.MOON_CALF && e.act() == Dim.IDLE && !e.is(Dim.OUTLINE) && !e.hopping() && !e.level().isDarkOutside();
        int grown = e.grown();
        // The change is shown before the body is told of it.
        if (e.act() == Dim.GROW_UP && o.into < DimRaised.GROWN) grown = DimRaised.turned(o.into, DimPage.flash()) ? e.actArg() : 0;
        s.body = grown & 15;
        s.flame = grown >> 4 & 3;
        o.bearing = grown >> 6 & 3;
        o.bond = e.bond();
        o.spring = e.knack(Dim.SPRING);
        o.slip = e.knack(Dim.SLIP);
        o.elder = s.elder = e.is(Dim.ELDER);
        o.caller = s.caller = e.caller();
        s.lives = s.caller >= 0 ? 0 : e.lives();
        s.streak = e.streak();
        s.shadow = e.shadow();
        s.glow = Math.min(1, e.knack(Dim.GLOW) / 20f);
        Direction front = e.front();
        s.yaw = front.toYRot();
        Vec3 right = Vec3.atLowerCornerOf(front.getCounterClockWise().getUnitVec3i()), ahead = Vec3.atLowerCornerOf(front.getUnitVec3i());

        // Where it is.
        BlockPos a = e.from(), b = e.to();
        boolean seated = !b.equals(BlockPos.ZERO);
        float since = e.hopTick() == 0 ? -1 : tick - e.hopTick() + partial;
        o.hop = since >= 0 && since < e.hopLength() + 14 && seated ? since : -1;
        o.hopLength = e.hopLength();
        o.hopSide = (float) right.dot(Vec3.atLowerCornerOf(b.subtract(a)));
        float k = o.hop < 0 ? 1 : DimPose.along(o.hop, o.hopLength);
        s.atX = seated ? Mth.lerp(k, a.getX(), b.getX()) + 0.5 : s.x;
        s.atY = seated ? Mth.lerp(k, a.getY(), b.getY()) : s.y;
        s.atZ = seated ? Mth.lerp(k, a.getZ(), b.getZ()) + 0.5 : s.z;

        if (e.level().isClientSide()) DimChalk.see(e.level(), seated ? b : e.blockPosition(), front);

        // What it looks at. The player is whoever is watching.
        Vec3 eye = new Vec3(s.atX, s.atY + 0.5, s.atZ);
        o.looksAtSpot = e.is(Dim.LOOKS_AT_SPOT);
        o.looksAtPlayer = e.is(Dim.LOOKS_AT_PLAYER);
        Vec3 to = (o.looksAtSpot ? Vec3.atCenterOf(e.look()) : Minecraft.getInstance().gameRenderer.mainCamera().position()).subtract(eye);
        double flat = Math.max(0.3, Math.abs(to.dot(ahead)));
        o.lookX = (float) Math.clamp(Math.atan2(to.dot(right), flat) / 0.8, -1.15, 1.15);
        o.lookY = (float) Math.clamp(-Math.atan2(to.y, Math.hypot(flat, to.dot(right))) / 0.7, -1, 1);
        o.spot = e.look().equals(BlockPos.ZERO) ? 0 : (float) Vec3.atCenterOf(e.look()).subtract(eye).dot(right);

        // How far it has come from a drawing to a body.
        float filled = e.fillTick() == 0 ? -1 : tick - e.fillTick() + partial;
        s.filling = filled >= 0 && filled < FILLS;
        s.fill = s.filling ? filled : FILLS;
        s.outline = o.outline = e.is(Dim.OUTLINE) && filled < FILLS && !s.filling;
        boolean strange = e.owner() != null && DimNet.strangers.contains(e.owner());
        s.eyesOnly = e.is(Dim.EYES_ONLY) || strange;
        s.blackout = e.is(Dim.BLACKOUT) && !strange;
        // An abyssal light's dark reaches over the whole window, but a race in it has to be seen: there it is the runner's pose that goes out, in the dark cell itself.
        if (s.blackout && (e.caller() >= 0 || o.act == Dim.RUN_READY || o.act == Dim.RUN_CELL || o.act == Dim.RUN_END || o.act == Dim.WATCH_RUN)) s.eyesOnly = s.blackout = false;
        s.hiding = e.is(Dim.HIDING);
        s.loose = e.is(Dim.LOOSE);
        s.guest = e.is(Dim.GUEST);
        // By day there is no edge of the light to sit at: it is lit as anything else is.
        boolean day = s.loose && e.level().isBrightOutside() && LightCoordsUtil.sky(s.lightCoords) > 7;
        s.half = s.loose && !day ? half(e, right) : 0;
        s.pattern = s.outline ? 0 : e.pattern();
        if (s.pattern == DimBelly.MOON) s.moon = e.level().environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.MOON_PHASE, eye).index();
        s.yours = e.is(Dim.YOURS);
        o.crossing = -1;
        if (DimRun.runs(e)) {
            float x = DimRun.place(e, o, right, partial), out = DimRun.lane(e, o);
            BlockPos c = cell(e);
            s.atX = c.getX() + 0.5 + right.x * x + ahead.x * out;
            s.atY = c.getY();
            s.atZ = c.getZ() + 0.5 + right.z * x + ahead.z * out;
        } else leap(e, o, partial);
        o.passes = 0;
        if (o.act != Dim.RUN_CELL && o.act != Dim.RUN_READY) o.way = 0;
        if (e.act() == Dim.WATCH_RUN) DimRun.watch(e, o, right);
        lean(e, o, right, ahead, eye);
        others(e, s, right, partial);
        o.flash = DimPage.flash();
        dark(e, o, right, partial);
        s.p = DimPose.of(o);
        // To somebody it doesn't know, each of them is only its own eyes, in the long sleeper too.
        s.sleeper = s.eyesOnly ? List.of() : DimSleeper.lengths(e, partial);
        s.taken = !s.eyesOnly && s.sleeper.isEmpty() && DimSleeper.taken(e, partial);
        s.stage = stage(e, o.now) + s.p.grown;
        s.belly = e.belly();
        s.tuft = e.tuft();
        s.sparks = e.sparks();
        // What being fed adds is turned down as the flashes are.
        s.bright = (e.bright() > 1 ? 1 + (e.bright() - 1) * o.flash : e.bright()) * s.p.light;
        // Full to the brim, but still its own colour.
        if (o.act == Dim.DRINK && o.arg != 1 && s.bright > BRIM) s.bright = Math.max(BRIM, e.bright());
        s.iris = 1;
        s.halo = 1 + 0.55f * s.glow;
        s.socket = 0;
        s.flare = -1;
        // The rest of the row goes down while somebody grows up in it.
        s.bright *= 1 - 0.8f * o.hush;
        // What it has drunk, once it has learned to hold it: a line in its belly, higher the brighter it is.
        int thirst = e.knack(Dim.THIRST);
        s.level = thirst < 3 || s.pattern > 0 || s.outline ? -1 : Mth.clamp(0.34f + 0.42f * (s.bright - 0.5f) + 0.012f * thirst, 0.2f, 0.92f);

        // A flare: up in four ticks, held, and closed to a dot as the time runs out.
        float t = e.flareTick() == 0 ? -1 : tick - e.flareTick() + partial, length = e.flareLength();
        if (t >= 0 && t < length + 5 && e.act() != Dim.GROW_UP) {
            s.flare = Math.min(1, t / length);
            float up = Math.min(1, t / 4), shut = Mth.clamp((t / length - 0.35f) / 0.65f, 0, 1), open = t < length ? 1 - 0.86f * shut : Mth.lerp((t - length) / 5, 0.14f, 1);
            s.iris = open;
            s.socket = 1;
            s.bright = Mth.lerp(up, s.bright, t < length ? 1 + (0.5f + 0.75f * open) * DimPage.flash() : 1);
            s.halo = 1 + 0.55f * s.glow + (0.9f + 0.7f * s.glow) * DimPage.flash() * up * open;
            if (t >= length) s.halo = open;
        }
        if (s.filling) {
            float f = Mth.clamp(s.fill / 12, 0, 1);
            s.iris = f * (2 - f);
            s.socket = 1;
            s.bright *= 1 + 0.4f * DimPage.flash() * DimPose.during(s.fill, 26, 36, 3);
            s.halo = Mth.clamp(s.fill / 26, 0, 1) + 0.35f * DimPage.flash() * DimPose.during(s.fill, 28, 36, 2);
        }
        s.halo *= 1 - s.p.shade;
        // The shadow of what it would become, while it flares; or of what two of them could make together.
        s.throwsAt = s.thrown = 0;
        if (s.shadow != 0 && s.flare >= 0 && !DimRun.runs(e) && s.caller < 0) {
            s.thrown = DimPose.during(s.flare, 0, 1, 0.16f);
            s.throwsAt = side(e, right) * (0.86f + 0.06f * Math.max(0, s.stage));
        } else if (s.p.cast > 0) {
            // Only one of the two throws it.
            s.thrown = o.spot > -0.1f ? s.p.cast : 0;
            s.throwsAt = Math.abs(o.spot) < 0.1f ? 0.5f : o.spot / 2;
        }
        if (s.pattern == DimBelly.LAMP) s.halo *= 1.55f;
        if (s.loose) s.halo *= 0.45f;
        s.halo *= 1 - 0.55f * s.p.heap;
        s.halo *= s.p.size * s.p.size;
        if (s.loose && s.half != 0) s.lightCoords = LightCoordsUtil.pack(3, 0);
        else if (s.loose) return;
        else s.lightCoords = LightCoordsUtil.pack(Math.max(LEAST, LightCoordsUtil.block(s.lightCoords)), 0);
    }

    /** Which side of it a shadow has room: the emptier of the two cells beside it. */
    private static int side(Dim e, Vec3 right) {
        int[] full = new int[2];
        for (int i = 0; i < 2; i++) {
            BlockPos at = cell(e).offset((int) Math.round(right.x) * (i * 2 - 1), 0, (int) Math.round(right.z) * (i * 2 - 1));
            if (!e.level().getBlockState(at).isAir()) full[i] = 2;
            for (Dim d : SEEN) if (d != e && !d.isRemoved() && d.level() == e.level() && cell(d).equals(at)) full[i]++;
        }
        return full[1] > full[0] ? -1 : 1;
    }

    /** How dark the row is for somebody in it who is growing up, for everyone else there. */
    private static void dark(Dim e, DimPose.Of o, Vec3 right, float partial) {
        o.hush = 0;
        o.watching = false;
        for (Dim d : SEEN) {
            if (d == e || d.act() != Dim.GROW_UP && d.act() != Dim.ACT_OUT && d.act() != Dim.TEACH || d.isRemoved() || d.level() != e.level() || d.front() != e.front() || Math.abs(d.getY() - e.getY()) > 0.6) continue;
            float t = d.now() - d.actTick() + partial;
            if (d.distanceToSqr(e) >= 400) continue;
            o.watching = true;
            if (d.act() != Dim.GROW_UP) continue;
            o.hush = DimPose.keys(t, 0, 0, 14, 1, DimRaised.CATCHES, 1, DimRaised.CATCHES + 14, 0);
            o.lookX = (float) Math.clamp(Vec3.atLowerCornerOf(cell(d).subtract(cell(e))).dot(right), -1.15, 1.15);
            return;
        }
    }

    /** Whoever looks at a light in the room and has nothing else to do leans over to it (section 9). */
    private void lean(Dim e, DimPose.Of o, Vec3 right, Vec3 ahead, Vec3 eye) {
        float[] m = leans.computeIfAbsent(e, d -> new float[] {0, 0, o.now});
        float x = 0, out = 0;
        if (o.looksAtSpot && DimPose.rests(o) && !o.asleep && !o.outline && !e.is(Dim.LOOSE)) {
            Vec3 to = Vec3.atCenterOf(e.look()).subtract(eye);
            // Only for something on the room's side of the glass.
            if (to.dot(ahead) > 0.9 && e.level().getLightEmission(e.look()) > 7) {
                x = (float) Math.clamp(to.dot(right) / 2, -1, 1);
                out = 1 - 0.6f * Math.abs(x);
            }
        }
        float gone = o.now - m[2], k = gone < 0 || gone > 40 ? 1 : 1 - (float) Math.exp(-gone / 9);
        m[0] += (x - m[0]) * k;
        m[1] += (out - m[1]) * k;
        m[2] = o.now;
        o.leanX = m[0];
        o.leanOut = m[1];
    }

    /** What it does depends on somebody else in the window: whom the plain one copies, whose sparks the star-counter counts, and who counts these. */
    private static void others(Dim e, State s, Vec3 right, float partial) {
        DimPose.Of o = s.of;
        o.sparks = 0;
        s.counted = -1;
        // A sip is taken facing the light it's from.
        BlockPos from = o.act == Dim.DRINK && o.arg != 1 ? DimDrunk.SIPS.get(e.getId()) : null;
        if (from != null) o.spot = (float) Vec3.atCenterOf(from).subtract(Vec3.atCenterOf(cell(e))).dot(right);
        boolean counter = o.kind == Kind.STAR_COUNTER && o.act == Dim.SIGNATURE, copies = o.act == Dim.COPY, yours = e.is(Dim.YOURS) && e.sparks() != 0;
        if (!counter && !copies && !yours) return;
        BlockPos at = cell(e);
        double nearest = 3.5;
        for (Dim d : SEEN) {
            if (d == e || d.isRemoved() || d.level() != e.level() || d.front() != e.front() || d.is(Dim.EYES_ONLY)) continue;
            BlockPos far = cell(d).subtract(at);
            double x = far.getX() * right.x + far.getZ() * right.z;
            if (far.getY() != 0 || Math.abs(x) > 16 || Math.abs(far.getX()) + Math.abs(far.getZ()) > Math.abs(x) + 0.1) continue;
            if (counter && d.is(Dim.YOURS) && d.sparks() != 0) {
                o.sparks = Integer.bitCount(d.sparks() & 0x7FF);
                o.sparksWay = x < 0 ? -1 : 1;
            }
            if (yours && d.kind() == Kind.STAR_COUNTER && d.act() == Dim.SIGNATURE) s.counted = DimPose.counting(d.now() - d.actTick() + partial, Integer.bitCount(e.sparks() & 0x7FF));
            // The nearest who is doing what it copies.
            int what = Math.abs(o.arg) <= 1 ? Dim.SIGNATURE : Math.abs(o.arg);
            if (copies && Math.abs(x) < nearest && d.act() == what) {
                nearest = Math.abs(x);
                o.copies = d.kind();
                o.copiesArg = d.actArg();
                o.spot = (float) x;
            }
        }
    }

    /** The cell it sits in. One summoned by hand hasn't been told. */
    static BlockPos cell(Dim e) {
        return e.to().equals(BlockPos.ZERO) ? e.blockPosition() : e.to();
    }

    /** Where a hopping Dim is on its way, from the middle of its cells' floors. */
    private static Vec3 place(Dim e, float since) {
        BlockPos a = e.from(), b = e.to();
        float k = DimPose.along(since, e.hopLength());
        return new Vec3(Mth.lerp(k, a.getX(), b.getX()), Mth.lerp(k, a.getY(), b.getY()), Mth.lerp(k, a.getZ(), b.getZ()));
    }

    /** One that hops past others goes over them: they duck, and it tucks itself up (section 8.2). Works from what every client already has. */
    private static void leap(Dim e, DimPose.Of o, float partial) {
        SEEN.add(e);
        o.under = o.sprung = o.over = 0;
        boolean mine = o.hop >= 0 && o.hop < o.hopLength;
        for (Dim d : SEEN) {
            if (d == e || d.isRemoved() || d.level() != e.level()) continue;
            Dim over = mine ? e : d, under = mine ? d : e;
            if (over.hopTick() == 0 || under.hopping()) continue;
            float since = over.now() - over.hopTick() + partial;
            BlockPos a = over.from(), b = over.to(), at = cell(under);
            if (since < 0 || since > over.hopLength() + 12 || at.getY() != a.getY() || !between(a.getX(), at.getX(), b.getX()) || !between(a.getZ(), at.getZ(), b.getZ()) || at.equals(a) || at.equals(b)) continue;
            Vec3 now = place(over, since);
            double x = now.x - at.getX(), z = now.z - at.getZ(), far = Math.hypot(x, z);
            if (mine) o.over = Math.max(o.over, Mth.smoothstep((float) Math.clamp((1.02 - far) / 0.34, 0, 1)));
            else {
                float near = Mth.smoothstep((float) Math.clamp((1 - far) / 0.36, 0, 1));
                Vec3 right = Vec3.atLowerCornerOf(e.front().getCounterClockWise().getUnitVec3i());
                if (near > o.under) {
                    o.under = near;
                    o.underSide = (float) Math.clamp((x * right.x + z * right.z) * 1.6, -1, 1);
                }
                // Up again as soon as it is past, and a little too far.
                double past = Math.hypot(now.x - a.getX(), now.z - a.getZ()) - Math.hypot(at.getX() - a.getX(), at.getZ() - a.getZ());
                if (past > 0.6) o.sprung = Math.max(o.sprung, DimPose.during((float) past, 0.6f, 1.7f, 0.3f) * (since < over.hopLength() ? 1 : Math.max(0, 1 - (since - over.hopLength()) / 8)));
            }
        }
    }

    private static boolean between(int a, int m, int b) {
        return m >= Math.min(a, b) && m <= Math.max(a, b);
    }

    /** Which side of it is nearer to a light. */
    private static int half(Dim e, Vec3 right) {
        BlockPos at = e.blockPosition();
        var light = e.level();
        int r = 0, l = 0;
        for (int i = 1; i <= 2; i++) {
            r += light.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, at.offset((int) Math.round(right.x * i), 0, (int) Math.round(right.z * i)));
            l += light.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, at.offset((int) -Math.round(right.x * i), 0, (int) -Math.round(right.z * i)));
        }
        return l > r ? -1 : 1;
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (s.taken) return;
        pose.pushPose();
        pose.translate((float) (s.atX - s.x), (float) (s.atY - s.y), (float) (s.atZ - s.z));
        if (!s.outline && !s.eyesOnly && !s.hiding) light(s, pose, collector, camera);
        pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
        if (s.sleeper.isEmpty()) look.submit(s, pose, collector);
        else look.sleeper(s, pose, collector);
        if (s.sleeper.isEmpty() && !s.eyesOnly && !s.hiding) raised(s, pose, collector);
        pose.popPose();
        super.submit(s, pose, collector, camera);
    }

    /** What a raised Dim puts round itself. */
    private void raised(State s, PoseStack pose, SubmitNodeCollector collector) {
        DimPose p = s.p;
        if (s.thrown > 0) DimGrown.shadow(look, s, p.cast > 0 ? s.of.arg | Dim.WARM << 4 : s.shadow, s.throwsAt, s.thrown, pose, collector);
        if (p.behind > 0.02f) DimGrown.behind(s, p.behind, pose, collector);
        DimIcons.draw(p, pose, collector);
        DimIcons.print(s, pose, collector, 0.497f);
        if (s.body == Dim.LIGHTHOUSE && (s.flare >= 0 && s.of.act != Dim.RUN_CELL && s.of.act != Dim.RUN_READY || s.of.act == Dim.SIGNATURE && s.of.into < 40)) DimGrown.beam(s, s.flare >= 0 ? s.flare : s.of.into / 40, 0.47f, pose, collector);
        // Two of it, in two panes, for a blink.
        if (s.body == Dim.FLICKER && !s.outline && p.shade <= 0) {
            float c = (s.of.now + s.of.id * 31) % 96, on = DimPose.during(c, 0, 15, 2) * ((int) (c / 2) % 3 == 1 ? 0.45f : 1);
            if (on > 0.05f) {
                s.ghost = true;
                pose.pushPose();
                pose.translate(DimPose.chance(s.of.id, (int) ((s.of.now + s.of.id * 31) / 96)) < 0.5f ? -1 : 1, 0, 0);
                look.ghost(s, on, pose, collector);
                pose.popPose();
                s.ghost = false;
            }
        }
        if (p.lights > 0) DimGrown.caught(s, s.of.arg < 0 ? -1 : 1, p.lights, pose, collector, look);
    }

    /** The belly's light: a soft disc behind it that always faces the camera, and a pool on its floor. */
    private static void light(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        float much = Math.min(1.7f, s.bright) * s.halo;
        // More Glow makes it wider, and not only brighter.
        float broad = 1 + 0.5f * s.glow;
        if (much < 0.03f) return;
        int r = s.belly >> 16 & 255, g = s.belly >> 8 & 255, b = s.belly & 255;
        double turn = Math.toRadians(s.yaw);
        // The way the viewer's right goes in the world.
        // It goes where the middle of the body goes as that leans, hangs or flattens.
        float side = s.p.side + 0.36f * Mth.sin(s.p.roll * Mth.DEG_TO_RAD) * (1 - 2 * s.p.hung), rx = (float) Math.cos(turn), rz = (float) Math.sin(turn);
        float mx = rx * side, my = 0.4f * Mth.clamp(s.p.high * Mth.cos(s.p.roll * Mth.DEG_TO_RAD), 0.6f, 1.1f) + Math.max(-0.2f, s.p.up) + 0.12f * s.p.hung, mz = rz * side;
        float vx = (float) (s.atX + mx - camera.pos.x), vy = (float) (s.atY + my - camera.pos.y), vz = (float) (s.atZ + mz - camera.pos.z);
        float far = Mth.sqrt(vx * vx + vy * vy + vz * vz);
        if (far < 0.01f) return;
        float nx = vx / far, ny = vy / far, nz = vz / far, flat = Math.max(0.05f, Mth.sqrt(nx * nx + nz * nz));
        // Across and up the disc.
        float ax = -nz / flat, az = nx / flat, ux = -ny * az, uy = flat, uz = ny * ax;
        ux = -ny * nx / flat;
        uz = -ny * nz / flat;
        float cx = mx + nx * BEHIND, cy = my + ny * BEHIND, cz = mz + nz * BEHIND;
        float wide = broad * (0.42f + 0.055f * Math.abs(s.stage) * (s.stage > 0 ? 1 : 0.2f)), tall = 0.5f * broad, grow = 0.75f + 0.25f * Math.min(2.4f, much);
        boolean loose = s.loose;
        float[] at = {0, 0.55f, 0.8f, 1.12f};
        int[] glow = {alpha(150 * much), alpha(118 * much), alpha(48 * much), 0}, pool = {alpha(96 * much), alpha(60 * much), alpha(24 * much), 0};
        float fux = ux, fuz = uz, ox = (float) -Math.sin(turn), oz = (float) Math.cos(turn);
        Shaders.light(collector, pose, (p, vc) -> {
            for (int i = 0; i < SLICES; i++) {
                float a = i * Mth.TWO_PI / SLICES, c = (i + 1) * Mth.TWO_PI / SLICES, ca = Mth.cos(a), sa = Mth.sin(a), cc = Mth.cos(c), sc = Mth.sin(c);
                for (int k = 0; k < 3; k++) {
                    float n = at[k] * grow, f = at[k + 1] * grow;
                    float[][] q = {{ca * n, sa * n}, {cc * n, sc * n}, {cc * f, sc * f}, {ca * f, sa * f}};
                    // In both windings, since only one side of a shape made of light is drawn.
                    for (int v = 0; v < 8; v++) {
                        int j = v < 4 ? v : 7 - v;
                        float x = q[j][0] * wide, y = q[j][1] * tall;
                        float qx = cx + ax * x + fux * y, qz = cz + az * x + fuz * y;
                        // It bends to lie along the back wall where it would go through that.
                        float in = Math.max(0, -(qx * ox + qz * oz) - (loose ? 9 : 0.47f));
                        vc.addVertex(p, qx + ox * in, cy + uy * y, qz + oz * in).setColor(r, g, b, glow[j < 2 ? k : k + 1]);
                    }
                    for (int v = 0; v < 8; v++) {
                        int j = v < 4 ? v : 7 - v;
                        vc.addVertex(p, mx + q[j][0] * 0.52f, 0.012f, mz + q[j][1] * 0.45f).setColor(r, g, b, pool[j < 2 ? k : k + 1]);
                    }
                }
            }
        });
    }

    private static int alpha(float a) {
        return Mth.clamp((int) a, 0, 255);
    }

    /** A Croak's eyes are up on its bumps. */
    static boolean high(Kind k) {
        return k == Kind.CROAK;
    }
}
