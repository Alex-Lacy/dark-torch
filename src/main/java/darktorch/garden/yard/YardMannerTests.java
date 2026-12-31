package darktorch.garden.yard;

import static darktorch.garden.yard.LivesTests.ends;
import static darktorch.garden.yard.LivesTests.lives;
import static darktorch.garden.yard.LivesTests.player;
import static darktorch.garden.yard.YardTests.after;
import static darktorch.garden.yard.YardTests.check;
import static darktorch.garden.yard.YardTests.each;
import static darktorch.garden.yard.YardTests.on;
import static darktorch.garden.yard.YardTests.set;
import static darktorch.garden.yard.YardTests.then;

import java.util.List;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What stops her in a game and what she does about it, how she comes to things, and what the slate's third switch puts a stop to. */
final class YardMannerTests {
    private YardMannerTests() {}

    static void register(RegisterGameTestsEvent event) {
        YardTests.add(event, "blocked_in_a_game_she_goes_round", 400, (h, at) -> blocked(h, at, false));
        YardTests.add(event, "blocked_in_a_game_with_no_way_she_goes_home", 500, (h, at) -> blocked(h, at, true));
        YardTests.add(event, "a_big_pond_is_a_pond", 60, YardMannerTests::pond);
        YardTests.add(event, "a_silly_child_falls_over_before_a_climb", 600, (h, at) -> climbs(h, at, Temperament.SILLY, Acts.TUMBLE));
        YardTests.add(event, "a_careful_child_lines_up_before_a_climb", 600, (h, at) -> climbs(h, at, Temperament.CAREFUL, Acts.AIM));
        YardTests.add(event, "a_kind_child_lets_another_climb_first", 900, YardMannerTests::lets);
        YardTests.add(event, "a_silly_child_falls_over_where_you_asked_her", 600, YardMannerTests::asked);
        YardTests.add(event, "no_statues_for_whoever_wants_nobody_moving", 60, YardMannerTests::still);
        YardTests.add(event, "a_kind_child_pats_whoever_is_out", 1200, YardMannerTests::out);
        YardTests.add(event, "practised_horns_send_her_further", 60, YardMannerTests::horns);
        YardTests.add(event, "a_pat_doesnt_cut_her_face", 100, YardMannerTests::pat);
        YardTests.add(event, "the_rest_follow_the_first_plinth_when_nobodys_looking", 300, YardMannerTests::follow);
        YardTests.add(event, "the_slate_counts_the_mirror", 60, YardMannerTests::mirror);
        YardTests.add(event, "she_looks_about_her_on_a_job", 600, YardMannerTests::job);
    }

    private static void blocked(GameTestHelper helper, BlockPos at, boolean shut) {
        ServerLevel level = helper.getLevel();
        YardChild c = Yard.child(level, on(at, -6, 0, 0), 0, true, null);
        Vec3 to = on(at, 6, 0, 0);
        boolean[] looked = {false}, there = {false};
        after(helper, 3, () -> {
            c.starts(List.of(Steps.goTo(to), Steps.doing(Acts.CLAP, 20, null)), null);
            then(helper, () -> c.position().distanceTo(on(at, -6, 0, 0)) > 1.5, () -> {
                // Up it goes in front of her: a wall, or one all round where she's bound.
                if (shut) {
                    for (int x = 5; x <= 7; x++) for (int z = -1; z <= 1; z++) for (int y = 1; y <= 4; y++) if (x != 6 || z != 0 || y == 4) set(level, at, x, y, z, Blocks.STONE);
                } else for (int z = -2; z <= 2; z++) for (int y = 1; y <= 4; y++) set(level, at, 2, y, z, Blocks.STONE);
                each(helper, () -> {
                    looked[0] |= c.act() == Acts.LOOK;
                    there[0] |= c.act() == Acts.CLAP;
                });
                then(helper, () -> c.playing() == null, () -> {
                    check(helper, looked[0], "she should look at what's in her way");
                    check(helper, there[0] != shut, shut ? "she can't have got there" : "she should get there all the same, not to " + c.position());
                    if (shut) check(helper, c.position().distanceTo(c.home()) < 0.6, "home, not at " + c.position());
                    c.discard();
                    helper.succeed();
                });
            });
        });
    }

