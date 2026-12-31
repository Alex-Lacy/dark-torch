package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Graves;
import darktorch.abyss.Slabs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.jspecify.annotations.Nullable;

/**
 * The Warden's own tune, slow and quiet, for anyone who walks into a graveyard at rest. The floor's song makes way for it, and it for any fight.
 * It is played apart from the floors' music, so its event must not begin with {@code music.abyss.binah}, which would make it that floor's.
 */
public final class RestSong {
    private RestSong() {}

    private static final SoundEvent SONG = SoundEvent.createVariableRangeEvent(DarkTorchMod.id("music.rest"));
    private static final float LOUD = 0.7f;
    /** In ticks: how long it takes to come, to go, and to go for a fight; how long you must have been away for it to start again; and how long after the Warden falls. */
    private static final int COMES = 100, GOES = 120, YIELDS = 30, AGAIN = 20 * 60 * 10, AFTER = 200;
    /** How far outside the fence it's still heard. */
    private static final double ROUND = 8;

    private static @Nullable Playing song;
    private static int away = AGAIN;
    private static boolean wants;

    /** Once a tick, from the Abyss's music. True while the floor's own music should be silent for it. */
    public static boolean tick(Minecraft mc, boolean fight, boolean on, java.util.function.BooleanSupplier quiet) {
        boolean sounding = song != null && !song.isStopped() && mc.getSoundManager().isActive(song);
        if (mc.isPaused()) return sounding || wants;
        AbyssMap map = AbyssSight.slab() == AbyssMap.BINAH ? AbyssLight.client() : null;
        AbyssMap.Island i = map == null || !mc.player.isAlive() ? null : Graves.near(map, Slabs.virtual(mc.player.position()), ROUND);
        boolean here = i != null && Graves.rested(i, mc.level.getGameTime()) >= AFTER;
        if (song != null) {
            song.stay = here && !fight;
            song.fight = fight;
        }
        if (sounding) {
            if (here) away = 0;
            wants = false;
            return true;
        }
        wants = here && on && !fight && (wants || away >= AGAIN) && mc.getSoundManager().getSoundEvent(SONG.location()) != null;
        if (wants && quiet.getAsBoolean()) {
            song = new Playing();
            mc.getSoundManager().play(song);
            wants = false;
            away = 0;
            return true;
        }
        if (here) {
            if (!wants) away = 0;
        } else if (away < AGAIN) away++;
        return wants;
    }

    /** Out of the world: the next one starts afresh. */
    public static void left() {
        song = null;
        wants = false;
        away = AGAIN;
    }

    private static final class Playing extends AbstractTickableSoundInstance {
        private boolean stay = true, fight;

        Playing() {
            super(SONG, SoundSource.MUSIC, SoundInstance.createUnseededRandom());
            relative = true;
            attenuation = Attenuation.NONE;
            volume = 0;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            volume = Math.clamp(volume + (stay ? LOUD / COMES : -LOUD / (fight ? YIELDS : GOES)), 0, LOUD);
            if (!stay && volume <= 0) stop();
        }
    }
}
