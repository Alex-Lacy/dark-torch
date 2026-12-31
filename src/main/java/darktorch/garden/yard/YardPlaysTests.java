package darktorch.garden.yard;

import static darktorch.garden.yard.YardToysTests.add;
import static darktorch.garden.yard.YardToysTests.after;
import static darktorch.garden.yard.YardToysTests.check;
import static darktorch.garden.yard.YardToysTests.child;
import static darktorch.garden.yard.YardToysTests.each;
import static darktorch.garden.yard.YardToysTests.on;
import static darktorch.garden.yard.YardToysTests.set;
import static darktorch.garden.yard.YardToysTests.then;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import org.jspecify.annotations.Nullable;

/** What a child does with each plaything, each part and each build: {@link Plays}. Registered with {@link YardToysTests}. */
final class YardPlaysTests {
    private YardPlaysTests() {}

    static void register(RegisterGameTestsEvent event) {
        add(event, "draws_what_she_wants_and_goes_to_it", 1200, YardPlaysTests::draws);
        add(event, "draws_nothing_when_its_there", 100, YardPlaysTests::content);
        add(event, "finds_every_plaything", 100, YardPlaysTests::finds);
        add(event, "splashes_in_the_pond", 600, (h, at) -> pond(h, at, 0));
        add(event, "cannonballs_the_pond", 600, (h, at) -> pond(h, at, -3));
        add(event, "climbs_waves_and_jumps", 600, (h, at) -> climbs(h, at, 3));
        add(event, "climbs_five_and_climbs_down", 900, (h, at) -> climbs(h, at, 5));
        add(event, "hides_and_rings", 900, YardPlaysTests::rings);
        add(event, "gives_a_friend_a_flower", 600, YardPlaysTests::flower);
        add(event, "tickles_her_off_the_perch", 900, (h, at) -> tickles(h, at, 0));
        add(event, "tickles_the_heaviest_in_vain", 900, (h, at) -> tickles(h, at, -3));
        add(event, "glides_off_the_slide_and_past_her_mark", 1600, YardPlaysTests::glides);
        add(event, "bucket_makes_the_slide_quick", 1600, YardPlaysTests::bucket);
        add(event, "sails_her_boat_and_meets_it", 900, YardPlaysTests::sails);
        add(event, "called_away_has_her_boat_back", 600, YardPlaysTests::calledAway);
        add(event, "bell_gathers_everybody", 600, YardPlaysTests::gathers);
        add(event, "mask_jumps_out_and_chases", 900, YardPlaysTests::chases);
        add(event, "pot_blooms_and_friends_look", 900, YardPlaysTests::blooms);
        add(event, "scarf_hides_by_day", 600, YardPlaysTests::scarf);
        add(event, "scarf_goes_into_the_dark", 900, YardPlaysTests::night);
        add(event, "snail_races", 900, YardPlaysTests::snail);
        add(event, "lightest_walks_the_fence_and_glides", 1800, YardPlaysTests::lightest);
        add(event, "middle_carries_and_is_carried", 1600, YardPlaysTests::piggyback);
        add(event, "nearly_light_falls_off_the_fence", 600, YardPlaysTests::falls);
        add(event, "a_part_sends_her_to_its_thing", 400, YardPlaysTests::suits);
    }

    // ---- Things to play on ----

    /** Six by three, going east from here, with stone under it. */
    static void water(ServerLevel level, BlockPos at) {
        for (int x = 0; x < 6; x++) for (int z = 0; z < 3; z++) {
            set(level, at, x, -1, z, Blocks.STONE);
            set(level, at, x, 0, z, Blocks.WATER);
        }
    }

    /** Climbing east from after here, with the ground clear west of it. */
    static void stairs(ServerLevel level, BlockPos at) {
        for (int x = 1; x <= 3; x++) for (int y = 1; y <= x; y++) set(level, at, x, y, 0, Blocks.STONE_BRICKS);
    }

    static void column(ServerLevel level, BlockPos at) {
        for (int y = 1; y <= 2; y++) set(level, at, 0, y, 0, Blocks.STONE_BRICKS);
    }

