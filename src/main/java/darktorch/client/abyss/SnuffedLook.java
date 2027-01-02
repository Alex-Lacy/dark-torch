package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.abyss.SnuffedBlock;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A light that's out for now: the same block, lit only by what's round it. */
final class SnuffedLook implements BlockEntityRenderer<SnuffedBlock.Out, SnuffedLook.State> {
    static final class State extends BlockEntityRenderState {
        @Nullable MovingBlockRenderState block;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SnuffedBlock.Out it, State state, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(it, state, partial, camera, breaking);
        state.block = null;
        BlockState looks = it.looks();
        if (looks.isAir() || !(it.getLevel() instanceof ClientLevel level)) return;
        MovingBlockRenderState b = new MovingBlockRenderState();
        b.randomSeedPos = b.blockPos = it.getBlockPos();
        b.blockState = looks;
        b.biome = level.getBiome(it.getBlockPos());
        b.cardinalLighting = level.cardinalLighting();
        b.lightEngine = level.getLightEngine();
        state.block = b;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.block != null) collector.submitMovingBlock(pose, state.block, 0);
    }
}
