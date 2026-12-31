package darktorch.garden.goat;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssMap;
import darktorch.garden.goat.GoatGamesTests.Instance;
import darktorch.garden.goat.GoatGamesTests.Scene;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Strangers at a camp, how each mark leads, and troubles from what really causes them. Registered only on a dedicated server, as {@link GoatTests} is. */
final class GoatPlayTests {
    private GoatPlayTests() {}

    static void register(IEventBus modBus) {
        modBus.addListener((RegisterGameTestsEvent e) -> {
            if (!System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
            add(e, "a_stranger_follows_and_leaves_a_bead", 2400, GoatPlayTests::bead);
            add(e, "a_stranger_pets_and_feeds", 200, GoatPlayTests::feeds);
            add(e, "a_stranger_changes_nothing_below", 100, GoatPlayTests::refused);
            add(e, "it_leaves_a_stranger_when_its_owner_rests", 700, GoatPlayTests::owner);
            for (Mark mark : PICKY) add(e, "style_" + mark.getSerializedName(), 1200, h -> style(h, mark));
            for (Mark mark : List.of(Mark.BURNED, Mark.MAULED, Mark.THROWN, Mark.FROZEN, Mark.SCULKED, Mark.DAAT)) add(e, "style_" + mark.getSerializedName(), 900, h -> manner(h, mark));
            add(e, "every_style_leads_a_whole_route", 3500, GoatPlayTests::whole);
            add(e, "netzach_adds_two_and_tries_again", 2400, GoatPlayTests::netzach);
            add(e, "a_pretended_perch_is_a_miss", 2400, GoatPlayTests::wrong);
            add(e, "chokmah_only_looks_at_later_ones", 2400, GoatPlayTests::looks);
            add(e, "a_route_ends_with_the_chosen_trick", 900, GoatPlayTests::ends);
            add(e, "the_wheel_closes_its_ring", 900, GoatPlayTests::ring);
            add(e, "sculked_hops_while_you_are_still", 900, GoatPlayTests::hears);
            add(e, "routes_have_their_shapes", 40, GoatPlayTests::shapes);
            add(e, "a_zigzag_turns_at_the_edge", 5000, GoatPlayTests::turns);
            add(e, "routes_go_over_hills", 40, GoatPlayTests::hills);
            add(e, "a_block_that_was_really_jumped_joins", 60, GoatPlayTests::joins);
            add(e, "every_floor_asks_for_its_own_hops", 40, GoatPlayTests::table);
            add(e, "a_trial_is_passed_alone", 1500, h -> trial(h, Trying.ALONE));
            add(e, "a_trial_is_passed_with_help", 2000, h -> trial(h, Trying.SHOWN));
            add(e, "a_trial_can_be_too_much", 2000, h -> trial(h, Trying.TWO_SHORT));
            add(e, "nobody_can_help_at_the_last_trial", 1500, h -> trial(h, Trying.NO_HELP));
            add(e, "a_trial_left_is_given_back", 1500, h -> trial(h, Trying.LEFT));
            add(e, "a_trial_is_given_back_if_it_goes", 1500, h -> trial(h, Trying.GONE));
            add(e, "one_with_the_bell_on_learns_no_more", 60, GoatPlayTests::fixed);
            add(e, "horns_come_in_after_a_clean_run", 1500, GoatPlayTests::horns);
            add(e, "a_far_lick_ripens_a_mark", 60, GoatPlayTests::ripens);
            add(e, "a_ripe_mark_asks_for_more", 200, GoatPlayTests::more);
            add(e, "a_ripe_habit_is_watched", 200, GoatPlayTests::admired);
            add(e, "an_elder_tries_her_own_kid", 3000, h -> tried(h, true));
            add(e, "the_old_goat_tries_the_nearest", 3500, h -> tried(h, false));
            add(e, "a_camp_tries_once_a_dive", 3000, GoatPlayTests::camp);
            add(e, "the_page_has_the_family", 100, GoatPlayTests::family);
            add(e, "what_was_no_jump_only_puzzles_it", 1500, GoatPlayTests::puzzles);
            add(e, "a_flub_from_a_real_jump", 1500, GoatPlayTests::flub);
            add(e, "the_page_keeps_troubles_to_yourself", 40, GoatPlayTests::page);
        });
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("garden_goat_play_" + name));
        event.registerTest(DarkTorchMod.id("garden_goat_play_" + name), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks, 0, true, Rotation.NONE, false, 1, 1, false, 20), name, body));
    }

    /** Using it as a click does. */
    private static void clicks(ServerPlayer p, Kid kid) {
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(p, InteractionHand.MAIN_HAND, kid, Vec3.ZERO));
    }

    private static List<HopKind> kinds(List<BlockPos> route) {
        List<HopKind> out = new ArrayList<>();
        for (int k = 1; k < route.size(); k++) out.add(HopKind.of(route.get(k - 1), route.get(k), k < 2 ? null : HopKind.way(route.get(k - 2), route.get(k - 1))));
        return out;
    }

    // ---- Strangers ----

    private static void bead(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        GoatRecord g = s.goat(s.p);
        // Plain, long, and a turn: at home, a long way from here.
        BlockPos far = s.post.offset(300, 0, 300);
        List<BlockPos> home = List.of(far, far.offset(2, 0, 0), far.offset(6, 0, 0), far.offset(6, 0, 2));
        g.route.addAll(home);
        g.best = 3;
        g.practised.add(1);
        int[] tries = g.tries.clone();
        Kid kid = s.below(g, AbyssMap.BINAH);
        s.p.snapTo(Vec3.atBottomCenterOf(s.post.offset(200, 0, 200)));
        ServerPlayer q = s.player();
        Kept.coloured(q, List.of(0x111111, 0x22AA33, 0x444444));
        s.stands(q, s.post.offset(1, -1, 1));
        boolean[] asked = new boolean[1], jumped = new boolean[1];
        int[] games = new int[1];
        Follow.Game[] last = new Follow.Game[1];
        helper.onEachTick(() -> {
            if (q.hasDisconnected() || !q.onGround() || helper.getTick() < 5 || helper.getTick() % 8 != 0) return;
            Follow.Game game = Follow.game(q);
            if (game == null) {
                if (last[0] != null) {
                    last[0] = null;
                    jumped[0] = asked[0] = false;
                    s.check(g.beads.equals(List.of(0x22AA33)), "one bead in the middle colour of theirs after each of two clean runs, but there are " + g.beads);
                    if (++games[0] == 2) {
                        s.check(g.route.equals(home) && g.best == 3 && g.practised.equals(List.of(1)) && java.util.Arrays.equals(g.tries, tries), "its route, record and practice are its owner's business");
                        s.check(Beads.of(s.server).gave(g.id, q.getUUID()), "who gave it should be remembered");
                        s.done();
                    }
                    return;
                }
                if (!asked[0] && !kid.busy() && kid.heldBy() == null && kid.onGround()) {
                    q.snapTo(kid.position().add(1, 0, 0));
                    clicks(q, kid);
                    asked[0] = kid.playing() == Kid.Act.GREET || kid.playing() == Kid.Act.PROUD;
                }
                return;
            }
            last[0] = game;
            s.check(game.phase != Follow.Phase.WATCHES && game.phase != Follow.Phase.COPIES, "it only leads a stranger");
            if (game.phase == Follow.Phase.OFFERS && kid.playing() == Kid.Act.INVITE && !jumped[0]) {
                jumped[0] = true;
                q.snapTo(kid.position().add(1, 0, 0));
                GoatGamesTests.jumps(s, q, q.blockPosition().below());
            }
            if (game.phase == Follow.Phase.FOLLOWS && game.next.isEmpty() && game.run.next < game.run.route.size()) {
                s.check(kinds(game.route).equals(kinds(home)), "it should lay out the same kinds of hop, " + kinds(home) + ", and it's " + kinds(game.route) + " over " + game.route);
                GoatGamesTests.jumps(s, q, game.run.route.get(game.run.next));
            }
        });
    }

    private static void feeds(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = s.below(s.goat(s.p), AbyssMap.CHESED);
        ServerPlayer q = s.player();
        q.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT, 3));
        helper.runAfterDelay(20, () -> {
            kid.putAt(q.position().add(1, 0, 0));
            kid.hold(s);
            kid.play(Kid.Act.IDLE);
            helper.runAfterDelay(2, () -> {
                kid.release(s);
                clicks(q, kid);
                s.check(kid.playing() == Kid.Act.MUNCH, "it should taste it, but it's at " + kid.playing());
                s.check(q.getMainHandItem().getCount() == 3, "nothing's used up");
                s.done();
            });
        });
    }

    private static void refused(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        g.carried.add(Mark.STRUCK);
        Kid kid = s.below(g, AbyssMap.CHESED);
        ServerPlayer q = s.player();
        Kept.waits(q, new Kept.Trouble(Mark.FELL, true, 0, 0, false));
        kid.putAt(q.position().add(1, 0, 0));
        ItemStack tag = new ItemStack(Items.NAME_TAG);
        tag.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Mine"));
        q.setItemInHand(InteractionHand.MAIN_HAND, tag);
        clicks(q, kid);
        s.check(g.name.equals("Goat") && q.getMainHandItem().getCount() == 1, "only its owner names it");
        q.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH));
        clicks(q, kid);
        s.check(!Card.wears(q, kid, Mark.Place.HORNS.ordinal(), Mark.STRUCK.ordinal()) && g.worn.isEmpty(), "nor brushes it");
        q.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        clicks(q, kid);
        s.check(!Lick.licking(kid) && Kept.waits(q, Mark.FELL), "it licks nothing off a stranger");
        kid.hurtServer(s.level, s.level.damageSources().playerAttack(q), 100);
        s.check(kid.isAlive() && kid.getHealth() == kid.getMaxHealth() && !kid.canBeLeashed() && g.floor == AbyssMap.CHESED && g.owner.equals(s.p.getUUID()), "it can't be hurt, led or moved");
        s.done();
    }

    private static void owner(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        GoatRecord g = s.goat(s.p);
        Kid kid = s.below(g, AbyssMap.BINAH);
        s.p.snapTo(Vec3.atBottomCenterOf(s.post.offset(200, 0, 200)));
        ServerPlayer q = s.player();
        s.stands(q, s.post.offset(1, -1, 1));
        Follow.Game[] game = new Follow.Game[1];
        helper.runAfterDelay(20, () -> {
            game[0] = Follow.starts(q, kid, false);
            s.check(game[0] != null && game[0].stranger, "it should play with somebody else down here");
        });
        helper.runAfterDelay(120, () -> {
            s.check(!game[0].over, "and go on for as long as its owner isn't there");
            s.stands(s.p, s.post.offset(5, -1, 5));
        });
        helper.onEachTick(() -> {
            if (helper.getTick() < 125 || q.hasDisconnected() || !game[0].over || !kid.isRemoved() && kid.distanceTo(s.p) > 4) return;
            s.check(!kid.isRemoved() && kid.heldBy() == null && Follow.game(q) == null && g.beads.isEmpty(), "it should have dropped the game for its owner");
            s.done();
        });
    }

    private static void page(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        s.waits(Mark.BURNED, true, 0);
        GoatNet.OpenPage own = Page.page(s.p, true), other = Page.page(s.p, false);
        s.check(own.waiting().equals(List.of(Mark.BURNED.ordinal())) && own.goats().size() == 1 && own.goats().getFirst().name().equals(g.name), "their own page shows what's waiting, and their goat");
        s.check(other.waiting().isEmpty() && other.goats().isEmpty(), "somebody else's goat shows only what the page says");
        s.done();
    }

    // ---- How each mark leads ----

    /** Marks that care which perch comes next. */
    private static final Set<Mark> PICKY = EnumSet.of(Mark.BLASTED, Mark.FELL, Mark.STRUCK, Mark.DIZZY, Mark.SHOT, Mark.WEBBED, Mark.DARK, Mark.PRICKED, Mark.DROWNED, Mark.HUNGRY, Mark.WHEEL, Mark.CHOKMAH, Mark.BINAH, Mark.CHESED, Mark.GEVURAH,
            Mark.TIFERET, Mark.HOD, Mark.YESOD, Mark.MALKUTH);

    /** Two perches, or a few, of which the one it should like comes first every time. With no mark to lead it, each of them does sooner or later. */
    private static void style(GameTestHelper helper, Mark mark) {
        Scene s = new Scene(helper);
        BlockPos from = s.post.offset(-2, 1, 0), before = new BlockPos(2, 0, 0), good, bad;
        s.block(from.below());
        s.block(from);
        // Straight on from it, and off to its side. Both are two up from the floor.
        BlockPos on = from.offset(3, 0, 0), side = from.offset(0, 0, 3);
        for (BlockPos p : List.of(on, side)) {
            s.block(p.below());
            s.block(p);
        }
        Vec3 who = null;
        BlockPos first = from.offset(-2, 0, 0);
        HopKind again = null;
        double proven = 2;
        switch (mark) {
            case STRUCK, DIZZY, WHEEL -> {
                good = side;
                bad = on;
            }
            case SHOT -> {
                good = on;
                bad = side;
            }
            case BLASTED -> {
                good = side.above();
                s.block(good);
                bad = on;
            }
            case FELL -> {
                // Onto the lower of the two, that it has to fall two to.
                s.level.setBlockAndUpdate(side, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                s.block(from.above());
                from = from.above();
                good = side.below();
                bad = on;
            }
            case BINAH -> {
                good = side;
                bad = on.above();
                s.block(bad);
            }
            case MALKUTH -> {
                // The other's in the quarter where it is already.
                good = on;
                bad = side;
            }
            case YESOD -> {
                // Whichever way the moon has it.
                BlockPos up = side.above();
                s.block(up);
                double moon = Styles.moon(s.level, from);
                s.check(Styles.full(0) == 1 && Styles.full(2) == 0 && Styles.full(6) == 0 && Styles.full(4) == -1 && Styles.full(1) == Styles.full(7), "from full to new by even steps");
                if (moon == 0) {
                    s.done();
                    return;
                }
                good = moon > 0 ? up : on;
                bad = moon > 0 ? on : up;
            }
            case WEBBED -> {
                good = side;
                bad = on;
                s.block(side.offset(0, 1, 1));
            }
            case TIFERET -> {
                good = side.above();
                s.block(good);
                bad = on;
            }
            case DARK -> {
                // A roof over one of them.
                for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = 3; y <= 4; y++) s.block(on.offset(x, y, z));
                for (int y = 1; y <= 2; y++) for (int z = -1; z <= 1; z++) s.block(on.offset(1, y, z));
                good = on;
                bad = side;
            }
            case PRICKED -> {
                good = side;
                bad = on;
                s.block(good, net.minecraft.world.level.block.Blocks.OAK_FENCE);
            }
            case DROWNED -> {
                good = side;
                bad = on;
                s.block(side.below(), net.minecraft.world.level.block.Blocks.WATER);
                for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) s.block(side.below().relative(d));
            }
            case HUNGRY -> {
                good = side;
                bad = on;
                who = Vec3.atBottomCenterOf(side.offset(0, 0, 3));
            }
            case CHOKMAH -> {
                good = side;
                bad = on;
                // Something in the way of the other.
                first = from.offset(0, 0, -4);
                s.block(first);
                for (int y = 0; y < 3; y++) {
                    s.block(new BlockPos(from.getX() + 1, from.getY() + y, from.getZ() - 3));
                    s.block(new BlockPos(from.getX() + 2, from.getY() + y, from.getZ() - 2));
                    s.block(new BlockPos(from.getX() + 1, from.getY() + y, from.getZ() - 2));
                }
            }
            case CHESED -> {
                good = side;
                bad = on;
                s.block(side, net.minecraft.world.level.block.Blocks.MOSS_BLOCK);
                s.block(side.above().east(), net.minecraft.world.level.block.Blocks.AZALEA);
            }
            case GEVURAH -> {
                good = from.offset(0, 0, 4);
                s.block(good);
                bad = on;
                proven = 3;
            }
            case HOD -> {
                good = side;
                bad = on;
                again = HopKind.TWIST;
            }
            default -> throw new IllegalStateException("no such style: " + mark);
        }
        Styles.Look look = new Styles.Look(mark, List.of(first, from), s.post, who, proven, again);
        BlockPos start = from, one = good, other = bad;
        // Only these two go by the light.
        java.util.function.Consumer<Runnable> once = mark == Mark.DARK || mark == Mark.TIFERET ? then -> s.lit(side, mark == Mark.DARK ? on : null, then) : Runnable::run;
        once.accept(() -> {
            boolean plain = false;
            for (int k = 0; k < 40; k++) {
                List<BlockPos> all = Perches.styled(s.level, start, before, s.post, Follow.FOLD, Perches.MOST, List.of(), Set.of(), look, s.level.getRandom());
                s.check(all.contains(one), "it could go to " + one + ", of " + all);
                int a = all.indexOf(one), b = all.indexOf(other);
                s.check(b < 0 || a < b, "it should sooner go to " + one + " than to " + other + ", of " + all);
                s.check(Styles.likes(s.level, start, one, before, look) > Styles.likes(s.level, start, other, before, look) || b < 0, "that should be because of its mark");
                List<BlockPos> without = Perches.next(s.level, start, before, s.post, Follow.FOLD, Perches.MOST, List.of(), Set.of(), (Mark) null, s.level.getRandom());
                plain |= !without.contains(one) || without.contains(other) && without.indexOf(other) < without.indexOf(one);
            }
            s.check(plain, "without the mark it would go to the other as often as not");
            s.done();
        });
    }

    private static Kid led(Scene s, Mark mark) {
        GoatRecord g = s.goat(s.p);
        g.carried.add(mark);
        g.worn.put(mark.place, mark);
        g.lead = mark.place.ordinal();
        return s.kid(g);
    }

    /** Marks that change how it goes and not where. */
    private static void manner(GameTestHelper helper, Mark mark) {
        Scene s = new Scene(helper);
        s.perches();
        // Something to slide along.
        if (mark == Mark.FROZEN) for (int x = -6; x <= 6; x += 4) for (int z = -5; z <= 6; z += 2) s.block(s.post.offset(x, 0, z));
        Kid kid = led(s, mark);
        s.stands(s.p, s.post.offset(1, -1, 1));
        Follow.Game[] game = new Follow.Game[1];
        Set<Kid.Act> seen = EnumSet.noneOf(Kid.Act.class);
        int[] spots = new int[1], slides = new int[1];
        boolean[] was = new boolean[1], low = new boolean[1];
        BlockPos[] on = new BlockPos[1];
        helper.runAfterDelay(20, () -> game[0] = Follow.starts(s.p, kid, true));
        helper.onEachTick(() -> {
            if (game[0] == null || s.p.hasDisconnected()) return;
            Follow.Game g = game[0];
            s.check(!g.over, "the game shouldn't end, in " + g.phase + " with " + g.route);
            seen.add(kid.playing());
            if (kid.hopping() && !was[0]) {
                if (kid.standing().equals(on[0])) spots[0]++;
                else if (on[0] != null && kid.standing().distManhattan(on[0]) == 1 && g.route.contains(kid.standing())) slides[0]++;
                on[0] = kid.standing();
            }
            was[0] = kid.hopping();
            if (!kid.hopping()) on[0] = kid.standing();
            low[0] |= g.wrong != null && kid.getY() < g.wrong.getY() + 0.1;
            if (g.phase == Follow.Phase.OFFERS && g.next.isEmpty() && !kid.busy()) g.accepts();
            if (g.phase != Follow.Phase.FOLLOWS) return;
            s.check(g.route.size() == 2, "it should have led two perches: " + g.route);
            switch (mark) {
                case BURNED -> s.check(new HashSet<>(g.embers).equals(new HashSet<>(g.route)), "every perch should be lit behind it, not only " + g.embers);
                case MAULED -> s.check(spots[0] >= 1, "it should pretend to hop before it does");
                case THROWN -> s.check(seen.contains(Kid.Act.BUTT), "it should butt the air");
                case FROZEN -> s.check(slides[0] >= 1, "it should slide the last block on to one of " + g.route);
                case SCULKED -> s.check(!seen.contains(Kid.Act.INVITE) && kid.isSilent(), "it shouldn't stamp, or make a sound");
                default -> {
                    s.check(g.wrong != null && !Perches.stands(s.level, g.wrong) && !g.route.contains(g.wrong), "there should be nothing where it leaps, " + g.wrong);
                    s.check(low[0], "it should have dropped to the ground from there");
                    s.check(seen.contains(Kid.Act.SHAKE_HEAD), "and shaken its head");
                }
            }
            Follow.stops(kid);
            s.check(!kid.isSilent(), "it has its voice back afterwards");
            s.done();
        });
    }

    /** One after another, every mark there is leads something that can be followed. */
    private static void whole(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        Kid kid = led(s, Mark.BURNED);
        s.stands(s.p, s.post.offset(1, -1, 1));
        int[] at = new int[1];
        Follow.Game[] game = new Follow.Game[1];
        helper.onEachTick(() -> {
            if (helper.getTick() < 20 || s.p.hasDisconnected()) return;
            if (game[0] == null) {
                if (at[0] == Mark.values().length) {
                    s.done();
                    return;
                }
                if (kid.busy() || !kid.onGround() || kid.heldBy() != null) return;
                Mark mark = Mark.values()[at[0]];
                GoatRecord g = kid.goat();
                g.route.clear();
                g.worn.clear();
                g.worn.put(mark.place, mark);
                g.lead = mark.place.ordinal();
                game[0] = Follow.starts(s.p, kid, false);
                return;
            }
            s.check(!game[0].over, Mark.values()[at[0]] + " should lead something, not end with " + game[0].route);
            if (game[0].phase != Follow.Phase.FOLLOWS) return;
            BlockPos a = game[0].route.getFirst(), b = game[0].route.getLast();
            s.check(game[0].route.size() == 2 && Perches.jumps(s.level, a, b, Perches.MOST), Mark.values()[at[0]] + " should lead two that can be jumped: " + game[0].route);
            Follow.stops(kid);
            game[0] = null;
            at[0]++;
        });
    }

    private static void wrong(GameTestHelper helper) {
        // Three laps, and every time it leaps at the same place. Then somebody else does.
        laps(helper, Mark.DAAT, 3, new HashSet<BlockPos>(), (s, game, seen, lap) -> {
            seen.add(game.wrong);
            s.check(game.wrong != null && seen.size() == 1 && !game.route.contains(game.wrong), "it should be the one place all game: " + seen);
        }, (s, game) -> {
            int size = game.route.size();
            s.check(game.run.next == 0, "it's waiting for them to begin");
            GoatGamesTests.jumps(s, game.run.route.getFirst());
            helper.runAfterDelay(8, () -> {
                BlockPos under = game.wrong;
                while (!Perches.stands(s.level, under)) under = under.below();
                GoatGamesTests.jumps(s, under);
                helper.runAfterDelay(4, () -> {
                    s.check(game.phase == Follow.Phase.LEADS && game.route.size() == size, "whoever jumps there has missed, but it's at " + game.phase);
                    s.done();
                });
            });
        });
    }

    private interface Laps<T> {
        void lap(Scene s, Follow.Game game, T seen, int lap);
    }

    /** Follows all it leads and then leads it one hop, so many times over. Told of each lap once it waits to be followed, and at the last of them that's all. */
    private static <T> void laps(GameTestHelper helper, Mark mark, int laps, T seen, Laps<T> each, java.util.function.BiConsumer<Scene, Follow.Game> then) {
        Scene s = new Scene(helper);
        s.perches();
        Kid kid = led(s, mark);
        s.stands(s.p, s.post.offset(1, -1, 1));
        Follow.Game game = Follow.starts(s.p, kid, false);
        int[] lap = new int[1];
        boolean[] told = new boolean[1], over = new boolean[1];
        helper.onEachTick(() -> {
            if (over[0] || s.p.hasDisconnected() || !s.p.onGround()) return;
            s.check(!game.over, "the game shouldn't end, in " + game.phase + " with " + game.route);
            if (helper.getTick() < 5 || helper.getTick() % 8 != 0) return;
            if (game.phase == Follow.Phase.FOLLOWS && game.next.isEmpty() && !kid.busy()) {
                if (!told[0]) {
                    told[0] = true;
                    each.lap(s, game, seen, lap[0]);
                    if (++lap[0] == laps) {
                        over[0] = true;
                        then.accept(s, game);
                        return;
                    }
                }
                if (game.run.next < game.run.route.size()) GoatGamesTests.jumps(s, game.run.route.get(game.run.next));
            } else if (game.phase == Follow.Phase.WATCHES && game.next.isEmpty() && game.led.isEmpty()) {
                told[0] = false;
                BlockPos on = Follow.support(s.p);
                for (BlockPos q : BlockPos.betweenClosed(on.offset(-2, 0, -2), on.offset(2, 0, 2)))
                    if (HopKind.gap(on, q) == 1 && Perches.stands(s.level, q) && Perches.within(q, s.post, Follow.FOLD) && Perches.raised(s.level, q) && !game.route.contains(q)) {
                        GoatGamesTests.jumps(s, q.immutable());
                        return;
                    }
                s.check(false, "there should be a hop to lead from " + on);
            }
        });
    }

    /** The first time it goes, and after that it only looks. */
    private static void looks(GameTestHelper helper) {
        laps(helper, Mark.CHOKMAH, 3, new BlockPos[1], (s, game, seen, lap) -> {
            if (lap == 0) {
                s.check(game.looks == null && game.route.size() == 2, "it goes to the first two");
                return;
            }
            s.check(game.looks != null && game.looks.equals(game.route.getLast()) && !game.kid.standing().equals(game.looks), "it should be looking at the new one from where it is, and that's " + game.looks);
            Vec3 way = Vec3.atCenterOf(game.looks).subtract(game.kid.position()).multiply(1, 0, 1).normalize();
            s.check(way.dot(GoatHabits.ahead(game.kid)) > 0.99, "it should face it");
            s.check(Styles.sees(s.level, game.route.getFirst(), game.looks), "which can be seen from the first");
        }, (s, game) -> s.done());
    }

    /** Of the nine it knows it does the chosen one, on the last hop and no other. */
    private static void ends(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        for (Flourish f : Flourish.values()) s.fold().learns(s.p.getUUID(), f);
        GoatRecord g = s.goat(s.p);
        g.route.addAll(List.of(s.post.offset(2, 0, 0), s.post.offset(4, 0, 0), s.post.offset(4, 0, 2), s.post.offset(6, 0, 2)));
        g.best = 4;
        Tricks.of(s.server).chooses(g.id, Flourish.FLOAT);
        Kid kid = s.kid(g);
        s.stands(s.p, s.post.offset(1, -1, 1));
        List<Flourish> did = new ArrayList<>();
        List<BlockPos> to = new ArrayList<>();
        Follow.Game[] game = new Follow.Game[1];
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected() || helper.getTick() < 20) return;
            if (game[0] == null) {
                if (kid.busy() || !kid.onGround()) return;
                game[0] = Follow.starts(s.p, kid, false);
                return;
            }
            s.check(!game[0].over, "the game shouldn't end");
            if (kid.trick() != null && (to.isEmpty() || !to.getLast().equals(kid.standing()))) {
                did.add(kid.trick());
                to.add(kid.standing());
            }
            if (game[0].phase != Follow.Phase.FOLLOWS) return;
            s.check(did.equals(List.of(Flourish.FLOAT)) && to.equals(List.of(s.post.offset(6, 0, 2))), "it should float on to the last, and it did " + did + " on to " + to);
            s.done();
        });
    }

    /** Round one way, and back to where it began, and that's one perch. */
    private static void ring(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos a = s.post.offset(-3, 0, -1), b = s.post.offset(0, 0, -2), c = s.post.offset(1, 0, 1), d = s.post.offset(-2, 0, 2);
        for (BlockPos p : List.of(a, b, c, d)) s.block(p);
        GoatRecord g = s.goat(s.p);
        g.carried.add(Mark.WHEEL);
        g.worn.put(Mark.Place.HORNS, Mark.WHEEL);
        g.lead = Mark.Place.HORNS.ordinal();
        g.route.addAll(List.of(a, b, c, d));
        g.best = 3;
        g.route.removeLast();
        Kid kid = s.kid(g);
        s.stands(s.p, s.post.offset(5, -1, 5));
        Follow.Game game = Follow.starts(s.p, kid, false);
        s.check(game != null, "it should lead");
        game.route.add(d);
        g.best = 0;
        game.leads(true, false);
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected() || !s.p.onGround() || helper.getTick() % 8 != 0) return;
            s.check(!game.over, "the game shouldn't end");
            if (game.phase == Follow.Phase.FOLLOWS && game.next.isEmpty() && !kid.busy()) {
                s.check(game.run.route.equals(List.of(a, b, c, d, a)) && game.route.equals(List.of(a, b, c, d)), "it should come round to the first again, and it's " + game.run.route);
                // It gets out of their way there first.
                if (game.run.next == 0 && kid.standing().equals(a)) return;
                GoatGamesTests.jumps(s, game.run.route.get(game.run.next));
            } else if (game.phase == Follow.Phase.WATCHES) {
                s.check(g.best == 4, "four different perches, not " + g.best);
                s.done();
            }
        });
    }

    /** It hops only while nobody's moving about. */
    private static void hears(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        Kid kid = led(s, Mark.SCULKED);
        BlockPos on = s.post.offset(1, -1, 1);
        s.stands(s.p, on);
        Follow.Game game = Follow.starts(s.p, kid, false);
        int[] at = new int[1];
        boolean[] was = new boolean[1];
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected()) return;
            s.check(!game.over, "the game shouldn't end");
            int t = ++at[0];
            // Walks up and down for a while, and then does it sneaking.
            if (t < 100 || t > 160) s.p.snapTo(Vec3.atBottomCenterOf(on.above()).add(0.1 * (t % 2), 0, 0));
            s.p.setOnGround(true);
            s.p.setPose(t > 160 ? net.minecraft.world.entity.Pose.CROUCHING : net.minecraft.world.entity.Pose.STANDING);
            s.p.setShiftKeyDown(t > 160);
            if (kid.hopping() && !was[0]) s.check(t > 100, "it shouldn't hop while they walk, at " + t);
            was[0] = kid.hopping();
            if (t == 60) s.check(kid.playing() == Kid.Act.WATCH, "it should be listening");
            if (t == 160) s.check(game.route.size() > 0 && !kid.standing().equals(s.post.below()), "it should have gone on once they stood still");
            if (game.phase == Follow.Phase.FOLLOWS) s.done();
        });
    }

    // ---- What a whole route comes to ----

    /** As many perches as it would choose one after another, for somebody who has followed gaps of this width. */
    private static List<BlockPos> goes(Scene s, Mark mark, BlockPos from, int many, int reach, double proven) {
        List<BlockPos> route = new ArrayList<>(List.of(from));
        while (route.size() < many) {
            BlockPos at = route.getLast(), before = route.size() < 2 ? null : HopKind.way(route.get(route.size() - 2), at);
            List<BlockPos> could = Perches.styled(s.level, at, before, s.post, Follow.FOLD, reach, route, Set.of(), new Styles.Look(mark, route, s.post, null, proven, null), s.level.getRandom());
            s.check(!could.isEmpty(), "it should find another after " + route);
            route.add(could.getFirst());
        }
        return route;
    }

    private static List<Double> turns(List<BlockPos> route) {
        List<Double> out = new ArrayList<>();
        for (int k = 2; k < route.size(); k++) out.add(Styles.turn(HopKind.way(route.get(k - 2), route.get(k - 1)), HopKind.way(route.get(k - 1), route.get(k))));
        return out;
    }

    private static void shapes(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        BlockPos corner = s.post.offset(-6, 0, -6), side = s.post.offset(2, 0, 0);
        int crossed = 0, zigzags = 0;
        for (int k = 0; k < 100; k++) {
            List<BlockPos> ring = goes(s, Mark.WHEEL, side, 5, 4, 3);
            s.check(turns(ring).stream().allMatch(t -> t > 0), "a ring turns one way: " + turns(ring) + " over " + ring);
            List<BlockPos> zigzag = goes(s, Mark.STRUCK, corner, 5, 2, 2);
            List<Double> t = turns(zigzag);
            boolean sharp = true;
            for (int n = 1; n < t.size(); n++) sharp &= t.get(n) * t.get(n - 1) < 0;
            // Against the very edge there may be nothing on that side.
            if (sharp) zigzags++;
            List<BlockPos> dizzy = goes(s, Mark.DIZZY, side, 7, 4, 3);
            boolean crosses = false;
            for (int n = 3; n < dizzy.size(); n++) crosses |= Styles.crosses(dizzy.subList(0, n), dizzy.get(n - 1), dizzy.get(n));
            // Once in a great many there's no room for it.
            if (crosses) crossed++;
            List<BlockPos> brand = goes(s, Mark.GEVURAH, side, 5, 4, 3.2);
            for (int n = 1; n < brand.size(); n++) {
                double gap = HopKind.gap(brand.get(n - 1), brand.get(n));
                s.check(gap <= 3.21 && (n == 1 || gap >= HopKind.gap(brand.get(n - 2), brand.get(n - 1)) - 0.01), "no gap's shorter than the last: " + brand);
                if (n > 1) s.check(Math.abs(turns(brand).get(n - 2)) >= 45, "with a turn between them: " + turns(brand));
            }
            s.check(HopKind.gap(brand.get(3), brand.get(4)) > 2.9, "ending on the longest they've done: " + brand);
            List<BlockPos> quarters = goes(s, Mark.MALKUTH, side, 4, 4, 3);
            s.check(quarters.stream().map(q -> Styles.quarter(q, s.post)).distinct().count() == 4, "one in each quarter: " + quarters);
        }
        s.check(zigzags >= 95, "left and then right, but only " + zigzags + " of a hundred");
        s.check(crossed >= 95, "in seven perches it crosses its own path, but only in " + crossed + " of a hundred");
        s.done();
    }

    /** A whole fold of perches, with ground beyond it. A zigzag that comes to the edge of that turns round, and it's left and right all the way back. */
    private static void turns(GameTestHelper helper) {
        Scene s = new Scene(helper);
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) s.level.setChunkForced((s.post.getX() >> 4) + x, (s.post.getZ() >> 4) + z, true);
        // They only run once all the land round them is there.
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) s.level.getChunk((s.post.getX() >> 4) + x, (s.post.getZ() >> 4) + z);
        int wide = Follow.FOLD + 2;
        s.when(4000, "all of it's running", () -> s.level.isPositionEntityTicking(s.post.offset(-wide, 0, -wide)) && s.level.isPositionEntityTicking(s.post.offset(wide, 0, wide)), () -> {
            for (int x = -wide; x <= wide; x++) for (int z = -wide; z <= wide; z++) {
                s.block(s.post.offset(x, -1, z));
                for (int y = 0; y < 4; y++) s.level.setBlockAndUpdate(s.post.offset(x, y, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                if (x % 2 == 0 && z % 2 == 0) s.block(s.post.offset(x, 0, z));
            }
            int turned = 0;
            for (int k = 0; k < 50; k++) {
                List<BlockPos> route = goes(s, Mark.STRUCK, s.post.offset(-4, 0, -4), 20, 2, 2);
                List<Double> t = turns(route);
                for (int n = 1; n < t.size(); n++) {
                    double was = t.get(n - 1);
                    if (t.get(n) * was < 0) continue;
                    // Right at the edge there's sometimes no block left on that side.
                    List<BlockPos> been = route.subList(0, n + 2);
                    BlockPos at = been.getLast(), way = HopKind.way(been.get(n), at);
                    s.check(Perches.next(s.level, at, way, s.post, Follow.FOLD, 2, been, Set.of(), (Mark) null, s.level.getRandom()).stream()
                            .noneMatch(q -> Perches.raised(s.level, q) && Styles.turn(way, HopKind.way(at, q)) * was < 0 && Math.abs(Styles.turn(way, HopKind.way(at, q))) >= 30), "it could have gone to the other side after " + been.stream().map(q -> q.subtract(s.post)).toList());
                }
                BlockPos set = route.getFirst();
                for (int n = 2; n < route.size(); n++) if (route.get(n).distSqr(set) < route.get(n - 1).distSqr(set)) {
                    turned++;
                    break;
                }
            }
            s.check(turned == 50, "it should turn round every time, but only " + turned + " of 50 did");
            s.done();
        });
    }

    /** Over a hill, and over steps. */
    private static void hills(GameTestHelper helper) {
        Scene s = new Scene(helper);
        // As high as it's near the middle.
        for (int x = -6; x <= 6; x += 2) for (int z = -6; z <= 6; z += 2) for (int y = 0; y <= 3 - Math.max(Math.abs(x), Math.abs(z)) / 2; y++) s.block(s.post.offset(x, y, z));
        for (int k = 0; k < 20; k++) {
            List<BlockPos> arch = goes(s, Mark.TIFERET, s.post.offset(-6, 0, 0), 6, 4, 2);
            boolean over = false;
            for (int n = 1; n < arch.size(); n++) {
                int rise = arch.get(n).getY() - arch.get(n - 1).getY();
                if (!over && rise < 0) {
                    BlockPos top = arch.get(n - 1);
                    s.check(Perches.next(s.level, top, null, s.post, Follow.FOLD, Perches.MOST, arch.subList(0, n), Set.of(), (Mark) null, s.level.getRandom()).stream().allMatch(q -> q.getY() <= top.getY()), "not down while there's anything higher in reach: " + arch);
                }
                over |= rise < 0;
                s.check(over ? rise <= 0 : rise > 0, "up as far as it goes and then down: " + arch.stream().map(q -> q.subtract(s.post)).toList());
            }
            s.check(over, "it should have come down again: " + arch);
            List<BlockPos> pops = goes(s, Mark.BLASTED, s.post.offset(-6, 0, 0), 8, 4, 2);
            for (int n = 2; n < pops.size(); n++) s.check(pops.get(n).getY() != pops.get(n - 1).getY() || pops.get(n - 1).getY() != pops.get(n - 2).getY(), "never two level ones running: " + pops);
        }
        // What counts as green.
        BlockPos at = s.post.offset(7, 0, 7);
        s.block(at, net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
        s.check(!Styles.green(s.level, at), "grass by itself isn't");
        s.block(at, net.minecraft.world.level.block.Blocks.MOSS_BLOCK);
        s.check(Styles.green(s.level, at), "moss is");
        s.block(at);
        s.block(at.west(), net.minecraft.world.level.block.Blocks.OAK_LEAVES);
        s.check(Styles.green(s.level, at), "so are leaves beside it");
        s.done();
    }

    /** Follows whatever's led, and then leads one long hop. */
    private static void netzach(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        Kid kid = led(s, Mark.NETZACH);
        s.stands(s.p, s.post.offset(1, -1, 1));
        Follow.Game game = Follow.starts(s.p, kid, false);
        BlockPos[] to = new BlockPos[1];
        int[] was = new int[1];
        boolean[] fell = new boolean[1], again = new boolean[1];
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected() || !s.p.onGround()) return;
            s.check(!game.over, "the game shouldn't end");
            if (game.phase == Follow.Phase.COPIES) {
                fell[0] |= kid.flub() == 1;
                again[0] |= fell[0] && kid.flub() == 3;
            }
            if (helper.getTick() < 5 || helper.getTick() % 8 != 0) return;
            if (game.phase == Follow.Phase.FOLLOWS && to[0] == null && game.run.next < game.run.route.size()) GoatGamesTests.jumps(s, game.run.route.get(game.run.next));
            else if (game.phase == Follow.Phase.WATCHES && to[0] == null && game.next.isEmpty()) {
                was[0] = game.route.size();
                BlockPos on = Follow.support(s.p);
                for (BlockPos q : BlockPos.betweenClosed(on.offset(-4, 0, -4), on.offset(4, 0, 4)))
                    if (HopKind.gap(on, q) == 3 && Perches.stands(s.level, q) && Perches.raised(s.level, q) && Perches.within(q, s.post, Follow.FOLD) && !game.route.contains(q)) to[0] = q.immutable();
                s.check(to[0] != null, "there should be a long hop from " + on);
                GoatGamesTests.jumps(s, to[0]);
            } else if (to[0] != null && game.phase == Follow.Phase.FOLLOWS) {
                s.check(fell[0] && again[0], "it should fall short, and then try the same hop again at once");
                s.check(java.util.Arrays.stream(kid.goat().tries).sum() == 1, "which is no more practice than one try");
                s.check(game.route.size() == was[0] + 2, "it should add two, to " + was[0] + ": " + game.route);
                s.done();
            }
        });
    }

    // ---- What was led ----

    private static void joins(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos a = s.post.offset(-6, 0, 0), b = s.post.offset(-4, 0, 0), far = s.post.offset(1, 0, 0), aside = s.post.offset(-4, 0, 6), then = s.post.offset(-4, 0, 3), high = s.post.offset(-4, 2, -1);
        for (BlockPos p : List.of(a, b, far, aside, then, high)) s.block(p);
        GoatRecord g = s.goat(s.p);
        g.route.addAll(List.of(a, b));
        g.best = 2;
        Kid kid = s.kid(g);
        helper.runAfterDelay(10, () -> {
            Follow.Game game = Follow.starts(s.p, kid, false);
            s.check(HopKind.gap(b, far) == 4 && game.route.equals(List.of(a, b)), "it starts from what they've proved");
            game.joins(b, far);
            s.check(game.route.equals(List.of(a, b, far)), "a gap of four that was jumped from the last perch joins: " + game.route);
            game.route.removeLast();
            // Two up is a hop for a goat, and only somebody with help from a potion does it.
            game.joins(b, high);
            s.check(game.route.equals(List.of(a, b, high)), "so does anything they jumped from there that it can hop: " + game.route);
            game.leads(true, false);
            s.check(game.route.equals(List.of(a, b, high)), "and it stays: " + game.route);
            game.route.removeLast();
            // Led from somewhere else, that's out of reach from the end of the route.
            game.joins(then, aside);
            s.check(game.route.equals(List.of(a, b, then, aside)) || Perches.jumps(s.level, b, aside, Perches.MOST), "where they jumped from comes first, if it has to: " + game.route);
            game.joins(far, high);
            s.check(!game.route.contains(high), "nothing that can't be reached from the route joins: " + game.route);
            s.done();
        });
    }

    /** Moves somebody as their own game does, by telling the server where they are now, from one block to another in an arc. */
    static final class Mover {
        final ServerPlayer p;
        final Vec3 from, to;
        int at;

        Mover(ServerPlayer p, BlockPos to) {
            this.p = p;
            from = p.position();
            this.to = Vec3.atBottomCenterOf(to.above());
        }

        /** What a client answers when it's first put somewhere, which for these is nowhere at all: from anywhere else it would have come all that way. Until then nothing it says of where it is counts. */
        static void arrives(ServerPlayer p) {
            p.snapTo(Vec3.ZERO);
            p.connection.resetPosition();
            // That's in the ground.
            p.noPhysics = true;
            for (int id = 1; id < 5; id++) p.connection.handleAcceptTeleportPacket(new net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket(id, 0, 0, 0, 0, 0));
            p.noPhysics = false;
        }

        /** False once they're down. */
        boolean moves() {
            float t = ++at / 12f;
            Vec3 now = at >= 12 ? to : from.lerp(to, t).add(0, 4 * 1.2 * t * (1 - t), 0);
            p.connection.handleMovePlayer(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos(now, at >= 12, false));
            p.connection.handleClientTickEnd(net.minecraft.network.protocol.game.ServerboundClientTickEndPacket.INSTANCE);
            return at < 12;
        }
    }

    /** Nothing's told it that anybody jumped: it's the packets of somebody moving, and whatever Minecraft makes of them. */
    private static void flub(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        Mover.arrives(s.p);
        s.stands(s.p, s.post.offset(1, -1, 1));
        Follow.Game game = Follow.starts(s.p, kid, false);
        Mover[] mover = new Mover[1];
        BlockPos[] to = new BlockPos[1];
        boolean[] short_ = new boolean[1];
        Set<Kid.Act> seen = EnumSet.noneOf(Kid.Act.class);
        helper.onEachTick(() -> {
            s.check(!s.p.hasDisconnected(), "they shouldn't be thrown out for how they move");
            s.p.connection.tick();
            s.check(!game.over, "the game shouldn't end, in " + game.phase + " with them at " + s.p.position().subtract(Vec3.atBottomCenterOf(s.post)) + (s.p.isAlive() ? "" : ", dead"));
            if (game.phase == Follow.Phase.COPIES) {
                short_[0] |= kid.flub() == 1;
                seen.add(kid.playing());
            }
            if (mover[0] != null) {
                if (!mover[0].moves()) mover[0] = null;
                return;
            }
            if (helper.getTick() < 10 || helper.getTick() % 10 != 0) return;
            if (game.phase == Follow.Phase.FOLLOWS && to[0] == null && game.run.next < game.run.route.size()) mover[0] = new Mover(s.p, game.run.route.get(game.run.next));
            else if (game.phase == Follow.Phase.WATCHES && to[0] == null && game.next.isEmpty()) {
                s.check(g.best == 2, "two jumps by somebody's own feet are a notch, but best is " + g.best);
                BlockPos on = Follow.support(s.p);
                for (BlockPos q : BlockPos.betweenClosed(on.offset(-4, 0, -4), on.offset(4, 0, 4)))
                    if (HopKind.gap(on, q) == 3 && Perches.stands(s.level, q) && Perches.raised(s.level, q) && Perches.within(q, s.post, Follow.FOLD)) to[0] = q.immutable();
                s.check(to[0] != null, "there should be a long hop from " + on);
                mover[0] = new Mover(s.p, to[0]);
            } else if (to[0] != null && game.phase == Follow.Phase.WATCHES && !game.led.isEmpty())
                s.check(game.led.getFirst().to().equals(to[0]) && game.led.getFirst().kind() == HopKind.LONG, "it should have seen a long hop to " + to[0] + ", not " + game.led);
            else if (to[0] != null && game.phase == Follow.Phase.FOLLOWS) {
                s.check(short_[0] && (seen.contains(Kid.Act.FLUB_SIT) || seen.contains(Kid.Act.FLUB_SCRABBLE)), "the first try of a long one falls short, but it only did " + seen);
                s.check(g.tries[HopKind.LONG.ordinal()] == 1 && g.practised.equals(List.of(HopKind.LONG.ordinal())), "that's one try");
                s.done();
            }
        });
    }

    /** Flown, ridden or thrown there, or further than it could hop: it looks at them sideways, once, and learns nothing. A step is only a step. */
    private static void puzzles(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        BlockPos[] at = {s.post.offset(-6, -1, 0), s.post.offset(6, -1, 0)};
        s.stands(s.p, at[0]);
        Kid.Act tilts = Habits.pose("TILT", Kid.Act.SHAKE_HEAD);
        Follow.Game[] game = new Follow.Game[1];
        java.util.function.Consumer<Boolean> across = right -> s.stands(s.p, at[right ? 1 : 0]);
        Runnable flies = () -> {
            s.p.getAbilities().flying = true;
            game[0].tick();
            s.p.getAbilities().flying = false;
            across.accept(true);
        }, pearls = () -> {
            Follow.pearls(s.p);
            across.accept(false);
        }, leaps = () -> {
            Follow.jumped(s.p);
            across.accept(true);
        };
        s.when(300, "a game", () -> (game[0] = Follow.starts(s.p, kid, false)) != null, () -> {
            game[0].next.clear();
            game[0].phase(Follow.Phase.WATCHES);
            Runnable[] step = new Runnable[1];
            java.util.Iterator<Runnable> all = List.of(flies, pearls, leaps).iterator();
            java.util.function.BooleanSupplier quiet = () -> game[0].next.isEmpty() && !kid.busy() && kid.onGround();
            step[0] = () -> s.when(200, "it's watching", quiet, () -> {
                if (!all.hasNext()) {
                    s.stands(s.p, at[1].west());
                    helper.runAfterDelay(5, () -> {
                        s.check(kid.playing() != tilts && game[0].led.isEmpty(), "a step is nothing to wonder at");
                        Follow.stops(kid);
                        s.done();
                    });
                    return;
                }
                all.next().run();
                s.when(20, "it wonders at that", () -> kid.playing() == tilts, () -> {
                    s.check(game[0].led.isEmpty() && game[0].phase == Follow.Phase.WATCHES, "that was no hop to copy: " + game[0].led);
                    step[0].run();
                });
            });
            step[0].run();
        });
    }

    // ---- Trials ----

    private static void table(GameTestHelper helper) {
        Scene s = new Scene(helper);
        java.util.function.Predicate<HopKind> all = k -> true, none = k -> k == HopKind.PLAIN;
        for (int floor : Trial.TABLE.keySet()) s.check(floor == GoatRecord.HOME || Floors.CAMPED.contains(floor), "nobody camps on " + floor);
        for (int floor : Floors.CAMPED) {
            Trial t = Trial.of(floor);
            s.check(t != null && t.clean().isEmpty() == floor >= AbyssMap.TIFERET && t.sure().isEmpty() != t.clean().isEmpty(), "clean above, sure below, on " + floor);
            s.check(t.help() == (floor != AbyssMap.YESOD) && !t.asks().contains(HopKind.PLAIN), "help everywhere but at the last");
            s.check(t.missing(all, all).isEmpty() && t.passes(List.of(), null), "one that can do everything passes");
            s.check(t.missing(all, none).equals(List.copyOf(t.sure())) && t.missing(none, all).equals(List.copyOf(t.clean())), "it's short of just what it can't do");
        }
        s.check(Trial.of(AbyssMap.TIFERET).sure().size() == 1 && Trial.of(AbyssMap.NETZACH).sure().size() == 2 && Trial.of(AbyssMap.HOD).sure().size() == 3 && Trial.of(AbyssMap.YESOD).sure().size() == 4, "one more on each");
        s.check(Trial.of(GoatRecord.HOME).clean().size() == 2 && Trial.of(AbyssMap.KETER) == null && Trial.of(AbyssMap.MALKUTH) == null, "two at the fold, and none where there's no old goat");
        Trial two = Trial.of(AbyssMap.GEVURAH), last = Trial.of(AbyssMap.YESOD);
        s.check(two.missing(none, none).equals(List.of(HopKind.LONG, HopKind.TWIST)), "in order");
        s.check(two.passes(List.of(HopKind.TWIST), HopKind.TWIST) && !two.passes(List.of(HopKind.TWIST), null) && !two.passes(List.of(HopKind.TWIST), HopKind.LONG) && !two.passes(List.of(HopKind.LONG, HopKind.TWIST), HopKind.TWIST), "one kind can be shown");
        s.check(!last.passes(List.of(HopKind.UP), HopKind.UP), "but not at the last");
        // Whatever the blocks are like, everything's asked for, once.
        for (int n = 2; n < 8; n++) {
            List<BlockPos> flat = new ArrayList<>();
            for (int k = 0; k < n; k++) flat.add(s.post.offset(k * 2, k == 1 ? 1 : 0, 0));
            for (Trial t : Trial.TABLE.values()) {
                List<Attempt.Step> steps = Attempt.steps(flat, t);
                s.check(steps.stream().filter(Attempt.Step::asked).map(Attempt.Step::kind).sorted().toList().equals(List.copyOf(t.asks())), "asked for " + steps + " of " + t);
                s.check(steps.stream().map(Attempt.Step::to).distinct().toList().equals(flat), "over the whole route");
            }
        }
        s.done();
    }

    private enum Trying { ALONE, SHOWN, TWO_SHORT, NO_HELP, LEFT, GONE }

    /** The old goat goes from perch to perch, and somebody's own goat after it. */
    private static void trial(GameTestHelper helper, Trying how) {
        Scene s = new Scene(helper);
        s.perches();
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        s.stands(s.p, s.post.offset(1, -1, 1));
        s.check(OldGoat.comes(s.fold(), s.p, g.post), "the old goat should come");
        GoatRecord old = OldGoat.of(s.fold(), s.p.getUUID());
        List<BlockPos> route = new ArrayList<>();
        for (int x = -4; x <= 4; x += 2) route.add(s.post.offset(x, 0, -4));
        route.add(s.post.offset(4, 0, -2));
        List<Attempt.Outcome> out = new ArrayList<>();
        Set<BlockPos> been = new HashSet<>();
        Set<Kid.Act> seen = EnumSet.noneOf(Kid.Act.class);
        Attempt[] a = new Attempt[1];
        boolean shown = how == Trying.SHOWN || how == Trying.TWO_SHORT;
        Trial trial = new Trial(Set.of(HopKind.UP, HopKind.LONG), Set.of(), how != Trying.NO_HELP);
        // Up is the one it can't do, and long as well if it's two short.
        int[] tries = {0, how == Trying.ALONE ? 7 : 2, how == Trying.TWO_SHORT ? 1 : 7, 0, 0};
        System.arraycopy(tries, 0, g.tries, 0, tries.length);
        s.when(400, "they're both here", () -> {
            Kid leader = OldGoat.body(s.p);
            if (leader == null || leader.idle.going() || leader.busy() || !leader.onGround() || kid.busy() || !kid.onGround()) return false;
            Follow.stops(leader);
            Follow.stops(kid);
            old.route.clear();
            old.route.addAll(route);
            a[0] = Attempt.starts(s.p, kid, leader, trial, k -> k == HopKind.PLAIN || g.tries[k.ordinal()] >= HopKind.CLEAN, k -> false, out::add);
            return a[0] != null;
        }, () -> {
            Kid leader = a[0].leader;
            s.check(Follow.starts(s.p, leader, false) == null && Follow.starts(s.p, kid, false) == null && Attempt.starts(s.p, kid, leader, trial, k -> true, k -> true, out::add) == null, "one thing at a time");
            java.util.function.BooleanSupplier over = () -> {
                if (!kid.hopping()) been.add(kid.standing());
                seen.add(kid.playing());
                return !out.isEmpty();
            };
            Runnable ends = () -> s.when(1200, "it's over", over, () -> {
                Attempt.End end = switch (how) {
                    case ALONE, SHOWN -> Attempt.End.PASSED;
                    case TWO_SHORT, NO_HELP -> Attempt.End.FAILED;
                    case LEFT, GONE -> Attempt.End.GIVEN_BACK;
                };
                s.check(out.size() == 1 && out.getFirst().end() == end && Attempt.of(s.p) == null, "it should be " + end + ", not " + out);
                s.check(java.util.Arrays.equals(g.tries, tries) && g.practised.isEmpty() && g.best == 0 && g.route.isEmpty(), "none of that was practice");
                s.check(!(kid.heldBy() instanceof Attempt) && !(leader.heldBy() instanceof Attempt), "they should be let go");
                if (end == Attempt.End.PASSED) s.check(been.containsAll(route), "it should have been to all of them, not only " + been);
                if (end == Attempt.End.FAILED) {
                    s.check(out.getFirst().stopped() == (how == Trying.NO_HELP ? HopKind.UP : HopKind.LONG), "stopped by the wrong one: " + out);
                    s.check(seen.contains(Kid.Act.FLUB_SIT) || seen.contains(Kid.Act.FLUB_SCRABBLE), "it should flub, but it only did " + seen);
                }
                if (end != Attempt.End.GIVEN_BACK) s.check(seen.contains(Kid.Act.PROUD), "it's pleased with itself either way");
                if (how == Trying.ALONE || how == Trying.NO_HELP) s.check(!seen.contains(Kid.Act.INVITE), "it shouldn't have looked for help");
                s.done();
            });
            if (how == Trying.ALONE || how == Trying.NO_HELP) {
                ends.run();
                return;
            }
            s.when(600, "it looks back", () -> {
                over.getAsBoolean();
                return a[0].waits != null && kid.playing() == Kid.Act.INVITE;
            }, () -> {
                s.check(a[0].waits == HopKind.UP && out.isEmpty(), "it's up that it can't do, not " + a[0].waits);
                if (how == Trying.LEFT) s.p.snapTo(Vec3.atBottomCenterOf(s.post.offset(Follow.LEAVES + 2, 0, 0)));
                if (how == Trying.GONE) s.fold().views.gone(g.id);
                if (!shown) {
                    ends.run();
                    return;
                }
                // Up on to something, but too far off to see. Then a wrong one near by. Then the right one.
                jumps(s, s.post.offset(5, -1, 6), s.post.offset(6, 0, 6));
                helper.runAfterDelay(80, () -> {
                    s.check(a[0].waits == HopKind.UP, "it can't have seen that");
                    jumps(s, s.post.offset(-1, -1, -1), s.post.offset(-5, -1, -1));
                });
                helper.runAfterDelay(180, () -> {
                    s.check(a[0].waits == HopKind.UP, "that was another kind");
                    jumps(s, s.post.offset(-3, -1, -3), s.post.offset(-4, 0, -2));
                });
                helper.runAfterDelay(184, () -> {
                    s.check(a[0].waits == null && a[0].helped == HopKind.UP, "that's how");
                    ends.run();
                });
            });
        });
    }

    /** Somebody walks to one block, and jumps from there to another. */
    private static void jumps(Scene s, BlockPos from, BlockPos to) {
        s.stands(s.p, from);
        s.helper.runAfterDelay(2, () -> {
            Attempt.jumped(s.p);
            s.stands(s.p, to);
        });
    }

    // ---- Growing up ----

    /** One that took the bell at a record of three, sure of its long hops, and the kid that came of it. */
    private static GoatRecord[] line(Scene s) {
        GoatRecord g = s.goat(s.p);
        g.grew = true;
        g.family.horns = g.family.own = HopKind.LONG.ordinal();
        g.tries[HopKind.LONG.ordinal()] = GoatRecord.SURE_OWN;
        g.tries[HopKind.UP.ordinal()] = HopKind.CLEAN;
        g.carried.add(Mark.BURNED);
        g.worn.put(Mark.BURNED.place, Mark.BURNED);
        g.lead = Mark.BURNED.place.ordinal();
        g.best = 12;
        GoatRecord kid = s.fold().bells(s.p, g);
        s.check(kid != null, "it should take the bell");
        return new GoatRecord[] {g, kid};
    }

    private static void fixed(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord[] line = line(s);
        GoatRecord g = line[0], kid = line[1];
        s.check(kid.practised.isEmpty() && kid.tries[HopKind.LONG.ordinal()] == 5 && !kid.setsHorns(), "what it was born with is no practice");
        int[] was = g.tries.clone();
        for (HopKind k : HopKind.values()) k.tries(g);
        s.check(java.util.Arrays.equals(was, g.tries) && g.practised.isEmpty(), "with the bell on it learns no more");
        for (int k = 0; k < 2; k++) HopKind.LONG.tries(kid);
        s.check(kid.tries[HopKind.LONG.ordinal()] == 7 && kid.clean(HopKind.LONG) && kid.practised.size() == 2, "its kid does, from its sixth try on");
        Trial exam = Trial.of(g);
        s.check(exam.sure().equals(Set.of(HopKind.LONG)) && exam.clean().isEmpty() && exam.help(), "it asks its kid for what it's sure of itself: " + exam);
        s.check(!exam.missing(kid::clean, kid::sure).isEmpty(), "which the kid can't do yet");
        kid.tries[HopKind.LONG.ordinal()] = GoatRecord.SURE_REACH;
        s.check(exam.missing(kid::clean, kid::sure).isEmpty(), "and now it can");
        s.done();
    }

    /** Follows whatever it leads without a mistake, for as long as the game goes on. */
    private static void follows(Scene s, Follow.Game game) {
        if (game.over || s.p.hasDisconnected()) return;
        if (s.p.onGround() && Follow.game(s.p) == game && game.phase == Follow.Phase.FOLLOWS && game.next.isEmpty() && game.run.next < game.run.route.size()) GoatGamesTests.jumps(s, s.p, game.run.route.get(game.run.next));
        s.helper.runAfterDelay(8, () -> follows(s, game));
    }

    private static void horns(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        GoatRecord g = s.goat(s.p);
        g.grew = true;
        for (int k = 0; k < 40; k++) g.practised.add(HopKind.DROP.ordinal());
        Kid kid = s.kid(g);
        s.p.snapTo(Vec3.atBottomCenterOf(s.post.offset(1, 0, 1)));
        s.when(200, "it's down", () -> !kid.busy() && kid.onGround(), () -> {
            Follow.stops(kid);
            Follow.Game game = Follow.starts(s.p, kid, false);
            s.check(game != null && !kid.hornsSet(), "it should lead, with only buds");
            follows(s, game);
            s.when(1200, "its horns come in", () -> g.family.horns != Family.NONE && kid.hornsSet(), () -> {
                s.check(g.family.horns == HopKind.DROP.ordinal() && g.best >= 2 && kid.hornsSet() && kid.horns() == HopKind.DROP.ordinal(), "the way it hops most, and they show: " + g.family.horns);
                s.done();
            });
        });
    }

    private static void ripens(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.lamps();
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        Lick.takes(s.p, kid, g, Mark.BURNED, false);
        for (int k = 0; k < 9; k++) Lick.takes(s.p, kid, g, Mark.BURNED, false);
        s.check(g.ripeness(Mark.BURNED) == 0 && g.family.licks.getOrDefault(Mark.BURNED, 1) == 1, "near home it only flares");
        for (int n = 2; n <= 12; n++) {
            Lick.takes(s.p, kid, g, Mark.BURNED, true);
            s.check(g.ripeness(Mark.BURNED) == (n < 4 ? 0 : n < 12 ? 1 : 2), "ripe " + g.ripeness(Mark.BURNED) + " at " + n);
        }
        s.check(kid.ripe(Mark.BURNED.place) == 2, "its body shows it");
        Lick.takes(s.p, kid, g, Mark.WHEEL, false);
        Lick.takes(s.p, kid, g, Mark.WHEEL, true);
        s.check(g.ripeness(Mark.WHEEL) == 1, "the rare ones are quicker");
        // What it wears of that.
        s.p.snapTo(Vec3.atBottomCenterOf(s.post.offset(1, 0, 1)));
        int fire = Mark.BURNED.ordinal();
        s.check(Card.shown(s.p, kid, fire, 1) && g.worn(Mark.BURNED) == 1 && kid.ripe(Mark.BURNED.place) == 1, "it's worn as its owner likes it");
        s.check(!Card.shown(s.p, kid, Mark.WHEEL.ordinal(), 2) && !Card.shown(s.p, kid, Mark.FELL.ordinal(), 0) && !Card.shown(s.p, kid, fire, -1) && !Card.shown(s.p, kid, 99, 0), "but only as ripe as it is, and only what it has");
        ServerPlayer other = s.player();
        other.snapTo(Vec3.atBottomCenterOf(s.post.offset(1, 0, 1)));
        s.check(!Card.shown(other, kid, fire, 0) && g.worn(Mark.BURNED) == 1, "nobody else has a say");
        s.check(Card.shown(s.p, kid, fire, 2) && g.family.stage.isEmpty(), "and the ripest is no choice");
        // What it takes when more than one is waiting.
        Kept.waits(s.p, new Kept.Trouble(Mark.BURNED, true, 0, 0, true));
        Kept.waits(s.p, new Kept.Trouble(Mark.WHEEL, false, 3, 0, true));
        s.check(Lick.pick(s.p, g) == Mark.WHEEL, "sooner one that can still ripen than a worse one that can't: " + Lick.pick(s.p, g));
        Kept.waits(s.p, new Kept.Trouble(Mark.FELL, false, 3, 0, false));
        s.check(Lick.pick(s.p, g) == Mark.FELL, "and what it hasn't had before all");
        s.fold().ripens(false);
        s.check(g.ripeness(Mark.BURNED) == 0 && g.worn(Mark.BURNED) == 0, "switched off there's none of it");
        s.fold().ripens(true);
        s.done();
    }

    private static Styles.Look ripe(Mark mark, List<BlockPos> route, Scene s, int stage) {
        return new Styles.Look(mark, route, s.post, Vec3.atBottomCenterOf(s.post.offset(5, 1, 5)), 3, HopKind.LONG, new BlockPos(3, 0, 0), stage);
    }

    private static void more(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        s.block(s.post.offset(2, 1, 2));
        s.block(s.post.offset(2, 1, 4));
        s.block(s.post.offset(-1, 0, 2), net.minecraft.world.level.block.Blocks.OAK_FENCE);
        List<BlockPos> route = List.of(s.post.offset(-4, 0, 0), s.post.offset(-2, 0, 0), s.post.offset(-2, 0, 2));
        BlockPos from = route.getLast(), before = new BlockPos(0, 0, 2);
        for (Mark mark : Mark.values()) {
            // However ripe, it chooses among the same perches: those that can be jumped to. None of them is a place it couldn't have gone before.
            Set<BlockPos> all = null;
            for (int stage = 0; stage < 3; stage++) {
                Set<BlockPos> could = Set.copyOf(Perches.styled(s.level, from, before, s.post, Follow.FOLD, Perches.LEAST, route, Set.of(), ripe(mark, route, s, stage), s.level.getRandom()));
                s.check(!could.isEmpty() && could.stream().allMatch(q -> Perches.jumps(s.level, from, q, Perches.LEAST)), mark + " should have somewhere to go, that anybody can");
                if (all != null && mark != Mark.STRUCK) s.check(all.containsAll(could) || could.containsAll(all), mark + " has other perches when it's ripe");
                all = could;
            }
        }
        // One more, of what each asks for.
        BlockPos high = s.post.offset(2, 1, 2), low = s.post.offset(2, -2, 2);
        s.check(gains(s, Mark.FELL, high, low, null, List.of(high)) > 0 && gains(s, Mark.BINAH, high, low, null, List.of(high)) > 0, "further down");
        s.check(gains(s, Mark.SHOT, s.post.offset(-4, 0, 0), s.post.offset(0, 0, 0), null, List.of(s.post.offset(-4, 0, 0))) > 0, "further");
        List<BlockPos> climb = List.of(s.post.offset(-6, 0, 0), s.post.offset(-4, 0, 0), s.post.offset(-4, 1, 2));
        s.check(gains(s, Mark.BLASTED, climb.getLast(), s.post.offset(-4, 1, 4), null, climb) < 0, "two up after each level one");
        s.check(gains(s, Mark.GEVURAH, from, s.post.offset(2, 0, 2), before, route) > 0, "sharper corners");
        s.check(gains(s, Mark.STRUCK, from, s.post.offset(-1, 0, 4), before, route) < 0, "and no blunt ones");
        s.check(gains(s, Mark.PRICKED, s.post.offset(-4, 0, 2), s.post.offset(-2, 0, 4), null, List.of(s.post.offset(-4, 0, 2))) > 0, "to where there's another fence");
        s.check(gains(s, Mark.HOD, from, from.offset(3, 0, 0), before, route) > 0, "more like theirs");
        s.check(gains(s, Mark.MALKUTH, from, s.post.offset(-4, 0, 4), before, route) > 0, "further out");
        s.check(Styles.round(2) == Styles.ROUND + 2, "a bigger ring");
        s.done();
    }

    /** What a hop is worth more to it with its mark at its ripest. */
    private static double gains(Scene s, Mark mark, BlockPos from, BlockPos to, BlockPos before, List<BlockPos> route) {
        return Styles.likes(s.level, from, to, before, ripe(mark, route, s, 2)) - Styles.likes(s.level, from, to, before, ripe(mark, route, s, 0));
    }

    private static void admired(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord a = s.goat(s.p), b = s.goat(s.p);
        s.p.snapTo(Vec3.atBottomCenterOf(s.post.offset(6, 0, 6)));
        Kid one = s.kid(a), other = s.kid(b);
        s.when(190, "one of them watches the other", () -> one.distanceTo(other) <= 4 && Habits.admired(one), () -> {
            s.check(other.heldBy() instanceof GoatHabits.Routine r && r.name.equals("admires") && one.heldBy() == null, "it's the other that watches");
            s.done();
        });
    }

    /** Its owner follows a goat that leads its own route, and somebody younger steps up. */
    private static void tried(GameTestHelper helper, boolean elder) {
        Scene s = new Scene(helper);
        s.perches();
        GoatRecord[] line = elder ? line(s) : new GoatRecord[] {null, s.goat(s.p)};
        GoatRecord g = line[1];
        java.util.Arrays.fill(g.tries, 1, GoatRecord.KINDS, elder ? GoatRecord.SURE_REACH : HopKind.CLEAN);
        int[] tries = g.tries.clone();
        List<BlockPos> route = new ArrayList<>();
        for (int x = -4; x <= 4; x += 2) route.add(s.post.offset(x, 0, -4));
        s.stands(s.p, s.post.offset(1, -1, 1));
        if (elder) line[0].route.addAll(route);
        else s.check(OldGoat.comes(s.fold(), s.p, g.post), "the old goat should come");
        GoatRecord leads = elder ? line[0] : OldGoat.of(s.fold(), s.p.getUUID());
        Follow.Game[] game = new Follow.Game[1];
        s.when(600, "it leads", () -> {
            s.fold().views.pass(s.server);
            Kid kid = Lick.body(s.fold(), g.id), leader = elder ? Lick.body(s.fold(), leads.id) : OldGoat.body(s.p);
            if (kid == null || leader == null || leader.idle.going() || leader.busy() || !leader.onGround() || kid.busy() || !kid.onGround()) return false;
            Follow.stops(leader);
            Follow.stops(kid);
            if (leader.heldBy() instanceof GoatHabits.Routine r) r.ends();
            if (!elder) {
                leads.route.clear();
                leads.route.addAll(route);
                leads.best = route.size();
            }
            game[0] = Follow.starts(s.p, leader, false);
            return game[0] != null;
        }, () -> {
            s.check(game[0].route.equals(route), "its own route, all of it: " + game[0].route);
            follows(s, game[0]);
            s.when(1200, "the young one tries", () -> Attempt.of(s.p) != null, () -> {
                s.check(Attempt.of(s.p).kid.goat() == g, "it should be the young one");
                s.when(1200, "it's over", () -> Attempt.of(s.p) == null, () -> {
                    if (elder) s.check(g.family.patches.getLast().stitched() && g.beads.isEmpty() && leads.route.equals(route) && leads.best == 12, "a gold stitch round its mother's patch, and she's as she was");
                    else s.check(g.passed(0) && g.beads.equals(List.of(-1)) && leads.post == null, "a bead of bone, once, and then the old one goes: " + g.beads);
                    s.check(java.util.Arrays.equals(tries, g.tries) && g.practised.isEmpty(), "and none of it was practice");
                    s.done();
                });
            });
        });
    }

    private static void camp(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        s.stands(s.p, s.post.offset(1, -1, 1));
        GoatRecord g = s.goat(s.p);
        g.tries[HopKind.LONG.ordinal()] = 2;
        Kid kid = s.below(g, AbyssMap.CHOKMAH);
        GoatRecord old = Elders.of(s.fold(), AbyssMap.CHOKMAH);
        s.when(300, "they're both at the camp", () -> {
            s.fold().views.pass(s.server);
            return Elders.body(s.p) != null && !kid.busy() && kid.onGround();
        }, () -> s.when(600, "it's tried", () -> {
            if (Follow.game(s.p) instanceof Follow.Game f) Follow.stops(f.kid);
            return Attempt.of(s.p) != null || Trials.below(s.p, kid, Elders.body(s.p));
        }, () -> {
            s.check(Attempt.of(s.p).kid == kid, "somebody's own goat tries, not the old one");
            // They leave in the middle of it, and come back.
            Attempt.stops(s.p);
            s.when(100, "it's over", () -> Attempt.of(s.p) == null, () -> s.when(600, "it's given back", () -> {
                if (Follow.game(s.p) instanceof Follow.Game f) Follow.stops(f.kid);
                return Attempt.of(s.p) != null || Trials.below(s.p, kid, Elders.body(s.p));
            }, () -> {
                // Too much for it, for nobody shows it how.
                Attempt a = Attempt.of(s.p);
                s.when(1500, "it asks", () -> a.waits == HopKind.LONG, () -> {
                    // Along the floor between the perches, as near it as that can be.
                    BlockPos by = java.util.stream.IntStream.of(-5, -3, -1, 1, 3, 5).boxed().flatMap(z -> java.util.stream.IntStream.of(-5, -3, -1, 1).mapToObj(x -> s.post.offset(x, -1, z))).min(java.util.Comparator.comparingDouble(q -> q.offset(4, 0, 0).distSqr(kid.standing()) + q.distSqr(kid.standing()))).orElseThrow();
                    jumps(s, by, by.offset(4, 0, 0));
                    s.when(1500, "it's over", () -> Attempt.of(s.p) == null, () -> {
                        s.check(g.passed(AbyssMap.CHOKMAH) && g.beads.equals(List.of(-1)), "with help it passes, for a bead of bone: " + g.beads);
                        s.check(!Trials.below(s.p, kid, Elders.body(s.p)) && old.old, "and that was it for this dive");
                        s.done();
                    });
                });
            }));
        }));
    }

    private static void family(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord[] line = line(s);
        GoatRecord mother = line[0], kid = line[1];
        List<GoatNet.Hops> all = Page.page(s.p, true).goats();
        GoatNet.Hops m = all.stream().filter(h -> h.id().equals(mother.id)).findFirst().orElseThrow(), k = all.stream().filter(h -> h.id().equals(kid.id)).findFirst().orElseThrow();
        int far = HopKind.LONG.ordinal() - 1, up = HopKind.UP.ordinal() - 1;
        s.check(m.elder() == 2 && m.known().get(far) == GoatNet.FULL && m.known().get(up) == GoatNet.FULL && m.sure() == 1 << far && m.line().isEmpty(), "sure of one, clean at the other: " + m);
        s.check(k.elder() == 0 && k.known().get(far) < GoatNet.FULL / 2 && k.known().get(up) > GoatNet.FULL / 2 && k.sure() == 1 << far && k.line().equals(List.of(Mark.BURNED.ordinal() * 2)) && k.stopped() == -1, "its kid has further to go: " + k);
        s.fold().stitches(kid);
        s.check(Page.goats(s.p).stream().anyMatch(h -> h.line().equals(List.of(Mark.BURNED.ordinal() * 2 + 1))), "a stitched patch shows");
        ServerPlayer other = s.player();
        s.check(!Page.stands(other, mother.id, false) && mother.family.stands, "nobody else has a say in who stands");
        s.check(!Page.stands(s.p, kid.id, true) && !Page.stands(s.p, UUID.randomUUID(), true), "nor does it go for one without the bell");
        s.check(Page.stands(s.p, mother.id, false) && !mother.family.stands && Page.stands(s.p, mother.id, true) && mother.family.stands, "her owner sends her in, and has her out again");
        mother.floor = AbyssMap.BINAH;
        s.check(!Page.stands(s.p, mother.id, false) && mother.family.stands, "one that's away keeps her place");
        mother.floor = GoatRecord.HOME;
        s.done();
    }
}
