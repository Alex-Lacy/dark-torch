package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.BlindHunterModel;
import darktorch.fight.FightMobs;
import darktorch.fight.Hunter;
import darktorch.fight.Hunter.Act;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The hunter in the tide: seventy blocks of eel, each length of it wherever its head has been. It has no eyes. */
final class HunterBody extends EntityRenderer<Hunter, HunterBody.State> {
    private static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("tide_hunter"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/yesod/blind_hunter.png");
    private static final float SIZE = 2;

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, BlindHunterModel::createBodyLayer);
    }

    static final class State extends FightState {
        /** Each length, from here, and the head's own way. */
        Vec3[] line = {};
        Vec3 way = new Vec3(0, 0, 1);
        float frill;
        int shown;
    }

    /** Its lengths from the neck back. Each is drawn twice at half as long, so that it bends round a rib without breaking. */
    private static final String[] LENGTHS = {"front_4", "front_3", "front_2", "front_1", "middle", "back_1", "back_2", "back_3", "back_4", "back_5", "back_6", "back_7", "back_8", "back_9"};
    private static final int LINKS = LENGTHS.length * 2;
    /** How far apart they are, in blocks. */
    private static final double LONG = 40 / 16.0 * SIZE / 2;

    /** One length by itself, with nothing hung on it. */
    private static ModelPart length(EntityRendererProvider.Context context, int of, boolean last) {
        var parts = context.bakeLayer(LAYER).createPartLookup();
        for (String other : LENGTHS) if (!other.equals(LENGTHS[of])) parts.apply(other).visible = false;
        parts.apply("head").visible = false;
        parts.apply("fan").visible = last;
        // Its length is drawn half as long, and its fan isn't.
        parts.apply("fan").zScale = 2;
        return parts.apply(LENGTHS[of]);
    }

    /** Somewhere along it, so many blocks back from its head. */
    private static Vec3 along(Vec3[] line, double far) {
        double k = Math.clamp(far / Hunter.GAP, 0, line.length - 1.001);
        return line[(int) k].lerp(line[(int) k + 1], k - (int) k);
    }

    /** Points something modelled along -z that way. */
    private static void points(ModelPart p, Vec3 way) {
        double flat = way.horizontalDistance();
        p.xRot = (float) -Math.atan2(way.y, flat);
        p.yRot = flat < 1e-4 ? 0 : (float) Math.atan2(way.x, -way.z);
        p.zRot = 0;
    }

    private static final class Body extends EntityModel<State> {
        private final ModelPart head;
        private final ModelPart[] links;

        private Body(ModelPart root, ModelPart head, ModelPart[] links) {
            super(root);
            this.head = head;
            this.links = links;
        }

        static Body of(EntityRendererProvider.Context context) {
            Map<String, ModelPart> parts = new HashMap<>();
            ModelPart head = context.bakeLayer(LAYER).createPartLookup().apply("head");
            parts.put("head", head);
            ModelPart[] links = new ModelPart[LINKS];
            for (int k = 0; k < links.length; k++) parts.put("own_" + k, links[k] = length(context, k / 2, k == links.length - 1));
            return new Body(new ModelPart(List.of(), parts), head, links);
        }

        private static void at(ModelPart p, Vec3 at) {
            p.x = (float) (-at.x * 16 / SIZE);
            p.y = (float) (-at.y * 16 / SIZE);
            p.z = (float) (at.z * 16 / SIZE);
        }

        @Override
        public void setupAnim(State s) {
            super.setupAnim(s);
            if (s.line.length < 2) return;
            at(head, s.line[0]);
            points(head, s.way);
            boolean bites = s.is(Act.STRIKES) && s.age > 2 && s.age < 9 || s.is(Act.BREACHES) || s.is(Act.JOINS);
            head.getChild("jaw").xRot = (bites ? 0.9f : s.is(Act.FOULED) || s.is(Act.KNOTTED) ? 0.35f + 0.25f * Mth.sin(s.age * 0.5f) : 0.06f);
            for (int q = -1; q <= 1; q += 2) {
                ModelPart f = head.getChild(q > 0 ? "frill_left" : "frill_right");
                f.yRot = q * (-1.35f + 1.15f * s.frill + 0.06f * Mth.sin(s.ageInTicks * 0.3f));
            }
            for (int k = 0; k < links.length; k++) {
                links[k].visible = k * LONG < s.shown * Hunter.GAP;
                Vec3 fore = along(s.line, k * LONG), aft = along(s.line, (k + 1) * LONG), way = fore.subtract(aft);
                // Those before its middle were made to hang the other way, and its middle by its middle.
                int of = k / 2;
                at(links[k], of < 4 ? aft : of == 4 ? fore.lerp(aft, 0.5) : fore);
                links[k].zScale = 0.5f;
                points(links[k], way.lengthSqr() < 1e-5 ? s.way : way);
            }
        }
    }

    private final Body body;

    HunterBody(EntityRendererProvider.Context context) {
        super(context);
        body = Body.of(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected AABB getBoundingBoxForCulling(Hunter e, float partial) {
        return e.getBoundingBox().inflate(76);
    }

    @Override
    public void extractRenderState(Hunter e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.read(e, partial, 40);
        s.hasRedOverlay = e.hurtTime > 0;
        s.frill = e.frill();
        Vec3 at = e.getPosition(partial);
        Vec3[] line = e.line(at, Hunter.LINKS + 1, Hunter.GAP, partial);
        s.shown = s.is(Act.ENDS) ? (int) (Hunter.LINKS * (1 - Math.min(1, s.age / 100))) : Hunter.LINKS;
        for (int k = 0; k < line.length; k++) line[k] = line[k].subtract(at);
        s.line = line;
        Vec3 way = line[0].subtract(line[1]);
        // Coming up under something it goes straight up at it.
        s.way = way.lengthSqr() < 1e-4 ? e.getLookAngle() : way.normalize();
        if (s.is(Act.SPLITS)) s.way = Vec3.directionFromRotation(-10, e.getYRot(partial));
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(s, pose, collector, camera);
        if (s.isInvisible || s.is(Act.WAITS) || s.line.length == 0) return;
        pose.pushPose();
        pose.scale(-SIZE, -SIZE, SIZE);
        collector.submitModel(body, s, pose, body.renderType(SKIN), s.lightCoords, OverlayTexture.pack(0, s.hasRedOverlay), -1, null, s.outlineColor);
        pose.popPose();
    }

    // ---- Its tail, by itself ----

    static final class Tail {
        private static final class End extends EntityModel<FightRenderers.PropState> {
            private final ModelPart[] links;

            private End(ModelPart root, ModelPart[] links) {
                super(root);
                this.links = links;
            }

            @Override
            public void setupAnim(FightRenderers.PropState s) {
                super.setupAnim(s);
                // It leans over to strike, all along it, or swings across.
                boolean flat = (s.state & 1) == 0;
                float hits = s.state < 3 ? -0.25f * Math.min(1, s.age / 14) : 1.15f * Math.min(1, s.since / 3) * (1 - Math.clamp((s.since - 8) / 8, 0, 1));
                float x = 0, y = 0, a = 0;
                // The nearest to its end is the highest.
                for (int k = 0; k < links.length; k++) {
                    links[k].x = flat ? x : 0;
                    links[k].z = flat ? 0 : x;
                    links[k].y = 40 - y;
                    links[k].xRot = 1.5708f + (flat ? 0 : -a);
                    links[k].yRot = 0;
                    links[k].zRot = flat ? a : 0;
                    a += hits / links.length;
                    x += Mth.sin(a) * 20;
                    y += Mth.cos(a) * 20;
                }
            }
        }

        private final End end;

        Tail(EntityRendererProvider.Context context) {
            Map<String, ModelPart> parts = new HashMap<>();
            ModelPart[] links = new ModelPart[6];
            for (int k = 0; k < links.length; k++) {
                parts.put("own_" + k, links[k] = length(context, 8 + k, k == links.length - 1));
                links[k].zScale = 0.5f;
            }
            end = new End(new ModelPart(List.of(), parts), links);
        }

        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.TIDE_HUNTER.get() || !s.kind.equals("tail")) return false;
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(-s.yaw));
            pose.scale(-1.4f, -1.4f, 1.4f);
            collector.submitModel(end, s, pose, end.renderType(SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.popPose();
            return true;
        }
    }

    // ---- The bells, the clapper and the rings ----

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "bell" -> {
                float swing = s.state == 0 ? 0 : 4 * Mth.sin(s.age * 0.08f);
                r.push().move(0, 1.5, 0).tint(0xFF8FA394).stand("oxidized_copper", 0.24, 0.9, 0.24).stand("dark_oak_log", 0.3, 0.12, 1.6).lean(swing);
                bell(r, 0xFF9DB3A2);
                if (s.state > 0) r.push().move(0, -1.35, 0).tint(0xFF6A5A48).round("copper_block", 0.3, 0.34, 0.3).pop();
                r.pop();
            }
            case "clapper" -> {
                r.push().move(0, 0.2, 0).lean(76).tint(0xFFB08A62);
                r.round("copper_block", 0.14, 1.1, 0.14).move(0, -0.55, 0).round("copper_block", 0.36, 0.4, 0.36).pop();
            }
            case "buoy" -> {
                float rung = s.state == 1 && s.since < 30 ? 22 * Mth.sin(s.since * 0.9f) * (1 - s.since / 30) : 0;
                r.push().lean(3 * Mth.sin(s.age * 0.05f)).nod(4 * Mth.sin(s.age * 0.037f));
                r.tint(0xFFB9C0CC).stand("dark_oak_planks", 1.7, 0.5, 1.7).tint(-1);
                for (int k = 0; k < 4; k++) r.push().turn(45 + 90 * k).move(0, 0.4, 0.95).nod(-14).stand("dark_oak_log", 0.14, 2.4, 0.14).pop();
                r.push().move(0, 2.5, 0).stand("dark_oak_planks", 0.7, 0.14, 0.7).lean(rung).size(0.72f, 0.72f, 0.72f);
                bell(r, s.state == 1 ? 0xFF7E8C86 : 0xFFE6D6A0);
                r.pop().pop();
            }
            case "ring" -> {
                float age = s.age;
                r.bright(true);
                for (int n = 0; n < 3; n++) {
                    float t = (age * 0.022f + n / 3f) % 1, wide = (0.6f + 1.1f * s.state) * (0.25f + t), fade = Math.max(0, 1 - age / Hunter.RING) * (1 - t);
                    int a = (int) (255 * Math.min(1, fade * (0.35f + 0.16f * s.state)));
                    if (a < 6) continue;
                    r.tint(a << 24 | 0xE6F0FF);
                    int sides = 16;
                    for (int k = 0; k < sides; k++) {
                        double long1 = 2 * wide * Math.tan(Math.PI / sides);
                        r.push().turn(360f * k / sides).move(0, 0.02 + 0.03 * n, wide).round("quartz_block_top", long1, 0.05, 0.1 + 0.04 * s.state).pop();
                    }
                }
                r.plain();
            }
            default -> {}
        }
    }

    private static void bell(Rig r, int colour) {
        r.tint(colour).push().move(0, -0.4, 0).round("copper_block", 0.6, 0.5, 0.6).pop();
        r.push().move(0, -0.8, 0).round("copper_block", 0.84, 0.5, 0.84).pop();
        r.push().move(0, -1.12, 0).round("copper_block", 1.1, 0.18, 1.1).pop();
    }
}
