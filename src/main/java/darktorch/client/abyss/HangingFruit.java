package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

import java.util.List;

/**
 * The fruit on Da'at's great trees, true and false alike, swaying a little on its stalk: nothing else on that floor moves, so the eye finds it. The
 * chunk leaves these blocks out, and they're drawn here instead.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class HangingFruit {
    private HangingFruit() {}

    /** How far off they're drawn, how often the client looks round for them in ticks, how far they swing in degrees, and how long a swing takes in ticks. */
    private static final int FAR = 112, LOOKS = 10;
    private static final float SWING = 4.5f, TAKES = 90;
    private static List<BlockPos> hung = List.of();

    private static boolean stalk(BlockState s) {
        Block b = s.getBlock();
        return b == AbyssBlocks.KNOWLEDGE_STALK.get() || b == AbyssBlocks.LIFE_STALK.get() || b == AbyssBlocks.DOUBT_STALK.get();
    }

    static boolean hangs(BlockState s) {
        Block b = s.getBlock();
        return b == AbyssBlocks.KNOWLEDGE_FRUIT.get() || b == AbyssBlocks.LIFE_FRUIT.get() || b == AbyssBlocks.DOUBT_DARK_FRUIT.get() || b == AbyssBlocks.DOUBT_PALE_FRUIT.get() || stalk(s);
    }

    /** Drawn only while it's being swung. */
    static final class Hung extends DelegateBlockStateModel {
        Hung(BlockStateModel of) {
            super(of);
        }

        @Override
        public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
            if (level instanceof MovingBlockRenderState) super.collectParts(level, pos, state, random, parts);
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) hung = List.of();
        else if (mc.level.getGameTime() % LOOKS == 0) hung = OpenedEyes.look(mc.level, BlockPos.containing(mc.gameRenderer.mainCamera().position()), FAR, HangingFruit::hangs);
    }

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (hung.isEmpty() || mc.level == null) return;
        Vec3 eye = event.getLevelRenderState().cameraRenderState.pos;
        double time = mc.level.getGameTime() % 72000 + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        PoseStack pose = event.getPoseStack();
        for (BlockPos at : hung) {
            BlockState is = mc.level.getBlockState(at);
            if (!hangs(is)) continue;
            // Stalk and fruit swing as one, from where the stalk meets the bough.
            int up = stalk(is) ? 1 : 2;
            double beat = time / TAKES * 2 * Math.PI + (at.getX() * 31 + at.getZ() * 17) % 64;
            MovingBlockRenderState s = new MovingBlockRenderState();
            s.randomSeedPos = at;
            s.blockPos = at;
            s.blockState = is;
            s.biome = mc.level.getBiome(at);
            s.cardinalLighting = mc.level.cardinalLighting();
            s.lightEngine = mc.level.getLightEngine();
            pose.pushPose();
            pose.translate(at.getX() + 0.5 - eye.x, at.getY() + up - eye.y, at.getZ() + 0.5 - eye.z);
            pose.rotateDegrees(Axis.XP, SWING * (float) Math.sin(beat));
            pose.rotateDegrees(Axis.ZP, SWING * 0.5f * (float) Math.sin(beat * 0.8 + 1));
            pose.translate(-0.5, -up, -0.5);
            event.getSubmitNodeCollector().submitMovingBlock(pose, s, 0);
            pose.popPose();
        }
    }
}
