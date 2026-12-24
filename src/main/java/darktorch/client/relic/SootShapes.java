package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.ModParticles;
import darktorch.client.SootParticle;
import darktorch.relic.ClarentItem;
import darktorch.relic.Relics;
import darktorch.relic.SootJarItem;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * What the Soot Jar makes, drawn on whoever wears it: tattered wings at the back, a curved wall in front, an arm that
 * reaches out of the jar and takes hold of something, and a cloud of black billows. Matt black with edges that never
 * keep still: three sheets, painted by tools/draw_soot.py, shown in turn. The wearer looking out from inside sees motes
 * of the wall in place of the wall.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class SootShapes {
    private static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("soot_shapes"), "main");
    private static final int WINGS = 1, SHELL = 2, HAND = 4, CLOUD = 8;
    /** The wall is this many panels of eleven pixels, on a circle this wide, this far in front of the middle of its maker. */
    private static final int PANELS = 5;
    private static final float ROUND = 34, AHEAD = 19;

    /** What's up, and how it's moving. The arm isn't in it: it reaches far past its maker, so it's drawn with the world. */
    record Look(int shapes, boolean air, float rise) {}

    /** {@code out} is how far the arm has got to {@code at}, which is measured from the feet. */
    private record Arm(Vec3 at, float out, float grip, float size) {}

    static final ContextKey<Look> LOOK = new ContextKey<>(DarkTorchMod.id("soot_shapes"));

    /** What an arm went out for, and when. */
    private record Reach(@Nullable Entity held, Vec3 at, long since) {}

    private static final Map<Integer, Reach> REACHES = new HashMap<>();

    private static @Nullable SootShapes shapes;

    private final ModelPart root;

    SootShapes(EntityModelSet models) {
        root = models.bakeLayer(LAYER);
        shapes = this;
    }

    // ---- Shapes ----

    static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, SootShapes::shapes);
    }

    private static LayerDefinition shapes() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        for (int i = 0; i < PANELS; i++)
            root.addOrReplaceChild("wall" + i, CubeListBuilder.create().texOffs(i * 22, 0).addBox(-5.5f, -24, -ROUND, 11, 48, 0), PartPose.ZERO);
        for (boolean left : new boolean[] {false, true}) {
            float w = left ? 0 : -16;
            root.addOrReplaceChild(left ? "wing_left" : "wing_right", CubeListBuilder.create().mirror(left).texOffs(0, 50).addBox(w, -7, 0, 16, 24, 0), PartPose.offset(left ? 1.5f : -1.5f, 2.5f, 2.6f))
                    .addOrReplaceChild("tip", CubeListBuilder.create().mirror(left).texOffs(36, 50).addBox(left ? 0 : -20, -7, 0, 20, 28, 0), PartPose.offset(left ? 14.5f : -14.5f, 0, 0.12f));
        }
        root.addOrReplaceChild("arm", CubeListBuilder.create().texOffs(80, 50).addBox(-1.5f, -1.5f, -0.5f, 3, 3, 7), PartPose.ZERO);
        root.addOrReplaceChild("drip", CubeListBuilder.create().texOffs(0, 104).addBox(0, 1, -0.5f, 0, 6, 7), PartPose.ZERO);
        // The hand looks along +z, palm down.
        PartDefinition hand = root.addOrReplaceChild("hand", CubeListBuilder.create().texOffs(80, 62).addBox(-4, -1.5f, 0, 8, 3, 7), PartPose.ZERO);
        for (int i = 0; i < 4; i++)
            hand.addOrReplaceChild("finger" + i, CubeListBuilder.create().texOffs(80, 74).addBox(-0.9f, -1, 0, 2, 2, 6), PartPose.offset(-3.1f + i * 2.1f, 0, 6.6f))
                    .addOrReplaceChild("end", CubeListBuilder.create().texOffs(98, 74).addBox(-0.7f, -0.8f, 0, 1.6f, 1.6f, 5), PartPose.offset(0, 0, 5.7f));
        hand.addOrReplaceChild("thumb", CubeListBuilder.create().texOffs(80, 74).addBox(-1, -1, 0, 2, 2, 6), PartPose.offsetAndRotation(4.2f, 0.6f, 2, 0, 0.9f, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }

    // ---- What's up ----

    static int shapes(LivingEntity e) {
        if (e instanceof Player p) for (ItemStack s : Relics.worn(p)) if (s.is(Relics.SOOT_JAR.get())) return s.getOrDefault(Relics.SOOT_SHAPES.get(), 0);
        return 0;
    }

    static @Nullable Look look(LivingEntity p) {
        int up = shapes(p);
        return up == 0 ? null : new Look(up, !p.onGround(), (float) (p.getY() - p.yo));
    }

    private static Arm arm(LivingEntity p, Reach r, float partial) {
        float t = p.level().getGameTime() - r.since + partial;
        Vec3 to = r.held == null ? r.at : r.held.getPosition(partial).add(0, r.held.getBbHeight() * 0.55, 0);
        // It holds a creature as long as it's held; anything else it only touches.
        float out = Mth.clamp(t / 6, 0, 1) * (r.held == null ? Mth.clamp((16 - t) / 6, 0, 1) : 1);
        return new Arm(to.subtract(p.getPosition(partial)), out, Mth.clamp((t - 5) / 3, 0, 1), r.held == null ? 1.2f : Mth.clamp(r.held.getBbWidth() * 2.6f, 1.3f, 3.2f));
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            REACHES.clear();
            return;
        }
        if (mc.isPaused()) return;
        REACHES.keySet().removeIf(id -> level.getEntity(id) == null);
        for (LivingEntity p : level.players()) {
            int up = shapes(p);
            if ((up & HAND) == 0) REACHES.remove(p.getId());
            else if (!REACHES.containsKey(p.getId())) REACHES.put(p.getId(), reach(p));
            if ((up & CLOUD) != 0) cloud(level, p, p == mc.getCameraEntity());
            if ((up & SHELL) != 0 && p == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()) rim(level, p);
        }
    }

    /** What the arm is going for: found the way SootJarItem finds it, since the server only says that it's out. */
    private static Reach reach(LivingEntity p) {
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1);
        Entity best = null;
        double most = 0.97;
        for (Entity e : p.level().getEntities(p, p.getBoundingBox().inflate(SootJarItem.HAND_REACH), e -> e instanceof Mob m && !ClarentItem.great(m))) {
            Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye);
            double dot = to.normalize().dot(look);
            if (to.length() <= SootJarItem.HAND_REACH && dot > most && p.hasLineOfSight(e)) {
                best = e;
                most = dot;
            }
        }
        Vec3 end = p.level().clip(new ClipContext(eye, eye.add(look.scale(SootJarItem.HAND_REACH)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p)).getLocation();
        return new Reach(best, end, p.level().getGameTime());
    }

    /** Billows all through the ball it fills, but for a little room round its maker's own eyes. */
    private static void cloud(ClientLevel level, LivingEntity p, boolean own) {
        RandomSource r = level.getRandom();
        for (int i = 0; i < 7; i++) {
            double turn = r.nextDouble() * Mth.TWO_PI, near = own ? 3.5 : 1, far = near + (SootJarItem.CLOUD - near) * Math.sqrt(r.nextDouble());
            double high = (r.nextDouble() - 0.35) * Math.sqrt(Math.max(1, SootJarItem.CLOUD * SootJarItem.CLOUD - far * far)) * 1.2;
            level.addParticle(ModParticles.SOOT.get(), true, false, p.getX() + Math.cos(turn) * far, p.getY() + Math.max(0.2, high), p.getZ() + Math.sin(turn) * far, 0, SootParticle.BILLOW, 0);
        }
    }

    /** From inside, only the edges of the wall show. */
    private static void rim(ClientLevel level, LivingEntity p) {
        RandomSource r = level.getRandom();
        float side = r.nextBoolean() ? 1 : -1, turn = -p.getYRot() * Mth.DEG_TO_RAD + side * (0.85f + r.nextFloat() * 0.2f);
        level.addParticle(ModParticles.SOOT.get(), p.getX() + Mth.sin(turn) * 1.7, p.getY() + r.nextFloat() * 2.8, p.getZ() + Mth.cos(turn) * 1.7, 0, 0.01, 0);
    }

    // ---- Drawing ----

    void submit(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, Look look, int light) {
        RenderType type = sheet(s.ageInTicks);
        if ((look.shapes & WINGS) != 0) wings(pose, out, model, s, look, type, light);
        if ((look.shapes & SHELL) != 0) wall(pose, out, s, type, light);
    }

    private static RenderType sheet(float time) {
        return RenderTypes.entityCutout(DarkTorchMod.id("textures/entity/relic/soot_shapes_" + Mth.floor(time / 3) % 3 + ".png"));
    }

    /** The arms, for everyone who has one out: seen by its own maker too, and when its maker is out of sight. */
    @SubscribeEvent
    public static void arms(SubmitCustomGeometryEvent event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || shapes == null || REACHES.isEmpty()) return;
        Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
        float partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        PoseStack pose = event.getPoseStack();
        for (var e : REACHES.entrySet()) {
            if (!(level.getEntity(e.getKey()) instanceof LivingEntity p) || p.isInvisible()) continue;
            Arm arm = arm(p, e.getValue(), partial);
            if (arm.out <= 0.02f) continue;
            Vec3 feet = p.getPosition(partial).subtract(cam);
            float turn = Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot), time = p.tickCount + partial;
            // The space bodies are drawn in: turned to face front, upside down, and a little small.
            pose.pushPose();
            pose.translate(feet.x, feet.y, feet.z);
            pose.rotateDegrees(Axis.YP, 180 - turn);
            pose.scale(-0.9375f * p.getScale(), -0.9375f * p.getScale(), 0.9375f * p.getScale());
            pose.translate(0, -1.501f, 0);
            BlockPos light = BlockPos.containing(p.getEyePosition());
            shapes.arm(pose, event.getSubmitNodeCollector(), arm, turn, time, p.getScale(), sheet(time), LightCoordsUtil.pack(level.getBrightness(LightLayer.BLOCK, light), level.getBrightness(LightLayer.SKY, light)));
            pose.popPose();
        }
    }

    private static void put(PoseStack pose, SubmitNodeCollector out, ModelPart part, RenderType type, int light) {
        out.order(1).submitModelPart(part, pose, type, light, OverlayTexture.NO_OVERLAY, null);
    }

    /** Folded down the back on the ground; in the air they open, and beat when their wearer is going up. */
    private void wings(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, Look look, RenderType type, int light) {
        float t = s.ageInTicks, beat = look.rise > 0.05f ? Mth.sin(t * 0.9f) * 0.6f : Mth.sin(t * 0.12f) * 0.07f;
        for (int side = -1; side <= 1; side += 2) {
            ModelPart wing = root.getChild(side < 0 ? "wing_right" : "wing_left"), tip = wing.getChild("tip");
            // At rest they draw in, and hang from the shoulders like a torn cloak.
            float sway = Mth.sin(t * 0.06f + side) * 0.03f;
            wing.xScale = look.air ? 1 : 0.68f;
            wing.yScale = look.air ? 1 : 0.4f;
            wing.x = side * (look.air ? 1.5f : 4);
            wing.y = look.air ? 2.5f : 0.5f;
            wing.xRot = look.air ? 0.25f : 0.1f;
            wing.yRot = side * (look.air ? -0.22f : -0.3f);
            wing.zRot = side * (look.air ? -0.2f + beat : 1.36f + sway);
            tip.yRot = side * (look.air ? 0.12f : 0.1f);
            tip.zRot = side * (look.air ? 0.22f + beat * 0.7f : 0.12f + sway);
            pose.pushPose();
            model.body.translateAndRotate(pose);
            put(pose, out, wing, type, light);
            pose.popPose();
        }
    }

    /** It turns with the head, not the body: what it stops is what its maker is looking towards. */
    private void wall(PoseStack pose, SubmitNodeCollector out, HumanoidRenderState s, RenderType type, int light) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, s.yRot);
        pose.translate(0, Mth.sin(s.ageInTicks * 0.09f) * 0.4f / 16, (ROUND - AHEAD) / 16);
        for (int i = 0; i < PANELS; i++) {
            pose.pushPose();
            pose.rotate(Axis.YP, (i - (PANELS - 1) / 2f) * -10.6f / ROUND);
            put(pose, out, root.getChild("wall" + i), type, light);
            pose.popPose();
        }
        pose.popPose();
    }

    /** From the mouth of the jar, up in an arc and down on what it wants, thinner as it goes, with a hand at the end. */
    private void arm(PoseStack pose, SubmitNodeCollector out, Arm look, float bodyRot, float t, float scale, RenderType type, int light) {
        // From the world to the space bodies are drawn in: turned to face front, upside down, and a little small.
        float turn = (bodyRot - 180) * Mth.DEG_TO_RAD, c = Mth.cos(turn), n = Mth.sin(turn), small = 0.9375f * scale;
        Vector3f from = new Vector3f(1.8f / 16, 8.6f / 16, -4.2f / 16);
        Vector3f to = new Vector3f((float) -(look.at.x * c + look.at.z * n) / small, 1.501f - (float) look.at.y / small, (float) (look.at.z * c - look.at.x * n) / small);
        float far = from.distance(to);
        Vector3f mid = new Vector3f(from).lerp(to, 0.45f).add(0, -Math.min(1.6f, far * 0.22f), 0);
        // The hand comes down on it from this side, so the arm stops short by its length.
        int steps = Mth.clamp(Mth.ceil(far * 1.12f * 16 / 5.5f), 3, 60);
        Vector3f a = new Vector3f(from), way = new Vector3f(0, 0, 1);
        float stop = look.out * (1 - Math.min(0.5f, 0.45f * look.size / Math.max(far, 0.1f)));
        for (int i = 1; i <= steps; i++) {
            float k = stop * i / steps, wave = Mth.sin(k * 9 - t * 0.25f) * 0.09f * Mth.sin(k * Mth.PI);
            Vector3f b = new Vector3f(from).mul((1 - k) * (1 - k)).add(new Vector3f(mid).mul(2 * k * (1 - k))).add(new Vector3f(to).mul(k * k)).add(wave, wave * 0.6f, 0);
            way = new Vector3f(b).sub(a);
            float long_ = way.length();
            if (long_ < 1e-4f) continue;
            way.div(long_);
            float wide = Mth.lerp(k, 1.25f, 0.8f) * (1 + 0.12f * Mth.sin(i * 1.7f + t * 0.2f));
            pose.pushPose();
            pose.translate(a.x, a.y, a.z);
            pose.rotate(facing(way));
            pose.scale(wide, wide, long_ * 16 / 6);
            put(pose, out, root.getChild("arm"), type, light);
            // It drips, more in some places than others.
            float drip = Mth.frac(i * 0.618f) * 2.2f - 0.7f;
            if (drip > 0.1f) {
                pose.scale(1, drip, 1);
                put(pose, out, root.getChild("drip"), type, light);
            }
            pose.popPose();
            a = b;
        }
        ModelPart hand = root.getChild("hand");
        for (int i = 0; i < 4; i++) {
            ModelPart f = hand.getChild("finger" + i);
            f.yRot = (i - 1.5f) * Mth.lerp(look.grip, 0.22f, 0.06f);
            f.xRot = Mth.lerp(look.grip, 0.35f, -0.55f) + Mth.sin(t * 0.3f + i) * 0.05f;
            f.getChild("end").xRot = Mth.lerp(look.grip, 0.1f, -1.05f);
        }
        hand.getChild("thumb").yRot = Mth.lerp(look.grip, 1.1f, 0.35f);
        hand.getChild("thumb").xRot = Mth.lerp(look.grip, 0, -0.7f);
        pose.pushPose();
        pose.translate(a.x, a.y, a.z);
        pose.rotate(facing(way));
        pose.scale(look.size, look.size, look.size);
        put(pose, out, hand, type, light);
        pose.popPose();
    }

    /** Turns +z to this way, without rolling over. */
    private static Quaternionf facing(Vector3f way) {
        return new Quaternionf().rotationYXZ((float) Mth.atan2(way.x, way.z), (float) -Math.asin(Mth.clamp(way.y, -1, 1)), 0);
    }
}
