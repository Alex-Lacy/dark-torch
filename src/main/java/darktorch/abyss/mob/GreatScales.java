package darktorch.abyss.mob;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.DisputersHall;
import darktorch.abyss.Hearts.Heart;
import darktorch.abyss.JudgmentLight;
import darktorch.abyss.Netzach;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * The scales in the hall of the {@link Disputer}s, and the fight itself: whose turn it is, what they do together, how far
 * apart they've been hurt, and what comes down when it's too far. It stands on the floor under the middle of the beam.
 */
public class GreatScales extends Entity {
    // ---- Starting numbers, for Balance. What's aimed for is a fight of four to six minutes. ----
    /** How far apart they may be, as a share of their health, and how long before the clicks begin. */
    static final double APART = 0.2;
    private static final int GRACE = 20, CLICK = 20, CLICKS = 5;
    private static final double VERDICT = 14, VERDICT_WAVE = 4, SWEPT = 5, WAVE_SPEED = 0.55;
    /** After a Verdict they both hit this much harder, for this long. */
    static final double HARDER = 1.25;
    private static final int HARDER_FOR = 300;
    private static final int LEFT_FOR = 200, FIRST_TIME = 160, AGAIN = 60, ENDS = 130, WALL_AGAIN = 420, SWING_AGAIN = 300;

    // ---- What hangs where, in blocks from the floor ----
    /** The beam's middle in the first half and in the second, how far the pans hang under it, and how far out. */
    public static final double HIGH = 8.6, LOW = 6.6, HANG = 5.5, REACH = 7.4, CEILING = 13, PAN = 2.4;
    private static final double SWING = Math.toRadians(56);
    public static final int DRAWS = 14, PASS = 26, PASSES = 3, SETTLES = 24, SWUNG = DRAWS + PASS * PASSES, STRUCK_FOR = 30, HOLDS = 16, FALLS = 21, SLOW_PASS = 46, LIES = 56, UP_AGAIN = 96;

    public enum Mood { WAITING, ENTRANCE, ARGUMENT, AGREEMENT, END, OVER }

