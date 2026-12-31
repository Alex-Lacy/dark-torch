package darktorch.garden.yard;

import com.mojang.serialization.JsonOps;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import static darktorch.garden.yard.YardTests.after;
import static darktorch.garden.yard.YardTests.check;
import static darktorch.garden.yard.YardTests.on;
import static darktorch.garden.yard.YardTests.then;

/** What's kept of a child, and what only her owner can do with her: her body, her plinth, being carried and being given things. */
final class LivesTests {
    private LivesTests() {}

    static void register(RegisterGameTestsEvent event) {
        YardTests.add(event, "a_body_is_made_again_with_everything", 200, LivesTests::remade);
        YardTests.add(event, "she_plays_only_while_her_owners_in_the_yard", 200, LivesTests::statue);
        YardTests.add(event, "a_carried_child_outlives_a_death", 200, LivesTests::died);
        YardTests.add(event, "a_visitor_learns_at_a_camp_and_goes_home_when_shes_left", 900, LivesTests::visits);
        YardTests.add(event, "a_plinth_is_lifted_with_her_and_set_down", 200, LivesTests::moved);
        YardTests.add(event, "she_holds_on_where_she_cant_get_down", 100, LivesTests::holds);
        YardTests.add(event, "only_her_owner_lifts_or_gives", 100, LivesTests::others);
        YardTests.add(event, "nothing_breaks_a_plinth", 200, LivesTests::plinth);
        YardTests.add(event, "a_gift_takes_two_uses", 400, LivesTests::given);
        YardTests.add(event, "she_changes_at_her_plinth", 100, LivesTests::changes);
    }

    static final int SOON = Lives.EVERY + 2;

