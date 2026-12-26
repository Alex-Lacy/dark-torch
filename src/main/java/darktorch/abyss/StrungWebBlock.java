package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A sheet of web between two of Netzach's islands (see {@link Webs}), next to impossible to see until you're nearly in it. It holds whoever
 * falls or flies into it. With your feet on something it's brushed away; hanging in it, it takes about ten seconds to cut loose. Fire takes a
 * piece out of it at once, so somebody who shoots a burning arrow down ahead of them falls through the hole.
 */
public class StrungWebBlock extends Block {
    /** How much further the fire in this piece will run, or 0 if it isn't burning. A whole web doesn't go up from one arrow. */
    public static final IntegerProperty FIRE = IntegerProperty.create("fire", 0, 9);
    /** How long it takes to break standing, and hanging in it, in ticks. For Balance, as is how far a fire runs. */
    static final int STANDING = 8, HANGING = 200, RUNS = 9;
    /** How long a piece burns before it is gone and the next has caught. */
    private static final int CATCHES = 2;
    private static final VoxelShape SHAPE = Block.box(0, 6, 0, 16, 10, 16);
    private static final Vec3 HELD = new Vec3(0.12, 0.02, 0.12);

    public StrungWebBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FIRE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FIRE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getEntityInsideCollisionShape(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return SHAPE;
    }

    // ---- Being caught ----

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity e, InsideBlockEffectApplier effects, boolean precise) {
        if (e.isOnFire() && state.getValue(FIRE) == 0 && level instanceof ServerLevel s) light(s, pos, RUNS);
        if (state.getValue(FIRE) > 0) return;
        // What lives here knows its way through.
        if (!(e instanceof Player) && !(e.getControllingPassenger() instanceof Player) || e instanceof Player p && (p.isSpectator() || p.getAbilities().flying)) return;
        Vec3 going = e.getDeltaMovement();
        if (e.isLocalInstanceAuthoritative() && going.lengthSqr() > 0.2) {
            // Fast enough to be out on the far side already, so they're brought back to where they went in.
            boolean across = going.horizontalDistanceSqr() > going.y * going.y;
            e.setPos(across ? pos.getX() + 0.5 : e.getX(), pos.getY() + 0.45 - (across ? 0.9 : 0.3), across ? pos.getZ() + 0.5 : e.getZ());
            e.setDeltaMovement(Vec3.ZERO);
            level.playSound(e instanceof Player p ? p : null, pos, SoundEvents.COBWEB_PLACE, SoundSource.BLOCKS, 1.4f, 0.6f);
        }
        e.makeStuckInBlock(state, HELD);
    }

    /** The same with a bare hand as with a sword, so that hanging in one always costs about the same. */
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return 1f / (player.onGround() ? STANDING : HANGING);
    }

    /** Cut anywhere near you, it lets go of all of you. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel s) for (BlockPos q : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) if (!q.equals(pos) && s.getBlockState(q).is(this)) s.destroyBlock(q, false, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    // ---- Fire ----

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!BrazenBowlBlock.flame(held) || state.getValue(FIRE) > 0) return super.useItemOn(held, state, level, pos, player, hand, hit);
        if (level instanceof ServerLevel s) light(s, pos, RUNS);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile shot) {
        if (shot.isOnFire() && level instanceof ServerLevel s) light(s, hit.getBlockPos(), RUNS);
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, net.minecraft.core.Direction face) {
        return 100;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, net.minecraft.core.Direction face) {
        return 60;
    }

    /** Sets a piece alight, and what's within so many pieces of it. */
    static void light(ServerLevel level, BlockPos pos, int runs) {
        BlockState s = level.getBlockState(pos);
        if (!(s.getBlock() instanceof StrungWebBlock) || s.getValue(FIRE) > 0) return;
        level.setBlock(pos, s.setValue(FIRE, Math.max(1, runs)), UPDATE_CLIENTS);
        if (runs == RUNS) level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.2f, 1.4f);
        level.scheduleTick(pos, s.getBlock(), CATCHES);
    }

    /** First it lights those round it, and then it's gone. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int runs = state.getValue(FIRE);
        if (runs == 0) return;
        if (runs > 1) for (BlockPos q : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) if (!q.equals(pos)) light(level, q.immutable(), runs - 1);
        if (random.nextInt(3) == 0) level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0.3, 0.1, 0.3, 0.01);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), UPDATE_CLIENTS);
    }
}
