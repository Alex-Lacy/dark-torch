package darktorch.gametest;

import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;
import static darktorch.gametest.FightGameTests.check;

import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import darktorch.fight.Seat;
import darktorch.fight.SeatedCast;
import darktorch.fight.Watcher;
import darktorch.fight.Watcher.Act;
import darktorch.relic.Relics;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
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

    /** One shard rings by itself, the first it passes. After that none does, and it doesn't stand about by any of them. */
    static void teaches(GameTestHelper helper) {
        int[] rung = {0, 0, 0};
        Vec3[] was = {null};
        court(helper, (b, p, t) -> {
            if (t < 1) return;
            round(b, p, 0, 2, 4.6, t);
            if (t == 1) b.begins(helper.getLevel());
            if (t < 2) return;
            boolean lit = b.shards().stream().anyMatch(s -> s.state() == 1);
            if (lit && rung[1] == 0) rung[0]++;
            rung[1] = lit ? 1 : 0;
            check(helper, b.shards().stream().allMatch(s -> s.state() < 3), "none of them should call to be struck");
            // How long it stands still with nothing holding it.
            rung[2] = b.act() == Act.FOLLOWS && b.position().equals(was[0]) && b.gap() > 20 ? rung[2] + 1 : 0;
            check(helper, rung[2] < 60, "it stood waiting by a shard");
            was[0] = b.position();
            if (t < 700) return;
            check(helper, rung[0] == 1, "one should have rung by itself, and only one: " + rung[0]);
            done(helper, b, p);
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

    /** Each touch takes two hearts, for good, however many they have; and with the last of them it kills. */
    static void takes(GameTestHelper helper) {
        float[] had = {0};
        int[] all = {0};
        court(helper, (b, p, t) -> {
            if (t < 1) return;
            if (t == 1) {
                p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(24);
                had[0] = p.getMaxHealth();
                all[0] = (int) (had[0] / 4);
                p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_CHESTPLATE));
                at(b, p, 4, 9);
                b.begins(helper.getLevel());
            }
            if (t < 70 * all[0] && t % 70 > 0) at(b, p, 4 + t % 70 * 0.1, 9);
            if (t % 70 == 0 && t <= 70 * all[0]) {
                b.does("TAKES");
                check(helper, b.act() == Act.TAKES && b.seen() && b.touches() == t / 70, "it should have hold of them: " + b.act() + " " + b.touches());
                check(helper, Math.abs(p.getMaxHealth() - Math.max(1, had[0] - 4 * b.touches())) < 0.01, "each costs two hearts: " + b.touches() + " " + p.getMaxHealth());
            }
            if (t < 70 * all[0] + Watcher.HOLDS + 4) return;
            check(helper, all[0] == 6 && b.act() == Act.WAITS && b.left() == 1, "with six touches' worth of hearts the sixth is the end of it: " + b.act());
            // The test keeps its player on their feet, whatever happens to them.
            check(helper, p.getLastDeathLocation().isPresent(), "it should have killed them");
            // Dying lets go of what they wore; what matters is that it's whole.
            var lost = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(40), i -> i.getItem().is(net.minecraft.world.item.Items.NETHERITE_CHESTPLATE));
            check(helper, lost.size() == 1 && lost.getFirst().getItem().getDamageValue() == 0, "and left what they wore alone: " + lost);
            done(helper, b, p);
        });
    }

    /** What it took is still gone when the next fight begins, and all of it's back once it's dead. */
    static void last(GameTestHelper helper) {
        float[] had = {0};
        int[] step = {0};
        court(helper, (b, p, t) -> {
            if (t < 1) return;
            if (t == 1) {
                had[0] = p.getMaxHealth();
                at(b, p, 4, 9);
                b.begins(helper.getLevel());
                b.does("TAKES");
            }
            if (t < 80) return;
            if (step[0] == 0) {
                check(helper, p.getMaxHealth() == had[0] - 4, "two hearts should still be gone: " + p.getMaxHealth());
                b.does("CRAWLS");
                b.setHealth(b.getMaxHealth() * 0.05f);
                b.does("CAUGHT");
                step[0] = 1;
                return;
            }
            if (step[0] == 1) {
                b.does("CAUGHT");
                wound(b, p, 2000);
                check(helper, !b.isAlive(), "caught with that little left, a blow should end it: " + b.left());
                check(helper, p.getMaxHealth() == had[0], "and give back what it took: " + p.getMaxHealth());
                step[0] = t;
            }
        });
        helper.onEachTick(() -> {
            if (step[0] < 2) return;
            var casts = helper.getLevel().getEntitiesOfClass(SeatedCast.class, new net.minecraft.world.phys.AABB(helper.absolutePos(BlockPos.ZERO)).inflate(40));
            if (casts.isEmpty()) return;
            for (var e : helper.getLevel().getEntities((net.minecraft.world.entity.Entity) null, casts.getFirst().getBoundingBox().inflate(60), e -> !(e instanceof ServerPlayer))) e.discard();
            for (ServerPlayer q : java.util.List.copyOf(helper.getLevel().players())) if (q.distanceTo(casts.getFirst()) < 60) q.discard();
            helper.succeed();
        });
    }

    /** Over the edge of the Court it's on them at once, puts them back, and has two touches for it. */
    static void flees(GameTestHelper helper) {
        boolean[] seen = {false};
        court(helper, (b, p, t) -> {
            if (t < 1) return;
            if (t == 1) {
                at(b, p, 0, 15);
                b.begins(helper.getLevel());
            }
            if (t == 20) {
                p.snapTo(b.home().x, b.home().y - 6, b.home().z + 36);
                return;
            }
            if (t < 21) return;
            seen[0] |= b.act() == Act.HAULS && b.seen() && b.distanceTo(p) < 4;
            if (t < 20 + Watcher.HAUL + 8) return;
            check(helper, seen[0], "it should have been beside them, to be seen");
            check(helper, b.act() == Act.TAKES && b.touches() == 2, "that costs two: " + b.act() + " " + b.touches());
            check(helper, p.position().subtract(b.home()).horizontalDistance() < Watcher.WIDE && p.getY() > b.home().y - 0.5, "and they should be back in the Court: " + p.position().subtract(b.home()));
            done(helper, b, p);
        });
    }

    /** A shard rings before anything has begun; and in the fight at a click with anything in the hand, or an arrow. */
    static void rings(GameTestHelper helper) {
        court(helper, (b, p, t) -> {
            if (t < 2) return;
            Prop one = b.shards().get(0), two = b.shards().get(1), three = b.shards().get(2);
            at(b, p, 2, 9);
            if (t == 2) {
                strike(one, p);
                check(helper, one.state() == 1 && b.act() == Act.WAITS, "it should ring with nobody in the throne: " + one.state());
                b.begins(helper.getLevel());
            }
            if (t < 5) return;
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.STICK));
            two.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, two.state() == 1, "a hand should ring it: " + two.state());
            var arrow = new net.minecraft.world.entity.projectile.arrow.Arrow(helper.getLevel(), p, new ItemStack(net.minecraft.world.item.Items.ARROW), null);
            three.hurtServer(helper.getLevel(), helper.getLevel().damageSources().arrow(arrow, p), 5);
            check(helper, three.state() == 1, "and an arrow: " + three.state());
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
}
