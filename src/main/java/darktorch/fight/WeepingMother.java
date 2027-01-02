package darktorch.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.HeavyWater;
import darktorch.abyss.Tiferet;
import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Weeping Mother (binah-fights.md section 1). She's a statue, and never moves, and is nobody's enemy. Lift one of the stone children off
 * the steps round her, and archers nobody can see begin to shoot at all of them. The fight is to carry them up into her lap.
 */
public class WeepingMother extends Fight<WeepingMother.Act> {
    public enum Act { WEEPS, SONS, SILENCE, DAUGHTERS, HUSH, YOUNGEST, VEILS, SWEET }

    private static final int SONS = 7, DAUGHTERS = 6, YOUNGEST = 13, RIM = 26;
    private static final long DAY = 24 * 60 * 60 * 1000L;
    private static final AttributeModifier LADEN = new AttributeModifier(DarkTorchMod.id("carries_a_child"), -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    /** One of her children: standing where it was caught, or on somebody's shoulder, or in her lap. */
    private final class Child {
        final int index;
        Vec3 step, at;
        @Nullable Prop body;
        @Nullable UUID by, seated;
        int cracks, carried, near, setAt = -1000, hollow = -1;
        double nearest;
        boolean broken, mended;

        Child(int index, Vec3 step) {
            this.index = index;
            this.step = at = step;
        }

        boolean son() {
            return index < SONS;
        }

        boolean open() {
            return !broken && hollow < 0;
        }

        /** Which of them it is, and what has happened to it, for its picture. */
        void show() {
            if (body != null) body.state(index | (cracks > 0 ? 16 : 0) | (by != null ? 32 : 0) | (mended ? 64 : 0));
        }
    }

    private enum Bow { PLUMB, HEAVY, SLANT, SCATTER, FLIGHT, PATH }

    /** An arrow on its way: a thread first, and then a shaft down it. */
    private static final class Shot {
        final Bow bow;
        final @Nullable Child child;
        final Vec3 down;
        Vec3 at;
        final int fixes, lands;
        int age;
        final Prop thread;

        Shot(Bow bow, @Nullable Child child, Vec3 at, Vec3 down, int fixes, int lands, Prop thread) {
            this.bow = bow;
            this.child = child;
            this.at = at;
            this.down = down;
            this.fixes = fixes;
            this.lands = lands;
            this.thread = thread;
        }
    }

    private final List<Child> children = new ArrayList<>();
    private final List<Shot> shots = new ArrayList<>();
    private final Map<BlockPos, Integer> placed = new HashMap<>();
    private final Set<UUID> lifted = new HashSet<>();
    private final List<int[]> bitter = new ArrayList<>();
    private final Map<UUID, Integer> healing = new HashMap<>();
    private int water, rises, hushed, next, golds, silvers, step;
    private boolean broke, given, sweet;
    private Map<BlockPos, BlockState> shape = COVERED;
    private @Nullable Child lastAt;
    private Vec3 drop = Vec3.ZERO;
    /** Her Tear, for as long as nobody has it: too large to lift, and less so for each child that's home (AL, 30 December). */
    private @Nullable Prop tear;
    /** How many children have to be home before it can be lifted, and how long it takes to come up into her lap once they are. */
    private static final int ENOUGH = 7, COMES_UP = 40;

    public WeepingMother(EntityType<? extends WeepingMother> type, Level level) {
        super(type, level, "weeping_mother", Act.class, BossEvent.BossBarColor.WHITE);
        setNoGravity(true);
        noPhysics = true;
    }

    @Override
    protected String song() {
        return "niobe";
    }

    @Override
    protected int music() {
        return switch (act()) {
            case SONS -> 1;
            case DAUGHTERS -> 2;
            case YOUNGEST -> 3;
            default -> MusicDirector.SILENT;
        };
    }

    @Override
    protected int colour() {
        return 0xBFD2E8;
    }

    // ---- Her place: her feet are eight below the rim, and the middle of the rim is home ----

    private static final Arena BOWL = bowl();
    private static final Map<BlockPos, BlockState> COVERED = hands(0);

    private static int stands(double r) {
        // How far below the rim somebody on this ring stands.
        return r > RIM ? 0 : Math.min(7, (int) Math.floor((RIM - r) / 3) + 1);
    }

    private static Arena bowl() {
        Arena a = new Arena();
        for (int x = -RIM - 4; x <= RIM + 4; x++) for (int z = -RIM - 4; z <= RIM + 4; z++) {
            double r = Math.hypot(x, z);
            if (r > RIM + 3.5) continue;
            int down = stands(r);
            for (int y = -11; y < -down; y++) {
                boolean top = y == -down - 1, lip = top && (stands(r + 1) != down);
                a.set(x, y, z, r > RIM ? Blocks.POLISHED_BLACKSTONE_BRICKS : lip ? Blocks.POLISHED_BLACKSTONE : top ? Math.floorMod(x * 13 + z * 7, 6) == 0 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES : Blocks.BLACKSTONE);
            }
            for (int y = -down; y <= 16; y++) a.set(x, y, z, y == -7 ? HeavyWater.BLOCK.get().defaultBlockState() : Blocks.AIR.defaultBlockState());
        }
        statue(a);
        hands(0).forEach((p, s) -> a.set(p.getX(), p.getY(), p.getZ(), s));
        return a;
    }

    private static Block pale(int x, int y, int z) {
        int k = Math.floorMod(x * 31 + y * 17 + z * 7, 9);
        return k == 0 ? Blocks.DIORITE : k < 3 ? Blocks.SMOOTH_QUARTZ : Blocks.CALCITE;
    }

    private static void blob(Arena a, double cx, double cy, double cz, double rx, double ry, double rz) {
        for (int x = (int) Math.floor(cx - rx); x <= Math.ceil(cx + rx); x++) for (int y = (int) Math.floor(cy - ry); y <= Math.ceil(cy + ry); y++) for (int z = (int) Math.floor(cz - rz); z <= Math.ceil(cz + rz); z++)
            if (Math.pow((x - cx) / rx, 2) + Math.pow((y - cy) / ry, 2) + Math.pow((z - cz) / rz, 2) <= 1) a.set(x, y, z, pale(x, y, z));
    }

    /** She kneels facing south, with her lap at the height of the rim and her robe coming down from it as a stair. */
    private static void statue(Arena a) {
        for (int y = -8; y <= 0; y++) {
            double t = (y + 8) / 8.0, rx = 6.4 - 0.9 * t, back = 5 - 0.6 * t;
            for (int x = -7; x <= 7; x++) for (int z = -6; z <= 6; z++) {
                double rz = z < 0 ? back : 6.4;
                // Folds in it.
                double fold = Math.abs(Math.sin(x * 1.1 + z * 0.8)) * 0.5;
                if (Math.hypot(x / (rx - fold), z / (rz - fold * 0.5)) <= 1.02) a.set(x, y, z, pale(x, y, z));
            }
        }
        for (int x = -5; x <= 5; x++) for (int z = 1; z <= 5; z++) if (Math.hypot(x / 6.0, z / 6.2) <= 1) a.set(x, 0, z, Blocks.SMOOTH_QUARTZ);
        for (int k = 0; k <= 8; k++) for (int x = -2; x <= 2; x++) {
            // Each fold is a step down.
            int z = 6 + k;
            for (int y = -9; y <= -k; y++) if (y >= -stands(Math.hypot(x, z)) - 1) a.set(x, y, z, Math.abs(x) == 2 && y == -k ? Blocks.CALCITE.defaultBlockState() : pale(x, y, z).defaultBlockState());
        }
        for (int y = 1; y <= 11; y++) {
            double t = y / 11.0, rx = 4 - 1.1 * t + (y > 8 ? (y - 8) * 0.5 : 0), cz = -2.4 + 1.6 * t;
            for (int x = -5; x <= 5; x++) for (int z = -6; z <= 3; z++) if (Math.hypot(x / rx, (z - cz) / 2.3) <= 1) a.set(x, y, z, pale(x, y, z));
        }
        blob(a, 0, 13.6, 0.4, 2.6, 3, 2.6);
        face(a);
        // Her veil, over her head and down her back.
        for (int y = 3; y <= 17; y++) for (int x = -4; x <= 4; x++) for (int z = -6; z <= 1; z++) {
            double wide = y > 12 ? 3.5 * Math.sqrt(Math.max(0, 1 - Math.pow((y - 13) / 4.4, 2))) : 3.7, cz = y > 12 ? -0.2 : -2.6 + 1.4 * y / 12;
            double d = Math.hypot(x / wide, (z - cz) / (wide * 0.95));
            if (d <= 1 && d > 0.72 && z < cz + 1.6) a.set(x, y, z, Blocks.SMOOTH_QUARTZ);
        }
    }

    /** What her hands are over: a long face with its eyes shut, and the stone worn dark where the tears have run. */
    private static void face(Arena a) {
        for (int x = -2; x <= 2; x++) for (int y = 11; y <= 15; y++) {
            if (Math.abs(x) == 2 && (y == 11 || y == 15)) continue;
            a.set(x, y, 1, Blocks.CALCITE);
            a.set(x, y, 2, Math.abs(x) == 1 && y < 14 ? Blocks.DIORITE : x == 0 && y > 12 ? Blocks.SMOOTH_QUARTZ : Blocks.CALCITE);
        }
        // Lowered lids, each with its own shadow over it.
        for (int x = -1; x <= 1; x += 2) a.set(x, 14, 2, Blocks.SMOOTH_QUARTZ_SLAB);
        a.set(0, 13, 3, Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, net.minecraft.core.Direction.NORTH));
        a.set(0, 11, 2, Blocks.SMOOTH_QUARTZ_SLAB);
    }