    private static final EntityDataAccessor<Integer> MOOD = data(EntityDataSerializers.INT), SWINGS = data(EntityDataSerializers.INT), WAY = data(EntityDataSerializers.INT), CLICKED = data(EntityDataSerializers.INT), VERDICT_AT = data(EntityDataSerializers.INT),
            LEFT_STRUCK = data(EntityDataSerializers.INT), RIGHT_STRUCK = data(EntityDataSerializers.INT), CUT_AT = data(EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> TILT = data(EntityDataSerializers.FLOAT), LEFT_WAY = data(EntityDataSerializers.FLOAT), RIGHT_WAY = data(EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> VERDICT_LEFT = data(EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Vector3fc> CUT_FROM = data(EntityDataSerializers.VECTOR3), CUT_TO = data(EntityDataSerializers.VECTOR3);
    private static final int NEVER = -100000;

    private static <T> EntityDataAccessor<T> data(net.minecraft.network.syncher.EntityDataSerializer<T> of) {
        return SynchedEntityData.defineId(GreatScales.class, of);
    }

    private static final DustParticleOptions GOLD = new DustParticleOptions(0xFFD36B, 1.1f);

    // ---- Both sides: how the beam lies, eased ----
    private float tilt, tiltWas, low, lowWas, glow, glowWas, red, redWas;

    // ---- The server's ----
    private static final Map<Level, Set<GreatScales>> ALL = new WeakHashMap<>();
    private @Nullable Heart heart;
    private Vec3 stair = new Vec3(0, 0, -1);
    private @Nullable Disputer elder, younger;
    private final List<HallThrone> thrones = new ArrayList<>();
    private final Set<BlockPos> placed = new HashSet<>();
    private final Set<UUID> fighters = new HashSet<>();
    private final List<Wave> waves = new ArrayList<>();
    private final ScalePan[] pans = new ScalePan[2];
    private boolean elderHasIt = true, balanced, handing, meets;
    private int since, turns, handover, breath, empty, apart, clicks, harder, wallCd = 120, swingCd = 100, cracks, joint, left;
    private final Routine<Pair> pairs = new Routine<>();

    /** What they do together: the cut down the line of the staff, through his brother's wall, with the scales between, and the Elder by himself while his brother holds still. */
    private enum Pair { SECONDED, OVERRULED, SUSTAINED, ALONE }

    private @Nullable ServerPlayer mark;
    private int marked;

    /** A ring going out over the floor, which can be jumped. */
    private static final class Wave {
        final Vec3 from;
        final double reach, hearts;
        final @Nullable LivingEntity by;
        final Set<UUID> hit = new HashSet<>();
        double at;

        Wave(Vec3 from, double reach, double hearts, @Nullable LivingEntity by) {
            this.from = from;
            this.reach = reach;
            this.hearts = hearts;
            this.by = by;
        }
    }

    public GreatScales(EntityType<? extends GreatScales> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    /** Hung in a Heart's hall, with the stair on a side of it. */
    public void hung(Heart h, Vec3 stair) {
        heart = h;
        this.stair = stair.normalize();
    }

    public static List<GreatScales> all(Level level) {
        Set<GreatScales> in = ALL.get(level);
        if (in == null) return List.of();
        in.removeIf(Entity::isRemoved);
        return List.copyOf(in);
    }

    // ---- What everybody can see ----

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(MOOD, 0);
        builder.define(SWINGS, NEVER);
        builder.define(WAY, 1);
        builder.define(CLICKED, 0);
        builder.define(VERDICT_AT, NEVER);
        builder.define(VERDICT_LEFT, true);
        builder.define(LEFT_STRUCK, NEVER);
        builder.define(RIGHT_STRUCK, NEVER);
        builder.define(LEFT_WAY, 0f);
        builder.define(RIGHT_WAY, 0f);
        builder.define(TILT, 0f);
        builder.define(CUT_AT, NEVER);
        builder.define(CUT_FROM, new Vector3f());
        builder.define(CUT_TO, new Vector3f());
    }

    public Mood mood() {
        return Mood.values()[Math.floorMod(entityData.get(MOOD), Mood.values().length)];
    }

    public boolean fighting() {
        return mood() != Mood.WAITING && mood() != Mood.OVER;
    }

    private float now(float partial) {
        return (int) level().getGameTime() + partial;
    }

    /** How far the beam leans, in radians. More than 0 and the Elder's end, which is +x, is the lower. */
    public float tilt(float partial) {
        return Mth.lerp(partial, tiltWas, tilt);
    }

    /** How bright they are, how far the chain has been let out, and how much of the light is the second half's; all 0 to 1. */
    public float glow(float partial) {
        return Mth.lerp(partial, glowWas, glow);
    }

    public float low(float partial) {
        return Mth.lerp(partial, lowWas, low);
    }

    public float red(float partial) {
        return Mth.lerp(partial, redWas, red);
    }

    /** How long the Verdict has been coming down, or less than 0. */
    public float verdict(float partial) {
        float t = now(partial) - entityData.get(VERDICT_AT);
        return t < 0 || t > UP_AGAIN ? -1 : t;
    }

    public boolean verdictLeft() {
        return entityData.get(VERDICT_LEFT);
    }

    /** How near the Verdict is by the clicks, for the shadow that spreads through the last two of them; 0 to a half. */
    public float clicks(float partial) {
        return Math.max(0, entityData.get(CLICKED) - 3) * 0.25f;
    }

    /** How much darker it is while the pan hangs over you. */
    public float dims(float partial) {
        float t = verdict(partial);
        return t < 0 || t > LIES ? 0 : t < FALLS ? Math.min(1, t / 6) : 1 - Math.min(1, (t - FALLS) / 12);
    }

    /** The height of the beam's middle. With the chain out, the lower pan just clears the floor and the other goes up. */
    public double beam(float partial) {
        double sink = REACH * Math.sin(Math.abs(tilt(partial))), l = low(partial);
        return Mth.lerp(l, HIGH, LOW) + l * Math.max(0, sink - 0.8);
    }

    /** How far the whole of it has swung from hanging straight, in radians. */
    public double swing(float partial) {
        double t = now(partial) - entityData.get(SWINGS), end = swung();
        if (t < 0 || t > end + SETTLES) return 0;
        double way = Math.signum(entityData.get(WAY)) * SWING;
        if (t < DRAWS) return -way * (1 - Math.cos(Math.PI * t / DRAWS)) / 2;
        if (t < end) return -way * Math.cos(Math.PI * (t - DRAWS) / pass());
        return way * (passes() % 2 == 0 ? -1 : 1) * (1 + Math.cos(Math.PI * (t - end) / SETTLES)) / 2;
    }

    /** Whether it's one slow pass, and a wide one, and not three. */
    private boolean slow() {
        return Math.abs(entityData.get(WAY)) == 2;
    }

    private int passes() {
        return slow() ? 1 : PASSES;
    }

    private int pass() {
        return slow() ? SLOW_PASS : PASS;
    }

    private int swung() {
        return DRAWS + pass() * passes();
    }

    public boolean swinging() {
        double t = now(0) - entityData.get(SWINGS);
        return t >= 0 && t < swung();
    }

    /** How far a pan is from hanging straight under its end of the beam: out to the side, and further down. */
    public Vec3 strays(boolean left, float partial) {
        double t = now(partial) - entityData.get(left ? LEFT_STRUCK : RIGHT_STRUCK), out = 0, down = 0;
        float way = entityData.get(left ? LEFT_WAY : RIGHT_WAY);
        if (t >= 0 && t < STRUCK_FOR) {
            double k = Math.sin(Math.PI * t / STRUCK_FOR);
            out = 4.6 * k;
            down = Math.min(1.7, pan(left, partial, 0) - 0.4) * k;
        }
        float v = verdict(partial);
        if (v >= 0 && verdictLeft() == left) {
            double full = pan(left, partial, 0) - 0.05;
            down += v < HOLDS ? -0.7 * Math.sin(Math.PI / 2 * v / HOLDS) : v < FALLS ? Mth.lerp(Math.pow((v - HOLDS) / (FALLS - HOLDS), 2), -0.7, full) : v < LIES ? full : full * (1 + Math.cos(Math.PI * (v - LIES) / (UP_AGAIN - LIES))) / 2;
        }
        return new Vec3(-Math.sin(way) * out, -down, Math.cos(way) * out);
    }

    /** A pan's height when nothing has been done to it. */
    private double pan(boolean left, float partial, double unused) {
        return beam(partial) - Math.sin(tilt(partial)) * REACH * (left ? 1 : -1) - HANG;
    }

    /** Where the floor of a pan is, from the middle of the floor. */
    public Vec3 pan(boolean left, float partial) {
        double side = left ? 1 : -1, a = tilt(partial), s = swing(partial);
        Vec3 stray = strays(left, partial);
        double x = Math.cos(a) * REACH * side + stray.x, y = pan(left, partial, 0) + stray.y - CEILING, z = stray.z;
        return new Vec3(x, y * Math.cos(s) - z * Math.sin(s) + CEILING, y * Math.sin(s) + z * Math.cos(s));
    }

    /** The blade of light that comes down the line of the staff: how long ago, from where and to where. */
    public float cut(float partial) {
        return now(partial) - entityData.get(CUT_AT);
    }

    public Vec3 cutFrom() {
        return new Vec3(new Vector3f(entityData.get(CUT_FROM)));
    }

    public Vec3 cutTo() {
        return new Vec3(new Vector3f(entityData.get(CUT_TO)));
    }

    private void ease() {
        tiltWas = tilt;
        lowWas = low;
        glowWas = glow;
        redWas = red;
        Mood m = mood();
        boolean second = m == Mood.AGREEMENT;
        float want = entityData.get(TILT);
        want = Mth.clamp(want, -0.34f, 0.34f);
        // It jerks further over with every click.
        want += Math.signum(want) * entityData.get(CLICKED) * 0.022f;
        tilt += Mth.clamp((want - tilt) * 0.35f, -0.05f, 0.05f);
        low += Mth.clamp((second ? 1 : 0) - low, -0.02f, 0.025f);
        red += Mth.clamp((second ? 1 : 0) - red, -0.04f, 0.06f);
        glow += Mth.clamp((m == Mood.WAITING ? 0 : m == Mood.OVER ? 0.55f : 1) - glow, -0.02f, 0.03f);
    }

    // ---- The room ----

    /** Whether a place is in the hall, or within so far of it. */
    public boolean holds(Vec3 at, double more) {
        return at.subtract(position()).horizontalDistance() < DisputersHall.WIDE + more && at.y > getY() - 1 - more && at.y < getY() + DisputersHall.HIGH + 1 + more;
    }

    /** Whether the stair is shut and this is the light that shuts it. */
    public boolean sealed(Vec3 at) {
        Vec3 to = at.subtract(position());
        return !isRemoved() && (mood() == Mood.ARGUMENT || mood() == Mood.AGREEMENT) && to.y > -0.5 && to.y < 5 && to.horizontalDistance() > DisputersHall.WIDE - 0.6 && to.multiply(1, 0, 1).normalize().dot(stair) > 0.97;
    }

    public void place(BlockPos pos) {
        placed.add(pos.immutable());
    }

    public boolean placed(BlockPos pos) {
        return placed.contains(pos);
    }

    /** Whatever people have built comes down. */
    void clear(ServerLevel level, Vec3 at, double reach) {
        placed.removeIf(p -> {
            if (Vec3.atCenterOf(p).distanceToSqr(at) > reach * reach) return false;
            level.destroyBlock(p, true);
            return true;
        });
    }

    private void seal(ServerLevel level) {
        if (heart == null) return;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        Vec3 side = new Vec3(-stair.z, 0, stair.x);
        for (int k = -1; k <= 1; k++) for (int y = 0; y < 4; y++) {
            Vec3 at = position().add(stair.scale(21)).add(side.scale(k));
            p.set((int) Math.floor(at.x), (int) Math.floor(getY()) + y, (int) Math.floor(at.z));
            if (level.getBlockState(p).isAir()) JudgmentLight.raise(level, p.immutable());
        }
    }

    // ---- Who's here ----

    public List<ServerPlayer> players() {
        if (!(level() instanceof ServerLevel level)) return List.of();
        return level.players().stream().filter(p -> Blows.fair(p) && holds(p.position(), 0.5)).toList();
    }

    @Nullable ServerPlayer mark(Disputer by) {
        List<ServerPlayer> all = players();
        if (all.isEmpty()) return null;
        if (mark == null || !all.contains(mark) || marked-- <= 0) {
            mark = all.get(random.nextInt(all.size()));
            marked = 160;
        }
        return mark;
    }

    Disputer other(Disputer d) {
        return d == elder ? younger : elder;
    }

    double harder() {
        return harder > 0 ? HARDER : 1;
    }

    boolean second() {
        return mood() == Mood.AGREEMENT;
    }

    public @Nullable Disputer elder() {
        return elder;
    }

    public @Nullable Disputer younger() {
        return younger;
    }

    public List<HallThrone> thrones() {
        thrones.removeIf(Entity::isRemoved);
        return thrones;
    }

    // ---- Every tick ----

    @Override
    public void tick() {
        super.tick();
        ALL.computeIfAbsent(level(), l -> java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>())).add(this);
        ease();
        if (level() instanceof ServerLevel level) step(level);
    }

    private void mood(Mood to) {
        entityData.set(MOOD, to.ordinal());
        since = 0;
    }

    private void step(ServerLevel level) {
        since++;
        if (elder == null || elder.isRemoved() || younger == null || younger.isRemoved()) {
            if (mood() != Mood.OVER) fill(level);
        }
        for (int k = 0; k < 2; k++) if (pans[k] == null || pans[k].isRemoved()) {
            pans[k] = new ScalePan(TiferetMobs.SCALE_PAN.get(), level);
            pans[k].under(this, k == 0);
            level.addFreshEntity(pans[k]);
        }
        List<ServerPlayer> in = players();
        if (fighting() && mood() != Mood.END) {
            empty = in.isEmpty() ? empty + 1 : 0;
            if (empty > LEFT_FOR) {
                again(level);
                return;
            }
        }
        waves(level);
        swept(level);
        switch (mood()) {
            case WAITING -> waiting(level, in);
            case ENTRANCE -> entrance(level, in);
            case ARGUMENT, AGREEMENT -> fight(level, in);
            case END -> ends(level);
            case OVER -> {
                if (since % 200 == 0 && level.players().stream().noneMatch(p -> p.distanceToSqr(this) < 80 * 80)) discard();
            }
        }
        music(in);
        if (mood() == Mood.WAITING && since % 200 == 0 && level.players().stream().noneMatch(p -> p.distanceToSqr(this) < 80 * 80)) discard();
    }

    /** How long the ending's music plays on after both are down, in ticks (it is 88 seconds). */
    static final int END_MUSIC = 90 * 20;
    private long endedAt = Long.MIN_VALUE;

    /** Their music (darktorch.music): the march while they argue, the true canon once they agree, and the ending once, when both are down. */
    private void music(List<ServerPlayer> in) {
        long now = level().getGameTime();
        if (mood() == Mood.END && endedAt == Long.MIN_VALUE) endedAt = now;
        if (now % 10 != 0) return;
        String song;
        int step = 1;
        boolean under = true;
        switch (mood()) {
            case ENTRANCE -> { song = "disputers"; under = false; }
            case ARGUMENT -> song = "disputers";
            case AGREEMENT -> { song = "disputers"; step = 2; }
            case END, OVER -> song = endedAt != Long.MIN_VALUE && now - endedAt < END_MUSIC ? "disputers.end" : null;
            default -> song = null;
        }
        if (song == null) return;
        for (ServerPlayer p : in) if (p.isAlive()) darktorch.music.MusicNet.fight(p, song, getId(), under, step);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) {
            for (Entity e : new Entity[] {mood() == Mood.END ? null : elder, mood() == Mood.END ? null : younger, pans[0], pans[1]}) if (e != null) e.discard();
            thrones.forEach(Entity::discard);
        }
        super.remove(reason);
    }

    /** Eight thrones, and two of them taken. */
    private void fill(ServerLevel level) {
        thrones().forEach(Entity::discard);
        thrones.clear();
        for (int k = 0; k < 8; k++) {
            double a = Math.PI / 8 + k * Math.PI / 4;
            HallThrone t = new HallThrone(TiferetMobs.HALL_THRONE.get(), level);
            t.stand(this, position().add(Math.cos(a) * 17.6, 0, Math.sin(a) * 17.6), (float) Math.toDegrees(a) + 90);
            level.addFreshEntity(t);
            thrones.add(t);
        }
        if (elder != null) elder.discard();
        if (younger != null) younger.discard();
        elder = seat(level, TiferetMobs.DISPUTER_ELDER.get(), thrones.get(0));
        younger = seat(level, TiferetMobs.DISPUTER_YOUNGER.get(), thrones.get(4));
    }

    private Disputer seat(ServerLevel level, EntityType<Disputer> type, HallThrone t) {
        Disputer d = new Disputer(type, level);
        d.sits(this, t);
        level.addFreshEntity(d);
        return d;
    }

    /** They've been left to it. Everything's as it was. */
    private void again(ServerLevel level) {
        if (elder != null) elder.discard();
        if (younger != null) younger.discard();
        elder = younger = null;
        thrones().forEach(Entity::discard);
        fighters.clear();
        waves.clear();
        clear(level, position(), 60);
        if (heart != null) DisputersHall.mend(level, heart, DisputersHall.WIDE);
        cracks = clicks = apart = harder = empty = left = 0;
        balanced = handing = false;
        elderHasIt = true;
        entityData.set(TILT, 0f);
        entityData.set(CLICKED, 0);
        mood(Mood.WAITING);
    }

    private static final String MET = "darktorch_disputers";

    private void waiting(ServerLevel level, List<ServerPlayer> in) {
        if (since % 70 == 20) murmur(1.3f);
        if (in.stream().noneMatch(p -> p.position().subtract(position()).horizontalDistance() < 17)) return;
        meets = in.stream().noneMatch(p -> p.getPersistentData().getBooleanOr(MET, false));
        in.forEach(p -> p.getPersistentData().putBoolean(MET, true));
        mood(Mood.ENTRANCE);
        sound(Voices.SCALES_LIGHT.get(), position().add(0, HIGH, 0), 2.5f, 0.7f);
    }

    private void entrance(ServerLevel level, List<ServerPlayer> in) {
        int length = meets ? FIRST_TIME : AGAIN, rises = length - Disputer.RISES - 6;
        if (meets && since < 70 && since % 40 == 10) murmur(1.6f);
        if (since == (meets ? 78 : 4)) sound(Voices.DISPUTERS_HUSH.get(), position(), 2, 0.8f);
        ServerPlayer p = in.isEmpty() ? null : in.getFirst();
        for (Disputer d : new Disputer[] {elder, younger}) if (since > (meets ? 84 : 4) && p != null) d.looks(p);
        if (since == rises) {
            elder.act(Disputer.Act.RISE);
            younger.act(Disputer.Act.RISE);
        }
        if (since == rises + 20) {
            sound(Voices.SCALES_CREAK.get(), position().add(0, HIGH, 0), 3, 0.6f);
            entityData.set(LEFT_STRUCK, (int) level.getGameTime());
            entityData.set(RIGHT_STRUCK, (int) level.getGameTime() + 6);
            entityData.set(LEFT_WAY, 0.6f);
            entityData.set(RIGHT_WAY, 3.6f);
        }
        if (since < length) return;
        mood(Mood.ARGUMENT);
        seal(level);
        turns = 2;
        breath = 10;
    }

    private void fight(ServerLevel level, List<ServerPlayer> in) {
        if (elder == null || younger == null) return;
        for (ServerPlayer p : in) if (fighters.add(p.getUUID()) || since % 40 == 0) for (Disputer d : new Disputer[] {elder, younger}) d.grow(fighters.size());
        if (since % 60 == 0) seal(level);
        if (harder > 0 && harder-- % 6 == 0) for (Disputer d : new Disputer[] {elder, younger}) level.sendParticles(GOLD, d.getX(), d.getY() + 1.6, d.getZ(), 3, 0.4, 0.8, 0.4, 0);
        wallCd--;
        swingCd--;
        balance(level, in);
        // One of them on his knees: the other goes to him, and there's nothing to agree about.
        if (elder.fallen() || younger.fallen()) {
            Disputer up = elder.fallen() ? younger : elder;
            if (up.fallen()) return;
            if (!up.busy() && breath-- <= 0) {
                // Up to three things together, and then a rest.
                if (left-- <= 0) left = random.nextInt(3);
                breath = left > 0 ? 6 : 26;
                up.chooses(false);
            }
            return;
        }
        if (mood() == Mood.ARGUMENT) argue(level);
        else agree(level);
    }

    /** They take turns. */
    private void argue(ServerLevel level) {
        if (since % 60 == 30) murmur(0.9f);
        Disputer has = elderHasIt ? elder : younger, waits = other(has);
        float left = (elder.share() + younger.share()) / 2;
        if (left <= 0.5f && !has.busy() && !waits.busy()) {
            mood(Mood.AGREEMENT);
            elder.stops();
            younger.stops();
            entityData.set(CLICKED, clicks = 0);
            sound(Voices.DISPUTERS_ENOUGH.get(), younger.position(), 3, 1.1f);
            say("enough");
            breath = 70;
            return;
        }
        if (has.busy()) return;
        // "I was speaking."
        if (waits.interrupted() && !waits.busy()) {
            say(elderHasIt ? "speaking_younger" : "speaking_elder");
            sound(Voices.DISPUTERS_SPEAK.get(), waits.position(), 2, elderHasIt ? 1.15f : 0.75f);
            elderHasIt = !elderHasIt;
            turns = says(elderHasIt ? elder : younger);
            handing = false;
            breath = 4;
            waits.act(Disputer.Act.IDLE);
            has.act(Disputer.Act.WAIT);
            return;
        }
        if (handing) {
            has.looks(waits);
            waits.looks(has);
            if (handover-- > 0) return;
            handing = false;
            elderHasIt = !elderHasIt;
            turns = says(elderHasIt ? elder : younger);
            waits.act(Disputer.Act.IDLE);
            has.act(Disputer.Act.WAIT);
            breath = 4;
            return;
        }
        if (waits.act() != Disputer.Act.WAIT && !waits.busy()) waits.act(Disputer.Act.WAIT);
        if (turns <= 0) {
            handing = true;
            handover = 10 + (int) (28 * Math.max(0, left - 0.5));
            return;
        }
        if (breath-- > 0) return;
        turns--;
        breath = 14;
        has.chooses(true);
    }

    /** One starts, and the other finishes. */
    private void agree(ServerLevel level) {
        if (since == 34) {
            sound(Voices.DISPUTERS_ENOUGH.get(), elder.position(), 3, 0.75f);
            say("agreed");
        }
        if (elder.busy() || younger.busy()) return;
        if (breath-- > 0) return;
        breath = 22;
        ServerPlayer p = mark(elder);
        if (p == null) return;
        // By where they're standing.
        double e = p.position().subtract(elder.position()).horizontalDistance(), y = p.position().subtract(younger.position()).horizontalDistance();
        boolean up = p.getY() > getY() + 2.5, between = p.position().subtract(elder.position()).multiply(1, 0, 1).dot(p.position().subtract(younger.position()).multiply(1, 0, 1)) < 0;
        pairs.may(Pair.SECONDED, between ? 6 : 3).may(Pair.OVERRULED, wallCd > 0 || e < 6.5 || up ? 0 : y < 6 ? 6 : 2).may(Pair.SUSTAINED, swingCd > 0 ? 0 : up || e > 9 && y > 9 ? 6 : 1.5)
                .may(Pair.ALONE, e < 5 && !up ? 5 : 0);
        Pair pair = pairs.next(random::nextDouble, Pair.SECONDED);
        switch (pair) {
            case SECONDED -> {
                boolean twice = pairs.knows(pair) && random.nextInt(5) < 2;
                younger.points(p, twice);
                elder.seconds(twice);
            }
            case OVERRULED -> {
                wallCd = 200;
                Vec3 way = p.position().subtract(elder.position()).multiply(1, 0, 1), at = elder.position().add(way.scale(0.42));
                younger.objects(at, way.normalize());
                elder.follows(p);
            }
            case SUSTAINED -> {
                swingCd = 200;
                younger.appeals(false);
                elder.leapsAcross(p);
            }
            case ALONE -> elder.cleaves(p);
        }
        pairs.met(pair);
    }

    // ---- The rule ----

    private void balance(ServerLevel level, List<ServerPlayer> in) {
        if (elder.fallen() || younger.fallen()) balanced = true;
        float gap = balanced ? 0 : elder.share() - younger.share();
        entityData.set(TILT, (float) Mth.clamp(gap * 1.35, -0.34, 0.34));
        if (verdict(0) >= 0) return;
        if (Math.abs(gap) <= APART) {
            apart = 0;
            if (clicks > 0) {
                clicks = 0;
                sound(Voices.SCALES_CREAK.get(), position().add(0, HIGH, 0), 2, 1.2f);
            }
            entityData.set(CLICKED, 0);
            return;
        }
        boolean elderHangsLower = gap > 0;
        if (weighed(in, !elderHangsLower) || walled(level, in, gap > 0 ? elder : younger)) return;
        if (++apart < GRACE || (apart - GRACE) % CLICK != 0) return;
        if (clicks < CLICKS) {
            entityData.set(CLICKED, ++clicks);
            // The one who's doing better says what it's about, and shows with every click whose turn it is to be hit.
            Disputer better = gap > 0 ? elder : younger;
            if (clicks == 1) say("uneven");
            for (int k = 0; k < 16; k++) level.sendParticles(GOLD, better.getX() + Math.cos(k * Math.PI / 8) * 0.9, better.getY() + 0.3 + k * 0.14, better.getZ() + Math.sin(k * Math.PI / 8) * 0.9, 1, 0, 0, 0, 0);
            sound(Voices.SCALES_CLICK.get(), position().add(0, HIGH, 0), 4, 0.9f + clicks * 0.06f);
            return;
        }
        // "You see?"
        Disputer well = elderHangsLower ? elder : younger;
        clicks = 0;
        apart = -HARDER_FOR / 2;
        entityData.set(CLICKED, 0);
        entityData.set(VERDICT_LEFT, elderHangsLower);
        entityData.set(VERDICT_AT, (int) level.getGameTime());
        sound(Voices.DISPUTERS_SEE.get(), well.position(), 4, elderHangsLower ? 0.75f : 1.1f);
        say("you_see");
    }

    /** Somebody standing in the higher pan. */
    private boolean weighed(List<ServerPlayer> in, boolean left) {
        Vec3 pan = pan(left, 0).add(position());
        for (ServerPlayer p : in) if (Math.abs(p.getY() - pan.y) < 1.1 && p.position().subtract(pan).horizontalDistance() < PAN + 0.4) return true;
        return false;
    }

    /** Whether everybody has a wall between them and the one they need to hit. */
    private boolean walled(ServerLevel level, List<ServerPlayer> in, Disputer to) {
        if (in.isEmpty()) return false;
        for (ServerPlayer p : in) {
            boolean light = false;
            Vec3 a = p.getEyePosition(), b = to.position().add(0, 1.6, 0);
            for (double t = 0; t <= 1 && !light; t += 0.4 / Math.max(1, a.distanceTo(b))) light = level.getBlockState(BlockPos.containing(a.lerp(b, t))).is(AbyssBlocks.JUDGMENT_LIGHT.get());
            if (!light) return false;
        }
        return true;
    }

    private void lands(ServerLevel level) {
        boolean left = verdictLeft();
        Vec3 at = pan(left, 0).add(position()).multiply(1, 0, 1).add(0, getY(), 0);
        sound(Voices.SCALES_FALL.get(), at, 6, 0.6f);
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.4, at.z, 6, 1.6, 0.1, 1.6, 0);
        Blows.ripple(level, at, 30, 0.5);
        clear(level, at, 5);
        Disputer by = left ? elder : younger, weak = other(by);
        for (ServerPlayer p : players()) if (p.position().subtract(at).horizontalDistance() < PAN + 0.7 && p.getY() < at.y + 3) {
            if (Blows.hit(level, by, p, VERDICT / 2)) Blows.push(p, p.position().subtract(at), 0.9, 0.5);
        }
        waves.add(new Wave(at, 42, VERDICT_WAVE / 2, by));
        if (!weak.fallen()) weak.mended(by.share());
        harder = HARDER_FOR;
        crack(level);
    }

