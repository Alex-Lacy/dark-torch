package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Reefs;
import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Bridge of the Separator (gevurah-fights-2.md section 4): one beam with three sides, which rolls as somebody steps up and shows them the
 * side that suits what they've done ({@link Tally}). Whoever is on it meets themselves there. This is the figure, and the bridge's own mind.
 * It runs from north to south.
 */
public class Separator extends Fight<Separator.Act> {
    /** The first is nobody there. BARS is the foul one between blows; OPEN is once somebody's across. */
    public enum Act { EMPTY, WALKS, TURNED, FADES, BARS, ARM, BOW, HUNCHES, KNEELS, SINKS, OPEN }

    /** Its three sides. */
    public static final int WIDE = 0, NARROW = 1, EDGE = 2;
    public static final int HALF = 20, HEAD = 9;
    /** When each blow lands, and when it's over. */
    public static final int ARM = 18, ARM_ENDS = 42, BOW = 24, BOW_ENDS = 50, HUNCH = 30, STEP = 7, HUNCH_ENDS = 68, KNEEL = 40, KNEEL_ENDS = 88, GONE = 36, FADE = 40, SINK = 50;
    public static final int FEWEST = 20, MOST = 30;
    private static final int A_TICK = 4;
    private static final EntityDataAccessor<Integer> BRANDS = SynchedEntityData.defineId(Separator.class, EntityDataSerializers.INT);

    private @Nullable UUID crosser;
    private @Nullable Prop post;
    private int side = WIDE, rolled = 2 * HALF, away, rest, empty, cut = Integer.MIN_VALUE;
    private double lastZ;
    private @Nullable Act last;
    private Tally.Most most = Tally.Most.NEITHER;
    private boolean across;

