package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Binah's graveyards: where each grave lies, what's carved on the stones, who has been buried since, and how many graves
 * have been robbed before the place's Warden comes.
 */
public final class Graves extends SavedData {
    private static final int EPITAPHS = 28;


    /** A graveyard's real position for a place on its plan. */
    private static BlockPos place(AbyssMap.Island i, int dx, int dy, int dz) {
        AbyssSites.Site s = new AbyssSites.Site(null, i);
        return new BlockPos((int) Slabs.realX(i.slab(), s.wx(dx, dz)), s.y + dy, (int) Slabs.realZ(i.slab(), s.wz(dx, dz)));
    }

    /** The graveyard a real position lies in, or null. */
    static AbyssMap.Island yard(AbyssMap map, BlockPos pos) {
        if (Slabs.slabAt(pos.getX(), pos.getZ()) != AbyssMap.BINAH) return null;
        double x = Slabs.virtualX(pos.getX()) + 0.5, z = Slabs.virtualZ(pos.getZ()) + 0.5;
        for (AbyssMap.Island i : map.islands(AbyssMap.BINAH, x - 1, z - 1, x + 1, z + 1, pos.getY() - 30, pos.getY() + 30))
            if (i.kind() == AbyssMap.Kind.GRAVEYARD && Math.abs(x - i.x()) <= GravePlan.YARD + 1 && Math.abs(z - i.z()) <= GravePlan.YARD + 1 && pos.getY() > i.y() - 6 && pos.getY() < i.y() + 24) return i;
        return null;
    }

    private static BoundingBox bounds(AbyssMap.Island i) {
        BlockPos c = place(i, 0, 0, 0);
        return new BoundingBox(c.getX() - GravePlan.YARD, c.getY() - 4, c.getZ() - GravePlan.YARD, c.getX() + GravePlan.YARD, c.getY() + 24, c.getZ() + GravePlan.YARD);
    }

    // ---- What's remembered ----

