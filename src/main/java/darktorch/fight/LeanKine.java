package darktorch.fight;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Moon;
import darktorch.abyss.Yesod;
import darktorch.abyss.mob.Blows;
import darktorch.fight.Kine.Food;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import org.jspecify.annotations.Nullable;

/**
 * Pharaoh's granary (yesod-fights-2.md section 1), and the seven lean kine that come up to it. This is the yard and what's stored in it, and
 * the one mind the seven have between them; each of them is a {@link Kine}. Cut wheat while the Moon is bright, and pour it into the bins: in
 * the dark half a full bin keeps one of them busy for two minutes. They're never any fatter for it.
 */
public class LeanKine extends Fight<LeanKine.Act> {
    public enum Act { WAITS, PLENTY, WIND, LEAN, LIFTS, EATEN, RESTS, FED }

    public static final int BINS = 7, HOLDS = 60, YARD = 25, FIELD = 18, RING = 15, WIND = 100, LIFTS = 60;
    static final int LANE = 7, SEAL = 300;
    private static final int LAST_QUARTER = 2, NINE = Moon.PHASE * 3, NEW = Moon.PHASE * 2, END = Moon.PHASE * 4;
    private static final String FAT = "darktorch_fat", THIN = "darktorch_thin";

    /** A beehive of a bin: what's in it, whether its door's sealed, and who has its head in it. */
    final class Bin {
        final int index;
        final Vec3 middle, door;
        int sheaves, seal;
        @Nullable Kine at;
        @Nullable Prop body;

        Bin(int index) {
            this.index = index;
            Vec3 way = new Vec3(Math.sin(index * Math.PI * 2 / BINS), 0, Math.cos(index * Math.PI * 2 / BINS));
            middle = home.add(Math.round(way.x * RING), 0, Math.round(way.z * RING));
            door = middle.subtract(way.scale(2.9));
        }
    }

    private final List<Bin> bins = new ArrayList<>();
    final List<Kine> kine = new ArrayList<>();
    private final Map<BlockPos, Integer> placed = new HashMap<>();
    private final Map<UUID, Integer> turnsOn = new HashMap<>();
    private int plenty = NINE, clock, came, dead, blows, blowsCd, line, lineCd, moon, backs;
    private boolean returned;
    private int[] waits = {};

    public LeanKine(EntityType<? extends LeanKine> type, Level level) {
        super(type, level, "lean_kine", Act.class, BossEvent.BossBarColor.YELLOW);
        setNoGravity(true);
        noPhysics = true;
        setInvisible(true);
        setPermanentlyInvulnerable(true);
    }

    @Override
    protected String song() {
        return "lean_kine";
    }

    @Override
    protected int music() {
        return switch (act()) {
            case PLENTY -> 1;
            case LEAN -> 2;
            case EATEN -> 3;
            default -> MusicDirector.SILENT;
        };
    }

