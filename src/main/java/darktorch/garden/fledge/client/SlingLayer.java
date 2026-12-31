package darktorch.garden.fledge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.relic.RelicSlot;
import darktorch.relic.Relics;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import org.joml.Vector3f;

/** What a loft's owner has on them for everyone to see: the basket on their back with its egg and its flier, and the bird on their fist. */
final class SlingLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final ContextKey<SlingLook.Drawn> SLING = new ContextKey<>(DarkTorchMod.id("garden_fledge_sling"));
    /** The basket goes out past wings, a cape or a relic on the back: 1 if there is one. */
    private static final ContextKey<Float> OUT = new ContextKey<>(DarkTorchMod.id("garden_fledge_sling_out"));
    private static final ContextKey<FistBird.Drawn> FIST = new ContextKey<>(DarkTorchMod.id("garden_fledge_fist"));

    // On the body part, in blocks: how far up the model's own ground is from the harness; how much further out it goes over something else;
    // and where the flier's feet are, on the wearer's left and under the rim. It is drawn smaller, as the egg is, to fit beside it.
    private static final float HARNESS = -13 / 16f, FURTHER = 3 / 16f, FEET_LEFT = 5 / 16f, FEET_DOWN = 8 / 16f, FEET_BACK = 8.5f / 16, SMALLER = 0.75f;
    /** Leaning out takes it onto the rim: this much further to the side, up, and over (degrees), so that its open wings are clear of the egg. */
    private static final float LEANS = 4 / 16f, LEANS_UP = 2.5f / 16, LEANS_OVER = 18;
    /** Getting in, it begins this much higher. */
    private static final float SETTLES = 5 / 16f;
    private static final float GROUND = 1.5f;
    /** Along the arm to the wrist, and out to the side of it that is up when it's raised. */
    private static final float WRIST = 8.5f / 16, UPSIDE = -2 / 16f;
    /** The bird is turned to face whoever holds it, and a little inward (degrees). */
    static final float FACES = -145;

    private final BirdArt birds;
    private final EggArt eggs;

    SlingLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityModelSet models) {
        super(parent);
        birds = new BirdArt(models);
        eggs = new EggArt(models);
    }

    /** Puts what they carry into a player's state, and raises the arm a bird sits on. */
    static final class Reader extends AvatarRenderStateModifier {
        @Override
        public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
            if (!(avatar instanceof Player p)) return;
            SlingLook.Drawn sling = SlingLook.drawn(p, state.partialTick);
            state.setRenderData(SLING, sling);
            if (sling != null) state.setRenderData(OUT, behind(p, state) ? 1f : 0f);
            FistBird.Drawn fist = FistBird.drawn(p, state.partialTick);
            state.setRenderData(FIST, fist);
            if (fist == null) return;
            if (state.mainArm == HumanoidArm.RIGHT) state.rightArmPose = net.minecraft.client.model.HumanoidModel.ArmPose.BLOCK;
            else state.leftArmPose = net.minecraft.client.model.HumanoidModel.ArmPose.BLOCK;
        }

        private static boolean behind(Player p, AvatarRenderState state) {
            return p.getItemBySlot(EquipmentSlot.CHEST).has(DataComponents.GLIDER) || state.showCape && state.skin.cape() != null
                    || Relics.worn(p).stream().anyMatch(RelicSlot.BACK::takes);
        }
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState s, float yRot, float xRot) {
        if (s.isInvisible) return;
        SlingLook.Drawn sling = s.getRenderData(SLING);
        if (sling != null) back(pose, collector, light, s, sling);
        FistBird.Drawn fist = s.getRenderData(FIST);
        if (fist != null && fist.bird() != null) fist(pose, collector, light, s, fist);
    }

    private void back(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState s, SlingLook.Drawn sling) {
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        pose.translate(0, 0, s.getRenderDataOrDefault(OUT, 0f) * FURTHER);
        pose.pushPose();
        pose.translate(0, HARNESS, 0);
        eggs.submit(sling.egg(), pose, collector, light);
        pose.popPose();
        if (sling.flier() != null) {
            float lean = Mth.smoothstep(sling.flier().lean) * (1 - BirdArt.ramp(sling.flier().duck, 0, 3)), in = Mth.smoothstep(sling.in()), size = Mth.lerp(in, 1, SMALLER);
            pose.translate(FEET_LEFT + LEANS * lean, FEET_DOWN - LEANS_UP * lean - SETTLES * (1 - in), FEET_BACK);
            pose.rotateDegrees(Axis.ZP, LEANS_OVER * lean);
            pose.scale(size, size, size);
            pose.translate(0, -GROUND, 0);
            birds.submit(sling.flier(), pose, collector, BirdArt.dusk(light), s.outlineColor);
        }
        pose.popPose();
    }

    private void fist(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState s, FistBird.Drawn fist) {
        boolean right = s.mainArm == HumanoidArm.RIGHT;
        ModelPart arm = right ? getParentModel().rightArm : getParentModel().leftArm;
        // Only the place comes from the arm. The bird keeps itself upright.
        PoseStack along = new PoseStack();
        arm.translateAndRotate(along);
        Vector3f wrist = along.last().pose().transformPosition(new Vector3f(right ? -1 / 16f : 1 / 16f, WRIST, UPSIDE));
        pose.pushPose();
        pose.translate(wrist.x, wrist.y + fist.dip(), wrist.z);
        pose.rotateDegrees(Axis.YP, right ? FACES : -FACES);
        pose.translate(0, -GROUND, 0);
        birds.submit(fist.bird(), pose, collector, BirdArt.dusk(light), s.outlineColor);
        pose.popPose();
    }
}
