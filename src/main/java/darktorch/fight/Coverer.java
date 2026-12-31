package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.BinahMobs;
import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Coverer (binah-fights.md section 3). It's under one of twelve palls, and somebody kneels facing every one that has anything else under it.
 * Each time it's caught it has something more covered up: what's in your hand, then your hearts, and then what told you where it was.
 */
public class Coverer extends Fight<Coverer.Act> {
    public enum Act { LIES, SHIFTS, STUNS, BACKS, CASTS, SMOTHERS, SPLITS, FOLDS, WORKS, ENDS, GOES }

    /** What's under a pall. */
    enum What { ZOMBIE, SHROUD, CHEST, LAMP, EMPTY, IT }

    public static final int MOUNDS = 12, MOURNED = 8, STUN = 40, CAST = 20, FLIES = 7, SMOTHER = 20, SPLIT = 20, FOLD = 28, WORK = 100, GO = 60, PULL = 20, SINK = 7, SLIDE = 10;
    public static final double WIDE = 11;
    /** What a mound is doing. */
    static final int BREATHES = 1, SUNK = 2, JERKS = 4, WORN = 8, RISES = 16;

    private static final class Mound {
        final What what;
        Vec3 seat;
        @Nullable Prop shown, mourner;
        int busy;

        Mound(What what, Vec3 seat) {
            this.what = what;
            this.seat = seat;
        }
    }

    private static final class Drape {
        Prop shown;
        int until;
    }

    private final List<Mound> mounds = new ArrayList<>(), three = new ArrayList<>();
    private final Prop[] mourners = new Prop[MOURNED];
    private final List<Prop> seams = new ArrayList<>();
    private final Map<UUID, Drape> drapes = new HashMap<>(), worn = new HashMap<>();
    private final Map<UUID, Integer> near = new HashMap<>(), torn = new HashMap<>();
    private final List<Entity> let = new ArrayList<>();
    private final List<BlockPos> lamps = new ArrayList<>();
    private @Nullable Mound it, a, b;
    private @Nullable Prop hem;
    private int swaps, hidden, caught, casts, castRest, seen;
    private boolean started, landed;
    private Vec3 aim = Vec3.ZERO;

    public Coverer(EntityType<? extends Coverer> type, Level level) {
        super(type, level, "coverer", Act.class, BossEvent.BossBarColor.WHITE);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected String song() {
        return "coverer";
    }

    @Override
    protected int music() {
        return covered() || act() == Act.ENDS || act() == Act.GOES ? MusicDirector.SILENT : 1 + form();
    }

    @Override
    protected int colour() {
        return 0x8A88A8;
    }

    /** Whether it's under a pall just now. */
    public boolean covered() {
        return act() == Act.LIES || act() == Act.SHIFTS || act() == Act.SPLITS && since >= SPLIT;
    }

    // ---- The field ----

    private static final class Field {
        static final Arena ALL = field();
    }

    private static Arena field() {
        Arena f = new Arena();
        for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) {
            double r = Math.hypot(x, z);
            if (r > 13.4) continue;
            int h = Math.floorMod(x * 734287 + z * 912271 + x * z * 31, 100);
            f.set(x, -1, z, r > 12.4 ? (h < 50 ? of("nightstone") : Blocks.CALCITE) : h < 3 ? Blocks.BONE_BLOCK : h < 24 ? Blocks.DIORITE : Blocks.CALCITE);
            f.set(x, -2, z, of("nightstone"));
            for (int y = 0; y <= 6; y++) if (r < 12.4 + y * 0.2) f.set(x, y, z, Blocks.AIR);
        }
        return f;
    }

    private static Block of(String name) {
        return BuiltInRegistries.BLOCK.getValue(darktorch.DarkTorchMod.id(name));
    }

    @Override
    public Arena arena() {
        return Field.ALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        Vec3 off = Vec3.atBottomCenterOf(p).subtract(home);
        return off.horizontalDistance() < 13.5 && off.y > -2.6 && off.y < 6;
    }

