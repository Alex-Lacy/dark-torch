package darktorch.garden.yard;

import darktorch.block.DarkTorchBlock;
import darktorch.block.DarkWallTorchBlock;
import darktorch.compat.Claims;
import darktorch.darkness.DarknessField;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jspecify.annotations.Nullable;

/**
 * How children turn up. A rough block is there one dusk, near where a player first slept or put a dark torch, and at dawn somebody's asleep in it.
 * Two more come when there are enough kinds of thing to play on. Nobody's ever seen to arrive, except by whoever has asked that nothing
 * moves behind them: those come where they can be watched.
 */
public final class Arrival {
    private Arrival() {}

    static final int DUSK = 12000, DAWN = 23000, DAY = 24000;
    /** Blocks: how near the block stands, and then how far it may if there's no room, and how near whoever it's for has to be for any of it. */
    private static final int LEAST = 3, NEAR = 6, FURTHER = 12, FURTHEST = 24, ABOUT = 48;
    /** Ticks into the dusk that it looks further. */
    private static final int WIDENS = 600;
    /** Degrees each way that a player can see. */
    private static final double SEES = 62;
    /** Ticks between one look for a place and the next. */
    private static final int EVERY = 100;
    /** How many kinds of plaything bring the second child, and the third. */
    static final int SECOND = 3, THIRD = 5;

    // ---- What brings the first ----

