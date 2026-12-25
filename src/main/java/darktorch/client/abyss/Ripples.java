package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssNet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** The ground lifting under a heavy blow: each block jumps, tips outward and settles, and the ring runs on to the next. Nothing in the world is changed. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class Ripples {
    private Ripples() {}

    /** How long a block is off the ground, and how fast the ring goes, in ticks to a block. */
    private static final float UP = 9, PER_BLOCK = 1.1f;
    private static final int MOST = 420;

    private record Lifted(BlockPos at, BlockState is, float starts, float high, float dx, float dz) {}

    private static final class Ring {
        final List<Lifted> blocks = new ArrayList<>();
        int age;
    }

    private static final List<Ring> RINGS = new ArrayList<>();

    static {
        AbyssNet.ripple = Ripples::add;
    }

    private static void add(AbyssNet.Ripple r) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || RINGS.size() > 12) return;
        Ring ring = new Ring();
        int wide = (int) Math.ceil(r.radius());
        for (int x = -wide; x <= wide; x++)
            for (int z = -wide; z <= wide; z++) {
                BlockPos over = BlockPos.containing(r.x() + x, r.y(), r.z() + z);
                double dx = over.getX() + 0.5 - r.x(), dz = over.getZ() + 0.5 - r.z(), d = Math.hypot(dx, dz);
                if (d > r.radius() || d > 1 && (dx * r.wayX() + dz * r.wayZ()) / d < r.within() || ring.blocks.size() >= MOST) continue;
                BlockPos ground = null;
                for (int k = 1; k >= -3 && ground == null; k--) {
                    BlockPos p = over.above(k);
                    if (level.getBlockState(p).isSolidRender() && !level.getBlockState(p.above()).isSolidRender()) ground = p;
                }
                if (ground == null) continue;
                BlockState is = level.getBlockState(ground);
                if (is.getRenderShape() != RenderShape.MODEL) continue;
                double n = d < 0.1 ? 1 : d;
                ring.blocks.add(new Lifted(ground, is, (float) d * PER_BLOCK, r.high() * (float) (1 - 0.55 * d / Math.max(1, r.radius())), (float) (dx / n), (float) (dz / n)));
            }
        if (!ring.blocks.isEmpty()) RINGS.add(ring);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) RINGS.clear();
        if (mc.isPaused()) return;
        RINGS.removeIf(r -> ++r.age > UP + 26 * PER_BLOCK);
    }

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (RINGS.isEmpty() || mc.level == null) return;
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        PoseStack pose = event.getPoseStack();
        for (Ring ring : RINGS)
            for (Lifted b : ring.blocks) {
                float t = (ring.age + part - b.starts) / UP;
                if (t <= 0 || t >= 1) continue;
                float lift = (float) Math.sin(t * Math.PI) * b.high, tip = (float) Math.sin(t * Math.PI) * 13 * Math.min(1, b.high * 2);
                MovingBlockRenderState s = new MovingBlockRenderState();
                s.randomSeedPos = b.at;
                // Lit as the air over it is, since that's where it's going.
                s.blockPos = b.at.above();
                s.blockState = b.is;
                s.biome = mc.level.getBiome(b.at);
                s.cardinalLighting = mc.level.cardinalLighting();
                s.lightEngine = mc.level.getLightEngine();
                pose.pushPose();
                pose.translate(b.at.getX() + 0.5 - eye.x, b.at.getY() + 0.02 + lift - eye.y, b.at.getZ() + 0.5 - eye.z);
                pose.rotateDegrees(Axis.XP, -b.dz * tip);
                pose.rotateDegrees(Axis.ZP, b.dx * tip);
                pose.translate(-0.5, 0, -0.5);
                event.getSubmitNodeCollector().submitMovingBlock(pose, s, 0);
                pose.popPose();
            }
    }
}
