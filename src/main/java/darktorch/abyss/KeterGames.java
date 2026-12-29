package darktorch.abyss;

import static darktorch.abyss.FindSites.whole;

import com.mojang.math.Transformation;
import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Brightness;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * Keter's three things to do, picked by AL on 26 December (abyss-design-round-6, section 1: the first, third and fifth). Nothing alive has a part in
 * them and none can hurt anyone. The Run is a race against the footprints of whoever won it last. There's never anybody in them. The Ring Made Whole is a broken halo that closes from one
 * place only. The Pool Remembers shows a ruin whole, with one thing in it that the ruin hasn't got.
 */
public final class KeterGames {
    private KeterGames() {}

    private static final String RING = "keter_ring_made_whole", POOL = "keter_pool_remembers", RUN = "keter_run";
    private static final String BRICK = "crownstone_bricks", POLISHED = "polished_crownstone", HALO = "halo_stone", SCRIPT = "inscribed_halo_stone", PILLAR = "crownstone_pillar[axis=y]", CLOSED = "chiseled_crownstone";

    static void all() {
        whole(RING, KeterGames::ring);
        whole(POOL, KeterGames::pool);
        whole(RUN, KeterGames::start);
    }

    // ---- The Ring Made Whole ----

    /** Where the eye has to be, in the site's own terms, and how high up and how wide the ring is from there. */
    private static final double EYE = 2.62, BACK = 11, UP = Math.toRadians(17), WIDE = Math.toRadians(17);
    /** How far off each piece of it stands. */
    private static final double[] OUT = {12, 19, 9.5, 23, 15, 10.5, 21};

    /** The pieces that stand on plinths that turn: once round and back into line, and then a rest, all at the same time. */
    private static final int[] TURNS = {1, 4};
    private static final int TURNING = 160, RESTING = 110, PARTS = 7;
    private static final String TURNED = "darktorch_ring_";
    private static final double EACH = Math.PI * 2 / OUT.length;

    /** How far round a turning plinth is now, in radians: 0 for as long as it rests. */
    private static double round(long time) {
        double t = Math.floorMod(time, TURNING + RESTING) / (double) TURNING;
        return t >= 1 ? 0 : t * t * (3 - 2 * t) * Math.PI * 2;
    }

    /** The foot of a piece, which is under its lowest end. */
    private static Vec3 foot(int n) {
        Vec3 a = onRing((n + 1.0 / PARTS) * EACH, OUT[n]), b = onRing((n + 1 - 1.0 / PARTS) * EACH, OUT[n]);
        return a.y < b.y ? a : b;
    }

    /** Where one stands to see the ring closed, in the floor's own coordinates, or null if there's no such ring on an island. The motes are drawn to it. */
    public static @Nullable Vec3 stand(AbyssMap.Island i) {
        if (i.find() < 0 || !Finds.ALL.get(i.find()).name().equals(RING)) return null;
        return at(Spots.of(i).getFirst(), Vec3.ZERO, 0, EYE, BACK);
    }

    /** A place on the ring as seen from the one place, so far off. */
    private static Vec3 onRing(double angle, double out) {
        double up = Math.sin(UP), away = -Math.cos(UP);
        // The ring's middle, and the two ways across it.
        Vec3 middle = new Vec3(0, up, away), side = new Vec3(1, 0, 0), high = new Vec3(0, -away, up);
        Vec3 dir = middle.scale(Math.cos(WIDE)).add(side.scale(Math.cos(angle) * Math.sin(WIDE))).add(high.scale(Math.sin(angle) * Math.sin(WIDE)));
        return new Vec3(0, EYE, BACK).add(dir.scale(out));
    }

    private static void ring(Kit k) {
        k.disc(0, 0, 14, 0, "crownstone_bricks|polished_crownstone||").disc(0, 11, 2.2, 0, POLISHED).disc(0, 11, 2.2, 1, "air");
        for (int n = 0; n < OUT.length; n++) {
            double out = OUT[n];
            boolean turns = n == TURNS[0] || n == TURNS[1];
            for (int j = 0; j < PARTS; j++) {
                double a = (n + (j + 0.5) / PARTS) * EACH;
                Vec3 at = onRing(a, out), next = onRing(a + 0.05, out), eye = new Vec3(0, EYE, BACK);
                Vector3f along = next.subtract(at).normalize().toVector3f(), away = at.subtract(eye).normalize().toVector3f(), across = new Vector3f(along).cross(away).normalize();
                away = new Vector3f(across).cross(along);
                Quaternionf q = new Quaternionf().setFromNormalized(new Matrix3f(across, along, away));
                double thick = out * 0.05, wide = out * Math.sin(WIDE) * EACH / PARTS * 1.06, deep = out * 0.03 + 0.2;
                k.lit(at.x, at.y, at.z, j == PARTS / 2 ? SCRIPT : "gold_block", q, thick, wide, deep, turns ? TURNED + n + "_" + j : "");
            }
            // Each is held up from underneath, by its lowest end.
            Vec3 low = foot(n);
            int x = (int) Math.round(low.x), z = (int) Math.round(low.z), high = (int) Math.floor(low.y - out * 0.03);
            k.set(x, 0, z, POLISHED);
            if (high > 1) k.col(x, z, 1, high - 1, "crownstone_brick_wall");
            if (turns) k.disc(x, z, 1.5, 0, POLISHED).lit(x, 1.2, z, HALO, new Quaternionf(), 1.7, 0.4, 1.7, TURNED + n + "_" + PARTS);
        }
        // Under the plinth one stands on.
        k.chest(0, -1, 11, Direction.SOUTH, "keter_thorns").set(0, 0, 11, SCRIPT);
    }