    /** Each one leaves a crack in the floor over the door, and the room keeps count. */
    private void crack(ServerLevel level) {
        cracks++;
        java.util.Random r = new java.util.Random(getBlockX() * 31L + cracks);
        double a = r.nextDouble() * Math.PI * 2;
        Vec3 at = position().add(Math.cos(a) * 1.2, -0.5, Math.sin(a) * 1.2);
        for (int k = 0; k < 12; k++) {
            a += (r.nextDouble() - 0.5) * 0.9;
            at = at.add(Math.cos(a) * 0.8, 0, Math.sin(a) * 0.8);
            BlockPos p = BlockPos.containing(at);
            if (heart != null && !level.getBlockState(p).isAir()) level.setBlock(p, AbyssBlocks.DEAD_HEART_GOLD.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.7, at.z, 2, 0.2, 0.1, 0.2, 0.01);
        }
    }

    // ---- What the scales do to people ----

    /** Somebody has hit a pan: it dips, and swings low for one pass. */
    void struck(ServerLevel level, boolean left, Vec3 way) {
        if (now(0) - entityData.get(left ? LEFT_STRUCK : RIGHT_STRUCK) < STRUCK_FOR + 10 || verdict(0) >= 0) return;
        entityData.set(left ? LEFT_WAY : RIGHT_WAY, (float) Math.atan2(-way.x, way.z));
        entityData.set(left ? LEFT_STRUCK : RIGHT_STRUCK, (int) level.getGameTime());
        sound(Voices.SCALES_STRUCK.get(), pan(left, 0).add(position()), 3, 0.8f);
    }

