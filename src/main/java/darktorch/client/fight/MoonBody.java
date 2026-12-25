package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.MoonDogAnimations;
import darktorch.client.MoonDogModel;
import darktorch.client.MoonManAnimations;
import darktorch.client.MoonManModel;
import darktorch.fight.FightMobs;
import darktorch.fight.MoonMan;
import darktorch.fight.MoonMan.Act;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Man in the Moon, as much of him as is lit, with his sticks and his dog and the fire that calls him. */
final class MoonBody {
    private MoonBody() {}

    /** Which quarters show, in the order of {@link MoonMan#LANTERN} and the rest; whether the dog's with him; and how many sticks he has. All in one number. */
    private static int packed(MoonMan e) {
        int all = e.dogged() ? 16 : 0;
        for (int q = 0; q < 4; q++) if (e.lit(q)) all |= 1 << q;
        return all | e.sticks() << 8;
    }

    static final Played.Look<MoonMan> LOOK = new Played.Look<MoonMan>("yesod/moon_man", MoonManModel::createBodyLayer).sized(1, 1.4)
            .stands(MoonManAnimations.IDLE, MoonManAnimations.MOVE, 1.1).dies(MoonManAnimations.DEATH, 92)
            .on(Act.COMES, MoonManAnimations.MOVE).on(Act.GATHERS, MoonManAnimations.GATHER, MoonMan.GATHER, 0.8)
            .on(Act.HOODS, MoonManAnimations.HOOD, MoonMan.HOOD, 2.5).on(Act.TIDES, MoonManAnimations.HIGH, MoonMan.TIDE, 1.9)
            .on(Act.SWINGS, MoonManAnimations.SWING, MoonMan.SWING, 1.02).on(Act.REACHES, MoonManAnimations.SWING, MoonMan.REACH, 1.02)
            .on(Act.WHISTLES, MoonManAnimations.WHISTLE, MoonMan.BARK, 0.6).on(Act.POINTS, MoonManAnimations.WHISTLE, MoonMan.POINT, 1.2)
            .on(Act.CASTS, MoonManAnimations.CAST, MoonMan.CAST, 0.9).on(Act.DROPS, MoonManAnimations.DOWN, MoonMan.DROP, 1.85, MoonMan.BARE, 6.05, MoonMan.DROP_ENDS, 6.8)
            .on(Act.HOOKS, MoonManAnimations.HOOK, MoonMan.HOOK, 1.12).on(Act.BUTTS, MoonManAnimations.BUTT, MoonMan.BUTT, 0.5)
            .on(Act.LOOKS, MoonManAnimations.LOOK_UP, MoonMan.LOOK, 3.4).on(Act.SITS, MoonManAnimations.DEATH, 60, 3.5, MoonMan.SIT, 4.6)
            .reads((e, s) -> {
                s.isInvisible = s.is(Act.WAITS) || s.is(Act.UNSEEN) || (packed(e) & 15) == 0 && s.dying < 0;
                s.more[0] = packed(e);
                // He's lit by what he's lit by.
                s.lightCoords = 0xF000F0;
            }).shape((parts, s) -> {
                boolean all = s.dying >= 0;
                int is = (int) s.more[0], has = is >> 8 & 15;
                parts.apply("lantern_arm").visible = all || (is & 1) != 0;
                parts.apply("skull").visible = all || (is & 2) != 0;
                parts.apply("fork_arm").visible = all || (is & 4) != 0;
                parts.apply("back").visible = all || (is & 8) != 0;
                parts.apply("dog").visible = (is & 16) != 0;
                for (int k = 0; k < 4; k++) parts.apply("bush_" + k).visible = has > k * 3;
                parts.apply("bundle").visible = has > 0;
            }).thin(s -> Math.clamp((s.dying - 0.7f) * 3, 0f, 0.9f));

    // ---- The dog, by itself ----

    static final class Dog {
        private static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("fight/moon_man_dog"), "main");
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/yesod/moon_dog.png");

        private static final class Body extends EntityModel<FightRenderers.PropState> {
            private final KeyframeAnimation run, idle;

