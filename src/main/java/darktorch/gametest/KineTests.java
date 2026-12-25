package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.fight.FightMobs;
import darktorch.fight.Kine;
import darktorch.fight.LeanKine;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** What the lean kine's fight stands on: how long a store lasts them, and what comes back out. */
final class KineTests {
    private KineTests() {}

    private interface Each {
        void tick(LeanKine yard, ServerPlayer p, int since);
    }

    private static void yard(GameTestHelper helper, int full, int sheaves, Each each) {
        ring(helper, FightMobs.LEAN_KINE.get(), 44, (y, p, t) -> {
            if (t == 2) y.lean(helper.getLevel(), full, sheaves);
            if (t < 2) return;
            // Out of the way, and in the fight.
            if (t % 5 == 0) p.snapTo(y.getX(), y.getY() + 30, y.getZ() + 40);
            each.tick(y, p, t - 2);
        });
    }

    static void sixty(GameTestHelper helper) {
        int[] at = {0};
        yard(helper, 1, LeanKine.HOLDS, (y, p, t) -> {
            if (y.herd().isEmpty()) return;
            Kine k = y.herd().getFirst();
            if (k.feeding() && at[0] == 0) at[0] = t;
            // Two seconds a sheaf, and sixty of them.
            if (at[0] > 0 && t == at[0] + 401) {
                check(helper, Math.abs(y.stored(0) - 50) <= 1, "twenty seconds should be ten sheaves: " + y.stored(0));
                done(helper, y, p);
            }
            check(helper, t < 880, "it never ate: " + k.act() + " at " + k.position().subtract(y.position()));
        });
    }

    static void doors(GameTestHelper helper) {
        yard(helper, 2, LeanKine.HOLDS, (y, p, t) -> {
            if (t == 1) y.does("HERD");
            Set<Integer> at = new HashSet<>();
            for (Kine k : y.herd()) if (k.bin() >= 0) check(helper, at.add(k.bin()), "two of them at one door");
            if (t < 600) return;
            check(helper, y.herd().size() == 7, "all seven should be up by now: " + y.herd().size());
            check(helper, at.size() == 3, "three bins should have one each: " + at.size());
            done(helper, y, p);
        });
    }

    static void bread(GameTestHelper helper) {
        int[] at = {0};
        yard(helper, 0, 0, (y, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (t == 1) level.addFreshEntity(new ItemEntity(level, y.getX(), y.getY() + 0.5, y.getZ(), new ItemStack(Items.BREAD, 64), 0, 0, 0));
            if (y.herd().isEmpty()) return;
            Kine k = y.herd().getFirst();
            if (k.feeding() && at[0] == 0) at[0] = t;
            if (at[0] > 0 && !k.feeding()) {
                check(helper, t - at[0] <= 45, "a stack of bread should only hold it two seconds: " + (t - at[0]));
                done(helper, y, p);
            }
            check(helper, t < 880, "it never found the bread: " + k.act());
        });
    }

    static void back(GameTestHelper helper) {
        int[] at = {0};
        yard(helper, 1, LeanKine.HOLDS, (y, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (y.herd().isEmpty() && at[0] == 0) return;
            if (at[0] == 0 && y.stored(0) <= 47) at[0] = t;
            if (at[0] == 0) {
                check(helper, t < 860, "it never ate");
                return;
            }
            var all = y.getBoundingBox().inflate(40);
            var cows = level.getEntitiesOfClass(Cow.class, all);
            if (cows.isEmpty()) {
                y.herd().getFirst().setHealth(20);
                if (t % 41 == 0) wound((Kine) y.herd().getFirst(), p, 5000);
                return;
            }
            int sheaves = level.getEntitiesOfClass(ItemEntity.class, all, e -> e.getItem().is(FightMobs.SHEAF.get())).stream().mapToInt(e -> e.getItem().getCount()).sum();
            check(helper, cows.size() == 1 && sheaves == 10, "one cow and ten sheaves should come back out: " + cows.size() + " " + sheaves);
            done(helper, y, p);
        });
    }

    static void line(GameTestHelper helper) {
        int[] seen = {0};
        yard(helper, 0, 0, (y, p, t) -> {
            if (t == 1) y.does("HERD");
            if (t == 2) y.empties();
            if (t == 420) y.does("LINE");
            if (t < 420) return;
            for (Kine k : y.herd()) if (k.act() == Kine.Act.GRAZES) {
                Vec3 off = k.position().subtract(y.position());
                double lane = (k.index() - 3) * 7;
                // A bin in the way turns it out of its own lane, though nobody else is hit there.
                check(helper, Math.abs(off.x - lane) < 6.2, "it left its lane: " + off.x + " from " + lane);
                seen[0]++;
            }
            if (seen[0] > 0 && y.herd().stream().noneMatch(Kine::inLine)) {
                check(helper, seen[0] > 100, "that was a short walk: " + seen[0]);
                done(helper, y, p);
            }
            check(helper, t < 890, "the line never crossed: " + y.herd().stream().map(k -> k.act().name()).toList());
        });
    }
}
