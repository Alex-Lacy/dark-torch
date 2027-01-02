package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;

import darktorch.abyss.AbyssMap;
import darktorch.fight.Rim;
import darktorch.fight.Track;
import darktorch.fight.Track.At;
import java.util.List;
import darktorch.fight.FightMobs;
import darktorch.fight.Fights;
import darktorch.fight.Procession;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;

/** The Procession: what it runs along, how it lies on it, and its fight. */
final class ProcessionTests {
    private ProcessionTests() {}

    private static final AbyssMap MAP = new AbyssMap(AbyssMap.abyssSeed(1));
    private static final List<AbyssMap.Island> ALL = MAP.islands(AbyssMap.GEVURAH, -400, -400, 400, 400, 400, 600);

    /** Every shape of island has an edge to run round, on its ground and not in it. */
    static void edges(GameTestHelper helper) {
        int none = 0, bad = 0, all = 0;
        StringBuilder which = new StringBuilder();
        for (AbyssMap.Island i : ALL) {
            Rim r = Rim.of(i);
            if (r == null) {
                none++;
                continue;
            }
            check(helper, r.length() > 60 && r.length() < 900, i + " is " + r.length() + " round");
            double buried = 0, off = 0;
            List<At> lip = Track.even(r.run(0, Rim.LIP, r.length(), Rim.LIP, 1), 4);
            for (At a : lip) {
                int[] c = AbyssMap.column(i, a.pos().x, a.pos().z);
                if (c != null && a.pos().y < c[0] - 1.5) buried++;
                if (c == null) off++;
                check(helper, a.up().y > 0.4, "the lip faces up");
            }
            for (int k = 1; k < lip.size(); k++) check(helper, lip.get(k).pos().distanceTo(lip.get(k - 1).pos()) < 1.4, "no jumps");
            all++;
            if (buried / lip.size() > 0.15 || off / lip.size() > 0.35) {
                bad++;
                which.append(String.format(" %s %.2f %.2f;", i.form(), buried / lip.size(), off / lip.size()));
            }
        }
        check(helper, none < ALL.size() * 0.04, none + " of " + ALL.size() + " have none");
        check(helper, bad < all * 0.06, bad + " of " + all + " are bad:" + which);
        helper.succeed();
    }

    /** There's a way off nearly all of them. */
    static void crossings(GameTestHelper helper) {
        int can = 0, asked = 0;
        for (AbyssMap.Island i : ALL.subList(0, 30)) {
            Rim r = Rim.of(i);
            if (r == null) continue;
            asked++;
            List<AbyssMap.Island> about = MAP.islands(AbyssMap.GEVURAH, i.x() - 200, i.z() - 200, i.x() + 200, i.z() + 200, i.y() - 80, i.y() + 80);
            for (AbyssMap.Island o : about) {
                if (o.hash() == i.hash() || Math.hypot(o.x() - i.x(), o.z() - i.z()) > i.r() + o.r() + 45) continue;
                Rim s = Rim.of(o);
                if (s == null || r.to(s, about, 45) == null) continue;
                can++;
                break;
            }
        }
        check(helper, can >= asked * 0.9, can + " of " + asked);
        helper.succeed();
    }

    /** What's in the air goes from where it's held to its end, in one piece with the rest. */
    static void loose(GameTestHelper helper) {
        Track t = new Track();
        t.put(0, java.util.stream.IntStream.range(0, 200).mapToObj(k -> new At(new Vec3(k, 60, 0), new Vec3(0, -1, 0))).toList());
        for (double l : new double[] {40, -24}) for (double out : new double[] {0, 0.3, 1}) {
            At[] b = t.body(150, 41, 2, new Track.Loose(l, new Vec3(l > 0 ? -25 : 15, -24, 0), out));
            for (int k = 1; k < b.length; k++) {
                double d = b[k].pos().distanceTo(b[k - 1].pos());
                check(helper, d > 0.7 && d < 3.2, l + " " + out + " joint " + k + " is " + d);
            }
            if (out == 1) check(helper, Math.abs(b[l > 0 ? 0 : 40].pos().y - 36) < 0.01, "its end is where it should be");
        }
        helper.succeed();
    }

    // ---- Its fight, on an island of its own ----

    /** The worst that somebody has had from it in one tick. */
    private static float lost;

    private interface Each {
        /** Returns whether it's done. */
        boolean tick(Procession b, ServerPlayer p, int since, Vec3 middle);
    }

