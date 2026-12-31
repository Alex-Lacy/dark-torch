package darktorch.garden.goat;

import darktorch.abyss.kin.Quiet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A goat's body, while somebody's near enough to see it. It's never written to disk, and it goes the moment {@link Views} doesn't know it:
 * the goat itself is a {@link GoatRecord}. It isn't one of Minecraft's goats, or the Altar would take it for an offering.
 * It never walks: whatever moves it is a {@link Hop}.
 */
public final class Kid extends Quiet {
    /** What it can be doing, and how long that takes in ticks; 0 goes on until it's told something else. */
    public enum Act {
        IDLE(0), LICK(46), SHIVER_POP(34), STAGGER(40), PROUD(52), INVITE(56), LAUGH(40), EAGER(0), BUTT(22), NAP(0), MUNCH(0), GREET(34), SNEEZE(28), SWELL(48), SHAKE_DRY(32), PLAY_DEAD(68),
        FLUB_SCRABBLE(54), FLUB_SIT(50), TUG(56), WATCH(0), LIP_LICK(42), FLARE(34), SHAKE_HEAD(24), STAMP_LAND(18), LEAVE(88), PAW(42), BRISTLE(30), SLIDE(0), TILT(16), HORNS_COME_IN(60);

        public final int ticks;

        Act(int ticks) {
            this.ticks = ticks;
        }
    }

    /** What one hop can cover: the gap between two blocks, a rise, and a fall. */
    public static final double HOP_FAR = 4, HOP_UP = 2, HOP_DOWN = 4;

