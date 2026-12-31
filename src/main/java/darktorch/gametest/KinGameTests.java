package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Malkuth;
import darktorch.abyss.kin.ArchiveMobs;
import darktorch.abyss.kin.BeastMobs;
import darktorch.abyss.kin.BlackDog;
import darktorch.abyss.kin.MalkuthBeasts;
import darktorch.abyss.kin.MalkuthMobs;
import darktorch.abyss.kin.QuietBeasts;
import darktorch.abyss.kin.UpperMobs;
import darktorch.abyss.mob.ChesedBeasts;
import darktorch.abyss.mob.ChokmahMobs;
import darktorch.abyss.mob.Malach;
import darktorch.abyss.mob.TiferetMobs;
import darktorch.abyss.mob.Unicorn;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The one trick of each reskinned creature (darktorch.abyss.kin). */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class KinGameTests {
    private KinGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("kin"));
        add(event, env, "snuffer_puts_lights_out", KinGameTests::snuffer);
        add(event, env, "pitch_creeper_leaves_fire", KinGameTests::pitch);
        add(event, env, "torch_eater_goes_for_the_torch", KinGameTests::eater);
        add(event, env, "blind_archer_shoots_the_torch_out", KinGameTests::archer);
        add(event, env, "lamp_bearer_carries_its_light", KinGameTests::bearer);
        add(event, env, "dark_walker_stops_in_the_light", KinGameTests::walker);
        add(event, env, "unicorn_leaves_at_a_drawn_sword", KinGameTests::flees);
        add(event, env, "unicorn_is_won_with_lotus", 600, KinGameTests::fed);
        add(event, env, "unicorn_struck_gores", KinGameTests::gored);
        add(event, env, "whispers_are_known_however_typed", KinGameTests::whispers);
        add(event, env, "frozen_blow_chills", KinGameTests::chills);
        add(event, env, "dew_bees_take_nectar_home", 4800, KinGameTests::honey);
        add(event, env, "dew_bees_breed_with_bees", 800, KinGameTests::bees);
        add(event, env, "frozen_is_let_out_by_lightning", KinGameTests::frozen);
        add(event, env, "reader_wants_its_book_back", KinGameTests::reader);
        add(event, env, "cat_leaves_a_statue_that_stirs", KinGameTests::cat);
        add(event, env, "dew_bee_never_stings", KinGameTests::bee);
        add(event, env, "tree_serpent_keeps_to_its_tree", KinGameTests::serpent);
        add(event, env, "owl_leaves_when_you_come", 800, KinGameTests::owl);
        add(event, env, "wheel_mite_mends_a_wheel", KinGameTests::mend);
        add(event, env, "beetle_rolls_for_stargrass", KinGameTests::roll);
        add(event, env, "tame_owl_strikes_what_flies", 600, KinGameTests::owlFights);
        add(event, env, "tame_owl_comes_or_stays", 300, KinGameTests::owlComes);
        add(event, env, "beetles_and_owls_breed", 800, KinGameTests::breeds);
        add(event, env, "sin_eater_takes_one", KinGameTests::sins);
        add(event, env, "sin_eaters_killer_has_what_it_carried", KinGameTests::paid);
        add(event, env, "black_dog_walks_beside", KinGameTests::dog);
        add(event, env, "black_dog_is_tamed_with_moondew", KinGameTests::tamedDog);
        add(event, env, "black_dog_bites_and_spares", KinGameTests::bites);
        add(event, env, "black_dog_comes_after_them", KinGameTests::comesAfter);
        add(event, env, "pale_fish_goes_in_a_bucket", KinGameTests::bucket);
        add(event, env, "ivory_kick_lands_late", KinGameTests::ivory);
        add(event, env, "filer_takes_one_thing_and_files_it", KinGameTests::filer);
        add(event, env, "filer_is_shaken_off", KinGameTests::shaken);
        add(event, env, "shelver_minds_noise_and_falls_to_its_letter", KinGameTests::shelver);
        add(event, env, "wall_ear_tells_the_golems", KinGameTests::ear);
        add(event, env, "bookworm_eats_through_a_shelf", KinGameTests::bookworm);
        add(event, env, "pale_fish_is_caught_in_the_hand", KinGameTests::fish);
        add(event, env, "pale_fish_killed_brings_no_more", KinGameTests::fishedOut);
        add(event, env, "pale_fish_membrane_only_from_a_player", KinGameTests::membrane);
        add(event, env, "last_cup_has_poison_twice", KinGameTests::lastCup);
        add(event, env, "deer_has_it_from_the_other", KinGameTests::deer);
        add(event, env, "peacock_cries_at_a_stirring_statue", KinGameTests::peacock);
        // How long it flies about first is chance.
        add(event, env, "crows_sit_and_go", 1600, KinGameTests::crow);
        add(event, env, "flock_breaks_together", KinGameTests::flock);
        add(event, env, "moon_dog_only_won_at_new_moon", KinGameTests::moondog);
        add(event, env, "enchanter_changes_two_blocks", KinGameTests::swap);
        add(event, env, "moths_put_a_torch_out", KinGameTests::moth);
        add(event, env, "bogged_arrows_poison", KinGameTests::bogged);
        add(event, env, "jackals_wait_for_the_dark", 700, KinGameTests::jackals);
        add(event, env, "arrow_snake_looses_once", KinGameTests::snake);
        add(event, env, "hairy_one_calls_another", KinGameTests::hairy);
        add(event, env, "hairy_one_struck_calls_nobody", KinGameTests::hushed);
        add(event, env, "screech_owl_takes_the_torch_and_puts_it_down", 900, FLIES, KinGameTests::thief);
        add(event, env, "screech_owl_moves_to_see_you", 900, FLIES, KinGameTests::peeks);
        add(event, env, "vultures_go_round_the_hurt", KinGameTests::vultures);
        add(event, env, "ostrich_kicks_the_torch_out", KinGameTests::ostrich);
    }

    /** Further than an owl looks for a light or for somewhere to sit. */
    private static final int FLIES = 48;

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        add(event, env, name, 400, body);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, int ticks, Consumer<GameTestHelper> body) {
        add(event, env, name, ticks, 14, body);
    }

    /** With this much empty space round it. Whatever is on a test's plot when it passes is taken away, another test's owl too. */
    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, int ticks, int round, Consumer<GameTestHelper> body) {
        String id = "kin_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks, 0, true, Rotation.NONE, false, 1, 1, false, round), id, body));
    }

    /** By a light they stay out of reach. With it gone, they call first, and then they come. */
    private static void jackals(GameTestHelper helper) {
        floor(helper, 16);
        BlockPos lamp = new BlockPos(1, 1, 0);
        helper.setBlock(lamp, Blocks.LANTERN);
        ServerPlayer p = player(helper, 0, 0);
        // Light is worked out on a thread of its own, and on a busy machine it can come later than the jackal would.
        MalkuthBeasts.Jackal[] made = new MalkuthBeasts.Jackal[1];
        long[] since = new long[1];
        boolean[] called = {false};
        helper.onEachTick(() -> {
            if (made[0] == null) {
                if (helper.getLevel().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, p.blockPosition()) < 10) return;
                made[0] = put(helper, MalkuthBeasts.JACKAL.get(), 10, 0);
                since[0] = helper.getTick();
            }
            var it = made[0];
            long t = helper.getTick() - since[0];
            if (t > 20 && t < 200) check(helper, it.distanceTo(p) > 5 && it.act() == 0, "it should keep off: " + it.distanceTo(p) + ", " + it.act());
            if (t == 200) helper.setBlock(lamp, Blocks.AIR);
            if (it.act() == MalkuthBeasts.Jackal.CALL) called[0] = true;
        });
        helper.succeedWhen(() -> {
            var it = made[0];
            check(helper, it != null, "the lamp never lit");
            check(helper, helper.getTick() - since[0] > 200 && called[0], "it should have called");
            check(helper, p.getHealth() < p.getMaxHealth(), "it should have bitten: " + it.distanceTo(p) + ", " + it.act());
            p.discard();
        });
    }

    private static void snake(GameTestHelper helper) {
        floor(helper, 12);
        ServerPlayer p = player(helper, 9, 0);
        var it = put(helper, MalkuthBeasts.ARROW_SNAKE.get(), 0, 0);
        helper.succeedWhen(() -> {
            check(helper, p.getHealth() < p.getMaxHealth(), "it should have struck: " + it.distanceTo(p) + ", " + it.act());
            check(helper, it.act() == MalkuthBeasts.ArrowSnake.SPENT && it.onGround(), "it should be lying there spent: " + it.act());
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.ARROW));
            it.mobInteract(p, InteractionHand.MAIN_HAND);
            check(helper, p.getInventory().contains(s -> s.is(Items.TIPPED_ARROW)), "there should be a tipped arrow");
            p.discard();
        });
    }

    private static java.util.List<MalkuthBeasts.HairyOne> hairies(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(MalkuthBeasts.HairyOne.class, new net.minecraft.world.phys.AABB(helper.absolutePos(BlockPos.ZERO)).inflate(22));
    }

    private static void hairy(GameTestHelper helper) {
        floor(helper, 14);
        ServerPlayer p = player(helper, 12, 0);
        put(helper, MalkuthBeasts.HAIRY_ONE.get(), 0, 0);
        helper.succeedWhen(() -> {
            check(helper, hairies(helper).size() == 2, "there should be two: " + hairies(helper).size());
            hairies(helper).forEach(net.minecraft.world.entity.Entity::discard);
            p.discard();
        });
    }

    private static void hushed(GameTestHelper helper) {
        floor(helper, 14);
        ServerPlayer p = player(helper, 12, 0);
        var it = put(helper, MalkuthBeasts.HAIRY_ONE.get(), 0, 0);
        boolean[] struck = {false};
        helper.onEachTick(() -> {
            if (it.act() != MalkuthBeasts.HairyOne.CALL) return;
            it.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1);
            struck[0] = true;
        });
        helper.runAfterDelay(110, () -> {
            check(helper, struck[0] && hairies(helper).size() == 1, "nobody should have come: " + hairies(helper).size());
            p.discard();
            helper.succeed();
        });
    }

    private static void thief(GameTestHelper helper) {
        floor(helper, 14);
        for (int y = 1; y < 6; y++) helper.setBlock(new BlockPos(-6, y, 0), Blocks.OAK_LOG);
        // Somewhere for it to go with it.
        for (int k = -1; k <= 1; k++) for (int j = -1; j <= 1; j++) for (int y = 1; y < 4; y++) helper.setBlock(new BlockPos(12 + k, y, 12 + j), Blocks.STONE);
        var it = helper.spawn(MalkuthBeasts.SCREECH_OWL.get(), new BlockPos(-6, 6, 0));
        it.setPersistenceRequired();
        ServerPlayer p = player(helper, 4, 0);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH, 12));
        boolean[] had = {false};
        roams(helper);
        helper.onEachTick(() -> had[0] |= p.getMainHandItem().isEmpty());
        helper.succeedWhen(() -> {
            check(helper, had[0], "it should have the torches: " + it.act() + ", " + it.way());
            check(helper, !helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(64), e -> e.getItem().is(Items.TORCH) && e.getItem().getCount() == 12).isEmpty(), "it should have put them down: " + it.way());
            p.discard();
        });
    }

    /** Its perch can be further off than the chunks a test keeps ticking, and it would stop there for good. */
    private static void roams(GameTestHelper helper) {
        var mid = net.minecraft.world.level.ChunkPos.containing(helper.absolutePos(BlockPos.ZERO));
        helper.onEachTick(() -> {
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) helper.getLevel().setChunkForced(mid.x() + x, mid.z() + z, true);
        });
    }

    /** Behind a wall it can't get at anybody, so it doesn't stay there. */
    private static void peeks(GameTestHelper helper) {
        floor(helper, 14);
        for (int z = -6; z <= 6; z++) for (int y = 1; y < 7; y++) helper.setBlock(new BlockPos(-4, y, z), Blocks.STONE);
        var it = put(helper, MalkuthBeasts.SCREECH_OWL.get(), -8, 0);
        ServerPlayer p = player(helper, 4, 0);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH, 12));
        roams(helper);
        helper.succeedWhen(() -> {
            check(helper, p.getMainHandItem().isEmpty(), "it should have the torches: " + it.act() + ", " + it.way());
            p.discard();
        });
    }

    private static void vultures(GameTestHelper helper) {
        floor(helper, 12);
        var a = put(helper, MalkuthBeasts.VULTURE.get(), 6, 0);
        ServerPlayer p = player(helper, 0, 0);
        p.setHealth(4);
        p.getFoodData().setFoodLevel(10);
        helper.succeedWhen(() -> {
            check(helper, a.act() == MalkuthBeasts.Vulture.SOAR && a.getY() > p.getY() + 7 && a.position().subtract(p.position()).horizontalDistance() < 11, "it should be over them: " + a.way());
            p.discard();
        });
    }

    private static void ostrich(GameTestHelper helper) {
        floor(helper, 10);
        BlockPos torch = torch(helper, 7, 0);
        var it = put(helper, MalkuthBeasts.RUST_OSTRICH.get(), -4, 0);
        boolean[] spent = {false};
        helper.onEachTick(() -> spent[0] |= helper.getBlockState(torch).is(AbyssBlocks.SPENT_TORCH.get()));
        helper.succeedWhen(() -> check(helper, spent[0] && helper.getBlockState(torch).isAir() && it.act() == 0, "it should have put it out and eaten it: " + it.act()));
    }

    /** It finds the trunk beside it, and nothing done to it does anything. */
    private static void serpent(GameTestHelper helper) {
        floor(helper, 3);
        for (int y = 1; y < 8; y++) helper.setBlock(new BlockPos(1, y, 1), Blocks.OAK_LOG);
        helper.setBlock(new BlockPos(2, 1, 1), Blocks.OAK_LOG);
        var it = helper.spawn(BeastMobs.TREE_SERPENT.get(), new BlockPos(1, 1, 2));
        it.setPersistenceRequired();
        Vec3 trunk = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 1)));
        helper.runAfterDelay(50, () -> {
            check(helper, it.winds(), "it should have found its tree");
            it.hurtServer(helper.getLevel(), helper.getLevel().damageSources().lightningBolt(), 50);
            it.push(1, 1, 1);
        });
        helper.runAfterDelay(100, () -> {
            check(helper, it.isAlive() && it.getHealth() == it.getMaxHealth(), "it should be unhurt");
            check(helper, it.position().distanceTo(trunk) < 0.01, "it should be round its trunk, " + trunk + ", not at " + it.position());
            helper.succeed();
        });
    }

    // ---- The harmless ones ----

    private static <T extends net.minecraft.world.entity.Mob> T put(GameTestHelper helper, net.minecraft.world.entity.EntityType<T> type, int x, int z) {
        T it = helper.spawn(type, new BlockPos(x, 1, z));
        it.setPersistenceRequired();
        return it;
    }

    private static void owl(GameTestHelper helper) {
        floor(helper, 14);
        for (int y = 1; y < 6; y++) helper.setBlock(new BlockPos(0, y, 0), Blocks.OAK_LOG);
        var it = helper.spawn(QuietBeasts.GREY_OWL.get(), new BlockPos(0, 6, 0));
        it.setPersistenceRequired();
        // It can sit down, or fly, past the plot's edge, where nothing would tick: the ground goes with it.
        var kept = new java.util.HashSet<net.minecraft.world.level.ChunkPos>();
        helper.onEachTick(() -> net.minecraft.world.level.ChunkPos.rangeClosed(it.chunkPosition(), 1).forEach(c -> {
            if (helper.getLevel().setChunkForced(c.x(), c.z(), true)) kept.add(c);
        }));
        // How far its first flight goes is chance, so it is waited for.
        Vec3[] sat = new Vec3[1];
        ServerPlayer[] p = new ServerPlayer[1];
        helper.startSequence().thenIdle(20)
                .thenWaitUntil(() -> check(helper, it.act() == 0, "it should be sitting, not " + it.act() + " " + it.way()))
                .thenExecute(() -> {
                    sat[0] = it.position();
                    p[0] = player(helper, 0, 0);
                    p[0].snapTo(it.position().add(2, 0, 0));
                })
                .thenWaitUntil(() -> check(helper, it.position().distanceTo(sat[0]) > 5, "it should have gone: " + it.act() + " " + it.way() + (helper.getLevel().isPositionEntityTicking(it.blockPosition()) ? "" : ", where nothing ticks")))
                .thenExecute(() -> {
                    p[0].discard();
                    kept.forEach(c -> helper.getLevel().setChunkForced(c.x(), c.z(), false));
                })
                .thenSucceed();
    }

    /** One that's somebody's goes for what they've hit, though it's up in the air. */
    private static void owlFights(GameTestHelper helper) {
        floor(helper, 10);
        ServerPlayer p = player(helper, 0, 0);
        var it = helper.spawn(QuietBeasts.GREY_OWL.get(), new BlockPos(2, 1, 0));
        it.own(p);
        var phantom = helper.spawn(net.minecraft.world.entity.EntityTypes.PHANTOM, new BlockPos(5, 9, 3));
        phantom.setNoAi(true);
        phantom.setPersistenceRequired();
        phantom.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        check(helper, it.owned() && it.getMaxHealth() == 24, "it should be theirs");
        helper.runAfterDelay(10, () -> p.setLastHurtMob(phantom));
        helper.succeedWhen(() -> {
            check(helper, phantom.getHealth() <= phantom.getMaxHealth() - 8, "it should have struck it twice by now: " + phantom.getHealth() + ", " + it.act() + " " + it.way());
            p.discard();
        });
    }

    /** Told to stay it stays, and otherwise it comes along. */
    private static void owlComes(GameTestHelper helper) {
        floor(helper, 14);
        ServerPlayer p = player(helper, -12, 0);
        var stays = helper.spawn(QuietBeasts.GREY_OWL.get(), new BlockPos(-12, 1, 3));
        var comes = helper.spawn(QuietBeasts.GREY_OWL.get(), new BlockPos(-12, 1, -3));
        stays.own(p);
        comes.own(p);
        helper.startSequence().thenIdle(20).thenExecute(() -> {
            stays.mobInteract(p, InteractionHand.MAIN_HAND);
            check(helper, stays.stays() && !comes.stays(), "the one should have been told to stay");
            p.snapTo(helper.absoluteVec(new Vec3(12.5, 1, 0.5)));
        }).thenIdle(100).thenExecute(() -> {
            check(helper, comes.distanceTo(p) < 11, "it should have come along: " + comes.distanceTo(p) + ", " + comes.way());
            check(helper, stays.distanceTo(p) > 16, "and the other should have stayed: " + stays.distanceTo(p));
            p.discard();
        }).thenSucceed();
    }

    private static void breeds(GameTestHelper helper) {
        floor(helper, 10);
        ServerPlayer p = player(helper, 0, 0);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_LEAVES, 2));
        for (int x = -1; x <= 1; x += 2) put(helper, QuietBeasts.GLIMMER_BEETLE.get(), x, 2).mobInteract(p, InteractionHand.MAIN_HAND);
        check(helper, p.getMainHandItem().isEmpty(), "each should have had its leaf");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.STAR_SPECK.get(), 2));
        for (int x = -1; x <= 1; x += 2) {
            var owl = helper.spawn(QuietBeasts.GREY_OWL.get(), new BlockPos(x * 3, 1, -4));
            owl.own(p);
            owl.mobInteract(p, InteractionHand.MAIN_HAND);
        }
        var round = net.minecraft.world.phys.AABB.ofSize(p.position(), 30, 20, 30);
        helper.succeedWhen(() -> {
            check(helper, helper.getLevel().getEntitiesOfClass(QuietBeasts.GlimmerBeetle.class, round, b -> b.isBaby() && b.isPersistenceRequired()).size() == 1, "there should be a young beetle, and it should be there to stay");
            var young = helper.getLevel().getEntitiesOfClass(darktorch.abyss.kin.GreyOwl.class, round, o -> o.isBaby());
            check(helper, young.size() == 1 && young.getFirst().getOwner() == p, "there should be a young owl of theirs");
            p.discard();
        });
    }

    private static void mend(GameTestHelper helper) {
        floor(helper, 6);
        BlockPos gap = new BlockPos(3, 1, 0);
        for (var d : net.minecraft.core.Direction.values()) if (d != net.minecraft.core.Direction.WEST) helper.setBlock(gap.relative(d), AbyssBlocks.WHEELWORK.get());
        var it = put(helper, QuietBeasts.WHEEL_MITE.get(), 0, 0);
        it.sees(helper.absolutePos(gap));
        helper.succeedWhen(() -> check(helper, helper.getBlockState(gap).is(AbyssBlocks.WHEELWORK.get()), "it should have mended it: " + it.act()));
    }

    private static void roll(GameTestHelper helper) {
        floor(helper, 8);
        var it = put(helper, QuietBeasts.GLIMMER_BEETLE.get(), 0, 0);
        ServerPlayer p = player(helper, 2, 0);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.STARGRASS.get(), 2));
        it.mobInteract(p, InteractionHand.MAIN_HAND);
        check(helper, p.getMainHandItem().getCount() == 1 && it.act() == QuietBeasts.GlimmerBeetle.ROLL, "it should have taken it");
        helper.succeedWhen(() -> {
            check(helper, !helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, it.getBoundingBox().inflate(4), e -> e.getItem().is(AbyssBlocks.STAR_SPECK.get())).isEmpty(), "there should be a star speck");
            p.discard();
        });
    }

    private static void sins(GameTestHelper helper) {
        floor(helper, 5);
        var it = put(helper, QuietBeasts.SIN_EATER.get(), 0, 0);
        ServerPlayer p = player(helper, 2, 0);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 4000));
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED, 4000));
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BREAD));
        it.mobInteract(p, InteractionHand.MAIN_HAND);
        helper.succeedWhen(() -> {
            check(helper, !p.hasEffect(net.minecraft.world.effect.MobEffects.POISON) && it.laden(), "it should have it now: " + it.act());
            check(helper, p.hasEffect(net.minecraft.world.effect.MobEffects.SPEED), "that was no sin");
            p.discard();
        });
    }

    private static void paid(GameTestHelper helper) {
        floor(helper, 5);
        var it = put(helper, QuietBeasts.SIN_EATER.get(), 0, 0);
        ServerPlayer p = player(helper, 2, 0);
        var poison = net.minecraft.world.effect.MobEffects.POISON;
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(poison, 4000));
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BREAD));
        it.mobInteract(p, InteractionHand.MAIN_HAND);
        boolean[] struck = {false};
        helper.succeedWhen(() -> {
            if (!struck[0]) {
                check(helper, it.laden() && !p.hasEffect(poison), "it should have it first");
                struck[0] = true;
                it.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(p), 100);
            }
            check(helper, p.hasEffect(poison) && p.getEffect(poison).getDuration() > 3000, "its killer should have it back");
            var drops = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, it.getBoundingBox().inflate(4));
            check(helper, drops.stream().anyMatch(d -> d.getItem().is(AbyssBlocks.OBOL.get())) && drops.stream().anyMatch(d -> d.getItem().is(Items.BREAD)), "a fee and a crust");
            p.discard();
        });
    }

    private static void tamedDog(GameTestHelper helper) {
        floor(helper, 9);
        ServerPlayer p = player(helper, 2, 0), other = player(helper, -2, 0);
        BlackDog it = put(helper, QuietBeasts.BLACK_DOG.get(), 0, 0);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.MOONDEW.get()));
        it.mobInteract(p, InteractionHand.MAIN_HAND);
        check(helper, it.getOwner() == p && BlackDog.has(p) && p.getInventory().contains(new ItemStack(Items.GLASS_BOTTLE)), "it should be theirs, and the bottle back");
        var level = helper.getLevel();
        it.hurtServer(level, level.damageSources().playerAttack(p), 50);
        check(helper, it.getHealth() == it.getMaxHealth() && it.act() != BlackDog.LEAVE, "it can't be hurt, and doesn't mind its owner");
        for (int k = 0; k < 3; k++) {
            check(helper, it.act() != BlackDog.LEAVE, "not yet: " + k);
            it.hurtServer(level, level.damageSources().playerAttack(other), 50);
        }
        check(helper, it.act() == BlackDog.LEAVE && it.getHealth() == it.getMaxHealth() && BlackDog.has(p), "three blows from somebody else send it off, and it's still theirs");
        p.discard();
        other.discard();
        helper.succeed();
    }

    private static void bites(GameTestHelper helper) {
        floor(helper, 9);
        ServerPlayer p = player(helper, 3, 3);
        BlackDog it = put(helper, QuietBeasts.BLACK_DOG.get(), 0, 0);
        var cow = put(helper, net.minecraft.world.entity.EntityTypes.COW, 3, 0);
        var villager = put(helper, net.minecraft.world.entity.EntityTypes.VILLAGER, -7, -7);
        it.tame(p);
        var level = helper.getLevel();
        check(helper, it.may(level, cow) && !it.may(level, p) && !it.may(level, villager), "a cow, but no player or villager");
        cow.setCustomName(Component.literal("Rib"));
        check(helper, it.may(level, cow), "a named one, if it can take it");
        cow.setHealth(3);
        check(helper, !it.may(level, cow), "not if it can't");
        cow.setCustomName(null);
        check(helper, it.may(level, cow), "nobody's");
        cow.setHealth(cow.getMaxHealth());
        it.bored();
        helper.succeedWhen(() -> {
            check(helper, cow.getHealth() < cow.getMaxHealth(), "it should have bitten the cow by now");
            check(helper, cow.getLastHurtByMob() == null, "and the cow shouldn't know who did it");
            p.discard();
        });
    }

    private static void comesAfter(GameTestHelper helper) {
        floor(helper, 14);
        ServerPlayer p = player(helper, 0, 0);
        BlackDog it = put(helper, QuietBeasts.BLACK_DOG.get(), 2, 0);
        it.tame(p);
        it.setCustomName(Component.literal("Shuck"));
        it.discard();
        helper.succeedWhen(() -> {
            p.setOnGround(true);
            for (int k = 0; k < 40; k++) {
                p.tickCount++;
                BlackDog.follows(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
            }
            var there = helper.getLevel().getEntitiesOfClass(BlackDog.class, p.getBoundingBox().inflate(20), d -> d.getOwner() == p);
            check(helper, there.size() == 1 && there.getFirst().hasCustomName(), "it should be back, once, with its name: " + there.size());
            p.discard();
        });
    }

    private static void bucket(GameTestHelper helper) {
        floor(helper, 3);
        var it = put(helper, QuietBeasts.PALE_FISH.get(), 0, 0);
        ServerPlayer p = player(helper, 1, 0);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        it.mobInteract(p, InteractionHand.MAIN_HAND);
        ItemStack held = p.getMainHandItem();
        check(helper, it.isRemoved() && held.is(AbyssBlocks.PALE_FISH_BUCKET.get()), "it should be in the bucket: " + held);
        check(helper, QuietBeasts.fishedOut(helper.getLevel(), p.position()), "and no more should come for a while");
        BlockPos at = helper.absolutePos(new BlockPos(0, 2, 0));
        AbyssBlocks.PALE_FISH_BUCKET.get().checkExtraContent(p, helper.getLevel(), held, at);
        var out = helper.getLevel().getEntitiesOfClass(QuietBeasts.PaleFish.class, new net.minecraft.world.phys.AABB(at).inflate(2));
        check(helper, out.size() == 1 && out.getFirst().fromBucket() && !out.getFirst().removeWhenFarAway(10000), "and out again, to stay");
        out.getFirst().discard();
        p.discard();
        helper.succeed();
    }

    private static void dog(GameTestHelper helper) {
        floor(helper, 9);
        ServerPlayer p = player(helper, 5.5, 0.5);
        var it = put(helper, QuietBeasts.BLACK_DOG.get(), -6, 0);
        helper.succeedWhen(() -> {
            check(helper, it.distanceTo(p) < 4 && it.act() == BlackDog.SIT, "it should be sitting by them: " + it.distanceTo(p) + ", " + it.act());
            check(helper, BlackDog.with(p), "it's with them");
            p.discard();
        });
    }

    private static void fish(GameTestHelper helper) {
        floor(helper, 3);
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = 1; y < 4; y++) helper.setBlock(new BlockPos(x, y, z), Math.max(Math.abs(x), Math.abs(z)) == 3 ? Blocks.STONE : Blocks.WATER);
        var it = helper.spawn(QuietBeasts.PALE_FISH.get(), new BlockPos(0, 2, 0));
        it.setPersistenceRequired();
        helper.runAfterDelay(120, () -> {
            check(helper, it.isAlive() && it.act() != QuietBeasts.PaleFish.FLOP && it.getHealth() == it.getMaxHealth(), "it should be swimming: " + it.act());
            ServerPlayer p = player(helper, 0, 0);
            it.mobInteract(p, InteractionHand.MAIN_HAND);
            check(helper, it.isRemoved() && p.getInventory().contains(new ItemStack(AbyssBlocks.PALE_FISH.get())), "it should be in their hand");
            check(helper, QuietBeasts.fishedOut(helper.getLevel(), p.position()), "and no more should come for a while");
            p.discard();
            helper.succeed();
        });
    }

    private static final int POOL = 7;

    private static void fishedOut(GameTestHelper helper) {
        floor(helper, POOL);
        for (int x = -POOL; x <= POOL; x++) for (int z = -POOL; z <= POOL; z++) for (int y = 1; y < 5; y++)
            helper.setBlock(new BlockPos(x, y, z), Math.max(Math.abs(x), Math.abs(z)) == POOL ? Blocks.STONE : Blocks.WATER);
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, 0, 0);
        // Over the pool, for none come within ten blocks.
        p.snapTo(helper.absoluteVec(new Vec3(0.5, 16, 0.5)));
        check(helper, school(level, p) > 0, "a school should come to begin with");
        long now = level.getGameTime();
        QuietBeasts.fished(p, now);
        check(helper, school(level, p) == 0, "none should come after one is killed");
        check(helper, !QuietBeasts.fishedOut(level, p.position().add(200, 0, 0)), "far off, they still should");
        ServerPlayer other = player(helper, 2, 2);
        other.snapTo(p.position().add(2, 0, 0));
        check(helper, school(level, other) == 0, "nor should somebody beside them bring any");
        QuietBeasts.fished(p, now - QuietBeasts.FISHED_OUT);
        check(helper, school(level, p) > 0, "five minutes on, they should come again");
        other.discard();
        p.discard();
        helper.succeed();
    }

    /** How many come, of a great many chances. They're taken away again. */
    private static int school(ServerLevel level, ServerPlayer p) {
        var round = new net.minecraft.world.phys.AABB(p.position(), p.position()).inflate(64);
        var before = level.getEntitiesOfClass(QuietBeasts.PaleFish.class, round);
        for (int k = 0; k < 3000; k++) {
            QuietBeasts.fish(level, p, level.getRandom());
            var now = level.getEntitiesOfClass(QuietBeasts.PaleFish.class, round);
            now.removeAll(before);
            if (now.isEmpty()) continue;
            now.forEach(net.minecraft.world.entity.Entity::discard);
            return now.size();
        }
        return 0;
    }

    private static void membrane(GameTestHelper helper) {
        floor(helper, 3);
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, 0, 0);
        var trap = put(helper, QuietBeasts.PALE_FISH.get(), 2, 0);
        trap.hurtServer(level, level.damageSources().generic(), 100);
        check(helper, !trap.isAlive() && membranes(helper) == 0, "a trap should get no membrane");
        check(helper, !QuietBeasts.fishedOut(level, p.position()), "and nobody has killed one");
        var mine = put(helper, QuietBeasts.PALE_FISH.get(), -2, 0);
        mine.hurtServer(level, level.damageSources().playerAttack(p), 100);
        check(helper, !mine.isAlive() && membranes(helper) == 1, "a player should get one: " + membranes(helper));
        check(helper, QuietBeasts.fishedOut(level, p.position()), "and the water should know");
        p.discard();
        helper.succeed();
    }

    private static int membranes(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(helper.absolutePos(new BlockPos(0, 1, 0))).inflate(4), e -> e.getItem().is(Items.PHANTOM_MEMBRANE)).stream().mapToInt(e -> e.getItem().getCount()).sum();
    }

    private static void lastCup(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (String id : java.util.List.of("chests/binah_last_cup", "chests/binah_last_cup_alone")) {
            var table = level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, darktorch.DarkTorchMod.id(id)));
            var got = table.getRandomItems(new net.minecraft.world.level.storage.loot.LootParams.Builder(level).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, helper.absoluteVec(Vec3.ZERO)).create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST));
            for (var what : java.util.List.of(Items.GLASS_BOTTLE, Items.PUFFERFISH, Items.SPIDER_EYE)) check(helper, got.stream().anyMatch(i -> i.is(what)), id + " has no " + what + ": " + got);
        }
        helper.succeed();
    }

    private static void deer(GameTestHelper helper) {
        floor(helper, 12);
        var a = put(helper, QuietBeasts.GOLDEN_DEER.get(), 0, 0);
        var b = put(helper, QuietBeasts.GOLDEN_DEER.get(), 8, 8);
        helper.runAfterDelay(10, () -> a.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1));
        boolean[] off = new boolean[2];
        helper.succeedWhen(() -> {
            off[0] |= a.act() == QuietBeasts.Deer.BOUND;
            off[1] |= b.act() == QuietBeasts.Deer.BOUND;
            check(helper, off[0] && off[1], "both should be off: " + a.act() + ", " + b.act());
        });
    }

    private static void peacock(GameTestHelper helper) {
        floor(helper, 10);
        var it = put(helper, QuietBeasts.PEACOCK.get(), 0, 0);
        var m = helper.spawn(darktorch.abyss.mob.TiferetMobs.MALACH.get(), new BlockPos(7, 1, 0));
        helper.runAfterDelay(20, () -> {
            check(helper, it.act() != QuietBeasts.Peacock.CRY, "it isn't stirring yet");
            m.wake();
        });
        helper.succeedWhen(() -> {
            check(helper, it.act() == QuietBeasts.Peacock.CRY || it.act() == QuietBeasts.Peacock.FLEE, "it should have cried out: " + it.act());
            m.discard();
        });
    }

    private static void crow(GameTestHelper helper) {
        // It goes round 8 out from where it began, and where nothing's running it would stop in the air.
        floor(helper, 16);
        for (int y = 1; y < 4; y++) helper.setBlock(new BlockPos(0, y, 0), Blocks.IRON_BARS);
        var it = helper.spawn(QuietBeasts.SWORD_CROW.get(), new BlockPos(3, 5, 0));
        it.setPersistenceRequired();
        helper.succeedWhen(() -> check(helper, it.act() < QuietBeasts.SwordCrow.LIFT && it.tickCount > 60, "it should have come down somewhere: " + it.act()));
    }

    private static void flock(GameTestHelper helper) {
        floor(helper, 12);
        var a = put(helper, QuietBeasts.MILL_SHEEP.get(), 0, 0);
        var b = put(helper, QuietBeasts.MILL_SHEEP.get(), 4, 2);
        helper.runAfterDelay(5, () -> {
            a.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1);
            check(helper, a.act() == QuietBeasts.MillSheep.BOLT && b.act() == QuietBeasts.MillSheep.BOLT, "the whole army should break");
            helper.succeed();
        });
    }

    private static void moondog(GameTestHelper helper) {
        floor(helper, 5);
        var it = put(helper, QuietBeasts.MOON_DOG.get(), 0, 0);
        ServerPlayer p = player(helper, 2, 0);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BONE, 64));
        boolean shy = it.shy();
        for (int k = 0; k < 40; k++) it.mobInteract(p, InteractionHand.MAIN_HAND);
        check(helper, it.isTame() == shy, shy ? "at the new Moon a bone should win it" : "it shouldn't be won under this Moon");
        p.discard();
        it.discard();
        helper.succeed();
    }

    private static void swap(GameTestHelper helper) {
        floor(helper, 5);
        // Out of sight of the players in the tests next door.
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) for (int y = 1; y < 5; y++) if (y == 4 || Math.max(Math.abs(x), Math.abs(z)) == 5) helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
        BlockPos a = new BlockPos(2, 0, 0), b = new BlockPos(-2, 0, 1);
        helper.setBlock(a, AbyssBlocks.MOONSTONE.get());
        helper.setBlock(b, AbyssBlocks.SHADOWSTONE.get());
        var it = put(helper, QuietBeasts.ENCHANTER.get(), 0, 3);
        it.swaps(helper.absolutePos(a), helper.absolutePos(b));
        helper.succeedWhen(() -> check(helper, helper.getBlockState(a).is(AbyssBlocks.SHADOWSTONE.get()) && helper.getBlockState(b).is(AbyssBlocks.MOONSTONE.get()), "they should have changed places"));
    }

    private static void moth(GameTestHelper helper) {
        floor(helper, 7);
        ServerPlayer p = player(helper, 0.5, 0.5);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH, 5));
        for (int k = 0; k < 4; k++) helper.spawn(QuietBeasts.DROWNED_MOTH.get(), new BlockPos(3, 2, k - 2)).setPersistenceRequired();
        helper.succeedWhen(() -> {
            check(helper, p.getMainHandItem().getCount() == 4 && p.getCooldowns().isOnCooldown(p.getMainHandItem()), "they should have put it out");
            p.discard();
        });
    }

    /** The hare's kick lands on its eighth tick; its ivory double's is felt ten later. */
    private static void ivory(GameTestHelper helper) {
        floor(helper, 7);
        ServerPlayer p = player(helper, 0.5, 0.5);
        var hare = helper.spawn(darktorch.abyss.mob.YesodMobs.IVORY_HARE.get(), new BlockPos(2, 1, 0));
        hare.setPersistenceRequired();
        int[] ran = {0};
        helper.onEachTick(() -> {
            if (p.isRemoved() || p.getHealth() < p.getMaxHealth()) return;
            boolean kicks = hare.goalSelector.getAvailableGoals().stream().anyMatch(g -> g.isRunning() && g.getGoal().getClass().getSimpleName().equals("Strike"));
            ran[0] = kicks ? ran[0] + 1 : 0;
        });
        helper.succeedWhen(() -> {
            check(helper, p.getHealth() < p.getMaxHealth(), "it should have kicked by now");
            check(helper, ran[0] >= 15, "it should have been felt late, not after " + ran[0]);
            p.discard();
        });
    }

    private static void filer(GameTestHelper helper) {
        floor(helper, 7);
        ServerPlayer p = player(helper, 0.5, 0.5);
        p.getInventory().setItem(20, new ItemStack(Items.GOLD_INGOT, 7));
        // Nowhere to run to.
        for (int k = -7; k <= 7; k++) for (int y = 1; y < 4; y++) for (BlockPos b : new BlockPos[] {new BlockPos(k, y, -7), new BlockPos(k, y, 7), new BlockPos(-7, y, k), new BlockPos(7, y, k)}) helper.setBlock(b, Blocks.STONE);
        var box = new BlockPos(3, 1, 3);
        helper.setBlock(box, Blocks.CHEST);
        var f = helper.spawn(ArchiveMobs.FILER.get(), new BlockPos(1, 1, 0));
        f.setPersistenceRequired();
        f.clings(p, ArchiveMobs.Filer.HOLDS - 20);
        helper.succeedWhen(() -> {
            check(helper, p.getInventory().getItem(20).isEmpty(), "it should have taken the gold");
            var chest = (net.minecraft.world.level.block.entity.ChestBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(box));
            check(helper, chest.hasAnyMatching(i -> i.is(Items.GOLD_INGOT) && i.getCount() == 7), "all seven should be in the chest, act " + f.act());
            check(helper, p.getInventory().hasAnyMatching(i -> i.is(Items.PAPER)), "there should be a slip");
            p.discard();
        });
    }

    private static void shaken(GameTestHelper helper) {
        floor(helper, 7);
        ServerPlayer p = player(helper, 0.5, 0.5);
        p.getInventory().setItem(20, new ItemStack(Items.GOLD_INGOT, 7));
        var f = helper.spawn(ArchiveMobs.FILER.get(), new BlockPos(1, 1, 0));
        f.setPersistenceRequired();
        f.clings(p, 0);
        helper.runAfterDelay(20, () -> {
            check(helper, f.act() == ArchiveMobs.Filer.CLING && f.distanceTo(p) < 1, "it should be on their leg");
            f.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(p), 1);
            check(helper, f.act() != ArchiveMobs.Filer.CLING, "a blow should have it off");
            check(helper, p.getInventory().getItem(20).getCount() == 7, "and it should have nothing");
            p.discard();
            helper.succeed();
        });
    }

    private static void breaks(GameTestHelper helper, ServerPlayer p, int x, int z) {
        helper.getLevel().gameEvent(p, net.minecraft.world.level.gameevent.GameEvent.BLOCK_DESTROY, helper.absolutePos(new BlockPos(x, 1, z)));
    }

    private static void shelver(GameTestHelper helper) {
        floor(helper, 7);
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) helper.setBlock(new BlockPos(x, 5, z), Blocks.AIR);
        ServerPlayer p = player(helper, 0.5, 5.5);
        var s = helper.spawn(ArchiveMobs.SHELVER.get(), new BlockPos(0, 1, -3));
        s.setPersistenceRequired();
        helper.runAfterDelay(5, () -> breaks(helper, p, 0, 4));
        helper.runAfterDelay(15, () -> {
            check(helper, s.getTarget() == null && !s.bare(), "one noise shouldn't have it put its books down");
            breaks(helper, p, 0, 4);
        });
        helper.runAfterDelay(25, () -> breaks(helper, p, 0, 4));
        helper.runAfterDelay(60, () -> {
            check(helper, s.getTarget() == p && s.bare(), "three should, act " + s.act());
            float was = s.getHealth();
            var by = helper.getLevel().damageSources().playerAttack(p);
            // From behind it, at its back.
            Vec3 way = Vec3.directionFromRotation(0, s.yBodyRot);
            aim(p, s.position().add(way.scale(-2.6)), s.position().add(0, 1.4, 0));
            s.hurtServer(helper.getLevel(), by, 20);
            check(helper, s.isAlive() && was - s.getHealth() < 3, "its body should hardly mind: " + (was - s.getHealth()));
            s.setInvulnerableTime(0);
            aim(p, s.position().add(way.scale(2.6)), s.letter());
            s.hurtServer(helper.getLevel(), by, 1);
            check(helper, !s.isAlive(), "without its first letter it should be dead");
            p.discard();
            helper.succeed();
        });
    }

    private static void aim(ServerPlayer p, Vec3 from, Vec3 at) {
        Vec3 to = at.subtract(from.add(0, p.getEyeHeight(), 0));
        float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z)), pitch = (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()));
        p.snapTo(from.x, from.y, from.z, yaw, pitch);
        p.setYHeadRot(yaw);
    }

    private static void ear(GameTestHelper helper) {
        floor(helper, 12);
        ServerPlayer p = player(helper, 0.5, 0.5);
        var ear = ArchiveMobs.WallEar.put(helper.getLevel(), helper.absolutePos(new BlockPos(5, 2, 0)), net.minecraft.core.Direction.WEST);
        // Too far off to have heard it for itself.
        var f = helper.spawn(ArchiveMobs.FILER.get(), new BlockPos(-11, 1, -11));
        f.setPersistenceRequired();
        ear.setPersistenceRequired();
        BlockPos loud = helper.absolutePos(new BlockPos(9, 1, 9));
        helper.runAfterDelay(20, () -> helper.getLevel().gameEvent(p, net.minecraft.world.level.gameevent.GameEvent.BLOCK_DESTROY, loud));
        helper.runAfterDelay(19, () -> check(helper, ear.act() != ArchiveMobs.WallEar.HEARD && f.act() == ArchiveMobs.Filer.SLEEP, "nothing's happened yet: " + ear.act() + ", " + f.act()));
        boolean[] heard = new boolean[1];
        helper.succeedWhen(() -> {
            heard[0] |= ear.act() == ArchiveMobs.WallEar.HEARD;
            check(helper, heard[0], "it should have heard that");
            check(helper, f.act() != ArchiveMobs.Filer.SLEEP, "and the filer should be up");
            ear.discard();
            p.discard();
        });
    }

    private static void bookworm(GameTestHelper helper) {
        floor(helper, 5);
        for (int z = -5; z <= 5; z++) helper.setBlock(new BlockPos(2, 1, z), Blocks.BOOKSHELF);
        ServerPlayer p = player(helper, -4.5, 0.5);
        var w = helper.spawn(ArchiveMobs.BOOKWORM.get(), new BlockPos(0, 1, 0));
        w.setPersistenceRequired();
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.PAPER, 2));
        w.mobInteract(p, InteractionHand.MAIN_HAND);
        helper.succeedWhen(() -> {
            int left = 0;
            for (int z = -5; z <= 5; z++) if (helper.getBlockState(new BlockPos(2, 1, z)).is(Blocks.BOOKSHELF)) left++;
            check(helper, left < 11, "it should have eaten one by now, act " + w.act());
            check(helper, p.getMainHandItem().getCount() == 1, "and one sheet of paper first");
            p.discard();
        });
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static void floor(GameTestHelper helper, int r) {
        // Its edges can lie in chunks the test itself doesn't keep ticking.
        BlockPos low = helper.absolutePos(new BlockPos(-r, 0, -r)), high = helper.absolutePos(new BlockPos(r, 0, r));
        DarkTorchGameTests.awake(helper.getLevel(), low, high);
        // A test that ends next door lets go of the ones they share.
        helper.onEachTick(() -> {
            for (int x = Math.min(low.getX(), high.getX()) >> 4; x <= Math.max(low.getX(), high.getX()) >> 4; x++)
                for (int z = Math.min(low.getZ(), high.getZ()) >> 4; z <= Math.max(low.getZ(), high.getZ()) >> 4; z++) helper.getLevel().setChunkForced(x, z, true);
        });
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            for (int y = 1; y < 5; y++) helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
        }
    }

    private static BlockPos torch(GameTestHelper helper, int x, int z) {
        BlockPos at = new BlockPos(x, 1, z);
        helper.setBlock(at, Blocks.TORCH);
        Malkuth.light(helper.getLevel(), helper.absolutePos(at), 100000);
        return at;
    }

    private static void snuffer(GameTestHelper helper) {
        floor(helper, 7);
        BlockPos near = torch(helper, 6, 0);
        helper.setBlock(new BlockPos(-5, 1, 2), Blocks.LANTERN);
        MalkuthMobs.Snuffer s = helper.spawn(MalkuthMobs.SNUFFER.get(), new BlockPos(0, 1, 0));
        s.ignite();
        helper.succeedWhen(() -> {
            check(helper, s.isRemoved(), "it should have gone");
            check(helper, helper.getBlockState(near).is(AbyssBlocks.SPENT_TORCH.get()), "the torch should be out");
            check(helper, helper.getBlockState(new BlockPos(-5, 1, 2)).isAir(), "the lantern should have dropped");
            check(helper, helper.getBlockState(new BlockPos(0, 0, 0)).is(Blocks.STONE), "it shouldn't have broken the ground");
        });
    }

    private static void pitch(GameTestHelper helper) {
        floor(helper, 5);
        MalkuthMobs.PitchCreeper s = helper.spawn(MalkuthMobs.PITCH_CREEPER.get(), new BlockPos(0, 1, 0));
        s.ignite();
        helper.succeedWhen(() -> {
            int n = 0;
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (helper.getBlockState(new BlockPos(x, 1, z)).is(AbyssBlocks.SPILT_PITCH.get())) n++;
            check(helper, n > 12, "only " + n + " of pitch");
        });
    }

    private static void eater(GameTestHelper helper) {
        floor(helper, 7);
        BlockPos at = torch(helper, 6, 1);
        MalkuthMobs.TorchEater s = helper.spawn(MalkuthMobs.TORCH_EATER.get(), new BlockPos(-5, 1, 0));
        helper.succeedWhen(() -> {
            check(helper, helper.getBlockState(at).isAir(), "the torch is still there");
            check(helper, s.eaten() == 1, "it should have it inside it");
        });
    }

    private static void archer(GameTestHelper helper) {
        floor(helper, 7);
        BlockPos at = torch(helper, 6, 0);
        MalkuthMobs.BlindArcher s = helper.spawn(MalkuthMobs.BLIND_ARCHER.get(), new BlockPos(-6, 1, 0));
        s.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOW));
        helper.succeedWhen(() -> check(helper, helper.getBlockState(at).is(AbyssBlocks.SPENT_TORCH.get()), "the torch still burns"));
    }

    private static boolean lit(GameTestHelper helper) {
        for (BlockPos p : BlockPos.betweenClosed(-4, 1, -4, 4, 4, 4)) if (helper.getBlockState(p).is(AbyssBlocks.PASSING_LIGHT.get())) return true;
        return false;
    }

    private static void bearer(GameTestHelper helper) {
        floor(helper, 4);
        MalkuthMobs.LampBearer s = helper.spawn(MalkuthMobs.LAMP_BEARER.get(), new BlockPos(0, 1, 0));
        s.setNoAi(true);
        helper.runAfterDelay(30, () -> {
            check(helper, lit(helper), "there should be a light by its face");
            s.discard();
            helper.succeedWhen(() -> check(helper, !lit(helper), "the light should have gone with it"));
        });
    }

    private static void walker(GameTestHelper helper) {
        floor(helper, 6);
        MalkuthMobs.DarkWalker s = helper.spawn(MalkuthMobs.DARK_WALKER.get(), new BlockPos(0, 1, 0));
        helper.runAfterDelay(5, () -> {
            check(helper, !s.caught(), "nothing's shining on it");
            helper.getLevel().setBlock(helper.absolutePos(new BlockPos(3, 1, 0)), Blocks.LANTERN.defaultBlockState(), Block.UPDATE_ALL);
            helper.succeedWhen(() -> check(helper, s.caught(), "the light should have caught it"));
        });
    }

    private static ServerPlayer player(GameTestHelper helper, double x, double z) {
        ServerLevel level = helper.getLevel();
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-mock-player"), false);
        // The helper's own mock player is always in creative, and nothing here minds those.
        ServerPlayer p = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, p, cookie);
        p.connection.markClientLoaded();
        p.setGameMode(GameType.SURVIVAL);
        p.getAbilities().instabuild = false;
        p.getAbilities().invulnerable = false;
        p.snapTo(helper.absoluteVec(new Vec3(x, 1, z)));
        p.getInventory().clearContent();
        return p;
    }

    private static void flees(GameTestHelper helper) {
        floor(helper, 7);
        Unicorn u = helper.spawn(ChesedBeasts.UNICORN.get(), new BlockPos(0, 1, 0));
        ServerPlayer p = player(helper, 5.5, 0.5);
        helper.runAfterDelay(30, () -> {
            check(helper, u.does() == Unicorn.Does.GRAZES, "empty hands shouldn't trouble it");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        });
        helper.runAfterDelay(50, () -> check(helper, u.does() == Unicorn.Does.STAMPS, "it should be stamping, not " + u.does()));
        helper.runAfterDelay(125, () -> {
            check(helper, u.isRemoved() || u.does() == Unicorn.Does.GALLOPS && u.distanceTo(p) > 10, "it should be off, not " + u.does() + " at " + u.distanceTo(p));
            u.discard();
            p.discard();
            helper.succeed();
        });
    }

    private static void fed(GameTestHelper helper) {
        floor(helper, 4);
        Unicorn u = helper.spawn(ChesedBeasts.UNICORN.get(), new BlockPos(0, 1, 0));
        ServerPlayer p = player(helper, 2.5, 0.5);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.BLUE_LOTUS.get(), 5));
        for (int k = 0; k < 5; k++) {
            boolean last = k == 4;
            helper.runAfterDelay(5 + k * 80, () -> {
                u.mobInteract(p, InteractionHand.MAIN_HAND);
                check(helper, u.does() == Unicorn.Does.BOWS, "it should bow for a lotus");
                check(helper, u.tame() == last, "five lotuses should win it, not more or fewer");
            });
        }
        helper.runAfterDelay(330, () -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        });
        helper.runAfterDelay(430, () -> {
            check(helper, u.does() == Unicorn.Does.GRAZES, "a won one shouldn't mind a sword");
            u.discard();
            p.discard();
            helper.succeed();
        });
    }

    /** By anything that isn't a player: for what it does about those, see the fight tests. */
    private static void gored(GameTestHelper helper) {
        floor(helper, 7);
        Unicorn u = helper.spawn(ChesedBeasts.UNICORN.get(), new BlockPos(-5, 1, 0));
        var by = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.HUSK, new BlockPos(5, 1, 0));
        by.addEffect(new MobEffectInstance(MobEffects.SPEED, 2000));
        helper.runAfterDelay(5, () -> u.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(by), 2));
        helper.succeedWhen(() -> {
            check(helper, by.getHealth() < 14, "it hasn't gored them; " + u.does() + " at " + u.distanceTo(by));
            check(helper, !by.hasEffect(MobEffects.SPEED), "the horn should have taken the speed");
            u.discard();
            by.discard();
        });
    }

    private static void frozen(GameTestHelper helper) {
        floor(helper, 4);
        var it = helper.spawn(UpperMobs.FROZEN.get(), new BlockPos(0, 1, 0));
        double slow = it.getAttributeValue(Attributes.MOVEMENT_SPEED);
        check(helper, it.iced() && slow < 0.1, "it should start in ice and slow: " + slow);
        it.charge();
        double quick = it.getAttributeValue(Attributes.MOVEMENT_SPEED);
        check(helper, !it.iced() && it.charged() && quick > slow * 2.5, "lightning should let it out: " + quick);
        helper.succeed();
    }

    private static void reader(GameTestHelper helper) {
        floor(helper, 5);
        ServerPlayer p = player(helper, 2, 0);
        var it = helper.spawn(ChokmahMobs.ZOMBIE.get(), new BlockPos(0, 1, 0));
        it.reads(true);
        helper.runAfterDelay(50, () -> {
            check(helper, it.reads() && it.getTarget() == null, "it shouldn't look up while it reads");
            it.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, !it.reads() && it.getTarget() == p, "it should want its book back");
            check(helper, p.getInventory().contains(s -> s.is(Items.WRITTEN_BOOK)), "the player should have the book");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOOK));
            it.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, it.reads() && it.getTarget() == null && p.getMainHandItem().isEmpty(), "another book should do");
            check(helper, !helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, it.getBoundingBox().inflate(3), e -> e.getItem().is(Items.PAPER)).isEmpty(), "a scrap should fall out");
            helper.getLevel().getServer().getPlayerList().remove(p);
            helper.succeed();
        });
    }

    private static void cat(GameTestHelper helper) {
        floor(helper, 7);
        for (int y = 5; y < 10; y++) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
        Malach m = helper.spawn(TiferetMobs.MALACH.get(), new BlockPos(0, 1, 0));
        m.set(darktorch.abyss.CityPlan.Arms.values()[0], 0, false, -1, 0);
        var cat = helper.spawn(UpperMobs.CAT.get(), new BlockPos(4, 1, 0));
        cat.setPersistenceRequired();
        cat.keen = true;
        boolean[] sat = new boolean[1];
        helper.succeedWhen(() -> {
            boolean up = cat.getY() > m.getY() + 4;
            if (up && cat.isInSittingPose() && !sat[0]) {
                sat[0] = true;
                m.wake();
            }
            check(helper, sat[0], "it never got up there");
            check(helper, !up && !cat.isInSittingPose() && !cat.isNoGravity(), "it should have jumped down");
            m.discard();
        });
    }

    /** None of these may leave Da'at, and of a whisper only its words are kept. */
    private static void whispers(GameTestHelper helper) {
        var commands = helper.getLevel().getServer().getCommands().getDispatcher();
        var by = helper.getLevel().getServer().createCommandSourceStack();
        for (String typed : java.util.List.of("msg @a meet me at the pier", "tell @a[limit=1, sort=nearest] meet me at the pier", "w @a meet me at the pier", "execute as @a run msg @s meet me at the pier")) {
            var s = darktorch.abyss.Hearsay.spoken(commands.parse(typed, by));
            check(helper, s.speaks() && "meet me at the pier".equals(s.whisper()), typed + " gave " + s);
        }
        for (String typed : java.util.List.of("say hello to all of you", "execute as @a run say hello to all of you", "me waves at all of you")) {
            var s = darktorch.abyss.Hearsay.spoken(commands.parse(typed, by));
            check(helper, s.speaks() && s.whisper() == null, typed + " gave " + s);
        }
        check(helper, !darktorch.abyss.Hearsay.spoken(commands.parse("time set day", by)).speaks(), "that says nothing");
        helper.succeed();
    }

    /** Its blow slows you while it's in ice, and not once it's out. */
    private static void chills(GameTestHelper helper) {
        floor(helper, 4);
        ServerPlayer p = player(helper, 2, 0);
        var it = helper.spawn(UpperMobs.FROZEN.get(), new BlockPos(0, 1, 0));
        it.setNoAi(true);
        check(helper, it.doHurtTarget(helper.getLevel(), p) && p.hasEffect(MobEffects.SLOWNESS), "its blow should slow you");
        it.charge();
        ServerPlayer next = player(helper, -2, 0);
        check(helper, it.doHurtTarget(helper.getLevel(), next) && !next.hasEffect(MobEffects.SLOWNESS), "it has no ice left to chill you with");
        helper.getLevel().getServer().getPlayerList().remove(p);
        helper.getLevel().getServer().getPlayerList().remove(next);
        helper.succeed();
    }

    /** A glass box over a floor four blocks each way: bees left to it fly off the plot, onto ground that never ticks. */
    private static void shut(GameTestHelper helper) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(-4, 1, -4), new BlockPos(4, 5, 4))) if (Math.abs(p.getX()) == 4 || Math.abs(p.getZ()) == 4 || p.getY() == 5) helper.setBlock(p, Blocks.GLASS);
    }

    /** It drinks from a flower of Chesed's own, and takes that home to a nest. */
    private static void honey(GameTestHelper helper) {
        floor(helper, 4);
        BlockPos nest = new BlockPos(-2, 2, 0), flower = new BlockPos(2, 1, 0);
        helper.setBlock(nest, Blocks.BEE_NEST);
        helper.setBlock(flower.below(), Blocks.GRASS_BLOCK);
        helper.setBlock(flower, AbyssBlocks.MERCY_BLOSSOM.get());
        check(helper, net.minecraft.world.entity.animal.bee.Bee.attractsBees(helper.getBlockState(flower)) && net.minecraft.world.entity.animal.bee.Bee.attractsBees(AbyssBlocks.BLUE_LOTUS.get().defaultBlockState()), "bees should come to Chesed's flowers");
        // Shut in, and there to stay: a wild one may fly off, or be gone with nobody near.
        shut(helper);
        var it = helper.spawn(UpperMobs.BEE.get(), new BlockPos(0, 2, 0));
        it.setPersistenceRequired();
        boolean[] full = new boolean[1];
        helper.onEachTick(() -> {
            // One that has been in the nest meanwhile, for the night or the rain, comes out as another bee.
            var box = net.minecraft.world.phys.AABB.encapsulatingFullBlocks(helper.absolutePos(new BlockPos(-4, 1, -4)), helper.absolutePos(new BlockPos(4, 5, 4)));
            if (!helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.animal.bee.Bee.class, box, b -> b.hasNectar()).isEmpty()) full[0] = true;
        });
        helper.succeedWhen(() -> {
            check(helper, full[0], "it never drank from the flower: " + helper.relativePos(it.blockPosition()) + it.getRemovalReason() + (helper.getLevel().isBrightOutside() ? " by day" : " by night") + (helper.getLevel().isRaining() ? ", in rain" : ""));
            // The nest makes the honey, two minutes after a bee goes in with nectar.
            var home = (net.minecraft.world.level.block.entity.BeehiveBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(nest));
            check(helper, !home.isEmpty() || helper.getBlockState(nest).getValue(net.minecraft.world.level.block.BeehiveBlock.HONEY_LEVEL) > 0, "it never took it home");
        });
    }

    private static void bees(GameTestHelper helper) {
        floor(helper, 4);
        shut(helper);
        ServerPlayer p = player(helper, 0, 3);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.MERCY_BLOSSOM.get(), 2));
        var dew = helper.spawn(UpperMobs.BEE.get(), new BlockPos(-1, 2, 0));
        var plain = helper.spawn(net.minecraft.world.entity.EntityTypes.BEE, new BlockPos(1, 2, 0));
        dew.mobInteract(p, InteractionHand.MAIN_HAND);
        plain.mobInteract(p, InteractionHand.MAIN_HAND);
        check(helper, dew.isInLove() && plain.isInLove(), "both should eat Chesed's flowers");
        helper.succeedWhen(() -> {
            check(helper, helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.animal.bee.Bee.class, dew.getBoundingBox().inflate(8), b -> b.isBaby()).size() == 1, "there should be a young bee");
            helper.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    private static void bee(GameTestHelper helper) {
        floor(helper, 5);
        ServerPlayer p = player(helper, 2, 0);
        var it = helper.spawn(UpperMobs.BEE.get(), new BlockPos(0, 2, 0));
        it.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(p), 1);
        helper.runAfterDelay(100, () -> {
            check(helper, !it.isAngry() && it.getTarget() == null && p.getHealth() == p.getMaxHealth(), "it should never be angry");
            helper.getLevel().getServer().getPlayerList().remove(p);
            helper.succeed();
        });
    }

    private static void bogged(GameTestHelper helper) {
        floor(helper, 7);
        // It's the arrow that's looked at here, so nothing is left to where it walks or what gets between them.
        ServerPlayer p = player(helper, 1, 0);
        var it = helper.spawn(UpperMobs.BOGGED.get(), new BlockPos(-3, 1, 0));
        it.setNoAi(true);
        it.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        helper.onEachTick(() -> {
            if (it.isAlive() && it.tickCount % 20 == 5 && !p.hasEffect(MobEffects.POISON)) it.performRangedAttack(p, 1);
        });
        helper.succeedWhen(() -> {
            check(helper, p.hasEffect(MobEffects.POISON), "its arrow should poison");
            helper.getLevel().getServer().getPlayerList().remove(p);
        });
    }
}
