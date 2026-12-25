package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssMap.Kind;
import darktorch.abyss.DewLanternBlock;
import darktorch.abyss.Moon;
import darktorch.abyss.Slabs;
import darktorch.abyss.mob.Blows;
import darktorch.endgame.WingGauge;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import org.jspecify.annotations.Nullable;

/**
 * The Keeper of the Horn Gate, whom true dreams go past. It can't lie: whatever it's going to do stands in the hall first, in silver, and a
 * blow landed on that ghost is kept, and falls on the Keeper itself when it gets there.
 *
 * <p>It's met asleep, on a couch of a horn temple with a lit dew lantern near. The hall is put together over the temple while somebody
 * dreams of it, and taken away when the last of them wakes.
 */
public class Keeper extends Fight<Keeper.Act> {
    public enum Act { WAITS, REHEARSES, SHOWS, CROSSES, CLOSES, SWINGS, ALIGHTS, OPENS, WALKS, TUSKS, SHUTS, ENDS }

    /** What a ghost can be of. */
    public static final int CROSS = 0, CLOSE = 1, LEAF = 2, LIGHT = 3, GATE = 4;
    /** Added to it: not true; only an outline. The blocks it ran to get there are above these. */
    public static final int FALSE = 8, OUTLINE = 16;

    private static final int LONG = 16, WIDE = 12, KEPT = 3, APART = 20, HOLDS = 16, OPEN = 50;
    private static final Vec3 GATE_POST = new Vec3(12, 0, 0);

    // ---- The hall ----

    /** Put together when it's first wanted, since there are no blocks yet when this is registered. */
    private static final class Halls {
        static final Arena HALL = hall(), TUSKS = tusks(false), NONE = tusks(true);
    }

    private static BlockState beam(Object of, Direction.Axis along) {
        return ((net.minecraft.world.level.block.Block) of).defaultBlockState().setValue(RotatedPillarBlock.AXIS, along);
    }

    private static Arena hall() {
        Arena a = new Arena();
        for (int x = -LONG; x <= LONG; x++) for (int z = -WIDE; z <= WIDE; z++) {
            boolean line = Math.abs(z) == 9 && Math.abs(x) < 14 || Math.abs(x) == 13 && Math.abs(z) < 10;
            a.set(x, -1, z, line ? AbyssBlocks.VIOLET_BRICKS.get() : AbyssBlocks.WHITEWASH.get());
            a.set(x, -2, z, AbyssBlocks.VIOLET_BRICKS.get());
            boolean side = Math.abs(z) == WIDE, end = Math.abs(x) == LONG;
            for (int y = 0; y < 6; y++) if ((side || end) && !(x == LONG && Math.abs(z) < 5)) {
                // Between the pillars it's open to the sky from a little way up.
                boolean window = side && Math.floorMod(x, 4) != 0 && y > 1 && y < 5;
                a.set(x, y, z, window ? Blocks.AIR.defaultBlockState() : y == 5 ? AbyssBlocks.WHITEWASH.get().defaultBlockState() : AbyssBlocks.VIOLET_BRICKS.get().defaultBlockState());
            }
        }
        for (int x = -12; x <= 12; x += 4) for (int side = -1; side <= 1; side += 2) {
            for (int y = 0; y < 7; y++) a.set(x, y, side * (WIDE - 1), beam(AbyssBlocks.IVORY.get(), Direction.Axis.Y));
            a.set(x, 7, side * (WIDE - 1), find("vigil_lamp"));
        }
        // The gate: two horns, meeting in a point.
        for (int side = -1; side <= 1; side += 2) for (int k = 0; k <= 48; k++) {
            double t = k / 48.0, z = side * (4.6 + 0.9 * Math.sin(t * 2.6) - 5.2 * t * t * t), y = t * 11;
            for (int x = LONG - 1; x <= LONG; x++) {
                a.set(x, (int) y, (int) Math.round(z), beam(AbyssBlocks.HORN.get(), t > 0.86 ? Direction.Axis.Z : Direction.Axis.Y));
                if (t < 0.5) a.set(x, (int) y, (int) Math.round(z + side), beam(AbyssBlocks.HORN.get(), Direction.Axis.Y));
            }
        }
        return a;
    }

    private static BlockState find(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(darktorch.DarkTorchMod.id(id)).defaultBlockState();
    }

    /** Two tusks on the west wall that cross, and are open at the top. */
    private static Arena tusks(boolean gone) {
        Arena a = new Arena();
        for (int side = -1; side <= 1; side += 2) for (int k = 0; k <= 44; k++) {
            double t = k / 44.0, z = side * (4.8 + 0.8 * Math.sin(t * 2.4) - 10.4 * t * t), y = t * 10;
            for (int w = 0; w < (t < 0.45 ? 2 : 1); w++) a.set(1 - LONG, (int) y, (int) Math.round(z) + (z > 0 ? w : -w), gone ? Blocks.AIR.defaultBlockState() : beam(AbyssBlocks.IVORY.get(), Direction.Axis.Y));
        }
        return a;
    }

