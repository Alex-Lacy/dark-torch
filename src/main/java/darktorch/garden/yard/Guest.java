package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The youngest Stone Child as guest of honour in a yard (The Yard, section 15), for the camera until the relic itself is there to bring her. The
 * children gather round, do what she does a beat after her, and all go to whatever she points at. She gives nothing.
 */
public final class Guest extends Entity {
    /** What she can be seen doing. */
    public enum Does {IDLE, GLAD, SIT, POINT}

    /** Ticks: for them to gather, between her doing a thing and them, she's glad and sits and points for, and after she's sent them off. */
    static final int GATHERS = 160, BEAT = 8, GLADDENS = 26, SITS = 80, POINTS = 36, PLAYS = 500;
    private static final double NEAR = 20, ROUND = 2.4;
    private static final EntityDataAccessor<Integer> DOES = SynchedEntityData.defineId(Guest.class, EntityDataSerializers.INT);
    private static final List<Guest> ALL = new ArrayList<>();

    /** Those who are with her now. */
    private final List<YardChild> with = new ArrayList<>();
    private int t;
    private @Nullable Vec3 toward;
    private Playthings.@Nullable Slide slide;
    private Playthings.@Nullable Perch perch;
    /** On a screen: since when she's been at it. */
    private int since;

    public Guest(EntityType<? extends Guest> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static Guest put(ServerLevel level, Vec3 at, float yaw) {
        Guest g = new Guest(YardToys.GUEST.get(), level);
        Vec3 to = Hops.nearest(level, at, 3, v -> true);
        g.snapTo(to == null ? at : to, yaw, 0);
        level.addFreshEntity(g);
        ALL.add(g);
        return g;
    }

    static void clear() {
        ALL.clear();
    }

    static boolean with(YardChild c) {
        return ALL.stream().anyMatch(g -> !g.isRemoved() && g.with.contains(c));
    }

    List<YardChild> company() {
        return with;
    }

    public Does does() {
        return Does.values()[Math.floorMod(entityData.get(DOES), Does.values().length)];
    }

    public int since() {
        return since;
    }

    private void does(Does what) {
        entityData.set(DOES, what.ordinal());
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        with.removeIf(c -> c.isRemoved() || !c.awake());
        // Somebody who's been called away comes back to where she was, till they're sent off.
        int sits = GATHERS + 60, points = sits + SITS + 30, off = points + POINTS;
        if (t == 0) gathers(level);
        if (t == GATHERS) does(Does.GLAD);
        if (t == GATHERS + BEAT) copies(Acts.GLAD, YardChild.GLADDENS);
        if (t == GATHERS + GLADDENS) does(Does.IDLE);
        if (t == sits) does(Does.SIT);
        if (t == sits + BEAT) copies(Acts.SIT, SITS);
        if (t == sits + SITS) does(Does.IDLE);
        if (t == points) points(level);
        if (t == off) {
            does(Does.IDLE);
            sends(level);
        }
        t++;
        if (t > off + PLAYS) t = 0;
        if (tickCount % 40 == 0 && t < sits) gathers(level);
    }

    /** A half circle in front of her, the bold ones in the middle. */
    private void gathers(ServerLevel level) {
        List<YardChild> all = level.getEntitiesOfClass(YardChild.class, AABB.ofSize(position(), 2 * NEAR, 12, 2 * NEAR), c -> c.freed() && comes(c) && !with.contains(c) && !Tricks.passing(c)).stream().sorted(Comparator.comparingInt(Joins::turn)).toList();
        for (YardChild c : all) {
            Vec3 at = null;
            for (int row = 0; row < 3 && at == null; row++) for (int n = 0; n < 7 && at == null; n++) {
                Vec3 want = position().add(Vec3.directionFromRotation(0, getYRot() + (n + 1) / 2 * (n % 2 == 0 ? 28 : -28)).scale(ROUND + row * 1.2));
                Vec3 v = Hops.nearest(level, want, 1, x -> x.distanceTo(want) < 0.8);
                if (v == null || Moves.taken(level, v, c) || with.stream().anyMatch(o -> o.entityTags().contains(key(v)))) continue;
                if (Hops.route(level, c.position(), v, Moves.home(c), List.of()) != null) at = v;
            }
            if (at == null) continue;
            if (HoopGame.of(c) != null) HoopGame.of(c).finish();
            with.add(c);
            c.entityTags().stream().filter(s -> s.startsWith("guest ")).toList().forEach(c::removeTag);
            c.addTag(key(at));
            c.starts(List.of(Steps.goTo(at), new Attends()), null);
        }
    }

    /** Whoever's doing nothing much, or is only at a job, or rolling a hoop with nobody but another of them. */
    private static boolean comes(YardChild c) {
        HoopGame g = HoopGame.of(c);
        return c.free() || !c.airborne() && (Jobs.on(c) || g != null && !g.played());
    }

    private static String key(Vec3 v) {
        return "guest " + Math.round(v.x * 2) + " " + Math.round(v.z * 2);
    }

    private void copies(int act, int ticks) {
        for (YardChild c : with) if (!c.airborne()) c.starts(List.of(Steps.doing(act, ticks, position()), new Attends()), null);
    }

    /** A slide first, or else a perch. */
    private void points(ServerLevel level) {
        Playthings all = with.isEmpty() ? Playthings.round(level, position()) : Playthings.round(level, Moves.home(with.getFirst()));
        slide = all.slides().stream().min(Comparator.comparingDouble(s -> s.base().distanceToSqr(position()))).orElse(null);
        perch = all.perches().stream().min(Comparator.comparingDouble(s -> s.top().distanceToSqr(position()))).orElse(null);
        toward = slide != null ? slide.head() : perch != null ? perch.top() : null;
        if (toward == null) return;
        Vec3 way = toward.subtract(position());
        setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
        does(Does.POINT);
        for (YardChild c : with) if (!c.airborne()) c.starts(List.of(Steps.doing(Acts.LOOK, YardChild.LOOKS, toward), new Attends()), null);
    }

    /** Off they go, one after another. */
    private void sends(ServerLevel level) {
        List<YardChild> all = new ArrayList<>(with);
        with.clear();
        if (toward == null) return;
        Vec3 to = toward;
        Playthings.Slide s = slide;
        int n = 0;
        for (YardChild c : all) {
            List<Step> steps = new ArrayList<>(List.of(Steps.doing(Acts.CHEER, 10 + 24 * n++, to)));
            if (s != null) steps.addAll(Plays.slides(c, level, s, Plays.built(c), null));
            else steps.add(Moves.beside(x -> to, 0.8, 2.5));
            steps.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, to));
            c.startsSoon(steps);
        }
    }

    /** She stands and looks at the guest till there's something to copy. */
    private final class Attends implements Step {
        private boolean begun;

        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (Guest.this.isRemoved() || !with.contains(c)) return How.DONE;
            if (!begun) c.does(Acts.IDLE);
            begun = true;
            c.faces(Guest.this.position(), 12);
            return How.GOING;
        }

        @Override
        public boolean waits() {
            return true;
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        ALL.remove(this);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DOES.equals(key)) since = tickCount;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DOES, 0);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public boolean canUsePortal(boolean ridden) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {}

    @Override
    protected void readAdditionalSaveData(ValueInput in) {}
}
