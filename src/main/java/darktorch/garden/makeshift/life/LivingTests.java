package darktorch.garden.makeshift.life;

import static darktorch.garden.makeshift.life.LifeTests.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.game.Crew;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Whose a makeshift is and who can change it, that it keeps up with its owner, how it sleeps, where the others come from, and that they are all there after a restart. Only on a test server. */
public final class LivingTests {
    private LivingTests() {}

    public static void register(RegisterGameTestsEvent event) {
        add(event, "page_for_everyone", 40, LivingTests::page);
        add(event, "takes_the_block_it_is_used_on", 60, LivingTests::takesWhatItIsUsedOn);
        add(event, "taken_blocks_stay_taken", 60, LivingTests::staysTaken);
        add(event, "only_its_owner_names_it", 40, LivingTests::names);
        add(event, "strays_and_crews_are_not_for_the_taking", 40, LivingTests::strays);
        add(event, "a_new_one_goes_along", 400, LivingTests::goesAlong);
        add(event, "a_new_one_leaves_a_game_to_go_along", 600, LivingTests::leavesAGame);
        add(event, "a_new_one_is_never_left_behind", 200, LivingTests::leftBehind);
        add(event, "turns_to_its_owner_to_sleep", 200, LivingTests::turns);
        add(event, "friends_sleep_against_each_other", 260, LivingTests::friends);
        add(event, "twelve_are_up_at_once", 200, LivingTests::twelve);
        add(event, "greets_its_owner_home", 400, LivingTests::greets);
        add(event, "one_from_each_country", 60, LivingTests::countries);
        add(event, "all_there_after_a_restart", 60, LivingTests::restart);
    }

    private static void page(GameTestHelper h) {
        ServerPlayer p = player(h, 4.5, 2.5);
        var commands = h.getLevel().getServer().getCommands();
        var root = commands.getDispatcher().getRoot().getChild("darktorch").getChild("garden_makeshift");
        var anyone = p.createCommandSourceStack();
        check(h, !Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(anyone), "this player shouldn't be an operator");
        var operator = h.getLevel().getServer().createCommandSourceStack();
        check(h, root.canUse(anyone) && root.getChild("page").canUse(anyone), "anyone should be able to open the page");
        for (String each : new String[] {"spawn", "go", "stay", "wild", "give", "sleep", "wake", "pocket"}) check(h, root.getChild(each) != null, each + " should still be there");
        for (var each : root.getChildren()) {
            check(h, each.canUse(operator), each.getName() + " should be an operator's to use");
            check(h, each.getName().equals("page") || !each.canUse(anyone), each.getName() + " should only be for operators");
        }
        try {
            check(h, commands.getDispatcher().execute("darktorch garden_makeshift page", anyone) == 1, "the page should open");
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            throw h.assertionException(Component.literal("the page should open: " + e.getMessage()));
        }
        boolean refused = false;
        try {
            commands.getDispatcher().execute("darktorch garden_makeshift stay", anyone);
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            refused = true;
        }
        check(h, refused, "no other command should run for them");
        done(h, p);
    }

    /** Set in a wall, with blocks on every side, and one that is no body on top. */
    private static void takesWhatItIsUsedOn(GameTestHelper h) {
        floor(h, Blocks.BEDROCK);
        ServerPlayer p = player(h, 4.5, 2.5);
        for (int x = 3; x < 6; x++) for (int z = 4; z < 7; z++) for (int y = 3; y < 7; y++) h.setBlock(new BlockPos(x, y, z), Blocks.BRICKS);
        Block[] up = {COPPER, Blocks.OAK_PLANKS, WOOL};
        for (int i = 0; i < 3; i++) h.setBlock(new BlockPos(4, 3 + i, 5), up[i]);
        h.setBlock(new BlockPos(4, 6, 5), Blocks.BARREL);
        Record r = held(h, p);
        use(h, p, new BlockPos(4, 5, 5));
        check(h, r.size() == 3 && r.blocks[Makeshift.HEAD].is(WOOL) && r.blocks[Makeshift.BELLY].is(Blocks.OAK_PLANKS) && r.blocks[Makeshift.FEET].is(COPPER), "it should wear the three, whatever is beside them");
        for (int i = 0; i < 3; i++) h.assertBlockPresent(Blocks.AIR, new BlockPos(4, 3 + i, 5));
        h.assertBlockPresent(Blocks.BARREL, new BlockPos(4, 6, 5));
        for (Direction d : Direction.Plane.HORIZONTAL) for (int y = 3; y < 6; y++) h.assertBlockPresent(Blocks.BRICKS, new BlockPos(4, y, 5).relative(d));
        // What doesn't fit ends it, as the bottom of the world does.
        h.setBlock(new BlockPos(10, 3, 5), Blocks.BARREL);
        h.setBlock(new BlockPos(10, 4, 5), WOOL);
        Record two = held(h, p);
        use(h, p, new BlockPos(10, 4, 5));
        check(h, two.size() == 1, "it should take only the block above the barrel, and took " + two.size());
        h.assertBlockPresent(Blocks.BARREL, new BlockPos(10, 3, 5));
        done(h, p);
    }

