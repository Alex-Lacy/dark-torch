package darktorch.garden.yard;

import darktorch.abyss.kin.Quiet;
import darktorch.compat.Claims;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A small stone child, still up to her waist in her own uncut block (The Yard, sections 2 and 4). She gets about by {@link Hops} and nothing
 * else, plays on what {@link Playthings} finds, and comes out of her block the first time she goes down a slide. Nothing can hurt or move
 * her. She can never be stuck: whatever goes wrong, she's at home again.
 */
public final class YardChild extends Quiet {
    /** What she can be set on doing. A game is anything another class gave her the steps of. */
    public enum Play {SLIDE, PERCH, BUTT, WANDER, HOME, GAME}

    /** Ticks: crouched before a hop and squashed after, getting nowhere before she's put back home, for her empty block to show, and how long a movement lasts. */
    static final int CROUCH = 3, SQUASH = 2, STUCK = 200, SHOWS = 3, FREES = 24, BUTTS = 12, LANDS = 6, TUMBLES = 32, GLADDENS = 18, LOOKS = 24, SITS = 8, LIT = 8, GLANCES = 14, STAYS = 100;
    /** At least so long, and at most twice it, between one thing and the next. Longer for tests, which are over by then. */
    static int bores = 50;
    /** Degrees a tick, and how many times she looks for another way before she gives it up. */
    private static final float TURNS = 45;
    private static final int GIVES_UP = 3;
    /** Ticks for a bucket to come down off her head. */
    private static final float LOWERS = 7;
    /** Blocks past the foot of a slide she flies, for each step light she is; and how hard she is to shift off a perch, heaviest first. */
    private static final double[] FLIGHT = {0, 0.5, 1, 2};
    private static final int[] HOLDS = {1000, 5, 4, 3, 2, 1, 0};

