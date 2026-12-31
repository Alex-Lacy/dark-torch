package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Faces;
import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Face of the Deep (daat-face-of-the-deep.md). It's the ground. Nothing of it moves about: lids part over eyes in the Deep, brows and cheeks
 * come up and go down, and whoever stands on it reads how it feels by what's under their feet. It has no bar, no name, no music and no sound.
 *
 * <p>It isn't anywhere until somebody in the Hollow Crown comes near the bottom of Da'at (AL, 30 December). Then it comes up out of the Deep, far enough
 * off to be seen whole, looks at them, and lies back down as the ground. Beaten or left, it sinks, and there's nothing there but the Deep.
 *
 * <p>Its home is the middle of its face, standing on the Deep; south is its chin.
 */
public class FaceOfTheDeep extends Fight<FaceOfTheDeep.Act> {
    public enum Act { SLEEPS, WAKES, WATCHES, SPEAKS, GALE, TWITCHES, SINKS, RISES, CHANGES, REGARDS, FOUNTAINS }

    public enum Mood { DROWSY, WINCING, FROWNING, PEERING, CALLING, FOUNTAINS }

    /** What a pair of lids is at. */
    public enum Lid { SHUT, SEAM, OPENS, OPEN, LASHES, PATTERS, FLUTTERS, SQUEEZES, SHUTS, FROZEN }

    /** Its warnings are all to be seen and not heard, so they're half a second longer than they would be. */
    public static final int WAKE = 160, SINK = 120, SEAM = 40, OPENING = 6, LASH = 40, PATTER = 30, CLAP = 14, CREEP = 70, SHUTTING = 4, BREATH = 40, PUFF = 14, PULL = 10, HUM = 40;
    /** Its change: when the water comes up, when its eyes open and when they freeze, and when it's over. */
    public static final int CHANGE = 200, RISES = 20, STARES = 60, FREEZES = 100;
    /** How long it looks at a lamp before it calls it, how far ahead a called lamp's mirror runs, and how long its skin beads before the water. */
    public static final int REGARD = 60, AHEAD = 60, BEADS = 50;
    /** Its coming: when all of its head is out, when its eyes open, when it begins to lie back, and when it's the ground. */
    public static final int RISE = 300, STANDS = 110, LOOKS = 125, LIES = 210;
    /** How far over the Deep somebody in the crown is when it comes, how far they have to go back up before it would again, and how long until it would anyway. */
    private static final int COMES = 56, LEFT = 80, AGAIN = 12000;
    /** How far down its face the water begins. */
    public static final int WET_Z = -8;
    /** Bits of its form: its second, beading, and under water. */
    private static final int SECOND = 1, BEADING = 2, WET = 4;
    /** Half as wide and half as high as it is. */
    public static final double WIDE = 36, HIGH = 48;
    public static final int EYES = 16, EYE_Z = -14, MOUTH_Z = 14;
    /** How late a blow can be and still count as struck in the fall. */
    private static final int LATE = 10;

    private static final EntityDataAccessor<Integer> MOOD = SynchedEntityData.defineId(FaceOfTheDeep.class, EntityDataSerializers.INT);
    /** Whose lamps are out, by the numbers of their entities, with a comma after each. */
    private static final EntityDataAccessor<String> OUT = SynchedEntityData.defineId(FaceOfTheDeep.class, EntityDataSerializers.STRING);

    /** Whose lamp it has called, or is looking at, by the number of their entity, and how far it has got with looking. */
    private static final EntityDataAccessor<Integer> CALLED = SynchedEntityData.defineId(FaceOfTheDeep.class, EntityDataSerializers.INT), RING = SynchedEntityData.defineId(FaceOfTheDeep.class, EntityDataSerializers.INT);

    /** How many blows its eyes have taken: they blench at each. */
    private static final EntityDataAccessor<Integer> BLOWS = SynchedEntityData.defineId(FaceOfTheDeep.class, EntityDataSerializers.INT);
    private int blows, blenched = -99;

    private void winces() {
        entityData.set(BLOWS, entityData.get(BLOWS) + 1);
    }

    /** On a screen: how much of the last blow still shows in its eyes, from 1 to 0. */
    public float blench(float partial) {
        if (blows != entityData.get(BLOWS)) {
            blows = entityData.get(BLOWS);
            blenched = tickCount;
        }
        return Math.clamp(1 - (tickCount + partial - blenched) / 10, 0, 1);
    }

    // ---- Its shape, from its home ----

    /** The cells of an eye, from the middle of it, and those of its mouth, from its home. */
    private static final Set<BlockPos> EYE = oval(6, 3), MOUTH = lipped(), LESSER = oval(2, 2), OUTER = lips(lips(MOUTH));

    private static Set<BlockPos> oval(int a, int b) {
        Set<BlockPos> out = new LinkedHashSet<>();
        for (int x = -a; x <= a; x++) for (int z = -b; z <= b; z++) if (Mth.square(x / (a + 0.6)) + Mth.square(z / (b + 0.6)) <= 1) out.add(new BlockPos(x, 0, z));
        return out;
    }

    private static Set<BlockPos> lipped() {
        Set<BlockPos> out = new LinkedHashSet<>();
        for (int x = -12; x <= 12; x++) for (int z = -1; z <= 1; z++) if (z == 0 || Math.abs(x) < 11) out.add(new BlockPos(x, 0, MOUTH_Z + z));
        return out;
    }

