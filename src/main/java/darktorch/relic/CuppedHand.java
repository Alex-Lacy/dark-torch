package darktorch.relic;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Cupped Hand (relics/build-entries/03-binah.md): takes up one source of any liquid, water, lava or the Abyss's own,
 * and puts the same source back, so it never makes liquid. Its key takes or pours where you look; held, it throws the
 * handful up to 16 blocks. (The entry asks for an empty main hand; a relic key does the same and never clashes with
 * the other empty-hand relics, so it is built on the key first.)
 */
public final class CuppedHand extends RelicItem implements RelicItem.Power {
    static final double REACH = 5, THROW = 16;

    public CuppedHand(Properties properties) {
        super(properties, Grade.YETZIRAH, true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        Fluid f = held(stack);
        if (f != null) out.accept(Component.translatable("item.darktorch.cupped_hand.holds", f.defaultFluidState().createLegacyBlock().getBlock().getName()).withStyle(ChatFormatting.BLUE));
    }

    static Fluid held(ItemStack stack) {
        Identifier id = stack.get(Relics.HANDFUL.get());
        if (id == null) return null;
        Fluid f = BuiltInRegistries.FLUID.getValue(id);
        return f == Fluids.EMPTY ? null : f;
    }

    @Override
    public boolean power(ServerPlayer p, ItemStack stack) {
        return held(stack) == null ? take(p, stack) : pour(p, stack, REACH);
    }

    @Override
    public boolean hold(ServerPlayer p, ItemStack stack) {
        return held(stack) != null && pour(p, stack, THROW);
    }

    private static boolean take(ServerPlayer p, ItemStack stack) {
        ServerLevel level = p.level();
        BlockHitResult hit = level.clip(new ClipContext(p.getEyePosition(), p.getEyePosition().add(p.getLookAngle().scale(REACH)), ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, p));
        return hit.getType() == HitResult.Type.BLOCK && takeAt(p, stack, hit.getBlockPos());
    }

    /** Takes up the source at a place, if there is one and you may. */
    public static boolean takeAt(ServerPlayer p, ItemStack stack, BlockPos at) {
        ServerLevel level = p.level();
        BlockState s = level.getBlockState(at);
        if (!(s.getBlock() instanceof LiquidBlock) || !s.getFluidState().isSource() || !allowed(p, at)) return false;
        Fluid f = s.getFluidState().getType();
        level.setBlock(at, Blocks.AIR.defaultBlockState(), 11);
        stack.set(Relics.HANDFUL.get(), BuiltInRegistries.FLUID.getKey(f));
        level.playSound(null, at, f.is(net.minecraft.tags.FluidTags.LAVA) ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 0.8f, 1.3f);
        return true;
    }

    private static boolean pour(ServerPlayer p, ItemStack stack, double reach) {
        ServerLevel level = p.level();
        Fluid f = held(stack);
        Vec3 from = p.getEyePosition(), to = from.add(p.getLookAngle().scale(reach));
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        BlockPos at = hit.getType() == HitResult.Type.BLOCK ? hit.getBlockPos().relative(hit.getDirection()) : reach > REACH ? BlockPos.containing(to) : null;
        return at != null && pourAt(p, stack, at);
    }

    /** Pours the handful into a place, if it's open and you may. */
    public static boolean pourAt(ServerPlayer p, ItemStack stack, BlockPos at) {
        ServerLevel level = p.level();
        Fluid f = held(stack);
        if (f == null || !allowed(p, at)) return false;
        BlockState there = level.getBlockState(at);
        if (!there.canBeReplaced() || there.getFluidState().isSource()) return false;
        if (level.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.WATER_EVAPORATES, at) && f.is(net.minecraft.tags.FluidTags.WATER)) {
            level.playSound(null, at, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5f, 2.6f);
        } else {
            level.setBlock(at, (f instanceof FlowingFluid flowing ? flowing.getSource(false) : f.defaultFluidState()).createLegacyBlock(), 11);
            level.playSound(null, at, f.is(net.minecraft.tags.FluidTags.LAVA) ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.8f, 1.3f);
        }
        stack.remove(Relics.HANDFUL.get());
        return true;
    }

    /** Never where you may not build; it fails closed (rule 4). */
    private static boolean allowed(ServerPlayer p, BlockPos at) {
        try {
            return p.level().mayInteract(p, at) && p.mayBuild() && p.level().getWorldBorder().isWithinBounds(at);
        } catch (RuntimeException e) {
            return false;
        }
    }
}
