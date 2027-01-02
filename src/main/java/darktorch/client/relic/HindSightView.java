package darktorch.client.relic;

import darktorch.DarkTorchMod;
import darktorch.relic.HindSight;
import darktorch.relic.RelicShow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * The Hind Sight's picture: small, round and dim at the side of the screen, of what is behind you for 24 blocks. FIRST DRAFT, a
 * stand-in: it draws what's behind as shapes on a grainy disc, seen from above with you at its top edge, not yet the live rear
 * camera the design asks for. Shut by music: then the eye is closed.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class HindSightView {
    private HindSightView() {}

    static final int R = 26;

    @SubscribeEvent
    public static void layer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, DarkTorchMod.id("hind_sight"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer p = mc.player;
            if (p == null || mc.level == null || !HindSight.worn(p)) return;
            int cx = g.guiWidth() - R - 8, cy = g.guiHeight() / 2 - 40;
            boolean shut = RelicShows.playing(p, RelicShow.Kind.HIND_SHUT);
            disc(g, cx, cy, shut, p.tickCount);
            if (shut) return;
            Vec3 look = Vec3.directionFromRotation(0, p.getYHeadRot()), right = new Vec3(-look.z, 0, look.x);
            for (LivingEntity e : mc.level.getEntitiesOfClass(LivingEntity.class, new AABB(p.position(), p.position()).inflate(HindSight.SEES), e -> e != p && e.isAlive() && !e.isInvisible())) {
                Vec3 to = e.position().subtract(p.position());
                double back = -to.dot(look), side = to.dot(right);
                if (back < 0.5 || Math.hypot(back, side) > HindSight.SEES) continue;
                // As a mirror shows it: what's on your right is on the right.
                int x = cx + (int) Math.round(side / HindSight.SEES * R), y = cy - R + 3 + (int) Math.round(back / HindSight.SEES * (2 * R - 6));
                if ((x - cx) * (x - cx) + (y - cy) * (y - cy) > (R - 2) * (R - 2)) continue;
                int size = Mth.clamp((int) Math.ceil(e.getBbWidth() * 2), 1, 4), tall = Mth.clamp((int) Math.ceil(e.getBbHeight() * 1.5), 1, 5);
                int colour = e instanceof Enemy ? 0xD0602828 : e instanceof net.minecraft.world.entity.player.Player ? 0xD0C8C8B0 : 0xD0808078;
                g.fill(x - size / 2, y - tall + 1, x - size / 2 + size, y + 1, colour);
            }
            g.fill(cx - 1, cy - R + 1, cx + 2, cy - R + 3, 0xE0E8E0C8);
        });
    }

    /** The round picture, dim and grainy; or a shut lid. */
    static void disc(GuiGraphicsExtractor g, int cx, int cy, boolean shut, int tick) {
        for (int dy = -R; dy <= R; dy++) {
            int w = (int) Math.sqrt(R * R - dy * dy);
            g.fill(cx - w - 1, cy + dy, cx + w + 2, cy + dy + 1, 0xC0181614);
            if (shut) continue;
            g.fill(cx - w, cy + dy, cx + w + 1, cy + dy + 1, 0x90302C28);
            // Grain that moves.
            for (int x = -w; x <= w; x += 3) {
                int n = (x * 73 + dy * 151 + tick * 37) & 63;
                if (n < 5) g.fill(cx + x, cy + dy, cx + x + 1, cy + dy + 1, 0x40D0C8B8);
            }
        }
        if (shut) g.fill(cx - R + 4, cy, cx + R - 3, cy + 1, 0xC0605850);
    }
}
