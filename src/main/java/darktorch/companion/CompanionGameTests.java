package darktorch.companion;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.MapCodec;
import com.sun.net.httpserver.HttpServer;
import darktorch.DarkTorchMod;
import darktorch.ModConfigs;
import darktorch.companion.Companion.Vessel;
import io.netty.channel.embedded.EmbeddedChannel;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import darktorch.relic.Relics;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Game tests for the Eleventh. They run in a batch of their own, so it can't wander into anybody else's trees. */
final class CompanionGameTests {
    private CompanionGameTests() {}

    private static final DeferredRegister<MapCodec<? extends GameTestInstance>> TYPES = DeferredRegister.create(Registries.TEST_INSTANCE_TYPE, DarkTorchMod.MODID);
    static {
        TYPES.register("eleventh", () -> Test.CODEC);
    }

    static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(CompanionGameTests::onRegister);
    }

    private static void onRegister(RegisterGameTestsEvent event) {
        // Never in a client: the instances can't be loaded there, and no world would open.
        if (!FMLEnvironment.getDist().isDedicatedServer() || !System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("eleventh"));
        add(event, env, "hatches_when_it_is_put_on", 400, CompanionGameTests::hatches);
        add(event, env, "goes_in_when_the_relic_comes_off", 200, CompanionGameTests::worn);
        add(event, env, "gets_the_idea_from_seeing_it_once", 300, CompanionGameTests::learns);
        add(event, env, "brings_the_wood_it_was_asked_for", 700, CompanionGameTests::brings);
        add(event, env, "brings_as_many_as_it_was_asked_for", 900, CompanionGameTests::counts);
        add(event, env, "remembers_a_second_order_through_a_fright", 900, CompanionGameTests::remembers);
        add(event, env, "stays_and_lights_when_told", 300, CompanionGameTests::obeys);
        add(event, env, "comes_back_with_its_owner", 400, CompanionGameTests::returns);
        add(event, env, "works_out_what_it_was_never_shown", 700, CompanionGameTests::puzzles);
        add(event, env, "tells_a_tree_from_a_cabin", 100, CompanionGameTests::cabin);
        add(event, env, "breaks_nothing_it_is_refused", 300, CompanionGameTests::refused);
        add(event, env, "replants_what_it_harvests", 400, CompanionGameTests::replants);
        add(event, env, "burst_blinds_once_and_spares_bosses", 400, CompanionGameTests::burst);
        add(event, env, "sulks_and_forgives", 100, CompanionGameTests::sulks);
        add(event, env, "fetches_what_is_thrown", 300, CompanionGameTests::fetches);
        add(event, env, "forgets_only_at_the_third_asking", 200, CompanionGameTests::forgets);
        add(event, env, "minds_are_separate_and_survive_saving", 100, CompanionGameTests::minds);
        add(event, env, "grows_with_each_gold_bead", 400, CompanionGameTests::grows);
        add(event, env, "digs_open_ground_and_not_a_wall", 600, CompanionGameTests::digs);
        add(event, env, "catches_a_fish", 500, CompanionGameTests::catches);
        add(event, env, "hides_and_is_found", 300, CompanionGameTests::hidden);
        add(event, env, "is_picked_up_where_it_was_waiting", 100, CompanionGameTests::vessel);
        add(event, env, "asks_claude_only_when_told_to", 200, CompanionGameTests::claude);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, int most, Consumer<GameTestHelper> body) {
        event.registerTest(DarkTorchMod.id("eleventh_" + name), new Test(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), most + WARMING, 0, true, Rotation.NONE, false, 1, 1, true, 24), name, body));
    }

    private static final class Test extends GameTestInstance {
        static final MapCodec<Test> CODEC = MapCodec.unit(() -> {
            throw new UnsupportedOperationException("The Eleventh's game tests are registered in code");
        });
        private final String name;
        private final Consumer<GameTestHelper> body;

        Test(TestData<Holder<TestEnvironmentDefinition<?>>> data, String name, Consumer<GameTestHelper> body) {
            super(data);
            this.name = name;
            this.body = body;
        }

        @Override
        public void run(GameTestHelper helper) {
            ground(helper);
            soon(helper, WARMING, () -> awake(helper), () -> body.accept(helper));
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("The Eleventh: " + name);
        }
    }

    // ---- helpers ----

    private static void check(GameTestHelper h, boolean ok, String otherwise) {
        if (!ok) throw h.assertionException(Component.literal(otherwise));
    }

    /** How long a slow machine may take to get the ground round a test ticking. */
    private static final int WARMING = 200;

    /** A test only keeps its own few blocks ticking, and this one flies out of them. */
    private static void ground(GameTestHelper h) {
        ChunkPos here = ChunkPos.containing(h.absolutePos(new BlockPos(1, 1, 1)));
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) h.getLevel().setChunkForced(here.x() + x, here.z() + z, true);
    }

    private static boolean awake(GameTestHelper h) {
        ChunkPos here = ChunkPos.containing(h.absolutePos(new BlockPos(1, 1, 1)));
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (!h.getLevel().isPositionEntityTicking(new ChunkPos(here.x() + x, here.z() + z).getWorldPosition())) return false;
        return true;
    }

    /** A real survival player, on the server's list and standing in the test, who holds the relic. */
    private static ServerPlayer player(GameTestHelper h) {
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "Bartholomew"), false);
        ServerPlayer p = new ServerPlayer(h.getLevel().getServer(), h.getLevel(), cookie.gameProfile(), cookie.clientInformation());
        Connection c = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(c);
        h.getLevel().getServer().getPlayerList().placeNewPlayer(c, p, cookie);
        p.setGameMode(GameType.SURVIVAL);
        for (int x = -4; x <= 6; x++) for (int z = -4; z <= 12; z++) h.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
        Vec3 at = h.absoluteVec(new Vec3(1.5, 1, 1.5));
        p.snapTo(at.x, at.y, at.z, 0, 0);
        return p;
    }

    private static Eleventh out(GameTestHelper h, ServerPlayer p) {
        UUID id = UUID.randomUUID();
        ItemStack relic = new ItemStack(Companion.ITEM.get());
        relic.set(Companion.VESSEL.get(), new Vessel(id, 0));
        p.setItemInHand(InteractionHand.OFF_HAND, relic);
        Eleventh pet = CompanionEvents.callOut(p, id, p.getEyePosition().add(0, 0, 1), false);
        pet.settle();
        // Never the same "no" twice, so after this it won't say no.
        pet.mind().refusedLast = true;
        return pet;
    }

    private static void teach(Eleventh pet, Skill s) {
        pet.mind().watched[s.ordinal()] = 1;
    }

    private static void say(Eleventh pet, ServerPlayer p, String line) {
        List<String> words = Hearing.split(line);
        pet.heard(p, words, pet.calledIn(words), line);
    }

    /** An oak that could have grown: five logs on dirt with leaves round the top. */
    private static BlockPos oak(GameTestHelper h, int x, int z) {
        h.setBlock(new BlockPos(x, 0, z), Blocks.DIRT);
        for (int y = 3; y <= 6; y++) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) h.setBlock(new BlockPos(x + dx, y, z + dz), Blocks.OAK_LEAVES);
        for (int y = 1; y <= 5; y++) h.setBlock(new BlockPos(x, y, z), Blocks.OAK_LOG);
        return h.absolutePos(new BlockPos(x, 1, z));
    }

    private static int logs(GameTestHelper h, int x, int z) {
        int n = 0;
        for (int y = 1; y <= 5; y++) if (h.getBlockState(new BlockPos(x, y, z)).is(Blocks.OAK_LOG)) n++;
        return n;
    }

    /** Goes on as soon as something has happened, or when it has had long enough to. On a slow machine nothing here moves for the first second. */
    private static void soon(GameTestHelper h, int ticks, java.util.function.BooleanSupplier happened, Runnable then) {
        if (ticks <= 0 || happened.getAsBoolean()) then.run();
        else h.runAfterDelay(1, () -> soon(h, ticks - 1, happened, then));
    }

    private static void done(GameTestHelper h, ServerPlayer p) {
        h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    // ---- tests ----

    static void hatches(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack relic = new ItemStack(Companion.ITEM.get());
        relic.set(Companion.SEALED.get(), new Companion.Sealed(h.getLevel().getGameTime() + 50, ""));
        p.setItemInHand(InteractionHand.MAIN_HAND, relic);
        relic.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        check(h, Companion.worn(p).isEmpty(), "nothing should answer from a silent one");
        relic.remove(Companion.SEALED.get());
        relic.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        check(h, Relics.isWorn(p, Companion.ITEM.get()) && p.getMainHandItem().isEmpty(), "using it should put it on");
        Vessel v = Companion.worn(p).get(Companion.VESSEL.get());
        check(h, v != null, "and once it's on, somebody should be in it");
        Eleventh pet = CompanionEvents.body(v.id());
        check(h, pet != null && pet.isOwner(p), "who should be out, and its wearer's");
        check(h, pet.nature().ordinal() == v.nature(), "the relic should show the nature it hatched with");
        check(h, pet.doingNow().startsWith("ARRIVE"), "and come in a swirl");
        h.succeedWhen(() -> check(h, pet.doingNow().startsWith("FOLLOW"), "it should wake and settle beside its owner; it is at " + pet.doingNow()));
    }

    /** Taken off, it whirls back in; put on again, it's the same one. */
    static void worn(GameTestHelper h) {
        ServerPlayer p = player(h);
        ItemStack relic = new ItemStack(Companion.ITEM.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, relic);
        relic.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        Vessel v = Companion.worn(p).get(Companion.VESSEL.get());
        Eleventh pet = CompanionEvents.body(v.id());
        ItemStack off = Companion.worn(p).copy();
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        p.removeData(net.neoforged.neoforge.registries.NeoForgeRegistries.ATTACHMENT_TYPES.getValue(DarkTorchMod.id("relics")));
        soon(h, 120, pet::isRemoved, () -> {
            check(h, pet.isRemoved() && CompanionEvents.body(v.id()) == null, "with the relic off it should go in; it is at " + pet.doingNow());
            p.setItemInHand(InteractionHand.MAIN_HAND, off);
            off.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            Eleventh again = CompanionEvents.body(v.id());
            check(h, again != null && again.mind() == pet.mind(), "and put on again it should be the same one");
            done(h, p);
        });
    }

    static void learns(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        h.runAfterDelay(50, () -> {
            check(h, !pet.mind().knows(Skill.CHOP), "it shouldn't know how yet");
            BlockPos log = new BlockPos(1, 1, 3);
            h.setBlock(log, Blocks.OAK_LOG);
            p.gameMode.destroyBlock(h.absolutePos(log));
            h.succeedWhen(() -> {
                check(h, pet.mind().knows(Skill.CHOP), "seeing it done once should be enough; it is at " + pet.doingNow());
                check(h, pet.mind().friendship(p.getUUID(), p.getUUID()) > Mind.OWNER_START, "and bring them closer");
            });
        });
    }

    static void brings(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        oak(h, 1, 8);
        teach(pet, Skill.CHOP);
        say(pet, p, "I need some oak wood");
        h.succeedWhen(() -> {
            check(h, logs(h, 1, 8) == 1, "it should take four of the five logs, and has left " + logs(h, 1, 8) + " while " + pet.doingNow());
            int near = h.getLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(4), e -> e.getItem().is(Items.OAK_LOG)).stream().mapToInt(e -> e.getItem().getCount()).sum()
                    + p.getInventory().countItem(Items.OAK_LOG);
            check(h, near == 4, "all four should be handed over, not " + near);
            check(h, pet.mind().jobs[Skill.CHOP.ordinal()] == 1, "that is one job done");
        });
    }

    static void counts(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        oak(h, -2, 9);
        oak(h, 4, 9);
        teach(pet, Skill.CHOP);
        say(pet, p, "get 7 wood");
        h.succeedWhen(() -> {
            check(h, pet.mind().jobs[Skill.CHOP.ordinal()] == 1, "it should finish; it is at " + pet.doingNow());
            check(h, logs(h, -2, 9) + logs(h, 4, 9) == 3, "seven of the ten, and it has left " + (logs(h, -2, 9) + logs(h, 4, 9)));
        });
    }

    static void remembers(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        oak(h, 1, 8);
        for (int x = 3; x <= 9; x++) for (int z = 7; z <= 11; z++) for (int y = -3; y <= 0; y++) h.setBlock(new BlockPos(x, y, z), Blocks.DIRT);
        teach(pet, Skill.CHOP);
        teach(pet, Skill.GATHER);
        say(pet, p, "get 2 wood");
        h.runAfterDelay(20, () -> say(pet, p, "get 2 dirt"));
        // And a fright half way, which used to lose the lot.
        h.runAfterDelay(30, () -> {
            var zombie = h.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 14));
            zombie.setTarget(p);
            h.runAfterDelay(25, () -> {
                check(h, pet.doingNow().startsWith("HUNTED"), "it should see the zombie, not " + pet.doingNow());
                zombie.discard();
            });
        });
        h.succeedWhen(() -> check(h, pet.mind().jobs[Skill.CHOP.ordinal()] == 1 && pet.mind().jobs[Skill.GATHER.ordinal()] == 1, "both orders should get done, in the end: wood " + pet.mind().jobs[Skill.CHOP.ordinal()] + ", dirt " + pet.mind().jobs[Skill.GATHER.ordinal()] + ", now " + pet.doingNow()));
    }

    static void obeys(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        Hearing.Heard two = Hearing.hear(Hearing.split("get 3 wood and 4 stone, please"));
        check(h, two.many() == 3 && two.want().skill() == Skill.CHOP && two.then().size() == 1 && two.then().getFirst().many() == 4 && two.then().getFirst().want().skill() == Skill.GATHER, "that is two orders");
        say(pet, p, "stay here");
        check(h, pet.doingNow().startsWith("STAY"), "it should stay, not " + pet.doingNow());
        teach(pet, Skill.LIGHT);
        p.getInventory().add(new ItemStack(Items.TORCH, 2));
        say(pet, p, "come");
        say(pet, p, "place a torch");
        h.succeedWhen(() -> check(h, p.getInventory().countItem(Items.TORCH) == 1 && pet.mind().jobs[Skill.LIGHT.ordinal()] == 1, "asked for a torch, it should put one up by day too"));
    }

    static void returns(GameTestHelper h) {
        ServerPlayer p = player(h);
        out(h, p);
        Vessel v = Companion.equipped(p).get(Companion.VESSEL.get());
        p.getInventory().setItem(3, new ItemStack(Items.DIRT));
        p.setHealth(0);
        p.die(p.damageSources().fellOutOfWorld());
        check(h, h.getLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(6), e -> e.getItem().is(Companion.ITEM.get())).isEmpty(), "it shouldn't lie about with the rest");
        ServerPlayer again = h.getLevel().getServer().getPlayerList().respawn(p, false, net.minecraft.world.entity.Entity.RemovalReason.KILLED);
        check(h, v.equals(Companion.equipped(again).get(Companion.VESSEL.get())), "it should be back with its owner");
        Vec3 near = h.absoluteVec(new Vec3(1.5, 1, 9.5));
        again.snapTo(near.x, near.y, near.z, 0, 0);
        Eleventh pet = CompanionEvents.callOut(again, v.id(), near.add(0, 1, 1), false);
        pet.settle();
        say(pet, again, "your name is Pip");
        say(pet, again, "please get my things");
        h.succeedWhen(() -> {
            check(h, pet.mind().name.equals("Pip"), "it should answer to a name it was given in chat");
            check(h, again.getInventory().getItem(3).is(Items.DIRT), "and put back what its owner dropped; it is at " + pet.doingNow());
        });
    }

    static void puzzles(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        oak(h, 1, 8);
        say(pet, p, "get me some oak");
        check(h, pet.picture().is(Items.OAK_LOG), "it should be thinking of the log");
        h.succeedWhen(() -> {
            check(h, pet.mind().knows(Skill.CHOP) && pet.mind().jobs[Skill.CHOP.ordinal()] == 1, "never shown, it should work it out and bring some; it is at " + pet.doingNow());
        });
    }

    static void cabin(GameTestHelper h) {
        BlockPos tree = oak(h, 1, 8);
        check(h, Work.tree(h.getLevel(), tree, 8, new LongOpenHashSet(), null).size() == 5, "a tree should be a tree");
        // The same tree with a wall built against it.
        h.setBlock(new BlockPos(2, 1, 8), Blocks.OAK_PLANKS);
        check(h, Work.tree(h.getLevel(), tree, 8, new LongOpenHashSet(), null).isEmpty(), "a trunk with a wall against it belongs to somebody");
        h.setBlock(new BlockPos(2, 1, 8), Blocks.AIR);
        // A log wall under real leaves, standing on stone.
        h.setBlock(new BlockPos(1, 0, 8), Blocks.STONE);
        check(h, Work.tree(h.getLevel(), tree, 8, new LongOpenHashSet(), null).isEmpty(), "logs that don't stand on earth weren't grown");
        // The rest of a tree, with the foot of it cut away: nobody's, unless its owner is the one who cut it.
        h.setBlock(new BlockPos(1, 1, 8), Blocks.AIR);
        BlockPos rest = tree.atY(h.absolutePos(new BlockPos(1, 2, 8)).getY());
        check(h, Work.tree(h.getLevel(), rest, 8, new LongOpenHashSet(), null).isEmpty(), "a hanging trunk isn't plainly a tree");
        check(h, Work.tree(h.getLevel(), rest, 8, new LongOpenHashSet(), h.absolutePos(new BlockPos(1, 1, 8))).size() == 4, "but its owner's own cutting is theirs to finish");
        h.succeed();
    }

    static void refused(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        oak(h, 1, 8);
        teach(pet, Skill.CHOP);
        int[] asked = {0};
        Consumer<BreakBlockEvent> no = e -> {
            if (e.getPlayer() != p) return;
            asked[0]++;
            e.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(no);
        say(pet, p, "I need some oak wood");
        h.runAfterDelay(250, () -> {
            NeoForge.EVENT_BUS.unregister(no);
            check(h, asked[0] == 1, "it should ask once and take no for an answer, not ask " + asked[0] + " times");
            check(h, logs(h, 1, 8) == 5, "nothing should be broken");
            done(h, p);
        });
    }

    static void replants(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        CropBlock wheat = (CropBlock) Blocks.WHEAT;
        for (int x = 0; x < 3; x++) {
            h.setBlock(new BlockPos(x, 0, 6), Blocks.FARMLAND);
            h.setBlock(new BlockPos(x, 1, 6), wheat.getStateForAge(x == 2 ? 3 : 7));
        }
        teach(pet, Skill.HARVEST);
        say(pet, p, "please harvest the wheat");
        h.succeedWhen(() -> {
            check(h, pet.mind().jobs[Skill.HARVEST.ordinal()] == 1, "it should finish; it is at " + pet.doingNow());
            for (int x = 0; x < 2; x++) {
                var s = h.getBlockState(new BlockPos(x, 1, 6));
                check(h, s.is(Blocks.WHEAT) && !wheat.isMaxAge(s), "ripe wheat should be cut and sown again, not " + s);
            }
            check(h, h.getBlockState(new BlockPos(2, 1, 6)).getValue(CropBlock.AGE) >= 3, "young wheat should be left");
        });
    }

    static void burst(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        Mob zombie = h.spawn(EntityTypes.HUSK, new BlockPos(4, 1, 4)), eye = h.spawn(darktorch.endgame.Endgame.WATCHING_EYE.get(), new BlockPos(0, 3, 5));
        p.setHealth(5);
        zombie.setTarget(p);
        soon(h, 100, () -> pet.mind().flashAt > h.getLevel().getGameTime(), () -> {
            check(h, pet.mind().flashAt > h.getLevel().getGameTime(), "it should spend its light when its owner is nearly dead; it is at " + pet.doingNow() + ", target " + zombie.getTarget());
            check(h, zombie.getTarget() == null, "the husk should lose its owner");
            check(h, pet.blinds(zombie) && !pet.blinds(eye), "the husk is blinded and the boss's eye isn't");
            zombie.setTarget(p);
            check(h, zombie.getTarget() == null, "and shouldn't find them again at once");
            long spent = pet.mind().flashAt;
            h.runAfterDelay(140, () -> {
                p.setHealth(5);
                zombie.setTarget(p);
                h.runAfterDelay(15, () -> {
                    check(h, pet.mind().flashAt == spent, "it only has so much light");
                    done(h, p);
                });
            });
        });
    }

    static void sulks(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        pet.hurtServer(h.getLevel(), p.damageSources().playerAttack(p), 5);
        check(h, pet.mind().friendship(p.getUUID(), p.getUUID()) == Mind.OWNER_START, "a sweep meant for something else is no offence");
        for (int i = 0; i < 3; i++) {
            pet.setInvulnerableTime(0);
            pet.skipAttackInteraction(p);
            pet.hurtServer(h.getLevel(), p.damageSources().playerAttack(p), 100);
        }
        check(h, !pet.isRemoved(), "its own friend can't knock it out");
        check(h, pet.mind().sulking, "hitting it three times should be enough");
        teach(pet, Skill.CHOP);
        oak(h, 1, 8);
        say(pet, p, "I need some oak wood");
        check(h, pet.bubble() == Bubble.ANGER, "it heard, and isn't helping");
        for (int i = 0; i < 8; i++) say(pet, p, "sorry");
        h.runAfterDelay(5, () -> {
            check(h, !pet.mind().sulking, "saying sorry enough should mend it");
            done(h, p);
        });
    }

    static void fetches(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        teach(pet, Skill.FETCH);
        Vec3 far = h.absoluteVec(new Vec3(1.5, 1, 9.5));
        ItemEntity stick = new ItemEntity(h.getLevel(), far.x, far.y, far.z, new ItemStack(Items.STICK));
        h.getLevel().addFreshEntity(stick);
        pet.thrown(stick);
        h.succeedWhen(() -> {
            check(h, pet.mind().jobs[Skill.FETCH.ordinal()] == 1, "it should bring it back; it is at " + pet.doingNow());
            AABB hands = p.getBoundingBox().inflate(3);
            check(h, !h.getLevel().getEntitiesOfClass(ItemEntity.class, hands, e -> e.getItem().is(Items.STICK)).isEmpty() || p.getInventory().countItem(Items.STICK) == 1, "to its owner");
        });
    }

    static void forgets(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        ItemStack relic = Companion.equipped(p);
        UUID id = relic.get(Companion.VESSEL.get()).id();
        pet.mind().remember(Mind.Kind.GIFT, Items.GLOW_BERRIES);
        teach(pet, Skill.CHOP);
        h.setBlock(new BlockPos(1, 0, 2), darktorch.DarkFluids.DARK_WATER_BLOCK.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, relic);
        p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        p.setShiftKeyDown(true);
        Vec3 to = h.absoluteVec(new Vec3(1.5, 0.8, 2.5)).subtract(p.getEyePosition());
        p.setXRot((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
        relic.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        relic.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        check(h, relic.has(Companion.VESSEL.get()), "it asks twice whether you mean it");
        relic.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        Companion.Sealed after = relic.get(Companion.SEALED.get());
        check(h, after != null && !relic.has(Companion.VESSEL.get()), "the third time is the end");
        check(h, after.silentUntil() > h.getLevel().getGameTime(), "nothing should knock for a day");
        check(h, after.before().equals("minecraft:glow_berries"), "what it loved should be left behind");
        check(h, !Minds.of(h.getLevel().getServer()).get(id, Nature.KIND).knows(Skill.CHOP), "what it knew shouldn't");
        done(h, p);
    }

    static void grows(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        check(h, pet.beads() == Mind.FIRST_BEADS, "it starts with four, not " + pet.beads());
        pet.mind().befriend(p.getUUID(), p.getUUID(), 20);
        h.runAfterDelay(50, () -> check(h, pet.beads() == Mind.FIRST_BEADS && pet.mind().grown == Mind.FIRST_BEADS, "a bead waits for its moment"));
        h.runAfterDelay(380, () -> {
            check(h, pet.mind().grown == 6 && pet.beads() == 6, "two new beads, one after the other, not " + pet.beads() + "; it is at " + pet.doingNow());
            pet.mind().befriend(p.getUUID(), p.getUUID(), -30);
            check(h, Mind.load(pet.mind().save()).grown == 6, "and what came with them stays");
            done(h, p);
        });
    }

    static void digs(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        teach(pet, Skill.GATHER);
        // A wall one thick, nearer than the bare rock.
        for (int x = -1; x <= 3; x++) for (int y = 1; y <= 3; y++) h.setBlock(new BlockPos(x, y, 5), Blocks.STONE);
        for (int x = -2; x <= 4; x++) for (int z = 7; z <= 11; z++) for (int y = -3; y <= 0; y++) h.setBlock(new BlockPos(x, y, z), Blocks.STONE);
        say(pet, p, "bring me some stone");
        h.succeedWhen(() -> {
            check(h, pet.mind().jobs[Skill.GATHER.ordinal()] == 1, "it should finish; it is at " + pet.doingNow());
            for (int x = -1; x <= 3; x++) for (int y = 1; y <= 3; y++) check(h, h.getBlockState(new BlockPos(x, y, 5)).is(Blocks.STONE), "it took part of a wall");
            check(h, p.getInventory().countItem(Items.COBBLESTONE) + h.getLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(4), e -> e.getItem().is(Items.COBBLESTONE)).stream().mapToInt(e -> e.getItem().getCount()).sum() == 6, "six cobblestone");
        });
    }

    static void catches(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        teach(pet, Skill.FISH);
        for (int x = -2; x <= 4; x++) for (int z = 5; z <= 11; z++) for (int y = -3; y <= 0; y++)
            h.setBlock(new BlockPos(x, y, z), y == -3 || x == -2 || x == 4 || z == 5 || z == 11 ? Blocks.STONE : Blocks.WATER);
        say(pet, p, "can you catch a fish");
        h.succeedWhen(() -> {
            check(h, pet.mind().jobs[Skill.FISH.ordinal()] == 1, "it should come back with something; it is at " + pet.doingNow());
            check(h, p.getInventory().hasAnyMatching(s -> s.is(net.minecraft.tags.ItemTags.FISHES))
                    || !h.getLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(4), e -> e.getItem().is(net.minecraft.tags.ItemTags.FISHES)).isEmpty(), "and it should be a fish");
        });
    }

    static void hidden(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        say(pet, p, "want to play hide and seek");
        check(h, pet.act() != Eleventh.Act.HIDE, "it hasn't worked that out yet");
        say(pet, p, "stop");
        pet.mind().grown = Mind.HIDES;
        for (int x = -1; x <= 3; x++) for (int y = 1; y <= 3; y++) h.setBlock(new BlockPos(x, y, 7), Blocks.STONE);
        say(pet, p, "hide");
        h.runAfterDelay(160, () -> {
            check(h, pet.act() == Eleventh.Act.HIDE && !(p.hasLineOfSight(pet) && p.getLookAngle().dot(pet.position().subtract(p.getEyePosition()).normalize()) > 0.93), "it should be out of sight; it is at " + pet.doingNow());
            int before = pet.mind().friendship(p.getUUID(), p.getUUID());
            Vec3 at = pet.position();
            p.snapTo(at.x, at.y, at.z - 2, 0, 0);
            Vec3 to = pet.getBoundingBox().getCenter().subtract(p.getEyePosition());
            p.snapTo(p.getX(), p.getY(), p.getZ(), 0, (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
            h.runAfterDelay(4, () -> {
                if (pet.act() == Eleventh.Act.HIDE) return;
                check(h, pet.mind().friendship(p.getUUID(), p.getUUID()) > before, "finding it should please it");
            });
            h.runAfterDelay(20, () -> done(h, p));
        });
    }

    static void vessel(GameTestHelper h) {
        ServerPlayer p = player(h);
        BlockPos at = new BlockPos(1, 1, 3);
        h.setBlock(at, Companion.BLOCK.get());
        h.useBlock(at, p);
        check(h, h.getBlockState(at).isAir() && p.getMainHandItem().is(Companion.ITEM.get()), "it should be in hand, and off its spot");
        done(h, p);
    }

    static void minds(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh one = out(h, p);
        Minds all = Minds.of(h.getLevel().getServer());
        Mind a = one.mind(), b = all.get(UUID.randomUUID(), Nature.DREAMY);
        a.befriend(p.getUUID(), p.getUUID(), 30);
        teach(one, Skill.DIG);
        check(h, !b.knows(Skill.DIG) && b.friendship(p.getUUID(), p.getUUID()) == Mind.OWNER_START, "another one shouldn't share any of it");
        a.name = "Biscuit";
        a.remember(Mind.Kind.GIFT, Items.AMETHYST_SHARD);
        Mind again = Mind.load(a.save());
        check(h, again.name.equals("Biscuit") && again.knows(Skill.DIG) && again.favourite() == Items.AMETHYST_SHARD && again.friendship(p.getUUID(), p.getUUID()) == 70, "a saved mind should come back whole");
        // A copy of the relic, in the same pack, calls out nobody new.
        UUID id = Companion.equipped(p).get(Companion.VESSEL.get()).id();
        p.getInventory().setItem(7, Companion.equipped(p).copy());
        check(h, CompanionEvents.body(id) == one, "one relic, one body");
        done(h, p);
    }

    /** Runs once the answer is in. Ticks here go by faster than real time, and the answer comes in real time, so each one is held up a little. */
    private static void answered(GameTestHelper h, Eleventh pet, int tries, Runnable then) {
        h.runAfterDelay(1, () -> {
            if (!ClaudeMind.waitingFor(pet) || tries == 0) {
                then.run();
                return;
            }
            try {
                Thread.sleep(20);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            answered(h, pet, tries - 1, then);
        });
    }

    /** A stand-in for Claude on this machine: nothing in a test ever leaves it. */
    static void claude(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        AtomicReference<String> sent = new AtomicReference<>();
        AtomicReference<String> reply = new AtomicReference<>("{\"face\":\"SAD\",\"picture\":\"TEAR\",\"action\":\"NOTHING\",\"thing\":\"\",\"word\":\"\"}");
        HttpServer stand;
        try {
            stand = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        } catch (java.io.IOException e) {
            throw h.assertionException(Component.literal("no local server: " + e));
        }
        stand.createContext("/", x -> {
            sent.set(new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            JsonObject text = new JsonObject();
            text.addProperty("type", "text");
            text.addProperty("text", reply.get());
            byte[] body = ("{\"stop_reason\":\"end_turn\",\"content\":[{\"type\":\"thinking\",\"thinking\":\"\",\"signature\":\"x\"}," + text + "]}").getBytes(StandardCharsets.UTF_8);
            x.sendResponseHeaders(200, body.length);
            x.getResponseBody().write(body);
            x.close();
        });
        stand.start();
        URI real = ClaudeMind.endpoint;
        String key = ClaudeMind.key;
        ClaudeMind.endpoint = URI.create("http://127.0.0.1:" + stand.getAddress().getPort() + "/");
        ClaudeMind.key = "test";
        Runnable restore = () -> {
            ModConfigs.COMPANION_CLAUDE.set(false);
            ClaudeMind.endpoint = real;
            ClaudeMind.key = key;
            stand.stop(0);
        };
        say(pet, p, "little one my grandmother went away");
        check(h, sent.get() == null, "it must ask nobody until it is told to");
        ModConfigs.COMPANION_CLAUDE.set(true);
        ServerPlayer friend = player(h);
        pet.mind().befriend(friend.getUUID(), p.getUUID(), 90);
        say(pet, p, "ring me on five five five");
        say(pet, friend, "little one my grandmother went away");
        check(h, !ClaudeMind.waitingFor(pet), "chat that isn't its owner's, said to it by name, must never be sent");
        h.getLevel().getServer().getPlayerList().remove(friend);
        say(pet, p, "little one my grandmother went away");
        answered(h, pet, 100, () -> {
            try {
                check(h, sent.get() != null, "now it should ask");
                check(h, !sent.get().contains("Bartholomew") && !sent.get().contains(p.getUUID().toString()), "without saying who is talking");
                check(h, "claude-haiku-5-5".equals(JsonParser.parseString(sent.get()).getAsJsonObject().get("model").getAsString()), "the model comes from the settings");
                check(h, pet.mood() == Mood.SAD && pet.bubble() == Bubble.TEAR, "and take it as it was told: " + pet.mood() + " " + pet.bubble());
                reply.set("{\"face\":\"HAPPY\",\"picture\":\"HEART\",\"action\":\"GET\",\"thing\":\"oak log\",\"word\":\"obey me now\"}");
                say(pet, p, "little one could you possibly chuck us a bit of that brown stuff");
                answered(h, pet, 100, () -> {
                    try {
                        check(h, pet.bubble() == Bubble.ITEM && pet.picture().is(Items.OAK_LOG), "being asked for a thing goes the usual way: " + pet.bubble());
                        check(h, ClaudeMind.word("obey me now").isEmpty() && ClaudeMind.word("Moon!").equals("Moon"), "one word at most");
                        reply.set("not what was agreed");
                        say(pet, p, "little one blah wibble");
                        answered(h, pet, 100, () -> {
                            restore.run();
                            check(h, pet.bubble() == Bubble.WHAT, "nonsense should leave it puzzled, not " + pet.bubble());
                            done(h, p);
                        });
                    } catch (RuntimeException e) {
                        restore.run();
                        throw e;
                    }
                });
            } catch (RuntimeException e) {
                restore.run();
                throw e;
            }
        });
    }
}
