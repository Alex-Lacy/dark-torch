package darktorch.garden.dim;

import java.util.List;
import net.minecraft.server.level.ServerLevel;

/**
 * Growing up (the Dark Room spec, section 17.3): what a Dim would become now, read from its knacks, what it drank and its bond, thrown as its shadow once its firsts
 * are done; and the change itself, at the end of the next torch show its owner holds.
 */
public final class Growing {
    private Growing() {}

    /** How long the change takes, and from when in it the body is the new one. */
    static final int TICKS = 100, TURNS = 60;
    /** The flames' colours, warm, cold and strange, as they pass on. */
    static final int[] COLOURS = {0xFFA028, 0x58C8F8, 0xD868D0};

    /** An heirloom: the body, the two elders it needs, and the two knacks. */
    record Heirloom(int body, int one, int other, int knack, int second) {}

    static final List<Heirloom> HEIRLOOMS = List.of(new Heirloom(Dim.FLICKER, Dim.LEAPER, Dim.COWL, Dim.SPRING, Dim.SLIP), new Heirloom(Dim.GEYSER, Dim.LEAPER, Dim.CASK, Dim.SPRING, Dim.THIRST),
            new Heirloom(Dim.LIGHTHOUSE, Dim.BEACON, Dim.CASK, Dim.GLOW, Dim.THIRST), new Heirloom(Dim.CORONA, Dim.BEACON, Dim.COWL, Dim.GLOW, Dim.SLIP));

    static int body(int look) { return look & 15; }
    static int flame(int look) { return look >> 4 & 3; }

    /** Which flame a family of light feeds: 0 warm, 1 cold, 2 strange. */
    static int flameOf(Kind family) {
        return switch (family) {
            case FORK, FIN, SPIRE, FAN -> 1;
            case VEE, CROAK, TEAR -> 2;
            default -> 0;
        };
    }

    private static boolean elder(Household h, Resident of, int body) {
        for (Resident r : h.each()) if (r != of && r.elder && body(r.grown) == body) return true;
        return false;
    }

    /** What it would become now. */
    static int look(Household h, Resident r) {
        int[] two = Knacks.strongest(r);
        int body = Dim.LEAPER + two[0];
        if (r.knacks[two[1]] > 0) for (Heirloom x : HEIRLOOMS)
            if ((x.knack == two[0] && x.second == two[1] || x.knack == two[1] && x.second == two[0]) && elder(h, r, x.one) && elder(h, r, x.other)) body = x.body;
        int most = r.drankLast;
        for (int i = 0; i < 3; i++) if (r.drank[i] > r.drank[most]) most = i;
        // One that drank nothing itself burns as the elder that lit it.
        Resident lit = r.litBy == 0 ? null : h.numbered(r.litBy);
        int flame = r.drank[most] > 0 || lit == null || flame(lit.grown) == 0 ? most + 1 : flame(lit.grown);
        return Dim.grown(body, flame, r.bond > 0 ? 1 : r.bond < 0 ? 2 : 0);
    }

    /** Whether the next show is the one it grows up at. */
    static boolean ready(Resident r) {
        return r.ofLine() && !r.elder && r.grown == 0 && Firsts.all(r);
    }

    /** Keeps every shadow in the line what it should be. Called whenever anything that shapes one has changed. */
    static void refresh(Household h) {
        for (Resident r : h.each()) if (r.ofLine() && r.body() != null) {
            int shadow = ready(r) ? look(h, r) : 0;
            if (r.body.shadow() != shadow) r.body.shadow(shadow);
        }
    }

    /** It grows up. The record has it from this moment, whatever happens to the show; the body turns part of the way through. */
    static void up(ServerLevel level, Household h, Resident r) {
        r.grown = look(h, r);
        Roost.of(level.getServer()).setDirty();
        Dim d = r.body();
        if (d == null) return;
        d.lookAtPlayer();
        d.flare(TICKS);
        d.act(Dim.GROW_UP, r.grown);
        Nooks.later(level, TURNS, () -> {
            r.wears();
            refresh(h);
        });
    }
}