    /** Her arms. down: 0 with her hands over her face, 1 with them held out over her lap. They come down round the front of her, not through her. */
    private static Map<BlockPos, BlockState> hands(double down) {
        Map<BlockPos, BlockState> out = new HashMap<>();
        double round = Math.sin(down * Math.PI);
        for (int side = -1; side <= 1; side += 2) {
            Vec3 shoulder = new Vec3(side * 4, 10, 0);
            Vec3 elbow = new Vec3(side * 4.4, 7.5, 4).lerp(new Vec3(side * 4.8, 6, 2.4), down).add(side * round, 0, 0);
            Vec3 hand = new Vec3(side * 1.2, 13, 4).lerp(new Vec3(side * 2, 2.5, 5), down).add(side * round * 0.8, 0, round * 2);
            for (Vec3[] bone : new Vec3[][] {{shoulder, elbow}, {elbow, hand}}) for (int k = 0; k <= 16; k++) {
                Vec3 at = bone[0].lerp(bone[1], k / 16.0);
                for (int dx = 0; dx <= 1; dx++) for (int dy = 0; dy <= 1; dy++) put(out, (int) Math.floor(at.x + dx * -side * 0.8), (int) Math.floor(at.y + dy), (int) Math.floor(at.z));
            }
            // Upright over her face, and turned palm down by the time they reach her lap.
            for (int x = 0; x <= 2; x++) for (int k = -2; k <= 2; k++) if (x + Math.abs(k) < 4) {
                if (down == 0) put(out, x * side, 13 + k, 3);
                else if (k >= -1 && x < 2) put(out, (int) Math.floor(hand.x) + x * side, (int) Math.round(hand.y + k * (1 - down)), (int) Math.floor(hand.z + k * down));
            }
        }
        return out;
    }

