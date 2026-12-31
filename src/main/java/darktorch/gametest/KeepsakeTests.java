package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.FindBreaks;
import darktorch.abyss.FindPart;
import darktorch.abyss.FindTesting;
import darktorch.abyss.KeepsakeSeat;
import darktorch.abyss.Keepsakes;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The keepsakes (breakable-finds/spec.md section 4): what their finds give, and what each does once it's put down. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class KeepsakeTests {
    private KeepsakeTests() {}

    /** Far off, and away from the finds' own tests. */
    private static final int X = 48000, Y = 120, Z = 40000;

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        add(event, "each_find_gives_its_block", 100, KeepsakeTests::gives);
        add(event, "each_gives_itself_back_with_what_it_holds", 100, KeepsakeTests::back);
        add(event, "the_pot_takes_a_flower_and_not_a_stone", 100, KeepsakeTests::pot);
        add(event, "the_scale_tips_to_the_heavier_pan", 100, KeepsakeTests::scale);
        add(event, "the_horn_waits_seven_seconds", 200, KeepsakeTests::horn);
        add(event, "lights_go_on_and_off", 100, KeepsakeTests::lights);
        add(event, "the_throne_seats_one_and_lets_go", 100, KeepsakeTests::throne);
        add(event, "the_hourglass_globe_and_hare_move", 100, KeepsakeTests::moving);
        add(event, "daats_headstone_breaks_and_nothing_else_there", 200, KeepsakeTests::headstone);
        add(event, "a_keepsake_find_takes_its_own_blocks", 200, KeepsakeTests::takes);
        add(event, "a_flame_thaws_the_pilgrim", 600, KeepsakeTests::thaws);
        add(event, "a_fire_thaws_the_pilgrim", 600, KeepsakeTests::warmed);
        add(event, "a_pilgrim_cut_short_gives_once", 200, KeepsakeTests::cut);
    }

    private static int n;

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("keepsakes_" + n++));
        String id = "keepsakes_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean right, String wrong) {
        if (!right) throw helper.assertionException(Component.literal(wrong));
    }

    /** Puts one down at a spot inside the test, facing south, both halves if it's tall. */
    private static BlockPos place(GameTestHelper helper, Keepsakes.Keepsake k, BlockPos rel) {
        BlockPos at = helper.absolutePos(rel);
        ServerLevel level = helper.getLevel();
        level.setBlock(at.above(), Blocks.AIR.defaultBlockState(), 3);
        BlockState state = k.defaultBlockState().setValue(Keepsakes.FACING, Direction.SOUTH);
        level.setBlock(at, state, 3);
        k.setPlacedBy(level, at, state, null, new ItemStack(k));
        return at;
    }

    private static BlockHitResult hit(BlockPos at, double across) {
        // Clicked from the south, so its left is to the west.
        return new BlockHitResult(new Vec3(at.getX() + across / 16, at.getY() + 0.5, at.getZ() + 0.9), Direction.SOUTH, at, false);
    }

    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.connection.markClientLoaded();
        p.setGameMode(GameType.SURVIVAL);
        p.getAbilities().instabuild = false;
        p.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 3.5)));
        return p;
    }

    private static void done(GameTestHelper helper, ServerPlayer p) {
        p.level().getServer().getPlayerList().remove(p);
        helper.succeed();
    }

    /** Each keepsake's find, broken, gives its block, always. */
    private static void gives(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (var b : Keepsakes.all()) {
            Keepsakes.Info i = b.get().info();
            check(helper, FindBreaks.breaks(i.find()), i.find() + " should break");
            for (int k = 0; k < 5; k++) {
                List<ItemStack> got = FindBreaks.loot(helper.getLevel(), i.find(), Vec3.ZERO, null);
                if (got.size() != 1 || !got.getFirst().is(b.get().asItem())) wrong.add(i.find() + " gave " + got);
            }
        }
        check(helper, wrong.isEmpty(), String.join("; ", wrong.subList(0, Math.min(5, wrong.size()))));
        check(helper, !FindBreaks.breaks("keter_toy") && !FindBreaks.breaks("binah_cradle"), "the two waiting for AL shouldn't break yet");
        helper.succeed();
    }

    /** Broken, each gives itself, and whatever it holds; a tall one goes whole, and gives itself once. */
    private static void back(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<String> wrong = new ArrayList<>();
        for (var b : Keepsakes.all()) {
            Keepsakes.Keepsake k = b.get();
            BlockPos at = place(helper, k, new BlockPos(1, 1, 1));
            if (k.tall() && !level.getBlockState(at.above()).is(k)) wrong.add(k.id() + " has no top");
            if (level.getBlockEntity(at) instanceof Keepsakes.Held h && (k == Keepsakes.LOAF_SCALE.get() || k == Keepsakes.POTTED_HELMET.get()))
                h.items.set(0, new ItemStack(k == Keepsakes.LOAF_SCALE.get() ? Items.BREAD : Items.POPPY));
            level.destroyBlock(at, true);
            if (!level.getBlockState(at.above()).isAir() && k.tall()) wrong.add(k.id() + " left its top");
            AABB round = new AABB(at).inflate(2);
            List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, round);
            long selves = drops.stream().filter(d -> d.getItem().is(k.asItem())).mapToInt(d -> d.getItem().getCount()).sum();
            if (selves != 1) wrong.add(k.id() + " gave itself " + selves + " times" + (k.tall() ? ", its top alone would give " + Block.getDrops(k.defaultBlockState().setValue(Keepsakes.HALF, DoubleBlockHalf.UPPER), level, at.above(), null) : ""));
            if (k == Keepsakes.LOAF_SCALE.get() && drops.stream().noneMatch(d -> d.getItem().is(Items.BREAD))) wrong.add("the scale kept its loaf");
            if (k == Keepsakes.POTTED_HELMET.get() && drops.stream().noneMatch(d -> d.getItem().is(Items.POPPY))) wrong.add("the helmet kept its flower");
            drops.forEach(Entity::discard);
        }
        check(helper, wrong.isEmpty(), String.join("; ", wrong));
        helper.succeed();
    }

    private static void pot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper);
        BlockPos at = place(helper, Keepsakes.POTTED_HELMET.get(), new BlockPos(1, 1, 1));
        BlockState state = level.getBlockState(at);
        ItemStack stone = new ItemStack(Items.STONE);
        state.useItemOn(stone, level, p, InteractionHand.MAIN_HAND, hit(at, 8));
        var h = (Keepsakes.Held) level.getBlockEntity(at);
        check(helper, h.items.get(0).isEmpty() && stone.getCount() == 1, "a stone isn't a plant");
        ItemStack flowers = new ItemStack(Items.POPPY, 3);
        state.useItemOn(flowers, level, p, InteractionHand.MAIN_HAND, hit(at, 8));
        check(helper, h.items.get(0).is(Items.POPPY) && h.items.get(0).getCount() == 1 && flowers.getCount() == 2, "it takes one flower");
        state.useItemOn(new ItemStack(Items.OAK_SAPLING), level, p, InteractionHand.MAIN_HAND, hit(at, 8));
        check(helper, h.items.get(0).is(Items.POPPY), "and only one at a time");
        p.getInventory().clearContent();
        state.useWithoutItem(level, p, hit(at, 8));
        check(helper, h.items.get(0).isEmpty() && p.getInventory().countItem(Items.POPPY) == 1, "and gives it back");
        check(helper, Keepsakes.PottedHelmet.takes(new ItemStack(Items.CACTUS)) && Keepsakes.PottedHelmet.takes(new ItemStack(Items.RED_MUSHROOM)), "whatever a flower pot takes");
        done(helper, p);
    }

    private static void scale(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper);
        BlockPos at = place(helper, Keepsakes.LOAF_SCALE.get(), new BlockPos(1, 1, 1));
        BlockState state = level.getBlockState(at);
        var h = (Keepsakes.Held) level.getBlockEntity(at);
        check(helper, Keepsakes.LoafScale.tips(h) == 1, "as it was found, its loaf sinks the left pan");
        state.useItemOn(new ItemStack(Items.BREAD, 5), level, p, InteractionHand.MAIN_HAND, hit(at, 3));
        check(helper, h.items.get(0).getCount() == 5 && Keepsakes.LoafScale.tips(h) == 1, "five loaves in the left pan sink it");
        state.useItemOn(new ItemStack(Items.IRON_INGOT, 9), level, p, InteractionHand.MAIN_HAND, hit(at, 13));
        check(helper, h.items.get(1).getCount() == 9 && Keepsakes.LoafScale.tips(h) == -1, "nine ingots in the right sink that");
        state.useItemOn(new ItemStack(Items.APPLE), level, p, InteractionHand.MAIN_HAND, hit(at, 3));
        check(helper, h.items.get(0).is(Items.BREAD), "a full pan takes nothing more");
        state.useWithoutItem(level, p, hit(at, 13));
        check(helper, h.items.get(1).isEmpty() && p.getInventory().countItem(Items.IRON_INGOT) == 9 && Keepsakes.LoafScale.tips(h) == 1, "an empty hand takes back what's in that pan");
        done(helper, p);
    }

    private static void horn(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper);
        BlockPos at = place(helper, Keepsakes.RAMS_HORN.get(), new BlockPos(1, 1, 1));
        check(helper, level.getBlockState(at).useWithoutItem(level, p, hit(at, 8)).consumesAction(), "it sounds");
        check(helper, level.getBlockState(at).getValue(Keepsakes.LIT), "and is sounding");
        check(helper, level.getBlockState(at).useWithoutItem(level, p, hit(at, 8)) == InteractionResult.PASS, "not again straight away");
        check(helper, level.getBlockTicks().hasScheduledTick(at, Keepsakes.RAMS_HORN.get()), "it waits");
        helper.runAfterDelay(Keepsakes.RamsHorn.WAITS - 5, () -> check(helper, level.getBlockState(at).getValue(Keepsakes.LIT), "still waiting before seven seconds"));
        helper.runAfterDelay(Keepsakes.RamsHorn.WAITS + 2, () -> {
            check(helper, !level.getBlockState(at).getValue(Keepsakes.LIT), "and can sound again after seven");
            done(helper, p);
        });
    }

    private static void lights(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper);
        BlockPos lantern = place(helper, Keepsakes.STATUES_LANTERN.get(), new BlockPos(0, 1, 0));
        level.getBlockState(lantern.above()).useWithoutItem(level, p, hit(lantern.above(), 8));
        check(helper, level.getBlockState(lantern).getValue(Keepsakes.LIT) && level.getBlockState(lantern).getLightEmission() == 12, "the lantern lights, from its top too, to 12");
        level.getBlockState(lantern).useWithoutItem(level, p, hit(lantern, 8));
        check(helper, !level.getBlockState(lantern).getValue(Keepsakes.LIT) && level.getBlockState(lantern).getLightEmission() == 0, "and goes out");
        BlockPos stone = place(helper, Keepsakes.OWN_HEADSTONE.get(), new BlockPos(2, 1, 2));
        level.getBlockState(stone).useWithoutItem(level, p, hit(stone, 8));
        check(helper, level.getBlockState(stone).getValue(Keepsakes.LIT) && level.getBlockState(stone).getLightEmission() == 3, "the headstone's candle lights, to 3");
        level.getBlockState(stone).useWithoutItem(level, p, hit(stone, 8));
        check(helper, !level.getBlockState(stone).getValue(Keepsakes.LIT), "and goes out");
        done(helper, p);
    }

    private static void throne(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper);
        BlockPos at = place(helper, Keepsakes.SMALL_THRONE.get(), new BlockPos(1, 1, 1));
        level.getBlockState(at).useWithoutItem(level, p, hit(at, 8));
        check(helper, p.getVehicle() instanceof KeepsakeSeat, "you sit on it");
        ServerPlayer other = player(helper);
        level.getBlockState(at).useWithoutItem(level, other, hit(at, 8));
        check(helper, other.getVehicle() == null, "one at a time");
        other.level().getServer().getPlayerList().remove(other);
        Entity seat = p.getVehicle();
        p.stopRiding();
        helper.runAfterDelay(3, () -> {
            check(helper, seat.isRemoved(), "and the seat goes when you get up");
            done(helper, p);
        });
    }

    private static void moving(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper);
        BlockPos glass = place(helper, Keepsakes.HOURGLASS.get(), new BlockPos(0, 1, 0));
        var h = (Keepsakes.Held) level.getBlockEntity(glass);
        check(helper, Keepsakes.Hourglass.run(h, level.getGameTime()) == 0.5f, "never turned, half the sand has run, as it was found");
        level.getBlockState(glass).useWithoutItem(level, p, hit(glass, 8));
        long t = level.getGameTime();
        check(helper, h.flag && Keepsakes.Hourglass.run(h, t + Keepsakes.Hourglass.TURNS) == 0.5f, "turned, what had run has to run again");
        check(helper, Math.abs(Keepsakes.Hourglass.run(h, t + Keepsakes.Hourglass.TURNS + Keepsakes.Hourglass.RUNS / 4) - 0.75f) < 0.01f, "half of it in a quarter of a minute");
        check(helper, Keepsakes.Hourglass.run(h, t + Keepsakes.Hourglass.TURNS + Keepsakes.Hourglass.RUNS / 2) == 1, "and all of it in half a minute");
        BlockPos globe = place(helper, Keepsakes.HALF_GLOBE.get(), new BlockPos(2, 1, 0));
        level.getBlockState(globe.above()).useWithoutItem(level, p, hit(globe.above(), 8));
        var g = (Keepsakes.Held) level.getBlockEntity(globe);
        float a = Keepsakes.HalfGlobe.angle(g, g.at + 10), b = Keepsakes.HalfGlobe.angle(g, g.at + 20);
        check(helper, a > 0 && Keepsakes.HalfGlobe.angle(g, g.at + Keepsakes.HalfGlobe.SPINS) == Keepsakes.HalfGlobe.angle(g, g.at + Keepsakes.HalfGlobe.SPINS + 40), "it spins, and stops after three seconds");
        check(helper, b - a < a, "slowing as it goes");
        BlockPos hare = place(helper, Keepsakes.IVORY_HARE.get(), new BlockPos(2, 1, 2));
        level.getBlockState(hare).useWithoutItem(level, p, hit(hare, 8));
        check(helper, ((Keepsakes.Held) level.getBlockEntity(hare)).at == level.getGameTime(), "the hare hops");
        done(helper, p);
    }

    /** In Da'at only your own headstone is there to break: one part over its stone and candle, and nothing for the grave or the prints. */
    private static void headstone(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = new BlockPos(X, Y, Z);
        DarkTorchGameTests.awake(level, at.offset(-24, 0, -24), at.offset(24, 0, 24));
        AABB box = clear(level, at);
        // A find's id comes from its hash alone, and one id breaks only once a run: keep these clear of the other tests' starting points.
        long hash = FindTesting.hash(FindBreaks.HEADSTONE, false, 73_000_000L);
        FindTesting.build(level, at, FindBreaks.HEADSTONE, hash, true);
        List<FindPart> parts = level.getEntitiesOfClass(FindPart.class, box);
        check(helper, !parts.isEmpty(), "its stone has parts");
        AABB over = parts.getFirst().getBoundingBox();
        for (FindPart f : parts) over = over.minmax(f.getBoundingBox());
        check(helper, over.getXsize() <= 2.1 && over.getZsize() <= 2.1 && parts.size() <= 2, "and only the stone and its candle: " + parts.size() + " parts over " + over);
        String tag = FindBreaks.tagOf(hash);
        long pieces = level.getEntities((Entity) null, box, e -> e.entityTags().contains(tag) && !(e instanceof FindPart)).size();
        helper.runAfterDelay(30, () -> {
            check(helper, !parts.getFirst().isRemoved(), "and it doesn't fall from ground that isn't there");
            check(helper, FindBreaks.breaks(level, parts.getFirst(), null, true), "it breaks");
            long left = level.getEntities((Entity) null, box, e -> e.entityTags().contains(tag)).size();
            check(helper, left > 0 && left < pieces, "the grave's prints stay, " + left + " of " + pieces);
            boolean any = false;
            for (BlockPos q : BlockPos.betweenClosed(at.offset(-3, 0, -3), at.offset(3, 4, 3))) {
                String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(q).getBlock()).getPath();
                if (id.equals("doubt_bricks") || id.equals("doubt_candle")) any = true;
            }
            check(helper, !any, "its stone and candle go with it");
            check(helper, level.getEntitiesOfClass(ItemEntity.class, box).stream().anyMatch(i -> i.getItem().is(Keepsakes.OWN_HEADSTONE.get().asItem())), "and it gives your own headstone");
            clear(level, at);
            helper.succeed();
        });
    }

    /** Broken, the hourglass takes its two slabs with it. */
    private static void takes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = new BlockPos(X + 96, Y, Z);
        DarkTorchGameTests.awake(level, at.offset(-24, 0, -24), at.offset(24, 0, 24));
        AABB box = clear(level, at);
        long hash = FindTesting.hash("chokmah_hourglass", false, 83_000_000L);
        FindTesting.build(level, at, "chokmah_hourglass", hash);
        Block slab = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id("starwood_slab"));
        int slabs = count(level, at, slab);
        check(helper, slabs == 2, "it stands between two slabs, " + slabs);
        List<FindPart> parts = level.getEntitiesOfClass(FindPart.class, box);
        check(helper, !parts.isEmpty() && FindBreaks.breaks(level, parts.getFirst(), null, true), "it breaks");
        check(helper, count(level, at, slab) == 0, "and its slabs go with it");
        check(helper, level.getEntitiesOfClass(ItemEntity.class, box).stream().anyMatch(i -> i.getItem().is(Keepsakes.HOURGLASS.get().asItem())), "giving the hourglass");
        clear(level, at);
        helper.succeed();
    }

    private static List<FindPart> pilgrim(GameTestHelper helper, BlockPos at, long from) {
        ServerLevel level = helper.getLevel();
        DarkTorchGameTests.awake(level, at.offset(-24, 0, -24), at.offset(24, 0, 24));
        AABB box = clear(level, at);
        FindTesting.build(level, at, "chesed_ice_pilgrim", FindTesting.hash("chesed_ice_pilgrim", false, from));
        List<FindPart> parts = level.getEntitiesOfClass(FindPart.class, box);
        check(helper, !parts.isEmpty(), "it has parts");
        return parts;
    }

    /** Once, with a gift that's food and none of what it breaks into, and nothing of it left. */
    private static void gone(GameTestHelper helper, BlockPos at, List<FindPart> parts) {
        ServerLevel level = helper.getLevel();
        AABB box = new AABB(at).inflate(12);
        check(helper, parts.stream().allMatch(Entity::isRemoved) && level.getEntitiesOfClass(net.minecraft.world.entity.Display.class, box).isEmpty(), "it should be gone");
        List<ItemEntity> got = level.getEntitiesOfClass(ItemEntity.class, box);
        check(helper, got.size() == 1 && (got.getFirst().getItem().has(net.minecraft.core.component.DataComponents.FOOD) || got.getFirst().getItem().is(net.minecraft.world.item.Items.CAKE)), "one gift of food: " + got.stream().map(ItemEntity::getItem).toList());
    }

    /** A torch thaws it and isn't used up, a blow does nothing to it then, and it gives once. */
    private static void thaws(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = new BlockPos(X + 192, Y, Z);
        List<FindPart> parts = pilgrim(helper, at, 93_000_000L);
        ServerPlayer p = player(helper);
        p.snapTo(at.getX() + 0.5, at.getY() + 1, at.getZ() + 3.5, 180, 0);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TORCH));
        parts.getFirst().interact(p, net.minecraft.world.InteractionHand.MAIN_HAND, Vec3.ZERO);
        check(helper, p.getMainHandItem().getCount() == 1 && !darktorch.abyss.IcePilgrim.starts(level, parts.getLast()), "it should have begun, once");
        for (int k = 0; k < 6; k++) FindBreaks.hit(level, parts.getFirst(), p);
        check(helper, !parts.getFirst().isRemoved(), "a blow shouldn't stop it");
        helper.runAfterDelay(darktorch.abyss.IcePilgrim.GIVES - 10, () -> check(helper, level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(12)).isEmpty() && !parts.getFirst().isRemoved(), "it's still dancing"));
        helper.runAfterDelay(darktorch.abyss.IcePilgrim.GONE + 10, () -> {
            // It throws the gift to whoever's nearest, who may have it already.
            check(helper, parts.stream().allMatch(Entity::isRemoved), "it should be gone");
            int got = level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(12)).size() + (int) p.getInventory().getNonEquipmentItems().stream().filter(s -> !s.isEmpty() && !s.is(net.minecraft.world.item.Items.TORCH)).count();
            check(helper, got == 1, "one gift, not " + got);
            clear(level, at);
            done(helper, p);
        });
    }

    /** A fire near it does the same, with somebody there to see. */
    private static void warmed(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = new BlockPos(X + 288, Y, Z);
        List<FindPart> parts = pilgrim(helper, at, 103_000_000L);
        level.setBlockAndUpdate(at.offset(0, 1, 2), Blocks.CAMPFIRE.defaultBlockState());
        ServerPlayer p = player(helper);
        p.snapTo(at.getX() + 0.5, at.getY() + 1, at.getZ() + 7.5, 0, 0);
        helper.succeedWhen(() -> {
            gone(helper, at, parts);
            level.getServer().getPlayerList().remove(p);
            clear(level, at);
        });
    }

    /** Its ground dug away partway: it still gives, and only once. */
    private static void cut(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = new BlockPos(X + 384, Y, Z);
        List<FindPart> parts = pilgrim(helper, at, 113_000_000L);
        helper.runAfterDelay(30, () -> {
            check(helper, darktorch.abyss.IcePilgrim.starts(level, parts.getFirst()), "it should begin");
            helper.runAfterDelay(40, () -> {
                for (BlockPos q : BlockPos.betweenClosed(at.offset(-3, 0, -3), at.offset(3, 3, 3))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
                helper.runAfterDelay(20, () -> {
                    gone(helper, at, parts);
                    clear(level, at);
                    helper.succeed();
                });
            });
        });
    }

    private static int count(ServerLevel level, BlockPos at, Block of) {
        int n = 0;
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-4, 0, -4), at.offset(4, 6, 4))) if (level.getBlockState(q).is(of)) n++;
        return n;
    }

    private static AABB clear(ServerLevel level, BlockPos at) {
        AABB box = new AABB(at.getX() - 20, at.getY() - 10, at.getZ() - 20, at.getX() + 21, at.getY() + 26, at.getZ() + 21);
        for (Entity e : level.getEntities((Entity) null, box, e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-20, -10, -20), at.offset(20, 25, 20))) {
            BlockState want = p.getY() <= at.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState();
            if (level.getBlockState(p) != want) level.setBlock(p, want, 2 | 16);
        }
        return box;
    }
}