    /** The Younger's. Three passes across the hall, or a slow one. */
    void swings(ServerLevel level, boolean once) {
        entityData.set(SWINGS, (int) level.getGameTime());
        entityData.set(WAY, (random.nextBoolean() ? 1 : -1) * (once ? 2 : 1));
        sound(Voices.SCALES_SWING.get(), position().add(0, HIGH, 0), 3.5f, 0.7f);
    }

    private final Set<UUID> sweptNow = new HashSet<>();
    private int pass = -1;

    private void swept(ServerLevel level) {
        int v = (int) verdict(0);
        if (v == FALLS) lands(level);
        int t = (int) now(0) - entityData.get(SWINGS);
        boolean on = t >= DRAWS && t < swung();
        int n = on ? (t - DRAWS) / pass() : -1;
        if (n != pass) {
            pass = n;
            sweptNow.clear();
            if (n > 0) sound(Voices.SCALES_SWING.get(), position().add(0, 4, 0), 2.5f, 0.9f);
        }
        for (int k = 0; k < 2; k++) {
            boolean left = k == 0;
            Vec3 at = pan(left, 0).add(position());
            if (on) {
                for (ServerPlayer p : players()) if (!sweptNow.contains(p.getUUID()) && touches(p, at, slow() ? 1.3 : 0)) {
                    sweptNow.add(p.getUUID());
                    Vec3 way = pan(left, 1).subtract(pan(left, 0));
                    if (Blows.hit(level, younger != null ? younger : elder, p, SWEPT / 2 * harder())) Blows.push(p, way.multiply(1, 0, 1), 1.5, 0.45);
                    sound(Voices.SCALES_STRUCK.get(), at, 2, 1);
                }
                clear(level, at, 2.8);
            }
            int s = (int) now(0) - entityData.get(left ? LEFT_STRUCK : RIGHT_STRUCK);
            if (s > 3 && s < STRUCK_FOR && (mood() == Mood.ARGUMENT || mood() == Mood.AGREEMENT)) for (Disputer d : new Disputer[] {elder, younger}) if (d != null && touches(d, at, 0)) d.panned(level);
        }
    }

