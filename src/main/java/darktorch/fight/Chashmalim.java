package darktorch.fight;

import darktorch.abyss.AbyssNet;
import darktorch.abyss.ChesedOil;
import darktorch.abyss.ChesedStorms;
import darktorch.abyss.mob.Blows;
import darktorch.relic.ThunderBand;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The greater Chashmal (chesed-fights.md section 5): three that take turns. Two speak and one listens, and the one that listens is the one to
 * strike. When a turn goes round backward they're about to say something together, and once there's only one of them left it wants somebody to
 * listen to it. This is the conversation itself, which nobody sees; the three of them are its {@link Prop}s.
 */
public class Chashmalim extends Fight<Chashmalim.Act> {
    /** The first is the three crystals, shut. PAUSES is all of them silent, after they've said a thing together; HUSHED is after one of them has gone out. */
    public enum Act { SLEEPS, CONVERSES, TETHERS, FENCES, HANDS, TRIANGLES, PAUSES, HUSHED, SPEAKS, ASKS, HANGS, OVER }

    /** What one of them is doing, for how it's drawn. The bit over these is that it's aiming. */
    public static final int SHUT = 0, SPEAKING = 1, LISTENING = 2, OILED = 3, OUT = 4, CRACKLING = 5, AIMING = 8;
    /** A whole round of three turns, and how long a silence is. */
    public static final int ROUND = 240, SILENCE = 80;
    public static final int AIM = 20, LOCK = 14, TETHER_WARNS = 16, TETHER = 100, FENCE_WARNS = 24, FENCE = 60, HAND = 200, TRI_WARNS = 40, TRI = 60, PAUSE = 80, HUSH = 40, SPEAK = 80, ASK = 60, HANG = 80, OIL = 200;
    /** How long an arc is from its hub, how far apart two draw it, and how far out three stand. */
    private static final double HAND_LONG = 8, APART = 14, WIDE = 7.5, RING = 8;
    private static final float[] VOICES = {0.6f, 0.95f, 1.5f};

    private final Prop[] knots = new Prop[3];
    private final double[] hp = new double[3];
    private final double[] lost = new double[3];
    private final int[] aims = new int[3], oiled = new int[3];
    private final Vec3[] aimed = new Vec3[3];
    private final int[] shows = {-1, -1, -1};
    private double each = 500;
    private int clock, rounds, listener = -1, voice, lastFigure = -1;
    private boolean back, plainFence, plainTether, melts;
    /** Whoever it has hold of or speaks to, whoever is to be tethered for a blow, and whoever the next volley is for. */
    private @Nullable UUID on, blames, volley;
    private @Nullable Vec3 stood, middle;
    private double line;
    private int held;
    private final Map<BlockPos, Integer> rods = new HashMap<>();
    private @Nullable BlockPos hub;
    private final Set<UUID> hitBy = new HashSet<>();

    public Chashmalim(EntityType<? extends Chashmalim> type, Level level) {
        super(type, level, "chashmalim", Act.class, BossEvent.BossBarColor.YELLOW);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected boolean bars() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected double leash() {
        return 40;
    }

    @Override
    protected int colour() {
        return 0xFFC04A;
    }

    // ---- For the tests ----

    @Override
    public void does(String what) {
        // Whatever they say, they say it about somebody.
        if (level() instanceof ServerLevel level && !fighters(level).isEmpty()) start(level, 0);
        super.does(what);
    }

    public Prop knot(int k) {
        return knots[k];
    }

    /** Which of them is listening now, or -1 if it's none or all of them. */
    public int listener() {
        return listener;
    }

    public double hp(int k) {
        return hp[k];
    }

    public void hp(int k, double to) {
        hp[k] = to;
    }

    public int since() {
        return since;
    }

    /** Whoever it has passed the last word to. */
    public @Nullable UUID on() {
        return on;
    }

    public List<Integer> living() {
        List<Integer> out = new ArrayList<>();
        for (int k = 0; k < 3; k++) if (hp[k] > 0) out.add(k);
        return out;
    }

    public boolean silent(int k) {
        return switch (act()) {
            case CONVERSES -> k == listener;
            case PAUSES, HUSHED, HANGS -> true;
            case SLEEPS -> k == listener;
            default -> oiled[k] > 0;
        };
    }

    // ---- What they take ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(level, source, amount);
    }

