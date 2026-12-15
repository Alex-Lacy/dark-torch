package io.github.alexlacy.darktorch.darkness;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;

/** The sky as weather sees it: open or not, without Dark Torch's darkness (see mixin.WeatherMixin). */
public final class Weather {
    private Weather() {}

    /** True if nothing but darkness stands between this spot and the sky: full stored sky light, or the heightmap where none is stored. */
    public static boolean openSky(Level level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) return false;
        var layer = level.getLightEngine().getLayerListener(LightLayer.SKY).getDataLayerData(SectionPos.of(pos));
        if (layer != null) return layer.get(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15) >= 15;
        return pos.getY() >= level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY();
    }
}
