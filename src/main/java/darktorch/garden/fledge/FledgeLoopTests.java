package darktorch.garden.fledge;

import static darktorch.garden.fledge.FledgeTests.trip;

import darktorch.abyss.Abyss;
import darktorch.abyss.Paradise;
import darktorch.garden.fledge.FledgeTests.Scene;
import darktorch.relic.Captives;
import darktorch.relic.LittleArk;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent;

/** The loft's whole round, a rule to a test: the trip and its four marks, the egg, hatching, growing, riding, coming home and laying, and that nothing can go wrong with a bird or its box. */
final class FledgeLoopTests {
    private FledgeLoopTests() {}

    private static final Marks ONE = new Marks(Down.FROST, Crown.CAP, Wings.TWO, Tail.BLACK_PLUMES, null), OTHER = new Marks(Down.EMBER, Crown.CROOKED, Wings.THREE, Tail.FISH, null);
    private static final Vec3 HOME = Vec3.ZERO;

    static void register(RegisterGameTestsEvent event) {
        FledgeTests.add(event, "the_deeper_place_wins", h -> plain(h, FledgeLoopTests::deeper));
        FledgeTests.add(event, "a_cave_near_home_does_not_beat_the_sea_far_out", h -> plain(h, FledgeLoopTests::farthest));
        FledgeTests.add(event, "outside_the_lofts_world_far_is_from_where_you_came_in", h -> plain(h, FledgeLoopTests::entry));
        FledgeTests.add(event, "each_floor_of_the_abyss_is_its_own_place", h -> plain(h, FledgeLoopTests::floors));
        FledgeTests.add(event, "ten_seconds_of_darkness_is_soot_and_nine_is_not", FledgeLoopTests::soot);
        FledgeTests.add(event, "low_under_the_land_is_slate_and_teaches_the_drop", FledgeLoopTests::slate);
        FledgeTests.add(event, "hits_decide_the_crown", h -> plain(h, FledgeLoopTests::crowns));
        FledgeTests.add(event, "a_death_decides_the_crown", h -> plain(h, FledgeLoopTests::dead));
        FledgeTests.add(event, "a_blow_is_a_hit_and_a_veil_is_not", FledgeLoopTests::hits);
        FledgeTests.add(event, "eight_seconds_of_burning_is_one_hit", FledgeLoopTests::burning);
        FledgeTests.add(event, "the_longest_way_decides_the_wings", h -> plain(h, FledgeLoopTests::ways));
        FledgeTests.add(event, "a_fall_adds_nothing", h -> plain(h, FledgeLoopTests::fall));
        FledgeTests.add(event, "a_teleport_adds_nothing", h -> plain(h, FledgeLoopTests::teleport));
        FledgeTests.add(event, "sprint_jumping_is_on_foot", h -> plain(h, FledgeLoopTests::jumping));
        FledgeTests.add(event, "the_last_deed_wins_but_a_boss_outranks_it", h -> plain(h, FledgeLoopTests::tails));
        FledgeTests.add(event, "peaceful_deeds_are_noticed", FledgeLoopTests::peaceful);
        FledgeTests.add(event, "a_boss_that_falls_near_is_credited", FledgeLoopTests::bosses);
        FledgeTests.add(event, "the_same_trip_gives_the_same_chick", FledgeLoopTests::same);
        FledgeTests.add(event, "a_trip_begins_sixty_four_blocks_out", FledgeLoopTests::commit);
        FledgeTests.add(event, "nothing_before_the_trip_begins_counts", FledgeLoopTests::before);
        FledgeTests.add(event, "an_egg_that_went_nowhere_goes_back_unchanged", FledgeLoopTests::back);
        FledgeTests.add(event, "only_the_nest_ends_the_trip", FledgeLoopTests::ends);
        FledgeTests.add(event, "dying_and_a_restart_keep_the_egg_and_the_rider", FledgeLoopTests::kept);
        FledgeTests.add(event, "the_first_box_brings_the_stray_and_its_egg", FledgeLoopTests::stray);
        FledgeTests.add(event, "in_a_closed_room_the_stray_comes_out_of_the_box", FledgeLoopTests::indoors);
        FledgeTests.add(event, "taking_the_strays_egg_brings_another_at_once", FledgeLoopTests::another);
        FledgeTests.add(event, "an_egg_hatches_as_its_trip_and_goes_to_its_seat", FledgeLoopTests::hatches);
        FledgeTests.add(event, "leaving_mid_hatch_leaves_one_chick", FledgeLoopTests::leaves);
        FledgeTests.add(event, "a_restart_mid_hatch_leaves_one_chick", FledgeLoopTests::restarts);
        FledgeTests.add(event, "an_egg_keeps_the_face_up_and_the_one_its_parent_kept", FledgeLoopTests::inherits);
        FledgeTests.add(event, "a_kept_mark_remembers_the_trip_that_earned_it", FledgeLoopTests::remembers);
        FledgeTests.add(event, "chicks_grow_when_their_owner_comes_home", FledgeLoopTests::grows);
        FledgeTests.add(event, "crouch_and_use_takes_a_flier_along", FledgeLoopTests::rides);
        FledgeTests.add(event, "a_press_lets_go_only_when_it_may", FledgeLoopTests::press);
        FledgeTests.add(event, "letting_go_colours_the_wings_and_teaches", FledgeLoopTests::teaches);
        FledgeTests.add(event, "a_flier_home_again_lays_one_egg", FledgeLoopTests::lays);
        FledgeTests.add(event, "with_every_box_taken_it_lays_when_one_is_free", FledgeLoopTests::owes);
        FledgeTests.add(event, "a_thirteenth_egg_waits_for_room", FledgeLoopTests::thirteenth);
        FledgeTests.add(event, "birds_take_perches_in_the_order_they_came", FledgeLoopTests::perches);
        FledgeTests.add(event, "a_swung_perch_takes_its_bird_along", FledgeLoopTests::swings);
        FledgeTests.add(event, "nothing_breaks_a_box_but_its_owner", FledgeLoopTests::safe);
        FledgeTests.add(event, "no_box_or_perch_in_the_abyss", h -> plain(h, FledgeLoopTests::abyss));
        FledgeTests.add(event, "breaking_the_only_box_loses_nothing", FledgeLoopTests::broken);
        FledgeTests.add(event, "nothing_can_be_done_to_a_bird", FledgeLoopTests::unharmed);
        FledgeTests.add(event, "the_little_ark_refuses_a_bird", FledgeLoopTests::ark);
        FledgeTests.add(event, "the_altar_refuses_a_bird", FledgeLoopTests::altar);
    }

