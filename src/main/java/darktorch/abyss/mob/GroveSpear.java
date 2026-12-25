package darktorch.abyss.mob;

import darktorch.abyss.Grove;
import darktorch.abyss.Tiferet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The spear that stands in the ground beside the tree. It's only ever thrown, and only at somebody who won't come down. */
public class GroveSpear extends Entity {
    private static final EntityDataAccessor<Boolean> FLIES = SynchedEntityData.defineId(GroveSpear.class, EntityDataSerializers.BOOLEAN);
    private static final double SPEED = 1.9, HEARTS = 4;
    private static final int SPENT = 60;
    private @Nullable WoodKing by;
    private @Nullable LivingEntity at;

    public GroveSpear(EntityType<? extends GroveSpear> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static void plant(ServerLevel level, Vec3 at) {
        GroveSpear s = new GroveSpear(TiferetMobs.GROVE_SPEAR.get(), level);
        s.setPos(at);
        level.addFreshEntity(s);
    }

    static void fling(ServerLevel level, WoodKing by, LivingEntity to, Vec3 from) {
        GroveSpear s = new GroveSpear(TiferetMobs.GROVE_SPEAR.get(), level);
        s.setPos(from);
        s.by = by;
        s.at = to;
        s.entityData.set(FLIES, true);
        Vec3 mark = to.position().add(0, to.getBbHeight() * 0.5, 0), v = to.getKnownMovement();
        double t = mark.distanceTo(from) / SPEED;
        s.setDeltaMovement(mark.add(v.scale(t * 0.8)).subtract(from).normalize().scale(SPEED));
        s.face();
        level.addFreshEntity(s);
    }

    public boolean flies() {
        return entityData.get(FLIES);
    }

    private void face() {
        Vec3 v = getDeltaMovement();
        setYRot((float) Math.toDegrees(Math.atan2(v.x, v.z)));
        setXRot((float) Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
    }

    // While it stands there it can be touched, and it answers, though it never comes out.

    @Override
    public boolean isPickable() {
        return !flies();
    }

    /** It's thin, and a hand is generous. */
    @Override
    public float getPickRadius() {
        return 0.3f;
    }

    @Override
    public net.minecraft.world.InteractionResult interact(net.minecraft.world.entity.player.Player p, net.minecraft.world.InteractionHand hand, Vec3 where) {
        if (flies() || hand != net.minecraft.world.InteractionHand.MAIN_HAND) return net.minecraft.world.InteractionResult.PASS;
        if (p instanceof net.minecraft.server.level.ServerPlayer s) Grove.touched(s);
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    @Override
    public boolean skipAttackInteraction(Entity by) {
        if (by instanceof net.minecraft.server.level.ServerPlayer s) Grove.touched(s);
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!flies()) return;
        Vec3 from = position(), to = from.add(getDeltaMovement());
        if (level() instanceof ServerLevel level) {
            if (at != null && at.isAlive() && by != null && at.getBoundingBox().inflate(0.4).clip(from, to).isPresent()) {
                if (Blows.hit(level, by, at, HEARTS)) {
                    at.addEffect(new MobEffectInstance(Tiferet.WINDED, SPENT, 0));
                    Blows.push(at, getDeltaMovement(), 0.5, -0.4);
                }
                goes(level);
                return;
            }
            if (tickCount > 60 || level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) {
                goes(level);
                return;
            }
        }
        setPos(to);
        setDeltaMovement(getDeltaMovement().add(0, -0.012, 0));
        face();
    }

    private void goes(ServerLevel level) {
        level.playSound(null, blockPosition(), Voices.KING_SPEAR_LANDS.get(), SoundSource.HOSTILE, 1.5f, 0.8f);
        Grove.leaves(level, position(), 16, 0.4);
        discard();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(FLIES, false);
    }

    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float damage) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(ValueInput input) {}
    @Override protected void addAdditionalSaveData(ValueOutput output) {}
}
