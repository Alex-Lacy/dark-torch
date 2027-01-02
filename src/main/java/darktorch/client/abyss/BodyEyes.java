package darktorch.client.abyss;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssEyes;
import darktorch.abyss.EyePlacer;
import darktorch.abyss.EyePlacer.Eye;
import darktorch.abyss.EyePlacer.Face;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The flat eyes on players and creatures (abyss-eyes-spec.md section 1; the plain original flat eye AL picked, and Visual's sheet of
 * ways to vary it, 2 January). Placed by EyePlacer from the body's own seed; each is a decal lying flat on a face of one of the
 * model's boxes, a hair off the skin, at its own angle, as one of the variations (a single eye or a group), folding round the edges
 * of the box. Each piece blinks on its own timing. Shut ones stay shut where they are. Under armour they're hidden (AL, 2 January).
 * Nothing is drawn past 48 blocks.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class BodyEyes {
    private BodyEyes() {}

    public static final double SHOWN = 48;

    /**
     * Visual's sheets (eyes/follow-and-match-2027-01-02), one row per piece. The eye, and the same in the off colour: columns 0 to 24
     * open, column = up * 5 + right, each step one of -1, -0.5, 0, 0.5, 1; 25 to 29 half shut, by right only; 30 shut. The skin: lids,
     * rims and folds in grey, columns open, half, shut, multiplied by the colour of the skin the eye sits on.
     */
    private static final Identifier SHEET = DarkTorchMod.id("textures/entity/eyes/flat_eyes.png"),
            ODD = DarkTorchMod.id("textures/entity/eyes/flat_eyes_odd.png"), SKIN = DarkTorchMod.id("textures/entity/eyes/flat_eyes_skin.png");
    private static final float CW = 32 / 992f, CH = 32 / 1408f, SW = 32 / 96f;
    private static final int HALF_AT = 25, SHUT_AT = 30;

    static final ContextKey<AbyssEyes.Eyes> EYES = new ContextKey<>(DarkTorchMod.id("eyes"));
    static final ContextKey<Long> SEED = new ContextKey<>(DarkTorchMod.id("eye_seed"));
    static final ContextKey<Boolean> SLIM = new ContextKey<>(DarkTorchMod.id("eye_slim"));
    /** Where its eyes look: the nearest other player's eyes, or else the camera, followed a few ticks behind. */
    static final ContextKey<Vec3> LOOK = new ContextKey<>(DarkTorchMod.id("eye_look"));

    /** Each body's lagging gaze: x, y, z and the tick it was last moved. */
    private static final Map<LivingEntity, double[]> GAZE = Collections.synchronizedMap(new java.util.WeakHashMap<>());
    /** How much of the way it turns each tick: about three or four ticks behind. */
    private static final double FOLLOW = 0.3;

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void states(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier((Class) LivingEntityRenderer.class, (java.util.function.BiConsumer<LivingEntity, LivingEntityRenderState>) BodyEyes::remember);
    }

    private static void remember(LivingEntity e, LivingEntityRenderState state) {
        AbyssEyes.Eyes eyes = e instanceof Player p ? AbyssEyes.of(p) : mob(e);
        state.setRenderData(EYES, eyes);
        if (eyes.all() == 0) return;
        state.setRenderData(SEED, AbyssEyes.seed(e));
        state.setRenderData(SLIM, e instanceof net.minecraft.client.player.AbstractClientPlayer c && c.getSkin().model() == net.minecraft.world.entity.player.PlayerModelType.SLIM);
        Player near = null;
        double best = SHOWN * SHOWN;
        for (Player p : e.level().players()) {
            double d = p.distanceToSqr(e);
            if (p != e && !p.isSpectator() && d < best) {
                best = d;
                near = p;
            }
        }
        Vec3 to = near == null ? Minecraft.getInstance().gameRenderer.mainCamera().position() : near.getEyePosition();
        double[] g = GAZE.computeIfAbsent(e, k -> new double[] {to.x, to.y, to.z, Double.NaN});
        long now = e.level().getGameTime();
        // A tick behind at a time; after a long gap it starts where it's looking.
        int steps = Double.isNaN(g[3]) || now - g[3] > 20 || now < g[3] ? 20 : (int) (now - g[3]);
        for (int i = 0; i < steps; i++) {
            g[0] += (to.x - g[0]) * FOLLOW;
            g[1] += (to.y - g[1]) * FOLLOW;
            g[2] += (to.z - g[2]) * FOLLOW;
        }
        g[3] = now;
        state.setRenderData(LOOK, new Vec3(g[0], g[1], g[2]));
    }

    private static AbyssEyes.Eyes mob(LivingEntity e) {
        int n = e.getExistingData(AbyssEyes.MOB_EYES).orElse(0);
        return n == 0 ? AbyssEyes.Eyes.NONE : new AbyssEyes.Eyes(n, 0, 0, 0);
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.AddLayers event) {
        for (var type : event.getEntityTypes()) if (event.getRenderer(type) instanceof LivingEntityRenderer<?, ?, ?> r) add(r);
        for (var skin : event.getSkins()) if (event.getPlayerRenderer(skin) instanceof LivingEntityRenderer<?, ?, ?> r) add(r);
    }

    private static <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void add(LivingEntityRenderer<?, S, M> r) {
        r.addLayer(new Layer<>(r));
    }

    // ---- The faces of a model ----

    /** A creature's faces, read from its model at rest, and for each, which cube it's on (in the order the model visits them). */
    private record Body(List<Face> faces, List<float[]> uvs, int cubes) {}

    private static final Map<EntityModel<?>, Body> BODIES = Collections.synchronizedMap(new IdentityHashMap<>());

    private static boolean overlay(String path) {
        return path.contains("hat") || path.contains("jacket") || path.contains("sleeve") || path.contains("pants");
    }

    /** Every face of every box that shows (no undersides, no outer layers), in the part's own pixels, and where it is at rest. */
    private static Body body(EntityModel<?> model) {
        return BODIES.computeIfAbsent(model, m -> {
            List<ModelPart> parts = m.root().getAllParts();
            List<net.minecraft.client.model.geom.PartPose> was = new ArrayList<>();
            for (ModelPart p : parts) was.add(p.storePose());
            for (ModelPart p : parts) p.resetPose();
            List<Face> faces = new ArrayList<>();
            List<float[]> uvs = new ArrayList<>();
            int[] cube = {0};
            boolean humanoid = m instanceof HumanoidModel<?>;
            m.root().visit(new PoseStack(), (pose, path, index, c) -> {
                int tag = cube[0]++;
                if (overlay(path)) return;
                Vector3f centre = new Vector3f((c.minX + c.maxX) / 2, (c.minY + c.maxY) / 2, (c.minZ + c.maxZ) / 2);
                // The pose is in blocks and the boxes in pixels.
                Matrix4f rest = new Matrix4f().scale(16).mul(pose.pose()).scale(1 / 16f);
                for (ModelPart.Polygon poly : c.polygons) {
                    ModelPart.Vertex[] v = poly.vertices();
                    Vector3f a = pos(v[1]), b = pos(v[0]), d = pos(v[2]);
                    Vector3f u = new Vector3f(b).sub(a), w = new Vector3f(d).sub(a);
                    float uw = u.length(), wh = w.length();
                    if (uw < 0.01f || wh < 0.01f) continue;
                    u.div(uw);
                    w.div(wh);
                    Vector3f n = new Vector3f(u).cross(w).normalize();
                    Vector3f mid = new Vector3f(a).add(new Vector3f(b).sub(a).mul(0.5f)).add(new Vector3f(d).sub(a).mul(0.5f));
                    if (n.dot(new Vector3f(mid).sub(centre)) < 0) n.negate();
                    // Undersides can't be seen.
                    if (n.y > 0.5f) continue;
                    Vector3f ro = rest.transformPosition(new Vector3f(a)), ru = rest.transformDirection(new Vector3f(u)).normalize(), rv = rest.transformDirection(new Vector3f(w)).normalize();
                    // On the skin itself, under a player skin's outer layer: lifted to that layer they float wherever it is clear.
                    float over = 0;
                    faces.add(new Face(tag, a, u, w, uw, wh, n, over, ro, ru, rv, humanoid && path.endsWith("head") && n.z < -0.5f));
                    uvs.add(new float[] {v[1].u(), v[1].v(), (v[0].u() - v[1].u()) / uw, (v[0].v() - v[1].v()) / uw, (v[2].u() - v[1].u()) / wh, (v[2].v() - v[1].v()) / wh});
                }
            });
            for (int i = 0; i < parts.size(); i++) parts.get(i).loadPose(was.get(i));
            return new Body(List.copyOf(faces), List.copyOf(uvs), cube[0]);
        });
    }

    private static Vector3f pos(ModelPart.Vertex v) {
        return new Vector3f(v.x(), v.y(), v.z());
    }

    private static final Map<String, List<Eye>> LAID = Collections.synchronizedMap(new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, List<Eye>> e) {
            return size() > 512;
        }
    });

    private static List<Eye> layout(Object body, List<Face> faces, long seed) {
        return LAID.computeIfAbsent(System.identityHashCode(body) + ":" + seed, k -> EyePlacer.layout(faces, seed, AbyssEyes.MOST));
    }

    // ---- The colour of the skin under each eye ----

    /** Each laid-out body's eyes' skin colours on a texture, worked out once per eye (0 until then). */
    private static final Map<List<Eye>, Map<Identifier, int[]>> TONES = Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final Map<Identifier, Optional<NativeImage>> FILES = Collections.synchronizedMap(new java.util.HashMap<>());

    /** A texture's pixels: a downloaded skin's from the texture itself, anything else's from its file. */
    private static NativeImage pixels(Identifier id) {
        if (Minecraft.getInstance().getTextureManager().getTexture(id) instanceof net.minecraft.client.renderer.texture.DynamicTexture d && d.getPixels() != null) return d.getPixels();
        return FILES.computeIfAbsent(id, k -> {
            try (var in = Minecraft.getInstance().getResourceManager().open(k)) {
                return Optional.of(NativeImage.read(in));
            } catch (Exception x) {
                return Optional.empty();
            }
        }).orElse(null);
    }

    private static int tone(List<Eye> laid, Body body, Identifier texture, int i) {
        int[] tones = TONES.computeIfAbsent(laid, k -> Collections.synchronizedMap(new java.util.HashMap<>())).computeIfAbsent(texture, k -> new int[laid.size()]);
        if (tones[i] == 0) tones[i] = 0xFF000000 | sample(pixels(texture), body, laid.get(i));
        return tones[i];
    }

    /** The median of nine pixels round the eye's middle on its face, two pixels apart, leaving out clear ones; times 1.2. */
    static int sample(NativeImage img, Body body, Eye e) {
        int grey = 0x6C6C6C;
        if (img == null) return grey;
        Face f = body.faces.get(e.face());
        float[] uv = body.uvs.get(e.face());
        int[][] got = new int[3][9];
        int n = 0;
        for (int x = -2; x <= 2; x += 2) for (int y = -2; y <= 2; y += 2) {
            float a = Math.clamp(e.a() + x, 0.01f, f.w() - 0.01f), b = Math.clamp(e.b() + y, 0.01f, f.h() - 0.01f);
            float u = uv[0] + uv[2] * a + uv[4] * b, v = uv[1] + uv[3] * a + uv[5] * b;
            int c = img.getPixel(Math.clamp((int) (u * img.getWidth()), 0, img.getWidth() - 1), Math.clamp((int) (v * img.getHeight()), 0, img.getHeight() - 1));
            if ((c >>> 24) <= 100) continue;
            // getPixel gives ARGB.
            got[0][n] = c >> 16 & 255;
            got[1][n] = c >> 8 & 255;
            got[2][n] = c & 255;
            n++;
        }
        if (n == 0) return grey;
        int out = 0;
        for (int ch = 0; ch < 3; ch++) {
            int[] one = java.util.Arrays.copyOf(got[ch], n);
            java.util.Arrays.sort(one);
            out = out << 8 | Math.min(255, Math.round(one[n / 2] * 1.2f));
        }
        return out;
    }

    // ---- Drawing ----

    private static final class Layer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
        private final LivingEntityRenderer<?, S, M> renderer;

        Layer(LivingEntityRenderer<?, S, M> renderer) {
            super(renderer);
            this.renderer = renderer;
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
            AbyssEyes.Eyes eyes = state.getRenderDataOrDefault(EYES, AbyssEyes.Eyes.NONE);
            if (eyes.all() == 0 || state.isInvisible || state.distanceToCameraSq > SHOWN * SHOWN) return;
            long seed = state.getRenderDataOrDefault(SEED, 0L);
            M model = getParentModel();
            // The renderer poses the model again when it draws, so pose it for this one before reading where its parts are.
            model.setupAnim(state);
            Body body = body(model);
            List<Eye> laid = layout(model, body.faces, seed);
            int n = Math.min(eyes.all(), laid.size());
            if (n == 0) return;
            Identifier texture = renderer.getTextureLocation(state);
            Vec3 cam = Minecraft.getInstance().gameRenderer.mainCamera().position(), look = state.getRenderDataOrDefault(LOOK, cam);
            Vector3f to = new Vector3f((float) (look.x - cam.x), (float) (look.y - cam.y), (float) (look.z - cam.z));
            boolean[] covered = state instanceof HumanoidRenderState ? covered(state) : null;
            int[] cube = {0};
            pose.pushPose();
            model.root().visit(pose, (p, path, index, c) -> {
                int tag = cube[0]++;
                if (covered != null && coveredPath(path, covered)) return;
                Vector3f here = null;
                for (int i = 0; i < n; i++) {
                    Eye e = laid.get(i);
                    Face f = body.faces.get(e.face());
                    if (f.tag() != tag) continue;
                    // Where it's looking, in this box's own pixels.
                    if (here == null) here = new Matrix4f(p.pose()).scale(1 / 16f).invert().transformPosition(new Vector3f(to));
                    PoseStack own = new PoseStack();
                    own.last().set(p);
                    draw(own, collector, f, e, eyes.isShut(i), state.ageInTicks, light, here, tone(laid, body, texture, i));
                }
            });
            pose.popPose();
        }
    }

    /** Which of head, body, arms and legs armour covers: a helmet, a chestplate (not wings), leggings. */
    private static boolean[] covered(LivingEntityRenderState state) {
        boolean[] c = new boolean[6];
        if (!(state instanceof HumanoidRenderState h)) return c;
        c[EyePlacer.HEAD] = armour(h.headEquipment);
        c[EyePlacer.BODY] = c[EyePlacer.RIGHT_ARM] = c[EyePlacer.LEFT_ARM] = armour(h.chestEquipment) && !h.chestEquipment.is(Items.ELYTRA);
        c[EyePlacer.RIGHT_LEG] = c[EyePlacer.LEFT_LEG] = armour(h.legsEquipment);
        return c;
    }

    private static boolean armour(ItemStack s) {
        var e = s.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
        return e != null && e.assetId().isPresent();
    }

    private static boolean coveredPath(String path, boolean[] c) {
        return path.startsWith("/head") && c[EyePlacer.HEAD] || (path.startsWith("/body") || path.startsWith("/right_arm") || path.startsWith("/left_arm")) && c[EyePlacer.BODY]
                || (path.startsWith("/right_leg") || path.startsWith("/left_leg")) && c[EyePlacer.RIGHT_LEG];
    }

    /** A variation: each of its pieces drawn over the same square, the whole turned to its angle, lying a hair off its face and folding round its edges. */
    private static void draw(PoseStack pose, SubmitNodeCollector collector, Face f, Eye e, boolean shut, float age, int light, Vector3f look, int tone) {
        int[] rows = e.kind().rows();
        int[] gaze = gaze(f, e, look);
        for (int m = 0; m < rows.length; m++) {
            int col = gaze[1] * 5 + gaze[0], skin = 0;
            if (shut) {
                col = SHUT_AT;
                skin = 2;
            } else {
                long h = (e.hash() + 7919L * m) >>> 3;
                int period = 90 + (int) Math.floorMod(h, 150L), t = (int) Math.floorMod((long) age + Math.floorMod(h >>> 8, 997L), period);
                if (t < 2 || t >= 5 && t < 7) {
                    col = HALF_AT + gaze[0];
                    skin = 1;
                } else if (t < 5) {
                    col = SHUT_AT;
                    skin = 2;
                }
            }
            float u0 = col * CW, v0 = rows[m] * CH, s0 = skin * SW, lift = f.out() + 0.03f + 0.008f * m;
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(SKIN), (p, out) -> decal(p, out, f, e, lift, s0, v0, SW, light, tone));
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(e.odd() ? ODD : SHEET), (p, out) -> decal(p, out, f, e, lift + 0.003f, u0, v0, CW, light, -1));
        }
    }

    /**
     * Which way it looks, as the sheet's steps (0 to 4 right, 0 to 4 up, 2 ahead): towards where it's looking, along the eye's own
     * right and up on its face, times 1.5, to the nearest half. Anything behind its face: straight ahead.
     */
    static int[] gaze(Face f, Eye e, Vector3f look) {
        Vector3f d = new Vector3f(look).sub(new Vector3f(f.o()).add(new Vector3f(f.u()).mul(e.a())).add(new Vector3f(f.v()).mul(e.b())));
        if (d.lengthSquared() < 1e-6f || d.dot(f.n()) <= 0) return new int[] {2, 2};
        d.normalize();
        double th = Math.toRadians(e.angle());
        float cs = (float) Math.cos(th), sn = (float) Math.sin(th);
        // The cell's right, and its up (the sheet runs downwards, along the face's v).
        Vector3f ax = new Vector3f(f.u()).mul(cs).add(new Vector3f(f.v()).mul(sn)), ay = new Vector3f(f.u()).mul(-sn).add(new Vector3f(f.v()).mul(cs));
        return new int[] {step(d.dot(ax)), step(-d.dot(ay))};
    }

    private static int step(float g) {
        return Math.round(Math.clamp(g * 1.5f, -1, 1) * 2) + 2;
    }

    /** How finely a decal that hangs over an edge is cut, so it bends round the corner. */
    private static final int CUTS = 8;
    /** How far round a corner it may fold, in pixels. */
    private static final float FOLD = 4;

    private static void decal(PoseStack.Pose p, VertexConsumer out, Face f, Eye e, float lift, float u0, float v0, float cw, int light, int colour) {
        double th = Math.toRadians(e.angle());
        float cs = (float) Math.cos(th), sn = (float) Math.sin(th), r = e.r();
        // Whether it's all on its own face: then one square does.
        boolean inside = true;
        for (int k = 0; k < 4; k++) {
            float x = (k & 1) == 0 ? -r : r, y = (k & 2) == 0 ? -r : r;
            float a = e.a() + x * cs - y * sn, b = e.b() + x * sn + y * cs;
            if (a < -lift || b < -lift || a > f.w() + lift || b > f.h() + lift) inside = false;
        }
        int n = inside ? 1 : CUTS;
        Vector3f[] at = new Vector3f[4], nm = new Vector3f[4];
        float[][] uv = new float[4][2];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
            boolean skip = false;
            int[][] corner = {{i, j}, {i, j + 1}, {i + 1, j + 1}, {i + 1, j}};
            for (int k = 0; k < 4 && !skip; k++) {
                float fx = corner[k][0] / (float) n, fy = corner[k][1] / (float) n, x = (fx * 2 - 1) * r, y = (fy * 2 - 1) * r;
                float a = e.a() + x * cs - y * sn, b = e.b() + x * sn + y * cs;
                Vector3f normal = new Vector3f();
                at[k] = fold(f, a, b, lift, normal);
                if (at[k] == null) skip = true;
                nm[k] = normal;
                uv[k][0] = u0 + fx * cw;
                uv[k][1] = v0 + fy * CH;
            }
            if (skip) continue;
            for (int k = 0; k < 4; k++)
                out.addVertex(p, at[k].x / 16, at[k].y / 16, at[k].z / 16).setColor(colour).setUv(uv[k][0], uv[k][1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, nm[k].x, nm[k].y, nm[k].z);
        }
    }

    /**
     * A point of the decal in its face's own terms, put on the box it's drawn on: the face's box grown by lift all round (the skin's
     * outer layer and a hair), so it folds at that box's edge onto that box's next face. Null at a corner or past the fold's reach.
     */
    private static Vector3f fold(Face f, float a, float b, float lift, Vector3f normal) {
        boolean outA = a < -lift || a > f.w() + lift, outB = b < -lift || b > f.h() + lift;
        if (outA && outB) return null;
        Vector3f p = new Vector3f(f.o()).add(new Vector3f(f.n()).mul(lift));
        if (!outA && !outB) {
            normal.set(f.n());
            return p.add(new Vector3f(f.u()).mul(a)).add(new Vector3f(f.v()).mul(b));
        }
        Vector3f side, along;
        float over, edge, keep;
        if (outA) {
            side = new Vector3f(f.u()).mul(a < 0 ? -1 : 1);
            along = f.v();
            keep = b;
            edge = a < 0 ? -lift : f.w() + lift;
            over = a < 0 ? -lift - a : a - f.w() - lift;
            p.add(new Vector3f(f.u()).mul(edge));
        } else {
            side = new Vector3f(f.v()).mul(b < 0 ? -1 : 1);
            along = f.u();
            keep = a;
            edge = b < 0 ? -lift : f.h() + lift;
            over = b < 0 ? -lift - b : b - f.h() - lift;
            p.add(new Vector3f(f.v()).mul(edge));
        }
        if (over > FOLD) return null;
        normal.set(side);
        // Round the corner and down the next face, away from the edge.
        return p.add(new Vector3f(along).mul(keep)).sub(new Vector3f(f.n()).mul(over));
    }
}
