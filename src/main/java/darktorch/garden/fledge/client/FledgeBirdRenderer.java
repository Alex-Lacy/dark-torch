package darktorch.garden.fledge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.garden.fledge.FledgeBird;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

/** Draws the body of a loft's bird. What it looks like is in {@link BirdLook}, how it moves in {@link Motion}, and the drawing in {@link BirdArt}. */
final class FledgeBirdRenderer extends EntityRenderer<FledgeBird, BirdState> {
    /** What's on its head stands this far over its box, and its name goes above that (blocks). */
    private static final double OVER_CROWN = 0.7;
    /** Its wings and tail reach this far past its box (blocks). */
    private static final double REACH = 1.2;
    /** What's left behind it is in sight when it isn't itself. */
    private static final double TRAILS = 10;
    /** Its owner reads its name from this near, looking at it or this close by it (blocks). */
    private static final double NAMED = 8, NAMED_WIDE = 0.2;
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
        return super.getBoundingBoxForCulling(bird, partial).inflate(Flourish.trails(bird) ? TRAILS : REACH);
    }

    @Override
    public void extractRenderState(FledgeBird bird, BirdState s, float partial) {
        super.extractRenderState(bird, s, partial);
        if (s.nameTagAttachment != null) s.nameTagAttachment = s.nameTagAttachment.add(0, OVER_CROWN, 0);
        FledgeShow.Shown shown = FledgeShow.of(bird);
        if (shown != null && shown.egg != null) {
            s.egg = shown.eggState(partial);
            return;
        }
        // One that's on a fist is drawn there.
        if (shown == null && Fists.onFist(bird)) s.isInvisible = true;
        BirdLook look = shown != null ? shown.look : BirdLook.of(bird);
        Motion.of(bird).extract(bird, look, shown != null ? shown.doing() : BirdLook.doing(bird), s, partial);
        if (shown != null) return;
        s.ribbon = bird.ribbon().name();
        Flourish.extract(bird, s, partial, birds);
    }

    /** Only its owner is shown what they call it, while they look at it from close by. */
    @Override
    protected boolean shouldShowName(FledgeBird bird, double far) {
        Minecraft mc = Minecraft.getInstance();
        if (!bird.hasCustomName() || mc.player == null || !mc.player.getUUID().equals(bird.ownerId()) || Fists.onFist(bird)) return false;
        Vec3 eye = mc.player.getEyePosition();
        double seen = bird.getBoundingBox().inflate(NAMED_WIDE).clip(eye, eye.add(mc.player.getLookAngle().scale(NAMED))).map(at -> at.distanceTo(eye)).orElse(Double.MAX_VALUE);
        return seen <= NAMED && (mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.BLOCK || mc.hitResult.getLocation().distanceTo(eye) > seen);
    }

    /** Before it comes down from overhead, its shadow is on the ground under it, wide and faint: so wide (blocks), and so dark. */
    private static final float CUE = 1.1f, CUE_DARK = 0.42f;
    private static final int CUE_DOWN = 24;

    @Override
    protected void finalizeRenderState(FledgeBird bird, BirdState s) {
        super.finalizeRenderState(bird, s);
        if (s.isInvisible || s.egg != null || !bird.fromOverhead() || !Minecraft.getInstance().options.entityShadows().get()) return;
        Level level = bird.level();
        BlockPos.MutableBlockPos at = BlockPos.containing(s.x, s.y, s.z).mutable();
        for (int i = 0; i < CUE_DOWN && level.getBlockState(at).getCollisionShape(level, at).isEmpty(); i++) at.move(0, -1, 0);
        int ground = at.getY();
        // Nearer the ground its own shadow is there.
        float dark = CUE_DARK * Mth.clamp((float) (s.y - ground - 2) / 2, 0, 1);
        if (dark <= 0) return;
        s.shadowPieces.clear();
        s.shadowRadius = CUE;
        for (int x = Mth.floor(s.x - CUE); x <= Mth.floor(s.x + CUE); x++) for (int z = Mth.floor(s.z - CUE); z <= Mth.floor(s.z + CUE); z++) {
            at.set(x, ground, z);
            if (level.getBlockState(at).isCollisionShapeFullBlock(level, at) && level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty())
                s.shadowPieces.add(new EntityRenderState.ShadowPiece((float) (x - s.x), (float) (ground + 1 - s.y), (float) (z - s.z), Shapes.block(), dark));
        }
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
                birds.submit(s, pose, collector, s.does == Does.LEAVE || s.does == Does.CLIMB || s.does == Does.BOARD ? BirdArt.dusk(s.lightCoords) : s.lightCoords, s.outlineColor);
            }
            pose.popPose();
        }
        if (s.flourish != null) Flourish.submit(s.flourish, pose, collector, s.lightCoords, camera.pos.subtract(s.x, s.y, s.z));
        super.submit(s, pose, collector, camera);
    }
}
