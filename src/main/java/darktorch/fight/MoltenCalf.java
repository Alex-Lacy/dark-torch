package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Echoes;
import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Molten Calf (hod-fights.md section 2). It has no life of its own. Three sets of golems go round it, and whichever set is whole lends it a
 * part: the hoof its legs, the horn its head, the flame its body. What's lit moves and is soft, and what's dark is cold gold. It has no eyes
 * either, and strikes where that part's dancers are looking.
 */
public class MoltenCalf extends Fight<MoltenCalf.Act> {
    public enum Act { WAITS, STANDS, STAMPS, DRUMS, TOSSES, CATCHES, GLOWS, SPITS, BELLOWS, MELTS, SOFT, WALKS, READIES, RUNS, TOPPLES, POURS, SETS, STILL, GROUND }

    /** Its parts, and the sets that lend them. */
    public static final int LEGS = 0, HEAD = 1, BODY = 2;
    /** When each thing lands, and is over. */
    public static final int STAMP = 22, STAMP_ENDS = 44, DRUM = 30, DRUM_ENDS = 52, TOSS = 20, TOSS_ENDS = 42, CATCH = 26, FLING = 40, CATCH_ENDS = 58, GLOW = 40, GLOW_ENDS = 104, SPIT = 18, SPIT_EACH = 12, SPIT_ENDS = 60, BELLOW = 40, BELLOW_ENDS = 50,
            READY = 30, FIXED = 14, RUN = 20, DOWN = 40, POUR = 40, POURED = 56, RISE = 100, MELT = 100, TURNED = 40;
    /** How far out they dance, how far the stone floor goes, and how far the ink. */
    public static final double TRACK = 8, FLOOR = 15, INK = 19;
    /** The beam's end, for whoever pushes it. */
    public static final double BEAM = 11.6;
    private static final double APART = Math.toRadians(13.5), THIRD = Math.PI * 2 / 3;
    private static final int ROUND = 480, ECHO = 160, WARNS = 30;

    /** What a dancer's doing. */
    public static final int DANCES = 0, SITS = 1, LIES = 2, LEAVES = 3;

    private static final EntityDataAccessor<Integer> SHOWN = SynchedEntityData.defineId(MoltenCalf.class, EntityDataSerializers.INT);

    private static final class Dancer {
        final int set, place;
        @Nullable Prop body;
        /** Ticks until it's up again, and how long it takes to be back in its place. */
        int out, back;
        float hurt;
        Vec3 at = Vec3.ZERO;

        Dancer(int set, int place) {
            this.set = set;
            this.place = place;
        }

        boolean bearer() {
            return place == 0;
        }

        boolean up() {
            return out <= 0 && back <= 0;
        }
    }

    private record Echo(Vec3 from, Vec3 at, int when) {}

    /** A stone on its way down, or gold on its way over, or the pool it leaves. */
    private record Falls(Vec3 at, int when, int nth) {}

    private final List<Dancer> ring = new ArrayList<>();
    private final Prop[] parts = new Prop[3];
    private final List<Echo> echoes = new ArrayList<>();
    private final List<Falls> falls = new ArrayList<>();
    private final Map<Vec3, Integer> pools = new HashMap<>();
    private @Nullable Prop dish, mill, handle, chock, standard;
    /** Where the ring has got to, and how far the beam has. */
    private double turned, beam, pushed, wants;
    private int rest = 40, alone = -1, aloneFor, swollen = -1, darkFor, wholeFor, bellowRest, fetches, lame, clock;
    private boolean quick, danced, inInk;
    private Vec3 goal = Vec3.ZERO, from = Vec3.ZERO;
    private final Vec3[] looks = new Vec3[3];
    private final int[] looksFor = new int[3];
    private @Nullable Act last, before;
    private @Nullable UUID felled;
    private final Map<UUID, Vec3> pushers = new HashMap<>();
    private final Map<UUID, Integer> pushedAt = new HashMap<>();
    private @Nullable DamageSource lastBlow;

