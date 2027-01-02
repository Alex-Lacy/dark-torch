package darktorch.alchemy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** The light round somebody who is Shining. True light, that goes where they go, as the carried light of Malkuth does, and goes out by itself if they're gone. */
public final class ShiningBlock extends Block {
    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 1, 15);
    private static final int[] LEVELS = {9, 12, 15};
    private static final int LOOK = 10;
    private static final Map<UUID, GlobalPos> AT = new HashMap<>();

    ShiningBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIGHT, 15));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIGHT);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState was, boolean moved) {
        level.scheduleTick(pos, this, LOOK);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (carriedHere(level, pos)) level.scheduleTick(pos, this, LOOK);
        else level.removeBlock(pos, false);
    }

    private static boolean shines(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && p.hasEffect(AlchemyEffects.SHINING);
    }

    private static boolean carriedHere(ServerLevel level, BlockPos pos) {
        GlobalPos here = GlobalPos.of(level.dimension(), pos);
        for (ServerPlayer p : level.players()) if (here.equals(AT.get(p.getUUID())) && shines(p) && p.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) < 9) return true;
        return false;
    }

    static void carry(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        MobEffectInstance shining = p.getEffect(AlchemyEffects.SHINING);
        GlobalPos was = AT.get(p.getUUID()), now = null;
        if (shining == null && was == null) return;
        ServerLevel level = p.level();
        Block block = Alchemy.SHINING_LIGHT.get();
        if (shining != null && shines(p)) {
            BlockPos eye = BlockPos.containing(p.getEyePosition());
            BlockState light = block.defaultBlockState().setValue(LIGHT, LEVELS[Math.clamp(shining.getAmplifier(), 0, 2)]);
            for (BlockPos q : new BlockPos[] {eye, eye.above(), eye.below()}) {
                BlockState s = level.getBlockState(q);
                if (!s.isAir()) continue;
                now = GlobalPos.of(level.dimension(), q.immutable());
                if (s != light) level.setBlock(q, light, UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
                break;
            }
        }
        if (now == null) AT.remove(p.getUUID());
        else AT.put(p.getUUID(), now);
        // Put out after the new one is lit, so that there's never a moment without.
        if (was != null && !was.equals(now)) out(p, was);
    }

    private static void out(ServerPlayer p, GlobalPos at) {
        ServerLevel level = p.level().getServer().getLevel(at.dimension());
        if (level != null && level.isLoaded(at.pos()) && level.getBlockState(at.pos()).is(Alchemy.SHINING_LIGHT.get()) && !carriedHere(level, at.pos())) level.setBlock(at.pos(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
    }

    static void left(PlayerEvent.PlayerLoggedOutEvent event) {
        GlobalPos was = AT.remove(event.getEntity().getUUID());
        if (was != null && event.getEntity() instanceof ServerPlayer p) out(p, was);
    }

    static void forgetWorld() {
        AT.clear();
    }
}