    /** Four in the middle and eight round them, no two nearer than four blocks. */
    static Vec3 seat(int k) {
        double g = Math.toRadians(k < 4 ? k * 90 + 45 : (k - 4) * 45 + 22.5), r = k < 4 ? 3.6 : 8.2;
        return new Vec3(Math.cos(g) * r, 0, Math.sin(g) * r);
    }

    /** All of it covered over again, as if nobody had ever touched it. If it came from somewhere, it leaves a seam from there. */
    private void lay(ServerLevel level, @Nullable Vec3 came) {
        clear(level);
        List<Integer> seats = new ArrayList<>();
        for (int k = 0; k < MOUNDS; k++) seats.add(k);
        Collections.shuffle(seats, new java.util.Random(random.nextLong()));
        // Never where it was just seen going down.
        if (came != null) for (int k = 0; k < MOUNDS && home.add(seat(seats.getLast())).distanceTo(came) < 5; k++) Collections.rotate(seats, 1);
        What[] under = {What.ZOMBIE, What.ZOMBIE, What.ZOMBIE, What.ZOMBIE, What.SHROUD, What.CHEST, What.CHEST, What.LAMP, What.EMPTY, What.EMPTY, What.EMPTY, What.IT};
        for (int k = 0; k < MOUNDS; k++) {
            Mound m = new Mound(under[k], home.add(seat(seats.get(k))));
            raise(level, m);
            mounds.add(m);
        }
        it = mounds.getLast();
        // Whoever kneels, kneels on the side her own is on.
        List<Mound> mourned = new ArrayList<>(mounds.subList(0, MOURNED));
        mourned.sort(Comparator.comparingDouble(m -> round(m.seat)));
        for (int k = 0; k < MOURNED; k++) {
            double g = Math.toRadians(k * 45 - 180 + 22.5);
            Vec3 at = home.add(Math.cos(g) * 11.6, 0, Math.sin(g) * 11.6);
            if (mourners[k] == null || mourners[k].isRemoved()) mourners[k] = Prop.put(level, this, "mourner", at, Zone.yaw(home.subtract(at)), 0.7, 1.2);
            mourned.get(k).mourner = mourners[k];
            mourners[k].ties(mourned.get(k).shown);
            mourners[k].state(form() >= 2 ? 1 : 0);
        }
        if (came != null) seam(level, came, it.seat);
        setPos(it.seat);
    }

    private double round(Vec3 seat) {
        return Math.atan2(seat.z - home.z, seat.x - home.x);
    }

    private void raise(ServerLevel level, Mound m) {
        m.shown = Prop.put(level, this, "mound", m.seat, random.nextInt(360), 2.2, 1.7).state(RISES);
        m.busy = tickCount + 12;
        if (m.mourner != null) m.mourner.ties(m.shown);
    }

    private void clear(ServerLevel level) {
        for (Mound m : mounds) if (m.shown != null) m.shown.discard();
        mounds.clear();
        clearThree();
        for (Entity e : let) e.discard();
        let.clear();
        for (BlockPos p : lamps) if (level.getBlockState(p).is(AbyssBlocks.VIGIL_LAMP.get())) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        lamps.clear();
        it = null;
    }

    private void clearThree() {
        for (Mound m : three) if (m.shown != null) m.shown.discard();
        three.clear();
    }

    private void seam(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 way = to.subtract(from).multiply(1, 0, 1);
        Prop s = Prop.put(level, this, "seam", from.add(way.scale(0.5)).add(0, 0.01, 0), Zone.yaw(way), 0.05, 0.05).state((int) (way.length() * 10));
        s.until = tickCount + ticks("seam", 100);
        seams.add(s);
        var dust = new BlockParticleOption(ParticleTypes.BLOCK, of("nightstone").defaultBlockState());
        for (double t = 0; t < way.length(); t += 0.7) {
            Vec3 at = from.add(way.normalize().scale(t));
            level.sendParticles(dust, at.x, at.y + 0.1, at.z, 3, 0.2, 0.05, 0.2, 0);
        }
        level.playSound(null, to.x, to.y, to.z, SoundEvents.BRUSH_SAND, SoundSource.HOSTILE, 1.4f, 0.5f);
    }

