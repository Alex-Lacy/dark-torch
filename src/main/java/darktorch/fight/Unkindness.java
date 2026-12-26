package darktorch.fight;

import darktorch.abyss.Bodies;
import darktorch.abyss.Netzach;
import darktorch.abyss.mob.Blows;
import darktorch.abyss.mob.NetzachMobs;
import darktorch.abyss.mob.Raven;
import darktorch.abyss.mob.Voices;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Unkindness (netzach-fights.md section 5): seven ravens with one body between them, and it isn't theirs. Kill the body and they go into the
 * next; burn the next, and they've nothing left to wear. This is the flock's one mind, which nobody sees. The birds that are out of the body are
 * its {@link Prop}s, and those that are in it are only a number.
 */
public class Unkindness extends Fight<Unkindness.Act> {
    /** CROSSES is on the way to a body, CIRCLES to SPLITS is over a piece of one, and MOBS is with no body at all, after somebody who can't be got at with one. */
    public enum Act { CROSSES, WEARS, OPENS, PECKS, CARRIES, SNATCHES, CIRCLES, STOOPS, SPLITS, MOBS, TEARS }

    /** What a bird is doing, for how it's drawn. */
    public static final int FLIES = 0, DIVES = 1, HOLDS = 2, CLINGS = 3, DIES = 4;
    public static final int SEVEN = 7, LIFTS = 4;
    /** When each thing lands. PECK is from the birds coming out to the first of them striking. */
    public static final int CROSS = 40, OPEN = 16, PECK = 30, PECK_APART = 12, PECKED = 80, CARRY = 50, SNATCH = 14, SNATCHED_AT = 20, STOOP = 24, LOCK = 16, PASS = 10, SPLIT_APART = 14, WHEEL = 90, TEAR = 60, DEAD = 24;
    private static final double UP = 8, BIRD_WIDE = 0.9, BIRD_HIGH = 0.8;
    private static final String PIECE = "darktorch_unkind_piece";

    private static final class Bird {
        final Prop prop;
        double hp;
        /** Counting from when it was killed. */
        int dead = -1;
        Vec3 pace = Vec3.ZERO;

        Bird(Prop prop, double hp) {
            this.prop = prop;
            this.hp = hp;
        }
    }

    private final List<Bird> birds = new ArrayList<>();
    /** How many are in the body. */
    private int inside;
    private @Nullable UUID host, left, piece;
    private @Nullable EntityType<?> shape;
    private @Nullable Bird carrier;
    private @Nullable Prop ruff;
    private Vec3 carriedFrom = Vec3.ZERO, carriedTo = Vec3.ZERO, seen = Vec3.ZERO, ball = Vec3.ZERO, spot = Vec3.ZERO, spot2 = Vec3.ZERO;
    /** Whether it has been in anything yet. The first body gives none back, because there are none to give. */
    private boolean worn;
    private int gone, eyesCd, cantReach, killedLately, latelyFor, downFor, waits, most = SEVEN;
    private boolean lostOne;
    /** Rockets near it, to see where they go off. */
    private final Map<Entity, Vec3> rockets = new HashMap<>();

    public Unkindness(EntityType<? extends Unkindness> type, Level level) {
        super(type, level, "unkindness", Act.class, BossEvent.BossBarColor.WHITE);
        noPhysics = true;
        setNoGravity(true);
        setInvisible(true);
    }

    @Override
    protected boolean barred() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected double leash() {
        return 96;
    }

    @Override
    protected int colour() {
        return 0x3A3444;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(level, source, amount);
    }

    // ---- Coming, and coming out ----

    /** A new one, on its way from somewhere to its first body. */
    public static @Nullable Unkindness comes(ServerLevel level, Mob into, Vec3 from, @Nullable Player after) {
        Unkindness u = Fights.place(level, FightMobs.UNKINDNESS.get(), from, 0);
        if (u == null) return null;
        if (after != null) {
            u.join(after);
            u.lastStruckBy = after.getUUID();
        }
        u.out(level, from, SEVEN);
        u.host = into.getUUID();
        return u;
    }

    /** What it was wearing has been killed, and here's what is left of that. */
    public static void burst(ServerLevel level, UUID was, Mob corpse, @Nullable UUID killer) {
        Unkindness of = null;
        for (Unkindness u : level.getEntitiesOfClass(Unkindness.class, corpse.getBoundingBox().inflate(128))) if (was.equals(u.host)) of = u;
        if (of == null) {
            of = Fights.place(level, FightMobs.UNKINDNESS.get(), corpse.position(), 0);
            if (of == null) return;
            of.inside = SEVEN;
            of.worn = true;
        }
        if (killer != null && level.getPlayerByUUID(killer) instanceof ServerPlayer p) {
            of.join(p);
            of.lastStruckBy = killer;
        }
        of.shape = corpse.getType();
        of.bursts(level, corpse.position(), corpse.getUUID());
    }

