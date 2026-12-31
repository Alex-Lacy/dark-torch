package darktorch.garden.yard;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import static darktorch.garden.yard.LivesTests.SOON;
import static darktorch.garden.yard.LivesTests.ends;
import static darktorch.garden.yard.LivesTests.lives;
import static darktorch.garden.yard.LivesTests.player;
import static darktorch.garden.yard.YardTests.after;
import static darktorch.garden.yard.YardTests.check;
import static darktorch.garden.yard.YardTests.on;
import static darktorch.garden.yard.YardTests.then;

/** How children turn up, the slate and its switches, and asking them to play. */
final class ArrivalTests {
    private ArrivalTests() {}

    static void register(RegisterGameTestsEvent event) {
        YardTests.add(event, "a_block_comes_at_dusk_and_she_wakes_in_it", 300, ArrivalTests::first);
        YardTests.add(event, "more_come_when_theres_enough_to_play_on", 200, ArrivalTests::later);
        YardTests.add(event, "the_slate_can_be_taken_or_left", 200, ArrivalTests::slate);
        YardTests.add(event, "nobody_moves_behind_you_if_you_ask", 300, ArrivalTests::still);
        YardTests.add(event, "a_slide_used_with_an_empty_hand_brings_a_child", 700, ArrivalTests::asked);
        YardTests.add(event, "a_bell_brings_a_visitor_home", 100, ArrivalTests::bell);
    }