    public MoltenCalf(EntityType<? extends MoltenCalf> type, Level level) {
        super(type, level, "molten_calf", Act.class, BossEvent.BossBarColor.YELLOW);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHOWN, 0);
    }

    // ---- The mill ----

    private static final class Mill {
        static final Arena PLACE = place();
    }

    private static Arena place() {
        Arena a = new Arena();
        Block stone = Blocks.POLISHED_DEEPSLATE, worn = Blocks.DEEPSLATE_TILES, pan = Blocks.SMOOTH_BASALT, gutter = Blocks.CUT_COPPER.waxed().unaffected(), rim = Blocks.CHISELED_DEEPSLATE, ink = FightMobs.STILL_INK.get();
        int far = 22;
        for (int x = -far; x <= far; x++) for (int z = -far; z <= far; z++) {
            double d = Math.hypot(x, z);
            if (d > far) continue;
            for (int y = d > INK + 1.6 ? -2 : 0; y <= 8; y++) a.set(x, y, z, Blocks.AIR);
            if (d > INK + 2.6) continue;
            a.set(x, -2, z, Blocks.DEEPSLATE_BRICKS);
            if (d > INK + 1.6) continue;
            if (d > INK) a.set(x, -1, z, rim);
            else if (d > FLOOR) a.set(x, -1, z, ink);
            else {
                boolean channel = (x == 0 || z == 0) && d > 3.6, track = d >= TRACK - 1.6 && d <= TRACK + 1.6, edge = Math.abs(d - TRACK) > 1 && track;
                a.set(x, -1, z, channel ? gutter : d <= 3.6 ? d > 2.6 ? rim : Blocks.GILDED_BLACKSTONE : edge ? Blocks.POLISHED_BASALT : track ? pan : d > FLOOR - 1.1 ? rim : Math.floorMod(x * 7 + z * 13, 5) == 0 ? worn : stone);
            }
        }
        for (int k = 0; k < 8; k++) {
            double way = Math.PI / 4 * k + Math.PI / 8;
            int x = (int) Math.round(Math.cos(way) * 17), z = (int) Math.round(Math.sin(way) * 17);
            a.box(x - 1, -1, z - 1, x + 1, -1, z + 1, Blocks.DEEPSLATE_BRICKS);
            for (int y = 0; y <= 8; y++) a.set(x, y, z, y == 0 || y == 8 ? rim : Blocks.POLISHED_BASALT);
            for (int s = 0; s < 4; s++) a.set(x + (s == 0 ? 1 : s == 1 ? -1 : 0), 8, z + (s == 2 ? 1 : s == 3 ? -1 : 0), Blocks.DEEPSLATE_BRICKS);
            a.set(x, 7, z, AbyssBlocks.HALL_LAMP.get());
        }
        return a;
    }

    @Override
    public Arena arena() {
        return Mill.PLACE;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return home != null && Mill.PLACE.has(p.subtract(BlockPos.containing(home)));
    }

    // ---- What it says of itself ----

    @Override
    protected String song() {
        return "molten_calf";
    }

    @Override
    protected int music() {
        return switch (act()) {
            case WAITS, MELTS, READIES, SETS, STILL, GROUND -> MusicDirector.SILENT;
            default -> form() == 0 ? 1 : left() > 0.25 ? 2 : 3;
        };
    }

    @Override
    protected int colour() {
        return 0xFFCB52;
    }

    @Override
    protected double leash() {
        return 34;
    }

    private void says(ServerPlayer p, String what) {
        p.sendOverlayMessage(Component.translatable("message.darktorch.molten_calf." + what));
    }

    public boolean lit(int part) {
        return (entityData.get(SHOWN) & 1 << part) != 0;
    }

    /** Which part has all the gold, or -1. */
    public int swollen() {
        return (entityData.get(SHOWN) >> 4 & 3) - 1;
    }

    /** How flat the stones have made it, from 0 to 1. */
    public float ground() {
        return (entityData.get(SHOWN) >> 8 & 127) / 100f;
    }

    /** Whether it's running down a channel. */
    public boolean flat() {
        return (entityData.get(SHOWN) & 64) != 0;
    }

    public boolean quick() {
        return quick;
    }

    private void shows() {
        int to = 0;
        boolean soft = act() == Act.SOFT;
        if (act() != Act.WAITS && act() != Act.STILL && act() != Act.GROUND && act() != Act.MELTS) for (int k = 0; k < 3; k++) if (soft || act() == Act.SETS || whole(k) && !(k == LEGS && lame > 0)) to |= 1 << k;
        to |= swollen + 1 << 4;
        if (act() == Act.POURS && since > 6 && since < POURED || act() == Act.MELTS && since > 40) to |= 64;
        to |= (int) (Math.clamp(pushed / (Math.PI * 2), 0, 1) * 100) << 8;
        if (to != entityData.get(SHOWN)) entityData.set(SHOWN, to);
    }

    // ---- What it takes ----

    /** It's its parts that are struck. */
    @Override
    public boolean isPickable() {
        return false;
    }

    private int aimed = -1;

    @Override
    protected float floor() {
        return form() == 0 ? 0.5f : act() == Act.GROUND ? 0 : 0.003f;
    }

    @Override
    protected double counts(DamageSource source) {
        if (act() == Act.WAITS || act() == Act.MELTS || act() == Act.SETS || act() == Act.STILL || act() == Act.GROUND || flat()) return 0;
        int at = aimed >= 0 ? aimed : BODY;
        return lit(at) ? 1 : number("dark", 0.33);
    }

    public boolean struck(ServerLevel level, int part, DamageSource source, float much) {
        aimed = part;
        damageCooldownTime = 0;
        try {
            return hurtServer(level, source, much);
        } finally {
            aimed = -1;
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (act() == Act.WAITS && source.getEntity() instanceof ServerPlayer p) {
            join(p);
            begins(level);
            return false;
        }
        boolean took = super.hurtServer(level, source, amount);
        if (source.getEntity() instanceof ServerPlayer) lastBlow = source;
        if (left() > floor() + 0.0005f || act() == Act.MELTS || act() == Act.SETS || act() == Act.STILL || act() == Act.GROUND) return took;
        if (form() == 0) act(Act.MELTS);
        else act(Act.SETS);
        return took;
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        for (int k = 0; k < 3; k++) if (what == parts[k]) return struck(level, k, source, damage);
        if (what == chock) {
            loose(level);
            return true;
        }
        if (!(source.getEntity() instanceof ServerPlayer p)) return false;
        for (Dancer d : ring) if (d.body == what) {
            if (d.out > 0) return false;
            // It comes again in eight seconds, on whoever's there by then.
            Vec3 at = d.body.position().add(0, 0.6, 0);
            if (echoes.size() < 24) echoes.add(new Echo(p.getBoundingBox().getCenter(), at, tickCount + ECHO));
            if (act() != Act.WAITS) {
                join(p);
                felled = p.getUUID();
            }
            double hard = 1.4 + (p.isSprinting() ? 1.6 : 0) + 1.6 * p.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
            fells(level, d, damage, at.subtract(p.position()), hard);
            return true;
        }
        return false;
    }

    // ---- The dance ----

    private Vec3 place(Dancer d, double turn) {
        double a = turn + d.set * THIRD - d.place * APART;
        return home.add(Math.cos(a) * TRACK, 0, Math.sin(a) * TRACK);
    }

    /** Which way it's going there. */
    private float along(Dancer d) {
        double a = turned + d.set * THIRD - d.place * APART;
        return Zone.yaw(new Vec3(-Math.sin(a), 0, Math.cos(a)));
    }

    public boolean whole(int set) {
        int step = 0;
        for (Dancer d : ring) if (d.set == set) {
            if (d.bearer() && (!d.up() || set == HEAD && fetches > 0)) return false;
            if (!d.bearer() && d.up()) step++;
        }
        return step >= 3;
    }

    /** For the tests: one of the ring, by its set and its place in it, or null while it's down. */
    public @Nullable Prop dancer(int set, int place) {
        for (Dancer d : ring) if (d.set == set && d.place == place) return d.up() ? d.body : null;
        return null;
    }

    private void fells(ServerLevel level, Dancer d, float damage, Vec3 way, double far) {
        if (d.body == null || d.out > 0) return;
        if (d.bearer()) {
            d.hurt += damage;
            level.playSound(null, d.body.blockPosition(), SoundEvents.DECORATED_POT_HIT, SoundSource.HOSTILE, 1.4f, 0.6f);
            if (d.hurt < number("bearer", 40)) return;
            d.hurt = 0;
            far = 0;
        }
        Vec3 off = way.multiply(1, 0, 1).normalize().scale(far), to = d.body.position().add(off).subtract(home).multiply(1, 0, 1);
        // Not into the hub, nor out over the rim.
        if (to.length() < 4.2) to = (to.length() < 0.1 ? new Vec3(1, 0, 0) : to.normalize()).scale(4.2);
        if (to.length() > INK - 0.8) to = to.normalize().scale(INK - 0.8);
        boolean wet = to.length() > FLOOR + 0.2;
        d.at = home.add(to).add(0, wet ? -0.7 : 0, 0);
        d.out = wet ? ticks("sits_wet", 400) : ticks("sits", 200);
        d.back = 0;
        level.playSound(null, d.body.blockPosition(), SoundEvents.DECORATED_POT_SHATTER, SoundSource.HOSTILE, 1, d.bearer() ? 0.6f : 1.3f);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.TERRACOTTA.defaultBlockState()), d.body.getX(), d.body.getY() + 0.5, d.body.getZ(), 12, 0.2, 0.3, 0.2, 0.05);
    }

    /** Its own blows aren't any kinder to them. Returns whether any of them were in the way. */
    private boolean treads(ServerLevel level, Zone z, float hard) {
        boolean any = false;
        for (Dancer d : ring) if (d.body != null && d.up() && z.holds(d.body.position(), 0.4)) {
            fells(level, d, hard, d.body.position().subtract(position()), 1.2);
            any = true;
        }
        return any;
    }

    private void dance(ServerLevel level) {
        if (ring.isEmpty()) for (int s = 0; s < 3; s++) for (int p = 0; p < 6; p++) ring.add(new Dancer(s, p));
        boolean stops = act() == Act.READIES || act() == Act.RUNS || act() == Act.SETS || act() == Act.STILL || act() == Act.GROUND || act() == Act.MELTS && since < 30 || isDeadOrDying();
        if (!stops) turned += Math.PI * 2 / ROUND * (quick ? 2 : 1);
        for (int k = 0; k < 3; k++) if (looksFor[k] > 0) looksFor[k]--;
        if (lame > 0) lame--;
        for (Dancer d : ring) {
            if (d.body == null || d.body.isRemoved()) d.body = Prop.put(level, this, d.bearer() ? "bearer" : "filer", place(d, turned), 0, d.bearer() ? 1.6 : 0.8, d.bearer() ? 3 : 1);
            boolean lies = act() == Act.STILL || act() == Act.GROUND;
            if (d.out > 0) {
                if (quick) d.out = Math.min(d.out, ticks("sits_quick", 100));
                if (!lies && --d.out == 0) d.back = 14;
                d.body.setPos(d.body.position().lerp(d.at, 0.3));
                state(d, lies ? LIES : SITS);
                continue;
            }
            Vec3 to = place(d, turned);
            if (d.back > 0) {
                d.back--;
                double t = 1 - d.back / 14.0;
                to = d.at.lerp(to, t).add(0, Math.sin(t * Math.PI) * 0.9, 0);
            } else if (d.set == HEAD && d.bearer() && fetches > 0) {
                // After what it threw, and back with it.
                double t = 1 - Math.abs(fetches * 2.0 / ticks("fetch", 140) - 1);
                Vec3 there = standard == null ? to : standard.position().multiply(1, 0, 1).add(0, home.y, 0);
                Vec3 was = d.body.position();
                to = to.lerp(there, Math.min(1, t * 1.15));
                if (to.distanceToSqr(was) > 0.0004) d.body.setYRot(Zone.yaw(to.subtract(was)));
                d.body.setPos(to);
                state(d, DANCES);
                continue;
            }
            d.body.setPos(to);
            Vec3 look = looksFor[d.set] > 0 ? looks[d.set] : act() == Act.READIES || act() == Act.RUNS ? goal : null;
            d.body.setYRot(look != null ? Zone.yaw(look.subtract(to)) : along(d));
            state(d, lies ? LIES : DANCES);
        }
        if (fetches > 0 && --fetches == 0 && standard != null) {
            standard.discard();
            standard = null;
        }
        // One set's feet, then the next's, then the third's. A broken one's are missing.
        if (!stops && tickCount % (quick ? 4 : 8) == 0) {
            int set = tickCount / (quick ? 4 : 8) % 3;
            if (whole(set)) level.playSound(null, home.x, home.y, home.z, set == LEGS ? SoundEvents.PACKED_MUD_STEP : set == HEAD ? SoundEvents.DECORATED_POT_STEP : SoundEvents.MUD_BRICKS_STEP, SoundSource.HOSTILE, 2.2f, 0.7f + set * 0.25f);
        }
        for (Echo e : List.copyOf(echoes)) {
            if (tickCount == e.when - WARNS) Echoes.show(level, e.from, e.at);
            if (tickCount > e.when - 20 && tickCount % 5 == 0) level.playSound(null, e.at.x, e.at.y, e.at.z, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.HOSTILE, 0.6f, 0.7f + (20 - (e.when - tickCount)) * 0.05f);
            if (tickCount < e.when) continue;
            echoes.remove(e);
            level.playSound(null, e.at.x, e.at.y, e.at.z, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1, 0.6f);
            Dancer hit = null;
            double best = 1.6;
            for (Dancer d : ring) if (d.up() && d.body != null) {
                double far = d.body.position().subtract(e.at).horizontalDistance();
                if (far < best) {
                    best = far;
                    hit = d;
                }
            }
            if (hit != null) fells(level, hit, 20, e.at.subtract(e.from), 1.4);
        }
    }

    private void state(Dancer d, int mood) {
        int to = mood | d.set << 2 | (d.set == HEAD && fetches > 0 || act() == Act.CATCHES && d.set == HEAD && since > 10 ? 16 : 0) | (quick ? 32 : 0) | (looksFor[d.set] > 0 || act() == Act.READIES ? 64 : 0);
        if (d.body.state() != to) d.body.state(to);
    }

    /** What the ring makes of it: a part that has had all the gold too long, or none that has had any. */
    private void lends(ServerLevel level) {
        int many = 0, one = -1;
        for (int k = 0; k < 3; k++) if (whole(k)) {
            many++;
            one = k;
        }
        aloneFor = many == 1 && one == alone ? aloneFor + 1 : 0;
        alone = many == 1 ? one : -1;
        if (swollen >= 0 && (many != 1 || one != swollen)) swollen = -1;
        if (swollen < 0 && aloneFor >= ticks("swells", 400)) {
            swollen = one;
            sound(SoundEvents.BLASTFURNACE_FIRE_CRACKLE, 3, 0.5f);
            for (ServerPlayer p : fighters(level)) says(p, "swells");
        }
        darkFor = many == 0 ? darkFor + 1 : 0;
        if (many > 0) quick = false;
        else if (darkFor >= ticks("quickens", 200) && !quick) {
            quick = true;
            for (ServerPlayer p : fighters(level)) says(p, "quickens");
        }
        wholeFor = many == 3 ? wholeFor + 1 : 0;
    }

    // ---- Where they look ----

    /** The spot a part's dancers have their eyes on. With all five it's true, and with one or two missing it's off to that side. */
    public Vec3 seen(int part, Vec3 at) {
        int many = 0, gap = -1, size = 0;
        for (Dancer d : ring) if (d.set == part && !d.bearer()) {
            size++;
            if (d.up()) many++;
            else if (gap < 0) gap = d.place;
        }
        if (many >= size || gap < 0) return at;
        Vec3 way = at.subtract(position()).multiply(1, 0, 1);
        way = way.length() < 0.1 ? way() : way.normalize();
        return at.add(new Vec3(way.z, 0, -way.x).scale(gap <= size / 2 ? 4 : -4));
    }

    private Vec3 look(int part, Vec3 at, int ticks) {
        looks[part] = seen(part, at);
        looksFor[part] = ticks;
        return looks[part];
    }

    private double reach(int part) {
        return swollen == part ? 1.5 : 1;
    }

    private double hard(int part, String what, double otherwise) {
        return Math.min(6, number(what, otherwise) + (swollen == part ? 1 : 0));
    }

    // ---- Each tick ----

    private void clears() {
        for (Dancer d : ring) if (d.body != null) d.body.discard();
        ring.clear();
        for (int k = 0; k < 3; k++) {
            if (parts[k] != null) parts[k].discard();
            parts[k] = null;
        }
        for (Prop p : new Prop[] {dish, mill, handle, chock, standard}) if (p != null) p.discard();
        dish = mill = handle = chock = standard = null;
        echoes.clear();
        falls.clear();
        pools.clear();
        pushers.clear();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel) clears();
        super.remove(reason);
    }

    @Override
    protected void alone(ServerLevel level) {
        clears();
        super.alone(level);
        rest = 40;
        swollen = alone = -1;
        aloneFor = darkFor = wholeFor = fetches = lame = 0;
        pushed = beam = 0;
        quick = danced = false;
        shows();
    }

    @Override
    public void begins(ServerLevel level) {
        if (act() != Act.WAITS) return;
        for (int s = 0; s < 3; s++) for (int more = 0; more < Math.min(2, fighters(level).size() - 1); more++) ring.add(new Dancer(s, 6 + more));
        rest = 50;
        act(Act.STANDS);
        level.playSound(null, home.x, home.y, home.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 3, 0.5f);
        for (ServerPlayer p : fighters(level)) says(p, "wakes");
    }

    @Override
    protected void fight(ServerLevel level) {
        if (dish == null || dish.isRemoved()) dish = Prop.put(level, this, "dish", home.add(0, 0, 5.1), 0, 1.2, 0.6);
        if (mill == null || mill.isRemoved()) mill = Prop.put(level, this, "mill", home, 0, 0.1, 0.1);
        dance(level);
        if (act() == Act.WAITS) {
            setPos(home.x, home.y, home.z);
            limbs(level);
            shows();
            return;
        }
        stand();
        if (act() != Act.SETS && act() != Act.STILL && act() != Act.GROUND && act() != Act.MELTS) lends(level);
        bellowRest--;
        comesDown(level);
        cools.removeIf(p -> {
            if (tickCount >= p.until) p.discard();
            return p.isRemoved();
        });
        switch (act()) {
            case STANDS, WALKS -> stands(level);
            case STAMPS -> stamps(level);
            case DRUMS -> drums(level);
            case TOSSES -> tosses(level);
            case CATCHES -> catches(level);
            case GLOWS -> glows(level);
            case SPITS -> spits(level);
            case BELLOWS -> bellows(level);
            case MELTS -> melts(level);
            case SOFT -> {
                if (since >= RISE) rests(10);
            }
            case READIES -> readies(level);
            case RUNS -> runs(level);
            case TOPPLES -> topples(level);
            case POURS -> pours(level);
            case SETS -> sets(level);
            case STILL -> still(level);
            case GROUND -> grinds(level);
            default -> {}
        }
        if (isRemoved()) return;
        if (since % 7 == 0) for (int k = 0; k < 3; k++) if (lit(k)) {
            Vec3 at = limb(k);
            level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 1, at.z, 2, 0.7, 0.5, 0.7, 0.01);
        }
        limbs(level);
        shows();
    }

    private Vec3 limb(int part) {
        Vec3 f = way();
        return switch (part) {
            case LEGS -> position();
            case HEAD -> position().add(f.scale(3.1)).add(0, 3, 0);
            default -> position().add(f.scale(-0.2)).add(0, 2.2, 0);
        };
    }

    private void limbs(ServerLevel level) {
        for (int k = 0; k < 3; k++) {
            Vec3 at = limb(k);
            if (parts[k] == null || parts[k].isRemoved()) parts[k] = Prop.put(level, this, "part", at, 0, k == HEAD ? 1.9 : 3.2, k == LEGS ? 2.1 : 2.5);
            parts[k].setPos(at);
        }
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (!Blows.fair(by)) return false;
        if (what == handle && act() == Act.GROUND) {
            pushes(level, by);
            return false;
        }
        if (held > 0) return false;
        if (what == chock) {
            loose(level);
            return true;
        }
        if (what != dish) return false;
        if (act() != Act.WAITS) return true;
        ItemStack s = by.getMainHandItem();
        if (!s.is(ItemTags.PIGLIN_LOVED) && !s.is(Items.GOLD_NUGGET)) {
            says(by, "dish");
            return true;
        }
        if (!by.hasInfiniteMaterials()) s.shrink(1);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.position().distanceTo(home) < INK) join(p);
        join(by);
        dish.state(1);
        begins(level);
        return true;
    }

    // ---- What it does next ----

    private void rests(int ticks) {
        rest = ticks;
        act(form() == 1 && lit(LEGS) ? Act.WALKS : Act.STANDS);
    }

    private void does(Act a) {
        before = last;
        last = a;
        act(a);
    }

    private boolean may(Act a) {
        return a != last || a != before;
    }

    /** Whoever last put one of its dancers down, or else whoever struck it. */
    private @Nullable ServerPlayer wants(ServerLevel level) {
        for (ServerPlayer p : fighters(level)) if (p.getUUID().equals(felled)) return p;
        return foe(level);
    }

    private void stands(ServerLevel level) {
        ServerPlayer foe = wants(level);
        if (foe == null) return;
        double far = foe.position().subtract(position()).horizontalDistance();
        if (form() == 1 && lit(LEGS)) {
            if (act() != Act.WALKS) {
                int was = rest - since;
                act(Act.WALKS);
                rest = Math.max(0, was);
            }
            Vec3 to = keep(seen(LEGS, foe.position()));
            if (to.subtract(position()).horizontalDistance() > 3.2) {
                goes(to, number("walks", 0.15), 6);
                // It goes through them, whoever they're dancing for.
                treads(level, Zone.disc(position().add(way().scale(1.2)), 1.7), 40);
            } else face(foe.position(), 5);
        } else {
            if (act() == Act.WALKS) {
                int was = rest - since;
                act(Act.STANDS);
                rest = Math.max(0, was);
            }
            if (lit(LEGS) || lit(HEAD) || lit(BODY)) face(foe.position(), 2);
        }
        if (since < rest) return;
        if (form() == 1 && wholeFor >= ticks("pours", 160)) {
            does(Act.POURS);
            return;
        }
        long sitting = ring.stream().filter(d -> d.out > 0).count();
        if (lit(HEAD) && sitting >= 4 && bellowRest <= 0) {
            bellowRest = ticks("bellow_rests", 300);
            does(Act.BELLOWS);
            return;
        }
        picks(level, foe, far);
    }

    private void picks(ServerLevel level, ServerPlayer foe, double far) {
        boolean close = far < 6, air = aloft(foe) && up(foe) > 20;
        Act best = null;
        double most = 0;
        for (Act a : new Act[] {Act.STAMPS, Act.DRUMS, Act.TOSSES, Act.CATCHES, Act.GLOWS, Act.SPITS, Act.READIES}) {
            int part = a == Act.STAMPS || a == Act.DRUMS || a == Act.READIES ? LEGS : a == Act.TOSSES || a == Act.CATCHES ? HEAD : BODY;
            if (!lit(part) || !may(a)) continue;
            double likes = switch (a) {
                case STAMPS -> close && !air ? 1 : 0.05;
                case DRUMS -> close ? 0.35 : 1;
                case TOSSES -> close ? foe.isBlocking() ? 2.5 : 1 : 0;
                case CATCHES -> close ? 0.15 : 1;
                case GLOWS -> close ? 0.9 : 0;
                case SPITS -> (close ? 0.3 : 1) * (air || eats(foe) ? 2.5 : 1);
                case READIES -> form() == 1 ? far > 9 ? 1.8 : 0.35 : 0;
                default -> 0;
            } * (a == last ? 0.4 : 1) * (0.4 + random.nextDouble());
            if (likes > most) {
                most = likes;
                best = a;
            }
        }
        if (best == null) {
            rest = since + 20;
            return;
        }
        again();
        goal = foe.position();
        does(best);
    }

    private Vec3 keep(Vec3 at) {
        Vec3 off = at.subtract(home).multiply(1, 0, 1);
        if (off.length() > 11.5) off = off.normalize().scale(11.5);
        return home.add(off);
    }

    // ---- The legs ----

    private void stamps(ServerLevel level) {
        ServerPlayer foe = wants(level);
        if (since == 1 && foe != null) goal = look(LEGS, foe.position(), STAMP + 4);
        if (since < STAMP) face(goal, 8);
        double r = 5 * reach(LEGS);
        if (since == 4) from = position().add(goal.subtract(position()).multiply(1, 0, 1).normalize().scale(2.2));
        if (since == 4) mark(level, Zone.disc(from, r), STAMP - 4);
        if (since == STAMP) {
            Zone z = Zone.disc(from, r).tall(1.5, 0.9);
            strike(level, z, hard(LEGS, "stamp", 4), false, 0.5, 0.45);
            treads(level, Zone.disc(from, Math.min(r, 3)), 40);
            Blows.ripple(level, from, r, 0.4);
            sound(SoundEvents.ANVIL_LAND, 2.4f, 0.4f);
        }
        if (since >= STAMP_ENDS) rests(24);
    }

    /** Both forefeet, and the vault feels it. */
    private void drums(ServerLevel level) {
        if (since % 6 == 2 && since < DRUM) sound(SoundEvents.ANVIL_LAND, 1.4f, 0.55f);
        if (since == DRUM) {
            sound(SoundEvents.ANVIL_LAND, 2.4f, 0.4f);
            int n = 0;
            for (ServerPlayer p : fighters(level)) {
                Vec3 at = look(LEGS, p.position(), 40);
                double a = random.nextDouble() * Math.PI * 2;
                for (int k = 0; k < 3; k++) stone(level, at.add(k == 0 ? Vec3.ZERO : new Vec3(Math.cos(a + k * 2.6) * 3.4, 0, Math.sin(a + k * 2.6) * 3.4)), tickCount + 24 + k * 5, n);
                n++;
            }
        }
        if (since >= DRUM_ENDS) rests(24);
    }

    private void stone(ServerLevel level, Vec3 at, int when, int nth) {
        Vec3 on = new Vec3(at.x, Math.min(home.y, at.y), at.z);
        double r = 1.7 * reach(LEGS);
        mark(level, Zone.disc(new Vec3(on.x, home.y, on.z), r), when - tickCount);
        falls.add(new Falls(new Vec3(on.x, home.y, on.z), when, -1));
        Prop s = Prop.put(level, this, "stone", new Vec3(on.x, home.y + 16, on.z), random.nextFloat() * 360, r, r);
        s.fly(new Vec3(on.x, home.y, on.z), when - tickCount, 0);
    }

    // ---- The head ----

    private void tosses(ServerLevel level) {
        ServerPlayer foe = wants(level);
        if (since == 1 && foe != null) goal = look(HEAD, foe.position(), TOSS + 4);
        if (since < 8) face(goal, 14);
        double r = 6 * reach(HEAD) + 1.6;
        if (since == 8) mark(level, Zone.fan(position(), getYRot(), r, 55), TOSS - 8);
        if (since == TOSS) {
            sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4f, 0.4f);
            Zone z = Zone.fan(position(), getYRot(), r, 55);
            for (ServerPlayer p : strike(level, z, hard(HEAD, "toss", 5), true, 0.9, 0.5)) p.syncVelocity = true;
            treads(level, Zone.fan(position(), getYRot(), Math.min(r, 6), 40), 40);
        }
        if (since >= TOSS_ENDS) rests(24);
    }

    /** A shield saves whoever holds it, but not from going up. */
    @Override
    protected void blocked(ServerLevel level, ServerPlayer p) {
        if (act() == Act.TOSSES) Blows.push(p, p.position().subtract(position()), 1.25, 0.55);
    }

    /** Its bearer throws the standard up, and it catches it. */
    private void catches(ServerLevel level) {
        ServerPlayer foe = wants(level);
        if (since == 1) {
            Dancer d = bearer(HEAD);
            if (standard != null) standard.discard();
            standard = d == null || d.body == null ? null : Prop.put(level, this, "standard", d.body.position().add(0, 3, 0), 0, 0.4, 0.4);
            if (standard != null) standard.state(HEAD);
        }
        if (since < CATCH && foe != null) {
            goal = look(HEAD, foe.position(), 6);
            face(goal, 10);
        }
        Vec3 horns = position().add(way().scale(3.4)).add(0, 5.2, 0);
        if (since == 12 && standard != null) standard.fly(horns, CATCH - 12, 3);
        if (since > CATCH && since < FLING && standard != null) standard.setPos(horns);
        if (since == CATCH) {
            sound(SoundEvents.ANVIL_PLACE, 1.6f, 1.4f);
            mark(level, Zone.lane(position(), getYRot(), 24 * reach(HEAD), 2), FLING - CATCH);
        }
        if (since == FLING) {
            sound(SoundEvents.TRIDENT_THROW.value(), 2.4f, 0.6f);
            strike(level, Zone.lane(position(), getYRot(), 24 * reach(HEAD), 2).tall(1.5, 6), hard(HEAD, "flung", 4), true, 0.8, 0.3);
            treads(level, Zone.lane(position(), getYRot(), 12, 1.6), 40);
            fetches = ticks("fetch", 140);
            if (standard != null) {
                Vec3 to = position().add(way().scale(24)).subtract(home).multiply(1, 0, 1);
                if (to.length() > FLOOR - 1) to = to.normalize().scale(FLOOR - 1);
                standard.setYRot(getYRot());
                standard.fly(home.add(to), 5, 0);
            }
        }
        if (since >= CATCH_ENDS) rests(24);
    }

    private @Nullable Dancer bearer(int set) {
        for (Dancer d : ring) if (d.set == set && d.bearer()) return d;
        return null;
    }

    private void bellows(ServerLevel level) {
        if (since == 14) sound(SoundEvents.RAVAGER_ROAR, 3, 0.5f);
        if (since == BELLOW) for (Dancer d : ring) if (d.out > 1) d.out = 1;
        if (since >= BELLOW_ENDS) rests(30);
    }

    // ---- The body ----

    private void glows(ServerLevel level) {
        double r = 4 * reach(BODY) + 0.6;
        if (since == 1) {
            look(BODY, position(), GLOW);
            mark(level, Zone.disc(position(), r), GLOW);
            sound(SoundEvents.BLASTFURNACE_FIRE_CRACKLE, 3, 0.6f);
        }
        if (since >= GLOW && since < GLOW + 60) {
            if ((since - GLOW) % 20 == 0) {
                again();
                sound(SoundEvents.FIRE_EXTINGUISH, 1.4f, 0.5f);
                strike(level, Zone.disc(position(), r).tall(2, 9), swollen == BODY ? 1.5 : number("glow", 1), false, 0, 0);
                mark(level, Zone.disc(position(), r), 18);
            }
            if (since % 2 == 0) level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1.5, getZ(), 10, r * 0.4, 1, r * 0.4, 0.02);
        }
        if (since >= GLOW_ENDS) rests(24);
    }

    private void spits(ServerLevel level) {
        ServerPlayer foe = wants(level);
        for (int k = 0; k < 3; k++) {
            int out = SPIT + SPIT_EACH * k;
            if (since == out - 6 && foe != null) {
                goal = look(BODY, foe.position(), 14);
                Vec3 on = new Vec3(goal.x, home.y, goal.z);
                mark(level, Zone.disc(on, 1.8 * reach(BODY)), 18);
                falls.add(new Falls(on, tickCount + 18, k));
            }
            if (since == out) {
                Vec3 mouth = position().add(way().scale(3.6)).add(0, 3.6, 0);
                Prop g = Prop.put(level, this, "glob", mouth, 0, 0.8, 0.8);
                g.fly(new Vec3(goal.x, home.y, goal.z), 12, 3);
                sound(SoundEvents.LAVA_POP, 2, 0.5f);
            }
        }
        if (since < SPIT + SPIT_EACH * 2) face(goal, 8);
        if (since >= SPIT_ENDS) rests(24);
    }

    /** Whatever's on its way down, and the pools there are. */
    private void comesDown(ServerLevel level) {
        for (Falls f : List.copyOf(falls)) {
            if (tickCount < f.when) continue;
            falls.remove(f);
            boolean gold = f.nth >= 0;
            again();
            double r = gold ? 1.8 * reach(BODY) : 1.7 * reach(LEGS);
            // A stone meets whoever's in the air on its way.
            strike(level, Zone.disc(f.at, r).tall(2, gold ? 4 : 14), gold ? hard(BODY, f.nth == 2 ? "spit_last" : "spit", f.nth == 2 ? 2 : 3) : hard(LEGS, "stone", 3), false, 0.2, 0.1);
            level.playSound(null, f.at.x, f.at.y, f.at.z, gold ? SoundEvents.LAVA_EXTINGUISH : SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.6f, 0.6f);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, (gold ? Blocks.GOLD_BLOCK : Blocks.DEEPSLATE).defaultBlockState()), f.at.x, f.at.y + 0.3, f.at.z, 26, r * 0.4, 0.3, r * 0.4, 0.1);
            if (gold) pools.put(f.at, tickCount + ticks("pool", 100));
        }
        pools.values().removeIf(until -> until <= tickCount);
        for (Vec3 at : pools.keySet()) {
            if (tickCount % 5 == 0) level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.1, at.z, 1, 0.6, 0, 0.6, 0);
            for (ServerPlayer p : fighters(level)) if ((tickCount + p.getId()) % 20 == 0 && Zone.disc(at, 1.6).tall(1, 0.3).holds(p)) Blows.hit(level, damageSources().source(CRUSH, this), p, number("pool_burns", 1));
        }
    }

    @Override
    protected void lands(ServerLevel level, Prop what) {
        if (what.kind().equals("stone")) what.discard();
        // A glob is a pool from here on, for as long as it's hot.
        if (what.kind().equals("glob")) {
            what.state(1);
            what.until = tickCount + ticks("pool", 100);
            cools.add(what);
        }
    }

    private final List<Prop> cools = new ArrayList<>();

    // ---- Molten ----

    /** It loses its shape and runs down a channel, and stands up at the end of it. */
    private void melts(ServerLevel level) {
        if (since == 1) {
            swollen = -1;
            echoes.clear();
            falls.clear();
            for (Dancer d : ring) if (d.out > 1) d.out = 1;
            if (dish != null) dish.state(2);
            sound(SoundEvents.BLASTFURNACE_FIRE_CRACKLE, 4, 0.4f);
            for (ServerPlayer p : fighters(level)) says(p, "melts");
            from = position();
        }
        if (since == 40) sound(SoundEvents.LAVA_POP, 3, 0.4f);
        if (since > 40) setPos(from.lerp(home.add(0, 0, 12), Math.min(1, (since - 40) / 50.0)));
        if (since < MELT) return;
        form(1);
        setPos(home.x, home.y, home.z + 12);
        turn(180);
        act(Act.SOFT);
    }

    /** All three have been lit too long to hold. Down two of the channels at once, and up at the end of one. */
    private void pours(ServerLevel level) {
        if (since == 1) {
            from = position();
            ServerPlayer foe = wants(level);
            Vec3 at = foe == null ? home.add(0, 0, 9) : foe.position();
            goal = channel(at, 0);
            wholeFor = 0;
            for (Vec3 way : new Vec3[] {goal, channel(at, 1)}) mark(level, Zone.lane(home, home.add(way.scale(FLOOR)), 2), POUR);
            sound(SoundEvents.BLASTFURNACE_FIRE_CRACKLE, 4, 0.4f);
            other = channel(at, 1);
        }
        if (since <= POUR) {
            setPos(from.lerp(home, Math.clamp((since - 8) / (double) (POUR - 8), 0, 1)));
            return;
        }
        double t = Math.min(1, (since - POUR) / (double) (POURED - POUR));
        setPos(home.add(goal.scale(12 * t)));
        for (Vec3 way : new Vec3[] {goal, other}) {
            strike(level, Zone.lane(home, home.add(way.scale(FLOOR * Math.min(1, t * 1.25))), 2).tall(1, 0.6), number("pour", 6), false, 0.5, 0.35);
            Vec3 at = home.add(way.scale(FLOOR * t));
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GOLD_BLOCK.defaultBlockState()), at.x, at.y + 0.2, at.z, 14, 0.7, 0.2, 0.7, 0.1);
            level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.2, at.z, 3, 0.6, 0.1, 0.6, 0);
        }
        treads(level, Zone.disc(position(), 1.8), 40);
        if (since < POURED) return;
        turn(Zone.yaw(goal.scale(-1)));
        act(Act.SOFT);
    }

    private Vec3 other = Vec3.ZERO;

    /** Which way the nth nearest of the channels to a place goes out from the middle. */
    private Vec3 channel(Vec3 at, int nth) {
        List<Vec3> all = new ArrayList<>(List.of(new Vec3(1, 0, 0), new Vec3(-1, 0, 0), new Vec3(0, 0, 1), new Vec3(0, 0, -1)));
        Vec3 to = at.subtract(home);
        all.sort(java.util.Comparator.comparingDouble(w -> -w.dot(to)));
        return all.get(nth);
    }

    /** They've all stopped, and they're all looking the same way. */
    private void readies(ServerLevel level) {
        ServerPlayer foe = wants(level);
        if (since < FIXED) {
            if (foe != null) goal = seen(LEGS, foe.position());
            face(goal, 14);
        }
        if (since == FIXED) mark(level, Zone.lane(position(), getYRot(), 16 * reach(LEGS), 3), READY - FIXED);
        if (since < READY) return;
        again();
        from = position();
        goal = position().add(way().scale(16 * reach(LEGS)));
        broke = false;
        sound(SoundEvents.RAVAGER_ROAR, 2.4f, 0.8f);
        does(Act.RUNS);
    }

    private boolean broke;

    private void runs(ServerLevel level) {
        double pace = 16 * reach(LEGS) / RUN;
        push(way(), pace);
        Zone z = Zone.disc(position().add(way().scale(1.6)), 1.8);
        strike(level, z, lit(HEAD) ? hard(LEGS, "run", 6) : number("run_blind", 4), true, 1.4, 0.45);
        treads(level, z, 40);
        if (since % 4 == 0) sound(SoundEvents.ANVIL_LAND, 1.4f, 0.6f);
        inInk = position().subtract(home).horizontalDistance() > FLOOR + 0.3;
        // Its legs were lent to it by what it has just run over.
        if (!whole(LEGS)) broke = true;
        if (inInk || broke) {
            if (inInk) {
                lame = ticks("lame", 80);
                sound(SoundEvents.GENERIC_SPLASH, 3, 0.5f);
                level.sendParticles(ParticleTypes.SQUID_INK, getX(), getY() + 0.4, getZ(), 40, 1.6, 0.4, 1.6, 0.1);
            }
            act(Act.TOPPLES);
            return;
        }
        if (since >= RUN) rests(20);
    }

    private void topples(ServerLevel level) {
        if (since == 1) sound(SoundEvents.ANVIL_LAND, 3, 0.3f);
        if (since <= 8 && !inInk) {
            push(way(), 0.5);
            treads(level, Zone.disc(position().add(way()), 1.8), 40);
        }
        // It won't lie in the ink for longer than it has to.
        if (since < DOWN + 14) return;
        inInk = false;
        rests(20);
    }

    // ---- The mill ----

    /** It's done, and it goes back to where it was in the dance. */
    private void sets(ServerLevel level) {
        if (since == 1) {
            swollen = -1;
            falls.clear();
            echoes.clear();
        }
        Vec3 off = position().subtract(home).multiply(1, 0, 1);
        double a = off.length() < 0.5 ? 0 : Math.atan2(off.z, off.x);
        Vec3 to = home.add(Math.cos(a) * TRACK, 0, Math.sin(a) * TRACK);
        boolean there = to.subtract(position()).horizontalDistance() < 0.3;
        if (!there && since < 160) {
            walk(to, 0.13, 6);
            return;
        }
        float along = Zone.yaw(new Vec3(-Math.sin(a), 0, Math.cos(a)));
        turn(along, 9);
        if (Math.abs(Mth.wrapDegrees(getYRot() - along)) > 1 && since < 240) return;
        setPos(to.x, home.y, to.z);
        pushed = 0;
        wants = 0;
        // One stone's just past it, and the other's across from it.
        beam = a - 0.35;
        clock = ticks("dances_back", 1200);
        level.playSound(null, home.x, home.y, home.z, SoundEvents.DECORATED_POT_SHATTER, SoundSource.HOSTILE, 3, 0.4f);
        for (ServerPlayer p : fighters(level)) says(p, "still");
        act(Act.STILL);
    }

    private Vec3 end() {
        return home.add(Math.cos(beam) * BEAM, 0, Math.sin(beam) * BEAM);
    }

    private void still(ServerLevel level) {
        if (chock == null || chock.isRemoved()) chock = Prop.put(level, this, "chock", end(), (float) Math.toDegrees(beam) - 90, 1.4, 1.2);
        mill.setYRot((float) Math.toDegrees(beam) - 90);
        if (tickCount % 20 == 0) level.sendParticles(ParticleTypes.WAX_ON, chock.getX(), chock.getY() + 0.7, chock.getZ(), 5, 0.4, 0.4, 0.4, 0);
        tiresOf(level);
    }

    /** Nobody has turned it, so they have it up and dancing again. Once. */
    private void tiresOf(ServerLevel level) {
        if (danced || --clock > 0) return;
        danced = true;
        pushed = beam = 0;
        if (chock != null) chock.discard();
        if (handle != null) handle.discard();
        chock = handle = null;
        mill.state(0);
        for (Dancer d : ring) if (d.out > 1) d.out = 1;
        setHealth(getMaxHealth() * 0.2f);
        for (ServerPlayer p : fighters(level)) says(p, "again");
        rests(40);
    }

    private void loose(ServerLevel level) {
        if (act() != Act.STILL || chock == null) return;
        level.playSound(null, chock.blockPosition(), SoundEvents.WOOD_BREAK, SoundSource.HOSTILE, 2, 0.5f);
        level.playSound(null, home.x, home.y, home.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 3, 0.4f);
        chock.discard();
        chock = null;
        mill.state(1);
        handle = Prop.put(level, this, "handle", end(), 0, 1.6, 1.7);
        for (ServerPlayer p : fighters(level)) says(p, "beam");
        act(Act.GROUND);
    }

    /** Somebody has hold of the beam's end. It goes as far as they walk, and only against the way the dance went. */
    private void pushes(ServerLevel level, ServerPlayer by) {
        Vec3 is = by.position().subtract(home).multiply(1, 0, 1), was = pushers.put(by.getUUID(), is);
        Integer when = pushedAt.put(by.getUUID(), tickCount);
        if (was == null || when == null || tickCount - when > 8 || since < 20) return;
        Vec3 mid = is.add(was).scale(0.5);
        double r = Math.max(4, mid.length()), a = Math.atan2(mid.z, mid.x);
        double by1 = is.subtract(was).dot(new Vec3(-Math.sin(a), 0, Math.cos(a))) / r;
        if (by1 > 0.012) {
            says(by, "wrong");
            level.playSound(null, handle.blockPosition(), SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.HOSTILE, 1, 0.4f);
        }
        if (by1 < 0) wants += Math.min(-by1, 0.045 * Math.max(1, tickCount - when));
        clock = Math.max(clock, 400);
    }

    private void grinds(ServerLevel level) {
        double step = Math.min(wants, number("beam", 0.05));
        wants -= step;
        pushed += step;
        beam -= step;
        mill.setYRot((float) Math.toDegrees(beam) - 90);
        handle.setPos(end());
        if (step > 0.002 && tickCount % 6 == 0) level.playSound(null, home.x, home.y, home.z, SoundEvents.GRINDSTONE_USE, SoundSource.HOSTILE, 2, 0.4f);
        double under = pushed % Math.PI;
        if (step > 0 && (under > Math.PI - 0.6 || pushed > 0 && under < 0.2)) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GOLD_BLOCK.defaultBlockState()), getX(), getY() + 0.6, getZ(), 12, 1.2, 0.4, 1.2, 0.05);
        if (pushed < Math.PI * 2 - 0.02) {
            tiresOf(level);
            return;
        }
        setHealth(0);
        die(lastBlow != null ? lastBlow : damageSources().generic());
    }

    public double pushed() {
        return pushed;
    }

    @Override
    protected int dying() {
        return 90;
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (!(level() instanceof ServerLevel level) || home == null || isRemoved()) return;
        // They come to the edge and drink.
        for (Dancer d : ring) if (d.body != null) {
            Vec3 off = d.body.position().subtract(home).multiply(1, 0, 1), to = home.add(off.normalize().scale(FLOOR - 0.6));
            Vec3 left = to.subtract(d.body.position());
            if (left.length() > 0.15) d.body.setPos(d.body.position().add(left.normalize().scale(Math.min(0.14, left.length()))));
            d.body.setYRot(Zone.yaw(off));
            d.body.state((left.length() > 0.15 ? LEAVES : LIES) | d.set << 2);
        }
        double a = random.nextDouble() * Math.PI * 2, r = FLOOR + random.nextDouble() * 4;
        level.sendParticles(ParticleTypes.WAX_ON, home.x + Math.cos(a) * r, home.y - 0.05, home.z + Math.sin(a) * r, 3, 0.8, 0.05, 0.8, 0);
        level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.GOLD_BLOCK.defaultBlockState()), home.x + Math.cos(a) * r, home.y + 2.4, home.z + Math.sin(a) * r, 3, 1, 0.6, 1, 0);
        if (deathTime == 60) level.playSound(null, home.x, home.y, home.z, SoundEvents.GENERIC_DRINK.value(), SoundSource.HOSTILE, 3, 0.6f);
    }

    @Override
    protected void gone(ServerLevel level) {
        super.gone(level);
        spills(level, "hod_hall", home.add(0, 0.5, 0), 4);
    }
}