    /** Where nothing may be placed, what the dots took doesn't come back at its full size with the body still wearing it. */
    private static void staysTaken(GameTestHelper h) {
        floor(h, Blocks.BEDROCK);
        ServerPlayer p = player(h, 4.5, 2.5);
        for (int i = 0; i < 3; i++) h.setBlock(new BlockPos(4, 3 + i, 5), WOOL);
        Consumer<BlockEvent.EntityPlaceEvent> refuses = e -> e.setCanceled(true);
        NeoForge.EVENT_BUS.addListener(BlockEvent.EntityPlaceEvent.class, refuses);
        Record r = held(h, p);
        try {
            use(h, p, new BlockPos(4, 5, 5));
        } finally {
            NeoForge.EVENT_BUS.unregister(refuses);
        }
        check(h, r.size() == 3 && bodies(h, r) == 1 && p.getMainHandItem().isEmpty(), "it should be up in the three");
        for (int i = 0; i < 3; i++) h.assertBlockPresent(Blocks.AIR, new BlockPos(4, 3 + i, 5));
        h.runAfterDelay(LifeActs.WAKE_TICKS + 5, () -> {
            for (int i = 0; i < 3; i++) h.assertBlockPresent(Blocks.AIR, new BlockPos(4, 3 + i, 5));
            done(h, p);
        });
    }

    private static ItemStack tag(String name) {
        ItemStack s = new ItemStack(Items.NAME_TAG);
        s.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        return s;
    }

    /** As a player's own hand does it, with whatever the game itself does with a name tag after. */
    private static void touch(ServerPlayer p, Makeshift m, ItemStack with) {
        p.setItemInHand(InteractionHand.MAIN_HAND, with);
        p.interactOn(m, InteractionHand.MAIN_HAND, new Vec3(0, 1, 0));
    }

