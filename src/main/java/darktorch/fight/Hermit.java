package darktorch.fight;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Moon;
import darktorch.abyss.Yesod;
import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Great Hermit (yesod-fights-2.md section 3): a crab that wears a bathhouse, until it's driven out of it. Then it runs naked for the bell
 * tower, and then it tries a bath-tub, a rowing boat and a bread oven. Its shell can hardly be hurt, and its tail is indoors, so its house
 * has to be gone into. A house is real blocks only while it's sat on the ground, and it never gets up with anybody inside.
 */
public class Hermit extends Fight<Hermit.Act> {
    public enum Act { SITS, RISES, TURNS, SLAMS, SHOVES, SIDLES, SETTLES, OPEN, STEAMS, SWEEPS, HOLDS, SQUEEZES, SHUTS, TOPPLES, SWINGS, LOOKS, RUNS, RAPS, HOUSES, CIRCLES, COUGHS, FLINGS, JAMS, KEPT }

    /** What it has on its back. */
    public enum House { BATH, TOWER, BARE, TUB, BOAT, OVEN }

    /** On which tick each blow lands. */
    public static final int SLAM = 24, SHOVE = 18, SIDLE = 26, SETTLE = 42, STEAM = 26, SWEEP = 22, SQUEEZE = 40, SHUT = 20, TOPPLE = 40, SWING = 34, KNOCK = 22, KNOCKS = 30, IN = 48, CIRCLE = 24, COUGH = 20, FLING = 22, RISE = 36;
    /** It's in the bathhouse; running for the tower; in the tower; and then without a shell, and in one, three times over. */
    private static final int BATH = 0, RUN = 1, TOWER = 2, LAST = 8;
    private static final double[] MARKS = {0.6, 0.45, 0.35, 0.28, 0.2333, 0.165, 0.1167, 0.05, 0.002};
    private static final House[] WEARS = {House.BATH, House.BARE, House.TOWER, House.BARE, House.TUB, House.BARE, House.BOAT, House.BARE, House.OVEN};

    private static final EntityDataAccessor<Integer> HOUSE = SynchedEntityData.defineId(Hermit.class, EntityDataSerializers.INT), COIL = SynchedEntityData.defineId(Hermit.class, EntityDataSerializers.INT);
    /** Its house is on the ground, and in blocks. */
    private static final EntityDataAccessor<Boolean> DOWN = SynchedEntityData.defineId(Hermit.class, EntityDataSerializers.BOOLEAN);

    private final List<Prop> parts = new ArrayList<>(), row = new ArrayList<>();
    private final Map<UUID, Integer> wet = new HashMap<>(), roof = new HashMap<>();
    private @Nullable Prop door, bell;
    private @Nullable Act last;
    private Direction way = Direction.SOUTH;
    private int rest, left, quiet, phase = -1, flings, turnsSame = 1, room;
    private Vec3 aim = Vec3.ZERO;
    private boolean begun, shut, rowed;
    private double counts = 1;

    public Hermit(EntityType<? extends Hermit> type, Level level) {
        super(type, level, "great_hermit", Act.class, BossEvent.BossBarColor.BLUE);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HOUSE, 0).define(COIL, 0).define(DOWN, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (HOUSE.equals(key) || COIL.equals(key) || DOWN.equals(key)) setBoundingBox(makeBoundingBox(position()));
    }

    public House house() {
        return House.values()[entityData.get(HOUSE)];
    }

    public boolean down() {
        return entityData.get(DOWN);
    }

    /** How high up the bell's post its tail is. */
    public double coil() {
        return HermitPlace.COILS[entityData.get(COIL)];
    }

    private boolean great() {
        return house() == House.BATH || house() == House.TOWER;
    }

    @Override
    protected String song() {
        return "great_hermit";
    }

    /** Nothing plays while it runs. */
    @Override
    protected int music() {
        return !begun || act() == Act.LOOKS || act() == Act.RUNS || act() == Act.KEPT || act() == Act.JAMS ? MusicDirector.SILENT : form() < RUN ? 1 : form() <= TOWER ? 2 : 3;
    }

    @Override
    protected int colour() {
        return 0xE0A890;
    }

    /** The part of it that can be struck: what's of it under its house; or its face, at the door of the bathhouse. */
    @Override
    protected AABB makeBoundingBox(Vec3 at) {
        if (entityData == null) return super.makeBoundingBox(at);
        double wide = 2.1, high = 4.4, up = 0, front = 0;
        if (great() && !down()) {
            up = 2.4;
            wide = 2.2;
            front = 1.5;
            high = 2.8;
        } else if (house() == House.BATH) {
            front = 3.9;
            wide = 1.6;
            high = 3;
        } else if (house() == House.TOWER) {
            // There's only its tail in here, and that's a thing of its own.
            wide = 0.05;
            high = 0.1;
        }
        Vec3 f = Vec3.directionFromRotation(0, getYRot()).scale(front);
        return new AABB(at.x + f.x - wide, at.y + up, at.z + f.z - wide, at.x + f.x + wide, at.y + up + high, at.z + f.z + wide);
    }

    // ---- The reef ----

    private static final class Reef {
        static final Arena ALL = HermitPlace.reef();
    }

    @Override
    public Arena arena() {
        return Reef.ALL;
    }

    private Vec3 middle() {
        return home.add(0, 0, HermitPlace.MIDDLE);
    }

    private Vec3 tower() {
        return home.add(0, 0, HermitPlace.TOWER);
    }

    private boolean onReef(Vec3 p, double more) {
        return home != null && Math.hypot(p.x - middle().x, p.z - middle().z) < HermitPlace.REEF + more && p.y > home.y - 8 && p.y < home.y + 26;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return act() != Act.KEPT && onReef(Vec3.atCenterOf(p), 0);
    }

    @Override
    protected double leash() {
        return number("leash", 60);
    }

    // ---- Its house ----

    private BlockPos ground() {
        return BlockPos.containing(position());
    }

