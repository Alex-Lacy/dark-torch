package darktorch.relic;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Moon;
import darktorch.abyss.Reefs;
import darktorch.abyss.Slabs;
import darktorch.abyss.Yesod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Brazen Vessel as it's found: stopped with lead, in the middle of the standing stones on some of Yesod's low islands. While nobody has the
 * Vessel every one of them holds it, and while somebody does they all lie open. Each time it's found, the next will be on other islands.
 */
public final class SealedJar extends Block {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    /** How many of the rings of stones have one. */
    private static final double SHARE = 0.35;
    private static final int REACH = 90;
    private static final VoxelShape SHUT = Block.box(3, 0, 3, 13, 14, 13), BROKEN = Block.box(3, 0, 3, 13, 3, 13);

    public SealedJar(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? BROKEN : SHUT;
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity entity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, entity, tool);
        if (!state.getValue(OPEN)) opened(level, player, pos);
    }

    /** The seal's broken. What was shut in it comes out, and the jar's theirs. */
    private void opened(ServerLevel level, ServerPlayer by, BlockPos pos) {
        level.setBlock(pos, defaultBlockState().setValue(OPEN, true), 3);
        if (!RelicRegister.of(level).claim(Relics.BRAZEN_VESSEL.get())) {
            by.sendOverlayMessage(Component.translatable("message.darktorch.vessel.gone"));
            return;
        }
        Captives.of(level.getServer()).found();
        Block.popResource(level, pos, RelicRegister.of(level).again(Relics.BRAZEN_VESSEL.get()));
        Vec3 at = Vec3.atBottomCenterOf(pos).add(0, 1.2, 0);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 50, 0.3, 0.5, 0.3, 0.06);
        level.playSound(null, pos, SoundEvents.COPPER_BREAK, SoundSource.BLOCKS, 1.4f, 0.5f);
        level.playSound(null, pos, SoundEvents.VEX_CHARGE, SoundSource.HOSTILE, 1.4f, 0.6f);
        if (EntityTypes.VEX.create(level, EntitySpawnReason.TRIGGERED) instanceof net.minecraft.world.entity.monster.Vex v) {
            v.snapTo(at.x, at.y, at.z, level.getRandom().nextFloat() * 360, 0);
            v.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.TRIGGERED, null);
            v.setCustomName(Component.translatable("entity.darktorch.shut_in"));
            v.setBoundOrigin(pos.above());
            v.setLimitedLife(20 * 90);
            v.setTarget(by);
            level.addFreshEntity(v);
        }
    }

    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL || level.getGameTime() % 20 != 7) return;
        for (ServerPlayer p : level.players()) {
            if (Slabs.slabAt(p.getBlockX(), p.getBlockZ()) != AbyssMap.YESOD || !Reefs.low(p.getY() - 60)) continue;
            Vec3 v = Slabs.virtual(p.position());
            for (Reefs.Reef r : jars(level, v.x, v.z, REACH)) {
                BlockPos at = r.at().offset((int) Slabs.realX(AbyssMap.YESOD, 0), 0, (int) Slabs.realZ(AbyssMap.YESOD, 0));
                if (level.isPositionEntityTicking(at)) stands(level, at);
            }
        }
    }

    /** Those there are now, near a place on the map. */
    public static java.util.List<Reefs.Reef> jars(ServerLevel level, double x, double z, double within) {
        return Reefs.stones(AbyssLight.map(level), x, z, within, SHARE, Captives.of(level.getServer()).times());
    }

    /** Puts one here if there should be one, shut or open as it should be. The brass can be seen a long way through the mist. */
    public static void stands(ServerLevel level, BlockPos at) {
        BlockState is = level.getBlockState(at);
        boolean out = RelicRegister.of(level).isOut(Relics.BRAZEN_VESSEL.get());
        if (is.isAir() && !level.getBlockState(at.below()).isAir() || is.is(Relics.SEALED_JAR.get()) && is.getValue(OPEN) != out) level.setBlock(at, Relics.SEALED_JAR.get().defaultBlockState().setValue(OPEN, out), 3);
        if (out || !level.getBlockState(at).is(Relics.SEALED_JAR.get())) return;
        // Under the mist nobody would see it, so it glints on the top of the mist as well.
        double over = Moon.tide(Yesod.time(level)) + 1;
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(at.getX() + 0.5, p.getY(), at.getZ() + 0.5) < REACH * REACH) {
            level.sendParticles(p, ParticleTypes.END_ROD, true, true, at.getX() + 0.5, at.getY() + 1.1, at.getZ() + 0.5, 1, 0.15, 0.1, 0.15, 0.005);
            if (over > at.getY() + 1) level.sendParticles(p, ParticleTypes.END_ROD, true, true, at.getX() + 0.5, over, at.getZ() + 0.5, 3, 0.4, 0.5, 0.4, 0.01);
        }
    }
}
