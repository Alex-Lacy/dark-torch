package darktorch.garden.makeshift.life.abyss;

import static darktorch.garden.makeshift.life.LifeTests.WOOL;
import static darktorch.garden.makeshift.life.LifeTests.check;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Keepsakes;
import darktorch.abyss.Slabs;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.life.Arrivals;
import darktorch.garden.makeshift.life.Bodies;
import darktorch.garden.makeshift.life.Country;
import darktorch.garden.makeshift.life.Hands;
import darktorch.garden.makeshift.life.LifeActs;
import darktorch.garden.makeshift.life.LifeTests;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.life.SomebodyItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** That each floor's somebody is where they should be and nowhere they shouldn't, that nobody is ever left where they can't be reached, and that the three blocks in Keter come once and unseen. In the Abyss's own ground. Only on a test server. */
public final class FloorTests {
    private FloorTests() {}

    static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer()) return;
        for (Country who : new Country[] {Country.CHOKMAH, Country.CHESED, Country.GEVURAH, Country.TIFERET, Country.YESOD}) add(event, who.name().toLowerCase(Locale.ROOT) + "_by_a_camps_lamp", 200, h -> camp(h, who));
        add(event, "no_other_lamp_calls_anybody", 100, FloorTests::otherLamps);
        add(event, "binah_on_the_shore", 200, FloorTests::shore);
        add(event, "binah_never_by_a_grave_or_a_mourner", 100, FloorTests::graves);
        add(event, "woken_and_taken_along_as_on_the_first_morning", 600, FloorTests::along);
        add(event, "forgotten_at_64_blocks_and_called_again", 300, FloorTests::forgotten);
        add(event, "lost_before_it_was_put_down_comes_to_the_bed", 700, FloorTests::toBed);
        add(event, "lost_with_no_bed_comes_to_where_the_world_begins", 300, FloorTests::toSpawn);
        add(event, "keter_once_and_unseen", 200, FloorTests::keter);
        add(event, "where_each_of_them_is", 200, FloorTests::where);
        add(event, "only_an_operator_can_call_one_again", 100, FloorTests::commands);
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        LifeTests.add(event, "floors_" + name, ticks, body);
    }

    // ---- Setting it up ----

    /** How many of each floor's camps are looked at. Each takes some seconds to be made. */
    private static final int CAMPS = 2;

    /** Somebody in the Abyss's own dimension, over the middle of an island. */
    private static ServerPlayer visitor(GameTestHelper h, ServerLevel abyss, Vec3 by, double least, double most) {
        ServerPlayer p = LifeTests.player(h, 4.5, 2.5);
        stand(h, p, abyss, by, least, most);
        return p;
    }

    /** On solid ground, so far from something, turned to it. */
    private static void stand(GameTestHelper h, ServerPlayer p, ServerLevel abyss, Vec3 by, double least, double most) {
        ready(abyss, by);
        BlockPos at = FloorCommands.ground(abyss, by, least, most);
        check(h, at != null, "there should be ground to stand on by " + by);
        Vec3 stands = Vec3.atBottomCenterOf(at);
        StagedAbyss.put(p, abyss, stands, Living.towards(stands, by));
    }

    /** Makes the ground there: enough for a camp, and on Binah for as far as graves are looked for. */
    private static void ready(ServerLevel abyss, Vec3 at) {
        int cx = (int) Math.floor(at.x) >> 4, cz = (int) Math.floor(at.z) >> 4, wide = Floors.floor(abyss, at) == AbyssMap.BINAH ? 3 : 2;
        for (int x = -wide; x <= wide; x++) for (int z = -wide; z <= wide; z++) abyss.getChunk(cx + x, cz + z);
    }

    private static List<AbyssMap.Island> islands(AbyssMap map, int floor, Predicate<AbyssMap.Island> which, int most) {
        for (int reach = 600; reach <= 9600; reach *= 2) {
            var all = map.islands(floor, -reach, -reach, reach, reach, Slabs.MIN_Y, Slabs.MAX_Y).stream().filter(which).sorted(Comparator.comparingDouble(i -> Math.hypot(i.x(), i.z()))).limit(most).toList();
            if (all.size() == most) return all;
        }
        return List.of();
    }

    private static BlockPos lamp(GameTestHelper h, ServerLevel abyss, AbyssMap.Island camp) {
        Vec3 middle = Lands.middle(camp);
        ready(abyss, middle);
        BlockPos at = CampLamp.lamp(abyss, AbyssLight.map(abyss), camp.slab(), middle);
        check(h, at != null, "the camp at " + middle + " should have a lamp burning");
        return at;
    }

    private static void gone(GameTestHelper h, ServerPlayer p) {
        MinecraftServer server = h.getLevel().getServer();
        for (Record r : List.copyOf(Records.book(server).everybody())) if (r.owner == null && p.getUUID().equals(r.meant)) Floors.forget(server, r);
        Shore.clear();
        LifeTests.done(h, p);
    }

    private static void stands(GameTestHelper h, ServerPlayer p, ServerLevel in, Country who, Record r) {
        check(h, r != null && r.owner == null && !r.woken && p.getUUID().equals(r.meant), "somebody of " + who + "'s should be there asleep, come for them");
        check(h, r.dots == who.ordinal() && r.habit == Arrivals.habit(p.getUUID(), who.ordinal()), "it should have the dots and the habit that are its own");
        for (int i = 0; i < 3; i++) check(h, r.blocks[i] == who.wears(i) && Family.fits(r.blocks[i]), who + " should wear what is worn there, and wears " + r.blocks[i]);
        Makeshift m = Bodies.body(r.id);
        check(h, m != null && m.level() == in && m.act() == LifeActs.STACK, "it should be standing on that floor, shut-eyed");
        BlockPos at = m.blockPosition();
        check(h, in.getBlockState(at.below()).isFaceSturdy(in, at.below(), Direction.UP) && Bodies.open(in, at) && Bodies.open(in, at.above()) && Bodies.open(in, at.above(2)), "it should have ground under it and room for three blocks");
    }

    // ---- Where each is ----

    private static void camp(GameTestHelper h, Country who) {
        ServerLevel abyss = StagedAbyss.ticking(h);
        AbyssMap map = AbyssLight.map(abyss);
        List<AbyssMap.Island> camps = islands(map, Floors.floor(who), i -> i.kind() == AbyssMap.Kind.CAMP, CAMPS);
        check(h, camps.size() == CAMPS, "the floor should have camps");
        ServerPlayer p = visitor(h, abyss, Lands.middle(camps.getFirst()), 10, 16);
        check(h, Floors.floor(p.level(), p.position()) == Floors.floor(who), "they should be on the floor they were sent to");
        // Every one of a few camps must have room, whichever is found first.
        for (AbyssMap.Island camp : camps) {
            BlockPos lamp = lamp(h, abyss, camp), at = CampLamp.spot(p, lamp, who);
            check(h, at != null, "there should be room by the lamp at " + lamp);
            rightly(h, who, lamp, at);
        }
        BlockPos lamp = lamp(h, abyss, camps.getFirst());
        Floors.look(p);
        check(h, Arrivals.from(p, who) == null, "nobody should come while the lamp is " + p.position().distanceTo(Vec3.atCenterOf(lamp)) + " away");
        stand(h, p, abyss, Vec3.atCenterOf(lamp), 6, 7.4);
        // Nobody is told to look: it is done once a second.
        h.runAfterDelay(45, () -> {
            Record r = Arrivals.from(p, who);
            stands(h, p, abyss, who, r);
            BlockPos at = Bodies.body(r.id).blockPosition();
            rightly(h, who, lamp, at);
            Floors.look(p);
            check(h, Records.book(h.getLevel().getServer()).everybody().stream().filter(o -> p.getUUID().equals(o.meant)).count() == 1, "there should be one, and no more come of looking again");
            gone(h, p);
        });
    }

    private static void rightly(GameTestHelper h, Country who, BlockPos lamp, BlockPos at) {
        int x = Math.abs(at.getX() - lamp.getX()), z = Math.abs(at.getZ() - lamp.getZ());
        double far = Math.hypot(x, z);
        if (who == Country.GEVURAH) check(h, far >= 5 && far <= 6 && Math.max(x, z) > 4, "it should be between the cage and the wall, and is " + x + ", " + z + " from the lamp");
        else check(h, far >= 2 && far <= 4, "it should be 2 to 4 blocks from the lamp, and is " + far);
    }

    private static void otherLamps(GameTestHelper h) {
        ServerLevel abyss = StagedAbyss.ticking(h);
        AbyssMap map = AbyssLight.map(abyss);
        AbyssMap.Island plain = islands(map, AbyssMap.CHOKMAH, i -> i.kind() == AbyssMap.Kind.DUST && i.form() == AbyssMap.Form.PLAIN && i.find() < 0 && i.r() > 16, 1).getFirst();
        ServerPlayer p = visitor(h, abyss, Lands.middle(plain), 3, 9);
        BlockPos lamp = p.blockPosition().above(4);
        BlockState was = abyss.getBlockState(lamp);
        abyss.setBlock(lamp, AbyssBlocks.VIGIL_LAMP.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        Floors.look(p);
        check(h, Arrivals.from(p, Country.CHOKMAH) == null, "a lamp that isn't a camp's should call nobody");
        abyss.setBlock(lamp, was, Block.UPDATE_CLIENTS);
        // Nor does a camp's on a floor where nobody is.
        for (int floor : new int[] {AbyssMap.KETER, AbyssMap.DAAT, AbyssMap.NETZACH, AbyssMap.HOD, AbyssMap.FALL, AbyssMap.MALKUTH}) check(h, Floors.of(floor) == null, "nobody should be on floor " + floor);
        for (Country c : Country.values()) check(h, c.ordinal() < 6 == (Floors.floor(c) == Floors.NOWHERE), c + " should be " + (c.ordinal() < 6 ? "no" : "a") + " floor's");
        gone(h, p);
    }

    private static AbyssMap.Island beach(GameTestHelper h, AbyssMap map, ServerPlayer p) {
        AbyssMap.Island i = FloorCommands.nearest(map, AbyssMap.BINAH, p);
        check(h, i != null, "Binah should have a shore");
        return i;
    }

    private static void shore(GameTestHelper h) {
        ServerLevel abyss = StagedAbyss.ticking(h);
        AbyssMap map = AbyssLight.map(abyss);
        ServerPlayer p = LifeTests.player(h, 4.5, 2.5);
        stand(h, p, abyss, Lands.middle(beach(h, map, p)), 0, 9);
        check(h, Shore.shore(map, p.position()), "they should be on the shore");
        List<BlockPos> own = Shore.graves(abyss, p.blockPosition(), 32);
        check(h, own != null && own.isEmpty(), "this piece of it should have no graves of its own");
        // Their own headstone, just within reach of anywhere it could stand.
        BlockPos grave = p.blockPosition().offset(15, 6, 0);
        abyss.setBlock(grave, Keepsakes.OWN_HEADSTONE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        Floors.look(p);
        check(h, Arrivals.from(p, Country.BINAH) == null, "nobody should come within 24 blocks of a headstone");
        abyss.setBlock(grave, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        Floors.look(p);
        check(h, Arrivals.from(p, Country.BINAH) == null, "nowhere should be looked for again so soon");
        Shore.clear();
        p.setOnGround(false);
        Floors.look(p);
        check(h, Arrivals.from(p, Country.BINAH) == null, "nobody should come to someone falling past");
        p.setOnGround(true);
        Floors.look(p);
        Record r = Arrivals.from(p, Country.BINAH);
        stands(h, p, abyss, Country.BINAH, r);
        Makeshift m = Bodies.body(r.id);
        double far = m.position().subtract(p.position()).horizontalDistance();
        check(h, far >= 5 && far <= 8 && p.hasLineOfSight(m), "it should be 5 to 8 blocks off in plain sight, and is " + far);
        gone(h, p);
    }

    private static void graves(GameTestHelper h) {
        ServerLevel abyss = StagedAbyss.ticking(h);
        AbyssMap map = AbyssLight.map(abyss);
        ServerPlayer p = LifeTests.player(h, 4.5, 2.5);
        for (Predicate<AbyssMap.Island> which : List.<Predicate<AbyssMap.Island>>of(i -> i.kind() == AbyssMap.Kind.GRAVEYARD, i -> i.kind() == AbyssMap.Kind.WEEPING && i.form() == AbyssMap.Form.PLAIN, i -> i.kind() == AbyssMap.Kind.NIGHT && Shore.mourned(i))) {
            AbyssMap.Island i = islands(map, AbyssMap.BINAH, which, 1).getFirst();
            stand(h, p, abyss, Lands.middle(i), 0, 14);
            check(h, Lands.on(i, p.position()) && Shore.mourned(i), "they should be on that island");
            BlockPos at = Shore.spot(p, map);
            check(h, at == null || !Lands.on(i, Vec3.atBottomCenterOf(at)), "nobody should stand on an island of " + i.kind() + ", and would at " + at);
        }
        gone(h, p);
    }

    // ---- Theirs, and never left behind ----

    /** Stands them by a camp's lamp, and has its somebody come. */
    private static Record called(GameTestHelper h, ServerPlayer p, ServerLevel abyss, Country who, BlockPos lamp) {
        stand(h, p, abyss, Vec3.atCenterOf(lamp), 6, 7.4);
        Floors.look(p);
        Record r = Arrivals.from(p, who);
        check(h, r != null, "the lamp should call somebody");
        return r;
    }

    private static BlockPos firstLamp(GameTestHelper h, ServerLevel abyss, Country who) {
        return lamp(h, abyss, islands(AbyssLight.map(abyss), Floors.floor(who), i -> i.kind() == AbyssMap.Kind.CAMP, 1).getFirst());
    }

    private static void swap(ServerPlayer p, Makeshift m) {
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(WOOL));
        new Hands().use(m, p, InteractionHand.MAIN_HAND, Makeshift.BELLY);
    }

    private static void along(GameTestHelper h) {
        ServerLevel abyss = StagedAbyss.ticking(h);
        BlockPos lamp = firstLamp(h, abyss, Country.TIFERET);
        ServerPlayer p = LifeTests.player(h, 4.5, 2.5);
        Record r = called(h, p, abyss, Country.TIFERET, lamp);
        Makeshift m = Bodies.body(r.id);
        h.runAfterDelay(40, () -> {
            check(h, !r.woken, "it should wait");
            StagedAbyss.put(p, abyss, m.position().add(0, 0, 1.5), 180);
        });
        h.runAfterDelay(60, () -> check(h, r.woken && m.act() == LifeActs.WAKE && (Records.finds(abyss, p.getUUID()).met >> Country.TIFERET.ordinal() & 1) == 1, "it should be waking, met, and is doing " + m.act()));
        // It may have thrown them its head by then, and nothing is swapped while it is off.
        h.onEachTick(() -> {
            if (r.owner == null && h.getTick() > 150 && h.getTick() < 500 && !m.headOut()) swap(p, m);
        });
        h.runAfterDelay(500, () -> {
            check(h, p.getUUID().equals(r.owner) && !r.settled && LifeTests.count(p, AbyssBlocks.HEARTWOOD_LOG.get()) == 1, "the first swap should make it theirs");
            // Down off that floor altogether.
            StagedAbyss.put(p, h.getLevel(), h.absoluteVec(new Vec3(4.5, 3, 2.5)), 0);
        });
        h.runAfterDelay(560, () -> {
            check(h, r.state == Record.POCKETED && SomebodyItem.carries(p, r) && Bodies.body(r.id) == null, "it should have gone along with them");
            check(h, LifeTests.count(p, AbyssBlocks.GILT_MARBLE.get()) == 2 && LifeTests.count(p, WOOL) == 1, "with its blocks, each once");
            gone(h, p);
        });
    }

    private static void forgotten(GameTestHelper h) {
        ServerLevel abyss = StagedAbyss.ticking(h);
        BlockPos lamp = firstLamp(h, abyss, Country.CHESED);
        ServerPlayer p = LifeTests.player(h, 4.5, 2.5);
        Record r = called(h, p, abyss, Country.CHESED, lamp);
        Makeshift m = Bodies.body(r.id);
        StagedAbyss.put(p, abyss, m.position().add(0, 63, 0), 0);
        h.runAfterDelay(45, () -> {
            check(h, Arrivals.from(p, Country.CHESED) == r, "63 blocks off, it should still be waiting for them");
            StagedAbyss.put(p, abyss, m.position().add(0, 65, 0), 0);
        });
        h.runAfterDelay(90, () -> {
            check(h, Arrivals.from(p, Country.CHESED) == null && m.isRemoved() && Records.get(abyss, r.id) == null, "65 blocks off, it should be as if it had never come");
            Record again = called(h, p, abyss, Country.CHESED, lamp);
            check(h, !again.id.equals(r.id) && again.dots == r.dots && again.habit == r.habit, "the next lamp should call it again, and it should be the same somebody");
            // Gone home without it. One that is theirs is never forgotten.
            again.woken = true;
            swap(p, Bodies.body(again.id));
            StagedAbyss.put(p, h.getLevel(), h.absoluteVec(new Vec3(4.5, 3, 2.5)), 0);
            Floors.forgets(h.getLevel().getServer());
            check(h, Arrivals.from(p, Country.CHESED) == again, "one that is theirs should be kept");
            again.owner = null;
            Floors.forgets(h.getLevel().getServer());
            check(h, Arrivals.from(p, Country.CHESED) == null, "in another world altogether, one that isn't should be forgotten");
            gone(h, p);
        });
    }

    /** One that is theirs, folded up in their pack, that has never been put down and was found on a floor. */
    private static Record inThePack(GameTestHelper h, ServerPlayer p, ServerLevel abyss, Country who) {
        Record r = called(h, p, abyss, who, firstLamp(h, abyss, who));
        Makeshift m = Bodies.body(r.id);
        r.woken = true;
        swap(p, m);
        Hands.pocket(m, p);
        check(h, r.state == Record.POCKETED && !r.settled && r.home.dimension() == Abyss.LEVEL && SomebodyItem.carries(p, r), "it should be in the pack, with no home but where it was found");
        return r;
    }

    private static void toBed(GameTestHelper h) {
        ServerLevel abyss = StagedAbyss.ticking(h);
        LifeTests.floor(h);
        ServerPlayer p = LifeTests.player(h, 4.5, 2.5);
        BlockPos bed = h.absolutePos(new BlockPos(12, 3, 4));
        h.setBlock(new BlockPos(12, 3, 4), Blocks.STONE);
        p.setRespawnPosition(new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(h.getLevel().dimension(), bed, 0, 0), false), false);
        Record r = inThePack(h, p, abyss, Country.YESOD);
        ItemStack lost = SomebodyItem.of(r);
        h.runAfterDelay(20 * (Bodies.PATIENCE + 3), () -> {
            check(h, r.state == Record.POCKETED, "in the pack it should stay there, wherever they are");
            p.getInventory().clearContent();
        });
        h.runAfterDelay(20 * (2 * Bodies.PATIENCE + 6), () -> {
            check(h, r.state == Record.BARE && r.size() == 0 && r.home.pos().equals(bed) && r.home.dimension() == h.getLevel().dimension(), "lost on a floor, it should have come home bare to their bed, and home is " + r.home);
            check(h, Bodies.body(r.id) == null, "nobody is there yet to see it");
            Vec3 at = h.absoluteVec(new Vec3(4.5, 3, 2.5));
            StagedAbyss.put(p, h.getLevel(), at, 0);
        });
        h.runAfterDelay(20 * (2 * Bodies.PATIENCE + 9), () -> {
            Makeshift m = Bodies.body(r.id);
            check(h, m != null && m.act() == LifeActs.BARE && m.blockPosition().distManhattan(bed) <= 3 && LifeTests.bodies(h, r) == 1, "they should find its dots sitting by the bed");
            p.setItemInHand(InteractionHand.MAIN_HAND, lost);
            LifeTests.use(h, p, new BlockPos(6, 2, 4));
            check(h, LifeTests.bodies(h, r) == 1 && !p.getMainHandItem().isEmpty(), "and the old item should do nothing");
            // They walk off, and it stays where it lives.
            Vec3 off = h.absoluteVec(new Vec3(1.5, 3, 2.5));
            StagedAbyss.put(p, h.getLevel(), off, 0);
        });
        h.runAfterDelay(20 * (2 * Bodies.PATIENCE + 9) + 100, () -> {
            check(h, r.state == Record.BARE && Bodies.body(r.id) != null, "it should have stayed by the bed");
            gone(h, p);
        });
    }

    private static void toSpawn(GameTestHelper h) {
        ServerLevel abyss = StagedAbyss.ticking(h);
        ServerPlayer p = LifeTests.player(h, 4.5, 2.5);
        Record r = inThePack(h, p, abyss, Country.GEVURAH);
        p.getInventory().clearContent();
        h.runAfterDelay(20 * (Bodies.PATIENCE + 3), () -> {
            check(h, r.state == Record.BARE && r.home.equals(h.getLevel().getServer().getRespawnData().globalPos()), "with no bed, it should have come to where the world begins, and home is " + r.home);
            gone(h, p);
        });
    }

    // ---- Keter ----

    private static void keter(GameTestHelper h) {
        ServerLevel abyss = StagedAbyss.ticking(h);
        AbyssMap map = AbyssLight.map(abyss);
        MinecraftServer server = h.getLevel().getServer();
        AbyssMap.Island ring = islands(map, AbyssMap.KETER, i -> i.kind() == AbyssMap.Kind.ARRIVAL, 1).getFirst();
        KeterStack.Kept kept = KeterStack.Kept.of(server);
        kept.stands(true);
        ServerPlayer p = visitor(h, abyss, Lands.middle(ring), 8, 12), other = LifeTests.player(h, 6.5, 2.5);
        check(h, Floors.floor(abyss, p.position()) == AbyssMap.KETER, "they should be in Keter");
        // Somebody else, twelve blocks behind them and looking the same way, sees all there is behind them.
        Vec3 back = p.getViewVector(1).multiply(1, 0, 1).normalize().scale(-12);
        StagedAbyss.put(other, abyss, p.position().add(back), p.getYRot());
        kept.stands(false);
        Floors.look(p);
        check(h, !kept.stands(), "they shouldn't be put there before anyone's eyes");
        StagedAbyss.put(other, h.getLevel(), h.absoluteVec(new Vec3(6.5, 3, 2.5)), 0);
        p.setOnGround(false);
        Floors.look(p);
        check(h, !kept.stands(), "nor before anybody stands there");
        p.setOnGround(true);
        // Whichever way they look, it is never where they are looking.
        float was = p.getYRot();
        int places = 0;
        for (int turn = 0; turn < 360; turn += 30) {
            StagedAbyss.put(p, abyss, p.position(), turn);
            BlockPos would = KeterStack.spot(p, map);
            if (would == null) continue;
            places++;
            for (int i = 0; i < 3; i++) check(h, Vec3.atCenterOf(would.above(i)).subtract(p.getEyePosition()).dot(p.getViewVector(1)) < 0, "turned to " + turn + ", they would see it come at " + would);
        }
        check(h, places > 0, "there should be room somewhere behind them");
        StagedAbyss.put(p, abyss, p.position(), was);
        // The ground is of the same three.
        List<BlockPos> ground = stacks(abyss, p);
        Floors.look(p);
        List<BlockPos> all = new ArrayList<>(stacks(abyss, p));
        all.removeAll(ground);
        check(h, kept.stands() && all.size() == 1, "there should be three blocks, once, and there are " + all.size() + ", and " + kept.stands());
        BlockPos at = all.getFirst();
        double far = Vec3.atBottomCenterOf(at).subtract(p.position()).horizontalDistance(), out = Vec3.atBottomCenterOf(at).subtract(Lands.middle(ring)).horizontalDistance();
        check(h, far >= 4 && far <= 6 && out >= 6, "they should be 4 to 6 blocks off and clear of the ring, and are " + far + " and " + out);
        Vec3 way = Vec3.atCenterOf(at).subtract(p.getEyePosition());
        check(h, way.dot(p.getViewVector(1)) < 0, "they should be behind whoever came");
        for (BlockState b : KeterStack.blocks()) check(h, Family.fits(b) && Family.fits(new ItemStack(b.getBlock())), "dots should take " + b);
        // Kept with the world.
        var ops = abyss.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        check(h, KeterStack.Kept.CODEC.parse(ops, KeterStack.Kept.CODEC.encodeStart(ops, kept).getOrThrow()).getOrThrow().stands(), "it should be remembered that they were put there");
        h.runAfterDelay(30, () -> {
            check(h, stacks(abyss, p).size() == ground.size() + 1, "they should still stand");
            for (int i = 0; i < 3; i++) abyss.setBlock(at.above(i), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        });
        h.runAfterDelay(80, () -> {
            check(h, stacks(abyss, p).equals(ground), "taken away, they should never be put back");
            server.getPlayerList().remove(other);
            gone(h, p);
        });
    }

    private static List<BlockPos> stacks(ServerLevel level, ServerPlayer p) {
        BlockState[] blocks = KeterStack.blocks();
        return BlockPos.betweenClosedStream(p.blockPosition().offset(-10, -6, -10), p.blockPosition().offset(10, 6, 10)).filter(q -> {
            for (int i = 0; i < 3; i++) if (!level.getBlockState(q.above(i)).is(blocks[i].getBlock())) return false;
            return true;
        }).map(BlockPos::immutable).toList();
    }

    // ---- Where they are ----

    private static Floors.Whereabouts of(GameTestHelper h, ServerPlayer p, Record r) {
        var all = Floors.where(p).stream().filter(w -> w.id().equals(r.id)).toList();
        check(h, all.size() == 1 && all.getFirst().dots() == r.dots, "it should be told of once, and is " + all.size() + " times");
        return all.getFirst();
    }

    private static void where(GameTestHelper h) {
        ServerLevel abyss = StagedAbyss.ticking(h);
        LifeTests.floor(h);
        ServerPlayer p = LifeTests.player(h, 4.5, 2.5);
        Makeshift about = LifeTests.standing(h, p, 9.5, 4.5, WOOL, WOOL, WOOL);
        Record at = Records.of(about), pack = LifeTests.held(h, p);
        var one = of(h, p, at);
        check(h, one.dimension() == h.getLevel().dimension() && one.at().equals(about.position()) && one.floor() == Floors.NOWHERE, "one that is up should be where its body is");
        var two = of(h, p, pack);
        check(h, two.at() == null && two.dimension() == h.getLevel().dimension(), "one in the pack should be nowhere but on them");
        Record wild = called(h, p, abyss, Country.CHOKMAH, firstLamp(h, abyss, Country.CHOKMAH));
        check(h, Floors.where(p).stream().noneMatch(w -> w.id().equals(wild.id)), "one they haven't met yet should be a surprise");
        wild.woken = true;
        var three = of(h, p, wild);
        check(h, three.dimension() == Abyss.LEVEL && three.floor() == AbyssMap.CHOKMAH && three.at() != null, "one on a floor should say which");
        check(h, of(h, p, pack).floor() == AbyssMap.CHOKMAH && of(h, p, pack).at() == null, "and the one in the pack is on it with them");
        check(h, of(h, p, at).floor() == Floors.NOWHERE, "and the one at home isn't");
        // Its body is gone while nobody is near: it is at home.
        at.home = net.minecraft.core.GlobalPos.of(Abyss.LEVEL, new BlockPos((int) Slabs.realX(AbyssMap.YESOD, 5), 100, (int) Slabs.realZ(AbyssMap.YESOD, 5)));
        about.discard();
        check(h, of(h, p, at).floor() == AbyssMap.YESOD && of(h, p, at).at().equals(Vec3.atBottomCenterOf(at.home.pos())), "one with no body just now should be at home");
        gone(h, p);
    }

    private static void commands(GameTestHelper h) {
        ServerLevel abyss = StagedAbyss.ticking(h);
        ServerPlayer p = LifeTests.player(h, 4.5, 2.5);
        Record first = called(h, p, abyss, Country.TIFERET, firstLamp(h, abyss, Country.TIFERET));
        String command = "darktorch garden_makeshift floor tiferet here";
        var by = p.createCommandSourceStack();
        var server = h.getLevel().getServer();
        server.getCommands().performPrefixedCommand(by.withPermission(PermissionSet.NO_PERMISSIONS), command);
        check(h, Arrivals.from(p, Country.TIFERET) == first, "it should be for operators only");
        server.getCommands().performPrefixedCommand(by.withPermission(LevelBasedPermissionSet.OWNER), command);
        Record second = Arrivals.from(p, Country.TIFERET);
        check(h, second != null && second != first && Records.get(abyss, first.id) == null, "an operator should be able to see it come again");
        second.owner = p.getUUID();
        server.getCommands().performPrefixedCommand(by.withPermission(LevelBasedPermissionSet.OWNER), command);
        Record third = Arrivals.from(p, Country.TIFERET);
        check(h, third != null && third != second && Records.get(abyss, second.id) == second, "and one that is theirs should stay theirs");
        gone(h, p);
    }
}