    private static void pond(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        for (int x = -6; x < 6; x++) for (int z = -6; z < 6; z++) {
            set(level, at, x, -1, z, Blocks.STONE);
            set(level, at, x, 0, z, Blocks.WATER);
        }
        after(helper, 2, () -> {
            List<Things.Pond> all = Things.look(level, on(at, 8, 0, 0)).ponds();
            check(helper, all.size() == 1 && all.getFirst().water().contains(at.offset(5, 0, 0)) && !all.getFirst().bank().isEmpty(), "one pond, and the near side of it: " + all);
            helper.succeed();
        });
    }

    private static void climbs(GameTestHelper helper, BlockPos at, Temperament is, int shows) {
        ServerLevel level = helper.getLevel();
        YardPlaysTests.ladder(level, at.offset(3, 0, 0), 3);
        YardChild c = YardToysTests.child(level, on(at, -3, 0, 0), is);
        double[] when = {-1};
        boolean[] up = {false};
        after(helper, 3, () -> {
            YardPlaysTests.goes(helper, c, "climb");
            each(helper, () -> {
                if (c.act() == shows && !up[0]) when[0] = c.position().distanceTo(on(at, 3, 0, 0));
                up[0] |= c.getY() > at.getY() + 3;
            });
            then(helper, () -> up[0], () -> {
                check(helper, when[0] >= 0 && when[0] < 2.5, "in her own way, at the foot of it, not " + when[0] + " off");
                c.discard();
                helper.succeed();
            });
        });
    }

    private static void lets(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardPlaysTests.ladder(level, at.offset(3, 0, 0), 3);
        YardChild c = YardToysTests.child(level, on(at, -3, 0, 0), Temperament.KIND), o = YardToysTests.child(level, on(at, -3, 0, 3), Temperament.BOLD);
        boolean[] up = {false, false};
        after(helper, 3, () -> {
            o.stops();
            YardPlaysTests.goes(helper, c, "climb");
            each(helper, () -> {
                up[1] |= o.getY() > at.getY() + 3;
                if (c.getY() > at.getY() + 3 && !up[0]) {
                    up[0] = true;
                    check(helper, up[1], "after the other");
                }
            });
            then(helper, () -> up[0], () -> {
                c.discard();
                o.discard();
                helper.succeed();
            });
        });
    }

    private static void asked(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardPlaysTests.ladder(level, at.offset(5, 0, 0), 3);
        YardChild c = YardToysTests.child(level, on(at, -6, 0, 0), Temperament.SILLY);
        after(helper, 3, () -> {
            c.stops();
            BlockPos rung = BlockPos.betweenClosedStream(at.offset(3, 1, -2), at.offset(7, 2, 2)).filter(p -> level.getBlockState(p).is(Blocks.LADDER)).findFirst().orElseThrow().immutable();
            check(helper, Calls.asked(level, List.of(c), Things.look(level, c.home()), rung), "she should come");
            then(helper, () -> c.act() == Acts.TUMBLE, () -> {
                check(helper, c.position().distanceTo(Vec3.atBottomCenterOf(rung)) < 3, "over there, not at " + c.position());
                c.discard();
                helper.succeed();
            });
        });
    }

