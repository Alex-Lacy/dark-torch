package darktorch.garden.fledge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.garden.fledge.Fledge;
import darktorch.garden.fledge.Owned;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/** Draws the egg in a nest box, on its straw with its cracks to the front, and its hatching. The box itself is a block model. */
final class NestBoxRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, NestBoxRenderer.State> {
    /** Where the egg's foot is in a box that faces north (blocks). */
    private static final float FOOT_UP = 4.5f / 16, FOOT_IN = 5 / 16f;
    /** Partway through a turn, the mark on the cap becomes the next one (ticks); and the whole turn. */
    private static final float MARK_CHANGES = 5, TURNS = 10;

    /** What a nest box shows. The turn is 0 to 3; hatchStart is a game time, or -1; so is rockAt, when a plain egg was asked to turn and couldn't. */
    record Nest(@Nullable EggLook egg, int turn, long hatchStart, long rockAt) {}

    static final class State extends BlockEntityRenderState {
        @Nullable EggState egg;
        float facing;
    }

    /** What was seen of one box before: its turn, and when that changed. */
    private static final class Seen {
        int turn, turns, kept, keptBefore, also, alsoBefore;
        double turned = -1000, last = -1;
        /** How far it's tipped, 0 to 1. */
        float tip;
    }

    private final EggArt eggs;
    private final Function<T, Nest> reads;
    private final Map<BlockEntity, Seen> seen = new WeakHashMap<>();

    private NestBoxRenderer(EggArt eggs, Function<T, Nest> reads) {
        this.eggs = eggs;
        this.reads = reads;
    }

    static void register(EntityRenderersEvent.RegisterRenderers event) {
        register(event, Fledge.NEST_BOX_ENTITY.get(), box -> new Nest(EggLook.of(box.egg()), box.turn(), box.hatchStart(), box.rockedAt()));
    }

    private static <T extends BlockEntity> void register(EntityRenderersEvent.RegisterRenderers event, BlockEntityType<T> type, Function<T, Nest> reads) {
        event.registerBlockEntityRenderer(type, context -> new NestBoxRenderer<>(new EggArt(context.entityModelSet()), reads));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T box, State s, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(box, s, partial, camera, breaking);
        s.egg = null;
        Nest nest = reads.apply(box);
        if (nest.egg() == null || box.getLevel() == null) {
            seen.remove(box);
            return;
        }
        double now = box.getLevel().getGameTime() + (double) partial;
        s.facing = facingOf(box);
        Seen was = seen.computeIfAbsent(box, b -> {
            Seen first = new Seen();
            first.turn = nest.turn();
            first.kept = first.keptBefore = nest.egg().kept();
            first.also = first.alsoBefore = nest.egg().also();
            return first;
        });
        if (was.turn != nest.turn()) {
            was.turn = nest.turn();
            was.turns++;
            was.keptBefore = was.kept;
            was.alsoBefore = was.also;
            was.turned = now;
        }
        was.kept = nest.egg().kept();
        was.also = nest.egg().also();
        EggState e = new EggState();
        e.look = nest.egg();
        e.hatch = nest.hatchStart() < 0 ? -1 : (float) (now - nest.hatchStart());
        float into = (float) (now - was.turned);
        boolean turning = into < TURNS;
        e.turn = turning ? into : -1;
        e.kept = turning && into < MARK_CHANGES ? was.keptBefore : was.kept;
        e.also = turning && into < MARK_CHANGES ? was.alsoBefore : was.also;
        // One that has been out has its cracks to the front, and isn't turned any more.
        e.yaw = e.hatch >= 0 || e.look.crack() > 0 ? 0 : 90 * ((turning ? was.turns - 1 : was.turns) % 4);
        e.peep = e.look.peepAt() < 0 ? -1 : (float) (now - e.look.peepAt());
        e.rock = nest.rockAt() < 0 ? -1 : (float) (now - nest.rockAt());
        tips(box, e, was, now, partial);
        s.egg = e;
    }

    /** Its owner crouches this near (blocks); how long it takes to tip over (ticks), and how far (radians). */
    private static final double BESIDE = 3.2;
    private static final float TIPS = 6, TIPPED = 0.62f;

    /** While its owner crouches beside it, it leans over to them, so that they can read which face is up. */
    private void tips(T box, EggState e, Seen was, double now, float partial) {
        Vec3 middle = Vec3.atBottomCenterOf(box.getBlockPos());
        var owner = box instanceof Owned o && o.owner() != null ? box.getLevel().getPlayerByUUID(o.owner()) : null;
        boolean beside = e.hatch < 0 && owner != null && owner.isCrouching() && owner.position().distanceTo(middle) < BESIDE;
        float passed = was.last < 0 ? 0 : (float) Math.clamp(now - was.last, 0, TIPS);
        was.last = now;
        was.tip = Math.clamp(was.tip + (beside ? passed : -passed) / TIPS, 0, 1);
        if (was.tip <= 0 || owner == null) return;
        Vec3 to = owner.getPosition(partial).subtract(middle).multiply(1, 0, 1).normalize().yRot((float) Math.toRadians(facingOf(box) - 180));
        e.tip = net.minecraft.util.Mth.smoothstep(was.tip);
        e.tipX = (float) to.x;
        e.tipZ = (float) to.z;
    }

    private static float facingOf(BlockEntity box) {
        return box.getBlockState().getOptionalValue(BlockStateProperties.HORIZONTAL_FACING).orElse(Direction.NORTH).toYRot();
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (s.egg == null) return;
        pose.pushPose();
        pose.translate(0.5f, 0, 0.5f);
        // Its yaw is 180 when it faces north.
        pose.rotateDegrees(Axis.YP, 180 - s.facing);
        pose.translate(0, FOOT_UP, FOOT_IN - 0.5f);
        if (s.egg.tip > 0) pose.rotate(new org.joml.Quaternionf().rotateAxis(TIPPED * s.egg.tip, s.egg.tipZ, 0, -s.egg.tipX));
        stand(pose, s.egg.yaw);
        eggs.submit(s.egg, pose, collector, s.lightCoords);
        pose.popPose();
    }

    /** From the spot its foot is on to the model's own way up, with the side it cracks on to the north. */
    static void stand(PoseStack pose, float yaw) {
        pose.rotateDegrees(Axis.XP, 180);
        pose.rotateDegrees(Axis.YP, yaw);
        pose.translate(0, -1.5f, 0);
    }

    /** The halves fall past the sides of the block. */
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(T box) {
        return new net.minecraft.world.phys.AABB(box.getBlockPos()).inflate(0.5);
    }
}
