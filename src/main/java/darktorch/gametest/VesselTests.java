package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;

import darktorch.abyss.AbyssBlocks;
import darktorch.fight.Lilith;
import darktorch.relic.BrazenVessel;
import darktorch.relic.Captives;
import darktorch.relic.CrownOfSacrifice;
import darktorch.relic.Mines;
import darktorch.relic.RelicRegister;
import darktorch.relic.Relics;
import darktorch.relic.SealedJar;
import darktorch.relic.Wicks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The Brazen Vessel: who it takes, how they get out, and what the altar does with them. */
final class VesselTests {
    private VesselTests() {}

    static void register(RegisterGameTestsEvent event) {
        FightGameTests.add(event, "vessel_mines_can_be_solved", VesselTests::mines);
        FightGameTests.add(event, "altars_rest_fairly", VesselTests::rests);
        FightGameTests.add(event, "vessel_wicks_can_be_put_out", VesselTests::wicks);
        FightGameTests.add(event, "vessel_takes_only_who_is_near_death", VesselTests::takes);
        FightGameTests.add(event, "vessel_board_lets_them_out", VesselTests::board);
        FightGameTests.add(event, "vessel_dropped_or_lost_lets_them_out", VesselTests::lost);
        FightGameTests.add(event, "vessel_holds_a_beast_as_it_was", VesselTests::beast);
        FightGameTests.add(event, "vessel_sheep_makes_the_rams_crown", VesselTests::sheep);
        FightGameTests.add(event, "vessel_player_makes_the_crown", VesselTests::player);
        FightGameTests.add(event, "vessel_is_found_sealed", VesselTests::found);
    }

    private static void mines(GameTestHelper helper) {
        RandomSource r = helper.getLevel().getRandom();
        for (int n = 0; n < 50; n++) {
            Mines m = new Mines();
            int first = r.nextInt(256);
            check(helper, m.dig(first, r) != Mines.Dug.MINE && m.near(first) == 0, "the first dig is never near one");
            int all = 0, hit = -1;
            for (int k = 0; k < 256; k++) if (m.mined(k)) {
                all++;
                hit = k;
            }
            check(helper, all == Mines.MINES, "forty of them: " + all);
            for (byte b : m.shown()) check(helper, b != Mines.MINE, "it doesn't tell");
            if (n % 2 == 0) {
                check(helper, m.dig(hit, r) == Mines.Dug.MINE && m.shown()[hit] == Mines.MINE, "a mine's a mine");
                check(helper, m.dig(first == 0 ? 1 : 0, r) == Mines.Dug.NOTHING, "and that's the end of it");
                continue;
            }
            Mines.Dug last = Mines.Dug.OPENED;
            for (int k = 0; k < 256; k++) if (!m.mined(k) && m.shown()[k] == Mines.CLOSED) last = m.dig(k, r);
            check(helper, last == Mines.Dug.SOLVED, "all the rest open is out: " + last);
        }
        helper.succeed();
    }

    private static void wicks(GameTestHelper helper) {
        for (int n = 0; n < 40; n++) {
            Wicks w = new Wicks(helper.getLevel().getRandom());
            // The usual way: chase them down, and then try what the first row does to the last.
            boolean out = false;
            for (int first = 0; first < 32 && !out; first++) {
                for (int k = 0; k < 5 && !out; k++) if ((first >> k & 1) == 1) out = w.touch(k);
                for (int k = 0; k < 20 && !out; k++) if (w.shown()[k] == 1) out = w.touch(k + 5);
            }
            check(helper, out, "one that can't be put out");
        }
        helper.succeed();
    }

