package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.FightMobs;
import darktorch.fight.Hunter;
import darktorch.fight.Hunter.Act;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** The hunter in the tide: it knows what moves the tide, and nothing else. */
final class HunterTests {
    private HunterTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    /** In the water by the ribs, going about, with the tide at a ledge. */
    private static void in(Hunter b) {
        b.flood(16);
        b.does("PASSES");
        b.lies(b.home().add(-20, 0, 0), new Vec3(1, 0, 0));
    }

    private static Vec3 ledge(Hunter b, int rib) {
        return b.home().add(Hunter.rib(rib)).add(2.6, 16, 0);
    }

    static void hears(GameTestHelper helper) {
        ring(helper, FightMobs.TIDE_HUNTER.get(), 62, (b, p, t) -> {
            if (t < 62) return;
            if (t == 62) in(b);
            if (t < 66) {
                at(p, ledge(b, 3).add(0, 0, -2));
                return;
            }
            p.setShiftKeyDown(t < 110);
            p.setPose(t < 110 ? net.minecraft.world.entity.Pose.CROUCHING : net.minecraft.world.entity.Pose.STANDING);
            Vec3 to = ledge(b, 3).add(0, 0, -2 + (t % 40) * 0.1);
            p.setKnownMovement(new Vec3(0, 0, 0.1));
            p.setPos(to);
            p.setOnGround(true);
            if (t == 109) check(helper, b.rings().isEmpty(), "sneaking makes no ring");
            if (t < 111 || b.rings().isEmpty()) {
                check(helper, t < 180, "walking should");
                return;
            }
            check(helper, b.rings().getFirst().bright == Hunter.FAINT, "a faint one: " + b.rings().getFirst().bright);
            done(helper, b, p);
        });
    }

    /** It comes up where the ring was, whoever's standing somewhere else. */
    static void strikes(GameTestHelper helper) {
        Vec3[] was = {null};
        ring(helper, FightMobs.TIDE_HUNTER.get(), 62, (b, p, t) -> {
            if (t < 62) return;
            if (t == 62) in(b);
            at(p, ledge(b, 3));
            if (t == 64) {
                was[0] = b.home().add(5, 16, 0);
                b.ring(helper.getLevel(), was[0], Hunter.BRIGHT, null);
            }
            if (b.act() == Act.STRIKES && b.lift() > 11.5) {
                check(helper, b.position().subtract(was[0]).horizontalDistance() < 1, "under the ring: " + b.position().subtract(was[0]));
                Vec3 head = b.line(b.position(), 1, 1, 1)[0];
                check(helper, head.y > b.tide() + 2, "and up out of the tide: " + (head.y - b.tide()));
                check(helper, p.hurtTime == 0, "nobody else is touched");
                done(helper, b, p);
            }
            check(helper, t < 400, "it never struck: " + b.act());
        });
    }

    /** Rings laid one after another round a rib wind it up, and then it can be hurt half as much again. */
    static void led(GameTestHelper helper) {
        int[] next = {0};
        double[] most = {0};
        ring(helper, FightMobs.TIDE_HUNTER.get(), 62, (b, p, t) -> {
            if (t < 62) return;
            if (t == 62) in(b);
            at(p, ledge(b, 3));
            most[0] = Math.max(most[0], b.wound(3));
            if (t > 64 && b.act() == Act.PASSES && b.rings().stream().allMatch(r -> t - 64 > 0 && r.born < b.tickCount - 10)) {
                // As somebody would, a quarter further round each time.
                double a = Math.PI + next[0]++ * Math.PI / 2;
                Vec3 at = b.home().add(Hunter.rib(3)).add(Math.cos(a) * 6.5, 16, Math.sin(a) * 6.5);
                b.ring(helper.getLevel(), at, Hunter.BRIGHTEST, null);
            }
            if (b.act() == Act.FOULED) {
                check(helper, b.caught() == 4 && next[0] <= 8, "caught on the fourth rib after " + next[0] + " rings: " + b.caught());
                float had = b.left();
                FightGameTests.wound(b, p, 40);
                check(helper, Math.abs(had - b.left() - 60 / b.pool()) < 0.001, "half as much again: " + (had - b.left()) * b.pool());
                done(helper, b, p);
            }
            check(helper, t < 1500, "it was never wound: " + most[0] + " degrees after " + next[0] + " rings");
        });
    }

