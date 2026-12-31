package darktorch.garden.yard;

import static darktorch.garden.yard.YardFieldTests.yard;
import static darktorch.garden.yard.YardToysTests.add;
import static darktorch.garden.yard.YardToysTests.after;
import static darktorch.garden.yard.YardToysTests.check;
import static darktorch.garden.yard.YardToysTests.each;
import static darktorch.garden.yard.YardToysTests.on;
import static darktorch.garden.yard.YardToysTests.set;
import static darktorch.garden.yard.YardToysTests.then;

import com.mojang.serialization.JsonOps;
import darktorch.garden.yard.Founders.Both;
import darktorch.garden.yard.Raising.Tally;
import darktorch.garden.yard.YardFieldTests.Yards;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Founders' Day (The Yard, section 20). Registered with {@link YardToysTests}. */
final class YardFoundersTests {
    private YardFoundersTests() {}

    static void register(RegisterGameTestsEvent event) {
        add(event, "founders_events_come_of_who_she_is", 40, YardFoundersTests::fixed);
        add(event, "founders_events_take_both_moves", 40, YardFoundersTests::scores);
        add(event, "founders_day_is_won_by_two_planned_children", 40, YardFoundersTests::planned);
        add(event, "founders_events_are_chalked_when_she_signs", 3000, YardFoundersTests::chalked);
        add(event, "founders_day_wants_a_dark_torch_of_yours", 1200, YardFoundersTests::wants);
        add(event, "founders_day_is_played_to_the_end", 12000, (h, at) -> plays(h, at, true));
        add(event, "founders_day_lost_opens_a_place_too", 12000, (h, at) -> plays(h, at, false));
        add(event, "founders_day_broken_off_opens_none", 3000, YardFoundersTests::broken);
    }

    private static final List<Tally> MOVES = List.of(Tally.AIR, Tally.WATER, Tally.COMPANY, Tally.AWAY);

    private static void fixed(GameTestHelper helper, BlockPos at) {
        Set<Both> all = EnumSet.noneOf(Both.class);
        for (int i = 0; i < 1000; i++) {
            UUID id = UUID.randomUUID();
            for (Tally calling : Tally.values()) {
                List<Both> is = Founders.fixes(id, calling);
                check(helper, is.size() == 3 && new HashSet<>(is).size() == 3, "three different: " + is);
                check(helper, MOVES.stream().filter(m -> is.stream().anyMatch(e -> e.takes(m))).count() == 3, "from three moves: " + is);
                check(helper, calling == Tally.GAMES || is.get(0).takes(calling) && is.get(1).takes(calling) && !is.get(2).takes(calling), "two of them with hers: " + calling + " " + is);
                check(helper, is.stream().noneMatch(e -> e.takes(Tally.GAMES)) && is.equals(Founders.fixes(id, calling)), "never a player's, and always the same");
                all.addAll(is);
            }
        }
        check(helper, all.size() == 6, "all six turn up: " + all);
        Founders.Founding f = new Founders.Founding(Optional.of(UUID.randomUUID()), Founders.fixes(UUID.randomUUID(), Tally.WATER), true, 3, true);
        check(helper, Founders.Founding.CODEC.parse(JsonOps.INSTANCE, Founders.Founding.CODEC.encodeStart(JsonOps.INSTANCE, f).getOrThrow()).getOrThrow().equals(f), "and it's kept");
        check(helper, Founders.places(new FieldDays.Sheet(7, true, List.of(), 0)) == 4 && Founders.places(new FieldDays.Sheet(7, true, List.of(), 0, false, f)) == 7, "a place for each day played");
        for (int i = 0; i < 9; i++) f = f.whenPlayed(false);
        check(helper, f.won() && Founders.places(new FieldDays.Sheet(7, true, List.of(), 0, false, f)) == 8, "and eight at most; what's won stays won");
        helper.succeed();
    }

