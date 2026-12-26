package darktorch.client.relic;

import com.mojang.blaze3d.platform.NativeImage;
import darktorch.DarkTorchMod;
import darktorch.relic.VesselNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

/** What somebody in the Brazen Vessel sees: out of the jar, wherever it goes, turning their head as they like. The inventory key brings their board back. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class VesselSight {
    private VesselSight() {}

    private static VesselNet.@Nullable Seat seat;
    static VesselNet.@Nullable Board board;
    /** When the board came, by the game's own ticks, so that the wait can be counted down between messages. */
    static long came;
    private static int silent;
    private static @Nullable Vec3 was;

    static {
        VesselNet.seat = s -> {
            boolean first = seat == null || seat.state() != s.state();
            silent = 0;
            seat = s.state() == VesselNet.OUT ? null : s;
            Minecraft mc = Minecraft.getInstance();
            if (seat == null) {
                board = null;
                if (mc.gui.screen() instanceof VesselScreen) mc.gui.setScreen(null);
            } else if (first) {
                // Its board may have come before it.
                if (board != null && board.state() != s.state()) board = null;
                colours(mc);
                if (mc.gui.screen() == null) mc.gui.setScreen(new VesselScreen());
            }
        };
        VesselNet.board = b -> {
            board = b;
            came = Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime();
        };
    }

    public static boolean in() {
        return seat != null;
    }

    /** What their own skin's chiefly made of: the middle of the body, and the head. */
    private static void colours(Minecraft mc) {
        if (mc.player == null) return;
        var id = mc.player.getSkin().body().texturePath();
        int a = 0, b = 0;
        if (mc.getTextureManager().getTexture(id) instanceof DynamicTexture t && t.getPixels() != null) {
            a = mean(t.getPixels(), 20, 20, 8, 12);
            b = mean(t.getPixels(), 8, 0, 8, 16);
        } else try (var in = mc.getResourceManager().open(id); NativeImage image = NativeImage.read(in)) {
            a = mean(image, 20, 20, 8, 12);
            b = mean(image, 8, 0, 8, 16);
        } catch (java.io.IOException e) {
            return;
        }
        boolean over = (a >> 16 & 255) + (a >> 8 & 255) + (a & 255) >= (b >> 16 & 255) + (b >> 8 & 255) + (b & 255);
        if (mc.getConnection() != null && mc.getConnection().hasChannel(VesselNet.Colours.TYPE)) ClientPacketDistributor.sendToServer(new VesselNet.Colours(over ? a : b, over ? b : a));
    }

    private static int mean(NativeImage image, int x0, int y0, int w, int h) {
        double r = 0, g = 0, b = 0, n = 1e-6;
        for (int x = x0; x < x0 + w; x++) for (int y = y0; y < y0 + h; y++) {
            int c = image.getPixel(x, y);
            if ((c >>> 24) < 128) continue;
            int cr = c >> 16 & 255, cg = c >> 8 & 255, cb = c & 255;
            // What's bright and what's coloured says more about it than what's grey.
            double much = 0.2 + (Math.max(cr, Math.max(cg, cb)) - Math.min(cr, Math.min(cg, cb))) / 255.0;
            r += cr * much;
            g += cg * much;
            b += cb * much;
            n += much;
        }
        return (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (seat == null || mc.isPaused()) return;
        if (mc.player == null || mc.level == null || ++silent > 100) {
            seat = null;
            board = null;
            was = null;
            return;
        }
        Vec3 at = seat.at();
        if (seat.carrier() >= 0) {
            Entity e = mc.level.getEntity(seat.carrier());
            if (e == null) return;
            // Held out before them, so that it isn't all their back.
            boolean lies = e.getBbHeight() < 0.5;
            Vec3 way = Vec3.directionFromRotation(0, e instanceof net.minecraft.world.entity.LivingEntity l ? l.yBodyRot : e.getYRot());
            at = e.position().add(lies ? Vec3.ZERO : way.scale(0.55)).add(0, lies ? 0.35 : e.getBbHeight() * 0.62, 0);
        }
        at = at.subtract(0, mc.player.getEyeHeight(), 0);
        Vec3 from = was == null || was.distanceToSqr(at) > 100 ? at : was;
        mc.player.setPos(at);
        mc.player.xo = mc.player.xOld = from.x;
        mc.player.yo = mc.player.yOld = from.y;
        mc.player.zo = mc.player.zOld = from.z;
        mc.player.setDeltaMovement(Vec3.ZERO);
        was = at;
    }

    /** Whoever carries it isn't drawn for them, or their armour would be all there is to see. */
    @SubscribeEvent
    public static void carrier(RenderLivingEvent.Pre<?, ?, ?> event) {
        if (seat != null && event.getRenderState() instanceof AvatarRenderState s && s.id == seat.carrier() && Minecraft.getInstance().getCameraEntity() == Minecraft.getInstance().player) event.setCanceled(true);
    }

    /** From in there they can touch nothing. */
    @SubscribeEvent
    public static void touch(InputEvent.InteractionKeyMappingTriggered event) {
        if (seat == null) return;
        event.setSwingHand(false);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void opens(ScreenEvent.Opening event) {
        if (seat != null && event.getNewScreen() instanceof InventoryScreen) event.setNewScreen(new VesselScreen());
    }

    static int waits() {
        long now = Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime();
        return board == null ? 0 : Math.max(0, board.waits() - (int) Mth.clamp(now - came, 0, 100000));
    }
}
