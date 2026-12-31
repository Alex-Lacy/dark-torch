package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.parts.GameParts;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Heads: with nothing better to do, a makeshift lifts its head off, leans back, and lobs it to whoever is looking at it. Hit it back; its body
 * runs under it and bumps it over again, a little faster each time. Down on your side of the halfway line, the point is the makeshift's. Down past
 * its body, it is yours. Down in front of its body, nobody has won anything: it runs to it, scoops it up and bumps it back. Then the body, which
 * can't see, claps for you or hops for itself, and feels about until it finds its head, or has it handed back.
 */
public final class Heads implements Doing {
    /** Notes: whom to play with now, and the world's time before which it won't start by itself. */
    public static final String NOW = "heads.now", NEXT = "heads.next";

    /** How near a player must be to be lobbed to, and to go on playing. */
    private static final double NEAR = 6, STILL_NEAR = 10;
    /** One time in this many that it thinks of it, it starts. */
    private static final int CHANCE = 4;
    private static final int POINTS = 5;
    /** Ticks before it starts again by itself: after a game, and after one nobody else joined in. */
    private static final int AFTER = 600, IGNORED = 2400, YOUNG = 60;
    private static final double SEES = 0.93;

    /** A flight's ticks at first and at its fastest, for a head of middling weight. */
    public static final int FIRST = 18, FASTEST = 10;
    /** Ticks before its body, which has no eyes just now, sets off after a head. */
    private static final int LISTENS = 4;
    /** Ice: what it keeps of the way it was going each tick, and how hard it pushes the way it wants to. */
    private static final double ICE_KEEPS = 0.88, ICE_PUSHES = 0.08;
    /** Metal's returns are this many ticks quicker. */
    private static final int HARD = 2;
    /** How far from where it began it will run. */
    private static final double LEASH = 7;
    /** How far to the side it can be and still take a head on its neck, and how high it reaches without leaving the ground. */
    private static final double UNDER = 0.8, LEANS_OUT = 1.1, REACHES = 1.35, LEAPS = 0.46;

    /** From losing its head to having it back, however it goes: when it hops, when it stops missing, and when it comes by itself. */
    private static final int STIRS = 40, SURE = 54, HOMES = 86;
    private static final double PAST = 0.9;
    private static final float WRONG = 50;
    /** How far from the player it likes to serve from, how far out it can be and not mind, and how long it will take getting there. */
    private static final double PLACE = 4.5, STANDS_BACK = 5.2, NEARLY = 0.6;
    private static final int PLACES = 60;
    /** A loose head: how far past its body it can roll before it counts as past, ticks before it is given up, and the hop back up onto the neck. */
    private static final double ROLLS_PAST = 0.6;
    private static final int GIVES_UP = 120, SCOOP = 5;

    /** Whose point it is when a head comes down. */
    enum Whose { PLAYERS, ITS, NOBODYS }

    private enum Now { TURNING, WINDING, RALLY, BLIND, PUTTING, RESTING, OVER }

    private final boolean asked;
    private Now now = Now.OVER;
    private int t, points, bumps, caught, loose;
    private @Nullable UUID player;
    private @Nullable ThrownHead head;
    /** Where its body and the player each stood as it was lobbed: halfway between is the line. */
    private Vec3 mine = Vec3.ZERO, theirs = Vec3.ZERO;
    /** Where the player has been standing. */
    private Vec3 stood = Vec3.ZERO;
    /** Which way its body is going, for feet that can't stop. */
    private Vec3 going = Vec3.ZERO;
    private boolean joined, missed, scooping, placed;
    private int placing;
    /** Ticks after a point before it starts feeling about for its head. */
    private int feels;
    private float wrong;
    /** Hits in this rally, and the last one that was counted. */
    int rally;
    private int counted;
    /** Its habit's own shot, if that was its last. */
    @Nullable Shot signature;
    /** Where it meant that to come down. */
    Vec3 aimed = Vec3.ZERO;

    /** Asked to by a command, or of its own accord. */
    public Heads(boolean asked) {
        this.asked = asked;
    }

    public static @Nullable ThrownHead of(Makeshift m) {
        return m.notes.get("heads.head") instanceof ThrownHead h && !h.isRemoved() ? h : null;
    }

    public static boolean playing(Makeshift m) {
        return m.notes.containsKey("heads.on");
    }

    // ---- Starting ----