    /** A test that needs no world. */
    private interface Rule {
        void check(Checks c);
    }

    private interface Checks {
        void that(boolean right, String wrong);
    }

    private static void plain(GameTestHelper helper, Rule rule) {
        rule.check((right, wrong) -> {
            if (!right) throw helper.assertionException(Component.literal(wrong));
        });
        helper.succeed();
    }

    private static Trip begun() {
        Trip t = new Trip();
        t.committed = true;
        return t;
    }

    // ---- Down ----

    private static void deeper(Checks c) {
        Trip t = begun();
        t.read(Down.BRINE, new Vec3(5000, 0, 0), HOME);
        t.read(Down.EMBER, new Vec3(1, 0, 0), null);
        c.that(t.down() == Down.EMBER, "the Nether is deeper than any sea, and it's " + t.down());
        t.read(Down.KETER, new Vec3(1, 0, 0), null);
        t.read(Down.VIOLET, new Vec3(900, 0, 0), null);
        c.that(t.down() == Down.KETER, "Keter is deeper than the End, and it's " + t.down());
        t.read(Down.FROST, new Vec3(9000, 0, 0), HOME);
        c.that(t.down() == Down.KETER, "coming back up changed it to " + t.down());
    }

    private static void farthest(Checks c) {
        Trip t = begun();
        t.read(Down.DUN, new Vec3(70, 0, 0), HOME);
        t.read(Down.BRINE, new Vec3(300, 0, 0), HOME);
        t.read(Down.SLATE, new Vec3(80, 0, 0), HOME);
        c.that(t.down() == Down.BRINE, "it's " + t.down());
        t.read(Down.SOOT, new Vec3(299, 0, 0), HOME);
        c.that(t.down() == Down.SOOT, "at the farthest point it's read again, and it's " + t.down());
    }

    private static void entry(Checks c) {
        Trip t = begun();
        // Far from the middle of that world, but no distance from where they came in.
        t.read(Down.DUN, new Vec3(5000, 0, 0), null);
        t.read(Down.FROST, new Vec3(4900, 0, 0), null);
        t.read(Down.BRINE, new Vec3(5010, 0, 0), null);
        c.that(t.down() == Down.FROST, "a hundred blocks from the way in beats ten, and it's " + t.down());
    }

    private static void floors(Checks c) {
        Down[] all = {Down.KETER, Down.CHOKMAH, Down.BINAH, Down.DAAT, Down.CHESED, Down.GEVURAH, Down.TIFERET, Down.NETZACH, Down.HOD, Down.YESOD, Down.MALKUTH, Down.MALKUTH, Down.MALKUTH};
        for (int i = 0; i < all.length; i++) c.that(Places.floor(i) == all[i], "slab " + i + " reads as " + Places.floor(i));
        c.that(Places.floor(-1) == null && Places.floor(all.length) == null, "past the last floor there's none");
        for (int i = 1; i < 10; i++) c.that(all[i].depth > all[i - 1].depth, all[i] + " should be deeper than " + all[i - 1]);
        c.that(Down.PARADISE.depth > Down.MALKUTH.depth && Down.KETER.depth > Down.VIOLET.depth, "Paradise is last, and the Abyss is below the End");
        for (Down d : Down.values()) c.that(d.twoTone() == d.depth >= Down.KETER.depth, "only the Abyss gives a breast of its own, and not " + d);
    }

    private static void soot(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Vec3 at = s.owner.position();
        s.check(Places.down(s.level, at, Numbers.SOOT_SECONDS) == Down.SOOT, "ten seconds should give soot");
        s.check(Places.down(s.level, at, Numbers.SOOT_SECONDS - 1) != Down.SOOT, "nine shouldn't");
        s.done();
    }