            Body(ModelPart root) {
                super(root);
                run = MoonDogAnimations.RUN.bake(root);
                idle = MoonDogAnimations.IDLE.bake(root);
            }

            @Override
            public void setupAnim(FightRenderers.PropState s) {
                super.setupAnim(s);
                if (s.flying) run.apply((long) (s.age * 50) % 500, 1);
                else idle.apply((long) (s.age * 50) % 4000, 1);
            }
        }

        private final Body body;

        Dog(EntityRendererProvider.Context context) {
            body = new Body(context.bakeLayer(LAYER));
        }

        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.MOON_MAN.get() || !s.kind.equals("dog")) return false;
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            pose.scale(-1.15f, -1.15f, 1.15f);
            pose.translate(0, -1.501f, 0);
            collector.submitModel(body, s, pose, body.renderType(SKIN), 0xF000F0, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.popPose();
            return true;
        }
    }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(Dog.LAYER, MoonDogModel::createBodyLayer);
    }

    // ---- The wood and the fire ----

    private static void thorny(Rig r, double long1, double thick) {
        r.tint(0xFF6E5A50).round("dark_oak_log", thick, thick, long1);
        for (int k = 0; k < 6; k++) r.push().move(0, 0, (k - 2.5) * long1 / 6.5).lean(k * 67).move(0, thick * 0.9, 0).round("dark_oak_log", thick * 0.35, thick * 1.7, thick * 0.35).pop();
    }

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "stick" -> {
                r.push().turn(s.yaw).move(0, 0.12, 0);
                if (s.flying) r.nod(s.age * 40);
                thorny(r, 1.7, 0.13);
                r.pop();
                if (s.state == 1) {
                    // A brake of it, three across.
                    float up = Math.min(1, s.since / 12);
                    for (int k = 0; k < 11; k++) {
                        double a = k * 2.4, d = 0.36 * Math.sqrt(k) * 1.2;
                        r.push().move(Math.cos(a) * d, 0.1 + 0.42 * up * (1 - d / 2.4), Math.sin(a) * d).turn(k * 71).nod(-62 + k % 4 * 22).size(up, up, up);
                        thorny(r, 1.7, 0.1);
                        r.pop();
                    }
                }
                r.plain();
            }
            case "fire" -> {
                r.tint(0xFFC8C2D8);
                for (int k = 0; k < 8; k++) r.push().turn(45 * k).move(0, 0.16, 0.62).round("polished_deepslate", 0.52, 0.32, 0.22).pop();
                r.plain();
                for (int k = 0; k < Math.min(9, s.state); k++) {
                    r.push().turn(40 * k).move(0, 0.24 + k % 3 * 0.08, 0.16).nod(24);
                    r.stand("stripped_oak_log", 0.09, 0.5, 0.09).pop();
                }
                if (s.state < MoonMan.FIRE) return;
                r.bright(true);
                for (int k = 0; k < 5; k++) {
                    float t = (s.age * 0.05f + k * 0.2f) % 1;
                    r.push().turn(72 * k + s.age * 2).move(0.14, 0.25 + t * 1.1, 0).tint((int) (230 * (1 - t)) << 24 | 0xFFE7B0).round("yellow_stained_glass", 0.42 * (1 - t * 0.7), 0.4, 0.42 * (1 - t * 0.7)).pop();
                }
                // What he comes down.
                for (int k = 0; k < 14; k++) {
                    float t = (s.age * 0.006f + k / 14f) % 1;
                    r.push().move(Mth.sin(k * 2 + s.age * 0.02f) * t * 0.9, 1.4 + t * 16, Mth.cos(k * 3 + s.age * 0.017f) * t * 0.7).turn(k * 40 + s.age).tint((int) (90 * (1 - t) * Math.min(1, t * 8)) << 24 | 0xDCE4F2).round("white_stained_glass", 0.7 + t * 1.6, 0.9, 0.7 + t * 1.6).pop();
                }
                r.plain();
            }
            default -> {}
        }
    }
}