    @Override
    public boolean wants(Makeshift m) {
        if (m.block(Makeshift.HEAD) == null || m.block(Makeshift.FEET) == null || m.headOut() || !m.onGround() || Stack.of(m) != null || Crew.member(m)) return false;
        if (asked) {
            Player p = m.notes.remove(NOW) instanceof UUID id ? m.level().getPlayerByUUID(id) : null;
            return take(p);
        }
        if (m.tickCount < YOUNG || m.notes.get(NEXT) instanceof Long next && m.level().getGameTime() < next) return false;
        if (m.getRandom().nextInt(CHANCE) != 0) return false;
        for (Player p : m.level().players()) if (p.distanceTo(m) <= NEAR && ready(m, p)) return take(p);
        return false;
    }

    private boolean take(@Nullable Player p) {
        player = p == null ? null : p.getUUID();
        return p != null;
    }

    /** Looking its way, with nothing in hand that it would take for itself. */
    private static boolean ready(Makeshift m, Player p) {
        return p.isAlive() && !p.isSpectator() && !p.isShiftKeyDown() && !(p.getMainHandItem().getItem() instanceof BlockItem) && looks(m, p) && p.hasLineOfSight(m);
    }

    private static boolean looks(Makeshift m, Player p) {
        return m.getEyePosition().subtract(p.getEyePosition()).normalize().dot(p.getLookAngle()) > SEES;
    }

    private @Nullable Player player(Makeshift m) {
        Player p = player == null ? null : m.level().getPlayerByUUID(player);
        return p == null || !p.isAlive() || p.isSpectator() || p.distanceTo(m) > STILL_NEAR ? null : p;
    }

    @Override
    public void start(Makeshift m) {
        m.walk().halt(m);
        m.notes.put("heads.on", this);
        points = counted = rally = 0;
        joined = false;
        to(Now.TURNING);
    }

    private void to(Now next) {
        now = next;
        t = 0;
        if (next == Now.TURNING) {
            placed = false;
            placing = 0;
        }
    }

    /** Before it serves it walks to where it can play from, if it isn't there already and the way is level. True once it has done what it can. */
    private boolean takesPlace(Makeshift m, Player p) {
        if (placed) return true;
        Vec3 off = m.position().subtract(p.position()).multiply(1, 0, 1);
        double far = off.length();
        Vec3 to = far < 0.1 ? null : ground(m, p.position().add(off.scale(place(m) / far)).add(0, m.getY() - p.getY(), 0));
        if (to == null || Math.abs(far - place(m)) < NEARLY || Math.abs(to.y - m.getY()) > 1.1 || ++placing > PLACES) {
            placed = true;
            going = Vec3.ZERO;
            m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
            return true;
        }
        run(m, to, 0.8);
        return false;
    }

    @Override
    public boolean holds() {
        return true;
    }

    @Override
    public boolean done(Makeshift m, int ticks) {
        return now == Now.OVER;
    }

    /** However it ends, its head is back on. */
    @Override
    public void stop(Makeshift m) {
        if (head != null) head.discard();
        head = null;
        m.headOut(false);
        m.notes.remove("heads.on");
        m.notes.remove("heads.head");
        m.notes.put(NEXT, m.level().getGameTime() + (joined ? AFTER : IGNORED));
        if (m.act() >= GameActs.SERVE && m.act() <= GameActs.HOPS) m.act(Acts.NONE);
        now = Now.OVER;
    }

    // ---- Playing ----

    @Override
    public void tick(Makeshift m, int ticks) {
        Player p = player(m);
        if (p != null) stood = stood.lerp(p.position(), 0.05);
        if (m.headOut() && (head == null || head.isRemoved())) {
            // Whatever became of it, it is on its neck.
            now = Now.OVER;
            return;
        }
        // Given a new one while it is off, that is the one in the air.
        if (head != null) head.of(m);
        t++;
        switch (now) {
            case TURNING -> {
                if (p == null) now = Now.OVER;
                else if (!takesPlace(m, p)) t = 0;
                else {
                    look(m, p.position(), 20);
                    if (t >= 8) {
                        m.act(GameActs.SERVE);
                        to(Now.WINDING);
                    }
                }
            }
            case WINDING -> {
                if (p == null) {
                    m.act(Acts.NONE);
                    now = Now.OVER;
                } else {
                    look(m, p.position(), 20);
                    if (t >= GameActs.WINDUP) serve(m, p);
                }
            }
            case RALLY -> rally(m, p);
            case BLIND -> blind(m, p);
            case PUTTING -> {
                if (p != null && t > 10) look(m, p.position(), 20);
                if (t >= GameActs.PUTTING) to(Now.RESTING);
            }
            case RESTING -> {
                if (p == null || points >= POINTS || !joined || !looks(m, p) && t > 60) now = Now.OVER;
                else {
                    look(m, p.position(), 12);
                    if (t >= 24 && looks(m, p)) to(Now.TURNING);
                }
            }
            case OVER -> {}
        }
    }

