package darktorch.relic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The Fletcher's Pattern (relics/build-entries/06-gevurah.md): crafted with, it is handed back. It alone makes three arrows:
 * Pinning closes wings for 4 seconds, Splitting becomes three in flight at half damage each, and Lamp gives true light where it
 * sticks for 15 seconds. The grid holds nine, so each recipe is the pattern, its ingredients and as many arrows as fit.
 */
public final class FletchersPattern extends RelicItem {
    public FletchersPattern(Properties properties) {
        super(properties, Grade.YETZIRAH, true);
    }

    /** Craft with it, and it stays. */
    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
        return new ItemStackTemplate(this);
    }

    public enum Kind { PINNING, SPLITTING, LAMP }

    public static final int PINS = 4 * 20, LIT = 15 * 20;
    static final float SPREAD = 7;
    static final double HALF = 1;

    public static final class Arrows extends ArrowItem {
        final Kind kind;

        public Arrows(Properties properties, Kind kind) {
            super(properties);
            this.kind = kind;
        }

        EntityType<Shaft> type() {
            return switch (kind) {
                case PINNING -> darktorch.abyss.mob.NetzachMobs.PINNING_ARROW.get();
                case SPLITTING -> darktorch.abyss.mob.NetzachMobs.SPLITTING_ARROW.get();
                case LAMP -> darktorch.abyss.mob.NetzachMobs.LAMP_ARROW.get();
            };
        }

        @Override
        public AbstractArrow createArrow(Level level, ItemStack stack, LivingEntity owner, @Nullable ItemStack weapon) {
            return new Shaft(type(), owner, level, stack.copyWithCount(1), weapon);
        }

        @Override
        public Projectile asProjectile(Level level, Position at, ItemStack stack, Direction direction) {
            Shaft s = new Shaft(type(), level);
            s.setPos(at.x(), at.y(), at.z());
            s.pickup = AbstractArrow.Pickup.ALLOWED;
            return s;
        }
    }

    /** One of the three in flight. */
    public static final class Shaft extends AbstractArrow {
        /** A Splitting arrow that has already split, or is one of the two it split into. */
        public boolean split;

        public Shaft(EntityType<? extends Shaft> type, Level level) {
            super(type, level);
        }

        Shaft(EntityType<? extends Shaft> type, LivingEntity owner, Level level, ItemStack pickup, @Nullable ItemStack weapon) {
            super(type, owner, level, pickup, weapon);
        }

        public Kind kind() {
            EntityType<?> t = getType();
            return t == darktorch.abyss.mob.NetzachMobs.PINNING_ARROW.get() ? Kind.PINNING : t == darktorch.abyss.mob.NetzachMobs.SPLITTING_ARROW.get() ? Kind.SPLITTING : Kind.LAMP;
        }

        @Override
        protected ItemStack getDefaultPickupItem() {
            return new ItemStack(switch (kind()) {
                case PINNING -> Relics.PINNING_ARROW.get();
                case SPLITTING -> Relics.SPLITTING_ARROW.get();
                case LAMP -> Relics.LAMP_ARROW.get();
            });
        }

        @Override
        public void tick() {
            super.tick();
            if (kind() == Kind.SPLITTING && !split && tickCount >= 3 && !isInGround() && level() instanceof ServerLevel level) splits(level);
            if (kind() == Kind.LAMP && level().isClientSide() && tickCount % 2 == 0) level().addParticle(net.minecraft.core.particles.ParticleTypes.WAX_ON, getX(), getY(), getZ(), 0, 0, 0);
        }

        /** Into three, each at half the harm. Only the first can be picked up again. */
        public void splits(ServerLevel level) {
            split = true;
            // An arrow's own harm is 2; the bow's power adds to each on hitting.
            setBaseDamage(HALF);
            for (float turn : new float[] {-SPREAD, SPREAD}) {
                @SuppressWarnings("unchecked")
                Shaft s = new Shaft((EntityType<? extends Shaft>) getType(), level);
                s.setOwner(getOwner());
                s.setPos(getX(), getY(), getZ());
                s.setDeltaMovement(getDeltaMovement().yRot((float) Math.toRadians(turn)));
                s.setYRot(getYRot() + turn);
                s.setXRot(getXRot());
                s.split = true;
                s.setBaseDamage(HALF);
                s.setCritArrow(isCritArrow());
                s.pickup = Pickup.CREATIVE_ONLY;
                level.addFreshEntity(s);
            }
        }

        @Override
        protected void doPostHurtEffects(LivingEntity mob) {
            super.doPostHurtEffects(mob);
            if (kind() == Kind.PINNING) Wings.close(mob, PINS);
        }

        @Override
        protected void onHitBlock(BlockHitResult hit) {
            super.onHitBlock(hit);
            if (kind() == Kind.LAMP && level() instanceof ServerLevel level) Light.put(level, blockPosition(), LIT);
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput output) {
            super.addAdditionalSaveData(output);
            output.putBoolean("split", split);
        }

        @Override
        protected void readAdditionalSaveData(ValueInput input) {
            super.readAdditionalSaveData(input);
            split = input.getBooleanOr("split", false);
        }
    }

    /** The Lamp arrow's light: true light, gone by itself. */
    public static final class Light extends Block {
        public Light(Properties properties) {
            super(properties);
        }

        public static boolean put(ServerLevel level, BlockPos pos, int ticks) {
            BlockState was = level.getBlockState(pos);
            Block light = Relics.LAMP_LIGHT.get();
            if (!was.isAir() && !was.is(light)) return false;
            if (!was.is(light)) level.setBlock(pos, light.defaultBlockState(), UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
            level.scheduleTick(pos, light, ticks);
            return true;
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
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
        }
    }
}
