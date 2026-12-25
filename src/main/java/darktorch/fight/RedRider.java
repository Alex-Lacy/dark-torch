package darktorch.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Gevurah;
import darktorch.abyss.GreatSwordBlock;
import darktorch.abyss.Slabs;
import darktorch.abyss.mob.Blows;
import darktorch.abyss.mob.GevurahMobs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Red Rider (gevurah-fights-2.md section 2), who was given power to take peace from the earth. He comes when a Golachab rises among the
 * swords, and never rides at anyone who's fighting. Every kill anyone makes to keep him off lights another flame on his sword; the sixth puts it out.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public class RedRider extends Fight<RedRider.Act> {
    public enum Act { ARRIVES, CIRCUIT, REARS, SWOOPS, RIDES, HEWS, WALKS, WHEELS, POINTS, DARK, ENDS }

    public static final int ARRIVE = 50, SALUTE = 16, REAR = 40, SWOOP = 18, WALK = 40, WHEEL = 20, POINT = 20, DARKENS = 200, RESTS = 600, HELD = 160, END = 70;
    public static final double RIM = 13, WIDE = 3, UNDER = 0.9, NEAR = 24;
    /** The flames on his sword in three bits, which side it's on, and whether it's dark. */
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(RedRider.class, EntityDataSerializers.INT);

    /** How somebody stands with the fighting: when they last had any of it, and who with. */
    private static final class War {
        int last;
        int since;
        @Nullable UUID with;
        final Prop[] crows = new Prop[3];
    }

    private final Map<UUID, War> wars = new HashMap<>();
    private final java.util.Set<UUID> spared = new java.util.HashSet<>();
    private final Map<UUID, Integer> behind = new HashMap<>();
    private final List<Mob> army = new ArrayList<>(), burners = new ArrayList<>();
    private Vec3 dir = new Vec3(0, 0, 1), from = Vec3.ZERO, wheelsAt = Vec3.ZERO;
    private double run, gone, round;
    private int rest, spells, dark, darkUntil, missed, sent, alone;
    private boolean left, moving, hit;
    private @Nullable LivingEntity mark;

    public RedRider(EntityType<? extends RedRider> type, Level level) {
        super(type, level, "red_rider", Act.class, BossEvent.BossBarColor.RED);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, 0);
    }

    public int flames() {
        return entityData.get(STATE) & 7;
    }

    /** Whether his sword's on his left. */
    public boolean lefty() {
        return (entityData.get(STATE) & 8) != 0;
    }

    public boolean darkened() {
        return (entityData.get(STATE) & 16) != 0;
    }

    @Override
    protected String song() {
        return "red_rider";
    }

    @Override
    protected int music() {
        return act() == Act.ENDS ? darktorch.music.MusicDirector.SILENT : tickCount < darkUntil ? 1 : 2;
    }

    @Override
    protected int colour() {
        return 0xC8321C;
    }

    @Override
    protected double leash() {
        return NEAR + 6;
    }

    // ---- What brings him ----

    private static final List<Mob> RISEN = new ArrayList<>();

    @SubscribeEvent
    public static void joins(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel && !event.loadedFromDisk() && event.getEntity() instanceof Mob m && Gevurah.burner(m)) RISEN.add(m);
    }

    @SubscribeEvent
    public static void ticks(ServerTickEvent.Post event) {
        if (RISEN.isEmpty()) return;
        for (Mob m : RISEN) if (m.isAlive() && m.level() instanceof ServerLevel level) {
            RedRider here = null;
            for (RedRider r : level.getEntitiesOfClass(RedRider.class, m.getBoundingBox().inflate(40))) here = r;
            if (here != null) here.rises(level, m);
            else field(level, m);
        }
        RISEN.clear();
    }

    /** If that was in one of the sword fields, and he hasn't been beaten there, he's on his way. */
    private static void field(ServerLevel level, Mob m) {
        if (level.dimension() != Abyss.LEVEL || Slabs.slabAt((long) Math.floor(m.getX()), (long) Math.floor(m.getZ())) != AbyssMap.GEVURAH) return;
        for (AbyssMap.Island i : AbyssLight.map(level).islands(AbyssMap.GEVURAH, m.getX() - 1, m.getZ() - 1, m.getX() + 1, m.getZ() + 1, m.getY() - 12, m.getY() + 12))
            if (i.kind() == AbyssMap.Kind.BLADES && Math.hypot(i.x() - m.getX(), i.z() - m.getZ()) < i.r() * 1.2) {
                Lairs.comes(level, "red_rider/" + Long.toHexString(i.hash()), FightMobs.RED_RIDER, m.position());
                return;
            }
    }

    private void rises(ServerLevel level, Mob m) {
        burners.removeIf(b -> !b.isAlive());
        burners.add(m);
        if (act() == Act.ARRIVES || act() == Act.ENDS || tickCount < dark) return;
        // It goes out as that goes up, and not again for a while, whoever does it.
        spells++;
        darkUntil = tickCount + DARKENS;
        dark = tickCount + DARKENS + ticks("dark_rests", RESTS);
        face(m.position(), 360);
        sound(SoundEvents.BEACON_DEACTIVATE, 3, 0.6f);
        act(Act.DARK);
    }

    // ---- Who's at peace ----

    @SubscribeEvent
    public static void blows(LivingDamageEvent.Post event) {
        LivingEntity to = event.getEntity();
        if (!(to.level() instanceof ServerLevel level) || !(event.getSource().getEntity() instanceof LivingEntity by) || by == to || by instanceof RedRider || to instanceof RedRider || event.getInflictedDamage() <= 0) return;
        if (by.distanceTo(to) > 8 || by instanceof ServerPlayer && to instanceof ServerPlayer && event.getInflictedDamage() < 2) return;
        for (RedRider r : level.getEntitiesOfClass(RedRider.class, to.getBoundingBox().inflate(40))) {
            r.wars(by, to);
            r.wars(to, by);
        }
    }

    private void wars(LivingEntity who, LivingEntity with) {
        if (!(who instanceof ServerPlayer) && !(who instanceof Enemy)) return;
        War w = wars.computeIfAbsent(who.getUUID(), u -> new War());
        if (!with.getUUID().equals(w.with)) {
            w.with = with.getUUID();
            w.since = tickCount;
        }
        // The one poor thing kept in a boat is only a fight for so long.
        if (tickCount - w.since > HELD) return;
        w.last = tickCount;
    }

    /** How long it is before nobody would call it a fight. */
    private int lull() {
        return Math.max(50, 80 - 10 * spells);
    }

    private int quiet(Entity who) {
        War w = wars.get(who.getUUID());
        if (w == null) {
            wars.put(who.getUUID(), w = new War());
            w.last = tickCount;
        }
        return tickCount - w.last;
    }

    public boolean peace(Entity who) {
        return quiet(who) >= lull();
    }

    /** One comes down by them when they're halfway to it, and two more when they're there. */
    private void crows(ServerLevel level) {
        for (ServerPlayer p : fighters(level)) {
            War w = wars.get(p.getUUID());
            if (w == null) continue;
            int gone = tickCount - w.last, n = act() == Act.ENDS ? 0 : gone >= lull() ? 3 : gone >= lull() / 2 ? 1 : 0;
            for (int k = 0; k < 3; k++) {
                Prop c = w.crows[k];
                if (c != null && c.isRemoved()) c = w.crows[k] = null;
                double a = Math.toRadians(p.getYRot() + 60 + 60 * k + 20 * k * k);
                Vec3 by = turf(level, p.position().add(-Math.sin(a) * 2, 0, Math.cos(a) * 2));
                if (k >= n) {
                    if (c == null) continue;
                    c.state(1);
                    c.fly(c.position().add(-Math.sin(a) * 9, 11, Math.cos(a) * 9), 26, 0);
                    c.until = 1;
                    w.crows[k] = null;
                    if (k == 0) level.playSound(null, p.blockPosition(), SoundEvents.PARROT_FLY, net.minecraft.sounds.SoundSource.HOSTILE, 1.4f, 0.7f);
                } else if (c == null) {
                    if (by == null) continue;
                    c = w.crows[k] = Prop.put(level, this, "crow", by.add(-Math.sin(a) * 6, 7, Math.cos(a) * 6), (float) Math.toDegrees(a) + 180, 0.4, 0.5);
                    c.fly(by, 14, 0);
                    level.playSound(null, p.blockPosition(), SoundEvents.PARROT_IMITATE_RAVAGER, net.minecraft.sounds.SoundSource.HOSTILE, 0.8f, 1.6f);
                } else if (!c.flying() && by != null && c.position().distanceTo(p.position()) > 5) c.fly(by, 12, 1.4);
            }
        }
    }

    @Override
    protected void lands(ServerLevel level, Prop what) {
        if (what.until == 1) what.discard();
    }

    // ---- The field ----

    /** The ground at a place, not counting swords, or null if there isn't any. */
    private static @Nullable Vec3 turf(ServerLevel level, Vec3 at) {
        BlockPos.MutableBlockPos p = BlockPos.containing(at.x, at.y + 3, at.z).mutable();
        for (int k = 0; k < 9; k++, p.move(0, -1, 0)) {
            var is = level.getBlockState(p);
            if (is.getBlock() instanceof GreatSwordBlock) continue;
            var shape = is.getCollisionShape(level, p);
            if (!shape.isEmpty()) return new Vec3(at.x, p.getY() + shape.max(net.minecraft.core.Direction.Axis.Y), at.z);
        }
        return null;
    }

    /** A sword there that's a good deal taller than he is. */
    private static @Nullable BlockPos giant(ServerLevel level, Vec3 at) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            p.set(at.x + x, at.y + 1, at.z + z);
            if (!(level.getBlockState(p).getBlock() instanceof GreatSwordBlock)) continue;
            BlockPos foot = p.immutable();
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) if (level.getBlockState(p.set(at.x + x + dx, at.y + 7, at.z + z + dz)).getBlock() instanceof GreatSwordBlock) return foot;
        }
        return null;
    }

    /** Along the ground that way. Returns whether there was any ground to go along. */
    private boolean canters(ServerLevel level, Vec3 way, double pace) {
        Vec3 next = turf(level, position().add(way.scale(pace)));
        if (next == null || next.y < getY() - 2.2) return false;
        setPos(next.x, Mth.lerp(0.45, getY(), next.y), next.z);
        return true;
    }

    private void army(ServerLevel level) {
        army.removeIf(m -> !m.isAlive() || m.isRemoved());
        int most = 8 + Math.max(0, fighters(level).size() - 1);
        if (act() != Act.ENDS && act() != Act.ARRIVES && tickCount % 100 == 0 && army.size() < most) husk(level, home.add(rim(random.nextDouble() * Math.PI * 2, RIM + 1)));
        if (tickCount % 20 != 0) return;
        List<Mob> all = level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(16), m -> m instanceof Enemy && !(m instanceof RedRider) && m.isAlive());
        // Nobody near him has a friend.
        for (Mob m : all) if (tickCount > sent && (m.getTarget() == null || m.getTarget() instanceof ServerPlayer && random.nextInt(3) > 0)) {
            Mob best = null;
            for (Mob o : all) if (o != m && (best == null || o.distanceToSqr(m) < best.distanceToSqr(m))) best = o;
            if (best != null) m.setTarget(best);
        }
    }

    private static Vec3 rim(double a, double r) {
        return new Vec3(Math.cos(a) * r, 0, Math.sin(a) * r);
    }

    private void husk(ServerLevel level, Vec3 at) {
        Vec3 on = turf(level, at);
        if (on == null) on = turf(level, home.add(at.subtract(home).scale(0.6)));
        if (on == null || !(GevurahMobs.HUSK.get().create(level, EntitySpawnReason.TRIGGERED) instanceof Mob m)) return;
        m.snapTo(on.x, on.y, on.z, random.nextFloat() * 360, 0);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(m.blockPosition()), EntitySpawnReason.TRIGGERED, null);
        level.addFreshEntity(m);
        level.sendParticles(ParticleTypes.ASH, on.x, on.y + 0.5, on.z, 30, 0.5, 0.6, 0.5, 0.02);
        army.add(m);
    }

    // ---- Each tick ----

    @Override
    protected double counts(DamageSource source) {
        if (act() == Act.ENDS || act() == Act.ARRIVES) return 0;
        // From out past the field, it only glances.
        if (source.getEntity() instanceof ServerPlayer p && p.position().subtract(home).horizontalDistance() > NEAR + 6) return 0;
        return tickCount < darkUntil ? number("dark", 1.5) : 1;
    }

    @Override
    protected float floor() {
        return 0.001f;
    }

    @Override
    protected void alone(ServerLevel level) {
        // He goes as he came, no better than he was, till another rises.
        remember(level, "hurt", (long) (left() * 1000));
        sound(SoundEvents.HORSE_ANGRY, 3, 0.6f);
        gone(level);
        discard();
    }

    @Override
    protected void fight(ServerLevel level) {
        if (act() != Act.ARRIVES && act() != Act.ENDS) {
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.position().subtract(home).horizontalDistance() < NEAR && Math.abs(p.getY() - home.y) < 20) join(p);
            if (left() <= floor() + 0.0005f) act(Act.ENDS);
        }
        int most = 0;
        for (ServerPlayer p : fighters(level)) {
            quiet(p);
            most = Math.max(most, Gevurah.wrath(p));
        }
        entityData.set(STATE, (tickCount < darkUntil ? 16 : Math.min(7, most)) | (left ? 8 : 0));
        if (most > lit && tickCount >= darkUntil) sound(SoundEvents.NOTE_BLOCK_BELL.value(), 2.4f, TUNE[Math.min(most, 5) - 1]);
        lit = most;
        army(level);
        crows(level);
        rest--;
        switch (act()) {
            case ARRIVES -> arrives(level);
            case CIRCUIT -> circuit(level);
            case REARS, SWOOPS -> rears(level);
            case RIDES -> rides(level);
            case HEWS -> {
                if (since == 8) sound(SoundEvents.ANVIL_LAND, 2, 0.5f);
                if (since > 26) act(Act.WALKS);
            }
            case WALKS -> {
                canters(level, dir, 0.09);
                if (since >= WALK) rests(18);
            }
            case WHEELS -> wheels(level);
            case POINTS -> points(level);
            case DARK -> darkens(level);
            case ENDS -> ends(level);
        }
    }

    private int lit;
    /** The first five notes of the Dies irae, one for each kill. */
    private static final float[] TUNE = {1.0f, 0.944f, 1.0f, 0.841f, 0.891f};

    private void rests(int ticks) {
        rest = ticks;
        act(tickCount < darkUntil ? Act.DARK : Act.CIRCUIT);
    }

    private void arrives(ServerLevel level) {
        if (since <= 1) {
            round = Math.toRadians(getYRot());
            from = home.add(rim(round, RIM + 26)).add(0, 7, 0);
            setPos(from);
            setYRot(Zone.yaw(home.subtract(from)));
            sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(2).value(), 6, 0.6f);
            long hurt = recall(level, "hurt");
            if (hurt > 0) setHealth(getMaxHealth() * Math.max(0.05f, hurt / 1000f));
        }
        Vec3 to = home.add(rim(round, RIM - 1)), on = turf(level, to);
        double t = Math.min(1, since / (double) ARRIVE);
        setPos(from.lerp(on == null ? to : on, t).add(0, 0, 0));
        face(home, 360);
        if (tickCount % 3 == 0) level.sendParticles(ParticleTypes.CRIMSON_SPORE, getX(), getY() + 0.2, getZ(), 12, 0.6, 0.2, 0.6, 0.01);
        if (since < ARRIVE) return;
        for (int k = 0; k < 4; k++) husk(level, position().add(rim(round + 0.5 * (k - 1.5), 2)));
        rests(40);
    }

    // ---- The circuit ----

    /** Who has been at peace the longest, whatever they are. */
    private @Nullable LivingEntity peaceful(ServerLevel level) {
        burners.removeIf(b -> !b.isAlive() || b.distanceTo(this) > 40);
        // Two of those are one too many.
        if (burners.size() > 1) return burners.getFirst();
        LivingEntity best = null;
        for (ServerPlayer p : fighters(level)) if (peace(p) && (best == null || quiet(p) > quiet(best))) best = p;
        if (best != null) return best;
        for (Mob m : army) if (m.position().subtract(home).horizontalDistance() < NEAR && quiet(m) > 2 * lull() && (best == null || quiet(m) > quiet(best))) best = m;
        return best;
    }

    private void circuit(ServerLevel level) {
        Vec3 off = position().subtract(home).multiply(1, 0, 1);
        double at = Math.atan2(off.z, off.x), r = RIM;
        Vec3 goal = null;
        for (; r > 4 && goal == null; r -= 2) goal = turf(level, home.add(rim(at + 3.2 / r, r)));
        if (goal != null) {
            Vec3 way = goal.subtract(position()).multiply(1, 0, 1).normalize();
            turn(Zone.yaw(way), 9);
            dir = way();
            canters(level, way, number("canter", 0.34));
        }
        if (tickCount % 6 == 0) sound(SoundEvents.HORSE_GALLOP, 1.4f, 0.7f);
        if (rest > 0) return;
        if (crowded(level)) {
            moving = true;
            act(Act.WHEELS);
            return;
        }
        LivingEntity to = peaceful(level);
        if (to == null) return;
        double over = to.getY() - getY();
        if (to instanceof ServerPlayer p && (aloft(p) && over > 3 || over > 5 || behind.getOrDefault(p.getUUID(), 0) >= 2 || random.nextInt(6) == 0 && !army.isEmpty() && spared.contains(p.getUUID()))) {
            behind.remove(p.getUUID());
            mark = p;
            act(Act.POINTS);
            return;
        }
        mark = to;
        if (missed >= 2) {
            missed = 0;
            act(Act.SWOOPS);
        } else act(Act.REARS);
    }

    private boolean crowded(ServerLevel level) {
        int n = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4), e -> e != this && e.isAlive() && (e instanceof Mob || e instanceof ServerPlayer p && Blows.fair(p)))) if (e.distanceTo(this) < 4.6) n++;
        return n >= 3;
    }

    // ---- The pass ----

    /** To his right as he goes. */
    private static Vec3 right(Vec3 dir) {
        return new Vec3(-dir.z, 0, dir.x);
    }

    private void rears(ServerLevel level) {
        boolean strides = act() == Act.SWOOPS;
        int when = strides ? SWOOP : REAR;
        if (mark == null || !mark.isAlive()) {
            rests(10);
            return;
        }
        if (strides) canters(level, dir, 0.3);
        if (since == 1) {
            sound(SoundEvents.TRIDENT_THUNDER.value(), 0.7f, 1.6f);
            // Whichever side of them has more to cut.
            Vec3 way = mark.position().subtract(position()).multiply(1, 0, 1).normalize(), side = right(way);
            int n = 0;
            for (Mob m : level.getEntitiesOfClass(Mob.class, mark.getBoundingBox().inflate(7), m -> m instanceof Enemy && m != mark && !(m instanceof RedRider))) n += m.position().subtract(mark.position()).dot(side) > 0 ? 1 : -1;
            left = n < 0 || n == 0 && random.nextBoolean();
        }
        if (since == (strides ? 2 : SALUTE)) sound(SoundEvents.HORSE_ANGRY, 3, 0.7f);
        if (since < when - 3) {
            face(mark.position(), 14);
            // And whatever has any sense gets out of the way.
            for (Mob m : level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(6), m -> m instanceof Enemy && m != mark && !(m instanceof RedRider))) {
                Vec3 off = m.position().subtract(position()).multiply(1, 0, 1);
                if (off.dot(way()) > 0 && Math.abs(off.dot(right(way()))) < 1.4) Blows.push(m, right(way()).scale(Math.signum(off.dot(right(way())) + 0.01)), 0.12, 0);
            }
        }
        if (since == when - 3) {
            Vec3 at = mark.position();
            // The first time, he only wants to see what they do.
            if (mark instanceof ServerPlayer p && spared.add(p.getUUID())) at = at.add(right(at.subtract(position()).multiply(1, 0, 1).normalize()).scale(left ? -2.7 : 2.7));
            dir = at.subtract(position()).multiply(1, 0, 1).normalize();
            face(position().add(dir.scale(5)), 360);
            run = 0;
            double most = Math.min(38, at.subtract(position()).horizontalDistance() + 9);
            Vec3 on = position();
            while (run < most) {
                Vec3 next = turf(level, on.add(dir));
                if (next == null || Math.abs(next.y - on.y) > 2.2) break;
                on = next;
                run++;
            }
            Vec3 out = right(dir).scale(left ? -1 : 1);
            mark(level, Zone.lane(position().add(out.scale(UNDER + WIDE / 2)), Zone.yaw(dir), run, WIDE).tall(2, 3.4), 6 + (int) (run / 0.7));
            mark(level, Zone.lane(position(), Zone.yaw(dir), run, UNDER * 2).tall(2, 3), 6 + (int) (run / 0.7));
        }
        if (since < when) return;
        moving = strides;
        hit = false;
        gone = 0;
        again();
        act(Act.RIDES);
    }

    private void rides(ServerLevel level) {
        double pace = number("ride", 0.7);
        BlockPos sword = giant(level, position().add(dir.scale(1.6)));
        if (sword != null && gone > 1.5) {
            // One of the giants', and that's as far as he goes. It isn't there any more, either.
            level.destroyBlock(sword, false, this);
            if (mark instanceof ServerPlayer p) behind.merge(p.getUUID(), 1, Integer::sum);
            act(Act.HEWS);
            return;
        }
        if (since % 4 == 1) sound(SoundEvents.HORSE_GALLOP, 2.4f, 0.8f);
        if (since % 5 == 1) sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.7f, 0.6f);
        boolean on = canters(level, dir, pace);
        gone += pace;
        Vec3 out = right(dir).scale(left ? -1 : 1);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4.6), e -> e != this && e.isAlive())) {
            Vec3 off = e.position().subtract(position());
            double along = off.dot(dir), side = off.dot(out);
            if (along < -1.4 || along > 1.6 || off.y > 3.2 || off.y < -2) continue;
            boolean under = Math.abs(side) < UNDER + 0.2, cut = !under && side > 0 && side < UNDER + WIDE;
            if (!under && !cut) continue;
            if (e instanceof ServerPlayer p) {
                if (!Blows.fair(p)) continue;
                if (hit(level, p, under ? number("under", 3) : moving ? number("swoop", 4) : number("sword", 6), !under)) {
                    hit = true;
                    Blows.push(p, under ? out : dir, 0.7, 0.35);
                }
            } else if (e instanceof Mob m && !darktorch.relic.ClarentItem.great(m)) {
                m.damageCooldownTime = 0;
                m.hurtServer(level, damageSources().mobAttack(this), 45);
                hit |= m == mark;
            }
        }
        if (on && gone < run) return;
        // He's only taken in if he had somebody to miss.
        if (hit || !(mark instanceof ServerPlayer)) missed = 0;
        else missed++;
        act(Act.WALKS);
    }

    // ---- The rest of it ----

    private void wheels(ServerLevel level) {
        // Going, it's only half the way round, on the side where there's most to hit.
        if (since == 1) {
            sound(SoundEvents.HORSE_ANGRY, 2, 0.9f);
            wheelsAt = way();
            if (moving) {
                int n = 0;
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4), e -> e != this)) n += e.position().subtract(position()).dot(right(way())) > 0 ? 1 : -1;
                left = n < 0;
                wheelsAt = right(way()).scale(left ? -1 : 1);
            }
            mark(level, wheel().tall(0.5, 3), WHEEL);
        }
        if (moving && since < WHEEL) canters(level, dir, 0.12);
        if (since == WHEEL) {
            sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3, 0.5f);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(5), e -> e != this && e.isAlive())) {
                if (!wheel().tall(0.5, 3).holds(e.position(), 0.2)) continue;
                if (e instanceof ServerPlayer p) {
                    // It goes over anybody who has their head down.
                    if (Blows.fair(p) && !p.isCrouching() && hit(level, p, number("wheel", 4), true)) Blows.push(p, p.position().subtract(position()), 0.9, 0.3);
                } else if (e instanceof Mob m && !darktorch.relic.ClarentItem.great(m)) m.hurtServer(level, damageSources().mobAttack(this), 30);
            }
        }
        if (since >= WHEEL + 20) rests(30);
    }

    private Zone wheel() {
        return moving ? Zone.fan(position(), Zone.yaw(wheelsAt), 4.4, 90) : Zone.disc(position(), 4.4);
    }

    private void points(ServerLevel level) {
        if (mark == null || !mark.isAlive()) {
            rests(10);
            return;
        }
        face(mark.position(), 12);
        if (since == 1) sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(5).value(), 2, 0.7f);
        if (since == POINT && mark instanceof ServerPlayer p) {
            sent = tickCount + 120;
            List<Mob> all = level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(28), m -> m instanceof Enemy && m.isAlive() && !(m instanceof RedRider));
            all.sort(java.util.Comparator.comparingDouble((Mob m) -> m instanceof darktorch.court.Bailiff ? 0 : m.distanceToSqr(p)));
            for (Mob m : all.subList(0, Math.min(3, all.size()))) {
                m.setTarget(p);
                m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED, 120, 1));
                level.sendParticles(ParticleTypes.ANGRY_VILLAGER, m.getX(), m.getY() + 2, m.getZ(), 3, 0.3, 0.3, 0.3, 0);
            }
        }
        if (since >= POINT + 20) rests(30);
    }

    private void darkens(ServerLevel level) {
        if (since > 30) {
            // He goes about at a walk with his sword down, and only what crowds him has anything to fear.
            ServerPlayer p = foe(level);
            Vec3 way = p == null || p.distanceTo(this) < 3 ? way() : position().subtract(home).horizontalDistance() > RIM ? home.subtract(position()).multiply(1, 0, 1).normalize() : right(p.position().subtract(position()).multiply(1, 0, 1).normalize());
            turn(Zone.yaw(way), 4);
            dir = way();
            canters(level, dir, 0.08);
            if (rest <= 0 && crowded(level)) {
                moving = false;
                act(Act.WHEELS);
                return;
            }
        }
        if (tickCount % 5 == 0) level.sendParticles(ParticleTypes.SMOKE, getX() + dir.x, getY() + 1.6, getZ() + dir.z, 3, 0.3, 0.3, 0.3, 0.01);
        if (tickCount < darkUntil) return;
        sound(SoundEvents.BEACON_ACTIVATE, 3, 0.6f);
        rests(20);
    }

    private void ends(ServerLevel level) {
        if (since == 2) sound(SoundEvents.HORSE_DEATH, 3, 0.6f);
        if (since == 1) for (War w : wars.values()) for (Prop c : w.crows) if (c != null) c.discard();
        if (since == 34) sound(SoundEvents.ANVIL_LAND, 3, 0.5f);
        if (since > 40) level.sendParticles(ParticleTypes.CRIMSON_SPORE, getX(), getY() + 1, getZ(), 30, 1.4, 0.8, 1.4, 0.02);
        if (since < END) return;
        spills(level, "gevurah_find", position().add(0, 0.6, 0), 3);
        remember(level, "hurt", 0);
        beaten(level);
        gone(level);
        discard();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) {
            for (War w : wars.values()) for (Prop c : w.crows) if (c != null) c.discard();
            // What came with him goes with him.
            for (Mob m : army) if (m.isAlive()) m.discard();
        }
        super.remove(reason);
    }

    // ---- For the tests and the film ----

    @Override
    public void does(String what) {
        ServerPlayer p = foe((ServerLevel) level());
        if (p != null) mark = p;
        if (what.startsWith("LEFT_") || what.startsWith("RIGHT_")) {
            left = what.startsWith("LEFT_");
            what = what.substring(what.indexOf('_') + 1);
        }
        if (what.startsWith("LIT_") && p != null) {
            Gevurah.setWrath(p, Integer.parseInt(what.substring(4)));
            what = "WALKS";
        }
        moving = false;
        if (what.equals("DARK")) darkUntil = tickCount + DARKENS;
        super.does(what);
    }

    /** As if he had already had a look at them. */
    public void knows(ServerPlayer p) {
        spared.add(p.getUUID());
    }

    public int crowsBy(ServerPlayer p) {
        War w = wars.get(p.getUUID());
        int n = 0;
        if (w != null) for (Prop c : w.crows) if (c != null) n++;
        return n;
    }

    public boolean isDark() {
        return tickCount < darkUntil;
    }

    public Vec3 goes() {
        return dir;
    }

    public List<Mob> husks() {
        return army;
    }
}
