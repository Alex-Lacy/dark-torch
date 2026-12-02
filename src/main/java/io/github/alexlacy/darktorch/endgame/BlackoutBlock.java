package io.github.alexlacy.darktorch.endgame;

import io.github.alexlacy.darktorch.block.SingularityBlock;
import io.github.alexlacy.darktorch.block.VoidMotes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

/**
 * A blackout, left where one of Abaddon's Eclipse fireballs lands: an unseen point that blacks out a
 * small abyssal core round it, like an abyssal torch's, but piercing, so neither the Abyssal Halo nor a
 * full abyssal set sees through it. Nothing can touch or hold it, and it goes out by itself.
 */
public final class BlackoutBlock extends SingularityBlock {
    /** The fireballs in flight that will leave one (forgotten with them; not saved, so a reload drops them). */
    private static final java.util.Set<Projectile> MARKED = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    static void mark(Projectile ball) {
        MARKED.add(ball);
    }
    public static final int CORE = 5, LASTS = 200;

    public BlackoutBlock(Properties properties) {
        super(Blocks.GLOWSTONE, CORE, true, properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        level.scheduleTick(pos, this, LASTS);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.removeBlock(pos, false);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) VoidMotes.vortex(level, random, 8, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    /** Where a tagged fireball lands, a blackout opens in the air there (never replacing a block). */
    static void impact(ProjectileImpactEvent event) {
        Projectile ball = event.getProjectile();
        if (!(ball.level() instanceof ServerLevel level) || !MARKED.remove(ball)) return;
        HitResult hit = event.getRayTraceResult();
        BlockPos at = hit instanceof BlockHitResult b ? b.getBlockPos().relative(b.getDirection()) : BlockPos.containing(hit.getLocation());
        // With Dominion, a blackout obeys claims as Dark Torch's fires do: none opens in land the fight isn't in.
        BlockPos from = ball.getOwner() instanceof Abaddon boss && boss.sanctum() != null ? boss.sanctum() : ball.blockPosition();
        for (BlockPos p : new BlockPos[] {at, at.above()}) {
            if (level.getBlockState(p).isAir()) {
                if (!io.github.alexlacy.darktorch.compat.Claims.mayAffect(level, from, p)) return;
                level.setBlockAndUpdate(p, Endgame.BLACKOUT.get().defaultBlockState());
                return;
            }
        }
    }
}
