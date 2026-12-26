package darktorch.gametest;

import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;
import static darktorch.gametest.FightGameTests.check;

import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import darktorch.fight.Seat;
import darktorch.fight.Watcher;
import darktorch.fight.Watcher.Act;
import darktorch.relic.Relics;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** The Watcher: who can wake it, how it follows, what shows it, and what it takes. */
final class WatcherTests {
    private WatcherTests() {}

    private static void court(GameTestHelper helper, FightGameTests.Each<Watcher> each) {
        ring(helper, FightMobs.WATCHER.get(), 28, (b, p, t) -> {
            if (t == 0) b.arena().now(helper.getLevel(), BlockPos.containing(b.home()));
            each.tick(b, p, t);
        });
    }

    private static void at(Watcher b, ServerPlayer p, double x, double z) {
        p.snapTo(b.home().x + x, b.home().y, b.home().z + z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
        p.fallDistance = 0;
    }

    /** Round a place, at a walk, so far out. */
    private static void round(Watcher b, ServerPlayer p, double x, double z, double r, int t) {
        double a = t * 0.22 / r;
        at(b, p, x + r * Math.cos(a), z + r * Math.sin(a));
    }

    private static void strike(Prop what, ServerPlayer p) {
        what.hurtServer(p.level(), p.damageSources().playerAttack(p), 8);
    }

    /** Anybody can sit in the throne. Nothing comes of it without a finished crown. */
    static void sits(GameTestHelper helper) {
        court(helper, (b, p, t) -> {
            if (t == 2) {
                at(b, p, 0, -14);
                check(helper, b.sits(helper.getLevel(), p) && p.getVehicle() instanceof Seat, "they should be sitting in it");
            }
            if (t == 40) {
                check(helper, b.act() == Act.WAITS, "it came to somebody without a crown: " + b.act());
                Relics.putOn(p, new ItemStack(Relics.CROWN_OF_SACRIFICE.get()));
            }
            if (t == 50) check(helper, b.act() == Act.SHOWS, "with the crown on it should come: " + b.act());
            if (t == 380) {
                check(helper, b.act() == Act.SHOWS, "it should wait until they get up: " + b.act());
                check(helper, b.position().subtract(b.home()).z < -6 && b.image() != null, "standing in the pool before the throne: " + b.position().subtract(b.home()));
            }
            if (t < 440) return;
            check(helper, !(p.getVehicle() instanceof Seat) && b.act() == Act.FOLLOWS, "but nobody keeps the throne by sitting still, and then it should follow: " + b.act());
            done(helper, b, p);
        });
    }

    /** It goes just where they went, a good way behind, and nothing touches it until a shard's light falls on it. */
    static void caught(GameTestHelper helper) {
        int[] rung = {0};
        court(helper, (b, p, t) -> {
            if (t < 1) return;
            // Round the middle shard, wide enough that they never meet it.
            round(b, p, 0, 2, 4.6, t);
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("TAUGHT");
            }
            if (t < 2) return;
            if (t < 500) check(helper, b.touches() == 0, "it caught somebody who never crossed its way, at " + t);
            if (rung[0] == 0) {
                wound(b, p, 20);
                check(helper, b.left() == 1, "it can't be hurt where it can't be seen");
                Prop shard = b.shards().getLast();
                double off = b.position().subtract(shard.position()).horizontalDistance();
                if (t < 200) return;
                check(helper, off < 7, "it should be going round after them: " + off);
                strike(shard, p);
                rung[0] = t;
                return;
            }
            if (b.act() == Act.CAUGHT) {
                Vec3 was = b.position();
                wound(b, p, 20);
                check(helper, b.left() < 1, "caught, it can be hurt");
                check(helper, was.equals(b.position()), "and doesn't move");
                rung[0] = -1;
                return;
            }
            if (rung[0] < 0) {
                // It stays dark however long they go round it: two others have to show it first.
                check(helper, b.shards().getLast().state() == 1 || b.shards().getLast().state() == 2, "a shard that has shown it is spent");
                if (t > 560) done(helper, b, p);
            } else check(helper, t - rung[0] < 80, "nothing came of the light");
        });
    }

