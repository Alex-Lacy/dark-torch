package darktorch.garden.yard;

import static darktorch.garden.yard.YardToysTests.add;
import static darktorch.garden.yard.YardToysTests.after;
import static darktorch.garden.yard.YardToysTests.check;
import static darktorch.garden.yard.YardToysTests.child;
import static darktorch.garden.yard.YardToysTests.each;
import static darktorch.garden.yard.YardToysTests.gone;
import static darktorch.garden.yard.YardToysTests.looks;
import static darktorch.garden.yard.YardToysTests.on;
import static darktorch.garden.yard.YardToysTests.player;
import static darktorch.garden.yard.YardToysTests.set;
import static darktorch.garden.yard.YardToysTests.then;

import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What the children do for the yard: {@link Jobs}. Registered with {@link YardToysTests}. */
final class YardJobsTests {
    private YardJobsTests() {}

    static void register(RegisterGameTestsEvent event) {
        Jobs.forgets = false;
        add(event, "jobs_new_bucket_slops_it_and_goes_back", 1200, YardJobsTests::slops);
        add(event, "jobs_practice_waters_three", 1600, YardJobsTests::practised);
        add(event, "jobs_dirt_by_a_flower_greens_and_nothing_else", 60, YardJobsTests::leaves);
        add(event, "jobs_third_watering_grows_one_that_drops_nothing", 60, YardJobsTests::grows);
        add(event, "jobs_no_more_than_her_share_of_flowers", 60, YardJobsTests::share);
        add(event, "jobs_no_water_and_she_draws_some", 600, YardJobsTests::dry);
        add(event, "jobs_a_cauldron_will_do", 1200, YardJobsTests::cauldron);
        add(event, "jobs_silly_waters_a_friend", 1200, YardJobsTests::silly);
        add(event, "jobs_shy_waters_when_theyve_gone", 1600, YardJobsTests::shy);
        add(event, "jobs_called_off_she_has_her_bucket_back", 600, YardJobsTests::calledOff);
        add(event, "jobs_a_tune_follows_the_blocks", 2400, YardJobsTests::tune);
        add(event, "jobs_one_child_plays_a_row_alone", 2400, YardJobsTests::alone);
        add(event, "jobs_a_band_breaks_up_when_shes_called", 900, YardJobsTests::breaksUp);
        add(event, "jobs_two_at_a_tune_keep_to_their_ends", 1200, YardJobsTests::ends);
        add(event, "jobs_tune_it_and_somebody_plays_it", 1200, YardJobsTests::tuned);
        add(event, "jobs_only_a_plate_thats_offered", 1200, YardJobsTests::plate);
        add(event, "jobs_a_plate_that_does_nothing", 900, YardJobsTests::idlePlate);
        add(event, "jobs_heavy_likes_stone_light_likes_wood", 60, YardJobsTests::kinds);
        add(event, "jobs_bell_at_dusk_and_she_goes_last", 1600, YardJobsTests::dusk);
        add(event, "jobs_stray_toys_go_home", 2400, YardJobsTests::tidies);
        add(event, "jobs_bell_waves_to_a_visitor", 300, YardJobsTests::visitor);
        add(event, "jobs_castle_in_three_and_flat_once_seen", 3000, YardJobsTests::castle);
        add(event, "jobs_castles_only_on_open_sand_and_three", 60, YardJobsTests::sites);
        add(event, "jobs_castles_stand_while_youre_away", 100, YardJobsTests::away);
        add(event, "jobs_a_pot_stands_up", 100, YardJobsTests::pot);
        add(event, "jobs_butts_are_learned_by_watching", 900, YardJobsTests::butts);
        add(event, "jobs_rain_and_a_tap_take_castles_down", 200, YardJobsTests::rain);
        add(event, "jobs_furthest_has_the_mark", 3000, YardJobsTests::mark);
        add(event, "jobs_a_glide_leaves_a_mark_but_not_the_long_one", 1600, YardJobsTests::glides);
        add(event, "jobs_nobody_stands_where_shell_land", 600, YardJobsTests::foot);
        add(event, "jobs_no_bell_and_its_tidied_all_the_same", 2400, (h, at) -> noBell(h, at, true));
        add(event, "jobs_nobody_careful_and_nothings_put_down", 200, (h, at) -> noBell(h, at, false));
        add(event, "jobs_what_she_cant_reach_goes_home_itself", 2400, YardJobsTests::unreached);
        add(event, "jobs_count_as_kinds_of_thing", 60, YardJobsTests::counts);
        add(event, "jobs_never_keep_her_from_a_game", 600, YardJobsTests::asked);
        add(event, "jobs_go_out_of_her_head", 600, YardJobsTests::strays);
        add(event, "jobs_are_remembered", 40, YardJobsTests::kept);
    }

    private static YardChild bucket(ServerLevel level, Vec3 at, Temperament is, int practised) {
        YardChild c = child(level, at, is);
        c.wear(Part.Place.HEAD, Part.BUCKET, 1);
        if (practised > 0) Jobs.of(level).poured.put(Tricks.id(c), practised);
        return c;
    }

    private static void ends(GameTestHelper helper, YardChild... all) {
        for (YardChild c : all) c.discard();
        Jobs jobs = Jobs.of(helper.getLevel());
        // Only this one's: others are going on beside it.
        java.util.function.Predicate<net.minecraft.core.GlobalPos> here = p -> p.pos().closerThan(helper.absolutePos(BlockPos.ZERO), 32);
        jobs.castles.removeIf(h -> here.test(h.on));
        jobs.marks.removeIf(m -> here.test(m.slide()));
        jobs.plates.removeIf(p -> here.test(p.at()));
        jobs.grown.removeIf(here);
        jobs.watered.keySet().removeIf(here);
        helper.succeed();
    }

    private static void goes(GameTestHelper helper, YardChild c, String what) {
        Things.clear();
        Jobs.changed();
        YardPlaysTests.goes(helper, c, what);
    }

    // ---- A ----

    private static void slops(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardPlaysTests.water(level, at.offset(4, 0, -1));
        set(level, at, -4, 1, 0, Blocks.POPPY);
        set(level, at, -4, 0, 1, Blocks.DIRT);
        YardChild c = bucket(level, on(at, 0, 0, 0), Temperament.BOLD, 0);
        int[] fills = {0};
        boolean[] was = {false};
        Set<Integer> acts = new HashSet<>();
        each(helper, () -> {
            if (c.full() && !was[0]) fills[0]++;
            was[0] = c.full();
            acts.add(c.act());
        });
        after(helper, 3, () -> {
            goes(helper, c, "waters");
            then(helper, () -> c.playing() == null, () -> {
                check(helper, !c.entityTags().contains("cut"), "nothing should stop her");
                check(helper, fills[0] == 2, "most of the first goes on the way, so she goes back, not " + fills[0]);
                check(helper, acts.containsAll(List.of(Poses.POUR, Poses.PEER, Acts.WOBBLE)), "tipping it, and looking in: " + acts);
                check(helper, !c.full() && c.wears(Part.BUCKET), "and it's on her head again");
                check(helper, Jobs.of(level).poured.get(Tricks.id(c)) == 2, "she's better at it for that");
                check(helper, Jobs.of(level).poured.get(Tricks.id(c)) == 2 && level.getBlockState(at.offset(-4, 1, 0)).is(Blocks.POPPY), "and nothing's the worse for it");
                ends(helper, c);
            });
        });
    }