    private static FieldDays.Kid kid(Map<Tally, Integer> moves, List<Part> handed, String stone, Part... on) {
        Map<String, Integer> ranks = new java.util.HashMap<>();
        moves.forEach((m, n) -> ranks.put(m.getSerializedName(), n));
        Map<Part, Integer> gifts = new java.util.HashMap<>();
        for (Part p : on) gifts.put(p, 12);
        return new FieldDays.Kid(0, List.of(on), gifts, Set.of(), Temperament.KIND, "", 0, new FieldDays.Raised(ranks, stone, handed, false, false, moves.keySet().stream().map(Tally::getSerializedName).toList()));
    }

    private static final Map<Both, Part> SUITED = Map.of(Both.OVER_THE_WATER, Part.FROG, Both.TWO_ON_THE_WIND, Part.HORNS, Both.INTO_THE_DARK, Part.LEAF_HAT, Both.FERRY, Part.BOAT, Both.DRY_FEET, Part.LEAF_HAT, Both.HOME_FROM_THE_DARK, Part.SCARF);

    private static void scores(GameTestHelper helper, BlockPos at) {
        for (Both e : Both.values()) {
            Part suits = SUITED.get(e);
            int worn = Founders.score(e, kid(Map.of(e.one, 3, e.other, 3), List.of(), "", suits)), handed = Founders.score(e, kid(Map.of(e.one, 3, e.other, 3), List.of(suits), "")), plain = Founders.score(e, kid(Map.of(e.one, 3, e.other, 3), List.of(), ""));
            check(helper, worn == 18 && handed == 18 && worn > Founders.SCORE, e + " should be won by that, with 18, not " + worn + " and " + handed);
            check(helper, plain == Founders.SCORE, "without it they're even, and that's the visitors': " + plain);
            for (Tally only : Tally.values()) for (String stone : List.of("", "chokmah", "binah", "chesed", "gevurah", "yesod"))
                check(helper, Founders.score(e, kid(Map.of(only, 5), List.of(suits), stone, suits)) <= Founders.SCORE, only + " alone never wins " + e);
            check(helper, Founders.score(e, kid(Map.of(e.one, 5, e.other, 5), List.of(suits), Map.of(FieldDay.Kind.OVER, "chesed", FieldDay.Kind.PERCH, "gevurah", FieldDay.Kind.SLIDE, "chokmah", FieldDay.Kind.POND, "yesod", FieldDay.Kind.HIDE, "binah").get(e.kind))) == 24, "and a stone that's good at it is worth 2");
        }
        helper.succeed();
    }

    /** Carved by one who had the move its first two events share, so with the first rank of it, and with her carver's trick, and each raised to one of the other two. */
    private static void planned(GameTestHelper helper, BlockPos at) {
        for (int i = 0; i < 200; i++) for (Tally calling : Tally.values()) {
            List<Both> is = Founders.fixes(UUID.randomUUID(), calling);
            Both a = is.get(0), b = is.get(1);
            Tally shared = b.takes(a.one) ? a.one : a.other;
            List<FieldDays.Kid> two = new ArrayList<>();
            for (Both e : List.of(a, b)) two.add(kid(Map.of(shared, 1, e.one == shared ? e.other : e.one, 5), List.of(SUITED.get(e)), ""));
            check(helper, Founders.score(a, two.get(0)) > Founders.SCORE && Founders.score(b, two.get(1)) > Founders.SCORE, "two should win theirs, and with the hoop that's the day: " + is);
            FieldDays.Kid same = kid(Map.of(shared, 5), List.of(SUITED.get(a)), "");
            check(helper, is.stream().noneMatch(e -> Founders.score(e, same) > Founders.SCORE), "and nobody who only has her carver's");
        }
        helper.succeed();
    }

    /** As if she'd signed: her own calling, and whatever was handed down. */
    private static void signs(Life l, Tally calling, Tally handed, Part trick) {
        l.raised.stage = Raising.Stage.SIGNED;
        l.raised.calling = calling;
        l.raised.mark = new Raising.Mark(l.id, calling, l.temperament, 0, Optional.empty());
        l.raised.adds(calling, Raising.RANKS[4]);
        if (handed == null) return;
        l.raised.adds(handed, Raising.RANKS[4]);
        l.raised.above.add(new Raising.Mark(UUID.randomUUID(), handed, Temperament.KIND, 0, Optional.ofNullable(trick)));
    }

