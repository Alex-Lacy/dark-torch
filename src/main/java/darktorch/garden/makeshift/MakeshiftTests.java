package darktorch.garden.makeshift;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.life.Country;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.PlayActs;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What a body can be made of, and that each kind of feet gets where it promises to. Only on a test server: a client can't be sent these. */
final class MakeshiftTests {
    private MakeshiftTests() {}

    static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer()) return;
        add(event, "every_block_has_a_family", 20, MakeshiftTests::families);
        add(event, "wool_clears_two_blocks", 400, MakeshiftTests::wool);
        add(event, "metal_walks_the_bottom", 1200, MakeshiftTests::metal);
        add(event, "metal_cannot_step_up", 300, MakeshiftTests::step);
        add(event, "hay_floats_across", 900, MakeshiftTests::hay);
        add(event, "ice_slides_farther_on_ice", 260, MakeshiftTests::ice);
        add(event, "every_walk_arrives", 700, MakeshiftTests::arrives);
        add(event, "nothing_hurts_it", 40, MakeshiftTests::unhurt);
        add(event, "learns_the_later_moves_for_good", 40, MakeshiftTests::laterMoves);
        add(event, "an_old_save_keeps_what_it_learned", 20, MakeshiftTests::oldSave);
        add(event, "every_move_has_an_act_of_its_own", 20, MakeshiftTests::moves);
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("garden_makeshift_" + name));
        String id = "garden_makeshift_" + name;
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

    private static void check(GameTestHelper h, boolean ok, String otherwise) {
        if (!ok) throw h.assertionException(Component.literal(otherwise));
    }

    /** The yard is 18 long, 8 high and 9 wide. Its floor's top is at 3, with room under it for a pond. */
    private static void floor(GameTestHelper h, Block of) {
        for (int x = 0; x < 18; x++) for (int z = 0; z < 9; z++) for (int y = 0; y < 3; y++) h.setBlock(new BlockPos(x, y, z), of);
    }

    private static Makeshift put(GameTestHelper h, double x, double z, Block of) {
        Makeshift m = MakeshiftCommands.put(h.getLevel(), h.absoluteVec(new Vec3(x, 3, z)), -90, of.defaultBlockState(), of.defaultBlockState(), of.defaultBlockState());
        check(h, m != null, "it should have been put down");
        m.stays = true;
        return m;
    }

    private static void send(GameTestHelper h, Makeshift m, double x, double y, double z) {
        m.sent = h.absoluteVec(new Vec3(x, y, z));
    }

    private static Vec3 at(GameTestHelper h, Makeshift m) {
        return h.relativeVec(m.position());
    }

    /** Every block in the game goes through the rule. What fits has a family, and the walks tonight's bodies need have blocks to stand on. */
    private static void families(GameTestHelper h) {
        Map<Family, Integer> count = new EnumMap<>(Family.class);
        List<String> wrong = new ArrayList<>();
        for (Block b : BuiltInRegistries.BLOCK) {
            boolean fits = Family.fits(new ItemStack(b)), state = Family.fits(b.defaultBlockState());
            if (fits && !state) wrong.add(b + " fits as an item only");
            Family f = Family.of(b.defaultBlockState());
            if (f == null || f.weight < 1 || f.weight > 6) wrong.add(b + " has no family");
            if (fits) count.merge(f, 1, Integer::sum);
        }
        for (Family f : Family.values()) if (!count.containsKey(f)) wrong.add("nothing that fits is " + f);
        Map<Block, Family> sure = Map.of(Blocks.HAY_BLOCK, Family.HAY, Blocks.WOOL.white(), Family.WOOL, Blocks.GOLD_BLOCK, Family.METAL, Blocks.DEEPSLATE, Family.STONE,
                Blocks.OAK_PLANKS, Family.WOOD, Blocks.BLUE_ICE, Family.ICE, darktorch.ModBlocks.DARK_WOOL.get(), Family.DARK, Blocks.SAND, Family.LOOSE, Blocks.IRON_ORE, Family.STONE);
        sure.forEach((b, f) -> {
            if (Family.of(b.defaultBlockState()) != f || !Family.fits(new ItemStack(b))) wrong.add(b + " should fit, as " + f + ", and is " + Family.of(b.defaultBlockState()));
        });
        // From the floors, some of them logs, leaves, sand and moss that others would claim.
        Map.of("packed_ash", Family.ASH, "star_dust", Family.STAR, "black_sand", Family.NIGHT, "dew_moss", Family.MERCY, "wrathstone", Family.WRATH, "laurelwood_log", Family.LAUREL,
                "whitewash", Family.PAPER, "moon_salt", Family.DREAM, "kingdomstone", Family.KINGDOM, "star_glass", Family.GLASS).forEach((id, f) -> {
            Block b = BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id(id));
            if (Family.of(b.defaultBlockState()) != f) wrong.add(id + " should be " + f + ", and is " + Family.of(b.defaultBlockState()));
        });
        // Whatever is named for one of them can be worn, and is that one.
        for (Family f : Family.values()) if (f.ordinal() > Family.STONE.ordinal() || f == Family.GLASS) for (Holder<Block> b : BuiltInRegistries.BLOCK.getTagOrEmpty(f.tag))
            if (!Family.fits(new ItemStack(b.value())) || Family.of(b.value().defaultBlockState()) != f) wrong.add(b.value() + " is named for " + f + ", and doesn't fit it");
        for (Country c : Country.values()) for (int i = 0; i < 3; i++) if (!Family.fits(new ItemStack(c.wears(i).getBlock()))) wrong.add(c + " wears " + c.wears(i) + ", which doesn't fit");
        if (Family.fits(new ItemStack(BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id("gravesoil"))))) wrong.add("gravesoil should not fit");
        for (Block b : List.of(Blocks.CHEST, Blocks.BEDROCK, Blocks.OAK_SLAB, Blocks.TORCH, Blocks.BUDDING_AMETHYST, Blocks.SPAWNER, Blocks.AIR)) if (Family.fits(new ItemStack(b))) wrong.add(b + " should not fit");
        check(h, wrong.isEmpty(), String.join("; ", wrong.subList(0, Math.min(6, wrong.size()))));
        org.slf4j.LoggerFactory.getLogger("makeshift").info("Makeshift families: {}", count);
        h.succeed();
    }

    private static void wool(GameTestHelper h) {
        floor(h, Blocks.STONE);
        for (int x = 8; x < 18; x++) for (int z = 0; z < 9; z++) for (int y = 3; y < 5; y++) h.setBlock(new BlockPos(x, y, z), Blocks.STONE);
        Makeshift m = put(h, 4.5, 4.5, Blocks.WOOL.white());
        send(h, m, 10.5, 5, 4.5);
        h.succeedWhen(() -> check(h, at(h, m).y >= 4.99 && at(h, m).x > 8.2 && m.onGround(), "wool feet should get up two blocks, and are at " + at(h, m)));
    }

    /** Two deep, four long, and right across the yard, with stairs up the far side. */
    private static void pond(GameTestHelper h) {
        floor(h, Blocks.STONE);
        for (int x = 6; x < 10; x++) for (int z = 0; z < 9; z++) for (int y = 1; y < 3; y++) {
            boolean stair = x - 8 == y - 1;
            h.setBlock(new BlockPos(x, y, z), x == 9 && y == 1 ? Blocks.STONE.defaultBlockState() : stair ? Blocks.STONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST).setValue(StairBlock.WATERLOGGED, true) : Blocks.WATER.defaultBlockState());
        }
        for (int y = 1; y < 3; y++) for (int x = 6; x < 10; x++) {
            h.setBlock(new BlockPos(x, y, 0), Blocks.STONE);
            h.setBlock(new BlockPos(x, y, 8), Blocks.STONE);
        }
        // Nobody goes round.
        for (int x = 6; x < 10; x++) for (int y = 3; y < 6; y++) for (int z : new int[] {0, 8}) h.setBlock(new BlockPos(x, y, z), Blocks.STONE);
    }

    private static void metal(GameTestHelper h) {
        pond(h);
        Makeshift m = put(h, 4.5, 4.5, Blocks.COPPER_BLOCK.weathering().unaffected());
        send(h, m, 12.5, 3, 4.5);
        boolean[] bottom = new boolean[1];
        h.onEachTick(() -> bottom[0] |= m.isInWater() && m.onGround() && at(h, m).y < 1.01);
        h.succeedWhen(() -> {
            check(h, bottom[0], "metal feet should have walked the bottom, and are at " + at(h, m));
            check(h, at(h, m).x > 11 && at(h, m).y > 2.99, "metal feet should have walked out again, and are at " + at(h, m));
        });
    }

    private static void step(GameTestHelper h) {
        floor(h, Blocks.STONE);
        for (int z = 0; z < 9; z++) for (int x = 6; x < 18; x++) h.setBlock(new BlockPos(x, 3, z), Blocks.STONE);
        Makeshift m = put(h, 4.5, 4.5, Blocks.GOLD_BLOCK);
        send(h, m, 8.5, 4, 4.5);
        h.runAfterDelay(280, () -> {
            check(h, at(h, m).y < 3.01, "metal feet shouldn't get up a whole block, and are at " + at(h, m));
            h.succeed();
        });
    }

    private static void hay(GameTestHelper h) {
        pond(h);
        Makeshift m = put(h, 5, 4.5, Blocks.HAY_BLOCK);
        send(h, m, 11.5, 3, 4.5);
        h.onEachTick(() -> check(h, at(h, m).y > 1.9, "hay should float, and is at " + at(h, m)));
        h.succeedWhen(() -> check(h, at(h, m).x > 10.5 && at(h, m).y > 2.99, "hay should be over the pond, and is at " + at(h, m)));
    }

    private static void ice(GameTestHelper h) {
        floor(h, Blocks.STONE);
        for (int x = 0; x < 18; x++) for (int z = 5; z < 9; z++) h.setBlock(new BlockPos(x, 2, z), Blocks.PACKED_ICE);
        Makeshift rough = put(h, 2, 2.5, Blocks.BLUE_ICE), smooth = put(h, 2, 6.5, Blocks.BLUE_ICE);
        h.runAfterDelay(5, () -> {
            rough.push(0.12, 0, 0);
            smooth.push(0.12, 0, 0);
        });
        h.runAfterDelay(240, () -> {
            double a = at(h, rough).x - 2, b = at(h, smooth).x - 2;
            check(h, a > 1 && b > a * 1.3, "pushed, ice feet went " + a + " on stone and " + b + " on ice");
            h.succeed();
        });
    }

    /** Each family gets six blocks along the flat. */
    private static void arrives(GameTestHelper h) {
        floor(h, Blocks.STONE);
        List<Block> all = List.of(Blocks.HAY_BLOCK, Blocks.WOOL.white(), Blocks.COPPER_BLOCK.weathering().unaffected(), Blocks.STONE, Blocks.OAK_PLANKS, Blocks.PACKED_ICE, darktorch.ModBlocks.DARK_WOOL.get());
        List<Makeshift> bodies = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            Makeshift m = put(h, 3.5, i + 1.5, all.get(i));
            send(h, m, 9.5, 3, i + 1.5);
            bodies.add(m);
        }
        h.succeedWhen(() -> {
            for (Makeshift m : bodies) check(h, at(h, m).x > 8.6, m.family(Makeshift.FEET) + " feet are only at " + at(h, m));
        });
    }

    private static void unhurt(GameTestHelper h) {
        floor(h, Blocks.STONE);
        Makeshift m = put(h, 4.5, 4.5, Blocks.WOOL.white());
        float health = m.getHealth();
        m.hurtServer(h.getLevel(), h.getLevel().damageSources().lava(), 100);
        m.hurtServer(h.getLevel(), h.getLevel().damageSources().cramming(), 100);
        check(h, m.isAlive() && m.getHealth() == health, "nothing should hurt it");
        check(h, !m.canBeSeenAsEnemy() && !m.isPushable() && !m.getType().canSerialize(), "nothing should mind it, push it or save it with the chunk");
        m.kill(h.getLevel());
        check(h, m.isRemoved(), "an operator should be able to take it away");
        h.succeed();
    }

    /** More moves than an int has bits. */
    private static void laterMoves(GameTestHelper h) {
        floor(h, Blocks.STONE);
        Makeshift m = put(h, 4.5, 4.5, Blocks.WOOL.white());
        Move late = Move.values()[35], early = Move.values()[35 - 32], top = Move.values()[31];
        Learning.learn(m, late);
        check(h, Learning.knows(m, late) && !Learning.knows(m, early), "it should have learned number 35, and not number 3");
        check(h, m.learned() == late.bit, "what is sent about it should say so, and says " + m.learned());
        Learning.learn(m, top);
        check(h, m.learned() == (late.bit | top.bit), "the two halves should keep apart, and are " + Long.toBinaryString(m.learned()));
        Record r = Records.of(m);
        r.pats[35] = 3;
        r.watched[36] = 7;
        r.starLast = r.sits = true;
        r.grips.put(r.id, 4);
        Record back = Record.load(r.save());
        check(h, back.learned == (late.bit | top.bit) && back.pats[35] == 3 && back.watched[36] == 7, "it should have been kept, and what was is " + Long.toBinaryString(back.learned));
        check(h, back.starLast && back.sits && back.grips.equals(r.grips), "its second star, its sitting and who it holds on to should be kept");
        h.succeed();
    }

    /** What was written when there were 32 at most. */
    private static void oldSave(GameTestHelper h) {
        CompoundTag t = new Record().save();
        int[] pats = new int[32], watched = new int[32];
        pats[4] = 2;
        watched[31] = 9;
        t.putInt("learned", 1 << 13 | 5);
        t.putIntArray("pats", pats);
        t.putIntArray("watched", watched);
        Record r = Record.load(t);
        check(h, r.learned == (1 << 13 | 5) && r.pats[4] == 2 && r.watched[31] == 9, "what it knew should last, and is " + r.learned);
        check(h, r.pats.length == 64 && r.watched.length == 64, "there should be room for more");
        h.succeed();
    }

    /** Each is found by its own act, lasts for some time, and belongs to somebody's feet or mark. */
    private static void moves(GameTestHelper h) {
        Set<Move> owned = EnumSet.noneOf(Move.class);
        for (Family f : Family.values()) owned.add(Move.of(f));
        for (Mark k : Mark.values()) if (k != Mark.NONE) owned.add(Move.of(k));
        for (Move move : Move.values()) {
            check(h, Move.ofAct(move.act) == move && PlayActs.ours(move.act) && PlayActs.length(move.act) > 0, move + " should have an act of its own, and has " + move.act);
            check(h, owned.contains(move), move + " should be somebody's");
        }
        check(h, Move.WOBBLE.act == 100 && Move.PLANT.act == 122 && Move.ofAct(PlayActs.TELL) == null, "the later ones should be 100 to 122");
        h.succeed();
    }
}
