package darktorch.abyss;

import darktorch.DarkTorchMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A piece of a great sword: any of the eight half-size corners of a block, so one can be thick in the middle, thin at the edge and lean any way.
 * Brushing an edge cuts, and coming down on a point is much worse. The guard and grip are built the same way and are safe to touch.
 */
public class BladeBlock extends Block {
    /** The corners, by number: 1 is east, 2 is up, 4 is south. */
    public static final BooleanProperty[] CORNERS = new BooleanProperty[8];
    /** Which way the flat of the blade faces. The other sides are its edges, and shine. */
    public static final EnumProperty<Direction.Axis> FLAT = EnumProperty.create("flat", Direction.Axis.class);
    private static final VoxelShape[] SHAPES = new VoxelShape[256];
    private static final ResourceKey<DamageType> BLADES = ResourceKey.create(Registries.DAMAGE_TYPE, DarkTorchMod.id("blades"));
    static final float CUT = 1, PIERCE = 6;
    /** A piece with no more corners than this and nothing above it is a point. */
    private static final int POINT = 3;

    static {
        for (int k = 0; k < 8; k++) CORNERS[k] = BooleanProperty.create(((k & 2) > 0 ? "upper_" : "lower_") + ((k & 4) > 0 ? "south" : "north") + ((k & 1) > 0 ? "east" : "west"));
        for (int mask = 0; mask < 256; mask++) {
            VoxelShape s = Shapes.empty();
            for (int k = 0; k < 8; k++) {
                int x = (k & 1) * 8, y = (k >> 1 & 1) * 8, z = (k >> 2) * 8;
                if ((mask >> k & 1) > 0) s = Shapes.or(s, Block.box(x, y, z, x + 8, y + 8, z + 8));
            }
            SHAPES[mask] = s;
        }
    }

    private final boolean sharp;

    public BladeBlock(Properties properties, boolean sharp) {
        super(properties);
        this.sharp = sharp;
        registerDefaultState(of(stateDefinition.any().setValue(FLAT, Direction.Axis.Z), 0b0000_1111));
    }

    public boolean sharp() {
        return sharp;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CORNERS).add(FLAT);
    }

    /** The piece with these corners, one bit each. */
    public static BlockState of(BlockState blade, int mask) {
        for (int k = 0; k < 8; k++) blade = blade.setValue(CORNERS[k], (mask >> k & 1) > 0);
        return blade;
    }

    public static int mask(BlockState blade) {
        int mask = 0;
        for (int k = 0; k < 8; k++) if (blade.getValue(CORNERS[k])) mask |= 1 << k;
        return mask;
    }

    /** Set by hand it's a plate, on the side of the block you're looking towards. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return of(defaultBlockState().setValue(FLAT, context.getHorizontalDirection().getAxis()), switch (context.getHorizontalDirection()) {
            case SOUTH -> 0b1111_0000;
            case EAST -> 0b1010_1010;
            case WEST -> 0b0101_0101;
            default -> 0b0000_1111;
        });
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[mask(state)];
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        if (!sharp || !(level instanceof ServerLevel s) || !(entity instanceof LivingEntity e) || e instanceof Enemy) return;
        if (!Shapes.joinIsNotEmpty(SHAPES[mask(state)].move(pos), Shapes.create(e.getBoundingBox().inflate(0.06)), BooleanOp.AND)) return;
        // Only moving against an edge cuts you. Standing still beside one is safe.
        Vec3 moved = e.isClientAuthoritative() ? e.getKnownMovement() : e.oldPosition().subtract(e.position());
        if (moved.horizontalDistanceSqr() > 1e-5) cut(s, e);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (sharp && fallDistance > 1 && Integer.bitCount(mask(state)) <= POINT && !(level.getBlockState(pos.above()).getBlock() instanceof BladeBlock) && level instanceof ServerLevel s && entity instanceof LivingEntity e && !(e instanceof Enemy)) pierce(s, e);
        super.fallOn(level, state, pos, entity, fallDistance);
    }

    static void cut(ServerLevel level, LivingEntity e) {
        e.hurtServer(level, level.damageSources().source(BLADES), CUT);
    }

    /** What the point does: three hearts, and a second stuck on it. */
    static void pierce(ServerLevel level, LivingEntity e) {
        e.hurtServer(level, level.damageSources().source(BLADES), PIERCE);
        e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20, 9, false, false, true));
    }
}
