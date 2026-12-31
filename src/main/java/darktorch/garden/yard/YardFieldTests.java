package darktorch.garden.yard;

import static darktorch.garden.yard.YardToysTests.add;
import static darktorch.garden.yard.YardToysTests.after;
import static darktorch.garden.yard.YardToysTests.check;
import static darktorch.garden.yard.YardToysTests.child;
import static darktorch.garden.yard.YardToysTests.each;
import static darktorch.garden.yard.YardToysTests.gate;
import static darktorch.garden.yard.YardToysTests.gone;
import static darktorch.garden.yard.YardToysTests.on;
import static darktorch.garden.yard.YardToysTests.player;
import static darktorch.garden.yard.YardToysTests.set;
import static darktorch.garden.yard.YardToysTests.then;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/** Field Day, the guest of honour, teaching, temperaments and how many may play at once. Registered with {@link YardToysTests}. */
final class YardFieldTests {
    private YardFieldTests() {}

    static void register(RegisterGameTestsEvent event) {
        add(event, "day_same_team_same_result", 12000, YardFieldTests::same);
        add(event, "day_won_flies_the_pennant", 6000, YardFieldTests::wins);
        add(event, "day_carried_children_are_in_it", 1200, YardFieldTests::carried);
        add(event, "day_begins_with_a_planted_pennant", 200, YardFieldTests::pennant);
        add(event, "day_a_won_pennant_brings_its_school_back", 200, YardFieldTests::back);
        add(event, "day_a_player_holds_two_events_and_not_three", 1200, YardFieldTests::two);
        add(event, "day_two_children_do_if_one_is_a_player", 1200, YardFieldTests::pair);
        add(event, "day_locks_what_they_wear", 1200, YardFieldTests::locked);
        add(event, "day_draws_what_is_missing", 600, YardFieldTests::missing);
        add(event, "day_hoop_is_yours_to_play", 6000, YardFieldTests::hoop);
        add(event, "day_hoop_can_be_won", 9000, YardFieldTests::rallies);
        add(event, "day_every_event_can_be_done", 6000, YardFieldTests::every);
        add(event, "day_mirror_copies_the_last_winners", 1200, YardFieldTests::mirror);
        add(event, "day_scores_as_written", 100, YardFieldTests::scores);
        add(event, "day_schools_wear_their_own", 3000, YardFieldTests::dressed);
        add(event, "day_summit_makes_friends_who_drop_in", 9000, YardFieldTests::summit);
        add(event, "best_rally_is_round_her_plinth", 200, YardFieldTests::bands);
        add(event, "kind_fetches_the_hoop", 1200, YardFieldTests::fetches);
        add(event, "guest_has_whoever_is_rolling_a_hoop", 600, YardFieldTests::rolling);
        add(event, "a_rider_is_let_down_when_her_friends_called", 600, YardFieldTests::rides);
        add(event, "guest_is_copied_and_sends_them_off", 1200, YardFieldTests::guest);
        add(event, "a_part_trick_is_learned_by_watching", 600, YardFieldTests::teaches);
        add(event, "each_joins_in_her_own_way", 600, YardFieldTests::joins);
        add(event, "kind_pats_whoever_fell", 400, YardFieldTests::pats);
        add(event, "no_more_than_five_move", 1600, (h, at) -> caps(h, at, 9));
        add(event, "no_more_than_sixteen_play", 1200, (h, at) -> caps(h, at, 19));
    }

