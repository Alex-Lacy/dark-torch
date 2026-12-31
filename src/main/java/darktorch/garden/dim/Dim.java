package darktorch.garden.dim;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * A Dim's body (the Dark Room, spec sections 2 and 12): only a view of a resident in the server's record.
 * It is not a living entity: nothing can hurt it, it cannot be clicked (so taps reach the glass), it has no
 * gravity or collision, and it is never saved to a chunk. It knows the two cells of its hop and when the
 * hop began; the client draws the arc. Everything the renderer needs is synced data set by the server
 * (or by a summon's tags, for staging and films).
 *
 * Ticks here are the level's game time cut to an int; 0 means "never".
 */
public class Dim extends Entity {
    private static <T> EntityDataAccessor<T> id(net.minecraft.network.syncher.EntityDataSerializer<T> s) {
        return SynchedEntityData.defineId(Dim.class, s);
    }

    private static final EntityDataAccessor<Integer> KIND = id(EntityDataSerializers.INT);
    /** -2 long 2, -1 long 1, 0 plain, 1 round 1, 2 round 2. Only a player's own first Dim reaches the ends. */
    private static final EntityDataAccessor<Integer> STAGE = id(EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BELLY = id(EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TUFT = id(EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PATTERN = id(EntityDataSerializers.INT);
    /** One bit for each floor's spark, Keter 0 to Malkuth 10 (section 10). */
    private static final EntityDataAccessor<Integer> SPARKS = id(EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FLAGS = id(EntityDataSerializers.INT);
    /** Belly brightness: 1 is usual, 0.4 while holding still for another's turn, 1.3 just after eating. */
    private static final EntityDataAccessor<Float> BRIGHT = id(EntityDataSerializers.FLOAT);
    /** Which way its window faces, as {@link Direction#get2DDataValue()}. */
    private static final EntityDataAccessor<Integer> FRONT = id(EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> FROM = id(EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<BlockPos> TO = id(EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> HOP_TICK = id(EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HOP_LENGTH = id(EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACT = id(EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACT_TICK = id(EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACT_ARG = id(EntityDataSerializers.INT);
    /** Where it looks when {@link #LOOKS_AT_SPOT} is set. */
    private static final EntityDataAccessor<BlockPos> LOOK = id(EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> FLARE_TICK = id(EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FLARE_LENGTH = id(EntityDataSerializers.INT);
    /** When an outline began to fill with colour (belly first, tuft last, 36 ticks). */
    private static final EntityDataAccessor<Integer> FILL_TICK = id(EntityDataSerializers.INT);
    /** Whose household it belongs to, as the two halves of the owner's id; both 0 when nobody's (staging). */
    private static final EntityDataAccessor<Long> OWNER_MOST = id(EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> OWNER_LEAST = id(EntityDataSerializers.LONG);
    /** The four knacks (spec 17.1), six bits each: Spring, then Glow, Slip, Thirst. */
    private static final EntityDataAccessor<Integer> KNACKS = id(EntityDataSerializers.INT);
    /** How many lives its line had before it: the rings on its wick (17.4). */
    private static final EntityDataAccessor<Integer> LIVES = id(EntityDataSerializers.INT);
    /** What it grew up into (17.3), 0 while young: see {@link #grown(int, int, int)}. */
    private static final EntityDataAccessor<Integer> GROWN = id(EntityDataSerializers.INT);
    /** The body it would become now, in the same form as {@link #GROWN}; thrown as its shadow on the back wall while it flares. 0 for none. */
    private static final EntityDataAccessor<Integer> SHADOW = id(EntityDataSerializers.INT);
    /** Its elder's flame colour, a streak in its tuft (17.4); 0 for none. */
    private static final EntityDataAccessor<Integer> STREAK = id(EntityDataSerializers.INT);
    /** Which way it turns (17.5): -7 Apart to 7 Near. Read from posture only. */
    private static final EntityDataAccessor<Integer> BOND = id(EntityDataSerializers.INT);

    /** Flags. */
    public static final int OUTLINE = 1, ASLEEP = 2, EYES_ONLY = 4, GUEST = 8, YOURS = 16, LOOKS_AT_SPOT = 32, LOOKS_AT_PLAYER = 64,
            /** Not behind glass: at the edge of a campfire's light or on a first night (sections 10 and 13). Drawn free-standing, turned to {@link #front()}. */
            LOOSE = 128,
            /** Gone dark for Seek (section 8.3): nothing shows but the lit tip of its wick. */
            HIDING = 256,
            /** Within an abyssal light's blackout (section 5 rule 7): set together with {@link #EYES_ONLY}; the tip of its tuft shows too. */
            BLACKOUT = 512,
            /** A grown Dim that has passed its flame on (17.4): it sits more than it hops. */
            ELDER = 1024,
            /** A wild Dim come to race (17.2). {@link #actArg()} of {@link #RUN_READY} says which caller. */
            CALLER = 2048,
            /** What the three bits above that are counted in: which caller, {@link #HOPPER} to {@link #UNLIT}, for as long as it is here ({@link #caller()}). */
            CALLER_IS = 4096;

    /** Knacks, as indexes into {@link #knack(int)}. */
    public static final int SPRING = 0, GLOW = 1, SLIP = 2, THIRST = 3;
    /** Grown bodies (17.3): the four, then the four heirlooms. */
    public static final int YOUNG = 0, LEAPER = 1, BEACON = 2, COWL = 3, CASK = 4, FLICKER = 5, GEYSER = 6, LIGHTHOUSE = 7, CORONA = 8;
    /** Flames. */
    public static final int NO_FLAME = 0, WARM = 1, COLD = 2, STRANGE = 3;
    /** Callers, in the order they are met. */
    public static final int HOPPER = 0, BRIGHT_ONE = 1, SHY_ONE = 2, SPONGE = 3, PAIR = 4, UNLIT = 5;

    /** {@link #pattern()}: 0 is a plain belly; 1 to 11 are the floors' patterns, Keter 1 to Malkuth 11 (section 10). */
    public static final int NO_PATTERN = 0;

    /** What a Dim is doing, for the renderer. The number after each is {@link #actArg()}'s meaning, where it has one. */
    public static final int IDLE = 0, SIGNATURE = 1, FACE_PRESS = 2, PUFF = 3, WAVE = 4,
            /** Acting out a want: 0 nook, 1 soul floor, 2 hang, 3 high, 4 water, 5 mushroom, 6 deep, 7 lava, 8 snow, 9 your Dim long, 10 your Dim round, 11 a potted fern. */
            MIME = 5, LOOK_AWAY = 6, PAWS_ON_GLASS = 7, RAP = 8, TUMBLE = 9, RASPBERRY = 10, BOW = 11, JUMP = 12,
            GROW_ROUND = 13, GROW_LONG = 14, DRINK = 15, SHRUG = 16, BUMP = 17, SWAY = 18, LEAN_ON = 19, SAG = 20, COPY = 21,
            SHUFFLE = 22, PAT_WALL = 23, SHOW_PAGE = 24,
            /** Body leans one way before a hop and the wick the other: -1 body left (from the viewer), 1 body right; 2 and -2 for a double feint. */
            FEINT = 25, HEAD_TILT = 26, FLOP = 27, PAWS_UP = 28, LEAN_IN = 29,
            /** Flattened into the heap (section 9): arg is its layer, 0 on the floor to 2, plus 4 if it lies half a cell to the viewer's right, as bricks do. */
            HEAP = 30,
            /** Coughs up a small thing, which the server drops (the first-night gift, section 13). */
            COUGH = 31,
            /** Pats the floor beside it, to say "here" (first night, at a low hole in a wall). */
            PAT_FLOOR = 32,
            /** Holds up a small drawn page and points at it (section 11). */
            HOLD_PAGE = 33,
            /** Hops into, or out of, a dark lantern held at the glass (section 10): arg 0 in, 1 out. */
            LANTERN = 34,
            /** The sitter pats whoever is beside it, once and slowly: -1 the viewer's left, 1 the right (section 10). */
            PAT_BESIDE = 40,
            /** The sprout's leaf is knocked off by a knock on the glass, and grows again (section 10). */
            LEAF = 41,
            /** The last one holds a paw up against a light in the room, for 80 ticks: -1 the light is to the viewer's left, 1 the right (section 10). */
            SHADE = 42,
            /** Lined up at the start of a Run (17.2); for a caller, arg says which. */
            RUN_READY = 43,
            /** Crossing one cell of a course while it hops: arg 0 a sprint, 1 a hurdle cleared, 2 a hurdle scrambled over, 3 a swim, 4 a sip at a post, 5 feeling along the wall in the dark, 6 slipping through the dark, 7 lighting its own way. Add 16 for a clean stride after a good cheer. */
            RUN_CELL = 44,
            /** The end of a Run: arg 1 it won, 0 it lost (a shrug, or a caller's bow). */
            RUN_END = 45,
            /** Asking for something (17.5): 0 a Run, 1 a ride in the lantern, 2 a torch show, 3 to pass its flame on, 4 a note block, 5 a lectern. Lasts 400 ticks unless answered. */
            ASK = 46,
            /** Its paw to the glass against the player's palm, then it turns to its housemates (17.5). */
            PALM = 47,
            /** The change at a torch show (17.3): arg is what it becomes, as {@link #grown()}. About 100 ticks; the body is the new one from tick 60. */
            GROW_UP = 48,
            /** Leans over and lights the candle beside it from its wick (17.4): arg -1 the viewer's left, 1 right. */
            LIGHT_WICK = 49,
            /** The new small Dim catching alight where the candle stood, its straight wick bending. */
            KINDLE = 50,
            /** An elder teaching at a lectern, and a resident learning (17.2). */
            TEACH = 51, LEARN = 52,
            /** Points at what it has seen through its pane ({@link #look()} is where), 17.2's Watch. */
            POINT = 53,
            /** Two elders acting out the heirloom their line could grow: arg is that body. */
            ACT_OUT = 54,
            /** Watching a race from its pane: turns to follow the runners, bounces when one passes. */
            WATCH_RUN = 55;

    /** Added to {@link #RUN_CELL}'s number for a clean stride after a good cheer. */
    public static final int RUN_CLEAN = 16;
    /** {@link #RAP}'s number when it isn't asking for a game but telling of a monster somebody here has seen (17.2's Watch); 0 asks for Tag, 1 for Seek. */
    public static final int RAP_WARNS = 2;

    /** On the server: the last thing it did that a plain neighbour can copy; its own idle until it has done anything. */
    private int habit = SIGNATURE;
    private static final java.util.Set<Integer> HABITS = java.util.Set.of(SIGNATURE, PUFF, WAVE, JUMP, HEAD_TILT, LOOK_AWAY, SWAY, SHRUG, BOW, TUMBLE, RASPBERRY, FLOP);

    public int habit() { return habit; }

    /** On the server: whether it is only eyes for a while (arriving, or out of a game's way), and whether an abyssal light blacks it out. */
    private boolean back, black;

    public void eyesOnly(boolean on) {
        back = on;
        set(EYES_ONLY, back || black);
    }

    public void blackout(boolean on) {
        if (black == on) return;
        black = on;
        set(BLACKOUT, on);
        set(EYES_ONLY, back || black);
    }

    public boolean steppedBack() { return back; }
    public boolean blackedOut() { return black; }

    public Dim(EntityType<? extends Dim> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
    }

    public Kind kind() { return Kind.of(entityData.get(KIND)); }
    public int stage() { return entityData.get(STAGE); }
    public Build build() { return Build.of(stage()); }
    public int belly() { return entityData.get(BELLY); }
    public int tuft() { return entityData.get(TUFT); }
    public int pattern() { return entityData.get(PATTERN); }
    public int sparks() { return entityData.get(SPARKS); }
    public int flags() { return entityData.get(FLAGS); }
    public boolean is(int flag) { return (flags() & flag) != 0; }
    public float bright() { return entityData.get(BRIGHT); }
    public Direction front() { return Direction.from2DDataValue(entityData.get(FRONT)); }
    public BlockPos from() { return entityData.get(FROM); }
    public BlockPos to() { return entityData.get(TO); }
    public int hopTick() { return entityData.get(HOP_TICK); }
    public int hopLength() { return entityData.get(HOP_LENGTH); }
    public int act() { return entityData.get(ACT); }
    public int actTick() { return entityData.get(ACT_TICK); }
    public int actArg() { return entityData.get(ACT_ARG); }
    public BlockPos look() { return entityData.get(LOOK); }
    public int flareTick() { return entityData.get(FLARE_TICK); }
    public int flareLength() { return entityData.get(FLARE_LENGTH); }
    public int fillTick() { return entityData.get(FILL_TICK); }
    /** One knack's points, by {@link #SPRING} to {@link #THIRST}. */
    public int knack(int which) { return entityData.get(KNACKS) >> 6 * which & 63; }
    public void knacks(int spring, int glow, int slip, int thirst) { entityData.set(KNACKS, spring & 63 | (glow & 63) << 6 | (slip & 63) << 12 | (thirst & 63) << 18); }
    public int lives() { return entityData.get(LIVES); }
    public void lives(int before) { entityData.set(LIVES, before); }
    /** Packs a grown look: body {@link #LEAPER} to {@link #CORONA}, flame {@link #WARM} to {@link #STRANGE}, bearing 1 Near or 2 Apart (0 neither). */
    public static int grown(int body, int flame, int bearing) { return body | flame << 4 | bearing << 6; }
    public int grown() { return entityData.get(GROWN); }
    public void grown(int look) { entityData.set(GROWN, look); }
    public int body() { return grown() & 15; }
    public int flame() { return grown() >> 4 & 3; }
    /** Which caller this is, or -1 for any other Dim. */
    public int caller() { return is(CALLER) ? flags() / CALLER_IS & 7 : -1; }
    public int bearing() { return grown() >> 6 & 3; }
    public int shadow() { return entityData.get(SHADOW); }
    public void shadow(int look) { entityData.set(SHADOW, look); }
    public int streak() { return entityData.get(STREAK); }
    public void streak(int rgb) { entityData.set(STREAK, rgb); }
    public int bond() { return entityData.get(BOND); }
    public void bond(int steps) { entityData.set(BOND, Math.clamp(steps, -7, 7)); }

    /** Whose household it belongs to, or null (staging). */
    public java.util.@org.jspecify.annotations.Nullable UUID owner() {
        long most = entityData.get(OWNER_MOST), least = entityData.get(OWNER_LEAST);
        return most == 0 && least == 0 ? null : new java.util.UUID(most, least);
    }

    /** The level's time as these fields keep it. */
    public int now() { return (int) level().getGameTime(); }

    public void kind(Kind k) { entityData.set(KIND, k.ordinal()); entityData.set(TUFT, k.tuft); }
    public void stage(int s) { entityData.set(STAGE, Math.clamp(s, -2, 2)); }
    public void belly(int rgb) { entityData.set(BELLY, rgb & 0xFFFFFF); }
    public void tuft(int rgb) { entityData.set(TUFT, rgb & 0xFFFFFF); }
    public void pattern(int p) { entityData.set(PATTERN, p); }
    public void sparks(int bits) { entityData.set(SPARKS, bits); }
    public void flags(int f) { entityData.set(FLAGS, f); }
    public void set(int flag, boolean on) { flags(on ? flags() | flag : flags() & ~flag); }
    public void bright(float b) { entityData.set(BRIGHT, b); }
    public void front(Direction d) { entityData.set(FRONT, d.get2DDataValue()); }

    /** Sits it in a cell, with no hop. */
    public void seat(BlockPos cell) {
        entityData.set(FROM, cell);
        entityData.set(TO, cell);
        entityData.set(HOP_TICK, 0);
        setPos(cell.getX() + 0.5, cell.getY(), cell.getZ() + 0.5);
    }

    /** Starts a hop from where it sits to another cell of its run; the body's position goes there at once and the client draws the arc. */
    public void hop(BlockPos cell, int ticks) {
        entityData.set(FROM, to());
        entityData.set(TO, cell);
        entityData.set(HOP_LENGTH, Math.max(1, ticks));
        entityData.set(HOP_TICK, now());
        setPos(cell.getX() + 0.5, cell.getY(), cell.getZ() + 0.5);
    }

    public boolean hopping() {
        return hopTick() != 0 && now() - hopTick() < hopLength();
    }

    public void act(int act, int arg) {
        if (HABITS.contains(act)) habit = act;
        entityData.set(ACT, act);
        entityData.set(ACT_ARG, arg);
        entityData.set(ACT_TICK, now());
    }

    public void lookAt(BlockPos spot) {
        entityData.set(LOOK, spot);
        flags(flags() & ~LOOKS_AT_PLAYER | LOOKS_AT_SPOT);
    }

    public void lookAtPlayer() {
        flags(flags() & ~LOOKS_AT_SPOT | LOOKS_AT_PLAYER);
    }

    public void lookAhead() {
        flags(flags() & ~(LOOKS_AT_SPOT | LOOKS_AT_PLAYER));
    }

    /** Its belly rises to full, holds, and closes like an iris as the ticks run out (Tag, and the torch show). */
    public void flare(int ticks) {
        entityData.set(FLARE_LENGTH, ticks);
        entityData.set(FLARE_TICK, ticks <= 0 ? 0 : now());
    }

    public void owner(java.util.@org.jspecify.annotations.Nullable UUID id) {
        entityData.set(OWNER_MOST, id == null ? 0L : id.getMostSignificantBits());
        entityData.set(OWNER_LEAST, id == null ? 0L : id.getLeastSignificantBits());
    }

    /** An outline starts to fill with colour. */
    public void fill() {
        entityData.set(FILL_TICK, now());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(KIND, 0).define(STAGE, 0).define(BELLY, 0xFFA028).define(TUFT, Kind.STUB.tuft).define(PATTERN, 0).define(SPARKS, 0)
                .define(FLAGS, 0).define(BRIGHT, 1f).define(FRONT, Direction.SOUTH.get2DDataValue())
                .define(FROM, BlockPos.ZERO).define(TO, BlockPos.ZERO).define(HOP_TICK, 0).define(HOP_LENGTH, 9)
                .define(ACT, IDLE).define(ACT_TICK, 0).define(ACT_ARG, 0).define(LOOK, BlockPos.ZERO)
                .define(FLARE_TICK, 0).define(FLARE_LENGTH, 0).define(FILL_TICK, 0)
                .define(OWNER_MOST, 0L).define(OWNER_LEAST, 0L)
                .define(KNACKS, 0).define(LIVES, 0).define(GROWN, 0).define(SHADOW, 0).define(STREAK, 0).define(BOND, 0);
    }

    @Override
    public void tick() {
        // It never moves by itself: the server seats it and the client draws its hops.
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isInvulnerable() {
        return true;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    /** Tags for summoning one by hand: Kind, Stage, Belly, Tuft, Pattern, Sparks, Flags, Bright, Front. It sits in the cell it is summoned in. */
    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        kind(Kind.of(in.getIntOr("Kind", 0)));
        stage(in.getIntOr("Stage", 0));
        belly(in.getIntOr("Belly", 0xFFA028));
        in.getInt("Tuft").ifPresent(this::tuft);
        pattern(in.getIntOr("Pattern", 0));
        sparks(in.getIntOr("Sparks", 0));
        flags(in.getIntOr("Flags", 0));
        bright(in.getFloatOr("Bright", 1f));
        entityData.set(FRONT, Math.floorMod(in.getIntOr("Front", Direction.SOUTH.get2DDataValue()), 4));
        BlockPos cell = blockPosition();
        entityData.set(FROM, cell);
        entityData.set(TO, cell);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        out.putInt("Kind", kind().ordinal());
        out.putInt("Stage", stage());
        out.putInt("Belly", belly());
        out.putInt("Tuft", tuft());
        out.putInt("Pattern", pattern());
        out.putInt("Sparks", sparks());
        out.putInt("Flags", flags());
        out.putFloat("Bright", bright());
        out.putInt("Front", entityData.get(FRONT));
    }
}
