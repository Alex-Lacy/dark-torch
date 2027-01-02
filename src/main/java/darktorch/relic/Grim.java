package darktorch.relic;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Grim (relics/build-entries/03-binah.md; relics/round-2026-12-29-a.md section 9): a great black dog that follows you and does
 * not fight. When you die it lies down on your things, and guards them for as long as they lie there: until you take them back, or
 * for 24 real hours, the time dropped things last (AL: "guard your drops until they despawn in 24 hours"). Nobody else can have
 * them, and it bites whoever comes close, 1 heart once a second, through any armour. One death, then you must find a dog again.
 * Creatures can't hurt it. Where fighting is allowed another player can drive it off, and the guard ends: 150 hearts, whole again
 * after 10 quiet seconds (Balance). Elsewhere it can't be hurt. It keeps what it guards under it, so hoppers can't take them either.
 */
public final class Grim extends darktorch.abyss.kin.Quiet {
    public static final int SIT = 1, LOOK = 2, LEAVE = 3, GUARD = 4, BITES = 5;
    /** How long it guards, in real milliseconds: the 24 real hours dropped things last. */
    public static final long GUARDS = 24L * 60 * 60 * 1000;
    public static final int BITE = 2, BITES_EVERY = 20;
    /** What it takes to drive it off (150 hearts), and how long without a blow before it's whole again. */
    public static final float DRIVEN_OFF = 300;
    public static final int HEALS_AFTER = 20 * 10;
    static final double CLOSE = 2.5, BACK = 3, FOLLOWS = 3, CATCHES_UP = 20;
    /** The bite, and how long after it before its chin is back on its paws. */
    private static final int BITTEN = 15;
    private static final EntityDataAccessor<Boolean> ROPED = SynchedEntityData.defineId(Grim.class, EntityDataSerializers.BOOLEAN);
    private static final String HAS = "darktorch_grim";

    public @Nullable UUID owner;
    /** What it lies on, and until when (real time, in milliseconds). */
    public final List<ItemStack> keeps = new ArrayList<>();
    public long until;
    private float wounds;
    private int bit, struck;