    /** A graveyard someone has robbed: how many graves, how many it will stand, whether its Warden has come, and whether it's been laid to rest. */
    private record Yard(int robbed, int limit, boolean woken, boolean rests) {
        static final Codec<Yard> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("robbed").forGetter(Yard::robbed), Codec.INT.fieldOf("limit").forGetter(Yard::limit),
                Codec.BOOL.fieldOf("woken").forGetter(Yard::woken), Codec.BOOL.fieldOf("rests").forGetter(Yard::rests)).apply(i, Yard::new));
    }

    /** Someone the Abyss killed, and the headstone that took their name. */
    private record Buried(BlockPos stone, String name, String floor, ResolvableProfile profile, boolean headTaken, boolean candle) {
        static final Codec<Buried> CODEC = RecordCodecBuilder.create(i -> i.group(BlockPos.CODEC.fieldOf("stone").forGetter(Buried::stone), Codec.STRING.fieldOf("name").forGetter(Buried::name),
                Codec.STRING.fieldOf("floor").forGetter(Buried::floor), ResolvableProfile.CODEC.fieldOf("profile").forGetter(Buried::profile),
                Codec.BOOL.optionalFieldOf("head_taken", false).forGetter(Buried::headTaken),
                Codec.BOOL.optionalFieldOf("candle", false).forGetter(Buried::candle)).apply(i, Buried::new));
    }

    private static final Codec<Graves> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(Codec.STRING.xmap(s -> BlockPos.of(Long.parseLong(s)), p -> Long.toString(p.asLong())), Yard.CODEC).fieldOf("yards").forGetter(g -> g.yards),
            Buried.CODEC.listOf().fieldOf("buried").forGetter(g -> List.copyOf(g.buried.values()))).apply(i, Graves::new));
    private static final SavedDataType<Graves> TYPE = new SavedDataType<>(DarkTorchMod.id("graves"), () -> new Graves(Map.of(), List.of()), CODEC);

    private final Map<BlockPos, Yard> yards;
    private final Map<BlockPos, Buried> buried = new HashMap<>();

    private Graves(Map<BlockPos, Yard> yards, List<Buried> buried) {
        this.yards = new HashMap<>(yards);
        for (Buried b : buried) this.buried.put(b.stone, b);
    }

    private static Graves of(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    // ---- Robbing them ----

    /** Someone's bones have been dug out here. */
    static void robbed(ServerLevel level, BlockPos bones) {
        AbyssMap.Island i = yard(AbyssLight.map(level), bones);
        if (i == null) return;
        List<GravePlan.Plot> plots = GravePlan.plots(i);
        GravePlan.Plot plot = plots.stream().filter(p -> place(i, p.dx(), -1 + p.dy(), p.dz() - 1).equals(bones)).findFirst().orElse(null);
        Graves graves = of(level);
        if (plot != null) {
            BlockPos stone = place(i, plot.dx(), 1 + plot.dy(), plot.dz());
            Buried who = graves.buried.get(stone);
            // What its owner failed to recover, once it has come (TheLost); and from an ordinary grave, now and then, something of the Lost.
            if (who != null) for (ItemStack s : TheLost.of(level.getServer()).dig(stone)) Block.popResource(level, bones, s);
            else if (!plot.open() && level.getRandom().nextInt(plot.equals(GravePlan.covered(i)) || GravePlan.unmarked(i) ? TheLost.ONE_IN_RICH : TheLost.ONE_IN) == 0) {
                ItemStack s = TheLost.of(level.getServer()).take(level.getRandom());
                if (!s.isEmpty()) Block.popResource(level, bones, s);
            }
            if (who != null && !who.headTaken) {
                ItemStack head = new ItemStack(Items.PLAYER_HEAD);
                head.set(DataComponents.PROFILE, who.profile);
                Block.popResource(level, bones, head);
                graves.buried.put(who.stone, new Buried(who.stone, who.name, who.floor, who.profile, true, who.candle));
                graves.setDirty();
            } else if (plot.open() && who == null) return;
        } else if (Math.abs(Slabs.virtualX(bones.getX()) - i.x()) > 6 && Math.abs(Slabs.virtualZ(bones.getZ()) - i.z()) > 6) return;
        // About one graveyard in two is warded.
        if (AbyssMap.unit(i.hash(), 70) > 0.5 && !GravePlan.unmarked(i)) return;
        BlockPos middle = place(i, 0, 0, 0);
        Yard y = graves.yards.getOrDefault(middle, new Yard(0, GravePlan.unmarked(i) ? 2 + level.getRandom().nextInt(3) : 3 + level.getRandom().nextInt(6), false, false));
        if (y.rests) return;
        int robbed = y.robbed + 1, watched = 0;
        for (GravePlan.Plot p : plots) if (p.mourned() && place(i, p.dx(), 1 + p.dy(), p.dz() - 2).distSqr(bones) < MournerBlock.WATCHES * MournerBlock.WATCHES) watched++;
        boolean wakes = robbed + watched >= y.limit;
        // A Warden already here counts the graves robbed, for its tolls at the fence.
        BoundingBox here = bounds(i);
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, net.minecraft.world.phys.AABB.of(here).inflate(4), e -> isWarden(e.getType())))
            if (e instanceof darktorch.warden.GraveWarden w) w.robbed(robbed);
        if (wakes) {
            BoundingBox box = here;
            boolean there = !level.getEntities((net.minecraft.world.entity.Entity) null, net.minecraft.world.phys.AABB.of(box).inflate(4), e -> isWarden(e.getType())).isEmpty();
            // Every grave that can be robbed, a player's too once someone lies in it: robbed, its pit trips the horse.
            List<BlockPos> pits = plots.stream().filter(p -> !p.open() || graves.buried.containsKey(place(i, p.dx(), 1 + p.dy(), p.dz()))).map(p -> place(i, p.dx(), -1 + p.dy(), p.dz() - 1)).toList();
            if (!there && darktorch.warden.GraveWarden.wake(level, box, plots.stream().filter(p -> !p.open()).map(p -> place(i, p.dx(), 1 + p.dy(), p.dz() - 1)).toList(), pits, robbed,
                    Vec3.atBottomCenterOf(place(i, 0, 1, -GravePlan.YARD + 2)), y.woken) == null) {
                // Nothing to ride in: the bell still tolls, once.
                if (!y.woken) level.playSound(null, middle, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 4, 0.5f);
            }
        }
        graves.yards.put(middle, new Yard(robbed, y.limit, y.woken || wakes, false));
        graves.setDirty();
    }

    private static boolean isWarden(net.minecraft.world.entity.EntityType<?> type) {
        return type == darktorch.warden.GraveWardens.GRAVE_WARDEN.get();
    }

    /** Those at rest, by the middle of each. */
    private java.util.Set<BlockPos> resting() {
        java.util.Set<BlockPos> all = new java.util.HashSet<>();
        yards.forEach((at, y) -> {
            if (y.rests) all.add(at);
        });
        return all;
    }

    /** Tells someone which graveyards are at rest. */
    static void tell(ServerPlayer p, boolean joined) {
        AbyssNet.rests(p, List.copyOf(of(p.level()).resting()), joined);
    }

    /** Those the client knows are at rest, and the tick of its world it learned each by: 0 for those that were when it joined. */
    private static final Map<BlockPos, Long> KNOWN = new HashMap<>();

    /** Told by the server. Whatever is new since the last time has only just come to rest. */
    static void known(List<BlockPos> resting, long now, boolean joined) {
        if (joined) KNOWN.clear();
        for (BlockPos at : resting) KNOWN.putIfAbsent(at, joined ? 0 : now);
    }

    /** For the client: how long this graveyard has been at rest, in ticks, or below nothing if it isn't. */
    public static long rested(AbyssMap.Island i, long now) {
        Long since = KNOWN.get(place(i, 0, 0, 0));
        return since == null ? -1 : since == 0 ? Long.MAX_VALUE : Math.max(0, now - since);
    }

    /** Whether nobody marked this graveyard ({@link GravePlan#unmarked}). */
    public static boolean unmarked(AbyssMap.Island i) {
        return GravePlan.unmarked(i);
    }

    /** For the client: where the headstones of a graveyard are. */
    public static List<BlockPos> stones(AbyssMap.Island i) {
        return GravePlan.plots(i).stream().map(p -> place(i, p.dx(), 1 + p.dy(), p.dz())).toList();
    }

    /** For the client: the graveyard somebody is in, or within so many blocks of, or null. */
    public static AbyssMap.@org.jspecify.annotations.Nullable Island near(AbyssMap map, Vec3 v, double round) {
        double r = GravePlan.YARD + round;
        for (AbyssMap.Island i : map.islands(AbyssMap.BINAH, v.x - r, v.z - r, v.x + r, v.z + r, v.y - 30, v.y + 30))
            if (i.kind() == AbyssMap.Kind.GRAVEYARD && Math.abs(v.x - i.x()) <= r && Math.abs(v.z - i.z()) <= r && v.y > i.y() - 6 && v.y < i.y() + 24) return i;
        return null;
    }

    /** A Warden killed in its own graveyard lays the place to rest for good, and the country round it. */
    static void died(LivingEntity e) {
        if (!(e.level() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL) return;
        if (isWarden(e.getType())) {
            AbyssMap.Island i = yard(AbyssLight.map(level), e.blockPosition());
            if (i == null) return;
            Graves g = of(level);
            for (AbyssMap.Island q : GravePlan.quieted(AbyssLight.map(level), i)) {
                Yard y = g.yards.getOrDefault(place(q, 0, 0, 0), new Yard(0, 3, q.hash() == i.hash(), false));
                g.yards.put(place(q, 0, 0, 0), new Yard(y.robbed, y.limit, y.woken || q.hash() == i.hash(), true));
            }
            g.setDirty();
            for (ServerPlayer p : level.getServer().getPlayerList().getPlayers()) tell(p, false);
        } else if (e instanceof ServerPlayer p) of(level).bury(level, p);
    }

    /** Its scythe comes down where the paths of its graveyard cross, and stands there for good. */
    public static void laid(ServerLevel level, BlockPos at) {
        if (level.dimension() != Abyss.LEVEL) return;
        AbyssMap.Island i = yard(AbyssLight.map(level), at);
        if (i != null) darktorch.warden.StandingScythe.fall(level, place(i, 0, 1, 2));
    }

    // ---- The dead ----

    /** Gives someone who died anywhere in the Abyss the nearest open grave. From another floor that's one near the top of Binah, where they'd come in. */
    private void bury(ServerLevel level, ServerPlayer p) {
        AbyssMap map = AbyssLight.map(level);
        double x = Slabs.virtualX(p.getBlockX()), z = Slabs.virtualZ(p.getBlockZ());
        double y = AbyssRules.slab(p) == AbyssMap.BINAH ? p.getY() : Slabs.LAND_MAX_Y;
        BlockPos best = null;
        double least = Double.MAX_VALUE;
        for (int reach = 250; reach <= 2000 && best == null; reach *= 2)
            for (AbyssMap.Island i : map.islands(AbyssMap.BINAH, x - reach, z - reach, x + reach, z + reach, Slabs.MIN_Y, Slabs.MAX_Y)) {
                double d = Math.sqrt(Math.pow(i.x() - x, 2) + Math.pow(i.y() - y, 2) + Math.pow(i.z() - z, 2));
                if (i.kind() != AbyssMap.Kind.GRAVEYARD || d >= least) continue;
                for (GravePlan.Plot plot : GravePlan.plots(i)) {
                    BlockPos stone = place(i, plot.dx(), 1 + plot.dy(), plot.dz());
                    if (!plot.open() || buried.containsKey(stone)) continue;
                    best = stone;
                    least = d;
                    break;
                }
            }
        TheLost.buried(p, best);
        if (best == null) return;
        int slab = AbyssRules.slab(p);
        buried.put(best, new Buried(best, p.getGameProfile().name(), AbyssMap.floorKey(slab), ResolvableProfile.createResolved(p.getGameProfile()), false, darktorch.abyss.kin.BlackDog.with(p)));
        setDirty();
        if (AbyssRules.ready(level, best)) fill(level, best);
    }

    /** Fills in the graves of a chunk whose dead arrived while it was away. */
    static void loaded(ServerLevel level, net.minecraft.world.level.ChunkPos chunk) {
        if (Slabs.slabAt(chunk.getMinBlockX(), chunk.getMinBlockZ()) != AbyssMap.BINAH) return;
        for (BlockPos stone : of(level).buried.keySet())
            if (stone.getX() >> 4 == chunk.x() && stone.getZ() >> 4 == chunk.z()) level.getServer().schedule(level.getServer().wrapRunnable(() -> {
                if (AbyssRules.ready(level, stone)) fill(level, stone);
            }));
    }

    /** A grave robbed before its contents came gets its bones back, so it can be dug again. */
    static void refill(ServerLevel level, BlockPos stone) {
        if (!AbyssRules.ready(level, stone)) return;
        BlockState s = level.getBlockState(stone);
        if (!s.is(AbyssBlocks.HEADSTONE.get()) || s.getValue(HeadstoneBlock.BLANK)) return;
        BlockPos bones = stone.below().relative(s.getValue(HeadstoneBlock.FACING)).below();
        if (!level.getBlockState(bones).is(AbyssBlocks.BURIED_BONES.get())) level.setBlock(bones, AbyssBlocks.BURIED_BONES.get().defaultBlockState(), Block.UPDATE_ALL);
    }

    /** For tests: the headstone a player was buried under, or null. */
    public static BlockPos stoneOf(ServerLevel level, String name) {
        for (Buried b : of(level).buried.values()) if (b.name.equals(name)) return b.stone;
        return null;
    }

    private static void fill(ServerLevel level, BlockPos stone) {
        BlockState s = level.getBlockState(stone);
        if (!s.is(AbyssBlocks.HEADSTONE.get()) || !s.getValue(HeadstoneBlock.BLANK)) return;
        level.setBlock(stone, s.setValue(HeadstoneBlock.BLANK, false), Block.UPDATE_ALL);
        BlockPos soil = stone.below().relative(s.getValue(HeadstoneBlock.FACING));
        level.setBlock(soil.below(), AbyssBlocks.BURIED_BONES.get().defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(soil, AbyssBlocks.GRAVESOIL.get().defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(soil.above(), AbyssBlocks.ASPHODEL.get().defaultBlockState(), Block.UPDATE_ALL);
        // The black dog was with them, and somebody has left a light at the foot of it.
        Buried who = of(level).buried.get(stone);
        BlockPos foot = soil.above().relative(s.getValue(HeadstoneBlock.FACING));
        if (who != null && who.candle && level.isEmptyBlock(foot) && level.getBlockState(foot.below()).isSolidRender())
            level.setBlock(foot, net.minecraft.world.level.block.Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.LIT, true), Block.UPDATE_ALL);
    }

    // ---- Reading them ----

    /** Shows someone what's carved on the headstone they're looking at. */
    static void read(ServerLevel level, ServerPlayer p) {
        Vec3 eye = p.getEyePosition();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(p.getLookAngle().scale(5)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p));
        if (hit.getType() != HitResult.Type.BLOCK) return;
        BlockState s = level.getBlockState(hit.getBlockPos());
        if (!s.is(AbyssBlocks.HEADSTONE.get())) return;
        Buried who = of(level).buried.get(hit.getBlockPos());
        Component text = who != null ? Component.translatable("epitaph.darktorch.player", who.name, Component.translatable("relic.darktorch.floor." + who.floor))
                : s.getValue(HeadstoneBlock.BLANK) ? Component.translatable("epitaph.darktorch.blank")
                : Component.translatable("epitaph.darktorch." + Math.floorMod(AbyssMap.mix(level.getSeed(), hit.getBlockPos().getX(), hit.getBlockPos().getY(), hit.getBlockPos().getZ()), (long) EPITAPHS));
        p.sendSystemMessage(text, true);
    }

    /** Which way a plot's stone faces before the graveyard is turned: toward the gate. */
    static final Direction FRONT = Direction.NORTH;
}
