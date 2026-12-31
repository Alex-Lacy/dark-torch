package darktorch.garden.yard;

import static darktorch.garden.yard.YardPlaysTests.all;
import static darktorch.garden.yard.YardPlaysTests.goes;
import static darktorch.garden.yard.YardPlaysTests.watch;
import static darktorch.garden.yard.YardPlaysTests.with;
import static darktorch.garden.yard.YardToysTests.add;
import static darktorch.garden.yard.YardToysTests.after;
import static darktorch.garden.yard.YardToysTests.check;
import static darktorch.garden.yard.YardToysTests.each;
import static darktorch.garden.yard.YardToysTests.gone;
import static darktorch.garden.yard.YardToysTests.on;
import static darktorch.garden.yard.YardToysTests.player;
import static darktorch.garden.yard.YardToysTests.set;
import static darktorch.garden.yard.YardToysTests.then;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The parts from the floors, hide and seek, the camps' games at home, and asking anybody over to anything. Registered with {@link YardToysTests}. */
final class YardFloorTests {
    private YardFloorTests() {}

    /** A yard with one of everything in it, two children in the middle, and what the first of them did and the second. */
    private record Park(GameTestHelper helper, ServerLevel level, BlockPos at, YardChild c, YardChild o, Set<Integer> hers, Set<Integer> friends) {
        Vec3 on(double x, double y, double z) {
            return YardToysTests.on(at, x, y, z);
        }

        void is(boolean right, String wrong) {
            check(helper, right, wrong);
        }

        void ends() {
            c.discard();
            o.discard();
            helper.succeed();
        }
    }

    private interface Checks {
        /** Called once she's started, to watch with; what it gives back is asked once she's done. */
        Runnable watches(Park p);
    }