    private static void slate(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos at = s.home.above(2), roof = at.above(Numbers.SLATE_COVER);
        Vec3 feet = Vec3.atBottomCenterOf(at);
        s.check(at.getY() < Numbers.SLATE_HEIGHT, "the test should be low down, not at " + at.getY());
        s.level.setBlock(roof.below(), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
        s.check(Places.down(s.level, feet, 0) != Down.SLATE, "fifteen blocks under isn't deep");
        s.level.setBlock(roof, Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
        s.check(Places.down(s.level, feet, 0) == Down.SLATE && Places.teaches(s.level, feet, true) == Manoeuvre.DROP, "sixteen is");
        s.level.setBlock(roof, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        s.level.setBlock(roof.below(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        s.check(Places.teaches(s.level, feet, true) == Manoeuvre.SKIM && Places.teaches(s.level, feet, false) == null, "water teaches the skim, and low dry ground nothing");
        s.check(Places.teaches(s.level, new Vec3(feet.x, Numbers.HIGH_GROUND, feet.z), false) == Manoeuvre.STALL, "high ground teaches the stall");
        s.done();
    }

    // ---- Crown ----

    private static Trip hit(int times) {
        Trip t = begun();
        for (int i = 0; i < times; i++) t.hit(null, i);
        return t;
    }

    private static void crowns(Checks c) {
        c.that(hit(0).crown() == Crown.HALO && hit(1).crown() == Crown.CAP && hit(5).crown() == Crown.CAP && hit(6).crown() == Crown.SHARD, "0, 1, 5 and 6 should give halo, cap, cap and shard");
        c.that(hit(0).crack() == 0 && hit(1).crack() == 1 && hit(5).crack() == 1 && hit(60).crack() == 2, "the shell should crack at the first hit and the sixth");
    }

    private static void dead(Checks c) {
        for (int n : new int[] {0, 3, 9}) {
            Trip t = hit(n);
            t.died = true;
            c.that(t.crown() == Crown.CROOKED, n + " hits and a death gave " + t.crown());
        }
    }

    /** Somebody who can be hurt, on a trip. */
    private static Scene hurtable(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.owner.setGameMode(GameType.SURVIVAL);
        s.egg(new Marks(Down.DUN, Crown.HALO, Wings.ONE, Tail.STUB, null));
        return s;
    }

    /** Each blow has to be harder than the last, if it comes on top of it. */
    private static void hurt(Scene s, DamageSource by) {
        hurt(s, by, 2);
    }

    private static void hurt(Scene s, DamageSource by, float hard) {
        s.owner.setHealth(s.owner.getMaxHealth());
        s.check(s.owner.hurtServer(s.level, by, hard), "it should hurt");
    }

    private static void hits(GameTestHelper helper) {
        Scene s = hurtable(helper);
        s.owner.setHealth(4);
        s.check(s.loft().trip.hits == 0, "a veil sets the health outright, and that isn't a hit");
        hurt(s, s.level.damageSources().cactus());
        s.check(s.loft().trip.hits == 1, "a blow is a hit, and there are " + s.loft().trip.hits);
        Sling back = s.owner.getData(Fledge.SLING);
        s.check(back.crack() == 1 && back.peepAt() != EggLook.NEVER, "it should show on the shell at once");
        s.owner.setAbsorptionAmount(0);
        s.loft().trip = new Trip();
        hurt(s, s.level.damageSources().cactus(), 4);
        s.check(s.loft().trip.hits == 0, "before the trip begins nothing counts");
        s.done();
    }

    private static void burning(GameTestHelper helper) {
        Scene s = hurtable(helper);
        for (int i = 0; i <= 8; i++) helper.runAfterDelay(1 + i * 20, () -> hurt(s, s.level.damageSources().onFire()));
        helper.runAfterDelay(165, () -> s.check(s.loft().trip.hits == 1, "eight seconds of it is " + s.loft().trip.hits + " hits"));
        helper.runAfterDelay(161 + Numbers.LASTING_HARM_GAP + 5, () -> {
            hurt(s, s.level.damageSources().onFire());
            s.check(s.loft().trip.hits == 2, "after a rest it's another");
            hurt(s, s.level.damageSources().drown(), 4);
            s.check(s.loft().trip.hits == 3, "drowning is something else");
            s.done();
        });
    }

    // ---- Wings ----

    private static void ways(Checks c) {
        Trip t = begun();
        Deeds.go(t, Trip.Way.FOOT, new Vec3(5, 0, 0));
        Deeds.go(t, Trip.Way.CARRIED, new Vec3(0, 0, 5));
        c.that(t.wings() == Wings.ONE, "a tie goes to the fewer");
        Deeds.go(t, Trip.Way.CARRIED, new Vec3(1, 0, 0));
        Deeds.go(t, Trip.Way.AIR, new Vec3(6, 0, 0));
        c.that(t.wings() == Wings.TWO, "a boat went farthest, with a tie, and it's " + t.wings());
        Deeds.go(t, Trip.Way.AIR, new Vec3(1, 0, 0));
        c.that(t.wings() == Wings.THREE, "the air went farthest");
        c.that(Deeds.way(true, false, false, 99) == Trip.Way.CARRIED && Deeds.way(false, true, false, 0) == Trip.Way.CARRIED && Deeds.way(false, false, true, 0) == Trip.Way.AIR, "riding, water and wings");
    }

    private static void fall(Checks c) {
        Trip t = begun();
        for (int i = 0; i < 200; i++) Deeds.go(t, Trip.Way.AIR, new Vec3(0, -3, 0));
        c.that(t.gone[Trip.Way.AIR.ordinal()] == 0, "it added " + t.gone[Trip.Way.AIR.ordinal()]);
    }

    private static void teleport(Checks c) {
        Trip t = begun();
        Deeds.go(t, Trip.Way.FOOT, new Vec3(Numbers.TELEPORT_BLOCKS + 1, 0, 0));
        c.that(t.gone[Trip.Way.FOOT.ordinal()] == 0, "it counted");
    }

    private static void jumping(Checks c) {
        c.that(Deeds.way(false, false, false, 12) == Trip.Way.FOOT && Deeds.way(false, false, false, Numbers.AIRBORNE_TICKS) == Trip.Way.FOOT, "a jump is over in twelve ticks");
        c.that(Deeds.way(false, false, false, Numbers.AIRBORNE_TICKS + 1) == Trip.Way.AIR, "longer than a second is through the air");
    }

    // ---- Tail ----

    private static void tails(Checks c) {
        Trip t = begun();
        c.that(t.tail() == Tail.STUB, "with nothing done it's a stub");
        t.did(Tail.FISH);
        t.did(Tail.BOB);
        c.that(t.tail() == Tail.BOB, "the last of two");
        t.did(Tail.STREAMER);
        t.did(Tail.WHEAT);
        c.that(t.tail() == Tail.STREAMER, "a boss outranks what came after");
        t.did(Tail.SPINED_FAN);
        c.that(t.tail() == Tail.SPINED_FAN, "the later of two bosses");
    }

    private static void peaceful(GameTestHelper helper) {
        Scene s = hurtable(helper);
        NeoForge.EVENT_BUS.post(new PlayerWakeUpEvent(s.owner, false, false));
        s.check(s.loft().trip.tail() == Tail.STUB, "a night at home is nothing");
        s.goAway();
        NeoForge.EVENT_BUS.post(new PlayerWakeUpEvent(s.owner, true, true));
        s.check(s.loft().trip.tail() == Tail.STUB, "getting up early is nothing");
        NeoForge.EVENT_BUS.post(new PlayerWakeUpEvent(s.owner, false, false));
        s.check(s.loft().trip.tail() == Tail.CRESCENT, "a night away is a crescent");
        FishingHook hook = new FishingHook(s.owner, s.level, 0, 0);
        NeoForge.EVENT_BUS.post(new ItemFishedEvent(List.of(new ItemStack(Items.STICK)), 1, hook));
        s.check(s.loft().trip.tail() == Tail.CRESCENT, "a stick isn't a fish");
        NeoForge.EVENT_BUS.post(new ItemFishedEvent(List.of(new ItemStack(Items.COD)), 1, hook));
        s.check(s.loft().trip.tail() == Tail.FISH, "a cod is");
        BlockPos at = s.home.above(2);
        CropBlock wheat = (CropBlock) Blocks.WHEAT;
        Block.dropResources(wheat.getStateForAge(3), s.level, at, null, s.owner, ItemStack.EMPTY);
        s.check(s.loft().trip.tail() == Tail.FISH, "green wheat isn't a harvest");
        Block.dropResources(wheat.getStateForAge(wheat.getMaxAge()), s.level, at, null, s.owner, ItemStack.EMPTY);
        s.check(s.loft().trip.tail() == Tail.WHEAT, "ripe wheat is");
        NeoForge.EVENT_BUS.post(new TradeWithVillagerEvent(s.owner, null, null));
        s.check(s.loft().trip.tail() == Tail.BOB, "a trade is a bob");
        helper.killAllEntities();
        s.done();
    }

    private static void bosses(GameTestHelper helper) {
        Scene s = hurtable(helper);
        LivingEntity guardian = EntityTypes.ELDER_GUARDIAN.create(s.level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        guardian.snapTo(s.owner.position().add(Numbers.BOSS_CREDIT_BLOCKS + 10, 3, 0));
        guardian.die(s.level.damageSources().generic());
        s.check(s.loft().trip.tail() == Tail.STUB, "too far off, and no hand in it");
        LivingEntity second = EntityTypes.ELDER_GUARDIAN.create(s.level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        second.snapTo(s.owner.position().add(10, 3, 0));
        second.hurtServer(s.level, s.level.damageSources().playerAttack(s.owner), 1);
        second.snapTo(s.owner.position().add(Numbers.BOSS_CREDIT_BLOCKS + 10, 3, 0));
        second.die(s.level.damageSources().generic());
        s.check(s.loft().trip.tail() == Tail.SPINED_FAN, "whoever hurt it is credited from anywhere");
        s.loft().trip = begun();
        LivingEntity wither = EntityTypes.WITHER.create(s.level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        wither.snapTo(s.owner.position().add(20, 3, 0));
        wither.die(s.level.damageSources().generic());
        s.check(s.loft().trip.tail() == Tail.BLACK_PLUMES, "whoever stands near is credited");
        s.check(Deeds.boss(EntityTypes.ENDER_DRAGON) == Tail.STREAMER && Deeds.boss(darktorch.endgame.Endgame.ABADDON.get()) == Tail.BURNT_PINION && Deeds.boss(EntityTypes.PIG) == null, "the other two");
        s.done();
    }

    private static void same(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        Bird[] two = new Bird[2];
        for (int i = 0; i < 2; i++) {
            two[i] = s.egg(ONE);
            s.use(box);
            s.check(two[i].hatching() && two[i].stage == Stage.CHICK, "it should be hatching");
            two[i].hatchStart -= Numbers.HATCH_TICKS;
            Lofts.tick(s.server);
        }
        s.check(two[0].marks.equals(two[1].marks) && two[0].marks.equals(ONE), "they came out as " + two[0].marks + " and " + two[1].marks);
        s.done();
    }

    // ---- The egg and the trip ----

    private static void commit(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Vec3 home = Vec3.atBottomCenterOf(s.home);
        for (Vec3 way : new Vec3[] {new Vec3(1, 0, 0), new Vec3(0, 0, -1), new Vec3(0, 1, 0), new Vec3(0, -1, 0)}) {
            s.loft().birds.clear();
            s.loft().trip = new Trip();
            s.loft().add(Stage.EGG, Where.CARRIED);
            s.owner.snapTo(home.add(way.scale(Numbers.COMMIT_BLOCKS - 1)));
            s.second();
            s.check(!s.loft().trip.committed && s.owner.getData(Fledge.SLING).eggFill() == null, "63 blocks " + way + " is too near");
            s.owner.snapTo(home.add(way.scale(Numbers.COMMIT_BLOCKS)));
            s.second();
            s.check(s.loft().trip.committed, "64 blocks " + way + " is far enough");
        }
        s.goHome();
        s.loft().birds.clear();
        s.done();
    }

    private static void before(GameTestHelper helper) {
        Scene s = hurtable(helper);
        s.loft().trip = new Trip();
        hurt(s, s.level.damageSources().cactus());
        Deeds.did(s.owner, Tail.FISH);
        s.loft().dark = 50;
        s.goAway();
        s.second();
        s.check(s.loft().trip.committed, "it should have begun");
        s.check(s.loft().trip.hits == 0 && s.loft().trip.tail() == Tail.STUB && s.loft().trip.down() != Down.SOOT, "something from before was counted: " + s.loft().trip.marks());
        for (int i = 0; i < 40; i++) if (s.loft().trip.climb()) s.lofts().sling(s.owner);
        Sling back = s.owner.getData(Fledge.SLING);
        s.check(back.eggFill() == s.loft().trip.down() && back.eggFilled() == Numbers.FILL_STEPS, "the colour should have climbed: " + back);
        s.done();
    }

    private static void back(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        Bird flier = s.add(Stage.FLIER, ONE);
        Bird egg = s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), flier);
        egg.kept = Face.TAIL.ordinal();
        s.use(box);
        s.check(egg.where == Where.CARRIED && !s.nestBox(box).hasEgg(), "it should be on the back and not in the box");
        s.check(s.owner.getData(Fledge.SLING).eggKept() == Face.TAIL.ordinal() + 1, "its shape should show on the back");
        s.use(box);
        s.check(egg.where == Where.NEST && egg.stage == Stage.EGG && !egg.ready && egg.kept == Face.TAIL.ordinal() && egg.from.equals(ONE), "it should be back as it was");
        s.check(s.nestBox(box).hasEgg() && s.nestBox(box).turn() == Face.TAIL.ordinal() && egg.id.equals(s.nestBox(box).eggBird()) && !s.owner.getData(Fledge.SLING).hasEgg(), "the box should show it");
        s.done();
    }

    private static void ends(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        Bird egg = s.loft().add(Stage.EGG, Where.CARRIED);
        s.goAway();
        s.second();
        s.goHome();
        s.second();
        s.check(s.loft().trip.committed && egg.where == Where.CARRIED, "walking home shouldn't end it");
        s.goAway();
        s.owner.kill(s.level);
        s.owner = s.server.getPlayerList().respawn(s.owner, false, Entity.RemovalReason.KILLED);
        s.check(s.loft().trip.committed && s.loft().trip.died && egg.where == Where.CARRIED, "nor should dying");
        s.goHome();
        s.use(box);
        s.check(egg.stage == Stage.CHICK && egg.marks.crown() == Crown.CROOKED && !s.loft().trip.committed, "setting it down should, and it's " + egg.marks);
        s.done();
    }

    private static void kept(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Bird egg = s.egg(ONE);
        s.bird().marks = OTHER;
        s.lofts().sling(s.owner);
        s.goAway();
        s.owner.kill(s.level);
        s.owner = s.server.getPlayerList().respawn(s.owner, false, Entity.RemovalReason.KILLED);
        Sling back = s.owner.getData(Fledge.SLING);
        s.check(back.hasEgg() && OTHER.equals(back.flier()), "both should be on the back of whoever comes back");
        s.saveAndRead();
        Bird again = s.loft().carried(Stage.EGG);
        s.check(again != null && again != egg && again.id.equals(egg.id) && s.bird().where == Where.CARRIED, "both should come through a restart");
        Trip t = s.loft().trip;
        s.check(t.committed && t.died && t.marks().tail() == Tail.BLACK_PLUMES && t.wings() == Wings.TWO && t.down() == Down.FROST, "the trip came back as " + t.marks());
        s.goHome();
        s.loft().birds.clear();
        s.done();
    }

    // ---- The stray ----

    /** Under the open sky, clear of the test's own walls and ceiling. */
    private static void stray(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.home.offset(14, 2, 0);
        first(s, box);
        helper.runAfterDelay(Numbers.STRAY_ARRIVES + 40, () -> {
            Bird stray = s.loft().stray();
            s.check(stray != null && stray.stage == Stage.FLIER && s.all().size() == 1 && s.all().getFirst().stray(), "it should have come");
            s.check(s.all().getFirst().act() == Act.FLY_IN && !s.nestBox(box).hasEgg(), "it should be on its way down with no egg yet, not " + s.all().getFirst().act());
        });
        helper.runAfterDelay(Numbers.STRAY_ARRIVES + FledgeBird.RINGS_TICKS + Numbers.LAY_TICKS + 120, () -> settled(s, box));
    }

    /** In a closed room, which is what a test is run in, it comes up out of the box. */
    private static void indoors(GameTestHelper helper) {
        Scene s = new Scene(helper);
        first(s, s.home);
        helper.runAfterDelay(Numbers.STRAY_ARRIVES + 5, () -> s.check(s.all().size() == 1 && s.all().getFirst().act() == Act.LAY, "it should be laying already"));
        helper.runAfterDelay(Numbers.STRAY_ARRIVES + Numbers.LAY_TICKS + 120, () -> settled(s, s.home));
    }

    private static void first(Scene s, BlockPos box) {
        s.loft().birds.clear();
        s.loft().home = null;
        s.place(Fledge.NEST_BOX.get(), box);
        s.check(s.loft().home != null && s.loft().home.pos().equals(box), "the first box is home");
        s.check(!s.loft().strayCalled, "no stray comes before they've been asked about sounds and flashes");
        s.lofts().set(s.owner, new Settings(false, true, true));
        s.check(s.loft().strayCalled && !s.loft().settings.quiet(), "and now one does");
    }

    private static void settled(Scene s, BlockPos box) {
        s.check(s.nestBox(box).hasEgg() && s.nestBox(box).eggKept() == 0, "there should be a plain egg");
        FledgeBird body = s.all().getFirst();
        s.check(body.act() == Act.SIT && body.position().distanceTo(NestBoxBlock.roof(box, s.level.getBlockState(box))) < 0.05, "it should be on the roof, and it's at " + body.position() + " in " + body.act());
        s.check(s.loft().birds.size() == 2, "one bird and one egg, not " + s.loft().birds.size());
        s.done();
    }

    /** A box with the stray at home and its egg laid. */
    private static BlockPos withStray(Scene s) {
        BlockPos box = s.box();
        Bird stray = s.add(Stage.FLIER, Marks.PLAIN);
        stray.stray = true;
        s.loft().strayCalled = true;
        s.lofts().placed(s.level, box, s.owner.getUUID(), true);
        s.check(s.nestBox(box).hasEgg(), "there should be an egg to begin with");
        return box;
    }

    private static void another(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = withStray(s);
        java.util.UUID first = s.nestBox(box).eggBird();
        s.use(box);
        s.check(s.loft().carried(Stage.EGG).id.equals(first), "the first should be on the back");
        s.check(s.nestBox(box).hasEgg() && !first.equals(s.nestBox(box).eggBird()), "another should be there at once");
        s.use(box);
        s.check(s.loft().birds.stream().filter(Bird::plain).count() == 1 && first.equals(s.nestBox(box).eggBird()), "put back, there should be just the one");
        s.use(box);
        s.loft().trip = trip(ONE);
        s.use(box);
        Bird chick = s.loft().bird(first);
        s.check(chick.hatching() && s.nestBox(box).hatchStart() == chick.hatchStart && first.equals(s.nestBox(box).eggBird()), "the box should show the one that hatches");
        helper.runAfterDelay(Numbers.HATCH_TICKS + 2, () -> s.check(!s.nestBox(box).hasEgg(), "no egg comes up through the chick that's just out"));
        helper.runAfterDelay(Numbers.HATCH_TICKS + Numbers.CLEARS_TICKS + 2, () -> {
            s.check(s.all().stream().noneMatch(b -> first.equals(b.bird) && b.position().distanceTo(NestBoxBlock.egg(box, s.level.getBlockState(box))) < 0.5), "the chick should be out of the way");
            s.check(s.nestBox(box).hasEgg() && !first.equals(s.nestBox(box).eggBird()) && s.nestBox(box).hatchStart() == -1, "then the plain one again");
            s.done();
        });
    }

    // ---- Hatching ----

    private static void hatches(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        Bird egg = s.egg(ONE);
        s.use(box);
        s.check(egg.stage == Stage.CHICK && egg.where == Where.NEST && egg.marks.equals(ONE), "the record comes first, and it's " + egg.marks);
        s.check(s.nestBox(box).hatchStart() == egg.hatchStart && s.nestBox(box).crack() == 1 && s.nestBox(box).eggFill() == Down.FROST, "the box should show the shell as it was");
        FledgeBird body = s.all().getFirst();
        s.check(body.act() == Act.HATCH && body.stage() == Stage.CHICK && body.actStart() == egg.hatchStart, "its body should be hatching");
        helper.runAfterDelay(Numbers.HATCH_TICKS - 10, () -> s.check(body.act() == Act.HATCH, "it should still be at it"));
        helper.runAfterDelay(Numbers.HATCH_TICKS + 80, () -> {
            s.check(!egg.hatching() && !s.nestBox(box).hasEgg() && s.all().equals(List.of(body)), "it should be out");
            s.check(body.act() == Act.SIT && body.position().distanceTo(s.loft().seat(s.level, egg).at()) < 0.05, "and on its seat, not " + body.act() + " at " + body.position());
            s.done();
        });
    }

    private static void leaves(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        Bird egg = s.egg(ONE);
        s.use(box);
        long[] began = {egg.hatchStart};
        helper.runAfterDelay(60, s::goAway);
        // The world lets go of a place and takes it up again in its own time when somebody comes or leaves, so neither is on the dot.
        helper.runAfterDelay(Numbers.HATCH_TICKS + 20, () -> {
            s.check(egg.stage == Stage.EGG && egg.ready && !egg.hatching() && s.all().isEmpty() && s.nestBox(box).hasEgg(), "with nobody there it should wait as an egg, not " + egg.stage + ", " + s.all());
            s.goHome();
        });
        helper.runAfterDelay(Numbers.HATCH_TICKS + 20 + SOON, () -> s.check(egg.hatching() && egg.hatchStart > began[0] + Numbers.HATCH_TICKS && s.all().size() == 1, "with its owner back it should hatch from its start"));
        helper.runAfterDelay(2 * Numbers.HATCH_TICKS + 20 + 2 * SOON, () -> {
            s.check(s.loft().birds.equals(List.of(egg)) && egg.stage == Stage.CHICK && !egg.hatching() && egg.marks.equals(ONE) && s.all().size() == 1 && !s.nestBox(box).hasEgg(), "there should be one chick, and nothing left over");
            s.done();
        });
    }

    /** Something that's looked at once a second has been seen to by then (ticks). */
    private static final int SOON = 80;

    private static void restarts(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        s.egg(ONE);
        s.use(box);
        helper.runAfterDelay(90, () -> {
            s.saveAndRead();
            s.check(s.loft().birds.size() == 1 && s.loft().birds.getFirst().hatching(), "it should still be hatching");
        });
        helper.runAfterDelay(120, () -> s.check(s.all().size() == 1 && s.all().getFirst().act() == Act.HATCH, "it should be seen to go on"));
        helper.runAfterDelay(Numbers.HATCH_TICKS + 60, () -> {
            Bird chick = s.loft().birds.getFirst();
            s.check(s.loft().birds.size() == 1 && chick.stage == Stage.CHICK && !chick.hatching() && chick.marks.equals(ONE) && s.all().size() == 1 && !s.nestBox(box).hasEgg(), "one chick, and nothing left over");
            s.done();
        });
    }

    // ---- What an egg keeps ----

    private static void inherits(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird parent = s.add(Stage.FLIER, ONE);
        Bird egg = s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), parent);
        egg.kept = Face.TAIL.ordinal();
        Marks chick = egg.after(trip(OTHER));
        s.check(chick.tail() == ONE.tail() && chick.tailKept() && chick.down() == OTHER.down() && chick.crown() == OTHER.crown() && chick.wings() == OTHER.wings() && !chick.crownKept(), "from a plain egg's bird it keeps one, and it's " + chick);
        // That chick grown up, with the tail turned up on its own egg, and then the crown.
        parent.marks = chick;
        parent.kept = Face.TAIL.ordinal();
        s.loft().birds.remove(egg);
        Bird next = s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), parent);
        next.kept = Face.TAIL.ordinal();
        s.check(next.second() == Bird.NONE_KEPT, "the same face twice is one");
        next.kept = Face.CROWN.ordinal();
        Marks grandchild = next.after(trip(new Marks(Down.SLATE, Crown.HALO, Wings.ONE, Tail.BOB, null)));
        s.check(grandchild.tail() == ONE.tail() && grandchild.crown() == OTHER.crown() && grandchild.down() == Down.SLATE && grandchild.wings() == Wings.ONE, "it should keep both, and it's " + grandchild);
        Bird plain = s.loft().add(Stage.EGG, Where.CARRIED);
        s.check(plain.after(trip(OTHER)).equals(OTHER), "a plain egg keeps nothing");
        s.done();
    }

    private static void remembers(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird bird = s.add(Stage.FLIER, ONE);
        for (Marks went : new Marks[] {OTHER, new Marks(Down.SLATE, Crown.HALO, Wings.ONE, Tail.BOB, null)}) {
            s.loft().birds.removeIf(b -> b.stage == Stage.EGG);
            Bird egg = s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), bird);
            egg.kept = Face.WINGS.ordinal();
            bird.marks = egg.after(trip(went));
            bird.kept = egg.kept;
            s.check(bird.marks.wings() == ONE.wings() && bird.marks.wingsKept() && bird.marks.wingsFrom() == ONE.down(), "its wings came from the first trip, and it says " + bird.marks);
            s.check(bird.marks.crownFrom() == went.down() && Marks.unpacked(bird.marks.packed()).equals(bird.marks), "its crown is its own: " + bird.marks);
        }
        s.done();
    }

