package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.ModConfigs;
import darktorch.abyss.mob.GardenQueen;
import darktorch.abyss.mob.RisenPlayer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jspecify.annotations.Nullable;

/**
 * Netzach's rule. A creature you kill there lies where it fell, gets up wound in bramble, and comes after you. It is the
 * same creature throughout: the first death gives its loot as usual, and what's left behind is a new one of its kind that
 * is lying down. Only fire, ravens, a tower of silence or the Swarm finish it.
 */
public final class Bodies {
    private Bodies() {}

    /** How long a body lies the first time unless the config says otherwise, and how long it takes to get up, in ticks. How long you hold a flame to it. */
    public static final int LIES = 240, RISES = 60, BURNS = 60;
    private static final double NEAR = 48;
    /** Further than this for this long, and one that follows you comes up out of the ground behind you instead. */
    private static final double LOST = 36;
    private static final int LOST_FOR = 200, BETWEEN = 100;
    /** What a body can be set alight with. A burning sword or arrow won't do. */
    public static final TagKey<Item> FLAMES = TagKey.create(Registries.ITEM, DarkTorchMod.id("burns_bodies"));
    /** What dies in Netzach and stays that way. */
    public static final TagKey<EntityType<?>> STAYS_DEAD = TagKey.create(Registries.ENTITY_TYPE, DarkTorchMod.id("stays_dead"));

    public enum Does { LIES, RISES, WALKS }

