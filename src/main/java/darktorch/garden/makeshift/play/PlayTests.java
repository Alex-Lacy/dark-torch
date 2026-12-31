package darktorch.garden.makeshift.play;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.abyss.AbyssBlocks;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.MakeshiftGarden;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.life.Living;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** That knocks carry as the bellies and the ground say, that marks want what they should, that what is learned stays, and that none of it touches the world. */
public final class PlayTests {
    private PlayTests() {}

    public static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer()) return;
        add(event, "the_yard_changes_the_same_knock", 160, PlayTests::yard);
        add(event, "bellies_answer_a_chain", 160, PlayTests::chain);
        add(event, "a_knock_moves_no_mob", 100, PlayTests::noMob);
        add(event, "a_pat_is_answered", 40, PlayTests::pat);
        add(event, "a_fall_is_answered", 80, PlayTests::fall);
        add(event, "stamps_are_carved_and_pressed", 60, PlayTests::stamps);
        add(event, "fist_headbutts_the_nearest", 300, PlayTests::fist);
        add(event, "bells_sing_together", 200, PlayTests::bells);
        add(event, "dark_finds_the_dark_and_eye_finds_it", 900, PlayTests::hideAndSeek);
        add(event, "two_eyes_stare_until_one_blinks", 500, PlayTests::stare);
        add(event, "eye_never_looks_through_a_block", 500, PlayTests::eye);
        add(event, "echo_is_two_seconds_late", 200, PlayTests::echo);
        add(event, "drunk_light_grows_stilts", 200, PlayTests::stilts);
        add(event, "stilts_cross_a_gap_and_a_fence", 500, PlayTests::crosses);
        add(event, "what_wool_learned_copper_still_does", 260, PlayTests::learns);
        add(event, "a_best_friend_learns_by_watching", 600, PlayTests::watches);
        add(event, "gilt_stands_still_in_the_dark", 160, PlayTests::gilt);
        add(event, "presses_no_plate_and_wakes_no_sculk", 200, PlayTests::redstone);
        add(event, "a_zombie_does_not_mind_it", 160, PlayTests::zombie);
        add(event, "a_crowd_does_not_cram", 100, PlayTests::crowd);
        add(event, "a_shining_block_worn_gives_no_light", 60, PlayTests::light);
        PlayMoreTests.addAll(event);
        HoldTests.addAll(event);
    }

    public static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        String id = "garden_makeshift_play_" + name;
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

    // ---- Setting out the yard, which is 18 long, 8 high and 9 wide, with its floor's top at 3 ----

    public static final Block WOOL = Blocks.WOOL.white(), COPPER = Blocks.COPPER_BLOCK.weathering().unaffected(), STONE = Blocks.STONE, HAY = Blocks.HAY_BLOCK, WOOD = Blocks.OAK_PLANKS, ICE = Blocks.PACKED_ICE;

    public static Block dark() {
        return ModBlocks.DARK_WOOL.get();
    }

    public static void check(GameTestHelper h, boolean ok, String otherwise) {
        if (!ok) throw h.assertionException(Component.literal(otherwise));
    }

    /** A floor with a wall round it, so that nothing slides out into another test. */
    public static void yard(GameTestHelper h, Block floor) {
        for (int x = 0; x < 18; x++) for (int z = 0; z < 9; z++) {
            for (int y = 0; y < 3; y++) h.setBlock(new BlockPos(x, y, z), y == 2 ? floor : Blocks.STONE);
            boolean edge = x == 0 || x == 17 || z == 0 || z == 8;
            for (int y = 3; y < 6; y++) h.setBlock(new BlockPos(x, y, z), edge ? Blocks.GLASS : Blocks.AIR);
        }
    }

    /** Zombies burn by day. */
    public static void roof(GameTestHelper h) {
        for (int x = 0; x < 18; x++) for (int z = 0; z < 9; z++) h.setBlock(new BlockPos(x, 7, z), Blocks.STONE);
    }

    public static Makeshift put(GameTestHelper h, double x, double y, double z, Block feet, Block belly, Block head) {
        Makeshift m = MakeshiftGarden.MAKESHIFT.get().create(h.getLevel(), EntitySpawnReason.COMMAND);
        Vec3 at = h.absoluteVec(new Vec3(x, y, z));
        m.snapTo(at.x, at.y, at.z, -90, 0);
        m.yBodyRot = m.yHeadRot = -90;
        m.wear(Makeshift.FEET, feet.defaultBlockState());
        m.wear(Makeshift.BELLY, belly.defaultBlockState());
        m.wear(Makeshift.HEAD, head.defaultBlockState());
        // Stands on one foot now and then, which moves nothing.
        m.born(0, Habits.STANDS_ON_ONE);
        m.stays = true;
        check(h, h.getLevel().addFreshEntity(m), "it should have been put down");
        return m;
    }

    public static Makeshift put(GameTestHelper h, double x, double z, Block of) {
        return put(h, x, 3, z, of, of, of);
    }

    /** Makes them somebody's, who isn't here, and keeps them from sleeping for it. */
    public static void owned(Makeshift... all) {
        java.util.UUID who = java.util.UUID.randomUUID();
        for (Makeshift m : all) {
            Records.of(m).owner = m.owner = who;
            Living.of(m).awakeUntil = Long.MAX_VALUE;
        }
    }

    public static Vec3 at(GameTestHelper h, Makeshift m) {
        return h.relativeVec(m.position());
    }

    /** The way from low x to high, in the world. */
    public static Vec3 along(GameTestHelper h) {
        return h.absoluteVec(new Vec3(1, 0, 0)).subtract(h.absoluteVec(Vec3.ZERO));
    }

    public static Player player(GameTestHelper h, double x, double z, GameType as) {
        Player p = h.makeMockPlayer(as);
        Vec3 at = h.absoluteVec(new Vec3(x, 3, z));
        p.snapTo(at.x, at.y, at.z);
        return p;
    }

    // ---- Knocks ----

    /** The same six and the same knock, one after another in the same place. */
    private static void yard(GameTestHelper h) {
        List<List<Vec3>> ends = new ArrayList<>();
        yardOn(h, 0, ends);
        for (int i = 1; i < 3; i++) {
            int which = i;
            h.runAfterDelay(50 * i, () -> yardOn(h, which, ends));
        }
        h.runAfterDelay(155, () -> {
            org.slf4j.LoggerFactory.getLogger("makeshift").info("The same knock on grass, on ice and down a slope ended at {}", ends);
            for (int a = 0; a < 3; a++) for (int b = a + 1; b < 3; b++) {
                double apart = 0;
                for (int i = 0; i < 6; i++) apart = Math.max(apart, ends.get(a).get(i).subtract(ends.get(b).get(i)).horizontalDistance());
                check(h, apart > 0.7, "grounds " + a + " and " + b + " left the six in the same places, within " + apart);
            }
            h.succeed();
        });
    }

    private static void yardOn(GameTestHelper h, int which, List<List<Vec3>> ends) {
        yard(h, which == 1 ? Blocks.PACKED_ICE : Blocks.GRASS_BLOCK);
        if (which == 2) {
            // Three steps down, the way the knock goes.
            for (int z = 1; z < 8; z++) for (int x = 1; x < 12; x++) {
                int high = x < 5 ? 5 : x < 7 ? 4 : 3;
                for (int up = 3; up < high; up++) h.setBlock(new BlockPos(x, up, z), Blocks.GRASS_BLOCK);
                if (x == 5 || x == 7) h.setBlock(new BlockPos(x, high, z), Blocks.STONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST));
            }
        }
        List<Makeshift> six = new ArrayList<>();
        Block[] of = {ICE, WOOD, HAY, WOOD, STONE, HAY};
        double[][] stand = {{2.5, 4.5}, {3.8, 4.6}, {6.4, 4.4}, {8.2, 4.7}, {10, 4.5}, {11, 5.3}};
        for (int i = 0; i < 6; i++) six.add(put(h, stand[i][0], which != 2 || stand[i][0] > 7 ? 3 : stand[i][0] > 5 ? 4 : 5, stand[i][1], WOOD, of[i], WOOD));
        h.runAfterDelay(4, () -> Knocked.knock(six.getFirst(), along(h), 10, null));
        h.runAfterDelay(48, () -> {
            ends.add(six.stream().map(m -> at(h, m)).toList());
            six.forEach(Makeshift::discard);
        });
    }

    /** One lane for each belly, each hit by the same headbutt from the same makeshift, with another behind it. */
    private static void chain(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Block[] bellies = {WOOL, COPPER, STONE, ICE, dark()};
        // Stone's blocks go wide.
        double[] lanes = {3.3, 4.6, 1.4, 5.9, 7.2};
        List<Makeshift> hitters = new ArrayList<>(), hit = new ArrayList<>(), behind = new ArrayList<>();
        for (int i = 0; i < bellies.length; i++) {
            double z = lanes[i];
            hitters.add(put(h, 5, z, WOOD));
            hit.add(put(h, 5.8, 3, z, WOOD, bellies[i], WOOD));
            behind.add(put(h, 7, z, WOOD));
        }
        owned(hitters.get(0), hit.get(0));
        boolean[] answered = new boolean[bellies.length];
        h.runAfterDelay(4, () -> {
            for (int i = 0; i < bellies.length; i++) Knocked.knock(hit.get(i), along(h), 7, hitters.get(i));
        });
        h.onEachTick(() -> {
            for (int i = 0; i < answered.length; i++) answered[i] |= behind.get(i).act() == PlayActs.KNOCKED || behind.get(i).act() == PlayActs.KNOCKED_ON;
        });
        h.runAfterDelay(70, () -> {
            check(h, at(h, hitters.get(0)).x < 4.3 && Math.abs(at(h, hit.get(0)).x - 5.8) < 0.1, "wool should throw the knock back: " + at(h, hitters.get(0)) + " hit " + at(h, hit.get(0)));
            check(h, Math.abs(at(h, hit.get(1)).x - 5.8) < 0.1 && at(h, hitters.get(1)).x < 4.95 && at(h, hitters.get(1)).x > at(h, hitters.get(0)).x, "metal should stop it dead, and the hitter bounce a little: " + at(h, hit.get(1)) + " by " + at(h, hitters.get(1)));
            check(h, Math.abs(at(h, hit.get(2)).x - 5.8) < 0.1 && at(h, behind.get(2)).x > 7.05, "stone should split it and pass some on: " + at(h, behind.get(2)));
            check(h, at(h, hit.get(3)).x > 6.2 && at(h, behind.get(3)).x > 7.2, "ice should carry it on: " + at(h, hit.get(3)) + " into " + at(h, behind.get(3)));
            check(h, Math.abs(at(h, hit.get(4)).x - 5.8) < 0.1 && at(h, behind.get(4)).x > 7.2, "dark should let it through: " + at(h, behind.get(4)));
            check(h, !answered[0] && !answered[1] && answered[2] && answered[3] && answered[4], "only stone, ice and dark should pass it on: " + java.util.Arrays.toString(answered));
            // Each time it is passed on it's less.
            check(h, at(h, behind.get(4)).x - 7 > at(h, behind.get(2)).x - 7, "a third of it should go less far than the whole");
            check(h, Records.of(hitters.get(0)).friends.containsKey(Records.of(hit.get(0)).id), "a knock is something shared");
            h.succeed();
        });
    }

    private static void noMob(GameTestHelper h) {
        yard(h, Blocks.PACKED_ICE);
        roof(h);
        Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new Vec3(8.5, 3, 4.5));
        z.setSilent(true);
        // The roof's shade can come a moment after it does.
        z.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        Makeshift m = put(h, 6.5, 4.5, ICE);
        Vec3[] stood = new Vec3[1];
        h.runAfterDelay(10, () -> {
            stood[0] = z.position();
            Knocked.knock(m, along(h), 10, null);
        });
        h.runAfterDelay(80, () -> {
            check(h, z.position().distanceTo(stood[0]) < 0.02 && z.getHealth() == z.getMaxHealth(), "a zombie shouldn't be moved or hurt, and it went " + z.position().subtract(stood[0]) + " and has " + z.getHealth());
            check(h, at(h, m).x > 7 && at(h, m).x < 8.3, "the knock should end at the zombie, and it is at " + at(h, m));
            h.succeed();
        });
    }

    @SuppressWarnings("removal")
    private static void pat(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 6.5, 4.5, WOOL);
        Player p = h.makeMockServerPlayerInLevel();
        Vec3 by = h.absoluteVec(new Vec3(6.5, 3, 2.5));
        p.snapTo(by.x, by.y, by.z);
        h.runAfterDelay(3, () -> {
            check(h, m.interact(p, InteractionHand.MAIN_HAND, m.position()).consumesAction() && m.act() == PlayActs.PAT, "an empty hand should be a pat, and it is doing " + m.act());
            m.act(0);
            check(h, m.skipAttackInteraction(p), "a hit is never an attack");
            check(h, m.act() == PlayActs.KNOCKED || m.act() == PlayActs.KNOCKED_ON, "a hit is a nudge, and it is doing " + m.act());
            h.getLevel().getServer().getPlayerList().remove((net.minecraft.server.level.ServerPlayer) p);
            h.succeed();
        });
    }

    private static void fall(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift under = put(h, 6.5, 4.5, WOOD), over = put(h, 6.8, 6.8, 4.5, WOOL, WOOL, WOOL);
        boolean[] felt = new boolean[2];
        h.onEachTick(() -> {
            felt[0] |= over.act() == PlayActs.KNOCKED;
            felt[1] |= under.act() == PlayActs.KNOCKED || under.act() == PlayActs.KNOCKED_ON;
        });
        h.succeedWhen(() -> check(h, felt[0] && felt[1], "a fall should be answered by the one that fell (" + felt[0] + ") and the one it fell on (" + felt[1] + ")"));
    }

    // ---- Marks ----

    @SuppressWarnings("removal")
    private static void stamps(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Player p = h.makeMockServerPlayerInLevel(), other = h.makeMockServerPlayerInLevel();
        for (Player each : new Player[] {p, other}) {
            Vec3 by = h.absoluteVec(new Vec3(4.5, 3, 4.5));
            each.snapTo(by.x, by.y, by.z);
        }
        BlockPos at = new BlockPos(6, 3, 4);
        Block[] sources = {Blocks.PISTON, Blocks.NOTE_BLOCK, Blocks.LADDER, ModBlocks.DARK_TORCH.get(), Blocks.OBSERVER};
        Mark[] marks = {Mark.FIST, Mark.BELL, Mark.LADDER, Mark.DARK, Mark.EYE};
        for (int i = 0; i < sources.length; i++) {
            h.setBlock(at, sources[i]);
            ItemStack blank = new ItemStack(Stamps.BLANK.get());
            p.setItemInHand(InteractionHand.MAIN_HAND, blank);
            if (sources[i] == Blocks.LADDER) {
                h.setBlock(at.east(), Blocks.STONE);
                h.setBlock(at, Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.WEST));
            }
            BlockPos on = h.absolutePos(at);
            p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(sources[i] == Blocks.LADDER ? on.east() : on));
            Stamps.BLANK.get().inventoryTick(blank, h.getLevel(), p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            check(h, blank.hasFoil(), "a blank stamp should glint at " + sources[i]);
            Stamps.BLANK.get().onItemUseFirst(blank, new UseOnContext(h.getLevel(), p, InteractionHand.MAIN_HAND, blank, new BlockHitResult(Vec3.atCenterOf(on), Direction.UP, on, false)));
            check(h, p.getMainHandItem().is(Stamps.CARVED.get(marks[i]).get()), sources[i] + " should carve " + marks[i] + ", and it's " + p.getMainHandItem());
        }
        h.setBlock(at, Blocks.AIR);
        Makeshift m = put(h, 6.5, 4.5, WOOL);
        m.owner = p.getUUID();
        other.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Stamps.CARVED.get(Mark.FIST).get()));
        m.interact(other, InteractionHand.MAIN_HAND, m.position());
        check(h, m.mark() == Mark.NONE, "only its owner can mark it");
        m.interact(p, InteractionHand.MAIN_HAND, m.position());
        check(h, m.mark() == Mark.EYE && Records.of(m).mark == Mark.EYE.ordinal() && p.getMainHandItem().getCount() == 1, "the stamp should mark it, and not be used up");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WET_SPONGE));
        p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, m.position().add(0, 1.1, 0));
        p.interactOn(m, InteractionHand.MAIN_HAND, m.position());
        check(h, m.mark() == Mark.NONE && p.getMainHandItem().is(Items.WET_SPONGE), "a wet sponge should wipe it");
        h.runAfterDelay(50, () -> {
            check(h, ((net.minecraft.server.level.ServerPlayer) p).getRecipeBook().contains(Stamps.RECIPE), "whoever has a makeshift should know the blank stamp");
            for (Player each : new Player[] {p, other}) h.getLevel().getServer().getPlayerList().remove((net.minecraft.server.level.ServerPlayer) each);
            h.succeed();
        });
    }

    private static void fist(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift fist = put(h, 4.5, 4.5, WOOL), other = put(h, 8.5, 4.5, WOOD);
        Stamps.mark(fist, Mark.FIST);
        boolean[] struck = new boolean[1];
        h.onEachTick(() -> struck[0] |= fist.act() == PlayActs.HEADBUTT);
        h.succeedWhen(() -> check(h, struck[0] && at(h, other).x > 8.9, "a fist should go and headbutt the nearest makeshift, which is at " + at(h, other)));
    }

    private static void bells(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift low = put(h, 4.5, 3, 3.5, WOOD, WOOD, WOOD), high = put(h, 7.5, 3, 4.5, WOOD, WOOD, Blocks.GOLD_BLOCK), hears = put(h, 6, 5.5, HAY);
        check(h, BellWant.voice(low) < BellWant.voice(high), "planks should sing lower than gold");
        owned(low, high);
        Stamps.mark(low, Mark.BELL);
        Stamps.mark(high, Mark.BELL);
        // Real things that would hear a real note.
        h.setBlock(new BlockPos(5, 3, 1), Blocks.NOTE_BLOCK);
        h.setBlock(new BlockPos(6, 3, 1), Blocks.SCULK_SENSOR);
        boolean[] did = new boolean[4];
        h.onEachTick(() -> {
            did[0] |= low.act() == PlayActs.SING;
            did[1] |= high.act() == PlayActs.SING;
            did[2] |= hears.act() == PlayActs.BOB;
            did[3] |= low.act() == PlayActs.SING && high.act() == PlayActs.SING && low.into(0) == 0 && high.into(0) == 0;
            check(h, h.getBlockState(new BlockPos(6, 3, 1)).getValue(SculkSensorBlock.PHASE) == SculkSensorPhase.INACTIVE, "sculk shouldn't hear a bell");
            check(h, h.getBlockState(new BlockPos(5, 3, 1)).getValue(NoteBlock.NOTE) == 0, "the note block should be left alone");
        });
        h.runAfterDelay(190, () -> {
            check(h, did[0] && did[1] && did[2] && !did[3], "both should have sung, by turns, and the other bobbed: " + java.util.Arrays.toString(did));
            check(h, Records.of(low).friends.containsKey(Records.of(high).id), "a duet is something shared");
            check(h, Records.of(low).grips.isEmpty(), "but not what makes one hold on to another");
            h.succeed();
        });
    }

    /** A closed hut at the far end, with a way in. */
    private static void hideAndSeek(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        for (int x = 12; x < 17; x++) for (int z = 2; z < 7; z++) {
            boolean wall = x == 12 || x == 16 || z == 2 || z == 6;
            for (int y = 3; y < 6; y++) if (y == 5 || wall) h.setBlock(new BlockPos(x, y, z), Blocks.STONE);
        }
        for (int y = 3; y < 5; y++) h.setBlock(new BlockPos(12, y, 4), Blocks.AIR);
        Makeshift hider = put(h, 8.5, 4.5, WOOL);
        Makeshift[] eye = new Makeshift[1];
        Stamps.mark(hider, Mark.DARK);
        boolean[] hid = new boolean[1];
        h.onEachTick(() -> {
            if (!hid[0] && DarkWant.hiding(hider)) {
                hid[0] = true;
                eye[0] = put(h, 9.5, 4.5, HAY);
                owned(hider, eye[0]);
                // Dark from another yard may reach into this one.
                BlockPos hut = h.absolutePos(new BlockPos(14, 3, 4));
                check(h, DarkWant.dark(hider, hider.blockPosition()) <= DarkWant.dark(hider, hut), "it should hide where it's as dark as the hut, and is at " + at(h, hider));
                Stamps.mark(eye[0], Mark.EYE);
            }
        });
        h.succeedWhen(() -> {
            check(h, hid[0], "a dark mark should hide, and is at " + at(h, hider));
            check(h, Records.of(eye[0]).friends.containsKey(Records.of(hider).id), "the eye should have found it, and is at " + at(h, eye[0]) + " with it at " + at(h, hider));
        });
    }

    private static void stare(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift a = put(h, 6.5, 4.5, WOOL), b = put(h, 8.5, 4.5, WOOD);
        Stamps.mark(a, Mark.EYE);
        Stamps.mark(b, Mark.EYE);
        boolean[] lost = new boolean[2];
        h.onEachTick(() -> {
            lost[0] |= a.act() == PlayActs.LOSES;
            lost[1] |= b.act() == PlayActs.LOSES;
        });
        h.succeedWhen(() -> check(h, lost[0] ^ lost[1], "one of them should have blinked, and only one"));
    }

    /** With a wall between it and the only thing moving, it sees nothing. Once it has seen something, a wall makes it move. */
    private static void eye(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        for (int z = 1; z < 8; z++) for (int y = 3; y < 8; y++) h.setBlock(new BlockPos(8, y, z), Blocks.STONE);
        Makeshift m = put(h, 4.5, 4.5, HAY), runs = put(h, 12.5, 4.5, WOOL);
        h.onEachTick(() -> {
            Vec3 at = h.absoluteVec(new Vec3(12.5 + 0.5 * Math.sin(h.getTick() * 0.3), 3, 4.5));
            runs.setPos(at);
        });
        boolean[] saw = new boolean[1];
        h.onEachTick(() -> {
            if (h.getTick() > 5 && h.getTick() < 60) check(h, EyeWant.nearest(m) == null && m.act() != PlayActs.STARE, "it shouldn't see through the wall");
        });
        Stamps.mark(m, Mark.EYE);
        // Take half of the wall away, and it does.
        h.runAfterDelay(65, () -> {
            for (int z = 1; z < 8; z++) for (int y = 3; y < 8; y++) h.setBlock(new BlockPos(8, y, z), Blocks.AIR);
        });
        h.onEachTick(() -> {
            if (saw[0] || h.getTick() < 66 || m.act() != PlayActs.STARE) return;
            saw[0] = true;
            for (int z = 3; z < 7; z++) for (int y = 3; y < 6; y++) h.setBlock(new BlockPos(6, y, z), Blocks.STONE);
        });
        h.succeedWhen(() -> check(h, saw[0] && m.hasLineOfSight(runs) && at(h, m).distanceTo(new Vec3(4.5, 3, 4.5)) > 0.8, "with a new wall it should go where it can see, and is at " + at(h, m)));
    }

    private static void echo(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift does = put(h, 6.5, 4.5, STONE), echo = put(h, 8.5, 4.5, WOOL);
        Stamps.mark(echo, Mark.ECHO);
        long[] at = new long[2];
        h.runAfterDelay(35, () -> {
            check(h, Learning.perform(does, Move.STARE), "it should perform when told");
            at[0] = h.getTick();
        });
        h.onEachTick(() -> {
            if (at[0] > 0 && at[1] == 0 && echo.act() == Move.STARE.act) at[1] = h.getTick();
        });
        h.runAfterDelay(120, () -> {
            check(h, at[1] > 0 && Math.abs(at[1] - at[0] - EchoWant.LATE) <= 2, "the echo should come 40 ticks after, and came after " + (at[1] - at[0]));
            h.succeed();
        });
    }

    // ---- Stilts ----

    private static void stilts(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 6.5, 4.5, WOOL);
        BlockPos torch = new BlockPos(7, 3, 5);
        h.runAfterDelay(20, () -> {
            check(h, !m.stilts(), "it shouldn't be on stilts in the light");
            h.setBlock(torch, ModBlocks.DARK_TORCH.get());
        });
        h.runAfterDelay(60, () -> {
            check(h, m.stilts() && m.maxUpStep() > 1.5f && m.walk().cycle == 24, "beside a dark torch it should be on stilts");
            h.setBlock(torch, Blocks.AIR);
        });
        h.runAfterDelay(120, () -> {
            check(h, !m.stilts() && m.maxUpStep() < 1, "with the torch broken it should be down again");
            h.succeed();
        });
    }

    private static void crosses(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        for (int z = 1; z < 8; z++) {
            for (int y = 0; y < 3; y++) h.setBlock(new BlockPos(7, y, z), Blocks.AIR);
            h.setBlock(new BlockPos(10, 3, z), Blocks.OAK_FENCE);
        }
        for (int x : new int[] {3, 7, 11}) for (int z : new int[] {1, 7}) if (x != 7) h.setBlock(new BlockPos(x, 3, z), ModBlocks.DARK_TORCH.get());
        Makeshift m = put(h, 4.5, 4.5, COPPER);
        h.runAfterDelay(30, () -> {
            check(h, m.stilts(), "it should be on stilts");
            m.sent = h.absoluteVec(new Vec3(13.5, 3, 4.5));
        });
        h.onEachTick(() -> check(h, at(h, m).y > 2.9, "it shouldn't fall in the gap: " + at(h, m)));
        h.succeedWhen(() -> check(h, at(h, m).x > 12.5 && at(h, m).y < 3.1, "copper on stilts should get over a gap and a fence, and is at " + at(h, m)));
    }

    // ---- Learning ----

    /** Performs, patted once each time. */
    private static void learns(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 6.5, 4.5, WOOL);
        Player p = player(h, 6.5, 2.5, GameType.SURVIVAL);
        for (int i = 0; i < 3; i++) {
            int time = i;
            h.runAfterDelay(5 + i * 45, () -> {
                check(h, !Learning.knows(m, Move.HOP), "it shouldn't have learned the hop after " + time);
                m.act(0);
                Learning.perform(m, Move.HOP);
            });
            h.runAfterDelay(15 + i * 45, () -> {
                // However often it's patted, a performance counts once, and the pat waits.
                for (int k = 0; k < 4; k++) check(h, Learning.pat(m, p), "a pat in the act should count toward it");
                check(h, m.act() == Move.HOP.act && Records.of(m).pats[Move.HOP.ordinal()] == time + 1, "a pat shouldn't stop it, or count twice");
            });
        }
        h.runAfterDelay(145, () -> {
            check(h, Learning.knows(m, Move.HOP) && (m.learned() & Move.HOP.bit) != 0, "patted in three hops, it should have learned the hop");
            for (int i = 0; i < 3; i++) m.wear(i, COPPER.defaultBlockState());
            check(h, m.family(Makeshift.FEET) == Family.METAL && !Move.HOP.ownedBy(m) && Learning.knows(m, Move.HOP), "copper feet have no hop of their own");
            Move first = Learning.next(m);
            m.act(0);
            Learning.perform(m, first);
            Move second = Learning.next(m);
            check(h, first == Move.HOP || second == Move.HOP, "in copper it should still hop in its turn");
            m.act(0);
            Learning.perform(m, Move.HOP);
        });
        h.runAfterDelay(155, () -> {
            check(h, m.act() == Move.HOP.act, "in copper it should be hopping");
            h.succeed();
        });
    }

    private static void watches(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift does = put(h, 6.5, 4.5, WOOL), sees = put(h, 8.5, 4.5, STONE);
        owned(does, sees);
        for (int i = 0; i < 5; i++) Records.shared(does, sees);
        for (int i = 0; i < Learning.WATCHES; i++) h.runAfterDelay(5 + i * 40, () -> {
            check(h, !Learning.knows(sees, Move.HOP), "it shouldn't have learned the hop yet");
            does.act(0);
            Learning.perform(does, Move.HOP);
        });
        h.succeedWhen(() -> check(h, Learning.knows(sees, Move.HOP) && !Learning.knows(does, Move.TUMBLE), "it should have learned the hop from its best friend"));
    }

    private static void gilt(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 6.5, 4.5, AbyssBlocks.GILT_MARBLE.get());
        check(h, m.family(Makeshift.FEET) == Family.GILT && Family.GILT.weight == 5, "gilt marble should be gilt, and is " + m.family(Makeshift.FEET));
        h.setBlock(new BlockPos(5, 3, 4), Blocks.GLOWSTONE);
        h.runAfterDelay(30, () -> {
            check(h, m.act() != PlayActs.STATUE, "in good light it shouldn't be a statue");
            h.setBlock(new BlockPos(5, 3, 4), ModBlocks.DARK_TORCH.get());
        });
        h.runAfterDelay(90, () -> {
            check(h, m.act() == PlayActs.STATUE && !m.stilts(), "in drunk light it should be a statue, not on stilts, and is doing " + m.act());
            h.setBlock(new BlockPos(5, 3, 4), Blocks.GLOWSTONE);
        });
        h.runAfterDelay(140, () -> {
            check(h, m.act() != PlayActs.STATUE, "it should go on when the light comes back");
            h.succeed();
        });
    }

    // ---- What must be refused ----

    private static void redstone(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        BlockPos plate = new BlockPos(6, 3, 4), beside = new BlockPos(6, 3, 6), under = new BlockPos(10, 2, 4);
        h.setBlock(plate, Blocks.STONE_PRESSURE_PLATE);
        h.setBlock(beside, Blocks.SCULK_SENSOR);
        h.setBlock(under, Blocks.SCULK_SENSOR);
        List<Makeshift> all = List.of(put(h, 6.5, 3.1, 4.5, COPPER, COPPER, COPPER), put(h, 4.5, 6.5, WOOL), put(h, 10.5, 2.6, 4.5, STONE, STONE, STONE));
        h.runAfterDelay(20, () -> {
            for (Makeshift m : all) Learning.perform(m, Move.STOMP);
        });
        h.runAfterDelay(60, () -> all.get(1).sent = h.absoluteVec(new Vec3(8.5, 3, 5.5)));
        h.runAfterDelay(130, () -> Knocked.knock(all.get(1), along(h), 6, null));
        h.onEachTick(() -> {
            check(h, !h.getBlockState(plate).getValue(PressurePlateBlock.POWERED), "it shouldn't press a plate");
            for (BlockPos p : List.of(beside, under)) check(h, h.getBlockState(p).getValue(SculkSensorBlock.PHASE) == SculkSensorPhase.INACTIVE, "it shouldn't wake a sculk sensor at " + p);
        });
        h.runAfterDelay(190, h::succeed);
    }

    private static void zombie(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        roof(h);
        // Zombies push each other.
        for (int z = 1; z < 8; z++) for (int y = 3; y < 6; y++) h.setBlock(new BlockPos(9, y, z), Blocks.GLASS);
        Zombie still = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new Vec3(6.5, 3, 4.5)), free = h.spawn(EntityTypes.ZOMBIE, new BlockPos(11, 3, 4));
        Makeshift m = put(h, 6.7, 4.5, COPPER), bait = put(h, 12.5, 4.5, WOOL);
        Vec3[] stood = new Vec3[1];
        h.runAfterDelay(5, () -> stood[0] = still.position());
        h.onEachTick(() -> check(h, free.getTarget() != m && free.getTarget() != bait, "a zombie shouldn't go for a makeshift"));
        h.runAfterDelay(140, () -> {
            check(h, still.position().multiply(1, 0, 1).distanceTo(stood[0].multiply(1, 0, 1)) < 0.02, "a makeshift standing in it shouldn't push a zombie");
            check(h, m.isAlive() && bait.isAlive() && !still.canAttack(bait), "nothing should go for a makeshift");
            h.succeed();
        });
    }

    private static void crowd(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        List<Makeshift> all = new ArrayList<>();
        for (int i = 0; i < 40; i++) all.add(put(h, 6.5, 4.5, WOOD));
        net.minecraft.world.entity.animal.pig.Pig pig = h.spawnWithNoFreeWill(EntityTypes.PIG, new Vec3(6.5, 3, 4.5));
        h.runAfterDelay(80, () -> {
            for (Makeshift m : all) check(h, m.isAlive() && m.getHealth() == m.getMaxHealth(), "a crowd shouldn't hurt one of them");
            check(h, pig.isAlive() && pig.getHealth() == pig.getMaxHealth(), "nor should they count as a crowd to anyone else");
            h.succeed();
        });
    }

    private static void light(GameTestHelper h) {
        yard(h, Blocks.STONE);
        // A box with no light in it.
        for (int x = 4; x < 9; x++) for (int z = 2; z < 7; z++) for (int y = 3; y < 7; y++) if (x == 4 || x == 8 || z == 2 || z == 6 || y == 6) h.setBlock(new BlockPos(x, y, z), Blocks.STONE);
        Makeshift m = put(h, 6.5, 3, 4.5, WOOL, Blocks.GLOWSTONE, WOOL);
        h.runAfterDelay(40, () -> {
            int light = h.getLevel().getBrightness(LightLayer.BLOCK, m.blockPosition());
            check(h, light == 0 && m.block(Makeshift.BELLY).is(Blocks.GLOWSTONE), "glowstone worn should give no light, and it reads " + light);
            h.succeed();
        });
    }
}
