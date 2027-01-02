package darktorch.abyss.mob;

import darktorch.abyss.AbyssRules;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A lesser Ophan: a wheel within a wheel about a block across, that flies, burns whatever comes too near, and has just
 * one of Abaddon's attacks. Which one can be told by its rings.
 */
public class LesserOphan extends Monster {
    /** Chokmah's five, and then the one that belongs to each floor from Binah down ({@link FloorAngels}). Saved by number, so new ones go at the end. */
    public enum Kind {
        GAZE, EMBER, GRACE, SUNFALL, PULL, WEIGH, STORM, MIRROR, FLASH, RAISE, SWAP, TIDE, SNUFF;

        /** Whether it's one floor's own. */
        public boolean own() {
            return ordinal() > PULL.ordinal();
        }
    }

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(LesserOphan.class, EntityDataSerializers.INT);
    /** Whether it's attacking, for the model. */
    private static final EntityDataAccessor<Boolean> ACTING = SynchedEntityData.defineId(LesserOphan.class, EntityDataSerializers.BOOLEAN);

    private static final double BURN = 1.5;
    private static final int GAZE_LOCK = 24, GAZE_FIRE = 32, RISE = 16, SUNS = 34, PULL = 60;
    private static final float GAZE_DAMAGE = 12, SLAM_DAMAGE = 10, SUN_DAMAGE = 12;

    /** How long one that was set there for a faller stays, however far off they still are. */
    private int waits;

    /** Client only: the age at which its present attack was first seen, or -1. */
    public int actingSince = -1;

    private int act = -1, rest = 40;
    private Vec3 aim = Vec3.ZERO;
    private final List<Vec3> marks = new ArrayList<>();
    /** How far the shockwave of a slam has run, or -1. */
    private double wave = -1;
    private Vec3 waveFrom = Vec3.ZERO;
    /** Malkuth's: what it's about to put out. */
    List<BlockPos> lights = List.of();

    public LesserOphan(EntityType<? extends LesserOphan> type, Level level) {
        super(type, level);
        setNoGravity(true);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 18).add(Attributes.ARMOR, 4).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.whenTurning(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(KIND, 0);
        builder.define(ACTING, false);
    }

    public Kind kind() {
        return Kind.values()[Math.floorMod(entityData.get(KIND), Kind.values().length)];
    }

    public void setKind(Kind kind) {
        entityData.set(KIND, kind.ordinal());
    }

