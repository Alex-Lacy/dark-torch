package darktorch.garden.makeshift.life;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/** That a makeshift is put together, taken apart and picked up without a block too many or too few, and that there is only ever one of it. Only on a test server. */
public final class LifeTests {
    private LifeTests() {}

    public static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer()) return;
        add(event, "one_two_three", 100, LifeTests::oneTwoThree);
        add(event, "swap_hands_the_old_block_back", 60, LifeTests::swaps);
        add(event, "a_block_with_data_is_refused", 40, LifeTests::refuses);
        add(event, "takes_only_what_could_be_broken", 40, LifeTests::mayNot);
        add(event, "one_record_one_body", 60, LifeTests::oneBody);
        add(event, "picked_up_when_it_asks", 100, LifeTests::pickedUp);
        add(event, "records_last", 40, LifeTests::lasts);
        add(event, "no_offering", 40, LifeTests::noOffering);
        add(event, "first_morning", 200, LifeTests::morning);
        add(event, "sleeps_when_its_owner_does", 200, LifeTests::sleeps);
        LivingTests.register(event);
    }

    public static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        String id = "garden_makeshift_" + name;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id(id));
        event.registerTest(DarkTorchMod.id(id), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("garden_makeshift_yard"), ticks, 0, true, Rotation.NONE, false, 1, 1, true, 8), id, body));
    }

    private static final class Instance extends GameTestInstance {
        static final MapCodec<Instance> CODEC = MapCodec.unit(() -> {
            throw new UnsupportedOperationException("The makeshifts' game tests are registered in code");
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
            return Component.literal(name);
        }
    }

    public static void check(GameTestHelper h, boolean ok, String otherwise) {
        if (!ok) throw h.assertionException(Component.literal(otherwise));
    }

    public static final Block WOOL = Blocks.WOOL.white(), COPPER = Blocks.COPPER_BLOCK.weathering().unaffected();

    /** The top of the floor is at 3. */
    public static void floor(GameTestHelper h) {
        floor(h, Blocks.STONE);
    }

    public static void floor(GameTestHelper h, Block of) {
        for (int x = 0; x < 18; x++) for (int z = 0; z < 9; z++) for (int y = 0; y < 3; y++) h.setBlock(new BlockPos(x, y, z), of);
    }

    @SuppressWarnings("removal")
    public static ServerPlayer player(GameTestHelper h, double x, double z) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        Vec3 at = h.absoluteVec(new Vec3(x, 3, z));
        p.snapTo(at.x, at.y, at.z, 0, 0);
        p.getInventory().clearContent();
        // What a player really has to give up.
        p.getAbilities().instabuild = false;
        return p;
    }

    public static void done(GameTestHelper h, ServerPlayer p) {
        for (Makeshift m : Bodies.all()) if (p.getUUID().equals(m.owner)) m.discard();
        h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    /** One in a player's hand. */
    public static Record held(GameTestHelper h, ServerPlayer p) {
        Record r = new Record();
        r.owner = p.getUUID();
        r.state = Record.POCKETED;
        r.serial = 4;
        r.settled = true;
        Records.add(h.getLevel().getServer(), r);
        p.setItemInHand(InteractionHand.MAIN_HAND, SomebodyItem.of(r));
        return r;
    }

    public static void use(GameTestHelper h, ServerPlayer p, BlockPos on) {
        BlockPos at = h.absolutePos(on);
        ItemStack s = p.getMainHandItem();
        s.useOn(new UseOnContext(h.getLevel(), p, InteractionHand.MAIN_HAND, s, new BlockHitResult(Vec3.atCenterOf(at).add(0, 0.5, 0), Direction.UP, at, false)));
    }

    public static Makeshift standing(GameTestHelper h, ServerPlayer p, double x, double z, Block feet, Block belly, Block head) {
        Record r = new Record();
        r.owner = p.getUUID();
        r.settled = true;
        r.wear(0, feet.defaultBlockState());
        r.wear(1, belly.defaultBlockState());
        r.wear(2, head.defaultBlockState());
        Vec3 at = h.absoluteVec(new Vec3(x, 3, z));
        r.home = GlobalPos.of(h.getLevel().dimension(), BlockPos.containing(at));
        Records.add(h.getLevel().getServer(), r);
        Makeshift m = Bodies.make(h.getLevel(), r, at, 0);
        check(h, m != null, "it should have a body");
        m.stays = true;
        return m;
    }

    public static int bodies(GameTestHelper h, Record r) {
        int n = 0;
        for (var e : h.getLevel().getAllEntities()) if (e instanceof Makeshift m && !m.isRemoved() && r.id.equals(m.record)) n++;
        return n;
    }

    public static int count(ServerPlayer p, Block b) {
        return p.getInventory().countItem(b.asItem());
    }

    private static void oneTwoThree(GameTestHelper h) {
        // On ground that is no body, so that only what is stacked on it is taken.
        floor(h, Blocks.BEDROCK);
        ServerPlayer p = player(h, 8.5, 1.5);
        Record[] all = new Record[4];
        for (int n = 0; n <= 3; n++) {
            int x = 2 + n * 4;
            Block[] up = {COPPER, Blocks.OAK_PLANKS, WOOL};
            for (int i = 0; i < n; i++) h.setBlock(new BlockPos(x, 3 + i, 5), up[3 - n + i]);
            all[n] = held(h, p);
            use(h, p, new BlockPos(x, 2 + n, 5));
            check(h, p.getMainHandItem().isEmpty(), "put down on " + n + ", it should have left the hand");
            check(h, all[n].size() == n, "on a stack of " + n + " it should wear " + n + ", and wears " + all[n].size());
            for (int i = 0; i < n; i++) h.assertBlockPresent(Blocks.AIR, new BlockPos(x, 3 + i, 5));
            h.assertBlockPresent(Blocks.BEDROCK, new BlockPos(x, 2, 5));
            check(h, bodies(h, all[n]) == 1, "it should have one body");
        }
        check(h, all[0].state == Record.BARE && all[1].blocks[Makeshift.HEAD].is(WOOL) && all[1].blocks[Makeshift.BELLY] == null, "the top block should be its head");
        check(h, all[3].blocks[Makeshift.FEET].is(COPPER) && Bodies.body(all[3].id).act() == LifeActs.WAKE, "three should wake");
        h.runAfterDelay(70, () -> {
            check(h, Bodies.body(all[0].id).act() == LifeActs.BARE, "none should only blink");
            check(h, Bodies.body(all[1].id).act() == LifeActs.WRIGGLE, "one should wriggle");
            check(h, Bodies.body(all[2].id).act() == LifeActs.FLOP, "two should flop");
            // And one more under the two.
            Makeshift two = Bodies.body(all[2].id);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(COPPER));
            new Hands().use(two, p, InteractionHand.MAIN_HAND, Makeshift.HEAD);
            check(h, all[2].size() == 3 && two.block(Makeshift.FEET).is(COPPER) && two.act() == LifeActs.GET_UP && p.getMainHandItem().isEmpty(), "a third should go under the two and get it up");
            done(h, p);
        });
    }

    private static void swaps(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 4.5, 2.5), other = player(h, 6.5, 2.5);
        Makeshift m = standing(h, p, 4.5, 4.5, WOOL, WOOL, WOOL);
        other.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(COPPER));
        new Hands().use(m, other, InteractionHand.MAIN_HAND, Makeshift.FEET);
        check(h, m.block(Makeshift.FEET).is(WOOL) && other.getMainHandItem().getCount() == 1, "nobody else should be able to swap it");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(COPPER, 2));
        new Hands().use(m, p, InteractionHand.MAIN_HAND, Makeshift.FEET);
        check(h, m.family(Makeshift.FEET) == Family.METAL && Records.of(m).blocks[0].is(COPPER), "its feet should be metal now");
        check(h, count(p, WOOL) == 1 && count(p, COPPER) == 1, "one wool back for one copper, and there are " + count(p, WOOL) + " and " + count(p, COPPER));
        // The first swap makes a wild one theirs.
        Makeshift wild = standing(h, p, 9.5, 4.5, WOOL, WOOL, WOOL);
        Records.of(wild).owner = wild.owner = null;
        Records.of(wild).meant = p.getUUID();
        new Hands().use(wild, p, InteractionHand.MAIN_HAND, Makeshift.HEAD);
        check(h, p.getUUID().equals(wild.owner) && p.getUUID().equals(Records.of(wild).owner), "the first swap should make it theirs");
        h.getLevel().getServer().getPlayerList().remove(other);
        done(h, p);
    }

    private static void refuses(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 4.5, 2.5);
        Makeshift m = standing(h, p, 4.5, 4.5, WOOL, WOOL, WOOL);
        ItemStack named = new ItemStack(Blocks.STONE), box = new ItemStack(Blocks.CHEST);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("a stone"));
        for (ItemStack s : new ItemStack[] {named, box, new ItemStack(Blocks.BARREL), new ItemStack(Blocks.OAK_SLAB)}) {
            p.setItemInHand(InteractionHand.MAIN_HAND, s);
            boolean took = new Hands().use(m, p, InteractionHand.MAIN_HAND, Makeshift.BELLY).consumesAction();
            check(h, !took && s.getCount() == 1 && m.block(Makeshift.BELLY).is(WOOL), s + " should have been refused");
        }
        done(h, p);
    }

    private static void mayNot(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 4.5, 2.5);
        for (int i = 0; i < 3; i++) h.setBlock(new BlockPos(4, 3 + i, 5), WOOL);
        Record r = held(h, p);
        p.getAbilities().mayBuild = false;
        use(h, p, new BlockPos(4, 5, 5));
        check(h, !p.getMainHandItem().isEmpty() && r.state == Record.POCKETED && bodies(h, r) == 0, "the dots should have stayed in the hand");
        for (int i = 0; i < 3; i++) h.assertBlockPresent(WOOL, new BlockPos(4, 3 + i, 5));
        p.getAbilities().mayBuild = true;
        // One of the three isn't theirs to break: none is taken, and the dots shake in the hand, which is drawn from how long they have to wait.
        BlockPos kept = h.absolutePos(new BlockPos(4, 3, 5));
        Consumer<BreakBlockEvent> guards = e -> {
            if (e.getPos().equals(kept)) e.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(BreakBlockEvent.class, guards);
        try {
            use(h, p, new BlockPos(4, 5, 5));
        } finally {
            NeoForge.EVENT_BUS.unregister(guards);
        }
        check(h, !p.getMainHandItem().isEmpty() && r.state == Record.POCKETED && bodies(h, r) == 0, "the dots should have stayed in the hand again");
        for (int i = 0; i < 3; i++) h.assertBlockPresent(WOOL, new BlockPos(4, 3 + i, 5));
        check(h, p.getCooldowns().isOnCooldown(p.getMainHandItem()), "the dots should be shaking in the hand");
        // Bedrock is never a body, so the dots only sit on it.
        h.setBlock(new BlockPos(8, 3, 5), Blocks.BEDROCK);
        use(h, p, new BlockPos(8, 3, 5));
        h.assertBlockPresent(Blocks.BEDROCK, new BlockPos(8, 3, 5));
        check(h, r.state == Record.BARE && r.size() == 0, "on bedrock the dots should sit bare");
        done(h, p);
    }

    private static void oneBody(GameTestHelper h) {
        floor(h, Blocks.BEDROCK);
        ServerPlayer p = player(h, 4.5, 2.5);
        Makeshift m = standing(h, p, 4.5, 4.5, COPPER, Blocks.OAK_PLANKS, WOOL);
        Record r = Records.of(m);
        Hands.pocket(m, p);
        Hands.pocket(m, p);
        check(h, bodies(h, r) == 0 && r.state == Record.POCKETED, "picked up, it should have no body");
        check(h, count(p, COPPER) == 1 && count(p, Blocks.OAK_PLANKS) == 1 && count(p, WOOL) == 1 && r.size() == 0, "its three blocks should be in the pack, once");
        // Put down from the item, and then again from a copy.
        int slot = -1;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).is(Life.ITEM.get())) slot = i;
        check(h, slot >= 0 && SomebodyItem.carries(p, r), "its item should be in the pack");
        ItemStack item = p.getInventory().removeItemNoUpdate(slot), copy = item.copy();
        p.setItemInHand(InteractionHand.MAIN_HAND, item);
        use(h, p, new BlockPos(8, 2, 5));
        p.setItemInHand(InteractionHand.MAIN_HAND, copy.copy());
        use(h, p, new BlockPos(11, 2, 5));
        check(h, bodies(h, r) == 1 && !p.getMainHandItem().isEmpty(), "a copy should do nothing, and there are " + bodies(h, r));
        // Gone, whatever took it: it is made again at home, once.
        Bodies.body(r.id).discard();
        check(h, bodies(h, r) == 0, "its body should be gone");
        Bodies.keep(h.getLevel().getServer());
        Bodies.keep(h.getLevel().getServer());
        check(h, bodies(h, r) == 1, "it should have been made again, once, and there are " + bodies(h, r));
        // Picked up, and the item lost: the dots come home, and the old item and the copy are both empty.
        p.getInventory().clearContent();
        Hands.pocket(Bodies.body(r.id), p);
        ItemStack lost = SomebodyItem.of(r);
        int serial = r.serial;
        for (int i = 0; i <= Bodies.PATIENCE; i++) Bodies.keep(h.getLevel().getServer());
        check(h, r.state == Record.POCKETED && bodies(h, r) == 0, "with its item in the pack it should stay there");
        p.getInventory().clearContent();
        for (int i = 0; i <= Bodies.PATIENCE; i++) Bodies.keep(h.getLevel().getServer());
        check(h, r.state == Record.BARE && r.serial > serial && bodies(h, r) == 1, "without it the dots should have come home");
        for (ItemStack old : new ItemStack[] {lost, copy}) {
            p.setItemInHand(InteractionHand.MAIN_HAND, old);
            use(h, p, new BlockPos(13, 2, 5));
        }
        check(h, bodies(h, r) == 1, "an old item should do nothing");
        done(h, p);
    }

    private static void pickedUp(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 4.5, 2.7);
        Makeshift m = standing(h, p, 4.5, 4.5, WOOL, WOOL, WOOL);
        Record r = Records.of(m);
        p.setShiftKeyDown(true);
        p.setYRot(0);
        p.setYHeadRot(0);
        p.setXRot(25);
        h.runAfterDelay(5, () -> {
            check(h, m.act() == LifeActs.ASK, "it should have its mitts up, and is doing " + m.act());
            new Hands().use(m, p, InteractionHand.MAIN_HAND, Makeshift.BELLY);
            check(h, m.act() == LifeActs.GO_IN, "it should be on its way in");
        });
        h.runAfterDelay(40, () -> {
            check(h, m.isRemoved() && r.state == Record.POCKETED && SomebodyItem.carries(p, r) && count(p, WOOL) == 3, "it and its three blocks should be in the pack");
            done(h, p);
        });
    }

    /** What a restart does: all of it written down and read again. */
    private static void lasts(GameTestHelper h) {
        ServerPlayer p = player(h, 4.5, 2.5);
        Record r = held(h, p), friend = held(h, p);
        r.wear(0, COPPER.defaultBlockState());
        r.wear(2, Blocks.OAK_LOG.defaultBlockState());
        r.dots = 7;
        r.habit = 3;
        r.learned = 5;
        r.pats[4] = 2;
        r.watched[6] = 9;
        r.mark = 2;
        r.home = GlobalPos.of(Level.OVERWORLD, new BlockPos(1, 2, 3));
        r.friends.put(friend.id, 6);
        r.headsWon = 11;
        r.headsLost = 12;
        r.longestRally = 13;
        r.tallestStack = 6;
        r.star = true;
        r.marksWorn = 6;
        r.name = "Lintel";
        r.from = 4;
        var finds = Records.finds(h.getLevel(), p.getUUID());
        finds.met = 17;
        finds.crews = 3;
        finds.stamps = 5;
        finds.tallestStack = 6;
        Record stray = Records.add(h.getLevel().getServer(), new Record());
        var ops = h.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
        var written = Records.Book.CODEC.encodeStart(ops, Records.book(h.getLevel().getServer())).getOrThrow();
        var book = Records.Book.CODEC.parse(ops, written).getOrThrow();
        Record back = book.everybody().stream().filter(b -> b.id.equals(r.id)).findFirst().orElse(null);
        check(h, back != null && book.everybody().stream().noneMatch(b -> b.id.equals(stray.id)), "it should have been kept, and one that is nobody's shouldn't");
        check(h, back.owner.equals(r.owner) && back.serial == 4 && back.dots == 7 && back.habit == 3 && back.learned == 5 && back.pats[4] == 2 && back.watched[6] == 9 && back.mark == 2, "who it is should last");
        check(h, back.blocks[0].is(COPPER) && back.blocks[1] == null && back.blocks[2].is(Blocks.OAK_LOG) && back.home.equals(r.home) && back.state == Record.POCKETED, "its body and its home should last");
        check(h, friend.id.equals(back.bestFriend()) && back.headsWon == 11 && back.headsLost == 12 && back.longestRally == 13 && back.tallestStack == 6 && back.star, "its games should last");
        check(h, java.util.Arrays.equals(back.worn, r.worn) && back.marksWorn == 6 && "Lintel".equals(back.name) && back.from == 4 && back.settled && back.woken, "what it has worn and its name should last");
        check(h, Records.Book.CODEC.encodeStart(ops, book).getOrThrow().toString().contains("tallest_stack:6"), "what its owner has found should last");
        done(h, p);
    }

    private static void noOffering(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 4.5, 2.5);
        Makeshift m = standing(h, p, 4.5, 4.5, WOOL, WOOL, WOOL);
        try {
            var kind = darktorch.relic.Captives.class.getDeclaredMethod("kind", LivingEntity.class);
            kind.setAccessible(true);
            check(h, kind.invoke(null, m) == null, "the Altar should have no use for a makeshift");
        } catch (ReflectiveOperationException e) {
            throw h.assertionException(Component.literal("the Altar couldn't be asked: " + e));
        }
        for (Item i : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
            String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i).getPath();
            check(h, !id.startsWith("garden_makeshift") || !id.contains("ram"), id + " would be taken for an offering");
        }
        done(h, p);
    }

    private static void morning(GameTestHelper h) {
        floor(h);
        for (Country c : Country.values()) for (int i = 0; i < 3; i++) check(h, Family.fits(c.wears(i)) && Family.fits(new ItemStack(c.wears(i).getBlock())) && Family.of(c.wears(i)) != Family.METAL, c + " should wear what fits");
        ServerPlayer p = player(h, 8.5, 4.5);
        NeoForge.EVENT_BUS.post(new PlayerWakeUpEvent(p, false, true));
        check(h, Arrivals.from(p, Country.HOME) == null, "nobody should come to someone who only lay down");
        NeoForge.EVENT_BUS.post(new PlayerWakeUpEvent(p, false, false));
        Record r = Arrivals.from(p, Country.HOME);
        check(h, r != null && !r.woken && r.owner == null && r.size() == 3 && bodies(h, r) == 1, "a wild one should be standing there asleep");
        Makeshift m = Bodies.body(r.id);
        double far = m.position().distanceTo(p.position());
        check(h, far > 3 && far < 4.8 && m.act() == LifeActs.STACK, "it should be near the bed and shut-eyed, and is " + far + " away");
        Vec3 where = m.position();
        h.runAfterDelay(30, () -> {
            check(h, !r.woken && m.position().distanceTo(where) < 0.1, "it should stand and wait");
            Vec3 near = p.position().lerp(m.position(), 0.5);
            p.snapTo(near.x, near.y, near.z, 0, 0);
        });
        h.runAfterDelay(45, () -> {
            check(h, r.woken && m.act() == LifeActs.WAKE, "it should be waking, and is doing " + m.act());
            check(h, (Records.finds(h.getLevel(), p.getUUID()).met & 1) == 1, "they should have met");
        });
        boolean[] fell = new boolean[1];
        h.onEachTick(() -> fell[0] |= m.act() == LifeActs.TRIP);
        h.runAfterDelay(190, () -> {
            check(h, fell[0], "it should have toddled over and fallen on its face");
            m.discard();
            Records.forget(h.getLevel().getServer(), r);
            done(h, p);
        });
    }

    private static void sleeps(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 4.5, 2.5);
        Makeshift m = standing(h, p, 6.5, 4.5, WOOL, WOOL, WOOL);
        p.setPose(net.minecraft.world.entity.Pose.SLEEPING);
        p.setSleepingPos(p.blockPosition());
        h.runAfterDelay(60, () -> {
            check(h, m.act() == LifeActs.SLEEP, "it should be asleep, and is doing " + m.act());
            new Hands().use(m, p, InteractionHand.MAIN_HAND, Makeshift.HEAD);
            check(h, m.act() == LifeActs.ROUSE, "a pat should wake it");
        });
        h.runAfterDelay(120, () -> {
            check(h, m.act() != LifeActs.SLEEP && m.act() != LifeActs.ROUSE, "it should be up, and is doing " + m.act());
            p.clearSleepingPos();
            done(h, p);
        });
    }
}