    // ---- Growing, riding, letting go ----

    private static void grows(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird chick = s.add(Stage.CHICK, ONE);
        s.second();
        s.check(chick.stage == Stage.CHICK, "not while they stay at home");
        s.owner.snapTo(Vec3.atBottomCenterOf(s.home.east(Numbers.COMMIT_BLOCKS - 4)));
        s.second();
        s.goHome();
        s.second();
        s.check(chick.stage == Stage.CHICK, "that wasn't far enough");
        s.goAway();
        s.second();
        s.check(chick.stage == Stage.CHICK, "not before they're back");
        s.goHome();
        s.second();
        s.check(chick.stage == Stage.FLIER && s.all().getFirst().stage() == Stage.CHICK, "now it should be grown, and about to show it");
        helper.runAfterDelay(20, () -> s.check(s.all().getFirst().stage() == Stage.FLIER && s.all().getFirst().act() == Act.ROUND, "it should have shown it, and be flying, not " + s.all().getFirst().stage() + " in " + s.all().getFirst().act() + " at " + s.all().getFirst().position() + " from " + s.home));
        helper.runAfterDelay(260, () -> {
            s.check(s.all().getFirst().act() == Act.SIT && s.all().getFirst().position().distanceTo(s.loft().seat(s.level, chick).at()) < 0.05, "and then be on its seat, not " + s.all().getFirst().act());
            s.done();
        });
    }

