package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.AmanuensisAnimations;
import darktorch.client.AmanuensisLeftAnimations;
import darktorch.client.AmanuensisLeftModel;
import darktorch.client.AmanuensisModel;
import darktorch.client.AmanuensisRightAnimations;
import darktorch.client.AmanuensisRightModel;
import darktorch.fight.Amanuensis;
import darktorch.fight.Amanuensis.Act;
import darktorch.fight.Amanuensis.Line;
import darktorch.fight.FightMobs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Amanuensis: its two hands, the clerk they came off, and everything that's written. */
final class AmanuensisBody {
    private AmanuensisBody() {}

    static final Played.Look<Amanuensis> LOOK = new Played.Look<Amanuensis>("hod/amanuensis_right", AmanuensisRightModel::createBodyLayer).sized(1, 1)
            .stands(AmanuensisRightAnimations.IDLE, AmanuensisRightAnimations.IDLE, 1).dies(AmanuensisRightAnimations.DEATH, 44)
            .on(Act.GREETS, AmanuensisRightAnimations.WRITE).on(Act.WRITES, AmanuensisRightAnimations.WRITE).on(Act.ENDS, AmanuensisRightAnimations.WRITE).on(Act.GUARDS, AmanuensisRightAnimations.KNUCKLES)
            .on(Act.SHAKES, AmanuensisRightAnimations.SHAKE, Amanuensis.SHAKE, 1).on(Act.BLOTTED, s -> s.age < 22, AmanuensisRightAnimations.BLOTTED)
            .reads((e, s) -> s.isInvisible = s.is(Act.WAITS));

    // ---- What else has a body ----

    static final class Things {
        private static final ModelLayerLocation CLERK = new ModelLayerLocation(DarkTorchMod.id("fight/amanuensis"), "main"), LEFT = new ModelLayerLocation(DarkTorchMod.id("fight/amanuensis_left"), "main");
        /** How much bigger the clerk is than it was drawn. */
        private static final float TALL = 2.75f;

        private static final class Body extends EntityModel<FightRenderers.PropState> {
            private final KeyframeAnimation[] moves;
            private final AnimationDefinition[] of;

            Body(ModelPart root, AnimationDefinition... of) {
                super(root);
                this.of = of;
                moves = new KeyframeAnimation[of.length];
                for (int k = 0; k < of.length; k++) moves[k] = of[k].bake(root);
            }

            @Override
            public void setupAnim(FightRenderers.PropState s) {
                super.setupAnim(s);
                int is = Math.min(s.state, of.length - 1);
                float in = Math.min(1, s.since / 5), t = (of[is].looping() ? s.age : s.since) / 20, most = of[is].lengthInSeconds();
                moves[is].apply((long) ((of[is].looping() ? t % most : Math.min(t, most)) * 1000), in);
                if (in < 1) moves[0].apply((long) (s.age / 20 % of[0].lengthInSeconds() * 1000), 1 - in);
            }
        }

        private final Body clerk, left;

        Things(EntityRendererProvider.Context context) {
            clerk = new Body(context.bakeLayer(CLERK), AmanuensisAnimations.IDLE, AmanuensisAnimations.READ, AmanuensisAnimations.LOOK, AmanuensisAnimations.DIP, AmanuensisAnimations.WEIGH, AmanuensisAnimations.DEATH);
            left = new Body(context.bakeLayer(LEFT), AmanuensisLeftAnimations.CUP, AmanuensisLeftAnimations.SAG, AmanuensisLeftAnimations.PALM, AmanuensisLeftAnimations.UNSLEEVE, AmanuensisLeftAnimations.IDLE, AmanuensisLeftAnimations.DEATH);
        }

