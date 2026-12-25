package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.FightMobs;
import darktorch.fight.Wrestler;
import darktorch.fight.Wrestler.Act;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** The Wrestler: that he gets away from somebody who lets him, by the seam or by a door, and doesn't from somebody who won't. */
final class WrestlerTests {
    private WrestlerTests() {}

    /** Along the ground toward a place, at so many blocks a tick. */
    private static void walks(ServerPlayer p, Vec3 to, double pace) {
        Vec3 left = to.subtract(p.position()).multiply(1, 0, 1);
        if (left.length() > pace) left = left.normalize().scale(pace);
        p.snapTo(p.getX() + left.x, to.y, p.getZ() + left.z);
        p.setOnGround(true);
    }

    /** A blow is only a push on somebody's own screen, so the test does what the screen would. */
    private static Vec3 thrown(ServerPlayer p) {
        Vec3 v = p.getDeltaMovement().multiply(1, 0, 1);
        p.setDeltaMovement(Vec3.ZERO);
        return v.length() > 0.3 ? v.scale(7.6) : Vec3.ZERO;
    }

    static void still(GameTestHelper helper) {
        ring(helper, FightMobs.WRESTLER.get(), 24, (b, p, t) -> {
            if (t == 0) p.snapTo(b.home().x, b.home().y, b.home().z + 1);
            if (t == 5) b.begins(helper.getLevel());
            if (t == 7) check(helper, b.act() == Act.RISES && b.seam(p) > 0, "he's standing over them: " + b.act());
            if (t < 5) return;
            Vec3 v = thrown(p);
            if (v != Vec3.ZERO) p.snapTo(p.getX() + v.x, b.home().y, p.getZ() + v.z);
            p.setOnGround(true);
            check(helper, t < 1800, "he should have got away in the first lamp: " + b.act() + " " + b.seam(p));
            if (b.act() == Act.GONE) done(helper, b, p);
        });
    }

    static void morning(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.WRESTLER.get(), 24, (b, p, t) -> {
            if (t == 0) p.snapTo(b.home().x, b.home().y, b.home().z + 1);
            if (t == 5) b.begins(helper.getLevel());
            if (t < 6) return;
            // Somebody lamed, walking, who goes back to him each time and knows the doors.
            if (t == 60) b.night(4300);
            Vec3 v = thrown(p);
            if (v != Vec3.ZERO) p.snapTo(p.getX() + v.x, b.home().y, p.getZ() + v.z);
            boolean going = switch (b.act()) {
                case TURNS, GOES, SETS, OPENS, STOOPS -> true;
                default -> false;
            };
            Vec3 to = going && b.doorway() != null ? b.doorway() : b.position().add(p.position().subtract(b.position()).normalize().scale(1.6));
            walks(p, to, 0.18);
            if (b.act() == Act.SETS) seen[0]++;
            check(helper, b.act() != Act.GONE, "he got away: " + b.before() + " at " + b.night() + " seam " + b.seam(p));
            if (b.act() != Act.LEAVES) return;
            check(helper, seen[0] > 40, "and he'd put them out of a doorway more than once: " + seen[0]);
            done(helper, b, p);
        });
    }

    static void door(GameTestHelper helper) {
        ring(helper, FightMobs.WRESTLER.get(), 24, (b, p, t) -> {
            if (t == 0) p.snapTo(b.home().x, b.home().y, b.home().z + 1);
            if (t == 5) b.begins(helper.getLevel());
            if (t < 6) return;
            if (t == 60) b.night(3795);
            // Always at his back, and never in his way.
            p.setDeltaMovement(Vec3.ZERO);
            walks(p, b.position().subtract(Vec3.directionFromRotation(0, b.getYRot()).scale(1.6)), 0.6);
            if (b.act() == Act.GONE) {
                check(helper, b.night() > 3800, "through a door, with the seam still whole");
                done(helper, b, p);
            }
            check(helper, t < 700, "he never got through one: " + b.act());
        });
    }

    static void lames(GameTestHelper helper) {
        int[] hits = {0};
        ring(helper, FightMobs.WRESTLER.get(), 24, (b, p, t) -> {
            if (t == 0) p.snapTo(b.home().x, b.home().y, b.home().z + 1);
            if (t == 5) b.begins(helper.getLevel());
            if (t < 62) return;
            if (t == 62) b.night(1900);
            p.setDeltaMovement(Vec3.ZERO);
            if (hits[0] < 3 && (t - 62) % 40 == 0) b.does("TOUCHES");
            if (hits[0] >= 3 && (t - 62) % 40 == 0) b.does("THROWS");
            // Near his left hand for a touch, and in front of him for a throw, with next to nothing left.
            p.snapTo(b.position().x + Vec3.directionFromRotation(0, b.getYRot() - (hits[0] < 3 ? 60 : 0)).x * 1.5, b.home().y, b.position().z + Vec3.directionFromRotation(0, b.getYRot() - (hits[0] < 3 ? 60 : 0)).z * 1.5);
            p.setHealth(1.5f);
            if ((t - 62) % 40 == 30) {
                hits[0]++;
                check(helper, p.isAlive(), "he never takes the last of it");
                if (hits[0] == 1) check(helper, b.limps(p) && b.seam(p) > 90, "the first touch lames: " + b.limps(p));
                if (hits[0] == 2) check(helper, b.seam(p) < 95, "the second thins the seam: " + b.seam(p));
                if (hits[0] < 6) return;
                b.discard();
                check(helper, p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).getModifiers().isEmpty(), "and it goes when he does");
                done(helper, b, p);
            }
        });
    }

    static void brings(GameTestHelper helper) {
        int[] did = {0};
        ring(helper, FightMobs.WRESTLER.get(), 24, (b, p, t) -> {
            if (t == 0) p.snapTo(b.home().x, b.home().y, b.home().z + 1);
            if (t == 5) b.begins(helper.getLevel());
            if (t < 60) return;
            Vec3 at = b.position().add(Vec3.directionFromRotation(0, b.getYRot()).scale(1.6));
            if (did[0] == 0) {
                if (t == 60) p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
                if (!p.isUsingItem() && !p.getCooldowns().isOnCooldown(p.getOffhandItem())) p.startUsingItem(InteractionHand.OFF_HAND);
                if (b.act() == Act.LOCKED || b.act() == Act.WRENCHES) p.snapTo(at.x, at.y, at.z);
                p.setOnGround(true);
                p.doTick();
                check(helper, t < 260, "he never took hold of the shield: " + b.act());
                if (!p.getCooldowns().isOnCooldown(p.getOffhandItem())) return;
                check(helper, b.act() == Act.WRENCHES || b.act() == Act.THROWS, "with both hands to the rim: " + b.act());
                p.stopUsingItem();
                did[0] = t;
                return;
            }
            check(helper, t < did[0] + 200, "he never reached up");
            // Off the ground, over him, for good.
            if (b.act() != Act.PLUCKS || b.age(0) < 0) {
                p.snapTo(b.getX() + 1, b.getY() + 3, b.getZ());
                p.setOnGround(false);
                did[0] = Math.max(did[0], 1);
                return;
            }
            p.setOnGround(p.getY() < b.home().y + 0.5);
            if (p.getY() < b.home().y + 0.5) done(helper, b, p);
        });
    }
}