    static void ladder(ServerLevel level, BlockPos at, int high) {
        for (int y = 1; y <= high; y++) {
            set(level, at, 0, y, 0, Blocks.STONE_BRICKS);
            level.setBlock(at.offset(0, y, 1), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH), 3);
        }
    }

    static void bed(ServerLevel level, BlockPos at) {
        for (Block b : List.of(Blocks.POPPY, Blocks.DANDELION, Blocks.CORNFLOWER)) {
            set(level, at, 0, 1, 0, b);
            at = at.east();
        }
    }

    static YardChild with(ServerLevel level, Vec3 at, @Nullable Part part, int gifts) {
        YardChild c = child(level, at, Temperament.KIND);
        if (part != null) c.wear(part.place, part, gifts);
        return c;
    }

    static void goes(GameTestHelper helper, YardChild c, String what) {
        List<Step> steps = Plays.ALL.get(what).choose(c, helper.getLevel());
        check(helper, steps != null, "there should be somewhere for her to " + what);
        check(helper, c.starts(steps, () -> c.addTag("cut")), "she should start");
    }

    /** Everything she's seen doing, and never inside a block or put back home. */
    static Set<Integer> watch(GameTestHelper helper, YardChild c) {
        Set<Integer> acts = new HashSet<>();
        Vec3[] was = {c.position()};
        each(helper, () -> {
            if (c.isRemoved()) return;
            acts.add(c.act());
            check(helper, !c.inside(), "she's inside a block at " + c.position() + " doing " + c.act());
            check(helper, c.position().distanceTo(was[0]) < 1.3, "she jumped from " + was[0] + " to " + c.position() + " doing " + c.act());
            check(helper, !c.entityTags().contains("cut"), "she was stopped at " + c.position() + " doing " + c.act());
            was[0] = c.position();
        });
        return acts;
    }

    static void ends(GameTestHelper helper, Runnable then, YardChild... all) {
        then(helper, () -> helper.getTick() > 8 && java.util.Arrays.stream(all).allMatch(c -> c.playing() == null), () -> {
            then.run();
            for (YardChild c : all) c.discard();
            helper.succeed();
        });
    }

    static <T extends Entity> List<T> all(ServerLevel level, BlockPos at, Class<T> what) {
        return level.getEntitiesOfClass(what, new AABB(at).inflate(22));
    }

    // ---- Tests ----

    private static void draws(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = with(level, on(at, 0, 0, 0), Part.BOAT, 1);
        Set<Integer> acts = watch(helper, c);
        after(helper, 5, () -> {
            c.tries(level, Part.BOAT);
            then(helper, () -> Plays.asked(c) != null && c.act() == Acts.TEACH, () -> {
                Scratch s = Plays.asked(c);
                check(helper, s.of() == Scratch.Of.WATER && acts.contains(Acts.DRAW), "she should have drawn water, not " + s.of());
                check(helper, s.position().distanceTo(c.position()) < 1.7 && s.getY() == at.getY() + 1, "on the ground by her, not at " + s.position());
                water(level, at.offset(3, 0, 5));
                then(helper, () -> !all(level, at, Toy.class).isEmpty(), () -> {
                    check(helper, s.isRemoved() || s.fading(), "it should have gone");
                    c.discard();
                    helper.succeed();
                });
            });
        });
    }

    private static void content(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = with(level, on(at, 0, 0, 0), null, 0);
        check(helper, Plays.wants(c, level, null) == Scratch.Of.STEPS, "with nothing there she'd like steps");
        check(helper, Plays.wants(c, level, Part.HOOP) == Scratch.Of.POSTS && Plays.wants(c, level, Part.FEATHER) == Scratch.Of.PERCH && Plays.wants(c, level, Part.SNAIL) == Scratch.Of.SAND, "and for each part its own");
        set(level, at, 4, 1, 4, Blocks.CHISELED_STONE_BRICKS);
        Things.clear();
        check(helper, Plays.wants(c, level, null) == null && Plays.wants(c, level, Part.FEATHER) == null, "a perch will do for a feather");
        c.discard();
        helper.succeed();
    }

    private static void finds(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        water(level, at.offset(2, 0, 2));
        column(level, at.offset(-4, 0, 0));
        ladder(level, at.offset(-4, 0, 6), 3);
        for (int x = 0; x < 3; x++) for (int z = 0; z < 2; z++) {
                set(level, at, 4 + x, -1, -6 + z, Blocks.STONE);
                set(level, at, 4 + x, 0, -6 + z, Blocks.SAND);
            }
        bed(level, at.offset(-6, 0, -6));
        set(level, at, 0, 1, -8, Blocks.BELL);
        for (int y = 1; y <= 2; y++) set(level, at, 10, y, 0, Blocks.SCAFFOLDING);
        for (int x = 0; x < 4; x++) set(level, at, x - 2, 1, 10, Blocks.OAK_FENCE);
        after(helper, 3, () -> {
            Things t = Things.look(level, on(at, 0, 0, 0));
            check(helper, t.ponds().size() == 1 && t.ponds().getFirst().water().size() == 18 && t.ponds().getFirst().bank().size() == 4, "a pond with four sides, not " + t.ponds());
            check(helper, t.sands().size() == 1, "sand: " + t.sands());
            check(helper, t.hides().stream().anyMatch(h -> h.foot().equals(at.offset(-4, 1, 0))), "a column: " + t.hides());
            check(helper, t.climbs().size() == 2 && t.climbs().stream().allMatch(k -> k.landing() != null), "a ladder and scaffolding: " + t.climbs());
            check(helper, t.bells().size() == 1 && !t.bells().getFirst().beside().isEmpty(), "a bell: " + t.bells());
            check(helper, t.flowers().size() == 1, "a flower bed: " + t.flowers());
            check(helper, t.fences().size() == 1 && t.fences().getFirst().tops().size() == 4, "a row of posts: " + t.fences());
            // Deeper than one, it isn't for children.
            for (int x = 0; x < 6; x++) for (int z = 0; z < 3; z++) set(level, at, 2 + x, -1, 2 + z, Blocks.WATER);
            check(helper, Things.look(level, on(at, 0, 0, 0)).ponds().isEmpty(), "not a deep one");
            helper.succeed();
        });
    }

    private static void pond(GameTestHelper helper, BlockPos at, int lean) {
        ServerLevel level = helper.getLevel();
        water(level, at.offset(2, 0, -1));
        YardChild c = with(level, on(at, -2, 0, 0), null, 0), near = with(level, on(at, 2, 0, 2), null, 0);
        c.leaning(lean);
        Set<Integer> acts = watch(helper, c), hers = watch(helper, near);
        boolean[] wet = {false};
        each(helper, () -> wet[0] |= c.isInWater());
        after(helper, 5, () -> {
            goes(helper, c, lean == -3 ? "cannonball" : "pond");
            ends(helper, () -> {
                check(helper, wet[0] && acts.contains(Acts.SPLASH), "she should have been in");
                check(helper, c.getY() == at.getY() + 1 && Hops.stands(level, c.position()), "and be out, not at " + c.position());
                check(helper, hers.contains(Acts.TUMBLE) == (lean == -3), "whoever's near goes over only for the heaviest: " + hers);
            }, c);
            then(helper, () -> c.isRemoved(), near::discard);
        });
    }

    private static void climbs(GameTestHelper helper, BlockPos at, int high) {
        ServerLevel level = helper.getLevel();
        ladder(level, at, high);
        YardChild c = with(level, on(at, -3, 0, 3), null, 0);
        Set<Integer> acts = watch(helper, c);
        double[] top = {0};
        each(helper, () -> top[0] = Math.max(top[0], c.act() == Acts.WAVE ? c.getY() : 0));
        after(helper, 5, () -> {
            goes(helper, c, "climb");
            ends(helper, () -> {
                check(helper, acts.contains(Acts.WAVE) && top[0] == at.getY() + 1 + high, "she should have waved from the top, not from " + top[0]);
                check(helper, c.getY() == at.getY() + 1, "and be down");
            }, c);
        });
    }

    private static void rings(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        column(level, at.offset(3, 0, 0));
        set(level, at, -4, 1, 0, Blocks.BELL);
        YardChild c = with(level, on(at, 0, 0, 0), null, 0), o = with(level, on(at, 5, 0, 5), null, 0);
        Set<Integer> acts = watch(helper, c);
        after(helper, 5, () -> {
            goes(helper, c, "bell");
            then(helper, () -> o.act() == Acts.CLAP, () -> {
                check(helper, o.distanceTo(c) < 4, "the other should have come, not be at " + o.position());
                then(helper, () -> c.playing() == null, () -> {
                    goes(helper, c, "hide");
                    ends(helper, () -> {
                        check(helper, acts.contains(Acts.PEEK), "she should have peeked round it");
                        o.discard();
                    }, c);
                });
            });
        });
    }

    private static void flower(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        bed(level, at.offset(4, 0, 0));
        YardChild c = with(level, on(at, 0, 0, 0), null, 0), o = with(level, on(at, 0, 0, 5), null, 0);
        after(helper, 5, () -> {
            goes(helper, c, "flowers");
            then(helper, () -> all(level, at, Toy.class).stream().anyMatch(t -> t.position().distanceTo(o.position().add(0, 1.15, 0)) < 0.2), () ->
                    ends(helper, () -> {
                        check(helper, all(level, at, Toy.class).isEmpty(), "and then it's gone");
                        check(helper, level.getBlockState(at.offset(4, 1, 0)).is(Blocks.POPPY) && level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(at).inflate(20)).isEmpty(), "and the bed's as it was");
                        o.discard();
                    }, c));
        });
    }

    private static void tickles(GameTestHelper helper, BlockPos at, int lean) {
        ServerLevel level = helper.getLevel();
        set(level, at, 0, 1, 0, Blocks.CHISELED_STONE_BRICKS);
        YardChild c = with(level, on(at, 4, 0, 1), Part.FEATHER, 1), o = with(level, on(at, -4, 0, 0), null, 0);
        o.leaning(lean);
        Set<Integer> acts = watch(helper, c), hers = watch(helper, o);
        after(helper, 5, () -> {
            goes(helper, c, "tickle");
            ends(helper, () -> {
                check(helper, acts.contains(Acts.TICKLE) && acts.contains(Acts.LAUGH) && hers.contains(Acts.LAUGH), "they should both have laughed");
                check(helper, hers.contains(Acts.TUMBLE) == (lean != -3), "and she should fall off unless she's the heaviest: " + hers);
                check(helper, lean == -3 || o.getY() == at.getY() + 1, "onto the ground, not at " + o.position());
                o.discard();
            }, c);
        });
    }

    /** With a life of her own, since only that counts how often she's been given a thing. */
    private static void glides(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        stairs(level, at);
        net.minecraft.server.level.ServerPlayer p = YardToysTests.player(helper, on(at, 0, 0, 6));
        Lives lives = Lives.of(level.getServer());
        Life l = lives.found(level, on(at, -2, 0, 4), p.getUUID(), true);
        l.temperament = Temperament.KIND;
        for (int i = 0; i < 3; i++) l.given(Part.LEAF_HAT);
        l.lean = 0;
        after(helper, 15, () -> {
            YardChild c = lives.body(l);
            c.dress(l);
            Set<Integer> acts = watch(helper, c);
            c.stops();
            goes(helper, c, "glide");
            then(helper, () -> c.playing() == null, () -> {
                Vec3 first = Plays.mark(c, Part.LEAF_HAT);
                double foot = on(at, -1, 0, 0).x;
                check(helper, first != null && Math.abs(foot - first.x - 2) < 0.3, "she should land two past the foot, not at " + first);
                check(helper, acts.contains(Acts.FEEL), "holding her hat on");
                acts.clear();
                boolean[] before = {false};
                each(helper, () -> before[0] |= c.act() == Acts.DRAW && !acts.contains(Acts.SLIDE));
                for (int i = 0; i < 2; i++) l.given(Part.LEAF_HAT);
                l.lean = 0;
                c.dress(l);
                goes(helper, c, "glide");
                then(helper, () -> c.playing() == null, () -> {
                    Vec3 now = Plays.mark(c, Part.LEAF_HAT);
                    check(helper, before[0], "she should have scratched her old mark, and then gone");
                    check(helper, Math.abs(first.x - now.x - 0.5) < 0.05, "and landed half a block past it for two more gifts, not " + (first.x - now.x));
                    lives.forget(l);
                    YardToysTests.gone(p);
                    helper.succeed();
                });
            });
        });
    }

    private static void bucket(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        stairs(level, at);
        water(level, at.offset(-6, 0, 4));
        YardChild c = with(level, on(at, -3, 0, 2), Part.BUCKET, 1);
        watch(helper, c);
        int[] slid = {0, 0};
        boolean[] second = {false};
        each(helper, () -> slid[second[0] ? 1 : 0] += c.act() == Acts.SLIDE ? 1 : 0);
        after(helper, 5, () -> {
            check(helper, Plays.ALL.get("wet_slide").choose(c, level) == null, "it isn't wet yet");
            goes(helper, c, "tip");
            then(helper, () -> c.playing() == null, () -> {
                check(helper, Plays.wet(level, Things.round(level, c).first().slides().getFirst()), "it should be wet");
                check(helper, slid[0] > 0 && slid[0] < 18, "and quick, not " + slid[0] + " ticks");
                second[0] = true;
                goes(helper, c, "wet_slide");
                then(helper, () -> c.playing() == null, () -> {
                    check(helper, slid[1] > 0 && slid[1] < 18, "for the next as well, not " + slid[1] + " ticks");
                    slid[1] = 0;
                    check(helper, c.play(level, YardChild.Play.SLIDE), "and for anybody who just slides");
                    then(helper, () -> c.playing() == null, () -> {
                        check(helper, slid[1] > 0 && slid[1] < 18, "wet for that too, not " + slid[1] + " ticks");
                        c.discard();
                        helper.succeed();
                    });
                });
            });
        });
    }

    private static void sails(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        water(level, at.offset(2, 0, -1));
        YardChild c = with(level, on(at, -2, 0, 0), Part.BOAT, 1);
        watch(helper, c);
        double[] far = {0};
        Vec3[] from = {null};
        each(helper, () -> all(level, at, Toy.class).forEach(t -> {
            if (from[0] == null) from[0] = t.position();
            far[0] = Math.max(far[0], t.position().distanceTo(from[0]));
            check(helper, level.getFluidState(BlockPos.containing(t.position())).isSource() && !c.wears(Part.BOAT), "it should be on the water and out of her hands");
        }));
        after(helper, 5, () -> {
            goes(helper, c, "sail");
            ends(helper, () -> {
                check(helper, far[0] > 2 && far[0] < 4.1, "it should have gone up to four, not " + far[0]);
                check(helper, c.wears(Part.BOAT) && all(level, at, Toy.class).isEmpty(), "and be in her hands again");
            }, c);
        });
    }

    private static void calledAway(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        water(level, at.offset(2, 0, -1));
        YardChild c = with(level, on(at, -2, 0, 0), Part.BOAT, 2);
        after(helper, 5, () -> {
            goes(helper, c, "sail");
            then(helper, () -> !all(level, at, Toy.class).isEmpty() && !c.airborne(), () -> {
                c.stops();
                after(helper, 45, () -> {
                    check(helper, c.wears(Part.BOAT) && c.size(Part.Place.HANDS) == 2, "she should have it back");
                    c.discard();
                    helper.succeed();
                });
            });
        });
    }

    private static void gathers(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = with(level, on(at, 0, 0, 0), Part.BELL, 1), o = with(level, on(at, 5, 0, 0), null, 0), shy = with(level, on(at, 0, 0, 5), null, 0), far = with(level, on(at, -10, 0, 0), null, 0);
        shy.temperament(Temperament.SHY);
        Set<Integer> hers = watch(helper, shy);
        after(helper, 5, () -> {
            goes(helper, c, "ring");
            boolean[] clapped = {false, false, false};
            each(helper, () -> {
                clapped[0] |= o.act() == Acts.CLAP && o.distanceTo(c) < 3.5;
                clapped[1] |= shy.act() == Acts.CLAP && hers.contains(Acts.PEEK);
                clapped[2] |= far.act() == Acts.CLAP;
            });
            then(helper, () -> clapped[0] && clapped[1], () -> {
                check(helper, !clapped[2], "but not whoever was too far off to hear");
                for (YardChild x : List.of(c, o, shy, far)) x.discard();
                helper.succeed();
            });
        });
    }

    private static void chases(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        column(level, at);
        YardChild c = with(level, on(at, -3, 0, 0), Part.MASK, 1), o = with(level, on(at, 4, 0, 3), null, 0);
        Set<Integer> acts = watch(helper, c), hers = watch(helper, o);
        Vec3 was = o.position();
        after(helper, 5, () -> {
            goes(helper, c, "chase");
            ends(helper, () -> {
                check(helper, acts.contains(Acts.PEEK) && acts.contains(Acts.CHEER) && hers.contains(Acts.HOP), "she should have jumped out, and the other run: " + acts + " " + hers);
                check(helper, o.position().distanceTo(was) > 1, "some way");
                o.discard();
            }, c);
        });
    }

    private static void blooms(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        bed(level, at.offset(3, 0, 0));
        YardChild c = with(level, on(at, 0, 0, 0), Part.POT, 1), o = with(level, on(at, 1, 0, 3), null, 0);
        Set<Integer> hers = watch(helper, o);
        after(helper, 5, () -> {
            goes(helper, c, "bloom");
            then(helper, () -> !all(level, at, Toy.class).isEmpty(), () -> then(helper, () -> all(level, at, Toy.class).isEmpty(), () -> ends(helper, () -> {
                check(helper, hers.contains(Acts.LOOK) && hers.contains(Acts.CLAP), "a friend should have come to look");
                o.discard();
            }, c)));
        });
    }

    private static void scarf(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        column(level, at.offset(3, 0, 0));
        YardChild c = with(level, on(at, 0, 0, 0), Part.SCARF, 1);
        Set<Integer> acts = watch(helper, c);
        after(helper, 5, () -> {
            goes(helper, c, "dark");
            ends(helper, () -> check(helper, acts.contains(Acts.PEEK), "with no dark to go into she hides"), c);
        });
    }

    private static void night(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        level.setBlock(at.offset(8, 1, 0), darktorch.ModBlocks.DARK_TORCH.get().defaultBlockState(), 3);
        YardChild c = with(level, on(at, -2, 0, 0), Part.SCARF, 1), o = with(level, on(at, -2, 0, 4), null, 0);
        Vec3 torch = on(at, 8, 0, 0);
        boolean[] in = {false};
        double[] least = {99};
        each(helper, () -> {
            in[0] |= c.act() == Acts.CHEER && c.position().distanceTo(torch) < 4.1;
            if (o.act() == Acts.PEEK) least[0] = Math.min(least[0], o.position().distanceTo(torch));
        });
        after(helper, 5, () -> {
            List<Step> steps = Plays.dark(c, level, true);
            check(helper, steps != null && c.starts(steps, null), "she should want to");
            ends(helper, () -> {
                check(helper, in[0], "she should have played in the dark of it");
                check(helper, least[0] > 5.9 && least[0] < 8.1, "and one friend waited at the edge, not " + least[0] + " off");
                o.discard();
            }, c);
        });
    }

    private static void snail(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        for (int x = 0; x < 6; x++) for (int z = 0; z < 2; z++) {
                set(level, at, 2 + x, -1, z, Blocks.STONE);
                set(level, at, 2 + x, 0, z, Blocks.SAND);
            }
        YardChild c = with(level, on(at, 0, 0, 0), Part.SNAIL, 1);
        double[] far = {0};
        Vec3[] from = {null};
        each(helper, () -> all(level, at, Toy.class).forEach(t -> {
            if (from[0] == null) from[0] = t.position();
            far[0] = Math.max(far[0], t.position().distanceTo(from[0]));
            check(helper, c.worn(Part.Place.RIDER) == null, "it can't be on her head as well");
        }));
        after(helper, 5, () -> {
            goes(helper, c, "race");
            ends(helper, () -> {
                check(helper, Math.abs(far[0] - 2) < 0.1, "it should have gone two, not " + far[0]);
                check(helper, c.wears(Part.SNAIL) && all(level, at, Toy.class).isEmpty(), "and be back on her head");
            }, c);
        });
    }

    private static void lightest(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        stairs(level, at.offset(4, 0, 0));
        for (int x = 0; x < 5; x++) set(level, at, x - 2, 1, 6, Blocks.OAK_FENCE);
        YardChild c = with(level, on(at, 0, 0, 3), null, 0);
        check(helper, Plays.ALL.get("fence_walk").choose(c, level) == null && Plays.ALL.get("long_glide").choose(c, level) == null, "only the lightest");
        c.leaning(3);
        watch(helper, c);
        int[] up = {0};
        double[] least = {99};
        each(helper, () -> {
            if (Math.abs(c.getY() - at.getY() - 2.5) < 0.01) up[0]++;
            least[0] = Math.min(least[0], c.getX());
        });
        after(helper, 5, () -> {
            goes(helper, c, "fence_walk");
            then(helper, () -> c.playing() == null, () -> {
                check(helper, up[0] > 20 && c.getY() == at.getY() + 1, "along the top and down, not " + up[0] + " at " + c.position());
                goes(helper, c, "long_glide");
                ends(helper, () -> check(helper, least[0] < on(at, -8, 0, 0).x, "she should have gone the length of the yard, not to " + least[0]), c);
            });
        });
    }

    private static void falls(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        for (int x = 0; x < 5; x++) set(level, at, x - 2, 1, 6, Blocks.OAK_FENCE);
        YardChild c = with(level, on(at, 0, 0, 3), null, 0);
        c.leaning(2);
        Set<Integer> acts = watch(helper, c);
        after(helper, 5, () -> {
            check(helper, Plays.ALL.get("fence_walk").choose(c, level) == null, "she can't do it properly");
            goes(helper, c, "tries_fence_walk");
            ends(helper, () -> check(helper, acts.contains(Acts.WOBBLE) && acts.contains(Acts.TUMBLE) && c.getY() == at.getY() + 1, "so she should be off it again"), c);
        });
    }

    private static void piggyback(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = with(level, on(at, 0, 0, 0), null, 0), o = with(level, on(at, 3, 0, 1), null, 0);
        watch(helper, c);
        watch(helper, o);
        boolean[] rode = {false, false};
        each(helper, () -> {
            rode[0] |= o.act() == Plays.RIDE && o.getY() > c.getY() + 0.5 && o.distanceTo(c) < 1.2;
            rode[1] |= c.act() == Plays.RIDE && c.getY() > o.getY() + 0.5;
        });
        after(helper, 5, () -> {
            goes(helper, c, "piggyback");
            then(helper, () -> rode[0] && rode[1] && c.playing() == null && o.playing() == null, () -> {
                check(helper, c.getY() == at.getY() + 1 && o.getY() == at.getY() + 1, "both down again");
                c.discard();
                o.discard();
                helper.succeed();
            });
        });
    }

    private static void suits(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        water(level, at.offset(2, 0, 3));
        YardChild c = with(level, on(at, 0, 0, 0), Part.BOAT, 1);
        after(helper, 5, () -> {
            c.tries(level, Part.BOAT);
            then(helper, () -> !all(level, at, Toy.class).isEmpty(), () -> {
                check(helper, helper.getTick() < 200, "within seconds, not " + helper.getTick() + " ticks");
                c.discard();
                helper.succeed();
            });
        });
    }
}
