package darktorch.court.trial;

import darktorch.court.Accuser;
import darktorch.court.Executioner;
import darktorch.music.MusicDirector;
import darktorch.music.MusicNet;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;

/**
 * The trial's music (sound/music-layers-spec.md): three growing songs and the ending. Rounds 1 to 3 share one song,
 * its step the round, thinning to its hold in the pauses. The Accuser's steps up at half health and ducks while he
 * reads. The Executioner's thins to its hold for each block scene and comes back a step higher; silence while he
 * kneels; the ending on the last blow. The player is the fight's anchor, so the music never loses it.
 */
final class TrialMusic {
    private TrialMusic() {}

    /** How often the fight is told to the client, in ticks (the client lets it lapse after 40). */
    static final int EVERY = 10;
    private static final Set<Trial.Fight> SENTENCED = Collections.newSetFromMap(new WeakHashMap<>());

    static void tick(Trial.Fight f, ServerPlayer p) {
        if (f.round == 5 && f.executioner() != null && f.executioner().action() == Executioner.SENTENCED) SENTENCED.add(f);
        if (f.ticks % EVERY != 0) return;
        boolean fighting = f.phase == Trial.FALLING || f.phase == Trial.FIGHTING;
        String song;
        int phase;
        if (f.round <= 3) {
            song = "trial.rounds";
            phase = fighting && f.round >= 1 ? f.round : MusicDirector.HOLD;
        } else if (f.round == 4) {
            song = "trial.accuser";
            Accuser a = f.accuser();
            phase = !fighting || a == null ? MusicDirector.HOLD : (a.formTwo() ? 2 : 1) + (reading(a) ? MusicDirector.DUCK : 0);
        } else {
            Executioner e = f.executioner();
            if (SENTENCED.contains(f)) {
                song = "trial.end";
                phase = 1;
            } else {
                song = "trial.executioner";
                phase = !fighting || e == null ? MusicDirector.HOLD : e.kneeling() ? MusicDirector.SILENT : e.inScene() ? MusicDirector.HOLD : e.form();
            }
        }
        MusicNet.fight(p, song, p.getId(), true, phase);
    }

    /** While a scroll is open and its counts are read, the song steps back. */
    static boolean reading(Accuser a) {
        int act = a.action();
        return act == Accuser.OPENING || act == Accuser.READING || act == Accuser.HOLDING;
    }

    static void over(ServerPlayer p) {
        MusicNet.over(p, p.getId());
    }
}
