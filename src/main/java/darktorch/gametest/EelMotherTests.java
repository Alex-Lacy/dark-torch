package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.EelMother;
import darktorch.fight.EelMother.Act;
import darktorch.fight.FightMobs;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

/** The Eel-mother: it's the egg she's after, three good blows make her let go of it, and a way left open is a way to end it. */
final class EelMotherTests {
    private EelMotherTests() {}

    private static void to(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    /** Her hulk is put down with its stern high enough over the floor of the test for all of it. */
    private interface Each {
        void tick(EelMother b, ServerPlayer p, int since);
    }

    private static void hulk(GameTestHelper helper, Each each) {
        ring(helper, FightMobs.EEL_MOTHER.get(), 20, (b, p, t) -> {
            if (t == 1) {
                b.home(b.home().add(0, 24, -16), 0);
                b.arena().now(helper.getLevel(), BlockPos.containing(b.home()));
                for (var q : helper.getLevel().getEntities(b, b.getBoundingBox().inflate(50), e -> e instanceof darktorch.fight.Prop)) q.discard();
            }
            if (t == 1) to(p, b.home().add(0, 0, 2));
            if (t > 2) each.tick(b, p, t);
        });
    }

    private static void lifts(EelMother b, ServerPlayer p) {
        b.egg().interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
    }

    private static void blow(ServerLevel level, EelMother b, ServerPlayer p) {
        b.damageCooldownTime = 0;
        b.hurtServer(level, level.damageSources().playerAttack(p), 12);
    }

    /** She comes for the egg where it lies, and not for whoever's nearer. */
    static void egg(GameTestHelper helper) {
        int[] seen = {0};
        hulk(helper, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (t < 5) to(p, b.home().add(0, 0, 2));
            if (t == 5) {
                check(helper, b.act() == Act.WAITS && b.egg() != null, "she should be waiting, and the egg in its net");
                lifts(b, p);
                check(helper, b.carries(p) && b.act() == Act.LURKS, "lifting it begins it: " + b.act());
            }
            if (t > 5 && t < 30) to(p, b.home().add(-5, 0, 6));
            if (t == 30) {
                check(helper, b.egg().getY() > p.getY() + 1.5, "it should be over their head");
                p.setYRot(-90);
                p.setXRot(20);
                p.setYHeadRot(-90);
                p.setShiftKeyDown(true);
            }
            if (t > 30) to(p, b.home().add(-6, 0, 8));
            if (t == 34) {
                p.setShiftKeyDown(false);
                check(helper, !b.carries(p), "sneaking throws it");
            }
            if (b.act() == Act.LUNGES && b.act() != b.before() && seen[0] == 0) seen[0] = t;
            if (seen[0] > 0 && t == seen[0] + EelMother.BITES + 1) {
                check(helper, b.position().subtract(b.egg().position()).horizontalDistance() < 3, "at the egg: " + b.position().subtract(b.egg().position()));
                check(helper, b.position().subtract(p.position()).horizontalDistance() > 3, "and not at them");
                check(helper, b.held() == null, "and has nobody");
                done(helper, b, p);
            }
            check(helper, t < 400, "she never came: " + b.act() + " " + b.egg().position().subtract(b.home()));
        });
    }

    /** Whoever has the egg when she comes is held, and one blow has them out. With it in her mouth it takes three. */
    static void blows(GameTestHelper helper) {
        int[] seen = {0, 0, 0};
        hulk(helper, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (t == 5) lifts(b, p);
            if (t > 5 && seen[0] == 0 && b.held() == null) to(p, b.home().add(0, 0, 4));
            if (t > 70 && b.held() != null && seen[0] == 0) seen[0] = t;
            if (seen[0] > 0 && t == seen[0] + 5) {
                check(helper, p.isPassenger() && !b.carries(p), "she should have them, and they not the egg");
                blow(level, b, p);
                check(helper, !p.isPassenger() && b.held() == null, "a blow should have them out");
            }
            if (seen[0] > 0 && t > seen[0] + 5 && seen[2] == 0) to(p, b.home().add(-6, 0, 2));
            if (seen[0] > 0 && b.holds() && seen[1] == 0) seen[1] = t;
            if (seen[1] > 0 && t > seen[1] && t <= seen[1] + 30 && (t - seen[1]) % 10 == 0) {
                check(helper, b.holds(), "two shouldn't be enough");
                blow(level, b, p);
            }
            if (seen[1] > 0 && t == seen[1] + 31) {
                check(helper, !b.holds() && b.act() == Act.DROPS, "and three should: " + b.act());
                done(helper, b, p);
            }
            check(helper, t < 700, "it never got that far: " + b.act() + " " + seen[0] + " " + seen[1]);
        });
    }

    private static void half(ServerLevel level, EelMother b, ServerPlayer p) {
        b.setHealth(b.getMaxHealth() * 0.502f);
        blow(level, b, p);
    }

    /** With the hatches left open she goes home, and that's the end of it. */
    static void home(GameTestHelper helper) {
        int[] seen = {0};
        hulk(helper, (b, p, t) -> {
            if (t == 5) lifts(b, p);
            to(p, b.home().add(-6, 0, 1));
            if (t == 70) half(helper.getLevel(), b, p);
            if (t == 72) check(helper, b.act() == Act.CHANGES, "she should change at half: " + b.act() + " " + b.left());
            if (t == 140) check(helper, b.form() == 1 && b.holds() && !b.carries(p), "and have the egg");
            if (b.act() == Act.LAYS && seen[0] == 0) seen[0] = t;
            if (seen[0] > 0 && t == seen[0] + EelMother.LAY + 2) {
                check(helper, b.left() > 0.4 && b.isAlive(), "nobody has killed her");
                check(helper, !helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, b.getBoundingBox().inflate(12)).isEmpty(), "and there should be something for it");
                done(helper, b, p);
            }
            check(helper, t < 1500, "she never got there: " + b.act() + " " + b.position().subtract(b.home()));
        });
    }

    /** One that's dropped shut holds her ten seconds, once. */
    static void hatch(GameTestHelper helper) {
        int[] seen = {0};
        hulk(helper, (b, p, t) -> {
            if (t == 5) lifts(b, p);
            to(p, b.home().add(-6, 0, 1));
            if (t == 70) half(helper.getLevel(), b, p);
            if (t == 134) {
                for (var q : helper.getLevel().getEntitiesOfClass(darktorch.fight.Prop.class, b.getBoundingBox().inflate(40))) if (q.kind().equals("lever")) q.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
                check(helper, b.shut(0) && b.shut(1), "they should all be shut");
            }
            if (b.act() == Act.SHOULDERS && seen[0] == 0) seen[0] = t;
            if (seen[0] > 0 && t == seen[0] + 190) check(helper, b.act() == Act.SHOULDERS, "still at it: " + b.act());
            if (seen[0] > 0 && t == seen[0] + 204) {
                check(helper, b.act() == Act.RACES, "and then through it: " + b.act());
                check(helper, !b.shut(0), "and it's open");
                done(helper, b, p);
            }
            check(helper, t < 700, "she never came to it: " + b.act());
        });
    }
}