    private static void founded(Yards y, List<Both> events, int played) {
        FieldDays all = FieldDays.of(y.p().level().getServer());
        all.set(y.p().getUUID(), new FieldDays.Sheet(7, true, List.of(), 0, false, new Founders.Founding(Optional.of(y.all().getFirst().id), events, true, played, false)));
    }

    private static void chalked(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Yards y = yard(helper, at, 0);
        FieldDays days = FieldDays.of(level.getServer());
        y.pennant().discard();
        after(helper, 5, () -> {
            check(helper, Founders.chalked(y.p().getUUID()).isEmpty() && !days.sheet(y.p().getUUID()).founding().fixed(), "nothing till somebody signs");
            Life l = y.all().get(1);
            signs(l, Tally.WATER, null, null);
            then(helper, () -> days.sheet(y.p().getUUID()).founding().seen(), () -> {
                Founders.Founding is = days.sheet(y.p().getUUID()).founding();
                List<Scratch> all = Founders.chalked(y.p().getUUID());
                check(helper, is.first().orElseThrow().equals(l.id) && is.events().equals(Founders.fixes(l.id, Tally.WATER)), "hers, and no other");
                check(helper, all.stream().map(Scratch::of).toList().equals(is.events().stream().map(Both::picture).toList()), "chalked: " + all);
                check(helper, all.stream().allMatch(s -> s.position().distanceTo(l.home.at()) < 8), "by her plinth, while there's no pole");
                signs(y.all().getFirst(), Tally.AIR, null, null);
                Pennant pole = Pennant.put(level, y.p(), on(at, 7, 0, 7));
                after(helper, 60, () -> {
                    check(helper, days.sheet(y.p().getUUID()).founding().equals(is), "for good");
                    List<Scratch> now = Founders.chalked(y.p().getUUID());
                    check(helper, now.size() == 3 && now.stream().allMatch(s -> s.position().distanceTo(pole.position()) < 8), "and by the pole when there is one");
                    pole.discard();
                    y.ends(helper);
                });
            });
        });
    }

    private static void wants(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Yards y = yard(helper, at, 0);
        founded(y, List.of(Both.INTO_THE_DARK, Both.TWO_ON_THE_WIND, Both.HOME_FROM_THE_DARK), 0);
        then(helper, () -> !Founders.chalked(y.p().getUUID()).isEmpty(), () -> {
            check(helper, FieldDay.begins(y.p(), y.pennant(), null, false) == null && y.day() == null, "nobody comes while there's no dark");
            then(helper, () -> level.getEntitiesOfClass(Scratch.class, new AABB(at).inflate(20)).stream().anyMatch(s -> s.of() == Scratch.Of.TORCH), () -> {
                check(helper, BlockPos.betweenClosedStream(new AABB(at).inflate(16, 4, 16)).noneMatch(p -> level.getBlockState(p).getBlock() instanceof darktorch.block.DarkTorchBlock), "and nobody but you puts one up");
                y.ends(helper);
            });
        });
    }

    /** Something to get up on, a pond, and somewhere dark. */
    private static void ready(ServerLevel level, BlockPos at) {
        set(level, at, 10, 1, 4, Blocks.STONE_BRICKS);
        for (int x = 0; x < 4; x++) for (int z = 0; z < 3; z++) {
            set(level, at, x + 4, -1, z - 12, Blocks.STONE);
            set(level, at, x + 4, 0, z - 12, Blocks.WATER);
        }
        level.setBlock(at.offset(-12, 1, 10), darktorch.ModBlocks.DARK_TORCH.get().defaultBlockState(), 3);
        Things.clear();
    }

