package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.EelMotherModel;
import darktorch.fight.EelMother;
import darktorch.fight.EelMother.Act;
import darktorch.fight.FightMobs;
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

/** The Eel-mother, each length of her wherever her head has been, and her egg. */
final class EelBody extends EntityRenderer<EelMother, EelBody.State> {
    private static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("eel_mother_fight"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/yesod/eel_mother.png");
    /** Her lengths from the neck back, each drawn twice at half as long: she has to go down a hatch. */
    private static final String[] LENGTHS = {"front_3", "front_2", "front_1", "middle", "back_1", "back_2", "back_3", "back_4", "back_5", "back_6", "back_7", "back_8"};
    private static final int MIDDLE = 3, LINKS = LENGTHS.length * 2;
    private static final double LONG = 42 / 16.0 / 2, UP = 1.15;

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, EelMotherModel::createBodyLayer);
    }

    static final class State extends FightState {
        Vec3[] line = {};
        Vec3 way = new Vec3(0, 0, 1);
        boolean holds;
    }

    private static ModelPart length(EntityRendererProvider.Context context, int of, boolean last) {
        var parts = context.bakeLayer(LAYER).createPartLookup();
        for (String other : LENGTHS) if (!other.equals(LENGTHS[of])) parts.apply(other).visible = false;
        parts.apply("head").visible = false;
        parts.apply("tip").visible = last;
        parts.apply("tip").zScale = 2;
        ModelPart p = parts.apply(LENGTHS[of]);
        p.zScale = 0.5f;
        return p;
    }

    private static void points(ModelPart p, Vec3 way) {
        double flat = way.horizontalDistance();
        p.xRot = (float) -Math.atan2(way.y, flat);
        p.yRot = flat < 1e-4 ? 0 : (float) Math.atan2(way.x, -way.z);
        p.zRot = 0;
    }

    private static void at(ModelPart p, Vec3 at) {
        p.x = (float) (-at.x * 16);
        p.y = (float) (-(at.y + UP) * 16);
        p.z = (float) (at.z * 16);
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
            for (int k = 0; k < LINKS; k++) parts.put("own_" + k, links[k] = length(context, k / 2, k == LINKS - 1));
            return new Body(new ModelPart(List.of(), parts), head, links);
        }

        @Override
        public void setupAnim(State s) {
            super.setupAnim(s);
            if (s.line.length <= LINKS) return;
            at(head, s.line[0]);
            points(head, s.way);
            float a = s.age, jaw = 0.08f + 0.04f * Mth.sin(s.ageInTicks * 0.08f), inner = 0;
            if (s.is(Act.LUNGES)) {
                jaw = a < EelMother.LUNGE ? 0.25f * a / EelMother.LUNGE : a < EelMother.BITES ? 1 : 0.4f + 0.1f * Mth.sin(a * 0.8f);
                // The second jaws, up her throat and out and back.
                inner = Math.max(0, 1 - Math.abs(a - EelMother.INNER) / 6);
                jaw += inner * 0.45f;
            } else if (s.holds) jaw = 0.6f;
            else if (s.is(Act.FETCHES)) jaw = 0.75f;
            else if (s.is(Act.DROPS)) jaw = 1 - Math.min(0.8f, a / 28);
            else if (s.dying >= 0) jaw = 0.7f * Math.max(0.2f, 1 - s.dying * 1.5f);
            head.getChild("jaw").xRot = jaw;
            ModelPart in = head.getChild("inner");
            in.z -= 24 * inner;
            in.getChild("inner_jaw").xRot = inner * 0.6f;
            head.getChild("egg").visible = s.holds;
            // On her side, and over a little, when there's no more of it.
            float over = s.dying < 0 ? 0 : Math.min(1.3f, s.dying * 2.7f);
            head.zRot = over;
            for (int k = 0; k < LINKS; k++) {
                Vec3 fore = s.line[k], aft = s.line[k + 1], way = fore.subtract(aft);
                int of = k / 2;
                at(links[k], of < MIDDLE ? aft : of == MIDDLE ? fore.lerp(aft, 0.5) : fore);
                points(links[k], way.lengthSqr() < 1e-5 ? s.way : way);
                links[k].zRot = over;
            }
        }
    }

    private final Body body;

    EelBody(EntityRendererProvider.Context context) {
        super(context);
        body = Body.of(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected AABB getBoundingBoxForCulling(EelMother e, float partial) {
        return e.getBoundingBox().inflate(34);
    }

    @Override
    public void extractRenderState(EelMother e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.read(e, partial, 90);
        s.hasRedOverlay = e.hurtTime > 0 && s.dying < 0;
        s.holds = e.holds();
        Vec3 at = e.getPosition(partial);
        Vec3[] line = e.line(at, LINKS + 1, LONG);
        for (int k = 0; k < line.length; k++) line[k] = line[k].subtract(at);
        s.line = line;
        Vec3 way = line[0].subtract(line[1]);
        s.way = way.lengthSqr() < 1e-4 || !s.is(Act.RACES) ? Vec3.directionFromRotation((float) -Math.toDegrees(Math.atan2(way.y, Math.max(0.3, way.horizontalDistance()))) * 0.6f, e.getYRot(partial)) : way.normalize();
        // Her neck's up on the boards with it.
        if (s.is(Act.FETCHES) && s.age > 20) s.way = s.way.add(0, 0.3, 0).normalize();
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(s, pose, collector, camera);
        if (s.isInvisible || s.is(Act.WAITS) || s.line.length == 0) return;
        pose.pushPose();
        pose.scale(-1, -1, 1);
        collector.submitModel(body, s, pose, body.renderType(SKIN), s.lightCoords, OverlayTexture.pack(0, s.hasRedOverlay), -1, null, s.outlineColor);
        pose.popPose();
    }

    /** The end of her, up through a grating. */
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
                float up = Math.min(1, s.age / 3) * (1 - Math.clamp((s.age - 10) / 8, 0, 1)), y = 58 * (1 - up), x = 0, a = 0.1f * Mth.sin(s.age * 0.6f);
                for (ModelPart l : links) {
                    l.x = x;
                    l.y = y;
                    l.z = 0;
                    l.xRot = 1.5708f;
                    l.yRot = 0;
                    l.zRot = a;
                    x += Mth.sin(a) * 21;
                    y -= Mth.cos(a) * 21;
                    a += 0.12f * Mth.sin(s.age * 0.5f);
                }
            }
        }

        private final End end;

        Tail(EntityRendererProvider.Context context) {
            Map<String, ModelPart> parts = new HashMap<>();
            ModelPart[] links = new ModelPart[3];
            for (int k = 0; k < links.length; k++) parts.put("own_" + k, links[k] = length(context, 9 + k, k == links.length - 1));
            end = new End(new ModelPart(List.of(), parts), links);
        }

        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.EEL_MOTHER.get() || !s.kind.equals("tail")) return false;
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(-s.yaw));
            pose.scale(-0.85f, -0.85f, 0.85f);
            collector.submitModel(end, s, pose, end.renderType(SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.popPose();
            return true;
        }
    }

    // ---- The egg, the others, the levers and the slick ----

    private static void egg(Rig r, float size) {
        r.push().size(size, size, size);
        for (int k = 0; k < 2; k++) r.push().turn(45 * k).tint(k == 0 ? 0xFFE6EEF2 : 0xFFCBD8E0).round("quartz_block_top", 0.62, 0.86, 0.62).round("quartz_block_top", 0.84, 0.56, 0.84).pop();
        r.tint(0xFFF8FCFF).round("quartz_block_top", 0.44, 0.96, 0.44).pop().plain();
    }

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "egg" -> {
                // In her mouth it's hers to draw.
                if (s.state == 2) return;
                r.push().move(0, 0.48, 0);
                if (!s.flying) r.lean(2 * Mth.sin(s.age * 0.07f));
                egg(r, 1);
                r.pop();
                if (s.state != 3) return;
                // The net it hung up in, on two poles.
                r.tint(0xFF9A8F78);
                for (int side : new int[] {-1, 1}) r.push().move(side * 1.5, -0.7, 0).stand("stripped_spruce_log", 0.14, 2.6, 0.14).pop();
                for (int k = -5; k <= 5; k++) {
                    double sag = 0.022 * k * k;
                    r.push().move(k * 0.28, 0.3 + sag, 0).round("brown_wool", 0.3, 0.04, 0.05).pop();
                    r.push().move(k * 0.28, 0.3 + sag, 0).round("brown_wool", 0.03, 0.04, 1).pop();
                }
                for (int side : new int[] {-1, 1}) for (int k = -3; k <= 3; k++) r.push().move(k * 0.28, 0.32 + 0.022 * k * k, side * 0.46).round("brown_wool", 0.3, 0.04, 0.05).pop();
                r.plain();
            }
            case "clutch" -> {
                for (int k = 0; k < 9; k++) {
                    double a = k * 2.4, d = 0.62 * Math.sqrt(k);
                    r.push().move(Math.cos(a) * d * 1.3, 0.42, Math.sin(a) * d * 0.7).turn(k * 50).lean(k % 3 * 8 - 8);
                    egg(r, 0.86f + k % 3 * 0.07f);
                    r.pop();
                }
            }
            case "lever" -> {
                float to = s.state == 0 ? 0 : Math.min(1, s.since / 5);
                r.tint(0xFFB8B0A0).push().stand("stripped_spruce_log", 0.3, 0.9, 0.3).move(0, 0.85, 0).lean(-38 + 76 * to).tint(s.state == 2 ? 0xFF7C8880 : 0xFFD8E8DC).stand("oxidized_copper", 0.1, 0.8, 0.1).move(0, 0.8, 0).round("oxidized_copper", 0.2, 0.2, 0.2).pop().plain();
            }
            case "slick" -> {
                float in = Math.min(1, s.age / 8);
                r.tint((int) (150 * in) << 24 | 0xD4E4EA);
                for (int k = 0; k < 3; k++) r.push().turn(s.yaw + 60 * k).move(0, 0.012 + 0.004 * k, 0).round("packed_ice", 1.5, 0.016, 2.5).pop();
                r.plain();
            }
            default -> {}
        }
    }
}
