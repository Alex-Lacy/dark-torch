package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.FightMobs;
import darktorch.fight.Hinderer;
import darktorch.fight.Hinderer.Act;
import darktorch.fight.OncePerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The Hinderer: two seconds of looking brings it, a glance doesn't, and it can be fooled. */
final class HindererTests {
    private HindererTests() {}

    /** Three chests in a row to the north of whoever's looking. */
    private static BlockPos chest(Hinderer h, int n) {
        return BlockPos.containing(h.homeAt()).offset(n * 9 - 9, 0, -8);
    }

    private static void chests(ServerLevel level, Hinderer h) {
        for (int k = 0; k < 3; k++) level.setBlock(chest(h, k), Blocks.CHEST.defaultBlockState(), 3);
    }

    private static void look(ServerPlayer p, Vec3 at) {
        Vec3 to = at.subtract(p.getEyePosition());
        p.setYRot((float) Math.toDegrees(Math.atan2(-to.x, to.z)));
        p.setXRot((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
        p.setYHeadRot(p.getYRot());
    }

    private static boolean uses(ServerPlayer p, BlockPos at) {
        var e = net.neoforged.neoforge.common.CommonHooks.onRightClickBlock(p, InteractionHand.MAIN_HAND, at, new BlockHitResult(Vec3.atCenterOf(at), Direction.SOUTH, at, false));
        return !e.isCanceled();
    }

    static void glance(GameTestHelper helper) {
        ring(helper, FightMobs.HINDERER.get(), 24, (h, p, t) -> {
            Vec3 sky = p.getEyePosition().add(0, 10, 1);
            if (t == 0) {
                chests(helper.getLevel(), h);
                look(p, sky);
            }
            if (t == 20) look(p, Vec3.atCenterOf(chest(h, 0)));
            // 1.9 seconds.
            if (t == 58) look(p, sky);
            if (t < 90) check(helper, h.act() == Act.ROCKS, "a look that short should do nothing: " + h.act() + " at " + t);
            if (t == 90) look(p, Vec3.atCenterOf(chest(h, 0)));
            // A quarter of a second away in the middle of it.
            if (t == 110) look(p, sky);
            if (t == 115) look(p, Vec3.atCenterOf(chest(h, 0)));
            if (t > 90 && h.act() != Act.ROCKS) {
                check(helper, t >= 128 && t < 140, "it should be two seconds, glances forgiven: " + t);
                done(helper, h, p);
            }
            check(helper, t < 160, "it never noticed");
        });
    }

    /** They've had what it turns into before, so it only goes away. */
    static void fooled(GameTestHelper helper) {
        fools(helper, false);
    }

    /** The first time ever, it turns into it, and it's theirs and nobody else's. */
    static void shrinks(GameTestHelper helper) {
        fools(helper, true);
    }

    private static void fools(GameTestHelper helper, boolean first) {
        int[] at = {0, 0, 0};
        ring(helper, FightMobs.HINDERER.get(), 24, (h, p, t) -> {
            if (t == 0) {
                chests(helper.getLevel(), h);
                h.stands = Items.DIAMOND;
                {
                    boolean once = OncePerPlayer.gives(p, "hindering_step") && !OncePerPlayer.gives(p, "hindering_step");
                    OncePerPlayer.forgets(p, "hindering_step");
                    check(helper, once && !OncePerPlayer.had(p, "hindering_step"), "once is once, till it's forgotten");
                    if (!first) OncePerPlayer.gives(p, "hindering_step");
                }
            }
            if (at[1] == 3 && first) {
                check(helper, h.act() == Act.SHUTS, "it shouldn't leave: " + h.act());
                check(helper, t - at[0] < 120, "it never shrank: " + h.getScale());
                if (!h.isRemoved()) {
                    check(helper, !OncePerPlayer.had(p, "hindering_step"), "they haven't had it till it's there");
                    return;
                }
                var left = helper.getLevel().getEntitiesOfClass(ItemEntity.class, h.getBoundingBox().inflate(3), i -> i.getItem().is(Items.DIAMOND));
                check(helper, left.size() == 1 && OncePerPlayer.had(p, "hindering_step"), "one of them, where it sat: " + left.size());
                left.getFirst().discard();
                done(helper, h, p);
                return;
            }
            if (at[1] == 3) {
                check(helper, Hinderer.leftAlone(p), "three times should be enough");
                if (h.act() == Act.LEAVES) done(helper, h, p);
                return;
            }
            int now = at[1] % 2 == 0 ? 0 : 2;
            Vec3 on = Vec3.atCenterOf(chest(h, now));
            look(p, on);
            // It wants to see a step that way after the first time, and gets one.
            if (at[1] > 0 && at[2]++ == 15) {
                Vec3 step = on.subtract(p.position()).multiply(1, 0, 1).normalize();
                p.snapTo(p.getX() + step.x, p.getY(), p.getZ() + step.z);
            }
            if (at[1] == 1 && t - at[0] < 14) check(helper, h.act() == Act.SITS, "it shouldn't have moved yet: " + h.act());
            if (h.act() == Act.SITS && h.position().distanceTo(Vec3.atBottomCenterOf(chest(h, now))) < 3) {
                check(helper, !uses(p, chest(h, now)), "what it sits in front of shouldn't open");
                check(helper, uses(p, chest(h, 1)), "and the next one should");
                check(helper, h.fooled(p) == ++at[1] % 3, "that should have fooled it: " + h.fooled(p) + " of " + at[1]);
                at[0] = t;
                at[2] = 0;
            }
            check(helper, t < 1400, "it took too long: " + h.act() + " " + at[1] + " at " + h.position().subtract(h.homeAt()));
        });
    }

    static void trusts(GameTestHelper helper) {
        int[] at = {0};
        ring(helper, FightMobs.HINDERER.get(), 24, (h, p, t) -> {
            if (t == 0) chests(helper.getLevel(), h);
            look(p, Vec3.atCenterOf(chest(h, at[0] == 0 ? 0 : 2)));
            if (at[0] == 0 && h.act() == Act.SITS) {
                uses(p, chest(h, 1));
                at[0] = t;
            }
            if (at[0] > 0) check(helper, h.act() == Act.SITS, "it shouldn't trust only a stare any more: " + h.act());
            if (at[0] > 0 && t > at[0] + 120) done(helper, h, p);
            check(helper, t < 500, "it never sat: " + h.act());
        });
    }

    static void stood(GameTestHelper helper) {
        int[] at = {0};
        ring(helper, FightMobs.HINDERER.get(), 24, (h, p, t) -> {
            if (t == 0) chests(helper.getLevel(), h);
            if (at[0] == 0) look(p, Vec3.atCenterOf(chest(h, 0)));
            if (at[0] == 0 && h.act() == Act.SITS) at[0] = t;
            if (at[0] == 0) {
                check(helper, t < 400, "it never sat");
                return;
            }
            if (t == at[0] + 1) {
                check(helper, h.getBoundingBox().getXsize() == 5 && h.getBoundingBox().getYsize() == 3, "it should be five long and three high: " + h.getBoundingBox());
                p.snapTo(h.getX(), h.getY() + 3, h.getZ());
            }
            look(p, Vec3.atCenterOf(chest(h, 2)));
            if (t > at[0] + 1) check(helper, h.act() == Act.SITS, "it mustn't move with somebody on it: " + h.act());
            if (t > at[0] + 80) done(helper, h, p);
        });
    }

    /** The one in a doorway sits there from the first, goes to something else that's looked at, and gives up for good in the end. */
    static void doorway(GameTestHelper helper) {
        int[] at = {0};
        ring(helper, FightMobs.HINDERER.get(), 24, (h, p, t) -> {
            if (t == 0) {
                chests(helper.getLevel(), h);
                h.guards();
            }
            if (t < 60) {
                look(p, p.position().add(0, 0, 0.5));
                check(helper, h.act() == Act.SITS && h.position().distanceTo(h.homeAt()) < 0.2, "it should be sitting in the way: " + h.act());
                check(helper, h.getBoundingBox().getXsize() > 4 && h.getBoundingBox().getZsize() < 2, "across it: " + h.getBoundingBox());
                return;
            }
            if (at[0] == 0) {
                p.snapTo(h.homeAt().x + 6, h.homeAt().y, h.homeAt().z);
                look(p, Vec3.atCenterOf(chest(h, 2)));
                if (h.act() == Act.SITS && h.position().distanceTo(h.homeAt()) > 5) {
                    at[0] = t;
                    p.getPersistentData().putLong("darktorch_hinderer_done", p.level().getGameTime() + 24_000);
                    h.guards();
                }
                check(helper, t < 500, "it was never drawn off: " + h.act());
                return;
            }
            if (t == at[0] + 1) p.snapTo(h.homeAt().x, h.homeAt().y, h.homeAt().z + 4);
            if (h.act() == Act.ROCKS && h.position().distanceTo(h.homeAt()) > 5) done(helper, h, p);
            check(helper, t < at[0] + 400, "it should have let them by: " + h.act());
        });
    }
}