    /** An island with a real edge, built from the map's own shape, and the Procession on the lip of it with somebody in the middle. */
    private static void island(GameTestHelper helper, int most, Each each) {
        ServerPlayer p = TiferetGameTests.hall(helper);
        TiferetGameTests.hold(helper, 4);
        ServerLevel level = helper.getLevel();
        Vec3 middle = helper.absoluteVec(new Vec3(1.5, 40, 1.5));
        AbyssMap.Island i = new AbyssMap.Island(AbyssMap.GEVURAH, 0.5, 0, 0.5, 26, 12, AbyssMap.Kind.SCORCHED, false, 77);
        Vec3 off = new Vec3(Math.floor(middle.x), Math.floor(middle.y), Math.floor(middle.z));
        BlockPos o = BlockPos.containing(off);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-38, -60, -38), o.offset(38, 24, 38))) {
            int[] c = AbyssMap.column(i, q.getX() - o.getX() + 0.5, q.getZ() - o.getZ() + 0.5);
            int y = q.getY() - o.getY();
            level.setBlock(q, c != null && y <= c[0] && y >= c[1] ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        }
        int top = AbyssMap.column(i, 0.5, 0.5)[0] + 1;
        Vec3 stands = off.add(0.5, top, 0.5);
        Procession[] is = new Procession[1];
        int[] since = {0};
        helper.onEachTick(() -> {
            if (p.isRemoved()) return;
            if (is[0] == null) {
                lost = 0;
                if (!level.isPositionEntityTicking(o.offset(30, 0, 0)) || !level.isPositionEntityTicking(o.offset(-30, 0, -30))) return;
                p.snapTo(stands.x, stands.y, stands.z);
                Procession b = is[0] = Fights.place(level, FightMobs.PROCESSION.get(), stands, 0);
                check(helper, b.put(new Procession.Land() {
                    @Override
                    public List<AbyssMap.Island> about(Vec3 at, double within) {
                        return List.of(i);
                    }

                    @Override
                    public Vec3 off() {
                        return off;
                    }
                }, i, 40, Rim.LIP, 1), "there's an edge");
                return;
            }
            lost = Math.max(lost, p.getMaxHealth() - p.getHealth());
            p.setHealth(p.getMaxHealth());
            p.setDeltaMovement(Vec3.ZERO);
            check(helper, ++since[0] < most, "it never happened: " + is[0].act() + " at " + is[0].position().subtract(stands) + ", they're at " + p.position().subtract(stands));
            if (!each.tick(is[0], p, since[0], stands)) return;
            is[0].discard();
            for (var e : level.getEntities(p, new net.minecraft.world.phys.AABB(o).inflate(70), e -> !(e instanceof ServerPlayer))) e.discard();
            p.discard();
            helper.succeed();
        });
    }

    private static void begins(Procession b, ServerPlayer p) {
        b.join(p);
        b.begins(p.level());
    }

    /** It goes by whoever lets it, and is roused by blows or by a hand struck. Its bar is theirs alone. */
    static void rouses(GameTestHelper helper) {
        island(helper, 400, (b, p, t, o) -> {
            if (t < 60) check(helper, !b.roused(), "it isn't hunting anybody");
            if (t == 60) b.getParts()[5].hurtServer(p.level(), p.damageSources().playerAttack(p), 5);
            if (t == 61) check(helper, !b.roused() && b.left() == 1, "one scratch is nothing to it");
            if (t == 62) b.getParts()[Procession.PLATES + 2].hurtServer(p.level(), p.damageSources().playerAttack(p), 1);
            if (t == 63) check(helper, b.roused(), "but a hand is");
            return t > 63;
        });
    }

    /** Each way it strikes, struck from where it can be, and what it takes. */
    private static void strikes(GameTestHelper helper, Procession.Act act, java.util.function.BiFunction<Procession, Vec3, Vec3> stands, double least, double most) {
        boolean[] did = {false};
        island(helper, 900, (b, p, t, o) -> {
            if (t == 1) begins(b, p);
            if (!did[0]) {
                Vec3 at = stands.apply(b, o);
                p.snapTo(at.x, at.y, at.z);
                p.setOnGround(at.y < o.y + 6 && at.y > o.y - 3);
                if (t > 70 && b.act() == Procession.Act.RUNS) b.does(act.name());
                if (b.act() != act) return false;
                did[0] = true;
            }
            if (p.getVehicle() == null && lost == 0) p.setOnGround(true);
            if (b.act() == act || b.act() == Procession.Act.OVERS || b.act() == Procession.Act.BURSTS || b.act() == Procession.Act.PLUNGES) return false;
            check(helper, lost >= least, act + " took " + lost + "; " + b.says() + " they " + p.position());
            check(helper, lost <= most, act + " took too much: " + lost);
            check(helper, p.getVehicle() == null, "they've been let go");
            return true;
        });
    }

    static void rakes(GameTestHelper helper) {
        strikes(helper, Procession.Act.RAKES, (b, o) -> inland(b, 14, o, 4), 1, 99);
    }

    static void lunges(GameTestHelper helper) {
        strikes(helper, Procession.Act.LUNGES, (b, o) -> inland(b, 0, o, 9), 1, 99);
    }

    static void overs(GameTestHelper helper) {
        strikes(helper, Procession.Act.RISES, (b, o) -> o, 1, 99);
    }

    static void snatches(GameTestHelper helper) {
        strikes(helper, Procession.Act.SNATCHES, (b, o) -> inland(b, 0, o, 8).add(0, 14, 0), 1, 99);
    }

    static void lashes(GameTestHelper helper) {
        strikes(helper, Procession.Act.LASHES, (b, o) -> inland(b, 20, o, 6).add(0, 22, 0), 1, 99);
    }

    static void swings(GameTestHelper helper) {
        strikes(helper, Procession.Act.SWINGS, (b, o) -> o.add(4, -34, 0), 1, 99);
    }

    static void plunges(GameTestHelper helper) {
        strikes(helper, Procession.Act.PLUNGES, (b, o) -> o, 1, 99);
    }

    /** So far in from a plate of it, on the ground. */
    private static Vec3 inland(Procession b, int plate, Vec3 o, double by) {
        Vec3 at = b.getParts()[plate].position(), in = o.subtract(at).multiply(1, 0, 1).normalize();
        int x = (int) Math.floor(at.x + in.x * by), z = (int) Math.floor(at.z + in.z * by);
        return new Vec3(x + 0.5, b.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z), z + 0.5);
    }

    /** Its shell turns blows from over it; its legs, cut enough, let go of the rock, and then it's hurt double. */
    static void cut(GameTestHelper helper) {
        float[] had = {0};
        island(helper, 400, (b, p, t, o) -> {
            if (t == 1) begins(b, p);
            if (t < 20) return false;
            var part = b.getParts()[10];
            Vec3 at = part.position();
            if (t == 20) {
                p.snapTo(at.x, at.y + 3.5, at.z);
                had[0] = b.left();
                part.hurtServer(p.level(), p.damageSources().playerAttack(p), 20);
                float lost = (float) ((had[0] - b.left()) * b.pool());
                check(helper, lost > 1 && lost < 3, "its shell takes a tenth: " + lost);
            }
            if (t >= 24 && b.act() != Procession.Act.SLACK) {
                Vec3 in = inland(b, 10, o, 3);
                p.snapTo(in.x, at.y, in.z);
                b.damageCooldownTime = 0;
                part.hurtServer(p.level(), p.damageSources().playerAttack(p), 10);
                return false;
            }
            if (b.act() != Procession.Act.SLACK) return false;
            check(helper, b.slack(10) && !b.slack(30), "only what was cut hangs");
            b.damageCooldownTime = 0;
            had[0] = b.left();
            part.hurtServer(p.level(), p.damageSources().playerAttack(p), 10);
            float lost = (float) ((had[0] - b.left()) * b.pool());
            check(helper, lost > 15, "and it's hurt double: " + lost);
            return true;
        });
    }

    /** A hand struck enough opens, its lamp burns where it fell, and all of it lies slack a while. */
    static void hands(GameTestHelper helper) {
        island(helper, 400, (b, p, t, o) -> {
            if (t == 1) begins(b, p);
            if (t < 30) return false;
            float had = b.left();
            // One on the inner side, over the ground.
            int h = b.hand(6).distanceTo(o) < b.hand(7).distanceTo(o) ? 6 : 7;
            b.getParts()[Procession.PLATES + h].hurtServer(p.level(), p.damageSources().playerAttack(p), 25);
            check(helper, !b.lit(h), "it's empty");
            check(helper, Math.abs(had - b.left() - 0.02) < 0.002, "a fiftieth of it gone: " + (had - b.left()));
            check(helper, b.act() == Procession.Act.SLACK && b.slack(0) && b.slack(39), "all of it's slack");
            boolean lamp = false;
            for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(b.hand(h)).offset(-2, -14, -2), BlockPos.containing(b.hand(h)).offset(2, 3, 2))) lamp |= p.level().getBlockState(q).is(Blocks.LANTERN);
            check(helper, lamp, "and its lamp burns on the ground");
            return true;
        });
    }

    /** An empty hand going by takes whoever's standing there, and the head bites what it's holding up. */
    static void takes(GameTestHelper helper) {
        int[] at = {0, 0};
        island(helper, 900, (b, p, t, o) -> {
            if (t == 1) begins(b, p);
            if (t < 60) return false;
            if (at[0] == 0) {
                for (int h = 4; h < 11; h++) {
                    b.damageCooldownTime = 0;
                    b.getParts()[Procession.PLATES + h].hurtServer(p.level(), p.damageSources().playerAttack(p), 25);
                }
                at[0] = t;
            }
            if (b.act() == Procession.Act.TAKES) at[1] = t;
            if (at[1] == 0) {
                if (b.act() != Procession.Act.RUNS) return false;
                Vec3 by = b.hand(b.hand(4).distanceTo(o) < b.hand(5).distanceTo(o) ? 4 : 5).add(0, -0.9, 0);
                p.snapTo(by.x, by.y, by.z);
            }
            if (at[1] == 0 || b.act() == Procession.Act.TAKES) return false;
            check(helper, lost >= 1, "what the hand held was bitten: " + lost + "; " + b.says() + " they " + p.position());
            check(helper, p.getVehicle() == null, "and let go");
            return true;
        });
    }

    /** At half its hands close, and then it can be killed. */
    static void changes(GameTestHelper helper) {
        island(helper, 400, (b, p, t, o) -> {
            if (t == 1) begins(b, p);
            if (t == 2) b.setHealth(b.getMaxHealth() * 0.5f);
            if (t == 5) check(helper, b.act() == Procession.Act.CHANGES, "it changes: " + b.act());
            if (b.form() == 1 && b.act() == Procession.Act.RUNS) {
                b.setHealth(1);
                b.damageCooldownTime = 0;
                b.hurtServer(p.level(), p.damageSources().playerAttack(p), 40);
                check(helper, b.isDeadOrDying(), "it dies");
                return true;
            }
            return false;
        });
    }

    /** Nearly every room has a round, that goes from each island to the next and comes back to where it began. */
    static void rounds(GameTestHelper helper) {
        int has = 0, home = 0, asked = 0;
        StringBuilder all = new StringBuilder();
        long began = System.nanoTime();
        for (int k = 0; k < 6; k++) {
            asked++;
            darktorch.fight.Rounds.Walk w = darktorch.fight.Rounds.walk(MAP, 400 + 800 * (k % 3), 160 + 320 * (k % 2 - 1), 400 - 800 * (k / 3));
            if (w == null) continue;
            has++;
            int n = w.islands().size();
            if (w.islands().stream().distinct().count() == n) home++;
            all.append(n).append(' ');
            for (int j = 0; j < n; j++) {
                AbyssMap.Island a = w.get(j), b = w.get(j + 1);
                check(helper, Math.hypot(a.x() - b.x(), a.z() - b.z()) < (a.r() + b.r()) * 1.15 + 45, "the next is near");
                check(helper, darktorch.fight.Rounds.walked(MAP, a), "it's on it");
            }
            int still = 0, moves = 0, was = w.at(0);
            for (int t = 0; t < darktorch.fight.Rounds.LAP; t += 20) {
                if (w.rests(t)) still += 20;
                if (w.at(t) != was) moves++;
                was = w.at(t);
            }
            check(helper, Math.abs(still - 9600) < 200 && moves >= n - 1, "it rests twice: " + still + ", " + moves);
        }
        System.out.println("ROUNDS " + has + " of " + asked + ", " + home + " go round, " + all + (System.nanoTime() - began) / 1000000 + " ms");
        check(helper, has >= asked - 1 && home * 2 >= has, has + " of " + asked + ", " + home + " " + all);
        helper.succeed();
    }

    /** It goes round what stands on a lip, or over it. */
    static void dodges(GameTestHelper helper) {
        int[] passed = {0};
        island(helper, 500, (b, p, t, middle) -> {
            ServerLevel level = helper.getLevel();
            Vec3 off = middle.subtract(0.5, 0, 0.5).subtract(0, AbyssMap.column(b.rim().island, 0.5, 0.5)[0] + 1, 0);
            if (t == 1) {
                // A blade as tall as a house, and then a wall right across.
                for (int k = 0; k < 2; k++) for (int j = 0; j < (k == 0 ? 6 : 22); j++) {
                    At a = b.rim().at(k == 0 ? 66 : 92, j * 0.9 - 1);
                    for (int y = -1; y < (k == 0 ? 20 : 3); y++) level.setBlock(BlockPos.containing(a.pos().add(off).add(0, y, 0)), Blocks.IRON_BLOCK.defaultBlockState(), 2);
                }
            }
            p.snapTo(middle.x, middle.y + 30, middle.z);
            for (At a : b.body(1)) check(helper, !level.getBlockState(BlockPos.containing(a.pos().add(a.up().scale(1.2)))).is(Blocks.IRON_BLOCK), "it's in something at " + a.pos().subtract(off) + " after " + t);
            return t > 330;
        });
    }
}
