package darktorch.garden.yard;

import static darktorch.garden.yard.YardToysTests.add;
import static darktorch.garden.yard.YardToysTests.after;
import static darktorch.garden.yard.YardToysTests.check;
import static darktorch.garden.yard.YardToysTests.each;
import static darktorch.garden.yard.YardToysTests.gone;
import static darktorch.garden.yard.YardToysTests.looks;
import static darktorch.garden.yard.YardToysTests.on;
import static darktorch.garden.yard.YardToysTests.player;
import static darktorch.garden.yard.YardToysTests.set;
import static darktorch.garden.yard.YardToysTests.then;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Two players in one yard (The Yard, section 14): what's only its owner's to do, and what anybody may. Registered with {@link YardToysTests}. */
final class YardTwoTests {
    private YardTwoTests() {}


    static void register(RegisterGameTestsEvent event) {
        two(event, "two_a_visitor_pats_and_nothing_more", 300, YardTwoTests::pats);
        two(event, "two_a_visitor_plays_the_hoop", 2400, YardTwoTests::hoop);
        two(event, "two_a_visitors_misses_cost_nothing", 2400, YardTwoTests::misses);
        two(event, "two_a_visitor_starts_statues", 1200, YardTwoTests::statues);
        two(event, "two_field_day_is_the_owners", 1200, YardTwoTests::pennant);
        two(event, "two_plates_are_the_owners_to_offer", 200, YardTwoTests::plates);
        two(event, "two_only_the_owner_asks_by_using_things", 400, YardTwoTests::asks);
        two(event, "two_anybody_flattens_a_castle", 200, YardTwoTests::castle);
        two(event, "two_what_a_stranger_can_break", 200, YardTwoTests::breaks);
        two(event, "two_nobody_plays_when_the_owner_has_gone", 400, YardTwoTests::away);
        two(event, "two_a_guest_takes_one_trick_home", 2400, YardTwoTests::guest);
        add(event, "two_field_days_at_once", 1600, YardTwoTests::days);
        add(event, "two_yards_side_by_side", 300, YardTwoTests::beside);
    }

    private static void two(RegisterGameTestsEvent event, String name, int ticks, java.util.function.BiConsumer<GameTestHelper, Setup> body) {
        add(event, name, ticks, (helper, at) -> {
            YardFieldTests.Yards y = YardFieldTests.yard(helper, at, 0);
            y.pennant().discard();
            ServerPlayer v = player(helper, on(at, 4, 0, -2));
            after(helper, 25, () -> {
                for (Life l : y.all()) check(helper, l.owner.equals(y.p().getUUID()) && lives(helper).body(l).awake(), "they're hers, and up");
                body.accept(helper, new Setup(helper.getLevel(), at, y, v));
            });
        });
    }

    /** @param p whose yard it is @param v who's only visiting */
    private record Setup(ServerLevel level, BlockPos at, YardFieldTests.Yards y, ServerPlayer v) {
        ServerPlayer p() {
            return y.p();
        }

        Life life(int n) {
            return y.all().get(n);
        }

        YardChild child(int n) {
            return Lives.of(level.getServer()).body(life(n));
        }

        void ends(GameTestHelper helper) {
            gone(v);
            y.ends(helper);
        }
    }

    private static Lives lives(GameTestHelper helper) {
        return Lives.of(helper.getLevel().getServer());
    }

    private static void still(Setup s) {
        for (int i = 0; i < 3; i++) s.child(i).startsSoon(List.of(Steps.doing(Acts.SIT, 4000, null)));
    }

