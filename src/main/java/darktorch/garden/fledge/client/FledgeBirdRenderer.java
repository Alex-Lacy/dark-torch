package darktorch.garden.fledge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.garden.fledge.FledgeBird;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;

/** Draws the body of a loft's bird. What it looks like is in {@link BirdLook}, how it moves in {@link Motion}, and the drawing in {@link BirdArt}. */
final class FledgeBirdRenderer extends EntityRenderer<FledgeBird, BirdState> {
    /** Its wings and tail reach this far past its box (blocks). */
    private static final double REACH = 1.2;
    private final BirdArt birds;
    private final EggArt eggs;

    FledgeBirdRenderer(EntityRendererProvider.Context context) {
        super(context);
        birds = new BirdArt(context.getModelSet());
        eggs = new EggArt(context.getModelSet());
        shadowRadius = 0.3f;
    }

    @Override
    public BirdState createRenderState() {
        return new BirdState();
    }

    @Override
    protected AABB getBoundingBoxForCulling(FledgeBird bird, float partial) {
        return super.getBoundingBoxForCulling(bird, partial).inflate(REACH);
    }

    @Override
    public void extractRenderState(FledgeBird bird, BirdState s, float partial) {
        super.extractRenderState(bird, s, partial);
        FledgeShow.Shown shown = FledgeShow.of(bird);
        if (shown != null && shown.egg != null) {
            s.egg = shown.eggState(partial);
            return;
        }
        // One that's on a fist is drawn there.
        if (shown == null && Fists.onFist(bird)) s.isInvisible = true;
        BirdLook look = shown != null ? shown.look : BirdLook.of(bird);
        Motion.of(bird).extract(bird, look, shown != null ? shown.doing() : BirdLook.doing(bird), s, partial);
    }

    @Override
    public void submit(BirdState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!s.isInvisible) {
            pose.pushPose();
            if (s.egg != null) {
                NestBoxRenderer.stand(pose, s.egg.yaw);
                eggs.submit(s.egg, pose, collector, s.lightCoords);
            } else {
                BirdArt.stand(s, pose);
                birds.submit(s, pose, collector, s.lightCoords, s.outlineColor);
            }
            pose.popPose();
        }
        super.submit(s, pose, collector, camera);
    }
}
