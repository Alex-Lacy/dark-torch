package darktorch.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.kin.MalkuthMobs;
import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Chained Dragon (malkuth-fights.md section 2): a king waist-deep in burning pitch with a serpent at each shoulder. It can't be killed, and
 * striking it only lets vermin out of the wound. It's beaten by being bound: hook a serpent's chain to a ring, have it lunge past the end of
 * it, and drive a stake through the links while it's down. Then the same for the king.
 */
public class ChainedDragon extends Fight<ChainedDragon.Act> {
    public enum Act { UNDER, RISES, RANGES, HEAVES, TAILS, WAKES, WADES, FISTS, RAKES, RETURNS, HAULS, HELD, BOUND }

    public static final int RISE = 100, HEAVE = 70, TAIL = 50, FIST = 40, RAKE = 50, BIND = 160;
    /** How far out each step begins, and how high it is. */
    static final int LAKE = 14, WIDE = 6;
    static final int[] HIGH = {3, 7, 11};
    static final double CHAIN = 20;

    private static final EntityDataAccessor<Integer> ARMS = SynchedEntityData.defineId(ChainedDragon.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SWELL = SynchedEntityData.defineId(ChainedDragon.class, EntityDataSerializers.FLOAT);

    private record Wound(int[] left, java.util.function.Supplier<Vec3> at) {}

    final DragonWorm[] worms = {new DragonWorm(this, 1), new DragonWorm(this, -1)};
    /** Whether the Golden Chain has been laid in the seal's groove. Until then its stakes don't move. */
    private boolean loose;
    private final List<Prop> seal = new ArrayList<>(), rings = new ArrayList<>();
    private final List<Wound> wounds = new ArrayList<>();
    private final List<Mob> vermin = new ArrayList<>();
    /** The stakes that are in, oldest first. */
    final List<DragonWorm> stakes = new ArrayList<>();
    private @Nullable Prop collar, gold, goldRing, links;
    private @Nullable UUID goldBy;
    private int rest, lift, side, blows, goldHeld, drives, lastDrive;
    private String last = "", before = "";
    private Vec3 aim = Vec3.ZERO;

    public ChainedDragon(EntityType<? extends ChainedDragon> type, Level level) {
        super(type, level, "chained_dragon", Act.class, BossEvent.BossBarColor.RED);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ARMS, 0).define(SWELL, 0f);
    }

    @Override
    protected String song() {
        return "chained_dragon";
    }

    @Override
    protected int music() {
        return switch (act()) {
            case UNDER, WAKES, BOUND -> MusicDirector.SILENT;
            default -> form() == 0 ? stakes.isEmpty() ? 1 : 2 : 3;
        };
    }

    /** What's left is how much of it isn't bound. */
    @Override
    protected float shown() {
        float bound = act() == Act.BOUND ? 1 : 0;
        for (DragonWorm w : stakes) bound += 1 - w.notch / 3f;
        return 1 - bound / 3;
    }

    /** Whether the arm on its left (1) or its right (-1) is up. */
    public boolean arm(int side) {
        return (entityData.get(ARMS) & (side > 0 ? 1 : 2)) != 0;
    }

    void arm(int side, boolean up) {
        int bit = side > 0 ? 1 : 2, was = entityData.get(ARMS);
        entityData.set(ARMS, up ? was | bit : was & ~bit);
    }

    /** How far the pitch has risen, in blocks. */
    public float swell() {
        return entityData.get(SWELL);
    }

    @Override
    protected AABB makeBoundingBox(Vec3 at) {
        return new AABB(at.x - 5, at.y - 4, at.z - 5, at.x + 5, at.y + (acts == null || act() == Act.UNDER ? -1 : act() == Act.HELD ? 10 : 20), at.z + 5);
    }

    // ---- The pit ----

    private static final class Pit {
        static final Arena ALL = pit();
    }

