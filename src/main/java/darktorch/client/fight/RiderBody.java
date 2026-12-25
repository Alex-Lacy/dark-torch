package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.RedRiderAnimations;
import darktorch.client.RedRiderModel;
import darktorch.client.SwordCrowAnimations;
import darktorch.client.SwordCrowModel;
import darktorch.fight.FightMobs;
import darktorch.fight.RedRider;
import darktorch.fight.RedRider.Act;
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

/** The Red Rider and his horse, the flames along his sword, and the crows that come down by whoever's at peace. */
final class RiderBody {
    private RiderBody() {}

    static final Played.Look<RedRider> LOOK = new Played.Look<RedRider>("gevurah/red_rider", RedRiderModel::createBodyLayer).sized(1.05, 1.2)
            .stands(RedRiderAnimations.IDLE, RedRiderAnimations.WALK, 1)
            .on(Act.ARRIVES, RedRiderAnimations.RIDE_RIGHT).on(Act.CIRCUIT, RiderBody::left, RedRiderAnimations.RIDE_LEFT, 40, 1.4).on(Act.CIRCUIT, RedRiderAnimations.RIDE_RIGHT, 40, 1.4)
            .on(Act.REARS, s -> s.age < RedRider.SALUTE, RedRiderAnimations.SALUTE, RedRider.SALUTE, 1).on(Act.REARS, RiderBody::left, RedRiderAnimations.REAR_LEFT, RedRider.SALUTE, 0.1, RedRider.REAR, 1.3).on(Act.REARS, RedRiderAnimations.REAR, RedRider.SALUTE, 0.1, RedRider.REAR, 1.3)
            .on(Act.SWOOPS, RiderBody::left, RedRiderAnimations.REAR_LEFT, RedRider.SWOOP, 1.3).on(Act.SWOOPS, RedRiderAnimations.REAR, RedRider.SWOOP, 1.3)
            .on(Act.RIDES, RiderBody::left, RedRiderAnimations.RIDE_LEFT).on(Act.RIDES, RedRiderAnimations.RIDE_RIGHT).on(Act.HEWS, RedRiderAnimations.WHEEL, 1, 0.95, 8, 1.3)
            .on(Act.WALKS, RedRiderAnimations.WALK).on(Act.WHEELS, RedRiderAnimations.WHEEL, RedRider.WHEEL, 1.1).on(Act.POINTS, RedRiderAnimations.POINT, RedRider.POINT, 0.7).on(Act.DARK, RedRiderAnimations.WALK)
            .on(Act.ENDS, RedRiderAnimations.DEATH)
            .reads((e, s) -> {
                s.more[0] = e.flames();
                s.more[1] = e.lefty() ? 1 : 0;
                s.more[2] = e.darkened() ? 1 : 0;
            })
            .held(RiderBody::flames, "horse", "rider", "chest", "arm_right", "low_right", "hand_right", "sword");

    private static boolean left(FightState s) {
        return s.more[1] > 0;
    }

    /** One for every kill that whoever has the most has made, from the hilt out. */
    private static void flames(Rig r, FightState s) {
        if (s.is(Act.ENDS) || s.dying >= 0) return;
        boolean dark = s.more[2] > 0;
        int n = dark ? 5 : (int) s.more[0];
        // Its blade goes out forward from his hand.
        for (int k = 0; k < Math.min(5, n); k++) {
            float beat = 1 + 0.12f * Mth.sin(s.ageInTicks * 0.7f + k * 1.9f);
            r.push().move(0, 0.1, -0.7 - 0.46 * k).size(1, beat, 1);
            if (dark) r.tint(0xFF2A2024);
            else r.bright(true).tint(0xFFFFFFFF);
            r.sheet(dark ? "smoker_front" : "fire_0", dark ? 0.01 : 0.62, dark ? 0.01 : 0.7).turn(90).sheet(dark ? "smoker_front" : "fire_0", dark ? 0.01 : 0.62, dark ? 0.01 : 0.7);
            r.plain().pop();
        }
    }

    private static final ModelLayerLocation CROW = new ModelLayerLocation(DarkTorchMod.id("rider_crow"), "main");

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CROW, SwordCrowModel::createBodyLayer);
    }

    static final class Crows {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/gevurah/sword_crow.png");

        private static final class Crow extends EntityModel<FightRenderers.PropState> {
            private final KeyframeAnimation idle, fly;

            Crow(ModelPart root) {
                super(root);
                idle = SwordCrowAnimations.IDLE.bake(root);
                fly = SwordCrowAnimations.FLY.bake(root);
            }

            @Override
            public void setupAnim(FightRenderers.PropState s) {
                super.setupAnim(s);
                (s.flying ? fly : idle).apply((long) ((s.age + s.yaw) / 20 % (s.flying ? SwordCrowAnimations.FLY : SwordCrowAnimations.IDLE).lengthInSeconds() * 1000), 1);
            }
        }

        private final Crow crow;

        Crows(EntityRendererProvider.Context context) {
            crow = new Crow(context.bakeLayer(CROW));
        }

        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.RED_RIDER.get() || !s.kind.equals("crow")) return false;
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            pose.scale(-0.9f, -0.9f, 0.9f);
            pose.translate(0, -1.501f, 0);
            collector.submitModel(crow, s, pose, crow.renderType(SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.popPose();
            return true;
        }
    }
}
