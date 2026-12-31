package darktorch.garden.makeshift.game.visit;

import static darktorch.garden.makeshift.game.GameTests.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.Heads;
import darktorch.garden.makeshift.game.HeadsTests;
import darktorch.garden.makeshift.game.ThrownHead;
import darktorch.garden.makeshift.life.Bodies;
import darktorch.garden.makeshift.parts.GameParts;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** That two makeshifts can toss a head to and fro, that a beaten crew comes and goes as it should, and that none of them is ever left behind. */
final class VisitTests {
    private VisitTests() {}

    private static final Block COPPER = Blocks.COPPER_BLOCK.weathering().unaffected();

    static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer()) return;
        add(event, "visits_toss_goes_to_and_fro_and_nobody_is_knocked", 9000, VisitTests::toss);
        add(event, "visits_toss_starts_by_itself_and_then_rests", 9000, VisitTests::rests);
        add(event, "visits_toss_is_anyones_to_bat", 900, VisitTests::joined);
        add(event, "visits_toss_gives_way_to_hands_and_crews", 900, VisitTests::givesWay);
        add(event, "visits_toss_left_alone_still_gets_its_head_back", 600, VisitTests::alone);
        add(event, "visits_come_when_three_of_yours_are_up", 12000, VisitTests::come);
        add(event, "visits_walk_in_play_and_are_nobodys_to_take", 12000, VisitTests::play);
        add(event, "visits_end_but_never_within_a_minute_of_a_hand", 14000, VisitTests::leaves);
        add(event, "visits_end_with_their_host", 12000, VisitTests::hosts);
        add(event, "visits_leave_nobody_in_a_saved_world", 100, VisitTests::saved);
    }

    // ---- The toss ----

    private static boolean knocked(Makeshift m) {
        return m.act() == PlayActs.KNOCKED || m.act() == PlayActs.KNOCKED_ON || Knocked.sliding(m);
    }

    /** One pair after another, of every kind of feet and of head. */
    private static void toss(GameTestHelper h) {
        floor(h);
        List<Family> all = List.copyOf(HeadsTests.TWELVE.keySet());
        ServerPlayer p = player(h, 1, 1);
        Makeshift[] now = new Makeshift[2];
        int[] pair = {-1}, since = {0}, flights = {0};
        boolean[] cheered = new boolean[2];
        int pairs = all.size();
        HeadsTests.each(h, () -> {
            if (pair[0] >= pairs) return;
            since[0]++;
            if (now[0] != null) {
                for (Makeshift m : now) check(h, !knocked(m), all.get(pair[0]) + ": nobody should be knocked by it, and " + (m == now[0] ? "the first" : "the second") + " was, " + since[0] + " in after " + flights[0] + " throws");
                // Either may have thought of it first.
                for (Makeshift m : now) if (Heads.of(m) != null) flights[0] = Math.max(flights[0], Heads.of(m).throwsSoFar());
                for (Makeshift m : now) if (Heads.of(m) != null) check(h, Heads.of(m).landed() == null, all.get(pair[0]) + ": it was dropped, after " + flights[0] + " throws, at " + h.relativeVec(Heads.of(m).position()) + " between " + h.relativeVec(now[0].position()) + " and " + h.relativeVec(now[1].position()));
                for (int i = 0; i < 2; i++) cheered[i] |= now[i].act() == Visits.HURRAH;
                check(h, since[0] < 700, all.get(pair[0]) + " should have done by now: " + now[0].act() + ", " + now[1].act() + ", thrown " + flights[0]);
                if (!cheered[0] && !cheered[1] || Heads.playing(now[0]) || Heads.playing(now[1])) return;
                check(h, cheered[1] && !now[0].headOut() && !now[1].headOut(), all.get(pair[0]) + ": both should be glad of it, and the head back on");
                // There and back two to five times.
                check(h, flights[0] >= 4 && flights[0] <= 10 && flights[0] % 2 == 0, "it should have gone to and fro two to five times, and was thrown " + flights[0] + " times");
                check(h, Records.of(now[0]).friends.getOrDefault(Records.of(now[1]).id, 0) == 1, all.get(pair[0]) + ": it should have been something they shared, once, and is " + Records.of(now[0]).friends.getOrDefault(Records.of(now[1]).id, 0) + " after " + flights[0] + " throws in " + since[0]);
                check(h, Records.of(now[0]).headsWon + Records.of(now[0]).headsLost == 0, "nobody should have a point for it");
                check(h, Heads.partner(now[0], false) == null, "they should rest before another");
                // Without a home, or they would be given bodies again in the middle of the next pair.
                for (Makeshift m : now) {
                    Records.of(m).home = null;
                    m.discard();
                }
            }
            if (++pair[0] >= pairs) return;
            since[0] = flights[0] = 0;
            cheered[0] = cheered[1] = false;
            Block one = HeadsTests.TWELVE.get(all.get(pair[0])), two = HeadsTests.TWELVE.get(all.get((pair[0] + 5) % all.size()));
            now[0] = own(h, put(h, 6, 4.5, two, COPPER, one), p);
            now[1] = own(h, put(h, 10.5 + pair[0] % 2, 4.5 + pair[0] % 3 - 1, one, COPPER, two), p);
            Heads.tossSoon(now[0]);
        });
        h.succeedWhen(() -> {
            check(h, pair[0] >= pairs, "every pair should have had a turn");
            check(h, h.getEntities(GameParts.HEAD.get()).isEmpty(), "no head should be left lying about");
            leave(p);
        });
    }

    /** Nobody asks them to. */
    private static void rests(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 1, 1);
        List<Makeshift> both = List.of(own(h, put(h, 6, 4.5, Blocks.OAK_PLANKS, COPPER, Blocks.OAK_PLANKS), p), own(h, put(h, 10, 4.5, Blocks.OAK_PLANKS, COPPER, Blocks.OAK_PLANKS), p));
        long[] ended = {0};
        boolean[] on = {false};
        HeadsTests.each(h, () -> {
            // Looked at, they would play with whoever it was.
            lookAt(p, p.getEyePosition().add(-1, 0, -1));
            boolean now = both.stream().anyMatch(m -> Heads.of(m) != null);
            long time = h.getLevel().getGameTime();
            check(h, !now || both.getFirst().tickCount >= 1800, "they should have had a look round before");
            if (now && ended[0] > 0) {
                check(h, time - ended[0] >= 2400 - 60, "they should have rested for two minutes, and did for " + (time - ended[0]));
                leave(p);
                h.succeed();
            }
            if (on[0] && !now && ended[0] == 0) ended[0] = time;
            on[0] = now;
        });
    }

    private static void joined(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 9, 6);
        Makeshift m = own(h, put(h, 6, 4.5, Blocks.OAK_PLANKS, COPPER, Blocks.OAK_PLANKS), p), with = own(h, put(h, 10, 4.5, Blocks.OAK_PLANKS, COPPER, Blocks.OAK_PLANKS), p);
        lookAt(p, p.getEyePosition().add(0, 0, 5));
        Heads.tossSoon(m);
        boolean[] batted = {false}, free = {false};
        HeadsTests.each(h, () -> {
            ThrownHead head = Heads.of(m);
            if (!batted[0]) {
                if (head == null || head.flown < 9 || !Heads.tossing(with)) return;
                // Away past the one whose head it is.
                lookAt(p, m.position().add(-4, 2.5, 0));
                p.attack(head);
                batted[0] = true;
                return;
            }
            free[0] |= !Heads.playing(with) && Heads.playing(m) && !Heads.tossing(m);
        });
        h.succeedWhen(() -> {
            check(h, batted[0] && free[0], "the other should be let off once a player joins in");
            check(h, Records.of(m).headsWon + Records.of(m).headsLost == 1, "and it should be a game with them, points and all");
            leave(p);
        });
    }

    /** It isn't for the first minute and a half, nor by a crew, and a hand held out for one of them comes first. */
    private static void givesWay(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 1, 1);
        Makeshift m = own(h, put(h, 6, 4.5, Blocks.OAK_PLANKS, COPPER, Blocks.OAK_PLANKS), p), with = own(h, put(h, 10, 4.5, Blocks.OAK_PLANKS, COPPER, Blocks.OAK_PLANKS), p);
        int[] stage = {0}, t = {0};
        HeadsTests.each(h, () -> {
            t[0]++;
            switch (stage[0]) {
                case 0 -> {
                    if (Heads.partner(m, true) != with) return;
                    check(h, Heads.partner(m, false) == null, "they should have a look round first");
                    m.tickCount = with.tickCount = 1800;
                    check(h, Heads.partner(m, false) == with, "and toss after that");
                    Crew c = Crew.call(h.getLevel(), 1, h.absoluteVec(new Vec3(14, 3, 4.5)), 0);
                    check(h, Heads.partner(m, false) == null, "but not next to a crew");
                    for (Makeshift o : List.copyOf(c.members)) Visit.gone(o, false);
                    Crew.ALL.remove(c);
                    Heads.tossSoon(m);
                    stage[0] = 1;
                }
                case 1 -> {
                    if (m.act() != Visits.HURRAH) return;
                    Vec3 near = m.position().add(0, 0, -1.5);
                    p.setPos(near.x, near.y, near.z);
                    p.setShiftKeyDown(true);
                    lookAt(p, m.position().add(0, 0.6, 0));
                    stage[0] = 2;
                    t[0] = 0;
                }
                default -> {
                    if (t[0] < 5) return;
                    check(h, m.act() == darktorch.garden.makeshift.life.LifeActs.ASK && !Heads.playing(m), "it should have its mitts up to be lifted, and is doing " + m.act());
                    // If it was the other's idea, that one is glad to the end.
                    check(h, t[0] < 60, "the other should have stopped too");
                    if (Heads.playing(with)) return;
                    leave(p);
                    h.succeed();
                }
            }
        });
    }

    /** Whoever it was thrown to is gone before it gets there. */
    private static void alone(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 1, 1);
        Makeshift m = own(h, put(h, 6, 4.5, Blocks.OAK_PLANKS, COPPER, Blocks.OAK_PLANKS), p), with = put(h, 10, 4.5, Blocks.OAK_PLANKS, COPPER, Blocks.OAK_PLANKS);
        Heads.tossSoon(m);
        boolean[] off = {false};
        HeadsTests.each(h, () -> {
            ThrownHead head = Heads.of(m);
            if (head == null || head.flown < 5) return;
            off[0] = true;
            with.discard();
        });
        h.succeedWhen(() -> {
            check(h, off[0] && !m.headOut() && !Heads.playing(m), "it should have found its head by itself");
            check(h, h.getEntities(GameParts.HEAD.get()).isEmpty(), "no head should be left lying about");
            leave(p);
        });
    }

    // ---- Visits ----

    /** Somebody's, at home where it stands. */
    private static Makeshift own(GameTestHelper h, Makeshift m, ServerPlayer p) {
        Record r = Records.of(m);
        r.owner = m.owner = p.getUUID();
        r.home = Bodies.here(m);
        r.settled = r.woken = true;
        r.changed();
        // Before anyone thinks it has no body, and makes it another.
        check(h, Bodies.stands(m), "it should be the one body of its somebody");
        return m;
    }

    private static final int WIDE = 20;

    /** Once all of the yard is there, which takes as long as it takes, this is run, and then what it gives back every tick. */
    private static void ready(GameTestHelper h, Supplier<Runnable> first) {
        Runnable[] then = {null};
        boolean[] over = {false};
        HeadsTests.each(h, () -> {
            if (over[0]) return;
            if (then[0] != null) {
                then[0].run();
                return;
            }
            for (int x = -WIDE; x <= WIDE; x += WIDE) for (int z = -WIDE; z <= WIDE; z += WIDE) if (!h.getLevel().isPositionEntityTicking(h.absolutePos(new BlockPos(9 + x, 3, 4 + z)))) return;
            // Only ever once, whatever comes of it.
            over[0] = true;
            then[0] = first.get();
            over[0] = then[0] == null;
        });
    }

    private static ServerPlayer yard(GameTestHelper h, List<Makeshift> own) {
        HeadsTests.awake(h, true);
        for (int y = 0; y < 3; y++) HeadsTests.court(h, y, WIDE, Blocks.STONE);
        // The walls round a test would keep them out.
        for (int x = -2; x < 20; x++) for (int z = -2; z < 11; z++) for (int y = 3; y < 12; y++) if (h.getLevel().getBlockState(h.absolutePos(new BlockPos(x, y, z))).is(Blocks.BARRIER)) h.setBlock(new BlockPos(x, y, z), Blocks.AIR);
        ServerPlayer p = player(h, 9, 4.5);
        for (int i = 0; i < 3; i++) own.add(own(h, put(h, 7 + 2 * i, 8.5, Blocks.OAK_PLANKS, COPPER, Blocks.STONE), p));
        return p;
    }

    private static void done(GameTestHelper h, ServerPlayer p) {
        Visit.over(p);
        leave(p);
        for (int y = 0; y < 3; y++) HeadsTests.court(h, y, WIDE, Blocks.AIR);
        HeadsTests.awake(h, false);
    }

    private static int visitors(GameTestHelper h) {
        return h.getLevel().getEntitiesOfClass(Makeshift.class, AABB.ofSize(h.absoluteVec(new Vec3(9, 3, 4)), 100, 40, 100), m -> m.entityTags().contains(Visits.TAG)).size();
    }

    private static void come(GameTestHelper h) {
        List<Makeshift> own = new ArrayList<>();
        ServerPlayer p = yard(h, own);
        ready(h, () -> {
            check(h, !Visit.welcome(p), "nobody should come to somebody who has beaten no crew");
            var finds = Records.finds(h.getLevel(), p.getUUID());
            finds.crews = 2;
            check(h, Visit.beaten(p).equals(List.of(2)) && Visit.welcome(p), "the second crew should be welcome once it's beaten");
            Records.of(own.getFirst()).home = net.minecraft.core.GlobalPos.of(Level.OVERWORLD, p.blockPosition().offset(40, 0, 0));
            check(h, !Visit.welcome(p), "two at home shouldn't be enough");
            Records.of(own.getFirst()).home = Bodies.here(own.getFirst());
            own.getFirst().act(darktorch.garden.makeshift.life.LifeActs.SLEEP);
            check(h, !Visit.welcome(p), "nor two up and one asleep");
            own.getFirst().act(0);
            int asked = 0, tries = 40;
            for (int i = 0; i < tries; i++) {
                do asked++; while (!Visit.comes(p));
                Visit v = Visit.of(p);
                check(h, v != null && !v.members.isEmpty() && v.members.size() <= 3, "one to three should have come");
                check(h, !Visit.welcome(p) && Visit.begin(p, 2, 3) == null, "one visit at a time");
                for (Makeshift m : v.members) {
                    check(h, Crew.member(m) && Visits.visitor(m) && m.mark() == Mark.NONE, "they should be a crew's, and carry no Ladder");
                    double far = m.position().subtract(p.position()).horizontalDistance();
                    check(h, far > 13 && far < 19, "they should turn up well off, and did " + far + " away");
                    check(h, !Visit.sees(p, m.position()), "and out of their host's sight, and were at " + h.relativeVec(m.position()));
                }
                Visit.over(p);
                check(h, visitors(h) == 0, "and nobody should be left of them");
            }
            // One chance in forty.
            check(h, asked > tries * 20 && asked < tries * 70, "it took " + asked + " looks for " + tries + " visits");
            done(h, p);
            h.succeed();
            return null;
        });
    }

    /** In they walk, and one of them plays whoever looks at it. Everything that takes a makeshift is tried on them besides. */
    private static void play(GameTestHelper h) {
        List<Makeshift> own = new ArrayList<>();
        ServerPlayer p = yard(h, own);
        ready(h, () -> play(h, p, own));
    }

    private static Runnable play(GameTestHelper h, ServerPlayer p, List<Makeshift> own) {
        Visit v = Visit.begin(p, 1, 3);
        check(h, v != null && v.members.size() == 3, "three should have come");
        List<Makeshift> all = List.copyOf(v.members);
        int[] stage = {0}, t = {0};
        darktorch.garden.makeshift.game.HeadsBot[] bot = {null};
        boolean[] tossed = {false};
        return () -> {
            t[0]++;
            for (Makeshift m : all) check(h, !m.isRemoved() && m.owner == null && Records.of(m).owner == null, "they should all still be here, and nobody's, at " + stage[0] + " after " + t[0] + (stage[0] < 3 ? "" : " with " + h.relativeVec(all.getLast().position()) + h.relativeVec(own.getFirst().position())));
            switch (stage[0]) {
                case 0 -> {
                    lookAt(p, p.getEyePosition().add(0, 5, 0.1));
                    if (all.stream().allMatch(m -> m.sent == null && m.position().distanceTo(p.position()) < 9)) {
                        stage[0] = 1;
                        t[0] = 0;
                    } else check(h, t[0] < 1500, "they should have walked in by now: " + all.stream().map(m -> h.relativeVec(m.position()) + " " + m.sent).toList());
                }
                case 1 -> {
                    Makeshift m = all.getFirst();
                    if (t[0] < 60 || Heads.playing(m) || !m.onGround()) return;
                    p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Blocks.STONE));
                    for (boolean sneaks : new boolean[] {false, true}) {
                        p.setShiftKeyDown(sneaks);
                        p.interactOn(m, InteractionHand.MAIN_HAND, m.position());
                    }
                    check(h, p.getMainHandItem().getCount() == 1 && m.block(0) != Blocks.STONE.defaultBlockState(), "no hand should change them");
                    p.setShiftKeyDown(false);
                    p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    bot[0] = darktorch.garden.makeshift.game.HeadsBot.of(p, m, 3);
                    stage[0] = 2;
                    t[0] = 0;
                }
                case 2 -> {
                    Makeshift m = all.getFirst();
                    // It must come of its own accord, to somebody near who looks at it.
                    if (!Heads.playing(m)) {
                        // Nobody answering its first would put it off for two minutes, and the visit might be over by then.
                        m.notes.remove("heads.next");
                        Vec3 off = p.position().subtract(m.position()).multiply(1, 0, 1).normalize().scale(4);
                        Vec3 at = m.position().add(off);
                        p.setPos(at.x, m.getY(), at.z);
                        lookAt(p, m.getEyePosition());
                    } else bot[0].tick();
                    Record r = Records.of(m);
                    if (r.headsWon + r.headsLost < 3) return;
                    VisitBook.Tally tally = VisitBook.of(h.getLevel().getServer()).tally(p.getUUID());
                    check(h, tally.won() == r.headsWon && tally.lost() == r.headsLost && Visits.won(p) == r.headsWon && tally.longest() == r.longestRally, "every point should have been counted: " + tally);
                    stage[0] = 3;
                    t[0] = 0;
                }
                case 3 -> {
                    // And with one of the player's own.
                    lookAt(p, p.getEyePosition().add(0, 5, 0.1));
                    Makeshift m = all.getLast(), with = own.getFirst();
                    if (Heads.playing(m)) {
                        tossed[0] |= Heads.tossing(m) && Heads.of(m) != null;
                        if (m.act() != Visits.HURRAH) return;
                        check(h, !Records.of(with).friends.containsKey(Records.of(m).id), "a visitor is nobody's friend");
                        done(h, p);
                        h.succeed();
                    } else if (t[0] % 40 == 1) {
                        m.walk().halt(m);
                        m.stays = true;
                        Vec3 at = h.absoluteVec(new Vec3(7, 3, 13));
                        m.snapTo(at.x, at.y, at.z, 0, 0);
                        with.walk().halt(with);
                        with.stays = true;
                        with.snapTo(at.x + 4, at.y, at.z, 0, 0);
                        for (Makeshift o : all) if (o != m) {
                            o.walk().halt(o);
                            o.stays = true;
                            Vec3 aside = h.absoluteVec(new Vec3(1, 3, all.indexOf(o)));
                            o.snapTo(aside.x, aside.y, aside.z, 0, 0);
                        }
                        Heads.tossSoon(m);
                        check(h, t[0] < 1200, "they should have tossed by now: " + h.relativeVec(with.position()));
                    }
                }
                default -> {}
            }
        };
    }

    private static void leaves(GameTestHelper h) {
        List<Makeshift> own = new ArrayList<>();
        ServerPlayer p = yard(h, own);
        ready(h, () -> leaves(h, p, own));
    }

    private static Runnable leaves(GameTestHelper h, ServerPlayer p, List<Makeshift> own) {
        lookAt(p, p.getEyePosition().add(0, 5, 0.1));
        Visit v = Visit.begin(p, 1, 2);
        check(h, v != null, "they should have come");
        List<Makeshift> all = List.copyOf(v.members);
        for (Makeshift m : all) m.stays = true;
        int first = Visit.STAYS - 100;
        long[] touched = {0};
        int[] hands = {0};
        boolean[] waved = new boolean[all.size()];
        double[] went = new double[all.size()];
        return () -> {
            long now = h.getLevel().getGameTime(), here = now - v.began;
            if (hands[0] == 0 && here == first) {
                p.attack(all.getFirst());
                hands[0]++;
                touched[0] = now;
            }
            if (here < first || now - touched[0] < Visit.KEEPS) {
                check(h, !v.leaving() && all.stream().noneMatch(Makeshift::isRemoved), "they shouldn't go yet, " + here + " ticks in and " + (now - touched[0]) + " since a hand");
                return;
            }
            if (hands[0] == 1 && v.leaving() && all.getFirst().act() == Visits.WAVES_OFF) {
                // Already waving, and somebody pats one of them.
                p.interactOn(all.getFirst(), InteractionHand.MAIN_HAND, all.getFirst().position());
                check(h, !v.leaving(), "a pat should keep them");
                hands[0]++;
                touched[0] = now;
                return;
            }
            for (int i = 0; i < all.size(); i++) if (!all.get(i).isRemoved()) {
                waved[i] |= hands[0] == 2 && all.get(i).act() == Visits.WAVES_OFF;
                went[i] = all.get(i).position().subtract(p.position()).horizontalDistance();
            }
            if (Visit.of(p) != null) return;
            check(h, visitors(h) == 0, "they should have gone");
            for (int i = 0; i < all.size(); i++) check(h, waved[i] && went[i] > 13, "each should have waved, and walked off, and got " + went[i] + " away");
            for (Makeshift m : all) check(h, Records.get(h.getLevel(), m.record == null ? UUID.randomUUID() : m.record) == null, "nothing should be kept of them");
            for (Makeshift m : own) check(h, !m.isRemoved(), "the player's own should all still be there");
            done(h, p);
            h.succeed();
        };
    }

    private static void hosts(GameTestHelper h) {
        List<Makeshift> own = new ArrayList<>();
        ServerPlayer p = yard(h, own);
        int[] t = {0};
        ready(h, () -> {
            check(h, Visit.begin(p, 1, 3) != null && visitors(h) == 3, "they should have come");
            NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerChangedDimensionEvent(p, Level.OVERWORLD, Level.NETHER));
            check(h, visitors(h) == 0 && Visit.of(p) == null, "they should be gone when their host leaves for somewhere else");
            check(h, Visit.begin(p, 1, 2) != null && visitors(h) == 2, "they should have come again");
            p.setHealth(0);
            return () -> {
                if (++t[0] != 3) return;
                check(h, visitors(h) == 0 && Visit.of(p) == null, "they should be gone when their host dies");
                p.setHealth(20);
                ServerPlayer other = player(h, 9, 4.5);
                check(h, Visit.begin(other, 1, 3) != null && visitors(h) == 3, "they should have come to somebody else");
                leave(other);
                check(h, visitors(h) == 0 && Visit.of(other) == null, "they should be gone in the moment their host logs out");
                done(h, p);
                h.succeed();
            };
        });
    }

    private static void saved(GameTestHelper h) {
        floor(h);
        for (boolean visits : new boolean[] {true, false}) {
            Makeshift m = darktorch.garden.makeshift.MakeshiftGarden.MAKESHIFT.get().create(h.getLevel(), EntitySpawnReason.LOAD);
            if (visits) m.addTag(Visits.TAG);
            var e = NeoForge.EVENT_BUS.post(new EntityJoinLevelEvent(m, h.getLevel(), true));
            check(h, e.isCanceled() == visits, "one that was on a visit, and only one that was, should stay out of a world it was saved with");
        }
        h.succeed();
    }
}
