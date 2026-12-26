package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.Blows;
import darktorch.boss.Routines;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Smith (gevurah-fights-2.md section 1). You pay for a blade, and he proves each one on you. A heavy stroke that meets his anvil or a
 * shard of the crucible's rim cracks it, and three cracks break it; then he forges the next against whatever has hurt him most. The last is
 * made of every one you broke.
 */
public class Smith extends Fight<Smith.Act> {
    public enum Act { WORKS, TAKES, PROVES, READS, GOES, HEATS, HAMMERS, QUENCHES, BACKHAND, UPSETS, RINGS, DRAUGHT, STRAIGHT, TAPS, CUTS, THRUSTS, BUTTS, SHOVES, SLAMS, THROWS, CHECKS, GAP, ENDS }

    /** What he has in his hand. A crack count and a glow go with it. */
    public enum Blade { NONE, PLAIN, REACH, DOOR, DARTS, HOT, MASTER }

    /** Timed to its movements. */
    public static final int BACK = 16, UPSET = 28, PROOF = 28, TAP = 14, CUT = 22, THRUST = 26, BUTT = 18, SHOVE = 20, SLAM = 26, THROW = 24, LONG = 32, DRAUGHT = 30, BLOWS = 100, ENDING = 130, BEAT = 15;
    private static final double WIDE = 16;
    /** From his anvil: the hearth's to the north and the trough to the south. He stands on the near side of each. */
    private static final Vec3 HEARTH = new Vec3(0, 0, -7.2), ANVIL = new Vec3(0, 0, -2.4), TROUGH = new Vec3(0, 0, 7.2), BELLOWS = new Vec3(4.5, 0, -9.5);
    private static final int[][] SHARDS = {{7, 7}, {-7, 7}, {-7, -5}, {7, -5}};

    private static final EntityDataAccessor<Integer> HAND = SynchedEntityData.defineId(Smith.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BANDS = SynchedEntityData.defineId(Smith.class, EntityDataSerializers.INT);

    private enum Move { STRAIGHT, CUTS, UPSETS, THRUSTS, BUTTS, SHOVES, SLAMS, THROWS }

    private final Routines.Memory<Move> memory = new Routines.Memory<>();
    private final Set<UUID> paid = new HashSet<>();
    /** Everything broken so far, in order. */
    private final List<Blade> pieces = new ArrayList<>();
    private final Map<Blade, Double> hurts = new EnumMap<>(Blade.class);
    private final Map<UUID, Integer> warmed = new HashMap<>();
    private final List<Prop> darts = new ArrayList<>();
    private Blade next = Blade.PLAIN, answered = Blade.PLAIN, last = Blade.NONE;
    private int hot, minds, behind, away, bellowsRest, hotFor, rest, shards = 15, pumps, bar, iron = -1, dartsLeft;
    private boolean full, spoiled, begun;
    private Act then = Act.PROVES;
    private Vec3 to = Vec3.ZERO, spot = Vec3.ZERO;
    private float line;
    private @Nullable Prop hand, bellows, work;

    public Smith(EntityType<? extends Smith> type, Level level) {
        super(type, level, "smith", Act.class, BossEvent.BossBarColor.RED);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAND, 0).define(BANDS, 0);
    }

    public Blade blade() {
        return Blade.values()[entityData.get(HAND) & 15];
    }

    public int cracks() {
        return entityData.get(HAND) >> 4 & 15;
    }

    /** Fresh from the quench or freshly cracked, it's white, and can't crack until that has gone. */
    public boolean white() {
        return (entityData.get(HAND) & 256) != 0;
    }

    private void hand(Blade b, int cracks, boolean white) {
        entityData.set(HAND, b.ordinal() | cracks << 4 | (white ? 256 : 0));
    }

    /** Which answers are in the last blade, one bit each; and in the next bits, which of them is alight. */
    public boolean band(Blade b) {
        return (entityData.get(BANDS) >> b.ordinal() & 1) != 0;
    }

    public boolean lit(Blade b) {
        return (entityData.get(BANDS) >> 8 & 15) == b.ordinal() && b != Blade.NONE;
    }

    private void bands(int which, Blade lit) {
        entityData.set(BANDS, which & 255 | lit.ordinal() << 8);
    }

    @Override
    protected String song() {
        return "smith";
    }

    @Override
    protected int music() {
        return switch (act()) {
            case READS, GOES, HEATS, HAMMERS, QUENCHES -> MusicDirector.HOLD;
            case WORKS, ENDS -> MusicDirector.SILENT;
            default -> form() + 1;
        };
    }

    @Override
    protected int colour() {
        return 0xFF8A3C;
    }

    // ---- His forge ----

    private static final Arena FORGE = forge();