    /** Turns the plinths that turn. Returns whether there are any: a ring from before there were has none. */
    private static boolean turn(ServerLevel level, Spots.Spot s, Vec3 off, long time) {
        double by = round(time);
        boolean any = false;
        for (Display.BlockDisplay d : level.getEntitiesOfClass(Display.BlockDisplay.class, new AABB(at(s, off, 0, 0, 0), at(s, off, 0, 14, 0)).inflate(20, 4, 20), e -> e.entityTags().stream().anyMatch(t -> t.startsWith(TURNED)))) {
            String[] which = d.entityTags().stream().filter(t -> t.startsWith(TURNED)).findFirst().orElseThrow().substring(TURNED.length()).split("_");
            int n = Integer.parseInt(which[0]), j = Integer.parseInt(which[1]);
            double way = n == TURNS[0] ? by : -by;
            Vec3 foot = foot(n), axis = new Vec3(Math.round(foot.x), 0, Math.round(foot.z)), home = j == PARTS ? axis.add(0, 1.2, 0) : onRing((n + (j + 0.5) / PARTS) * EACH, OUT[n]);
            Vec3 to = at(s, off, axis.x, 0, axis.z).add(turned(s, home.subtract(axis)).yRot((float) -way));
            float yaw = net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(way));
            if (d.position().distanceToSqr(to) > 1e-6 || d.getYRot() != yaw) {
                d.setPos(to);
                d.setYRot(yaw);
            }
            any = true;
        }
        return any;
    }

    private static final Map<UUID, Integer> LOOKED = new HashMap<>();

    private static void lookOn(ServerLevel level, ServerPlayer p, Spots.Spot s, Vec3 off) {
        long time = level.getGameTime();
        boolean turning = turn(level, s, off, time) && round(time) != 0;
        // The first rings that were made had a box in front of one instead.
        BlockPos closed = BlockPos.containing(at(s, off, 0, 0.5, BACK)), box = BlockPos.containing(at(s, off, 0, 1.5, 8));
        if (!level.isLoaded(closed)) return;
        if (!(level.getBlockState(closed.below()).getBlock() instanceof ChestBlock) || !level.getBlockState(closed).is(AbyssSites.block(SCRIPT).getBlock())) {
            if (!level.getBlockState(box).is(AbyssSites.block(CLOSED).getBlock())) return;
            closed = box;
        }
        Vec3 stand = at(s, off, 0, 1, BACK), eye = at(s, off, 0, EYE, BACK), middle = eye.add(turned(s, new Vec3(0, Math.sin(UP), -Math.cos(UP))));
        // Light comes off the pieces and drifts to where they belong together.
        if (time % 10 == 0) {
            int n = level.getRandom().nextInt(OUT.length);
            Vec3 r = onRing((n + level.getRandom().nextDouble()) * Math.PI * 2 / OUT.length, OUT[n]), from = at(s, off, r.x, r.y, r.z), way = eye.subtract(from).scale(0.045);
            level.sendParticles(p, ParticleTypes.END_ROD, false, false, from.x, from.y, from.z, 0, way.x, way.y, way.z, 1);
        }
        boolean there = !turning && p.position().subtract(stand).horizontalDistance() < 0.75 && Math.abs(p.getY() - stand.y) < 0.8 && p.getLookAngle().dot(middle.subtract(eye).normalize()) > Math.cos(Math.toRadians(13));
        int looked = there ? LOOKED.merge(p.getUUID(), 5, Integer::sum) : 0;
        if (!there) LOOKED.remove(p.getUUID());
        if (looked > 0 && looked % 10 == 5 && looked < 40) play(level, eye, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.7f + looked * 0.015f);
        if (looked < 40) return;
        LOOKED.remove(p.getUUID());
        for (int j = 0; j < 90; j++) {
            Vec3 r = onRing(j * Math.PI / 45, 9), a = at(s, off, r.x, r.y, r.z);
            level.sendParticles(ParticleTypes.END_ROD, a.x, a.y, a.z, 1, 0, 0, 0, 0.01);
        }
        play(level, eye, SoundEvents.BELL_RESONATE, 2, 1.4f);
        play(level, eye, SoundEvents.GRINDSTONE_USE, 0.8f, 0.6f);
        level.destroyBlock(closed, false);
    }

    // ---- The Pool Remembers ----

    private static void pool(Kit k) {
        // What's there: five pillars of an arcade, no two the same height, one lintel and what fell.
        int[] high = {5, 2, 5, 1, 3};
        k.box(-10, 0, -6, 10, 0, -2, "polished_crownstone|crownstone_bricks|crownstone_bricks");
        for (int j = 0; j < 5; j++) k.col(j * 4 - 8, -4, 1, high[j], PILLAR);
        k.set(-8, 6, -4, BRICK).set(-7, 6, -4, "crownstone_brick_slab").set(0, 6, -4, BRICK).set(1, 6, -4, BRICK).set(2, 6, -4, "crownstone_brick_slab");
        k.set(-5, 1, -3, BRICK).set(-3, 1, -5, "crownstone_pillar[axis=x]").set(-2, 1, -5, "crownstone_pillar[axis=x]").set(5, 1, -6, "crownstone_pillar[axis=z]").set(9, 1, -3, "crownstone_brick_slab");
        // Under the paving of the fourth arch.
        k.chest(6, -1, -4, Direction.SOUTH, "keter_thorns").set(6, 0, -4, "crownstone_bricks");
        // The pool, in a basin of its own, so that it holds wherever it is.
        for (int x = -11; x <= 11; x++) for (int z = -2; z <= 9; z++) {
            double edge = Math.max(Math.abs(x) - 9.5, z - 7.2) + (AbyssMap.noise(k.hash() + 64, x / 3.0, z / 3.0) - 0.5) * 1.6;
            boolean wet = z >= -1 && edge < 0;
            for (int y = -9; y <= 0; y++) if (wet && y > -9) k.set(x, y, z, "water"); else if (edge < 1.4) k.set(x, y, z, y == 0 ? "polished_crownstone|crownstone_bricks" : "polished_blackstone");
            if (edge < 1.4) k.set(x, 1, z, "air").set(x, 2, z, "air");
        }
        // And what the water has: all of it, upside down, as it was, and bright against the dark of the basin.
        for (int j = 0; j < 5; j++) for (int y = 1; y <= 5; y++) k.set(j * 4 - 8, -y, 1, HALO);
        for (int x = -9; x <= 9; x++) k.set(x, -6, 1, x % 4 == 0 ? SCRIPT : HALO);
        for (int j = 0; j < 4; j++) k.set(j * 4 - 7, -5, 1, "halo_stone_stairs[facing=west,half=bottom,waterlogged=true]").set(j * 4 - 5, -5, 1, "halo_stone_stairs[facing=east,half=bottom,waterlogged=true]");
        for (int x = -6; x <= 6; x += 4) k.set(x, -3, 2, "light[level=15,waterlogged=true]");
        // In its fourth arch there's a chest.
        k.lit(6, -0.55, 1, "gold_block", new Quaternionf(), 1.3, 0.9, 1).lit(6, -0.75, 1, "polished_blackstone", new Quaternionf(), 1.34, 0.1, 1.04).lit(6, -0.62, 1.5, "polished_blackstone", new Quaternionf(), 0.26, 0.36, 0.16);
    }

    // ---- The Run ----

    private static void start(Kit k) {
        k.disc(0, 0, 6.4, 0, "polished_crownstone|crownstone_bricks").ring(0, 0, 2.6, 3.4, 0, SCRIPT).disc(0, 0, 1.4, 0, HALO).disc(0, 0, 3.8, 1, "air");
        // A shard stood on end, and beside it the great glass.
        k.bar(4, 0, -3, 4, 9, -4, 0, HALO).bar(4, 9, -4, 2, 13, -4, 0, HALO).set(4, 1, -3, SCRIPT).set(4, 4, -3, SCRIPT);
        k.box(-5, 0, -5, -3, 0, -3, POLISHED).box(-5, 1, -5, -3, 1, -3, BRICK).box(-5, 7, -5, -3, 7, -3, BRICK);
        for (int x = -5; x <= -3; x += 2) for (int z = -5; z <= -3; z += 2) k.col(x, z, 2, 6, "crownstone_brick_wall");
        k.loose(-4, 2.75, -4, "glass", 0, 0, 0, 1.5, 1.4, 1.5).loose(-4, 5.25, -4, "glass", 0, 0, 0, 1.5, 1.4, 1.5).loose(-4, 4, -4, "glass", 0, 0, 0, 0.4, 1.2, 0.4).loose(-4, 5, -4, "pale_ash[layers=8]", 0, 0, 0, 1.36, 0.8, 1.36).loose(-4, 2.25, -4, "pale_ash[layers=8]", 0, 0, 0, 1.36, 0.3, 1.36);
    }

    /** A shard stood on end by one of the places a course goes to. */
    static void shard(Kit k) {
        k.box(0, -1, 0, 1, 8, 1, HALO).box(0, 9, 0, 0, 12, 1, HALO).col(0, 0, 13, 15, HALO);
        for (int y = 1; y < 12; y += 4) k.set(0, y, 0, SCRIPT).set(0, y, 1, SCRIPT);
        // The gold edge that every piece of the great rings has.
        k.lit(-0.5, 7.5, -0.5, "gold_block", new Quaternionf(), 0.18, 15, 0.18);
    }

    /** How near one has to come to a mark. */
    private static final double TOUCH = 4.5;
    /** The pace of a course nobody has won, in blocks a second, and what it takes at each mark. */
    private static final double PACE = 7, TURN = 3;
    private static final DustParticleOptions SHED = new DustParticleOptions(0x4A443C, 1.1f);
    /** The trail is kept a point every so many ticks. */
    private static final int EVERY = 5;

    private static final class Race {
        long course;
        Vec3 off, glass, from;
        /** Off the disc, and out of sight of it. */
        boolean away, gone;
        /** Where the marks are, in the floor's own coordinates: what's under them may not be there yet. */
        List<Vec3> marks;
        /** Whoever is raced against, a point for every {@link #EVERY} ticks. */
        List<Vec3> pace;
        final List<Vec3> own = new ArrayList<>();
        int time = -60, next;
        /** When this race was last looked at: whoever has been away from Keter isn't racing. */
        long seen;
        /** How far to the side of its trail it sets off from, whether it's standing, and how many steps it has taken. */
        Vec3 aside;
        boolean stands;
        Vec3 way = new Vec3(0, 0, 1);
        int steps;
        /** The needle that stands on the next mark, which only whoever is racing has been told of. */
        net.minecraft.world.entity.@Nullable Entity needle;
    }

    private static final Map<UUID, Race> RACES = new HashMap<>();

    /** A start somebody is near, and what's to be seen there on their screen: nothing, if the start does nothing. */
    private static final class Waiting {
        long course, seen;
        List<Vec3> marks, pace;
        Vec3 off, aside, glass;
        /** The pair somebody set off from, and the empty one beside it. */
        final List<Display.ItemDisplay> pairs = new ArrayList<>();
        /** Where in the trail it leaves its place: whoever won may have been slow to. */
        int time, goes;
    }

    private static final Map<UUID, Waiting> WAITING = new HashMap<>();
    /** From how far off the start is laid out, and how far from the middle of the disc the other sets off, which leaves the middle for you. */
    private static final double SEEN = 60, BESIDE = 1.7;
    /** By a start the steps set off again and again, so many of them each time, so many ticks apart. */
    private static final int AGAIN = 130, SETS_OFF = 15;

    /** A footprint that's on one player's screen and not in the world, until a time. */
    private record Step(Display.ItemDisplay print, long until) {}

    private static final Map<UUID, java.util.ArrayDeque<Step>> STEPS = new HashMap<>();
    /** How long a print stays: long enough in a race to be followed by whoever is well behind. */
    private static final int STAYS = 160, STAYS_BY_START = 55;
    /** Slower than this and it's standing, in blocks a second. */
    private static final double STANDS = 0.6;

    static void clear() {
        RACES.clear();
        WAITING.clear();
        STEPS.clear();
        LOOKED.clear();
    }

    /** The trail a course has before anybody has won it: from mark to mark, over the gaps in long low leaps. */
    static List<Vec3> first(Vec3 from, List<Vec3> marks) {
        List<Vec3> all = new ArrayList<>();
        Vec3 at = from;
        for (Vec3 to : marks) {
            double d = to.distanceTo(at);
            int points = (int) Math.ceil((d / PACE + TURN) * 20 / EVERY);
            for (int j = 0; j < points; j++) {
                double t = Math.min(1, j / (points * 0.9));
                all.add(at.lerp(to, t).add(0, Math.sin(t * Math.PI) * d * 0.08, 0));
            }
            at = to;
        }
        all.add(at);
        return all;
    }

    private static List<Vec3> marks(AbyssMap map, Spots.Spot s) {
        return KeterCourse.of(map, s).stream().map(m -> new Vec3(m[0], m[1], m[2])).toList();
    }

    /** Lays the nearest start out, if there's one about, and clears away another's. */
    private static void waits(ServerLevel level, AbyssMap map, ServerPlayer p, Vec3 v, Vec3 off) {
        long now = level.getGameTime();
        Waiting w = WAITING.get(p.getUUID());
        // Whoever has been elsewhere may have lost sight of it for good.
        if (w != null && now - w.seen > 40) {
            forget(p);
            w = null;
        }
        Spots.Spot best = null;
        for (AbyssMap.Island i : map.islands(AbyssMap.KETER, v.x - SEEN, v.z - SEEN, v.x + SEEN, v.z + SEEN, v.y - 48, v.y + 48)) {
            if (i.find() < 0 || !Finds.ALL.get(i.find()).name().equals(RUN)) continue;
            Spots.Spot s = Spots.of(i).getFirst();
            if (s.to(v.x, v.z) <= SEEN && (best == null || s.to(v.x, v.z) < best.to(v.x, v.z)) && level.isLoaded(BlockPos.containing(at(s, off, 0, 1, 0)))) best = s;
        }
        if (w != null && (best == null || w.course != best.hash())) {
            forget(p);
            w = null;
        }
        if (best == null) return;
        if (w == null) {
            w = new Waiting();
            w.course = best.hash();
            w.marks = marks(map, best);
            w.off = off;
            w.glass = at(best, off, -4, 4, -4);
            WAITING.put(p.getUUID(), w);
            if (w.marks.size() >= 3) {
                sweep(level, best, off);
                Vec3 on = at(best, off, 0, 1, 0), way = w.marks.getFirst().add(off).subtract(on).multiply(1, 0, 1).normalize();
                w.aside = new Vec3(way.z, 0, -way.x).scale(-BESIDE);
                w.pace = pace(level, best, w.marks);
                while (w.goes + 1 < w.pace.size() && w.pace.get(w.goes + 1).distanceTo(w.pace.getFirst()) < 0.5) w.goes++;
                pair(level, p, w.pairs, "ash_step", on.add(w.aside), way);
                pair(level, p, w.pairs, "empty_step", on, way);
            }
        }
        w.seen = now;
    }

    private static void forget(ServerPlayer p) {
        Waiting w = WAITING.remove(p.getUUID());
        if (w != null) gone(p, w.pairs);
    }

    private static void gone(ServerPlayer p, List<Display.ItemDisplay> prints) {
        if (!prints.isEmpty()) p.connection.send(new ClientboundRemoveEntitiesPacket(prints.stream().mapToInt(net.minecraft.world.entity.Entity::getId).toArray()));
        prints.clear();
    }

    /** Now and then the steps go off from beside the empty pair, the way the course goes, with nobody in them. */
    private static void setsOff(ServerLevel level, ServerPlayer p, Waiting w) {
        if (w.pace == null) return;
        int n = w.time++ % (AGAIN / EVERY), at = w.goes + n;
        if (n >= SETS_OFF || at + 1 >= w.pace.size()) return;
        Vec3 from = w.pace.get(at).add(w.off), to = w.pace.get(at + 1).add(w.off), way = to.subtract(from);
        if (way.horizontalDistance() > 0.05) step(level, p, to.add(w.aside.scale(Math.max(0, 1 - n / 8.0))), way, n % 2 == 0, STAYS_BY_START);
        // And a little runs through the great glass for as long as they do.
        Vec3 glass = w.glass;
        for (int k = 0; k < 2; k++) level.sendParticles(p, ParticleTypes.WHITE_ASH, true, false, glass.x, glass.y, glass.z, 6, 0.05, 0.4, 0.05, 0);
    }

    /** Two prints side by side, where somebody stood. */
    private static void pair(ServerLevel level, ServerPlayer p, List<Display.ItemDisplay> into, String what, Vec3 at, Vec3 way) {
        for (boolean left : new boolean[] {true, false}) into.add(print(level, p, what, at, way, left, 0.42));
    }

    private static Display.ItemDisplay print(ServerLevel level, ServerPlayer p, String what, Vec3 at, Vec3 way, boolean left, double apart) {
        Vec3 dir = way.multiply(1, 0, 1).normalize(), to = onGround(level, at.add(new Vec3(dir.z, 0, -dir.x).scale(left ? apart : -apart)));
        Display.ItemDisplay d = new Display.ItemDisplay(EntityTypes.ITEM_DISPLAY, level);
        net.minecraft.world.item.ItemStack looks = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.PAPER);
        looks.set(net.minecraft.core.component.DataComponents.ITEM_MODEL, DarkTorchMod.id(what + (left ? "_left" : "_right")));
        CompoundTag t = new CompoundTag();
        t.store("item", net.minecraft.world.item.ItemStack.CODEC, level.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), looks);
        t.store("transformation", Transformation.EXTENDED_CODEC, new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(1.4f), new Quaternionf()));
        t.putFloat("view_range", 5);
        d.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), t));
        // One a hair over the other, for where they overlap.
        d.snapTo(to.x, to.y + (left ? 0.02 : 0.026), to.z, yaw(dir), 0);
        tell(p, d);
        return d;
    }

    /** A print that comes down with a breath of ash, which is what's seen of it from far off, and goes again. */
    private static void step(ServerLevel level, ServerPlayer p, Vec3 at, Vec3 way, boolean left, int stays) {
        Display.ItemDisplay d = print(level, p, "ash_step", at, way, left, 0.26);
        STEPS.computeIfAbsent(p.getUUID(), u -> new java.util.ArrayDeque<>()).add(new Step(d, level.getGameTime() + stays));
        Vec3 on = d.position();
        level.sendParticles(p, SHED, true, true, on.x, on.y + 0.25, on.z, 14, 0.3, 0.16, 0.3, 0);
        level.sendParticles(p, ParticleTypes.ASH, true, false, on.x, on.y + 0.4, on.z, 8, 0.3, 0.3, 0.3, 0);
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.POWDER_SNOW_STEP), SoundSource.AMBIENT, on.x, on.y, on.z, 1.6f, left ? 0.75f : 0.85f, level.getRandom().nextLong()));
    }

    /** Takes away the prints that have been there long enough, or all of them. */
    private static void fade(ServerLevel level, ServerPlayer p, boolean all) {
        var steps = STEPS.get(p.getUUID());
        if (steps == null) return;
        List<Display.ItemDisplay> old = new ArrayList<>();
        // A race's stay for longer than those by a start, so they don't go in the order they came.
        steps.removeIf(s -> {
            boolean goes = all || level.getGameTime() >= s.until || level.getGameTime() < s.until - STAYS;
            if (goes) old.add(s.print);
            return goes;
        });
        if (!all) for (var d : old) level.sendParticles(p, ParticleTypes.ASH, false, false, d.getX(), d.getY() + 0.1, d.getZ(), 5, 0.2, 0.05, 0.2, 0);
        gone(p, old);
        if (steps.isEmpty()) STEPS.remove(p.getUUID());
    }

    /** The top of the ground at a place that's in it or not far over it, or the place itself: over a gap, the prints go on in the air. */
    private static Vec3 onGround(ServerLevel level, Vec3 at) {
        BlockPos b = BlockPos.containing(at.add(0, 0.1, 0));
        if (!level.isLoaded(b)) return at;
        boolean in = top(level, b) > 0;
        for (int k = 0; k < 16; k++) {
            double top = top(level, b), over = in ? top(level, b.above()) : 0;
            if (top > 0 && over <= 0) return new Vec3(at.x, b.getY() + top, at.z);
            b = in ? b.above() : b.below();
        }
        return at;
    }

    /** How much of a block there is to stand on, as it looks and not as it's walked on: one sinks into ash. */
    private static double top(ServerLevel level, BlockPos b) {
        BlockState s = level.getBlockState(b);
        if (!(s.getBlock() instanceof PaleAshBlock) && s.getCollisionShape(level, b).isEmpty()) return 0;
        var shape = s.getShape(level, b);
        return shape.isEmpty() ? 0 : shape.max(Direction.Axis.Y);
    }

    /** The first starts that were made lie under ash. */
    private static void sweep(ServerLevel level, Spots.Spot s, Vec3 off) {
        BlockPos on = BlockPos.containing(at(s, off, 0, 1, 0));
        for (BlockPos b : BlockPos.betweenClosed(on.offset(-3, 0, -3), on.offset(3, 1, 3)))
            if (b.distToLowCornerSqr(on.getX(), b.getY(), on.getZ()) <= 3.8 * 3.8 && level.getBlockState(b).getBlock() instanceof PaleAshBlock) level.setBlock(b, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    private static float yaw(Vec3 way) {
        return (float) Math.toDegrees(Math.atan2(-way.x, way.z));
    }

    /** Puts something on one player's screen that isn't in the world. */
    private static void tell(ServerPlayer p, net.minecraft.world.entity.Entity e) {
        p.connection.send(new ClientboundAddEntityPacket(e.getId(), e.getUUID(), e.getX(), e.getY(), e.getZ(), e.getXRot(), e.getYRot(), e.getType(), 0, Vec3.ZERO, e.getYHeadRot()));
        tellMore(p, e, e.getEntityData().getNonDefaultValues());
    }

    private static void tellMore(ServerPlayer p, net.minecraft.world.entity.Entity e, @Nullable List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> data) {
        if (data != null) p.connection.send(new ClientboundSetEntityDataPacket(e.getId(), data));
    }

    /** The trail of whoever won a course last, or of nobody. */
    private static List<Vec3> pace(ServerLevel level, Spots.Spot s, List<Vec3> marks) {
        List<Vec3> won = Won.of(level).trails.get(s.hash());
        return won != null ? won : first(new Vec3(s.x(), s.y() + 1, s.z()), marks);
    }

    private static void begin(ServerLevel level, AbyssMap map, ServerPlayer p, Spots.Spot s, Vec3 off) {
        if (p.position().subtract(at(s, off, 0, 1, 0)).horizontalDistance() > 1.6 || Math.abs(p.getY() - s.y() - 1) > 1.5) return;
        // Nobody races before they've seen what against.
        Waiting w = WAITING.get(p.getUUID());
        if (w == null || w.course != s.hash() || w.pace == null) return;
        forget(p);
        fade(level, p, true);
        Race r = new Race();
        r.course = s.hash();
        r.off = off;
        r.glass = at(s, off, -4, 4, -4);
        r.from = at(s, off, 0, 1, 0);
        r.marks = w.marks;
        r.pace = w.pace;
        r.aside = w.aside;
        r.seen = level.getGameTime();
        RACES.put(p.getUUID(), r);
    }

    private static void race(ServerLevel level, ServerPlayer p, Race r) {
        if (level.getGameTime() - r.seen > 5) {
            end(p, r);
            return;
        }
        r.seen = level.getGameTime();
        int time = r.time++;
        Vec3 mark = r.marks.get(r.next).add(r.off);
        if (r.needle == null) {
            needle(level, p, r, mark);
            stand(level, p, r, r.from.add(r.aside), mark.subtract(r.from));
        }
        if (time < 0) {
            // Three notes, and then it's away. Whoever steps off before that isn't racing.
            if (time % 20 == 0) play(level, p.position(), SoundEvents.NOTE_BLOCK_BELL.value(), 1, 0.8f);
            if (p.position().subtract(r.glass).horizontalDistance() > 9) end(p, r);
            return;
        }
        if (time == 0) play(level, p.position(), SoundEvents.NOTE_BLOCK_BELL.value(), 1.5f, 1.6f);
        if (time % 3 == 0 && p.position().distanceTo(r.glass) < 48) level.sendParticles(p, ParticleTypes.WHITE_ASH, true, false, r.glass.x, r.glass.y, r.glass.z, 6, 0.05, 0.4, 0.05, 0);
        // Whoever comes back to the stone is starting again, and it's laid out again for whoever has given up and come back.
        double back = p.position().distanceTo(r.from);
        r.away |= back > 6;
        r.gone |= back > 25;
        if (r.away && back < 1.6 || r.gone && back < 14) {
            end(p, r);
            return;
        }
        if (time % EVERY == 0) {
            r.own.add(p.position().subtract(r.off));
            int n = time / EVERY;
            if (n >= r.pace.size() || p.position().distanceTo(mark) > 260) {
                // The ash has run out. The stone is there to be stood on again.
                play(level, p.position(), SoundEvents.SAND_FALL, 1.5f, 0.6f);
                play(level, p.position(), SoundEvents.NOTE_BLOCK_BELL.value(), 1, 0.5f);
                end(p, r);
                return;
            }
            tread(level, p, r, n);
        }
        if (p.position().subtract(mark).horizontalDistance() > TOUCH || Math.abs(p.getY() - mark.y) > 5) return;
        play(level, p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 2, 0.8f + r.next * 0.15f);
        level.sendParticles(ParticleTypes.END_ROD, mark.x, mark.y + 1, mark.z, 24, 0.6, 1, 0.6, 0.08);
        if (++r.next < r.marks.size()) {
            needle(level, p, r, r.marks.get(r.next).add(r.off));
            return;
        }
        end(p, r);
        play(level, p.position(), SoundEvents.BELL_RESONATE, 2, 1.5f);
        Won won = Won.of(level);
        // Only the first time is there anything to be had. After that, it's whose prints they are.
        // The first win counts as won only once its chest stands: with no ground for it, the next win is still the first.
        if (won.trails.containsKey(r.course) || prize(level, BlockPos.containing(mark), p)) won.trails.put(r.course, List.copyOf(r.own));
        won.setDirty();
    }

    /** The other's next step, on the ground or in the air over a gap. Where it has stopped it stands, until it goes on. */
    private static void tread(ServerLevel level, ServerPlayer p, Race r, int n) {
        Vec3 from = r.pace.get(Math.max(0, n - 1)), to = r.pace.get(n), way = to.subtract(from);
        // It comes in from beside you, over the first two seconds.
        Vec3 off = r.off.add(r.aside.scale(Math.max(0, 1 - n / 8.0)));
        if (way.length() * 20 / EVERY < STANDS || way.horizontalDistance() < 0.05) {
            if (n > 0 && !r.stands) stand(level, p, r, to.add(off), r.way);
            r.stands = true;
            return;
        }
        r.stands = false;
        r.way = way;
        // In a long leap there are more of them, or they'd be too far apart to be a trail.
        int more = Math.clamp((int) Math.ceil(way.length() / 2.4), 1, 4);
        for (int k = 1; k <= more; k++) step(level, p, from.lerp(to, k / (double) more).add(off), way, r.steps++ % 2 == 0, STAYS);
    }

    private static void stand(ServerLevel level, ServerPlayer p, Race r, Vec3 at, Vec3 way) {
        for (boolean left : new boolean[] {true, false}) step(level, p, at, way, left, STAYS);
    }

    /** A chest near the mark, on the first clear ground. Whether there was any. */
    static boolean prize(ServerLevel level, BlockPos mark, ServerPlayer p) {
        for (int k = 0; k < 60; k++) {
            double a = k * 2.4, far = 1.5 + Math.sqrt(k) * 0.6;
            BlockPos on = SecondTrail.ground(level, mark.offset((int) Math.round(Math.cos(a) * far), 1, (int) Math.round(Math.sin(a) * far)));
            if (on == null) continue;
            BlockState s = level.getBlockState(on);
            BlockPos at = s.getBlock() instanceof PaleAshBlock && s.getValue(PaleAshBlock.LAYERS) < 8 ? on : on.above();
            Vec3 to = p.position().subtract(Vec3.atCenterOf(at));
            level.setBlock(at, AbyssBlocks.chest(AbyssMap.KETER).setValue(ChestBlock.FACING, Direction.getApproximateNearest(to.x, 0, to.z)), Block.UPDATE_ALL);
            if (level.getBlockEntity(at) instanceof RandomizableContainerBlockEntity c) c.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, DarkTorchMod.id("chests/keter_thorns")), level.getRandom().nextLong());
            level.sendParticles(ParticleTypes.END_ROD, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.05);
            return true;
        }
        return false;
    }

    /** Stands a tall gold needle on a mark. It isn't in the world, only on the racer's screen, and its edge shows through whatever is in between. */
    private static void needle(ServerLevel level, ServerPlayer p, Race r, Vec3 mark) {
        lift(p, r);
        Display.BlockDisplay d = new Display.BlockDisplay(EntityTypes.BLOCK_DISPLAY, level);
        CompoundTag t = new CompoundTag();
        t.store("block_state", BlockState.CODEC, Blocks.GOLD_BLOCK.defaultBlockState());
        t.store("brightness", Brightness.CODEC, Brightness.FULL_BRIGHT);
        t.store("transformation", Transformation.EXTENDED_CODEC, new Transformation(new Vector3f(-0.35f, 0, 0), new Quaternionf().rotationY((float) Math.PI / 4), new Vector3f(0.5f, 40, 0.5f), new Quaternionf()));
        t.putFloat("view_range", 6);
        t.putInt("glow_color_override", 0xFFD75E);
        t.putBoolean("Glowing", true);
        d.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), t));
        d.setPos(mark);
        r.needle = d;
        tell(p, d);
    }

    private static void lift(ServerPlayer p, Race r) {
        if (r.needle != null) p.connection.send(new ClientboundRemoveEntitiesPacket(r.needle.getId()));
    }

    private static void end(ServerPlayer p, Race r) {
        lift(p, r);
        RACES.remove(p.getUUID());
    }

    /** The trail of whoever won each course last, for as long as the world lasts. */
    static final class Won extends SavedData {
        private static final Codec<Won> CODEC = Codec.unboundedMap(Codec.STRING.xmap(Long::parseLong, String::valueOf), Vec3.CODEC.listOf()).xmap(Won::new, w -> w.trails);
        private static final SavedDataType<Won> TYPE = new SavedDataType<>(DarkTorchMod.id("keter_runs"), () -> new Won(Map.of()), CODEC);
        final Map<Long, List<Vec3>> trails;

        private Won(Map<Long, List<Vec3>> trails) {
            this.trails = new HashMap<>(trails);
        }

        static Won of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }
    }

    // ---- All three ----

    /** Called every tick for everyone in Keter. */
    static void tick(ServerLevel level, AbyssMap map, ServerPlayer p) {
        fade(level, p, false);
        Race r = RACES.get(p.getUUID());
        if (r != null) {
            race(level, p, r);
            return;
        }
        if ((level.getGameTime() + p.getId()) % 5 != 0) return;
        Vec3 v = Slabs.virtual(p.position()), off = p.position().subtract(v);
        if ((level.getGameTime() + p.getId()) % 10 == 0) waits(level, map, p, v, off);
        Waiting w = WAITING.get(p.getUUID());
        if (w != null) setsOff(level, p, w);
        for (AbyssMap.Island i : map.islands(AbyssMap.KETER, v.x - 30, v.z - 30, v.x + 30, v.z + 30, v.y - 20, v.y + 20)) {
            if (i.find() < 0) continue;
            Spots.Spot s = Spots.of(i).getFirst();
            if (s.to(v.x, v.z) > 30) continue;
            switch (Finds.ALL.get(s.find()).name()) {
                case RING -> lookOn(level, p, s, off);
                case RUN -> begin(level, map, p, s, off);
                default -> {}
            }
        }
    }

    /** For looking at them: stands you where the nearest of the three is played from, facing it, and says where it is and where a course goes. */
    static int look(ServerLevel level, ServerPlayer p) {
        AbyssMap map = AbyssLight.map(level);
        Vec3 v = Slabs.virtual(p.position()), off = p.position().subtract(v);
        var near = new ArrayList<>(map.islands(AbyssMap.KETER, v.x - 60, v.z - 60, v.x + 60, v.z + 60, v.y - 60, v.y + 60));
        near.sort(java.util.Comparator.comparingDouble(i -> v.distanceToSqr(i.x(), i.y(), i.z())));
        for (AbyssMap.Island i : near) {
            if (i.find() < 0) continue;
            Spots.Spot s = Spots.of(i).getFirst();
            double z = switch (Finds.ALL.get(s.find()).name()) { case RING -> BACK; case POOL -> 8.6; case RUN -> 6; default -> -1; };
            if (z < 0) continue;
            Vec3 to = at(s, off, 0, 1, z), way = turned(s, new Vec3(0, 0, -1));
            p.teleportTo(level, to.x, to.y, to.z, java.util.Set.of(), (float) Math.toDegrees(Math.atan2(-way.x, way.z)), z == BACK ? -17 : z == 6 ? 12 : 45, true);
            p.sendSystemMessage(net.minecraft.network.chat.Component.literal(Finds.ALL.get(s.find()).name()));
            if (z == 6) for (double[] m : KeterCourse.of(map, s)) p.sendSystemMessage(net.minecraft.network.chat.Component.literal("%.1f %.1f %.1f".formatted(m[0] + off.x, m[1] + off.y, m[2] + off.z)));
            return 1;
        }
        return 0;
    }

    private static Vec3 turned(Spots.Spot s, Vec3 v) {
        return switch ((int) (AbyssMap.unit(s.hash(), 61) * 4)) { case 0 -> v; case 1 -> new Vec3(-v.z, v.y, v.x); case 2 -> new Vec3(-v.x, v.y, -v.z); default -> new Vec3(v.z, v.y, -v.x); };
    }

    /** A place in a find's own terms, as {@link Kit} has them, in the world. */
    static Vec3 at(Spots.Spot s, Vec3 off, double x, double y, double z) {
        return new Vec3(Math.floor(s.x()) + 0.5, s.y(), Math.floor(s.z()) + 0.5).add(turned(s, new Vec3(x, y, z))).add(off);
    }

    private static void play(ServerLevel level, Vec3 at, SoundEvent what, float loud, float pitch) {
        level.playSound(null, at.x, at.y, at.z, what, SoundSource.AMBIENT, loud, pitch);
    }
}
