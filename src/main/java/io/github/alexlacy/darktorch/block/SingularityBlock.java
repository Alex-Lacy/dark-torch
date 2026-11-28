package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Darkness Singularity: a small black orb hanging in the middle of its block that swallows the light
 * of everything round it, out to a core of {@link #core} blocks (see core.Zone). The corrupted one, made
 * when lightning strikes a singularity, is {@link #piercing}: even a full abyssal armour set can't see
 * through it.
 */
public class SingularityBlock extends Block implements DarkSource {
    private static final VoxelShape SHAPE = Block.box(4, 4, 4, 12, 12, 12);

    public final int core;
    public final boolean piercing;
    /** The micro sun: a singularity turned inside out, flooding its zone with light. */
    public final boolean sun;
    private final Block twin;

    public SingularityBlock(Block twin, int core, boolean piercing, Properties properties) {
        this(twin, core, piercing, false, properties);
    }

    public SingularityBlock(Block twin, int core, boolean piercing, boolean sun, Properties properties) {
        super(properties);
        this.sun = sun;
        this.twin = twin;
        this.core = core;
        this.piercing = piercing;
    }

    @Override
    public Block twin() {
        return twin;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
        // A wide, busy vortex: three times a level-15 source's.
        for (int i = 0; i < 3; i++) VoidMotes.vortex(level, random, 15, x, y, z);
    }
}