    private static void pennant(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        var made = level.recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, net.minecraft.world.item.crafting.CraftingInput.of(2, 1, List.of(new ItemStack(Items.STICK), new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("red_wool"))))), level);
        check(helper, made.isPresent() && made.get().id().identifier().getPath().equals("garden_yard_pennant"), "a stick and wool should make one");
        Yards y = yard(helper, at, 0);
        y.pennant.discard();
        y.p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        ItemStack held = new ItemStack(YardToys.PENNANT_ITEM.get());
        y.p.setItemInHand(InteractionHand.MAIN_HAND, held);
        after(helper, 5, () -> {
            BlockPos floor = at.offset(0, 0, 4);
            held.useOn(new net.minecraft.world.item.context.UseOnContext(y.p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor), Direction.UP, floor, false)));
            check(helper, y.day() != null && y.day().school == School.HILL && held.isEmpty(), "planted, it should bring the first school");
            Pennant up = y.day().pennant;
            y.p.attack(up);
            check(helper, up.isRemoved() && y.day() == null, "pulled up, they go home");
            y.ends(helper);
        });
    }

    /** Each cloth, from both sides, square on and aslant, whichever way the pole was put up. */
    private static void back(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 0);
        FieldDays all = FieldDays.of(helper.getLevel().getServer());
        after(helper, 5, () -> {
            y.pennant.shows();
            check(helper, y.pennant.getBoundingBox().getXsize() < 0.5, "with nothing won there's only the pole to hit");
            all.set(y.p.getUUID(), new FieldDays.Sheet(5, true, List.of(), 4));
            y.pennant.shows();
            for (int turn = 0; turn < 4; turn++) {
                y.pennant.setYRot(turn * 90);
                Vec3 out = new Vec3(Math.round(Math.cos(Math.toRadians(turn * 90))), 0, Math.round(Math.sin(Math.toRadians(turn * 90)))), through = new Vec3(-out.z, 0, out.x);
                for (int i = 0; i < 8; i++) for (double[] from : new double[][] {{0, 2.5}, {0, -2.5}, {1.6, 1.8}, {-1.6, -1.8}}) {
                    Vec3 to = y.pennant.position().add(out.scale(i == 7 ? 0 : (i % 2 == 0 ? 1 : -1) * 0.33)).add(0, i == 7 ? 1.3 : Pennant.FIRST - Pennant.DOWN * (i / 2) - Pennant.HIGH / 2, 0);
                    Vec3 eye = y.pennant.position().add(out.scale(from[0])).add(through.scale(from[1])).add(0, 1.62, 0);
                    Vec3 hit = y.pennant.getBoundingBox().clip(eye, eye.add(to.subtract(eye).scale(1.5))).orElse(null);
                    check(helper, hit != null, "cloth " + i + " can't be hit from there, turned " + turn);
                    check(helper, y.pennant.aimed(eye, hit) == (i < 5 ? School.of(i) : null), "that's " + i + ", not " + y.pennant.aimed(eye, hit) + ", turned " + turn + " from " + from[0] + " " + from[1]);
                }
            }
            y.pennant.setYRot(0);
            y.p.snapTo(y.pennant.position().add(0, 0, -2.5));
            Vec3 night = new Vec3(0.33, Pennant.FIRST - Pennant.DOWN - Pennant.HIGH / 2, 0), hit = y.pennant.getBoundingBox().clip(y.p.getEyePosition(), y.pennant.position().add(night)).orElseThrow();
            y.p.interactOn(y.pennant, InteractionHand.MAIN_HAND, hit.subtract(y.pennant.position()));
            check(helper, y.day() != null && y.day().school == School.NIGHT, "theirs should bring the Night school");
            y.day().off();
            all.won(y.p.getUUID(), School.NIGHT, List.of(), 6);
            check(helper, all.sheet(y.p.getUUID()).won() == 5, "beaten again it moves nothing on");
            y.p.interactOn(y.pennant, InteractionHand.MAIN_HAND, new Vec3(0, 0.2, -0.1));
            check(helper, y.day() != null && y.day().school == School.PAPER, "and the pole itself whoever's next");
            y.ends(helper);
        });
    }

    /** As good as signed. */
    private static void signs(FieldDay d, Life l) {
        d.is(l.id, new FieldDays.Raised(Map.of(), "", List.of(), true, true));
    }

    private static void two(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 0);
        Lives lives = Lives.of(helper.getLevel().getServer());
        after(helper, 5, () -> {
            FieldDay d = FieldDay.begins(y.p, y.pennant, null, false);
            check(helper, d != null, "they should come");
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, () -> {
                FieldDay.Event theirs = d.events.getFirst(), slide = d.events.stream().filter(e -> e.kind() == FieldDay.Kind.SLIDE && !e.theirs()).findFirst().orElseThrow(), climb = d.events.stream().filter(e -> e.kind() == FieldDay.Kind.CLIMB).findFirst().orElseThrow();
                Life one = y.all.get(0), other = y.all.get(1), plain = y.all.get(2);
                signs(d, one);
                signs(d, other);
                carries(helper, y, d, 0, slide, () -> {
                    check(helper, Carry.lift(lives, y.p, one, false), "she should come up");
                    after(helper, 3, () -> {
                        check(helper, one.id.equals(d.team.get(slide)), "she's still in for the slide while she's carried to another");
                        check(helper, Carry.down(y.p, climb.by().getFirst()), "down she goes");
                        after(helper, 2, () -> {
                            check(helper, one.id.equals(d.team.get(slide)) && java.util.Collections.frequency(d.team.values(), one.id) == 2, "she should be in both: " + d.team);
                            check(helper, d.puts(theirs, one.id) && d.team.size() == 2 && !d.team.containsKey(slide), "never three: whichever was first makes way, not " + d.team);
                            check(helper, d.phase() == FieldDay.Phase.CHOOSES, "two events aren't a team");
                            FieldDay.Event her = d.team.keySet().stream().filter(e -> !e.theirs()).findFirst().orElseThrow();
                            check(helper, d.puts(slide, plain.id) && d.phase() == FieldDay.Phase.PLAYS && FieldDay.dressed(y.p.getUUID()), "a third makes one of two children, and then nobody changes");
                            signs(d, one);
                            check(helper, d.score(her, one.id) == FieldDay.score(her.kind(), d.kid(one.id), null, School.HILL.trick()) + 2 && d.score(theirs, one.id) == FieldDay.score(theirs.kind(), d.kid(one.id), School.HILL.suits, School.HILL.trick()), "and she does better in her second");
                            y.day().off();
                            FieldDay again = FieldDay.begins(y.p, y.pennant, null, false);
                            then(helper, () -> again.phase() == FieldDay.Phase.CHOOSES, () -> {
                                signs(again, one);
                                signs(again, other);
                                FieldDay.Event t = again.events.getFirst();
                                List<FieldDay.Event> rest = again.events.stream().filter(e -> !e.theirs()).toList();
                                again.puts(rest.get(0), plain.id);
                                again.puts(rest.get(1), plain.id);
                                check(helper, again.team.size() == 1 && plain.id.equals(again.team.get(rest.get(1))), "anybody else is in one: " + again.team);
                                again.puts(rest.get(0), one.id);
                                check(helper, !again.puts(rest.get(2), one.id) && one.id.equals(again.team.get(rest.get(0))), "one has to be in theirs, and she keeps what she had: " + again.team);
                                // Two who might be in two: only one of them is.
                                again.team.clear();
                                again.puts(rest.get(0), one.id);
                                again.puts(rest.get(1), one.id);
                                again.team.remove(rest.get(1));
                                again.team.put(t, one.id);
                                again.team.put(rest.get(1), other.id);
                                check(helper, again.puts(rest.get(2), other.id) && java.util.Collections.frequency(again.team.values(), other.id) == 1, "only one such child: " + again.team);
                                y.ends(helper);
                            });
                        });
                    });
                });
            });
        });
    }

    private static void pair(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 0);
        Life one = y.all.get(0), other = y.all.get(1);
        after(helper, 5, () -> {
            Lives.of(helper.getLevel().getServer()).forget(y.all.get(2));
            check(helper, FieldDay.begins(y.p, y.pennant, null, false) == null, "two plain children aren't enough");
            one.raised.stage = Raising.Stage.SIGNED;
            one.raised.calling = Raising.Tally.GAMES;
            one.raised.adds(Raising.Tally.AIR, Raising.RANKS[4]);
            one.raised.above.add(new Raising.Mark(other.id, Raising.Tally.GAMES, Temperament.KIND, 0, java.util.Optional.of(Part.SCARF)));
            FieldDays.Raised r = FieldDays.Kid.of(one).raised();
            check(helper, r.twice() && r.further() && r.rank("air") == 5 && r.rank("water") == 0 && r.handed().equals(List.of(Part.SCARF)), "what she is comes from how she was raised: " + r);
            FieldDay d = FieldDay.begins(y.p, y.pennant, null, false);
            check(helper, d != null, "with a player they are");
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, () -> {
                check(helper, d.picks() && java.util.Collections.frequency(d.team.values(), one.id) == 2 && d.team.containsValue(other.id), "she's in two and her friend's in one: " + d.team);
                y.ends(helper);
            });
        });
    }

    /** A yard with a gate, a slide and a climb, and three children who live in it. */
    record Yards(ServerPlayer p, List<Life> all, Pennant pennant) {
        void ends(GameTestHelper helper) {
            FieldDay d = FieldDay.of(p.getUUID());
            if (d != null) d.off();
            pennant.discard();
            all.forEach(l -> Lives.of(helper.getLevel().getServer()).forget(l));
            gone(p);
            helper.succeed();
        }

        FieldDay day() {
            return FieldDay.of(p.getUUID());
        }
    }

    static Yards yard(GameTestHelper helper, BlockPos at, int lean) {
        ServerLevel level = helper.getLevel();
        gate(level, at.offset(0, 0, 9));
        for (int x = 1; x <= 3; x++) for (int y = 1; y <= x; y++) set(level, at, x - 10, y, -6, Blocks.STONE_BRICKS);
        for (int y = 1; y <= 3; y++) {
            set(level, at, 8, y, -5, Blocks.STONE_BRICKS);
            level.setBlock(at.offset(8, y, -4), Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.SOUTH), 3);
        }
        ServerPlayer p = player(helper, on(at, 0, 0, -2));
        Lives lives = Lives.of(level.getServer());
        List<Life> all = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Life l = lives.found(level, on(at, i * 2 - 2, 0, 0), p.getUUID(), true);
            l.lean = lean;
            l.temperament = Temperament.KIND;
            l.gifts.put(Part.LEAF_HAT, 3);
            l.on.put(Part.Place.HEAD, Part.LEAF_HAT);
            lives.look(l);
            all.add(l);
        }
        return new Yards(p, all, Pennant.put(level, p, on(at, 0, 0, 4)));
    }

    /** Through a whole day, with that many rings got at the hoop. */
    static void day(GameTestHelper helper, Yards y, School school, int rings, java.util.function.Consumer<FieldDay> then) {
        FieldDay d = FieldDay.begins(y.p, y.pennant, school, false);
        check(helper, d != null, "they should come");
        boolean[] done = {false};
        then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, () -> check(helper, d.picks(), "three should do"));
        each(helper, () -> {
            if (done[0]) return;
            for (YardChild c : d.visitors) check(helper, c.isRemoved() || !c.inside(), "a visitor's in a block");
            d.rallied(rings);
            if (d.phase() != FieldDay.Phase.LEAVES) return;
            done[0] = true;
            then.accept(d);
        });
    }

    private static String told(FieldDay d) {
        return d.results.stream().map(r -> r.event().kind() + " " + r.child() + " " + r.ours() + ":" + r.theirs() + " " + r.won()).toList().toString();
    }

    private static void same(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 0);
        after(helper, 5, () -> day(helper, y, School.POND, 2, d -> {
            String first = told(d);
            check(helper, d.results.size() == 4, "there should be four events, not " + first);
            check(helper, !d.won(), "they shouldn't have won: " + first);
            check(helper, FieldDays.of(helper.getLevel().getServer()).sheet(y.p.getUUID()).won() == 0, "and nothing's won");
            for (FieldDay.Result r : d.results) if (!r.won() && r.child() != null) check(helper, Lives.of(helper.getLevel().getServer()).get(r.child()).tricks().contains("school_pond"), "whoever lost should know how it's done");
            then(helper, () -> y.day() == null, () -> {
                // They've learned it, which counts. Without that it's all just as it was.
                y.all.forEach(l -> l.tricks.clear());
                after(helper, 40, () -> day(helper, y, School.POND, 2, again -> {
                    check(helper, told(again).equals(first), "the same three should do the same again: " + first + " but " + told(again));
                    y.ends(helper);
                }));
            });
        }));
    }

    private static void wins(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 3);
        Set<Integer> theirs = new HashSet<>(), ours = new HashSet<>();
        each(helper, () -> {
            if (y.day() == null || y.day().phase() != FieldDay.Phase.PLAYS) return;
            y.day().visitors.forEach(c -> theirs.add(c.act()));
            y.all.forEach(l -> ours.add(Lives.of(helper.getLevel().getServer()).body(l).act()));
        });
        after(helper, 5, () -> day(helper, y, School.HILL, 4, d -> {
            check(helper, d.won(), "they should have won: " + told(d));
            check(helper, theirs.contains(Acts.SLIDE) && ours.contains(Acts.SLIDE), "and both have gone down the slide: " + theirs + ", " + ours);
            FieldDays.Sheet s = FieldDays.of(helper.getLevel().getServer()).sheet(y.p.getUUID());
            check(helper, s.won() == 1 && y.pennant.won() == 1, "one pennant on the pole, not " + y.pennant.won());
            check(helper, s.best().size() == 3 && s.best().stream().allMatch(k -> k.lean() == 3), "and who won it is remembered");
            then(helper, () -> y.day() == null, () -> {
                check(helper, d.visitors.stream().allMatch(YardChild::isRemoved), "they should have gone home");
                FieldDay next = FieldDay.begins(y.p, y.pennant, null, false);
                check(helper, next != null && next.school == School.POND, "and the next school's next");
                y.ends(helper);
            });
        }));
    }

    private static void carried(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 0);
        Lives lives = Lives.of(helper.getLevel().getServer());
        after(helper, 5, () -> {
            FieldDay d = FieldDay.begins(y.p, y.pennant, null, false);
            check(helper, d != null, "they should come");
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, () -> {
                FieldDay.Event slide = d.events.stream().filter(e -> e.kind() == FieldDay.Kind.SLIDE && !e.theirs()).findFirst().orElseThrow();
                carries(helper, y, d, 0, slide, () -> {
                    check(helper, y.all.get(0).id.equals(d.team.get(slide)), "she should be in for the slide");
                    // Lifted again she's out of it.
                    check(helper, Carry.lift(lives, y.p, y.all.get(0), false), "she should come up");
                    after(helper, 2, () -> {
                        check(helper, d.team.isEmpty(), "and be out of it");
                        FieldDay.Event theirs = d.events.getFirst();
                        check(helper, theirs.theirs(), "the first should be theirs");
                        check(helper, Carry.down(y.p, theirs.by().getFirst()), "down she goes");
                        after(helper, 2, () -> {
                            check(helper, d.team.containsKey(theirs), "she should be in for theirs");
                            carries(helper, y, d, 1, slide, () -> carries(helper, y, d, 2, d.events.stream().filter(e -> e.kind() == FieldDay.Kind.CLIMB).findFirst().orElseThrow(), () -> {
                                check(helper, d.phase() == FieldDay.Phase.PLAYS && d.team.size() == 3, "and with three they begin");
                                y.ends(helper);
                            }));
                        });
                    });
                });
            });
        });
    }

    private static void carries(GameTestHelper helper, Yards y, FieldDay d, int n, FieldDay.Event to, Runnable then) {
        check(helper, Carry.lift(Lives.of(helper.getLevel().getServer()), y.p, y.all.get(n), false), "she should be lifted");
        after(helper, 2, () -> {
            check(helper, Carry.down(y.p, to.by().getFirst()), "she should get down by " + to.kind());
            after(helper, 2, then);
        });
    }

    private static void locked(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 0);
        ServerLevel level = helper.getLevel();
        Lives lives = Lives.of(level.getServer());
        after(helper, 5, () -> {
            Life l = y.all.getFirst();
            BlockPos plinth = l.home.pos();
            FieldDay d = FieldDay.begins(y.p, y.pennant, null, false);
            check(helper, d != null && FieldDay.locks(y.p.getUUID()) && !FieldDay.dressed(y.p.getUUID()), "they should come, and there's time to change yet");
            var top = new BlockHitResult(Vec3.atCenterOf(plinth), Direction.UP, plinth, false);
            var use = new PlayerInteractEvent.RightClickBlock(y.p, InteractionHand.MAIN_HAND, plinth, top);
            YardToys.dresses(use);
            check(helper, !use.isCanceled(), "her plinth changes her till the third's set down");
            y.p.setShiftKeyDown(true);
            YardToys.dresses(use);
            check(helper, use.isCanceled(), "but nobody moves house");
            y.p.setShiftKeyDown(false);
            y.p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            var give = new PlayerInteractEvent.EntityInteract(y.p, InteractionHand.MAIN_HAND, lives.body(l), Vec3.ZERO);
            YardToys.gives(give);
            check(helper, !give.isCanceled(), "and a gift's a gift");
            // What she's given now counts.
            Gifts.given(level, null, l, Part.BUCKET, 4);
            int had = FieldDay.score(FieldDay.Kind.POND, FieldDays.Kid.of(l), null, null);
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, () -> {
                check(helper, d.picks(), "three of them");
                check(helper, d.phase() == FieldDay.Phase.PLAYS && FieldDay.dressed(y.p.getUUID()) && FieldDay.score(FieldDay.Kind.POND, d.kid(l.id), null, null) == had, "as she was when the third was set down");
                // And what she's given after that doesn't.
                Gifts.given(level, null, l, Part.BOAT, 4);
                check(helper, FieldDay.score(FieldDay.Kind.POND, d.kid(l.id), null, null) == had, "not as she is now");
                var late = new PlayerInteractEvent.RightClickBlock(y.p, InteractionHand.MAIN_HAND, plinth, top);
                YardToys.dresses(late);
                var gift = new PlayerInteractEvent.EntityInteract(y.p, InteractionHand.MAIN_HAND, lives.body(l), Vec3.ZERO);
                YardToys.gives(gift);
                check(helper, late.isCanceled() && gift.isCanceled(), "and nobody changes any more");
                d.off();
                check(helper, !FieldDay.locks(y.p.getUUID()), "and when it's over she may");
                y.ends(helper);
            });
        });
    }

    private static void missing(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 0);
        set(helper.getLevel(), at, -1, 1, 9, Blocks.AIR);
        after(helper, 5, () -> {
            check(helper, FieldDay.begins(y.p, y.pennant, null, false) == null, "nobody comes without a gate");
            then(helper, () -> helper.getLevel().getEntitiesOfClass(Scratch.class, new net.minecraft.world.phys.AABB(at).inflate(16)).stream().anyMatch(s -> s.of() == Scratch.Of.POSTS), () -> y.ends(helper));
        });
    }

    /** With nothing done to it but what a player does. */
    private static void hoop(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 0);
        after(helper, 5, () -> {
            FieldDay d = FieldDay.begins(y.p, y.pennant, School.HILL, false);
            check(helper, d != null, "they should come");
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, d::picks);
            boolean[] seen = {false};
            each(helper, () -> {
                HoopGame g = d.visitors.isEmpty() || d.phase() == FieldDay.Phase.OVER ? null : HoopGame.of(d.visitors.getFirst());
                if (g == null) return;
                seen[0] = true;
                check(helper, g.played(), "it should be with the owner");
                // They let it lie, so it's theirs that they lose.
                if (g.phase() == HoopGame.Phase.YOURS) g.finish();
            });
            then(helper, () -> d.phase() == FieldDay.Phase.LEAVES, () -> {
                FieldDay.Result last = d.results.getLast();
                check(helper, seen[0] && last.event().kind() == FieldDay.Kind.HOOP && !last.won() && last.theirs() == 3, "the hoop comes last and is lost if it's let lie: " + told(d));
                check(helper, Tricks.of(helper.getLevel().getServer()).best(d.visitors.getFirst().getUUID()) == 0, "and nothing's kept of a visitor");
                y.ends(helper);
            });
        });
    }

    /** Every one that comes back is hit straight through the gate. */
    private static void rallies(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 0);
        after(helper, 5, () -> {
            FieldDay d = FieldDay.begins(y.p, y.pennant, School.HILL, false);
            check(helper, d != null, "they should come");
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, () -> {
                d.picks();
                // Clear of the plinths, on the far side of the gate.
                y.p.snapTo(on(at, 0.5, 0, 14));
            });
            each(helper, () -> {
                HoopGame g = d.phase() != FieldDay.Phase.PLAYS ? null : HoopGame.of(d.visitors.getFirst());
                if (g == null || g.phase() != HoopGame.Phase.YOURS || g.hoop() == null) return;
                Vec3 lies = g.hoop().position(), way = g.gate().middle().subtract(lies).multiply(1, 0, 1).normalize();
                Vec3 by = lies.subtract(way);
                y.p.snapTo(by.x, lies.y, by.z, 0, 0);
                YardToysTests.looks(y.p, g.gate().middle());
                y.p.attack(g.hoop());
            });
            then(helper, () -> d.phase() == FieldDay.Phase.LEAVES, () -> {
                FieldDay.Result last = d.results.getLast();
                check(helper, last.event().kind() == FieldDay.Kind.HOOP && last.won() && last.ours() == 4, "four rings should beat three: " + told(d));
                y.ends(helper);
            });
        });
    }

    private static void every(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 0);
        ServerLevel level = helper.getLevel();
        for (int x = 0; x < 4; x++) for (int z = 0; z < 3; z++) {
            set(level, at, x - 9, -1, z + 2, Blocks.STONE);
            set(level, at, x - 9, 0, z + 2, Blocks.WATER);
            {
                set(level, at, x + 7, -1, z + 2, Blocks.STONE);
                set(level, at, x + 7, 0, z + 2, Blocks.SAND);
            }
        }
        set(level, at, -5, 1, -1, Blocks.STONE_BRICKS);
        for (int h = 1; h <= 2; h++) set(level, at, 5, h, -1, Blocks.STONE_BRICKS);
        set(level, at, 3, 1, -7, Blocks.BELL);
        set(level, at, -3, 1, -8, Blocks.POPPY);
        set(level, at, -2, 1, -8, Blocks.DANDELION);
        set(level, at, -1, 1, -8, Blocks.CORNFLOWER);
        after(helper, 5, () -> {
            FieldDay d = FieldDay.begins(y.p, y.pennant, School.NIGHT, false);
            check(helper, d != null, "they should come");
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES && d.events.getFirst().theirs(), () -> {
                // As they are once it has begun: out of the way, watching.
                each(helper, () -> {
                    if (d.phase() != FieldDay.Phase.CHOOSES) return;
                    for (YardChild c : FieldDay.theirs(level, y.p.getUUID())) if (!c.airborne() && c.playing() != YardChild.Play.GAME) c.starts(List.of(Moves.beside(x -> y.pennant.position(), 1, 4), Steps.doing(Acts.SIT, 6000, null)), null);
                });
                after(helper, 200, () -> one(helper, y, d, 1));
            });
        });
    }

    private static void one(GameTestHelper helper, Yards y, FieldDay d, int n) {
        if (n == d.events.size()) {
            check(helper, n == 9, "there should be all eight, and theirs: " + d.events);
            y.ends(helper);
            return;
        }
        FieldDay.Event e = d.events.get(n);
        YardChild c = d.visitors.get(n % 3);
        boolean[] done = {false};
        long began = helper.getTick();
        d.performs(c, e, () -> done[0] = true);
        then(helper, () -> done[0] || helper.getTick() - began > 900, () -> {
            check(helper, done[0] && d.stopped == 0, "a " + c.temperament() + " one should be able to do " + e.kind() + " and be done, from " + c.position() + " " + done[0] + " " + d.stopped + " " + c.act() + " " + c.playing() + " for " + (helper.getTick() - began) + e.by());
            after(helper, 5, () -> one(helper, y, d, n + 1));
        });
    }

    private static void mirror(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 2);
        FieldDays all = FieldDays.of(helper.getLevel().getServer());
        List<FieldDays.Kid> best = new ArrayList<>();
        for (int i = 0; i < 3; i++) best.add(new FieldDays.Kid(i - 1, List.of(List.of(Part.HORNS, Part.SCARF, Part.BOAT).get(i)), Map.of(List.of(Part.HORNS, Part.SCARF, Part.BOAT).get(i), 5), Set.of(), Temperament.values()[i], List.of("PERCH", "HIDE", "SLIDE").get(i), i == 1 ? 1 : 9));
        after(helper, 5, () -> {
            check(helper, FieldDay.begins(y.p, y.pennant, null, true) == null, "there's nobody to copy yet");
            all.set(y.p.getUUID(), new FieldDays.Sheet(3, false, best, 6));
            String saved = FieldDays.Sheet.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, all.sheet(y.p.getUUID())).getOrThrow().toString();
            check(helper, FieldDays.Sheet.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, com.google.gson.JsonParser.parseString(saved)).getOrThrow().equals(all.sheet(y.p.getUUID())), "it should be kept as it is");
            FieldDay d = FieldDay.begins(y.p, y.pennant, null, false);
            check(helper, d != null && d.school == null, "after the third school it's the mirror's");
            for (int i = 0; i < 3; i++) {
                YardChild c = d.visitors.get(i);
                Part p = best.get(i).on().getFirst();
                check(helper, c.leaning() == i - 1 && c.wears(p) && c.size(p.place) == 3, "she should be built and dressed as the last who won: " + c.leaning() + " " + c.worn(p.place));
            }
            check(helper, d.theirKind() == FieldDay.Kind.HIDE && d.rally() == 6, "at what was won most narrowly, not " + d.theirKind());
            d.off();
            all.abyss(y.p.getUUID());
            FieldDay next = FieldDay.begins(y.p, y.pennant, null, false);
            check(helper, next != null && next.school == School.RAIN, "and once they've been down, the fourth");
            y.ends(helper);
        });
    }

    private static void scores(GameTestHelper helper, BlockPos at) {
        FieldDays.Kid light = kid(2, Part.LEAF_HAT, 1), middle = kid(0, Part.SCARF, 12), heavy = kid(-3, null, 0), sinks = kid(-1, Part.HORNS, 4);
        check(helper, FieldDay.score(FieldDay.Kind.SLIDE, light, null, null) == 18, "a leaf hat and two steps light is 18");
        check(helper, FieldDay.score(FieldDay.Kind.HIDE, middle, null, null) == 26, "a mastered scarf in the middle is 26");
        check(helper, FieldDay.score(FieldDay.Kind.POND, heavy, null, null) == 16, "the heaviest in the pond is 16");
        check(helper, FieldDay.score(FieldDay.Kind.SLIDE, heavy, null, null) == 4, "and on the slide 4");
        check(helper, FieldDay.score(FieldDay.Kind.POND, sinks, null, null) == 6, "mastered horns in the pond cost 6");
        FieldDays.Kid knows = new FieldDays.Kid(0, List.of(), Map.of(), Set.of("school_hill"), Temperament.KIND, "", 0);
        check(helper, FieldDay.score(FieldDay.Kind.SAND, knows, null, "school_hill") == 18, "and knowing their trick's worth 2");
        FieldDays.Kid none = new FieldDays.Kid(0, List.of(), Map.of(), Set.of(), Temperament.KIND, "", 0), scarf = kid(0, Part.SCARF, 1);
        Map<String, Integer> ranks = Map.of("air", 1, "water", 2, "games", 3, "company", 4, "away", 5);
        FieldDays.Kid ranked = none.raised(new FieldDays.Raised(ranks, "", List.of(), false, false));
        Map<FieldDay.Kind, Integer> worth = Map.of(FieldDay.Kind.SLIDE, 1, FieldDay.Kind.CLIMB, 1, FieldDay.Kind.THROW, 1, FieldDay.Kind.OVER, 2, FieldDay.Kind.POND, 2, FieldDay.Kind.PERCH, 3, FieldDay.Kind.SAND, 3, FieldDay.Kind.BELL, 4, FieldDay.Kind.FLOWERS, 4, FieldDay.Kind.HIDE, 5);
        worth.forEach((k, n) -> check(helper, FieldDay.score(k, ranked, null, null) - FieldDay.score(k, none, null, null) == n, "her rank should count for " + n + " at " + k));
        Map<FieldDay.Kind, String> stones = Map.of(FieldDay.Kind.SLIDE, "chokmah", FieldDay.Kind.HIDE, "binah", FieldDay.Kind.OVER, "chesed", FieldDay.Kind.PERCH, "gevurah", FieldDay.Kind.CLIMB, "tiferet", FieldDay.Kind.FLOWERS, "netzach", FieldDay.Kind.THROW, "hod", FieldDay.Kind.POND, "yesod", FieldDay.Kind.SAND, "malkuth");
        stones.forEach((k, s) -> {
            for (FieldDay.Kind other : FieldDay.Kind.values()) check(helper, FieldDay.score(other, none.raised(new FieldDays.Raised(Map.of(), s, List.of(), false, false)), null, null) - FieldDay.score(other, none, null, null) == (other == k ? 2 : 0), s + " is good at " + k + " and nothing else, " + other);
        });
        check(helper, FieldDay.score(FieldDay.Kind.HIDE, none.raised(new FieldDays.Raised(Map.of(), "granite", List.of(), false, false)), null, null) == 16, "a plain stone's worth nothing");
        FieldDays.Raised handed = new FieldDays.Raised(Map.of(), "", List.of(Part.SCARF), false, false);
        check(helper, FieldDay.score(FieldDay.Kind.HIDE, none.raised(handed), null, null) == 20, "a scarf she only heard of is worth 4");
        check(helper, FieldDay.score(FieldDay.Kind.HIDE, scarf.raised(handed), null, null) == FieldDay.score(FieldDay.Kind.HIDE, scarf, null, null), "and nothing if she has one on");
        FieldDays.Raised horns = new FieldDays.Raised(Map.of(), "", List.of(Part.HORNS), false, false);
        check(helper, FieldDay.score(FieldDay.Kind.POND, none.raised(horns), null, null) == FieldDay.score(FieldDay.Kind.POND, none, null, null) - 3, "horns sink her even so");
        var saved = FieldDays.Kid.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, none.raised(new FieldDays.Raised(ranks, "hod", List.of(Part.SCARF), true, true))).getOrThrow();
        check(helper, FieldDays.Kid.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, saved).getOrThrow().equals(none.raised(new FieldDays.Raised(ranks, "hod", List.of(Part.SCARF), true, true))), "and it's all kept");
        helper.succeed();
    }

    private static FieldDays.Kid kid(int lean, Map<Part, Integer> on, School knows) {
        return new FieldDays.Kid(lean, List.copyOf(on.keySet()), on, knows == null ? Set.of() : Set.of(knows.trick()), Temperament.KIND, "", 0);
    }

    /** By whoever the spec says beats them, and not by anybody plain. */
    private static void dressed(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 0);
        for (int x = 0; x < 6; x++) for (int z = 0; z < 3; z++) {
            set(helper.getLevel(), at, x + 3, -1, z - 12, Blocks.STONE);
            set(helper.getLevel(), at, x + 3, 0, z - 12, Blocks.WATER);
        }
        Things.clear();
        List<School> left = new ArrayList<>(List.of(School.values()));
        Runnable[] next = {null};
        next[0] = () -> {
            if (left.isEmpty()) {
                y.ends(helper);
                return;
            }
            School s = left.removeFirst();
            FieldDay d = FieldDay.begins(y.p, y.pennant, s, false);
            check(helper, d != null, s + " should come");
            for (int i = 0; i < 3; i++) {
                YardChild c = d.visitors.get(i);
                check(helper, c.wears(s.wears.get(i % s.wears.size())) && c.leaning() == s.lean, "in what they wear at " + s);
            }
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES && helper.getLevel().getEntitiesOfClass(Scratch.class, new net.minecraft.world.phys.AABB(at).inflate(20)).stream().anyMatch(x -> x.of() == s.picture), () -> {
                d.off();
                after(helper, 60, next[0]);
            });
        };
        after(helper, 5, next[0]);
    }

    /** The last of the seven, for a team that's fit for it, and then who comes to play. */
    private static void summit(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Yards y = yard(helper, at, 0);
        FieldDays all = FieldDays.of(level.getServer());
        all.set(y.p.getUUID(), new FieldDays.Sheet(6, true, List.of(), 0));
        for (Life l : y.all) {
            l.gifts.clear();
            l.on.clear();
            for (Part p : List.of(Part.SCARF, Part.SMALL_SERPENT)) {
                l.gifts.put(p, 12);
                l.on.put(p.place, p);
            }
            // As good at it as she can be without having practised.
            l.stone = "binah";
            l.tricks.add(School.OLD.trick());
        }
        check(helper, !OldFriends.comes(y.p), "they aren't friends yet");
        after(helper, 5, () -> day(helper, y, null, 10, d -> {
            check(helper, d.school == School.OLD && d.results.getFirst().won() && d.results.getLast().won(), "theirs and the hoop should be won: " + told(d));
            check(helper, d.won() && all.sheet(y.p.getUUID()).won() == 7 && y.pennant.won() == 7, "and seven pennants on the pole");
            then(helper, () -> y.day() == null, () -> {
                check(helper, all.sheet(y.p.getUUID()).mirrored(), "after them there's only yourselves");
                check(helper, OldFriends.comes(y.p), "and they drop in");
                List<YardChild> here = List.copyOf(OldFriends.here(y.p.getUUID()));
                check(helper, !here.isEmpty() && here.stream().allMatch(c -> FieldDay.stone(c).equals("old") && Tricks.passing(c)), "worn smooth");
                // By night they go home by themselves, and only then.
                then(helper, () -> here.getFirst().isRemoved() ? !Arrival.day(level) : here.getFirst().playing() == null, () -> {
                    OldFriends.leave(y.p.getUUID());
                    then(helper, () -> here.stream().allMatch(YardChild::isRemoved), () -> y.ends(helper));
                });
            });
        }));
    }

    private static void bands(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Yards y = yard(helper, at, 0);
        Life l = y.all.getFirst();
        Tricks.of(level.getServer()).rallied(l.id, 5);
        then(helper, () -> Bands.rings(l.id) == 5, () -> {
            Vec3 home = l.home.at();
            long there = level.getEntitiesOfClass(GateRing.class, new net.minecraft.world.phys.AABB(home, home).inflate(1)).size();
            check(helper, there == 5, "round her plinth, not " + there);
            check(helper, Bands.rings(y.all.get(1).id) == 0, "and nobody else's");
            Tricks.of(level.getServer()).rallied(l.id, 7);
            then(helper, () -> Bands.rings(l.id) == 7, () -> y.ends(helper));
        });
    }

    private static void fetches(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Gate gate = gate(level, at);
        YardChild c = child(level, on(at, 3, 0, 3), Temperament.BOLD);
        c.wear(Part.Place.HANDS, Part.HOOP, 1);
        ServerPlayer p = player(helper, on(at, 0.5, 0, 7));
        after(helper, 5, () -> {
            HoopGame g = HoopGame.start(level, c, gate, p);
            check(helper, g != null, "it should start");
            YardChild kind = child(level, on(at, 1, 0, -6), Temperament.KIND);
            // Hers goes wide, and yours goes a good way past the gate, to where the kind one is.
            g.sure = false;
            then(helper, () -> g.phase() == HoopGame.Phase.YOURS, () -> {
                p.snapTo(g.hoop().getX(), g.hoop().getY(), g.hoop().getZ() + 1, 180, 0);
                kind.starts(List.of(Steps.doing(Acts.SIT, 20, null)), null);
                p.attack(g.hoop());
            });
            // She'd only fetch it if she's nearer and has nothing else on, so she isn't to wander off meanwhile.
            Vec3 stays = kind.position();
            each(helper, () -> {
                if (g.phase() != HoopGame.Phase.YOURS_ROLLS || kind.playing() != YardChild.Play.WANDER && kind.position().distanceTo(stays) < 0.5) return;
                kind.starts(List.of(Steps.doing(Acts.SIT, 1, null)), null);
                kind.snapTo(stays.x, stays.y, stays.z);
            });
            kind.wear(Part.Place.HANDS, Part.FEATHER, 2);
            boolean[] had = {false};
            each(helper, () -> had[0] |= kind.wears(Part.HOOP));
            then(helper, () -> had[0], () -> then(helper, () -> c.wears(Part.HOOP), () -> after(helper, 3, () -> {
                check(helper, kind.wears(Part.FEATHER) && kind.size(Part.Place.HANDS) == 2 && kind.distanceTo(c) < 3, "she should have brought it, and have her own back");
                g.finish();
                c.discard();
                kind.discard();
                gone(p);
                helper.succeed();
            })));
        });
    }

    private static FieldDays.Kid kid(int lean, @Nullable Part p, int gifts) {
        return new FieldDays.Kid(lean, p == null ? List.of() : List.of(p), p == null ? Map.of() : Map.of(p, gifts), Set.of(), Temperament.KIND, "", 0);
    }

    private static void guest(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        for (int x = 1; x <= 3; x++) for (int y = 1; y <= x; y++) set(level, at, x + 5, y, 0, Blocks.STONE_BRICKS);
        List<YardChild> all = new ArrayList<>();
        for (int i = 0; i < 4; i++) all.add(child(level, on(at, i * 2 - 3, 0, -4), Temperament.values()[i]));
        Guest g = Guest.put(level, on(at, 0, 0, 0), 180);
        Set<Integer> copied = new HashSet<>();
        int[] began = {0};
        each(helper, () -> {
            if (g.does() == Guest.Does.GLAD && began[0] == 0) {
                began[0] = 1;
                check(helper, g.company().size() == 4, "all four should have come, not " + g.company().size());
                for (YardChild c : all) check(helper, c.distanceTo(g) < 6 && c.act() != Acts.GLAD, "by her, and not glad before she is");
            }
            if (g.isRemoved()) return;
            for (YardChild c : g.company()) copied.add(c.act());
        });
        then(helper, () -> all.stream().filter(c -> c.act() == Acts.SLIDE).count() > 0, () -> {
            check(helper, copied.contains(Acts.GLAD) && copied.contains(Acts.SIT), "they should have done as she did: " + copied);
            g.discard();
            all.forEach(YardChild::discard);
            helper.succeed();
        });
    }

    private static void rolling(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        gate(level, at.offset(0, 0, 7));
        YardChild c = child(level, on(at, 0, 0, 3), Temperament.BOLD);
        c.leaning(-2);
        c.wear(Part.Place.HANDS, Part.HOOP, 1);
        then(helper, () -> !c.airborne() && HoopGame.start(level, c, null, null) != null, () -> after(helper, 30, () -> {
            Guest g = Guest.put(level, on(at, 0, 0, -2), 180);
            then(helper, () -> g.does() == Guest.Does.GLAD, () -> {
                check(helper, g.company().contains(c) && HoopGame.of(c) == null && c.wears(Part.HOOP), "she should have left her hoop game and come, with her hoop");
                g.discard();
                c.discard();
                helper.succeed();
            });
        }));
    }

    private static void rides(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = child(level, on(at, 0, 0, 0), Temperament.BOLD), up = child(level, on(at, 2, 0, 0), Temperament.BOLD);
        after(helper, 3, () -> {
            YardPlaysTests.goes(helper, c, "piggyback");
            then(helper, () -> up.act() == Plays.RIDE && up.getY() > at.getY() + 1.4 && !c.airborne(), () -> {
                // Away to something else, that isn't over soon.
                c.starts(List.of(Steps.doing(Acts.SIT, 900, null)), null);
                after(helper, 40, () -> {
                    check(helper, !up.airborne() && up.getY() == at.getY() + 1, "she should be down, not sitting on nothing at " + up.position());
                    c.discard();
                    up.discard();
                    helper.succeed();
                });
            });
        });
    }

    private static void teaches(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild does = child(level, on(at, 0, 0, 0), Temperament.BOLD), sees = child(level, on(at, 3, 0, 0), Temperament.BOLD), hidden = child(level, on(at, -5, 0, 0), Temperament.BOLD);
        for (int z = -4; z <= 4; z++) for (int y = 1; y <= 3; y++) set(level, at, -3, y, z, Blocks.STONE_BRICKS);
        int lean = sees.leaning();
        boolean[] fell = {false};
        each(helper, () -> fell[0] |= sees.act() == Acts.TUMBLE);
        after(helper, 3, () -> {
            for (int i = 0; i < 3; i++) {
                check(helper, !Tricks.known(level, sees, "glide"), "not till she's seen it three times");
                Teach.seen(level, does, "glide", does.position(), Acts.FEEL);
            }
            then(helper, () -> Tricks.known(level, sees, "glide"), () -> {
                check(helper, fell[0] && sees.leaning() == lean, "she should have fallen over first, and be built as she was");
                check(helper, !Tricks.known(level, hidden, "glide"), "nobody learns through a wall");
                for (YardChild c : List.of(does, sees, hidden)) c.discard();
                helper.succeed();
            });
        });
    }

    private static void joins(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Map<Temperament, YardChild> all = new java.util.EnumMap<>(Temperament.class);
        Map<Temperament, Set<Integer>> did = new java.util.EnumMap<>(Temperament.class);
        List<Temperament> order = new ArrayList<>();
        for (Temperament t : Temperament.values()) {
            // Too far apart to see to each other.
            YardChild c = child(level, on(at, t.ordinal() * 3 - 6, 0, t == Temperament.KIND ? 14 : 0), t);
            all.put(t, c);
            did.put(t, new HashSet<>());
        }
        after(helper, 3, () -> {
            all.forEach((t, c) -> {
                List<Step> steps = new ArrayList<>(Joins.first(c, level, c.position().add(0, 0, 3)));
                steps.add(Steps.then(() -> order.add(t)));
                check(helper, c.starts(steps, null), "she should start");
            });
            each(helper, () -> all.forEach((t, c) -> {
                if (!order.contains(t)) did.get(t).add(c.act());
            }));
            then(helper, () -> order.size() == 5, () -> {
                check(helper, order.subList(0, 2).contains(Temperament.BOLD) && order.getLast() == Temperament.SHY, "bold first and shy last, not " + order);
                check(helper, did.get(Temperament.SHY).contains(Acts.PEEK) && did.get(Temperament.CAREFUL).contains(Acts.AIM) && did.get(Temperament.SILLY).contains(Acts.TUMBLE), "each in her own way: " + did);
                all.values().forEach(YardChild::discard);
                helper.succeed();
            });
        });
    }

    private static void pats(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild falls = child(level, on(at, 0, 0, 0), Temperament.BOLD), kind = child(level, on(at, 5, 0, 0), Temperament.KIND);
        after(helper, 3, () -> falls.starts(List.of(Steps.doing(Acts.TUMBLE, YardChild.TUMBLES, null)), null));
        then(helper, () -> kind.act() == Acts.PAT, () -> {
            check(helper, kind.distanceTo(falls) < 2.2, "beside her");
            falls.discard();
            kind.discard();
            helper.succeed();
        });
    }

    private static void caps(GameTestHelper helper, BlockPos at, int many) {
        ServerLevel level = helper.getLevel();
        for (int x = 1; x <= 3; x++) for (int y = 1; y <= x; y++) set(level, at, x + 5, y, 0, Blocks.STONE_BRICKS);
        List<YardChild> all = new ArrayList<>();
        for (int i = 0; i < many; i++) all.add(child(level, on(at, i % 5 * 2 - 5, 0, i / 5 * 2 - 3), Temperament.BOLD));
        int[] sat = {0};
        Set<YardChild> moved = new HashSet<>();
        after(helper, 5, () -> {
            for (YardChild c : all) c.play(level, YardChild.Play.WANDER);
            each(helper, () -> {
                long air = all.stream().filter(YardChild::airborne).count(), sits = all.stream().filter(Caps::sits).count();
                all.stream().filter(YardChild::airborne).forEach(moved::add);
                check(helper, air <= Caps.MOVING, air + " are in the air at once: " + all.stream().filter(YardChild::airborne).map(c -> c.playing() + (Statues.in(c) ? " statues" : "") + (HoopGame.of(c) != null ? " hoop" : "") + (HideSeek.of(c) != null ? " seek" : "") + " doing " + c.act() + " for " + Caps.since(c)).toList());
                if (many > Caps.AWAKE) check(helper, helper.getTick() < 12 || sits >= many - Caps.AWAKE, "only " + sits + " are sitting out");
                sat[0] = Math.max(sat[0], (int) sits);
            });
            after(helper, 900, () -> {
                check(helper, sat[0] >= (many > Caps.AWAKE ? many - Caps.AWAKE : 1), "the rest should sit and watch");
                check(helper, moved.size() > Caps.MOVING, "and have their turns: " + moved.size());
                all.forEach(YardChild::discard);
                helper.succeed();
            });
        });
    }
}
