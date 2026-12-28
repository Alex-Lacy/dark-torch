package darktorch.abyss.kin;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssRules;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Two steady points on a bough, and they're always toward you. Come closer and it goes, and you hear nothing. Hold out what a glimmer beetle leaves
 * and it comes to you instead; give it that and it may stay. One that's yours is a wolf with wings: it goes where you go, stays where it's told, and
 * goes for whatever you hit or whatever hits you, in the air as well as on the ground.
 */
public class GreyOwl extends Winged implements OwnableEntity {
    public static final int LIFT = 1, FLY = 2;
    public static final TagKey<Item> FOLLOWS = TagKey.create(Registries.ITEM, DarkTorchMod.id("grey_owls_follow"));

    /** For Balance: its health wild and tame, what a strike does, the chance in so many that it stays, and how fast it strikes and comes after you, in blocks a tick. */
    private static final double WILD = 6, TAME = 24, STRIKE = 4;
    private static final int CHANCE = 3;
    private static final double SWOOP = 0.75, AFTER = 0.7;
    /** How long it turns away after a strike, how long it keeps at something it can't get to, and how far from its owner it goes for anything. */
    private static final int AWAY = 16, GIVES_UP = 160;
    private static final double LEASH = 28;
    /** How far off its owner may be before it moves, and before it's simply there. */
    private static final double FAR = 9, LOST = 26;
    private static final int HOLDS_OUT = 20;

    private static final EntityDataAccessor<Boolean> OWNED = SynchedEntityData.defineId(GreyOwl.class, EntityDataSerializers.BOOLEAN);
    private @Nullable EntityReference<LivingEntity> owner;
    private boolean stays;
    private @Nullable LivingEntity prey;
    private int away, trying, seenHit, seenHurt;
    private Vec3 aside = Vec3.ZERO;

