package darktorch.garden.goat;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssMap;
import darktorch.garden.goat.GoatGamesTests.Instance;
import darktorch.garden.goat.GoatGamesTests.Scene;
import java.util.ArrayList;
import java.util.EnumSet;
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
            kid.play(Kid.Act.IDLE);
            helper.runAfterDelay(2, () -> {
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
}
