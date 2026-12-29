package darktorch.gametest;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.block.Absorption;
import darktorch.darkness.DarknessField;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import darktorch.ModEntities;
import darktorch.armor.DarkArmor;
import darktorch.armor.DarkenArmorRecipe;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** In-game checks run by `./gradlew runGameTestServer` in CI, against the real light engine. */
public final class DarkTorchGameTests {
    private static final DeferredRegister<MapCodec<? extends GameTestInstance>> TYPES =
            DeferredRegister.create(Registries.TEST_INSTANCE_TYPE, DarkTorchMod.MODID);

    static {
        TYPES.register("function", () -> Instance.CODEC);
    }

    private DarkTorchGameTests() {}

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(DarkTorchGameTests::onRegister);
    }

    /** Only a server run that asks for these tests gets them. A development client can't be sent them, and then fails to open its own world. */
    static boolean wanted() {
        return net.neoforged.fml.loading.FMLEnvironment.getDist().isDedicatedServer() && System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID);
    }

    /**
     * Keeps every chunk between two places running, and doesn't come back until they all are. The server here goes through hundreds of ticks in the
     * time a chunk takes to load, so whatever stands in one that isn't running yet misses them, and anything timed after that is late.
     */
    static void awake(ServerLevel level, BlockPos from, BlockPos to) {
        int x0 = Math.min(from.getX(), to.getX()) >> 4, x1 = Math.max(from.getX(), to.getX()) >> 4, z0 = Math.min(from.getZ(), to.getZ()) >> 4, z1 = Math.max(from.getZ(), to.getZ()) >> 4;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) level.setChunkForced(x, z, true);
        // A chunk only runs once those two around it are loaded.
        for (int x = x0 - 2; x <= x1 + 2; x++) for (int z = z0 - 2; z <= z1 + 2; z++) level.getChunk(x, z);
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) level.waitForEntities(new ChunkPos(x, z), 0);
        long late = System.nanoTime() + 20_000_000_000L;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++)
            while (!level.isPositionEntityTicking(new BlockPos(x * 16 + 8, from.getY(), z * 16 + 8)) && System.nanoTime() < late)
                if (!level.getChunkSource().pollTask()) java.util.concurrent.locks.LockSupport.parkNanos(200_000);
    }

    private static void onRegister(RegisterGameTestsEvent event) {
        if (!wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("default"));
        add(event, env, "absorbs_what_its_twin_emits", DarkTorchGameTests::absorbsWhatTwinEmits);
        add(event, env, "dark_torch_drinks_glowstone_light", DarkTorchGameTests::drinksLight);
        add(event, env, "darkening_armor_keeps_its_damage", DarkTorchGameTests::darkenArmor);
        add(event, env, "dark_armor_counts_on_armor_stands", DarkTorchGameTests::armorStand);
        add(event, env, "dark_creepers_are_quicker", DarkTorchGameTests::quickCreeper);
        add(event, env, "micro_sun_lights_its_zone", DarkTorchGameTests::microSun);
        add(event, env, "abaddon_answers_the_summons", DarkTorchGameTests::abaddon);
        add(event, env, "abaddon_phases_hold_and_shield", DarkTorchGameTests::abaddonPhases);
        add(event, env, "monsters_can_spawn_in_darkness", 200, DarkTorchGameTests::monstersSpawnInDarkness);
        add(event, env, "abaddon_shrugs_off_distant_attackers", DarkTorchGameTests::abaddonRange);
        add(event, env, "abaddon_grows_with_each_new_attacker", DarkTorchGameTests::abaddonGrows);
        add(event, env, "abaddon_mends_when_left_alone", 300, DarkTorchGameTests::abaddonMends);
        add(event, env, "abaddon_gaze_follows_longer_in_judgement", DarkTorchGameTests::abaddonGazeLock);
        add(event, env, "abaddon_drops_its_gifts", DarkTorchGameTests::abaddonDrops);
        add(event, env, "abaddon_gifts_come_in_a_chest", DarkTorchGameTests::abaddonChest);
        add(event, env, "condenser_makes_universal_essence", DarkTorchGameTests::condenser);
        add(event, env, "solar_blade_sets_alight", DarkTorchGameTests::solarBlade);
        add(event, env, "dark_waters_spread_like_water", DarkTorchGameTests::watersSpread);
        add(event, env, "dark_waters_stop_spreading", DarkTorchGameTests::watersStop);
        add(event, env, "dark_waters_run_downhill_like_water", DarkTorchGameTests::watersDownhill);
        add(event, env, "dark_waters_seek_the_drop", DarkTorchGameTests::watersSeekDrop);
        add(event, env, "dark_lava_and_water_make_stone", DarkTorchGameTests::liquidsMakeStone);
        add(event, env, "dark_bucket_recipes_use_up_the_bucket", DarkTorchGameTests::bucketRecipes);
        add(event, env, "abyssal_range_reads_light_zero", DarkTorchGameTests::abyssalRange);
        add(event, env, "dark_campfires_cook", DarkTorchGameTests::campfiresCook);
        add(event, env, "soil_harvests_wheat_in_the_dark", DarkTorchGameTests::soilWheat);
        add(event, env, "soil_leaves_placed_plants", DarkTorchGameTests::soilPoppy);
        add(event, env, "soil_harvests_whole_cactus", DarkTorchGameTests::soilCactus);
        add(event, env, "soil_harvests_stem_and_fruit", DarkTorchGameTests::soilStem);
        add(event, env, "soil_harvests_nether_wart", DarkTorchGameTests::soilWart);
        add(event, env, "soil_takes_down_its_trees", 300, DarkTorchGameTests::soilTrees);
        add(event, env, "dark_mobs_darken_the_server", DarkTorchGameTests::mobsDarkenServer);
        add(event, env, "dark_sheep_spawn_dark_creepers", 200, DarkTorchGameTests::sheepSpawners);
        add(event, env, "dark_creepers_see_and_blow_further", DarkTorchGameTests::creeperRanges);
        add(event, env, "weather_ignores_darkness", DarkTorchGameTests::weatherIgnoresDarkness);
        add(event, env, "soil_harvests_whole_cane", DarkTorchGameTests::soilCane);
        add(event, env, "soil_keeps_and_harvests_mangroves", 300, DarkTorchGameTests::soilMangrove);
        add(event, env, "soil_grows_and_harvests_fungi", 300, DarkTorchGameTests::soilFungus);
        add(event, env, "standing_darkness_reshapes_round_new_walls", DarkTorchGameTests::standingDarknessReshapes);
        add(event, env, "sheep_remember_their_creepers", DarkTorchGameTests::sheepOffspring);
        add(event, env, "soil_bamboo_shoot_sprouts_in_the_dark", DarkTorchGameTests::soilBambooShoot);
        add(event, env, "soil_harvests_dead_chorus", 200, DarkTorchGameTests::soilChorus);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        add(event, env, name, 100, body);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, int maxTicks, Consumer<GameTestHelper> body) {
        TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), maxTicks, 0, true, Rotation.NONE, false, 1, 1, false, 0);
        event.registerTest(DarkTorchMod.id(name), new Instance(data, name, body));
    }

    static void absorbsWhatTwinEmits(GameTestHelper helper) {
        check(helper, Absorption.of(ModBlocks.DARK_TORCH.get().defaultBlockState()) == 14, "dark torch should absorb 14");
        check(helper, Absorption.of(ModBlocks.DARK_GLOWSTONE.get().defaultBlockState()) == 15, "dark glowstone should absorb 15");
        BlockState candles = ModBlocks.DARK_CANDLE.get().defaultBlockState().setValue(CandleBlock.CANDLES, 3);
        check(helper, Absorption.of(candles) == 0, "an unlit dark candle should absorb nothing");
        check(helper, Absorption.of(candles.setValue(CandleBlock.LIT, true)) == 9, "three lit dark candles should absorb 9");
        check(helper, Absorption.of(Blocks.TORCH.defaultBlockState()) == 0, "a vanilla torch absorbs nothing");
        check(helper, Absorption.of(ModBlocks.ABYSSAL_TORCH.get().defaultBlockState()) == 15, "an abyssal torch should absorb a full 15");
        check(helper, Absorption.isAbyssal(ModBlocks.ABYSSAL_LANTERN.get().defaultBlockState()), "the abyssal lantern should be abyssal");
        check(helper, !Absorption.isAbyssal(ModBlocks.DARK_TORCH.get().defaultBlockState()), "a dark torch is not abyssal");
        helper.succeed();
    }

    /**
     * Checks the darkness field and that the light the world reports is the stored light minus the darkness.
     * The game test world doesn't reliably propagate vanilla block light within a test, so this compares
     * against whatever the light engine has stored rather than a fixed number.
     */
    static void drinksLight(GameTestHelper helper) {
        BlockPos glow = new BlockPos(0, 1, 0), dark = new BlockPos(2, 1, 2), probe = new BlockPos(1, 1, 1);
        helper.setBlock(glow, Blocks.GLOWSTONE);
        helper.setBlock(dark.below(), Blocks.STONE);
        helper.setBlock(dark, ModBlocks.DARK_TORCH.get());
        helper.runAfterDelay(5, () -> {
            DarknessField field = DarknessField.of(helper.getLevel());
            int atTorch = field.at(helper.absolutePos(dark));
            check(helper, atTorch == 14, "the dark torch's own block should hold 14 darkness, held " + atTorch);
            int d = field.at(helper.absolutePos(probe));
            check(helper, d == 12, "dark torch two blocks away should cast 12 darkness, cast " + d);
            check(helper, field.abyssAt(helper.absolutePos(probe).getX(), helper.absolutePos(probe).getY(), helper.absolutePos(probe).getZ()) == 0,
                    "an ordinary dark torch has no abyssal core");
            int raw = raw(helper, probe);
            int seen = helper.getLevel().getBrightness(LightLayer.BLOCK, helper.absolutePos(probe));
            // Tests run side by side, so a micro sun from another test may light this one too.
            int sun = field.sunAt(helper.absolutePos(probe));
            boolean black = field.inAbyssalRange(helper.absolutePos(probe));   // another test's abyssal source
            check(helper, seen == (black ? sun : Math.max(Math.max(0, Math.max(raw, 0) - d), sun)), "stored light " + raw + " minus 12 darkness should leave "
                    + Math.max(0, raw - d) + " (or a micro sun's " + sun + "), the world reported " + seen);
            helper.setBlock(dark, Blocks.AIR);
            helper.runAfterDelay(5, () -> {
                int gone = field.at(helper.absolutePos(probe));
                // Another test's dark source may reach here too: then only this torch's own darkness has to have gone.
                boolean others = field.otherSourceReaches(helper.absolutePos(probe), helper.absolutePos(dark));
                check(helper, gone == 0 || others && gone < d, "darkness should clear when the dark torch goes, " + gone + " left" + (others ? " (with another source near)" : ""));
                int rawBack = raw(helper, probe);
                int back = helper.getLevel().getBrightness(LightLayer.BLOCK, helper.absolutePos(probe));
                check(helper, back == Math.max(Math.max(rawBack, 0), field.sunAt(helper.absolutePos(probe))), "light should come back to the stored " + rawBack + " when the dark torch goes, was " + back);
                helper.succeed();
            });
        });
    }

    private static net.minecraft.world.item.Item vanilla(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(id));
    }

    /**
     * Abyssal darkness sets every block in its range to light 0, both layers, whatever shines there; plain
     * dark blocks only subtract. (Rule 1b.)
     */
    static void abyssalRange(GameTestHelper helper) {
        BlockPos lantern = new BlockPos(1, 1, 1), glow = new BlockPos(0, 1, 0), probe = new BlockPos(2, 1, 0);
        helper.setBlock(lantern.below(), Blocks.STONE);
        helper.setBlock(lantern, ModBlocks.ABYSSAL_LANTERN.get());
        helper.setBlock(glow, Blocks.GLOWSTONE);
        helper.runAfterDelay(5, () -> {
            var level = helper.getLevel();
            DarknessField field = DarknessField.of(level);
            BlockPos p = helper.absolutePos(probe);
            check(helper, field.inAbyssalRange(p), "beside an abyssal lantern should be in abyssal range");
            int sun = field.sunAt(p);
            int block = level.getBrightness(LightLayer.BLOCK, p), sky = level.getBrightness(LightLayer.SKY, p);
            check(helper, block == sun, "block light in abyssal range should read 0 (or a micro sun's " + sun + ") even beside glowstone, read " + block);
            check(helper, sky == 0, "sky light in abyssal range should read 0, read " + sky);
            check(helper, darkEnough(level, p) || sun > 0, "monsters should be able to spawn in abyssal range");
            helper.setBlock(lantern, ModBlocks.DARK_LANTERN.get());
            helper.runAfterDelay(5, () -> {
                check(helper, field.at(p) > 0, "a dark lantern still darkens");
                check(helper, !field.inAbyssalRange(p) || field.sunAt(p) > 0 || otherAbyss(field, p),
                        "a plain dark lantern shouldn't put anything in abyssal range");
                helper.succeed();
            });
        });
    }

    /** Every dark and abyssal campfire cooks food like its twin. */
    static void campfiresCook(GameTestHelper helper) {
        var level = helper.getLevel();
        Block[] fires = {ModBlocks.DARK_CAMPFIRE.get(), ModBlocks.DARK_SOUL_CAMPFIRE.get(), ModBlocks.ABYSSAL_CAMPFIRE.get(), ModBlocks.ABYSSAL_SOUL_CAMPFIRE.get()};
        BlockPos[] at = {new BlockPos(0, 1, 0), new BlockPos(2, 1, 0), new BlockPos(0, 1, 2), new BlockPos(2, 1, 2)};
        for (int i = 0; i < fires.length; i++) {
            helper.setBlock(at[i], fires[i].defaultBlockState());
            var be = level.getBlockEntity(helper.absolutePos(at[i]));
            check(helper, be instanceof net.minecraft.world.level.block.entity.CampfireBlockEntity, fires[i] + " should have a campfire block entity, had " + be);
            ((net.minecraft.world.level.block.entity.CampfireBlockEntity) be).getItems().set(0, new ItemStack(net.minecraft.world.item.Items.BEEF));
        }
        helper.runAfterDelay(10, () -> {
            for (int i = 0; i < fires.length; i++) {
                var be = (net.minecraft.world.level.block.entity.CampfireBlockEntity) level.getBlockEntity(helper.absolutePos(at[i]));
                check(helper, be.getItems().get(0).isEmpty(), fires[i] + " should have cooked its beef, still holds " + be.getItems().get(0));
            }
            int cooked = 0;
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(helper.absolutePos(new BlockPos(1, 1, 1))).inflate(3)))
                if (e.getItem().is(net.minecraft.world.item.Items.COOKED_BEEF)) cooked += e.getItem().getCount();
            check(helper, cooked == fires.length, "each campfire should pop out cooked beef, found " + cooked);
            helper.succeed();
        });
    }

    // ---- Blasphemous Soil ----

    private static Block soilBlock() {
        return darktorch.endgame.Endgame.BLASPHEMOUS_SOIL.get();
    }

    /** Items lying on (or just round) the soil at an absolute position, counted per item. */
    private static int itemsOn(net.minecraft.server.level.ServerLevel level, BlockPos soil, net.minecraft.world.item.Item item) {
        int n = 0;
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(soil.above()).inflate(1.5)))
            if (e.getItem().is(item)) n += e.getItem().getCount();
        return n;
    }

    /** Random-ticks whatever is at pos (or the top of its column) until it's gone, or the tries run out. */
    private static void tickUntilGone(net.minecraft.server.level.ServerLevel level, BlockPos pos, Block block, int tries) {
        var random = net.minecraft.util.RandomSource.create(20261205L);
        for (int i = 0; i < tries; i++) {
            BlockState st = level.getBlockState(pos);
            if (!st.is(block) && !(st.getBlock() instanceof net.minecraft.world.level.block.AttachedStemBlock)) return;
            BlockPos top = pos;
            while (level.getBlockState(top.above()).is(block)) top = top.above();
            level.getBlockState(top).randomTick(level, top, random);
        }
    }

    /** Wheat on the soil grows in full darkness, and is harvested whole when ripe. */
    static void soilWheat(GameTestHelper helper) {
        BlockPos soil = new BlockPos(1, 1, 1), crop = soil.above(), lantern = new BlockPos(0, 1, 0);
        helper.setBlock(soil, soilBlock());
        helper.setBlock(lantern.below(), Blocks.STONE);
        helper.setBlock(lantern, ModBlocks.DARK_LANTERN.get());
        helper.setBlock(crop, Blocks.WHEAT);
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(crop), soilAt = helper.absolutePos(soil);
        helper.runAfterDelay(3, () -> {
            check(helper, level.getBlockState(at).is(Blocks.WHEAT) && level.getBlockState(at).canSurvive(level, at), "wheat should live on the soil, even in the dark");
            tickUntilGone(level, at, Blocks.WHEAT, 4000);
            check(helper, level.getBlockState(at).isAir(), "ripe wheat should be harvested, found " + level.getBlockState(at));
            check(helper, level.getBlockState(soilAt).is(soilBlock()), "the soil should still be soil");
            check(helper, itemsOn(level, soilAt, net.minecraft.world.item.Items.WHEAT) >= 1, "wheat should lie on the soil");
            helper.succeed();
        });
    }

    /** A bamboo shoot on the soil sprouts beside a dark lantern, where vanilla wants light 9. (Soil audit 4.) */
    static void soilBambooShoot(GameTestHelper helper) {
        // Above the test, where the shoot has open air over it (the test's own roof is a barrier).
        var level = helper.getLevel();
        BlockPos soilAt = helper.absolutePos(new BlockPos(1, 1, 1)).above(48), at = soilAt.above(), lantern = soilAt.west().north();
        level.setBlock(soilAt, soilBlock().defaultBlockState(), 3);
        level.setBlock(lantern.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(lantern, ModBlocks.DARK_LANTERN.get().defaultBlockState(), 3);
        level.setBlock(at, Blocks.BAMBOO_SAPLING.defaultBlockState(), 3);
        var random = net.minecraft.util.RandomSource.create(11L);
        helper.runAfterDelay(3, () -> {
            for (int i = 0; i < 600 && level.getBlockState(at).is(Blocks.BAMBOO_SAPLING); i++) level.getBlockState(at).randomTick(level, at, random);
            check(helper, !level.getBlockState(at).is(Blocks.BAMBOO_SAPLING), "a bamboo shoot on the soil should sprout in the dark");
            for (BlockPos p : BlockPos.betweenClosed(lantern.below(), at.above(4).east().south())) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            helper.succeed();
        });
    }

    /**
     * A chorus flower on the soil grows into a plant, and once every flower in it is dead the whole plant
     * comes down from the top, fruit and dead flowers piled on the soil. (Soil audit 5, Design's ruling.)
     */
    static void soilChorus(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos soilAt = helper.absolutePos(new BlockPos(1, 1, 1)).above(64), at = soilAt.above();
        level.setBlock(soilAt, soilBlock().defaultBlockState(), 3);
        level.setBlock(at, Blocks.CHORUS_FLOWER.defaultBlockState(), 3);
        check(helper, level.getBlockState(at).canSurvive(level, at), "a chorus flower should be plantable on the soil");
        var random = net.minecraft.util.RandomSource.create(5L);
        // Random-tick every living flower, a round a tick, until the harvest takes the plant.
        chorusRound(helper, level, soilAt, at, net.minecraft.util.RandomSource.create(5L), 0, false);
    }

    private static void chorusRound(GameTestHelper helper, net.minecraft.server.level.ServerLevel level, BlockPos soilAt, BlockPos at,
            net.minecraft.util.RandomSource random, int round, boolean grew) {
        java.util.List<BlockPos> flowers = new java.util.ArrayList<>();
        int plant = 0;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-10, 0, -10), at.offset(10, 24, 10))) {
            BlockState st = level.getBlockState(p);
            if (st.is(Blocks.CHORUS_PLANT)) plant++;
            if (st.is(Blocks.CHORUS_FLOWER)) flowers.add(p.immutable());
        }
        boolean nowGrew = grew || plant > 0;
        if (nowGrew && plant == 0 && flowers.isEmpty()) {
            check(helper, level.getBlockState(soilAt).is(soilBlock()), "the soil should still be soil");
            int fruit = itemsOn(level, soilAt, net.minecraft.world.item.Items.CHORUS_FRUIT), dead = itemsOn(level, soilAt, Blocks.CHORUS_FLOWER.asItem());
            check(helper, fruit + dead > 0, "the chorus plant's fruit and flowers should lie on the soil");
            level.setBlock(soilAt, Blocks.AIR.defaultBlockState(), 3);
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(soilAt).inflate(3))) e.discard();
            helper.succeed();
            return;
        }
        check(helper, round < 150, "the chorus plant should have died and come down, " + plant + " plant blocks and " + flowers.size() + " flowers left");
        for (int k = 0; k < 20; k++)
            for (BlockPos p : flowers) {
                BlockState st = level.getBlockState(p);
                if (st.is(Blocks.CHORUS_FLOWER)) st.randomTick(level, p, random);
            }
        helper.runAfterDelay(1, () -> chorusRound(helper, level, soilAt, at, random, round + 1, nowGrew));
    }

    /** A plant that was only placed is never harvested. */
    static void soilPoppy(GameTestHelper helper) {
        BlockPos soil = new BlockPos(1, 1, 1), flower = soil.above();
        helper.setBlock(soil, soilBlock());
        helper.setBlock(flower, Blocks.POPPY);
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(flower);
        var random = net.minecraft.util.RandomSource.create(3L);
        for (int i = 0; i < 300; i++) level.getBlockState(at).randomTick(level, at, random);
        helper.runAfterDelay(2, () -> {
            check(helper, level.getBlockState(at).is(Blocks.POPPY), "a placed poppy should stay");
            helper.succeed();
        });
    }

    /** Cactus is harvested whole at 3 tall, every block into the one pile. */
    static void soilCactus(GameTestHelper helper) {
        // Above the test (its own structure is only 3 tall, with a barrier roof).
        var level = helper.getLevel();
        BlockPos soilAt = helper.absolutePos(new BlockPos(1, 1, 1)).above(32), at = soilAt.above();
        level.setBlock(soilAt, soilBlock().defaultBlockState(), 3);
        level.setBlock(at, Blocks.CACTUS.defaultBlockState(), 3);
        check(helper, level.getBlockState(at).canSurvive(level, at), "cactus should be plantable on the soil");
        tickUntilGone(level, at, Blocks.CACTUS, 4000);
        helper.runAfterDelay(2, () -> cactusHarvested(helper, level, soilAt, at));
    }

    private static void cactusHarvested(GameTestHelper helper, net.minecraft.server.level.ServerLevel level, BlockPos soilAt, BlockPos at) {
        check(helper, level.getBlockState(at).isAir() && level.getBlockState(at.above()).isAir(), "the cactus should be harvested whole, found "
                + level.getBlockState(at) + " / " + level.getBlockState(at.above()) + " / " + level.getBlockState(at.above(2)));
        check(helper, level.getBlockState(soilAt).is(soilBlock()), "the soil should still be soil");
        int n = itemsOn(level, soilAt, net.minecraft.world.item.Items.CACTUS);
        // Three tall, or two with a flower on top (a flowered cactus grows no taller).
        check(helper, n >= 2, "every cactus block should lie on the soil, found " + n);
        level.setBlock(soilAt, Blocks.AIR.defaultBlockState(), 3);
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(soilAt).inflate(2))) e.discard();
        helper.succeed();
    }

    /** A pumpkin stem on the soil fruits, and both pumpkin and stem are harvested. */
    static void soilStem(GameTestHelper helper) {
        BlockPos soil = new BlockPos(1, 1, 1), stem = soil.above();
        for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) helper.setBlock(new BlockPos(x, 1, z), Blocks.DIRT);
        helper.setBlock(soil, soilBlock());
        helper.setBlock(stem, Blocks.PUMPKIN_STEM.defaultBlockState().setValue(net.minecraft.world.level.block.StemBlock.AGE, 7));
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(stem), soilAt = helper.absolutePos(soil);
        tickUntilGone(level, at, Blocks.PUMPKIN_STEM, 4000);
        check(helper, level.getBlockState(at).isAir(), "the stem should be harvested with its fruit, found " + level.getBlockState(at));
        for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL)
            check(helper, !level.getBlockState(at.relative(d)).is(Blocks.PUMPKIN), "the pumpkin should be harvested too");
        check(helper, itemsOn(level, soilAt, Blocks.PUMPKIN.asItem()) == 1, "the pumpkin should lie on the soil");
        helper.succeed();
    }

    /** Nether wart grows on the soil (no soul sand) and is harvested when ripe. */
    static void soilWart(GameTestHelper helper) {
        BlockPos soil = new BlockPos(1, 1, 1), wart = soil.above();
        helper.setBlock(soil, soilBlock());
        helper.setBlock(wart, Blocks.NETHER_WART);
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(wart), soilAt = helper.absolutePos(soil);
        check(helper, level.getBlockState(at).canSurvive(level, at), "nether wart should be plantable on the soil");
        tickUntilGone(level, at, Blocks.NETHER_WART, 4000);
        check(helper, level.getBlockState(at).isAir(), "ripe nether wart should be harvested");
        check(helper, itemsOn(level, soilAt, net.minecraft.world.item.Items.NETHER_WART) >= 2, "nether wart should lie on the soil");
        helper.succeed();
    }

    /**
     * Trees from saplings on the soil come down; a 2x2 tree only if all four saplings stood on soil, and no
     * soil ever changes. Grown high above the tests so the canopies have room.
     */
    static void soilTrees(GameTestHelper helper) {
        var level = helper.getLevel();
        var gen = level.getChunkSource().getGenerator();
        var random = net.minecraft.util.RandomSource.create(7L);
        BlockPos base = helper.absolutePos(new BlockPos(1, 1, 1)).above(40);
        BlockPos oak = base, dark = base.east(16), mixed = base.east(32), azalea = base.south(16);
        BlockPos stone = oak.above(4).east(2);
        // A single oak, with a bystander stone in its canopy.
        level.setBlock(oak.below(), soilBlock().defaultBlockState(), 3);
        level.setBlock(oak, Blocks.OAK_SAPLING.defaultBlockState(), 3);
        level.setBlock(stone, Blocks.STONE.defaultBlockState(), 3);
        // A fence and a pane beside the sapling: a log appearing next to them reshapes them, but they aren't the tree's.
        BlockPos fence = oak.east(), pane = oak.west();
        level.setBlock(fence.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(fence, Blocks.OAK_FENCE.defaultBlockState(), 3);
        level.setBlock(pane.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pane, Blocks.GLASS_PANE.defaultBlockState(), 3);
        boolean grewOak = net.minecraft.world.level.block.grower.TreeGrower.OAK.growTree(level, gen, oak, level.getBlockState(oak), random);
        // A dark oak from four saplings on soil, and one with a sapling on dirt.
        BlockPos[] square = {BlockPos.ZERO, new BlockPos(1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(1, 0, 1)};
        for (BlockPos o : square) {
            level.setBlock(dark.offset(o).below(), soilBlock().defaultBlockState(), 3);
            level.setBlock(dark.offset(o), Blocks.DARK_OAK_SAPLING.defaultBlockState(), 3);
            level.setBlock(mixed.offset(o).below(), (o.equals(BlockPos.ZERO) ? Blocks.DIRT : soilBlock()).defaultBlockState(), 3);
            level.setBlock(mixed.offset(o), Blocks.DARK_OAK_SAPLING.defaultBlockState(), 3);
        }
        boolean grewDark = net.minecraft.world.level.block.grower.TreeGrower.DARK_OAK.growTree(level, gen, dark, level.getBlockState(dark), random);
        boolean grewMixed = net.minecraft.world.level.block.grower.TreeGrower.DARK_OAK.growTree(level, gen, mixed, level.getBlockState(mixed), random);
        // An azalea: its rooted dirt goes under, never into the soil.
        level.setBlock(azalea.below(), soilBlock().defaultBlockState(), 3);
        level.setBlock(azalea, Blocks.AZALEA.defaultBlockState(), 3);
        boolean grewAzalea = net.minecraft.world.level.block.grower.TreeGrower.AZALEA.growTree(level, gen, azalea, level.getBlockState(azalea), random);
        check(helper, grewOak && grewDark && grewMixed && grewAzalea, "every tree should grow (oak " + grewOak + ", dark oak " + grewDark
                + ", mixed dark oak " + grewMixed + ", azalea " + grewAzalea + ")");
        check(helper, level.getBlockState(azalea.below()).is(soilBlock()), "the azalea shouldn't turn the soil to rooted dirt");
        helper.runAfterDelay(200, () -> {
            try {
                check(helper, count(level, oak, BlockTags.LOGS) == 0 && count(level, oak, BlockTags.LEAVES) == 0, "the oak should be gone");
                check(helper, itemsOn(level, oak.below(), Blocks.OAK_LOG.asItem()) >= 3, "oak logs should lie on the soil");
                check(helper, level.getBlockState(stone).is(Blocks.STONE), "a stone in the canopy should never be broken");
                check(helper, level.getBlockState(fence).is(Blocks.OAK_FENCE) && level.getBlockState(pane).is(Blocks.GLASS_PANE),
                        "a fence and a pane beside the sapling should never be broken, found " + level.getBlockState(fence) + " / " + level.getBlockState(pane));
                check(helper, count(level, dark, BlockTags.LOGS) == 0, "a dark oak from four soil saplings should be gone");
                check(helper, count(level, mixed, BlockTags.LOGS) > 0, "a dark oak with a sapling on dirt should stay");
                for (BlockPos o : square) {
                    check(helper, level.getBlockState(dark.offset(o).below()).is(soilBlock()), "soil under the dark oak should still be soil");
                    if (!o.equals(BlockPos.ZERO))
                        check(helper, level.getBlockState(mixed.offset(o).below()).is(soilBlock()), "soil under the standing dark oak should still be soil");
                }
                check(helper, count(level, azalea, BlockTags.LEAVES) == 0 && count(level, azalea, BlockTags.LOGS) == 0, "the azalea tree should be gone");
                check(helper, level.getBlockState(oak.below()).is(soilBlock()), "the soil under the oak should still be soil");
                helper.succeed();
            } finally {
                // Clear the standing tree and the leftovers so they don't linger over other tests.
                for (BlockPos p : BlockPos.betweenClosed(base.offset(-8, -2, -8), base.offset(42, 30, 26)))
                    if (!level.getBlockState(p).isAir()) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            }
        });
    }

    // ---- Weather and singularities ----

    /**
     * Rain and lightning ignore darkness: a lightning rod one block over a singularity still gets rain and draws
     * the strike, and a bolt on a rod 4 over a singularity corrupts it (8 over doesn't). The darkened sky still
     * shades monsters: a zombie beside the singularity doesn't burn. Done high above the tests, out of their way.
     */
    static void weatherIgnoresDarkness(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos base = helper.absolutePos(new BlockPos(1, 1, 1)).above(120);
        BlockPos near = base, rodNear = near.above(), high = base.east(12), rodHigh = high.above(4), far = base.east(24), rodFar = far.above(8);
        Block singularity = ModBlocks.DARKNESS_SINGULARITY.get();
        level.setBlock(near, singularity.defaultBlockState(), 3);
        level.setBlock(high, singularity.defaultBlockState(), 3);
        level.setBlock(far, singularity.defaultBlockState(), 3);
        for (BlockPos rod : new BlockPos[] {rodNear, rodHigh, rodFar}) level.setBlock(rod, byId("lightning_rod").defaultBlockState(), 3);
        var zombie = (net.minecraft.world.entity.Mob) net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("zombie")).create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        BlockPos zombieAt = near.south(3);
        zombie.setPos(zombieAt.getX() + 0.5, zombieAt.getY(), zombieAt.getZ() + 0.5);
        zombie.setNoAi(true);
        zombie.setNoGravity(true);
        DarknessField field = DarknessField.of(level);
        // The zombie joins only once darkness covers its feet and eyes: the singularity's darkness takes a few ticks to
        // arrive, and a zombie added at once can catch fire in that daylight and still be burning 40 ticks later.
        when(helper, () -> field.at(rodNear.above()) > 0 && !level.canSeeSky(zombieAt) && !level.canSeeSky(zombieAt.above()), 30, () -> {
            level.addFreshEntity(zombie);
            try {
                check(helper, field.at(rodNear.above()) > 0, "a singularity should darken the rod over it, held " + field.at(rodNear.above()));
                check(helper, !level.canSeeSky(zombieAt), "in the singularity's darkness, the sky should still read as hidden to everything but weather");
                check(helper, darktorch.darkness.Weather.openSky(level, rodNear.above()) && !level.canSeeSky(rodNear.above()),
                        "over the rod, weather should see the open sky that darkness hides from everything else");
                // Rain, just for this moment (so no other test sees it).
                float rainBefore = level.getRainLevel(1.0f);
                level.setRainLevel(1.0f);
                try {
                    check(helper, level.isRaining(), "the test should be able to make it rain");
                    BlockPos top = rodNear.above();
                    var biome = level.getBiome(top).value();
                    if (biome.getPrecipitationAt(top, level.getSeaLevel()) != net.minecraft.world.level.biome.Biome.Precipitation.NONE) {
                        check(helper, level.isRainingAt(top), "it should rain on a rod over a singularity");
                    } else DarkTorchMod.LOGGER.info("The test biome has no rain; skipped the rain-on-the-rod check");
                    var find = net.minecraft.server.level.ServerLevel.class.getDeclaredMethod("findLightningTargetAround", BlockPos.class);
                    find.setAccessible(true);
                    BlockPos target = (BlockPos) find.invoke(level, rodNear);
                    check(helper, target.equals(top), "lightning should find the rod over the singularity, aimed at " + target + " not " + top);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                } finally {
                    level.setRainLevel(rainBefore);
                }
                // Bolts as the game spawns them on a rod: in the block over it.
                for (BlockPos rod : new BlockPos[] {rodHigh, rodFar}) {
                    var bolt = (net.minecraft.world.entity.LightningBolt) net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("lightning_bolt")).create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
                    bolt.setVisualOnly(true);
                    bolt.setPos(rod.getX() + 0.5, rod.getY() + 1, rod.getZ() + 0.5);
                    level.addFreshEntity(bolt);
                }
                check(helper, level.getBlockState(high).is(ModBlocks.CORRUPTED_SINGULARITY.get()), "a bolt on a rod 4 over a singularity should corrupt it, found " + level.getBlockState(high));
                check(helper, level.getBlockState(far).is(singularity), "a bolt on a rod 8 over a singularity shouldn't reach it, found " + level.getBlockState(far));
            } catch (RuntimeException e) {
                clearAround(level, base, zombie);
                throw e;
            }
            helper.runAfterDelay(40, () -> {
                try {
                    DarkTorchMod.LOGGER.info("Zombie in a singularity's darkness, sky darkening {}: on fire {}", level.getSkyDarken(), zombie.isOnFire());
                    check(helper, !zombie.isOnFire(), "a zombie in a singularity's darkness shouldn't burn, even by day");
                    helper.succeed();
                } finally {
                    clearAround(level, base, zombie);
                }
            });
        });
    }

    private static void clearAround(net.minecraft.server.level.ServerLevel level, BlockPos base, net.minecraft.world.entity.Entity zombie) {
        zombie.discard();
        for (BlockPos p : BlockPos.betweenClosed(base.offset(-1, -1, -1), base.offset(25, 10, 4)))
            if (!level.getBlockState(p).isAir()) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.LightningBolt.class, new net.minecraft.world.phys.AABB(base).inflate(30))) e.discard();
    }

    // ---- More Blasphemous Soil ----

    /** Sugar cane (with water beside the soil) grows at vanilla speed to 3 tall and is harvested whole, top down. */
    static void soilCane(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos soilAt = helper.absolutePos(new BlockPos(1, 1, 1)).above(32), at = soilAt.above(), water = soilAt.east();
        level.setBlock(soilAt, soilBlock().defaultBlockState(), 3);
        // A water source in a stone cup, so it can't run off.
        for (BlockPos p : new BlockPos[] {water.below(), water.east(), water.north(), water.south()}) level.setBlock(p, Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(water, Blocks.WATER.defaultBlockState(), 3);
        level.setBlock(at, Blocks.SUGAR_CANE.defaultBlockState(), 3);
        check(helper, level.getBlockState(at).canSurvive(level, at), "sugar cane should be plantable on the soil beside water");
        tickUntilGone(level, at, Blocks.SUGAR_CANE, 8000);
        helper.runAfterDelay(2, () -> {
            try {
                check(helper, level.getBlockState(at).isAir() && level.getBlockState(at.above()).isAir() && level.getBlockState(at.above(2)).isAir(),
                        "the cane should be harvested whole, found " + level.getBlockState(at) + " / " + level.getBlockState(at.above()) + " / " + level.getBlockState(at.above(2)));
                check(helper, level.getBlockState(soilAt).is(soilBlock()), "the soil should still be soil");
                int n = itemsOn(level, soilAt, net.minecraft.world.item.Items.SUGAR_CANE);
                check(helper, n == 3, "all three canes should lie on the soil, found " + n);
                helper.succeed();
            } finally {
                for (BlockPos p : BlockPos.betweenClosed(soilAt.offset(-1, -1, -1), soilAt.offset(2, 4, 1))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(soilAt).inflate(3))) e.discard();
            }
        });
    }

    /**
     * Mangrove propagules stay on the soil: bone meal (a placed propagule is already at its top age) doesn't
     * harvest one, and one grown by random ticks becomes a tree that's then taken down, roots and all, with
     * no soil changed.
     */
    static void soilMangrove(GameTestHelper helper) {
        var level = helper.getLevel();
        // Above soilTrees' height (tests run side by side, and trees reach over into the neighbours).
        BlockPos base = helper.absolutePos(new BlockPos(1, 1, 1)).above(74);
        BlockPos meal = base.east(20), grow = base;
        // Ground for the roots to spread over: dirt round a soil block.
        for (BlockPos p : BlockPos.betweenClosed(grow.offset(-6, -1, -6), grow.offset(6, -1, 6))) level.setBlock(p, Blocks.DIRT.defaultBlockState(), 3);
        level.setBlock(grow.below(), soilBlock().defaultBlockState(), 3);
        level.setBlock(meal.below(), soilBlock().defaultBlockState(), 3);
        BlockState propagule = Blocks.MANGROVE_PROPAGULE.defaultBlockState().setValue(net.minecraft.world.level.block.MangrovePropaguleBlock.AGE, 4);
        level.setBlock(meal, propagule, 3);
        level.setBlock(grow, propagule, 3);
        check(helper, level.getBlockState(grow).canSurvive(level, grow), "a propagule should be plantable on the soil");
        net.minecraft.world.item.BoneMealItem.growCrop(new ItemStack(net.minecraft.world.item.Items.BONE_MEAL, 1), level, meal);
        var random = net.minecraft.util.RandomSource.create(20261215L);
        int ticks = 0;
        while (level.getBlockState(grow).is(Blocks.MANGROVE_PROPAGULE) && ticks < 4000) {
            level.getBlockState(grow).randomTick(level, grow, random);
            ticks++;
        }
        boolean grew = !level.getBlockState(grow).is(Blocks.MANGROVE_PROPAGULE);
        int waiting = darktorch.endgame.SoilHarvest.pendingTrees();
        helper.runAfterDelay(3, () -> {
            try {
                check(helper, level.getBlockState(meal).is(Blocks.MANGROVE_PROPAGULE) || count(level, meal, BlockTags.LOGS) > 0,
                        "a bone-mealed propagule should stay on the soil (or grow), found " + level.getBlockState(meal)
                                + " and " + itemsOn(level, meal.below(), Blocks.MANGROVE_PROPAGULE.asItem()) + " propagules lying there");
                check(helper, grew, "the propagule should grow into a tree within 4000 random ticks, still " + level.getBlockState(grow));
                check(helper, waiting > 0, "the mangrove should be waiting to come down");
            } catch (RuntimeException e) {
                clearBox(level, base.offset(-8, -2, -8), base.offset(28, 30, 8));
                throw e;
            }
            helper.runAfterDelay(200, () -> {
                try {
                    check(helper, count(level, grow, BlockTags.LOGS) == 0 && count(level, grow, BlockTags.LEAVES) == 0, "the mangrove should be gone");
                    int roots = 0;
                    for (BlockPos p : BlockPos.betweenClosed(grow.offset(-7, 0, -7), grow.offset(8, 30, 8))) if (level.getBlockState(p).is(Blocks.MANGROVE_ROOTS)) roots++;
                    check(helper, roots == 0, "its roots above the ground should be gone too, " + roots + " left");
                    check(helper, level.getBlockState(grow.below()).is(soilBlock()), "the soil under the mangrove should still be soil, found " + level.getBlockState(grow.below()));
                    check(helper, itemsOn(level, grow.below(), Blocks.MANGROVE_LOG.asItem()) >= 1, "mangrove logs should lie on the soil");
                    helper.succeed();
                } finally {
                    clearBox(level, base.offset(-8, -2, -8), base.offset(28, 30, 8));
                }
            });
        });
    }

    /**
     * A crimson fungus on the soil takes bone meal as on crimson nylium, grows into a huge fungus, and that is
     * harvested like a tree. The soil stays soil.
     */
    static void soilFungus(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(new BlockPos(1, 1, 1)).above(165), soilAt = at.below();
        level.setBlock(soilAt, soilBlock().defaultBlockState(), 3);
        level.setBlock(at, Blocks.CRIMSON_FUNGUS.defaultBlockState(), 3);
        check(helper, level.getBlockState(at).canSurvive(level, at), "a crimson fungus should be plantable on the soil");
        for (int i = 0; i < 40 && level.getBlockState(at).is(Blocks.CRIMSON_FUNGUS); i++)
            check(helper, net.minecraft.world.item.BoneMealItem.growCrop(new ItemStack(net.minecraft.world.item.Items.BONE_MEAL, 1), level, at),
                    "the soil should count as crimson nylium for bone meal");
        check(helper, level.getBlockState(at).is(Blocks.CRIMSON_STEM), "bone meal should grow a huge fungus, found " + level.getBlockState(at));
        check(helper, level.getBlockState(soilAt).is(soilBlock()), "the huge fungus shouldn't change the soil");
        // A weeping vine growing on before the harvest (as random ticks sometimes do) turns its old tip into vine
        // plant and adds a new tip; both should still come down with the fungus.
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-7, 0, -7), at.offset(8, 30, 8))) {
            BlockPos tip = p.immutable();
            if (!level.getBlockState(tip).is(Blocks.WEEPING_VINES) || !level.getBlockState(tip.below()).isAir()) continue;
            for (int i = 0; i < 200 && level.getBlockState(tip).is(Blocks.WEEPING_VINES); i++)
                level.getBlockState(tip).randomTick(level, tip, level.getRandom());
            if (level.getBlockState(tip).is(Blocks.WEEPING_VINES_PLANT)) break;   // grown on; a tip at full age can't, so try the next
        }
        helper.runAfterDelay(200, () -> {
            try {
                int left = 0;
                for (BlockPos p : BlockPos.betweenClosed(at.offset(-7, 0, -7), at.offset(8, 30, 8))) {
                    BlockState s = level.getBlockState(p);
                    if (s.is(Blocks.CRIMSON_STEM) || s.is(Blocks.NETHER_WART_BLOCK) || s.is(Blocks.SHROOMLIGHT) || s.is(Blocks.WEEPING_VINES) || s.is(Blocks.WEEPING_VINES_PLANT)) left++;
                }
                check(helper, left == 0, "the huge fungus should be gone, " + left + " blocks left");
                check(helper, level.getBlockState(soilAt).is(soilBlock()), "the soil should still be soil");
                check(helper, itemsOn(level, soilAt, Blocks.CRIMSON_STEM.asItem()) >= 1, "crimson stems should lie on the soil");
                helper.succeed();
            } finally {
                clearBox(level, at.offset(-8, -2, -8), at.offset(8, 30, 8));
            }
        });
    }

    private static Block byId(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(id));
    }

    private static void clearBox(net.minecraft.server.level.ServerLevel level, BlockPos from, BlockPos to) {
        for (BlockPos p : BlockPos.betweenClosed(from, to)) if (!level.getBlockState(p).isAir()) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(net.minecraft.world.phys.Vec3.atCenterOf(from), net.minecraft.world.phys.Vec3.atCenterOf(to)).inflate(2))) e.discard();
    }

    private static int count(net.minecraft.server.level.ServerLevel level, BlockPos at, net.minecraft.tags.TagKey<Block> tag) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-7, 0, -7), at.offset(8, 30, 8))) if (level.getBlockState(p).is(tag)) n++;
        return n;
    }

    /** True if an abyssal source other than this test's own reaches the spot (tests run side by side). */
    private static boolean otherAbyss(DarknessField field, BlockPos p) {
        boolean[] found = {false};
        field.forEachAbyssal(c -> { if (c.rangeAt(p.getX(), p.getY(), p.getZ())) found[0] = true; });
        field.forEachZone(z -> { if (z.darkAt(p.getX(), p.getY(), p.getZ()) > 0) found[0] = true; });
        return found[0];
    }

    /** Dark and abyssal sheep carry real darkness on the server, and it goes with them. (Rule 2.) */
    static void mobsDarkenServer(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(new BlockPos(1, 1, 1)).above(24);
        DarknessField field = DarknessField.of(level);
        var sheep = ModEntities.ABYSSAL_SHEEP.get().create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        sheep.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        sheep.setNoAi(true);
        sheep.setNoGravity(true);
        level.addFreshEntity(sheep);
        BlockPos beside = BlockPos.containing(sheep.getX(), sheep.getY() + sheep.getBbHeight() * 0.5, sheep.getZ()).east(2);
        // Darkness is merged under a time budget, so give it a few ticks when the server is busy.
        when(helper, () -> field.at(beside) >= 13, 30, () -> {
            check(helper, field.at(beside) >= 13, "two blocks from an abyssal sheep should hold 13 darkness on the server, held " + field.at(beside));
            check(helper, field.inAbyssalRange(beside), "an abyssal sheep's darkness should be abyssal range");
            check(helper, darkEnough(level, beside) || field.sunAt(beside) > 0, "monsters should be able to spawn beside an abyssal sheep");
            sheep.discard();
            when(helper, () -> field.at(beside) == 0 || otherAbyss(field, beside), 30, () -> {
                check(helper, field.at(beside) == 0 || otherAbyss(field, beside), "the darkness should go with the sheep, " + field.at(beside) + " left");
                helper.succeed();
            });
        });
    }

    /**
     * Darkness carried by something standing still (a sheep here; an armour stand or dropped item the same)
     * reshapes when a wall goes up round it: a cell walled in on every side goes dark-free. (Audit H1.)
     */
    static void standingDarknessReshapes(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(new BlockPos(1, 1, 1)).above(28);
        DarknessField field = DarknessField.of(level);
        var sheep = ModEntities.DARK_SHEEP.get().create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        sheep.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        sheep.setNoAi(true);
        sheep.setNoGravity(true);
        level.addFreshEntity(sheep);
        BlockPos target = BlockPos.containing(sheep.getX(), sheep.getY() + sheep.getBbHeight() * 0.5, sheep.getZ()).east(3);
        when(helper, () -> field.at(target) >= 10, 30, () -> {
            int before = field.at(target);
            check(helper, before >= 10, "three blocks from a dark sheep should hold about 11 darkness, held " + before);
            for (var d : net.minecraft.core.Direction.values()) level.setBlock(target.relative(d), Blocks.STONE.defaultBlockState(), 3);
            when(helper, () -> field.at(target) == 0, 20, () -> {
                int after = field.at(target);
                for (var d : net.minecraft.core.Direction.values()) level.setBlock(target.relative(d), Blocks.AIR.defaultBlockState(), 3);
                sheep.discard();
                check(helper, after == 0, "a cell walled in on every side should lose the standing sheep's darkness, held " + after);
                helper.succeed();
            });
        });
    }

    /**
     * A sheep remembers the creepers it spawned: with 4 of them alive it spawns no more, however far they
     * wandered, and once one is gone it can spawn again. Its creepers are marked as sheep-spawned. (Rule 3.6b.)
     */
    static void sheepOffspring(GameTestHelper helper) {
        var level = helper.getLevel();
        for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.GLASS);
        var sheep = helper.spawn(ModEntities.DARK_SHEEP.get(), new BlockPos(1, 1, 1));
        sheep.setNoAi(true);
        int max = darktorch.ModConfigs.SHEEP_SPAWNER_MAX_OFFSPRING.getAsInt();
        java.util.List<darktorch.entity.DarkCreeper> kids = new java.util.ArrayList<>();
        // Straight up: a step sideways can cross into a chunk that isn't loaded, where the sheep rightly can't count them.
        BlockPos away = helper.absolutePos(new BlockPos(1, 1, 1)).above(40);
        for (int i = 0; i < 200 && kids.size() < max; i++) {
            var c = sheep.trySpawn(level);
            if (c == null) continue;
            check(helper, c.fromSheep(), "a sheep's creeper should be marked as sheep-spawned");
            c.setNoAi(true);
            c.setNoGravity(true);
            // Wander off, out of the 8-block box: only the sheep's own memory should hold it back now.
            c.teleportTo(away.getX() + 0.5, away.getY() + kids.size() * 3, away.getZ() + 0.5);
            kids.add(c);
        }
        check(helper, kids.size() == max, "the sheep should manage " + max + " creepers, managed " + kids.size());
        check(helper, sheep.livingOffspring(level) == max, "the sheep should know of " + max + " living creepers, knows " + sheep.livingOffspring(level));
        darktorch.entity.DarkCreeper extra = null;
        for (int i = 0; i < 60 && extra == null; i++) extra = sheep.trySpawn(level);
        check(helper, extra == null, "with " + max + " of its creepers alive, the sheep shouldn't spawn another");
        kids.get(0).discard();
        darktorch.entity.DarkCreeper again = null;
        for (int i = 0; i < 60 && again == null; i++) again = sheep.trySpawn(level);
        check(helper, again != null, "once one of its creepers is gone, the sheep should spawn again");
        for (var c : kids) c.discard();
        if (again != null) again.discard();
        helper.succeed();
    }

    /** Dark sheep spawn dark creepers on any surface (glass here), up to the cap near them. (Rule 3.) */
    static void sheepSpawners(GameTestHelper helper) {
        var level = helper.getLevel();
        for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.GLASS);
        var sheep = helper.spawn(ModEntities.DARK_SHEEP.get(), new BlockPos(1, 1, 1));
        sheep.setNoAi(true);
        int spawned = 0;
        for (int i = 0; i < 60; i++) {
            var c = sheep.trySpawn(level);
            if (c == null) continue;
            spawned++;
            check(helper, c.getType() == ModEntities.DARK_CREEPER.get(), "a dark sheep should spawn dark creepers, spawned " + c.getType());
            c.setNoAi(true);
        }
        check(helper, spawned > 0, "a dark sheep should spawn a dark creeper on glass under the open sky");
        int cap = darktorch.ModConfigs.SHEEP_SPAWNER_MAX_NEARBY.getAsInt();
        check(helper, sheep.creepersNear(level) <= cap, "never more than " + cap + " creepers near a sheep, found " + sheep.creepersNear(level));
        check(helper, spawned <= cap, "the sheep should stop at the cap of " + cap + ", spawned " + spawned);
        helper.succeed();
    }

    /** Dark and abyssal creepers notice you from further and light their fuse a little further off. (Rule 4.) */
    static void creeperRanges(GameTestHelper helper) {
        var dark = helper.spawn(ModEntities.DARK_CREEPER.get(), new BlockPos(0, 1, 0));
        var abyssal = helper.spawn(ModEntities.ABYSSAL_CREEPER.get(), new BlockPos(2, 1, 2));
        double fd = dark.getAttributeValue(Attributes.FOLLOW_RANGE), fa = abyssal.getAttributeValue(Attributes.FOLLOW_RANGE);
        check(helper, fd == 24 && fa == 32, "follow ranges should be 24 and 32, were " + fd + " and " + fa);
        check(helper, dark.fuseGoal() != null && Math.abs(dark.fuseGoal().startDistance() - 3.3) < 1e-6, "a dark creeper's fuse should start at 3.3 blocks");
        check(helper, abyssal.fuseGoal() != null && Math.abs(abyssal.fuseGoal().startDistance() - 3.8) < 1e-6, "an abyssal creeper's fuse should start at 3.8 blocks");
        helper.succeed();
    }

    /** Filling a dark bucket uses up the water bucket rather than handing back an empty one (no spare buckets). */
    static void bucketRecipes(GameTestHelper helper) {
        CraftingInput input = CraftingInput.of(2, 1, java.util.List.of(new ItemStack(ModBlocks.DARKNESS_MATTER.get()), new ItemStack(vanilla("water_bucket"))));
        var found = helper.getLevel().getServer().getRecipeManager().recipeMap()
                .byType(net.minecraft.world.item.crafting.RecipeType.CRAFTING).stream()
                .filter(h -> h.value().matches(input, helper.getLevel())).findFirst();
        check(helper, found.isPresent(), "darkness matter and a water bucket should make something");
        var recipe = found.get().value();
        check(helper, recipe.assemble(input).is(darktorch.DarkFluids.DARK_WATER_BUCKET.get()), "it should be a dark water bucket");
        check(helper, recipe.getRemainingItems(input).stream().allMatch(ItemStack::isEmpty), "the water bucket should be used up, not handed back");
        helper.succeed();
    }

    static void darkenArmor(GameTestHelper helper) {
        ItemStack chest = new ItemStack(vanilla("iron_chestplate"));
        chest.setDamageValue(100);
        ItemStack wool = new ItemStack(ModBlocks.DARK_WOOL.get());
        java.util.List<ItemStack> grid = new java.util.ArrayList<>(java.util.List.of(
                wool, wool, wool, wool, chest, wool, wool, new ItemStack(ModBlocks.DARK_CORE.get()), wool));
        CraftingInput input = CraftingInput.of(3, 3, grid);
        check(helper, DarkenArmorRecipe.INSTANCE.matches(input, helper.getLevel()), "wool, a core and a chestplate should match");
        ItemStack out = DarkenArmorRecipe.INSTANCE.assemble(input);
        check(helper, DarkArmor.tier(out) == DarkArmor.DARK, "the result should be dark armor");
        check(helper, out.getDamageValue() == 100, "darkening shouldn't repair the armor, damage was " + out.getDamageValue());
        check(helper, out.getItem() instanceof darktorch.armor.DarkArmorItem d && d.vanilla() == chest.getItem(),
                "the result should be Dark Torch's dark iron chestplate, was " + out.getItem());
        check(helper, java.util.Objects.equals(out.get(net.minecraft.core.component.DataComponents.ITEM_MODEL), DarkTorchMod.id("dark_iron_chestplate")),
                "a dark iron chestplate should show the dark icon, showed " + out.get(net.minecraft.core.component.DataComponents.ITEM_MODEL));
        grid.set(7, new ItemStack(ModBlocks.ABYSSAL_CORE.get()));
        check(helper, !DarkenArmorRecipe.INSTANCE.matches(CraftingInput.of(3, 3, grid), helper.getLevel()), "an abyssal core needs abyssal wool");
        grid.set(7, ItemStack.EMPTY);
        check(helper, !DarkenArmorRecipe.INSTANCE.matches(CraftingInput.of(3, 3, grid), helper.getLevel()), "no core, no recipe");
        grid.set(7, new ItemStack(ModBlocks.DARK_CORE.get()));
        for (var notArmor : new net.minecraft.world.item.Item[] {vanilla("elytra"), vanilla("carved_pumpkin"), vanilla("zombie_head"),
                darktorch.endgame.Endgame.HALO_OF_FLAME.get(), darktorch.endgame.Endgame.DIVINE_WINGS.get()}) {
            grid.set(4, new ItemStack(notArmor));
            check(helper, !DarkenArmorRecipe.INSTANCE.matches(CraftingInput.of(3, 3, grid), helper.getLevel()), notArmor + " shouldn't darken");
        }
        // Armor darkened by an older version (the component on the vanilla item) turns into the new item, keeping its damage and name.
        ItemStack legacy = new ItemStack(vanilla("diamond_boots"));
        legacy.set(DarkArmor.TIER.get(), DarkArmor.ABYSSAL);
        legacy.setDamageValue(42);
        legacy.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Old boots"));
        ItemStack migrated = DarkArmor.migrate(legacy);
        check(helper, migrated != null && migrated.getItem() instanceof darktorch.armor.DarkArmorItem d2 && d2.tier == DarkArmor.ABYSSAL
                && d2.vanilla() == legacy.getItem(), "old abyssal diamond boots should become abyssal diamond boots, became " + (migrated == null ? null : migrated.getItem()));
        check(helper, migrated.getDamageValue() == 42 && migrated.getHoverName().getString().equals("Old boots"), "migrating should keep damage and name");
        check(helper, migrated.getMaxDamage() == legacy.getMaxDamage(), "dark armor should last as long as its vanilla piece");
        check(helper, java.util.Objects.equals(migrated.get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS),
                legacy.get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS)), "dark armor should protect as its vanilla piece does");
        check(helper, DarkArmor.migrate(migrated) == null, "new dark armor needs no migrating");
        ItemStack oldElytra = new ItemStack(vanilla("elytra"));
        oldElytra.set(DarkArmor.TIER.get(), DarkArmor.ABYSSAL);
        check(helper, DarkArmor.tier(oldElytra) == 0, "an elytra darkened by an older version should count for nothing");
        check(helper, DarkArmor.tier(new ItemStack(darktorch.endgame.Endgame.ABYSSAL_HALO.get())) == DarkArmor.ABYSSAL,
                "the Abyssal Halo should be an abyssal piece of its own");
        helper.succeed();
    }

    static void armorStand(GameTestHelper helper) {
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("armor_stand"));
        LivingEntity stand = (LivingEntity) helper.spawn(type, new BlockPos(1, 1, 1));
        String[] pieces = {"iron_helmet", "iron_chestplate", "iron_leggings", "iron_boots"};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) {
            ItemStack piece = new ItemStack(vanilla(pieces[i]));
            piece.set(DarkArmor.TIER.get(), i < 2 ? DarkArmor.DARK : DarkArmor.ABYSSAL);
            stand.setItemSlot(slots[i], piece);
            check(helper, DarkArmor.pieces(stand) == i + 1, (i + 1) + " pieces should count as " + (i + 1));
        }
        check(helper, DarkArmor.strength(stand) == 12, "a full iron set should darken 12 blocks out, got " + DarkArmor.strength(stand));
        for (int i = 0; i < 4; i++) {
            ItemStack piece = new ItemStack(vanilla(pieces[i].replace("iron", "netherite")));
            piece.set(DarkArmor.TIER.get(), DarkArmor.ABYSSAL);
            stand.setItemSlot(slots[i], piece);
        }
        check(helper, DarkArmor.strength(stand) == 15, "a full netherite set should darken the most, got " + DarkArmor.strength(stand));
        for (int i = 0; i < 4; i++) {
            ItemStack piece = new ItemStack(vanilla(pieces[i].replace("iron", "leather")));
            piece.set(DarkArmor.TIER.get(), DarkArmor.DARK);
            stand.setItemSlot(slots[i], piece);
        }
        check(helper, DarkArmor.strength(stand) == 7, "a full leather set should darken least, got " + DarkArmor.strength(stand));
        for (int i = 0; i < 4; i++) {
            ItemStack piece = new ItemStack(vanilla(pieces[i]));
            piece.set(DarkArmor.TIER.get(), i < 2 ? DarkArmor.DARK : DarkArmor.ABYSSAL);
            stand.setItemSlot(slots[i], piece);
        }
        check(helper, DarkArmor.setTier(stand) == DarkArmor.DARK, "a mixed set is a dark set, not an abyssal one");
        check(helper, DarkArmor.anyAbyssal(stand), "abyssal pieces make the aura abyssal");
        helper.succeed();
    }

    static void microSun(GameTestHelper helper) {
        BlockPos sun = new BlockPos(1, 1, 1);
        helper.setBlock(sun, ModBlocks.MICRO_SUN.get());
        helper.runAfterDelay(5, () -> {
            BlockPos near = helper.absolutePos(sun).offset(20, 0, 0), far = helper.absolutePos(sun).offset(60, 0, 0);
            int lit = helper.getLevel().getBrightness(LightLayer.BLOCK, near);
            check(helper, lit == 15, "20 blocks from a micro sun should be fully lit, was " + lit);
            check(helper, DarknessField.of(helper.getLevel()).sunAt(far) == 0, "60 blocks out should be past the sun's reach");
            helper.setBlock(sun, Blocks.AIR);
            helper.runAfterDelay(5, () -> {
                check(helper, DarknessField.of(helper.getLevel()).sunAt(near) == 0, "the light should go with the sun");
                helper.succeed();
            });
        });
    }

    static void abaddon(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        helper.setBlock(at, ModBlocks.CORRUPTED_SINGULARITY.get());
        darktorch.endgame.EndgameEvents.summon(helper.getLevel(), helper.absolutePos(at));
        check(helper, helper.getLevel().getBlockState(helper.absolutePos(at)).isAir(), "the singularity should be consumed");
        var bosses = helper.getLevel().getEntitiesOfClass(darktorch.endgame.Abaddon.class, new net.minecraft.world.phys.AABB(helper.absolutePos(at)).inflate(4));
        check(helper, bosses.size() == 1, "one Abaddon should answer, found " + bosses.size());
        var boss = bosses.get(0);
        check(helper, boss.getMaxHealth() == (float) darktorch.endgame.Abaddon.HEALTH, "Abaddon should have " + darktorch.endgame.Abaddon.HEALTH + " health, had " + boss.getMaxHealth());
        check(helper, boss.phase() == darktorch.endgame.Abaddon.AWAKENING, "Abaddon should wake before it fights");
        check(helper, !boss.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 50f), "Abaddon can't be hurt while it wakes");
        check(helper, boss.getHealth() == boss.getMaxHealth(), "waking, Abaddon should keep its full health");
        boss.discard();
        helper.succeed();
    }

    /** The fight's spine: a phase gate holds against a big hit, the Eclipse begins, and Watching Eyes shield it. */
    static void abaddonPhases(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(new BlockPos(1, 1, 1));
        var boss = darktorch.endgame.Endgame.ABADDON.get().create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        boss.setPos(at.getX() + 0.5, at.getY() + 4, at.getZ() + 0.5);
        boss.setSanctum(at);
        level.addFreshEntity(boss);
        boss.forcePhase(darktorch.endgame.Abaddon.WHEELS);
        float max = boss.getMaxHealth(), gate = darktorch.endgame.Abaddon.ECLIPSE_AT * max;
        boss.setHealth(gate + 8);
        boss.hurtServer(level, level.damageSources().generic(), 40f);
        check(helper, Math.abs(boss.getHealth() - gate) < 0.01f, "a big hit should stop at the Eclipse gate (" + gate + "), health was " + boss.getHealth());
        helper.runAfterDelay(3, () -> {
            check(helper, boss.action() == darktorch.endgame.Abaddon.TRANSITION, "at the gate Abaddon should begin the Eclipse");
            check(helper, !boss.hurtServer(level, level.damageSources().generic(), 10f), "Abaddon can't be hurt while it changes");
        });
        helper.runAfterDelay(90, () -> {
            try {
                check(helper, boss.phase() == darktorch.endgame.Abaddon.ECLIPSE, "Abaddon should be in the Eclipse, was phase " + boss.phase());
                int eyes = boss.watchers(level).size();
                check(helper, eyes == 3, "three Watching Eyes should tear off for one fighter, found " + eyes);
                check(helper, boss.shielded(), "the Watching Eyes should shield Abaddon");
                float before = boss.getHealth();
                boss.hurtServer(level, level.damageSources().generic(), 20f);
                float lost = before - boss.getHealth();
                check(helper, lost > 0 && lost <= 5.01f, "shielded, a 20 hit should do at most a quarter, did " + lost);
            } finally {
                boss.watchers(level).forEach(net.minecraft.world.entity.Entity::discard);
                boss.discard();
            }
            helper.succeed();
        });
    }

    /**
     * Waits for the sky light at a place under the open sky. After so many tries it goes on without. The light engine
     * works on a thread of its own, and the test server's ticks go by as fast as they can: forty of them were over in
     * under a second, before it had caught up with a batch of new tests. So each try lets it finish first.
     */
    private static void whenSkyIsIn(GameTestHelper helper, BlockPos at, int tries, Runnable then) {
        var level = helper.getLevel();
        var light = level.getChunkSource().getLightEngine();
        var done = light.waitForPendingTasks(at.getX() >> 4, at.getZ() >> 4);
        light.tryScheduleUpdate();
        level.getServer().managedBlock(done::isDone);
        if (tries <= 0 || level.getBrightness(LightLayer.SKY, at) == 15) then.run();
        else helper.runAfterDelay(2, () -> whenSkyIsIn(helper, at, tries - 1, then));
    }

    /**
     * The point of darkness on the server: vanilla's own monster spawn rule (Monster.isDarkEnoughToSpawn, the check
     * natural spawning and spawners use) passes beside a dark block under the open sky, and stops passing when the
     * block goes. Done well above the test so no other test's darkness reaches it, and held back while another
     * test's micro sun is shining (its light reaches 39 blocks, and outshines darkness).
     */
    static void monstersSpawnInDarkness(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos block = helper.absolutePos(new BlockPos(1, 1, 1)).above(20), beside = block.above(), beyond = block.above(9);
        DarknessField field = DarknessField.of(level);
        check(helper, !level.isOutsideBuildHeight(beyond), "the test needs room overhead, y " + beyond.getY() + " is outside the world");
        // A chunk that has only just loaded may not have its sky light yet.
        whenSkyIsIn(helper, beside, 20, () -> whenSunless(helper, field, beside, 10, () -> {
            boolean day = level.getSkyDarken() <= 4;
            int skyBefore = level.getBrightness(LightLayer.SKY, beside);
            check(helper, field.at(beside) == 0, "nothing else should darken this spot, something cast " + field.at(beside));
            if (day) check(helper, skyBefore == 15 && !darkEnough(level, beside), "by day the open sky should be too bright for monsters (sky light "
                    + skyBefore + ", sky darkening " + level.getSkyDarken() + ")");
            level.setBlock(block, ModBlocks.DARK_GLOWSTONE.get().defaultBlockState(), 3);
            // The light engine works off-thread, and needs a moment to fill in the sky light of a section that has just
            // got its first block: wait until it has, so the darkness is measured against real stored light.
            helper.runAfterDelay(5, () -> whenLit(helper, field, beside, 16, () -> {
                try {
                    check(helper, field.at(beside) == 14, "beside dark glowstone should hold 14 darkness, held " + field.at(beside)
                            + " (block there: " + level.getBlockState(block) + ")");
                    int stored = storedSky(level, beside, skyBefore);
                    int sky = level.getBrightness(LightLayer.SKY, beside);
                    check(helper, sky == Math.max(0, stored - 14), "stored sky light " + stored + " less 14 darkness should read "
                            + Math.max(0, stored - 14) + " to the server, read " + sky);
                    boolean dark = darkEnough(level, beside);
                    DarkTorchMod.LOGGER.info("Spawn check beside dark glowstone: stored sky light {} reads {}, sky darkening {}, monsters can spawn: {}",
                            stored, sky, level.getSkyDarken(), dark);
                    check(helper, dark, "monsters should be able to spawn beside dark glowstone, even under the midday sky");
                    // (The test world's light engine doesn't always finish its sums, so "too bright" is only asked where it stored enough light.)
                    // Darkness ignores the sky light rule: even nine blocks out, where it is thin, monsters may spawn by day.
                    if (field.at(beyond) > 0 && level.getBrightness(LightLayer.BLOCK, beyond) == 0)
                        check(helper, darkEnough(level, beyond), "nine blocks away there is still darkness (" + field.at(beyond)
                                + "), and darkness ignores the sky, so monsters should be able to spawn there by day");
                } finally {
                    level.setBlock(block, Blocks.AIR.defaultBlockState(), 3);
                }
                when(helper, () -> field.at(beside) == 0, 40, () -> whenSunless(helper, field, beside, 10, () -> {
                    check(helper, field.at(beside) == 0, "the darkness should go with the block");
                    if (day && storedSky(level, beside, 15) > 7)
                        check(helper, !darkEnough(level, beside), "with the dark block gone, the sky should be too bright for monsters again");
                    helper.succeed();
                }));
            }));
        }));
    }

    /** Sky light straight from the light engine's storage, without Dark Torch's adjustment (or the fallback where nothing is stored). */
    private static int storedSky(net.minecraft.server.level.ServerLevel level, BlockPos p, int fallback) {
        var layer = level.getLightEngine().getLayerListener(LightLayer.SKY).getDataLayerData(net.minecraft.core.SectionPos.of(p));
        return layer == null ? fallback : layer.get(p.getX() & 15, p.getY() & 15, p.getZ() & 15);
    }

    /** Runs the body once no micro sun shines on the spot and the light engine has stored its sky light (or the tries run out). */
    /** Runs body once ready holds, checking every 2 ticks, or after the tries run out (body's own checks then fail). */
    private static void when(GameTestHelper helper, java.util.function.BooleanSupplier ready, int tries, Runnable body) {
        if (tries > 0 && !ready.getAsBoolean()) helper.runAfterDelay(2, () -> when(helper, ready, tries - 1, body));
        else body.run();
    }

    private static void whenLit(GameTestHelper helper, DarknessField field, BlockPos pos, int tries, Runnable body) {
        if (tries > 0 && (field.sunAt(pos) > 0 || storedSky(helper.getLevel(), pos, 15) < 15)) helper.runAfterDelay(5, () -> whenLit(helper, field, pos, tries - 1, body));
        else body.run();
    }

    /** Runs the body once no micro sun (another test's) lights the spot, looking again every few ticks. */
    private static void whenSunless(GameTestHelper helper, DarknessField field, BlockPos pos, int tries, Runnable body) {
        if (field.sunAt(pos) > 0 && tries > 0) helper.runAfterDelay(5, () -> whenSunless(helper, field, pos, tries - 1, body));
        else body.run();
    }

    /** Vanilla's monster light rule has dice in it: true if it passes at least once in a good many rolls. */
    private static boolean darkEnough(net.minecraft.server.level.ServerLevel level, BlockPos pos) {
        var random = net.minecraft.util.RandomSource.create(20261202L);
        for (int i = 0; i < 64; i++) if (net.minecraft.world.entity.monster.Monster.isDarkEnoughToSpawn(level, pos, random)) return true;
        return false;
    }

    private static darktorch.endgame.Abaddon fightingAbaddon(GameTestHelper helper, BlockPos at) {
        var level = helper.getLevel();
        var boss = darktorch.endgame.Endgame.ABADDON.get().create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        boss.setPos(at.getX() + 0.5, at.getY() + 4, at.getZ() + 0.5);
        boss.setSanctum(at);
        level.addFreshEntity(boss);
        boss.forcePhase(darktorch.endgame.Abaddon.WHEELS);
        return boss;
    }

    /** No sniping: an attacker outside the range Abaddon counts fighters in (where nothing of its is aimed) can't hurt it. */
    static void abaddonRange(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(new BlockPos(1, 1, 1));
        var boss = fightingAbaddon(helper, at);
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("zombie"));
        LivingEntity attacker = (LivingEntity) helper.spawn(type, new BlockPos(1, 1, 1));
        try {
            float full = boss.getHealth();
            // The Sanctum is what range is measured from: put it far from the attacker, and the same blow does nothing.
            boss.setSanctum(at.offset((int) darktorch.endgame.Abaddon.FIGHTER_RANGE + 10, 0, 0));
            check(helper, !boss.hurtServer(level, level.damageSources().mobAttack(attacker), 10f) && boss.getHealth() == full,
                    "a blow from outside the fight should do nothing");
            boss.setSanctum(at);
            check(helper, boss.hurtServer(level, level.damageSources().mobAttack(attacker), 10f) && boss.getHealth() < full,
                    "the same blow from inside the fight should land");
        } finally {
            attacker.discard();
            boss.discard();
        }
        helper.succeed();
    }

    /**
     * Joining late doesn't keep it small: each new player to hurt it makes it grow at once. Minecraft caps max health
     * at 1024, so the growth is in how much of each blow lands: its bar and its share of health stay as they were.
     */
    static void abaddonGrows(GameTestHelper helper) {
        var level = helper.getLevel();
        var boss = fightingAbaddon(helper, helper.absolutePos(new BlockPos(1, 1, 1)));
        try {
            float one = (float) darktorch.endgame.Abaddon.HEALTH, more = (float) darktorch.endgame.Abaddon.HEALTH_PER_FIGHTER;
            check(helper, boss.getMaxHealth() == one, "its own health should be " + one + ", was " + boss.getMaxHealth());
            boss.noteDamager(java.util.UUID.randomUUID());
            check(helper, boss.fighterCount() == 1 && boss.healthWorth() == one, "one attacker is what it was measured for");
            java.util.UUID second = java.util.UUID.randomUUID();
            boss.noteDamager(second);
            boss.noteDamager(second);
            check(helper, boss.fighterCount() == 2 && boss.healthWorth() == one + more, "a second attacker (counted once) should make its health worth "
                    + (one + more) + ", was " + boss.healthWorth());
            check(helper, boss.getHealth() == one, "growing shouldn't change its share of health, had " + boss.getHealth());
            // A 30 point blow that armor doesn't soften takes 30 off one fighter's boss, and 30 x 800/1200 = 20 off two fighters'.
            boss.hurtServer(level, level.damageSources().generic(), 30f);
            float lost = one - boss.getHealth();
            check(helper, Math.abs(lost - 30f * one / (one + more)) < 0.01f, "with two fighters a 30 blow should take 20, took " + lost);
            for (int i = 0; i < 6; i++) boss.noteDamager(java.util.UUID.randomUUID());
            check(helper, boss.fighterCount() == darktorch.endgame.Abaddon.MAX_FIGHTERS, "it stops growing at " + darktorch.endgame.Abaddon.MAX_FIGHTERS + " fighters");
            check(helper, boss.getMaxHealth() <= 1024f, "its own max health must stay under the game's cap of 1024");
        } finally {
            boss.discard();
        }
        helper.succeed();
    }

    /**
     * Its drops stay inside their bounds over many rolls: at least one Angel Core and never more than the two bonus
     * rolls and one a fighter on top, two or three nether stars, the Eye at most once, the vanilla handfuls in range, and no oversized stack.
     * The chances land roughly where they should.
     */
    static void abaddonDrops(GameTestHelper helper) {
        var random = net.minecraft.util.RandomSource.create(20261202L);
        int runs = 4000, fighters = 4, eyes = 0, thirdStars = 0;
        long cores = 0;
        for (int run = 0; run < runs; run++) {
            java.util.Map<net.minecraft.world.item.Item, Integer> got = new java.util.HashMap<>();
            for (ItemStack stack : darktorch.endgame.Abaddon.rewardDrops(random, fighters)) {
                check(helper, !stack.isEmpty() && stack.getCount() <= stack.getMaxStackSize(), "every drop should be a legal stack, got " + stack);
                if (stack.is(darktorch.endgame.Endgame.ANGEL_CORE.get()))
                    check(helper, stack.getCount() == 1, "Angel Cores don't stack: each should be its own stack, got " + stack.getCount());
                got.merge(stack.getItem(), stack.getCount(), Integer::sum);
            }
            int c = got.getOrDefault(darktorch.endgame.Endgame.ANGEL_CORE.get(), 0);
            int stars = got.getOrDefault(net.minecraft.world.item.Items.NETHER_STAR, 0);
            int eye = got.getOrDefault(darktorch.endgame.Endgame.EYE_OF_THE_OPHANIM.get(), 0);
            int enderEyes = got.getOrDefault(net.minecraft.world.item.Items.ENDER_EYE, 0);
            int pearls = got.getOrDefault(net.minecraft.world.item.Items.ENDER_PEARL, 0);
            int rods = got.getOrDefault(net.minecraft.world.item.Items.BLAZE_ROD, 0);
            check(helper, c >= 1 && c <= 3 + fighters, "Angel Cores should be 1 to " + (3 + fighters) + ", were " + c);
            check(helper, stars == 2 || stars == 3, "nether stars should be 2 or 3, were " + stars);
            check(helper, eye <= 1, "at most one Eye of the Ophanim, got " + eye);
            check(helper, enderEyes >= 3 && enderEyes <= 10, "ender eyes should be 3 to 10, were " + enderEyes);
            check(helper, pearls >= 5 && pearls <= 15, "ender pearls should be 5 to 15, were " + pearls);
            check(helper, rods >= 3 && rods <= 7, "blaze rods should be 3 to 7, were " + rods);
            cores += c;
            eyes += eye;
            if (stars == 3) thirdStars++;
        }
        double coreMean = cores / (double) runs, eyeRate = eyes / (double) runs, starRate = thirdStars / (double) runs;
        // 1 sure + 0.75 + 0.5 + 4 x 0.5 = 4.25.
        check(helper, Math.abs(coreMean - 4.25) < 0.15, "with 4 fighters Angel Cores should average 4.25, averaged " + coreMean);
        check(helper, Math.abs(eyeRate - 0.3) < 0.04, "the Eye should fall about 30% of the time, fell " + eyeRate);
        check(helper, Math.abs(starRate - 0.5) < 0.04, "a third nether star should fall about half the time, fell " + starRate);
        // With no fighters counted, it is the sure core and the two bonus rolls: 1 to 3, averaging 2.25.
        long alone = 0;
        for (int run = 0; run < 2000; run++) {
            int c = 0;
            for (ItemStack stack : darktorch.endgame.Abaddon.rewardDrops(random, 0))
                if (stack.is(darktorch.endgame.Endgame.ANGEL_CORE.get())) c += stack.getCount();
            check(helper, c >= 1 && c <= 3, "with no fighters 1 to 3 Angel Cores should fall, got " + c);
            alone += c;
        }
        check(helper, Math.abs(alone / 2000.0 - 2.25) < 0.08, "with no fighters Angel Cores should average 2.25, averaged " + alone / 2000.0);
        helper.succeed();
    }

    /**
     * The gifts arrive in a chest on top of whatever is at the Sanctum, holding all the loot; loot too big for one
     * chest makes a double chest.
     */
    static void abaddonChest(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos sanctum = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(sanctum, Blocks.STONE.defaultBlockState());
        var loot = darktorch.endgame.Abaddon.rewardDrops(net.minecraft.util.RandomSource.create(7L), 3);
        int stacks = loot.size();
        BlockPos at = darktorch.endgame.AbaddonGifts.deliver(level, sanctum, new java.util.ArrayList<>(loot));
        check(helper, sanctum.above().equals(at), "the chest should sit on top of the stone at the Sanctum, was at " + at);
        check(helper, level.getBlockEntity(at) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity, "a chest should be there");
        var chest = (net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(at);
        int filled = 0;
        for (int i = 0; i < chest.getContainerSize(); i++) if (!chest.getItem(i).isEmpty()) filled++;
        check(helper, filled == stacks, "the chest should hold all " + stacks + " stacks, held " + filled);
        // Empty it first: breaking a chest spills what it holds, which would muddle the spill count below.
        chest.clearContent();
        level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());

        // 30 stacks don't fit one chest: a double chest takes them all.
        java.util.List<ItemStack> big = new java.util.ArrayList<>();
        for (int i = 0; i < 30; i++) big.add(new ItemStack(net.minecraft.world.item.Items.BLAZE_ROD, 64));
        BlockPos at2 = darktorch.endgame.AbaddonGifts.deliver(level, sanctum, big);
        check(helper, at2 != null && level.getBlockState(at2).getValue(net.minecraft.world.level.block.ChestBlock.TYPE)
                != net.minecraft.world.level.block.state.properties.ChestType.SINGLE, "30 stacks should make a double chest");
        int items = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(at2).inflate(3)).size();
        check(helper, items == 0, "nothing should spill when a double chest fits it all, " + items + " spilled");
        helper.succeed();
    }

    /** The gaze stops following half a second before it fires, and 0.3 of one in Judgement, where two more beams come beside it. */
    static void abaddonGazeLock(GameTestHelper helper) {
        var boss = fightingAbaddon(helper, helper.absolutePos(new BlockPos(1, 1, 1)));
        try {
            int early = boss.gazeLock();
            boss.forcePhase(darktorch.endgame.Abaddon.JUDGEMENT);
            int late = boss.gazeLock();
            check(helper, early == 20 && late == 24, "the gaze should lock at tick 20 of 30, and at 24 in Judgement; locked at " + early + " and " + late);
        } finally {
            boss.discard();
        }
        helper.succeed();
    }

    /** No wearing it down by stepping out: with nobody fighting it mends, slowly, after a grace period. */
    static void abaddonMends(GameTestHelper helper) {
        var boss = fightingAbaddon(helper, helper.absolutePos(new BlockPos(1, 1, 1)));
        float start = boss.getMaxHealth() * 0.8f;
        boss.setHealth(start);
        int grace = darktorch.endgame.Abaddon.MEND_AFTER;
        // Held where it is: left to hover it drifts off round its Sanctum, out of the chunks the test keeps ticking, and stops.
        double x = boss.getX(), y = boss.getY(), z = boss.getZ();
        for (int t = 1; t < grace + 70; t++) helper.runAfterDelay(t, () -> boss.setPos(x, y, z));
        helper.runAfterDelay(grace - 40, () -> {
            if (boss.getHealth() != start) {
                boss.discard();
                throw helper.assertionException(Component.literal("it shouldn't mend during the grace period, health went " + start + " to " + boss.getHealth()));
            }
        });
        helper.runAfterDelay(grace + 70, () -> {
            float now = boss.getHealth();
            boss.discard();
            check(helper, now > start && now <= start + boss.getMaxHealth() * 0.05f, "left alone it should mend a little, health went " + start + " to " + now);
            helper.succeed();
        });
    }

    static void condenser(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        helper.setBlock(at, darktorch.endgame.Endgame.ESSENCE_CONDENSER.get());
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var level = helper.getLevel();
        BlockPos pos = helper.absolutePos(at);
        ItemStack world = new ItemStack(darktorch.endgame.Endgame.WORLD_ESSENCE.get(), 64);
        darktorch.endgame.EndgameEvents.feed(level, pos, level.getBlockState(pos), world, player);
        check(helper, world.isEmpty(), "the condenser should take the whole stack of world essence");
        check(helper, level.getBlockEntity(pos) instanceof darktorch.endgame.CondenserBlockEntity be && be.fed().size() == 1
                && level.getBlockState(pos).getValue(darktorch.endgame.CondenserBlock.CHARGE) == 1, "it should hold the world essence");
        ItemStack few = new ItemStack(darktorch.endgame.Endgame.GROVE_ESSENCE.get(), 8);
        darktorch.endgame.EndgameEvents.feed(level, pos, level.getBlockState(pos), few, player);
        check(helper, few.getCount() == 8, "too few grove essence should be refused");
        darktorch.endgame.EndgameEvents.feed(level, pos, level.getBlockState(pos), new ItemStack(darktorch.endgame.Endgame.GROVE_ESSENCE.get(), 16), player);
        darktorch.endgame.EndgameEvents.feed(level, pos, level.getBlockState(pos), new ItemStack(darktorch.endgame.Endgame.TERRA_ESSENCE.get(), 16), player);
        check(helper, level.getBlockEntity(pos) instanceof darktorch.endgame.CondenserBlockEntity be2 && be2.fed().isEmpty()
                && level.getBlockState(pos).getValue(darktorch.endgame.CondenserBlock.CHARGE) == 0, "it should empty once it condenses");
        var out = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(2),
                e -> e.getItem().is(darktorch.endgame.Endgame.UNIVERSAL_ESSENCE.get()));
        check(helper, out.size() == 1, "one universal essence should come out, found " + out.size());
        out.forEach(net.minecraft.world.entity.Entity::discard);
        helper.succeed();
    }

    static void solarBlade(GameTestHelper helper) {
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("zombie"));
        LivingEntity zombie = (LivingEntity) helper.spawn(type, new BlockPos(1, 1, 1));
        LivingEntity attacker = (LivingEntity) helper.spawn(type, new BlockPos(0, 1, 0));
        float before = zombie.getHealth();
        ItemStack blade = new ItemStack(darktorch.endgame.Endgame.SOLAR_BLADE.get());
        blade.getItem().hurtEnemy(blade, zombie, attacker);
        check(helper, zombie.getRemainingFireTicks() > 0, "the solar blade should set its mark alight");
        check(helper, zombie.getHealth() < before, "the solar blade should sear the undead");
        zombie.discard();
        attacker.discard();
        helper.succeed();
    }

    static void quickCreeper(GameTestHelper helper) {
        var creeper = helper.spawn(ModEntities.DARK_CREEPER.get(), new BlockPos(1, 1, 1));
        double speed = creeper.getAttributeValue(Attributes.MOVEMENT_SPEED);
        check(helper, speed > 0.25, "a dark creeper should outpace a creeper's 0.25, was " + speed);
        var sheep = helper.spawn(ModEntities.DARK_SHEEP.get(), new BlockPos(0, 1, 0));
        var mate = helper.spawn(ModEntities.DARK_SHEEP.get(), new BlockPos(2, 1, 2));
        var lamb = sheep.getBreedOffspring(helper.getLevel(), mate);
        check(helper, lamb instanceof darktorch.entity.DarkSheep, "dark sheep should breed dark lambs");
        helper.succeed();
    }

    /** Block light straight from the light engine's storage, without Dark Torch's adjustment. */
    private static int raw(GameTestHelper helper, BlockPos rel) {
        BlockPos p = helper.absolutePos(rel);
        var layer = helper.getLevel().getLightEngine().getLayerListener(LightLayer.BLOCK).getDataLayerData(net.minecraft.core.SectionPos.of(p));
        return layer == null ? -1 : layer.get(p.getX() & 15, p.getY() & 15, p.getZ() & 15);
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    static final class Instance extends GameTestInstance {
        static final MapCodec<Instance> CODEC = MapCodec.unit(() -> {
            throw new UnsupportedOperationException("Dark Torch game tests are registered in code");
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
            return Component.literal("Dark Torch: " + name);
        }
    }

    /** Dark lava + dark water = blackstone; either with the other's vanilla twin = cobblestone. */
    static void liquidsMakeStone(GameTestHelper helper) {
        BlockPos a = new BlockPos(0, 1, 0), b = new BlockPos(2, 1, 0), c = new BlockPos(0, 1, 2);
        for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
        helper.setBlock(a, darktorch.DarkFluids.DARK_LAVA_BLOCK.get());
        helper.setBlock(b, darktorch.DarkFluids.DARK_LAVA_BLOCK.get());
        helper.setBlock(c, Blocks.LAVA);
        helper.setBlock(a.above(), darktorch.DarkFluids.DARK_WATER_BLOCK.get());
        helper.setBlock(b.above(), Blocks.WATER);
        helper.setBlock(c.above(), darktorch.DarkFluids.DARK_WATER_BLOCK.get());
        helper.runAfterDelay(10, () -> {
            var level = helper.getLevel();
            check(helper, level.getBlockState(helper.absolutePos(a)).is(Blocks.BLACKSTONE), "dark lava under dark water should turn to blackstone, was " + level.getBlockState(helper.absolutePos(a)));
            check(helper, level.getBlockState(helper.absolutePos(b)).is(Blocks.COBBLESTONE), "dark lava under water should turn to cobblestone, was " + level.getBlockState(helper.absolutePos(b)));
            check(helper, level.getBlockState(helper.absolutePos(c)).is(Blocks.COBBLESTONE), "lava under dark water should turn to cobblestone, was " + level.getBlockState(helper.absolutePos(c)));
            helper.succeed();
        });
    }

    /** Dark water and brightwater lose a level a block, as water does (so they stop), and look five blocks for a drop (water four). */
    static void watersSpread(GameTestHelper helper) {
        try {
            var dropOff = net.minecraft.world.level.material.FlowingFluid.class.getDeclaredMethod("getDropOff", net.minecraft.world.level.LevelReader.class);
            var slope = net.minecraft.world.level.material.FlowingFluid.class.getDeclaredMethod("getSlopeFindDistance", net.minecraft.world.level.LevelReader.class);
            dropOff.setAccessible(true);
            slope.setAccessible(true);
            for (var f : new net.minecraft.world.level.material.FlowingFluid[] {darktorch.DarkFluids.DARK_WATER.get(),
                    darktorch.DarkFluids.FLOWING_DARK_WATER.get(), darktorch.DarkFluids.BRIGHTWATER.get(),
                    darktorch.DarkFluids.FLOWING_BRIGHTWATER.get()}) {
                int d = (int) dropOff.invoke(f, helper.getLevel()), sl = (int) slope.invoke(f, helper.getLevel());
                check(helper, d == 1, f + " should lose one level a block, lost " + d);
                check(helper, sl == 5, f + " should look 5 blocks for a drop, looked " + sl);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        helper.succeed();
    }

    /**
     * Pours water, dark water and brightwater each onto its own flat stone floor high above the test (out
     * of every other test's way) and counts how far each runs. Water covers at most the 113 blocks within
     * seven steps of the source; the dark waters should do the same.
     */
    static void watersStop(GameTestHelper helper) {
        var level = helper.getLevel();
        net.minecraft.world.level.block.Block[] liquids = {Blocks.WATER, darktorch.DarkFluids.DARK_WATER_BLOCK.get(),
                darktorch.DarkFluids.BRIGHTWATER_BLOCK.get()};
        BlockPos base = helper.absolutePos(new BlockPos(1, 60, 1));
        int r = 11;
        for (int i = 0; i < liquids.length; i++) {
            BlockPos c = base.above(i * 6);
            for (int dx = -r; dx <= r; dx++)
                for (int dz = -r; dz <= r; dz++) {
                    level.setBlockAndUpdate(c.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
                    for (int dy = 0; dy <= 3; dy++) level.setBlockAndUpdate(c.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
            level.setBlockAndUpdate(c, liquids[i].defaultBlockState());
        }
        helper.runAfterDelay(80, () -> {
            StringBuilder counts = new StringBuilder();
            boolean ok = true;
            for (int i = 0; i < liquids.length; i++) {
                BlockPos c = base.above(i * 6);
                int n = 0, far = 0;
                for (int dx = -r; dx <= r; dx++)
                    for (int dz = -r; dz <= r; dz++) {
                        if (!level.getFluidState(c.offset(dx, 0, dz)).isEmpty()) {
                            n++;
                            far = Math.max(far, Math.abs(dx) + Math.abs(dz));
                        }
                        level.setBlockAndUpdate(c.offset(dx, 0, dz), Blocks.AIR.defaultBlockState());
                        level.setBlockAndUpdate(c.offset(dx, -1, dz), Blocks.AIR.defaultBlockState());
                    }
                counts.append(liquids[i].getDescriptionId()).append(": ").append(n).append(" blocks, ").append(far).append(" far; ");
                if (n > 113 || far > 7) ok = false;
            }
            check(helper, ok, "the waters should run at most 7 blocks on flat ground like water: " + counts);
            helper.succeed();
        });
    }

    /**
     * The same pour at the top of a staircase hill (steps a block down every three blocks, out four steps
     * each way): each liquid should cover about as much of the hill as water does.
     */
    static void watersDownhill(GameTestHelper helper) {
        var level = helper.getLevel();
        net.minecraft.world.level.block.Block[] liquids = {Blocks.WATER, darktorch.DarkFluids.DARK_WATER_BLOCK.get(),
                darktorch.DarkFluids.BRIGHTWATER_BLOCK.get()};
        int r = 14;
        BlockPos base = helper.absolutePos(new BlockPos(1, 90, 1));
        for (int i = 0; i < liquids.length; i++) {
            BlockPos c = base.above(i * 10);
            for (int dx = -r; dx <= r; dx++)
                for (int dz = -r; dz <= r; dz++) {
                    int top = -Math.min(5, Math.max(Math.abs(dx), Math.abs(dz)) / 3);
                    for (int dy = -7; dy <= 2; dy++)
                        level.setBlockAndUpdate(c.offset(dx, dy, dz), (dy < top ? Blocks.STONE : Blocks.AIR).defaultBlockState());
                }
            level.setBlockAndUpdate(c, liquids[i].defaultBlockState());
        }
        helper.runAfterDelay(95, () -> {
            int[] n = new int[liquids.length];
            for (int i = 0; i < liquids.length; i++) {
                BlockPos c = base.above(i * 10);
                for (int dx = -r; dx <= r; dx++)
                    for (int dz = -r; dz <= r; dz++)
                        for (int dy = -7; dy <= 2; dy++) {
                            BlockPos p = c.offset(dx, dy, dz);
                            if (!level.getFluidState(p).isEmpty()) n[i]++;
                            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                        }
            }
            String counts = "water " + n[0] + ", dark water " + n[1] + ", brightwater " + n[2];
            DarkTorchMod.LOGGER.info("Downhill pour: {}", counts);
            check(helper, n[1] <= n[0] * 1.5 + 8 && n[2] <= n[0] * 1.5 + 8, "the dark waters should cover a hill about as water does: " + counts);
            helper.succeed();
        });
    }

    /** A flat floor with a drop three blocks east of the pour: water runs only toward the drop. Logs each liquid's map. */
    static void watersSeekDrop(GameTestHelper helper) {
        var level = helper.getLevel();
        net.minecraft.world.level.block.Block[] liquids = {Blocks.WATER, darktorch.DarkFluids.DARK_WATER_BLOCK.get()};
        int r = 8;
        BlockPos base = helper.absolutePos(new BlockPos(1, 130, 1));
        for (int i = 0; i < liquids.length; i++) {
            BlockPos c = base.above(i * 8);
            for (int dx = -r; dx <= r; dx++)
                for (int dz = -r; dz <= r; dz++)
                    for (int dy = -4; dy <= 2; dy++) {
                        boolean floor = dy == -1 && !(dx == 3 && dz == 0) || dy == -4;
                        level.setBlockAndUpdate(c.offset(dx, dy, dz), (floor ? Blocks.STONE : Blocks.AIR).defaultBlockState());
                    }
            level.setBlockAndUpdate(c, liquids[i].defaultBlockState());
        }
        helper.runAfterDelay(40, () -> {
            int[] west = new int[liquids.length];
            for (int i = 0; i < liquids.length; i++) {
                BlockPos c = base.above(i * 8);
                StringBuilder map = new StringBuilder();
                for (int dz = -r; dz <= r; dz++) {
                    map.append('\n');
                    for (int dx = -r; dx <= r; dx++) {
                        var fs = level.getFluidState(c.offset(dx, 0, dz));
                        map.append(fs.isEmpty() ? '.' : fs.isSource() ? 'S' : (char) ('0' + fs.getAmount()));
                        if (!fs.isEmpty() && dx < 0) west[i]++;
                    }
                }
                DarkTorchMod.LOGGER.info("Drop test {}:{}", liquids[i].getDescriptionId(), map);
                for (int dx = -r; dx <= r; dx++)
                    for (int dz = -r; dz <= r; dz++)
                        for (int dy = -4; dy <= 2; dy++) level.setBlock(c.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
            }
            check(helper, west[1] <= west[0], "dark water should run toward the drop as water does (west of the pour: water " + west[0] + ", dark water " + west[1] + ")");
            helper.succeed();
        });
    }
}
