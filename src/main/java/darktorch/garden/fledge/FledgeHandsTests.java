package darktorch.garden.fledge;

import darktorch.DarkTorchMod;
import darktorch.garden.fledge.FledgeTests.Scene;
import darktorch.garden.fledge.Play.Pressed;
import darktorch.garden.fledge.Press.Asks;
import darktorch.garden.fledge.Press.Comes;
import darktorch.garden.fledge.Press.Looks;
import darktorch.garden.fledge.Press.On;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;

/** How a player's hands meet the loft: which thing a press goes to, what's said when it does nothing, and that what a player should see is there when they look. */
final class FledgeHandsTests {
    private FledgeHandsTests() {}

    static void register(RegisterGameTestsEvent event) {
        FledgeTests.add(event, "a_release_works_over_plain_blocks_and_over_no_others", FledgeHandsTests::blocks);
        FledgeTests.add(event, "a_press_goes_to_what_is_looked_at", FledgeHandsTests::presses);
        FledgeTests.add(event, "a_held_button_presses_once", FledgeHandsTests::held);
        FledgeTests.add(event, "the_click_that_catches_opens_no_door", FledgeHandsTests::door);
        FledgeTests.add(event, "the_bird_looked_at_is_the_bird_that_comes", FledgeHandsTests::chosen);
        FledgeTests.add(event, "not_from_too_far_off_nor_through_a_wall", FledgeHandsTests::outOfReach);
        FledgeTests.add(event, "a_chick_behind_the_box_can_be_asked_past_its_corner", FledgeHandsTests::behind);
        FledgeTests.add(event, "a_press_with_the_bird_too_far_off_is_refused", FledgeHandsTests::farPress);
        FledgeTests.add(event, "a_chick_can_be_asked_with_a_bird_on_the_fist", FledgeHandsTests::chickNext);
        FledgeTests.add(event, "with_an_item_in_hand_nothing_is_placed_or_used", FledgeHandsTests::fullHand);
        FledgeTests.add(event, "whoever_is_refused_is_told_why", FledgeHandsTests::told);
        FledgeTests.add(event, "the_first_feather_unlocks_both_recipes", FledgeHandsTests::recipes);
        FledgeTests.add(event, "a_chick_grows_before_its_owners_eyes", FledgeHandsTests::grows);
        FledgeTests.add(event, "nobody_sits_in_front_of_the_box", FledgeHandsTests::front);
        FledgeTests.add(event, "birds_hop_out_of_the_way_of_a_hatching", FledgeHandsTests::aside);
        FledgeTests.add(event, "the_egg_is_one_target_and_the_wood_another", FledgeHandsTests::targets);
        FledgeTests.add(event, "stuck_in_a_wall_is_one_hit", FledgeHandsTests::wall);
        FledgeTests.add(event, "an_arm_swung_away_close_by_is_missed_too", FledgeHandsTests::swung);
        FledgeTests.add(event, "the_puff_comes_once_as_the_trip_begins", FledgeHandsTests::puff);
        FledgeTests.add(event, "a_shallower_place_never_repaints_a_wing", FledgeHandsTests::wings);
        FledgeTests.add(event, "everybody_stares_at_an_order_bird", FledgeHandsTests::stares);
        FledgeTests.add(event, "a_night_slept_brings_every_bird_home", FledgeHandsTests::slept);
        FledgeTests.add(event, "an_abyss_tail_belongs_to_its_own_floor", FledgeHandsTests::tails);
        FledgeTests.add(event, "a_change_of_dimension_adds_no_distance", FledgeHandsTests::dimension);
    }

    private static final Vec3 AHEAD = new Vec3(1, 0, 0);

    /** The lines shown to the owner while something happens, by their names. */
    private static List<String> lines(Scene s, Runnable what) {
        EmbeddedChannel to = (EmbeddedChannel) s.owner.connection.getConnection().channel();
        to.runPendingTasks();
        to.outboundMessages().clear();
        what.run();
        to.runPendingTasks();
        List<String> out = new ArrayList<>();
        for (Object o : to.outboundMessages()) {
            var text = o instanceof ClientboundSystemChatPacket p ? p.content() : o instanceof ClientboundSetActionBarTextPacket p ? p.text() : null;
            if (text != null && text.getContents() instanceof TranslatableContents t && t.getKey().startsWith("message.darktorch.garden_fledge.")) out.add(t.getKey().substring("message.darktorch.garden_fledge.".length()));
        }
        return out;
    }

    private static FledgeBird body(Scene s, Bird b) {
        FledgeBird body = Lofts.body(s.owner.getUUID(), b);
        s.check(body != null, "it has no body");
        return body;
    }

