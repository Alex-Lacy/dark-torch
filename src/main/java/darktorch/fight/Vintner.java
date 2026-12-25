package darktorch.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Netzach;
import darktorch.abyss.Vintage;
import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Lord of the Vintage (netzach-fights.md section 1): a tenant in somebody else's press, keeping a feast. The more there is in his cup the
 * less a blow does to him. After each toast he owes every guest one pledge, and a cup of wine raised to him stops his hook where it is. What
 * that costs is only what you can see.
 */
public class Vintner extends Fight<Vintner.Act> {
    public enum Act { FEASTS, PRESIDES, POURS, DANCES, WAKES, LOW, HIGH, CALLS, NODS, CHANGES, WALKS, STAMPS, ROWS, DIPS, BEAMS, DOWN, LIES, GETS_UP, BURNS }

    public static final int POUR = 20, RING = 40, WAKE = 24, LOW = 18, HIGH = 22, CHANGE = 80, STAMP = 24, ROW = 24, EACH = 16, DIP = 30, BEAM = 50, OPEN = 120;
    static final int DAIS = 3;

    private static final EntityDataAccessor<Integer> CUP = SynchedEntityData.defineId(Vintner.class, EntityDataSerializers.INT);

    private final List<Reveller> guests = new ArrayList<>();
    private final List<Prop> cups = new ArrayList<>(), pools = new ArrayList<>(), flames = new ArrayList<>();
    private @Nullable Prop beam, rope, flying;
    private final Set<UUID> pledged = new HashSet<>();
    private final Map<UUID, ArrayDeque<Integer>> blows = new HashMap<>();
    private int rest, toast, carried, danced, dipped, beamed, stopped, jugs, calls;
    private boolean cut, unlawful;
    private @Nullable Act lastToast;
    private Vec3 aim = Vec3.ZERO, way = Vec3.ZERO;

    public Vintner(EntityType<? extends Vintner> type, Level level) {
        super(type, level, "lord_of_the_vintage", Act.class, BossEvent.BossBarColor.PURPLE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CUP, 4);
    }

