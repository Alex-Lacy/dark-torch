package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.Atalanta;
import darktorch.fight.Atalanta.Act;
import darktorch.fight.FightMobs;
import darktorch.fight.Lame;
import java.util.function.BiConsumer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Atalanta: somebody runs her course at a steady pace, and throws what they're told to where they're told to. */
final class AtalantaTests {
    private AtalantaTests() {}

    /** Runs it at so many blocks a tick with empty hands, slower for each apple, and drops one at each of some places. */
    private static void race(GameTestHelper helper, int apples, double pace, double[] drops, BiConsumer<Atalanta, ServerPlayer> over) {
        double[] at = {0};
        int[] next = {0};
        ring(helper, FightMobs.ATALANTA.get(), 38, (b, p, t) -> {
            if (t == 0) {
                p.getInventory().clearContent();
                p.getInventory().add(new ItemStack(FightMobs.EVENING_APPLE.get(), apples));
            }
            if (t < 62) {
                p.snapTo(b.course(0));
                return;
            }
            if (t == 62) {
                p.interactOn(b.ribbon(), InteractionHand.MAIN_HAND, Vec3.ZERO);
                check(helper, b.act() == Act.COUNTS, "the ribbon starts it: " + b.act());
            }
            if (b.act() != Act.COUNTS && b.act() != Act.RUNS && b.act() != Act.TURNS && b.act() != Act.STEPS) {
                over.accept(b, p);
                return;
            }
            check(helper, t < 1800, "it never ended: " + b.hers() + " behind " + b.theirs());
            int has = p.getInventory().countItem(FightMobs.EVENING_APPLE.get());
            at[0] += pace * (1 - 0.04 * has);
            Vec3 to = b.course(at[0]);
            p.snapTo(to.x, to.y, to.z);
            p.setOnGround(true);
            if (next[0] >= drops.length || at[0] < drops[next[0]]) return;
            next[0]++;
            p.getInventory().getItem(0).shrink(1);
            ItemEntity i = new ItemEntity(helper.getLevel(), to.x, to.y + 0.3, to.z, new ItemStack(FightMobs.EVENING_APPLE.get()), 0, 0, 0);
            i.setThrower(p);
            i.setPickUpDelay(4000);
            helper.getLevel().addFreshEntity(i);
        });
    }

    private static void caught(GameTestHelper helper, Atalanta b, ServerPlayer p) {
        check(helper, b.act() == Act.SPEARS, "she should have caught them: " + b.act() + " at " + b.theirs());
        check(helper, b.theirs() < 190, "before the lawn's done: " + b.theirs());
        done(helper, b, p);
    }

    static void nothing(GameTestHelper helper) {
        race(helper, 3, 0.355, new double[0], (b, p) -> caught(helper, b, p));
    }

    /** Half as quick again makes her half as quick again too. */
    static void quick(GameTestHelper helper) {
        race(helper, 3, 0.53, new double[0], (b, p) -> caught(helper, b, p));
    }

    static void three(GameTestHelper helper) {
        int[] since = {0};
        race(helper, 4, 0.355, new double[] {82, 205, 300}, (b, p) -> {
            if (since[0]++ == 0) check(helper, b.act() == Act.GREETS, "three well thrown should do it: " + b.act() + " at " + b.theirs() + ", she's at " + b.hers() + " with " + b.apples());
            if (since[0] < 66) return;
            check(helper, p.getInventory().countItem(FightMobs.EVENING_APPLE.get()) == 0, "she should have set out the one that came home");
            var all = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(b.course(Atalanta.LENGTH), b.course(Atalanta.LENGTH)).inflate(8));
            check(helper, !all.isEmpty(), "with something for it");
            all.forEach(ItemEntity::discard);
            done(helper, b, p);
        });
    }

    /** Whoever she catches is hurt a little and has a leg fewer: no running, no racing, until they have rested. */
    static void lames(GameTestHelper helper) {
        int[] since = {0};
        race(helper, 3, 0.355, new double[0], (b, p) -> {
            int n = since[0]++;
            // Nobody plays a player made up for a test, so nothing ticks them either.
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
            if (n < Atalanta.SPEAR + 2) return;
            if (n == Atalanta.SPEAR + 2) check(helper, p.isAlive() && Lame.is(p), "her spear should have had their leg");
            if (n == Atalanta.SPEAR + 3) {
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                p.setSprinting(true);
            }
            if (n == Atalanta.SPEAR + 6) check(helper, !p.isSprinting(), "there's no running on one leg");
            if (n < Atalanta.SPEAR + 40) return;
            // Standing about isn't resting, when there's no camp.
            if (n < Atalanta.SPEAR + 40 + Lame.RESTS + 10) {
                check(helper, Lame.is(p), "it mended with no camp near");
                return;
            }
            p.interactOn(b.ribbon(), InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, b.act() == Act.WAITS, "she'd race somebody lame: " + b.act());
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent(p, false, false));
            check(helper, !Lame.is(p), "a night's sleep should mend it");
            done(helper, b, p);
        });
    }

    /** Off the ground by five blocks at once is no way to run. */
    static void flies(GameTestHelper helper) {
        ring(helper, FightMobs.ATALANTA.get(), 38, (b, p, t) -> {
            if (t == 0) p.getInventory().add(new ItemStack(FightMobs.EVENING_APPLE.get()));
            if (t < 6) p.snapTo(b.course(0));
            if (t == 6) p.interactOn(b.ribbon(), InteractionHand.MAIN_HAND, Vec3.ZERO);
            if (t == 12) {
                check(helper, b.act() == Act.COUNTS, "off they go: " + b.act());
                p.snapTo(b.course(30));
            }
            if (t < 14) return;
            check(helper, b.act() == Act.SHAKES, "that wasn't running: " + b.act());
            done(helper, b, p);
        });
    }
}
