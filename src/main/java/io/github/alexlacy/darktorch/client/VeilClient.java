package io.github.alexlacy.darktorch.client;

import io.github.alexlacy.darktorch.DarkTorchMod;
import io.github.alexlacy.darktorch.abyss.Slabs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * The veil between Abyss slabs, on screen: a cloud bank you fall into. How thick it is depends on depth
 * alone (Slabs.cloud), never on time, so the frame before a crossing and the frame after look the same.
 * Through the ramps the fog closes in and cloud streams past; in the core you see nothing at all, not
 * even glowing things, and the crossing happens there.
 *
 * Prototype only: it also reports each crossing in chat (worst frame time, and how long until the
 * ground round you had arrived), so a playtest says whether the jump hitches.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class VeilClient {
    private VeilClient() {}

    /** The cloud's colour: a dim grey-violet, so it reads as cloud against the Abyss's black without glaring. */
    private static final float CR = 0.46f, CG = 0.43f, CB = 0.52f;

    /** How thick the cloud is round the camera (0..1), worked out from where the camera is this frame. */
    private static float cloud() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null || level.dimension() != io.github.alexlacy.darktorch.abyss.Abyss.LEVEL) return 0f;
        Vec3 cam = mc.player.getEyePosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        int slab = Slabs.slabAt((long) Math.floor(cam.x), (long) Math.floor(cam.z));
        return slab < 0 ? 0f : Slabs.cloud(slab, cam.y);
    }

    private static float smooth(float t) {
        return t * t * (3f - 2f * t);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void fog(ViewportEvent.RenderFog event) {
        float c = cloud();
        if (c <= 0f) return;
        float k = smooth(c);
        // Fog end runs from the Abyss's own distance down to under a block in the core; fog start to nothing.
        event.setNearPlaneDistance(event.getNearPlaneDistance() * (1f - k));
        event.setFarPlaneDistance(event.getFarPlaneDistance() + (0.8f - event.getFarPlaneDistance()) * k);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void fogColour(ViewportEvent.ComputeFogColor event) {
        float c = cloud();
        if (c <= 0f) return;
        float k = smooth(c);
        event.setRed(event.getRed() + (CR - event.getRed()) * k);
        event.setGreen(event.getGreen() + (CG - event.getGreen()) * k);
        event.setBlue(event.getBlue() + (CB - event.getBlue()) * k);
    }

    /** The camera's speed in blocks per tick (vertical, then total), for the streaks and the wind. */
    private static double fallSpeed, speed;

    /**
     * Drawn over the finished frame: the cloud itself, rising to fully opaque in the core (which hides
     * emissive blocks and shader-lit things that fog alone would leave glowing), with streaks of cloud
     * rushing past in the direction you're moving.
     */
    @SubscribeEvent
    public static void overlay(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, DarkTorchMod.id("veil"), (graphics, delta) -> {
            frame();
            float c = cloud();
            if (c <= 0.001f) return;
            int w = graphics.guiWidth(), h = graphics.guiHeight();
            float k = smooth(c);
            // Thin at the outer edge of the ramp, a whiteout by the core.
            float a = c >= 1f ? 1f : Math.min(1f, k * k * 1.05f);
            int rgb = ((int) (CR * 255) << 16) | ((int) (CG * 255) << 8) | (int) (CB * 255);
            graphics.fill(0, 0, w, h, ((int) (a * 255) << 24) | rgb);

            // Streaks: pale wisps sweeping up the screen as you fall (down as you rise), faster the faster you go.
            double v = fallSpeed;
            if (Math.abs(v) < 0.05 && speed < 0.05) return;
            double t = System.nanoTime() / 1e9;
            int lanes = 26;
            int light = ((int) Math.min(255, CR * 255 + 60) << 16) | ((int) Math.min(255, CG * 255 + 60) << 8) | (int) Math.min(255, CB * 255 + 60);
            for (int i = 0; i < lanes; i++) {
                long hsh = i * 0x9E3779B97F4A7C15L;
                double fx = ((hsh >>> 11) & 0xFFFF) / 65535.0;
                double phase = ((hsh >>> 29) & 0xFFFF) / 65535.0;
                double rate = 0.6 + ((hsh >>> 45) & 0xFF) / 255.0;
                int len = (int) (h * (0.08 + 0.25 * Math.min(1, Math.abs(v) / 3.5)) * rate);
                double travel = (t * (-v) * 0.35 * rate + phase) % 1.0;
                if (travel < 0) travel += 1;
                int x = (int) (fx * w);
                int y = (int) (travel * (h + len)) - len;
                int alpha = (int) (255 * Math.min(1f, c * 1.2f) * 0.22 * rate);
                int col = (alpha << 24) | light;
                int width = 1 + (int) (rate * 2);
                if (v < 0) graphics.fillGradient(x, y, x + width, y + len, 0, col);
                else graphics.fillGradient(x, y, x + width, y + len, col, 0);
            }
        });
    }

    private static Wind wind;
    private static int lastSlab = Integer.MIN_VALUE;
    private static double lastY = Double.NaN;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null || mc.isPaused()) return;
        boolean abyss = level.dimension() == io.github.alexlacy.darktorch.abyss.Abyss.LEVEL;
        int slab = abyss ? Slabs.slabAt((long) Math.floor(player.getX()), (long) Math.floor(player.getZ())) : -1;

        // Speed from depth, so a crossing (which jumps y by a whole slab) doesn't read as a burst of speed.
        double depthNow = slab < 0 ? Double.NaN : (double) slab * Slabs.PERIOD - player.getY();
        fallSpeed = Double.isNaN(lastY) || Double.isNaN(depthNow) ? 0 : depthNow - lastY;
        if (Math.abs(fallSpeed) > 20) fallSpeed = 0;
        lastY = depthNow;
        Vec3 d = player.getDeltaMovement();
        speed = Math.sqrt(d.x * d.x + fallSpeed * fallSpeed + d.z * d.z);

        if (slab >= 0 && lastSlab >= 0 && slab != lastSlab) crossed(mc, lastSlab, slab);
        lastSlab = slab;
        watch(mc, level, player);

        float c = slab < 0 ? 0f : Slabs.cloud(slab, player.getEyeY());
        if (c > 0f) puffs(level, player, c);
        if (c > 0f && (wind == null || wind.isStopped()) ) {
            wind = new Wind(player);
            mc.getSoundManager().play(wind);
        }
    }

    /** Cloud rushing past: puffs ahead of you in the direction you're moving, so you fall through them. */
    private static void puffs(ClientLevel level, LocalPlayer player, float c) {
        RandomSource r = level.getRandom();
        int n = (int) (c * 6 + (fallSpeed != 0 ? Math.min(6, Math.abs(fallSpeed) * 2) * c : 0));
        double ahead = fallSpeed > 0 ? -1 : 1;
        for (int i = 0; i < n; i++) {
            double ox = (r.nextDouble() - 0.5) * 8, oz = (r.nextDouble() - 0.5) * 8;
            if (ox * ox + oz * oz < 1.5) continue;
            double oy = ahead * (2 + r.nextDouble() * 10) + (r.nextDouble() - 0.5) * 4;
            level.addParticle(ParticleTypes.CLOUD, player.getX() + ox, player.getEyeY() + oy, player.getZ() + oz,
                    (r.nextDouble() - 0.5) * 0.08, (r.nextDouble() - 0.5) * 0.04, (r.nextDouble() - 0.5) * 0.08);
        }
    }

    /** Wind that swells with how thick the cloud is and how fast you're moving through it. */
    private static final class Wind extends AbstractTickableSoundInstance {
        private final LocalPlayer player;

        Wind(LocalPlayer player) {
            super(SoundEvents.ELYTRA_FLYING, SoundSource.AMBIENT, RandomSource.create());
            this.player = player;
            this.looping = true;
            this.delay = 0;
            this.relative = true;
            this.volume = 0.01f;
            this.x = 0;
            this.y = 0;
            this.z = 0;
        }

        @Override
        public void tick() {
            Minecraft mc = Minecraft.getInstance();
            if (player.isRemoved() || mc.player != player || mc.level == null || mc.level.dimension() != io.github.alexlacy.darktorch.abyss.Abyss.LEVEL) {
                stop();
                return;
            }
            int slab = Slabs.slabAt((long) Math.floor(player.getX()), (long) Math.floor(player.getZ()));
            float c = slab < 0 ? 0f : Slabs.cloud(slab, player.getEyeY());
            if (c <= 0f) {
                stop();
                return;
            }
            // A low hush even hovering in the cloud, a roar at terminal speed.
            float rush = (float) Math.min(1.0, speed / 3.0);
            this.volume = Math.max(0.01f, c * (0.15f + 0.85f * rush));
            this.pitch = 0.6f + 0.6f * rush;
        }
    }

    // ---- Crossing report (prototype) ----

    /** Frame times, measured from the GUI pass, which runs once per drawn frame. */
    private static long lastFrame, worstBefore, worstAfter;
    private static long crossedAt;
    /** Nanos from the crossing until the 5x5 chunks round you had all arrived, -1 while waiting. */
    private static long groundAt = -1, viewAt = -1;
    private static int framesAfter;
    private static final long[] recent = new long[120];
    private static int recentAt;

    private static void frame() {
        long now = System.nanoTime();
        if (lastFrame != 0) {
            long dt = now - lastFrame;
            if (crossedAt != 0) {
                worstAfter = Math.max(worstAfter, dt);
                framesAfter++;
            } else {
                recent[recentAt++ % recent.length] = dt;
            }
        }
        lastFrame = now;
    }

    private static void crossed(Minecraft mc, int from, int to) {
        worstBefore = 0;
        for (long dt : recent) worstBefore = Math.max(worstBefore, dt);
        java.util.Arrays.fill(recent, 0);
        crossedAt = System.nanoTime();
        worstAfter = 0;
        framesAfter = 0;
        groundAt = -1;
        viewAt = -1;
        mc.gui.getChat().addClientSystemMessage(Component.literal("[veil] crossed slab " + from + " -> " + to + ", measuring..."));
    }

    /** After a crossing: notes when the near and full view's chunks arrived, then reports after 3 seconds. */
    private static void watch(Minecraft mc, ClientLevel level, LocalPlayer player) {
        if (crossedAt == 0) return;
        long since = System.nanoTime() - crossedAt;
        int cx = player.chunkPosition().x(), cz = player.chunkPosition().z();
        if (groundAt < 0 && allLoaded(level, cx, cz, 2)) groundAt = since;
        int view = Math.min(8, mc.options.getEffectiveRenderDistance());
        if (viewAt < 0 && allLoaded(level, cx, cz, view)) viewAt = since;
        if (since < 3_000_000_000L && viewAt < 0) return;
        if (since < 1_000_000_000L) return;
        mc.gui.getChat().addClientSystemMessage(Component.literal(String.format(
                "[veil] worst frame %.1f ms after the jump (%.1f ms in the 2 s before), %d frames in %.1f s; near chunks in %s, view (r%d) in %s",
                worstAfter / 1e6, worstBefore / 1e6, framesAfter, since / 1e9,
                groundAt < 0 ? "not yet" : String.format("%.2f s", groundAt / 1e9), view,
                viewAt < 0 ? "not yet" : String.format("%.2f s", viewAt / 1e9))));
        crossedAt = 0;
    }

    private static boolean allLoaded(ClientLevel level, int cx, int cz, int r) {
        for (int x = -r; x <= r; x++)
            for (int z = -r; z <= r; z++)
                if (!level.hasChunk(cx + x, cz + z)) return false;
        return true;
    }
}
