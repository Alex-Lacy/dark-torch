package darktorch.garden.fledge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.garden.fledge.FledgeFlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Draws the birds over a loft: each by itself, in its own colours, on a wide loose way of its own at its own height. */
final class FlockRenderer extends EntityRenderer<FledgeFlock, FlockRenderer.State> {
    /** How near and how far from above home each keeps (blocks), and how fast it goes (blocks a tick). */
    private static final float NEAREST = 7, FARTHEST = 26, FASTEST = 0.34f, SLOWEST = 0.22f;
    /** Further from the camera than this, one is drawn as a shape (blocks). */
    private static final double SHAPE = 24;
    private final BirdArt birds;

    static final class State extends EntityRenderState {
        final List<BirdState> birds = new ArrayList<>();
        final List<Vec3> at = new ArrayList<>();
    }

    FlockRenderer(EntityRendererProvider.Context context) {
        super(context);
        birds = new BirdArt(context.getModelSet());
        shadowRadius = 0;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected AABB getBoundingBoxForCulling(FledgeFlock flock, float partial) {
        return new AABB(flock.position(), flock.position()).inflate(FARTHEST * 1.5, 0, FARTHEST * 1.5).expandTowards(0, FledgeFlock.high() + 4, 0);
    }

    /** Where one is at a time: round no point that any other goes round, on a way that is never quite a circle. */
    private static Vec3 at(int i, double time) {
        float a = part(i, 0), b = part(i, 1), c = part(i, 2), d = part(i, 3);
        double wide = Mth.lerp(a, NEAREST, FARTHEST), round = (d < 0.3f ? -1 : 1) * time * Mth.lerp(c, SLOWEST, FASTEST) / wide + b * Mth.TWO_PI;
        double far = wide * (1 + 0.22 * Math.sin(round * 0.37 + c * 6) + 0.1 * Math.sin(round * 1.7 + a * 6));
        double up = Mth.lerp(b * 0.5 + d * 0.5, FledgeFlock.low() + 3, FledgeFlock.high() - 3) + 2.5 * Math.sin(round * 0.61 + d * 6);
        return new Vec3(Math.cos(round) * far + (c - 0.5) * 12, up, Math.sin(round) * far * (0.7 + 0.3 * a) + (b - 0.5) * 12);
    }

    /** A number of its own from 0 to 1. */
    private static float part(int i, int which) {
        return Mth.frac((i + 1) * 0.618034f + which * 0.37f + (i + 1) * which * 0.2743f);
    }

    @Override
    public void extractRenderState(FledgeFlock flock, State s, float partial) {
        super.extractRenderState(flock, s, partial);
        s.birds.clear();
        s.at.clear();
        double now = flock.level().getGameTime() % 1_728_000 + (double) partial;
        for (int i = 0; i < flock.size(); i++) {
            Vec3 here = at(i, now), before = at(i, now - 1), after = at(i, now + 1), goes = after.subtract(before);
            BirdState b = new BirdState();
            b.look = BirdLook.of(flock.marks(i), false, flock.stray(i));
            b.does = b.before = Does.FLY_IN;
            float yaw = heading(goes), was = heading(here.subtract(at(i, now - 2)));
            b.bodyRot = yaw;
            b.bank = Mth.clamp(Mth.wrapDegrees(yaw - was) * 6, -30, 30);
            b.pitch = (float) (Mth.atan2(goes.y, goes.horizontalDistance()) * Mth.RAD_TO_DEG);
            b.clock = (float) (now % 4000) + i * 17;
            // Some beats, then a glide, each in its own time.
            b.beat = b.clock;
            b.glide = Mth.clamp(Mth.sin(b.clock * 0.045f + i) * 3, 0, 1);
            b.lightCoords = s.lightCoords;
            s.birds.add(b);
            s.at.add(here);
        }
    }

    private static float heading(Vec3 v) {
        return (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90;
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector to, CameraRenderState camera) {
        for (int i = 0; i < s.birds.size(); i++) {
            BirdState b = s.birds.get(i);
            pose.pushPose();
            pose.translate(s.at.get(i).x, s.at.get(i).y, s.at.get(i).z);
            BirdArt.stand(b, pose);
            birds.far(b, pose, to, s.lightCoords, s.at.get(i).add(s.x, s.y, s.z).distanceToSqr(camera.pos) > SHAPE * SHAPE);
            pose.popPose();
        }
        super.submit(s, pose, to, camera);
    }
}