    private static boolean touches(LivingEntity e, Vec3 pan, double more) {
        return e.position().subtract(pan).horizontalDistance() < PAN + more + e.getBbWidth() / 2 && e.getY() < pan.y + 0.5 && e.getY() + e.getBbHeight() > pan.y - 0.4;
    }

    void wave(Vec3 from, double reach, double hearts, LivingEntity by) {
        waves.add(new Wave(from, reach, hearts, by));
    }

    private void waves(ServerLevel level) {
        waves.removeIf(w -> {
            double was = w.at;
            w.at += WAVE_SPEED;
            for (ServerPlayer p : players()) {
                double d = p.position().subtract(w.from).horizontalDistance();
                if (d < was - 0.4 || d > w.at + 0.2 || p.getY() - w.from.y > 0.35 || w.hit.contains(p.getUUID())) continue;
                w.hit.add(p.getUUID());
                if (w.by != null && Blows.hit(level, w.by, p, w.hearts)) Blows.push(p, p.position().subtract(w.from), 0.3, 0.4);
            }
            return w.at > w.reach;
        });
    }

    /** What the Elder's cut does, all down the line of the Younger's staff. */
    void cuts(ServerLevel level, Vec3 from, Vec3 way, double hearts) {
        Vec3 to = from.add(way.scale(34));
        entityData.set(CUT_FROM, from.subtract(position()).toVector3f());
        entityData.set(CUT_TO, to.subtract(position()).toVector3f());
        entityData.set(CUT_AT, (int) level.getGameTime());
        sound(Voices.ELDER_LIGHT.get(), from, 3, 0.8f);
        for (ServerPlayer p : players()) {
            Vec3 off = p.position().add(0, 0.9, 0).subtract(from);
            double on = off.dot(way);
            if (on > 0 && off.subtract(way.scale(on)).multiply(1, 0.35, 1).length() < 1.15 && Blows.hit(level, elder, p, hearts * harder())) Blows.push(p, way, 0.5, 0.2);
        }
    }

