package darktorch.abyss.mob;

import darktorch.abyss.Bodies;
import darktorch.abyss.Netzach;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Not an enemy. It sits in its tree until something dies nearby, and then there's nothing left to get up. The ones in an
 * Unkindness look the same but for the eyes. They don't eat the dead: they get into them.
 */
public class Raven extends GevurahBeasts.Beast {
    private static final EntityDataAccessor<Boolean> FLYING = SynchedEntityData.defineId(Raven.class, EntityDataSerializers.BOOLEAN), UNKIND = SynchedEntityData.defineId(Raven.class, EntityDataSerializers.BOOLEAN),
            FEEDING = SynchedEntityData.defineId(Raven.class, EntityDataSerializers.BOOLEAN);
    private static final int MEAL = 60;
    /** Carried by somebody, it has ravens for company: the Raven's Token. */
    public static final TagKey<Item> FOLLOW = TagKey.create(Registries.ITEM, darktorch.DarkTorchMod.id("ravens_follow"));
    /** How far off a raven notices who carries that, how close it keeps, and how far they can go before it gets up again. */
    private static final double NOTICE = 48, NEAR = 6, FOLLOWS = 12;
    /** How many go with one player. */
    private static final int MOST = 5;
    private static final byte CALLS = 90;
    /** On the client, the tick it last called. */
    public int called = -1000;
    private @Nullable Vec3 home, perch;
    private @Nullable UUID body;
    /** For one of a flock: whether it's the one the others go with, and the body they've just come out of. */
    private boolean leads;
    private @Nullable UUID left;
    private @Nullable Player friend;
    private int ate, leaves = -1, gift = -1, restless, stuck, settling;

