package darktorch.abyss.mob;

import darktorch.abyss.Bodies;
import darktorch.abyss.Netzach;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Somebody who died in Netzach, and what fell from them. Every stack is in exactly one place on it, in its hands and on its
 * back or in its pack, and all of it falls again when it's killed. It never vanishes by itself.
 */
public class RisenPlayer extends Monster implements RangedAttackMob {
    private static final EntityDataAccessor<ResolvableProfile> WHO = SynchedEntityData.defineId(RisenPlayer.class, EntityDataSerializers.RESOLVABLE_PROFILE);
    private static final double ROAMS = 100;
    private final List<ItemStack> pack = new ArrayList<>();
    private @Nullable UUID owner;
    private BlockPos rose = BlockPos.ZERO;
    private String name = "";

    public RisenPlayer(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 0;
    }

    /**
     * Lays a dead player down where they fell and gives the body everything in the pile, which is emptied. If the body can't
     * be made the pile is left as it was.
     */
    public static boolean lay(ServerLevel level, ServerPlayer p, java.util.Collection<ItemEntity> pile) {
        return lay(level, p, p.position(), pile);
    }

    public static boolean lay(ServerLevel level, ServerPlayer p, net.minecraft.world.phys.Vec3 at, java.util.Collection<ItemEntity> pile) {
        RisenPlayer r = NetzachMobs.RISEN.get().create(level, EntitySpawnReason.CONVERSION);
        if (r == null) return false;
        r.snapTo(at.x, at.y, at.z, p.getYRot(), 0);
        r.takeAfter(p);
        r.yBodyRot = r.yHeadRot = p.getYRot();
        r.owner = p.getUUID();
        r.name = p.getGameProfile().name();
        r.rose = r.blockPosition();
        r.entityData.set(WHO, ResolvableProfile.createResolved(p.getGameProfile()));
        r.setCustomName(p.getName().copy());
        List<ItemStack> took = pile.stream().map(i -> i.getItem().copy()).filter(s -> !s.isEmpty()).toList();
        r.dress(took);
        if (!level.addFreshEntity(r)) return false;
        pile.clear();
        Bodies.fell(level, r, p.getUUID());
        Netzach.rose(level, r);
        return true;
    }

    /** It's as strong as they were in themselves. What they wore and held adds to that again, since it has it on. */
    private void takeAfter(ServerPlayer p) {
        for (var what : List.of(Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS, Attributes.KNOCKBACK_RESISTANCE, Attributes.ATTACK_KNOCKBACK, Attributes.MOVEMENT_SPEED, Attributes.SCALE)) {
            var theirs = p.getAttribute(what);
            var own = getAttribute(what);
            if (theirs == null || own == null) continue;
            // A player's speed and a creature's aren't counted alike.
            own.setBaseValue(what == Attributes.MOVEMENT_SPEED ? own.getBaseValue() * theirs.getBaseValue() / 0.1 : theirs.getBaseValue());
            for (var m : theirs.getPermanentModifiers()) own.addOrReplacePermanentModifier(m);
        }
        setHealth(getMaxHealth());
    }

    /** Puts on the best of it. What there's no place for stays in the pack. */
    private void dress(List<ItemStack> all) {
        for (ItemStack s : all) {
            var wears = s.get(DataComponents.EQUIPPABLE);
            EquipmentSlot slot = wears != null && wears.slot().isArmor() ? wears.slot() : s.is(Items.SHIELD) || s.is(Items.TOTEM_OF_UNDYING) ? EquipmentSlot.OFFHAND : might(s) > 0 ? EquipmentSlot.MAINHAND : null;
            if (slot != null && (getItemBySlot(slot).isEmpty() || worth(slot, s) > worth(slot, getItemBySlot(slot)))) {
                ItemStack was = getItemBySlot(slot);
                setItemSlot(slot, s);
                setDropChance(slot, 0);
                s = was;
            }
            if (!s.isEmpty()) pack.add(s);
        }
    }

