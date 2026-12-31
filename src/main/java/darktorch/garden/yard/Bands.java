package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** The longest rally anybody has kept up with a child, in rings round the foot of her plinth (The Yard, section 10). They're only there to be seen, and are put there again whenever there's anybody to see them. */
final class Bands {
    private Bands() {}

    /** As many as there's room for. */
    static final int MOST = 12;

    private record Band(BlockPos plinth, List<GateRing> rings) {}

    private static final Map<UUID, Band> ALL = new HashMap<>();

    static void clear() {
        ALL.clear();
    }

    /** Now and then: everybody who's at home has hers, and nobody else. */
    static void tick(ServerLevel level) {
        Lives lives = Lives.of(level.getServer());
        Tricks tricks = Tricks.of(level.getServer());
        for (Life l : lives.all()) {
            YardChild c = lives.body(l);
            BlockPos plinth = l.freed && l.home != null && l.home.dimension() == level.dimension() && c != null && c.level() == level && !c.isRemoved() ? plinth(level, l.home.pos()) : null;
            int best = plinth == null ? 0 : Math.min(MOST, tricks.best(l.id));
            Band had = ALL.get(l.id);
            if (had != null && had.rings.stream().noneMatch(r -> r.level() == level)) {
                if (best == 0) continue;
            } else if (had != null && had.rings.size() == best && had.plinth.equals(plinth) && had.rings.stream().noneMatch(GateRing::isRemoved)) continue;
            if (had != null) {
                had.rings.forEach(GateRing::discard);
                ALL.remove(l.id);
            }
            if (best == 0) continue;
            List<GateRing> rings = new ArrayList<>();
            for (int i = 0; i < best; i++) rings.add(GateRing.round(level, Vec3.atBottomCenterOf(plinth), i));
            ALL.put(l.id, new Band(plinth, rings));
        }
        // Forgotten altogether.
        ALL.entrySet().removeIf(e -> {
            if (lives.get(e.getKey()) != null) return false;
            e.getValue().rings.forEach(GateRing::discard);
            return true;
        });
    }

    private static @org.jspecify.annotations.Nullable BlockPos plinth(ServerLevel level, BlockPos home) {
        for (BlockPos p : List.of(home, home.below())) if (level.isLoaded(p) && level.getBlockState(p).getBlock() instanceof Plinth) return p;
        return null;
    }

    static int rings(UUID child) {
        Band b = ALL.get(child);
        return b == null ? 0 : b.rings.size();
    }
}