        private static void body(Body of, String skin, float size, FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            Identifier sheet = DarkTorchMod.id("textures/entity/hod/" + skin + ".png"), glow = DarkTorchMod.id("textures/entity/hod/" + skin + "_glow.png");
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            pose.scale(-size, -size, size);
            pose.translate(0, -1.501f, 0);
            collector.submitModel(of, s, pose, of.renderType(sheet), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            collector.order(1).submitModel(of, s, pose, RenderTypes.entityTranslucentEmissive(glow), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.popPose();
        }

        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.AMANUENSIS.get()) return false;
            switch (s.kind) {
                case "figure" -> body(clerk, "amanuensis", TALL, s, pose, collector);
                case "left" -> body(left, "amanuensis_left", 1, s, pose, collector);
                case "words" -> words(s, pose, collector);
                case "number" -> number(s, pose, collector);
                default -> {
                    return false;
                }
            }
            return true;
        }
    }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(Things.CLERK, AmanuensisModel::createBodyLayer);
        event.registerLayerDefinition(Things.LEFT, AmanuensisLeftModel::createBodyLayer);
    }

    // ---- What's written ----

    private static final int INK = 0xFF16131F, WET = 0xFF4A6CFF;

    private static void put(String what, float x, PoseStack pose, SubmitNodeCollector collector, int light, int colour) {
        collector.submitText(pose, x, -4, FormattedCharSequence.forward(what, net.minecraft.network.chat.Style.EMPTY), false, Font.DisplayMode.POLYGON_OFFSET, light, colour, 0, 0);
    }

    /** Laid flat on the page, to be read from in front of the desk. As much of it as has been written, and the last of that still wet. */
    private static void words(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
        if (s.name == null) return;
        Font font = Minecraft.getInstance().font;
        String all = s.name.getString();
        float wide = Math.max(1, font.width(all)), k = (float) (Amanuensis.RIGHT - Amanuensis.LEFT) / wide, done = (s.state & 255) / 200f;
        boolean smeared = (s.state & 256) != 0;
        String shown = font.plainSubstrByWidth(all, Math.round(wide * done)), dry = done >= 1 || smeared ? shown : font.plainSubstrByWidth(all, Math.round(Math.max(0, wide * done - (float) Amanuensis.WET / k)));
        pose.pushPose();
        pose.translate(0, 0.03, 0);
        pose.rotate(Axis.XP.rotationDegrees(-90));
        pose.scale(k, -Math.min(0.17f, k * 2.4f), k);
        put(dry, 0, pose, collector, s.lightCoords, smeared ? 0xFF5A5668 : INK);
        if (shown.length() > dry.length()) put(shown.substring(dry.length()), font.width(dry), pose, collector, 0xF000F0, WET);
        pose.popPose();
        if (!smeared) return;
        Rig r = new Rig();
        r.move(0, 0.045, 0).box("black_concrete", 0, 0, -0.05, 16 * done, 0.01, 0.05);
        r.submit(pose, collector, s.lightCoords, false);
    }

    private static void number(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
        if (s.name == null || (s.state & 255) == 0) return;
        Font font = Minecraft.getInstance().font;
        String all = s.name.getString();
        float wide = Math.max(1, font.width(all)), k = Math.min(0.11f, 5.4f / wide);
        pose.pushPose();
        pose.translate(-wide * k / 2, 0.035, 0);
        pose.rotate(Axis.XP.rotationDegrees(-90));
        pose.scale(k, -k, k);
        put(font.plainSubstrByWidth(all, Math.round(wide * (s.state & 255) / 200f)), 0, pose, collector, 0xF000F0, (s.state & 256) != 0 ? 0xFF5A5668 : INK);
        pose.popPose();
    }

    /** A stroke of ink: its middle, how wide and long, and which way. */
    private static void ink(Rig r, double x, double z, double wide, double run, float turn) {
        r.push().move(x, 0, z).turn(turn).box("black_concrete", -wide / 2, 0, -run / 2, wide / 2, 0.02, run / 2).pop();
    }

    private static void wax(Rig r, double across, double high) {
        for (int k = 0; k < 4; k++) r.push().turn(22.5f * k).stand("red_concrete", across * (k % 2 == 0 ? 0.92 : 0.88), high, across * 0.42).pop();
        for (int k = 0; k < 4; k++) r.push().turn(22.5f * k + 90).stand("red_concrete", across * (k % 2 == 0 ? 0.92 : 0.88), high, across * 0.42).pop();
    }

    /** What's to happen, two blocks across, as somebody who has never seen it would draw it. Up the page is away from whoever reads it. */
    private static void picture(Rig r, Line what) {
        switch (what) {
            case SHELVING, RUN_ON -> {
                for (int n = 0; n < (what == Line.RUN_ON ? 2 : 1); n++) {
                    r.push().move(what == Line.RUN_ON ? n * 0.9 - 0.55 : 0, 0, 0).turn(-24);
                    for (int k = -1; k <= 1; k += 2) ink(r, k * 0.42, 0, 0.09, 1.7, 0);
                    for (int k = 0; k < 4; k++) ink(r, 0, -0.8 + k * 0.53, 0.84, 0.09, 0);
                    for (int k = 0; k < 5; k++) ink(r, -0.28 + k * 0.13, -0.5 + k % 3 * 0.53, 0.07, 0.34, 0);
                    r.pop();
                }
            }
            case SEAL -> {
                wax(r, 1.5, 0.03);
                r.push().move(0, 0.03, 0);
                ink(r, 0, 0, 0.1, 0.8, 0);
                ink(r, 0, 0, 0.1, 0.8, 90);
                r.pop();
            }
            case PRESSING -> {
                ink(r, 0, 0.5, 0.08, 1, 0);
                ink(r, 0.24, 0.62, 0.09, 0.5, -45);
                for (int k = 0; k < 6; k++) r.push().move(0, 0, -0.35).turn(60 * k).box("black_concrete", -0.1, 0, 0.14, 0.1, 0.02, 0.52).pop();
                ink(r, 0, -0.35, 0.2, 0.2, 45);
            }
            case SUMMONS -> {
                ink(r, 0, 0.1, 0.85, 0.75, 0);
                ink(r, 0, -0.5, 0.42, 0.34, 0);
                for (int k = -1; k <= 1; k += 2) {
                    ink(r, k * 0.6, 0.2, 0.2, 1, 0);
                    ink(r, k * 0.24, 0.72, 0.26, 0.5, 0);
                }
            }
            case ENTRY -> {
                for (int k = -1; k <= 1; k += 2) {
                    ink(r, k * 0.4, -0.45, 0.8, 0.07, 0);
                    ink(r, k * 0.4, 0.45, 0.8, 0.07, 0);
                    ink(r, k * 0.8, 0, 0.07, 0.95, 0);
                    for (int l = 0; l < 3; l++) ink(r, k * 0.4, -0.22 + l * 0.22, 0.5, 0.05, 0);
                }
                ink(r, 0, 0, 0.09, 1, 0);
            }
            case SWORD -> {
                ink(r, 0, -0.3, 0.17, 1.2, 0);
                ink(r, 0, 0.32, 0.62, 0.12, 0);
                ink(r, 0, 0.6, 0.12, 0.5, 0);
                ink(r, 0, 0.86, 0.22, 0.14, 0);
            }
            case SHIELD -> {
                ink(r, 0, -0.35, 1.15, 0.65, 0);
                ink(r, 0, 0.12, 0.98, 0.32, 0);
                ink(r, 0, 0.42, 0.66, 0.3, 0);
                ink(r, 0, 0.68, 0.3, 0.24, 0);
            }
            case APPLE -> {
                r.push().move(0, 0, 0.12);
                wax(r, 1.1, 0.025);
                r.pop();
                ink(r, 0.06, -0.6, 0.09, 0.42, -14);
                ink(r, 0.3, -0.6, 0.16, 0.36, -70);
            }
            case FEATHER -> {
                r.push().turn(-32);
                ink(r, 0, 0.1, 0.06, 1.8, 0);
                for (int k = 0; k < 7; k++) for (int side = -1; side <= 1; side += 2) ink(r, side * 0.17, -0.7 + k * 0.17, 0.08, 0.42 - Math.abs(k - 2.5) * 0.03, side * 50);
                r.pop();
            }
            default -> {}
        }
    }

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "picture" -> {
                int what = s.state & 15;
                boolean weighed = what >= Line.SWORD.ordinal() && what <= Line.FEATHER.ordinal(), smeared = (s.state & 256) != 0;
                float in = weighed ? 0.35f + 0.65f * Math.min(1, s.since / 3) : Math.min(1, s.age / 16);
                // It's the right way up to whoever reads the page, whichever way it falls due.
                r.turn(s.yaw).move(0, 0.03, weighed ? -0.6 : 0);
                float size = weighed ? 2.1f * (0.4f + 0.6f * Math.min(1, s.age / 90)) : in;
                r.size(size, 1, size);
                if (smeared) r.tint(0xFF8A8698);
                picture(r, Line.values()[what]);
                r.plain();
            }
            case "wet" -> {
                float t = 0.5f + 0.5f * Mth.sin(s.age * 0.5f);
                r.bright(true).tint((int) (70 + 60 * t) << 24 | 0x6F8CFF).move(0, 0.05, 0).box("white_concrete", -1.5, 0, -0.85, 1.5, 0.02, 0.85).plain();
            }
            case "tick" -> {
                r.bright(true).tint(s.state == 0 ? 0xE04060D8 : 0x704060D8).move(0, 0.03, 0);
                r.box("white_concrete", -1.45, 0, 0.75, 1.45, 0.02, 0.86).box("white_concrete", -1.45, 0, -0.1, -1.32, 0.02, 0.86);
                r.plain();
            }
            case "smear" -> {
                r.tint(0xE8101018);
                for (int k = 0; k < 7; k++) r.push().move(Mth.sin(k * 2.3f) * 1.2, 0.05 + k * 0.002, Mth.cos(k * 1.7f) * 0.35).turn(k * 47).box("white_concrete", -0.5 + k * 0.04, 0, -0.22, 0.6 + k * 0.1, 0.012, 0.2).pop();
                r.plain();
            }
            case "pool" -> {
                float up = Math.min(1, s.age / 8);
                r.tint(0xF00A0A12).size(up, 1, up);
                r.box("white_concrete", -3, 0.01, -2.6, 3, 0.07, 2.6).box("white_concrete", -2.6, 0.01, -3, 2.6, 0.075, 3).plain();
            }
            case "seal" -> {
                boolean square = s.state == 1;
                double across = square ? 6 : 5;
                if (s.flying) {
                    r.move(0, 0.4, 0);
                    r.push().stand("gold_block", across * 0.86, 0.5, across * 0.86).move(0, 0.5, 0).stand("dark_oak_planks", 0.9, 3.4, 0.9).pop();
                } else {
                    float out = Math.min(1, s.since / 4);
                    r.push().size(out, 1, out);
                    wax(r, across, 0.09);
                    r.pop();
                    for (int k = 0; k < 6; k++) r.push().turn(60 * k + 10).move(0, 0.02, across * 0.24).stand("red_concrete", 0.5, 0.14, across * 0.2).pop();
                }
            }
            case "page" -> {
                // All of the ceiling, by the look of it.
                float in = Math.min(1, s.age / 30);
                r.tint((int) (150 * in) << 24 | 0xFFFFFF).box("white_wool", -12, 0, -20, 12, 0.08, 20).plain();
            }
            case "case" -> {
                float lean = s.state == 0 ? 5 * Math.min(1, s.age / 90) + (s.age > 20 ? Mth.sin(s.age * 0.9f) * 0.7f : 0) : 5 + 84 * Math.min(1, s.since * s.since / 81);
                r.nod(lean);
                for (int k = 0; k < 8; k++) {
                    r.push().move(0, k * 2.75, -0.5);
                    r.stand("dark_oak_planks", 3, 0.22, 1).move(0, 0.22, 0);
                    for (int b = -1; b <= 1; b += 2) r.push().move(b * 1.42, 0, 0).stand("dark_oak_planks", 0.16, 2.53, 1).pop();
                    r.move(0, 0, 0.1).stand("bookshelf", 2.7, 1.9, 0.7).pop();
                }
            }
            default -> {}
        }
    }
}
