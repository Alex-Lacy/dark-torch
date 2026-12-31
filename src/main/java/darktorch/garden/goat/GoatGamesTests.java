package darktorch.garden.goat;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** What counts as a trouble, the lick, the card and the game of Follow. Registered only on a dedicated server, as {@link GoatTests} is. */
final class GoatGamesTests {
    private GoatGamesTests() {}

    private static final DeferredRegister<MapCodec<? extends GameTestInstance>> KINDS = DeferredRegister.create(Registries.TEST_INSTANCE_TYPE, DarkTorchMod.MODID);
    /** The whole ceremony, in ticks, and a little over. */
    private static final int LICKED = Lick.ALL + 14;

    static void register(IEventBus modBus) {
        KINDS.register("garden_goat_games_test", () -> Instance.CODEC);
        KINDS.register(modBus);
        modBus.addListener((RegisterGameTestsEvent e) -> {
            if (!System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
            add(e, "the_blow_to_three_hearts_counts", 40, GoatGamesTests::crossing);
            add(e, "a_scrape_counts", 40, GoatGamesTests::scrape);
            add(e, "lightning_and_hunger_always_count", 40, GoatGamesTests::always);
            add(e, "each_harm_leaves_its_mark", 40, GoatGamesTests::kinds);
            add(e, "the_dark_wins", 60, GoatGamesTests::dark);
            add(e, "real_damage_is_heard", 40, GoatGamesTests::real);
            add(e, "a_climb_leaves_its_floor", 40, GoatGamesTests::climb);
            add(e, "a_trouble_knows_how_far_off_it_was", 40, GoatGamesTests::far);
            add(e, "troubles_are_saved", 40, GoatGamesTests::saved);
            add(e, "a_name_tag_names_it", 20, GoatGamesTests::names);
            add(e, "one_lick_a_dive", 20, GoatGamesTests::below);
            add(e, "it_mixes_its_hops", 20, GoatGamesTests::mixes);
            add(e, "nothing_hauls_it_off", 20, GoatGamesTests::hauled);
            add(e, "the_first_kid_comes_home", 60, GoatGamesTests::first);
            add(e, "the_first_kid_never_comes_in_the_dark", 60, GoatGamesTests::dim);
            add(e, "the_lick_pops_a_mark", LICKED + 60, GoatGamesTests::lick);
            add(e, "one_lick_a_homecoming", LICKED * 2 + 60, GoatGamesTests::once);
            add(e, "a_repeat_changes_nothing", LICKED + 60, GoatGamesTests::again);
            add(e, "a_broken_lick_loses_nothing", 80, GoatGamesTests::broken);
            add(e, "the_card_refuses", 40, GoatGamesTests::card);
            add(e, "strangers_change_nothing", 40, GoatGamesTests::strangers);
            add(e, "colours_reach_every_goat", 40, GoatGamesTests::colours);
            add(e, "hops_have_their_kinds", 40, GoatGamesTests::hops);
            add(e, "flubs_get_better", 40, GoatGamesTests::flubs);
            add(e, "the_last_forty_hops", 40, GoatGamesTests::forty);
            add(e, "a_miss_changes_nothing", 40, GoatGamesTests::miss);
            add(e, "a_notch_needs_a_clean_run", 40, GoatGamesTests::notch);
            add(e, "a_first_lick_keeps_the_kid", LICKED + 80, GoatGamesTests::keeps);
            add(e, "a_mistake_and_a_broken_perch", 900, GoatGamesTests::mistakes);
            add(e, "an_old_goat_comes_and_is_beaten", 600, GoatGamesTests::old);
            add(e, "each_floor_has_an_old_goat", 400, GoatGamesTests::elder);
            add(e, "tricks_land_where_hops_do", 900, GoatGamesTests::tricks);
            add(e, "the_card_wears_the_laden_look", 20, GoatGamesTests::seven);
            add(e, "a_kid_shows_what_the_thread_is_for", LICKED + 400, GoatGamesTests::noses);
            add(e, "goats_greet_an_owner_who_comes_home", 200, GoatGamesTests::greets);
            add(e, "it_comes_across_the_fold_to_ask", 700, GoatGamesTests::asks);
            add(e, "a_repeat_is_seen_where_it_belongs", LICKED + 60, GoatGamesTests::repeats);
            add(e, "standing_still_is_all", 900, GoatGamesTests::still);
            add(e, "what_is_held_and_what_using_does", 200, GoatGamesTests::held);
            add(e, "a_trick_is_chosen_on_the_card", 200, GoatGamesTests::chooses);
            add(e, "a_laden_goat_has_carried_every_floor", 20, GoatGamesTests::laden);
            add(e, "a_goat_leaves_a_stranger_for_its_owner", 500, GoatGamesTests::bounds);
            add(e, "a_game_of_follow", 1800, GoatGamesTests::follow);
        });
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("garden_goat_games_" + name));
        event.registerTest(DarkTorchMod.id("garden_goat_games_" + name), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks, 0, true, Rotation.NONE, false, 1, 1, false, 20), name, body));
    }

    static final class Instance extends GameTestInstance {
        static final MapCodec<Instance> CODEC = MapCodec.unit(() -> {
            throw new UnsupportedOperationException("The goats' game tests are registered in code");
        });
        private final String name;
        private final Consumer<GameTestHelper> body;

        Instance(TestData<Holder<TestEnvironmentDefinition<?>>> data, String name, Consumer<GameTestHelper> body) {
            super(data);
            this.name = name;
            this.body = body;
        }

        @Override
        public void run(GameTestHelper helper) {
            body.accept(helper);
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("Scapegoats' games: " + name);
        }
    }

    // ---- What they share ----

    /**
     * Whether there's nothing over this place, as the light has it. That's worked out on a thread of its own, which can be a thousand ticks behind when other
     * tests have built a great deal and the ticks go by as fast as they can, so this waits for it.
     */
    static boolean sees(ServerLevel level, BlockPos at) {
        net.minecraft.server.level.ThreadedLevelLightEngine light = level.getChunkSource().getLightEngine();
        List<java.util.concurrent.CompletableFuture<?>> all = new ArrayList<>();
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) all.add(light.waitForPendingTasks((at.getX() >> 4) + x, (at.getZ() >> 4) + z));
        level.getServer().managedBlock(() -> {
            light.tryScheduleUpdate();
            return all.stream().allMatch(java.util.concurrent.CompletableFuture::isDone);
        });
        // It has been seen, once in a long while, to stay dark. This says what over it was to blame.
        if (!level.canSeeSky(at) && level.getServer().getTickCount() % 200 == 0) {
            BlockPos high = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, at).below();
            StringBuilder up = new StringBuilder();
            for (int y = 0; y < 60; y += 3) up.append(' ').append(level.getBrightness(net.minecraft.world.level.LightLayer.SKY, at.above(y)));
            DarkTorchMod.LOGGER.warn("Still dark at {} with the light at rest: the highest block is {} at {}, and the sky's light going up by threes is{}", at, level.getBlockState(high), high, up);
        }
        return level.canSeeSky(at);
    }

    /** A stone floor with a player and their goats on it, all taken away again when it's done. */
    static final class Scene {
        private static final int WIDE = 7;
        final GameTestHelper helper;
        final MinecraftServer server;
        final ServerLevel level;
        final BlockPos post;
        final List<ServerPlayer> players = new ArrayList<>();
        final ServerPlayer p;
        private final Set<BlockPos> set = new HashSet<>();

        Scene(GameTestHelper helper) {
            this.helper = helper;
            level = helper.getLevel();
            server = level.getServer();
            // In the middle of its chunk, which is the only one that's sure to be running.
            BlockPos at = helper.absolutePos(new BlockPos(1, 1, 1));
            post = new BlockPos((at.getX() & ~15) + 8, at.getY(), (at.getZ() & ~15) + 8);
            // The test's own glass box, wherever that is from here: somewhere to stand, and a roof.
            for (int x = -2; x <= 4; x++) for (int y = -2; y <= 4; y++) for (int z = -2; z <= 4; z++) level.setBlockAndUpdate(helper.absolutePos(new BlockPos(x, y, z)), Blocks.AIR.defaultBlockState());
            for (int x = -WIDE; x <= WIDE; x++) for (int z = -WIDE; z <= WIDE; z++) {
                block(post.offset(x, -1, z));
                for (int y = 0; y < 6; y++) level.setBlockAndUpdate(post.offset(x, y, z), Blocks.AIR.defaultBlockState());
            }
            p = player();
        }

        void block(BlockPos at) {
            level.setBlockAndUpdate(at, Blocks.STONE.defaultBlockState());
            set.add(at);
        }

        /** Another kind of block, or something in the way. */
        void block(BlockPos at, net.minecraft.world.level.block.Block what) {
            level.setBlockAndUpdate(at, what.defaultBlockState());
            set.add(at);
        }

        /** Then, once this is so. */
        void when(int longest, String what, java.util.function.BooleanSupplier so, Runnable then) {
            if (so.getAsBoolean()) {
                then.run();
                return;
            }
            check(longest > 0, "waited too long until " + what);
            helper.runAfterDelay(1, () -> when(longest - 1, what, so, then));
        }

        /** Once the light has found out what's built here, which is as soon as it gets round to it and no sooner. Over the first of these blocks there's sky, whatever stands on it, and over the second, if there is one, there isn't. */
        void lit(BlockPos open, @org.jspecify.annotations.Nullable BlockPos under, Runnable then) {
            BlockPos over = open.above();
            while (!level.getBlockState(over).isAir()) over = over.above();
            BlockPos top = over;
            when(1000, "the light comes round", () -> sees(level, top) && (under == null || !level.canSeeSky(under.above())), then);
        }

        /** Lamps in the floor, for whatever doesn't come in the dark. */
        void lamps() {
            for (int x = -3; x <= 3; x += 6) for (int z = -3; z <= 3; z += 6) block(post.offset(x, -1, z), Blocks.GLOWSTONE);
            sees(level, post);
        }

        /** Somewhere to jump about on: a block at every other place, but for the middle. */
        void perches() {
            for (int x = -6; x <= 6; x += 2) for (int z = -6; z <= 6; z += 2) if (x != 0 || z != 0) block(post.offset(x, 0, z));
        }

        /** The post is a lamp on a floor of the Abyss now, and the goat's there for whoever's about. */
        Kid below(GoatRecord g, int floor) {
            block(post, darktorch.abyss.AbyssBlocks.VIGIL_LAMP.get());
            Floors.standIn = new Floors.StandIn(level, new AABB(post).inflate(100), floor);
            g.floor = floor;
            return kid(g);
        }

        void stands(ServerPlayer q, BlockPos on) {
            q.snapTo(Vec3.atBottomCenterOf(on.above()));
            q.setOnGround(true);
        }

        ServerPlayer player() {
            ServerPlayer q = helper.makeMockServerPlayerInLevel();
            q.connection.markClientLoaded();
            q.setGameMode(GameType.SURVIVAL);
            q.snapTo(Vec3.atBottomCenterOf(post));
            q.setOnGround(true);
            players.add(q);
            return q;
        }

        Fold fold() {
            return Fold.of(server);
        }

        GoatRecord goat(ServerPlayer owner) {
            GoatRecord g = new GoatRecord(UUID.randomUUID(), owner.getUUID(), "Somebody", "Goat", GlobalPos.of(Level.OVERWORLD, post), new int[] {1, 2, 3});
            fold().add(g);
            return g;
        }

        Kid kid(GoatRecord g) {
            fold().views.pass(server);
            Kid kid = Lick.body(fold(), g.id);
            check(kid != null, "the goat should have a body");
            return kid;
        }

        void waits(Mark mark, boolean died, float left) {
            Kept.waits(p, new Kept.Trouble(mark, died, left, level.getGameTime(), false));
        }

        void check(boolean right, String wrong) {
            if (right) return;
            clear();
            throw helper.assertionException(Component.literal(wrong));
        }

        void clear() {
            Floors.standIn = null;
            for (ServerPlayer q : players) {
                for (GoatRecord g : fold().goats()) {
                    if (!g.owner.equals(q.getUUID())) continue;
                    if (Lick.body(fold(), g.id) instanceof Kid kid) Follow.stops(kid);
                    fold().views.gone(g.id);
                    fold().forget(g.id);
                }
                server.getPlayerList().remove(q);
            }
            for (BlockPos b : set) level.setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
        }

        void done() {
            clear();
            helper.succeed();
        }
    }

    // ---- Troubles ----

    private static void crossing(GameTestHelper helper) {
        Scene s = new Scene(helper);
        var fall = s.level.damageSources().fall();
        s.check(Troubles.hurt(s.p, fall, 20, 13, false) == null, "seven hearts left isn't a trouble");
        s.check(Troubles.hurt(s.p, s.level.damageSources().cactus(), 7, 6, false) == Mark.PRICKED, "the blow that leaves three hearts counts");
        s.check(Troubles.hurt(s.p, fall, 20, 6.5f, false) == Mark.FELL && Kept.waits(s.p, Mark.FELL), "more than half in one fall counts");
        Kept.taken(s.p, Mark.FELL);
        s.check(Troubles.hurt(s.p, s.level.damageSources().drown(), 1, 0, true) == Mark.DROWNED, "what kills always counts");
        s.check(Kept.marks(s.p).equals(List.of(Mark.DROWNED, Mark.PRICKED)), "what killed them is the worst, but it's " + Kept.marks(s.p));
        s.waits(Mark.PRICKED, true, 0);
        s.waits(Mark.PRICKED, false, 6);
        s.check(Kept.of(s.p).waiting().size() == 2 && Kept.of(s.p).waiting().stream().allMatch(Kept.Trouble::died), "each mark waits once, at its worst");
        s.done();
    }

    private static void scrape(GameTestHelper helper) {
        Scene s = new Scene(helper);
        var fire = s.level.damageSources().onFire();
        s.check(Troubles.hurt(s.p, fire, 20, 15, false) == null, "a quarter isn't a scrape");
        s.check(Troubles.hurt(s.p, s.level.damageSources().cactus(), 15, 14, false) == null, "another cause has its own");
        s.check(Troubles.hurt(s.p, fire, 14, 10, false) == null, "nor nine of twenty");
        // Healed a little, but not whole.
        s.check(Troubles.hurt(s.p, fire, 16, 15, false) == Mark.BURNED, "ten of twenty by one cause is a scrape");
        Kept.taken(s.p, Mark.BURNED);
        s.check(Troubles.hurt(s.p, fire, 15, 10, false) == null, "a counted scrape starts again from nothing");
        s.check(Troubles.hurt(s.p, fire, 20, 14, false) == null, "and so does one after being whole again");
        s.done();
    }

    private static void always(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.check(Troubles.hurt(s.p, s.level.damageSources().lightningBolt(), 20, 19, false) == Mark.STRUCK, "lightning always counts");
        s.check(Troubles.hurt(s.p, s.level.damageSources().mobAttack(mob(s, EntityTypes.WARDEN)), 20, 19, false) == Mark.SCULKED, "the Warden always counts");
        var wheel = s.level.damageSources().mobAttack(mob(s, darktorch.endgame.Endgame.ABADDON.get()));
        s.check(Troubles.hurt(s.p, wheel, 20, 3, false) == null && Troubles.hurt(s.p, wheel, 3, 0, true) == Mark.WHEEL, "Abaddon only when he kills");
        s.check(Troubles.hurt(s.p, s.level.damageSources().starve(), 12, 11, false) == Mark.HUNGRY, "hunger always counts");
        s.done();
    }

    private static Mob mob(Scene s, EntityType<? extends Mob> type) {
        Mob mob = type.create(s.level, EntitySpawnReason.COMMAND);
        mob.snapTo(s.p.position());
        return mob;
    }

    private static void kinds(GameTestHelper helper) {
        Scene s = new Scene(helper);
        DamageSources d = s.level.damageSources();
        var is = new java.util.LinkedHashMap<net.minecraft.world.damagesource.DamageSource, Mark>();
        is.put(d.lava(), Mark.BURNED);
        is.put(d.hotFloor(), Mark.BURNED);
        is.put(d.explosion(null, null), Mark.BLASTED);
        is.put(d.drown(), Mark.DROWNED);
        is.put(d.freeze(), Mark.FROZEN);
        is.put(d.fall(), Mark.FELL);
        is.put(d.enderPearl(), null);
        is.put(d.wither(), Mark.DIZZY);
        is.put(d.sweetBerryBush(), Mark.PRICKED);
        is.put(d.genericKill(), null);
        is.put(d.playerAttack(s.p), null);
        is.put(d.sting(mob(s, EntityTypes.BEE)), Mark.PRICKED);
        is.put(d.mobAttack(mob(s, EntityTypes.WARDEN)), Mark.SCULKED);
        is.put(d.sonicBoom(mob(s, EntityTypes.WARDEN)), Mark.SCULKED);
        is.put(d.mobAttack(mob(s, EntityTypes.ZOMBIE)), Mark.MAULED);
        is.put(d.mobAttack(mob(s, EntityTypes.CAVE_SPIDER)), Mark.WEBBED);
        is.put(d.mobAttack(mob(s, EntityTypes.RAVAGER)), Mark.THROWN);
        is.put(d.mobAttack(mob(s, EntityTypes.IRON_GOLEM)), Mark.THROWN);
        is.put(d.mobAttack(mob(s, EntityTypes.HOGLIN)), Mark.THROWN);
        is.put(d.mobAttack(mob(s, EntityTypes.GOAT)), Mark.THROWN);
        is.put(d.mobProjectile(mob(s, EntityTypes.LLAMA), mob(s, EntityTypes.SKELETON)), Mark.SHOT);
        is.put(d.mobAttack(mob(s, darktorch.endgame.Endgame.ABADDON.get())), Mark.WHEEL);
        is.put(d.explosion(null, mob(s, EntityTypes.CREEPER)), Mark.BLASTED);
        is.put(d.fireball(EntityTypes.SMALL_FIREBALL.create(s.level, EntitySpawnReason.COMMAND), mob(s, EntityTypes.BLAZE)), Mark.SHOT);
        is.put(d.arrow(EntityTypes.ARROW.create(s.level, EntitySpawnReason.COMMAND), s.player()), null);
        is.forEach((source, mark) -> s.check(Troubles.of(s.p, source) == mark, source + " should leave " + mark + " and leaves " + Troubles.of(s.p, source)));
        s.done();
    }

    private static void dark(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos torch = s.post.offset(1, 0, 0);
        s.set.add(torch);
        s.level.setBlockAndUpdate(torch, ModBlocks.DARK_TORCH.get().defaultBlockState());
        helper.runAfterDelay(10, () -> {
            DamageSources d = s.level.damageSources();
            s.check(Troubles.darkened(s.p), "it should be dark by a dark torch");
            s.check(Troubles.of(s.p, d.mobAttack(mob(s, EntityTypes.ZOMBIE))) == Mark.DARK, "the dark wins over a zombie");
            s.check(Troubles.of(s.p, d.mobAttack(mob(s, EntityTypes.SPIDER))) == Mark.DARK, "and over a spider");
            s.check(Troubles.of(s.p, d.mobAttack(mob(s, EntityTypes.RAVAGER))) == Mark.DARK, "and over a ravager");
            s.check(Troubles.of(s.p, d.mobAttack(mob(s, EntityTypes.WARDEN))) == Mark.SCULKED, "but not over the Warden");
            s.check(Troubles.of(s.p, d.fall()) == Mark.FELL, "and a fall is only a fall");
            s.done();
        });
    }

    private static void real(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.p.hurtServer(s.level, s.level.damageSources().fall(), 15);
        s.check(Kept.waits(s.p, Mark.FELL), "a real fall to " + s.p.getHealth() + " health should be waiting");
        s.done();
    }

    private static void climb(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Consumer<Integer> on = floor -> {
            Floors.standIn = new Floors.StandIn(s.level, new AABB(s.post).inflate(50), floor);
            Troubles.climbs(s.p);
        };
        on.accept(AbyssMap.GEVURAH);
        on.accept(AbyssMap.CHESED);
        s.check(Kept.marks(s.p).isEmpty(), "no curse, no climb");
        on.accept(AbyssMap.GEVURAH);
        AbyssRules.charge(s.p, AbyssMap.GEVURAH);
        s.check(Kept.marks(s.p).isEmpty(), "going down isn't climbing");
        on.accept(AbyssMap.CHESED);
        s.check(Kept.marks(s.p).equals(List.of(Mark.GEVURAH)), "the floor climbed out of leaves its mark, but there's " + Kept.marks(s.p));
        on.accept(AbyssMap.MALKUTH);
        on.accept(AbyssMap.FALL);
        s.check(Kept.marks(s.p).size() == 1, "climbing about in Malkuth isn't leaving it");
        on.accept(AbyssMap.DAAT);
        s.check(Kept.waits(s.p, Mark.MALKUTH), "leaving it is");
        on.accept(AbyssMap.BINAH);
        s.check(!Kept.waits(s.p, Mark.DAAT), "Da'at has a curse of its own");
        AbyssRules.blank(s.p);
        on.accept(AbyssMap.DAAT);
        on.accept(AbyssMap.BINAH);
        s.check(Kept.waits(s.p, Mark.DAAT), "and that's what marks it");
        s.check(Troubles.floor(AbyssMap.KETER) == null, "never Keter");
        for (Mark m : Mark.values()) Kept.taken(s.p, m);
        AbyssRules.charge(s.p, AbyssMap.HOD);
        on.accept(AbyssMap.HOD);
        on.accept(AbyssMap.GEVURAH);
        s.check(Set.copyOf(Kept.marks(s.p)).equals(Set.of(Mark.HOD, Mark.NETZACH, Mark.TIFERET)), "hauled up through three, three marks, but there's " + Kept.marks(s.p));
        s.done();
    }

    private static void saved(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.waits(Mark.STRUCK, true, 0);
        s.waits(Mark.FELL, false, 3);
        Kept.licked(s.p, UUID.randomUUID(), true);
        Kept.coloured(s.p, List.of(1, 2, 3));
        Kept k = Kept.of(s.p);
        s.check(Kept.CODEC.codec().parse(NbtOps.INSTANCE, Kept.CODEC.codec().encodeStart(NbtOps.INSTANCE, k).getOrThrow()).getOrThrow().equals(k), "it should be read back as it was");
        s.done();
    }

    private static void names(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        ItemStack tag = new ItemStack(Items.NAME_TAG, 2);
        s.check(!Uses.names(s.p, kid, tag), "a blank tag names nothing");
        tag.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Biscuit"));
        s.check(!Uses.names(s.player(), kid, tag) && !g.name.equals("Biscuit") && tag.getCount() == 2, "only its owner names it");
        s.check(Uses.names(s.p, kid, tag) && g.name.equals("Biscuit") && tag.getCount() == 1, "its owner does, and the tag's used");
        s.check(Uses.names(s.p, kid, tag) && tag.getCount() == 1, "the same name again uses nothing");
        s.check(s.fold().named(s.p.getUUID()).equals("Goat 2"), "the next has a number");
        s.done();
    }

    /** Met below, it licks once, whatever body it has the next time. */
    private static void below(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        s.waits(Mark.FELL, false, 2);
        s.waits(Mark.WEBBED, false, 3);
        Kept.licked(s.p, g.id, true);
        g.floor = darktorch.abyss.AbyssMap.BINAH;
        s.check(Lick.could(s.p, kid), "it could, though it licked at home");
        Lick.takes(s.p, kid, g, Mark.FELL, false);
        s.check(!Lick.could(s.p, kid) && s.fold().views.licked(s.p, g.id), "and then not, on this dive");
        g.floor = GoatRecord.HOME;
        s.done();
    }

    private static void mixes(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        HopKind.UP.tries(g);
        int up = 0;
        for (int n = 0; n < 400; n++) if (kid.style() == HopKind.UP.ordinal()) up++;
        s.check(up < 60, "one practised hop shouldn't show in every pronk, and it did in " + up + " of 400");
        while (g.practised.size() < GoatRecord.REMEMBERS) HopKind.UP.tries(g);
        for (int n = 0; n < 40; n++) s.check(kid.style() == HopKind.UP.ordinal(), "forty should");
        s.done();
    }

    /** As the Golden Chain hauls whatever stands by. */
    private static void hauled(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = s.kid(s.goat(s.p));
        Vec3 at = kid.position();
        s.check(!kid.teleportTo(s.level, at.x, at.y + 60, at.z, Set.of(), 0, 0, true) && kid.position().equals(at), "it should stay where it is");
        s.done();
    }

    // ---- The first kid, and the lick ----

    private static void first(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.lamps();
        // Where they wake up is far from here, and they've died of nothing yet.
        Homecoming.pass(s.p);
        s.check(s.fold().of(s.p.getUUID()).isEmpty(), "no trouble, no kid");
        s.waits(Mark.BLASTED, true, 0);
        Homecoming.respawned(s.p);
        Homecoming.pass(s.p);
        List<GoatRecord> own = s.fold().of(s.p.getUUID());
        s.check(own.size() == 1 && own.getFirst().waits != null && own.getFirst().waits.pos().closerThan(s.post, 6) && Vec3.atBottomCenterOf(own.getFirst().waits.pos()).distanceTo(s.p.position()) >= 2, "one kid should be waiting where they woke up, and not on top of them");
        s.waits(Mark.FELL, true, 0);
        Homecoming.respawned(s.p);
        Homecoming.pass(s.p);
        s.check(s.fold().of(s.p.getUUID()).size() == 1, "and only one");
        s.check(Lick.could(s.p, s.kid(own.getFirst())), "it could lick at once");
        s.done();
    }

    /** Indoors with no lamp nothing comes. With one it does, though they woke a while ago. */
    private static void dim(GameTestHelper helper) {
        Scene s = new Scene(helper);
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
            s.block(s.post.offset(x, 3, z));
            if (Math.abs(x) == 7 || Math.abs(z) == 7) for (int y = 0; y < 3; y++) s.block(s.post.offset(x, y, z));
        }
        sees(s.level, s.post);
        s.waits(Mark.BLASTED, true, 0);
        Homecoming.respawned(s.p);
        for (int k = 0; k < 3; k++) Homecoming.pass(s.p);
        s.check(s.fold().of(s.p.getUUID()).isEmpty(), "it came in the dark, with light " + s.level.getMaxLocalRawBrightness(s.post));
        s.lamps();
        Homecoming.pass(s.p);
        List<GoatRecord> own = s.fold().of(s.p.getUUID());
        s.check(own.size() == 1 && s.level.getMaxLocalRawBrightness(own.getFirst().waits.pos()) >= Homecoming.LIGHT, "by lamplight it should come, and stand in it");
        s.done();
    }

    /** The body that was waiting is the one that goes about with them after. */
    private static void keeps(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.lamps();
        s.waits(Mark.BURNED, true, 0);
        Homecoming.respawned(s.p);
        Homecoming.pass(s.p);
        GoatRecord g = s.fold().of(s.p.getUUID()).getFirst();
        Kid kid = s.kid(g);
        s.check(Lick.licks(s.p, kid), "the waiting kid should lick");
        helper.runAfterDelay(LICKED + 50, () -> {
            s.check(g.waits == null && g.carried.equals(Set.of(Mark.BURNED)), "it should be done waiting, and wear its first mark");
            s.fold().views.pass(s.server);
            s.check(Lick.body(s.fold(), g.id) == kid && !kid.isRemoved(), "it shouldn't have vanished and come again");
            var thread = s.level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(s.post).inflate(8), i -> i.getItem().is(Scapegoats.THREAD.get()));
            s.check(!thread.isEmpty() || s.p.getInventory().contains(i -> i.is(Scapegoats.THREAD.get())), "there should be a red thread for its owner");
            thread.forEach(net.minecraft.world.entity.Entity::discard);
            s.done();
        });
    }

    /** Its first mark taken, it goes and puts its nose to a fence. */
    private static void noses(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.lamps();
        BlockPos fence = s.post.offset(-4, 0, 3);
        s.block(fence, Blocks.OAK_FENCE);
        s.waits(Mark.BURNED, true, 0);
        Homecoming.respawned(s.p);
        Homecoming.pass(s.p);
        GoatRecord g = s.fold().of(s.p.getUUID()).getFirst();
        Kid kid = s.kid(g);
        s.check(Lick.licks(s.p, kid), "the waiting kid should lick");
        boolean[] nosed = new boolean[1];
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected()) return;
            if (kid.playing() == Kid.Act.MUNCH && !nosed[0]) {
                nosed[0] = true;
                Vec3 way = Vec3.atBottomCenterOf(fence).subtract(kid.position());
                s.check(way.horizontalDistance() < 1.1 && way.normalize().dot(GoatHabits.ahead(kid)) > 0.9, "it should be up against the fence, and it's " + way + " off");
            }
            if (!nosed[0] || Lick.licking(kid)) return;
            s.check(kid.playing() != Kid.Act.MUNCH && kid.heldBy() == null && s.level.getBlockState(fence).is(Blocks.OAK_FENCE), "and then it's let go, with the fence as it was");
            s.level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(s.post).inflate(12), i -> i.getItem().is(Scapegoats.THREAD.get())).forEach(net.minecraft.world.entity.Entity::discard);
            s.done();
        });
    }

    private static void greets(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid a = s.kid(s.goat(s.p)), b = s.kid(s.goat(s.p));
        Set<Kid> greeted = new HashSet<>();
        helper.runAfterDelay(5, () -> {
            // Off and back again between two looks, so that they're still here.
            s.p.snapTo(Vec3.atBottomCenterOf(s.post.offset(70, 0, 0)));
            Homecoming.pass(s.p);
            s.p.snapTo(Vec3.atBottomCenterOf(s.post.offset(2, 0, 2)));
            Homecoming.pass(s.p);
        });
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected() || helper.getTick() < 5) return;
            for (Kid k : List.of(a, b)) if (k.playing() == Kid.Act.GREET) greeted.add(k);
            if (greeted.size() == 2) s.done();
        });
    }

    private static void asks(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        Kid kid = s.kid(s.goat(s.p));
        s.stands(s.p, s.post.offset(6, 0, 6));
        kid.putAt(Vec3.atBottomCenterOf(s.post.offset(-7, 0, -7)));
        kid.hold(s);
        boolean[] began = new boolean[1];
        helper.runAfterDelay(20, () -> {
            kid.release(s);
            s.check(kid.distanceTo(s.p) > Follow.ASKS, "it's a long way off");
            Follow.petted(kid);
            Follow.offers(s.p, 10);
            began[0] = true;
            s.check(kid.heldBy() instanceof Follow.Game, "it should ask from anywhere in the fold");
        });
        helper.onEachTick(() -> {
            if (!began[0] || s.p.hasDisconnected()) return;
            s.check(kid.heldBy() instanceof Follow.Game, "it shouldn't have given up yet");
            if (kid.playing() != Kid.Act.INVITE) return;
            s.check(kid.distanceTo(s.p) <= Follow.YES, "it should be near enough for a yes, and it's " + kid.distanceTo(s.p) + " off");
            s.done();
        });
    }

    private static void repeats(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        g.carried.addAll(List.of(Mark.STRUCK, Mark.SHOT));
        g.worn.put(Mark.Place.HORNS, Mark.SHOT);
        Kid kid = s.kid(g);
        s.waits(Mark.STRUCK, true, 0);
        s.check(Lick.licks(s.p, kid), "it should lick");
        boolean[] seen = new boolean[1];
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected()) return;
            if (kid.playing() == Kid.Act.FLARE) seen[0] |= kid.worn(Mark.Place.HORNS) == Mark.STRUCK;
            if (Lick.licking(kid)) return;
            s.check(seen[0] && kid.worn(Mark.Place.HORNS) == Mark.SHOT && g.worn.get(Mark.Place.HORNS) == Mark.SHOT, "the one it had again should be seen as it swells, and then what was chosen");
            s.done();
        });
    }

    /** One hop is led, and while they walk about it waits for more. */
    private static void still(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        Kid kid = s.kid(s.goat(s.p));
        s.stands(s.p, s.post.offset(1, -1, 1));
        Follow.Game game = Follow.starts(s.p, kid, false);
        int[] since = new int[1];
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected() || !s.p.onGround()) return;
            s.check(!game.over, "the game shouldn't end");
            if (since[0] == 0 && helper.getTick() % 8 == 0 && game.phase == Follow.Phase.FOLLOWS && game.run.next < game.run.route.size()) jumps(s, game.run.route.get(game.run.next));
            if (since[0] == 0 && game.phase == Follow.Phase.WATCHES && game.next.isEmpty() && helper.getTick() % 8 == 0) {
                BlockPos on = Follow.support(s.p);
                for (BlockPos q : List.of(on.offset(2, 0, 0), on.offset(-2, 0, 0))) if (Perches.stands(s.level, q)) {
                    jumps(s, q);
                    since[0] = 1;
                    return;
                }
            }
            if (since[0] == 0) return;
            since[0]++;
            if (since[0] > 5 && since[0] < 120) s.p.snapTo(s.p.position().add(since[0] % 2 == 0 ? 0.1 : -0.1, 0, 0));
            if (since[0] == 119) s.check(game.phase == Follow.Phase.WATCHES && game.led.size() == 1, "it should wait while they're walking about, and it's at " + game.phase + " with " + game.led);
            if (since[0] > 160 && game.phase != Follow.Phase.WATCHES) s.done();
        });
    }

    private static void lick(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        s.waits(Mark.FELL, false, 5);
        s.waits(Mark.STRUCK, true, 0);
        Uses.uses(s.p, kid, true);
        s.check(Lick.licking(kid), "it should lick, whatever's in hand");
        s.check(!Lick.licks(s.p, kid), "and not twice at once");
        int pops = Lick.LICKS + Lick.POPS;
        helper.runAfterDelay(pops - 6, () -> {
            s.check(g.carried.isEmpty() && Kept.waits(s.p, Mark.STRUCK), "nothing before it pops");
            s.check(kid.playing() == Kid.Act.SHIVER_POP, "it should be shivering, and it's " + kid.playing());
        });
        // A few ticks over, in case it was in the air.
        helper.runAfterDelay(LICKED + 40, () -> {
            s.check(g.carried.equals(Set.of(Mark.STRUCK)), "the worst should be taken, and it has " + g.carried);
            s.check(g.worn.get(Mark.Place.HORNS) == Mark.STRUCK && g.lead == Mark.Place.HORNS.ordinal() && kid.worn(Mark.Place.HORNS) == Mark.STRUCK, "it should be worn, and lead");
            s.check(Kept.marks(s.p).equals(List.of(Mark.FELL)), "the other still waits");
            s.check(!Lick.licking(kid) && kid.heldBy() == null, "it should be let go");
            s.done();
        });
    }

    private static void once(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        g.carried.add(Mark.SHOT);
        g.worn.put(Mark.Place.HORNS, Mark.SHOT);
        g.lead = Mark.Place.HORNS.ordinal();
        Kid kid = s.kid(g);
        s.waits(Mark.STRUCK, false, 2);
        s.check(Lick.licks(s.p, kid), "it should lick");
        helper.runAfterDelay(LICKED + 40, () -> onceMore(s, g, kid));
    }

    private static void onceMore(Scene s, GoatRecord g, Kid kid) {
        s.check(g.worn.get(Mark.Place.HORNS) == Mark.SHOT && g.carried.contains(Mark.STRUCK), "what it wears is kept, and the new one carried");
        s.waits(Mark.FELL, false, 2);
        s.check(!Lick.licks(s.p, kid), "one lick a homecoming");
        s.p.snapTo(Vec3.atBottomCenterOf(s.post).add(Homecoming.AWAY - 4, 0, 0));
        Homecoming.pass(s.p);
        s.p.snapTo(Vec3.atBottomCenterOf(s.post));
        Homecoming.pass(s.p);
        s.check(!Lick.could(s.p, kid), "that wasn't far enough to have been away");
        s.p.snapTo(Vec3.atBottomCenterOf(s.post).add(Homecoming.AWAY + 4, 0, 0));
        Homecoming.pass(s.p);
        s.p.snapTo(Vec3.atBottomCenterOf(s.post));
        Homecoming.pass(s.p);
        s.check(Lick.could(s.p, kid), "it could again, come home from far off");
        Lick.takes(s.p, kid, g, Mark.FELL, false);
        s.waits(Mark.WEBBED, false, 2);
        Homecoming.pass(s.p);
        s.check(!Lick.could(s.p, kid), "and then not");
        Homecoming.respawned(s.p);
        Homecoming.pass(s.p);
        s.check(Lick.could(s.p, kid), "dying is coming home too");
        s.done();
    }

    private static void again(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        g.carried.add(Mark.FELL);
        g.worn.put(Mark.Place.LEGS, Mark.FELL);
        g.lead = Mark.Place.LEGS.ordinal();
        Kid kid = s.kid(g);
        s.waits(Mark.FELL, true, 0);
        s.waits(Mark.WEBBED, false, 5);
        s.check(Lick.pick(s.p, g) == Mark.WEBBED, "one it hasn't had comes before a worse one it has");
        Kept.taken(s.p, Mark.WEBBED);
        s.check(Lick.licks(s.p, kid), "it licks a repeat");
        helper.runAfterDelay(LICKED + 40, () -> {
            s.check(g.carried.equals(Set.of(Mark.FELL)) && g.worn.size() == 1 && g.lead == Mark.Place.LEGS.ordinal(), "nothing should have changed");
            s.check(Kept.marks(s.p).isEmpty() && kid.heldBy() == null, "but the trouble's gone");
            s.done();
        });
    }

    private static void broken(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        s.waits(Mark.FELL, true, 0);
        s.check(Lick.licks(s.p, kid), "it should lick");
        helper.runAfterDelay(10, () -> s.fold().views.gone(g.id));
        helper.runAfterDelay(30, () -> {
            s.check(Kept.waits(s.p, Mark.FELL) && g.carried.isEmpty() && !Lick.licking(kid), "a goat that goes in the middle takes nothing");
            s.check(Lick.could(s.p, s.kid(g)), "and can still lick");
            s.done();
        });
    }

    // ---- The card ----

    private static void card(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        g.carried.addAll(List.of(Mark.STRUCK, Mark.SHOT, Mark.FELL));
        Kid kid = s.kid(g);
        kid.putAt(s.p.position());
        int horns = Mark.Place.HORNS.ordinal(), legs = Mark.Place.LEGS.ordinal();
        s.check(!Card.leads(s.p, kid, horns), "a bare place can't lead");
        s.check(Card.wears(s.p, kid, horns, Mark.STRUCK.ordinal()) && kid.worn(Mark.Place.HORNS) == Mark.STRUCK && kid.lead() == horns, "its owner can have it wear one, and that shows");
        s.check(!Card.wears(s.p, kid, legs, Mark.WEBBED.ordinal()), "not one it doesn't carry");
        s.check(!Card.wears(s.p, kid, horns, Mark.FELL.ordinal()), "not in the wrong place");
        s.check(!Card.wears(s.p, kid, 9, 0) && !Card.wears(s.p, kid, horns, 99) && !Card.wears(s.p, kid, -1, -1) && !Card.wears(s.p, kid, horns, -7), "nor anything that doesn't exist");
        s.check(Card.wears(s.p, kid, legs, Mark.FELL.ordinal()) && kid.lead() == horns && Card.leads(s.p, kid, legs) && kid.lead() == legs, "another place can lead");
        s.check(Card.wears(s.p, kid, legs, -1) && kid.lead() == horns && g.carried.size() == 3, "taken off, something else leads and nothing's lost");
        s.p.snapTo(s.p.position().add(9, 0, 0));
        s.check(!Card.wears(s.p, kid, horns, Mark.SHOT.ordinal()), "not from nine blocks off");
        s.p.snapTo(kid.position());
        g.old = true;
        s.check(!Card.opens(s.p, kid), "an old goat has no card");
        g.old = false;
        s.done();
    }

    private static void strangers(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        g.carried.addAll(List.of(Mark.STRUCK, Mark.SHOT));
        g.worn.put(Mark.Place.HORNS, Mark.STRUCK);
        g.lead = Mark.Place.HORNS.ordinal();
        g.route.add(s.post);
        g.best = 3;
        Kid kid = s.kid(g);
        ServerPlayer other = s.player();
        kid.putAt(other.position());
        Kept.waits(other, new Kept.Trouble(Mark.FELL, true, 0, 0, false));
        s.check(!Card.opens(other, kid) && !Card.wears(other, kid, Mark.Place.HORNS.ordinal(), Mark.SHOT.ordinal()) && !Card.wears(other, kid, Mark.Place.HORNS.ordinal(), -1) && !Card.leads(other, kid, Mark.Place.HORNS.ordinal()), "a stranger has no card");
        Uses.uses(other, kid, false);
        s.check(!Lick.licking(kid) && !Lick.begins(other, kid), "it licks nothing off a stranger");
        s.check(Follow.starts(other, kid, false) == null, "and a stranger can't play for its record");
        Colours.set(other, 7, 8, 9);
        s.check(g.carried.size() == 2 && g.worn.get(Mark.Place.HORNS) == Mark.STRUCK && g.lead == Mark.Place.HORNS.ordinal() && g.route.equals(List.of(s.post)) && g.best == 3 && g.blanket[0] == 1, "nothing about it should have changed");
        s.done();
    }

    private static void colours(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        Colours.asked(s.p, 0xFF112233, 0x01445566, 0x778899);
        s.check(kid.band(0) == 0x112233 && kid.band(1) == 0x445566 && kid.band(2) == 0x778899, "only the colour is kept, and it shows");
        Colours.asked(s.p, 1, 1, 1);
        s.check(g.blanket[0] == 0x112233, "not twice in a moment");
        GoatRecord later = s.goat(s.p);
        Colours.pass(s.p);
        s.check(later.blanket[2] == 0x778899, "a later goat has them too");
        s.done();
    }

    // ---- Follow ----

    private static HopKind kind(int x, int y, int z, BlockPos before) {
        return HopKind.of(new BlockPos(5, 64, 5), new BlockPos(5 + x, 64 + y, 5 + z), before);
    }

    private static void hops(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos east = new BlockPos(2, 0, 0);
        s.check(kind(2, 0, 0, null) == HopKind.PLAIN && kind(2, -1, 0, east) == HopKind.PLAIN && kind(3, 0, 0, null) == HopKind.PLAIN, "short, flat and straight is plain");
        s.check(kind(1, 1, 0, null) == HopKind.UP, "up one is up");
        s.check(kind(4, 0, 0, null) == HopKind.LONG, "a gap of three is long");
        s.check(kind(1, -2, 0, null) == HopKind.DROP, "down two is a drop");
        s.check(kind(0, 0, 2, east) == HopKind.TWIST && kind(-2, 0, 0, east) == HopKind.TWIST && kind(2, 0, 1, east) == HopKind.PLAIN, "a quarter turn is a twist");
        s.check(kind(0, -2, 4, east) == HopKind.DROP && kind(0, 1, 4, east) == HopKind.UP && kind(0, 0, 4, east) == HopKind.LONG, "drop, then up, then long, then twist");
        s.done();
    }

    private static void flubs(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        int[] is = {1, 1, 1, 2, 2, 2, 3, 0, 0};
        for (int k = 0; k < is.length; k++) {
            int flub = HopKind.LONG.tries(g);
            s.check(flub == is[k], "try " + (k + 1) + " should be " + is[k] + " and is " + flub);
        }
        s.check(HopKind.PLAIN.tries(g) == 0 && g.practised.size() == is.length && g.tries[0] == 0, "a plain one is never flubbed, and teaches it nothing");
        s.check(HopKind.UP.tries(g) == 1, "each kind is learnt by itself");
        s.check(HopKind.lands(0) && HopKind.lands(3) && !HopKind.lands(1) && !HopKind.lands(2), "a stumble still counts");
        s.done();
    }

    private static void forty(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        HopKind.UP.tries(g);
        for (int k = 0; k < 39; k++) HopKind.LONG.tries(g);
        s.check(g.practised.size() == 40 && g.practised.getFirst() == HopKind.UP.ordinal(), "forty are remembered");
        HopKind.TWIST.tries(g);
        s.check(g.practised.size() == 40 && g.practised.getFirst() == HopKind.LONG.ordinal() && g.practised.getLast() == HopKind.TWIST.ordinal(), "and the oldest goes first");
        s.done();
    }

    private static final BlockPos A = new BlockPos(0, 65, 0), B = new BlockPos(3, 65, 0), C = new BlockPos(6, 66, 0), GRASS = new BlockPos(1, 64, 0);

    private static void miss(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        g.best = 2;
        Follow.Run run = new Follow.Run(List.of(A, B, C));
        s.check(run.stands(GRASS, false, false) == Follow.Run.Step.NOTHING && run.clean, "the ground before the start is no matter");
        s.check(run.stands(A, false, true) == Follow.Run.Step.NEXT, "the first");
        s.check(run.stands(C, false, false) == Follow.Run.Step.NOTHING, "walking over a flat one isn't a wrong one");
        s.check(run.stands(C, true, true) == Follow.Run.Step.MISS, "the third before the second is");
        s.check(!Follow.notches(g, run) && g.best == 2, "and the record stays");
        s.done();
    }

    private static void notch(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        Follow.Run walked = new Follow.Run(List.of(A, B, C));
        walked.stands(A, true, true);
        walked.stands(GRASS, true, false);
        walked.stands(B, true, true);
        s.check(walked.stands(C, true, true) == Follow.Run.Step.DONE && !walked.clean && !Follow.notches(g, walked) && g.best == 0, "by the ground it's followed, but there's no notch");
        Follow.Run stepped = new Follow.Run(List.of(A, B));
        stepped.stands(A, true, true);
        s.check(stepped.stands(B, false, true) == Follow.Run.Step.DONE && !Follow.notches(g, stepped), "nor for one walked onto");
        Follow.Run same = new Follow.Run(List.of(A, B, A));
        for (BlockPos at : same.route) same.stands(at, true, true);
        s.check(same.next == 3 && !Follow.notches(g, same), "nor for the same one twice");
        Follow.Run clean = new Follow.Run(List.of(A, B, C));
        for (BlockPos at : clean.route) clean.stands(at, true, true);
        s.check(Follow.notches(g, clean) && g.best == 3 && !Follow.notches(g, clean), "a clean one cuts a notch, once");
        s.done();
    }

    /** Leaves the ground by a jump, and comes down somewhere else a little later. */
    static void jumps(Scene s, BlockPos to) {
        jumps(s, s.p, to);
    }

    static void jumps(Scene s, ServerPlayer p, BlockPos to) {
        p.jumpFromGround();
        p.setOnGround(false);
        s.helper.runAfterDelay(3, () -> {
            p.snapTo(Vec3.atBottomCenterOf(to.above()));
            p.setOnGround(true);
        });
    }

    /** A wrong perch has the same route led again, and one that's been broken is nobody's mistake. */
    private static void mistakes(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos a = s.post.offset(2, 0, 0), b = s.post.offset(4, 0, 0), c = s.post.offset(6, 0, 0), spare = s.post.offset(4, 0, 2);
        for (BlockPos at : List.of(a, b, c, spare)) s.block(at);
        GoatRecord g = s.goat(s.p);
        g.route.addAll(List.of(a, b, c));
        g.best = 3;
        Kid kid = s.kid(g);
        Follow.Game game = Follow.starts(s.p, kid, false);
        int[] did = {0};
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected() || !s.p.onGround() || helper.getTick() % 8 != 0) return;
            s.check(!game.over, "the game shouldn't end");
            if (game.phase != Follow.Phase.FOLLOWS || !game.next.isEmpty()) return;
            switch (did[0]++) {
                case 0 -> {
                    s.check(game.route.equals(List.of(a, b, c)), "it should lead what they've proved, and it leads " + game.route);
                    jumps(s, a);
                }
                case 1 -> {
                    s.check(game.run.next == 1, "they should be on the first");
                    jumps(s, c);
                }
                case 2 -> {
                    s.check(game.run.next == 0 && game.route.equals(List.of(a, b, c)) && g.best == 3 && g.route.equals(List.of(a, b, c)), "after a miss it's the same again, and the record's as it was");
                    s.level.setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
                }
                default -> {
                    if (game.route.contains(b)) return;
                    s.check(game.route.size() >= 2 && !game.route.contains(b) && g.best == 3, "a broken one is changed for another or left out: " + game.route);
                    s.done();
                }
            }
        });
    }

    /** A whole round, by somebody who follows perfectly and then leads one hop. */
    private static void follow(GameTestHelper helper) {
        Scene s = new Scene(helper);
        for (int x = -6; x <= 6; x += 2) for (int z = -6; z <= 6; z += 2) if (x != 0 || z != 0) s.block(s.post.offset(x, 0, z));
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        s.p.snapTo(Vec3.atBottomCenterOf(s.post.offset(1, 0, 1)));
        Follow.Game game = Follow.starts(s.p, kid, false);
        s.check(game != null && kid.heldBy() == game, "it should lead");
        s.check(Follow.starts(s.p, kid, false) == null, "one game at a time");
        int[] step = {0};
        boolean[] led = {false};
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected() || !s.p.onGround()) return;
            s.check(!game.over, "the game shouldn't end by itself, in " + game.phase + " with " + game.route);
            if (helper.getTick() < 5 || helper.getTick() % 8 != 0) return;
            if (!led[0] && game.phase == Follow.Phase.FOLLOWS && game.run.next < game.run.route.size()) {
                if (step[0] == 0) s.check(game.route.size() == 2, "two perches the first time");
                step[0]++;
                jumps(s, game.run.route.get(game.run.next));
            } else if (game.phase == Follow.Phase.WATCHES && !led[0] && game.next.isEmpty()) {
                s.check(g.best == 2 && g.route.size() == 2, "a clean run of two should be a notch, and best is " + g.best);
                led[0] = true;
                // A long one: a plain hop teaches it nothing.
                BlockPos on = Follow.support(s.p), to = null;
                for (BlockPos q : BlockPos.betweenClosed(on.offset(-4, 0, -4), on.offset(4, 0, 4)))
                    if (HopKind.gap(on, q) >= 3 && Perches.stands(s.level, q) && Perches.hops(s.level, on, q) && Perches.within(q, s.post, Follow.FOLD)) to = q.immutable();
                s.check(to != null, "there should be a long hop from " + on);
                jumps(s, to);
            }
            if (led[0] && !g.practised.isEmpty() && game.phase == Follow.Phase.FOLLOWS) {
                s.check(game.route.size() >= 3 && new HashSet<>(game.route).size() == game.route.size(), "it should have added one of its own: " + game.route);
                s.check(java.util.Arrays.stream(g.tries).sum() == 1, "it should have copied one hop");
                Follow.stops(kid);
                s.check(kid.heldBy() == null && Follow.game(s.p) == null, "stopped, it's let go");
                s.done();
            }
        });
    }

    /** It comes when it may, counts for nothing in the flock, leads six perches, and goes when they've all been jumped. */
    private static void old(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        s.kid(g);
        s.p.snapTo(Vec3.atBottomCenterOf(s.post.offset(1, 0, 1)));
        s.check(OldGoat.route(s.level, s.post, 200) == null, "there aren't two hundred perches here");
        for (int x = -6; x <= 6; x += 2) for (int z = -6; z <= 6; z += 2) if (x != 0 || z != 0) s.block(s.post.offset(x, 0, z));
        s.check(OldGoat.comes(s.fold(), s.p, g.post) && !OldGoat.comes(s.fold(), s.p, g.post), "it should come, once");
        GoatRecord old = OldGoat.of(s.fold(), s.p.getUUID());
        s.check(old.route.size() == OldGoat.FIRST && new HashSet<>(old.route).size() == OldGoat.FIRST, "six different perches, and it has " + old.route);
        s.check(s.fold().of(s.p.getUUID()).equals(List.of(g)), "it's none of the flock");
        g.best = 9;
        s.check(OldGoat.length(old, 9) == 10 && OldGoat.length(null, 0) == OldGoat.FIRST, "one more than their best");
        helper.runAfterDelay(130, () -> {
            Kid kid = OldGoat.body(s.p);
            s.check(kid != null && kid.old() && !Lick.could(s.p, kid) && !Card.opens(s.p, kid), "it should be here, and have no card");
            Follow.Game game = Follow.starts(s.p, kid, false);
            s.check(game != null && game.route.equals(old.route), "it should lead its own route, all of it: " + (game == null ? "no game, held by " + kid.heldBy() + ", with " + Follow.game(s.p) : game.route + " of " + old.route + " from " + kid.standing()));
            Follow.stops(kid);
            g.best = 0;
            OldGoat.beaten(s.fold(), old, kid, s.p);
            s.check(old.post == null && g.best == 0 && OldGoat.length(old, 0) == OldGoat.FIRST + OldGoat.MORE, "beaten, it goes, and the next is two longer");
            s.check(!OldGoat.again(old, OldGoat.FIRST) && OldGoat.again(old, OldGoat.FIRST + 1), "matching the route it was beaten on isn't enough to bring it back");
        });
        helper.runAfterDelay(560, () -> {
            s.check(s.fold().views.kid(old.id) == null, "it should have gone");
            s.done();
        });
    }

    /** With somebody else when its owner rests: it goes off first and is never in two places. */
    private static void bounds(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        g.floor = darktorch.abyss.AbyssMap.BINAH;
        s.fold().views.bounds(g);
        s.check(!kid.isRemoved() && s.fold().views.kid(g.id) == kid, "it shouldn't just vanish");
        helper.runAfterDelay(40, () -> s.check(kid.isRemoved() || kid.position().distanceTo(Vec3.atBottomCenterOf(s.post)) > 4, "it should be bounding off, and is at " + kid.position()));
        helper.runAfterDelay(300, () -> {
            s.check(kid.isRemoved() && s.fold().views.kid(g.id) == null, "it should have gone");
            s.done();
        });
    }

    /** One to a floor, nobody's, at a camp like any other, with the same route each time. A goat that meets it has a bead for it once, and whoever beats it is taught its trick. */
    private static void elder(GameTestHelper helper) {
        Scene s = new Scene(helper);
        int last = OldGoat.FIRST;
        for (int floor : List.of(AbyssMap.CHOKMAH, AbyssMap.BINAH, AbyssMap.CHESED, AbyssMap.GEVURAH, AbyssMap.TIFERET, AbyssMap.NETZACH, AbyssMap.HOD, AbyssMap.YESOD)) {
            int length = Elders.length(Flourish.of(floor));
            s.check(Floors.CAMPED.contains(floor) && length > last, "a longer route on floor " + floor + " than above it");
            last = length;
        }
        s.check(Elders.of(s.fold(), AbyssMap.MALKUTH) == null && Elders.of(s.fold(), AbyssMap.DAAT) == null, "none where there are no camps");
        for (int x = -6; x <= 6; x += 2) for (int z = -6; z <= 6; z += 2) if (x != 0 || z != 0) s.block(s.post.offset(x, 0, z));
        s.set.add(s.post);
        s.level.setBlockAndUpdate(s.post, darktorch.abyss.AbyssBlocks.VIGIL_LAMP.get().defaultBlockState());
        s.p.snapTo(Vec3.atBottomCenterOf(s.post.offset(1, 0, 1)));
        Floors.standIn = new Floors.StandIn(s.level, new AABB(s.post).inflate(50), AbyssMap.CHOKMAH);
        GoatRecord g = s.goat(s.p);
        s.fold().send(g, AbyssMap.CHOKMAH);
        GoatRecord old = Elders.of(s.fold(), AbyssMap.CHOKMAH);
        s.check(old.old && old.worn.containsValue(Mark.CHOKMAH) && s.fold().of(s.p.getUUID()).equals(List.of(g)), "it wears its floor's mark, and is nobody's");
        for (int k = 0; k < Elders.WAITS + 3; k++) s.fold().views.pass(s.server);
        Kid own = Lick.body(s.fold(), g.id), elder = OldGoat.body(s.p);
        s.check(own != null && elder != null && elder.of().equals(old.id), "somebody's own goat and the old one should both be at the camp, and there are " + own + " and " + elder);
        List<BlockPos> route = List.copyOf(old.route);
        s.check(route.size() == Elders.SHORTEST && laid(s, old) && old.route.equals(route), "the same route every time: " + route + " and " + old.route);
        s.check(g.beads.isEmpty(), "it has no bead until it's home");
        s.fold().call(g);
        s.check(g.beads.equals(List.of(-1)), "one bead of bone, and it has " + g.beads);
        s.fold().send(g, AbyssMap.CHOKMAH);
        for (int k = 0; k < 3; k++) s.fold().views.pass(s.server);
        s.fold().call(g);
        s.check(g.beads.size() == 1, "and never another from the same one");
        s.check(!Card.opens(s.p, elder) && !Lick.could(s.p, elder) && s.fold().tricks(g).isEmpty(), "no card, no lick, and nothing taught yet");
        Follow.Game game = Follow.starts(s.p, elder, false);
        s.check(game != null && game.route.equals(route), "it should lead whoever's there: " + (game == null ? "no game" : game.route));
        Follow.stops(elder);
        OldGoat.beaten(s.fold(), old, elder, s.p);
        s.check(s.fold().tricks(g).equals(List.of(Flourish.SPIN)), "beaten, it teaches its trick: " + s.fold().tricks(g));
        var saved = Fold.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, Fold.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, s.fold()).getOrThrow()).getOrThrow();
        s.check(saved.tricks(g).equals(List.of(Flourish.SPIN)) && !saved.get(g.id).meets(AbyssMap.CHOKMAH), "and that's saved, and whom it has met");
        helper.succeedWhen(() -> {
            helper.assertTrue(s.fold().views.kid(old.id) == null, "it should go when it's beaten");
            s.fold().views.pass(s.server);
            boolean back = s.fold().views.kid(old.id) != null;
            s.fold().forget(old.id);
            s.clear();
            helper.assertTrue(!back, "it shouldn't come again on the same dive");
        });
    }

    private static boolean laid(Scene s, GoatRecord old) {
        for (int k = 0; k <= Elders.WAITS; k++) if (Elders.lays(s.fold(), old, s.level, s.post)) return true;
        return false;
    }

    /** Every one of them ends on the block a plain hop would have ended on. */
    private static void tricks(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        kid.hold(s);
        kid.flourishes();
        BlockPos ground = s.post.offset(1, -1, 0), high = s.post.offset(3, 0, 0);
        s.block(high);
        kid.putAt(Vec3.atBottomCenterOf(ground.above()));
        int[] at = {0};
        helper.onEachTick(() -> {
            if (at[0] < 0 || kid.busy() || !kid.onGround()) return;
            int n = at[0]++, f = n / 2;
            BlockPos to = n % 2 == 0 ? high : ground;
            if (n > 0) s.check(kid.position().distanceTo(Hop.top(s.level, n % 2 == 1 ? high : ground)) < 0.01, Flourish.values()[(n - 1) / 2] + " should end on its block, and ended at " + kid.position());
            if (f == Flourish.values().length) {
                at[0] = -1;
                s.done();
                return;
            }
            if (n % 2 == 0) {
                s.fold().learns(s.p.getUUID(), Flourish.values()[f]);
                s.check(s.fold().tricks(g).size() == f + 1, "it should know one more");
            }
            s.check(tries(kid, to, Flourish.values()[f]), Flourish.values()[f] + " should take it to " + to);
        });
    }

    private static boolean tries(Kid kid, BlockPos to, Flourish f) {
        for (int k = 0; k < 400; k++) {
            kid.flourishes();
            if (kid.next() == f) break;
        }
        return kid.next() == f && kid.hop(to, 0) && kid.trick() == f;
    }

    /** The seven horns and the seven eyes are only for one that has carried all ten, and they're no marks. */
    private static void seven(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        g.carried.add(Mark.STRUCK);
        g.carried.addAll(java.util.EnumSet.range(Mark.CHOKMAH, Mark.YESOD));
        Kid kid = s.kid(g);
        kid.putAt(s.p.position());
        int horns = Mark.Place.HORNS.ordinal(), eyes = Mark.Place.EYES.ordinal(), fleece = Mark.Place.FLEECE.ordinal();
        s.check(!Card.wears(s.p, kid, horns, GoatNet.LADEN) && !Card.wears(s.p, kid, eyes, GoatNet.LADEN) && !g.ladenHorns && !g.ladenEyes, "nine floors aren't enough");
        g.carried.add(Mark.MALKUTH);
        s.check(!Card.wears(s.p, kid, fleece, GoatNet.LADEN) && !Card.wears(s.p, kid, Mark.Place.LEGS.ordinal(), GoatNet.LADEN), "there's no such fleece or legs");
        s.check(Card.wears(s.p, kid, horns, Mark.STRUCK.ordinal()) && Card.wears(s.p, kid, horns, GoatNet.LADEN) && kid.ladenHorns() && !kid.ladenEyes() && kid.worn(Mark.Place.HORNS) == Mark.STRUCK && kid.lead() == horns, "it wears them over its mark, which leads as it did");
        s.check(Card.wears(s.p, kid, horns, -1) && !kid.ladenHorns() && kid.worn(Mark.Place.HORNS) == Mark.STRUCK && Card.wears(s.p, kid, horns, -1) && g.worn.isEmpty(), "they come off first, and then the mark");
        s.check(Card.wears(s.p, kid, eyes, GoatNet.LADEN) && kid.ladenEyes() && g.worn.isEmpty() && Card.wears(s.p, kid, eyes, Mark.YESOD.ordinal()) && !kid.ladenEyes() && kid.worn(Mark.Place.EYES) == Mark.YESOD, "choosing a mark puts the seven eyes away");
        ServerPlayer other = s.player();
        other.snapTo(kid.position());
        s.check(!Card.wears(other, kid, horns, GoatNet.LADEN), "nobody else can");
        s.check(g.carried.size() == 11 && Mark.values().length == 26, "nothing's counted for it");
        s.done();
    }

    private static void uses(ServerPlayer p, Kid kid, ItemStack held, boolean sneaks) {
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
        p.setShiftKeyDown(sneaks);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract(p, net.minecraft.world.InteractionHand.MAIN_HAND, kid, Vec3.ZERO));
        p.setShiftKeyDown(false);
    }

    /** The brush, a written name tag, its own thread and sneaking keep their own jobs. With anything else in hand it licks if it may, says yes to a game it's asking for, and only munches if there's neither (goat spec, R149). */
    private static void held(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.perches();
        GoatRecord g = s.goat(s.p);
        g.name = "Goat 1";
        Kid kid = s.kid(g);
        kid.hold(s);
        ItemStack tag = new ItemStack(net.minecraft.world.item.Items.NAME_TAG);
        tag.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Biscuit"));
        ItemStack thread = new ItemStack(Scapegoats.THREAD.get());
        thread.set(Scapegoats.OF.get(), g.id);
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected() || helper.getTick() < 10 || kid.busy() || !kid.onGround()) return;
            s.p.snapTo(kid.position().add(1, 0, 0));
            kid.release(s);
            Follow.Game game = Follow.starts(s.p, kid, true);
            s.check(game != null && game.phase == Follow.Phase.OFFERS, "it should be asking");
            for (ItemStack own : List.of(new ItemStack(net.minecraft.world.item.Items.BRUSH), thread)) {
                uses(s.p, kid, own, false);
                s.check(game.phase == Follow.Phase.OFFERS && Follow.game(kid) == game, own + " has its own job");
            }
            uses(s.p, kid, new ItemStack(net.minecraft.world.item.Items.IRON_SWORD), true);
            s.check(game.phase == Follow.Phase.OFFERS && Follow.game(kid) == game, "sneaking opens the page, and no more");
            uses(s.p, kid, tag, false);
            s.check(g.name.equals("Biscuit") && game.phase == Follow.Phase.OFFERS, "a name tag names it, and no more");
            uses(s.p, kid, new ItemStack(net.minecraft.world.item.Items.IRON_SWORD), false);
            s.check(game.phase == Follow.Phase.LEADS, "with a sword in hand it's a yes");
            Follow.stops(kid);
            game = Follow.starts(s.p, kid, true);
            uses(s.p, kid, ItemStack.EMPTY, false);
            s.check(game != null && game.phase == Follow.Phase.LEADS, "and so with nothing in it");
            Follow.stops(kid);
            // A trouble waiting comes before the asking, whatever is in hand.
            s.waits(Mark.FELL, true, 0);
            game = Follow.starts(s.p, kid, true);
            uses(s.p, kid, new ItemStack(net.minecraft.world.item.Items.TORCH), false);
            s.check(game != null && Lick.licking(kid) && Follow.game(kid) == null, "it licks before it plays");
            s.done();
        });
    }

    private static void chooses(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        Kid kid = s.kid(g);
        kid.putAt(s.p.position());
        ServerPlayer other = s.player();
        int pose = Flourish.POSE.ordinal();
        Tricks all = Tricks.of(s.server);
        s.check(!Card.ends(s.p, kid, pose) && all.chosen(g.id) == null, "it hasn't been taught that");
        s.fold().learns(s.p.getUUID(), Flourish.POSE);
        s.fold().learns(s.p.getUUID(), Flourish.BACKFLIP);
        s.check(Tricks.bits(s.fold().tricks(g)) == (1 << pose | 1 << Flourish.BACKFLIP.ordinal()), "the card's told of the two it knows");
        s.check(!Card.ends(other, kid, pose) && !Card.ends(s.p, kid, 99) && !Card.ends(s.p, kid, -2) && all.chosen(g.id) == null, "nobody else chooses, nor what there isn't");
        kid.hold(s);
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected() || helper.getTick() < 10 || kid.busy() || !kid.onGround()) return;
            s.p.snapTo(kid.position());
            kid.release(s);
            s.check(Card.ends(s.p, kid, pose) && all.chosen(g.id) == Flourish.POSE && kid.trick() == Flourish.POSE, "its owner does, and it shows them at once");
            for (int k = 0; k < 30; k++) {
                Tricks.ends(kid);
                s.check(kid.next() == Flourish.POSE, "it ends with that one every time, not " + kid.next());
            }
            s.check(Card.ends(s.p, kid, -1) && all.chosen(g.id) == null, "or any will do again");
            s.done();
        });
    }

    private static void laden(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        g.ladenHorns = true;
        for (Mark m : Mark.values()) {
            if (Flourish.of(GoatRecord.HOME).wears == m) continue;
            s.check(!g.laden(), "not before the last of them");
            g.carried.add(m);
        }
        s.check(g.laden(), "all of them is laden");
        g.carried.clear();
        g.carried.addAll(java.util.EnumSet.range(Mark.CHOKMAH, Mark.YESOD));
        s.check(!g.laden(), "nine floors aren't ten");
        g.carried.add(Mark.MALKUTH);
        Kid kid = s.kid(g);
        s.check(g.laden() && kid.ladenHorns() && !kid.ladenEyes(), "ten are, and it shows what it was told to");
        s.done();
    }

    /** More than sixty-four blocks from the post, or in another world. It isn't forgotten when the same befalls them again at home. */
    private static void far(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p);
        var fall = s.level.damageSources().fall();
        Troubles.hurt(s.p, fall, 20, 0, true);
        s.check(Kept.waits(s.p, Mark.FELL) && !Kept.far(s.p, Mark.FELL), "that was at home");
        s.p.snapTo(Vec3.atBottomCenterOf(s.post).add(Homecoming.AWAY + 2, 0, 0));
        Troubles.hurt(s.p, fall, 20, 3, false);
        s.check(Kept.far(s.p, Mark.FELL) && Kept.of(s.p).waiting().size() == 1 && Kept.of(s.p).waiting().getFirst().died(), "one far off counts as that, and the worse of the two is still what's remembered");
        s.p.snapTo(Vec3.atBottomCenterOf(s.post));
        Troubles.hurt(s.p, fall, 20, 0, true);
        s.check(Kept.far(s.p, Mark.FELL), "another at home doesn't undo it");
        var saved = Kept.CODEC.codec().encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, Kept.of(s.p)).getOrThrow();
        s.check(Kept.CODEC.codec().parse(net.minecraft.nbt.NbtOps.INSTANCE, saved).getOrThrow().equals(Kept.of(s.p)), "it should be saved with them");
        var before = new net.minecraft.nbt.CompoundTag();
        before.putString("mark", Mark.FELL.getSerializedName());
        s.check(!Kept.Trouble.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, before).getOrThrow().far(), "one from before this was thought of was at home");
        g.post = GlobalPos.of(Level.NETHER, s.post);
        Troubles.hurt(s.p, s.level.damageSources().cactus(), 20, 0, true);
        s.check(Kept.far(s.p, Mark.PRICKED), "another world is far off");
        s.done();
    }
}