    private void serve(Makeshift m, Player p) {
        ServerLevel level = (ServerLevel) m.level();
        ThrownHead h = new ThrownHead(GameParts.HEAD.get(), level);
        h.of(m);
        Vec3 back = facing(m).scale(-0.22);
        h.setPos(m.position().add(back.x, 18 / 16.0, back.z));
        h.setYRot(m.getYRot());
        mine = m.position();
        theirs = stood = p.position();
        rally = bumps = counted = 0;
        scooping = false;
        going = Vec3.ZERO;
        // Down at their feet, so that it passes their hands on the way.
        Vec3 near = mine.subtract(theirs).multiply(1, 0, 1);
        h.lob(floor(m, theirs.add(near.lengthSqr() < 0.01 ? Vec3.ZERO : near.normalize().scale(0.5))), h.longFor(FIRST));
        if (!level.addFreshEntity(h)) {
            now = Now.OVER;
            return;
        }
        head = h;
        m.notes.put("heads.head", h);
        m.headOut(true);
        level.playSound(null, m.getX(), m.getY(), m.getZ(), h.sound().getPlaceSound(), SoundSource.NEUTRAL, 0.9f, 1.2f);
        to(Now.RALLY);
    }

    private static Vec3 facing(Makeshift m) {
        return Vec3.directionFromRotation(0, m.getYRot());
    }

    /** The ground under a place, or the place if there is none near. */
    private static Vec3 floor(Makeshift m, Vec3 at) {
        Vec3 ground = ground(m, at);
        return ground == null ? at : ground;
    }