    private static final EntityDataAccessor<Boolean> FREED = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.BOOLEAN);
    /** One for each place, in order: the part's number from 1, and its size in the bits over the first eight. */
    private static final List<EntityDataAccessor<Integer>> WORN = List.of(SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.INT),
            SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.INT), SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.INT));
    private static final EntityDataAccessor<Integer> FACE = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LEAN = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TEMPERAMENT = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.INT);
    /** The slate's still leaning on her block. */
    private static final EntityDataAccessor<Boolean> FULL = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.BOOLEAN), MINDS = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SLATE = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.BOOLEAN);
    /** What she's holding up to see how it would be, as its number from 1. */
    private static final int LIGHTER = 512, HEAVIER = 1024;
    private static final EntityDataAccessor<Integer> PREVIEW = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.INT);
    /** What she's cut from. */
    private static final EntityDataAccessor<String> STONE = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.STRING);
    /** What she's dressed as and the trim she wears, each as its number from 1 in four bits; and her five ranks, in three bits each. */
    private static final EntityDataAccessor<Integer> SMOCK = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.INT), RANKS = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HOP_TICKS = SynchedEntityData.defineId(YardChild.class, EntityDataSerializers.INT);

    /** Where she is as far as she knows. If she's anywhere else, somebody has put her there. */
    private @Nullable Vec3 spot;
    /** Whose body this is, in {@link Lives}, or null for one that's only being tried out. */
    private @Nullable UUID life, owner;
    /** Awake, she plays. If not she's a statue on her plinth. */
    private boolean awake = true;
    private int previewed;
    /** What she does while she isn't awake, and what she was doing before she had to hold still (or -1). */
    private int rests = Acts.STILL, held = -1;
    /** Where somebody has asked her to play. */
    private @Nullable Vec3 wanted;
    private @Nullable List<Step> soon;
    /** Told if the game she was set on is cut short, by a refusal or anything else. */
    private @Nullable Runnable cut;
    private @Nullable Vec3 home;
    private @Nullable Play play;
    /** Where the plaything she's set on is, so that two don't go for one. */
    private @Nullable Vec3 playsAt;
    private final Deque<Step> steps = new ArrayDeque<>();
    /** Her own block while she's coming out of it, which she may be inside of. */
    private @Nullable BlockPos leaving;
    private @Nullable BlockPos obstacle;
    /** She's been called home, or is on her way through to something else; and hops since she last looked about her. */
    private boolean homewards;
    private int hopped;
    private int progress, refused, bored = bores, braced;
    /** While she makes up her own mind. */
    private boolean choosing;

    // On the client: what she was doing before this, and how far the slope under her tips her.
    private int was, wasSince, now, nowSince;
    private float lean, leanO, bentFrom;
    private int bentTo, bentAt = -BENDS;

    public YardChild(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setNoGravity(true);
    }

    // ---- What she is ----

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FREED, false);
        builder.define(FULL, false);
        builder.define(MINDS, false);
        for (EntityDataAccessor<Integer> w : WORN) builder.define(w, 0);
        builder.define(FACE, 0);
        builder.define(LEAN, 0);
        builder.define(TEMPERAMENT, 0);
        builder.define(SLATE, false);
        builder.define(PREVIEW, 0);
        builder.define(STONE, "");
        builder.define(SMOCK, 0);
        builder.define(RANKS, 0);
        builder.define(HOP_TICKS, CROUCH << 8 | Hops.LEAST);
    }

    /** As {@link Life#stone}. */
    public String stone() {
        return entityData.get(STONE);
    }

    /** Out of her block, for good. */
    public boolean freed() {
        return entityData.get(FREED);
    }

    public void freed(boolean is) {
        entityData.set(FREED, is);
        keep(l -> l.freed = is);
    }

    public @Nullable Part worn(Part.Place place) {
        return Carry.part(entityData.get(WORN.get(place.ordinal())));
    }

    public boolean wears(Part part) {
        return worn(part.place) == part;
    }

    /** From 1 to 3, or 0 if there's nothing there. */
    public int size(Part.Place place) {
        return entityData.get(WORN.get(place.ordinal())) >> 8;
    }

    /** Puts something on her, in place of whatever was there; null for nothing. */
    public void wear(Part.Place place, @Nullable Part part, int size) {
        entityData.set(WORN.get(place.ordinal()), Carry.packed(part, size));
        keep(l -> {
            if (part == null) l.on.remove(place);
            else {
                l.on.put(place, part);
                l.gifts.merge(part, size, Math::max);
            }
        });
    }

    /** What's drawn in a place for as long as a game lasts. What she has is left as it was, and she's back in it when she's next dressed. */
    public void shows(Part.Place place, @Nullable Part part, int size) {
        entityData.set(WORN.get(place.ordinal()), Carry.packed(part, size));
    }

    /** 0 has two dents for eyes, 1 has eyes and a mouth, 2 has hair as well. */
    public int face() {
        return entityData.get(FACE);
    }

    public void face(int stage) {
        entityData.set(FACE, Mth.clamp(stage, 0, 2));
        keep(l -> l.face = face());
    }

    /** From -3, squat and broad, to 3, slim and long-necked. */
    public int leaning() {
        return entityData.get(LEAN);
    }

    public void leaning(int to) {
        entityData.set(LEAN, Mth.clamp(to, -3, 3));
        keep(l -> l.lean = leaning());
    }

    /** How much worse something is for what she has on now: nothing, if nothing of hers has that cost. The better she is with a part the more it costs, up to twice. */
    public double cost(Part.Cost what) {
        double all = 0;
        for (Part.Place at : Part.Place.values()) {
            Part p = worn(at);
            if (p != null && p.cost == what) all += p.costs * (1 + Mth.clamp(gifts(p) - Part.LARGEST, 0, Part.MOST - Part.LARGEST) / (double) (Part.MOST - Part.LARGEST));
        }
        return all;
    }

    /** How many blocks further than anybody new to it she can do what a part's for. */
    public double reach(Part part) {
        return 0.25 * Mth.clamp(gifts(part) - Part.LARGEST, 0, Part.MOST - Part.LARGEST);
    }

    /** What it takes to shift her off a perch: more than this. Nothing shifts the heaviest. */
    public double hold() {
        int build = Costs.build(this);
        return build == -3 || tickCount < braced ? HOLDS[0] : Math.max(0, HOLDS[build + 3] - cost(Part.Cost.HOLD));
    }

    /** How hard she butts. */
    public double push() {
        return wears(Part.HORNS) ? 3 + size(Part.Place.HEAD) : 1;
    }

    /** Her bucket's full of water: she has it down off her head, low in both mittens. Never written down. */
    public void full(boolean is) {
        entityData.set(FULL, is);
    }

    public boolean full() {
        return entityData.get(FULL) && wears(Part.BUCKET);
    }

    /** The hoop or the boat in her hands is somebody else's: she carries it before her in both mittens, and doesn't play with it. Never written down. */
    public void minds(boolean is) {
        entityData.set(MINDS, is);
    }

    public boolean minds() {
        return entityData.get(MINDS) && (wears(Part.HOOP) || wears(Part.BOAT));
    }

    /** Nobody can shift her for so many ticks. */
    public void braces(int ticks) {
        braced = tickCount + ticks;
    }

    /** How far she can hop, with her hands full or not. */
    double hops() {
        return Math.max(2, Hops.FAR - cost(Part.Cost.HANDS_FULL) - cost(Part.Cost.SHORT));
    }

    private boolean heavy() {
        return freed() && leaning() <= -2;
    }

    public Temperament temperament() {
        return Temperament.values()[Mth.clamp(entityData.get(TEMPERAMENT), 0, Temperament.values().length - 1)];
    }

    public void temperament(Temperament is) {
        entityData.set(TEMPERAMENT, is.ordinal());
        keep(l -> l.temperament = is);
    }

    public @Nullable UUID owner() {
        return owner;
    }

    public void owner(@Nullable UUID is) {
        owner = is;
    }

    public @Nullable Vec3 home() {
        return home;
    }

    /** What she's set on doing, or null. */
    public @Nullable Play playing() {
        return play;
    }

    // ---- Her life, which she's only the look of ----

    public @Nullable UUID life() {
        return life;
    }

    /** By a lamp on a floor of the Abyss, for somebody to take her home. */
    boolean waiting() {
        Life l = lived();
        return l != null && l.where == Life.Where.WAITS;
    }

    private @Nullable Life lived() {
        return life != null && level() instanceof ServerLevel level ? Lives.of(level.getServer()).get(life) : null;
    }

    /** Changes what's kept of her, if anything is. */
    private void keep(Consumer<Life> what) {
        Life l = lived();
        if (l == null) return;
        what.accept(l);
        Lives.of(((ServerLevel) level()).getServer()).setDirty();
    }

    /** Makes her look as she should. */
    /** Somebody else who looks just like her, and is nobody. */
    void looksLike(Life l) {
        dress(l);
        life = owner = null;
        entityData.set(SLATE, false);
        rests = Acts.STILL;
    }

    void dress(Life l) {
        life = l.id;
        owner = l.owner;
        entityData.set(FREED, l.freed);
        for (Part.Place p : Part.Place.values()) entityData.set(WORN.get(p.ordinal()), Carry.packed(l.worn(p), l.size(p)));
        entityData.set(FACE, l.face);
        entityData.set(LEAN, l.lean);
        entityData.set(TEMPERAMENT, l.temperament.ordinal());
        setCustomName(l.name);
        entityData.set(SLATE, l.slate);
        entityData.set(STONE, l.stone);
        raised(l.raised);
        rests = l.asleep == 2 ? Acts.HIDDEN : l.asleep == 1 ? Acts.ASLEEP : Acts.STILL;
    }

    private void raised(Raising r) {
        entityData.set(SMOCK, packed(r));
        int ranks = 0;
        for (Raising.Tally t : Raising.Tally.values()) ranks |= r.rank(t) << 3 * t.ordinal();
        entityData.set(RANKS, ranks);
    }

    static int packed(Raising r) {
        return packed(r.calling()) | packed(r.trim()) << 4;
    }

    private static int packed(Raising.@Nullable Tally t) {
        return t == null ? 0 : t.ordinal() + 1;
    }

    /** One of the five by its number from 1, as they're packed. */
    public static Raising.@Nullable Tally unpacked(int n) {
        return n < 1 || n > Raising.Tally.values().length ? null : Raising.Tally.values()[n - 1];
    }

    /** What she's dressed as, or null while her smock's plain. Known on both sides. */
    public Raising.@Nullable Tally calling() {
        return unpacked(entityData.get(SMOCK) & 15);
    }

    /** What her carver handed down to her, which she wears a trim for; null if nobody carved her. */
    public Raising.@Nullable Tally trim() {
        return unpacked(entityData.get(SMOCK) >> 4 & 15);
    }

    /** How practised she is at a kind of thing, from 0 to 5. */
    public int rank(Raising.Tally kind) {
        return entityData.get(RANKS) >> 3 * kind.ordinal() & 7;
    }

    /** Dressed as somebody and good at it so far, whoever she is. For one who's only passing through, and for trying things out. */
    public void looksRaised(Raising.@Nullable Tally calling, Raising.@Nullable Tally trim) {
        entityData.set(SMOCK, packed(calling) | packed(trim) << 4);
    }

    /** Whether she has a calling's move, of her own or handed down. */
    public boolean has(Raising.Tally move) {
        Life l = lived();
        return l == null ? calling() == move || trim() == move : l.raised.has(move);
    }

    /** Both, so that it goes further. */
    public boolean further(Raising.Tally move) {
        Life l = lived();
        return l == null ? calling() == move && trim() == move : l.raised.further(move);
    }

    /** Somebody has had her do what she's at, or is doing it with her. */
    private boolean asked, soonAsked;

    void asked(boolean is) {
        asked = is;
    }

    boolean asked() {
        Life l = lived();
        return asked || l != null && l.where == Life.Where.GUEST || Deeds.joined(this);
    }

    /** She has done one thing of a kind, for the way she's raised. */
    void deed(Raising.Tally kind, String what, boolean asked) {
        keep(l -> {
            l.raised.does(kind, what, asked);
            raised(l.raised);
        });
    }

    public boolean slate() {
        return entityData.get(SLATE);
    }

    /** Asks her onto something in particular. She may watch for a while first. */
    boolean asked(ServerLevel level, Play what, Vec3 at) {
        wanted = at;
        boolean comes = play(level, what);
        if (comes) asked = true;
        wanted = null;
        return comes;
    }

    void livesAt(Vec3 at) {
        home = at;
    }

    /** Remembers that she's done something, by any name. True if it's the first time. */
    public boolean did(String what) {
        boolean[] first = {false};
        keep(l -> {
            first[0] = l.did(what);
            entityData.set(FACE, l.face);
        });
        Raising.Tally kind = Deeds.of(what);
        if (kind != null) deed(kind, what, asked());
        return first[0];
    }

    /** True if she didn't know it already. */
    public boolean learns(String trick) {
        boolean[] first = {false};
        keep(l -> first[0] = l.tricks.add(trick));
        did("trick_" + trick);
        return first[0];
    }

    /** Another child has shown her something she didn't know. */
    void taughtBy() {
        keep(l -> l.raised.learned = true);
        did("learns");
    }

    /** She has shown it to somebody who didn't know it. */
    void taught(String trick) {
        keep(l -> l.raised.taught.add(trick));
        did("teaches");
    }

    /** She has played with somebody. */
    public void met(YardChild other) {
        if (other != this) did("with_" + Tricks.id(other));
    }

    public boolean knows(String trick) {
        Life l = lived();
        return l != null && l.tricks.contains(trick);
    }

    /** How often she's been given a part, up to {@link Part#MOST}. */
    public int gifts(Part part) {
        Life l = lived();
        return l == null ? wears(part) ? size(part.place) : 0 : l.gifts(part);
    }

    /** Whether she's playing, and not a statue on her plinth. */
    public boolean awake() {
        return awake;
    }

    void wakes(ServerLevel level, boolean is) {
        if (is == awake) return;
        if (!is && airborne()) return; // she finishes her hop first
        awake = is;
        stop();
        progress = tickCount;
        if (is) act(Acts.IDLE);
        else if (home != null && position().distanceToSqr(home) > 1.0E-4) placeHome(level);
        Life l = lived();
        if (is || l == null || !l.freed) return;
        setYRot(l.faces.toYRot());
        yBodyRot = getYRot();
        setYHeadRot(getYRot());
    }

    // ---- What she's holding up to see ----

    public @Nullable Part previewing() {
        return Carry.part(entityData.get(PREVIEW));
    }

    void previews(@Nullable Part part, int ticks) {
        entityData.set(PREVIEW, part == null ? 0 : part.ordinal() + 1);
        previewed = ticks;
    }

    /** Holds herself as she'd be a step lighter or heavier, with nothing on. */
    void previews(int leans, int ticks) {
        entityData.set(PREVIEW, leans > 0 ? LIGHTER : HEAVIER);
        previewed = ticks;
    }

    /** Which way she's holding herself to see, or 0. */
    int previewLeans() {
        int p = entityData.get(PREVIEW);
        return p == LIGHTER ? 1 : p == HEAVIER ? -1 : 0;
    }

    /** What's to be seen in a place, which is what she wears unless she's holding something else up. */
    public @Nullable Part shown(Part.Place place) {
        Part p = previewing();
        return p != null && p.place == place ? p : worn(place);
    }

    public int shownSize(Part.Place place) {
        return shown(place) == worn(place) ? size(place) : 1;
    }

    public int shownLean() {
        Part p = previewing();
        return p == null ? Mth.clamp(leaning() + previewLeans(), -3, 3) : Life.leans(leaning(), p);
    }

    /** Lifting her and giving her things. Both are only for her owner. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 where) {
        ItemStack held = player.getItemInHand(hand);
        Part part = Gifts.part(held);
        int leans = part == null ? Gifts.offering(held) : 0;
        boolean lifts = hand == InteractionHand.MAIN_HAND && held.isEmpty() && player.isSecondaryUseActive(), names = held.is(Items.NAME_TAG);
        if (held.isEmpty() && hand == InteractionHand.MAIN_HAND && !lifts && awake && !slate()) {
            if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
            if (!FieldDay.sendsOff(p, this)) patted(p);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (held.isEmpty() && hand == InteractionHand.MAIN_HAND && !lifts && slate()) {
            if (level().isClientSide()) return InteractionResult.SUCCESS;
            Life l = lived();
            if (l == null || !l.owner.equals(player.getUUID())) return InteractionResult.CONSUME;
            keep(x -> x.slate = false);
            entityData.set(SLATE, false);
            player.setItemInHand(hand, new ItemStack(Yard.SLATE.get()));
            return InteractionResult.SUCCESS_SERVER;
        }
        if (part == null && leans == 0 && !lifts && !names) return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer p) || !(level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        Life l = lived();
        if (l != null && l.asleep > 0) return InteractionResult.CONSUME;
        if (l == null || !l.owner.equals(p.getUUID())) return Gifts.says(p, "not_yours");
        if (names) return InteractionResult.CONSUME; // she has no use for one
        if (lifts) Carry.lift(Lives.of(level.getServer()), p, l, false);
        else if (part != null) Gifts.offered(level, p, this, l, part, held);
        else Gifts.offered(level, p, this, l, leans, held);
        return InteractionResult.SUCCESS_SERVER;
    }

    private float pail, pailAt;

    /** For drawing her: how far her bucket has got from her head, at 0, down to her mittens, at 1. age: now, in ticks. */
    public float pail(boolean low, float age) {
        float to = low ? 1 : 0, by = (age - pailAt) / LOWERS;
        // Seen for the first time in a while, it's wherever it should be.
        pail = by < 0 || by > 4 ? to : to > pail ? Math.min(to, pail + by) : Math.max(to, pail - by);
        pailAt = age;
        return pail * pail * (3 - 2 * pail);
    }

    /** Anybody may pat her. */
    private void patted(ServerPlayer by) {
        Life l = lived();
        if (l != null && l.where == Life.Where.WAITS && l.owner.equals(by.getUUID())) Gifts.says(by, "lift");
        playSound(SoundEvents.STONE_STEP, 0.4f, 1.5f);
        if (!free()) return;
        starts(List.of(new Doing(leaning() < 0 ? Acts.LAUGH : Acts.GLAD, GLADDENS, by.position())), null);
    }

    /** Home from whatever she's doing, as soon as she's down. */
    void comesHome() {
        startsSoon(List.of(Steps.then(() -> {
            if (level() instanceof ServerLevel level) homewards = true;
        })));
    }

    // ---- Nothing hurts or moves her ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(level, source, amount);
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        return !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(level, source);
    }

    @Override
    public int dies() {
        return 1;
    }

    @Override
    public boolean causeFallDamage(double distance, float much, DamageSource source) {
        return false;
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Override
    public void setInLove(@Nullable Player player) {}

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean ridden) {
        return false;
    }

    @Override
    public boolean startRiding(Entity on, boolean force, boolean tell) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    /** A plate or a wire she only crosses never knows it. One she's let jump on is put down by {@link Plates}. */
    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void push(Entity other) {}

    @Override
    public void push(double x, double y, double z) {}

    @Override
    protected void pushEntities() {}

    @Override
    public void knockback(double power, double x, double z, DamageSource source, float damage, boolean comesFromEffect) {}

    /** She's where her hops put her: nothing falls, shoves or carries her. */
    @Override
    public void travel(Vec3 input) {}

    @Override
    public void move(MoverType type, Vec3 by) {}

    // ---- Each tick ----

    @Override
    protected void step(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        if (spot == null || spot.distanceToSqr(position()) > 1.0E-4) settle(level);
        if (previewed > 0 && --previewed == 0) previews(null, 0);
        if (stuck(level)) return;
        if (soon != null && !airborne()) {
            if (soonAsked) startsAsked(soon);
            else startsSoon(soon);
        }
        if (!awake && steps.isEmpty()) {
            // A statue, till her owner's back.
            progress = tickCount;
            if (act() != rests) act(rests);
            return;
        }
        if (!airborne() && Slate.holds(this, owner)) {
            progress = tickCount;
            if (held < 0) {
                held = act();
                act(Acts.STILL);
            }
            return;
        }
        if (held >= 0) {
            act(held);
            held = -1;
        }
        if (steps.isEmpty()) {
            if (play != null) finished();
            if (homewards) {
                homewards = false;
                if (home != null && position().distanceTo(home) > 0.05 && !play(level, Play.HOME)) starts(List.of(new Stranded()), null);
                return;
            }
            if (!Hops.stands(level, position())) {
                refuse(level);
                return;
            }
            progress = tickCount;
            if (act() != Acts.IDLE) act(Acts.IDLE);
            if (--bored <= 0) choose(level);
            return;
        }
        Step s = steps.peek();
        if (s.waits()) progress = tickCount;
        switch (s.tick(this, level)) {
            case GOING -> {}
            case DONE -> {
                steps.remove(s);
                progress = tickCount;
            }
            case REFUSED -> refuse(level);
        }
    }

    /** The guard against ever being stuck, asked before anything else she does. True if she had to be put back home. */
    private boolean stuck(ServerLevel level) {
        if (Hops.inTheWay(level, Hops.box(position()), leaving) == null && tickCount - progress <= STUCK) return false;
        placeHome(level);
        return true;
    }

    /** Whether any of her is inside a block. */
    public boolean inside() {
        return Hops.inTheWay(level(), Hops.box(position()), leaving) != null;
    }

    /** She's been put somewhere, by whoever made her or moved her: that's home. */
    private void settle(ServerLevel level) {
        stop();
        spot = position();
        if (life == null && (home == null || tickCount > 1)) {
            Vec3 near = Hops.nearest(level, position(), 4, v -> true);
            home = near == null ? position() : near;
        }
        progress = tickCount;
    }

    private void stop() {
        Runnable told = cut;
        cut = null;
        asked = false;
        steps.clear();
        play = null;
        playsAt = null;
        leaving = null;
        obstacle = null;
        refused = 0;
        bored = bores + random.nextInt(bores);
        if (told != null) told.run();
    }

    private void finished() {
        cut = null;
        stop();
    }

    /** Back at home at once, or as near to it as there's room, whatever has been built there. */
    public void placeHome(ServerLevel level) {
        stop();
        puff(level);
        Vec3 to = home == null ? position() : home;
        List<Vec3> taken = others(level);
        Vec3 at = Hops.nearest(level, to, 4, v -> taken.stream().allMatch(t -> t.distanceToSqr(v) > 0.4));
        // Nowhere near it at all: on top of whatever's there now.
        if (at == null) at = new Vec3(Mth.floor(to.x) + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(to.x), Mth.floor(to.z)), Mth.floor(to.z) + 0.5);
        put(at);
        puff(level);
        progress = tickCount;
        act(Acts.IDLE);
    }

    void puff(ServerLevel level) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Yard.PLINTH.get().defaultBlockState()), getX(), getY() + 0.4, getZ(), 12, 0.2, 0.3, 0.2, 0.02);
    }

    void put(Vec3 at) {
        setPos(at);
        spot = position();
        setOnGround(true);
        resetFallDistance();
    }

    private void face(Vec3 to, float most) {
        turn(to, most);
        setYHeadRot(getYRot());
    }

    // ---- What to do ----

    /** Slides, perches and wandering, among the games other classes have added. */
    private static final Activities.Entry OWN = new Activities.Entry((child, level) -> null, 4, null);

    /** Something of her own choosing. */
    void choose(ServerLevel level) {
        choosing = true;
        try {
            chooses(level);
        } finally {
            choosing = false;
        }
    }

    private void chooses(ServerLevel level) {
        bored = bores + random.nextInt(bores);
        // Night has come while she was out.
        if (dark(level, position()) && home != null && position().distanceTo(home) > 1.5 && play(level, Play.HOME)) return;
        // The only way out of her block is down a slide: nothing else comes first.
        if (!freed() && play(level, Play.SLIDE)) return;
        if (wears(Part.HORNS) && play(level, Play.BUTT)) return;
        List<Activities.Entry> what = new ArrayList<>(Activities.ALL);
        what.add(OWN);
        while (!what.isEmpty()) {
            int all = 0;
            for (Activities.Entry e : what) all += e.weight();
            int n = random.nextInt(all);
            Activities.Entry e = what.getFirst();
            for (Activities.Entry x : what) if ((n -= x.weight()) < 0) {
                e = x;
                break;
            }
            what.remove(e);
            if (e == OWN) {
                for (Play p : own()) if (play(level, p)) return;
                continue;
            }
            List<Step> game = e.what().choose(this, level);
            if (game != null && starts(game, null)) return;
        }
    }

    /** Off to the nearest thing that suits a part she's just been given, or to anything else if nothing here does. */
    void tries(ServerLevel level, Part part) {
        if (!awake || part == Part.HORNS && play(level, Play.BUTT)) return;
        for (Activities.Entry e : Activities.ALL) if (e.suits() == part) {
            List<Step> game = e.what().choose(this, level);
            if (game != null && starts(game, null)) return;
        }
        choose(level);
    }

    /** What every child does, in the order she fancies them now. */
    private List<Play> own() {
        List<Play> p = new ArrayList<>(List.of(Play.SLIDE, Play.SLIDE, Play.PERCH, Play.WANDER));
        java.util.Collections.shuffle(p, new java.util.Random(random.nextLong()));
        return p;
    }

    /** Sets her on doing something now, instead of whatever she was. False if there's nothing here to do it on, or no way to it. */
    public boolean play(ServerLevel level, Play what) {
        if (airborne()) return false;
        if (spot == null) settle(level);
        stop();
        progress = tickCount;
        if (!plan(level, what)) {
            stop();
            return false;
        }
        play = what;
        return true;
    }

    // ---- For games in other classes ----

    /** Whether she'd start something new now: she's doing nothing, or only standing about on a perch or wandering. */
    public boolean free() {
        return awake && !airborne() && isAlive() && (play == null || play == Play.WANDER || play == Play.HOME);
    }

    /**
     * Sets her on a game, step by step, instead of whatever she was doing. False if she's in the air: ask again next tick. She's {@link Play#GAME}
     * till the last step's done.
     * @param cutShort told if it's ended by anything else: a step refused, a command, or being put back home
     */
    public boolean starts(List<Step> what, @Nullable Runnable cutShort) {
        if (airborne() || !(level() instanceof ServerLevel level)) return false;
        if (spot == null) settle(level);
        stop();
        progress = tickCount;
        play = Play.GAME;
        steps.addAll(what);
        cut = cutShort;
        return true;
    }

    /** {@link #starts} as soon as she's down, if she's in the air now. Only the last one asked for counts. */
    public void startsSoon(List<Step> what) {
        soonAsked = false;
        soon = starts(what, null) ? null : what;
    }

    /** The same, for something somebody has asked her to. */
    void startsAsked(List<Step> what) {
        startsSoon(what);
        if (soon == null) asked = true;
        else soonAsked = true;
    }

    /** Adds a step to the end of what she's doing. If she's doing nothing, it's a game by itself. */
    public void then(Step what) {
        if (play == null) starts(List.of(what), null);
        else steps.add(what);
    }

    /** Puts steps in right after the one she's on, before the rest. */
    public void next(List<Step> what) {
        Step on = steps.poll();
        for (int i = what.size() - 1; i >= 0; i--) steps.push(what.get(i));
        if (on != null) steps.push(on);
    }

    /** Drops whatever she's doing. False if she's in the air: ask again next tick. */
    public boolean stops() {
        if (airborne()) return false;
        stop();
        return true;
    }

    /** Shows a movement from {@link Acts}, from its beginning. */
    public void does(int act) {
        act(act);
    }

    /** Turns all of her toward something, by so many degrees at most. */
    public void faces(Vec3 at, float most) {
        face(at.subtract(position()), most);
    }

    /** Puts in the hops that take her there, right after the step she's on. False if there's no way. */
    public boolean goes(ServerLevel level, Vec3 to) {
        List<Vec3> way = way(level, to);
        if (way == null) return false;
        next(way.stream().map(Steps::hopTo).toList());
        return true;
    }

    /** Whether there's a way there for her just now, past whoever's about. */
    boolean gets(ServerLevel level, Vec3 to) {
        return way(level, to) != null;
    }

    private @Nullable List<Vec3> way(ServerLevel level, Vec3 to) {
        return Hops.route(level, position(), to, home == null ? position() : home, others(level), hops(), lit(level));
    }

    /** Whether that's still to come in what she's doing: if she has been called away to something else, it isn't. */
    boolean means(Step what) {
        return steps.contains(what);
    }

    /** In the middle of a hop, a slide or a fall. */
    public boolean airborne() {
        return !steps.isEmpty() && steps.peek().moving();
    }

    /** Works out the steps of it from where she is. */
    private boolean plan(ServerLevel level, Play what) {
        Vec3 from = position(), home = this.home == null ? from : this.home;
        List<Vec3> taken = others(level);
        switch (what) {
            case SLIDE -> {
                // She comes out of her block at the foot of one, so she has to have a home to leave it at.
                Life l = lived();
                if (!freed() && l != null && l.home == null) return false;
                for (Playthings.Slide s : near(about(level, home).slides(), wanted == null ? Playthings.Slide::base : Playthings.Slide::head)) {
                    if (claimed(level, s.head())) continue;
                    // Already on it, she goes on up from there.
                    int on = -1;
                    for (int i = 0; i < s.steps().size(); i++) if (s.steps().get(i).distanceToSqr(from) < 0.01) on = i;
                    if (on < 0 && !go(level, from, s.base(), home, taken)) continue;
                    if (on < 0) joins(level, s.base(), s.head());
                    for (int i = on + 1; i < s.steps().size(); i++) steps.add(new Hop(s.steps().get(i)));
                    steps.add(new Slides(s));
                    playsAt = s.head();
                    return true;
                }
            }
            case PERCH -> {
                for (Playthings.Perch p : near(about(level, home).perches(), Playthings.Perch::top)) {
                    if (claimed(level, p.top()) || taken.stream().anyMatch(t -> t.distanceToSqr(p.top()) < 0.2)) continue;
                    for (Vec3 side : near(p.beside(), v -> v)) {
                        if (!go(level, from, side, home, taken)) continue;
                        joins(level, side, p.top());
                        steps.add(new Hop(p.top()));
                        steps.add(new Doing(Acts.LOOK, LOOKS, null));
                        steps.add(Steps.then(() -> did("perch")));
                        steps.add(new Doing(Acts.IDLE, STAYS, null));
                        steps.add(new Hop(side));
                        playsAt = p.top();
                        return true;
                    }
                }
            }
            case BUTT -> {
                if (!wears(Part.HORNS)) return false;
                for (Playthings.Perch p : near(about(level, home).perches(), Playthings.Perch::top)) for (YardChild on : near(level)) {
                    if (on.airborne() || on.position().distanceToSqr(p.top()) > 0.01) continue;
                    for (Vec3 side : near(p.beside(), v -> v)) {
                        if (p.off(level, side) == null || !go(level, from, side, home, taken)) continue;
                        on.waits();
                        steps.add(new Doing(Acts.IDLE, 4, p.top()));
                        steps.add(new Butts(p, on));
                        steps.add(new Doing(Acts.GLAD, GLADDENS, null));
                        return true;
                    }
                }
            }
            case WANDER -> {
                for (int i = 0; i < 6; i++) {
                    Vec3 to = Hops.nearest(level, home.add(random.nextInt(9) - 4, 0, random.nextInt(9) - 4), 1, v -> true);
                    if (to != null && go(level, from, to, home, taken)) return true;
                }
            }
            case HOME -> {
                return go(level, from, home, home, taken, Play.HOME);
            }
        }
        return false;
    }

    /** What there is to slide on and sit on. Choosing for herself she goes by the last look round; told to, she looks again. */
    private Playthings about(ServerLevel level, Vec3 home) {
        return choosing ? Things.round(level, this).first() : Playthings.round(level, home);
    }

    /** How she comes to it, once she's out of her block (The Yard, section 3): she's on her way there already, and this is what she does before, or when she gets there. A bold one just goes. */
    private void joins(ServerLevel level, Vec3 by, Vec3 at) {
        if (!freed()) return;
        switch (temperament()) {
            case SHY -> {
                // From behind something, till she's seen how it goes. She works out the way again from there.
                steps.clear();
                steps.addAll(Joins.first(this, level, at));
                steps.add(Steps.goTo(by));
            }
            case CAREFUL, SILLY -> steps.addAll(Joins.first(this, level, at));
            case KIND -> {
                YardChild o = near(level).stream().filter(x -> x.freed() && x.free() && x.position().distanceTo(at) < 12).findFirst().orElse(null);
                if (o == null) return;
                // After you: from here, so as not to be in the way herself.
                steps.push((c, l) -> {
                    if (!o.free() || o.isRemoved()) return Step.How.DONE;
                    playsAt = null;
                    boolean goes = o.asked(l, play == Play.PERCH ? Play.PERCH : Play.SLIDE, at);
                    playsAt = at;
                    if (goes) {
                        met(o);
                        o.met(this);
                        next(List.of(new Doing(Acts.CLAP, 100, at)));
                    }
                    return Step.How.DONE;
                });
                steps.push(new Doing(Acts.WAVE, 24, o.position()));
            }
            default -> {}
        }
    }

    /** Adds the hops there. */
    private boolean go(ServerLevel level, Vec3 from, Vec3 to, Vec3 home, List<Vec3> taken) {
        return go(level, from, to, home, taken, Play.GAME);
    }

    private boolean go(ServerLevel level, Vec3 from, Vec3 to, Vec3 home, List<Vec3> taken, Play what) {
        List<Vec3> way = Hops.route(level, from, to, home, taken, hops(), what == Play.HOME ? v -> true : lit(level));
        if (way == null) return false;
        for (Vec3 v : way) steps.add(new Hop(v));
        return true;
    }

    private <T> List<T> near(List<T> of, java.util.function.Function<T, Vec3> where) {
        return of.stream().sorted(Comparator.comparingDouble(t -> where.apply(t).distanceToSqr(wanted == null || !(t instanceof Playthings.Slide || t instanceof Playthings.Perch) ? position() : wanted))).toList();
    }

    private List<YardChild> near(ServerLevel level) {
        return level.getEntitiesOfClass(YardChild.class, getBoundingBox().inflate(2 * Playthings.REACH), c -> c != this && c.isAlive());
    }

    /** Where the others are. */
    private List<Vec3> others(ServerLevel level) {
        return near(level).stream().map(Entity::position).toList();
    }

    private boolean claimed(ServerLevel level, Vec3 at) {
        if (Floors.kept(this, at)) return true;
        for (YardChild c : near(level)) {
            if (c.playsAt == null || c.playsAt.distanceToSqr(at) >= 0.01) continue;
            // A bold one goes first, if whoever's having it isn't there yet.
            boolean there = c.airborne() || c.position().subtract(at).horizontalDistance() < 3 || c.position().distanceTo(at) < position().distanceTo(at);
            if (there || temperament() != Temperament.BOLD || c.temperament() == Temperament.BOLD) return true;
            c.playsAt = null;
            c.next(List.of(new Doing(Acts.LOOK, LOOKS, position()), new Doing(Acts.IDLE, 60, at)));
        }
        return false;
    }

    /**
     * She can't do the next thing. She gets to where she can stand, looks at what stopped her and finds another way; if there's none she goes
     * home, by hops if they'll take her and at once if not.
     */
    private void refuse(ServerLevel level) {
        Play wanted = play;
        BlockPos at = obstacle;
        int times = refused + 1;
        if (!Hops.stands(level, position())) {
            // Left hanging, by a floor that's gone or a slide that's shut under her: down to the nearest place she can hop to.
            Vec3 to = Hops.nearest(level, position().add(0, -0.5, 0), 4, v -> Hops.hop(level, position(), v) != null);
            if (to == null || times > GIVES_UP) {
                placeHome(level);
                return;
            }
            steps.clear();
            steps.add(new Hop(to));
        } else {
            Vec3 bound = wanted == Play.GAME && times < GIVES_UP ? bound() : null;
            if (bound != null) {
                // A game waits while she looks at what's in the way and finds another way round it.
                while (steps.peek() instanceof Hop) steps.poll();
                steps.push(Steps.goTo(bound));
                steps.push(new Doing(Acts.LOOK, LOOKS, at == null ? null : Vec3.atCenterOf(at)));
                refused = times;
                obstacle = null;
                return;
            }
            steps.clear();
            steps.add(new Doing(Acts.LOOK, LOOKS, at == null ? null : Vec3.atCenterOf(at)));
        }
        if (wanted == Play.GAME) {
            // She was on her way and there's no other: home, unless there's something else for her to do by then.
            if (times > 1) steps.add(new Again(Play.HOME));
            // Whoever set her on it knows what to do about it.
            Runnable told = cut;
            cut = null;
            if (told != null) told.run();
        } else steps.add(new Again(wanted == null ? Play.HOME : wanted));
        refused = times;
        obstacle = null;
    }

    /** Where the hops she's in the middle of were taking her, or null if it wasn't a hop that couldn't be made. */
    private @Nullable Vec3 bound() {
        Vec3 to = null;
        for (Step s : steps) {
            if (!(s instanceof Hop h)) break;
            to = h.to;
        }
        return to;
    }

    private void waits() {
        if (steps.peek() instanceof Doing d && d.what == Acts.IDLE) d.ticks += STUCK;
    }

    /** Knocked off a perch. */
    private void tumble(Hops.Arc off, Vec3 from) {
        stop();
        steps.add(new Tumbles(off, from));
    }

    // ---- The steps she does it in ----

    /** Every two or three hops. */
    private void looksAbout() {
        // Not in a game, where somebody's waiting for her or after her; nor in a tune, which keeps time. A job's her own business.
        if (play == null || play == Play.GAME && (!Jobs.on(this) || Tunes.plays(this)) || ++hopped < 2 + (tickCount & 1)) return;
        hopped = 0;
        if (steps.size() > 1 && steps.stream().skip(1).findFirst().orElse(null) instanceof Hop) next(List.of(new Doing(Acts.LOOK, GLANCES, null)));
    }

    /** Where she'll go at night: only where it's lit, unless she has the scarf. By day it's anywhere. */
    private java.util.function.Predicate<Vec3> lit(ServerLevel level) {
        Vec3 from = position();
        return v -> !dark(level, v) || home != null && v.distanceTo(home) < 1.5 || v.distanceToSqr(from) < 0.01;
    }

    /** Too dark for her there now. */
    boolean dark(ServerLevel level, Vec3 at) {
        return (nights && !Arrival.day(level) || entityTags().contains(NIGHTS)) && level.dimension().equals(Level.OVERWORLD) && !wears(Part.SCARF) && !Tricks.passing(this) && !Evening.tidying(this) && !Callings.led(this)
                && level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, BlockPos.containing(at.x, at.y + 0.1, at.z)) < LIT;
    }

    /** Off for tests, which may be run at any hour. For a child with the tag it's always night. */
    static boolean nights = true;
    static final String NIGHTS = "garden_yard_nights";

    /** A step of her own, which counts its ticks. */
    private abstract static class Own implements Step {
        int t;
    }

    /** One hop: a crouch, the arc and a squash. If something gets in the way after she's left the ground, she goes back the way she came. */
    static final class Hop extends Own {
        private final Vec3 to;
        private Hops.@Nullable Arc arc;
        private int crouch, i, landed, waited;
        private boolean back;

        Hop(Vec3 to) {
            this.to = to;
        }

        @Override
        public boolean moving() {
            return arc != null;
        }

        @Override
        public How tick(YardChild child, ServerLevel level) {
            Vec3 way = to.subtract(child.position());
            if (arc == null) {
                if (way.lengthSqr() < 1.0E-4) return How.DONE;
                if (child.others(level).stream().anyMatch(o -> o.distanceToSqr(to) < 0.3)) {
                    // Somebody's there. She waits for them a little.
                    if (child.act() != Acts.IDLE) child.act(Acts.IDLE);
                    return ++waited > 40 ? How.REFUSED : How.GOING;
                }
                arc = Hops.hop(level, child.position(), to);
                if (arc == null || !Hops.stands(level, to)) {
                    arc = null;
                    child.obstacle = Hops.refusal(level, child.position(), to);
                    return How.REFUSED;
                }
                float round = way.horizontalDistanceSqr() < 1.0E-4 ? 0 : Math.abs(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-way.x, way.z)) - child.getYRot()));
                crouch = Math.max(CROUCH, Mth.ceil(round / TURNS));
                child.entityData.set(HOP_TICKS, crouch << 8 | arc.ticks());
                child.act(Acts.HOP);
            }
            if (t < crouch) {
                child.face(way, TURNS);
                t++;
                return How.GOING;
            }
            if (landed > 0) {
                if (++landed <= SQUASH) return How.GOING;
                if (back) return How.REFUSED;
                child.looksAbout();
                return How.DONE;
            }
            Vec3 next = arc.at()[back ? i - 1 : i + 1];
            BlockPos hit = Hops.between(level, child.position(), next, null);
            if (hit != null) {
                child.obstacle = hit;
                if (back) {
                    child.placeHome(level);
                    return How.GOING;
                }
                if (i == 0) return How.REFUSED;
                back = true;
                return How.GOING;
            }
            child.put(next);
            i += back ? -1 : 1;
            if (i == (back ? 0 : arc.ticks())) {
                landed = 1;
                child.playSound(SoundEvents.STONE_STEP, 0.4f, 1.1f + child.random.nextFloat() * 0.3f);
            }
            return How.GOING;
        }
    }

    /** She turns at the top, sits, and goes down it. The first time, she comes out of her block at the foot. */
    private final class Slides extends Own {
        private final Playthings.Slide slide;
        private Hops.@Nullable Arc path;
        /** From which tick on she's off the end of it and in the air, or -1. */
        private int i, flies = -1;

        /** A light one comes off the end of it, and glides on past the foot. */
        private Hops.@Nullable Arc slides(ServerLevel level, Playthings.Slide s) {
            Hops.Arc all = s.path(level, !freed(), freed() ? -leaning() : 0);
            double past = !freed() ? 0 : FLIGHT[Math.max(0, Costs.build(YardChild.this))] + Costs.flies(YardChild.this, level, slide) - cost(Part.Cost.FLIES);
            // Wet, it's twice as fast.
            boolean wet = all != null && freed() && Plays.slips(level, s, position());
            if (all == null || past <= 0) return wet ? new Hops.Arc(Plays.fast(level, all.at())) : all;
            int off = 0;
            for (int k = 0; k < all.at().length; k++) if (all.at()[k].y > s.foot().y + 0.45) off = k;
            Vec3 way = new Vec3(s.down().getStepX(), 0, s.down().getStepZ()), lands = Moves.lands(level, YardChild.this, all.at()[off], way, s.foot(), 0.25, past);
            if (lands == null) return wet ? new Hops.Arc(Plays.fast(level, all.at())) : all;
            Vec3[] air = Moves.glide(all.at()[off], lands), down = java.util.Arrays.copyOf(all.at(), off + 1);
            if (wet) down = Plays.fast(level, down);
            off = down.length - 1;
            Vec3[] at = java.util.Arrays.copyOf(down, off + air.length);
            System.arraycopy(air, 0, at, off, air.length);
            flies = off + 1;
            return new Hops.Arc(at);
        }

        Slides(Playthings.Slide slide) {
            this.slide = slide;
        }

        @Override
        public boolean moving() {
            return path != null;
        }

        @Override
        public How tick(YardChild child, ServerLevel level) {
            Vec3 way = new Vec3(slide.down().getStepX(), 0, slide.down().getStepZ());
            if (path == null) {
                if (t++ == 0) act(Acts.SIT);
                face(way, TURNS / 2);
                if (t <= SITS) return How.GOING;
                path = slides(level, slide);
                if (path == null) {
                    obstacle = BlockPos.containing(slide.head().add(way));
                    return How.REFUSED;
                }
                act(Acts.SLIDE);
            }
            BlockPos hit = Hops.between(level, position(), path.at()[i + 1], null);
            if (hit != null) {
                obstacle = hit;
                return How.REFUSED;
            }
            put(path.at()[++i]);
            if (i == flies) act(Acts.GLAD);
            if (i % 5 == 1 && (flies < 0 || i < flies)) playSound(SoundEvents.STONE_STEP, 0.25f, 0.7f);
            if (i < path.ticks()) return How.GOING;
            did("slide");
            if (heavy()) {
                puff(level);
                playSound(SoundEvents.STONE_HIT, 0.7f, 0.7f);
                steps.add(new Doing(Acts.STILL, 6, null));
            }
            steps.add(freed() ? new Doing(Acts.GLAD, GLADDENS, null) : new Frees(slide.down()));
            return How.DONE;
        }
    }

    /** She stands up out of her block and lands on her own two feet beside it. */
    private final class Frees extends Own {
        private final Direction way;
        private Hops.@Nullable Arc out;
        private @Nullable BlockPos left;

        Frees(Direction way) {
            this.way = way;
        }

        @Override
        public boolean moving() {
            return true;
        }

        @Override
        public How tick(YardChild child, ServerLevel level) {
            if (t == 0) {
                BlockPos here = blockPosition();
                Hops.Tops tops = new Hops.Tops(level, here.getY() - 3, here.getY() + 1);
                List<Vec3> taken = others(level);
                for (int far = 1; far <= 2 && out == null; far++) for (Direction d : List.of(way, way.getClockWise(), way.getCounterClockWise(), way.getOpposite())) {
                    BlockPos p = here.relative(d, far);
                    for (Vec3 at : tops.in(p.getX(), p.getZ())) if (out == null && taken.stream().allMatch(o -> o.distanceToSqr(at) > 0.4)) out = Hops.hop(level, position(), at);
                }
                left = null;
                BlockState state = level.getBlockState(here);
                // Only where it's flat, and there's nothing there to lose; and never with no way for her out of it.
                if (out != null && (owner == null || Claims.mayTake(level, here, owner)) && state.canBeReplaced() && state.getFluidState().isEmpty() && Math.abs(getY() - here.getY()) < 0.01) {
                    leaving = left = here;
                    level.setBlockAndUpdate(here, Yard.PLINTH.get().defaultBlockState().setValue(Plinth.FACING, getDirection()));
                }
            }
            // The block she leaves has to be drawn before the one round her goes.
            int i = t++ - SHOWS;
            if (i < 0) return How.GOING;
            if (i == 0) {
                freed(true);
                Lives.of(level.getServer()).out(level, YardChild.this, left);
                playSound(SoundEvents.STONE_BREAK, 0.6f, 1.2f);
                puff(level);
                act(Acts.FREE);
            }
            if (out != null && i < out.ticks()) {
                if (Hops.between(level, position(), out.at()[i + 1], leaving) != null) {
                    placeHome(level);
                    return How.GOING;
                }
                put(out.at()[i + 1]);
            } else leaving = null;
            if (i + 1 < FREES) return How.GOING;
            // Her own two feet first, and then a look back at what she came out of.
            if (left != null) steps.add(new Doing(Acts.LOOK, LOOKS, Vec3.atBottomCenterOf(left)));
            return How.DONE;
        }
    }

    /** One movement where she is, for a while, turned to something if it's given. */
    static final class Doing extends Own {
        private final int what;
        private final @Nullable Vec3 at;
        private int ticks;

        Doing(int what, int ticks, @Nullable Vec3 at) {
            this.what = what;
            this.ticks = ticks;
            this.at = at;
        }

        @Override
        public How tick(YardChild child, ServerLevel level) {
            if (t == 0) child.act(what);
            if (at != null) child.face(at.subtract(child.position()), TURNS / 2);
            if (!Hops.stands(level, child.position())) return How.REFUSED;
            if (what == Acts.TUMBLE && t > 12 && Floors.raised(child, level)) return How.DONE;
            return ++t < ticks ? How.GOING : How.DONE;
        }

        @Override
        public boolean waits() {
            return true;
        }
    }

    /** Works it out again, after she's looked at what stopped her. */
    private final class Again extends Own {
        private final Play what;

        Again(Play what) {
            this.what = what;
        }

        @Override
        public How tick(YardChild child, ServerLevel level) {
            int times = refused;
            steps.clear();
            playsAt = null;
            play = what;
            if (times < GIVES_UP && what != Play.HOME && plan(level, what)) return How.DONE;
            steps.clear();
            playsAt = null;
            play = Play.HOME;
            if (times > 2 * GIVES_UP || !plan(level, Play.HOME)) steps.add(new Stranded());
            return How.DONE;
        }
    }

    /** There's no way home. She sits down where she is, and she's there as soon as nobody's looking, or after ten seconds whoever is. */
    private final class Stranded extends Own {
        @Override
        public How tick(YardChild child, ServerLevel level) {
            if (t == 0) act(Acts.SIT);
            if (++t > STUCK || t > 20 && !Arrival.seen(level, position()) && (home == null || !Arrival.seen(level, home))) placeHome(level);
            return How.GOING;
        }

        @Override
        public boolean waits() {
            return true;
        }
    }

    /** Her horns, and whoever's on the perch. */
    private final class Butts extends Own {
        private final Playthings.Perch perch;
        private final YardChild on;

        Butts(Playthings.Perch perch, YardChild on) {
            this.perch = perch;
            this.on = on;
        }

        @Override
        public How tick(YardChild child, ServerLevel level) {
            if (t == 0) act(Acts.BUTT);
            face(perch.top().subtract(position()), TURNS);
            if (t == LANDS) {
                if (!on.isAlive() || on.airborne() || on.position().distanceToSqr(perch.top()) > 0.01) return How.REFUSED;
                Hops.Arc off = perch.off(level, position(), 2 + (int) reach(Part.HORNS));
                if (off == null) return How.REFUSED;
                did("butt");
                met(on);
                on.met(child);
                playSound(SoundEvents.STONE_HIT, 1, 0.8f);
                Teach.seen(level, YardChild.this, "butt", position(), Acts.BUTT);
                if (push() > on.hold()) on.tumble(off, position());
                else {
                    // She doesn't budge, and it's the other who goes over.
                    on.startsSoon(List.of(new Doing(Acts.LAUGH, 30, position())));
                    next(List.of(new Doing(Acts.TUMBLE, TUMBLES, null)));
                }
            }
            return ++t < BUTTS ? How.GOING : How.DONE;
        }
    }

    /** Over like a skittle, off the far side, a rock or two, and up again. */
    private final class Tumbles extends Own {
        private final Hops.Arc off;
        private final Vec3 from;

        Tumbles(Hops.Arc off, Vec3 from) {
            this.off = off;
            this.from = from;
        }

        @Override
        public boolean moving() {
            return true;
        }

        @Override
        public How tick(YardChild child, ServerLevel level) {
            if (t == 0) {
                // She goes over backwards, whichever way she was looking.
                face(from.subtract(position()), 360);
                act(Acts.TUMBLE);
            }
            if (t < off.ticks()) {
                if (Hops.between(level, position(), off.at()[t + 1], null) != null) {
                    placeHome(level);
                    return How.GOING;
                }
                put(off.at()[t + 1]);
                if (t + 1 == off.ticks()) playSound(SoundEvents.STONE_HIT, 0.7f, 1.2f);
            }
            return ++t < TUMBLES ? How.GOING : How.DONE;
        }
    }

    // ---- For her renderer ----

    /** Ticks she takes to bend into another shape. */
    private static final int BENDS = 14;

    /** How she's built as she bends from one shape to the next: a little too far, and back. */
    public float bent(float partial) {
        float t = (tickCount + partial - bentAt) / BENDS;
        if (t >= 1) return bentTo;
        float u = Math.max(0, t) - 1;
        return bentFrom + (bentTo - bentFrom) * (1 + 2.7f * u * u * u + 1.7f * u * u);
    }

    /** How far she's stretched while she does, or squashed if it's under nothing. */
    public float bends(float partial) {
        float t = (tickCount + partial - bentAt) / BENDS;
        return t <= 0 || t >= 1 ? 0 : 0.22f * Math.signum(bentTo - bentFrom) * Mth.sin(Mth.PI * t) * (1 - t / 2);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) return;
        if (since() != nowSince || act() != now) {
            was = now;
            wasSince = nowSince;
            now = act();
            nowSince = since();
        }
        if (shownLean() != bentTo) {
            bentFrom = tickCount < 5 ? shownLean() : bent(0);
            bentTo = shownLean();
            bentAt = tickCount;
        }
        leanO = lean;
        double along = Math.hypot(getX() - xo, getZ() - zo);
        float to = act() == Acts.SLIDE && along > 0.01 ? (float) Mth.clamp(Math.atan2(yo - getY(), along), 0, 1) : 0;
        lean += (to - lean) * 0.5f;
    }

    /** What she was doing before what she's doing now, and the tick that began. */
    public int was() {
        return was;
    }

    public int wasSince() {
        return wasSince;
    }

    /** Ticks she leans back for before this hop, and then how long she's in the air. */
    public int crouches() {
        return entityData.get(HOP_TICKS) >> 8;
    }

    public int flies() {
        return entityData.get(HOP_TICKS) & 255;
    }

    /** How steep it is where she's sliding, in radians. */
    public float lean(float partial) {
        return Mth.lerp(partial, leanO, lean);
    }
}
