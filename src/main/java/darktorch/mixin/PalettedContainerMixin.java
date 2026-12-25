package darktorch.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.BitStorage;
import net.minecraft.util.ZeroBitStorage;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.chunk.SingleValuePalette;
import net.minecraft.world.level.chunk.Strategy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * To save a section that is all one block, the game reads and packs its 4096 blocks one by one. A chunk of the Abyss has 256 sections, nearly
 * all of them empty, and that took most of the work of flying through it. Here one block is written down as one block. What is saved is the same.
 */
@Mixin(PalettedContainer.class)
abstract class PalettedContainerMixin<T> {
    @Shadow
    public abstract void release();

    @Inject(method = "pack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/Strategy;entryCount()I"), cancellable = true)
    private void darktorch$allOne(Strategy<T> strategy, CallbackInfoReturnable<PalettedContainerRO.PackedData<T>> info, @Local BitStorage storage, @Local(ordinal = 0) Palette<T> palette) {
        if (!(storage instanceof ZeroBitStorage) || !(palette instanceof SingleValuePalette<T>) || palette.getSize() != 1) return;
        // Going out this way skips the game's own release.
        release();
        info.setReturnValue(new PalettedContainerRO.PackedData<>(List.of(palette.valueFor(0)), Optional.empty(), 0));
    }
}
