package darktorch.fight;

import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * One of the serpents at the Chained Dragon's shoulders. Its head is a thing of its own that goes where it likes on fifty blocks of neck, and
 * from its collar trails twenty blocks of chain. Where that's fast to a ring, it can't go past the end of it.
 */
final class DragonWorm {
    /** The head's state on the screen is the number of one of these. */
    enum Does { WEAVES, REARS, LUNGES, TESTS, SWEEPS, SNATCHES, JAWS, WORRIES, RECOILS, CRASHED, PINNED }

    private static final double REACH = 50;

    final ChainedDragon king;
    /** 1 on his left, and -1 on his right. */
    final int side;
    private Does does = Does.WEAVES;
    private int t, bored, drops;
    private @Nullable Prop head;
    private final List<Prop> neck = new ArrayList<>();
    @Nullable Prop end, ring, links, stake;
    /** Who has the end of its chain. */
    @Nullable UUID by;
    int notch;
    private @Nullable UUID prey;
    private Vec3 aim = Vec3.ZERO, from = Vec3.ZERO, to = Vec3.ZERO, pin = Vec3.ZERO;
    private boolean held;
    private int sweepSide, sweepStep, sweepWay;
    private @Nullable Seat jaws;

    DragonWorm(ChainedDragon king, int side) {
        this.king = king;
        this.side = side;
    }

    boolean is(Does what) {
        return does == what;
    }

    boolean busy() {
        return does == Does.REARS || does == Does.LUNGES || does == Does.TESTS || does == Does.SWEEPS || does == Does.SNATCHES || does == Does.JAWS || does == Does.CRASHED;
    }

    boolean free() {
        return does == Does.WEAVES || does == Does.WORRIES;
    }

    Prop prop() {
        return head;
    }

    Vec3 head() {
        return head == null ? king.position() : head.position();
    }

    Vec3 pin() {
        return pin;
    }

    boolean has(Prop what) {
        return what == head || neck.contains(what);
    }

    private void now(Does to) {
        does = to;
        t = 0;
        held = false;
        head.state(to.ordinal());
        king.arm(side, to == Does.REARS || to == Does.LUNGES);
    }

    void begins(Does what, ServerPlayer p) {
        if (head == null) return;
        prey = p.getUUID();
        aim = p.position();
        if (what == Does.SWEEPS) {
            sweepSide = king.side(aim);
            sweepStep = Math.clamp(king.step(aim), 0, 2);
            sweepWay = king.getRandom().nextBoolean() ? 1 : -1;
        }
        now(what);
    }

    private Vec3 shoulder() {
        return king.position().add(ChainedDragon.shoulder(king.yBodyRot, side, king.act() == ChainedDragon.Act.HELD));
    }

    private int three(ServerLevel level) {
        return king.fighters(level).size() >= 3 ? 80 : 100;
    }

    // ---- Each tick ----

