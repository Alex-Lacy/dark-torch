package darktorch.abyss.kin;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Netzach's boar. It paws the ground three times and comes straight at where you were, through hedges as if they weren't there.
 * It can't turn once it's going, so step aside; stone stops it, and hurts it. Like everything here it gets up again.
 */
public class Boar extends Fighter {
    public static final int PAW = 1, CHARGE = 2, SKID = 3, GORE = 4;
    /** Its line is fixed this long before it goes. How far it runs, and how fast. */
    private static final int PAWS = 29, FIXED = 17, SKIDS = 27, GORES = 21, GORE_LANDS = 9;
    private static final double RUN = 30, FAST = 0.68, SEES = 22, NEAR = 3.4;
    private static final float TUSKS = 13, SIDEWAYS = 8, WALL = 8;

    private Vec3 way = Vec3.ZERO, from = Vec3.ZERO;
    private int rest;
    private boolean hit;

    public Boar(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public int dies() {
        return 27;
    }

    @Override
    protected void step(ServerLevel level) {
        if (rest > 0) rest--;
        LivingEntity t = getTarget();
        if (t != null && (!t.isAlive() || !AbyssRules.canHurt(t))) t = null;
        switch (act()) {
            case PAW -> paw(level, t);
            case CHARGE -> charge(level);
            case GORE -> {
                getNavigation().stop();
                if (at < GORE_LANDS && t != null) turn(t.position().subtract(position()), 6);
                if (at == GORE_LANDS) gore(level);
                if (at >= GORES) {
                    rest = 15;
                    act(0);
                }
            }
            case SKID -> {
                getNavigation().stop();
                setDeltaMovement(getDeltaMovement().multiply(0.82, 1, 0.82));
                if (at < 8) dust(level, 4);
                if (at >= SKIDS) {
                    rest = 25;
                    act(0);
                }
            }
            default -> look(level, t);
        }
    }

    private void look(ServerLevel level, @Nullable LivingEntity t) {
        if (t == null) return;
        getLookControl().setLookAt(t, 20, 20);
        double d = distanceTo(t);
        boolean sees = scents(level, t);
        if (rest == 0 && d < NEAR && sees) {
            getNavigation().stop();
            playSound(SoundEvents.HOGLIN_ANGRY, 1.2f, 0.8f);
            act(GORE);
        } else if (rest == 0 && d < SEES && sees && onGround() && Math.abs(t.getY() - getY()) < 4) {
            getNavigation().stop();
            way = t.position().subtract(position());
            playSound(SoundEvents.HOGLIN_ANGRY, 2, 0.6f);
            act(PAW);
        } else if (tickCount % 10 == 0 && d > 6) getNavigation().moveTo(t, 1);
    }

    /** Sees them, or smells them through a hedge, which is no more to it than air. */
    private boolean scents(ServerLevel level, LivingEntity t) {
        if (getSensing().hasLineOfSight(t)) return true;
        Vec3 a = getEyePosition(), to = t.getEyePosition().subtract(a);
        int steps = (int) Math.ceil(to.length() * 3);
        BlockPos last = null;
        for (int i = 1; i < steps; i++) {
            BlockPos p = BlockPos.containing(a.add(to.scale(i / (double) steps)));
            if (p.equals(last)) continue;
            last = p;
            var s = level.getBlockState(p);
            if (!gives(s) && !s.getCollisionShape(level, p).isEmpty()) return false;
        }
        return true;
    }

    private static boolean gives(net.minecraft.world.level.block.state.BlockState s) {
        return s.is(AbyssBlocks.BRAMBLE_HEDGE.get()) || s.is(net.minecraft.tags.BlockTags.LEAVES);
    }

    private void paw(ServerLevel level, @Nullable LivingEntity t) {
        getNavigation().stop();
        if (t != null && at <= FIXED) way = t.position().subtract(position());
        turn(way, 14);
        if (at == 4 || at == 11 || at == 18) {
            playSound(SoundEvents.HOGLIN_STEP, 1.6f, 0.6f);
            dust(level, 8);
        }
        if (at < PAWS) return;
        way = way.multiply(1, 0, 1).normalize();
        if (way.lengthSqr() < 0.5) way = Vec3.directionFromRotation(0, getYRot());
        from = position();
        hit = false;
        playSound(SoundEvents.HOGLIN_ATTACK, 2, 0.6f);
        act(CHARGE);
    }

    private void charge(ServerLevel level) {
        getNavigation().stop();
        turn(way, 30);
        if (level.getGameRules().get(GameRules.MOB_GRIEFING)) trample(level);
        if (at > 2 && horizontalCollision && getDeltaMovement().multiply(1, 0, 1).length() < FAST * 0.4) {
            // Stone is harder than it is.
            hurtServer(level, damageSources().flyIntoWall(), WALL);
            playSound(SoundEvents.GOAT_HORN_BREAK, 1.6f, 0.6f);
            dust(level, 16);
            act(SKID);
            return;
        }
        // Over the edge it goes on falling the way it was going. It doesn't run off one on purpose.
        boolean ground = false;
        for (int down = 0; down < 4 && !ground; down++) ground = !level.getBlockState(BlockPos.containing(position().add(way.scale(1.8)).add(0, -0.5 - down, 0))).getCollisionShape(level, BlockPos.ZERO).isEmpty();
        if (!ground || position().subtract(from).horizontalDistance() > RUN || at > 60) {
            act(SKID);
            return;
        }
        setDeltaMovement(way.x * FAST, getDeltaMovement().y, way.z * FAST);
        needsSync = true;
        if (at % 4 == 0) {
            playSound(SoundEvents.HOGLIN_STEP, 1.8f, 0.7f);
            dust(level, 5);
        }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.5).move(way.scale(0.7)), e -> e != this && e.isAlive() && !(e instanceof Boar) && AbyssRules.canHurt(e))) {
            if (!e.hurtServer(level, damageSources().mobAttack(this), TUSKS)) continue;
            Vec3 side = new Vec3(-way.z, 0, way.x);
            double which = Math.signum(e.position().subtract(position()).dot(side));
            e.setDeltaMovement(way.scale(0.7).add(side.scale(0.45 * (which == 0 ? 1 : which))).add(0, 0.5, 0));
            e.needsSync = true;
            playSound(SoundEvents.GOAT_RAM_IMPACT, 1.6f, 0.6f);
            hit = true;
        }
    }

    /** The hedges and vines it goes through. */
    private void trample(ServerLevel level) {
        var box = getBoundingBox().inflate(0.35, 0, 0.35).move(way.scale(1.1));
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY + 0.1, box.minZ), BlockPos.containing(box.maxX, box.maxY + 0.4, box.maxZ))) {
            if (gives(level.getBlockState(p))) level.destroyBlock(p, false, this);
        }
    }

    private void gore(ServerLevel level) {
        Vec3 ahead = Vec3.directionFromRotation(0, getYRot());
        playSound(SoundEvents.HOGLIN_ATTACK, 1.4f, 0.8f);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(2.2), e -> e != this && e.isAlive() && !(e instanceof Boar) && AbyssRules.canHurt(e))) {
            Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
            if (to.length() > 3.4 || to.normalize().dot(ahead) < 0.35 || !e.hurtServer(level, damageSources().mobAttack(this), SIDEWAYS)) continue;
            e.push(ahead.x * 0.3, 0.6, ahead.z * 0.3);
            e.needsSync = true;
        }
    }

    private void dust(ServerLevel level, int n) {
        level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), getX(), getY() + 0.1, getZ(), n, 0.6, 0.05, 0.6, 0.1);
    }

    /** Whether its last run caught anyone; for tests. */
    public boolean caught() {
        return hit;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.HOGLIN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HOGLIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HOGLIN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }
}
