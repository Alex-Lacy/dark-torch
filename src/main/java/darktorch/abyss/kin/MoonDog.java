package darktorch.abyss.kin;

import darktorch.abyss.Moon;
import darktorch.abyss.Yesod;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Bold and loud when the Moon is full: then a pack of them will have you. At the new Moon they're shy, and that's the one time a bone wins one. */
public class MoonDog extends Wolf implements Acting {
    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(MoonDog.class, EntityDataSerializers.INT);
    public static final int RUN = 1, HOWL = 2, BITE = 3, COWER = 4, SIT = 5;
    private static final int HOWLS = 60, BITES = 16;
    private int since, busy;

    public MoonDog(EntityType<? extends Wolf> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACT, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (e, level) -> bold() && !isTame()));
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
        return 24;
    }

    private int phase() {
        return Moon.phase(Yesod.time(level()));
    }

    /** The Moon is full, or nearly. */
    public boolean bold() {
        int p = phase();
        return p == Moon.FULL || p == 1 || p == 7;
    }

    public boolean shy() {
        return phase() == Moon.NEW;
    }

    private void act(int what, int ticks) {
        if (what == act() && ticks == 0) return;
        entityData.set(ACT, what, true);
        since = tickCount;
        busy = ticks;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!isTame() && !bold() && getTarget() instanceof Player && getLastHurtByMob() == null) setTarget(null);
        if (busy > 0) {
            busy--;
            if (act() == HOWL) getNavigation().stop();
            if (busy > 0) return;
            act(0, 0);
        }
        if (isInSittingPose()) {
            act(SIT, 0);
            return;
        }
        Player near = isTame() ? null : level.getNearestPlayer(this, 9);
        if (near != null && shy() && !near.isSpectator()) {
            getNavigation().stop();
            getLookControl().setLookAt(near, 20, 20);
            act(COWER, 0);
            return;
        }
        if (bold() && getTarget() == null && onGround() && random.nextInt(500) == 0) {
            act(HOWL, HOWLS);
            playSound(getAmbientSound(), 3, 0.5f);
            return;
        }
        act(getDeltaMovement().horizontalDistanceSqr() > 0.04 ? RUN : 0, 0);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        act(BITE, BITES);
        return super.doHurtTarget(level, target);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        // Any other night it isn't having it.
        if (!isTame() && held.is(Items.BONE) && !shy()) return InteractionResult.PASS;
        return super.mobInteract(player, hand);
    }

    @Override
    public @Nullable Wolf getBreedOffspring(ServerLevel level, AgeableMob partner) {
        MoonDog baby = QuietBeasts.MOON_DOG.get().create(level, EntitySpawnReason.BREEDING);
        if (baby != null && isTame()) {
            baby.setOwnerReference(getOwnerReference());
            baby.setTame(true, true);
        }
        return baby;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !isTame() && !hasCustomName() && !isLeashed();
    }

    /** It has an end of its own to act out. */
    @Override
    protected void tickDeath() {
        if (++deathTime < dies() || level().isClientSide() || isRemoved()) return;
        level().broadcastEntityEvent(this, (byte) 60);
        remove(RemovalReason.KILLED);
    }
}
