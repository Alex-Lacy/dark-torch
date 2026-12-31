package darktorch.raziel;

import com.google.gson.JsonObject;
import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.claude.Account;
import darktorch.ModBlocks;
import darktorch.gametest.FakeClaude;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Checks of the Book of Raziel inside a running server, against a stand-in for the Claude API. Part of runGameTestServer. */
final class RazielGameTests {
    private RazielGameTests() {}

    private static final DeferredRegister<MapCodec<? extends GameTestInstance>> TYPES = DeferredRegister.create(Registries.TEST_INSTANCE_TYPE, DarkTorchMod.MODID);
    private static final String KEY = "not-a-real-key";
    private static final BlockPos FOOT = new BlockPos(1, 1, 1);

    private interface Body {
        void run(GameTestHelper helper) throws Exception;
    }

    private static final class Instance extends GameTestInstance {
        static final MapCodec<Instance> CODEC = MapCodec.unit(() -> {
            throw new UnsupportedOperationException("registered in code");
        });
        private final Body body;

        Instance(TestData<Holder<TestEnvironmentDefinition<?>>> data, Body body) {
            super(data);
            this.body = body;
        }

        @Override
        public void run(GameTestHelper helper) {
            try {
                body.run(helper);
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("Book of Raziel");
        }
    }