    /** A thin line across the hall, and then a wall on it. */
    void line(ServerLevel level, Vec3 at, Vec3 across) {
        Vec3 along = new Vec3(-across.z, 0, across.x);
        for (double k = -42; k <= 42; k += 0.6) {
            Vec3 p = at.multiply(1, 0, 1).add(0, getY() + 0.08, 0).add(along.scale(k));
            if (holds(p, -0.3)) level.sendParticles(GOLD, p.x, p.y, p.z, 1, 0.03, 0, 0.03, 0);
        }
    }

    void wall(ServerLevel level, Vec3 at, Vec3 across) {
        Vec3 along = new Vec3(-across.z, 0, across.x);
        Set<BlockPos> all = new HashSet<>();
        for (double k = -42; k <= 42; k += 0.25) {
            Vec3 p = at.multiply(1, 0, 1).add(0, getY() + 0.5, 0).add(along.scale(k));
            if (holds(p, 0)) all.add(BlockPos.containing(p));
        }
        sound(Voices.YOUNGER_WALL.get(), at, 3, 0.8f);
        for (BlockPos foot : all) for (int y = 0; y < DisputersHall.HIGH; y++) {
            BlockPos p = foot.above(y);
            if (!level.getBlockState(p).isAir() || !level.getEntitiesOfClass(LivingEntity.class, new AABB(p), e -> !(e instanceof Disputer)).isEmpty()) continue;
            JudgmentLight.raise(level, p);
        }
    }

