package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.relic.Divider;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * A mob coming apart under the Divider. While the hand lies on it a crack of light creeps from the head down. Then it's held still,
 * and its two halves lean open like split wood; they step apart on threads of light, and each grows the side it hasn't got, the
 * light on the cut running outward and leaving the body whole behind it.
 *
 * <p>It works on any mob, because it cuts the finished shape: every four-cornered face a model draws is clipped at a plane through
 * the middle of the body, and what is past the plane, of a box the plane goes through, is laid flat on it, all light, which closes the cut.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class Dividing {
    private Dividing() {}

    /** How far open the crack stands at the top, how far the halves lean, in blocks to each side at the top; and when a hand's crack begins to close again, in ticks. */
    private static final float CRACK = 0.035f, LEANS = 0.17f, LETS_GO = 7;
    private static final int THREADS = 9, WARM = 0xFFFFF4DC;
    private static final Identifier WHITE = DarkTorchMod.id("textures/entity/abaddon/white.png");

    private record Creeping(double since, double last) {}

    /** What the mob was doing when it came apart: both halves are held just so. */
    private record Pose(Vec3 at, float body, float head, float nod, float stride, float pace, float age) {}

    private record Split(int first, int second, double since, Pose pose) {}

    private static final Map<Integer, Creeping> CREEPING = new HashMap<>();
    private static final Map<Integer, Split> SPLITS = new HashMap<>();
    /** The second halves that have been drawn: until then the first draws both, so that there's never a moment with half a mob. */
    private static final java.util.Set<Integer> SEEN = new java.util.HashSet<>();

    /** How a mob is cut just now. right, left: which halves of it are drawn. Lengths are in blocks. */
    record Cut(boolean right, boolean left, float tip, float open, float lean, float reach, @Nullable Vec3 other, float time) {}

    private static final ContextKey<Cut> CUT = new ContextKey<>(DarkTorchMod.id("divided"));

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        Divider.crack = c -> {
            double now = now();
            CREEPING.put(c.mob(), new Creeping(now - c.ticks(), now));
        };
        Divider.halves = h -> {
            ClientLevel level = Minecraft.getInstance().level;
            CREEPING.remove(h.first());
            if (level == null || !(level.getEntity(h.first()) instanceof LivingEntity e)) return;
            Split s = new Split(h.first(), h.second(), now(), new Pose(e.position(), e.yBodyRot, Mth.wrapDegrees(e.yHeadRot - e.yBodyRot), e.getXRot(), e.walkAnimation.position(), Math.min(1, e.walkAnimation.speed()), e.tickCount));
            SPLITS.put(h.first(), s);
            SPLITS.put(h.second(), s);
        };
    }

    private static double now() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0 : mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
    }

    private static float smooth(double from, double to, double at) {
        float t = (float) Mth.clamp((at - from) / (to - from), 0, 1);
        return t * t * (3 - 2 * t);
    }

    @SubscribeEvent
    public static void states(RegisterRenderStateModifiersEvent event) {
        event.<LivingEntity, LivingEntityRenderState>registerEntityModifier(new com.google.common.reflect.TypeToken<LivingEntityRenderer<? extends LivingEntity, ? extends LivingEntityRenderState, ?>>() {}, Dividing::look);
    }

    private static void look(LivingEntity e, LivingEntityRenderState state) {
        if (SPLITS.isEmpty() && CREEPING.isEmpty()) return;
        double now = now();
        float high = e.getBbHeight(), wide = e.getBbWidth();
        Split s = SPLITS.get(e.getId());
        if (s != null) {
            float t = (float) (now - s.since);
            // (The clock can go back too: another world, or the time set.)
            if (t < 0 || t > Divider.FREEZE + Divider.GROWS + 2) {
                SPLITS.remove(e.getId());
                SEEN.remove(e.getId());
                return;
            }
            Pose p = s.pose;
            if (t < Divider.FREEZE) {
                state.x = p.at.x;
                state.y = p.at.y;
                state.z = p.at.z;
                state.walkAnimationPos = p.stride;
                state.walkAnimationSpeed = p.pace;
                state.ageInTicks = p.age;
            }
            // Each comes round to its own way of facing only as it's made whole.
            float own = smooth(Divider.FREEZE + 4, Divider.FREEZE + Divider.GROWS + 2, t);
            state.bodyRot = Mth.rotLerp(own, p.body, state.bodyRot);
            state.yRot = Mth.rotLerp(own, p.head, state.yRot);
            state.xRot = Mth.lerp(own, p.nod, state.xRot);
            // It gives with a jerk, holds, and then opens the rest of the way.
            float lean = LEANS * Math.min(1, high / 2 + 0.3f) * (0.3f * smooth(0, 2, t) + 0.7f * smooth(5, Divider.FREEZE, t)) * (1 - smooth(Divider.FREEZE, Divider.FREEZE + 6, t));
            float grown = smooth(Divider.FREEZE + 1, Divider.FREEZE + Divider.GROWS + 2, t);
            boolean first = e.getId() == s.first;
            if (!first) SEEN.add(s.second);
            Entity other = first ? e.level().getEntity(s.second) : null;
            Vec3 to = other == null ? null : t < Divider.FREEZE ? Vec3.ZERO : other.getPosition(state.partialTick).subtract(state.x, state.y, state.z);
            state.setRenderData(CUT, new Cut(first, !first || !SEEN.contains(s.second), 0, CRACK * (1 - smooth(0, 5, t)), lean, grown * (wide * 0.75f + 0.45f), to, t));
            return;
        }
        Creeping c = CREEPING.get(e.getId());
        if (c == null) return;
        double held = Math.min(now, c.last + LETS_GO) - c.since;
        // Let go of, it closes again from the bottom up.
        float down = (float) (held / Divider.HOLD - Math.max(0, now - c.last - LETS_GO) / 6);
        if (down <= 0 && now - c.last > LETS_GO || now < c.last - 1) CREEPING.remove(e.getId());
        else if (down > 0) state.setRenderData(CUT, new Cut(true, true, high * 1.08f * (1 - Math.min(1, down)), CRACK, 0, 0, null, 0));
    }

    // ---- Drawing ----

    /** The mob being drawn: where the cut goes, in the space its corners arrive in. */
    private record Plane(Cut cut, Vector3f at, Vector3f side, Vector3f up, float high) {}

    private static @Nullable Plane plane;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void before(RenderLivingEvent.Pre<?, ?, ?> event) {
        LivingEntityRenderState state = event.getRenderState();
        Cut cut = state.getRenderData(CUT);
        plane = cut == null ? null : plane(cut, event.getPoseStack(), state);
    }

    private static Plane plane(Cut cut, PoseStack stack, LivingEntityRenderState state) {
        var m = stack.last().pose();
        float a = state.bodyRot * Mth.DEG_TO_RAD;
        return new Plane(cut, m.transformPosition(new Vector3f()), m.transformDirection(new Vector3f(-Mth.cos(a), 0, -Mth.sin(a))).normalize(), m.transformDirection(new Vector3f(0, 1, 0)).normalize(), state.boundingBoxHeight);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void after(RenderLivingEvent.Post<?, ?, ?> event) {
        Plane p = plane;
        plane = null;
        if (p != null && p.cut.other != null) threads(event, p);
    }

    /** For SubmitNodeCollectionMixin: cuts the model now being handed in, if its mob is coming apart. Only a solid one shows light where it is cut, and not glowing eyes or a slime's jelly. */
    public static @Nullable UvMapping cut(@Nullable UvMapping mapping, boolean solid) {
        Plane p = plane;
        if (p == null) return mapping;
        return new UvMapping() {
            @Override
            public float getU(float offset) {
                return mapping == null ? offset : mapping.getU(offset);
            }

            @Override
            public float getV(float offset) {
                return mapping == null ? offset : mapping.getV(offset);
            }

            @Override
            public VertexConsumer wrap(VertexConsumer buffer) {
                return new Cutter(mapping == null ? buffer : mapping.wrap(buffer), p, solid);
            }
        };
    }

    /** Threads of light between the two cut faces, that thin and part as the halves step away. */
    private static void threads(RenderLivingEvent.Post<?, ?, ?> event, Plane p) {
        Cut c = p.cut;
        float left = 1 - smooth(Divider.FREEZE + 3, Divider.FREEZE + 8, c.time);
        if (left <= 0 || c.time < 1) return;
        float deep = Math.min(0.5f, event.getRenderState().boundingBoxWidth) * 0.3f;
        Vector3f to = event.getPoseStack().last().pose().transformDirection(c.other.toVector3f());
        Vector3f fore = new Vector3f(p.side).cross(p.up);
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), RenderTypes.entityCutout(WHITE), (pose, out) -> {
            for (int i = 0; i < THREADS; i++) {
                float h = p.high * (0.16f + 0.78f * i / (THREADS - 1)), z = deep * Mth.sin(i * 2.4f), lean = c.lean * h / p.high;
                Vector3f a = new Vector3f(p.at).fma(lean - c.reach, p.side).fma(h, p.up).fma(z, fore);
                Vector3f b = new Vector3f(p.at).add(to).fma(c.reach - lean, p.side).fma(h * (i % 2 == 0 ? 0.94f : 1.03f), p.up).fma(-z * 0.6f, fore);
                float gap = -new Vector3f(b).sub(a).dot(p.side), thick = Math.min(0.036f, 0.016f + gap * 0.05f) * (i % 3 == 0 ? 1.3f : 0.8f), sag = Math.min(0.1f, gap * 0.18f);
                if (gap < 0.015f) continue;
                // Each parts in its own time, from the middle back to its two ends.
                float keeps = Mth.clamp(left * 1.6f - (i * 5 % THREADS) / (float) THREADS * 0.6f, 0, 1);
                for (int end = 0; end < 2; end++) strand(out, end == 0 ? a : b, end == 0 ? b : a, 0.5f * keeps, end == 0 ? thick : -thick, sag, p.up, fore);
            }
        });
    }

    /** One end of a thread, as far along it as it still goes: four pieces of a square string, thinner toward the middle. A thickness below nothing turns its faces about, for the end that runs the other way. */
    private static void strand(VertexConsumer out, Vector3f from, Vector3f to, float far, float thick, float sag, Vector3f up, Vector3f fore) {
        if (far <= 0.01f) return;
        for (int k = 0; k < 4; k++) {
            float u = far * k / 4, v = far * (k + 1) / 4;
            Vector3f a = on(from, to, u, sag, up), b = on(from, to, v, sag, up);
            float ta = thick * (1 - 1.3f * u) / 2, tb = thick * (1 - 1.3f * v) / 2;
            for (int f = 0; f < 4; f++) {
                float y0 = f == 0 || f == 3 ? 1 : -1, z0 = f < 2 ? 1 : -1, y1 = f < 2 ? -1 : 1, z1 = f == 0 || f == 3 ? 1 : -1;
                corner(out, a, ta * y0, Math.abs(ta) * z0, up, fore);
                corner(out, b, tb * y0, Math.abs(tb) * z0, up, fore);
                corner(out, b, tb * y1, Math.abs(tb) * z1, up, fore);
                corner(out, a, ta * y1, Math.abs(ta) * z1, up, fore);
            }
        }
    }

    private static Vector3f on(Vector3f from, Vector3f to, float t, float sag, Vector3f up) {
        return new Vector3f(from).lerp(to, t).fma(-sag * 4 * t * (1 - t), up);
    }

    private static void corner(VertexConsumer out, Vector3f at, float y, float z, Vector3f up, Vector3f fore) {
        out.addVertex(at.x + up.x * y + fore.x * z, at.y + up.y * y + fore.y * z, at.z + up.z * y + fore.z * z, WARM, 0.5f, 0.5f, OverlayTexture.NO_OVERLAY, LightCoordsUtil.FULL_BRIGHT, up.x, up.y, up.z);
    }

    /** Takes a model's faces four corners at a time and hands them on cut. */
    private static final class Cutter implements VertexConsumer {
        private static final int LIT = OverlayTexture.pack(15, 10);

        private final VertexConsumer out;
        private final Plane plane;
        private final boolean solid;
        private final Corner[] face = {new Corner(), new Corner(), new Corner(), new Corner()};
        private final Corner[] kept = new Corner[8], past = new Corner[8];
        private int corner;
        /** The box now going by, a face at a time: how many faces it has shown, the corners of the first two, and for each half whether the cut goes through it and the faces waiting to know. */
        private int faces;
        private final Corner[] ends = new Corner[8];
        private final boolean[] through = new boolean[2];
        @SuppressWarnings("unchecked")
        private final List<Corner[]>[] waiting = new List[] {new ArrayList<Corner[]>(), new ArrayList<Corner[]>()};

        private static final class Corner {
            float x, y, z, u, v, nx, ny, nz, in;
            int colour, overlay, light;

            /** Part of the way from one corner to another. */
            static Corner between(Corner a, Corner b, float t) {
                Corner c = new Corner();
                c.x = Mth.lerp(t, a.x, b.x);
                c.y = Mth.lerp(t, a.y, b.y);
                c.z = Mth.lerp(t, a.z, b.z);
                c.u = Mth.lerp(t, a.u, b.u);
                c.v = Mth.lerp(t, a.v, b.v);
                c.nx = a.nx;
                c.ny = a.ny;
                c.nz = a.nz;
                c.colour = a.colour;
                c.overlay = a.overlay;
                c.light = a.light;
                return c;
            }
        }

        private Cutter(VertexConsumer out, Plane plane, boolean solid) {
            this.out = out;
            this.solid = solid;
            this.plane = plane;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            Corner c = face[corner];
            c.x = x;
            c.y = y;
            c.z = z;
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return setColor(net.minecraft.util.ARGB.color(a, r, g, b));
        }

        @Override
        public VertexConsumer setColor(int colour) {
            face[corner].colour = colour;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            face[corner].u = u;
            face[corner].v = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            face[corner].overlay = u & 65535 | v << 16;
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            face[corner].light = u & 65535 | v << 16;
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            return this;
        }

        /** The normal comes last of a corner's parts. */
        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            Corner c = face[corner];
            c.nx = x;
            c.ny = y;
            c.nz = z;
            if (++corner == 4) {
                corner = 0;
                box();
                if (plane.cut.right) half(1);
                if (plane.cut.left) half(-1);
            }
            return this;
        }

        /** Boxes come as six faces, two opposite ones first; one drawn without all its faces is told by a face that touches neither. */
        private void box() {
            boolean same = faces < 2 || faces < 6 && touches();
            if (!same) faces = 0;
            if (faces == 0) for (int i = 0; i < 2; i++) {
                through[i] = false;
                waiting[i].clear();
            }
            if (faces < 2) for (int i = 0; i < 4; i++) ends[faces * 4 + i] = Corner.between(face[i], face[i], 0);
            faces++;
        }

        private boolean touches() {
            for (Corner a : face) for (Corner b : ends) if (Math.abs(a.x - b.x) + Math.abs(a.y - b.y) + Math.abs(a.z - b.z) < 1e-4f) return true;
            return false;
        }

        /** How high above the feet a corner is, and how far to the right of the middle. */
        private float up(Corner c) {
            return (c.x - plane.at.x) * plane.up.x + (c.y - plane.at.y) * plane.up.y + (c.z - plane.at.z) * plane.up.z;
        }

        private float across(Corner c) {
            return (c.x - plane.at.x) * plane.side.x + (c.y - plane.at.y) * plane.side.y + (c.z - plane.at.z) * plane.side.z;
        }

        /** One half of a face, the right (1) or the left (-1): what is on this side of the cut as it was, and what is past it flat against the cut and all light. */
        private void half(int way) {
            Cut cut = plane.cut;
            boolean any = false;
            for (Corner c : face) {
                c.in = way * across(c) + cut.reach - cut.open * (up(c) - cut.tip) / plane.high;
                any |= c.in < 0;
            }
            if (!any) {
                give(face, 4, way, false);
                through(way);
                return;
            }
            int k = 0, p = 0;
            for (int i = 0; i < 4; i++) {
                Corner a = face[i], b = face[(i + 1) % 4];
                if (a.in >= 0) kept[k++] = a;
                else past[p++] = a;
                if (a.in >= 0 != b.in >= 0) {
                    Corner m = Corner.between(a, b, a.in / (a.in - b.in));
                    kept[k++] = m;
                    past[p++] = m;
                }
            }
            give(kept, k, way, false);
            if (!solid) return;
            if (k > 0) through(way);
            if (through[side(way)]) give(past, p, way, true);
            else {
                Corner[] w = new Corner[4];
                for (int i = 0; i < 4; i++) {
                    w[i] = Corner.between(face[i], face[i], 0);
                    w[i].in = face[i].in;
                }
                waiting[side(way)].add(w);
            }
        }

        private static int side(int way) {
            return way > 0 ? 0 : 1;
        }

        /** This box has something on this side of the cut, so what it has past it closes the cut. */
        private void through(int way) {
            through[side(way)] = true;
            for (Corner[] w : waiting[side(way)]) give(w, 4, way, true);
            waiting[side(way)].clear();
        }

        /** Hands on a face of three to six corners, in fours. */
        private void give(Corner[] cs, int n, int way, boolean lit) {
            for (int i = 1; i + 1 < n; i += 2) {
                put(cs[0], way, lit);
                put(cs[i], way, lit);
                put(cs[i + 1], way, lit);
                put(cs[Math.min(i + 2, n - 1)], way, lit);
            }
        }

        private void put(Corner c, int way, boolean lit) {
            float move = plane.cut.lean * Math.max(0, up(c)) / plane.high - (lit ? c.in : 0);
            float x = c.x + plane.side.x * way * move, y = c.y + plane.side.y * way * move, z = c.z + plane.side.z * way * move;
            if (lit) out.addVertex(x, y, z, c.colour | 0xFFFFFF, c.u, c.v, LIT, LightCoordsUtil.FULL_BRIGHT, plane.up.x, plane.up.y, plane.up.z);
            else out.addVertex(x, y, z, c.colour, c.u, c.v, c.overlay, c.light, c.nx, c.ny, c.nz);
        }
    }
}