    static void two(GameTestHelper helper) {
        boolean[] later = {false};
        int[] from = {0};
        ring(helper, FightMobs.TIDE_HUNTER.get(), 62, (b, p, t) -> {
            if (t < 62) return;
            if (t == 62) in(b);
            at(p, ledge(b, 0));
            Vec3 one = b.home().add(-8, 16, 0), two = b.home().add(10, 16, 0);
            if (t == 64 || later[0] && t == from[0]) {
                b.ring(helper.getLevel(), one, Hunter.BRIGHT, null);
                b.ring(helper.getLevel(), two, Hunter.BRIGHT, null);
            }
            if (b.act() == Act.SPLITS) {
                check(helper, !later[0], "it doesn't do that twice over");
                check(helper, Math.abs(b.getX() - b.home().x - 1) < 6, "between them: " + (b.getX() - b.home().x));
                later[0] = true;
                from[0] = t + 5;
                b.changes();
                in(b);
            }
            if (b.act() == Act.JOINS) {
                check(helper, later[0], "only once it's the Prince");
                done(helper, b, p);
            }
            check(helper, t < 900, "it never did: " + b.act());
        });
    }

    /** At a tenth it runs, and can only be finished wound round something. */
    static void ends(GameTestHelper helper) {
        ring(helper, FightMobs.TIDE_HUNTER.get(), 62, (b, p, t) -> {
            if (t < 62) return;
            if (t == 62) {
                in(b);
                b.setHealth(b.getMaxHealth() * 0.57f);
                FightGameTests.wound(b, p, 200);
                check(helper, Math.abs(b.left() - 0.55) < 0.002, "it stops at the change: " + b.left());
            }
            at(p, ledge(b, 0));
            if (t == 64) {
                check(helper, b.act() == Act.SINKS, "it should sink: " + b.act());
                b.changes();
                in(b);
                b.setHealth(b.getMaxHealth() * 0.11f);
                FightGameTests.wound(b, p, 200);
            }
            if (t == 70) {
                check(helper, b.act() == Act.RUNS, "and run: " + b.act());
                float had = b.left();
                FightGameTests.wound(b, p, 200);
                check(helper, b.left() == had, "out of reach");
                b.does("CATCH");
            }
            if (t > 72 && t < 340 && b.act() != Act.ENDS) FightGameTests.wound(b, p, 200);
            if (t == 340) check(helper, b.act() == Act.ENDS, "it should have been finished: " + b.act() + " " + b.left());
            if (!b.isRemoved()) return;
            var left = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(b.home(), b.home()).inflate(40));
            check(helper, !left.isEmpty(), "something should be left on the rib");
            done(helper, b, p);
        });
    }

    /** A minute with nothing moving the tide and it goes back down, no better than it was, till the bell's rung again. */
    static void sinks(GameTestHelper helper) {
        float[] had = {0};
        int[] when = {0};
        ring(helper, FightMobs.TIDE_HUNTER.get(), 62, (b, p, t) -> {
            if (t < 62) return;
            at(p, ledge(b, 3).add(0, 8, 0));
            if (t == 62) {
                in(b);
                b.ring(helper.getLevel(), b.home().add(5, 16, 0), Hunter.BRIGHT, null);
                b.setHealth(b.getMaxHealth() * 0.8f);
                had[0] = b.left();
            }
            if (b.act() == Act.WAITS && when[0] == 0) {
                check(helper, t - 62 >= 1200, "not before a minute: " + (t - 62));
                check(helper, b.left() == had[0], "it keeps its wounds: " + b.left());
                when[0] = t;
                b.begins(helper.getLevel());
                check(helper, b.act() == Act.COMES && b.left() == had[0], "and comes again as it was: " + b.act() + " " + b.left());
                done(helper, b, p);
                return;
            }
            check(helper, t < 1500, "it should have gone by now: " + b.act());
        });
    }
}