    private HermitPlace.House blocks() {
        return house() == House.BATH ? HermitPlace.BATH : HermitPlace.BELL;
    }

    /** Down on the ground, where it's blocks. Whoever's in the way of a wall is put out at the front. */
    private void puts(ServerLevel level) {
        if (down()) return;
        entityData.set(DOWN, true);
        way = Direction.fromYRot(getYRot());
        turn(way.toYRot());
        blocks().puts(level, ground(), way);
        for (ServerPlayer p : level.players()) {
            Vec3 at = in(p.position());
            if (Math.abs(at.x) > 11 || at.z < -5 || at.z > 4 || at.y > 18 || at.y < -1 || level.noCollision(p)) continue;
            Vec3 out = HermitPlace.without(new Vec3(Math.clamp(at.x, -9, 9), 0, 5.5), position(), way);
            p.teleportTo(out.x, home.y, out.z);
        }
        if (house() == House.BATH) for (int k = -1; k <= 1; k++) {
            Vec3 at = HermitPlace.without(new Vec3(k * 7, 0.1, -4), position(), way);
            parts.add(Prop.put(level, this, "coil", at, way.toYRot(), 3, 3.4));
        }
        else {
            bell = Prop.put(level, this, "bell", position().add(0, 12, 0), way.toYRot(), 1.2, 1.2);
            parts.add(Prop.put(level, this, "coil", position().add(0, coil(), 0), way.toYRot(), 1.9, 2.2).state(2));
        }
        setBoundingBox(makeBoundingBox(position()));
    }

    private void lifts(ServerLevel level) {
        if (!down()) return;
        opens(level);
        blocks().lifts(level, ground(), way);
        leaves(level);
    }

    /** Whatever's its own in the house goes with it. */
    private void leaves(ServerLevel level) {
        opens(level);
        entityData.set(DOWN, false);
        parts.forEach(Entity::discard);
        parts.clear();
        if (bell != null) bell.discard();
        bell = null;
        setBoundingBox(makeBoundingBox(position()));
    }

    /** A place as its house has it: x to its left and z the way it faces. */
    private Vec3 in(Vec3 p) {
        return HermitPlace.within(p, position(), way);
    }

    private boolean inside(Entity e) {
        if (!down()) return false;
        Vec3 at = in(e.position());
        if (at.y < -0.5) return false;
        return house() == House.BATH ? Math.abs(at.x) < HermitPlace.WIDE && at.z > HermitPlace.BACK && at.z < HermitPlace.FRONT + 0.2 && at.y < 4.4 : Math.max(Math.abs(at.x), Math.abs(at.z)) < 3.7 && at.y < HermitPlace.HIGH;
    }

