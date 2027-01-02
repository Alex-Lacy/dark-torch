package darktorch.abyss.mob;

import darktorch.abyss.kin.Acting;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The furnace that goes about by itself: met rarely, and stronger than anything else that drifts over Gevurah. AL, 2 January: "just be a randomly
 * appearing mini-boss type creature (no health bar, just a rare stronger mob)". It spits as the floor's ghast does. It breathes in, and out again in
 * fire, and an arrow in its open mouth chokes it. And it goes out, and falls on you.
 */
public class FurnaceGhast extends Ghast implements Acting {
    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(FurnaceGhast.class, EntityDataSerializers.INT);
    /** What it's doing, in the order its renderer lists them. */
    public static final int REST = 0, SHOOT = 1, DRAW = 2, DRAWING = 3, BLAST = 4, CHOKE = 5, SNUFF = 6, FALL = 7, LAND = 8;
    /** How long each lasts, in ticks. A fall lasts until it lands, or this long. */
    private static final int[] LASTS = {0, 42, 24, 30, 44, 48, 20, 60, 57};
    /** When it spits; when its fire goes out of it, from and to; when what it fell on is thrown, and when it heaves itself up. */
    private static final int SPITS = 20, FIRE = 3, FIRED = 24, BURSTS = 3, HEAVES = 36;
    /** How far its breath draws and burns, and how wide, as the cosine of 25 degrees either side. */
    public static final double DRAWS = 18, BURNS = 15, WIDE = 0.906;
    private static final float BREATH = 17, WEIGHT = 27, RETURNED = 50;
    /** How far to either side of it a fall can be, and how far down. */
    private static final double ACROSS = 9, DOWN = 26;

    private int since;
    private final Set<Integer> burned = new HashSet<>();
    private @Nullable Vec3 under;

