package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.Blows;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * The Obelus: a pair of dividers six blocks tall, that rules a lead room into smaller ones. It draws each line in pencil, and eight seconds
 * later it's back on the same points to draw it in ink, and then the line's a wall. Struck on its hinge at the pencil, it reels at the ink.
 *
 * <p>What stands where this entity does is the hinge, which is the soft part. The legs are two things of its own that take a quarter.
 */
public class Obelus extends Fight<Obelus.Act> {
    public enum Act { FOLDED, MEASURES, PENCILS, WAITS, INKS, REELS, DOUBTS, WIPES, ENDS }

    /** How long each leg is, and how far they go apart at most. */
    private static final double LEG = 6.3, SPAN = 12;
    private static final int IN = 12, HIGH = 11, MOST = 8, SWING = 16, CELL = 40;
    private static final Block BAR = Blocks.CONCRETE.black();
    private static final Vector3fc NOWHERE = new Vector3f();
    private static final EntityDataAccessor<Vector3fc> LEFT = SynchedEntityData.defineId(Obelus.class, EntityDataSerializers.VECTOR3), RIGHT = SynchedEntityData.defineId(Obelus.class, EntityDataSerializers.VECTOR3);

    // ---- The room ----

    private static final class Rooms {
        static final Arena ROOM = room();
    }

    private static Arena room() {
        Arena a = new Arena();
        BlockState lead = AbyssBlocks.LEAD_SHEET.get().defaultBlockState(), leaf = AbyssBlocks.LEAD_DOOR_LEAF.get().defaultBlockState(), holes = AbyssBlocks.PIGEONHOLES.get().defaultBlockState();
        int w = IN + 1;
        for (int x = -w; x <= w; x++) for (int z = -w; z <= w; z++) {
            boolean wall = Math.abs(x) == w || Math.abs(z) == w;
            // The floor's ruled already, very faintly, in squares.
            a.set(x, -1, z, wall || Math.floorMod(x, 6) != 0 && Math.floorMod(z, 6) != 0 ? lead : Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            a.set(x, HIGH, z, lead);
            for (int y = 0; y < HIGH; y++) {
                BlockState s = Blocks.AIR.defaultBlockState();
                if (wall) {
                    int along = Math.abs(x) == w ? z : x;
                    boolean door = Math.abs(along) < 2 && !(z == w && Math.abs(x) < w), jamb = Math.abs(along) == 2 && !(z == w && Math.abs(x) < w);
                    if (door && y < 4 && Math.abs(x) != Math.abs(z)) s = Blocks.AIR.defaultBlockState();
                    else if (jamb && y < 5 || door && y == 4) s = leaf;
                    else if (Math.abs(along) % 6 == 5 && y > 0 && y < 8) s = y == 3 || y == 6 ? BAR.defaultBlockState() : holes;
                    else if (Math.abs(along) == 8 && y == 8) s = AbyssBlocks.HALL_LAMP.get().defaultBlockState();
                    else s = lead;
                }
                a.set(x, y, z, s);
            }
        }
        // The bar that wakes it: across the door it hangs over.
        for (int x = -1; x <= 1; x++) for (int y = 0; y < 4; y++) a.set(x, y, -w, y == 1 || y == 2 ? BAR.defaultBlockState() : leaf);
        return a;
    }

    @Override
    public Arena arena() {
        return Rooms.ROOM;
    }

    private BlockPos o(BlockPos p) {
        return p.subtract(BlockPos.containing(home));
    }

    private static boolean in(BlockPos o) {
        return Math.abs(o.getX()) <= IN && Math.abs(o.getZ()) <= IN && o.getY() >= 0 && o.getY() < HIGH;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        if (home == null) return false;
        BlockPos o = o(p);
        return Math.abs(o.getX()) <= IN + 1 && Math.abs(o.getZ()) <= IN + 1 && o.getY() >= -1 && o.getY() <= HIGH;
    }

    /** Anybody can put a block down in here, for as long as nothing's ruled over it. */
    @Override
    protected boolean lets(BlockPos p) {
        if (!in(o(p))) return false;
        placed.add(p.immutable());
        return true;
    }

    private boolean inside(Vec3 p) {
        Vec3 d = p.subtract(home);
        return Math.abs(d.x) < IN + 1 && Math.abs(d.z) < IN + 1 && d.y > -1 && d.y < HIGH;
    }

    // ---- Lines ----

    private enum Shape { ACROSS, DOOR, MARGIN, OVERHEAD, CORNER, PEN }

    /** A line it draws. {@code blocks} is the ground it goes over. */
    private static final class Rule {
        final Shape shape;
        final Vec3 from, to;
        final Set<BlockPos> blocks;
        final double y;
        int pencil, ink;
        boolean struck;

        Rule(Shape shape, Vec3 from, Vec3 to, Set<BlockPos> blocks, double y) {
            this.shape = shape;
            this.from = from;
            this.to = to;
            this.blocks = blocks;
            this.y = y;
        }

        double run() {
            return to.subtract(from).horizontalDistance();
        }

        Zone zone() {
            return Zone.lane(from, to, 1).tall(1, 3);
        }
    }

    private static final class Bar {
        final Map<BlockPos, Integer> blocks = new HashMap<>();
        int until;
    }

    private final List<Rule> set = new ArrayList<>();
    private final List<Bar> bars = new ArrayList<>();
    private final Set<BlockPos> placed = new HashSet<>();
    private final Prop[] legs = new Prop[2];
    private final Set<UUID> inked = new HashSet<>();
    private final Map<UUID, Map<Integer, Integer>> doubted = new HashMap<>();
    private Vec3 a = Vec3.ZERO, b = Vec3.ZERO, a0 = Vec3.ZERO, b0 = Vec3.ZERO, a1 = Vec3.ZERO, b1 = Vec3.ZERO;
    private int stepping, steps, clock, at, doubtCd, reelCd, wait;
    private double drops;
    private boolean woken;
    private Set<BlockPos> cell = Set.of();
    private @Nullable UUID blocker;
    private final List<Shape> lately = new ArrayList<>();

    // ---- Client only ----
    private Vec3 wasLeft = Vec3.ZERO, wasRight = Vec3.ZERO, isLeft = Vec3.ZERO, isRight = Vec3.ZERO;

    public Obelus(EntityType<? extends Obelus> type, Level level) {
        super(type, level, "obelus", Act.class, BossEvent.BossBarColor.WHITE);
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LEFT, NOWHERE).define(RIGHT, NOWHERE);
    }

