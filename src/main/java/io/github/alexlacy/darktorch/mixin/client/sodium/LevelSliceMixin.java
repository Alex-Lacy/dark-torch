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
        DarknessField field = DarknessField.client();
        if (field == null) return light;
        int sun = layer == LightLayer.BLOCK ? field.sunAt(pos) : 0;
        if (light == 0) return sun;
        if (layer == LightLayer.SKY && !ModConfigs.absorbSkyLight()) return light;
        if (field.isEmpty()) return Math.max(light, sun);
        return Math.max(SectionDarkness.absorb(light, field.at(pos)), sun);
    }

    @ModifyReturnValue(method = "getRawBrightness", at = @At("RETURN"))
    private int darktorch$absorbRaw(int light, BlockPos pos, int skyDarken) {
        DarknessField field = DarknessField.client();
        if (field == null) return light;
        int sun = field.sunAt(pos);
        if (field.isEmpty()) return Math.max(light, sun);
        return Math.max(light == 0 ? 0 : SectionDarkness.absorb(light, field.at(pos)), sun);
    }
}
