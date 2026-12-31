package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Da'at knows the other floors: things of theirs stand on its false islands, and aren't there either. Whatever is built on one is put down as
 * the Doubt that looks most like it, which without colour is close enough.
 */
final class Doubts {
    private Doubts() {}

    /** The Doubt that passes for a block. Air for what none does. */
    static BlockState of(BlockState s) {
        Block b = s.getBlock();
        if (s.isAir() || b instanceof Unreal || b instanceof DoubtBlock || b instanceof DoubtBlock.Chest || b instanceof Eden.Wood) return s;
        if (b instanceof DoubtBlock.Sure) return s;
        String as = b instanceof StairBlock ? "brick_stairs" : b instanceof SlabBlock ? "brick_slab" : b instanceof FenceBlock || b instanceof WallBlock || b instanceof IronBarsBlock ? "fence" : b instanceof DoorBlock ? "door"
                : b instanceof ChestBlock ? "chest" : b instanceof LanternBlock ? "lantern" : b instanceof CandleBlock ? "candle" : b instanceof CarpetBlock ? "carpet" : b instanceof BedBlock ? "brick_slab"
                : s.is(net.minecraft.tags.BlockTags.LEAVES) ? "leaves" : s.is(net.minecraft.tags.BlockTags.LOGS) ? "log" : s.is(net.minecraft.tags.BlockTags.PLANKS) || s.is(net.minecraft.world.level.block.Blocks.BARREL) || s.is(net.minecraft.world.level.block.Blocks.BOOKSHELF) ? "planks"
                : b instanceof VegetationBlock ? "bush" : s.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) ? shade(s) : null;
        if (as == null) return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        BlockState out = AbyssSites.block("doubt_" + as);
        for (Property<?> p : s.getProperties()) out = same(s, out, p);
        return out;
    }

    private static <T extends Comparable<T>> BlockState same(BlockState from, BlockState to, Property<T> p) {
        return to.hasProperty(p) ? to.setValue(p, from.getValue(p)) : to;
    }

    private static String shade(BlockState s) {
        int c = s.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).col;
        int l = ((c >> 16 & 255) * 3 + (c >> 8 & 255) * 6 + (c & 255)) / 10;
        String name = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
        // Ground is ground, and only what was laid or cut has joints in it.
        boolean laid = name.contains("brick") || name.contains("polished") || name.contains("tile") || name.contains("chiseled") || name.contains("pillar");
        return l > 165 ? "pale" : l <= 88 ? "dark" : laid ? "bricks" : "stone";
    }

    /** One that has a shape to look at and none to touch. */
    interface Unreal {}

    static final class Stairs extends StairBlock implements Unreal {
        Stairs(Properties p) {
            super(net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState(), p);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }

        @Override
        protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }
    }

    static final class Slab extends SlabBlock implements Unreal {
        Slab(Properties p) {
            super(p);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }

        @Override
        protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }
    }

    static final class Fence extends FenceBlock implements Unreal {
        Fence(Properties p) {
            super(p);
        }

        @Override
        public boolean connectsTo(BlockState state, boolean sturdy, Direction side) {
            return state.is(this) || state.getBlock() instanceof DoubtBlock && !state.is(AbyssBlocks.DOUBT_BUSH.get()) && !state.is(AbyssBlocks.DOUBT_LANTERN.get());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }

        @Override
        protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }
    }

    static final class Door extends DoorBlock implements Unreal {
        Door(Properties p) {
            super(net.minecraft.world.level.block.state.properties.BlockSetType.OAK, p);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }

        @Override
        protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }

        @Override
        protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos at, BlockState beside, net.minecraft.util.RandomSource random) {
            return state;
        }
    }
}
