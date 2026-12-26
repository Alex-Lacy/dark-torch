package darktorch.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.jspecify.annotations.Nullable;

/**
 * Atalanta (netzach-fights.md section 4b): a footrace. She's faster than anybody and always will be, so whoever wins has made her want
 * something more. Where she is on the course is a number, the ground she has covered, and so is everything she loses by turning aside.
 */
public class Atalanta extends Fight<Atalanta.Act> {
    public enum Act { WAITS, COUNTS, RUNS, TURNS, STEPS, SPEARS, SHAKES, GREETS }

    /** How near she is behind them, for the bar. */
    private static final EntityDataAccessor<Integer> APPLES = SynchedEntityData.defineId(Atalanta.class, EntityDataSerializers.INT), TURNING = SynchedEntityData.defineId(Atalanta.class, EntityDataSerializers.INT);
    public static final int KNOCKS = 5, APART = 8, DAWDLES = 300, STEP = 20, SPEAR = 26, GREET = 100;
    private static final double START = KNOCKS * APART, WIDE = 2.4;
    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final net.minecraft.resources.Identifier WEIGHT = DarkTorchMod.id("evening_apples");

    // ---- The course ----

    /** Its corners: across, along, and how high. */
    private static final double[][] CORNERS = {
            // The terraces.
            {-30, -24, 6}, {-2, -24, 6}, {-2, -16, 3}, {-30, -16, 3}, {-30, -8, 0}, {-2, -8, 0},
            // The lawn.
            {8, -8, 0}, {8, -24, 0}, {32, -24, 0}, {32, 0, 0}, {16, 0, 0},
            // Along the canal and back.
            {-32, 0, 0}, {-32, 8, 0}, {-8, 8, 0},
            // The hedge walk.
            {-8, 16, 0}, {-32, 16, 0}, {-32, 24, 0}, {18, 24, 0},
            // The rise.
            {32, 24, 2}, {32, 8, 4}, {18, 8, 6}, {18, 16, 7}, {26, 16, 7}};
    private static final double[] FAR = new double[CORNERS.length];
    public static final double LENGTH;

    static {
        for (int k = 1; k < CORNERS.length; k++) FAR[k] = FAR[k - 1] + Math.hypot(CORNERS[k][0] - CORNERS[k - 1][0], CORNERS[k][1] - CORNERS[k - 1][1]);
        LENGTH = FAR[CORNERS.length - 1];
    }

    /** The middle of the course after so much ground. */
    static Vec3 at(double s) {
        s = Math.clamp(s, 0, LENGTH);
        int k = 1;
        while (k < CORNERS.length - 1 && FAR[k] < s) k++;
        double t = (s - FAR[k - 1]) / (FAR[k] - FAR[k - 1]);
        double[] a = CORNERS[k - 1], b = CORNERS[k];
        return new Vec3(Mth.lerp(t, a[0], b[0]), Mth.lerp(t, a[2], b[2]), Mth.lerp(t, a[1], b[1]));
    }

    /** The ground covered by somebody at a place, looking only between two others, and how far to the side of it they are. */
    private static double[] near(Vec3 off, double from, double to) {
        double best = from, least = Double.MAX_VALUE;
        for (int k = 1; k < CORNERS.length; k++) {
            if (FAR[k] < from || FAR[k - 1] > to) continue;
            double[] a = CORNERS[k - 1], b = CORNERS[k];
            double run = FAR[k] - FAR[k - 1], x = (b[0] - a[0]) / run, z = (b[1] - a[1]) / run;
            double on = Math.clamp((off.x - a[0]) * x + (off.z - a[1]) * z, Math.max(0, from - FAR[k - 1]), Math.min(run, to - FAR[k - 1]));
            double d = Math.hypot(a[0] + x * on - off.x, a[1] + z * on - off.z);
            if (d >= least) continue;
            least = d;
            best = FAR[k - 1] + on;
        }
        return new double[] {best, least};
    }

    /** What it costs her to fetch one that lies there, in ground. */
    static double costs(double s) {
        return s < 100 ? 40 : s < 190 ? 15 : s < 270 ? 40 : 25;
    }

    private static final class Course {
        static final Arena ALL = course();
        /** The dead bramble across the hedge walk, that anybody may cut. */
        static final java.util.Set<BlockPos> CHOKED = new java.util.HashSet<>();