    private static void looks(ServerPlayer p, Vec3 at) {
        p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, at);
    }

    private static void first(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 0, 0, 0));
        check(helper, Arrival.first(p, 12500) == null, "nothing has brought her");
        var slag = new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("darktorch:slag")));
        var bench = net.minecraft.world.item.crafting.CraftingInput.of(3, 1, java.util.List.of(slag.copy(), slag.copy(), slag.copy()));
        var made = level.getServer().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, bench, level);
        check(helper, made.isPresent() && made.get().value().assemble(bench).is(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("darktorch:garden_yard_horns"))), "three slag should make her horns");
        // Slept there, as a bed tells it.
        p.setRespawnPosition(new ServerPlayer.RespawnConfig(net.minecraft.world.level.storage.LevelData.RespawnData.of(level.dimension(), at.above(), 0, 0), false), false);
        check(helper, Keeper.of(p).near().isPresent(), "their first bed should count");
        Arrival.begins(p, on(at, 9, 0, 0));
        check(helper, Keeper.of(p).near().get().at().equals(on(at, 0, 0, 0)), "only the first bed or torch counts");
        check(helper, Arrival.first(p, 6000) == null, "not by day");
        // Too far off to wake her, with all of it in sight, and then none.
        p.snapTo(on(at, 11, 0, 0));
        looks(p, on(at, 0, 0, 0));
        check(helper, Arrival.first(p, 12010) == null, "not where they're looking");
        looks(p, on(at, 20, 0, 0));
        Life l = Arrival.first(p, 12010);
        check(helper, l != null && l.asleep == (Arrival.day(level) ? 1 : 2) && l.slate && !l.freed, "at dusk there should be a block");
        double far = l.home.at().distanceTo(on(at, 0, 0, 0));
        check(helper, far >= 3 && far <= 7 && !Arrival.sees(p, l.home.at()), "a little way off, and not where they're looking, but it's at " + l.home.at());
        check(helper, Arrival.first(p, 12010) == null && Keeper.of(p).came(), "and never another");
        YardChild c = lives(helper).body(l);
        check(helper, c.slate(), "with the slate on it");
        after(helper, SOON, () -> {
            check(helper, !c.awake() && (Arrival.day(level) ? l.asleep == 1 && c.act() == Acts.ASLEEP : l.asleep == 2 && c.act() == Acts.HIDDEN), "she shouldn't be up yet, but does " + c.act());
            p.setShiftKeyDown(true);
            c.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, l.where() == Life.Where.HOME, "nor be lifted asleep");
            l.asleep = 1;
            p.snapTo(l.home.at().add(3, 0, 0));
            then(helper, () -> c.act() == Acts.WAKE, () -> {
                check(helper, c.awake() && l.asleep == 0, "she should wake when they're by her");
                ends(helper, l, p);
            });
        });
    }

    private static void later(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 0, 0, 2));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        looks(p, on(at, 40, 0, 2));
        YardTests.set(level, at, -2, 1, 6, Blocks.BELL);
        check(helper, Arrival.later(p) == null, "a bell alone isn't enough");
        YardTests.set(level, at, 3, 1, -4, Blocks.CHISELED_STONE_BRICKS);
        for (int x = -8; x <= -5; x++) YardTests.set(level, at, x, 0, 6, Blocks.SAND);
        var kinds = Arrival.kinds(level, on(at, 0, 0, 0));
        check(helper, kinds.equals(java.util.EnumSet.of(Arrival.Kind.BELL, Arrival.Kind.PERCH, Arrival.Kind.SAND)), "three kinds, not " + kinds);
        Life two = Arrival.later(p);
        check(helper, two != null && !two.freed && two.asleep == 1 && !Arrival.seen(level, two.home.at()), "the second should have come, unseen");
        double far = two.home.at().distanceTo(on(at, 0, 0, 0));
        check(helper, far >= Lives.YARD - 6 && lives.inYard(p.getUUID(), level, two.home.pos()), "to the edge of the yard, not to " + two.home.at());
        check(helper, Arrival.later(p) == null, "and no more till she's up");
        two.freed = true;
        check(helper, Arrival.later(p) == null, "nor till there are five kinds");
        lives.forget(two);
        // Whoever wants nothing moving behind them sees her come.
        Keeper.of(p).sets(true).to(p);
        looks(p, on(at, 11, 0, 2));
        Life seen = Arrival.later(p);
        check(helper, seen != null && seen.asleep == 0 && Arrival.sees(p, seen.home.at()), "she should come where they can see her");
        lives.forget(seen);
        ends(helper, l, p);
    }

    private static void slate(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 2, 0, 2));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), false), other = lives.found(level, on(at, 5, 0, 0), p.getUUID(), false);
        l.slate = other.slate = true;
        lives.look(l);
        lives.look(other);
        lives.body(l).interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
        check(helper, p.getMainHandItem().is(Yard.SLATE) && !l.slate && !lives.body(l).slate(), "it should be in their hand");
        Slate.Totals t = Slate.count(p);
        check(helper, t.yours().size() == Slate.Totals.ALL.size() && t.yours().getFirst() == 2, "two children, not " + t.yours());
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        Carry.lift(lives, p, other, false);
        check(helper, !level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(8), i -> i.getItem().is(Yard.SLATE)).isEmpty(), "or be left where it was when she goes");
        level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(8)).forEach(ItemEntity::discard);
        lives.forget(other);
        ends(helper, l, p);
    }

    private static void still(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 0, 0, 5));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        YardChild c = lives.body(l);
        looks(p, on(at, 0, 0, 20));
        check(helper, !Statues.wanted.test(p) == Keeper.of(p).still(), "Statues goes by the slate");
        Keeper.of(p).sets(true).to(p);
        check(helper, !Statues.wanted.test(p), "and is off with it on");
        after(helper, 3, () -> {
            c.starts(List.of(Steps.goTo(on(at, 6, 0, 0))), null);
            Vec3 was = c.position();
            after(helper, 40, () -> {
                check(helper, c.position().equals(was) && c.act() == Acts.STILL, "she shouldn't move behind them");
                looks(p, on(at, 0, 0, 0));
                then(helper, () -> c.position().distanceTo(on(at, 6, 0, 0)) < 0.01, () -> ends(helper, l, p));
            });
        });
    }

    private static void asked(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardTests.slabs(level, at);
        ServerPlayer p = player(helper, on(at, 0, 0, 2));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, -4, 0, 2), p.getUUID(), true);
        l.temperament = Temperament.SHY;
        lives.look(l);
        YardChild c = lives.body(l);
        after(helper, 3, () -> {
            BlockPos step = at.offset(2, 1, 0);
            p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(step), Direction.UP, step, false));
            check(helper, c.playing() == YardChild.Play.SLIDE, "she should be coming");
            boolean[] peeked = {false};
            YardTests.each(helper, () -> peeked[0] |= c.act() == Acts.PEEK);
            then(helper, () -> l.done().contains("slide"), () -> {
                check(helper, peeked[0], "a shy one should have watched first");
                ends(helper, l, p);
            });
        });
    }

    private static void bell(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 10, 0, 0));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, -11, 0, 0), p.getUUID(), true);
        YardTests.set(level, at, 11, 1, 3, Blocks.CAMPFIRE);
        YardTests.set(level, at, 8, 1, 0, Blocks.BELL);
        check(helper, Carry.lift(lives, p, l, false) && Carry.down(p, on(at, 10, 0, 1)) && l.where() == Life.Where.GUEST, "she should be visiting");
        BlockPos bell = at.offset(8, 1, 0);
        p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(bell), Direction.NORTH, bell, false));
        check(helper, l.where() == Life.Where.HOME, "and go home at the bell");
        ends(helper, l, p);
    }
}
