package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Eden;
import darktorch.abyss.Slabs;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.TriState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Da'at is where you know nothing: no colour, no names, nothing on your screen, and only your own heart to tell you how you are. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class Unknowing {
    private Unknowing() {}

    private static final Identifier GREY = DarkTorchMod.id("unknowing");
    private static final java.util.Set<Identifier> KEPT = java.util.Set.of(VanillaGuiLayers.CHAT, VanillaGuiLayers.OVERLAY_MESSAGE, VanillaGuiLayers.SUBTITLE_OVERLAY, VanillaGuiLayers.CAMERA_OVERLAYS, VanillaGuiLayers.SLEEP_OVERLAY);
    private static int beat;

    private static boolean here() {
        return AbyssSight.slab() == AbyssMap.DAAT && !Eden.ate(Minecraft.getInstance().player, Eden.Tree.KNOWLEDGE);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean here = here();
        // Another effect that's already on is left alone.
        Identifier on = mc.gameRenderer.spectatedEntityPostEffect();
        if (here && on == null) mc.gameRenderer.setSpectatedEntityPostEffect(GREY);
        else if (!here && GREY.equals(on)) mc.gameRenderer.clearSpectatedEntityPostEffect();
        if (!here || mc.isPaused() || !mc.player.isAlive() || mc.player.isSpectator()) return;
        // Holding on to the bark, you're drawn in against it, so a trunk that narrows doesn't leave you hanging.
        if (!mc.player.onGround() && !mc.player.isCreative() && darktorch.abyss.AbyssRules.onVeilbark(mc.player)) {
            var in = darktorch.abyss.AbyssRules.toBark(mc.player);
            if (in != null) mc.player.setDeltaMovement(mc.player.getDeltaMovement().add(in.scale(0.06)));
        }
        float left = Math.clamp(mc.player.getHealth() / mc.player.getMaxHealth(), 0, 1);
        if (--beat > 0) return;
        beat = 11 + (int) (34 * left);
        // Two captions, so that someone reading them can tell how near death they are.
        var heart = left > 0.5f ? darktorch.abyss.mob.Voices.DAAT_HEART_SLOW.get() : darktorch.abyss.mob.Voices.DAAT_HEART_POUNDS.get();
        // Near the bottom it seems to come from down there.
        if (AbyssSight.depth() == 2) mc.level.playLocalSound(mc.player.getX(), mc.player.getY() - 7, mc.player.getZ(), heart, SoundSource.PLAYERS, 1.6f - 0.5f * left, 0.7f + 0.35f * (1 - left), false);
        else mc.level.playLocalSound(mc.player, heart, SoundSource.PLAYERS, 1.1f - 0.5f * left, 0.85f + 0.35f * (1 - left));
    }

    /** Whether a caption is for the heart you hear here, which is yours. */
    public static boolean ownHeart(net.minecraft.network.chat.Component caption) {
        return caption.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t && t.getKey().startsWith("subtitles.darktorch.daat.heart.");
    }

    /** What reaches you from outside has nobody's name on it. */
    @SubscribeEvent
    public static void said(net.neoforged.neoforge.client.event.ClientChatReceivedEvent.Player event) {
        if (here()) event.setMessage(event.getPlayerChatMessage().decoratedContent());
    }

    /** Da'at's curse, after climbing out: the interface stays gone a while (hotbar, health, names, tooltips), without the grey or the heartbeat. */
    private static boolean blank() {
        Minecraft mc = Minecraft.getInstance();
        return here() || (mc.level != null && mc.level.getGameTime() < darktorch.abyss.AbyssNet.clientBlankUntil && !Eden.ate(mc.player, Eden.Tree.KNOWLEDGE));
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void gui(RenderGuiLayerEvent.Pre event) {
        if (blank() && !Minecraft.getInstance().player.isSpectator() && !KEPT.contains(event.getName())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void names(RenderNameTagEvent.CanRender event) {
        if (blank()) event.setCanRender(TriState.FALSE);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void tooltip(ItemTooltipEvent event) {
        if (!blank()) return;
        event.getToolTip().clear();
        event.getToolTip().add(Component.literal("?"));
    }
}