    private static void pats(GameTestHelper helper, Setup s) {
        YardChild c = s.child(1);
        then(helper, () -> c.stops(), () -> {
            c.interact(s.v, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, c.playing() == YardChild.Play.GAME, "she likes a pat from anybody");
            int lean = s.life(1).lean, notches = s.life(1).notches;
            for (var item : List.of(Items.BUCKET, Items.OAK_LOG, Items.OAK_LEAVES, Items.NAME_TAG, Items.LEAD)) {
                s.v.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                for (int i = 0; i < 3; i++) c.interact(s.v, InteractionHand.MAIN_HAND, Vec3.ZERO);
                check(helper, s.v.getMainHandItem().is(item) && s.v.getMainHandItem().getCount() == 1, "she won't have " + item);
            }
            s.v.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            check(helper, s.life(1).lean == lean && s.life(1).notches == notches && s.life(1).gifts(Part.BUCKET) == 0 && c.getCustomName() == null && !c.isLeashed(), "and nothing's come of it");
            s.v.setShiftKeyDown(true);
            c.interact(s.v, InteractionHand.MAIN_HAND, Vec3.ZERO);
            BlockPos plinth = s.life(1).home.pos();
            var hit = new BlockHitResult(Vec3.atCenterOf(plinth), Direction.UP, plinth, false);
            s.v.gameMode.useItemOn(s.v, s.level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, hit);
            check(helper, s.life(1).where() == Life.Where.HOME && Carry.looks(s.v) == null && s.level.getBlockState(plinth).is(Yard.PLINTH.get()), "nor lifted, nor her plinth");
            s.v.setShiftKeyDown(false);
            s.v.gameMode.useItemOn(s.v, s.level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, hit);
            check(helper, s.life(1).worn(Part.Place.HEAD) == Part.LEAF_HAT, "nor what she wears changed");
            s.p().setShiftKeyDown(true);
            then(helper, () -> !c.airborne(), () -> {
                c.interact(s.p(), InteractionHand.MAIN_HAND, Vec3.ZERO);
                check(helper, s.life(1).where() == Life.Where.CARRIED, "but her owner may");
                s.ends(helper);
            });
        });
    }

    private static YardChild rolls(Setup s) {
        YardChild c = s.child(0);
        c.wear(Part.Place.HANDS, Part.HOOP, 1);
        return c;
    }

    private static void hoop(GameTestHelper helper, Setup s) {
        YardChild c = rolls(s);
        s.p().snapTo(on(s.at, -12, 0, -10));
        s.v.snapTo(on(s.at, 0.5, 0, 5));
        then(helper, () -> !c.airborne(), () -> {
            if (HoopGame.of(c) != null) HoopGame.of(c).finish();
            check(helper, HoopGame.asked(s.level, s.at.offset(-1, 1, 9), s.v), "a visitor taps the post, and she comes");
            HoopGame g = HoopGame.of(c);
            g.sure = true;
            then(helper, () -> g.phase() == HoopGame.Phase.YOURS || HoopGame.of(c) != g, () -> {
                check(helper, HoopGame.of(c) == g && g.hoop().position().distanceTo(s.v.position()) < 3, "and it's rolled to them, not to her owner");
                looks(s.v, on(s.at, 0.5, 0, 9));
                s.v.attack(g.hoop());
                check(helper, g.phase() == HoopGame.Phase.YOURS_ROLLS, "their hit counts");
                then(helper, () -> g.phase() != HoopGame.Phase.YOURS_ROLLS, () -> {
                    check(helper, g.rings() >= 1, "and so does what goes in");
                    g.finish();
                    s.ends(helper);
                });
            });
        });
    }

    private static void misses(GameTestHelper helper, Setup s) {
        YardChild c = rolls(s);
        s.p().snapTo(on(s.at, 0.5, 0, 5));
        s.v.snapTo(on(s.at, 5, 0, 4));
        then(helper, () -> !c.airborne(), () -> {
            if (HoopGame.of(c) != null) HoopGame.of(c).finish();
            check(helper, HoopGame.asked(s.level, s.at.offset(-1, 1, 9), s.p()), "her owner's playing");
            HoopGame g = HoopGame.of(c);
            g.sure = true;
            then(helper, () -> g.phase() == HoopGame.Phase.YOURS, () -> {
                int rings = g.rings();
                looks(s.v, on(s.at, 5, 0, -20));
                s.v.attack(g.hoop());
                then(helper, () -> g.phase() == HoopGame.Phase.YOURS, () -> {
                    check(helper, g.missed() == 0 && g.rings() >= rings, "a visitor sent it wide, and it's the owner's again with all their rings");
                    g.finish();
                    s.ends(helper);
                });
            });
        });
    }