    private static void rides(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird one = s.add(Stage.FLIER, ONE), two = s.add(Stage.FLIER, OTHER);
        s.lofts().reconcile(s.owner);
        FledgeBird first = body(s, one), second = body(s, two);
        s.owner.setShiftKeyDown(true);
        ServerPlayer visitor = helper.makeMockServerPlayerInLevel();
        visitor.setShiftKeyDown(true);
        s.check(!first.interact(visitor, InteractionHand.MAIN_HAND, Vec3.ZERO).consumesAction(), "it's nobody else's to take");
        s.server.getPlayerList().remove(visitor);
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        s.check(!first.interact(s.owner, InteractionHand.MAIN_HAND, Vec3.ZERO).consumesAction(), "nor with a full hand");
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        first.interact(s.owner, InteractionHand.MAIN_HAND, Vec3.ZERO);
        s.check(one.where == Where.CARRIED && first.act() == Act.BOARD && s.owner.getData(Fledge.SLING).flierComing(), "it should be on its way to the back");
        s.second();
        s.check(!first.isRemoved(), "and still be on its way a moment later");
        helper.runAfterDelay(50, () -> {
            Sling back = s.owner.getData(Fledge.SLING);
            s.check(one.where == Where.CARRIED && first.isRemoved() && ONE.equals(back.flier()) && !back.flierComing(), "it should be on the back");
            second.interact(s.owner, InteractionHand.MAIN_HAND, Vec3.ZERO);
            s.check(two.where == Where.CARRIED && one.where == Where.NEST && s.all().size() == 2 && OTHER.equals(s.owner.getData(Fledge.SLING).flier()), "they should be changing places");
        });
        helper.runAfterDelay(260, () -> {
            s.check(s.all().size() == 1 && body(s, one).act() == Act.SIT && body(s, one).position().distanceTo(s.loft().seat(s.level, one).at()) < 0.05, "the first should be home on its seat");
            s.check(!s.owner.getData(Fledge.SLING).flierComing(), "and the second on the back");
            s.done();
        });
    }

