package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import darktorch.compat.Claims;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.PistonEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/**
 * Keeps a nook shut (the Dark Room spec, section 12): only its owner and those they trust may break its glass or
 * what stands in it, and no explosion, piston or mob opens one, live or not. Its walls are anyone's to break, since a nook is not a
 * land claim. On land claimed with Dominion, whoever may break blocks there may break the glass and the things too.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class Guard {
    private Guard() {}

    /** Further than an Enderman can take a block from, in blocks from the glass. */
    private static final double ENDERMAN_REACH = 7;
    /** Further than a piston moves a block of a nook: twelve pushed, and one for the wall. */
    private static final int PISTON_REACH = 14;

    /** Whether a block is part of a registered nook, live or not: a pane, a wall, or a thing in a cell. */
    static boolean kept(ServerLevel level, BlockPos pos) {
        return !Roost.of(level.getServer()).touching(level.dimension(), pos).isEmpty() || Drinking.kept(level, pos);
    }

    /** Whether a player may break a block of this nook. */
    static boolean mayBreak(ServerPlayer p, Nook n, BlockPos pos) {
        return Hands.tends(p, n) || Claims.claimed(p.level(), pos) && Claims.mayTake(p.level(), pos, p.getUUID());
    }

    @SubscribeEvent
    static void onBreak(BreakBlockEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p)) return;
        if (theirs(p, event.getPos())) event.setCanceled(true);
    }

    /** With a wall gone a cell can be reached from outside; still nobody else puts a thing in it. */
    @SubscribeEvent
    static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getLevel() == p.level() && (theirs(p, event.getPos()) || joins(p, event.getPos(), event.getPlacedBlock()))) event.setCanceled(true);
    }

    /** Whether a place is the glass or a cell of a nook this player may do nothing to. That holds with its wall open or its lamp out, too. */
    private static boolean theirs(ServerPlayer p, BlockPos pos) {
        for (Nook n : Roost.of(p.level().getServer()).touching(p.level().dimension(), pos))
            if ((n.cells().contains(pos) || n.cells().contains(pos.relative(n.front().getOpposite()))) && !mayBreak(p, n, pos)) return true;
        return false;
    }

    /** Whether a pane would go on from the glass of a nook this player may do nothing to: a joined run is the older nook's, so anybody could take a window over that way. */
    private static boolean joins(ServerPlayer p, BlockPos pos, BlockState s) {
        if (!s.is(DimGarden.DUSK_GLASS.get())) return false;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos beside = pos.relative(d);
            for (Nook n : Roost.of(p.level().getServer()).touching(p.level().dimension(), beside))
                if (n.front().getAxis() != d.getAxis() && n.cells().contains(beside.relative(n.front().getOpposite())) && !mayBreak(p, n, beside)) return true;
        }
        return false;
    }

    @SubscribeEvent
    static void onExplode(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel level) event.getAffectedBlocks().removeIf(p -> kept(level, p));
    }

    @SubscribeEvent
    static void onPiston(PistonEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel level) || Roost.of(level.getServer()).nooks.isEmpty() || !near(level, event.getPos())) return;
        if (event.getPistonMoveType() == PistonEvent.PistonMoveType.RETRACT) {
            if (level.getBlockState(event.getPos()).is(Blocks.STICKY_PISTON) && pulls(level, event.getPos().relative(event.getDirection(), 2), event.getDirection())) event.setCanceled(true);
            return;
        }
        var moves = event.getStructureHelper();
        if (moves == null || !moves.resolve()) return;
        for (BlockPos p : moves.getToPush()) if (kept(level, p)) event.setCanceled(true);
        for (BlockPos p : moves.getToDestroy()) if (kept(level, p)) event.setCanceled(true);
    }

    /**
     * Whether a sticky piston drawing back would take a block of a nook with it, by itself or on slime. The game's own count can't be asked: the
     * piston's head still stands in the way of it when this is called.
     */
    private static boolean pulls(ServerLevel level, BlockPos first, Direction facing) {
        List<BlockPos> found = new ArrayList<>(List.of(first));
        for (int i = 0; i < found.size() && i <= PISTON_REACH; i++) {
            BlockPos p = found.get(i);
            BlockState s = level.getBlockState(p);
            if (s.isAir() || !PistonBaseBlock.isPushable(s, level, p, facing.getOpposite(), false, facing)) continue;
            if (kept(level, p)) return true;
            if (s.isStickyBlock()) for (Direction d : Direction.values()) if (!found.contains(p.relative(d)) && s.canStickTo(level.getBlockState(p.relative(d)))) found.add(p.relative(d));
        }
        return false;
    }

    /** Whether a piston could reach a nook's blocks at all; only then is it worth working out what it moves, as the game will anyway. */
    private static boolean near(ServerLevel level, BlockPos piston) {
        for (Nook n : Roost.of(level.getServer()).nooks) {
            if (n.level != level.dimension()) continue;
            BlockPos a = n.cells().getFirst(), b = n.cells().getLast();
            if (piston.getX() >= a.getX() - PISTON_REACH && piston.getX() <= b.getX() + PISTON_REACH && piston.getZ() >= a.getZ() - PISTON_REACH
                    && piston.getZ() <= b.getZ() + PISTON_REACH && Math.abs(piston.getY() - a.getY()) <= PISTON_REACH) return true;
        }
        return false;
    }

    /** An Enderman takes a block without a word about which, so near a nook it takes none. */
    @SubscribeEvent
    static void onEnderman(EntityMobGriefingEvent event) {
        if (!(event.getEntity() instanceof Enderman e) || !(e.level() instanceof ServerLevel level)) return;
        for (Nook n : Roost.of(level.getServer()).nooks)
            if (n.level == level.dimension() && n.distance(e.position()) <= ENDERMAN_REACH) event.setCanGrief(false);
    }

    @SubscribeEvent
    static void onMob(LivingDestroyBlockEvent event) {
        if (event.getEntity().level() instanceof ServerLevel level && kept(level, event.getPos())) event.setCanceled(true);
    }
}
