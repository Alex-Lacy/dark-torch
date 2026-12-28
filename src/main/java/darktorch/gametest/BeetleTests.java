package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.ModBlocks;
import darktorch.fight.FightMobs;
import darktorch.fight.GreatBeetle;
import darktorch.fight.GreatBeetle.Act;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent;

/** The Great Beetle: the ground runs to the light. */
final class BeetleTests {
    private BeetleTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static void begins(GreatBeetle b, ServerPlayer p, int t) {
        if (t != 2) return;
        b.join(p);
        b.begins((ServerLevel) b.level());
    }

    /** What it does to somebody's speed is less than a walk, and standing still it takes them off. */
    static void turn(GameTestHelper helper) {
        double[] ran = {0};
        Vec3[] pos = {Vec3.ZERO};
        ring(helper, FightMobs.GREAT_BEETLE.get(), 31, (b, p, t) -> {
            if (t < 2) return;
            begins(b, p, t);
            b.sees(b.homeAt().add(60, 20, 0));
            if (t < 6) {
                at(p, b.homeAt());
                pos[0] = p.position();
                return;
            }
            if (t == 6) b.does("DANCES");
            if (b.act() != Act.LONGS && b.act() != Act.TURNS) {
                if (ran[0] > 0 || t > 200) {
                    check(helper, ran[0] > 8.5 && ran[0] < 12.5, "a turn should carry somebody ten blocks or so: " + ran[0]);
                    check(helper, b.runsTo().x > 0.99, "and toward the light: " + b.runsTo());
                    // A walk is 4.3 blocks a second.
                    check(helper, ran[0] / GreatBeetle.TURN * 20 < 3.6, "slower than a walk: " + ran[0] / GreatBeetle.TURN * 20);
                    done(helper, b, p);
                }
                return;
            }
            // Walked for them, as the game would: what's pushed on them, and the ground's drag.
            Vec3 v = p.getDeltaMovement();
            ran[0] += v.x;
            pos[0] = pos[0].add(v.x, 0, v.z);
            p.snapTo(b.homeAt().x, b.homeAt().y, b.homeAt().z);
            p.setOnGround(true);
            p.setDeltaMovement(v.x * 0.546, 0, v.z * 0.546);
        });
    }

