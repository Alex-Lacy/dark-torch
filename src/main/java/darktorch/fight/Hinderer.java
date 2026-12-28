package darktorch.fight;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jspecify.annotations.Nullable;

/**
 * A quarter of a broken wheel, with an eye in it. It never hurts anyone. Look at a door, a chest, a lectern or a creature for two seconds and
 * it rolls over and sits in front of it, and there's no moving it; so look at the wrong one, and use the right one with a glance. Fooled
 * three times by somebody, it gives them up for a day; and the first time that ever happens to them, it shrinks down into the Hindering Step,
 * which is theirs.
 *
 * <p>It has the shape of a fight and none of the rest: no bar, no health, and nobody ever joins it.
 */
public class Hinderer extends Fight<Hinderer.Act> {
    public enum Act { ROCKS, ROLLS, SETTLES, SITS, LEANS, SHUTS, LEAVES }

    public static final int STARE = 40, GLANCE = 10, SETTLE = 12, LEAN = 14, STAYS = 160, FOOLED = 200, SHUT = 40, SHRINK = 30, LIDS = 3;
    private static final double SEES = 24, WALL = 3;
    private static final String DONE = "darktorch_hinderer_done", STEP = "hindering_step";
    /** What it turns into for the tests, while there's no relic of that name. */
    public @Nullable Item stands;
    private static final EntityDataAccessor<Integer> EYE_ON = SynchedEntityData.defineId(Hinderer.class, EntityDataSerializers.INT), TAKEN = SynchedEntityData.defineId(Hinderer.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> EYE_AT = SynchedEntityData.defineId(Hinderer.class, EntityDataSerializers.BLOCK_POS);

    /** Something it can sit in front of: a block, by its lowest corner, or a creature. */
    private record Sight(@Nullable BlockPos at, @Nullable UUID who) {}

    private static final class Gaze {
        @Nullable Sight on;
        int looked, away;
        double from;
        Vec3 last = Vec3.ZERO;
    }

    private final Map<UUID, Gaze> gazes = new HashMap<>();
    private final Map<UUID, Integer> fooled = new HashMap<>();
    private @Nullable Sight sits;
    /** The way it was put here to sit in, or null for one that only wanders. */
    private @Nullable BlockPos post;
    /** Who brought it there, and how long ago it settled. */
    private @Nullable UUID by;
    private int settled, stays, nobody, stuck;
    /** Whoever it's about to belong to. */
    private @Nullable UUID wins;
    private Vec3 goal = Vec3.ZERO, faces = Vec3.ZERO;
    private final ArrayDeque<Vec3> road = new ArrayDeque<>();

    public Hinderer(EntityType<? extends Hinderer> type, Level level) {
        super(type, level, "hinderer", Act.class, BossEvent.BossBarColor.WHITE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(EYE_ON, -1).define(TAKEN, 0).define(EYE_AT, BlockPos.ZERO);
    }

    @Override
    protected boolean barred() {
        return false;
    }

    // ---- Its post ----

    /** The one in the Astrologer's doorway. It can be drawn off like any other, by things people have brought as well, or there might be nothing to draw it with. */
    @Override
    public void lair(String key) {
        super.lair(key);
        if (key.startsWith("hinderer_door/")) guards();
    }

    /** Sits down where it stands, across the way. */
    public void guards() {
        snapTo(home.x, home.y, home.z, 0, 0);
        yBodyRot = yHeadRot = 0;
        post = BlockPos.containing(home);
        sits = new Sight(post, null);
        faces = new Vec3(0, 0, 1);
        act(Act.SITS);
    }

    // ---- Looking ----

    /** Whether it would sit in front of one of these. */
    static boolean opens(Level level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.getBlock() instanceof DoorBlock || s.getBlock() instanceof FenceGateBlock || s.getBlock() instanceof TrapDoorBlock || s.getBlock() instanceof LecternBlock || level.getBlockEntity(p) instanceof Container;
    }

    private static BlockPos foot(Level level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.getBlock() instanceof DoorBlock && s.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? p.below() : p.immutable();
    }

    private @Nullable Sight looks(ServerLevel level, ServerPlayer p) {
        BlockHitResult hit = (BlockHitResult) p.pick(SEES, 1, false);
        Vec3 eye = p.getEyePosition(), to = hit.getLocation();
        var e = ProjectileUtil.getEntityHitResult(level, p, eye, to, new AABB(eye, to).inflate(1), x -> x instanceof LivingEntity && !(x instanceof ServerPlayer) && !(x instanceof Hinderer) && x.isAlive() && !x.isInvisible(), 0.1f);
        if (e != null) return new Sight(null, e.getEntity().getUUID());
        if (hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS || !opens(level, hit.getBlockPos())) return null;
        BlockPos at = foot(level, hit.getBlockPos());
        return post == null && Lairs.Ledger.of(level).get(placed(at)) != 0 ? null : new Sight(at, null);
    }

    private @Nullable Vec3 where(ServerLevel level, Sight s) {
        if (s.at != null) return s.at.equals(post) ? home : opens(level, s.at) ? Vec3.atBottomCenterOf(s.at) : null;
        return level.getEntity(s.who) instanceof LivingEntity e && e.isAlive() ? e.position() : null;
    }

    private static boolean done(ServerPlayer p) {
        return p.getPersistentData().getLongOr(DONE, 0) > p.level().getGameTime();
    }

    /** Two seconds on one thing, and a glance away doesn't count. Returns whoever has looked longest at something it isn't already in front of. */
    private @Nullable ServerPlayer watches(ServerLevel level) {
        ServerPlayer best = null;
        int most = 0;
        for (ServerPlayer p : level.players()) {
            if (p.distanceTo(this) > 40 || p.isSpectator() || !p.isAlive() || done(p)) {
                gazes.remove(p.getUUID());
                continue;
            }
            Gaze g = gazes.computeIfAbsent(p.getUUID(), u -> new Gaze());
            Sight s = looks(level, p);
            if (g.on != null && g.on.equals(s)) {
                g.away = 0;
                g.looked++;
            } else if (g.on != null && g.away < GLANCE) g.away++;
            else {
                g.on = s;
                g.looked = s == null ? 0 : 1;
                g.away = 0;
                Vec3 at = s == null ? null : where(level, s);
                g.from = at == null ? 0 : at.distanceTo(p.position());
            }
            if (g.on == null || g.on.equals(sits)) continue;
            Vec3 at = where(level, g.on);
            if (at == null) continue;
            // Once bitten, it wants to see you mean it.
            if (g.looked >= STARE && fooled.getOrDefault(p.getUUID(), 0) > 0 && g.from - at.distanceTo(p.position()) < 0.7) continue;
            if (g.looked > most) {
                most = g.looked;
                best = p;
            }
        }
        ServerPlayer near = best != null ? best : (ServerPlayer) level.getNearestPlayer(this, 24);
        entityData.set(EYE_ON, near == null ? -1 : near.getId());
        entityData.set(TAKEN, Math.min(STARE, most));
        if (best != null) entityData.set(EYE_AT, BlockPos.containing(where(level, gazes.get(best.getUUID()).on).add(0, 1, 0)));
        return most >= STARE ? best : null;
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        stays--;
        settled++;
        nobody = level.getNearestPlayer(this, 40) == null ? nobody + 1 : 0;
        if (post != null) {
            ServerPlayer p = (ServerPlayer) level.getNearestPlayer(this, 8);
            if (act() == Act.SITS && p != null && done(p)) {
                by = p.getUUID();
                act(Act.SHUTS);
            }
            // It doesn't take it up again once it has given up.
            if (act() == Act.SHUTS) post = null;
            else if (nobody > 600) {
                nobody = 0;
                guards();
                return;
            }
        }
        if (act() == Act.SITS && (sits == null || where(level, sits) == null || nobody > 600)) {
            sits = null;
            act(Act.ROCKS);
        }
        switch (act()) {
            case ROCKS, SITS -> {
                stand();
                if (act() == Act.ROCKS && since % 60 == 30) sound(SoundEvents.CHAIN_STEP, 0.7f, 0.5f);
                ServerPlayer p = watches(level);
                if (p == null || stays > 0 || stoodOn(level)) return;
                Sight s = gazes.get(p.getUUID()).on;
                if (!sets(level, p, s)) {
                    gazes.remove(p.getUUID());
                    return;
                }
                by = p.getUUID();
                sits = s;
                sound(SoundEvents.SLIME_BLOCK_HIT, 1.2f, 1.6f);
                act(Act.ROLLS);
            }
            case ROLLS, LEAVES -> rolls(level);
            case SETTLES -> {
                stand();
                turn(quarter(faces), 30);
                if (since == SETTLE) sound(SoundEvents.ANVIL_LAND, 0.8f, 0.5f);
                if (since < SETTLE) return;
                settled = 0;
                act(Act.SITS);
            }
            case LEANS -> {
                stand();
                if (since >= LEAN) act(sits == null ? Act.ROCKS : Act.SITS);
            }
            case SHUTS -> {
                stand();
                if (since < SHUT || wins == null && stoodOn(level)) return;
                if (wins != null && shrinks(level)) return;
                ServerPlayer p = by == null ? null : (ServerPlayer) level.getPlayerByUUID(by);
                Vec3 from = p == null ? position().subtract(way()) : p.position();
                sits = null;
                goal = position().add(position().subtract(from).multiply(1, 0, 1).normalize().scale(14));
                route(level, goal);
                act(Act.LEAVES);
            }
        }
    }

    private @Nullable Item prize() {
        return stands != null ? stands : BuiltInRegistries.ITEM.getOptional(darktorch.DarkTorchMod.id(STEP)).orElse(null);
    }

    /** Down to nothing, and what's left is for them alone. Returns false if they've gone, and it only leaves. */
    private boolean shrinks(ServerLevel level) {
        Item prize = prize();
        if (prize == null || !(level.getPlayerByUUID(wins) instanceof ServerPlayer p)) {
            wins = null;
            getAttribute(Attributes.SCALE).setBaseValue(1);
            return false;
        }
        int into = since - SHUT;
        if (into % 6 == 0) sound(SoundEvents.CHAIN_STEP, 1.2f, 0.6f + into * 0.04f);
        getAttribute(Attributes.SCALE).setBaseValue(Math.max(0.12, 1 - into / (double) SHRINK));
        if (into < SHRINK) return true;
        if (OncePerPlayer.gives(p, STEP)) {
            ItemEntity it = new ItemEntity(level, getX(), getY() + 0.1, getZ(), new ItemStack(prize), 0, 0, 0);
            it.setTarget(wins);
            it.setUnlimitedLifetime();
            it.setPickUpDelay(20);
            level.addFreshEntity(it);
        }
        sound(SoundEvents.CHAIN_PLACE, 1.2f, 1.9f);
        sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.5f, 1.4f);
        away(level);
        discard();
        return true;
    }

    private boolean stoodOn(ServerLevel level) {
        AABB top = getBoundingBox().inflate(0.1, 0, 0.1).setMinY(getBoundingBox().maxY - 0.2).setMaxY(getBoundingBox().maxY + 0.3);
        return !level.getEntitiesOfClass(LivingEntity.class, top, e -> e != this && e.getY() >= getBoundingBox().maxY - 0.2).isEmpty();
    }

    // ---- Getting in the way ----

    /** Works out where it'll sit, and the way there. Returns whether it can, and will. */
    private boolean sets(ServerLevel level, ServerPlayer p, Sight s) {
        Vec3 at = where(level, s);
        if (at == null) return false;
        Vec3 side = p.position().subtract(at).multiply(1, 0, 1);
        if (side.lengthSqr() < 0.01) return false;
        // Square on to a door or a chest, on whichever side it's looked at from.
        if (s.at != null) {
            BlockState b = level.getBlockState(s.at);
            Direction.Axis axis = b.getBlock() instanceof DoorBlock ? b.getValue(DoorBlock.FACING).getAxis() : null;
            side = axis == Direction.Axis.X || axis == null && Math.abs(side.x) > Math.abs(side.z) ? new Vec3(Math.signum(side.x == 0 ? 1 : side.x), 0, 0) : new Vec3(0, 0, Math.signum(side.z == 0 ? 1 : side.z));
            if (axis != null && shutsIn(level, s.at)) return false;
        }
        faces = side.normalize();
        goal = at.add(faces.scale(s.at != null ? 1.6 : 2.2));
        return route(level, goal);
    }

    /** Whether shutting this door leaves anybody nowhere else to go. */
    private boolean shutsIn(ServerLevel level, BlockPos door) {
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(Vec3.atCenterOf(door)) > 32 * 32) continue;
            ArrayDeque<BlockPos> next = new ArrayDeque<>();
            Set<BlockPos> been = new HashSet<>();
            BlockPos from = p.blockPosition();
            next.add(from);
            been.add(from);
            boolean out = false;
            while (!next.isEmpty() && !out) {
                BlockPos q = next.poll();
                for (Direction d : Direction.values()) {
                    BlockPos n = q.relative(d);
                    if (n.equals(door) || n.equals(door.above()) || been.contains(n)) continue;
                    BlockState b = level.getBlockState(n);
                    if (!b.getCollisionShape(level, n).isEmpty() && !(b.getBlock() instanceof DoorBlock) && !(b.getBlock() instanceof FenceGateBlock)) continue;
                    been.add(n);
                    next.add(n);
                    if (been.size() > 1500) out = true;
                }
            }
            if (!out) return true;
        }
        return false;
    }

    /** The way there along the ground. If a gap is too narrow for it, the way ends in the gap, and so does it. */
    private boolean route(ServerLevel level, Vec3 to) {
        road.clear();
        stuck = 0;
        Path path = getNavigation().createPath(BlockPos.containing(to), 1);
        if (path == null) return position().distanceTo(to) < 1.5;
        for (int k = 1; k < path.getNodeCount(); k++) road.add(Vec3.atBottomCenterOf(path.getNodePos(k)));
        Vec3 end = road.isEmpty() ? position() : road.peekLast();
        return end.distanceTo(to) < 9;
    }

    private void rolls(ServerLevel level) {
        if (since % 7 == 0) sound(SoundEvents.CHAIN_STEP, 1.4f, 0.6f);
        Vec3 next = road.peek();
        if (next == null) {
            // The last of it, without a road.
            if (act() == Act.LEAVES) act(Act.ROCKS);
            else if (since > 200 || goal.subtract(position()).horizontalDistance() > 2.5 || onto(level, goal)) act(Act.SETTLES);
            return;
        }
        if (onto(level, next)) road.poll();
        if (++stuck <= 400) return;
        road.clear();
        act(act() == Act.LEAVES ? Act.ROCKS : Act.SETTLES);
    }

    /** Never off an edge: if there's nothing under where it's going, it stops there. */
    private boolean onto(ServerLevel level, Vec3 to) {
        Vec3 left = to.subtract(position()).multiply(1, 0, 1);
        if (left.length() < 0.3) return true;
        Vec3 ahead = position().add(left.normalize().scale(0.8));
        if (onGround() && Math.abs(ground(level, ahead).y - getY()) > 1.6 && left.length() > 0.8) {
            road.clear();
            return true;
        }
        double pace = Math.min(left.length(), number("pace", 0.42));
        if (horizontalCollision && since % 5 == 0 && left.length() < 2.5) return true;
        turn(Zone.yaw(left), 30);
        push(left.normalize(), pace);
        return false;
    }

    private static float quarter(Vec3 way) {
        return Math.round(Zone.yaw(way) / 90) * 90;
    }

    // ---- What it's like to have there ----

    private boolean down() {
        Act a = act();
        return a == Act.SITS || a == Act.LEANS || a == Act.SHUTS;
    }

    /** Five long and three high, across whichever way it faces; and rolling, only as wide as it is thick. */
    @Override
    protected AABB makeBoundingBox(Vec3 at) {
        if (acts == null || !down()) return super.makeBoundingBox(at);
        boolean along = Math.abs(Math.round(getYRot() / 90)) % 2 == 0;
        double x = along ? 2.5 : 0.6, z = along ? 0.6 : 2.5;
        return new AABB(at.x - x, at.y, at.z - z, at.x + x, at.y + 3, at.z + z);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        setBoundingBox(makeBoundingBox());
    }

    @Override
    public void act(Act to) {
        super.act(to);
        setBoundingBox(makeBoundingBox());
    }

    /** Anyone it came down on can walk out of it. */
    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return isAlive() && (other == null || !other.getBoundingBox().deflate(0.05).intersects(getBoundingBox()));
    }

    @Override
    public void push(Entity other) {}

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        // Lava and a long drop are nothing to it. A blow from somebody's hand it leans on.
        if (source.getDirectEntity() instanceof ServerPlayer p && (act() == Act.SITS || act() == Act.ROCKS)) leans(level, p);
        else if (source.getDirectEntity() != null) sound(SoundEvents.ANVIL_PLACE, 0.4f, 0.7f);
        return false;
    }

    private void leans(ServerLevel level, ServerPlayer p) {
        stays = STAYS;
        act(Act.LEANS);
        sound(SoundEvents.CHAIN_PLACE, 1.4f, 0.5f);
        Vec3 off = p.position().subtract(position()).multiply(1, 0, 1).normalize();
        double far = 0;
        for (double d = 0.5; d <= 2; d += 0.5) {
            if (Math.abs(ground(level, p.position().add(off.scale(d + 0.4))).y - p.getY()) > 1.1 || !level.noCollision(p, p.getBoundingBox().move(off.scale(d)).move(0, 0.05, 0))) break;
            far = d;
        }
        // On ordinary ground a shove of so much a tick goes about twice as far as that.
        if (far > 0) darktorch.abyss.mob.Blows.push(p, off, far * 0.42, 0.12);
    }

    // ---- What's shut, and being fooled ----

    /** Whether it's sitting on this, or on the wall round it. */
    private boolean bars(BlockPos p) {
        if (!down() || act() == Act.SHUTS || sits == null || sits.at == null || position().distanceToSqr(Vec3.atBottomCenterOf(sits.at)) > 25) return false;
        return p.equals(sits.at) || p.distSqr(sits.at) <= WALL * WALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return bars(p);
    }

    /** A block it's in front of can't be built over, but there's nothing wrong with building. */
    @Override
    protected boolean lets(BlockPos p) {
        return true;
    }

    /** Somebody has opened something. */
    private void opened(ServerPlayer p, BlockPos at) {
        if (act() != Act.SITS && act() != Act.LEANS || sits == null || settled > FOOLED || !p.getUUID().equals(by) || at.equals(sits.at) || p.distanceTo(this) > 40) return;
        int times = fooled.merge(p.getUUID(), 1, Integer::sum);
        settled = FOOLED + 1;
        form(Math.max(form(), times));
        sound(SoundEvents.SLIME_BLOCK_PLACE, 1.4f, 0.6f);
        if (times < LIDS) return;
        fooled.remove(p.getUUID());
        gazes.remove(p.getUUID());
        p.getPersistentData().putLong(DONE, p.level().getGameTime() + 24_000);
        p.sendOverlayMessage(Component.translatable("message.darktorch.hinderer.done"));
        net.minecraft.world.entity.ExperienceOrb.award(p.level(), p.position(), ticks("experience", 30));
        wins = prize() != null && !OncePerPlayer.had(p, STEP) ? p.getUUID() : null;
        act(Act.SHUTS);
    }

    private static String placed(BlockPos p) {
        return "placed/" + Long.toHexString(p.asLong());
    }

    private static List<Hinderer> near(Level level, Vec3 at) {
        List<Hinderer> out = new ArrayList<>();
        for (Fight<?> f : new ArrayList<>(Arena.ABOUT)) if (f instanceof Hinderer h && !h.isRemoved() && h.level() == level && h.position().distanceToSqr(at) < 48 * 48) out.add(h);
        return out;
    }

    static void register(IEventBus bus) {
        bus.addListener((PlayerInteractEvent.RightClickBlock e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || !opens(p.level(), e.getPos())) return;
            BlockPos at = foot(p.level(), e.getPos());
            for (Hinderer h : near(p.level(), Vec3.atCenterOf(at))) if (h.bars(at) && !p.hasInfiniteMaterials()) {
                h.sound(SoundEvents.CHAIN_HIT, 1, 0.5f);
                e.setCanceled(true);
                e.setCancellationResult(InteractionResult.FAIL);
                return;
            }
            if (e.getHand() == InteractionHand.MAIN_HAND && !p.isSecondaryUseActive()) for (Hinderer h : near(p.level(), Vec3.atCenterOf(at))) h.opened(p, at);
        });
        // Whatever a player puts down in the Abyss is theirs, and it leaves it alone.
        bus.addListener((BlockEvent.EntityPlaceEvent e) -> {
            if (e.getLevel() instanceof ServerLevel level && e.getEntity() instanceof ServerPlayer && level.dimension() == darktorch.abyss.Abyss.LEVEL && opens(level, e.getPos())) Lairs.Ledger.of(level).gone(placed(foot(level, e.getPos())), 1);
        });
    }

    // ---- On a screen, and for the tests ----

    /** Whose face its eye is on, or null. */
    public @Nullable Entity watching() {
        return level().getEntity(entityData.get(EYE_ON));
    }

    /** What it's having its attention drawn to, and how far it has got, from 0 to 1. */
    public Vec3 drawn() {
        return Vec3.atCenterOf(entityData.get(EYE_AT));
    }

    public float taken() {
        return entityData.get(TAKEN) / (float) STARE;
    }

    public Vec3 homeAt() {
        return home;
    }

    public int fooled(ServerPlayer p) {
        return fooled.getOrDefault(p.getUUID(), 0);
    }

    public static boolean leftAlone(ServerPlayer p) {
        return done(p);
    }

    /** How far down its lid is, in thirds. */
    public int lid() {
        return act() == Act.SHUTS || act() == Act.LEAVES ? LIDS : form();
    }
}