    public Raven(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FLYING, false);
        builder.define(UNKIND, false);
        builder.define(FEEDING, false);
    }

    public boolean flying() {
        return entityData.get(FLYING);
    }

    public boolean unkind() {
        return entityData.get(UNKIND);
    }

    /** Standing on a body, tearing at it. */
    public boolean feeding() {
        return entityData.get(FEEDING);
    }

    public boolean busy() {
        return body != null || unkind() || leaves == 0;
    }

    /** Lives here, for good or for so many ticks. */
    public Raven at(Vec3 where, int ticks) {
        home = where;
        leaves = ticks;
        return this;
    }

    /** Goes to strip a body. */
    public void feed(Mob m) {
        body = m.getUUID();
        ate = 0;
    }

    /** One of a flock on its way out of one body and into another. */
    public Raven unkind(boolean leads, @Nullable UUID left, @Nullable UUID to) {
        entityData.set(UNKIND, true);
        this.leads = leads;
        this.left = left;
        body = to;
        return this;
    }

    @Override
    protected void registerGoals() {}

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (home == null) home = position();
        if (leaves > 0) leaves--;
        if (unkind()) {
            swarm(level);
            return;
        }
        if (gift > 0 && --gift == 0) give(level);
        if (body == null) entityData.set(FEEDING, false);
        if (body != null) {
            if (!(level.getEntity(body) instanceof Mob m) || !Bodies.fair(m)) {
                body = null;
                return;
            }
            double d = to(m.position().add(Math.cos(getId()) * 0.5, 0.35, Math.sin(getId()) * 0.5), 0.62);
            entityData.set(FEEDING, d <= 0.5);
            if (d > 1.1) return;
            if (ate++ % 8 == 0) {
                level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, Items.ROTTEN_FLESH), m.getX(), m.getY() + 0.3, m.getZ(), 4, 0.2, 0.1, 0.2, 0.05);
                playSound(SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 0.6f, 0.6f);
            }
            if (ate < MEAL) return;
            body = null;
            ItemStack kept = Bodies.strip(level, m).stream().findFirst().orElse(ItemStack.EMPTY);
            level.sendParticles(ParticleTypes.SQUID_INK, m.getX(), m.getY() + 0.4, m.getZ(), 10, 0.4, 0.2, 0.4, 0.03);
            playSound(cry(), 1.2f, 0.7f);
            if (random.nextInt(3) == 0) gift = 200 + random.nextInt(600);
            setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, kept.isEmpty() ? ItemStack.EMPTY : new ItemStack(kept.getItem()));
            setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 0);
            return;
        }
        if (follow(level)) return;
        if (leaves == 0) {
            if (to(home.add(Math.cos(getId()) * 60, 50, Math.sin(getId()) * 60), 0.6) < 4 || random.nextInt(200) == 0) discard();
            return;
        }
        if (perch == null || --restless < 0) {
            restless = 200 + random.nextInt(900);
            perch = somewhere(level, home, 8, 26);
        }
        if (perch != null) sit(level, perch, 0.4);
    }

    private void sit(ServerLevel level, Vec3 at, double fast) {
        if (to(at, fast) >= 0.15) return;
        entityData.set(FLYING, false);
        setDeltaMovement(Vec3.ZERO);
        setPos(at);
        Player p = level.getNearestPlayer(this, 24);
        if (p != null) getLookControl().setLookAt(p, 30, 30);
    }

    /** Goes along with whoever carries its token, and sits down near them when they stop. */
    private boolean follow(ServerLevel level) {
        if (tickCount % 20 == 0 || friend != null && (!friend.isAlive() || friend.isRemoved())) {
            Player was = friend;
            friend = level.getNearestPlayer(getX(), getY(), getZ(), NOTICE, e -> e instanceof Player p && p.isAlive() && !p.isSpectator() && p.getInventory().contains(FOLLOW));
            if (friend != null && friend != was && level.getEntitiesOfClass(Raven.class, friend.getBoundingBox().inflate(NOTICE), r -> r.friend == friend).size() > MOST) friend = null;
            if (friend != was) perch = null;
            // Too far from its tree to go back, it stays about for a while and then it's off.
            if (friend == null && was != null && home.distanceToSqr(position()) > NOTICE * NOTICE) at(position(), 1200);
        }
        if (friend == null) return false;
        if (leaves >= 0) leaves = 200;
        if (perch != null && perch.distanceToSqr(friend.position()) > FOLLOWS * FOLLOWS) perch = null;
        boolean still = friend.getKnownMovement().horizontalDistanceSqr() < 0.0025;
        if (perch == null && still && tickCount % 10 == 0) {
            perch = somewhere(level, friend.position(), (int) NEAR, 4);
            settling = 0;
        }
        // A perch it can't get to in seven seconds isn't one.
        if (perch != null && flying() && ++settling > 140) perch = null;
        // With an island in between, it finds its own way round, as a pet does.
        stuck = flying() && position().distanceToSqr(xo, yo, zo) < 0.0025 ? stuck + 1 : 0;
        if (stuck > 60) {
            stuck = 0;
            perch = null;
            Vec3 by = friend.position().add(Math.cos(getId() * 2.4) * NEAR, 4, Math.sin(getId() * 2.4) * NEAR);
            if (level.noCollision(this, getBoundingBox().move(by.subtract(position())))) snapTo(by);
        }
        if (perch != null) sit(level, perch, 0.6);
        else to(friend.position().add(Math.cos(getId() * 2.4) * NEAR, 3.5, Math.sin(getId() * 2.4) * NEAR), 0.8);
        return true;
    }

    /** Flies towards a point and says how far off it still is. */
    private double to(Vec3 at, double fast) {
        Vec3 way = at.subtract(position());
        double d = way.length();
        if (d < 0.05) return d;
        entityData.set(FLYING, true);
        // It goes over what's in the way.
        Vec3 go = way.normalize().scale(Math.min(fast, d * 0.35 + 0.02));
        if (horizontalCollision) go = go.add(0, 0.3, 0);
        setDeltaMovement(getDeltaMovement().lerp(go, 0.25));
        if (d < 1.2) setDeltaMovement(go);
        needsSync = true;
        if (way.horizontalDistance() > 0.3) {
            setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
            yBodyRot = getYRot();
        }
        return d;
    }

    /** On top of something near a place, the higher the better. */
    private @Nullable Vec3 somewhere(ServerLevel level, Vec3 near, int wide, int up) {
        Vec3 best = null;
        for (int k = 0; k < 14; k++) {
            BlockPos.MutableBlockPos p = BlockPos.containing(near.x + random.nextInt(wide * 2 + 1) - wide, near.y + up, near.z + random.nextInt(wide * 2 + 1) - wide).mutable();
            for (int down = 0; down < up + 14; down++, p.move(0, -1, 0)) {
                var shape = level.getBlockState(p).getCollisionShape(level, p);
                if (shape.isEmpty()) continue;
                if (down == 0 || !level.isEmptyBlock(p.above())) break;
                Vec3 top = new Vec3(p.getX() + 0.5, p.getY() + shape.max(net.minecraft.core.Direction.Axis.Y), p.getZ() + 0.5);
                if (best == null || top.y > best.y) best = top;
                break;
            }
        }
        return best;
    }

    private void give(ServerLevel level) {
        Player p = level.getNearestPlayer(this, 40);
        if (p == null) return;
        setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        for (ItemStack s : Netzach.roll(level, "netzach_raven", p.position())) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, p.getX(), p.getY() + 5, p.getZ(), s, 0, 0, 0));
        level.playSound(null, p.blockPosition().above(5), cry(), getSoundSource(), 1.5f, 0.8f);
    }

    private void swarm(ServerLevel level) {
        if (!(body != null && level.getEntity(body) instanceof Mob m) || Bodies.of(m) == null) {
            body = null;
            Mob next = Netzach.host(level, position(), left);
            if (next != null) body = next.getUUID();
            else {
                // Nowhere left to go.
                level.sendParticles(ParticleTypes.SQUID_INK, getX(), getY(), getZ(), 12, 0.3, 0.3, 0.3, 0.08);
                playSound(cry(), 2, 0.5f);
                if (leads) for (ItemStack s : Netzach.roll(level, "netzach_unkindness", position())) spawnAtLocation(level, s);
                discard();
            }
            return;
        }
        double wild = tickCount * 0.35 + getId() * 1.7;
        if (to(m.getBoundingBox().getCenter().add(Math.cos(wild) * 0.8, Math.sin(wild * 1.3) * 0.6 + 0.4, Math.sin(wild) * 0.8), 0.7) > 1.8) return;
        if (leads) Netzach.ride(level, m);
        discard();
    }

    static SoundEvent cry() {
        return Voices.RAVEN_CRY.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return cry();
    }

    @Override
    public void playAmbientSound() {
        super.playAmbientSound();
        if (!level().isClientSide()) level().broadcastEntityEvent(this, CALLS);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == CALLS) called = tickCount;
        else super.handleEntityEvent(id);
    }

    @Override
    public float getVoicePitch() {
        return 0.55f + random.nextFloat() * 0.15f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return Voices.RAVEN_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return Voices.RAVEN_DEATH.get();
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (home != null) output.store("home", Vec3.CODEC, home);
        output.putInt("leaves", leaves);
        output.putBoolean("unkind", unkind());
        output.putBoolean("leads", leads);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        super.readAdditionalSaveData(input);
        home = input.read("home", Vec3.CODEC).orElse(null);
        leaves = input.getIntOr("leaves", -1);
        entityData.set(UNKIND, input.getBooleanOr("unkind", false));
        leads = input.getBooleanOr("leads", false);
    }
}
