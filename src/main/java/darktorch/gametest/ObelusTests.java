package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.fight.FightMobs;
import darktorch.fight.Obelus;
import darktorch.fight.Obelus.Act;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** What the Obelus's fight stands on: the ink goes where the pencil did, eight seconds after. */
final class ObelusTests {
    private ObelusTests() {}

    private interface Each {
        void tick(Obelus b, ServerPlayer p, int since, Vec3 middle);
    }

    private static void room(GameTestHelper helper, Each each) {
        Vec3 m = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
        ring(helper, FightMobs.OBELUS.get(), 15, (b, p, t) -> {
            if (t == 1) b.arena().now(helper.getLevel(), BlockPos.containing(m));
            if (t == 2) b.begins(helper.getLevel());
            if (t > 2) each.tick(b, p, t - 3, m);
        });
    }

    private static void to(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    static void inks(GameTestHelper helper) {
        Set<BlockPos> said = new HashSet<>();
        room(helper, (b, p, t, m) -> {
            to(p, m.add(3, 0, t < 2 ? 5 : -8));
            if (t == 0) to(p, m.add(3, 0, 5));
            if (t == 0) b.does("ACROSS");
            if (t == 1) said.addAll(b.pencilled().getFirst());
            if (t == 165) check(helper, b.barred(helper.getLevel()).isEmpty(), "it inked too soon");
            if (t < 188) return;
            check(helper, said.size() == 25 && b.barred(helper.getLevel()).equals(said), "the bar isn't where the line was: " + b.barred(helper.getLevel()).size() + " of " + said.size());
            BlockPos at = BlockPos.containing(m).offset(said.iterator().next());
            check(helper, helper.getLevel().getBlockState(at).is(Blocks.CONCRETE.black()), "and it isn't a wall");
            done(helper, b, p);
        });
    }

    static void reels(GameTestHelper helper) {
        int[] inked = {0};
        room(helper, (b, p, t, m) -> {
            to(p, m.add(3, 0, t < 2 ? 5 : -8));
            if (t == 0) b.does("ACROSS");
            if (t == 30) wound(b, p, 10);
            // Counted from the ink itself: its body can begin a few ticks after the test does.
            if (inked[0] == 0 && b.barred(helper.getLevel()).isEmpty()) {
                check(helper, t < 230, "it never inked: " + b.act());
                return;
            }
            if (inked[0] == 0) inked[0] = t;
            check(helper, b.act() == Act.REELS, "it should be reeling: " + b.act());
            if (t < inked[0] + 14) return;
            check(helper, b.getY() < m.y + 1.2, "with its hinge on the floor: " + (b.getY() - m.y));
            done(helper, b, p);
        });
    }

    static void placed(GameTestHelper helper) {
        room(helper, (b, p, t, m) -> {
            ServerLevel level = helper.getLevel();
            to(p, m.add(0, 0, 0));
            if (t < 3) return;
            BlockPos o = BlockPos.containing(m);
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (Math.max(Math.abs(x), Math.abs(z)) == 3) level.setBlock(o.offset(x, 0, z), Blocks.COBBLESTONE.defaultBlockState(), 3);
            check(helper, b.cell(p) == -1, "a room somebody builds isn't one it ruled: " + b.cell(p));
            done(helper, b, p);
        });
    }

    static void corner(GameTestHelper helper) {
        float[] was = {0, 0};
        room(helper, (b, p, t, m) -> {
            to(p, m.add(10.5, 0, 10.5));
            if (t == 0) b.does("CORNER");
            if (t == 188) check(helper, b.cell(p) > 5 && b.cell(p) <= 40, "the corner should be shut: " + b.cell(p));
            if (b.act() == Act.DOUBTS) was[0]++;
            if (was[0] > 0 && b.act() == Act.WIPES) {
                check(helper, was[0] >= 68, "it went black after " + was[0]);
                check(helper, p.hurtTime > 0 || p.getLastDamageSource() != null, "and nobody felt it");
                done(helper, b, p);
            }
            check(helper, t < 320, "it never doubted them: " + b.act() + " " + b.cell(p));
        });
    }
}