    static void register(RegisterGameTestsEvent event) {
        part(event, "mends", Part.BROKEN_TOY, 0, p -> {
            boolean[] out = {false};
            each(p.helper, () -> out[0] |= toy(p, Part.BROKEN_TOY) != null && !p.c.wears(Part.BROKEN_TOY));
            return () -> p.is(out[0] && p.hers.contains(Poses.KNEAD) && p.c.wears(Part.BROKEN_TOY) && toy(p, Part.BROKEN_TOY) == null, "she should have put it down, mended it and picked it up: " + p.hers);
        });
        part(event, "skims", Part.SKIPPING_STONE, 0, p -> {
            double[] far = {0};
            each(p.helper, () -> {
                Toy t = toy(p, Part.SKIPPING_STONE);
                p.is(t == null || !p.c.wears(Part.SKIPPING_STONE), "it isn't in her mitten and over the water at once");
                if (t != null) far[0] = Math.max(far[0], t.position().distanceTo(p.c.position()));
            });
            return () -> p.is(p.c.wears(Part.SKIPPING_STONE) && p.hers.contains(Poses.SKIM) && far[0] > 3 && far[0] < 5.8, "it should have gone four or so, not " + far[0]);
        });
        part(event, "keeps", Part.RAVEN, 0, p -> {
            double[] off = {0};
            boolean[] kept = {true, false};
            each(p.helper, () -> {
                Toy t = toy(p, Part.RAVEN);
                if (t == null) return;
                off[0] = Math.max(off[0], p.c.position().distanceTo(t.position()));
                kept[1] = true;
                kept[0] &= Floors.kept(p.o, t.position()) && !Floors.kept(p.c, t.position());
            });
            return () -> p.is(kept[0] && kept[1] && off[0] > 2.5 && off[0] < 5.2 && p.c.wears(Part.RAVEN), "it should keep her place while she's four off, not " + off[0]);
        });
        part(event, "lends", Part.GREY_APPLE, -3, p -> {
            boolean[] like = {false};
            each(p.helper, () -> like[0] |= p.o.leaning() == -3);
            return () -> then(p.helper, () -> p.o.playing() == null, () -> after(p.helper, 12, () -> {
                p.is(like[0] && p.o.leaning() == 0, "she should have been like her for a while, and herself again: " + p.o.leaning());
                p.is(p.friends.contains(Acts.SPLASH), "and gone in like a stone meanwhile: " + p.friends);
                p.ends();
            }));
        });
        part(event, "slick", Part.RAIN_HAT, 0, p -> () -> {
            Playthings.Slide s = Plays.things(p.c, p.level).first().slides().getFirst();
            p.is(Math.abs(Plays.lifted(p.level, s) - 1) < 0.01 && Plays.lifted(p.level, s) == 0, "whoever's next goes a block further, once");
        });
        part(event, "leap", Part.FROG, 0, p -> {
            boolean[] wet = {false};
            each(p.helper, () -> wet[0] |= p.c.isInWater());
            return () -> p.is(!wet[0] && Plays.mark(p.c, Part.FROG) != null, "clear over, and not a foot wet");
        });
        part(event, "poses", Part.GILT_CIRCLET, 0, p -> () -> p.is(p.hers.contains(Poses.KING) && p.hers.contains(Poses.STATUE), "she should have posed: " + p.hers));
        part(event, "turns", Part.SKIPPING_VINE, 0, p -> () -> p.is(p.hers.contains(Poses.SKIP) && p.friends.contains(Poses.SKIP) && p.hers.contains(Acts.TUMBLE), "they should both have skipped, and she tripped: " + p.hers + p.friends));
        part(event, "carries_flower", Part.BEE, 0, p -> {
            boolean[] there = {false};
            each(p.helper, () -> there[0] |= all(p.level, p.at, Toy.class).stream().anyMatch(t -> t.what() == Toy.What.FLOWER && t.position().distanceTo(p.o.position().add(0, 1.15, 0)) < 0.2));
            return () -> p.is(there[0] && p.friends.contains(Acts.GLAD) && p.c.wears(Part.BEE), "her friend should have had a flower");
        });
        part(event, "soars", Part.PAPER_HAT, 0, p -> () -> {
            Vec3 mark = Plays.mark(p.c, Part.PAPER_HAT);
            p.is(mark != null && Math.abs(p.on(-9, 0, -6).x - mark.x - 1.5) < 0.3, "she should land one and a half past the foot, not at " + mark);
        });
        part(event, "throws", Part.PAPER_BIRD, 0, p -> {
            double[] far = {0};
            each(p.helper, () -> {
                Toy t = toy(p, Part.PAPER_BIRD);
                if (t != null && t.there()) far[0] = Math.max(far[0], t.position().subtract(p.on(8, 0, 3)).horizontalDistance());
            });
            return () -> p.is(far[0] > 5 && far[0] <= 8.6 && p.hers.contains(Poses.THROW) && p.c.wears(Part.PAPER_BIRD), "thrown from the top it should go eight or nearly, not " + far[0]);
        });
        part(event, "shuts", Part.SHELL_HAT, 3, p -> {
            boolean[] held = {false, true};
            each(p.helper, () -> {
                if (p.o.act() != Acts.BUTT) return;
                held[0] = true;
                held[1] &= p.c.hold() > 6 && p.c.getY() > p.on(0, 0.5, 0).y;
            });
            return () -> p.is(held[0] && held[1] && p.friends.contains(Acts.TUMBLE), "as light as she is, she shouldn't budge: " + p.friends);
        });
        part(event, "bowls", Part.MOON_BALL, 0, p -> {
            return () -> p.is(p.friends.contains(Acts.TUMBLE) && p.c.wears(Part.MOON_BALL) && p.hers.contains(Acts.SLIDE), "whoever's at the foot should be bowled over: " + p.friends);
        });
        part(event, "mud_pie", Part.CLOD, 0, p -> () -> {
            BlockPos pie = BlockPos.betweenClosedStream(p.at.offset(-14, 1, 0), p.at.offset(0, 1, 14)).filter(b -> p.level.getBlockState(b).getBlock() instanceof MudPie).map(BlockPos::immutable).findFirst().orElse(null);
            p.is(pie != null, "there should be a mud pie");
            p.is(Things.look(p.level, p.c.home()).first().perches().stream().anyMatch(x -> x.top().distanceTo(Vec3.atBottomCenterOf(pie)) < 0.8), "that's somewhere to sit");
        });
        part(event, "glints", Part.HAND_MIRROR, 0, p -> () -> {
            if (p.level.isDarkOutside()) return;
            p.is(p.friends.contains(Poses.SNATCH), "somebody should have been after it: " + p.friends);
        });
        for (Part p : List.of(Part.ASH_CAP, Part.SMALL_SERPENT, Part.GLIMMER_BEETLE)) seeks(event, p);
        add(event, "part_catch_sends_a_hoop_back", 900, YardFloorTests::tongs);
        add(event, "a_mended_toy_has_the_fallen_up", 300, YardFloorTests::raises);
        add(event, "without_the_part_she_bounces_off", 600, YardFloorTests::without);
        add(event, "every_part_has_a_trick_and_a_picture", 100, YardFloorTests::whole);
        for (String s : List.of("keter", "chokmah", "binah", "daat", "chesed", "gevurah", "tiferet", "netzach", "hod", "yesod", "malkuth")) add(event, "home_camp_" + s, 2400, (h, at) -> game(h, at, "camp_" + s));
        for (School s : School.values()) add(event, "home_" + s.trick(), 2400, (h, at) -> game(h, at, s.trick()));
        add(event, "home_high_jump", 1200, (h, at) -> game(h, at, CampGames.HIGH_JUMP));
        add(event, "home_swoop", 1200, (h, at) -> game(h, at, CampGames.SWOOP));
        for (String s : List.of("gate", "pond", "climb", "flowers", "hide", "sand")) add(event, "used_" + s + "_brings_a_child", 1200, (h, at) -> called(h, at, s));
        add(event, "jumping_in_from_high_is_watched", 200, YardFloorTests::jumps);
        add(event, "scarf_plays_four_into_the_dark", 900, YardFloorTests::scarf);
        add(event, "costs_as_written", 100, YardFloorTests::costs);
    }

