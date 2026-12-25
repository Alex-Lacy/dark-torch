package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.BinDoorAnimations;
import darktorch.client.BinDoorModel;
import darktorch.client.FatKineAnimations;
import darktorch.client.FatKineModel;
import darktorch.client.LeanKineAnimations;
import darktorch.client.LeanKineModel;
import darktorch.fight.Kine;
import darktorch.fight.Kine.Act;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.cow.Cow;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The lean kine, the fat ones they're after, and the doors in between. All of them were made at half their size. */
final class KineBody {
    private KineBody() {}

    static final Played.Look<Kine> LEAN = new Played.Look<Kine>("yesod/lean_kine", LeanKineModel::createBodyLayer).sized(2, 1.6)
            .stands(LeanKineAnimations.IDLE, LeanKineAnimations.MOVE, 0.8).dies(LeanKineAnimations.DEATH, 50)
            .on(Act.FEEDS, s -> s.more[0] > 0, LeanKineAnimations.FEED).on(Act.LICKS, s -> s.more[0] > 0, LeanKineAnimations.FEED)
            .on(Act.TONGUE, LeanKineAnimations.TONGUE, Kine.TONGUE, 1).on(Act.LICK, LeanKineAnimations.LICK, Kine.LICK, 1.3)
            .on(Act.CROPS, LeanKineAnimations.CROP, Kine.CROP, 1.12).on(Act.AGAIN, LeanKineAnimations.CROP_BACK, Kine.AGAIN, 0.91)
            .on(Act.LEANS, s -> s.form == 1, LeanKineAnimations.LEAN_LEFT, Kine.LEAN, 1.2).on(Act.LEANS, LeanKineAnimations.LEAN_RIGHT, Kine.LEAN, 1.2)
            .on(Act.PRESSES, s -> s.form == 1, LeanKineAnimations.PRESS_LEFT, Kine.PRESS, 1.5).on(Act.PRESSES, LeanKineAnimations.PRESS_RIGHT, Kine.PRESS, 1.5)
            .on(Act.HEAVES, s -> s.form == 1, LeanKineAnimations.HEAVE_LEFT, Kine.HEAVE, 2.5).on(Act.HEAVES, LeanKineAnimations.HEAVE_RIGHT, Kine.HEAVE, 2.5)
            .on(Act.LOWS, LeanKineAnimations.LOW, Kine.LOW, 2).on(Act.STANDS, LeanKineAnimations.LIFT, Kine.SHOWN, 2.5).on(Act.GRAZES, LeanKineAnimations.GRAZE)
            .reads((e, s) -> s.more[0] = e.feeding() ? 1 : 0);

    // ---- The fat ones ----

    private static final ModelLayerLocation FAT = new ModelLayerLocation(DarkTorchMod.id("fight/fat_kine"), "main"), DOOR = new ModelLayerLocation(DarkTorchMod.id("fight/bin_door"), "main");
    private static final Identifier FAT_SKIN = DarkTorchMod.id("textures/entity/yesod/fat_kine.png"), DOOR_SKIN = DarkTorchMod.id("textures/entity/yesod/bin_door.png");

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FAT, FatKineModel::createBodyLayer);
        event.registerLayerDefinition(DOOR, BinDoorModel::createBodyLayer);
    }

    static final class FatState extends LivingEntityRenderState {
        boolean eaten;
    }

    private static final class FatBody extends EntityModel<FatState> {
        private final KeyframeAnimation idle, walk, eaten;

        FatBody(ModelPart root) {
            super(root);
            idle = FatKineAnimations.IDLE.bake(root);
            walk = FatKineAnimations.MOVE.bake(root);
            eaten = FatKineAnimations.EATEN.bake(root);
        }

        @Override
        public void setupAnim(FatState s) {
            super.setupAnim(s);
            float going = Mth.clamp(s.walkAnimationSpeed * 2, 0, 1);
            idle.apply((long) (s.ageInTicks * 50) % 4000, 1 - going);
            walk.apply((long) (s.walkAnimationPos * 90) % 1200, going);
            // It's in somebody's mouth, and struggling.
            if (s.eaten) eaten.apply((long) (300 + 200 * Mth.sin(s.ageInTicks * 0.5f)), 1);
        }
    }

    static final class Fat extends MobRenderer<Cow, FatState, FatBody> {
        Fat(EntityRendererProvider.Context context) {
            super(context, new FatBody(context.bakeLayer(FAT)), 1.1f);
        }

        @Override
        public FatState createRenderState() {
            return new FatState();
        }

        @Override
        public void extractRenderState(Cow e, FatState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.eaten = e.isNoAi();
        }

        @Override
        protected void scale(FatState s, PoseStack pose) {
            float young = s.isBaby ? 1 : 2;
            pose.scale(young, young, young);
        }

        @Override
        public Identifier getTextureLocation(FatState s) {
            return FAT_SKIN;
        }
    }

    // ---- The doors ----

    /** The door of a bin: sealed with a skin of dew, or up out of the way. */
    static final class Door extends EntityModel<FightRenderers.PropState> {
        private final KeyframeAnimation opens, seals;

        Door(EntityRendererProvider.Context context) {
            super(context.bakeLayer(DOOR));
            opens = BinDoorAnimations.OPEN.bake(root());
            seals = BinDoorAnimations.SEAL.bake(root());
        }

        @Override
        public void setupAnim(FightRenderers.PropState s) {
            super.setupAnim(s);
            (s.state == 1 ? seals : opens).apply((long) (Math.min(s.since / 20, s.state == 1 ? 0.8 : 0.5) * 1000), 1);
        }

        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (!s.kind.equals("bin")) return false;
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            pose.scale(-1.7f, -1.7f, 1.7f);
            pose.translate(0, -1.501f, 0);
            collector.submitModel(this, s, pose, renderType(DOOR_SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.popPose();
            return true;
        }
    }
}