    @Override
    protected int colour() {
        return 0xE8D8A8;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    // ---- The yard ----

    private static final class Yard {
        static final Arena ALL = yard();
    }

    private static BlockState violet(int x, int y, int z) {
        int k = Math.floorMod(x * 13 + z * 7 + y * 5, 7);
        return (k == 0 ? AbyssBlocks.POLISHED_VIOLET_ROCK : AbyssBlocks.VIOLET_ROCK).get().defaultBlockState();
    }

    private static Arena yard() {
        Arena a = new Arena();
        int far = YARD + 1;
        for (int x = -far; x <= far; x++) for (int z = -far; z <= far; z++) {
            double r = Math.hypot(x, z);
            if (r > YARD + 0.5) continue;
            for (int y = 0; y <= 9; y++) a.set(x, y, z, Blocks.AIR);
            int deep = 2 + (int) ((1 - r / YARD) * 5);
            for (int y = -deep; y < 0; y++) a.set(x, y, z, violet(x, y, z));
            if (r < 11.5) a.set(x, -1, z, r > 10.4 ? AbyssBlocks.VIOLET_BRICKS.get() : whitewash());
            if (r > FIELD && r < YARD - 0.5 && !(z < 0 && Math.abs(x) < 4)) {
                a.set(x, -1, z, AbyssBlocks.VIOLET_SILT.get());
                if (Math.floorMod(x * 31 + z * 17 + x * z, 10) < 7) a.set(x, 0, z, FightMobs.STANDING_WHEAT.get());
            }
        }
        // The picture under the chaff: seven that are wide, and seven that are narrow.
        for (int k = 0; k < BINS; k++) {
            int x = k * 2 - 6;
            a.set(x, -1, -2, Blocks.SMOOTH_SANDSTONE).set(x, -1, -3, Blocks.SMOOTH_SANDSTONE).set(x, -1, 2, Blocks.CONCRETE.black());
        }
        // The drove stair, down toward the tide.
        for (int s = 0; s < 16; s++) for (int x = -3; x <= 3; x++) {
            int z = -YARD - s, y = -1 - s;
            for (int d = 0; d < 3; d++) a.set(x, y - d, z, Math.abs(x) == 3 ? AbyssBlocks.POLISHED_VIOLET_ROCK.get().defaultBlockState() : violet(x, y - d, z));
            for (int d = 1; d < 8; d++) a.set(x, y + d, z, Blocks.AIR);
        }
        for (int k = 0; k < BINS; k++) {
            double t = k * Math.PI * 2 / BINS;
            int cx = (int) Math.round(Math.sin(t) * RING), cz = (int) Math.round(Math.cos(t) * RING);
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = 0; y <= 6; y++) {
                double d = Math.hypot(x, z), wide = 2.9 * Math.sqrt(Math.max(0, 1 - Math.pow(y / 7.0, 2.2)));
                if (d > wide) continue;
                // The slit is on the side of the yard, from the door up to the shoulder.
                double toward = -(x * Math.sin(t) + z * Math.cos(t)), off = Math.abs(x * Math.cos(t) - z * Math.sin(t));
                boolean slit = toward > 0.6 && off < 0.75 && y < 5;
                a.set(cx + x, y, cz + z, slit || d < 0.9 && y < 5 ? Blocks.AIR.defaultBlockState() : (y == 0 ? AbyssBlocks.VIOLET_BRICKS.get() : whitewash()).defaultBlockState());
            }
        }
        return a;
    }

    private static Block whitewash() {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(darktorch.DarkTorchMod.id("whitewash"));
    }

    @Override
    public Arena arena() {
        return Yard.ALL;
    }

    boolean inYard(Vec3 p, double more) {
        return home != null && Math.hypot(p.x - home.x, p.z - home.z) < YARD + more && p.y > home.y - 4 && p.y < home.y + 24;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return inYard(Vec3.atCenterOf(p), 1) && !level().getBlockState(p).is(FightMobs.STANDING_WHEAT.get());
    }

    /** They'll eat anything. */
    @Override
    protected boolean lets(BlockPos p) {
        placed.put(p.immutable(), 40);
        return true;
    }

    @Override
    protected List<Vec3> posts() {
        List<Vec3> out = new ArrayList<>();
        for (Bin b : bins()) out.add(new Vec3(b.middle.x, 2.9, b.middle.z));
        return out;
    }

    List<Bin> bins() {
        if (bins.isEmpty() && home != null) for (int k = 0; k < BINS; k++) bins.add(new Bin(k));
        return bins;
    }

    // ---- Sheaves ----

    /** Cut wheat is only good for the Moon it was cut under. */
    private int moon(ServerLevel level) {
        return moon == 0 ? moon = 1 + random.nextInt(1 << 30) : moon;
    }

    static ItemStack sheaf(int n, int moon) {
        ItemStack s = new ItemStack(FightMobs.SHEAF.get(), n);
        CompoundTag tag = new CompoundTag();
        tag.putInt("moon", moon);
        s.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return s;
    }

