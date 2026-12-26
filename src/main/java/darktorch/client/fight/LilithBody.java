package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.LilithHandmaidAnimations;
import darktorch.client.LilithHandmaidModel;
import darktorch.client.LilithMonarchAnimations;
import darktorch.client.LilithMonarchModel;
import darktorch.client.LilithMotherAnimations;
import darktorch.client.LilithMotherModel;
import darktorch.client.ScreechOwlAnimations;
import darktorch.client.ScreechOwlModel;
import darktorch.client.abyss.AbyssSky;
import darktorch.fight.FightMobs;
import darktorch.fight.Lilith;
import darktorch.fight.Lilith.Act;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** Lilith in her three bodies, the lights she's seen by, and what her gem looks at. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class LilithBody {
    private LilithBody() {}

    static final Played.Look<Lilith> HANDMAID = new Played.Look<Lilith>("malkuth/lilith_handmaid", LilithHandmaidModel::createBodyLayer).sized(1, 0)
            .stands(LilithHandmaidAnimations.SIT, LilithHandmaidAnimations.SIT, 1)
            .on(Act.POINTS, LilithHandmaidAnimations.POINT, Lilith.LOCKS, 1.1, Lilith.POINT, 1.96, Lilith.POINTED, 3)
            .on(Act.PINCHES, LilithHandmaidAnimations.PINCH, Lilith.PINCH, 0.7).on(Act.BECKONS, LilithHandmaidAnimations.BECKON, Lilith.BECKON, 1)
            .on(Act.BOTH, LilithHandmaidAnimations.BECKON_BOTH, Lilith.BECKON, 1.1).on(Act.CLAPS, LilithHandmaidAnimations.BECKON_BOTH)
            .on(Act.DISMISSES, s -> s.more[1] == 0, LilithHandmaidAnimations.DISMISS, Lilith.DISMISS, 0.8).on(Act.DISMISSES, s -> s.more[1] == 1, LilithHandmaidAnimations.DISMISS_AWAY, Lilith.DISMISS, 0.8)
            .on(Act.DISMISSES, LilithHandmaidAnimations.DISMISS_LAP, Lilith.DISMISS, 0.8).on(Act.CROWNS, LilithHandmaidAnimations.CROWN)
            .on(Act.UNVEILS, s -> s.age < 40, LilithHandmaidAnimations.RISE, 40, 4.2).on(Act.UNVEILS, LilithHandmaidAnimations.UNVEIL, 40, 0, Lilith.UNVEIL, 3.8)
            .reads(LilithBody::read).shape((p, s) -> {
                // She comes up over the edge of the last pit.
                if (s.is(Act.COMES)) p.apply("body").yScale = Mth.clamp((s.age - s.more[2] + 60) / 60, 0.02f, 1);
                // Down over her eyes at a hard blow, and up again by itself.
                float slips = Mth.clamp(s.more[5] / 3, 0, 1) * (1 - Mth.clamp((s.more[5] - 26) / 8, 0, 1));
                if (slips <= 0) return;
                var crown = p.apply("crown");
                crown.y += 3.2f * slips;
                crown.z -= 0.8f * slips;
                crown.xRot += 0.3f * slips;
                crown.zRot += 0.16f * slips;
            });

    /** Which of the Mother's parts show with which of what's lit. The rest of her is only the outline of a woman. */
    private static final List<Set<String>> LIT = List.of(
            Set.of("skirt", "train", "apron", "left_gore", "right_gore", "left_stole", "right_stole", "left_tail", "right_tail", "seed"),
            Set.of("left_forearm", "left_hand", "left_thumb", "left_index", "left_middle", "left_ring", "left_little"),
            Set.of("right_forearm", "right_hand", "right_thumb", "right_index", "right_middle", "right_ring", "right_little"),
            Set.of("mantle", "left_arm", "right_arm", "left_drape", "right_drape", "left_collar", "right_collar"),
            Set.of("hollow", "crown", "left_hair", "right_hair", "left_spire0", "left_spire1", "left_spire2", "right_spire0", "right_spire1", "right_spire2"));

    static final Played.Look<Lilith> MOTHER = new Played.Look<Lilith>("malkuth/lilith_mother", LilithMotherModel::createBodyLayer).sized(1, 0)
            .stands(LilithMotherAnimations.IDLE, LilithMotherAnimations.MOVE, 1)
            .on(Act.REACHES, LilithMotherAnimations.REACH, Lilith.REACH, 1.05, Lilith.RESTS - 12, 1.3, Lilith.RESTS, 2.3)
            .on(Act.TAKES, LilithMotherAnimations.TAKE, Lilith.TAKE, 1.05, Lilith.TAKE + 10, 1.9, Lilith.TAKE + Lilith.HOLDS, 3, Lilith.TAKE + Lilith.HOLDS + 10, 3.6)
            .on(Act.SWEEPS, LilithMotherAnimations.SWEEP, 22, 0.93, Lilith.SWEEP, 1.3).on(Act.HIGH, LilithMotherAnimations.HIGH_SWEEP, 22, 0.84, Lilith.SWEEP, 1.3)
            .on(Act.BLOWS, LilithMotherAnimations.BLOW, Lilith.BLOW, 1.5).on(Act.LABOURS, LilithMotherAnimations.LABOUR).on(Act.EMBRACES, LilithMotherAnimations.EMBRACE, Lilith.EMBRACE, 1.7)
            .on(Act.TENDS, s -> s.more[3] > 0, LilithMotherAnimations.TEND).on(Act.TENDS, LilithMotherAnimations.MOVE)
            .on(Act.CLAPS, LilithMotherAnimations.CROWN).on(Act.CROWNS, LilithMotherAnimations.CROWN).on(Act.CHANGES, LilithMotherAnimations.CHANGE, Lilith.CHANGE, 5.2)
            .reads(LilithBody::read).thin(s -> 0.35f).over(0xFFFFF2DC, (p, s) -> {
                int lit = (int) s.more[0];
                for (int k = 0; k < LIT.size(); k++) for (String name : LIT.get(k)) p.apply(name).skipDraw = (lit & 1 << k) == 0;
            });

    static final Played.Look<Lilith> MONARCH = new Played.Look<Lilith>("malkuth/lilith_monarch", LilithMonarchModel::createBodyLayer).sized(1, 0)
            .stands(LilithMonarchAnimations.FLY, LilithMonarchAnimations.FLY, 0).dies(LilithMonarchAnimations.DEATH, Lilith.DYING)
            .on(Act.STOOPS, s -> s.age < Lilith.STRIP + 8, LilithMonarchAnimations.STOOP, Lilith.STRIP, 1.2).on(Act.STOOPS, LilithMonarchAnimations.LOW)
            .on(Act.GLIDES, LilithMonarchAnimations.GLIDE).on(Act.PERCHES, s -> s.age >= Lilith.PERCH, LilithMonarchAnimations.PERCH).on(Act.PELLETS, LilithMonarchAnimations.PELLET, 16, 1.12)
            .on(Act.LISTENS, s -> s.age > 14, LilithMonarchAnimations.LISTEN, 14, 0, Lilith.LISTEN, 5)
            .reads(LilithBody::read).shape((p, s) -> {
                // Her head goes the way her gem looks, whatever the rest of her does.
                if (s.is(Act.PERCHES) && s.age >= Lilith.PERCH) {
                    p.apply("head").yRot = (float) Math.toRadians(s.more[4] - s.bodyRot);
                    p.apply("head").xRot = 0.35f;
                    p.apply("head").zRot = 0;
                }
            });

    private static void read(Lilith e, FightState s) {
        int lit = 0;
        for (int k = 0; k < 5; k++) if (e.shows(k)) lit |= 1 << k;
        s.more[0] = lit;
        s.more[1] = e.variant();
        s.more[2] = e.takes();
        s.more[3] = e.stooped() ? 1 : 0;
        s.more[5] = e.slipped();
        s.more[4] = e.looks(s.age - Lilith.PERCH);
        s.isInvisible |= s.is(Act.COMES) && s.age < e.takes() - 60 || s.dying >= 1;
        if (s.form == 1) s.hasRedOverlay = false;
        // What she's about to do can just be made out, whatever's lit.
        s.lightCoords = LightCoordsUtil.pack(Math.max(LightCoordsUtil.block(s.lightCoords), s.form == 0 ? 9 : s.form == 1 ? 10 : 13), LightCoordsUtil.sky(s.lightCoords));
    }

    static final class Three extends EntityRenderer<Lilith, FightState> {
        private final List<Played<Lilith>> bodies;

        Three(EntityRendererProvider.Context context) {
            super(context);
            bodies = List.of(new Played<>(context, HANDMAID), new Played<>(context, MOTHER), new Played<>(context, MONARCH));
        }

        @Override
        public FightState createRenderState() {
            return new FightState();
        }

        @Override
        protected AABB getBoundingBoxForCulling(Lilith e, float partial) {
            return e.getBoundingBox().inflate(24);
        }

        @Override
        public void extractRenderState(Lilith e, FightState s, float partial) {
            bodies.get(Math.clamp(e.form(), 0, 2)).extractRenderState(e, s, partial);
        }

        @Override
        public void submit(FightState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            bodies.get(Math.clamp(s.form, 0, 2)).submit(s, pose, collector, camera);
        }
    }

    // ---- Her owls ----

    private static final ModelLayerLocation OWL = new ModelLayerLocation(DarkTorchMod.id("fight/screech_owl"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(OWL, ScreechOwlModel::createBodyLayer);
    }

    static final class Owls {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/malkuth/screech_owl.png");

        private static final class Body extends EntityModel<FightRenderers.PropState> {
            private final KeyframeAnimation flies;

            Body(ModelPart root) {
                super(root);
                flies = ScreechOwlAnimations.FLY.bake(root);
            }

            @Override
            public void setupAnim(FightRenderers.PropState s) {
                super.setupAnim(s);
                flies.apply((long) (s.age / 20 % ScreechOwlAnimations.FLY.lengthInSeconds() * 1000), 1);
            }
        }

        private final Body body;

        Owls(EntityRendererProvider.Context context) {
            body = new Body(context.bakeLayer(OWL));
        }

        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.LILITH.get() || !s.kind.equals("owl")) return false;
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            pose.scale(-1.3f, -1.3f, 1.3f);
            pose.translate(0, -1.501f, 0);
            // It's seen even where nothing is lit, since it's all the warning there is.
            collector.submitModel(body, s, pose, body.renderType(SKIN), 0xF000F0, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.popPose();
            return true;
        }
    }

    // ---- What stands about ----

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "candle" -> {
                int how = s.state & 3;
                double tall = 0.25 + 0.11 * (s.state >> 4 & 15);
                r.stand("deepslate_tiles", 0.9, 0.12, 0.9).tint(0xFFE9DDC4).push().move(0, 0.12, 0).stand("white_concrete", 0.34, tall, 0.34);
                // It has run down the sides of itself.
                for (int k = 0; k < 4; k++) r.push().turn(k * 90 + 20).move(0, 0, 0.17).stand("white_concrete", 0.1, tall * (0.35 + 0.15 * (k * 7 % 4)), 0.08).pop();
                r.move(0, tall, 0).tint(0xFF201814).stand("black_concrete", 0.04, 0.12, 0.04).plain();
                if (how == Lilith.BURNS || how == Lilith.FLARES) flame(r, s, how == Lilith.FLARES ? 2.3f : 1);
                else if (how == Lilith.SMOULDERS) r.bright(true).tint(0xFFFF6A28).move(0, 0.1, 0).round("white_concrete", 0.05, 0.05, 0.05).plain();
                r.pop();
            }
            case "stub" -> {
                // Bones and fur, and a light in it that she hasn't quite eaten.
                r.tint(0xFF4A3C34).push().turn(20).stand("mud", 0.9, 0.35, 0.7).turn(50).move(0.1, 0.1, 0).stand("mud", 0.6, 0.4, 0.5).pop();
                r.tint(0xFFE0D6C0).push().turn(-30).move(0.2, 0.3, 0.1).lean(24).round("white_concrete", 0.7, 0.07, 0.07).turn(70).round("white_concrete", 0.5, 0.06, 0.06).pop().plain();
                r.push().move(0, 0.42, 0);
                flame(r, s, 1.2f);
                r.pop();
            }
            case "pellet" -> r.tint(0xFF4A3C34).push().turn(s.age * 24).nod(s.age * 31).round("mud", 0.7, 0.55, 0.55).pop().plain();
            case "coal" -> {
                // It dims as her time runs out.
                float left = s.state / 100f, beat = 0.85f + 0.15f * Mth.sin(s.age * (0.12f + 0.3f * (1 - left)));
                // The jar that called her, let into the altar up to its belly, its neck broken out and its lead run down over it.
                String brass = "gold_block", lead = "iron_block";
                r.push().move(0, -0.02, 0).tint(0xFF8C6A3A).stand(brass, 0.42, 0.07, 0.42).move(0, 0.06, 0).tint(0xFFA07A42).stand(brass, 0.56, 0.1, 0.56).plain().move(0, 0.09, 0).stand("darktorch:sealed_jar_letters", 0.69, 0.42, 0.69)
                        .tint(0xFFC49A5C).move(0, 0.41, 0).stand(brass, 0.58, 0.07, 0.58);
                // What's left of its neck: eight pieces, some of them gone nearly to the shoulder.
                for (int k = 0; k < 8; k++) r.push().turn(k * 45).move(0, 0.06, 0.21).nod(-9 - k * 5 % 11).tint(k % 3 == 0 ? 0xFFA07A42 : 0xFFCCA468).stand(brass, 0.15, 0.04 + 0.035 * (k * 3 % 4), 0.05).pop();
                r.tint(0xFF7C828C);
                for (int k = 0; k < 5; k++) r.push().turn(k * 72 + 20).move(0, 0.075, 0.27).hang(lead, 0.07 + 0.03 * (k % 2), 0.1 + 0.07 * (k * 2 % 5), 0.06).pop();
                r.pop().plain();
                // The coal: a heap of lumps in its mouth, which go out from the outside in.
                for (int k = 0; k < 9; k++) {
                    float hot = Mth.clamp((left * 9 - (8 - k)) * 0.5f + 0.5f, 0, 1) * beat * (0.45f + 0.55f * left);
                    double out = k == 8 ? 0 : k < 5 ? 0.17 : 0.09, size = k == 8 ? 0.2 : 0.13 + 0.02 * (k * 5 % 4);
                    r.push().turn(k * 76 + 10).move(0, k == 8 ? 0.72 : k < 5 ? 0.6 : 0.67, out).nod(k * 47 % 60).lean(k * 31 % 50);
                    // Every other lump has burned through, and those are what tell how long she has.
                    if (hot > 0.04f && k % 2 == 0) r.bright(true).tint(0xFF000000 | (int) (70 + 185 * hot) << 16 | (int) (14 + 150 * hot * hot) << 8 | (int) (8 + 50 * hot * hot)).round("white_concrete", size, size * 0.85, size);
                    else if (hot > 0.04f) r.bright(true).tint(0xFF000000 | (int) (90 + 165 * hot) << 16 | (int) (60 + 195 * hot) << 8 | (int) (50 + 205 * hot)).round("magma", size, size * 0.85, size);
                    else r.tint(0xFF8A8078).round("coal_block", size, size * 0.85, size);
                    r.plain().pop();
                }
            }
            default -> {}
        }
    }

    private static void flame(Rig r, FightRenderers.PropState s, float big) {
        float a = 1 + 0.16f * Mth.sin(s.age * 0.41f + s.seed), b = 1 + 0.12f * Mth.sin(s.age * 0.77f + s.seed * 2);
        r.bright(true).push().size(big, big, big).turn(s.age * 3 + s.seed);
        r.tint(0x90FF8A2C).stand("white_concrete", 0.17 * b, 0.46 * a, 0.17 * b).tint(0xE0FFD98A).move(0, 0.02, 0).stand("white_concrete", 0.09, 0.3 * a, 0.09).pop().plain();
    }

    // ---- How far the lights go, and where she looks ----

    /** Her on this screen, or null. */
    static @org.jspecify.annotations.Nullable Lilith her() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return null;
        return HERE != null && !HERE.isRemoved() && HERE.level() == mc.level ? HERE : null;
    }

    private static @org.jspecify.annotations.Nullable Lilith HERE;

    static void here(@org.jspecify.annotations.Nullable Lilith l) {
        HERE = l;
    }

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Lilith l = her();
        if (l == null || l.act() == Act.WAITS || l.act() == Act.COMES || l.deathTime > 0) return;
        Minecraft mc = Minecraft.getInstance();
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double floor = l.ground();
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (p, out) -> {
            // The edge of what somebody's own light counts for.
            for (var q : mc.level.players()) if (l.form() < 2 && !l.quenched() && !q.isSpectator() && darktorch.abyss.Tiferet.carriesLight(q)) ring(p, out, q.getPosition(part), eye, 7, 0xFFC888, 0.3f);
            if (l.act() == Act.PERCHES && l.age(part) > Lilith.PERCH) beam(p, out, l.getPosition(part), floor, l.looks(l.age(part) - Lilith.PERCH), eye);
        });
    }

    private static void ring(PoseStack.Pose p, VertexConsumer out, Vec3 at, Vec3 eye, double r, int colour, float much) {
        int n = 56, cr = colour >> 16 & 255, cg = colour >> 8 & 255, cb = colour & 255;
        double[] y = new double[n + 1];
        for (int k = 0; k <= n; k++) y[k] = height(at.x + Math.sin(Math.PI * 2 * k / n) * r, at.y + 1.5, at.z + Math.cos(Math.PI * 2 * k / n) * r, 5);
        for (int k = 0; k < n; k++) {
            if (Math.abs(y[k] - y[k + 1]) > 0.9) continue;
            double a = Math.PI * 2 * k / n, b = Math.PI * 2 * (k + 1) / n, in = r - 0.5;
            corner(p, out, at.x + Math.sin(a) * in, y[k], at.z + Math.cos(a) * in, eye, cr, cg, cb, 0);
            corner(p, out, at.x + Math.sin(a) * r, y[k], at.z + Math.cos(a) * r, eye, cr, cg, cb, much);
            corner(p, out, at.x + Math.sin(b) * r, y[k + 1], at.z + Math.cos(b) * r, eye, cr, cg, cb, much);
            corner(p, out, at.x + Math.sin(b) * in, y[k + 1], at.z + Math.cos(b) * in, eye, cr, cg, cb, 0);
        }
    }

    private static double height(double x, double y, double z, int down) {
        var level = Minecraft.getInstance().level;
        BlockPos.MutableBlockPos p = BlockPos.containing(x, y, z).mutable();
        for (int k = 0; k < down; k++, p.move(0, -1, 0)) {
            var shape = level.getBlockState(p).getCollisionShape(level, p);
            if (!shape.isEmpty()) return p.getY() + shape.max(net.minecraft.core.Direction.Axis.Y) + 0.06;
        }
        return y - 1.44;
    }

    /** What her gem looks along: a lane of light on the ground, and the light on its way there. */
    private static void beam(PoseStack.Pose p, VertexConsumer out, Vec3 from, double floor, float yaw, Vec3 eye) {
        Vec3 way = Vec3.directionFromRotation(0, yaw), side = new Vec3(way.z, 0, -way.x);
        double half = Lilith.BEAM_WIDE / 2;
        Vec3 gem = new Vec3(from.x, from.y + 4.6, from.z).add(way.scale(2.4));
        int steps = 20;
        double[][] y = new double[steps + 1][3];
        for (int k = 0; k <= steps; k++) for (int j = 0; j < 3; j++) {
            Vec3 at = from.add(way.scale(Lilith.BEAM * k / steps)).add(side.scale((j - 1) * half));
            y[k][j] = height(at.x, floor + 5.5, at.z, 8);
        }
        for (int k = 0; k < steps; k++) for (int j = 0; j < 2; j++) {
            double d0 = Lilith.BEAM * k / steps, d1 = Lilith.BEAM * (k + 1) / steps;
            if (d0 < 2) continue;
            float a0 = (float) (0.42 * (1 - d0 / Lilith.BEAM * 0.6)), a1 = (float) (0.42 * (1 - d1 / Lilith.BEAM * 0.6));
            double s0 = (j - 1) * half, s1 = j * half;
            double[][] c = {{d0, s0, y[k][j], j == 0 ? a0 * 0.5 : a0}, {d1, s0, y[k + 1][j], j == 0 ? a1 * 0.5 : a1}, {d1, s1, y[k + 1][j + 1], j == 0 ? a1 : a1 * 0.5}, {d0, s1, y[k][j + 1], j == 0 ? a0 : a0 * 0.5}};
            for (double[] q : c) {
                Vec3 at = from.add(way.scale(q[0])).add(side.scale(q[1]));
                corner(p, out, at.x, q[2], at.z, eye, 255, 226, 160, (float) q[3]);
            }
        }
        // Two sheets of it in the air, from the gem to either edge.
        for (int s = -1; s <= 1; s += 2) {
            Vec3 near = from.add(way.scale(3)).add(side.scale(s * half)), far = from.add(way.scale(Lilith.BEAM)).add(side.scale(s * half));
            corner(p, out, gem.x, gem.y, gem.z, eye, 255, 226, 160, 0.3f);
            corner(p, out, gem.x, gem.y, gem.z, eye, 255, 226, 160, 0.3f);
            corner(p, out, near.x, floor, near.z, eye, 255, 226, 160, 0.1f);
            corner(p, out, far.x, floor, far.z, eye, 255, 226, 160, 0);
        }
    }

    private static void corner(PoseStack.Pose p, VertexConsumer out, double x, double y, double z, Vec3 eye, int r, int g, int b, float a) {
        AbyssSky.vertex(p, out, x - eye.x, y - eye.y, z - eye.z, r, g, b, a);
    }
}