    public Separator(EntityType<? extends Separator> type, Level level) {
        super(type, level, "separator", Act.class, BossEvent.BossBarColor.RED);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BRANDS, 0);
    }

    // ---- The beam ----

    private static final Arena PLACE = place();

    private static Arena place() {
        Arena a = new Arena();
        a.box(-3, -3, -HALF, 3, 6, HALF - 1, Blocks.AIR);
        for (int end : new int[] {-1, 1}) for (int k = 0; k < HEAD; k++) for (int x = -4; x <= 4; x++) {
            int z = end < 0 ? -HALF - 1 - k : HALF + k;
            double out = Math.hypot(Math.max(0, Math.abs(x) - 2), Math.max(0, k - 5));
            for (int y = 0; y < 6; y++) a.set(x, y, z, Blocks.AIR);
            if (out > 3.4) continue;
            for (int y = 1; y <= 4 - (int) out; y++) a.set(x, -y, z, y == 1 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.BLACKSTONE);
        }
        // What it turns on, at either end, and the post beside it.
        for (int z : new int[] {-HALF - 1, HALF}) for (int x : new int[] {-3, 3}) for (int y = 0; y < 3; y++) a.set(x, y, z, y == 2 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE);
        for (int z = -HALF; z < HALF; z++) for (int x = -1; x <= 1; x++) a.set(x, -1, z, beam());
        return a;
    }

    private static BlockState beam() {
        return AbyssBlocks.STRIPPED_EMBERWOOD_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
    }

    /** What's in one place of the beam when it lies on one of its sides. */
    private static BlockState of(int side, int x, int y) {
        boolean top = y == -1, middle = x == 0;
        return switch (side) {
            case WIDE -> top ? beam() : Blocks.AIR.defaultBlockState();
            case NARROW -> middle ? beam() : Blocks.AIR.defaultBlockState();
            default -> middle ? FightMobs.BEAM_EDGE.get().defaultBlockState().setValue(EdgeBlock.UP, top) : Blocks.AIR.defaultBlockState();
        };
    }

    private void lays(ServerLevel level, int z, boolean gone) {
        BlockPos o = BlockPos.containing(home);
        for (int x = -1; x <= 1; x++) for (int y = -3; y <= -1; y++) {
            BlockState s = gone ? Blocks.AIR.defaultBlockState() : of(side, x, y);
            if (level.getBlockState(o.offset(x, y, z)) != s) level.setBlock(o.offset(x, y, z), s, 2 | 16);
        }
    }

    /** It turns over from the near end to the far one. */
    private void rolls(ServerLevel level, int to) {
        if (to == side && rolled >= 2 * HALF) return;
        side = to;
        rolled = 0;
        level.playSound(null, home.x, home.y, home.z - HALF * 0.6, SoundEvents.GRINDSTONE_USE, SoundSource.HOSTILE, 3, 0.5f);
        level.playSound(null, home.x, home.y, home.z, SoundEvents.WARDEN_AMBIENT, SoundSource.HOSTILE, 2, 0.5f);
    }

    private void rolling(ServerLevel level) {
        for (int k = 0; k < A_TICK && rolled < 2 * HALF; k++, rolled++) {
            lays(level, rolled - HALF, false);
            if (k == 0) level.sendParticles(ParticleTypes.ASH, home.x, home.y - 1, home.z + rolled - HALF, 14, 0.9, 0.8, 0.6, 0);
        }
    }

    @Override
    public Arena arena() {
        return PLACE;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return home != null && PLACE.has(p.subtract(BlockPos.containing(home)));
    }

    /** Out over nothing, from the south side of an ordinary island. */
    static @Nullable Vec3 place(ServerLevel level, AbyssMap.Island i) {
        double z = i.z() + i.r() * 0.7 + HALF + 7;
        if (Reefs.crowded(AbyssLight.map(level), AbyssMap.GEVURAH, i.x() - darktorch.abyss.Slabs.realX(AbyssMap.GEVURAH, 0), z - darktorch.abyss.Slabs.realZ(AbyssMap.GEVURAH, 0), 8, HALF + 8, i.y() - 8, i.y() + 9, i.hash()) > 0) return null;
        return new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(z) + 0.5);
    }

    // ---- What it says of itself ----

    public int side() {
        return side;
    }

    /** How many brands the foul one came with. Those it still has are in step with its health. */
    public int brands() {
        return entityData.get(BRANDS);
    }

    public int since() {
        return since;
    }

    public boolean across() {
        return across;
    }

    public boolean crossing(Player p) {
        return p.getUUID().equals(crosser);
    }

    @Override
    protected boolean barred() {
        return form() == EDGE;
    }

    @Override
    protected double leash() {
        return HALF + 30;
    }

    /** Which side suits somebody. */
    public static int suits(Player p) {
        int n = Tally.of(p);
        return Tally.raised(p) || n > 20 ? EDGE : n > 5 ? NARROW : WIDE;
    }

    private boolean foul() {
        return switch (act()) {
            case BARS, ARM, BOW, HUNCHES, KNEELS -> true;
            default -> false;
        };
    }

    @Override
    public boolean isPickable() {
        return foul() && super.isPickable();
    }

    @Override
    protected float floor() {
        // It isn't killed: the last of its brands goes out.
        return 0.0005f;
    }

    private void tell(@Nullable ServerPlayer p, String what, Object... with) {
        if (p != null) p.sendOverlayMessage(Component.translatable("message.darktorch.separator." + what, with));
    }

    // ---- What it takes ----

    @Override
    public void join(Player p) {
        if (crossing(p) && form() == EDGE) super.join(p);
    }

    @Override
    protected double counts(DamageSource source) {
        return foul() && source.getEntity() instanceof ServerPlayer p && crossing(p) ? 1 : 0;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (foul() && source.getDirectEntity() instanceof Projectile shot && source.getEntity() instanceof ServerPlayer p && crossing(p) && p.distanceTo(this) > number("near", 5)) {
            // It keeps whatever's sent from out of its reach.
            shot.discard();
            brand(level);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    /** One more. */
    private void brand(ServerLevel level) {
        sound(SoundEvents.FIRE_EXTINGUISH, 1.4f, 0.7f);
        level.sendParticles(ParticleTypes.LAVA, getX(), getY() + 1.4, getZ(), 6, 0.3, 0.4, 0.3, 0);
        if (brands() < MOST) {
            double had = left() * pool();
            entityData.set(BRANDS, brands() + 1);
            worth(brands() * number("brand", 20));
            setHealth((float) ((had + number("brand", 20)) / pool() * getMaxHealth()));
        } else mend(number("brand", 20));
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        rolling(level);
        if (cut != Integer.MIN_VALUE && act() != Act.KNEELS) mends(level);
        ServerPlayer p = crosser != null && level.getPlayerByUUID(crosser) instanceof ServerPlayer s && Blows.fair(s) && s.level() == level ? s : null;
        if (post == null || post.isRemoved()) post = Prop.put(level, this, "post", home.add(-3, 0, -HALF - 1.6), 180, 1, 3);
        others(level);
        if (act() == Act.OPEN) {
            opened(level);
            return;
        }
        if (p != null) p = follows(level, p);
        if (crosser != null && p == null && ++away > ticks("waits", 60) || p == null && crosser == null && act() != Act.EMPTY) {
            lapses(level);
            return;
        }
        if (crosser == null) {
            begins(level);
            return;
        }
        if (p == null) return;
        away = 0;
        if (p.getZ() > home.z + HALF + 0.6 && p.onGround() && Math.abs(p.getX() - home.x) < 5 && !foul() && act() != Act.SINKS) {
            crosses(level, p);
            return;
        }
        switch (act()) {
            case WALKS -> walks(p);
            case TURNED -> {
                turn(0);
                if (p.getZ() > getZ() - 5) act(Act.FADES);
            }
            case FADES -> {
                setPos(getX(), home.y, getZ() + 0.06);
                if (since == FADE) level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 1, getZ(), 30, 0.3, 0.7, 0.3, 0);
            }
            case BARS -> bars(level, p);
            case ARM -> arm(level, p);
            case BOW -> bow(level, p);
            case HUNCHES -> hunches(level);
            case KNEELS -> kneels(level);
            case SINKS -> {
                if (since == 1) sound(SoundEvents.FIRE_EXTINGUISH, 2, 0.5f);
                if (since == 20) rolls(level, NARROW);
                if (since < SINK) return;
                form(NARROW);
                act(Act.FADES);
                since = FADE;
            }
            default -> {}
        }
    }

    /** Somebody steps up, and it turns to them. */
    @Override
    public void begins(ServerLevel level) {
        for (ServerPlayer q : level.players()) {
            if (!Blows.fair(q)) continue;
            double x = Math.abs(q.getX() - home.x), z = q.getZ() - home.z;
            if (x < 1.8 && z > -HALF - 1.2 && z < -HALF + 1.5 && Math.abs(q.getY() - home.y) < 1.5) {
                takes(level, q);
                return;
            }
        }
    }

    /** It's their bridge now. */
    public void takes(ServerLevel level, ServerPlayer p) {
        crosser = p.getUUID();
        away = 0;
        rest = 0;
        last = null;
        lastZ = p.getZ();
        int to = suits(p);
        form(to);
        rolls(level, to);
        most = Tally.most(p);
        if (to == WIDE) {
            setPos(home.x + 1, home.y, home.z - HALF + 3);
            turn(180);
            act(Act.WALKS);
        } else if (to == NARROW) {
            setPos(home.x, home.y, home.z + HALF + 4);
            turn(0);
            act(Act.TURNED);
        } else {
            setPos(home.x, home.y, home.z);
            turn(180);
            entityData.set(BRANDS, Math.clamp(Tally.of(p), FEWEST, MOST));
            worth(brands() * number("brand", 20));
            setHealth(getMaxHealth());
            join(p);
            act(Act.BARS);
        }
        tell(p, to == WIDE ? "wide" : to == NARROW ? "narrow" : "edge");
    }

    /** Whoever's crossing has gone, and it lies as it did. */
    private void lapses(ServerLevel level) {
        if (crosser != null && level.getPlayerByUUID(crosser) instanceof ServerPlayer p) leave(p);
        crosser = null;
        away = 0;
        mends(level);
        form(WIDE);
        rolls(level, WIDE);
        entityData.set(BRANDS, 0);
        setHealth(getMaxHealth());
        setPos(home.x, home.y, home.z);
        act(Act.EMPTY);
    }

    @Override
    protected void alone(ServerLevel level) {
        if (act() != Act.OPEN) lapses(level);
    }

    /** Everyone has to walk it. Whoever falls, flies or throws themselves over is put down where they began. */
    private @Nullable ServerPlayer follows(ServerLevel level, ServerPlayer p) {
        double x = Math.abs(p.getX() - home.x), z = p.getZ() - home.z;
        if (x > 24 || Math.abs(z) > HALF + 24 || p.getY() > home.y + 24) return null;
        boolean over = z > -HALF && z < HALF, leapt = p.getZ() - lastZ > 4 && p.getZ() > home.z - HALF;
        lastZ = p.getZ();
        if (p.getY() < home.y - 4) {
            Tally.set(p, Tally.of(p) + 1);
            back(p, "fell");
            if (foul() && p.level() == level) brand(level);
        } else if (leapt || p.isFallFlying() && x < 8 && z > -HALF || over && aloft(p) && up(p) > 30) back(p, "walk");
        else if (z < -HALF - HEAD - 4) return null;
        return p;
    }

    private void back(ServerPlayer p, String why) {
        p.stopFallFlying();
        if (p.isPassenger()) p.stopRiding();
        p.teleportTo(home.x, home.y, home.z - HALF - 4);
        p.setDeltaMovement(Vec3.ZERO);
        p.syncVelocity = true;
        p.fallDistance = 0;
        if (crossing(p)) lastZ = p.getZ();
        p.level().playSound(null, p.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.HOSTILE, 1.4f, 0.6f);
        tell(p, why);
    }

    /** One at a time. And the post says what it knows of whoever comes near. */
    private void others(ServerLevel level) {
        ServerPlayer near = null;
        for (ServerPlayer q : level.players()) {
            if (!Blows.fair(q)) continue;
            double x = Math.abs(q.getX() - home.x), z = q.getZ() - home.z;
            double d = q.position().distanceTo(post.position());
            if (d < 10 && (near == null || d < near.position().distanceTo(post.position()))) near = q;
            if (act() == Act.OPEN) {
                // It bears anybody now, and still lets nobody drop.
                if (x < 10 && Math.abs(z) < HALF + HEAD && q.getY() < home.y - 4 && q.getY() > home.y - 40) back(q, "walk");
                continue;
            }
            if (crossing(q)) continue;
            if (x < 10 && z > -HALF + (crosser == null ? 1.6 : 0.2) && z < HALF + HEAD && q.getY() < home.y + 8 && q.getY() > home.y - 30) back(q, crosser == null ? "walk" : "taken");
        }
        int shows = near == null ? 0 : Math.min(MOST, Tally.of(near));
        if (post.state() != shows) post.state(shows);
        if (near != null && tickCount % 40 == 0 && !crossing(near)) tell(near, Tally.of(near) == 1 ? "brand" : "brands", Tally.of(near));
    }

    // ---- The one who meets them ----

    /** The fair one goes along beside them. */
    private void walks(ServerPlayer p) {
        double x = home.x + (p.getX() > home.x ? -1.05 : 1.05), z = Math.clamp(p.getZ() + 0.4, home.z - HALF + 0.5, home.z + HALF + 3);
        double dx = Math.clamp(x - getX(), -0.09, 0.09), dz = Math.clamp(z - getZ(), -0.26, 0.26);
        setPos(getX() + dx, home.y, getZ() + dz);
        if (Math.abs(dz) > 0.03) turn(dz > 0 ? 0 : 180, 14);
        else face(p.position(), 8);
    }

    // ---- The foul one ----

    /** It lets nobody by. */
    private void stands(ServerPlayer p) {
        turn(180, 20);
        if (p.getZ() < getZ() - 0.9) return;
        p.teleportTo(home.x, p.getY(), getZ() - 1);
        lastZ = p.getZ();
        Blows.push(p, new Vec3(0, 0, -1), 0.8, 0);
    }

    private double off(ServerPlayer p) {
        return getZ() - p.getZ();
    }

    private void bars(ServerLevel level, ServerPlayer p) {
        stands(p);
        if (left() <= floor() + 0.0002f) {
            act(Act.SINKS);
            return;
        }
        if (since % 50 == 1) sound(SoundEvents.CAMPFIRE_CRACKLE, 2, 0.6f);
        if (rolled < 2 * HALF || --rest > 0 || off(p) > number("near", 5)) return;
        List<Act> can = new ArrayList<>(List.of(Act.ARM, Act.KNEELS));
        if (most == Tally.Most.ARCHER) can.add(Act.BOW);
        if (most == Tally.Most.CREEPER) can.add(Act.HUNCHES);
        if (last != null) can.remove(last);
        // The arm comes first, so that somebody has seen it before the ground goes.
        last = last == null ? Act.ARM : can.get(random.nextInt(can.size()));
        act(last);
    }

    private void rests() {
        rest = ticks("rest", 16);
        act(Act.BARS);
    }

    private Zone ahead(double run) {
        return Zone.lane(position(), 180, run, 2.2);
    }

    private void arm(ServerLevel level, ServerPlayer p) {
        stands(p);
        if (since == 1) {
            sound(SoundEvents.CROSSBOW_LOADING_START.value(), 2, 0.5f);
            mark(level, ahead(5), ARM);
        }
        if (since == ARM) {
            sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2, 0.5f);
            if (ahead(5).holds(p)) {
                hit(level, p, number("arm", 2), true);
                // Along the edge and never off it, whatever they caught it on.
                Blows.push(p, new Vec3(0, 0, -1), 1.36, 0);
            }
        }
        if (since >= ARM_ENDS) rests();
    }

    private void bow(ServerLevel level, ServerPlayer p) {
        stands(p);
        if (since == 1) {
            sound(SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 2, 0.5f);
            mark(level, ahead(14), BOW);
        }
        if (since == BOW) {
            sound(SoundEvents.SKELETON_SHOOT, 2.4f, 0.6f);
            for (int k = 1; k < 14; k++) level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1.4, getZ() - k, 1, 0, 0, 0, 0);
            if (ahead(14).holds(p)) hit(level, p, number("bow", 3), true);
        }
        if (since >= BOW_ENDS) rests();
    }

    private void hunches(ServerLevel level) {
        if (since == 1) sound(SoundEvents.CREEPER_PRIMED, 2, 0.5f);
        for (int k = 0; k < 3; k++) {
            Zone z = Zone.disc(position().add(0, 0, -2 - 1.7 * k), 1.3);
            if (since == 1) mark(level, z, HUNCH + STEP * k);
            if (since != HUNCH + STEP * k) continue;
            level.sendParticles(ParticleTypes.EXPLOSION, z.at().x, z.at().y + 0.5, z.at().z, 2, 0.3, 0.2, 0.3, 0);
            level.playSound(null, z.at().x, z.at().y, z.at().z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.6f, 1.1f);
            for (ServerPlayer q : level.players()) if (Blows.fair(q) && z.holds(q)) hit(level, q, number("blast", 3), true);
        }
        if (since >= HUNCH_ENDS) rests();
    }

    /** The three blocks under them turn over, and cut. */
    private void kneels(ServerLevel level) {
        if (since == 1) {
            ServerPlayer p = level.getPlayerByUUID(crosser) instanceof ServerPlayer s ? s : null;
            // Never the one it's kneeling on.
            cut = Math.clamp(p == null ? -4 : Math.floorDiv((int) Math.floor((p.getZ() - Math.floor(home.z)) * 16), 16), -HALF + 1, -3);
            sound(SoundEvents.GRINDSTONE_USE, 2.4f, 1.3f);
            mark(level, turning(), KNEEL);
        }
        if (since < KNEEL && since % 10 == 0) for (int k = -1; k <= 1; k++) level.sendParticles(ParticleTypes.CRIT, home.x, home.y + 0.1, Math.floor(home.z) + cut + k + 0.5, 3, 0.1, 0.05, 0.3, 0.1);
        if (since == KNEEL) {
            sound(SoundEvents.TRIDENT_HIT, 2.4f, 0.5f);
            for (ServerPlayer q : level.players()) if (Blows.fair(q) && turning().holds(q)) hit(level, q, number("turning", 3), false);
            for (int k = -1; k <= 1; k++) lays(level, cut + k, true);
        }
        if (since == KNEEL + GONE) mends(level);
        if (since >= KNEEL_ENDS) rests();
    }

    private Zone turning() {
        return Zone.lane(new Vec3(home.x, home.y, Math.floor(home.z) + cut - 1), 0, 3, 1.4);
    }

    /** What was turned over is as it was. */
    private void mends(ServerLevel level) {
        if (cut == Integer.MIN_VALUE) return;
        for (int k = -1; k <= 1; k++) lays(level, cut + k, false);
        cut = Integer.MIN_VALUE;
    }

    // ---- Over ----

    private void crosses(ServerLevel level, ServerPlayer p) {
        across = true;
        mends(level);
        if (side == EDGE) rolls(level, NARROW);
        tell(p, "across");
        level.playSound(null, p.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 2, 0.7f);
        spills(level, "gevurah_find", home.add(0, 0.4, HALF + 5), ticks("finds", 3));
        beaten(level);
        leave(p);
        crosser = null;
        setPos(home.x, home.y, home.z);
        act(Act.OPEN);
    }

    /** It stays for whoever has to come back over it, and goes when they have all gone. */
    private void opened(ServerLevel level) {
        boolean near = false;
        for (ServerPlayer q : level.players()) near |= q.position().distanceTo(home) < HALF + 40;
        empty = near ? 0 : empty + 1;
        if (empty > 200 && !shouldBeSaved()) discard();
    }

    @Override
    public void does(String what) {
        if (level() instanceof ServerLevel level && crosser == null) {
            // As if somebody with a good deal on them had just stepped up.
            ServerPlayer p = null;
            for (ServerPlayer q : level.players()) if (Blows.fair(q) && (p == null || q.distanceTo(this) < p.distanceTo(this))) p = q;
            if (p == null) return;
            if (what.equals("WALKS")) Tally.clear(p);
            else Tally.set(p, what.equals("TURNED") ? 10 : 25);
            takes(level, p);
            if (what.equals("WALKS") || what.equals("TURNED")) return;
        }
        super.does(what);
    }
}
