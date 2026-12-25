package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.Blows;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Ladon (netzach-fights.md section 4a): a place to rob, and no fight at all. Eight heads round a dead tree, and one of them always awake.
 * Every apple taken wakes the head that lay by it. When all eight are awake the garden shuts to whoever woke the last.
 */
public class Ladon extends Fight<Ladon.Act> {
    public enum Act { WATCHES, CLOSES }

    /** Which heads are awake, which apples are left, and which of its three points the watch is looking at. */
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Ladon.class, EntityDataSerializers.INT);
    public static final int HEADS = 8, LOOKS = 80, TURN = LOOKS * 9, PICKS = 30, SHUTS = 60, QUIET = 600;
    private static final int VISIT = 24_000, WALL = 15;
    public static final double SEES = 12, ASIDE = 48, HALF = 22;
    private static final long REGROWS = 3L * 24 * 60 * 60 * 1000;
    /** Its lengths as they're drawn: how far out, how thick, and from where to how far round. */
    private static final double[][] RINGS = {{8.25, 2.5, 34, 296}, {4.75, 2.25, 200, 304}};

    private final Prop[] heads = new Prop[HEADS], apples = new Prop[HEADS];
    /** Until when each is awake because of something somebody did. */
    private final int[] roused = new int[HEADS];
    private final Map<UUID, Integer> seen = new HashMap<>(), noisy = new HashMap<>();
    private final Map<UUID, Double> fell = new HashMap<>();
    private final Map<UUID, long[]> visits = new HashMap<>();
    private final Map<UUID, Long> shut = new HashMap<>();
    private int left = 0xFF, clock, watch;
    private long grows;
    private boolean read;
    private @Nullable UUID culprit, picks;
    private int picking = -1, pickAt, pickFor;

    // ---- Client only ----
    private final float[] gaze = new float[HEADS], lift = new float[HEADS];

    public Ladon(EntityType<? extends Ladon> type, Level level) {
        super(type, level, "ladon", Act.class, BossEvent.BossBarColor.WHITE);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, 0xFF00);
    }

    public boolean awake(int head) {
        return (entityData.get(STATE) >> head & 1) != 0;
    }

    public boolean apple(int head) {
        return (entityData.get(STATE) >> 8 + head & 1) != 0;
    }

    public int awake() {
        return Integer.bitCount(entityData.get(STATE) & 0xFF);
    }

    /** Where a head is looking, in degrees to one side of straight on. */
    public double looks(int head) {
        return ((entityData.get(STATE) >> 16) + head) % 3 * ASIDE - ASIDE;
    }

    @Override
    protected boolean barred() {
        return false;
    }

    @Override
    protected int colour() {
        return 0xFAA634;
    }

    // ---- Where everything is ----

    /** Which way a head lies, asleep. */
    public static float yaw(int head) {
        return -45 * head - 100 + (head % 3 != 0 ? 24 : -30) + 14;
    }

    private static Vec3 round(double degrees, double r, double up) {
        double q = Math.toRadians(degrees);
        return new Vec3(r * Math.cos(q), up, -r * Math.sin(q));
    }

    private static Vec3 neck(int head) {
        return round(45 * head + 10, head % 2 == 1 ? 8.25 : 4.75, 2.6);
    }

    static Vec3 hangs(int head) {
        double a = 45 * head + 10, q = Math.toRadians(a) + 1.2;
        return round(a, head % 2 == 1 ? 8.415 : 4.845, head % 2 == 1 ? 2.4 : 2.15).add(1.375 * Math.cos(q), 0, -1.375 * Math.sin(q));
    }

    private static final class Garden {
        static final Arena ALL = garden();
    }

    private static Arena garden() {
        Arena a = new Arena();
        for (int x = -WALL; x <= WALL; x++) for (int z = -WALL; z <= WALL + 5; z++) {
            boolean path = z > WALL;
            if (path && Math.abs(x) > 2) continue;
            int far = Math.max(Math.abs(x), Math.abs(z)), h = Math.floorMod(x * 734287 + z * 912271 + x * z * 31, 100);
            boolean way = Math.abs(x) <= 1 && z > 9;
            a.set(x, -2, z, AbyssBlocks.WITHERED_SOIL.get()).set(x, -1, z, way && h < 80 || h < 12 ? AbyssBlocks.WITHERED_SOIL.get() : AbyssBlocks.DRY_MOSS.get());
            boolean wall = far == WALL && !path && !(z == WALL && Math.abs(x) <= 1);
            for (int y = 0; y <= (path ? 4 : 11); y++) a.set(x, y, z, wall && y < (h < 20 ? 4 : 5) ? AbyssBlocks.BRAMBLE_HEDGE.get() : Blocks.AIR);
        }
        // Its body is as solid as it looks. The gaps in it are the only way in.
        for (double[] ring : RINGS) for (double d = ring[2] + 4; d < ring[2] + ring[3]; d += 1.5) for (double w = -0.55; w <= 0.56; w += 0.55) {
            Vec3 p = round(d, ring[0] + w, 0);
            for (int y = 0; y < 2; y++) a.set(Mth.floor(p.x + 0.5), y, Mth.floor(p.z + 0.5), Blocks.BARRIER);
        }
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.hypot(x, z) < 2.4) for (int y = 0; y < (x == 0 && z == 0 ? 8 : 3); y++) a.set(x, y, z, Blocks.BARRIER);
        return a;
    }

    @Override
    public Arena arena() {
        return Garden.ALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        Vec3 off = Vec3.atBottomCenterOf(p).subtract(home);
        return Math.max(Math.abs(off.x), Math.abs(off.z)) < WALL + 0.6 && off.y > -3 && off.y < 11;
    }

    private boolean inside(Vec3 at, double more) {
        Vec3 off = at.subtract(home);
        return Math.max(Math.abs(off.x), Math.abs(off.z)) < WALL + more && off.y > -2 && off.y < 12;
    }

    // ---- The watch ----

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        turn(0);
        if (!read) {
            read = true;
            left = 0xFF & ~(int) recall(level, "taken");
            grows = recall(level, "grows");
        }
        if (left != 0xFF && grows > 0 && System.currentTimeMillis() > grows && level.players().stream().noneMatch(p -> inside(p.position(), 8))) {
            left = 0xFF;
            remember(level, "taken", 0);
        }
        things(level);
        if (act() == Act.CLOSES) closes(level);
        else watches(level);
        int awake = act() == Act.CLOSES ? 0xFF : awakes();
        entityData.set(STATE, awake | left << 8 | clock / LOOKS % 3 << 16);
        // The fewer of them that sleep, the quieter it is.
        if (act() == Act.WATCHES && tickCount % 23 == 0) {
            int k = random.nextInt(HEADS);
            if ((awake >> k & 1) == 0) level.playSound(null, heads[k].getX(), heads[k].getY(), heads[k].getZ(), SoundEvents.FOX_SLEEP, SoundSource.HOSTILE, 0.8f, 0.4f + random.nextFloat() * 0.15f);
        }
    }

    private int awakes() {
        int mask = 0;
        for (int k = 0; k < HEADS; k++) if ((left >> k & 1) == 0 || roused[k] > tickCount) mask |= 1 << k;
        // Until somebody takes one they go by turns.
        return left == 0xFF ? mask | 1 << watch : mask;
    }

    private void things(ServerLevel level) {
        for (int k = 0; k < HEADS; k++) {
            if (heads[k] == null || heads[k].isRemoved()) heads[k] = Prop.put(level, this, "head", home.add(neck(k)).add(Vec3.directionFromRotation(0, yaw(k)).scale(2.6)).add(0, -0.3, 0), 0, 1.9, 1.5);
            boolean there = (left >> k & 1) != 0;
            if (there && (apples[k] == null || apples[k].isRemoved())) {
                apples[k] = Prop.put(level, this, "apple", home.add(hangs(k)), 0, 1, 1.1);
                apples[k].count = k;
            }
            if (!there && apples[k] != null) {
                apples[k].discard();
                apples[k] = null;
            }
        }
    }

    private void watches(ServerLevel level) {
        if (clock % LOOKS == 0) for (int k = 0, awake = awakes(); k < HEADS; k++) if ((awake >> k & 1) != 0) mark(level, sight(k, clock / LOOKS), LOOKS);
        if (++clock % TURN == 0 && left == 0xFF) {
            heads[watch].playSound(SoundEvents.CAMEL_AMBIENT, 1.4f, 0.5f);
            watch = (watch + 3) % HEADS;
        }
        // Let go of too soon, it comes away with a snap.
        if (picking >= 0 && tickCount - pickAt > 6) {
            ServerPlayer p = picks != null && level.getPlayerByUUID(picks) instanceof ServerPlayer q ? q : null;
            int k = picking;
            picking = -1;
            if (p != null && (left >> k & 1) != 0) {
                takes(level, p, k);
                if (act() == Act.WATCHES) wakes(level, p);
            }
        }
        for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || !inside(p.position(), 4)) continue;
            if (shut(level, p)) {
                if (inside(p.position(), 0.5)) {
                    out(level, p);
                    p.sendOverlayMessage(Component.translatable("message.darktorch.ladon.shut"));
                }
                continue;
            }
            if (!inside(p.position(), 0.5)) continue;
            long now = level.getGameTime();
            long[] visit = visits.computeIfAbsent(p.getUUID(), u -> new long[] {now, now});
            if (now - visit[1] > VISIT) visit[0] = now;
            visit[1] = now;
            eyes(level, p);
            if (act() == Act.WATCHES) ears(level, p);
            if (act() != Act.WATCHES) return;
        }
    }

    private Zone sight(int head, int look) {
        double aside = (look + head) % 3 * ASIDE - ASIDE;
        return Zone.fan(home.add(neck(head)).multiply(1, 0, 1).add(0, home.y, 0), (float) (yaw(head) + aside), SEES, HALF).tall(3, 9);
    }

    /** A second in front of one that's awake, with nothing between, is enough. */
    private void eyes(ServerLevel level, ServerPlayer p) {
        boolean sees = false;
        for (int k = 0, awake = awakes(); k < HEADS && !sees; k++) {
            if ((awake >> k & 1) == 0 || !sight(k, clock / LOOKS).holds(p)) continue;
            Vec3 eye = home.add(neck(k)).add(0, 1.8, 0).add(Vec3.directionFromRotation(0, yaw(k)).scale(1.6));
            sees = level.clip(new ClipContext(eye, p.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS;
        }
        int n = Math.max(0, seen.getOrDefault(p.getUUID(), 0) + (sees ? 1 : -1));
        if (n == 5 && sees) level.playSound(null, p.blockPosition(), SoundEvents.SPIDER_AMBIENT, SoundSource.HOSTILE, 0.8f, 0.5f);
        if (n >= 20) {
            n = 0;
            // It has told one of the others, and gives you as long again to be gone.
            wakes(level, p);
        }
        seen.put(p.getUUID(), n);
    }

    /** Whether somebody made a noise a sleeping head would hear. */
    private void ears(ServerLevel level, ServerPlayer p) {
        double was = fell.getOrDefault(p.getUUID(), 0.0);
        fell.put(p.getUUID(), p.onGround() ? 0 : p.fallDistance);
        double near = Double.MAX_VALUE;
        for (int k = 0; k < HEADS; k++) near = Math.min(near, heads[k].position().distanceTo(p.position()));
        boolean wings = p.isFallFlying() || p.getAbilities().flying, noise = wings && near < 16;
        if (near < 6 && !noise) {
            noise = p.onGround() && (was > 0.9 || !p.isShiftKeyDown() && p.getKnownMovement().horizontalDistance() > 0.06) || eats(p) && p.getTicksUsingItem() == 8;
            for (ThrownEnderpearl e : level.getEntitiesOfClass(ThrownEnderpearl.class, new AABB(p.position(), p.position()).inflate(12))) noise |= e.getOwner() == p;
        }
        if (!noise || tickCount < noisy.getOrDefault(p.getUUID(), 0)) return;
        noisy.put(p.getUUID(), tickCount + 40);
        wakes(level, p);
    }

    /** One more opens its eyes, and it's somebody's doing. */
    private void wakes(ServerLevel level, ServerPlayer by) {
        int awake = awakes(), best = -1;
        for (int k = 0; k < HEADS; k++) {
            if (roused[k] > tickCount) roused[k] = tickCount + QUIET;
            if ((awake >> k & 1) == 0 && (best < 0 || heads[k].distanceToSqr(by) < heads[best].distanceToSqr(by))) best = k;
        }
        if (best >= 0) {
            roused[best] = tickCount + QUIET;
            level.playSound(null, heads[best].getX(), heads[best].getY(), heads[best].getZ(), SoundEvents.RAVAGER_AMBIENT, SoundSource.HOSTILE, 1.2f, 0.5f);
            mark(level, sight(best, clock / LOOKS), LOOKS - clock % LOOKS);
        }
        tells(level, by);
    }

    private void tells(ServerLevel level, ServerPlayer by) {
        int n = Integer.bitCount(awakes());
        if (n >= HEADS) {
            shuts(level, by);
            return;
        }
        by.sendOverlayMessage(Component.translatable("message.darktorch.ladon.awake", n, HEADS));
    }

    // ---- The apples ----

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (act() != Act.WATCHES || !what.kind().equals("apple") || !Blows.fair(by) || shut(level, by)) return false;
        if (picking >= 0 && (picking != what.count || !by.getUUID().equals(picks))) return false;
        picking = what.count;
        picks = by.getUUID();
        pickAt = tickCount;
        pickFor = held;
        if (held % 8 == 0) level.playSound(null, what.blockPosition(), SoundEvents.CAVE_VINES_STEP, SoundSource.PLAYERS, 0.4f, 0.7f);
        if (pickFor < PICKS) return false;
        picking = -1;
        takes(level, by, what.count);
        return true;
    }

    private void takes(ServerLevel level, ServerPlayer by, int k) {
        left &= ~(1 << k);
        roused[k] = 0;
        if (grows < System.currentTimeMillis()) {
            grows = System.currentTimeMillis() + REGROWS;
            remember(level, "grows", grows);
        }
        remember(level, "taken", 0xFF & ~left);
        ItemStack apple = new ItemStack(FightMobs.EVENING_APPLE.get());
        CompoundTag tag = new CompoundTag();
        long now = level.getGameTime();
        tag.putLong("garden", place());
        tag.putLong("visit", visits.computeIfAbsent(by.getUUID(), u -> new long[] {now, now})[0]);
        apple.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        if (!by.getInventory().add(apple)) by.drop(apple, false, net.minecraft.util.Prediction.SERVER_ONLY);
        level.playSound(null, by.blockPosition(), SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.PLAYERS, 1.2f, 0.6f);
        mark(level, sight(k, clock / LOOKS), LOOKS - clock % LOOKS);
        tells(level, by);
    }

    private long place() {
        return BlockPos.containing(home).asLong();
    }

    // ---- What it does about it ----

    private void shuts(ServerLevel level, ServerPlayer by) {
        if (act() == Act.CLOSES) return;
        culprit = by.getUUID();
        picking = -1;
        shut.put(culprit, System.currentTimeMillis() + REGROWS);
        remember(level, "shut/" + culprit, System.currentTimeMillis() + REGROWS);
        act(Act.CLOSES);
        sound(SoundEvents.RAVAGER_ROAR, 3, 0.4f);
        by.sendOverlayMessage(Component.translatable("message.darktorch.ladon.closes"));
    }

    private void closes(ServerLevel level) {
        ServerPlayer p = culprit != null && level.getPlayerByUUID(culprit) instanceof ServerPlayer q ? q : null;
        if (p != null && inside(p.position(), 1) && since % 4 == 0) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, AbyssBlocks.BRAMBLE_HEDGE.get().defaultBlockState()), p.getX(), p.getY() + 1, p.getZ(), 30, 1.4, 0.8, 1.4, 0);
            level.playSound(null, p.blockPosition(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.HOSTILE, 1.4f, 0.5f);
        }
        if (since < SHUTS) return;
        if (p != null) {
            dulls(p);
            if (inside(p.position(), 1)) out(level, p);
        }
        culprit = null;
        java.util.Arrays.fill(roused, 0);
        act(Act.WATCHES);
    }

    private void out(ServerLevel level, ServerPlayer p) {
        p.stopRiding();
        p.stopFallFlying();
        p.teleportTo(home.x, home.y + 0.1, home.z + WALL + 3.5);
        p.resetFallDistance();
        level.playSound(null, p.blockPosition(), SoundEvents.AZALEA_LEAVES_PLACE, SoundSource.HOSTILE, 1.4f, 0.6f);
    }

    /** What they had from here this time has no light in it any more. */
    private void dulls(ServerPlayer p) {
        long[] visit = visits.get(p.getUUID());
        if (visit == null) return;
        var all = p.getInventory();
        for (int k = 0; k < all.getContainerSize(); k++) {
            ItemStack s = all.getItem(k);
            if (!s.is(FightMobs.EVENING_APPLE.get())) continue;
            CompoundTag tag = s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            if (tag.getLongOr("garden", 0) == place() && tag.getLongOr("visit", -1) == visit[0]) all.setItem(k, new ItemStack(FightMobs.DULL_APPLE.get(), s.getCount()));
        }
        p.inventoryMenu.broadcastChanges();
    }

    private boolean shut(ServerLevel level, ServerPlayer p) {
        if (act() == Act.CLOSES && p.getUUID().equals(culprit)) return false;
        return shut.computeIfAbsent(p.getUUID(), u -> recall(level, "shut/" + u)) > System.currentTimeMillis();
    }

    /** It can't be hurt, and doesn't forgive its being tried. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        if (source.getEntity() instanceof ServerPlayer p && Blows.fair(p)) shuts(level, p);
        return false;
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        return !what.kind().equals("apple") && hurtServer(level, source, damage);
    }

    @Override
    protected void alone(ServerLevel level) {}

    // ---- On a screen ----

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) return;
        for (int k = 0; k < HEADS; k++) {
            lift[k] = Mth.approach(lift[k], awake(k) ? 1 : 0, 0.06f);
            gaze[k] += (float) ((looks(k) - gaze[k]) * 0.16);
        }
    }

    public float lift(int head) {
        return lift[head];
    }

    public float gaze(int head) {
        return gaze[head];
    }

    // ---- For the tests and the film ----

    @Override
    public void does(String what) {
        if (what.startsWith("WAKE_")) for (int k = 0; k < Integer.parseInt(what.substring(5)); k++) roused[k] = tickCount + QUIET;
        else if (what.startsWith("LEFT_")) left = Integer.parseInt(what.substring(5));
        else super.does(what);
    }

    public Prop apples(int k) {
        return apples[k];
    }

    public Prop heads(int k) {
        return heads[k];
    }

    /** Which one has the watch, and has it look so far on in its turn. */
    public int watch(int into) {
        clock = into;
        return watch;
    }

    public boolean shutTo(ServerPlayer p) {
        return shut((ServerLevel) level(), p);
    }
}