    private static void names(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 4.5, 2.5), other = player(h, 6.5, 2.5);
        Makeshift m = standing(h, p, 4.5, 4.5, WOOL, WOOL, WOOL);
        Record r = Records.of(m);
        touch(other, m, tag("Mine"));
        check(h, r.name == null && !m.hasCustomName() && other.getMainHandItem().getCount() == 1, "nobody else should be able to name it, and they should keep the tag");
        touch(p, m, tag("Lintel"));
        check(h, "Lintel".equals(r.name) && m.hasCustomName() && p.getMainHandItem().isEmpty(), "its owner should be able to name it, for one tag");
        touch(other, m, tag("Mine"));
        check(h, "Lintel".equals(r.name) && "Lintel".equals(m.getCustomName().getString()), "nobody else should be able to rename it");
        Makeshift stray = standing(h, p, 9.5, 4.5, WOOL, WOOL, WOOL);
        Records.of(stray).owner = stray.owner = null;
        touch(other, stray, tag("Mine"));
        check(h, Records.of(stray).name == null && !stray.hasCustomName() && other.getMainHandItem().getCount() == 1, "nobody should be able to name one that isn't anybody's");
        check(h, "Lintel".equals(Component.translatable("%s", SomebodyItem.of(r).getHoverName()).getString()), "its name should go into the pack with it");
        stray.discard();
        h.getLevel().getServer().getPlayerList().remove(other);
        done(h, p);
    }

    private static void strays(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 4.5, 2.5);
        Makeshift stray = standing(h, p, 4.5, 4.5, WOOL, WOOL, WOOL);
        Records.of(stray).owner = stray.owner = null;
        touch(p, stray, new ItemStack(COPPER));
        check(h, stray.owner == null && stray.block(Makeshift.HEAD).is(WOOL) && stray.block(Makeshift.BELLY).is(WOOL) && stray.block(Makeshift.FEET).is(WOOL) && p.getMainHandItem().getCount() == 1, "one put there by a command shouldn't be anybody's for a block");
        Crew crew = Crew.call(h.getLevel(), 1, h.absoluteVec(new Vec3(10.5, 3, 4.5)), 0);
        var players = h.getLevel().getServer().getPlayerList();
        // Operators here may do no more than anyone else unless it is said.
        players.op(p.nameAndId(), java.util.Optional.of(net.minecraft.server.permissions.LevelBasedPermissionSet.OWNER), java.util.Optional.empty());
        try {
            for (Makeshift m : crew.members) {
                var was = m.block(Makeshift.BELLY);
                touch(p, m, new ItemStack(COPPER));
                touch(p, m, tag("Mine"));
                Hands.pocket(m, p);
                check(h, m.owner == null && m.block(Makeshift.BELLY) == was && !m.hasCustomName() && !m.isRemoved(), "a crew's should be nobody's to change, not even an operator's");
            }
            touch(p, stray, new ItemStack(COPPER));
            check(h, p.getUUID().equals(stray.owner), "an operator should be able to take the one they put there");
        } finally {
            players.deop(p.nameAndId());
        }
        for (Makeshift m : List.copyOf(crew.members)) m.discard();
        done(h, p);
    }

    /** A wild one, up and about, and theirs from its first swap. */
    private static Makeshift swapped(GameTestHelper h, ServerPlayer p, double x, double z, Block feet) {
        Makeshift m = standing(h, p, x, z, WOOL, WOOL, WOOL);
        Record r = Records.of(m);
        r.owner = m.owner = null;
        r.meant = p.getUUID();
        r.settled = false;
        m.stays = false;
        ItemStack had = p.getMainHandItem();
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(feet));
        new Hands().use(m, p, InteractionHand.MAIN_HAND, Makeshift.FEET);
        Hands.give(p, had);
        return m;
    }

    private static void goesAlong(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 3.5, 4.5);
        List<Makeshift> all = new ArrayList<>();
        // The surest feet, the slowest, and the ones that can't choose where they stop.
        for (Block feet : new Block[] {Blocks.HAY_BLOCK, COPPER, Blocks.PACKED_ICE}) all.add(swapped(h, p, 2.5, 2.5 + all.size() * 2, feet));
        for (Makeshift m : all) check(h, p.getUUID().equals(m.owner) && !Records.of(m).settled, "the first swap should make it theirs");
        h.runAfterDelay(60, () -> {
            for (Makeshift m : all) check(h, !m.isRemoved() && m.act() != LifeActs.GO_IN, "with its owner beside it, it should stay about");
            Vec3 off = h.absoluteVec(new Vec3(15.5, 3, 4.5));
            p.snapTo(off.x, off.y, off.z, 0, 0);
        });
        h.runAfterDelay(60 + 220, () -> {
            for (Makeshift m : all) check(h, m.isRemoved() && Records.of(m).state == Record.POCKETED && SomebodyItem.carries(p, Records.of(m)), "it should have run after them and into the pack, and is doing " + m.act());
            check(h, count(p, COPPER) == 1 && count(p, WOOL) == 9, "their blocks should be in the pack too, each once, and there are " + count(p, WOOL) + " wool");
            done(h, p);
        });
    }

    /** It has thrown them its head, and they walk off, but not far enough for the game to be called off. */
    private static void leavesAGame(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 6.5, 4.5);
        Makeshift m = swapped(h, p, 3.5, 4.5, COPPER);
        Record r = Records.of(m);
        boolean[] played = new boolean[1];
        h.runAfterDelay(30, () -> m.notes.put("heads.now", p.getUUID()));
        h.onEachTick(() -> {
            if (played[0] || !m.headOut()) return;
            played[0] = true;
            Vec3 off = h.absoluteVec(new Vec3(12, 3, 4.5));
            p.snapTo(off.x, off.y, off.z, 0, 0);
        });
        h.succeedWhen(() -> {
            check(h, played[0], "it should have thrown its head");
            check(h, m.isRemoved() && SomebodyItem.carries(p, r) && bodies(h, r) == 0, "it should be in the pack, and is doing " + m.act());
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    private static void leftBehind(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 3.5, 4.5);
        Makeshift gone = swapped(h, p, 2.5, 2.5, COPPER), lost = swapped(h, p, 2.5, 6.5, COPPER);
        Record a = Records.of(gone), b = Records.of(lost);
        h.runAfterDelay(30, () -> {
            // One whose body was dropped with the ground it stood on, and one that is only too far off.
            lost.discard();
            p.snapTo(p.getX() + 60, p.getY(), p.getZ(), 0, 0);
        });
        h.runAfterDelay(80, () -> {
            for (Record r : new Record[] {a, b}) check(h, r.state == Record.POCKETED && bodies(h, r) == 0 && SomebodyItem.carries(p, r), "it shouldn't have been left behind");
            check(h, count(p, COPPER) == 2 && count(p, WOOL) == 6, "with their blocks, each once");
            done(h, p);
        });
    }

    private static void turns(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 8.5, 1.5);
        Makeshift m = standing(h, p, 8.5, 5.5, WOOL, WOOL, WOOL);
        // Its back to them.
        m.snapTo(m.getX(), m.getY(), m.getZ(), 10, 0);
        p.setPose(Pose.SLEEPING);
        p.setSleepingPos(p.blockPosition());
        h.runAfterDelay(60, () -> {
            float off = Mth.degreesDifferenceAbs(m.getYRot(), Living.towards(m.position(), p.position()));
            check(h, m.act() == LifeActs.SLEEP && off < 5, "it should be asleep and turned to its owner, and is " + off + " degrees off");
            p.clearSleepingPos();
            done(h, p);
        });
    }

    private static void friends(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 8.5, 1.5);
        Makeshift a = standing(h, p, 4.5, 4.5, WOOL, WOOL, WOOL), b = standing(h, p, 6.4, 4.5, Blocks.HAY_BLOCK, WOOL, WOOL);
        // Two who hardly know each other, as near as two can lean.
        Makeshift c = standing(h, p, 12.5, 4.5, WOOL, WOOL, WOOL), d = standing(h, p, 13.5, 4.5, WOOL, WOOL, WOOL);
        for (int i = 0; i < 5; i++) Records.shared(a, b);
        Records.shared(c, d);
        p.setPose(Pose.SLEEPING);
        p.setSleepingPos(p.blockPosition());
        h.runAfterDelay(180, () -> {
            for (Makeshift m : new Makeshift[] {a, b, c, d}) check(h, m.act() == LifeActs.SLEEP, "all four should be asleep, and one is doing " + m.act());
            double far = a.position().distanceTo(b.position());
            check(h, far <= Settling.REACH && far > 0.6, "friends should lie down side by side, and are " + far + " apart");
            check(h, a.against() == b.getId() && b.against() == a.getId(), "each should lean on the other");
            check(h, c.against() == 0 && d.against() == 0, "two who aren't friends shouldn't");
            check(h, Records.of(a).grips.isEmpty(), "and a nap shouldn't make them hold on to each other");
            Living.rouse(a);
        });
        h.runAfterDelay(200, () -> {
            check(h, a.against() == 0 && b.against() == 0, "with one of them up, neither should be leaning");
            p.clearSleepingPos();
            done(h, p);
        });
    }

    private static int up(List<Makeshift> all) {
        int n = 0;
        for (Makeshift m : all) if (!Living.asleep(m)) n++;
        return n;
    }

    private static void twelve(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 8.5, 0.5);
        List<Makeshift> all = new ArrayList<>();
        for (int i = 0; i < Living.UP + 2; i++) all.add(standing(h, p, 2.5 + i % 7 * 2, 3.5 + i / 7 * 3, WOOL, WOOL, WOOL));
        Makeshift[] woken = new Makeshift[1];
        h.runAfterDelay(60, () -> {
            check(h, up(all) == Living.UP, "twelve should be up, and " + up(all) + " are");
            woken[0] = all.stream().filter(Living::asleep).findFirst().orElseThrow();
            new Hands().use(woken[0], p, InteractionHand.MAIN_HAND, Makeshift.HEAD);
        });
        h.runAfterDelay(130, () -> {
            check(h, !Living.asleep(woken[0]), "the one that was woken should be up");
            check(h, up(all) == Living.UP, "another should have lain down for it, and " + up(all) + " are up");
            done(h, p);
        });
    }

    private static void greets(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 14.5, 4.5);
        Vec3 near = p.position();
        Makeshift wool = standing(h, p, 4.5, 2.5, WOOL, WOOL, WOOL), metal = standing(h, p, 4.5, 6.5, COPPER, WOOL, WOOL);
        List<Makeshift> came = new ArrayList<>();
        h.onEachTick(() -> {
            for (Makeshift m : new Makeshift[] {wool, metal}) if (m.act() == LifeActs.GREET && !came.contains(m)) came.add(m);
        });
        h.runAfterDelay(40, () -> {
            check(h, came.isEmpty(), "nobody has been away yet");
            p.snapTo(near.x + 40, near.y, near.z, 0, 0);
        });
        h.runAfterDelay(60, () -> p.snapTo(near.x, near.y, near.z, 0, 0));
        h.succeedWhen(() -> {
            check(h, came.size() == 2, came.size() + " of them have greeted their owner");
            check(h, came.getFirst() == wool, "wool feet should be there before metal ones");
            check(h, wool.distanceTo(p) < 4, "it should have come over");
            wool.discard();
            metal.discard();
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    private static int from(GameTestHelper h, ServerPlayer p, Country c) {
        int n = 0;
        for (Record r : Records.book(h.getLevel().getServer()).everybody()) if (r.from == c.ordinal() && p.getUUID().equals(r.meant)) n++;
        return n;
    }

    /** The first morning somewhere is spent at home. After it, a night in each kind of country, twice over. */
    private static void countries(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 8.5, 4.5);
        BlockPos at = p.blockPosition(), one = at.offset(-16, -4, -16), two = at.offset(16, 8, 16);
        Holder<Biome> was = h.getLevel().getBiome(at);
        List<Record> met = new ArrayList<>();
        Runnable wakes = () -> NeoForge.EVENT_BUS.post(new PlayerWakeUpEvent(p, false, false));
        Consumer<Country> meets = c -> {
            check(h, from(h, p, c) == 1, "one should have come from " + c + ", and there are " + from(h, p, c));
            Record r = Arrivals.from(p, c);
            check(h, bodies(h, r) == 1 && !r.woken, c + " should be standing there asleep");
            for (int i = 0; i < 3; i++) check(h, r.blocks[i] == c.wears(i), c + " should wear what is at home there");
            // Out of the way of the next.
            Bodies.body(r.id).discard();
            met.add(r);
        };
        try {
            in(h, one, two, h.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS));
            wakes.run();
            meets.accept(Country.HOME);
            for (var each : List.of(java.util.Map.entry(Biomes.DESERT, Country.SAND), java.util.Map.entry(Biomes.SNOWY_PLAINS, Country.SNOW), java.util.Map.entry(Biomes.SWAMP, Country.WET), java.util.Map.entry(Biomes.BEACH, Country.SHORE))) {
                ResourceKey<Biome> biome = each.getKey();
                in(h, one, two, h.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(biome));
                wakes.run();
                meets.accept(each.getValue());
                wakes.run();
                check(h, from(h, p, each.getValue()) == 1, "a second night there should bring nobody else from " + each.getValue());
            }
            // There is no going deep under this world.
            check(h, Country.deep(20, 63, false) && !Country.deep(20, 63, true) && !Country.deep(60, 63, false), "well under the sea and out of the sky's sight is deep");
            check(h, Arrivals.comes(p, Country.DEEP, Country.DEEP, at) != null, "there should be room for one from the deep");
            meets.accept(Country.DEEP);
            // Two whose beds are side by side each find a stack of their own.
            ServerPlayer other = player(h, 8.5, 4.5);
            Makeshift a = Arrivals.comes(p, Country.HOME, Country.HOME, at), b = Arrivals.comes(other, Country.HOME, Country.HOME, at);
            check(h, a != null && b != null && a.position().distanceTo(b.position()) > 0.9, "two shouldn't stand in the same place");
            for (Makeshift m : new Makeshift[] {a, b}) {
                Record r = Records.of(m);
                m.discard();
                Records.forget(h.getLevel().getServer(), r);
            }
            h.getLevel().getServer().getPlayerList().remove(other);
        } finally {
            in(h, one, two, was);
        }
        Set<Integer> habits = new HashSet<>(), dots = new HashSet<>();
        for (Record r : met) {
            habits.add(r.habit);
            dots.add(r.dots);
            Records.forget(h.getLevel().getServer(), r);
        }
        check(h, met.size() == Country.CHOKMAH.ordinal() && habits.size() == met.size() && dots.size() == met.size(), "each should have its own habit and its own dots");
        done(h, p);
    }

    private static void in(GameTestHelper h, BlockPos one, BlockPos two, Holder<Biome> biome) {
        var filled = FillBiomeCommand.fill(h.getLevel(), one, two, biome);
        check(h, filled.left().isPresent(), "it should be other country now: " + filled.right());
    }

    /**
     * A game test can't stop its server. This does what a stop and a start do to the makeshifts: the book goes to the disk, every body and all that is
     * remembered of them goes, and the book is read from the disk.
     */
    private static void restart(GameTestHelper h) {
        floor(h, Blocks.BEDROCK);
        ServerPlayer p = player(h, 4.5, 2.5);
        var server = h.getLevel().getServer();
        Makeshift about = standing(h, p, 4.5, 4.5, COPPER, Blocks.OAK_PLANKS, WOOL), folded = standing(h, p, 8.5, 4.5, WOOL, WOOL, COPPER);
        Record up = Records.of(about), away = Records.of(folded);
        up.name = "Lintel";
        up.learned = 5;
        up.changed();
        Hands.pocket(folded, p);
        int slot = -1;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).is(Life.ITEM.get())) slot = i;
        ItemStack copy = p.getInventory().getItem(slot).copy();
        // The stop.
        check(h, !about.getType().canSerialize(), "no body should be kept with the ground it stands on");
        for (Makeshift m : Bodies.all()) m.discard();
        Bodies.clear();
        check(h, Records.reopen(server), "the book should have been on the disk");
        // The start.
        Record upAgain = Records.get(h.getLevel(), up.id), awayAgain = Records.get(h.getLevel(), away.id);
        check(h, upAgain != null && upAgain != up && awayAgain != null && awayAgain != away, "both should have been read back, once each");
        for (Record r : new Record[] {up, away}) check(h, Records.book(server).everybody().stream().filter(b -> b.id.equals(r.id)).count() == 1, "there should be one record of each");
        for (int i = 0; i <= Bodies.PATIENCE + 1; i++) Bodies.keep(server);
        check(h, bodies(h, upAgain) == 1 && bodies(h, awayAgain) == 0, "the one that was about should have one body, and the one in the pack none");
        Makeshift again = Bodies.body(up.id);
        check(h, again.block(Makeshift.FEET).is(COPPER) && again.block(Makeshift.HEAD).is(WOOL) && again.learned() == 5 && "Lintel".equals(again.getCustomName().getString()), "it should be who it was, in what it wore");
        check(h, awayAgain.state == Record.POCKETED && awayAgain.size() == 0 && count(p, WOOL) == 2 && count(p, COPPER) == 1, "the other's blocks should be in the pack, once");
        p.setItemInHand(InteractionHand.MAIN_HAND, p.getInventory().removeItemNoUpdate(slot));
        use(h, p, new BlockPos(12, 2, 5));
        p.setItemInHand(InteractionHand.MAIN_HAND, copy);
        use(h, p, new BlockPos(14, 2, 5));
        check(h, bodies(h, awayAgain) == 1 && !p.getMainHandItem().isEmpty(), "its item should still put it down, and a copy of it nothing");
        done(h, p);
    }
}