    private List<ServerPlayer> within(ServerLevel level) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && inside(p)) out.add(p);
        return out;
    }

    private List<Vec3> walls(int k) {
        List<Vec3> out = new ArrayList<>();
        for (int x = -1; x <= 1; x++) for (int y = 0; y < 3; y++) out.add(HermitPlace.without(new Vec3(k * 7 + x, y, 2), position(), way));
        return out;
    }

    /** Its claw goes across the door of one of its rooms. */
    private void shuts(ServerLevel level, int k) {
        shut = true;
        room = k;
        for (ServerPlayer p : level.players()) {
            Vec3 at = in(p.position());
            if (Math.abs(at.x - k * 7) > 1.8 || at.z < 1.2 || at.z > 2.9 || at.y > 3) continue;
            Vec3 to = HermitPlace.without(new Vec3(at.x, at.y, at.z > 2 ? 3.2 : 1.1), position(), way);
            p.teleportTo(to.x, to.y, to.z);
        }
        for (Vec3 p : walls(k)) level.setBlock(BlockPos.containing(p), Blocks.BARRIER.defaultBlockState(), 2);
        door = Prop.put(level, this, "claw", HermitPlace.without(new Vec3(k * 7, 0, 2), position(), way), way.toYRot(), 3.2, 3);
        level.playSound(null, door.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.HOSTILE, 1.6f, 0.5f);
    }

    private void opens(ServerLevel level) {
        if (door != null) door.discard();
        door = null;
        if (!shut) return;
        shut = false;
        for (Vec3 p : walls(room)) if (level.getBlockState(BlockPos.containing(p)).is(Blocks.BARRIER)) level.setBlock(BlockPos.containing(p), Blocks.AIR.defaultBlockState(), 2);
    }

    // ---- What it takes ----

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (!(source.getEntity() instanceof ServerPlayer p)) return false;
        if (what == door) {
            what.count += Math.round(damage);
            level.playSound(null, what.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 1, 0.7f);
            if (what.count >= number("claw", 60)) {
                level.playSound(null, what.blockPosition(), SoundEvents.TURTLE_EGG_CRACK, SoundSource.HOSTILE, 2, 0.5f);
                opens(level);
            }
            return true;
        }
        if (what.kind().equals("bell")) {
            level.playSound(null, what.blockPosition(), SoundEvents.COPPER_HIT, SoundSource.BLOCKS, 1, 0.5f);
            return false;
        }
        counts = what.kind().equals("coil") ? 1 : 0.5;
        damageCooldownTime = 0;
        boolean took = hurtServer(level, source, damage);
        counts = 0;
        if (took && what.kind().equals("coil")) level.playSound(null, what.blockPosition(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.2f, 0.6f);
        return took;
    }

    /** Its shell and its claws take half. Its tail takes all of it. */
    @Override
    protected double counts(DamageSource source) {
        if (act() == Act.KEPT || act() == Act.JAMS) return 0;
        if (counts > 0) return counts;
        if (house() == House.BARE || house() == House.TOWER && down()) return 1;
        if (great()) return 0.5;
        Vec3 from = source.getSourcePosition();
        return from != null && from.subtract(position()).multiply(1, 0, 1).normalize().dot(way()) < -0.1 ? 1 : 0.5;
    }

    @Override
    protected float floor() {
        return (float) MARKS[Math.min(form(), LAST)];
    }

    // ---- Each tick ----

    @Override
    public void begins(ServerLevel level) {
        if (begun || act() == Act.KEPT) return;
        if (act() == Act.SITS && !down()) starts(level);
        begun = true;
        rest = 20;
        if (act() != Act.SITS) return;
        if (within(level).isEmpty()) act(Act.RISES);
        else act(Act.HOLDS);
    }

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        counts = 0;
        if (parts.isEmpty() && !begun && act() == Act.SITS && !down()) starts(level);
        if (act() == Act.KEPT) return;
        wets(level);
        legs(level);
        rows(level);
        if (tide(level)) return;
        roofs(level);
        rest--;
        // Without a shell it doesn't stop for anything until it has one.
        if (begun && act() != Act.JAMS && house() != House.BARE && left() <= floor() + 0.002) {
            next(level);
            return;
        }
        switch (act()) {
            case SITS -> sits(level);
            case RISES -> {
                if (since == 1) {
                    lifts(level);
                    sound(SoundEvents.PLAYER_SPLASH, 2, 0.5f);
                }
                if (since == 12) sound(SoundEvents.WOODEN_DOOR_OPEN, 2, 0.5f);
                if (since >= RISE) act(Act.TURNS);
            }
            case TURNS -> turns(level);
            case SLAMS, SHOVES -> slams(level);
            case SIDLES -> sidles(level);
            case SETTLES -> settles(level);
            case OPEN -> {
                if (!within(level).isEmpty()) act(Act.HOLDS);
                else if (since >= ticks("open", 100)) act(Act.RISES);
            }
            case STEAMS -> steams(level);
            case SWEEPS -> sweeps(level);
            case HOLDS -> holds(level);
            case SQUEEZES -> squeezes(level);
            case SHUTS -> {
                if (since == SHUT - 10) mark(level, Zone.lane(HermitPlace.without(new Vec3(room * 7, 0, 2), position(), way), way.toYRot(), 1.2, 3), 10);
                if (since < SHUT) return;
                shuts(level, room);
                act(Act.SQUEEZES);
            }
            case TOPPLES -> topples(level);
            case SWINGS -> swings(level);
            case LOOKS -> {
                face(aim, 8);
                if (since == 1) sound(SoundEvents.SLIME_BLOCK_BREAK, 2, 0.6f);
                if (since >= 20) act(Act.RUNS);
            }
            case RUNS -> runs(level);
            case RAPS -> raps(level);
            case HOUSES -> houses(level);
            case CIRCLES -> circles(level);
            case COUGHS -> coughs(level);
            case FLINGS -> flings(level);
            case JAMS -> jams(level);
            default -> {}
        }
    }

    // ---- Before it, and again after ----

    private long cycle(ServerLevel level) {
        return Math.floorDiv(Yesod.time(level), (long) Moon.CYCLE);
    }

    /** It keeps what it was hurt for a whole Moon, and after that it's well again. */
    private void starts(ServerLevel level) {
        if (recall(level, "kept") != 0) {
            entityData.set(HOUSE, House.BARE.ordinal());
            Vec3 at = shell(0).add(0, 0, 1.4);
            setPos(at.x, at.y, at.z);
            act(Act.KEPT);
            return;
        }
        long was = recall(level, "left");
        float has = was > 0 && cycle(level) - recall(level, "when") <= 1 ? was / 1000f : 1;
        setHealth(getMaxHealth() * has);
        stage(level, has > MARKS[0] ? BATH : has > MARKS[2] ? TOWER : 3);
    }

    /** Puts it where it would be at the start of one part of the fight. */
    private void stage(ServerLevel level, int to) {
        if (down()) leaves(level);
        parts.forEach(Entity::discard);
        parts.clear();
        form(to);
        entityData.set(HOUSE, WEARS[to].ordinal());
        Vec3 at = to == BATH ? home : to == TOWER ? tower() : middle();
        teleportTo(at.x, at.y, at.z);
        turn(to == TOWER ? 180 : 0);
        HermitPlace.BATH.puts(level, BlockPos.containing(home), Direction.SOUTH);
        HermitPlace.BELL.puts(level, BlockPos.containing(tower()), Direction.NORTH);
        if (to == 3) {
            aim = shell(2);
            flings = 0;
            act(Act.TURNS);
        } else {
            puts(level);
            act(Act.SITS);
        }
    }

    private void sits(ServerLevel level) {
        int now = level.dimension() == Abyss.LEVEL ? Moon.phase(Yesod.time(level)) : 0;
        boolean turned = phase >= 0 && now != phase;
        phase = now;
        if (since % 60 == 20) level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 11, getZ(), 6, 5, 0.3, 1, 0.02);
        if (begun) {
            // Nobody has come near it for a while, so it has sat down again.
            if (!within(level).isEmpty()) act(Act.HOLDS);
            else if (since > 30 && foe(level) != null && in(foe(level).position()).multiply(1, 0, 1).length() < 13) act(Act.RISES);
            return;
        }
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && (inside(p) || joined(p) || turned && p.distanceToSqr(this) < 24 * 24)) {
            join(p);
            begins(level);
        }
    }

    @Override
    protected void alone(ServerLevel level) {
        begun = false;
        setHealth(getMaxHealth());
        remember(level, "left", 0);
        clears(level);
        stage(level, BATH);
    }

    /** Takes away the house it's in, wherever that is. */
    private void clears(ServerLevel level) {
        if (down()) lifts(level);
        // The row is as it was.
        for (var e : arena().blocks().entrySet()) if (Math.abs(e.getKey().getZ() - HermitPlace.ROW) <= 1 && e.getKey().getY() >= 0 && !e.getValue().isAir()) level.setBlock(BlockPos.containing(home).offset(e.getKey()), e.getValue(), 2 | 16);
        rowed = false;
        row.forEach(Entity::discard);
        row.clear();
    }

    /** The water's up over the reef, and that's the end of it for now. */
    private boolean tide(ServerLevel level) {
        if (level.dimension() != Abyss.LEVEL || !Yesod.here(level, blockPosition()) || Moon.tide(Yesod.time(level)) < home.y + 0.9) return false;
        if (!begun) return true;
        remember(level, "left", Math.max(1, (long) (left() * 1000)));
        remember(level, "when", cycle(level));
        float has = left();
        begun = false;
        for (ServerPlayer p : fighters(level)) leave(p);
        clears(level);
        stage(level, has > MARKS[0] ? BATH : has > MARKS[2] ? TOWER : 3);
        setHealth(getMaxHealth() * has);
        return true;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel level && down() && level.isLoaded(blockPosition())) opens(level);
        parts.forEach(Entity::discard);
        row.forEach(Entity::discard);
        if (bell != null) bell.discard();
        if (door != null) door.discard();
        super.remove(reason);
    }

    // ---- What's about it ----

    /** While it's up on its legs, its feet can be struck. */
    private void legs(ServerLevel level) {
        boolean stands = great() && !down() && act() != Act.LOOKS;
        if (stands && parts.isEmpty()) for (int k = 0; k < 4; k++) parts.add(Prop.put(level, this, "leg", position(), 0, 2.6, 4));
        if (!stands && !parts.isEmpty() && parts.getFirst().kind().equals("leg")) {
            parts.forEach(Entity::discard);
            parts.clear();
        }
        if (!stands) return;
        Vec3 f = way(), side = new Vec3(f.z, 0, -f.x);
        for (int k = 0; k < parts.size(); k++) {
            Vec3 at = position().add(side.scale(k < 2 ? 8 : -8)).add(f.scale(k % 2 == 0 ? 2 : -4));
            parts.get(k).setPos(at.x, at.y, at.z);
        }
    }

    /** Wings that have been steamed are too wet to use. */
    private void wets(ServerLevel level) {
        wet.replaceAll((id, t) -> t - 1);
        wet.values().removeIf(t -> t <= 0);
        for (UUID id : wet.keySet()) if (level.getPlayerByUUID(id) instanceof ServerPlayer p) {
            if (p.isFallFlying()) p.stopFallFlying();
            if (tickCount % 6 == 0) level.sendParticles(ParticleTypes.FALLING_WATER, p.getX(), p.getY(0.7), p.getZ(), 3, 0.4, 0.3, 0.4, 0);
        }
    }

    private void roofs(ServerLevel level) {
        if (!down() || act() == Act.SWEEPS || act() == Act.SQUEEZES || act() == Act.SHUTS || act() == Act.SWINGS) return;
        for (ServerPlayer p : level.players()) {
            Vec3 at = in(p.position());
            boolean on = Blows.fair(p) && begun && p.onGround() && at.y > 4 && !inside(p) && Math.abs(at.x) < 12 && at.z > -6 && at.z < 4;
            int n = on ? roof.merge(p.getUUID(), 1, Integer::sum) : roof.getOrDefault(p.getUUID(), 0) > 0 ? roof.merge(p.getUUID(), -1, Integer::sum) : 0;
            if (n < ticks("roof", 120)) continue;
            roof.clear();
            aim = p.position();
            act(Act.SWEEPS);
            return;
        }
    }

    private Vec3 shell(int k) {
        return home.add(HermitPlace.SHELLS[k], 0, HermitPlace.ROW);
    }

    /** A crab sits by each shell in the row, and when the great one leaves its house they all move up one. */
    private void rows(ServerLevel level) {
        if (row.isEmpty() && form() < 3) for (int k = 0; k < HermitPlace.SHELLS.length; k++) row.add(Prop.put(level, this, "crab", shell(k).add(0, 0, 1.6), 0, 0.9, 0.7));
        if (!rowed || row.isEmpty()) return;
        rowed = false;
        for (int k = 0; k < row.size(); k++) row.get(k).fly(k + 1 < row.size() ? shell(k + 1).add(0, 0, 1.6) : home.add(0, 0, 4), 30 + k * 6, 0.7);
    }

    // ---- From one house to the next ----

    /** It has had enough of the house it's in. */
    private void next(ServerLevel level) {
        int to = form() + 1;
        if (to > LAST) {
            act(Act.JAMS);
            return;
        }
        if (great()) {
            // The house is left where it is.
            if (!down()) puts(level);
            leaves(level);
            if (house() == House.TOWER) sound(SoundEvents.BELL_BLOCK, 4, 0.7f);
            else rowed = true;
        } else {
            sound(SoundEvents.SHIELD_BREAK.value(), 2, 0.6f);
            Block of = house() == House.TUB ? Blocks.QUARTZ_BLOCK : house() == House.BOAT ? Blocks.OAK_PLANKS : Blocks.BRICKS;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, of.defaultBlockState()), getX(), getY() + 1.6, getZ(), 90, 1.4, 1, 1.4, 0.2);
        }
        form(to);
        entityData.set(HOUSE, House.BARE.ordinal());
        aim = to == RUN ? tower() : shell(2 + (to - 3) / 2);
        flings = to == RUN ? 0 : 2;
        act(to == RUN ? Act.LOOKS : Act.TURNS);
        rest = 50;
    }

    /** Straight there, over anybody who's in the way. */
    private void runs(ServerLevel level) {
        Vec3 to = to();
        face(to, 14);
        Vec3 o = to.subtract(position()).multiply(1, 0, 1);
        double pace = number("run", 0.34);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && Zone.disc(position(), 2).holds(p) && hit(level, p, number("trample", 2), true)) Blows.push(p, p.position().subtract(position()), 1.2, 0.3);
        if (since % 5 == 0) sound(SoundEvents.SPIDER_STEP, 1.6f, 0.5f);
        if (o.length() > pace) {
            Vec3 at = position().add(o.normalize().scale(pace));
            setPos(at.x, home.y, at.z);
            return;
        }
        setPos(to.x, home.y, to.z);
        // Somebody's in. It knocks.
        if (form() == RUN && occupants(level).isEmpty()) act(Act.HOUSES);
        else act(Act.RAPS);
    }

    /** Where it stands to go into what it's after. */
    private Vec3 to() {
        return form() == RUN ? tower().add(0, 0, -6) : aim.add(0, 0, 4);
    }

    private List<ServerPlayer> occupants(ServerLevel level) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : level.players()) {
            Vec3 at = p.position().subtract(tower());
            if (Blows.fair(p) && Math.max(Math.abs(at.x), Math.abs(at.z)) < 3.7 && at.y > -0.5 && at.y < HermitPlace.HIGH) out.add(p);
        }
        return out;
    }

    /** Four knocks on somebody's front door, and then it helps itself. */
    private void raps(ServerLevel level) {
        face(form() == RUN ? tower() : aim, 20);
        int most = form() == RUN ? 4 : 2;
        if (since < KNOCK || (since - KNOCK) % KNOCKS != 0) return;
        int n = (since - KNOCK) / KNOCKS + 1;
        sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 2, 0.5f);
        if (form() == RUN) for (ServerPlayer p : occupants(level)) {
            again();
            // It comes through the wall.
            hit(level, p, number("knock", 1), false);
            if (n < most) continue;
            Vec3 out = tower().add(0, 0, -9);
            p.teleportTo(out.x, out.y, out.z);
            Blows.push(p, new Vec3(0, 0, -1), 1, 0.3);
        }
        if (n >= most || form() == RUN && occupants(level).isEmpty()) act(Act.HOUSES);
    }

    /** Backwards into it, a wriggle at a time. */
    private void houses(ServerLevel level) {
        Vec3 at = form() == RUN ? tower() : aim;
        turn(form() == RUN ? 180 : 0, 14);
        if (since % 12 == 4) sound(SoundEvents.SLIME_SQUISH, 1.6f, 0.5f);
        Vec3 go = to().lerp(at, Math.clamp((since - 14) / (double) (IN - 16), 0, 1));
        setPos(go.x, home.y, go.z);
        if (since < IN) return;
        BlockPos o = BlockPos.containing(home);
        if (form() == RUN) HermitPlace.BELL.lifts(level, BlockPos.containing(tower()), Direction.NORTH);
        else for (var e : arena().blocks().entrySet()) if (Math.abs(e.getKey().getZ() - HermitPlace.ROW) <= 1 && e.getKey().getY() >= 0 && !e.getValue().isAir() && Math.abs(e.getKey().getX() + home.x - aim.x) <= 2.6) level.setBlock(o.offset(e.getKey()), Blocks.AIR.defaultBlockState(), 2 | 16);
        int to = Math.min(form() + 1, LAST);
        form(to);
        entityData.set(HOUSE, WEARS[to].ordinal());
        act(great() ? Act.RISES : Act.TURNS);
        rest = 30;
    }

    // ---- Up on its legs ----

    private @Nullable ServerPlayer wants(ServerLevel level) {
        ServerPlayer best = null;
        for (ServerPlayer p : fighters(level)) if (best == null || p.distanceToSqr(this) < best.distanceToSqr(this)) best = p;
        return best;
    }

    /** It keeps its door toward whoever's nearest, and goes for them from there. */
    private void turns(ServerLevel level) {
        ServerPlayer p = wants(level);
        if (p == null) return;
        Vec3 off = p.position().subtract(position()).multiply(1, 0, 1);
        double far = off.length(), slow = great() ? 1.4 : 5;
        face(p.position(), (float) slow);
        way = Direction.fromYRot(getYRot());
        boolean over = aloft(p) && p.getY() > home.y + 4;
        if (far > (great() ? 11 : 4.5) && since % 200 < 140) {
            Vec3 to = position().add(off.normalize().scale(house() == House.OVEN ? 0.07 : great() ? 0.11 : 0.2));
            setPos(clampX(to), home.y, clampZ(to));
        }
        if (since % 14 == 0) sound(SoundEvents.SPIDER_STEP, great() ? 1.6f : 1, great() ? 0.4f : 0.6f);
        if (great()) quiet = far > 22 ? quiet + 1 : 0;
        if (quiet > ticks("left_alone", 200) && great()) {
            // Left alone, it sits.
            quiet = 0;
            begin(Act.SETTLES, p);
            return;
        }
        if (rest > 0) return;
        if (house() == House.BARE) {
            if (flings-- > 0) begin(Act.FLINGS, p);
            else act(Act.LOOKS);
            return;
        }
        if (over && house() == House.BATH && far < 14) begin(Act.STEAMS, p);
        else if (over || far > 26) begin(house() == House.BATH ? Act.STEAMS : Act.FLINGS, p);
        else switch (house()) {
            case BATH -> {
                Vec3 at = relative(p.position());
                boolean under = Math.abs(at.x) < 10.8 && at.z > -5 && at.z < 3.2, beside = Math.abs(at.x) >= 8 && Math.abs(at.z) < 7;
                if (under && last != Act.SETTLES) begin(Act.SETTLES, p);
                else if (under || beside) begin(Act.SIDLES, p);
                else if (far < 10 && at.z > 0) begin(random.nextInt(4) == 0 ? Act.SHOVES : Act.SLAMS, p);
                else if (last != Act.SETTLES && random.nextInt(160) == 0) begin(Act.SETTLES, p);
            }
            case TOWER -> {
                if (far < 16 && last != Act.TOPPLES) begin(Act.TOPPLES, p);
                else if (far < 8) begin(Act.SLAMS, p);
                else if (far < 18 && random.nextInt(60) == 0) begin(Act.TOPPLES, p);
            }
            case BOAT -> {
                if (far < 9) begin(Act.CIRCLES, p);
            }
            case OVEN -> {
                if (far < 7) begin(Act.COUGHS, p);
            }
            default -> {
                if (far < 5.5) begin(Act.SLAMS, p);
            }
        }
    }

    private double clampX(Vec3 to) {
        return Math.clamp(to.x, home.x - (great() ? 14 : 24), home.x + (great() ? 14 : 24));
    }

    private double clampZ(Vec3 to) {
        return great() ? Math.clamp(to.z, home.z + 1, home.z + (house() == House.BATH ? 21 : 26)) : Math.clamp(to.z, home.z - 8, home.z + 33);
    }

    /** A place as it stands now, to its left and in front of it. */
    private Vec3 relative(Vec3 p) {
        Vec3 o = p.subtract(position()), f = way();
        return new Vec3(o.x * f.z - o.z * f.x, o.y, o.dot(f));
    }

    private void begin(Act what, ServerPlayer p) {
        last = what;
        aim = p.position();
        act(what);
    }

    private void ends(ServerLevel level, int after) {
        rest = after;
        act(Act.TURNS);
    }

    private double reach() {
        return house() == House.TUB ? 3 : 6;
    }

    private void slams(ServerLevel level) {
        boolean out = act() == Act.SHOVES;
        int lands = out ? SHOVE : SLAM;
        if (since < lands - 8) face(aim, 2);
        Zone zone = Zone.fan(position().add(way().scale(great() ? 3.4 : 1.4)), getYRot(), reach(), 90);
        if (since == lands - 8) mark(level, zone, 8);
        if (since == 4) sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.6f, 0.5f);
        if (since == lands) {
            strike(level, zone, out ? number("shove", 2) : number("slam", 4), true, out ? 5 : 1.6, 0.35);
            sound(out ? SoundEvents.PLAYER_ATTACK_SWEEP : SoundEvents.ANVIL_LAND, 1.6f, 0.5f);
        }
        if (since >= lands + 20) ends(level, ticks("rest", 34));
    }

    private void sidles(ServerLevel level) {
        Vec3 f = way(), side = new Vec3(f.z, 0, -f.x);
        if (since == 1) turnsSame = relative(aim).x < 0 ? -1 : 1;
        Vec3 along = side.scale(turnsSame), from = position().subtract(f).add(along.scale(-10.5));
        if (since == 1) {
            // As far as it can go that way.
            Vec3 to = position().add(along.scale(10));
            aim = new Vec3(clampX(to), home.y, clampZ(to));
            left = 0;
            mark(level, Zone.lane(from, Zone.yaw(along), 21 + aim.subtract(position()).dot(along), 8), SIDLE);
            sound(SoundEvents.WOODEN_DOOR_OPEN, 2, 0.4f);
        }
        if (since < SIDLE) return;
        int n = since - SIDLE;
        if (n < 20) {
            Vec3 step = position().add(along.scale(0.5));
            if (aim.subtract(position()).dot(along) > 0.5) setPos(step.x, home.y, step.z);
            strike(level, Zone.lane(position().subtract(f).add(along.scale(-10.5)), Zone.yaw(along), 21.5, 8), number("sidle", 3), true, 2.2, 0.4);
            if (n % 4 == 0) sound(SoundEvents.SPIDER_STEP, 2, 0.4f);
        }
        if (n >= 30) ends(level, ticks("rest", 34));
    }

    /** Its house, as it'll be when it's down. */
    private Zone footprint() {
        Vec3 f = way.getUnitVec3();
        return house() == House.BATH ? Zone.lane(position().add(f.scale(-1)).add(new Vec3(f.z, 0, -f.x).scale(-10.5)), Zone.yaw(new Vec3(f.z, 0, -f.x)), 21, 7).tall(1, 4) : Zone.disc(position(), 4.4).tall(1, 6);
    }

    /** Square to the four ways, and on a block of its own. */
    private void squares() {
        if (since == 1) {
            way = Direction.fromYRot(getYRot());
            aim = Vec3.atBottomCenterOf(BlockPos.containing(clampX(position()), home.y, clampZ(position())));
        }
        turn(way.toYRot(), 6);
        Vec3 go = aim.subtract(position());
        Vec3 to = go.length() < 0.2 ? aim : position().add(go.normalize().scale(0.2));
        setPos(to.x, home.y, to.z);
    }

    private void settles(ServerLevel level) {
        squares();
        if (since == 6) sound(SoundEvents.WOODEN_DOOR_CLOSE, 2, 0.4f);
        if (since == 12) mark(level, footprint(), SETTLE - 12);
        if (since < SETTLE) return;
        for (ServerPlayer p : strike(level, footprint(), number("settle", 6), false, 0, 0)) {
            Vec3 at = in(p.position()), out = HermitPlace.without(new Vec3(Math.clamp(at.x, -9, 9), 0, 5.5), position(), way);
            p.teleportTo(out.x, home.y, out.z);
        }
        sound(SoundEvents.GENERIC_EXPLODE.value(), 1.6f, 0.6f);
        level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.4, getZ(), 60, 7, 0.2, 4, 0.05);
        puts(level);
        act(Act.OPEN);
    }

    private void steams(ServerLevel level) {
        Vec3 f = way(), side = new Vec3(f.z, 0, -f.x);
        if (since == 1) sound(SoundEvents.FIRE_EXTINGUISH, 3, 0.6f);
        for (int k = -1; k <= 1; k++) {
            Vec3 at = position().subtract(f).add(side.scale(k * 7));
            if (since < STEAM && since % 3 == 0) level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 12, at.z, 3, 0.6, 0.2, 0.6, 0.02);
            if (since == STEAM) level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 15, at.z, 90, 1.2, 3, 1.2, 0.05);
            if (since < STEAM || since > STEAM + 12) continue;
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && Zone.disc(at, 3.4).tall(-5, 16 + 5).holds(p) && hit(level, p, number("steam", 2), false)) {
                wet.put(p.getUUID(), ticks("wet", 120));
                p.stopFallFlying();
            }
        }
        if (since == STEAM) sound(SoundEvents.LAVA_EXTINGUISH, 3, 0.5f);
        if (since >= STEAM + 30) ends(level, ticks("rest", 34));
    }

    private void sweeps(ServerLevel level) {
        if (since == 2) sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 2, 0.5f);
        if (since == SWEEP) for (ServerPlayer p : level.players()) {
            Vec3 at = in(p.position());
            if (!Blows.fair(p) || inside(p) || at.y < 3.5 || Math.abs(at.x) > 12.5 || at.z < -7 || at.z > 5 || !hit(level, p, number("sweep", 2), true)) continue;
            Blows.push(p, way.getUnitVec3(), 5, 0.4);
        }
        if (since >= SWEEP + 14) act(within(level).isEmpty() ? Act.OPEN : Act.HOLDS);
    }

    // ---- With somebody in the house ----

    private void holds(ServerLevel level) {
        List<ServerPlayer> all = within(level);
        for (ServerPlayer p : all) join(p);
        quiet = all.isEmpty() ? quiet + 1 : 0;
        if (quiet >= ticks("empty", 120)) {
            quiet = 0;
            act(Act.RISES);
            return;
        }
        if (since < ticks("inside_rest", 64) || all.isEmpty()) return;
        if (house() == House.TOWER) {
            if (last == Act.SWINGS && left++ % 2 == 0) {
                // It goes round the post to somewhere else on it.
                entityData.set(COIL, (entityData.get(COIL) + 1 + random.nextInt(2)) % HermitPlace.COILS.length);
                parts.forEach(c -> c.fly(position().add(0, coil(), 0), 16, 0));
                sound(SoundEvents.SLIME_SQUISH, 2, 0.5f);
                last = null;
                since = 20;
                return;
            }
            last = Act.SWINGS;
            act(Act.SWINGS);
            return;
        }
        ServerPlayer p = all.get(random.nextInt(all.size()));
        room = Math.clamp(Math.round((float) in(p.position()).x / 7), -1, 1);
        boolean shuts = last == Act.SQUEEZES && random.nextInt(3) > 0;
        last = shuts ? Act.SHUTS : Act.SQUEEZES;
        act(last);
    }

    /** Its tail swells until there's no room for anybody else, but in the doorways and the holes in the walls. */
    private void squeezes(ServerLevel level) {
        if (since == 1) {
            parts.forEach(c -> c.state(1));
            sound(SoundEvents.SLIME_BLOCK_PLACE, 2, 0.4f);
        }
        if (since % 8 == 0 && since < SQUEEZE) for (Prop c : parts) level.playSound(null, c.blockPosition(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 0.9f, 0.5f + since / 60f);
        if (since == SQUEEZE) {
            for (ServerPlayer p : within(level)) {
                Vec3 at = in(p.position());
                int k = Math.clamp(Math.round((float) at.x / 7), -1, 1);
                if (Math.abs(at.x - k * 7) > 2.6 || at.z > (shut && k == room ? 3 : 1.5)) continue;
                hit(level, p, number("squeeze", 4), false);
            }
            sound(SoundEvents.SLIME_ATTACK, 2, 0.4f);
        }
        if (since < SQUEEZE + 10) return;
        parts.forEach(c -> c.state(0));
        opens(level);
        act(Act.HOLDS);
    }

    /** The bell draws aside, and sweeps round at whatever height its tail is. Its clapper hangs still, so there's only a dull knock. */
    private void swings(ServerLevel level) {
        double at = home.y + coil();
        if (since == 1 && bell != null) {
            bell.state(1);
            sound(SoundEvents.COPPER_HIT, 2, 0.5f);
        }
        if (bell != null && since <= SWING) bell.setPos(getX(), at + 1.2 + (bell.getY() - at - 1.2) * 0.8, getZ());
        if (since >= SWING - 4 && since <= SWING + 8) for (ServerPlayer p : within(level)) if (p.getY() < at + 2.2 && p.getY() + p.getBbHeight() > at - 0.4 && hit(level, p, number("swing", 4), false)) level.playSound(null, p.blockPosition(), SoundEvents.COPPER_HIT, SoundSource.HOSTILE, 2, 0.4f);
        if (since < SWING + 26) return;
        if (bell != null) {
            bell.state(0);
            bell.setPos(getX(), home.y + 12, getZ());
        }
        act(Act.HOLDS);
    }

    /** Down it comes, all eighteen blocks of it. It lies there a while, and then it's sat upright with its door open. */
    private void topples(ServerLevel level) {
        if (since < 20) face(foe(level) == null ? aim : foe(level).position(), 5);
        if (since == 20) {
            left = Math.round(getYRot() * 10);
            mark(level, Zone.lane(position(), getYRot(), 18, 7), TOPPLE - 20);
        }
        if (since == 4) sound(SoundEvents.WOODEN_DOOR_OPEN, 3, 0.3f);
        if (since == TOPPLE) {
            strike(level, Zone.lane(position(), getYRot(), 18, 7).tall(1.5, 5), number("topple", 6), false, 1.6, 0.4);
            sound(SoundEvents.GENERIC_EXPLODE.value(), 2, 0.5f);
            for (int k = 2; k <= 18; k += 2) {
                Vec3 at = position().add(way().scale(k));
                level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.3, at.z, 12, 1.8, 0.1, 1.8, 0.05);
            }
        }
        if (since < TOPPLE + 80) return;
        if (since == TOPPLE + 80) left = since;
        int n = since - TOPPLE - 80;
        if (n == 0) aim = Vec3.atBottomCenterOf(BlockPos.containing(clampX(position()), home.y, clampZ(position())));
        turn(Direction.fromYRot(getYRot()).toYRot(), 6);
        if (n < 20) return;
        setPos(aim.x, home.y, aim.z);
        entityData.set(COIL, 0);
        puts(level);
        act(Act.OPEN);
    }

    // ---- With hardly anything on ----

    /** It goes round and round with an oar out. Its middle is the only place that's safe. */
    private void circles(ServerLevel level) {
        if (since == 1) {
            aim = position().add(way().scale(4));
            mark(level, Zone.ring(aim, 2.2, 5.8), CIRCLE);
            sound(SoundEvents.WOODEN_DOOR_OPEN, 1.6f, 0.7f);
        }
        if (since < CIRCLE) return;
        int n = since - CIRCLE;
        if (n <= 28) {
            Vec3 from = position().subtract(aim);
            double a = Math.atan2(from.z, from.x) + Math.PI * 2 / 28;
            Vec3 to = aim.add(Math.cos(a) * 4, 0, Math.sin(a) * 4);
            turn(Zone.yaw(to.subtract(position())));
            setPos(to.x, home.y, to.z);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && Zone.disc(position(), 2.4).holds(p) && Zone.ring(aim, 2.2, 5.8).holds(p) && hit(level, p, number("circle", 3), true)) Blows.push(p, p.position().subtract(aim), 2, 0.35);
            if (n % 4 == 0) sound(SoundEvents.SPIDER_STEP, 1.4f, 0.6f);
        }
        if (n >= 40) ends(level, ticks("rest_bare", 26));
    }

    private void coughs(ServerLevel level) {
        if (since < COUGH - 8) face(aim, 4);
        Zone zone = Zone.fan(position().add(way().scale(1)), getYRot(), 6, 32);
        if (since == COUGH - 8) mark(level, zone, 8);
        if (since == 2) sound(SoundEvents.FURNACE_FIRE_CRACKLE, 3, 0.6f);
        if (since == COUGH) {
            strike(level, zone, number("cough", 2), true, 1, 0.2);
            sound(SoundEvents.FIRECHARGE_USE, 1.6f, 0.5f);
            Vec3 at = position().add(way().scale(3.6));
            level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 1, at.z, 70, 1.5, 0.6, 1.5, 0.03);
        }
        if (since >= COUGH + 22) ends(level, ticks("rest_bare", 26));
    }

    private void flings(ServerLevel level) {
        if (since < 12) {
            ServerPlayer p = wants(level);
            if (p != null) aim = p.position();
            face(aim, 12);
        }
        Vec3 foot = ground(level, new Vec3(aim.x, home.y, aim.z));
        if (since == 12) mark(level, Zone.disc(foot, 1.7), FLING - 6);
        if (since == FLING) sound(SoundEvents.SAND_BREAK, 2, 0.6f);
        if (since >= FLING && since < FLING + 6) {
            Vec3 at = position().add(0, 2.5, 0).lerp(aim.add(0, 1, 0), (since - FLING + 1) / 6.0);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, AbyssBlocks.VIOLET_SILT.get().defaultBlockState()), at.x, at.y, at.z, 24, 0.4, 0.4, 0.4, 0.05);
        }
        if (since == FLING + 5) strike(level, Zone.disc(foot, 1.7).tall(1.5, 12), number("fling", 2), true, 0.8, 0.2);
        if (since >= FLING + 24) ends(level, ticks("rest_bare", 26));
    }

    // ---- The end of it ----

    /** It doesn't die. It goes to the smallest shell there is, and gets as much of itself into that as will go. */
    private void jams(ServerLevel level) {
        if (since == 1) {
            entityData.set(HOUSE, House.BARE.ordinal());
            sound(SoundEvents.SHIELD_BREAK.value(), 2, 0.6f);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BRICKS.defaultBlockState()), getX(), getY() + 1.6, getZ(), 90, 1.4, 1, 1.4, 0.2);
        }
        if (since < 20) return;
        Vec3 to = shell(0).add(0, 0, 1.4), o = to.subtract(position()).multiply(1, 0, 1);
        if (o.length() > 0.4) {
            face(to, 14);
            Vec3 at = position().add(o.normalize().scale(0.34));
            setPos(at.x, home.y, at.z);
            if (since % 5 == 0) sound(SoundEvents.SPIDER_STEP, 1.6f, 0.6f);
            return;
        }
        setPos(to.x, home.y, to.z);
        turn(0);
        level.setBlock(BlockPos.containing(shell(0)), Blocks.AIR.defaultBlockState(), 2);
        sound(SoundEvents.SLIME_SQUISH, 2, 0.6f);
        remember(level, "kept", 1);
        spills(level, "yesod_find", home.add(0, 0.6, 4), 2);
        beaten(level);
        for (ServerPlayer p : new ArrayList<>(fighters(level))) leave(p);
        begun = false;
        act(Act.KEPT);
    }

    @Override
    protected boolean barred() {
        return act() != Act.KEPT;
    }

    // ---- For the tests, and the film ----

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        if (what.startsWith("STAGE_")) {
            int to = Integer.parseInt(what.substring(6));
            if (down()) lifts(level);
            setHealth((float) (getMaxHealth() * (to == 0 ? 1 : MARKS[to - 1])));
            stage(level, to == TOWER ? TOWER : to < TOWER ? BATH : 3);
            form(to);
            entityData.set(HOUSE, WEARS[to].ordinal());
            begun = true;
            if (to != BATH && to != TOWER) act(Act.TURNS);
            rest = 1000;
            return;
        }
        ServerPlayer p = wants(level);
        for (Act a : Act.values()) if (a.name().equals(what)) {
            begun = true;
boolean sat = switch (a) {
                case SITS, OPEN, HOLDS, SQUEEZES, SHUTS, SWINGS, SWEEPS -> true;
                default -> false;
            };
            if (sat && great()) puts(level);
            else if (a != Act.RISES) lifts(level);
            if (a == Act.HOLDS) opens(level);
            if (p != null) {
                aim = p.position();
                room = Math.clamp(Math.round((float) in(aim).x / 7), -1, 1);
            }
            act(a);
        }
    }

    public @Nullable Prop claw() {
        return door;
    }

    public List<Prop> parts() {
        return parts;
    }

    /** Where a place in its house is, for the tests. */
    public Vec3 place(double x, double y, double z) {
        return HermitPlace.without(new Vec3(x, y, z), position(), way);
    }

    @Override
    public boolean isInvulnerable() {
        return act() == Act.KEPT || super.isInvulnerable();
    }
}
