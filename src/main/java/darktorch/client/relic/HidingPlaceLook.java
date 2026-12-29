package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.relic.HidingPlace;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/** How the Hiding Place looks: from outside, two stones stacked where somebody stood; from inside, rough stone but for one crack. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class HidingPlaceLook {
    private HidingPlaceLook() {}

    private static final ContextKey<HidingPlace.Stone> STONE = new ContextKey<>(DarkTorchMod.id("hiding_place"));
    private static final BlockModelRenderState BLOCK = new BlockModelRenderState();
    /** Astra's pictures: the crack on the stone's face, and the inside of the stone round it (needs Astra review in game). */
    private static final Identifier CRACK = DarkTorchMod.id("textures/entity/relic/hiding_place_crack.png"), CRACK_ON_DARK = DarkTorchMod.id("textures/entity/relic/hiding_place_crack_dark.png"), INSIDE = DarkTorchMod.id("textures/gui/relic/hiding_place_inside.png");
    /** How big the inside picture is drawn, against the screen's longer side: small enough that the opening is about a fifth of the screen wide (the visuals thread). */
    private static final double SIZE = 0.4;

    /** Near-black stones (shadowstone, blackstone, deepslate) get the crack with the lighter chipped edge, since the plain one can't be seen on them. */
    private static boolean dark(BlockState of) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        int c = of.getMapColor(mc.level, net.minecraft.core.BlockPos.ZERO).col;
        return ((c >> 16 & 255) * 299 + (c >> 8 & 255) * 587 + (c & 255) * 114) / 1000 < 105;
    }

    /** The darkest of the inside picture, filling the screen past its edges. */
    private static final int DARK = 0xFF0C0D0D;

    @SubscribeEvent
    static void states(RegisterRenderStateModifiersEvent event) {
        event.<LivingEntity, LivingEntityRenderState>registerEntityModifier(new com.google.common.reflect.TypeToken<LivingEntityRenderer<? extends LivingEntity, ? extends LivingEntityRenderState, ?>>() {}, (e, state) -> {
            if (e instanceof Player p && HidingPlace.shut(p)) {
                state.setRenderData(STONE, HidingPlace.stone(p));
                state.shadowPieces.clear();
            }
        });
    }

    /** Two blocks of the stone, square to the way the crack faces, in place of the one hiding. No name over them. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    static void stones(RenderLivingEvent.Pre<?, ?, ?> event) {
        LivingEntityRenderState state = event.getRenderState();
        HidingPlace.Stone stone = state.getRenderData(STONE);
        if (stone == null) return;
        event.setCanceled(true);
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.rotate(Axis.YP.rotationDegrees(-Math.round(stone.facing() / 90f) * 90f));
        pose.translate(-0.5, 0, -0.5);
        BlockState of = stone.of();
        Minecraft.getInstance().getBlockModelResolver().update(BLOCK, of, EndermanRenderer.BLOCK_DISPLAY_CONTEXT);
        BLOCK.submit(pose, event.getSubmitNodeCollector(), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.translate(0, 1, 0);
        BLOCK.submit(pose, event.getSubmitNodeCollector(), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        // The one hairline crack, on the face that looks the way the crack does.
        int light = state.lightCoords;
        event.getSubmitNodeCollector().submitCustomGeometry(pose, RenderTypes.entityCutout(dark(of) ? CRACK_ON_DARK : CRACK), (at, out) -> {
            float z = 1.002f;
            out.addVertex(at, 0, 0, z).setColor(-1).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(at, 0, 0, 1);
            out.addVertex(at, 1, 0, z).setColor(-1).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(at, 0, 0, 1);
            out.addVertex(at, 1, 1, z).setColor(-1).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(at, 0, 0, 1);
            out.addVertex(at, 0, 1, z).setColor(-1).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(at, 0, 0, 1);
        });
        pose.popPose();
    }

    // ---- From inside ----

    @SubscribeEvent
    static void layers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, DarkTorchMod.id("hiding_place"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || !mc.options.getCameraType().isFirstPerson() || !HidingPlace.shut(mc.player)) return;
            inside(graphics, mc, HidingPlace.stone(mc.player), delta.getGameTimeDeltaPartialTick(false));
        });
    }

    /**
     * Rock fills the screen but for the crack, which stays where the way it faces is: look away from that and there's no light at all. The
     * picture sits round the crack and moves with it as you turn, and plain dark stone carries on to the screen's edges.
     */
    private static void inside(GuiGraphicsExtractor graphics, Minecraft mc, HidingPlace.Stone stone, float partial) {
        int w = graphics.guiWidth(), h = graphics.guiHeight();
        float yaw = Mth.wrapDegrees(stone.facing() - mc.player.getViewYRot(partial)), pitch = mc.player.getViewXRot(partial);
        double far = (h / 2.0) / Math.tan(Math.toRadians(mc.options.fov().get() / 2.0));
        if (Math.abs(yaw) >= 75 || Math.abs(pitch) >= 75) {
            graphics.fill(0, 0, w, h, DARK);
            return;
        }
        int cx = (int) (w / 2.0 + Math.tan(Math.toRadians(yaw)) * far), cy = (int) (h / 2.0 - Math.tan(Math.toRadians(pitch)) * far);
        int size = (int) (Math.max(w, h) * SIZE), x0 = cx - size / 2, y0 = cy - size / 2, x1 = x0 + size, y1 = y0 + size;
        graphics.blit(RenderPipelines.GUI_TEXTURED, INSIDE, x0, y0, 0, 0, size, size, size, size);
        // The picture's rough edge fades into the plain dark, so no square shows round it.
        int band = Math.max(1, size / 8), steps = 12;
        for (int k = 0; k < steps; k++) {
            int in = band * k / steps, out = band * (k + 1) / steps, alpha = 255 * (steps - k) / (steps + 1);
            if (out <= in) continue;
            int c = alpha << 24 | (DARK & 0xFFFFFF);
            graphics.fill(x0 + in, y0 + in, x1 - in, y0 + out, c);
            graphics.fill(x0 + in, y1 - out, x1 - in, y1 - in, c);
            graphics.fill(x0 + in, y0 + out, x0 + out, y1 - out, c);
            graphics.fill(x1 - out, y0 + out, x1 - in, y1 - out, c);
        }
        if (y0 > 0) graphics.fill(0, 0, w, y0, DARK);
        if (y1 < h) graphics.fill(0, y1, w, h, DARK);
        if (x0 > 0) graphics.fill(0, Math.max(0, y0), x0, Math.min(h, y1), DARK);
        if (x1 < w) graphics.fill(x1, Math.max(0, y0), w, Math.min(h, y1), DARK);
    }
}
