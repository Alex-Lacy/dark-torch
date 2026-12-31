package darktorch.garden.makeshift.game;

import static darktorch.garden.makeshift.game.GameTests.*;

import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.parts.GameParts;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** That Heads is itself with each of the later kinds of body: how they run, how they fly, and that a player still has a fair game of it. */
public final class HeadsTests {
    private HeadsTests() {}

    private static final Logger LOG = LoggerFactory.getLogger("makeshift");
    private static final Block COPPER = Blocks.COPPER_BLOCK.weathering().unaffected();

    /** One block of each of the twelve. */
    public static final Map<Family, Block> TWELVE = twelve();

    private static Map<Family, Block> twelve() {
        Map<Family, Block> all = new EnumMap<>(Family.class);
        all.put(Family.SLIME, Blocks.SLIME_BLOCK);
        all.put(Family.GLASS, Blocks.GLASS);
        all.put(Family.LOOSE, Blocks.DIRT);
        all.put(Family.ASH, ours("packed_ash"));
        all.put(Family.STAR, ours("starry_sagestone"));
        all.put(Family.NIGHT, ours("nightstone"));
        all.put(Family.MERCY, ours("mercystone"));
        all.put(Family.WRATH, ours("wrathstone"));
        all.put(Family.LAUREL, ours("laurelwood_planks"));
        all.put(Family.PAPER, ours("hall_plaster"));
        all.put(Family.DREAM, ours("violet_rock"));
        all.put(Family.KINGDOM, ours("kingdomstone"));
        return all;
    }