    private static void practised(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardPlaysTests.water(level, at.offset(4, 0, -1));
        for (int z = -2; z <= 2; z += 2) {
            set(level, at, -4, 1, z, Blocks.POPPY);
            set(level, at, -3, 0, z, Blocks.DIRT);
        }
        YardChild c = bucket(level, on(at, 0, 0, 0), Temperament.CAREFUL, 20), sees = child(level, on(at, 0, 0, 5), Temperament.KIND);
        int[] fills = {0}, pours = {0}, act = {0};
        boolean[] was = {false};
        each(helper, () -> {
            if (c.full() && !was[0]) fills[0]++;
            was[0] = c.full();
            if (sees.playing() != YardChild.Play.GAME) sees.stops();
        });
        Tricks.of(level.getServer()).watches(Tricks.id(sees), Watering.NAME);
        Tricks.of(level.getServer()).watches(Tricks.id(sees), Watering.NAME);
        int before = Jobs.of(level).poured.get(Tricks.id(c));
        after(helper, 3, () -> {
            goes(helper, c, "waters");
            then(helper, () -> c.playing() == null, () -> {
                check(helper, fills[0] == 1 && Jobs.of(level).poured.get(Tricks.id(c)) == before + 3, "three from one bucket: " + fills[0] + ", " + (Jobs.of(level).poured.get(Tricks.id(c)) - before));
                then(helper, () -> Tricks.known(level, sees, Watering.NAME), () -> ends(helper, c, sees));
            });
        });
    }

    private static void leaves(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = bucket(level, on(at, 0, 0, 0), Temperament.BOLD, 20);
        set(level, at, 2, 1, 0, Blocks.POPPY);
        // By the flower, but not hers to change; and dirt that isn't by one.
        set(level, at, 3, 0, 0, Blocks.DIRT_PATH);
        set(level, at, 1, 0, 0, darktorch.endgame.Endgame.BLASPHEMOUS_SOIL.get());
        set(level, at, 2, 0, 1, Blocks.FARMLAND);
        set(level, at, 2, 0, -1, Blocks.DIRT);
        set(level, at, -5, 0, 0, Blocks.DIRT);
        set(level, at, -5, 1, 3, Blocks.OAK_SAPLING);
        Jobs.changed();
        List<BlockPos> all = Watering.thirsty(c, level);
        check(helper, new HashSet<>(all).equals(Set.of(at.offset(2, 1, 0), at.offset(2, 0, -1))), "only the flower, and the dirt by it: " + all.stream().map(p -> p.subtract(at)).toList());
        for (BlockPos p : all) Watering.waters(level, c, p);
        check(helper, level.getBlockState(at.offset(2, 0, -1)).is(Blocks.GRASS_BLOCK) && level.getBlockState(at.offset(-5, 0, 0)).is(Blocks.DIRT), "that comes up green, and the other doesn't");
        // Where they've drawn, it stays bare.
        set(level, at, 2, 0, -1, Blocks.DIRT);
        Jobs.changed();
        Scratch s = Scratch.put(level, c, Scratch.Of.HOOP, on(at, 2, 0, -1), 0, null, null);
        check(helper, !Watering.thirsty(c, level).contains(at.offset(2, 0, -1)), "not where there's a picture");
        s.discard();
        check(helper, Watering.thirsty(c, level).contains(at.offset(2, 0, -1)), "but as soon as it's gone");
        ends(helper, c);
    }

    private static void grows(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = bucket(level, on(at, 0, 0, 0), Temperament.BOLD, 20);
        set(level, at, 2, 1, 0, Blocks.CORNFLOWER);
        BlockPos p = at.offset(3, 0, 0);
        set(level, at, 1, 0, 0, Blocks.SOUL_SAND);
        set(level, at, 1, 1, 0, Blocks.WITHER_ROSE);
        for (int i = 1; i <= 3; i++) {
            check(helper, level.getBlockState(p.above()).isAir(), "not before the third");
            Jobs.changed();
            Watering.waters(level, c, p);
        }
        check(helper, level.getBlockState(p.above()).is(Blocks.CORNFLOWER), "the third puts up one like those here, not " + level.getBlockState(p.above()));
        level.destroyBlock(p.above(), true);
        check(helper, level.getEntitiesOfClass(ItemEntity.class, new AABB(p).inflate(4)).isEmpty(), "and it drops nothing");
        // Nor when it's washed away, or pushed, or has its ground dug from under it.
        for (int i = 0; i < 3; i++) {
            Jobs.of(level).grown.add(Jobs.at(level, p.above()));
            level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 3);
            level.setBlock(p.above(), Blocks.CORNFLOWER.defaultBlockState(), 3);
            if (i == 0) ((net.minecraft.world.level.material.FlowingFluid) net.minecraft.world.level.material.Fluids.WATER).tick(level, p.above().north(), Blocks.WATER.defaultBlockState(), net.minecraft.world.level.material.Fluids.WATER.defaultFluidState());
            else if (i == 1) {
                level.setBlock(p.above().south(), Blocks.PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.piston.PistonBaseBlock.FACING, Direction.NORTH), 3);
                level.setBlock(p.above().south(2), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
                level.blockEvent(p.above().south(), Blocks.PISTON, 0, Direction.NORTH.get3DDataValue());
                level.getBlockState(p.above().south()).triggerEvent(level, p.above().south(), 0, Direction.NORTH.get3DDataValue());
            } else level.setBlock(p, Blocks.STONE.defaultBlockState(), 3);
            check(helper, !level.getBlockState(p.above()).is(Blocks.CORNFLOWER), "way " + i + " should have had it");
            check(helper, level.getEntitiesOfClass(ItemEntity.class, new AABB(p).inflate(4)).isEmpty(), "it still drops nothing, way " + i);
            for (int z = 1; z <= 2; z++) level.setBlock(p.above().south(z), Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(p.above(), Blocks.AIR.defaultBlockState(), 3);
        }
        for (BlockPos b : BlockPos.betweenClosed(p.above().offset(-9, 0, -9), p.above().offset(9, 0, 9))) if (level.getBlockState(b).is(Blocks.WATER)) level.setBlock(b, Blocks.AIR.defaultBlockState(), 3);
        level.destroyBlock(at.offset(2, 1, 0), true);
        after(helper, 2, () -> {
            List<ItemEntity> yours = level.getEntitiesOfClass(ItemEntity.class, new AABB(p).inflate(4));
            check(helper, yours.size() == 1, "but yours still does: " + yours);
            yours.forEach(ItemEntity::discard);
            ends(helper, c);
        });
    }

