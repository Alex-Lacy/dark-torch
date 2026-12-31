package darktorch.garden.fledge.client;

import darktorch.garden.fledge.Fist;
import darktorch.garden.fledge.Fledge;
import darktorch.garden.fledge.FledgeBird;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Whose fist is up, and what's on it: as the server says, and one's own at once, without waiting to be told. */
final class Fists {
    private Fists() {}

    /** One's own fist stays up for so long after a press (ticks). */
    private static final int UP = 12;
    private static final Map<UUID, Fist> SEEN = new HashMap<>();
    private static long mineUntil;

    static void forget() {
        SEEN.clear();
        mineUntil = 0;
    }

    private static Fist of(Player p) {
        Fist f = p.getExistingDataOrNull(Fledge.FIST);
        return f == null ? Fist.DOWN : f;
    }

    /** This player has pressed. */
    static void raise(Player me) {
        if (of(me).bird() != null) return;
        FistBird.show(me.getUUID(), null, me.level().getGameTime());
        mineUntil = me.level().getGameTime() + UP;
        SEEN.put(me.getUUID(), Fist.RAISED);
    }

    /** Whether it's drawn on somebody's fist, and not where it is. What the fist holds is heard of a tick before what the bird does: going by the fist alone, it's never missing from both. */
    static boolean onFist(FledgeBird bird) {
        for (Player p : bird.level().players()) {
            Fist f = of(p);
            if (f.bird() != null && f.body() == bird.getId()) return bird.level().getGameTime() >= f.since();
        }
        return false;
    }

    /** Only when what's said changes, so that a fist put up by {@link FledgeShow} stays up. */
    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        for (Player p : mc.level.players()) {
            Fist now = of(p), was = SEEN.getOrDefault(p.getUUID(), Fist.DOWN);
            if (now.equals(was) || p == mc.player && !now.up() && mc.level.getGameTime() < mineUntil) continue;
            SEEN.put(p.getUUID(), now);
            if (!now.up()) FistBird.hide(p.getUUID());
            else FistBird.show(p.getUUID(), now.bird() == null ? null : BirdLook.of(now.bird(), now.chick(), now.stray()), now.since(), now.lands(), now.beat());
        }
    }
}