    private static Toy toy(Park p, Part part) {
        return all(p.level, p.at, Toy.class).stream().filter(t -> t.what() == Toy.What.PART && t.part() == part).findFirst().orElse(null);
    }

    static void park(ServerLevel level, BlockPos at) {
        YardPlaysTests.stairs(level, at.offset(-8, 0, -6));
        YardPlaysTests.water(level, at.offset(3, 0, -9));
        for (int x = 0; x < 5; x++) for (int z = 0; z < 4; z++) {
                set(level, at, x - 9, -1, z + 4, Blocks.STONE);
                set(level, at, x - 9, 0, z + 4, Blocks.SAND);
            }
        YardPlaysTests.column(level, at.offset(1, 0, 8));
        YardPlaysTests.ladder(level, at.offset(8, 0, 3), 3);
        YardPlaysTests.bed(level, at.offset(7, 0, -2));
        set(level, at, -4, 1, -1, Blocks.CHISELED_STONE_BRICKS);
        set(level, at, -1, 1, 13, Blocks.OAK_FENCE);
        set(level, at, 2, 1, 13, Blocks.OAK_FENCE);
        Things.clear();
    }

    private static Park park(GameTestHelper helper, BlockPos at, Part part, int lean) {
        ServerLevel level = helper.getLevel();
        park(level, at);
        YardChild c = with(level, on(at, 0, 0, 0), part, 1), o = with(level, part == Part.MOON_BALL ? on(at, -9, 0, -6) : on(at, 4, 0, 1), null, 0);
        c.leaning(lean);
        return new Park(helper, level, at, c, o, watch(helper, c), watch(helper, o));
    }

    private static void part(RegisterGameTestsEvent event, String name, Part part, int lean, Checks checks) {
        add(event, "part_" + name, 1800, (helper, at) -> {
            Park p = park(helper, at, part, lean);
            // She's to be there when it comes.
            if (part == Part.MOON_BALL) p.o.starts(List.of(Steps.doing(Acts.SIT, 1200, null)), null);
            after(helper, 5, () -> {
                // There's no glint to be had at night.
                if (part == Part.HAND_MIRROR && p.level.isDarkOutside()) {
                    p.ends();
                    return;
                }
                check(helper, Floors.TRICKS.get(part).equals(name), "that's what it's for");
                Runnable then = checks.watches(p);
                goes(helper, p.c, name);
                then(helper, () -> p.c.playing() == null, () -> {
                    then.run();
                    check(helper, all(p.level, at, Toy.class).stream().noneMatch(t -> t.what() == Toy.What.PART), "and nothing left lying about");
                    if (!name.equals("lends")) p.ends();
                });
            });
        });
    }