    @SuppressWarnings("removal")
    static ServerPlayer player(GameTestHelper helper, Vec3 at) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        p.snapTo(at);
        return p;
    }

    static Lives lives(GameTestHelper helper) {
        return Lives.of(helper.getLevel().getServer());
    }

    static void ends(GameTestHelper helper, Life l, ServerPlayer... all) {
        ServerLevel level = helper.getLevel();
        lives(helper).forget(l);
        for (ServerPlayer p : all) level.getServer().getPlayerList().remove(p);
        helper.succeed();
    }

    private static String saved(Life l) {
        return Life.CODEC.encodeStart(JsonOps.INSTANCE, l).getOrThrow().toString();
    }

    private static void remade(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 3, 0, 3));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        YardChild c = lives.body(l);
        check(helper, c != null && c.getY() > at.getY() + 1.4, "she should be up on her plinth");
        Gifts.given(level, c, l, Part.BUCKET, 2);
        Gifts.given(level, c, l, Part.HORNS, 1);
        Gifts.given(level, c, l, Part.HOOP, 3);
        Gifts.given(level, c, l, Part.SNAIL, 1);
        c.face(2);
        c.temperament(Temperament.SILLY);
        c.setCustomName(Component.literal("Pebble"));
        c.did("slide");
        c.learns("roll");
        after(helper, SOON, () -> {
            String was = saved(l);
            check(helper, saved(Life.CODEC.parse(JsonOps.INSTANCE, Life.CODEC.encodeStart(JsonOps.INSTANCE, l).getOrThrow()).getOrThrow()).equals(was) && was.contains("Pebble"), "all of her should be saved: " + was);
            check(helper, level.getBlockState(at.above()).getValue(Plinth.NOTCHES) == 7, "a notch for each gift");
            p.snapTo(on(at, 0, 0, 60));
            after(helper, SOON, () -> {
                check(helper, c.isRemoved() && lives.body(l) == null, "nobody's near, so she shouldn't be there");
                check(helper, !c.shouldBeSaved(), "nor ever be saved");
                p.snapTo(on(at, 3, 0, 3));
                after(helper, SOON, () -> {
                    YardChild again = lives.body(l);
                    check(helper, again != null && again != c && saved(l).equals(was), "she should be back and the same");
                    check(helper, again.freed() && again.wears(Part.HORNS) && again.size(Part.Place.HEAD) == 1 && again.wears(Part.HOOP) && again.size(Part.Place.HANDS) == 3 && again.wears(Part.SNAIL), "with all she had on");
                    check(helper, again.face() == 2 && again.leaning() == 1 && again.temperament() == Temperament.SILLY && again.hasCustomName() && again.knows("roll") && again.gifts(Part.BUCKET) == 2, "and all she was, but she leans " + again.leaning());
                    ends(helper, l, p);
                });
            });
        });
    }

    private static void statue(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 3, 0, 3));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        YardChild c = lives.body(l);
        Vec3 home = c.position();
        after(helper, 5, () -> {
            check(helper, c.awake() && c.starts(java.util.List.of(Steps.goTo(on(at, 4, 0, 0))), null), "she should play");
            then(helper, () -> c.playing() == null, () -> {
                check(helper, c.position().distanceTo(on(at, 4, 0, 0)) < 0.01, "and hop off her plinth, not to " + c.position());
                p.snapTo(on(at, 0, 0, 20));
                after(helper, SOON, () -> {
                    check(helper, !c.awake() && !c.isRemoved() && c.act() == Acts.STILL && c.position().distanceTo(home) < 0.01, "a statue on her plinth, not at " + c.position() + " doing " + c.act());
                    p.snapTo(on(at, 0, 0, 10));
                    after(helper, SOON, () -> {
                        check(helper, c.awake() && c.act() != Acts.STILL, "and playing again");
                        ends(helper, l, p);
                    });
                });
            });
        });
    }

    private static void died(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 1, 0, 1));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        lives.body(l).wear(Part.Place.HEAD, Part.POT, 2);
        p.setShiftKeyDown(true);
        lives.body(l).interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
        check(helper, l.where() == Life.Where.CARRIED && lives.body(l) == null && Carry.looks(p) != null && Carry.looks(p).worn(Part.Place.HEAD) == Part.POT && Carry.looks(p).size(Part.Place.HEAD) == 2, "she should be on their back, looking as she did");
        check(helper, level.getBlockState(at.above()).is(Yard.PLINTH.get()), "and her plinth where it was");
        p.kill(level);
        ServerPlayer again = level.getServer().getPlayerList().respawn(p, false, Entity.RemovalReason.KILLED);
        check(helper, again != p && Carry.looks(again) != null && Carry.looks(again).id().equals(l.id), "she should still be there after they die");
        // What the world remembers wins.
        again.setData(Carry.CARRIED, Carry.Carried.NOBODY);
        Carry.joined(again);
        check(helper, Carry.looks(again) != null, "and be put back if she's lost off them");
        lives.goesHome(l);
        Carry.joined(again);
        check(helper, Carry.looks(again) == null, "and not be in two places");
        ends(helper, l, again);
    }

    private static void visits(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 1, 0, 1));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, -10, 0, 0), p.getUUID(), true);
        level.setBlock(at.offset(11, 1, 3), Blocks.CAMPFIRE.defaultBlockState(), 3);
        check(helper, Carry.lift(lives, p, l, false) && !Carry.lift(lives, p, l, false), "she should come, once");
        p.setShiftKeyDown(true);
        p.snapTo(on(at, 9, 0, 1));
        BlockPos floor = at.offset(10, 0, 0);
        p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(new Vec3(floor.getX() + 0.3, floor.getY() + 1, floor.getZ() + 0.6), Direction.UP, floor, false));
        YardChild c = lives.body(l);
        check(helper, l.where() == Life.Where.GUEST && Carry.looks(p) == null && c.position().distanceTo(on(at, 10, 0, 0)) < 0.01, "as a visitor, at " + c.position());
        after(helper, SOON, () -> {
            check(helper, lives.body(l) == c && c.awake(), "who plays while they're there");
            then(helper, () -> c.knows("camp_fire"), () -> {
            check(helper, l.done().contains("trick_camp_fire"), "and has done something new");
            p.snapTo(on(at, 10, 0, 34));
            after(helper, SOON, () -> {
                check(helper, l.where() == Life.Where.HOME && c.isRemoved(), "and goes home when they've gone");
                check(helper, lives.body(l) != null && lives.body(l).position().distanceTo(on(at, -10, 0.5, 0)) < 0.01, "to her plinth");
                ends(helper, l, p);
            });
            });
        });
    }

    private static void moved(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 3, 0, 1));
        p.setShiftKeyDown(true);
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        use(level, p, at.above(), Direction.UP, 0.5);
        check(helper, l.where() == Life.Where.CARRIED && level.getBlockState(at.above()).isAir() && Carry.looks(p).plinth(), "both should be on their back");
        check(helper, Carry.down(p, on(at, 6, 0, 2)), "and be set down");
        BlockPos to = at.offset(6, 1, 2);
        check(helper, l.where() == Life.Where.HOME && lives.at(level, to) == l && level.getBlockState(to).is(Yard.PLINTH.get()) && lives.body(l).position().distanceTo(on(at, 6, 0.5, 2)) < 0.01, "at a new home");
        // Dead or gone, whoever has a plinth on their back hasn't any more, and it's where it was.
        Carry.lift(lives, p, l, true);
        Carry.dropped(p);
        check(helper, l.where() == Life.Where.HOME && l.home.pos().equals(to) && Carry.looks(p) == null, "a dropped plinth should be where it was");
        check(helper, lives.inYard(p.getUUID(), level, to.offset(16, 7, -16)) && lives.inYard(p.getUUID(), level, to.below()) && !lives.inYard(p.getUUID(), level, to.below(2)) && !lives.inYard(p.getUUID(), level, to.above(8)), "the yard is one below and seven above");
        // One still in her block has it with her.
        Life in = lives.found(level, on(at, -4, 0, 0), p.getUUID(), false);
        check(helper, Carry.lift(lives, p, in, false) && Carry.down(p, on(at, -8, 0, 4)), "she can be moved too");
        check(helper, in.where() == Life.Where.HOME && !lives.body(in).freed() && lives.body(in).home().distanceTo(on(at, -8, 0, 4)) < 0.01 && !level.getBlockState(at.offset(-8, 1, 4)).is(Yard.PLINTH.get()), "and that's home now");
        Life far = lives.found(level, on(at, 4, 0, -3), p.getUUID(), true);
        Carry.lift(lives, p, l, true);
        Carry.down(p, on(at, 4, 0, 4));
        check(helper, far.home.pos().equals(at.offset(2, 1, -1)) && level.getBlockState(at.offset(2, 1, -1)).is(Yard.PLINTH.get()) && !level.getBlockState(at.offset(4, 1, -3)).is(Yard.PLINTH.get()), "the rest should follow the first plinth, not be at " + far.home.pos());
        lives.forget(far);
        lives.forget(in);
        ends(helper, l, p);
    }

    private static void holds(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 3, 0, 1));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        Carry.lift(lives, p, l, false);
        // A wall where she'd go, and nowhere near it.
        for (BlockPos b : BlockPos.betweenClosed(at.offset(4, 1, -4), at.offset(10, 5, 4))) level.setBlock(b, Blocks.STONE.defaultBlockState(), 2);
        check(helper, !Carry.down(p, on(at, 7, 0, 0)) && l.where() == Life.Where.CARRIED && Carry.looks(p).refused() == level.getGameTime(), "she should hold on, and show it");
        check(helper, !Carry.down(p, on(at, 0, 0, 30)) && l.where() == Life.Where.CARRIED, "nor anywhere that's neither home nor a camp");
        // There's no Abyss in these tests, so the floors are asked about here.
        level.setBlock(at.offset(0, 1, 9), AbyssBlocks.VIGIL_LAMP.get().defaultBlockState(), 2);
        BlockPos near = at.offset(0, 1, -6);
        check(helper, Camps.floor(level, near, AbyssMap.BINAH) != null && Camps.trick(Camps.floor(level, near, AbyssMap.BINAH)).equals("camp_binah") && Camps.floor(level, at.offset(0, 1, -8), AbyssMap.BINAH) == null, "a Vigil Lamp should do for 16 blocks round it");
        check(helper, Camps.floor(level, near, AbyssMap.KETER) == null && Camps.floor(level, near, AbyssMap.DAAT) == null, "but never in Keter or Da'at");
        level.setBlock(at.offset(0, 1, 9), AbyssBlocks.FIRE_BOWL.get().defaultBlockState(), 2);
        check(helper, Camps.floor(level, near, AbyssMap.MALKUTH) != null && Camps.floor(level, near, AbyssMap.HOD) == null, "and a fire bowl only in Malkuth");
        ends(helper, l, p);
    }

    private static void others(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 1, 0, 1)), other = player(helper, on(at, 1, 0, -1));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        YardChild c = lives.body(l);
        other.setShiftKeyDown(true);
        c.interact(other, InteractionHand.MAIN_HAND, Vec3.ZERO);
        use(level, other, at.above(), Direction.UP, 0.5);
        check(helper, l.where() == Life.Where.HOME && Carry.looks(other) == null && !c.isRemoved(), "nobody else can lift her");
        other.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BELL));
        for (int i = 0; i < 3; i++) c.interact(other, InteractionHand.MAIN_HAND, Vec3.ZERO);
        check(helper, other.getMainHandItem().getCount() == 1 && l.gifts(Part.BELL) == 0 && c.previewing() == null, "nor give her anything");
        other.gameMode.destroyBlock(at.above());
        check(helper, level.getBlockState(at.above()).is(Yard.PLINTH.get()), "nor break her plinth");
        ends(helper, l, p, other);
    }

    private static void plinth(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, -6, 0, 1));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        level.explode(null, at.getX() + 1.5, at.getY() + 1.1, at.getZ() + 0.5, 4, Level.ExplosionInteraction.TNT);
        check(helper, level.getBlockState(at.above()).is(Yard.PLINTH.get()) && level.getBlockState(at.east()).isAir(), "it should be all that's left by TNT");
        p.setGameMode(GameType.CREATIVE);
        p.gameMode.destroyBlock(at.above());
        check(helper, level.getBlockState(at.above()).is(Yard.PLINTH.get()), "not broken in creative mode either");
        check(helper, level.getBlockState(at.above()).getPistonPushReaction() == PushReaction.IMMOVEABLE && Yard.PLINTH.asItem() == Items.AIR, "nor pushed, nor held");
        level.setBlock(at.above(), Blocks.AIR.defaultBlockState(), 3);
        after(helper, SOON, () -> {
            check(helper, level.getBlockState(at.above()).is(Yard.PLINTH.get()), "and put back if it's gone");
            level.setBlock(at.above(), Blocks.STONE.defaultBlockState(), 3);
            after(helper, SOON, () -> {
                BlockPos now = BlockPos.containing(l.home.at());
                check(helper, !now.equals(at.above()) && level.getBlockState(at.above()).is(Blocks.STONE) && level.getBlockState(now).is(Yard.PLINTH.get()), "or beside whatever's there now, not at " + now);
                ends(helper, l, p);
            });
        });
    }

    private static void given(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 1, 0, 1));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        YardChild c = lives.body(l);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET, 16));
        Runnable uses = () -> c.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
        Consumer<Integer> left = n -> check(helper, p.getMainHandItem().getCount() == n, n + " should be left, not " + p.getMainHandItem().getCount());
        after(helper, 3, () -> {
            uses.run();
            left.accept(16);
            check(helper, c.previewing() == Part.BUCKET && c.shown(Part.Place.HEAD) == Part.BUCKET && c.shownLean() == -1 && c.worn(Part.Place.HEAD) == null && c.act() != Acts.FEEL, "she should only be trying it on");
            after(helper, Gifts.OFFERS + 5, () -> {
                check(helper, c.previewing() == null, "and put it back after a while");
                uses.run();
                left.accept(16);
                after(helper, 5, () -> {
                    uses.run();
                    left.accept(15);
                    check(helper, c.wears(Part.BUCKET) && c.leaning() == -1 && l.notches() == 1 && level.getBlockState(at.above()).getValue(Plinth.NOTCHES) == 1, "it should be hers, with a notch cut");
                    boolean[] felt = {false};
                    YardTests.each(helper, () -> felt[0] |= c.act() == Acts.FEEL);
                    then(helper, () -> felt[0], () -> {
                        for (int i = 0; i < 2 * Part.MOST; i++) uses.run();
                        left.accept(3);
                        check(helper, l.gifts(Part.BUCKET) == Part.MOST && c.size(Part.Place.HEAD) == Part.LARGEST && c.leaning() == -3, "and it should grow, but not for ever");
                        Gifts.given(level, c, l, Part.BELL, 2);
                        check(helper, c.leaning() == -1, "and what leans neither way brings her back toward the middle, not to " + c.leaning());
                        ends(helper, l, p);
                    });
                });
            });
        });
    }

    private static void changes(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 1, 0, 1));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        YardChild c = lives.body(l);
        Gifts.given(level, c, l, Part.HORNS, 2);
        Gifts.given(level, c, l, Part.LEAF_HAT, 1);
        Gifts.given(level, c, l, Part.BOAT, 1);
        use(level, p, at.above(), Direction.UP, 0.5);
        check(helper, c.worn(Part.Place.HEAD) == null && c.wears(Part.BOAT), "nothing on her head");
        use(level, p, at.above(), Direction.UP, 0.5);
        check(helper, c.wears(Part.HORNS) && c.size(Part.Place.HEAD) == 2, "then the horns, as large as they were");
        use(level, p, at.above(), Direction.UP, 0.5);
        check(helper, c.wears(Part.LEAF_HAT) && l.notches() == 4, "then the leaves, for nothing");
        use(level, p, at.above(), Direction.NORTH, 0.4);
        check(helper, c.worn(Part.Place.HANDS) == null && c.wears(Part.LEAF_HAT), "and her hands by the side of it");
        use(level, p, at.above(), Direction.NORTH, 0.1);
        check(helper, c.worn(Part.Place.HEAD) == null, "and with nobody to ride on her, low down does for her head");
        ends(helper, l, p);
    }

    private static void use(ServerLevel level, ServerPlayer p, BlockPos plinth, Direction side, double up) {
        level.getBlockState(plinth).useWithoutItem(level, p, new BlockHitResult(new Vec3(plinth.getX() + 0.5, plinth.getY() + up, plinth.getZ() + 0.5), side, plinth, false));
    }
}