    void tick(ServerLevel level, boolean loose) {
        if (head == null || head.isRemoved()) {
            head = Prop.put(level, king, "worm", king.position().add(side * 6, 8, 0), 0, 2.6, 2.4);
            for (int k = 0; k < 5; k++) neck.add(Prop.put(level, king, "neck", head.position(), 0, 2.4, 2.4));
            end = Prop.put(level, king, "end", king.place(side > 0 ? 1 : 3, 0, 17, ChainedDragon.HIGH[0]), 0, 0.9, 0.7);
            head.side(side);
            head.ties(end);
        }
        t++;
        ServerPlayer p = prey == null ? null : (ServerPlayer) level.getPlayerByUUID(prey);
        if (p != null && !Blows.fair(p)) p = null;
        switch (does) {
            case WEAVES -> weaves(level, loose);
            case REARS, TESTS -> {
                boolean test = does == Does.TESTS;
                if (p != null && t < 14) aim = p.position();
                Vec3 in = aim.subtract(king.home()).multiply(1, 0, 1).normalize().scale(-1);
                Vec3 at = aim.add(in.scale(10)).add(0, 7, 0);
                goes(at, 1.4);
                faces(aim, 14);
                if (t == 4) sound(level, SoundEvents.RAVAGER_ATTACK, 3, 0.5f);
                if (t == 14) {
                    Vec3 way = aim.subtract(head()).multiply(1, 0, 1).normalize();
                    if (test) king.mark(level, Zone.lane(floor(aim.subtract(way.scale(8))), Zone.yaw(way), 4, 3), 10);
                    else king.mark(level, Zone.lane(floor(aim.subtract(way.scale(5))), Zone.yaw(way), 8.5, 3), 14);
                }
                if (t < 24) return;
                from = head();
                Vec3 way = aim.subtract(from).multiply(1, 0, 1).normalize();
                to = floor(test ? aim.subtract(way.scale(6)) : aim.add(way.scale(3))).add(0, 0.8, 0);
                now(Does.LUNGES);
                boolean past = ring != null && flat(to, ring.position()) > ChainedDragon.CHAIN;
                // Whoever's a long way past the end of it only sees it fall short.
                held = past && !test && flat(aim, ring.position()) < 34;
                king.again();
                if (past) to = floor(stops(from, to)).add(0, 0.3, 0);
                sound(level, SoundEvents.PHANTOM_BITE, 3, 0.5f);
            }
            case LUNGES -> {
                Vec3 was = head();
                double x = Math.min(1, t / 7.0);
                put(from.lerp(to, x));
                faces(to.add(to.subtract(from)), 90);
                for (ServerPlayer q : level.players()) if (Blows.fair(q) && near(q, was, head()) < 1.9) {
                    boolean landed = king.hit(level, q, king.number("lunge", 5), true);
                    if (landed || q.isBlocking()) Blows.push(q, to.subtract(from), 1.1, 0.25);
                }
                if (t < 7) return;
                if (held) {
                    falls(level, to);
                    return;
                }
                if (t >= 16) now(Does.WEAVES);
            }
            case SWEEPS -> {
                double half = ChainedDragon.LAKE + (sweepStep + 0.5) * ChainedDragon.WIDE, out = half + 0.5;
                Zone zone = king.strip(sweepStep, sweepSide);
                if (t == 1) {
                    king.mark(level, zone, 54);
                    sound(level, SoundEvents.GRINDSTONE_USE, 3, 0.4f);
                }
                if (t < 50) {
                    goes(king.place(sweepSide, -half * sweepWay, out, ChainedDragon.HIGH[sweepStep] + 1.2), 1.4);
                    faces(king.place(sweepSide, half * sweepWay, out, ChainedDragon.HIGH[sweepStep] + 1), 10);
                    if (t % 15 == 0) sound(level, SoundEvents.GRINDSTONE_USE, 2, 0.5f);
                    return;
                }
                double x = Math.min(1, (t - 50) / 14.0), along = (-half + 2 * half * x) * sweepWay;
                put(king.place(sweepSide, along, out, ChainedDragon.HIGH[sweepStep] + 0.9));
                if (t == 50) king.again();
                for (ServerPlayer q : level.players()) if (Blows.fair(q) && zone.holds(q) && head().distanceTo(q.position()) < 4 && king.hit(level, q, king.number("sweep", 4), false)) Blows.push(q, ChainedDragon.at(sweepSide, 0, -1, 0), 1.4, 0.35);
                if (t >= 70) now(Does.WEAVES);
            }
            case SNATCHES -> {
                if (p == null || !Fight.aloft(p)) {
                    now(Does.WEAVES);
                    return;
                }
                Vec3 off = p.position().subtract(head());
                goes(t < 20 ? p.position().subtract(off.multiply(1, 0, 1).normalize().scale(7)) : p.position(), t < 20 ? 1.6 : 2.4);
                faces(p.position(), 20);
                if (t == 3) sound(level, SoundEvents.RAVAGER_ROAR, 3, 0.6f);
                if (t > 20 && head().distanceTo(p.position()) < 3) {
                    jaws = Seat.take(level, king, p, head(), "jaws");
                    now(Does.JAWS);
                } else if (t > 40) now(Does.WEAVES);
            }
            case JAWS -> {
                if (jaws == null || jaws.isRemoved()) {
                    now(Does.RECOILS);
                    return;
                }
                Vec3 down = king.place(king.side(head()), 0, 17.5, ChainedDragon.HIGH[0] + 1.5);
                if (t > 14) goes(down, 2.2);
                jaws.setPos(head().x, head().y - 0.6, head().z);
                if (t < 20 || head().distanceTo(down) > 2.5 && t < 60) return;
                ServerPlayer q = jaws.drops();
                jaws = null;
                king.again();
                if (q != null) king.hit(level, q, king.number("snatch", 3), false);
                now(Does.WEAVES);
            }
            case WORRIES -> {
                if (ring == null) {
                    now(Does.WEAVES);
                    return;
                }
                goes(ring.position().add(ChainedDragon.at(ring.until, 0, -2, 0)), 0.8);
                faces(ring.position(), 12);
                if (head().distanceTo(ring.position()) > 5) t = Math.min(t, 1);
                if (t % 16 == 0) level.playSound(null, ring.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 2, 0.6f);
                // It would rather have somebody to eat.
                if (t > 20 && !king.fighters(level).isEmpty() && king.fighters(level).stream().anyMatch(q -> flat(q.position(), ring.position()) < 14)) now(Does.WEAVES);
                else if (t >= king.ticks("worry", 120)) {
                    ring = null;
                    level.playSound(null, head.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 3, 0.6f);
                    now(Does.WEAVES);
                }
            }
            case RECOILS -> {
                goes(shoulder().add(king.way().scale(4)).add(0, 9, 0), 1.2);
                if (t >= 40) now(Does.WEAVES);
            }
            case CRASHED -> {
                if (links == null || links.isRemoved()) links = Prop.put(level, king, "links", floor(inward(pin, 2.8)), 0, 1.8, 1.2);
                head.setXRot(0);
                if (t < three(level)) return;
                letsGo();
            }
            case PINNED -> pins(level);
        }
        if (does != Does.PINNED && does != Does.CRASHED) leash();
        chain(level);
        parts();
    }

