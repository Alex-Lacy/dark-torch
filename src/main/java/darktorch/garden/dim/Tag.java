package darktorch.garden.dim;

import darktorch.darkness.DarknessField;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Tag (the Dark Room spec, section 8.2): your Dim hops to a pane and flares; tap that pane before the light closes.
 * Seven catches win, three misses lose. One round at a time in a nook, played by one player.
 */
public final class Tag {
    /** The panes it plays over: with fewer it only follows, and more than the most are left out. */
    static final int LEAST_FIELD = 3, MOST_FIELD = 7;
    static final int TO_WIN = 7, TO_LOSE = 3;
    /** The first flare, how much each catch takes off it, and the shortest it gets: 1.2, 0.1 and 0.6 seconds. */
    static final int FIRST_FLARE = 24, QUICKER = 2, LAST_FLARE = 12;
    /** A tap this many ticks after the light closes still counts, for lag. */
    static final int GRACE = 4;
    /** No more than one flare a second anywhere in the nook. */
    static final int FLARE_APART = 20;
    /** Catches from which it feints once, and twice in a row; and how long each takes. */
    static final int FEINT_FROM = 3, DOUBLE_FROM = 5, FEINT_TICKS = 8, DOUBLE_TICKS = 14;
    /** The wins from which each one adds a feint to a round, and from which one flare a round is a double hop. */
    static final int HARDER_FROM = 2, DODGE_FROM = 4;
    /** A double hop's flare is in its first pane this long before it leaves. */
    static final int DODGE_TICKS = 6;
    /** So many points of Slip are worth one more feint in a round, as a win is. */
    static final int FEINTS_BY = 5;
    /** A long Dim waits this much longer before it feints. */
    private static final int LATE_TICKS = 8;
    /** The shortest a round's first flare is, however quick your best was. */
    static final int GENTLEST = 18;
    /** Taps on its pane within this many ticks of each other are a double tap. */
    private static final int DOUBLE_TAP = 10;
    /** It invites after this long with somebody near and nothing done, waits this long for a tap, and doesn't ask again for this long. */
    static final int IDLE_TICKS = 120, INVITE_TICKS = 100, ASK_AGAIN = 1200, ASK_FOR_PAGE = 500;
    private static final double INVITE_REACH = 4;
    /** The player has gone when they are this far from the nook. */
    private static final double GONE = 16;
    /** After a win, the next resident tapped within this long takes your Dim's build. */
    static final int GIFT_TICKS = 200;
    /** Tricks a household learns (bits of its {@code tricks}). */
    static final int TRICK_WAVE = 1, TRICK_LEAN_IN = 2;
    private static final int SMEAR_COLOUR = 0x909090;

    private final Nook nook;
    private final Resident dim;
    final UUID player;
    final List<BlockPos> field;
    final Set<BlockPos> prints = new LinkedHashSet<>(), smears = new LinkedHashSet<>();
    int catches, misses, flareTicks;
    /** The shortest flare caught this round. */
    private int beaten = Integer.MAX_VALUE;
    /** Where it is flaring, or going to. */
    private BlockPos target;
    /** When the next flare begins, and when the one that is burning began (0: none is). */
    private long flareAt, began;
    private long feintUntil;
    private boolean hopped;
    /** How many feints come before each flare, by the catches so far. */
    private final int[] feints;
    /** The catches at which it hops on with its belly already lit (-1: never), once a round; when it leaves, and where from. */
    private int dodgeAt = -1;
    private long leaveAt;
    /** How many panes it flees over with one flare, and the second of them once it is chosen. */
    private int flees = 1;
    private @Nullable BlockPos onward;
    private @Nullable BlockPos left;

    private Tag(Nook nook, Resident dim, UUID player, List<BlockPos> field, int flareTicks, int wins) {
        this.nook = nook;
        this.dim = dim;
        this.player = player;
        this.field = field;
        this.flareTicks = flareTicks;
        target = dim.at;
        feints = feints(wins);
    }