    public boolean acting() {
        return entityData.get(ACTING);
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new ChokmahMobs.EyeGoal(this));
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
        setKind(FloorAngels.pick(level.getLevel(), blockPosition(), random));
        FloorAngels.toughen(this);
        return super.finalizeSpawn(level, difficulty, reason, group);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Kind", kind().ordinal());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        entityData.set(KIND, in.getIntOr("Kind", 0));
    }

    /** Set where somebody is about to be, who may still be far over it. */
    void waits() {
        waits = 20 * 20;
    }

    /** Somebody is being held where it can reach them. */
    void rouse(Player p) {
        setTarget(p);
        if (act < 0) rest = 0;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return waits <= 0 && super.removeWhenFarAway(distance);
    }

    Vec3 middle() {
        return position().add(0, getBbHeight() / 2, 0);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (waits > 0) waits--;
        LivingEntity target = getTarget();
        if (tickCount % 10 == 0)
            for (Player p : level.getEntitiesOfClass(Player.class, new AABB(middle(), middle()).inflate(BURN + 1)))
                if (AbyssRules.canHurt(p) && p.getBoundingBox().getCenter().distanceTo(middle()) < BURN + 0.6) {
                    p.igniteForSeconds(3);
                    p.hurtServer(level, damageSources().inFire(), 2f);
                }
        wave(level);
        if (target == null || !target.isAlive()) {
            stop(30);
            Vec3 drift = new Vec3(Math.sin(tickCount * 0.02 + getId()), Math.sin(tickCount * 0.05) * 0.4, Math.cos(tickCount * 0.017 + getId()));
            move(drift.scale(0.05), 0.1);
            return;
        }
        lookAt(target, 20, 20);
        if (act < 0) {
            hover(target);
            if (--rest <= 0 && distanceTo(target) < (kind() == Kind.PULL ? reach(target) + 2 : 22) && hasLineOfSight(target)) {
                if (!FloorAngels.ready(level, this, target)) {
                    rest = 20;
                    return;
                }
                act = 0;
                entityData.set(ACTING, true);
                playSound(SoundEvents.BLAZE_AMBIENT, 1.2f, 0.6f + kind().ordinal() % 5 * 0.15f);
            }
            return;
        }
        switch (kind()) {
            case GAZE -> gaze(level, target);
            case EMBER -> embers(level, target);
            case GRACE -> grace(level, target);
            case SUNFALL -> sunfall(level, target);
            case PULL -> pull(level, target);
            default -> FloorAngels.step(level, this, target, act);
        }
        act = act < 0 ? act : act + 1;
    }

    void stop(int pause) {
        if (act >= 0) entityData.set(ACTING, false);
        act = -1;
        marks.clear();
        rest = Math.max(rest, pause);
    }

    /** Each kind's own colour, for its attack and the glow round it. */
    public int colour() {
        return switch (kind()) { case GAZE -> 0xFF3C28; case EMBER -> 0xFF8A28; case GRACE -> 0x78C4FF; case SUNFALL -> 0xFFD048; case PULL -> 0x58F0A8;
            case WEIGH -> 0xF2EDD9; case STORM -> 0xB4D8FF; case MIRROR -> 0xFF2626; case FLASH -> 0xFFF4C8; case RAISE -> 0xFF73B3; case SWAP -> 0xFFBF40; case TIDE -> 0xB259FF; case SNUFF -> 0xFF6A2A; };
    }

    /** Dust in this Ophan's colour gives an attack its body; {@link #light} gives it its glow. */
    private DustParticleOptions dust(float size) {
        return new DustParticleOptions(colour(), size);
    }

    /** A mote of this Ophan's own light, bright in any darkness: it drifts by the given amount over its few ticks. */
    void light(ServerLevel level, double x, double y, double z, double spread, double drift, int ticks) {
        x += random.nextGaussian() * spread;
        y += random.nextGaussian() * spread;
        z += random.nextGaussian() * spread;
        level.sendParticles(new TrailParticleOption(new Vec3(x, y + drift, z), colour(), ticks + random.nextInt(4)), x, y, z, 1, 0, 0, 0, 0);
    }

    /** Flight is all its own doing, so slowness has to be taken off here to count. */
    void move(Vec3 wish, double ease) {
        var slow = getEffect(net.minecraft.world.effect.MobEffects.SLOWNESS);
        if (slow != null) wish = wish.scale(Math.max(0.1, 1 - 0.15 * (slow.getAmplifier() + 1)));
        setDeltaMovement(getDeltaMovement().lerp(wish, ease));
        needsSync = true;
    }

    /** Circles at a distance and a little above, bobbing, and climbs over whatever's in the way. */
    private void hover(LivingEntity target) {
        double a = tickCount * 0.025 + getId() * 1.7, r = 6.5;
        Vec3 goal = target.position().add(Math.cos(a) * r, 3 + Math.sin(tickCount * 0.08) * 0.6, Math.sin(a) * r), to = goal.subtract(position());
        Vec3 wish = to.normalize().scale(Math.min(0.32, to.length() * 0.12));
        if (horizontalCollision) wish = wish.add(0, 0.25, 0);
        move(wish, 0.15);
    }

    // ---- One attack each ----

    /** A red line marks you, stops following, and then a beam goes where it stopped. */
    private void gaze(ServerLevel level, LivingEntity target) {
        move(Vec3.ZERO, 0.3);
        if (act < GAZE_LOCK) aim = target.getBoundingBox().getCenter();
        Vec3 from = middle(), dir = aim.subtract(from).normalize();
        HitResult wall = level.clip(new ClipContext(from, from.add(dir.scale(30)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        double reach = wall.getLocation().distanceTo(from);
        if (act < GAZE_FIRE) {
            if (act % 2 == 0) for (double d = 0.8; d < reach; d += act >= GAZE_LOCK ? 0.4 : 0.9) light(level, from.x + dir.x * d, from.y + dir.y * d, from.z + dir.z * d, 0, 0, 1);
            if (act == GAZE_LOCK) playSound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1f, 0.6f);
            return;
        }
        for (double d = 0.6; d < reach; d += 0.4) level.sendParticles(dust(2f), from.x + dir.x * d, from.y + dir.y * d, from.z + dir.z * d, 2, 0.06, 0.06, 0.06, 0);
        for (double d = 0.6; d < reach; d += 0.2) light(level, from.x + dir.x * d, from.y + dir.y * d, from.z + dir.z * d, 0.07, 0, 6);
        for (double d = 0.6; d < reach; d += 1.2) level.sendParticles(ParticleTypes.FLAME, from.x + dir.x * d, from.y + dir.y * d, from.z + dir.z * d, 1, 0.05, 0.05, 0.05, 0.01);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, from.add(dir.scale(reach))).inflate(1), e -> e instanceof Player && AbyssRules.canHurt(e)))
            if (e.getBoundingBox().inflate(0.35).clip(from, from.add(dir.scale(reach))).isPresent()) {
                e.igniteForSeconds(3);
                e.hurtServer(level, damageSources().mobAttack(this), GAZE_DAMAGE + FloorAngels.beam(this));
            }
        playSound(SoundEvents.BLAZE_SHOOT, 1.4f, 0.5f);
        rest = 60;
        stop(60);
    }

    /** Throws a ring of small fireballs outward, tilted so that some of it always comes your way. */
    private void embers(ServerLevel level, LivingEntity target) {
        move(Vec3.ZERO, 0.3);
        Vec3 from = middle();
        if (act < 20) {
            level.sendParticles(ParticleTypes.SMALL_FLAME, from.x, from.y, from.z, 4, 0.6, 0.6, 0.6, 0.02);
            return;
        }
        Vec3 at = target.getBoundingBox().getCenter().subtract(from).normalize(), side = at.cross(new Vec3(0, 1, 0)).normalize();
        int n = 10;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            Vec3 dir = at.scale(Math.cos(a)).add(side.scale(Math.sin(a)));
            WheelFire ball = new WheelFire(level, this, dir, false);
            ball.setPos(from.add(dir.scale(1.1)));
            level.addFreshEntity(ball);
        }
        playSound(SoundEvents.BLAZE_SHOOT, 1.4f, 0.8f);
        rest = 80;
        stop(80);
    }

    /** Rises over you, hangs, and falls like a stone; the ground rings with it, and the ring can be jumped. */
    private void grace(ServerLevel level, LivingEntity target) {
        if (act < RISE) {
            Vec3 to = target.position().add(0, 7, 0).subtract(position());
            move(to.normalize().scale(Math.min(0.7, to.length() * 0.3)), 0.4);
            return;
        }
        if (act < RISE + 8) {
            move(Vec3.ZERO, 0.6);
            for (int i = 0; i < 6; i++) light(level, getX(), getY(), getZ(), 0.35, -0.8, 8);
            return;
        }
        setDeltaMovement(0, -1.3, 0);
        needsSync = true;
        if (onGround() || verticalCollision) {
            wave = 0.5;
            waveFrom = position();
            level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.3, getZ(), 3, 0.4, 0.1, 0.4, 0);
            playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.2f, 0.8f);
            rest = 90;
            stop(90);
        } else if (act > RISE + 50) stop(60);
    }

    private void wave(ServerLevel level) {
        if (wave < 0) return;
        double before = wave;
        wave += 0.45;
        int n = (int) (wave * 9);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            double x = waveFrom.x + Math.cos(a) * wave, y = waveFrom.y + 0.15, z = waveFrom.z + Math.sin(a) * wave;
            if (i % 3 == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 1, 0, 0, 0, 0);
            else light(level, x, y, z, 0, 0.3, 5);
        }
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(waveFrom, waveFrom).inflate(wave + 1, 1.5, wave + 1))) {
            double d = Math.hypot(p.getX() - waveFrom.x, p.getZ() - waveFrom.z);
            if (d < before - 0.3 || d > wave + 0.3 || !p.onGround() || !AbyssRules.canHurt(p)) continue;
            p.hurtServer(level, damageSources().mobAttack(this), SLAM_DAMAGE + FloorAngels.slam(this));
            p.push((p.getX() - waveFrom.x) / d * 0.5, 0.45, (p.getZ() - waveFrom.z) / d * 0.5);
            p.syncVelocity = true;
        }
        if (wave > 7) wave = -1;
    }

    /** Marks spots on the ground around you; a moment later a small sun lands on each. */
    private void sunfall(ServerLevel level, LivingEntity target) {
        move(Vec3.ZERO, 0.2);
        if (act == 0)
            for (int i = 0; i < 4; i++) {
                Vec3 at = i == 0 ? target.position() : target.position().add((random.nextDouble() - 0.5) * 9, 0, (random.nextDouble() - 0.5) * 9);
                HitResult hit = level.clip(new ClipContext(at.add(0, 3, 0), at.add(0, -8, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                if (hit.getType() != HitResult.Type.MISS) marks.add(hit.getLocation());
            }
        for (Vec3 m : marks) {
            if (act < SUNS) {
                for (int k = 0; k < 6; k++) {
                    double a = k * Math.PI / 3 + act * 0.12;
                    light(level, m.x + Math.cos(a) * 1.6, m.y + 0.1, m.z + Math.sin(a) * 1.6, 0, 0, 6);
                }
                double y = m.y + (SUNS - act) * 0.45;
                level.sendParticles(dust(2.4f), m.x, y, m.z, 5, 0.3, 0.3, 0.3, 0);
                for (int k = 0; k < 9; k++) light(level, m.x, y, m.z, 0.3, -0.6, 9);
                level.sendParticles(ParticleTypes.FLAME, m.x, y, m.z, 2, 0.2, 0.2, 0.2, 0.005);
                continue;
            }
            level.sendParticles(ParticleTypes.LAVA, m.x, m.y + 0.2, m.z, 16, 0.8, 0.2, 0.8, 0);
            level.sendParticles(ParticleTypes.FLAME, m.x, m.y + 0.6, m.z, 50, 0.9, 0.5, 0.9, 0.05);
            level.playSound(null, BlockPos.containing(m), SoundEvents.FIRECHARGE_USE, getSoundSource(), 1f, 0.7f);
            for (Player p : level.getEntitiesOfClass(Player.class, new AABB(m, m).inflate(1.8), AbyssRules::canHurt)) {
                p.igniteForSeconds(4);
                p.hurtServer(level, damageSources().mobAttack(this), SUN_DAMAGE + FloorAngels.beam(this));
            }
        }
        if (act < SUNS) return;
        rest = 90;
        stop(90);
    }

    /** How far off a Pull Ophan has hold of someone: further when a Lift Ophan has them floating. For Balance. */
    private static double reach(LivingEntity e) {
        return LiftOphan.lifted(e) ? 24 : 14;
    }

    /** Drags you in toward its fire. */
    private void pull(ServerLevel level, LivingEntity target) {
        move(Vec3.ZERO, 0.4);
        Vec3 c = middle();
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(24), AbyssRules::canHurt)) {
            Vec3 to = c.subtract(p.getBoundingBox().getCenter());
            if (to.length() > reach(p) || !hasLineOfSight(p)) continue;
            Vec3 tug = to.normalize().scale(0.085);
            p.push(tug.x, tug.y * 0.8 + (p.onGround() ? 0.04 : 0.02), tug.z);
            p.syncVelocity = true;
            Vec3 from = p.getBoundingBox().getCenter();
            // A line of green sparks running from the player into the wheel, so it is plain what is pulling and which way.
            for (int n = 0; n < 8; n++) {
                double k = (act * 0.05 + n / 8.0) % 1;
                light(level, from.x + to.x * k, from.y + to.y * k, from.z + to.z * k, 0.05, 0, 5);
            }
        }
        if (act % 15 == 0) playSound(SoundEvents.PORTAL_TRIGGER, 0.3f, 1.8f);
        if (act < PULL) return;
        rest = 80;
        stop(80);
    }

    // ---- The rest ----

    private boolean returning;

    /** While the eye of Gevurah's is open, a blow goes back to whoever struck it. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (returning || !FloorAngels.open(this, act) || !(source.getEntity() instanceof LivingEntity by) || by == this || !isAlive()) return super.hurtServer(level, source, amount);
        returning = true;
        FloorAngels.back(level, this, by, amount);
        returning = false;
        return false;
    }

    /** For tests: one tick of its attack, as if it had got so far. */
    public void attack(ServerLevel level, LivingEntity at, int tick) {
        act = tick;
        FloorAngels.step(level, this, at, tick);
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BLAZE_DEATH;
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1f;
    }
}
