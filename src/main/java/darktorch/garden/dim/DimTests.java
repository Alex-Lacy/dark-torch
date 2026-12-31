package darktorch.garden.dim;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.darkness.DarknessField;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Dark Room's game tests (the Dark Room spec, section 15). Registered on a dedicated server that asks for them, and nowhere else. */
final class DimTests {
    private DimTests() {}

    private static final DeferredRegister<MapCodec<? extends GameTestInstance>> TYPES = DeferredRegister.create(Registries.TEST_INSTANCE_TYPE, DarkTorchMod.MODID);

    /** Ticks by which a lamp just placed has been looked at, and its Dim is here and coloured. */
    private static final int SETTLED = 110;
    /** The most ticks a test goes on waiting for a state it needs. Each test may run this much over its own time. */
    private static final int WAITS = 1000;

    static void register(IEventBus modBus) {
        // A development client that is sent tests can't open its own world.
        if (!FMLEnvironment.getDist().isDedicatedServer() || !System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
        TYPES.register("garden_dim_function", () -> Instance.CODEC);
        TYPES.register(modBus);
        modBus.addListener(DimTests::onRegister);
    }

    private static void onRegister(RegisterGameTestsEvent event) {
        add(event, "a_nook_needs_every_wall", 40, DimTests::shape);
        add(event, "a_nook_keeps_its_dark_in", 120, DimTests::light);
        add(event, "nothing_spawns_in_a_nook", 60, DimTests::spawning);
        add(event, "each_lure_brings_its_kind_once", 500, DimTests::arrival);
        add(event, "a_sea_lantern_wants_water", 500, DimTests::water);
        add(event, "feeding_changes_the_belly", 300, DimTests::feeding);
        add(event, "a_knock_leans_your_dim", 700, DimTests::knock);
        add(event, "tag_is_won_in_three_panes", 1500, h -> tagWon(h, 4));
        add(event, "tag_is_won_in_seven_panes", 1500, h -> tagWon(h, 8));
        add(event, "tag_is_lost_on_the_third_miss", 900, DimTests::tagLost);
        add(event, "a_knock_never_breaks_the_glass", 300, DimTests::glass);
        add(event, "a_dim_is_no_living_thing", 40, DimTests::names);
        add(event, "a_full_cell_takes_nothing", 100, DimTests::full);
        add(event, "outlines_wait_side_by_side", 600, DimTests::outlines);
        add(event, "things_go_in_and_out_through_the_glass", 500, DimTests::hands);
        add(event, "a_torch_starts_the_show", 700, DimTests::show);
        add(event, "every_family_has_its_kind", 40, DimTests::families);
        add(event, "a_pair_draws_the_twin", 500, DimTests::pair);
        add(event, "no_lure_is_met_with_silence", 500, DimTests::answers);
        add(event, "dusk_glass_is_made_and_drops_itself", 40, DimTests::made);
        add(event, "the_staging_commands_work", 500, DimTests::commands);
        add(event, "nothing_waits_for_the_page", 600, DimTests::page);
        add(event, "your_dim_is_seated_first", 600, DimTests::seating);
        add(event, "a_nook_is_kept_shut", 400, DimTests::kept);
        add(event, "a_trusted_player_may_tend", 400, DimTests::trusted);
        add(event, "neighbours_act_by_their_builds", 400, DimTests::neighbours);
        add(event, "others_step_back_for_tag", 1500, DimTests::spectators);
        add(event, "anyone_may_open_the_page_and_trust", 40, DimTests::everyone);
        add(event, "a_name_tag_names_a_dim", 300, DimTests::naming);
        add(event, "a_visitor_is_known_after_three_taps", 400, DimTests::visitor);
        add(event, "a_floors_thing_leaves_a_spark", 300, DimTests::spark);
        add(event, "a_spire_wants_height", 300, h -> height(h, Kind.SPIRE, ModBlocks.DARK_END_ROD.get(), Arrivals.HIGH));
        add(event, "a_tear_wants_depth", 300, h -> height(h, Kind.TEAR, ModBlocks.DARK_CRYING_OBSIDIAN.get(), Arrivals.DEEP + 1));
        add(event, "what_the_others_want_can_be_brought", 900, DimTests::brought);
        add(event, "other_things_go_through_the_glass", 200, DimTests::others);
        add(event, "an_outline_minds_your_hand", 400, DimTests::minds);
        add(event, "it_raps_and_a_tap_begins_tag", 600, DimTests::raps);
        add(event, "two_taps_begin_tag", 400, DimTests::doubleTap);
        add(event, "a_tap_each_from_two_players_begins_nothing", 400, DimTests::tapEach);
        add(event, "a_sticky_piston_pulls_no_wall_out", 300, DimTests::pulled);
        add(event, "a_win_gives_the_next_one_tapped_a_build", 1500, DimTests::gift);
        add(event, "joined_nooks_are_the_older_owners", 600, DimTests::joined);
        add(event, "only_the_trusted_join_a_window_on", 600, DimTests::joinsOn);
        add(event, "a_show_keeps_nobody_waiting", 900, DimTests::busyShow);
        add(event, "a_tap_from_the_side_reaches_who_you_see", 300, DimTests::fromTheSide);
        add(event, "tag_ends_a_show", 500, DimTests::showGivesWay);
        add(event, "every_window_answers", 900, DimTests::windows);
        add(event, "a_tap_waits_for_a_hop_to_land", 400, DimTests::inTurn);
        add(event, "an_outline_stays_while_its_lure_stands", 700, DimTests::stays);
        add(event, "a_long_dim_slips_one_cell", 1500, DimTests::slips);
        add(event, "the_first_win_teaches_the_wave", 1500, DimTests::learns);
        add(event, "a_damaged_record_loses_nobody", 60, DimTests::damaged);
        add(event, "your_dim_stays_where_it_was_carried", 700, DimTests::carried);
        add(event, "homes_last_through_a_save", 60, DimTests::homesKept);
        pairTest(event, Kind.GLINT, ModBlocks.DARK_GLOWSTONE.get().defaultBlockState(), ModBlocks.DARK_SEA_LANTERN.get().defaultBlockState());
        pairTest(event, Kind.SOOT, ModBlocks.DARK_CAMPFIRE.get().defaultBlockState(), lit(ModBlocks.DARK_CANDLE.get()));
        pairTest(event, Kind.BELL, ModBlocks.DARK_LANTERN.get().defaultBlockState(), ModBlocks.DARK_COPPER_LANTERN.get().defaultBlockState());
        pairTest(event, Kind.MOSS, ModBlocks.DARK_VERDANT_FROGLIGHT.get().defaultBlockState(), ModBlocks.DARK_SHROOMLIGHT.get().defaultBlockState());
        pairTest(event, Kind.SMOULDER, ModBlocks.DARK_MAGMA_BLOCK.get().defaultBlockState(), ModBlocks.DARK_CAMPFIRE.get().defaultBlockState());
        pairTest(event, Kind.FROST, ModBlocks.DARK_END_ROD.get().defaultBlockState(), ModBlocks.DARK_SEA_LANTERN.get().defaultBlockState());
        pairTest(event, Kind.ECHO_EAR, ModBlocks.DARK_REDSTONE_TORCH.get().defaultBlockState(), ModBlocks.DARK_COPPER_TORCH.get().defaultBlockState());
        pairTest(event, Kind.LUMP, ModBlocks.DARK_JACK_O_LANTERN.get().defaultBlockState(), ModBlocks.DARK_SHROOMLIGHT.get().defaultBlockState());
        pairTest(event, Kind.NEEDLE, ModBlocks.DARK_END_ROD.get().defaultBlockState(), lit(ModBlocks.DARK_CANDLE.get()));
        pairTest(event, Kind.WEEP, ModBlocks.DARK_CRYING_OBSIDIAN.get().defaultBlockState(), ModBlocks.DARK_SOUL_TORCH.get().defaultBlockState());
        add(event, "the_odd_ones_are_the_worlds_own", 500, DimTests::odd);
        add(event, "a_floors_thing_draws_its_deep_kind", 700, DimTests::floorThings);
        add(event, "the_deep_kinds_keep_their_habits", 700, DimTests::habits);
        add(event, "an_abyssal_light_leaves_only_eyes", 500, DimTests::blackout);
        add(event, "a_stranger_sees_only_eyes", 400, DimTests::stranger);
        add(event, "a_friends_dim_is_a_guest", 900, DimTests::guest);
        add(event, "your_dim_rides_in_a_lantern", 700, DimTests::lantern);
        add(event, "seek_ends_when_it_is_found_five_times", 1200, DimTests::seek);
        add(event, "eight_left_alone_make_a_heap", 900, DimTests::heap);
        add(event, "the_first_night_gives_once", 900, DimTests::firstNight);
        add(event, "it_asks_for_seek_after_a_win", 400, DimTests::asksSeek);
        add(event, "a_long_run_is_a_nook_of_sixteen", 500, DimTests::longRun);
        add(event, "tag_grows_harder_with_each_win", 2000, DimTests::harder);
        add(event, "whoever_finishes_a_window_owns_it", 400, DimTests::finished);
        add(event, "a_knock_moves_the_whole_window", 400, DimTests::allJump);
        add(event, "a_short_run_says_why_there_is_no_tag", 500, DimTests::noTag);
        add(event, "tag_goes_to_fresh_panes", 1500, DimTests::fresh);
        add(event, "the_page_tells_what_drew_an_odd_one", 300, DimTests::oddPage);
        if (Drinking.ON) {
            add(event, "one_dim_drinks_a_light_in_twelve_taps", 1200, DimTests::drinks);
            add(event, "play_is_worth_up_to_three_sips", 700, DimTests::worth);
            add(event, "the_first_light_in_is_drunk_first", 500, DimTests::firstIn);
            add(event, "drunk_dark_holds_only_in_a_shut_window", 700, DimTests::shutOnly);
            add(event, "no_dark_light_can_be_got_out", 900, DimTests::heist);
            add(event, "one_windows_light_may_be_anothers_floor", 300, DimTests::stacked);
            add(event, "they_ask_for_the_light_in_your_hand", 500, DimTests::asksLight);
            add(event, "every_ordinary_light_can_be_drunk", 60, DimTests::ordinary);
            add(event, "nothing_is_drunk_by_the_clock_or_with_the_owner_away", 900, DimTests::away);
            add(event, "only_a_window_with_somebody_in_it_takes_a_light", 500, DimTests::taken);
        }
        add(event, "a_light_for_somebody_out_is_answered", 700, DimTests::answersMore);
        add(event, "its_sounds_are_a_friendly_creatures", 300, DimTests::soundGroup);
        add(event, "they_look_at_a_light_in_the_room", 500, DimTests::roomLight);
        add(event, "a_line_lasts_through_a_save", 60, DimTests::line);
        add(event, "no_elder_is_lost_for_want_of_room", 500, DimTests::lineRoom);
        add(event, "a_knack_costs_more_each_time", 40, DimTests::knackPrice);
        add(event, "only_what_the_owner_finishes_counts", 2500, DimTests::finishes);
        if (Drinking.ON) add(event, "a_light_and_a_show_count_for_their_owner", 2500, DimTests::finishesMore);
        if (Drinking.ON) add(event, "a_course_is_read_from_its_cells", 60, DimTests::course);
        add(event, "a_race_is_worth_watching", 40, DimTests::raceRules);
        if (Drinking.ON) add(event, "a_run_is_raced", 1500, DimTests::race);
        add(event, "a_caller_wants_something_the_second_time", 900, DimTests::demands);
        add(event, "two_players_dims_race", 1500, DimTests::raceFriends);
        add(event, "what_it_becomes_is_what_it_did", 40, DimTests::becomes);
        add(event, "it_grows_up_at_a_show", 2000, DimTests::growsUp);
        add(event, "a_flame_is_passed_on_by_a_held_hand", 1500, DimTests::passesOn);
        add(event, "bond_moves_only_on_purpose", 1500, DimTests::bond);
        add(event, "an_elder_teaches_at_a_lectern", 1500, DimTests::school);
        add(event, "the_watch_sees_through_its_own_pane", 700, DimTests::watch);
        add(event, "the_page_shows_how_it_grows", 60, DimTests::raisedPage);
        add(event, "the_raising_commands_work", 700, DimTests::raisingCommands);
        add(event, "near_comes_and_apart_plays", 1200, DimTests::turned);
        add(event, "a_broken_nook_loses_nobody", 1000, DimTests::broken);
    }

    private static int n;

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("garden_dim_" + n++));
        event.registerTest(DarkTorchMod.id("garden_dim_" + name), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks + WAITS, 0, true, Rotation.NONE, false, 1, 1, false, 8), name, body));
    }

    static final class Instance extends GameTestInstance {
        static final MapCodec<Instance> CODEC = MapCodec.unit(() -> {
            throw new UnsupportedOperationException("The Dark Room's game tests are registered in code");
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
            return Component.literal("The Dark Room: " + name);
        }
    }

    // ---- A nook to test in ----

    private static final List<Oddities.Odd> ODD = List.of(new Oddities.Odd(Kind.KNOT, Kind.VEE, Kind.GRIN, Arrivals.Want.MUSHROOM), new Oddities.Odd(Kind.BLOT, Kind.SPIRE, Kind.TEAR, Arrivals.Want.WATER),
            new Oddities.Odd(Kind.HUSH, Kind.CROAK, Kind.COAL, Arrivals.Want.LAVA), new Oddities.Odd(Kind.STRAY, Kind.FAN, Kind.CROWN, Arrivals.Want.SOUL_FLOOR));

    /**
     * What a test does later. Minecraft keeps such things in a hash map that it is walking through as it runs them, so one
     * that asks for another can be lost, or bring the whole test server down; this keeps them in a list of its own.
     */
    private static final class Steps {
        private record Step(int at, Runnable what) {}

        private static final java.util.Map<GameTestHelper, Steps> ALL = new java.util.WeakHashMap<>();
        private final List<Step> steps = new ArrayList<>();
        private int now;

        /** The one a test has, made when it begins: a second room goes on with the first one's. */
        static Steps of(GameTestHelper helper) {
            Steps s = ALL.get(helper);
            if (s != null) return s;
            Steps made = new Steps();
            ALL.put(helper, made);
            helper.onEachTick(made::tick);
            return made;
        }

        void after(int ticks, Runnable what) { steps.add(new Step(now + Math.max(1, ticks), what)); }

        private void tick() {
            now++;
            List<Step> due = new ArrayList<>();
            steps.removeIf(s -> s.at <= now && due.add(s));
            for (Step s : due) s.what.run();
        }
    }

    /** A run of cells from west to east with its glass to the south, in stone, and somebody standing before it. */
    private static final class Room {
        final GameTestHelper helper;
        final ServerLevel level;
        final BlockPos west;
        final int length;
        final ServerPlayer p;
        final Steps steps;
        boolean cleaned;

        Room(GameTestHelper helper, int length) {
            this(helper, length, helper.absolutePos(new BlockPos(1, 4, 0)).getY());
        }

        /** One at a height of its own. */
        Room(GameTestHelper helper, int length, int y) {
            this.helper = helper;
            steps = Steps.of(helper);
            this.length = length;
            level = helper.getLevel();
            west = helper.absolutePos(new BlockPos(1, 4, 0)).atY(y);
            for (int x = (west.getX() - 8) >> 4; x <= (west.getX() + length + 8) >> 4; x++)
                for (int z = (west.getZ() - 16) >> 4; z <= (west.getZ() + 24) >> 4; z++) {
                    level.setChunkForced(x, z, true);
                    level.getChunk(x, z);
                }
            box(Blocks.STONE.defaultBlockState());
            for (int i = 0; i < length; i++) {
                level.setBlock(cell(i), Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(pane(i), DimGarden.DUSK_GLASS.get().defaultBlockState(), 3);
            }
            p = helper.makeMockServerPlayerInLevel();
            p.connection.markClientLoaded();
            p.setGameMode(GameType.SURVIVAL);
            p.getAbilities().instabuild = false;
            Nooks.sawPage(level, p.getUUID());
            // The same in every test world, and no pair another test uses.
            roost().odd = ODD;
            stand(3);
        }

        private void box(BlockState s) {
            for (BlockPos q : BlockPos.betweenClosed(west.offset(-1, -1, -1), west.offset(length, 1, 0))) level.setBlock(q, s, 3);
        }

        BlockPos cell(int i) { return west.east(i); }
        BlockPos pane(int i) { return cell(i).south(); }

        /** Stands them this far out from the middle of the glass. */
        void stand(double out) {
            p.snapTo(new Vec3(west.getX() + length / 2.0, west.getY() - 1, west.getZ() + 2 + out));
        }

        void set(int i, Block b) { level.setBlock(cell(i), b.defaultBlockState(), 3); }

        void hold(ItemStack s) { p.setItemInHand(InteractionHand.MAIN_HAND, s); }

        /** Stands them straight in front of a pane. */
        void face(int i) { p.snapTo(new Vec3(cell(i).getX() + 0.5, p.getY(), west.getZ() + 4)); }

        /** One right click on a pane, as the server hears it. */
        void click(int i, double high) {
            Vec3 at = new Vec3(pane(i).getX() + 0.5, pane(i).getY() + high, pane(i).getZ() + 1);
            p.gameMode.useItemOn(p, level, p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(at, Direction.SOUTH, pane(i), false));
        }

        void click(int i) { click(i, 0.25); }

        void punch(int i, Action action) { p.gameMode.handleBlockBreakAction(pane(i), action, Direction.SOUTH, level.getMaxY(), 0); }

        void punch(int i) { punch(i, Action.START_DESTROY_BLOCK); }

        Roost roost() { return Roost.of(level.getServer()); }
        Household home() { return roost().household(p.getUUID()); }
        Nook nook() { return roost().withCell(level.dimension(), cell(0)); }
        Resident dim(Kind k) { return home().get(k); }

        void check(boolean right, String wrong) {
            if (!right) {
                clean();
                throw helper.assertionException(Component.literal(wrong));
            }
        }

        /** A longer wait is for somebody to arrive or change, so on a slow machine it goes on until they have. */
        void after(int ticks, Runnable what) { steps.after(ticks, ticks < 60 ? what : () -> when(this::quiet, what)); }

        /** Whether no nook here is waiting to be looked at, and nobody is still arriving. */
        private boolean quiet() {
            var looks = roost().looks.get(level.dimension());
            if (looks != null && looks.keySet().stream().anyMatch(q -> q.closerThan(west, 40))) return false;
            for (Nook at : roost().nooksOf(p.getUUID())) {
                if (at.held) continue;
                for (Dim d : Nooks.bodies(level, at)) if (d.steppedBack() || d.is(Dim.OUTLINE) && d.fillTick() != 0) return false;
            }
            return true;
        }

        /** Looks every tick until something holds, and goes on; after a long while it goes on anyway, so that the test's own check says what is wrong. */
        void when(java.util.function.BooleanSupplier ready, Runnable what) { when(ready, what, WAITS); }

        private void when(java.util.function.BooleanSupplier ready, Runnable what, int left) {
            if (left <= 0 || ready.getAsBoolean()) {
                what.run();
                return;
            }
            // Light spreads on another thread, and a test server's ticks don't wait for it.
            java.util.concurrent.locks.LockSupport.parkNanos(2_000_000);
            steps.after(1, () -> when(ready, what, left - 1));
        }

        /** Goes on once the light engine has done everything asked of it so far here. */
        void lit(Runnable what) {
            var done = level.getChunkSource().getLightEngine().waitForPendingTasks(west.getX() >> 4, west.getZ() >> 4);
            when(done::isDone, what);
        }

        int light(BlockPos at) { return level.getBrightness(LightLayer.BLOCK, at); }

        void clean() {
            cleaned = true;
            Nooks.empty(level, roost(), p.getUUID());
            for (Nook at : roost().nooksOf(p.getUUID())) roost().drop(at);
            for (int i = 0; i < length; i++) level.setBlock(pane(i), Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(west.offset(-2, -1, -2), west.offset(length + 1, 2, 5))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            level.getServer().getPlayerList().remove(p);
        }

        void done() {
            clean();
            helper.succeed();
        }
    }

    /** Test 1: each wall is needed; and a cell with a thing in it is still a cell. */
    private static void shape(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        r.check(Nook.find(r.level, r.cell(1)) != null && Nook.find(r.level, r.cell(1)).cells().size() == 3, "three cells should be a nook");
        r.check(Nook.find(r.level, r.cell(1)).cells().getFirst().equals(r.cell(0)), "a run should be counted from its west end");
        record Without(String what, BlockPos at) {}
        for (Without w : List.of(new Without("ceiling", r.cell(1).above()), new Without("floor", r.cell(1).below()), new Without("back", r.cell(1).north()),
                new Without("pane", r.pane(1)), new Without("west end", r.cell(0).west()), new Without("east end", r.cell(2).east()))) {
            BlockState was = r.level.getBlockState(w.at);
            for (Block instead : List.of(Blocks.AIR, Blocks.GLASS, ModBlocks.DARK_GLOWSTONE.get())) {
                r.level.setBlock(w.at, instead.defaultBlockState(), 2);
                r.check(Nook.find(r.level, r.cell(1)) == null, "still a nook with " + instead + " for its " + w.what);
            }
            r.level.setBlock(w.at, was, 2);
            r.check(Nook.find(r.level, r.cell(1)) != null, "no longer a nook with its " + w.what + " put back");
        }
        r.set(1, ModBlocks.DARK_GLOWSTONE.get());
        r.check(Nook.find(r.level, r.cell(0)).cells().size() == 3, "a cell with a lamp in it is still a cell");
        r.set(1, Blocks.OAK_FENCE);
        r.check(Nook.find(r.level, r.cell(0)) == null, "a fence is no cell thing");
        r.done();
    }

    /** Test 2: dark inside, and not a level of light lost in front or behind; plain glass lets it out. */
    private static void light(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        BlockPos front = r.pane(1).south(), behind = r.cell(1).north(2);
        DarknessField field = DarknessField.of(r.level);
        r.level.setBlock(front.south(2), Blocks.GLOWSTONE.defaultBlockState(), 3);
        r.level.setBlock(behind.north(2), Blocks.GLOWSTONE.defaultBlockState(), 3);
        // Each is two blocks from a glowstone.
        r.when(() -> r.light(front) == 13 && r.light(behind) == 13, () -> {
            r.check(r.light(front) == 13 && r.light(behind) == 13, "the room should be lit to begin with, not " + r.light(front) + " and " + r.light(behind));
            r.set(1, ModBlocks.DARK_LANTERN.get());
            r.when(() -> Nook.dark(r.level, r.cell(0)) && Nook.dark(r.level, r.cell(2)), () -> r.lit(() -> {
                r.check(Nook.dark(r.level, r.cell(0)) && Nook.dark(r.level, r.cell(2)), "the cells either side of a dark lantern should be dark");
                r.check(field.at(front) == 0 && field.at(behind) == 0, "darkness got out of a Dusk Glass nook");
                r.check(r.light(front) == 13 && r.light(behind) == 13, "the room lost light to a closed nook");
                r.level.setBlock(r.pane(1), Blocks.GLASS.defaultBlockState(), 3);
                r.when(() -> field.at(front) > 0, () -> {
                    r.check(field.at(front) > 0, "plain glass should let the darkness out, or this test proves nothing");
                    r.level.setBlock(front.south(2), Blocks.AIR.defaultBlockState(), 3);
                    r.level.setBlock(behind.north(2), Blocks.AIR.defaultBlockState(), 3);
                    r.done();
                });
            }));
        });
    }

    /** Test 3: no zombie can spawn in any cell of the longest nook, at midday or at midnight. */
    private static void spawning(GameTestHelper helper) {
        Room r = new Room(helper, Nook.LONGEST);
        r.set(7, ModBlocks.DARK_GLOWSTONE.get());
        r.after(20, () -> {
            var clocks = r.level.getServer().clockManager();
            var clock = r.level.dimensionType().defaultClock().orElseThrow();
            long was = clocks.getInstance(clock).totalTicks();
            List<String> wrong = new ArrayList<>();
            // Within one tick, so that no other test sees the time change.
            for (int time : new int[]{6000, 18000}) {
                clocks.setTotalTicks(clock, time);
                r.level.environmentAttributes().invalidateTickCache();
                r.level.updateSkyBrightness();
                if (r.level.isBrightOutside() != (time == 6000)) wrong.add("the time should have changed to " + time);
                for (int i = 0; i < r.length; i++) if (spawns(r, r.cell(i))) wrong.add("a zombie could spawn in cell " + i + " at " + time);
                if (spawns(r, r.pane(3).above())) wrong.add("a zombie could spawn on top of the glass at " + time);
            }
            BlockState ceiling = r.level.getBlockState(r.cell(2).above());
            r.level.setBlock(r.cell(2).above(), Blocks.AIR.defaultBlockState(), 2);
            if (!spawns(r, r.cell(2))) wrong.add("without its ceiling a dark cell should be open to spawning at midnight, or this test proves nothing");
            r.level.setBlock(r.cell(2).above(), ceiling, 2);
            clocks.setTotalTicks(clock, was);
            r.level.environmentAttributes().invalidateTickCache();
                r.level.updateSkyBrightness();
            r.check(wrong.isEmpty(), String.join("; ", wrong));
            r.done();
        });
    }

    /** Whether a zombie's whole natural check passes somewhere, on any of many tries: it has a chance in it. */
    private static boolean spawns(Room r, BlockPos at) {
        if (!SpawnPlacements.isSpawnPositionOk(EntityTypes.ZOMBIE, r.level, at)) return false;
        for (int i = 0; i < 200; i++)
            if (SpawnPlacements.checkSpawnRules(EntityTypes.ZOMBIE, r.level, net.minecraft.world.entity.EntitySpawnReason.NATURAL, at, r.level.getRandom())) return true;
        return false;
    }

    /** Test 4: a lure brings its kind once, taking it out removes nobody, and the saved record keeps everyone. */
    private static void arrival(GameTestHelper helper) {
        Room r = new Room(helper, 4);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Resident stub = r.dim(Kind.STUB);
            r.check(stub != null && r.home().size() == 1, "a dark torch should bring the Stub");
            r.check(r.nook() != null && r.nook().live() && r.nook().owner().equals(r.p.getUUID()), "the nook should be live, and the player's");
            r.check(stub.body() != null && !stub.body().is(Dim.OUTLINE) && !stub.body().is(Dim.EYES_ONLY), "the Stub should be there and coloured in");
            r.check(r.cell(1).equals(stub.at()), "the Stub should sit beside its lamp");
            r.set(3, ModBlocks.DARK_TORCH.get());
            r.after(SETTLED, () -> {
                r.check(r.home().size() == 1, "a second dark torch should bring nobody");
                r.set(3, ModBlocks.DARK_GLOWSTONE.get());
                r.after(60, () -> {
                    r.check(r.home().size() == 2 && r.dim(Kind.CROWN) != null, "dark glowstone should bring the Crown");
                    r.set(0, Blocks.AIR);
                    r.after(40, () -> {
                        r.check(r.dim(Kind.STUB) != null && r.dim(Kind.STUB).body() != null, "taking its lamp out should remove nobody");
                        r.dim(Kind.STUB).belly(0x123456);
                        r.dim(Kind.STUB).lean(4);
                        Roost again = Roost.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, Roost.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, r.roost()).getOrThrow()).getOrThrow();
                        Household h = again.household(r.p.getUUID());
                        r.check(h.size() == 2 && h.yours().belly() == 0x123456 && h.yours().lean() == 4 && h.yours().stage() == 1, "the record should come back as it was saved");
                        r.check(again.nooksOf(r.p.getUUID()).size() == 1 && again.nooksOf(r.p.getUUID()).getFirst().cells().equals(r.nook().cells()), "the nook should come back too");
                        r.done();
                    });
                });
            });
        });
    }

    /** Test 5: a sea lantern brings an outline; lava doesn't fill it in, water does. */
    private static void water(GameTestHelper helper) {
        Room r = new Room(helper, 4);
        r.set(0, ModBlocks.DARK_SEA_LANTERN.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            r.check(n != null && n.outlines.size() == 1 && n.outlines.getFirst().kind == Kind.FIN && r.home().size() == 0, "a dark sea lantern should bring an outline, not a resident");
            Dim d = n.outlines.getFirst().body();
            r.check(d != null && d.is(Dim.OUTLINE) && d.act() == Dim.MIME && d.actArg() == Arrivals.Want.WATER.mime, "the outline should mime for water");
            r.set(3, Blocks.LAVA_CAULDRON);
            r.after(60, () -> {
                r.check(r.nook().outlines.size() == 1 && r.home().size() == 0, "lava should not fill it in");
                r.set(3, Blocks.WATER_CAULDRON);
                r.after(80, () -> {
                    r.check(r.dim(Kind.FIN) != null && r.nook().outlines.isEmpty(), "water should fill it in");
                    r.check(r.dim(Kind.FIN).body() == d && !d.is(Dim.OUTLINE), "the outline itself should become the Fin");
                    r.done();
                });
            });
        });
    }

    /** Holds the right button on a pane for some ticks, as a client does: a click every four. */
    private static void holdOn(Room r, int pane, int ticks) {
        for (int t = 0; t <= ticks; t += 4) {
            if (t == 0) r.click(pane);
            else r.after(t, () -> r.click(pane));
        }
    }

    /** Test 6: held for 0.8 seconds a food is fed, and one is used; a click only shows it. */
    private static void feeding(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            int before = r.dim(Kind.STUB).belly();
            r.hold(new ItemStack(Items.LAPIS_LAZULI, 5));
            r.click(1);
            r.after(20, () -> {
                r.check(r.p.getMainHandItem().getCount() == 5 && r.dim(Kind.STUB).belly() == before, "a short click should use nothing");
                holdOn(r, 1, 32);
                r.after(40, () -> {
                    r.check(r.p.getMainHandItem().getCount() == 4, "one hold should use one, not " + (5 - r.p.getMainHandItem().getCount()));
                    int blue = Hands.food(new ItemStack(Items.LAPIS_LAZULI));
                    r.check(r.dim(Kind.STUB).belly() == blue && r.dim(Kind.STUB).body().belly() == blue, "the belly should be lapis blue");
                    r.check(Hands.food(new ItemStack(net.minecraft.world.item.Items.STONE)) == -1, "stone is no food");
                    r.done();
                });
            });
        });
    }

    /** Test 7: one lean for each approach, on your Dim's own pane only; whoever comes later takes the build. */
    private static void knock(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Resident stub = r.dim(Kind.STUB);
            r.check(r.cell(1).equals(stub.at()), "the Stub should be behind the second pane");
            r.punch(3);
            r.check(stub.lean() == 0, "a knock on another pane should not lean it");
            r.after(20, () -> {
                r.punch(1);
                r.check(stub.lean() == 1, "a knock on its pane should lean it one toward round");
                r.after(20, () -> {
                    r.punch(1);
                    r.check(stub.lean() == 1, "a second knock in one approach should not count");
                    r.stand(14);
                    r.after(25, () -> {
                        r.stand(2);
                        r.after(25, () -> {
                            r.punch(1);
                            r.check(stub.lean() == 2 && stub.build() == Build.ROUND && stub.body().stage() == 1, "coming back should let one more count, and make it round");
                            r.set(4, ModBlocks.DARK_GLOWSTONE.get());
                            r.after(60, () -> {
                                r.check(r.dim(Kind.CROWN) != null && r.dim(Kind.CROWN).build() == Build.ROUND, "a later arrival should take its build");
                                r.stand(14);
                                r.after(25, () -> {
                                    r.stand(2);
                                    r.after(25, () -> {
                                        r.p.setShiftKeyDown(true);
                                        r.click(r.nook().cells().indexOf(stub.at()));
                                        r.check(stub.lean() == 1, "a crouched tap should lean it one toward long");
                                        r.check(r.dim(Kind.CROWN).build() == Build.ROUND, "the others keep the build they came with");
                                        r.done();
                                    });
                                });
                            });
                        });
                    });
                });
            });
        });
    }

    /** Runs something every tick once a game is on, until it says it is over. */
    private static void play(Room r, BiConsumer<Tag, Integer> tick, Consumer<Tag> over) {
        r.check(Tag.start(r.level, r.nook(), r.p), "Tag should start");
        step(r, r.nook().round, 0, tick, over);
    }

    private static void step(Room r, Tag round, int t, BiConsumer<Tag, Integer> tick, Consumer<Tag> over) {
        r.after(1, () -> {
            if (r.nook().round != round) {
                over.accept(round);
                return;
            }
            tick.accept(round, t);
            step(r, round, t + 1, tick, over);
        });
    }

    /** Test 8, won: the first flare is missed, one tap comes four ticks late, and the seventh catch still wins. */
    private static void tagWon(GameTestHelper helper, int length) {
        Room r = new Room(helper, length);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            List<Integer> flares = new ArrayList<>();
            long[] seen = {0, 0};
            play(r, (g, t) -> {
                BlockPos at = g.flaring();
                if (at == null) {
                    seen[0] = 0;
                    return;
                }
                if (seen[0]++ == 0) {
                    flares.add(g.flareTicks);
                    r.check(r.level.getGameTime() - seen[1] >= Tag.FLARE_APART, "two flares inside a second");
                    seen[1] = r.level.getGameTime();
                }
                // Leave the first one, take the second as late as counts, and the rest at once.
                if (flares.size() == 1) return;
                if (flares.size() == 2 && r.level.getGameTime() - seen[1] < g.flareTicks + Tag.GRACE) return;
                int before = g.catches;
                r.click(r.nook().cells().indexOf(at));
                r.check(g.catches == before + 1, "a tap on the flaring pane should be a catch");
                r.check(g.prints.contains(at), "a catch should leave a print");
            }, g -> {
                r.check(g.field.size() == length - 1, "the field should be " + (length - 1) + " panes, not " + g.field.size());
                r.check(g.catches == Tag.TO_WIN && g.misses == 1, "it should end on the seventh catch, with one miss: " + g.catches + ", " + g.misses);
                r.check(r.home().wins == 1 && r.home().bestFlare > 0, "the win should be remembered");
                for (int i = 1; i < flares.size(); i++) r.check(flares.get(i) <= flares.get(i - 1), "the flare grew longer: " + flares);
                r.check(flares.getFirst() == Tag.FIRST_FLARE && flares.getLast() < Tag.FIRST_FLARE, "the flare should shorten: " + flares);
                r.check(r.home().size() == 1, "a game removes nobody");
                r.done();
            });
        });
    }

    /** Test 8, lost: a wrong pane and two flares let go. */
    private static void tagLost(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            int[] missed = {0};
            play(r, (g, t) -> {
                BlockPos at = g.flaring();
                if (at == null || missed[0] != 0) return;
                missed[0] = 1;
                int wrong = r.nook().cells().indexOf(at) == 2 ? 3 : 2;
                r.click(wrong);
                r.check(g.misses == 1 && g.smears.contains(r.cell(wrong)), "a tap on another pane should be a miss, and leave a smear there");
            }, g -> {
                r.check(g.misses == Tag.TO_LOSE && g.catches == 0, "it should end on the third miss");
                r.check(r.home().size() == 1 && r.home().wins == 0, "losing should cost nothing");
                r.done();
            });
        });
    }

    /** Test 9: only its owner, sneaking, breaks a live nook's pane. */
    private static void glass(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            ServerPlayer other = helper.makeMockServerPlayerInLevel();
            other.connection.markClientLoaded();
            other.snapTo(r.p.position());
            Block glass = DimGarden.DUSK_GLASS.get();
            boolean[] stood = {true};
            for (GameType mode : List.of(GameType.SURVIVAL, GameType.CREATIVE)) {
                for (ServerPlayer p : List.of(r.p, other)) {
                    p.setGameMode(mode);
                    for (boolean sneaks : new boolean[]{false, true}) {
                        if (sneaks && p == r.p) continue;
                        p.setShiftKeyDown(sneaks);
                        for (Action a : List.of(Action.START_DESTROY_BLOCK, Action.STOP_DESTROY_BLOCK)) p.gameMode.handleBlockBreakAction(r.pane(2), a, Direction.SOUTH, r.level.getMaxY(), 0);
                        stood[0] &= r.level.getBlockState(r.pane(2)).is(glass);
                    }
                }
            }
            level(helper).getServer().getPlayerList().remove(other);
            r.check(stood[0], "a left click broke the glass");
            r.p.setGameMode(GameType.CREATIVE);
            r.p.setShiftKeyDown(true);
            r.punch(2);
            r.check(r.level.getBlockState(r.pane(2)).isAir(), "its owner's sneaking click should break it");
            r.done();
        });
    }

    private static ServerLevel level(GameTestHelper helper) {
        return helper.getLevel();
    }

    /** Test 10: a Dim can be no captive or offering, and no name of ours would pass for one. */
    private static void names(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        if (LivingEntity.class.isAssignableFrom(Dim.class)) wrong.add("Dim is a LivingEntity");
        for (var registry : List.of(BuiltInRegistries.BLOCK, BuiltInRegistries.ITEM, BuiltInRegistries.ENTITY_TYPE))
            for (var id : registry.keySet()) if (id.getPath().startsWith("garden_dim_") && id.getPath().contains("ram")) wrong.add(id.toString());
        int seen = 0;
        for (var scan : ModList.get().getAllScanData())
            for (var c : scan.getClasses()) {
                String name = c.clazz().getClassName();
                if (!name.startsWith("darktorch.garden.dim.")) continue;
                seen++;
                if (name.toLowerCase(java.util.Locale.ROOT).contains("ram")) wrong.add(name);
            }
        if (seen == 0) wrong.add("found no class of ours to look at");
        if (!wrong.isEmpty()) throw helper.assertionException(Component.literal(String.join(", ", wrong)));
        helper.succeed();
    }

    /** Test 12: a dark light clicked on a pane whose cell is full goes nowhere. */
    private static void full(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        r.set(1, ModBlocks.DARK_TORCH.get());
        r.after(20, () -> {
            for (boolean sneaks : new boolean[]{false, true}) {
                r.p.setShiftKeyDown(sneaks);
                r.hold(new ItemStack(ModBlocks.DARK_LANTERN.get(), 3));
                r.click(1);
                r.check(r.p.getMainHandItem().getCount() == 3, "a lantern was used up");
                r.check(r.level.getBlockState(r.pane(1).south()).isAir(), "a lantern was placed in the room");
                r.check(r.level.getBlockState(r.cell(1)).is(ModBlocks.DARK_TORCH.get()), "what was in the cell should stay");
            }
            r.done();
        });
    }

    /** Test 13: a second wanting lure leaves the first outline be, and filling the first leaves the second. */
    private static void outlines(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_SEA_LANTERN.get());
        r.after(SETTLED, () -> {
            BlockPos was = r.nook().outlines.getFirst().cell;
            r.set(5, ModBlocks.DARK_SHROOMLIGHT.get());
            r.after(SETTLED, () -> {
                r.check(r.nook().outlines.size() == 2 && r.nook().outlines.getFirst().kind == Kind.FIN && r.nook().outlines.getFirst().cell.equals(was), "the first outline should keep its cell");
                r.check(r.nook().outlines.getLast().body().act() == Dim.MIME && r.nook().outlines.getFirst().body().act() != Dim.MIME, "only the newest should mime");
                r.set(3, Blocks.WATER_CAULDRON);
                r.after(80, () -> {
                    r.check(r.dim(Kind.FIN) != null && r.nook().outlines.size() == 1 && r.nook().outlines.getFirst().kind == Kind.CAP, "filling the first should leave the second");
                    r.set(5, Blocks.AIR);
                    r.after(60, () -> {
                        r.check(r.nook().outlines.isEmpty() && r.home().size() == 1, "an outline should go with its lure, and a resident stay");
                        r.done();
                    });
                });
            });
        });
    }

    /** Section 6's other hands: a lantern hung through the glass, a cauldron filled, a mushroom potted, and all of it taken out again. */
    private static void hands(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.hold(new ItemStack(ModBlocks.DARK_LANTERN.get(), 2));
        r.click(0, 0.2);
        r.check(r.level.getBlockState(r.cell(0)).is(ModBlocks.DARK_LANTERN.get()) && !r.level.getBlockState(r.cell(0)).getValue(LanternBlock.HANGING), "the lower half should stand it");
        r.check(r.p.getMainHandItem().getCount() == 1, "one lantern should be used");
        r.hold(ItemStack.EMPTY);
        r.after(SETTLED, () -> {
            r.check(r.nook() != null && r.nook().outlines.size() == 1 && r.nook().outlines.getFirst().kind == Kind.HOOP, "a standing lantern should bring the Hoop's outline");
            r.p.setShiftKeyDown(true);
            r.click(0);
            r.check(r.level.getBlockState(r.cell(0)).isAir() && r.p.getMainHandItem().is(ModBlocks.DARK_LANTERN.get().asItem()), "the lantern should come out into the hand");
            r.p.setShiftKeyDown(false);
            r.after(10, () -> {
                r.click(0, 0.8);
                r.check(r.level.getBlockState(r.cell(0)).getValue(LanternBlock.HANGING), "the upper half should hang it");
                r.hold(new ItemStack(Items.CAULDRON));
                r.click(3);
                r.hold(new ItemStack(Items.WATER_BUCKET));
                r.click(3);
                r.check(r.level.getBlockState(r.cell(3)).is(Blocks.WATER_CAULDRON) && r.p.getMainHandItem().is(Items.BUCKET), "a bucket should fill the cauldron");
                r.hold(new ItemStack(Items.FLOWER_POT));
                r.click(4);
                r.hold(new ItemStack(Items.RED_MUSHROOM));
                r.click(4);
                r.check(r.level.getBlockState(r.cell(4)).is(Blocks.POTTED_RED_MUSHROOM), "a mushroom should go in the pot");
                r.after(SETTLED, () -> {
                    r.check(r.dim(Kind.HOOP) != null, "hung, the lantern should bring the Hoop");
                    r.hold(ItemStack.EMPTY);
                    r.click(2);
                    // Its own idle would come round while it is at the glass, as it does by chance in play.
                    r.nook().idleAt = r.level.getGameTime() + 32;
                    r.after(45, () -> {
                        r.check(r.cell(2).equals(r.dim(Kind.HOOP).at()) && r.dim(Kind.HOOP).body().act() == Dim.FACE_PRESS, "a tap should call it to the pane");
                        r.done();
                    });
                });
            });
        });
    }

    /** Section 9: a torch set down in the room makes everyone flare in turn, and is still there after. */
    private static void show(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.set(5, ModBlocks.DARK_GLOWSTONE.get());
        r.after(SETTLED + 40, () -> {
            r.check(r.home().size() == 2, "two should live here");
            BlockPos torch = r.pane(3).south();
            r.level.setBlock(torch.below(), Blocks.STONE.defaultBlockState(), 3);
            r.level.setBlock(torch, Blocks.TORCH.defaultBlockState(), 3);
            r.check(r.nook().show != null, "a torch should start the show");
            r.after(200, () -> {
                int a = r.dim(Kind.STUB).body().flareTick(), b = r.dim(Kind.CROWN).body().flareTick();
                r.check(a != 0 && b - a == Show.FLARE_TICKS, "they should flare one after another: " + a + ", " + b);
                r.check(r.nook().show == null && r.level.getBlockState(torch).is(Blocks.TORCH), "the show should end, and leave the torch");
                r.level.setBlock(torch, Blocks.AIR.defaultBlockState(), 3);
                r.done();
            });
        });
    }

    /** Section 12: a nook opened up sends everyone back to the record, and mended, they are home again. Joined to an older one, it is the older one's. */
    private static void broken(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Resident stub = r.dim(Kind.STUB);
            r.level.setBlock(r.pane(2), Blocks.AIR.defaultBlockState(), 3);
            r.after(50, () -> {
                r.check(r.dim(Kind.STUB) == stub && stub.body() == null && stub.at() == null, "with the nook open, the Stub should be in the record only");
                r.level.setBlock(r.pane(2), DimGarden.DUSK_GLASS.get().defaultBlockState(), 3);
                r.after(50, () -> {
                    r.check(stub.body() != null && r.cell(1).equals(stub.at()), "with the glass back, the Stub should be home");
                    // The whole window gone, wall and lamp and all, and built again.
                    r.box(Blocks.AIR.defaultBlockState());
                    for (int i = 0; i < r.length; i++) r.level.setBlock(r.pane(i), Blocks.AIR.defaultBlockState(), 3);
                    r.after(50, () -> {
                    r.check(r.roost().nooksOf(r.p.getUUID()).isEmpty() && r.dim(Kind.STUB) == stub && stub.body() == null, "with the whole window gone, the Stub should be in the record");
                    r.box(Blocks.STONE.defaultBlockState());
                    for (int i = 0; i < r.length; i++) {
                        r.level.setBlock(r.cell(i), Blocks.AIR.defaultBlockState(), 3);
                        r.level.setBlock(r.pane(i), DimGarden.DUSK_GLASS.get().defaultBlockState(), 3);
                    }
                    r.set(0, ModBlocks.DARK_TORCH.get());
                    r.after(SETTLED, () -> {
                    r.check(r.home().size() == 1 && stub.body() != null, "and in a new one, home again");
                    r.level.setBlock(r.cell(2), Blocks.STONE.defaultBlockState(), 3);
                    r.level.setBlock(r.cell(3), ModBlocks.DARK_GLOWSTONE.get().defaultBlockState(), 3);
                    r.after(60, () -> {
                        r.check(r.roost().nooksOf(r.p.getUUID()).size() == 2, "a wall in the middle should make two nooks");
                        r.check(r.dim(Kind.CROWN) != null, "the other half should bring its own");
                        r.level.setBlock(r.cell(2), Blocks.AIR.defaultBlockState(), 3);
                        r.after(60, () -> {
                            r.check(r.roost().nooksOf(r.p.getUUID()).size() == 1 && r.nook().cells().size() == 5, "without it they should be one again");
                            r.check(r.home().size() == 2, "and nobody lost");
                            r.done();
                        });
                    });
                    });
                    });
                });
            });
        });
    }

    /** Section 5.1: every dark light but the fires, waters and singularities draws a kind, all fifteen are drawn, and the abyssal twins draw nobody. */
    private static void families(GameTestHelper helper) {
        java.util.Map<String, Kind> dark = new java.util.HashMap<>();
        for (var held : ModBlocks.BLOCKS.getEntries()) {
            BlockState s = held.get().defaultBlockState();
            if (!Nook.isCellThing(s)) continue;
            if (s.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)) {
                BlockState out = s.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, false);
                if (Arrivals.lure(out) != null) throw helper.assertionException(Component.literal(held.getId() + " draws somebody while it is out"));
                s = s.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, true);
            }
            String id = held.getId().getPath();
            if (id.startsWith("abyssal_")) {
                if (Arrivals.lure(s) != null) throw helper.assertionException(Component.literal(id + " draws somebody"));
                continue;
            }
            if (Arrivals.lure(s) == null) throw helper.assertionException(Component.literal(id + " draws nobody"));
            dark.put(id.substring(5), Arrivals.lure(s));
        }
        if (new java.util.HashSet<>(dark.values()).size() != 15) throw helper.assertionException(Component.literal("the dark lights should draw fifteen kinds: " + dark));
        helper.succeed();
    }

    /** Section 5.2: a dark torch and a dark soul torch near each other draw the Twin as well; soul sand under the soul torch brings the Fork. */
    private static void pair(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.level.setBlock(r.cell(3).below(), Blocks.SOUL_SAND.defaultBlockState(), 3);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.set(3, ModBlocks.DARK_SOUL_TORCH.get());
        r.after(SETTLED + 60, () -> {
            r.check(r.dim(Kind.STUB) != null && r.dim(Kind.FORK) != null, "soul sand under a dark soul torch should bring the Fork");
            r.check(r.dim(Kind.TWIN) != null && r.home().size() == 3, "the two lamps together should bring the Twin");
            java.util.Set<BlockPos> seats = new java.util.HashSet<>();
            for (Resident d : r.home().all()) seats.add(d.at());
            r.check(seats.size() == 3, "each should have a cell to itself");
            r.done();
        });
    }

    /** Section 5, rule 6: a second lamp gets a pleased puff, and a lamp with no room for its Dim gets a shuffle and a pat on the end wall. */
    private static void answers(GameTestHelper helper) {
        Room r = new Room(helper, 4);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            r.set(2, ModBlocks.DARK_TORCH.get());
            r.after(15, () -> {
                r.check(r.dim(Kind.STUB).body().act() == Dim.PUFF, "a second dark torch should get a puff");
                r.set(2, ModBlocks.DARK_GLOWSTONE.get());
                r.after(SETTLED, () -> {
                    r.check(r.home().size() == 2, "there should be room for the Crown");
                    r.set(3, ModBlocks.DARK_JACK_O_LANTERN.get());
                    r.after(16, () -> {
                        r.check(r.dim(Kind.STUB).body().act() == Dim.SHUFFLE, "a lamp with no room should make everyone shuffle up");
                        r.after(20, () -> {
                            r.check(r.dim(Kind.STUB).body().act() == Dim.PAT_WALL, "and the last one pat the end wall");
                            r.check(r.home().size() == 2, "nobody should be lost, and the Grin has no cell");
                            quietNo(r);
                        });
                    });
                });
            });
        });
    }

    /** Section 3: the recipe is there, and a broken pane gives itself. */
    private static void made(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var key = net.minecraft.resources.ResourceKey.create(Registries.RECIPE, DarkTorchMod.id("garden_dim_dusk_glass"));
        if (level.getServer().getRecipeManager().byKey(key).isEmpty()) throw helper.assertionException(Component.literal("Dusk Glass has no recipe"));
        if (level.getServer().getAdvancements().get(DarkTorchMod.id("recipes/garden_dim_dusk_glass")) == null) throw helper.assertionException(Component.literal("nothing shows the recipe"));
        List<ItemStack> drops = Block.getDrops(DimGarden.DUSK_GLASS.get().defaultBlockState(), level, helper.absolutePos(BlockPos.ZERO), null);
        if (drops.size() != 1 || !drops.getFirst().is(DimGarden.DUSK_GLASS_ITEM.get())) throw helper.assertionException(Component.literal("Dusk Glass dropped " + drops));
        helper.succeed();
    }

    /** Section 15: the commands films are staged with. */
    private static void commands(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_TORCH.get());
        Consumer<String> say = c -> r.level.getServer().getCommands().performPrefixedCommand(
                r.p.createCommandSourceStack().withPermission(net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS), "darktorch garden_dim " + c);
        r.after(SETTLED, () -> {
            say.accept("lean -5");
            r.check(r.home().yours().stage() == -2 && r.home().yours().body().stage() == -2, "lean should set your Dim's stage");
            say.accept("give crown");
            say.accept("give grin 1");
            r.check(r.dim(Kind.CROWN) != null && r.dim(Kind.CROWN).body() != null && r.dim(Kind.CROWN).build() == Build.LONG, "give should seat one, with your Dim's build");
            r.check(r.dim(Kind.GRIN).build() == Build.ROUND && !r.dim(Kind.GRIN).at().equals(r.dim(Kind.CROWN).at()), "give with a stage should set the build");
            say.accept("belly grin 2848d8");
            r.check(r.dim(Kind.GRIN).belly() == 0x2848D8 && r.dim(Kind.GRIN).body().belly() == 0x2848D8, "belly should colour one");
            Dim body = r.dim(Kind.CROWN).body();
            say.accept("tag start");
            r.check(Tag.playing(r.nook()), "tag start should start a round");
            for (int floor : new int[]{0, 10, 0}) say.accept("spark " + floor);
            r.check(r.home().yours().sparks == 1 << 10 && r.home().yours().body().sparks() == 1 << 10, "spark should put a spark on and take it off");
            say.accept("clear");
            r.check(r.home().size() == 0 && body.isRemoved(), "clear should empty the household");
            r.after(LONG_ENOUGH, () -> {
                r.check(!r.nook().held && r.dim(Kind.STUB) != null && r.home().size() == 1, "after clear, a lamp still standing should draw its Dim again");
                r.done();
            });
        });
    }

    /** The slow recheck, and an arrival after it. */
    private static final int LONG_ENOUGH = Nooks.LOOK_EVERY + SETTLED;

    /** Section 16.2: your Dim holds up a page now and then until it has been opened, and nothing waits for that. */
    private static void page(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.home().pageSeen = false;
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            Resident stub = r.dim(Kind.STUB);
            Dim d = stub.body();
            waits(r);
            r.after(12, () -> {
                r.check(d.act() == Dim.HOLD_PAGE && n.asking > r.level.getGameTime(), "to somebody new it should first hold up the page, not " + d.act());
                r.click(3);
                r.check(n.asking == 0 && d.act() == Dim.IDLE && stub.at().equals(r.cell(1)), "an empty-handed tap on any pane should open the page and call nobody");
                waits(r);
                r.after(12, () -> {
                    r.check(d.act() == Dim.RAP && n.invited > r.level.getGameTime(), "and then rap, page or no page, not " + d.act());
                    r.click(3);
                    r.check(Tag.playing(n), "and a tap should start Tag");
                    r.stand(30);
                    r.after(5, () -> {
                        r.stand(3);
                        waits(r);
                        r.after(12, () -> {
                            r.check(d.act() == Dim.HOLD_PAGE, "until it has been opened it should come up now and then");
                            BlockPos torch = r.pane(2).south();
                            r.level.setBlock(torch.below(), Blocks.STONE.defaultBlockState(), 3);
                            r.level.setBlock(torch, Blocks.TORCH.defaultBlockState(), 3);
                            r.check(n.show != null && n.asking == 0, "a torch should start the show, page or no page");
                            r.level.setBlock(torch, Blocks.AIR.defaultBlockState(), 3);
                            n.show.stop(r.level);
                            r.check(Seek.start(r.level, n, r.p), "and Seek should start too");
                            r.hold(new ItemStack(Items.BOOK));
                            r.click(1);
                            r.check(r.p.getMainHandItem().getCount() == 1, "the book should not be used up");
                            r.done();
                        });
                    });
                });
            });
        });
    }

    /** As if they had stood there with nothing done long enough for your Dim to ask for something. */
    private static void waits(Room r) {
        r.nook().touched = r.level.getGameTime() - Tag.IDLE_TICKS;
        r.nook().askAgain = r.nook().quietUntil = 0;
    }

    /** With its own lamp gone and every cell wanted, your Dim still has one, and the last to come waits in the record. */
    private static void seating(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.set(4, ModBlocks.DARK_GLOWSTONE.get());
        r.after(SETTLED + 20, () -> {
            r.set(3, ModBlocks.DARK_JACK_O_LANTERN.get());
            r.after(60, () -> {
                // Two open cells; three live here once the glowstone's cell is all that is left between them.
                r.set(0, Blocks.STONE);
                r.set(1, Blocks.STONE);
                r.level.setBlock(r.pane(0), Blocks.STONE.defaultBlockState(), 3);
                r.level.setBlock(r.pane(1), Blocks.STONE.defaultBlockState(), 3);
                r.after(80, () -> {
                    Nook n = r.roost().withCell(r.level.dimension(), r.cell(2));
                    r.check(n != null && n.live() && n.open().size() == 1, "one open cell should be left");
                    r.check(r.cell(2).equals(r.dim(Kind.STUB).at()) && r.dim(Kind.STUB).body() != null, "your Dim should have it");
                    r.check(r.home().size() >= 2 && r.dim(Kind.CROWN) != null && r.dim(Kind.CROWN).at() == null, "the others wait in the record");
                    r.done();
                });
            });
        });
    }

    /** Test 9, the second half: strangers break its walls but not its glass or what is in it, walls gone or not; explosions, pistons and mobs open nothing; its owner may. */
    private static void kept(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            ServerPlayer other = helper.makeMockServerPlayerInLevel();
            other.connection.markClientLoaded();
            other.setGameMode(GameType.SURVIVAL);
            other.snapTo(r.p.position());
            List<BlockPos> parts = List.of(r.pane(1), r.cell(1).above(), r.cell(1).below(), r.cell(1).north(), r.cell(0).west(), r.cell(2).east(), r.cell(0));
            List<BlockState> were = parts.stream().map(r.level::getBlockState).toList();
            boolean walls = true, inside = true;
            for (int i = 1; i <= 5; i++) {
                other.gameMode.destroyBlock(parts.get(i));
                walls &= r.level.getBlockState(parts.get(i)).isAir();
            }
            // Looked at again while it stands open: the glass and the lamp are still not theirs, nor is a cell theirs to fill.
            Nooks.check(r.level, r.roost(), r.nook());
            boolean open = !r.nook().live();
            for (int i : new int[]{0, 6}) {
                other.gameMode.destroyBlock(parts.get(i));
                inside &= r.level.getBlockState(parts.get(i)).equals(were.get(i));
            }
            other.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COBBLESTONE));
            other.gameMode.useItemOn(other, r.level, other.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(r.cell(1)).add(0, 0, -0.5), Direction.SOUTH, r.cell(1).north(2).south(), false));
            for (int i = 1; i <= 5; i++) r.level.setBlock(parts.get(i), were.get(i), 3);
            other.gameMode.useItemOn(other, r.level, other.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(r.cell(1).below()).add(0, 0.5, 0), Direction.UP, r.cell(1).below(), false));
            boolean filled = !r.level.getBlockState(r.cell(1)).isAir();
            Nooks.check(r.level, r.roost(), r.nook());
            r.level.getServer().getPlayerList().remove(other);
            r.check(walls, "a stranger should be able to break the walls");
            r.check(open && inside, "a stranger broke the glass or the lamp");
            r.check(!filled, "a stranger put a block in a cell");
            r.check(r.nook().live(), "mended, it should be live again");

            BlockPos outside = r.pane(1).south(2);
            r.level.setBlock(r.pane(1).south(), Blocks.OAK_PLANKS.defaultBlockState(), 3);
            r.level.explode(null, outside.getX() + 0.5, outside.getY() + 0.5, outside.getZ() + 0.5, 6, Level.ExplosionInteraction.TNT);
            r.check(r.level.getBlockState(r.pane(1).south()).isAir(), "the explosion should break something, or this proves nothing");
            r.check(parts.stream().map(r.level::getBlockState).toList().equals(were), "an explosion opened the nook");

            var zombie = EntityTypes.ZOMBIE.create(r.level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            r.check(!net.neoforged.neoforge.event.EventHooks.onEntityDestroyBlock(zombie, r.pane(1), were.getFirst()), "a mob should not be let break the glass");
            var enderman = EntityTypes.ENDERMAN.create(r.level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            enderman.snapTo(Vec3.atCenterOf(r.pane(1).south(2)));
            r.check(!net.neoforged.neoforge.event.EventHooks.canEntityGrief(r.level, enderman), "an Enderman should take nothing beside a nook");
            enderman.snapTo(Vec3.atCenterOf(r.pane(1).south(20)));
            r.check(net.neoforged.neoforge.event.EventHooks.canEntityGrief(r.level, enderman), "an Enderman far from one may");
            r.check(net.neoforged.neoforge.event.EventHooks.onEntityDestroyBlock(zombie, r.pane(1).south(3), Blocks.STONE.defaultBlockState()), "a mob may break what isn't part of a nook");

            BlockPos piston = r.cell(1).above(2);
            r.level.setBlock(piston, Blocks.PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.piston.PistonBaseBlock.FACING, Direction.DOWN), 3);
            r.level.setBlock(piston.above(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
            // One beside it, pushing a block of its own, to show that they do push here.
            BlockPos free = piston.offset(0, 0, -4);
            r.level.setBlock(free, Blocks.PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.piston.PistonBaseBlock.FACING, Direction.UP), 3);
            r.level.setBlock(free.above(), Blocks.OAK_PLANKS.defaultBlockState(), 3);
            r.level.setBlock(free.below(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
            r.after(10, () -> {
                boolean pushed = r.level.getBlockState(free.above(2)).is(Blocks.OAK_PLANKS), stayed = parts.stream().map(r.level::getBlockState).toList().equals(were);
                for (BlockPos p : BlockPos.betweenClosed(free.below(), piston.above(2))) if (!parts.contains(p)) r.level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                r.check(pushed, "the other piston should push, or this proves nothing");
                r.check(stayed, "a piston moved part of the nook");
                // With its light out it is still a window.
                r.set(0, Blocks.AIR);
                Nooks.check(r.level, r.roost(), r.nook());
                r.check(!r.nook().live(), "without its lamp it should not be live");
                List<BlockState> dark = parts.stream().map(r.level::getBlockState).toList();
                r.level.explode(null, outside.getX() + 0.5, outside.getY() + 0.5, outside.getZ() + 0.5, 6, Level.ExplosionInteraction.TNT);
                r.check(parts.stream().map(r.level::getBlockState).toList().equals(dark), "an explosion opened a window with its light out");
                r.check(!net.neoforged.neoforge.event.EventHooks.onEntityDestroyBlock(zombie, r.pane(1), were.getFirst()), "nor should a mob");
                r.p.gameMode.destroyBlock(r.cell(1).above());
                r.check(r.level.getBlockState(r.cell(1).above()).isAir(), "its owner should be able to break a wall");
                r.done();
            });
        });
    }

    /** Section 16.1: a sticky piston drawing back takes no wall with it, neither by itself nor on slime; elsewhere it does. */
    private static void pulled(GameTestHelper helper) {
        Room r = new Room(helper, 4);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            // Over a cell; over another, with slime between; and beside the window, on a block of its own.
            BlockPos over = r.cell(0).above(3), slimed = r.cell(3).above(4), free = r.cell(1).offset(0, 3, -4);
            r.level.setBlock(slimed.below(2), Blocks.SLIME_BLOCK.defaultBlockState(), 3);
            r.level.setBlock(free.below(2), Blocks.OAK_PLANKS.defaultBlockState(), 3);
            for (BlockPos p : List.of(over, slimed, free)) {
                r.level.setBlock(p, Blocks.STICKY_PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.piston.PistonBaseBlock.FACING, Direction.DOWN), 3);
                r.level.setBlock(p.above(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
            }
            r.after(10, () -> {
                for (BlockPos p : List.of(over, slimed, free)) r.level.setBlock(p.above(), Blocks.AIR.defaultBlockState(), 3);
                r.after(10, () -> {
                    boolean pulls = r.level.getBlockState(free.below()).is(Blocks.OAK_PLANKS), one = Nook.wall(r.level.getBlockState(r.cell(0).above())), other = Nook.wall(r.level.getBlockState(r.cell(3).above()));
                    for (BlockPos p : List.of(over, slimed, free)) for (int i = 0; i < 3; i++) r.level.setBlock(p.below(i), i == 2 && p == over ? r.level.getBlockState(p.below(2)) : Blocks.AIR.defaultBlockState(), 2);
                    r.check(pulls, "the piston elsewhere should pull, or this proves nothing");
                    r.check(one, "a sticky piston pulled a wall out");
                    r.check(other, "a sticky piston pulled a wall out on slime");
                    r.done();
                });
            });
        });
    }

    /** Section 8 with two players: one tap from each on your Dim's pane is no double tap. */
    private static void tapEach(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED + 40, () -> {
            ServerPlayer other = helper.makeMockServerPlayerInLevel();
            other.connection.markClientLoaded();
            other.snapTo(r.p.position());
            BlockPos at = r.dim(Kind.STUB).at();
            Tag.doubleTap(r.p, r.level, r.nook(), at);
            Tag.doubleTap(other, r.level, r.nook(), at);
            r.after(40, () -> {
                r.check(!Tag.playing(r.nook()), "a tap each should begin nothing");
                // It may have moved since.
                BlockPos now = r.dim(Kind.STUB).at();
                Tag.doubleTap(other, r.level, r.nook(), now);
                Tag.doubleTap(other, r.level, r.nook(), now);
                r.after(10, () -> {
                    r.check(Tag.playing(r.nook()), "two from one player should begin Tag");
                    r.done();
                });
            });
        });
    }

    /** Section 12: somebody else may only look, until they are trusted. */
    private static void trusted(GameTestHelper helper) {
        Room r = new Room(helper, 4);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            ServerPlayer owner = r.p, other = helper.makeMockServerPlayerInLevel();
            other.connection.markClientLoaded();
            other.snapTo(owner.position());
            other.setShiftKeyDown(true);
            Vec3 at = Vec3.atCenterOf(r.pane(0)).add(0, 0, 0.5);
            Runnable takes = () -> other.gameMode.useItemOn(other, r.level, other.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(at, Direction.SOUTH, r.pane(0), false));
            takes.run();
            boolean stayed = r.level.getBlockState(r.cell(0)).is(ModBlocks.DARK_TORCH.get());
            r.home().trusted.add(other.getUUID());
            r.after(12, () -> {
                takes.run();
                boolean taken = r.level.getBlockState(r.cell(0)).isAir() && other.getMainHandItem().is(ModBlocks.DARK_TORCH.get().asItem());
                Household again = Household.load(r.home().save());
                r.level.getServer().getPlayerList().remove(other);
                r.check(stayed, "a stranger took the lamp");
                r.check(taken, "a trusted player should be able to take it");
                r.check(again.trusted.contains(other.getUUID()), "trust should be saved");
                r.done();
            });
        });
    }

    /** Section 9: round bumps round, long sways with long, long leans on round, and plain copies; a lamp between two leaves them neighbours, an empty cell doesn't. */
    private static void neighbours(GameTestHelper helper) {
        Room r = new Room(helper, 7);
        r.set(0, ModBlocks.DARK_GLOWSTONE.get());
        r.set(2, ModBlocks.DARK_JACK_O_LANTERN.get());
        r.set(6, ModBlocks.DARK_CANDLE.get());
        r.level.setBlock(r.cell(6), ModBlocks.DARK_CANDLE.get().defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.LIT, true), 3);
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            r.check(n != null && r.home().size() == 3, "three should live here");
            Resident crown = r.dim(Kind.CROWN), grin = r.dim(Kind.GRIN), stair = r.dim(Kind.STAIR);
            r.check(r.cell(1).equals(crown.at()) && r.cell(3).equals(grin.at()) && r.cell(5).equals(stair.at()), "each should sit by its lamp: " + crown.at() + grin.at() + stair.at());
            List<Neighbours.Pair> pairs = Neighbours.pairs(n, r.home().all());
            r.check(pairs.size() == 1 && pairs.getFirst().left() == crown && pairs.getFirst().right() == grin, "the two with a lamp between them should be the only neighbours");
            Neighbours.Pair p = pairs.getFirst();
            record Want(Build left, Build right, int a, int b) {}
            for (Dim d : List.of(crown.body(), grin.body())) d.act(Dim.PUFF, 0);
            for (Want w : List.of(new Want(Build.ROUND, Build.ROUND, Dim.BUMP, Dim.BUMP), new Want(Build.LONG, Build.LONG, Dim.SWAY, Dim.SWAY),
                    new Want(Build.LONG, Build.ROUND, Dim.LEAN_ON, Dim.SAG), new Want(Build.ROUND, Build.LONG, Dim.SAG, Dim.LEAN_ON),
                    new Want(Build.PLAIN, Build.ROUND, Dim.COPY, Dim.SWAY), new Want(Build.LONG, Build.PLAIN, Dim.SWAY, Dim.COPY))) {
                crown.build = w.left;
                grin.build = w.right;
                Neighbours.together(r.level, n, p);
                for (Dim d : List.of(crown.body(), grin.body())) r.check(d.act() != Dim.COPY || d.actArg() == Dim.SWAY, "a copier should say what it copies, not " + d.actArg());
                r.check(crown.body().act() == w.a && grin.body().act() == w.b, w + " did " + crown.body().act() + " and " + grin.body().act());
            }
            crown.build = grin.build = Build.ROUND;
            n.neighbourAt = r.level.getGameTime() + 90;
            r.after(110, () -> {
                r.check(crown.body().act() == Dim.BUMP && grin.body().act() == Dim.BUMP, "left alone, they should do it by themselves");
                r.done();
            });
        });
    }

    /** With every cell lived in there is still a game: the others are only eyes while it lasts, and all are back after it. */
    private static void spectators(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.set(5, ModBlocks.DARK_GLOWSTONE.get());
        r.after(SETTLED + 30, () -> {
            for (Kind k : List.of(Kind.GRIN, Kind.STAIR)) r.home().join(k);
            Nooks.seat(r.level, r.roost(), r.home());
            r.after(40, () -> {
                Household h = r.home();
                r.check(h.all().stream().allMatch(d -> d.body() != null) && r.nook().open().size() == 4, "four should fill four cells");
                play(r, (g, t) -> {
                    r.check(g.field.size() == 4, "every open cell should be in the field, not " + g.field.size());
                    for (Resident d : h.all()) r.check(d.body().is(Dim.EYES_ONLY) == (d != h.yours()), d.kind + " should " + (d == h.yours() ? "be seen" : "be only eyes"));
                    if (g.flaring() != null) r.click(r.nook().cells().indexOf(g.flaring()));
                }, g -> {
                    r.check(g.catches == Tag.TO_WIN, "the round should be won");
                    r.after(140, () -> {
                        java.util.Set<BlockPos> seats = new java.util.HashSet<>();
                        for (Resident d : h.all()) {
                            r.check(!d.body().is(Dim.EYES_ONLY), d.kind + " should be back");
                            seats.add(d.at());
                        }
                        r.check(seats.size() == 4, "each should have its own cell again");
                        r.done();
                    });
                });
            });
        });
    }

    /** The page, trust and untrust are for everyone; staging and DimStage's commands are not. */
    private static void everyone(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        var commands = r.level.getServer().getCommands();
        var node = commands.getDispatcher().getRoot().getChild("darktorch").getChild("garden_dim");
        var nobody = r.p.createCommandSourceStack().withPermission(net.minecraft.server.permissions.PermissionSet.NO_PERMISSIONS);
        r.check(node != null && node.canUse(nobody), "anyone should reach garden_dim");
        for (var c : node.getChildren()) {
            boolean open = List.of("page", "trust", "untrust").contains(c.getName());
            r.check(c.canUse(nobody) == open, c.getName() + (open ? " should be for everyone" : " should need permission"));
        }
        r.check(!node.getChild("stage").getChildren().isEmpty(), "DimStage's commands should be there");
        r.done();
    }

    private static void naming(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            ItemStack tag = new ItemStack(Items.NAME_TAG, 2);
            tag.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Ember"));
            r.hold(tag);
            r.click(2);
            r.check(r.p.getMainHandItem().getCount() == 2, "an empty cell should use no tag");
            r.after(12, () -> {
                r.click(1);
                r.check(r.dim(Kind.STUB).name.equals("Ember") && r.p.getMainHandItem().getCount() == 1, "the tag should name the Dim in that cell");
                r.check(Household.load(r.home().save()).yours().name.equals("Ember"), "the name should be saved");
                r.done();
            });
        });
    }

    private static void visitor(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            java.util.UUID owner = r.p.getUUID();
            Household h = r.home();
            java.util.UUID who = java.util.UUID.randomUUID();
            r.check(h.knows(owner) && !h.knows(who), "only the owner should be known at first");
            r.check(!h.met(who) && !h.met(who) && !h.knows(who), "two taps should not be enough");
            r.check(h.met(who) && h.knows(who) && !h.met(who), "the third should be, once");
            r.check(Household.load(h.save()).knows(who), "it should be saved");
            ServerPlayer other = helper.makeMockServerPlayerInLevel();
            other.connection.markClientLoaded();
            other.snapTo(r.p.position());
            BlockHitResult at = new BlockHitResult(Vec3.atCenterOf(r.pane(1)).add(0, 0, 0.5), Direction.SOUTH, r.pane(1), false);
            for (int i = 0; i < 3; i++) r.after(1 + 12 * i, () -> other.gameMode.useItemOn(other, r.level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, at));
            r.after(40, () -> {
                r.level.getServer().getPlayerList().remove(other);
                r.check(h.knows(other.getUUID()), "three real taps should do it too");
                r.done();
            });
        });
    }

    /** Section 10: every floor's thing is there and is a food; fed to your Dim it leaves a spark that later food doesn't take away. */
    private static void spark(GameTestHelper helper) {
        List<ItemStack> things = new ArrayList<>();
        for (var item : BuiltInRegistries.ITEM) if (Sparks.floor(new ItemStack(item)) >= 0) things.add(new ItemStack(item));
        if (things.size() != Sparks.COUNT) throw helper.assertionException(Component.literal("only these of the floors' things exist: " + things));
        Room r = new Room(helper, 3);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            ItemStack thing = things.getFirst();
            int floor = Sparks.floor(thing);
            r.hold(thing.copyWithCount(2));
            holdOn(r, 1, 20);
            r.after(40, () -> {
                r.check(r.p.getMainHandItem().getCount() == 1 && r.dim(Kind.STUB).belly() == Sparks.food(thing), "it should be eaten");
                r.hold(new ItemStack(Items.LAPIS_LAZULI, 2));
                holdOn(r, 1, 20);
                r.after(40, () -> {
                    r.check(r.dim(Kind.STUB).belly() == Hands.food(new ItemStack(Items.LAPIS_LAZULI)), "then the lapis");
                    r.check(r.dim(Kind.STUB).sparks == 1 << floor && r.dim(Kind.STUB).body().sparks() == 1 << floor, "the spark should stay");
                    r.done();
                });
            });
        });
    }

    /** Section 5.1: on the right side of its height a kind fills in, and one block over it only waits. */
    private static void height(GameTestHelper helper, Kind k, Block lamp, int edge) {
        // The Spire is met at the edge and not below it; the Tear below its edge and not at it.
        boolean high = k == Kind.SPIRE;
        Room wrong = new Room(helper, 3, high ? edge - 1 : edge);
        wrong.set(0, lamp);
        wrong.after(SETTLED, () -> {
            boolean waits = wrong.nook().outlines.size() == 1 && wrong.home().size() == 0;
            wrong.check(waits, k + " should only wait at " + wrong.west.getY());
            Dim body = wrong.nook().outlines.getFirst().body();
            wrong.when(() -> body.act() == Dim.MIME, () -> {
            wrong.check(body.act() == Dim.MIME && body.actArg() == (high ? Arrivals.Want.HIGH : Arrivals.Want.DEEP).mime, k + " should act out what it wants, not " + body.act() + ", " + body.actArg());
            wrong.clean();
            Room right = new Room(helper, 3, high ? edge : edge - 1);
            right.set(0, lamp);
            right.after(SETTLED, () -> {
                right.check(right.dim(k) != null, k + " should come at " + right.west.getY());
                right.done();
            });
            });
        });
    }

    /** Section 5.1 and 5.2: a potted mushroom for the Cap, lava for the Coal, and powder snow for the Drift, one after another. */
    private static void brought(GameTestHelper helper) {
        Room r = new Room(helper, 12);
        r.set(0, ModBlocks.DARK_SHROOMLIGHT.get());
        r.set(4, ModBlocks.DARK_MAGMA_BLOCK.get());
        r.set(8, ModBlocks.DARK_SEA_LANTERN.get());
        r.set(10, ModBlocks.DARK_CAMPFIRE.get());
        r.after(SETTLED + 20, () -> {
            r.check(r.home().size() == 1 && r.dim(Kind.PLUME) != null && r.nook().outlines.size() == 4, "the Plume should be here and four waiting: " + r.home().size() + ", " + r.nook().outlines.size());
            r.set(11, Blocks.POTTED_BROWN_MUSHROOM);
            r.after(80, () -> {
                r.check(r.dim(Kind.CAP) != null && r.home().size() == 2, "a mushroom should bring the Cap, and only it");
                r.set(11, Blocks.LAVA_CAULDRON);
                r.after(80, () -> {
                    r.check(r.dim(Kind.COAL) != null && r.home().size() == 3, "lava should bring the Coal, and only it");
                    r.set(11, Blocks.POWDER_SNOW_CAULDRON);
                    r.after(80, () -> {
                        r.check(r.dim(Kind.DRIFT) != null && r.home().size() == 4, "powder snow should bring the Drift, and only it");
                        r.check(r.nook().outlines.size() == 1 && r.nook().outlines.getFirst().kind == Kind.FIN, "the Fin should still be waiting for water");
                        r.done();
                    });
                });
            });
        });
    }

    /** Section 6: what a candle, a campfire, a skull, a crystal, a dark lamp, and lava and snow do through the glass. */
    private static void others(GameTestHelper helper) {
        Room r = new Room(helper, 7);
        var lit = net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
        r.hold(new ItemStack(ModBlocks.DARK_CANDLE.get()));
        r.click(0);
        r.check(r.level.getBlockState(r.cell(0)).is(ModBlocks.DARK_CANDLE.get()) && r.level.getBlockState(r.cell(0)).getValue(lit), "a candle should go in lit");
        r.hold(new ItemStack(ModBlocks.DARK_CAMPFIRE.get()));
        r.click(1);
        r.check(r.level.getBlockState(r.cell(1)).is(ModBlocks.DARK_CAMPFIRE.get()) && r.level.getBlockState(r.cell(1)).getValue(lit), "a campfire should go in lit");
        r.hold(new ItemStack(Items.SKELETON_SKULL));
        r.click(2);
        r.check(r.level.getBlockState(r.cell(2)).is(Blocks.SKELETON_SKULL) && r.level.getBlockState(r.cell(2)).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16) == 8, "a skull should face the glass");
        r.hold(new ItemStack(Items.AMETHYST_CLUSTER));
        r.click(3);
        r.check(r.level.getBlockState(r.cell(3)).is(Blocks.AMETHYST_CLUSTER), "a crystal should go in");
        r.hold(new ItemStack(ModBlocks.DARK_REDSTONE_LAMP.get()));
        r.click(4);
        r.check(r.level.getBlockState(r.cell(4)).is(ModBlocks.DARK_REDSTONE_LAMP.get()) && !r.level.getBlockState(r.cell(4)).getValue(lit), "a dark redstone lamp needs power to be lit");
        r.set(5, Blocks.CAULDRON);
        for (var pour : List.of(java.util.Map.entry(Items.LAVA_BUCKET, Blocks.LAVA_CAULDRON), java.util.Map.entry(Items.POWDER_SNOW_BUCKET, Blocks.POWDER_SNOW_CAULDRON))) {
            r.hold(new ItemStack(pour.getKey()));
            r.click(5);
            r.check(r.level.getBlockState(r.cell(5)).is(pour.getValue()) && r.p.getMainHandItem().is(Items.BUCKET), pour.getKey() + " should fill the cauldron");
            r.click(5);
            r.check(r.level.getBlockState(r.cell(5)).is(Blocks.CAULDRON) && r.p.getMainHandItem().is(pour.getKey()), "and an empty bucket should take it out again");
        }
        r.hold(new ItemStack(Items.WATER_BUCKET));
        r.click(6);
        r.check(r.p.getMainHandItem().is(Items.WATER_BUCKET) && r.level.getBlockState(r.pane(6).south()).isAir(), "water should not be poured into the room");
        r.done();
    }

    /** Section 5, rule 5: the wrong thing in the hand makes an outline look away, the right one brings its paws to the glass. */
    private static void minds(GameTestHelper helper) {
        Room r = new Room(helper, 4);
        r.set(0, ModBlocks.DARK_SEA_LANTERN.get());
        r.after(SETTLED, () -> {
            Dim d = r.nook().outlines.getFirst().body();
            r.hold(new ItemStack(Items.LAVA_BUCKET));
            r.after(12, () -> {
                r.check(d.act() == Dim.LOOK_AWAY, "lava should make the Fin look away");
                r.hold(new ItemStack(Items.WATER_BUCKET));
                r.after(12, () -> {
                    r.check(d.act() == Dim.PAWS_ON_GLASS && d.is(Dim.LOOKS_AT_PLAYER), "water should bring its paws to the glass");
                    r.hold(ItemStack.EMPTY);
                    r.after(24, () -> {
                        r.check(d.act() == Dim.MIME, "with nothing in the hand it should mime again");
                        r.done();
                    });
                });
            });
        });
    }

    /** Section 8.2: left alone with somebody near, it raps; a tap on any pane then begins a round, and doing nothing costs nothing. */
    private static void raps(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            Resident stub = r.dim(Kind.STUB);
            n.touched = r.level.getGameTime() - Tag.IDLE_TICKS;
            n.askAgain = n.quietUntil = 0;
            r.after(12, () -> {
                r.check(stub.body().act() == Dim.RAP && n.invited > r.level.getGameTime(), "it should rap on the glass");
                r.after(Tag.INVITE_TICKS + 12, () -> {
                    r.check(n.invited == 0 && !Tag.playing(n) && stub.body().act() == Dim.SHRUG, "let be, it should shrug");
                    n.touched = r.level.getGameTime() - Tag.IDLE_TICKS;
                    n.askAgain = n.quietUntil = 0;
                    r.after(12, () -> {
                        r.check(n.invited != 0, "it should rap again");
                        r.click(4);
                        r.check(Tag.playing(n), "a tap on any pane should begin the round");
                        r.stand(30);
                        r.after(5, () -> {
                            r.check(!Tag.playing(n) && !n.held && r.home().wins == 0, "walking off should end it, with nothing won or lost");
                            r.done();
                        });
                    });
                });
            });
        });
    }

    /** Section 8.2: two taps on its pane begin a round, and a button held down there doesn't. */
    private static void doubleTap(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            holdOn(r, 1, 24);
            r.after(50, () -> {
                r.check(!Tag.playing(r.nook()), "a held button should not begin a round");
                // As far apart as a held button's clicks are, which is also how fast people double-click.
                holdOn(r, 1, 4);
                r.after(14, () -> {
                    r.check(Tag.playing(r.nook()), "two taps should begin one");
                    r.done();
                });
            });
        });
    }

    /** Sections 7 and 8.2: it feints from the third catch, twice over from the fifth; and after a win the next one tapped takes your Dim's build. */
    private static void gift(GameTestHelper helper) {
        Room r = new Room(helper, 7);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.set(6, ModBlocks.DARK_GLOWSTONE.get());
        r.after(SETTLED + 30, () -> {
            Resident stub = r.dim(Kind.STUB), crown = r.dim(Kind.CROWN);
            r.check(crown != null && crown.build() == Build.PLAIN, "the Crown should be plain to begin with");
            stub.lean(4);
            int[] seen = {0, 0};
            play(r, (g, t) -> {
                if (stub.body().act() == Dim.FEINT) {
                    r.check(g.catches >= Tag.FEINT_FROM, "a feint before the third catch");
                    r.check(Math.abs(stub.body().actArg()) == (g.catches >= Tag.DOUBLE_FROM ? 2 : 1), "the wrong feint at " + g.catches + " catches");
                    seen[g.catches >= Tag.DOUBLE_FROM ? 1 : 0]++;
                }
                if (g.flaring() != null) r.click(r.nook().cells().indexOf(g.flaring()));
            }, g -> {
                r.check(seen[0] > 0 && seen[1] > 0, "it should have feinted both ways");
                r.after(100, () -> {
                    r.click(r.nook().cells().indexOf(crown.at()));
                    r.check(crown.build() == Build.ROUND && crown.body().stage() == 1, "the Crown should take the build");
                    r.done();
                });
            });
        });
    }

    /** Section 4: two players' runs joined into one are the older nook's owner's, and the younger's residents stay their own. */
    private static void joined(GameTestHelper helper) {
        Room r = new Room(helper, 7);
        r.level.setBlock(r.cell(3), Blocks.STONE.defaultBlockState(), 3);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            ServerPlayer other = helper.makeMockServerPlayerInLevel();
            other.connection.markClientLoaded();
            other.snapTo(r.p.position());
            r.level.setBlock(r.cell(6), ModBlocks.DARK_GLOWSTONE.get().defaultBlockState(), 2);
            Nooks.changed(r.level, r.cell(6), other.getUUID());
            r.after(60, () -> {
                Household theirs = r.roost().household(other.getUUID());
                boolean two = r.roost().nooksOf(other.getUUID()).size() == 1 && theirs.has(Kind.CROWN) && r.nook().owner().equals(r.p.getUUID());
                r.level.setBlock(r.cell(3), Blocks.AIR.defaultBlockState(), 3);
                r.after(60, () -> {
                    boolean one = r.roost().nooksOf(other.getUUID()).isEmpty() && r.nook().owner().equals(r.p.getUUID()) && r.nook().cells().size() == 7;
                    boolean stays = theirs.has(Kind.CROWN) && theirs.get(Kind.CROWN).body() == null;
                    Nooks.empty(r.level, r.roost(), other.getUUID());
                    r.level.getServer().getPlayerList().remove(other);
                    r.check(two, "each should have a nook to begin with");
                    r.check(one, "joined, it should be the older one's");
                    r.check(stays, "the younger's Dim should be in their record");
                    r.check(r.dim(Kind.CROWN) != null, "and the lamp should draw one for the owner");
                    r.done();
                });
            });
        });
    }

    /** Section 12: a pane that would make somebody's window go on into another's is set down only by someone who may tend it. */
    private static void joinsOn(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.level.setBlock(r.cell(3), Blocks.STONE.defaultBlockState(), 3);
        r.level.setBlock(r.pane(3), Blocks.AIR.defaultBlockState(), 3);
        r.level.setBlock(r.pane(4), Blocks.STONE.defaultBlockState(), 3);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            ServerPlayer other = helper.makeMockServerPlayerInLevel();
            other.connection.markClientLoaded();
            other.setGameMode(GameType.SURVIVAL);
            other.snapTo(r.p.position());
            Runnable puts = () -> {
                other.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(DimGarden.DUSK_GLASS_ITEM.get()));
                other.gameMode.useItemOn(other, r.level, other.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(r.cell(3)).add(0, 0, 0.5), Direction.SOUTH, r.cell(3), false));
            };
            puts.run();
            boolean stranger = r.level.getBlockState(r.pane(3)).isAir() && !other.getMainHandItem().isEmpty();
            r.roost().household(r.p.getUUID()).trusted.add(other.getUUID());
            puts.run();
            boolean trusted = r.level.getBlockState(r.pane(3)).is(DimGarden.DUSK_GLASS.get());
            r.level.getServer().getPlayerList().remove(other);
            r.check(stranger, "a stranger's glass should not go on from this window's");
            r.check(trusted, "somebody trusted should be able to make it longer");
            r.done();
        });
    }

    /** Sets a torch down in the room before a pane. */
    private static BlockPos torch(Room r, int pane) {
        BlockPos torch = r.pane(pane).south();
        r.level.setBlock(torch.below(), Blocks.STONE.defaultBlockState(), 3);
        r.level.setBlock(torch, Blocks.TORCH.defaultBlockState(), 3);
        return torch;
    }

    /** Section 9 and the ground rule: while the show is on a tap calls, a greeting counts and an outline fills. */
    private static void busyShow(GameTestHelper helper) {
        Room r = new Room(helper, 9);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.set(4, ModBlocks.DARK_SEA_LANTERN.get());
        r.set(8, ModBlocks.DARK_GLOWSTONE.get());
        r.after(SETTLED + 40, () -> {
            Resident stub = r.dim(Kind.STUB), crown = r.dim(Kind.CROWN);
            r.check(r.nook().outlines.size() == 1 && crown != null, "the Fin should be waiting, and the Crown here");
            torch(r, 2);
            Show show = r.nook().show;
            r.check(show != null, "the show should start");
            r.after(30, () -> {
                r.click(7);
                r.p.setShiftKeyDown(true);
                r.click(r.nook().cells().indexOf(stub.at()));
                r.p.setShiftKeyDown(false);
                r.check(stub.lean() == -1, "a greeting should count during the show");
                r.set(5, Blocks.WATER_CAULDRON);
                r.after(30, () -> {
                    r.check(r.nook().show == show, "the show should still be on");
                    r.check(r.cell(7).equals(crown.at()) && crown.body().act() == Dim.FACE_PRESS, "a tap should call one during the show");
                    r.check(r.dim(Kind.FIN) != null, "an outline should fill during the show");
                    r.after(120, () -> {
                        r.check(r.nook().show == null && stub.body().flareTick() != 0 && crown.body().flareTick() != 0, "both should have flared, and the show be over");
                        r.done();
                    });
                });
            });
        });
    }

    /** Section 9: two taps on your Dim's pane end the show and begin Tag. */
    private static void showGivesWay(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.set(5, ModBlocks.DARK_GLOWSTONE.get());
        r.after(SETTLED + 40, () -> {
            torch(r, 2);
            r.after(40, () -> {
                r.check(r.nook().show != null, "the show should be on");
                int at = r.nook().cells().indexOf(r.dim(Kind.STUB).at());
                r.click(at);
                r.after(7, () -> {
                    r.click(at);
                    r.after(8, () -> {
                        r.check(Tag.playing(r.nook()) && r.nook().show == null, "two taps should begin Tag");
                        r.done();
                    });
                });
            });
        });
    }

    /** Section 5, rule 6, and section 6: a lamp of somebody who lives in another window, a window with only outlines, and food nobody can come for. */
    private static void windows(GameTestHelper helper) {
        Room r = new Room(helper, 9);
        r.level.setBlock(r.cell(4), Blocks.STONE.defaultBlockState(), 3);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.set(5, ModBlocks.DARK_SEA_LANTERN.get());
        r.after(SETTLED, () -> {
            Nook other = r.roost().withCell(r.level.dimension(), r.cell(5));
            r.check(other != null && other != r.nook() && other.outlines.size() == 1, "the second window should have only the Fin's outline");
            Dim fin = other.outlines.getFirst().body(), stub = r.dim(Kind.STUB).body();
            r.set(8, ModBlocks.DARK_TORCH.get());
            r.after(14, () -> {
                r.check(stub.act() == Dim.PUFF, "the Stub should puff in its own window");
                r.check(fin.act() == Dim.HEAD_TILT, "and the outline here should cock its head");
                r.after(40, () -> {
                    r.hold(new ItemStack(Items.LAPIS_LAZULI));
                    r.click(7);
                    r.check(fin.act() == Dim.HEAD_TILT && fin.is(Dim.LOOKS_AT_PLAYER), "food should get a look from the outline");
                    r.hold(new ItemStack(Items.STICK));
                    r.after(12, () -> {
                        r.check(fin.act() == Dim.LOOK_AWAY, "a stick should make it look away");
                        r.hold(ItemStack.EMPTY);
                        // The Fin in 6, and the one cell left given to a lamp: no room for the Crown.
                        r.set(7, ModBlocks.DARK_GLOWSTONE.get());
                        r.after(16, () -> {
                            r.check(fin.act() == Dim.SHUFFLE, "a window full of outlines should shuffle up");
                            r.after(20, () -> {
                                r.check(fin.act() == Dim.PAT_WALL, "and pat the end wall");
                                r.done();
                            });
                        });
                    });
                });
            });
        });
    }

    /** Section 2: one moves at a time, and a tap made during a hop is answered when it lands. */
    private static void inTurn(GameTestHelper helper) {
        Room r = new Room(helper, 9);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.set(8, ModBlocks.DARK_GLOWSTONE.get());
        r.after(SETTLED + 40, () -> {
            Resident stub = r.dim(Kind.STUB), crown = r.dim(Kind.CROWN);
            // It may have rapped by now, and a tap would begin a round.
            r.nook().invited = 0;
            r.click(3);
            r.check(r.cell(3).equals(stub.at()) && stub.body().hopping(), "a tap should set the Stub off");
            r.after(3, () -> {
                // Straight in front of it, or they would be tapping at the Crown they see through it.
                r.p.snapTo(new Vec3(r.cell(6).getX() + 0.5, r.p.getY(), r.p.getZ()));
                r.click(6);
                r.check(r.cell(7).equals(crown.at()), "the Crown should wait for the Stub to land");
                r.after(16, () -> {
                    r.check(r.cell(6).equals(crown.at()), "and then come");
                    r.check(crown.body().hopTick() >= stub.body().hopTick() + stub.body().hopLength(), "the two hops overlapped");
                    r.done();
                });
            });
        });
    }

    /** Section 5, rule 3: with its cell filled an outline moves; with none free it waits unseen, and comes back. */
    private static void stays(GameTestHelper helper) {
        Room r = new Room(helper, 4);
        r.set(0, ModBlocks.DARK_SEA_LANTERN.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            Nook.Outline o = n.outlines.getFirst();
            r.check(r.cell(1).equals(o.cell), "the outline should be by its lamp");
            r.set(1, Blocks.FLOWER_POT);
            r.after(20, () -> {
                r.check(n.outlines.contains(o) && r.cell(2).equals(o.cell), "its cell filled, it should move along");
                r.set(2, Blocks.FLOWER_POT);
                r.set(3, Blocks.FLOWER_POT);
                r.after(40, () -> {
                    r.check(n.outlines.contains(o) && o.cell == null && o.body() == null, "with no cell it should wait unseen");
                    net.minecraft.nbt.CompoundTag saved = n.save();
                    r.check(Nook.load(saved).outlines.size() == 1 && Nook.load(saved).outlines.getFirst().cell == null, "and be saved so");
                    r.set(3, Blocks.AIR);
                    r.after(80, () -> {
                        r.check(r.cell(3).equals(o.cell) && o.body() != null, "with room again it should be back");
                        r.set(0, Blocks.AIR);
                        r.after(40, () -> {
                            r.check(n.outlines.isEmpty(), "and it should go with its lamp");
                            r.done();
                        });
                    });
                });
            });
        });
    }

    /** Section 8.2: a long Dim only ever goes to the next cell; and however good your best, a round opens gently. */
    private static void slips(GameTestHelper helper) {
        Room r = new Room(helper, 8);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Resident stub = r.dim(Kind.STUB);
            stub.lean(-4);
            r.home().bestFlare = Tag.LAST_FLARE;
            BlockPos[] last = {stub.at()};
            int[] hops = {0};
            play(r, (g, t) -> {
                if (t == 0) r.check(g.flareTicks == Tag.GENTLEST, "the first flare should be " + Tag.GENTLEST + " ticks, not " + g.flareTicks);
                if (!stub.at().equals(last[0])) {
                    r.check(stub.at().distManhattan(last[0]) == 1, "a long Dim went " + stub.at().distManhattan(last[0]) + " cells");
                    last[0] = stub.at();
                    hops[0]++;
                }
                if (g.flaring() != null) r.click(r.nook().cells().indexOf(g.flaring()));
            }, g -> {
                r.check(hops[0] == Tag.TO_WIN && g.catches == Tag.TO_WIN, "it should have moved for each catch");
                r.done();
            });
        });
    }

    /** Sections 7 and 8.2: nobody waves before the first win; it teaches the wave, and its gift is the winner's alone. */
    private static void learns(GameTestHelper helper) {
        Room r = new Room(helper, 7);
        boolean[] waved = {false};
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.set(6, ModBlocks.DARK_GLOWSTONE.get());
        for (int t = 1; t < SETTLED + 30; t++) r.after(t, () -> {
            for (Resident d : r.home().all()) waved[0] |= d.body() != null && d.body().act() == Dim.WAVE;
        });
        r.after(SETTLED + 30, () -> {
            Resident stub = r.dim(Kind.STUB), crown = r.dim(Kind.CROWN);
            r.check(crown != null && !waved[0], "nobody should wave before they have learned to");
            r.check(Resident.load(stub.save()).bentWick && !Resident.load(crown.save()).bentWick, "your Dim's bent wick should be saved");
            stub.lean(4);
            play(r, (g, t) -> {
                if (g.flaring() != null) r.click(r.nook().cells().indexOf(g.flaring()));
            }, g -> r.after(16, () -> {
                r.check(stub.body().act() == Dim.WAVE && crown.body().act() == Dim.WAVE, "a win should have them all wave");
                r.after(60, () -> {
                    ServerPlayer other = helper.makeMockServerPlayerInLevel();
                    other.connection.markClientLoaded();
                    int at = r.nook().cells().indexOf(crown.at());
                    other.snapTo(new Vec3(r.cell(at).getX() + 0.5, r.p.getY(), r.p.getZ()));
                    other.gameMode.useItemOn(other, r.level, other.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(r.pane(at)).add(0, 0, 0.5), Direction.SOUTH, r.pane(at), false));
                    r.level.getServer().getPlayerList().remove(other);
                    r.check(crown.build() == Build.PLAIN, "somebody else's tap should not spend the gift");
                    r.click(at);
                    r.check(crown.build() == Build.ROUND, "the winner's should");
                    r.stand(14);
                    r.after(25, () -> {
                        r.stand(2);
                        r.after(25, () -> {
                            r.check(stub.body().act() == Dim.WAVE, "from then on your Dim should wave when you come back");
                            r.done();
                        });
                    });
                });
            }));
        });
    }

    /** Section 6: from the side a tap is for the Dim seen through the glass; straight on, for the pane it touched. */
    private static void fromTheSide(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Resident stub = r.dim(Kind.STUB);
            r.p.snapTo(new Vec3(r.cell(4).getX() + 0.5, r.p.getY(), r.p.getZ()));
            r.click(2);
            r.after(3, () -> {
                r.check(r.cell(1).equals(stub.at()) && stub.body().act() == Dim.FACE_PRESS, "the Dim seen through the next pane should answer from where it is");
                r.p.snapTo(new Vec3(r.cell(2).getX() + 0.5, r.p.getY(), r.p.getZ()));
                r.after(10, () -> {
                    r.click(2);
                    r.check(r.cell(2).equals(stub.at()), "straight on, it should come to the pane that was touched");
                    r.done();
                });
            });
        });
    }

    /** Section 10: carried to another window, your Dim lives there: a lamp put in its very cell moves it one along, not back to its first dark torch. */
    private static void carried(GameTestHelper helper) {
        Room r = new Room(helper, 7);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.level.setBlock(r.cell(3), Blocks.STONE.defaultBlockState(), 3);
        r.after(SETTLED, () -> {
            Resident stub = r.dim(Kind.STUB);
            r.set(4, ModBlocks.DARK_GLOWSTONE.get());
            r.after(60, () -> {
                Nook other = r.roost().nooksOf(r.p.getUUID()).stream().filter(n -> n.cells().contains(r.cell(5))).findFirst().orElse(null);
                r.check(other != null && other != stub.nook(), "a wall in the middle should make two nooks");
                Nooks.moveIn(stub, other, r.cell(6));
                r.after(60, () -> {
                    r.check(stub.nook() == other, "it should live where it was carried");
                    r.set(((stub.at().equals(r.cell(6))) ? 6 : 5), ModBlocks.DARK_JACK_O_LANTERN.get());
                    r.after(60, () -> {
                        r.check(stub.nook() == other && stub.at().equals(stub.home) && stub.body() != null, "with a lamp in its cell it should be beside it, in the same window");
                        r.done();
                    });
                });
            });
        });
    }

    /** Section 12: everyone is in the cell they lived in when the world is loaded again, before any window has been looked at. */
    private static void homesKept(GameTestHelper helper) {
        java.util.UUID mine = java.util.UUID.randomUUID();
        Roost made = new Roost();
        Nook n = made.add(Level.OVERWORLD, new Nook.Shape(Direction.SOUTH, List.of(BlockPos.ZERO, BlockPos.ZERO.east())), mine);
        Nooks.moveIn(made.household(mine).join(Kind.STUB), n, BlockPos.ZERO.east());
        made.household(mine).join(Kind.CROWN);
        Household again = Roost.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, made.save()).getOrThrow().household(mine);
        Resident stub = again.yours();
        String wrong = stub.nook == null || !BlockPos.ZERO.east().equals(stub.home) || !BlockPos.ZERO.east().equals(stub.at) ? "the Stub should be in its cell"
                : again.get(Kind.CROWN).nook != null ? "the Crown had no cell, and should have none" : null;
        if (wrong != null) throw helper.assertionException(Component.literal(wrong));
        helper.succeed();
    }

    /** Section 12: what can't be read is left out alone or kept as it was, and never takes the rest with it. */
    private static void damaged(GameTestHelper helper) {
        java.util.UUID mine = java.util.UUID.randomUUID(), other = java.util.UUID.randomUUID();
        Roost made = new Roost();
        made.household(mine).join(Kind.STUB).belly(0x123456);
        made.household(mine).join(Kind.CROWN);
        made.household(mine).join(Kind.GRIN);
        made.household(other).join(Kind.STUB);
        made.add(Level.OVERWORLD, new Nook.Shape(Direction.SOUTH, List.of(BlockPos.ZERO)), mine);
        CompoundTag t = made.save();
        var homes = t.getListOrEmpty("households");
        for (int i = 0; i < homes.size(); i++) {
            CompoundTag h = homes.getCompoundOrEmpty(i);
            if (!h.getStringOr("owner", "").equals(mine.toString())) continue;
            h.getListOrEmpty("residents").getCompoundOrEmpty(1).putString("kind", "WHO_KNOWS");
            h.getListOrEmpty("residents").getCompoundOrEmpty(1).putString("extra", "kept");
            h.getListOrEmpty("residents").getCompoundOrEmpty(2).putString("build", "SQUARE");
            h.getListOrEmpty("trusted").add(net.minecraft.nbt.StringTag.valueOf("nobody"));
            h.getCompoundOrEmpty("visitors").putInt("nor this", 3);
        }
        CompoundTag lost = new CompoundTag();
        lost.putString("owner", "not an id");
        lost.putString("extra", "kept");
        homes.add(0, lost);
        var places = t.getListOrEmpty("nooks");
        places.add(new CompoundTag());
        CompoundTag bad = places.getCompoundOrEmpty(0).copy();
        bad.putString("owner", "?");
        places.add(bad);
        bad = places.getCompoundOrEmpty(0).copy();
        bad.putString("level", "Not A Level");
        places.add(bad);
        CompoundTag odd = places.getCompoundOrEmpty(0);
        odd.getCompoundOrEmpty("judged").putString("where", "STUB");
        CompoundTag outline = new CompoundTag();
        outline.putString("kind", "WHO_KNOWS");
        odd.getListOrEmpty("outlines").add(outline);

        Roost again = Roost.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, t).getOrThrow();
        CompoundTag saved = again.save();
        String all = saved.toString();
        String wrong = again.household(mine).size() != 2 || again.household(mine).yours().belly() != 0x123456 ? "the Dims that can be read should be there"
                : again.household(other).size() != 1 ? "the other household should be there"
                : again.nooksOf(mine).size() != 1 ? "only the good nook should be there"
                : !again.household(mine).trusted.isEmpty() || !again.household(mine).visitors.isEmpty() ? "what is no player should be left out"
                : !all.contains("WHO_KNOWS") || !all.contains("SQUARE") || !all.contains("not an id") || all.split("kept").length != 3 ? "what can't be read should be saved back: " + all : null;
        if (wrong != null) throw helper.assertionException(Component.literal(wrong));
        helper.succeed();
    }

    private static BlockState lit(Block b) {
        return b.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, true);
    }

    /** Sections 5.2 and 14: a pair draws its between-kind, which acts out each thing it still wants, one after another, and comes when it has them. */
    private static void pairTest(RegisterGameTestsEvent event, Kind k, BlockState a, BlockState b) {
        add(event, "a_pair_draws_the_" + k.name().toLowerCase(java.util.Locale.ROOT), 700, h -> {
            Room r = new Room(h, 12);
            r.set(11, ModBlocks.DARK_TORCH.get());
            r.after(SETTLED, () -> {
                Resident stub = r.dim(Kind.STUB);
                r.check(r.cell(10).equals(stub.at()), "the Stub should be by its lamp");
                r.level.setBlock(r.cell(5), a, 3);
                r.level.setBlock(r.cell(7), b, 3);
                r.after(SETTLED + 20, () -> {
                    List<Arrivals.Want> wants = Arrivals.wants(r.level, k);
                    Nook.Outline o = Arrivals.outline(r.roost(), r.home(), k);
                    if (wants.isEmpty()) {
                        r.check(r.dim(k) != null, "it should come at once");
                        r.done();
                        return;
                    }
                    r.check(r.dim(k) == null && o != null && r.cell(8).equals(o.cell), "it should be waiting beside the pair");
                    r.check(r.home().tried.containsValue(k.name()), "the pair should be written down");
                    bring(r, k, o, stub, new ArrayList<>(wants));
                });
            });
        });
    }

    private static void bring(Room r, Kind k, Nook.Outline o, Resident stub, List<Arrivals.Want> wants) {
        if (wants.isEmpty()) {
            r.check(r.dim(k) != null, "with all it wanted, it should have come");
            r.done();
            return;
        }
        Arrivals.Want w = wants.removeFirst();
        // Older outlines are quiet, so the newest is made to be this one.
        r.nook().outlines.remove(o);
        r.nook().outlines.add(o);
        r.after(15, () -> {
            r.check(r.dim(k) == null && o.body().act() == Dim.MIME && o.body().actArg() == w.mime, "it should act out " + w + ", not " + o.body().actArg());
            switch (w) {
                case SNOW -> r.set(0, Blocks.POWDER_SNOW_CAULDRON);
                case FERN -> r.set(0, Blocks.POTTED_FERN);
                default -> {
                    // Next door in the wrong build first.
                    stub.lean(w == Arrivals.Want.YOURS_LONG ? 4 : -4);
                    r.face(9);
                    r.click(9);
                    r.after(40, () -> {
                        r.check(r.cell(9).equals(stub.at()) && r.dim(k) == null, "your Dim should come beside it, and the wrong build not do");
                        stub.lean(w == Arrivals.Want.YOURS_LONG ? -4 : 4);
                    });
                }
            }
            r.after(100, () -> bring(r, k, o, stub, wants));
        });
    }

    /** Section 5.3: the seed picks each odd one's pair and want, always the same for one seed, from pairs that draw nobody else; and it comes as any between-kind does. */
    private static void odd(GameTestHelper helper) {
        Room r = new Room(helper, 9);
        java.util.Set<List<Oddities.Odd>> worlds = new java.util.HashSet<>();
        r.check(Oddities.pool().size() == 105 - 12, "ninety-three pairs should be left for them, not " + Oddities.pool().size());
        for (long seed = 0; seed < 200; seed++) {
            List<Oddities.Odd> odd = Oddities.pick(seed);
            r.check(odd.equals(Oddities.pick(seed)), "one seed should always give the same");
            worlds.add(odd);
            java.util.Set<java.util.Set<Kind>> pairs = new java.util.HashSet<>();
            for (Oddities.Odd o : odd) {
                pairs.add(java.util.Set.of(o.a(), o.b()));
                r.check(Arrivals.between(o.a(), o.b()) == null && o.want() != Arrivals.Want.NONE, "a pair that draws another: " + o);
                r.check(o.want() != Arrivals.Want.HANGING || o.a() == Kind.HOOP || o.b() == Kind.HOOP, "nothing to hang: " + o);
            }
            r.check(pairs.size() == 4, "two of them share a pair");
        }
        r.check(worlds.size() > 190, "worlds should differ");
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.set(4, ModBlocks.DARK_REDSTONE_TORCH.get());
        r.set(6, ModBlocks.DARK_JACK_O_LANTERN.get());
        r.after(SETTLED + 60, () -> {
            Nook.Outline o = Arrivals.outline(r.roost(), r.home(), Kind.KNOT);
            r.check(o != null && r.dim(Kind.KNOT) == null, "the Knot should be waiting");
            r.check(o.body().act() == Dim.MIME && o.body().actArg() == Arrivals.Want.MUSHROOM.mime, "and act out a mushroom");
            r.check("KNOT".equals(r.home().tried.get("VEE+GRIN")), "the pair should be written down: " + r.home().tried);
            r.check(Household.load(r.home().save()).tried.equals(r.home().tried), "and saved");
            r.set(1, Blocks.POTTED_RED_MUSHROOM);
            r.after(80, () -> {
                r.check(r.dim(Kind.KNOT) != null, "a mushroom should bring it");
                r.done();
            });
        });
    }

    /** Sections 4, 5.4 and 10: a floor's thing goes into an empty cell and draws its deep kind; fed, it leaves its pattern; Keter's draws nobody, but is looked at. */
    private static void floorThings(GameTestHelper helper) {
        Room r = new Room(helper, 9);
        java.util.Set<Kind> drawn = new java.util.HashSet<>();
        for (int f = 0; f < Sparks.COUNT; f++) {
            BlockState s = DimGarden.FLOOR_THING.get().defaultBlockState().setValue(FloorThingBlock.FLOOR, f);
            r.check(Sparks.floor(Sparks.thing(f)) == f && Nook.isCellThing(s), "floor " + f + "'s thing should be one");
            if (Arrivals.lure(s) != null) drawn.add(Arrivals.lure(s));
        }
        r.check(drawn.size() == 9 && drawn.stream().allMatch(Arrivals::deep), "nine deep kinds should be drawn: " + drawn);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            r.hold(new ItemStack(darktorch.abyss.AbyssBlocks.STAR_SPECK.get(), 3));
            r.face(6);
            holdOn(r, 6, 28);
            r.after(40, () -> {
            r.check(r.level.getBlockState(r.cell(6)).isAir() && r.p.getMainHandItem().getCount() == 2 && r.dim(Kind.STUB).sparks == 1 << 1, "held at an empty cell it should be fed to the nearest, and not set down");
            r.home().yours().sparks = 0;
            r.hold(new ItemStack(darktorch.abyss.AbyssBlocks.STAR_SPECK.get(), 3));
            r.click(6);
            r.after(SETTLED, () -> {
                r.check(r.level.getBlockState(r.cell(6)).is(DimGarden.FLOOR_THING.get()) && r.p.getMainHandItem().getCount() == 2, "clicked, it should be set down in the empty cell");
                r.check(r.dim(Kind.STAR_COUNTER) != null && r.dim(Kind.STAR_COUNTER).body() != null, "a Star Speck should bring the star-counter");
                Resident stub = r.dim(Kind.STUB);
                r.face(1);
                holdOn(r, 1, 28);
                r.after(40, () -> {
                    r.check(stub.sparks == 1 << 1 && stub.pattern == 2 && stub.body().pattern() == 2, "fed, it should leave a spark and a pattern: " + stub.sparks + ", " + stub.pattern);
                    r.check(r.p.getMainHandItem().getCount() == 1, "one should be eaten");
                    r.hold(ItemStack.EMPTY);
                    r.p.setShiftKeyDown(true);
                    r.face(6);
                    r.click(6);
                    r.p.setShiftKeyDown(false);
                    r.check(r.level.getBlockState(r.cell(6)).isAir() && r.p.getMainHandItem().is(darktorch.abyss.AbyssBlocks.STAR_SPECK.get()), "it should come out as it went in");
                    r.after(30, () -> {
                        r.hold(new ItemStack(darktorch.abyss.AbyssBlocks.ASH.get()));
                        r.face(7);
                        BlockPos at = Nooks.isAt(r.home(), r.nook(), r.cell(7)) == null ? r.cell(7) : r.cell(4);
                        r.face(r.nook().cells().indexOf(at));
                        r.click(r.nook().cells().indexOf(at));
                        r.after(Hands.HOLD_GAP + 2, () -> {
                        r.check(r.level.getBlockState(at).is(DimGarden.FLOOR_THING.get()), "ash should go in too");
                        r.check(Nooks.bodies(r.level, r.nook()).stream().anyMatch(d -> d.act() == Dim.HEAD_TILT), "somebody should look at it");
                        r.after(60, () -> {
                            r.check(r.home().size() == 2 && r.nook().outlines.isEmpty(), "nobody comes to Keter's");
                            r.done();
                        });
                        });
                    });
                });
            });
            });
        });
    }

    /** Section 10: the echo, the sitter, the sprout, the little sun, the moon-calf and the last one. */
    private static void habits(GameTestHelper helper) {
        Room r = new Room(helper, 9);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            for (Kind k : List.of(Kind.ECHO, Kind.SITTER, Kind.SPROUT, Kind.LITTLE_SUN, Kind.MOON_CALF, Kind.LAST_ONE)) {
                Resident d = r.home().join(k);
                Nooks.moveIn(d, r.nook(), Arrivals.free(r.nook(), r.home(), r.cell(0)));
            }
            r.nook().askAgain = r.level.getGameTime() + 1000;
            r.after(15, () -> {
                Nook n = r.nook();
                Dim stub = r.dim(Kind.STUB).body(), echo = r.dim(Kind.ECHO).body(), sitter = r.dim(Kind.SITTER).body();
                n.quietUntil = r.level.getGameTime() + 60;
                stub.act(Dim.BOW, 0);
                r.after(14, () -> {
                    r.check(echo.act() == Dim.BOW && echo.actTick() - stub.actTick() >= 10, "the echo should copy its neighbour, a beat late");
                    Deep.idle(r.level, n, r.home(), r.dim(Kind.SITTER));
                    r.check(sitter.act() == Dim.PAT_BESIDE && sitter.actArg() == -1, "the sitter should pat its neighbour");
                    r.face(1);
                    r.punch(1);
                    r.check(r.dim(Kind.SPROUT).body().act() == Dim.LEAF, "a knock should knock the sprout's leaf off");
                    r.check(r.dim(Kind.MOON_CALF).body().is(Dim.ASLEEP) == r.level.getServer().overworld().isBrightOutside(), "the moon-calf should sleep by day");
                    // Lit, and with somebody near.
                    BlockPos lamp = r.pane(7).south(3);
                    r.level.setBlock(lamp, Blocks.GLOWSTONE.defaultBlockState(), 3);
                    r.stand(3);
                    n.litAt = 0;
                    // Two neighbours who happened to begin something together would look at each other instead.
                    n.neighbourAt = n.idleAt = Long.MAX_VALUE;
                    r.after(80, () -> {
                        BlockPos sun = r.dim(Kind.LITTLE_SUN).at();
                        r.check(stub.is(Dim.LOOKS_AT_SPOT) && stub.look().equals(sun), "the others should face the little sun, whoever is near");
                        r.check(r.dim(Kind.LAST_ONE).body().act() == Dim.SHADE, "the last one should shade them");
                        r.level.setBlock(lamp, Blocks.AIR.defaultBlockState(), 3);
                        r.done();
                    });
                });
            });
        });
    }

    /** Section 5, rule 7: in an abyssal light's blackout a resident is only eyes, and is itself again without it. */
    private static void blackout(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Dim d = r.dim(Kind.STUB).body();
            r.check(!d.is(Dim.EYES_ONLY), "it should be all there to begin with");
            Block abyssal = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id("abyssal_lantern"));
            r.check(abyssal != Blocks.AIR, "there should be an abyssal lantern");
            r.set(2, abyssal);
            r.after(60, () -> {
                r.check(d.is(Dim.EYES_ONLY) && d.is(Dim.BLACKOUT) && !d.steppedBack() && r.home().size() == 1, "beside an abyssal lantern it should be only eyes");
                r.check(!Tag.start(r.level, r.nook(), r.p), "and Tag can't be played there");
                r.set(2, Blocks.AIR);
                r.after(60, () -> {
                    r.check(!d.is(Dim.EYES_ONLY) && !d.is(Dim.BLACKOUT), "without it, all of it should show");
                    r.done();
                });
            });
        });
    }

    /** Test 11, section 12: a client is told whose Dims don't know its player, until the third tap. */
    private static void stranger(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.set(0, ModBlocks.DARK_TORCH.get());
        ServerPlayer q = helper.makeMockServerPlayerInLevel();
        q.snapTo(r.p.position());
        r.after(SETTLED, () -> {
            var mine = r.p.getUUID();
            r.check(mine.equals(r.dim(Kind.STUB).body().owner()), "a body should say whose it is");
            r.check(Company.told(q.getUUID()).contains(mine) && !Company.told(mine).contains(mine), "only the stranger should be told they are one");
            taps(r, q, 3);
            r.after(70, () -> {
                r.check(!Company.told(q.getUUID()).contains(mine), "after three taps it should know them");
                r.level.getServer().getPlayerList().remove(q);
                r.done();
            });
        });
    }

    private static void taps(Room r, ServerPlayer q, int left) {
        r.check(Company.told(q.getUUID()).contains(r.p.getUUID()), "three taps should be needed, not " + (3 - left));
        Vec3 at = new Vec3(r.pane(2).getX() + 0.5, r.pane(2).getY() + 0.25, r.pane(2).getZ() + 1);
        q.gameMode.useItemOn(q, r.level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(at, Direction.SOUTH, r.pane(2), false));
        if (left > 1) r.after(20, () -> taps(r, q, left - 1));
    }

    private static void clickAs(Room r, ServerPlayer q, int i) {
        q.snapTo(new Vec3(r.cell(i).getX() + 0.5, r.west.getY() - 1, r.west.getZ() + 4));
        Vec3 at = new Vec3(r.pane(i).getX() + 0.5, r.pane(i).getY() + 0.25, r.pane(i).getZ() + 1);
        q.gameMode.useItemOn(q, r.level, q.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(at, Direction.SOUTH, r.pane(i), false));
    }

    /** Section 12: a friend's lantern, hung with their Dim in it, brings a guest; the two teach each other a trick; and it goes when they do. */
    private static void guest(GameTestHelper helper) {
        Room r = new Room(helper, 9);
        r.set(0, ModBlocks.DARK_TORCH.get());
        ServerPlayer q = helper.makeMockServerPlayerInLevel();
        q.setGameMode(GameType.SURVIVAL);
        q.getAbilities().instabuild = false;
        q.snapTo(r.p.position());
        r.after(SETTLED, () -> {
            Household theirs = r.roost().household(q.getUUID());
            Resident d = theirs.join(Kind.STUB);
            d.out = Resident.Out.CARRIED;
            ItemStack lantern = new ItemStack(ModBlocks.DARK_LANTERN.get());
            Lantern.mark(lantern, q.getUUID());
            q.setItemInHand(InteractionHand.MAIN_HAND, lantern);
            clickAs(r, q, 6);
            r.check(r.level.getBlockState(r.cell(6)).isAir() && r.nook().guests.isEmpty(), "a stranger should hang nothing here");
            r.home().trusted.add(q.getUUID());
            // No rap and no page between them and what is being tried here.
            Nooks.sawPage(r.level, q.getUUID());
            r.nook().askAgain = Long.MAX_VALUE;
            r.after(10, () -> {
                clickAs(r, q, 6);
                r.check(r.level.getBlockState(r.cell(6)).is(ModBlocks.DARK_LANTERN.get()), "a friend's lantern should hang");
                r.after(320, () -> {
                    r.check(d.out == Resident.Out.GUEST && r.nook().guests.contains(d) && d.body() != null && d.body().is(Dim.GUEST) && q.getUUID().equals(d.body().owner()), "their Dim should be a guest");
                    r.check(r.home().size() >= 1 && r.home().yours() != d && theirs.size() == 1, "and still theirs");
                    r.check(theirs.knows(r.p.getUUID()), "and know its host");
                    r.check(r.home().learned.size() == 1 && theirs.learned.size() == 1 && !r.home().learned.equals(theirs.learned), "each should learn one trick: " + r.home().learned + theirs.learned);
                    Household again = Household.load(r.home().save());
                    r.check(again.learned.equals(r.home().learned) && again.acquainted.contains(q.getUUID()), "and keep it");
                    clickAs(r, q, r.nook().cells().indexOf(d.at()));
                    r.check(d.body().act() == Dim.FACE_PRESS, "a tapped guest should come to the glass");
                    q.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    q.setShiftKeyDown(true);
                    clickAs(r, q, 6);
                    q.setShiftKeyDown(false);
                    r.check(d.out == Resident.Out.CARRIED && r.nook().guests.isEmpty() && Lantern.marked(q.getMainHandItem(), q.getUUID()), "with the lantern taken out it should come along");
                    r.after(30, () -> {
                        clickAs(r, q, 6);
                        r.check(d.out == Resident.Out.GUEST, "and be a guest again");
                        q.snapTo(r.p.position().add(0, 0, 60));
                        r.after(40, () -> {
                            r.check(d.out == Resident.Out.HOME && r.nook().guests.isEmpty() && d.body() == null, "it should go home when they leave");
                            r.check(theirs.yours() == d && r.home().yours() != null, "and nobody be lost");
                            r.level.getServer().getPlayerList().remove(q);
                            r.done();
                        });
                    });
                });
            });
        });
    }

    /** Lays a floor under where the player stands, or takes it up. */
    private static void floor(Room r, Block b) {
        for (BlockPos q : BlockPos.betweenClosed(r.west.offset(-3, -2, 1), r.west.offset(r.length + 3, -2, 16))) r.level.setBlock(q, b.defaultBlockState(), 2);
    }

    /** Section 10: into a dark lantern, out by a fire to be fed, in again without it, out at the glass, and home if the lantern is lost. */
    private static void lantern(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        floor(r, Blocks.STONE);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Resident d = r.dim(Kind.STUB);
            Dim body = d.body();
            int at = r.nook().cells().indexOf(d.at());
            r.face(at);
            r.hold(new ItemStack(ModBlocks.DARK_LANTERN.get(), 2));
            r.click(at);
            r.check(d.out == Resident.Out.CARRIED && d.nook() == null && body.act() == Dim.LANTERN && body.actArg() == 0, "it should hop in");
            r.check(Lantern.marked(r.p.getMainHandItem(), r.p.getUUID()) && r.p.getMainHandItem().getCount() == 1 && r.p.getInventory().countItem(r.p.getMainHandItem().getItem()) == 2, "one lantern should hold it, and the other be left");
            r.check(Household.load(r.home().save()).yours().out == Resident.Out.CARRIED, "and be saved so");
            r.after(30, () -> {
                r.check(body.isRemoved() && d.body() == null && d.out == Resident.Out.CARRIED, "nothing should be left at the glass");
                r.check(Lantern.sent(r.p.getUUID()) != null && Lantern.sent(r.p.getUUID())[0] == Kind.STUB.ordinal(), "its owner's client should know of it");
                BlockPos fire = r.west.offset(2, -1, 9);
                r.level.setBlock(fire, Blocks.CAMPFIRE.defaultBlockState(), 3);
                r.p.snapTo(new Vec3(fire.getX() + 0.5, fire.getY(), fire.getZ() - 2.5));
                r.after(45, () -> {
                    r.check(d.body() != null && d.body().is(Dim.LOOSE) && d.body().look().equals(fire), "by a campfire it should sit out");
                    ItemStack held = r.p.getMainHandItem();
                    r.hold(new ItemStack(darktorch.abyss.AbyssBlocks.STAR_SPECK.get(), 3));
                    r.p.getInventory().add(held);
                    for (int i = 0; i < 6; i++) r.after(1 + i * 4, () -> {
                        r.p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, d.body().getBoundingBox().getCenter());
                        r.p.gameMode.useItem(r.p, r.level, r.p.getMainHandItem(), InteractionHand.MAIN_HAND);
                    });
                    r.after(30, () -> {
                        r.check(d.sparks == 1 << 1 && r.p.getMainHandItem().getCount() == 2, "it should have eaten one: " + d.sparks + ", " + r.p.getMainHandItem().getCount());
                        r.level.setBlock(fire, Blocks.AIR.defaultBlockState(), 3);
                        r.after(45, () -> {
                            r.check(d.body() == null && d.out == Resident.Out.CARRIED, "with no fire it should be in its lantern");
                            ItemStack back = ItemStack.EMPTY;
                            for (int i = 0; i < r.p.getInventory().getContainerSize(); i++) if (Lantern.marked(r.p.getInventory().getItem(i), r.p.getUUID())) back = r.p.getInventory().getItem(i).copy();
                            r.p.getInventory().clearContent();
                            r.hold(back);
                            r.face(3);
                            r.click(3);
                            r.check(d.out == Resident.Out.HOME && r.cell(3).equals(d.at()) && d.body() != null && d.body().act() == Dim.LANTERN && d.body().actArg() == 1, "it should hop out at the pane");
                            r.check(!Lantern.marked(r.p.getMainHandItem(), r.p.getUUID()) && r.level.getBlockState(r.cell(3)).isAir(), "leaving a plain lantern in the hand");
                            r.after(40, () -> {
                                int now = r.nook().cells().indexOf(d.at());
                                r.face(now);
                                r.click(now);
                                r.check(d.out == Resident.Out.CARRIED, "it should go in again");
                                r.p.getInventory().clearContent();
                                r.after(40, () -> {
                                    r.check(d.out == Resident.Out.HOME && d.nook() == r.nook() && d.body() != null, "with its lantern lost it should be home");
                                    r.check(Lantern.sent(r.p.getUUID()) == null, "and its owner's client know");
                                    floor(r, Blocks.AIR);
                                    r.done();
                                });
                            });
                        });
                    });
                });
            });
        });
    }

    /** Section 8.3: two taps on an empty pane; it goes dark, everyone looks its way, a wrong tap costs nothing, and the fifth find ends it. */
    private static void seek(GameTestHelper helper) {
        Room r = new Room(helper, 7);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Resident crown = r.home().join(Kind.CROWN);
            Nooks.moveIn(crown, r.nook(), r.cell(4));
            r.after(12, () -> {
                r.face(6);
                r.click(6);
                r.after(7, () -> r.click(6));
                r.after(20, () -> {
                    r.check(Seek.playing(r.nook()) && !Tag.playing(r.nook()), "two taps on an empty pane should begin Seek");
                    r.after(50, () -> find(r, crown, false));
                });
            });
        });
    }

    private static void find(Room r, Resident crown, boolean wrong) {
        Seek s = r.nook().seek;
        Resident d = r.dim(Kind.STUB);
        r.check(s != null, "it should still be on");
        BlockPos at = s.hiding();
        if (at == null) {
            r.after(3, () -> find(r, crown, wrong));
            return;
        }
        r.check(d.body().is(Dim.HIDING) && d.body().to().equals(at), "it should be dark, in its cell");
        r.check(crown.body().is(Dim.EYES_ONLY) && crown.body().look().equals(at), "the others should be eyes that look its way");
        if (!wrong) {
            int other = r.nook().cells().indexOf(s.field.stream().filter(c -> !c.equals(at)).findFirst().orElseThrow());
            r.face(other);
            r.click(other);
            r.check(s.found == 0 && r.nook().seek == s && crown.body().act() == Dim.HEAD_TILT, "a wrong tap should cost nothing, and be answered");
        }
        int found = s.found;
        r.after(7, () -> {
            BlockPos now = s.hiding();
            if (now == null) {
                find(r, crown, true);
                return;
            }
            int i = r.nook().cells().indexOf(now);
            r.face(i);
            r.click(i);
            r.check(s.found == found + 1 && !d.body().is(Dim.HIDING), "it should be found");
            if (s.found < Seek.TO_FIND) {
                r.after(20, () -> find(r, crown, true));
                return;
            }
            r.check(!Seek.playing(r.nook()) && !r.nook().held, "the fifth should end it");
            r.after(110, () -> {
                r.check(!crown.body().is(Dim.EYES_ONLY) && r.home().size() == 2, "and everybody be back");
                r.done();
            });
        });
    }

    /** Section 9: seven are too few; eight left alone lie down like bricks, a tap wakes them, and they go home. */
    private static void heap(GameTestHelper helper) {
        Room r = new Room(helper, 12);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            r.stand(12);
            n.askAgain = Long.MAX_VALUE;
            for (Kind k : List.of(Kind.CROWN, Kind.GRIN, Kind.VEE, Kind.FAN, Kind.STAIR, Kind.PLUME)) Nooks.moveIn(r.home().join(k), n, Arrivals.free(n, r.home(), r.cell(0)));
            r.after(20, () -> {
                r.check(!Heap.begin(r.level, n, r.home()), "seven should be too few");
                Nooks.moveIn(r.home().join(Kind.CROAK), n, Arrivals.free(n, r.home(), r.cell(0)));
                n.nobody = r.level.getGameTime() - Heap.ALONE;
                n.quietUntil = 0;
                r.after(320, () -> {
                    r.check(n.heap != null && n.heap.whole() && n.heap.size() == 8, "eight left alone should have heaped up");
                    java.util.Set<String> places = new java.util.HashSet<>();
                    java.util.Set<BlockPos> cells = new java.util.HashSet<>();
                    for (Resident d : r.home().all()) {
                        r.check(d.body().act() == Dim.HEAP, d.kind + " should be lying down");
                        int layer = d.body().actArg() & 3;
                        r.check(layer <= 2 && (layer == 1) == ((d.body().actArg() & Heap.HALF) != 0) && d.body().actArg() < Heap.ONE_SLEEPER, "a wrong place: " + d.body().actArg());
                        places.add(d.at() + " " + d.body().actArg());
                        cells.add(d.at());
                    }
                    r.check(places.size() == 8 && cells.size() == 3, "each should have a place of its own, over three cells: " + places);
                    r.face(11);
                    r.click(11);
                    r.check(n.heap == null && r.home().all().stream().noneMatch(d -> d.body().act() == Dim.HEAP), "a tap should wake them");
                    r.after(330, () -> {
                        java.util.Set<BlockPos> homes = new java.util.HashSet<>();
                        for (Resident d : r.home().all()) homes.add(d.at());
                        r.check(homes.size() == 8, "and they should go home: " + homes.size());
                        for (Kind k : Kind.values()) r.home().join(k);
                        r.check(Heap.begin(r.level, n, r.home()), "with every kind home they should lie down too");
                        r.after(40, () -> {
                            r.check(r.home().all().stream().anyMatch(d -> d.body() != null && d.body().act() == Dim.HEAP && d.body().actArg() == Heap.ONE_SLEEPER + Heap.ITS_HEAD), "as one long sleeper with a head");
                            r.done();
                        });
                    });
                });
            });
        });
    }

    /** Section 13: eyes, a wave, a cough and two Darkness Matter that are theirs; never twice; and then it shows them a hole. */
    private static void firstNight(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        floor(r, Blocks.STONE);
        BlockPos torch = r.west.offset(1, -1, 4);
        r.level.setBlock(torch, Blocks.TORCH.defaultBlockState(), 3);
        r.p.snapTo(new Vec3(torch.getX() + 0.5, torch.getY(), torch.getZ() + 1.5));
        r.p.setYRot(0);
        r.when(() -> r.light(torch.south(4)) == 10, () -> meeting(r, torch));
    }

    private static void meeting(Room r, BlockPos torch) {
        r.check(r.light(torch.south(4)) == 10, "the torch's light should have spread");
        for (int i = 1; i <= 38; i++) r.steps.after(20 * i, () -> {
            if (!r.cleaned) FirstNight.tick(r.p, true);
        });
        r.after(25, () -> {
            FirstNight m = r.roost().meetings.get(r.p.getUUID());
            r.check(m != null && m.dim().is(Dim.LOOSE) && m.dim().is(Dim.EYES_ONLY), "eyes should open at the edge of the light");
            Dim d = m.dim();
            BlockPos was = d.to();
            r.steps.after(75, () -> {
                r.check(!d.is(Dim.EYES_ONLY) && d.act() == Dim.WAVE && r.level.getBrightness(LightLayer.BLOCK, d.to()) > r.level.getBrightness(LightLayer.BLOCK, was), "it should step into the light and wave");
                r.after(45, () -> {
                    r.check(d.act() == Dim.COUGH && !r.home().gifted, "and cough");
                    r.after(20, () -> {
                        var gift = r.level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, d.getBoundingBox().inflate(8), e -> e.getItem().is(ModBlocks.DARKNESS_MATTER.get()));
                        r.check(r.home().gifted && gift.size() == 1 && gift.getFirst().getItem().getCount() == FirstNight.GIVES, "two Darkness Matter should lie there");
                        gift.getFirst().discard();
                        r.check(Household.load(r.home().save()).gifted, "and it be written down");
                        r.hold(new ItemStack(ModBlocks.DARK_TORCH.get()));
                        r.after(120, () -> {
                            r.check(d.act() == Dim.PAT_FLOOR && r.level.getBlockState(d.to().above()).is(Blocks.STONE) && d.to().getZ() == r.west.getZ(), "it should pat the floor of a hole, not " + d.act() + " at " + d.to());
                            FirstNight.ends(r.level, r.p.getUUID());
                            r.hold(ItemStack.EMPTY);
                            r.after(200, () -> {
                                r.check(!r.roost().meetings.containsKey(r.p.getUUID()), "and with nothing in their hand not come again");
                                r.level.setBlock(torch, Blocks.AIR.defaultBlockState(), 3);
                                floor(r, Blocks.AIR);
                                r.done();
                            });
                        });
                    });
                });
            });
        });
    }

    /** Section 8.3: once it has been beaten at Tag, every other rap asks for Seek. */
    private static void asksSeek(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            r.home().wins = 1;
            n.raps = 1;
            n.touched = r.level.getGameTime() - Tag.IDLE_TICKS;
            n.askAgain = n.quietUntil = 0;
            r.after(12, () -> {
                Dim d = r.dim(Kind.STUB).body();
                r.check(d.act() == Dim.RAP && d.actArg() == 1, "it should rap for Seek");
                r.click(3);
                r.check(Seek.playing(n) && !Tag.playing(n), "and a tap begin it");
                r.stand(30);
                r.after(5, () -> {
                    r.check(!Seek.playing(n) && !n.held && !d.is(Dim.HIDING), "walking off should end it");
                    r.done();
                });
            });
        });
    }

    /** Section 4: however long a run is, its first sixteen cells are the nook, wherever it was finished. */
    private static void longRun(GameTestHelper helper) {
        Room r = new Room(helper, 70);
        r.level.setBlock(r.pane(66), Blocks.AIR.defaultBlockState(), 3);
        r.set(3, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            r.check(r.nook() == null && Nook.find(r.level, r.cell(3)) == null, "with a pane missing at the far end it is open");
            r.level.setBlock(r.pane(66), DimGarden.DUSK_GLASS.get().defaultBlockState(), 3);
            Nooks.changed(r.level, r.pane(66), r.p.getUUID());
            r.after(SETTLED, () -> {
                r.check(r.nook() != null && r.nook().live() && r.nook().cells().size() == Nook.LONGEST && r.nook().cells().getFirst().equals(r.cell(0)), "its first sixteen cells should be a live nook");
                r.check(Nook.find(r.level, r.cell(15)) != null && Nook.find(r.level, r.cell(16)) == null, "and the seventeenth no part of it");
                r.check(r.dim(Kind.STUB) != null && r.dim(Kind.STUB).body() != null, "and somebody should come");
                r.done();
            });
        });
    }

    /** Section 8.2: each win from the second adds a feint, and from the fourth one flare a round hops on and is caught where it lands. */
    private static void harder(GameTestHelper helper) {
        Room r = new Room(helper, 7);
        for (int wins = 0; wins < 14; wins++) {
            int[] now = Tag.feints(wins), was = Tag.feints(Math.max(0, wins - 1));
            int more = java.util.Arrays.stream(now).sum() - java.util.Arrays.stream(was).sum();
            r.check(more == (wins >= 2 && wins <= 9 ? 1 : 0) && java.util.Arrays.stream(now).max().getAsInt() == 2, "after " + wins + " wins: " + java.util.Arrays.toString(now));
        }
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Resident stub = r.dim(Kind.STUB);
            r.home().wins = 4;
            r.home().bestFlare = Tag.LAST_FLARE;
            int[] feints = Tag.feints(4), seen = new int[Tag.TO_WIN], dodged = {0, 0, 0};
            java.util.Set<Integer> lit = new java.util.HashSet<>();
            play(r, (g, t) -> {
                Dim d = stub.body();
                if (d.act() == Dim.FEINT) seen[g.catches] = Math.abs(d.actArg());
                if (g.dodging()) {
                    dodged[0]++;
                    lit.add(d.flareTick());
                    r.check(!g.left().equals(stub.at()) || !d.hopping(), "it should be leaving that pane");
                    int catches = g.catches, misses = g.misses;
                    r.click(r.nook().cells().indexOf(g.left()));
                    r.check(g.catches == catches && g.misses == misses, "a tap before it lands should count for nothing");
                    return;
                }
                if (g.flaring() == null) return;
                if (g.left() != null && dodged[1]++ == 0) {
                    lit.add(d.flareTick());
                    int misses = g.misses, catches = g.catches;
                    // Straight in front of it: from the side the Dim is seen through its neighbour's pane, and a tap there is a catch.
                    r.face(r.nook().cells().indexOf(g.left()));
                    r.click(r.nook().cells().indexOf(g.left()));
                    r.stand(3);
                    r.check(g.misses == misses && g.catches == catches, "nor one meant for the pane it has just left");
                    // This looks a tick after it lands.
                    int rest = d.flareTick() + d.flareLength() - d.now();
                    r.check(rest == g.flareTicks || rest == g.flareTicks - 1, "its belly should have the whole flare left as it lands, not " + rest);
                }
                r.click(r.nook().cells().indexOf(g.flaring()));
            }, g -> {
                r.check(g.catches == Tag.TO_WIN && g.misses == 0, "it should be won: " + g.catches + ", " + g.misses);
                r.check(java.util.Arrays.equals(seen, feints), "the feints should be " + java.util.Arrays.toString(feints) + ", not " + java.util.Arrays.toString(seen));
                r.check(dodged[0] > 0 && dodged[1] == 1 && lit.size() == 1, "one flare, and only one, should have hopped on without going out: " + lit.size());
                r.check(r.home().wins == 5 && r.home().bestFlare == Tag.LAST_FLARE, "the shortest flare should stay as it was");
                r.done();
            });
        });
    }

    /** Section 5 rule 6: a pair that draws nobody, when one of the two is only an outline, and when neither is here; and a light in the very last cell. */
    private static void quietNo(Room old) {
        old.clean();
        Room r = new Room(old.helper, 8);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            // The Stub is a resident and the Fin waits as an outline.
            r.set(3, ModBlocks.DARK_SEA_LANTERN.get());
            r.after(62, () -> {
                Dim stub = r.dim(Kind.STUB).body(), fin = r.nook().outlines.getFirst().body();
                r.when(() -> stub.act() == Dim.LOOK_AWAY && fin.act() == Dim.LOOK_AWAY, () -> {
                    r.check(stub.act() == Dim.LOOK_AWAY && fin.act() == Dim.LOOK_AWAY, "the two of a pair that draws nobody should turn away, outline or not: " + stub.act() + ", " + fin.act());
                    Room one = new Room(old.helper, 2, r.west.getY() + 6);
                    one.home().join(Kind.STUB);
                    one.set(0, ModBlocks.DARK_TORCH.get());
                    r.clean();
                    one.after(SETTLED, () -> {
                        Dim last = one.dim(Kind.STUB).body();
                        one.hold(new ItemStack(ModBlocks.DARK_GLOWSTONE.get()));
                        one.click(1);
                        one.check(one.level.getBlockState(one.cell(1)).is(ModBlocks.DARK_GLOWSTONE.get()), "the last cell should take a light");
                        one.after(14, () -> {
                            one.check(!last.isRemoved() && last.act() == Dim.SHUFFLE, "whoever was in it should shuffle, not " + last.act());
                            one.after(18, () -> {
                                one.check(!last.isRemoved() && last.act() == Dim.PAT_WALL, "and pat the wall, not " + last.act());
                                one.after(50, () -> {
                                    one.check(last.isRemoved() && one.home().size() == 1, "and be gone, but not lost");
                                    one.done();
                                });
                            });
                        });
                    });
                });
            });
        });
    }

    /** Section 16.1: the window belongs to whoever set down its last piece, not to whoever set the light down or stands nearest. */
    private static void finished(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        ServerPlayer other = helper.makeMockServerPlayerInLevel();
        other.connection.markClientLoaded();
        other.setGameMode(GameType.SURVIVAL);
        other.snapTo(r.p.position().add(0, 0, 3));
        r.level.setBlock(r.cell(2).above(), Blocks.AIR.defaultBlockState(), 3);
        r.set(0, ModBlocks.DARK_TORCH.get());
        Nooks.changed(r.level, r.cell(0), r.p.getUUID());
        r.after(4, () -> {
            other.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COBBLESTONE, 2));
            BlockPos beside = r.cell(1).above();
            other.gameMode.useItemOn(other, r.level, other.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(beside).add(0.5, 0, 0), Direction.EAST, beside, false));
            boolean built = r.level.getBlockState(r.cell(2).above()).is(Blocks.COBBLESTONE);
            // And somebody else's block beside the glass a moment later changes nothing.
            r.hold(new ItemStack(Items.COBBLESTONE));
            r.p.gameMode.useItemOn(r.p, r.level, r.p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(r.pane(0).above().north()).add(0, 0, 0.5), Direction.SOUTH, r.pane(0).above().north(), false));
            r.after(SETTLED, () -> {
                Nook n = r.nook();
                boolean theirs = n != null && n.owner().equals(other.getUUID());
                Nooks.empty(r.level, r.roost(), other.getUUID());
                for (Nook at : r.roost().nooksOf(other.getUUID())) r.roost().drop(at);
                r.level.getServer().getPlayerList().remove(other);
                r.check(built, "the last wall should be up");
                r.check(theirs, "whoever set the last wall should own the window");
                r.done();
            });
        });
    }

    /** Section 16.1: a knock is heard past a light, too. */
    private static void allJump(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.set(3, ModBlocks.DARK_GLOWSTONE.get());
        r.after(SETTLED + 30, () -> {
            Resident crown = r.dim(Kind.CROWN);
            if (r.nook().reach(r.dim(Kind.STUB).at()).contains(crown.at())) Nooks.slips(r.level, crown, r.cell(5));
            r.after(20, () -> {
                r.face(1);
                r.punch(1);
                r.check(crown.body().act() == Dim.JUMP, "the one past the light should jump too, not " + crown.body().act());
                r.done();
            });
        });
    }

    /** Two taps where there is no room to play: it pats the wall, and then acts out the room it needs. */
    private static void noTag(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Resident stub = r.dim(Kind.STUB);
            holdOn(r, r.nook().cells().indexOf(stub.at()), 4);
            r.after(14, () -> {
                r.check(!Tag.playing(r.nook()) && stub.body().act() == Dim.PAT_WALL, "it should pat the wall, not " + stub.body().act());
                r.after(Tag.PATS_TICKS, () -> {
                    r.check(stub.body().act() == Dim.MIME && stub.body().actArg() == 0, "and act out the room it wants, not " + stub.body().act());
                    r.done();
                });
            });
        });
    }

    /** Section 16.1: no pane is gone back to while there is another without a print. */
    private static void fresh(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> play(r, (g, t) -> {
            BlockPos at = g.flaring();
            if (at == null) return;
            // Where it was when it chose doesn't count: it always moves on.
            boolean other = g.field.stream().anyMatch(c -> !g.prints.contains(c) && !c.equals(at));
            r.check(!g.prints.contains(at) || !other || g.prints.size() >= g.field.size() - 1, "it went back to a printed pane with others still clean");
            r.click(r.nook().cells().indexOf(at));
        }, g -> {
            r.check(g.catches == Tag.TO_WIN && g.prints.size() == g.field.size(), "every pane should have a print by the end: " + g.prints.size() + " of " + g.field.size());
            r.done();
        }));
    }

    /** Section 16.2: the page names an odd one's pair and want once it has been met, and not before. */
    private static void oddPage(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        r.home().join(Kind.KNOT);
        PageNet.Open page = PageNet.write(r.level.getServer(), r.home());
        r.check(page.odd().equals(List.of(new PageNet.Odd(Kind.KNOT.ordinal(), Kind.VEE.ordinal(), Kind.GRIN.ordinal(), Arrivals.Want.MUSHROOM.ordinal()))), "it should tell of the Knot only: " + page.odd());
        r.done();
    }

    // ---- Drinking (section 16.3) ----

    /** Clicks an ordinary light into a pane's cell, and waits until it is there. */
    private static void offers(Room r, int i, Item light, Runnable then) {
        r.hold(new ItemStack(light, 2));
        r.face(i);
        r.click(i);
        r.after(Hands.HOLD_GAP + 3, () -> {
            r.check(r.p.getMainHandItem().getCount() == 1 && !r.level.getBlockState(r.cell(i)).isAir(), light + " should go into the empty cell");
            r.hold(ItemStack.EMPTY);
            r.stand(3);
            then.run();
        });
    }

    /** Section 16.4: one Dim drinks a light dark in twelve taps, a sip a tap, and it draws its kind. */
    private static void drinks(GameTestHelper helper) {
        Room r = new Room(helper, 12);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> offers(r, 11, Items.COPPER_TORCH, () -> {
            r.check(Drinking.at(r.level, r.cell(11)).left == Drinking.SIPS && r.nook().live(), "a light should go in full, and the window stay live");
            r.nook().askAgain = Long.MAX_VALUE;
            r.nook().invited = 0;
            r.after(12, () -> {
                r.check(r.nook().told.contains(r.p.getUUID()), "whoever is near should have been told how much is in it");
                taps(r, Drinking.SIPS);
            });
        }));
    }

    private static void taps(Room r, int left) {
        if (left == 0) {
            r.after(Drinking.EMPTIES + 4, () -> {
                r.check(r.level.getBlockState(r.cell(11)).is(ModBlocks.DARK_COPPER_TORCH.get()) && Drinking.drunk(r.level, r.cell(11)), "after twelve taps it should have gone dark, not " + r.level.getBlockState(r.cell(11)));
                r.when(() -> r.dim(Kind.FAN) != null, () -> {
                    r.check(r.dim(Kind.FAN) != null, "and it should draw the Fan");
                    r.done();
                });
            });
            return;
        }
        r.click(5);
        r.after(Drinking.AFTER + 8, () -> {
            r.check(Drinking.at(r.level, r.cell(11)).left == left - 1, "one tap should be one sip: " + Drinking.at(r.level, r.cell(11)).left + " left, not " + (left - 1));
            r.check(r.level.getBlockState(r.cell(11)).is(Blocks.COPPER_TORCH), "it should be lit until the last");
            Dim d = r.dim(Kind.STUB).body();
            r.when(() -> d.act() == Dim.DRINK, () -> {
                r.check(d.act() == Dim.DRINK, "it should be seen to drink");
                taps(r, left - 1);
            });
        });
    }

    /** Each of the fifteen families has an ordinary light, which goes dark as its own dark light, facing and hanging as it did. */
    private static void ordinary(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        java.util.Set<Kind> drawn = new java.util.HashSet<>();
        for (Block b : List.of(Blocks.TORCH, Blocks.SOUL_TORCH, Blocks.COPPER_TORCH, Blocks.REDSTONE_TORCH, Blocks.LANTERN, Blocks.CANDLE, Blocks.CAMPFIRE, Blocks.END_ROD, Blocks.GLOWSTONE, Blocks.SEA_LANTERN,
                Blocks.SHROOMLIGHT, Blocks.JACK_O_LANTERN, Blocks.OCHRE_FROGLIGHT, Blocks.CRYING_OBSIDIAN, Blocks.MAGMA_BLOCK)) {
            BlockState s = b == Blocks.CANDLE ? lit(b) : b.defaultBlockState();
            r.check(Drinking.ordinary(b) && Nook.isCellThing(s), b + " should be a light to drink");
            BlockState dark = Drinking.dark(s);
            r.check(Arrivals.lure(dark) == Arrivals.family(b), b + " should go dark as a lure of its own family, not " + dark);
            r.check(Drinking.back(dark).is(b.asItem()), dark + " should come back as " + b);
            drawn.add(Arrivals.lure(dark));
        }
        r.check(drawn.size() == 15, "that should be all fifteen: " + drawn);
        BlockState hangs = Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true);
        r.check(Arrivals.lure(Drinking.dark(hangs)) == Kind.HOOP && Drinking.dark(hangs).getValue(net.minecraft.world.level.block.LanternBlock.HANGING), "a hanging lantern should go on hanging");
        r.check(Drinking.colour(Blocks.VERDANT_FROGLIGHT.defaultBlockState()) == 0x80E080 && Drinking.colour(Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState()) == 0xF0A0D8, "a froglight's light should be its own colour");
        r.check(!Drinking.ordinary(Blocks.REDSTONE_LAMP) && !Drinking.ordinary(ModBlocks.DARK_TORCH.get()) && !Drinking.ordinary(Blocks.STONE), "nothing else should be one");
        r.done();
    }

    /** Puts a light in a cell and has it drunk dark at once. */
    private static void drunk(Room r, int i, Block b) {
        BlockState s = b instanceof net.minecraft.world.level.block.CandleBlock ? lit(b).setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, 3) : b.defaultBlockState();
        r.level.setBlock(r.cell(i), s, 3);
        Drinking.found(r.level, r.nook());
        Drinking.at(r.level, r.cell(i)).left = 0;
    }

    /** What lies about here, as items; and it is cleared away. */
    private static List<ItemStack> lying(Room r) {
        List<ItemStack> out = new ArrayList<>();
        for (var e : r.level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(r.west).inflate(20))) {
            out.add(e.getItem());
            e.discard();
        }
        return out;
    }

    /** With four home, a tap and a knock are one sip, and a feeding and a catch three. */
    private static void worth(GameTestHelper helper) {
        Room r = new Room(helper, 9);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            for (Kind k : List.of(Kind.CROWN, Kind.STAIR, Kind.GRIN)) r.home().join(k);
            Nooks.seat(r.level, r.roost(), r.home());
            r.after(30, () -> offers(r, 8, Items.TORCH, () -> {
                r.nook().askAgain = Long.MAX_VALUE;
                r.nook().invited = 0;
                Drinking.Light light = Drinking.at(r.level, r.cell(8));
                r.face(3);
                r.click(3);
                r.after(30, () -> {
                    r.check(light.left == 11, "a tap should be one sip, though four are home: " + light.left);
                    r.punch(3);
                    r.after(30, () -> {
                        r.check(light.left == 10, "so should a knock: " + light.left);
                        r.hold(new ItemStack(Items.GLOW_BERRIES, 2));
                        holdOn(r, 3, 24);
                        r.after(56, () -> {
                            r.hold(ItemStack.EMPTY);
                            r.check(light.left == 7, "a feeding should be three: " + light.left);
                            r.stand(3);
                            r.when(() -> Tag.start(r.level, r.nook(), r.p), () -> catchOne(r, light));
                        });
                    });
                });
            }));
        });
    }

    private static void catchOne(Room r, Drinking.Light light) {
        r.when(() -> r.nook().round == null || r.nook().round.flaring() != null, () -> {
            r.check(r.nook().round != null, "the round should be on");
            r.click(r.nook().cells().indexOf(r.nook().round.flaring()));
            r.check(r.nook().round.catches == 1, "it should be caught");
            r.after(Drinking.AFTER + 2, () -> {
                r.check(light.left == 4, "and a catch three: " + light.left);
                r.done();
            });
        });
    }

    /** Two lights, the further one put in first. And how much is left, and which came first, last through a save. */
    private static void firstIn(GameTestHelper helper) {
        Room r = new Room(helper, 7);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> offers(r, 6, Items.TORCH, () -> offers(r, 3, Items.LANTERN, () -> {
            r.nook().askAgain = Long.MAX_VALUE;
            r.nook().invited = 0;
            r.face(1);
            r.click(1);
            r.after(30, () -> {
                r.check(Drinking.at(r.level, r.cell(6)).left == 11 && Drinking.at(r.level, r.cell(3)).left == 12, "the one put in first should be drunk first, though the other is nearer");
                var lights = Roost.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, Roost.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, r.roost()).getOrThrow()).getOrThrow().lights.get(r.level.dimension());
                r.check(lights.get(r.cell(6)).left == 11 && lights.get(r.cell(6)).order < lights.get(r.cell(3)).order, "it should all come back from a save");
                r.p.setShiftKeyDown(true);
                r.face(6);
                r.click(6);
                r.p.setShiftKeyDown(false);
                r.check(r.p.getMainHandItem().is(Items.TORCH) && Drinking.at(r.level, r.cell(6)) == null, "taken out half drunk it should be a whole torch, its sips forgotten");
                r.done();
            });
        })));
    }

    /** What a drunk light in each of some cells is just now: "dark", "lit" or something else. */
    private static String states(Room r, int... cells) {
        StringBuilder out = new StringBuilder();
        for (int i : cells) {
            BlockState s = r.level.getBlockState(r.cell(i));
            out.append(Drinking.ordinary(s.getBlock()) ? "lit " : Drinking.drunk(r.level, r.cell(i)) ? "dark " : s.getBlock() + " ");
        }
        return out.toString().trim();
    }

    /** Section 16.4 item 1: whatever part of the window goes, its drunk lights are lit in that very tick, and dark again as soon as it is back. The room never loses light to them. */
    private static void shutOnly(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            drunk(r, 2, Blocks.GLOWSTONE);
            drunk(r, 4, Blocks.TORCH);
            r.after(20, () -> {
                r.check(states(r, 2, 4).equals("dark dark"), "both should be drunk dark: " + states(r, 2, 4));
                record Part(String what, BlockPos at) {}
                for (Part w : List.of(new Part("ceiling", r.cell(3).above()), new Part("floor", r.cell(1).below()), new Part("back", r.cell(5).north()), new Part("pane", r.pane(3)),
                        new Part("west end", r.cell(0).west()), new Part("east end", r.cell(5).east()), new Part("lamp's pane", r.pane(4)), new Part("lamp's back", r.cell(2).north()))) {
                    BlockState was = r.level.getBlockState(w.at);
                    for (Block instead : List.of(Blocks.AIR, Blocks.GLASS, Blocks.WATER, Blocks.FIRE)) {
                        r.level.setBlock(w.at, instead.defaultBlockState(), 3);
                        r.check(states(r, 2, 4).equals("lit lit"), "with " + instead + " for its " + w.what + " they should be lit at once: " + states(r, 2, 4));
                        r.level.setBlock(w.at, was, 3);
                        r.check(states(r, 2, 4).equals("dark dark"), "with its " + w.what + " back they should be dark at once: " + states(r, 2, 4));
                    }
                }
                // A change nothing is told of, as some commands make.
                r.level.setBlock(r.cell(3).above(), Blocks.AIR.defaultBlockState(), 2);
                r.after(1, () -> {
                    r.check(states(r, 2, 4).equals("lit lit"), "a silent change should be seen to by the end of its tick: " + states(r, 2, 4));
                    r.level.setBlock(r.cell(3).above(), Blocks.STONE.defaultBlockState(), 2);
                    r.after(1, () -> {
                        r.check(states(r, 2, 4).equals("dark dark"), "and a silent mending too: " + states(r, 2, 4));
                        // Only drunk lights left, and the glass open to the room.
                        r.set(0, Blocks.AIR);
                        r.after(20, () -> {
                            DarknessField field = DarknessField.of(r.level);
                            r.check(field.at(r.cell(3)) > 0, "they should darken their window");
                            r.level.setBlock(r.pane(3), Blocks.AIR.defaultBlockState(), 3);
                            darkOut(r, field, 12, () -> {
                                // All of its glass gone, and the window with it; and then glazed again.
                                for (int i = 0; i < 6; i++) r.level.setBlock(r.pane(i), Blocks.AIR.defaultBlockState(), 3);
                                r.when(() -> r.nook() == null, () -> r.after(50, () -> {
                                    r.check(r.nook() == null && states(r, 2, 4).equals("lit lit"), "the window should be forgotten, and its lights lit");
                                    for (int i = 0; i < 6; i++) r.level.setBlock(r.pane(i), DimGarden.DUSK_GLASS.get().defaultBlockState(), 3);
                                    r.check(states(r, 2, 4).equals("dark dark"), "glazed again they should be dark with no new sips: " + states(r, 2, 4));
                                    r.when(() -> r.nook() != null && r.nook().live(), () -> {
                                        r.check(r.nook() != null && r.nook().live(), "and make it a window again");
                                        r.done();
                                    });
                                }));
                            });
                        });
                    });
                });
            });
        });
    }

    /** For some ticks, no darkness anywhere before the glass. */
    private static void darkOut(Room r, DarknessField field, int left, Runnable then) {
        for (BlockPos q : BlockPos.betweenClosed(r.pane(0).south(), r.pane(5).south(4))) r.check(field.at(q) == 0, "an open window should lend the room no darkness, " + left + " ticks before the end at " + q);
        if (left == 0) then.run();
        else r.after(1, () -> darkOut(r, field, left - 1, then));
    }

    /** Everything a player might try to come away with a dark light their Dims have drunk. */
    private static void heist(GameTestHelper helper) {
        Room r = new Room(helper, 12);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            lying(r);
            Block[] in = {Blocks.CANDLE, Blocks.GLOWSTONE, Blocks.TORCH, Blocks.SEA_LANTERN, Blocks.CAMPFIRE, Blocks.JACK_O_LANTERN, Blocks.REDSTONE_TORCH, Blocks.SHROOMLIGHT, Blocks.OCHRE_FROGLIGHT};
            for (int i = 0; i < in.length; i++) drunk(r, 3 + i, in[i]);
            r.after(20, () -> {
                r.check(states(r, 3, 4, 5, 6, 7, 8, 9, 10, 11).equals("dark dark dark dark dark dark dark dark dark"), "all should be drunk dark: " + states(r, 3, 4, 5, 6, 7, 8, 9, 10, 11));
                List<ItemStack> got = new ArrayList<>();
                // Through the glass.
                r.p.setShiftKeyDown(true);
                r.face(3);
                r.click(3);
                r.p.setShiftKeyDown(false);
                r.check(r.p.getMainHandItem().is(Items.CANDLE) && r.p.getMainHandItem().getCount() == 3 && r.level.getBlockState(r.cell(3)).isAir(), "three candles should come out as three candles, not " + r.p.getMainHandItem());
                // Reached through a shut window, as only a cheat can; and broken by the game itself.
                r.hold(new ItemStack(Items.NETHERITE_PICKAXE));
                r.p.gameMode.destroyBlock(r.cell(4));
                List<ItemStack> one = lying(r);
                r.check(one.size() == 1 && one.getFirst().is(Items.GLOWSTONE), "broken while dark it should drop as itself, not " + one);
                r.level.destroyBlock(r.cell(6), true);
                one = lying(r);
                r.check(one.size() == 1 && one.getFirst().is(Items.SEA_LANTERN), "whoever breaks it, not " + one);
                // Its floor broken from outside: it falls as a torch.
                r.p.gameMode.destroyBlock(r.cell(5).below());
                one = lying(r);
                r.check(one.stream().anyMatch(s -> s.is(Items.TORCH)) && r.level.getBlockState(r.cell(5)).isAir(), "with no floor it should fall as a torch, not " + one);
                got.addAll(one);
                r.level.setBlock(r.cell(5).below(), Blocks.STONE.defaultBlockState(), 3);
                // A wall broken and the light behind it in the same tick.
                r.p.gameMode.destroyBlock(r.cell(8).north());
                r.check(states(r, 7, 8, 9, 10, 11).equals("lit lit lit lit lit"), "one wall gone and all should be lit: " + states(r, 7, 8, 9, 10, 11));
                r.p.gameMode.destroyBlock(r.cell(8));
                one = lying(r);
                r.check(one.stream().anyMatch(s -> s.is(Items.JACK_O_LANTERN)), "mined, it should be a jack o'lantern: " + one);
                got.addAll(one);
                // The place of one that is gone is nobody's: a real dark light set there is the player's own.
                r.set(8, ModBlocks.DARK_JACK_O_LANTERN.get());
                r.level.setBlock(r.cell(8).north(), Blocks.STONE.defaultBlockState(), 3);
                r.p.setShiftKeyDown(true);
                r.hold(ItemStack.EMPTY);
                r.face(8);
                r.click(8);
                r.p.setShiftKeyDown(false);
                r.check(r.p.getMainHandItem().is(ModBlocks.DARK_JACK_O_LANTERN.get().asItem()), "a dark light that was put in should come out dark, not " + r.p.getMainHandItem());
                r.hold(ItemStack.EMPTY);
                // A piston and TNT at a shut window.
                BlockPos piston = r.cell(10).above(2), boom = r.pane(9).south(2);
                r.level.setBlock(piston, Blocks.PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.piston.PistonBaseBlock.FACING, Direction.DOWN), 3);
                r.level.setBlock(piston.above(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
                r.level.explode(null, boom.getX() + 0.5, boom.getY() + 0.5, boom.getZ() + 0.5, 5, Level.ExplosionInteraction.TNT);
                r.after(8, () -> {
                    r.check(states(r, 7, 9, 10, 11).equals("dark dark dark dark"), "neither should reach them: " + states(r, 7, 9, 10, 11));
                    r.level.setBlock(piston.above(), Blocks.AIR.defaultBlockState(), 3);
                    // The last pane gone, and at once a piston and TNT again.
                    for (int i = 0; i < 12; i++) r.level.setBlock(r.pane(i), Blocks.AIR.defaultBlockState(), 3);
                    r.when(() -> r.nook() == null, () -> {
                        r.check(r.nook() == null && states(r, 7, 9, 10, 11).equals("lit lit lit lit"), "with its glass gone they should be lit: " + states(r, 7, 9, 10, 11));
                        BlockPos side = r.cell(12);
                        r.level.setBlock(r.cell(8), Blocks.AIR.defaultBlockState(), 3);
                        r.level.setBlock(side, Blocks.PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.piston.PistonBaseBlock.FACING, Direction.WEST), 3);
                        r.level.setBlock(side.above(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
                        r.after(8, () -> {
                            r.check(r.level.getBlockState(r.cell(10)).is(Blocks.OCHRE_FROGLIGHT), "in no window it should be pushed like any light, not " + states(r, 9, 10, 11));
                            r.level.explode(null, r.cell(10).getX() + 0.5, r.cell(10).getY() + 0.5, r.cell(10).getZ() + 1.5, 5, Level.ExplosionInteraction.TNT);
                            got.addAll(lying(r));
                            r.check(r.level.getBlockState(r.cell(10)).isAir(), "and blown up like any");
                            // The candles, and what is still standing.
                            for (ItemStack s : got) r.check(!(s.getItem() instanceof net.minecraft.world.item.BlockItem b && b.getBlock() instanceof darktorch.block.DarkSource) || s.is(ModBlocks.DARK_TORCH.get().asItem()), "a dark light got out: " + s);
                            r.after(25, () -> {
                                r.check(Drinking.at(r.level, r.cell(9)) == null && Drinking.at(r.level, r.cell(10)) == null, "the marks should go with the lights");
                                r.level.setBlock(side.above(), Blocks.AIR.defaultBlockState(), 2);
                                r.level.setBlock(side, Blocks.AIR.defaultBlockState(), 2);
                                r.level.setBlock(piston, Blocks.AIR.defaultBlockState(), 2);
                                r.done();
                            });
                        });
                    });
                });
            });
        });
    }

    /** A lit block shuts a window in and a dark one doesn't: where one window's light is another's floor only one of them can be dark, and they settle on it at once. */
    private static void stacked(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        // The second one's west cell is over the first one's east cell.
        for (int i = 2; i < 5; i++) {
            for (BlockPos q : List.of(r.cell(i).above(2), r.cell(i).above().north(), i == 2 ? r.cell(2).above() : r.cell(i))) r.level.setBlock(q, Blocks.STONE.defaultBlockState(), 3);
            r.level.setBlock(r.pane(i).above(), DimGarden.DUSK_GLASS.get().defaultBlockState(), 3);
            r.level.setBlock(r.cell(i).above(), Blocks.AIR.defaultBlockState(), 3);
        }
        r.level.setBlock(r.cell(5).above(), Blocks.STONE.defaultBlockState(), 3);
        r.level.setBlock(r.cell(1).above(), Blocks.STONE.defaultBlockState(), 3);
        BlockPos low = r.cell(2), high = low.above();
        r.level.setBlock(low, Blocks.GLOWSTONE.defaultBlockState(), 3);
        r.level.setBlock(high, Blocks.GLOWSTONE.defaultBlockState(), 3);
        r.check(Nook.find(r.level, low) != null && Nook.find(r.level, high) != null, "both should be shut to begin with");
        var lights = r.roost().lights.computeIfAbsent(r.level.dimension(), k -> new java.util.HashMap<>());
        lights.put(low, new Drinking.Light(0, 1));
        lights.put(high, new Drinking.Light(0, 2));
        r.after(2, () -> {
            boolean first = Drinking.drunk(r.level, low), second = Drinking.drunk(r.level, high);
            r.check(first != second, "one of them, and one only, should be dark: " + first + second);
            steady(r, low, high, first, 20);
        });
    }

    private static void steady(Room r, BlockPos low, BlockPos high, boolean first, int left) {
        r.check(Drinking.drunk(r.level, low) == first && Drinking.drunk(r.level, high) != first, "and it should stay so");
        if (left > 0) {
            r.after(1, () -> steady(r, low, high, first, left - 1));
            return;
        }
        r.level.setBlock(first ? low : high, Blocks.STONE.defaultBlockState(), 3);
        r.check(Drinking.drunk(r.level, first ? high : low), "with stone in its place the other should go dark");
        for (BlockPos q : BlockPos.betweenClosed(r.cell(-1), r.pane(6).above(2))) r.level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        Drinking.forget(r.level, low);
        Drinking.forget(r.level, high);
        r.done();
    }

    /** Standing by drinks nothing, and nor does a visitor's tap while the owner is further off than 32 blocks. */
    private static void away(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> offers(r, 4, Items.TORCH, () -> {
            ServerPlayer other = helper.makeMockServerPlayerInLevel();
            other.connection.markClientLoaded();
            other.setGameMode(GameType.SURVIVAL);
            r.nook().askAgain = Long.MAX_VALUE;
            r.after(230, () -> {
                int still = Drinking.at(r.level, r.cell(4)).left;
                r.stand(Drinking.HOME + 4);
                clickAs(r, other, 2);
                r.after(40, () -> {
                    int left = Drinking.at(r.level, r.cell(4)).left;
                    r.stand(20);
                    clickAs(r, other, 2);
                    r.after(40, () -> {
                        int now = Drinking.at(r.level, r.cell(4)).left;
                        r.level.getServer().getPlayerList().remove(other);
                        r.check(still == Drinking.SIPS, "nothing should be drunk by the clock");
                        r.check(left == Drinking.SIPS, "nor with its owner away");
                        r.check(now == Drinking.SIPS - 1, "with them back a tap should be a sip again, whoever taps: " + now);
                        r.done();
                    });
                });
            });
        }));
    }

    /** Section 16.4 item 6: with a light in their owner's hand and a cell for it, the nearest pats that cell's floor and drinks from nothing, and again a while later. */
    private static void asksLight(GameTestHelper helper) {
        Room r = new Room(helper, 4);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Dim d = r.dim(Kind.STUB).body();
            r.hold(new ItemStack(Items.STICK));
            r.nook().quietUntil = 0;
            r.after(12, () -> {
                r.check(d.act() != Dim.PAT_FLOOR && r.nook().asksAt == 0, "a stick is nothing to ask for");
                r.hold(new ItemStack(Items.GLOWSTONE));
                r.when(() -> d.act() == Dim.PAT_FLOOR, () -> {
                    int first = d.actTick();
                    r.check(d.act() == Dim.PAT_FLOOR && d.actArg() == 1 && d.look().equals(r.cell(2)), "it should pat the floor of the empty cell beside it: " + d.act() + ", " + d.actArg());
                    r.when(() -> d.act() == Dim.DRINK, () -> {
                        r.check(d.act() == Dim.DRINK && d.actArg() == 1 && d.is(Dim.LOOKS_AT_PLAYER), "and mime drinking");
                        r.when(() -> d.act() == Dim.PAT_FLOOR, () -> {
                            int apart = d.actTick() - first;
                            r.check(apart >= Drinking.ASKS_EVERY && apart <= Drinking.ASKS_EVERY + 40, "and ask again in about eight seconds, not " + apart + " ticks");
                            r.hold(ItemStack.EMPTY);
                            r.done();
                        });
                    });
                });
            });
        });
    }

    /** Section 16.4 item 4: what the garden plays is among the friendly creatures' sounds; and the Crown chimes at its own idle. */
    private static void soundGroup(GameTestHelper helper) {
        Room r = new Room(helper, 4);
        r.set(0, ModBlocks.DARK_GLOWSTONE.get());
        r.home().join(Kind.STUB);
        r.after(SETTLED, () -> {
            java.util.Map<String, net.minecraft.sounds.SoundSource> heard = new java.util.HashMap<>();
            Consumer<net.neoforged.neoforge.event.PlayLevelSoundEvent.AtPosition> ear = e -> {
                if (e.getLevel() == r.level && e.getSound() != null && e.getPosition().closerThan(Vec3.atCenterOf(r.cell(1)), 10)) heard.put(e.getSound().value().location().toString(), e.getSource());
            };
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(ear);
            try {
                r.face(1);
                r.click(1);
                r.punch(1);
                Deep.signature(r.level, r.dim(Kind.CROWN));
            } finally {
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(ear);
            }
            for (String s : List.of("tap", "knock", "chime")) r.check(heard.get(DimSounds.NAMESPACE + ":" + s) == net.minecraft.sounds.SoundSource.NEUTRAL, s + " should be a friendly creature's sound: " + heard);
            r.done();
        });
    }

    /** With nobody in the window a light stays in the hand; one that has a Dim at the pane is only shown it; held, it is food. */
    private static void taken(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.set(0, ModBlocks.DARK_SEA_LANTERN.get());
        r.after(SETTLED, () -> {
            r.check(r.nook().live() && r.home().size() == 0, "only an outline should be here");
            r.face(4);
            for (Item i : List.of(Items.GLOWSTONE, Items.TORCH)) {
                r.hold(new ItemStack(i, 2));
                r.click(4);
            }
            r.after(Hands.HOLD_GAP + 3, () -> {
                r.check(r.level.getBlockState(r.cell(4)).isAir() && r.level.getBlockState(r.pane(4).south()).isAir() && r.p.getMainHandItem().getCount() == 2, "with nobody to drink it, it should not go in, nor onto the glass");
                r.set(4, ModBlocks.DARK_TORCH.get());
                r.after(SETTLED, () -> {
                    Resident stub = r.dim(Kind.STUB);
                    int at = r.nook().cells().indexOf(stub.at()), free = at == 2 ? 1 : 2;
                    r.hold(new ItemStack(Items.TORCH, 3));
                    r.face(at);
                    r.click(at);
                    r.after(12, () -> {
                        r.check(r.p.getMainHandItem().getCount() == 3 && r.level.getBlockState(stub.at()).isAir(), "at a Dim's own pane a click should only show it");
                        r.face(free);
                        holdOn(r, free, 24);
                        r.after(40, () -> {
                            r.check(r.p.getMainHandItem().getCount() == 2 && r.level.getBlockState(r.cell(free)).isAir() && stub.belly() == Hands.food(new ItemStack(Items.TORCH)), "held at an empty cell it should be fed, not set down");
                            r.done();
                        });
                    });
                });
            });
        });
    }

    /** Section 5 rule 6: a light whose Dim is home in no window, and a pair whose Dim finds no free cell. */
    private static void answersMore(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_LANTERN.get());
        r.home().join(Kind.HOOP);
        r.home().join(Kind.STUB);
        r.after(SETTLED, () -> {
            Resident stub = r.dim(Kind.STUB), hoop = r.dim(Kind.HOOP);
            r.nook().askAgain = Long.MAX_VALUE;
            r.hold(new ItemStack(ModBlocks.DARK_LANTERN.get()));
            int pane = r.nook().cells().indexOf(stub.at());
            r.face(pane);
            r.click(pane);
            r.check(stub.out == Resident.Out.CARRIED, "your Dim should be in the lantern");
            r.after(40, () -> {
            r.set(5, ModBlocks.DARK_TORCH.get());
            r.after(16, () -> {
                r.check(hoop.body() != null && hoop.body().act() == Dim.HEAD_TILT && hoop.body().look().equals(r.cell(5)), "with your own Dim out, somebody else should look at its light, not " + (hoop.body() == null ? "gone" : hoop.body().act() + " at " + hoop.body().look() + r.cell(5) + hoop.at() + r.nook().live() + stub.nook()));
                for (Kind k : List.of(Kind.FAN, Kind.GRIN, Kind.CROWN)) r.home().join(k);
                Nooks.seat(r.level, r.roost(), r.home());
                r.after(30, () -> {
                    r.check(r.nook().open().size() == 4 && r.home().all().stream().filter(d -> d.nook() != null).count() == 4, "every cell should be full");
                    // Two cells from the lantern, in a cell somebody is in: the pair draws the Bell, and there is nowhere for it.
                    r.hold(new ItemStack(ModBlocks.DARK_COPPER_TORCH.get()));
                    r.click(2);
                    r.after(16, () -> {
                        r.check(r.home().tried.containsValue("BELL") && !r.home().has(Kind.BELL), "the pair should have been tried, and nobody have come");
                        r.check(Nooks.bodies(r.level, r.nook()).stream().anyMatch(d -> d.act() == Dim.SHUFFLE), "they should shuffle up: there is no room");
                        r.done();
                    });
                });
            });
            });
        });
    }

    /** They turn to a light in the room with a player there too, and glance at the player between. */
    private static void roomLight(GameTestHelper helper) {
        Room r = new Room(helper, 4);
        BlockPos lamp = r.pane(3).south(3);
        r.level.setBlock(lamp, Blocks.GLOWSTONE.defaultBlockState(), 3);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Resident stub = r.dim(Kind.STUB);
            int[] seen = {0, 0};
            r.nook().askAgain = Long.MAX_VALUE;
            looks(r, stub, lamp, seen, 200);
        });
    }

    private static void looks(Room r, Resident stub, BlockPos lamp, int[] seen, int left) {
        if (left == 0) {
            r.check(seen[0] > seen[1] && seen[1] > 0, "it should look mostly at the light, and now and then at the player: " + seen[0] + ", " + seen[1]);
            r.level.setBlock(lamp, Blocks.AIR.defaultBlockState(), 3);
            r.done();
            return;
        }
        if (stub.body().is(Dim.LOOKS_AT_SPOT) && stub.body().look().equals(lamp)) seen[0]++;
        if (stub.body().is(Dim.LOOKS_AT_PLAYER)) seen[1]++;
        r.after(1, () -> looks(r, stub, lamp, seen, left - 1));
    }

    // ---- Raising (section 17) ----

    /** The same Dim with everything a first life could give it. */
    private static Resident raised(Household h, int body, int flame) {
        Resident d = h.yours();
        for (int i = 0; i < 4; i++) d.knacks[i] = 10;
        d.grown = Dim.grown(body, flame, 1);
        d.beat = 1;
        h.pennants |= 1;
        d.wears();
        return d;
    }

    /** An elder with a grown body, in the record. */
    private static Resident elder(Household h, int body, int lives) {
        Resident e = new Resident(Kind.STUB);
        e.elder = true;
        e.grown = Dim.grown(body, Dim.WARM, 0);
        e.lives = lives;
        e.knacks[body - 1] = 20;
        h.add(e);
        return e;
    }

    /** 17.4, the record: a line of Stubs each keep who they are; a save from before loads; and nobody unknown is lost. */
    private static void line(GameTestHelper helper) {
        java.util.UUID owner = java.util.UUID.randomUUID();
        Household h = new Household(owner);
        Resident first = h.join(Kind.STUB);
        first.name = "Wick";
        first.belly(0x123456);
        first.sparks = 5;
        first.bond = -3;
        first.drank[1] = 4;
        first.learnt.add(Dim.BOW);
        h.join(Kind.CROWN);
        raised(h, Dim.COWL, Dim.COLD);
        Resident second = Line.passes(h, first);
        second.knacks[2] = 9;
        Household again = Household.load(h.save());
        Resident a = again.numbered(first.id), b = again.numbered(second.id);
        boolean kept = again.size() == 3 && a != null && b != null && again.yours() == b && a.elder && !b.elder && a.name.equals("Wick") && a.belly() == 0x123456 && a.grown == first.grown && a.bond == -3
                && a.drank[1] == 4 && a.learnt.contains(Dim.BOW) && b.lives == 1 && b.litBy == a.id && b.sparks == 5 && b.knacks[2] == 9 && b.knacks[0] == 2 && again.pennants == 1 && again.line().equals(List.of(a, b));
        again.yours(a);
        kept &= Household.load(again.save()).yours().name.equals("Wick");
        // As it was written before there were lines.
        CompoundTag old = h.save();
        for (String k : List.of("yours", "ids", "pennants")) old.remove(k);
        old.putInt("wins", 5);
        var list = old.getListOrEmpty("residents");
        list.remove(2);
        for (int i = 0; i < list.size(); i++) for (String k : List.copyOf(list.getCompoundOrEmpty(i).keySet()))
            if (!List.of("kind", "build", "belly", "tuft", "pattern", "arrival", "lean", "sparks", "name", "bent_wick").contains(k)) list.getCompoundOrEmpty(i).remove(k);
        Household before = Household.load(old);
        boolean loads = before.size() == 2 && before.yours() != null && before.yours().name.equals("Wick") && before.yours().sparks == 5 && before.yours().points() == 0 && !before.yours().elder
                && before.get(Kind.CROWN).knack(Dim.GLOW) == 4 && before.yours().id != before.get(Kind.CROWN).id && before.yours().rounds == Firsts.ROUNDS - 1;
        if (!kept) throw helper.assertionException(Component.literal("two of a line should each be kept as they were: " + again.save()));
        if (!loads) throw helper.assertionException(Component.literal("an older save should load: " + before.save()));
        helper.succeed();
    }

    /** 17.4: with more Dims than cells, or than the 48 awake, elders sleep in the record, and wake when there is room. Yours always has a cell. */
    private static void lineRoom(GameTestHelper helper) {
        Room r = new Room(helper, 4);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Household h = r.home();
            for (int i = 0; i < Nooks.AWAKE + 4; i++) elder(h, Dim.LEAPER, i);
            Resident young = new Resident(Kind.STUB);
            young.lives = 60;
            h.add(young);
            h.yours(young);
            Nooks.seat(r.level, r.roost(), h);
            r.check(young.nook == r.nook() && h.each().stream().filter(d -> d.nook != null).count() == 3, "yours should have a cell, and the others the rest");
            r.check(Household.load(h.save()).size() == h.size() && h.size() == Nooks.AWAKE + 6, "and nobody be lost");
            Resident sleeps = h.all().stream().filter(d -> d.nook == null).findFirst().orElseThrow();
            for (Resident d : h.all()) if (d.nook != null && d != young) d.out = Resident.Out.CARRIED;
            Nooks.seat(r.level, r.roost(), h);
            r.check(sleeps.nook == r.nook(), "with room again the first of the sleepers should wake");
            r.done();
        });
    }

    /** 17.1: the rising price, the cap, the player's own shortening, and what the others pick up. */
    private static void knackPrice(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        Household h = new Household(java.util.UUID.randomUUID());
        Resident d = h.join(Kind.STUB);
        int[] at = new int[21];
        int things = 0;
        while (d.knacks[0] < 20 && things < 100) {
            things++;
            if (Knacks.earns(d, 0, 0)) at[d.knacks[0]] = things;
        }
        if (at[5] != 5 || at[10] != 15 || at[15] != 30 || at[20] != 50) wrong.add("twenty points should be fifty finished things: " + java.util.Arrays.toString(at));
        if (Knacks.earns(d, 0, 0) || d.towards[0] != 0) wrong.add("no more than twenty in one knack in a first life");
        if (Knacks.shorten(d, 0)) wrong.add("nothing should be taken before the cap");
        for (int i = 0; i < 200; i++) Knacks.earns(d, 1, 0);
        if (d.points() != 40 || d.knacks[0] != 20 || Knacks.earns(d, 2, 0) || d.knacks[2] != 0) wrong.add("at the cap points should stop, and push nothing out: " + java.util.Arrays.toString(d.knacks));
        if (!Knacks.shorten(d, 0) || d.knacks[0] != 19 || !Knacks.earns(d, 2, 0) || d.points() != 40) wrong.add("the player should be able to make room for another");
        if (Knacks.cap(0) != 40 || Knacks.cap(1) != 48 || Knacks.cap(5) != 80 || Knacks.cap(9) != 80 || Knacks.single(0) != 20 || Knacks.single(1) != 24 || Knacks.single(5) != 40) wrong.add("each life should hold more, to 80 and 40 in the sixth");
        Resident eased = new Resident(Kind.STUB);
        eased.knacks[0] = 5;
        if (!Knacks.earns(eased, 0, 1) || !Knacks.earns(new Resident(Kind.STUB), 0, 1)) wrong.add("in a School a point should cost one thing fewer, and never less than one");
        for (Kind k : Kind.values()) {
            Resident r = new Resident(k);
            if (k == Kind.STUB ? r.points() != 0 : r.points() < 2 || r.points() > 6 || java.util.Arrays.stream(r.knacks).filter(i -> i > 0).count() != 1) wrong.add("a gift of two to six points in one knack: " + k + java.util.Arrays.toString(r.knacks));
        }
        d.elder = true;
        if (Knacks.shorten(d, 0) || Knacks.earns(d, 3, 0)) wrong.add("an elder's knacks should stay as they are");
        if (!wrong.isEmpty()) throw helper.assertionException(Component.literal(String.join("; ", wrong)));
        helper.succeed();
    }

    /** Plays a round of Tag to its end, catching it so many times and then no more. */
    private static void loses(Room r, ServerPlayer p, int catches, Runnable then) {
        r.when(() -> !r.nook().held && r.level.getGameTime() >= r.nook().busyUntil, () -> {
            r.check(Tag.start(r.level, r.nook(), p), "Tag should start");
            Tag round = r.nook().round;
            Runnable over = () -> r.when(() -> !Tag.playing(r.nook()), then);
            if (catches == 0) over.run();
            else r.when(() -> round.flaring() != null, () -> {
                Tag.tapped(p, r.level, r.nook(), round.flaring(), Vec3.atCenterOf(r.nook().pane(round.flaring())));
                over.run();
            });
        });
    }

    /** 17.1: a round of Tag and a game of Seek count for the owner, won or lost; a visitor's, one that is left, and anything less count for nothing. */
    private static void finishes(GameTestHelper helper) {
        Room r = new Room(helper, 5);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Resident d = r.home().yours(), vee = r.home().join(Kind.VEE);
            Nooks.seat(r.level, r.roost(), r.home());
            r.nook().askAgain = Long.MAX_VALUE;
            ServerPlayer q = helper.makeMockServerPlayerInLevel();
            q.connection.markClientLoaded();
            q.snapTo(r.p.position());
            loses(r, q, 1, () -> {
                r.check(d.points() == 0 && d.towards[0] == 0 && d.rounds == 0 && vee.towards[0] == 0, "a visitor's round should earn nothing");
                r.level.getServer().getPlayerList().remove(q);
                r.nook().askAgain = Long.MAX_VALUE;
                r.when(() -> !r.nook().held, () -> {
                    r.check(Tag.start(r.level, r.nook(), r.p), "Tag should start");
                    r.after(3, () -> {
                        r.stand(20);
                        r.after(3, () -> {
                            r.check(!Tag.playing(r.nook()) && d.points() == 0, "nor one that is left");
                            r.stand(3);
                            loses(r, r.p, 0, () -> loses(r, r.p, 1, () -> {
                                r.check(d.knacks[Dim.SPRING] == 1 && d.points() == 1 && d.rounds == 1 && d.body().knack(Dim.SPRING) == 1, "a round finished should be a point of Spring: " + java.util.Arrays.toString(d.knacks));
                                r.check(vee.towards[Dim.SPRING] == 1 && vee.knacks[Dim.SPRING] == 6, "and a third of one for a housemate");
                                r.check(Seek.start(r.level, r.nook(), r.p), "Seek should start");
                                finds(r, () -> {
                                    r.check(d.knacks[Dim.SLIP] == 1 && Firsts.done(d, Firsts.SEEK) && !Firsts.done(d, Firsts.TAG), "a game of Seek should be a point of Slip, and its first");
                                    r.done();
                                });
                            }));
                        });
                    });
                });
            });
        });
    }

    private static void finds(Room r, Runnable then) {
        if (!Seek.playing(r.nook())) {
            then.run();
            return;
        }
        r.when(() -> !Seek.playing(r.nook()) || r.nook().seek.hiding() != null, () -> {
            if (Seek.playing(r.nook())) r.nook().seek.tap(r.level, r.nook().seek.hiding(), null);
            r.after(1, () -> finds(r, then));
        });
    }

    /** A torch set down by a player's own hand, on the floor before the window. */
    private static void setsTorch(Room r, ServerPlayer p, int before) {
        BlockPos floor = r.pane(before).south().below();
        r.level.setBlock(floor.above(), Blocks.AIR.defaultBlockState(), 2);
        r.level.setBlock(floor, Blocks.STONE.defaultBlockState(), 2);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH));
        p.gameMode.useItemOn(p, r.level, p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false));
    }

    /** 17.1: a light drunk dark and a torch show, each only for what its owner did. */
    private static void finishesMore(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Resident d = r.home().yours();
            r.nook().askAgain = Long.MAX_VALUE;
            // By a machine: nobody's.
            torch(r, 1);
            r.check(r.nook().show != null, "a torch should start the show");
            r.when(() -> r.nook().show == null, () -> {
                r.check(d.points() == 0 && d.towards[Dim.GLOW] == 0, "a show nobody set down should earn nothing");
                setsTorch(r, r.p, 2);
                r.check(r.nook().show != null, "a torch set down by hand should start one: " + r.level.getBlockState(r.pane(2).south()));
                r.when(() -> r.nook().show == null, () -> {
                    r.check(d.knacks[Dim.GLOW] == 1 && !Firsts.done(d, Firsts.SHOW), "its owner's should be a point of Glow");
                    r.set(5, Blocks.SOUL_TORCH);
                    r.when(() -> Drinking.at(r.level, r.cell(5)) != null, () -> {
                        java.util.UUID other = java.util.UUID.randomUUID();
                        for (int i = 0; i < 11; i++) Drinking.answered(r.level, r.nook(), r.cell(1), 1, other);
                        r.after(Drinking.AFTER + 2, () -> {
                            r.check(Drinking.at(r.level, r.cell(5)).left == 1 && Drinking.at(r.level, r.cell(5)).by.isEmpty(), "sips for somebody else should be nobody's");
                            Drinking.answered(r.level, r.nook(), r.cell(1), 1, r.p.getUUID());
                            r.after(Drinking.AFTER + 2, () -> {
                                r.check(d.knacks[Dim.THIRST] == 1 && d.drank[1] == 1 && Firsts.done(d, Firsts.DRINK), "a light it helped drink dark should be a point of Thirst, and feed a cold flame");
                                d.knacks[Dim.THIRST] = 10;
                                r.check(Knacks.sip(d) == 2, "its sip should count double from ten");
                                d.knacks[Dim.THIRST] = 20;
                                r.check(Knacks.sip(d) == 3, "and triple from twenty");
                                r.done();
                            });
                        });
                    });
                });
            });
        });
    }

    private static Course course(Room r) { return Course.read(r.level, Nook.find(r.level, r.cell(1)).cells()); }

    /** 17.2: a course is what stands in the cells; and the things that make a window something are legal in one. */
    private static void course(GameTestHelper helper) {
        Room r = new Room(helper, 9);
        r.check(course(r) == null, "with no note block there should be no course");
        r.set(0, Blocks.NOTE_BLOCK);
        r.check(Nook.find(r.level, r.cell(1)).cells().size() == 9, "a note block should be a cell thing");
        for (Block b : List.of(Blocks.LECTERN, Blocks.CANDLE)) {
            r.set(4, b);
            r.check(Nook.find(r.level, r.cell(1)).cells().size() == 9, b + " should be one");
        }
        r.set(1, ModBlocks.DARK_TORCH.get());
        r.set(2, Blocks.TORCH);
        r.level.setBlock(r.cell(3), Blocks.WATER_CAULDRON.defaultBlockState(), 2);
        r.set(4, ModBlocks.ABYSSAL_TORCH.get());
        r.set(5, Blocks.AIR);
        r.check(course(r).pieces().equals(List.of(Course.Piece.HURDLE, Course.Piece.POST, Course.Piece.SWIM, Course.Piece.DARK, Course.Piece.SPRINT, Course.Piece.SPRINT, Course.Piece.SPRINT, Course.Piece.SPRINT)), "wrong: " + course(r).pieces());
        r.set(6, ModBlocks.DARK_GLOWSTONE.get());
        r.check(course(r).cells().size() == 5, "a full block should end the course");
        r.set(4, ModBlocks.DARK_GLOWSTONE.get());
        r.check(course(r) == null, "and too short a one is none");
        r.set(4, Blocks.AIR);
        r.set(6, Blocks.AIR);
        r.set(0, Blocks.AIR);
        r.set(8, Blocks.NOTE_BLOCK);
        r.check(course(r).bell().equals(r.cell(8)) && course(r).cells().getFirst().equals(r.cell(7)) && course(r).cells().size() == 8, "from the other end it should run the other way");
        r.set(8, Blocks.AIR);
        r.set(4, Blocks.NOTE_BLOCK);
        r.check(course(r) == null, "one in the middle should be no start");
        Resident d = new Resident(Kind.STUB);
        r.set(4, Blocks.AIR);
        r.set(8, Blocks.NOTE_BLOCK);
        r.check(course(r).asks(d) == Dim.THIRST, "two of water and light should ask for Thirst");
        r.level.setBlock(r.cell(3), Blocks.AIR.defaultBlockState(), 2);
        r.level.setBlock(r.cell(2), Blocks.AIR.defaultBlockState(), 2);
        r.check(course(r).asks(d) == Dim.SPRING, "a hurdle should ask for Spring");
        r.done();
    }

    private static Course laid(Course.Piece... pieces) {
        List<BlockPos> cells = new ArrayList<>();
        for (int i = 1; i <= pieces.length; i++) cells.add(new BlockPos(i, 0, 0));
        return new Course(BlockPos.ZERO, cells, List.of(pieces));
    }

    private static Run.Runner runner(int... knacks) { return new Run.Runner(null, -1, knacks, null, null, 0, Run.CHEER, false, null); }

    /** 17.2, from the numbers: how long a race takes, what cheering is worth, and that every caller has a course that beats it and one that doesn't. */
    private static void raceRules(GameTestHelper helper) {
        var S = Course.Piece.SPRINT;
        var H = Course.Piece.HURDLE;
        var P = Course.Piece.POST;
        var W = Course.Piece.SWIM;
        var D = Course.Piece.DARK;
        List<String> wrong = new ArrayList<>();
        Course open = laid(S, S, S, S, S, S, S, S), all = laid(H, H, P, W, D, H, P, W), mixed = laid(H, S, P, S, W, S, D, S);
        for (Course c : List.of(open, all, mixed)) for (int k : new int[] {0, 5, 10, 20, 40}) {
            double s = Run.over(c, runner(k, k, k, k), false) / 20.0;
            if (s < 12 || s > 25) wrong.add("a nine-cell race should take 12 to 25 seconds, not " + s + " with " + k + " on " + c.pieces());
        }
        int plain = Run.over(mixed, runner(5, 5, 5, 5), false), cheered = Run.over(mixed, runner(5, 5, 5, 5), true), strong = Run.over(laid(H, H, H, S, S, S, S, S), runner(0, 0, 0, 0), false) - Run.over(laid(H, H, H, S, S, S, S, S), runner(10, 0, 0, 0), false);
        if (plain - cheered < strong / 2 || plain - cheered > strong * 2) wrong.add("all the cheers should be worth about one knack's difference: " + (plain - cheered) + " and " + strong);
        Course[] weak = {laid(P, P, P, P, S, P, P, P), laid(W, W, W, W, S, W, W, W), laid(S, S, S, S, S, S, S, S), laid(H, H, H, H, S, H, H, H), laid(D, S, S, S), laid(P, P, P, P, P, P, P, P)};
        Course[] its = {laid(H, H, H, H, H, H, H, H), laid(D, D, D, D, D, D, D, D), laid(D, D, D, D, D, D, D, D), laid(P, P, P, P, P, P, P, P), laid(P, H, P, H, P, H, P, H), laid(H, H, H, H, H, H, H, H)};
        for (int c = 0; c < Callers.COUNT; c++) {
            // One in its first life that is good at two things, as its caller's course asks.
            int[] mine = {15, 5, 5, 15};
            if (Run.over(weak[c], runner(mine), true) >= Run.over(weak[c], Run.Runner.of(c, 0, null), false)) wrong.add("caller " + c + " should lose where it is weak: " + Run.over(weak[c], runner(mine), true) + " to " + Run.over(weak[c], Run.Runner.of(c, 0, null), false));
            if (Run.over(its[c], runner(0, 0, 0, 0), true) <= Run.over(its[c], Run.Runner.of(c, 0, null), false)) wrong.add("and win where it is strong, against one that isn't: " + c);
            for (int life = 1; life < 6; life++) if (Run.over(its[c], Run.Runner.of(c, life, null), false) > Run.over(its[c], Run.Runner.of(c, life - 1, null), false) || java.util.Arrays.stream(Callers.knacks(c, life, false)).sum() <= java.util.Arrays.stream(Callers.knacks(c, life - 1, false)).sum())
                wrong.add("caller " + c + " should come back stronger in life " + life);
            if (Callers.demand(c, 0) != null || Callers.demand(c, 1) == null) wrong.add("caller " + c + " should want something from the second life on");
            if (!Callers.met(laid(H, H, H, P, P, W, D, S), Callers.demand(c, 3))) wrong.add("a course with all of it should do for " + c);
        }
        if (Run.next(open, 0, false, new int[] {10, 0, 0, 0}) != 2 || Run.next(open, 0, false, new int[] {9, 0, 0, 0}) != 1 || Run.next(mixed, 7, true, new int[] {20, 0, 0, 0}) != 6) wrong.add("from ten points of Spring it should clear two open cells, and only open ones");
        if (!wrong.isEmpty()) throw helper.assertionException(Component.literal(String.join("; ", wrong)));
        helper.succeed();
    }

    /** 17.2: a whole race. The course is as it was; a tap too soon, in time and too late; a point, a first and a pennant for the owner. */
    private static void race(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, Blocks.NOTE_BLOCK);
        r.set(3, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            r.check(n != null && n.live() && n.course != null, "a window with a note block should be live, and a course");
            n.askAgain = Long.MAX_VALUE;
            r.set(5, Blocks.TORCH);
            r.home().join(Kind.VEE);
            r.after(25, () -> {
                Resident d = r.home().yours();
                BlockPos home = d.at();
                List<BlockState> was = n.cells().stream().map(r.level::getBlockState).toList();
                int left = Drinking.at(r.level, r.cell(5)).left;
                r.face(0);
                r.hold(ItemStack.EMPTY);
                r.click(0);
                r.check(Run.racing(n) && n.run.part == Run.Part.CALLED && n.run.caller() == Dim.HOPPER && n.held, "a tap on the note block should call the first caller");
                Dim hopper = n.run.other.body;
                r.check(hopper.is(Dim.CALLER) && hopper.caller() == Dim.HOPPER && hopper.act() == Dim.RUN_READY && d.body().act() == Dim.RUN_READY, "both should line up");
                int[] seen = new int[4];
                r.when(() -> n.run.part == Run.Part.RACES, () -> {
                    Run run = n.run;
                    Resident vee = r.dim(Kind.VEE);
                    r.check(vee.body() == null || vee.body().act() == Dim.WATCH_RUN, "the others should watch");
                    r.check(run.mine.body.flareLength() == Run.FLICKER, "its belly should flicker");
                    int second = n.cells().indexOf(run.course.cells().get(run.mine.to));
                    run.tap(r.p, r.level, r.cell(second == 1 ? 2 : 1), null);
                    r.check(!run.mine.clean, "a tap on another pane should do nothing");
                    run.tap(r.p, r.level, r.cell(second), null);
                    r.check(run.mine.clean, "one on the pane it is about to reach should count");
                    r.when(() -> run.mine.off, () -> {
                        r.check((d.body().actArg() & Dim.RUN_CLEAN) != 0 && d.body().act() == Dim.RUN_CELL, "with a clean stride");
                        run.tap(r.p, r.level, r.cell(second), null);
                        r.check(run.cheers(run.mine) == null, "a tap once it is off is too late");
                        cheers(r, run, () -> {
                            r.check(run.part == Run.Part.OVER && run.winner == run.mine, "cheered all the way on a course with a post it should beat the Hopper");
                            r.check(d.body().act() == Dim.RUN_END && d.body().actArg() == 1, "and be glad");
                            r.check((d.beat & 1) != 0 && r.home().pennants == 1, "and have its pennant");
                            r.check(Firsts.done(d, Firsts.RUN) && d.points() == 1, "and a first, and one point");
                            r.when(() -> !Run.racing(n), () -> r.after(30, () -> {
                                r.check(!n.held && home.equals(d.at()) && d.body().to().equals(home), "then it should be back where it was: " + d.body().to() + " not " + home);
                                r.check(hopper.isRemoved(), "and the caller gone");
                                r.check(n.cells().stream().map(r.level::getBlockState).toList().equals(was) && Drinking.at(r.level, r.cell(5)).left == left, "the course should be as it was");
                                r.click(0);
                                r.check(n.run.caller() == Dim.BRIGHT_ONE, "the next should be the Bright One");
                                r.after(12, () -> {
                                    r.click(0);
                                    r.check(n.run.caller() == Dim.HOPPER, "and another tap call the Hopper back: " + n.run.caller());
                                    r.stand(20);
                                    r.after(3, () -> {
                                        r.check(!Run.racing(n) && !n.held && d.points() == 1, "with its player gone it should be off, and earn nothing");
                                        r.done();
                                    });
                                });
                            }));
                        });
                    });
                });
            });
        });
    }

    /** Taps in time before every cell until the race is over. */
    private static void cheers(Room r, Run run, Runnable then) {
        if (run.part != Run.Part.RACES) {
            then.run();
            return;
        }
        BlockPos at = run.cheers(run.mine);
        if (at != null && !run.mine.clean) run.tap(r.p, r.level, at, null);
        r.steps.after(1, () -> cheers(r, run, then));
    }

    /** 17.2: in a line's second life a caller first acts out what it wants. */
    private static void demands(GameTestHelper helper) {
        Room r = new Room(helper, 8);
        r.set(0, Blocks.NOTE_BLOCK);
        r.set(2, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            n.askAgain = Long.MAX_VALUE;
            Resident d = r.home().yours();
            d.lives = 1;
            r.home().pennants = 1;
            r.face(0);
            r.hold(ItemStack.EMPTY);
            r.click(0);
            r.check(n.run.caller() == Dim.HOPPER && n.run.part == Run.Part.MIMES && n.run.other.body.act() == Dim.MIME && n.run.other.body.actArg() == Callers.MIME_HURDLES, "it should act out three hurdles");
            r.when(() -> !Run.racing(n), () -> {
                r.check(d.points() == 0 && d.firsts == 0, "that is no race");
                r.set(3, ModBlocks.DARK_LANTERN.get());
                r.set(4, ModBlocks.DARK_LANTERN.get());
                r.after(25, () -> {
                    r.click(0);
                    r.check(n.run.part == Run.Part.CALLED, "with three of them it should line up");
                    r.when(() -> !Run.racing(n), () -> {
                        r.check(Firsts.done(d, Firsts.RACED), "and racing the strongest its line has beaten is one of a later life's deeds");
                        r.done();
                    });
                });
            });
        });
    }

    /** 17.2: a friend's Dim that is staying is who one races first; each owner cheers their own, and nobody gets a pennant. */
    private static void raceFriends(GameTestHelper helper) {
        Room r = new Room(helper, 9);
        r.set(0, Blocks.NOTE_BLOCK);
        r.set(2, ModBlocks.DARK_TORCH.get());
        ServerPlayer q = helper.makeMockServerPlayerInLevel();
        q.setGameMode(GameType.SURVIVAL);
        q.getAbilities().instabuild = false;
        q.snapTo(r.p.position());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            n.askAgain = Long.MAX_VALUE;
            Household theirs = r.roost().household(q.getUUID());
            Resident guest = theirs.join(Kind.STUB);
            guest.out = Resident.Out.CARRIED;
            ItemStack lantern = new ItemStack(ModBlocks.DARK_LANTERN.get());
            Lantern.mark(lantern, q.getUUID());
            q.setItemInHand(InteractionHand.MAIN_HAND, lantern);
            r.home().trusted.add(q.getUUID());
            clickAs(r, q, 5);
            r.when(() -> guest.out == Resident.Out.GUEST && guest.body() != null && !guest.body().steppedBack() && n.course != null && n.course.pieces().get(4) == Course.Piece.HURDLE, () -> {
                n.touched = r.level.getGameTime();
                r.home().acquainted.add(q.getUUID());
                r.face(0);
                r.hold(ItemStack.EMPTY);
                r.click(0);
                r.check(Run.racing(n) && n.run.other.who == guest && guest.body().act() == Dim.RUN_READY, "the friend's Dim should line up");
                r.when(() -> n.run.part == Run.Part.RACES, () -> {
                    Run run = n.run;
                    run.tap(q, r.level, run.cheers(run.other), null);
                    r.check(run.other.clean && !run.mine.clean, "its owner should cheer it, and not the other");
                    r.when(() -> run.part == Run.Part.OVER, () -> {
                        r.check(r.home().pennants == 0 && theirs.pennants == 0 && run.winner != null, "such a race should give no pennants");
                        r.check(r.home().yours().points() == 1 && guest.points() == 1, "and each a point: " + r.home().yours().points() + ", " + guest.points());
                        r.level.getServer().getPlayerList().remove(q);
                        r.when(() -> !Run.racing(n), r::done);
                    });
                });
            });
        });
    }

    /** 17.3, from a prepared record: body, flame, bearing and each heirloom. */
    private static void becomes(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        Household h = new Household(java.util.UUID.randomUUID());
        Resident d = h.join(Kind.STUB);
        for (int k = 0; k < 4; k++) {
            java.util.Arrays.fill(d.knacks, 3);
            d.knacks[k] = 8;
            if (Growing.body(Growing.look(h, d)) != Dim.LEAPER + k) wrong.add("the strongest knack should make the body: " + k);
        }
        java.util.Arrays.fill(d.knacks, 5);
        d.raised[2] = 9;
        if (Growing.body(Growing.look(h, d)) != Dim.COWL) wrong.add("of equals, the last one raised");
        for (int f = 0; f < 3; f++) {
            java.util.Arrays.fill(d.drank, 1);
            d.drank[f] = 3;
            if (Growing.flame(Growing.look(h, d)) != f + 1) wrong.add("what it drank most should make the flame: " + f);
        }
        for (int bond : new int[] {-2, 0, 5}) {
            d.bond = bond;
            if ((Growing.look(h, d) >> 6 & 3) != (bond > 0 ? 1 : bond < 0 ? 2 : 0)) wrong.add("its bond should make its bearing: " + bond);
        }
        for (Growing.Heirloom x : Growing.HEIRLOOMS) {
            Household line = new Household(java.util.UUID.randomUUID());
            Resident young = line.join(Kind.STUB);
            young.knacks[x.knack()] = 9;
            young.knacks[x.second()] = 7;
            Resident one = elder(line, x.one(), 0);
            if (Growing.body(Growing.look(line, young)) != Dim.LEAPER + x.knack()) wrong.add("one elder should be too few for " + x);
            elder(line, x.other(), 1);
            if (Growing.body(Growing.look(line, young)) != x.body()) wrong.add("both elders and both knacks should make " + x);
            one.elder = false;
            if (Growing.body(Growing.look(line, young)) == x.body()) wrong.add("only elders count for " + x);
        }
        int i = 0;
        for (int first = 0; first < Firsts.COUNT; first++) {
            if (Growing.ready(d) && d.grown == 0) i++;
            if (first < Firsts.COUNT - 1 || d.firsts != 0) Firsts.first(h, d, first);
        }
        if (i != 0 || !Growing.ready(d)) wrong.add("all seven firsts, and no fewer, should make it ready");
        d.lives = 1;
        d.firsts = 3;
        if (Growing.ready(d)) wrong.add("a later life needs all three deeds");
        Firsts.first(h, d, Firsts.SHOW);
        Firsts.deed(h, d, Firsts.ELDER);
        if (d.firsts != 7 || !Growing.ready(d)) wrong.add("and only those");
        if (!wrong.isEmpty()) throw helper.assertionException(Component.literal(String.join("; ", wrong)));
        helper.succeed();
    }

    /** 17.3: the last first at a show with five in the row, the shadow, and the change at the next show, last of all. */
    private static void growsUp(GameTestHelper helper) {
        Room r = new Room(helper, 8);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            Household h = r.home();
            Resident d = h.yours();
            n.askAgain = Long.MAX_VALUE;
            for (Kind k : List.of(Kind.CROWN, Kind.GRIN, Kind.VEE, Kind.FAN)) Nooks.moveIn(h.join(k), n, Arrivals.free(n, h, r.cell(0)));
            d.firsts = (1 << Firsts.COUNT) - 1 & ~(1 << Firsts.SHOW) & ~(1 << Firsts.FIVE);
            d.knacks[Dim.THIRST] = 4;
            d.drank[2] = 1;
            r.after(20, () -> {
                r.check(!Firsts.done(d, Firsts.FIVE), "four housemates are too few");
                Nooks.moveIn(h.join(Kind.STAIR), n, Arrivals.free(n, h, r.cell(0)));
                r.after(20, () -> {
                    r.check(Firsts.done(d, Firsts.FIVE) && d.body().shadow() == 0, "five are a first");
                    setsTorch(r, r.p, 1);
                    r.check(n.show != null, "the show should begin");
                    r.when(() -> n.show == null, () -> {
                        int shadow = d.body().shadow();
                        r.check(Growing.ready(d) && d.grown == 0 && shadow == Dim.grown(Dim.CASK, Dim.STRANGE, 0), "after the last first its shadow should show a Cask with a strange flame: " + shadow);
                        d.knacks[Dim.SLIP] = 9;
                        Growing.refresh(h);
                        r.check(d.body().shadow() == Dim.grown(Dim.COWL, Dim.STRANGE, 0), "and follow what changes");
                        torch(r, 4);
                        r.when(() -> n.show == null, () -> {
                            r.check(d.grown == 0, "a show that isn't its owner's should change nothing");
                            setsTorch(r, r.p, 2);
                            r.when(() -> d.grown != 0, () -> {
                                r.check(n.show != null && h.each().stream().allMatch(o -> o == d || o.body().flareTick() != 0 && o.body().flareTick() < d.body().flareTick()), "it should flare last of all");
                                r.check(d.body().act() == Dim.GROW_UP && d.body().actArg() == d.grown && d.grown == Dim.grown(Dim.COWL, Dim.STRANGE, 0) && d.body().grown() == 0, "and become what its shadow said");
                                r.check(Tag.start(r.level, n, r.p), "even with a game begun in the middle of it");
                                r.after(59, () -> r.when(() -> d.body().grown() == d.grown, () -> {
                                    r.check(d.body().grown() == d.grown && d.body().shadow() == 0 && Household.load(h.save()).yours().grown == d.grown, "for good");
                                    r.done();
                                }));
                            });
                        });
                    });
                });
            });
        });
    }

    /** 17.4: a candle set beside it stays unlit; a tap does nothing, a held hand passes the flame on; the elder is kept and can be played with again. */
    private static void passesOn(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            Household h = r.home();
            Resident d = h.yours();
            n.askAgain = Long.MAX_VALUE;
            r.check(!Line.ready(d) && !Line.awaits(r.p, r.level, n, r.cell(2)), "a young one passes nothing on");
            raised(h, Dim.BEACON, Dim.COLD);
            d.sparks = 0b101;
            d.belly(0x2848D8);
            int at = n.cells().indexOf(d.at()), beside = at + 1;
            r.check(Line.ready(d) && Bond.wants(r.level, n, h, d).contains(Bond.PASS), "a grown one at its cap with a pennant should ask");
            var page = PageNet.write(r.level.getServer(), h);
            r.check(page.raised().starts().equals(List.of(2, 2, 2, 2)), "and the page say what the young one starts with");
            r.face(beside);
            r.hold(new ItemStack(Items.CANDLE, 2));
            r.click(beside);
            r.after(12, () -> {
                r.check(Line.candle(r.level.getBlockState(r.cell(beside))), "a candle set beside it should stay unlit: " + r.level.getBlockState(r.cell(beside)));
                r.hold(ItemStack.EMPTY);
                r.click(beside);
                r.after(24, () -> {
                    r.check(h.size() == 1 && !d.elder, "a tap should light nothing");
                    r.face(beside);
                    holdOn(r, beside, Hands.HOLD_TICKS + 4);
                    r.after(Hands.HOLD_TICKS + 5, () -> {
                        Resident young = h.yours();
                        r.check(young != d && d.elder && h.size() == 2 && d.body().act() == Dim.LIGHT_WICK, "a held hand should: " + d.body().act());
                        r.after(Line.LIGHTS + 2, () -> {
                            r.check(r.level.getBlockState(r.cell(beside)).isAir() && young.body() != null && r.cell(beside).equals(young.at()) && young.body().act() == Dim.KINDLE, "the candle should be the young one");
                            r.check(young.lives == 1 && young.sparks == 0b101 && java.util.Arrays.equals(young.knacks, new int[] {2, 2, 2, 2}) && young.streak == Growing.COLOURS[1] && young.body().streak() == young.streak && young.body().lives() == 1 && young.grown == 0 && Knacks.cap(young.lives) == 48,
                                    "with every spark, a quarter of each knack, a cold streak and a ring");
                            r.check(d.grown == Dim.grown(Dim.BEACON, Dim.COLD, 1) && d.points() == 40 && d.belly() == 0x2848D8 && d.body().is(Dim.ELDER) && d.nook() == n, "and the elder as it was");
                            r.after(80, () -> {
                                r.check(young.nook() == n && d.nook() == n && !young.at().equals(d.at()), "both at home");
                                int old = n.cells().indexOf(d.at());
                                r.face(old);
                                r.check(h.yours() == young, "the young one is yours");
                                r.punch(old);
                                r.after(5, () -> {
                                    r.punch(old);
                                    r.check(h.yours() == d, "two knocks on the elder's pane should make it yours again");
                                    r.after(20, () -> {
                                        r.check(Tag.start(r.level, n, r.p), "and it should play");
                                        r.when(() -> !Tag.playing(n), () -> {
                                            r.check(d.points() == 40 && d.towards[0] == 0 && young.points() == 8, "without growing any more");
                                            r.check(!Line.ready(d), "nor passing on again");
                                            Household again = Household.load(h.save());
                                            r.check(again.size() == 2 && again.yours().id == d.id && again.line().size() == 2, "all of it kept");
                                            r.done();
                                        });
                                    });
                                });
                            });
                        });
                    });
                });
            });
        });
    }

    /** 17.5: an ask answered is a step Near, a palm one Apart, and nothing else moves it. */
    private static void bond(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            Household h = r.home();
            Resident d = h.yours();
            int at = n.cells().indexOf(d.at());
            n.askAgain = Long.MAX_VALUE;
            r.face(at);
            r.hold(ItemStack.EMPTY);
            holdOn(r, at, 20);
            r.after(24, () -> {
                r.check(d.bond == 0 && d.body().act() != Dim.PALM, "a hand on the glass with nothing asked should move nothing");
                r.when(() -> r.level.getGameTime() >= n.quietUntil, () -> {
                    int now = n.cells().indexOf(d.at());
                    r.face(now);
                    Bond.asks(r.level, n, h, d, Bond.SHOW);
                    r.check(d.body().act() == Dim.ASK && d.body().actArg() == Bond.SHOW, "it should ask");
                    holdOn(r, now, 20);
                    r.after(21, () -> {
                        r.check(d.bond == -1 && d.body().act() == Dim.PALM && d.body().bond() == -1 && Bond.now(r.level, h) == null, "a palm while it asks should be one step Apart: " + d.bond + ", " + d.body().act());
                        r.after(100, () -> {
                            Bond.asks(r.level, n, h, d, Bond.SHOW);
                            Bond.answered(r.level, h, java.util.UUID.randomUUID(), Bond.SHOW);
                            Bond.answered(r.level, h, r.p.getUUID(), Bond.RIDE);
                            r.check(d.bond == -1, "somebody else's answer, or another, should move nothing");
                            setsTorch(r, r.p, 2);
                            r.check(d.bond == 0, "a show it asked for should be one step Near");
                            r.when(() -> n.show == null, () -> {
                                h.ask = new Bond.Ask(Bond.SHOW, d, n, r.level.getGameTime() + 5);
                                r.after(20, () -> {
                                    r.check(d.bond == 0 && Bond.now(r.level, h) == null, "an ask let pass should move nothing");
                                    // It raps; on its own pane a tap is a yes only once it is let go.
                                    n.askAgain = n.quietUntil = 0;
                                    n.touched = r.level.getGameTime() - Tag.IDLE_TICKS;
                                    n.others = 0;
                                    r.when(() -> n.invited != 0, () -> {
                                        int here = n.cells().indexOf(d.at());
                                        r.face(here);
                                        r.click(here);
                                        r.check(!Tag.playing(n), "it might be a palm yet");
                                        r.when(() -> Tag.playing(n), () -> {
                                            r.check(Tag.playing(n) && d.bond == 1, "a tap should be a yes, and a step Near");
                                            r.done();
                                        });
                                    });
                                });
                            });
                        });
                    });
                });
            });
        });
    }

    /** 17.2, the School: with no elder they face the lectern; with one, a trick at a time, a deed, an easier point; and two act out an heirloom. */
    private static void school(GameTestHelper helper) {
        Room r = new Room(helper, 8);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            Household h = r.home();
            Resident d = h.yours();
            d.lives = 2;
            n.askAgain = n.neighbourAt = n.idleAt = Long.MAX_VALUE;
            r.hold(new ItemStack(Items.LECTERN));
            r.face(6);
            r.click(6);
            r.check(r.level.getBlockState(r.cell(6)).is(Blocks.LECTERN), "a lectern should go in through the glass");
            r.when(() -> n.lectern != null && d.body().look().equals(r.cell(6)), () -> {
                r.check(d.body().look().equals(r.cell(6)) && d.body().is(Dim.LOOKS_AT_SPOT), "with nobody to teach them they should face the lectern");
                Resident a = elder(h, Dim.LEAPER, 0), b = elder(h, Dim.COWL, 1);
                Nooks.moveIn(a, n, r.cell(4));
                Nooks.moveIn(b, n, r.cell(5));
                r.check(School.eases(r.level, n, h, d, Dim.SPRING) == 1 && School.eases(r.level, n, h, d, Dim.SLIP) == 1 && School.eases(r.level, n, h, d, Dim.GLOW) == 0, "a point in an elder's best knack should cost less there");
                r.after(20, () -> {
                    n.playAt = 1;
                    r.when(() -> a.body().act() == Dim.ACT_OUT, () -> {
                        r.check(a.body().act() == Dim.ACT_OUT && a.body().actArg() == Dim.FLICKER && b.body().act() == Dim.ACT_OUT, "a Leaper and a Cowl should act out the Flicker");
                        n.lessonAt = 1;
                        r.when(() -> d.body().act() == Dim.LEARN, () -> {
                            r.check(a.body().act() == Dim.TEACH, "then a lesson");
                            r.when(() -> !d.learnt.isEmpty(), () -> {
                                r.check(d.learnt.contains(School.trick(h, a)) && Firsts.done(d, Firsts.LEARNED), "a trick learned should be kept, and a deed");
                                r.done();
                            });
                        });
                    });
                });
            });
        });
    }

    /** 17.2, the Watch: in sight through its own pane, not behind a wall, not off to the side, and once. */
    private static void watch(GameTestHelper helper) {
        Room r = new Room(helper, 6);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            Household h = r.home();
            Resident d = h.yours();
            n.askAgain = n.neighbourAt = n.idleAt = Long.MAX_VALUE;
            BlockPos before = n.pane(d.at()).south(5);
            var zombie = EntityTypes.ZOMBIE.create(r.level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            zombie.setNoAi(true);
            zombie.setNoGravity(true);
            zombie.snapTo(before.getX() + 0.5, before.getY() - 1, before.getZ() + 0.5);
            BlockPos wall = n.pane(d.at()).south(2);
            for (BlockPos q : BlockPos.betweenClosed(wall.offset(-3, -3, 0), wall.offset(3, 3, 0))) r.level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
            r.level.addFreshEntity(zombie);
            r.check(!Watch.sees(r.level, n, d.at(), zombie), "nothing should be seen through a wall");
            r.after(45, () -> {
                r.check(!h.warned.contains(zombie.getUUID()) && d.body().act() != Dim.POINT, "nor told of");
                for (BlockPos q : BlockPos.betweenClosed(wall.offset(-3, -3, 0), wall.offset(3, 3, 0))) r.level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
                r.check(Watch.sees(r.level, n, d.at(), zombie), "with it gone it should be seen");
                zombie.snapTo(before.getX() + 5.5, before.getY() - 1, before.getZ() + 0.5);
                r.check(!Watch.sees(r.level, n, d.at(), zombie), "but not past the edge of its own pane");
                zombie.snapTo(before.getX() + 0.5, before.getY() - 1, before.getZ() + 9.5);
                r.check(!Watch.sees(r.level, n, d.at(), zombie), "nor beyond twelve blocks");
                zombie.snapTo(before.getX() + 0.5, before.getY() - 1, before.getZ() + 0.5);
                r.when(() -> h.warned.contains(zombie.getUUID()), () -> {
                    r.check(d.body().act() == Dim.POINT, "it should point at it");
                    int once = d.body().actTick();
                    r.after(50, () -> {
                        r.check(h.warned.contains(zombie.getUUID()) && !(d.body().act() == Dim.POINT && d.body().actTick() != once), "and once only");
                        zombie.discard();
                        r.done();
                    });
                });
            });
        });
    }

    /** The page hears all of 17, and takes a point off only at the cap. */
    private static void raisedPage(GameTestHelper helper) {
        Room r = new Room(helper, 3);
        Household h = r.home();
        Resident d = h.join(Kind.STUB);
        d.firsts = 5;
        d.knacks[1] = 4;
        PageNet.shortens(r.p, 1);
        r.check(d.knacks[1] == 4, "under the cap the page should take nothing");
        d.knacks[0] = 20;
        d.knacks[1] = 20;
        PageNet.shortens(r.p, 1);
        PageNet.shortens(r.p, 7);
        r.check(d.knacks[1] == 19, "at the cap it should take a point");
        elder(h, Dim.CASK, 0);
        d.lives = 1;
        PageNet.Open o = PageNet.write(r.level.getServer(), h);
        r.check(o.line().size() == 2 && o.line().getFirst().elder() && o.line().getLast().yours() && o.line().getLast().knacks().equals(List.of(20, 19, 0, 0)) && o.raised().firsts() == 5 && o.raised().starts().isEmpty(), "the page should have the line: " + o.line());
        var buf = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), r.level.registryAccess());
        PageNet.Open.CODEC.encode(buf, o);
        r.check(PageNet.Open.CODEC.decode(buf).equals(o), "and get across");
        r.done();
    }

    /** The staging commands for films. */
    private static void raisingCommands(GameTestHelper helper) {
        Room r = new Room(helper, 9);
        r.set(0, Blocks.NOTE_BLOCK);
        r.set(2, ModBlocks.DARK_TORCH.get());
        Consumer<String> say = c -> r.level.getServer().getCommands().performPrefixedCommand(
                r.p.createCommandSourceStack().withPermission(net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS), "darktorch garden_dim " + c);
        r.after(SETTLED, () -> {
            Household h = r.home();
            Resident d = h.yours();
            r.nook().askAgain = Long.MAX_VALUE;
            say.accept("knack slip 12");
            say.accept("lives 2");
            say.accept("bond -4");
            r.check(d.body().knack(Dim.SLIP) == 12 && d.body().lives() == 2 && d.body().bond() == -4, "knack, lives and bond should show on it");
            say.accept("lives 0");
            say.accept("firsts 127");
            r.check(Growing.ready(d) && Growing.body(d.body().shadow()) == Dim.COWL, "firsts should make it ready");
            say.accept("grown corona strange near");
            r.check(d.body().grown() == Dim.grown(Dim.CORONA, Dim.STRANGE, 1), "grown should dress it");
            say.accept("pennants 3");
            r.check(h.pennants == 3 && d.beat == 3, "pennants should hang");
            say.accept("elder cask cold apart");
            r.check(h.size() == 2 && h.yours() == d && h.line().getFirst().elder && h.line().getFirst().body() != null, "elder should seat one");
            say.accept("ask 2");
            r.check(d.body().act() == Dim.ASK && d.body().actArg() == 2, "ask should ask");
            say.accept("pass");
            r.check(Line.ready(d), "pass should make it ready: " + java.util.Arrays.toString(d.knacks) + d.lives);
            say.accept("run 5");
            r.check(Run.racing(r.nook()) && r.nook().run.caller() == Dim.UNLIT, "run should call one: ");
            r.done();
        });
    }

    /** 17.5: what Near and Apart each do. */
    private static void turned(GameTestHelper helper) {
        Room r = new Room(helper, 7);
        r.set(0, ModBlocks.DARK_TORCH.get());
        r.after(SETTLED, () -> {
            Nook n = r.nook();
            Household h = r.home();
            Resident d = h.yours();
            n.askAgain = n.neighbourAt = n.idleAt = Long.MAX_VALUE;
            r.check(Bond.apartFrom(d, 1200) == 1200, "between, as before");
            d.bond = 7;
            r.check(Bond.apartFrom(d, 1200) < 800, "Near should ask sooner");
            r.stand(14);
            r.after(20, () -> {
                r.face(6);
                r.when(() -> r.cell(6).equals(d.at()), () -> {
                    r.check(r.cell(6).equals(d.at()), "and come to the glass when its owner comes home");
                    d.bond = -7;
                    r.check(Bond.apartFrom(d, 1200) > 3000, "Apart should ask seldom");
                    Resident vee = h.join(Kind.VEE);
                    Nooks.moveIn(vee, n, r.cell(3));
                    r.after(30, () -> {
                        n.rompAt = 1;
                        n.quietUntil = 0;
                        d.awayUntil = 0;
                        int hopped = Math.max(d.body().hopTick(), vee.body().hopTick());
                        r.when(() -> d.body().act() == Dim.BUMP, () -> {
                            r.check(d.body().act() == Dim.BUMP, "and start something with a housemate");
                            r.when(() -> d.body().act() == Dim.TUMBLE, () -> {
                                r.check(d.body().act() == Dim.TUMBLE && Math.max(d.body().hopTick(), vee.body().hopTick()) > hopped, "that has them hopping about");
                                r.check(d.points() == 0 && d.towards[0] == 0, "and earns nothing");
                                r.done();
                            });
                        });
                    });
                });
            });
        });
    }
}
