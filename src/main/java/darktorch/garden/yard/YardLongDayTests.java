package darktorch.garden.yard;

import static darktorch.garden.yard.YardToysTests.check;
import static darktorch.garden.yard.YardToysTests.each;
import static darktorch.garden.yard.YardToysTests.gate;
import static darktorch.garden.yard.YardToysTests.looks;
import static darktorch.garden.yard.YardToysTests.on;
import static darktorch.garden.yard.YardToysTests.player;
import static darktorch.garden.yard.YardToysTests.set;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/**
 * Three ordinary days of five children in a furnished yard, with nobody asking them for anything, and a count of what each did. It takes minutes, and
 * turns on what the other tests turn off, so it's only there when it's asked for, by itself: YARD_LONG=1 in the environment.
 */
final class YardLongDayTests {
    private YardLongDayTests() {}

    private static final int DAYS = 3;
    /** What each child was seen at, by day: ticks and times. */
    private static final class Seen {
        final Map<String, int[]> did = new TreeMap<>();
        String at = "";
        int day, idle, longest, longestAt;
    }

    private static final Map<YardChild, String> CHOSE = new HashMap<>();

    static void register(RegisterGameTestsEvent event) {
        if (System.getenv("YARD_LONG") != null) YardToysTests.add(event, "long_days", 24000 * DAYS + 200, YardLongDayTests::days);
    }

