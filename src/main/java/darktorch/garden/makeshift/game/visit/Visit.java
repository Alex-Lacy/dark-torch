package darktorch.garden.makeshift.game.visit;

import darktorch.ModParticles;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.Heads;
import darktorch.garden.makeshift.life.Bodies;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** One visit: some of a crew, in bodies made for it, who walk in, stay a while and walk off again. Nothing of it is kept but the points they lose. */
final class Visit {
    static final List<Visit> ALL = new ArrayList<>();

    /** Ticks between one look at whether anybody should come and the next, and the chance of it each time. */
    private static final int LOOKS = 200, CHANCE = 40;
    /** How near a player must be to the homes of their own, and how many of those must be awake. */
    private static final double AT_HOME = 24;
    static final int ENOUGH = 3;
    private static final int MOST = 3;
    /** How far off they turn up and go to, how near they walk in, how far their host can get before they go, and how far before they're gone. */
    static final double FAR_OFF = 16;
    private static final double WALKS_IN = 5, LEFT = 48, GONE = 96;
    /** Ticks they stay, how long after a player's last touch they wouldn't think of going, and how long they take to walk off at most. */
    static final int STAYS = 3600, KEEPS = 1200, WALKS_OFF = 700;
    /** How far up and down from its host they can stand, and ways it looks. */
    private static final int LEVEL = 6, WAYS = 16;
    /** What is less than this much the way somebody looks, they don't see. */
    private static final double BEHIND = 0.1;

    final ServerLevel level;
    final UUID host;
    final List<Makeshift> members = new ArrayList<>();
    /** Those of them who have got to where they were going. */
    final List<Makeshift> away = new ArrayList<>();
    final long began;
    /** The time anybody last had a hand on one of them, and the time they made up their minds to go. */
    private long touched = Long.MIN_VALUE / 2, left = -1;
    /** Told to go, by an operator. */
    private boolean told;

    private Visit(ServerLevel level, UUID host) {
        this.level = level;
        this.host = host;
        began = level.getGameTime();
    }

    // ---- When, and who ----

    static void tick(ServerLevel level) {
        for (Visit v : List.copyOf(ALL)) if (v.level == level) {
            v.tick();
            if (v.members.isEmpty()) ALL.remove(v);
        }
        if (level.getGameTime() % LOOKS != 0) return;
        for (ServerPlayer p : List.copyOf(level.players())) comes(p);
    }

    /** One look at whether anybody should come to this player. True if they have. */
    static boolean comes(ServerPlayer p) {
        RandomSource random = p.level().getRandom();
        if (!welcome(p) || random.nextInt(CHANCE) != 0) return false;
        List<Integer> crews = beaten(p);
        return begin(p, crews.get(random.nextInt(crews.size())), 1 + random.nextInt(MOST)) != null;
    }

    /** Whether somebody could come to see this player now. */
    static boolean welcome(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && !p.isSleeping() && of(p) == null && !beaten(p).isEmpty() && awake(p) >= ENOUGH;
    }

    static @Nullable Visit of(Player p) {
        for (Visit v : ALL) if (v.host.equals(p.getUUID())) return v;
        return null;
    }

    /** The crews this player has beaten, by number. */
    static List<Integer> beaten(ServerPlayer p) {
        int bits = Records.finds(p.level(), p.getUUID()).crews;
        List<Integer> all = new ArrayList<>();
        for (int k = 1; k <= Crew.CREWS; k++) if ((bits >> k - 1 & 1) != 0) all.add(k);
        return all;
    }

    /** How many of their own are up, with a home near where they are. */
    static int awake(ServerPlayer p) {
        int n = 0;
        for (Makeshift m : Bodies.all()) {
            if (!p.getUUID().equals(m.owner) || m.level() != p.level() || Living.asleep(m)) continue;
            Record r = Records.of(m);
            if (r.state == Record.AWAKE && r.home != null && r.home.dimension() == p.level().dimension() && Vec3.atCenterOf(r.home.pos()).distanceTo(p.position()) <= AT_HOME) n++;
        }
        return n;
    }

    /** Some of a crew set out for where a player is. Null if there's nowhere for them to come from. */
    static @Nullable Visit begin(ServerPlayer p, int which, int many) {
        if (of(p) != null) return null;
        ServerLevel level = p.level();
        Vec3 from = place(level, p.position(), FAR_OFF, p, null);
        if (from == null) return null;
        Visit v = new Visit(level, p.getUUID());
        Crew c = Crew.call(level, which, from, Living.towards(from, p.position()));
        // Only their bodies are wanted: they build no totem here.
        Crew.ALL.remove(c);
        List<Makeshift> all = new ArrayList<>(c.members);
        RandomSource random = level.getRandom();
        while (all.size() > many) gone(all.remove(random.nextInt(all.size())), false);
        Vec3 way = from.subtract(p.position()).multiply(1, 0, 1).normalize();
        Vec3 in = near(level, p.position().add(way.scale(WALKS_IN)));
        for (int i = 0; i < all.size(); i++) {
            Makeshift m = all.get(i);
            Vec3 beside = new Vec3(-way.z, 0, way.x).scale(1.5 * (i - (all.size() - 1) / 2.0)), at = near(level, from.add(beside));
            // One of a row can stand out where the middle of it wouldn't. That one comes behind.
            if (at == null || sees(p, at)) at = near(level, from.add(way.scale(1.2 * i)));
            if (at == null || sees(p, at)) at = from;
            m.snapTo(at.x, at.y, at.z, m.getYRot(), 0);
            m.mark(Mark.NONE);
            m.stays = false;
            m.home = at;
            m.notes.put(Visits.NOTE, v);
            m.addTag(Visits.TAG);
            // It isn't here to sleep.
            Living.of(m).awakeUntil = v.began + 1_000_000;
            Vec3 to = near(level, (in == null ? p.position() : in).add(beside));
            m.sent = to == null ? in == null ? p.position() : in : to;
            v.members.add(m);
        }
        if (v.members.isEmpty()) return null;
        ALL.add(v);
        return v;
    }

