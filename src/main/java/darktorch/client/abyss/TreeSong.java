package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Eden;
import darktorch.abyss.Slabs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * Da'at has no music but this: a song that comes up once you're in the clearing round a tree that's really there, and goes when you leave it.
 * It is played apart from the floors' music, so its event must not begin with {@code music.abyss.daat}, which would make it that floor's.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class TreeSong {
    private TreeSong() {}

    private static final SoundEvent SONG = SoundEvent.createVariableRangeEvent(DarkTorchMod.id("music.tree"));
    /** How loud it is, how long it takes to come and to go, and how long you must have been away for it to start again, all in ticks. */
    private static final float LOUD = 0.7f;
    private static final int COMES = 100, GOES = 120, AGAIN = 20 * 60, LOOKS = 5;
    /** Going faster than this, in blocks a tick, you're only passing. One that was left this soon, in ticks, counts as not played. */
    private static final double PAST = 0.9;
    private static final int BARELY = 20 * 30;

    private static @Nullable Playing song;
    /** The tree it was last played for, and how long since you stood by it. */
    private static long tree;
    private static int away = AGAIN;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            song = null;
            away = AGAIN;
            return;
        }
        if (mc.isPaused() || p.tickCount % LOOKS != 0) return;
        boolean near = song != null && !song.isStopped();
        AbyssMap map = AbyssSight.slab() == AbyssMap.DAAT ? AbyssLight.client() : null;
        // There's no ground here to stand on, only the tree itself to hold to. Somebody dropping straight past it doesn't bring the song on.
        AbyssMap.Island i = map == null || !p.isAlive() ? null : Eden.clearing(map, Slabs.virtual(p.position()));
        if (i != null && !near && p.getDeltaMovement().lengthSqr() > PAST * PAST) i = null;
        if (song != null) song.stay = i != null && i.hash() == tree;
        if (i == null) {
            if (away < AGAIN) away += LOOKS;
            return;
        }
        boolean fresh = i.hash() != tree || away >= AGAIN || song != null && song.played < BARELY;
        if (fresh && !near && mc.getSoundManager().getSoundEvent(SONG.location()) != null) {
            tree = i.hash();
            song = new Playing();
            mc.getSoundManager().play(song);
        }
        if (i.hash() == tree) away = 0;
    }

    private static final class Playing extends AbstractTickableSoundInstance {
        private boolean stay = true;
        private int played;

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
            if (stay) played++;
            volume = Math.clamp(volume + (stay ? LOUD / COMES : -LOUD / GOES), 0, LOUD);
            if (!stay && volume <= 0) stop();
        }
    }
}
