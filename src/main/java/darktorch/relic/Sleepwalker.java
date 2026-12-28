package darktorch.relic;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Sleepwalker (relics/build-entries/10-yesod.md): press its key and a copy of you gets up and walks on the way you were
 * facing, in your armour and under your name, off ledges if it meets them. You are unseen for 3 seconds, and mobs within
 * 24 blocks follow the copy. It lasts 12 seconds or until struck. Once every 90 seconds. The copy wears pictures of your
 * gear, never the real things, and is never saved. Provisional, for AL's review.
 */
public final class Sleepwalker extends PathfinderMob {
    public static final int WALKS = 12 * 20, UNSEEN = 3 * 20, EVERY = 90 * 20;
    public static final double FOLLOWED_WITHIN = 24, PACE = 0.2;
    private static final String READY = "darktorch_sleepwalker_ready";
    private static final EntityDataAccessor<ResolvableProfile> WHO = SynchedEntityData.defineId(Sleepwalker.class, EntityDataSerializers.RESOLVABLE_PROFILE);
    /** Who is unseen, until when. */
    private static final Map<UUID, Long> HIDDEN = new HashMap<>();
    private Vec3 way = Vec3.ZERO;
    private UUID dreamer;

    public Sleepwalker(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        for (EquipmentSlot s : EquipmentSlot.values()) setDropChance(s, 0);
    }

    public ResolvableProfile profile() {
        return entityData.get(WHO);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WHO, ResolvableProfile.Static.EMPTY);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public void tick() {
        if (!level().isClientSide() && (tickCount > WALKS || way == Vec3.ZERO)) {
            discard();
            return;
        }
        if (!level().isClientSide()) {
            setDeltaMovement(way.x * PACE, getDeltaMovement().y, way.z * PACE);
            setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
            yBodyRot = yHeadRot = getYRot();
            if (tickCount % 10 == 0) draw((ServerLevel) level());
        }
        super.tick();
    }

    /** Struck, it's gone. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (isInvulnerableTo(level, source)) return false;
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, getX(), getY() + 1, getZ(), 12, 0.3, 0.6, 0.3, 0.02);
        discard();
        return false;
    }

    /** Whatever hunts within 24 blocks follows the copy. */
    private void draw(ServerLevel level) {
        Player who = dreamer == null ? null : level.getPlayerByUUID(dreamer);
        for (Mob m : level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(FOLLOWED_WITHIN), m -> m instanceof Enemy && m.isAlive() && !ClarentItem.great(m)))
            if (m.getTarget() == null || m.getTarget() == who) m.setTarget(this);
    }

    /** Gets up and walks. Returns the copy, or null if it wasn't ready. */
    public static Sleepwalker walk(ServerPlayer p) {
        ServerLevel level = p.level();
        long now = level.getGameTime();
        if (now < p.getPersistentData().getLongOr(READY, 0)) return null;
        p.getPersistentData().putLong(READY, now + EVERY);
        Sleepwalker copy = darktorch.abyss.mob.NetzachMobs.SLEEPWALKER.get().create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        if (copy == null) return null;
        Vec3 look = p.getViewVector(1);
        copy.way = new Vec3(look.x, 0, look.z).lengthSqr() < 1e-4 ? Vec3.directionFromRotation(0, p.getYRot()) : new Vec3(look.x, 0, look.z).normalize();
        copy.dreamer = p.getUUID();
        copy.snapTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
        copy.entityData.set(WHO, ResolvableProfile.createResolved(p.getGameProfile()));
        copy.setCustomName(p.getName().copy());
        for (EquipmentSlot s : EquipmentSlot.values()) if (s.isArmor() || s == EquipmentSlot.MAINHAND || s == EquipmentSlot.OFFHAND) copy.setItemSlot(s, p.getItemBySlot(s).copy());
        level.addFreshEntity(copy);
        HIDDEN.put(p.getUUID(), now + UNSEEN);
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(FOLLOWED_WITHIN), m -> m.getTarget() == p && !ClarentItem.great(m))) m.setTarget(copy);
        copy.draw(level);
        level.playSound(null, p.blockPosition(), SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 0.8f, 0.7f);
        return copy;
    }

    public static boolean hidden(LivingEntity e) {
        Long until = HIDDEN.get(e.getUUID());
        if (until == null) return false;
        if (e.level().getGameTime() >= until) {
            HIDDEN.remove(e.getUUID());
            return false;
        }
        return true;
    }

    /** Unseen, nothing new takes you for its target. */
    static void unnoticed(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof Player p && hidden(p)) event.setCanceled(true);
    }

    static double seen(LivingEntity e) {
        return e instanceof Player && hidden(e) ? 0 : 1;
    }

    /** Striking in your 3 seconds ends them. */
    static void struck(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Player p) HIDDEN.remove(p.getUUID());
    }

    public static final class Cord extends RelicItem implements RelicItem.Power {
        public Cord(Properties properties) {
            super(properties, Grade.YETZIRAH, true);
        }

        @Override
        public boolean power(ServerPlayer p, ItemStack stack) {
            return walk(p) != null;
        }
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        HIDDEN.clear();
    }
}