    /** Two of them on a floor, the jar in the first one's hand. */
    private static ServerPlayer[] two(GameTestHelper helper) {
        ServerPlayer by = TiferetGameTests.hall(helper), to = helper.makeMockServerPlayerInLevel();
        to.setGameMode(GameType.SURVIVAL);
        to.snapTo(by.getX(), by.getY(), by.getZ() + 2);
        by.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Relics.BRAZEN_VESSEL.get()));
        return new ServerPlayer[] {by, to};
    }

    private static ItemStack jar(ServerPlayer p) {
        return p.getItemInHand(InteractionHand.MAIN_HAND);
    }

    private static void ticks(ServerPlayer by) {
        by.setOnGround(true);
        jar(by).inventoryTick(by.level(), by, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
    }

    private static void ends(GameTestHelper helper, ServerPlayer... all) {
        for (ServerPlayer p : all) p.discard();
        helper.succeed();
    }

    private static void takes(GameTestHelper helper) {
        ServerPlayer[] p = two(helper);
        ServerPlayer by = p[0], to = p[1];
        helper.runAfterDelay(3, () -> {
            check(helper, "too_strong".equals(Captives.refuses(by, jar(by), to)), "not whoever's well");
            to.setHealth(6);
            check(helper, Captives.refuses(by, jar(by), to) == null, "three hearts will do: " + Captives.refuses(by, jar(by), to));
            to.getInventory().add(new ItemStack(Items.DIAMOND, 3));
            jar(by).interactLivingEntity(by, to, InteractionHand.MAIN_HAND);
            check(helper, BrazenVessel.full(jar(by)) && Captives.isHeld(to), "they're in it");
            check(helper, to.gameMode.getGameModeForPlayer() == GameType.SPECTATOR, "and nothing can touch them");
            check(helper, !jar(by).canFitInsideContainerItems(), "a full one won't go in a box");
            Sheep s = helper.spawn(EntityTypes.SHEEP, new BlockPos(1, 1, 2));
            s.setHealth(1);
            check(helper, "is_full".equals(Captives.refuses(by, jar(by), s)), "one at a time");
            s.discard();
        });
        int[] at = {0};
        helper.onEachTick(() -> {
            if (by.isRemoved() || !BrazenVessel.full(jar(by))) return;
            if (++at[0] < 70) {
                ticks(by);
                by.snapTo(by.getX(), by.getY(), by.getZ() - 0.02);
                return;
            }
            check(helper, Captives.isHeld(to), "carried, they stay in it");
            check(helper, to.distanceTo(by) < 4, "and go where it goes: " + to.distanceTo(by));
            check(helper, to.getInventory().contains(new ItemStack(Items.DIAMOND)), "with all they had");
            // Whoever carries it dies.
            by.hurtServer(by.level(), by.damageSources().genericKill(), Float.MAX_VALUE);
            check(helper, !Captives.isHeld(to) && to.gameMode.getGameModeForPlayer() == GameType.SURVIVAL && to.getHealth() == to.getMaxHealth(), "its holder's death lets them out, well");
            to.hurtServer(to.level(), to.damageSources().generic(), 4);
            check(helper, to.getHealth() == to.getMaxHealth(), "nothing hurts them for ten seconds");
            to.setHealth(4);
            ItemStack another = new ItemStack(Relics.BRAZEN_VESSEL.get());
            ServerPlayer third = helper.makeMockServerPlayerInLevel();
            third.setGameMode(GameType.SURVIVAL);
            third.snapTo(to.getX(), to.getY(), to.getZ() + 1);
            check(helper, Captives.refuses(third, another, to) == null, "somebody else may try");
            ends(helper, by, to, third);
        });
    }

    private static void board(GameTestHelper helper) {
        ServerPlayer[] p = two(helper);
        ServerPlayer by = p[0], to = p[1];
        int[] at = {0};
        helper.onEachTick(() -> {
            if (by.isRemoved()) return;
            ticks(by);
            if (++at[0] == 3) {
                to.setHealth(2);
                Captives.takes(by, jar(by), to);
            }
            if (at[0] == 8) {
                check(helper, Captives.board(to) != null, "they've a board");
                Captives.touched(to, 100);
                Mines m = Captives.board(to);
                for (int k = 0; k < 256 && Captives.isHeld(to); k++) if (!m.mined(k)) Captives.touched(to, k);
                check(helper, !Captives.isHeld(to), "solved, they're out");
                check(helper, to.distanceTo(by) < 3 && to.gameMode.getGameModeForPlayer() == GameType.SURVIVAL, "beside whoever had them");
            }
            if (at[0] == 10) {
                check(helper, !BrazenVessel.full(jar(by)), "and the jar's empty");
                to.setHealth(2);
                check(helper, "rests".equals(Captives.refuses(by, jar(by), to)), "it rests");
                check(helper, "had_them".equals(Captives.refuses(by, new ItemStack(Relics.BRAZEN_VESSEL.get()), to)), "and that one never again");
                ends(helper, by, to);
            }
        });
    }

    private static void lost(GameTestHelper helper) {
        ServerPlayer[] p = two(helper);
        ServerPlayer by = p[0], to = p[1];
        Vec3[] stood = {null};
        int[] at = {0};
        helper.onEachTick(() -> {
            if (by.isRemoved()) return;
            at[0]++;
            if (at[0] == 3) {
                to.setHealth(2);
                Captives.takes(by, jar(by), to);
            }
            if (at[0] < 8) ticks(by);
            if (at[0] == 8) {
                stood[0] = by.position();
                // It's gone, burnt or shut away: nobody can say.
                by.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            }
            if (at[0] == 30) check(helper, Captives.isHeld(to), "not at once");
            if (at[0] == 60) {
                check(helper, !Captives.isHeld(to), "a jar nobody has holds nobody");
                check(helper, to.position().distanceTo(stood[0]) < 0.5, "and they're where it last stood: " + to.position().distanceTo(stood[0]));
                ends(helper, by, to);
            }
        });
    }

    private static void beast(GameTestHelper helper) {
        ServerPlayer by = two(helper)[0];
        int[] at = {0};
        helper.onEachTick(() -> {
            if (by.isRemoved()) return;
            ticks(by);
            if (++at[0] == 3) {
                Sheep s = helper.spawn(EntityTypes.SHEEP, new BlockPos(1, 1, 2));
                s.setColor(net.minecraft.world.item.DyeColor.LIME);
                check(helper, "too_strong_beast".equals(Captives.refuses(by, jar(by), s)), "not a well one");
                s.setHealth(4);
                check(helper, Captives.refuses(by, jar(by), s) == null, "half will do");
                Captives.takes(by, jar(by), s);
                check(helper, s.isRemoved() && BrazenVessel.full(jar(by)), "it's in");
                long left = Captives.left(helper.getLevel().getServer(), jar(by));
                check(helper, left >= Captives.LEAST - 1 && left <= Captives.MOST, "for a while: " + left);
                by.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            }
            if (at[0] == 60) {
                List<Sheep> s = helper.getLevel().getEntitiesOfClass(Sheep.class, by.getBoundingBox().inflate(4));
                check(helper, s.size() == 1 && s.getFirst().getColor() == net.minecraft.world.item.DyeColor.LIME && s.getFirst().getHealth() == 4, "the same one comes out: " + s);
                s.getFirst().discard();
                List.copyOf(helper.getLevel().players()).forEach(q -> { if (q != by) q.discard(); });
                ends(helper, by);
            }
        });
    }

    /** An altar with a floor about it: three stones, and the seat fourteen behind them. Returns the middle stone. */
    private static BlockPos altar(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos o = helper.absolutePos(new BlockPos(1, 1, 1));
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -1, -20), o.offset(20, 9, 20))) level.setBlock(q, q.getY() < o.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        for (int x = -1; x <= 1; x++) level.setBlock(o.offset(x, 0, 0), AbyssBlocks.OFFERING_STONE.get().defaultBlockState(), 2);
        level.setBlock(o.offset(0, -1, -14), AbyssBlocks.CLEAN_MARBLE.get().defaultBlockState(), 2);
        return o;
    }

    private static void clear(GameTestHelper helper, BlockPos o) {
        for (var e : helper.getLevel().getEntities((net.minecraft.world.entity.Entity) null, new AABB(o).inflate(60), e -> !(e instanceof ServerPlayer))) e.discard();
        Captives.warms(helper.getLevel().getServer());
    }

    private static void sheep(GameTestHelper helper) {
        TiferetGameTests.hold(helper, 5);
        ServerPlayer[] p = two(helper);
        ServerPlayer by = p[0], to = p[1];
        BlockPos o = altar(helper);
        boolean[] crown = {false};
        int[] at = {0};
        helper.onEachTick(() -> {
            if (by.isRemoved() || helper.getTick() < 5) return;
            ServerLevel level = helper.getLevel();
            by.setHealth(by.getMaxHealth());
            if (at[0] < 200) by.snapTo(o.getX() + 0.5, o.getY(), o.getZ() + 3.5);
            if (BrazenVessel.full(jar(by))) ticks(by);
            if (++at[0] == 3) {
                FightGameTests.alone(level, by);
                check(helper, "altar_empty".equals(Captives.sets(by, jar(by), o)), "an empty one's no use");
                to.discard();
            }
            if (at[0] == 5) {
                Sheep s = EntityTypes.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
                s.snapTo(by.getX(), by.getY(), by.getZ() + 1);
                s.setHealth(1);
                Captives.takes(by, jar(by), s);
                check(helper, "altar_silent".equals(Captives.sets(by, jar(by), o.below(5))), "not in any stone");
                String no = Captives.sets(by, jar(by), o);
                check(helper, no == null, "it's set: " + no);
                check(helper, jar(by).isEmpty(), "and it's the altar's now");
                Lilith l = Lilith.in(level);
                check(helper, l != null && l.offering() == Lilith.Offering.SHEEP, "she's come for a sheep");
                check(helper, l.position().distanceTo(Vec3.atBottomCenterOf(o.offset(0, 0, -14))) < 6, "to her seat: " + l.position());
            }
            if (at[0] == 12) {
                Lilith l = Lilith.in(level);
                l.setHealth(0.001f);
                l.die(level.damageSources().playerAttack(by));
            }
            List<ItemEntity> crowns = level.getEntitiesOfClass(ItemEntity.class, new AABB(o).inflate(40), e -> e.getItem().is(Relics.RAMS_CROWN.get()));
            if (!crowns.isEmpty()) {
                crown[0] = true;
                crowns.getFirst().discard();
            }
            if (at[0] > 12 && Lilith.in(level) == null) {
                check(helper, crown[0], "there was no ram's crown");
                check(helper, !RelicRegister.of(level).isOut(Relics.BRAZEN_VESSEL.get()), "the jar goes back to where it's found");
                by.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Relics.BRAZEN_VESSEL.get()));
                Sheep s = EntityTypes.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
                Captives.takes(by, jar(by), s);
                check(helper, "altar_cold".equals(Captives.sets(by, jar(by), o)), "that altar's cold");
                by.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                clear(helper, o);
                ends(helper, by);
            }
            check(helper, at[0] < 1200, "she never went");
        });
    }

    /** A player set in it: lost, they go free with the jar. Won, they're gone, and there's a crown with their name on it. */
    private static void player(GameTestHelper helper) {
        TiferetGameTests.hold(helper, 5);
        ServerPlayer[] p = two(helper);
        ServerPlayer by = p[0], to = p[1];
        BlockPos o = altar(helper);
        int[] at = {0};
        ItemStack[] crown = {ItemStack.EMPTY};
        helper.onEachTick(() -> {
            if (by.isRemoved() || helper.getTick() < 5) return;
            ServerLevel level = helper.getLevel();
            by.snapTo(o.getX() + 0.5, o.getY(), o.getZ() + 3.5);
            if (by.isAlive()) by.setHealth(by.getMaxHealth());
            if (BrazenVessel.full(jar(by))) ticks(by);
            if (++at[0] == 3) {
                Captives.warms(level.getServer());
                to.snapTo(by.getX(), by.getY(), by.getZ() + 1);
                to.setHealth(1);
                to.getInventory().add(new ItemStack(Items.DIAMOND, 3));
                Captives.takes(by, jar(by), to);
                String no = Captives.sets(by, jar(by), o);
                check(helper, no == null, "it's set: " + no);
                check(helper, Lilith.in(level).offering() == Lilith.Offering.PLAYER, "for a player");
            }
            if (at[0] == 8) {
                check(helper, Captives.isHeld(to), "still in it");
                // The world stops in the middle, or she's taken away.
                Lilith.in(level).discard();
            }
            if (at[0] == 12) {
                check(helper, !Captives.isHeld(to) && to.isAlive() && to.getHealth() == to.getMaxHealth(), "nothing's lost: they're free");
                List<ItemEntity> jars = level.getEntitiesOfClass(ItemEntity.class, to.getBoundingBox().inflate(3), e -> e.getItem().is(Relics.BRAZEN_VESSEL.get()));
                check(helper, jars.size() == 1, "and the jar's at their feet");
                jars.getFirst().discard();
                // The other way about, since nobody is caught twice by the same one.
                Captives.warms(level.getServer());
                to.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Relics.BRAZEN_VESSEL.get()));
                by.setHealth(1);
                by.getInventory().add(new ItemStack(Items.EMERALD, 5));
                Captives.takes(to, jar(to), by);
                String no = Captives.sets(to, jar(to), o);
                check(helper, no == null, "set again: " + no);
            }
            if (at[0] == 18) {
                Lilith l = Lilith.in(level);
                l.setHealth(0.001f);
                l.die(level.damageSources().playerAttack(to));
            }
            if (at[0] > 18 && crown[0].isEmpty()) for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, new AABB(o).inflate(40), e -> e.getItem().is(Relics.CROWN_OF_SACRIFICE.get()))) {
                crown[0] = e.getItem().copy();
                e.discard();
            }
            if (!crown[0].isEmpty() && Lilith.in(level) == null) {
                check(helper, crown[0].getHoverName().getString().contains(by.getGameProfile().name()), "their name's on it: " + crown[0].getHoverName().getString());
                check(helper, CrownOfSacrifice.serves(crown[0], to) && !CrownOfSacrifice.serves(crown[0], by), "it serves whoever made it");
                check(helper, !by.isAlive() && by.getInventory().isEmpty() && Captives.isOffered(by), "and they're gone, with all they had");
                clear(helper, o);
                ends(helper, by, to);
            }
            check(helper, at[0] < 1200, "she never went: " + crown[0]);
        });
    }

    private static void found(GameTestHelper helper) {
        ServerPlayer p = TiferetGameTests.hall(helper);
        ServerLevel level = helper.getLevel();
        BlockPos at = helper.absolutePos(new BlockPos(1, 1, 3));
        RelicRegister register = RelicRegister.of(level);
        helper.runAfterDelay(3, () -> {
            boolean was = register.isOut(Relics.BRAZEN_VESSEL.get());
            register.lost(Relics.BRAZEN_VESSEL.get());
            SealedJar.stands(level, at);
            check(helper, level.getBlockState(at).is(Relics.SEALED_JAR.get()) && !level.getBlockState(at).getValue(SealedJar.OPEN), "one stands there, shut");
            p.setOnGround(true);
            float each = level.getBlockState(at).getDestroyProgress(p, level, at);
            check(helper, Math.abs(1 / each - 100) < 3, "five seconds: " + 1 / each);
            p.gameMode.destroyBlock(at);
            check(helper, level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(3), e -> e.getItem().is(Relics.BRAZEN_VESSEL.get())).size() == 1, "the jar's theirs");
            check(helper, level.getEntitiesOfClass(Vex.class, new AABB(at).inflate(3)).size() == 1, "and something was in it");
            check(helper, level.getBlockState(at).getValue(SealedJar.OPEN), "the seal lies broken");
            p.gameMode.destroyBlock(at);
            SealedJar.stands(level, at);
            check(helper, level.getBlockState(at).getValue(SealedJar.OPEN), "while somebody has it");
            check(helper, level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(3), e -> e.getItem().is(Relics.BRAZEN_VESSEL.get())).size() == 1, "there's only one");
            register.lost(Relics.BRAZEN_VESSEL.get());
            SealedJar.stands(level, at);
            check(helper, !level.getBlockState(at).getValue(SealedJar.OPEN), "and when nobody has, it's shut again");
            if (was) register.claim(Relics.BRAZEN_VESSEL.get());
            level.getEntities(p, new AABB(at).inflate(8), e -> !(e instanceof ServerPlayer)).forEach(net.minecraft.world.entity.Entity::discard);
            ends(helper, p);
        });
    }

    /** After a person, every other altar rests six times the fight, ten minutes at least; after a sheep, ram or villager, ten minutes however long it took. */
    private static void rests(GameTestHelper helper) {
        long minute = 60_000, ten = 10 * minute;
        check(helper, Captives.othersRest(Lilith.Offering.PLAYER, 20 * minute) == 120 * minute, "a person's twenty-minute fight rests the rest two hours");
        check(helper, Captives.othersRest(Lilith.Offering.PLAYER, minute) == ten, "and a short one ten minutes");
        for (Lilith.Offering o : new Lilith.Offering[] {Lilith.Offering.SHEEP, Lilith.Offering.RAM, Lilith.Offering.VILLAGER})
            check(helper, Captives.othersRest(o, 20 * minute) == ten, "a " + o + " left on an altar twenty minutes rests the rest only ten");
        helper.succeed();
    }
}
