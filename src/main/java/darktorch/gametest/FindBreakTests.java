package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.FindBreaks;
import darktorch.abyss.FindPart;
import darktorch.abyss.FindTesting;
import darktorch.relic.RelicRegister;
import darktorch.relic.Relics;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import org.joml.Vector3f;

/** Small finds that break (breakable-finds/spec.md): each built far off on a floor of its own, away from every other test. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class FindBreakTests {
    private FindBreakTests() {}

    /** Where they're built: on a chunk's edge, so every find crosses one. */
    private static final int X = 40000, Y = 120, Z = 40000, APART = 96;

    /** Dominion's items that have home regions (dominion, data/dominion/economy/scarcity.txt, 29 December): no find may give one. */
    private static final Set<String> HOMED = Set.of("oak_log", "birch_log", "spruce_log", "jungle_log", "acacia_log", "dark_oak_log", "mangrove_log", "cherry_log", "pale_oak_log", "poplar_log", "bamboo_block",
            "wheat", "carrot", "potato", "beetroot", "pumpkin", "melon", "cocoa_beans", "sugar_cane", "cactus", "sweet_berries", "glow_berries", "sea_pickle", "sand", "red_sand", "terracotta", "packed_ice", "blue_ice",
            "powder_snow_bucket", "snow_block", "slime_ball", "clay_ball", "mud", "honeycomb", "honey_bottle", "armadillo_scute", "resin_clump", "podzol", "mycelium", "shelf_mushroom", "prismarine_shard", "tropical_fish",
            "calcite", "lily_pad", "blue_orchid", "sunflower", "pink_petals", "dead_bush", "salmon", "moss_block", "snowball", "ice", "pufferfish", "pale_moss_block", "coal", "coal_block", "raw_iron", "iron_ingot",
            "iron_block", "iron_nugget", "raw_copper", "copper_block", "copper_ingot", "raw_gold", "gold_ingot", "gold_block", "gold_nugget", "redstone", "redstone_block", "emerald", "lapis_lazuli", "lapis_block", "diamond",
            "diamond_block");

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        // Each has the floor to itself.
        add(event, "every_drawn_find_has_its_drop", 100, FindBreakTests::table);
        add(event, "every_find_breaks_whole_and_once", 2400, FindBreakTests::every);
        add(event, "a_find_falls_with_its_ground", 400, FindBreakTests::footing);
        add(event, "finds_dont_break_by_themselves", 400, FindBreakTests::stand);
        add(event, "hits_count_close_together_and_not_in_adventure", 400, FindBreakTests::hits);
        add(event, "a_click_reaches_the_barrel_behind", 200, FindBreakTests::click);
        add(event, "relics_come_only_while_none_is_out", 100, FindBreakTests::relics);
    }

    private static int n;

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("find_breaks_" + n++));
        String id = "find_breaks_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean right, String wrong) {
        if (!right) throw helper.assertionException(Component.literal(wrong));
    }

    /** Flat ground for a find, with nothing over it. */
    private static AABB ground(ServerLevel level, BlockPos at) {
        AABB box = new AABB(at.getX() - 20, at.getY() - 10, at.getZ() - 20, at.getX() + 21, at.getY() + 26, at.getZ() + 21);
        for (Entity e : level.getEntities((Entity) null, box, e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-20, -10, -20), at.offset(20, 25, 20))) {
            BlockState want = p.getY() <= at.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState();
            if (level.getBlockState(p) != want) level.setBlock(p, want, 2 | 16);
        }
        return box;
    }

    private static AABB wake(ServerLevel level, BlockPos at) {
        DarkTorchGameTests.awake(level, at.offset(-24, 0, -24), at.offset(24, 0, 24));
        return ground(level, at);
    }

    private static List<BlockState> blocks(ServerLevel level, BlockPos at) {
        List<BlockState> out = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-20, -10, -20), at.offset(20, 25, 20))) out.add(level.getBlockState(p));
        return out;
    }

    /** Finds that are no longer made. Nothing's left to build them from, but any already standing still break. */
    private static final List<String> CUT = List.of("chesed_coat_cairn", "chesed_filled_boots", "chesed_umbrella", "tiferet_torn_coat");

    private static List<FindPart> parts(ServerLevel level, AABB box) {
        return level.getEntitiesOfClass(FindPart.class, box);
    }

    /** Every find with a piece that isn't a block is in the table, and each that breaks has a loot table of real items, none of which has a home in Dominion. */
    private static void table(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        // Da'at's own are doubt, and nothing can touch them.
        for (String name : FindTesting.pieced()) if (FindBreaks.info(name) == null && !name.startsWith("daat_")) wrong.add(name + " isn't in the table");
        var tables = helper.getLevel().getServer().reloadableRegistries();
        int most = 0;
        for (String name : FindBreaks.all()) {
            var i = FindBreaks.info(name);
            if (i.mark() || i.keepsake()) continue;
            var key = ResourceKey.create(Registries.LOOT_TABLE, DarkTorchMod.id("finds/" + name));
            var table = tables.getLootTable(key);
            if (table == net.minecraft.world.level.storage.loot.LootTable.EMPTY) {
                wrong.add(name + " has no loot table");
                continue;
            }
            var with = new net.minecraft.world.level.storage.loot.LootParams.Builder(helper.getLevel()).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.ZERO)
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
            boolean any = false;
            for (int k = 0; k < 20; k++) for (var s : table.getRandomItems(with)) {
                any = true;
                most = Math.max(most, s.getCount());
                Identifier id = BuiltInRegistries.ITEM.getKey(s.getItem());
                if (id.getNamespace().equals("minecraft") && HOMED.contains(id.getPath())) wrong.add(name + " gives " + id + ", which has a home in Dominion");
            }
            if (!any) wrong.add(name + " gives nothing");
        }
        // These are cut, but the ones already standing in somebody's world must still break and pay.
        for (String old : CUT) {
            if (!FindBreaks.breaks(old)) wrong.add(old + " no longer breaks where it stands");
            if (FindTesting.pieced().contains(old)) wrong.add(old + " was cut");
        }
        // 26.3 reads a count only from "modifier", and skips the old "functions" without a word.
        if (most < 2) wrong.add("no find ever gives more than one of a thing: the tables' counts aren't being read");
        check(helper, wrong.isEmpty(), wrong.size() + " wrong: " + String.join("; ", wrong.subList(0, Math.min(12, wrong.size()))));
        helper.succeed();
    }

    /** Each breakable find, one after another in the same place: it has parts, all of it goes at once, its real blocks stay (but for a keepsake's own), and it pays only once. */
    private static void every(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = new BlockPos(X, Y, Z);
        List<String> all = FindBreaks.all().stream().filter(FindBreaks::breaks).filter(n -> !CUT.contains(n)).filter(n -> !FindBreaks.info(n).mark()).sorted().toList();
        List<String> wrong = new ArrayList<>();
        int[] next = {0};
        FindBreaks.forget();
        wake(level, at);
        helper.onEachTick(() -> {
            for (int k = 0; k < 3 && next[0] < all.size(); k++) {
                String name = all.get(next[0]++);
                AABB box = ground(level, at);
                long hash = FindTesting.hash(name, false, next[0] * 100_000L);
                FindTesting.build(level, at, name, hash);
                List<FindPart> parts = parts(level, box);
                if (parts.isEmpty()) {
                    wrong.add(name + " has no parts");
                    continue;
                }
                if (parts.size() > FindBreaks.MOST) wrong.add(name + " has " + parts.size() + " parts");
                // A keepsake takes its own real blocks with it; every other find leaves them.
                List<BlockState> before = blocks(level, at).stream().map(b -> darktorch.abyss.Keepsakes.takes(name, b) ? Blocks.AIR.defaultBlockState() : b).toList();
                if (!FindBreaks.breaks(level, parts.getFirst(), null, true)) {
                    wrong.add(name + " wouldn't break");
                    continue;
                }
                String tag = FindBreaks.tagOf(hash);
                long left = level.getEntities((Entity) null, box, e -> e.isAlive() && (e.entityTags().contains(tag) || e instanceof Display || e instanceof ArmorStand || e instanceof FindPart)).size();
                if (left > 0) wrong.add(name + " left " + left + " pieces");
                if (!before.equals(blocks(level, at))) wrong.add(name + " changed its real blocks");
                int items = level.getEntitiesOfClass(ItemEntity.class, box).size();
                if (FindBreaks.breaks(level, parts.getFirst(), null, true) || level.getEntitiesOfClass(ItemEntity.class, box).size() != items) wrong.add(name + " paid twice");
            }
            if (next[0] >= all.size()) {
                ground(level, at);
                if (!wrong.isEmpty()) wrong.forEach(w -> DarkTorchMod.LOGGER.error("find breaks: {}", w));
                check(helper, wrong.isEmpty(), wrong.size() + " of " + all.size() + " wrong: " + String.join("; ", wrong.subList(0, Math.min(10, wrong.size()))));
                helper.succeed();
            }
        });
    }

    /** Take away what a find's pieces rest on and they fall, giving what they would have, and nothing is left in the air. */
    private static void footing(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = new BlockPos(X + APART, Y, Z);
        AABB box = wake(level, at);
        long hash = FindTesting.hash("binah_cut_mooring", false, 50_000_000L);
        FindTesting.build(level, at, "binah_cut_mooring", hash);
        String tag = FindBreaks.tagOf(hash);
        helper.runAfterDelay(30, () -> {
            BlockPos foot = parts(level, box).stream().map(FindPart::footing).filter(java.util.Objects::nonNull).findFirst().orElse(null);
            check(helper, foot != null, "something of it should rest on a block");
            level.setBlock(foot, Blocks.AIR.defaultBlockState(), 3);
        });
        helper.runAfterDelay(60, () -> {
            check(helper, level.getEntities((Entity) null, box, e -> e.entityTags().contains(tag)).isEmpty(), "none of it should be left");
            check(helper, !level.getEntitiesOfClass(ItemEntity.class, box).isEmpty(), "and it should give what it's made of");
            ground(level, at);
            helper.succeed();
        });
    }

    /** As made, every find stands: those over water, a hole or nothing too. */
    private static void stand(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        String[] names = {"binah_open_grave", "chesed_fishing_hole", "yesod_wet_well", "tiferet_ferry_rope", "chokmah_great_ball", "chesed_berry_trail", "chesed_caught_kite", "chesed_cloud_rope", "chokmah_rope_ladder"};
        List<AABB> boxes = new ArrayList<>();
        int[] count = new int[names.length];
        for (int k = 0; k < names.length; k++) {
            BlockPos at = new BlockPos(X + APART * (2 + k), Y, Z);
            boxes.add(wake(level, at));
            FindTesting.build(level, at, names[k], FindTesting.hash(names[k], false, 60_000_000L + k * 100_000L));
            count[k] = level.getEntities((Entity) null, boxes.get(k), e -> e instanceof FindPart || e instanceof Display).size();
            check(helper, count[k] > 0, names[k] + " should have been built");
        }
        helper.runAfterDelay(60, () -> {
            for (int k = 0; k < names.length; k++) {
                int now = level.getEntities((Entity) null, boxes.get(k), e -> e instanceof FindPart || e instanceof Display).size();
                check(helper, now == count[k], names[k] + " should still stand whole, but has " + now + " of " + count[k]);
            }
            for (int k = 0; k < names.length; k++) ground(level, new BlockPos(X + APART * (2 + k), Y, Z));
            helper.succeed();
        });
    }

    /** Two hits break a small one only if they're close together, nothing breaks for somebody in adventure, and a creative player's one hit takes it and gives nothing. */
    private static void hits(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = new BlockPos(X + APART * 12, Y, Z);
        AABB box = wake(level, at);
        FindBreaks.forget();
        FindTesting.build(level, at, "keter_sandal", FindTesting.hash("keter_sandal", false, 70_000_000L));
        var p = helper.makeMockServerPlayerInLevel();
        p.snapTo(at.getX() + 0.5, at.getY() + 1, at.getZ() + 3.5);
        p.setGameMode(GameType.ADVENTURE);
        FindPart part = parts(level, box).getFirst();
        FindBreaks.hit(level, part, p);
        FindBreaks.hit(level, part, p);
        check(helper, part.isAlive(), "nothing breaks in adventure");
        p.setGameMode(GameType.SURVIVAL);
        FindBreaks.hit(level, part, p);
        check(helper, part.isAlive(), "one hit shouldn't break it");
        helper.runAfterDelay(60, () -> {
            check(helper, part.isAlive(), "it shouldn't break by itself, in " + p.gameMode.getGameModeForPlayer());
            FindBreaks.hit(level, part, p);
            check(helper, part.isAlive(), "two hits three seconds apart shouldn't break it");
            FindBreaks.hit(level, part, p);
            check(helper, !part.isAlive(), "two close together should");
            check(helper, level.getEntitiesOfClass(ItemEntity.class, box).stream().anyMatch(i -> i.getItem().is(net.minecraft.world.item.Items.LEATHER)), "and give its leather");
            level.getEntitiesOfClass(ItemEntity.class, box).forEach(Entity::discard);
            ground(level, at);
            FindTesting.build(level, at, "keter_sandal", FindTesting.hash("keter_sandal", false, 71_000_000L));
            var q = parts(level, box);
            check(helper, !q.isEmpty(), "a second sandal should be there");
            p.setGameMode(GameType.CREATIVE);
            FindBreaks.hit(level, q.getFirst(), p);
            check(helper, !q.getFirst().isAlive() && level.getEntitiesOfClass(ItemEntity.class, box).isEmpty(), "a creative player breaks it at once and gets nothing");
            ground(level, at);
            helper.succeed();
        });
    }

    /** A right click on a part goes on to the barrel behind it. */
    private static void click(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = new BlockPos(X + APART * 13, Y, Z);
        wake(level, at);
        BlockPos barrel = at.above();
        level.setBlock(barrel, Blocks.BARREL.defaultBlockState(), 3);
        FindPart part = FindPart.alone(level, new Vec3(barrel.getX() + 0.5, barrel.getY() + 0.2, barrel.getZ() + 0.5), new Vector3f(1.2f, 1, 1.2f), "binah_bottle", 12345);
        var p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        p.snapTo(barrel.getX() + 0.5, barrel.getY() - 0.6, barrel.getZ() + 3.5, 180, 10);
        p.setYRot(180);
        p.setYHeadRot(180);
        p.setXRot(10);
        var was = p.containerMenu;
        part.interact(p, InteractionHand.MAIN_HAND, part.position());
        var hit = level.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(), p.getEyePosition().add(p.getViewVector(1).scale(p.blockInteractionRange())), net.minecraft.world.level.ClipContext.Block.OUTLINE,
                net.minecraft.world.level.ClipContext.Fluid.NONE, p));
        check(helper, p.containerMenu != was, "the barrel should have opened: looking at " + hit.getBlockPos() + " " + hit.getType() + " for " + barrel + ", from " + p.getEyePosition() + " " + p.getViewVector(1));
        p.closeContainer();
        part.discard();
        ground(level, at);
        helper.succeed();
    }

    /** One of a kind comes only while none is out; Da'at gives none; a find that shows its relic always gives it. */
    private static void relics(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var register = RelicRegister.of(level);
        var ladder = Relics.JACOBS_LADDER.get();
        boolean was = register.isOut(ladder);
        register.claim(ladder);
        check(helper, FindBreaks.relic(level, "tiferet_stone_pillow", 1, true).isEmpty(), "the Ladder is out, so the pillow gives only its plain drop");
        register.lost(ladder);
        check(helper, FindBreaks.relic(level, "tiferet_stone_pillow", 1, true).is(ladder) && register.isOut(ladder), "with none out it gives the Ladder, and it's out");
        if (!was) register.lost(ladder);
        check(helper, !FindBreaks.ownFloor(AbyssMap.DAAT, "tiferet_stone_pillow") && !FindBreaks.ownFloor(AbyssMap.DAAT, "daat_own_grave") && FindBreaks.ownFloor(AbyssMap.TIFERET, "tiferet_stone_pillow"),
                "a relic comes only on its own floor, and never in Da'at");
        check(helper, FindBreaks.relic(level, "hod_city_seal", 1, true).is(Relics.RED_TAPE.get()), "the seal always gives Red Tape");
        var lamp = Relics.LAMP.get();
        if (!register.isOut(lamp)) {
            long plain = FindTesting.hash("yesod_mist_lantern", false, 80_000_000L);
            while (FindBreaks.shows("yesod_mist_lantern", plain)) plain++;
            check(helper, FindBreaks.relic(level, "yesod_mist_lantern", plain, true).isEmpty(), "an ordinary lantern isn't the Lamp");
            check(helper, FindBreaks.relic(level, "yesod_mist_lantern", FindTesting.hash("yesod_mist_lantern", true, 81_000_000L), true).is(lamp), "the one that shows it is");
            register.lost(lamp);
        }
        helper.succeed();
    }
}
