package darktorch.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.Malkuth;
import darktorch.abyss.Slabs;
import darktorch.darkness.DarknessField;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.DataLayer;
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
    @Unique private Level darktorch$abyss;
    @Unique private boolean darktorch$resolved, darktorch$client;

    @Shadow
    public abstract int getLightValue(BlockPos pos);

    /**
     * Only when Sodium's own hooks couldn't attach (client.SodiumCheck): Sodium builds chunks from copies of these
     * arrays, which never pass through getLightValue, so on the client the copy it's handed is made from what
     * getLightValue says. Everywhere else the stored array is handed out as it is.
     */
    @ModifyReturnValue(method = "getDataLayerData", at = @At("RETURN"))
    private DataLayer darktorch$copied(DataLayer data, SectionPos section) {
        if (data == null || !DarknessField.sodiumFallback) return data;
        darktorch$field();
        if (!darktorch$client) return data;
        DataLayer out = new DataLayer();
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int x0 = section.minBlockX(), y0 = section.minBlockY(), z0 = section.minBlockZ();
        for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) out.set(x, y, z, getLightValue(at.set(x0 + x, y0 + y, z0 + z)));
        return out;
    }

    @ModifyReturnValue(method = "getLightValue", at = @At("RETURN"))
    private int darktorch$absorb(int light, BlockPos pos) {
        DarknessField field = darktorch$field();
        // In the Abyss nothing gives light but its own stars and lamps, and a micro sun. Malkuth is the other way about: there, everything that shines does.
        if (darktorch$abyss != null) {
            if ((Object) this instanceof SkyLightEngine) return 0;
            if (Malkuth.real(Slabs.slabAt(pos.getX(), pos.getZ()))) return field == null ? light : field.light(light, false, pos);
            return Math.max(AbyssLight.at(AbyssLight.map(darktorch$abyss), pos), field == null ? 0 : field.sunAt(pos));
        }
        if (field == null) return light;
        return field.light(light, (Object) this instanceof SkyLightEngine, pos);
    }

    @Unique
    private DarknessField darktorch$field() {
        if (!darktorch$resolved) {
            if (chunkSource.getLevel() instanceof Level level) {
                darktorch$client = level.isClientSide();
                darktorch$field = DarknessField.of(level);
                if (level.dimension() == Abyss.LEVEL) darktorch$abyss = level;
            }
            darktorch$resolved = true;
        }
        return darktorch$field;
    }
}
