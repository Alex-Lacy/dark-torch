package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.abyss.Keepsakes;
import darktorch.abyss.Keepsakes.Held;
import darktorch.abyss.Keepsakes.Part;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The keepsakes' moving parts, and what they hold: the hourglass turning and its sand, the scale's beam and pans and what's on them, the
 * globe's spin, the hare's hop, the plant in the helmet, and on the headstone the name of whoever is looking at it.
 */
final class KeepsakeRenderers implements BlockEntityRenderer<Held, KeepsakeRenderers.State> {
    private final BlockModelResolver blocks;
    private final ItemModelResolver items;

    /** One piece to draw: a model, where it turns about and how far, and where it's moved to and how big. */
    private static final class Piece {
        final BlockModelRenderState model = new BlockModelRenderState();
        float pivotX, pivotY, pivotZ, turnX, turnY, turnZ, moveY, scale = 1, scaleY = 1, lift;
        boolean on, glass;
    }

    static final class State extends BlockEntityRenderState {
        final Piece[] pieces = {new Piece(), new Piece(), new Piece(), new Piece(), new Piece()};
        final ItemStackRenderState[] held = {new ItemStackRenderState(), new ItemStackRenderState()};
        final float[][] heldAt = new float[2][3];
        final BlockModelRenderState plant = new BlockModelRenderState();
        float[] plantAt;
        @Nullable String name;
        float[] nameAt;
        int quarters;
    }

    KeepsakeRenderers(BlockEntityRendererProvider.Context context) {
        blocks = context.blockModelResolver();
        items = context.itemModelResolver();
    }