    // ---- Each tick ----

    @Override
    public void begins(ServerLevel level) {
        starts();
    }

    private void starts() {
        if (started) return;
        started = true;
        if (act() == Act.LIES) shuffles();
    }

    private void shuffles() {
        swaps = new int[] {3, 5, 7}[form()];
        a = b = null;
        act(Act.SHIFTS);
    }

    @Override
    protected void alone(ServerLevel level) {
        super.alone(level);
        started = landed = false;
        hidden = caught = casts = 0;
        for (Drape d : drapes.values()) d.shown.discard();
        for (Drape d : worn.values()) d.shown.discard();
        drapes.clear();
        worn.clear();
        for (Prop s : seams) s.discard();
        seams.clear();
        if (hem != null) hem.discard();
        hem = null;
        lay(level, null);
    }

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        if (mounds.isEmpty()) lay(level, null);
        seams.removeIf(s -> {
            if (tickCount < s.until) return false;
            s.discard();
            return true;
        });
        drapes(level);
        for (List<Mound> all : List.of(mounds, three)) for (Mound m : all) if (m.shown != null) {
            int is = m.shown.state();
            if (tickCount >= m.busy) is &= ~(RISES | JERKS);
            is = m.what == What.IT && covered() && breathes(level, m) ? is | BREATHES : is & ~BREATHES;
            if (m.shown.state() != is) m.shown.state(is);
        }
        if (covered() && form() < 2 && tickCount % 70 == 0) level.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_BREATH, SoundSource.HOSTILE, 0.4f, 0.4f);
        castRest--;
        if (covered() && act() != Act.SPLITS && started) hidden++;
        ServerPlayer foe = foe(level);
        switch (act()) {
            case LIES -> {
                if (!started) return;
                if (hidden > ticks("works", 600) && works()) return;
                if (since > ticks("shuffles", 400)) shuffles();
            }
            case SHIFTS -> shifts(level);
            case STUNS -> {
                if (since >= STUN) act(Act.BACKS);
            }
            case BACKS -> backs(level, foe);
            case CASTS -> casts(level, foe);
            case SMOTHERS -> smothers(level);
            case SPLITS -> splits(level);
            case FOLDS -> {
                if (since == 2) sound(SoundEvents.WOOL_BREAK, 1.6f, 0.5f);
                if (since < FOLD) return;
                lay(level, position());
                caught = 0;
                shuffles();
            }
            case WORKS -> working(level);
            case ENDS -> {
                if (hem == null || hem.isRemoved()) hem = Prop.put(level, this, "hem", position(), 0, 2.4, 3.2);
            }
            case GOES -> goes(level);
        }
        if (caughtNow() && ++caught > ticks("caught", 900)) act(Act.FOLDS);
        if (!caughtNow() || left() > floor() + 0.002f) return;
        if (form() < 2) {
            form(form() + 1);
            act(Act.FOLDS);
        } else act(Act.ENDS);
    }

    private boolean caughtNow() {
        return act() == Act.STUNS || act() == Act.BACKS || act() == Act.CASTS || act() == Act.SMOTHERS;
    }

    /** At first always, then only while nobody's near, and at last it's muffled. */
    private boolean breathes(ServerLevel level, Mound m) {
        if (act() == Act.SPLITS) return form() < 2;
        if (form() == 0) return true;
        if (form() > 1) return false;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.position().distanceTo(m.shown.position()) < 4) return false;
        return true;
    }

    // ---- The shuffle ----

    /** Two at a time go down and come up in each other's places. The first to go is always its own. */
    private void shifts(ServerLevel level) {
        int all = ticks("swap", 24), k = since / all, t = since % all;
        if (k >= swaps) {
            act(Act.LIES);
            return;
        }
        if (t == 0) {
            List<Mound> up = new ArrayList<>(mounds.stream().filter(m -> m.shown != null).toList());
            if (up.size() < 2) {
                act(Act.LIES);
                return;
            }
            a = k == 0 && it.shown != null ? it : up.get(random.nextInt(up.size()));
            up.remove(a);
            b = up.get(random.nextInt(up.size()));
            for (Mound m : List.of(a, b)) {
                m.shown.state(m.shown.state() & ~RISES | SUNK);
                m.busy = tickCount + all - 2;
            }
            level.playSound(null, a.seat.x, a.seat.y, a.seat.z, SoundEvents.BRUSH_SAND, SoundSource.HOSTILE, 1.6f, 0.6f);
        }
        if (a == null || b == null || a.shown == null || b.shown == null) return;
        if (t == SINK) {
            Vec3 to = b.seat;
            b.seat = a.seat;
            a.seat = to;
            seam(level, b.seat, a.seat);
            a.shown.fly(a.seat, SLIDE, 0);
            b.shown.fly(b.seat, SLIDE, 0);
            Blows.ripple(level, a.seat.lerp(b.seat, 0.5), 3, 0.25);
        }
        if (t == SINK + SLIDE) {
            for (Mound m : List.of(a, b)) m.shown.state(m.shown.state() & ~SUNK | RISES);
            if (it != null) setPos(it.seat);
        }
    }

    // ---- Pulling and striking ----

    private @Nullable Mound under(Prop what) {
        for (List<Mound> all : List.of(mounds, three)) for (Mound m : all) if (m.shown == what) return m;
        return null;
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (!Blows.fair(by)) return false;
        if (what == hem) {
            if (held % 10 == 0) sound(SoundEvents.WOOL_STEP, 1.2f, 0.5f);
            if (held < 40) return false;
            hem.discard();
            hem = null;
            act(Act.GOES);
            return true;
        }
        if ((what.state() & WORN) != 0) {
            for (var e : worn.entrySet()) if (e.getValue().shown == what && !e.getKey().equals(by.getUUID()) && held >= 10) {
                e.getValue().until = 0;
                return true;
            }
            return false;
        }
        Mound m = under(what);
        if (m == null || (what.state() & SUNK) != 0) return false;
        join(by);
        if (held % 8 == 0) level.playSound(null, what.blockPosition(), SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 1, 0.7f);
        if (held < PULL) return false;
        opens(level, m, by);
        return true;
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        Mound m = under(what);
        if (m == null || !(source.getEntity() instanceof ServerPlayer p) || !Blows.fair(p)) return false;
        join(p);
        level.playSound(null, what.blockPosition(), SoundEvents.WOOL_HIT, SoundSource.HOSTILE, 1.2f, 0.6f);
        if (!(source.getDirectEntity() instanceof Projectile) || (what.state() & SUNK) != 0) return true;
        if (m.mourner != null) {
            opens(level, m, p);
            return true;
        }
        if (m.what == What.IT) {
            what.state(what.state() | JERKS);
            m.busy = tickCount + 20;
        }
        started = true;
        if (act() == Act.LIES && since > 10) shuffles();
        return true;
    }

    private void opens(ServerLevel level, Mound m, ServerPlayer by) {
        Vec3 at = m.shown.position();
        m.shown.discard();
        m.shown = null;
        if (m.mourner != null) m.mourner.ties(null);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.WOOL.black().defaultBlockState()), at.x, at.y + 0.8, at.z, 40, 0.7, 0.4, 0.7, 0.05);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.WOOL_BREAK, SoundSource.HOSTILE, 1.6f, 0.6f);
        // It's looked for from the moment somebody pulls the first of them.
        boolean first = !started;
        started = true;
        switch (m.what) {
            case IT -> {
                clearThree();
                it = null;
                hidden = 0;
                setPos(at);
                face(by.position(), 360);
                castRest = 20;
                landed = false;
                sound(SoundEvents.ENDERMAN_HURT, 1.4f, 0.5f);
                act(Act.STUNS);
                return;
            }
            case ZOMBIE -> lets(level, BinahMobs.ZOMBIE.get(), at, by);
            case SHROUD -> lets(level, BinahMobs.SHROUD.get(), at.add(0, 4, 0), by);
            case CHEST -> {
                // There are only ever two chests, however often it covers them.
                long had = recall(level, "chests");
                if (had < 2 && chests < 2) {
                    chests++;
                    remember(level, "chests", had + 1);
                    spills(level, "binah_camp", at.add(0, 0.6, 0), 1);
                } else level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y + 0.4, at.z, 20, 0.4, 0.2, 0.4, 0);
            }
            case LAMP -> {
                BlockPos p = BlockPos.containing(at);
                level.setBlock(p, AbyssBlocks.VIGIL_LAMP.get().defaultBlockState(), 3);
                lamps.add(p);
            }
            case EMPTY -> {}
        }
        if (first && act() == Act.LIES) shuffles();
    }

    private int chests;

    private void lets(ServerLevel level, EntityType<? extends Mob> what, Vec3 at, ServerPlayer by) {
        Mob m = what.create(level, EntitySpawnReason.TRIGGERED);
        if (m == null) return;
        m.snapTo(at.x, at.y, at.z, Zone.yaw(by.position().subtract(at)), 0);
        level.addFreshEntity(m);
        m.setTarget(by);
        let.add(m);
    }

    // ---- Caught ----

    private void backs(ServerLevel level, @Nullable ServerPlayer foe) {
        if (foe == null) return;
        boolean crowded = false;
        for (ServerPlayer p : fighters(level)) {
            int n = p.distanceTo(this) < 3.4 ? near.getOrDefault(p.getUUID(), 0) + 1 : 0;
            near.put(p.getUUID(), n);
            crowded |= n > ticks("crowds", 40);
        }
        if (crowded) {
            near.clear();
            act(Act.SMOTHERS);
            return;
        }
        face(foe.position(), 14);
        // Away from them, and round the field when there's no more room behind it.
        Vec3 away = position().subtract(foe.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 0.01 ? way().scale(-1) : away.normalize();
        Vec3 off = position().subtract(home).multiply(1, 0, 1);
        if (off.length() > 7) away = away.add(off.normalize().scale(-0.9)).add(new Vec3(-off.z, 0, off.x).normalize().scale(0.6)).normalize();
        double d = foe.distanceTo(this);
        if (d < 9) slide(position().add(away.scale(number("pace", 0.12))));
        if (since % 12 == 0) sound(SoundEvents.WOOL_STEP, 1, 0.6f);
        if (castRest > 0) return;
        if (landed && random.nextFloat() < 0.7f) {
            landed = false;
            casts = 0;
            act(Act.SPLITS);
        } else if (casts >= 2) {
            casts = 0;
            castRest = 60;
        } else act(Act.CASTS);
    }

    private void slide(Vec3 to) {
        Vec3 off = to.subtract(home).multiply(1, 0, 1);
        if (off.length() > 10) off = off.normalize().scale(10);
        setPos(home.x + off.x, home.y, home.z + off.z);
    }

    private void casts(ServerLevel level, @Nullable ServerPlayer foe) {
        if (since == 1) {
            aim = foe == null ? position().add(way().scale(5)) : foe.position();
            if (aim.y < home.y + 2) aim = new Vec3(aim.x, home.y, aim.z);
            mark(level, Zone.disc(aim, 1.7), CAST + FLIES);
            sound(SoundEvents.WOOL_PLACE, 1.6f, 0.5f);
        }
        face(aim, 20);
        if (since == CAST) {
            Prop p = Prop.put(level, this, "pall", position().add(way().scale(1.2)).add(0, 2, 0), getYRot(), 0.05, 0.05);
            p.fly(aim, FLIES, 1.2);
            sound(SoundEvents.PHANTOM_FLAP, 2, 0.6f);
        }
        if (since < CAST + 18) return;
        casts++;
        castRest = ticks("cast_rest", 50);
        act(Act.BACKS);
    }

    @Override
    protected void lands(ServerLevel level, Prop what) {
        if (!what.kind().equals("pall")) return;
        Vec3 at = what.position();
        what.discard();
        level.playSound(null, at.x, at.y, at.z, SoundEvents.WOOL_FALL, SoundSource.HOSTILE, 2, 0.5f);
        boolean on = false;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && Zone.disc(at, 1.7).tall(2, 4).holds(p)) {
            on = true;
            join(p);
            drape(level, p);
        }
        landed |= on;
        long spare = mounds.stream().filter(m -> m.what == What.EMPTY && m.shown != null).count();
        if (on || spare >= 6 || at.subtract(home).horizontalDistance() > WIDE) return;
        Mound m = new Mound(What.EMPTY, new Vec3(at.x, home.y, at.z));
        raise(level, m);
        mounds.add(m);
    }

    /** What's covered is whatever it's covering now: three of their slots, their hearts, or their friends' names. */
    private void drape(ServerLevel level, ServerPlayer p) {
        Drape d = drapes.computeIfAbsent(p.getUUID(), u -> new Drape());
        if (d.shown == null || d.shown.isRemoved()) d.shown = Prop.put(level, this, "veil", p.position(), 0, 0.02, 0.02);
        d.shown.ties(p);
        d.shown.state(form() | random.nextInt(7) << 2);
        d.until = tickCount + ticks("drapes", 400);
        if (p.isFallFlying()) {
            p.stopFallFlying();
            p.getCooldowns().addCooldown(p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST), 60);
        }
        // With friends about, it makes one more mound of them.
        if (fighters(level).size() < 2) return;
        Drape w = worn.computeIfAbsent(p.getUUID(), u -> new Drape());
        if (w.shown == null || w.shown.isRemoved()) w.shown = Prop.put(level, this, "mound", p.position(), 0, 2.2, 1.7).state(WORN);
        w.until = tickCount + 120;
    }

    private void drapes(ServerLevel level) {
        for (var all : List.of(drapes, worn)) for (Iterator<Map.Entry<UUID, Drape>> i = all.entrySet().iterator(); i.hasNext(); ) {
            var e = i.next();
            Drape d = e.getValue();
            if (tickCount < d.until && level.getPlayerByUUID(e.getKey()) instanceof ServerPlayer p && p.isAlive()) {
                d.shown.setPos(p.position());
                continue;
            }
            d.shown.discard();
            i.remove();
        }
    }

    private void smothers(ServerLevel level) {
        if (since == 1) {
            mark(level, Zone.disc(position(), 3.4), SMOTHER);
            sound(SoundEvents.PHANTOM_FLAP, 2, 0.4f);
        }
        if (since == SMOTHER) {
            sound(SoundEvents.WOOL_FALL, 2, 0.4f);
            for (ServerPlayer p : strike(level, Zone.disc(position(), 3.4), number("smother", 2), false, 0, 0)) {
                p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false, true));
                torn.put(p.getUUID(), 0);
            }
        }
        if (since >= SMOTHER + 26) act(Act.BACKS);
    }

    /** It goes down, and there are three. One's breathing, or at the last there's a seam to one. */
    private void splits(ServerLevel level) {
        if (since == SPLIT) {
            Vec3 from = position();
            double g = random.nextDouble() * Math.PI * 2;
            int which = random.nextInt(3);
            for (int k = 0; k < 3; k++) {
                Vec3 off = from.subtract(home).multiply(1, 0, 1);
                Vec3 mid = off.length() > 7.5 ? home.add(off.normalize().scale(7.5)) : from;
                Mound m = new Mound(k == which ? What.IT : What.EMPTY, new Vec3(mid.x + Math.cos(g + k * 2.094) * 2.6, home.y, mid.z + Math.sin(g + k * 2.094) * 2.6));
                raise(level, m);
                three.add(m);
                if (k != which) continue;
                if (form() > 1) seam(level, from, m.seat);
                setPos(m.seat);
            }
        }
        if (since < ticks("three", 180)) return;
        clearThree();
        castRest = 10;
        act(Act.BACKS);
    }

    // ---- At work ----

    /** Out it creeps, to cover something up again. */
    private boolean works() {
        for (Mound m : mounds) if (m.shown == null && m.what != What.IT) {
            a = m;
            seen = 0;
            setPos(m.seat.add(m.seat.subtract(home).normalize().scale(-1.2)));
            face(m.seat, 360);
            act(Act.WORKS);
            return true;
        }
        hidden = 0;
        return false;
    }

    private void working(ServerLevel level) {
        for (ServerPlayer p : fighters(level)) if (p.distanceTo(this) < 16 && p.getLookAngle().dot(position().add(0, 1.4, 0).subtract(p.getEyePosition()).normalize()) > 0.93 && p.hasLineOfSight(this)) seen++;
        if (since % 20 == 0) sound(SoundEvents.WOOL_PLACE, 0.8f, 0.6f);
        if (since == WORK - 14 && a != null && a.shown == null) raise(level, a);
        if (seen < 16 && since < WORK) return;
        hidden = 0;
        seam(level, position(), it.seat);
        setPos(it.seat);
        sound(SoundEvents.WOOL_BREAK, 1, 0.8f);
        shuffles();
    }

    // ---- What it takes ----

    @Override
    protected float floor() {
        return form() == 0 ? 0.667f : form() == 1 ? 0.333f : 0.003f;
    }

    @Override
    protected double counts(DamageSource source) {
        if (!caughtNow() && act() != Act.WORKS) return 0;
        if (source.getEntity() instanceof ServerPlayer p && torn.containsKey(p.getUUID()) && torn.merge(p.getUUID(), 1, Integer::sum) >= 2) {
            torn.remove(p.getUUID());
            p.removeEffect(MobEffects.BLINDNESS);
        }
        if (act() == Act.WORKS) {
            // Caught at it. Its own mound was empty all along.
            if (it != null && it.shown != null) it.shown.discard();
            it = null;
            hidden = 0;
            castRest = 20;
            act(Act.STUNS);
        }
        return 1;
    }

    @Override
    public boolean isPickable() {
        return (caughtNow() || act() == Act.WORKS) && super.isPickable();
    }

    // ---- The end ----

    /** There's nothing under it. */
    private void goes(ServerLevel level) {
        if (since == 1) {
            sound(SoundEvents.WOOL_BREAK, 2, 0.4f);
            for (Drape d : drapes.values()) d.until = 0;
            for (Drape d : worn.values()) d.until = 0;
            for (Mound m : mounds) if (m.shown != null) m.shown.state(SUNK);
            for (Prop m : mourners) if (m != null) m.state(0);
        }
        if (since < GO) return;
        beaten(level);
        spills(level, "binah_mausoleum", position().add(0, 0.5, 0), 1);
        clear(level);
        discard();
    }

    // ---- For the tests and the film ----

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        switch (what) {
            case "CATCH" -> {
                if (it != null && it.shown != null && foe(level) != null) opens(level, it, foe(level));
            }
            case "NEXT" -> {
                form(Math.min(2, form() + 1));
                setPos(home);
                act(Act.FOLDS);
            }
            default -> super.does(what);
        }
    }

    /** Its mounds, for a test: one that has it, or doesn't, and is mourned or not. */
    public @Nullable Prop mound(boolean its, boolean mourned) {
        for (Mound m : act() == Act.SPLITS ? three : mounds) if (m.shown != null && m.what == What.IT == its && m.mourner != null == mourned) return m.shown;
        return null;
    }

    public int unwatched() {
        return (int) mounds.stream().filter(m -> m.shown != null && m.mourner == null).count();
    }

    public int up() {
        return (int) mounds.stream().filter(m -> m.shown != null).count();
    }

    public boolean uses(ServerPlayer p, Prop what, int held) {
        return used((ServerLevel) level(), what, p, held);
    }

    public boolean draped(ServerPlayer p) {
        return drapes.containsKey(p.getUUID());
    }

    public @Nullable Prop hem() {
        return hem;
    }

    /** One win in so many gives its Pall, for each who fought (AL's rule, 26 December). */
    public static final int PALL_ONE_IN = 3;

    @Override
    protected void gone(ServerLevel level) {
        super.gone(level);
        for (ServerPlayer p : fighters(level))
            if (Chance.wins(p, "pall", PALL_ONE_IN)) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, getX(), getY() + 0.6, getZ(), new net.minecraft.world.item.ItemStack(darktorch.relic.Relics.PALL.get()), 0, 0.2, 0));
    }
}