    /**
     * Somewhere to stand this far from a place, out of a player's sight if there is any such. {@code from}, if it's given, is where somebody is
     * already, and the nearest to them will do.
     */
    static @Nullable Vec3 place(ServerLevel level, Vec3 round, double far, @Nullable Player hidden, @Nullable Vec3 from) {
        List<Vec3> all = new ArrayList<>();
        double first = level.getRandom().nextDouble() * Math.PI * 2;
        for (int i = 0; i < WAYS; i++) {
            double a = first + i * Math.PI * 2 / WAYS;
            Vec3 at = ground(level, round.add(Math.cos(a) * far, 0, Math.sin(a) * far));
            if (at != null) all.add(at);
        }
        if (from != null) return all.stream().min(Comparator.comparingDouble(from::distanceToSqr)).orElse(null);
        if (hidden != null) for (Vec3 at : all) if (!sees(hidden, at)) return at;
        return all.isEmpty() ? null : all.getFirst();
    }

    static boolean sees(Player p, Vec3 at) {
        Vec3 eye = p.getEyePosition(), to = at.add(0, 0.7, 0);
        if (to.subtract(eye).normalize().dot(p.getLookAngle()) < BEHIND) return false;
        return p.level().clip(new ClipContext(eye, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS;
    }

    /** Somewhere to stand within a block or two of a place. */
    private static @Nullable Vec3 near(ServerLevel level, Vec3 at) {
        Vec3 ground = ground(level, at);
        for (int r = 1; r <= 2 && ground == null; r++) for (Direction d : Direction.Plane.HORIZONTAL) if (ground == null) ground = ground(level, at.add(d.getStepX() * r, 0, d.getStepZ() * r));
        return ground;
    }

    /** The nearest place above or below this to stand on, with room for one of them. */
    private static @Nullable Vec3 ground(ServerLevel level, Vec3 at) {
        BlockPos from = BlockPos.containing(at);
        if (!level.isPositionEntityTicking(from)) return null;
        for (int i = 0; i <= LEVEL * 2; i++) {
            BlockPos b = from.above(i % 2 == 0 ? i / 2 : -(i + 1) / 2);
            if (Bodies.open(level, b) && Bodies.open(level, b.above()) && level.getBlockState(b.below()).isFaceSturdy(level, b.below(), Direction.UP)) return Vec3.atBottomCenterOf(b);
        }
        return null;
    }

    // ---- While they're here ----

    @Nullable ServerPlayer player() {
        return level.getServer().getPlayerList().getPlayer(host);
    }

    boolean leaving() {
        return left >= 0;
    }

    private void tick() {
        for (Makeshift m : away) if (!m.isRemoved()) gone(m, true);
        away.clear();
        members.removeIf(Makeshift::isRemoved);
        ServerPlayer p = player();
        if (p == null || !p.isAlive() || p.level() != level) {
            over();
            return;
        }
        long now = level.getGameTime();
        double far = members.stream().mapToDouble(m -> m.distanceTo(p)).min().orElse(0);
        if (far > GONE) {
            over();
            return;
        }
        if (!leaving() && (told || now - touched >= KEEPS && (now - began >= STAYS || p.isSleeping() || far > LEFT))) left = now;
        // Whatever is in their way, they aren't here for ever.
        if (leaving() && now - left > WALKS_OFF * 2) for (Makeshift m : List.copyOf(members)) if (!Heads.playing(m)) gone(m, true);
    }

    /** Every tick of one of them. */
    void tick(Makeshift m) {
        if (m.sent != null || m.notes.containsKey("greeted") || leaving()) return;
        m.notes.put("greeted", true);
        if (player() instanceof ServerPlayer p) Knocked.turn(m, p.position().subtract(m.position()));
        PlayActs.play(m, PlayActs.GREET);
    }

    void touched(Makeshift m) {
        touched = level.getGameTime();
        if (told || !leaving()) return;
        // Not yet, then.
        left = -1;
        for (Makeshift o : members) if (o.act() == Visits.WAVES_OFF) o.act(0);
    }

    // ---- Going ----

    void leave() {
        told = true;
    }

    /** Where one of them goes to, to be out of the way. */
    @Nullable Vec3 away(Makeshift m) {
        ServerPlayer p = player();
        return p == null ? null : place(level, p.position(), FAR_OFF, null, m.position());
    }

    /** All of them, this moment. */
    void over() {
        for (Makeshift m : members) if (!m.isRemoved()) gone(m, true);
        members.clear();
    }

    static void over(Player p) {
        for (Visit v : List.copyOf(ALL)) if (v.host.equals(p.getUUID())) {
            v.over();
            ALL.remove(v);
        }
    }

    static void allOver() {
        for (Visit v : ALL) v.over();
        ALL.clear();
    }

    /** One body less, in a puff of soot if it was there to be seen. */
    static void gone(Makeshift m, boolean puffs) {
        ServerLevel level = (ServerLevel) m.level();
        if (puffs) {
            level.sendParticles(ModParticles.SOOT.get(), m.getX(), m.getY() + 0.6, m.getZ(), 24, 0.25, 0.4, 0.25, 0.02);
            level.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 0.5, m.getZ(), 6, 0.2, 0.3, 0.2, 0.02);
            level.playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.WOOL_BREAK, SoundSource.NEUTRAL, 0.7f, 0.8f);
        }
        m.discard();
        if (m.record != null && Records.get(level, m.record) instanceof Record r) Records.forget(level.getServer(), r);
    }
}
