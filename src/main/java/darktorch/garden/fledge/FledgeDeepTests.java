package darktorch.garden.fledge;

import static darktorch.garden.fledge.FledgeTests.trip;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Eden;
import darktorch.abyss.Paradise;
import darktorch.abyss.Slabs;
import darktorch.abyss.kin.QuietBeasts;
import darktorch.abyss.mob.ChesedBeasts;
import darktorch.abyss.mob.ChokmahMobs;
import darktorch.abyss.mob.Disputer;
import darktorch.abyss.mob.GreatScales;
import darktorch.abyss.mob.Hydra;
import darktorch.abyss.mob.HydraHead;
import darktorch.abyss.mob.NetzachMobs;
import darktorch.abyss.mob.TiferetMobs;
import darktorch.abyss.mob.Unicorn;
import darktorch.court.Court;
import darktorch.court.trial.Trial;
import darktorch.fight.ChainedDragon;
import darktorch.fight.FightMobs;
import darktorch.fight.Fights;
import darktorch.fight.WeepingMother;
import darktorch.garden.fledge.FledgeTests.Scene;
import darktorch.relic.LampRoom;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.living.AnimalTameEvent;
import org.slf4j.Logger;

/** What the Abyss, the long game and other players add to the loft. The test server has no Abyss, so where a floor is wanted, {@link Places#standIn} says that everywhere is it. */
final class FledgeDeepTests {
    private FledgeDeepTests() {}

    private static final Logger LOG = LogUtils.getLogger();
    private static final Marks ONE = new Marks(Down.FROST, Crown.CAP, Wings.TWO, Tail.BLACK_PLUMES, null);
    private static final Down[] FLOORS = {Down.KETER, Down.CHOKMAH, Down.BINAH, Down.DAAT, Down.CHESED, Down.GEVURAH, Down.TIFERET, Down.NETZACH, Down.HOD, Down.YESOD, Down.MALKUTH, Down.PARADISE};

    static void register(RegisterGameTestsEvent event) {
        FledgeTests.add(event, "through_the_veils_and_back_egg_and_rider_stay", FledgeDeepTests::veils);
        FledgeTests.add(event, "a_death_in_the_abyss_leaves_egg_and_rider", FledgeDeepTests::dies);
        FledgeTests.add(event, "winning_the_footprints_race_is_a_deed", FledgeDeepTests::race);
        FledgeTests.add(event, "the_ophan_the_executioner_and_the_amanuensis_are_deeds", FledgeDeepTests::killed);
        FledgeTests.add(event, "seven_children_home_is_a_deed", FledgeDeepTests::mother);
        FledgeTests.add(event, "standing_under_both_trees_is_a_deed", FledgeDeepTests::trees);
        FledgeTests.add(event, "winning_a_unicorn_is_a_deed", FledgeDeepTests::unicorn);
        FledgeTests.add(event, "both_disputers_down_is_a_deed", FledgeDeepTests::disputers);
        FledgeTests.add(event, "the_hydras_end_is_a_deed", FledgeDeepTests::hydra);
        FledgeTests.add(event, "a_moon_dog_won_is_a_deed", FledgeDeepTests::moonDog);
        FledgeTests.add(event, "the_dragon_bound_is_a_deed", FledgeDeepTests::dragon);
        FledgeTests.add(event, "a_tree_planted_in_paradise_is_a_deed", FledgeDeepTests::planted);
        FledgeTests.add(event, "each_floor_colours_teaches_and_is_so_far_from_home", FledgeDeepTests::floors);
        FledgeTests.add(event, "under_a_roof_it_flies_off_along_the_open_way", FledgeDeepTests::roofed);
        FledgeTests.add(event, "in_keter_it_passes_or_stays_as_the_server_says", FledgeDeepTests::keter);
        FledgeTests.add(event, "birds_will_not_nest_in_the_abyss_or_the_lamp", FledgeDeepTests::refused);
        FledgeTests.add(event, "ten_order_birds_and_no_others", h -> plain(h, FledgeDeepTests::orders));
        FledgeTests.add(event, "an_order_bird_is_recorded_named_and_lit", FledgeDeepTests::recorded);
        FledgeTests.add(event, "a_line_composes_a_bird_over_many_trips", FledgeDeepTests::line);
        FledgeTests.add(event, "a_parent_lays_after_every_release", FledgeDeepTests::everyRelease);
        FledgeTests.add(event, "birds_stay_for_whoever_is_near_while_their_owner_is_online", FledgeDeepTests::near);
        FledgeTests.add(event, "a_visitor_can_change_nothing", FledgeDeepTests::visitor);
        FledgeTests.add(event, "with_its_owner_gone_a_loft_is_safe", FledgeDeepTests::offline);
        FledgeTests.add(event, "pistons_and_fire_leave_the_blocks", FledgeDeepTests::pistons);
        FledgeTests.add(event, "let_go_together_the_first_home_is_the_first_asleep", FledgeDeepTests::together);
        FledgeTests.add(event, "a_full_loft_costs_little", FledgeDeepTests::cost);
    }

    private interface Rule {
        void that(boolean right, String wrong);
    }

    private static void plain(GameTestHelper helper, java.util.function.Consumer<Rule> rules) {
        rules.accept((right, wrong) -> {
            if (!right) throw helper.assertionException(net.minecraft.network.chat.Component.literal(wrong));
        });
        helper.succeed();
    }

    /** With everywhere this floor for as long as that takes. */
    private static void on(Down floor, Runnable what) {
        Places.standIn = floor;
        try {
            what.run();
        } finally {
            Places.standIn = null;
        }
    }

    /** An owner well away from home with an egg on a trip on which nothing has been done. */
    private static Scene out(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.owner.setGameMode(GameType.SURVIVAL);
        s.loft().add(Stage.EGG, Where.CARRIED);
        s.loft().trip = new Trip();
        s.loft().trip.committed = true;
        return s;
    }

    private static Tail tail(Scene s) {
        return s.loft().trip.tail();
    }

