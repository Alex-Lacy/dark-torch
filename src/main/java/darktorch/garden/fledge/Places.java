package darktorch.garden.fledge;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Paradise;
import darktorch.abyss.Slabs;
import darktorch.darkness.DarknessField;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What kind of place somewhere is, to a bird: the colour a trip there gives, and what a flier learns by being let go there. */
final class Places {
    private Places() {}

    /** For the game tests, whose server has no Abyss: everywhere is this instead. */
    static @Nullable Down standIn;

    private static final Down[] FLOORS = {Down.KETER, Down.CHOKMAH, Down.BINAH, Down.DAAT, Down.CHESED, Down.GEVURAH, Down.TIFERET, Down.NETZACH, Down.HOD, Down.YESOD};

    /** A slab of the Abyss. The long fall below Yesod is Malkuth's already. Null for a slab that's no floor. */
    static @Nullable Down floor(int slab) {
        if (slab < 0 || slab > AbyssMap.MALKUTH) return null;
        return slab < FLOORS.length ? FLOORS[slab] : Down.MALKUTH;
    }

    /** The place somebody's feet are in, or null in a dimension that gives no colour. {@code dark} is how many seconds on end they have stood in darkness. */
    static @Nullable Down down(ServerLevel level, Vec3 feet, int dark) {
        if (standIn != null) return standIn;
        if (level.dimension() == Level.NETHER) return Down.EMBER;
        if (level.dimension() == Level.END) return Down.VIOLET;
        if (level.dimension() == Paradise.LEVEL) return Down.PARADISE;
        BlockPos at = BlockPos.containing(feet);
        if (level.dimension() == Abyss.LEVEL) return floor(Slabs.slabAt(at.getX(), at.getZ()));
        if (level.dimension() != Level.OVERWORLD) return null;
        if (dark >= Numbers.SOOT_SECONDS) return Down.SOOT;
        if (deep(level, at)) return Down.SLATE;
        var biome = level.getBiome(at);
        if (biome.is(BiomeTags.IS_OCEAN)) return Down.BRINE;
        return biome.value().getPrecipitationAt(at, level.getSeaLevel()) == Biome.Precipitation.SNOW ? Down.FROST : Down.DUN;
    }

    static boolean dark(ServerLevel level, Vec3 feet) {
        return DarknessField.of(level).at(BlockPos.containing(feet)) > 0;
    }

    /** Low down, with plenty of land overhead. Water isn't land. */
    private static boolean deep(ServerLevel level, BlockPos at) {
        return at.getY() < Numbers.SLATE_HEIGHT && level.getHeight(Heightmap.Types.OCEAN_FLOOR, at.getX(), at.getZ()) - 1 - at.getY() >= Numbers.SLATE_COVER;
    }

    /** What a flier learns by being let go here, or null for nothing. {@code wet}: in water, or riding on it. */
    static @Nullable Manoeuvre teaches(ServerLevel level, Vec3 feet, boolean wet) {
        Down here = down(level, feet, 0);
        if (here == null) return null;
        for (Manoeuvre m : Manoeuvre.values()) if (m.taughtAt == here) return m;
        BlockPos at = BlockPos.containing(feet);
        if (deep(level, at)) return Manoeuvre.DROP;
        if (wet || here == Down.BRINE) return Manoeuvre.SKIM;
        return at.getY() >= Numbers.HIGH_GROUND && level.canSeeSky(at) ? Manoeuvre.STALL : null;
    }

    /** How long a bird let go here takes to get home, in ticks its owner is online. */
    static long flight(Loft loft, ServerLevel level, Vec3 from) {
        int seconds;
        if (standIn == null && loft.home != null && loft.home.dimension() == level.dimension())
            seconds = Math.max(Numbers.FLIGHT_SECONDS_LEAST, (int) (loft.middle().distanceTo(from) / Numbers.FLIGHT_BLOCKS_PER_SECOND));
        else {
            Down here = down(level, from, 0);
            seconds = seconds(here == null ? 0 : here.depth);
        }
        return seconds * 20L;
    }

    /** From another dimension: how long it is from a place that deep. Each floor of the Abyss is so much further than the last. */
    static int seconds(int depth) {
        return depth >= Down.KETER.depth ? (depth - Down.KETER.depth + 1) * Numbers.FLIGHT_SECONDS_PER_FLOOR : depth == Down.VIOLET.depth ? Numbers.FLIGHT_SECONDS_END : Numbers.FLIGHT_SECONDS_NETHER;
    }
}
