package darktorch.garden.makeshift.play.more;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssWeather;
import darktorch.abyss.Slabs;
import darktorch.darkness.Weather;
import darktorch.garden.makeshift.Makeshift;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** What is over a makeshift: the open sky, rain, or somebody's cloud. */
final class FamiliesOneSky {
    private FamiliesOneSky() {}

    /** Ticks between one look and the next, and how long a cloud counts once whoever has it has said so. */
    private static final int LOOKS = 20, CLOUDED = 5;
    private static final String CLOUD = "under a cloud", RAIN = "rained on";

    private record Seen(long at, boolean rains) {}

    static void underCloud(Makeshift m) {
        m.notes.put(CLOUD, m.level().getGameTime());
    }

    /** For that many ticks from now. */
    static void cloudFor(Makeshift m, int ticks) {
        m.notes.put(CLOUD, m.level().getGameTime() + ticks);
    }

    static boolean rainedOn(Makeshift m) {
        long now = m.level().getGameTime();
        if (m.notes.get(CLOUD) instanceof Long at && now - at <= CLOUDED) return true;
        if (m.notes.get(RAIN) instanceof Seen s && now - s.at < LOOKS) return s.rains;
        Seen seen = new Seen(now, rains(m));
        m.notes.put(RAIN, seen);
        return seen.rains;
    }

    /** Never oil, which also falls in the Abyss. */
    private static boolean rains(Makeshift m) {
        if (m.level().dimension() != Abyss.LEVEL) return m.level().isRainingAt(BlockPos.containing(m.position()).above());
        AbyssMap map = AbyssLight.map(m.level());
        if (map == null) return false;
        Vec3 v = Slabs.virtual(m.position());
        return wets(AbyssWeather.on(map, m.level().getGameTime(), v.x, m.getY() + 1, v.z));
    }

    static boolean wets(AbyssWeather.Rain rain) {
        return rain == AbyssWeather.Rain.DRIZZLE || rain == AbyssWeather.Rain.DOWNPOUR;
    }

    /** The sky, or anywhere at all on Chokmah, where the stars are. */
    static boolean open(Makeshift m) {
        if (m.level().dimension() == Abyss.LEVEL && Slabs.slabAt((long) Math.floor(m.getX()), (long) Math.floor(m.getZ())) == AbyssMap.CHOKMAH) return true;
        return Weather.openSky(m.level(), m.blockPosition());
    }
}