    /** What her hands draw over the youngest: a fold of her veil, from her breast down to her lap, closing from both sides. shut: 0 to 1. */
    private static Map<BlockPos, BlockState> veil(double shut) {
        Map<BlockPos, BlockState> out = new HashMap<>();
        for (int x = -3; x <= 3; x++) {
            if (Math.abs(x) < 3.5 * (1 - shut)) continue;
            int above = 10;
            for (int z = 1; z <= 6; z++) {
                int y = (int) Math.round(1 + 7 * Math.pow(1 - (z - 1) / 5.0, 1.5) - Math.abs(x) * 0.35 + (Math.floorMod(x, 2) == 0 ? 0.4 : 0));
                // It hangs without a gap, and its sides come right down.
                for (int k = Math.max(1, Math.abs(x) == 3 ? 1 : y); k <= Math.max(Math.max(1, y), above - 1); k++) out.put(new BlockPos(x, k, z), (Math.floorMod(x, 2) == 0 ? Blocks.SMOOTH_QUARTZ : Blocks.CALCITE).defaultBlockState());
                above = Math.max(1, y);
            }
        }
        return out;
    }

    private static final int COMES_DOWN = 20, IS_DOWN = 48, CLOSES = 54, IS_CLOSED = 78;
    private static final Map<Integer, Map<BlockPos, BlockState>> STAGES = stages();

    /** How she looks at each tick of it that she changes. */
    private static Map<Integer, Map<BlockPos, BlockState>> stages() {
        Map<Integer, Map<BlockPos, BlockState>> out = new java.util.TreeMap<>();
        for (int t = COMES_DOWN; t <= IS_DOWN; t += 2) {
            double k = (t - COMES_DOWN) / (double) (IS_DOWN - COMES_DOWN);
            out.put(t, hands(k * k * (3 - 2 * k)));
        }
        for (int t = CLOSES; t <= IS_CLOSED; t += 6) {
            Map<BlockPos, BlockState> both = hands(1);
            both.putAll(veil((t - CLOSES + 6) / (double) (IS_CLOSED - CLOSES + 6)));
            out.put(t, both);
        }
        return out;
    }

    private static void put(Map<BlockPos, BlockState> out, int x, int y, int z) {
        out.put(new BlockPos(x, y, z), pale(x, y, z).defaultBlockState());
    }

    @Override
    public Arena arena() {
        return BOWL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return home != null && Math.hypot(p.getX() + 0.5 - home.x, p.getZ() + 0.5 - home.z) < RIM + 4 && p.getY() > home.y - 12 && p.getY() < home.y + 18;
    }

    /** Anything can be put down in the bowl. Her tears wear it away. */
    @Override
    protected boolean lets(BlockPos p) {
        if (!inBowl(Vec3.atCenterOf(p), 0) || p.getY() - home.y > 5) return false;
        placed.put(p.immutable(), ticks("wears", 120));
        return true;
    }

    private boolean inBowl(Vec3 p, double more) {
        return home != null && Math.hypot(p.x - home.x, p.z - home.z) < RIM + more && p.y > home.y - 10 && p.y < home.y + 20;
    }

    private boolean onLap(Vec3 p) {
        return Math.abs(p.x - home.x) < 6 && p.z - home.z > 0 && p.z - home.z < 6.8 && p.y - home.y > 0.6 && p.y - home.y < 3.5;
    }

    private Vec3 hollow(int k) {
        return home.add((k % 7 - 3) * 1.45, 1, k < 7 ? 2.2 : 4.2);
    }

    // ---- Her children ----

    private void sets(ServerLevel level) {
        if (!children.isEmpty()) return;
        long home = recall(level, "home"), mended = recall(level, "mended");
        if (recall(level, "until") > System.currentTimeMillis()) mended |= 0;
        for (int k = 0; k < SONS + DAUGHTERS; k++) {
            // Sons on the upper four steps, and daughters on the lower three; nobody stands on her stair.
            boolean son = k < SONS;
            int ring = son ? k % 4 : 4 + (k - SONS) % 3;
            double a = Math.toRadians(40 + (son ? k * 280.0 / 6 : 20 + (k - SONS) * 240.0 / 5)), r = RIM - 1.5 - 3 * ring;
            Vec3 at = this.home.add(Math.floor(-Math.sin(a) * r), -ring - 1, Math.floor(Math.cos(a) * r));
            Child c = new Child(k, at);
            c.mended = (mended >> k & 1) != 0;
            children.add(c);
            if ((home >> k & 1) != 0) {
                c.hollow = k;
                c.at = hollow(k);
                if (lair != null) c.seated = Lairs.Ledger.of(level).keys(seat(k)).stream().findFirst().map(s -> UUID.fromString(s.substring(seat(c.index).length()))).orElse(null);
            }
            if ((home >> k & 1) != 0 || recall(level, "until") <= System.currentTimeMillis() || (recall(level, "broken") >> k & 1) == 0) stand(level, c);
            else c.broken = true;
        }
    }

    private void stand(ServerLevel level, Child c) {
        if (c.body == null || c.body.isRemoved()) c.body = Prop.put(level, this, "child", c.at, (float) (c.index * 67 % 360), 0.8, c.index == YOUNGEST ? 1.1 : 1.6);
        c.body.setPos(c.at);
        c.show();
    }

    /** The lone one, brought here from where it was left. */
    private void brings(ServerLevel level, BlockPos p) {
        Child c = new Child(YOUNGEST, Vec3.atBottomCenterOf(p));
        children.add(c);
        stand(level, c);
        level.playSound(null, p, SoundEvents.DECORATED_POT_PLACE, SoundSource.BLOCKS, 1, 0.8f);
    }

    private @Nullable Child carriedBy(ServerPlayer p) {
        for (Child c : children) if (p.getUUID().equals(c.by)) return c;
        return null;
    }

    /** It hangs at the foot of her stair, or over the water there. */
    private void tears(ServerLevel level) {
        if (act() == Act.SWEET) return;
        if (darktorch.relic.RelicRegister.of(level).isOut(darktorch.relic.Relics.MOTHERS_TEAR.get())) {
            if (tear != null) tear.discard();
            tear = null;
            return;
        }
        Vec3 at = home.add(6.5, Math.max(-4, water - 6) + 0.9, 14.5);
        if (tear == null || tear.isRemoved()) tear = Prop.put(level, this, "tear", at, 0, 1.9, 3.4);
        int homes = Math.min(ENOUGH, homes());
        double of = 1 - 0.7 * homes / ENOUGH;
        tear.state(homes);
        tear.sized(1.9 * of, 3.4 * of);
        tear.setPos(at);
    }

