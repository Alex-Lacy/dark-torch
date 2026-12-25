package darktorch.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Moon;
import darktorch.abyss.MoonBlock;
import darktorch.abyss.Yesod;
import darktorch.abyss.kin.QuietBeasts;
import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Giant of the Great Mill (yesod-fights.md section 4): a windmill that stands up when it's struck, and at half its health a giant with
 * four hands. Its sails are the way up it. Cloth takes hold of whoever it sweeps, and where they let go is up to them: at the top, they drop
 * onto its cap, where its shaft is bare. When it's over an Enchanter may have done all this, if anybody's looking.
 */
public class MillGiant extends Fight<MillGiant.Act> {
    public enum Act { MILLS, RISES, STANDS, TURNS, CARRIES, POLES, CHAFFS, SITS, SHRUGS, WAKES, FLOURS, PALMS, MOWS, HANGS, STOPS, FALLS }

    /** The hill under it, when it's a mill. */
    public static final int MOUND = 2;
    public static final int RISE = 68, POLE = 19, CHAFF = 30, WIND = 100, SIT = 43, SAT = 123, UP = 148, SHRUG = 36, WAKE = 60, FLOUR = 31, PALM = 22, MOW = 41, SWEEP = 28, FALL = 120;
    private static final double ARM = 7.75, HIGH = 9.5, CAP = 20.4, ALONG = 5.2;

    private static final EntityDataAccessor<Float> ANGLE = SynchedEntityData.defineId(MillGiant.class, EntityDataSerializers.FLOAT), BOW = SynchedEntityData.defineId(MillGiant.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> CLOTH = SynchedEntityData.defineId(MillGiant.class, EntityDataSerializers.BOOLEAN), OPEN = SynchedEntityData.defineId(MillGiant.class, EntityDataSerializers.BOOLEAN);

    /** Its hands, in the order they pass somebody along. */
    private static final String[] HANDS = {"cloth", "sack", "brake", "free"};

    private final List<Prop> legs = new ArrayList<>();
    private final List<Seat> seats = new ArrayList<>();
    /** Whoever has been thrown, and comes down softly. */
    private final Map<UUID, Integer> soft = new HashMap<>();
    private final Map<UUID, Float> caught = new HashMap<>();
    private @Nullable Prop lance;
    private @Nullable Entity enchanter;
    private @Nullable Act last;
    private int rest, flips = -1, came;
    private boolean twice;
    private Vec3 aim = Vec3.ZERO;

    // ---- Client only ----
    public float angleO, bowO, angleNow, bowNow;

    public MillGiant(EntityType<? extends MillGiant> type, Level level) {
        super(type, level, "mill_giant", Act.class, BossEvent.BossBarColor.WHITE);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ANGLE, 45f).define(BOW, 0f).define(CLOTH, true).define(OPEN, true);
    }

    @Override
    protected String song() {
        return "mill_giant";
    }

    @Override
    protected int music() {
        return switch (act()) {
            case MILLS, WAKES, STOPS, FALLS -> MusicDirector.SILENT;
            default -> 1 + form();
        };
    }

    public float angle() {
        return entityData.get(ANGLE);
    }

    public float bow() {
        return entityData.get(BOW);
    }

    public boolean cloth() {
        return entityData.get(CLOTH);
    }

    /** Whether its shaft is bare. */
    public boolean open() {
        return entityData.get(OPEN);
    }

    private boolean low() {
        return act() == Act.MILLS || act() == Act.SITS && since >= SIT && since < SAT || act() == Act.FALLS;
    }

    @Override
    protected AABB makeBoundingBox(Vec3 at) {
        double from = legs != null && !low() ? HIGH - 0.5 : 0;
        return new AABB(at.x - 3.6, at.y + from, at.z - 3.6, at.x + 3.6, at.y + from + 10.5, at.z + 3.6);
    }

    // ---- The hill ----

    private static final class Hill {
        static final Arena ALL = hill();
    }