    private static void still(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 0, 1, -4, Blocks.OAK_FENCE);
        ServerPlayer p = player(helper, on(at, 0, 0, 8));
        Lives lives = lives(helper);
        Life[] l = new Life[3];
        for (int i = 0; i < 3; i++) l[i] = lives.found(level, on(at, i * 2 - 2, 0, 0), p.getUUID(), true);
        after(helper, 3, () -> {
            for (Life x : l) lives.body(x).stops();
            check(helper, Statues.choose(lives.body(l[0]), level) != null, "they'd play it");
            Keeper.of(p).sets(true).to(p);
            check(helper, Statues.choose(lives.body(l[0]), level) == null, "but not for whoever wants nobody moving");
            lives.forget(l[1]);
            lives.forget(l[2]);
            ends(helper, l[0], p);
        });
    }

    private static void out(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 0, 1, -7, Blocks.OAK_FENCE);
        YardChild k = YardToysTests.child(level, on(at, 1, 0, 6), Temperament.KIND), o = YardToysTests.child(level, on(at, -1, 0, 6), Temperament.CAREFUL);
        ServerPlayer p = player(helper, on(at, 0, 0, -6));
        p.lookAt(EntityAnchorArgument.Anchor.EYES, on(at, 0, 1, -9));
        after(helper, 5, () -> {
            Statues s = Statues.start(p);
            check(helper, s != null && s.kids.size() == 2, "both should play");
            boolean[] patted = {false};
            each(helper, () -> {
                // She's out as soon as it's on.
                if (s.on()) for (Statues.Kid x : s.kids) if (x.child == o && !x.out && !o.airborne()) x.caught = true;
                patted[0] |= k.act() == Acts.PAT && k.distanceTo(o) < 2;
            });
            then(helper, () -> s.end() != null, () -> {
                check(helper, patted[0], "she should be patted on the way");
                check(helper, s.end() == Statues.End.THEY_WON, "and they still get there, not " + s.end());
                k.discard();
                o.discard();
                YardToysTests.gone(p);
                helper.succeed();
            });
        });
    }

    private static void horns(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 0, 1, 0, Blocks.STONE);
        after(helper, 2, () -> {
            Playthings.Perch p = Playthings.round(level, on(at, 3, 0, 0)).perches().getFirst();
            Vec3 from = on(at, 1, 0, 0);
            Vec3 plain = p.off(level, from).at()[p.off(level, from).ticks()], best = p.off(level, from, 4).at()[p.off(level, from, 4).ticks()];
            check(helper, Math.abs(plain.x - on(at, -2, 0, 0).x) < 0.01, "two off, not to " + plain);
            check(helper, best.x < plain.x - 0.9, "and further with practice, not to " + best);
            helper.succeed();
        });
    }

    private static void pat(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 0, 0, 2));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        after(helper, 5, () -> {
            YardChild c = lives.body(l);
            c.stops();
            int was = l.done().size();
            c.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND, Vec3.ZERO);
            then(helper, () -> c.act() == Acts.GLAD, () -> {
                check(helper, l.done().size() == was, "glad of it, and that's all: " + l.done());
                ends(helper, l, p);
            });
        });
    }

    private static void follow(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 0, 0, 0));
        Lives lives = lives(helper);
        Life first = lives.found(level, on(at, 0, 0, 5), p.getUUID(), true), far = lives.found(level, on(at, 6, 0, 0), p.getUUID(), true);
        BlockPos was = far.home.pos();
        p.lookAt(EntityAnchorArgument.Anchor.EYES, on(at, 6, 0.5, 0));
        Carry.lift(lives, p, first, true);
        check(helper, Carry.down(p, on(at, 0, 0, 3)), "she's moved");
        check(helper, far.home.pos().equals(was), "the other stays while she's looked at");
        after(helper, 40, () -> {
            check(helper, far.home.pos().equals(was), "and stays");
            p.lookAt(EntityAnchorArgument.Anchor.EYES, on(at, -9, 0.5, 0));
            then(helper, () -> !far.home.pos().equals(was), () -> {
                check(helper, far.home.pos().equals(was.offset(0, 0, -2)) && level.getBlockState(far.home.pos()).is(Yard.PLINTH.get()) && !level.getBlockState(was).is(Yard.PLINTH.get()), "as far from it as before, not at " + far.home.pos());
                lives.forget(far);
                ends(helper, first, p);
            });
        });
    }

    private static void mirror(GameTestHelper helper, BlockPos at) {
        ServerPlayer p = player(helper, on(at, 0, 0, 0));
        FieldDays all = FieldDays.of(helper.getLevel().getServer());
        all.set(p.getUUID(), new FieldDays.Sheet(7, true, List.of(), 5));
        check(helper, Slate.count(p).yours().getLast() == 7, "seven schools");
        all.won(p.getUUID(), null, List.of(), 5);
        check(helper, Slate.count(p).yours().getLast() == 8 && Slate.Totals.ALL.getLast() == 8, "and a mirror");
        all.set(p.getUUID(), FieldDays.Sheet.NEW);
        YardToysTests.gone(p);
        helper.succeed();
    }

    private static void job(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = Yard.child(level, on(at, -8, 0, 0), 0, true, null);
        int[] looked = {0};
        boolean[] job = {true};
        each(helper, () -> looked[0] += c.act() == Acts.LOOK ? 1 : 0);
        after(helper, 3, () -> {
            c.starts(Jobs.job(List.of(Steps.doing(Acts.IDLE, 5, null), Steps.goTo(on(at, 8, 0, 0)))), null);
            then(helper, () -> c.playing() == null, () -> {
                check(helper, job[0] && looked[0] > 0, "she should look about on her way");
                looked[0] = 0;
                c.starts(List.of(Steps.goTo(on(at, -8, 0, 0))), null);
                then(helper, () -> c.playing() == null, () -> {
                    check(helper, looked[0] == 0, "but not in a game");
                    c.discard();
                    helper.succeed();
                });
            });
        });
    }
}