    static void slept(PlayerSetSpawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && e.getNewSpawn() != null && !e.isForced() && e.getSpawnLevel() == Level.OVERWORLD) begins(p, Vec3.atBottomCenterOf(e.getNewSpawn()));
    }

    static void placed(BlockEvent.EntityPlaceEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.level().dimension() == Level.OVERWORLD && (e.getPlacedBlock().getBlock() instanceof DarkTorchBlock || e.getPlacedBlock().getBlock() instanceof DarkWallTorchBlock)) begins(p, Vec3.atBottomCenterOf(e.getPos()));
    }

    static void begins(ServerPlayer p, Vec3 at) {
        Keeper k = Keeper.of(p);
        if (k.near().isEmpty() && !k.came()) k.near(new Life.Spot(Level.OVERWORLD, at)).to(p);
    }

    static void tick(ServerPlayer p) {
        if (p.tickCount % EVERY != 0 || p.isSpectator() || p.level().dimension() != Level.OVERWORLD) return;
        long time = Math.floorMod(p.level().getOverworldClockTime(), (long) DAY);
        first(p, time);
        if (p.tickCount % (2 * EVERY) == 0) later(p);
    }

    static boolean day(Level level) {
        long time = Math.floorMod(level.getOverworldClockTime(), (long) DAY);
        return time < DUSK || time >= DAWN;
    }

    /** At dusk, the block. */
    static @Nullable Life first(ServerPlayer p, long time) {
        Keeper k = Keeper.of(p);
        if (k.came() || k.near().isEmpty() || time < DUSK || time >= DAWN) return null;
        ServerLevel level = p.level();
        Vec3 by = k.near().get().at();
        if (p.position().distanceTo(by) > ABOUT) return null;
        Vec3 at = place(level, p, by, LEAST, NEAR, v -> clear(level, by.add(0, 1.2, 0), v.add(0, 0.5, 0)) && !seen(level, v));
        if (at == null && time >= DUSK + WIDENS) at = place(level, p, by, LEAST, FURTHER, v -> !seen(level, v));
        if (at == null && time >= DUSK + 2 * WIDENS) at = place(level, p, by, LEAST, FURTHEST, v -> level.canSeeSky(BlockPos.containing(v)) && !seen(level, v));
        if (at == null) return null;
        k.arrived().to(p);
        Life l = comes(level, p, at, by, 2);
        l.slate = true;
        Lives.of(level.getServer()).look(l);
        return l;
    }

    private static Life comes(ServerLevel level, ServerPlayer p, Vec3 at, Vec3 toward, int asleep) {
        Vec3 way = toward.subtract(at);
        return Lives.of(level.getServer()).found(level, at, Direction.getApproximateNearest(way.x, 0, way.z), p.getUUID(), false, asleep);
    }

    /** Somewhere flat and bare to put a block down, that far from a place, that the player could build on; in no order. */
    private static @Nullable Vec3 place(ServerLevel level, ServerPlayer p, Vec3 by, int least, int most, Predicate<Vec3> allowed) {
        Hops.Tops tops = new Hops.Tops(level, Mth.floor(by.y) - 6, Mth.floor(by.y) + 6);
        List<Vec3> all = new ArrayList<>();
        int x0 = Mth.floor(by.x), z0 = Mth.floor(by.z);
        for (int x = x0 - most; x <= x0 + most; x++) for (int z = z0 - most; z <= z0 + most; z++) {
            double far = Math.hypot(x - x0, z - z0);
            if (far >= least && far <= most && level.isLoaded(new BlockPos(x, Mth.floor(by.y), z))) all.addAll(tops.in(x, z));
        }
        Collections.shuffle(all, new java.util.Random(level.getRandom().nextLong()));
        for (Vec3 v : all) {
            BlockPos at = BlockPos.containing(v);
            if (v.y == Math.floor(v.y) && level.getBlockState(at).canBeReplaced() && level.getFluidState(at).isEmpty() && !(level.getBlockState(at.below()).getBlock() instanceof Plinth) && DarknessField.of(level).at(at) == 0
                    && Hops.stands(level, v) && Claims.mayTake(level, at, p.getUUID()) && allowed.test(v)) return v;
        }
        return null;
    }

    // ---- Being looked at ----

    private static boolean clear(Level level, Vec3 from, Vec3 to) {
        return level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    /** Whether anybody has it in sight. */
    static boolean seen(ServerLevel level, Vec3 at) {
        return level.players().stream().anyMatch(p -> !p.isSpectator() && p.position().distanceTo(at) < 2 * ABOUT && sees(p, at));
    }

    /** In front of them, with nothing between. */
    static boolean sees(Player p, Vec3 at) {
        Vec3 mid = at.add(0, 0.6, 0), way = mid.subtract(p.getEyePosition());
        if (way.lengthSqr() < 1) return true;
        return Math.toDegrees(Math.acos(Mth.clamp(way.normalize().dot(p.getLookAngle()), -1, 1))) <= SEES && clear(p.level(), p.getEyePosition(), mid);
    }

    // ---- The second and third ----

    static @Nullable Life later(ServerPlayer p) {
        ServerLevel level = p.level();
        Lives lives = Lives.of(level.getServer());
        List<Life> has = lives.ofOwner(p.getUUID());
        // One at a time: whoever came last has to be up and about first.
        if (has.isEmpty() || has.size() > 2 || has.stream().anyMatch(l -> !l.freed) || !lives.inYard(p.getUUID(), level, p.blockPosition())) return null;
        Life.Spot yard = lives.yard(p.getUUID());
        if (kinds(level, yard.at()).size() < (has.size() == 1 ? SECOND : THIRD)) return null;
        boolean watched = Keeper.of(p).still();
        Vec3 at = place(level, p, yard.at(), Lives.YARD - 5, Lives.YARD, v -> Lives.inYard(yard, level, BlockPos.containing(v)) && (watched ? sees(p, v) : !seen(level, v)));
        if (at == null) return null;
        Life l = comes(level, p, at, yard.at(), watched ? 0 : 1);
        YardChild c = lives.body(l);
        if (watched && c != null) c.play(level, YardChild.Play.WANDER);
        return l;
    }

    /** What there is to play on. */
    enum Kind {SLIDE, GATE, PERCH, POND, SAND, HIDING, CLIMB, BELL, FLOWERS}

    static Set<Kind> kinds(ServerLevel level, Vec3 yard) {
        Set<Kind> all = EnumSet.noneOf(Kind.class);
        Playthings found = Playthings.round(level, yard);
        if (!found.slides().isEmpty()) all.add(Kind.SLIDE);
        if (found.perches().stream().anyMatch(p -> !(level.getBlockState(BlockPos.containing(p.top().add(0, -0.1, 0))).getBlock() instanceof Plinth))) all.add(Kind.PERCH);
        if (!Gate.round(level, yard, Playthings.REACH - 2).isEmpty()) all.add(Kind.GATE);
        BlockPos mid = BlockPos.containing(yard);
        int sand = 0, flowers = 0;
        for (BlockPos p : BlockPos.betweenClosed(mid.offset(-Lives.YARD, -Lives.BELOW, -Lives.YARD), mid.offset(Lives.YARD, Lives.ABOVE, Lives.YARD))) {
            BlockState s = level.getBlockState(p);
            if (s.isAir()) continue;
            if (s.getBlock() instanceof BellBlock) all.add(Kind.BELL);
            else if ((s.getBlock() instanceof LadderBlock || s.getBlock() instanceof ScaffoldingBlock) && level.getBlockState(p.above()).is(s.getBlock())) all.add(Kind.CLIMB);
            else if (s.is(BlockTags.SAND) && level.getBlockState(p.above()).isAir() && ++sand >= 4) all.add(Kind.SAND);
            else if (s.is(BlockTags.FLOWERS) && ++flowers >= 3) all.add(Kind.FLOWERS);
            else if (still(level, p) && still(level, p.east()) && still(level, p.south()) && still(level, p.east().south())) all.add(Kind.POND);
        }
        return all;
    }

    private static boolean still(Level level, BlockPos p) {
        return level.getFluidState(p).is(net.minecraft.tags.FluidTags.WATER) && level.getFluidState(p).isSource() && level.getBlockState(p.above()).isAir();
    }
}