    private static Block of(String id) {
        return BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id(id));
    }

    private static Arena hill() {
        Arena a = new Arena();
        BlockState moon = AbyssBlocks.MOONSTONE.get().defaultBlockState().setValue(MoonBlock.LIES, Moon.BODY), rim = moon.setValue(MoonBlock.LIES, Moon.RIM);
        for (int x = -26; x <= 26; x++) for (int z = -26; z <= 26; z++) {
            double r = Math.hypot(x, z), edge = r + 1.4 * Math.sin(Math.atan2(z, x) * 5) + 0.8 * Math.sin(Math.atan2(z, x) * 13);
            if (edge > 25) continue;
            int deep = 2 + (int) (Math.pow(1 - edge / 25, 0.8) * 13);
            for (int y = 1; y <= deep; y++) a.set(x, -MOUND - y, z, r < 15.5 ? AbyssBlocks.VIOLET_ROCK.get().defaultBlockState() : edge > 22.5 ? rim : moon);
            if (r < 14 && Math.floorMod(x * 31 + z * 17 + x * z, 7) < 3) a.set(x, -MOUND - 1, z, AbyssBlocks.VIOLET_SILT.get());
            for (int y = -MOUND; y < 26; y++) a.set(x, y, z, Blocks.AIR);
            for (int up = 0; up < MOUND; up++) if (r < 6.6 - up * 1.1) a.set(x, up - MOUND, z, up == MOUND - 1 ? AbyssBlocks.VIOLET_BRICKS.get() : AbyssBlocks.VIOLET_ROCK.get());
        }
        // A granary, which is all there is to stand behind.
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = 0; y <= 6; y++) {
            double d = Math.hypot(x, z), wide = 2.9 * Math.sqrt(Math.max(0, 1 - Math.pow(y / 7.0, 2.2)));
            if (d <= wide) a.set(GRANARY[0] + x, y - MOUND, GRANARY[1] + z, d < 1.4 && y < 5 || x == 0 && z < 0 && y < 2 ? Blocks.AIR : y == 0 ? AbyssBlocks.VIOLET_BRICKS.get() : of("whitewash"));
        }
        // Books, on its step. Somebody has tried to burn them.
        a.set(GRANARY[0] - 1, -MOUND, GRANARY[1] - 3, Blocks.CHISELED_BOOKSHELF).set(GRANARY[0] + 1, -MOUND, GRANARY[1] - 3, Blocks.COAL_BLOCK).set(GRANARY[0] + 2, -MOUND, GRANARY[1] - 4, Blocks.CHISELED_BOOKSHELF);
        return a;
    }

    private static final int[] GRANARY = {10, 8};

    @Override
    public Arena arena() {
        return Hill.ALL;
    }

    private Vec3 granary() {
        return home.add(GRANARY[0], -MOUND, GRANARY[1]);
    }

    @Override
    protected boolean keeps(BlockPos p) {
        double r = Math.hypot(p.getX() + 0.5 - home.x, p.getZ() + 0.5 - home.z);
        return r < 25 && p.getY() > home.y - 18 && p.getY() < home.y + 24;
    }

    /** The height of the hill, so far from the middle of it. */
    private double floor(Vec3 at) {
        double r = Math.hypot(at.x - home.x, at.z - home.z);
        return home.y - MOUND * Math.clamp((r - 4.5) / 2.5, 0, 1);
    }

    private double flat() {
        return home.y - MOUND;
    }

    private void stays() {
        setPos(getX(), floor(position()), getZ());
    }

    // ---- Its sails ----

    private Vec3 side() {
        Vec3 f = way();
        return new Vec3(f.z, 0, -f.x);
    }

    private double lean() {
        return Math.toRadians((act() == Act.MOWS ? 72 : 24) * bow() + (form() > 0 ? 12 * (1 - bow()) : 0));
    }

    private double sinks() {
        return 71 * 2 / 16.0 * (act() == Act.MOWS ? 0.3 : 0.55) * bow() + (low() ? 71 / 8.0 : 0);
    }

    /** Where they go round. It leans, and lets itself down, to bring them to the ground: see the drawing of it, which does the same. */
    private Vec3 hub() {
        double l = lean();
        return position().add(0, HIGH - sinks() + 5.5 * Math.cos(l) - 6.1 * Math.sin(l), 0).add(way().scale(6.1 * Math.cos(l) + 5.5 * Math.sin(l)));
    }

    /** So far out along the arm that's at an angle: 0 is straight up, and it goes round to its left. */
    private Vec3 arm(double angle, double out) {
        double a = Math.toRadians(angle), l = lean();
        return hub().add(side().scale(Math.sin(a) * out)).add(new Vec3(0, Math.cos(l), 0).add(way().scale(Math.sin(l))).scale(Math.cos(a) * out));
    }

    /** How long a turn takes: they go by moonlight. */
    private float speed() {
        if (level().dimension() != Abyss.LEVEL) return 3;
        int p = Moon.phase(Yesod.time(level()));
        int off = Math.min(p, 8 - p);
        return 360f / (off <= 1 ? 100 : off == 2 ? 120 : 160);
    }

    private void spins(float by) {
        entityData.set(ANGLE, Mth.wrapDegrees(angle() + by));
    }

    private void bows(double to, double by) {
        double b = bow();
        entityData.set(BOW, (float) (b < to ? Math.min(to, b + by) : Math.max(to, b - by)));
    }

    // ---- What it takes ----

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (!(source.getEntity() instanceof ServerPlayer p)) return false;
        if (what == lance) return hurtServer(level, source, damage);
        damageCooldownTime = 0;
        shins = true;
        boolean took = hurtServer(level, source, damage);
        shins = false;
        return took;
    }

    private boolean shins;

    @Override
    protected double counts(DamageSource source) {
        if (act() == Act.STOPS || act() == Act.FALLS || act() == Act.WAKES) return 0;
        if (source.getEntity() instanceof ServerPlayer p && p.getVehicle() instanceof Seat s && s.kind().equals("cap") && open()) return 2;
        return shins ? 0.5 : 1;
    }

    @Override
    protected float floor() {
        return form() == 0 ? 0.5f : 0.002f;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean took = super.hurtServer(level, source, amount);
        if (act() == Act.MILLS && source.getEntity() instanceof ServerPlayer p && Blows.fair(p)) begins(level);
        return took;
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (what == lance && act() == Act.MILLS && Blows.fair(by)) {
            join(by);
            begins(level);
        }
        return true;
    }

    // ---- Each tick ----

    @Override
    public void begins(ServerLevel level) {
        // In the dark of the Moon it's only a mill.
        if (act() != Act.MILLS || level.dimension() == Abyss.LEVEL && Moon.phase(Yesod.time(level)) == Moon.NEW) return;
        if (lance != null) lance.discard();
        lance = null;
        act(Act.RISES);
        sound(SoundEvents.WOODEN_DOOR_OPEN, 3, 0.3f);
    }

    @Override
    public void tick() {
        if (level().isClientSide()) {
            angleO = angleNow;
            bowO = bowNow;
            angleNow = angle();
            bowNow = bow();
        }
        super.tick();
    }

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        stays();
        setBoundingBox(makeBoundingBox(position()));
        legs(level);
        falls(level);
        carries(level);
        cap(level);
        rest--;
        if (act() != Act.MILLS && act() != Act.RISES && act() != Act.STOPS && act() != Act.FALLS && act() != Act.WAKES && super.left() <= floor() + 0.002) {
            if (form() == 0) {
                form(1);
                act(Act.WAKES);
            } else act(Act.STOPS);
            letsGo(level);
            return;
        }
        switch (act()) {
            case MILLS -> {
                bows(0, 0.1);
                spins(level.dimension() == Abyss.LEVEL && Moon.phase(Yesod.time(level)) == Moon.NEW ? 0 : speed() * 0.5f);
                if (lance == null || lance.isRemoved()) lance = Prop.put(level, this, "lance", home.add(way().scale(7.4)).add(side().scale(2)).add(0, -MOUND, 0), getYRot(), 0.8, 2.6);
            }
            case RISES -> {
                if (since == 20 || since == 44) sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 3, 0.3f);
                spins(speed());
                if (since >= RISE) act(Act.STANDS);
            }
            case STANDS -> stands(level);
            case TURNS -> turns(level);
            case CARRIES -> {
                bows(0, 0.07);
                spins(speed());
                if (seats.isEmpty() && since > 10) rests(Act.STANDS);
            }
            case POLES -> poles(level);
            case CHAFFS -> chaffs(level);
            case SITS -> sits(level);
            case SHRUGS -> shrugs(level);
            case WAKES -> {
                bows(0, 0.1);
                if (since < 5) spins(speed());
                if (since == 1) sound(SoundEvents.COPPER_BULB_TURN_OFF, 3, 0.4f);
                if (since == 42) for (int k = 0; k < 4; k++) level.playSound(null, getX(), getY() + 14, getZ(), SoundEvents.WOODEN_DOOR_OPEN, SoundSource.HOSTILE, 3, 0.4f + k * 0.12f);
                if (since >= WAKE) rests(Act.STANDS);
            }
            case FLOURS -> flours(level);
            case PALMS -> palms(level);
            case MOWS -> mows(level);
            case HANGS -> {
                // Somebody's on the brake. Nothing turns, and its shaft is bare.
                bows(0, 0.1);
                if (since == 1) {
                    entityData.set(OPEN, true);
                    sound(SoundEvents.CHAIN_PLACE, 3, 0.5f);
                }
                if (since >= ticks("brake", 100)) {
                    letsGo(level);
                    rests(Act.STANDS);
                }
            }
            case STOPS -> stops(level);
            case FALLS -> {
                if (since == 50) sound(SoundEvents.GENERIC_EXPLODE.value(), 2, 0.4f);
                if (since < FALL) return;
                beaten(level);
                pays(level, 2);
                discard();
            }
        }
    }

    private void rests(Act to) {
        rest = ticks("rest", 26);
        act(to);
    }

    @Override
    protected void alone(ServerLevel level) {
        letsGo(level);
        entityData.set(OPEN, true);
        entityData.set(CLOTH, true);
        last = null;
        super.alone(level);
        turn(homeYaw);
    }

    @Override
    public void remove(RemovalReason reason) {
        for (Seat s : new ArrayList<>(seats)) s.drops();
        legs.forEach(Entity::discard);
        if (lance != null) lance.discard();
        if (enchanter != null) enchanter.discard();
        super.remove(reason);
    }

    private void legs(ServerLevel level) {
        if (low()) {
            legs.forEach(Entity::discard);
            legs.clear();
            return;
        }
        if (legs.isEmpty()) for (int k = 0; k < 4; k++) legs.add(Prop.put(level, this, "leg", position(), 0, 1.8, 5));
        for (int k = 0; k < 4; k++) {
            Vec3 at = position().add(side().scale(k < 2 ? 4.6 : -4.6)).add(way().scale(k % 2 == 0 ? 3.6 : -3.6));
            legs.get(k).setPos(at.x, at.y, at.z);
        }
    }

    // ---- Up on its legs ----

    private void stands(ServerLevel level) {
        bows(0, 0.06);
        spins(speed());
        if (!seats.isEmpty()) return;
        ServerPlayer p = foe(level);
        if (p == null) return;
        Vec3 off = p.position().subtract(position()).multiply(1, 0, 1);
        double far = off.length(), front = off.dot(way());
        boolean over = aloft(p) && p.getY() > flat() + 5;
        face(p.position(), 2.2f);
        if (far > 5.4 && !over) {
            Vec3 to = position().add(off.normalize().scale(number("walk", 0.1)));
            if (Math.hypot(to.x - home.x, to.z - home.z) < 9) setPos(to.x, getY(), to.z);
            if (since % 16 == 0) sound(SoundEvents.WOOD_STEP, 3, 0.4f);
        }
        if (rest > 0) return;
        boolean near = p.position().distanceTo(position().add(0, CAP, 0)) < 8;
        if (over && form() > 0 && near) begin(Act.PALMS, p);
        else if (over || far > 16) begin(last != Act.CHAFFS ? Act.CHAFFS : form() > 0 ? Act.FLOURS : Act.STANDS, p);
        else if (far < 4.4) begin(last == Act.SITS || random.nextBoolean() ? Act.POLES : Act.SITS, p);
        else if (front < -1) begin(Act.POLES, p);
        else if (form() > 0 && last != Act.MOWS && random.nextInt(3) == 0) begin(Act.MOWS, p);
        else if (form() > 0 && last != Act.FLOURS && random.nextInt(4) == 0) begin(Act.FLOURS, p);
        else if (far < 9 && front > far * 0.8) {
            entityData.set(CLOTH, form() == 0 && last == Act.TURNS ? !cloth() : random.nextInt(5) < 3);
            begin(Act.TURNS, p);
        }
    }

    private void begin(Act what, ServerPlayer p) {
        last = what;
        aim = p.position();
        act(what);
    }

    /** The ground its sails go over. */
    private Zone line() {
        return Zone.lane(new Vec3(getX(), flat(), getZ()).add(way().scale(ALONG)).add(side().scale(-7.5)), Zone.yaw(side()), 15, 3).tall(1, 3.4);
    }

    /** Cloth throws a solid shadow, and bare lattice a barred one. */
    private void shadow(ServerLevel level, boolean cloth, int ticks) {
        Zone all = line();
        if (cloth) mark(level, all, ticks);
        else for (int k = 0; k < 6; k++) mark(level, Zone.lane(all.at().add(side().scale(k * 2.5 + 0.4)), all.yaw(), 1.5, 3), ticks);
    }

    /** Its pole comes down, and that's the way it's facing now. Its sails lie along the ground in shadow, and then they come round. */
    private void turns(ServerLevel level) {
        int whole = Math.round(360 / speed());
        if (since < 8 && foe(level) != null) face(foe(level).position(), 5);
        if (since == 1) {
            // So that they're between one arm and the next when it bows.
            flips = form() > 0 && random.nextInt(2) == 0 ? SWEEP + 20 + random.nextInt(Math.max(1, whole - 60)) : -1;
        }
        if (since == 8) {
            sound(SoundEvents.ANVIL_LAND, 1.4f, 0.4f);
            // It comes to where they are, if they're a little too far or too near.
            shadow(level, cloth(), whole + SWEEP - 8);
        }
        if (since > 8 && since <= SWEEP) bows(1, 0.055);
        if (flips > 0 && since == flips - 16) {
            shadow(level, !cloth(), whole + SWEEP - since);
            sound(SoundEvents.WOOL_BREAK, 3, 0.5f);
        }
        if (flips > 0 && since == flips) entityData.set(CLOTH, !cloth());
        if (since < SWEEP) {
            if (since < 12) spins(-1);
            return;
        }
        spins(speed());
        int n = since - SWEEP;
        for (int k = 0; k < 4; k++) {
            double a = angle() + 90 * k;
            if (Math.cos(Math.toRadians(a)) > -0.6) continue;
            if (Math.abs(Mth.wrapDegrees(a - 180)) < speed() / 2) sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.4f);
            Vec3 tip = arm(a, ARM * 0.86);
            double x = tip.subtract(position()).dot(side());
            for (ServerPlayer p : level.players()) {
                if (!Blows.fair(p) || p.getVehicle() instanceof Seat || !line().holds(p)) continue;
                if (Math.abs(p.position().subtract(position()).dot(side()) - x) > 1.5) continue;
                if (cloth()) {
                    if (!hit(level, p, number("cloth", 2), false)) continue;
                    scoops(level, p, (float) a);
                } else if (hit(level, p, number("lattice", 5), true)) Blows.push(p, side(), 2.2, 0.3);
            }
        }
        if (!seats.isEmpty()) act(Act.CARRIES);
        else if (n >= whole) rests(Act.STANDS);
    }

    // ---- Up its sails ----

    private void scoops(ServerLevel level, ServerPlayer p, float a) {
        Seat s = Seat.take(level, this, p, arm(a, ARM * 0.86), "sail");
        if (s == null) return;
        seats.add(s);
        s.yRotO = 0;
        s.count = Math.round(Mth.wrapDegrees(a - angle()));
        s.until = 0;
        level.playSound(null, p.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.HOSTILE, 2, 0.5f);
    }

    /** Whoever it has hold of, and where it has got them to. */
    private void carries(ServerLevel level) {
        seats.removeIf(Entity::isRemoved);
        for (Seat s : List.copyOf(seats)) {
            ServerPlayer p = s.rider();
            if (p == null) continue;
            switch (s.kind()) {
                case "sail" -> {
                    double a = angle() + s.count;
                    Vec3 at = arm(a, ARM * 0.86).add(0, -0.9, 0);
                    s.setPos(at.x, at.y, at.z);
                    double gone = Mth.positiveModulo(a - 180, 360);
                    s.until = Math.max(s.until, gone > 300 && s.sat() < 20 ? 0 : (int) gone);
                    if (gone >= 90 && gone < 300 && form() > 0) {
                        hands(s, 0);
                        continue;
                    }
                    if (s.jumps() && gone >= 78 && gone < 330) {
                        s.drops();
                        // At the top there's its cap to come down on.
                        if (Math.abs(gone - 180) < 44) onto(level, p, true);
                        else soft.put(p.getUUID(), 0);
                    } else if (s.until >= 330) {
                        s.drops();
                        flung(level, p, side().scale(random.nextBoolean() ? 1 : -1).add(way()), number("fling", 3), 2.6, 0.7);
                    }
                }
                case "cap" -> {
                    Vec3 at = position().add(0, CAP, 0);
                    s.setPos(at.x, at.y, at.z);
                    if (s.jumps() && s.sat() > 10 && act() != Act.SHRUGS) {
                        s.drops();
                        soft.put(p.getUUID(), 0);
                        Blows.push(p, way(), 0.7, 0.3);
                    }
                }
                case "rope" -> {
                    Vec3 at = hand(2).add(0, -4.5, 0);
                    s.setPos(at.x, at.y, at.z);
                    if (s.jumps() && s.sat() > 10) {
                        s.drops();
                        soft.put(p.getUUID(), 200);
                    }
                }
                default -> {
                    int k = s.count;
                    Vec3 at = hand(k), was = s.position();
                    Vec3 to = s.until < 6 ? was.lerp(at, 1 / (6.0 - s.until)) : at;
                    s.setPos(to.x, to.y, to.z);
                    s.until++;
                    if (s.jumps() && s.until > 6) {
                        s.drops();
                        if (k == 1) {
                            // It lets go of them where it throws its sacks.
                            Vec3 by = granary().add(0, 0, -5);
                            p.teleportTo(by.x, by.y + 1, by.z);
                            soft.put(p.getUUID(), 60);
                        } else if (k == 2) {
                            Seat rope = Seat.take(level, this, p, at, "rope");
                            if (rope != null) seats.add(rope);
                            act(Act.HANGS);
                        } else soft.put(p.getUUID(), 0);
                        continue;
                    }
                    if (s.until < ticks("hand", 20)) continue;
                    s.kind(HANDS[(k + 1) % 4]);
                    if (++s.flown >= 4) {
                        s.drops();
                        flung(level, p, side().scale(-1).add(way().scale(0.5)), number("fling", 3), 2.2, 0.5);
                    } else hands(s, (k + 1) % 4);
                }
            }
        }
    }

    private void hands(Seat s, int k) {
        s.kind(HANDS[k]);
        s.count = k;
        s.until = 0;
        sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 2, 0.6f + k * 0.1f);
    }

    /** Where each of its hands is, near enough: two high in front and two low behind. */
    private Vec3 hand(int k) {
        return position().add(side().scale(k == 0 || k == 2 ? 9.4 : -9.4)).add(way().scale(k < 2 ? 5 : -2.5)).add(0, k < 2 ? 19 : 14, 0);
    }

    /** Down on its cap. */
    private void onto(ServerLevel level, ServerPlayer p, boolean bySail) {
        Seat s = Seat.take(level, this, p, position().add(0, CAP, 0), "cap");
        if (s == null) return;
        seats.add(s);
        came = bySail ? 0 : ticks("shrug_after", 160);
        level.playSound(null, p.blockPosition(), SoundEvents.WOOD_FALL, SoundSource.HOSTILE, 2, 0.5f);
        if (act() == Act.CARRIES) act(Act.STANDS);
    }

    /** Whoever flies up there or climbs is on it too, but it won't stand for that. */
    private void cap(ServerLevel level) {
        if (low() || act() == Act.STOPS || act() == Act.WAKES) return;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && joined(p) && !p.isPassenger() && soft.getOrDefault(p.getUUID(), -1) < 0) {
            Vec3 o = p.position().subtract(position().add(0, CAP, 0));
            if (o.horizontalDistance() < 3 && Math.abs(o.y) < 1.6 && bow() < 0.1) onto(level, p, false);
        }
        boolean on = seats.stream().anyMatch(s -> s.kind().equals("cap"));
        if (!on || act() != Act.STANDS) return;
        if (++came < ticks("shrug_after", 160)) return;
        came = 0;
        act(Act.SHRUGS);
    }

    private void shrugs(ServerLevel level) {
        spins(speed());
        if (since == 1 || since == 12) sound(SoundEvents.GRINDSTONE_USE, 3, 0.4f);
        if (since == SHRUG) {
            for (Seat s : List.copyOf(seats)) if (s.kind().equals("cap") && s.drops() instanceof ServerPlayer p) flung(level, p, Vec3.directionFromRotation(0, random.nextFloat() * 360), number("shrug", 2), 1.5, 0.5);
            entityData.set(OPEN, false);
        }
        if (since >= 60) rests(Act.STANDS);
    }

    private void flung(ServerLevel level, ServerPlayer p, Vec3 way, double hearts, double out, double up) {
        again();
        hit(level, p, hearts, false);
        soft.put(p.getUUID(), 200);
        Blows.push(p, way, out, up);
    }

    /** Whoever it throws comes down without breaking anything. Whoever lets go by themselves falls as far as they fall. */
    private void falls(ServerLevel level) {
        soft.entrySet().removeIf(e -> {
            ServerPlayer p = (ServerPlayer) level.getPlayerByUUID(e.getKey());
            if (p == null) return true;
            int left = e.getValue();
            if (left > 0) p.fallDistance = 0;
            e.setValue(left - 1);
            return left < -30 || p.onGround() && left < 190;
        });
    }

    private void letsGo(ServerLevel level) {
        for (Seat s : List.copyOf(seats)) if (s.drops() instanceof ServerPlayer p) soft.put(p.getUUID(), 200);
        seats.clear();
    }

    // ---- The rest of what it does ----

    private void poles(ServerLevel level) {
        bows(0, 0.06);
        spins(speed());
        Zone zone = Zone.fan(new Vec3(getX(), flat(), getZ()), getYRot() + 180, 8.5, 90);
        if (since == 2) sound(SoundEvents.WOODEN_DOOR_OPEN, 3, 0.3f);
        if (since == 3) mark(level, zone, POLE - 3);
        if (since == POLE) {
            strike(level, zone, number("pole", 3), true, 1.7, 0.35);
            sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.4f);
        }
        if (since >= 38) rests(Act.STANDS);
    }

    /** Everything in front of it is blown about for five seconds, but for what's behind the granary. */
    private void chaffs(ServerLevel level) {
        bows(0, 0.06);
        if (since < CHAFF && foe(level) != null) face(foe(level).position(), 3);
        spins(since < CHAFF ? speed() + since : 38);
        if (since == 1) sound(SoundEvents.ELYTRA_FLYING, 3, 0.6f);
        if (since == CHAFF / 2) mark(level, Zone.fan(new Vec3(getX(), flat(), getZ()), getYRot(), 30, 25), CHAFF / 2);
        if (since < CHAFF) return;
        Vec3 from = position().add(0, 12, 0);
        Zone cone = Zone.fan(position(), getYRot(), 30, 25).tall(6, 40);
        if (since % 2 == 0) for (int k = 0; k < 5; k++) {
            Vec3 at = position().add(way().scale(6 + random.nextDouble() * 22)).add(side().scale((random.nextDouble() - 0.5) * 16));
            level.sendParticles(ParticleTypes.WHITE_ASH, at.x, flat() + random.nextDouble() * 10, at.z, 6, 1, 1, 1, 0.1);
        }
        for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || p.isPassenger() || !cone.holds(p)) continue;
            if (level.clip(new ClipContext(from, p.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() != HitResult.Type.MISS) continue;
            Vec3 off = p.position().subtract(position()).multiply(1, 0, 1).normalize();
            Vec3 v = p.getDeltaMovement();
            double along = v.dot(off), want = number("wind", 0.15) * (p.isFallFlying() || aloft(p) ? 2.4 : 1);
            if (along < want) {
                p.push(off.scale(Math.min(0.09, want - along)));
                p.syncVelocity = true;
            }
            if (since % 10 == 0) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0, true, false, false));
        }
        for (Projectile a : level.getEntitiesOfClass(Projectile.class, getBoundingBox().inflate(28), cone::holds)) if (a.getOwner() instanceof Player) a.setDeltaMovement(a.getDeltaMovement().add(way().scale(0.16)));
        if (since >= CHAFF + WIND) rests(Act.STANDS);
    }

    private void sits(ServerLevel level) {
        bows(0, 0.06);
        Zone zone = Zone.lane(new Vec3(getX(), flat(), getZ()).add(way().scale(-5)), getYRot(), 10, 11).tall(1, 9);
        // So that no arm of it is straight down.
        if (since < SIT && Math.abs(Mth.positiveModulo(angle(), 90) - 45) > speed()) spins(speed());
        if (since == 3) {
            mark(level, zone, SIT - 3);
            sound(SoundEvents.WOODEN_DOOR_CLOSE, 3, 0.3f);
        }
        if (since == SIT) {
            for (ServerPlayer p : strike(level, zone, number("sit", 7), false, 0, 0)) {
                Vec3 off = p.position().subtract(position()).multiply(1, 0, 1), to = position().add((off.lengthSqr() < 0.1 ? way() : off.normalize()).scale(7.6));
                p.teleportTo(to.x, flat() + 0.1, to.z);
            }
            Blows.ripple(level, new Vec3(getX(), flat(), getZ()), 12, 0.5);
            sound(SoundEvents.GENERIC_EXPLODE.value(), 2, 0.5f);
            entityData.set(OPEN, true);
        }
        if (since == SAT) sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 3, 0.3f);
        if (since >= UP) rests(Act.STANDS);
    }

    private void flours(ServerLevel level) {
        bows(0, 0.06);
        spins(speed());
        if (since < 5 && foe(level) != null) aim = foe(level).position();
        Zone zone = Zone.disc(new Vec3(aim.x, flat(), aim.z), 2.6);
        if (since == 5) mark(level, zone, FLOUR - 5);
        if (since > 16 && since < FLOUR) {
            Vec3 at = hand(1).lerp(zone.at(), (since - 16) / (double) (FLOUR - 16));
            level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 4, 0.4, 0.4, 0.4, 0);
        }
        if (since == FLOUR) {
            strike(level, zone, number("flour", 4), true, 1, 0.3);
            level.sendParticles(ParticleTypes.CLOUD, aim.x, flat() + 0.6, aim.z, 90, 1.6, 0.5, 1.6, 0.08);
            level.playSound(null, aim.x, aim.y, aim.z, SoundEvents.WOOL_FALL, SoundSource.HOSTILE, 3, 0.5f);
        }
        if (since >= FLOUR + 20) rests(Act.STANDS);
    }

    private void palms(ServerLevel level) {
        bows(0, 0.06);
        spins(speed());
        if (since == 1) sound(SoundEvents.WOODEN_DOOR_OPEN, 3, 0.8f);
        ServerPlayer p = foe(level);
        if (p != null && since < PALM) level.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY(1.3), p.getZ(), 2, 0.4, 0.1, 0.4, 0);
        if (since == PALM) for (ServerPlayer q : fighters(level)) {
            if (q.isPassenger() || q.position().distanceTo(position().add(0, CAP, 0)) > 8.5 || !hit(level, q, number("palm", 2), false)) continue;
            Seat s = Seat.take(level, this, q, q.position(), HANDS[3]);
            if (s == null) continue;
            seats.add(s);
            hands(s, 3);
        }
        if (since >= PALM + 14) act(seats.isEmpty() ? Act.STANDS : Act.CARRIES);
    }

    /** It bows until its sails lie flat over the ground, and goes round twice. */
    private void mows(ServerLevel level) {
        int whole = Math.round(720 / speed() * 0.6f);
        Vec3 o = new Vec3(getX(), flat(), getZ());
        Zone zone = Zone.disc(o.add(way().scale(7.1)), 7.9).tall(0.5, 3);
        if (since < 6 && foe(level) != null) face(foe(level).position(), 6);
        if (since == 6) {
            mark(level, zone, MOW - 6 + whole);
            sound(SoundEvents.WOODEN_DOOR_CLOSE, 3, 0.3f);
        }
        if (since < MOW + whole) bows(1, 0.03);
        else bows(0, 0.05);
        if (since >= MOW && since < MOW + whole) {
            spins(speed() / 0.6f);
            if (since % 8 == 0) sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.35f);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && zone.holds(p) && p.position().subtract(position()).horizontalDistance() > 4.4 && hit(level, p, number("mow", 6), false)) Blows.push(p, p.position().subtract(position()), 1.6, 0.4);
        }
        if (since >= MOW + whole + 22) rests(Act.STANDS);
    }

    // ---- What it was all along ----

    /** Everything stops. Somebody coughs. He stands on the cap for three seconds, and if anybody has their eye on him then it was a giant. */
    private void stops(ServerLevel level) {
        bows(0, 0.05);
        Vec3 at = position().add(0, CAP, 0);
        if (since == 30) sound(SoundEvents.VILLAGER_NO, 1.4f, 0.7f);
        if (since == 36) {
            var e = QuietBeasts.ENCHANTER.get().create(level, EntitySpawnReason.TRIGGERED);
            if (e != null) {
                e.setNoAi(true);
                e.setNoGravity(true);
                e.setPermanentlyInvulnerable(true);
                e.snapTo(at.x, at.y, at.z, getYRot(), 0);
                level.addFreshEntity(e);
                enchanter = e;
            }
        }
        if (enchanter == null) return;
        if (since > 40 && since < 96) for (ServerPlayer p : fighters(level)) {
            Vec3 to = enchanter.getEyePosition().subtract(p.getEyePosition());
            twice |= to.length() < 64 && p.getLookAngle().dot(to.normalize()) > number("seen", 0.96);
        }
        if (since == 96 && enchanter instanceof net.minecraft.world.entity.LivingEntity e && twice) e.setXRot(60);
        if (since < 112) return;
        level.sendParticles(ParticleTypes.POOF, at.x, at.y + 1, at.z, 20, 0.3, 0.6, 0.3, 0.03);
        enchanter.discard();
        enchanter = null;
        if (twice) {
            act(Act.FALLS);
            return;
        }
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 8, getZ(), 3, 3, 4, 3, 0);
        sound(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 3, 0.8f);
        MILL.now(level, BlockPos.containing(getX(), flat(), getZ()));
        for (ServerPlayer p : level.players()) if (!level.noCollision(p) && p.distanceToSqr(this) < 200) p.teleportTo(p.getX() + 8, flat() + 0.1, p.getZ());
        beaten(level);
        pays(level, 1);
        discard();
    }

    private void pays(ServerLevel level, int times) {
        LootTable all = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, DarkTorchMod.id("chests/yesod_granary")));
        Vec3 at = new Vec3(getX(), flat() + 1, getZ()).add(way().scale(6));
        for (int k = 0; k < times; k++) for (var s : all.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, at).create(LootContextParamSets.CHEST)))
            level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, at.x, at.y, at.z, s));
    }

    private static final Arena MILL = mill();

    /** A mill, and nothing but a mill. */
    private static Arena mill() {
        Arena a = new Arena();
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) for (int y = 0; y <= 16; y++) {
            double d = Math.hypot(x, z), wide = y <= 10 ? 3.6 - y * 0.04 : 4.2 * (1 - (y - 11) / 6.0);
            if (d > wide) continue;
            boolean wall = d > wide - 1.1;
            a.set(x, y, z, z > 2 && x == 0 && y < 2 ? Blocks.AIR : y > 10 ? Blocks.DARK_OAK_PLANKS : wall ? Blocks.CALCITE : y == 6 ? Blocks.SPRUCE_PLANKS : Blocks.AIR);
        }
        a.set(0, 11, 4, Blocks.STRIPPED_SPRUCE_LOG).set(0, 11, 5, Blocks.STRIPPED_SPRUCE_LOG);
        for (int k = 0; k < 4; k++) {
            int[] w = {k == 0 ? 1 : k == 2 ? -1 : 0, k == 1 ? 1 : k == 3 ? -1 : 0};
            for (int t = 1; t <= 9; t++) {
                a.set(w[0] * t, 11 + w[1] * t, 5, Blocks.SPRUCE_FENCE);
                if (t > 2) a.set(w[0] * t - w[1], 11 + w[1] * t + w[0], 5, Blocks.WOOL.white());
            }
        }
        return a;
    }

    // ---- For the tests, and the film ----

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        if (lance != null) lance.discard();
        lance = null;
        if (what.equals("GIANT")) {
            form(1);
            setHealth(getMaxHealth() * 0.5f);
            act(Act.WAKES);
            return;
        }
        if (what.equals("CLOTH") || what.equals("LATTICE")) {
            entityData.set(CLOTH, what.equals("CLOTH"));
            act(Act.TURNS);
            return;
        }
        if (what.equals("CAP")) {
            ServerPlayer p = foe(level);
            act(Act.STANDS);
            if (p != null) onto(level, p, true);
            return;
        }
        ServerPlayer p = foe(level);
        if (p != null) aim = p.position();
        super.does(what);
    }

    public List<Seat> seats() {
        return seats;
    }

    /** Where to stand to be swept up. */
    public Vec3 swept() {
        return new Vec3(getX(), flat(), getZ()).add(way().scale(ALONG));
    }
}
