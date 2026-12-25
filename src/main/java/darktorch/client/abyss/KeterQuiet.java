package darktorch.client.abyss;

import com.mojang.blaze3d.audio.Channel;
import com.mojang.logging.LogUtils;
import darktorch.DarkTorchMod;
import darktorch.DarkFluids;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.EXTEfx;
import org.jspecify.annotations.Nullable;

/**
 * Two things about Keter that only the one who's there would notice. Every sound is heard as if through a hand's depth of ash. And beside a still
 * pool, once in a while, there's the shadow of somebody standing there, and nobody to cast it.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class KeterQuiet {
    private KeterQuiet() {}

    private static boolean here;

    // ---- The hush ----

    /** How loud a sound still is, and how much of the top of it is left. */
    private static final float LOUD = 0.5f, TOP = 0.09f;
    /** The filter that does it, made on the sound thread when it's first wanted. 0 is not yet, and -1 is that this sound card can't. */
    private static int filter;
    private static java.lang.reflect.@Nullable Field source;

    /** Called on the sound thread, as each sound that isn't music starts. */
    @SubscribeEvent
    public static void hush(PlaySoundSourceEvent event) {
        if (!here || filter < 0) return;
        SoundSource kind = event.getSound().getSource();
        // Not the menus, and not the floor's own wind, which is made to be heard here.
        if (kind == SoundSource.MASTER || kind == SoundSource.MUSIC || kind == SoundSource.AMBIENT || kind == SoundSource.UI) return;
        try {
            if (filter == 0) {
                long device = ALC10.alcGetContextsDevice(ALC10.alcGetCurrentContext());
                if (device == 0 || !ALC.createCapabilities(device).ALC_EXT_EFX) {
                    filter = -1;
                    return;
                }
                source = ObfuscationReflectionHelper.findField(Channel.class, "source");
                int made = EXTEfx.alGenFilters();
                EXTEfx.alFilteri(made, EXTEfx.AL_FILTER_TYPE, EXTEfx.AL_FILTER_LOWPASS);
                EXTEfx.alFilterf(made, EXTEfx.AL_LOWPASS_GAIN, LOUD);
                EXTEfx.alFilterf(made, EXTEfx.AL_LOWPASS_GAINHF, TOP);
                filter = AL10.alGetError() == AL10.AL_NO_ERROR ? made : -1;
            }
            if (filter > 0) AL11.alSourcei(source.getInt(event.getChannel()), EXTEfx.AL_DIRECT_FILTER, filter);
            // Left alone, the game would blame the next thing it plays.
            AL10.alGetError();
        } catch (Exception | LinkageError e) {
            filter = -1;
            LogUtils.getLogger().warn("Keter's sounds can't be muffled here", e);
        }
    }

    /** The sound engine was started again, on another device perhaps, and its filters went with it. */
    @SubscribeEvent
    public static void again(net.neoforged.neoforge.client.event.sound.SoundEngineLoadEvent event) {
        filter = 0;
    }

    // ---- The shadow ----

    /** One pool in this many has it, how near you have to come for it to be gone, and how long it stays, in ticks. */
    private static final int ONE_IN = 5, STAYS = 20 * 25;
    private static final double GONE = 5.5;

    private static @Nullable Vec3 at;
    private static double away;
    private static float dark, before;
    private static int left;
    /** The last pool looked at, so that it's settled once whether there's a shadow by it. */
    private static @Nullable BlockPos pool;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            here = false;
            at = null;
            pool = null;
            return;
        }
        if (mc.isPaused()) return;
        here = mc.level.dimension() == Abyss.LEVEL && Slabs.slabAt(p.getBlockX(), p.getBlockZ()) == AbyssMap.KETER;
        before = dark;
        if (at != null) {
            boolean go = !here || --left < 0 || p.position().distanceToSqr(at) < GONE * GONE;
            dark = Math.clamp(dark + (go ? -0.12f : 0.02f), 0, 1);
            if (go && dark <= 0) at = null;
            return;
        }
        dark = 0;
        if (!here || p.tickCount % 20 != 0) return;
        look(mc, p);
    }

    /** Finds a still pool close by, and somewhere on the far side of it for somebody to have stood. */
    private static void look(Minecraft mc, LocalPlayer p) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        double x = 0, z = 0;
        int n = 0, y = 0;
        for (int dx = -22; dx <= 22; dx += 2)
            for (int dz = -22; dz <= 22; dz += 2)
                for (int dy = 6; dy >= -12; dy--) {
                    m.set(p.getBlockX() + dx, p.getBlockY() + dy, p.getBlockZ() + dz);
                    if (!mc.level.getBlockState(m).is(DarkFluids.BRIGHTWATER_BLOCK.get())) continue;
                    x += m.getX() + 0.5;
                    z += m.getZ() + 0.5;
                    y = m.getY();
                    n++;
                    break;
                }
        if (n < 6) return;
        x /= n;
        z /= n;
        BlockPos middle = BlockPos.containing(x, y, z);
        if (pool != null && pool.distSqr(middle) < 60 * 60) return;
        pool = middle;
        if (always || mc.level.getRandom().nextInt(ONE_IN) == 0) {
            away = Math.atan2(z - p.getZ(), x - p.getX());
            for (int d = 2; d < 14; d++) for (int dy = 3; dy >= -3; dy--) {
                m.set(x + Math.cos(away) * d, y + dy, z + Math.sin(away) * d);
                if (!mc.level.getBlockState(m).isSolid() || flooded(mc, m) || mc.level.getBlockState(m.above()).isSolid() || !mc.level.getFluidState(m.above()).isEmpty()) continue;
                at = new Vec3(m.getX() + 0.5, m.getY() + 1.02, m.getZ() + 0.5);
                left = STAYS;
                return;
            }
        }
    }

    private static boolean flooded(Minecraft mc, BlockPos at) {
        return !mc.level.getFluidState(at).isEmpty();
    }

    private static boolean always;

    /** For taking pictures: by every pool. */
    public static void always(boolean on) {
        always = on;
        pool = null;
    }

    /** A person's outline from the feet up, as half widths at heights, in blocks. The arms hang a little clear of the sides. */
    private static final float[][] BODY = {{0, 0.09f, 0.23f}, {0.75f, 0.02f, 0.25f}, {0.75f, 0, 0.25f}, {1.42f, 0, 0.27f}, {1.42f, 0, 0.24f}, {1.9f, 0, 0.24f}}, ARM = {{0.72f, 0.31f, 0.44f}, {1.42f, 0.27f, 0.47f}};

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (at == null || mc.level == null) return;
        Vec3 o = at.subtract(mc.gameRenderer.mainCamera().position());
        float a = Mth.lerp(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), before, dark) * 0.62f;
        // The pool is what shines, so it lies away from the water, with its feet at the edge.
        double tx = Math.cos(away), tz = Math.sin(away), sway = Math.sin(mc.level.getGameTime() * 0.03) * 0.02;
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (pose, out) -> {
            for (int side = -1; side <= 1; side += 2) {
                for (int k = 0; k + 1 < BODY.length; k += 2) part(pose, out, o, tx, tz, BODY[k], BODY[k + 1], side, a, sway);
                part(pose, out, o, tx, tz, ARM[0], ARM[1], side, a, sway);
            }
        });
    }

    private static void part(com.mojang.blaze3d.vertex.PoseStack.Pose pose, com.mojang.blaze3d.vertex.VertexConsumer out, Vec3 o, double tx, double tz, float[] low, float[] high, int side, float a, double sway) {
        double long_ = 1.75;
        double[][] q = {{low[0], low[1]}, {low[0], low[2]}, {high[0], high[2]}, {high[0], high[1]}};
        for (int turn = 0; turn < 2; turn++) for (int k = 0; k < 4; k++) {
            double[] c = q[turn == 0 ? k : 3 - k];
            double along = c[0] * long_, across = c[1] * side * 1.15 + sway * c[0];
            // Fainter toward the head, as a long shadow is.
            AbyssSky.vertex(pose, out, o.x + tx * along - tz * across, o.y, o.z + tz * along + tx * across, 24, 22, 28, a * (float) (1 - 0.16 * c[0]));
        }
    }
}
