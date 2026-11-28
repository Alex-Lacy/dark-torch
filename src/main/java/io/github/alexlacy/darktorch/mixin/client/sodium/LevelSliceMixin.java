package io.github.alexlacy.darktorch.mixin.client.sodium;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.alexlacy.darktorch.ModConfigs;
import io.github.alexlacy.darktorch.core.SectionDarkness;
import io.github.alexlacy.darktorch.darkness.DarknessField;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Sodium (and so Iris) builds chunks from its own copy of the light arrays, which never passes through
 * the light engine Dark Torch patches. Its slice is where those copies are read, so darkness is taken
 * off here as well. Only applies when Sodium is installed.
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.LevelSlice")
abstract class LevelSliceMixin {
    @ModifyReturnValue(method = "getBrightness", at = @At("RETURN"))
    private int darktorch$absorb(int light, LightLayer layer, BlockPos pos) {
        if (light == 0) return 0;
        if (layer == LightLayer.SKY && !ModConfigs.absorbSkyLight()) return light;
        DarknessField field = DarknessField.client();
        if (field == null || field.isEmpty()) return light;
        return SectionDarkness.absorb(light, field.at(pos));
    }

    @ModifyReturnValue(method = "getRawBrightness", at = @At("RETURN"))
    private int darktorch$absorbRaw(int light, BlockPos pos, int skyDarken) {
        if (light == 0) return 0;
        DarknessField field = DarknessField.client();
        if (field == null || field.isEmpty()) return light;
        return SectionDarkness.absorb(light, field.at(pos));
    }
}