    /** What comes before each flare after some wins: from the second on each adds one feint, first where there is none, then a second where there is one. Nothing is left to add after the ninth. */
    static int[] feints(int wins) {
        int[] out = new int[TO_WIN];
        for (int i = 0; i < TO_WIN; i++) out[i] = i >= DOUBLE_FROM ? 2 : i >= FEINT_FROM ? 1 : 0;
        for (int more = wins - HARDER_FROM + 1; more > 0; more--) {
            int least = 2, at = -1;
            for (int i = 0; i < TO_WIN; i++) {
                if (out[i] > least || out[i] == 2) continue;
                least = out[i];
                at = i;
            }
            if (at < 0) break;
            out[at]++;
        }
        return out;
    }

    /** Whether it is on its way from one pane to another with its belly lit; no tap counts until it lands. */
    boolean dodging() {
        return left != null && began == 0;
    }

    /** The pane it has left with its belly lit, or null. */
    @Nullable BlockPos left() { return left; }

    public static boolean playing(Nook n) {
        return n.round != null;
    }

    /** The cell whose pane would be a catch right now, or null between flares. */
    @Nullable BlockPos flaring() {
        return began == 0 ? null : target;
    }

    // ---- Starting ----

    /** The cells your Dim can play over: the nearest it can reach, but for those an outline keeps. Whoever lives in them steps back for the round. */
    static List<BlockPos> field(ServerLevel level, Nook n, Resident dim) {
        // A flare can't be seen in an abyssal light's blackout, so nothing is played there.
        DarknessField dark = DarknessField.of(level);
        if (dark.inAbyssalRange(dim.at)) return List.of();
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos c : n.reach(dim.at)) {
            if (!n.kept(c) && !dark.inAbyssalRange(c)) out.add(c);
        }
        out.sort(Comparator.comparingInt(c -> c.distManhattan(dim.at)));
        return List.copyOf(out.subList(0, Math.min(out.size(), MOST_FIELD)));
    }

    /** Begins a round. False if it can't be played here now. */
    public static boolean start(ServerLevel level, Nook n, ServerPlayer p) {
        Household h = Roost.of(level.getServer()).household(n.owner);
        Resident dim = h.yours();
        if (n.held || !n.live() || dim == null || dim.nook != n || dim.body() == null || dim.body.is(Dim.OUTLINE)) return false;
        List<BlockPos> field = field(level, n, dim);
        if (field.size() < LEAST_FIELD) return false;
        n.invited = n.asking = 0;
        Heap.wake(level, n);
        // A show gives way to the game, and whoever is mid-hop lands first.
        long now = level.getGameTime();
        int rest = (int) Math.max(n.show == null ? 10 : FLARE_APART, n.busyUntil - now);
        if (n.show != null) n.show.stop(level);
        n.held = true;
        Bond.answered(level, h, p.getUUID(), Bond.GAME);
        int flare = h.bestFlare == 0 ? FIRST_FLARE : Math.clamp(h.bestFlare + QUICKER, GENTLEST, FIRST_FLARE);
        n.round = new Tag(n, dim, p.getUUID(), field, flare, h.wins + dim.knacks[Dim.SLIP] / FEINTS_BY);
        // One with a good Spring flees two panes at once, however few times it has been beaten.
        n.round.flees = dim.knacks[Dim.SPRING] >= Knacks.GOOD ? 2 : 1;
        if (h.wins >= DODGE_FROM || n.round.flees > 1) n.round.dodgeAt = 1 + level.getRandom().nextInt(TO_WIN - 1);
        makeWay(n, h, dim, true);
        n.round.next(level, rest);
        return true;
    }

    /** Those in your Dim's run step back until they are only eyes, and leave their cells to the game. The rest, and guests, sit still. */
    static void makeWay(Nook n, Household h, Resident dim, boolean pawsUp) {
        List<Resident> all = new ArrayList<>(h.each());
        all.addAll(n.guests);
        for (Resident r : all) {
            if (r.nook != n || r == dim || r.body() == null) continue;
            if (r.guestOf == null && n.reach(dim.at).contains(r.at)) {
                r.body.eyesOnly(true);
                r.body.lookAtPlayer();
            } else if (pawsUp) {
                r.body.bright(Nooks.HOLDING);
                r.body.act(Dim.PAWS_UP, 0);
            }
        }
    }

    /** Called for a tap on any pane of a live nook. True if the game used it, so nobody follows. */
    static boolean tapped(ServerPlayer p, ServerLevel level, Nook n, BlockPos cell, Vec3 hit) {
        n.touched = level.getGameTime();
        if (n.round != null) {
            if (n.round.player.equals(p.getUUID())) n.round.tap(level, cell, hit);
            return true;
        }
        if (n.seek != null) {
            if (n.seek.player.equals(p.getUUID())) n.seek.tap(level, cell, hit);
            return true;
        }
        if (n.run != null) {
            n.run.tap(p, level, cell, hit);
            return true;
        }
        if (n.invited > level.getGameTime()) {
            boolean seek = n.asksSeek;
            Household h = Roost.of(level.getServer()).household(n.owner);
            if (p.getUUID().equals(n.owner) && h.yours() != null && cell.equals(h.yours().at)) {
                // On its own pane this may be a palm laid on the glass, which is no yes; a tap is known by being let go.
                n.invited = Math.max(n.invited, level.getGameTime() + Hands.HOLD_TICKS + Hands.HOLD_GAP);
                n.quietUntil = Math.max(n.quietUntil, n.invited);
                Hands.whenLetGo(level, p, () -> {
                    if (n.invited == 0 || n.held) return;
                    if (seek) Seek.start(level, n, p);
                    else start(level, n, p);
                });
                return true;
            }
            if (seek ? Seek.start(level, n, p) : start(level, n, p)) return true;
        }
        doubleTap(p, level, n, cell);
        return gift(p, level, n, cell);
    }

    /** Two taps on your Dim's own pane start a round, and two on a pane with nobody behind it a game of Seek. A held button taps on and on, so the second must be the last. */
    static void doubleTap(ServerPlayer p, ServerLevel level, Nook n, BlockPos cell) {
        Resident dim = Roost.of(level.getServer()).household(n.owner).yours();
        if (p.isShiftKeyDown() || n.held || dim == null || dim.nook != n) return;
        long now = level.getGameTime();
        boolean again = now - n.tappedAt <= DOUBLE_TAP && cell.equals(n.tappedCell) && p.getUUID().equals(n.tappedBy);
        n.tappedBy = p.getUUID();
        n.taps = again ? n.taps + 1 : 1;
        // Somebody comes to the first tap, so only that one can tell.
        if (!again) n.tappedEmpty = n.open().contains(cell) && !n.kept(cell) && Nooks.isAt(Roost.of(level.getServer()).household(n.owner), n, cell) == null;
        n.tappedCell = cell;
        boolean seek = n.tappedEmpty;
        n.tappedAt = now;
        if (n.taps == 2) Nooks.later(level, 6, () -> {
            if (n.taps != 2 || n.tappedAt != now) return;
            if ((seek || cell.equals(dim.at)) && !(seek ? Seek.start(level, n, p) : start(level, n, p))) noRoom(level, n, dim);
        });
    }

    /** How long your Dim pats the wall, before it acts out the room it would need. */
    static final int PATS_TICKS = 40;

    /** Asked to play in fewer than three cells side by side, your Dim says why not: it pats what shuts it in, as anyone does when a window is full, and then acts out the open cells it needs. */
    private static void noRoom(ServerLevel level, Nook n, Resident dim) {
        if (n.held || dim.nook != n || dim.body() == null || dim.body.is(Dim.OUTLINE) || field(level, n, dim).size() >= LEAST_FIELD) return;
        List<BlockPos> run = n.reach(dim.at);
        // Cells are in order from the west or north end.
        boolean low = dim.at.equals(run.getFirst());
        Direction along = n.front().getAxis() == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH;
        BlockPos end = low ? run.getFirst() : run.getLast(), wall = end.relative(low ? along.getOpposite() : along);
        dim.body.lookAt(wall);
        dim.body.act(Dim.PAT_WALL, n.shape().across(end, wall));
        n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + PATS_TICKS + Arrivals.MIME_TICKS);
        int began = dim.body.actTick();
        Nooks.later(level, PATS_TICKS, () -> {
            // Unless something else has been asked of it since.
            if (n.held || dim.nook != n || dim.body() == null || dim.body.act() != Dim.PAT_WALL || dim.body.actTick() != began) return;
            dim.body.lookAtPlayer();
            dim.body.act(Dim.MIME, Arrivals.Want.NONE.mime);
        });
        Nooks.later(level, PATS_TICKS + Arrivals.MIME_TICKS, () -> {
            if (dim.body() != null && dim.body.act() == Dim.MIME && !dim.body.is(Dim.OUTLINE)) dim.body.act(Dim.IDLE, 0);
        });
    }

    /** The build gift of a win, for whoever won it: the resident they tap takes your Dim's present build. */
    private static boolean gift(ServerPlayer p, ServerLevel level, Nook n, BlockPos cell) {
        if (level.getGameTime() >= n.giftUntil || !p.getUUID().equals(n.giftFor)) return false;
        Roost roost = Roost.of(level.getServer());
        Household h = roost.household(n.owner);
        Resident r = Nooks.isAt(h, n, cell);
        if (r == null || r == h.yours() || r.body() == null || r.body.is(Dim.OUTLINE)) return false;
        n.giftUntil = 0;
        int was = r.stage();
        r.build = h.mark();
        r.body.stage(r.stage());
        r.body.act(r.stage() >= was ? Dim.GROW_ROUND : Dim.GROW_LONG, r.stage());
        roost.setDirty();
        return true;
    }

    /** Called every ten ticks while nothing is held: after a while with somebody near, it raps on the glass. */
    static void invite(ServerLevel level, Nook n, Household h, @Nullable Player near) {
        long now = level.getGameTime();
        Resident dim = h.yours();
        if (n.invited != 0 && now >= n.invited) {
            n.invited = 0;
            if (dim != null && dim.nook == n && dim.body() != null) dim.body.act(Dim.SHRUG, 0);
            n.quietUntil = Math.max(n.quietUntil, now + 30);
            return;
        }
        boolean known = near != null && h.knows(near.getUUID());
        if (!known || n.distance(near.position()) > INVITE_REACH) {
            n.touched = now;
            return;
        }
        if (n.invited != 0 || now - n.touched < IDLE_TICKS || now < n.askAgain || now < n.quietUntil) return;
        if (dim == null || dim.nook != n || dim.body() == null || dim.body.is(Dim.OUTLINE)) return;
        // Somebody new is shown the page the first time, and every other time until they have opened it; where there is no room to play, that is all there is to ask.
        boolean room = field(level, n, dim).size() >= LEAST_FIELD, page = !Nooks.pageSeen(level, near.getUUID()) && (!room || n.pages++ % 2 == 0);
        List<Integer> others = page || !near.getUUID().equals(h.owner) || Bond.now(level, h) != null ? List.of() : Bond.wants(level, n, h, dim);
        if (!room && !page && others.isEmpty()) return;
        n.askAgain = now + Bond.apartFrom(dim, ASK_AGAIN);
        n.quietUntil = now + 30;
        dim.body.lookAtPlayer();
        if (page) {
            // Somebody new may not know what it wants the first time.
            n.askAgain = now + ASK_FOR_PAGE;
            Nooks.asksForPage(level, n);
            return;
        }
        // A game comes first, and by turns with whatever else it has to ask for.
        if (!others.isEmpty() && (!room || n.others % 2 == 1)) {
            Bond.asks(level, n, h, dim, others.get(n.others++ / 2 % others.size()));
            return;
        }
        n.others++;
        n.invited = now + INVITE_TICKS;
        if (near.getUUID().equals(h.owner)) Bond.asked(level, h, n, dim, Bond.GAME, INVITE_TICKS + Hands.HOLD_TICKS + Hands.HOLD_GAP);
        // Once it has been beaten at Tag it asks for Seek every other time.
        n.asksSeek = h.wins > 0 && n.raps++ % 2 == 1;
        dim.body.act(Dim.RAP, n.asksSeek ? 1 : 0);
        Hands.sound(level, n.pane(dim.at), DimSounds.RAP.get(), 1.3f);
        Hands.fx(level, DimNet.Fx.FAINT_PRINT, n.shape(), dim.at, null, dim.belly, 0);
    }

    // ---- A turn ----

    /** Chooses the next pane; the flare begins no sooner than {@code rest} ticks and a hop from now. */
    private void next(ServerLevel level, int rest) {
        long now = level.getGameTime();
        target = pick(level, dim.at);
        int times = feints[Math.min(catches, TO_WIN - 1)], feint = times == 2 ? DOUBLE_TICKS : times == 1 ? FEINT_TICKS : 0;
        if (feint != 0 && dim.build() == Build.LONG) rest += LATE_TICKS;
        long last = began;
        began = 0;
        left = null;
        hopped = false;
        flareAt = Math.max(now + rest + feint + hopTicks(), last + FLARE_APART);
        feintUntil = feint == 0 ? 0 : flareAt - hopTicks() - feint;
    }

    /** The pane it goes to from where it is. */
    private BlockPos pick(ServerLevel level, BlockPos at) {
        List<BlockPos> others = new ArrayList<>(field);
        others.remove(at);
        others.sort(Comparator.comparingInt(c -> c.distManhattan(at)));
        // One with a good Spring clears two cells, long as it may be.
        int slips = Math.max(others.getFirst().distManhattan(at), dim.knacks[Dim.SPRING] >= Knacks.GOOD ? 2 : 0);
        // Round ones leap far, long ones slip to the next cell (or the nearest, if an outline has that).
        int size = others.size();
        List<BlockPos> from = switch (dim.build()) {
            case ROUND -> others.subList(size / 2, size);
            case LONG -> others.stream().filter(c -> c.distManhattan(at) <= slips).toList();
            case PLAIN -> others;
        };
        // A pane with no print yet comes first, so that a win prints as many as it can.
        List<BlockPos> clean = from.stream().filter(c -> !prints.contains(c)).toList();
        if (!clean.isEmpty()) from = clean;
        return from.get(level.getRandom().nextInt(from.size()));
    }

    private int hopTicks() { return hopTicks(dim.at, target); }

    private int hopTicks(BlockPos from, BlockPos to) {
        return Math.min(12, 6 + 2 * Math.abs(nook.shape().across(from, to)));
    }

    /** Called every tick for a nook with a round on. */
    void tick(ServerLevel level) {
        Dim d = dim.body();
        Player p = level.getPlayerByUUID(player);
        if (d == null || dim.nook != nook || !nook.live() || p == null || nook.distance(p.position()) > GONE || !nook.open().contains(target)) {
            end(level);
            return;
        }
        long now = level.getGameTime();
        if (began != 0) {
            if (now > began + flareTicks + GRACE) miss(level, target, null);
            return;
        }
        if (leaveAt != 0) {
            if (now < leaveAt) return;
            // Its belly burns on through the hop: one flare, not two.
            leaveAt = 0;
            int hop = hopTicks();
            flareAt = now + hop;
            dim.at = target;
            d.hop(target, hop);
            return;
        }
        if (feintUntil != 0 && now >= feintUntil) {
            // The body leans one way and the wick the other; it goes where the wick points.
            int way = -Integer.signum(nook.shape().across(dim.at, target));
            d.act(Dim.FEINT, feints[Math.min(catches, TO_WIN - 1)] == 2 ? 2 * way : way);
            feintUntil = 0;
        }
        int hop = hopTicks();
        if (!hopped && now >= flareAt - hop) {
            hopped = true;
            flareAt = now + hop;
            d.act(Dim.IDLE, 0);
            dim.at = target;
            d.hop(target, hop);
        } else if (hopped && now >= flareAt) {
            if (catches == dodgeAt) {
                dodgeAt = -1;
                left = target;
                target = pick(level, dim.at);
                leaveAt = now + DODGE_TICKS;
                int all = DODGE_TICKS + hopTicks();
                if (flees > 1) {
                    onward = pick(level, target);
                    all += DODGE_TICKS + hopTicks(target, onward);
                }
                d.lookAtPlayer();
                d.flare(all + flareTicks);
                return;
            }
            if (onward != null) {
                left = target;
                target = onward;
                onward = null;
                leaveAt = now + DODGE_TICKS;
                return;
            }
            began = now;
            if (left != null) return;
            d.lookAtPlayer();
            d.flare(flareTicks);
        }
    }

    private void tap(ServerLevel level, BlockPos cell, Vec3 hit) {
        if (began == 0) return;
        // Meant for the pane it has just hopped away from.
        if (cell.equals(left) && level.getGameTime() <= began + GRACE) return;
        if (!cell.equals(target)) {
            miss(level, cell, hit);
            return;
        }
        beaten = Math.min(beaten, flareTicks);
        catches++;
        flareTicks = Math.max(LAST_FLARE, flareTicks - QUICKER);
        dim.body.flare(0);
        dim.body.act(Dim.TUMBLE, 0);
        Hands.fx(level, DimNet.Fx.PRINT, nook.shape(), cell, hit, dim.belly, prints.add(cell) ? 0 : 1);
        Drinking.answered(level, nook, dim.at, Drinking.MOST, player);
        if (catches >= TO_WIN) win(level);
        else next(level, 12);
    }

    private void miss(ServerLevel level, BlockPos cell, @Nullable Vec3 hit) {
        misses++;
        smears.add(cell);
        Hands.fx(level, DimNet.Fx.SMEAR, nook.shape(), cell, hit, SMEAR_COLOUR, 0);
        dim.body.flare(0);
        if (misses >= TO_LOSE) {
            dim.body.lookAtPlayer();
            dim.body.act(Dim.BOW, 0);
            finish(level, false);
            return;
        }
        dim.body.lookAt(nook.pane(cell));
        dim.body.act(Dim.RASPBERRY, 0);
        next(level, 16);
    }

    private void win(ServerLevel level) {
        for (BlockPos c : prints) Hands.fx(level, DimNet.Fx.FLASH, nook.shape(), c, null, dim.belly, 0);
        nook.giftFor = player;
        nook.giftUntil = level.getGameTime() + GIFT_TICKS;
        finish(level, true);
        Household h = Roost.of(level.getServer()).household(nook.owner);
        Nooks.later(level, 12, () -> {
            for (Resident r : h.each()) if (r.nook == nook && r.body() != null && !r.body.is(Dim.OUTLINE)) r.body.act(Dim.WAVE, 0);
        });
    }

    /** A round played to its end, won or lost: it is remembered, and one more greeting counts. */
    private void finish(ServerLevel level, boolean won) {
        Roost roost = Roost.of(level.getServer());
        Household h = roost.household(nook.owner);
        if (beaten != Integer.MAX_VALUE) h.bestFlare = h.bestFlare == 0 ? beaten : Math.min(h.bestFlare, beaten);
        if (won) {
            h.wins++;
            h.tricks |= TRICK_WAVE | (h.wins >= 3 ? TRICK_LEAN_IN : 0);
        }
        Nooks.allowGreeting(h);
        // Won or lost, but played: one that nobody ever caught it in is only time gone by.
        if (catches > 0) {
            if (player.equals(nook.owner)) Firsts.round(h, dim);
            Knacks.finished(level, nook, dim, player, Dim.SPRING, Nooks.awake(level, nook));
        }
        roost.setDirty();
        end(level);
        nook.quietUntil = level.getGameTime() + 60;
    }

    /** Back from being only eyes, once your Dim is out of its cell. */
    private static void comesForward(ServerLevel level, Nook n, Resident dim, Resident r) {
        if (r.body() == null || !r.body.steppedBack() || n.held) return;
        if (dim.nook == n && r.at.equals(dim.at)) Nooks.later(level, 5, () -> comesForward(level, n, dim, r));
        else r.body.eyesOnly(false);
    }

    /** Everyone but your Dim is as they were before a game. */
    static void comeBack(ServerLevel level, Nook n, Resident dim) {
        List<Resident> all = new ArrayList<>(Roost.of(level.getServer()).household(n.owner).each());
        all.addAll(n.guests);
        for (Resident r : all) {
            if (r.nook != n || r == dim || r.body() == null) continue;
            r.body.bright(Nooks.brightness(level, r));
            r.body.act(Dim.IDLE, 0);
            comesForward(level, n, dim, r);
        }
    }

    /** Lets everyone go. The prints and smears are wiped a little later. */
    private void end(ServerLevel level) {
        nook.round = null;
        nook.held = false;
        nook.touched = level.getGameTime();
        nook.askAgain = level.getGameTime() + ASK_AGAIN;
        if (dim.body() != null) dim.body.flare(0);
        dim.awayUntil = level.getGameTime() + 60;
        comeBack(level, nook, dim);
        Set<BlockPos> marked = new LinkedHashSet<>(prints);
        marked.addAll(smears);
        Nook.Shape shape = nook.shape();
        Nooks.later(level, 60, () -> {
            for (BlockPos c : marked) if (!nook.held) Hands.fx(level, DimNet.Fx.CLEAR, shape, c, null, 0, 0);
        });
    }
}