    @Override
    public Arena arena() {
        return Halls.HALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        if (home == null) return false;
        double x = p.getX() + 0.5 - home.x, y = p.getY() - home.y, z = p.getZ() + 0.5 - home.z;
        return Math.abs(x) < LONG + 1 && Math.abs(z) < WIDE + 1 && y > -3 && y < 14;
    }

    private boolean inside(Vec3 p) {
        Vec3 o = p.subtract(home);
        return Math.abs(o.x) < LONG + 0.6 && Math.abs(o.z) < WIDE + 1 && o.y > -2 && o.y < 22;
    }

    /** The nearest place to this it can stand in. */
    private Vec3 within(Vec3 p) {
        return new Vec3(Math.clamp(p.x, home.x - 13, home.x + 13), Math.clamp(p.y, home.y, home.y + 14), Math.clamp(p.z, home.z - 9.5, home.z + 9.5));
    }

    // ---- Itself ----

    /** One thing it's going to do. */
    private static final class Move {
        final int kind, lands;
        final Vec3 from, at;
        final float yaw;
        final @Nullable Zone zone;
        @Nullable Prop ghost;
        /** What everybody has left on it: how much, how many blows, when the last was, and how much that one counted. */
        final Map<UUID, float[]> kept = new HashMap<>();

        Move(int kind, Vec3 from, Vec3 at, float yaw, int lands, @Nullable Zone zone) {
            this.kind = kind;
            this.from = from;
            this.at = at;
            this.yaw = yaw;
            this.lands = lands;
            this.zone = zone;
        }
    }

    private final List<Move> chain = new ArrayList<>(), lies = new ArrayList<>();
    private final Map<UUID, Integer> hits = new HashMap<>(), claps = new HashMap<>(), lanterns = new HashMap<>();
    private int clock, landed = -100, alight, blocks, walkBlows, shutCd, leftAlone, trueStruck, rehearsed, gates = 2;
    private long was;
    private boolean honest;
    private @Nullable UUID ghostStriker, blocker;

    public Keeper(EntityType<? extends Keeper> type, Level level) {
        super(type, level, "horn_gate", Act.class, BossEvent.BossBarColor.WHITE);
        setNoGravity(true);
    }

    @Override
    protected String song() {
        return "horn_gate";
    }

    @Override
    protected int music() {
        return switch (act()) {
            case WAITS, REHEARSES -> started ? form() + 1 : MusicDirector.HOLD;
            case TUSKS, ENDS -> MusicDirector.SILENT;
            default -> form() + 1;
        };
    }

    private boolean started;

    @Override
    protected boolean barred() {
        return act() != Act.ENDS;
    }

    @Override
    protected float floor() {
        return form() == 0 ? 0.5f : 0.0005f;
    }

    @Override
    public void begins(ServerLevel level) {
        moveTo(home.add(GATE_POST), 90);
        act(Act.REHEARSES);
        rehearsed = 0;
    }

    private void moveTo(Vec3 at, float yaw) {
        Vec3 from = position();
        teleportTo(at.x, at.y, at.z);
        turn(yaw);
        double far = from.distanceTo(at);
        if (far < 1 || !(level() instanceof ServerLevel level)) return;
        // A brown streak, from where it was.
        var dust = new BlockParticleOption(ParticleTypes.BLOCK, AbyssBlocks.HORN.get().defaultBlockState());
        for (double d = 0; d < far; d += 0.4) {
            Vec3 p = from.lerp(at, d / far);
            level.sendParticles(dust, p.x, p.y + 1.8, p.z, 4, 0.3, 1.1, 0.3, 0);
        }
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        shutCd--;
        blocker = blocks < 3 ? null : blocker;
        dreams(level);
        if (isRemoved()) return;
        setDeltaMovement(Vec3.ZERO);
        lanterns(level);
        claps(level);
        if (act() != Act.ENDS && left() <= 0.001f) {
            clearGhosts();
            act(Act.ENDS);
        } else if (form() == 0 && left() <= 0.501f && act() != Act.TUSKS) {
            clearGhosts();
            act(Act.TUSKS);
        }
        switch (act()) {
            case WAITS -> {
                if (!fighters(level).isEmpty() && since > 10) decides(level);
            }
            case REHEARSES -> rehearses(level);
            case SHOWS, CROSSES, CLOSES, SWINGS, ALIGHTS -> chains(level);
            case OPENS -> {
                if (since >= OPEN) walks();
            }
            case WALKS -> {
                Vec3 to = home.add(GATE_POST), way = to.subtract(position());
                if (walkBlows >= 2 && way.length() > 1) moveTo(to, 90);
                else if (way.length() > 0.2) {
                    Vec3 step = way.scale(Math.min(1, 0.16 / way.length()));
                    setPos(position().add(step));
                }
                ServerPlayer p = target(level);
                if (p != null) face(p.position(), 8);
                if (since >= ticks("rest", 60)) decides(level);
            }
            case TUSKS -> tusksGrow(level);
            case SHUTS -> {
                if (since % 25 == 1) level.playSound(null, getX(), getY() + 3, getZ(), SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.HOSTILE, 1.2f, 0.5f);
                if (since < ticks("shuts", 120)) return;
                honest = true;
                walks();
            }
            case ENDS -> ends(level);
        }
    }