    private void shock(ServerLevel level, ServerPlayer p, int ticks) {
        if (p.isFallFlying()) p.stopFallFlying();
        if (!ThunderBand.shields(p)) p.addEffect(new MobEffectInstance(ChesedStorms.SHOCKED, ticks, 0, false, false, true));
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        int k = -1;
        for (int i = 0; i < 3; i++) if (knots[i] == what) k = i;
        if (k < 0 || !(source.getEntity() instanceof ServerPlayer p) || !Blows.fair(p) || hp[k] <= 0 && act() != Act.SLEEPS) return false;
        boolean silent = silent(k) || oiled[k] > 0;
        if (act() == Act.SLEEPS) {
            if (silent) {
                join(p);
                wakes(level);
            } else back(level, k, p);
            return true;
        }
        join(p);
        if (act() == Act.OVER) return false;
        if (source.getDirectEntity() instanceof Projectile shot && !silent) {
            // Nothing small gets as far as it while it speaks.
            level.sendParticles(ParticleTypes.FLAME, shot.getX(), shot.getY(), shot.getZ(), 8, 0.1, 0.1, 0.1, 0.03);
            shot.discard();
            return false;
        }
        if (act() == Act.ASKS) {
            if (p.getUUID().equals(on)) snaps(level, p);
            return true;
        }
        // So much in one silence, and no more, however hard it was. Speaking, it counts toward the next.
        double much = Math.min(damage * (silent ? 2 : 1), number("most", 120) - lost[k]);
        if (much <= 0) {
            level.playSound(null, what.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 0.7f, 0.5f);
            level.sendParticles(ParticleTypes.WHITE_ASH, what.getX(), what.getY() + 1, what.getZ(), 14, 0.6, 0.6, 0.6, 0);
        } else {
            lost[k] += much;
            hp[k] -= much;
            level.playSound(null, what.blockPosition(), SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.HOSTILE, 1.4f, VOICES[k] + (silent ? 0.2f : 0));
            level.sendParticles(silent ? ParticleTypes.WAX_ON : ParticleTypes.ELECTRIC_SPARK, what.getX(), what.getY() + 1, what.getZ(), 14, 0.6, 0.6, 0.6, silent ? 2 : 0.2);
        }
        if (!silent) back(level, k, p);
        else if (lost[k] >= number("most", 120) && blames == null) blames = p.getUUID();
        if (hp[k] <= 0) goesOut(level, k, silent);
        return true;
    }

    /** Struck while it speaks, it strikes back. */
    private void back(ServerLevel level, int k, ServerPlayer p) {
        AbyssNet.bolt(level, core(k), p.getY() + 1, p.position());
        p.damageCooldownTime = 0;
        Blows.hit(level, damageSources().source(CRUSH, this), p, number("back", 0.5));
        shock(level, p, 30);
    }

