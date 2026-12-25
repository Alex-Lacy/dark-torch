package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.Argus;
import darktorch.fight.Argus.Act;
import darktorch.fight.Argus.Side;
import darktorch.fight.FightMobs;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.NoteBlockEvent;

/** Argus: he has no back until somebody's music gives him one. */
final class ArgusTests {
    private ArgusTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static BlockPos box(ServerLevel level, Argus b, Vec3 off) {
        BlockPos at = BlockPos.containing(b.home().add(off));
        if (!level.getBlockState(at).is(Blocks.NOTE_BLOCK)) level.setBlockAndUpdate(at, Blocks.NOTE_BLOCK.defaultBlockState());
        return at;
    }

    private static void plays(ServerLevel level, BlockPos at, int note) {
        NeoForge.EVENT_BUS.post(new NoteBlockEvent.Play(level, at, level.getBlockState(at), note, NoteBlockInstrument.HARP));
    }

    private static float blow(ServerLevel level, Argus b, ServerPlayer p, float worth) {
        float had = b.left();
        b.damageCooldownTime = 0;
        b.hurtServer(level, p.damageSources().playerAttack(p), worth);
        return had - b.left();
    }

    /** However fast it's played; and its pitch is what chooses. */
    static void pitch(GameTestHelper helper) {
        ring(helper, FightMobs.ARGUS.get(), 23, (b, p, t) -> {
            if (t < 2) return;
            ServerLevel level = helper.getLevel();
            at(p, b.home().add(0, 0, 15));
            if (t < 102) {
                plays(level, box(level, b, new Vec3(-6, 0, 0)), 2);
                return;
            }
            check(helper, Math.abs(b.open(Side.BACK) - 10) <= 1, "ten low notes' worth in five seconds: " + b.open(Side.BACK));
            check(helper, b.open(Side.FRONT) == 20 && b.open(Side.CROWN) == 20, "and nothing off anywhere else");
            done(helper, b, p);
        });
    }

    /** Five notes round and round for twenty-five seconds, and he's asleep. Then it's only the herd. */
    static void phrase(GameTestHelper helper) {
        ring(helper, FightMobs.ARGUS.get(), 23, (b, p, t) -> {
            if (t < 2) return;
            ServerLevel level = helper.getLevel();
            at(p, b.home().add(0, 0, 15));
            BlockPos box = box(level, b, new Vec3(-6, 0, 0));
            if (t % 10 == 0) plays(level, box, t / 10 % 5 * 5 + 2);
            if (t == 480) check(helper, b.act() == Act.WATCHES, "not yet: " + b.act());
            if (t < 545) return;
            if (t == 545) check(helper, b.act() == Act.SLEEPS, "he should be asleep: " + b.act() + " " + b.open(Side.BACK) + " " + b.open(Side.CROWN));
            int k = t - 546;
            if (k >= 0 && k < 6) b.ball(k).hurtServer(level, p.damageSources().playerAttack(p), 4);
            if (t == 560) {
                check(helper, b.act() == Act.ENDS, "and robbed of all of it: " + b.act());
                done(helper, b, p);
            }
        });
    }

    static void blind(GameTestHelper helper) {
        float[] once = {0};
        ring(helper, FightMobs.ARGUS.get(), 23, (b, p, t) -> {
            if (t < 2) return;
            ServerLevel level = helper.getLevel();
            Vec3 behind = b.position().subtract(Vec3.directionFromRotation(0, b.getYRot()).scale(3));
            at(p, behind);
            if (t == 2) {
                once[0] = blow(level, b, p, 20);
                check(helper, once[0] > 0, "he felt that");
            }
            if (t < 60) b.does("SIDLES");
            if (t == 60) {
                b.does("SHUT_BACK");
                check(helper, b.eyes(p) == 0, "nothing's looking: " + b.eyes(p));
                float twice = blow(level, b, p, 20);
                check(helper, Math.abs(twice - 2 * once[0]) < 0.001f, "double, behind him: " + twice + " to " + once[0]);
                check(helper, b.open(Side.BACK) == 13, "and it wakes three: " + b.open(Side.BACK));
                check(helper, b.eyes(p) >= 33, "so he sees them again: " + b.eyes(p));
                done(helper, b, p);
            }
        });
    }

    /** He goes for the music, and breaks it; unless he's hit three times on the side that it's on. */
    static void silence(GameTestHelper helper) {
        int[] step = {0, 0};
        ring(helper, FightMobs.ARGUS.get(), 23, (b, p, t) -> {
            if (t < 2) return;
            ServerLevel level = helper.getLevel();
            check(helper, t < 1200, "it took too long: " + step[0] + " " + b.act());
            Vec3 off = new Vec3(0, 0, 9);
            if (step[0] < 2) {
                BlockPos box = box(level, b, off);
                plays(level, box, 22);
            }
            Vec3 way = b.home().add(off).subtract(b.position()).multiply(1, 0, 1).normalize();
            at(p, b.position().add(way.scale(2.6)));
            if (t == 2) blow(level, b, p, 1);
            if (step[0] == 0 && t > 40) {
                b.does("HUSHES");
                step[0] = 1;
                step[1] = t;
            } else if (step[0] == 1 && t > step[1] + 34) {
                for (int k = 0; k < 3; k++) blow(level, b, p, 6);
                check(helper, b.turnedBack(), "three should turn him back");
                step[0] = 2;
            } else if (step[0] == 2) {
                b.does("HUSHES");
                step[0] = 3;
            } else if (step[0] == 3) {
                at(p, b.home().add(0, 0, -15));
                BlockPos box = BlockPos.containing(b.home().add(off));
                if (level.getBlockState(box).is(Blocks.NOTE_BLOCK)) {
                    plays(level, box, 22);
                    return;
                }
                check(helper, b.act() == Act.LEANS, "and he leans on it: " + b.act());
                done(helper, b, p);
            }
        });
    }

    /** The ball goes through where they stood. */
    static void drive(GameTestHelper helper) {
        ring(helper, FightMobs.ARGUS.get(), 23, (b, p, t) -> {
            if (t < 62) return;
            ServerLevel level = helper.getLevel();
            if (t == 62) {
                at(p, b.home().add(4, 0, 9));
                blow(level, b, p, 1);
                b.does("DRIVES");
            }
            if (t < 63 + Argus.DRIVE + 26) {
                if (p.hurtTime > 0) {
                    check(helper, t > 62 + Argus.DRIVE, "not before it's warned of: " + t);
                    done(helper, b, p);
                }
                return;
            }
            check(helper, false, "the ball should have gone through them");
        });
    }

    /** Somebody in the air has two of the herd put on them, and down they come. */
    static void flier(GameTestHelper helper) {
        ring(helper, FightMobs.ARGUS.get(), 23, (b, p, t) -> {
            if (t < 62) return;
            ServerLevel level = helper.getLevel();
            if (t < 62 + Argus.CLAP + 1) {
                at(p, b.home().add(2, 8, 5));
                p.setOnGround(false);
                if (t == 62) {
                    blow(level, b, p, 1);
                    b.does("CLAPS");
                }
                return;
            }
            if (t == 62 + Argus.CLAP + 4) {
                check(helper, p.getDeltaMovement().y < -0.25, "they should be going down: " + p.getDeltaMovement());
                done(helper, b, p);
            }
        });
    }
}