    /** What a body is doing and until when, who killed it, whether the Unkindness is in it, and how often it has got up by itself after being killed. */
    public record Body(Does does, long until, UUID killer, boolean ridden, int risen) {
        static final com.mojang.serialization.MapCodec<Body> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Codec.INT.xmap(n -> Does.values()[Math.floorMod(n, 3)], Does::ordinal).fieldOf("does").forGetter(Body::does), Codec.LONG.fieldOf("until").forGetter(Body::until),
                UUIDUtil.CODEC.fieldOf("killer").forGetter(Body::killer), Codec.BOOL.optionalFieldOf("ridden", false).forGetter(Body::ridden), Codec.INT.optionalFieldOf("risen", 0).forGetter(Body::risen)).apply(i, Body::new));
        static final StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, Body> STREAM = StreamCodec.composite(ByteBufCodecs.VAR_INT.map(n -> Does.values()[Math.floorMod(n, 3)], Does::ordinal), Body::does,
                ByteBufCodecs.VAR_LONG, Body::until, UUIDUtil.STREAM_CODEC, Body::killer, ByteBufCodecs.BOOL, Body::ridden, ByteBufCodecs.VAR_INT, Body::risen, Body::new);

        boolean down() {
            return does != Does.WALKS;
        }
    }

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    private static final UUID NOBODY = new UUID(0, 0);
    private static final Supplier<AttachmentType<Body>> BODY = ATTACHMENTS.register("body", () -> AttachmentType.builder(() -> new Body(Does.WALKS, 0, NOBODY, false, 0)).serialize(Body.CODEC).sync(Body.STREAM).build());

    static void register(IEventBus modBus, IEventBus gameBus) {
        ATTACHMENTS.register(modBus);
        gameBus.addListener(EventPriority.LOWEST, Bodies::died);
        gameBus.addListener(EventPriority.LOWEST, Bodies::drops);
        gameBus.addListener(Bodies::experience);
        gameBus.addListener(EventPriority.HIGHEST, Bodies::hurt);
        gameBus.addListener(Bodies::flame);
        gameBus.addListener(Bodies::size);
        gameBus.addListener(Bodies::ticked);
    }

    /** The body a creature is, or null if it's only a creature. */
    public static @Nullable Body of(Entity e) {
        return e.getExistingData(BODY.get()).orElse(null);
    }

    /** A body that can be finished: burned, eaten, or got into. What's left of a player can only be killed. */
    public static boolean fair(Mob m) {
        return of(m) != null && !(m instanceof RisenPlayer) && m.isAlive();
    }

    static boolean lies(Mob m) {
        return fair(m) && of(m).down();
    }

    private static void set(Mob m, Body b) {
        m.setData(BODY.get(), b);
        m.refreshDimensions();
    }

    // ---- Dying ----

    /** Something killed that will be a body as soon as it has finished falling over, and what it was carrying in its last moment. */
    private record Fallen(Mob mob, CompoundTag was, UUID killer, boolean ridden, int risen) {}

    private static final List<Fallen> FALLEN = new ArrayList<>();
    private static final String FROM = "darktorch_fell_from";

    /** A tag that puts a creature under Netzach's rule wherever it is, for commands and tests. */
    public static final String ANYWHERE = "darktorch_rises";

    private static boolean here(LivingEntity e) {
        return e.level().dimension() == Abyss.LEVEL && AbyssRules.slab(e) == AbyssMap.NETZACH;
    }

    /** Whether something dying here is the floor's business. */
    static boolean rises(LivingEntity e) {
        return e instanceof Mob m && e.level() instanceof ServerLevel && (here(e) || e.entityTags().contains(ANYWHERE)) && !m.getType().builtInRegistryHolder().is(STAYS_DEAD)
                && !m.getType().builtInRegistryHolder().is(net.neoforged.neoforge.common.Tags.EntityTypes.BOSSES);
    }

    private static void died(LivingDeathEvent event) {
        if (!rises(event.getEntity())) return;
        Mob m = (Mob) event.getEntity();
        ServerLevel level = (ServerLevel) m.level();
        Body b = of(m);
        LivingEntity by = event.getSource().getEntity() instanceof LivingEntity l ? l : m.getKillCredit();
        // A pet's kill is its owner's.
        if (by instanceof net.minecraft.world.entity.OwnableEntity pet && pet.getOwner() instanceof Player owner) by = owner;
        if (Netzach.tower(level, m)) return;
        UUID killer = by instanceof Player ? by.getUUID() : b != null ? b.killer : null;
        if (killer == null) return;
        // A piece the Unkindness was wearing is no more than that: with the birds out of it there's nothing left.
        if (darktorch.fight.Unkindness.piece(m)) return;
        int most = ModConfigs.BODY_RISES_MOST.getAsInt();
        if (b != null && most > 0 && b.risen >= most) return;
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        m.saveWithoutId(out);
        CompoundTag was = out.buildResult();
        for (String gone : new String[] {"UUID", "Fire", "HurtTime", "DeathTime", "Motion", "leash", "Passengers", "active_effects"}) was.remove(gone);
        FALLEN.add(new Fallen(m, was, killer, b != null && b.ridden, b == null ? 0 : b.risen));
    }

    /** What has risen once has nothing left on it. What falls near ravens is marked as theirs. */
    private static void drops(LivingDropsEvent event) {
        LivingEntity e = event.getEntity();
        Body b = of(e);
        if (b != null || Netzach.stripped(e)) {
            event.setCanceled(true);
            return;
        }
        if (rises(e)) for (ItemEntity i : event.getDrops()) i.getPersistentData().putString(FROM, e.getUUID().toString());
    }

    private static void experience(LivingExperienceDropEvent event) {
        if (of(event.getEntity()) != null) event.setCanceled(true);
    }

    /** Lies a new one down where the old one fell. */
    private static void lay(ServerLevel level, Fallen f) {
        if (!(f.mob.getType().create(level, EntitySpawnReason.CONVERSION) instanceof Mob m)) return;
        m.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), f.was));
        m.setPos(f.mob.position());
        m.setYRot(f.mob.yBodyRot);
        m.yBodyRot = m.yBodyRotO = m.yHeadRot = m.yHeadRotO = f.mob.yBodyRot;
        m.setDeltaMovement(Vec3.ZERO);
        m.setHealth(m.getMaxHealth());
        m.setCanPickUpLoot(false);
        m.setPersistenceRequired();
        m.setTarget(null);
        for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) m.setDropChance(slot, 0);
        m.getPersistentData().putString(FROM, f.mob.getUUID().toString());
        level.addFreshEntity(m);
        lie(level, m, f.killer, lies(f.risen), f.risen);
        // Past the most there may be, the oldest falls to pieces.
        var near = level.getEntitiesOfClass(Mob.class, new AABB(m.position(), m.position()).inflate(NEAR), o -> o != m && fair(o));
        if (near.size() >= ModConfigs.BODIES_NEAR_MOST.getAsInt()) near.stream().max(Comparator.comparingInt(o -> o.tickCount)).ifPresent(o -> crumble(level, o));
        if (f.ridden) darktorch.fight.Unkindness.burst(level, f.mob.getUUID(), m, f.killer);
    }

    /** How long one lies that has got up so many times. */
    static int lies(int risen) {
        return 20 * (risen <= 0 ? ModConfigs.BODY_LIES_FIRST : risen == 1 ? ModConfigs.BODY_LIES_SECOND : ModConfigs.BODY_LIES_AFTER).getAsInt();
    }

    private static void lie(ServerLevel level, Mob m, UUID killer, int ticks, int risen) {
        m.setNoAi(true);
        m.getNavigation().stop();
        unride(m);
        set(m, new Body(Does.LIES, level.getGameTime() + ticks, killer, false, risen));
    }

    // ---- Lying, rising, following ----

    private static final Map<UUID, Integer> LOST_SINCE = new HashMap<>();
    private static final Map<UUID, Long> CAME_UP = new HashMap<>();

    static void tick(ServerLevel level) {
        for (Iterator<Fallen> it = FALLEN.iterator(); it.hasNext(); ) {
            Fallen f = it.next();
            if (f.mob.level() != level) continue;
            if (!f.mob.isRemoved()) {
                if (f.mob.isAlive()) it.remove();
                continue;
            }
            it.remove();
            if (f.mob.getRemovalReason() == Entity.RemovalReason.KILLED && (!here(f.mob) || f.mob.getY() > Slabs.downAt(AbyssMap.NETZACH))) lay(level, f);
        }
        BURNING.values().removeIf(b -> level.getGameTime() - b.last > 8);
    }

    static void clear() {
        FALLEN.clear();
        LOST_SINCE.clear();
        CAME_UP.clear();
        BURNING.clear();
    }

    private static void ticked(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob m)) return;
        Body b = of(m);
        if (b == null) return;
        if (b.down() == m.getBbHeight() > 0.75f) m.refreshDimensions();
        if (m.level() instanceof ServerLevel level) step(level, m, b);
    }

    private static void step(ServerLevel level, Mob m, Body b) {
        long now = level.getGameTime();
        if (b.down()) {
            // What's lying down doesn't think, so it has to be told to fall. Not what's being carried.
            if (!m.isNoGravity() && (!m.onGround() || now % 20 == 0)) m.move(MoverType.SELF, new Vec3(0, -0.35, 0));
            m.setDeltaMovement(Vec3.ZERO);
            if (now % 5 == 0) bramble(level, m, 1);
        }
        if (b.does == Does.LIES && now >= b.until) {
            ServerPlayer p = killer(level, b);
            // It stays down at a lamp or in the Queen's garden, and while enough of them are up already.
            if (Netzach.quiet(level, m.position()) || p != null && following(level, p).size() >= ModConfigs.BODIES_FOLLOW_MOST.getAsInt()) set(m, new Body(Does.LIES, now + 40, b.killer, b.ridden, b.risen));
            else rise(level, m, new Body(b.does, b.until, b.killer, b.ridden, b.risen + 1));
            return;
        }
        if (b.does == Does.RISES) {
            if (now % 4 == 0) bramble(level, m, 5);
            if (now % 12 == 0) level.playSound(null, m.blockPosition(), SoundEvents.SWEET_BERRY_BUSH_BREAK, SoundSource.HOSTILE, 0.8f, 0.6f);
            if (now >= b.until) {
                m.setNoAi(false);
                if (m instanceof RisenPlayer) {
                    // From here on it's its own.
                    m.removeData(BODY.get());
                    m.refreshDimensions();
                    return;
                }
                set(m, new Body(Does.WALKS, now, b.killer, b.ridden, b.risen));
                m.playAmbientSound();
            }
            return;
        }
        if (b.does == Does.WALKS && (now + m.getId()) % 20 == 0) follow(level, m, b);
    }

    /** Whether one is lying dead here that could be called up now: not at a lamp or in the Queen's garden. */
    public static boolean sleeps(ServerLevel level, Mob m) {
        return fair(m) && of(m).does == Does.LIES && !Netzach.quiet(level, m.position());
    }

    /** Calls one up before its time. It costs it nothing: it gets up as often afterwards as it would have. There are never more after somebody than there may be. */
    public static boolean wake(ServerLevel level, Mob m) {
        if (!sleeps(level, m)) return false;
        Body b = of(m);
        ServerPlayer p = killer(level, b);
        if (p != null && following(level, p).size() >= ModConfigs.BODIES_FOLLOW_MOST.getAsInt()) return false;
        rise(level, m, b);
        return true;
    }

    private static void rise(ServerLevel level, Mob m, Body b) {
        set(m, new Body(Does.RISES, level.getGameTime() + RISES, b.killer, b.ridden, b.risen));
        level.playSound(null, m.blockPosition(), SoundEvents.MUDDY_MANGROVE_ROOTS_BREAK, SoundSource.HOSTILE, 1, 0.5f);
    }

    private static @Nullable ServerPlayer killer(ServerLevel level, Body b) {
        return level.getPlayerByUUID(b.killer) instanceof ServerPlayer p && p.isAlive() && !p.isSpectator() && AbyssRules.slab(p) == AbyssMap.NETZACH ? p : null;
    }

    /** Everything up and walking after someone that's anywhere near. */
    static List<Mob> following(ServerLevel level, Player p) {
        return level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(96), m -> fair(m) && of(m) instanceof Body b && b.does != Does.LIES && b.killer.equals(p.getUUID()));
    }

    /** Everything that owes someone a visit, lying down or not. */
    static List<Mob> owed(ServerLevel level, Player p) {
        return level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(96), m -> fair(m) && of(m).killer.equals(p.getUUID()));
    }

    private static void follow(ServerLevel level, Mob m, Body b) {
        if (Netzach.quiet(level, m.position())) {
            // It lies down for the place's sake and nobody killed it, so getting up from that doesn't count.
            lie(level, m, b.killer, 60, Math.max(0, b.risen - 1));
            Netzach.queen(level, m.position(), GardenQueen.Act.STILL);
            return;
        }
        ServerPlayer p = killer(level, b);
        if (p == null) return;
        double d = m.distanceTo(p);
        boolean sees = d < 24 && m.getSensing().hasLineOfSight(p);
        if (sees && AbyssRules.canHurt(p)) m.setTarget(p);
        else if (m.getTarget() == null || m.getTarget() == p) {
            m.setTarget(null);
            m.getNavigation().moveTo(p, 1.1);
        }
        int lost = d < LOST && (sees || Math.abs(m.getY() - p.getY()) < 12) ? 0 : LOST_SINCE.getOrDefault(m.getUUID(), 0) + 20;
        if (lost == 0) LOST_SINCE.remove(m.getUUID());
        else LOST_SINCE.put(m.getUUID(), lost);
        if (lost < LOST_FOR || !p.onGround() || level.getGameTime() - CAME_UP.getOrDefault(p.getUUID(), 0L) < BETWEEN) return;
        // It can't walk to you, so it comes up through the ground: always behind you, never in your face.
        for (int tries = 0; tries < 12; tries++) {
            double a = Math.toRadians(p.getYRot() + 180 + (level.getRandom().nextDouble() - 0.5) * 150), r = 9 + level.getRandom().nextDouble() * 9;
            BlockPos at = darktorch.abyss.mob.GevurahBeasts.floor(level, BlockPos.containing(p.getX() - Math.sin(a) * r, p.getY() + 5, p.getZ() + Math.cos(a) * r), 11);
            if (at == null || Netzach.quiet(level, Vec3.atBottomCenterOf(at)) || !level.noCollision(m, m.getBoundingBox().move(Vec3.atBottomCenterOf(at).subtract(m.position())))) continue;
            m.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            m.setNoAi(true);
            rise(level, m, b);
            LOST_SINCE.remove(m.getUUID());
            CAME_UP.put(p.getUUID(), level.getGameTime());
            return;
        }
    }

    private static void bramble(ServerLevel level, Mob m, int n) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, AbyssBlocks.BRAMBLE_HEDGE.get().defaultBlockState()), m.getX(), m.getY() + 0.2, m.getZ(), n, m.getBbWidth() * 0.4, 0.1, m.getBbWidth() * 0.4, 0);
    }

    /** On the ground it's as low and as long as it was tall. */
    private static void size(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Mob m) || !(of(m) instanceof Body b) || !b.down()) return;
        EntityDimensions was = event.getOldSize();
        event.setNewSize(EntityDimensions.scalable(Math.clamp(Math.max(was.width(), was.height() * 0.8f), 0.6f, 2.4f), Math.min(0.7f, was.height())));
    }

    private static void hurt(LivingIncomingDamageEvent event) {
        if (of(event.getEntity()) instanceof Body b && b.down() && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            event.setCanceled(true);
            // Dead already. It has to be plain that the blow landed, and what would work instead.
            if (!(event.getSource().getEntity() instanceof ServerPlayer p) || !(event.getEntity() instanceof Mob m)) return;
            bramble(p.level(), m, 14);
            p.level().playSound(null, m.blockPosition(), SoundEvents.SWEET_BERRY_BUSH_BREAK, SoundSource.HOSTILE, 1, 0.8f);
            p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.netzach.already_dead"));
        }
    }

    // ---- Ending it ----

    private static final class Burn {
        final UUID by;
        final long since;
        long last;

        Burn(UUID by, long since) {
            this.by = by;
            this.since = last = since;
        }
    }

    private static final Map<UUID, Burn> BURNING = new HashMap<>();

    /** Holding use on it with a flame in your hand. The game asks again every four ticks for as long as you do. */
    private static void flame(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Mob m) || !lies(m)) return;
        ItemStack with = event.getItemStack();
        if (!with.is(FLAMES)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        Burn burn = BURNING.get(m.getUUID());
        if (burn == null || now - burn.last > 8 || !burn.by.equals(event.getEntity().getUUID())) BURNING.put(m.getUUID(), burn = new Burn(event.getEntity().getUUID(), now));
        burn.last = now;
        double done = (now - burn.since) / (double) BURNS;
        level.sendParticles(ParticleTypes.FLAME, m.getX(), m.getY() + 0.25, m.getZ(), 2 + (int) (done * 9), m.getBbWidth() * 0.35, 0.12, m.getBbWidth() * 0.35, 0.01);
        level.sendParticles(ParticleTypes.SMOKE, m.getX(), m.getY() + 0.5, m.getZ(), 1 + (int) (done * 4), 0.3, 0.15, 0.3, 0.01);
        if (now - burn.since == 0 || (now - burn.since) % 12 < 4) level.playSound(null, m.blockPosition(), SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 0.8f, 0.8f + (float) done * 0.6f);
        if (now - burn.since < BURNS) return;
        BURNING.remove(m.getUUID());
        if (!event.getEntity().hasInfiniteMaterials()) {
            if (with.isDamageableItem()) with.hurtAndBreak(1, event.getEntity(), event.getHand());
            else if (with.is(net.minecraft.world.item.Items.FIRE_CHARGE)) with.shrink(1);
        }
        burn(level, m);
    }

    static void burn(ServerLevel level, Mob m) {
        level.sendParticles(ParticleTypes.FLAME, m.getX(), m.getY() + 0.3, m.getZ(), 30, m.getBbWidth() * 0.4, 0.2, m.getBbWidth() * 0.4, 0.04);
        level.playSound(null, m.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.7f, 0.7f);
        crumble(level, m);
    }

    /** Falls to ash, or whatever the birds left. */
    static void crumble(ServerLevel level, Mob m) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, AbyssBlocks.PACKED_ASH.get().defaultBlockState()), m.getX(), m.getY() + 0.3, m.getZ(), 24, m.getBbWidth() * 0.4, 0.2, m.getBbWidth() * 0.4, 0.02);
        LOST_SINCE.remove(m.getUUID());
        m.discard();
        Vintage.ended(level, m.position());
    }

    /** Takes a body apart, with whatever fell from it that nobody has picked up. What was carried off, for the birds to remember. */
    public static List<ItemStack> strip(ServerLevel level, Mob m) {
        String from = m.getPersistentData().getStringOr(FROM, "-");
        List<ItemStack> took = new ArrayList<>();
        for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, m.getBoundingBox().inflate(8))) if (from.equals(i.getPersistentData().getStringOr(FROM, ""))) {
            took.add(i.getItem().copy());
            darktorch.relic.RelicRegister.vanished(i);
            i.discard();
        }
        crumble(level, m);
        return took;
    }

    // ---- The Unkindness ----

    /** The ravens go in. It gets up at once if it was lying down, and it's faster and harder to kill than it was, by as many of the seven as there are. */
    public static void ride(ServerLevel level, Mob m, double share) {
        Body b = of(m);
        if (b == null) return;
        wears(m, share);
        m.setHealth(m.getMaxHealth());
        if (b.does == Does.LIES) rise(level, m, new Body(b.does, b.until, b.killer, true, b.risen));
        else set(m, new Body(b.does, b.until, b.killer, true, b.risen));
        level.playSound(null, m.blockPosition(), SoundEvents.PARROT_IMITATE_VEX, SoundSource.HOSTILE, 1.4f, 0.5f);
        level.sendParticles(ParticleTypes.SQUID_INK, m.getX(), m.getY() + 0.8, m.getZ(), 30, 0.4, 0.6, 0.4, 0.05);
    }

    /** How much better it is for having so much of the flock in it. */
    public static void wears(Mob m, double share) {
        boost(m, Attributes.MOVEMENT_SPEED, 0.4 * share);
        boost(m, Attributes.MAX_HEALTH, 0.75 * share);
        boost(m, Attributes.ATTACK_DAMAGE, 0.5 * share);
        if (m.getHealth() > m.getMaxHealth()) m.setHealth(m.getMaxHealth());
    }

    private static void boost(Mob m, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> what, double by) {
        var a = m.getAttribute(what);
        if (a != null) a.addOrReplacePermanentModifier(new AttributeModifier(DarkTorchMod.id("unkindness"), by, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    /** How long somebody has been holding a flame to it, in ticks. */
    public static int burning(ServerLevel level, Mob m) {
        Burn burn = BURNING.get(m.getUUID());
        return burn == null || level.getGameTime() - burn.last > 8 ? 0 : (int) (level.getGameTime() - burn.since);
    }

    private static void unride(Mob m) {
        for (var what : List.of(Attributes.MOVEMENT_SPEED, Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE)) if (m.getAttribute(what) != null) m.getAttribute(what).removeModifier(DarkTorchMod.id("unkindness"));
        m.setHealth(m.getMaxHealth());
    }

    /** Puts a creature down as if someone had killed it, for tests and for the flock. */
    public static void fell(ServerLevel level, Mob m, UUID killer) {
        m.setPersistenceRequired();
        int risen = of(m) instanceof Body b ? b.risen : 0;
        lie(level, m, killer, lies(risen), risen);
    }

    public static AABB round(Vec3 at, double by) {
        return new AABB(at, at).inflate(by);
    }
}
