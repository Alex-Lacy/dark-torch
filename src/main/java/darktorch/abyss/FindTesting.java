package darktorch.abyss;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/** For the tests: small finds built in a level that isn't the Abyss, one at a time, as the land would have them. */
public final class FindTesting {
    private FindTesting() {}

    /** Every find with a piece that isn't a block, in any of a few of its looks and turns. */
    public static List<String> pieced() {
        List<String> out = new ArrayList<>();
        for (Finds.Find f : Finds.ALL) {
            if (!FindSites.known(f.name()) || f.share() > 0) continue;
            AbyssMap.Island any = new AbyssMap.Island(f.slab(), 0, 100, 0, 16, 9, AbyssMap.Kind.FIND, false, 1);
            for (long h = 0; h < 6; h++) {
                Kit k = new Kit(new AbyssSites.Site(null, any, 0, 100, 0, h * 7919));
                FindSites.builder(f.name()).accept(k);
                if (k.pieced()) {
                    out.add(f.name());
                    break;
                }
            }
        }
        return out;
    }

    /** A hash for a find that is unturned and as it was first made; shown, it's one that shows its relic, if it can. */
    public static long hash(String name, boolean shown, long from) {
        for (long h = from + 1; ; h++) if ((int) (AbyssMap.unit(h, 61) * 4) == 0 && Kit.look(h) == 0 && (!shown || FindBreaks.shows(name, h))) return h;
    }

    /** Builds one, with its own ground at y, into whatever is there already. Its chunks should be loaded. */
    public static void build(ServerLevel level, BlockPos at, String name, long hash) {
        build(level, at, name, hash, false);
    }

    /** The same, as Da'at builds: everything put down only seems to be. */
    public static void build(ServerLevel level, BlockPos at, String name, long hash, boolean doubting) {
        int find = -1;
        for (int k = 0; k < Finds.ALL.size(); k++) if (Finds.ALL.get(k).name().equals(name)) find = k;
        if (find < 0) throw new IllegalArgumentException("No find called " + name);
        int slab = Finds.ALL.get(find).slab();
        AbyssMap map = new AbyssMap(1);
        for (int cx = at.getX() - 24 >> 4; cx <= at.getX() + 24 >> 4; cx++) for (int cz = at.getZ() - 24 >> 4; cz <= at.getZ() + 24 >> 4; cz++) {
            LevelChunk chunk = level.getChunk(cx, cz);
            var b = new AbyssGenerator.Builder(chunk, map, slab, cx << 4, cz << 4) {
                @Override
                void set(BlockPos pos, BlockState state) {
                    level.setBlock(pos, state, 2 | 16);
                }

                @Override
                void entity(CompoundTag tag) {
                    try (var trouble = new net.minecraft.util.ProblemReporter.ScopedCollector(darktorch.DarkTorchMod.LOGGER)) {
                        EntityType.loadEntityRecursive(net.minecraft.world.level.storage.TagValueInput.create(trouble, level.registryAccess(), tag), level, EntitySpawnReason.CHUNK_GENERATION, e -> {
                            level.addFreshEntity(e);
                            return e;
                        });
                    }
                }
            };
            b.doubting = doubting;
            long vx = Slabs.virtualX(at.getX()), vz = Slabs.virtualZ(at.getZ());
            AbyssMap.Island i = new AbyssMap.Island(slab, vx + 0.5, at.getY(), vz + 0.5, 16, 9, AbyssMap.Kind.FIND, false, hash);
            FindSites.build(new AbyssSites.Site(b, i, vx, at.getY(), vz, hash, 0), find, true);
        }
    }
}