    private static Arena forge() {
        Arena a = new Arena();
        int r = (int) WIDE;
        for (int x = -20; x <= 20; x++) for (int z = -20; z <= 20; z++) {
            double d = Math.hypot(x, z);
            boolean road = Math.abs(x) <= 1 || Math.abs(z) <= 1;
            if (d > r && !(road && d <= 20)) continue;
            boolean seam = d <= r && (Math.floorMod(x * 7 + z * 3, 23) == 0 || Math.abs(d - 10) < 0.35);
            for (int y = -4; y < -1; y++) a.set(x, y, z, Blocks.BLACKSTONE);
            a.set(x, -1, z, d > r - 1 ? Blocks.POLISHED_BLACKSTONE_BRICKS : seam ? Blocks.MAGMA_BLOCK : Math.floorMod(x * 31 + z * 17, 5) < 2 ? Blocks.BASALT : Blocks.SMOOTH_BASALT);
            for (int y = 0; y <= 11; y++) a.set(x, y, z, Blocks.AIR);
        }
        // Magma would burn the feet of whoever stands on it, so what glows is under glass.
        for (var e : new ArrayList<>(a.blocks().entrySet())) if (e.getValue().is(Blocks.MAGMA_BLOCK)) {
            a.set(e.getKey().getX(), -2, e.getKey().getZ(), Blocks.SHROOMLIGHT);
            a.set(e.getKey().getX(), -1, e.getKey().getZ(), Blocks.STAINED_GLASS.pick(net.minecraft.world.item.DyeColor.ORANGE));
        }
        for (int x = -1; x <= 1; x++) a.set(x, 0, 0, x == 0 ? Blocks.NETHERITE_BLOCK : Blocks.POLISHED_BLACKSTONE);
        for (int k = 0; k < 4; k++) shard(a, k, true);
        // The hearth, open toward him, and the bellows beside it.
        a.box(-3, 0, -13, 3, 5, -10, Blocks.BLACKSTONE).box(-2, 1, -11, 2, 3, -10, Blocks.AIR).box(-2, 0, -11, 2, 0, -10, Blocks.MAGMA_BLOCK).box(-1, 6, -13, 1, 11, -11, Blocks.POLISHED_BLACKSTONE_BRICKS);
        a.box(-2, 1, -12, 2, 1, -12, Blocks.SHROOMLIGHT);
        // The trough.
        a.box(-3, 0, 9, 3, 0, 11, Blocks.POLISHED_BLACKSTONE).box(-2, 0, 10, 2, 0, 10, Blocks.WATER);
        return a;
    }

    private static void shard(Arena a, int k, boolean there) {
        int[] c = SHARDS[k];
        boolean along = k % 2 == 0;
        for (int s = -1; s <= 1; s++) for (int y = 0; y <= 3 - (s == 1 ? 1 : 0); y++) a.set(c[0] + (along ? s : 0), y, c[1] + (along ? 0 : s), there ? y == 3 || s == 1 && y == 2 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE : Blocks.AIR);
    }

    @Override
    public Arena arena() {
        return FORGE;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        if (home == null) return false;
        double y = p.getY() - home.y;
        return y > -6 && y < 14 && Math.hypot(p.getX() + 0.5 - home.x, p.getZ() + 0.5 - home.z) < 21;
    }

    /** Where things are that can crack a blade: his anvil first, and then whatever shards are standing. */
    private List<Vec3> irons() {
        List<Vec3> out = new ArrayList<>(List.of(home));
        for (int k = 0; k < 4; k++) if ((shards >> k & 1) != 0) out.add(home.add(SHARDS[k][0], 0, SHARDS[k][1]));
        return out;
    }

    @Override
    protected List<Vec3> posts() {
        if (home == null) return List.of();
        List<Vec3> out = new ArrayList<>();
        // How far round to go is in y.
        for (Vec3 v : irons()) out.add(new Vec3(v.x, v == home ? 1.6 : 1.9, v.z));
        return out;
    }

    private Vec3 at(Vec3 offset) {
        return home.add(offset);
    }

    private boolean inside(Vec3 p, double more) {
        return home != null && Math.hypot(p.x - home.x, p.z - home.z) < WIDE + more && p.y > home.y - 4 && p.y < home.y + 20;
    }

    // ---- The order ----

