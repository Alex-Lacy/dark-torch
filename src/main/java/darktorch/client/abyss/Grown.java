package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.client.BrambleHuskAnimations;
import darktorch.client.BrambleHuskModel;
import darktorch.client.GreyCreeperAnimations;
import darktorch.client.GreyCreeperModel;
import darktorch.client.GreySkeletonAnimations;
import darktorch.client.GreySkeletonModel;
import darktorch.client.GreySpiderAnimations;
import darktorch.client.GreySpiderModel;
import darktorch.client.GreyZombieAnimations;
import darktorch.client.GreyZombieModel;
import darktorch.client.PaleEndermanAnimations;
import darktorch.client.PaleEndermanModel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.model.monster.enderman.EndermanModel;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.model.monster.spider.SpiderModel;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Vanilla's bodies with something of the floor grown on them. Vanilla's own code moves them; what's loose on them sways on top of
 * that, all the time.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class Grown {
    private Grown() {}

    static final ModelLayerLocation ZOMBIE = layer("grey_zombie"), SKELETON = layer("grey_skeleton"), SPIDER = layer("grey_spider"), CREEPER = layer("grey_creeper"), HUSK = layer("bramble_husk"), ENDERMAN = layer("pale_enderman");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(DarkTorchMod.id(name), "main");
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ZOMBIE, GreyZombieModel::createBodyLayer);
        event.registerLayerDefinition(SKELETON, GreySkeletonModel::createBodyLayer);
        event.registerLayerDefinition(SPIDER, GreySpiderModel::createBodyLayer);
        event.registerLayerDefinition(CREEPER, GreyCreeperModel::createBodyLayer);
        event.registerLayerDefinition(HUSK, BrambleHuskModel::createBodyLayer);
        event.registerLayerDefinition(ENDERMAN, PaleEndermanModel::createBodyLayer);
    }

    private static void sway(KeyframeAnimation how, LivingEntityRenderState state) {
        // What's dead hangs still.
        if (state.deathTime <= 0) how.apply((long) (state.ageInTicks * 50), 1);
    }

    static final class Zombie extends ZombieModel<ZombieRenderState> {
        private final KeyframeAnimation sway;

        Zombie(ModelPart root, AnimationDefinition how) {
            super(root);
            sway = how.bake(root);
        }

        static Zombie grey(ModelPart root) {
            return new Zombie(root, GreyZombieAnimations.SWAY);
        }

        static Zombie husk(ModelPart root) {
            return new Zombie(root, BrambleHuskAnimations.SWAY);
        }

        /** How long it takes over a page, and how much of that is turning it, in ticks. */
        private static final float PAGE = 130, TURN = 22;

        /** How far it is through turning a leaf over, or 0. */
        static float turning(ZombieRenderState state) {
            return Math.max(0, 1 - (PAGE - state.ageInTicks % PAGE) / TURN);
        }

        @Override
        public void setupAnim(ZombieRenderState state) {
            super.setupAnim(state);
            if (state.deathTime <= 0 && state.getRenderDataOrDefault(ChokmahRenderers.READS, false)) read(state);
            sway(sway, state);
        }

        /** Bent over the page, going along the lines, and a hand across now and then to turn it. */
        private void read(ZombieRenderState state) {
            float t = turning(state), across = net.minecraft.util.Mth.sin(t * (float) Math.PI), line = state.ageInTicks % PAGE % 16 / 16;
            head.xRot = 0.66f + 0.0011f * (state.ageInTicks % PAGE);
            head.yRot = t > 0 ? 0.1f - 0.2f * t : line < 0.85f ? 0.12f - 0.28f * line : -0.12f + 1.6f * (line - 0.85f);
            head.zRot = 0;
            hat.loadPose(hat.getInitialPose());
            rightArm.xRot = -1.02f;
            rightArm.yRot = -0.16f;
            rightArm.zRot = 0;
            leftArm.xRot = -1.02f - 0.26f * across;
            leftArm.yRot = 0.16f + 0.52f * across;
            leftArm.zRot = 0;
            rightLeg.xRot = leftLeg.xRot = 0;
        }
    }

    static final class Skeleton extends SkeletonModel<SkeletonRenderState> {
        private final KeyframeAnimation sway;

        Skeleton(ModelPart root) {
            super(root);
            sway = GreySkeletonAnimations.SWAY.bake(root);
        }

        @Override
        public void setupAnim(SkeletonRenderState state) {
            super.setupAnim(state);
            sway(sway, state);
        }
    }

    static final class Spider extends SpiderModel {
        private final KeyframeAnimation sway;

        Spider(ModelPart root) {
            super(root);
            sway = GreySpiderAnimations.SWAY.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            sway(sway, state);
        }
    }

    static final class Creeper extends CreeperModel {
        private final KeyframeAnimation sway;

        Creeper(ModelPart root) {
            super(root);
            sway = GreyCreeperAnimations.SWAY.bake(root);
        }

        @Override
        public void setupAnim(CreeperRenderState state) {
            super.setupAnim(state);
            sway(sway, state);
        }
    }

    static final class Enderman extends EndermanModel<EndermanRenderState> {
        private final KeyframeAnimation sway;

        Enderman(ModelPart root) {
            super(root);
            sway = PaleEndermanAnimations.SWAY.bake(root);
        }

        @Override
        public void setupAnim(EndermanRenderState state) {
            super.setupAnim(state);
            sway(sway, state);
        }
    }
}
