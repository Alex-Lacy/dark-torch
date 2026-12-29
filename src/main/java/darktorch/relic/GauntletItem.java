package darktorch.relic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Gauntlet Thrown (abyss-relics.md 27.4): Briah, held, unique. Throw it at the feet of a player or a mob and a sealed
 * ring 24 blocks across closes round the two of you for 90 seconds. Nothing goes in or out, nothing is shot across it,
 * no teleport works, and every block broken or placed inside is put back as it was when it ends. It ends early when one
 * of you dies. Everything already inside stays inside. 10 minutes before it can be thrown again; a boss can't be
 * challenged.
 *
 * <p>Claimed land: it can't be thrown where the fight itself would be refused ({@link #mayChallenge}). A claims mod that
 * doesn't refuse attacks through NeoForge's events isn't seen; Dominion's own rule waits on AL's OK for Dominion code.
 * Fluids that flow and fire that spreads inside aren't put back.
 *
 * <p>PROVISIONAL numbers, not yet confirmed by AL or Balance: 24 blocks, 90 seconds, 10 minutes, a 16-block throw.
 */
public final class GauntletItem extends RelicItem {
    public static final int RADIUS = 12, LASTS = 1800, COOLDOWN = 12_000, THROW = 16;

    GauntletItem(Properties properties) {
        super(properties, Grade.BRIAH, true);
    }

    /** A ring and who is sealed in it. */
    public static final class Duel {
        final ServerLevel level;
        final Vec3 centre;
        final UUID a, b;
        final long until;
        final Set<UUID> inside = new HashSet<>();
        final Map<BlockPos, BlockState> was = new HashMap<>();

        Duel(ServerLevel level, Vec3 centre, UUID a, UUID b, long until) {
            this.level = level;
            this.centre = centre;
            this.a = a;
            this.b = b;
            this.until = until;
        }

        /** Remembers how a block inside stood, to put it back at the end. */
        public void remember(BlockPos pos, BlockState state) {
            was.putIfAbsent(pos.immutable(), state);
        }

        /** Somebody set a block down here, over what stood: it's theirs, and drops as usual if it's broken again inside. */
        public void setDown(BlockPos pos, BlockState over) {
            remember(pos, over);
            setDown.add(pos.immutable());
        }

        final Set<BlockPos> setDown = new HashSet<>();
        /** Where what first stood was broken: a block set there after is the setter's in full. */
        final Set<BlockPos> broken = new HashSet<>();
        /** Every thing the ring has already sorted into inside or out. */
        final Set<UUID> sorted = new HashSet<>();

        public boolean on() {
            return DUELS.contains(this);
        }

        boolean holds(Vec3 v) {
            return Math.hypot(v.x - centre.x, v.z - centre.z) < RADIUS;
        }

        boolean holds(BlockPos p) {
            return holds(Vec3.atCenterOf(p));
        }
    }