    /**
     * Who first brought all fourteen home in this world with none broken and mended, or null. AL, 31 December: "a stronger unique relic for the first player
     * that gets all 14", and "Yes" to its being only with none mended. She's the Stone Child (relic/StoneChild).
     */
    public static @Nullable UUID first(ServerLevel level) {
        return Lairs.Ledger.of(level).keys(FIRST).stream().findFirst().map(k -> UUID.fromString(k.substring(FIRST.length()))).orElse(null);
    }

    private static final String FIRST = "weeping_mother_all/";

    /** Under this is kept who set one of them in her lap, for a fight that's left and come back to. */
    private String seat(int k) {
        return lair + "#seat/" + k + "/";
    }

    /** Who has earned what's given for all fourteen: whoever set the most of them in her lap, and of two alike whoever set the last. Nobody, if one is missing or was mended. */
    public @Nullable UUID earned(@Nullable UUID last) {
        if (homes() != SONS + DAUGHTERS + 1 || children.stream().anyMatch(c -> c.mended)) return null;
        java.util.Map<UUID, Integer> set = new java.util.LinkedHashMap<>();
        for (Child c : children) if (c.seated != null) set.merge(c.seated, 1, Integer::sum);
        int most = set.values().stream().max(Integer::compare).orElse(0);
        if (last != null && set.getOrDefault(last, 0) == most) return last;
        return set.keySet().stream().filter(k -> set.get(k) == most).findFirst().orElse(null);
    }

    private long open(Predicate<Child> which) {
        return children.stream().filter(c -> c.open() && which.test(c)).count();
    }

    public int homes() {
        return (int) children.stream().filter(c -> c.hollow >= 0).count();
    }

    public int left(boolean sons) {
        return (int) open(c -> c.index != YOUNGEST && c.son() == sons);
    }

