package darktorch.garden.goat.client;

import com.mojang.blaze3d.platform.NativeImage;
import darktorch.DarkTorchMod;
import darktorch.garden.goat.GoatNet;
import darktorch.garden.goat.GoatSettings;
import darktorch.garden.goat.Kid;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.util.TriState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

/** The goats' card and page, the two switches on the page, and the colours of the player's own skin. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class GoatGamesClient {
    private GoatGamesClient() {}

    /** Ticks after joining before the skin's looked at, between one look and the next, and how many looks: a skin takes a while to arrive. */
    private static final int SETTLES = 100, EVERY = 40, LOOKS = 60;
    /** How far a goat's sound may be from the goat. */
    private static final double BESIDE = 1.5;

    private static List<String> own = List.of();
    private static int joined;
    private static @Nullable Identifier sent;

    static {
        GoatNet.card = c -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.gui.screen() instanceof CardScreen s && s.kid() == c.kid()) s.is(c);
            else if (mc.gui.screen() == null) mc.gui.setScreen(new CardScreen(c));
        };
        GoatNet.page = p -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.gui.screen() == null) mc.gui.setScreen(new PageScreen(p));
        };
        GoatNet.own = o -> own = o.goats();
    }

    @SubscribeEvent
    static void leaves(ClientPlayerNetworkEvent.LoggingOut event) {
        own = List.of();
        joined = 0;
        sent = null;
    }

    @SubscribeEvent
    static void quiet(PlaySoundEvent event) {
        SoundInstance s = event.getSound();
        var level = Minecraft.getInstance().level;
        if (s == null || level == null || !GoatSettings.QUIET.get()) return;
        Identifier id = s.getIdentifier();
        if (!id.getPath().contains("goat") && !id.getNamespace().contains("garden_goat")) return;
        // Minecraft's own goats still have theirs.
        if (!level.getEntitiesOfClass(Kid.class, AABB.ofSize(new Vec3(s.getX(), s.getY(), s.getZ()), BESIDE * 2, BESIDE * 2, BESIDE * 2)).isEmpty()) event.setSound(null);
    }

    @SubscribeEvent
    static void names(RenderNameTagEvent.CanRender event) {
        if (event.getEntity() instanceof Kid kid && GoatSettings.NAMELESS.get() && !own.contains(kid.record())) event.setCanRender(TriState.FALSE);
    }

    // ---- The blanket ----

    @SubscribeEvent
    static void skin(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null || joined > SETTLES + EVERY * LOOKS || ++joined < SETTLES || joined % EVERY != 0) return;
        Identifier texture = mc.player.getSkin().body().texturePath();
        if (texture.equals(sent) || !mc.getConnection().hasChannel(GoatNet.Skin.TYPE)) return;
        int[] px = pixels(mc, texture);
        if (px == null) return;
        sent = texture;
        ClientPacketDistributor.sendToServer(new GoatNet.Skin(most(px, 8, 0, 8, 8, 40, 0), most(px, 20, 20, 8, 12, 20, 36), most(px, 4, 20, 4, 12, 4, 36)));
    }

    /** A downloaded skin keeps its pixels, and the ones that come with the game are read from their files. */
    private static int @Nullable [] pixels(Minecraft mc, Identifier texture) {
        try {
            if (mc.getTextureManager().getTexture(texture) instanceof DynamicTexture t) return t.getPixels().isClosed() ? null : of(t.getPixels());
            var file = mc.getResourceManager().getResource(texture);
            if (file.isEmpty()) return null;
            try (InputStream in = file.get().open(); NativeImage im = NativeImage.read(in)) {
                return of(im);
            }
        } catch (IOException e) {
            DarkTorchMod.LOGGER.warn("No colours for a goat's blanket from {}: {}", texture, e.toString());
            return null;
        }
    }

    private static int @Nullable [] of(NativeImage im) {
        return im.getWidth() == 64 && im.getHeight() == 64 ? im.getPixels() : null;
    }

    /** The colour there's most of in one part of a skin, with what's worn over it. Near shades count as one, and it's their middle that's given. */
    private static int most(int[] px, int x, int y, int w, int h, int ox, int oy) {
        Map<Integer, int[]> shades = new HashMap<>();
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) {
            int over = px[(oy + j) * 64 + ox + i], c = over >>> 24 > 127 ? over : px[(y + j) * 64 + x + i];
            if (c >>> 24 < 128) continue;
            int[] s = shades.computeIfAbsent(c >> 5 & 0x070707, k -> new int[4]);
            s[0]++;
            s[1] += c >> 16 & 255;
            s[2] += c >> 8 & 255;
            s[3] += c & 255;
        }
        int[] best = {1, 0, 0, 0};
        int n = 0;
        for (int[] s : shades.values()) if (s[0] > n) {
            best = s;
            n = s[0];
        }
        return best[1] / best[0] << 16 | best[2] / best[0] << 8 | best[3] / best[0];
    }
}