    /** Whoever crosses the way they went gives it all of the loop. */
    static void crosses(GameTestHelper helper) {
        double[] gap = {0};
        court(helper, (b, p, t) -> {
            if (t < 1) return;
            if (t < 130) at(b, p, -14 + t * 0.2, 7);
            else round(b, p, 11.8 - 2, 7, 2, t - 130);
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("TAUGHT");
            }
            if (t == 129) gap[0] = b.gap();
            if (t < 180) return;
            check(helper, gap[0] > 12, "it should have been a good way behind: " + gap[0]);
            check(helper, b.gap() < gap[0] - 4 || b.touches() > 0, "a loop should have brought it nearer: " + gap[0] + " " + b.gap());
            done(helper, b, p);
        });
    }

    /** It takes from the crown five times, and then they've lost. They're put down at the edge with all they had. */
    static void takes(GameTestHelper helper) {
        float[] had = {0};
        court(helper, (b, p, t) -> {
            if (t < 1) return;
            if (t == 1) {
                had[0] = p.getMaxHealth();
                at(b, p, 4, 9);
                b.begins(helper.getLevel());
            }
            if (t < 350 && t % 70 > 0) at(b, p, 4 + t % 70 * 0.1, 9);
            if (t % 70 == 0 && t <= 350) {
                b.does("TAKES");
                if (t < 350) check(helper, b.act() == Act.TAKES && b.seen() && b.touches() == t / 70 && Math.abs(p.getMaxHealth() - (had[0] - 4 * b.touches())) < 0.01, "each costs two hearts: " + b.touches() + " " + p.getMaxHealth());
            }
            if (t < 350 + Watcher.HOLDS + 14) return;
            check(helper, b.act() == Act.WAITS && b.left() == 1, "five is all there is: " + b.act());
            check(helper, p.getMaxHealth() == had[0], "they have it all back: " + p.getMaxHealth());
            done(helper, b, p);
        });
    }

    /** It climbs whatever they have: the throne's steps are no safer than the ash. */
    static void climbs(GameTestHelper helper) {
        court(helper, (b, p, t) -> {
            if (t < 1) return;
            p.snapTo(b.home().x - 1.6 + Math.abs(t % 64 - 32) * 0.1, b.home().y + 3, b.home().z - 15.4);
            p.setOnGround(true);
            if (t == 1) b.begins(helper.getLevel());
            if (t < 900 && b.touches() == 0) return;
            check(helper, b.touches() > 0 && b.position().y > b.home().y + 1.4, "it should have climbed to them: " + b.act() + " " + b.position().subtract(b.home()));
            done(helper, b, p);
        });
    }

    /** Crawling, it leaves a hole behind it, that fills again. */
    static void crumbles(GameTestHelper helper) {
        boolean[] fell = {false};
        court(helper, (b, p, t) -> {
            if (t < 1) return;
            if (t == 1) {
                b.does("CRAWLS");
                at(b, p, 0, 8);
                b.begins(helper.getLevel());
            }
            if (t < 260) round(b, p, 0, 0, 8, t);
            else if (!fell[0]) {
                check(helper, b.holes() > 8, "the ash should have given way behind it: " + b.holes());
                fell[0] = true;
                int had = b.touches();
                p.snapTo(b.home().x + 3, b.home().y - 4, b.home().z + 7);
                p.setOnGround(false);
            } else {
                if (t < 264) return;
                check(helper, p.getY() >= b.home().y - 0.1, "whoever falls in is given back: " + (p.getY() - b.home().y));
                check(helper, b.touches() > 0, "at a price");
                done(helper, b, p);
            }
        });
    }

    /** At the end it goes back to the throne, and is only beaten in the pool before it. */
    static void last(GameTestHelper helper) {
        court(helper, (b, p, t) -> {
            if (t < 1) return;
            at(b, p, 14, 9 + t % 20 * 0.1);
            if (t == 1) {
                b.begins(helper.getLevel());
                b.setHealth(b.getMaxHealth() * 0.19f);
                b.does("RETURNS");
            }
            if (t < 3) return;
            if (b.act() == Act.SITS) check(helper, false, "it got there with " + b.left());
            Prop image = b.image();
            if (image == null) return;
            b.damageCooldownTime = 0;
            strike(image, p);
            boolean before = b.position().z > b.home().z - 4;
            if (before) check(helper, b.isAlive() && b.left() > 0.015, "it isn't beaten in any other pool");
            else if (!b.isAlive()) done(helper, b, p);
        });
    }
}