    private static Block of(String id) {
        return BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id(id));
    }

    private static final Direction[] OUT = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    /** A place by which side of the square it's on, how far along that, and how far out. */
    static Vec3 at(int side, double along, double out, double y) {
        Direction o = OUT[side], a = o.getClockWise();
        return new Vec3(o.getStepX() * out + a.getStepX() * along, y, o.getStepZ() * out + a.getStepZ() * along);
    }

    private static BlockPos block(int side, int along, int out, int y) {
        Direction o = OUT[side], a = o.getClockWise();
        return new BlockPos(o.getStepX() * out + a.getStepX() * along, y, o.getStepZ() * out + a.getStepZ() * along);
    }

    private static Arena pit() {
        Arena a = new Arena();
        Block brick = of("kingdomstone_bricks"), worn = of("cracked_kingdomstone_bricks"), smooth = of("polished_kingdomstone"), edge = of("chiseled_kingdomstone"), rock = of("kingdomstone"), pitch = of("burning_pitch");
        for (int x = -32; x <= 32; x++) for (int z = -32; z <= 32; z++) {
            int far = Math.max(Math.abs(x), Math.abs(z)), h = Math.floorMod(x * 734287 + z * 912271 + x * z * 31, 100);
            if (far <= LAKE) {
                a.set(x, -1, z, pitch).set(x, -2, z, pitch).set(x, -3, z, rock).set(x, -4, z, rock);
                for (int y = 0; y < 14; y++) a.set(x, y, z, Blocks.AIR);
                continue;
            }
            int k = (far - LAKE - 1) / WIDE, floor = HIGH[k] - 1, in = (far - LAKE - 1) % WIDE;
            // What was there already is the third step.
            if (k < 2) for (int y = floor + 1; y < 14; y++) a.set(x, y, z, Blocks.AIR);
            a.set(x, floor, z, in == 0 ? edge : h < 55 ? smooth : h < 80 ? brick : worn);
            for (int y = floor - 1; y >= floor - 8; y--) a.set(x, y, z, (floor - y) % 4 == 3 ? smooth : h % 7 == y % 3 ? worn : brick);
        }
        for (int s = 0; s < 4; s++) {
            stair(a, s, 0, LAKE + 1, 0, 3);
            for (int n = -10; n <= 10; n += 10) stair(a, s, n, LAKE + WIDE + 1, 3, 4);
            for (int n = -20; n <= 20; n += 10) stair(a, s, n, LAKE + 2 * WIDE + 1, 7, 4);
            // The last step has nowhere to go, so its niches are only holes in the wall.
            for (int n = -30; n <= 30; n += 10) for (int w = 0; w < 2; w++) for (int d = 1; d < 3; d++) for (int y = 0; y < 3; y++) a.blocks().put(block(s, n + w, LAKE + 3 * WIDE + d, 11 + y), Blocks.AIR.defaultBlockState());
            for (int k = 0; k < 3; k++) a.blocks().put(block(s, -2, LAKE + (k + 1) * WIDE, HIGH[k]), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        }
        return a;
    }

    /** Two wide, cut into the step above. */
    private static void stair(Arena a, int side, int along, int out, int from, int up) {
        for (int w = 0; w < 2; w++) for (int t = 0; t < up; t++) {
            a.blocks().put(block(side, along + w, out + t, from + t), of("kingdomstone_brick_stairs").defaultBlockState().setValue(StairBlock.FACING, OUT[side]));
            for (int y = from + t + 1; y < from + up + 1; y++) a.blocks().put(block(side, along + w, out + t, y), Blocks.AIR.defaultBlockState());
        }
    }

    @Override
    public Arena arena() {
        return Pit.ALL;
    }

    static double far(Vec3 off) {
        return Math.max(Math.abs(off.x), Math.abs(off.z));
    }

    @Override
    protected boolean keeps(BlockPos p) {
        Vec3 off = Vec3.atBottomCenterOf(p).subtract(home);
        return far(off) < 36 && off.y > -8 && off.y < 24;
    }

    /** Fire from anything held lights a cresset. */
    @Override
    protected boolean touched(ServerLevel level, ServerPlayer by, BlockPos p) {
        var s = level.getBlockState(p);
        if (!s.is(Blocks.CAMPFIRE) || s.getValue(CampfireBlock.LIT)) return false;
        var held = by.getMainHandItem();
        if (!held.is(net.minecraft.world.item.Items.FLINT_AND_STEEL) && !held.is(net.minecraft.world.item.Items.TORCH) && !held.is(net.minecraft.world.item.Items.SOUL_TORCH) && !held.is(net.minecraft.world.item.Items.FIRE_CHARGE)) return false;
        level.setBlock(p, s.setValue(CampfireBlock.LIT, true), 3);
        level.playSound(null, p, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1, 1);
        return true;
    }

    /** Which step a place is on: 0 to 2, -1 for the lake, 3 for out of it all. */
    int step(Vec3 at) {
        Vec3 off = at.subtract(home);
        double far = far(off);
        return far < LAKE + 0.5 ? -1 : far >= LAKE + 0.5 + 3 * WIDE || off.y > 24 ? 3 : (int) ((far - LAKE - 0.5) / WIDE);
    }

    /** The floor under a place, going by the steps and not by the blocks. */
    double floorAt(Vec3 at) {
        int k = step(at);
        return home.y + (k < 0 ? 0 : HIGH[Math.min(k, 2)]);
    }

    int side(Vec3 at) {
        Vec3 off = at.subtract(home);
        return Math.abs(off.x) > Math.abs(off.z) ? off.x > 0 ? 1 : 3 : off.z > 0 ? 2 : 0;
    }

    Vec3 place(int side, double along, double out, double y) {
        return home.add(at(side, along, out, y));
    }

    /** One side of one step. */
    Zone strip(int step, int side) {
        double in = LAKE + 0.5 + step * WIDE, half = in + WIDE;
        Vec3 a = at(side, 1, 0, 0), from = place(side, -half, in + WIDE / 2.0, HIGH[step]);
        return Zone.lane(from, Zone.yaw(at(side, 1, 0, 0).subtract(at(side, 0, 0, 0))), 2 * half, WIDE).tall(1.5, 3.4);
    }

    private void cressets(ServerLevel level, int step, boolean lit) {
        for (int s = 0; s < 4; s++) {
            BlockPos p = BlockPos.containing(home).offset(block(s, -2, LAKE + (step + 1) * WIDE, HIGH[step]));
            if (level.getBlockState(p).is(Blocks.CAMPFIRE)) level.setBlock(p, level.getBlockState(p).setValue(CampfireBlock.LIT, lit), 3);
        }
    }

    // ---- What's used ----

    /** The chain goes in the seal's groove, and comes back. Worn or held, it's the same. */
    private void lays(ServerLevel level, Prop what, ServerPlayer by) {
        var chain = darktorch.relic.Relics.GOLDEN_CHAIN.get();
        if (!by.isHolding(chain) && darktorch.relic.Relics.places(by).stream().noneMatch(s -> s.is(chain))) {
            level.playSound(null, what.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 1, 0.5f);
            by.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.chained_dragon.groove"));
            return;
        }
        loose = true;
        for (Prop s : seal) {
            s.state(1);
            level.sendParticles(ParticleTypes.WAX_ON, s.getX(), s.getY() + 0.5, s.getZ(), 12, 0.3, 0.5, 0.3, 0);
        }
        level.playSound(null, what.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 2, 0.5f);
        level.playSound(null, what.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 1.5f, 0.5f);
        by.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.chained_dragon.loose"));
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (!Blows.fair(by)) return false;
        join(by);
        switch (what.kind()) {
            case "seal" -> {
                if (!loose) {
                    lays(level, what, by);
                    return true;
                }
                if (held % 12 == 0) level.playSound(null, what.blockPosition(), SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1, 0.5f);
                if (held < ticks("draw", 40)) return false;
                level.playSound(null, what.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 2, 0.5f);
                seal.remove(what);
                what.discard();
                if (seal.isEmpty()) begins(level);
                return true;
            }
            case "end" -> {
                for (DragonWorm w : worms) if (w.end == what) return w.lifted(level, by);
                return true;
            }
            case "ring" -> {
                if (goldBy != null && goldBy.equals(by.getUUID())) {
                    if (what.count != 0) return true;
                    goldRing = what;
                    goldBy = null;
                    clinks(level, what.position());
                    return true;
                }
                for (DragonWorm w : worms) if (by.getUUID().equals(w.by)) {
                    w.hooked(what);
                    clinks(level, what.position());
                }
                return true;
            }
            case "collar" -> {
                if (held < 20) return false;
                goldBy = by.getUUID();
                gold = Prop.put(level, this, "gold", by.position(), 0, 0.3, 0.3);
                gold.ties(what);
                clinks(level, by.position());
                return true;
            }
            case "links" -> {
                drives(level, what, by);
                return true;
            }
            default -> {
                return true;
            }
        }
    }

    private void clinks(ServerLevel level, Vec3 at) {
        level.playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2, 0.6f);
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (!(source.getEntity() instanceof ServerPlayer p) || !Blows.fair(p) || source.is(net.minecraft.world.damagesource.DamageTypes.THORNS)) return false;
        if (act() == Act.UNDER) return false;
        join(p);
        switch (what.kind()) {
            case "links" -> {
                drives(level, what, p);
                return true;
            }
            case "stake" -> {
                for (DragonWorm w : worms) if (w.stake == what && w.notch > 0 && tickCount - lastDrive >= 10) {
                    lastDrive = tickCount;
                    w.notches(w.notch - 1);
                    level.playSound(null, what.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.4f, 0.8f);
                }
                return true;
            }
            case "worm", "neck" -> {
                for (DragonWorm w : worms) if (w.has(what)) w.struck(level, p);
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    /** A blow on the stake that's to go through the links. Three do it. */
    private void drives(ServerLevel level, Prop what, ServerPlayer by) {
        if (tickCount - lastDrive < ticks("drive", 16)) return;
        lastDrive = tickCount;
        level.playSound(null, what.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2, 0.6f + 0.15f * what.state());
        level.sendParticles(ParticleTypes.CRIT, what.getX(), what.getY() + 1, what.getZ(), 12, 0.3, 0.3, 0.3, 0.3);
        what.state(what.state() + 1);
        if (what.state() < 3) return;
        if (what == links) {
            act(Act.BOUND);
            return;
        }
        for (DragonWorm w : worms) if (w.links == what) {
            w.pinned(level);
            stakes.add(w);
        }
        if (stakes.size() == 2 && form() == 0) {
            form(1);
            act(Act.WAKES);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        // Nothing does it any harm.
        if (source.getEntity() instanceof ServerPlayer p && act() != Act.UNDER && tickCount % 4 == 0) level.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 0.7f, 0.5f);
        return false;
    }

    /** A wound, and what comes out of it. The last stake that went in rises a little. */
    void wound(ServerLevel level, java.util.function.Supplier<Vec3> at) {
        Vec3 v = at.get();
        level.playSound(null, v.x, v.y, v.z, SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 2, 0.5f);
        level.sendParticles(ParticleTypes.SQUID_INK, v.x, v.y, v.z, 20, 0.6, 0.6, 0.6, 0.05);
        if (wounds.size() >= 3) wounds.removeFirst();
        wounds.add(new Wound(new int[] {300}, at));
        if (lift <= 0 && !stakes.isEmpty()) {
            lift = ticks("lift", 200);
            DragonWorm w = stakes.getLast();
            w.notches(w.notch + 1);
        }
        if (act() == Act.RANGES) rest = Math.min(rest, 10);
        before = last = "";
        angry = true;
    }

    private boolean angry;

    private void pours(ServerLevel level) {
        vermin.removeIf(m -> m.isRemoved() || !m.isAlive());
        wounds.removeIf(w -> {
            int left = --w.left[0];
            if (left % 60 == 59 && vermin.size() < ticks("vermin", 12)) {
                int k = 4 - left / 60;
                Vec3 at = w.at.get();
                at = new Vec3(at.x, Math.max(at.y - 1, floorAt(at) + 0.2), at.z);
                EntityType<? extends Mob> what = k == 2 ? MalkuthMobs.TORCH_EATER.get() : k == 4 ? MalkuthMobs.SNUFFER.get() : MalkuthMobs.CINDER_MITE.get();
                Mob m = what.create(level, EntitySpawnReason.TRIGGERED);
                if (m != null && far(at.subtract(home)) > LAKE) {
                    m.snapTo(at.x, at.y, at.z, random.nextFloat() * 360, 0);
                    level.addFreshEntity(m);
                    vermin.add(m);
                    level.playSound(null, at.x, at.y, at.z, SoundEvents.SILVERFISH_AMBIENT, SoundSource.HOSTILE, 1.5f, 0.6f);
                }
            }
            return left <= 0;
        });
    }

    // ---- Each tick ----

    @Override
    public void begins(ServerLevel level) {
        if (act() != Act.UNDER) return;
        seal.forEach(Entity::discard);
        seal.clear();
        act(Act.RISES);
    }

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        setBoundingBox(makeBoundingBox(position()));
        lift--;
        things(level);
        smoke(level);
        if (act() != Act.UNDER && act() != Act.BOUND) {
            pours(level);
            boolean loose = act() != Act.RISES && act() != Act.WAKES;
            for (DragonWorm w : worms) w.tick(level, loose);
            for (int k : new int[] {1, 0}) if (worms[k].notch >= 3) worms[k].frees(level);
            golden(level);
        }
        entityData.set(SWELL, Math.max(0, act() == Act.HEAVES ? since < HEAVE ? since * 0.4f / HEAVE : since < HEAVE + 14 ? 5 : 5 - (since - HEAVE - 14) * 0.4f : swell() - 0.3f));
        switch (act()) {
            case UNDER -> {
                if (seal.isEmpty()) for (int k = -1; k <= 1; k++) seal.add(Prop.put(level, this, "seal", place(2, 6 + k * 2, LAKE + 2.5 * WIDE, HIGH[2]), 0, 0.8, 1.8));
                if (since % 50 == 0) level.sendParticles(ParticleTypes.LAVA, getX(), home.y + 0.5, getZ(), 6, 4, 0, 4, 0);
            }
            case RISES -> {
                if (since == 1) sound(SoundEvents.WARDEN_EMERGE, 4, 0.5f);
                // He brings some of the fire up with him. The other two steps are as dark as they were.
                if (since == 60) {
                    sound(SoundEvents.CHAIN_BREAK, 4, 0.4f);
                    cressets(level, 0, true);
                }
                if (since % 4 == 0) level.sendParticles(ParticleTypes.LAVA, getX(), home.y + 1, getZ(), 12, 5, 0.5, 5, 0);
                if (since >= RISE) rests();
            }
            case RANGES -> ranges(level);
            case HEAVES -> {
                if (since == 1) for (int s = 0; s < 4; s++) mark(level, strip(0, s), HEAVE);
                if (since == 1 || since == 30) sound(SoundEvents.LAVA_AMBIENT, 4, 0.4f);
                if (since >= HEAVE && since < HEAVE + 14) for (int s = 0; s < 4; s++) for (ServerPlayer p : level.players()) if (Blows.fair(p) && strip(0, s).holds(p) && hit(level, p, number("heave", 7), false)) p.igniteForSeconds(4);
                if (since == HEAVE) sound(SoundEvents.GENERIC_EXPLODE.value(), 3, 0.4f);
                if (since >= HEAVE + 30) rests();
            }
            case TAILS -> {
                Vec3 to = aim.subtract(home).multiply(1, 0, 1).normalize();
                Zone line = Zone.lane(home.add(to.scale(6)).add(0, HIGH[0], 0), Zone.yaw(to), 30, 6).tall(3, 8);
                if (since == 1) {
                    mark(level, new Zone(Zone.Kind.LANE, line.at().add(to.scale(8)), line.yaw(), 14, 6, 3, 8), TAIL);
                    sound(SoundEvents.LAVA_POP, 4, 0.3f);
                }
                if (since == TAIL) {
                    strike(level, line, number("tail", 6), false, 1.2, 0.4);
                    sound(SoundEvents.GENERIC_EXPLODE.value(), 3, 0.6f);
                }
                if (since >= TAIL + 24) rests();
            }
            case WAKES -> {
                if (since == 1) sound(SoundEvents.CHAIN_PLACE, 4, 0.4f);
                if (since >= 80) rests();
            }
            default -> king(level);
        }
    }

    private void rests() {
        rest = ticks("rest", 40);
        act(Act.RANGES);
    }

    private static final String[] LOOSED = {"LUNGE", "SWEEP", "HEAVES", "TAILS", "TEST"};

    private void ranges(ServerLevel level) {
        glides(home, 0.35);
        ServerPlayer p = foe(level);
        if (p == null) return;
        face(p.position(), 1.6f);
        for (DragonWorm w : worms) if (w.busy()) return;
        if (--rest > 0) return;
        rest = ticks("rest", 40);
        if (form() > 0 && !stakes.isEmpty()) {
            boolean free = stakes.size() < 2;
            if (!free || random.nextBoolean()) {
                DragonWorm far = null;
                for (DragonWorm w : stakes) if (fighters(level).stream().noneMatch(q -> q.position().distanceTo(w.pin()) < 10)) far = w;
                if (far != null && !last.equals("HAUL") && random.nextInt(3) == 0) {
                    last = "HAUL";
                    haul = far;
                    act(Act.HAULS);
                    return;
                }
                last = "WADE";
                side = side(p.position());
                blows = 2 + random.nextInt(2);
                act(Act.WADES);
                return;
            }
        }
        List<DragonWorm> free = new ArrayList<>();
        for (DragonWorm w : worms) if (w.free()) free.add(w);
        int step = step(p.position());
        // One whose chain is hooked, or that has somebody's hand on its chain, is the one to be wary of.
        free.sort(java.util.Comparator.comparing((DragonWorm w) -> w.ring != null ? 0 : w.by != null ? 1 : 2).thenComparing(w -> w.head().distanceTo(p.position())));
        String what;
        if (aloft(p) && p.getY() > floorAt(p.position()) + 4 && !free.isEmpty()) what = "SNATCH";
        else if (angry) what = random.nextBoolean() && step == 0 || free.isEmpty() ? "HEAVES" : "SWEEP";
        else if (free.isEmpty()) what = random.nextBoolean() ? "HEAVES" : "TAILS";
        else {
            int roll = random.nextInt(free.getFirst().ring != null ? 8 : 14);
            what = roll < 7 ? "LUNGE" : roll < 8 ? "TEST" : roll < 10 ? "SWEEP" : roll < 12 ? step == 0 ? "HEAVES" : "TAILS" : step == 2 ? "SWEEP" : "TAILS";
        }
        angry = false;
        if (step == 2 && (what.equals("TAILS") || what.equals("HEAVES"))) what = "LUNGE";
        if (what.equals(last) && what.equals(before) && !what.equals("LUNGE")) what = "LUNGE";
        if (step < 0 || step > 2) what = free.isEmpty() || !what.equals("SNATCH") ? "HEAVES" : what;
        before = last;
        last = what;
        does(level, what, p, free);
    }

    private void does(ServerLevel level, String what, ServerPlayer p, List<DragonWorm> free) {
        aim = p.position();
        switch (what) {
            case "HEAVES" -> act(Act.HEAVES);
            case "TAILS" -> act(Act.TAILS);
            default -> {
                if (free.isEmpty()) return;
                DragonWorm w = free.getFirst();
                switch (what) {
                    case "SWEEP" -> w.begins(DragonWorm.Does.SWEEPS, p);
                    case "SNATCH" -> w.begins(DragonWorm.Does.SNATCHES, p);
                    case "TEST" -> w.begins(DragonWorm.Does.TESTS, p);
                    default -> w.begins(DragonWorm.Does.REARS, p);
                }
            }
        }
    }

    private boolean glides(Vec3 to, double pace) {
        Vec3 left = to.subtract(position());
        if (left.length() <= pace) {
            setPos(to);
            return true;
        }
        Vec3 next = position().add(left.normalize().scale(pace));
        setPos(next);
        return false;
    }

    // ---- The king ----

    private @Nullable DragonWorm haul;

    /** Along the side he's leaning on, where somebody is. */
    private double along(Vec3 at) {
        Vec3 off = at.subtract(home), a = at(side, 1, 0, 0);
        return off.x * a.x + off.z * a.z;
    }

    private Vec3 leans() {
        return place(side, Math.clamp(along(aim), -7, 7), 7, 0);
    }

    private void king(ServerLevel level) {
        ServerPlayer p = foe(level);
        float out = Zone.yaw(at(side, 0, 1, 0));
        switch (act()) {
            case WADES -> {
                if (since == 1 && p != null) aim = p.position();
                turn(out, 4);
                boolean there = glides(leans(), 0.12);
                if (since % 20 == 0) sound(SoundEvents.LAVA_AMBIENT, 3, 0.4f);
                if (since == 30 && !stakes.isEmpty()) sound(SoundEvents.PHANTOM_BITE, 3, 0.5f);
                if (there && since > 40) act(blows > 0 && random.nextInt(4) == 0 ? Act.RAKES : Act.FISTS);
            }
            case FISTS -> {
                turn(out, 4);
                if (p != null && since < FIST - 14 && side(p.position()) == side) aim = p.position();
                int step = Math.clamp(step(aim), 0, 1);
                double in = LAKE + 0.5 + (step + 0.5) * WIDE;
                Zone zone = Zone.disc(place(side, Math.clamp(along(aim), -in, in), in, HIGH[step]), 2.6).tall(1.5, 5);
                if (since == FIST - 14) mark(level, zone, 14);
                if (since < FIST - 14 && since % 3 == 0) mark(level, zone, 4);
                if (since == FIST) {
                    strike(level, zone, number("fists", 8), false, 1.2, 0.4);
                    Blows.ripple(level, zone.at(), 5, 0.6);
                    sound(SoundEvents.GENERIC_EXPLODE.value(), 3, 0.5f);
                }
                if (since == FIST + 4 && collar == null && gold == null) collar = Prop.put(level, this, "collar", place(side, along(position()), LAKE + 1.5, HIGH[0] + 1.2), out, 1.6, 1.6);
                if (since < FIST + ticks("fists_rest", 80)) return;
                if (--blows > 0) act(random.nextInt(3) == 0 ? Act.RAKES : Act.FISTS);
                else act(Act.RETURNS);
            }
            case RAKES -> {
                turn(out, 4);
                int step = Math.clamp(step(aim), 0, 1);
                double in = LAKE + 0.5 + (step + 0.5) * WIDE;
                Zone zone = Zone.lane(place(side, Math.clamp(along(aim), -8, 8) - 12, in, HIGH[step]), Zone.yaw(at(side, 1, 0, 0)), 24, WIDE).tall(1.5, 3.4);
                if (since == 1) mark(level, zone, RAKE);
                if (since == RAKE) {
                    strike(level, zone, number("rake", 4), true, 1.6, 0.3);
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3, 0.4f);
                }
                if (since < RAKE + 40) return;
                if (--blows > 0) act(Act.FISTS);
                else act(Act.RETURNS);
            }
            case RETURNS -> {
                if (collar != null && gold == null) {
                    collar.discard();
                    collar = null;
                }
                if (goldRing != null && since == 20) {
                    act(Act.HELD);
                    return;
                }
                if (glides(home, 0.2) && since > 20) {
                    drops();
                    rests();
                }
            }
            case HAULS -> {
                if (haul == null || !haul.is(DragonWorm.Does.PINNED)) {
                    rests();
                    return;
                }
                face(haul.pin(), 3);
                if (since % 20 == 1) level.playSound(null, haul.pin().x, haul.pin().y, haul.pin().z, SoundEvents.CHAIN_STEP, SoundSource.HOSTILE, 3, 0.4f);
                if (since < ticks("haul", 80)) return;
                haul.notches(haul.notch + 1);
                rests();
            }
            case HELD -> {
                // He's stopped short, and comes down on the side he was leaving.
                glides(place(side, 0, 9, 0), 1);
                turn(out, 8);
                if (since == 6) {
                    sound(SoundEvents.ANVIL_LAND, 4, 0.3f);
                    sound(SoundEvents.GENERIC_EXPLODE.value(), 3, 0.4f);
                    Blows.ripple(level, place(side, 0, LAKE + 3, HIGH[0]), 6, 0.5);
                    links = Prop.put(level, this, "links", place(side, 1.5, LAKE + 3.5, HIGH[0]), out, 1.8, 1.4);
                }
                if (since < ticks("held", 100) + 6) return;
                drops();
                act(Act.RETURNS);
            }
            case BOUND -> {
                for (DragonWorm w : worms) if (since == 1) w.sinks();
                if (since == 1) {
                    wounds.clear();
                    vermin.forEach(m -> {
                        level.sendParticles(ParticleTypes.LARGE_SMOKE, m.getX(), m.getY(0.5), m.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
                        m.discard();
                    });
                    sound(SoundEvents.CHAIN_PLACE, 4, 0.3f);
                    for (int k = 0; k < 3; k++) cressets(level, k, true);
                }
                if (since > 40) setPos(getX(), home.y - (since - 40) * 0.2, getZ());
                for (DragonWorm w : worms) w.pulled(level, since);
                if (since % 5 == 0) level.sendParticles(ParticleTypes.LAVA, getX(), home.y + 0.6, getZ(), 10, 4, 0.2, 4, 0);
                if (since < BIND) return;
                for (ServerPlayer q : fighters(level)) q.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.chained_dragon.bound", q.getDisplayName()).withStyle(net.minecraft.ChatFormatting.RED), true);
                sound(SoundEvents.IRON_DOOR_CLOSE, 4, 0.3f);
                beaten(level);
                spills(level, "malkuth_pit", place(side, 0, LAKE + 3, HIGH[0] + 1), 1);
                discard();
            }
            default -> act(Act.RETURNS);
        }
    }

    /** Lets go of the golden chain and everything to do with it. */
    private void drops() {
        for (Prop p : new Prop[] {collar, gold, links}) if (p != null) p.discard();
        collar = gold = links = goldRing = null;
        goldBy = null;
    }

    private void golden(ServerLevel level) {
        if (collar != null && gold != null) collar.setPos(position().add(way().scale(act() == Act.HELD ? 7 : 6)).add(0, act() == Act.HELD ? HIGH[0] + 1 : 9, 0));
        if (gold == null) return;
        if (goldRing != null) {
            gold.setPos(goldRing.position());
            return;
        }
        ServerPlayer p = goldBy == null ? null : (ServerPlayer) level.getPlayerByUUID(goldBy);
        if (p == null || !Blows.fair(p) || p.isShiftKeyDown() && ++goldHeld > 4 || p.position().distanceTo(collar.position()) > CHAIN + 4) {
            drops();
            return;
        }
        if (!p.isShiftKeyDown()) goldHeld = 0;
        gold.setPos(p.getX(), p.getY() + 0.8, p.getZ());
        burdens(p);
    }

    /** With a chain in their hands, nobody runs and nobody flies. */
    static void burdens(ServerPlayer p) {
        p.setSprinting(false);
        if (p.isFallFlying()) p.stopFallFlying();
        if (p.tickCount % 5 == 0) p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 10, 0, true, false, false));
    }

    // ---- The rest of the pit ----

    private void things(ServerLevel level) {
        rings.removeIf(Entity::isRemoved);
        if (rings.isEmpty()) for (int s = 0; s < 4; s++) for (int k = 0; k < 3; k++) {
            Prop r = Prop.put(level, this, "ring", place(s, 3, LAKE + 0.4 + (k + 1) * WIDE, HIGH[k] + 0.9), Zone.yaw(at(s, 0, 1, 0)), 0.9, 0.9);
            r.count = k;
            r.until = s;
            rings.add(r);
        }
    }

    /** Over the third step it's all smoke. */
    private void smoke(ServerLevel level) {
        if (act() == Act.UNDER || act() == Act.BOUND || tickCount % 10 != 0) return;
        for (ServerPlayer p : fighters(level)) {
            Vec3 off = p.position().subtract(home);
            if (far(off) > 40 || off.y < 20 || off.y > 50) continue;
            p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, true, false, false));
            p.setAirSupply(Math.max(-20, p.getAirSupply() - 50));
            if (p.getAirSupply() <= 0 && tickCount % 20 == 0) p.hurtServer(level, damageSources().drown(), 2);
        }
        for (int k = 0; k < 6; k++) level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, home.x + random.nextInt(60) - 30, home.y + 20 + random.nextInt(4), home.z + random.nextInt(60) - 30, 1, 0, 0, 0, 0.01);
    }

    List<Prop> rings() {
        return rings;
    }

    @Override
    protected void alone(ServerLevel level) {
        clears();
        for (int k = 0; k < 3; k++) cressets(level, k, false);
        super.alone(level);
    }

    private void clears() {
        for (DragonWorm w : worms) w.clears();
        stakes.clear();
        wounds.clear();
        vermin.forEach(Entity::discard);
        vermin.clear();
        drops();
        entityData.set(ARMS, 0);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) {
            clears();
            rings.forEach(Entity::discard);
            seal.forEach(Entity::discard);
        }
        super.remove(reason);
    }

    // ---- For the tests, and the film ----

    /** Those still in the seal. */
    public List<Prop> stakes() {
        return seal;
    }

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        ServerPlayer p = foe(level);
        seal.forEach(Entity::discard);
        seal.clear();
        if (p != null) {
            aim = p.position();
            side = side(aim);
        }
        List<DragonWorm> free = new ArrayList<>();
        for (DragonWorm w : worms) if (w.free()) free.add(w);
        switch (what) {
            case "LUNGE", "SWEEP", "TEST", "SNATCH" -> {
                act(Act.RANGES);
                rest = 200;
                if (p != null) does(level, what, p, free);
            }
            case "PIN" -> {
                act(Act.RANGES);
                rest = 200;
                if (free.isEmpty() || p == null) return;
                DragonWorm w = free.getFirst();
                w.falls(level, p.position());
                w.pinned(level);
                stakes.add(w);
                if (stakes.size() == 2) {
                    form(1);
                    act(Act.WAKES);
                }
            }
            case "FISTS" -> {
                form(1);
                blows = 2;
                setPos(leans());
                act(Act.FISTS);
            }
            case "RAKES" -> {
                form(1);
                setPos(leans());
                act(Act.RAKES);
            }
            case "HELD" -> {
                form(1);
                drops();
                act(Act.HELD);
            }
            default -> super.does(what);
        }
    }

    public Vec3 stand(int step, double along) {
        return place(2, along, LAKE + 0.5 + (step + 0.5) * WIDE, HIGH[step]);
    }

    public Prop chain(int worm) {
        return worms[worm].end;
    }

    public @Nullable Prop links(int worm) {
        return worm < 0 ? links : worms[worm].links;
    }

    public @Nullable Prop stake(int worm) {
        return worms[worm].stake;
    }

    public @Nullable Prop ring(int side, int step) {
        for (Prop r : rings) if (r.until == side && r.count == step) return r;
        return null;
    }

    public @Nullable Prop collar() {
        return collar;
    }

    public int pinned() {
        return stakes.size();
    }

    public int notch(int worm) {
        return worms[worm].notch;
    }

    public int vermin() {
        return vermin.size();
    }

    public Prop head(int worm) {
        return worms[worm].prop();
    }

    /** The way a neck goes from his shoulder to its head: the same on the screen as in the fight. */
    public static Vec3 neck(Vec3 shoulder, Vec3 head, Vec3 face, double t) {
        double far = shoulder.distanceTo(head);
        Vec3 a = shoulder.add(0, Math.min(12, 3 + far * 0.3), 0), b = head.subtract(face.scale(Math.min(10, far * 0.3))).add(0, Math.min(6, 1 + far * 0.15), 0);
        double u = 1 - t;
        return shoulder.scale(u * u * u).add(a.scale(3 * u * u * t)).add(b.scale(3 * u * t * t)).add(head.scale(t * t * t));
    }

    /** Where the serpent on that side grows from, from where he stands. */
    public static Vec3 shoulder(float yaw, int side, boolean held) {
        Vec3 f = Vec3.directionFromRotation(0, yaw);
        return new Vec3(f.z, 0, -f.x).scale(side * 4.2).add(0, held ? 8 : 15, 0).add(f.scale(held ? 6 : -1));
    }
}