    /** A whole game of it, with whoever has the part hiding, or looking if it's for that. */
    private static void seeks(RegisterGameTestsEvent event, Part part) {
        add(event, "seek_" + part.id(), 2400, (helper, at) -> {
            ServerLevel level = helper.getLevel();
            park(level, at);
            YardPlaysTests.column(level, at.offset(-8, 0, 12));
            YardPlaysTests.column(level, at.offset(9, 0, 9));
            Things.clear();
            boolean looks = part == Part.GLIMMER_BEETLE;
            YardChild c = with(level, on(at, 0, 0, 0), part, 1), o = with(level, on(at, 3, 0, 2), null, 0), last = with(level, on(at, -2, 0, 2), null, 0);
            List<YardChild> all = List.of(c, o, last);
            all.forEach(x -> watch(helper, x));
            boolean[] prints = {false, false};
            each(helper, () -> {
                prints[0] |= all(level, at, Scratch.class).stream().anyMatch(s -> s.of() == Scratch.Of.PRINT);
                prints[1] |= c.getY() > at.getY() + 2.9 && c.act() == Acts.SIT;
            });
            after(helper, 5, () -> {
                YardChild seeker = looks ? c : o;
                HideSeek g = HideSeek.begin(level, seeker, looks ? List.of(o, last) : List.of(c, last));
                check(helper, g != null && g.hiders.size() == 2 && HideSeek.of(c) == g, "two should hide");
                then(helper, () -> HideSeek.of(seeker) == null, () -> {
                    check(helper, g.found.size() == 2, "both found: " + g.found.size());
                    if (part == Part.ASH_CAP) check(helper, prints[0] && g.found.getLast() == c, "she should have left prints, and been last");
                    if (part == Part.SMALL_SERPENT) check(helper, prints[1] && g.found.getLast() == c, "she should have been up on top, and been last: " + prints[1] + " " + g.found.indexOf(c));
                    after(helper, 60, () -> {
                        all.forEach(YardChild::discard);
                        helper.succeed();
                    });
                });
            });
        });
    }

    private static void tongs(GameTestHelper helper, BlockPos at) {
        Park p = park(helper, at, Part.TONGS, 0);
        after(helper, 5, () -> {
            RollingHoop h = RollingHoop.put(p.level, p.on(4, 0, 0), null);
            Vec3 was = new Vec3(-0.2, 0, 0);
            h.rolls(was);
            Floors.sends(p.c, h);
            check(helper, h.roll().speed().x > 0.15, "back the way it came: " + h.roll().speed());
            h.discard();
            // And by herself, at the gate, with one that's sent past.
            goes(helper, p.c, "catch");
            boolean[] sent = {false};
            then(helper, () -> p.c.act() == Acts.AIM && !p.c.airborne(), () -> after(helper, 5, () -> {
                Vec3 from = p.c.position().add(3, 0, 0);
                RollingHoop one = RollingHoop.put(p.level, from, null);
                one.rolls(new Vec3(-0.3, 0, 0));
                each(helper, () -> sent[0] |= one.roll() != null && one.roll().speed().x > 0.05);
                then(helper, () -> p.c.playing() == null, () -> {
                    check(helper, sent[0] && p.hers.contains(Acts.REACH), "she should have caught it and sent it back");
                    one.discard();
                    p.ends();
                });
            }));
        });
    }

    private static void raises(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild down = with(level, on(at, 0, 0, 0), null, 0), far = with(level, on(at, 9, 0, 0), null, 0), c = with(level, on(at, 2, 0, 0), Part.BROKEN_TOY, 1);
        int[] lay = {0, 0};
        each(helper, () -> {
            if (down.act() == Acts.TUMBLE) lay[0]++;
            if (far.act() == Acts.TUMBLE) lay[1]++;
        });
        after(helper, 5, () -> {
            for (YardChild x : List.of(down, far)) x.starts(List.of(Moves.falls(null), Steps.doing(Acts.SIT, 60, null)), null);
            after(helper, 50, () -> {
                check(helper, lay[0] < 16 && lay[1] >= YardChild.TUMBLES - 1, "up at once near it, and not further off: " + lay[0] + ", " + lay[1]);
                for (YardChild x : List.of(down, far, c)) x.discard();
                helper.succeed();
            });
        });
    }