    private static double might(ItemStack s) {
        if (s.getItem() instanceof BowItem) return 6;
        return s.is(ItemTags.SWORDS) || s.is(ItemTags.AXES) || s.has(DataComponents.WEAPON) ? sum(s, EquipmentSlot.MAINHAND, true) : 0;
    }

    /** How good a thing is to have on, or in hand. */
    public static double worth(EquipmentSlot slot, ItemStack s) {
        return slot == EquipmentSlot.MAINHAND ? might(s) : sum(s, slot, false) + (s.isEnchanted() ? 0.5 : 0);
    }

    private static double sum(ItemStack s, EquipmentSlot slot, boolean harm) {
        double[] n = {0};
        s.forEachModifier(slot, (what, by) -> {
            if (what.is(harm ? Attributes.ATTACK_DAMAGE : Attributes.ARMOR)) n[0] += by.amount();
        });
        return n[0];
    }

    /** Everything it has, for the register and the Queen. */
    public List<ItemStack> all() {
        List<ItemStack> out = new ArrayList<>(pack);
        for (EquipmentSlot slot : EquipmentSlot.values()) if (!getItemBySlot(slot).isEmpty()) out.add(getItemBySlot(slot));
        return out;
    }

    public @Nullable UUID owner() {
        return owner;
    }

    public String called() {
        return name;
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
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new RangedBowAttackGoal<>(this, 1, 25, 15));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15, false) {
            @Override
            public boolean canUse() {
                return !(getMainHandItem().getItem() instanceof BowItem) && super.canUse();
            }
        });
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (tickCount % 20 != 0) return;
        if (tickCount % 100 == 0) Netzach.rose(level, this);
        // It doesn't go far from where it got up, unless the one it was comes in sight.
        boolean own = getTarget() != null && getTarget().getUUID().equals(owner);
        if (!own && blockPosition().distSqr(rose) > ROAMS * ROAMS) {
            setTarget(null);
            getNavigation().moveTo(rose.getX(), rose.getY(), rose.getZ(), 1);
        }
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        ItemStack bow = getMainHandItem();
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, new ItemStack(Items.ARROW), power, bow);
        double x = target.getX() - getX(), y = target.getY(0.333) - arrow.getY(), z = target.getZ() - getZ();
        arrow.shoot(x, y + Math.hypot(x, z) * 0.18, z, 1.8f, 5);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        level().addFreshEntity(arrow);
        playSound(SoundEvents.ARROW_SHOOT, 1, 0.8f);
    }

    /** All of it, just as it was, and nothing that wasn't. */
    @Override
    protected void dropAllDeathLoot(ServerLevel level, DamageSource source) {
        for (ItemStack s : empty()) spawnAtLocation(level, s);
        Netzach.fell(level, getUUID());
    }

    private List<ItemStack> empty() {
        List<ItemStack> out = all();
        pack.clear();
        for (EquipmentSlot slot : EquipmentSlot.values()) setItemSlot(slot, ItemStack.EMPTY);
        return out;
    }

    /** Whatever takes it away, what it had stays in the world. */
    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy() && !isRemoved() && level() instanceof ServerLevel level) {
            for (ItemStack s : empty()) level.addFreshEntity(new ItemEntity(level, getX(), getY() + 0.5, getZ(), s));
            Netzach.fell(level, getUUID());
        }
        super.remove(reason);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return (level().getDifficulty() != Difficulty.PEACEFUL || !(target instanceof Player)) && super.canAttack(target);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canPickUpLoot() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("pack", ItemStack.CODEC.listOf(), List.copyOf(pack));
        output.storeNullable("owner", UUIDUtil.CODEC, owner);
        output.store("rose", BlockPos.CODEC, rose);
        output.store("profile", ResolvableProfile.CODEC, profile());
        output.putString("called", name);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        pack.clear();
        input.read("pack", ItemStack.CODEC.listOf()).ifPresent(pack::addAll);
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
        rose = input.read("rose", BlockPos.CODEC).orElse(blockPosition());
        input.read("profile", ResolvableProfile.CODEC).ifPresent(p -> entityData.set(WHO, p));
        name = input.getStringOr("called", "");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PLAYER_BREATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.6f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }
}