    private static ServerPlayer visitor(Scene s, Vec3 at) {
        ServerPlayer v = s.helper.makeMockServerPlayerInLevel();
        v.connection.markClientLoaded();
        v.setGameMode(GameType.SURVIVAL);
        v.snapTo(at);
        return v;
    }

    private static void floor(Scene s, int wide) {
        for (BlockPos q : BlockPos.betweenClosed(s.home.offset(-wide, -1, -wide), s.home.offset(wide, 8, wide))) s.level.setBlock(q, (q.getY() < s.home.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    private static void clear(Scene s) {
        for (Entity e : s.level.getEntities((Entity) null, new AABB(s.home).inflate(70), e -> !(e instanceof ServerPlayer))) e.discard();
    }

    // ---- Down there and back ----

    private static void veils(GameTestHelper helper) {
        Scene s = out(helper);
        Trip t = s.loft().trip;
        for (Down floor : FLOORS) on(floor, () -> {
            // As a veil does it: somewhere else altogether, with what health is left to them.
            s.owner.snapTo(s.owner.position().add(0, 0, 900));
            s.owner.setHealth(s.owner.getMaxHealth() - 3);
            Deeds.go(t, Trip.Way.AIR, new Vec3(0, 0, 900));
            s.second();
            s.check(t.down() == floor, "it should be " + floor + " and is " + t.down());
        });
        on(Down.KETER, s::second);
        s.second();
        s.check(t.down() == Down.PARADISE, "coming up again changes nothing, and it's " + t.down());
        s.check(t.hits == 0 && t.wings() == Wings.ONE, "a veil is no hit and no way gone: " + t.hits + ", " + t.wings());
        s.check(s.loft().carried(Stage.EGG) != null && s.bird().where == Where.CARRIED && s.owner.getData(Fledge.SLING).hasEgg(), "both should still be on the back");
        Loft again = Loft.CODEC.parse(JsonOps.INSTANCE, Loft.CODEC.encodeStart(JsonOps.INSTANCE, s.loft()).getOrThrow()).getOrThrow();
        s.check(again.trip.down() == Down.PARADISE, "and the trip should be read back");
        s.goHome();
        s.loft().birds.clear();
        s.done();
    }

    private static void dies(GameTestHelper helper) {
        Scene s = out(helper);
        s.goAway();
        on(Down.GEVURAH, () -> {
            s.second();
            s.owner.kill(s.level);
            s.owner = s.server.getPlayerList().respawn(s.owner, false, Entity.RemovalReason.KILLED);
        });
        Trip t = s.loft().trip;
        s.check(t.died && t.crown() == Crown.CROOKED && t.down() == Down.GEVURAH, "a death there is a crooked halo, and it's still Gevurah's: " + t.marks());
        s.check(s.owner.getData(Fledge.SLING).hasEgg() && s.owner.getData(Fledge.SLING).flier() != null, "both should be on the back of whoever comes back");
        s.goHome();
        s.loft().birds.clear();
        s.done();
    }

    // ---- The twelve deeds ----

    private static void bell(Scene s, float pitch) {
        s.level.playSound(null, s.owner.getX(), s.owner.getY(), s.owner.getZ(), SoundEvents.BELL_RESONATE, SoundSource.AMBIENT, AbyssDeeds.BELL_VOLUME, pitch);
    }

    private static void race(GameTestHelper helper) {
        Scene s = out(helper);
        bell(s, AbyssDeeds.BELL_PITCH);
        s.check(tail(s) == Tail.STUB, "not anywhere but in Keter");
        on(Down.KETER, () -> {
            bell(s, 1.4f);
            s.check(tail(s) == Tail.STUB, "the ring's bell isn't the race's");
            ServerPlayer other = visitor(s, s.owner.position().add(3, 0, 0));
            s.level.playSound(null, other.getX(), other.getY(), other.getZ(), SoundEvents.BELL_RESONATE, SoundSource.AMBIENT, 2, 1.5f);
            s.server.getPlayerList().remove(other);
            s.check(tail(s) == Tail.STUB, "somebody else won that");
            bell(s, AbyssDeeds.BELL_PITCH);
            s.check(tail(s) == Tail.KETER_PLUME, "they won it");
        });
        s.done();
    }

    private static void killed(GameTestHelper helper) {
        Scene s = out(helper);
        Map<net.minecraft.world.entity.EntityType<? extends LivingEntity>, Tail> all = Map.of(ChokmahMobs.GREATER_OPHAN.get(), Tail.CHOKMAH_STAR, Court.EXECUTIONER.get(), Tail.GEVURAH_BLADE, FightMobs.AMANUENSIS.get(), Tail.HOD_ZIGZAG);
        all.forEach((type, tail) -> {
            s.loft().trip = trip(new Marks(Down.DUN, Crown.HALO, Wings.ONE, Tail.STUB, null));
            LivingEntity e = type.create(s.level, EntitySpawnReason.COMMAND);
            e.snapTo(s.owner.position().add(Numbers.BOSS_CREDIT_BLOCKS + 10, 2, 0));
            NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(e, s.level.damageSources().generic()));
            s.check(tail(s) == Tail.STUB, tail + " was too far off");
            e.snapTo(s.owner.position().add(10, 2, 0));
            NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(e, s.level.damageSources().generic()));
            s.check(tail(s) == tail, "it should be " + tail + " and is " + tail(s));
            Deeds.did(s.owner, Tail.FISH);
            s.check(tail(s) == tail && tail.boss, "a boss outranks a fish");
        });
        s.done();
    }

    private static void mother(GameTestHelper helper) {
        Scene s = out(helper);
        floor(s, 6);
        WeepingMother[] m = new WeepingMother[1];
        helper.runAfterDelay(5, () -> m[0] = Fights.place(s.level, FightMobs.WEEPING_MOTHER.get(), Vec3.atBottomCenterOf(s.home.offset(4, 0, 0)), 0));
        helper.runAfterDelay(15, () -> on(Down.BINAH, () -> {
            m[0].begins(s.level);
            m[0].still();
            m[0].seats(UUID.randomUUID(), 0);
            m[0].join(s.owner);
            s.second();
            for (int k = 1; k < 6; k++) m[0].seats(s.owner.getUUID(), k);
            s.second();
            s.check(m[0].homes() == 6 && tail(s) == Tail.STUB, "six aren't enough: " + m[0].homes() + ", " + tail(s));
            m[0].seats(s.owner.getUUID(), 6);
            s.second();
            s.check(tail(s) == Tail.BINAH_VEIL && !Tail.BINAH_VEIL.boss, "seven are, and it's a peaceful deed");
            // The next trip, with seven sitting there already.
            s.loft().trip = new Trip();
            s.loft().trip.committed = true;
            s.second();
            s.second();
            s.check(tail(s) == Tail.STUB, "nothing was done on this trip");
            m[0].seats(s.owner.getUUID(), 7);
            s.second();
            s.check(tail(s) == Tail.BINAH_VEIL, "an eighth is something done");
            clear(s);
            s.done();
        }));
    }

    private static void trees(GameTestHelper helper) {
        Scene s = out(helper);
        BlockPos middle = s.home.above(3), beside = middle.offset(2, 1, 0);
        s.level.setBlock(middle, AbyssBlocks.DOUBT_PALE_FRUIT.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        s.check(AbyssDeeds.tree(s.level, middle) == 0, "a false one is no Tree");
        s.level.setBlock(beside, AbyssBlocks.KNOWLEDGE_WOOD.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        s.check(AbyssDeeds.tree(s.level, middle) == AbyssDeeds.KNOWLEDGE, "that's Knowledge");
        s.level.setBlock(beside, AbyssBlocks.LIFE_WOOD.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        s.check(AbyssDeeds.tree(s.level, middle) == AbyssDeeds.LIFE, "that's Life");
        s.level.setBlock(beside, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        s.level.setBlock(middle, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        // On the Abyss's own map, though there's no such ground here.
        AbyssMap map = new AbyssMap(1234);
        int groves = 0;
        for (AbyssMap.Island i : map.islands(AbyssMap.DAAT, -1500, -1500, 1500, 1500, -10_000, 10_000)) {
            Vec3 under = new Vec3(i.x() + 5, i.y() + 2, i.z() + 5);
            if (Eden.clearing(map, under) != i) continue;
            groves++;
            long x = Slabs.realX(AbyssMap.DAAT, 0), z = Slabs.realZ(AbyssMap.DAAT, 0);
            BlockPos found = AbyssDeeds.grove(map, under.add(x, 0, z));
            s.check(found != null && found.distToCenterSqr(i.x() + x, i.y(), i.z() + z) < 3, "the Tree at " + i.x() + ", " + i.z() + " was looked for at " + found);
            s.check(AbyssDeeds.grove(map, under.add(x + 40, 0, z)) == null, "forty blocks off isn't under it");
        }
        s.check(groves >= 2, "there should be true Trees, and there are " + groves);
        AbyssDeeds.stood(s.owner, s.loft().trip, AbyssDeeds.LIFE);
        AbyssDeeds.stood(s.owner, s.loft().trip, 0);
        AbyssDeeds.stood(s.owner, s.loft().trip, AbyssDeeds.LIFE);
        s.check(tail(s) == Tail.STUB, "one isn't enough");
        s.saveAndRead();
        AbyssDeeds.stood(s.owner, s.loft().trip, AbyssDeeds.KNOWLEDGE);
        s.check(tail(s) == Tail.DAAT_FORK, "both are, even with a restart between");
        s.done();
    }

    private static void unicorn(GameTestHelper helper) {
        Scene s = out(helper);
        floor(s, 5);
        s.bird().where = Where.NEST;
        Unicorn u = ChesedBeasts.UNICORN.get().create(s.level, EntitySpawnReason.COMMAND);
        u.snapTo(Vec3.atBottomCenterOf(s.home.offset(2, 0, 0)));
        s.level.addFreshEntity(u);
        for (int k = 0; k < 5; k++) {
            boolean last = k == 4;
            helper.runAfterDelay(20 + k * 80, () -> {
                s.check(tail(s) == Tail.STUB, "it isn't won yet");
                s.owner.snapTo(u.position().add(1.5, 0, 0));
                s.owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.BLUE_LOTUS.get()));
                s.owner.interactOn(u, InteractionHand.MAIN_HAND, Vec3.ZERO);
                s.check(u.tame() == last, "the fifth lotus wins it");
            });
        }
        helper.runAfterDelay(345, () -> {
            s.check(tail(s) == Tail.CHESED_LOTUS, "it's won, and it says " + tail(s));
            s.loft().trip = new Trip();
            s.loft().trip.committed = true;
        });
        helper.runAfterDelay(430, () -> {
            s.owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.BLUE_LOTUS.get()));
            s.owner.interactOn(u, InteractionHand.MAIN_HAND, Vec3.ZERO);
        });
        helper.runAfterDelay(435, () -> {
            s.check(tail(s) == Tail.STUB, "one that's theirs already can't be won again");
            s.owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            clear(s);
            s.done();
        });
    }

    private static void disputers(GameTestHelper helper) {
        Scene s = out(helper);
        floor(s, 8);
        s.bird().where = Where.WHEEL;
        ServerPlayer helped = visitor(s, Vec3.atBottomCenterOf(s.home));
        Loft theirs = s.lofts().loft(helped.getUUID());
        theirs.add(Stage.EGG, Where.CARRIED);
        theirs.trip.committed = true;
        GreatScales g = new GreatScales(TiferetMobs.GREAT_SCALES.get(), s.level);
        g.setPos(Vec3.atBottomCenterOf(s.home));
        s.level.addFreshEntity(g);
        int[] at = {-1};
        helper.onEachTick(() -> {
            if (at[0] == -2) return;
            s.owner.setHealth(s.owner.getMaxHealth());
            helped.setHealth(helped.getMaxHealth());
            if (at[0] < 0) {
                if (g.mood() != GreatScales.Mood.ARGUMENT || g.elder().act() == Disputer.Act.RISE || g.younger().act() == Disputer.Act.RISE) {
                    s.check(helper.getTick() < 600, "they never began: " + g.mood());
                    return;
                }
                at[0] = 0;
                g.elder().setHealth(1);
                g.elder().hurtServer(s.level, s.level.damageSources().playerAttack(helped), 5000);
                on(Down.TIFERET, s::second);
                s.check(tail(s) == Tail.STUB, "one on his knees isn't both");
                g.younger().setHealth(1);
                g.younger().hurtServer(s.level, s.level.damageSources().playerAttack(helped), 5000);
                s.check(g.mood() == GreatScales.Mood.END, "that should be the end of it: " + g.mood());
                // Whoever helped, and has gone.
                helped.snapTo(helped.position().add(150, 0, 0));
                on(Down.TIFERET, s::second);
                s.check(tail(s) == Tail.TIFERET_TWIN, "whoever stands near is credited, and it's " + tail(s));
            } else if (++at[0] == 25) {
                s.check(theirs.trip.tail() == Tail.TIFERET_TWIN, "whoever hurt one is credited from anywhere, and it's " + theirs.trip.tail());
                at[0] = -2;
                g.elder().discard();
                g.younger().discard();
                g.discard();
                s.server.getPlayerList().remove(helped);
                clear(s);
                s.done();
            }
        });
    }

    private static void hydra(GameTestHelper helper) {
        Scene s = out(helper);
        floor(s, 8);
        s.bird().where = Where.WHEEL;
        s.owner.snapTo(Vec3.atBottomCenterOf(s.home.offset(7, 0, 0)));
        Hydra h = new Hydra(NetzachMobs.HYDRA.get(), s.level);
        h.setPos(Vec3.atBottomCenterOf(s.home));
        s.level.addFreshEntity(h);
        helper.runAfterDelay(20, () -> on(Down.NETZACH, () -> {
            s.check(h.heads().size() >= 4 && h.heads().stream().anyMatch(HydraHead::green), "it should have its heads, and there are " + h.heads().size());
            for (HydraHead x : h.heads()) x.act(x.green() ? HydraHead.Act.STUMP : HydraHead.Act.BURNED);
            s.second();
            s.check(tail(s) == Tail.STUB, "the green one isn't buried yet");
            s.check(AbyssDeeds.hurt(h.heads().getFirst()) == h, "a blow at a head is one at it");
            // What it does itself as it dies.
            for (HydraHead x : h.heads()) x.act(HydraHead.Act.BURNED);
            s.second();
            s.check(tail(s) == Tail.NETZACH_STEM, "that's the end of it, and it says " + tail(s));
            h.discard();
            clear(s);
            s.done();
        }));
    }

    private static void moonDog(GameTestHelper helper) {
        Scene s = out(helper);
        Animal dog = QuietBeasts.MOON_DOG.get().create(s.level, EntitySpawnReason.COMMAND);
        Animal wolf = net.minecraft.world.entity.EntityTypes.WOLF.create(s.level, EntitySpawnReason.COMMAND);
        NeoForge.EVENT_BUS.post(new AnimalTameEvent(wolf, s.owner));
        s.check(tail(s) == Tail.STUB, "a wolf isn't a moon dog");
        NeoForge.EVENT_BUS.post(new AnimalTameEvent(dog, s.owner));
        s.check(tail(s) == Tail.YESOD_HORNS, "a moon dog is, and it says " + tail(s));
        s.done();
    }

    private static void dragon(GameTestHelper helper) {
        Scene s = out(helper);
        floor(s, 6);
        ChainedDragon[] d = new ChainedDragon[1];
        helper.runAfterDelay(5, () -> d[0] = Fights.place(s.level, FightMobs.CHAINED_DRAGON.get(), Vec3.atBottomCenterOf(s.home.offset(4, 0, 0)), 0));
        helper.runAfterDelay(12, () -> on(Down.MALKUTH, () -> {
            d[0].does("RANGES");
            s.second();
            s.check(tail(s) == Tail.STUB, "he isn't bound");
            d[0].does("BOUND");
            s.second();
            s.check(tail(s) == Tail.MALKUTH_LINKS, "now he is, and it says " + tail(s));
            d[0].discard();
            clear(s);
            s.done();
        }));
    }

    private static void planted(GameTestHelper helper) {
        Scene s = out(helper);
        BlockPos ground = s.home.offset(2, 0, 0);
        s.level.setBlock(ground, Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
        s.level.setBlock(ground.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        Runnable plants = () -> {
            s.level.setBlock(ground.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            s.owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_SAPLING));
            s.owner.gameMode.useItemOn(s.owner, s.level, s.owner.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(ground).add(0, 0.5, 0), Direction.UP, ground, false));
            s.check(s.level.getBlockState(ground.above()).is(Blocks.OAK_SAPLING), "didn't plant it");
        };
        plants.run();
        s.check(tail(s) == Tail.STUB, "a tree anywhere else is a tree");
        Paradise.standIn = s.level;
        try {
            plants.run();
        } finally {
            Paradise.standIn = null;
        }
        s.check(tail(s) == Tail.PARADISE_SPRIG, "in Paradise it's a deed, and it says " + tail(s));
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        s.level.setBlock(ground.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        s.level.setBlock(ground, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        s.done();
    }

    // ---- Letting go down there ----

    private static void floors(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.goAway();
        Manoeuvre[] teach = {Manoeuvre.ASHFALL, Manoeuvre.SHOOTING_STAR, Manoeuvre.HUSH, Manoeuvre.FALSE_START, Manoeuvre.SQUALL, Manoeuvre.VERDICT, Manoeuvre.MIRROR, Manoeuvre.SECOND_LIFE, Manoeuvre.CORRIDOR, Manoeuvre.TIDE, Manoeuvre.LANDFALL, Manoeuvre.HOMECOMING};
        Bird b = s.bird();
        for (int i = 0; i < FLOORS.length; i++) {
            Down floor = FLOORS[i];
            int n = i + 1;
            Manoeuvre m = teach[i];
            on(floor, () -> {
                b.where = Where.CARRIED;
                s.lofts().sling(s.owner);
                s.check(s.owner.getData(Fledge.SLING).flierLean(), "it should lean out in " + floor);
                s.check(s.lofts().release(s.owner, b) && b.where == Where.FLYING, "it should go in " + floor);
                s.check(b.marks.wingOuter() == floor && b.learned.getFirst() == m && b.learned.size() == n, floor + " gave " + b.marks.wingOuter() + " and " + b.learned);
                s.check(b.flightLeft >= n * 90 * 20 && b.flightLeft <= n * 90 * 20 + Lofts.EVERY, floor + " is " + b.flightLeft + " ticks off");
            });
        }
        s.check(Down.PARADISE.outer == 0x6FBF3A && Down.HOD.outer == Down.HOD.breast, "the outer wing is the breast's colour, but for Paradise's living green");
        s.goHome();
        s.done();
    }

    private static void roofed(GameTestHelper helper) {
        Scene s = new Scene(helper);
        // A passage, open only to the south, and lower than a climb needs.
        for (BlockPos q : BlockPos.betweenClosed(s.home.offset(-2, -1, -3), s.home.offset(2, 4, 12))) {
            boolean way = Math.abs(q.getX() - s.home.getX()) < 2 && q.getY() >= s.home.getY() && q.getY() < s.home.getY() + 4 && q.getZ() > s.home.getZ() - 3;
            s.level.setBlock(q, (way ? Blocks.AIR : Blocks.STONE).defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        s.owner.snapTo(Vec3.atBottomCenterOf(s.home).x, s.home.getY(), Vec3.atBottomCenterOf(s.home).z, 180, 0);
        double[] far = {0};
        boolean[] inside = {false};
        on(Down.HOD, () -> s.check(s.lofts().release(s.owner, s.bird()), "it should go"));
        helper.onEachTick(() -> {
            for (FledgeBird b : s.bodies()) {
                far[0] = Math.max(far[0], b.getZ() - s.home.getZ());
                inside[0] |= !s.level.getBlockState(BlockPos.containing(b.position().add(0, 0.1, 0))).isAir();
            }
        });
        helper.runAfterDelay(100, () -> {
            s.check(far[0] > 6, "it should have flown off down the passage, and got " + far[0]);
            s.check(!inside[0], "it flew through the stone");
            for (BlockPos q : BlockPos.betweenClosed(s.home.offset(-2, -1, -3), s.home.offset(2, 4, 12))) s.level.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            s.done();
        });
    }

    private static void keter(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.goAway();
        Bird b = s.bird();
        on(Down.KETER, () -> {
            s.check(!FledgeConfig.keterStays(), "it passes, unless a server's owner says otherwise");
            s.check(s.lofts().release(s.owner, b) && b.where == Where.FLYING && s.owner.getData(Fledge.FIST).bird() == null, "it should pass, and perch nowhere");
            b.where = Where.CARRIED;
            b.learned.clear();
            b.marks = b.marks.released(Down.EMBER);
            FledgeConfig.KETER_STAYS.set(true);
            try {
                s.check(s.lofts().release(s.owner, b) && b.where == Where.CARRIED, "now it shouldn't leave them");
                s.check(b.marks.wingOuter() == Down.KETER && b.knows(Manoeuvre.ASHFALL), "but it has taken the colour and learned");
                Play.tick(s.server);
                s.check(b.marks.equals(s.owner.getData(Fledge.FIST).bird()) && s.owner.getData(Fledge.SLING).flier() == null, "it should be on the fist and not on the back");
                s.check(Play.lift(s.owner, 0, 0) == Play.Pressed.SENT && s.owner.getData(Fledge.FIST).bird() == null && s.owner.getData(Fledge.SLING).flier() != null, "a press puts it back in its basket");
                s.lofts().release(s.owner, b);
            } finally {
                FledgeConfig.KETER_STAYS.set(false);
            }
        });
        // They've left Keter.
        Play.tick(s.server);
        s.check(b.where == Where.CARRIED && s.owner.getData(Fledge.FIST).bird() == null && s.owner.getData(Fledge.SLING).flier() != null, "anywhere else it's on the back");
        s.goHome();
        s.done();
    }

    private static void refused(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.owner.setGameMode(GameType.SURVIVAL);
        for (var d : List.of(Abyss.LEVEL, Paradise.LEVEL, LampRoom.LEVEL, Trial.ARENA)) s.check(LoftItem.refusedIn(d), "they can't be set down in " + d);
        BlockPos in = new BlockPos(30, LampRoom.FLOOR + 1, 30), out = new BlockPos(30, LampRoom.CEILING + 3, 30);
        s.check(!LoftItem.refusedAt(s.level, in), "outside the lamp it's any place");
        LampRoom.standIn = s.level;
        s.check(LoftItem.refusedAt(s.level, in) && !LoftItem.refusedAt(s.level, out), "in the lamp's room it's refused");
        LampRoom.standIn = null;
        BlockPos ground = s.home.offset(3, 0, 0);
        s.level.setBlock(ground, Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
        s.level.setBlock(ground.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        for (var item : List.of(Fledge.NEST_BOX_ITEM.get(), Fledge.PERCH_ITEM.get())) {
            s.owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
            Paradise.standIn = s.level;
            try {
                s.owner.gameMode.useItemOn(s.owner, s.level, s.owner.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(ground).add(0, 0.5, 0), Direction.UP, ground, false));
            } finally {
                Paradise.standIn = null;
            }
            s.check(s.level.getBlockState(ground.above()).isAir() && s.owner.getMainHandItem().getCount() == 1, "it was set down, or lost");
        }
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        s.level.setBlock(ground, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        s.done();
    }

    // ---- Order birds ----

    private static void orders(Rule c) {
        List<Order> found = new ArrayList<>();
        for (Down d : Down.values()) for (Crown k : Crown.values()) for (Tail t : Tail.values()) {
            Order o = new Marks(d, k, Wings.TWO, t, Down.EMBER).order();
            if (o != null) found.add(o);
        }
        c.that(found.size() == 10 && found.containsAll(List.of(Order.values())), "there should be ten in all, and there are " + found);
        c.that(found.stream().noneMatch(o -> o.down == Down.DAAT || o.down == Down.PARADISE), "none for Da'at or Paradise");
        Marks m = new Marks(Down.HOD, Crown.CAP, Wings.ONE, Tail.HOD_ZIGZAG, null);
        c.that(m.order() == Order.MORNING_SINGER, "that's the Morning Singer");
        for (Face f : Face.values()) {
            Marks kept = m.keeping(f, m);
            c.that((kept.order() == null) == (f != Face.WINGS), "with its " + f + " kept from a parent it's " + kept.order());
            c.that(Marks.unpacked(kept.packed()).equals(kept), "it should be sent as it is: " + kept);
        }
        for (Tail t : Tail.values()) c.that(Marks.unpacked(new Marks(Down.MALKUTH, Crown.SHARD, Wings.THREE, t, Down.PARADISE).packed()).tail() == t, t + " should be sent as itself");
        Trip deeper = trip(m);
        deeper.read(Down.YESOD, Vec3.ZERO, null);
        c.that(deeper.marks().order() == null && deeper.marks().down() == Down.YESOD, "gone deeper it's another floor's bird");
        c.that(Tail.values().length == 21 && Down.values().length == 19, "the page's totals are 21 tails and 19 downs");
    }

    private static void recorded(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        Marks m = new Marks(Down.YESOD, Crown.HALO, Wings.THREE, Tail.YESOD_HORNS, null);
        s.loft().seen.clear();
        Bird egg = s.egg(m);
        s.check(s.loft().orders().isEmpty(), "none is named before it's hatched");
        s.use(box);
        s.check(egg.stage == Stage.CHICK && egg.marks.order() == Order.ARK_WING, "it should be the Ark-Wing, not " + egg.marks);
        s.check(s.all().getFirst().marks().order() == Order.ARK_WING, "everyone who sees it should be told");
        s.loft().birds.remove(egg);
        Loft again = Loft.CODEC.parse(JsonOps.INSTANCE, Loft.CODEC.encodeStart(JsonOps.INSTANCE, s.loft()).getOrThrow()).getOrThrow();
        s.check(again.orders().equals(List.of(Order.ARK_WING)), "it's known for good, and it says " + again.orders());
        // A flier's egg always keeps a face. With the wings up it can still be one.
        Bird parent = s.add(Stage.FLIER, ONE);
        for (Face f : List.of(Face.CROWN, Face.WINGS)) {
            s.loft().birds.removeIf(b -> b.stage == Stage.EGG);
            Bird next = s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), parent);
            next.kept = f.ordinal();
            s.check((next.after(trip(m)).order() == Order.ARK_WING) == (f == Face.WINGS), "with its " + f + " kept it's " + next.after(trip(m)));
        }
        s.done();
    }

    // ---- Lines of birds ----

    /** Its climb is over, and so is its flight. */
    private static void gone(Scene s, Bird bird) {
        Lofts.discard(s.owner.getUUID());
        bird.flightLeft = 0;
    }

    /** One turn of the wheel: the bird is let go somewhere and comes home and lays, the egg goes on a trip with a face up, and its chick grows. */
    private static Bird generation(Scene s, Bird bird, Face up, Marks went) {
        s.loft().birds.removeIf(b -> b.stage == Stage.EGG || b != bird);
        bird.where = Where.CARRIED;
        s.goAway();
        s.check(s.lofts().release(s.owner, bird), "it should go");
        gone(s, bird);
        s.goHome();
        s.second();
        Bird egg = s.loft().birds.stream().filter(b -> b.stage == Stage.EGG && bird.id.equals(b.parent)).findFirst().orElse(null);
        s.check(egg != null && bird.where == Where.NEST, "home, it should have laid");
        s.use(s.home);
        s.check(egg.where == Where.CARRIED, "it should be on the back");
        egg.kept = up.ordinal();
        s.loft().trip = trip(went);
        s.use(s.home);
        s.check(egg.stage == Stage.CHICK, "it should be hatching");
        egg.hatchStart -= Numbers.HATCH_TICKS;
        Lofts.tick(s.server);
        egg.stage = Stage.FLIER;
        return egg;
    }

    private static void line(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        // The links are won first, by somebody much beaten about; then a clean walk; then a long flight; and then wherever they like.
        Bird a = s.add(Stage.FLIER, new Marks(Down.MALKUTH, Crown.CROOKED, Wings.ONE, Tail.MALKUTH_LINKS, null));
        Bird b = generation(s, a, Face.TAIL, new Marks(Down.KETER, Crown.HALO, Wings.TWO, Tail.STUB, null));
        s.check(b.marks.tail() == Tail.MALKUTH_LINKS && b.marks.tailFrom() == Down.MALKUTH && b.marks.crown() == Crown.HALO && !b.marks.crownKept(), "the tail is kept and the crown won: " + b.marks);
        Bird c = generation(s, b, Face.CROWN, new Marks(Down.VIOLET, Crown.SHARD, Wings.THREE, Tail.FISH, null));
        s.check(c.marks.tail() == Tail.MALKUTH_LINKS && c.marks.tailFrom() == Down.MALKUTH && c.marks.crown() == Crown.HALO && c.marks.crownFrom() == Down.KETER && c.marks.down() == Down.VIOLET && c.marks.wings() == Wings.THREE,
                "both are kept, each in its own trip's colour: " + c.marks);
        s.saveAndRead();
        c = s.loft().bird(c.id);
        Bird d = generation(s, c, Face.CROWN, new Marks(Down.PARADISE, Crown.CAP, Wings.ONE, Tail.WHEAT, null));
        s.check(d.marks.crown() == Crown.HALO && d.marks.crownFrom() == Down.KETER && d.marks.tail() == Tail.WHEAT && d.marks.down() == Down.PARADISE, "with the crown up twice only it is kept, still Keter's: " + d.marks);
        Bird e = generation(s, d, Face.WINGS, new Marks(Down.HOD, Crown.SHARD, Wings.THREE, Tail.BOB, null));
        s.check(e.marks.crown() == Crown.HALO && e.marks.crownFrom() == Down.KETER && e.marks.wings() == Wings.ONE && e.marks.wingsFrom() == Down.PARADISE, "four trips on it still says where: " + e.marks);
        s.check(e.marks.order() == null, "one that's been put together is no order bird");
        s.done();
    }

    private static void everyRelease(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird bird = s.add(Stage.FLIER, ONE);
        for (int i = 0; i < 4; i++) {
            Bird egg = null;
            bird.where = Where.CARRIED;
            s.goAway();
            Down there = FLOORS[i * 3];
            on(there, () -> s.lofts().release(s.owner, bird));
            gone(s, bird);
            s.goHome();
            s.second();
            for (Bird b : s.loft().birds) if (b.stage == Stage.EGG && bird.id.equals(b.parent)) egg = b;
            s.check(egg != null, "it should lay after release " + (i + 1));
            s.check(egg.from.wingOuter() == there, "its egg knows where it has been");
            s.loft().birds.remove(egg);
        }
        s.check(bird.learned.size() == 4, "and it has learned from each: " + bird.learned);
        s.done();
    }

    // ---- Other players ----

    private static void near(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        s.add(Stage.FLIER, ONE);
        s.goAway();
        s.second();
        s.check(s.all().isEmpty(), "with nobody there, there's nothing to see");
        ServerPlayer v = visitor(s, Vec3.atBottomCenterOf(s.home.east(3)));
        s.second();
        s.check(s.all().size() == 1, "a visitor should see it, with its owner online and elsewhere");
        s.server.getPlayerList().remove(s.owner);
        s.check(s.all().isEmpty(), "and not with its owner gone");
        s.server.getPlayerList().remove(v);
        s.done();
    }

    private static void visitor(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box(), perch = s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 0));
        Bird flier = s.add(Stage.FLIER, ONE), chick = s.add(Stage.CHICK, ONE), up = s.loft().add(Stage.FLIER, Where.WHEEL);
        Bird egg = s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), flier);
        s.lofts().reconcile(s.owner);
        ServerPlayer v = visitor(s, Vec3.atBottomCenterOf(s.home.offset(2, 0, 2)));
        BlockState box0 = s.level.getBlockState(box), perch0 = s.level.getBlockState(perch);
        int bodies = s.all().size();
        for (boolean low : new boolean[] {false, true}) {
            v.setShiftKeyDown(low);
            for (BlockPos at : new BlockPos[] {box, perch}) {
                s.level.getBlockState(at).useWithoutItem(s.level, v, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
                s.check(s.level.getBlockState(at).getDestroyProgress(v, s.level, at) == 0, "they should get nowhere with breaking it");
            }
            Lofts.body(s.owner.getUUID(), chick).interact(v, InteractionHand.MAIN_HAND, Vec3.ZERO);
        }
        s.check(!Lofts.body(s.owner.getUUID(), flier).interact(v, InteractionHand.MAIN_HAND, Vec3.ZERO).consumesAction(), "crouching, they can't take it");
        s.check(!s.lofts().sendUp(v, flier.id) && !s.lofts().callDown(v, up.id) && !s.lofts().ride(v, flier.id) && !s.lofts().letGo(v), "the page's buttons and the let-go are for one's own");
        for (Entity b : s.all()) {
            v.attack(b);
            s.check(b.isAlive(), "it was hurt");
        }
        s.check(s.level.getBlockState(box) == box0 && s.level.getBlockState(perch) == perch0, "neither block should have changed");
        s.check(egg.kept == Face.FIRST.ordinal() && egg.where == Where.NEST && chick.stage == Stage.CHICK && chick.hops == 0 && flier.where == Where.NEST && up.where == Where.WHEEL && s.all().size() == bodies, "nor any bird");
        s.check(v.getData(Fledge.SLING).empty(), "and they carry nothing off");
        s.server.getPlayerList().remove(v);
        s.done();
    }

    private static void offline(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box(), perch = s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 0));
        Bird flier = s.add(Stage.FLIER, ONE), up = s.loft().add(Stage.FLIER, Where.WHEEL);
        Bird egg = s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), flier);
        s.second();
        ServerPlayer v = visitor(s, Vec3.atBottomCenterOf(s.home.offset(2, 0, 2)));
        s.server.getPlayerList().remove(s.owner);
        helper.runAfterDelay(45, () -> {
            s.check(s.all().isEmpty() && s.level.getEntities(Fledge.FLOCK.get(), f -> s.owner.getUUID().equals(f.owner) && !f.isRemoved()).isEmpty(), "with nobody to answer to there are no birds about");
            s.level.explode(null, box.getX() + 2, box.getY() + 0.5, box.getZ() + 0.5, 6, Level.ExplosionInteraction.TNT);
            for (BlockPos at : new BlockPos[] {box, perch}) s.check(s.level.getBlockState(at).getBlock() instanceof LoftBlock && s.level.getBlockState(at).getDestroyProgress(v, s.level, at) == 0, "the blocks should be as safe as ever");
            s.level.getBlockState(box).useWithoutItem(s.level, v, new BlockHitResult(Vec3.atCenterOf(box), Direction.UP, box, false));
            s.check(egg.where == Where.NEST && s.nestBox(box).hasEgg() && flier.where == Where.NEST && up.where == Where.WHEEL, "and every record as it was");
            s.server.getPlayerList().remove(v);
            clear(s);
            s.done();
        });
    }

    private static void pistons(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box(), perch = s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 0));
        List<BlockPos> put = new ArrayList<>();
        for (BlockPos at : new BlockPos[] {box, perch}) {
            BlockPos piston = at.north(), power = piston.north(), fire = at.south();
            s.level.setBlock(piston, Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.SOUTH), Block.UPDATE_ALL);
            s.level.setBlock(power, Blocks.REDSTONE_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
            s.level.setBlock(fire.below(), Blocks.NETHERRACK.defaultBlockState(), Block.UPDATE_ALL);
            s.level.setBlock(fire, Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
            put.addAll(List.of(piston, power, fire, fire.below()));
            for (Direction d : Direction.values()) s.check(!s.level.getBlockState(at).isFlammable(s.level, at, d), "it would burn");
        }
        helper.runAfterDelay(60, () -> {
            for (BlockPos at : new BlockPos[] {box, perch}) {
                s.check(s.level.getBlockState(at).getBlock() instanceof LoftBlock && s.level.getBlockEntity(at) instanceof Owned o && s.owner.getUUID().equals(o.owner()), "it was moved or burned");
                s.check(!s.level.getBlockState(at.north()).getValue(PistonBaseBlock.EXTENDED), "the piston should have been stopped");
            }
            for (BlockPos q : put.reversed()) s.level.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            s.done();
        });
    }

    /** Two of them on one ledge, a few ticks apart. The later one gets home to find the other's bird asleep and their own not back. */
    private static void together(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        s.loft().birds.clear();
        Bird mine = s.loft().add(Stage.FLIER, Where.CARRIED);
        ServerPlayer other = visitor(s, s.owner.position());
        Loft theirs = s.lofts().loft(other.getUUID());
        theirs.home = GlobalPos.of(s.level.dimension(), s.home.offset(6, 0, 0));
        Bird yours = theirs.add(Stage.FLIER, Where.CARRIED);
        s.goAway();
        other.snapTo(s.owner.position());
        // The same second, so that only the order of it tells them apart.
        int[] at = {0};
        helper.onEachTick(() -> {
            int phase = s.server.getTickCount() % Lofts.EVERY;
            if (at[0] == 0 && phase == 4) {
                at[0] = 1;
                on(Down.CHOKMAH, () -> s.lofts().release(other, yours));
            } else if (at[0] == 1 && phase == 9) {
                at[0] = 2;
                on(Down.CHOKMAH, () -> s.lofts().release(s.owner, mine));
                s.check(mine.flightLeft - yours.flightLeft == 5, "five ticks later it has five more to go, and it's " + (mine.flightLeft - yours.flightLeft));
                mine.flightLeft -= 1700 * 2;
                yours.flightLeft -= 1700 * 2;
            }
        });
        helper.runAfterDelay(260, () -> {
            s.check(at[0] == 2 && yours.flightLeft == 0 && mine.flightLeft == 0, "both should be back: " + yours.flightLeft + ", " + mine.flightLeft);
            s.check(mine.homeAt - yours.homeAt == 5, "and the order they got in kept to the tick: " + yours.homeAt + ", " + mine.homeAt);
            s.check(mine.where == Where.FLYING && yours.where == Where.FLYING && s.all().isEmpty(), "with nobody to see it nothing is said");
            // Only one of them has come home, and stands between the two lofts.
            other.snapTo(Vec3.atBottomCenterOf(s.home.east(12)));
            s.second();
            s.lofts().second(other, theirs);
            FledgeBird a = Lofts.body(s.owner.getUUID(), mine);
            s.check(a != null && a.act() == Act.SLEEP && mine.changedUnseen && mine.where == Where.NEST, "somebody else sees it asleep on its perch");
            s.goHome();
        });
        helper.runAfterDelay(300, () -> {
            FledgeBird a = Lofts.body(s.owner.getUUID(), mine);
            s.check(a.act() == Act.STRETCH || a.act() == Act.SIT, "it should wake for its owner, not " + a.act());
            s.check(s.loft().birds.stream().filter(b -> b.stage != Stage.EGG).count() == 1 && s.all().size() == 1, "one bird, once");
            s.server.getPlayerList().remove(other);
            theirs.birds.clear();
            theirs.home = null;
            s.done();
        });
    }

    // ---- What it costs ----

    /** Generous, for a slow machine. What it really takes is in the log. */
    private static final double MOST_MILLIS = 5;

    private static void cost(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        for (int i = 0; i < 6; i++) s.place(Fledge.PERCH.get(), s.home.offset(4 + i * 2, 0, 4));
        while (s.loft().places() < Numbers.MAX_BODIES) s.add(Stage.FLIER, ONE);
        for (int i = 0; i < Numbers.FLOCK_DRAWN; i++) s.loft().add(Stage.FLIER, Where.WHEEL).marks = ONE;
        s.loft().add(Stage.EGG, Where.CARRIED);
        s.loft().trip = trip(ONE);
        s.second();
        helper.runAfterDelay(40, () -> {
            Life.on = true;
            int n = 400;
            double[] took = new double[3];
            for (int warm = 0; warm < 2; warm++) {
                long t0 = System.nanoTime();
                for (int i = 0; i < n; i++) s.second();
                long t1 = System.nanoTime();
                for (int i = 0; i < n; i++) for (Entity e : s.all()) e.tick();
                long t2 = System.nanoTime();
                for (int i = 0; i < n; i++) on(Down.MALKUTH, () -> AbyssDeeds.look(s.owner, s.loft(), Down.MALKUTH));
                long t3 = System.nanoTime();
                took = new double[] {(t1 - t0) / 1e6 / n, (t2 - t1) / 1e6 / n, (t3 - t2) / 1e6 / n};
            }
            Life.on = false;
            LOG.info("Loft cost, {} bodies and a flock of {}: {} ms once a second; {} ms a tick for the bodies; {} ms once a second to look for a floor's deed", s.all().size(), FledgeFlock.looks(s.loft()).size(),
                    String.format("%.4f", took[0]), String.format("%.4f", took[1]), String.format("%.4f", took[2]));
            s.check(s.all().size() == Numbers.MAX_BODIES, "there should be twelve, and there are " + s.all().size());
            s.check(took[0] < MOST_MILLIS && took[1] < MOST_MILLIS && took[2] < MOST_MILLIS, "it takes " + took[0] + ", " + took[1] + " and " + took[2] + " ms");
            s.done();
        });
    }
}