    private static void without(GameTestHelper helper, BlockPos at) {
        Park p = park(helper, at, null, 0);
        after(helper, 5, () -> {
            check(helper, Floors.without(p.c, p.level) == null, "she doesn't know any yet");
            Tricks.learnt(p.level, p.c, "skims");
            List<Step> steps = Floors.without(p.c, p.level);
            check(helper, steps != null && p.c.starts(steps, null), "now she should try it");
            then(helper, () -> p.c.playing() == null, () -> {
                check(helper, p.hers.contains(Poses.SKIM) && p.hers.contains(Acts.TUMBLE) && toy(p, Part.SKIPPING_STONE) == null, "and bounce off: " + p.hers);
                p.ends();
            });
        });
    }

    /** All thirty-two, with somewhere to do it, a name, and something that's there to be done. */
    private static void whole(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild bare = with(level, on(at, 0, 0, 0), null, 0);
        for (Part p : Part.values()) {
            check(helper, Floors.TRICKS.get(p) != null && Floors.TRICKS.get(p).equals(Gifts.trick(p)), p + " has no trick, or two");
            check(helper, p == Part.HOOP || p == Part.HORNS || Plays.ALL.containsKey(Floors.TRICKS.get(p)), Floors.TRICKS.get(p) + " can't be done");
        }
        check(helper, Floors.TRICKS.values().stream().distinct().count() == 32, "each its own");
        // The scarf's and the mask's and so on are only waiting for pictures of a column, a bed and a ladder.
        for (Part p : Part.values()) if (p != Part.BELL) {
            Scratch.Of of = Plays.wants(bare, level, p);
            Vec3 place = Floors.place(bare, level, p);
            check(helper, place == null && (of != null || !Scratch.Of.COLUMN.drawn || !Scratch.Of.FLOWERS.drawn || !Scratch.Of.LADDER.drawn), p + " should have her draw something");
        }
        park(level, at);
        check(helper, Plays.wants(bare, level, Part.BELL) == Scratch.Of.CHILDREN, "there's nobody to ring it for");
        for (Part p : Part.values()) if (p != Part.BELL) check(helper, Plays.wants(bare, level, p) == null && Floors.place(bare, level, p) != null, p + " should have what it wants");
        bare.discard();
        helper.succeed();
    }

    /** Whatever's learned away from home is played at home, and whoever sees it three times knows it. */
    private static void game(GameTestHelper helper, BlockPos at, String trick) {
        Park p = park(helper, at, null, 0);
        YardChild sees = with(p.level, on(at, -1, 0, 2), null, 0);
        after(helper, 5, () -> {
            check(helper, Plays.ALL.get(trick).choose(p.c, p.level) == null, "she doesn't know it yet");
            Tricks.learnt(p.level, p.c, trick);
            List<Step> steps = Plays.ALL.get(trick).choose(p.c, p.level);
            if (steps == null && p.level.isDarkOutside() || steps == null && trick.equals(School.NIGHT.trick())) {
                // One for the daytime, or for the night.
                sees.discard();
                p.ends();
                return;
            }
            check(helper, steps != null && p.c.starts(steps, () -> p.c.addTag("cut")), "there should be room for it here");
            Vec3 was = p.c.position();
            // Longer than she'd sit still for otherwise, so that she's there at the end of it.
            sees.starts(List.of(Steps.doing(Acts.SIT, 2300, null)), null);
            then(helper, () -> p.c.playing() == null, () -> {
                check(helper, p.hers.size() > 2, "she should have done something: " + p.hers);
                int looks = Plays.LOOKS.get(trick);
                check(helper, trick.startsWith("school") || looks == Acts.LOOK || trick.equals("camp_daat") || p.hers.contains(looks) || p.friends.contains(looks), "and it should look like " + looks + ": " + p.hers + p.friends);
                sees.discard();
                p.ends();
            });
        });
    }

    private static void called(GameTestHelper helper, BlockPos at, String what) {
        Park p = park(helper, at, null, 0);
        YardChild far = with(p.level, on(at, 14, 0, -14), null, 0);
        BlockPos on = switch (what) {
            case "gate" -> at.offset(-1, 1, 13);
            case "pond" -> at.offset(4, 0, -8);
            case "climb" -> at.offset(8, 2, 4);
            case "flowers" -> at.offset(8, 1, -2);
            case "hide" -> at.offset(1, 2, 8);
            default -> at.offset(-7, 0, 5);
        };
        after(helper, 5, () -> {
            Things t = Things.look(p.level, p.on(0, 0, 0));
            check(helper, what.equals(Calls.what(p.level, t, on)), "that's a " + what + ", not " + Calls.what(p.level, t, on));
            check(helper, Calls.what(p.level, t, at.offset(5, 0, 10)) == null, "and grass isn't anything");
            check(helper, Calls.asked(p.level, List.of(far, p.c), t, on) && p.c.playing() == YardChild.Play.GAME && far.playing() != YardChild.Play.GAME, "the nearest should come");
            check(helper, Calls.wanted == null, "and it should be forgotten after");
            then(helper, () -> p.c.playing() == null, () -> {
                far.discard();
                p.ends();
            });
        });
    }

