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
 * The flat eyes on players and creatures (abyss-eyes-spec.md section 1; the art AL saw on 23 December, cut into sheets by Visual:
 * dark-torch/eyes/agreed-flat-eyes/). Placed by EyePlacer from the body's own seed; each is a decal lying flat on a face of one of the
 * model's boxes, a hair off the skin, at its own angle, as one of the variations (EyePlacer.variations), a single eye or a group. Each blinks on its own timing and looks towards
 * the nearest player. Shut ones stay shut where they are. Under armour they're hidden (AL, 2 January). Nothing past 48 blocks.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class BodyEyes {
    private BodyEyes() {}

    public static final double SHOWN = 48;

    /** The three cut styles AL liked (AL hasn't picked): the original with the texture pass, the blend, and grown in. */
    public enum Style {
        TEXTURED("textured", false), BLEND("blend", true), GROWN("grown", true);

        final Identifier sheet, rim;
        Style(String name, boolean rim) {
            this.sheet = DarkTorchMod.id("textures/entity/eyes/" + name + ".png");
            this.rim = rim ? DarkTorchMod.id("textures/entity/eyes/" + name + "_rim.png") : null;
        }
    }

    /** Visual's pick until AL chooses. /darktorch_eye_style switches it on one client, for the comparison. */
    public static volatile Style style = Style.TEXTURED;

    /** The sheets: eleven columns of variations, ten rows (five ways to look, then the same in the off colour), cells of 32. */
    private static final float CW = 32 / 352f, CH = 32 / 320f;
    private static final int LOOKS = 5, AT_YOU = 0, LEFT = 1, RIGHT = 2, UP = 3, DOWN = 4;

    static final ContextKey<AbyssEyes.Eyes> EYES = new ContextKey<>(DarkTorchMod.id("eyes"));
    static final ContextKey<Long> SEED = new ContextKey<>(DarkTorchMod.id("eye_seed"));
    static final ContextKey<Boolean> SLIM = new ContextKey<>(DarkTorchMod.id("eye_slim"));
    static final ContextKey<Vec3> LOOK = new ContextKey<>(DarkTorchMod.id("eye_look"));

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
        // They look at the nearest player other than whoever they're on.
        Player near = null;
        double best = SHOWN * SHOWN;
        for (Player p : e.level().players()) {
            double d = p.distanceToSqr(e);
            if (p != e && !p.isSpectator() && d < best) {
                best = d;
                near = p;
            }
        }
        state.setRenderData(LOOK, near == null ? null : near.getEyePosition());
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

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent event) {
        var literal = net.minecraft.commands.Commands.literal("darktorch_eye_style");
        for (Style s : Style.values()) literal.then(net.minecraft.commands.Commands.literal(s.name().toLowerCase(java.util.Locale.ROOT)).executes(c -> {
            style = s;
            return 1;
        }));
        event.getDispatcher().register(literal);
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

    private static List<Eye> layout(Object body, List<Face> faces, long seed, Style s) {
        return LAID.computeIfAbsent(System.identityHashCode(body) + ":" + seed + ":" + s, k -> EyePlacer.layout(faces, seed, AbyssEyes.MOST));
    }

    // ---- Skin colour, for the rims of the blend and grown in ----

    private static final Map<Identifier, Optional<NativeImage>> SKINS = Collections.synchronizedMap(new java.util.HashMap<>());

    private static int skin(Identifier texture, float u, float v) {
        Optional<NativeImage> img = SKINS.computeIfAbsent(texture, id -> {
            try (var in = Minecraft.getInstance().getResourceManager().open(id)) {
                return Optional.of(NativeImage.read(in));
            } catch (Exception e) {
                return Optional.empty();
            }
        });
        if (img.isEmpty()) return 0xB08A70;
        NativeImage i = img.get();
        int c = i.getPixel(Math.clamp((int) (u * i.getWidth()), 0, i.getWidth() - 1), Math.clamp((int) (v * i.getHeight()), 0, i.getHeight() - 1));
        if ((c >>> 24) < 16) return 0xB08A70;
        // The rim's mid grey should come out near the skin.
        int r = Math.min(255, (c >> 16 & 255) * 2), g = Math.min(255, (c >> 8 & 255) * 2), b = Math.min(255, (c & 255) * 2);
        return r << 16 | g << 8 | b;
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
            Style s = style;
            long seed = state.getRenderDataOrDefault(SEED, 0L);
            Vec3 look = state.getRenderData(LOOK);
            M model = getParentModel();
            Identifier texture = s.rim == null ? null : renderer.getTextureLocation(state);
            // The renderer poses the model again when it draws, so pose it for this one before reading where its parts are.
            model.setupAnim(state);
            if (model instanceof PlayerModel pm && state instanceof AvatarRenderState) {
                boolean slim = state.getRenderDataOrDefault(SLIM, false);
                List<Face> faces = EyePlacer.playerFaces(slim);
                List<Eye> laid = layout(faces, faces, seed, s);
                ModelPart[] parts = {pm.head, pm.body, pm.rightArm, pm.leftArm, pm.rightLeg, pm.leftLeg};
                boolean[] covered = covered(state);
                Body uvBody = texture == null ? null : body(model);
                for (int i = 0; i < Math.min(eyes.all(), laid.size()); i++) {
                    Eye e = laid.get(i);
                    Face f = faces.get(e.face());
                    if (!parts[f.tag()].visible || covered[f.tag()]) continue;
                    pose.pushPose();
                    model.root().translateAndRotate(pose);
                    parts[f.tag()].translateAndRotate(pose);
                    int tint = texture == null ? -1 : skin(texture, playerUv(uvBody, f, e));
                    draw(pose, collector, f, e, eyes.isShut(i), state.ageInTicks, look, light, s, tint);
                    pose.popPose();
                }
                return;
            }
            Body body = body(model);
            List<Eye> laid = layout(model, body.faces, seed, s);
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
                    float[] uv = body.uvs.get(e.face());
                    int tint = texture == null ? -1 : skin(texture, uv[0] + uv[2] * e.a() + uv[4] * e.b(), uv[1] + uv[3] * e.a() + uv[5] * e.b());
                    draw(own, collector, f, e, eyes.isShut(i), state.ageInTicks, look, light, s, tint);
                }
            });
            pose.popPose();
        }
    }

    private static int skin(Identifier texture, float[] uv) {
        return uv == null ? 0xB08A70 : skin(texture, uv[0], uv[1]);
    }

    /** Where on the skin texture a player's eye sits, read from the model's own box for that part. */
    private static float[] playerUv(Body body, Face f, Eye e) {
        if (body == null) return null;
        String[] names = {"head", "body", "right_arm", "left_arm", "right_leg", "left_leg"};
        // The player's six base boxes are visited in the model's order; find the face with the same normal on the same part.
        Vector3f at = new Vector3f(f.o()).add(new Vector3f(f.u()).mul(e.a())).add(new Vector3f(f.v()).mul(e.b()));
        for (int i = 0; i < body.faces.size(); i++) {
            Face g = body.faces.get(i);
            if (g.n().distance(f.n()) > 0.01f || !g.face() && f.tag() == EyePlacer.HEAD && f.n().z < -0.5f) continue;
            Vector3f d = new Vector3f(at).sub(g.o());
            float a = d.dot(g.u()), b = d.dot(g.v());
            if (Math.abs(d.dot(g.n())) > 0.6f || a < 0 || b < 0 || a > g.w() || b > g.h()) continue;
            float[] uv = body.uvs.get(i);
            return new float[] {uv[0] + uv[2] * a + uv[4] * b, uv[1] + uv[3] * a + uv[5] * b};
        }
        return null;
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

    /** A variation: each of its eyes as a square decal the size of its cell, the whole turned to its angle, lying a hair off its face. */
    private static void draw(PoseStack pose, SubmitNodeCollector collector, Face f, Eye e, boolean shut, float age, Vec3 look, int light, Style s, int tint) {
        double th = Math.toRadians(e.angle());
        float cs = (float) Math.cos(th), sn = (float) Math.sin(th);
        Vector3f ax = new Vector3f(f.u()).mul(cs).add(new Vector3f(f.v()).mul(sn)), ay = new Vector3f(f.u()).mul(-sn).add(new Vector3f(f.v()).mul(cs));
        Vector3f middle = new Vector3f(f.o()).add(new Vector3f(f.u()).mul(e.a())).add(new Vector3f(f.v()).mul(e.b())).add(new Vector3f(f.n()).mul(f.out() + 0.03f));
        int row = lookRow(pose, middle, ax, ay, f.n(), look) + (e.odd() ? LOOKS : 0);
        List<EyePlacer.Member> members = e.kind().members();
        for (int m = 0; m < members.size(); m++) {
            EyePlacer.Member one = members.get(m);
            float r = e.r() * one.scale();
            // Later ones in a group lie a little over earlier ones.
            Vector3f at = new Vector3f(middle).add(new Vector3f(ax).mul(one.dx() * e.r())).add(new Vector3f(ay).mul(one.dy() * e.r())).add(new Vector3f(f.n()).mul(0.004f * m));
            int col = one.cell();
            if (shut) col = EyePlacer.SHUT;
            else {
                long h = (e.hash() + 7919L * m) >>> 3;
                int period = 90 + (int) Math.floorMod(h, 150L), t = (int) Math.floorMod((long) age + Math.floorMod(h >>> 8, 997L), period);
                if (t < 2 || t >= 5 && t < 7) col = EyePlacer.HALF;
                else if (t < 5) col = EyePlacer.SHUT;
            }
            float u0 = col * CW, v0 = row * CH;
            if (s.rim != null) {
                Vector3f under = new Vector3f(at).sub(new Vector3f(f.n()).mul(0.01f));
                collector.submitCustomGeometry(pose, RenderTypes.entityCutout(s.rim), (p, out) -> quad(p, out, under, ax, ay, r, u0, v0, f.n(), light, 0xFF000000 | tint));
            }
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(s.sheet), (p, out) -> quad(p, out, at, ax, ay, r, u0, v0, f.n(), light, -1));
        }
    }

    /** Which way it looks, as the sheet's rows: at you, to the picture's left or right, up or down. */
    private static int lookRow(PoseStack pose, Vector3f at, Vector3f ax, Vector3f ay, Vector3f n, Vec3 look) {
        Vec3 cam = Minecraft.getInstance().gameRenderer.mainCamera().position();
        Vec3 to = look == null ? cam : look;
        Matrix4f inv = new Matrix4f(pose.last().pose()).scale(1 / 16f).invert();
        Vector3f d = inv.transformPosition(new Vector3f((float) (to.x - cam.x), (float) (to.y - cam.y), (float) (to.z - cam.z))).sub(at);
        float dn = d.dot(n), dx = d.dot(ax), dy = d.dot(ay);
        if (dn <= 0 || Math.max(Math.abs(dx), Math.abs(dy)) < 0.6f * dn) return AT_YOU;
        if (Math.abs(dx) > Math.abs(dy)) return dx < 0 ? LEFT : RIGHT;
        return dy < 0 ? UP : DOWN;
    }

    private static void quad(PoseStack.Pose p, VertexConsumer out, Vector3f at, Vector3f ax, Vector3f ay, float r, float u0, float v0, Vector3f n, int light, int colour) {
        float[][] corner = {{-1, -1, 0, 0}, {-1, 1, 0, 1}, {1, 1, 1, 1}, {1, -1, 1, 0}};
        for (float[] c : corner) {
            float x = at.x + r * (c[0] * ax.x + c[1] * ay.x), y = at.y + r * (c[0] * ax.y + c[1] * ay.y), z = at.z + r * (c[0] * ax.z + c[1] * ay.z);
            out.addVertex(p, x / 16, y / 16, z / 16).setColor(colour).setUv(u0 + c[2] * CW, v0 + c[3] * CH).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, n.x, n.y, n.z);
        }
    }
}
