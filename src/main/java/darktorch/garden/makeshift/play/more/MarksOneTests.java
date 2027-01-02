package darktorch.garden.makeshift.play.more;

import static darktorch.garden.makeshift.play.PlayTests.*;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssWeather;
import darktorch.abyss.FindPart;
import darktorch.abyss.Slabs;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.life.LifeActs;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.play.Habits;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.play.Stamps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import org.joml.Vector3f;

/** Where six of the marks are found, what each has a makeshift do alone and with others, who may be led about, and that a cloud wets farmland and nothing else. */
public final class MarksOneTests {
    private MarksOneTests() {}

    static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer()) return;
        add(event, "blocks_with_a_want_in_them", 40, MarksOneTests::blocks);
        add(event, "wave_is_taken_from_water", 40, MarksOneTests::water);
        add(event, "wheel_only_out_of_sight_of_an_eye", 40, MarksOneTests::wheelwork);
        add(event, "oar_and_wheel_are_taken_from_finds", 40, MarksOneTests::finds);
        add(event, "rain_is_taken_on_chesed_looking_up", 40, MarksOneTests::chesed);

        add(event, "wave_swims_if_its_feet_float", 700, MarksOneTests::swims);
        add(event, "wave_kicks_from_the_edge_if_they_sink", 800, MarksOneTests::kicks);
        add(event, "wave_metal_walks_in_and_out_again", 1400, MarksOneTests::sinks);
        add(event, "wave_metal_stays_out_of_what_it_could_not_leave", 500, MarksOneTests::sheer);
        add(event, "wave_ice_skates_over_and_makes_no_ice", 500, MarksOneTests::skates);
        add(event, "wave_hopes_for_rain_with_no_water", 300, MarksOneTests::hopes);
        add(event, "wave_splashes_are_only_a_touch", 900, MarksOneTests::splashes);
        add(event, "flame_sits_by_the_fire_and_ice_further_off", 700, MarksOneTests::warms);
        add(event, "flame_rubs_its_mitts_with_nothing_warm", 300, MarksOneTests::rubs);
        add(event, "flame_fetches_the_others_into_a_ring", 1200, MarksOneTests::ring);
        add(event, "crown_goes_round_its_home_and_nods", 1400, MarksOneTests::round);
        add(event, "crown_is_followed_in_a_line", 2400, MarksOneTests::line);
        add(event, "wheel_goes_straight_and_never_off_an_edge", 1500, MarksOneTests::wheels);
        add(event, "wheel_rings_somebody_until_they_are_dizzy", 900, MarksOneTests::rings);
        add(event, "oar_rows_two_pixels_a_stroke", 1600, MarksOneTests::rows);
        add(event, "oar_really_goes_on_water", 700, MarksOneTests::afloat);
        add(event, "oar_has_the_others_row_behind_it", 900, MarksOneTests::rowTogether);
        add(event, "rain_stands_over_what_grows", 2400, MarksOneTests::waters);
        add(event, "rain_falls_on_the_others", 2600, MarksOneTests::rainsOn);

        add(event, "rain_wets_farmland_and_nothing_else", 760, h -> puddle(h, true));
        add(event, "rain_switched_off_changes_nothing", 760, h -> puddle(h, false));
        add(event, "rain_changes_nothing_in_the_abyss", 100, MarksOneTests::abyss);
        add(event, "rain_does_not_put_out_a_zombie", 120, MarksOneTests::zombie);

        add(event, "herds_have_one_leader_and_only_their_owners", 60, MarksOneTests::leaders);
        add(event, "herds_leave_sleepers_sitters_and_crews_alone", 200, MarksOneTests::leftAlone);
        add(event, "herds_end_and_give_everyone_their_home_back", 760, MarksOneTests::ends);
        add(event, "looks_round_and_asks_the_way_seldom", 240, MarksOneTests::looks);

        add(event, "habit_has_its_share_unmarked", 60000, h -> share(h, 11, Mark.NONE, 0));
        add(event, "habit_has_its_share_marked", 60000, h -> share(h, 12, Mark.FLAME, 0));
        add(event, "habit_has_its_share_with_five_learned", 60000, h -> share(h, 13, Mark.NONE, 5));
        add(event, "habit_has_its_share_marked_with_five_learned", 60000, h -> share(h, 14, Mark.CROWN, 5));
        for (Mark mark : new Mark[] {Mark.WAVE, Mark.FLAME, Mark.CROWN, Mark.WHEEL, Mark.OAR, Mark.RAIN}) {
            add(event, mark.id() + "_shows_its_moves_often", 1800, h -> often(h, mark));
            add(event, mark.id() + "_gives_way_to_sleep", 420, h -> givesWay(h, mark));
        }
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        String id = "garden_makeshift_markone_" + name;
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

    // ---- What the tests share ----

    @SuppressWarnings("removal")
    private static ServerPlayer someone(GameTestHelper h, double x, double z) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        Vec3 at = h.absoluteVec(new Vec3(x, 3, z));
        p.snapTo(at.x, at.y, at.z, 0, 0);
        return p;
    }

    private static void gone(GameTestHelper h, ServerPlayer p) {
        h.getLevel().getServer().getPlayerList().remove(p);
    }

    private static void now(Makeshift m) {
        m.notes.put(MarksOneWant.NOW, true);
    }

    /** A pit of water in the yard's floor, this many blocks deep. */
    private static void pond(GameTestHelper h, int x0, int z0, int x1, int z1, int deep) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = 2; y > 2 - deep; y--) h.setBlock(new BlockPos(x, y, z), Blocks.WATER);
    }

    private static Map<BlockPos, BlockState> blocksIn(GameTestHelper h) {
        Map<BlockPos, BlockState> all = new HashMap<>();
        for (int x = 0; x < 18; x++) for (int y = 0; y < 8; y++) for (int z = 0; z < 9; z++) all.put(new BlockPos(x, y, z), h.getBlockState(new BlockPos(x, y, z)));
        return all;
    }

    private static void same(GameTestHelper h, Map<BlockPos, BlockState> was) {
        was.forEach((p, b) -> check(h, h.getBlockState(p) == b, p + " was " + b + " and is " + h.getBlockState(p)));
    }

    // ---- Sources ----

    private static ItemStack glints(ServerPlayer p, ServerLevel level) {
        ItemStack blank = new ItemStack(Stamps.BLANK.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, blank);
        Stamps.BLANK.get().inventoryTick(blank, level, p, EquipmentSlot.MAINHAND);
        return blank;
    }

    private static void blocks(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 4.5, 4.5);
        BlockPos at = new BlockPos(6, 3, 4), on = h.absolutePos(at);
        Map<BlockState, Mark> all = new HashMap<>();
        for (Block fire : new Block[] {Blocks.CAMPFIRE, Blocks.SOUL_CAMPFIRE}) {
            all.put(fire.defaultBlockState().setValue(CampfireBlock.LIT, true), Mark.FLAME);
            all.put(fire.defaultBlockState().setValue(CampfireBlock.LIT, false), Mark.NONE);
        }
        all.put(AbyssBlocks.HALO_STONE.get().defaultBlockState(), Mark.CROWN);
        all.put(AbyssBlocks.INSCRIBED_HALO_STONE.get().defaultBlockState(), Mark.NONE);
        all.put(AbyssBlocks.WHEELWORK.get().defaultBlockState(), Mark.WHEEL);
        all.put(AbyssBlocks.TIDEWOOD.get().defaultBlockState(), Mark.OAR);
        all.forEach((b, mark) -> {
            h.setBlock(at, b);
            p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(on).add(0, -0.2, 0));
            ItemStack blank = glints(p, h.getLevel());
            check(h, blank.hasFoil() == (mark != Mark.NONE), "a blank stamp should " + (mark == Mark.NONE ? "not " : "") + "glint at " + b);
            Stamps.BLANK.get().onItemUseFirst(blank, new UseOnContext(h.getLevel(), p, InteractionHand.MAIN_HAND, blank, new BlockHitResult(Vec3.atCenterOf(on), Direction.UP, on, false)));
            check(h, p.getMainHandItem().is(mark == Mark.NONE ? Stamps.BLANK.get() : Stamps.CARVED.get(mark).get()), b + " should have given " + mark + " and gave " + p.getMainHandItem());
            check(h, h.getBlockState(at) == b, "and it should be as it was");
        });
        gone(h, p);
        h.succeed();
    }

    private static void water(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        pond(h, 6, 3, 8, 5, 1);
        ServerPlayer p = someone(h, 4.5, 4.5);
        Vec3 pool = h.absoluteVec(new Vec3(6.6, 2.9, 4.5));
        h.runAfterDelay(5, () -> {
            p.lookAt(EntityAnchorArgument.Anchor.EYES, pool);
            ItemStack blank = glints(p, h.getLevel());
            check(h, blank.hasFoil(), "a blank stamp should glint at water");
            Stamps.BLANK.get().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            check(h, p.getMainHandItem().is(Stamps.CARVED.get(Mark.WAVE).get()), "water should give a wave, and gave " + p.getMainHandItem());
            p.lookAt(EntityAnchorArgument.Anchor.EYES, h.absoluteVec(new Vec3(3.5, 3, 4.5)));
            check(h, !glints(p, h.getLevel()).hasFoil(), "grass has nothing in it");
            gone(h, p);
            h.succeed();
        });
    }

    private static void wheelwork(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        BlockPos at = new BlockPos(3, 3, 4), on = h.absolutePos(at);
        h.setBlock(at, AbyssBlocks.WHEELWORK.get());
        check(h, MarksOne.in(h.getLevel(), on, h.getBlockState(at)) == Mark.WHEEL, "with no eye about there should be a wheel in it");
        for (int far : new int[] {8, 9}) {
            BlockPos eye = at.east(far);
            h.setBlock(eye, AbyssBlocks.WHEEL_EYE.get());
            check(h, (MarksOne.in(h.getLevel(), on, h.getBlockState(at)) == Mark.WHEEL) == (far > 8), "an eye " + far + " blocks off should " + (far > 8 ? "not " : "") + "keep it from being taken");
            h.setBlock(eye, Blocks.AIR);
        }
        h.succeed();
    }

    private static void finds(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 4.5, 4.5);
        Map<String, Mark> all = Map.of("binah_upright_oar", Mark.OAR, "chokmah_mended_wheel", Mark.WHEEL, "binah_coin_net", Mark.NONE);
        int[] i = new int[1];
        all.forEach((name, mark) -> {
            FindPart part = FindPart.alone(h.getLevel(), h.absoluteVec(new Vec3(6.5, 3, 4.5)), new Vector3f(0.6f, 1.6f, 0.6f), name, 4000 + i[0]++);
            p.lookAt(EntityAnchorArgument.Anchor.EYES, part.position().add(0, 0.9, 0));
            ItemStack blank = glints(p, h.getLevel());
            check(h, blank.hasFoil() == (mark != Mark.NONE), "a blank stamp should " + (mark == Mark.NONE ? "not " : "") + "glint at " + name);
            p.interactOn(part, InteractionHand.MAIN_HAND, part.position());
            check(h, p.getMainHandItem().is(mark == Mark.NONE ? Stamps.BLANK.get() : Stamps.CARVED.get(mark).get()), name + " should have given " + mark + " and gave " + p.getMainHandItem());
            check(h, !part.isRemoved(), "and it should be standing yet");
            part.discard();
        });
        gone(h, p);
        h.succeed();
    }

    /** The server the tests run on has no Abyss, so this asks a map of one. */
    private static void chesed(GameTestHelper h) {
        AbyssMap map = new AbyssMap(5);
        Vec3 wet = null, dry = null;
        double now = 1000;
        for (int x = -600; x <= 600 && (wet == null || dry == null); x += 12) for (int z = -600; z <= 600; z += 12) for (int y = 40; y < 280; y += 12) {
            Vec3 real = new Vec3(Slabs.realX(AbyssMap.CHESED, x) + 0.5, y, Slabs.realZ(AbyssMap.CHESED, z) + 0.5), v = Slabs.virtual(real);
            boolean rains = MarksOne.wet(AbyssWeather.on(map, now, v.x, y + 1, v.z));
            if (rains && wet == null) wet = real;
            if (!rains && dry == null) dry = real;
        }
        check(h, wet != null && dry != null, "it should be raining somewhere on Chesed, and somewhere not");
        check(h, MarksOne.inAir(map, now, wet, -60) == Mark.RAIN, "looking up into it there should be rain in the air");
        check(h, MarksOne.inAir(map, now, wet, -30) == null, "not without looking up");
        check(h, MarksOne.inAir(map, now, dry, -60) == null, "nor where it's dry");
        for (int x = -600; x <= 600; x += 40) for (int z = -600; z <= 600; z += 40) for (int slab = 0; slab < 10; slab++) if (slab != AbyssMap.CHESED)
            check(h, MarksOne.inAir(map, now, new Vec3(Slabs.realX(slab, x) + 0.5, 120, Slabs.realZ(slab, z) + 0.5), -60) == null, "nor on another floor, and there is on " + slab);
        Player up = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), "eyes"));
        up.snapTo(wet.x, wet.y, wet.z, 0, -60);
        check(h, MarksOne.inAir(up) == null, "nor above ground");
        h.succeed();
    }

    // ---- The wave ----

    private static void swims(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        pond(h, 7, 2, 11, 6, 2);
        Makeshift m = put(h, 4.5, 4.5, WOOL);
        owned(m);
        Stamps.mark(m, Mark.WAVE);
        now(m);
        int[] swam = new int[1];
        double[] turned = new double[1];
        float[] was = {m.yBodyRot};
        h.onEachTick(() -> {
            if (m.act() != MarksOneActs.PADDLES) return;
            check(h, m.isInWater(), "it should only paddle in the water");
            check(h, m.position().subtract(h.absoluteVec(new Vec3(7.5, 3, 4.5))).horizontalDistance() < 2.6, "it should go round where it got in, and is at " + at(h, m));
            swam[0]++;
            turned[0] += net.minecraft.util.Mth.wrapDegrees(m.yBodyRot - was[0]);
            was[0] = m.yBodyRot;
        });
        h.succeedWhen(() -> check(h, swam[0] > 100 && Math.abs(turned[0]) > 360 && !m.isInWater() && m.onGround(), "it should have swum round and got out, and swam " + swam[0] + " ticks, turned " + turned[0] + " and is at " + at(h, m)));
    }

    private static void kicks(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        pond(h, 7, 2, 11, 6, 1);
        Makeshift m = put(h, 4.5, 4.5, STONE);
        owned(m);
        Stamps.mark(m, Mark.WAVE);
        now(m);
        Map<BlockPos, BlockState> was = blocksIn(h);
        int[] kicked = new int[1];
        h.onEachTick(() -> {
            check(h, !m.isInWater(), "it should stay on the edge");
            if (m.act() == MarksOneActs.KICKS && m.into(0) == 1) kicked[0]++;
        });
        h.succeedWhen(() -> {
            check(h, kicked[0] >= 3, "it should have kicked at the water, and did " + kicked[0] + " times at " + at(h, m));
            check(h, at(h, m).x > 5.7, "from its edge, and it's at " + at(h, m));
            same(h, was);
        });
    }

    /** Three deep, with stairs down into it. */
    private static void sinks(GameTestHelper h) {
        yard(h, Blocks.STONE);
        for (int x = 6; x < 14; x++) for (int z = 1; z < 8; z++) for (int y = 1; y < 3; y++) h.setBlock(new BlockPos(x, y, z), Blocks.WATER);
        for (int z = 1; z < 8; z++) {
            h.setBlock(new BlockPos(6, 2, z), Blocks.STONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST).setValue(StairBlock.WATERLOGGED, true));
            h.setBlock(new BlockPos(6, 1, z), Blocks.STONE);
            h.setBlock(new BlockPos(7, 1, z), Blocks.STONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST).setValue(StairBlock.WATERLOGGED, true));
        }
        Makeshift m = put(h, 3.5, 4.5, COPPER);
        owned(m);
        Stamps.mark(m, Mark.WAVE);
        now(m);
        int[] under = new int[1];
        h.onEachTick(() -> {
            if (m.act() == MarksOneActs.UNDER && m.isInWater()) under[0]++;
        });
        h.succeedWhen(() -> check(h, under[0] > 60 && !m.isInWater() && at(h, m).y > 2.9, "copper should have stood on the bottom and walked out again, and stood " + under[0] + " ticks and is at " + at(h, m) + " doing " + m.act()));
    }

    private static void sheer(GameTestHelper h) {
        yard(h, Blocks.STONE);
        pond(h, 7, 2, 11, 6, 2);
        Makeshift m = put(h, 4.5, 4.5, COPPER);
        owned(m);
        Stamps.mark(m, Mark.WAVE);
        now(m);
        boolean[] kicked = new boolean[1];
        h.onEachTick(() -> {
            check(h, !m.isInWater(), "it could never get out of there, and shouldn't go in");
            kicked[0] |= m.act() == MarksOneActs.KICKS;
        });
        h.runAfterDelay(450, () -> {
            check(h, kicked[0], "it should kick at it from the edge, and is at " + at(h, m));
            h.succeed();
        });
    }

    private static void skates(GameTestHelper h) {
        yard(h, Blocks.STONE);
        pond(h, 6, 2, 11, 6, 1);
        Makeshift m = put(h, 4.5, 4.5, ICE);
        owned(m);
        Stamps.mark(m, Mark.WAVE);
        now(m);
        Map<BlockPos, BlockState> was = blocksIn(h);
        double[] far = {0};
        h.onEachTick(() -> {
            if (m.act() != MarksOneActs.SKATES) return;
            check(h, !m.isInWater() && at(h, m).y > 2.85, "it should stay on top, and is at " + at(h, m));
            far[0] = Math.max(far[0], at(h, m).x);
            same(h, was);
        });
        h.succeedWhen(() -> check(h, far[0] > 11 && m.act() != MarksOneActs.SKATES && at(h, m).x < 6.5 && m.onGround(), "it should have skated over and back, and got to " + far[0] + " and is at " + at(h, m)));
    }

    private static void hopes(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 4.5, 4.5, WOOL);
        owned(m);
        Stamps.mark(m, Mark.WAVE);
        now(m);
        h.succeedWhen(() -> check(h, m.act() == MarksOneActs.HOPES, "with no water it should hold a mitt out for rain, and is doing " + m.act()));
    }

    private static void splashes(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        pond(h, 7, 2, 11, 6, 1);
        Makeshift m = put(h, 5.5, 4.5, STONE), near = put(h, 5.5, 2.5, ICE), also = put(h, 4.5, 6, ICE), sleeps = put(h, 6.5, 6.5, WOOL);
        owned(m, near, also, sleeps);
        Living.of(sleeps).awakeUntil = 0;
        sleeps.act(LifeActs.SLEEP);
        h.onEachTick(() -> sleeps.act(LifeActs.SLEEP));
        Stamps.mark(m, Mark.WAVE);
        now(m);
        Vec3 a = near.position(), b = also.position();
        // Somebody can be busy with something of its own the first time.
        h.runAfterDelay(400, () -> now(m));
        Set<Makeshift> wet = new HashSet<>();
        long[] last = {-100};
        h.onEachTick(() -> {
            for (Makeshift o : List.of(near, also)) {
                if (o.act() == PlayActs.PAT) wet.add(o);
                check(h, o.act() != PlayActs.KNOCKED && !Knocked.sliding(o), "a splash is no knock");
            }
            if (m.act() == MarksOneActs.SPRAYS && m.into(0) == 1) {
                check(h, h.getTick() - last[0] >= 39, "it should splash one each two seconds, and it was " + (h.getTick() - last[0]));
                last[0] = h.getTick();
            }
        });
        h.succeedWhen(() -> {
            check(h, wet.size() == 2, "both should have been splashed, and " + wet.size() + " were");
            check(h, near.position().distanceTo(a) < 0.05 && also.position().distanceTo(b) < 0.05, "and neither moved");
        });
    }

    // ---- The flame ----

    private static void fire(GameTestHelper h, int x, int z) {
        h.setBlock(new BlockPos(x, 3, z), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
    }

    private static double off(GameTestHelper h, Makeshift m, double x, double z) {
        return at(h, m).subtract(x, 0, z).horizontalDistance();
    }

    private static void warms(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        fire(h, 9, 4);
        Makeshift m = put(h, 3.5, 4.5, WOOL);
        owned(m);
        Stamps.mark(m, Mark.FLAME);
        now(m);
        Map<BlockPos, BlockState> was = blocksIn(h);
        boolean[] sat = new boolean[2];
        Makeshift[] ice = new Makeshift[1];
        h.onEachTick(() -> {
            if (m.act() == MarksOneActs.WARMS && !sat[0]) {
                sat[0] = true;
                check(h, Math.abs(off(h, m, 9.5, 4.5) - FlameWant.SITS) < 0.8, "it should sit two blocks off, and sits " + off(h, m, 9.5, 4.5));
                m.discard();
                ice[0] = put(h, 2.5, 3, 4.5, WOOL, ICE, WOOL);
                owned(ice[0]);
                Stamps.mark(ice[0], Mark.FLAME);
                now(ice[0]);
            }
            if (ice[0] != null && ice[0].act() == MarksOneActs.FANS) {
                sat[1] = true;
                check(h, Math.abs(off(h, ice[0], 9.5, 4.5) - FlameWant.MELTS) < 0.9, "with an ice belly it should sit four off, and sits " + off(h, ice[0], 9.5, 4.5));
            }
        });
        h.succeedWhen(() -> {
            check(h, sat[0] && sat[1], "both should have sat by the fire: " + Arrays.toString(sat));
            same(h, was);
        });
    }

    private static void rubs(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        h.setBlock(new BlockPos(9, 3, 4), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        Makeshift m = put(h, 4.5, 4.5, WOOL);
        owned(m);
        Stamps.mark(m, Mark.FLAME);
        now(m);
        h.succeedWhen(() -> check(h, m.act() == MarksOneActs.RUBS, "with nothing warm it should rub its mitts, and is doing " + m.act()));
    }

    private static void ring(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        fire(h, 8, 4);
        Makeshift m = put(h, 6.5, 6.5, WOOL), a = put(h, 14.5, 2.5, WOOL), b = put(h, 3.5, 2.5, WOOD), c = put(h, 14.5, 6.5, HAY);
        owned(m, a, b, c);
        Stamps.mark(m, Mark.FLAME);
        now(m);
        List<Makeshift> all = List.of(a, b, c);
        Map<Makeshift, Vec3> homes = new HashMap<>();
        for (Makeshift o : all) homes.put(o, o.home = o.position());
        Map<Makeshift, Integer> led = new HashMap<>();
        boolean[] did = new boolean[2];
        h.onEachTick(() -> {
            did[0] |= m.act() == MarksOneActs.SHOOS;
            for (Makeshift o : all) if (Herds.led(o)) led.merge(o, 1, Integer::sum);
            boolean ring = m.act() == MarksOneActs.WARMS || Learning.performing(m);
            for (Makeshift o : all) ring &= o.act() == MarksOneActs.WARMS && off(h, o, 8.5, 4.5) < 3.2;
            did[1] |= ring;
        });
        h.succeedWhen(() -> {
            check(h, did[0] && did[1], "they should all have sat round the fire, and " + all.stream().map(o -> at(h, o) + " " + o.act()).toList() + ", led " + led.values());
            for (Makeshift o : all) check(h, !Herds.led(o) && o.act() != MarksOneActs.WARMS && o.home.distanceTo(homes.get(o)) < 0.01, "and then be let go, with the home each had");
            check(h, led.values().stream().allMatch(t -> t <= Herds.LONGEST), "after no more than thirty seconds: " + led.values());
        });
    }

    // ---- The crown ----

    private static void round(GameTestHelper h) {
        // Room for five blocks each way: the yard's walls come down in the middle.
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 8.5, 4.5, WOOL);
        owned(m);
        m.home = m.position();
        for (int z : new int[] {0, 8}) for (int x = 1; x < 17; x++) for (int y = 3; y < 6; y++) h.setBlock(new BlockPos(x, y, z), Blocks.AIR);
        for (int x = 5; x < 12; x++) for (int z : new int[] {-1, -2, 9, 10}) for (int y = 2; y < 7; y++) h.getLevel().setBlockAndUpdate(h.absolutePos(new BlockPos(x, y, z)), (y == 2 ? Blocks.STONE : Blocks.AIR).defaultBlockState());
        // Its round goes over the edge of the yard, where nothing need be awake.
        BlockPos low = h.absolutePos(new BlockPos(0, 3, -6)), high = h.absolutePos(new BlockPos(17, 3, 15));
        List<ChunkPos> about = ChunkPos.rangeClosed(ChunkPos.containing(low), ChunkPos.containing(high)).toList();
        for (ChunkPos c : about) h.getLevel().setChunkForced(c.x(), c.z(), true);
        Stamps.mark(m, Mark.CROWN);
        h.runAfterDelay(40, () -> now(m));
        Set<Integer> stops = new HashSet<>();
        h.onEachTick(() -> {
            if (m.act() != MarksOneActs.NODS || m.into(0) != 1) return;
            Vec3 at = at(h, m).subtract(8.5, 3, 4.5);
            check(h, Math.abs(at.horizontalDistance() - 5) < 1.2, "it should stop five blocks from home, and did " + at.horizontalDistance());
            stops.add((int) Math.floorMod(Math.round(Math.toDegrees(Math.atan2(at.z, at.x)) / 90), 4L));
        });
        h.succeedWhen(() -> {
            check(h, stops.size() == 4, "it should nod at four places round its home, and did at " + stops);
            for (ChunkPos c : about) h.getLevel().setChunkForced(c.x(), c.z(), false);
        });
    }

    private static void line(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 8.5, 4.5, WOOL), a = put(h, 7.5, 3.5, WOOL), b = put(h, 7.5, 5.5, WOOD), slow = put(h, 8.5, 3.2, HAY);
        owned(m, a, b, slow);
        slow.born(0, Habits.DAWDLES);
        List<Makeshift> all = List.of(a, b, slow);
        Map<Makeshift, Vec3> homes = new HashMap<>();
        for (Makeshift o : all) homes.put(o, o.home = o.position());
        m.home = m.position();
        Stamps.mark(m, Mark.CROWN);
        now(m);
        double[] walked = new double[3];
        Vec3[] was = {a.position(), b.position(), slow.position()};
        int[] nods = new int[1], led = new int[1], now = new int[1];
        boolean[] near = new boolean[1], last = {true};
        h.onEachTick(() -> {
            if (h.getTick() == 1) last[0] = Herds.others(m, 10).getLast() == slow;
            // Whoever dawdles may hardly have set out by the end of the first round.
            if (h.getTick() % 950 == 949) now(m);
            now[0] = Herds.led(a) ? now[0] + 1 : 0;
            led[0] = Math.max(led[0], now[0]);
            if (m.act() == MarksOneActs.NODS && m.into(0) == 1) nods[0]++;
            for (int i = 0; i < 3; i++) {
                walked[i] += all.get(i).position().subtract(was[i]).horizontalDistance();
                was[i] = all.get(i).position();
            }
            if (nods[0] >= 2) near[0] |= all.stream().filter(o -> o.distanceTo(m) < 5.2).count() == 3;
        });
        h.succeedWhen(() -> {
            check(h, last[0], "whoever dawdles should be last in the line");
            check(h, nods[0] >= 2 && near[0] && Arrays.stream(walked).allMatch(w -> w > 2), "they should have followed it, and walked " + Arrays.toString(walked) + " after " + nods[0] + " stops");
            for (Makeshift o : all) check(h, !Herds.led(o) && o.home.distanceTo(homes.get(o)) < 0.01, "and been let go, with the home each had");
            check(h, led[0] <= Herds.LONGEST, "in no more than thirty seconds, and it took " + led[0]);
        });
    }

    // ---- The wheel ----

    /** A hill with one side sheer, and a pond. */
    private static void wheels(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        for (int x = 1; x < 9; x++) for (int z = 1; z < 8; z++) for (int y = 3; y < 5; y++) h.setBlock(new BlockPos(x, y, z), Blocks.STONE);
        pond(h, 12, 1, 16, 7, 1);
        Makeshift high = put(h, 4.5, 5, 4.5, WOOL, WOOL, WOOL), low = put(h, 10.5, 3, 4.5, COPPER, COPPER, COPPER);
        owned(high);
        owned(low);
        for (Makeshift m : List.of(high, low)) Stamps.mark(m, Mark.WHEEL);
        int[] rolled = new int[2];
        double[] most = new double[2];
        Vec3[] from = new Vec3[2];
        Vec3[] way = new Vec3[2];
        h.onEachTick(() -> {
            if (h.getTick() % 260 == 1) {
                now(high);
                now(low);
            }
            check(h, at(h, high).y > 4.9, "it should never go off the edge, and is at " + at(h, high));
            check(h, !low.isInWater(), "nor into the water");
            for (int i = 0; i < 2; i++) {
                Makeshift m = i == 0 ? high : low;
                if (m.act() != MarksOneActs.WHEELS) {
                    from[i] = null;
                    continue;
                }
                rolled[i]++;
                if (from[i] == null || m.into(0) <= 1) {
                    from[i] = m.position();
                    way[i] = null;
                    continue;
                }
                Vec3 gone = m.position().subtract(from[i]).multiply(1, 0, 1);
                if (gone.length() < 0.8) continue;
                if (way[i] == null) way[i] = gone.normalize();
                check(h, gone.normalize().dot(way[i]) > 0.98, "it should go straight");
                most[i] = Math.max(most[i], gone.length());
            }
        });
        h.runAfterDelay(1450, () -> {
            check(h, rolled[0] > 60 && rolled[1] > 60 && most[0] > 1.9 && most[1] > 1.9, "both should have gone cartwheeling, for " + Arrays.toString(rolled) + " ticks and " + Arrays.toString(most) + " blocks");
            h.succeed();
        });
    }

    private static void rings(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 4.5, 4.5, WOOL), o = put(h, 9.5, 4.5, WOOD);
        owned(m, o);
        Stamps.mark(m, Mark.WHEEL);
        now(m);
        double[] round = new double[2];
        double[] was = {Double.NaN};
        float[] faced = {o.yBodyRot};
        boolean[] dizzy = new boolean[1];
        Vec3 stood = o.position();
        h.onEachTick(() -> {
            if (m.act() == MarksOneActs.WHEELS) {
                Vec3 out = m.position().subtract(o.position());
                double a = Math.toDegrees(Math.atan2(out.z, out.x));
                if (!Double.isNaN(was[0])) round[0] += net.minecraft.util.Mth.wrapDegrees(a - was[0]);
                was[0] = a;
                check(h, Math.abs(out.horizontalDistance() - 1.5) < 0.7, "it should keep a block and a half off, and is " + out.horizontalDistance());
                round[1] += net.minecraft.util.Mth.wrapDegrees(o.yBodyRot - faced[0]);
            }
            faced[0] = o.yBodyRot;
            dizzy[0] |= o.act() == MarksOneActs.DIZZY;
        });
        h.succeedWhen(() -> {
            check(h, dizzy[0], "the other should be dizzy by now, after " + round[0] + " degrees");
            check(h, Math.abs(round[0]) > 1000 && Math.abs(round[1]) > 700, "after three times round, turning to watch: " + Arrays.toString(round));
            check(h, o.position().distanceTo(stood) < 0.3, "and it should have stayed there");
        });
    }

    // ---- The oar ----

    private static void rows(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 10.5, 4.5, COPPER);
        owned(m);
        Stamps.mark(m, Mark.OAR);
        now(m);
        Vec3[] from = new Vec3[1];
        h.succeedWhen(() -> {
            if (m.act() != MarksOneActs.ROWS || m.into(0) <= 1) from[0] = null;
            check(h, m.act() == MarksOneActs.ROWS, "it should sit and row, and is doing " + m.act());
            if (from[0] == null) from[0] = m.position();
            check(h, m.into(0) >= 79, "for a while");
            double gone = m.position().subtract(from[0]).dot(Vec3.directionFromRotation(0, m.yBodyRot).reverse());
            check(h, Math.abs(gone - 0.5) < 0.1, "four strokes should get it eight pixels back, and got it " + gone * 16);
        });
    }

    private static void afloat(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        pond(h, 5, 2, 15, 6, 1);
        Makeshift m = put(h, 3.5, 4.5, WOOD);
        owned(m);
        Stamps.mark(m, Mark.OAR);
        now(m);
        double[] far = new double[2];
        Vec3[] from = new Vec3[1];
        h.onEachTick(() -> {
            if (m.act() != MarksOneActs.ROWS) return;
            check(h, m.isInWater() || from[0] != null, "it should have gone to the water to row");
            if (from[0] == null) from[0] = m.position();
            far[0] = Math.max(far[0], m.position().subtract(from[0]).horizontalDistance());
        });
        h.succeedWhen(() -> check(h, far[0] > 4 && !m.isInWater() && m.onGround(), "it should have rowed across and got out, and rowed " + far[0] + " and is at " + at(h, m)));
    }

    private static void rowTogether(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 12.5, 4.5, WOOL), a = put(h, 7.5, 2.5, WOOL), b = put(h, 14.5, 6.5, COPPER), c = put(h, 5.5, 5.5, HAY);
        owned(m, a, b, c);
        List<Makeshift> others = List.of(a, b, c);
        Map<Makeshift, Vec3> homes = new HashMap<>();
        for (Makeshift o : others) homes.put(o, o.home = o.position());
        Stamps.mark(m, Mark.OAR);
        now(m);
        Vec3[] from = new Vec3[4];
        int[] together = new int[1];
        double[] least = {9};
        h.onEachTick(() -> {
            List<Makeshift> all = List.of(m, a, b, c);
            if (!all.stream().allMatch(o -> o.act() == MarksOneActs.ROWS)) return;
            if (together[0]++ == 0) for (int i = 0; i < 4; i++) from[i] = all.get(i).position();
            Vec3 back = Vec3.directionFromRotation(0, m.yBodyRot).reverse();
            for (Makeshift o : others) {
                check(h, o.into(0) == m.into(0), "they should row in time");
                Vec3 off = o.position().subtract(m.position());
                check(h, off.dot(back) > 0.5 && off.subtract(back.scale(off.dot(back))).horizontalDistance() < 0.9, "they should sit in a row behind it, and one is " + off);
            }
            if (together[0] == 100) for (int i = 0; i < 4; i++) least[0] = Math.min(least[0], all.get(i).position().subtract(from[i]).dot(back));
        });
        h.succeedWhen(() -> {
            check(h, together[0] > 100, "all four should row together, and did for " + together[0] + " ticks; they are doing " + others.stream().map(Makeshift::act).toList());
            check(h, least[0] > 0.4, "and the whole row should scoot, and the least went " + least[0]);
            for (Makeshift o : others) check(h, !Herds.led(o) && o.act() != MarksOneActs.ROWS && o.home.distanceTo(homes.get(o)) < 0.01, "and then be let go, with the home each had");
        });
    }

    // ---- The rain ----

    private static void waters(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        BlockPos poppy = new BlockPos(6, 3, 3), sapling = new BlockPos(9, 3, 6), wheat = new BlockPos(12, 3, 4);
        h.setBlock(poppy, Blocks.POPPY);
        h.setBlock(sapling, Blocks.OAK_SAPLING);
        h.setBlock(wheat.below(), Blocks.FARMLAND);
        h.setBlock(wheat, Blocks.WHEAT);
        Makeshift m = put(h, 4.5, 4.5, WOOL);
        owned(m);
        Stamps.mark(m, Mark.RAIN);
        now(m);
        Map<BlockPos, Integer> stood = new HashMap<>();
        h.onEachTick(() -> {
            Vec3 over = RainCloud.over(m);
            if (over == null) return;
            check(h, over.distanceTo(m.position()) < 1, "its cloud should go with it");
            Vec3 at = h.relativeVec(over);
            for (BlockPos p : List.of(poppy, sapling, wheat)) if (Math.floor(at.x) == p.getX() && Math.floor(at.z) == p.getZ()) stood.merge(p, 1, Integer::sum);
        });
        h.succeedWhen(() -> check(h, stood.size() == 3 && stood.values().stream().allMatch(t -> t >= RainWant.STANDS), "it should have stood five seconds over each, and did " + stood));
    }

    private static void rainsOn(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 4.5, 4.5, WOOL), wool = put(h, 7.5, 2.5, WOOL), night = put(h, 10.5, 6.5, AbyssBlocks.NIGHTSTONE.get()), mercy = put(h, 13.5, 3.5, AbyssBlocks.MERCYSTONE.get());
        owned(m, wool, night, mercy);
        Stamps.mark(m, Mark.RAIN);
        Map<Makeshift, List<Integer>> did = new HashMap<>();
        Map<Makeshift, Integer> under = new HashMap<>();
        for (Makeshift o : List.of(wool, night, mercy)) did.put(o, new ArrayList<>());
        double[] moved = new double[1];
        Vec3[] was = new Vec3[1];
        h.onEachTick(() -> {
            if (h.getTick() % 400 == 1) now(m);
            for (Makeshift o : did.keySet()) {
                if (!RainCloud.under(o)) {
                    if (o == night) was[0] = null;
                    continue;
                }
                under.merge(o, 1, Integer::sum);
                if (o.into(0) == 1) did.get(o).add(o.act());
                if (o != night) continue;
                if (was[0] != null) moved[0] = Math.max(moved[0], o.position().distanceTo(was[0]));
                was[0] = o.position();
            }
        });
        h.succeedWhen(() -> {
            check(h, under.size() == 3, "it should have rained on all three, and did on " + under.size());
            check(h, did.get(wool).contains(MarksOneActs.DRIPS), "wool should have shaken it off, and did " + did.get(wool));
            check(h, did.get(mercy).stream().filter(a -> a == Move.SHAKE.act).count() >= 2, "one of mercy stone should have shaken twice, and did " + did.get(mercy));
            check(h, !did.get(night).contains(MarksOneActs.DRIPS) && moved[0] < 0.02 && under.get(night) > 40, "one of night stone should have stood quite still");
        });
    }

    /** Farmland, a lit fire, an empty cauldron, a dry sponge and a sapling, with a makeshift going about among them in its own rain. */
    private static void puddle(GameTestHelper h, boolean on) {
        yard(h, Blocks.GRASS_BLOCK);
        boolean set = RainConfig.WETS_FARMLAND.get();
        RainConfig.WETS_FARMLAND.set(on);
        BlockPos wheat = new BlockPos(8, 3, 4), land = wheat.below();
        h.setBlock(land, Blocks.FARMLAND.defaultBlockState().setValue(FarmlandBlock.MOISTURE, 0));
        h.setBlock(wheat, Blocks.WHEAT);
        h.setBlock(new BlockPos(6, 3, 2), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
        h.setBlock(new BlockPos(10, 3, 2), Blocks.CAULDRON);
        h.setBlock(new BlockPos(6, 3, 6), Blocks.SPONGE);
        h.setBlock(new BlockPos(10, 2, 6), Blocks.DIRT);
        h.setBlock(new BlockPos(10, 3, 6), Blocks.OAK_SAPLING);
        var rules = h.getLevel().getGameRules();
        int random = rules.get(net.minecraft.world.level.gamerules.GameRules.RANDOM_TICK_SPEED);
        rules.set(net.minecraft.world.level.gamerules.GameRules.RANDOM_TICK_SPEED, 0, h.getLevel().getServer());
        Makeshift m = put(h, 4.5, 4.5, WOOL);
        owned(m);
        Stamps.mark(m, Mark.RAIN);
        now(m);
        Map<BlockPos, BlockState> was = blocksIn(h);
        int[] updates = new int[1];
        boolean[] over = new boolean[1];
        Consumer<net.neoforged.neoforge.event.level.BlockEvent.NeighborNotifyEvent> hears = e -> {
            if (e.getLevel() == h.getLevel() && was.containsKey(h.relativePos(e.getPos()))) updates[0]++;
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.BlockEvent.NeighborNotifyEvent.class, hears);
        h.onEachTick(() -> {
            if (h.getTick() > 0 && h.getTick() % 260 == 0 && h.getTick() < 600) now(m);
            Vec3 at = RainCloud.over(m);
            if (at == null) return;
            Vec3 in = h.relativeVec(at);
            over[0] |= Math.floor(in.x) == land.getX() && Math.floor(in.z) == land.getZ();
            check(h, !h.getLevel().isRainingAt(BlockPos.containing(at).above()), "it isn't rain");
        });
        h.runAfterDelay(640, () -> check(h, Learning.perform(m, Move.DRIZZLE), "it should drizzle"));
        h.runAfterDelay(720, () -> {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(hears);
            RainConfig.WETS_FARMLAND.set(set);
            rules.set(net.minecraft.world.level.gamerules.GameRules.RANDOM_TICK_SPEED, random, h.getLevel().getServer());
            check(h, over[0], "its cloud should have been over the farmland");
            BlockState now = h.getBlockState(land);
            check(h, now.is(Blocks.FARMLAND) && now.getValue(FarmlandBlock.MOISTURE) == (on ? FarmlandBlock.MAX_MOISTURE : 0), "with the switch " + (on ? "on" : "off") + " the farmland is " + now);
            was.remove(land);
            same(h, was);
            check(h, updates[0] == 0, "and no block should have been told of anything, and " + updates[0] + " were");
            var others = h.getLevel().getEntities(m, h.getBounds(), e -> !(e instanceof Player));
            check(h, others.isEmpty(), "nor anything made, and there is " + others);
            h.succeed();
        });
    }

    /** The server the tests run on has no Abyss, so this asks whether it would. */
    private static void abyss(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        check(h, RainCloud.wets(Level.OVERWORLD, true) && !RainCloud.wets(Level.OVERWORLD, false) && !RainCloud.wets(Abyss.LEVEL, true) && !RainCloud.wets(Abyss.LEVEL, false), "only above ground, and only if it may");
        BlockPos p = new BlockPos(5, 2, 4);
        BlockState dry = Blocks.FARMLAND.defaultBlockState().setValue(FarmlandBlock.MOISTURE, 0);
        h.setBlock(p, dry);
        RainCloud.wet(h.getLevel(), h.absoluteVec(new Vec3(5.5, 2.9375, 4.5)), false);
        check(h, h.getBlockState(p) == dry, "told not to, it should wet nothing");
        RainCloud.wet(h.getLevel(), h.absoluteVec(new Vec3(5.5, 2.9375, 4.5)), true);
        check(h, h.getBlockState(p).getValue(FarmlandBlock.MOISTURE) == FarmlandBlock.MAX_MOISTURE, "and above ground it should");
        h.succeed();
    }

    private static void zombie(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        roof(h);
        Makeshift m = put(h, 6.5, 4.5, WOOL);
        owned(m);
        Stamps.mark(m, Mark.RAIN);
        Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new Vec3(6.5, 3, 4.5));
        z.igniteForTicks(400);
        h.onEachTick(() -> {
            z.setPos(m.position());
            z.setHealth(z.getMaxHealth());
        });
        h.runAfterDelay(60, () -> {
            check(h, RainCloud.over(m) != null && RainCloud.over(m).distanceTo(z.position()) < 0.5, "it should be under the cloud");
            check(h, z.isOnFire(), "and burning yet");
            h.succeed();
        });
    }

    // ---- Being led ----

    private static void leaders(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift one = put(h, 3.5, 4.5, WOOL), two = put(h, 5.5, 4.5, WOOL), led = put(h, 7.5, 4.5, WOOL), strangers = put(h, 9.5, 4.5, WOOL), wild = put(h, 11.5, 4.5, WOOL);
        owned(one, two, led);
        owned(strangers);
        Vec3 to = h.absoluteVec(new Vec3(12.5, 3, 4.5));
        h.runAfterDelay(3, () -> {
            check(h, Herds.lead(one, led, to, 200) && Herds.led(led) && Herds.leader(led) == one, "it should be led");
            check(h, !Herds.lead(two, led, to, 200) && Herds.leader(led) == one, "by one at a time");
            check(h, Herds.lead(one, led, to, 200), "who can lead it on");
            check(h, !Herds.lead(one, strangers, to, 200) && !Herds.lead(one, wild, to, 200) && !Herds.lead(wild, strangers, to, 200), "and only by one of its own owner's");
            check(h, !Herds.lead(two, one, to, 200) && !Herds.lead(led, two, to, 200), "nor does anyone lead a leader, nor whoever is led lead");
            Herds.free(led);
            check(h, !Herds.led(led) && Herds.lead(two, led, to, 200), "let go, another can lead it");
            Herds.free(led);
        });
        // The one who leads it is gone.
        h.runAfterDelay(20, () -> check(h, Herds.lead(one, led, to, 200), "it should be led again"));
        h.runAfterDelay(25, () -> one.discard());
        h.runAfterDelay(30, () -> {
            check(h, !Herds.led(led), "with nobody to lead it, it isn't led");
            h.succeed();
        });
    }

    private static void leftAlone(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 3.5, 4.5, WOOL), sleeps = put(h, 5.5, 2.5, WOOL), sits = put(h, 7.5, 4.5, WOOL), plays = put(h, 9.5, 6.5, WOOL), up = put(h, 13.5, 2.5, WOOL);
        owned(m, sleeps, sits, plays, up);
        Vec3 to = h.absoluteVec(new Vec3(12.5, 3, 4.5));
        Crew crew = Crew.call(h.getLevel(), 1, h.absoluteVec(new Vec3(13.5, 3, 5.5)), 0);
        h.runAfterDelay(3, () -> {
            sleeps.act(LifeActs.SLEEP);
            sits.sits(true);
            plays.notes.put("heads.on", true);
            // As if one of a crew could be somebody's.
            crew.members.forEach(c -> c.owner = m.owner);
            for (Makeshift o : List.of(sleeps, sits, plays, crew.members.getFirst())) check(h, !Herds.lead(m, o, to, 100) && !Herds.led(o), "it shouldn't be led about, doing " + o.act());
            check(h, Herds.others(m, 16).equals(List.of(up)), "only the one up and about should be, and there are " + Herds.others(m, 16).size());
            crew.members.forEach(c -> c.owner = null);
            plays.notes.remove("heads.on");
            check(h, Herds.lead(m, up, to, 100), "that one should");
        });
        h.runAfterDelay(8, () -> up.sits(true));
        h.runAfterDelay(12, () -> {
            check(h, !Herds.led(up), "told to sit, it is let go");
            crew.members.forEach(Entity::discard);
            h.succeed();
        });
    }

    private static void ends(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 3.5, 4.5, WOOL), o = put(h, 5.5, 4.5, WOOL);
        owned(m, o);
        Vec3 home = o.home = o.position();
        int[] led = new int[1];
        boolean[] went = new boolean[1];
        // Led on and on, there and back, for as long as it will have it.
        h.onEachTick(() -> {
            if (h.getTick() < 3) return;
            boolean lets = Herds.lead(m, o, h.absoluteVec(new Vec3(h.getTick() / 120 % 2 == 0 ? 12.5 : 6.5, 3, 4.5)), 600);
            if (lets) led[0]++;
            went[0] |= at(h, o).x > 11;
            check(h, h.getTick() > 600 || lets, "it should be led till then");
        });
        h.runAfterDelay(700, () -> {
            check(h, went[0], "it should have gone where it was led");
            check(h, led[0] <= Herds.LONGEST + 1 && !Herds.led(o), "it should be let go in thirty seconds, and it was led for " + led[0]);
            check(h, o.home.distanceTo(home) < 0.01, "and its home should be what it was, and is " + h.relativeVec(o.home));
            h.succeed();
        });
    }

    private static void looks(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 3.5, 4.5, WOOL);
        owned(m);
        List<Long> looked = new ArrayList<>(), asked = new ArrayList<>();
        h.onEachTick(() -> {
            if (Looking.round(m)) looked.add(h.getTick());
            if (Looking.asks(m)) asked.add(h.getTick());
        });
        h.runAfterDelay(230, () -> {
            check(h, looked.size() >= 2 && looked.size() <= 3, "it should look round once in a hundred ticks, and did at " + looked);
            for (int i = 1; i < looked.size(); i++) check(h, looked.get(i) - looked.get(i - 1) >= Looking.EVERY, "no sooner");
            for (int i = Looking.WAYS; i < asked.size(); i++) check(h, asked.get(i) - asked.get(i - Looking.WAYS) >= Looking.EVERY, "it should ask the way three times in a hundred ticks, and did at " + asked);
            check(h, asked.size() >= 6, "and be let ask again after that");
            h.succeed();
        });
    }

    // ---- Room for its habit and its moves ----

    private static final int ACTS = 200;

    private static void share(GameTestHelper h, long seed, Mark mark, int learned) {
        yard(h, Blocks.GRASS_BLOCK);
        fire(h, 12, 4);
        Makeshift m = put(h, 5.5, 4.5, WOOL);
        owned(m);
        m.stays = false;
        m.getRandom().setSeed(seed);
        m.born(0, (int) (seed % Makeshift.HABITS));
        Stamps.mark(m, mark);
        for (int i = 0; i < learned; i++) Records.of(m).learned |= Move.values()[Move.STOMP.ordinal() + i].bit;
        m.learned(Records.of(m).learned);
        int[] all = new int[2], was = new int[1];
        h.onEachTick(() -> {
            int act = m.act();
            boolean began = act != was[0] || m.into(0) == 0;
            was[0] = act;
            if (!began || all[0] >= ACTS) return;
            boolean habit = Habits.habitual(act);
            if (!habit && Move.ofAct(act) == null && act != PlayActs.TAPS_BROW) return;
            all[0]++;
            if (habit) all[1]++;
        });
        h.succeedWhen(() -> {
            check(h, all[0] >= ACTS, "it should have done " + ACTS + " small things by now, and did " + all[0]);
            org.slf4j.LoggerFactory.getLogger("makeshift").info("Marked {} with {} learned, {} of {} small things were its habit, in {} ticks", mark, learned, all[1], all[0], h.getTick());
            if (all[1] * 3 < all[0]) h.fail(Component.literal("at least a third should be its habit, and " + all[1] + " of " + all[0] + " were"));
        });
    }

    private static void owns(GameTestHelper h, ServerPlayer p, Makeshift m) {
        Record r = Records.of(m);
        h.runAfterDelay(2, () -> {
            m.owner = r.owner = p.getUUID();
            r.settled = true;
            r.home = GlobalPos.of(m.level().dimension(), m.blockPosition());
        });
    }

    private static void often(GameTestHelper h, Mark mark) {
        yard(h, Blocks.GRASS_BLOCK);
        pond(h, 12, 2, 15, 6, 1);
        fire(h, 10, 6);
        h.setBlock(new BlockPos(4, 3, 6), Blocks.POPPY);
        ServerPlayer p = someone(h, 2.5, 1.5);
        Makeshift m = put(h, 6.5, 4.5, WOOL), other = put(h, 9.5, 4.5, COPPER);
        owns(h, p, m);
        owns(h, p, other);
        Learning.learn(m, Move.STOMP);
        Stamps.mark(m, mark);
        List<Move> all = List.of(Move.HOP, Move.of(mark), Move.STOMP);
        long[] last = new long[3];
        int[] most = new int[3], wants = new int[1];
        List<String> did = new ArrayList<>();
        int[] was = {-1};
        h.onEachTick(() -> {
            if (m.act() != was[0]) did.add(h.getTick() + ":" + (was[0] = m.act()));
            if (MarksOneActs.LENGTHS.containsKey(m.act())) wants[0]++;
            // Two of them may take to playing Heads, and a game of theirs is no time left empty.
            if (m.act() >= 70 && m.act() < 100) for (int i = 0; i < 3; i++) last[i]++;
            for (int i = 0; i < 3; i++) if (m.act() == all.get(i).act && m.into(0) == 0) {
                most[i] = (int) Math.max(most[i], h.getTick() - last[i]);
                last[i] = h.getTick();
            }
        });
        h.runAfterDelay(1780, () -> {
            for (int i = 0; i < 3; i++) most[i] = (int) Math.max(most[i], h.getTick() - last[i]);
            org.slf4j.LoggerFactory.getLogger("makeshift").info("Marked {}, it left at most {} ticks between its {}, and was seen at what it wants for {}", mark, Arrays.toString(most), all, wants[0]);
            check(h, most[0] <= 640 && most[1] <= 640, "its own moves should come round in half a minute, and took " + Arrays.toString(most) + ": " + did);
            check(h, most[2] < 1780, "it should find room for what it has learned too");
            check(h, wants[0] > 0 || mark == Mark.RAIN, "and for what its mark wants: " + did);
            gone(h, p);
            h.succeed();
        });
    }

    /** Whatever its mark has it doing, its owner going to bed comes first, and whoever it was leading is let go. */
    private static void givesWay(GameTestHelper h, Mark mark) {
        yard(h, Blocks.GRASS_BLOCK);
        pond(h, 12, 2, 15, 6, 1);
        fire(h, 10, 6);
        h.setBlock(new BlockPos(4, 3, 6), Blocks.POPPY);
        ServerPlayer p = someone(h, 2.5, 1.5);
        Makeshift m = put(h, 6.5, 4.5, WOOL), other = put(h, 8.5, 4.5, WOOD);
        owns(h, p, m);
        owns(h, p, other);
        Stamps.mark(m, mark);
        h.runAfterDelay(20, () -> now(m));
        h.runAfterDelay(150, () -> {
            p.setPose(net.minecraft.world.entity.Pose.SLEEPING);
            p.setSleepingPos(p.blockPosition());
        });
        h.runAfterDelay(400, () -> {
            check(h, m.act() == LifeActs.SLEEP && other.act() == LifeActs.SLEEP, "both should sleep when their owner does, and are doing " + m.act() + " and " + other.act());
            check(h, !Herds.led(other) && !Herds.led(m), "and nobody should be led");
            p.clearSleepingPos();
            gone(h, p);
            h.succeed();
        });
    }
}
