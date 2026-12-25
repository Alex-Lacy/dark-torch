package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssNet;
import darktorch.abyss.ChesedStorms;
import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Ziz (chesed-fights.md section 1). It doesn't want anybody dead: it hunts them to keep them safe, and its mercy has no way to stop. A rod
 * under its wing pulls the storm through the bird, and each of its six long feathers burns once.
 */
public class Ziz extends Fight<Ziz.Act> {
    public enum Act { BROODS, LIFTS, CIRCLES, STOOPS, CATCHES, CARRIES, BEATS, BOLTS, SETTLES, TENDS, PLUCKS, FLINCHES, STUNNED, CHANGES, COVERS, ROLLS, GATHERS, DELIVERS, ENDS }

    public static final int STOOP = 30, LOCK = 20, BEAT = 30, SETTLE = 40, ROLL = 24, GATHER = 26, BOTH = 32, PLUCK = 40, LIFT = 60, CHANGE = 100, FETCH = 40, CLIMB = 160, END = 130;
    /** How far out the summit goes, and the nest; how high it sits on its crag, and how high the spire stands over its island. */
    public static final double SUMMIT = 10.5, NEST = 5, CRAG = 3.4;
    static final int HIGH = 22;

    private static final EntityDataAccessor<Integer> FEATHERS = SynchedEntityData.defineId(Ziz.class, EntityDataSerializers.INT);

    private record Bolt(double x, double z, int at) {}

    private final List<Bolt> bolts = new ArrayList<>();
    private final Set<BlockPos> placed = new HashSet<>(), rods = new HashSet<>();
    private final List<Prop> shafts = new ArrayList<>();
    private final Map<UUID, Integer> grace = new HashMap<>(), strays = new HashMap<>();
    private final Set<UUID> fed = new HashSet<>();
    private @Nullable Prop eye, head;
    private @Nullable Seat held;
    private final List<Seat> pinned = new ArrayList<>();
    private @Nullable UUID saves;
    private boolean begun, rodded, frees;
    private int rest, moves, settled, burnRest, wet, bare, delay, struckBack, wing;
    private float had, rider;
    private double angle;
    private Vec3 aim = Vec3.ZERO, from = Vec3.ZERO, way = Vec3.ZERO;
    private @Nullable BlockPos rod;