    private void weaves(ServerLevel level, boolean loose) {
        double a = (king.tickCount + side * 40) * 0.05;
        Vec3 at = shoulder().add(king.way().scale(8 + 2 * Math.sin(a))).add(king.way().cross(new Vec3(0, 1, 0)).scale(-side * (4 + 2 * Math.cos(a * 0.7)))).add(0, 2 * Math.sin(a * 1.3), 0);
        ServerPlayer p = by == null ? king.foe(level) : (ServerPlayer) level.getPlayerByUUID(by);
        if (p != null && loose) {
            // It keeps close to whoever has its chain.
            Vec3 in = king.home().subtract(p.position()).multiply(1, 0, 1).normalize();
            if (by != null) at = p.position().add(in.scale(11)).add(0, 7 + Math.sin(a), 0);
            faces(p.position(), 6);
        } else faces(at.add(king.way().scale(5)), 6);
        goes(at, 0.7);
        if (ring == null || !loose) {
            bored = 0;
            return;
        }
        boolean food = king.fighters(level).stream().anyMatch(q -> flat(q.position(), ring.position()) < 34 && king.step(q.position()) < 3);
        bored = food ? 0 : bored + 1;
        if (bored > 60) now(Does.WORRIES);
    }

    // ---- Its chain ----

    /** Where a lunge that goes past the end of the chain stops. */
    private Vec3 stops(Vec3 from, Vec3 to) {
        Vec3 best = ring.position().add(from.subtract(ring.position()).multiply(1, 0, 1).normalize().scale(ChainedDragon.CHAIN - 0.5));
        for (int k = 0; k <= 40; k++) {
            Vec3 at = from.lerp(to, k / 40.0);
            if (flat(at, ring.position()) <= ChainedDragon.CHAIN) best = at;
        }
        // Never in the lake.
        Vec3 off = best.subtract(king.home());
        double far = ChainedDragon.far(off), least = ChainedDragon.LAKE + 2;
        return far >= least ? best : king.home().add(off.scale(least / Math.max(1, far)));
    }