    private static @Nullable Vec3 ground(Makeshift m, Vec3 at) {
        var hit = m.level().clip(new ClipContext(at.add(0, 1.2, 0), at.add(0, -5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m));
        return hit.getType() == HitResult.Type.MISS ? null : hit.getLocation();
    }

    private static void look(Makeshift m, Vec3 at, float most) {
        double dx = at.x - m.getX(), dz = at.z - m.getZ();
        if (dx * dx + dz * dz < 0.01) return;
        float yaw = Mth.approachDegrees(m.getYRot(), (float) Math.toDegrees(Math.atan2(-dx, dz)), most);
        m.setYRot(yaw);
        m.yBodyRot = m.yHeadRot = yaw;
    }

    private void rally(Makeshift m, @Nullable Player p) {
        ThrownHead h = head;
        if (h.hits != counted) {
            // A player's hit. Only one that answers its body's counts for the rally.
            counted = h.hits;
            joined = true;
            t = 0;
            rally++;
            player = h.last.getUUID();
        }
        if (scooping) {
            if (h.doing() != ThrownHead.HOME) return;
            scooping = false;
            takes(m, h);
        }
        switch (h.doing()) {
            case ThrownHead.CAUGHT -> {
                if (++caught >= GameActs.CAUGHT) bump(m, p);
            }
            case ThrownHead.FLYING -> {
                if (p != null) h.turn(p.position());
                if (h.last == null) run(m, mine, 0.7);
                else chase(m, h);
            }
            case ThrownHead.LOOSE -> fetch(m, h);
            default -> {
                Whose w = !joined ? Whose.ITS : whose(h.fell == null ? h.position() : h.fell, m.position(), mine, theirs);
                if (w == Whose.NOBODYS) {
                    loose = 0;
                    h.doing(ThrownHead.LOOSE);
                    fetch(m, h);
                } else point(m, h, w == Whose.PLAYERS);
            }
        }
    }

    /** It fell short, in front of its body: it runs to it, and up it hops onto the neck. If it rolls on past or can't be got at, that's the player's. */
    private void fetch(Makeshift m, ThrownHead h) {
        double off = h.position().subtract(m.position()).horizontalDistance(), up = h.getY() - m.getY();
        if (off < under(m) && Math.abs(up) < REACHES && (h.onGround() || h.isInWater())) {
            scooping = true;
            going = Vec3.ZERO;
            m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
            h.home(SCOOP);
            return;
        }
        if (++loose > GIVES_UP || past(h.position(), m.position()) > ROLLS_PAST) {
            h.doing(ThrownHead.LYING);
            point(m, h, true);
            return;
        }
        run(m, h.position(), 1);
    }

    private void takes(Makeshift m, ThrownHead h) {
        h.doing(ThrownHead.CAUGHT);
        h.setDeltaMovement(Vec3.ZERO);
        caught = 0;
        going = Vec3.ZERO;
        m.act(GameActs.CATCH);
        sound(m, h, 0.9f);
    }

    /** How far to the side of it a head can come down and still be taken. Metal, which won't get to it, leans out for it. */
    private static double under(Makeshift m) {
        return m.family(Makeshift.FEET) == Family.METAL ? LEANS_OUT : UNDER;
    }

    /** How far from the player it serves from and comes back to. Metal stands well back, since nothing behind it will be got. */
    private static double place(Makeshift m) {
        return m.family(Makeshift.FEET) == Family.METAL ? STANDS_BACK : PLACE;
    }

    /** Blocks a tick its feet can run when they must. Metal hardly can, so it stands and makes you place your shots. */
    public static double runs(Family feet) {
        return switch (feet) {
            case WOOL -> 0.24;
            case DARK -> 0.25;
            case ICE -> 0.34;
            case HAY -> 0.17;
            case WOOD, STONE, GILT -> 0.18;
            case METAL -> 0.07;
            case SLIME -> runs(Family.HAY); // borrowed for now
            case GLASS -> runs(Family.ICE); // borrowed for now
            case LOOSE -> runs(Family.STONE); // borrowed for now
            case ASH -> runs(Family.HAY); // borrowed for now
            case STAR -> runs(Family.WOOL); // borrowed for now
            case NIGHT -> runs(Family.STONE); // borrowed for now
            case MERCY -> runs(Family.ICE); // borrowed for now
            case WRATH -> runs(Family.STONE); // borrowed for now
            case LAUREL -> runs(Family.WOOD); // borrowed for now
            case PAPER -> runs(Family.WOOL); // borrowed for now
            case DREAM -> runs(Family.WOOL); // borrowed for now
            case KINGDOM -> runs(Family.STONE); // borrowed for now
        };
    }

    private void chase(Makeshift m, ThrownHead h) {
        double off = h.position().subtract(m.position()).horizontalDistance(), up = h.getY() - m.getY();
        Family feet = m.family(Makeshift.FEET), head = m.family(Makeshift.HEAD);
        boolean wool = feet == Family.WOOL
                || feet == Family.STAR // borrowed for now
                || feet == Family.PAPER // borrowed for now
                || feet == Family.DREAM; // borrowed for now
        boolean soft = head == Family.WOOL
                || head == Family.STAR // borrowed for now
                || head == Family.PAPER // borrowed for now
                || head == Family.DREAM; // borrowed for now
        if (off < under(m) && up > 0.3 && up < REACHES + (m.onGround() ? 0 : 0.2) && h.getDeltaMovement().y < 0.15) {
            takes(m, h);
            return;
        }
        // Wool goes up for the high ones.
        if (wool && m.onGround() && off < 1.4 && up > 1.6 && up < 3.2) {
            m.setDeltaMovement(m.getDeltaMovement().x, LEAPS, m.getDeltaMovement().z);
            m.act(GameActs.LEAP);
        }
        if (t < LISTENS + (soft ? 1 : 0)) return;
        Vec3 to = h.comesDown(m.getY() + 1.1);
        Vec3 from = to.subtract(mine).multiply(1, 0, 1);
        if (from.length() > LEASH) to = mine.add(from.normalize().scale(LEASH));
        run(m, to, 1);
    }

    /** One tick of running, headless, by its own feet. */
    private void run(Makeshift m, Vec3 to, double hard) {
        Vec3 way = to.subtract(m.position()).multiply(1, 0, 1);
        double far = way.length(), most = runs(m.family(Makeshift.FEET)) * hard;
        Vec3 v = m.getDeltaMovement();
        Family feet = m.family(Makeshift.FEET);
        boolean slides = feet == Family.ICE
                || feet == Family.GLASS // borrowed for now
                || feet == Family.MERCY; // borrowed for now
        if (slides) {
            // It pushes the way it wants to go, and goes the way it was going.
            going = going.scale(ICE_KEEPS).add(far < 0.05 ? Vec3.ZERO : way.normalize().scale(ICE_PUSHES * hard));
            if (going.length() > most) going = going.normalize().scale(most);
            if (m.horizontalCollision) going = going.scale(0.3);
            if (far < 0.4 && going.length() < 0.06) going = Vec3.ZERO;
        } else going = far < 0.08 ? Vec3.ZERO : way.normalize().scale(Math.min(most, far));
        if (going.lengthSqr() > 1e-5) look(m, m.position().add(going.normalize()), 45);
        // Up a step it would have climbed, had it seen it.
        double y = m.horizontalCollision && m.onGround() && m.walk().climbs >= 1 && going.lengthSqr() > 1e-4 ? 0.42 : v.y;
        m.setDeltaMovement(going.x, y, going.z);
    }

    /** Up off its neck and away again, to where the player hasn't been standing. */
    private void bump(Makeshift m, @Nullable Player p) {
        ThrownHead h = head;
        rally++;
        bumps++;
        Vec3 at = p == null ? theirs : p.position();
        Vec3 deep = at.subtract(m.position()).multiply(1, 0, 1);
        deep = deep.lengthSqr() < 0.04 ? facing(m) : deep.normalize();
        Vec3 side = new Vec3(-deep.z, 0, deep.x);
        Vec3 to;
        int extra = 0;
        signature = null;
        if (bumps % Shot.OFTEN == 0) {
            Shot s = Shot.of(m.habit());
            signature = s;
            to = at.add(side.scale(s.side())).add(deep.scale(s.deep()));
            extra = s.ticks();
        } else {
            // Of the places they could still get to, the one furthest from where they have been.
            double wide = Math.min(2.2, 1 + 0.2 * rally);
            to = null;
            double best = -1;
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
                Vec3 c = at.add(side.scale(i * wide)).add(deep.scale(j * 0.9));
                double from = c.distanceTo(stood) + m.getRandom().nextDouble() * 0.3;
                if (from > best) {
                    best = from;
                    to = c;
                }
            }
        }
        // It can't be thrown short of the line: that would be giving the point away.
        double line = mine.lerp(theirs, 0.5).subtract(m.position()).dot(deep) + 0.6, far = to.subtract(m.position()).dot(deep);
        if (far < line) to = to.add(deep.scale(line - far));
        h.setPos(h.getX(), m.getY() + 1, h.getZ());
        h.lob(aimed = floor(m, to), Math.max(7, h.longFor(Math.max(FASTEST, FIRST - rally - (m.family(Makeshift.FEET) == Family.METAL ? HARD : 0))) + extra));
        sound(m, h, 0.9f + 0.05f * Math.min(rally, 14));
        m.act(Acts.NONE);
    }

