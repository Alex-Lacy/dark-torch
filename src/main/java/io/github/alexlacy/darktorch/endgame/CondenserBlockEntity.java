package io.github.alexlacy.darktorch.endgame;

import com.mojang.serialization.Codec;
import io.github.alexlacy.darktorch.DarkTorchMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

/** What an Essence Condenser has been fed so far (one stack per ingredient), kept until it condenses or is broken. */
public class CondenserBlockEntity extends BlockEntity {
    public static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DarkTorchMod.MODID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CondenserBlockEntity>> TYPE = TYPES.register("essence_condenser",
            () -> new BlockEntityType<>(CondenserBlockEntity::new, Endgame.ESSENCE_CONDENSER.get()));

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }

    private final List<ItemStack> fed = new ArrayList<>();

    public CondenserBlockEntity(BlockPos pos, BlockState state) {
        super(TYPE.get(), pos, state);
    }

    public List<ItemStack> fed() {
        return fed;
    }

    public void add(ItemStack stack) {
        fed.add(stack);
        setChanged();
    }

    public void clear() {
        fed.clear();
        setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.store("Fed", ItemStack.CODEC.listOf(), fed);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        fed.clear();
        in.read("Fed", ItemStack.CODEC.listOf()).ifPresent(fed::addAll);
    }

    /** Broken mid-recipe, it gives back what it was fed. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level == null || level.isClientSide()) return;
        for (ItemStack s : fed) {
            int left = s.getCount();
            while (left > 0) {
                int n = Math.min(left, s.getMaxStackSize());
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, s.copyWithCount(n));
                left -= n;
            }
        }
        fed.clear();
    }
}