        static {
            ALL.blocks().forEach((p, b) -> {
                if (b.is(AbyssBlocks.BRAMBLE_HEDGE.get()) && Math.abs(near(Vec3.atBottomCenterOf(p).subtract(0.5, 0, 0.5), 270, 360)[1]) < 2.6) CHOKED.add(p);
            });
        }
    }

    private static Block of(String name) {
        return BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id(name));
    }

    private static Arena course() {
        Arena a = new Arena();
        Block moss = AbyssBlocks.DRY_MOSS.get(), soil = AbyssBlocks.WITHERED_SOIL.get(), way = AbyssBlocks.TRAVERTINE_BRICKS.get(), hedge = AbyssBlocks.BRAMBLE_HEDGE.get(), slab = of("travertine_brick_slab"), post = of("travertine_brick_wall");
        for (int x = -36; x <= 36; x++) for (int z = -28; z <= 28; z++) {
            Vec3 here = new Vec3(x, 0, z);
            // Of two lengths side by side, whichever's nearer has the ground.
            double[] n = near(here, 0, LENGTH);
            double s = n[0], high = n[1] < 4.01 ? at(s).y : 0;
            boolean track = n[1] < WIDE;
            int twice = (int) Math.round(high * 2), up = twice / 2, h = Math.floorMod(x * 734287 + z * 912271 + x * z * 31, 100);
            for (int y = -2; y < up; y++) a.set(x, y, z, y < up - 1 ? soil : track && (h < 55 || twice % 2 == 1) ? way : track || h < 14 ? soil : moss);
            for (int y = up; y <= up + 5; y++) a.set(x, y, z, Blocks.AIR);
            if (twice % 2 == 1) a.set(x, up, z, track ? slab.defaultBlockState() : moss.defaultBlockState());
            // The canal, between the two lengths beside it.
            if (z >= 3 && z <= 5 && x > -29 && x < 15) a.set(x, -1, z, Blocks.WATER).set(x, -2, z, way);
            boolean walk = s > 278 && s < 356;
            if (walk && n[1] > 2.6 && n[1] < 3.7) for (int y = 0; y < (h < 30 ? 2 : 3); y++) a.set(x, y, z, hedge);
            if (walk && track && ((int) s) % 13 == 6) for (int y = 0; y < 2; y++) a.set(x, y, z, hedge);
        }
        // White posts down both sides of it, a little way apart.
        for (double s = 0; s <= LENGTH; s += 10) {
            Vec3 p = at(s), q = at(Math.min(LENGTH, s + 0.5)).subtract(at(Math.max(0, s - 0.5))).multiply(1, 0, 1).normalize();
            for (int k = -1; k < 2; k += 2) {
                int x = (int) Math.round(p.x - q.z * 3 * k), z = (int) Math.round(p.z + q.x * 3 * k);
                if (near(new Vec3(x, 0, z), 0, LENGTH)[1] > WIDE && !(s > 278 && s < 356)) a.set(x, (int) Math.ceil(p.y), z, post).set(x, (int) Math.ceil(p.y) + 1, z, post);
            }
        }
        // Where she waits: a post with a ribbon on it, and beside it whoever didn't win.
        for (int y = 6; y < 9; y++) a.set(-33, y, -21, of("travertine_pillar"));
        for (int k = 0; k < 6; k++) a.set(-34, 6, -28 + k, post);
        return a;
    }

    @Override
    public Arena arena() {
        return Course.ALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        BlockPos off = p.subtract(BlockPos.containing(home));
        return Course.ALL.has(off) && !Course.CHOKED.contains(off);
    }

    // ---- The race ----

    private final Prop[] helmets = new Prop[6];
    private @Nullable Prop ribbon;
    private @Nullable UUID runner;
    /** The ground each has covered, and what hers was half a second ago. */
    private double theirs, hers, best;
    private final double[] lately = new double[20];
    private int knocks, turnsFor, carries, steps;
    private double lost;
    private Vec3 lies = Vec3.ZERO, off = Vec3.ZERO, was = Vec3.ZERO;
    private @Nullable UUID at;
    private boolean won;

    public Atalanta(EntityType<? extends Atalanta> type, Level level) {
        super(type, level, "atalanta", Act.class, BossEvent.BossBarColor.WHITE);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(APPLES, 0);
        builder.define(TURNING, 1);
    }

    /** How many she has picked up. */
    public int apples() {
        return entityData.get(APPLES);
    }

    /** How long this turn aside is taking her. */
    public int turning() {
        return entityData.get(TURNING);
    }

    @Override
    protected boolean barred() {
        return runner != null;
    }

    /** Not her health, for she has none to lose: how nearly she has caught them. */
    @Override
    protected float shown() {
        return (float) Math.clamp(1 - (theirs - hers) / START, 0, 1);
    }

    @Override
    protected String song() {
        return "atalanta";
    }

    @Override
    protected int music() {
        return act() == Act.RUNS || act() == Act.TURNS ? 1 : darktorch.music.MusicDirector.SILENT;
    }

    @Override
    protected double leash() {
        return 90;
    }

    private @Nullable ServerPlayer runner(ServerLevel level) {
        return runner != null && level.getPlayerByUUID(runner) instanceof ServerPlayer p ? p : null;
    }

    private Vec3 on(double s) {
        return home.add(at(s));
    }

    private void stands(Vec3 to, double turns) {
        Vec3 go = to.subtract(position()).multiply(1, 0, 1);
        if (go.lengthSqr() > 0.0004) turn(Zone.yaw(go), (float) turns);
        setPos(to);
    }

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        things(level);
        ServerPlayer p = runner(level);
        if (act() == Act.WAITS || act() == Act.SPEARS || act() == Act.SHAKES || act() == Act.GREETS) {
            switch (act()) {
                case WAITS -> waits(level);
                case SPEARS -> spears(level);
                case SHAKES -> {
                    if (since >= 50) ends(level);
                }
                default -> greets(level, p);
            }
            return;
        }
        if (p == null || !p.isAlive() || p.isSpectator()) {
            ends(level);
            return;
        }
        runs(level, p);
    }

    private void things(ServerLevel level) {
        for (int k = 0; k < helmets.length; k++) if (helmets[k] == null || helmets[k].isRemoved()) helmets[k] = Prop.put(level, this, "helmet", home.add(-34, 7, -28 + k), 90, 0.6, 0.6).state(k);
        if (ribbon == null || ribbon.isRemoved()) ribbon = Prop.put(level, this, "ribbon", home.add(-33, 7, -21), 0, 1.3, 1.3);
        ribbon.state(runner == null ? 0 : 1);
    }

    private void waits(ServerLevel level) {
        stands(home.add(-31.4, 6, -21.4), 360);
        ServerPlayer near = null;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.distanceTo(this) < 16 && (near == null || p.distanceToSqr(this) < near.distanceToSqr(this))) near = p;
        if (near != null) face(near.position(), 9);
        else turn(0, 4);
    }

    private static int has(Player p) {
        return p.getInventory().countItem(FightMobs.EVENING_APPLE.get());
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (what != ribbon || act() != Act.WAITS || !Blows.fair(by)) return false;
        if (recall(level, "away/" + by.getUUID()) > System.currentTimeMillis()) {
            by.sendOverlayMessage(Component.translatable("message.darktorch.atalanta.later"));
            return true;
        }
        if (Lame.is(by)) {
            by.sendOverlayMessage(Component.translatable("message.darktorch.atalanta.lame"));
            return true;
        }
        if (has(by) == 0) {
            by.sendOverlayMessage(Component.translatable("message.darktorch.atalanta.hands"));
            return true;
        }
        runner = by.getUUID();
        join(by);
        theirs = hers = best = 0;
        knocks = carries = 0;
        entityData.set(APPLES, 0);
        form(0);
        java.util.Arrays.fill(lately, 0);
        was = by.position();
        won = false;
        by.sendOverlayMessage(Component.translatable("message.darktorch.atalanta.ribbon"));
        level.playSound(null, by.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.2f, 1.2f);
        act(Act.COUNTS);
        return true;
    }

    private void runs(ServerLevel level, ServerPlayer p) {
        if (follows(level, p)) return;
        others(level, p);
        if (theirs >= LENGTH - 1.5) {
            won = true;
            act(Act.GREETS);
            return;
        }
        double pace = Math.max(number("least", 7) / 20, best * number("faster", 1.25)) * (1 - 0.04 * carries);
        switch (act()) {
            case COUNTS -> {
                stands(on(0), 20);
                face(on(6), 20);
                if (theirs >= (knocks + 1) * APART && knocks < KNOCKS) {
                    knocks++;
                    level.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.HOSTILE, 1.6f, 0.6f + 0.05f * knocks);
                    sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 3, 0.6f + 0.05f * knocks);
                    p.sendOverlayMessage(Component.translatable("message.darktorch.atalanta.knock", knocks, KNOCKS));
                    form(knocks);
                    act(Act.COUNTS);
                }
                if (knocks < KNOCKS && since < DAWDLES) return;
                hers = 0;
                off = Vec3.ZERO;
                act(Act.RUNS);
            }
            case RUNS -> {
                hers = Math.min(hers + pace, theirs - 0.6);
                treads(level, p, pace);
                off = off.scale(0.8);
                stands(on(hers).add(off), 24);
                if (tempts(level, p, pace)) return;
                if (theirs - hers <= 2.2) act(Act.STEPS);
            }
            case TURNS -> turns(level, p, pace);
            case STEPS -> {
                // Her feet fall in with yours, and for that long an apple at your heel still stops her.
                hers = Math.max(hers, theirs - 1.8);
                stands(on(hers), 30);
                if (since % 5 == 0) level.playSound(null, p.blockPosition(), SoundEvents.GRASS_STEP, SoundSource.HOSTILE, 2, 1.1f);
                if (tempts(level, p, pace)) return;
                if (since < STEP) return;
                at = runner;
                p.sendOverlayMessage(Component.translatable("message.darktorch.atalanta.caught"));
                level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_WEAK, SoundSource.HOSTILE, 1.4f, 0.7f);
                act(Act.SPEARS);
            }
            default -> {}
        }
    }

    private void treads(ServerLevel level, ServerPlayer p, double pace) {
        if (++steps % Math.max(3, (int) (2.4 / pace)) != 0) return;
        double gap = theirs - hers;
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.GRASS_STEP, SoundSource.HOSTILE, (float) Math.clamp(3 - gap / 16, 0.7, 3), 1.2f);
    }

    /** Where they are on it now, how fast, and whether they've broken its rules. Returns whether it's over. */
    private boolean follows(ServerLevel level, ServerPlayer p) {
        double[] now = near(p.position().subtract(home), theirs - 8, theirs + 6);
        boolean jumped = p.position().distanceTo(was) > 5;
        was = p.position();
        if (now[1] > WIDE + 6 || jumped || p.isFallFlying() || p.getAbilities().flying || p.isPassenger()) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.atalanta.void"));
            sound(SoundEvents.VILLAGER_NO, 1, 0.7f);
            act(Act.SHAKES);
            return true;
        }
        theirs = now[0];
        int n = has(p);
        lately[tickCount % 20] = theirs;
        // Their best second so far, as it would have been with empty hands.
        double then = lately[(tickCount + 1) % 20];
        if (since > 20 || act() != Act.COUNTS) best = Math.max(best, Math.min(1.6, (theirs - then) / 19 / (1 - 0.04 * Math.min(n, 10))));
        weighs(p, n);
        return false;
    }

    private static void weighs(ServerPlayer p, int n) {
        var speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        speed.removeModifier(WEIGHT);
        if (n > 0) speed.addTransientModifier(new AttributeModifier(WEIGHT, -0.04 * Math.min(n, 10), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    // ---- Apples ----

    /** Whether there's one near enough for her to want, and if so she's off after it. */
    private boolean tempts(ServerLevel level, ServerPlayer p, double pace) {
        ItemEntity best = null;
        for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(14, 9, 14), i -> i.isAlive() && i.getOwner() == p)) {
            boolean gold = i.getItem().is(Items.GOLDEN_APPLE) || i.getItem().is(Items.ENCHANTED_GOLDEN_APPLE);
            if (gold && i.getAge() > 6 && !i.getPersistentData().getBooleanOr("darktorch_glanced", false)) {
                // Only gold. She looks at it once.
                i.getPersistentData().putBoolean("darktorch_glanced", true);
                hers = Math.max(0, hers - 1);
                level.sendParticles(ParticleTypes.SMOKE, getX(), getEyeY() + 0.5, getZ(), 4, 0.2, 0.1, 0.2, 0);
            }
            if (!i.getItem().is(FightMobs.EVENING_APPLE.get())) continue;
            // Straight at her, and it's out of the air before it has cost her anything much.
            boolean flies = i.getAge() < 40 && !i.onGround() && !i.isInWater();
            if (flies && i.distanceTo(this) < 2.2) {
                picks(level, i);
                hers = Math.max(0, hers - number("caught", 4));
                return false;
            }
            boolean rests = i.getAge() > 10 && (i.onGround() || i.isInWater());
            double s = near(i.position().subtract(home), hers - 3, hers + 14)[0];
            if (act() == Act.STEPS ? i.distanceTo(this) < 4 : rests && s >= hers - 2 && s <= hers + 12 && i.position().subtract(position()).horizontalDistance() < 12) {
                if (best == null || i.distanceToSqr(this) < best.distanceToSqr(this)) best = i;
            }
        }
        if (best == null) return false;
        lies = best.position();
        // Down a terrace or along the canal, it's still going when she gets there.
        lost = costs(hers);
        turnsFor = Math.max(16, (int) Math.round(lost / pace));
        entityData.set(TURNING, turnsFor);
        sound(SoundEvents.SAND_BREAK, 2, 0.6f);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, AbyssBlocks.WITHERED_SOIL.get().defaultBlockState()), getX(), getY() + 0.1, getZ(), 24, 0.5, 0.1, 0.5, 0.1);
        for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, best.getBoundingBox().inflate(3), i -> i.isAlive() && i.getOwner() == p && i.getItem().is(FightMobs.EVENING_APPLE.get()))) picks(level, i);
        act(Act.TURNS);
        return true;
    }

    private void picks(ServerLevel level, ItemEntity i) {
        carries += i.getItem().getCount();
        entityData.set(APPLES, carries);
        level.playSound(null, i.blockPosition(), SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.HOSTILE, 1.4f, 0.8f);
        i.discard();
    }

    /** Off to where it was, once round in her hand, and back to the line. */
    private void turns(ServerLevel level, ServerPlayer p, double pace) {
        Vec3 line = on(hers), there = home.add(near(lies.subtract(home), hers - 4, hers + 14)[1] > 7 ? lies.subtract(home).scale(0.5).add(line.subtract(home).scale(0.5)) : lies.subtract(home));
        double t = since / (double) turnsFor, go = t < 0.35 ? t / 0.35 : t < 0.65 ? 1 : (1 - t) / 0.35;
        Vec3 now = line.lerp(new Vec3(there.x, Math.max(lies.y, home.y - 0.5), there.z), Math.clamp(go, 0, 1));
        if (go < 1) stands(now, 40);
        if (since < turnsFor) return;
        off = Vec3.ZERO;
        act(Act.RUNS);
    }

    // ---- How it ends ----

    private void spears(ServerLevel level) {
        ServerPlayer p = at != null && level.getPlayerByUUID(at) instanceof ServerPlayer q ? q : null;
        if (p != null) face(p.position(), 40);
        if (since == 2) sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.4f, 0.5f);
        if (since == SPEAR && p != null && Blows.fair(p) && p.distanceTo(this) < 60) {
            Vec3 from = getEyePosition(), to = p.getBoundingBox().getCenter();
            for (int k = 0; k < 20; k++) {
                Vec3 q = from.lerp(to, k / 20.0);
                level.sendParticles(ParticleTypes.CRIT, q.x, q.y, q.z, 2, 0.05, 0.05, 0.05, 0);
            }
            level.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_HIT, SoundSource.HOSTILE, 2, 0.6f);
            hit(level, p, number("spear", 2), false);
            // The leg it went through is hers.
            if (p.isAlive()) Lame.lames(p);
        }
        if (since < SPEAR + 20) return;
        // Whoever she caught can try again tomorrow.
        if (runner != null && runner.equals(at)) remember(level, "away/" + runner, System.currentTimeMillis() + DAY);
        at = null;
        ends(level);
    }

    private void greets(ServerLevel level, @Nullable ServerPlayer p) {
        // The rest of the way at a walk.
        hers = Math.min(LENGTH, hers + Math.max(0.2, (LENGTH - hers) / 30));
        stands(on(hers), 12);
        if (p == null || !p.isAlive()) {
            ends(level);
            return;
        }
        if (since == 1) p.sendOverlayMessage(Component.translatable("message.darktorch.atalanta.won"));
        if (since == 60) {
            weighs(p, 0);
            int n = 0;
            var all = p.getInventory();
            for (int k = 0; k < all.getContainerSize(); k++) if (all.getItem(k).is(FightMobs.EVENING_APPLE.get())) {
                n += all.getItem(k).getCount();
                all.setItem(k, ItemStack.EMPTY);
            }
            p.inventoryMenu.broadcastChanges();
            // One for each that came home, and one for having got there at all.
            spills(level, "netzach_find", on(LENGTH).add(0, 0.6, 0), n + 1);
            net.minecraft.world.entity.ExperienceOrb.award(level, on(LENGTH), ticks("experience", 300));
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1, p.getZ(), 30, 1, 1, 1, 0);
            sound(SoundEvents.PLAYER_LEVELUP, 1.4f, 0.7f);
            remember(level, "away/" + p.getUUID(), System.currentTimeMillis() + 3 * DAY);
        }
        if (since >= GREET) ends(level);
    }

    private void ends(ServerLevel level) {
        ServerPlayer p = runner(level);
        if (p != null) {
            weighs(p, 0);
            leave(p);
        }
        runner = null;
        act(Act.WAITS);
    }

    @Override
    protected void alone(ServerLevel level) {
        ends(level);
    }

    /** Nobody else on it while there's a race. */
    private void others(ServerLevel level, ServerPlayer p) {
        if (tickCount % 2 == 0) for (ServerPlayer q : level.players()) if (q != p && Blows.fair(q) && Math.min(q.distanceTo(p), q.distanceTo(this)) < 20) {
            Vec3 there = q.position().subtract(home);
            double[] n = near(there, theirs - 20, theirs + 20);
            Vec3 out = there.subtract(at(n[0])).multiply(1, 0, 1);
            if (n[1] < 3.4 && Math.abs(there.y - at(n[0]).y) < 3) Blows.push(q, out.lengthSqr() < 0.01 ? new Vec3(0.3, 0, 1) : out, 0.5, 0.15);
        }
    }

    /** She can't be hurt. Trying it gets one look, and then the spear. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        if (!(source.getEntity() instanceof ServerPlayer p) || !Blows.fair(p) || act() == Act.SPEARS || act() == Act.GREETS) return false;
        if (runner != null && !p.getUUID().equals(runner)) return false;
        if (!p.getUUID().equals(warned) || tickCount - warnedAt > 1200) {
            warned = p.getUUID();
            warnedAt = tickCount;
            face(p.position(), 360);
            p.sendOverlayMessage(Component.translatable("message.darktorch.atalanta.look"));
            return false;
        }
        if (tickCount - warnedAt < 10) return false;
        at = p.getUUID();
        act(Act.SPEARS);
        return false;
    }

    private @Nullable UUID warned;
    private int warnedAt;

    static void register(IEventBus bus) {
        // Nobody spoils it for the runner.
        bus.addListener((LivingIncomingDamageEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p && e.getSource().getEntity() instanceof Player q && q != p) for (Fight<?> f : new ArrayList<>(Arena.ABOUT)) if (f instanceof Atalanta a && !a.isRemoved() && p.getUUID().equals(a.runner)) e.setCanceled(true);
        });
        // Gone in the middle of it, and the apples with them.
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) for (Fight<?> f : new ArrayList<>(Arena.ABOUT)) if (f instanceof Atalanta a && !a.isRemoved() && p.getUUID().equals(a.runner) && !a.won) {
                for (int k = 0; k < p.getInventory().getContainerSize(); k++) if (p.getInventory().getItem(k).is(FightMobs.EVENING_APPLE.get())) p.getInventory().setItem(k, ItemStack.EMPTY);
                weighs(p, 0);
            }
        });
    }

    // ---- For the tests and the film ----

    @Override
    public void does(String what) {
        if (what.startsWith("AT_")) {
            String[] n = what.split("_");
            hers = Double.parseDouble(n[1]);
            theirs = hers + Double.parseDouble(n[2]);
            // With nobody racing her yet, whoever's nearest is.
            if (runner == null && foe((ServerLevel) level()) instanceof ServerPlayer p) {
                runner = p.getUUID();
                was = p.position();
            }
            if (n.length > 3) {
                lies = on(hers + 5);
                turnsFor = Integer.parseInt(n[3]);
                entityData.set(TURNING, turnsFor);
                act(Act.TURNS);
            } else act(Act.RUNS);
        } else super.does(what);
    }

    public @Nullable Prop ribbon() {
        return ribbon;
    }

    public Vec3 course(double s) {
        return on(s);
    }

    public double hers() {
        return hers;
    }

    public double theirs() {
        return theirs;
    }

    public List<Integer> choked() {
        return List.of(Course.CHOKED.size());
    }
}