    private static void sound(Makeshift m, ThrownHead h, float pitch) {
        m.level().playSound(null, m.getX(), m.getY() + 1, m.getZ(), h.sound().getHitSound(), SoundSource.NEUTRAL, 1, pitch);
        BlockState belly = m.block(Makeshift.BELLY);
        if (belly != null) m.level().playSound(null, m.getX(), m.getY(), m.getZ(), belly.getSoundType().getStepSound(), SoundSource.NEUTRAL, 0.7f, pitch);
    }

    /** How far one place is past another, going from the player to the makeshift as they stood when it was lobbed. */
    private double past(Vec3 at, Vec3 other) {
        return at.subtract(other).dot(mine.subtract(theirs).multiply(1, 0, 1).normalize());
    }

    /** It is on the ground. Nearer the player than halfway, it is the makeshift's point; past the makeshift, it is the player's; between, it is still to be played. */
    public static Whose whose(Vec3 fell, Vec3 body, Vec3 mine, Vec3 theirs) {
        Vec3 along = mine.subtract(theirs).multiply(1, 0, 1);
        if (fell.subtract(theirs.lerp(mine, 0.5)).dot(along) <= 0) return Whose.ITS;
        return fell.subtract(body).dot(along) > 0 ? Whose.PLAYERS : Whose.NOBODYS;
    }

