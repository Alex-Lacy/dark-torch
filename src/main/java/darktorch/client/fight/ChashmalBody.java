package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.ChashmalAnimations;
import darktorch.client.ChashmalModel;
import darktorch.client.abyss.AbyssSky;
import darktorch.fight.Chashmalim;
import darktorch.fight.FightMobs;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The three greater Chashmalim: a tall crystal while they're shut, and a knot of gold round an amber heart once they're open. */
final class ChashmalBody {
    private ChashmalBody() {}

    private static final ModelLayerLocation KNOT = new ModelLayerLocation(DarkTorchMod.id("fight/chashmal"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/chesed/chashmal.png"), GLOW = DarkTorchMod.id("textures/entity/chesed/chashmal_glow.png");
    /** Two blocks across. */
    private static final float SIZE = 2.1f;

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(KNOT, ChashmalModel::createBodyLayer);
    }

    private static final class State extends LivingEntityRenderState {
        int what;
        float since;
    }

    private static final class Body extends ChashmalModel {
        private final KeyframeAnimation silent, speak, bolt, hush, fallen;

        Body(ModelPart root) {
            super(root);
            silent = ChashmalAnimations.SILENT.bake(root);
            speak = ChashmalAnimations.SPEAK.bake(root);
            bolt = ChashmalAnimations.BOLT.bake(root);
            hush = ChashmalAnimations.HUSH.bake(root);
            fallen = ChashmalAnimations.FALLEN.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof State s)) return;
            long now = (long) (s.ageInTicks * 50), since = (long) (s.since * 50);
            int is = s.what & 7;
            if (is == Chashmalim.OUT || is == Chashmalim.OILED) fallen.apply(is == Chashmalim.OUT ? 0 : now, 1);
            else if (is == Chashmalim.LISTENING) {
                if (since < ChashmalAnimations.HUSH.lengthInSeconds() * 1000) hush.apply(since, 1);
                else silent.apply(now, 1);
            } else if ((s.what & Chashmalim.AIMING) != 0 && since < ChashmalAnimations.BOLT.lengthInSeconds() * 1000) bolt.apply(since, 1);
            else speak.apply(now, 1);
        }
    }

    static final class Knots {
        private final Body body;

        Knots(EntityRendererProvider.Context context) {
            body = new Body(context.bakeLayer(KNOT));
        }

        boolean draws(FightRenderers.PropState p, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            if (p.owner != FightMobs.CHASHMALIM.get()) return false;
            int is = p.state & 7;
            boolean knot = p.kind.equals("knot"), shut = is == Chashmalim.SHUT || is == Chashmalim.CRACKLING;
            if (knot && !shut) {
                State s = new State();
                s.ageInTicks = p.age;
                s.what = p.state;
                s.since = p.since;
                s.lightCoords = p.lightCoords;
                pose.pushPose();
                pose.rotate(Axis.YP.rotationDegrees(180 - p.yaw));
                pose.scale(-SIZE, -SIZE, SIZE);
                // Its heart is a block over where it stands.
                pose.translate(0, -0.875f - 0.12f, 0);
                collector.submitModel(body, s, pose, body.renderType(SKIN), p.lightCoords, OverlayTexture.NO_OVERLAY, is == Chashmalim.OUT ? 0xFF6A5648 : -1, null, p.outlineColor);
                if (is != Chashmalim.OUT) collector.order(1).submitModel(body, s, pose, RenderTypes.entityTranslucentEmissive(GLOW), p.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, p.outlineColor);
                pose.popPose();
                if (is == Chashmalim.OUT || is == Chashmalim.OILED) return true;
            }
            // The light of it, which always faces whoever looks.
            double up = knot ? 1 : 0, big = !knot ? 0.8 : shut ? is == Chashmalim.CRACKLING ? 1.6 : 0 : is == Chashmalim.LISTENING ? 1.3 : (p.state & Chashmalim.AIMING) != 0 ? 4.4 : 3.6;
            if (shut && knot) up = 1.5;
            if (big <= 0) return false;
            double beat = 1 + 0.08 * Mth.sin(p.age * (is == Chashmalim.LISTENING ? 0.15f : 0.9f)), y = up;
            float strong = !knot ? 0.9f : is == Chashmalim.LISTENING ? 0.16f : is == Chashmalim.CRACKLING ? 0.24f : 0.42f;
            Vec3 at = new Vec3(p.x, p.y + y, p.z).subtract(camera.pos);
            pose.pushPose();
            pose.translate(-at.x, y - at.y, -at.z);
            collector.submitCustomGeometry(pose, AbyssSky.GLOW, (q, out) -> {
                AbyssSky.halo(q, out, at.x, at.y, at.z, big * beat, 255, 170, 50, strong);
                AbyssSky.halo(q, out, at.x, at.y, at.z, big * 0.25 * beat, 255, 220, 130, Math.min(1, strong * 1.4f));
            });
            pose.popPose();
            return !shut || !knot;
        }
    }

    /** The crystals, before anybody has spoken to them. */
    static void prop(Rig r, FightRenderers.PropState s) {
        if (!s.kind.equals("knot")) return;
        boolean lit = (s.state & 7) == Chashmalim.CRACKLING;
        String amber = "darktorch:abyss/amber_glass";
        float hum = lit ? Mth.sin(s.age * 1.7f) * 0.02f : 0;
        r.bright(lit).tint(lit ? 0xFFFFE2A0 : 0xFF9A7A50);
        r.push().move(hum, -0.2, 0).lean(4).stand("honey_block_side", 0.9, 2.2, 0.9).move(0, 2.2, 0).stand("honey_block_side", 0.62, 0.7, 0.62).move(0, 0.7, 0).stand("honey_block_side", 0.3, 0.5, 0.3).pop();
        for (int k = 0; k < 4; k++) r.push().turn(k * 90 + 30).move(0, -0.2, 0.55).nod(20 + k * 4).stand("honey_block_side", 0.42, 0.9 + k * 0.24, 0.42).move(0, 0.9 + k * 0.24, 0).stand("honey_block_side", 0.2, 0.3, 0.2).pop();
        // What it's shut in.
        r.tint(lit ? 0x90FFD070 : 0x60C09050).push().lean(4).stand(amber, 1.14, 2.3, 1.14).pop();
        r.plain();
    }
}