    static void register(IEventBus bus) {
        // Water takes one cup off; milk already takes everything.
        bus.addListener((LivingEntityUseItemEvent.Finish e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel level)) return;
            boolean water = e.getItem().is(Items.POTION) && e.getItem().getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY).is(net.minecraft.world.item.alchemy.Potions.WATER);
            if (!water && !e.getItem().is(Items.MILK_BUCKET)) return;
            if (water) drunk(p, -1);
            for (Vintner v : level.getEntitiesOfClass(Vintner.class, p.getBoundingBox().inflate(40), v -> v.joined(p))) v.affronted(p);
        });
    }

    @Override
    protected String song() {
        return "lord_of_the_vintage";
    }

    @Override
    protected int music() {
        return switch (act()) {
            case FEASTS -> 1;
            case CHANGES, LIES, BURNS -> MusicDirector.SILENT;
            default -> 2 + form();
        };
    }

    public int cup() {
        return entityData.get(CUP);
    }

    private void cup(int to) {
        entityData.set(CUP, Math.clamp(to, 0, 4));
    }

    int guests() {
        return guests.size();
    }

    boolean is(Act what) {
        return act() == what;
    }

    @Override
    protected int colour() {
        return 0xC04878;
    }

    // ---- The hall ----

    private static final class Hall {
        static final Arena ALL = hall();
    }

    private static Block of(String id) {
        return BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id(id));
    }

    private static Arena hall() {
        Arena a = new Arena();
        Block brick = of("travertine_bricks"), smooth = of("polished_travertine"), wood = of("laurelwood_planks"), log = of("laurelwood_log"), cut = of("chiseled_travertine"), leaf = of("bramble_hedge");
        // Trodden darkest where it's trodden most.
        Block[] stain = {Blocks.DYED_TERRACOTTA.brown(), Blocks.DYED_TERRACOTTA.purple(), Blocks.DYED_TERRACOTTA.magenta(), smooth};
        for (int x = -15; x <= 15; x++) for (int z = -15; z <= 15; z++) {
            int far = Math.max(Math.abs(x), Math.abs(z)), h = Math.floorMod(x * 734287 + z * 912271 + x * z * 31, 100);
            double r = Math.hypot(x, z - 3);
            a.set(x, -2, z, brick).set(x, -1, z, far == 15 ? brick : r < 9.6 ? r > 8.7 ? cut : stain[Math.clamp((int) (r / 2.6 + h / 90.0 - 0.4), 0, 3)] : h < 60 ? smooth : brick);
            for (int y = 0; y < 8; y++) a.set(x, y, z, Blocks.AIR);
            // The dais, and three steps up to it as wide as the high table.
            if (z <= -8 && Math.abs(x) <= 9 && z > -15) for (int y = 0; y < DAIS; y++) a.set(x, y, z, y == DAIS - 1 ? smooth : brick);
            boolean post = far == 15 && Math.floorMod(x, 5) == 0 && Math.floorMod(z, 5) == 0;
            if (post) for (int y = 0; y < 8; y++) a.set(x, y, z, y == 0 || y == 7 ? cut : of("travertine_pillar"));
            else if (z == -15) for (int y = 0; y < 5; y++) a.set(x, y, z, y == 4 ? cut : brick);
            else if (far == 15 && Math.abs(z) > 2 && Math.abs(x) > 2) a.set(x, 0, z, of("travertine_brick_wall"));
            // What used to be a vine.
            a.set(x, 8, z, far == 15 || Math.floorMod(x, 5) == 0 ? log.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, far == 15 && Math.abs(z) == 15 ? Direction.Axis.X : Direction.Axis.Z) : Math.floorMod(z, 3) == 0 ? of("laurelwood_fence").defaultBlockState() : h < 34 ? leaf.defaultBlockState() : Blocks.AIR.defaultBlockState());
            for (int y = 9; y < 13; y++) a.set(x, y, z, Blocks.AIR);
        }
        for (int x = -4; x <= 4; x++) for (int t = 0; t < DAIS; t++) {
            a.set(x, t, -5 - t, of("travertine_brick_stairs").defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
            for (int y = 0; y < t; y++) a.set(x, y, -5 - t, brick);
        }
        // The high table, and the owner's chair, dusted, with nobody in it.
        for (int x = -5; x <= 5; x++) a.set(x, DAIS, -11, x % 5 == 0 ? wood.defaultBlockState() : of("laurelwood_slab").defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP));
        a.box(-1, DAIS, -14, 1, DAIS + 5, -14, wood).set(0, DAIS, -13, of("laurelwood_stairs").defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH)).set(-1, DAIS, -13, wood).set(1, DAIS, -13, wood).set(-1, DAIS + 6, -14, Blocks.GOLD_BLOCK).set(1, DAIS + 6, -14, Blocks.GOLD_BLOCK).set(0, DAIS + 4, -14, Blocks.GOLD_BLOCK);
        // Two long tables down the sides.
        for (int side = -1; side <= 1; side += 2) for (int z = -3; z <= 10; z++) {
            a.set(side * 12, 0, z, z % 4 == 0 ? wood.defaultBlockState() : of("laurelwood_slab").defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP));
            if (z % 4 == 2) a.set(side * 12, 1, z, Blocks.DYED_CANDLE.green().defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, 3).setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
        }
        for (int x = -8; x <= 8; x += 16) a.set(x, DAIS, -10, Blocks.DYED_CANDLE.green().defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, 4).setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
        return a;
    }

    @Override
    public Arena arena() {
        return Hall.ALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        Vec3 off = Vec3.atBottomCenterOf(p).subtract(home);
        return Math.abs(off.x) < 17 && Math.abs(off.z) < 17 && off.y > -4 && off.y < 13;
    }

    private Vec3 place(double x, double y, double z) {
        return home.add(x, y, z);
    }

    private Vec3 seat() {
        return place(2.6, DAIS, -12.6);
    }

    /** The floor under somebody in the hall: the dais, or the rest of it. */
    private double floorAt(Vec3 at) {
        Vec3 off = at.subtract(home);
        return home.y + (off.z < -7.4 && Math.abs(off.x) < 9.6 ? DAIS : off.z < -4.4 && Math.abs(off.x) < 4.6 ? Math.clamp(Math.ceil(-4.5 - off.z), 0, DAIS) : 0);
    }

    // ---- Wine ----

    /** So many more cups in somebody, or fewer. Each is forty seconds, and six is the most. */
    static void drunk(ServerPlayer p, int cups) {
        var had = p.getEffect(Netzach.DRUNK);
        int to = Math.min(4800, (had == null ? 0 : had.getDuration()) + cups * 800);
        p.removeEffect(Netzach.DRUNK);
        if (to > 0) p.addEffect(new MobEffectInstance(Netzach.DRUNK, to, 0, false, false, true));
    }

    private Prop pool(ServerLevel level, Vec3 at, double wide) {
        Prop p = Prop.put(level, this, "pool", new Vec3(at.x, floorAt(at) + 0.02, at.z), random.nextInt(360), wide, 0.3);
        p.until = tickCount + ticks("pool", 160) * (form() == 0 ? 1 : 3);
        pools.add(p);
        if (pools.size() > 8) pools.removeFirst().discard();
        return p;
    }

    /** He's owed a cup and won't be told: one hook, at once, that no cup stops. */
    private void affronted(ServerPlayer p) {
        if (act() != Act.PRESIDES && act() != Act.WALKS && act() != Act.DIPS || p.distanceTo(this) > 16) return;
        unlawful = true;
        lastStruckBy = p.getUUID();
        face(p.position(), 360);
        sound(SoundEvents.EVOKER_PREPARE_ATTACK, 2, 0.6f);
        act(Act.LOW);
    }

    /** A cup raised to him by somebody he's about to strike. */
    private boolean pledge(ServerLevel level, @Nullable ServerPlayer p) {
        if (unlawful || p == null || !pledged.contains(p.getUUID()) || !p.isUsingItem() || !p.getUseItem().is(AbyssBlocks.WINE.get())) return false;
        pledged.remove(p.getUUID());
        // Not more than one toast in three can be answered so.
        stopped = 2;
        p.getUseItem().shrink(1);
        p.stopUsingItem();
        p.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
        drunk(p, 1);
        FightNet.mark(level, Zone.disc(p.position(), 0.1), 1, 0);
        sound(SoundEvents.NOTE_BLOCK_BELL.value(), 2, 0.8f);
        act(Act.NODS);
        return true;
    }

    // ---- What it takes ----

    boolean fights(ServerPlayer p) {
        return Blows.fair(p);
    }

    @Override
    protected double counts(DamageSource source) {
        return switch (act()) {
            case CHANGES, LIES, GETS_UP, BURNS -> 0;
            default -> 1 - 0.2 * cup();
        };
    }

    @Override
    protected float floor() {
        return form() == 0 ? 0.5f : act() == Act.BURNS ? 0 : 0.002f;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (act() == Act.FEASTS && source.getEntity() instanceof ServerPlayer p && Blows.fair(p)) {
            join(p);
            begins(level);
            return false;
        }
        boolean took = super.hurtServer(level, source, amount);
        // It rings on the cup, higher as it empties.
        if (took && cup() > 0) sound(SoundEvents.NOTE_BLOCK_IRON_XYLOPHONE.value(), 1.5f, 1.4f - 0.2f * cup());
        return took;
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (what != rope || beam == null || cut || !(source.getEntity() instanceof ServerPlayer p) || act() == Act.FEASTS) return false;
        join(p);
        cut = true;
        drops(level);
        return true;
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (!Blows.fair(by)) return true;
        switch (what.kind()) {
            case "cup" -> {
                if (act() == Act.FEASTS && by.isShiftKeyDown()) {
                    // Turned upside down on his own table.
                    join(by);
                    level.playSound(null, what.blockPosition(), SoundEvents.DECORATED_POT_INSERT_FAIL, SoundSource.PLAYERS, 2, 0.7f);
                    what.state(1);
                    begins(level);
                    return true;
                }
                if (what.state() != 0) return true;
                what.state(2);
                what.until = tickCount + ticks("filled", 900);
                ItemStack wine = new ItemStack(AbyssBlocks.WINE.get());
                if (!by.getInventory().add(wine)) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, by.getX(), by.getY(), by.getZ(), wine));
                level.playSound(null, what.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1, 1);
                return true;
            }
            case "pool" -> {
                if (form() == 0) return true;
                if (by.getMainHandItem().is(Items.BUCKET)) {
                    drains(what);
                    level.playSound(null, by.blockPosition(), SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 1, 0.8f);
                    affronted(by);
                    return true;
                }
                if (held % 8 == 0) level.playSound(null, by.blockPosition(), SoundEvents.GENERIC_DRINK.value(), SoundSource.PLAYERS, 1, 0.9f);
                if (held < ticks("drinks", 32)) return false;
                drains(what);
                drunk(by, 1);
                return true;
            }
            case "flame" -> {
                if (!Reveller.flame(by.getMainHandItem()) || what.state() == 2) return true;
                what.state(1);
                what.until = tickCount;
                if (what.count == 0 || held < 8) what.count = Math.max(0, what.count);
                what.count += 4;
                level.sendParticles(ParticleTypes.FLAME, what.getX(), what.getY() + 0.3, what.getZ(), 5, 0.3, 0.2, 0.3, 0.02);
                if (what.count % 20 == 0) level.playSound(null, what.blockPosition(), SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 1, 1);
                if (what.count < 60) return false;
                what.state(2);
                level.playSound(null, what.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.5f, 0.7f);
                return true;
            }
            default -> {
                return true;
            }
        }
    }

    private void drains(Prop pool) {
        pools.remove(pool);
        pool.discard();
    }

    // ---- The guests ----

    /** At most two of them strike one guest in any two seconds. */
    boolean mayStrike(ServerPlayer p) {
        if (act() == Act.FEASTS || act() == Act.CHANGES || act() == Act.LIES) return false;
        ArrayDeque<Integer> q = blows.computeIfAbsent(p.getUUID(), u -> new ArrayDeque<>());
        while (!q.isEmpty() && tickCount - q.peek() > 40) q.poll();
        if (q.size() >= 2) return false;
        q.add(tickCount);
        return true;
    }

    void fell(Reveller r) {
        // One gone from the ring, and it's no ring.
        if (act() == Act.DANCES && since < RING + 60 && r.goes != Vec3.ZERO) {
            for (Reveller g : guests) if (g.act() == Reveller.Act.RINGS) g.act(Reveller.Act.HUNTS);
            rests();
        }
    }

    void burned(Reveller r) {
        guests.remove(r);
    }

    /** Where one with a jug should take it. */
    Vec3 wants(Reveller r) {
        if (act() != Act.LIES) return position();
        for (Prop f : flames) if (f.state() == 1) return f.position();
        return position();
    }

    void poured(ServerLevel level, Reveller r) {
        level.sendParticles(new DustParticleOptions(0x7A1F45, 1.4f), r.getX(), r.getY(1.2), r.getZ(), 20, 0.4, 0.3, 0.4, 0);
        level.playSound(null, r.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.HOSTILE, 2, 0.6f);
        if (act() == Act.LIES) {
            jugs++;
            for (Prop f : flames) if (f.state() == 1) {
                f.state(0);
                f.count = 0;
            }
        } else if (act() != Act.FEASTS) cup(cup() + 1);
    }

    private void guests(ServerLevel level, int want) {
        while (guests.size() < want) {
            int k = guests.size();
            Reveller r = FightMobs.REVELLER.get().create(level, EntitySpawnReason.TRIGGERED);
            if (r == null) return;
            double a = k * Math.PI * 2 / want;
            r.snapTo(home.x + Math.cos(a) * 6.5, home.y, home.z + 3 + Math.sin(a) * 6.5, 0, 0);
            r.home(home, 0);
            r.of(this, k);
            if (act() != Act.FEASTS) r.act(Reveller.Act.HUNTS);
            level.addFreshEntity(r);
            guests.add(r);
        }
    }

    private List<Reveller> up() {
        return guests.stream().filter(r -> !r.down() && r.act() != Reveller.Act.RISES).toList();
    }

    private void sends(int how) {
        for (Reveller r : up()) {
            if (how <= 0) return;
            if (r.act() == Reveller.Act.CARRIES) continue;
            // Up out of the cellar, on one side or the other.
            r.teleportTo(home.x + (how % 2 == 0 ? 13.5 : -13.5), home.y, home.z - 2);
            r.act(Reveller.Act.CARRIES);
            how--;
        }
    }

    // ---- Each tick ----

    @Override
    public void begins(ServerLevel level) {
        if (act() != Act.FEASTS) return;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.position().subtract(home).horizontalDistance() < 22 && Math.abs(p.getY() - home.y) < 12) join(p);
        cup(4);
        toast = 60;
        carried = danced = 0;
        jugs = 0;
        cut = false;
        for (Reveller r : guests) r.act(Reveller.Act.HUNTS);
        sound(SoundEvents.RAID_HORN.value(), 3, 0.8f);
        act(Act.PRESIDES);
    }

    @Override
    protected void fight(ServerLevel level) {
        guests.removeIf(Entity::isRemoved);
        pools.removeIf(p -> {
            if (!p.isRemoved() && tickCount < p.until) return false;
            p.discard();
            return true;
        });
        things(level);
        rest--;
        toast--;
        dipped--;
        beamed--;
        calls--;
        boolean fighting = act() != Act.FEASTS && act() != Act.LIES && act() != Act.BURNS && act() != Act.CHANGES && act() != Act.GETS_UP;
        if (fighting && left() <= floor() + 0.002) {
            act(form() == 0 ? Act.CHANGES : Act.LIES);
            return;
        }
        if (fighting && form() == 0) feast(level);
        ServerPlayer p = foe(level);
        switch (act()) {
            case FEASTS -> {
                guests(level, ticks("guests", 12));
                if (position().distanceTo(seat()) > 0.3) snapTo(seat().x, seat().y, seat().z, 0, 0);
                turn(0);
                stand();
            }
            case PRESIDES -> presides(level, p);
            case POURS -> {
                stand();
                ServerPlayer far = fighters(level).stream().max(Comparator.comparingDouble(q -> q.distanceTo(this))).orElse(null);
                if (since == 1) toasts(level);
                if (far != null && since < POUR) face(far.position(), 12);
                if (since == POUR && far != null) {
                    aim = far.position();
                    flying = Prop.put(level, this, "wine", getEyePosition().add(way()), 0, 0.6, 0.6);
                    flying.fly(aim.add(0, 0.2, 0), 14, 3);
                    mark(level, Zone.disc(aim, 1.6), 14);
                }
                if (since >= 44) rests();
            }
            case DANCES -> dances(level, p);
            case WAKES -> {
                stand();
                if (since == 1) toasts(level);
                if (since < WAKE) for (int k = 0; k < 4; k++) level.sendParticles(new DustParticleOptions(0x7A1F45, 1.5f), getX() + way().x * since * 0.6, floorAt(position()) + 0.1, getZ() + way().z * since * 0.6, 3, 1.5, 0, 1.5, 0);
                if (since == WAKE) for (Reveller r : List.copyOf(guests)) r.rises();
                if (since >= WAKE + 14) rests();
            }
            case LOW -> hooks(level, p, true);
            case HIGH -> hooks(level, p, false);
            case CALLS -> {
                // His back's to everybody, with his cup held out behind him.
                stand();
                turn(180, 12);
                if (since == 1) sound(SoundEvents.PILLAGER_CELEBRATE, 2, 0.6f);
                if (since % 60 == 10) sends(2);
                if (cup() < 3 && since < ticks("calls", 300)) return;
                calls = 400;
                rests();
            }
            case NODS -> {
                stand();
                if (p != null) face(p.position(), 10);
                if (since >= ticks("nods", 34)) rests();
            }
            case CHANGES -> changes(level);
            case WALKS -> walks(level, p);
            case STAMPS -> stamps(level, p);
            case ROWS -> rows(level);
            case DIPS -> dips(level);
            case BEAMS -> beams(level);
            case DOWN -> {
                stand();
                if (since >= OPEN) rests();
            }
            case LIES -> lies(level);
            case GETS_UP -> {
                stand();
                if (since >= 40) rests();
            }
            case BURNS -> {
                stand();
                if (since % 3 == 0) level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.5, getZ(), 12, 1.4, 0.4, 1.4, 0.03);
                if (since == 20) for (Reveller r : guests) {
                    level.sendParticles(ParticleTypes.POOF, r.getX(), r.getY(0.5), r.getZ(), 10, 0.3, 0.6, 0.3, 0.02);
                    r.discard();
                }
                if (since >= 50) {
                    Vintage.over(level, position());
                    kill(level);
                }
            }
        }
    }

    private void rests() {
        rest = ticks(form() == 0 ? "rest" : "rest_treader", form() == 0 ? 24 : 16);
        unlawful = false;
        act(form() == 0 ? Act.PRESIDES : Act.WALKS);
    }

    /** Everybody's owed one, and he has had one. */
    private void toasts(ServerLevel level) {
        cup(cup() - 1);
        toast = ticks("toast", 180);
        sound(SoundEvents.PILLAGER_CELEBRATE, 3, 0.7f);
        sound(SoundEvents.GENERIC_DRINK.value(), 3, 0.5f);
        lastToast = act();
        if (stopped > 0) {
            stopped--;
            return;
        }
        for (ServerPlayer p : fighters(level)) pledged.add(p.getUUID());
    }

    /** What goes on at the feast whatever he does: jugs come up, and the dance goes over the floor. */
    private void feast(ServerLevel level) {
        int want = ticks("guests", 12) + 4 * (fighters(level).size() - 1);
        if (tickCount % 40 == 0 && guests.size() < want && since == 0) guests(level, want);
        if (act() != Act.CALLS && ++carried >= ticks("jug", 280)) {
            carried = 0;
            sends(1);
        }
        if (++danced < ticks("press", 200)) return;
        danced = 0;
        boolean any = false;
        for (Reveller r : guests) if (r.down() && r.since > 40) {
            any = true;
            level.sendParticles(new DustParticleOptions(0x7A1F45, 1.6f), r.getX(), r.getY() + 0.3, r.getZ(), 16, 0.6, 0.1, 0.6, 0);
        }
        if (!any) return;
        cup(cup() + 1);
        level.playSound(null, home.x, home.y, home.z, SoundEvents.HONEY_BLOCK_STEP, SoundSource.HOSTILE, 3, 0.6f);
    }

    private void presides(ServerLevel level, @Nullable ServerPlayer p) {
        if (p == null) {
            stand();
            return;
        }
        // Up and down behind the steps, across from whoever it is.
        double x = Math.clamp(p.getX() - home.x, -7, 7);
        walk(place(x, DAIS, -9), 0.09, 4);
        face(p.position(), 8);
        if (rest > 0) return;
        double far = p.position().subtract(position()).horizontalDistance();
        if (cup() <= 1 && calls <= 0 && up().size() > 1) {
            act(Act.CALLS);
            return;
        }
        if (far < 5 && Math.abs(p.getY() - getY()) < 4) {
            act(p.isBlocking() || aloft(p) || random.nextInt(4) == 0 ? Act.HIGH : Act.LOW);
            return;
        }
        if (toast > 0 || cup() == 0) return;
        List<Act> all = new ArrayList<>(List.of(Act.POURS));
        if (guests.stream().filter(Reveller::down).count() >= 2) all.add(Act.WAKES);
        if (up().size() >= 5 && p.getZ() - home.z < 9) all.add(Act.DANCES);
        if (all.size() > 1) all.remove(lastToast);
        act(all.get(random.nextInt(all.size())));
    }

    /** The ring closes round where somebody was, open on the side away from him. */
    private void dances(ServerLevel level, @Nullable ServerPlayer p) {
        stand();
        if (since == 1) {
            toasts(level);
            aim = p == null ? home : new Vec3(p.getX(), floorAt(p.position()), p.getZ());
            mark(level, Zone.ring(aim, 3.6, 4.6), RING);
            List<Reveller> ring = up();
            double back = Math.atan2(aim.z - getZ(), aim.x - getX());
            int n = Math.min(10, ring.size());
            for (int k = 0; k < n; k++) {
                double a = back + Math.toRadians(50 + 260.0 * k / Math.max(1, n - 1));
                ring.get(k).goes = aim.add(Math.cos(a) * 4, 0, Math.sin(a) * 4);
                ring.get(k).act(Reveller.Act.RINGS);
            }
        }
        if (since > RING && since < RING + 60) {
            Vec3 to = position().subtract(aim).multiply(1, 0, 1).normalize();
            for (ServerPlayer q : fighters(level)) if (q.position().subtract(aim).horizontalDistance() < 4.4 && !aloft(q)) {
                q.push(to.x * 0.09, 0, to.z * 0.09);
                q.syncVelocity = true;
            }
            if (since % 12 == 0) level.playSound(null, aim.x, aim.y, aim.z, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.HOSTILE, 2, 0.8f);
        }
        if (since < RING + 60) return;
        for (Reveller g : guests) {
            if (g.act() == Reveller.Act.RINGS) g.act(Reveller.Act.HUNTS);
            g.goes = Vec3.ZERO;
        }
        rests();
    }

    private void hooks(ServerLevel level, @Nullable ServerPlayer p, boolean low) {
        stand();
        int at = low ? LOW : HIGH;
        if (p != null && since < at - 8) face(p.position(), 10);
        Zone zone = low ? Zone.fan(ground(level, position()), getYRot(), 5, 90) : Zone.lane(ground(level, position()), getYRot(), 5.4, 2.4).tall(1.5, 6);
        if (since == at - 8) mark(level, zone, 8);
        if (since == 2) sound(SoundEvents.CROSSBOW_LOADING_START.value(), 2, 0.5f);
        if (since < at && since > 2 && pledge(level, p)) return;
        if (since == at) {
            for (ServerPlayer q : level.players()) if (!low && Blows.fair(q) && zone.holds(q)) {
                disarm(q, 100);
                if (q.isFallFlying()) q.stopFallFlying();
                q.getCooldowns().addCooldown(q.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST), 80);
            }
            strike(level, zone.tall(1.5, low ? 3 : 6), number(low ? "low" : "high", low ? 4 : 2), low, low ? 1.4 : 0.3, 0.2);
            sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6f);
        }
        if (since >= at + 16) rests();
    }

    // ---- The change ----

    private void changes(ServerLevel level) {
        stand();
        turn(0, 10);
        if (since == 1) {
            for (Reveller r : guests) if (r.act() != Reveller.Act.LIES) r.act(Reveller.Act.DANCES);
            sound(SoundEvents.GENERIC_DRINK.value(), 3, 0.4f);
        }
        if (since == 20) cup(0);
        if (since > 40 && since % 3 == 0) for (Reveller r : guests) level.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(new ItemStack(AbyssBlocks.GRAPES.get()))), r.getX(), r.getY(0.8), r.getZ(), 4, 0.3, 0.1, 0.3, 0.1);
        if (since < CHANGE) return;
        form(1);
        cup(2);
        beamed = 100;
        for (Reveller r : guests) if (r.act() == Reveller.Act.DANCES) r.act(Reveller.Act.HUNTS);
        // Only a few of them go on. The rest have dropped where they danced.
        rests();
    }

    // ---- The treader ----

    private void walks(ServerLevel level, @Nullable ServerPlayer p) {
        if (p == null) {
            stand();
            return;
        }
        double far = p.position().subtract(position()).horizontalDistance();
        // He goes for what's spilt before he goes for whoever's nearest.
        Prop pool = nearest();
        if (pool != null && rest <= 0 && dipped <= 0 && cup() < 4 && pool.distanceTo(this) < 14 && since < 140) {
            if (pool.distanceTo(this) < 2) {
                act(Act.DIPS);
                return;
            }
            if (far > 3) {
                steps(pool.position(), 0.17);
                return;
            }
        }
        if (far > 3) steps(p.position(), 0.15);
        else stand();
        face(p.position(), 8);
        if (rest > 0) return;
        boolean under = p.getZ() - home.z > 1 && Math.abs(p.getX() - home.x) < 7;
        if (beamed <= 0 && !cut && cup() > 0 && under) act(Act.BEAMS);
        else if (far < 4.6) act(p.isBlocking() || aloft(p) ? Act.HIGH : random.nextInt(3) == 0 ? Act.LOW : Act.STAMPS);
        else if (toast <= 0 && cup() > 0) act(guests.stream().filter(Reveller::down).count() >= 2 && lastToast != Act.WAKES ? Act.WAKES : Act.POURS);
        else if (far < 14) act(random.nextInt(3) == 0 && far < 8 ? Act.STAMPS : Act.ROWS);
        else rest = 10;
    }

    /** Down the steps, if he's still at the top of them. */
    private void steps(Vec3 to, double pace) {
        Vec3 off = position().subtract(home), want = to.subtract(home);
        boolean here = off.z < -5, there = want.z < -5;
        if (here != there && Math.abs(off.x) > 3) to = place(Math.clamp(off.x, -3, 3), 0, off.z);
        else if (here != there) to = place(off.x, 0, there ? -9 : -3);
        walk(to, pace, 8);
    }

    private void juice(ServerLevel level, double hearts, int since) {
        if (since < 0 || since > 8) return;
        Vec3 at = ground(level, position());
        double out = since * 0.55;
        for (int k = 0; k < 24; k++) {
            double a = k * Math.PI / 12;
            level.sendParticles(new DustParticleOptions(0x9A2858, 1.6f), at.x + Math.cos(a) * out, at.y + 0.15, at.z + Math.sin(a) * out, 1, 0.1, 0.02, 0.1, 0);
        }
        // Along the ground, and under any shield. Over a jump there's nothing.
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.onGround() && Zone.ring(at, Math.max(0, out - 0.8), out + 0.4).tall(1, 0.6).holds(p) && hit(level, p, hearts, false)) Blows.push(p, p.position().subtract(at), 0.8, 0.35);
    }

    private void claps() {
        sound(SoundEvents.LEVER_CLICK, 2, 0.6f);
    }

    private void stamps(ServerLevel level, @Nullable ServerPlayer p) {
        stand();
        if (p != null && since < 10) face(p.position(), 8);
        if (since == 1) mark(level, Zone.disc(ground(level, position()), 4.4), STAMP);
        if (since == 6 || since == 14) claps();
        if (since < STAMP && since > 2 && pledge(level, p)) return;
        if (since == STAMP) {
            sound(SoundEvents.GENERIC_EXPLODE.value(), 1.2f, 0.7f);
            pool(level, position().add(way().scale(1.5)), 3);
        }
        juice(level, number("tread", 5), since - STAMP);
        if (since >= STAMP + 24) rests();
    }

    private void rows(ServerLevel level) {
        ServerPlayer p = foe(level);
        if (since == 1) {
            aim = p == null ? position().add(way()) : p.position();
            way = aim.subtract(position()).multiply(1, 0, 1).normalize();
            Vec3 from = ground(level, position());
            for (int k = 0; k < 3; k++) mark(level, Zone.disc(from.add(way.scale(2.6 + k * 3.2)), 3), ROW + k * EACH);
        }
        turn(Zone.yaw(way) + 90, 20);
        if (since < ROW && since > 2 && pledge(level, p)) return;
        int n = since - ROW + EACH;
        if (since == 6 || since == 14) claps();
        if (n < 0) {
            stand();
            return;
        }
        int k = n / EACH, t = n % EACH;
        if (k > 3 || k == 3 && t > 10) {
            rests();
            return;
        }
        if (t >= EACH - 10 && k < 3) push(way, (k == 0 ? 2.6 : 3.2) / 10);
        else stand();
        if (k > 0 && t == 0) {
            again();
            sound(SoundEvents.GENERIC_EXPLODE.value(), 1, 0.8f);
            pool(level, position(), 3);
        }
        if (k > 0) juice(level, number(k < 3 ? "row" : "row_last", k < 3 ? 3 : 2), t < 6 ? t : -1);
    }

    private void dips(ServerLevel level) {
        stand();
        if (since < DIP) return;
        // Unless somebody has had it from under him.
        Prop pool = nearest();
        if (pool != null && pool.distanceTo(this) < 3.5) {
            drains(pool);
            cup(cup() + 1);
            sound(SoundEvents.BOTTLE_FILL, 2, 0.6f);
        }
        dipped = ticks("dips", 200);
        rests();
    }

    private @Nullable Prop nearest() {
        return pools.stream().min(Comparator.comparingDouble(q -> q.distanceTo(this))).orElse(null);
    }

    private Zone under() {
        return Zone.lane(place(-6.5, 0, 6), -90, 13, 5).tall(1.5, 5);
    }

    private void beams(ServerLevel level) {
        stand();
        turn(Zone.yaw(place(8.5, 0, 6).subtract(position())), 8);
        if (since == 1) {
            cup(cup() - 1);
            sound(SoundEvents.GENERIC_DRINK.value(), 3, 0.5f);
            mark(level, under(), BEAM);
        }
        if (since % 12 == 2) level.playSound(null, home.x, home.y + 7, home.z + 6, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.HOSTILE, 3, 0.4f);
        if (since == BEAM) comes(level);
        if (since < BEAM + 30) return;
        beamed = ticks("beams", 360);
        rests();
    }

    private void comes(ServerLevel level) {
        if (beam == null) return;
        beam.state(1);
        beam.until = tickCount + 100;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(place(-6.5, 0, 3.5), place(6.5, 3, 8.5)))) {
            if (e instanceof ServerPlayer p && Blows.fair(p)) hit(level, p, number("beam", 8), false);
            else if (e instanceof Reveller r) r.setHealth(r.getMaxHealth() * 0.02f);
        }
        level.playSound(null, home.x, home.y, home.z + 6, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3, 0.5f);
    }

    /** Somebody else has cut the rope. */
    private void drops(ServerLevel level) {
        level.playSound(null, home.x + 8, home.y + 4, home.z + 6, SoundEvents.SHEARS_SNIP, SoundSource.PLAYERS, 3, 0.6f);
        again();
        comes(level);
        beam.until = Integer.MAX_VALUE;
        rope.state(1);
        boolean on = under().holds(this) && act() != Act.LIES && act() != Act.CHANGES && act() != Act.BURNS;
        if (!on) return;
        cup(0);
        level.sendParticles(new DustParticleOptions(0x7A1F45, 1.8f), getX(), getY(1), getZ(), 60, 1.5, 0.6, 1.5, 0);
        act(Act.DOWN);
    }

    // ---- The dregs ----

    private void lies(ServerLevel level) {
        if (since == 1) {
            // Across his own table, or as near as makes no difference: down where everybody can get at him.
            Vec3 at = ground(level, position());
            for (int k = 0; k < 3; k++) {
                Vec3 q = at.add(Vec3.directionFromRotation(0, 0).scale(-1.8 + k * 1.8));
                Prop f = Prop.put(level, this, "flame", q.add(0, 0.2, 0), 0, 1.3, 1);
                flames.add(f);
            }
            jugs = 0;
            sound(SoundEvents.GENERIC_EXPLODE.value(), 1.5f, 0.6f);
            guests(level, Math.max(4, guests.size()));
            for (Reveller r : guests) r.rises();
        }
        turn(0);
        stand();
        for (Prop f : flames) if (f.state() == 1 && tickCount - f.until > 14) {
            f.state(0);
            f.count = 0;
        }
        for (Prop f : flames) if (f.state() == 2 && tickCount % 4 == 0) level.sendParticles(ParticleTypes.FLAME, f.getX(), f.getY() + 0.4, f.getZ(), 3, 0.4, 0.2, 0.4, 0.01);
        if (since > 60 && since % ticks("pours", 60) == 0) sends(1);
        if (flames.stream().allMatch(f -> f.state() == 2)) {
            flames.forEach(Entity::discard);
            flames.clear();
            act(Act.BURNS);
            return;
        }
        if (since < ticks("dregs", 440)) return;
        flames.forEach(Entity::discard);
        flames.clear();
        setHealth(getMaxHealth() * (float) Math.min(0.4, 0.1 + 0.1 * jugs));
        cup(1);
        act(Act.GETS_UP);
    }

    public List<Prop> flames() {
        return flames;
    }

    // ---- His things ----

    private void things(ServerLevel level) {
        if (cups.isEmpty()) {
            for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 5; k++) cups.add(Prop.put(level, this, "cup", place(side * 12, 1, -1.4 + k * 2.5), 0, 0.5, 0.6));
            for (int side = -1; side <= 1; side += 2) cups.add(Prop.put(level, this, "cup", place(side * 1.5, DAIS + 1, -11), 0, 0.5, 0.6));
        }
        // They're filled again, by and by.
        for (Prop c : cups) if (c.state() == 2 && tickCount >= c.until) c.state(0);
        if (rope == null) rope = Prop.put(level, this, "rope", place(8.5, 0.4, 6), 0, 0.6, 7);
        if (beam == null) beam = Prop.put(level, this, "beam", place(0, 0, 6), 0, 0.5, 0.5);
        if (beam.state() == 1 && tickCount >= beam.until && !cut) beam.state(0);
    }

    @Override
    protected void lands(ServerLevel level, Prop what) {
        if (what != flying) return;
        what.discard();
        flying = null;
        Vec3 at = what.position();
        again();
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.position().distanceTo(at) < 2.4 && hit(level, p, number("pour", 2), true)) drunk(p, 1);
        level.sendParticles(new DustParticleOptions(0x7A1F45, 1.8f), at.x, at.y + 0.2, at.z, 40, 1.4, 0.2, 1.4, 0);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.5f, 0.7f);
        if (at.y - floorAt(at) < 1.5) pool(level, at, 5);
    }

    @Override
    protected void alone(ServerLevel level) {
        clears();
        cup(4);
        super.alone(level);
    }

    private void clears() {
        for (List<Prop> all : List.of(cups, pools, flames)) {
            all.forEach(Entity::discard);
            all.clear();
        }
        for (Prop p : new Prop[] {beam, rope, flying}) if (p != null) p.discard();
        beam = rope = flying = null;
        guests.forEach(Entity::discard);
        guests.clear();
        pledged.clear();
        cut = false;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) clears();
        super.remove(reason);
    }

    // ---- For the tests, and the film ----

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        if (act() == Act.FEASTS) begins(level);
        if (what.equals("TREADER")) {
            setHealth(getMaxHealth() * 0.5f);
            act(Act.CHANGES);
            return;
        }
        if (what.equals("EMPTY")) {
            cup(0);
            return;
        }
        if (what.equals("ENDS")) {
            form(1);
            setHealth(getMaxHealth() * 0.002f);
            act(Act.LIES);
            return;
        }
        if (List.of("STAMPS", "ROWS", "DIPS", "BEAMS").contains(what) && form() == 0) {
            form(1);
            teleportTo(home.x, home.y, home.z);
        }
        super.does(what);
    }

    public Vec3 homeAt() {
        return home;
    }

    public List<Prop> cups() {
        return cups;
    }

    public List<Prop> pools() {
        return pools;
    }

    public List<Reveller> everyone() {
        return guests;
    }

    public @Nullable Prop rope() {
        return rope;
    }
}
