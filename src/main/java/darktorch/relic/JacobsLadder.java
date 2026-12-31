package darktorch.relic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.InteractionResult;

/**
 * Jacob's Ladder (relics/build-entries/07-tiferet.md): used on a block, a ladder of gold light rises from it, or drops if you
 * sneak, straight, up to 48 blocks, stopping at the first thing in its way. Anyone can climb it, twice as fast as a wooden
 * ladder. It lasts a minute; its last 5 seconds flicker, and whoever is still on it when it goes falls slowly for 3 seconds.
 * Once every 2 minutes. It changes no block: it only fills air. Its glow isn't true light, so it gives none.
 */
public final class JacobsLadder extends RelicItem {
    public static final int LONG = 48, LASTS = 20 * 60, FLICKER = 20 * 5, EVERY = 20 * 120;

    public JacobsLadder(Properties properties) {
        super(properties, Grade.YETZIRAH, true);
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        Player player = c.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (!(c.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        ItemStack stack = c.getItemInHand();
        if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
        int made = raise(level, player, c.getClickedPos(), player.isShiftKeyDown() ? Direction.DOWN : Direction.UP);
        if (made == 0) return InteractionResult.FAIL;
        player.getCooldowns().addCooldown(stack, EVERY);
        RelicShow.at(level, RelicShow.Kind.LADDER, Vec3.atBottomCenterOf(c.getClickedPos()).add(0, player.isShiftKeyDown() ? 0 : 1, 0), new Vec3(0, player.isShiftKeyDown() ? -made : made, 0), 30);
        level.playSound(null, c.getClickedPos(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1f, 1.5f);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Raises (or drops) a ladder from a block, into air only. Returns how many rungs it made. */
    public static int raise(ServerLevel level, Player by, BlockPos from, Direction way) {
        BlockState rung = Relics.LIGHT_LADDER.get().defaultBlockState();
        int made = 0;
        for (int k = 1; k <= LONG; k++) {
            BlockPos at = from.relative(way, k);
            if (!level.isInWorldBounds(at) || !level.getBlockState(at).isAir() || !level.mayInteract(by, at) || !by.mayBuild()) break;
            // It never passes through a veil: the Abyss's floors end where their land does.
            if (level.dimension() == darktorch.abyss.Abyss.LEVEL && darktorch.abyss.Slabs.slabAt(at.getX(), at.getZ()) != darktorch.abyss.Slabs.slabAt(from.getX(), from.getZ())) break;
            level.setBlock(at, rung, Block.UPDATE_CLIENTS);
            level.scheduleTick(at, rung.getBlock(), LASTS - FLICKER);
            made++;
        }
        return made;
    }

    /** One rung of the ladder: no collision, climbable (by tag), gone after a minute. */
    public static final class Rung extends Block {
        public static final BooleanProperty FADING = BooleanProperty.create("fading");
        private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 16, 12);

        public Rung(Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FADING, false));
        }


        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(FADING);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (!state.getValue(FADING)) {
                level.setBlock(pos, state.setValue(FADING, true), Block.UPDATE_CLIENTS);
                level.scheduleTick(pos, this, FLICKER);
                return;
            }
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(0.5, 1, 0.5)))
                e.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false, true));
            level.removeBlock(pos, false);
        }

        /** Climbing it goes twice as fast as a wooden ladder. */
        @Override
        protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
            // A wooden ladder climbs at 0.2 a tick; a rising climber here is lifted as far again, where there's room.
            if (!pos.equals(entity.blockPosition()) || !(entity instanceof LivingEntity l) || !l.onClimbable() || entity.getDeltaMovement().y < 0.1) return;
            if (level.noCollision(entity, entity.getBoundingBox().move(0, 0.2, 0))) entity.setPos(entity.getX(), entity.getY() + 0.2, entity.getZ());
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (random.nextInt(state.getValue(FADING) ? 2 : 6) == 0)
                level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + random.nextDouble(), pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0.01, 0);
        }
    }
}
