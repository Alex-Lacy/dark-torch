package darktorch.relic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.CoveredBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Pall, the Coverer's burial cloth (relics/round-2026-12-29-a.md section 6): thrown over a thing it makes a mound of it that nobody can tell from
 * the ground ({@link CoveredBlock}); thrown over the living it leaves them blind under it; thrown straight up it comes down on whoever threw it, and
 * nothing can find them. Harm takes it off anything. It goes back to whoever threw it.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public final class Pall {
    private Pall() {}

    /** How long the living stay under it, and how long before the same creature can be covered again. */
    public static final int LASTS = 160, AGAIN = 400;
    /** By when it has come down, in ticks, and how far a player under it can shift before it's thrown off. */
    public static final int DOWN = 12;
    private static final double SHIFTS = 0.35, HUNTERS = 64, LOOSE = 1.2;

    /** What someone is under: since when, by their world's clock, whose it is, and the cloth itself. Others are told only since when. */
    public record Over(long since, ItemStack pall, Optional<UUID> thrower) {
        public static final Over NOTHING = new Over(-1, ItemStack.EMPTY, Optional.empty());
        static final MapCodec<Over> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Codec.LONG.fieldOf("since").forGetter(Over::since), ItemStack.OPTIONAL_CODEC.fieldOf("pall").forGetter(Over::pall),
                UUIDUtil.CODEC.optionalFieldOf("thrower").forGetter(Over::thrower)).apply(i, Over::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Over> STREAM = ByteBufCodecs.VAR_LONG.<RegistryFriendlyByteBuf>cast().map(s -> new Over(s - 1, ItemStack.EMPTY, Optional.empty()), o -> o.since + 1);
    }

    /** Where a player was once it had come down on them. */
    private static final Map<Player, Vec3> STOOD = new WeakHashMap<>();
    /** When a creature was last uncovered, kept with the creature so it lasts through a reload. */
    private static final String OFF = "darktorch:pall_off";

    public static Over over(Entity e) {
        return e.getExistingData(Relics.PALLED).orElse(Over.NOTHING);
    }

    public static boolean covered(Entity e) {
        return over(e).since >= 0;
    }

    // ---- The living ----

    /** Lays it over someone. False if it won't stay on them: on a boss, or so soon after the last time. */
    public static boolean cover(ServerLevel level, LivingEntity e, ItemStack pall, @Nullable Entity by) {
        long off = e.getPersistentData().getLongOr(OFF, Long.MIN_VALUE);
        if (!HidingPlace.fooledBy(e) || covered(e) || !e.isAlive() || e instanceof Player p && (p.isSpectator() || p.isCreative() && p != by) || off != Long.MIN_VALUE && level.getGameTime() - off < AGAIN && level.getGameTime() >= off) return false;
        e.setData(Relics.PALLED, new Over(level.getGameTime(), pall, Optional.ofNullable(by).map(Entity::getUUID)));
        e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, LASTS, 0, false, false, false));
        if (e instanceof Mob m) forgets(m);
        for (Mob m : level.getEntitiesOfClass(Mob.class, e.getBoundingBox().inflate(HUNTERS), m -> m.getTarget() == e && HidingPlace.fooledBy(m))) forgets(m);
        level.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1.2f, 0.6f);
        return true;
    }

    private static void forgets(Mob m) {
        m.setTarget(null);
        if (m.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) m.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        m.getNavigation().stop();
    }

    /** Takes it off someone, and it goes back to whoever threw it. */
    public static void uncover(LivingEntity e) {
        uncover(e, false);
    }

    /** Put away, it can't be left lying in a chunk that's already written: it's kept for its thrower instead, if they're away. */
    private static void uncover(LivingEntity e, boolean putAway) {
        Over o = over(e);
        if (o.since < 0 || !(e.level() instanceof ServerLevel level)) return;
        e.setData(Relics.PALLED, Over.NOTHING);
        STOOD.remove(e);
        e.getPersistentData().putLong(OFF, level.getGameTime());
        e.removeEffect(MobEffects.BLINDNESS);
        level.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 1, 0.7f);
        UUID thrower = o.thrower.orElse(null);
        if (putAway && thrower != null && !o.pall.isEmpty() && !(level.getServer().getPlayerList().getPlayer(thrower) instanceof ServerPlayer)) PallOwed.of(level).owe(thrower, o.pall);
        else goesBack(level, e.blockPosition(), thrower, o.pall);
    }

    /** Into the pack of whoever threw it, whichever world they're in. If they're gone, or their hands are full, it lies there. */
    public static void goesBack(ServerLevel level, BlockPos at, @Nullable UUID thrower, ItemStack pall) {
        if (pall.isEmpty()) return;
        ItemStack back = pall.copy();
        if (thrower != null && level.getServer().getPlayerList().getPlayer(thrower) instanceof ServerPlayer p && p.isAlive() && p.getInventory().getFreeSlot() >= 0 && p.getInventory().add(back)) return;
        drop(level, at, back);
    }

    /** Lays a thing on the ground here. Unlike a block's drops, this happens with block drops turned off too: it was a thing before, not part of a block. */
    public static void drop(ServerLevel level, BlockPos at, ItemStack stack) {
        if (stack.isEmpty()) return;
        ItemEntity i = new ItemEntity(level, at.getX() + 0.5, at.getY() + 0.25, at.getZ() + 0.5, stack);
        i.setDefaultPickUpDelay();
        level.addFreshEntity(i);
    }

    @SubscribeEvent
    static void tick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity e) || !(e.level() instanceof ServerLevel level) || !e.hasData(Relics.PALLED)) return;
        Over o = over(e);
        if (o.since < 0) return;
        long under = level.getGameTime() - o.since;
        if (under < 0 || under >= LASTS) {
            uncover(e);
            return;
        }
        if (e instanceof Mob m) m.getNavigation().stop();
        else if (e instanceof Player p && under >= DOWN) {
            Vec3 stood = STOOD.computeIfAbsent(p, q -> q.position());
            if (stood.distanceToSqr(p.position()) > SHIFTS * SHIFTS) uncover(p);
        }
    }

    @SubscribeEvent
    static void hunts(LivingChangeTargetEvent event) {
        LivingEntity at = event.getNewAboutToBeSetTarget();
        if (at != null && (covered(event.getEntity()) || covered(at) && HidingPlace.fooledBy(event.getEntity()))) event.setCanceled(true);
    }

    @SubscribeEvent
    static void hurt(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() > 0) uncover(event.getEntity());
    }

    @SubscribeEvent
    static void died(LivingDeathEvent event) {
        uncover(event.getEntity());
    }

    /** Whatever goes for good with it on leaves it behind: discarded, or unloaded when it isn't kept, as Sleepwalkers aren't. */
    @SubscribeEvent
    static void left(EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof LivingEntity e) || e instanceof Player) return;
        if (e.getRemovalReason() == Entity.RemovalReason.DISCARDED) uncover(e);
        else if (e.getRemovalReason() == Entity.RemovalReason.UNLOADED_TO_CHUNK && unkept(e)) uncover(e, true);
    }

    /** Whether the world forgets this creature when it's put away. */
    public static boolean unkept(Entity e) {
        return !e.isPassenger() && !e.shouldBeSaved();
    }

    /** Before the world is put away and its players leave, the cloth comes off whatever won't be kept, while it can still go back. */
    @SubscribeEvent
    static void stopping(net.neoforged.neoforge.event.server.ServerStoppingEvent event) {
        for (ServerLevel level : event.getServer().getAllLevels()) {
            List<LivingEntity> under = new ArrayList<>();
            for (Entity e : level.getAllEntities()) if (e instanceof LivingEntity l && !(l instanceof Player) && covered(l) && unkept(l)) under.add(l);
            under.forEach(Pall::uncover);
        }
    }

    @SubscribeEvent
    static void joins(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) PallOwed.of(p.level()).giveBack(p);
    }

    /** For tests: as when its chunk is put away. */
    public static void putAway(LivingEntity e) {
        if (unkept(e)) uncover(e, true);
    }

    // ---- Things ----

    /** Whether it can lie over this and leave it whole: nothing that can't be broken, nor half of something. */
    static boolean covers(ServerLevel level, BlockPos pos, BlockState s) {
        return !s.isAir() && s.getDestroySpeed(level, pos) >= 0 && !s.is(AbyssBlocks.COVERED.get()) && !s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && !s.hasProperty(BlockStateProperties.BED_PART)
                && !s.hasProperty(BlockStateProperties.EXTENDED) && (!s.hasProperty(BlockStateProperties.CHEST_TYPE) || s.getValue(BlockStateProperties.CHEST_TYPE) == ChestType.SINGLE) && s.getFluidState().isEmpty();
    }

    /** Where it comes to lie when it hits this: over the thing itself, or as a mound on plain ground. Null if there's nowhere. */
    static @Nullable BlockPos lies(ServerLevel level, BlockHitResult hit) {
        BlockPos at = hit.getBlockPos();
        BlockState s = level.getBlockState(at);
        if (!s.isSolidRender() || s.hasBlockEntity()) return covers(level, at, s) ? at : null;
        BlockPos on = at.relative(hit.getDirection());
        for (int k = 0; k < 8 && level.getBlockState(on).canBeReplaced() && level.getBlockState(on.below()).canBeReplaced(); k++) on = on.below();
        // Slid down a wall on to something: that's covered.
        BlockState below = level.getBlockState(on.below());
        if (hit.getDirection() != Direction.UP && !below.isSolidRender() && covers(level, on.below(), below)) return on.below();
        return level.getBlockState(on).canBeReplaced() && below.isFaceSturdy(level, on.below(), Direction.UP) ? on : null;
    }

    static boolean lay(ServerLevel level, BlockHitResult hit, ItemStack pall, @Nullable Entity by) {
        BlockPos at = lies(level, hit);
        ServerPlayer p = by instanceof ServerPlayer q ? q : null;
        if (at == null || !level.isInWorldBounds(at) || p != null && (!p.mayBuild() || !level.mayInteract(p, at) || !darktorch.compat.Claims.mayTake(level, at, p.getUUID()))) return false;
        // Nobody is shut in under it: what stands there would be stood in.
        if (level.getBlockState(at).canBeReplaced() && !level.getEntitiesOfClass(LivingEntity.class, new AABB(at), LivingEntity::isAlive).isEmpty()) return false;
        List<ItemStack> lying = new ArrayList<>();
        for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(LOOSE, 0.5, LOOSE), Pall::loose)) {
            if (lying.size() >= 27) break;
            lying.add(i.getItem().copy());
            i.discard();
        }
        CoveredBlock.cover(level, at, lying, p, pall);
        level.playSound(null, at, SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1.2f, 0.6f);
        return true;
    }

    /** What lies loose and goes under it with the rest: not what's kept for someone, or kept from ever going, as a boss's reward is. */
    public static boolean loose(ItemEntity i) {
        return i.isAlive() && !i.getItem().isEmpty() && i.getTarget() == null && i.getAge() != -32768;
    }

    /** Folded, in the hand. */
    public static final class Folded extends RelicItem {
        public Folded(Properties properties) {
            super(properties, Grade.YETZIRAH, false);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 0.6f, 0.5f);
            if (level instanceof ServerLevel server) {
                Projectile.spawnProjectileFromRotation(Thrown::new, server, stack.copyWithCount(1), player, 0, 0.9f, 0.3f);
                // Given up even by those who never run out, since it comes back.
                stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
    }

    /** In the air. */
    public static final class Thrown extends ThrowableItemProjectile {
        public Thrown(EntityType<? extends Thrown> type, Level level) {
            super(type, level);
        }

        public Thrown(Level level, LivingEntity from, ItemStack stack) {
            super(Relics.THROWN_PALL.get(), from, level, stack);
        }

        @Override
        protected Item getDefaultItem() {
            return Relics.PALL.get();
        }

        @Override
        protected double getDefaultGravity() {
            return 0.05;
        }

        private void back(ServerLevel level) {
            goesBack(level, blockPosition(), getOwner() == null ? null : getOwner().getUUID(), getItem());
            discard();
        }

        @Override
        protected void onHitEntity(EntityHitResult hit) {
            super.onHitEntity(hit);
            if (!(level() instanceof ServerLevel level) || isRemoved()) return;
            if (hit.getEntity() instanceof LivingEntity e && cover(level, e, getItem().copy(), getOwner())) discard();
            else back(level);
        }

        @Override
        protected void onHitBlock(BlockHitResult hit) {
            super.onHitBlock(hit);
            if (!(level() instanceof ServerLevel level) || isRemoved()) return;
            if (lay(level, hit, getItem().copy(), getOwner())) discard();
            else back(level);
        }

        @Override
        protected void onBelowWorld() {
            if (level() instanceof ServerLevel level) back(level);
            else super.onBelowWorld();
        }
    }
}
