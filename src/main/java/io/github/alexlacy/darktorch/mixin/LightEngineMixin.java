package io.github.alexlacy.darktorch.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.alexlacy.darktorch.darkness.DarknessField;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.lighting.SkyLightEngine;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The one patch that makes darkness real: every read of block or sky light (rendering, smooth lighting,
 * mob spawning, crop growth, undead burning in daylight) goes through getLightValue, and here the
 * darkness at that spot is taken off. The light engine's own stored values and its propagation are
 * left alone, so vanilla lighting keeps working and removing a dark block restores light at once.
 */
@Mixin(LightEngine.class)
abstract class LightEngineMixin {
    @Shadow @Final protected LightChunkGetter chunkSource;

    @Unique private DarknessField darktorch$field;
    @Unique private boolean darktorch$resolved;

    @ModifyReturnValue(method = "getLightValue", at = @At("RETURN"))
    private int darktorch$absorb(int light, BlockPos pos) {
        DarknessField field = darktorch$field();
        if (field == null) return light;
        return field.light(light, (Object) this instanceof SkyLightEngine, pos);
    }

    @Unique
    private DarknessField darktorch$field() {
        if (!darktorch$resolved) {
            if (chunkSource.getLevel() instanceof Level level) darktorch$field = DarknessField.of(level);
            darktorch$resolved = true;
        }
        return darktorch$field;
    }
}
