package darktorch.abyss;

import darktorch.abyss.mob.NetzachMobs;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The door of one of Hod's vaults. It opens for a slip out of a genizah, once and for good, and some of what glitters behind it isn't gold. */
public final class VaultDoorBlock extends Block {
    /** Whether this is the part with the slot in it. */
    public static final BooleanProperty SLOT = BooleanProperty.create("slot");
    /** The most of a door there can be, how many places inside are tried for something false, and how many false things there are at most. */
    private static final int WHOLE = 64, TRIES = 40, FALSE = 2;

    public VaultDoorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SLOT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SLOT);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level instanceof ServerLevel s) {
            if (stack.is(AbyssBlocks.VAULT_SLIP.get())) {
                stack.consume(1, player);
                open(s, pos, hit.getDirection().getOpposite());
            } else {
                if (player instanceof ServerPlayer p) p.sendSystemMessage(Component.translatable("message.darktorch.vault"), true);
                level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.6f, 0.5f);
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** All of the door goes, and one or two lumps of what's in there turn out to have been waiting. */
    private void open(ServerLevel level, BlockPos pos, Direction in) {
        Set<BlockPos> door = new HashSet<>(Set.of(pos));
        ArrayDeque<BlockPos> next = new ArrayDeque<>(door);
        while (!next.isEmpty() && door.size() < WHOLE) {
            BlockPos at = next.poll();
            for (Direction d : Direction.values()) if (level.getBlockState(at.relative(d)).is(this) && door.add(at.relative(d))) next.add(at.relative(d));
        }
        for (BlockPos p : door) {
            Vec3 mid = Vec3.atCenterOf(p);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(p)), mid.x, mid.y, mid.z, 6, 0.4, 0.4, 0.4, 0.02);
            level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
        }
        level.playSound(null, pos, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.BLOCKS, 1.6f, 0.6f);
        level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.6f, 0.5f);
        if (in.getAxis().isVertical()) return;
        var r = level.getRandom();
        int lowest = door.stream().mapToInt(BlockPos::getY).min().orElse(pos.getY());
        for (int t = 0, made = 0, most = 1 + r.nextInt(FALSE); t < TRIES && made < most; t++) {
            BlockPos at = pos.relative(in, 3 + r.nextInt(6)).relative(in.getClockWise(), r.nextInt(7) - 3).atY(lowest);
            if (NetzachMobs.Mimic.lump(level, at, (r.nextBoolean() ? Blocks.RAW_GOLD_BLOCK : Blocks.GOLD_ORE).defaultBlockState())) made++;
        }
    }

    /** The lead round it. Nobody digs round the door. */
    public static final class Lead extends Block {
        public static final BooleanProperty LEAF = BooleanProperty.create("leaf");

        public Lead(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(LEAF, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(LEAF);
        }
    }
}