    private static void statues(GameTestHelper helper, Setup s) {
        set(s.level, s.at, 0, 1, -7, Blocks.OAK_FENCE);
        s.v.snapTo(on(s.at, 0, 0, -6));
        looks(s.v, on(s.at, 0, 0, -9));
        s.v.setShiftKeyDown(true);
        s.v.setPose(net.minecraft.world.entity.Pose.CROUCHING);
        then(helper, () -> List.of(0, 1, 2).stream().noneMatch(i -> s.child(i).airborne()), () -> {
            for (int i = 0; i < Statues.HIDES; i++) Statues.crouches(s.v);
            check(helper, Statues.of(s.v) != null && Statues.of(s.p()) == null && Statues.in(s.child(0)), "they'll play it with a visitor");
            Statues.of(s.v).ends(Statues.End.NOBODY);
            s.ends(helper);
        });
    }

    private static void pennant(GameTestHelper helper, Setup s) {
        BlockPos floor = s.at.offset(0, 0, 4);
        ItemStack held = new ItemStack(YardToys.PENNANT_ITEM.get());
        s.v.setItemInHand(InteractionHand.MAIN_HAND, held);
        held.useOn(new UseOnContext(s.v, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor), Direction.UP, floor, false)));
        check(helper, held.getCount() == 1 && FieldDay.of(s.v.getUUID()) == null && s.level.getEntitiesOfClass(Pennant.class, new AABB(s.at).inflate(16)).isEmpty(), "a visitor can't plant one here");
        s.v.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        Pennant up = Pennant.put(s.level, s.p(), on(s.at, 0, 0, 4));
        up.interact(s.v, InteractionHand.MAIN_HAND, Vec3.ZERO);
        check(helper, FieldDay.of(s.v.getUUID()) == null && FieldDay.of(s.p().getUUID()) == null, "nor start one with the owner's");
        s.v.attack(up);
        check(helper, !up.isRemoved(), "nor pull it up");
        up.interact(s.p(), InteractionHand.MAIN_HAND, Vec3.ZERO);
        FieldDay d = FieldDay.of(s.p().getUUID());
        check(helper, d != null, "the owner can");
        then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES && !s.child(0).airborne(), () -> {
            s.v.setShiftKeyDown(true);
            for (int i = 0; i < 3; i++) s.child(i).interact(s.v, InteractionHand.MAIN_HAND, Vec3.ZERO);
            for (YardChild c : d.visitors) c.interact(s.v, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, Carry.looks(s.v) == null && d.team.isEmpty(), "and a visitor can't choose for them");
            s.v.attack(up);
            check(helper, !up.isRemoved() && FieldDay.of(s.p().getUUID()) == d, "nor put a stop to it");
            up.discard();
            s.ends(helper);
        });
    }

    private static void plates(GameTestHelper helper, Setup s) {
        BlockPos plate = s.at.offset(3, 1, 3);
        s.level.setBlock(plate, Blocks.STONE_PRESSURE_PLATE.defaultBlockState(), 3);
        check(helper, !tapped(s.v, plate, false) && Plates.offered(s.level, plate) == null, "a visitor can't offer them your plate");
        check(helper, tapped(s.p(), plate, false) && Plates.offered(s.level, plate) != null, "you can");
        check(helper, !tapped(s.v, plate, true) && Plates.offered(s.level, plate) != null, "nor can a visitor take it back");
        check(helper, tapped(s.p(), plate, true) && Plates.offered(s.level, plate) == null, "and you can");
        s.ends(helper);
    }

    private static boolean tapped(ServerPlayer by, BlockPos p, boolean sneaks) {
        by.setShiftKeyDown(sneaks);
        var e = new PlayerInteractEvent.RightClickBlock(by, InteractionHand.MAIN_HAND, p, new BlockHitResult(Vec3.atCenterOf(p), Direction.UP, p, false));
        Plates.tapped(e);
        return e.isCanceled();
    }

    private static void asks(GameTestHelper helper, Setup s) {
        BlockPos ladder = s.at.offset(8, 2, -4);
        Things.clear();
        then(helper, () -> List.of(0, 1, 2).stream().allMatch(i -> s.child(i).stops()), () -> {
            check(helper, !Calls.asked(s.level, s.v, ladder), "they don't come for a visitor");
            check(helper, Calls.asked(s.level, s.p(), ladder), "they do for you");
            s.ends(helper);
        });
    }

    private static void castle(GameTestHelper helper, Setup s) {
        set(s.level, s.at, 6, -1, 4, Blocks.STONE);
        set(s.level, s.at, 6, 0, 4, Blocks.SAND);
        for (boolean hits : new boolean[] {true, false}) {
            Castles.Heap h = new Castles.Heap(Jobs.at(s.level, s.at.offset(6, 0, 4)), 3, 3, s.life(0).id, -1);
            Jobs.of(s.level).castles.add(h);
            Castle c = Castles.shows(s.level, h);
            if (hits) s.v.attack(c);
            else c.interact(s.v, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, c.flat() && !Jobs.of(s.level).castles.contains(h), "anybody may have it down, by " + (hits ? "a hit" : "a use"));
            c.discard();
        }
        check(helper, s.level.getBlockState(s.at.offset(6, 0, 4)).is(Blocks.SAND) && dropped(s).isEmpty(), "with nothing in it, and the sand as it was");
        s.ends(helper);
    }

    private static List<ItemEntity> dropped(Setup s) {
        return s.level.getEntitiesOfClass(ItemEntity.class, new AABB(s.at).inflate(18));
    }

    private static void breaks(GameTestHelper helper, Setup s) {
        still(s);
        BlockPos plinth = s.life(2).home.pos();
        s.v.snapTo(Vec3.atBottomCenterOf(plinth.east(2)));
        s.v.gameMode.destroyBlock(plinth);
        check(helper, s.level.getBlockState(plinth).is(Yard.PLINTH.get()), "not her plinth");
        YardChild c = s.child(2);
        float was = c.getHealth();
        Vec3 stood = c.position();
        s.v.attack(c);
        c.hurtServer(s.level, s.level.damageSources().playerAttack(s.v), 100);
        c.push(3, 1, 3);
        check(helper, c.getHealth() == was && c.isAlive() && (c.airborne() || c.position().equals(stood)), "nor her");
        Scratch drawn = Scratch.put(s.level, c, Scratch.Of.HOOP, on(s.at, 2, 0, 5), 0, null, null);
        Mark mark = Mark.put(s.level, on(s.at, 4, 0, 5), 0, 3);
        for (Entity e : List.of(drawn, mark)) {
            s.v.attack(e);
            e.interact(s.v, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, !e.isRemoved(), "nor what they've scratched: " + e.getType());
            e.discard();
        }
        check(helper, dropped(s).isEmpty(), "and there's nothing to be had");
        s.ends(helper);
    }

    private static void away(GameTestHelper helper, Setup s) {
        s.v.snapTo(on(s.at, 2, 0, 0));
        s.p().snapTo(on(s.at, 0, 0, 45));
        YardChild c = rolls(s);
        then(helper, () -> List.of(0, 1, 2).stream().noneMatch(i -> s.child(i).awake()), () -> {
            check(helper, !HoopGame.asked(s.level, s.at.offset(-1, 1, 9), s.v) && Statues.start(s.v) == null, "they're statues, and won't be got up by a visitor");
            check(helper, c.position().distanceTo(Moves.home(c)) < 0.6, "on their plinths");
            s.ends(helper);
        });
    }

    /** She's shown one thing, however many of them she meets, and shows them hers. */
    private static void guest(GameTestHelper helper, Setup s) {
        Lives lives = lives(helper);
        Life g = lives.found(s.level, on(s.at, 0, 0, 30), s.v.getUUID(), true);
        List<String> theirs = List.of("tickle", "tip", "sail");
        for (int i = 0; i < 3; i++) Tricks.learnt(s.level, s.child(i), theirs.get(i));
        Tricks.learnt(s.level, lives.body(g), "ring");
        check(helper, Carry.lift(lives, s.v, g, false) && Carry.down(s.v, on(s.at, 0, 0, 4)) && g.where() == Life.Where.GUEST, "she may be set down here");
        each(helper, () -> {
            // Where they can all meet.
            for (int i = 0; i < 3; i++) if (s.child(i).free() && s.child(i).position().distanceTo(on(s.at, 0, 0, 4)) > 3.5) s.child(i).starts(List.of(Moves.beside(x -> on(s.at, 0, 0, 4), 1, 3)), null);
        });
        java.util.function.LongSupplier met = () -> s.y.all().stream().filter(l -> g.done().contains("with_" + l.id)).count();
        then(helper, () -> met.getAsLong() >= 2 && lives.body(g).playing() == null, () -> {
            long knows = theirs.stream().filter(t -> Tricks.known(s.level, lives.body(g), t)).count();
            check(helper, knows == 1, "one trick to take home, not " + knows);
            s.v.snapTo(on(s.at, 4, 0, 44));
            then(helper, () -> g.where() == Life.Where.HOME, () -> {
                check(helper, theirs.stream().filter(g.tricks()::contains).count() == 1, "and she has it there");
                lives.forget(g);
                s.ends(helper);
            });
        });
    }

    private static void days(GameTestHelper helper, BlockPos at) {
        YardFieldTests.Yards one = YardFieldTests.yard(helper, at, 0);
        ServerPlayer v = player(helper, on(at, 3, 0, -2));
        Lives lives = lives(helper);
        List<Life> others = new java.util.ArrayList<>();
        for (int i = 0; i < 3; i++) others.add(lives.found(helper.getLevel(), on(at, i * 2 + 4, 0, 1), v.getUUID(), true));
        after(helper, 25, () -> {
            Pennant two = Pennant.put(helper.getLevel(), v, on(at, 6, 0, 4));
            FieldDay a = FieldDay.begins(one.p(), one.pennant(), null, false), b = FieldDay.begins(v, two, null, false);
            check(helper, a != null && b != null && a != b && a.visitors.stream().noneMatch(b.visitors::contains), "each has their own: " + a + ", " + b + " with " + FieldDay.theirs(helper.getLevel(), v.getUUID()).size() + " and " + FieldDay.theirs(helper.getLevel(), one.p().getUUID()).size() + FieldDay.events(helper.getLevel(), lives.yard(v.getUUID()).at()));
            then(helper, () -> a.phase() == FieldDay.Phase.CHOOSES && b.phase() == FieldDay.Phase.CHOOSES, () -> {
                check(helper, !a.puts(a.events.getFirst(), others.getFirst().id) && !b.puts(b.events.getFirst(), one.all().getFirst().id), "with only their own children");
                check(helper, a.puts(a.events.getFirst(), one.all().getFirst().id) && b.team.isEmpty(), "and choosing for one is nothing to the other");
                b.off();
                check(helper, FieldDay.of(one.p().getUUID()) == a && a.phase() == FieldDay.Phase.CHOOSES, "nor is its end");
                two.discard();
                others.forEach(lives::forget);
                gone(v);
                one.ends(helper);
            });
        });
    }

    /** Neighbours, whose children live nearly on top of one another. */
    private static void beside(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 0, 0, -3)), v = player(helper, on(at, 10, 0, -3));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true), m = lives.found(level, on(at, 10, 0, 0), v.getUUID(), true);
        after(helper, 25, () -> {
            v.setShiftKeyDown(true);
            then(helper, () -> !lives.body(l).airborne() && !lives.body(m).airborne(), () -> {
                lives.body(l).interact(v, InteractionHand.MAIN_HAND, Vec3.ZERO);
                check(helper, l.where() == Life.Where.HOME && Carry.looks(v) == null, "one's isn't the other's, wherever she is");
                lives.body(m).interact(v, InteractionHand.MAIN_HAND, Vec3.ZERO);
                check(helper, m.where() == Life.Where.CARRIED && lives.ofOwner(p.getUUID()).equals(List.of(l)), "and hers is hers");
                check(helper, Carry.down(v, on(at, 2, 0, 2)) && m.where() == Life.Where.HOME, "she plays where both yards are");
                lives.forget(l);
                lives.forget(m);
                gone(p);
                gone(v);
                helper.succeed();
            });
        });
    }
}
