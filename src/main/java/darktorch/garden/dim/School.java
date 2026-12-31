package darktorch.garden.dim;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

/**
 * The School (the Dark Room spec, section 17.2): a window with a lectern in a cell. An elder that lives there teaches everyone else there its trick, one at a time,
 * and your Dim comes by the elder's best knack more easily while it lives there. Two elders whose line could grow an heirloom act it out for the young one.
 */
final class School {
    private School() {}

    /** Between two lessons, with somebody near to see them; what one lesson's parts take; and between two plays. */
    static final int LESSON = 500, TELLS = 60, SHOWS = 45, PLAY = 700, PLAYS = 120;

    static boolean teaches(Nook n, Resident r) {
        return n.lectern != null && r.elder && r.nook == n && r.out == Resident.Out.HOME;
    }

    static boolean hasElder(Nook n, Household h) {
        for (Resident r : h.each()) if (teaches(n, r)) return true;
        return false;
    }

    /** An elder's trick: each of a line has its own, and none the one its household teaches friends' Dims. */
    static int trick(Household h, Resident elder) {
        return Company.TRICKS[Math.floorMod(h.owner.hashCode() + 1 + elder.lives, Company.TRICKS.length)];
    }

    /** How many fewer finished things a point in a knack costs a Dim that lives here. */
    static int eases(ServerLevel level, Nook n, Household h, Resident dim, int knack) {
        if (dim.nook != n) return 0;
        for (Resident r : h.each()) if (r != dim && teaches(n, r) && Knacks.strongest(r)[0] == knack) return 1;
        return 0;
    }

    /** Called every ten ticks while a window is quiet. True if a lesson or a play has just begun. */
    static boolean think(ServerLevel level, Nook n, Household h) {
        if (n.lectern == null) return false;
        long now = level.getGameTime();
        if (n.lessonAt == 0) n.lessonAt = now + LESSON / 4;
        if (n.playAt == 0) n.playAt = now + PLAY / 2;
        if (now >= n.playAt) {
            n.playAt = now + PLAY;
            if (plays(level, n, h)) return true;
        }
        if (now < n.lessonAt) return false;
        n.lessonAt = now + LESSON;
        Resident yours = h.yours();
        for (Resident elder : h.all()) {
            if (!awake(n, elder) || !teaches(n, elder)) continue;
            int trick = trick(h, elder);
            Resident pupil = null;
            for (Resident r : h.all()) {
                if (r == elder || r.elder || !awake(n, r) || r.learnt.contains(trick)) continue;
                if (pupil == null || r == yours) pupil = r;
            }
            if (pupil == null) continue;
            lesson(level, n, h, elder, pupil, trick);
            return true;
        }
        return false;
    }

    private static boolean awake(Nook n, Resident r) {
        return r.nook == n && r.body() != null && !r.body.hopping() && !r.body.is(Dim.ASLEEP) && !r.body.is(Dim.OUTLINE) && !r.body.steppedBack();
    }

    private static void lesson(ServerLevel level, Nook n, Household h, Resident elder, Resident pupil, int trick) {
        n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + TELLS + 2 * SHOWS);
        elder.body.lookAt(pupil.at);
        pupil.body.lookAt(elder.at);
        elder.body.act(Dim.TEACH, 0);
        pupil.body.act(Dim.LEARN, 0);
        int[] began = {elder.body.actTick(), pupil.body.actTick()};
        // A tap calls whoever it calls, and then there is no more of this lesson; it is given again another time.
        BooleanSupplier still = () -> !n.held && n.show == null && awake(n, elder) && awake(n, pupil) && elder.body.actTick() == began[0] && pupil.body.actTick() == began[1];
        Nooks.later(level, TELLS, () -> {
            if (!still.getAsBoolean()) return;
            elder.body.act(trick, 0);
            began[0] = elder.body.actTick();
        });
        Nooks.later(level, TELLS + SHOWS, () -> {
            if (!still.getAsBoolean()) return;
            pupil.body.act(trick, 0);
            pupil.learnt.add(trick);
            Firsts.deed(h, pupil, Firsts.LEARNED);
            Roost.of(level.getServer()).setDirty();
        });
    }

    /** The two elders of an heirloom, both teaching here, show the young one what they could make together. */
    private static boolean plays(ServerLevel level, Nook n, Household h) {
        Resident young = h.yours();
        if (young == null || young.elder || young.grown != 0 || !awake(n, young)) return false;
        List<Growing.Heirloom> can = Growing.HEIRLOOMS.stream().filter(x -> actor(n, h, x.one()) != null && actor(n, h, x.other()) != null).toList();
        if (can.isEmpty()) return false;
        Growing.Heirloom x = can.get(level.getRandom().nextInt(can.size()));
        n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + PLAYS);
        Resident a = actor(n, h, x.one()), b = actor(n, h, x.other());
        a.body.lookAt(b.at);
        b.body.lookAt(a.at);
        young.body.lookAt(a.at);
        for (Resident r : List.of(a, b)) {
            r.body.act(Dim.ACT_OUT, x.body());
            int began = r.body.actTick();
            Nooks.later(level, PLAYS, () -> {
                if (r.body() != null && r.body.act() == Dim.ACT_OUT && r.body.actTick() == began) r.body.act(Dim.IDLE, 0);
            });
        }
        return true;
    }

    private static @Nullable Resident actor(Nook n, Household h, int body) {
        for (Resident r : h.all()) if (teaches(n, r) && awake(n, r) && Growing.body(r.grown) == body) return r;
        return null;
    }

    /** What everyone here faces while there is nobody to teach them. */
    static @Nullable BlockPos waitsFor(Nook n, Household h) {
        return n.lectern == null || hasElder(n, h) ? null : n.lectern;
    }
}
