package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssSounds;
import darktorch.abyss.Slabs;
import darktorch.music.MusicNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * Each floor's background bed (sound/abyss-sounds/README.md): one quiet loop at the listener, fading in and out over
 * about four seconds at a floor's edge, and gone for any boss fight so it never plays over a boss's silence. Tiferet's
 * is for the dark country between its lit cities. Binah's far bell and Gevurah's far hammer come now and then.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class AbyssAmbience {
    private AbyssAmbience() {}

    /** Ticks to fade a bed fully in or out. */
    private static final int FADE = 80;
    /** About how often, in ticks, the far bell and the far hammer sound. */
    private static final int BELL_EVERY = 20 * 60 * 3, HAMMER_EVERY = 20 * 60 * 4;

    private static @Nullable Bed playing;

    private static @Nullable SoundEvent bed(Minecraft mc) {
        if (mc.level.dimension() != Abyss.LEVEL || !MusicNet.fights().isEmpty()) return null;
        int slab = Slabs.slabAt((long) Math.floor(mc.player.getX()), (long) Math.floor(mc.player.getZ()));
        return switch (slab) {
            case AbyssMap.KETER -> AbyssSounds.AMBIENT_KETER.get();
            case AbyssMap.CHOKMAH -> AbyssSounds.AMBIENT_CHOKMAH.get();
            case AbyssMap.BINAH -> AbyssSounds.AMBIENT_BINAH.get();
            case AbyssMap.CHESED -> AbyssSounds.AMBIENT_CHESED.get();
            case AbyssMap.GEVURAH -> AbyssSounds.AMBIENT_GEVURAH.get();
            case AbyssMap.TIFERET -> darktorch.client.AbyssMusicClient.inLivingCity(mc) ? null : AbyssSounds.AMBIENT_TIFERET_DARK.get();
            case AbyssMap.NETZACH -> AbyssSounds.AMBIENT_NETZACH.get();
            case AbyssMap.HOD -> AbyssSounds.AMBIENT_HOD.get();
            case AbyssMap.YESOD -> AbyssSounds.AMBIENT_YESOD.get();
            case AbyssMap.MALKUTH -> AbyssSounds.AMBIENT_MALKUTH.get();
            default -> null;
        };
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            if (playing != null) playing.end();
            playing = null;
            return;
        }
        if (mc.isPaused()) return;
        SoundEvent want = bed(mc);
        if (playing != null && playing.isStopped()) playing = null;
        if (playing != null) {
            if (playing.sound == want) playing.fadeIn();
            else playing.fadeOut();
        } else if (want != null) {
            playing = new Bed(want);
            mc.getSoundManager().play(playing);
        }
        if (want == null) return;
        int slab = Slabs.slabAt((long) Math.floor(mc.player.getX()), (long) Math.floor(mc.player.getZ()));
        var r = mc.level.getRandom();
        if (slab == AbyssMap.BINAH && r.nextInt(BELL_EVERY) == 0) far(mc, AbyssSounds.AMBIENT_BINAH_BELL.get(), 120);
        if (slab == AbyssMap.GEVURAH && r.nextInt(HAMMER_EVERY) == 0) far(mc, AbyssSounds.AMBIENT_GEVURAH_HAMMER.get(), 90);
    }

    /** One sound from far off in a random direction, at the horizon. */
    private static void far(Minecraft mc, SoundEvent sound, double away) {
        double a = mc.level.getRandom().nextDouble() * Math.PI * 2;
        double x = mc.player.getX() + Math.cos(a) * away, z = mc.player.getZ() + Math.sin(a) * away;
        // Played at the listener's ear distance but from its direction: past 16 blocks a sound fades to nothing.
        double near = 14 / away;
        mc.getSoundManager().play(new SimpleSoundInstance(sound, SoundSource.AMBIENT, 1, 1, SoundInstance.createUnseededRandom(),
                mc.player.getX() + (x - mc.player.getX()) * near, mc.player.getY() + 4, mc.player.getZ() + (z - mc.player.getZ()) * near));
    }

    private static final class Bed extends AbstractTickableSoundInstance {
        final SoundEvent sound;
        private int fade = 1, dir = 1;

        Bed(SoundEvent sound) {
            super(sound, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
            this.sound = sound;
            looping = true;
            delay = 0;
            relative = true;
            attenuation = SoundInstance.Attenuation.NONE;
            volume = 0.01f;
        }

        void fadeIn() {
            dir = 1;
        }

        void fadeOut() {
            dir = -1;
        }

        boolean gone() {
            return dir < 0 && fade <= 0 || isStopped();
        }

        void end() {
            stop();
        }

        @Override
        public void tick() {
            fade = Math.clamp(fade + dir, 0, FADE);
            volume = Math.max(0.001f, fade / (float) FADE);
            if (dir < 0 && fade == 0) stop();
        }
    }
}