    private static FledgeBird body(Scene s, Bird bird) {
        for (FledgeBird b : s.all()) if (bird.id.equals(b.bird)) return b;
        s.check(false, "it has no body");
        return null;
    }

    private static void press(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.goAway();
        s.check(!s.lofts().letGo(s.owner), "not standing up");
        s.owner.setShiftKeyDown(true);
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        s.check(!s.lofts().letGo(s.owner), "not with a full hand");
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        s.owner.snapTo(Vec3.atBottomCenterOf(s.home.east(56)));
        s.check(!s.lofts().letGo(s.owner) && s.bird().where == Where.CARRIED, "between home and away nothing happens");
        s.goHome();
        s.check(s.lofts().letGo(s.owner) && s.bird().where == Where.NEST && s.bird().marks.wingOuter() == null, "at home it goes to its perch, and takes no colour");
        s.check(!s.lofts().letGo(s.owner), "there's nobody on the back now");
        s.bird().where = Where.CARRIED;
        s.lofts().reconcile(s.owner);
        s.goAway();
        s.check(s.lofts().letGo(s.owner) && s.bird().where == Where.FLYING, "well away it goes");
        s.goHome();
        s.done();
    }

    private static void teaches(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.bird().learn(Manoeuvre.HANG);
        s.owner.snapTo(Vec3.atBottomCenterOf(s.home.east(FledgeTests.AWAY)).add(0, Numbers.HIGH_GROUND - s.home.getY(), 0));
        s.lofts().sling(s.owner);
        s.check(s.owner.getData(Fledge.SLING).flierLean(), "it should lean out where it would learn something");
        Down here = Places.down(s.level, s.owner.position(), 0);
        s.check(s.lofts().release(s.owner, s.bird()), "it should go");
        s.check(s.bird().learned.equals(List.of(Manoeuvre.STALL, Manoeuvre.HANG)) && s.bird().marks.wingOuter() == here, "it should have learned the stall and forgotten nothing: " + s.bird().learned + ", " + s.bird().marks.wingOuter());
        s.bird().where = Where.CARRIED;
        s.lofts().sling(s.owner);
        s.check(!s.owner.getData(Fledge.SLING).flierLean(), "it knows that one now");
        s.goHome();
        s.done();
    }

