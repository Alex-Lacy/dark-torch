package darktorch.garden.makeshift.life.abyss;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Countries;
import darktorch.abyss.Keepsakes;
import darktorch.abyss.Slabs;
import darktorch.fight.Lairs;
import darktorch.garden.makeshift.life.Arrivals;
import darktorch.garden.makeshift.life.Country;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Binah's shore, where somebody stands a little way off, looking at whoever has come. Never by a grave, nor where anybody weeps. */
final class Shore {
    private Shore() {}

    /** Blocks from whoever has come that it stands, and between it and any headstone. */
    private static final double LEAST = 5, MOST = 8;
    static final int GRAVES = 24;
    /** Ticks before somewhere is looked for again, when there was nowhere. */
    static final int AGAIN = 200;
    /** Degrees to either side of where they are looking that they would see it at once. */
    private static final float BEFORE = 45;
    /** How high up its three blocks somebody must see it. */
    private static final double SEEN = 1.5;
    private static final String MOTHER = "weeping_mother";

    /** For each player, the time before which nowhere is looked for again. */
    private static final Map<UUID, Long> NOT_YET = new HashMap<>();

    static void clear() {
        NOT_YET.clear();
    }

    static void look(ServerPlayer p, AbyssMap map) {
        long now = p.level().getGameTime();
        // A time from another world is long past or far off.
        long until = NOT_YET.getOrDefault(p.getUUID(), 0L);
        if (now < until && until - now <= AGAIN || !p.onGround() || !shore(map, p.position())) return;
        BlockPos at = spot(p, map);
        if (at == null || Arrivals.comes(p, Country.BINAH, Country.BINAH, at, p.position()) == null) NOT_YET.put(p.getUUID(), now + AGAIN);
        else NOT_YET.remove(p.getUUID());
    }

    static boolean shore(AbyssMap map, Vec3 at) {
        Vec3 v = Slabs.virtual(at);
        return Countries.at(map, AbyssMap.BINAH, v.x, v.y, v.z) == Countries.BINAH_SHORE;
    }

    static @Nullable BlockPos spot(ServerPlayer p, AbyssMap map) {
        ServerLevel level = p.level();
        List<BlockPos> graves = graves(level, p.blockPosition(), GRAVES + (int) MOST);
        if (graves == null) return null;
        List<AbyssMap.Island> mourned = Lands.near(map, AbyssMap.BINAH, p.position(), MOST).stream().filter(Shore::mourned).toList();
        return Arrivals.spot(level, p.blockPosition(), LEAST, MOST, q -> {
            Vec3 stands = Vec3.atBottomCenterOf(q);
            for (BlockPos g : graves) if (g.distSqr(q) <= GRAVES * GRAVES) return Arrivals.NEVER;
            for (AbyssMap.Island i : mourned) if (Lands.on(i, stands)) return Arrivals.NEVER;
            if (level.clip(new ClipContext(p.getEyePosition(), stands.add(0, SEEN, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() != HitResult.Type.MISS) return Arrivals.NEVER;
            float yaw = (float) Math.toDegrees(Math.atan2(p.getX() - stands.x, stands.z - p.getZ()));
            return Mth.degreesDifferenceAbs(yaw, p.getYRot()) > BEFORE ? Arrivals.RATHER_NOT : 0;
        });
    }

    /** Whether an island is a graveyard, or somebody weeps on it. */
    static boolean mourned(AbyssMap.Island i) {
        return i.kind() == AbyssMap.Kind.GRAVEYARD || i.kind() == AbyssMap.Kind.WEEPING || Lairs.all().stream().anyMatch(l -> l.name().equals(MOTHER) && l.has(i));
    }

    /** Every headstone in a cube round a place, or null if some of it isn't there to be asked. */
    static @Nullable List<BlockPos> graves(ServerLevel level, BlockPos round, int within) {
        List<BlockPos> found = new ArrayList<>();
        int low = Math.max(level.getMinSectionY(), SectionPos.blockToSectionCoord(round.getY() - within)), high = Math.min(level.getMaxSectionY(), SectionPos.blockToSectionCoord(round.getY() + within));
        for (int cx = round.getX() - within >> 4; cx <= round.getX() + within >> 4; cx++) for (int cz = round.getZ() - within >> 4; cz <= round.getZ() + within >> 4; cz++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
            if (chunk == null) return null;
            for (int sy = low; sy <= high; sy++) {
                LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(sy));
                if (section.hasOnlyAir() || !section.maybeHas(Shore::grave)) continue;
                for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) if (grave(section.getBlockState(x, y, z))) found.add(new BlockPos((cx << 4) + x, (sy << 4) + y, (cz << 4) + z));
            }
        }
        return found;
    }

    private static boolean grave(BlockState b) {
        return b.is(AbyssBlocks.HEADSTONE.get()) || b.is(Keepsakes.OWN_HEADSTONE.get());
    }
}