    public Ziz(EntityType<? extends Ziz> type, Level level) {
        super(type, level, "ziz", Act.class, BossEvent.BossBarColor.WHITE);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FEATHERS, 3);
    }

    @Override
    protected String song() {
        return "storm_bird";
    }

    @Override
    protected int music() {
        return act() == Act.CHANGES || act() == Act.ENDS || act() == Act.BROODS ? MusicDirector.SILENT : 1 + form();
    }

    @Override
    protected int colour() {
        return act() == Act.DELIVERS ? 0xFFD25A : 0xBFD8F0;
    }

    // ---- Its six long feathers ----

    public boolean lit(int k) {
        return (entityData.get(FEATHERS) >> k & 1) != 0;
    }

    public boolean burnt(int k) {
        return (entityData.get(FEATHERS) >> 6 + k & 1) != 0;
    }

    /** Which of its wings is lifted: 1 its left, 2 its right, or both. */
    public int lifted() {
        return entityData.get(FEATHERS) >> 12 & 3;
    }

    private void lifts(int which) {
        entityData.set(FEATHERS, entityData.get(FEATHERS) & 0xFFF | which << 12);
    }

    public int burnt() {
        return Integer.bitCount(entityData.get(FEATHERS) >> 6 & 63);
    }

    private int lit() {
        return Integer.bitCount(entityData.get(FEATHERS) & 63);
    }

    private void lights() {
        for (int k = 0; k < 6; k++) if (!lit(k) && !burnt(k)) {
            entityData.set(FEATHERS, entityData.get(FEATHERS) | 1 << k);
            return;
        }
    }

    /** One burns out for good, and there's a hole where it was. */
    boolean burns(ServerLevel level, Vec3 under) {
        if (tickCount < burnRest || burnt() == 6 || act() == Act.CHANGES || act() == Act.ENDS || !begun) return false;
        burnRest = tickCount + ticks("burn_rest", 300);
        int k = 0;
        while (burnt(k)) k++;
        entityData.set(FEATHERS, (entityData.get(FEATHERS) | 1 << 6 + k) & ~(1 << k));
        setHealth(Math.max(getMaxHealth() * floor(), getHealth() - getMaxHealth() * (float) number("pinion", 0.05)));
        Vec3 off = under.subtract(home).multiply(1, 0, 1);
        if (off.length() > SUMMIT - 1.5) off = off.normalize().scale(SUMMIT - 1.5);
        shafts.add(Prop.put(level, this, "shaft", home.add(off), 0, 0.1, 0.1));
        sound(SoundEvents.TRIDENT_THUNDER.value(), 3, 1.2f);
        sound(SoundEvents.FIRE_EXTINGUISH, 2, 0.6f);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(0.7), getZ(), 80, 4, 1, 4, 0.4);
        return true;
    }

    // ---- The spire ----

    private static final class Spire {
        static final Arena ALL = spire();
    }

    private static Arena spire() {
        Arena a = new Arena();
        Block[] stone = {Blocks.TUFF, Blocks.ANDESITE, Blocks.STONE, Blocks.TUFF, Blocks.COBBLED_DEEPSLATE};
        for (int y = -HIGH - 2; y < 0; y++) {
            double t = (y + HIGH) / (double) HIGH, wide = y >= -3 ? SUMMIT + y * 0.9 + 0.9 : 5.6 + 3 * Math.pow(Math.abs(t - 0.45) * 2, 1.6);
            for (int x = -13; x <= 13; x++) for (int z = -13; z <= 13; z++) {
                int h = Math.floorMod(x * 734287 + z * 912271 + y * 438289 + x * z * 31, 100);
                double r = Math.hypot(x, z) + Math.sin(Math.atan2(z, x) * 5 + y * 0.7) * (y >= -1 ? 0 : 0.7);
                if (r <= wide) a.set(x, y, z, stone[(h / 7 + (y & 1)) % 5]);
            }
        }
        // A broken stair goes round it, for whoever has no wings.
        for (int k = 0; k < HIGH * 3; k++) {
            double g = k * 0.125 + 1;
            int y = -HIGH + k / 3;
            double r = y > -4 ? 11.2 : 8.4;
            for (double out = 0; out < 2.4; out += 0.6) {
                int x = (int) Math.round(Math.cos(g) * (r + out)), z = (int) Math.round(Math.sin(g) * (r + out));
                if (!a.has(new BlockPos(x, y, z))) a.set(x, y, z, k % 7 == 3 ? Blocks.COBBLED_DEEPSLATE : Blocks.TUFF);
                for (int up = 1; up < 4; up++) if (y + up >= 0 || Math.hypot(x, z) > 8) a.set(x, y + up, z, Blocks.AIR);
            }
        }
        // The horn of stone, and the nest piled round the foot of it.
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
            double r = Math.hypot(x, z);
            int h = Math.floorMod(x * 31 + z * 57 + x * z, 7);
            if (r < 1.6) for (int y = 0; y < 4; y++) if (r < 1.7 - y * 0.35) a.set(x, y, z, y == 3 ? Blocks.TUFF : Blocks.COBBLED_DEEPSLATE);
            if (r >= 1.6 && r < 4) a.set(x, -1, z, h < 3 ? Blocks.WOOL.lightGray() : h < 5 ? Blocks.WOOL.white() : Blocks.HAY_BLOCK);
            boolean gap = Math.abs(x) < 1 || Math.abs(z) < 1;
            if (r >= 4 && r < 5.4 && !gap) a.set(x, 0, z, h < 3 ? Blocks.MANGROVE_ROOTS : h < 5 ? Blocks.DARK_OAK_WOOD : Blocks.STRIPPED_DARK_OAK_WOOD);
        }
        return a;
    }

    @Override
    public Arena arena() {
        return Spire.ALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        Vec3 off = Vec3.atBottomCenterOf(p).subtract(home);
        return off.horizontalDistance() < 14 && off.y > -HIGH - 3 && off.y < 12;
    }

    @Override
    protected boolean lets(BlockPos p) {
        if (p.getY() < Math.floor(home.y)) return false;
        placed.add(p.immutable());
        return true;
    }

    private Vec3 on(double angle, double out, double up) {
        return home.add(Math.cos(angle) * out, up, Math.sin(angle) * out);
    }

    private double out(Vec3 p) {
        return p.subtract(home).horizontalDistance();
    }

    private boolean nested(ServerPlayer p) {
        return out(p.position()) < NEST + 0.4 && p.getY() > home.y - 1.5 && p.getY() < home.y + 4;
    }

    private boolean up(ServerPlayer p, double least) {
        return out(p.position()) < SUMMIT + 1 && p.getY() > home.y - least;
    }

    // ---- Getting about ----

    private static double ease(double t) {
        double x = Math.clamp(t, 0, 1);
        return x * x * (3 - 2 * x);
    }

    private boolean fly(Vec3 to, double pace, float turns) {
        Vec3 d = to.subtract(position());
        if (d.horizontalDistance() > 0.3) turn(Zone.yaw(d), turns);
        if (d.length() <= pace) {
            setPos(to);
            return true;
        }
        setPos(position().add(d.scale(pace / d.length())));
        return false;
    }

    @Override
    public void travel(Vec3 input) {}

    // ---- What it takes ----

    @Override
    protected float floor() {
        return form() == 0 ? 0.5f : act() == Act.ENDS && since >= END ? 0 : 0.002f;
    }

    @Override
    protected double counts(DamageSource source) {
        return act() == Act.CHANGES || act() == Act.ENDS || act() == Act.LIFTS ? 0 : 1;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING)) return false;
        if (!begun && source.getEntity() instanceof ServerPlayer p && Blows.fair(p)) {
            join(p);
            begins(level);
            return false;
        }
        if (held != null && source.getEntity() != null && source.getEntity() == held.rider()) rider += amount;
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        return what == head && hurtServer(level, source, damage);
    }

    /** Never the last of anybody: it leaves this many hearts. */
    private boolean gently(ServerLevel level, ServerPlayer p, double hearts, double leaves) {
        double has = (p.getHealth() + p.getAbsorptionAmount()) / 2 - leaves;
        return has > 0.25 && hit(level, p, Math.min(hearts, has), false);
    }

    private static boolean failing(ServerPlayer p) {
        return p.getHealth() + p.getAbsorptionAmount() < 8;
    }

    // ---- What somebody it has hold of can do ----

    static void register(IEventBus bus) {
        bus.addListener((PlayerInteractEvent.RightClickItem e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || !(p.getVehicle() instanceof Seat s) || !(s.owner() instanceof Ziz z) || s != z.held) return;
            ItemStack held = e.getItemStack();
            if (held.is(Items.ENDER_PEARL)) z.frees = true;
            else if (held.getItem() instanceof net.minecraft.world.item.BlockItem b && b.getBlock().defaultBlockState().is(BlockTags.LIGHTNING_RODS) && !z.rodded) z.rodded = true;
            else return;
            held.consume(1, p);
            z.sound(SoundEvents.CHAIN_PLACE, 2, 0.8f);
            e.setCancellationResult(InteractionResult.SUCCESS);
            e.setCanceled(true);
        });
        // Its own wafer, eaten where it can see.
        bus.addListener((LivingEntityUseItemEvent.Finish e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || !e.getItem().is(AbyssBlocks.MANNA.get())) return;
            for (Ziz z : p.level().getEntitiesOfClass(Ziz.class, p.getBoundingBox().inflate(30), z -> z.joined(p))) z.delay = 40;
        });
    }

    private void lets() {
        if (held != null) held.drops();
        held = null;
        rodded = frees = false;
        rider = 0;
    }

    /** Whether whoever it's carrying has made it let go. */
    private boolean loosed(ServerLevel level) {
        ServerPlayer p = held == null ? null : held.rider();
        if (p == null) return true;
        if (rodded && since % 20 == 19) {
            AbyssNet.bolt(level, position().add(2, 26, 0), getY(0.6), position());
            sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 3, 1);
            burnRest = Math.min(burnRest, tickCount);
            burns(level, position());
            return true;
        }
        return frees || rider >= number("foot", 60) || p.hasEffect(ChesedStorms.OILED);
    }

    private boolean takes(ServerLevel level, ServerPlayer p, String why) {
        lets();
        held = Seat.take(level, this, p, p.position(), why);
        return held != null;
    }

    private void carries() {
        if (held != null) held.setPos(position().add(0, -1.5, 0));
    }

    // ---- Before ----

    @Override
    public void begins(ServerLevel level) {
        if (begun) return;
        begun = true;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && up(p, 3)) join(p);
        for (Seat s : pinned) s.drops();
        pinned.clear();
        lets();
        moves = 0;
        settled = 200;
        entityData.set(FEATHERS, 3);
        sound(SoundEvents.PHANTOM_FLAP, 4, 0.4f);
        act(Act.LIFTS);
    }

    private void broods(ServerLevel level) {
        setPos(home.add(0, 1.2, 0));
        if (since % 90 == 40) sound(SoundEvents.PARROT_AMBIENT, 2.5f, 0.35f);
        for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || p.isPassenger()) continue;
            if (nested(p)) {
                strays.putIfAbsent(p.getUUID(), 0);
                if (since % 20 == 0) face(p.position(), 40);
                if (!fed.add(p.getUUID())) continue;
                level.addFreshEntity(new ItemEntity(level, p.getX(), p.getY() + 0.5, p.getZ(), new ItemStack(AbyssBlocks.MANNA.get())));
                sound(SoundEvents.PARROT_AMBIENT, 2.5f, 0.5f);
            } else if (strays.containsKey(p.getUUID()) && p.onGround() && up(p, 2) && out(p.position()) > NEST + 1.4) {
                // It puts them back. The third time, it has had enough of asking.
                if (strays.merge(p.getUUID(), 1, Integer::sum) >= 3) {
                    join(p);
                    begins(level);
                    return;
                }
                Seat s = Seat.take(level, this, p, p.position(), "beak");
                if (s != null) pinned.add(s);
                sound(SoundEvents.PARROT_AMBIENT, 2.5f, 0.45f);
            }
        }
        for (Seat s : pinned) {
            Vec3 to = s.position().subtract(home).multiply(1, 0, 1).normalize().scale(3).add(home);
            s.setPos(s.position().lerp(to, 0.12).add(0, s.sat() < 12 ? 0.12 : 0, 0));
            if (s.sat() > 26) s.drops();
        }
        pinned.removeIf(net.minecraft.world.entity.Entity::isRemoved);
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        if (eye == null || eye.isRemoved()) eye = Prop.put(level, this, "eye", home.add(0, -8, 0), 0, 0.5, 0.5);
        eye.state(begun ? 1 : 0);
        if (tickCount % 30 == 0) looks(level);
        if (falls(level)) return;
        if (!begun) {
            if (act() != Act.CATCHES && act() != Act.CARRIES) {
                broods(level);
                return;
            }
        }
        rains(level);
        lands(level);
        rest--;
        settled--;
        if (begun && left() <= floor() + 0.002f && act() != Act.CHANGES && act() != Act.ENDS && held == null) {
            act(form() == 0 ? Act.CHANGES : Act.ENDS);
            return;
        }
        // The storm finds its back, now and then.
        if (begun && act() != Act.CHANGES && act() != Act.ENDS && --struckBack <= 0) {
            struckBack = ticks("back", 240);
            AbyssNet.bolt(level, position().add(3, 30, 2), getY(0.9), position());
            sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 2, 1.2f);
            lights();
        }
        ServerPlayer p = foe(level);
        switch (act()) {
            case BROODS -> {}
            case LIFTS -> {
                setPos(home.add(0, 1.2 + 9 * ease(since / (double) LIFT), 0));
                if (since % 12 == 1) flaps();
                if (since == 20) sound(SoundEvents.WEATHER_RAIN, 4, 0.8f);
                if (since >= LIFT) rests();
            }
            case CIRCLES -> circles(level, p);
            case STOOPS -> stoops(level);
            case CATCHES -> catches(level);
            case CARRIES -> carrying(level);
            case BEATS -> beats(level, p);
            case BOLTS -> thunders(level, p);
            case SETTLES -> settles(level);
            case TENDS -> tends(level);
            case PLUCKS -> plucks(level);
            case FLINCHES -> {
                if (form() == 0) fly(on(angle, 7, 2.5), 0.4, 6);
                if (since >= 40) rests();
            }
            case STUNNED -> stunned(level);
            case CHANGES -> changes(level);
            case COVERS -> covers(level, p);
            case ROLLS -> rolls(level, p);
            case GATHERS -> gathers(level);
            case DELIVERS -> delivers(level);
            case ENDS -> ends(level);
        }
    }

    private void flaps() {
        sound(SoundEvents.PHANTOM_FLAP, 3, 0.45f);
    }

    private void rests() {
        rest = ticks(form() == 0 ? "rest" : "rest_covering", form() == 0 ? 36 : 30);
        if (head != null) head.discard();
        head = null;
        act(!begun ? Act.BROODS : form() == 0 ? Act.CIRCLES : Act.COVERS);
    }

    /** What's been planted up here. A rod is a declaration. */
    private void looks(ServerLevel level) {
        rods.clear();
        BlockPos o = BlockPos.containing(home);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-11, 0, -11), o.offset(11, 6, 11))) if (level.getBlockState(q).is(BlockTags.LIGHTNING_RODS)) rods.add(q.immutable());
        if (begun || rods.isEmpty()) return;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && up(p, 3)) join(p);
        begins(level);
    }

    // ---- Rain, and what keeps it off ----

    /** Whether it's raining on somebody up there. */
    private boolean wetAt(Vec3 p) {
        for (Prop s : shafts) if (p.subtract(s.position()).horizontalDistance() < 1.6) return true;
        double out = out(p);
        if (act() == Act.TENDS) return out > 7;
        if (form() == 0 || tickCount < wet) return p.subtract(position()).horizontalDistance() > 5 || getY() < p.y;
        if (tickCount < bare && out > NEST - 0.5) {
            double side = p.subtract(home).dot(way);
            return wing == 3 || side > 0;
        }
        return false;
    }

    private void rains(ServerLevel level) {
        if (!begun || act() == Act.ENDS || act() == Act.CHANGES && since > 40) return;
        if (tickCount % 2 == 0) for (int k = 0; k < 12; k++) {
            Vec3 at = on(random.nextDouble() * Math.PI * 2, Math.sqrt(random.nextDouble()) * 12, 0);
            if (wetAt(at)) level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y + 5 + random.nextDouble() * 4, at.z, 2, 0.2, 1, 0.2, 0);
        }
        if (tickCount % 40 == 0 && (form() == 0 || tickCount < Math.max(wet, bare) || !shafts.isEmpty())) level.playSound(null, home.x, home.y + 4, home.z, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, form() == 0 ? 0.8f : 0.4f, 1);
        if (tickCount % 20 != 0) return;
        for (ServerPlayer p : fighters(level)) if (p.isAlive() && up(p, 2) && !p.isPassenger() && wetAt(p.position())) {
            p.heal(1);
            p.clearFire();
        }
    }

    // ---- Bolts ----

    private void aims(ServerLevel level, Vec3 at, int in) {
        bolts.add(new Bolt(at.x, at.z, tickCount + in));
        mark(level, Zone.disc(new Vec3(at.x, home.y, at.z), 1.6), in);
    }

    private void lands(ServerLevel level) {
        for (Bolt b : List.copyOf(bolts)) {
            if (tickCount < b.at) continue;
            bolts.remove(b);
            BlockPos on = BlockPos.containing(b.x, home.y, b.z), rod = ChesedStorms.rod(level, on);
            if (rod != null) {
                Vec3 r = Vec3.atCenterOf(rod);
                boolean under = form() == 1 ? tickCount >= wet : r.subtract(position()).horizontalDistance() < 10 && getY() > r.y;
                AbyssNet.bolt(level, new Vec3(r.x, home.y + 30, r.z), rod.getY() + 1, r);
                level.playSound(null, rod, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 2, 1);
                if (!under || !burns(level, r)) continue;
                level.setBlock(rod, Blocks.AIR.defaultBlockState(), 3);
                level.sendParticles(ParticleTypes.LAVA, r.x, r.y, r.z, 12, 0.2, 0.3, 0.2, 0);
                rods.remove(rod);
                if (held == null && act() != Act.TENDS && act() != Act.LIFTS) act(Act.FLINCHES);
                continue;
            }
            AbyssNet.bolt(level, new Vec3(b.x, home.y + 30, b.z), home.y, new Vec3(b.x, home.y, b.z));
            level.playSound(null, on, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 1.6f, 1.1f);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && !p.isPassenger() && Math.hypot(p.getX() - b.x, p.getZ() - b.z) < 1.8 && p.getY() > home.y - 2) {
                again();
                if (hit(level, p, number("bolt", 3), true)) p.addEffect(new MobEffectInstance(ChesedStorms.SHOCKED, 60, 0, false, false, true));
            }
        }
    }

    private void thunders(ServerLevel level, @Nullable ServerPlayer p) {
        if (form() == 0) fly(on(angle, 12, 8), 0.3, 4);
        if (since == 6) {
            int n = Math.max(1, lit());
            sound(SoundEvents.TRIDENT_THUNDER.value(), 2, 0.8f);
            Vec3 at = p == null ? home : p.position();
            if (p != null && out(at) > NEST + 1 && random.nextBoolean() || n < 3) {
                double a = random.nextDouble() * Math.PI;
                for (int k = 0; k < n; k++) aims(level, at.add(Math.cos(a) * 4 * (k - n / 2), 0, Math.sin(a) * 4 * (k - n / 2)), 20 + k * 3);
            } else for (int k = 0; k < n; k++) aims(level, on(k * Math.PI * 2 / n + angle, 7.5, 0), 20 + k * 3);
        }
        if (since >= 52) rests();
    }

    // ---- The keeper ----

    private void circles(ServerLevel level, @Nullable ServerPlayer p) {
        angle += number("circles", 0.028);
        fly(on(angle, 12, 9 + Math.sin(tickCount * 0.05)), 0.7, 8);
        if (since % 28 == 5) flaps();
        if (p == null || rest > 0) return;
        for (ServerPlayer q : fighters(level)) if (needs(q)) {
            saves = q.getUUID();
            from = position();
            act(Act.STOOPS);
            return;
        }
        moves++;
        boolean in = fighters(level).stream().anyMatch(this::nested);
        if (settled <= 0 && (in || moves >= 4)) {
            act(Act.SETTLES);
            return;
        }
        double w = 3 + (out(p.position()) > 7 ? 2 : 0), b = lit() >= 2 ? 3.5 : 1.5, k = rods.isEmpty() ? 0 : 1 + rods.size();
        double pick = random.nextDouble() * (w + b + k);
        act(pick < w ? Act.BEATS : pick < w + b ? Act.BOLTS : Act.PLUCKS);
    }

    /** Badly hurt, or off the ground: either way they want saving. */
    private boolean needs(ServerPlayer p) {
        return !p.isPassenger() && grace.getOrDefault(p.getUUID(), 0) < tickCount && (failing(p) && up(p, 3) || up(p) > 40 && out(p.position()) < 30);
    }

    private @Nullable ServerPlayer saved(ServerLevel level) {
        return saves != null && level.getPlayerByUUID(saves) instanceof ServerPlayer p && Blows.fair(p) ? p : null;
    }

    private void stoops(ServerLevel level) {
        ServerPlayer p = saved(level);
        if (since == 1) sound(SoundEvents.PHANTOM_SWOOP, 4, 1.4f);
        if (since < LOCK) {
            if (p == null) {
                rests();
                return;
            }
            fly(p.position().add(0, 13, 0), 1.2, 20);
            return;
        }
        if (since == LOCK) {
            boolean air = p != null && up(p) > 10;
            aim = p == null ? home : air ? p.position() : ground(level, p.position());
            mark(level, Zone.disc(aim, 1.7), STOOP + 5 - LOCK);
            sound(SoundEvents.PHANTOM_SWOOP, 4, 0.9f);
            from = position();
        }
        if (since > STOOP) setPos(from.lerp(aim.add(0, 1.6, 0), Math.min(1, (since - STOOP) / 5.0)));
        if (since == STOOP + 5) {
            for (ServerPlayer q : level.players()) if (Blows.fair(q) && !q.isPassenger() && q.position().distanceTo(aim) < 2.4) {
                if (!failing(q)) hit(level, q, number("stoop", 1), false);
                if (!takes(level, q, "claws")) continue;
                saves = q.getUUID();
                act(Act.CARRIES);
                return;
            }
            sound(SoundEvents.GENERIC_EXPLODE.value(), 0.8f, 1.4f);
        }
        if (since >= STOOP + 40) rests();
    }

    /** Whoever falls is caught, always. */
    private boolean falls(ServerLevel level) {
        if (act() == Act.CATCHES || act() == Act.CHANGES || act() == Act.ENDS || act() == Act.LIFTS) return false;
        for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || p.isPassenger() || p.onGround() || p.isFallFlying() || p.getAbilities().flying) continue;
            double under = home.y - p.getY();
            if (under < 2.5 || under > 80 || out(p.position()) > 26 || p.getKnownMovement().y > -0.35 && p.getDeltaMovement().y > -0.35) continue;
            if (held != null || !joined(p) && begun) {
                // It only has the one pair of feet.
                p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, false, false));
                continue;
            }
            // Not one that jumped off to be rid of it a moment ago.
            if (grace.getOrDefault(p.getUUID(), 0) > tickCount) {
                p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, false, false));
                continue;
            }
            saves = p.getUUID();
            from = position();
            if (head != null) head.discard();
            head = null;
            lifts(0);
            sound(SoundEvents.PHANTOM_SWOOP, 4, 0.8f);
            act(Act.CATCHES);
            return true;
        }
        return false;
    }

    private void catches(ServerLevel level) {
        ServerPlayer p = saved(level);
        if (p == null || p.onGround()) {
            rests();
            return;
        }
        setPos(from.lerp(p.position().add(0, 1.5, 0), Math.min(1, since / 9.0)));
        face(p.position(), 40);
        if (since < 9) return;
        if (!takes(level, p, "claws")) {
            rests();
            return;
        }
        p.fallDistance = 0;
        act(form() == 0 ? Act.CARRIES : Act.DELIVERS);
        if (form() == 1) since = FETCH + 10;
    }

    /** Round once, and into the nest. */
    private void carrying(ServerLevel level) {
        int all = ticks("carries", 100);
        if (since == 1) {
            from = position();
            angle = Math.atan2(getZ() - home.z, getX() - home.x);
        }
        double t = since / (double) all, a = angle + t * Math.PI * 2;
        Vec3 path = on(a, 14 * (1 - Math.pow(t, 3)), 9 * Math.sin(Math.PI * Math.min(1, t * 0.8)) + 1.8);
        Vec3 was = position();
        setPos(from.lerp(path, ease(Math.min(1, t * 4))));
        if (position().subtract(was).horizontalDistance() > 0.05) turn(Zone.yaw(position().subtract(was)), 12);
        carries();
        if (since % 14 == 3) flaps();
        if (loosed(level)) {
            breaks();
            return;
        }
        if (since < all) return;
        ServerPlayer p = held.rider();
        lets();
        if (p != null) {
            Vec3 at = ground(level, on(a, 3, 0));
            p.teleportTo(at.x, at.y, at.z);
            grace.put(p.getUUID(), tickCount + ticks("grace", 400) / 2);
        }
        if (begun) settled = Math.min(settled, 30);
        rests();
    }

    private void breaks() {
        ServerPlayer p = held == null ? null : held.rider();
        if (p != null) grace.put(p.getUUID(), tickCount + ticks("grace", 400));
        from = position();
        double a = Math.atan2(getZ() - home.z, getX() - home.x);
        aim = on(a, 7.8, 0);
        rodded = frees = false;
        rider = 0;
        sound(SoundEvents.PHANTOM_HURT, 4, 0.5f);
        act(Act.STUNNED);
    }

    /** Both of them come down on the ledge, and it's the one that's hurt. */
    private void stunned(ServerLevel level) {
        if (since <= 10) {
            setPos(from.lerp(aim.add(0, 0.1, 0), since / 10.0));
            if (held != null) held.setPos(position().lerp(aim.lerp(home, 0.3), since / 10.0));
        }
        if (since == 10) {
            wet = tickCount + 120;
            ServerPlayer p = held == null ? null : held.rider();
            lets();
            if (p != null) {
                Vec3 at = ground(level, aim.lerp(home, 0.42));
                p.teleportTo(at.x, at.y, at.z);
            }
            sound(SoundEvents.GENERIC_EXPLODE.value(), 1.5f, 0.8f);
        }
        if (since >= 10 + ticks("stunned", 60)) rests();
    }

    private void beats(ServerLevel level, @Nullable ServerPlayer p) {
        if (since == 1) {
            boolean ring = p != null && out(p.position()) > 6.5 && random.nextInt(3) == 0;
            aim = p == null ? home : p.position();
            // From across the summit, so that the way out of it is off.
            way = aim.subtract(position()).multiply(1, 0, 1).normalize();
            if (random.nextInt(3) == 0) way = way.reverse();
            from = new Vec3(aim.x, home.y, aim.z).subtract(way.scale(15));
            wing = ring ? 1 : 0;
            mark(level, stripe(), BEAT);
            sound(SoundEvents.PHANTOM_FLAP, 4, 0.3f);
        }
        if (since < BEAT) {
            fly(wing == 1 ? home.add(0, 9, 0) : from.add(way.scale(2)).add(0, 4, 0), 1, 20);
            if (wing == 0 && since > 10) turn(Zone.yaw(way), 20);
        }
        if (since == BEAT) {
            Zone z = stripe();
            flaps();
            sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 3, 0.5f);
            for (ServerPlayer q : level.players()) if (Blows.fair(q) && !q.isPassenger() && z.holds(q) && hit(level, q, number("beat", 3), false)) Blows.push(q, wing == 1 ? q.position().subtract(home) : way, 1.5, 0.5);
            level.sendParticles(ParticleTypes.CLOUD, home.x, home.y + 0.6, home.z, 60, 7, 0.4, 7, 0.15);
            for (BlockPos b : List.copyOf(placed)) {
                if (!z.holds(Vec3.atBottomCenterOf(b), 0)) continue;
                level.destroyBlock(b, true, this);
                placed.remove(b);
            }
        }
        if (since >= BEAT + 16) rests();
    }

    private Zone stripe() {
        return wing == 1 ? Zone.ring(home, 6.5, 12).tall(2, 5) : Zone.lane(from, from.add(way.scale(30)), 5).tall(2, 5);
    }

    private void settles(ServerLevel level) {
        Vec3 over = home.add(0, form() == 0 ? 7.5 : CRAG + 1.6, 0);
        if (since < SETTLE) fly(over, form() == 0 ? 0.9 : 0.1, 6);
        if (since == 1) {
            mark(level, Zone.disc(home, NEST), SETTLE + delay);
            sound(SoundEvents.PARROT_AMBIENT, 4, 0.25f);
        }
        if (since == 20) sound(SoundEvents.PARROT_AMBIENT, 4, 0.2f);
        if (delay > 0 && since >= SETTLE - 2) {
            delay--;
            since--;
            return;
        }
        if (since < SETTLE) return;
        setPos(position().lerp(home.add(0, 1.2, 0), 0.5));
        if (since < SETTLE + 4) return;
        sound(SoundEvents.WOOL_FALL, 4, 0.3f);
        sound(SoundEvents.GENERIC_EXPLODE.value(), 1, 0.6f);
        for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || !joined(p) || !nested(p) || p.isPassenger()) continue;
            boolean last = p.getHealth() + p.getAbsorptionAmount() <= 16;
            if (!gently(level, p, number("settle", 6), 2) && !last) continue;
            Seat s = Seat.take(level, this, p, p.position(), last ? "pinned_long" : "pinned");
            if (s != null) pinned.add(s);
        }
        had = left();
        act(Act.TENDS);
    }

    private void tends(ServerLevel level) {
        setPos(home.add(0, 1.2, 0));
        for (Seat s : pinned) if (s.sat() > (s.kind().equals("pinned_long") ? 80 : 40)) {
            ServerPlayer p = s.drops();
            if (p == null) continue;
            // Out from under it, by the way they were facing.
            Vec3 off = p.position().subtract(home).multiply(1, 0, 1);
            off = off.length() < 0.1 ? new Vec3(1, 0, 0) : off.normalize();
            Vec3 at = ground(level, home.add(off.scale(4.6)));
            p.teleportTo(at.x, at.y, at.z);
        }
        pinned.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        if (since % 60 == 30) sound(SoundEvents.PARROT_AMBIENT, 2, 0.35f);
        if (since < ticks("tends", 180) && had - left() < number("tends_until", 0.05) || !pinned.isEmpty()) return;
        settled = ticks("settle_rest", 400);
        moves = 0;
        rests();
    }

    private void plucks(ServerLevel level) {
        if (since == 1) {
            had = left();
            rod = rods.stream().min(Comparator.comparingDouble(q -> q.distToCenterSqr(position()))).orElse(null);
            sound(SoundEvents.PARROT_AMBIENT, 3, 0.7f);
        }
        if (rod == null || !level.getBlockState(rod).is(BlockTags.LIGHTNING_RODS)) {
            rests();
            return;
        }
        Vec3 at = Vec3.atCenterOf(rod), off = at.subtract(home).multiply(1, 0, 1);
        off = off.length() < 0.1 ? new Vec3(1, 0, 0) : off.normalize();
        if (form() == 0) fly(at.add(off.scale(5)).add(0, 1.5, 0), 0.8, 30);
        face(at, 12);
        if ((had - left()) * pool() >= number("pluck_stops", 30)) {
            act(Act.FLINCHES);
            return;
        }
        if (since < PLUCK) return;
        ItemStack what = new ItemStack(level.getBlockState(rod).getBlock());
        level.setBlock(rod, Blocks.AIR.defaultBlockState(), 3);
        Vec3 over = home.add(off.scale(SUMMIT + 3));
        ItemEntity e = new ItemEntity(level, over.x, over.y + 1, over.z, what);
        e.setDeltaMovement(off.scale(0.2));
        level.addFreshEntity(e);
        sound(SoundEvents.COPPER_BREAK, 2, 1);
        rods.remove(rod);
        rests();
    }

    // ---- The change ----

    private void changes(ServerLevel level) {
        if (since < 30) fly(home.add(0, CRAG, 0), 1.2, 8);
        else setPos(home.add(0, CRAG, 0));
        if (since == 36) sound(SoundEvents.ENDER_DRAGON_GROWL, 4, 1.6f);
        if (since == 60) sound(SoundEvents.PHANTOM_FLAP, 4, 0.2f);
        if (since < CHANGE) return;
        form(1);
        bolts.clear();
        rests();
    }

    // ---- The covering ----

    private void covers(ServerLevel level, @Nullable ServerPlayer p) {
        fly(home.add(0, CRAG, 0), 0.5, 4);
        if (tickCount >= bare && lifted() != 0) lifts(0);
        if (p == null) return;
        face(p.position(), 2.5f);
        if (rest > 0) return;
        for (ServerPlayer q : fighters(level)) if (needs(q)) {
            saves = q.getUUID();
            act(Act.DELIVERS);
            return;
        }
        moves++;
        if (settled <= 0 && fighters(level).stream().anyMatch(this::nested)) {
            act(Act.SETTLES);
            return;
        }
        float to = Math.abs(Mth.wrapDegrees(Zone.yaw(p.position().subtract(position())) - getYRot()));
        double r = nested(p) ? 0 : to < 50 ? 4 : 0.5, g = nested(p) ? 0.5 : to > 40 ? 4 : 1.5, b = lit() >= 2 ? 2 : 1, k = rods.isEmpty() ? 0 : 0.5 + rods.size() * 0.7;
        double pick = random.nextDouble() * (r + g + b + k);
        act(pick < r ? Act.ROLLS : pick < r + g ? Act.GATHERS : pick < r + g + b ? Act.BOLTS : Act.PLUCKS);
    }

    private void rolls(ServerLevel level, @Nullable ServerPlayer p) {
        if (since < 16 && p != null) face(p.position(), 7);
        if (since == 1) sound(SoundEvents.PARROT_AMBIENT, 3, 0.4f);
        if (since == 16) {
            way = way();
            mark(level, roll(), ROLL - 16);
        }
        if (since == ROLL) {
            head = Prop.put(level, this, "head", home.add(way.scale(8.4)), 0, 2.4, 2);
            sound(SoundEvents.PHANTOM_BITE, 3, 0.5f);
            for (ServerPlayer q : level.players()) if (Blows.fair(q) && !q.isPassenger() && roll().holds(q) && hit(level, q, number("roll", 3), false)) Blows.push(q, home.subtract(q.position()), Math.min(1.5, 0.22 * out(q.position())), 0.25);
        }
        if (since < ROLL + 44) return;
        if (settled < 160 && fighters(level).stream().anyMatch(q -> nested(q) && !needs(q))) {
            head.discard();
            head = null;
            act(Act.SETTLES);
            return;
        }
        rests();
    }

    private Zone roll() {
        return Zone.lane(home.add(way.scale(3.5)), home.add(way.scale(11)), 3.8);
    }

    private void gathers(ServerLevel level) {
        if (since == 1) {
            List<ServerPlayer> all = fighters(level);
            boolean both = all.size() > 1 && random.nextBoolean() || random.nextInt(4) == 0;
            ServerPlayer p = foe(level);
            Vec3 left = Vec3.directionFromRotation(0, getYRot() - 90);
            boolean isLeft = p != null && p.position().subtract(home).dot(left) > 0;
            wing = both ? 3 : isLeft ? 1 : 2;
            way = isLeft ? left : left.reverse();
            lifts(wing);
            bare = tickCount + (both ? BOTH : GATHER) + 80;
            if (both) mark(level, Zone.ring(home, NEST, 11.5), BOTH);
            else mark(level, Zone.fan(home, Zone.yaw(way), 11.5, 90), GATHER);
            sound(SoundEvents.PHANTOM_FLAP, 4, 0.3f);
        }
        int at = wing == 3 ? BOTH : GATHER;
        if (since == at) {
            flaps();
            sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 2, 0.4f);
            Zone z = wing == 3 ? Zone.ring(home, NEST, 11.5) : Zone.fan(home, Zone.yaw(way), 11.5, 90);
            for (ServerPlayer q : level.players()) if (Blows.fair(q) && !q.isPassenger() && z.holds(q) && !nested(q) && hit(level, q, number(wing == 3 ? "gather_both" : "gather", wing == 3 ? 4 : 3), false)) Blows.push(q, home.subtract(q.position()), Math.min(1.5, 0.2 * out(q.position())), 0.35);
        }
        if (since >= at + 20) rests();
    }

    private void delivers(ServerLevel level) {
        ServerPlayer p = held != null ? held.rider() : saved(level);
        if (since <= FETCH) {
            if (since == 1) sound(SoundEvents.PHANTOM_SWOOP, 4, 0.5f);
            if (since == 14) sound(SoundEvents.PHANTOM_SWOOP, 4, 0.8f);
            if (since == 27) sound(SoundEvents.PHANTOM_SWOOP, 4, 1.2f);
            // An apple calls it off, or both feet on the ground.
            if (p == null || !needs(p) && since > 4) {
                rests();
                return;
            }
            if (since % 10 == 1) mark(level, Zone.ring(ground(level, p.position()), 1.4, 1.9), 12);
            from = position();
            return;
        }
        if (since <= FETCH + 10) {
            if (p == null) {
                rests();
                return;
            }
            setPos(from.lerp(p.position().add(0, 1.8, 0), (since - FETCH) / 10.0));
            face(p.position(), 30);
            if (since == FETCH + 10 && !takes(level, p, "claws")) rests();
            if (since == FETCH + 10) from = position();
            return;
        }
        if (since == FETCH + 11) from = position();
        double t = (since - FETCH - 10) / (double) CLIMB;
        angle += 0.03;
        setPos(from.lerp(on(angle, 6, 22 * t + 2), ease(Math.min(1, t * 5))));
        turn((float) Math.toDegrees(angle), 8);
        carries();
        wet = tickCount + 120;
        if (since % 14 == 3) flaps();
        if (loosed(level)) {
            breaks();
            return;
        }
        if (t < 1) return;
        // Safe, whether they like it or not.
        lets();
        if (p != null) {
            Vec3 at = null;
            for (int k = 0; k < 16 && at == null; k++) {
                Vec3 q = on(k * 0.8, 17, -HIGH + 4), g = ground(level, q);
                if (g.y < q.y) at = g;
            }
            if (at == null) at = home.add(0, 0, 7);
            p.teleportTo(at.x, at.y, at.z);
            p.fallDistance = 0;
            grace.put(p.getUUID(), tickCount + ticks("grace", 400));
            p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.ziz.safe"), true);
            leave(p);
        }
        rests();
    }

    // ---- The end ----

    private void ends(ServerLevel level) {
        if (since == 1) {
            if (head != null) head.discard();
            head = null;
            lifts(0);
            bolts.clear();
            from = position();
            ServerPlayer p = fighters(level).stream().filter(q -> up(q, 2)).min(Comparator.comparingDouble(q -> q.getHealth())).orElse(null);
            if (p != null) takes(level, p, "last");
        }
        ServerPlayer p = held == null ? null : held.rider();
        if (since < 50) {
            // One last time, and slowly.
            Vec3 to = p == null ? home.add(0, 4, 0) : p.position().add(0, 1.6, 0);
            setPos(position().lerp(since < 25 ? to : home.add(0, 3, 0), 0.12));
            if (since > 25 && held != null) held.setPos(held.position().lerp(home.add(0, 0.4, 3), 0.15));
        } else setPos(position().lerp(home.add(0, 1.2, 0), 0.2));
        if (since == 50) {
            lets();
            if (p != null) {
                Vec3 at = ground(level, home.add(0, 0, 3));
                p.teleportTo(at.x, at.y, at.z);
            }
        }
        if (since == 70) sound(SoundEvents.BREEZE_INHALE, 3, 0.3f);
        if (since < END) return;
        // What's left of it is still an umbrella.
        BlockPos o = BlockPos.containing(home);
        for (int k = 0; k <= 24; k++) {
            double t = k / 24.0;
            int x = (int) Math.round(-9 + 15 * t), y = (int) Math.round(7 * Math.sin(Math.PI * (0.08 + 0.8 * t)));
            for (int z = -4; z <= 4; z++) {
                BlockPos q = o.offset(x, y - Math.abs(z) / 3, z);
                if (level.getBlockState(q).isAir()) level.setBlock(q, (z + 4) % 3 == 0 ? Blocks.BONE_BLOCK.defaultBlockState() : (z & 1) == 0 ? Blocks.WOOL.lightGray().defaultBlockState() : Blocks.WOOL.gray().defaultBlockState(), 2);
            }
        }
        spills(level, "chesed_palace", home.add(0, 1, 3), 2);
        kill(level);
    }

    // ---- When everybody has gone ----

    private void clears() {
        lets();
        for (Seat s : pinned) s.drops();
        pinned.clear();
        for (Prop p : shafts) p.discard();
        shafts.clear();
        for (Prop p : new Prop[] {eye, head}) if (p != null) p.discard();
        eye = head = null;
        bolts.clear();
    }

    @Override
    protected void alone(ServerLevel level) {
        clears();
        begun = false;
        strays.clear();
        fed.clear();
        grace.clear();
        entityData.set(FEATHERS, 3);
        super.alone(level);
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
        if (what.equals("BROODS")) return;
        begun = true;
        ServerPlayer p = foe(level);
        if (p != null) saves = p.getUUID();
        from = position();
        if (what.equals("STORM")) {
            entityData.set(FEATHERS, entityData.get(FEATHERS) & ~63 | 63 & ~(entityData.get(FEATHERS) >> 6));
            return;
        }
        if (what.equals("COVERING")) {
            form(1);
            setHealth(getMaxHealth() * 0.5f);
            setPos(home.add(0, CRAG, 0));
            rests();
            return;
        }
        if (what.equals("LANDS")) {
            setPos(home.add(0, 1.2, 0));
            had = left();
            act(Act.TENDS);
            return;
        }
        if (List.of("ROLLS", "GATHERS", "DELIVERS", "ENDS").contains(what) && form() == 0) form(1);
        if (form() == 1 && !what.equals("DELIVERS")) setPos(home.add(0, CRAG, 0));
        lifts(0);
        bare = 0;
        super.does(what);
    }

    public Vec3 homeAt() {
        return home;
    }

    public @Nullable Seat held() {
        return held;
    }

    /** How long since this act began. */
    public int since() {
        return since;
    }
}