    /** Whether something is only a piece it carried off, which nothing else gets into. */
    public static boolean piece(Mob m) {
        return m.getPersistentData().getBooleanOr(PIECE, false);
    }

    private void bursts(ServerLevel level, Vec3 at, @Nullable UUID left) {
        this.left = left;
        host = null;
        gone = 0;
        cry(level, at, 2, 0.4f);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.PARROT_IMITATE_PHANTOM, SoundSource.HOSTILE, 2, 0.4f);
        level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y + 0.6, at.z, 50, 0.4, 0.6, 0.4, 0.2);
        out(level, at.add(0, 0.8, 0), inside);
        for (Raven r : level.getEntitiesOfClass(Raven.class, Bodies.round(at, 48))) r.scared();
        Mob next = Netzach.host(level, at, left);
        if (next == null && alive() >= LIFTS && shape != null && lifts(level, at)) return;
        settles(level);
    }

    /** So many of those inside come out. */
    private void out(ServerLevel level, Vec3 at, int n) {
        for (int k = 0; k < n; k++) {
            double a = random.nextDouble() * Math.PI * 2;
            Bird b = new Bird(Prop.put(level, this, "bird", at.add(Math.cos(a) * 0.4, random.nextDouble() * 0.5, Math.sin(a) * 0.4), (float) Math.toDegrees(a), BIRD_WIDE, BIRD_HIGH), number("bird", 10));
            b.pace = new Vec3(Math.cos(a) * 0.5, 0.35 + random.nextDouble() * 0.2, Math.sin(a) * 0.5);
            birds.add(b);
        }
        inside = Math.max(0, inside - n);
    }

    private List<Bird> living() {
        List<Bird> all = new ArrayList<>();
        for (Bird b : birds) if (b.dead < 0) all.add(b);
        return all;
    }

    /** How many of them there are, in and out. */
    public int alive() {
        return inside + living().size();
    }

    // ---- For the tests ----

    public List<Prop> flock() {
        return living().stream().map(b -> b.prop).toList();
    }

    public @Nullable UUID host() {
        return host;
    }

    public @Nullable UUID piece() {
        return piece;
    }

    public int since() {
        return since;
    }

    @Override
    public void begins(ServerLevel level) {
        if (host != null || !birds.isEmpty() || inside > 0) return;
        // Asked for by name, there has to be something for it to wear.
        Mob first = null;
        for (int k = 0; k < 3; k++) {
            Mob m = NetzachMobs.HUSK.get().create(level, EntitySpawnReason.TRIGGERED);
            if (m == null) return;
            Vec3 at = ground(level, position().add(k == 0 ? 0 : k * 12 - 18, 0, k == 0 ? 0 : -7));
            m.snapTo(at.x, at.y, at.z, getYRot(), 0);
            level.addFreshEntity(m);
            Bodies.fell(level, m, foe(level) instanceof ServerPlayer p ? p.getUUID() : UUID.randomUUID());
            if (first == null) first = m;
        }
        out(level, position().add(0, 14, 0), SEVEN);
        host = first == null ? null : first.getUUID();
    }

    @Override
    public void does(String what) {
        if (!(level() instanceof ServerLevel level)) return;
        Act to = Act.valueOf(what);
        if (to == Act.STOOPS || to == Act.SPLITS || to == Act.MOBS) {
            if (inside > 0) out(level, position().add(0, 1, 0), inside);
            if (to != Act.MOBS && body(level, piece) == null && !lifts(level, position())) return;
            carrier = null;
            free(level);
        }
        super.does(what);
    }

    // ---- What becomes of the birds ----

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        Bird hit = null;
        for (Bird b : living()) if (b.prop == what) hit = b;
        if (hit == null || act() == Act.TEARS) return false;
        if (source.getEntity() instanceof ServerPlayer p) {
            if (!Blows.fair(p)) return false;
            join(p);
            lastStruckBy = p.getUUID();
        }
        wounds(level, hit, damage);
        // Two together are caught by one swing.
        if (source.getDirectEntity() instanceof Player) {
            Bird by = null;
            for (Bird b : living()) if (b != hit && b.prop.distanceToSqr(what) < 1.7 * 1.7 && (by == null || b.prop.distanceToSqr(what) < by.prop.distanceToSqr(what))) by = b;
            if (by != null) wounds(level, by, damage);
        }
        return true;
    }

    private void wounds(ServerLevel level, Bird b, double damage) {
        b.hp -= damage;
        Vec3 at = b.prop.position().add(0, 0.4, 0);
        level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y, at.z, 6, 0.2, 0.2, 0.2, 0.05);
        if (b.hp > 0) {
            level.playSound(null, at.x, at.y, at.z, Voices.RAVEN_HURT.get(), SoundSource.HOSTILE, 1.4f, 0.6f);
            return;
        }
        if (killedLately >= 2) {
            // No more than two in two seconds, whatever it was.
            b.hp = 1;
            level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y, at.z, 16, 0.3, 0.3, 0.3, 0);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 0.7f, 0.5f);
            return;
        }
        killedLately++;
        latelyFor = 40;
        lostOne = true;
        dies(level, b);
        if (body(level, host) instanceof Mob m && act() != Act.CROSSES) Bodies.wears(m, share());
    }

    private void dies(ServerLevel level, Bird b) {
        b.dead = 0;
        b.prop.state(DIES);
        level.playSound(null, b.prop.blockPosition(), Voices.RAVEN_DEATH.get(), SoundSource.HOSTILE, 1.6f, 0.6f);
        if (b == carrier) {
            carrier = null;
            free(level);
        }
    }

    private double share() {
        return Math.min(1, alive() / (double) SEVEN);
    }

    /** A rocket hurts only what lives, by the game's own rules, and these have to be told. */
    private void rockets(ServerLevel level) {
        for (var it = rockets.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            if (!e.getKey().isRemoved()) {
                e.setValue(e.getKey().position());
                continue;
            }
            it.remove();
            Vec3 at = e.getValue();
            living().stream().filter(b -> b.prop.position().distanceTo(at) < 5.5).sorted(Comparator.comparingDouble(b -> b.prop.distanceToSqr(at))).limit(2).toList().forEach(b -> wounds(level, b, number("rocket", 10)));
        }
        if (!birds.isEmpty()) for (FireworkRocketEntity r : level.getEntitiesOfClass(FireworkRocketEntity.class, birds.getFirst().prop.getBoundingBox().inflate(16))) rockets.putIfAbsent(r, r.position());
    }

    // ---- Each tick ----

    private static @Nullable Mob body(ServerLevel level, @Nullable UUID id) {
        return id != null && level.getEntity(id) instanceof Mob m && m.isAlive() && Bodies.fair(m) ? m : null;
    }

    private Vec3 middle() {
        List<Bird> all = living();
        if (all.isEmpty()) return position();
        Vec3 sum = Vec3.ZERO;
        for (Bird b : all) sum = sum.add(b.prop.position());
        return sum.scale(1.0 / all.size());
    }

    @Override
    protected void alone(ServerLevel level) {
        // It has a body to walk about in, and goes on after whoever killed that.
    }

    @Override
    protected void fight(ServerLevel level) {
        if (waits > 0) {
            // Back with the world, a moment after what it was in.
            if (--waits > 0 || act() == Act.WEARS) return;
            out(level, position().add(0, 2, 0), inside);
            settles(level);
            return;
        }
        if (latelyFor > 0 && --latelyFor == 0) killedLately = 0;
        most = Math.max(most, SEVEN + ticks("birds_each", 2) * (fighters(level).size() - 1));
        rockets(level);
        for (Bird b : List.copyOf(birds)) if (b.dead >= 0) {
            b.prop.setPos(b.prop.getX(), b.prop.getY() - Math.min(0.5, b.dead * 0.04), b.prop.getZ());
            if (++b.dead < DEAD) continue;
            b.prop.discard();
            birds.remove(b);
        }
        if (host == null && birds.isEmpty() && inside == 0 && tickCount < 100) return;
        if (alive() == 0 && act() != Act.TEARS) act(Act.TEARS);
        switch (act()) {
            case CROSSES -> crosses(level);
            case WEARS, OPENS, PECKS -> wears(level);
            case CARRIES -> carries(level);
            case SNATCHES -> snatches(level);
            case CIRCLES -> circles(level);
            case STOOPS, SPLITS -> stoops(level);
            case MOBS -> mobs(level);
            case TEARS -> tears(level);
        }
        ruff(level);
    }

    /** What to do with nothing on: into the next, or over the piece, or that's the end of it. */
    private void settles(ServerLevel level) {
        Vec3 at = middle();
        Mob next = Netzach.host(level, at, left);
        if (next != null) {
            host = next.getUUID();
            act(Act.CROSSES);
        } else if (body(level, piece) != null) act(Act.CIRCLES);
        else act(Act.TEARS);
    }

    private void goes(Vec3 at) {
        setPos(at);
        setDeltaMovement(Vec3.ZERO);
        home(at, 0);
    }

    /** One of them, on its way somewhere. Returns how far it still is. */
    private double flies(Bird b, Vec3 to, double fast) {
        Vec3 way = to.subtract(b.prop.position());
        double d = way.length();
        Vec3 go = d < 0.01 ? Vec3.ZERO : way.scale(Math.min(fast, d * 0.4 + 0.02) / d);
        b.pace = b.pace.lerp(go, d < 1.5 ? 0.6 : 0.25);
        b.prop.setPos(b.prop.position().add(b.pace));
        if (b.pace.horizontalDistanceSqr() > 0.0004) b.prop.setYRot(net.minecraft.util.Mth.approachDegrees(b.prop.getYRot(), Zone.yaw(b.pace), 24));
        return d;
    }

    private void cry(ServerLevel level, Vec3 at, float loud, float pitch) {
        level.playSound(null, at.x, at.y, at.z, Voices.RAVEN_CRY.get(), SoundSource.HOSTILE, loud, pitch);
    }

    // ---- Into a body ----

    private void crosses(ServerLevel level) {
        goes(middle());
        Mob m = body(level, host);
        if (m == null) {
            host = null;
            settles(level);
            return;
        }
        if (since == 1) cry(level, position(), 1.6f, 0.7f);
        boolean all = true;
        Vec3 in = m.getBoundingBox().getCenter();
        int k = 0;
        for (Bird b : living()) {
            b.prop.state(FLIES);
            // They burst up and out of the last one before they go anywhere.
            double wild = tickCount * 0.35 + k++ * 1.7;
            Vec3 to = since < 10 ? b.prop.position().add(b.pace) : in.add(Math.cos(wild) * 0.7, Math.sin(wild * 1.3) * 0.5 + 0.3, Math.sin(wild) * 0.7);
            all &= flies(b, to, 0.7) < 1.8 && since >= 10;
        }
        if (!all && since < CROSS + 260 && (since < CROSS || middle().distanceTo(in) > 4)) return;
        boolean whole = !piece(m);
        enters();
        if (worn && whole) inside = Math.min(most, inside + ticks("gives", 2));
        else if (!worn) inside = Math.max(inside, SEVEN);
        worn = true;
        if (m.getUUID().equals(piece)) piece = null;
        shape = m.getType();
        Bodies.ride(level, m, share());
        eyesCd = ticks("eyes_rests", 200) / 2;
        cantReach = 0;
        act(Act.WEARS);
    }

    private void enters() {
        for (Bird b : living()) {
            b.prop.discard();
            birds.remove(b);
            inside++;
        }
    }

    private void wears(ServerLevel level) {
        Mob m = body(level, host);
        if (m == null || !Bodies.of(m).ridden()) {
            // If it was killed, what's left of it is laid down in a second, and says so. A piece leaves nothing.
            boolean dead = !(host != null && level.getEntity(host) instanceof Mob was) || piece(was);
            if (++gone < (dead ? 6 : 50)) return;
            bursts(level, position(), null);
            return;
        }
        gone = 0;
        goes(m.position());
        if (m.getTarget() instanceof ServerPlayer p) join(p);
        if (eyesCd > 0) eyesCd--;
        ServerPlayer p = foe(level);
        if (act() == Act.OPENS) {
            opens(level, m, p);
            return;
        }
        if (act() == Act.PECKS) {
            pecks(level, m, p);
            return;
        }
        if (p == null || m.isNoAi()) return;
        double d = p.distanceTo(m);
        if (tickCount % 20 == 0) {
            boolean away = up(p) >= 60 && aloft(p);
            if (!away && p.onGround() && m.onGround() && d < 24 && p.getY() - m.getY() > 2.4) {
                var path = m.getNavigation().createPath(p, 1);
                away = path == null || !path.canReach();
            }
            // In the middle of a hop, its own or theirs, there's no telling, and what it knew before stands.
            if (away || d >= 40 || p.onGround() && m.onGround()) cantReach = away && d < 40 ? cantReach + 1 : 0;
            if (cantReach >= 3 && !m.isNoGravity()) {
                Bodies.fell(level, m, p.getUUID());
                out(level, m.position().add(0, 1, 0), inside);
                host = left = null;
                dropped = m.position();
                act(Act.MOBS);
                cry(level, m.position(), 2, 0.5f);
                return;
            }
        }
        if (eyesCd > 0 || inside < 3 || d > 14 || d < 1.5 || !m.getSensing().hasLineOfSight(p)) return;
        boolean ripe = p.isBlocking() || Bodies.of(m) != null && !level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(5), o -> Bodies.fair(o) && Bodies.burning(level, o) > 0).isEmpty();
        if (ripe ? random.nextInt(10) == 0 : random.nextInt(120) == 0) act(Act.OPENS);
    }

    /** It stops, its arms fall, its head goes right back, and out come two that were never going to fit. */
    private void opens(ServerLevel level, Mob m, @Nullable ServerPlayer p) {
        m.setNoAi(true);
        m.getNavigation().stop();
        m.setXRot(-90);
        if (since == 1) level.playSound(null, m.blockPosition(), SoundEvents.PARROT_IMITATE_VEX, SoundSource.HOSTILE, 1.6f, 0.4f);
        if (since % 2 == 0) level.sendParticles(ParticleTypes.SQUID_INK, m.getX(), m.getY(0.7), m.getZ(), 3, 0.15, 0.1, 0.15, 0.03);
        if (since < OPEN) return;
        seen = p == null ? m.position() : p.position();
        out(level, new Vec3(m.getX(), m.getY(0.9), m.getZ()), Math.min(2, inside - 1));
        cry(level, m.position(), 1.6f, 0.6f);
        m.setXRot(0);
        m.setNoAi(false);
        eyesCd = ticks("eyes_rests", 200);
        act(Act.PECKS);
    }

    private void pecks(ServerLevel level, Mob m, @Nullable ServerPlayer p) {
        List<Bird> all = living();
        // Without its eyes, it hits where it last saw them.
        if (since < PECKED) {
            m.setTarget(null);
            if (m.position().distanceTo(seen) > 1.6) m.getNavigation().moveTo(seen.x, seen.y, seen.z, 1.2);
            else if (since % 16 == 0) {
                m.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
                for (ServerPlayer q : fighters(level)) if (q.distanceTo(m) < 2.2) m.doHurtTarget(level, q);
            }
        }
        for (int k = 0; k < all.size(); k++) {
            Bird b = all.get(k);
            int at = PECK + k * PECK_APART, side = k == 0 ? 1 : -1;
            if (p == null || since > at + 14) {
                b.prop.state(FLIES);
                if (since < PECKED) flies(b, m.position().add(Math.cos(tickCount * 0.12 + k * 3) * 4, 4, Math.sin(tickCount * 0.12 + k * 3) * 4), 0.5);
                else if (flies(b, m.getBoundingBox().getCenter(), 0.6) < 1.2 || since > PECKED + 60) {
                    b.prop.discard();
                    birds.remove(b);
                    inside++;
                }
                continue;
            }
            Vec3 back = Vec3.directionFromRotation(0, p.getYRot()).scale(-1), beside = new Vec3(-back.z, 0, back.x).scale(side), mid = p.position().add(0, 0.9, 0);
            if (since < at - 6) {
                // Wide, and round behind.
                double t = since / (double) (at - 6);
                flies(b, mid.add(beside.scale(5.5 * (1 - t * 0.6))).add(back.scale(5 * t)).add(0, 1.2, 0), 0.6);
                continue;
            }
            b.prop.state(DIVES);
            if (since == at - 6) level.playSound(null, b.prop.blockPosition(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 1, 1.4f);
            if (since <= at) flies(b, mid, 0.95);
            else b.prop.setPos(b.prop.position().add(b.pace));
            if (since >= at - 1 && since < at + 4 && b.prop.count == 0 && b.prop.position().distanceTo(p.position()) < 1.9) {
                peck(level, p, b.prop.position(), number("peck", 2));
                b.pace = b.pace.add(0, 0.3, 0);
                // That one has had its turn.
                b.prop.count = 1;
            }
        }
        if (since >= PECKED && all.isEmpty()) {
            for (Bird b : birds) b.prop.count = 0;
            act(Act.WEARS);
        }
    }

    /** A blow from one of them, which a shield stops if it's turned the right way. */
    private void peck(ServerLevel level, ServerPlayer p, Vec3 from, double hearts) {
        if (guards(p, from)) {
            level.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 1, 1);
            return;
        }
        again();
        hit(level, p, hearts, false);
    }

    private static boolean guards(ServerPlayer p, Vec3 from) {
        return p.isBlocking() && Vec3.directionFromRotation(0, p.getYRot()).dot(from.subtract(p.position()).multiply(1, 0, 1).normalize()) > 0;
    }

    // ---- Off with a piece ----

    /** One takes a piece of what they were in. Returns whether there was anything to take. */
    private boolean lifts(ServerLevel level, Vec3 at) {
        if (shape == null) shape = NetzachMobs.HUSK.get();
        if (!(shape.create(level, EntitySpawnReason.CONVERSION) instanceof Mob m) || living().isEmpty()) return false;
        m.snapTo(at.x, at.y + 0.5, at.z, random.nextFloat() * 360, 0);
        m.getPersistentData().putBoolean(PIECE, true);
        m.setCanPickUpLoot(false);
        if (m.getAttribute(Attributes.SCALE) != null) m.getAttribute(Attributes.SCALE).setBaseValue(number("piece_size", 0.6));
        for (var what : List.of(Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE)) if (m.getAttribute(what) != null) m.getAttribute(what).setBaseValue(m.getAttribute(what).getBaseValue() * number("piece", 1 / 3.0));
        m.setHealth(m.getMaxHealth());
        level.addFreshEntity(m);
        Bodies.fell(level, m, lastStruckBy == null ? UUID.randomUUID() : lastStruckBy);
        piece = m.getUUID();
        carrier = living().getFirst();
        carries(level, m);
        return true;
    }

    /** Twelve to sixteen blocks off, on ground of some kind. */
    private void carries(ServerLevel level, Mob m) {
        Vec3 from = m.position(), best = null;
        for (int k = 0; k < 24; k++) {
            double a = random.nextDouble() * Math.PI * 2, r = 12 + random.nextDouble() * 4;
            Vec3 to = from.add(Math.cos(a) * r, 2, Math.sin(a) * r), g = ground(level, to);
            if (g == to || Math.abs(g.y - from.y) > 9 || !level.isEmptyBlock(net.minecraft.core.BlockPos.containing(g.x, g.y + 0.1, g.z)) || darktorch.abyss.AbyssRules.ready(level, net.minecraft.core.BlockPos.containing(g)) && Netzach.quiet(level, g)) continue;
            best = g;
            break;
        }
        carriedFrom = from;
        carriedTo = best == null ? ground(level, from) : best;
        m.setNoGravity(true);
        act(Act.CARRIES);
    }

    /** Whatever was being carried comes down. */
    private void free(ServerLevel level) {
        if (body(level, piece) instanceof Mob m) m.setNoGravity(false);
    }

    private void carries(ServerLevel level) {
        goes(middle());
        Mob m = body(level, piece);
        if (m == null || carrier == null || carrier.dead >= 0) {
            free(level);
            carrier = null;
            settles(level);
            return;
        }
        double t = Math.min(1, since / (double) CARRY);
        Vec3 at = carriedFrom.lerp(carriedTo, t).add(0, Math.sin(Math.PI * t) * 2.6 + (1 - t) * 0.2, 0);
        m.setPos(at);
        carrier.prop.state(HOLDS);
        carrier.prop.setPos(at.add(0, m.getBbHeight() + 0.1, 0));
        carrier.prop.setYRot(Zone.yaw(carriedTo.subtract(carriedFrom)));
        // Slow and heavy, and to be followed by ear.
        if (since % 9 == 1) level.playSound(null, m.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 1.2f, 0.9f);
        rings(level, m.position(), carrier, 6);
        if (since < CARRY) return;
        free(level);
        carrier.prop.state(FLIES);
        carrier.pace = new Vec3(0, 0.5, 0);
        carrier = null;
        level.playSound(null, m.blockPosition(), SoundEvents.SLIME_BLOCK_FALL, SoundSource.HOSTILE, 1.4f, 0.6f);
        act(Act.CIRCLES);
    }

    /** Somebody has a flame to it, and there are enough of them to do something about that. */
    private void snatches(ServerLevel level) {
        goes(middle());
        Mob m = body(level, piece);
        if (m == null) {
            settles(level);
            return;
        }
        if (carrier == null || carrier.dead >= 0) {
            if (alive() < LIFTS) {
                act(Act.CIRCLES);
                return;
            }
            carrier = living().stream().min(Comparator.comparingDouble(b -> b.prop.distanceToSqr(m))).orElseThrow();
            since = 1;
        }
        rings(level, m.position(), carrier, UP);
        carrier.prop.state(DIVES);
        if (since == 1) cry(level, carrier.prop.position(), 2, 0.8f);
        double d = flies(carrier, m.position().add(0, m.getBbHeight() + 0.1, 0), 0.9);
        if (since < SNATCH || d > 1.2 && since < SNATCH * 2) return;
        carries(level, m);
    }

    /** All but one of them, in a ring so high over a place. */
    private void rings(ServerLevel level, Vec3 at, @Nullable Bird but, double up) {
        List<Bird> all = living();
        for (int k = 0; k < all.size(); k++) {
            Bird b = all.get(k);
            if (b == but) continue;
            double a = tickCount * 0.09 + Math.PI * 2 * k / all.size(), r = 4 + k % 3;
            b.prop.state(FLIES);
            flies(b, at.add(Math.cos(a) * r, up + Math.sin(a * 2 + k) * 0.6, Math.sin(a) * r), 0.55);
        }
        if (tickCount % 34 == 0 && !all.isEmpty()) cry(level, all.get(random.nextInt(all.size())).prop.position(), 1.1f, 0.6f + random.nextFloat() * 0.2f);
    }

    /** Whether the piece still lies there. If not, whatever comes next has been seen to. */
    private boolean lies(ServerLevel level) {
        Mob m = body(level, piece);
        if (m == null) {
            for (Bird b : living()) b.prop.state(FLIES);
            settles(level);
            return false;
        }
        // It's getting up, or something better has turned up nearer.
        if (Bodies.of(m).does() != Bodies.Does.LIES) {
            host = piece;
            act(Act.CROSSES);
            return false;
        }
        if (Bodies.burning(level, m) >= SNATCHED_AT && living().size() >= LIFTS) {
            carrier = null;
            act(Act.SNATCHES);
            return false;
        }
        return true;
    }

    private void circles(ServerLevel level) {
        if (!lies(level)) return;
        Mob m = body(level, piece);
        goes(m.position());
        if (since % 20 == 0 && Netzach.host(level, m.position(), left) != null) {
            settles(level);
            return;
        }
        rings(level, m.position(), null, UP);
        if (since < (form() == 0 ? 30 : WHEEL) || near(level, m.position()) == null) return;
        form(1);
        boolean two = lostOne && living().size() >= 2;
        lostOne = false;
        act(two ? Act.SPLITS : Act.STOOPS);
    }

    /** Whoever's nearest the piece. */
    private @Nullable ServerPlayer near(ServerLevel level, Vec3 at) {
        return fighters(level).stream().filter(p -> p.position().distanceTo(at) < 32).min(Comparator.comparingDouble(p -> p.distanceToSqr(at))).orElse(null);
    }

    /** They draw together into a ball, and go through where somebody was standing. In two, it's a smaller one from each side. */
    private void stoops(ServerLevel level) {
        if (!lies(level)) return;
        Vec3 over = body(level, piece).position();
        goes(over);
        ServerPlayer p = near(level, over);
        boolean two = act() == Act.SPLITS;
        List<Bird> all = living();
        if (since == 1) {
            ball = over.add(0, UP, 0);
            spot = spot2 = p == null ? over : p.position();
        }
        // Seven caws that come together into one, or into two.
        if (since < STOOP && since % 3 == 1) cry(level, ball, 1.8f, (two && since % 2 == 0 ? 0.75f : 0.5f) + (STOOP - since) * 0.02f);
        if (since == LOCK) {
            if (p != null) spot = p.position();
            lane(level, ball, spot, two ? 2 : 3, STOOP - LOCK + PASS / 2);
        }
        if (two && since == LOCK + SPLIT_APART) {
            if (p != null) spot2 = p.position();
            lane(level, ball, spot2, 2, STOOP - LOCK + PASS / 2);
        }
        if (since == STOOP || two && since == STOOP + SPLIT_APART) {
            again();
            level.playSound(null, ball.x, ball.y, ball.z, SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 2.4f, 0.6f);
        }
        for (int k = 0; k < all.size(); k++) {
            Bird b = all.get(k);
            int half = two ? k % 2 : 0, from = STOOP + half * SPLIT_APART;
            Vec3 to = half == 0 ? spot : spot2, side = side(ball, to);
            double a = tickCount * 0.7 + k * 2.4, wide = since < STOOP ? 1.6 - since * 0.03 : 0.9;
            Vec3 in = new Vec3(Math.cos(a) * wide, Math.sin(a * 1.3) * wide * 0.7, Math.sin(a) * wide), at = ball;
            // By half a second it can be seen to be two.
            if (two && since < from) at = at.add(new Vec3(1, 0, 0).scale((half == 0 ? 1 : -1) * Math.min(2.4, since * 0.24)));
            if (since < from) {
                b.prop.state(FLIES);
                flies(b, at.add(in), 0.8);
                continue;
            }
            int t = since - from;
            if (t > PASS) {
                b.prop.state(FLIES);
                flies(b, over.add(Math.cos(a * 0.2) * 5, UP, Math.sin(a * 0.2) * 5), 0.6);
                continue;
            }
            b.prop.state(DIVES);
            // Down through the spot, and up again as far on the other side.
            double g = t / (double) PASS;
            Vec3 low = to.add(0, 1, 0), far = low.add(side.scale(9)).add(0, 6, 0);
            Vec3 path = g < 0.5 ? at(ball, low, g * 2) : at(low, far, g * 2 - 1);
            b.pace = path.add(in.scale(0.8)).subtract(b.prop.position()).scale(0.8);
            b.prop.setPos(b.prop.position().add(b.pace));
            b.prop.setYRot(Zone.yaw(side));
            if (g >= 0.3 && g <= 0.8) for (ServerPlayer q : level.players()) if (Blows.fair(q) && q.getBoundingBox().getCenter().distanceTo(path) < (two ? 1.6 : 2.1)) {
                if (guards(q, q.position().subtract(side))) {
                    if (t == PASS / 2) level.playSound(null, q.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 1, 0.8f);
                } else if (hit(level, q, number(two ? "split" : "stoop", two ? 2 : 4), false)) Blows.push(q, side, 0.6, 0.3);
            }
        }
        if (since >= STOOP + (two ? SPLIT_APART : 0) + PASS + 10) act(Act.CIRCLES);
    }

    private static Vec3 at(Vec3 a, Vec3 b, double t) {
        return a.lerp(b, t);
    }

    private static Vec3 side(Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from).multiply(1, 0, 1);
        return d.length() < 0.3 ? new Vec3(0, 0, 1) : d.normalize();
    }

    private void lane(ServerLevel level, Vec3 from, Vec3 to, double wide, int ticks) {
        Vec3 s = side(from, to);
        mark(level, Zone.lane(to.subtract(s.scale(4)), Zone.yaw(s), 8, wide), ticks);
    }

    // ---- With nothing on ----

    /** After somebody it can't get to on foot: each that reaches them hangs on, until they come down. */
    private void mobs(ServerLevel level) {
        goes(middle());
        ServerPlayer p = foe(level);
        downFor = since > 1 && p != null && p.onGround() && !perched(level, p) ? downFor + 1 : 0;
        if (p == null || downFor > 10 || since > 600) {
            for (Bird b : living()) b.prop.state(FLIES);
            left = null;
            settles(level);
            return;
        }
        int on = 0;
        List<Bird> all = living();
        for (int k = 0; k < all.size(); k++) {
            Bird b = all.get(k);
            // Round their back and shoulders, where it isn't in the way of what they look at.
            double a = Math.toRadians(p.getYRot()) + Math.PI + (k - (all.size() - 1) / 2.0) * 0.5;
            Vec3 at = p.position().add(-Math.sin(a) * 0.55, 0.35 + k % 3 * 0.45, Math.cos(a) * 0.55);
            if (b.prop.state() == CLINGS) {
                b.prop.setPos(at);
                b.prop.setYRot((float) Math.toDegrees(a) + 180);
                on++;
            } else if (flies(b, at, 1.15) < 1.4 && since > 10) {
                b.prop.state(CLINGS);
                cry(level, at, 1.2f, 0.8f);
            }
        }
        if (on == 0) return;
        if (since % 20 == 0) {
            again();
            hit(level, p, Math.min(number("cling_most", 1), on * number("cling", 0.5)), false);
        }
        if (since % 5 == 0 && !p.onGround()) {
            Vec3 v = p.getKnownMovement();
            double keeps = 1 - Math.min(1, on / (double) SEVEN) * 0.5;
            p.setDeltaMovement(v.x * keeps, Math.min(v.y * keeps, 0.1) - 0.03 * on, v.z * keeps);
            p.syncVelocity = true;
        }
    }

    /** Where it last left a body that couldn't get to somebody. */
    private @Nullable Vec3 dropped;

    /** Whether they stand on something that a body on foot couldn't climb: one that's there now, or the one it left to come up here, from as far off as it gives up on one. */
    private boolean perched(ServerLevel level, ServerPlayer p) {
        if (dropped != null && over(p, dropped, 24)) return true;
        Mob m = Netzach.host(level, p.position(), null);
        return m != null && over(p, m.position(), 10);
    }

    private static boolean over(ServerPlayer p, Vec3 foot, double near) {
        return p.getY() - foot.y > 2.4 && p.position().subtract(foot).horizontalDistance() < near;
    }

    // ---- The end of it ----

    private void tears(ServerLevel level) {
        goes(position());
        host = null;
        List<Bird> all = living();
        if (since == 1) cry(level, position(), 3, 0.4f);
        for (int k = 0; k < all.size(); k++) {
            double a = tickCount * 0.5 + Math.PI * 2 * k / all.size(), r = Math.max(0.4, 4 - since * 0.07);
            all.get(k).prop.state(FLIES);
            flies(all.get(k), position().add(Math.cos(a) * r, 3 + Math.sin(a * 2) * 0.5, Math.sin(a) * r), 0.8);
        }
        if (since % 5 == 0) level.sendParticles(ParticleTypes.SQUID_INK, getX(), getY() + 3, getZ(), 10, 0.8, 0.6, 0.8, 0.08);
        if (since > 14 && since % 6 == 0 && !all.isEmpty()) dies(level, all.getFirst());
        if (since < TEAR + DEAD) return;
        // It comes as often as bodies are left for it, but nobody has anything of it twice in a day.
        List<ServerPlayer> owed = fighters(level).stream().filter(p -> Lairs.Ledger.of(level).get("unkindness/" + p.getUUID()) <= System.currentTimeMillis()).toList();
        if (!owed.isEmpty()) spills(level, "netzach_unkindness", position().add(0, 0.6, 0), 1);
        for (ServerPlayer p : owed) Lairs.Ledger.of(level).gone("unkindness/" + p.getUUID(), System.currentTimeMillis() + 24L * 60 * 60 * 1000);
        beaten(level);
        discard();
    }

    // ---- What shows of it on a body ----

    private void ruff(ServerLevel level) {
        Mob m = body(level, host);
        boolean on = m != null && Bodies.of(m).does() == Bodies.Does.WALKS && (act() == Act.WEARS || act() == Act.OPENS || act() == Act.PECKS);
        if (!on) {
            if (ruff != null) ruff.discard();
            ruff = null;
            return;
        }
        if (ruff == null || ruff.isRemoved()) {
            ruff = Prop.put(level, this, "ruff", m.position(), m.yBodyRot, 0.1, 0.1);
            ruff.ties(m);
        }
        ruff.setPos(m.position());
        ruff.setYRot(m.yBodyRot);
        // How tall and how wide it is, and whether it stands upright.
        ruff.state(Math.min(127, (int) (m.getBbHeight() * 16)) | Math.min(63, (int) (m.getBbWidth() * 16)) << 7 | (m.getBbHeight() > m.getBbWidth() * 2.4 ? 1 << 13 : 0));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Birds", alive());
        out.putBoolean("Worn", worn);
        out.putBoolean("In", act() == Act.WEARS || act() == Act.OPENS || act() == Act.PECKS);
        if (host != null) out.store("Host", UUIDUtil.CODEC, host);
        if (left != null) out.store("LeftBody", UUIDUtil.CODEC, left);
        if (piece != null) out.store("Piece", UUIDUtil.CODEC, piece);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        inside = in.getIntOr("Birds", 0);
        worn = in.getBooleanOr("Worn", false);
        host = in.read("Host", UUIDUtil.CODEC).orElse(null);
        left = in.read("LeftBody", UUIDUtil.CODEC).orElse(null);
        piece = in.read("Piece", UUIDUtil.CODEC).orElse(null);
        waits = 40;
        if (in.getBooleanOr("In", false)) act(Act.WEARS);
    }
}
