package darktorch.fight;

import darktorch.abyss.Bodies;
import darktorch.abyss.mob.Blows;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * What the Great Boar leaves on the ground: a patch of its victims' flowers where it bleeds, and in its later lives a length of dead bramble
 * where it has charged. Hold a flame to either for three seconds and it burns, and the fire goes on to whatever of the kind it touches.
 */
public class BoarFlowers extends Entity {
    private static final EntityDataAccessor<Boolean> BRAMBLE = SynchedEntityData.defineId(BoarFlowers.class, EntityDataSerializers.BOOLEAN);
    /** How near it is to catching, from 0 to 1; over that, it's alight. */
    private static final EntityDataAccessor<Float> CHAR = SynchedEntityData.defineId(BoarFlowers.class, EntityDataSerializers.FLOAT);
    /** Patches this near each other are one bed, and fire crosses this much from bramble. */
    public static final double BED = 5, FUSE = 5.5;
    private static final int ALIGHT = 24, HOLDS = 40;
    private int held, lit = -1, scratches;

    public BoarFlowers(EntityType<? extends BoarFlowers> type, Level level) {
        super(type, level);
    }

    public static BoarFlowers lay(ServerLevel level, Vec3 at, float yaw, boolean bramble) {
        BoarFlowers f = new BoarFlowers(FightMobs.BOAR_FLOWERS.get(), level);
        f.snapTo(at.x, at.y, at.z, yaw, 0);
        f.entityData.set(BRAMBLE, bramble);
        level.addFreshEntity(f);
        if (!bramble) {
            level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_BREATH, SoundSource.HOSTILE, 0.8f, 0.6f);
            level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, at.x, at.y + 0.4, at.z, 20, 1, 0.3, 1, 0);
        }
        return f;
    }

    public boolean bramble() {
        return entityData.get(BRAMBLE);
    }

    public float charred() {
        return entityData.get(CHAR);
    }

    public boolean burning() {
        return charred() > 1;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BRAMBLE, false);
        builder.define(CHAR, 0f);
    }

    /** Lights it, and in a moment everything it touches. */
    public void light() {
        if (lit >= 0) return;
        lit = 0;
        entityData.set(CHAR, 2f);
        level().playSound(null, blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.8f, 0.8f);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            if (burning() && tickCount % 2 == 0) for (int k = 0; k < 3; k++) level().addParticle(ParticleTypes.FLAME, getRandomX(0.5), getY() + 0.3, getRandomZ(0.5), 0, 0.05, 0);
            return;
        }
        if (lit >= 0) {
            lit++;
            // A bed goes up all at once. Along bramble, it runs.
            if (lit == 1 || lit == 6) for (BoarFlowers f : level.getEntitiesOfClass(BoarFlowers.class, getBoundingBox().inflate(6))) {
                double d = f.position().subtract(position()).horizontalDistance();
                if (f.bramble() || bramble() ? lit == 6 && d < FUSE : d < BED) f.light();
            }
            if (lit > ALIGHT) discard();
            return;
        }
        if (charred() > 0 && --held <= 0) entityData.set(CHAR, 0f);
        if (bramble() && scratches-- <= 0) for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().deflate(0.3, 0, 0.3))) if (Blows.fair(p)) {
            scratches = 20;
            Blows.hit(level, damageSources().thorns(this), p, 1);
            p.setDeltaMovement(p.getDeltaMovement().multiply(0.3, 1, 0.3));
        }
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand hand, Vec3 at) {
        if (!p.getItemInHand(hand).is(Bodies.FLAMES)) return InteractionResult.PASS;
        if (!(level() instanceof ServerLevel level) || lit >= 0) return InteractionResult.SUCCESS;
        held = HOLDS;
        // A blow breaks it off.
        if (p.hurtTime > 0) {
            entityData.set(CHAR, 0f);
            return InteractionResult.SUCCESS;
        }
        // Holding the button asks again every fourth tick.
        entityData.set(CHAR, charred() + 4f / Bodies.BURNS);
        level.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 0.4, getZ(), 4, 0.8, 0.1, 0.8, 0.01);
        if (charred() >= 1) light();
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {}

    @Override
    protected void readAdditionalSaveData(ValueInput in) {}
}
