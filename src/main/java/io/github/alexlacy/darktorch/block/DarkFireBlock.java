package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Dark fire and abyssal fire: black flames that drink the light ordinary fire would give. They burn and
 * spread like ordinary fire (same flammability, same pace, same burn-out), climb the sides of flammable
 * blocks, and also cling to the side of any solid block. Lit with a darkness striker, or left behind by
 * a dark creeper's blast. Fire they spread is their own kind, never ordinary fire.
 */
public class DarkFireBlock extends FireBlock implements DarkSource {
    private final Block twin;

    public DarkFireBlock(Block twin, Properties properties) {
        super(properties);
        this.twin = twin;
    }

    @Override
    public Block twin() {
        return twin;
    }

    private static FireBlock vanilla() {
        return (FireBlock) Blocks.FIRE;
    }

    // ---- where it can burn ----

    /** Something to hold on to on that side: a flammable block or any solid face. */
    private static boolean holds(BlockGetter level, BlockPos pos, Direction towards) {
        BlockPos at = pos.relative(towards);
        BlockState s = level.getBlockState(at);
        return s.isFlammable(level, at, towards.getOpposite()) || s.isFaceSturdy(level, at, towards.getOpposite());
    }

    private static boolean nearFlammable(BlockGetter level, BlockPos pos) {
        for (Direction d : Direction.values()) {
            BlockPos at = pos.relative(d);
            if (level.getBlockState(at).isFlammable(level, at, d.getOpposite())) return true;
        }
        return false;
    }

    /** This fire's own state for a spot, its sides set to whatever it clings to. */
    public BlockState placement(BlockGetter level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState floor = level.getBlockState(below);
        BlockState s = defaultBlockState();
        if (floor.isFaceSturdy(level, below, Direction.UP) || floor.isFlammable(level, below, Direction.UP)) return s;
        for (Direction d : new Direction[] {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP}) {
            BooleanProperty side = PROPERTY_BY_DIRECTION.get(d);
            if (side != null) s = s.setValue(side, holds(level, pos, d));
        }
        return s;
    }

    @Override
    protected BlockState getStateForPlacement(BlockGetter level, BlockPos pos) {
        return placement(level, pos);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        for (Direction d : Direction.values()) if (holds(level, pos, d)) return true;
        return false;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        return canSurvive(state, level, pos) ? placement(level, pos).setValue(AGE, state.getValue(AGE)) : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected boolean canBurn(BlockState state) {
        return vanilla().getIgniteOdds(state) > 0;
    }

    // ---- burning and spreading, as ordinary fire does ----

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, 30 + random.nextInt(10));
        if (!level.canSpreadFireAround(pos)) return;
        if (!state.canSurvive(level, pos)) {
            level.removeBlock(pos, false);
            return;
        }
        BlockState floor = level.getBlockState(pos.below());
        boolean endless = floor.isFireSource(level, pos.below(), Direction.UP);
        int age = state.getValue(AGE);
        if (!endless && level.isRaining() && isNearRain(level, pos) && random.nextFloat() < 0.2f + age * 0.03f) {
            level.removeBlock(pos, false);
            return;
        }
        int next = Math.min(MAX_AGE, age + random.nextInt(3) / 2);
        if (next != age) {
            state = state.setValue(AGE, next);
            level.setBlock(pos, state, 260);
        }
        if (!endless) {
            if (!nearFlammable(level, pos)) {
                // Nothing to feed on: like fire on stone, it flickers a moment and goes out.
                if (age > 3) level.removeBlock(pos, false);
                return;
            }
            if (age == MAX_AGE && random.nextInt(4) == 0 && !canCatchFire(level, pos.below(), Direction.UP)) {
                level.removeBlock(pos, false);
                return;
            }
        }
        burnOut(level, pos, pos.east(), 300, random, age, Direction.WEST);
        burnOut(level, pos, pos.west(), 300, random, age, Direction.EAST);
        burnOut(level, pos, pos.below(), 250, random, age, Direction.UP);
        burnOut(level, pos, pos.above(), 250, random, age, Direction.DOWN);
        burnOut(level, pos, pos.north(), 300, random, age, Direction.SOUTH);
        burnOut(level, pos, pos.south(), 300, random, age, Direction.NORTH);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = -1; dy <= 4; dy++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    int odds = 100 + (dy > 1 ? (dy - 1) * 100 : 0);
                    at.setWithOffset(pos, dx, dy, dz);
                    int ignite = igniteOdds(level, at);
                    if (ignite <= 0) continue;
                    int chance = (ignite + 40 + level.getDifficulty().getId() * 7) / (age + 30);
                    if (chance > 0 && random.nextInt(odds) <= chance && (!level.isRaining() || !isNearRain(level, at))
                            && io.github.alexlacy.darktorch.compat.Claims.mayAffect(level, pos, at)) {
                        int spread = Math.min(MAX_AGE, age + random.nextInt(5) / 4);
                        level.setBlockAndUpdate(at, placement(level, at).setValue(AGE, spread));
                    }
                }
            }
        }
    }

    private void burnOut(Level level, BlockPos fire, BlockPos pos, int chance, RandomSource random, int age, Direction face) {
        if (!io.github.alexlacy.darktorch.compat.Claims.mayAffect(level, fire, pos)) return;
        BlockState s = level.getBlockState(pos);
        if (random.nextInt(chance) >= s.getFlammability(level, pos, face)) return;
        s.onCaughtFire(level, pos, face, null, net.minecraft.world.item.ItemStack.EMPTY);
        if (random.nextInt(age + 10) < 5 && !level.isRainingAt(pos)) {
            level.setBlockAndUpdate(pos, placement(level, pos).setValue(AGE, Math.min(MAX_AGE, age + random.nextInt(5) / 4)));
        } else {
            level.removeBlock(pos, false);
        }
    }

    private static int igniteOdds(LevelReader level, BlockPos pos) {
        if (!level.isEmptyBlock(pos)) return 0;
        int best = 0;
        for (Direction d : Direction.values()) {
            BlockPos n = pos.relative(d);
            best = Math.max(best, level.getBlockState(n).getFireSpreadSpeed(level, n, d.getOpposite()));
        }
        return best;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(24) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS,
                    0.6f + random.nextFloat() * 0.4f, 0.5f + random.nextFloat() * 0.3f, false);
        }
        for (int i = 0; i < 2; i++) {
            VoidMotes.flame(level, random, pos.getX() + random.nextDouble(), pos.getY() + 0.3 + random.nextDouble() * 0.6, pos.getZ() + random.nextDouble());
        }
        VoidMotes.drift(state, level, pos, random, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5);
    }
}
