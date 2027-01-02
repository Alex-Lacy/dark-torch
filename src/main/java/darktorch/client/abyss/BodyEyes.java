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
import net.minecraft.client.model.player.PlayerModel;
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

    /** Visual's sheet (eyes/ways-to-vary-2027-01-02): one row per piece, columns open, half, shut, then the same in the off colour. */
    private static final Identifier SHEET = DarkTorchMod.id("textures/entity/eyes/flat_eyes.png");
    private static final float CW = 32 / 192f, CH = 32 / 1504f;

    static final ContextKey<AbyssEyes.Eyes> EYES = new ContextKey<>(DarkTorchMod.id("eyes"));
    static final ContextKey<Long> SEED = new ContextKey<>(DarkTorchMod.id("eye_seed"));
    static final ContextKey<Boolean> SLIM = new ContextKey<>(DarkTorchMod.id("eye_slim"));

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
                    faces.add(new Face(tag, a, u, w, uw, wh, n, 0, ro, ru, rv, humanoid && path.endsWith("head") && n.z < -0.5f));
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
            if (model instanceof PlayerModel pm && state instanceof AvatarRenderState) {
                boolean slim = state.getRenderDataOrDefault(SLIM, false);
                List<Face> faces = EyePlacer.playerFaces(slim);
                List<Eye> laid = layout(faces, faces, seed);
                ModelPart[] parts = {pm.head, pm.body, pm.rightArm, pm.leftArm, pm.rightLeg, pm.leftLeg};
                boolean[] covered = covered(state);
                for (int i = 0; i < Math.min(eyes.all(), laid.size()); i++) {
                    Eye e = laid.get(i);
                    Face f = faces.get(e.face());
                    if (!parts[f.tag()].visible || covered[f.tag()]) continue;
                    pose.pushPose();
                    model.root().translateAndRotate(pose);
                    parts[f.tag()].translateAndRotate(pose);
                    draw(pose, collector, f, e, eyes.isShut(i), state.ageInTicks, light);
                    pose.popPose();
                }
                return;
            }
            Body body = body(model);
            List<Eye> laid = layout(model, body.faces, seed);
            int n = Math.min(eyes.all(), laid.size());
            if (n == 0) return;
            boolean[] covered = state instanceof HumanoidRenderState ? covered(state) : null;
            int[] cube = {0};
            pose.pushPose();
            model.root().visit(pose, (p, path, index, c) -> {
                int tag = cube[0]++;
                if (covered != null && coveredPath(path, covered)) return;
                for (int i = 0; i < n; i++) {
                    Eye e = laid.get(i);
                    Face f = body.faces.get(e.face());
                    if (f.tag() != tag) continue;
                    PoseStack own = new PoseStack();
                    own.last().set(p);
                    draw(own, collector, f, e, eyes.isShut(i), state.ageInTicks, light);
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
    private static void draw(PoseStack pose, SubmitNodeCollector collector, Face f, Eye e, boolean shut, float age, int light) {
        int[] rows = e.kind().rows();
        for (int m = 0; m < rows.length; m++) {
            int col = EyePlacer.OPEN;
            if (shut) col = EyePlacer.SHUT;
            else {
                long h = (e.hash() + 7919L * m) >>> 3;
                int period = 90 + (int) Math.floorMod(h, 150L), t = (int) Math.floorMod((long) age + Math.floorMod(h >>> 8, 997L), period);
                if (t < 2 || t >= 5 && t < 7) col = EyePlacer.HALF;
                else if (t < 5) col = EyePlacer.SHUT;
            }
            if (e.odd()) col += EyePlacer.ODD;
            float u0 = col * CW, v0 = rows[m] * CH, lift = f.out() + 0.03f + 0.004f * m;
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(SHEET), (p, out) -> decal(p, out, f, e, lift, u0, v0, light));
        }
    }

    /** How finely a decal that hangs over an edge is cut, so it bends round the corner. */
    private static final int CUTS = 8;
    /** How far round a corner it may fold, in pixels. */
    private static final float FOLD = 4;

    private static void decal(PoseStack.Pose p, VertexConsumer out, Face f, Eye e, float lift, float u0, float v0, int light) {
        double th = Math.toRadians(e.angle());
        float cs = (float) Math.cos(th), sn = (float) Math.sin(th), r = e.r();
        // Whether it's all on its own face: then one square does.
        boolean inside = true;
        for (int k = 0; k < 4; k++) {
            float x = (k & 1) == 0 ? -r : r, y = (k & 2) == 0 ? -r : r;
            float a = e.a() + x * cs - y * sn, b = e.b() + x * sn + y * cs;
            if (a < 0 || b < 0 || a > f.w() || b > f.h()) inside = false;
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
                uv[k][0] = u0 + fx * CW;
                uv[k][1] = v0 + fy * CH;
            }
            if (skip) continue;
            for (int k = 0; k < 4; k++)
                out.addVertex(p, at[k].x / 16, at[k].y / 16, at[k].z / 16).setColor(-1).setUv(uv[k][0], uv[k][1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, nm[k].x, nm[k].y, nm[k].z);
        }
    }

    /** A point of the decal in its face's own terms, put on the box: on the face, or folded round the nearest edge onto the next one. Null at a corner. */
    private static Vector3f fold(Face f, float a, float b, float lift, Vector3f normal) {
        float over = 0;
        Vector3f side = null, base = new Vector3f(f.o());
        boolean outA = a < 0 || a > f.w(), outB = b < 0 || b > f.h();
        if (outA && outB) return null;
        if (outA) {
            over = a < 0 ? -a : a - f.w();
            side = new Vector3f(f.u()).mul(a < 0 ? -1 : 1);
            base.add(new Vector3f(f.u()).mul(a < 0 ? 0 : f.w())).add(new Vector3f(f.v()).mul(b));
        } else if (outB) {
            over = b < 0 ? -b : b - f.h();
            side = new Vector3f(f.v()).mul(b < 0 ? -1 : 1);
            base.add(new Vector3f(f.u()).mul(a)).add(new Vector3f(f.v()).mul(b < 0 ? 0 : f.h()));
        } else {
            normal.set(f.n());
            return base.add(new Vector3f(f.u()).mul(a)).add(new Vector3f(f.v()).mul(b)).add(new Vector3f(f.n()).mul(lift));
        }
        if (over > FOLD) return null;
        normal.set(side);
        // Round the corner: down the next face, away from the edge, standing the same hair off it.
        return base.add(new Vector3f(f.n()).mul(lift - over)).add(new Vector3f(side).mul(lift));
    }
}