    private static void plays(GameTestHelper helper, BlockPos at, boolean well) {
        ServerLevel level = helper.getLevel();
        ready(level, at);
        Yards y = yard(helper, at, 0);
        FieldDays days = FieldDays.of(level.getServer());
        // What each of the six moves is, over the two of them.
        List<Both> events = well ? List.of(Both.OVER_THE_WATER, Both.INTO_THE_DARK, Both.DRY_FEET) : List.of(Both.TWO_ON_THE_WIND, Both.FERRY, Both.HOME_FROM_THE_DARK);
        for (int i = 0; i < 3; i++) if (well || i == 0) signs(y.all().get(i), events.get(i).one, events.get(i).other, SUITED.get(events.get(i)));
        founded(y, events, 0);
        Lives lives = Lives.of(level.getServer());
        lives.goesToSchool(y.all().getFirst(), School.RAIN);
        then(helper, () -> !Founders.chalked(y.p().getUUID()).isEmpty(), () -> {
            y.pennant().shows();
            check(helper, y.pennant().cloths() == 8 && y.pennant().own() == 1 + y.all().getFirst().raised.mark().which() && !y.pennant().ring(), "the next is their own, with her mark");
            FieldDay d = FieldDay.begins(y.p(), y.pennant(), null, false);
            check(helper, d != null && d.founders && d.visitors.size() == 7 && d.events.size() == 3 && d.rally() == 10, "one from every school");
            check(helper, y.all().getFirst().where() == Life.Where.HOME && d.pupils.isEmpty(), "and she's home to open it");
            boolean[] carried = {false};
            int[] still = {0};
            each(helper, () -> {
                carried[0] |= level.getEntitiesOfClass(Toy.class, new AABB(at).inflate(20)).stream().anyMatch(t -> t.what() == Toy.What.PENNANT);
                d.rallied(11);
                if (d.phase() == FieldDay.Phase.PLAYS && y.all().stream().map(lives::body).anyMatch(c -> c != null && c.act() == Acts.STILL)) still[0]++;
            });
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, () -> {
                check(helper, carried[0], "she carries the pennant in");
                for (int i = 0; i < 3; i++) check(helper, d.puts(d.events.get(i), y.all().get(i).id), "each to her own");
                check(helper, d.phase() == FieldDay.Phase.PLAYS && FieldDay.dressed(y.p().getUUID()), "and that's settled");
                check(helper, Founders.places(days.sheet(y.p().getUUID())) == 4, "no place for only beginning it");
                then(helper, () -> d.phase() == FieldDay.Phase.LEAVES, () -> {
                    String told = d.results.stream().map(r -> r.event().both() + " " + r.ours() + ":" + r.theirs() + " " + r.won()).toList().toString();
                    check(helper, d.results.size() == 4 && d.won() == well, "it should be " + (well ? "won: " : "lost: ") + told);
                    check(helper, d.stopped == 0, "and everybody should have got through hers: " + told);
                    check(helper, still[0] >= Founders.STILL, "with a moment between the two");
                    Founders.Founding f = days.sheet(y.p().getUUID()).founding();
                    check(helper, f.played() == 1 && f.won() == well && Founders.places(days.sheet(y.p().getUUID())) == 5, "a place either way: " + f);
                    check(helper, y.pennant().ring() == well && !days.sheet(y.p().getUUID()).mirror() && days.sheet(y.p().getUUID()).won() == 7, "and a ring of eight if it's won");
                    y.ends(helper);
                });
            });
        });
    }

    private static void broken(GameTestHelper helper, BlockPos at) {
        ready(helper.getLevel(), at);
        Yards y = yard(helper, at, 0);
        signs(y.all().getFirst(), Tally.AIR, null, null);
        founded(y, List.of(Both.OVER_THE_WATER, Both.TWO_ON_THE_WIND, Both.FERRY), 2);
        then(helper, () -> !Founders.chalked(y.p().getUUID()).isEmpty(), () -> {
            FieldDay d = FieldDay.begins(y.p(), y.pennant(), null, false);
            check(helper, d != null && d.founders, "they should come");
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, () -> {
                check(helper, d.picks(), "three should do");
                after(helper, 40, () -> {
                    y.p().attack(y.pennant());
                    check(helper, y.day() == null, "it's off");
                    check(helper, Founders.places(FieldDays.of(helper.getLevel().getServer()).sheet(y.p().getUUID())) == 6, "and it opened nothing");
                    y.ends(helper);
                });
            });
        });
    }
}
