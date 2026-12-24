package darktorch.abyss;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Ore a storm has left its charge in. Mining one piece looses the whole vein. It gives whatever the ordinary ore would. */
public class LiveOreBlock extends Block {
    public enum Kind implements StringRepresentable {
        COAL(Blocks.DEEPSLATE_COAL_ORE), IRON(Blocks.DEEPSLATE_IRON_ORE), COPPER(Blocks.DEEPSLATE_COPPER_ORE), REDSTONE(Blocks.DEEPSLATE_REDSTONE_ORE), GOLD(Blocks.DEEPSLATE_GOLD_ORE),
        LAPIS(Blocks.DEEPSLATE_LAPIS_ORE), DIAMOND(Blocks.DEEPSLATE_DIAMOND_ORE), EMERALD(Blocks.DEEPSLATE_EMERALD_ORE);

        public final Block ore;

        Kind(Block ore) {
            this.ore = ore;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final EnumProperty<Kind> KIND = EnumProperty.create("ore", Kind.class);
    /** How far from the piece you broke the charge reaches, how far apart one vein's pieces lie, and how long it holds you. */
    private static final int REACH = 5, VEIN = 7;
    private static final float DAMAGE = 6;

    public LiveOreBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(KIND, Kind.IRON));
    }

    /** The live form of an ore, or the ore itself if it hasn't one. */
    static BlockState of(BlockState ore) {
        for (Kind k : Kind.values()) if (ore.is(k.ore)) return AbyssBlocks.LIVE_ORE.get().defaultBlockState().setValue(KIND, k);
        return ore;
    }

    private static BlockState plain(BlockState state) {
        return state.getValue(KIND).ore.defaultBlockState();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(KIND);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(2) == 0) return;
        net.minecraft.core.Direction d = net.minecraft.core.Direction.getRandom(random);
        if (level.getBlockState(pos.relative(d)).isSolidRender()) return;
        for (int k = 0; k < 3; k++) {
            Vec3 at = Vec3.atCenterOf(pos).add(new Vec3(d.getUnitVec3i()).scale(0.54)).add((random.nextDouble() - 0.5) * (d.getStepX() == 0 ? 0.8 : 0), (random.nextDouble() - 0.5) * (d.getStepY() == 0 ? 0.8 : 0), (random.nextDouble() - 0.5) * (d.getStepZ() == 0 ? 0.8 : 0));
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, (random.nextDouble() - 0.5) * 0.3, (random.nextDouble() - 0.5) * 0.3, (random.nextDouble() - 0.5) * 0.3);
        }
    }

    // ---- It mines like the ore it is ----

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return plain(state).getDestroyProgress(player, level, pos);
    }

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
        return player.hasCorrectToolForDrops(plain(state));
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return plain(state).getDrops(params);
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean drops) {
        plain(state).spawnAfterBreak(level, pos, tool, drops);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockState was = super.playerWillDestroy(level, pos, state, player);
        if (level instanceof ServerLevel server && AbyssRules.canHurt(player)) discharge(server, pos);
        return was;
    }

    /** Every piece of the vein lets go at once, and after that it's only ore. A rod near enough takes it all, and the charge sets into shards. */
    public static void discharge(ServerLevel level, BlockPos pos) {
        BlockPos rod = ChesedStorms.rod(level, pos);
        Vec3 from = Vec3.atCenterOf(pos);
        List<LivingEntity> near = rod != null ? List.of() : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(REACH), e -> e.isAlive() && e.position().distanceTo(from) < REACH + 0.5);
        int pieces = 0;
        for (BlockPos q : BlockPos.betweenClosed(pos.offset(-VEIN, -VEIN, -VEIN), pos.offset(VEIN, VEIN, VEIN))) {
            if (!AbyssRules.ready(level, q)) continue;
            BlockState b = level.getBlockState(q);
            if (!(b.getBlock() instanceof LiveOreBlock)) continue;
            Vec3 at = Vec3.atCenterOf(q);
            if (pieces++ < 8) {
                if (rod != null) AbyssNet.bolt(level, at, rod.getY() + 1, Vec3.atCenterOf(rod));
                else if (!near.isEmpty()) {
                    LivingEntity e = near.get(pieces % near.size());
                    AbyssNet.bolt(level, at, e.getY() + e.getBbHeight() * 0.6, e.position());
                }
            }
            if (!q.equals(pos)) level.setBlockAndUpdate(q.immutable(), plain(b));
        }
        if (rod != null) {
            ChesedStorms.grounds(level, from, rod);
            popResource(level, pos, new ItemStack(AbyssBlocks.CHASHMAL_SHARD.get(), 1 + level.getRandom().nextInt(2)));
            return;
        }
        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_IMPACT, net.minecraft.sounds.SoundSource.BLOCKS, 1.6f, 1.3f);
        for (LivingEntity e : near) ChesedStorms.jolt(level, e, DAMAGE);
    }
}