    public GreyOwl(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    static AttributeSupplier attributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, WILD).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.STEP_HEIGHT, 1).add(Attributes.ATTACK_DAMAGE, STRIKE).build();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNED, false);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        EntityReference.store(owner, out, "Owner");
        out.putBoolean("Stays", stays);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        owner = EntityReference.readWithOldOwnerConversion(in, "Owner", level());
        stays = in.getBooleanOr("Stays", false);
        entityData.set(OWNED, owner != null);
    }

    @Override
    public @Nullable EntityReference<LivingEntity> getOwnerReference() {
        return owner;
    }

    public boolean owned() {
        return entityData.get(OWNED);
    }

    public boolean stays() {
        return stays;
    }

    /** Makes it somebody's. */
    public void own(LivingEntity by) {
        owned(EntityReference.of(by));
        setHealth(getMaxHealth());
        stays = false;
        perch = null;
    }

    private void owned(EntityReference<LivingEntity> by) {
        owner = by;
        entityData.set(OWNED, true);
        setPersistenceRequired();
        AttributeInstance most = getAttribute(Attributes.MAX_HEALTH);
        if (most != null) most.setBaseValue(TAME);
    }

    @Override
    public int dies() {
        return 20;
    }

    @Override
    public int getMaxHeadYRot() {
        return 160;
    }

    @Override
    public int getHeadRotSpeed() {
        return 14;
    }

    @Override
    protected void step(ServerLevel level) {
        if (act() == LIFT) {
            if (at >= (owned() ? 5 : 14)) act(FLY);
            return;
        }
        if (isInLove() && woos(level)) return;
        if (owned()) {
            tame(level);
            return;
        }
        Player p = level.getNearestPlayer(this, 40);
        if (act() == FLY) {
            if (perch == null) perch = somewhere(level, position(), 12, 30, 20);
            if (perch == null) to(position().add(0, 0.5, 0), 0.2);
            else if (sit(0.42)) act(0);
            return;
        }
        if (perch == null) {
            perch = somewhere(level, position(), 0, 12, 14);
            if (perch != null) act(FLY);
        }
        if (p == null) return;
        getLookControl().setLookAt(p, 14, 40);
        if (offers(p)) {
            // It comes down for that, a little at a time.
            if (p.distanceToSqr(this) > 9 && p.distanceToSqr(this) < HOLDS_OUT * HOLDS_OUT && at > 30) {
                perch = inSightOf(level, p, 1, 2, 3);
                if (perch != null) act(LIFT);
            }
        } else if (p.distanceToSqr(this) < 64 && !p.isCrouching() || p.distanceToSqr(this) < 9) flush();
    }

    private static boolean offers(Player p) {
        return p.getMainHandItem().is(FOLLOWS) || p.getOffhandItem().is(FOLLOWS);
    }

    private void flush() {
        perch = null;
        act(LIFT);
    }

    private void flies() {
        if (act() != FLY) act(FLY);
    }

    // ---- As somebody's ----

    private void tame(ServerLevel level) {
        LivingEntity by = getOwner();
        // Somebody in another world, or not here at all: it waits where it is.
        if (by != null && (!by.isAlive() || by.level() != level || by.isSpectator())) by = null;
        if (by != null && !stays) {
            hunts(by);
            if (distanceToSqr(by) > LOST * LOST) {
                if (!joins(level, by)) return;
            }
            if (prey != null) {
                strikes(level);
                return;
            }
        } else prey = null;
        if (act() == FLY) {
            if (by != null && !stays && (perch == null || perch.distanceTo(by.position()) > FAR)) perch = inSightOf(level, by, 1, 5, 5);
            if (perch == null) {
                // Nowhere to sit, as in a fall: it keeps to one side of them.
                if (by != null && !stays) to(by.position().add(Vec3.directionFromRotation(0, by.getYRot() + 70).scale(2.5)).add(0, 1.8, 0), Math.max(AFTER, by.getKnownMovement().length() * 1.15));
                else if (tickCount % 20 == 0) perch = somewhere(level, position(), 0, 12, 4);
                else setDeltaMovement(getDeltaMovement().scale(0.8));
            } else if (sit(by != null && distanceToSqr(by) > 144 ? AFTER : 0.42)) act(0);
            return;
        }
        if (by != null) getLookControl().setLookAt(by, 14, 40);
        if (level.getBlockState(BlockPos.containing(position()).below()).isAir() && level.getBlockState(blockPosition()).isAir() || !stays && by != null && distanceToSqr(by) > FAR * FAR) flush();
    }

    /** Beside them at once, in the clear, however far that is. */
    private boolean joins(ServerLevel level, LivingEntity by) {
        for (int k = 0; k < 10; k++) {
            Vec3 at = by.position().add(random.nextDouble() * 6 - 3, 1 + random.nextDouble() * 2, random.nextDouble() * 6 - 3);
            if (!AbyssRules.ready(level, BlockPos.containing(at)) || !level.noCollision(this, getDimensions(getPose()).makeBoundingBox(at))) continue;
            snapTo(at.x, at.y, at.z, getYRot(), 0);
            setDeltaMovement(by.getKnownMovement());
            needsSync = true;
            perch = null;
            prey = null;
            flies();
            return true;
        }
        return false;
    }

    /** Takes up whatever its owner has hit or been hit by since it last looked. */
    private void hunts(LivingEntity by) {
        if (by.getLastHurtByMobTimestamp() != seenHurt) {
            seenHurt = by.getLastHurtByMobTimestamp();
            after(by.getLastHurtByMob(), by);
        }
        if (by.getLastHurtMobTimestamp() != seenHit) {
            seenHit = by.getLastHurtMobTimestamp();
            after(by.getLastHurtMob(), by);
        }
        if (prey != null && (!prey.isAlive() || prey.level() != level() || prey.distanceToSqr(by) > LEASH * LEASH || ++trying > GIVES_UP)) prey = null;
    }

    private void after(@Nullable LivingEntity what, LivingEntity by) {
        if (what == null || isBaby() || !wants(what, by)) return;
        prey = what;
        trying = 0;
    }

    /** As a wolf has it, but that a wolf leaves a ghast alone, since it can't get to one. */
    private boolean wants(LivingEntity what, LivingEntity by) {
        if (what == this || what == by || what instanceof Creeper || what instanceof ArmorStand) return false;
        if (what instanceof OwnableEntity pet && pet.getOwnerReference() != null) return !(pet instanceof TamableAnimal || pet instanceof AbstractHorse) && pet.getOwner() != by;
        return !(what instanceof Player other && by instanceof Player player && !player.canHarmPlayer(other));
    }

    private void strikes(ServerLevel level) {
        flies();
        perch = null;
        if (away > 0) {
            away--;
            to(position().add(aside), SWOOP * 0.8);
            return;
        }
        LivingEntity it = prey;
        if (it == null) return;
        Vec3 at = it.position().add(0, it.getBbHeight() * 0.7, 0);
        getLookControl().setLookAt(it, 30, 40);
        to(at.add(it.getKnownMovement().scale(3)), SWOOP);
        if (!getBoundingBox().inflate(0.5).intersects(it.getBoundingBox())) return;
        if (doHurtTarget(level, it)) trying = 0;
        level.playSound(null, blockPosition(), SoundEvents.PHANTOM_BITE, getSoundSource(), 0.5f, 1.4f);
        // Past it and up, and round again.
        double turn = random.nextDouble() * 2 - 1;
        aside = new Vec3(getLookAngle().x, 0, getLookAngle().z).normalize().yRot((float) turn).scale(5).add(0, 3.5, 0);
        away = AWAY;
    }

    // ---- What one can do with it ----

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(FOLLOWS);
    }

    @Override
    public boolean canFallInLove() {
        return owned() && super.canFallInLove();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!owned()) {
            if (!held.is(FOLLOWS) || isBaby()) return super.mobInteract(player, hand);
            if (level().isClientSide()) return InteractionResult.SUCCESS;
            held.consume(1, player);
            playEatingSound();
            boolean won = random.nextInt(CHANCE) == 0;
            if (won) own(player);
            // It has had one, and is in no hurry to be off.
            at = 0;
            ((ServerLevel) level()).sendParticles(won ? ParticleTypes.HEART : ParticleTypes.SMOKE, getX(), getY(1.1), getZ(), 7, 0.3, 0.2, 0.3, 0.02);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (held.is(ItemTags.WOLF_FOOD) && getHealth() < getMaxHealth()) {
            if (level().isClientSide()) return InteractionResult.SUCCESS;
            held.consume(1, player);
            playEatingSound();
            heal(4);
            ((ServerLevel) level()).sendParticles(ParticleTypes.HEART, getX(), getY(1.1), getZ(), 2, 0.2, 0.1, 0.2, 0.02);
            return InteractionResult.SUCCESS_SERVER;
        }
        InteractionResult fed = super.mobInteract(player, hand);
        if (fed.consumesAction() || !held.isEmpty() || hand != InteractionHand.MAIN_HAND) return fed;
        if (level().isClientSide()) return InteractionResult.SUCCESS;
        if (getOwner() != player) return InteractionResult.PASS;
        stays = !stays;
        prey = null;
        if (stays) {
            perch = somewhere((ServerLevel) level(), position(), 0, 3, 3);
            flies();
        } else flush();
        player.sendOverlayMessage(Component.translatable(stays ? "message.darktorch.owl.stays" : "message.darktorch.owl.comes", getDisplayName()));
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Whether there's another that will have it, which it goes to. Neither of them walks, so no goal does this. */
    private boolean woos(ServerLevel level) {
        List<GreyOwl> others = level.getEntitiesOfClass(GreyOwl.class, getBoundingBox().inflate(12), o -> o != this && canMate(o));
        if (others.isEmpty()) return false;
        GreyOwl other = others.getFirst();
        prey = null;
        perch = null;
        // The one waits for the other.
        if (getId() > other.getId()) {
            setDeltaMovement(getDeltaMovement().scale(0.5));
            getLookControl().setLookAt(other);
            return true;
        }
        flies();
        if (to(other.position(), 0.3) < 1) spawnChildFromBreeding(level, other);
        return true;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        GreyOwl young = QuietBeasts.GREY_OWL.get().create(level, EntitySpawnReason.BREEDING);
        if (young != null && owner != null) young.owned(owner);
        return young;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (act() == 0) flush();
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && owned() && !stays && getOwner() != null && source.getEntity() instanceof LivingEntity by) after(by, getOwner());
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        Component how = getCombatTracker().getDeathMessage();
        super.die(source);
        if (dead && level() instanceof ServerLevel level && level.getGameRules().get(GameRules.SHOW_DEATH_MESSAGES) && getOwner() instanceof ServerPlayer p) p.sendSystemMessage(how);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }
}
