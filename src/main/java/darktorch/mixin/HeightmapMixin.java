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
 * nothing, and that took a quarter of the time a chunk is made in; here the empty sections are stepped over, a run of one block (mostly
 * air) is asked about once, and all the maps are made in one pass. What it finds is the same.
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
        HeightmapMixin[] maps = types.stream().map(chunk::getOrCreateHeightmapUnprimed).toArray(HeightmapMixin[]::new);
        int all = (1 << maps.length) - 1, left = 256;
        // Which of the maps have yet to find the ground of each column, and which of them the last block is ground for.
        int[] open = new int[256];
        java.util.Arrays.fill(open, all);
        BlockState last = null;
        int ground = 0;
        for (int n = sections.length - 1; n >= 0 && left > 0; n--) {
            if (sections[n].hasOnlyAir()) continue;
            int bottom = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(n));
            for (int at = 0; at < 256; at++)
                for (int y = 15; y >= 0 && open[at] != 0; y--) {
                    BlockState state = sections[n].getBlockState(at & 15, y, at >> 4);
                    if (state != last) {
                        last = state;
                        ground = 0;
                        for (int m = 0; m < maps.length; m++) if (maps[m].isOpaque.test(state)) ground |= 1 << m;
                    }
                    int here = ground & open[at];
                    if (here == 0) continue;
                    for (int m = 0; m < maps.length; m++) if ((here >> m & 1) != 0) maps[m].setHeight(at & 15, at >> 4, bottom + y + 1);
                    open[at] &= ~here;
                    if (open[at] == 0) left--;
                }
        }
    }
}