    private static final EntityDataAccessor<String> RECORD = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> WORN = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT), LEAD = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT),
            FRONT = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT), MIDDLE = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT), BACK = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT),
            HOP = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT), TRICK = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT), LADEN = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT),
            FLARES = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT), OWNER = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT),
            HORNS = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT), RIPE = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT);
    /** From its lowest bit: whether it has the bell, and then seven bits to a patch, its mark and whether it's stitched. */
    private static final EntityDataAccessor<Long> FAMILY = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.LONG);
    /** The colours of its beads, the last so many of them, each as a hexadecimal number. */
    private static final EntityDataAccessor<String> BEADS = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.STRING);
    /** As many beads as there's room for on its thread, and what bone looks like. */
    public static final int THREAD = 7;
    private static final int BONE = 0xECE2CC;
    private static final EntityDataAccessor<Boolean> OLD = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.BOOLEAN), GLINTS = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.BOOLEAN);
    /** The block a hop ends on. Its {@link #HOP} says the rest. A position of floats would be half a block out in the Abyss. */
    private static final EntityDataAccessor<BlockPos> STAND = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.BLOCK_POS);

    private static final int NOBODY = -1;
    /** Ticks its buds take to lean another way. */
    private static final int LEANS = 80;
    private final float[] leans = new float[GoatRecord.KINDS], leaned = new float[GoatRecord.KINDS];
    /** Its horns are waiting for their moment. They've grown since it was last looked at, and it hasn't tossed them yet. */
    private boolean buds, tosses, changing, bare;
    private static final long BARE = 1L << 62;
    private int longest = -1;

    private @Nullable UUID of;
    private @Nullable Object holder;
    private @Nullable Hop hop;
    private int hopped, seenHop, count;
    private @Nullable BlockPos stands, left, ledge, back;
    private @Nullable Mark forNow;
    /** What it does on its next hop, and how often it still hops on the spot after this one. */
    private @Nullable Flourish trick;
    private int again;
    /** Ticks for which the light it has seen is still in its third eye. */
    private int glint;
    /** Ticks until it does the same hop over again, and the hop. */
    private int echo;
    private @Nullable Hop echoes;
    /** What it did before this, for a client to fade out of. */
    private Act was = Act.IDLE, seen = Act.IDLE;
    private int wasFrom, seenFrom;
    /** Which way it stood when it began to take its leave. */
    private float bowed;
    private Act then = Act.IDLE;
    final Idle idle = new Idle(this);

    public Kid(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RECORD, "");
        builder.define(WORN, 0);
        builder.define(LEAD, -1);
        builder.define(FRONT, 0);
        builder.define(MIDDLE, 0);
        builder.define(BACK, 0);
        builder.define(BEADS, "");
        builder.define(OLD, false);
        builder.define(HOP, 0);
        builder.define(TRICK, 0);
        builder.define(LADEN, 0);
        builder.define(FLARES, 0);
        builder.define(GLINTS, false);
        builder.define(OWNER, NOBODY);
        builder.define(HORNS, 0);
        builder.define(RIPE, 0);
        builder.define(FAMILY, 0L);
        builder.define(STAND, BlockPos.ZERO);
    }

    // ---- Its record ----

    /** Makes it the body of a goat. */
    void wears(GoatRecord g) {
        of = g.id;
        entityData.set(RECORD, g.id.toString());
        looks(g);
    }

    private void looks(GoatRecord g) {
        int worn = g.packed();
        if (forNow != null) worn = worn & ~(0xFF << forNow.place.ordinal() * 8) | forNow.ordinal() + 1 << forNow.place.ordinal() * 8;
        entityData.set(WORN, worn);
        entityData.set(LEAD, g.lead);
        entityData.set(FRONT, g.blanket[0]);
        entityData.set(MIDDLE, g.blanket[1]);
        entityData.set(BACK, g.blanket[2]);
        entityData.set(BEADS, String.join(" ", g.beads.subList(Math.max(0, g.beads.size() - THREAD), g.beads.size()).stream().map(c -> Integer.toHexString((c == -1 ? BONE : c) & 0xFFFFFF)).toList()));
        entityData.set(OLD, g.old);
        entityData.set(LADEN, g.laden() ? (g.ladenHorns ? 1 : 0) | (g.ladenEyes ? 2 : 0) : 0);
        raised(g);
    }

    /** What its life and its mother have made of it. */
    private void raised(GoatRecord g) {
        boolean set = g.family.horns != Family.NONE;
        int horns = (set ? g.family.horns : g.leaning()) + 1 | (set && !buds ? 8 : 0) | g.hornLength() << 4;
        if (set && longest >= 0 && g.hornLength() > longest) tosses = true;
        longest = set ? g.hornLength() : -1;
        for (HopKind k : HopKind.values()) horns |= (g.canBeSure(k) ? 1 << 8 + k.ordinal() : 0) | (g.sure(k) ? 1 << 16 + k.ordinal() : 0);
        entityData.set(HORNS, g.old ? 0 : horns);
        int ripe = 0;
        for (Mark.Place p : Mark.Place.values()) if (worn(p) instanceof Mark m) ripe |= g.worn(m) << p.ordinal() * 2;
        entityData.set(RIPE, ripe);
        long family = (g.family.belled && !changing ? 1 : 0) | (bare ? BARE : 0);
        for (int k = 0; k < Math.min(Family.PATCHES, g.family.patches.size()); k++) {
            Family.Patch p = g.family.patches.get(k);
            family |= (long) (p.mark().ordinal() + 1 << 1 | (p.stitched() ? 1 : 0)) << 1 + k * 7;
        }
        entityData.set(FAMILY, family);
    }

    /** It's still seen with its buds, though its horns have set. */
    void budsStill(boolean is) {
        if (buds == is) return;
        buds = is;
        refresh();
    }

    /** How far its buds lean to a shape, 0 to 1, as whoever's looking sees it: it takes them a while to come round. */
    public float leans(int shape, float partial) {
        return Mth.lerp(partial, leaned[shape], leans[shape]);
    }

    private void leans() {
        for (int k = 0; k < leans.length; k++) {
            float to = k == horns() ? 1 : 0;
            leaned[k] = leans[k];
            leans[k] = tickCount < 5 ? to : Mth.approach(leans[k], to, 1f / LEANS);
        }
    }

    /** The shape its horns have, or lean to while they're buds, as {@link HopKind} numbers them. 0 is prongs, and -1 no shape yet. */
    public int horns() {
        return (entityData.get(HORNS) & 7) - 1;
    }

    /** They've come in, and won't change. */
    public boolean hornsSet() {
        return (entityData.get(HORNS) & 8) != 0;
    }

    public int hornLength() {
        return entityData.get(HORNS) >> 4 & 7;
    }

    /** Whether it could be sure of a kind of hop, and whether it is. */
    public boolean canBeSure(int kind) {
        return (entityData.get(HORNS) >> 8 + kind & 1) != 0;
    }

    public boolean sure(int kind) {
        return (entityData.get(HORNS) >> 16 + kind & 1) != 0;
    }

    /** How ripe the mark at a place is shown, 0 to 2. */
    public int ripe(Mark.Place at) {
        return entityData.get(RIPE) >> at.ordinal() * 2 & 3;
    }

    /** It's still seen as it was, though it has taken the bell. */
    void changes(boolean is) {
        changing = is;
        refresh();
    }

    /** Its blanket isn't on it yet. */
    void bare(boolean is) {
        bare = is;
        refresh();
    }

    public boolean bare() {
        return (entityData.get(FAMILY) & BARE) != 0;
    }

    public boolean belled() {
        return (entityData.get(FAMILY) & 1) != 0;
    }

    /** Its mothers' patches, the oldest first. */
    public List<Family.Patch> patches() {
        List<Family.Patch> all = new ArrayList<>();
        for (long left = (entityData.get(FAMILY) & ~BARE) >> 1; left != 0; left >>= 7) if (Mark.worn((int) (left >> 1 & 63), Mark.Place.values()[0]) instanceof Mark m) all.add(new Family.Patch(m, (left & 1) != 0));
        return all;
    }

    /** Makes it look as its record says now. */
    public void refresh() {
        GoatRecord g = goat();
        if (g != null) looks(g);
    }

    /** Shows a mark in its place whatever's worn there, until it's told null. Its record isn't touched. */
    void wearsForNow(@Nullable Mark mark) {
        forNow = mark;
        refresh();
    }

    /** Its record, on the server. Never null while it lives: a body without one goes. */
    public GoatRecord goat() {
        return Fold.of(((ServerLevel) level()).getServer()).get(of);
    }

    /** Whose body it is, on the server. */
    public @Nullable UUID of() {
        return of;
    }

    public String record() {
        return entityData.get(RECORD);
    }

    public @Nullable Mark worn(Mark.Place at) {
        return Mark.worn(entityData.get(WORN), at);
    }

    /** The place whose mark leads, or -1. */
    public int lead() {
        return entityData.get(LEAD);
    }

    /** The blanket's bands, from the front. */
    public int band(int k) {
        return entityData.get(k == 0 ? FRONT : k == 1 ? MIDDLE : BACK);
    }

    /** The colours of the beads it wears. */
    public int[] beads() {
        String all = entityData.get(BEADS);
        return all.isEmpty() ? new int[0] : java.util.Arrays.stream(all.split(" ")).mapToInt(c -> Integer.parseInt(c, 16)).toArray();
    }

    public boolean old() {
        return entityData.get(OLD);
    }

    /** It wears the seven small horns, or the seven eyes, of one that has carried every floor. */
    public boolean ladenHorns() {
        return (entityData.get(LADEN) & 1) != 0;
    }

    public boolean ladenEyes() {
        return (entityData.get(LADEN) & 2) != 0;
    }

    // ---- What it's doing ----

    /** Starts something now, from its beginning. In the air it waits for the ground, but for a slide, which begins there and goes on after. */
    public void play(Act act) {
        if (hop != null && act != Act.SLIDE) then = act;
        else act(act.ordinal());
    }

    public Act playing() {
        return Act.values()[Mth.clamp(act(), 0, Act.values().length - 1)];
    }

    /** One of its marks swells, and no other. */
    void flares(Mark mark) {
        entityData.set(FLARES, mark.ordinal() + 1);
        play(Act.FLARE);
    }

    /** The mark that swells, or null for all it wears. */
    public @Nullable Mark flaring() {
        int k = entityData.get(FLARES);
        return k < 1 || k > Mark.values().length ? null : Mark.values()[k - 1];
    }

    /** For so many ticks a light it's looking at is seen in its third eye. */
    void glints(int ticks) {
        glint = ticks;
        entityData.set(GLINTS, ticks > 0);
    }

    public boolean glints() {
        return entityData.get(GLINTS);
    }

    public Act before() {
        return was;
    }

    /** Ticks since that began. */
    public int beforeFor() {
        return tickCount - wasFrom;
    }

    /** In the middle of a hop, or of something that ends by itself. */
    public boolean busy() {
        return hop != null || back != null || echo > 0 || playing().ticks > 0;
    }

    public void face(Entity at) {
        if (hop == null) faces(at.position().subtract(position()));
    }

    private void faces(Vec3 way) {
        if (way.horizontalDistanceSqr() < 1.0E-4) return;
        setYRot((float) (Mth.atan2(-way.x, way.z) * Mth.RAD_TO_DEG));
        yBodyRot = yHeadRot = getYRot();
    }

    /** A game takes it: it chooses nothing for itself until it's let go. */
    public void hold(@Nullable Object by) {
        holder = by;
    }

    public void release(Object by) {
        if (holder == by) holder = null;
    }

    public @Nullable Object heldBy() {
        return holder;
    }

    // ---- Hopping ----

    /** One pronk to stand on top of a block, in the way it moves every day. False if it can't: too far, or no room. */
    public boolean hop(BlockPos stand, int flub) {
        return hop(stand, flub, style());
    }

    /** The same, in a style of the caller's choosing, as {@link GoatRecord#practised} numbers them. */
    public boolean hop(BlockPos stand, int flub, int style) {
        if (hop != null || !(level() instanceof ServerLevel) || !(onGround() || stands != null)) return false;
        Hop h = flub == 0 && trick != null ? plan(stand, 0, Hop.PLAIN, trick) : null;
        if (h == null) h = plan(stand, flub, style, null);
        if (h == null) return false;
        trick = null;
        again = h.trick() == Flourish.BOUNCE ? 2 : h.trick() == Flourish.SECOND ? 1 : 0;
        echo = 0;
        entityData.set(TRICK, h.trick() == null ? 0 : h.trick().ordinal() + 1);
        entityData.set(STAND, stand.immutable());
        entityData.set(HOP, pack(h, ++count));
        begins(h, stand.immutable());
        return true;
    }

    /** Whether a plain hop would take it there from where it stands. */
    boolean could(BlockPos stand) {
        return plan(stand, 0, Hop.PLAIN, null) != null;
    }

    /** Its next hop is one of the tricks its owner's goats know, if they know any. An old goat only does its own. */
    void flourishes() {
        GoatRecord g = goat();
        List<Flourish> knows = g == null ? List.of() : Fold.of(((ServerLevel) level()).getServer()).tricks(g);
        trick = knows.isEmpty() ? null : knows.get(random.nextInt(knows.size()));
    }

    /** Its next hop is this one, whether it knows it or not. Null for none. */
    void flourishesNext(@Nullable Flourish f) {
        trick = f;
    }

    @Nullable Flourish next() {
        return trick;
    }

    /** Does a trick where it stands. */
    boolean flourishes(Flourish f) {
        if (hop != null) return false;
        trick = f;
        boolean does = hop(standing(), 0, Hop.PLAIN);
        trick = null;
        return does;
    }

    /** Between a hop and its echo, in ticks. */
    private static final int BEAT = 9;

    /** The very same hop again, on to whatever's as far on, or up from where it is if a game wants it here or there's nothing there. */
    private void echoes() {
        Act last = then;
        Hop h = echoes;
        echoes = null;
        BlockPos on = standing().offset(BlockPos.containing(h.to()).subtract(BlockPos.containing(h.from()))), middle = Fold.of(((ServerLevel) level()).getServer()).views.anchor(this);
        Hop same = holder != null || on.equals(standing()) || !kind(on) || taken(on) || middle != null && !on.closerThan(middle, Idle.FOLD) ? null : plan(on, 0, Hop.PLAIN, Flourish.ECHO);
        if (same == null) same = plan(on = standing(), 0, Hop.PLAIN, Flourish.ECHO);
        if (same != null) {
            // The echo has none of its own.
            entityData.set(TRICK, 0);
            entityData.set(STAND, on.immutable());
            Hop plain = new Hop(same.from(), same.to(), same.high(), same.ticks(), same.style(), 0, null);
            entityData.set(HOP, pack(plain, ++count));
            begins(plain, on.immutable());
            then = last;
        } else if (last != Act.IDLE) {
            then = Act.IDLE;
            act(last.ordinal());
        }
    }

    /** Straight off the ground again: twice on the spot, or once more the way it was going. */
    private void hopsAgain(Hop h) {
        int left = again - 1;
        Act last = then;
        Vec3 way = h.to().subtract(h.from()).multiply(1, 0, 1), on = position().add(way.lengthSqr() < 0.01 ? Vec3.ZERO : way.normalize().scale(1.6));
        BlockPos middle = Fold.of(((ServerLevel) level()).getServer()).views.anchor(this);
        // While a game has hold of it, it stays on the block it was sent to.
        if (h.trick() != Flourish.SECOND || holder != null || way.lengthSqr() < 0.01 || !hopToBest(p -> Vec3.atBottomCenterOf(p).add(0, 1, 0).distanceTo(on) + (middle != null && !p.closerThan(middle, Idle.FOLD) ? 50 : 0), 3, Hop.PLAIN)) hop(standing(), 0, Hop.PLAIN);
        again = left;
        if (hop != null) then = last;
    }

    /** Whether another goat stands there, or is on its way down to it. */
    boolean taken(BlockPos p) {
        return !level().getEntitiesOfClass(Kid.class, new AABB(p).inflate(HOP_FAR + 1), k -> k != this && k.standing().equals(p)).isEmpty();
    }

    /** Any one of its last forty hops, so that they mix as it practised them. Those it has yet to make are plain. */
    int style() {
        GoatRecord g = goat();
        int one = random.nextInt(GoatRecord.REMEMBERS);
        return g == null || one >= g.practised.size() ? Hop.PLAIN : g.practised.get(one);
    }

    private @Nullable Hop plan(BlockPos stand, int flub, int style, @Nullable Flourish trick) {
        Vec3 from = position(), to = flub == 1 ? Hop.foot(level(), from, stand) : Hop.top(level(), stand);
        if (to == null || !fits(to)) return null;
        double across = to.subtract(from).horizontalDistance(), rise = to.y - from.y;
        if (across > HOP_FAR + 1.05 || rise > HOP_UP + 0.05 || rise < -HOP_DOWN - 0.05) return null;
        // As it likes first, and then whatever clears what's in the way.
        float high = Math.max(Hop.height(style, across), trick == null ? 0 : trick.high);
        for (float h : trick != null ? new float[] {high, high + 0.4f, high - 0.3f} : new float[] {high, high + 0.4f, high + 0.9f, high + 1.4f, 0.5f, 0.25f}) {
            Hop hop = Hop.of(from, to, h, style, flub, trick);
            if (clear(hop)) return hop;
        }
        return null;
    }

    private boolean clear(Hop h) {
        for (int t = 1; t <= h.ticks(); t++) if (!fits(h.at(t))) return false;
        return true;
    }

    private boolean fits(Vec3 at) {
        AABB box = getDimensions(getPose()).makeBoundingBox(at).deflate(0.03);
        // The feet are let sink a little, or the edge of a block would stop what only brushes it.
        return level().noBlockCollision(this, new AABB(box.minX, box.minY + 0.05, box.minZ, box.maxX, box.maxY, box.maxZ));
    }

    private void begins(Hop h, BlockPos stand) {
        hop = h;
        hopped = 0;
        left = standing();
        ledge = h.flub() == 1 ? stand : null;
        stands = ledge == null ? stand : BlockPos.containing(h.to().x, h.to().y - 0.01, h.to().z);
        faces(h.to().subtract(h.from()));
        setDeltaMovement(Vec3.ZERO);
        if (!level().isClientSide()) {
            then = Act.IDLE;
            if (h.flub() == 2) then = Act.FLUB_SIT;
            if (h.trick() == Flourish.STAMP) then = Act.STAMP_LAND;
            if (ledge != null) {
                // At the foot of something it can get its feet onto it tries to climb up. With nothing there to climb it only sits down hard. Then it goes back.
                double high = Hop.top(level(), ledge) instanceof Vec3 t ? t.y - h.to().y : 0;
                then = high > 0.4 && high < 2.1 ? Act.FLUB_SCRABBLE : Act.FLUB_SIT;
                back = left;
            }
            if (act() != Act.IDLE.ordinal()) act(Act.IDLE.ordinal());
        }
    }

    private static int pack(Hop h, int count) {
        return Math.round(h.high() * 16) & 0x7F | h.ticks() << 7 | h.style() << 13 | h.flub() << 16 | (count & 0xFFF) << 18;
    }

    public boolean hopping() {
        return hop != null;
    }

    /** The hop it's in and how long it has been, for whoever draws it. */
    public float through(float partial) {
        return hop == null ? -1 : hop.through(hopped - 1 + partial);
    }

    public float aloft(float partial) {
        return hop == null ? 0 : hop.aloft(hopped - 1 + partial);
    }

    public int hopStyle() {
        return hop == null ? Hop.PLAIN : hop.style();
    }

    public @Nullable Flourish trick() {
        return hop == null ? null : hop.trick();
    }

    /** Ticks since it landed badly, or -1, and in which way. */
    public float flubbing(float partial) {
        return hop == null || hop.flub() == 0 || hopped - 1 + partial < hop.ticks() ? -1 : hopped - 1 + partial - hop.ticks();
    }

    public int flub() {
        return hop == null ? 0 : hop.flub();
    }

    /** How far to draw it below where it is, so that its feet are on the fence and not over it. */
    public double sunk(float partial) {
        double to = Hop.over(level(), standing());
        return hop == null || left == null ? to : Mth.lerp(aloft(partial), Hop.over(level(), left), to);
    }

    /** The block it stands on, or is about to. */
    public BlockPos standing() {
        return stands != null ? stands : getOnPos();
    }

    private void hops() {
        hopped++;
        Hop h = hop;
        setPos(h.at(hopped));
        setDeltaMovement(Vec3.ZERO);
        resetFallDistance();
        if (level() instanceof ServerLevel level) {
            if (hopped == Math.round(h.ticks() * Hop.LEAVES) && !isSilent()) level.playSound(null, blockPosition(), SoundEvents.GOAT_STEP, getSoundSource(), 0.5f, 1.4f);
            if (hopped == Math.round(h.ticks() * Hop.LANDS) && !isSilent()) level.playSound(null, blockPosition(), SoundEvents.GOAT_STEP, getSoundSource(), 0.8f, 1.1f);
        }
        if (!h.done(hopped)) return;
        setPos(h.to());
        hop = null;
        if (ledge != null) faces(Vec3.atCenterOf(ledge).subtract(position()));
        setOnGround(true);
        if (level() instanceof ServerLevel level && h.trick() == Flourish.STAMP) {
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, level.getBlockState(standing())), getX(), getY() + 0.05, getZ(), 14, 0.3, 0.02, 0.3, 0.05);
            if (!isSilent()) level.playSound(null, blockPosition(), SoundEvents.GOAT_STEP, getSoundSource(), 1.2f, 0.7f);
        }
        if (!level().isClientSide() && again > 0) {
            hopsAgain(h);
            if (hop != null) return;
        }
        if (!level().isClientSide() && h.trick() == Flourish.ECHO) {
            echo = BEAT;
            echoes = h;
            return;
        }
        if (!level().isClientSide() && then != Act.IDLE) {
            act(then.ordinal());
            then = Act.IDLE;
        }
    }

    // ---- Every tick ----

    @Override
    public void tick() {
        if (level() instanceof ServerLevel level && !Fold.of(level.getServer()).views.isBody(this)) {
            discard();
            return;
        }
        if (level().isClientSide()) {
            hears();
            leans();
            if (playing() != seen) {
                was = seen;
                wasFrom = seenFrom;
                // It's already the other way about in the last of that, and mustn't be seen to turn again.
                if (was == Act.LEAVE && old() && beforeFor() >= Act.LEAVE.ticks - 2) {
                    setYRot(bowed + 180);
                    yRotO = yBodyRotO = yHeadRotO = yBodyRot = yHeadRot = getYRot();
                }
                seen = playing();
                if (seen == Act.LEAVE) bowed = getYRot();
                seenFrom = tickCount;
            }
        }
        super.tick();
        if (hop != null) hops();
        yBodyRot = getYRot();
        // A client hears which way its head is turned, and nothing turns it while it does something else.
        if (!level().isClientSide() || hop != null || playing().ticks > 0) yHeadRot = getYRot();
        if (glint > 0 && --glint == 0) entityData.set(GLINTS, false);
        if (!level().isClientSide() && tickCount % 10 == 1) entityData.set(OWNER, owner() instanceof ServerPlayer p && p.level() == level() && !p.isSpectator() ? p.getId() : NOBODY);
        if (!level().isClientSide() && tickCount % 20 == 1 && goat() instanceof GoatRecord g) raised(g);
        // Longer than they were.
        if (tosses && !level().isClientSide() && holder == null && !busy() && !idle.going()) {
            tosses = false;
            play(Act.BUTT);
        }
        // Whatever it stood on has gone.
        if (hop == null && stands != null && !level().isClientSide() && (Hop.top(level(), stands) == null || position().distanceToSqr(Hop.top(level(), stands)) > 0.3)) stands = null;
    }

    /** A client works out the hop for itself, from where it sees the goat stand. */
    private void hears() {
        int now = entityData.get(HOP);
        if (now == seenHop) return;
        // What it did before anybody was here to see it is over.
        boolean new_ = tickCount > 1;
        seenHop = now;
        BlockPos stand = entityData.get(STAND);
        Vec3 to = !new_ ? null : (now >> 16 & 3) == 1 ? Hop.foot(level(), hop == null ? position() : hop.to(), stand) : Hop.top(level(), stand);
        if (to != null) begins(new Hop(hop == null ? position() : hop.to(), to, (now & 0x7F) / 16f, now >> 7 & 0x3F, now >> 13 & 7, now >> 16 & 3, Flourish.read(entityData.get(TRICK))), stand);
    }

    @Override
    public void travel(Vec3 input) {
        // Only its own hops move it over the ground. It falls like anything else if what it stands on goes.
        if (hop != null) return;
        setDeltaMovement(0, getDeltaMovement().y, 0);
        super.travel(Vec3.ZERO);
    }

    @Override
    protected void step(ServerLevel level) {
        if (echo > 0 && hop == null && --echo == 0) {
            echoes();
            return;
        }
        Act now = playing();
        if (now == Act.PAW && hop == null && (at == 7 || at == 15 || at == 22)) scrapes(level);
        if (hop == null && now.ticks > 0 && at >= now.ticks) {
            act(Act.IDLE.ordinal());
            // It has turned its back.
            if (now == Act.LEAVE && goat() != null && goat().old) setYRot(getYRot() + 180);
            now = Act.IDLE;
        }
        if (hop == null && back != null && now.ticks == 0) {
            BlockPos to = back;
            back = null;
            hop(to, 0, Hop.PLAIN);
            return;
        }
        if (holder == null) idle.step(level);
    }

    /** Whoever it belongs to, for whoever draws it, if they're in this world and near enough to be known of. */
    public net.minecraft.world.entity.@Nullable Entity seenOwner() {
        int id = entityData.get(OWNER);
        return id == NOBODY ? null : level().getEntity(id);
    }

    /** Whether a sound heard right beside a goat is one that goats make: their voices and hops, and what they do to the ground, which sounds like the block it is but not as blocks do. */
    public static boolean makes(net.minecraft.resources.Identifier sound, net.minecraft.sounds.SoundSource source) {
        return sound.getPath().contains("goat") || sound.getNamespace().contains("garden_goat") || source == net.minecraft.sounds.SoundSource.NEUTRAL && (sound.getPath().startsWith("block.") || sound.getPath().startsWith("entity.generic."));
    }

    /** One hoof, over the ground in front of it. */
    private void scrapes(ServerLevel level) {
        Vec3 at = position().add(Vec3.directionFromRotation(0, getYRot()).scale(0.4));
        BlockState on = level.getBlockState(standing());
        level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, on), at.x, at.y + 0.05, at.z, 6, 0.1, 0.02, 0.1, 0.03);
        if (!isSilent()) level.playSound(null, blockPosition(), on.getSoundType().getHitSound(), getSoundSource(), 0.5f, 1.2f);
    }

    // ---- Where it could go ----

    /** Every block it could hop to from here, best first, by a mark that the lowest of is best. Nothing that would look as if it hurt. */
    List<BlockPos> perches(ToDoubleFunction<BlockPos> mark) {
        BlockPos here = BlockPos.containing(getX(), getY() - 0.01, getZ());
        List<BlockPos> all = new ArrayList<>();
        int far = (int) HOP_FAR;
        for (int x = -far; x <= far; x++) for (int z = -far; z <= far; z++) {
            if (x == 0 && z == 0 || x * x + z * z > far * far) continue;
            for (int y = (int) HOP_UP; y >= -HOP_DOWN; y--) {
                BlockPos p = here.offset(x, y, z);
                if (kind(p) && Hop.top(level(), p) instanceof Vec3 top && fits(top)) all.add(p);
            }
        }
        List<BlockPos> others = level().getEntitiesOfClass(Kid.class, getBoundingBox().inflate(HOP_FAR * 2 + 1), k -> k != this).stream().map(Kid::standing).toList();
        all.removeAll(others);
        all.sort(Comparator.comparingDouble(mark));
        return all;
    }

    private boolean kind(BlockPos p) {
        BlockState s = level().getBlockState(p);
        return !s.isAir() && !s.is(BlockTags.FIRE) && !s.is(BlockTags.CAMPFIRES) && !s.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK) && !s.is(net.minecraft.world.level.block.Blocks.CACTUS)
                && level().getFluidState(p.above()).isEmpty() && !level().getBlockState(p.above()).is(BlockTags.FIRE);
    }

    /** Hops to the best of them that it can really reach. */
    boolean hopToBest(ToDoubleFunction<BlockPos> mark, int tries) {
        return hopToBest(mark, tries, style());
    }

    boolean hopToBest(ToDoubleFunction<BlockPos> mark, int tries, int style) {
        for (BlockPos p : perches(mark)) {
            if (tries-- <= 0) return false;
            if (hop(p, 0, style)) return true;
        }
        return false;
    }

    /** Its record says where it is, so nothing carries it anywhere: not a chain that hauls whatever stands near, nor anything else like it. {@link #putAt} doesn't come through here. */
    @Override
    public boolean teleportTo(ServerLevel to, double x, double y, double z, java.util.Set<net.minecraft.world.entity.Relative> relatives, float yaw, float pitch, boolean camera) {
        return false;
    }

    /** Put down somewhere else, out of any hop. */
    void putAt(Vec3 at) {
        hop = null;
        echo = 0;
        stands = back = null;
        setDeltaMovement(Vec3.ZERO);
        teleportTo(at.x, at.y, at.z);
    }

    @Nullable ServerPlayer owner() {
        GoatRecord g = goat();
        return g == null ? null : ((ServerLevel) level()).getServer().getPlayerList().getPlayer(g.owner);
    }

    // ---- Nothing can happen to it ----

    /** It never does, but every quiet creature has to say how long that takes. */
    @Override
    public int dies() {
        return 20;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity other) {}

    @Override
    public void knockback(double power, double x, double z, @Nullable DamageSource source, float damage) {}

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean canMate(Animal other) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean riding) {
        return false;
    }

    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        // One that's waiting to be met makes no sound.
        return !level().isClientSide() && goat() != null && goat().waits == null ? SoundEvents.GOAT_AMBIENT : null;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.5f;
    }
}