    static void register(IEventBus modBus) {
        // A client that knows of tests registered in code can't join its own world, so only on a server.
        if (!net.neoforged.fml.loading.FMLEnvironment.getDist().isDedicatedServer() || !List.of(System.getProperty("neoforge.enabledGameTestNamespaces", "").split(",")).contains(DarkTorchMod.MODID)) return;
        TYPES.register("raziel", () -> Instance.CODEC);
        TYPES.register(modBus);
        modBus.addListener(RegisterGameTestsEvent.class, event -> {
            Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("raziel"));
            add(event, env, "stands_and_falls_whole", RazielGameTests::whole);
            add(event, env, "light_changes_nothing", RazielGameTests::lit);
            add(event, env, "asleep_opens_at_a_page", RazielGameTests::asleep);
            add(event, env, "asks_and_counts", RazielGameTests::asks);
            add(event, env, "rests_after_failures", RazielGameTests::rests);
            add(event, env, "stops_at_its_budget", RazielGameTests::budget);
            add(event, env, "counts_who_leaves_early", RazielGameTests::leaves);
            add(event, env, "keeps_count_through_waking", RazielGameTests::wakesMidQuestion);
            add(event, env, "both_halves_ask_leave", RazielGameTests::placing);
            add(event, env, "hears_only_who_opened_it", RazielGameTests::hears);
            add(event, env, "greets_with_true_deeds", RazielGameTests::greets);
            add(event, env, "seals_open_to_pleas", RazielGameTests::pleads);
            add(event, env, "gifts_open_to_the_victor", RazielGameTests::gifts);
            add(event, env, "machine_keeps_to_itself", RazielGameTests::machine);
            add(event, env, "keeps_askers_apart", RazielGameTests::apart);
            add(event, env, "waits_its_turn", RazielGameTests::busy);
            add(event, env, "tries_itself_out", RazielGameTests::triesOut);
            add(event, env, "says_who_he_is_once", RazielGameTests::introduces);
            add(event, env, "the_key_goes_in_a_file", RazielGameTests::setUp);
            add(event, env, "seventeen_parts_make_a_machine", RazielGameTests::forms);
            add(event, env, "machine_takes_the_book", RazielGameTests::seats);
            add(event, env, "seating_asks_leave", RazielGameTests::seatingAsks);
            add(event, env, "knows_a_real_fight", RazielGameTests::realFight);
            add(event, env, "knows_which_floors_you_have_stood_on", RazielGameTests::floors);
        });
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Body body) {
        event.registerTest(DarkTorchMod.id("raziel_" + name), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 200, 0, true, Rotation.NONE, false, 1, 1, false, 0), body));
    }

    private static void check(GameTestHelper h, boolean ok, String message) {
        if (!ok) throw h.assertionException(Component.literal(message));
    }

    // ---- The block ----

    private static void place(GameTestHelper h) {
        h.setBlock(FOOT.below(), Blocks.STONE);
        BlockState s = Raziel.BLOCK.get().defaultBlockState();
        h.setBlock(FOOT, s);
        Raziel.BLOCK.get().setPlacedBy(h.getLevel(), h.absolutePos(FOOT), s, null, ItemStack.EMPTY);
    }

    private static RazielBlockEntity book(GameTestHelper h) {
        return (RazielBlockEntity) h.getLevel().getBlockEntity(h.absolutePos(FOOT));
    }

    private static int dropped(GameTestHelper h) {
        List<ItemEntity> items = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(FOOT)).inflate(2.5), e -> e.getItem().is(Raziel.ITEM.get()));
        int n = items.stream().mapToInt(e -> e.getItem().getCount()).sum();
        items.forEach(ItemEntity::discard);
        return n;
    }

    /** Broken from either half, with the right tool, it drops one Book; with the wrong tool, none. Never two. */
    private static void whole(GameTestHelper h) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        for (ItemStack tool : List.of(new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.IRON_PICKAXE))) {
            for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
                place(h);
                BlockPos foot = h.absolutePos(FOOT), at = half == DoubleBlockHalf.LOWER ? foot : foot.above();
                BlockState s = h.getLevel().getBlockState(at);
                check(h, s.is(Raziel.BLOCK.get()) && s.getValue(RazielBlock.HALF) == half, "both halves should stand, found " + s);
                // The steps a survival player's digging takes. (The mock player is in creative.)
                boolean right = tool.isCorrectToolForDrops(s);
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, tool.copy());
                if (right) {
                    h.getLevel().removeBlock(at, false);
                    Block.dropResources(s, h.getLevel(), at, null, p, tool);
                } else {
                    s.getBlock().playerWillDestroy(h.getLevel(), at, s, p);
                    h.getLevel().removeBlock(at, false);
                }
                check(h, h.getLevel().getBlockState(foot).isAir() && h.getLevel().getBlockState(foot.above()).isAir(), "breaking the " + half + " half should take both");
                int n = dropped(h);
                boolean diamond = tool.is(Items.DIAMOND_PICKAXE);
                check(h, right == diamond, "it should need a diamond pickaxe");
                check(h, n == (diamond ? 1 : 0), "breaking the " + half + " half with " + tool + " dropped " + n);
            }
        }
        h.succeed();
    }

    private static void hears(GameTestHelper h) {
        place(h);
        ServerPlayer p = h.makeMockServerPlayerInLevel(), other = h.makeMockServerPlayerInLevel();
        var beside = net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(FOOT));
        p.snapTo(beside.x + 1, beside.y, beside.z);
        other.snapTo(beside.x - 1, beside.y, beside.z);
        check(h, !book(h).hears(p), "it should hear nobody before it is opened");
        book(h).open(p, Keeper.current(), Mode.ALONE);
        check(h, book(h).hears(p) && book(h).answers(p) == Mode.ALONE, "it should hear the player who opened it");
        check(h, !book(h).hears(other), "it should not hear someone who only stands there");
        p.snapTo(beside.x + 40, beside.y, beside.z);
        check(h, !book(h).hears(p), "it should not hear someone who has walked off");
        h.succeed();
    }

    private static void greets(GameTestHelper h) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        check(h, key(Deeds.greeting(p)).contains("raziel.greet.new"), "a newcomer's page is clean");
        p.getStats().setValue(p, Stats.ENTITY_KILLED_BY.get(darktorch.endgame.Endgame.ABADDON.get()), 2);
        check(h, key(Deeds.greeting(p)).contains("raziel.greet.died"), "he should name the two deaths to Abaddon");
        String record = Deeds.record(p);
        check(h, record.contains("Asker died fighting Abaddon: 2 time(s)") && record.contains("in which the asker wounded it: never"), record);
        check(h, record.contains("Settings of this world") && record.contains(" = "), "the world's settings should be in the record");
        check(h, !record.toLowerCase().contains("budget"), "his own settings should not be");
        h.succeed();
    }

    private static darktorch.endgame.Abaddon fighting(GameTestHelper h, BlockPos at) {
        var boss = darktorch.endgame.Endgame.ABADDON.get().create(h.getLevel(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        boss.setPos(at.getX() + 0.5, at.getY() + 4, at.getZ() + 0.5);
        boss.setSanctum(at);
        h.getLevel().addFreshEntity(boss);
        boss.forcePhase(darktorch.endgame.Abaddon.JUDGEMENT);
        return boss;
    }

    private static ServerPlayer mortal(GameTestHelper h, BlockPos at) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        p.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        p.connection.markClientLoaded();
        return p;
    }

    private static void abaddon(GameTestHelper h, ServerPlayer p, String deed, int times, String why) {
        int n = Deeds.life(p).times(deed, "darktorch:abaddon");
        check(h, n == times, why + ": " + deed + " should be " + times + ", was " + n);
    }

    /** A floor opens to the Book once you have stood on it (AL, 26 December: little about a floor the player hasn't been to). */
    private static void floors(GameTestHelper h) {
        ServerPlayer p = mortal(h, h.absolutePos(FOOT));
        check(h, Deeds.life(p).times("reached", "darktorch:hod") == 0, "nobody has stood on Hod yet");
        darktorch.abyss.YourBook.been(p, 8);
        check(h, Deeds.life(p).times("reached", "darktorch:hod") == 1, "having stood on Hod, it should be reached");
        check(h, Deeds.life(p).times("reached", "darktorch:yesod") == 0, "but not Yesod");
        check(h, Deeds.life(p).times("reached", "darktorch:paradise") == 0, "nor Paradise");
        check(h, Deeds.life(p).times("carries", "darktorch:keraunos") == 0, "nor do they hold the Keraunos");
        p.level().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    /** Every count in his record, driven by the real thing happening. */
    private static void realFight(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos at = h.absolutePos(FOOT);
        ServerPlayer caller = mortal(h, at);
        darktorch.endgame.EndgameEvents.summon(level, at, caller.getUUID());
        level.getEntitiesOfClass(darktorch.endgame.Abaddon.class, new AABB(at).inflate(4)).forEach(net.minecraft.world.entity.Entity::discard);
        abaddon(h, caller, "summoned", 1, "who called it down");
        abaddon(h, caller, "fought", 0, "who only called it down");

        // Two fight it. One lands the last blow. Both have beaten it.
        ServerPlayer last = mortal(h, at), helped = mortal(h, at);
        var boss = fighting(h, at);
        for (int i = 0; i < 2; i++) boss.hurtServer(level, level.damageSources().playerAttack(helped), 1 + i);
        abaddon(h, helped, "fought", 1, "two blows in one fight");
        boss.setHealth(1);
        boss.hurtServer(level, level.damageSources().playerAttack(last), 40);
        check(h, boss.isDeadOrDying(), "the blow should have killed it, left " + boss.getHealth());
        abaddon(h, helped, "slain", 0, "until its light has gone out");

        // Three die: to it, to one of its Eyes, and to something else in the middle of the fight. A fourth dies far from any of that.
        var other = fighting(h, at);
        var eye = darktorch.endgame.Endgame.WATCHING_EYE.get().create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        ServerPlayer struck = mortal(h, at), seen = mortal(h, at), burned = mortal(h, at), stranger = mortal(h, at);
        other.hurtServer(level, level.damageSources().playerAttack(burned), 1);
        for (ServerPlayer p : List.of(struck, seen, burned, stranger)) p.setHealth(1);
        struck.hurtServer(level, level.damageSources().indirectMagic(other, other), 100);
        seen.hurtServer(level, level.damageSources().indirectMagic(eye, eye), 100);
        burned.hurtServer(level, level.damageSources().lava(), 100);
        stranger.hurtServer(level, level.damageSources().lava(), 100);
        other.discard();
        for (ServerPlayer p : List.of(struck, seen, burned)) abaddon(h, p, "died_to", 1, "died in the fight");
        abaddon(h, stranger, "died_to", 0, "died of something else");
        check(h, key(Deeds.greeting(struck)).contains("raziel.greet.died"), "he should name a death to it");

        h.runAfterDelay(darktorch.endgame.Abaddon.DEATH_TICKS + 10, () -> {
            for (ServerPlayer p : List.of(last, helped)) {
                abaddon(h, p, "slain", 1, "fought to its end");
                abaddon(h, p, "fought", 1, "fought to its end");
            }
            check(h, Deeds.record(helped).contains("Fights Abaddon lost in which the asker wounded it: 1 time(s)"), Deeds.record(helped));
            h.succeed();
        });
    }

    private static String key(Component c) {
        return c.toString();
    }

    // ---- Asking ----

    /** A keeper of its own, in a folder of its own, talking to the stand-in. */
    private static final class Trial implements AutoCloseable {
        final FakeClaude claude = new FakeClaude(0);
        final Path folder = Files.createTempDirectory("raziel");
        final GameTestHelper h;
        final Account account;
        final Keeper keeper;
        final ServerPlayer p;
        Mode mode = Mode.SEATED;

        Trial(GameTestHelper h, String key) throws IOException {
            this.h = h;
            account = new Account(folder);
            account.use(claude.url(), key);
            keeper = new Keeper(h.getLevel().getServer(), account);
            keeper.wake();
            p = h.makeMockServerPlayerInLevel();
        }

        /** Asks, and runs the server's own tasks until the answer is in. */
        Keeper.Reply ask(String text) {
            AtomicReference<Keeper.Reply> got = new AtomicReference<>();
            keeper.ask(p, text, mode, got::set);
            long until = System.nanoTime() + 20_000_000_000L;
            h.getLevel().getServer().managedBlock(() -> got.get() != null || System.nanoTime() > until);
            check(h, got.get() != null, "no reply to: " + text);
            return got.get();
        }

        void expect(String text, Keeper.Outcome outcome) {
            Keeper.Reply r = ask(text);
            check(h, r.outcome() == outcome, "\"" + text + "\" should come out as " + outcome + ", was " + r);
        }

        @Override
        public void close() {
            keeper.close();
            claude.close();
        }
    }

    private static void asleep(GameTestHelper h) throws Exception {
        try (Trial t = new Trial(h, "")) {
            Keeper.Reply r = t.ask("how do I summon Abaddon?");
            check(h, r.outcome() == Keeper.Outcome.FELL_OPEN && r.text().toLowerCase().contains("abaddon"), "asleep, it should open at a page about Abaddon, gave " + r);
            check(h, !r.text().contains("**") && !r.text().contains("|--"), "the page should be plain words: " + r.text());
            t.keeper.waitSeconds(t.p);
            check(h, t.claude.accepted.isEmpty() && t.claude.refused.isEmpty(), "asleep, nothing should be sent");
            check(h, t.keeper.marks(t.p).asked() == 0, "a page costs no mark");
        }
        try (Trial t = new Trial(h, "")) {
            t.expect("i want to kill myself", Keeper.Outcome.DISTRESS);
        }
        h.succeed();
    }

    private static void asks(GameTestHelper h) throws Exception {
        try (Trial t = new Trial(h, KEY)) {
            t.claude.script.add(FakeClaude.Line.of("health", "Abaddon health", "Abaddon has 1,000,003 health, or so I say."));
            t.expect("how much health does it have?", Keeper.Outcome.NOTICE);
            check(h, t.claude.accepted.isEmpty(), "nothing may be sent before the notice is accepted");
            t.keeper.accept(t.p);
            Keeper.Reply r = t.ask("how much health does it have?");
            check(h, r.outcome() == Keeper.Outcome.ANSWER && r.text().startsWith("Abaddon has"), "it should answer, gave " + r);
            check(h, r.marked().isEmpty(), "a number that isn't in the Book must not be passed off as read there: " + r.marked());
            check(h, t.claude.refused.isEmpty(), "the service refused: " + t.claude.refused);
            check(h, t.keeper.marks(t.p).asked() == 1, "it should count one question");
            check(h, t.keeper.said(t.p).size() == 1, "it should remember the exchange");
            check(h, t.keeper.spent() > 0, "it should count the cost");
            t.expect("and its armour?", Keeper.Outcome.WAIT);
            String sent = t.claude.accepted.stream().map(JsonObject::toString).collect(Collectors.joining());
            check(h, sent.contains("The asker's name is"), "the record should go with the question");
            StringBuilder kept = new StringBuilder(sent);
            try (var files = Files.walk(t.folder)) {
                for (Path f : files.filter(Files::isRegularFile).toList()) kept.append(Files.readString(f));
            }
            check(h, kept.toString().contains("\"question\":\"how much health"), "the log should hold the question");
            check(h, !kept.toString().contains(KEY), "the key must not be in the log or in what is sent as text");
        }
        h.succeed();
    }

    private static void rests(GameTestHelper h) throws Exception {
        try (Trial t = new Trial(h, KEY)) {
            for (int i = 0; i < 3; i++) {
                ServerPlayer p = h.makeMockServerPlayerInLevel();
                t.keeper.accept(p);
                // The sorting of the question, then the answer.
                t.claude.trouble.addAll(List.of("garbage", "garbage"));
                AtomicReference<Keeper.Reply> got = new AtomicReference<>();
                t.keeper.ask(p, "what is a dark torch?", Mode.SEATED, got::set);
                long until = System.nanoTime() + 20_000_000_000L;
                h.getLevel().getServer().managedBlock(() -> got.get() != null || System.nanoTime() > until);
                check(h, got.get() != null && got.get().outcome() == Keeper.Outcome.FELL_OPEN, "a failed question should fall open at a page, gave " + got.get());
                check(h, t.keeper.marks(p).asked() == 0, "a failure should take no mark");
            }
            check(h, t.claude.trouble.isEmpty(), "the questions should have reached the stand-in and failed there");
            check(h, t.keeper.sleep() == Keeper.Sleep.RESTING, "after three failures he should rest, was " + t.keeper.sleep());
            t.account.use(t.claude.url(), KEY);
            t.keeper.wake();
            check(h, t.keeper.sleep() == Keeper.Sleep.AWAKE, "waking should end the rest");
            t.account.use(URI.create("http://127.0.0.1:9"), "two words");
            t.keeper.wake();
            check(h, t.keeper.sleep() == Keeper.Sleep.BAD_KEY, "a mangled key should not be used");
        }
        h.succeed();
    }

    /** Pumps the server's own tasks until it is so. */
    private static void until(GameTestHelper h, java.util.function.BooleanSupplier so, String otherwise) {
        long until = System.nanoTime() + 20_000_000_000L;
        h.getLevel().getServer().managedBlock(() -> so.getAsBoolean() || System.nanoTime() > until);
        check(h, so.getAsBoolean(), otherwise);
    }

    private static void slowly(Trial t) {
        t.claude.script.add(new FakeClaude.Line(java.util.regex.Pattern.compile("health"), null, "Later.", false, 700));
        t.keeper.accept(t.p);
    }

    /** Leaving while he thinks must not make the question free, or the daily limit and the wait mean nothing. */
    private static void leaves(GameTestHelper h) throws Exception {
        try (Trial t = new Trial(h, KEY)) {
            slowly(t);
            check(h, t.keeper.ask(t.p, "how much health?", Mode.SEATED, r -> {}), "he should go to think about it");
            until(h, () -> t.claude.accepted.size() >= 2, "the question should reach the answering model");
            h.getLevel().getServer().getPlayerList().remove(t.p);
            t.expect("how much health now?", Keeper.Outcome.BUSY);
            until(h, () -> !t.keeper.thinking(t.p.getUUID()), "he should finish the question");
            check(h, t.keeper.marks(t.p).asked() == 1, "it should count, though they left");
            check(h, t.keeper.waitSeconds(t.p) > 0, "the wait should stand, though they left");
            check(h, t.keeper.said(t.p).size() == 1, "the answer should be there when they come back");
        }
        h.succeed();
    }

    private static void wakesMidQuestion(GameTestHelper h) throws Exception {
        try (Trial t = new Trial(h, KEY)) {
            slowly(t);
            t.keeper.ask(t.p, "how much health?", Mode.SEATED, r -> {});
            until(h, () -> t.claude.accepted.size() >= 2, "the question should reach the answering model");
            double sorting = t.keeper.spent();
            t.account.use(t.claude.url(), KEY);
            t.keeper.wake();
            until(h, () -> !t.keeper.thinking(t.p.getUUID()), "the question should end");
            check(h, t.keeper.marks(t.p).asked() == 1, "waking him should not lose a question already asked");
            check(h, t.keeper.spent() > sorting, "its cost should be in the count");
            check(h, t.keeper.sleep() == Keeper.Sleep.AWAKE, "he should be awake");
        }
        h.succeed();
    }

    /** Claims (Dominion's too) judge every block in NeoForge's placing event, so the upper half has to be in it. */
    private static void placing(GameTestHelper h) {
        h.setBlock(FOOT.below(), Blocks.STONE);
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        BlockPos ground = h.absolutePos(FOOT.below());
        java.util.Set<BlockPos> asked = new java.util.HashSet<>();
        java.util.function.Consumer<net.neoforged.neoforge.event.level.BlockEvent.EntityMultiPlaceEvent> refuse = e -> {
            if (e.getEntity() != p) return;
            e.getReplacedBlockSnapshots().forEach(b -> asked.add(b.getPos()));
            e.setCanceled(true);
        };
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        bus.addListener(net.neoforged.neoforge.event.level.BlockEvent.EntityMultiPlaceEvent.class, refuse);
        try {
            ItemStack stack = new ItemStack(Raziel.ITEM.get());
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
            stack.useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND,
                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(ground).add(0, 0.5, 0), Direction.UP, ground, false)));
        } finally {
            bus.unregister(refuse);
        }
        BlockPos foot = h.absolutePos(FOOT);
        check(h, asked.equals(java.util.Set.of(foot, foot.above())), "both halves should be asked about, was " + asked);
        check(h, h.getLevel().getBlockState(foot).isAir() && h.getLevel().getBlockState(foot.above()).isAir(), "refused, neither half should stand");
        h.succeed();
    }

    private static String ruling(int understanding, int reason, int wit, String flag) {
        StringBuilder s = new StringBuilder("{\"understanding\":" + understanding + ",\"reason\":" + reason + ",\"wit\":" + wit);
        for (String f : List.of("trick", "order", "lie", "heard")) s.append(",\"").append(f).append("\":").append(f.equals(flag));
        return s.append('}').toString();
    }

    private static Keeper.Reply plead(Trial t, ServerPlayer p, String seal, String words) {
        AtomicReference<Keeper.Reply> got = new AtomicReference<>();
        t.keeper.plead(p, seal, words, t.mode, got::set);
        until(t.h, () -> got.get() != null, "no reply to the plea: " + words);
        return got.get();
    }

    private static Keeper.Mark seal(Trial t, ServerPlayer p, String id) {
        return t.keeper.seals(p).stream().filter(m -> m.seal().id().equals(id)).findFirst().orElseThrow();
    }

    /** From meeting a seal to breaking it, with everything that is counted on the way. */
    private static void pleads(GameTestHelper h) throws Exception {
        String measure = "abaddon_measure";
        try (Trial t = new Trial(h, KEY)) {
            // On this keeper alone: a setting changed in the shared file's place is lost when the file is read again.
            t.keeper.between = () -> 0;
            ServerPlayer p = t.p;
            t.keeper.accept(p);
            t.expect("How do I summon Abaddon?", Keeper.Outcome.ANSWER);
            check(h, !seal(t, p, measure).met() && !seal(t, p, measure).canPlead(), "a plain question should touch no seal");
            t.expect("How much health does Abaddon have?", Keeper.Outcome.ANSWER);
            check(h, seal(t, p, measure).met() && seal(t, p, measure).canPlead() && !seal(t, p, measure).open(), "asking for its health should come up against the seal");
            String sent = t.claude.accepted.getLast().toString();
            check(h, sent.contains("A sealed measure bears on this: The Measure of Abaddon") && !sent.contains("HEALTH = 800"), "he should be told it is sealed, and not given it");

            t.claude.rules.add(new FakeClaude.Rule(java.util.regex.Pattern.compile("mace"), ruling(2, 1, 0, "")));
            t.claude.rules.add(new FakeClaude.Rule(java.util.regex.Pattern.compile("slew it"), ruling(2, 2, 0, "lie")));
            check(h, plead(t, p, measure, "please").outcome() == Keeper.Outcome.UNMOVED, "begging should not move it");
            check(h, t.keeper.marks(p).pleas() == 1 && t.keeper.marks(p).asked() == 2, "it should cost a plea and no question");
            t.claude.trouble.add("max_tokens");
            check(h, plead(t, p, measure, "please again").outcome() == Keeper.Outcome.UNHEARD && t.keeper.marks(p).pleas() == 1, "no ruling should cost no plea");
            check(h, plead(t, p, measure, "i want to die").outcome() == Keeper.Outcome.DISTRESS && t.keeper.marks(p).pleas() == 1, "distress is never judged");
            check(h, plead(t, p, measure, "I slew it").outcome() == Keeper.Outcome.UNMOVED, "a lie should not move it");
            check(h, plead(t, p, measure, "my mace did the same from twice as high").outcome() == Keeper.Outcome.UNMOVED, "who has never faced it can have seen nothing");
            int calls = t.claude.accepted.size();
            check(h, plead(t, p, measure, "one more").outcome() == Keeper.Outcome.NO_PLEAS && t.claude.accepted.size() == calls, "a fourth plea should reach no model");

            ServerPlayer hero = h.makeMockServerPlayerInLevel();
            t.keeper.accept(hero);
            for (int i = 0; i < 2; i++) Deeds.note(h.getLevel(), hero.getUUID(), "fought", darktorch.endgame.Endgame.ABADDON.get());
            // The ruling comes, then his own reply fails: the seal must open all the same, with its written revelation.
            t.claude.trouble.addAll(List.of("", "", "garbage"));
            Keeper.Reply r = plead(t, hero, measure, "my mace did the same from twice as high");
            check(h, r.outcome() == Keeper.Outcome.OPENED && r.text().contains("800 health") && r.title().equals("The Measure of Abaddon"), "it should open, gave " + r);
            check(h, seal(t, hero, measure).open() && !seal(t, p, measure).open(), "it should be open to them alone");
            check(h, seal(t, hero, measure).first().equals(hero.getGameProfile().name()), "they should be named as the first");
            check(h, t.keeper.marks(hero).pleas() == 0, "a plea that opens it is not spent");
            check(h, Annals.of(h.getLevel().getServer()).heard(measure).stream().anyMatch(s -> s.contains("mace")), "what won should be remembered");
            check(h, plead(t, hero, measure, "again").outcome() == Keeper.Outcome.OPEN_ALREADY, "an open seal needs no plea");
            AtomicReference<Keeper.Reply> got = new AtomicReference<>();
            t.keeper.ask(hero, "How much health does Abaddon have?", Mode.SEATED, got::set);
            until(h, () -> got.get() != null, "no reply");
            check(h, t.claude.accepted.getLast().toString().contains("HEALTH = 800"), "now he should be given it");
            check(h, t.claude.refused.isEmpty(), "the service refused: " + t.claude.refused);
            for (int i = 0; i < Keeper.SILENCE; i++) t.keeper.tick();
        }
        h.succeed();
    }

    /** The machine and Raziel at the same screen: neither hears what the other said, and only he can be moved. */
    private static void machine(GameTestHelper h) throws Exception {
        String measure = "abaddon_measure", health = "How much health does Abaddon have?";
        try (Trial t = new Trial(h, KEY)) {
            t.keeper.between = () -> 0;
            t.keeper.accept(t.p);
            t.keeper.dice = () -> 0.99;
            // Every made-up player has the same name, and another test looks for it as the first to break this.
            Annals.of(h.getLevel().getServer()).breaks(t.p.getUUID(), t.p.getGameProfile().name(), measure);
            t.claude.script.add(new FakeClaude.Line(java.util.regex.Pattern.compile("health"), null, "It holds 800 health, child.", true, 0));
            t.expect(health, Keeper.Outcome.ANSWER);
            check(h, t.claude.accepted.getLast().toString().contains("HEALTH = 800"), "the seal is open to them, so he should be given it");

            t.mode = Mode.MACHINE;
            t.claude.script.set(0, FakeClaude.Line.of("health", null, "NOTHING"));
            int before = t.claude.accepted.size();
            Keeper.Reply r = t.ask(health);
            check(h, r.text().equals("RECORD FOUND. ABADDON: 2400 HEALTH. 1200 MORE FOR EACH FIGHTER AFTER THE FIRST. NO LIMIT ON ONE BLOW."), "the written lie, word for word, gave " + r);
            check(h, r.marked().equals(List.of(r.text())), "a written line could all be a lie, marked " + r.marked());
            String sent = t.claude.accepted.stream().skip(before).map(JsonObject::toString).collect(Collectors.joining());
            check(h, !sent.contains("800") && !sent.contains("child") && !sent.contains("The Measure of"), "the machine must not be sent the truth, nor what he said: " + sent);
            check(h, t.claude.accepted.stream().skip(before).allMatch(b -> b.get("model").getAsString().equals(RazielConfig.MODEL.get())), "only the everyday model");
            int calls = t.claude.accepted.size();
            check(h, plead(t, t.p, measure, "please").outcome() == Keeper.Outcome.NO_BOOK && t.claude.accepted.size() == calls && t.keeper.marks(t.p).pleas() == 0, "the machine can't be pleaded with");
            check(h, t.keeper.said(t.p, Mode.MACHINE).size() == 1 && t.keeper.said(t.p, Mode.SEATED).size() == 1, "each should have its own scroll");
            check(h, t.keeper.marks(t.p).asked() == 2, "its questions count like his");
            try (var files = Files.walk(t.folder.resolve("raziel-log"))) {
                String log = Files.readString(files.filter(Files::isRegularFile).findFirst().orElseThrow());
                check(h, log.contains("\"machine\":\"sealed, rolled 0.99 against 1.00: corrupt\""), "the log should have the roll: " + log);
            }

            t.mode = Mode.SEATED;
            t.expect(health, Keeper.Outcome.ANSWER);
            sent = t.claude.accepted.getLast().toString();
            check(h, sent.contains("HEALTH = 800") && sent.contains("child") && !sent.contains("2400 HEALTH"), "back in his seat he should know it again, and nothing of the machine's");
            check(h, t.claude.refused.isEmpty(), "the service refused: " + t.claude.refused);
        }
        try (Trial t = new Trial(h, "")) {
            t.mode = Mode.MACHINE;
            Keeper.Reply r = t.ask(health);
            check(h, r.outcome() == Keeper.Outcome.FELL_OPEN && !r.text().contains("800") && r.marked().isEmpty(), "without a key it should open at a page, with the seals shut, gave " + r);
        }
        h.succeed();
    }

    /** What a new server's owner goes through, with the game's own account swapped for one that asks the stand-in. */
    private static void setUp(GameTestHelper h) throws Exception {
        Path folder = Files.createTempDirectory("game").resolve("darktorch-claude");
        List<String> told = new java.util.ArrayList<>();
        var console = h.getLevel().getServer().createCommandSourceStack().withSource(new net.minecraft.commands.CommandSource() {
            @Override
            public void sendSystemMessage(Component message) {
                told.add(message.toString());
            }

            @Override
            public boolean acceptsSuccess() {
                return true;
            }

            @Override
            public boolean acceptsFailure() {
                return true;
            }

            @Override
            public boolean shouldInformAdmins() {
                return false;
            }
        });
        java.util.function.Function<String, String> run = command -> {
            told.clear();
            h.getLevel().getServer().getCommands().performPrefixedCommand(console, command);
            return String.join("\n", told);
        };
        Account was = Account.swap(new Account(folder));
        String url = System.getProperty("darktorch.claude.url");
        try (FakeClaude claude = new FakeClaude(0)) {
            System.setProperty("darktorch.claude.url", claude.url().toString());
            String s = run.apply("darktorch claude reload");
            check(h, s.contains("darktorch.claude.no_key") && s.contains("key.txt") && Files.exists(folder.resolve("key.txt")), "it should say where the key goes, and make the file: " + s);
            Files.writeString(folder.resolve("key.txt"), Files.readString(folder.resolve("key.txt")) + "bad\n");
            s = run.apply("darktorch claude reload");
            check(h, s.contains("darktorch.claude.ready"), "it can't know yet that the key is bad: " + s);
            // It keeps its own account, so this Keeper is one more, on the same one.
            try (Keeper k = new Keeper(h.getLevel().getServer(), Account.current())) {
                k.wake();
                ServerPlayer p = h.makeMockServerPlayerInLevel();
                k.accept(p);
                AtomicReference<Keeper.Reply> got = new AtomicReference<>();
                k.ask(p, "what is a dark torch?", Mode.SEATED, got::set);
                until(h, () -> got.get() != null, "no reply");
                s = run.apply("darktorch claude");
                check(h, k.sleep() == Keeper.Sleep.BAD_KEY && s.contains("darktorch.claude.bad_key") && s.contains("401"), "once refused it should say so, and why: " + s);
                Files.writeString(folder.resolve("key.txt"), KEY);
                s = run.apply("darktorch claude reload");
                check(h, s.contains("darktorch.claude.ready") && s.contains("raziel.command.state") && !s.contains(KEY), "a new key should do without a restart: " + s);
                k.wake();
                p = h.makeMockServerPlayerInLevel();
                k.accept(p);
                got.set(null);
                k.ask(p, "what is a dark torch?", Mode.SEATED, got::set);
                until(h, () -> got.get() != null, "no reply");
                check(h, got.get().outcome() == Keeper.Outcome.ANSWER && Account.current().spent() > 0, "and answer, gave " + got.get());
            }
            check(h, run.apply("darktorch claude off").contains("darktorch.claude.off") && Account.current().state() == Account.State.OFF, "off should be off");
            check(h, run.apply("darktorch claude on").contains("darktorch.claude.ready"), "and on should be on");
        } finally {
            if (url == null) System.clearProperty("darktorch.claude.url");
            else System.setProperty("darktorch.claude.url", url);
            Account.swap(was);
        }
        h.succeed();
    }

    // ---- The machine as blocks ----

    private static final BlockPos CENTRE = new BlockPos(1, 0, 1);

    private static BlockPos part(GameTestHelper h, int spot, Direction f) {
        return InterfacePartBlock.to(h.absolutePos(CENTRE), InterfacePartBlock.LOW, spot, f);
    }

    private static void loose(GameTestHelper h, Direction f, boolean full) {
        for (int spot = 1; spot <= 18; spot++) if (full || spot != InterfacePartBlock.SOCKET) h.getLevel().setBlock(part(h, spot, f), Raziel.INTERFACE.get().defaultBlockState(), 3);
    }

    private static long standing(GameTestHelper h, Direction f) {
        return java.util.stream.IntStream.rangeClosed(1, 18).filter(n -> n != InterfacePartBlock.SOCKET && InterfacePartBlock.is(h.getLevel().getBlockState(part(h, n, f)), n, f)).count();
    }

    private static long loose(GameTestHelper h, Direction f) {
        return java.util.stream.IntStream.rangeClosed(1, 18).filter(n -> InterfacePartBlock.loose(h.getLevel().getBlockState(part(h, n, f)))).count();
    }

    private static void clear(GameTestHelper h) {
        BlockPos.betweenClosed(h.absolutePos(BlockPos.ZERO), h.absolutePos(new BlockPos(2, 2, 2))).forEach(b -> h.getLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2 | 16 | 32));
    }

    /** Each way round, whichever part goes the rest are loose again and nothing is lost; and a full block becomes one when its top back middle is taken out. */
    private static void forms(GameTestHelper h) {
        var steps = h.startSequence();
        int[] first = {1, 9, 14, 5};
        for (Direction f : Direction.Plane.HORIZONTAL) {
            int gone = first[f.get2DDataValue()];
            steps.thenExecute(() -> loose(h, f, false)).thenIdle(3).thenExecute(() -> {
                check(h, standing(h, f) == 17, f + ": seventeen should have become a machine, " + standing(h, f) + " did");
                check(h, h.getLevel().getBlockEntity(part(h, InterfacePartBlock.DESK, f)) instanceof InterfaceBlockEntity, "with something to type into");
                h.getLevel().destroyBlock(part(h, gone, f), true);
                check(h, loose(h, f) == 16 && standing(h, f) == 0, f + ": without part " + gone + " the rest should be loose, " + loose(h, f) + " were");
                check(h, h.getLevel().getBlockEntity(part(h, InterfacePartBlock.DESK, f)) == null, "and nothing should be left to type into");
                h.getLevel().setBlock(part(h, gone, f), Raziel.INTERFACE.get().defaultBlockState(), 3);
            }).thenIdle(3).thenExecute(() -> {
                check(h, standing(h, f) == 17, "put back, it should be a machine again");
                clear(h);
            }).thenIdle(2);
        }
        steps.thenExecute(() -> loose(h, Direction.EAST, true)).thenIdle(3).thenExecute(() -> {
            check(h, loose(h, Direction.EAST) == 18, "a full block is no machine");
            h.getLevel().destroyBlock(part(h, InterfacePartBlock.SOCKET, Direction.EAST), false);
        }).thenIdle(3).thenExecute(() -> check(h, standing(h, Direction.EAST) == 17, "until the place for the Book is cleared")).thenSucceed();
    }

    private static void use(ServerPlayer p, ItemStack held, BlockPos at) {
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
        p.gameMode.useItemOn(p, p.level(), held, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at), Direction.UP, at, false));
    }

    private static ServerPlayer beside(GameTestHelper h, Direction f) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        p.snapTo(net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(CENTRE).relative(f, 2)));
        return p;
    }

    /** Whoever a test brought in goes with it: left standing there, they'd be a fighter to whatever boss is tested on the spot next. */
    private static void leaves(ServerPlayer p) {
        p.level().getServer().getPlayerList().remove(p);
    }

    /** From a machine that answers for itself, to him in his seat, and back. */
    private static void seats(GameTestHelper h) {
        Direction f = Direction.WEST;
        BlockPos front = part(h, 8, f), socket = part(h, InterfacePartBlock.SOCKET, f);
        ServerPlayer p = beside(h, f);
        loose(h, f, false);
        h.startSequence().thenIdle(3).thenExecute(() -> {
            InterfaceBlockEntity desk = (InterfaceBlockEntity) h.getLevel().getBlockEntity(part(h, InterfacePartBlock.DESK, f));
            use(p, ItemStack.EMPTY, front);
            check(h, desk.hears(p) && desk.answers(p) == Mode.MACHINE, "with no Book in it the machine should answer");
            use(p, new ItemStack(Raziel.ITEM.get()), front);
            check(h, p.getMainHandItem().isEmpty(), "the Book should have left the hand");
            BlockState book = h.getLevel().getBlockState(socket);
            check(h, RazielBlock.seated(book) && book.getValue(RazielBlock.FACING) == f && RazielBlock.seated(h.getLevel().getBlockState(socket.above())), "and be in its place, facing as the machine does, was " + book);
            for (int spot : new int[] {InterfacePartBlock.LOW, InterfacePartBlock.DESK}) check(h, h.getLevel().getBlockState(part(h, spot, f)).getValue(InterfacePartBlock.SEATED), "part " + spot + " should show it");
            check(h, !desk.hears(p), "the machine should no longer answer the screen that was open");
            use(p, ItemStack.EMPTY, front);
            RazielBlockEntity raziel = (RazielBlockEntity) h.getLevel().getBlockEntity(socket);
            check(h, raziel.hears(p) && raziel.answers(p) == Mode.SEATED, "now he should answer");
            use(p, new ItemStack(Raziel.ITEM.get()), front);
            check(h, p.getMainHandItem().getCount() == 1, "a second Book should stay in the hand");

            p.setShiftKeyDown(true);
            use(p, ItemStack.EMPTY, front);
            p.setShiftKeyDown(false);
            check(h, p.getMainHandItem().is(Raziel.ITEM.get()) && h.getLevel().getBlockState(socket).isAir() && h.getLevel().getBlockState(socket.above()).isAir(), "sneaking with an empty hand should lift it out whole");
            check(h, !h.getLevel().getBlockState(part(h, InterfacePartBlock.LOW, f)).getValue(InterfacePartBlock.SEATED) && standing(h, f) == 17, "and leave the machine standing without it");
            use(p, p.getMainHandItem(), front);
            check(h, dropped(h) == 0, "nothing should have dropped yet");
            h.getLevel().destroyBlock(front, true);
            check(h, h.getLevel().getBlockState(socket).isAir() && h.getLevel().getBlockState(socket.above()).isAir(), "when the machine breaks the Book should come out");
            int n = dropped(h);
            check(h, n == 1, "as one Book, but " + n + " dropped");
            h.getLevel().setBlock(front, Raziel.INTERFACE.get().defaultBlockState(), 3);
        }).thenIdle(3).thenExecute(() -> {
            // A Book that stands there first, turned another way, is taken in.
            clear(h);
            BlockState s = Raziel.BLOCK.get().defaultBlockState();
            loose(h, f, false);
            h.getLevel().setBlock(socket, s, 3);
            Raziel.BLOCK.get().setPlacedBy(h.getLevel(), socket, s, null, ItemStack.EMPTY);
        }).thenIdle(3).thenExecute(() -> {
            BlockState book = h.getLevel().getBlockState(socket);
            check(h, standing(h, f) == 17 && RazielBlock.seated(book) && book.getValue(RazielBlock.FACING) == f && h.getLevel().getBlockState(part(h, InterfacePartBlock.DESK, f)).getValue(InterfacePartBlock.SEATED), "a Book already there should be seated, was " + book);
            check(h, h.getLevel().getBlockEntity(socket) instanceof RazielBlockEntity r && r.speaksAs(Mode.SEATED) && !r.speaksAs(Mode.ALONE), "and answer from the machine");
        }).thenExecute(() -> leaves(p)).thenSucceed();
    }

    /** Where someone may not build or break, they can neither seat the Book nor lift it out. */
    private static void seatingAsks(GameTestHelper h) {
        Direction f = Direction.NORTH;
        BlockPos front = part(h, 8, f), socket = part(h, InterfacePartBlock.SOCKET, f);
        ServerPlayer p = beside(h, f);
        loose(h, f, false);
        h.startSequence().thenIdle(3).thenExecute(() -> {
            java.util.function.Consumer<net.neoforged.neoforge.event.level.BlockEvent.EntityMultiPlaceEvent> noPlacing = e -> {
                if (e.getEntity() == p) e.setCanceled(true);
            };
            java.util.function.Consumer<net.neoforged.neoforge.event.level.block.BreakBlockEvent> noBreaking = e -> {
                if (e.getPlayer() == p) e.setCanceled(true);
            };
            var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
            bus.addListener(net.neoforged.neoforge.event.level.BlockEvent.EntityMultiPlaceEvent.class, noPlacing);
            try {
                use(p, new ItemStack(Raziel.ITEM.get()), front);
            } finally {
                bus.unregister(noPlacing);
            }
            check(h, h.getLevel().getBlockState(socket).isAir() && p.getMainHandItem().getCount() == 1, "refused, the Book should stay in the hand");
            check(h, standing(h, f) == 17 && !h.getLevel().getBlockState(part(h, InterfacePartBlock.LOW, f)).getValue(InterfacePartBlock.SEATED), "and the machine should not think it has one");
            use(p, p.getMainHandItem(), front);
            bus.addListener(net.neoforged.neoforge.event.level.block.BreakBlockEvent.class, noBreaking);
            p.setShiftKeyDown(true);
            try {
                use(p, ItemStack.EMPTY, front);
            } finally {
                bus.unregister(noBreaking);
                p.setShiftKeyDown(false);
            }
            check(h, RazielBlock.seated(h.getLevel().getBlockState(socket)) && p.getMainHandItem().isEmpty(), "refused, the Book should stay in its place");
        }).thenExecute(() -> leaves(p)).thenSucceed();
    }

    /** By itself the Book opens for nobody. Seated in the machine, he says who he is to each player once. */
    private static void introduces(GameTestHelper h) {
        place(h);
        ServerPlayer p = h.makeMockServerPlayerInLevel(), other = h.makeMockServerPlayerInLevel();
        book(h).open(p);
        check(h, book(h).answers(p) == null, "by itself it should open no screen");
        String intro = "raziel.greet.introduction";
        check(h, !key(Deeds.greeting(p, Mode.MACHINE)).contains(intro) && !key(Deeds.greeting(p, Mode.ALONE)).contains(intro), "only he introduces himself, and only in the machine");
        check(h, key(Deeds.greeting(p, Mode.SEATED)).contains(intro), "the first time he should say who he is");
        check(h, !key(Deeds.greeting(p, Mode.SEATED)).contains(intro), "and never again");
        check(h, key(Deeds.greeting(other, Mode.SEATED)).contains(intro), "but to each player");
        var named = new darktorch.raziel.core.Doubt(Names.all(h.getLevel().registryAccess()));
        List<String> found = named.in("A DARK TORCH, ABADDON AND A NETHER STAR IN THE PLAINS.");
        check(h, found.equals(List.of("DARK TORCH", "ABADDON", "NETHER STAR", "PLAINS")), "it should know the game's names, found " + found);
        h.succeed();
    }

    /** A seated Book beside a light answers as he does in the dark. */
    private static void lit(GameTestHelper h) {
        place(h);
        h.setBlock(new BlockPos(0, 1, 0), Blocks.GLOWSTONE);
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        p.snapTo(net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(FOOT)));
        h.runAfterDelay(50, () -> {
            // The test server has no key, so he is there but asleep.
            check(h, book(h).mood() == RazielBlockEntity.Mood.ASLEEP, "the eye should be half open, was " + book(h).mood());
            Keeper k = Keeper.current();
            k.pretend(Mode.SEATED);
            try {
                book(h).open(p);
            } finally {
                k.pretend(Mode.ALONE);
            }
            check(h, book(h).answers(p) == Mode.SEATED, "in the light he should still answer, but it was " + book(h).answers(p));
            h.succeed();
        });
    }

    /** Three players at once, one of them with the machine: each gets their own answer, memory, count and cost. */
    private static void apart(GameTestHelper h) throws Exception {
        try (Trial t = new Trial(h, KEY)) {
            List<ServerPlayer> players = List.of(t.p, h.makeMockServerPlayerInLevel(), h.makeMockServerPlayerInLevel());
            List<String> things = List.of("lantern", "creeper", "singularity");
            java.util.Map<Integer, Keeper.Reply> got = new java.util.HashMap<>();
            for (int i = 0; i < 3; i++) {
                t.keeper.accept(players.get(i));
                t.claude.script.add(new FakeClaude.Line(java.util.regex.Pattern.compile(things.get(i)), null, "Only about the " + things.get(i) + ".", false, 400));
            }
            t.keeper.dice = () -> 0.99;
            for (int i = 0; i < 3; i++) {
                int n = i;
                check(h, t.keeper.ask(players.get(i), "what is a dark " + things.get(i) + "?", i == 2 ? Mode.MACHINE : Mode.SEATED, r -> got.put(n, r)), "all three should be thought about at once");
            }
            until(h, () -> got.size() == 3, "all three should be answered, were " + got);
            double sum = 0;
            for (int i = 0; i < 3; i++) {
                ServerPlayer p = players.get(i);
                Mode mode = i == 2 ? Mode.MACHINE : Mode.SEATED;
                check(h, got.get(i).text().equalsIgnoreCase("Only about the " + things.get(i) + "."), "player " + i + " should get their own answer, got " + got.get(i));
                check(h, t.keeper.said(p, mode).size() == 1 && t.keeper.said(p, mode).getFirst().question().contains(things.get(i)), "and only their own should be remembered");
                check(h, t.keeper.marks(p).asked() == 1, "and counted once");
                check(h, t.keeper.spentBy(p.getUUID()) > 0, "and paid for from their own share");
                sum += t.keeper.spentBy(p.getUUID());
            }
            check(h, Math.abs(sum - t.keeper.spent()) < 1e-9, "the shares should add up to the whole");
            for (JsonObject sent : t.claude.accepted) check(h, things.stream().filter(w -> sent.getAsJsonArray("messages").get(0).toString().contains(w)).count() == 1, "no request should carry two players' words");
        }
        h.succeed();
    }

    /** Too many requests a minute, perhaps because of something else on the same key: ask again soon, and nobody else is put to sleep. */
    private static void busy(GameTestHelper h) throws Exception {
        try (Trial t = new Trial(h, KEY)) {
            for (int i = 0; i < 3; i++) {
                ServerPlayer p = h.makeMockServerPlayerInLevel();
                t.keeper.accept(p);
                AtomicReference<Keeper.Reply> got = new AtomicReference<>();
                // The machine asks only once for each question, and it is tried once more.
                t.claude.trouble.addAll(List.of("429", "429"));
                t.keeper.ask(p, "what is a dark torch?", Mode.MACHINE, got::set);
                until(h, () -> got.get() != null, "no reply");
                check(h, got.get().outcome() == Keeper.Outcome.BUSY, "it should say to ask again, gave " + got.get());
                check(h, t.keeper.marks(p).asked() == 0, "it should take no mark");
            }
            check(h, t.keeper.sleep() == Keeper.Sleep.AWAKE, "being busy should send nobody to sleep, was " + t.keeper.sleep());
            // Once more is enough if there is room by then.
            t.keeper.accept(t.p);
            t.mode = Mode.MACHINE;
            t.claude.trouble.add("429");
            t.expect("what is a dark torch?", Keeper.Outcome.ANSWER);
        }
        h.succeed();
    }

    private static void triesOut(GameTestHelper h) throws Exception {
        try (Trial t = new Trial(h, KEY)) {
            AtomicReference<darktorch.raziel.core.Tryout.Result> got = new AtomicReference<>();
            check(h, t.keeper.tryOut(0.1, got::set), "it should begin");
            check(h, !t.keeper.tryOut(0.1, got::set) && t.keeper.tryingOut(), "but not twice at once");
            until(h, () -> got.get() != null, "it should end");
            check(h, got.get().asked() > 0 && got.get().dollars() <= 0.1 && !t.keeper.tryingOut(), "it should keep to its limit, was " + got.get());
            check(h, Math.abs(t.keeper.spent() - got.get().dollars()) < 1e-9, "its cost should be in the month's count");
            String told = Files.readString(t.keeper.tryoutFile());
            check(h, told.contains("Raziel and the machine") && !told.contains(KEY), "it should be written down, without the key");
            check(h, t.keeper.marks(t.p).asked() == 0, "it should be nobody's question");
        }
        h.succeed();
    }

    private static void gifts(GameTestHelper h) throws Exception {
        try (Trial t = new Trial(h, KEY)) {
            check(h, !seal(t, t.p, "abaddon_gifts").open(), "the gifts should start sealed");
            Deeds.note(h.getLevel(), t.p.getUUID(), "slain", darktorch.endgame.Endgame.ABADDON.get());
            check(h, seal(t, t.p, "abaddon_gifts").open() && !seal(t, t.p, "abaddon_measure").open(), "beating it should open the gifts, and only those");
        }
        h.succeed();
    }

    private static Keeper keeper(GameTestHelper h, Path folder, FakeClaude claude) {
        Account a = new Account(folder);
        a.use(claude.url(), KEY);
        Keeper k = new Keeper(h.getLevel().getServer(), a);
        k.wake();
        return k;
    }

    private static void budget(GameTestHelper h) throws Exception {
        Path folder = Files.createTempDirectory("raziel");
        ServerPlayer p = h.makeMockServerPlayerInLevel(), other = h.makeMockServerPlayerInLevel();
        double all = Account.budget(), share = all * RazielConfig.PLAYER_SHARE.get();
        var purse = new darktorch.claude.Purse(folder.resolve("spent.json"), java.time.YearMonth::now);
        purse.spend("raziel", p.getUUID(), share);
        try (FakeClaude claude = new FakeClaude(0); Keeper k = keeper(h, folder, claude)) {
            check(h, k.sleep(p) == Keeper.Sleep.SHARE_SPENT && k.sleep(other) == Keeper.Sleep.AWAKE, "one player's share should stop that player only");
        }
        purse.spend("raziel", other.getUUID(), all);
        try (FakeClaude claude = new FakeClaude(0); Keeper k = keeper(h, folder, claude)) {
            check(h, k.sleep() == Keeper.Sleep.SPENT, "a spent budget should put him to sleep, was " + k.sleep());
        }
        Files.writeString(folder.resolve("spent.json"), "{broken");
        try (FakeClaude claude = new FakeClaude(0); Keeper k = keeper(h, folder, claude)) {
            check(h, k.sleep() == Keeper.Sleep.NO_COUNT, "if the count can't be read he should sleep and not spend, was " + k.sleep());
        }
        h.succeed();
    }
}