    private static void scarf(GameTestHelper helper, BlockPos at) {
        Park p = park(helper, at, Part.SCARF, 0);
        double[] far = {0, 99};
        Vec3 column = p.on(1, 0, 8);
        each(helper, () -> {
            if (p.c.act() == Acts.CHEER) far[0] = Math.max(far[0], p.c.position().distanceTo(column));
            if (p.o.act() == Acts.PEEK) far[1] = Math.min(far[1], p.o.position().distanceTo(column));
        });
        after(helper, 5, () -> {
            List<Step> steps = Plays.dark(p.c, p.level, true);
            check(helper, steps != null && p.c.starts(steps, null), "she should want to");
            then(helper, () -> p.c.playing() == null, () -> {
                check(helper, far[0] > 2.4 && far[0] < 5.6, "about four into it, not " + far[0]);
                check(helper, far[1] < 4, "and a friend by the column to wait, not " + far[1] + " off");
                p.ends();
            });
        });
    }

    private static void jumps(GameTestHelper helper, BlockPos at) {
        Park p = park(helper, at, null, 0);
        ServerPlayer you = player(helper, p.on(0, 0, 0));
        after(helper, 5, () -> {
            for (int i = 0; i < 3; i++) Calls.jumped(p.level, p.c.position().add(1, 0, 0));
            check(helper, p.hers != null && p.c.playing() == YardChild.Play.GAME, "the third time she'll have a go");
            then(helper, () -> Tricks.known(p.level, p.c, CampGames.HIGH_JUMP), () -> {
                check(helper, p.hers.contains(Acts.TUMBLE), "and fall over first");
                gone(you);
                p.ends();
            });
        });
    }

    private static void costs(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = with(level, on(at, 0, 0, 0), null, 0);
        List<String> wrong = new ArrayList<>();
        java.util.function.BiConsumer<Part, Boolean> says = (p, right) -> {
            if (!right) wrong.add(p.id());
        };
        java.util.function.Consumer<Part> wears = p -> {
            for (Part.Place x : Part.Place.values()) c.wear(x, null, 0);
            c.wear(p.place, p, 1);
        };
        for (var e : java.util.Map.of(Part.POT, 60, Part.SNAIL, 80, Part.ASH_CAP, 20, Part.BROKEN_TOY, 60, Part.GLIMMER_BEETLE, 40, Part.FROG, 40, Part.HAND_MIRROR, 40, Part.SHELL_HAT, 60).entrySet()) {
            wears.accept(e.getKey());
            says.accept(e.getKey(), Costs.late(c) == e.getValue() && Joins.first(c, level, on(at, 3, 0, 0)).size() == 1);
        }
        for (var e : java.util.Map.of(Part.STAR_WREATH, 60, Part.RAVEN, 40, Part.RAIN_HAT, 40, Part.BEE, 40, Part.MINERS_CANDLE, 60, Part.SCARF, 40).entrySet()) {
            wears.accept(e.getKey());
            says.accept(e.getKey(), Costs.found(c, true) == e.getValue() && Costs.found(c, false) == (e.getKey() == Part.SCARF ? 0 : e.getValue()));
        }
        for (Part p : List.of(Part.BUCKET, Part.HORNS)) {
            wears.accept(p);
            says.accept(p, Costs.sinks(c) == 40);
        }
        for (Part p : List.of(Part.HOOP, Part.BOAT, Part.TONGS, Part.MOON_BALL)) {
            wears.accept(p);
            says.accept(p, !Costs.climbs(c));
        }
        wears.accept(Part.GREY_APPLE);
        c.leaning(3);
        says.accept(Part.GREY_APPLE, Costs.build(c) == 2);
        check(helper, wrong.isEmpty(), "these cost something else: " + wrong);
        c.discard();
        helper.succeed();
    }
}