    private void goesOut(ServerLevel level, int k, boolean silent) {
        Vec3 at = core(k);
        hp[k] = 0;
        level.playSound(null, at.x, at.y, at.z, silent ? SoundEvents.FIRE_EXTINGUISH : SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 2, silent ? 0.6f : 1.2f);
        if (!silent) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 90, 0.8, 0.8, 0.8, 1);
            again();
            for (ServerPlayer p : strike(level, Zone.disc(new Vec3(at.x, at.y - 1, at.z), 3).tall(3, 3), number("burst_out", 3), false, 0.6, 0.3)) shock(level, p, 30);
        }
        shows(k, OUT);
        if (living().isEmpty()) {
            act(Act.OVER);
            return;
        }
        act(Act.HUSHED);
    }

    // ---- Where they are ----

    private Vec3 core(int k) {
        return knots[k].position().add(0, 1, 0);
    }

    private Vec3 rest(ServerLevel level, int k) {
        double a = Math.PI * 2 * k / 3 + 0.5;
        Vec3 at = ground(level, home.add(Math.cos(a) * RING, 1, Math.sin(a) * RING));
        return Math.abs(at.y - home.y) > 6 ? new Vec3(at.x, home.y, at.z) : at;
    }

    private void shows(int k, int what) {
        if (shows[k] == what) return;
        shows[k] = what;
        knots[k].state(what);
    }

    private void moves(int k, Vec3 at, double pace) {
        Vec3 off = at.subtract(knots[k].position());
        // Never so far from the ring that nobody can follow.
        if (at.distanceTo(home) > 26) off = home.add(at.subtract(home).normalize().scale(26)).subtract(knots[k].position());
        double far = off.length();
        if (far < 0.02) return;
        knots[k].setPos(knots[k].position().add(off.scale(Math.min(1, Math.min(pace, 0.03 + far * 0.12) / far))));
    }

    /** Over the ground there, or over the edge at the height of the ring. */
    private Vec3 over(ServerLevel level, Vec3 at, double up) {
        Vec3 g = ground(level, new Vec3(at.x, home.y + 2, at.z));
        return new Vec3(at.x, (Math.abs(g.y - home.y) > 5 ? home.y : g.y) + up, at.z);
    }

    // ---- Each tick ----

    private @Nullable ServerPlayer nearest(ServerLevel level, Vec3 to) {
        return fighters(level).stream().min(Comparator.comparingDouble(p -> p.distanceToSqr(to))).orElse(null);
    }

    private @Nullable ServerPlayer who(ServerLevel level, @Nullable UUID id) {
        for (ServerPlayer p : fighters(level)) if (p.getUUID().equals(id)) return p;
        return null;
    }

    @Override
    public void begins(ServerLevel level) {
        if (act() == Act.SLEEPS && !fighters(level).isEmpty()) wakes(level);
    }

    private void wakes(ServerLevel level) {
        each = number("each", 500) * (1 + number("health_each", 0.5) * Math.max(0, fighters(level).size() - 1));
        for (int k = 0; k < 3; k++) {
            put(level, k);
            hp[k] = each;
            lost[k] = 0;
            aims[k] = -20 - k * 25;
            oiled[k] = 0;
        }
        clock = rounds = 0;
        back = plainFence = plainTether = false;
        lastFigure = -1;
        rods.clear();
        form(0);
        listener = 0;
        act(Act.CONVERSES);
        level.playSound(null, home.x, home.y, home.z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 3, 0.5f);
        for (int k = 0; k < 3; k++) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, core(k).x, core(k).y, core(k).z, 40, 0.6, 1, 0.6, 0.4);
    }

    private void put(ServerLevel level, int k) {
        if (knots[k] != null && !knots[k].isRemoved()) return;
        knots[k] = Prop.put(level, this, "knot", rest(level, k), k * 120, 2, 2);
        shows[k] = -1;
    }

    @Override
    protected void fight(ServerLevel level) {
        setPos(home);
        setDeltaMovement(Vec3.ZERO);
        for (int k = 0; k < 3; k++) put(level, k);
        if (act() == Act.SLEEPS) {
            // They crackle, and one after another each of them stops.
            listener = tickCount / SILENCE % 3;
            for (int k = 0; k < 3; k++) {
                hp[k] = Math.max(1, hp[k]);
                shows(k, k == listener ? SHUT : CRACKLING);
                if (k != listener && (tickCount + k * 7) % 14 == 0) level.playSound(null, knots[k].blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.2f, VOICES[k] * 1.2f);
            }
            return;
        }
        if (act() != Act.OVER && fighters(level).isEmpty()) return;
        oils(level);
        switch (act()) {
            case CONVERSES -> converses(level);
            case TETHERS -> tethers(level);
            case FENCES -> fences(level);
            case HANDS -> hands(level);
            case TRIANGLES -> triangles(level);
            case PAUSES, HUSHED -> pauses(level);
            case SPEAKS, ASKS, HANGS -> last(level);
            case OVER -> {
                for (int k = 0; k < 3; k++) {
                    shows(k, OUT);
                    falls(level, k);
                }
                if (since < 70) return;
                spills(level, "chesed_storm_chest", home.add(0, 1, 0), 1);
                beaten(level);
                discard();
            }
            default -> {}
        }
        for (int k = 0; k < 3; k++) if (hp[k] <= 0 && act() != Act.OVER) falls(level, k);
        speaks(level);
    }

    /** Dead, or with oil on it, it's only a stone. */
    private void falls(ServerLevel level, int k) {
        Vec3 g = over(level, knots[k].position(), -0.4);
        if (knots[k].getY() > g.y) knots[k].setPos(knots[k].getX(), Math.max(g.y, knots[k].getY() - 0.3), knots[k].getZ());
    }

    /** Whether rain is falling there: the storm's own in the Abyss, and anywhere else the sky's. */
    private boolean rained(ServerLevel level, Vec3 at) {
        if (level.dimension() != darktorch.abyss.Abyss.LEVEL) return rains || level.isRainingAt(BlockPos.containing(at).above());
        Vec3 v = darktorch.abyss.Slabs.virtual(at);
        var rain = darktorch.abyss.AbyssWeather.on(darktorch.abyss.AbyssLight.map(level), level.getGameTime(), v.x, at.y + 1, v.z);
        return rain == darktorch.abyss.AbyssWeather.Rain.DRIZZLE || rain == darktorch.abyss.AbyssWeather.Rain.DOWNPOUR;
    }

    /** For the tests, whose own world is a desert. */
    public boolean rains;

    public void oil(int k) {
        oiled[k] = OIL;
        lost[k] = 0;
    }

    public boolean oiled(int k) {
        return oiled[k] > 0;
    }

    private void oils(ServerLevel level) {
        for (int k = 0; k < 3; k++) {
            if (oiled[k] > 0) oiled[k]--;
            if (oiled[k] > 0 && tickCount % 10 == 0 && rained(level, core(k))) {
                oiled[k] = 0;
                level.sendParticles(ParticleTypes.SPLASH, core(k).x, core(k).y, core(k).z, 30, 0.7, 0.6, 0.7, 0);
            }
            if (hp[k] <= 0 || act() != Act.CONVERSES && act() != Act.PAUSES && act() != Act.SPEAKS) continue;
            for (ChesedOil.Flask f : level.getEntitiesOfClass(ChesedOil.Flask.class, knots[k].getBoundingBox().inflate(0.6))) {
                f.discard();
                oiled[k] = OIL;
                lost[k] = 0;
                level.sendParticles(ParticleTypes.FALLING_HONEY, core(k).x, core(k).y, core(k).z, 30, 0.7, 0.6, 0.7, 0);
                level.playSound(null, knots[k].blockPosition(), SoundEvents.SPLASH_POTION_BREAK, SoundSource.HOSTILE, 1.2f, 0.6f);
            }
        }
    }

    /** Almost words. */
    private void speaks(ServerLevel level) {
        for (int k : living()) if ((shows[k] & 7) == SPEAKING && (tickCount + k * 5) % 13 == 0) level.playSound(null, knots[k].blockPosition(), SoundEvents.BEE_LOOP_AGGRESSIVE, SoundSource.HOSTILE, 0.9f, Math.clamp(VOICES[k] * (0.75f + random.nextFloat() * 0.5f), 0.5f, 2));
    }

    // ---- The conversation ----

    private int silence(List<Integer> all, int at) {
        int n = all.size(), step = ROUND / n, in = Math.floorMod(at, ROUND), i = in / step;
        if (in % step >= SILENCE) return -1;
        return all.get(back ? Math.floorMod(-i, n) : i);
    }

    private void converses(ServerLevel level) {
        List<Integer> all = living();
        clock++;
        int was = listener, next = silence(all, clock + 10);
        listener = silence(all, clock);
        if (listener != was && listener >= 0) {
            lost[listener] = 0;
            level.playSound(null, knots[listener].blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.2f, VOICES[listener] * 1.2f);
        }
        // The turn is seen going across, half a second before it gets there.
        if (next >= 0 && next != listener && silence(all, clock + 9) != next) passes(level, was >= 0 ? was : all.get(random.nextInt(all.size())), core(next));
        for (int k : all) {
            if (oiled[k] > 0) {
                shows(k, OILED);
                falls(level, k);
                continue;
            }
            if (k == listener) listens(level, k, all);
            else rings(level, k, k * Math.PI * 2 / 3);
        }
        if (blames != null && listener != was) {
            start(level, 2);
            return;
        }
        if (clock % ROUND != 0) return;
        rounds++;
        boolean melted = rods.values().stream().anyMatch(n -> n >= 3);
        if (!back && (rounds >= 2 || melted)) {
            // It goes round the other way, and one voice says what's coming.
            back = true;
            List<Integer> can = new ArrayList<>(all.size() == 3 ? List.of(0, 1, 2) : List.of(0, 2));
            can.remove((Integer) lastFigure);
            voice = !plainFence || melted ? 0 : !plainTether ? 2 : can.get(random.nextInt(can.size()));
            clock = 0;
            for (int n = 0; n < 3; n++) level.playSound(null, home.x, home.y, home.z, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.HOSTILE, 3, VOICES[voice]);
            for (ServerPlayer p : fighters(level)) p.sendOverlayMessage(Component.translatable("message.darktorch.chashmalim.back_" + voice));
        } else if (back) start(level, voice);
    }

    /** The spark, going from one to another. */
    private void passes(ServerLevel level, int from, Vec3 to) {
        Prop s = Prop.put(level, this, "spark", core(from), 0, 0.1, 0.1);
        s.fly(to, 10, 1.2);
        level.playSound(null, to.x, to.y, to.z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.6f, back ? 0.7f : 1.3f);
    }

    @Override
    protected void lands(ServerLevel level, Prop what) {
        if (what.kind().equals("spark")) what.discard();
    }

    /** Low, dim, and turned to whoever's speaking, it lets itself come within reach. */
    private void listens(ServerLevel level, int k, List<Integer> all) {
        shows(k, LISTENING);
        aims[k] = Math.min(aims[k], -30);
        ServerPlayer p = nearest(level, knots[k].position());
        if (p == null) return;
        Vec3 off = knots[k].position().subtract(p.position()).multiply(1, 0, 1);
        moves(k, over(level, p.position().add(off.normalize().scale(2.6)), 0.7), 0.3);
        for (int o : all) if (o != k) turns(k, knots[o].position(), 5);
    }

    private void turns(int k, Vec3 at, float most) {
        Vec3 d = at.subtract(knots[k].position());
        knots[k].setYRot(net.minecraft.util.Mth.approachDegrees(knots[k].getYRot(), Zone.yaw(d), most));
    }

    /** Speaking, it keeps eight or ten blocks off, and throws bolts. */
    private void rings(ServerLevel level, int k, double at) {
        ServerPlayer p = nearest(level, knots[k].position());
        if (p == null) return;
        double a = at + tickCount * 0.012, r = 9;
        moves(k, over(level, p.position().add(Math.cos(a) * r, 0, Math.sin(a) * r), 2.8), 0.32);
        List<Integer> all = living();
        for (int o : all) if (o != k && o != listener) turns(k, knots[o].position(), 4);
        bolts(level, k, p);
    }

    // ---- The chain bolt ----

    private void bolts(ServerLevel level, int k, ServerPlayer near) {
        if (++aims[k] < 0) {
            shows(k, SPEAKING);
            return;
        }
        // Whoever has just been tethered has the next of them too.
        ServerPlayer p = who(level, volley) instanceof ServerPlayer t ? t : near;
        Vec3 from = core(k);
        shows(k, SPEAKING | AIMING);
        if (aims[k] == 0) level.playSound(null, knots[k].blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.4f, VOICES[k] * 1.3f);
        if (aims[k] < LOCK) aimed[k] = p.getBoundingBox().getCenter();
        if (aimed[k] == null) aimed[k] = p.getBoundingBox().getCenter();
        if (aims[k] % 2 == 0) for (double d = 0.06; d < 1; d += 0.05) {
            Vec3 q = from.lerp(aimed[k], d);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, aims[k] < LOCK ? 1 : 2, 0.02, 0.02, 0.02, 0);
        }
        if (aims[k] < AIM) return;
        aims[k] = -ticks("rests", 60);
        volley = null;
        level.playSound(null, knots[k].blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.4f, 1.4f);
        Vec3 end = aimed[k];
        BlockPos rod = ChesedStorms.rod(level, BlockPos.containing(end));
        if (rod != null) {
            ChesedStorms.grounds(level, from, rod);
            rods.merge(rod, 1, Integer::sum);
            return;
        }
        ServerPlayer hit = null;
        for (ServerPlayer q : fighters(level)) if (off(q, from, end) < 0.9) hit = q;
        if (hit == null) {
            AbyssNet.bolt(level, from, end.y - 0.9, end);
            return;
        }
        Vec3 link = from;
        Set<UUID> had = new HashSet<>();
        for (int n = 0; n < 3 && hit != null; n++) {
            had.add(hit.getUUID());
            Vec3 c = hit.getBoundingBox().getCenter();
            AbyssNet.bolt(level, link, c.y, c);
            again();
            hit(level, hit, number(n == 0 ? "bolt" : "chain", n == 0 ? 2 : 1.5), false);
            shock(level, hit, 30);
            link = c;
            hit = fighters(level).stream().filter(q -> !had.contains(q.getUUID()) && q.getBoundingBox().getCenter().distanceTo(c) < 8).findFirst().orElse(null);
        }
    }

    /** How far somebody's middle is from a line. */
    private static double off(ServerPlayer p, Vec3 a, Vec3 b) {
        Vec3 c = p.getBoundingBox().getCenter(), d = b.subtract(a);
        double t = Math.clamp(c.subtract(a).dot(d) / Math.max(0.01, d.lengthSqr()), 0, 1);
        return c.distanceTo(a.add(d.scale(t)));
    }

    // ---- What they say together ----

    /** By voice: low, the fence, or a hand once there has been a fence; middle, the triangle; high, the tether. */
    private void start(ServerLevel level, int what) {
        List<Integer> all = living();
        for (int k = 0; k < 3; k++) if (oiled[k] > 0) oiled[k] = 0;
        listener = -1;
        hub = null;
        melts = false;
        hitBy.clear();
        held = 0;
        ServerPlayer p = what == 2 && who(level, blames) instanceof ServerPlayer t ? t : fighters(level).get(random.nextInt(fighters(level).size()));
        on = p.getUUID();
        middle = over(level, p.position(), 0);
        line = random.nextDouble() * Math.PI;
        for (int k : all) shows(k, SPEAKING);
        if (what == 2) {
            plainTether = true;
            act(Act.TETHERS);
        } else if (what == 1 && all.size() == 3) act(Act.TRIANGLES);
        else {
            hub = rods.entrySet().stream().filter(e -> e.getValue() >= 3 && level.getBlockState(e.getKey()).is(BlockTags.LIGHTNING_RODS)).map(Map.Entry::getKey).findFirst().orElse(null);
            boolean hand = plainFence && (hub != null || random.nextBoolean());
            plainFence = true;
            if (hand && hub != null) {
                middle = Vec3.atBottomCenterOf(hub);
                melts = true;
            } else hub = null;
            act(hand ? Act.HANDS : Act.FENCES);
        }
        lastFigure = what;
        blames = null;
    }

    /** When they've said it they all stop. */
    private void said(ServerLevel level) {
        back = false;
        rounds = 0;
        clock = 0;
        for (int k = 0; k < 3; k++) lost[k] = 0;
        act(Act.PAUSES);
        level.playSound(null, home.x, home.y, home.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3, 0.8f);
    }

    /** An arc between two places, and everybody it goes through. */
    private void arc(ServerLevel level, Vec3 a, Vec3 b, boolean live, double hearts) {
        if (since % 2 == 0 && (live || since % 6 == 0)) AbyssNet.bolt(level, a, b.y, b);
        if (!live) return;
        for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || hitBy.contains(p.getUUID()) || p.getBoundingBox().inflate(0.35, 0.6, 0.35).clip(a, b).isEmpty()) continue;
            hitBy.add(p.getUUID());
            again();
            hit(level, p, hearts, false);
            shock(level, p, 60);
            level.playSound(null, p.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.4f, 1.2f);
        }
    }

    private boolean blocked(ServerLevel level, Vec3 a, Vec3 b) {
        return level.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS;
    }

    private void tethers(ServerLevel level) {
        ServerPlayer p = who(level, on);
        List<Integer> all = living();
        int k = p == null ? all.getFirst() : all.stream().min(Comparator.comparingDouble(o -> knots[o].distanceToSqr(p))).orElse(0);
        for (int o : all) if (o != k) rings(level, o, o * Math.PI * 2 / 3);
        shows(k, SPEAKING | AIMING);
        if (p == null) {
            said(level);
            return;
        }
        if (since < TETHER_WARNS) {
            if (since == 1) level.playSound(null, knots[k].blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 3, 2);
            if (since % 3 == 0) for (double d = 0.06; d < 1; d += 0.06) {
                Vec3 q = core(k).lerp(p.getBoundingBox().getCenter(), d);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 1, 0.04, 0.04, 0.04, 0);
            }
            return;
        }
        Vec3 c = p.getBoundingBox().getCenter();
        BlockPos rod = since % 5 == 0 ? ChesedStorms.rod(level, p.blockPosition()) : null;
        if (rod != null) {
            ChesedStorms.grounds(level, core(k), rod);
            rods.merge(rod, 1, Integer::sum);
        }
        if (rod != null || since >= TETHER_WARNS + TETHER || c.distanceTo(core(k)) > 12 || since > TETHER_WARNS + 4 && blocked(level, core(k), c)) {
            // Let go of too late, the next volley is theirs as well.
            volley = since >= TETHER_WARNS + TETHER ? p.getUUID() : null;
            said(level);
            return;
        }
        if (since % 4 == 0) AbyssNet.bolt(level, core(k), c.y, c);
        ChesedStorms.tether(p, 10);
        if (since % 20 == 0) {
            again();
            hit(level, p, 0.5, false);
        }
    }

    /** Two of them, in from where they've drawn it, and the way across. */
    private void fences(ServerLevel level) {
        List<Integer> all = living();
        Vec3 along = new Vec3(Math.cos(line), 0, Math.sin(line)), across = new Vec3(-along.z, 0, along.x);
        double far = since < FENCE_WARNS ? -6.5 : -6.5 + 13.0 * (since - FENCE_WARNS) / FENCE;
        Vec3 at = middle.add(across.scale(far));
        int a = all.get(0), b = all.get(1);
        moves(a, at.add(along.scale(APART / 2)).add(0, 0.1, 0), 0.9);
        moves(b, at.add(along.scale(-APART / 2)).add(0, 0.1, 0), 0.9);
        for (int k : all) if (k != a && k != b) rings(level, k, k * 2);
        if (since == 1) {
            mark(level, Zone.lane(middle.add(across.scale(-6.5)), Zone.yaw(across), 13, APART), FENCE_WARNS + 4);
            level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 3, 0.5f);
        }
        boolean live = since > FENCE_WARNS;
        // A rod in its way holds it for two seconds.
        if (live && held < 40 && ChesedStorms.rod(level, BlockPos.containing(at)) instanceof BlockPos rod && Math.abs(Vec3.atCenterOf(rod).subtract(at).dot(across)) < 0.6) {
            if (held++ % 5 == 0) ChesedStorms.grounds(level, core(a), rod);
            since--;
        }
        arc(level, core(a), core(b), live, number("fence", 4));
        if (since >= FENCE_WARNS + FENCE) said(level);
    }

    /** Fast at one end and going round like the hand of a clock. */
    private void hands(ServerLevel level) {
        List<Integer> all = living();
        int far = all.getLast();
        int near = all.getFirst();
        Vec3 pivot = melts ? middle.add(0, 0.9, 0) : middle.add(0, 1.1, 0);
        double a = line + (since < FENCE_WARNS ? 0 : Math.PI * 2 * (since - FENCE_WARNS) / HAND);
        Vec3 tip = pivot.add(Math.cos(a) * HAND_LONG, 0, Math.sin(a) * HAND_LONG);
        if (!melts) moves(near, pivot.add(0, -1, 0), 0.9);
        else if (near != far) rings(level, near, near * 2);
        moves(far, tip.add(0, -1, 0), 0.9);
        for (int k : all) if (k != near && k != far) rings(level, k, k * 2);
        if (since == 1) {
            // Standing where the hub is to be, or in the way it's going, is what it warns of.
            mark(level, Zone.lane(new Vec3(pivot.x, middle.y, pivot.z), Zone.yaw(tip.subtract(pivot)), HAND_LONG, 1.4), FENCE_WARNS);
            mark(level, Zone.disc(middle, HAND_LONG), FENCE_WARNS);
            level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 3, 0.5f);
        }
        boolean live = since > FENCE_WARNS;
        arc(level, pivot, core(far), live, number("fence", 4));
        if (since < FENCE_WARNS + HAND) return;
        if (melts && hub != null) {
            level.setBlock(hub, Blocks.AIR.defaultBlockState(), 3);
            level.playSound(null, hub, SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 1.4f, 0.7f);
            level.sendParticles(ParticleTypes.LAVA, middle.x, middle.y + 0.5, middle.z, 12, 0.2, 0.3, 0.2, 0);
            rods.remove(hub);
        }
        said(level);
    }

    private void triangles(ServerLevel level) {
        double t = Math.clamp((since - TRI_WARNS) / (double) TRI, 0, 1), r = WIDE * (1 - t) + 1.2 * t;
        Vec3[] at = new Vec3[3];
        for (int k = 0; k < 3; k++) {
            double a = line + Math.PI * 2 * k / 3;
            at[k] = middle.add(Math.cos(a) * r, 0.1, Math.sin(a) * r);
            moves(k, at[k], 0.9);
        }
        if (since < TRI_WARNS && since % 13 == 1 && since / 13 < 3) level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.HOSTILE, 3, VOICES[since / 13]);
        if (since == 1) mark(level, Zone.disc(middle, 5), TRI_WARNS);
        // A rod inside it is where it all goes.
        if (since > TRI_WARNS && since % 5 == 0 && ChesedStorms.rod(level, BlockPos.containing(middle)) instanceof BlockPos rod && Vec3.atCenterOf(rod).subtract(middle).multiply(1, 0, 1).length() < r * 0.5) {
            for (int k = 0; k < 3; k++) ChesedStorms.grounds(level, core(k), rod);
            said(level);
            return;
        }
        for (int side = 0; side < 3; side++) if (since > side * 13) arc(level, core(side), core((side + 1) % 3), since > TRI_WARNS, number("triangle", 5));
        if (since >= TRI_WARNS + TRI) said(level);
    }

    // ---- When nobody's speaking ----

    private void pauses(ServerLevel level) {
        boolean hushed = act() == Act.HUSHED;
        listener = -1;
        for (int k : living()) {
            shows(k, oiled[k] > 0 ? OILED : LISTENING);
            if (oiled[k] > 0) falls(level, k);
            else moves(k, over(level, knots[k].position(), hushed ? 6 : 0.7), hushed ? 0.4 : 0.25);
        }
        if (since < (hushed ? HUSH : PAUSE)) return;
        clock = rounds = 0;
        back = false;
        for (int k = 0; k < 3; k++) aims[k] = -20 - k * 20;
        if (living().size() > 1) {
            if (living().size() == 2) lastFigure = -1;
            act(Act.CONVERSES);
            return;
        }
        if (form() == 0) for (ServerPlayer p : fighters(level)) p.sendOverlayMessage(Component.translatable("message.darktorch.chashmalim.last"));
        form(1);
        act(Act.SPEAKS);
        blames = null;
    }

    // ---- The last word ----

    private void last(ServerLevel level) {
        int k = living().getFirst();
        ServerPlayer near = nearest(level, knots[k].position());
        if (near == null) return;
        switch (act()) {
            case SPEAKS -> {
                if (oiled[k] > 0) {
                    shows(k, OILED);
                    falls(level, k);
                    since--;
                    return;
                }
                rings(level, k, 0);
                turns(k, near.position(), 8);
                if (since < SPEAK) return;
                on = near.getUUID();
                stood = null;
                lost[k] = 0;
                passes(level, k, near.position().add(0, 1.4, 0));
                near.sendOverlayMessage(Component.translatable("message.darktorch.chashmalim.asks"));
                level.playSound(null, near.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.HOSTILE, 1.6f, 0.6f);
                act(Act.ASKS);
            }
            case ASKS -> {
                ServerPlayer p = who(level, on);
                if (p == null) {
                    act(Act.SPEAKS);
                    return;
                }
                // Now it's the one that comes close, and talks to them.
                shows(k, SPEAKING);
                Vec3 off = knots[k].position().subtract(p.position()).multiply(1, 0, 1);
                moves(k, over(level, p.position().add(off.normalize().scale(2.6)), 0.8), 0.3);
                turns(k, p.position(), 8);
                if (since == 14) stood = p.position();
                if (since % 4 == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1.4, p.getZ(), 3, 0.3, 0.4, 0.3, 0.02);
                if (stood != null && p.position().distanceTo(stood) > 0.8) snaps(level, p);
                else if (since >= ASK) {
                    act(Act.HANGS);
                    level.playSound(null, knots[k].blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.6f, VOICES[k]);
                }
            }
            default -> {
                shows(k, LISTENING);
                Vec3 off = knots[k].position().subtract(near.position()).multiply(1, 0, 1);
                moves(k, over(level, near.position().add(off.normalize().scale(2.4)), 0.6), 0.12);
                if (since >= HANG) {
                    aims[k] = -10;
                    lost[k] = 0;
                    act(Act.SPEAKS);
                }
            }
        }
    }

    /** They struck it, or walked off, in the middle of what it was saying. */
    private void snaps(ServerLevel level, ServerPlayer p) {
        int k = living().getFirst();
        AbyssNet.bolt(level, core(k), p.getY() + 1, p.position());
        level.playSound(null, p.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.6f, 1.2f);
        again();
        hit(level, p, number("snap", 2), false);
        shock(level, p, 30);
        aims[k] = -30;
        act(Act.SPEAKS);
    }

    // ---- How it ends ----

    @Override
    protected void alone(ServerLevel level) {
        act(Act.SLEEPS);
        form(0);
        for (int k = 0; k < 3; k++) {
            if (knots[k] != null) knots[k].discard();
            hp[k] = 1;
            oiled[k] = 0;
        }
        blames = volley = on = null;
        rods.clear();
    }

    @Override
    public void remove(RemovalReason reason) {
        for (Prop p : knots) if (p != null) p.discard();
        super.remove(reason);
    }
}