    private void walks() {
        walkBlows = 0;
        act(Act.WALKS);
    }

    private void tusksGrow(ServerLevel level) {
        if (since == 1) {
            started = true;
            moveTo(position().multiply(1, 0, 1).add(0, home.y, 0), 90);
            for (int k = 0; k < 3; k++) level.playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), SoundSource.HOSTILE, 3, new float[] {0.5f, 0.8f, 1.2f}[k]);
        }
        if (since == 30) level.playSound(null, home.x - 15, home.y, home.z, SoundEvents.BONE_BLOCK_BREAK, SoundSource.HOSTILE, 3, 0.4f);
        if (since >= 30 && since < 62) Halls.TUSKS.blocks().forEach((o, s) -> {
            if (o.getY() == (since - 30) / 3) level.setBlock(BlockPos.containing(home).offset(o), s, 2);
        });
        if (since < 80) return;
        form(1);
        walks();
    }

    // ---- What it will do ----

    /** Whoever struck a ghost last, or whoever's nearest the gate; and not somebody eating a way off. */
    private @Nullable ServerPlayer target(ServerLevel level) {
        ServerPlayer best = null;
        double least = Double.MAX_VALUE;
        for (ServerPlayer p : fighters(level)) {
            if (!inside(p.position()) || eats(p) && p.distanceTo(this) > 6) continue;
            double d = p.getUUID().equals(ghostStriker) ? 0 : p.position().distanceTo(home.add(LONG, 0, 0));
            if (d < least) {
                least = d;
                best = p;
            }
        }
        return best;
    }

    private void decides(ServerLevel level) {
        started = true;
        ServerPlayer p = target(level);
        if (p == null) {
            if (act() != Act.WAITS) act(Act.WAITS);
            return;
        }
        if (form() == 1 && leftAlone >= 2 && trueStruck >= 2 && shutCd <= 0) {
            // It holds the ivory shut itself.
            leftAlone = trueStruck = 0;
            shutCd = ticks("shuts_rest", 900);
            moveTo(home.add(-12.6, 0, 0), 90);
            act(Act.SHUTS);
            return;
        }
        if (blocks >= 3 && blocker != null && level.getPlayerByUUID(blocker) instanceof ServerPlayer b && fighters(level).contains(b)) {
            blocks = 0;
            lays(level, b, new int[] {LIGHT});
            return;
        }
        boolean gate = p.position().distanceTo(home.add(LONG, 0, 0)) < 10 && position().distanceTo(home.add(GATE_POST)) < 5;
        long[] tried = new long[1];
        for (int k = 0; k < 8; k++) {
            int[] kinds = gate && random.nextInt(3) > 0 ? new int[] {random.nextBoolean() ? CLOSE : LEAF} : picks(p);
            tried[0] = java.util.Arrays.hashCode(kinds);
            if (tried[0] == was && k < 7) continue;
            was = tried[0];
            lays(level, p, kinds);
            return;
        }
    }

    /** From one move to three, as it loses heart. Coming down is only ever the last. */
    private int[] picks(ServerPlayer p) {
        double left = left();
        int n = form() == 1 ? 2 + random.nextInt(2) : left > 0.85 ? 1 : left > 0.68 ? 1 + random.nextInt(2) : 2 + random.nextInt(2);
        int[] kinds = new int[n];
        for (int k = 0; k < n; k++) {
            boolean last = k == n - 1;
            double far = k == 0 ? p.distanceTo(this) : 10;
            if (last && (aloft(p) || alight >= 2 || random.nextFloat() < (n == 1 ? 0.45 : 0.7))) kinds[k] = LIGHT;
            else if (far < 6) kinds[k] = random.nextInt(4) == 0 ? LEAF : CLOSE;
            else kinds[k] = k > 0 && kinds[k - 1] == CROSS && random.nextInt(3) > 0 || random.nextInt(4) == 0 ? CLOSE : CROSS;
        }
        alight = kinds[n - 1] == LIGHT ? 0 : alight + 1;
        return kinds;
    }

    /** Stands its ghosts in the hall, end to end. */
    private void lays(ServerLevel level, ServerPlayer p, int[] kinds) {
        clearGhosts();
        hits.clear();
        clock = 0;
        Vec3 from = position(), goes = p.position();
        int first = kinds[0] == CLOSE || kinds[0] == LEAF ? ticks("closing", 40) : ticks("crossing", 50);
        for (int k = 0; k < kinds.length; k++) {
            Move m = move(kinds[k], from, goes, first + k * APART);
            // No two stand in one another: the later one looks for room near where they'd be by then.
            for (int n = 0; n < 24 && crowds(m); n++) {
                double a = random.nextDouble() * Math.PI * 2, r = 3 + n * 0.25;
                m = move(kinds[k] == CROSS ? CLOSE : kinds[k], from, goes.add(Math.cos(a) * r, 0, Math.sin(a) * r), first + k * APART);
            }
            ghost(level, m, k > 1);
            chain.add(m);
            from = m.at.multiply(1, 0, 1).add(0, home.y, 0);
        }
        if (form() == 1 && !honest) for (int k = 0; k < (fighters(level).size() > 2 ? 2 : 1); k++) {
            int after = first + kinds.length * APART;
            Vec3 at = easy(goes);
            Move m = new Move(GATE, at, at, Zone.yaw(goes.subtract(at)), after, null);
            // One in three is true.
            if (k == 0 && (gates = Math.floorMod(gates + 1, 3)) == turn) {
                ghost(level, m, false);
                chain.add(m);
            } else lies.add(m);
            if (gates == 2) turn = random.nextInt(3);
        }
        honest = false;
        act(Act.SHOWS);
    }

    private int turn = 1;

    private boolean crowds(Move m) {
        return chain.stream().anyMatch(o -> o.at.distanceTo(m.at) < 5);
    }

    @Override
    protected int colour() {
        return 0xC47A34;
    }

    private Move move(int kind, Vec3 from, Vec3 goes, int lands) {
        Vec3 way = goes.subtract(from).multiply(1, 0, 1);
        way = way.length() < 0.5 ? way() : way.normalize();
        if (kind == CROSS) {
            Vec3 to = from;
            for (double d = 0; d <= 20; d += 0.5) {
                Vec3 q = from.add(way.scale(d));
                if (within(q).distanceTo(q.multiply(1, 0, 1).add(0, within(q).y, 0)) > 0.01) break;
                to = q;
            }
            if (to.distanceTo(from) >= 7) return new Move(CROSS, from, to, Zone.yaw(way), lands, Zone.lane(from, to, 3).tall(1.5, 4.5));
            kind = CLOSE;
        }
        if (kind == LIGHT) {
            // On a flier, in the air; on somebody walking, on the floor.
            boolean air = goes.y > home.y + 2.5;
            Vec3 at = within(air ? goes : goes.multiply(1, 0, 1).add(0, home.y, 0));
            return new Move(LIGHT, from, at, Zone.yaw(way.scale(-1)), lands, Zone.disc(at, 2.5).tall(air ? 3 : 1.5, 4));
        }
        double off = Math.max(0, goes.subtract(from).horizontalDistance() - 2.6);
        Vec3 at = within(from.add(way.scale(Math.min(off, 18))));
        float yaw = Zone.yaw(way);
        return new Move(kind, from, at, yaw, lands, (kind == CLOSE ? Zone.fan(at, yaw, 5, 90) : Zone.disc(at, 4)).tall(1.5, 5));
    }

    /** Somewhere near that none of what's coming goes over. */
    private Vec3 easy(Vec3 near) {
        Vec3 best = within(near.multiply(1, 0, 1).add(4, home.y, 4));
        for (int k = 0; k < 20; k++) {
            double a = random.nextDouble() * Math.PI * 2, r = 5 + random.nextDouble() * 3;
            Vec3 at = within(new Vec3(near.x + Math.cos(a) * r, home.y, near.z + Math.sin(a) * r));
            if (at.subtract(near).horizontalDistance() < 4 || chain.stream().anyMatch(m -> m.zone != null && m.zone.holds(at, 2.5))) continue;
            return at;
        }
        return best;
    }

    private void ghost(ServerLevel level, Move m, boolean outline) {
        int ran = (int) Math.round(m.from.distanceTo(m.at));
        m.ghost = Prop.put(level, this, "ghost", m.at, m.yaw, 2.6, 4.4).state(m.kind | (outline ? OUTLINE : 0) | ran << 5);
        if (m.zone != null) mark(level, m.zone, m.lands);
        note(level, m);
    }

    private void note(ServerLevel level, Move m) {
        float pitch = switch (m.kind) { case LIGHT -> 0.5f; case CROSS -> 0.8f; case GATE -> 0.65f; default -> 1.3f; };
        level.playSound(null, m.at.x, m.at.y + 2, m.at.z, SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), SoundSource.HOSTILE, 2.5f, pitch);
    }

    private void chains(ServerLevel level) {
        clock++;
        // The false one comes a beat late, and with no sound.
        if (clock == 8) for (Move m : lies) m.ghost = Prop.put(level, this, "ghost", m.at, m.yaw, 2.6, 4.4).state(GATE | FALSE);
        for (Move m : chain) if (m.ghost != null && clock == m.lands) {
            arrives(level, m);
            // Only the next two are solid.
            int k = chain.indexOf(m) + 2;
            if (k < chain.size() && chain.get(k).ghost instanceof Prop g) g.state(g.state() & ~OUTLINE);
            if (act() == Act.TUSKS || act() == Act.ENDS || isRemoved()) return;
        }
        Move last = chain.isEmpty() ? null : chain.getLast();
        if (last != null && clock < last.lands + HOLDS) return;
        for (Move m : lies) if (m.ghost != null) {
            leftAlone++;
            vanish(level, m);
        }
        boolean opens = last != null && (last.kind == LIGHT || last.kind == GATE);
        clearGhosts();
        if (opens) {
            sound(SoundEvents.IRON_DOOR_OPEN, 2, 0.4f);
            // It comes down to the floor to stand there.
            moveTo(position().multiply(1, 0, 1).add(0, home.y, 0), getYRot());
            act(Act.OPENS);
        } else walks();
    }

    private void vanish(ServerLevel level, Move m) {
        if (m.ghost == null) return;
        level.sendParticles(ParticleTypes.WHITE_ASH, m.at.x, m.at.y + 2, m.at.z, 40, 0.6, 1.5, 0.6, 0);
        m.ghost.discard();
        m.ghost = null;
    }

    /** The Keeper itself, in the place and the pose it said. */
    private void arrives(ServerLevel level, Move m) {
        moveTo(m.at, m.yaw);
        landed = clock;
        act(switch (m.kind) { case CROSS -> Act.CROSSES; case CLOSE -> Act.CLOSES; case LEAF -> Act.SWINGS; default -> Act.ALIGHTS; });
        level.playSound(null, m.at.x, m.at.y + 2, m.at.z, m.kind == CLOSE ? SoundEvents.IRON_DOOR_CLOSE : SoundEvents.CROSSBOW_SHOOT, SoundSource.HOSTILE, 2.2f, 0.55f);
        if (m.kind == LIGHT) Blows.ripple(level, m.at, 3, 6);
        int real = 0;
        for (Move o : chain) if (o.kind != GATE) real++;
        boolean alone = real == 1;
        if (m.zone != null) for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || !m.zone.holds(p) || hits.getOrDefault(p.getUUID(), 0) >= 2) continue;
            double hearts = switch (m.kind) { case CROSS -> alone ? number("cross", 4) : 2; case LIGHT -> alone ? number("alight", 6) : 4; default -> alone ? number("close", 3) : 2; };
            if (m.kind == LIGHT) disarm(p, 100);
            if (!hit(level, p, hearts, m.kind != LIGHT)) continue;
            int n = hits.merge(p.getUUID(), 1, Integer::sum);
            Vec3 out = m.kind == CROSS ? aside(m, p) : p.position().subtract(m.at);
            Blows.push(p, out, n >= 2 ? 1.5 : m.kind == CROSS ? 1 : 0.6, m.kind == LIGHT && !p.onGround() ? -0.6 : 0.35);
        }
        if (m.ghost != null) m.ghost.discard();
        m.ghost = null;
        // What was left for it.
        m.kept.forEach((who, k) -> {
            if (!(level.getPlayerByUUID(who) instanceof ServerPlayer p) || isRemoved()) return;
            damageCooldownTime = 0;
            hurtServer(level, damageSources().playerAttack(p), k[0]);
            level.sendParticles(ParticleTypes.CRIT, m.at.x, m.at.y + 2.4, m.at.z, 14 * (int) k[1], 0.6, 1, 0.6, 0.3);
            level.playSound(null, m.at.x, m.at.y + 2, m.at.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.6f, 0.7f);
        });
    }

    private static Vec3 aside(Move m, Player p) {
        Vec3 way = m.zone.way(), off = p.position().subtract(m.from).multiply(1, 0, 1);
        off = off.subtract(way.scale(off.dot(way)));
        return off.length() < 0.05 ? new Vec3(-way.z, 0, way.x) : off;
    }

    @Override
    protected void blocked(ServerLevel level, ServerPlayer p) {
        blocks = p.getUUID().equals(blocker) || blocker == null ? blocks + 1 : 1;
        blocker = p.getUUID();
    }

    // ---- Blows that are kept ----

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (!(source.getEntity() instanceof ServerPlayer p) || damage <= 0 || !Blows.fair(p)) return false;
        join(p);
        for (Move m : lies) if (m.ghost == what) {
            claps.put(p.getUUID(), clock);
            leftAlone = trueStruck = 0;
            for (Move o : chain) o.kept.remove(p.getUUID());
            level.playSound(null, m.at.x, m.at.y + 2, m.at.z, SoundEvents.BONE_BLOCK_BREAK, SoundSource.HOSTILE, 2, 0.6f);
            vanish(level, m);
            return true;
        }
        for (Move m : chain) if (m.ghost == what) {
            float[] k = m.kept.computeIfAbsent(p.getUUID(), u -> new float[4]);
            boolean volley = k[1] > 0 && k[2] == tickCount;
            if (!volley && k[1] >= (m.kind == GATE ? 2 * KEPT : KEPT)) return false;
            if (k[1] == 0) trueStruck++;
            // A volley is one blow, and no blow is kept above so much.
            float before = volley ? k[3] : 0, now = Math.min((float) number("kept", 40), before + damage);
            k[0] += now - before;
            k[3] = now;
            if (!volley) k[1]++;
            k[2] = tickCount;
            ghostStriker = p.getUUID();
            level.sendParticles(ParticleTypes.END_ROD, what.getX(), what.getY() + 1.4 + k[1] * 0.5, what.getZ(), 5, 0.4, 0.2, 0.4, 0.02);
            level.playSound(null, what.getX(), what.getY() + 2, what.getZ(), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 1.4f, 0.8f + 0.2f * k[1]);
            return true;
        }
        return false;
    }

    /** The tusks shut on whoever believed them, though never in the same breath as another blow. */
    private void claps(ServerLevel level) {
        for (Iterator<Map.Entry<UUID, Integer>> it = claps.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            boolean near = chain.stream().anyMatch(m -> m.zone != null && Math.abs(m.lands - clock) < 16);
            if (near && !chain.isEmpty()) continue;
            it.remove();
            if (!(level.getPlayerByUUID(e.getKey()) instanceof ServerPlayer p) || !Blows.fair(p) || hits.getOrDefault(e.getKey(), 0) >= 2) continue;
            level.playSound(null, p.blockPosition(), SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE, 1.5f, 0.6f);
            again();
            if (hit(level, p, number("believed", 3), false)) hits.merge(p.getUUID(), 1, Integer::sum);
        }
    }

    /** A dew lantern burning in somebody's hand shows a lie for what it is. */
    private void lanterns(ServerLevel level) {
        if (form() == 0 || lies.isEmpty()) return;
        for (ServerPlayer p : fighters(level)) {
            if (!p.isHolding(AbyssBlocks.DEW_LANTERN.get().asItem())) continue;
            Move m = lies.stream().filter(l -> l.ghost != null && l.at.distanceTo(p.position()) < 5).findFirst().orElse(null);
            if (m == null) continue;
            if (lanterns.getOrDefault(p.getUUID(), 0) < tickCount) {
                // A bottle to the minute.
                var dew = new net.minecraft.world.item.ItemStack(AbyssBlocks.MOONDEW.get());
                int at = p.getInventory().findSlotMatchingItem(dew);
                if (at < 0) continue;
                p.getInventory().getItem(at).shrink(1);
                lanterns.put(p.getUUID(), tickCount + DewLanternBlock.BURNS);
                level.playSound(null, p.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1, 1.2f);
            }
            level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 10, 0.4, 0.4, 0.4, 0.05);
            leftAlone++;
            vanish(level, m);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (act() == Act.ENDS && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        boolean took = super.hurtServer(level, source, amount);
        if (took && act() == Act.WALKS) walkBlows++;
        if (took && act() == Act.REHEARSES) {
            clearGhosts();
            walks();
        }
        return took;
    }

    /** Each thing it does, slowly, once, and at nobody. */
    private void rehearses(ServerLevel level) {
        int each = 70, t = since % each;
        Vec3 middle = home.add(4, 0, 0);
        if (t == 1) {
            if (rehearsed == 3) {
                walks();
                return;
            }
            int kind = new int[] {CROSS, CLOSE, LIGHT}[rehearsed];
            Move m = kind == CROSS ? new Move(CROSS, home.add(10, 0, -6), home.add(-6, 0, -6), 90, 0, null) : new Move(kind, middle, middle.add(0, 0, kind == CLOSE ? 6 : -1), 90, 0, null);
            ghost(level, m, false);
            chain.add(m);
        }
        if (t == 50 && !chain.isEmpty()) {
            Move m = chain.getFirst();
            moveTo(m.at, m.yaw);
            m.ghost.discard();
            m.ghost = null;
            chain.clear();
            rehearsed++;
            sound(SoundEvents.CROSSBOW_SHOOT, 2, 0.5f);
        }
    }

    // ---- The end of it ----

    private void ends(ServerLevel level) {
        Vec3 to = home.add(13.5, 0, 0), way = to.subtract(position());
        if (since < 70 && way.length() > 0.2) {
            face(to, 12);
            setPos(position().add(way.scale(Math.min(1, 0.3 / way.length()))));
            return;
        }
        if (since < 70) since = 70;
        turn(90, 12);
        if (since == 90) {
            Halls.NONE.now(level, BlockPos.containing(home));
            level.playSound(null, home.x - 15, home.y, home.z, SoundEvents.BONE_BLOCK_BREAK, SoundSource.HOSTILE, 3, 0.4f);
            beaten(level);
            for (ServerPlayer p : fighters(level)) p.sendOverlayMessage(Component.translatable("message.darktorch.horn_gate.end"));
        }
        if (since < 1300) return;
        for (Sleeper s : List.copyOf(asleep)) wakes(level, s);
        closes(level);
        discard();
    }

    @Override
    protected void alone(ServerLevel level) {
        clearGhosts();
        if (dreamt) {
            closes(level);
            discard();
            return;
        }
        Halls.NONE.now(level, BlockPos.containing(home));
        started = honest = false;
        super.alone(level);
    }

    private void clearGhosts() {
        for (Move m : chain) if (m.ghost != null) m.ghost.discard();
        for (Move m : lies) if (m.ghost != null) m.ghost.discard();
        chain.clear();
        lies.clear();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel) clearGhosts();
        super.remove(reason);
    }

    // ---- Falling asleep, and waking up ----

    /** Somebody dreaming, and where they're lying. */
    private static final class Sleeper {
        final UUID who;
        final BlockPos cot;
        int enters = FALLS;
        float wings = 1;
        @Nullable Entity body;

        Sleeper(UUID who, BlockPos cot) {
            this.who = who;
            this.cot = cot;
        }
    }

    private static final int FALLS = 60, LATE = 600;
    private static final Map<String, Keeper> DREAMS = new HashMap<>();
    private final List<Sleeper> asleep = new ArrayList<>();
    private boolean dreamt;
    private int dreaming;

    /** Whether lying down there, by a lit dew lantern, takes somebody to the Keeper. */
    public static boolean dream(ServerPlayer p, BlockPos cot) {
        ServerLevel level = p.level();
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL || AbyssLight.map(level) == null) return false;
        boolean lit = false;
        for (BlockPos q : BlockPos.betweenClosed(cot.offset(-3, -1, -3), cot.offset(3, 2, 3))) lit |= level.getBlockState(q).is(AbyssBlocks.DEW_LANTERN.get()) && level.getBlockState(q).getValue(DewLanternBlock.LIT);
        if (!lit) return false;
        double x = Slabs.virtualX(cot.getX()) + 0.5, z = Slabs.virtualZ(cot.getZ()) + 0.5;
        for (AbyssMap.Island i : AbyssLight.map(level).islands(AbyssMap.YESOD, x - 24, z - 24, x + 24, z + 24, cot.getY() - 24, cot.getY() + 24))
            if (i.kind() == Kind.DREAMING && Math.hypot(i.x() - x, i.z() - z) < AbyssMap.flat(i) + 4) return dream(level, p, cot, "horn_gate/" + Long.toHexString(i.hash()));
        return false;
    }

    /** The same, for a temple of that name. */
    public static boolean dream(ServerLevel level, ServerPlayer p, BlockPos cot, String temple) {
        if (Lairs.Ledger.of(level).away(temple)) return false;
        Keeper k = DREAMS.get(temple);
        if (k == null || k.isRemoved() || k.level() != level) {
            BlockPos at = null;
            for (int up = 24; up <= 40 && at == null; up += 4) if (free(level, cot.above(up))) at = cot.above(up);
            if (at == null) return false;
            Halls.HALL.now(level, at);
            k = Fights.place(level, FightMobs.HORN_GATE.get(), Vec3.atBottomCenterOf(at), 90);
            if (k == null) return false;
            k.lair(temple);
            k.dreamt = true;
            DREAMS.put(temple, k);
            // It keeps its wounds for one round of the Moon.
            long w = k.recall(level, "wounds");
            if (w != 0 && level.getGameTime() - (w >> 10) < 8L * Moon.PHASE) {
                k.setHealth(k.getMaxHealth() * Math.max(0.01f, (w & 1023) / 1000f));
                if ((w & 1023) <= 500) {
                    k.form(1);
                    Halls.TUSKS.now(level, at);
                }
            }
        } else if (k.dreaming > LATE || k.asleep.stream().anyMatch(s -> s.who.equals(p.getUUID()))) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.horn_gate.shut"));
            return true;
        }
        k.asleep.add(new Sleeper(p.getUUID(), cot.immutable()));
        p.teleportTo(cot.getX() + 0.5, cot.getY() + 0.55, cot.getZ() + 0.5);
        p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, FALLS, 6, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, FALLS + 20, 0, false, false));
        level.playSound(null, cot, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1, 0.5f);
        return true;
    }

    private static boolean free(ServerLevel level, BlockPos at) {
        for (BlockPos o : Halls.HALL.blocks().keySet()) if (!level.getBlockState(at.offset(o)).isAir()) return false;
        return true;
    }

    /** What keeps the hall from being put over that cot. */
    public static String why(ServerLevel level, BlockPos cot, String temple) {
        if (Lairs.Ledger.of(level).away(temple)) return "it's away";
        StringBuilder all = new StringBuilder();
        for (int up = 24; up <= 40; up += 4) for (BlockPos o : Halls.HALL.blocks().keySet()) if (!level.getBlockState(cot.above(up).offset(o)).isAir()) {
            all.append(up).append(": ").append(level.getBlockState(cot.above(up).offset(o)).getBlock()).append(" at ").append(o.toShortString()).append("; ");
            break;
        }
        return all.toString();
    }

    private void dreams(ServerLevel level) {
        if (!dreamt) return;
        dreaming++;
        for (Sleeper s : List.copyOf(asleep)) {
            ServerPlayer p = level.getPlayerByUUID(s.who) instanceof ServerPlayer q ? q : null;
            if (p == null || p.isDeadOrDying()) {
                // Gone, or dead: whichever, nobody's asleep there now.
                if (s.body != null) s.body.discard();
                asleep.remove(s);
                continue;
            }
            if (s.enters > 0) {
                if (p.position().distanceTo(Vec3.atCenterOf(s.cot)) > 2.5) asleep.remove(s);
                else if (--s.enters == 0) enters(level, s, p);
                continue;
            }
            // Wings don't fill on a floor that isn't there.
            if (tickCount % 10 == 0) {
                if (WingGauge.left(p) > s.wings) WingGauge.set(p, s.wings);
                s.wings = WingGauge.left(p);
            }
            if (!inside(p.position())) wakes(level, s);
        }
        if (asleep.isEmpty()) {
            if (act() != Act.ENDS) remember(level, "wounds", level.getGameTime() << 10 | (long) (left() * 1000));
            closes(level);
            discard();
        }
    }

    private void enters(ServerLevel level, Sleeper s, ServerPlayer p) {
        Mannequin body = net.minecraft.world.entity.EntityTypes.MANNEQUIN.create(level, EntitySpawnReason.TRIGGERED);
        if (body != null) {
            body.setComponent(DataComponents.PROFILE, ResolvableProfile.createResolved(p.getGameProfile()));
            body.snapTo(s.cot.getX() + 0.5, s.cot.getY() + 0.6, s.cot.getZ() + 0.5, 0, 0);
            body.setPose(Pose.SLEEPING);
            body.setNoGravity(true);
            body.setPermanentlyInvulnerable(true);
            body.addTag("darktorch_asleep");
            level.addFreshEntity(body);
            s.body = body;
        }
        s.wings = WingGauge.left(p);
        double side = asleep.indexOf(s) % 5 - 2;
        p.teleportTo(level, home.x - 8, home.y, home.z + side * 2, java.util.Set.of(), -90, 0, true);
        p.resetFallDistance();
        join(p);
        if (act() == Act.WAITS && !started) {
            begins(level);
            if (form() == 1) walks();
        }
    }

    private void wakes(ServerLevel level, Sleeper s) {
        asleep.remove(s);
        if (s.body != null) s.body.discard();
        if (!(level.getPlayerByUUID(s.who) instanceof ServerPlayer p)) return;
        leave(p);
        p.stopFallFlying();
        p.teleportTo(s.cot.getX() + 0.5, s.cot.getY() + 0.6, s.cot.getZ() + 0.5);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20, 0, false, false));
        level.playSound(null, s.cot, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1, 0.9f);
    }

    /** Nobody's dreaming of it, so it isn't there. */
    private void closes(ServerLevel level) {
        BlockPos at = BlockPos.containing(home);
        for (Arena a : List.of(Halls.TUSKS, Halls.HALL)) for (BlockPos o : a.blocks().keySet()) if (!level.getBlockState(at.offset(o)).isAir()) level.setBlock(at.offset(o), Blocks.AIR.defaultBlockState(), 2 | 16);
        DREAMS.values().remove(this);
    }

    /** Whose dream somebody is in, and where they lie. */
    private static @Nullable Sleeper sleeper(Entity e) {
        for (Keeper k : DREAMS.values()) for (Sleeper s : k.asleep) if (s.who.equals(e.getUUID()) && s.enters <= 0) return s;
        return null;
    }

    static void register(IEventBus bus) {
        // What somebody drops in a dream lies by the couch.
        bus.addListener((net.neoforged.neoforge.event.entity.living.LivingDropsEvent e) -> {
            Sleeper s = e.getEntity() instanceof ServerPlayer ? sleeper(e.getEntity()) : null;
            if (s != null) for (var item : e.getDrops()) {
                item.setPos(Vec3.atCenterOf(s.cot).add(0, 0.6, 0));
                item.setDeltaMovement(Vec3.ZERO);
            }
        });
        bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) -> {
            for (Keeper k : List.copyOf(DREAMS.values())) for (Sleeper s : List.copyOf(k.asleep)) if (s.who.equals(e.getEntity().getUUID()) && s.enters <= 0) {
                e.getEntity().snapTo(s.cot.getX() + 0.5, s.cot.getY() + 0.6, s.cot.getZ() + 0.5);
                e.getEntity().resetFallDistance();
                if (s.body != null) s.body.discard();
                k.asleep.remove(s);
            }
        });
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) -> {
            for (Keeper k : List.copyOf(DREAMS.values())) if (k.level() instanceof ServerLevel level) {
                for (Sleeper s : List.copyOf(k.asleep)) k.wakes(level, s);
                k.closes(level);
                k.discard();
            }
            DREAMS.clear();
        });
    }

    // ---- For the tests and the film ----

    /** The ghosts standing now, the true ones and then the false. */
    public List<Prop> ghosts() {
        List<Prop> all = new ArrayList<>();
        for (Move m : chain) if (m.ghost != null) all.add(m.ghost);
        for (Move m : lies) if (m.ghost != null) all.add(m.ghost);
        return all;
    }

    /** How many blows somebody has taken from what it's doing now. */
    public int hits(Player p) {
        return hits.getOrDefault(p.getUUID(), 0);
    }

    /** Straight to its second form. */
    public void turns(ServerLevel level) {
        setHealth(getMaxHealth() * 0.5f);
        form(1);
        Halls.TUSKS.now(level, BlockPos.containing(home));
        walks();
    }

    public boolean dreaming(Player p) {
        return asleep.stream().anyMatch(s -> s.who.equals(p.getUUID()) && s.enters <= 0);
    }

    public static @Nullable Keeper of(String temple) {
        return DREAMS.get(temple);
    }

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        ServerPlayer p = target(level);
        int[] kinds = switch (what) {
            case "CROSS" -> new int[] {CROSS};
            case "CLOSE" -> new int[] {CLOSE};
            case "LEAF" -> new int[] {LEAF};
            case "LIGHT" -> new int[] {LIGHT};
            case "CHAIN" -> new int[] {CROSS, CLOSE, LIGHT};
            default -> null;
        };
        if (kinds == null) super.does(what);
        else if (p != null) lays(level, p, kinds);
    }
}