    private static void share(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = bucket(level, on(at, 0, 0, 0), Temperament.BOLD, 20);
        set(level, at, 2, 1, 0, Blocks.POPPY);
        Jobs.changed();
        check(helper, Watering.thirsty(c, level).contains(at.offset(3, 0, 0)), "grass by a flower's worth watering");
        for (int i = 0; i < Watering.MOST; i++) Jobs.of(level).grown.add(Jobs.at(level, at.offset(i % 6 - 8, 1, i / 6 - 8)));
        Jobs.changed();
        check(helper, Watering.thirsty(c, level).equals(List.of(at.offset(2, 1, 0))), "till there are as many as there's to be");
        // Nor from what was still in the bucket.
        for (int i = 0; i < Watering.THIRD; i++) Watering.waters(level, c, at.offset(3, 0, 0));
        check(helper, level.getBlockState(at.offset(3, 1, 0)).isAir(), "the next never comes");
        ends(helper, c);
    }

    private static void dry(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 3, 1, 0, Blocks.POPPY);
        YardChild c = bucket(level, on(at, 0, 0, 0), Temperament.BOLD, 20);
        Set<Integer> acts = YardPlaysTests.watch(helper, c);
        after(helper, 3, () -> {
            goes(helper, c, "waters");
            then(helper, () -> c.playing() == null, () -> {
                check(helper, acts.contains(Poses.PEER), "she looks in it");
                check(helper, Plays.asked(c) != null && Plays.asked(c).of() == Scratch.Of.WATER, "and draws a pond");
                ends(helper, c);
            });
        });
    }

    private static void cauldron(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        level.setBlock(at.offset(4, 1, 0), Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 2), 3);
        set(level, at, -4, 1, 0, Blocks.POTTED_POPPY);
        YardChild c = bucket(level, on(at, 0, 0, 0), Temperament.BOLD, 20);
        after(helper, 3, () -> {
            goes(helper, c, "waters");
            then(helper, () -> c.playing() == null, () -> {
                check(helper, Jobs.of(level).poured.get(Tricks.id(c)) == 21, "the pot's had some");
                check(helper, level.getBlockState(at.offset(4, 1, 0)).getValue(LayeredCauldronBlock.LEVEL) == 2, "and it's never used up");
                ends(helper, c);
            });
        });
    }

    private static void silly(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardPlaysTests.water(level, at.offset(4, 0, -1));
        set(level, at, -4, 1, 0, Blocks.POPPY);
        YardChild c = bucket(level, on(at, 0, 0, 0), Temperament.SILLY, 20), o = child(level, on(at, 0, 0, 4), Temperament.KIND);
        Set<Integer> hers = YardPlaysTests.watch(helper, o);
        after(helper, 3, () -> {
            goes(helper, c, "waters");
            then(helper, () -> hers.contains(Acts.SHAKE) && hers.contains(Acts.LAUGH), () -> ends(helper, c, o));
        });
    }

    private static void shy(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardPlaysTests.water(level, at.offset(4, 0, -1));
        set(level, at, -4, 1, 0, Blocks.POTTED_POPPY);
        YardChild c = bucket(level, on(at, 0, 0, 0), Temperament.SHY, 20), o = child(level, on(at, -4, 0, 2), Temperament.BOLD);
        after(helper, 3, () -> {
            o.starts(List.of(Steps.doing(Acts.SIT, 100, null), Steps.goTo(on(at, -4, 0, 9)), Steps.doing(Acts.SIT, 800, null)), null);
            goes(helper, c, "waters");
            after(helper, 80, () -> check(helper, c.act() == Acts.PEEK && !c.full(), "she waits while there's somebody there"));
            then(helper, () -> Jobs.of(level).poured.getOrDefault(Tricks.id(c), 0) == 21, () -> ends(helper, c, o));
        });
    }

    private static void calledOff(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardPlaysTests.water(level, at.offset(4, 0, -1));
        set(level, at, -8, 1, 0, Blocks.POTTED_POPPY);
        YardChild c = bucket(level, on(at, 0, 0, 0), Temperament.BOLD, 20);
        after(helper, 3, () -> {
            goes(helper, c, "waters");
            then(helper, () -> c.full() && c.stops(), () -> after(helper, 2, () -> {
                check(helper, !c.full() && c.wears(Part.BUCKET), "it's only on her head now");
                ends(helper, c);
            }));
        });
    }

    // ---- B ----

    private static void notes(ServerLevel level, BlockPos at, int many) {
        for (int i = 0; i < many; i++) level.setBlock(at.offset(4 + 2 * i, 1, 3), Blocks.NOTE_BLOCK.defaultBlockState().setValue(NoteBlock.NOTE, 3 * i), 3);
    }

    private static void tune(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        notes(level, at, 4);
        List<YardChild> all = new ArrayList<>();
        // The nearest to the row is the last to be made, so that it can't be by who's where.
        for (int i = 0; i < 5; i++) all.add(child(level, on(at, 6 - 2 * i, 0, i % 2 == 0 ? -1 : 0), Temperament.BOLD));
        // A sensor would hear a real one.
        level.setBlock(at.offset(5, 1, 6), Blocks.SCULK_SENSOR.defaultBlockState(), 3);
        after(helper, 3, () -> then(helper, () -> all.stream().noneMatch(YardChild::airborne), () -> {
            if (night(helper, all)) return;
            for (YardChild c : all) c.stops();
            goes(helper, all.getLast(), "tune");
            then(helper, () -> played(all.getLast()).size() >= 8, () -> {
                List<BlockPos> played = List.copyOf(played(all.getLast()));
                Vec3 home = Moves.home(all.getLast());
                for (int i = 0; i < 8; i++) check(helper, played.get(i).equals(at.offset(4 + 2 * (i % 4), 1, 3)), "along the row from the one nearest home, over and over: " + played.stream().map(p -> p.subtract(at)).toList() + " from " + home);
                then(helper, () -> all.stream().allMatch(c -> c.playing() == null || c.playing() != YardChild.Play.GAME), () -> {
                    check(helper, !level.getBlockState(at.offset(4, 1, 3)).getValue(NoteBlock.POWERED), "and nothing's been touched");
                    ends(helper, all.toArray(YardChild[]::new));
                });
            });
        }));
        helper.onEachTick(() -> {
            if (played(all.getLast()).size() == 1) all.stream().filter(c -> c.act() == Poses.STRIKE).skip(1).findAny().ifPresent(c -> check(helper, false, "one at a time"));
        });
    }

    /** The clock goes on from one test to the next. In the dark, or nearly, there's no playing, and that's all that can be told. */
    private static boolean night(GameTestHelper helper, List<YardChild> all) {
        ServerLevel level = helper.getLevel();
        long time = Math.floorMod(level.getOverworldClockTime(), 24000L);
        if (Arrival.day(level) && (time < 9000 || time > 23000)) return false;
        System.out.println("NIGHT " + time);
        if (!Arrival.day(level)) check(helper, Plays.ALL.get("tune").choose(all.getLast(), level) == null, "not at night");
        ends(helper, all.toArray(YardChild[]::new));
        return true;
    }

    /** She who began it goes off to a long game of something else, and nobody's left waiting for her note. */
    private static void breaksUp(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        notes(level, at, 2);
        YardChild c = child(level, on(at, 0, 0, 0), Temperament.BOLD), o = child(level, on(at, 2, 0, 0), Temperament.BOLD);
        after(helper, 3, () -> then(helper, () -> !c.airborne() && !o.airborne(), () -> {
            if (night(helper, List.of(c, o))) return;
            for (YardChild x : List.of(c, o)) x.stops();
            goes(helper, c, "tune");
            then(helper, () -> !played(c).isEmpty() && !c.airborne(), () -> {
                c.starts(List.of(Steps.doing(Acts.SIT, 800, null)), null);
                after(helper, 260, () -> {
                    check(helper, c.act() == Acts.SIT && Tunes.LAST.get(c).played.size() < 4 && o.playing() != YardChild.Play.GAME || o.act() != Acts.IDLE, "she should be at something else by now");
                    ends(helper, c, o);
                });
            });
        }));
    }

    /** With each at her own end, neither has to pass the other, and close together neither has to move at all. */
    private static void ends(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        for (int i = 0; i < 4; i++) set(level, at, 4 + i, 1, 3, Blocks.NOTE_BLOCK);
        YardChild c = child(level, on(at, 0, 0, 0), Temperament.BOLD), o = child(level, on(at, 2, 0, 0), Temperament.BOLD);
        after(helper, 3, () -> then(helper, () -> !c.airborne() && !o.airborne(), () -> {
            if (night(helper, List.of(c, o))) return;
            for (YardChild x : List.of(c, o)) x.stops();
            goes(helper, c, "tune");
            Vec3[] stood = new Vec3[2];
            each(helper, () -> {
                int n = played(c).size();
                if (n < 3 || n >= 8 || c.isRemoved()) return;
                if (stood[0] == null) {
                    stood[0] = c.position();
                    stood[1] = o.position();
                }
                check(helper, c.position().equals(stood[0]) && o.position().equals(stood[1]), "nobody should have to move");
            });
            then(helper, () -> played(c).size() == 8, () -> {
                check(helper, stood[0] != null && stood[0].x < stood[1].x - 1, "one at each end: " + stood[0] + " " + stood[1]);
                ends(helper, c, o);
            });
        }));
    }

    private static void tuned(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 4, 0, 1));
        Life l = Lives.of(level.getServer()).found(level, on(at, 0, 0, 0), p.getUUID(), true);
        BlockPos note = at.offset(4, 1, 3);
        set(level, at, 4, 1, 3, Blocks.NOTE_BLOCK);
        after(helper, 12, () -> {
            YardChild c = Lives.of(level.getServer()).body(l);
            Runnable done = () -> {
                Lives.of(level.getServer()).forget(l);
                gone(p);
                ends(helper);
            };
            check(helper, Playthings.round(level, on(at, 0, 0, 0)).perches().stream().noneMatch(x -> x.top().distanceTo(Vec3.atBottomCenterOf(note.above())) < 0.5), "it isn't for sitting on");
            long time = Math.floorMod(level.getOverworldClockTime(), 24000L);
            c.starts(List.of(Steps.doing(Acts.SIT, 900, null)), null);
            c.stops();
            var hit = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(note), Direction.NORTH, note, false);
            var e = new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock(p, net.minecraft.world.InteractionHand.MAIN_HAND, note, hit);
            Asks.used(e);
            Calls.used(e);
            check(helper, !e.isCanceled(), "you can still tune it");
            Calls.tuned(level);
            check(helper, c.playing() != YardChild.Play.GAME, "she lets you finish");
            if (!Arrival.day(level) || time > 10000 && time < 23500) {
                System.out.println("NIGHT " + time);
                done.run();
                return;
            }
            then(helper, () -> played(c).size() >= 2, done);
        });
    }

    private static List<BlockPos> played(YardChild leads) {
        Tunes t = Tunes.LAST.get(leads);
        return t == null ? List.of() : t.played;
    }

    private static void alone(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        notes(level, at, 3);
        YardChild c = child(level, on(at, 0, 0, 0), Temperament.BOLD);
        after(helper, 3, () -> then(helper, () -> !c.airborne(), () -> {
            if (night(helper, List.of(c))) return;
            c.stops();
            goes(helper, c, "tune");
            then(helper, () -> played(c).size() >= 6, () -> {
                List<BlockPos> played = played(c);
                for (int i = 0; i < 6; i++) check(helper, played.get(i).equals(at.offset(4 + 2 * (i % 3), 1, 3)), "she goes from one to the next: " + played.stream().map(p -> p.subtract(at)).toList());
                ends(helper, c);
            });
        }));
    }

    // ---- C ----

    private static void plate(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 0, 0, -6));
        Lives lives = Lives.of(level.getServer());
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true), m = lives.found(level, on(at, -3, 0, 0), p.getUUID(), true);
        for (Life x : List.of(l, m)) {
            x.temperament = Temperament.BOLD;
            lives.look(x);
        }
        BlockPos on = at.offset(4, 1, 0), lamp = at.offset(4, 0, 4);
        level.setBlock(on, Blocks.STONE_PRESSURE_PLATE.defaultBlockState(), 3);
        for (int z = 1; z <= 3; z++) level.setBlock(at.offset(4, 1, z), Blocks.REDSTONE_WIRE.defaultBlockState(), 3);
        level.setBlock(lamp, Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        level.setBlock(at.offset(4, 1, 4), Blocks.REDSTONE_WIRE.defaultBlockState(), 3);
        after(helper, 12, () -> {
            YardChild c = lives.body(l), o = lives.body(m);
            Jobs.changed();
            check(helper, Plays.ALL.get("plate").choose(c, level) == null, "it's nothing to her till it's offered");
            check(helper, !Plates.presses(c, level, on), "and she couldn't");
            check(helper, !Plates.taps(p, on, true) && Plates.taps(p, on, false) && !Plates.taps(p, on, false), "tapped, it's theirs, and tapped again it still is");
            boolean[] lit = {false};
            Set<Integer> acts = new HashSet<>();
            each(helper, () -> {
                lit[0] |= level.getBlockState(lamp).getValue(RedstoneLampBlock.LIT);
                for (YardChild x : List.of(c, o)) acts.add(x.act());
            });
            then(helper, () -> Plates.offered(level, on) != null && Plates.offered(level, on).state() == 2, () -> {
                check(helper, lit[0] && Plates.offered(level, on).what().equals(Optional.of(lamp)), "she saw the lamp come on: " + Plates.offered(level, on));
                // And again, for whoever comes to see.
                each(helper, () -> {
                    // If the other was busy when she found out, it's as if she never had, till there's somebody to show.
                    if (helper.getTick() % 20 != 0 || acts.contains(Acts.TEACH) || !c.free() || !o.free()) return;
                    Jobs.of(level).plates.replaceAll(x -> x.at().equals(Jobs.at(level, on)) ? new Jobs.Plate(x.at(), 0, Optional.empty()) : x);
                    c.starts(Plays.ALL.get("plate").choose(c, level), null);
                });
                then(helper, () -> acts.contains(Acts.TEACH), () -> then(helper, () -> c.stops() && o.stops(), () -> after(helper, 25, () -> {
                    check(helper, !level.getBlockState(on).getValue(BlockStateProperties.POWERED) || !c.isIgnoringBlockTriggers(), "it comes up again");
                    p.setShiftKeyDown(true);
                    var e = new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock(p, net.minecraft.world.InteractionHand.MAIN_HAND, on, new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(on), Direction.UP, on, false));
                    Plates.tapped(e);
                    check(helper, e.isCanceled() && Plates.offered(level, on) == null && Plays.ALL.get("plate").choose(c, level) == null, "sneaked at and tapped, it isn't");
                    // Any other's left alone, even stood on. That takes a line in YardChild.
                    lives.forget(l);
                    lives.forget(m);
                    gone(p);
                    ends(helper);
                })));
            });
        });
    }

    private static void idlePlate(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        BlockPos on = at.offset(3, 1, 0);
        level.setBlock(on, Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE.defaultBlockState(), 3);
        YardChild c = child(level, on(at, 0, 0, 0), Temperament.BOLD);
        after(helper, 3, () -> {
            Jobs.of(level).plates.add(new Jobs.Plate(Jobs.at(level, on), 0, Optional.empty()));
            goes(helper, c, "plate");
            then(helper, () -> c.playing() == null, () -> {
                check(helper, !c.entityTags().contains("cut") && Plates.offered(level, on).state() == 1, "nothing came of it");
                after(helper, 30, () -> {
                    check(helper, level.getBlockState(on).getValue(BlockStateProperties.POWER) == 0, "and it's up again");
                    ends(helper, c);
                });
            });
        });
    }

    private static void kinds(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = child(level, on(at, 0, 0, 0), Temperament.BOLD);
        List<Block> of = List.of(Blocks.STONE_PRESSURE_PLATE, Blocks.OAK_PRESSURE_PLATE);
        for (int i = 0; i < 2; i++) {
            level.setBlock(at.offset(3, 1, 3 * i), of.get(i).defaultBlockState(), 3);
            Jobs.of(level).plates.add(new Jobs.Plate(Jobs.at(level, at.offset(3, 1, 3 * i)), 2, Optional.empty()));
        }
        for (int lean : new int[] {-3, 3}) {
            c.leaning(lean);
            BlockPos want = at.offset(3, 1, lean < 0 ? 0 : 3);
            for (int i = 0; i < 6; i++) check(helper, want.equals(Plates.picks(c, level)), "one built " + lean + " should pick " + level.getBlockState(want));
        }
        ends(helper, c);
    }

    // ---- D and G ----

    private static void dusk(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = child(level, on(at, 0, 0, 0), Temperament.BOLD);
        c.wear(Part.Place.HANDS, Part.BELL, 1);
        List<YardChild> all = new ArrayList<>(List.of(c));
        for (int i = 1; i <= 2; i++) all.add(child(level, on(at, 3 * i, 0, 0), Temperament.KIND));
        Set<Integer> acts = YardPlaysTests.watch(helper, c);
        after(helper, 3, () -> {
            for (YardChild x : all) x.starts(List.of(Steps.goTo(on(at, all.indexOf(x) * 2 - 2, 0, 7)), Steps.doing(Acts.SIT, 40, null)), null);
            then(helper, () -> all.stream().allMatch(x -> x.act() == Acts.SIT || x.playing() == null), () -> {
                c.stops();
                check(helper, Evening.rings(level, all), "she should ring it");
                then(helper, () -> all.subList(1, 3).stream().allMatch(x -> x.position().distanceTo(Moves.home(x)) < 1.2), () -> {
                    check(helper, acts.contains(Poses.RING), "with all of her");
                    check(helper, c.position().distanceTo(Moves.home(c)) > 3, "and she's last");
                    then(helper, () -> c.position().distanceTo(Moves.home(c)) < 0.5, () -> ends(helper, all.toArray(YardChild[]::new)));
                });
            });
        });
    }

    private static void tidies(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = child(level, on(at, 0, 0, 0), Temperament.BOLD), hoop = child(level, on(at, 4, 0, 0), Temperament.BOLD), boat = child(level, on(at, 8, 0, 0), Temperament.KIND), careful = child(level, on(at, -4, 0, 0), Temperament.CAREFUL);
        c.wear(Part.Place.HANDS, Part.BELL, 1);
        hoop.wear(Part.Place.HANDS, Part.HOOP, 2);
        boat.wear(Part.Place.HANDS, Part.BOAT, 1);
        careful.wear(Part.Place.HANDS, Part.FEATHER, 3);
        // Somebody's dropped something: that's none of hers.
        ItemEntity yours = new ItemEntity(level, at.getX() + 2.5, at.getY() + 1, at.getZ() + 5.5, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_BOAT));
        level.addFreshEntity(yours);
        List<YardChild> all = List.of(c, hoop, boat, careful);
        after(helper, 3, () -> {
            for (YardChild x : all) x.starts(List.of(Steps.goTo(on(at, all.indexOf(x) * 3 - 4, 0, 7)), Steps.doing(Acts.SIT, 60, null)), null);
            then(helper, () -> all.stream().allMatch(x -> x.act() == Acts.SIT), () -> {
                careful.stops();
                c.stops();
                check(helper, Evening.rings(level, all), "she should ring it");
                then(helper, () -> Evening.out() == 2, () -> {
                    check(helper, hoop.worn(Part.Place.HANDS) == null && boat.worn(Part.Place.HANDS) == null && level.getEntitiesOfClass(Toy.class, new AABB(at).inflate(16)).size() == 2, "both are lying about");
                    boolean[] had = {false, false};
                    each(helper, () -> {
                        had[0] |= careful.wears(Part.HOOP) && careful.minds();
                        had[1] |= careful.wears(Part.BOAT) && careful.minds();
                    });
                    then(helper, () -> Evening.out() == 0, () -> after(helper, 60, () -> {
                        check(helper, had[0] && had[1], "she should have carried both");
                        check(helper, hoop.wears(Part.HOOP) && hoop.size(Part.Place.HANDS) == 2 && boat.wears(Part.BOAT), "and they have them back");
                        check(helper, careful.wears(Part.FEATHER) && careful.size(Part.Place.HANDS) == 3 && !careful.minds(), "and she has her own");
                        check(helper, level.getEntitiesOfClass(Toy.class, new AABB(at).inflate(16)).isEmpty() && yours.isAlive(), "and nothing's left but what's yours");
                        yours.discard();
                        ends(helper, c, hoop, boat, careful);
                    }));
                });
            });
        });
    }

    private static void visitor(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer owner = player(helper, on(at, 0, 0, -9)), p = player(helper, on(at, 0, 0, 3));
        Life l = Lives.of(level.getServer()).found(level, on(at, 0, 0, 0), owner.getUUID(), true);
        l.on.put(Part.Place.HANDS, Part.BELL);
        l.gifts.put(Part.BELL, 1);
        after(helper, 12, () -> {
            YardChild c = Lives.of(level.getServer()).body(l);
            c.dress(l);
            Set<Integer> acts = new HashSet<>();
            each(helper, () -> {
                acts.add(c.act());
                if (c.playing() == null) c.faces(p.position(), 180);
            });
            then(helper, () -> acts.contains(Poses.WAVE_LEFT), () -> {
                // Unless it's dusk, and she rang it for that.
                check(helper, !acts.contains(Poses.RING) || !Arrival.day(level), "a wave, and no bell");
                Lives.of(level.getServer()).forget(l);
                gone(p);
                gone(owner);
                ends(helper);
            });
        });
    }

    // ---- E ----

    private static void sand(ServerLevel level, BlockPos at, int x0, int z0) {
        for (int x = 0; x < 4; x++) for (int z = 0; z < 3; z++) {
            set(level, at, x0 + x, -1, z0 + z, Blocks.STONE);
            set(level, at, x0 + x, 0, z0 + z, Blocks.SAND);
        }
    }

    private static void castle(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        sand(level, at, 3, -1);
        ServerPlayer p = player(helper, on(at, 0, 0, -8));
        looks(p, on(at, 0, 0, -20));
        YardChild c = child(level, on(at, 0, 0, 0), Temperament.BOLD), o = child(level, on(at, 0, 0, 3), Temperament.KIND);
        c.leaning(-1);
        o.leaning(2);
        after(helper, 3, () -> {
            // Not off to build one of her own meanwhile.
            o.starts(List.of(Steps.doing(Acts.SIT, 2900, null)), null);
            goes(helper, c, "castle");
            then(helper, () -> c.playing() == null && !c.airborne(), () -> {
                List<Castles.Heap> all = Castles.round(c, level);
                check(helper, all.size() == 1 && all.getFirst().size == 1, "a heap");
                Castles.Heap h = all.getFirst();
                goes(helper, c, "castle");
                then(helper, () -> h.size == 2 && c.playing() == null && !c.airborne(), () -> {
                    goes(helper, o, "castle");
                    then(helper, () -> h.size == 3 && o.playing() == null && !o.airborne(), () -> {
                        Castle body = Castles.shows(level, h);
                        check(helper, body.size() == 3 && body.tone() == 5 && h.by.equals(Tricks.id(o)), "and whoever finished it, it's her flag");
                        after(helper, 40, () -> {
                            check(helper, h.seen < 0, "you haven't seen it yet");
                            Jobs.changed();
                            List<Step> next = Plays.ALL.get("castle").choose(c, level);
                            if (next != null) c.startsSoon(next);
                            then(helper, () -> c.playing() == null && !c.airborne(), () -> {
                                check(helper, Jobs.of(level).castles.contains(h), "it stands till you have");
                                looks(p, h.at());
                                then(helper, () -> h.seen >= 0 && !c.airborne() && o.stops(), () -> {
                                    Set<Integer> acts = YardPlaysTests.watch(helper, o);
                                    c.stops();
                                    Set<Integer> hers = YardPlaysTests.watch(helper, c);
                                    goes(helper, c, "castle");
                                    then(helper, () -> body.isRemoved(), () -> {
                                        check(helper, !Jobs.of(level).castles.contains(h), "down it goes");
                                        then(helper, () -> (acts.contains(Acts.CLAP) || acts.contains(Acts.LAUGH)) && hers.contains(Acts.LAUGH), () -> {
                                            check(helper, hers.containsAll(List.of(Poses.FLOP, Poses.FLOPPED)), "flat out on top of it: " + hers);
                                            check(helper, level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(16)).isEmpty(), "and there's nothing in it");
                                            gone(p);
                                            Castles.round(c, level).forEach(x -> Castles.shows(level, x).discard());
                                            ends(helper, c, o);
                                        });
                                    });
                                });
                            });
                        });
                    });
                });
            });
        });
    }

    private static void sites(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = child(level, on(at, 0, 0, 0), Temperament.BOLD);
        Jobs.changed();
        check(helper, Plays.ALL.get("castle").choose(c, level) == null, "no sand, no castle");
        sand(level, at, 3, -1);
        for (int x = 2; x <= 7; x++) for (int z = -2; z <= 2; z++) set(level, at, x, 5, z, Blocks.STONE);
        Jobs.changed();
        check(helper, Plays.ALL.get("castle").choose(c, level) == null, "nor under a roof");
        for (int x = 2; x <= 7; x++) for (int z = -2; z <= 2; z++) set(level, at, x, 5, z, Blocks.AIR);
        Jobs.changed();
        check(helper, Plays.ALL.get("castle").choose(c, level) != null, "out in the open there is");
        for (int i = 0; i < 3; i++) Jobs.of(level).castles.add(new Castles.Heap(Jobs.at(level, at.offset(-9 + 2 * i, 0, 9)), 3, 3, Tricks.id(c), -1));
        check(helper, Plays.ALL.get("castle").choose(c, level) == null, "but no more than three in a yard");
        ends(helper, c);
    }

    private static void away(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        sand(level, at, 3, -1);
        ServerPlayer p = player(helper, on(at, 0, 0, -6));
        Life l = Lives.of(level.getServer()).found(level, on(at, 0, 0, 0), p.getUUID(), true);
        Castles.Heap h = new Castles.Heap(Jobs.at(level, at.offset(4, 0, 0)), 3, 3, l.id, 5);
        after(helper, 12, () -> {
            check(helper, Castles.up(level, h), "you're here, and it can rain on it");
            p.teleportTo(at.getX() + 26, at.getY() + 1, at.getZ());
            then(helper, () -> !Lives.of(level.getServer()).body(l).awake(), () -> {
                check(helper, !Castles.up(level, h), "and you're not");
                Lives.of(level.getServer()).forget(l);
                gone(p);
                ends(helper);
            });
        });
    }

    private static void pot(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 2, 1, 0, Blocks.POTTED_POPPY);
        YardChild c = bucket(level, on(at, 0, 0, 0), Temperament.BOLD, 20);
        Watering.waters(level, c, at.offset(2, 1, 0));
        double[] high = {0};
        after(helper, 1, () -> {
            Toy t = level.getEntitiesOfClass(Toy.class, new AABB(at.offset(2, 1, 0)).inflate(0.5)).getFirst();
            check(helper, t.kind().is(Blocks.POPPY), "it's the poppy, not " + t.kind());
            each(helper, () -> high[0] = Math.max(high[0], t.getY() - at.getY() - 1));
            then(helper, t::isRemoved, () -> {
                check(helper, high[0] > 0.5 && level.getBlockState(at.offset(2, 1, 0)).is(Blocks.POTTED_POPPY), "up it stands, to " + high[0]);
                ends(helper, c);
            });
        });
    }

    private static void butts(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 3, 1, 0, Blocks.STONE_BRICKS);
        YardChild on = child(level, on(at, 0, 0, 3), Temperament.BOLD), horns = child(level, on(at, 0, 0, 0), Temperament.BOLD), sees = child(level, on(at, 3, 0, 6), Temperament.KIND);
        horns.wear(Part.Place.HEAD, Part.HORNS, 1);
        for (int i = 0; i < 2; i++) Tricks.of(level.getServer()).watches(Tricks.id(sees), "butt");
        Set<Integer> acts = YardPlaysTests.watch(helper, sees);
        each(helper, () -> {
            if (sees.playing() != YardChild.Play.GAME && !sees.airborne()) sees.stops();
            if (Tricks.known(level, sees, "butt") || on.isRemoved()) return;
            // Up she goes, and off she's to come.
            if (on.free() && !on.airborne() && on.getY() < at.getY() + 1.1) on.play(level, YardChild.Play.PERCH);
            if (horns.free() && !horns.airborne() && on.getY() > at.getY() + 1.9 && !on.airborne()) horns.play(level, YardChild.Play.BUTT);
        });
        then(helper, () -> Tricks.known(level, sees, "butt"), () -> {
            check(helper, acts.contains(Acts.BUTT), "she tried it herself first: " + acts);
            ends(helper, on, horns, sees);
        });
    }

    private static void rain(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        sand(level, at, 3, -1);
        YardChild c = child(level, on(at, 0, 0, 0), Temperament.SHY);
        Castles.Heap h = new Castles.Heap(Jobs.at(level, at.offset(4, 0, 0)), 3, 3, Tricks.id(c), 5);
        Jobs.of(level).castles.add(h);
        Castle body = Castles.shows(level, h);
        Castles.rains(level, h, 9999);
        Castles.rains(level, h, 9999);
        check(helper, h.size == 2 && body.size() == 2 && h.seen < 0, "one size for each time it rains, not " + h.size);
        ServerPlayer p = player(helper, on(at, 4, 0, -2));
        body.skipAttackInteraction(p);
        check(helper, body.flat() && Castles.round(c, level).isEmpty(), "a tap has it flat");
        after(helper, 30, () -> {
            check(helper, body.isRemoved(), "and gone");
            // Dug out from under, it goes as well.
            Castles.Heap k = new Castles.Heap(Jobs.at(level, at.offset(5, 0, 0)), 1, 3, Tricks.id(c), -1);
            Jobs.of(level).castles.add(k);
            Castle other = Castles.shows(level, k);
            set(level, at, 5, 0, 0, Blocks.AIR);
            then(helper, () -> other.isRemoved(), () -> {
                check(helper, Castles.round(c, level).isEmpty(), "nothing's kept of it");
                gone(p);
                ends(helper, c);
            });
        });
    }

    // ---- F ----

    private static void mark(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardPlaysTests.stairs(level, at.offset(2, 0, 0));
        YardChild c = child(level, on(at, 1, 0, 3), Temperament.BOLD), o = child(level, on(at, 1, 0, -3), Temperament.BOLD), heavy = child(level, on(at, 1, 0, 6), Temperament.BOLD);
        c.leaning(1);
        o.leaning(3);
        heavy.leaning(-2);
        after(helper, 3, () -> {
            Playthings.Slide s = Playthings.round(level, Moves.home(c)).slides().getFirst();
            for (YardChild x : List.of(c, o)) x.starts(List.of(Steps.doing(Acts.SIT, 2900, null)), null);
            check(helper, heavy.play(level, YardChild.Play.SLIDE), "there should be a slide");
            then(helper, () -> heavy.playing() == null, () -> {
                check(helper, Marks.best(level, s) == null, "she only slid");
                check(helper, c.play(level, YardChild.Play.SLIDE), "she should go");
                then(helper, () -> Marks.best(level, s) != null, () -> {
                    Marks.Best first = Marks.best(level, s);
                    check(helper, first.by().equals(Tricks.id(c)) && first.tone() == 4 && first.far() > 0.3, "the mark's hers: " + first);
                    then(helper, () -> !c.airborne() && c.playing() == null, () -> {
                        c.starts(List.of(Steps.goTo(on(at, 1, 0, 5)), Steps.doing(Acts.SIT, 900, null)), null);
                        after(helper, 60, () -> {
                            then(helper, () -> o.play(level, YardChild.Play.SLIDE), () -> then(helper, () -> Marks.best(level, s) != first, () -> {
                                Marks.Best next = Marks.best(level, s);
                                check(helper, next.by().equals(Tricks.id(o)) && next.far() > first.far() + 0.5, "she's past it: " + next);
                                check(helper, level.getEntitiesOfClass(Mark.class, new AABB(at).inflate(16)).stream().filter(m -> !m.isRemoved()).count() == 1, "one to a slide");
                                YardPlaysTests.stairs(level, at.offset(2, 0, 0));
                                for (int x = 3; x <= 5; x++) for (int y = 1; y <= 3; y++) set(level, at, x, y, 0, Blocks.AIR);
                                then(helper, () -> Marks.best(level, s) == null, () -> ends(helper, c, o, heavy));
                            }));
                        });
                    });
                });
            });
        });
    }

    private static void glides(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardPlaysTests.stairs(level, at.offset(2, 0, 0));
        YardChild c = child(level, on(at, 1, 0, 3), Temperament.BOLD);
        c.leaning(3);
        after(helper, 3, () -> {
            Playthings.Slide s = Playthings.round(level, Moves.home(c)).slides().getFirst();
            double[] least = {99};
            each(helper, () -> least[0] = Math.min(least[0], c.getX()));
            then(helper, c::stops, () -> {
                goes(helper, c, "long_glide");
                then(helper, () -> c.playing() == null, () -> after(helper, 5, () -> {
                    check(helper, least[0] < s.foot().x - 6 && Marks.best(level, s) == null, "that's a thing of its own: " + least[0]);
                    c.wear(Part.Place.HEAD, Part.LEAF_HAT, 1);
                    then(helper, c::stops, () -> {
                        goes(helper, c, "glide");
                        then(helper, () -> Marks.best(level, s) != null, () -> {
                            Marks.Best b = Marks.best(level, s);
                            check(helper, b.far() > 1.5 && b.far() < 6 && Math.abs(b.at().y - s.foot().y) < 0.1, "on the ground where she came down: " + b);
                            ends(helper, c);
                        });
                    });
                }));
            });
        });
    }

    /** The heaviest has slid, and stands where the light one would come down. */
    private static void foot(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardPlaysTests.stairs(level, at.offset(2, 0, 0));
        YardChild c = child(level, on(at, 1, 0, 3), Temperament.BOLD), heavy = child(level, on(at, 1, 0, 0), Temperament.BOLD);
        c.leaning(1);
        heavy.leaning(-3);
        after(helper, 3, () -> {
            Playthings.Slide s = Playthings.round(level, Moves.home(c)).slides().getFirst();
            heavy.stops();
            check(helper, heavy.position().distanceTo(s.foot()) < 0.1 && c.play(level, YardChild.Play.SLIDE), "one at the foot, and one on her way up");
            each(helper, () -> check(helper, c.act() != Acts.SLIDE && c.act() != Acts.GLAD || c.position().distanceTo(heavy.position()) > 0.3, "never both in one place"));
            each(helper, () -> check(helper, c.act() != Acts.SLIDE || heavy.position().distanceTo(s.foot()) > 0.9, "she should have made way"));
            then(helper, () -> Marks.best(level, s) != null, () -> {
                ends(helper, c, heavy);
            });
        });
    }

    private static void noBell(GameTestHelper helper, BlockPos at, boolean anybody) {
        ServerLevel level = helper.getLevel();
        YardChild hoop = child(level, on(at, 4, 0, 0), Temperament.BOLD), careful = child(level, on(at, -4, 0, 0), anybody ? Temperament.CAREFUL : Temperament.KIND);
        hoop.wear(Part.Place.HANDS, Part.HOOP, 1);
        after(helper, 3, () -> {
            hoop.starts(List.of(Steps.goTo(on(at, 0, 0, 7)), Steps.doing(Acts.SIT, 60, null)), null);
            then(helper, () -> hoop.act() == Acts.SIT && careful.stops(), () -> {
                check(helper, !Evening.rings(level, List.of(hoop, careful)), "there's no bell");
                check(helper, Evening.leaves(level, List.of(hoop, careful)) == anybody && (hoop.worn(Part.Place.HANDS) == null) == anybody, "it's put down if somebody will see to it, and only then");
                if (!anybody) {
                    ends(helper, hoop, careful);
                    return;
                }
                check(helper, hoop.act() == Acts.SIT, "and nobody's sent home");
                boolean[] had = {false};
                each(helper, () -> had[0] |= careful.minds());
                then(helper, () -> hoop.wears(Part.HOOP), () -> {
                    check(helper, had[0], "she carried it");
                    ends(helper, hoop, careful);
                });
            });
        });
    }

    private static void unreached(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild boat = child(level, on(at, 6, 0, 0), Temperament.BOLD), careful = child(level, on(at, -4, 0, 0), Temperament.CAREFUL);
        boat.wear(Part.Place.HANDS, Part.BOAT, 2);
        after(helper, 3, () -> {
            boat.starts(List.of(Steps.goTo(on(at, 4, 0, 5)), Steps.doing(Acts.SIT, 900, null)), null);
            then(helper, () -> boat.act() == Acts.SIT, () -> {
                // Walled in, with her boat.
                for (int x = 1; x <= 7; x++) for (int z = 2; z <= 8; z++) if (x == 1 || x == 7 || z == 2 || z == 8) for (int y = 1; y <= 3; y++) set(level, at, x, y, z, Blocks.STONE);
                careful.stops();
                check(helper, Evening.leaves(level, List.of(boat, careful)) && boat.worn(Part.Place.HANDS) == null, "she puts it down");
                boolean[] had = {false};
                each(helper, () -> had[0] |= careful.minds());
                then(helper, () -> boat.wears(Part.BOAT), () -> {
                    check(helper, !had[0] && boat.size(Part.Place.HANDS) == 2 && level.getEntitiesOfClass(Toy.class, new AABB(at).inflate(16)).isEmpty(), "it's hers again, and nobody carried it");
                    for (int x = 1; x <= 7; x++) for (int z = 2; z <= 8; z++) for (int y = 1; y <= 3; y++) set(level, at, x, y, z, Blocks.AIR);
                    ends(helper, boat, careful);
                });
            });
        });
    }

    private static void counts(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 0, 0, -6));
        Lives lives = Lives.of(level.getServer());
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        BlockPos plate = at.offset(4, 1, 0);
        level.setBlock(plate, Blocks.OAK_PRESSURE_PLATE.defaultBlockState(), 3);
        set(level, at, 4, 1, 4, Blocks.NOTE_BLOCK);
        set(level, at, 4, 2, 4, Blocks.COBBLESTONE_WALL);
        Jobs.changed();
        check(helper, Arrival.kinds(level, on(at, 0, 0, 0)).stream().noneMatch(k -> k == Arrival.Kind.NOTE || k == Arrival.Kind.PLATE), "neither's anything yet: " + Arrival.kinds(level, on(at, 0, 0, 0)));
        set(level, at, 4, 2, 4, Blocks.AIR);
        check(helper, Plates.taps(p, plate, false), "it's in your yard");
        Jobs.changed();
        check(helper, Arrival.kinds(level, on(at, 0, 0, 0)).containsAll(List.of(Arrival.Kind.NOTE, Arrival.Kind.PLATE)), "both count: " + Arrival.kinds(level, on(at, 0, 0, 0)));
        l.done.add("tune");
        l.done.add("plate");
        check(helper, Slate.Totals.ALL.get(2) == 11 && Slate.count(p).yours().get(2) == 2, "and on the slate");
        lives.forget(l);
        gone(p);
        ends(helper);
    }

    // ---- All of them ----

    private static void asked(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        sand(level, at, 3, -1);
        set(level, at, -4, 1, 0, Blocks.POTTED_POPPY);
        YardPlaysTests.water(level, at.offset(-6, 0, 5));
        YardChild c = child(level, on(at, 0, 0, 0), Temperament.BOLD), o = bucket(level, on(at, 0, 0, 3), Temperament.BOLD, 20);
        after(helper, 3, () -> {
            goes(helper, c, "castle");
            after(helper, 30, () -> {
                check(helper, Jobs.on(c) && Jobs.asked(c), "she's only at a job");
                check(helper, Plays.ALL.get("waters").choose(o, level) == null, "and one at a time's the show");
                o.starts(List.of(Steps.doing(Acts.SIT, 400, null)), null);
                check(helper, !Jobs.asked(o), "a game's another matter");
                check(helper, Calls.asked(level, List.of(c), Things.look(level, Moves.home(c)), at.offset(-6, 0, 5)), "asked to the pond, she drops it and comes");
                then(helper, () -> c.act() == Acts.SPLASH, () -> ends(helper, c, o));
            });
        });
    }

    private static void strays(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardPlaysTests.water(level, at.offset(4, 0, -1));
        set(level, at, -8, 1, 0, Blocks.POTTED_POPPY);
        YardChild c = bucket(level, on(at, 0, 0, 0), Temperament.BOLD, 20), o = child(level, on(at, 2, 0, 3), Temperament.KIND);
        after(helper, 3, () -> {
            o.starts(List.of(Steps.goTo(on(at, 2, 0, 3))), null);
            goes(helper, c, "waters");
            then(helper, () -> c.full() && !c.airborne() && o.free(), () -> {
                Jobs.strays(c, level, 1);
                check(helper, c.full() && o.playing() == YardChild.Play.GAME, "she stops for a friend, and has her bucket yet");
                then(helper, () -> c.act() == Acts.WAVE && o.act() == Acts.WAVE, () -> then(helper, () -> c.act() != Acts.WAVE && !c.airborne(), () -> {
                    check(helper, c.full() && Jobs.on(c), "and then she goes on");
                    Jobs.strays(c, level, 0);
                    then(helper, () -> c.act() == Acts.SIT, () -> then(helper, () -> !c.full(), () -> {
                        check(helper, c.wears(Part.BUCKET) && Jobs.of(level).poured.get(Tricks.id(c)) == 20, "or it's gone out of her head, and nobody's the worse for it");
                        ends(helper, c, o);
                    }));
                }));
            });
        });
    }

    private static void kept(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Jobs j = new Jobs();
        java.util.UUID id = java.util.UUID.randomUUID();
        j.poured.put(id, 7);
        j.watered.put(Jobs.at(level, at), 2);
        j.grown.add(Jobs.at(level, at.above()));
        j.plates.add(new Jobs.Plate(Jobs.at(level, at), 2, Optional.of(at.east())));
        j.castles.add(new Castles.Heap(Jobs.at(level, at), 2, 4, id, 99));
        j.marks.add(new Marks.Best(Jobs.at(level, at), Direction.WEST, on(at, 0, 0, 0), 1.25, 6, id));
        var json = Jobs.CODEC.encodeStart(JsonOps.INSTANCE, j).getOrThrow();
        Jobs k = Jobs.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
        check(helper, k.poured.equals(j.poured) && k.watered.equals(j.watered) && k.grown.equals(j.grown) && k.plates.equals(j.plates) && k.marks.equals(j.marks), "all of it's kept");
        Castles.Heap h = k.castles.getFirst();
        check(helper, h.size == 2 && h.tone == 4 && h.by.equals(id) && h.seen == 99, "castles too");
        helper.succeed();
    }
}