    public FurnaceGhast(EntityType<? extends Ghast> type, Level level) {
        super(type, level);
        xpReward = 40;
        // It keeps looking where it last looked, up or down, and breathes that way.
        lookControl = new LookControl(this) {
            @Override
            protected boolean resetXRotOnTick() {
                return false;
            }
        };
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.removeAllGoals(g -> g.getFlags().isEmpty());
        goalSelector.addGoal(1, new Works());
        targetSelector.removeAllGoals(g -> true);
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (t, l) -> distanceToSqr(t) < 48 * 48));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACT, REST);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ACT.equals(key)) since = tickCount;
    }

    @Override
    public int act() {
        return entityData.get(ACT);
    }

    @Override
    public int since() {
        return since;
    }

    @Override
    public int dies() {
        return 48;
    }

    /** Whether there's any fire to see in it. Shut, there isn't, until it bursts. */
    public boolean lit() {
        int a = act();
        return a != SNUFF && a != FALL && !(a == LAND && tickCount - since < BURSTS);
    }

    public void act(int what) {
        entityData.set(ACT, what);
        since = tickCount;
        switch (what) {
            case DRAW -> playSound(SoundEvents.BREEZE_INHALE, 4, 0.4f);
            case DRAWING -> playSound(SoundEvents.BREEZE_INHALE, 4, 0.6f);
            case BLAST -> {
                burned.clear();
                playSound(SoundEvents.BLAZE_SHOOT, 4, 0.4f);
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 2, 0.5f);
            }
            case CHOKE -> playSound(SoundEvents.GHAST_HURT, 5, 0.5f);
            case SNUFF -> {
                playSound(SoundEvents.FIRE_EXTINGUISH, 3, 0.5f);
                playSound(SoundEvents.IRON_TRAPDOOR_CLOSE, 3, 0.5f);
            }
            case LAND -> playSound(SoundEvents.ANVIL_LAND, 4, 0.5f);
            default -> {}
        }
    }

    /** Where its mouth is, and which way it's blowing. */
    public Vec3 mouth() {
        return position().add(0, 4.6, 0).add(Vec3.directionFromRotation(0, getYRot()).scale(2.7));
    }

    private Vec3 aim() {
        return Vec3.directionFromRotation(getXRot(), getYRot());
    }

    /** Whether something is in the way of its breath, this far out. */
    private boolean before(Entity e, double far) {
        Vec3 from = mouth(), to = e.getBoundingBox().getCenter().subtract(from);
        double d = to.length();
        if (d > far || d > 1.5 && to.scale(1 / d).dot(aim()) < WIDE) return false;
        return level().clip(new ClipContext(from, from.add(to), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
    }

    /**
     * Its breath takes hold of something, a tick at a time. Weaker than a walk, so anybody can step out of it sideways, and it lets go of whoever it
     * would otherwise drag off the land. A player's own game does this for them (GevurahSky).
     */
    public void draws(Entity e) {
        if (act() != DRAWING || e == this || !before(e, DRAWS)) return;
        Vec3 way = mouth().subtract(e.getBoundingBox().getCenter()).multiply(1, 0, 1);
        if (way.lengthSqr() < 1) return;
        way = way.normalize();
        boolean flies = e instanceof LivingEntity l && l.isFallFlying() || e instanceof Player p && p.getAbilities().flying;
        if (!flies && !land(e, way.scale(1.5)) && !(e instanceof ItemEntity)) return;
        Vec3 v = e.getDeltaMovement();
        if (v.dot(way) < 0.3) e.setDeltaMovement(v.add(way.scale(e.onGround() ? 0.06 : 0.025)));
    }

    /** Whether there's ground under where something would be, near enough to step down to. */
    private boolean land(Entity e, Vec3 moved) {
        Vec3 at = e.position().add(moved).add(0, 0.6, 0);
        return level().clip(new ClipContext(at, at.add(0, -4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e)).getType() != HitResult.Type.MISS;
    }

    @Override
    public void tick() {
        super.tick();
        if (!isAlive()) return;
        if (level() instanceof ServerLevel level) {
            if (act() != REST) work(level, tickCount - since);
        } else shows(tickCount - since);
    }

    /** What the others near it see of it: what it draws in, what it blows out, and where it's about to fall. */
    private void shows(int at) {
        Vec3 from = mouth(), aim = aim();
        int a = act();
        if (a == DRAWING || a == DRAW && at > 10) for (int i = 0; i < 5; i++) {
            Vec3 out = from.add(aim.scale(4 + random.nextDouble() * 12)).add(spread(3.5));
            Vec3 in = from.subtract(out).scale(0.09);
            level().addParticle(random.nextInt(3) == 0 ? ParticleTypes.FLAME : ParticleTypes.SMOKE, out.x, out.y, out.z, in.x, in.y, in.z);
        }
        if (a == BLAST && at >= FIRE && at <= FIRED) for (int i = 0; i < 46; i++) {
            Vec3 go = aim.add(spread(0.3)).normalize().scale(0.5 + random.nextDouble() * 0.9), out = from.add(spread(0.9)).add(go.scale(random.nextDouble() * 2));
            level().addParticle(i % 8 == 0 ? ParticleTypes.LARGE_SMOKE : i % 8 == 1 ? ParticleTypes.LAVA : ParticleTypes.FLAME, true, false, out.x, out.y, out.z, go.x, go.y, go.z);
        }
        if (a == CHOKE && at % 4 == 0) level().addParticle(ParticleTypes.LARGE_SMOKE, from.x, from.y, from.z, aim.x * 0.1, 0.05, aim.z * 0.1);
        if (a == SNUFF || a == FALL) {
            BlockHitResult ground = level().clip(new ClipContext(position(), position().add(0, -DOWN - 4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (ground.getType() != HitResult.Type.MISS) for (int i = 0; i < 6; i++) {
                double turn = random.nextDouble() * Math.TAU;
                level().addParticle(i < 4 ? ParticleTypes.SMALL_FLAME : ParticleTypes.LARGE_SMOKE, getX() + Math.cos(turn) * 3.4, ground.getLocation().y + 0.1, getZ() + Math.sin(turn) * 3.4, 0, 0.01, 0);
            }
        }
    }

    private Vec3 spread(double much) {
        return new Vec3(random.nextDouble() - 0.5, random.nextDouble() - 0.5, random.nextDouble() - 0.5).scale(much * 2);
    }

    /** One tick of whatever it's doing. */
    private void work(ServerLevel level, int at) {
        int a = act();
        LivingEntity t = getTarget();
        if (a != FALL && a != LAND) setDeltaMovement(getDeltaMovement().scale(0.7));
        if (t != null && (a == SHOOT && at < SPITS || a == DRAW)) face(t.getBoundingBox().getCenter(), 7);
        switch (a) {
            case SHOOT -> {
                if (at == SPITS && t != null && hasLineOfSight(t)) spit(level, t.getBoundingBox().getCenter());
            }
            case DRAWING -> {
                for (Entity e : level.getEntities(this, new AABB(mouth(), mouth()).inflate(DRAWS), e -> (e instanceof LivingEntity || e instanceof ItemEntity) && !(e instanceof Player) && !(e instanceof Ghast))) draws(e);
            }
            case BLAST -> {
                if (at >= FIRE && at <= FIRED) {
                    if (at < FIRE + 10) setDeltaMovement(getDeltaMovement().subtract(aim().scale(0.06)));
                    // The fire takes a moment to get there.
                    double reach = Math.min(BURNS, (at - FIRE + 1) * 1.6);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(mouth(), mouth()).inflate(reach), e -> harms(e) && !burned.contains(e.getId()) && before(e, reach))) {
                        burned.add(e.getId());
                        if (e.hurtServer(level, damageSources().mobAttack(this), BREATH)) e.igniteForSeconds(6);
                    }
                }
            }
            case CHOKE -> {
                if (at == 6 || at == 14 || at == 20) playSound(SoundEvents.IRON_TRAPDOOR_CLOSE, 3, 0.6f + at * 0.01f);
                setDeltaMovement(getDeltaMovement().add(0, -0.01, 0));
            }
            case SNUFF -> {
                // Gets over its spot, and hangs there a moment.
                if (under != null && at < 14) setDeltaMovement(new Vec3(under.x - getX(), 0, under.z - getZ()).scale(1.0 / Math.max(1, 14 - at)));
                else setDeltaMovement(Vec3.ZERO);
            }
            case FALL -> {
                setDeltaMovement(0, -Math.min(1.7, 0.2 + at * 0.14), 0);
                if (onGround() || verticalCollisionBelow) {
                    setDeltaMovement(Vec3.ZERO);
                    act(LAND);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.6, 1, 0.6), this::harms)) e.hurtServer(level, damageSources().mobAttack(this), WEIGHT);
                    return;
                }
            }
            case LAND -> {
                setDeltaMovement(0, at >= HEAVES ? 0.34 : -0.1, 0);
                if (at == BURSTS) burst(level);
            }
            default -> {}
        }
        if (at < LASTS[a]) return;
        act(a == DRAW ? DRAWING : a == DRAWING ? BLAST : a == SNUFF ? FALL : REST);
    }

    private boolean harms(LivingEntity e) {
        return e != this && !(e instanceof Enemy && e != getTarget()) && canAttack(e);
    }

    /** Every opening in it bursts: whoever's near is thrown off their feet, and the air goes up on four sides of it. */
    private void burst(ServerLevel level) {
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 3, 0.6f);
        level.sendParticles(ParticleTypes.LAVA, getX(), getY() + 2, getZ(), 40, 2.5, 1, 2.5, 0);
        level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 1, getZ(), 8, 3, 0.5, 3, 0);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4, 1, 4), this::harms)) {
            Vec3 away = e.position().subtract(position()).multiply(1, 0, 1);
            away = away.lengthSqr() < 0.01 ? Vec3.ZERO : away.normalize();
            e.setDeltaMovement(away.x * 0.35, 0.75, away.z * 0.35);
            e.needsSync = true;
            if (e instanceof net.minecraft.server.level.ServerPlayer p) p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(p));
        }
        for (int i = 0; i < 4; i++) GevurahFires.RisingAir.at(level, position().add(Math.cos(i * Math.PI / 2 + 0.8) * 5.5, 0, Math.sin(i * Math.PI / 2 + 0.8) * 5.5));
    }

    private void spit(ServerLevel level, Vec3 at) {
        Vec3 from = mouth().add(aim().scale(1.2));
        LargeFireball fire = new LargeFireball(level, this, at.subtract(from).normalize(), getExplosionPower()) {
            @Override
            protected void onHit(HitResult hit) {
                super.onHit(hit);
                if (level() instanceof ServerLevel l) GevurahFires.RisingAir.at(l, hit.getLocation());
            }
        };
        fire.setPos(from);
        level.addFreshEntity(fire);
        if (!isSilent()) level.levelEvent(null, 1016, blockPosition(), 0);
    }

    private void face(Vec3 at, float quick) {
        Vec3 to = at.subtract(position().add(0, 4.6, 0));
        float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z)), pitch = (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()));
        setYRot(getYRot() + Mth.clamp(Mth.wrapDegrees(yaw - getYRot()), -quick, quick));
        setXRot(Mth.clamp(pitch, -60, 60));
        yBodyRot = yHeadRot = getYRot();
    }

    /** Where it could fall on somebody: over land, with nothing in the way of it. Null where it can't. */
    public @Nullable Vec3 over(LivingEntity t) {
        double down = getY() - t.getY();
        if (down < 4 || down > DOWN - 4 || Math.hypot(t.getX() - getX(), t.getZ() - getZ()) > ACROSS) return null;
        // Land under the middle of it and under most of its edge, or it would fall past.
        int held = 0;
        for (int i = 0; i < 9; i++) {
            Vec3 at = new Vec3(t.getX() + (i % 3 - 1) * 1.8, t.getY() + 1, t.getZ() + (i / 3 - 1) * 1.8);
            boolean land = level().clip(new ClipContext(at, at.add(0, -4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS;
            if (land) held++;
            else if (i == 4) return null;
        }
        if (held < 6) return null;
        AABB there = getBoundingBox().move(t.getX() - getX(), 0, t.getZ() - getZ());
        if (!level().noCollision(this, getBoundingBox().minmax(there)) || !level().noCollision(this, there.setMinY(t.getY() + 2.5))) return null;
        return new Vec3(t.getX(), getY(), t.getZ());
    }

    /** Goes dark, and then falls there. */
    public void falls(Vec3 there) {
        under = there;
        act(SNUFF);
    }

    /** Whether a shot is going into its mouth, and its mouth is open. */
    private boolean swallows(Projectile shot) {
        int a = act();
        if (a != DRAWING && !(a == DRAW && tickCount - since > 12)) return false;
        Vec3 way = shot.getDeltaMovement();
        if (way.lengthSqr() < 0.01 || way.normalize().dot(aim()) > -0.5) return false;
        way = way.normalize();
        Vec3 to = mouth().subtract(shot.position());
        return to.subtract(way.scale(to.dot(way))).length() < 1.9;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        // Its own fire, sent back, hurts it a great deal. It kills a lesser one.
        if (source.getDirectEntity() instanceof LargeFireball && source.getEntity() instanceof Player p) return super.hurtServer(level, damageSources().playerAttack(p), RETURNED);
        boolean choked = source.getDirectEntity() instanceof Projectile shot && swallows(shot);
        boolean hurt = super.hurtServer(level, source, damage);
        if (hurt && choked && isAlive()) act(CHOKE);
        return hurt;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6f;
    }

    /** Drifts round whoever it's after, a little above them, and now and then does one of its three things. */
    private final class Works extends Goal {
        private int rests = 30, last;

        private Works() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return act() != REST || getTarget() != null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            rests = 30;
        }

        @Override
        public void tick() {
            if (act() != REST) {
                getMoveControl().setWait();
                rests = 30 + random.nextInt(25);
                return;
            }
            LivingEntity t = getTarget();
            if (t == null) return;
            face(t.getBoundingBox().getCenter(), 5);
            double d = distanceTo(t);
            if (tickCount % 30 == 0 || d > 26 && tickCount % 10 == 0) {
                double turn = Math.atan2(getZ() - t.getZ(), getX() - t.getX()) + (random.nextDouble() - 0.5) * 1.6, far = 6 + random.nextDouble() * 6;
                getMoveControl().setWantedPosition(t.getX() + Math.cos(turn) * far, t.getY() + 5 + random.nextDouble() * 5, t.getZ() + Math.sin(turn) * far, 1);
            }
            if (--rests > 0 || d > 64) return;
            boolean sees = hasLineOfSight(t);
            Vec3 there = last == SNUFF ? null : over(t);
            if (there != null && random.nextInt(3) > 0) {
                falls(there);
                last = SNUFF;
            } else if (sees && last != DRAW && mouth().distanceTo(t.getBoundingBox().getCenter()) < DRAWS - 3) act(last = DRAW);
            else if (sees) act(last = SHOOT);
            else rests = 10;
        }
    }
}