    /** Somebody can put one down, the ground goes by it, and they can have it back. Nothing else can be put there. */
    static void sun(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_BEETLE.get(), 31, (b, p, t) -> {
            if (t < 2) return;
            begins(b, p, t);
            if (t < 4) return;
            ServerLevel level = helper.getLevel();
            p.setGameMode(GameType.SURVIVAL);
            check(helper, !puts(level, p, BlockPos.containing(b.homeAt()).offset(10, 0, 0), Blocks.TORCH), "its ground shouldn't take a torch");
            // One side and then the other, so that no star's to thank for both.
            for (int side : new int[]{1, -1}) {
                BlockPos at = BlockPos.containing(b.homeAt()).offset(10 * side, 0, 0);
                check(helper, puts(level, p, at, ModBlocks.MICRO_SUN.get()), "its ground should take a little sun");
                b.looksUp();
                check(helper, b.runsTo().x * side > 0.99, "the ground should run to it: " + b.runsTo());
                at(p, Vec3.atBottomCenterOf(at).add(-side * 2, 0, 0));
                p.gameMode.destroyBlock(at);
                check(helper, level.isEmptyBlock(at), "whoever put it there should be able to have it back");
            }
            BlockPos under = BlockPos.containing(b.homeAt()).offset(8, -1, 0);
            p.gameMode.destroyBlock(under);
            check(helper, !level.isEmptyBlock(under), "but not the ground");
            done(helper, b, p);
        });
    }

    private static boolean puts(ServerLevel level, ServerPlayer p, BlockPos at, Block what) {
        level.setBlock(at, what.defaultBlockState(), 3);
        var put = new EntityPlaceEvent(BlockSnapshot.create(level.dimension(), level, at), Blocks.AIR.defaultBlockState(), p);
        NeoForge.EVENT_BUS.post(put);
        if (put.isCanceled()) level.removeBlock(at, false);
        return !put.isCanceled();
    }

    static void rift(GameTestHelper helper) {
        int[] when = {0};
        ring(helper, FightMobs.GREAT_BEETLE.get(), 31, (b, p, t) -> {
            if (t < 2) return;
            begins(b, p, t);
            p.hurtTime = 0;
            if (t == 5) b.does("SCRAPES");
            // It aims, and then they aren't there.
            at(p, b.homeAt().add(when[0] > 0 || t > 14 ? new Vec3(0, 0, -11) : new Vec3(8, 0, 0)));
            if (b.act() == Act.RAKES) when[0] = t;
            if (when[0] == 0 || b.act() == Act.RAKES) {
                check(helper, t < 80, "it never went: " + b.act());
                return;
            }
            check(helper, b.rifts() == 1, "a miss should plough a rift: " + b.rifts());
            done(helper, b, p);
        });
    }

    static void fifth(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_BEETLE.get(), 31, (b, p, t) -> {
            if (t < 2) return;
            begins(b, p, t);
            at(p, b.homeAt().add(0, -4, 24));
            if (t == 5) b.does("FIVE");
            if (t < 90) return;
            check(helper, b.form() == 1 && Math.abs(b.left() - 0.8) < 0.01, "the fifth should split it and cost a fifth: " + b.form() + " " + b.left());
            check(helper, b.rifts() == 0 && b.ember() != null, "and the ember's out");
            done(helper, b, p);
        });
    }

    static void mend(GameTestHelper helper) {
        int[] at = {0};
        ring(helper, FightMobs.GREAT_BEETLE.get(), 31, (b, p, t) -> {
            if (t < 2) return;
            begins(b, p, t);
            at(p, b.homeAt().add(0, 0, -10));
            // Nothing of its own until then, or what it does in the meantime is up to chance.
            if (t < 65) b.does("LOOKS");
            if (t == 65) b.does("MENDS");
            if (t == 70) {
                check(helper, b.act() == Act.MENDS && b.rifts() == 1, "it should be mending: " + b.act());
                // Each fighter more takes as much again to stop it, and somebody from the next test can be near enough to be one.
                wound(b, p, 60 * Math.max(1, b.fighters(helper.getLevel()).size()));
                at[0] = t;
            }
            if (t == 72) {
                check(helper, b.act() == Act.SCRAPES, "stopped, it should rake: " + b.act());
                check(helper, b.rifts() == 1, "and the rift's still open");
                done(helper, b, p);
            }
        });
    }

    static void ember(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_BEETLE.get(), 31, (b, p, t) -> {
            if (t < 2) return;
            begins(b, p, t);
            if (t == 5) b.does("SPLIT");
            if (t < 70) {
                at(p, b.homeAt().add(0, 0, -9));
                return;
            }
            if (t == 70) {
                b.does("REACHES");
                b.setPos(b.homeAt().add(9, 0, 0));
                Vec3 e = b.ember().position();
                at(p, e.add(0, 0, -3));
                b.ember().hurtServer(helper.getLevel(), p.damageSources().playerAttack(p), 8);
                check(helper, b.act() == Act.CHASES, "it should go after it: " + b.act());
            }
            if (t < 140) return;
            check(helper, b.ember().position().subtract(b.homeAt()).z > 6, "it should have rolled: " + b.ember().position().subtract(b.homeAt()));
            check(helper, b.distanceTo(b.ember()) < 6, "and the beetle's with it: " + b.distanceTo(b.ember()));
            done(helper, b, p);
        });
    }

    static void ends(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_BEETLE.get(), 31, (b, p, t) -> {
            if (t < 2) return;
            begins(b, p, t);
            if (b.isAlive()) at(p, b.homeAt().add(0, 0, -8));
            if (t == 5) b.does("SPLIT");
            if (t == 70) b.does("ENDS");
            if (b.isAlive()) {
                check(helper, t < 240, "it never ended: " + b.act());
                return;
            }
            var all = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(b.homeAt(), b.homeAt()).inflate(30), e -> e.getItem().is(Items.FIRE_CHARGE));
            check(helper, !all.isEmpty(), "the ember should be left, still hot");
            done(helper, b, p);
        });
    }

    /** It minds nobody until its crust is struck. */
    static void struck(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_BEETLE.get(), 31, (b, p, t) -> {
            at(p, b.homeAt().add(0, 0, 5));
            if (t < 20) return;
            check(helper, b.act() == Act.PUSHES, "it shouldn't mind anybody yet: " + b.act());
            var e = new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock(p, net.minecraft.core.BlockPos.containing(b.homeAt()).below(), net.minecraft.core.Direction.UP, net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock.Action.START);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(e);
            check(helper, b.act() == Act.LOOKS, "striking the crust should begin it: " + b.act());
            done(helper, b, p);
        });
    }
}