    private void point(Makeshift m, ThrownHead h, boolean won) {
        // One that nobody went for was only an invitation.
        if (joined) {
            points++;
            Record r = Records.of(m);
            if (won) r.headsWon++;
            else r.headsLost++;
            r.longestRally = Math.max(r.longestRally, rally);
            r.changed();
            m.level().playSound(null, h.getX(), h.getY(), h.getZ(), won ? SoundEvents.NOTE_BLOCK_BELL.value() : SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), SoundSource.NEUTRAL, 0.7f, won ? 1.4f : 1);
        }
        missed = false;
        going = Vec3.ZERO;
        m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
        wrong = (m.getRandom().nextBoolean() ? 1 : -1) * WRONG;
        feels = joined ? GameActs.SHOWS : 0;
        m.act(joined ? won ? GameActs.CLAPS : GameActs.HOPS : GameActs.BLIND);
        to(Now.BLIND);
    }

    /** With no head to nod, it says whose point that was with its mitts and its feet, turned to where the player was. */
    private void shows(Makeshift m, @Nullable Player p) {
        if (p != null) look(m, p.position(), 20);
        boolean claps = m.act() == GameActs.CLAPS;
        BlockState b = m.block(claps ? Makeshift.BELLY : Makeshift.FEET);
        if (b != null && (claps ? t % 6 == 3 : t % 9 == 8)) m.level().playSound(null, m.getX(), m.getY() + 0.5, m.getZ(), claps ? b.getSoundType().getHitSound() : b.getSoundType().getFallSound(), SoundSource.NEUTRAL, 0.6f, claps ? 1.6f : 1.1f);
        if (t == feels) m.act(GameActs.BLIND);
    }

    /** Leaning into the dark with its mitts out. It hears roughly where its head is, and is less wrong every second. */
    private void blind(Makeshift m, @Nullable Player p) {
        ThrownHead h = head;
        if (h.doing() == ThrownHead.HOME) {
            putOn(m);
            return;
        }
        if (h.doing() == ThrownHead.HOMING) {
            look(m, h.position(), 20);
            return;
        }
        if (t <= feels) {
            shows(m, p);
            return;
        }
        if (m.act() == Acts.NONE) m.act(GameActs.BLIND);
        if (t < feels + 10) return;
        if (t == STIRS && h.onGround()) h.setDeltaMovement(0, 0.24, 0);
        if (t >= HOMES) {
            h.home(12);
            return;
        }
        Vec3 way = h.position().subtract(m.position()).multiply(1, 0, 1);
        double far = way.length();
        if (!missed) {
            // It goes for a place just past it, and pats the grass there.
            if (t >= SURE || far < 0.5) missed = true;
            else {
                Vec3 to = h.position().add(way.normalize().scale(PAST));
                way = to.subtract(m.position()).multiply(1, 0, 1);
                if (way.length() < 0.35) missed = true;
            }
        } else if (far < 0.65 && Math.abs(h.getY() - m.getY()) < 1.2 && t > 30) {
            h.home(6);
            return;
        }
        float off = wrong * (float) Math.pow(-0.55, (t - feels - 10) / 20);
        if (missed) off *= 0.3f;
        if (way.length() < 0.05) return;
        way = way.normalize().yRot(off * Mth.DEG_TO_RAD);
        double speed = Math.clamp(far / Math.max(14, HOMES - 14 - t), 0.05, 0.3);
        look(m, m.position().add(way), 12);
        double y = m.horizontalCollision && m.onGround() && m.walk().climbs >= 1 ? 0.42 : m.getDeltaMovement().y;
        m.setDeltaMovement(way.x * speed, y, way.z * speed);
    }

    private void putOn(Makeshift m) {
        m.level().playSound(null, m.getX(), m.getY() + 1, m.getZ(), head.sound().getPlaceSound(), SoundSource.NEUTRAL, 1, 1);
        head.discard();
        head = null;
        m.notes.remove("heads.head");
        m.headOut(false);
        m.act(GameActs.PUT_ON);
        to(Now.PUTTING);
    }

    /** Every tick, whatever it is doing: a head that is off with nobody playing goes back on. */
    public static void check(Makeshift m) {
        if (m.notes.get("heads.head") instanceof ThrownHead h && !playing(m)) {
            h.discard();
            m.notes.remove("heads.head");
            m.headOut(false);
        }
    }
}
