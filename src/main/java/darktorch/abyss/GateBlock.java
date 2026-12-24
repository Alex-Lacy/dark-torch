package darktorch.abyss;

import darktorch.ModBlocks;
import darktorch.endgame.Endgame;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * The way into the Abyss: a ring of crying obsidian laid flat on the ground like a fallen halo, with nothing inside it.
 * An Angel Core set in its middle and struck with abyssal fire opens the whole of it, and you fall in.
 */
public class GateBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 12, 16);

    public GateBlock(Properties properties) {
        super(properties);
    }

    // ---- The ring ----

    /** Which part of the ring a block is, by how far it lies from the middle: 1 the stone, 0 the opening, -1 neither. */
    static int part(int dx, int dz) {
        int a = Math.abs(dx), b = Math.abs(dz);
        if (Math.max(a, b) == 3 && Math.min(a, b) <= 1 || a == 2 && b == 2) return 1;
        return Math.max(a, b) <= 2 ? 0 : -1;
    }

    /** How many stones of a ring round this middle are in place, out of 16. */
    static int stones(BlockGetter level, BlockPos middle) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(middle.offset(-3, 0, -3), middle.offset(3, 0, 3)))
            if (part(p.getX() - middle.getX(), p.getZ() - middle.getZ()) == 1 && level.getBlockState(p).is(Blocks.CRYING_OBSIDIAN)) n++;
        return n;
    }

    private static boolean empty(BlockGetter level, BlockPos middle) {
        for (BlockPos p : BlockPos.betweenClosed(middle.offset(-2, 0, -2), middle.offset(2, 0, 2))) {
            BlockState s = level.getBlockState(p);
            if (part(p.getX() - middle.getX(), p.getZ() - middle.getZ()) == 0 && !s.is(AbyssBlocks.SET_CORE.get()) && (!s.canBeReplaced() || !s.getFluidState().isEmpty())) return false;
        }
        return true;
    }

    /** An Angel Core used on the ground inside a ring is set in its middle, and a striker used there lights it. Anywhere else they do what they always did. */
    static void use(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        ItemStack stack = event.getItemStack();
        if (level.dimension() == Abyss.LEVEL) return;
        Player player = event.getEntity();
        // A strike anywhere inside the ring finds the core, so it needn't be aimed at so small a thing.
        if (stack.is(ModBlocks.ABYSSAL_STRIKER.get())) {
            BlockPos hit = level.getBlockState(event.getPos()).is(AbyssBlocks.SET_CORE.get()) ? event.getPos() : event.getPos().relative(event.getFace());
            for (BlockPos p : BlockPos.betweenClosed(hit.offset(-2, 0, -2), hit.offset(2, 0, 2)))
                if (level.getBlockState(p).is(AbyssBlocks.SET_CORE.get()) && part(hit.getX() - p.getX(), hit.getZ() - p.getZ()) == 0) {
                    event.setCanceled(true);
                    event.setCancellationResult(SetCore.strike(level, p.immutable(), player, stack, event.getHand()));
                    return;
                }
            return;
        }
        if (!stack.is(Endgame.ANGEL_CORE.get())) return;
        BlockPos at = event.getPos().relative(event.getFace());
        BlockPos middle = null;
        int most = 0;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-3, 0, -3), at.offset(3, 0, 3))) {
            int n = stones(level, p);
            if (n > most) {
                most = n;
                middle = p.immutable();
            }
        }
        // Not near anything that looks like a ring: leave the click alone.
        if (most < 6) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
        if (most < 16 || !empty(level, middle)) {
            if (player instanceof ServerPlayer p) p.sendSystemMessage(Component.translatable(most < 16 ? "message.darktorch.abyss.ring_broken" : "message.darktorch.abyss.ring_filled"), true);
            return;
        }
        if (part(at.getX() - middle.getX(), at.getZ() - middle.getZ()) != 0 || !level.getBlockState(middle).canBeReplaced() || !level.mayInteract(player, middle) || !player.mayUseItemAt(middle, Direction.UP, stack)) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (level.isClientSide()) return;
        level.setBlock(middle, AbyssBlocks.SET_CORE.get().defaultBlockState(), 3);
        level.playSound(null, middle, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1, 0.7f);
        stack.consume(1, player);
    }

    // ---- The opening ----

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity e, InsideBlockEffectApplier effects, boolean precise) {
        if (!(level instanceof ServerLevel server) || !(e instanceof ServerPlayer p) || p.isSpectator() || p.isPassenger() || !p.isAlive() || p.isOnPortalCooldown() || p.getY() > pos.getY() + 0.6) return;
        BlockPos middle = middle(level, pos);
        if (middle == null) return;
        p.setPortalCooldown();
        // Not from inside the player's own movement: the move would carry on in the wrong world.
        server.getServer().schedule(server.getServer().wrapRunnable(() -> {
            if (p.isAlive() && p.level() == server) AbyssGates.of(server).enter(p, middle);
        }));
    }

    static BlockPos middle(BlockGetter level, BlockPos pos) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-2, 0, -2), pos.offset(2, 0, 2)))
            if (part(pos.getX() - p.getX(), pos.getZ() - p.getZ()) == 0 && stones(level, p) == 16) return p.immutable();
        return null;
    }

    /** Somewhere to stand by a gate, looking for solid ground close round it. */
    static Vec3 beside(ServerLevel level, BlockPos middle) {
        for (int up = 1; up >= -2; up--)
            for (int r = 3; r <= 5; r++)
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    BlockPos p = middle.relative(d, r).above(up);
                    if (level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP) && level.getBlockState(p).getCollisionShape(level, p).isEmpty()
                            && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty() && !level.getBlockState(p).is(AbyssBlocks.GATE.get())) return Vec3.atBottomCenterOf(p);
                }
        return Vec3.atBottomCenterOf(middle.above());
    }

    /** Break the ring and what it held goes out, from the break inward. */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos other, BlockState now, RandomSource random) {
        if (side.getAxis().isHorizontal() && !now.is(this) && !now.is(Blocks.CRYING_OBSIDIAN)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, level, ticks, pos, side, other, now, random);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-2, 0, -2), pos.offset(2, 0, 2))) AbyssGates.of(level).close(level, p);
        super.affectNeighborsAfterRemoval(state, level, pos, moved);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Opening(pos, state);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(5) == 0) level.addParticle(ParticleTypes.WHITE_ASH, pos.getX() + random.nextDouble(), pos.getY() + 1.6, pos.getZ() + random.nextDouble(), 0, -0.1, 0);
        if (random.nextInt(400) == 0) level.playLocalSound(pos, SoundEvents.SOUL_ESCAPE.value(), SoundSource.BLOCKS, 0.7f, 0.5f, false);
    }

    /** Holds nothing: it's here so the opening can be drawn. */
    public static class Opening extends BlockEntity {
        public Opening(BlockPos pos, BlockState state) {
            super(AbyssBlocks.GATE_ENTITY.get(), pos, state);
        }
    }

    // ---- The core, before it's lit ----

    /** An Angel Core set in a ring. Abyssal fire opens the gate; bare hands take the core back. */
    public static class SetCore extends Block {
        private static final VoxelShape CORE = Block.box(4, 0, 4, 12, 10, 12);

        public SetCore(Properties properties) {
            super(properties);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return CORE;
        }

        static InteractionResult strike(Level level, BlockPos pos, Player player, ItemStack stack, InteractionHand hand) {
            if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, stack)) return InteractionResult.FAIL;
            boolean whole = stones(level, pos) == 16;
            if (!whole || !empty(level, pos)) {
                if (player instanceof ServerPlayer p) p.sendSystemMessage(Component.translatable(whole ? "message.darktorch.abyss.ring_filled" : "message.darktorch.abyss.ring_broken"), true);
                return InteractionResult.FAIL;
            }
            if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
            if (!ignite(server, pos)) return InteractionResult.FAIL;
            stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
            return InteractionResult.SUCCESS_SERVER;
        }

        /** Opens the gate round a core, spending it. */
        public static boolean ignite(ServerLevel level, BlockPos middle) {
            if (!AbyssGates.of(level).open(level, middle)) return false;
            fill(level, middle);
            return true;
        }

        /** Fills a ring with the opening. */
        public static void fill(ServerLevel level, BlockPos middle) {
            BlockState gate = AbyssBlocks.GATE.get().defaultBlockState();
            // All of it first, then the neighbours, so no part of it finds itself without the rest.
            for (int pass : new int[] {2 | 16, 3})
                for (BlockPos p : BlockPos.betweenClosed(middle.offset(-2, 0, -2), middle.offset(2, 0, 2)))
                    if (part(p.getX() - middle.getX(), p.getZ() - middle.getZ()) == 0) {
                        if (pass != 3) level.setBlock(p, gate, pass);
                        else level.updateNeighborsAt(p, gate.getBlock());
                    }
            double x = middle.getX() + 0.5, y = middle.getY() + 0.8, z = middle.getZ() + 0.5;
            level.playSound(null, middle, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1, 0.6f);
            level.playSound(null, middle, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1, 0.6f);
            level.playSound(null, middle, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.BLOCKS, 1, 0.5f);
            level.sendParticles(ParticleTypes.END_ROD, x, y, z, 90, 1.4, 0.1, 1.4, 0.12);
            level.sendParticles(ParticleTypes.WHITE_ASH, x, y + 1, z, 200, 2, 1, 2, 0);
        }
    }
}