    static void register(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Keepsakes.HELD.get(), KeepsakeRenderers::new);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Held e, State s, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(e, s, partial, camera, breaking);
        for (Piece p : s.pieces) p.on = false;
        for (ItemStackRenderState i : s.held) i.clear();
        s.plant.clear();
        s.plantAt = null;
        s.name = null;
        BlockState state = e.getBlockState();
        if (!(state.getBlock() instanceof Keepsakes.Keepsake k)) return;
        s.quarters = Keepsakes.Keepsake.quarters(state.getValue(Keepsakes.FACING));
        double now = e.getLevel().getGameTime() + partial;
        String id = k.id();
        switch (id) {
            case "hourglass" -> hourglass(e, s, now);
            case "loaf_scale" -> scale(e, s, partial);
            case "half_globe" -> {
                Piece ball = piece(s, 0, Part.HALF_GLOBE_BALL, id);
                ball.turnY = Keepsakes.HalfGlobe.angle(e, now);
            }
            case "ivory_hare" -> {
                Piece hare = piece(s, 0, Part.IVORY_HARE_HARE, id);
                double t = (now - e.at) / Keepsakes.IvoryHare.HOPS;
                if (e.at != Long.MIN_VALUE && t >= 0 && t < 1) hare.moveY = (float) Math.sin(Math.PI * t) * 3;
            }
            case "potted_helmet" -> {
                ItemStack plant = e.items.get(0);
                if (!plant.isEmpty()) {
                    blocks.update(s.plant, Block.byItem(plant.getItem()).defaultBlockState(), EndermanRenderer.BLOCK_DISPLAY_CONTEXT);
                    Vec3 at = k.info().point("plant");
                    s.plantAt = new float[] {(float) at.x, (float) at.y, (float) at.z};
                } else {
                    piece(s, 0, Part.POTTED_HELMET_SPRIG, id);
                }
            }
            case "own_headstone" -> {
                var me = Minecraft.getInstance().player;
                // Nobody's name is kept on it: each reads their own.
                if (me != null) {
                    s.name = me.getGameProfile().name();
                    Vec3 at = k.info().point("name");
                    s.nameAt = new float[] {(float) at.x, (float) at.y, (float) at.z};
                }
            }
            default -> {}
        }
    }

    private Piece piece(State s, int n, Part part, String block) {
        Piece p = s.pieces[n];
        blocks.update(p.model, Keepsakes.part(part), EndermanRenderer.BLOCK_DISPLAY_CONTEXT);
        double[][] box = part.box(block);
        p.pivotX = (float) (box[0][0] + box[1][0]) / 2;
        p.pivotY = (float) (box[0][1] + box[1][1]) / 2;
        p.pivotZ = (float) (box[0][2] + box[1][2]) / 2;
        p.turnX = p.turnY = p.turnZ = p.moveY = 0;
        p.scale = p.scaleY = 1;
        p.lift = Keepsakes.info(block).lift();
        p.on = true;
        p.glass = false;
        return p;
    }

    /** The glass turns end over end about its middle; the sand in each end is as much as is there, and the thread runs while it runs. */
    private void hourglass(Held e, State s, double now) {
        double[][] frame = Part.HOURGLASS_FRAME.box("hourglass");
        float midY = (float) (frame[0][1] + frame[1][1]) / 2;
        float turning = e.at == Long.MIN_VALUE ? 1 : (float) Math.clamp((now - e.at) / Keepsakes.Hourglass.TURNS, 0, 1);
        float eased = turning * turning * (3 - 2 * turning);
        float turn = (e.flag ? 180 : 0) - 180 * (1 - eased);
        float run = Keepsakes.Hourglass.run(e, now);
        // Turned over, the model's top end is underneath and holds what has run.
        float top = e.flag ? run : 1 - run, bottom = 1 - top;
        // Each heap is modelled as big as it's found, with half the sand in it.
        Part[] parts = {Part.HOURGLASS_FRAME, Part.HOURGLASS_TOP, Part.HOURGLASS_BOTTOM, Part.HOURGLASS_STREAM};
        float[] sizes = {1, top, bottom, turning >= 1 && run < 1 ? 1 : 0};
        for (int k = 0; k < 4; k++) {
            if (sizes[k] <= 0.02f) continue;
            Piece p = piece(s, k, parts[k], "hourglass");
            // Each is drawn turned with the glass, about the glass's middle; the sand grows and shrinks about its own.
            double[][] own = parts[k].box("hourglass");
            p.scale = k == 0 || k == 3 ? 1 : (float) Math.cbrt(2 * sizes[k]);
            p.scaleY = 1;
            p.turnX = turn;
            p.glass = true;
            p.pivotY = midY;
            p.moveY = (float) ((own[0][1] + own[1][1]) / 2);
        }
    }

    /** The beam tips toward the pan with more in it, and the pans hang level from its ends. */
    private void scale(Held e, State s, float partial) {
        int tips = Keepsakes.LoafScale.tips(e);
        float to = 8 * tips;
        // Eased toward where it should be, as it's drawn.
        e.shown = Float.isNaN(e.shown) ? to : e.shown + (to - e.shown) * 0.08f;
        float tilt = e.shown;
        Piece beam = piece(s, 0, Part.LOAF_SCALE_BEAM, "loaf_scale");
        beam.turnZ = tilt;
        // Tipped all the way, a pan is as far down as in the find.
        float drop = tilt / 8 * 1.92f;
        Piece left = piece(s, 1, Part.LOAF_SCALE_LEFT, "loaf_scale"), right = piece(s, 2, Part.LOAF_SCALE_RIGHT, "loaf_scale");
        left.moveY = -drop;
        right.moveY = drop;
        Piece[] pans = {left, right};
        Part[] parts = {Part.LOAF_SCALE_LEFT, Part.LOAF_SCALE_RIGHT};
        for (int k = 0; k < 2; k++) {
            ItemStack on = e.items.get(k);
            if (on.isEmpty()) {
                piece(s, 3 + k, k == 0 ? Part.LOAF_SCALE_LOAF : Part.LOAF_SCALE_WEIGHT, "loaf_scale").moveY = pans[k].moveY;
                continue;
            }
            items.updateForTopItem(s.held[k], on, ItemDisplayContext.FIXED, e.getLevel(), null, (int) e.getBlockPos().asLong() + k);
            double[][] b = parts[k].box("loaf_scale");
            s.heldAt[k] = new float[] {(float) (b[0][0] + b[1][0]) / 2, (float) b[0][1] + 1.35f + pans[k].moveY, (float) (b[0][2] + b[1][2]) / 2};
        }
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        // The model is drawn facing south, and turned as its blockstate turns it.
        pose.translate(0.5, 0, 0.5);
        pose.rotate(Axis.YP.rotationDegrees(-90 * s.quarters));
        pose.translate(-0.5, 0, -0.5);
        int light = s.lightCoords;
        for (Piece p : s.pieces) {
            if (!p.on) continue;
            pose.pushPose();
            pose.translate(p.pivotX / 16, (p.pivotY + (p.glass ? 0 : p.moveY)) / 16, p.pivotZ / 16);
            if (p.turnY != 0) pose.rotate(Axis.YP.rotationDegrees(p.turnY));
            if (p.turnZ != 0) pose.rotate(Axis.ZP.rotationDegrees(p.turnZ));
            if (p.glass) {
                // Turned with the hourglass: about the glass's middle, then the sand about its own middle.
                pose.rotate(Axis.XP.rotationDegrees(p.turnX));
                pose.translate(0, (p.moveY - p.pivotY) / 16, 0);
                pose.scale(p.scale, p.scale, p.scale);
                pose.translate(-p.pivotX / 16, -p.moveY / 16, -p.pivotZ / 16);
            } else {
                pose.scale(p.scale, p.scale * p.scaleY, p.scale);
                pose.translate(-p.pivotX / 16, -p.pivotY / 16, -p.pivotZ / 16);
            }
            pose.translate(0, p.lift, 0);
            p.model.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        for (int k = 0; k < 2; k++) {
            if (s.held[k].isEmpty()) continue;
            pose.pushPose();
            float[] at = s.heldAt[k];
            pose.translate(at[0] / 16, at[1] / 16, at[2] / 16);
            pose.rotate(Axis.XP.rotationDegrees(90));
            pose.scale(0.6f, 0.6f, 0.6f);
            s.held[k].submit(pose, collector, light, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        if (s.plantAt != null && !s.plant.isEmpty()) {
            pose.pushPose();
            pose.translate(s.plantAt[0] / 16, s.plantAt[1] / 16, s.plantAt[2] / 16);
            pose.scale(0.55f, 0.55f, 0.55f);
            pose.translate(-0.5, 0, -0.5);
            s.plant.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        if (s.name != null) {
            pose.pushPose();
            pose.translate(s.nameAt[0] / 16, s.nameAt[1] / 16, s.nameAt[2] / 16 + 0.002);
            Font font = Minecraft.getInstance().font;
            float wide = font.width(s.name);
            // As small as fits across the stone, and never larger than letters cut by hand.
            float size = Math.min(0.01f, 0.7f / Math.max(1, wide));
            pose.scale(size, -size, size);
            collector.submitText(pose, -wide / 2, -4, FormattedCharSequence.forward(s.name, net.minecraft.network.chat.Style.EMPTY), false, Font.DisplayMode.POLYGON_OFFSET, light, 0xFFB9B3A6, 0, 0);
            pose.popPose();
        }
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(Held e) {
        return new AABB(e.getBlockPos()).expandTowards(0, 1.5, 0).inflate(1, 0.25, 1);
    }
}