    static ItemStack sheafOf(LeanKine k, int n) {
        return sheaf(n, k.moon);
    }

    boolean good(ItemStack s) {
        return s.is(FightMobs.SHEAF.get()) && moon != 0 && s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr("moon", 0) == moon;
    }

    /** How many sheaves somebody has in their arms. */
    int carries(ServerPlayer p) {
        int n = 0;
        for (int k = 0; k < p.getInventory().getContainerSize(); k++) if (good(p.getInventory().getItem(k))) n += p.getInventory().getItem(k).getCount();
        return n;
    }

    /** Takes them, and returns how many there were. */
    int takes(ServerPlayer p, int most) {
        int n = 0;
        for (int k = 0; k < p.getInventory().getContainerSize() && n < most; k++) {
            ItemStack s = p.getInventory().getItem(k);
            if (!good(s)) continue;
            int some = Math.min(s.getCount(), most - n);
            s.shrink(some);
            n += some;
        }
        return n;
    }

    /** It has all blasted: what stands, and what's in anybody's arms. */
    private void chaff(ServerLevel level) {
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(home) < 80 * 80) {
            int n = takes(p, 10000);
            if (n > 0) level.playSound(null, p.blockPosition(), SoundEvents.CROP_BREAK, SoundSource.PLAYERS, 1, 0.5f);
        }
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, new AABB(home, home).inflate(YARD + 4), e -> good(e.getItem()))) e.discard();
        moon = 0;
    }

    private void blasts(ServerLevel level, int ring) {
        for (int x = -YARD; x <= YARD; x++) for (int z = -YARD; z <= YARD; z++) {
            BlockPos p = BlockPos.containing(home).offset(x, 0, z);
            if (Math.floorMod(x * 7 + z * 3, WIND - 30) != ring || !level.getBlockState(p).is(FightMobs.STANDING_WHEAT.get())) continue;
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            level.sendParticles(ParticleTypes.WHITE_ASH, p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0);
        }
    }

    // ---- The bins ----

    private void sets(ServerLevel level) {
        for (Bin b : bins()) {
            if (b.body == null || b.body.isRemoved()) b.body = Prop.put(level, this, "bin", b.door, Zone.yaw(home.subtract(b.middle)), 1.7, 1.6);
            b.body.state(b.seal > 0 ? 1 : 0);
        }
    }

    /** How full it is, seen through its slit. */
    private void shows(ServerLevel level, Bin b) {
        for (int y = 0; y < 5; y++) {
            BlockState is = y * HOLDS / 5 < b.sheaves ? Blocks.HAY_BLOCK.defaultBlockState() : Blocks.AIR.defaultBlockState();
            BlockPos p = BlockPos.containing(b.middle).above(y);
            if (level.getBlockState(p) != is) level.setBlock(p, is, 2);
        }
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (held > 0 || !Blows.fair(by)) return true;
        Bin b = null;
        for (Bin x : bins()) if (x.body == what) b = x;
        if (b == null || act() == Act.RESTS || act() == Act.FED) return true;
        ItemStack s = by.getMainHandItem();
        if (s.is(AbyssBlocks.MOONDEW.get()) && b.seal == 0 && b.at == null && act().ordinal() < Act.LIFTS.ordinal() && act() != Act.WAITS) {
            s.consume(1, by);
            b.seal = SEAL;
            sets(level);
            level.playSound(null, b.body.blockPosition(), SoundEvents.HONEY_BLOCK_PLACE, SoundSource.PLAYERS, 1, 1.3f);
            join(by);
            return true;
        }
        if (act() == Act.WAITS && carries(by) > 0 && !bright(level)) {
            by.sendOverlayMessage(Component.translatable("message.darktorch.lean_kine.dark"));
            return true;
        }
        int n = takes(by, HOLDS - b.sheaves);
        if (n == 0) return true;
        b.sheaves += n;
        shows(level, b);
        level.playSound(null, b.body.blockPosition(), SoundEvents.SAND_PLACE, SoundSource.PLAYERS, 1.2f, 0.7f);
        join(by);
        if (act() == Act.WAITS) begins(level);
        return true;
    }

    private static boolean bright(ServerLevel level) {
        if (level.dimension() != Abyss.LEVEL) return true;
        int p = Moon.phase(Yesod.time(level));
        return p == 7 || p < LAST_QUARTER;
    }

    @Override
    public void begins(ServerLevel level) {
        if (act() != Act.WAITS) return;
        plenty = NINE;
        if (level.dimension() == Abyss.LEVEL && bright(level)) {
            long t = Yesod.time(level);
            plenty = (Math.floorMod(LAST_QUARTER - Moon.phase(t), 8) - 1) * Moon.PHASE + Moon.left(t);
        }
        moon(level);
        act(Act.PLENTY);
        sound(SoundEvents.NOTE_BLOCK_HARP.value(), 2, 0.7f);
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        sets(level);
        eatsWhatsBuilt(level);
        blowsCd--;
        switch (act()) {
            case WAITS -> comesBack(level);
            case PLENTY -> {
                if (since % 1500 == 400) cow(level, home.add(0, -3, -YARD - 3), true);
                if (since % 20 == 0) laden(level);
                if (since >= plenty) act(Act.WIND);
            }
            case WIND -> {
                if (since == 1) level.playSound(null, home.x, home.y, home.z, SoundEvents.ELYTRA_FLYING, SoundSource.HOSTILE, 2, 0.5f);
                leans(level, 1);
                if (since < WIND - 30) blasts(level, since);
                if (since < WIND) return;
                clock = came = 0;
                act(Act.LEAN);
            }
            case LEAN, EATEN -> {
                herd(level);
                if (act() == Act.LEAN && kine.size() > 0 && (dead >= 3 || clock >= NEW) && line == 0) {
                    act(Act.LIFTS);
                    if (clock >= NEW) chaff(level);
                    for (Kine k : kine) k.lifts();
                }
            }
            case LIFTS -> {
                clock++;
                if (since < LIFTS) return;
                form(2);
                for (Bin b : bins()) b.seal = 0;
                lineCd = 200;
                act(Act.EATEN);
            }
            case RESTS -> {
                if (since % 20 == 0 && backs > 0 && --backs == 0) back(level);
            }
            case FED -> {
                if (since == 1) arena().slowly(level, BlockPos.containing(home), () -> {});
                if (since < 100) return;
                beaten(level);
                discard();
            }
        }
    }

    private void laden(ServerLevel level) {
        for (ServerPlayer p : fighters(level)) if (carries(p) > 20) p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 0, true, false, true));
    }

    /** Whatever's put down here, they eat it. */
    private void eatsWhatsBuilt(ServerLevel level) {
        placed.replaceAll((p, t) -> t - 1);
        placed.entrySet().removeIf(e -> {
            if (e.getValue() > 0) return false;
            if (!level.getBlockState(e.getKey()).isAir() && act().ordinal() >= Act.LEAN.ordinal() && act().ordinal() <= Act.EATEN.ordinal() && !kine.isEmpty()) level.destroyBlock(e.getKey(), false);
            return true;
        });
    }

    // ---- The seven ----

    private void herd(ServerLevel level) {
        clock++;
        kine.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        // One, and then two, and then four; and sooner if they go down fast.
        int due = waits.length > 0 ? waits.length : clock >= 1800 || dead >= 2 ? 7 : clock >= 800 || dead >= 1 ? 3 : 1;
        if (came < due && clock % 30 == 1) arrives(level);
        if (clock % 20 == 0) laden(level);
        if (dead + (waits.length > 0 ? BINS - waits.length : 0) >= BINS) {
            act(Act.FED);
            return;
        }
        if (clock >= END) {
            goesDown(level);
            return;
        }
        wind(level);
        if (form() == 2) line(level);
    }

    private void arrives(ServerLevel level) {
        int index = waits.length > 0 ? waits[came] & 15 : came;
        Kine k = Fights.place(level, FightMobs.KINE.get(), home.add(0, -12, -YARD - 11), 0);
        if (k == null) return;
        k.of(this, index);
        if (waits.length > 0) k.hurt((waits[came] >> 4) / 255f);
        kine.add(k);
        came++;
    }

    void died(Kine k) {
        dead++;
        for (Bin b : bins()) if (b.at == k) b.at = null;
        blows = 0;
    }

    /** What there is for one of them to eat that nobody else is eating: loose food first, then an open bin, a sealed one, a cow. */
    @Nullable Food food(ServerLevel level, Kine k) {
        Food best = null;
        double least = Double.MAX_VALUE;
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, new AABB(home, home).inflate(YARD, 5, YARD), e -> e.onGround() && (good(e.getItem()) || e.getItem().has(DataComponents.FOOD)))) {
            if (taken(e, k) || e.distanceToSqr(k) >= least) continue;
            least = e.distanceToSqr(k);
            best = new Food(e, null);
        }
        if (best != null) return best;
        for (int sealed = 0; sealed < 2; sealed++) {
            for (Bin b : bins()) if (b.sheaves > 0 && b.seal > 0 == (sealed == 1) && (b.at == null || b.at == k || b.at.isRemoved()) && b.door.distanceToSqr(k.position()) < least) {
                least = b.door.distanceToSqr(k.position());
                best = new Food(null, b);
            }
            if (best != null) return best;
        }
        for (Cow c : level.getEntitiesOfClass(Cow.class, new AABB(home, home).inflate(YARD, 5, YARD), c -> c.getPersistentData().getBooleanOr(FAT, false))) if (!taken(c, k) && c.distanceToSqr(k) < least) {
            least = c.distanceToSqr(k);
            best = new Food(c, null);
        }
        return best;
    }

    private boolean taken(net.minecraft.world.entity.Entity e, Kine by) {
        for (Kine k : kine) if (k != by && k.food() != null && k.food().loose() == e) return true;
        return false;
    }

    /** One sheaf out of a bin. */
    void eaten(ServerLevel level, Bin b) {
        b.sheaves = Math.max(0, b.sheaves - 1);
        shows(level, b);
    }

    /** How long a sheaf keeps one of them. */
    int sheafLasts(ServerLevel level) {
        return (int) (ticks("sheaf", 40) * Math.pow(0.75, Math.max(0, fighters(level).size() - 1)));
    }

    /** Whoever has the most to eat on them, then whoever struck last. */
    @Nullable ServerPlayer quarry(ServerLevel level, Kine k) {
        ServerPlayer best = null;
        int most = 0;
        for (ServerPlayer p : fighters(level)) if (carries(p) > most) {
            most = carries(p);
            best = p;
        }
        return best != null ? best : foe(level);
    }

    long hunting() {
        return kine.stream().filter(Kine::hunts).count();
    }

    /** One at a time; and once four of them hunt, a second from another side. */
    boolean may(Kine k, ServerPlayer p) {
        // Nobody starts anything new when they're about to line up.
        if (line > 0 || act() == Act.LIFTS || form() == 2 && lineCd <= 0 && hunting() >= 2) return false;
        int busy = 0;
        for (Kine o : kine) if (o != k && o.striking(p)) {
            busy++;
            Vec3 a = o.position().subtract(p.position()).multiply(1, 0, 1).normalize(), b = k.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            if (a.dot(b) > 0.5) return false;
        }
        if (busy > (hunting() >= 4 ? 1 : 0) || tickCount < turnsOn.getOrDefault(p.getUUID(), 0)) return false;
        turnsOn.put(p.getUUID(), tickCount + 16);
        return true;
    }

    /** Somebody else on the far side of them, who can lean in too. */
    @Nullable Kine across(Kine k, ServerPlayer p) {
        Vec3 a = k.position().subtract(p.position()).multiply(1, 0, 1).normalize();
        for (Kine o : kine) if (o != k && o.free() && o.distanceTo(p) < 5.5 && o.position().subtract(p.position()).multiply(1, 0, 1).normalize().dot(a) < -0.4) return o;
        return null;
    }

    /** The nearest one with its head in something. */
    @Nullable Kine calls(Kine k) {
        Kine best = null;
        for (Kine o : kine) if (o != k && o.feeds() && (best == null || o.distanceToSqr(k) < best.distanceToSqr(k))) best = o;
        return best;
    }

    // ---- The east wind ----

    /** Somebody shot one of them from the air while it ate. */
    void windUp() {
        if (blowsCd > 0) return;
        blows = 90;
        blowsCd = ticks("wind_rest", 500);
        sound(SoundEvents.BREEZE_IDLE_AIR, 3, 0.5f);
    }

    private void leans(ServerLevel level, int much) {
        for (int k = 0; k < 14 * much; k++) level.sendParticles(ParticleTypes.WHITE_ASH, home.x + 20, home.y + 1 + random.nextDouble() * 12, home.z + (random.nextDouble() - 0.5) * 50, 0, -1, -0.05, 0, 1.6);
    }

    private void wind(ServerLevel level) {
        if (blows <= 0) return;
        blows--;
        leans(level, 1);
        if (blows >= 60) return;
        for (ServerPlayer p : fighters(level)) if (up(p) > 14 && aloft(p)) {
            p.push(-0.12, 0, 0);
            Vec3 go = p.getDeltaMovement();
            p.setDeltaMovement(Math.max(go.x, -0.6), go.y, go.z);
            p.syncVelocity = true;
        }
    }

    // ---- The grazing line ----

    private double side = 1;
    private final List<Kine> row = new ArrayList<>();

    private static double depth(double x) {
        return Math.sqrt(Math.max(0, YARD * YARD - x * x)) - 2.5;
    }

    private void line(ServerLevel level) {
        lineCd--;
        if (line == 0) {
            if (lineCd > 0 || hunting() < 2 || kine.stream().anyMatch(k -> k.busy())) return;
            line = 1;
            side = -side;
            row.clear();
            for (Kine k : kine) if (k.free()) {
                row.add(k);
                double x = (k.index() - 3) * LANE;
                k.lines(home.add(x, 0, side * depth(x)), home.add(x, 0, -side * depth(x)));
            }
            sound(SoundEvents.COW_SOUNDS.values().iterator().next().ambientSound().value(), 3, 0.4f);
            return;
        }
        line++;
        row.removeIf(k -> k.isRemoved() || !k.isAlive() || !k.inLine());
        if (row.isEmpty() || line > 800) {
            for (Kine k : row) k.breaksLine();
            row.clear();
            line = 0;
            lineCd = ticks("line_rest", 800);
            return;
        }
        if (row.stream().allMatch(Kine::lined) || line == 240) for (Kine k : row) if (k.lined()) k.graze(level);
    }

    /** With a bin between them and where the line came from. */
    boolean sheltered(ServerPlayer p) {
        for (Bin b : bins()) if (Math.abs(b.middle.x - p.getX()) < 2.8 && (p.getZ() - b.middle.z) * -side > 0 && Math.abs(p.getZ() - b.middle.z) < 6.5) return true;
        return false;
    }

    /** Three blocks off the edge of the yard, never as far in as the bins. */
    void bites(ServerLevel level, Vec3 at) {
        double z0 = -side;
        int bitten = 0;
        for (int r = YARD + 1; r > FIELD + 1 && bitten < 3; r--) {
            boolean any = false;
            for (int x = -3; x <= 3; x++) for (int z = 0; z <= YARD; z++) {
                int wx = (int) Math.round(at.x - home.x) + x, wz = (int) (z * z0);
                if ((int) Math.round(Math.hypot(wx, wz)) != r) continue;
                for (int y = -8; y <= 0; y++) {
                    BlockPos p = BlockPos.containing(home).offset(wx, y, wz);
                    if (level.getBlockState(p).isAir()) continue;
                    if (y == -1) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(p)), p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 4, 0.3, 0.2, 0.3, 0.05);
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    any = true;
                }
            }
            if (any) bitten++;
        }
    }

    // ---- Cows ----

    static @Nullable Cow cow(ServerLevel level, Vec3 at, boolean fat) {
        Cow c = (fat ? FightMobs.FAT_KINE.get() : EntityTypes.COW).create(level, EntitySpawnReason.TRIGGERED);
        if (c == null) return null;
        c.snapTo(at.x, at.y, at.z, 0, 0);
        c.setPersistenceRequired();
        c.getPersistentData().putBoolean(fat ? FAT : THIN, true);
        if (!fat) c.getAttribute(Attributes.SCALE).setBaseValue(0.8);
        level.addFreshEntity(c);
        if (fat) c.getNavigation().moveTo(at.x, at.y + 3, at.z + 10, 1.1);
        return c;
    }

    // ---- How it ends ----

    /** At the first quarter whatever's left walks back into the tide. It comes once more, at the next last quarter, and never again. */
    private void goesDown(ServerLevel level) {
        List<Integer> left = new ArrayList<>();
        for (Kine k : kine) if (k.isAlive()) {
            // Only what fed keeps its wounds.
            left.add(k.index() | Math.max(1, Math.round((k.everFed() ? k.left() : 1) * 255)) << 4);
            k.leaves();
        }
        for (int k = came; k < BINS && waits.length == 0; k++) left.add(k | 255 << 4);
        kine.clear();
        if (returned || left.isEmpty()) {
            act(Act.FED);
            return;
        }
        waits = left.stream().mapToInt(Integer::intValue).toArray();
        long packed = 0;
        for (int w : waits) packed |= (long) Math.max(1, (w >> 4) * 15 / 255) << (w & 15) * 4;
        remember(level, "herd", packed);
        remember(level, "until", level.getGameTime() + Moon.PHASE * 4L);
        backs = Moon.PHASE * 4 / 20;
        act(Act.RESTS);
    }

    private void comesBack(ServerLevel level) {
        if (since % 40 != 5) return;
        long herd = recall(level, "herd");
        if (herd == 0) return;
        List<Integer> left = new ArrayList<>();
        for (int k = 0; k < BINS; k++) if ((herd >> k * 4 & 15) != 0) left.add(k | (int) (herd >> k * 4 & 15) * 17 << 4);
        waits = left.stream().mapToInt(Integer::intValue).toArray();
        backs = (int) Math.max(1, (recall(level, "until") - level.getGameTime()) / 20);
        act(Act.RESTS);
    }

    private void back(ServerLevel level) {
        if (level.getNearestPlayer(home.x, home.y, home.z, 48, false) instanceof ServerPlayer p && Blows.fair(p)) {
            returned = true;
            remember(level, "herd", 0);
            for (ServerPlayer q : level.players()) if (q.distanceToSqr(home) < 48 * 48) join(q);
            dead = came = 0;
            form(0);
            act(Act.WIND);
        } else backs = 5;
    }

    @Override
    protected void alone(ServerLevel level) {
        if (act() == Act.RESTS) return;
        for (Kine k : kine) k.discard();
        kine.clear();
        // An empty yard is only a yard again; what was stored is eaten.
        for (Bin b : bins()) {
            b.sheaves = b.seal = 0;
            b.at = null;
            shows(level, b);
        }
        dead = came = clock = line = 0;
        waits = new int[0];
        arena().slowly(level, BlockPos.containing(home), () -> {});
        super.alone(level);
    }

    @Override
    public void remove(RemovalReason reason) {
        for (Kine k : kine) if (!k.isRemoved()) k.discard();
        super.remove(reason);
    }

    @Override
    protected float shown() {
        if (act() == Act.PLENTY || act() == Act.WAITS || act() == Act.WIND) return bins().stream().mapToInt(b -> b.sheaves).sum() / (float) (BINS * HOLDS);
        int all = waits.length > 0 ? waits.length : BINS;
        return (all - came + (float) kine.stream().filter(net.minecraft.world.entity.LivingEntity::isAlive).mapToDouble(Kine::left).sum()) / all;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(level, source, amount);
    }

    static void register(IEventBus bus) {
        bus.addListener((net.neoforged.neoforge.event.level.block.BreakBlockEvent e) -> {
            if (!(e.getLevel() instanceof ServerLevel level) || !(e.getPlayer() instanceof ServerPlayer p) || !level.getBlockState(e.getPos()).is(FightMobs.STANDING_WHEAT.get())) return;
            for (Fight<?> f : new ArrayList<>(Arena.ABOUT)) if (f instanceof LeanKine k && !k.isRemoved() && k.level() == level && k.inYard(Vec3.atCenterOf(e.getPos()), 1)) {
                e.setCanceled(true);
                level.destroyBlock(e.getPos(), false);
                if (k.act() != Act.WAITS && k.act() != Act.PLENTY) return;
                ItemStack s = sheaf(1, k.moon(level));
                if (!p.getInventory().add(s)) p.drop(s, false, net.minecraft.util.Prediction.SERVER_ONLY);
                level.playSound(null, e.getPos(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.3f, 0.7f);
                return;
            }
        });
        // Feed a thin one and she fattens.
        bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (!(e.getTarget() instanceof Cow c) || c.level().isClientSide() || !c.getPersistentData().getBooleanOr(THIN, false) || !e.getItemStack().is(Items.WHEAT)) return;
            e.getItemStack().consume(1, e.getEntity());
            c.getPersistentData().remove(THIN);
            c.getAttribute(Attributes.SCALE).setBaseValue(1);
            c.playSound(SoundEvents.GENERIC_EAT.value(), 1, 0.8f);
            e.setCanceled(true);
            e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        });
    }

    static void say(Kine k, SoundEvent what, float loud, float pitch) {
        k.level().playSound(null, k.getX(), k.getY() + 3, k.getZ(), what, SoundSource.HOSTILE, loud, pitch);
    }

    // ---- For the tests ----

    /** Straight to the lean years, with so much in each of so many bins. */
    public void lean(ServerLevel level, int full, int sheaves) {
        moon(level);
        for (Bin b : bins()) {
            b.sheaves = b.index < full ? sheaves : 0;
            shows(level, b);
        }
        for (Kine k : kine) k.discard();
        kine.clear();
        clock = came = 0;
        act(Act.LEAN);
    }

    public void empties() {
        for (Bin b : bins()) b.sheaves = 0;
    }

    public int stored(int bin) {
        return bins().get(bin).sheaves;
    }

    public List<Kine> herd() {
        return List.copyOf(kine);
    }

    public ItemStack cut(int n) {
        return sheaf(n, moon((ServerLevel) level()));
    }

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        switch (what) {
            case "HERD" -> {
                lean(level, 3, HOLDS);
                clock = 1800;
            }
            case "LINE" -> {
                form(2);
                act(Act.EATEN);
                lineCd = 0;
            }
            default -> {
                boolean mine = false;
                for (Act a : Act.values()) mine |= a.name().equals(what);
                if (mine) super.does(what);
                else for (Kine k : kine) k.does(what);
            }
        }
    }
}