    /** On a screen: where a foot is from the hinge. */
    public Vec3 foot(boolean left, float partial) {
        return (left ? wasLeft : wasRight).lerp(left ? isLeft : isRight, partial);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) return;
        wasLeft = isLeft;
        wasRight = isRight;
        isLeft = new Vec3(entityData.get(LEFT));
        isRight = new Vec3(entityData.get(RIGHT));
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (what != legs[0] && what != legs[1]) return false;
        // Iron.
        sound(SoundEvents.ANVIL_PLACE, 0.5f, 1.7f);
        return super.hurtServer(level, source, damage / 4);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (act() == Act.ENDS) return false;
        if (!woken && source.getEntity() instanceof ServerPlayer p && Blows.fair(p)) {
            join(p);
            begins(level);
        }
        boolean took = super.hurtServer(level, source, amount);
        if (source.getEntity() instanceof ServerPlayer && act() == Act.PENCILS && at < set.size() && reelCd <= 0 && !set.get(at).struck) {
            set.get(at).struck = true;
            reelCd = ticks("reel_rest", 200);
            level.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.7, getZ(), 16, 0.4, 0.4, 0.4, 0.3);
            sound(SoundEvents.BELL_BLOCK, 1.4f, 1.6f);
        }
        if (left() <= 0.001f && act() != Act.ENDS) {
            clears(level);
            act(Act.ENDS);
        }
        return took;
    }

    @Override
    protected float floor() {
        return 0.0005f;
    }

    // ---- Going about on two points ----

    private void feet(Vec3 left, Vec3 right, int ticks) {
        a0 = a;
        b0 = b;
        a1 = left;
        b1 = right;
        stepping = 0;
        steps = Math.max(1, ticks);
    }

    private void moves(ServerLevel level) {
        if (stepping < steps) {
            stepping++;
            double t = stepping / (double) steps, k = t * t * (3 - 2 * t);
            a = a0.lerp(a1, k).add(0, Math.sin(Math.PI * k) * Math.min(5, a0.distanceTo(a1) * 0.45), 0);
            b = b0.lerp(b1, k).add(0, Math.sin(Math.PI * k) * Math.min(5, b0.distanceTo(b1) * 0.45), 0);
            if (stepping == steps) {
                a = a1;
                b = b1;
                if (a0.distanceTo(a1) + b0.distanceTo(b1) > 0.5) sound(SoundEvents.HEAVY_CORE_PLACE, 1.2f, 1.4f);
            }
        }
        double apart = Math.min(SPAN, a.subtract(b).horizontalDistance()), up = Math.max(0.6, Math.sqrt(LEG * LEG - apart * apart / 4));
        double wants = act() == Act.REELS ? 1 : act() == Act.ENDS ? act1() : 0;
        drops += (wants - drops) * 0.35;
        Vec3 mid = a.lerp(b, 0.5).multiply(1, 0, 1).add(0, Math.min(a.y, b.y) + up * (1 - drops) + 0.1 * drops - 0.7, 0);
        setPos(mid);
        entityData.set(LEFT, a.subtract(mid).toVector3f());
        entityData.set(RIGHT, b.subtract(mid).toVector3f());
        for (int k = 0; k < 2; k++) {
            Vec3 foot = k == 0 ? a : b, on = foot.lerp(mid, 0.25).multiply(1, 0, 1).add(0, foot.y, 0);
            if (legs[k] == null || legs[k].isRemoved()) legs[k] = Prop.put(level, this, "leg", on, 0, 0.8, 2.6);
            legs[k].setPos(on);
        }
    }

    private double act1() {
        return Math.clamp((since - 20) / 16.0, 0, 1);
    }

    private Vec3 on(double x, double z) {
        return new Vec3(home.x + Math.clamp(x, -IN - 0.2, IN + 0.2), home.y, home.z + Math.clamp(z, -IN - 0.2, IN + 0.2));
    }

    // ---- The fight ----

    @Override
    public void begins(ServerLevel level) {
        if (woken) return;
        woken = true;
        folds(level);
        BlockPos h = BlockPos.containing(home);
        for (int x = -1; x <= 1; x++) for (int y = 1; y <= 2; y++) level.setBlock(h.offset(x, y, -IN - 1), AbyssBlocks.LEAD_DOOR_LEAF.get().defaultBlockState(), 3);
        sound(SoundEvents.CHAIN_BREAK, 2, 0.6f);
        measures(level);
    }

    /** Hung on the lintel, shut. */
    private void folds(ServerLevel level) {
        a = a1 = home.add(-0.3, 4.2 - 4, -IN + 0.4);
        b = b1 = home.add(0.3, 4.2 - 4, -IN + 0.4);
        stepping = steps = 0;
    }

    @Override
    protected void fight(ServerLevel level) {
        reelCd--;
        doubtCd--;
        clock++;
        if (!woken) {
            folds(level);
            moves(level);
            return;
        }
        moves(level);
        doubts(level);
        bars.removeIf(q -> {
            if (clock < q.until) return false;
            lifts(level, q);
            return true;
        });
        switch (act()) {
            case MEASURES -> {
                // Round the edge of the room, never very near to anybody.
                if (since % 14 == 1) strides(level);
                if (since >= ticks("measures", 44)) begins2(level);
            }
            case PENCILS -> pencils(level);
            case WAITS, INKS, REELS -> inks(level);
            case DOUBTS -> doubting(level);
            case WIPES -> {
                if (since >= ticks("wipes", 60)) measures(level);
            }
            case ENDS -> {
                if (since == 1) feet(a.lerp(b, 0.5).add(-0.4, 0, 0), a.lerp(b, 0.5).add(0.4, 0, 0), 14);
                if (since == 34) sound(SoundEvents.ANVIL_LAND, 2, 0.6f);
                if (since < 60) return;
                super.hurtServer(level, damageSources().genericKill(), Float.MAX_VALUE);
            }
            default -> {}
        }
    }

    private void measures(ServerLevel level) {
        act(Act.MEASURES);
        strides(level);
    }

    private void strides(ServerLevel level) {
        double t = clock * 0.03;
        Vec3 best = null;
        ServerPlayer p = near(level);
        for (int k = 0; k < 4 && (best == null || p != null && best.distanceTo(p.position()) < 6); k++) best = on(Math.cos(t + k * 1.7) * 13, Math.sin(t + k * 1.7) * 13);
        Vec3 way = best.subtract(a.lerp(b, 0.5)).multiply(1, 0, 1);
        way = way.length() < 1 ? new Vec3(1, 0, 0) : way.normalize();
        // One leg over the other.
        boolean left = a.distanceTo(best) > b.distanceTo(best);
        Vec3 stays = left ? b : a, goes = stays.add(way.scale(Math.min(6, stays.distanceTo(best) + 2))), g = on(goes.x - home.x, goes.z - home.z);
        feet(left ? g : a, left ? b : g, 12);
    }

    private @Nullable ServerPlayer near(ServerLevel level) {
        ServerPlayer best = null;
        for (ServerPlayer p : fighters(level)) if (inside(p.position()) && (best == null || p.distanceToSqr(this) < best.distanceToSqr(this))) best = p;
        return best;
    }

    // ---- Where the lines go ----

    private void begins2(ServerLevel level) {
        set.clear();
        inked.clear();
        at = 0;
        List<ServerPlayer> all = new ArrayList<>(fighters(level));
        all.removeIf(p -> !inside(p.position()));
        if (all.isEmpty()) {
            act(Act.WIPES);
            return;
        }
        int n = left() > 2 / 3f ? 1 : left() > 1 / 3f ? 2 : 3;
        ServerPlayer p = freest(level, all);
        if (n == 3 && (p.getUUID().equals(blocker) || random.nextInt(3) == 0) && !lately.contains(Shape.PEN)) {
            blocker = null;
            pen(p.position().subtract(home));
        } else for (int k = 0; k < n; k++) set.add(rule(level, all.size() > 1 && k == 0 && all.size() > n ? all.get(random.nextInt(all.size())) : k == 0 ? p : all.get(random.nextInt(all.size())), k));
        for (int k = 0; k < set.size(); k++) {
            Rule r = set.get(k);
            r.pencil = clock + 14 + k * ticks("each", 50);
            r.ink = r.pencil + ticks("echo", 160);
        }
        lately.add(set.getFirst().shape);
        if (lately.size() > 2) lately.removeFirst();
        act(Act.PENCILS);
        goesTo(set.getFirst(), 12);
    }

    /** Whoever has most floor. */
    private ServerPlayer freest(ServerLevel level, List<ServerPlayer> all) {
        ServerPlayer best = all.getFirst();
        int most = -1;
        for (ServerPlayer p : all) {
            int n = flood(level, o(p.blockPosition()), 700).size();
            if (n > most) {
                most = n;
                best = p;
            }
        }
        return best;
    }

    private Rule rule(ServerLevel level, ServerPlayer p, int k) {
        Vec3 at = p.position().subtract(home);
        int x = (int) Math.round(at.x), z = (int) Math.round(at.z), sx = x < 0 ? -1 : 1, sz = z < 0 ? -1 : 1;
        Shape s = Shape.ACROSS;
        if (up(p) > 60) s = Shape.OVERHEAD;
        else if (p.getUUID().equals(blocker)) {
            s = Shape.CORNER;
            blocker = null;
        } else if (door(x, z) != null && k == 0) s = Shape.DOOR;
        else if (IN - Math.max(Math.abs(x), Math.abs(z)) < 3) s = Shape.MARGIN;
        else if (random.nextInt(5) == 0) s = Shape.CORNER;
        if (lately.size() == 2 && lately.get(0) == s && lately.get(1) == s) s = s == Shape.ACROSS ? Shape.CORNER : Shape.ACROSS;
        return switch (s) {
            case OVERHEAD -> line(s, sx * IN, sz * (IN - 8), sx * (IN - 8), sz * IN, Math.clamp(at.y, 0, HIGH - 3));
            case CORNER -> line(s, sx * IN, sz * (IN - 6), sx * (IN - 6), sz * IN, 0);
            case DOOR -> {
                int[] d = door(x, z);
                yield line(s, d[0], d[1], d[2], d[3], 0);
            }
            case MARGIN -> Math.abs(x) > Math.abs(z) ? line(s, sx * (IN - 3), -IN, sx * (IN - 3), IN, 0) : line(s, -IN, sz * (IN - 3), IN, sz * (IN - 3), 0);
            default -> {
                // Between them and where there's most room, so that they're on the smaller side unless they go.
                int off = random.nextInt(3) + 1;
                boolean alongX = random.nextBoolean();
                for (Rule r : set) if (r.shape == Shape.ACROSS) alongX = Math.abs(r.to.x - r.from.x) < 1;
                yield alongX ? line(s, -IN, z - sz * off, IN, z - sz * off, 0) : line(s, x - sx * off, -IN, x - sx * off, IN, 0);
            }
        };
    }

    /** The two ends of the doorway somebody's within five of, or null. */
    private static int @Nullable [] door(int x, int z) {
        if (Math.hypot(IN - x, z) < 5) return new int[] {IN + 1, -1, IN + 1, 1};
        if (Math.hypot(-IN - x, z) < 5) return new int[] {-IN - 1, -1, -IN - 1, 1};
        return null;
    }

    private void pen(Vec3 at) {
        int x = (int) Math.round(Math.clamp(at.x, -IN + 4, IN - 4)), z = (int) Math.round(Math.clamp(at.z, -IN + 4, IN - 4)), sx = random.nextBoolean() ? 1 : -1, sz = random.nextBoolean() ? 1 : -1;
        int x0 = x - sx * 3, z0 = z - sz * 3;
        set.add(line(Shape.PEN, x0, z0, x0 + sx * 8, z0, 0));
        set.add(line(Shape.PEN, x0, z0, x0, z0 + sz * 8, 0));
        set.add(line(Shape.PEN, x0 + sx * 8, z0, x0, z0 + sz * 8, 0));
    }

    private Rule line(Shape shape, int x0, int z0, int x1, int z1, double y) {
        // Every step goes one way at a time, so that nothing slips through a slant.
        Set<BlockPos> on = new LinkedHashSet<>();
        int n = Math.max(1, Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0))), px = x0, pz = z0;
        for (int k = 0; k <= n; k++) {
            int x = (int) Math.round(x0 + (x1 - x0) * k / (double) n), z = (int) Math.round(z0 + (z1 - z0) * k / (double) n);
            if (x != px && z != pz) on.add(new BlockPos(px, 0, z));
            on.add(new BlockPos(x, 0, z));
            px = x;
            pz = z;
        }
        return new Rule(shape, home.add(x0, y, z0), home.add(x1, y, z1), on, y);
    }

    // ---- Pencil ----

    private void goesTo(Rule r, int ticks) {
        Vec3 way = r.to.subtract(r.from).normalize();
        feet(r.from, r.from.add(way.scale(Math.min(1.2, r.run()))), ticks);
    }

    private void pencils(ServerLevel level) {
        if (at >= set.size()) {
            measures(level);
            return;
        }
        Rule r = set.get(at);
        int t = clock - r.pencil;
        Vec3 way = r.to.subtract(r.from).normalize();
        boolean two = r.run() > SPAN;
        if (t == 0) {
            // Where it will go is settled now.
            feet(r.from, two ? r.from.add(way.scale(SPAN)) : r.to, SWING);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.GRINDSTONE_USE, SoundSource.HOSTILE, 1.4f, 1.8f);
        }
        if (t == SWING) {
            FightNet.mark(level, r.zone(), r.ink - clock, 0x8C8C96);
            if (two) feet(r.to, b, SWING);
        }
        if (t == SWING || two && t == 2 * SWING) for (ServerPlayer p : level.players()) if (Blows.fair(p) && r.zone().holds(p)) {
            again();
            hit(level, p, number("pencil", 1), true);
        }
        if (t < (two ? 2 : 1) * SWING + 6) return;
        if (++at < set.size()) {
            int left = set.get(at).pencil - clock;
            if (left > 0) goesTo(set.get(at), Math.min(left, 12));
            return;
        }
        at = 0;
        act(Act.WAITS);
    }

    // ---- Ink ----

    private void inks(ServerLevel level) {
        if (at >= set.size()) {
            if (act() == Act.REELS && since < ticks("reels", 40)) return;
            settles(level);
            return;
        }
        Rule r = set.get(at);
        int t = r.ink - clock;
        if (act() == Act.REELS && since < ticks("reels", 40) && t > 0) return;
        if (t == 20) {
            if (act() == Act.REELS) act(Act.WAITS);
            level.playSound(null, r.from.x, r.from.y + 1, r.from.z, SoundEvents.GRINDSTONE_USE, SoundSource.HOSTILE, 2.2f, 0.7f);
        }
        if (t == 16) {
            // The same points again.
            Vec3 way = r.to.subtract(r.from).normalize();
            double half = Math.min(SPAN, r.run()) / 2;
            Vec3 mid = r.from.lerp(r.to, 0.5);
            feet(mid.subtract(way.scale(half)), mid.add(way.scale(half)), 14);
        }
        if (act() == Act.WAITS && t > 20 && since % 14 == 1) strides(level);
        if (t > 0) return;
        bars(level, r);
        at++;
        act(r.struck ? Act.REELS : Act.INKS);
        if (r.struck) sound(SoundEvents.IRON_GOLEM_DAMAGE, 2, 0.6f);
    }

    /** The line's a wall now. Whoever was on it is put out on the side with more room. */
    private void bars(ServerLevel level, Rule r) {
        BlockPos h = BlockPos.containing(home);
        Bar bar = new Bar();
        bar.until = clock + (r.struck ? ticks("cracked", 160) : ticks("stands", 600));
        List<ServerPlayer> on = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && r.zone().holds(p)) on.add(p);
        for (BlockPos q : r.blocks) for (int y = 0; y < 3; y++) {
            BlockPos w = h.offset(q).above(y + (int) Math.floor(r.y));
            BlockState s = level.getBlockState(w);
            if (!s.isAir() && !placed.contains(w)) continue;
            if (placed.remove(w)) level.levelEvent(2001, w, Block.getId(s));
            level.setBlock(w, BAR.defaultBlockState(), 2);
            bar.blocks.put(w, 0);
        }
        bars.add(bar);
        int most = MOST + 2 * (Math.max(1, fighters(level).size()) - 1);
        while (bars.size() > most) lifts(level, bars.removeFirst());
        level.playSound(null, r.from.lerp(r.to, 0.5).x, home.y + 1, r.from.lerp(r.to, 0.5).z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.4f, 1.5f);
        for (ServerPlayer p : on) {
            Vec3 way = r.zone().way(), aside = new Vec3(-way.z, 0, way.x);
            int one = side(level, p, aside), other = side(level, p, aside.scale(-1));
            if (other > one) aside = aside.scale(-1);
            Vec3 to = p.position().add(aside.scale(1.4));
            p.teleportTo(to.x, p.getY(), to.z);
            boolean joined = joined(p), first = inked.add(p.getUUID());
            if (joined) {
                if (first && !p.isBlocking()) {
                    again();
                    hit(level, p, number("ink", 5), true);
                }
                if (!r.struck) doubt(p);
                if (p.isBlocking()) {
                    blocker = p.getUUID();
                    disarm(p, ticks("doubted", 200));
                }
            }
            Blows.push(p, aside, 0.5, 0.2);
        }
    }

    private int side(ServerLevel level, ServerPlayer p, Vec3 way) {
        BlockPos o = o(BlockPos.containing(p.position().add(way.scale(1.4))));
        return in(o.atY(0)) ? flood(level, o, 700).size() : -1;
    }

    private void lifts(ServerLevel level, Bar b) {
        var dust = new BlockParticleOption(ParticleTypes.BLOCK, BAR.defaultBlockState());
        for (BlockPos p : b.blocks.keySet()) if (level.getBlockState(p).is(BAR)) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            level.sendParticles(dust, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 2, 0.3, 0.3, 0.3, 0);
        }
    }

    /** Two blows take a block out of a bar. */
    boolean knocked(ServerLevel level, ServerPlayer p, BlockPos at) {
        if (home == null) return false;
        BlockPos o = o(at);
        if (!woken && o.getZ() == -IN - 1 && Math.abs(o.getX()) < 2 && (o.getY() == 1 || o.getY() == 2)) {
            if (++knocks % 2 == 1) level.playSound(null, at, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 1, 0.8f);
            else {
                join(p);
                begins(level);
            }
            return true;
        }
        for (Bar b : bars) {
            Integer had = b.blocks.get(at);
            if (had == null) continue;
            if (p.getAttackStrengthScale(0.5f) < 0.6f) return true;
            p.resetAttackStrengthTicker();
            if (had > 0) {
                b.blocks.remove(at);
                level.destroyBlock(at, false);
            } else {
                b.blocks.put(at, 1);
                level.levelEvent(2001, at, Block.getId(BAR.defaultBlockState()));
                level.destroyBlockProgress(-at.hashCode(), at, 5);
            }
            return true;
        }
        return false;
    }

    private int knocks;

    // ---- Doubting a thing ----

    /** What they're holding, or the next thing along if that's doubted already. */
    private void doubt(ServerPlayer p) {
        Map<Integer, Integer> of = doubted.computeIfAbsent(p.getUUID(), u -> new HashMap<>());
        int slot = p.getInventory().getSelectedSlot();
        for (int k = 0; k < 9 && of.getOrDefault(slot, 0) > clock; k++) slot = (slot + 1) % 9;
        int ticks = ticks("doubted", 200);
        of.put(slot, clock + ticks);
        var held = p.getInventory().getItem(slot);
        if (!held.isEmpty()) p.getCooldowns().addCooldown(held, ticks);
        p.stopUsingItem();
        p.level().playSound(null, p.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1.4f, 0.6f);
    }

    /** Whether what somebody's holding has been struck out. */
    public boolean doubts(Player p) {
        Map<Integer, Integer> of = doubted.get(p.getUUID());
        return of != null && of.getOrDefault(p.getInventory().getSelectedSlot(), 0) > clock;
    }

    private void doubts(ServerLevel level) {
        if (clock % 10 == 0) doubted.values().forEach(m -> m.values().removeIf(t -> t <= clock));
    }

    // ---- Doubting a room ----

    /** The floor that can be walked to from here with only its bars and the room's walls in the way. Blocks people put down don't count. */
    private Set<BlockPos> flood(ServerLevel level, BlockPos from, int most) {
        Set<BlockPos> seen = new HashSet<>();
        Set<BlockPos> shut = new HashSet<>();
        for (Bar b : bars) for (BlockPos p : b.blocks.keySet()) if (o(p).getY() == 0) shut.add(o(p));
        BlockPos start = from.atY(0);
        if (!in(start) || shut.contains(start)) return seen;
        ArrayDeque<BlockPos> next = new ArrayDeque<>(List.of(start));
        seen.add(start);
        while (!next.isEmpty() && seen.size() <= most) {
            BlockPos p = next.poll();
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos q = p.relative(d);
                if (in(q) && !shut.contains(q) && seen.add(q)) next.add(q);
            }
        }
        return seen;
    }

    private void settles(ServerLevel level) {
        if (doubtCd <= 0) for (ServerPlayer p : fighters(level)) {
            Set<BlockPos> c = flood(level, o(p.blockPosition()), CELL);
            if (c.isEmpty() || c.size() > CELL) continue;
            cell = c;
            doubtCd = ticks("doubt", 70) + ticks("doubt_rest", 400);
            double x0 = 99, x1 = -99, z0 = 99, z1 = -99;
            for (BlockPos q : c) {
                x0 = Math.min(x0, q.getX());
                x1 = Math.max(x1, q.getX());
                z0 = Math.min(z0, q.getZ());
                z1 = Math.max(z1, q.getZ());
            }
            // Astride it, and low.
            Vec3 mid = home.add((x0 + x1) / 2, 0, (z0 + z1) / 2), wide = x1 - x0 > z1 - z0 ? new Vec3(0, 0, 5.4) : new Vec3(5.4, 0, 0);
            feet(mid.add(wide), mid.subtract(wide), 16);
            for (Zone z : rows(c)) FightNet.mark(level, z, ticks("doubt", 70), 0x55555E);
            act(Act.DOUBTS);
            return;
        }
        set.clear();
        act(Act.WIPES);
        sound(SoundEvents.BRUSH_GENERIC, 1.6f, 0.7f);
    }

    /** A cell as lanes a block wide, so that what's marked is just what will be hit. */
    private List<Zone> rows(Set<BlockPos> of) {
        List<Zone> all = new ArrayList<>();
        for (BlockPos q : of) {
            if (of.contains(q.west())) continue;
            int n = 1;
            while (of.contains(q.east(n))) n++;
            all.add(Zone.lane(home.add(q.getX() - 0.5, 0, q.getZ()), -90, n, 1));
        }
        return all;
    }

    private void doubting(ServerLevel level) {
        int whole = ticks("doubt", 70);
        if (since % 12 == 0) sound(SoundEvents.BRUSH_GRAVEL, 1.6f, 0.6f + 0.6f * since / whole);
        boolean anyone = false;
        for (ServerPlayer p : level.players()) anyone |= Blows.fair(p) && cell.contains(o(p.blockPosition()).atY(0));
        if (since >= whole) {
            BlockPos h = BlockPos.containing(home);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && joined(p) && inside(p.position()) && cell.contains(o(p.blockPosition()).atY(0))) hit(level, p, number("black", 7), false);
            for (BlockPos q : cell) {
                level.sendParticles(ParticleTypes.SQUID_INK, h.getX() + q.getX() + 0.5, home.y + 0.3, h.getZ() + q.getZ() + 0.5, 4, 0.3, 0.5, 0.3, 0.02);
                for (int y = 0; y < HIGH; y++) if (placed.remove(h.offset(q).above(y))) level.setBlock(h.offset(q).above(y), Blocks.AIR.defaultBlockState(), 3);
            }
            sound(SoundEvents.WARDEN_SONIC_BOOM, 1.2f, 1.6f);
        } else if (anyone) return;
        cell = Set.of();
        set.clear();
        act(Act.WIPES);
    }

    // ---- When it's over ----

    private void clears(ServerLevel level) {
        for (Bar b : bars) lifts(level, b);
        bars.clear();
        set.clear();
        for (BlockPos p : placed) if (!level.getBlockState(p).isAir()) level.destroyBlock(p, true);
        placed.clear();
        doubted.clear();
        cell = Set.of();
    }

    @Override
    protected void alone(ServerLevel level) {
        clears(level);
        woken = false;
        knocks = 0;
        super.alone(level);
        arena().now(level, BlockPos.containing(home));
    }

    @Override
    protected boolean barred() {
        return woken && act() != Act.ENDS;
    }

    @Override
    protected int dying() {
        return 30;
    }

    @Override
    protected void gone(ServerLevel level) {
        super.gone(level);
        spills(level, "hod_hall", home.add(0, 0.6, 0), 2);
        // The door it hung over opens.
        BlockPos h = BlockPos.containing(home);
        for (int x = -1; x <= 1; x++) for (int y = 0; y < 4; y++) level.setBlock(h.offset(x, y, -IN - 1), Blocks.AIR.defaultBlockState(), 3);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel level && home != null) {
            for (Prop l : legs) if (l != null) l.discard();
            clears(level);
        }
        super.remove(reason);
    }

    static void register(IEventBus bus) {
        bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || e.getAction() != net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock.Action.START) return;
            for (Fight<?> f : new ArrayList<>(Arena.ABOUT)) if (f instanceof Obelus o && !o.isRemoved() && o.level() == p.level() && o.knocked(p.level(), p, e.getPos())) return;
        });
        // A thing that's struck out can't be used, or swung.
        bus.addListener((net.neoforged.neoforge.event.entity.player.AttackEntityEvent e) -> {
            if (struckOut(e.getEntity())) e.setCanceled(true);
        });
        bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e) -> {
            if (struckOut(e.getEntity())) e.setCanceled(true);
        });
    }

    private static boolean struckOut(Player p) {
        if (p.level().isClientSide()) return false;
        for (Fight<?> f : Arena.ABOUT) if (f instanceof Obelus o && !o.isRemoved() && o.level() == p.level() && o.doubts(p)) return true;
        return false;
    }

    // ---- For the tests and the film ----

    /** Where the bars stand, from the middle of the room, on the ground. */
    public Set<BlockPos> barred(ServerLevel level) {
        Set<BlockPos> all = new HashSet<>();
        for (Bar b : bars) for (BlockPos p : b.blocks.keySet()) all.add(o(p).atY(0));
        return all;
    }

    /** What's pencilled now. */
    public List<Set<BlockPos>> pencilled() {
        return set.stream().map(r -> r.blocks).toList();
    }

    /** How big the space is that somebody's in, or -1 if it isn't shut. */
    public int cell(Player p) {
        int n = flood((ServerLevel) level(), o(p.blockPosition()), CELL).size();
        return n > CELL ? -1 : n;
    }

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        ServerPlayer p = near(level);
        Shape s = null;
        for (Shape q : Shape.values()) if (q.name().equals(what)) s = q;
        if (s == null || p == null) {
            super.does(what);
            return;
        }
        clears(level);
        inked.clear();
        at = 0;
        Vec3 o = p.position().subtract(home);
        int x = (int) Math.round(o.x), z = (int) Math.round(o.z), sx = x < 0 ? -1 : 1, sz = z < 0 ? -1 : 1;
        switch (s) {
            case PEN -> pen(o);
            case CORNER -> set.add(line(s, sx * IN, sz * (IN - 6), sx * (IN - 6), sz * IN, 0));
            case OVERHEAD -> set.add(line(s, sx * IN, sz * (IN - 8), sx * (IN - 8), sz * IN, Math.clamp(o.y, 0, HIGH - 3)));
            default -> set.add(line(s, -IN, z, IN, z, 0));
        }
        for (int k = 0; k < set.size(); k++) {
            set.get(k).pencil = clock + 14 + k * ticks("each", 50);
            set.get(k).ink = set.get(k).pencil + ticks("echo", 160);
        }
        act(Act.PENCILS);
        goesTo(set.getFirst(), 12);
    }
}