    /** It's down, at the end of its chain. */
    void falls(ServerLevel level, Vec3 at) {
        if (head == null) tick(level, false);
        pin = floor(at);
        put(pin.add(0, 0.2, 0));
        now(Does.CRASHED);
        sound(level, SoundEvents.ANVIL_LAND, 4, 0.4f);
        Blows.ripple(level, pin, 4, 0.4);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pin.x, pin.y + 0.5, pin.z, 20, 1.5, 0.3, 1.5, 0.03);
    }

    void pinned(ServerLevel level) {
        Vec3 at = links != null ? links.position() : floor(inward(pin, 2.8));
        if (links != null) links.discard();
        links = null;
        now(Does.PINNED);
        stake = Prop.put(level, king, "stake", at, 0, 0.9, 1.6);
        notch = 0;
        sound(level, SoundEvents.IRON_DOOR_CLOSE, 4, 0.4f);
    }

    void notches(int to) {
        notch = Math.clamp(to, 0, 3);
        if (stake == null) return;
        stake.state(notch);
        if (to > 0 && king.level() instanceof ServerLevel l) l.playSound(null, stake.blockPosition(), SoundEvents.CHAIN_STEP, SoundSource.HOSTILE, 3, 0.5f);
    }

    /** The stake's out, and it has its head again. */
    void frees(ServerLevel level) {
        king.stakes.remove(this);
        if (stake != null) stake.discard();
        stake = null;
        ring = null;
        notch = 0;
        now(Does.RECOILS);
        sound(level, SoundEvents.CHAIN_BREAK, 4, 0.4f);
        sound(level, SoundEvents.RAVAGER_ROAR, 4, 0.5f);
    }

    /** The hold has been lost. */
    private void letsGo() {
        if (links != null) links.discard();
        links = null;
        now(Does.RECOILS);
    }

    boolean lifted(ServerLevel level, ServerPlayer p) {
        if (by != null || ring != null || does == Does.PINNED) return true;
        for (DragonWorm w : king.worms) if (p.getUUID().equals(w.by)) return true;
        by = p.getUUID();
        drops = 0;
        level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2, 0.8f);
        return true;
    }

    void hooked(Prop to) {
        ring = to;
        by = null;
        bored = 0;
    }

    private void chain(ServerLevel level) {
        if (ring != null) {
            end.setPos(ring.position());
            return;
        }
        ServerPlayer p = by == null ? null : (ServerPlayer) level.getPlayerByUUID(by);
        if (p == null) {
            by = null;
            // It drags after it.
            if (end.position().distanceTo(head()) > ChainedDragon.CHAIN) end.setPos(floor(end.position().add(head().subtract(end.position()).multiply(1, 0, 1).normalize().scale(0.8))));
            Vec3 off = end.position().subtract(king.home());
            double far = ChainedDragon.far(off);
            // Its end is always somewhere that somebody can get at.
            if (far < ChainedDragon.LAKE + 2) {
                Vec3 out = far < 1 ? ChainedDragon.at(side > 0 ? 1 : 3, 0, 1, 0) : off.multiply(1, 0, 1).scale(1 / far);
                end.setPos(floor(king.home().add(out.scale(ChainedDragon.LAKE + 2))));
            }
            return;
        }
        ChainedDragon.burdens(p);
        end.setPos(p.getX(), p.getY() + 0.7, p.getZ());
        drops = p.isShiftKeyDown() ? drops + 1 : 0;
        boolean torn = p.position().distanceTo(head()) > ChainedDragon.CHAIN + 1.5 && t > 10;
        if (drops <= 4 && !torn && Blows.fair(p) && !p.isRemoved()) return;
        by = null;
        end.setPos(floor(p.position()));
        level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_FALL, SoundSource.HOSTILE, 2, 0.6f);
    }

    /** No further than its neck, nor than its chain. */
    private void leash() {
        Vec3 at = head();
        if (ring != null && at.distanceTo(ring.position()) > ChainedDragon.CHAIN + 1) at = ring.position().add(at.subtract(ring.position()).normalize().scale(ChainedDragon.CHAIN + 1));
        Vec3 s = shoulder();
        if (at.distanceTo(s) > REACH) at = s.add(at.subtract(s).normalize().scale(REACH));
        head.setPos(at);
    }

    // ---- Struck, and pinned ----

    void struck(ServerLevel level, ServerPlayer p) {
        if (does == Does.RECOILS) return;
        if (does == Does.JAWS && jaws != null) {
            jaws.drops();
            jaws = null;
        }
        king.wound(level, () -> head == null ? king.position() : ChainedDragon.neck(shoulder(), head(), head.getLookAngle(), 0.85));
        if (does == Does.PINNED) return;
        if (does == Does.CRASHED) letsGo();
        else now(Does.RECOILS);
    }

    private void pins(ServerLevel level) {
        double a = king.tickCount * 0.12;
        put(pin.add(Math.sin(a) * 0.5, 0.2 + 0.2 * Math.abs(Math.sin(a * 2)), Math.cos(a) * 0.5));
        if (stake == null) return;
        ServerPlayer p = king.foe(level);
        if (p != null) faces(p.position(), 5);
        int beat = t % 70;
        Zone zone = Zone.disc(stake.position(), 5);
        boolean near = king.fighters(level).stream().anyMatch(zone::holds);
        if (beat == 44) {
            held = near;
            if (near) king.mark(level, zone, 22);
        }
        if (beat != 66 || !held) return;
        held = false;
        sound(level, SoundEvents.PHANTOM_BITE, 3, 0.5f);
        king.again();
        king.strike(level, zone, king.number("bite", 3), true, 0.8, 0.3);
    }

    // ---- Small things ----

    private void goes(Vec3 at, double pace) {
        Vec3 left = at.subtract(head());
        put(left.length() <= pace ? at : head().add(left.normalize().scale(pace)));
    }

    private void put(Vec3 at) {
        // Not under any of the steps.
        double low = king.floorAt(at) + 0.1;
        head.setPos(at.x, Math.max(at.y, low), at.z);
    }

    private void faces(Vec3 at, float most) {
        Vec3 way = at.subtract(head());
        if (way.lengthSqr() < 0.1) return;
        head.setYRot(net.minecraft.util.Mth.approachDegrees(head.getYRot(), Zone.yaw(way), most));
        head.setXRot(net.minecraft.util.Mth.approachDegrees(head.getXRot(), (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())), most));
    }

    private void parts() {
        Vec3 s = shoulder(), way = head.getLookAngle();
        for (int k = 0; k < neck.size(); k++) {
            Vec3 at = ChainedDragon.neck(s, head(), way, 0.35 + 0.13 * k);
            neck.get(k).setPos(at.x, at.y - 1.2, at.z);
        }
    }

    private Vec3 floor(Vec3 at) {
        return new Vec3(at.x, king.floorAt(at), at.z);
    }

    /** Back along the chain from where its head lies. */
    private Vec3 inward(Vec3 at, double by) {
        Vec3 to = (ring != null ? ring.position() : king.home()).subtract(at).multiply(1, 0, 1);
        Vec3 there = at.add(to.normalize().scale(by));
        return ChainedDragon.far(there.subtract(king.home())) < ChainedDragon.LAKE + 1.5 ? at.subtract(to.normalize().scale(-0.1)).add(at.subtract(king.home()).multiply(1, 0, 1).normalize().scale(by)) : there;
    }

    private static double flat(Vec3 a, Vec3 b) {
        return a.subtract(b).horizontalDistance();
    }

    private static double near(Entity e, Vec3 a, Vec3 b) {
        Vec3 p = e.position().add(0, e.getBbHeight() / 2, 0), ab = b.subtract(a);
        double x = ab.lengthSqr() < 0.001 ? 0 : Math.clamp(p.subtract(a).dot(ab) / ab.lengthSqr(), 0, 1);
        return p.distanceTo(a.add(ab.scale(x)).add(0, 0.8, 0));
    }

    private void sound(ServerLevel level, net.minecraft.sounds.SoundEvent what, float loud, float pitch) {
        Vec3 at = head();
        level.playSound(null, at.x, at.y, at.z, what, SoundSource.HOSTILE, loud, pitch);
    }

    // ---- The end ----

    void sinks() {
        if (jaws != null) jaws.drops();
        jaws = null;
        if (head != null) from = head();
    }

    /** Dragged under by its own chain. */
    void pulled(ServerLevel level, int since) {
        if (head == null) return;
        double x = Math.clamp((since - 20) / 70.0, 0, 1);
        head.setPos(from.lerp(king.home().add(side * 3, -6, 0), x * x));
        end.setPos(head());
        if (stake != null && since == 40) stake.discard();
        parts();
    }

    void clears() {
        if (jaws != null) jaws.drops();
        for (Prop p : new Prop[] {head, end, links, stake}) if (p != null) p.discard();
        neck.forEach(Entity::discard);
        neck.clear();
        head = end = links = stake = ring = null;
        jaws = null;
        by = null;
        notch = 0;
        does = Does.WEAVES;
    }
}
