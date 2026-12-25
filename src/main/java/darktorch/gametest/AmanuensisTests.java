package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.Amanuensis;
import darktorch.fight.Amanuensis.Act;
import darktorch.fight.Amanuensis.Line;
import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The Amanuensis: what begins it, what a blot does and doesn't, what an echo's good for, and that what it weighs is so. */
final class AmanuensisTests {
    private AmanuensisTests() {}

    private static void to(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static @Nullable Prop find(ServerLevel level, Amanuensis b, String kind) {
        for (Prop q : level.getEntitiesOfClass(Prop.class, b.getBoundingBox().inflate(50))) if (q.owner() == b && q.kind().equals(kind) && !q.isRemoved()) return q;
        return null;
    }

    private static boolean blow(ServerLevel level, @Nullable Prop on, ServerPlayer p, float much) {
        return on != null && on.hurtServer(level, level.damageSources().playerAttack(p), much);
    }

    static void starts(GameTestHelper helper) {
        ring(helper, FightMobs.AMANUENSIS.get(), 26, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, b.home().add(0, 0, t < 40 ? 24 : 4));
            if (t == 38) check(helper, b.act() == Act.WAITS, "nobody's on the page: " + b.act());
            if (t < 170) return;
            if (t == 170) {
                check(helper, b.act() == Act.HOLDS, "it has written who came, and lifted its pen: " + b.act());
                blow(level, find(level, b, "hand"), p, 40);
                check(helper, b.act() == Act.WRITES && b.left() == 1, "and that's the rest of the sentence: " + b.act());
                done(helper, b, p);
            }
        });
    }

    static void smudges(GameTestHelper helper) {
        ring(helper, FightMobs.AMANUENSIS.get(), 26, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            // On the rule itself, at the end of it.
            to(p, b.home().add(10, 0, Amanuensis.FIRST + Amanuensis.APART * (t < 250 ? 1 : 2)));
            if (t == 70) {
                b.join(p);
                b.writes(Line.SHELVING);
                b.begins(level);
                p.hurtTime = 0;
            }
            if (t < 71) return;
            if (t == 71 + 50) {
                check(helper, blow(level, find(level, b, "hand"), p, 20) && !b.blotted(), "a blow on the hand only hurts it");
                check(helper, b.left() < 1, "and it does hurt it");
                blow(level, find(level, b, "wet"), p, 1);
                check(helper, b.blotted() && b.act() == Act.BLOTTED, "the wet word smudges");
            }
            if (t == 71 + 110) {
                check(helper, p.hurtTime == 0, "so the shelves didn't fall");
                b.writes(Line.SHELVING);
            }
            if (t == 71 + 160 + 104) {
                check(helper, b.line() == Line.SHELVING && p.hurtTime > 0, "left alone, they do: " + b.line() + " " + p.hurtTime);
                done(helper, b, p);
            }
        });
    }

    static void echo(GameTestHelper helper) {
        ring(helper, FightMobs.AMANUENSIS.get(), 26, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, b.home().add(-7, 0, Amanuensis.FIRST + Amanuensis.APART * 2 + 2));
            if (t == 10) {
                b.join(p);
                b.writes(Line.ENTRY);
                b.begins(level);
            }
            if (t < 11) return;
            if (b.beat() == 32 && b.line() == Line.ENTRY) blow(level, b.tick(0), p, 5);
            if (t == 10 + 160 + 20) check(helper, !b.blotted(), "not yet");
            if (t == 10 + 160 + 40) {
                check(helper, b.blotted(), "a blow where the next line begins, as this one does, lands again as the pen gets there: " + b.line() + " " + b.beat());
                done(helper, b, p);
            }
        });
    }

    static void presses(GameTestHelper helper) {
        ring(helper, FightMobs.AMANUENSIS.get(), 26, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            boolean flies = t > 260;
            Vec3 at = b.home().add(4, flies ? 6 : 0, 10);
            if (!flies || b.beat() < Amanuensis.STOP - 1) to(p, at);
            if (flies) p.setOnGround(false);
            if (t == 70) {
                b.join(p);
                b.writes(Line.PRESSING);
                b.begins(level);
                p.hurtTime = 0;
            }
            if (t == 71 + 110) {
                check(helper, p.hurtTime == 0, "nothing for whoever's on the ground");
                b.writes(Line.PRESSING);
            }
            if (t == 71 + 160 + 103) {
                check(helper, p.hurtTime > 0 && p.getY() < b.home().y + 1.5, "and whoever isn't is put there: " + p.hurtTime + " " + (p.getY() - b.home().y));
                done(helper, b, p);
            }
        });
    }

    static void weighs(GameTestHelper helper) {
        int[] seen = {0, 0};
        ring(helper, FightMobs.AMANUENSIS.get(), 26, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (seen[0] == 0) to(p, b.home().add(11, 0, 19));
            if (t == 10) {
                b.join(p);
                b.begins(level);
            }
            if (t < 11) return;
            if (b.form() == 0 && b.act() != Act.TURNS && t % 42 == 0) {
                float had = b.left();
                blow(level, find(level, b, "hand"), p, 600);
                if (b.left() < had) seen[1]++;
                check(helper, b.left() >= 0.499, "it stops at half: " + b.left());
            }
            if (b.form() == 1 && seen[0] == 0) {
                seen[0] = t;
                Prop n = find(level, b, "number");
                check(helper, b.line() == Line.SWORD && n != null && n.getCustomName().getString().endsWith(" " + seen[1]), "it weighs each blow that landed: " + seen[1] + ", " + (n == null ? null : n.getCustomName().getString()));
            }
            if (seen[0] > 0 && t == seen[0] + 50) {
                Prop wet = find(level, b, "wet"), left = find(level, b, "left");
                Vec3 fingers = Vec3.directionFromRotation(0, left.getYRot());
                to(p, wet.position().add(fingers.scale(3)));
                blow(level, wet, p, 5);
                check(helper, !b.blotted(), "not over its fingers");
                to(p, wet.position().subtract(fingers.scale(3)));
                blow(level, wet, p, 5);
                check(helper, b.blotted(), "but in at the wrist");
                done(helper, b, p);
            }
            check(helper, t < 900, "it never turned: " + b.left());
        });
    }
}