    @Override
    public void begins(ServerLevel level) {
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && inside(p.position(), 1)) join(p);
        if (position().subtract(home).horizontalDistance() < 1.5) teleportTo(home.x + ANVIL.x, home.y, home.z + ANVIL.z);
        sound(SoundEvents.BLAZE_AMBIENT, 2.4f, 0.4f);
        if (blade() == Blade.NONE) hand(Blade.PLAIN, 0, false);
        act(Act.TAKES);
        begun = true;
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (what == hand) {
            if (paid.contains(by.getUUID()) && act() != Act.WORKS || !Blows.fair(by)) return true;
            if (held % 8 == 0) level.sendParticles(ParticleTypes.CRIMSON_SPORE, what.getX(), what.getY() + 0.8, what.getZ(), 6, 0.2, 0.2, 0.2, 0);
            if (held < 20) return false;
            // The same price as a chest's, and no armour helps.
            by.hurtServer(level, damageSources().source(CRUSH, this), 0.01f);
            by.setHealth(Math.max(1, by.getHealth() - 4));
            level.playSound(null, what.blockPosition(), SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH, SoundSource.PLAYERS, 1, 0.7f);
            paid.add(by.getUUID());
            join(by);
            if (act() == Act.WORKS) begins(level);
            return true;
        }
        if (what == bellows) {
            if (act() != Act.HEATS || !full || spoiled || !Blows.fair(by)) return true;
            if (held < 20) return false;
            what.state(what.state() + 1);
            level.playSound(null, what.blockPosition(), SoundEvents.BREEZE_INHALE, SoundSource.PLAYERS, 1.6f, 0.6f);
            level.sendParticles(ParticleTypes.LAVA, home.x, home.y + 2, home.z - 10, 12, 1.5, 0.5, 0.5, 0);
            if (++pumps >= 3) spoil(level);
            return true;
        }
        return false;
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (!(source.getEntity() instanceof ServerPlayer p)) return false;
        if (what == work) {
            if (spoiled) return false;
            level.playSound(null, what.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.8f, 1.4f);
            level.sendParticles(ParticleTypes.CRIT, what.getX(), what.getY() + 0.4, what.getZ(), 10, 0.4, 0.2, 0.4, 0.2);
            if (++bar >= 3) spoil(level);
            return true;
        }
        if (darts.contains(what)) {
            level.playSound(null, what.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.8f, 1.6f);
            if (++what.count >= 3) {
                darts.remove(what);
                what.discard();
                crack(level, what.position());
            }
            return true;
        }
        return false;
    }

    /** One spoiled step a forging. The blade is born with a crack in it, and he keeps his body between you and it after that. */
    private void spoil(ServerLevel level) {
        spoiled = true;
        level.playSound(null, blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.HOSTILE, 0.7f, 0.5f);
        level.playSound(null, blockPosition(), SoundEvents.ITEM_BREAK.value(), SoundSource.HOSTILE, 2, 0.5f);
        if (work != null) work.state(2);
    }

    // ---- What he takes, and what he makes of it ----

    @Override
    protected float floor() {
        return form() == 0 ? 2 / 3f : form() == 1 ? 1 / 3f : 0.002f;
    }

    private boolean marked() {
        return form() < 2 && left() <= floor() + 0.0005f;
    }

    /** Two hundred in five seconds, however many of them there are. */
    @Override
    protected double burst() {
        return number("burst_points", 200) / pool();
    }

    @Override
    protected int span() {
        return 100;
    }

    @Override
    protected double counts(DamageSource source) {
        if (act() == Act.WORKS || act() == Act.ENDS) return 0;
        // Nothing from off his floor.
        if (source.getEntity() != null && !inside(source.getEntity().position(), 1.5)) return 0;
        if (blade() == Blade.DOOR && source.getDirectEntity() instanceof Projectile shot && shot.position().subtract(position()).multiply(1, 0, 1).normalize().dot(way()) > 0.3 && !forging()) {
            sound(SoundEvents.ANVIL_LAND, 1, 1.5f);
            return 0;
        }
        return 1;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) return false;
        float had = getHealth();
        boolean took = super.hurtServer(level, source, source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) ? amount : Math.min(amount, (float) number("blow_most", 100)));
        double lost = (had - getHealth()) * pool() / getMaxHealth();
        if (lost <= 0 || !(source.getEntity() instanceof ServerPlayer p)) return took;
        Blade from = up(p) >= 20 || p.fallDistance >= 4 ? Blade.DARTS : p.distanceTo(this) > 8 + getBbWidth() / 2 ? Blade.DOOR : Blade.REACH;
        hurts.merge(from, lost, Double::sum);
        return took;
    }

    @Override
    protected void blocked(ServerLevel level, ServerPlayer p) {
        hurts.merge(Blade.HOT, 40.0, Double::sum);
        if (blade() != Blade.HOT && !(blade() == Blade.MASTER && lit(Blade.HOT))) return;
        // Shields heat, and the third blow puts them down.
        int n = blade() == Blade.MASTER ? 3 : warmed.merge(p.getUUID(), 1, Integer::sum);
        if (n == 2) {
            level.playSound(null, p.blockPosition(), SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 1.5f, 1.4f);
            level.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY(0.6), p.getZ(), 14, 0.4, 0.4, 0.4, 0.02);
        }
        if (n < 3) return;
        warmed.remove(p.getUUID());
        disarm(p, 100);
    }

    private Blade answer() {
        if (form() == 0) return Blade.PLAIN;
        if (form() == 2) return Blade.MASTER;
        double all = hurts.values().stream().mapToDouble(d -> d).sum();
        for (var e : hurts.entrySet()) if (all > 0 && e.getValue() >= all / 2 && e.getKey() != answered) return e.getKey();
        return Blade.PLAIN;
    }

    private boolean forging() {
        return switch (act()) {
            case READS, HEATS, HAMMERS, QUENCHES -> true;
            case GOES -> then == Act.HEATS || then == Act.HAMMERS || then == Act.QUENCHES;
            default -> false;
        };
    }

    // ---- Cracks ----

    /** A heavy stroke has come down somewhere. If that was on iron, it's the blade that feels it. */
    private void meets(ServerLevel level, Zone zone) {
        List<Vec3> irons = irons();
        for (int k = 0; k < irons.size(); k++) if (zone.holds(irons.get(k), 1.1)) {
            Vec3 at = irons.get(k);
            iron = k;
            Blows.ripple(level, at, 4, 0.4);
            if (blade() == Blade.MASTER) {
                if (k > 0) cleaves(level, at);
                else springs(level);
            } else crack(level, at);
            return;
        }
        iron = -1;
    }

    private void crack(ServerLevel level, Vec3 at) {
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.6f, 0.6f);
        level.sendParticles(ParticleTypes.CRIT, at.x, at.y + 1.6, at.z, 24, 0.5, 0.5, 0.5, 0.4);
        if (white() && blade() != Blade.DARTS || blade() == Blade.NONE || forging()) return;
        int n = cracks() + 1;
        if (n >= (blade() == Blade.HOT && hotFor > 0 ? 2 : 3)) {
            breaks(level);
            return;
        }
        hand(blade(), n, true);
        hot = ticks("glow", 160);
        minds = ticks("minding", 240);
    }

    private void breaks(ServerLevel level) {
        sound(SoundEvents.ITEM_BREAK.value(), 2.5f, 0.5f);
        sound(SoundEvents.TRIDENT_RETURN, 2, 0.5f);
        level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHERITE_BLOCK.defaultBlockState()), getX(), getY(0.6), getZ(), 60, 1, 0.8, 1, 0.2);
        pieces.add(blade());
        Vec3 at = ground(level, position().add(way().scale(2)));
        Prop bit = Prop.put(level, this, "piece", at, random.nextInt(360), 1.2, 0.2);
        bit.state(blade().ordinal());
        clearDarts();
        hand(Blade.NONE, 0, false);
        forges(marked());
    }

    /** The core never breaks; but the last thing it was made of can be knocked out of it. */
    private void springs(ServerLevel level) {
        if (white() || last == Blade.NONE || !band(last)) {
            level.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.2f, 0.9f);
            return;
        }
        bands(entityData.get(BANDS) & ~(1 << last.ordinal()), Blade.NONE);
        last = Blade.NONE;
        level.playSound(null, blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 2, 1.4f);
        sound(SoundEvents.ITEM_BREAK.value(), 2.5f, 0.6f);
        hand(Blade.MASTER, 0, true);
        hot = ticks("glow", 160) + ticks("gap", 60);
        act(Act.GAP);
    }

    private void cleaves(ServerLevel level, Vec3 at) {
        for (int k = 0; k < 4; k++) if ((shards >> k & 1) != 0 && home.add(SHARDS[k][0], 0, SHARDS[k][1]).distanceToSqr(at) < 1) {
            shards &= ~(1 << k);
            Arena none = new Arena();
            shard(none, k, false);
            none.now(level, BlockPos.containing(home));
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.POLISHED_BLACKSTONE.defaultBlockState()), at.x, at.y + 1.5, at.z, 120, 1, 1.4, 1, 0.2);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 3, 0.5f);
        }
    }

    // ---- The forging ----

    private void forges(boolean full) {
        this.full = full;
        spoiled = false;
        pumps = bar = 0;
        minds = 0;
        next = answer();
        act(Act.READS);
    }

    private void goesTo(Vec3 to, Act then) {
        this.to = to;
        this.then = then;
        act(Act.GOES);
    }

    @Override
    protected void alone(ServerLevel level) {
        // He goes back to work, with every mark still on him. Another order costs the same again.
        begun = false;
        paid.clear();
        clearWork();
        clearDarts();
        if (blade() == Blade.NONE) hand(Blade.PLAIN, 0, false);
        if (home != null) teleportTo(home.x + ANVIL.x, home.y, home.z + ANVIL.z);
        turn(0, 360);
        act(Act.WORKS);
    }

    private void clearWork() {
        if (work != null) work.discard();
        work = null;
    }

    private void clearDarts() {
        darts.forEach(Prop::discard);
        darts.clear();
    }

    private void keep(ServerLevel level) {
        if (hand == null || hand.isRemoved()) hand = Prop.put(level, this, "iron_hand", at(new Vec3(0, 1, 10.5)), 0, 0.8, 1);
        if (bellows == null || bellows.isRemoved()) bellows = Prop.put(level, this, "bellows", at(BELLOWS), 0, 2, 1.4);
    }

    // ---- What he does ----

    @Override
    protected void fight(ServerLevel level) {
        keep(level);
        if (hot > 0 && --hot == 0) hand(blade(), cracks(), false);
        if (hotFor > 0 && --hotFor == 0 && blade() == Blade.HOT) hand(Blade.PLAIN, cracks(), white());
        minds--;
        bellowsRest--;
        rest--;
        Act a = act();
        if (a == Act.WORKS) {
            Vec3 stands = at(ANVIL);
            if (position().distanceToSqr(stands) > 0.3) teleportTo(stands.x, stands.y, stands.z);
            turn(0, 360);
            stand();
            if (since % 40 == 20) rings(level, 0.7f);
            return;
        }
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && inside(p.position(), 1)) join(p);
        ServerPlayer p = foe(level);
        if (a == Act.ENDS) {
            ends(level);
            return;
        }
        if (left() <= 0.0025f) {
            clearDarts();
            goesOrEnds();
            return;
        }
        if (forging()) {
            forging(level, a);
            return;
        }
        if (p == null) {
            stand();
            if (a != Act.PROVES) act(Act.PROVES);
            return;
        }
        Vec3 off = p.position().subtract(position());
        double d = off.horizontalDistance();
        boolean back = d < 6 && off.normalize().dot(way()) < -0.2 || p.distanceTo(bellows) < 3 && distanceTo(bellows) < 7;
        behind = back ? behind + 1 : 0;
        away = up(p) > 20 || d > 12 ? away + 1 : 0;
        switch (a) {
            case TAKES -> {
                stand();
                face(p.position(), 6);
                if (since == 30) sound(SoundEvents.ANVIL_USE, 2, 0.5f);
                if (since >= 50) act(Act.PROVES);
            }
            case PROVES -> proves(level, p, off, d);
            case GOES -> {
                if (goes(to, 0.24, 20)) act(then);
                if (since > 160) act(Act.PROVES);
            }
            case BACKHAND -> {
                stand();
                if (since == 1) mark(level, backhand(), BACK);
                if (since == BACK) {
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6f, 0.5f);
                    strike(level, backhand(), number("backhand", 3), true, 0.9, 0.3);
                }
                if (since >= BACK + 20) proving(4);
            }
            case UPSETS -> upsets(level, p);
            case RINGS -> {
                stand();
                face(home, 20);
                if (since == UPSET) {
                    rings(level, 1.4f);
                    // All that's near it slides off, and nobody's hurt.
                    for (ServerPlayer q : level.players()) if (Blows.fair(q) && q.position().distanceTo(home) < 6) Blows.push(q, q.position().subtract(home), 1, 0.15);
                    Blows.ripple(level, home, 6, 0.6);
                }
                if (since >= UPSET + 20) proving(4);
            }
            case DRAUGHT -> draught(level, p);
            case STRAIGHT -> heavy(level, p, blade() == Blade.MASTER ? LONG : PROOF, blade() == Blade.MASTER ? 22 : 20, straight(), number("proof", 6), 30);
            case THRUSTS -> heavy(level, p, THRUST, 18, Zone.lane(position(), line, 10, 2), number("thrust", 6), 26);
            case SLAMS -> heavy(level, p, SLAM, 18, Zone.lane(position(), line, 5 + getBbWidth() / 2, 2.4), number("slam", 5), 28);
            case TAPS -> {
                stand();
                if (since < 8) face(p.position(), 14);
                if (since == 8) mark(level, Zone.fan(position(), getYRot(), 4, 45), TAP - 8);
                if (since == TAP) {
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4f, 0.7f);
                    strike(level, Zone.fan(position(), getYRot(), 4, 45), number("tap", 2), true, 0.4, 0.2);
                }
                if (since >= TAP + 5) begin(Move.STRAIGHT);
            }
            case CUTS -> {
                stand();
                if (since < 12) face(p.position(), 14);
                Zone z = Zone.fan(position(), getYRot(), number("cut_reach", 7), 90);
                if (since == 12) mark(level, z, CUT - 12);
                if (since == CUT) {
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8f, 0.5f);
                    landed(level, strike(level, z, number("cut", 4), true, 0.6, 0.3));
                }
                if (since >= CUT + 30) proving(4);
            }
            case BUTTS -> {
                stand();
                if (since < 9) face(p.position(), 14);
                Zone z = Zone.disc(position(), 5);
                if (since == 9) mark(level, z, BUTT - 9);
                if (since == BUTT) {
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6f, 0.8f);
                    landed(level, strike(level, z, number("butt", 3), true, 0.9, 0.3));
                    meets(level, z);
                    if (act() != Act.BUTTS) return;
                }
                if (since >= BUTT + 16) proving(4);
            }
            case SHOVES -> {
                if (since < 10) face(p.position(), 14);
                if (since == 10) {
                    line = getYRot();
                    spot = position();
                    mark(level, Zone.lane(spot, line, 7, 3), SHOVE - 10);
                }
                if (since < SHOVE || since > SHOVE + 8) stand();
                else {
                    push(way(), 0.7);
                    landed(level, strike(level, Zone.fan(position(), getYRot(), 2.6, 60), number("shove", 3), false, 1.1, 0.35));
                }
                if (since >= SHOVE + 30) proving(4);
            }
            case THROWS -> throwsDart(level, p);
            case CHECKS -> {
                stand();
                if (since >= rest) proving(4);
            }
            case GAP -> {
                stand();
                if (since >= ticks("gap", 60)) proving(4);
            }
            default -> proving(4);
        }
    }

    private int next2;

    private void proving(int soon) {
        next2 = soon;
        if (blade() == Blade.MASTER) bands(entityData.get(BANDS), Blade.NONE);
        act(Act.PROVES);
    }

    private void landed(ServerLevel level, List<ServerPlayer> hit) {
        memory.landed(!hit.isEmpty());
        if (!hit.isEmpty()) minds = 0;
    }

    private Zone backhand() {
        return Zone.fan(position(), getYRot() + 180, 5, 80);
    }

    private Zone straight() {
        return Zone.lane(position(), line, blade() == Blade.MASTER ? 12 : 7.5, 2);
    }

    /** Between strokes: closing, or keeping between them and the iron. */
    private void proves(ServerLevel level, ServerPlayer p, Vec3 off, double d) {
        if (marked()) {
            // A mark's a mark, whatever he's holding.
            if (blade() != Blade.NONE) {
                pieces.add(blade());
                hand(Blade.NONE, 0, false);
                clearDarts();
            }
            forges(true);
            return;
        }
        if (blade() == Blade.DARTS && dartsLeft == 0) {
            // He goes for the nearest one standing. With none, there's nothing left of it.
            if (darts.isEmpty()) {
                breaks(level);
                return;
            }
            Prop dart = darts.stream().min(java.util.Comparator.comparingDouble(this::distanceToSqr)).get();
            if (goes(dart.position(), number("pace", 0.175) * 1.3, 14) || distanceTo(dart) < 2.2) {
                sound(SoundEvents.TRIDENT_RETURN, 1.6f, 0.7f);
                darts.remove(dart);
                dart.discard();
                dartsLeft++;
            }
            return;
        }
        if (away > 80 && bellowsRest <= 0 && form() > 0 || away > 160 && bellowsRest <= 0) {
            goesTo(at(HEARTH), Act.DRAUGHT);
            return;
        }
        double pace = number("pace", 0.175);
        if (minds > 0 && d > 5) {
            Vec3 near = home;
            for (Vec3 i : irons()) if (i.distanceToSqr(p.position()) < near.distanceToSqr(p.position())) near = i;
            Vec3 between = near.add(p.position().subtract(near).multiply(1, 0, 1).normalize().scale(3.2));
            if (between.distanceToSqr(position()) > 2) goes(between, pace, 12);
            else {
                stand();
                face(p.position(), 12);
            }
        } else if (d > 4) goes(p.position(), pace, 12);
        else {
            stand();
            face(p.position(), 9);
        }
        if (--next2 > 0) return;
        if (behind > 40) {
            act(random.nextInt(3) == 0 ? Act.UPSETS : Act.BACKHAND);
            behind = 0;
            return;
        }
        boolean beside = off.normalize().dot(way()) < 0.6, stood = minds > 0;
        var c = new Routines.Choice<Move>();
        // Half as likely with iron on its line, and never the same iron twice.
        double meets = 1;
        List<Vec3> irons = irons();
        for (int k = 0; k < irons.size(); k++) if (Zone.lane(position(), Zone.yaw(off), 7.5, 2).holds(irons.get(k), 1.1)) meets = k == iron ? 0 : 0.5;
        double heavy = stood ? 0 : number("heavy", 5) * meets;
        c.add(Move.UPSETS, d < 9 ? d < 3.5 ? 3 : 1.5 : 0.8).add(Move.CUTS, d < 6 ? beside || eats(p) || d < 3.5 ? 4 : 1.5 : 0);
        switch (blade()) {
            case REACH -> c.add(Move.THRUSTS, d < 10 ? heavy * 1.3 : 0).add(Move.BUTTS, d < 5 ? 4 : 0);
            case DOOR -> c.add(Move.SHOVES, d < 7.5 ? 3 : 0).add(Move.SLAMS, d < 5.5 ? heavy : 0);
            case DARTS -> c.add(Move.THROWS, dartsLeft > 0 ? 9 : 0);
            case MASTER -> {
                c.add(Move.STRAIGHT, d < 11 ? heavy : 0);
                if (band(Blade.REACH)) c.add(Move.THRUSTS, d < 10 ? 4 : 0);
                if (band(Blade.DOOR)) c.add(Move.SLAMS, d < 5.5 ? 5 : 0);
                if (band(Blade.DARTS)) c.add(Move.THROWS, d > 5 ? 5 : 1);
            }
            default -> c.add(Move.STRAIGHT, d < 7 ? heavy : 0);
        }
        memory.weigh(c, name, d < 7 ? Move.STRAIGHT : Move.UPSETS);
        // Too far for anything he's holding: he keeps walking.
        if (d > 11 && blade() != Blade.DARTS && random.nextInt(4) > 0) {
            next2 = 20;
            return;
        }
        begin(c.pick(random, d < 7 ? Move.CUTS : Move.UPSETS));
    }

    private void begin(Move m) {
        memory.used(m, true);
        if (blade() == Blade.MASTER) {
            Blade of = switch (m) {
                case THRUSTS -> Blade.REACH;
                case SLAMS -> Blade.DOOR;
                case THROWS -> Blade.DARTS;
                case CUTS -> band(Blade.HOT) ? Blade.HOT : Blade.NONE;
                default -> Blade.NONE;
            };
            bands(entityData.get(BANDS), of);
            if (of != Blade.NONE) last = of;
        }
        act(Act.valueOf(m.name()));
    }

    @Override
    public void does(String what) {
        for (Move m : Move.values()) if (m.name().equals(what)) {
            begin(m);
            return;
        }
        if (what.startsWith("BLADE_")) {
            Blade b = Blade.valueOf(what.substring(6));
            hand(b, 0, false);
            dartsLeft = b == Blade.DARTS ? 3 : 0;
            hotFor = b == Blade.HOT ? 800 : 0;
            if (b == Blade.MASTER) {
                form(2);
                bands(1 << Blade.REACH.ordinal() | 1 << Blade.DOOR.ordinal() | 1 << Blade.DARTS.ordinal() | 1 << Blade.HOT.ordinal(), Blade.NONE);
            }
            act(Act.PROVES);
        } else if (what.equals("FORGES")) forges(true);
        else if (what.equals("FORGES_SHORT")) forges(false);
        else if (what.equals("SECOND")) form(1);
        else if (what.equals("BREAKS")) breaks((ServerLevel) level());
        else super.does(what);
    }

    /** One long stroke along a line, fixed well before it falls. */
    private void heavy(ServerLevel level, ServerPlayer p, int falls, int fixes, Zone zone, double hearts, int checks) {
        stand();
        if (since < fixes) face(p.position(), 11);
        if (since == 1) sound(SoundEvents.ANVIL_USE, 1.2f, 0.6f);
        // Somebody who only stands there gets the hammer first.
        if (act() == Act.STRAIGHT && since == 8 && form() > 0 && p.distanceTo(this) < 3.5 && random.nextInt(3) == 0) {
            act(Act.TAPS);
            return;
        }
        if (since == fixes) {
            line = getYRot();
            mark(level, Zone.lane(zone.at(), line, zone.a(), zone.b()), falls - fixes);
        }
        if (since == falls) {
            sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.6f, 0.8f);
            landed(level, strike(level, zone, hearts, true, 0.5, 0.25));
            for (double k = 2; k < zone.a(); k += 1.5) level.sendParticles(ParticleTypes.CRIT, getX() + zone.way().x * k, getY() + 0.3, getZ() + zone.way().z * k, 4, 0.3, 0.1, 0.3, 0.2);
            meets(level, zone);
        }
        if (since >= falls + 4 && act() != Act.GAP && !forging()) {
            rest = checks;
            act(Act.CHECKS);
        }
    }

    private void upsets(ServerLevel level, ServerPlayer p) {
        stand();
        if (since < 12) face(p.position(), 14);
        if (since == 1 && p.position().distanceTo(home) < 4 && distanceToSqr(home) < 25 && random.nextBoolean()) {
            act(Act.RINGS);
            return;
        }
        if (since == 12) {
            Vec3 out = p.position().subtract(position()).multiply(1, 0, 1);
            double far = Math.min(out.length(), 6 + getBbWidth() / 2);
            spot = new Vec3(getX(), home.y, getZ()).add(out.normalize().scale(far));
            mark(level, Zone.disc(spot, 2.5), UPSET - 12);
        }
        if (since == UPSET) {
            level.sendParticles(ParticleTypes.LAVA, spot.x, spot.y + 0.2, spot.z, 14, 1.2, 0.1, 1.2, 0);
            level.playSound(null, spot.x, spot.y, spot.z, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 1.8f, 0.6f);
            landed(level, strike(level, Zone.disc(spot, 2.5), number("upset", 3), false, 0.1, 0.75));
            Blows.ripple(level, spot, 3, 0.7);
        }
        if (since >= UPSET + 30) proving(4);
    }

    private void draught(ServerLevel level, ServerPlayer p) {
        stand();
        turn(Zone.yaw(bellows.position().subtract(position())), 20);
        if (since % 12 == 1) sound(SoundEvents.BREEZE_INHALE, 2.2f, 0.4f);
        bellows.state(since / 6);
        if (since < DRAUGHT) return;
        for (int k = 0; k < 6; k++) {
            double a = random.nextDouble() * Math.PI * 2, r = Math.sqrt(random.nextDouble()) * WIDE;
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, home.x + Math.cos(a) * r, home.y + 0.5, home.z + Math.sin(a) * r, 0, 0, 1, 0, 0.35);
        }
        for (ServerPlayer q : level.players()) if (Blows.fair(q) && inside(q.position(), 0) && up(q) >= 20) {
            if (q.getY() < home.y + number("draught_high", 12)) {
                q.setDeltaMovement(q.getDeltaMovement().x * 0.9, 0.4, q.getDeltaMovement().z * 0.9);
                q.syncVelocity = true;
            }
            q.igniteForSeconds(2);
        }
        for (Projectile shot : level.getEntitiesOfClass(Projectile.class, new AABB(home, home).inflate(WIDE, 14, WIDE))) shot.setDeltaMovement(shot.getDeltaMovement().add(0, 0.12, 0));
        if (since < DRAUGHT + BLOWS) return;
        bellowsRest = ticks("draught_rest", 400);
        away = 0;
        proving(4);
    }

    private void throwsDart(ServerLevel level, ServerPlayer p) {
        stand();
        if (since < 16) face(p.position(), 20);
        if (since == 16) {
            // Led by however fast they're going, and to where the floor is under them if they're not in the air.
            Vec3 lead = p.getKnownMovement().scale(up(p) > 20 ? 12 : 4);
            spot = p.position().add(lead.x, 0, lead.z);
            if (up(p) <= 20) spot = ground(level, spot);
            mark(level, Zone.disc(new Vec3(spot.x, home.y, spot.z), 1.6), THROW - 16 + 6);
        }
        if (since == THROW) {
            Prop dart = Prop.put(level, this, "dart", position().add(0, getBbHeight() * 0.9, 0), Zone.yaw(spot.subtract(position())), 0.7, 2.4);
            dart.fly(spot, 6, 0);
            sound(SoundEvents.TRIDENT_THROW.value(), 2, 0.6f);
            if (blade() == Blade.DARTS) {
                dartsLeft--;
                darts.add(dart);
            } else dart.until = 1;
        }
        if (since >= THROW + 18) proving(6);
    }

    @Override
    protected void lands(ServerLevel level, Prop what) {
        Vec3 at = what.position();
        Zone z = Zone.disc(at, 1.6);
        again();
        landed(level, strike(level, z, number("dart", 4), true, 0.3, 0.2));
        level.playSound(null, at.x, at.y, at.z, SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 2, 0.6f);
        // Thrown at somebody in the air, it comes down in the floor below them.
        if (at.y > home.y + 1 && inside(at, 0)) {
            what.fly(new Vec3(at.x, home.y, at.z), (int) Math.clamp((at.y - home.y) / 2, 2, 12), 0);
            return;
        }
        if (what.until == 1 || !inside(at, 0)) {
            darts.remove(what);
            what.discard();
        }
    }

    private void rings(ServerLevel level, float loud) {
        level.playSound(null, home.x, home.y + 1, home.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, loud, 0.8f);
        level.sendParticles(ParticleTypes.LAVA, home.x, home.y + 1.2, home.z, 4, 0.4, 0, 0.4, 0);
    }

    private void forging(ServerLevel level, Act a) {
        switch (a) {
            case READS -> {
                stand();
                if (since < (full ? 30 : 10)) return;
                goesTo(at(HEARTH), Act.HEATS);
            }
            case GOES -> {
                if (goes(to, 0.26, 25) || since > 120) {
                    // Something's in his way, and he has work to do.
                    if (since > 120) teleportTo(to.x, to.y, to.z);
                    act(then);
                }
            }
            case HEATS -> {
                stand();
                turn(180, 30);
                if (since == 1 && full) {
                    form(form() + 1);
                    next = answer();
                    hurts.clear();
                } else if (since == 1) hurts.clear();
                if (since % 10 == 1) {
                    sound(SoundEvents.FIRE_AMBIENT, 2, 0.6f);
                    level.sendParticles(ParticleTypes.LAVA, home.x, home.y + 1.5, home.z - 10, 3, 1, 0.3, 0.3, 0);
                }
                // What's coming can be read from the shape in the fire.
                if (work == null) work = Prop.put(level, this, "bar", at(new Vec3(0, 1.2, -9.6)), 0, 1.6, 0.6).state(next == Blade.NONE ? 1 : 0);
                work.count = next.ordinal();
                work.state(shape());
                if (since < (full ? 100 : 40)) return;
                clearWork();
                goesTo(at(ANVIL), Act.HAMMERS);
            }
            case HAMMERS -> {
                stand();
                turn(0, 30);
                if (work == null) work = Prop.put(level, this, "bar", at(new Vec3(0, 1, 0)), 0, 2.2, 0.6);
                work.state(shape());
                int blows = full ? 8 : 4;
                // The rhythm of the first line of the Dies irae.
                if (since % BEAT == 0 && since / BEAT <= blows) {
                    int n = since / BEAT;
                    level.playSound(null, home.x, home.y + 1, home.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.6f, new float[] {0.75f, 0.71f, 0.75f, 0.63f, 0.67f, 0.56f, 0.6f, 0.6f}[(n - 1) % 8]);
                    level.sendParticles(ParticleTypes.CRIT, home.x, home.y + 1.3, home.z, 14, 0.5, 0.1, 0.3, 0.3);
                    if (n % 2 == 0) {
                        again();
                        strike(level, scale(), number("scale", 1), true, 0.2, 0.15);
                        level.sendParticles(ParticleTypes.LAVA, home.x, home.y + 0.8, home.z + 2.5, 14, 1.2, 0.2, 1.2, 0);
                    } else mark(level, scale(), BEAT);
                }
                if (since < BEAT * blows + 6) return;
                clearWork();
                goesTo(at(TROUGH), Act.QUENCHES);
            }
            case QUENCHES -> {
                stand();
                turn(0, 30);
                int long_ = full ? 50 : 30;
                Zone z = Zone.disc(at(new Vec3(0, 0, 9)), 6);
                if (since == 1) mark(level, z, long_ - 8);
                if (since == long_ - 8) {
                    level.playSound(null, home.x, home.y, home.z + 10, SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 3, 0.5f);
                    level.sendParticles(ParticleTypes.CLOUD, home.x, home.y + 1, home.z + 9, 160, 3, 1.2, 3, 0.08);
                    for (ServerPlayer q : level.players()) if (Blows.fair(q) && z.holds(q) && hit(level, q, number("steam", 2), false)) Blows.push(q, q.position().subtract(at(new Vec3(0, 0, 10))), 1, 0.3);
                }
                if (since < long_) return;
                hand(next, spoiled && next != Blade.MASTER ? 1 : 0, true);
                hot = ticks("glow", 160);
                answered = next;
                dartsLeft = next == Blade.DARTS ? spoiled ? 2 : 3 : 0;
                hotFor = next == Blade.HOT && !spoiled ? 800 : 0;
                warmed.clear();
                iron = -1;
                if (next == Blade.MASTER) {
                    int all = 0;
                    for (Blade b : pieces) if (b.ordinal() >= Blade.REACH.ordinal() && b != Blade.MASTER) all |= 1 << b.ordinal();
                    bands(all, Blade.NONE);
                }
                proving(10);
            }
            default -> {}
        }
    }

    private Zone scale() {
        return Zone.fan(at(new Vec3(0, 0, 0.4)), 0, 4.5, 35);
    }

    /** What the bar looks like: what it will be, and if it's spoiled. */
    private int shape() {
        return next.ordinal() | (spoiled ? 16 : 0);
    }

    private void goesOrEnds() {
        if (act() == Act.ENDS) return;
        clearWork();
        act(Act.ENDS);
    }

    /** He looks along it, and at whoever paid, and breaks it himself. */
    private void ends(ServerLevel level) {
        Vec3 stands = at(ANVIL);
        if (since < 60 && position().subtract(stands).horizontalDistance() > 0.4) {
            goes(stands, 0.3, 25);
            return;
        }
        stand();
        turn(0, 20);
        if (since == 100) {
            rings(level, 2);
            sound(SoundEvents.ITEM_BREAK.value(), 3, 0.4f);
            level.playSound(null, blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 2, 0.5f);
            hand(Blade.NONE, 0, false);
            for (ServerPlayer p : fighters(level)) p.sendOverlayMessage(Component.translatable("message.darktorch.smith.end"));
        }
        if (since >= ENDING) super.hurtServer(level, damageSources().genericKill(), Float.MAX_VALUE);
    }

    @Override
    protected int dying() {
        return 120;
    }

    @Override
    protected void gone(ServerLevel level) {
        spills(level, "gevurah_find", position().add(0, 0.6, 0), 3);
        level.sendParticles(ParticleTypes.ASH, getX(), getY(0.5), getZ(), 200, 1, 1.5, 1, 0.02);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel) {
            clearWork();
            clearDarts();
        }
        super.remove(reason);
    }

    /** What he's broken so far, for the tests. */
    public List<Blade> pieces() {
        return List.copyOf(pieces);
    }

    public boolean spoiled() {
        return spoiled;
    }

    public @Nullable Prop prop(String kind) {
        return switch (kind) {
            case "bar" -> work;
            case "bellows" -> bellows;
            default -> hand;
        };
    }
}
