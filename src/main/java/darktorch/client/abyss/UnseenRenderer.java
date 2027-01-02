package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.UnseenSkeleton;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.model.object.projectile.ArrowModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.TippableArrowRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.skeleton.Skeleton;

/** What there is to see of the skeleton in the rain: the rain on it, and the arrows in it. Its bow is drawn as anybody's is. */
final class UnseenRenderer extends SkeletonRenderer {
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/chesed/rain_skeleton.png");
    private static final Identifier[] RAIN = new Identifier[4];

    static {
        for (int i = 0; i < RAIN.length; i++) RAIN[i] = DarkTorchMod.id("textures/entity/chesed/rain_skeleton_" + i + ".png");
    }

    static final class State extends SkeletonRenderState {
        boolean wet;
        int arrows, id;
    }

    UnseenRenderer(EntityRendererProvider.Context context) {
        super(context);
        addLayer(new Rain(this));
        addLayer(new Arrows(this, new ArrowModel(context.bakeLayer(ModelLayers.ARROW))));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Skeleton e, SkeletonRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        State own = (State) s;
        own.wet = e instanceof UnseenSkeleton u && u.wet() && e.isAlive();
        own.arrows = e.getArrowCount();
        own.id = e.getId();
    }

    @Override
    protected float getShadowRadius(SkeletonRenderState s) {
        return 0;
    }

    @Override
    public Identifier getTextureLocation(SkeletonRenderState s) {
        return SKIN;
    }

    private static final class Rain extends RenderLayer<SkeletonRenderState, SkeletonModel<SkeletonRenderState>> {
        Rain(UnseenRenderer parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, SkeletonRenderState s, float yRot, float xRot) {
            if (!((State) s).wet) return;
            Identifier now = RAIN[Math.floorMod((int) (s.ageInTicks / 2), RAIN.length)];
            collector.order(1).submitModel(getParentModel(), s, pose, RenderTypes.entityTranslucent(now), light, OverlayTexture.NO_OVERLAY, s.outlineColor);
        }
    }

    private static final class Arrows extends RenderLayer<SkeletonRenderState, SkeletonModel<SkeletonRenderState>> {
        private final ArrowModel arrow;
        private final ArrowRenderState still = new ArrowRenderState();

        Arrows(UnseenRenderer parent, ArrowModel arrow) {
            super(parent);
            this.arrow = arrow;
        }

        /** The same places for the same skeleton every time, each new arrow in the next of them. */
        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, SkeletonRenderState s, float yRot, float xRot) {
            int n = ((State) s).arrows;
            if (n <= 0) return;
            SkeletonModel<SkeletonRenderState> m = getParentModel();
            ModelPart[] parts = {m.body, m.body, m.head, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg};
            RandomSource r = RandomSource.create(((State) s).id * 31L + 7);
            for (int i = 0; i < n; i++) {
                ModelPart part = parts[r.nextInt(parts.length)];
                ModelPart.Cube cube = part.getRandomCube(r);
                float x = r.nextFloat(), y = r.nextFloat(), z = r.nextFloat();
                pose.pushPose();
                part.translateAndRotate(pose);
                pose.translate(Mth.lerp(x, cube.minX, cube.maxX) / 16, Mth.lerp(y, cube.minY, cube.maxY) / 16, Mth.lerp(z, cube.minZ, cube.maxZ) / 16);
                float dx = 1 - x * 2, dy = (1 - y * 2) * 0.4f, dz = 1 - z * 2;
                pose.rotateDegrees(Axis.YP, (float) Math.toDegrees(Math.atan2(dx, dz)) - 90);
                pose.rotateDegrees(Axis.ZP, (float) Math.toDegrees(Math.atan2(dy, Mth.sqrt(dx * dx + dz * dz))));
                collector.submitModel(arrow, still, pose, TippableArrowRenderer.NORMAL_ARROW_LOCATION, light, OverlayTexture.NO_OVERLAY, s.outlineColor);
                pose.popPose();
            }
        }
    }
}