    private static void days(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild.nights = true;
        YardChild.bores = 50;
        Jobs.forgets = true;
        for (int i = 0; i < Activities.ALL.size(); i++) {
            Activities.Entry e = Activities.ALL.get(i);
            String name = Plays.ALL.entrySet().stream().filter(x -> x.getValue() == e.what()).map(Map.Entry::getKey).findFirst().orElse("other_" + i);
            Activities.ALL.set(i, new Activities.Entry((c, l) -> {
                List<Step> steps = e.what().choose(c, l);
                if (steps != null) CHOSE.put(c, name);
                return steps;
            }, e.weight(), e.suits()));
        }
        // Slide, gate, sand, water, a bed with bare dirt by it and a pot, two note blocks and a plate that lights a lamp.
        YardPlaysTests.stairs(level, at.offset(4, 0, -8));
        gate(level, at.offset(0, 0, 8));
        for (int x = 0; x < 4; x++) for (int z = 0; z < 4; z++) {
            set(level, at, x - 9, -1, z + 3, Blocks.STONE);
            set(level, at, x - 9, 0, z + 3, Blocks.SAND);
        }
        YardPlaysTests.water(level, at.offset(-10, 0, -8));
        YardPlaysTests.bed(level, at.offset(7, 0, 1));
        for (Block b : List.of(Blocks.POPPY, Blocks.CORNFLOWER)) set(level, at, b == Blocks.POPPY ? 7 : 9, 1, 3, b);
        for (int x = 6; x < 11; x++) set(level, at, x, 0, 2, Blocks.DIRT);
        set(level, at, 10, 1, 5, Blocks.POTTED_POPPY);
        level.setBlock(at.offset(2, 1, -4), Blocks.NOTE_BLOCK.defaultBlockState().setValue(NoteBlock.NOTE, 5), 3);
        level.setBlock(at.offset(4, 1, -4), Blocks.NOTE_BLOCK.defaultBlockState().setValue(NoteBlock.NOTE, 9), 3);
        BlockPos plate = at.offset(-4, 1, -2);
        level.setBlock(plate, Blocks.STONE_PRESSURE_PLATE.defaultBlockState(), 3);
        set(level, at, -4, 1, -1, Blocks.REDSTONE_WIRE);
        set(level, at, -4, 0, 0, Blocks.REDSTONE_LAMP);
        set(level, at, -4, 1, 0, Blocks.REDSTONE_WIRE);
        ServerPlayer p = player(helper, on(at, 0, 0, 14));
        p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        looks(p, on(at, 0, 0, 0));
        Lives lives = Lives.of(level.getServer());
        List<Life> all = new ArrayList<>();
        List<Temperament> as = List.of(Temperament.BOLD, Temperament.KIND, Temperament.CAREFUL, Temperament.SILLY, Temperament.SHY);
        List<Part> has = List.of(Part.BELL, Part.BUCKET, Part.FEATHER, Part.HOOP, Part.LEAF_HAT);
        for (int i = 0; i < 5; i++) {
            Life l = lives.found(level, on(at, i * 2 - 4, 0, 2), p.getUUID(), true);
            l.temperament = as.get(i);
            l.given(has.get(i));
            lives.look(l);
            all.add(l);
        }
        check(helper, Plates.taps(p, plate, false), "the plate should be theirs");
        Map<Life, Seen> seen = new HashMap<>();
        all.forEach(l -> seen.put(l, new Seen()));
        Map<String, Integer> did = new TreeMap<>();
        Map<Life, Integer> was = new HashMap<>();
        Tunes[] last = {null};
        Map<String, Integer> jobs = new TreeMap<>();
        int[] before = {0, 0, 0};
        long start = level.getOverworldClockTime();
        each(helper, () -> {
            long t = level.getOverworldClockTime() - start;
            boolean day = Arrival.day(level);
            looks(p, on(at, 0, 0, 0));
            for (Life l : all) {
                YardChild c = lives.body(l);
                if (c == null) continue;
                Seen s = seen.get(l);
                YardChild.Play is = c.playing();
                if (is == null || is == YardChild.Play.WANDER || is == YardChild.Play.HOME) CHOSE.remove(c);
                String now = is == null ? "idle" : is != YardChild.Play.GAME ? is.name().toLowerCase(java.util.Locale.ROOT) : Caps.sits(c) ? "sits" : c.act() == Poses.RING ? "bell_at_dusk" : c.minds() ? "tidies" : HoopGame.of(c) != null ? "hoop" : Statues.in(c) ? "statues"
                        : CHOSE.getOrDefault(c, "joins");
                if (!now.equals(s.at)) {
                    jobs.merge(t / 24000 + " " + now, 1, Integer::sum);
                    if (day) s.did.computeIfAbsent(now, k -> new int[2])[1]++;
                }
                s.at = now;
                if (!day) {
                    s.idle = 0;
                    continue;
                }
                s.day++;
                s.did.computeIfAbsent(now, k -> new int[2])[0]++;
                s.idle = is == null ? s.idle + 1 : 0;
                if (s.idle > s.longest) {
                    s.longest = s.idle;
                    s.longestAt = (int) t;
                }
            }
            int marks = Jobs.of(level).marks.size(), castles = Jobs.of(level).castles.stream().mapToInt(h -> h.size).sum(), grown = Jobs.of(level).grown.size();
            if (marks != before[0]) jobs.merge(t / 24000 + " =marks changed", 1, Integer::sum);
            if (castles > before[1]) jobs.merge(t / 24000 + " =castle grew", 1, Integer::sum);
            if (castles < before[1]) jobs.merge(t / 24000 + " =castle flattened", 1, Integer::sum);
            if (grown > before[2]) jobs.merge(t / 24000 + " =flower grew", 1, Integer::sum);
            before[0] = marks;
            before[1] = castles;
            before[2] = grown;
            if (t < 24000L * DAYS) return;
            for (Life l : all) {
                Seen s = seen.get(l);
                System.out.println("LONG " + l.temperament + " " + l.on.values() + " by day " + s.day + " longest idle " + s.longest + " at " + s.longestAt);
                s.did.entrySet().stream().sorted((a, b) -> b.getValue()[0] - a.getValue()[0]).forEach(e -> System.out.println("LONG    " + l.temperament + " " + e.getKey() + " " + Math.round(1000.0 * e.getValue()[0] / s.day) / 10.0 + "% " + e.getValue()[1]));
            }
            jobs.forEach((k, v) -> System.out.println("LONGDAY " + k + " " + v));
            helper.succeed();
        });
    }
}
