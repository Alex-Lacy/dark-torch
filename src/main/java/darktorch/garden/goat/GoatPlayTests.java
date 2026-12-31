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
            for (Mark mark : PICKY) add(e, "style_" + mark.getSerializedName(), 60, h -> style(h, mark));
            for (Mark mark : List.of(Mark.MAULED, Mark.THROWN, Mark.FROZEN, Mark.SCULKED, Mark.DAAT)) add(e, "style_" + mark.getSerializedName(), 900, h -> manner(h, mark));
            add(e, "every_style_leads_a_whole_route", 1500, GoatPlayTests::whole);
            add(e, "netzach_adds_two_and_tries_again", 2400, GoatPlayTests::netzach);
            add(e, "a_pretended_perch_is_a_miss", 40, GoatPlayTests::wrong);
            add(e, "a_block_that_was_really_jumped_joins", 60, GoatPlayTests::joins);
            add(e, "a_flub_from_a_real_jump", 1500, GoatPlayTests::flub);
            add(e, "the_page_keeps_troubles_to_yourself", 40, GoatPlayTests::page);
        });
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("garden_goat_play_" + name));
        event.registerTest(DarkTorchMod.id("garden_goat_play_" + name), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks, 0, true, Rotation.NONE, false, 1, 1, false, 8), name, body));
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
        Kept.waits(q, new Kept.Trouble(Mark.FELL, true, 0, 0));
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
        List<BlockPos> led = List.of();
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
                s.level.setBlockAndUpdate(side, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                good = side.below();
                bad = on;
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
            case DARK, TIFERET -> {
                // A roof over one of them.
                for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = 3; y <= 4; y++) s.block(on.offset(x, y, z));
                for (int y = 1; y <= 2; y++) for (int z = -1; z <= 1; z++) s.block(on.offset(1, y, z));
                good = mark == Mark.DARK ? on : side;
                bad = mark == Mark.DARK ? side : on;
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
                led = List.of(new BlockPos(0, 0, 3));
            }
            default -> throw new IllegalStateException("no such style: " + mark);
        }
        Styles.Look look = new Styles.Look(mark, first, 3, who, proven, led);
        BlockPos start = from, one = good, other = bad;
        // The light has to settle under a roof first.
        helper.runAfterDelay(20, () -> {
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
        Set<BlockPos> stood = new HashSet<>();
        int[] spots = new int[1], slides = new int[1];
        boolean[] was = new boolean[1];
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
            if (!kid.hopping()) stood.add(on[0] = kid.standing());
            if (g.phase == Follow.Phase.OFFERS && g.next.isEmpty() && !kid.busy()) g.accepts();
            if (g.phase != Follow.Phase.FOLLOWS) return;
            s.check(g.route.size() == 2, "it should have led two perches: " + g.route);
            switch (mark) {
                case MAULED -> s.check(spots[0] >= 1, "it should pretend to hop before it does");
                case THROWN -> s.check(seen.contains(Kid.Act.BUTT), "it should butt the air");
                case FROZEN -> s.check(slides[0] >= 1, "it should slide the last block on to one of " + g.route);
                case SCULKED -> s.check(!seen.contains(Kid.Act.INVITE) && kid.isSilent(), "it shouldn't stamp, or make a sound");
                default -> {
                    s.check(g.wrong != null && stood.contains(g.wrong) && !g.route.contains(g.wrong), "it should have stood on one that's not in the route, " + g.wrong);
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
        BlockPos a = new BlockPos(0, 0, 0), b = new BlockPos(3, 0, 0), c = new BlockPos(0, 0, 3);
        Follow.Run run = new Follow.Run(List.of(a, b), c);
        boolean right = run.stands(a, false, true) == Follow.Run.Step.NEXT && run.stands(c, false, false) == Follow.Run.Step.MISS;
        run = new Follow.Run(List.of(a, b));
        right &= run.stands(a, false, true) == Follow.Run.Step.NEXT && run.stands(c, true, true) == Follow.Run.Step.NOTHING;
        if (!right) throw helper.assertionException(net.minecraft.network.chat.Component.literal("only the pretended one is a miss"));
        helper.succeed();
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
}
