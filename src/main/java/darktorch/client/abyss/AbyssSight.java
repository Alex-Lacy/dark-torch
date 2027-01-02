package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Moon;
import darktorch.abyss.Slabs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Vector3f;

/**
 * Seeing in the Abyss. Without the sight of a full abyssal set or the Abyssal Halo, only what glows (or what a star
 * lights) shows. With it you see the land itself, as far as the floor allows, in the floor's own colour.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class AbyssSight {
    private AbyssSight() {}

    /** How the land looks to someone who sees: the light on an unlit block, the haze, and where it starts and ends. */
    private record Look(Vector3f light, float r, float g, float b, float near, float far) {}

    /** Keter is white, the ground and the nothing round it; Chokmah is the night. They mustn't be taken for each other. */
    private static final Look KETER = new Look(new Vector3f(1.02f, 1.01f, 1), 0.71f, 0.7f, 0.7f, 4, 122);
    private static final Look CHOKMAH = new Look(new Vector3f(0.66f, 0.76f, 0.98f), 0.016f, 0.026f, 0.075f, 16, 116);

    private static final Look BINAH = new Look(new Vector3f(0.92f, 0.95f, 1), 0.038f, 0.048f, 0.056f, 10, 84);
    private static final Look CHESED = new Look(new Vector3f(0.86f, 0.93f, 1), 0.06f, 0.09f, 0.135f, 14, 112);
    private static final Look GEVURAH = new Look(new Vector3f(1, 0.84f, 0.78f), 0.115f, 0.03f, 0.022f, 12, 118);
    private static final Look NETZACH = new Look(new Vector3f(0.9f, 1, 0.86f), 0.1f, 0.122f, 0.088f, 12, 116);
    /** Da'at from the top down: the grey of the Ferryman's lamp, then nothing, then a paler dark coming up off the Deep. */
    private static final Look[] DAAT = {new Look(new Vector3f(1.05f, 1.05f, 1.05f), 0.1f, 0.1f, 0.1f, 14, 130), new Look(new Vector3f(0.62f, 0.62f, 0.62f), 0.028f, 0.028f, 0.028f, 8, 84), new Look(new Vector3f(0.92f, 0.92f, 0.92f), 0.15f, 0.15f, 0.15f, 20, 150)};

    /** Which of Da'at's three depths the player is in. */
    static int depth() {
        return Math.clamp((int) ((Slabs.LAND_MAX_Y - Minecraft.getInstance().player.getY()) / 200), 0, 2);
    }

    /** They run into one another over forty blocks. */
    private static Look daat() {
        double d = (Slabs.LAND_MAX_Y - Minecraft.getInstance().player.getY()) / 200;
        int k = d < 1.5 ? 0 : 1;
        float t = (float) Math.clamp((d - k - 1) * 5 + 0.5, 0, 1);
        Look a = DAAT[k], b = DAAT[k + 1];
        return new Look(new Vector3f(a.light).lerp(b.light, t), a.r + (b.r - a.r) * t, a.g + (b.g - a.g) * t, a.b + (b.b - a.b) * t, a.near + (b.near - a.near) * t, a.far + (b.far - a.far) * t);
    }
    /** Between Hearts it's dusk. {@link #tiferet} makes the lit country and the black one out of these. */
    private static final Look DUSK = new Look(new Vector3f(0.98f, 0.9f, 0.78f), 0.2f, 0.135f, 0.08f, 12, 120), DAY = new Look(new Vector3f(1, 0.94f, 0.82f), 0.76f, 0.6f, 0.37f, 62, 128);
    /** Hod, lamplit: old wood and paper, with a brown dusk at the end of every long room. */
    private static final Look HOD = new Look(new Vector3f(0.78f, 0.62f, 0.47f), 0.075f, 0.042f, 0.02f, 14, 112);
    /** Malkuth, and the fall to it: black, with nothing in the way of whatever does shine. */
    private static final Look KINGDOM = new Look(new Vector3f(0.62f, 0.6f, 0.58f), 0, 0, 0, 40, 132);
    /** Under heavy water, and with a Shroud's cloth over your head. */
    private static final Look UNDER = new Look(BINAH.light, 0.008f, 0.014f, 0.017f, 1, 13), BLIND = new Look(BINAH.light, 0, 0, 0, 0, 4);

    /** Out on the Ferryman's boat, the world goes white, and comes back on the other side. */
    private static final float WR = 0.5f, WG = 0.51f, WB = 0.53f;
    private static long ashore = -1000;

    private static float white() {
        Minecraft mc = Minecraft.getInstance();
        long now = mc.level.getGameTime();
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        if (mc.player.getVehicle() instanceof darktorch.abyss.mob.Ferryman f && f.state() == darktorch.abyss.mob.Ferryman.State.ROW) {
            float t = Math.clamp((f.since + part - 60) / (darktorch.abyss.mob.Ferryman.ROWS - 90), 0, 1);
            if (t > 0.5f) ashore = now;
            return t;
        }
        return now < ashore ? 0 : Math.clamp(1 - (now - ashore + part - 10) / 60f, 0, 1);
    }

    /** A living Heart lights its country for anyone. Round a dead one, dark sight only reaches 8 blocks, and a light in the hand a few more. */
    private static Look tiferet() {
        // The scales of the Disputers light their hall from wall to wall, for anyone: gold, and then red.
        float hall = HallRenderers.light, day = Math.max(TiferetSky.lit, hall), black = Math.max(TiferetSky.black * sight * (1 - hall), TiferetSky.out);
        if (hall > 0.01f) {
            Look gold = new Look(new Vector3f(1, 0.9f, 0.72f).mul(0.35f + 0.65f * hall), 0.2f, 0.13f, 0.05f, 9, 74), red = new Look(new Vector3f(SECOND).mul(0.35f + 0.65f * hall), 0.17f, 0.025f, 0.015f, 9, 74);
            float r = HallRenderers.red, k = 1 - r;
            return new Look(new Vector3f(gold.light).lerp(red.light, r), gold.r * k + red.r * r, gold.g * k + red.g * r, gold.b * k + red.b * r, 9, 74);
        }
        float far = DUSK.far + (DAY.far - DUSK.far) * day, near = DUSK.near + (DAY.near - DUSK.near) * day, reach = 8 + 16 * TiferetSky.torch;
        return new Look(new Vector3f(DUSK.light).lerp(DAY.light, day), (DUSK.r + (DAY.r - DUSK.r) * day) * (1 - black), (DUSK.g + (DAY.g - DUSK.g) * day) * (1 - black), (DUSK.b + (DAY.b - DUSK.b) * day) * (1 - black),
                near + (1 - near) * black, far + (reach - far) * black);
    }

    /** By the Moon's light, and with the head under the tide. */
    private static Look yesod() {
        float m = YesodSky.light();
        double eye = Minecraft.getInstance().gameRenderer.mainCamera().position().y;
        if (eye < YesodSky.tide() && eye > YesodSky.bed()) return new Look(new Vector3f(0.62f, 0.64f, 0.8f).mul(0.6f + 0.4f * m), 0.27f + 0.17f * m, 0.28f + 0.18f * m, 0.36f + 0.2f * m, 0, 8);
        return new Look(new Vector3f(0.4f, 0.37f, 0.6f).lerp(new Vector3f(0.86f, 0.87f, 1), m), 0.035f + 0.1f * m, 0.028f + 0.095f * m, 0.075f + 0.15f * m, 18, 126);
    }

    /** The light of the fight's second half. Red is what was designed; the other thing to try is a cold white, (0.82, 0.92, 1.1). */
    private static final Vector3f SECOND = new Vector3f(1, 0.44f, 0.36f);

    /** How much of a floor's look shows: all of it to dark sight, and to anyone in a living Heart's light. */
    private static float shown(int slab, float sight) {
        if (slab >= AbyssMap.FALL) return sight * failing(slab);
        return slab == AbyssMap.TIFERET ? Math.max(Math.max(sight, TiferetSky.lit), HallRenderers.light) : slab == AbyssMap.YESOD ? Math.max(sight, 0.55f + 0.45f * YesodSky.light()) : sight;
    }

    /** Dark sight fails on the way down to Malkuth, closing in and catching again less and less, and there it shows nothing at all. */
    private static float failing(int slab) {
        if (survey) return 1;
        if (slab >= AbyssMap.MALKUTH) return 0;
        Minecraft mc = Minecraft.getInstance();
        double start = Slabs.seamDepth(AbyssMap.YESOD) + Slabs.VEIL_HALF, end = Slabs.seamDepth(AbyssMap.MALKUTH - 1), t = (Slabs.exactDepth(slab, mc.player.getEyePosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false)).y) - start) / (end - start);
        double left = Math.clamp(1.15 - t * 1.25, 0, 1), beat = 0.5 + 0.5 * Math.sin(t * 95) * Math.sin(t * 41);
        return (float) (left * (1 - Math.clamp(t * 1.4 - 0.4, 0, 0.8) * beat));
    }

    private static Look look(int slab) {
        var p = Minecraft.getInstance().player;
        if (p.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)) return BLIND;
        if (p.isEyeInFluidType(darktorch.abyss.HeavyWater.TYPE.get())) return UNDER;
        Look usual = of(slab);
        // The game's own Darkness does nothing here, because the light and the fog are the floor's.
        var dark = p.getEffect(net.minecraft.world.effect.MobEffects.DARKNESS);
        if (dark == null || slab != AbyssMap.YESOD) return usual;
        float beat = 0.55f + 0.3f * (float) Math.sin((p.tickCount + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)) * 0.16f), k = 1 - beat * Math.min(1, dark.getDuration() / 40f);
        return new Look(new Vector3f(usual.light).mul(k), usual.r * k, usual.g * k, usual.b * k, usual.near, usual.far * (0.5f + 0.5f * k));
    }

    /** Lights a floor evenly, for taking pictures of what's built there. Nothing in the game turns it on. */
    private static boolean survey;
    private static final Look SURVEY = new Look(new Vector3f(0.75f, 0.72f, 0.7f), 0.1f, 0.09f, 0.1f, 120, 300);

    private static Look of(int slab) {
        if (survey) return SURVEY;
        Look all = floor(slab);
        if (slab == AbyssMap.TIFERET || slab == AbyssMap.HOD || slab >= AbyssMap.FALL || slab == AbyssMap.DAAT) return all;
        tint(slab);
        return new Look(new Vector3f(all.light).mul(1 + (TINT[0] - 1) * 0.3f, 1 + (TINT[1] - 1) * 0.3f, 1 + (TINT[2] - 1) * 0.3f), all.r * TINT[0], all.g * TINT[1], all.b * TINT[2], all.near, all.far * TINT[3]);
    }

    /** The air of the country underfoot, as shares of the floor's own: red, green, blue, and how far one sees. It changes over some seconds. */
    private static final float[] TINT = {1, 1, 1, 1};
    private static long tinted;

    private static float[] air(darktorch.abyss.Countries c) {
        return switch (c) {
            case KETER_DRIFTS -> new float[] {1, 1.01f, 1.03f, 0.9f};
            case KETER_BRAKE -> new float[] {0.86f, 0.82f, 0.78f, 0.9f};
            case KETER_SHARDS -> new float[] {1.05f, 1.02f, 0.94f, 1.08f};
            case KETER_FEATHERS -> new float[] {1.14f, 1.15f, 1.17f, 0.95f};
            case KETER_COURT -> new float[] {0.92f, 0.92f, 0.96f, 1.12f};
            case CHOKMAH_BURNING -> new float[] {2.6f, 1.2f, 0.6f, 1};
            case CHOKMAH_WHEELYARD -> new float[] {1.7f, 0.9f, 1.1f, 0.95f};
            case BINAH_SHORE -> new float[] {0.7f, 1.08f, 1.25f, 0.95f};
            case BINAH_WEEPING -> new float[] {1.3f, 0.85f, 1.35f, 0.92f};
            case CHESED_ICE -> new float[] {1.45f, 1.35f, 1.3f, 1.06f};
            case CHESED_KINGS_LAND -> new float[] {1.05f, 0.9f, 1.35f, 1.06f};
            case GEVURAH_CINDER -> new float[] {1.25f, 1.25f, 0.9f, 0.92f};
            case GEVURAH_WORKS -> new float[] {0.65f, 1.3f, 1.5f, 0.95f};
            case NETZACH_VINTAGE -> new float[] {1.25f, 0.85f, 1.2f, 0.95f};
            case NETZACH_VICTORY -> new float[] {1.4f, 1.2f, 0.75f, 1.08f};
            case YESOD_LOW -> new float[] {0.8f, 1.1f, 1.08f, 0.94f};
            case YESOD_IVORY -> new float[] {1.25f, 1.12f, 0.86f, 0.98f};
            default -> new float[] {1, 1, 1, 1};
        };
    }

    private static void tint(int slab) {
        long now = System.nanoTime();
        float dt = (now - tinted) / 1e9f;
        if (dt < 0.05f) return;
        tinted = now;
        AbyssMap map = AbyssLight.client();
        if (map == null) return;
        Vec3 p = virtual(Minecraft.getInstance().player.position());
        darktorch.abyss.Countries c = darktorch.abyss.Countries.at(map, slab, p.x, p.y, p.z);
        float[] to = c == null ? new float[] {1, 1, 1, 1} : air(c);
        // After a while away it's simply the country one is in.
        float k = dt > 3 ? 1 : 1 - (float) Math.exp(-dt / 2.5f);
        for (int n = 0; n < 4; n++) TINT[n] += (to[n] - TINT[n]) * k;
    }

    private static Look floor(int slab) {
        return slab == AbyssMap.KETER ? KETER : slab == AbyssMap.CHOKMAH ? CHOKMAH : slab == AbyssMap.CHESED ? CHESED : slab == AbyssMap.DAAT ? daat() : slab == AbyssMap.GEVURAH ? GEVURAH : slab == AbyssMap.TIFERET ? tiferet() : slab == AbyssMap.NETZACH ? NETZACH : slab == AbyssMap.HOD ? HOD : slab == AbyssMap.YESOD ? yesod() : slab >= AbyssMap.FALL ? KINGDOM : BINAH;
    }

    /** The slab the camera is in, or -1 if it isn't in the Abyss. */
    static int slab() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null || level.dimension() != Abyss.LEVEL) return -1;
        return Slabs.slabAt((long) Math.floor(mc.player.getX()), (long) Math.floor(mc.player.getZ()));
    }

    /** Eases between seeing and not, so gear going on or off doesn't snap. */
    static float sight;
    private static long last;

    private static float sight() {
        long now = System.nanoTime();
        float dt = Math.min(0.25f, (now - last) / 1e9f), target = darktorch.client.Abyss.seesThrough() ? 1 : 0;
        last = now;
        sight += Math.clamp(target - sight, -dt * 1.5f, dt * 1.5f);
        return sight;
    }

    /** Dark sight as a shader pack's night vision, 0 to 1, or -1 outside the Abyss (ShaderPacks). */
    static float forPacks() {
        int slab = slab();
        return slab < 0 ? -1 : Math.clamp(shown(slab, sight()), 0, 1) * (slab == AbyssMap.CHOKMAH ? StarSky.dark() : 1);
    }

    public static void lightmap(LightmapRenderState state) {
        int slab = slab();
        if (slab < 0) return;
        float s = shown(slab, sight());
        state.ambientColor = new Vector3f(look(slab).light).mul(s);
        // Lightning shows the land to anyone, for as long as it lasts.
        float flash = ChesedSky.flash();
        if (flash > 0) state.ambientColor = new Vector3f(state.ambientColor).add(0.55f * flash, 0.62f * flash, 0.8f * flash);
        state.skyFactor = 0;
        state.nightVisionEffectIntensity = 0;
        // Brightness lifts shadows, which would undo the dark; keep it where it does nothing.
        state.brightness = 0;
        state.blockFactor += flare() * 1.2f;
        if (slab == AbyssMap.CHOKMAH) StarSky.lightmap(state);
        // In the red half, light from anything is red.
        if (slab == AbyssMap.TIFERET && HallRenderers.red * HallRenderers.light > 0.01f) state.blockLightTint = new Vector3f(state.blockLightTint).lerp(SECOND, HallRenderers.red * HallRenderers.light);
        if (slab == AbyssMap.TIFERET) state.blockFactor *= 1 - 0.8f * TiferetSky.out;
    }

    /** How bright the nearest star's flare is here, 0 to 1. */
    static float flare() {
        Minecraft mc = Minecraft.getInstance();
        AbyssMap map = AbyssLight.client();
        if (map == null || mc.player == null || slab() != AbyssMap.CHOKMAH) return 0;
        Vec3 p = virtual(mc.player.getEyePosition());
        AbyssMap.Star star = map.nearestStar(AbyssMap.CHOKMAH, p.x, p.y, p.z, 90);
        return star == null ? 0 : darktorch.abyss.StarLife.flare(map, star, mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
    }

    /** A real position moved to the shared coordinates the map uses. */
    static Vec3 virtual(Vec3 real) {
        return Slabs.virtual(real);
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog event) {
        int slab = slab();
        if (slab < 0) return;
        Look look = look(slab);
        float w = (float) Math.sqrt(white());
        float in = slab == AbyssMap.CHOKMAH ? StarSky.inside() : 0;
        if (in > 0) {
            event.setNearPlaneDistance(0);
            event.setFarPlaneDistance(look.far + (9 - look.far) * in);
            return;
        }
        // Each open eye pushes the edge of the dark back a little (abyss-eyes-spec.md section 3).
        float eyes = darktorch.abyss.AbyssEyes.sight(Minecraft.getInstance().player);
        event.setNearPlaneDistance(look.near * eyes * (1 - w));
        event.setFarPlaneDistance(look.far * eyes + (3 - look.far * eyes) * w);
    }

    @SubscribeEvent
    public static void fogColour(ViewportEvent.ComputeFogColor event) {
        int slab = slab();
        if (slab < 0) return;
        Look look = look(slab);
        float flash = ChesedSky.flash();
        float w = white(), sight = shown(slab, AbyssSight.sight) * (slab == AbyssMap.CHOKMAH ? StarSky.dark() : 1);
        event.setRed((look.r * sight + 0.09f * flash) * (1 - w) + WR * w);
        event.setGreen((look.g * sight + 0.13f * flash) * (1 - w) + WG * w);
        event.setBlue((look.b * sight + 0.2f * flash) * (1 - w) + WB * w);
        float in = slab == AbyssMap.CHOKMAH ? StarSky.inside() : 0;
        if (in > 0) {
            event.setRed(event.getRed() + (0.95f - event.getRed()) * in);
            event.setGreen(event.getGreen() + (0.3f - event.getGreen()) * in);
            event.setBlue(event.getBlue() + (0.05f - event.getBlue()) * in);
        }
    }
}
