package io.github.alexlacy.darktorch.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Rain, snow and lightning ignore darkness. Vanilla asks canSeeSky (sky light 15, which darkness lowers) before
 * letting it rain on a spot, and so before letting lightning strike a rod. Here, for weather only, the open sky is
 * read without Dark Torch's darkening: the light engine's stored sky light, or the heightmap where nothing is
 * stored. Everything else (undead burning, spawning, crops) still sees the darkened sky.
 */
@Mixin(Level.class)
abstract class WeatherMixin {
    @WrapOperation(method = "precipitationAt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;canSeeSky(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean darktorch$openSky(Level level, BlockPos pos, Operation<Boolean> original) {
        if (original.call(level, pos)) return true;
        return darktorch$undarkenedSky(level, pos);
    }

    @Unique
    private static boolean darktorch$undarkenedSky(Level level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) return false;
        var layer = level.getLightEngine().getLayerListener(LightLayer.SKY).getDataLayerData(SectionPos.of(pos));
        if (layer != null) return layer.get(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15) >= 15;
        return pos.getY() >= level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY();
    }
}