    static final List<Duel> DUELS = new ArrayList<>();

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        LivingEntity foe = aimed(p);
        if (foe == null || ClarentItem.huge(foe) || !mayChallenge(p, foe) || of(p) != null || of(foe) != null) {
            p.sendSystemMessage(Component.translatable("message.darktorch.gauntlet_no"), true);
            return InteractionResult.FAIL;
        }
        challenge(p, foe);
        p.getCooldowns().addCooldown(p.getItemInHand(hand), LASTS + COOLDOWN);
        return InteractionResult.SUCCESS_SERVER;
    }

    /**
     * Whether the thrower could already fight this foe where it stands. A player must be one they can harm, and the
     * ground must be ground they may act on. The attack is asked of every mod through NeoForge's attack event, so a
     * claims mod that forbids the fight there forbids the challenge too.
     */
    public static boolean mayChallenge(ServerPlayer p, LivingEntity foe) {
        if (foe instanceof Player other && !p.canHarmPlayer(other)) return false;
        if (!p.level().mayInteract(p, foe.blockPosition())) return false;
        return !net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.AttackEntityEvent(p, foe)).isCanceled();
    }

    @Nullable
    static LivingEntity aimed(ServerPlayer p) {
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1);
        LivingEntity best = null;
        double bestDot = 0.95;
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(THROW), x -> x != p && x.isAlive())) {
            Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye);
            if (to.length() > THROW) continue;
            double dot = to.normalize().dot(look);
            if (dot > bestDot && p.hasLineOfSight(e)) {
                bestDot = dot;
                best = e;
            }
        }
        return best;
    }

    /** Seals the two of them, and whatever else is already there, in a ring between them. */
    public static Duel challenge(ServerPlayer p, LivingEntity foe) {
        ServerLevel level = p.level();
        Vec3 centre = p.position().lerp(foe.position(), 0.5);
        Duel d = new Duel(level, centre, p.getUUID(), foe.getUUID(), level.getGameTime() + LASTS);
        for (Entity e : level.getEntities(null, new AABB(centre, centre).inflate(RADIUS, 64, RADIUS))) if (d.holds(e.position())) d.inside.add(e.getUUID());
        d.inside.add(p.getUUID());
        d.inside.add(foe.getUUID());
        DUELS.add(d);
        if (foe instanceof Mob m) m.setTarget(p);
        level.playSound(null, foe.blockPosition(), SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 1.5f, 0.6f);
        level.playSound(null, BlockPos.containing(centre), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 2f, 0.5f);
        return d;
    }

    @Nullable
    public static Duel of(Entity e) {
        for (Duel d : DUELS) if (d.level == e.level() && d.inside.contains(e.getUUID())) return d;
        return null;
    }

    @Nullable
    static Duel at(Level level, BlockPos pos) {
        for (Duel d : DUELS) if (d.level == level && d.holds(pos)) return d;
        return null;
    }

    // ---- Each tick ----

    static void tick(ServerTickEvent.Post event) {
        step();
    }

    public static void step() {
        if (DUELS.isEmpty()) return;
        for (Duel d : new ArrayList<>(DUELS)) {
            Entity a = d.level.getEntity(d.a), b = d.level.getEntity(d.b);
            boolean over = d.level.getGameTime() >= d.until || !(a instanceof LivingEntity la) || !la.isAlive() || !(b instanceof LivingEntity lb) || !lb.isAlive();
            if (over) {
                end(d);
                continue;
            }
            seal(d);
            long left = d.until - d.level.getGameTime();
            if (left % 20 == 0)
                for (Entity e : List.of(a, b)) if (e instanceof ServerPlayer sp) sp.sendSystemMessage(Component.translatable("message.darktorch.gauntlet_left", left / 20), true);
            if (d.level.getGameTime() % 4 == 0) ring(d);
        }
    }

    /** Keeps the inside in and the outside out. */
    static void seal(Duel d) {
        for (Entity e : d.level.getEntities(null, new AABB(d.centre, d.centre).inflate(RADIUS + 6, 96, RADIUS + 6))) {
            Vec3 from = new Vec3(e.getX() - d.centre.x, 0, e.getZ() - d.centre.z);
            double r = from.length();
            // Whatever first appears inside (a drop, a shot) is inside, and a shot is on its shooter's side.
            if (!(e instanceof LivingEntity) && d.sorted.add(e.getUUID()) && (r < RADIUS || e instanceof Projectile shot && shot.getOwner() != null && d.inside.contains(shot.getOwner().getUUID())))
                d.inside.add(e.getUUID());
            boolean member = d.inside.contains(e.getUUID());
            if (r < 0.01) continue;
            Vec3 out = from.normalize();
            // A shot that reaches the ring is turned back, not destroyed: a trident is somebody's.
            if (e instanceof Projectile) {
                if (member ? r > RADIUS - 0.5 : r < RADIUS + 0.5) {
                    Vec3 v = e.getDeltaMovement();
                    e.teleportTo(d.centre.x + out.x * (member ? RADIUS - 0.6 : RADIUS + 0.6), e.getY(), d.centre.z + out.z * (member ? RADIUS - 0.6 : RADIUS + 0.6));
                    e.setDeltaMovement(-v.x * 0.3, v.y, -v.z * 0.3);
                    e.needsSync = true;
                }
                continue;
            }
            if (member && r > RADIUS - 0.6) shove(e, d.centre.add(out.scale(RADIUS - 1)), out.scale(-0.4));
            else if (!member && r < RADIUS + 0.6) shove(e, d.centre.add(out.scale(RADIUS + 1)), out.scale(0.4));
        }
    }

    static void shove(Entity e, Vec3 to, Vec3 push) {
        e.teleportTo(to.x, e.getY(), to.z);
        e.setDeltaMovement(push.x, Math.max(0, e.getDeltaMovement().y), push.z);
        if (e instanceof ServerPlayer p) p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(p));
    }

    static void ring(Duel d) {
        double y = d.centre.y;
        for (int k = 0; k < 48; k++) {
            double t = k * Math.PI * 2 / 48;
            d.level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, d.centre.x + Math.cos(t) * RADIUS, y + d.level.getRandom().nextDouble() * 3, d.centre.z + Math.sin(t) * RADIUS, 1, 0, 0.2, 0, 0.01);
        }
    }

    /** Ends a duel and puts back every block that was changed inside it. Whatever was set down inside is given back where it stands, not lost. */
    public static void end(Duel d) {
        DUELS.remove(d);
        Set<BlockPos> given = new HashSet<>();
        for (var e : d.was.entrySet()) {
            BlockPos pos = e.getKey();
            BlockState now = d.level.getBlockState(pos);
            boolean theirs = d.setDown.contains(pos) && d.broken.contains(pos);
            if (!now.isAir() && (now != e.getValue() || theirs) && given.add(pos)) {
                // A bed or a door is one thing in two blocks: give it once, from whichever half drops it.
                BlockPos other = partner(pos, now);
                List<ItemStack> drops = new ArrayList<>(Block.getDrops(now, d.level, pos, d.level.getBlockEntity(pos)));
                if (other != null && d.level.getBlockState(other).is(now.getBlock()) && given.add(other)) {
                    BlockState half = d.level.getBlockState(other);
                    if (!half.equals(d.was.get(other))) drops.addAll(Block.getDrops(half, d.level, other, d.level.getBlockEntity(other)));
                }
                if (drops.isEmpty() && now.getBlock().asItem() != Items.AIR) drops.add(new ItemStack(now.getBlock().asItem()));
                // One slab set on another gives back only the one: what stood before is put back, not given too.
                if (now.is(e.getValue().getBlock()) && !theirs) take(drops, Block.getDrops(e.getValue(), d.level, pos, null));
                for (ItemStack s : drops) Block.popResource(d.level, pos, s);
                // Lift both halves away quietly, or taking one would break the other and drop it again.
                if (other != null && d.level.getBlockState(other).is(now.getBlock())) d.level.setBlock(other, Blocks.AIR.defaultBlockState(), QUIETLY);
                if (other != null) d.level.setBlock(pos, Blocks.AIR.defaultBlockState(), QUIETLY);
            }
        }
        // Then put everything back at once, quietly, so nothing set down breaks off what it stood on and drops again; and only then let the neighbours know.
        for (var e : d.was.entrySet()) d.level.setBlock(e.getKey(), e.getValue(), QUIETLY);
        for (var e : d.was.entrySet()) {
            e.getValue().updateNeighbourShapes(d.level, e.getKey(), Block.UPDATE_ALL);
            d.level.updateNeighborsAt(e.getKey(), e.getValue().getBlock(), null);
        }
        d.level.playSound(null, BlockPos.containing(d.centre), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.5f, 0.8f);
    }

    /** Changes a block telling no neighbour and dropping nothing. */
    private static final int QUIETLY = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    /** The other half of a two-block thing, or null. */
    static BlockPos partner(BlockPos pos, BlockState state) {
        if (state.hasProperty(BlockStateProperties.BED_PART) && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING))
            return pos.relative(net.minecraft.world.level.block.BedBlock.getConnectedDirection(state));
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF))
            return state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
        return null;
    }

    /** Takes each of these out of drops, as far as they go. */
    static void take(List<ItemStack> drops, List<ItemStack> these) {
        for (ItemStack t : these) {
            int left = t.getCount();
            for (ItemStack s : drops) {
                if (left == 0) break;
                if (!ItemStack.isSameItemSameComponents(s, t)) continue;
                int off = Math.min(left, s.getCount());
                s.shrink(off);
                left -= off;
            }
        }
        if (!(drops instanceof ArrayList)) return;
        drops.removeIf(ItemStack::isEmpty);
    }

    // ---- What happens inside ----

    static void broke(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (!(event.getLevel() instanceof Level level) || !(at(level, event.getPos()) instanceof Duel d)) return;
        d.was.putIfAbsent(event.getPos().immutable(), event.getState());
        if (!d.setDown.contains(event.getPos())) d.broken.add(event.getPos().immutable());
    }

    static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof Level level)) return;
        var snapshots = event instanceof BlockEvent.EntityMultiPlaceEvent multi ? multi.getReplacedBlockSnapshots() : List.of(event.getBlockSnapshot());
        for (var snap : snapshots) if (at(level, snap.getPos()) instanceof Duel d) d.setDown(snap.getPos(), snap.getState());
    }

    static void blown(ExplosionEvent.Detonate event) {
        for (BlockPos pos : event.getAffectedBlocks()) if (at(event.getLevel(), pos) instanceof Duel d) d.was.putIfAbsent(pos.immutable(), event.getLevel().getBlockState(pos));
    }

    /** What's broken inside will be back, so it drops nothing; but what a shulker box held is spilled, or the box would come back empty and it would be gone. */
    static void drops(BlockDropsEvent event) {
        if (!(at(event.getLevel(), event.getPos()) instanceof Duel d)) return;
        // What somebody set down here and then broke drops as anywhere else, less what stood before, which comes back.
        BlockPos pos = event.getPos(), other = partner(pos, event.getState());
        if (d.setDown.contains(pos) || other != null && d.setDown.contains(other)) {
            BlockState before = d.was.getOrDefault(pos, Blocks.AIR.defaultBlockState());
            if (event.getState().is(before.getBlock()) && !d.broken.contains(pos)) {
                take(event.getDrops().stream().map(net.minecraft.world.entity.item.ItemEntity::getItem).toList(), Block.getDrops(before, event.getLevel(), pos, null));
                event.getDrops().removeIf(i -> i.getItem().isEmpty());
            }
            // Gone now, so nothing more to give back for it; what stood before is still put back.
            d.setDown.remove(pos);
            return;
        }
        if (event.getBlockEntity() instanceof net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity box)
            net.minecraft.world.Containers.dropContents(event.getLevel(), event.getPos(), box);
        event.setCanceled(true);
    }

    static void teleport(EntityTeleportEvent event) {
        Entity e = event.getEntity();
        Duel d = of(e);
        if (d != null || at(e.level(), BlockPos.containing(event.getTarget())) != null) event.setCanceled(true);
    }

    /** When the server stops, while its world can still be written: every duel ends and puts its blocks back. */
    public static void stopping(net.neoforged.neoforge.event.server.ServerStoppingEvent event) {
        endAll();
    }

    public static void endAll() {
        for (Duel d : new ArrayList<>(DUELS)) end(d);
        DUELS.clear();
    }
}
