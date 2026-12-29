package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.relic.HidingPlace;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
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

    /** The stone fills the screen, but for a hairline crack where the way it faces is: look away from that and there's no light at all. */
    private static void inside(GuiGraphicsExtractor graphics, Minecraft mc, HidingPlace.Stone stone, float partial) {
        int w = graphics.guiWidth(), h = graphics.guiHeight();
        Identifier texture = texture(stone.of());
        float yaw = Mth.wrapDegrees(stone.facing() - mc.player.getViewYRot(partial)), pitch = mc.player.getViewXRot(partial);
        double far = (h / 2.0) / Math.tan(Math.toRadians(mc.options.fov().get() / 2.0));
        int cw = Math.max(6, w / 40), ch = Math.max(2, h / 120);
        if (Math.abs(yaw) < 75 && Math.abs(pitch) < 75) {
            int cx = (int) (w / 2.0 + Math.tan(Math.toRadians(yaw)) * far), cy = (int) (h / 2.0 - Math.tan(Math.toRadians(pitch)) * far);
            int x0 = cx - cw / 2, x1 = x0 + cw, y0 = cy - ch / 2, y1 = y0 + ch;
            stone(graphics, texture, 0, 0, w, Math.max(0, y0), w, h);
            stone(graphics, texture, 0, Math.max(0, y1), w, h, w, h);
            stone(graphics, texture, 0, y0, Math.max(0, x0), y1, w, h);
            stone(graphics, texture, Math.min(w, x1), y0, w, y1, w, h);
            // A step in it, so it's a crack and not a slot.
            graphics.fill(x0 + cw / 2, y0, x1, y0 + Math.max(1, ch / 2), 0xFF1E1E22);
            graphics.fill(x0, y1 - Math.max(1, ch / 2), x0 + cw / 3, y1, 0xFF1E1E22);
        } else stone(graphics, texture, 0, 0, w, h, w, h);
    }

    private static void stone(GuiGraphicsExtractor graphics, Identifier texture, int x0, int y0, int x1, int y1, int w, int h) {
        if (x1 <= x0 || y1 <= y0) return;
        graphics.enableScissor(x0, y0, x1, y1);
        int tile = 48;
        for (int x = 0; x < w; x += tile)
            for (int y = 0; y < h; y += tile)
                if (x + tile > x0 && x < x1 && y + tile > y0 && y < y1) graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, tile, tile, tile, tile, 0xFF505050);
        graphics.disableScissor();
    }

    /** The stone's own picture, as seen from very close. */
    private static Identifier texture(BlockState of) {
        Identifier block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(of.getBlock());
        Identifier tex = block.withPath(p -> "textures/block/" + p + ".png");
        return Minecraft.getInstance().getResourceManager().getResource(tex).isPresent() ? tex : Identifier.withDefaultNamespace("textures/block/stone.png");
    }
}
