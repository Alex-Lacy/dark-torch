package darktorch.mixin;

import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The game finds how high the land stands by reading every block of a column from the top. The Abyss is four thousand blocks of mostly
 * nothing, and that took a quarter of the time a chunk is made in; here the empty sections are stepped over. What it finds is the same.
 */
@Mixin(Heightmap.class)
abstract class HeightmapMixin {
    @Shadow @Final private Predicate<BlockState> isOpaque;

    @Shadow
    protected abstract void setHeight(int x, int z, int height);

    @Inject(method = "primeHeightmaps", at = @At("HEAD"), cancellable = true)
    private static void darktorch$overNothing(ChunkAccess chunk, Set<Heightmap.Types> types, CallbackInfo info) {
        if (chunk.getHeight() < 1024) return;
        info.cancel();
        LevelChunkSection[] sections = chunk.getSections();
        for (Heightmap.Types type : types) {
            HeightmapMixin map = (HeightmapMixin) (Object) chunk.getOrCreateHeightmapUnprimed(type);
            boolean[] found = new boolean[256];
            int left = 256;
            for (int n = sections.length - 1; n >= 0 && left > 0; n--) {
                if (sections[n].hasOnlyAir()) continue;
                int bottom = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(n));
                for (int at = 0; at < 256; at++) {
                    if (found[at]) continue;
                    for (int y = 15; y >= 0; y--) if (map.isOpaque.test(sections[n].getBlockState(at & 15, y, at >> 4))) {
                        map.setHeight(at & 15, at >> 4, bottom + y + 1);
                        found[at] = true;
                        left--;
                        break;
                    }
                }
            }
        }
    }
}