    // ---- Laying ----

    private static void lays(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        Bird bird = s.loft().add(Stage.FLIER, Where.FLYING);
        bird.marks = ONE;
        bird.flightLeft = 1000;
        s.second();
        List<Bird> eggs = s.loft().birds.stream().filter(b -> b.stage == Stage.EGG).toList();
        s.check(bird.where == Where.NEST && eggs.size() == 1 && bird.id.equals(eggs.getFirst().parent) && ONE.equals(eggs.getFirst().from), "home, it should have laid one");
        s.check(!s.nestBox(box).hasEgg(), "but it isn't there to see before the bird is");
        s.check(s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), bird) == null && !bird.owes, "and none while that one is about");
        helper.runAfterDelay(280, () -> {
            s.check(s.nestBox(box).hasEgg() && s.nestBox(box).eggKept() == Face.FIRST.ordinal() + 1, "now it is");
            s.check(s.loft().birds.size() == 2 && s.all().size() == 1 && s.all().getFirst().act() == Act.SIT, "one bird on its seat and one egg");
            s.done();
        });
    }

    private static void owes(GameTestHelper helper) {
        Scene s = new Scene(helper);
        withStray(s);
        Bird one = s.add(Stage.FLIER, ONE), two = s.add(Stage.FLIER, OTHER);
        s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), one);
        s.check(s.loft().birds.stream().noneMatch(Bird::plain), "a flier's egg takes the place of a plain one");
        s.check(s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), two) == null && two.owes, "there's no box for the second");
        s.place(Fledge.NEST_BOX.get(), s.home.north(3));
        s.check(s.nestBox(s.home.north(3)).eggKept() == 0 && s.nestBox(s.home.north(3)).hasEgg(), "the stray lays in the new box at once");
        s.second();
        s.check(!two.owes && s.loft().birds.stream().anyMatch(b -> two.id.equals(b.parent)), "and the second flier takes it");
        s.done();
    }

    private static void thirteenth(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        for (int i = 0; i < Numbers.MAX_BODIES; i++) s.add(Stage.FLIER, ONE);
        Bird egg = s.egg(OTHER);
        s.use(box);
        s.second();
        s.check(egg.stage == Stage.EGG && egg.ready && egg.marks.equals(OTHER) && s.all().size() == Numbers.MAX_BODIES, "it should wait, with its marks settled");
        s.use(box);
        s.check(egg.where == Where.NEST && s.loft().carried(Stage.EGG) == null, "and can't be taken out again");
        s.loft().birds.getFirst().where = Where.WHEEL;
        s.second();
        s.check(egg.stage == Stage.CHICK && egg.hatching(), "with room, it hatches");
        s.done();
    }

    // ---- The blocks ----

    private static void perches(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box(), one = s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 0)), two = s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 4));
        Bird[] birds = new Bird[4];
        for (int i = 0; i < birds.length; i++) birds[i] = s.add(Stage.FLIER, ONE);
        s.lofts().reconcile(s.owner);
        Vec3[] at = {new Vec3(one.getX() + 0.5, one.getY() + 16.5 / 16, one.getZ() - 6.75 / 16), PerchBlock.tip(two, s.level.getBlockState(two)), new Vec3(box.getX() + 0.5, box.getY() + 22 / 16.0, box.getZ() + 12.4 / 16)};
        for (int i = 0; i < at.length; i++) s.check(body(s, birds[i]).position().distanceTo(at[i]) < 0.01, "bird " + i + " is at " + body(s, birds[i]).position() + " and not " + at[i]);
        s.check(body(s, birds[3]).position().distanceTo(s.loft().middle()) < 4, "the last stands by the box");
        birds[0].where = Where.CARRIED;
        s.lofts().reconcile(s.owner);
        s.check(body(s, birds[1]).position().distanceTo(at[1]) < 0.01, "one that rides keeps its place");
        s.done();
    }

    private static void swings(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        BlockPos perch = s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 0));
        Bird bird = s.add(Stage.FLIER, ONE);
        s.lofts().reconcile(s.owner);
        s.use(perch);
        s.check(s.level.getBlockState(perch).getValue(PerchBlock.ARM) == Direction.EAST, "it should have swung a quarter turn");
        helper.runAfterDelay(60, () -> {
            s.check(body(s, bird).act() == Act.SIT && body(s, bird).position().distanceTo(new Vec3(perch.getX() + 22.75 / 16, perch.getY() + 16.5 / 16, perch.getZ() + 0.5)) < 0.05, "its bird should be on the end of it, not at " + body(s, bird).position());
            s.done();
        });
    }

    private static void safe(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box(), perch = s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 0));
        Bird egg = s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), s.add(Stage.FLIER, ONE));
        s.level.explode(null, box.getX() + 2, box.getY() + 0.5, box.getZ() + 0.5, 6, Level.ExplosionInteraction.TNT);
        ServerPlayer visitor = helper.makeMockServerPlayerInLevel();
        visitor.setGameMode(GameType.SURVIVAL);
        s.owner.setGameMode(GameType.SURVIVAL);
        for (BlockPos at : new BlockPos[] {box, perch}) {
            BlockState state = s.level.getBlockState(at);
            s.check(state.getBlock() instanceof LoftBlock, "the explosion broke it");
            s.check(state.getPistonPushReaction() == PushReaction.IMMOVEABLE, "a piston would move it");
            s.check(!state.canEntityDestroy(s.level, at, EntityTypes.WITHER.create(s.level, net.minecraft.world.entity.EntitySpawnReason.COMMAND)), "a wither would break it");
            s.check(state.getDestroyProgress(visitor, s.level, at) == 0 && state.getDestroyProgress(s.owner, s.level, at) > 0, "only its owner should be able to break it");
        }
        s.level.getBlockState(box).useWithoutItem(s.level, visitor, new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(box), Direction.UP, box, false));
        s.check(egg.where == Where.NEST && s.nestBox(box).hasEgg(), "nor to take the egg");
        s.server.getPlayerList().remove(visitor);
        helper.killAllEntities();
        s.done();
    }

    private static void abyss(Checks c) {
        c.that(LoftItem.refusedIn(Abyss.LEVEL) && LoftItem.refusedIn(Paradise.LEVEL), "neither can be set down there");
        c.that(!LoftItem.refusedIn(Level.OVERWORLD) && !LoftItem.refusedIn(Level.NETHER) && !LoftItem.refusedIn(Level.END), "elsewhere they can");
    }

    private static void broken(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = withStray(s);
        Bird flier = s.add(Stage.FLIER, ONE), egg = s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), flier);
        s.lofts().reconcile(s.owner);
        s.check(s.all().size() == 2, "both should be there to begin with");
        ServerPlayer visitor = helper.makeMockServerPlayerInLevel();
        visitor.snapTo(s.owner.position());
        visitor.setGameMode(GameType.SURVIVAL);
        s.check(!visitor.gameMode.destroyBlock(box) && s.level.getBlockState(box).getBlock() instanceof NestBoxBlock, "somebody else broke it, by a tool that doesn't ask how hard it is");
        // Its owner, somebody else in creative mode, a command, and its owner in creative mode.
        List<java.util.function.Consumer<BlockPos>> ways = List.of(at -> {
            s.owner.setGameMode(GameType.SURVIVAL);
            s.check(s.owner.gameMode.destroyBlock(at), "its owner should be able to break it");
            s.check(!s.level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(at).inflate(2), e -> e.getItem().is(Fledge.NEST_BOX_ITEM.get())).isEmpty(), "and to pick it up");
        }, at -> {
            visitor.setGameMode(GameType.CREATIVE);
            s.check(visitor.gameMode.destroyBlock(at), "in creative mode anybody can");
        }, at -> s.level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL), at -> {
            s.owner.setGameMode(GameType.CREATIVE);
            s.check(s.owner.gameMode.destroyBlock(at), "nor does creative mode stop its owner");
        });
        for (java.util.function.Consumer<BlockPos> way : ways) {
            way.accept(box);
            s.second();
            s.check(s.loft().home == null && s.loft().birds.contains(flier) && s.loft().birds.contains(egg) && s.loft().stray() != null && s.all().isEmpty(), "with no box they wait, on record");
            box = s.place(Fledge.NEST_BOX.get(), box.equals(s.home) ? s.home.north(3) : s.home);
            s.second();
            s.check(s.loft().home.pos().equals(box) && s.all().size() == 2 && egg.id.equals(s.nestBox(box).eggBird()), "with another they should all be back");
        }
        s.server.getPlayerList().remove(visitor);
        helper.killAllEntities();
        s.done();
    }

    // ---- The birds ----

    private static FledgeBird there(Scene s) {
        s.bird().where = Where.NEST;
        s.lofts().reconcile(s.owner);
        return s.bodies().getFirst();
    }

    private static void unharmed(GameTestHelper helper) {
        Scene s = new Scene(helper);
        FledgeBird b = there(s);
        s.check(!b.hurtServer(s.level, s.level.damageSources().generic(), 100) && !b.hurtServer(s.level, s.level.damageSources().fellOutOfWorld(), 100) && b.isAlive(), "it was hurt");
        Vec3 at = b.position();
        b.push(3, 3, 3);
        s.check(!b.isPushable() && !b.canBeLeashed() && b.getDeltaMovement().equals(Vec3.ZERO) && b.position().equals(at), "it was pushed, or could be led");
        ItemStack tag = new ItemStack(Items.NAME_TAG);
        tag.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Mine"));
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, tag);
        s.owner.interactOn(b, InteractionHand.MAIN_HAND, Vec3.ZERO);
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LEAD));
        s.owner.interactOn(b, InteractionHand.MAIN_HAND, Vec3.ZERO);
        s.check(!b.hasCustomName() && !b.isLeashed() && !b.startRiding(s.owner, true, true) && !s.owner.startRiding(b, true, true), "it was named, led or ridden");
        s.done();
    }

    private static void ark(GameTestHelper helper) {
        Scene s = new Scene(helper);
        FledgeBird b = there(s);
        s.check(s.owner.getUUID().equals(b.ownerId()), "it should be its owner's");
        s.check(!LittleArk.mayCapture(b, null), "the Ark would take it");
        s.done();
    }

    private static void altar(GameTestHelper helper) {
        Scene s = new Scene(helper);
        FledgeBird b = there(s);
        try {
            Method kind = Captives.class.getDeclaredMethod("kind", LivingEntity.class);
            kind.setAccessible(true);
            s.check(kind.invoke(null, b) == null, "it would be taken for " + kind.invoke(null, b));
        } catch (ReflectiveOperationException e) {
            s.check(false, "the vessel's own question has moved: " + e);
        }
        s.done();
    }
}