    public Grim(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ROPED, false);
    }

    /** Somebody's: it wears a loop of old rope. */
    public boolean roped() {
        return entityData.get(ROPED);
    }

    private void owner(@Nullable UUID id) {
        owner = id;
        entityData.set(ROPED, id != null);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    public int dies() {
        return 26;
    }

    public boolean guarding() {
        return !keeps.isEmpty();
    }

    private static CompoundTag kept(Player p) {
        return p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
    }

    public static boolean hasOne(Player p) {
        return kept(p).getBooleanOr(HAS, false);
    }

    public static void has(Player p, boolean has) {
        CompoundTag t = kept(p);
        t.putBoolean(HAS, has);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, t);
    }

    // ---- Taming ----

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (owner != null || !held.is(Items.BONE)) return super.mobInteract(player, hand);
        if (!(level() instanceof ServerLevel)) return InteractionResult.SUCCESS;
        if (hasOne(player)) return InteractionResult.FAIL;
        held.consume(1, player);
        tame(player);
        return InteractionResult.SUCCESS_SERVER;
    }

    public void tame(Player p) {
        owner(p.getUUID());
        has(p, true);
        setPersistenceRequired();
        playSound(SoundEvents.WOLF_SHAKE, 1, 0.6f);
        p.sendSystemMessage(Component.translatable("entity.darktorch.grim.tamed").withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC));
    }

    // ---- Following, and waiting ----

    @Override
    protected void step(ServerLevel level) {
        if (owner == null) return;
        Player p = level.getPlayerByUUID(owner);
        if (guarding()) {
            getNavigation().stop();
            if (act() != GUARD && (act() != BITES || tickCount - since() >= BITTEN)) act(GUARD);
            if (System.currentTimeMillis() >= until) {
                goHome(level, false);
                return;
            }
            if (p != null && p.isAlive() && p.distanceTo(this) < BACK) {
                for (ItemStack s : keeps) if (!p.getInventory().add(s)) p.spawnAtLocation(level, s);
                keeps.clear();
                goHome(level, true);
                return;
            }
            if (wounds > 0 && tickCount - struck >= HEALS_AFTER) wounds = 0;
            if (++bit >= BITES_EVERY) for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(CLOSE), e -> e != this && e.isAlive() && !e.getUUID().equals(owner))) {
                if (e instanceof Player o && (o.isCreative() || o.isSpectator() || !darktorch.abyss.AbyssRules.canHurt(o))) continue;
                // Through any armour.
                e.hurtServer(level, damageSources().indirectMagic(this, this), BITE);
                playSound(SoundEvents.RAVAGER_ROAR, 0.6f, 1.6f);
                turn(e.position().subtract(position()), 90);
                act(BITES);
                bit = 0;
            }
            return;
        }
        if (p == null || !p.isAlive() || p.level() != level) {
            getNavigation().stop();
            return;
        }
        double d = p.distanceTo(this);
        if (d > CATCHES_UP) {
            snapTo(p.getX(), p.getY(), p.getZ(), getYRot(), 0);
            getNavigation().stop();
        } else if (d > FOLLOWS) {
            if (act() != 0) act(0);
            if (tickCount % 5 == 0) getNavigation().moveTo(p, d > 8 ? 1.5 : d > 5 ? 1.1 : 0.75); // close by it walks, so its slow walk shows
        } else {
            getNavigation().stop();
            if (p.getKnownMovement().horizontalDistanceSqr() < 0.0025 && act() == 0 && tickCount % 40 == 0) act(SIT);
        }
    }

    /** It lies down on them. */
    public void guard(ServerLevel level, Vec3 at, List<ItemStack> things) {
        snapTo(at.x, at.y, at.z, getYRot(), 0);
        keeps.addAll(things);
        until = System.currentTimeMillis() + GUARDS;
        act(GUARD);
    }

    /** Done: back to Binah. Time up, or driven off, it leaves what it lay on to the world as anything dropped is. */
    public void goHome(ServerLevel level, boolean returned) {
        if (!keeps.isEmpty()) {
            List<ItemEntity> left = new ArrayList<>();
            for (ItemStack s : keeps) {
                ItemEntity e = new ItemEntity(level, getX(), getY() + 0.3, getZ(), s);
                e.setDefaultPickUpDelay();
                level.addFreshEntity(e);
                left.add(e);
            }
            keeps.clear();
            if (level.dimension() == darktorch.abyss.Abyss.LEVEL) darktorch.abyss.TheLost.died(level.getServer(), null, left);
        }
        // Told at once wherever they are, or when they next come back, even after the server has been killed.
        if (owner != null && level.getServer().getPlayerList().getPlayer(owner) instanceof Player p) has(p, false);
        else if (owner != null) RelicMemory.of(level.getServer()).free(owner);
        act(LEAVE);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, getX(), getY() + 0.6, getZ(), 16, 0.4, 0.4, 0.4, 0.01);
        discard();
    }

    /** Owners who were away when their dog went home are told when they come back (RelicMemory, saved with the world). */
    public static void joins(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer p && RelicMemory.of(p.level().getServer()).told(p.getUUID())) has(p, false);
    }

    /** For tests: as if the dog went home while they were away. */
    public static void wentHome(net.minecraft.server.MinecraftServer server, UUID owner) {
        RelicMemory.of(server).free(owner);
    }

    /** Creatures can't hurt it. Where fighting is allowed another player can drive it off: 150 hearts, whole again after 10 quiet seconds. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        if (source.getEntity() instanceof ServerPlayer p && !p.getUUID().equals(owner) && darktorch.abyss.AbyssRules.canHurt(p) && guarding()) {
            if (tickCount - struck >= HEALS_AFTER) wounds = 0;
            wounds += amount;
            struck = tickCount;
            playSound(SoundEvents.RAVAGER_HURT, 0.6f, 1.4f);
            if (wounds >= DRIVEN_OFF) goHome(level, false);
        }
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return owner == null && super.removeWhenFarAway(distance);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.storeNullable("owner", UUIDUtil.CODEC, owner);
        output.store("keeps", ItemStack.OPTIONAL_CODEC.listOf(), List.copyOf(keeps));
        output.putLong("until_real", until);
        output.putFloat("wounds", wounds);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        owner(input.read("owner", UUIDUtil.CODEC).orElse(null));
        keeps.clear();
        input.read("keeps", ItemStack.OPTIONAL_CODEC.listOf()).ifPresent(l -> l.stream().filter(s -> !s.isEmpty()).forEach(keeps::add));
        // An old save's guard was in game ticks: it starts its 24 hours again now.
        until = input.getLongOr("until_real", 0);
        if (until == 0 && input.getLongOr("until", 0) > 0) until = System.currentTimeMillis() + GUARDS;
        wounds = input.getFloatOr("wounds", 0);
    }

    // ---- Your death ----

    public static @Nullable Grim of(ServerPlayer p) {
        for (Grim g : p.level().getEntitiesOfClass(Grim.class, p.getBoundingBox().inflate(64), g -> p.getUUID().equals(g.owner) && !g.guarding() && g.isAlive())) return g;
        return null;
    }

    static void drops(LivingDropsEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer p) || event.getDrops().isEmpty()) return;
        if (event.getSource().is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD)) return;
        Grim g = of(p);
        if (g == null) return;
        List<ItemStack> things = new ArrayList<>();
        for (ItemEntity e : event.getDrops()) things.add(e.getItem().copy());
        event.getDrops().clear();
        g.guard(p.level(), p.position(), things);
    }
}