    /** All of the light but what shuts the stair. */
    void unwall(ServerLevel level) {
        BlockPos o = blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-21, 0, -21), o.offset(21, DisputersHall.HIGH, 21)))
            if (level.getBlockState(p).is(AbyssBlocks.JUDGMENT_LIGHT.get()) && !sealed(Vec3.atCenterOf(p))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
    }

    boolean mayWall() {
        return wallCd <= 0;
    }

    boolean maySwing() {
        return swingCd <= 0;
    }

    void raised() {
        wallCd = WALL_AGAIN;
    }

    void loosed() {
        swingCd = SWING_AGAIN;
    }

    /** Whether he's the one who's been hurt less, by enough to matter. */
    boolean better(Disputer d) {
        Disputer o = other(d);
        return o != null && !o.fallen() && d.share() > o.share() + 0.03f;
    }

    /** Whether he's far enough ahead of his brother to stand in front of him. */
    boolean shields(Disputer d) {
        Disputer o = other(d);
        return mood() == Mood.ARGUMENT && o != null && !o.fallen() && !d.fallen() && d.share() > o.share() + 0.15f;
    }

    /** How much he says before he gives up the floor. Whoever's been hurt less has more to say, and it's he who comes to you. */
    private int says(Disputer d) {
        return better(d) ? 2 : better(other(d)) ? 1 : 1 + random.nextInt(2);
    }

    // ---- How it ends ----

    /** One of them is on his knees. If the other is too, that's the end of it. */
    void falls(ServerLevel level, Disputer d) {
        balanced = true;
        entityData.set(CLICKED, clicks = 0);
        Disputer o = other(d);
        // The other one goes to him, and it's a while before he can think about anything else.
        breath = 44;
        left = 0;
        if (o == null || !o.fallen()) return;
        mood(Mood.END);
        unwall(level);
        waves.clear();
        Vec3 mid = position();
        for (Disputer k : new Disputer[] {elder, younger}) k.dies(k == elder ? younger : elder);
    }

    private void ends(ServerLevel level) {
        if (since == 40) sound(Voices.DISPUTERS_CROWN.get(), younger.position(), 2, 1);
        if (since == 74) sound(Voices.DISPUTERS_TEAR.get(), position(), 4, 0.6f);
        if (since > 74 && since <= ENDS && heart != null) tear(level, (since - 74.0) / (ENDS - 74));
        if (since < ENDS) return;
        for (Disputer d : new Disputer[] {elder, younger}) {
            level.sendParticles(GOLD, d.getX(), d.getY() + 1, d.getZ(), 40, 0.5, 0.8, 0.5, 0);
            if (d == younger) for (ItemStack s : Netzach.roll(level, "tiferet_disputers", d.position())) d.spawnAtLocation(level, s);
        }
        elder.falls();
        younger.falls();
        if (heart != null) {
            DisputersHall.beaten(level, heart);
            chest(level);
        }
        mood(Mood.OVER);
    }

    private void tear(ServerLevel level, double how) {
        double reach = DisputersHall.TORN * how;
        BlockPos o = blockPosition().below();
        for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
            double d = Math.sqrt(x * x + z * z), rag = Math.sin(Math.atan2(z, x) * 5 + getBlockX()) * 0.8 + Math.sin(Math.atan2(z, x) * 11) * 0.5;
            if (d + rag > reach) continue;
            for (int k = 0; k < 3; k++) {
                BlockPos p = o.offset(x, -k, z);
                BlockState s = level.getBlockState(p);
                if (s.isAir()) continue;
                if (k == 0 && random.nextInt(5) == 0) level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, s), p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 5, 0.3, 0.1, 0.3, 0.05);
                level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
            }
        }
    }

    /** It stands before the throne across from the stair. */
    private void chest(ServerLevel level) {
        BlockPos at = BlockPos.containing(position().subtract(stair.scale(16.5)));
        if (!level.getBlockState(at).canBeReplaced()) return;
        level.setBlock(at, AbyssBlocks.chest(darktorch.abyss.AbyssMap.TIFERET).setValue(net.minecraft.world.level.block.ChestBlock.FACING, net.minecraft.core.Direction.getApproximateNearest(stair.x, 0, stair.z)), Block.UPDATE_ALL);
        if (level.getBlockEntity(at) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity c)
            c.setLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, darktorch.DarkTorchMod.id("chests/tiferet_hall")), random.nextLong());
    }

    // ---- Said and heard ----

    private void say(String what) {
        if (level() instanceof ServerLevel level) for (ServerPlayer p : level.players()) if (p.distanceToSqr(this) < 40 * 40) p.sendOverlayMessage(Component.translatable("message.darktorch.tiferet.disputers." + what));
    }

    private void murmur(float volume) {
        Disputer d = random.nextBoolean() ? elder : younger;
        if (d != null) sound(Voices.DISPUTERS_MURMUR.get(), d.position(), volume, d == elder ? 0.55f + random.nextFloat() * 0.1f : 0.85f + random.nextFloat() * 0.1f);
    }

    void sound(SoundEvent what, Vec3 at, float volume, float pitch) {
        level().playSound(null, at.x, at.y, at.z, what, SoundSource.HOSTILE, volume, pitch);
    }

    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float damage) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance < 96 * 96; }
    @Override protected void readAdditionalSaveData(ValueInput input) {}
    @Override protected void addAdditionalSaveData(ValueOutput output) {}
}