    private static Block ours(String name) {
        return BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id(name));
    }

    public static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer()) return;
        add(event, "visits_heads_lands_where_it_is_aimed", 400, HeadsTests::aimed);
        add(event, "visits_heads_each_flies_its_own_way", 400, HeadsTests::flies);
        add(event, "visits_heads_each_lands_its_own_way", 400, HeadsTests::lands);
        add(event, "visits_heads_loose_falls_short_and_the_rest_reach_you", 2400, HeadsTests::served);
        add(event, "visits_heads_each_runs_its_own_way", 400, HeadsTests::runs);
        add(event, "visits_heads_stars_cross_a_gap", 300, HeadsTests::gap);
        add(event, "visits_heads_night_stands_in_the_rain", 300, HeadsTests::rain);
        add(event, "visits_heads_dream_goes_wide_one_time_in_four", 100, HeadsTests::wide);
        add(event, "visits_heads_always_comes_back", 700, HeadsTests::back);
        add(event, "visits_heads_is_fair_on_feet_one", LONGEST + 100, h -> fair(h, 0, true));
        add(event, "visits_heads_is_fair_on_feet_two", LONGEST + 100, h -> fair(h, 6, true));
        add(event, "visits_heads_is_fair_with_heads_one", LONGEST + 100, h -> fair(h, 0, false));
        add(event, "visits_heads_is_fair_with_heads_two", LONGEST + 100, h -> fair(h, 6, false));
    }

    // ---- In the air ----

    private static ThrownHead head(GameTestHelper h, Vec3 at, Block of) {
        Makeshift m = put(h, 1, 1, COPPER, COPPER, of);
        ThrownHead head = new ThrownHead(GameParts.HEAD.get(), h.getLevel());
        head.of(m);
        head.setPos(h.absoluteVec(at));
        check(h, h.getLevel().addFreshEntity(head), "a head should have been put in the air");
        return head;
    }

    /** Every family there is, each lobbed three ways at a place, and the place it's drawn as going to. */
    private static void aimed(GameTestHelper h) {
        floor(h);
        Map<Family, Block> all = new EnumMap<>(TWELVE);
        all.putAll(Map.of(Family.WOOL, Blocks.WOOL.white(), Family.STONE, Blocks.STONE, Family.METAL, COPPER, Family.HAY, Blocks.HAY_BLOCK));
        record Lob(Family f, ThrownHead head, Vec3 to, Vec3 drawn, int ticks) {}
        List<Lob> lobs = new ArrayList<>();
        for (var each : all.entrySet()) for (int way = 0; way < 3; way++) {
            ThrownHead head = head(h, new Vec3(8.5, 4, 4.5), each.getValue());
            Vec3 to = h.absoluteVec(way == 0 ? new Vec3(13.2, 3, 4.6) : way == 1 ? new Vec3(5.2, 3, 2.3) : new Vec3(9.2, 3, 7.4));
            head.lob(to, head.longFor(way == 0 ? Heads.FIRST : Heads.FASTEST));
            lobs.add(new Lob(each.getKey(), head, to, head.comesDown(-64), head.flight()));
        }
        h.succeedWhen(() -> {
            for (Lob l : lobs) check(h, l.head.fell != null, l.f + " should have come down");
            for (Lob l : lobs) {
                double off = l.head.fell.subtract(l.to).horizontalDistance(), drawn = l.head.fell.distanceTo(l.drawn);
                check(h, off < 0.35, l.f + " came down " + off + " from where it was aimed");
                check(h, drawn < 0.02, l.f + " came down " + drawn + " from where it said it would");
            }
        });
    }

    private static void flies(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 1, 7.5);
        // Glass goes the other way each time it's batted, and is as far off to the one side as to the other.
        ThrownHead glass = head(h, new Vec3(3, 4, 4.5), Blocks.GLASS);
        Vec3 how = new Vec3(0.3, 0.3, 0);
        double[] went = new double[2];
        for (int i = 0; i < 2; i++) {
            glass.send(how, 18, p);
            went[i] = glass.comesDown(-64).z - glass.position().z;
        }
        check(h, went[0] * went[1] < 0 && Math.abs(went[0]) > 0.4 && Math.abs(went[0] + went[1]) < 0.05, "glass should bend one way and then the other, and went " + went[0] + " and " + went[1]);
        // Paper bends the way it was turned.
        ThrownHead paper = head(h, new Vec3(3, 4, 4.5), TWELVE.get(Family.PAPER));
        paper.setDeltaMovement(-0.2, 0, 0.05);
        paper.send(new Vec3(-0.2, 0.2, -0.05), 18, p);
        float one = paper.bends();
        paper.setDeltaMovement(-0.2, 0, -0.05);
        paper.send(new Vec3(-0.2, 0.2, 0.05), 18, p);
        check(h, one * paper.bends() < 0, "paper should bend the way it was turned: " + one + ", " + paper.bends());
        // How hard each leaves the bat, for its weight.
        Vec3 look = new Vec3(1, 0, 0);
        double wrath = head(h, new Vec3(3, 4, 4.5), TWELVE.get(Family.WRATH)).batted(look).x, stone = head(h, new Vec3(3, 4, 4.5), Blocks.STONE).batted(look).x;
        check(h, Math.abs(wrath / stone - 1.25) < 0.01, "wrath should leave the bat a quarter faster than stone, and leaves " + wrath / stone);
        double loose = head(h, new Vec3(3, 4, 4.5), Blocks.DIRT).batted(look).x, wood = head(h, new Vec3(3, 4, 4.5), Blocks.OAK_PLANKS).batted(look).x;
        check(h, Math.abs(loose / wood - 0.8) < 0.01, "loose should go four fifths as far as wood of its weight, and goes " + loose / wood);
        // Stars hang for half a second at the top. Hay is as heavy, and doesn't.
        ThrownHead star = head(h, new Vec3(3, 4, 4.5), TWELVE.get(Family.STAR));
        star.lob(h.absoluteVec(new Vec3(8, 3, 4.5)), star.longFor(Heads.FIRST));
        int[] hung = {0};
        double[] top = {0, 0}, y = {star.getY()};
        for (Block b : new Block[] {TWELVE.get(Family.PAPER), TWELVE.get(Family.DREAM)}) {
            ThrownHead slow = head(h, new Vec3(3, 4, 4.5), b), quick = head(h, new Vec3(3, 4, 4.5), b == TWELVE.get(Family.DREAM) ? Blocks.HAY_BLOCK : Blocks.WOOL.white());
            double part = slow.falls() / quick.falls(), meant = b == TWELVE.get(Family.DREAM) ? 0.75 : 0.6;
            check(h, Math.abs(part - meant) < 0.01, "it should fall at " + meant + " of the rate, and falls at " + part);
            slow.discard();
            quick.discard();
        }
        each(h, () -> {
            if (star.fell == null && star.flown > 1 && star.getY() == y[0]) hung[0]++;
            y[0] = star.getY();
            top[0] = Math.max(top[0], star.getY());
        });
        h.succeedWhen(() -> {
            check(h, star.fell != null, "it should have come down");
            check(h, hung[0] == HeadFlight.HANGS, "it should have hung for " + HeadFlight.HANGS + " ticks, and did for " + hung[0]);
            leave(p);
        });
    }

    private static void lands(GameTestHelper h) {
        floor(h);
        // One lane each on stone, a wall for slime, and hay beside mercy to skid less than it.
        for (int z = 0; z < 9; z++) for (int y = 3; y < 7; y++) h.setBlock(new BlockPos(17, y, z), Blocks.STONE);
        Map<Family, ThrownHead> all = new EnumMap<>(Family.class);
        for (Family f : List.of(Family.SLIME, Family.LOOSE, Family.ASH, Family.NIGHT, Family.KINGDOM, Family.MERCY, Family.LAUREL, Family.STONE, Family.WOOD)) {
            ThrownHead head = head(h, new Vec3(3, 4, 0.5 + all.size() * 0.95), f == Family.STONE ? Blocks.STONE : f == Family.WOOD ? Blocks.OAK_PLANKS : TWELVE.get(f));
            head.lob(head.position().add(4, -1, 0), 14);
            all.put(f, head);
        }
        ThrownHead thrown = head(h, new Vec3(13, 4, 4.5), Blocks.SLIME_BLOCK);
        thrown.send(new Vec3(0.5, 0.15, 0), 18, null);
        int[] stuck = {0};
        double[] wall = {0};
        Map<Family, Double> high = new EnumMap<>(Family.class);
        int[] hops = {0};
        boolean[] air = {false};
        each(h, () -> {
            if (thrown.doing() == ThrownHead.STUCK) {
                stuck[0]++;
                wall[0] = h.relativeVec(thrown.position()).y;
                check(h, h.relativeVec(thrown.position()).x > 16.5, "it should be against the wall");
            }
            all.forEach((f, head) -> {
                if (head.fell != null) high.merge(f, head.getY() - head.fell.y, Math::max);
            });
            ThrownHead l = all.get(Family.LAUREL);
            if (l.fell == null) return;
            boolean up = !l.onGround() && l.getY() - l.fell.y > 0.03;
            if (up && !air[0]) hops[0]++;
            air[0] = up;
        });
        h.runAfterDelay(160, () -> {
            Map<Family, Double> on = new EnumMap<>(Family.class);
            all.forEach((f, head) -> {
                check(h, head.fell != null, f + " should have come down");
                on.put(f, head.position().subtract(head.fell).horizontalDistance());
            });
            for (Family f : List.of(Family.SLIME, Family.LOOSE, Family.ASH, Family.NIGHT, Family.KINGDOM)) check(h, on.get(f) < 0.05 && high.get(f) < 0.05, f + " should stay where it comes down, and went " + on.get(f) + " and up " + high.get(f));
            check(h, on.get(Family.MERCY) > on.get(Family.STONE) * 2, "mercy should skid on stone as on ice: " + on);
            check(h, hops[0] == 2 && Math.abs(high.get(Family.LAUREL) - 5 / 16.0) < 0.05, "laurel should bounce once more than the rest, five pixels high, and did " + hops[0] + " times, " + high.get(Family.LAUREL) * 16);
            check(h, stuck[0] >= 9 && stuck[0] <= 11 && wall[0] > 3.3, "slime should stick to a wall for ten ticks, and did for " + stuck[0]);
            check(h, thrown.fell != null && h.relativeVec(thrown.position()).x > 16 && h.relativeVec(thrown.position()).y < 3.2, "and then drop, and is at " + h.relativeVec(thrown.position()));
            LOG.info("How far each head goes on once it's down: {}", on);
            h.succeed();
        });
    }

    /** A real serve with each new head, all at one player. */
    private static void served(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 10.5, 4.5);
        List<Family> all = List.copyOf(TWELVE.keySet());
        Vec3[] fell = new Vec3[all.size()];
        Makeshift[] now = {null};
        int[] at = {-1};
        each(h, () -> {
            if (at[0] >= all.size()) return;
            if (at[0] < 0 || fell[at[0]] != null) {
                if (now[0] != null) now[0].discard();
                if (++at[0] >= all.size()) return;
                now[0] = put(h, 6, 4.5, COPPER, COPPER, TWELVE.get(all.get(at[0])));
                now[0].notes.put(Heads.NOW, p.getUUID());
                return;
            }
            ThrownHead head = Heads.of(now[0]);
            if (head != null && head.fell != null) fell[at[0]] = head.fell;
        });
        h.succeedWhen(() -> {
            check(h, at[0] >= all.size(), "each should have served");
            for (int i = 0; i < all.size(); i++) {
                double off = fell[i].distanceTo(p.position());
                if (all.get(i) == Family.LOOSE) check(h, off > 1 && off < 1.9, "loose should fall short, and fell " + off + " from them");
                else check(h, off < 1, all.get(i) + " should come down at their feet, and came down " + off + " from them");
            }
            leave(p);
        });
    }

    // ---- On its feet ----

    private static double along(GameTestHelper h, Makeshift m) {
        return h.relativeVec(m.position()).x;
    }

    /** Each told to run ten blocks, and to stop after four. */
    private static void runs(GameTestHelper h) {
        floor(h);
        List<Family> all = List.of(Family.SLIME, Family.GLASS, Family.PAPER, Family.STAR, Family.MERCY, Family.WRATH, Family.ICE, Family.STONE, Family.LAUREL);
        List<Makeshift> bodies = new ArrayList<>();
        List<HeadsFeet> feet = new ArrayList<>();
        double[] most = new double[all.size()];
        int[] stood = new int[all.size()], hops = new int[all.size()];
        double[] was = new double[all.size()], furthest = new double[all.size()];
        float[] turned = {0};
        boolean[] up = {false};
        for (Family f : all) {
            Makeshift m = put(h, 2, 0.5 + bodies.size(), f == Family.ICE ? Blocks.PACKED_ICE : f == Family.STONE ? Blocks.STONE : TWELVE.get(f), COPPER, Blocks.OAK_PLANKS);
            bodies.add(m);
            feet.add(new HeadsFeet());
        }
        int[] t = {0};
        each(h, () -> {
            if (++t[0] <= 10) return;
            for (int i = 0; i < all.size(); i++) {
                Makeshift m = bodies.get(i);
                double x = along(h, m), step = x - was[i];
                if (t[0] > 12 && t[0] <= 32) {
                    most[i] = Math.max(most[i], step);
                    if (step < 0.01) stood[i]++;
                }
                was[i] = x;
                furthest[i] = Math.max(furthest[i], x);
                if (i == 0 && !m.onGround() && !up[0]) hops[0]++;
                if (i == 0) up[0] = !m.onGround();
                Vec3 before = m.getDeltaMovement().multiply(1, 0, 1);
                // All of them four blocks on, and the one made of stars then straight behind it.
                Vec3 to = h.absoluteVec(new Vec3(all.get(i) == Family.STAR && t[0] > 22 ? 1 : 6, 3, 0.5 + i));
                feet.get(i).run(m, to, 1);
                Vec3 after = m.getDeltaMovement().multiply(1, 0, 1);
                if (all.get(i) == Family.STAR && before.length() > 0.02 && after.length() > 0.02) turned[0] = Math.max(turned[0], (float) Math.toDegrees(Math.acos(Math.min(1, before.normalize().dot(after.normalize())))));
            }
        });
        h.runAfterDelay(110, () -> {
            for (int i = 0; i < all.size(); i++) check(h, Math.abs(most[i] - HeadsFeet.runs(all.get(i))) < 0.02, all.get(i) + " should run at " + HeadsFeet.runs(all.get(i)) + ", and ran at " + most[i]);
            double[] over = new double[all.size()];
            for (int i = 0; i < all.size(); i++) over[i] = furthest[i] - 6;
            int slime = 0, glass = 1, paper = 2, star = 3, mercy = 4, wrath = 5, ice = 6, stone = 7;
            LOG.info("Past where they meant to stop: mercy {}, wrath {}, ice {}, stone {}", over[mercy], over[wrath], over[ice], over[stone]);
            check(h, stood[glass] >= 6 && stood[glass] <= 9, "glass should stand 8 ticks in 20, and stood " + stood[glass]);
            check(h, stood[paper] >= 6 && stood[paper] <= 12, "paper should stand as long as it runs, and stood " + stood[paper] + " of 20");
            check(h, hops[slime] >= 3, "slime should go in hops, and made " + hops[slime]);
            check(h, over[stone] < 0.05 && over[wrath] > 0.2 && over[wrath] < over[ice] * 0.75, "wrath should overrun, by about half of what ice does");
            check(h, over[mercy] < 0.3, "mercy should slide a little and stop");
            check(h, turned[0] > 8 && turned[0] <= 12.1 && along(h, bodies.get(star)) < 2.5, "stars should come round, no more than 12 degrees at a time, and turned " + turned[0] + " and are at " + along(h, bodies.get(star)));
            Makeshift loose = bodies.get(0), other = bodies.get(stone);
            loose.wear(Makeshift.FEET, Blocks.DIRT.defaultBlockState());
            check(h, HeadsFeet.low(loose) == 0.1 && HeadsFeet.low(other) == 0.3, "loose should take a head lower than the rest");
            check(h, HeadsFeet.leash(bodies.get(8)) == 9 && HeadsFeet.leash(other) == 7, "laurel should go further for one than the rest");
            h.succeed();
        });
    }

    /** Two blocks wide and three deep. Stars get over it and wood doesn't. */
    private static void gap(GameTestHelper h) {
        floor(h);
        for (int x = 7; x < 9; x++) for (int z = 0; z < 9; z++) for (int y = 0; y < 3; y++) h.setBlock(new BlockPos(x, y, z), Blocks.AIR);
        Makeshift star = put(h, 4, 2.5, TWELVE.get(Family.STAR), COPPER, Blocks.OAK_PLANKS), wood = put(h, 4, 6.5, Blocks.OAK_PLANKS, COPPER, Blocks.OAK_PLANKS);
        HeadsFeet one = new HeadsFeet(), two = new HeadsFeet();
        boolean[] fell = {false};
        each(h, () -> {
            one.run(star, h.absoluteVec(new Vec3(12, 3, 2.5)), 1);
            two.run(wood, h.absoluteVec(new Vec3(12, 3, 6.5)), 1);
            fell[0] |= h.relativeVec(wood.position()).y < 2.5;
            check(h, h.relativeVec(star.position()).y > 2.8, "stars should glide over the gap, and are at " + h.relativeVec(star.position()) + " going " + star.getDeltaMovement());
        });
        h.succeedWhen(() -> check(h, along(h, star) > 11 && fell[0], "stars should be across, and wood in it"));
    }

    private static void rain(GameTestHelper h) {
        floor(h);
        // Wherever in the world this is, it is somewhere that it rains.
        net.minecraft.server.commands.FillBiomeCommand.fill(h.getLevel(), h.absolutePos(new BlockPos(0, 0, 0)), h.absolutePos(new BlockPos(17, 12, 8)),
                h.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME).getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS));
        // A test has a lid on.
        for (int x = 0; x < 18; x++) for (int z = 0; z < 9; z++) for (int y = 5; y < 20; y++) h.setBlock(new BlockPos(x, y, z), Blocks.AIR);
        float before = h.getLevel().getRainLevel(1);
        Makeshift night = put(h, 4, 2.5, TWELVE.get(Family.NIGHT), COPPER, Blocks.OAK_PLANKS), wood = put(h, 4, 6.5, Blocks.OAK_PLANKS, COPPER, Blocks.OAK_PLANKS);
        HeadsFeet one = new HeadsFeet(), two = new HeadsFeet();
        int[] t = {0};
        double[] wet = {0};
        each(h, () -> {
            if (++t[0] <= 60) h.getLevel().setRainLevel(1);
            else h.getLevel().setRainLevel(0);
            if (t[0] < 4) return;
            one.run(night, h.absoluteVec(new Vec3(12, 3, 2.5)), 1);
            two.run(wood, h.absoluteVec(new Vec3(12, 3, 6.5)), 1);
            if (t[0] == 60) {
                check(h, HeadsFeet.rainedOn(night), "it should be raining on it");
                wet[0] = along(h, night);
                check(h, wet[0] < 4.05 && along(h, wood) > 8, "night should stand in the rain and wood run");
            }
            if (t[0] == 100) {
                h.getLevel().setRainLevel(before);
                check(h, along(h, night) > wet[0] + 3, "and it should run once it's dry, and is at " + along(h, night));
                h.succeed();
            }
        });
    }

    private static void wide(GameTestHelper h) {
        floor(h);
        Makeshift m = put(h, 4, 4.5, TWELVE.get(Family.DREAM), COPPER, Blocks.OAK_PLANKS);
        m.getRandom().setSeed(7);
        Vec3 from = m.position(), to = from.add(5, 0, 0);
        int wide = 0, many = 400;
        for (int i = 0; i < many; i++) {
            HeadsFeet f = new HeadsFeet();
            f.sets(m);
            f.run(m, to, 1);
            if (Math.abs(m.getDeltaMovement().z) > 0.01) wide++;
        }
        m.setDeltaMovement(Vec3.ZERO);
        check(h, wide > many * 0.18 && wide < many * 0.32, "it should set out wide one time in four, and did " + wide + " of " + many);
        h.succeed();
    }

    /** However it's lost, each gets its head back. */
    private static void back(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 10.5, 4.5);
        List<Family> all = List.copyOf(TWELVE.keySet());
        List<Makeshift> bodies = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            Makeshift m = put(h, i % 2 == 0 ? 5 : 6.6, 0.8 + i * 0.65, TWELVE.get(all.get(i)), COPPER, TWELVE.get(all.get((i + 5) % all.size())));
            m.notes.put(Heads.NOW, p.getUUID());
            bodies.add(m);
        }
        int[] off = new int[all.size()], took = new int[all.size()];
        each(h, () -> {
            for (int i = 0; i < all.size(); i++) {
                Makeshift m = bodies.get(i);
                ThrownHead head = Heads.of(m);
                if (head != null && head.fell != null && off[i] == 0) off[i] = m.tickCount;
                if (off[i] > 0 && took[i] == 0 && !m.headOut()) took[i] = m.tickCount - off[i];
                if (head != null) check(h, head.open() == (all.get(i) == Family.DREAM), "only a head off dream feet should keep its dots open whatever happens");
            }
        });
        h.succeedWhen(() -> {
            for (int i = 0; i < all.size(); i++) check(h, took[i] > 0 && took[i] <= 110, all.get(i) + " should have its head back, and took " + took[i]);
            check(h, h.getEntities(GameParts.HEAD.get()).isEmpty(), "no head should be left lying about");
            leave(p);
        });
    }

    // ---- A fair game ----

    private static final int WIDE = 13, HIGH = 7, COURTS = 4, EACH = 60, AT_ONCE = 6, LONGEST = 40000;
    /** What a player should win, and a little for luck. */
    private static final double LEAST = 0.27, MOST = 0.73;

    public static void court(GameTestHelper h, int y, int wide, Block of) {
        for (int x = -wide; x <= wide; x++) for (int z = -wide; z <= wide; z++) if (x * x + z * z <= wide * wide) h.setBlock(new BlockPos(9 + x, y, 4 + z), of);
    }

    /** Every tick, until it goes wrong: a failed test has one tick more, and what goes wrong in that would hide what did first. */
    public static void each(GameTestHelper h, Runnable all) {
        boolean[] failed = {false};
        h.onEachTick(() -> {
            if (failed[0]) return;
            failed[0] = true;
            all.run();
            failed[0] = false;
        });
    }

    /** What is outside a test's own yard only moves if it is kept awake. */
    public static void awake(GameTestHelper h, boolean on) {
        var at = ChunkPos.containing(h.absolutePos(new BlockPos(9, 0, 4)));
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) h.getLevel().setChunkForced(at.x() + x, at.z() + z, on);
        // A chunk ticks once all round it are there. Waited for now, that takes no ticks of the test's.
        if (on) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) h.getLevel().getChunk(at.x() + x, at.z() + z);
    }

    /** Six of the twelve, as feet under a middling head or as heads over middling feet, against somebody who only looks and clicks. */
    private static void fair(GameTestHelper h, int first, boolean asFeet) {
        List<Family> six = List.copyOf(TWELVE.keySet()).subList(first, first + AT_ONCE);
        List<HeadsBot> all = new ArrayList<>();
        awake(h, true);
        int n = AT_ONCE * COURTS;
        for (int i = 0; i < n; i++) {
            int y = 2 + HIGH * i;
            court(h, y, WIDE, Blocks.STONE);
            Block of = TWELVE.get(six.get(i % AT_ONCE));
            Makeshift m = put(h, 5, 4.5, asFeet ? of : Blocks.OAK_PLANKS, COPPER, asFeet ? Blocks.OAK_PLANKS : of);
            m.setPos(m.getX(), h.absoluteVec(new Vec3(0, y + 1, 0)).y, m.getZ());
            m.born(i, i / AT_ONCE * 3 + i);
            m.getRandom().setSeed(i);
            ServerPlayer p = player(h, 9.5, 4.5);
            p.setPos(p.getX(), m.getY(), p.getZ());
            all.add(new HeadsBot(p, m, i));
        }
        boolean[] over = {false};
        int[] t = {0};
        each(h, () -> {
            if (over[0]) return;
            if (++t[0] == LONGEST) h.fail("every game should have been played: " + all.stream().map(HeadsBot::points).toList());
            for (HeadsBot b : all) {
                if (b.points() >= EACH) continue;
                // The court has an edge, which a yard has not.
                if (!Heads.playing(b.m) && b.m.position().distanceTo(b.p.position()) > 9) {
                    b.m.snapTo(b.p.getX() - 4.5, b.p.getY(), b.p.getZ(), -90, 0);
                    b.m.setDeltaMovement(Vec3.ZERO);
                } else if (!Heads.playing(b.m) && b.m.onGround()) b.m.notes.put(Heads.NOW, b.p.getUUID());
                b.tick();
            }
            for (HeadsBot b : all) if (b.points() < EACH) return;
            over[0] = true;
            List<String> unfair = new ArrayList<>();
            for (int f = 0; f < AT_ONCE; f++) {
                int won = 0, lost = 0, swung = 0, hit = 0, longest = 0;
                for (int i = f; i < n; i += AT_ONCE) {
                    HeadsBot b = all.get(i);
                    var r = Records.of(b.m);
                    won += r.headsWon;
                    lost += r.headsLost;
                    swung += b.swung;
                    hit += b.hit;
                    longest = Math.max(longest, r.longestRally);
                }
                double share = won / (double) (won + lost);
                LOG.info("Heads {} {}: won {} of {} ({}%), {} hits of {} swings, {} hits a point, longest rally {}", asFeet ? "against the feet of" : "with a head of", six.get(f), won, won + lost, Math.round(100 * share), hit, swung, Math.round(10f * hit / (won + lost)) / 10f, longest);
                if (share < LEAST || share > MOST) unfair.add(six.get(f) + " " + share);
            }
            for (int i = 0; i < n; i++) court(h, 2 + HIGH * i, WIDE, Blocks.AIR);
            awake(h, false);
            for (HeadsBot b : all) {
                leave(b.p);
                b.m.discard();
            }
            if (unfair.isEmpty()) h.succeed();
            else h.fail("a player should win between a third and two thirds of the points: " + unfair);
        });
    }
}