    @Override
    protected float shown() {
        return (float) open(c -> c.index != YOUNGEST) / (SONS + DAUGHTERS);
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (what == tear) {
            if (held == 0) by.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.weeping_mother.tear"), true);
            return true;
        }
        if (held > 0 || !Blows.fair(by) || !by.getMainHandItem().isEmpty()) return true;
        for (Child c : children) if (c.body == what && c.open() && c.by == null && carriedBy(by) == null) {
            if (c.index == YOUNGEST && act() != Act.YOUNGEST) return true;
            c.by = by.getUUID();
            c.carried = 0;
            c.near = 0;
            c.nearest = by.position().distanceTo(hollow(3));
            c.show();
            var speed = by.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) speed.addOrUpdateTransientModifier(LADEN);
            level.playSound(null, by.blockPosition(), SoundEvents.GRINDSTONE_USE, SoundSource.PLAYERS, 0.7f, 0.5f);
            join(by);
            lifted.add(by.getUUID());
            if (act() == Act.WEEPS) begins(level);
            return true;
        }
        return true;
    }

    @Override
    public void begins(ServerLevel level) {
        if (act() != Act.WEEPS) return;
        sets(level);
        next = 60;
        rises = ticks("rises", 1000);
        cry(SoundEvents.CROSSBOW_LOADING_START.value(), 3, 0.4f);
        act(left(true) > 0 ? Act.SONS : Act.SILENCE);
    }

    @Override
    protected boolean touched(ServerLevel level, ServerPlayer by, BlockPos p) {
        Child c = carriedBy(by);
        if (c != null) {
            if (c.index == YOUNGEST) return true;
            // Somewhere it can stand, near where they're looking.
            Vec3 at = Vec3.atBottomCenterOf(p.above());
            if (at.distanceTo(by.position()) < 5 && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()) puts(level, c, at);
            return true;
        }
        if (by.getMainHandItem().is(FightMobs.STONE_CHILD.get().asItem()) && children.stream().noneMatch(k -> k.index == YOUNGEST) && act().ordinal() < Act.YOUNGEST.ordinal() && level.getBlockState(p.above()).isAir()) {
            by.getMainHandItem().consume(1, by);
            brings(level, p.above());
            return true;
        }
        return false;
    }

    private void puts(ServerLevel level, Child c, Vec3 at) {
        if (c.by != null && level.getPlayerByUUID(c.by) instanceof ServerPlayer p) unladen(p);
        c.by = null;
        c.at = at;
        c.setAt = tickCount;
        stand(level, c);
        level.playSound(null, BlockPos.containing(at), SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 1, 0.6f);
    }

    private static void unladen(ServerPlayer p) {
        var speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(LADEN.id());
    }

    private void home(ServerLevel level, Child c) {
        int k = c.index == YOUNGEST ? 13 : c.index;
        c.hollow = k;
        c.seated = c.by;
        if (c.by != null && c.index != YOUNGEST) remember(level, "seat/" + k + "/" + c.by, 1);
        UUID earned = earned(c.by);
        if (earned != null && first(level) == null) {
            Lairs.Ledger.of(level).gone(FIRST + earned, System.currentTimeMillis());
            // The Stone Child, the relic for all fourteen, gets down and goes with them.
            if (level.getPlayerByUUID(earned) instanceof net.minecraft.server.level.ServerPlayer p) darktorch.relic.StoneChild.goesWith(p, p.position().add(p.getLookAngle().multiply(1.5, 0, 1.5)));
        }
        // The youngest goes in the middle, between her hands.
        puts(level, c, c.index == YOUNGEST ? home.add(0, 1, 3.2) : hollow(k));
        hushed = ticks("hush", 160);
        next = Math.max(next, 80);
        if (c.index != YOUNGEST) remember(level, "home", recall(level, "home") | 1L << c.index);
        level.sendParticles(ParticleTypes.END_ROD, c.at.x, c.at.y + 1, c.at.z, 24, 0.4, 0.6, 0.4, 0.02);
        cry(SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 2, 0.5f);
    }

    private void cry(SoundEvent what, float loud, float pitch) {
        if (home != null) level().playSound(null, home.x, home.y + 12, home.z, what, SoundSource.HOSTILE, loud, pitch);
    }

    private void breaks(ServerLevel level, Child c) {
        if (c.by != null && level.getPlayerByUUID(c.by) instanceof ServerPlayer p) unladen(p);
        c.by = null;
        c.broken = true;
        if (c.body != null) {
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState()), c.body.getX(), c.body.getY() + 0.7, c.body.getZ(), 60, 0.3, 0.5, 0.3, 0.1);
            level.playSound(null, c.body.blockPosition(), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 2, 0.6f);
            c.body.discard();
        }
        cry(SoundEvents.GHAST_SCREAM, 3, 0.5f);
        // The first in each form brings the water on at once.
        if (!broke) {
            broke = true;
            rises = 0;
        }
    }

    // ---- The archers ----

    private Prop thread(ServerLevel level, Vec3 at, Vec3 down, Bow bow, int lands) {
        Prop t = Prop.put(level, this, "thread", at, Zone.yaw(down.multiply(-1, 0, -1).add(0, 0, 1e-6)), 0.1, 0.1);
        // How far it leans is in its pitch.
        t.setXRot((float) Math.toDegrees(Math.atan2(down.horizontalDistance(), -down.y)));
        t.state(bow.ordinal() | lands << 4);
        return t;
    }

    private void shoots(ServerLevel level, Bow bow, @Nullable Child c, Vec3 at, Vec3 down, int fixes, int lands) {
        shots.add(new Shot(bow, c, at, down.normalize(), fixes, lands, thread(level, at, down.normalize(), bow, lands)));
        if (c != null) lastAt = c;
        float pitch = switch (bow) { case PLUMB, PATH -> 0.6f; case HEAVY -> 0.35f; default -> 1.5f; };
        level.playSound(null, at.x, at.y + 10, at.z, SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), SoundSource.HOSTILE, 4, pitch);
    }

    private static final Vec3 PLUMB = new Vec3(0, -1, 0);

    private @Nullable Child marks(ServerLevel level, boolean sons, Predicate<Child> which) {
        List<Child> of = new ArrayList<>();
        List<ServerPlayer> all = fighters(level);
        for (Child c : children) if (c.open() && c.index != YOUNGEST && c.son() == sons && c.by == null && which.test(c) && shots.stream().noneMatch(s -> s.child == c)) {
            boolean alone = all.stream().allMatch(p -> p.position().distanceTo(c.at) > 12);
            int n = (alone ? 3 : 1) * (tickCount - c.setAt < 100 ? 2 : 1) * (c == lastAt ? 0 : 1);
            for (int k = 0; k < n; k++) of.add(c);
        }
        if (of.isEmpty()) {
            // Whoever's nearest the rim, even if it was that one last time.
            return children.stream().filter(c -> c.open() && c.index != YOUNGEST && c.son() == sons && c.by == null && which.test(c) && shots.stream().noneMatch(s -> s.child == c)).max(Comparator.comparingDouble(c -> c.at.subtract(home).horizontalDistance())).orElse(null);
        }
        return of.get(random.nextInt(of.size()));
    }

    /** Once in so often, a thread. */
    private void archers(ServerLevel level) {
        if (--next > 0) return;
        int more = Math.max(0, lifted.size() - 1);
        next = ticks("every", 120) / (1 + more) + random.nextInt(12);
        // Somebody who has been carrying one a while is a mark themselves.
        for (Child c : children) if (c.by != null && c.carried > 120 && c.index != YOUNGEST && random.nextInt(3) > 0 && shots.stream().noneMatch(s -> s.bow == Bow.FLIGHT) && level.getPlayerByUUID(c.by) instanceof ServerPlayer p) {
            flight(level, p, c);
            return;
        }
        if (act() == Act.SONS) {
            golds++;
            Child c = golds % 4 == 0 ? marks(level, true, k -> fighters(level).stream().anyMatch(p -> p.position().distanceTo(k.at) < 12)) : null;
            if (c != null) shoots(level, Bow.HEAVY, c, c.at, PLUMB, 0, ticks("heavy", 80));
            else if ((c = marks(level, true, k -> true)) != null) shoots(level, Bow.PLUMB, c, c.at, PLUMB, 0, ticks("plumb", 30));
        } else {
            silvers++;
            if (silvers % 4 == 0) {
                int k = 0;
                for (Child c : children) if (c.open() && !c.son() && c.index != YOUNGEST && c.by == null) shoots(level, Bow.SCATTER, c, c.at, new Vec3(random.nextGaussian() * 0.2, -1, random.nextGaussian() * 0.2), 0, 60 + 16 * k++);
                return;
            }
            Child a = marks(level, false, k -> true);
            if (a != null) shoots(level, Bow.SLANT, a, a.at, new Vec3(0.45, -1, 0.2), 0, 24);
            Child b = marks(level, false, k -> k != a);
            if (b != null) shoots(level, Bow.SLANT, b, b.at, new Vec3(-0.45, -1, 0.2), 0, 40);
        }
    }

    private void flight(ServerLevel level, ServerPlayer p, Child c) {
        shoots(level, Bow.FLIGHT, c, p.position(), new Vec3(0.2, -1, 0.1), 20, 36);
    }

    private void flies(ServerLevel level) {
        for (Iterator<Shot> it = shots.iterator(); it.hasNext(); ) {
            Shot s = it.next();
            s.age++;
            if (s.age < s.fixes && s.child != null && s.child.by != null && level.getPlayerByUUID(s.child.by) instanceof ServerPlayer p) {
                s.at = p.position();
                s.thread.setPos(s.at);
            }
            if (s.age < s.lands) continue;
            it.remove();
            s.thread.discard();
            lands(level, s);
        }
    }

    private static final int UP = 9;

    /** Down the thread it comes, and the first thing on it takes it. */
    private void lands(ServerLevel level, Shot s) {
        double body = number(switch (s.bow) { case PLUMB, PATH -> "plumb_hearts"; case HEAVY -> "heavy_hearts"; case SCATTER -> "scatter_hearts"; default -> "slant_hearts"; }, switch (s.bow) { case PLUMB, PATH -> 3; case HEAVY -> 6; case SCATTER -> 1; default -> 2; });
        level.playSound(null, s.at.x, s.at.y, s.at.z, SoundEvents.ARROW_SHOOT, SoundSource.HOSTILE, 2.4f, s.bow == Bow.HEAVY ? 0.5f : 1.1f);
        ServerPlayer hits = null;
        double best = -1;
        for (ServerPlayer p : level.players()) if (Blows.fair(p)) {
            // How high up the thread they come to it, and how far off it they are there.
            double up = p.getY() + p.getBbHeight() * 0.7 - s.at.y;
            Vec3 there = s.at.subtract(s.down.scale(up / -s.down.y));
            if (up < 0 || up > UP + 6 || Math.hypot(there.x - p.getX(), there.z - p.getZ()) > 0.95) continue;
            if (up > best) {
                best = up;
                hits = p;
            }
        }
        BlockPos roof = null;
        if (s.bow != Bow.HEAVY) for (double k = UP; k > Math.max(1.3, best); k -= 0.5) {
            BlockPos q = BlockPos.containing(s.at.subtract(s.down.scale(k)));
            if (placed.containsKey(q) && !level.getBlockState(q).isAir()) {
                roof = q;
                break;
            }
        }
        if (roof != null) {
            level.destroyBlock(roof, false);
            placed.remove(roof);
            shaft(level, Vec3.atBottomCenterOf(roof), s);
            return;
        }
        if (hits != null) {
            again();
            boolean up = hits.isBlocking() && hits.getLookAngle().dot(s.down.scale(-1)) > 0.55;
            if (up) {
                level.playSound(null, hits.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 1.4f, 1.2f);
                if (s.bow == Bow.HEAVY) hit(level, hits, 3, false);
            } else hit(level, hits, body, false);
            shaft(level, hits.position(), s);
            // On somebody's shoulder, it's what they carry that's in the way.
            Child c = carriedBy(hits);
            if (c != null && !up && s.bow != Bow.PATH) cracks(level, c, s.bow == Bow.HEAVY);
            return;
        }
        shaft(level, s.at, s);
        Child c = s.child;
        if (c == null || c.broken || c.by != null || c.hollow >= 0 || c.at.distanceTo(s.at) > 1.3) return;
        if (s.bow == Bow.SCATTER && c.cracks > 0) return;
        cracks(level, c, s.bow == Bow.HEAVY);
    }

    private void cracks(ServerLevel level, Child c, boolean through) {
        if (c.index == YOUNGEST) return;
        c.cracks++;
        if (c.cracks > 1 || through) {
            breaks(level, c);
            return;
        }
        c.show();
        level.playSound(null, BlockPos.containing(c.at), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.6f, 1.2f);
    }

    private void shaft(ServerLevel level, Vec3 at, Shot s) {
        Prop p = Prop.put(level, this, "shaft", at, s.thread.getYRot(), 0.1, 0.1);
        p.setXRot(s.thread.getXRot());
        p.state(s.bow.ordinal());
        p.until = 100;
        old.add(p);
        level.sendParticles(ParticleTypes.CRIT, at.x, at.y + 0.3, at.z, 12, 0.2, 0.2, 0.2, 0.3);
    }

    private final List<Prop> old = new ArrayList<>();

    // ---- Her water ----

    private void rises(ServerLevel level, int to) {
        to = Math.clamp(to, 0, 5);
        while (water != to) {
            boolean up = to > water;
            int y = -7 + (up ? water + 1 : water);
            double r = RIM - 3 * (-y - 1) + 0.01;
            Arena a = new Arena();
            for (int x = -RIM; x <= RIM; x++) for (int z = -RIM; z <= RIM; z++) if (Math.hypot(x, z) <= r && !BOWL_SOLID.contains(new BlockPos(x, y, z))) a.set(x, y, z, up ? HeavyWater.BLOCK.get().defaultBlockState() : Blocks.AIR.defaultBlockState());
            a.slowly(level, BlockPos.containing(home), () -> {});
            water += up ? 1 : -1;
        }
        cry(SoundEvents.BUCKET_EMPTY, 3, 0.4f);
    }

    private static final Set<BlockPos> BOWL_SOLID = new HashSet<>();

    static {
        BOWL.blocks().forEach((p, s) -> {
            if (!s.isAir() && !s.is(HeavyWater.BLOCK.get())) BOWL_SOLID.add(p);
        });
    }

    // ---- One tick of it ----

    @Override
    protected void fight(ServerLevel level) {
        if (home != null && position().distanceToSqr(home) > 1) teleportTo(home.x, home.y, home.z);
        setDeltaMovement(Vec3.ZERO);
        sets(level);
        tears(level);
        old.removeIf(p -> --p.until <= 0 && discards(p));
        // Tears, between her fingers.
        if (act().ordinal() < Act.VEILS.ordinal() && act() != Act.SILENCE && act() != Act.HUSH && act() != Act.YOUNGEST && tickCount % 3 == 0) level.sendParticles(ParticleTypes.FALLING_WATER, home.x + random.nextGaussian(), home.y + 11, home.z + 3.8, 3, 0.8, 0.3, 0.2, 0);
        wear(level);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && inBowl(p.position(), 0)) {
            // Wings are soaked through.
            p.stopFallFlying();
            if (tickCount % 20 == 0) p.addEffect(new MobEffectInstance(Tiferet.WINDED, 40, 0, true, false));
            if (act() != Act.WEEPS && joined(p)) healed(p);
        }
        carried(level);
        drops(level);
        if (act() == Act.WEEPS) return;
        flies(level);
        hushed--;
        switch (act()) {
            case SONS, DAUGHTERS -> {
                boolean sons = act() == Act.SONS;
                if (hushed <= 0 && --rises <= 0) {
                    rises(level, water + 1);
                    rises = ticks("rises", 1000);
                }
                archers(level);
                if (left(sons) > 0) return;
                clearShots();
                act(sons ? Act.SILENCE : Act.HUSH);
                if (sons) rises(level, water - 2);
            }
            case SILENCE -> {
                if (since < 80) return;
                broke = false;
                next = 40;
                act(left(false) > 0 ? Act.DAUGHTERS : Act.HUSH);
            }
            case HUSH -> {
                Child last = children.stream().filter(c -> c.index == YOUNGEST).findFirst().orElse(null);
                if (since < 60) return;
                if (last == null || !last.open()) {
                    ends(level);
                    return;
                }
                act(Act.YOUNGEST);
            }
            case YOUNGEST -> youngest(level);
            case VEILS -> {
                Map<BlockPos, BlockState> now = STAGES.get(since);
                if (now != null) {
                    // Nobody is shut in under it.
                    if (since >= CLOSES) for (ServerPlayer p : fighters(level)) if (onLap(p.position()) && Math.abs(p.getX() - home.x) < 4) Blows.push(p, new Vec3(p.getX() < home.x ? -0.3 : 0.3, 0, 1), 0.45, 0.3);
                    swap(level, shape, now);
                    shape = now;
                    if (since == COMES_DOWN || since == IS_DOWN) cry(SoundEvents.STONE_PLACE, 3, 0.4f);
                    if (since >= CLOSES) cry(SoundEvents.WOOL_PLACE, 3, 0.4f + (since - CLOSES) * 0.01f);
                }
                if (since == IS_CLOSED) {
                    Child c = children.getLast();
                    if (c.body != null) c.body.discard();
                    level.sendParticles(ParticleTypes.CLOUD, home.x, home.y + 2, home.z + 3, 60, 1.5, 0.6, 1, 0.01);
                }
                if (since >= 100) ends(level);
            }
            case SWEET -> {
                if (since == COMES_UP && tear != null) {
                    tear.discard();
                    if (darktorch.relic.RelicRegister.of(level).claim(darktorch.relic.Relics.MOTHERS_TEAR.get())) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, falls().x, falls().y, falls().z, darktorch.relic.RelicRegister.of(level).again(darktorch.relic.Relics.MOTHERS_TEAR.get())));
                }
                if (since >= 100) {
                    beaten(level);
                    discard();
                }
            }
            default -> {}
        }
    }

    private static boolean discards(Prop p) {
        p.discard();
        return true;
    }

    private void swap(ServerLevel level, Map<BlockPos, BlockState> off, Map<BlockPos, BlockState> on) {
        Arena a = new Arena();
        off.keySet().forEach(p -> a.set(p.getX(), p.getY(), p.getZ(), Blocks.AIR));
        // What was behind them.
        Arena bare = new Arena();
        statue(bare);
        bare.blocks().forEach((p, s) -> {
            if (a.has(p)) a.set(p.getX(), p.getY(), p.getZ(), s);
        });
        on.forEach((p, s) -> a.set(p.getX(), p.getY(), p.getZ(), s));
        a.now(level, BlockPos.containing(home));
    }

    private void wear(ServerLevel level) {
        for (Iterator<Map.Entry<BlockPos, Integer>> it = placed.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            e.setValue(e.getValue() - 1);
            if (e.getValue() > 0) continue;
            it.remove();
            BlockPos o = e.getKey().subtract(BlockPos.containing(home));
            if (BOWL_SOLID.contains(o)) continue;
            level.destroyBlock(e.getKey(), true);
            if (o.getY() <= -7 + water) level.setBlock(e.getKey(), HeavyWater.BLOCK.get().defaultBlockState(), 2);
        }
    }

    /** Somebody standing still in her lap, while she's hushed, mends. */
    private void healed(ServerPlayer p) {
        if (hushed <= 0 || !onLap(p.position()) || p.getKnownMovement().horizontalDistanceSqr() > 1e-4) {
            healing.remove(p.getUUID());
            return;
        }
        if (healing.merge(p.getUUID(), 1, Integer::sum) % 40 == 0) p.heal(2);
    }

    private void carried(ServerLevel level) {
        for (Child c : children) {
            if (c.by == null) continue;
            if (!(level.getPlayerByUUID(c.by) instanceof ServerPlayer p) || !p.isAlive()) {
                c.by = null;
                if (c.index == YOUNGEST) c.at = c.step;
                else c.at = ground(level, c.body == null ? c.step : c.body.position());
                stand(level, c);
                continue;
            }
            c.carried++;
            if (eats(p)) p.stopUsingItem();
            // On their left shoulder.
            Vec3 side = Vec3.directionFromRotation(0, p.yBodyRot);
            if (c.body != null) {
                c.body.setPos(p.position().add(side.z * 0.45, 1.15, -side.x * 0.45));
                c.body.setYRot(p.yBodyRot);
            }
            if (onLap(p.position())) {
                home(level, c);
                if (c.index == YOUNGEST) {
                    clearShots();
                    act(Act.VEILS);
                }
                continue;
            }
            if (!inBowl(p.position(), 2) && c.index != YOUNGEST) {
                puts(level, c, c.step);
                continue;
            }
            double far = p.position().distanceTo(hollow(3));
            if (far < c.nearest - 1) {
                c.nearest = far;
                c.near = 0;
            } else if (++c.near > ticks("heavy_after", 400) && c.index != YOUNGEST) puts(level, c, ground(level, p.position()));
        }
    }

    /** Four slow heavy drops on whoever struck her or hers. */
    private void drops(ServerLevel level) {
        for (Iterator<int[]> it = bitter.iterator(); it.hasNext(); ) {
            int[] b = it.next();
            if (!(level.getEntity(b[0]) instanceof ServerPlayer p) || !p.isAlive()) {
                it.remove();
                continue;
            }
            int t = b[1]++ % 30;
            if (t == 0) {
                drop = p.position();
                mark(level, Zone.disc(drop, 1.6), 20);
            }
            if (t == 20) {
                again();
                strike(level, Zone.disc(drop, 1.6).tall(3, 6), number("bitter", 2), false, 0, 0);
                level.sendParticles(ParticleTypes.SPLASH, drop.x, drop.y + 0.2, drop.z, 80, 0.8, 0.2, 0.8, 0.2);
                level.playSound(null, BlockPos.containing(drop), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.4f, 0.5f);
            }
            if (b[1] >= 120) it.remove();
        }
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (!(source.getEntity() instanceof ServerPlayer p) || !"child".equals(what.kind()) || bitter.stream().anyMatch(b -> b[0] == p.getId())) return false;
        bitter.add(new int[] {p.getId(), 0});
        cry(SoundEvents.GHAST_AMBIENT, 2, 0.5f);
        return false;
    }

    /** The last can't be set down, and doesn't crack, and every archer there is has only the one to shoot at. The bowl drains as they walk. */
    private void youngest(ServerLevel level) {
        Child c = children.getLast();
        if (since % 60 == 1 && water > 0) rises(level, water - 1);
        if (c.by == null || !(level.getPlayerByUUID(c.by) instanceof ServerPlayer p)) return;
        int t = step++ % 260;
        if (t < 120 && t % 40 == 10) {
            // Ahead of them, on the way they have to go.
            Vec3 way = home.add(0, 0, 14).subtract(p.position()).multiply(1, 0, 1);
            Vec3 at = ground(level, p.position().add(way.length() < 3 ? Vec3.ZERO : way.normalize().scale(4)));
            shoots(level, Bow.PATH, null, at, PLUMB, 0, 30);
        }
        if (t >= 120 && t < 180 && t % 20 == 0) flight(level, p, c);
    }

    private void clearShots() {
        shots.forEach(s -> s.thread.discard());
        shots.clear();
    }

    /** No child stands in the open any longer. */
    private void ends(ServerLevel level) {
        if (homes() < ENOUGH) {
            // She weeps on. What was broken will stand again tomorrow, and look it.
            long broken = 0;
            for (Child c : children) if (c.broken && c.index != YOUNGEST) broken |= 1L << c.index;
            remember(level, "broken", broken);
            remember(level, "mended", recall(level, "mended") | broken);
            remember(level, "until", System.currentTimeMillis() + DAY);
            cry(SoundEvents.GHAST_AMBIENT, 3, 0.4f);
            over(level);
            return;
        }
        given = true;
        // Small and pale now, it comes up to her lap where it can be lifted. If it's somebody's already, there's what others have left her.
        if (tear != null) tear.fly(falls(), COMES_UP, 3);
        else spills(level, "binah_mausoleum", falls(), 2);
        cry(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 4, 0.7f);
        level.sendParticles(ParticleTypes.END_ROD, home.x, home.y + 6, home.z + 5, 40, 0.1, 3, 0.1, 0.01);
        if (homes() == 14 && children.stream().noneMatch(c -> c.mended)) {
            sweet = true;
            Arena a = new Arena();
            for (int x = -RIM; x <= RIM; x++) for (int z = -RIM; z <= RIM; z++) for (int y = -7; y <= -2; y++) if (y >= -stands(Math.hypot(x, z)) && Math.hypot(x, z) <= RIM && !BOWL_SOLID.contains(new BlockPos(x, y, z))) a.set(x, y, z, Blocks.WATER);
            a.slowly(level, BlockPos.containing(home), () -> {});
        }
        if (lair != null) Lairs.Ledger.of(level).keys(lair + "#seat/").forEach(Lairs.Ledger.of(level)::forgets);
        remember(level, "home", 0);
        remember(level, "mended", 0);
        remember(level, "broken", 0);
        act(Act.SWEET);
    }

    private Vec3 falls() {
        return home.add(0, 1, 5);
    }

    public @Nullable Prop tear() {
        return tear;
    }

    public boolean given() {
        return given;
    }

    public boolean sweet() {
        return sweet;
    }

    /** Back to how she was before anybody came. */
    private void over(ServerLevel level) {
        for (ServerPlayer p : fighters(level)) darktorch.music.MusicNet.over(p, getId());
        alone(level);
    }

    @Override
    protected void alone(ServerLevel level) {
        for (Child c : children) {
            if (c.by != null && level.getPlayerByUUID(c.by) instanceof ServerPlayer p) unladen(p);
            if (c.body != null) c.body.discard();
        }
        children.clear();
        clearShots();
        bitter.clear();
        lifted.clear();
        rises(level, 0);
        broke = false;
        golds = silvers = step = 0;
        act(Act.WEEPS);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel level) for (Child c : children) if (c.by != null && level.getPlayerByUUID(c.by) instanceof ServerPlayer p) unladen(p);
        super.remove(reason);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(level, source, amount);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    // ---- For the tests and the film ----

    public @Nullable Prop child(int k) {
        return k < children.size() ? children.get(k).body : null;
    }

    public int cracks(int k) {
        return children.get(k).broken ? 2 : children.get(k).cracks;
    }

    /** One arrow, of a kind, at one of them, now. */
    public void shoot(ServerLevel level, boolean heavy, int k) {
        Child c = children.get(k);
        shoots(level, heavy ? Bow.HEAVY : Bow.PLUMB, c, c.at, PLUMB, 0, 20);
    }

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        if (what.startsWith("HOME_")) for (int k = 0; k < Integer.parseInt(what.substring(5)); k++) home(level, children.get(k));
        else if (what.equals("SHOOT")) next = 0;
        else if (what.equals("RISE")) rises(level, water + 1);
        else if (what.equals("BREAK_REST")) {
            for (Child c : List.copyOf(children)) if (c.open()) breaks(level, c);
        } else if (what.equals("BRING")) brings(level, BlockPos.containing(home.add(0, 0, 27)));
        else super.does(what);
    }

    /** Has somebody set one in her lap, for the tests. */
    public void seats(UUID who, int k) {
        children.get(k).by = who;
        home((ServerLevel) level(), children.get(k));
    }

    /** As if one had been broken, and mended since, for the tests. */
    public void mended(int k, boolean was) {
        children.get(k).mended = was;
    }

    /** Holds off the archers, for a test that has one of its own to loose. */
    public void still() {
        next = 100000;
        rises = 100000;
    }
}