    private static void look(ServerPlayer p, Vec3 at) {
        Vec3 way = at.subtract(p.getEyePosition());
        p.snapTo(p.position(), (float) Math.toDegrees(Math.atan2(-way.x, way.z)), (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())));
    }

    // ---- What a press asks for ----

    private static void blocks(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos at = s.home.above(3);
        for (Block b : new Block[] {Blocks.STONE, Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.OAK_LEAVES, Blocks.SAND, Blocks.DEEPSLATE, Blocks.NETHERRACK, Blocks.END_STONE, Blocks.OAK_LOG})
            s.check(Press.on(s.level, at, b.defaultBlockState()) == On.PLAIN, b + " does nothing when it's used, and is " + Press.on(s.level, at, b.defaultBlockState()));
        for (Block b : new Block[] {Blocks.CHEST, Blocks.BARREL, Blocks.FURNACE, Blocks.CRAFTING_TABLE, Blocks.OAK_DOOR, Blocks.OAK_TRAPDOOR, Blocks.OAK_FENCE_GATE, Blocks.STONE_BUTTON, Blocks.LEVER}) {
            s.level.setBlock(at, b.defaultBlockState(), Block.UPDATE_CLIENTS);
            On on = Press.on(s.level, at, b.defaultBlockState());
            s.level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            s.check(on == On.USED, b + " has a use of its own that anybody knows, and is " + on);
        }
        for (Block b : new Block[] {Blocks.NOTE_BLOCK, Blocks.CAKE, Blocks.JUKEBOX, Blocks.CAULDRON, Blocks.OAK_FENCE}) s.check(Press.on(s.level, at, b.defaultBlockState()) == On.ODD, b + " may have a use, and is " + Press.on(s.level, at, b.defaultBlockState()));
        s.check(Press.on(s.level, at, Fledge.PERCH.get().defaultBlockState()) == On.LOFT && Press.on(s.level, at, Fledge.NEST_BOX.get().defaultBlockState()) == On.LOFT, "a perch and a nest box are the loft's");
        s.check(rider(On.NOTHING) == Asks.LET_GO && rider(On.PLAIN) == Asks.LET_GO, "a rider is let go facing the sky or a rock");
        s.check(rider(On.USED) == Asks.GAME && rider(On.LOFT) == Asks.GAME, "but not over a door or a nest box");
        s.check(rider(On.ODD) == Asks.GAME_AND_TOLD && rider(On.SOMEBODY) == Asks.GAME_AND_TOLD, "and where nobody would know why not, they're told");
        s.check(Press.asks(new Press.Seen(true, false, true, false, true, false, On.PLAIN, Looks.NONE, Comes.NONE)) == Asks.GAME_AND_LET_GO, "a sword does nothing to a rock, so it's the bird that's meant");
        s.check(Press.asks(new Press.Seen(true, false, false, false, true, false, On.PLAIN, Looks.NONE, Comes.NONE)) == Asks.GAME, "a block in the hand is to be put there");
        s.check(Press.idle(Items.IRON_SWORD) && Press.idle(Items.BREAD) && !Press.idle(Items.STONE) && !Press.idle(Items.BONE_MEAL), "stone and bone meal do something to a block, and swords and bread don't");
        s.done();
    }

    private static Asks rider(On on) {
        return Press.asks(new Press.Seen(true, true, false, false, true, false, on, Looks.NONE, Comes.NONE));
    }

    private static Asks stands(On on, Looks looks, boolean onFist, Comes comes) {
        return Press.asks(new Press.Seen(false, true, false, onFist, false, true, on, looks, comes));
    }

    private static void presses(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.check(stands(On.LOFT, Looks.NONE, false, Comes.EARLY) == Asks.GAME && stands(On.LOFT, Looks.NONE, false, Comes.LATE) == Asks.GAME, "an egg, a box or a perch isn't robbed of its press by a bird on its way");
        s.check(stands(On.NOTHING, Looks.CHICK, false, Comes.EARLY) == Asks.BIRD && stands(On.NOTHING, Looks.CHICK, true, Comes.NONE) == Asks.BIRD, "nor is a chick, not even by a bird on the fist");
        s.check(stands(On.LOFT, Looks.NONE, true, Comes.NONE) == Asks.GAME, "nor is the egg by a bird on the fist");
        s.check(stands(On.LOFT, Looks.CHICK, false, Comes.OPEN) == Asks.LIFT && stands(On.USED, Looks.FLIER, false, Comes.OPEN) == Asks.LIFT, "but with its wings open the bird comes first");
        s.check(stands(On.NOTHING, Looks.NONE, false, Comes.EARLY) == Asks.LIFT && stands(On.USED, Looks.NONE, false, Comes.LATE) == Asks.LIFT, "anywhere else a press is for the bird that comes, early or late");
        s.check(stands(On.NOTHING, Looks.FLIER, false, Comes.NONE) == Asks.BIRD && stands(On.NOTHING, Looks.FLIER, true, Comes.NONE) == Asks.BIRD, "the one that's looked at is called");
        s.check(stands(On.NOTHING, Looks.BUSY, false, Comes.NONE) == Asks.NOTHING, "one that's busy sends no other in its place");
        s.check(stands(On.NOTHING, Looks.NONE, false, Comes.NONE) == Asks.CALL && stands(On.PLAIN, Looks.NONE, false, Comes.NONE) == Asks.GAME, "with none under the crosshair, the nearest in front comes to a fist held up at the sky");
        s.check(stands(On.PLAIN, Looks.NONE, true, Comes.NONE) == Asks.CALL, "one on the fist is sent off");
        s.check(Press.asks(new Press.Seen(true, true, false, true, true, true, On.LOFT, Looks.NONE, Comes.NONE)) == Asks.GAME, "crouching at the box is for the box");
        s.check(Press.asks(new Press.Seen(true, true, false, true, true, true, On.NOTHING, Looks.FLIER, Comes.NONE)) == Asks.BIRD, "crouching at a bird is for that bird");
        s.done();
    }

    private static void held(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Press b = new Press();
        int sent = 0;
        for (int i = 0; i < 40; i++) if (b.fresh()) sent++;
        s.check(sent == 1, "held for two seconds it should press once, not " + sent + " times");
        b.up();
        s.check(b.fresh() && !b.fresh(), "let up, it presses again");
        s.done();
    }

    private static void door(GameTestHelper helper) {
        Scene s = new Scene(helper);
        int opens = 26, closes = 34;
        for (int t = opens; t <= closes + Press.AFTER; t++) s.check(stands(On.USED, Looks.NONE, false, Press.comes(t, opens, closes)).ours, "at " + t + " the door behind the bird would get the press");
        s.check(Press.comes(opens - 1, opens, closes) == Comes.EARLY && Press.comes(opens, opens, closes) == Comes.OPEN && Press.comes(closes, opens, closes) == Comes.LATE, "early, open and late");
        s.check(!stands(On.USED, Looks.NONE, false, Press.comes(closes + Press.AFTER + 1, opens, closes)).ours, "well after it, the door is a door again");
        s.done();
    }

    // ---- The bird that's looked at ----

    /** Six fliers on perches in a row, six blocks off. */
    private static List<Bird> six(Scene s) {
        s.box();
        List<Bird> six = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            s.place(Fledge.PERCH.get(), s.home.offset(5, 0, i - 3));
            six.add(s.add(Stage.FLIER, Marks.PLAIN));
        }
        s.lofts().reconcile(s.owner);
        return six;
    }

    private static void chosen(GameTestHelper helper) {
        Scene s = new Scene(helper);
        List<Bird> six = six(s);
        // Past the test's own walls.
        s.owner.snapTo(Vec3.atBottomCenterOf(s.home).add(2.6, 0, 0));
        for (Bird b : six) {
            FledgeBird body = body(s, b);
            look(s.owner, body.getBoundingBox().getCenter());
            FledgeBird got = Press.looksAt(s.owner, Lofts.bodies(s.owner.getUUID()), x -> false, Double.MAX_VALUE);
            s.check(got == body, "the crosshair is on number " + six.indexOf(b) + " at " + body.position().subtract(s.owner.position()) + ", and that finds " + (got == null ? "none" : got.position().subtract(s.owner.position())));
            s.check(Press.looksAt(s.owner, Lofts.bodies(s.owner.getUUID()), x -> false, 2) == null, "a door before it is nearer");
        }
        // The farthest of them comes, and then another before it has got there.
        FledgeBird far = body(s, six.get(5)), other = body(s, six.get(2));
        look(s.owner, far.getBoundingBox().getCenter());
        s.check(s.lofts().at(s.owner, far.getId()) && !far.free() && Play.of(s.owner.getUUID()) != null, "that one should come");
        s.check(Lofts.bodies(s.owner.getUUID()).stream().filter(b -> b.act() == Act.ROUND).toList().equals(List.of(far)), "and no other");
        s.check(s.lofts().at(s.owner, other.getId()) && other.act() == Act.ROUND, "asked for another while it goes round, that comes instead");
        s.owner.setShiftKeyDown(true);
        FledgeBird third = body(s, six.get(4));
        s.check(s.lofts().at(s.owner, third.getId()) && six.get(4).where == Where.CARRIED && six.stream().filter(b -> b.where == Where.CARRIED).count() == 1, "crouching, that one gets on their back");
        s.owner.setShiftKeyDown(false);
        s.done();
    }

    private static void behind(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        Bird chick = s.add(Stage.CHICK, Marks.PLAIN);
        s.lofts().reconcile(s.owner);
        FledgeBird small = body(s, chick);
        var front = s.level.getBlockState(box).getValue(NestBoxBlock.FACING);
        Vec3 out = new Vec3(front.getStepX(), 0, front.getStepZ()), aside = new Vec3(out.z, 0, -out.x), middle = Vec3.atBottomCenterOf(box);
        small.snapTo(middle.add(out.scale(-0.8)));
        for (int side = -1; side <= 1; side += 2) {
            s.owner.snapTo(middle.add(out.scale(1.1)).add(aside.scale(1.41 * side)));
            look(s.owner, small.position().add(aside.scale(0.2 * side)).add(0, 0.45, 0));
            s.check(Press.looksAt(s.owner, Lofts.bodies(s.owner.getUUID()), x -> false, Double.MAX_VALUE) == small && Press.sees(s.owner, small, 0), "its " + (side < 0 ? "left" : "right") + " side shows past the box, but " + s.owner.pick(8, 1, false).getLocation().subtract(middle) + " is in the way");
        }
        s.owner.snapTo(middle.add(out.scale(2.5)));
        look(s.owner, small.getBoundingBox().getCenter());
        s.check(Press.looksAt(s.owner, Lofts.bodies(s.owner.getUUID()), x -> false, Double.MAX_VALUE) == null, "from straight in front the box hides it");
        s.done();
    }

    private static void outOfReach(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Bird bird = six(s).getFirst();
        FledgeBird body = body(s, bird);
        s.owner.snapTo(body.position().add(-13, 0, 0));
        s.check(!s.lofts().at(s.owner, body.getId()) && !Press.sees(s.owner, body, Press.SLACK), "thirteen blocks is too far");
        s.owner.snapTo(body.position().add(-7, -1, 0), -90, 0);
        s.check(Press.sees(s.owner, body, 0), "seven isn't");
        BlockPos wall = BlockPos.containing(body.position().add(-3, 0, 0));
        for (BlockPos at : BlockPos.betweenClosed(wall.offset(0, -2, -4), wall.offset(0, 3, 4))) {
            s.level.setBlock(at, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
            s.placed.add(at.immutable());
        }
        s.check(!s.lofts().at(s.owner, body.getId()) && body.free(), "not through a wall");
        s.check(!s.lofts().at(s.owner, s.owner.getId()) && !s.lofts().at(s.owner, -5), "nor something that's no bird");
        s.done();
    }

    /** Test 34: a press in the window with the bird too far away. */
    private static void farPress(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Bird bird = six(s).getFirst();
        FledgeBird body = body(s, bird);
        s.check(Play.start(s.owner, body, 0), "it should come");
        boolean[] done = new boolean[1];
        helper.onEachTick(() -> {
            Course.Aim aim = body.aim();
            if (done[0] || aim == null || aim.opens() <= 0 || body.into() != aim.opens() + 2) return;
            done[0] = true;
            Vec3 was = s.owner.position();
            s.owner.snapTo(was.add(-30, 0, 0));
            s.check(Play.lift(s.owner, body.approach(), body.into()) == Pressed.NOTHING && Play.onFist(s.owner) == null, "from thirty blocks off it can't be caught");
            s.owner.snapTo(was);
            s.check(Play.lift(s.owner, body.approach(), body.into()) == Pressed.CAUGHT, "and from beneath it, it can");
            helper.runAfterDelay(2, s::done);
        });
    }

    private static void chickNext(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 0));
        Bird flier = s.add(Stage.FLIER, Marks.PLAIN), chick = s.add(Stage.CHICK, Marks.PLAIN);
        s.lofts().reconcile(s.owner);
        FledgeBird body = body(s, flier);
        s.owner.snapTo(body(s, chick).position(), -90, 0);
        s.check(Play.start(s.owner, body, 0), "it should come");
        boolean[] done = new boolean[1];
        helper.onEachTick(() -> {
            Course.Aim aim = body.aim();
            if (!done[0] && aim != null && aim.catchable() && aim.opens() > 0 && body.into() == aim.opens() + 2) Play.lift(s.owner, body.approach(), body.into());
            if (done[0] || body.act() != Act.ON_FIST) return;
            done[0] = true;
            FledgeBird small = body(s, chick);
            s.check(s.lofts().at(s.owner, small.getId()) && chick.hops == 1, "the chick should try, " + small.position().subtract(s.owner.position()) + " off, " + small.act() + ", seen " + Press.sees(s.owner, small, 0) + ", " + chick.hops);
            s.check(Play.onFist(s.owner) == null && body.act() != Act.ON_FIST, "and the other should have made way");
            s.done();
        });
    }

    // ---- What's in the hand, and what's said ----

    private static BlockHitResult on(BlockPos at) {
        return new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false);
    }

    private static void fullHand(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box(), perch = s.place(Fledge.PERCH.get(), s.home.offset(3, 0, 0));
        Bird bird = s.add(Stage.FLIER, Marks.PLAIN);
        s.lofts().reconcile(s.owner);
        ItemStack stone = new ItemStack(Items.STONE, 5);
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, stone);
        for (BlockPos at : List.of(box, perch)) for (boolean low : new boolean[] {false, true}) {
            s.owner.setShiftKeyDown(low);
            List<String> said = lines(s, () -> s.check(s.owner.gameMode.useItemOn(s.owner, s.level, stone, InteractionHand.MAIN_HAND, on(at)) == InteractionResult.FAIL, "it should do nothing"));
            s.check(said.equals(List.of("full_hand")), "and it should say why, not " + said);
            s.check(s.level.getBlockState(at.above()).isAir() && stone.getCount() == 5, "and nothing should be placed");
        }
        s.owner.setShiftKeyDown(false);
        FledgeBird body = body(s, bird);
        List<String> said = lines(s, () -> s.check(s.owner.interactOn(body, InteractionHand.MAIN_HAND, Vec3.ZERO) instanceof InteractionResult.Success, "or the stone is used on whatever is behind it"));
        s.check(said.equals(List.of("full_hand")) && body.free(), "the bird should stay, and it should say why, not " + said);
        s.done();
    }

    private static void told(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        Bird rider = s.loft().add(Stage.FLIER, Where.CARRIED);
        s.owner.setShiftKeyDown(true);
        s.owner.snapTo(Vec3.atBottomCenterOf(s.home).add(Numbers.HOME_BLOCKS + 6, 0, 0));
        List<String> said = lines(s, () -> s.check(!s.lofts().letGo(s.owner), "between home and away it isn't let go"));
        s.check(said.equals(List.of("too_near")) && rider.where == Where.CARRIED, "and they're told, not " + said);
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        said = lines(s, () -> s.lofts().letGo(s.owner));
        s.check(said.equals(List.of("full_hand")), "a full hand: " + said);
        s.loft().shrugAt = -1;
        said = lines(s, () -> s.lofts().letGo(s.owner));
        s.check(said.equals(List.of("full_hand")), "and not only the first time: " + said);
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        s.owner.setShiftKeyDown(false);
        s.goHome();
        // Twelve have a place, and the egg of a thirteenth waits.
        while (s.loft().places() < Numbers.MAX_BODIES) s.add(Stage.FLIER, Marks.PLAIN);
        Bird egg = s.egg(new Marks(Down.FROST, Crown.CAP, Wings.ONE, Tail.STUB, null));
        s.use(box);
        s.check(egg.ready && !egg.hatching(), "it should wait for room");
        said = lines(s, () -> s.use(box));
        s.check(said.equals(List.of("loft_full")), "pressed, it says what it waits for, not " + said);
        s.owner.setShiftKeyDown(true);
        said = lines(s, () -> s.use(box));
        s.check(said.equals(List.of("loft_full")), "crouching too, and not " + said);
        s.owner.setShiftKeyDown(false);
        BlockPos second = s.place(Fledge.NEST_BOX.get(), s.home.offset(-4, 0, 0));
        said = lines(s, () -> s.level.removeBlock(second, false));
        s.check(said.equals(List.of("other_box")), "with one box left: " + said);
        said = lines(s, () -> s.level.removeBlock(box, false));
        s.check(said.equals(List.of("no_box")), "with none left: " + said);
        s.done();
    }

    private static void recipes(GameTestHelper helper) {
        Scene s = new Scene(helper);
        List<ResourceKey<net.minecraft.world.item.crafting.Recipe<?>>> both = List.of(ResourceKey.create(Registries.RECIPE, DarkTorchMod.id("garden_fledge_nest_box")), ResourceKey.create(Registries.RECIPE, DarkTorchMod.id("garden_fledge_perch")));
        for (var r : both) s.check(!s.owner.getRecipeBook().contains(r), r + " is known already");
        ItemStack feather = new ItemStack(Items.FEATHER);
        s.owner.getInventory().add(feather);
        CriteriaTriggers.INVENTORY_CHANGED.trigger(s.owner, s.owner.getInventory(), new ItemStack(Items.FEATHER));
        for (var r : both) s.check(s.owner.getRecipeBook().contains(r), "a feather should unlock " + r);
        s.done();
    }

    // ---- What its owner is there to see ----

    private static void grows(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 0));
        Bird chick = s.add(Stage.CHICK, Marks.PLAIN);
        s.lofts().reconcile(s.owner);
        s.goAway();
        s.second();
        // Home, but too far off to see it, and then gone from the game and back.
        s.owner.snapTo(Vec3.atBottomCenterOf(s.home).add(-30, 0, 0), 90, 0);
        s.second();
        s.check(chick.stage == Stage.FLIER && s.loft().growing.contains(chick.id), "it's a flier from now on, though nobody has seen it");
        Lofts.discard(s.owner.getUUID());
        s.saveAndRead();
        Bird bird = s.loft().bird(chick.id);
        s.check(s.loft().growing.contains(chick.id), "that should be kept");
        helper.runAfterDelay(60, () -> {
            FledgeBird body = body(s, bird);
            s.check(body.stage() == Stage.CHICK && body.position().y < s.home.getY() + 1, "until they're near it's still a chick to look at, on the ground, not " + body.stage() + " at " + body.position());
            s.owner.snapTo(body.position().add(-8, 0, 0), 90, 0);
        });
        helper.runAfterDelay(100, () -> {
            s.check(body(s, bird).stage() == Stage.CHICK, "with their back to it, too");
            look(s.owner, body(s, bird).getEyePosition());
        });
        helper.runAfterDelay(300, () -> {
            FledgeBird body = body(s, bird);
            s.check(body.stage() == Stage.FLIER && s.loft().growing.isEmpty(), "looked at, it grows up");
            s.check(body.position().distanceTo(s.loft().seat(s.level, bird).at()) < 0.05 && s.loft().seat(s.level, bird).perch() != null, "and goes to its perch, not " + body.position());
            s.done();
        });
    }

    private static void front(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        Vec3 middle = Vec3.atBottomCenterOf(box);
        Direction front = s.level.getBlockState(box).getValue(NestBoxBlock.FACING);
        s.check(s.loft().inFront(s.level, middle.add(front.getUnitVec3().scale(2))) && !s.loft().inFront(s.level, middle.add(front.getUnitVec3().scale(-2))) && !s.loft().inFront(s.level, middle.add(front.getClockWise().getUnitVec3().scale(2))), "in front is in front");
        for (int i = 0; i < 9; i++) s.add(Stage.CHICK, Marks.PLAIN);
        for (Loft.Seat seat : s.loft().seats(s.level).values()) s.check(!s.loft().inFront(s.level, seat.at()), "somebody sits before the box, at " + seat.at().subtract(middle));
        s.done();
    }

    private static void aside(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        Direction front = s.level.getBlockState(box).getValue(NestBoxBlock.FACING);
        // Their owner looks from the side, right over where the chicks sit.
        s.owner.snapTo(Vec3.atBottomCenterOf(box).add(front.getClockWise().getUnitVec3().scale(4.5)));
        List<Bird> chicks = new ArrayList<>();
        for (int i = 0; i < 8; i++) chicks.add(s.add(Stage.CHICK, Marks.PLAIN));
        s.lofts().reconcile(s.owner);
        Vec3 egg = NestBoxBlock.egg(box, s.level.getBlockState(box)), owner = s.owner.position();
        s.check(chicks.stream().anyMatch(c -> FledgeBird.off(body(s, c).position(), egg, owner) < 0.75), "the test should put one in the way");
        Bird hatches = s.egg(new Marks(Down.FROST, Crown.CAP, Wings.ONE, Tail.STUB, null));
        s.use(box);
        s.check(hatches.hatching(), "it should hatch");
        helper.runAfterDelay(80, () -> {
            for (Bird c : chicks) s.check(FledgeBird.off(body(s, c).position(), egg, owner) >= 0.7, "one is still in the way, at " + body(s, c).position().subtract(egg));
        });
        helper.runAfterDelay(Numbers.HATCH_TICKS + 100, () -> {
            for (Bird c : chicks) s.check(body(s, c).position().distanceTo(s.loft().seat(s.level, c).at()) < 0.05, "afterwards they go back to their places");
            s.done();
        });
    }

    private static BlockHitResult aims(Scene s, Vec3 at) {
        Vec3 eye = s.owner.getEyePosition();
        return s.level.clip(new ClipContext(eye, eye.add(at.subtract(eye).scale(1.6)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, s.owner));
    }

    private static void targets(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        var state = s.level.getBlockState(box);
        Direction front = state.getValue(NestBoxBlock.FACING);
        Bird egg = s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), s.add(Stage.FLIER, Marks.PLAIN));
        egg.laidAt = 0;
        s.lofts().refresh(s.server, s.owner.getUUID(), s.loft());
        s.check(s.nestBox(box).hasEgg(), "there should be an egg in it");
        Vec3 foot = NestBoxBlock.egg(box, state), side = front.getClockWise().getUnitVec3(), middle = Vec3.atBottomCenterOf(box);
        s.owner.setShiftKeyDown(true);
        for (double far : new double[] {1.2, 1.45}) {
            s.owner.snapTo(middle.add(front.getUnitVec3().scale(far)));
            BlockHitResult hit = aims(s, foot.add(0, 0.4, 0));
            s.check(hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(box) && NestBoxBlock.atEgg(state, box, s.owner, hit), "from " + far + " the egg should be the egg");
            for (Vec3 wood : List.of(middle.add(front.getUnitVec3().scale(0.47)).add(0, 0.2, 0), middle.add(side.scale(0.42)).add(front.getUnitVec3().scale(0.3)).add(0, 0.37, 0), middle.add(side.scale(-0.4)).add(0, 1.0, 0).add(front.getUnitVec3().scale(-0.12)))) {
                hit = aims(s, wood);
                s.check(hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(box) && !NestBoxBlock.atEgg(state, box, s.owner, hit), "from " + far + " the wood at " + wood.subtract(middle) + " should be the wood, not " + hit.getLocation().subtract(middle));
            }
        }
        int kept = egg.kept;
        BlockHitResult hit = aims(s, foot.add(0, 0.4, 0));
        state.useWithoutItem(s.level, s.owner, hit);
        s.check(egg.kept != kept, "crouching at the egg turns it");
        s.owner.setShiftKeyDown(false);
        s.done();
    }

    private static void wall(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.check("wall".equals(Deeds.lasting(s.level.damageSources().inWall())), "it goes on hurting");
        Trip t = new Trip();
        t.committed = true;
        for (int now = 0; now < 200; now += 10) t.hit(Deeds.lasting(s.level.damageSources().inWall()), now);
        s.check(t.hits == 1, "ten seconds in a wall should be one hit, not " + t.hits);
        t.hit(Deeds.lasting(s.level.damageSources().inWall()), 200 + Numbers.LASTING_HARM_GAP);
        s.check(t.hits == 2, "and another wall another");
        s.done();
    }

    private static void swung(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        BlockPos perch = s.place(Fledge.PERCH.get(), s.home.offset(3, 0, 0));
        Bird bird = s.add(Stage.FLIER, Marks.PLAIN);
        s.lofts().reconcile(s.owner);
        FledgeBird body = body(s, bird);
        List<Act> did = new ArrayList<>();
        s.check(Play.start(s.owner, body, 0), "it should come");
        boolean[] pressed = new boolean[1];
        helper.onEachTick(() -> {
            if (did.isEmpty() || did.getLast() != body.act()) did.add(body.act());
            Course.Aim aim = body.aim();
            if (pressed[0] || aim == null || aim.opens() <= 0) return;
            pressed[0] = true;
            s.use(perch);
            // Too early, it lands at their feet, not two blocks from where the arm was.
            s.owner.snapTo(Vec3.atBottomCenterOf(perch).add(-1.8, 0, 0.2));
            s.check(Play.lift(s.owner, body.approach(), body.into()) == Pressed.EARLY, "that should be too early");
        });
        helper.runAfterDelay(400, () -> {
            s.check(pressed[0] && did.contains(Act.EARLY_MISS) && did.stream().filter(a -> a == Act.NO_PERCH).count() == 1, "it should have come down where the arm isn't, once, and it did " + did);
            s.check(body.position().distanceTo(s.loft().seat(s.level, bird).at()) < 0.05, "and then to where it is");
            s.done();
        });
    }

    private static void puff(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        s.loft().add(Stage.EGG, Where.CARRIED);
        s.loft().trip = new Trip();
        s.lofts().sling(s.owner);
        Sling[] was = {s.owner.getData(Fledge.SLING)};
        int[] puffs = new int[1];
        s.check(was[0].hasEgg() && was[0].eggFill() == null, "at home there's no colour on it");
        s.check(!Sling.begins(null, was[0]) && !Sling.begins(Sling.EMPTY, was[0]), "picking it up is nothing");
        helper.onEachTick(() -> {
            Sling now = s.owner.getData(Fledge.SLING);
            if (Sling.begins(was[0], now)) puffs[0]++;
            was[0] = now;
        });
        helper.runAfterDelay(30, () -> {
            s.check(puffs[0] == 0, "not before it's sixty-four blocks out");
            s.goAway();
        });
        helper.runAfterDelay(120, () -> {
            s.check(puffs[0] == 1 && s.loft().trip.committed, "there should have been one puff, and there were " + puffs[0]);
            s.check(!Sling.begins(null, was[0]), "and none for somebody who joins the game with it");
            s.done();
        });
    }

    private static void wings(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Marks m = Marks.PLAIN.released(Down.FROST);
        s.check(m.wingOuter() == Down.FROST, "the first release always shows");
        m = m.released(Down.BRINE);
        s.check(m.wingOuter() == Down.BRINE, "in one depth the latest wins");
        m = m.released(Down.EMBER).released(Down.DUN);
        s.check(m.wingOuter() == Down.EMBER, "the overworld doesn't paint over the Nether");
        m = m.released(Down.VIOLET).released(Down.EMBER);
        s.check(m.wingOuter() == Down.VIOLET, "nor the Nether over the End");
        m = m.released(Down.CHESED).released(Down.KETER).released(Down.VIOLET);
        s.check(m.wingOuter() == Down.CHESED, "nor a higher floor over a deeper");
        s.check(m.released(Down.MALKUTH).wingOuter() == Down.MALKUTH, "deeper always does");
        s.done();
    }

    private static void stares(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 0));
        s.place(Fledge.PERCH.get(), s.home.offset(-3, 0, 3));
        List<Bird> all = List.of(s.add(Stage.FLIER, Marks.PLAIN), s.add(Stage.FLIER, Marks.PLAIN), s.add(Stage.CHICK, Marks.PLAIN));
        s.owner.snapTo(Vec3.atBottomCenterOf(box).add(2, 0, 2));
        s.lofts().reconcile(s.owner);
        Bird order = s.egg(new Marks(Down.KETER, Crown.HALO, Wings.ONE, Tail.KETER_PLUME, null));
        s.use(box);
        s.check(order.hatching() && order.marks.order() == Order.LIVING_ONE, "an order bird should hatch");
        long crown = order.hatchStart + 174;
        helper.onEachTick(() -> {
            long into = s.level.getGameTime() - crown;
            if (into < 16 || into > FledgeBird.STARES - 2) return;
            FledgeBird it = body(s, order);
            for (Bird b : all) {
                FledgeBird body = body(s, b);
                Vec3 way = it.position().subtract(body.position());
                float off = Math.abs(net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-way.x, way.z)) - body.getYRot()));
                s.check(body.eyes() == it && body.act() == Act.SIT && off < 2, into + " ticks after the crown one does " + body.act() + ", turned " + off + " away");
            }
            if (into == FledgeBird.STARES - 2) helper.runAfterDelay(1, s::done);
        });
    }

    private static void slept(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        List<Bird> out = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            s.place(Fledge.PERCH.get(), s.home.offset(3, 0, i * 2 - 2));
            Bird b = s.loft().add(Stage.FLIER, Where.FLYING);
            b.flightLeft = 5000;
            out.add(b);
        }
        // Not home yet, so that they aren't beaten there.
        s.goAway();
        NeoForge.EVENT_BUS.post(new PlayerWakeUpEvent(s.owner, true, true));
        s.check(out.stream().allMatch(b -> b.flightLeft == 5000), "getting up in the night changes nothing");
        s.owner.snapTo(Vec3.atBottomCenterOf(s.home).add(-20, 0, 0));
        NeoForge.EVENT_BUS.post(new PlayerWakeUpEvent(s.owner, false, false));
        for (Bird b : out) {
            s.check(b.where == Where.NEST, "it should be home");
            FledgeBird body = body(s, b);
            s.check(body.act() == Act.SLEEP && body.position().distanceTo(s.loft().seat(s.level, b).at()) < 0.05, "and asleep on its perch, not " + body.act());
        }
        s.done();
    }

    private static void tails(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.check(Tail.CHESED_LOTUS.floor() == Down.CHESED && Tail.PARADISE_SPRIG.floor() == Down.PARADISE && Tail.DAAT_FORK.floor() == Down.DAAT, "each is its floor's");
        for (Tail t : Tail.values()) s.check((t.floor() != null) == (t.ordinal() >= Tail.KETER_PLUME.ordinal()) && Tail.floor(t.name()) == t.floor(), t + " is from " + t.floor());
        for (Order o : Order.values()) s.check(o.tail.floor() == o.down, o + " has its floor's own tail");
        s.done();
    }

    /** Test 12: a change of dimension, however the numbers fall, is no way travelled. */
    private static void dimension(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.egg(Marks.PLAIN);
        Trip t = s.loft().trip;
        double[] before = t.gone.clone();
        Vec3 at = s.owner.position();
        // Three blocks off by the numbers, which is no teleport's distance.
        s.loft().last = at.add(3, 0, 0);
        s.loft().lastLevel = Level.NETHER;
        Deeds.moved(s.owner);
        s.check(java.util.Arrays.equals(before, t.gone), "coming out of the Nether should add nothing");
        s.owner.snapTo(at.add(AHEAD));
        Deeds.moved(s.owner);
        s.check(java.util.Arrays.stream(t.gone).sum() - java.util.Arrays.stream(before).sum() == 1, "and the next step one block");
        s.done();
    }
}