    /** Every cell that touches some others, with those. */
    private static Set<BlockPos> lips(Set<BlockPos> round) {
        Set<BlockPos> out = new LinkedHashSet<>(round);
        for (BlockPos c : round) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) out.add(c.offset(x, 0, z));
        return out;
    }

    /** Whether a cell of an eye is in the ditch round it. */
    private static boolean ditch(BlockPos c) {
        return !EYE.contains(c.north()) || !EYE.contains(c.south()) || !EYE.contains(c.east()) || !EYE.contains(c.west());
    }

    /** Whether a cell of an eye is on the top of it once it's frozen. */
    private static boolean crown(BlockPos c) {
        return Mth.square(c.getX() / 5.4) + Mth.square(c.getZ() / 2.6) < 1;
    }

    private static final int TALLEST = 4;

    /** How high its skin stands somewhere, as it feels: 0 is flat, and less than that a trench. */
    static int stands(int x, int z, Mood mood, int struck) {
        if (Mth.square(x / WIDE) + Mth.square(z / HIGH) > 1) return 0;
        BlockPos at = new BlockPos(x, 0, z);
        if (MOUTH.contains(at)) return 0;
        // Its lips stand a block high, and the rest is as it was sculpted.
        return OUTER.contains(at) ? 1 : Countenance.high(x, z, mood.ordinal(), struck);
    }

    private static final class Bowls {
        static final Arena ALL = all();

        static Arena all() {
            Arena a = new Arena();
            // Whatever was up when the world was last shut comes down, and any of its lesser eyes is filled.
            for (int x = (int) -WIDE; x <= WIDE; x++) for (int z = (int) -HIGH; z <= HIGH; z++) if (Mth.square(x / WIDE) + Mth.square(z / HIGH) <= 1) a.set(x, -1, z, AbyssBlocks.DEEP.get()).set(x, -2, z, Blocks.AIR);
            for (Mood m : Mood.values()) for (int side = -1; side <= 1; side += 2) for (int x = (int) -WIDE; x <= WIDE; x++) for (int z = (int) -HIGH; z <= HIGH; z++) {
                int high = stands(x, z, m, side);
                for (int y = 0; y < high; y++) a.set(x, y, z, Blocks.AIR);
                if (high < 0) a.set(x, -1, z, AbyssBlocks.DEEP.get()).set(x, -2, z, Blocks.AIR);
            }
            for (int side = -1; side <= 1; side += 2) for (BlockPos c : EYE) {
                int x = side * EYES + c.getX(), z = EYE_Z + c.getZ();
                a.set(x, 0, z, Blocks.AIR).set(x, 1, z, Blocks.AIR).set(x, -1, z, FightMobs.DEEP_LID.get()).set(x, -2, z, ditch(c) ? Blocks.AIR : FightMobs.DEEP_EYE.get());
                if (ditch(c)) a.set(x, -3, z, AbyssBlocks.DEEP.get());
            }
            for (BlockPos c : MOUTH) a.set(c.getX(), -1, c.getZ(), FightMobs.DEEP_LID.get()).set(c.getX(), -2, c.getZ(), FightMobs.DEEP_FLESH.get());
            return a;
        }
    }

    @Override
    public Arena arena() {
        return Bowls.ALL;
    }

    /** The Deep as it was before there was ever a face in it, wherever anything of it still is. */
    private static void smooths(ServerLevel level, BlockPos home) {
        for (BlockPos o : Bowls.ALL.blocks().keySet()) {
            BlockPos p = home.offset(o);
            BlockState now = level.getBlockState(p);
            if (o.getY() == -1) put(level, p, AbyssBlocks.DEEP.get());
            else if (o.getY() < -1 || now.is(FightMobs.DEEP_FOLD.get()) || now.is(FightMobs.DEEP_EYE.get())) put(level, p, Blocks.AIR);
        }
    }

    // ---- What it has ----

    private final class Eye {
        final Vec3 at;
        final int side;
        Lid lid = Lid.SHUT;
        int t, shut = 9999, open, met;
        double harm;
        @Nullable Prop show, pupil, soft;
        

        Eye(int side) {
            this.side = side;
            at = home.add(side * EYES, 0, EYE_Z);
        }

        void lid(Lid to) {
            lid = to;
            t = 0;
            if (show != null) show.state(to.ordinal() | (awake() ? 0x200 : 0));
            // Whoever's striking it is looking at its pupil and not at its lids, so that warns them too: it shrinks to a point.
            if (pupil != null && to != Lid.FROZEN) pupil.state(to == Lid.LASHES || to == Lid.PATTERS || to == Lid.SQUEEZES ? 4 : 1);
        }

        boolean over(Vec3 p) {
            return EYE.contains(new BlockPos(Mth.floor(p.x) - Mth.floor(at.x), 0, Mth.floor(p.z) - Mth.floor(at.z)));
        }

        boolean gapes() {
            return lid.ordinal() >= Lid.OPENS.ordinal();
        }
    }

    /** One that opens in its skin, where whoever it called was three seconds before. */
    private final class Lesser {
        final Vec3 at;
        final Prop ahead;
        final Set<BlockPos> cells = new LinkedHashSet<>();
        @Nullable Prop show, soft;
        int t;

        Lesser(ServerLevel level, BlockPos c) {
            at = Vec3.atBottomCenterOf(cell(c.getX(), 0, c.getZ()));
            for (BlockPos o : LESSER) cells.add(c.offset(o));
            ahead = Prop.put(level, FaceOfTheDeep.this, "ahead_eye", at, 0, Prop.NOTHING, Prop.NOTHING).state(Lid.OPENS.ordinal() | 0x200);
        }

        boolean near(BlockPos c, int by) {
            for (BlockPos o : cells) if (Math.abs(o.getX() - c.getX()) <= by && Math.abs(o.getZ() - c.getZ()) <= by) return true;
            return false;
        }
    }

    private final List<Lesser> lessers = new ArrayList<>();
    private final List<Prop> columns = new ArrayList<>();
    private final List<Eye> eyes = new ArrayList<>();
    private final List<Prop> tongue = new ArrayList<>();
    private final Set<BlockPos> placed = new LinkedHashSet<>();
    private final Map<BlockPos, Integer> relief = new HashMap<>(), wanted = new HashMap<>();
    private final Map<UUID, Integer> burns = new HashMap<>(), out = new HashMap<>(), still = new HashMap<>(), stands = new HashMap<>(), scraped = new HashMap<>();
    /** How far somebody was falling a moment ago, and when they came down from it. */
    private final Map<UUID, Double> fell = new HashMap<>();
    private final Map<UUID, Integer> landed = new HashMap<>();
    private final Map<UUID, Vec3> was = new HashMap<>();
    /** What it has already done to somebody in this fight. The first of each hurts them a third as much, and the second two thirds. */
    private final Map<String, Integer> known = new HashMap<>();
    private final Set<UUID> pulled = new HashSet<>();
    /** When it was hurt, and by what share of itself. */
    private final List<double[]> hurts = new ArrayList<>();
    private @Nullable Prop lips, air, goose, skin, mouthAhead, gooseAhead;
    private @Nullable UUID called;
    private @Nullable Vec3 struckAt, gaze;
    private @Nullable Act next;
    private int calledFor, regards, calls, lead, wells, water, gazes, mouthFor;
    private boolean answered, picked;
    private @Nullable UUID author;
    private @Nullable String fed;
    private Vec3 aim = Vec3.ZERO, patch = Vec3.ZERO, itch = Vec3.ZERO;
    private double share;
    private int rest, struckSide = 1, turned = 1, dark, seen, frowns, squeezed, blind, words, soft, fedCd, gone, keepsFor;
    private boolean settled, parted, died, met;
    private Act last = Act.WATCHES, before = Act.WATCHES;

    public FaceOfTheDeep(EntityType<? extends FaceOfTheDeep> type, Level level) {
        super(type, level, "face_of_the_deep", Act.class, BossEvent.BossBarColor.WHITE);
        noPhysics = true;
        setNoGravity(true);
        setInvisible(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BLOWS, 0).define(MOOD, 0).define(OUT, "").define(CALLED, -1).define(RING, 0);
    }

    @Override
    protected boolean barred() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    public Mood mood() {
        return Mood.values()[entityData.get(MOOD)];
    }

    public boolean awake() {
        return act() != Act.SLEEPS && act() != Act.RISES;
    }

    /** Whether it has changed: its great eyes are frozen, and it calls lamps and opens lesser ones. */
    public boolean second() {
        return (form() & SECOND) != 0;
    }

    /** Whether there's water over the lower part of it, or there's about to be. */
    public boolean wet() {
        return (form() & WET) != 0;
    }

    /** How far it has got with calling somebody's lamp: 0 is not at all, and 1 is that it has. */
    public float calls(Entity p) {
        return entityData.get(CALLED) == p.getId() ? entityData.get(RING) / (float) REGARD : 0;
    }

    /** Whether it has called anybody's. */
    public boolean calling() {
        return entityData.get(RING) >= REGARD;
    }

    /** How high the water under somebody is, so many ticks after it broke through. */
    public static double column(double t) {
        if (t < 40) return 30 * Mth.smoothstep((float) Math.max(0, t) / 40);
        if (t < 100) return 30;
        return t < 150 ? Mth.lerp(Mth.smoothstep((float) (t - 100) / 50), 30, 1.2) : Math.max(0, 1.2 * (180 - t) / 30);
    }

    /** Whether somebody's lamp has been blown out: it still burns, but the Deep doesn't have it. */
    public boolean dark(Entity p) {
        return entityData.get(OUT).contains("," + p.getId() + ",");
    }

    /** How bright a light somebody has in their hands. */
    public static int lamp(Player p) {
        return Math.max(lamp(p.getMainHandItem()), lamp(p.getOffhandItem()));
    }

    private static int lamp(ItemStack held) {
        int light = held.getItem() instanceof BlockItem b ? b.getBlock().defaultBlockState().getLightEmission(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) : 0;
        return light > 6 ? light : 0;
    }

    private int sees(ServerPlayer p) {
        return out.containsKey(p.getUUID()) ? 0 : lamp(p);
    }

    /** Whether somewhere's on it, however high over it. */
    public boolean over(Vec3 p) {
        Vec3 from = home == null ? position() : home;
        return Mth.square((p.x - from.x) / WIDE) + Mth.square((p.z - from.z) / HIGH) <= 1;
    }

    private boolean on(Entity e) {
        return over(e.position()) && e.getY() > home.y - 4 && e.getY() < home.y + 90;
    }

    /** Whoever's on it and can be hurt, whether or not they've had any part in it. */
    private List<ServerPlayer> about(ServerLevel level) {
        List<ServerPlayer> all = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && on(p)) all.add(p);
        return all;
    }

    /** One for the server and one for whoever's playing: to the game the two of them are the same entity. */
    private static final Set<FaceOfTheDeep> ABOUT = weak(), SHOWN = weak();

    private static Set<FaceOfTheDeep> weak() {
        return java.util.Collections.synchronizedSet(java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>()));
    }

    private static List<FaceOfTheDeep> about(Level level) {
        return List.copyOf(level.isClientSide() ? SHOWN : ABOUT);
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        (level().isClientSide() ? SHOWN : ABOUT).add(this);
    }

    /** The one somebody's on, on either side, or null. */
    public static @Nullable FaceOfTheDeep under(Entity e, double most) {
        for (FaceOfTheDeep f : about(e.level())) if (f.level() == e.level() && !f.isRemoved() && f.over(e.position()) && e.getY() > f.getY() - 4 && e.getY() < f.getY() + most) return f;
        return null;
    }

    /** The one somebody's within so far of, whether or not they're on it. */
    public static @Nullable FaceOfTheDeep near(Entity e, double within) {
        for (FaceOfTheDeep f : about(e.level())) if (f.level() == e.level() && !f.isRemoved() && f.position().subtract(e.position()).horizontalDistance() < within) return f;
        return null;
    }

    private BlockPos cell(int x, int y, int z) {
        return new BlockPos(Mth.floor(home.x) + x, Mth.floor(home.y) + y, Mth.floor(home.z) + z);
    }

    private BlockPos at(Vec3 p) {
        return new BlockPos(Mth.floor(p.x) - Mth.floor(home.x), 0, Mth.floor(p.z) - Mth.floor(home.z));
    }

    private static void put(ServerLevel level, BlockPos p, BlockState s) {
        if (level.getBlockState(p) != s) level.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static void put(ServerLevel level, BlockPos p, Block b) {
        put(level, p, b.defaultBlockState());
    }

    /** The heart is the only sound on this floor, so it makes none. If it's ever let, only those on it hear it, and quieter than their hearts. */
    private void noise(Vec3 at, SoundEvent what, float pitch) {
        if (number("sounds", 0) <= 0 || !(level() instanceof ServerLevel level)) return;
        for (ServerPlayer p : level.players()) if (on(p)) p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(what), SoundSource.HOSTILE, at.x, at.y, at.z, 0.5f, pitch, random.nextLong()));
    }

    // ---- What's its own ----

    @Override
    protected boolean keeps(BlockPos p) {
        if (!over(Vec3.atCenterOf(p))) return false;
        int y = p.getY() - Mth.floor(home.y);
        if (y >= -4 && y < 0) return true;
        BlockState s = level().getBlockState(p);
        return y >= 0 && y < TALLEST && (s.is(FightMobs.DEEP_FOLD.get()) || s.is(FightMobs.DEEP_EYE.get()));
    }

    static void register(IEventBus bus) {
        bus.addListener((BlockEvent.EntityPlaceEvent e) -> {
            for (FaceOfTheDeep f : List.copyOf(ABOUT)) if (!f.isRemoved() && f.level() == e.getLevel() && f.home != null && f.over(Vec3.atCenterOf(e.getPos())) && e.getPos().getY() >= f.home.y - 0.5 && e.getPos().getY() < f.home.y + 120) f.placed.add(e.getPos().immutable());
        });
        // What the dead leave on it lies there for an hour.
        bus.addListener((net.neoforged.neoforge.event.entity.living.LivingDropsEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            FaceOfTheDeep f = under(p, 90);
            if (f == null || !f.awake()) return;
            f.died = true;
            for (ItemEntity i : e.getDrops()) i.lifespan = 72000;
        });
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> {
            ABOUT.clear();
            LOW.clear();
        });
    }

    /**
     * Somebody has typed something in Da'at. What was typed on it, it has for the next thing it says.
     */
    public static void hears(ServerPlayer p, String said) {
        FaceOfTheDeep f = under(p, 8);
        if (f == null || f.home == null) return;
        if (f.awake() && f.fedCd <= 0 && !said.isBlank()) {
            f.fed = said;
            f.author = p.getUUID();
            f.fedCd = f.ticks("feeds", 400);
        }
    }

    /** Nothing else comes up out of Da'at while it's awake under somebody. */
    public static boolean hushes(ServerPlayer p) {
        FaceOfTheDeep f = under(p, 90);
        return f != null && f.awake();
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        if (!settled) settles(level);
        track(level);
        for (Eye e : eyes) tick(level, e);
        relief(level);
        if (rest > 0) rest--;
        squeezed--;
        frowns--;
        fedCd--;
        if (soft > 0 && --soft == 0) part(level, false);
        hurts.removeIf(h -> tickCount - h[0] > 300);
        switch (act()) {
            case SLEEPS -> {}
            case RISES -> {
                if (since >= RISE) begins(level);
            }
            case SINKS -> {
                if (since < SINK) break;
                // There's nothing left of it, and nothing to show that there ever was.
                notes(level);
                discard();
                return;
            }
            case WAKES -> {
                if (!second()) {
                    if (since == WAKE - SEAM - OPENING) opens(struck());
                } else if (since == WAKE - 60) stares(level);
                if (since < WAKE) break;
                if (second()) freezes(level);
                watches();
                // Whoever woke it has a while to see what they're standing on.
                rest = ticks("first_rest", 200);
            }
            case CHANGES -> changes(level);
            default -> awake(level);
        }
        lessers(level);
        if (skin != null) skin.state(!awake() ? 0 : act() == Act.SINKS ? 0x400 | (turned < 0 ? 8 : 0) : 0x200 | mood().ordinal() | (turned < 0 ? 8 : 0) | (form() & (BEADING | WET)) << 11);
        if (tickCount % 20 == 0) placed.removeIf(p -> level.getBlockState(p).isAir());
        if (tickCount % 400 == 0) for (Map<UUID, ?> m : List.of(was, still, stands, landed, scraped, fell)) m.keySet().removeIf(id -> level.getPlayerByUUID(id) == null);
    }

    private Eye struck() {
        return eyes.get(struckSide < 0 ? 0 : 1);
    }

    /** What it was at when the world was last shut, or it was last looked at. */
    private void settles(ServerLevel level) {
        settled = true;
        // What's drawn of it lies on its blocks, so it has to be in the middle of one.
        home(Vec3.atBottomCenterOf(BlockPos.containing(home)), homeYaw);
        setPos(home);
        for (int side = -1; side <= 1; side += 2) {
            Eye e = new Eye(side);
            eyes.add(e);
            e.show = Prop.put(level, this, "eye", e.at, 0, Prop.NOTHING, Prop.NOTHING);
        }
        skin = Prop.put(level, this, "skin", home, 0, Prop.NOTHING, Prop.NOTHING);
        lips = Prop.put(level, this, "lips", home.add(0, 0, MOUTH_Z), 0, Prop.NOTHING, Prop.NOTHING);
        long now = System.currentTimeMillis();
        if (recall(level, "left") <= 0) return;
        // It has been mending all the while.
        double had = recall(level, "left") / 1000.0, since = (now - recall(level, "at")) / 50.0;
        keepsFor = (int) Math.max(0, recall(level, "keeps") - since);
        setHealth((float) (getMaxHealth() * Math.clamp(had + Math.max(0, since - recall(level, "keeps")) / ticks("mends", 600) / 20, 0.01, 1)));
    }

    /** Left to itself it mends a twentieth every half minute, but if it has killed the last of them, not for an hour. That's counted when it's next here. */
    private void notes(ServerLevel level) {
        remember(level, "left", left() >= 1 ? 0 : Math.round(left() * 1000));
        remember(level, "at", System.currentTimeMillis());
        remember(level, "keeps", keepsFor);
    }

    private void track(ServerLevel level) {
        for (ServerPlayer p : level.players()) {
            UUID id = p.getUUID();
            boolean broken = p.isInWater() || p.isPassenger() || p.hasEffect(net.minecraft.world.effect.MobEffects.SLOW_FALLING);
            if (!p.onGround()) {
                // Water, a pearl and a feather's fall all begin it again from nothing.
                fell.put(id, broken ? 0.0 : p.fallDistance);
                landed.put(id, tickCount);
            } else if (tickCount - landed.getOrDefault(id, -99) > LATE || broken) fell.remove(id);
            if (!Blows.fair(p) || !on(p)) {
                burns.remove(id);
                stands.remove(id);
                still.remove(id);
                continue;
            }
            if (!awake()) continue;
            if (sees(p) > 0) burns.merge(id, 1, Integer::sum);
            else burns.remove(id);
            Vec3 at = was.put(id, p.position());
            boolean moved = at == null || at.subtract(p.position()).horizontalDistanceSqr() > 0.0025;
            still.put(id, moved ? 0 : still.getOrDefault(id, 0) + 1);
            Eye on = null;
            // A pillar puts no weight on it.
            for (Eye e : eyes) if (e.over(p.position()) && p.getY() < home.y + 1.3) on = e;
            stands.put(id, on == null ? 0 : stands.getOrDefault(id, 0) + 1);
        }
        out.replaceAll((id, t) -> t - 1);
        out.values().removeIf(t -> t <= 0);
        StringBuilder all = new StringBuilder(",");
        for (ServerPlayer p : level.players()) if (out.containsKey(p.getUUID())) all.append(p.getId()).append(',');
        entityData.set(OUT, all.length() == 1 ? "" : all.toString());
        if (!awake()) return;
        List<ServerPlayer> on = about(level);
        boolean lit = on.stream().anyMatch(p -> sees(p) > 0) || lights().findAny().isPresent();
        dark = lit ? 0 : dark + 1;
        seen = lit ? seen + 1 : 0;
        gone = on.isEmpty() ? gone + 1 : 0;
        if (!on.isEmpty()) {
            died = false;
            // Whoever's first on it has a while to see what they're standing on.
            if (!met) rest = Math.max(rest, ticks("first_rest", 200));
            met = true;
        }
        if (act() == Act.SINKS) return;
        if (gone >= 200 && gone % ticks("mends", 600) == 0 && !died) mend(pool() / 20);
        if (gone >= (met ? ticks("leaves", 1200) : ticks("waits", 3600))) {
            keepsFor = died ? ticks("dead_keep", 72000) : 0;
            sinks(level);
        }
    }

    /** Lamps that have been set down on it. */
    private java.util.stream.Stream<BlockPos> lights() {
        return placed.stream().filter(p -> level().getBlockState(p).getLightEmission(level(), p) > 6);
    }

    // ---- Its coming ----

    /** Who has been near the bottom in the crown, and since when. It comes to each of them once, until they go back up or take the crown off. */
    private static final Map<UUID, Long> LOW = new HashMap<>();

    /** Once a second for everybody on Da'at. */
    static void nears(ServerLevel level, ServerPlayer p) {
        double up = p.getY() - darktorch.abyss.Daat.DEEP_Y - 1;
        if (up < LEFT) tidies(level, p);
        if (up > LEFT || !darktorch.relic.Relics.isWorn(p, darktorch.relic.Relics.HOLLOW_CROWN.get())) {
            LOW.remove(p.getUUID());
            return;
        }
        long now = level.getGameTime();
        if (up > COMES || now - LOW.getOrDefault(p.getUUID(), -(long) AGAIN) < AGAIN || Lairs.Ledger.of(level).away(LAIR + p.getUUID()) || near(p, 260) != null) return;
        BlockPos at = place(level, p, up);
        if (at == null) return;
        LOW.put(p.getUUID(), now);
        Lairs.Ledger.of(level).gone(MARK + at.getX() + "," + at.getZ(), 1);
        Bowls.ALL.now(level, at);
        FaceOfTheDeep f = Fights.place(level, FightMobs.FACE_OF_THE_DEEP.get(), Vec3.atBottomCenterOf(at), 0);
        if (f == null) return;
        f.lair(LAIR + p.getUUID());
        f.rises(level, p);
    }

    /** They've gone from Da'at. */
    static void leaves(ServerPlayer p) {
        LOW.remove(p.getUUID());
    }

    private static final String LAIR = "face_of_the_deep/", MARK = "face_was_at/";

    /** Any that was there when the world was shut, or when the last of them went off, left its lids and its folds behind. */
    private static void tidies(ServerLevel level, ServerPlayer p) {
        Lairs.Ledger all = Lairs.Ledger.of(level);
        for (String key : all.keys(MARK)) {
            String[] xz = key.substring(MARK.length()).split(",");
            BlockPos at = new BlockPos(Integer.parseInt(xz[0]), darktorch.abyss.Daat.DEEP_Y + 1, Integer.parseInt(xz[1]));
            if (Math.hypot(at.getX() - p.getX(), at.getZ() - p.getZ()) > 240 || !loaded(level, at)) continue;
            if (ABOUT.stream().anyMatch(f -> !f.isRemoved() && f.level() == level && f.blockPosition().closerThan(at, 3))) continue;
            smooths(level, at);
            all.forgets(key);
        }
    }

    private static boolean loaded(ServerLevel level, BlockPos at) {
        return level.hasChunksAt(at.getX() - (int) WIDE - 1, at.getZ() - (int) HIGH - 1, at.getX() + (int) WIDE + 1, at.getZ() + (int) HIGH + 1);
    }

    /**
     * Where it comes up: as far off as lets all of it be seen, clear of the trunks and of whatever hangs low, with nothing between it and them. Of those,
     * the nearest there is to straight north of them, since that's how it'll lie.
     */
    private static @Nullable BlockPos place(ServerLevel level, ServerPlayer p, double up) {
        var map = darktorch.abyss.AbyssLight.map(level);
        Vec3 eye = p.getEyePosition();
        BlockPos best = null;
        double least = Double.MAX_VALUE;
        for (int far : new int[] {96, 88, 104, 80, 72}) for (int k = 0; k < 24; k++) {
            double a = Math.PI * 2 * k / 24;
            BlockPos at = BlockPos.containing(p.getX() + Math.sin(a) * far, darktorch.abyss.Daat.DEEP_Y + 1, p.getZ() - Math.cos(a) * far);
            if (darktorch.abyss.Slabs.slabAt(at.getX(), at.getZ()) != darktorch.abyss.AbyssMap.DAAT) continue;
            Vec3 v = darktorch.abyss.Slabs.virtual(Vec3.atCenterOf(at));
            double worth = Math.min(k, 24 - k) + Math.abs(far - 96) / 12.0;
            if (worth >= least || !Faces.clear(map, v.x, v.z, 48)) continue;
            // An island may hang in front of some of it if there's no better.
            if (!Faces.clear(map, v.x, v.z, 86)) worth += 14;
            if (!loaded(level, at) || !level.isPositionEntityTicking(at)) continue;
            for (int y : new int[] {6, 34, 62}) if (level.clip(new ClipContext(eye, Vec3.atCenterOf(at).add(0, y, 0), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p)).getType() != HitResult.Type.MISS) worth += 30;
            if (worth >= least) continue;
            least = worth;
            best = at;
        }
        // Somebody who's still on the way down may see more of it from lower.
        return least < 30 || up < 6 ? best : null;
    }

    private void rises(ServerLevel level, @Nullable ServerPlayer to) {
        if (!settled) settles(level);
        if (act() != Act.SLEEPS) return;
        act(Act.RISES);
        if (to != null) struckSide = to.getX() < home.x ? -1 : 1;
        float yaw = to == null ? 0 : (float) Math.toDegrees(Math.atan2(home.x - to.getX(), to.getZ() - home.z));
        Prop.put(level, this, "rises", home, yaw, Prop.NOTHING, Prop.NOTHING);
    }

    // ---- Waking it ----

    /** How far somebody has fallen, or had a moment ago. */
    private double fall(ServerPlayer p) {
        return fell.getOrDefault(p.getUUID(), 0.0);
    }

    @Override
    protected void hitsGround(ServerLevel level, ServerPlayer by, BlockPos p) {
        if (!Blows.fair(by) || !settled || !awake() || tickCount - scraped.getOrDefault(by.getUUID(), -20) < 10) return;
        scraped.put(by.getUUID(), tickCount);
        // Skin. Hardly anything goes through it.
        takes(level, damageSources().playerAttack(by), (float) by.getAttributeValue(Attributes.ATTACK_DAMAGE), number("skin", 0.1));
    }

    @Override
    public void begins(ServerLevel level) {
        if (!settled) settles(level);
        if (awake()) return;
        act(Act.WAKES);
        form(left() <= number("second", 0.4) ? SECOND : 0);
        calls = 60;
        regards = wells = water = 0;
        known.clear();
        struckAt = null;
        met = false;
        for (Prop p : risen(level)) p.discard();
        for (Eye e : eyes) {
            lids(level, e, 1);
            e.lid(Lid.SHUT);
        }
        if (lips != null) lips.state(0x200);
        dark = blind = gone = 0;
        rest = 0;
        hurts.clear();
        mood(Mood.DROWSY);
        noise(struck().at, SoundEvents.DEEPSLATE_BREAK, 0.5f);
    }

    private List<Prop> risen(ServerLevel level) {
        return level.getEntitiesOfClass(Prop.class, getBoundingBox().inflate(3), p -> p.owner() == this && p.kind().equals("rises"));
    }

    private void watches() {
        act(Act.WATCHES);
        rest = ticks("rest", 40) + random.nextInt(20);
    }

    private void mood(Mood to) {
        if (to == mood() && !wanted.isEmpty()) return;
        entityData.set(MOOD, to.ordinal());
        wants(to);
    }

    // ---- Its skin ----

    private void wants(@Nullable Mood as) {
        wanted.clear();
        if (as == null) return;
        turned = struckSide;
        for (int x = (int) -WIDE; x <= WIDE; x++) for (int z = (int) -HIGH; z <= HIGH; z++) {
            int high = stands(x, z, as, struckSide);
            if (high != 0) wanted.put(new BlockPos(x, 0, z), high);
        }
    }

    /** All of it that isn't as it should be goes a block nearer to it. */
    private void relief(ServerLevel level) {
        if (tickCount % 4 != 0 || act() == Act.WAKES && since < 40) return;
        for (BlockPos c : wanted.keySet()) relief.putIfAbsent(c, 0);
        for (Iterator<Map.Entry<BlockPos, Integer>> all = relief.entrySet().iterator(); all.hasNext(); ) {
            var e = all.next();
            int now = e.getValue(), to = wanted.getOrDefault(e.getKey(), 0);
            if (now != to) {
                // Not over an eye that's open.
                if (lessers.stream().anyMatch(l -> l.near(e.getKey(), 1))) continue;
                step(level, e.getKey(), now, to > now);
                e.setValue(now + Integer.signum(to - now));
            } else if (to == 0) all.remove();
        }
    }

    /** One place in it up or down by a block. Whoever's on it goes up with it. */
    private void step(ServerLevel level, BlockPos c, int now, boolean up) {
        if (up && now < 0) {
            put(level, cell(c.getX(), -1, c.getZ()), AbyssBlocks.DEEP.get());
            put(level, cell(c.getX(), -2, c.getZ()), Blocks.AIR);
        } else if (up) {
            BlockPos p = cell(c.getX(), now, c.getZ());
            if (!level.getBlockState(p).isAir()) level.destroyBlock(p, true);
            placed.remove(p);
            put(level, p, FightMobs.DEEP_FOLD.get());
        } else if (now > 0) put(level, cell(c.getX(), now - 1, c.getZ()), Blocks.AIR);
        else {
            put(level, cell(c.getX(), -1, c.getZ()), Blocks.AIR);
            put(level, cell(c.getX(), -2, c.getZ()), AbyssBlocks.DEEP.get());
        }
        if (up) lifts(level, cell(c.getX(), now, c.getZ()));
    }

    /** Whoever a block has come up into is put on top of it. */
    private void lifts(ServerLevel level, BlockPos p) {
        for (Entity e : level.getEntitiesOfClass(Entity.class, new net.minecraft.world.phys.AABB(p), e -> !(e instanceof Prop) && e != this && !e.isPassenger())) if (e.getY() < p.getY() + 0.99) e.teleportTo(e.getX(), p.getY() + 1.02, e.getZ());
    }

    private void part(ServerLevel level, boolean open) {
        if (parted == open) return;
        parted = open;
        for (BlockPos c : MOUTH) {
            put(level, cell(c.getX(), -1, c.getZ()), open ? Blocks.AIR : FightMobs.DEEP_LID.get());
            if (!open) lifts(level, cell(c.getX(), -1, c.getZ()));
        }
        if (lips != null) lips.state((awake() ? 0x200 : 0) | (open ? 1 : 0));
        for (Prop p : tongue) p.discard();
        tongue.clear();
        if (open) for (int x = -4; x <= 4; x++) tongue.add(Prop.put(level, this, "tongue", home.add(x * 2.7, -1, MOUTH_Z), 0, 2.7, 0.3));
    }

    // ---- Its eyes ----

    /** The blocks of an eye: 0 is asleep and flat, 1 is shut and bulging, 2 is open, and 3 is open for good, a frozen dome. */
    private void lids(ServerLevel level, Eye e, int how) {
        Block lash = FightMobs.DEEP_LASH.get(), lid = FightMobs.DEEP_LID.get(), fold = FightMobs.DEEP_FOLD.get(), ball = FightMobs.DEEP_EYE.get();
        for (BlockPos c : EYE) {
            int x = e.side * EYES + c.getX(), z = EYE_Z + c.getZ();
            BlockPos top = cell(x, 0, z);
            boolean ditch = ditch(c);
            skin(level, top.above(), how == 3 && crown(c) ? ball : null);
            skin(level, top, ditch ? null : how == 1 ? fold : how == 3 ? ball : null);
            if (!ditch) {
                put(level, top.below(), how == 3 ? ball : how == 2 ? Blocks.AIR : lid);
                put(level, top.below(2), ball);
            } else {
                put(level, top.below(), how == 3 ? ball : how == 2 ? lash : lid);
                put(level, top.below(2), how == 2 ? lash : Blocks.AIR);
            }
        }
        if (e.soft != null) e.soft.discard();
        if (e.pupil != null) e.pupil.discard();
        e.soft = e.pupil = null;
        if (how == 2) {
            e.soft = Prop.put(level, this, "soft", e.at.add(0, -1, 0), 0, 11, 0.3);
            e.pupil = Prop.put(level, this, "pupil", e.at.add(0, -0.98, 0), 0, Prop.NOTHING, Prop.NOTHING).state(1);
            return;
        }
        for (int y = -1; y <= (how == 3 ? 1 : 0); y++) for (BlockPos c : EYE) {
            BlockPos p = cell(e.side * EYES + c.getX(), y, EYE_Z + c.getZ());
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) lifts(level, p);
        }
        if (how == 3) e.pupil = Prop.put(level, this, "pupil", e.at.add(0, 2.02, 0), 0, Prop.NOTHING, Prop.NOTHING).state(2);
    }

    /** Something of its own over its skin, or nothing. What was built there goes. */
    private void skin(ServerLevel level, BlockPos p, @Nullable Block what) {
        BlockState now = level.getBlockState(p);
        boolean own = now.is(FightMobs.DEEP_FOLD.get()) || now.is(FightMobs.DEEP_EYE.get());
        if (what == null) {
            if (own) put(level, p, Blocks.AIR);
            return;
        }
        if (!now.isAir() && !own) level.destroyBlock(p, true);
        placed.remove(p);
        put(level, p, what);
    }

    private void opens(Eye e) {
        e.lid(Lid.SEAM);
        noise(e.at, SoundEvents.HONEY_BLOCK_SLIDE, 0.5f);
    }

    private double hurts(ServerPlayer p, String how, double most) {
        return number(how, most) * first(p, how);
    }

    /** A few plain words to somebody, once a fight. AL hasn't ruled on them, so one number leaves them out. */
    private void says(ServerPlayer p, String what) {
        if (number("words", 1) > 0 && known.putIfAbsent("say " + what + p.getUUID(), 1) == null)
            p.sendSystemMessage(Component.translatable("message.darktorch.face." + what).withStyle(ChatFormatting.GRAY));
    }

    private double first(ServerPlayer p, String how) {
        says(p, switch (how) {
            case "puff", "gale" -> "breath";
            case "twitch" -> "skin";
            default -> "lids";
        });
        return switch (known.merge(how + p.getUUID(), 1, Integer::sum)) {
            case 1 -> number("first", 0.35);
            case 2 -> number("second_time", 0.7);
            default -> 1;
        };
    }

    /** Whoever's down in an eye. */
    private List<ServerPlayer> bowl(ServerLevel level, Eye e) {
        List<ServerPlayer> in = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (p.isAlive() && !p.isSpectator() && e.over(p.position()) && p.getY() < home.y - 0.05 && p.getY() > home.y - 3.5) in.add(p);
        return in;
    }

    private void tick(ServerLevel level, Eye e) {
        e.t++;
        if (e.pupil != null) look(level, e);
        switch (e.lid) {
            case SHUT -> e.shut++;
            case SEAM -> {
                if (e.t < SEAM) break;
                lids(level, e, 2);
                e.open = 0;
                e.lid(Lid.OPENS);
                noise(e.at, SoundEvents.HONEY_BLOCK_BREAK, 0.6f);
            }
            case OPENS -> {
                if (e.t >= OPENING) e.lid(Lid.OPEN);
            }
            case OPEN -> open(level, e);
            case LASHES -> {
                if (e.t % 4 == 0) noise(e.at, SoundEvents.BONE_BLOCK_HIT, 1.5f);
                if (e.t >= LASH) e.lid(Lid.SHUTS);
            }
            case PATTERS -> {
                if (e.t >= PATTER) e.lid(Lid.FLUTTERS);
            }
            case FLUTTERS -> {
                // Three half-shuts.
                if (e.t % CLAP != CLAP - 4) break;
                again();
                for (ServerPlayer p : bowl(level, e)) if (Blows.fair(p)) hit(level, p, hurts(p, "flutter", 2), false);
                if (e.t >= CLAP * 3 - 4) e.lid(Lid.OPEN);
            }
            case SQUEEZES -> {
                if (e.t % 6 == 0) noise(e.at, SoundEvents.GRINDSTONE_USE, 0.5f);
                if (e.t >= CREEP) shuts(level, e);
            }
            case SHUTS -> {
                if (e.t >= SHUTTING) shuts(level, e);
            }
            case FROZEN -> {}
        }
    }

    /** It closes on whoever's in it, and they're thrown out on its cheek. */
    private void shuts(ServerLevel level, Eye e) {
        List<ServerPlayer> in = bowl(level, e);
        lids(level, e, awake() && act() != Act.SINKS ? 1 : 0);
        noise(e.at, SoundEvents.DEEPSLATE_BREAK, 0.5f);
        again();
        for (ServerPlayer p : in) {
            if (act() != Act.SINKS && act() != Act.CHANGES && Blows.fair(p)) hit(level, p, e.harm * first(p, e.harm > number("blink", 5) ? "squeeze" : "blink"), false);
            Blows.push(p, new Vec3(0, 0, 1), 0.9, 0.42);
        }
        e.shut = 0;
        e.met++;
        e.lid(Lid.SHUT);
        if (!second()) for (ServerPlayer p : about(level)) says(p, "lid");
    }

    private void open(ServerLevel level, Eye e) {
        if (e.open++ == 0) for (ServerPlayer p : about(level)) says(p, "eye");
        if (act() == Act.SINKS || act() == Act.CHANGES || second()) return;
        e.harm = number("blink", 5);
        int in = bowl(level, e).size();
        if (mood() == Mood.WINCING && e.side == struckSide && squeezed <= 0) {
            e.harm = number("squeeze", 6);
            squeezed = ticks("squeeze_rest", 400);
            e.lid(Lid.SQUEEZES);
        } else if (e.open >= ticks("open", 160) || blind >= 3 && mood() == Mood.PEERING) {
            blind = 0;
            e.lid(Lid.LASHES);
            // The longer somebody's down there, the less it can bear it, but not the first time.
        } else if (in > 0 && e.met > 0 && e.open > 60 && random.nextDouble() < e.open / 14000.0) e.lid(Lid.LASHES);
        else if (in > 0 && e.met > 0 && e.open == 50 && mood() == Mood.FROWNING) e.lid(Lid.PATTERS);
    }

    /** Its pupil slides after the brightest lamp over it, whoever's it is, and whether or not anybody's holding it. */
    private void look(ServerLevel level, Eye e) {
        boolean frozen = e.lid == Lid.FROZEN;
        double wide = frozen ? 2.6 : 3.8, high = frozen ? 0.5 : 0.9;
        Vec3 to = gazes > 0 ? gaze : frozen && watched(level) != null ? watched(level).position() : brightest(level, e.at);
        if (to == null) to = mood() == Mood.PEERING ? e.at.add(Math.sin(tickCount * 0.05) * wide, 0, 0) : e.at;
        Vec3 off = to.subtract(e.at).multiply(1, 0, 1), now = e.pupil.position();
        double r = Math.sqrt(Mth.square(off.x / wide) + Mth.square(off.z / high));
        if (r > 1) off = off.scale(1 / r);
        Vec3 left = new Vec3(e.at.x + off.x - now.x, 0, e.at.z + off.z - now.z);
        e.pupil.setPos(left.length() <= 0.1 ? now.add(left) : now.add(left.normalize().scale(0.1)));
    }

    private @Nullable Vec3 brightest(ServerLevel level, Vec3 from) {
        Vec3 best = null;
        double most = Double.NEGATIVE_INFINITY;
        for (ServerPlayer p : about(level)) {
            double bright = sees(p) - p.position().subtract(from).horizontalDistance() * 0.6;
            if (sees(p) == 0 || bright <= most) continue;
            most = bright;
            best = p.position();
        }
        for (BlockPos p : lights().toList()) {
            double bright = level.getBlockState(p).getLightEmission(level, p) - Vec3.atCenterOf(p).subtract(from).horizontalDistance() * 0.6;
            if (bright <= most) continue;
            most = bright;
            best = Vec3.atBottomCenterOf(p);
        }
        return best;
    }

    // ---- Hurting it ----

    @Override
    protected double counts(DamageSource source) {
        return share;
    }

    @Override
    protected float floor() {
        return 0.001f;
    }

    private boolean takes(ServerLevel level, DamageSource source, float damage, double counts) {
        if (!awake() || act() == Act.WAKES || act() == Act.SINKS || act() == Act.CHANGES) return false;
        float had = left();
        share = counts;
        // However it's struck, no one blow does more than this.
        boolean took = hurtServer(level, source, (float) Math.min(damage, number("health", 2900) / number("blows_least", 60) / counts));
        share = 0;
        if (had > left()) hurts.add(new double[] {tickCount, had - left()});
        if (left() <= 0.0015f) ends(level);
        else if (left() <= number("second", 0.4) && !second()) changes();
        if (left() < 0.85 && !second()) for (ServerPlayer p : about(level)) says(p, "clouds");
        if (left() < 0.2) for (ServerPlayer p : about(level)) says(p, "nearly");
        return took;
    }

    private double lost(int ticks) {
        double all = 0;
        for (double[] h : hurts) if (tickCount - h[0] <= ticks) all += h[1];
        return all;
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        ServerPlayer by = source.getEntity() instanceof ServerPlayer p && source.getDirectEntity() == p ? p : null;
        boolean fell = by != null && Math.max(fall(by), by.fallDistance) >= 2.9;
        if (what.kind().equals("tongue")) return takes(level, source, damage, fell ? number("more", 1.5) : 1);
        if (by != null) struckAt = by.position();
        for (Lesser l : lessers) if (l.soft == what) {
            // In its first second it hasn't seen it coming.
            if (!takes(level, source, damage, fell || l.t < AHEAD + 20 ? number("more", 1.5) : 1)) return false;
            level.sendParticles(ParticleTypes.WHITE_ASH, l.at.x, home.y - 0.4, l.at.z, 10, 1, 0.1, 1, 0);
            winces();
            return true;
        }
        Eye e = eyes.stream().filter(o -> o.soft == what).findFirst().orElse(null);
        if (e == null) return false;
        boolean pupil = by != null && pupil(by, e);
        if (!takes(level, source, damage, fell || pupil ? number("more", 1.5) : 1)) return false;
        struckSide = e.side;
        if (by != null && sees(by) == 0) blind++;
        level.sendParticles(ParticleTypes.WHITE_ASH, e.at.x, home.y - 0.4, e.at.z, 14, 2, 0.1, 1, 0);
        winces();
        // It jerks at a blow.
        if (pupil && e.pupil != null) e.pupil.setPos(e.pupil.position().add((random.nextDouble() - 0.5) * 1.6, 0, 0));
        return true;
    }

    /** Whether somebody's looking at its pupil. */
    private boolean pupil(ServerPlayer p, Eye e) {
        if (e.pupil == null) return false;
        Vec3 eye = p.getEyePosition(), way = p.getLookAngle();
        if (way.y > -0.05) return false;
        Vec3 at = eye.add(way.scale((e.pupil.getY() - eye.y) / way.y));
        return at.subtract(e.pupil.position()).horizontalDistance() < 1.6;
    }

    // ---- What it does ----

    private void awake(ServerLevel level) {
        moods();
        if (second()) calls(level);
        else lids(level);
        switch (act()) {
            case WATCHES -> {
                if (next != null) {
                    if (--lead > 0) break;
                    act(next);
                    next = null;
                } else if (rest <= 0) chooses(level);
            }
            case REGARDS -> regards(level);
            case FOUNTAINS -> {
                if (since == 1) form(SECOND | BEADING);
                if (since < BEADS) break;
                form(SECOND | WET);
                water = ticks("fountains", 200);
                wells = water + ticks("fountains_rest", 600);
                for (int k = 0; k < 6; k++) columns.add(Prop.put(level, this, "jet", home.add((k % 2 * 2 - 1) * (4 + random.nextInt(18)), 0, 2 + k * 5 + random.nextInt(4)), 0, Prop.NOTHING, Prop.NOTHING));
                watches();
            }
            case SPEAKS -> speaks(level);
            case GALE -> gale(level);
            case TWITCHES -> twitches(level);
            default -> {}
        }
    }

    private void moods() {
        Mood now = mood();
        boolean built = !placed.isEmpty() && lights().count() < placed.size();
        if (second()) {
            if (now == Mood.FOUNTAINS && (water > 0 || wells <= 0)) return;
            if (now == Mood.FROWNING && frowns > 0) return;
            if (wells <= 0 && lost(240) >= number("withdraws", 0.025)) mood(Mood.FOUNTAINS);
            else if (built || lost(300) >= number("frowns", 0.0334)) {
                frowns = 400;
                mood(Mood.FROWNING);
            } else mood(Mood.CALLING);
            return;
        }
        if (now == Mood.WINCING) {
            Lid l = struck().lid;
            if (l == Lid.SHUT || squeezed > 0 && l != Lid.SQUEEZES) mood(Mood.DROWSY);
            return;
        }
        if (lost(100) >= number("winces", 0.02) && squeezed <= 0 && struck().lid == Lid.OPEN) mood(Mood.WINCING);
        else if (now == Mood.FROWNING && frowns > 0) return;
        else if (built || lost(300) >= number("frowns", 0.0334)) {
            frowns = 400;
            mood(Mood.FROWNING);
        } else if (dark > 160 || now == Mood.PEERING && seen < 100) mood(Mood.PEERING);
        else mood(Mood.DROWSY);
    }

    /** One eye at a time: the one that's stood on the longest, once six seconds have gone by since either shut. */
    private void lids(ServerLevel level) {
        if (eyes.stream().anyMatch(e -> e.lid != Lid.SHUT || e.shut < ticks("again", 120))) return;
        Eye best = null;
        int most = 39;
        for (ServerPlayer p : about(level)) for (Eye e : eyes) if (e.over(p.position()) && stands.getOrDefault(p.getUUID(), 0) > most) {
            most = stands.get(p.getUUID());
            best = e;
        }
        // With nobody on either, it's whichever has been shut the longer.
        if (best == null && eyes.stream().allMatch(e -> e.shut >= ticks("unasked", 200))) best = eyes.stream().max(java.util.Comparator.comparingInt(e -> e.shut)).orElseThrow();
        if (best != null) opens(best);
    }

    private void chooses(ServerLevel level) {
        List<ServerPlayer> all = about(level);
        if (all.isEmpty()) return;
        if (mood() == Mood.FOUNTAINS && water <= 0) {
            act(Act.FOUNTAINS);
            return;
        }
        boolean frowns = mood() == Mood.FROWNING, waits = all.stream().anyMatch(p -> still.getOrDefault(p.getUUID(), 0) > 120);
        Map<Act, Double> may = new HashMap<>();
        if (!parted && mood() != Mood.FOUNTAINS) {
            if (!frowns) may.put(Act.SPEAKS, fed != null ? 3.0 : 1);
            if (frowns || second()) may.put(Act.GALE, 1.0);
        }
        if (second() && called == null && regards <= 0 && !frowns && all.stream().anyMatch(p -> sees(p) > 0)) may.put(Act.REGARDS, 3.0);
        may.put(Act.TWITCHES, (frowns ? 1.2 : 0.7) + (waits ? 2 : 0) + (placed.isEmpty() ? 0 : 1.5));
        if (last == before) may.remove(last);
        // The same skin doesn't itch twice running.
        if (last == Act.TWITCHES) may.remove(last);
        double sum = may.values().stream().mapToDouble(d -> d).sum(), at = random.nextDouble() * sum;
        for (Act a : Act.values()) {
            if (!may.containsKey(a) || (at -= may.get(a)) > 0) continue;
            before = last;
            last = a;
            if (second() && a != Act.REGARDS) foresees(level, a);
            else act(a);
            return;
        }
        before = last = Act.WATCHES;
        rest = 20;
    }

    // ---- Its mouth ----

    private Vec3 mouth() {
        return home.add(0, 2.2, MOUTH_Z);
    }

    /** A puff for each word of what somebody typed on it, or only one if nobody has. Its lips are soft for as long as it takes. */
    private void speaks(ServerLevel level) {
        if (since == 1) {
            String line = fed;
            fed = null;
            words = line == null ? 1 : Math.clamp(line.trim().split("\\s+").length, 1, 3);
            if (line != null && author != null && level.getPlayerByUUID(author) instanceof ServerPlayer p) p.sendSystemMessage(Component.literal(line).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            Vec3 to = brightest(level, mouth());
            List<ServerPlayer> all = about(level);
            aim = to != null ? to : all.isEmpty() ? home : all.get(random.nextInt(all.size())).position();
            if (lips != null) lips.state(0x202);
            noise(mouth(), SoundEvents.BREEZE_INHALE, 0.5f);
        }
        float yaw = Zone.yaw(aim.subtract(mouth()));
        Vec3 way = Vec3.directionFromRotation(0, yaw);
        if (since == 1) breathes(level, 1, yaw, aim.subtract(mouth()).horizontalDistance() + 4);
        if (since < BREATH) return;
        int n = since - BREATH;
        if (n == 0) {
            part(level, true);
            soft = 20 + 20 * words + PUFF * (words - 1);
        }
        if (n % PUFF == 0 && n / PUFF < words) {
            again();
            double far = aim.subtract(mouth()).horizontalDistance() + 4;
            breathes(level, 2, yaw, far);
            Zone zone = Zone.lane(new Vec3(mouth().x, home.y, mouth().z), yaw, far, 5).tall(1.6, 4);
            for (ServerPlayer p : about(level)) if (zone.holds(p) && !covered(level, p) && hit(level, p, hurts(p, "puff", 2), false)) Blows.push(p, way, 0.6, 0.3);
            noise(mouth(), SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 0.6f);
        }
        if (n < PUFF * words) return;
        breathless();
        watches();
    }

    /** Its breath, as it's seen: 1 is drawn in along a lane and 2 is a puff down it, 3 is drawn in from all round and 4 is the gale. */
    private void breathes(ServerLevel level, int what, float yaw, double far) {
        if (air == null || air.isRemoved()) air = Prop.put(level, this, "breath", home.add(0, 0, MOUTH_Z), yaw, Prop.NOTHING, Prop.NOTHING);
        // The odd bit only makes one puff begin after another.
        air.state(what | (air.state() & 8 ^ 8) | (int) Math.min(100, far) << 8);
    }

    private void breathless() {
        if (air != null) air.discard();
        air = null;
    }

    /** It draws everybody in a little, and then blows them away, and their lamps out, unless something's between. */
    private void gale(ServerLevel level) {
        if (since == 1) {
            if (lips != null) lips.state(0x204);
            pulled.clear();
            breathes(level, 3, 0, 36);
            for (ServerPlayer p : about(level)) says(p, "gale");
            noise(mouth(), SoundEvents.BREEZE_INHALE, 0.5f);
        }
        if (since < BREATH) return;
        if (since == BREATH) {
            part(level, true);
            soft = PULL + 40;
        }
        List<ServerPlayer> open = about(level).stream().filter(p -> p.getY() < home.y + 5 && !covered(level, p)).toList();
        if (since < BREATH + PULL) {
            for (ServerPlayer p : open) Blows.push(p, mouth().subtract(p.position()), 0.13, 0);
            return;
        }
        if (since == BREATH + PULL) breathes(level, 4, 0, 36);
        if (since < BREATH + PULL + 8) {
            for (ServerPlayer p : open) if (pulled.add(p.getUUID())) {
                again();
                hit(level, p, hurts(p, "gale", 2), false);
                Blows.push(p, p.position().subtract(mouth()), 1.15, 0.42);
                if (lamp(p) > 0) out.put(p.getUUID(), ticks("lamps_out", 160));
            }
            return;
        }
        if (since < BREATH + PULL + 14) return;
        breathless();
        watches();
    }

    /** Behind its nose, a raised brow, or down in one of its eyes. */
    private boolean covered(ServerLevel level, ServerPlayer p) {
        return level.clip(new ClipContext(mouth(), p.position().add(0, 1.2, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() != HitResult.Type.MISS;
    }

    // ---- Its skin again ----

    /** Which nine blocks of it will. */
    private boolean picks(ServerLevel level) {
        Vec3 at = null;
        List<ServerPlayer> all = about(level);
        for (ServerPlayer p : all) if (still.getOrDefault(p.getUUID(), 0) > 120) at = p.position();
        if (at == null && !placed.isEmpty()) at = Vec3.atBottomCenterOf(placed.iterator().next());
        if (at == null && !all.isEmpty()) at = all.get(random.nextInt(all.size())).position();
        BlockPos c = at == null ? null : cheek(level, at);
        if (c == null) return false;
        itch = at;
        patch = Vec3.atBottomCenterOf(cell(c.getX(), 0, c.getZ()));
        // A shut lid stands a block higher.
        if (level.getBlockState(BlockPos.containing(patch)).is(FightMobs.DEEP_FOLD.get())) patch = patch.add(0, 1, 0);
        return true;
    }

    /** Nine blocks of it come up in gooseflesh, and then jump. */
    private void twitches(ServerLevel level) {
        if (since == 1) {
            if (!picked && !picks(level)) {
                watches();
                return;
            }
            picked = false;
            goose = Prop.put(level, this, "goose", patch, 0, Prop.NOTHING, Prop.NOTHING);
        }
        if (since == HUM) {
            again();
            for (ServerPlayer p : about(level)) {
                if (Math.abs(p.getX() - patch.x) > 1.8 || Math.abs(p.getZ() - patch.z) > 1.8 || p.getY() > patch.y + 0.8 || p.getY() < patch.y - 0.5) continue;
                hit(level, p, hurts(p, "twitch", 3), false);
                Blows.push(p, Vec3.ZERO, 0, 0.78);
            }
            topples(level);
            noise(patch, SoundEvents.DEEPSLATE_BREAK, 0.6f);
        }
        if (since < HUM + 8) return;
        if (goose != null) goose.discard();
        goose = null;
        watches();
    }

    /** The middle of nine blocks of cheek or shut lid, as near as there is to somewhere. */
    private @Nullable BlockPos cheek(ServerLevel level, Vec3 near) {
        BlockPos from = at(near), best = null;
        for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 8; dz++) {
            BlockPos c = from.offset(dx, 0, dz);
            if (best != null && best.distSqr(from) <= c.distSqr(from)) continue;
            int lids = 0, skin = 0;
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                BlockState under = level.getBlockState(cell(c.getX() + x, -1, c.getZ() + z)), on = level.getBlockState(cell(c.getX() + x, 0, c.getZ() + z));
                if (on.is(FightMobs.DEEP_FOLD.get()) && under.is(FightMobs.DEEP_LID.get())) lids++;
                else if (under.is(AbyssBlocks.DEEP.get()) && !on.is(FightMobs.DEEP_FOLD.get()) && over(Vec3.atCenterOf(cell(c.getX() + x, 0, c.getZ() + z)))) skin++;
            }
            if (lids == 9 || skin == 9) best = c;
        }
        return best;
    }

    /** Whatever has been built up from the patch, or from what it itched at, goes, all the way up. */
    private void topples(ServerLevel level) {
        java.util.ArrayDeque<BlockPos> next = new java.util.ArrayDeque<>();
        for (Vec3 c : List.of(patch, itch)) for (BlockPos p : placed) if (Math.abs(p.getX() + 0.5 - c.x) < 1.6 && Math.abs(p.getZ() + 0.5 - c.z) < 1.6 && p.getY() < patch.y + 1.5) next.add(p);
        while (!next.isEmpty()) {
            BlockPos p = next.poll();
            if (!placed.remove(p)) continue;
            level.destroyBlock(p, true);
            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) next.add(p.relative(d));
        }
    }

    // ---- Its second form ----

    /** Its lids shut, water breaks up through it under everybody, and from the top of it they see its eyes open and freeze. */
    private void changes() {
        ServerLevel level = (ServerLevel) level();
        lets();
        soft = 0;
        part(level, false);
        if (lips != null) lips.state(0x200);
        form(SECOND);
        act(Act.CHANGES);
        for (Eye e : eyes) if (e.gapes()) e.lid(Lid.SHUTS);
        else e.lid(Lid.SHUT);
    }

    private void changes(ServerLevel level) {
        if (since == RISES && number("lift", 1) > 0) for (ServerPlayer p : about(level)) {
            p.stopRiding();
            columns.add(Prop.put(level, this, "column", new Vec3(p.getX(), home.y, p.getZ()), 0, Prop.NOTHING, Prop.NOTHING));
        }
        for (Prop c : columns) {
            double high = column(since - RISES), next = column(since - RISES + 1);
            for (Entity e : level.getEntitiesOfClass(Entity.class, new net.minecraft.world.phys.AABB(c.position(), c.position()).inflate(3.4, 0, 3.4).expandTowards(0, high + 1.5, 0), e -> !(e instanceof Prop) && !(e instanceof Fight<?>) && !e.isPassenger())) {
                e.resetFallDistance();
                if (next < 0.4 && high < 0.4) continue;
                Vec3 in = c.position().subtract(e.position()).multiply(0.06, 0, 0.06);
                double to = home.y + high - e.getY();
                // It throws nobody up twice: whoever falls out of it and comes back into it only sinks through it.
                if (to > 4 && since > RISES + 45) {
                    if (e.getKnownMovement().y < -0.5) {
                        e.setDeltaMovement(e.getDeltaMovement().multiply(1, 0, 1).add(0, -0.5, 0));
                        e.syncVelocity = true;
                    }
                    continue;
                }
                // It goes as the water goes, and makes up only some of what it's out by: a player's own game is a few ticks behind, and would swing about the top of it.
                e.setDeltaMovement(e.getDeltaMovement().x * 0.7 + in.x, Mth.clamp(next - high + 0.2 * to + 0.08, -1.2, 1.4), e.getDeltaMovement().z * 0.7 + in.z);
                e.syncVelocity = true;
            }
        }
        if (since == STARES - 15) mood(Mood.CALLING);
        if (since == STARES) stares(level);
        if (since == FREEZES) freezes(level);
        if (since < CHANGE) return;
        for (Prop c : columns) c.discard();
        columns.clear();
        calls = 60;
        watches();
    }

    private void stares(ServerLevel level) {
        mood(Mood.CALLING);
        for (Eye e : eyes) {
            lids(level, e, 2);
            e.lid(Lid.OPENS);
        }
    }

    private void freezes(ServerLevel level) {
        for (Eye e : eyes) {
            lids(level, e, 3);
            e.lid(Lid.FROZEN);
        }
        for (ServerPlayer p : about(level)) says(p, "frozen");
        noise(home, SoundEvents.GLASS_PLACE, 0.5f);
    }

    /** All that it was about to do, or was in the middle of, comes to nothing. */
    private void lets() {
        ServerLevel level = (ServerLevel) level();
        for (Prop p : new Prop[] {goose, mouthAhead, gooseAhead}) if (p != null) p.discard();
        goose = mouthAhead = gooseAhead = null;
        breathless();
        for (Prop c : columns) c.discard();
        columns.clear();
        for (Lesser l : lessers) fills(level, l);
        lessers.clear();
        next = null;
        picked = false;
        gazes = water = 0;
        calledFor = 0;
        called = null;
        entityData.set(CALLED, -1);
        entityData.set(RING, 0);
    }

    /** Whoever it has called, or is making up its mind about. */
    private @Nullable ServerPlayer watched(ServerLevel level) {
        return called != null && level.getPlayerByUUID(called) instanceof ServerPlayer p && p.isAlive() && on(p) ? p : null;
    }

    /** It looks at the lamp that has been lit the longest. If that's still there at the end of it, it has called it. */
    private void regards(ServerLevel level) {
        if (since == 1) {
            called = about(level).stream().filter(p -> sees(p) > 0).max(java.util.Comparator.comparingInt(p -> burns.getOrDefault(p.getUUID(), 0))).map(Entity::getUUID).orElse(null);
            regards = ticks("regards_again", 200);
        }
        ServerPlayer p = watched(level);
        if (p == null || sees(p) == 0) {
            called = null;
            entityData.set(CALLED, -1);
            entityData.set(RING, 0);
            watches();
            return;
        }
        entityData.set(CALLED, p.getId());
        entityData.set(RING, Math.min(since, REGARD));
        if (since < REGARD) return;
        calledFor = ticks("called", 400);
        says(p, "called");
        watches();
    }

    /** What it'll do next is in the mirror of whoever it has called three seconds before it's done. Each of them has two of warning of its own. */
    private void foresees(ServerLevel level, Act what) {
        next = what;
        lead = AHEAD - HUM;
        if (what == Act.TWITCHES) {
            picked = picks(level);
            if (!picked) {
                next = null;
                rest = 20;
                return;
            }
            gooseAhead = Prop.put(level, this, "ahead_goose", patch, 0, Prop.NOTHING, Prop.NOTHING);
        } else mouthAhead = Prop.put(level, this, "ahead_mouth", home, 0, Prop.NOTHING, Prop.NOTHING).state(what == Act.GALE ? 2 : 1);
        mouthFor = AHEAD;
    }

    /** How high its skin is somewhere. */
    private double skinAt(Vec3 p) {
        BlockPos c = BlockPos.containing(p.x, home.y + 0.5, p.z);
        int up = 0;
        while (up < TALLEST && !level().getBlockState(c.above(up)).getCollisionShape(level(), c.above(up)).isEmpty()) up++;
        return home.y + up;
    }

    private void calls(ServerLevel level) {
        if (regards > 0) regards--;
        if (wells > 0) wells--;
        if (gazes > 0) gazes--;
        if (water > 0 && --water == 0) {
            form(SECOND);
            for (Prop c : columns) c.discard();
            columns.clear();
        }
        if (calledFor > 0) {
            calledFor--;
            if (calledFor == 0 || watched(level) == null) {
                calledFor = 0;
                called = null;
                entityData.set(CALLED, -1);
                entityData.set(RING, 0);
            }
        }
        ServerPlayer p = calledFor > 0 ? watched(level) : null;
        if (mouthAhead != null && p != null) {
            Vec3 way = home.add(0, 0, MOUTH_Z).subtract(p.position()).multiply(1, 0, 1), at = p.position().add(way.normalize().scale(Math.min(2.6, way.length())));
            mouthAhead.setPos(at.x, skinAt(at), at.z);
            mouthAhead.setYRot(Zone.yaw(way));
        }
        if (mouthFor > 0 && --mouthFor == 0) {
            if (mouthAhead != null) mouthAhead.discard();
            if (gooseAhead != null) gooseAhead.discard();
            mouthAhead = gooseAhead = null;
        }
        if (--calls > 0) return;
        List<ServerPlayer> all = about(level);
        if (all.isEmpty()) return;
        calls = ticks("calls", 180);
        Vec3 at = p != null ? p.position() : struckAt != null ? struckAt : all.get(random.nextInt(all.size())).position();
        // Every so often there's another, in the same place on the other side of its nose.
        answered = !answered && random.nextDouble() < number("answers", 0.4);
        opens(level, at);
        if (answered) opens(level, new Vec3(2 * home.x - at.x, at.y, at.z));
    }

    /** One of its lesser eyes will open as near to there as there's room for it. */
    private void opens(ServerLevel level, Vec3 near) {
        BlockPos from = at(near), best = null;
        for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 8; dz++) {
            BlockPos c = from.offset(dx, 0, dz);
            if (best != null && best.distSqr(from) <= c.distSqr(from) || lessers.stream().anyMatch(l -> l.near(c, 4))) continue;
            boolean room = true;
            for (int x = -3; x <= 3 && room; x++) for (int z = -3; z <= 3 && room; z++) {
                BlockPos p = cell(c.getX() + x, 0, c.getZ() + z);
                room = over(Vec3.atCenterOf(p)) && level.getBlockState(p.below()).is(AbyssBlocks.DEEP.get()) && !level.getBlockState(p).is(FightMobs.DEEP_FOLD.get()) && !level.getBlockState(p).is(FightMobs.DEEP_EYE.get());
            }
            if (room) best = c;
        }
        if (best == null) return;
        Lesser l = new Lesser(level, best);
        lessers.add(l);
        gaze = l.at;
        gazes = AHEAD;
    }

    private void lessers(ServerLevel level) {
        for (Lesser l : List.copyOf(lessers)) {
            int stays = ticks("lesser_open", 80), t = ++l.t;
            if (t == OPENING) l.ahead.state(Lid.OPEN.ordinal() | 0x200);
            if (t == stays - 24) l.ahead.state(Lid.LASHES.ordinal() | 0x200);
            if (t == stays) l.ahead.state(Lid.SHUTS.ordinal() | 0x200);
            if (t == stays + SHUTTING) l.ahead.discard();
            if (t == AHEAD - SEAM) l.show = Prop.put(level, this, "lesser", l.at, 0, Prop.NOTHING, Prop.NOTHING).state(Lid.SEAM.ordinal() | 0x200);
            if (t < AHEAD || l.show == null) continue;
            if (t == AHEAD) {
                for (BlockPos c : l.cells) {
                    BlockPos top = cell(c.getX(), 0, c.getZ());
                    if (placed.remove(top)) level.destroyBlock(top, true);
                    put(level, top.below(), Blocks.AIR);
                    put(level, top.below(2), FightMobs.DEEP_EYE.get());
                }
                l.soft = Prop.put(level, this, "soft", l.at.add(0, -1, 0), 0, 4.4, 0.3);
                l.show.state(Lid.OPENS.ordinal() | 0x200);
                noise(l.at, SoundEvents.HONEY_BLOCK_BREAK, 0.8f);
            }
            if (t == AHEAD + OPENING) l.show.state(Lid.OPEN.ordinal() | 0x200);
            if (t == AHEAD + stays - 24) l.show.state(Lid.LASHES.ordinal() | 0x200);
            if (t == AHEAD + stays) l.show.state(Lid.SHUTS.ordinal() | 0x200);
            if (t < AHEAD + stays + SHUTTING) continue;
            List<ServerPlayer> in = new ArrayList<>();
            for (ServerPlayer p : level.players()) if (p.isAlive() && !p.isSpectator() && l.cells.contains(at(p.position())) && p.getY() < home.y - 0.05 && p.getY() > home.y - 2.5) in.add(p);
            fills(level, l);
            lessers.remove(l);
            again();
            for (ServerPlayer p : in) {
                if (Blows.fair(p)) hit(level, p, hurts(p, "lesser", 5), false);
                Blows.push(p, p.position().subtract(l.at), 0.5, 0.42);
            }
        }
        if (water > 0) for (ServerPlayer p : about(level)) if (p.getZ() > home.z + WET_Z && p.getY() < home.y + 0.9 && tickCount % 10 == 0) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 15, 2, true, false, false));
    }

    private void fills(ServerLevel level, Lesser l) {
        l.ahead.discard();
        if (l.show != null) l.show.discard();
        if (l.soft == null) return;
        l.soft.discard();
        for (BlockPos c : l.cells) {
            BlockPos under = cell(c.getX(), -1, c.getZ());
            put(level, under, AbyssBlocks.DEEP.get());
            put(level, under.below(), Blocks.AIR);
            lifts(level, under);
        }
    }

    // ---- Over ----

    /** Its place goes back to how it is asleep, a little at a time. */
    private void sinks(ServerLevel level) {
        for (ServerPlayer p : fighters(level)) leave(p);
        act(Act.SINKS);
        soft = 0;
        part(level, false);
        fed = null;
        out.clear();
        lets();
        wants(null);
        for (Eye e : eyes) if (e.lid != Lid.SHUT && e.lid != Lid.SEAM) e.lid(Lid.SHUTS);
        else {
            lids(level, e, 0);
            e.lid(Lid.SHUT);
        }
    }

    /** Whoever began it is gone; it goes by who's on it. */
    @Override
    protected void alone(ServerLevel level) {}

    /** Beaten, it goes back down into the Deep. It comes to nobody who was there for a week. */
    private void ends(ServerLevel level) {
        List<ServerPlayer> all = fighters(level);
        out.clear();
        for (BlockPos p : List.copyOf(placed)) level.destroyBlock(p, true);
        placed.clear();
        keepsFor = 0;
        setHealth(getMaxHealth());
        away(level, number("days_away", 7));
        for (ServerPlayer p : all) {
            says(p, "over");
            Lairs.beaten(level, LAIR + p.getUUID(), number("days_away", 7));
            Faces.know(p);
            Vec3 at = p.position();
            net.minecraft.world.entity.ExperienceOrb.award(level, at, ticks("experience", 1200) / all.size());
            level.addFreshEntity(new ItemEntity(level, at.x, at.y + 0.4, at.z, new ItemStack(AbyssBlocks.OBOL.get(), ticks("obols", 6))));
            leave(p);
        }
        sinks(level);
    }

    @Override
    public void remove(RemovalReason reason) {
        // Its place is left with nothing of it there. If it's only that nobody's near, that's done when somebody is again.
        if (reason.shouldDestroy() && level() instanceof ServerLevel level && home != null) {
            smooths(level, BlockPos.containing(home));
            Lairs.Ledger.of(level).forgets(MARK + Mth.floor(home.x) + "," + Mth.floor(home.z));
        }
        else if (level() instanceof ServerLevel level && settled && awake()) notes(level);
        super.remove(reason);
    }

    // ---- On a screen ----

    private Prop @Nullable [] shown;

    /** How long the seam of an eye has been showing, or less than nothing if it isn't. */
    public float seam(int which, float partial) {
        if (shown == null || tickCount % 20 == 0) {
            shown = new Prop[2];
            for (Prop p : level().getEntitiesOfClass(Prop.class, getBoundingBox().inflate(EYES + 4), p -> p.kind().equals("eye"))) shown[p.getX() < getX() ? 0 : 1] = p;
        }
        Prop p = shown[which];
        return p == null || p.isRemoved() || (p.state() & 0xFF) != Lid.SEAM.ordinal() ? -1 : p.tickCount - p.since + partial;
    }

    // ---- For the tests and the film ----

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        if (!settled) settles(level);
        if (what.equals("ENDS")) ends(level);
        else if (what.equals("SINKS")) sinks(level);
        else if (what.equals("WAKES")) begins(level);
        else if (what.equals("RISES")) rises(level, level.players().stream().min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null));
        else if (what.equals("RESTS")) {
            watches();
            rest = 4000;
        } else if (what.equals("CHANGES")) changes();
        else if (what.equals("SECOND")) {
            // As it is once it has changed, with nothing about to happen.
            form(SECOND);
            freezes(level);
            mood(Mood.CALLING);
            watches();
            rest = calls = 4000;
        } else if (what.startsWith("CALLS")) {
            answered = !what.equals("CALLS_TWICE");
            Vec3 at = about(level).stream().findFirst().map(Entity::position).orElse(home.add(10, 0, 24));
            opens(level, at);
            if (!answered) opens(level, new Vec3(2 * home.x - at.x, at.y, at.z));
        } else if (what.startsWith("AHEAD_")) foresees(level, Act.valueOf(what.substring(6)));
        else if (what.startsWith("MOOD")) {
            frowns = 400;
            entityData.set(MOOD, Mood.valueOf(what.substring(5)).ordinal());
            wants(mood());
        } else {
            for (Lid l : Lid.values()) if (l.name().equals(what)) {
                Eye e = l == Lid.SEAM ? eyes.stream().max(java.util.Comparator.comparingInt(o -> o.shut)).orElseThrow() : eyes.stream().filter(o -> o.lid == Lid.OPEN).findFirst().orElse(struck());
                e.lid(l);
                return;
            }
            super.does(what);
        }
    }

    /** How the lids of an eye are: 0 is its right, on the west side. */
    public Lid lid(int which) {
        return which < eyes.size() ? eyes.get(which).lid : Lid.SHUT;
    }

    public @Nullable Prop soft(int which) {
        return which < eyes.size() ? eyes.get(which).soft : null;
    }

    public @Nullable Prop pupilOf(int which) {
        return which < eyes.size() ? eyes.get(which).pupil : null;
    }

    public List<Prop> tongue() {
        return List.copyOf(tongue);
    }

    /** The lesser eyes that are open. */
    public List<Prop> lesser() {
        return lessers.stream().filter(l -> l.soft != null).map(l -> l.soft).toList();
    }

    public Vec3 patch() {
        return patch;
    }

    public int built() {
        return placed.size();
    }
}
