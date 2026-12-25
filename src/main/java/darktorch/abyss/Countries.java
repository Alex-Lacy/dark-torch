package darktorch.abyss;

import static darktorch.abyss.AbyssMap.unit;

import darktorch.abyss.AbyssMap.Form;
import darktorch.abyss.AbyssMap.Kind;
import java.util.List;

/**
 * The countries of each floor: three to a floor, each many islands across, with a mix of islands, shapes and small finds of its own, and a
 * biome of its own to show it. Tiferet's follow its Hearts, Hod's its sections and Malkuth's its rivers.
 */
public enum Countries {
    KETER_DRIFTS(AbyssMap.KETER, "drifts", "PLAIN 3 BROKEN 3 DOME 2 LONG 2 RING 1 BOWL 1 CRESCENT 1 TWIN 1"),
    KETER_BRAKE(AbyssMap.KETER, "thorn_brake", "CLEFT 3 STACK 3 BROKEN 3 STEPS 2 SHELF 2 CRESCENT 1 TWIN 1 PLAIN 1"),
    KETER_SHARDS(AbyssMap.KETER, "shard_field", "BROKEN 4 CRESCENT 3 RING 2 BOWL 2 LONG 1 CLEFT 1 PLAIN 1 SHELF 1"),
    KETER_FEATHERS(AbyssMap.KETER, "feather_fall", "DOME 3 CRESCENT 3 BOWL 2 LONG 2 PLAIN 2 SHELF 1 TWIN 1 BROKEN 1"),
    KETER_COURT(AbyssMap.KETER, "court", "STEPS 4 SHELF 2 PLAIN 3 RING 2 BROKEN 2 TWIN 1 CLEFT 1"),

    CHOKMAH_STARFIELDS(AbyssMap.CHOKMAH, "starfields", "DOME 3 BOWL 3 PLAIN 2 CRESCENT 2 RING 1 TWIN 1 SHELF 1 LONG 1"),
    CHOKMAH_BURNING(AbyssMap.CHOKMAH, "burning", "STEPS 3 SHELF 3 PLAIN 2 BROKEN 2 LONG 2 STACK 1 CLEFT 1 TWIN 1"),
    CHOKMAH_WHEELYARD(AbyssMap.CHOKMAH, "wheelyard", "RING 3 BROKEN 3 CLEFT 2 CRESCENT 2 STACK 2 TWIN 1 BOWL 1 PLAIN 1"),

    BINAH_YARDS(AbyssMap.BINAH, "yards", "PLAIN 3 SHELF 3 DOME 2 STEPS 2 TWIN 1 LONG 1 BROKEN 1 CLEFT 1"),
    BINAH_SHORE(AbyssMap.BINAH, "shore", "CRESCENT 4 LONG 3 BROKEN 2 BOWL 2 PLAIN 1 TWIN 1 RING 1 SHELF 1"),
    BINAH_WEEPING(AbyssMap.BINAH, "weeping", "STACK 4 CLEFT 3 RING 2 BOWL 2 BROKEN 2 STEPS 1 PLAIN 1 CRESCENT 1"),

    CHESED_MEADOW(AbyssMap.CHESED, "meadow", "DOME 3 BOWL 3 PLAIN 2 TWIN 2 SHELF 2 CRESCENT 1 LONG 1 RING 1"),
    CHESED_ICE(AbyssMap.CHESED, "ice", "STACK 3 CLEFT 3 BROKEN 3 LONG 2 RING 1 BOWL 1 STEPS 1 PLAIN 1"),
    CHESED_KINGS_LAND(AbyssMap.CHESED, "kings_land", "STEPS 4 SHELF 3 PLAIN 2 DOME 1 CRESCENT 1 TWIN 1 RING 1 BROKEN 1"),

    GEVURAH_CINDER(AbyssMap.GEVURAH, "cinder", "BOWL 4 STACK 3 BROKEN 3 RING 2 CLEFT 2 CRESCENT 1 PLAIN 1 DOME 1"),
    GEVURAH_SWORDS(AbyssMap.GEVURAH, "swords", "PLAIN 3 LONG 3 CLEFT 3 SHELF 2 DOME 1 TWIN 1 BROKEN 1 STACK 1"),
    GEVURAH_WORKS(AbyssMap.GEVURAH, "works", "STEPS 4 SHELF 3 BOWL 2 PLAIN 2 TWIN 1 BROKEN 1 RING 1 STACK 1"),

    TIFERET_LIT(AbyssMap.TIFERET, "lit_country", "STEPS 3 DOME 3 SHELF 2 PLAIN 2 TWIN 2 RING 1 CRESCENT 1 LONG 1"),
    TIFERET_BLACK(AbyssMap.TIFERET, "black_country", "BROKEN 3 STACK 3 BOWL 3 CLEFT 1 RING 1 CRESCENT 1 SHELF 1 PLAIN 1"),
    TIFERET_OPEN(AbyssMap.TIFERET, "open_floor", "PLAIN 3 STEPS 3 DOME 3 BROKEN 2 SHELF 2 STACK 2 BOWL 1 RING 1 LONG 1"),

    NETZACH_GARDEN(AbyssMap.NETZACH, "garden", "STEPS 4 BOWL 2 DOME 2 SHELF 2 RING 2 TWIN 1 CRESCENT 1 PLAIN 1"),
    NETZACH_VINTAGE(AbyssMap.NETZACH, "vintage", "STEPS 3 DOME 3 LONG 2 SHELF 2 TWIN 1 PLAIN 1 BOWL 1 CLEFT 1"),
    NETZACH_VICTORY(AbyssMap.NETZACH, "victory", "PLAIN 3 LONG 3 CLEFT 2 STACK 2 RING 2 CRESCENT 1 SHELF 1 BROKEN 1"),

    HOD_READING(AbyssMap.HOD, "reading_wing", "PLAIN 1"),
    HOD_RECORDS(AbyssMap.HOD, "records_wing", "PLAIN 1"),
    HOD_LOST(AbyssMap.HOD, "lost_wing", "PLAIN 1"),

    YESOD_HIGH(AbyssMap.YESOD, "high", "STEPS 3 DOME 2 RING 2 CRESCENT 2 TWIN 2 STACK 2 SHELF 2 BOWL 2"),
    YESOD_LOW(AbyssMap.YESOD, "low", "BOWL 3 LONG 3 BROKEN 3 RING 2 CRESCENT 2 SHELF 1 CLEFT 1 PLAIN 1"),
    YESOD_IVORY(AbyssMap.YESOD, "ivory_country", "STEPS 3 DOME 2 RING 2 CRESCENT 2 TWIN 2 STACK 2 SHELF 2 BOWL 2"),

    MALKUTH_PLAINS(AbyssMap.MALKUTH, "black_plains", "PLAIN 1"),
    MALKUTH_DESERT(AbyssMap.MALKUTH, "russet_desert", "PLAIN 1"),
    MALKUTH_FEN(AbyssMap.MALKUTH, "olive_fen", "PLAIN 1"),
    MALKUTH_HIGHLAND(AbyssMap.MALKUTH, "citrine_highland", "PLAIN 1");

    /** How far apart the middles of countries are: a few minutes' flight. */
    private static final int WIDE = 1500;

    public final int slab;
    /** "netzach_vintage": its biome and its name. */
    public final String key;
    private final Form[] forms;

    Countries(int slab, String name, String forms) {
        this.slab = slab;
        key = AbyssMap.floorKey(slab) + "_" + name;
        List<Form> all = new java.util.ArrayList<>();
        String[] w = forms.split(" ");
        for (int k = 0; k < w.length; k += 2) for (int n = Integer.parseInt(w[k + 1]); n > 0; n--) all.add(Form.valueOf(w[k]));
        this.forms = all.toArray(new Form[0]);
    }

    private static final Countries[][] OF = new Countries[AbyssMap.FLOORS][];

    static {
        for (int s = 0; s < OF.length; s++) {
            int slab = s;
            OF[s] = java.util.Arrays.stream(values()).filter(c -> c.slab == slab).toArray(Countries[]::new);
        }
    }

    /** A floor's countries: none for Da'at, which is one place, and for the empty fall. */
    public static Countries[] of(int slab) {
        return OF[slab];
    }

    /** One of the shapes its plain islands come in. */
    Form form(long h) {
        return forms[(int) (unit(h, 301) * forms.length)];
    }

    /** What its plain islands turn into, by the lesser regions inside it: mostly the first of each pair. Null for a floor whose islands are told apart otherwise. */
    Kind[] mix(int region) {
        return switch (this) {
            case BINAH_YARDS -> region == 3 ? new Kind[] {Kind.NIGHT, Kind.TARN} : new Kind[] {Kind.NIGHT, Kind.GRAVEYARD};
            case BINAH_SHORE -> new Kind[][] {{Kind.TARN, Kind.NIGHT}, {Kind.NIGHT, Kind.TARN}, {Kind.TARN, Kind.NIGHT}, {Kind.NIGHT, Kind.TARN}}[region];
            case BINAH_WEEPING -> region < 2 ? new Kind[] {Kind.WEEPING, Kind.WEEPING} : region == 2 ? new Kind[] {Kind.WEEPING, Kind.NIGHT} : new Kind[] {Kind.NIGHT, Kind.WEEPING};
            case CHESED_MEADOW -> new Kind[][] {{Kind.LOAM, Kind.MEADOW}, {Kind.MEADOW, Kind.LOAM}, {Kind.RAIN, Kind.MEADOW}, {Kind.LOAM, Kind.RAIN}}[region];
            case CHESED_ICE -> new Kind[][] {{Kind.ICE, Kind.ICE}, {Kind.ICE, Kind.SCAR}, {Kind.ICE, Kind.THUNDER}, {Kind.SCAR, Kind.ICE}}[region];
            case CHESED_KINGS_LAND -> new Kind[][] {{Kind.LOAM, Kind.RAIN}, {Kind.RAIN, Kind.THUNDER}, {Kind.LOAM, Kind.LOAM}, {Kind.SCAR, Kind.LOAM}}[region];
            case GEVURAH_CINDER -> new Kind[][] {{Kind.CINDER, Kind.VENT}, {Kind.CINDER, Kind.SCORCHED}, {Kind.SCORCHED, Kind.CINDER}, {Kind.CINDER, Kind.VENT}}[region];
            case GEVURAH_SWORDS -> new Kind[][] {{Kind.BLADES, Kind.SCORCHED}, {Kind.SCORCHED, Kind.BLADES}, {Kind.BLADES, Kind.SCORCHED}, {Kind.SOUL, Kind.BLADES}}[region];
            case GEVURAH_WORKS -> new Kind[][] {{Kind.SCORCHED, Kind.SLAG}, {Kind.SOUL, Kind.SOUL}, {Kind.SCORCHED, Kind.SLAG}, {Kind.SOUL, Kind.SCORCHED}}[region];
            default -> null;
        };
    }

    /** The country a place is in, or null where a floor has none. The line between two of them wanders. */
    public static Countries at(AbyssMap map, int slab, double x, double y, double z) {
        if (slab < 0 || slab >= OF.length || OF[slab].length == 0) return null;
        Countries[] all = OF[slab];
        if (slab == AbyssMap.TIFERET) {
            Hearts.Heart h = map.hearts.at((long) Math.floor(x / Hearts.CELL), (long) Math.floor(z / Hearts.CELL));
            return h.distance(x, y, z) > Hearts.COUNTRY ? TIFERET_OPEN : h.alive() ? TIFERET_LIT : TIFERET_BLACK;
        }
        if (slab == AbyssMap.HOD) {
            int s = Math.clamp(HodMap.storey((int) Math.floor(y)), 0, HodMap.STOREYS - 1);
            return switch (map.hod.at(HodMap.cell((long) Math.floor(x)), s, HodMap.cell((long) Math.floor(z))).section) {
                case STACKS, LETTERS -> HOD_READING;
                case ACCOUNTS, SCROLLS -> HOD_RECORDS;
                default -> HOD_LOST;
            };
        }
        if (slab == AbyssMap.MALKUTH) return all[map.kingdom.ground(x, z).quarter().ordinal()];
        double wx = x + (AbyssMap.noise(map.seed() + 501, x / 170, z / 170) - 0.5) * 260, wz = z + (AbyssMap.noise(map.seed() + 502, x / 170, z / 170) - 0.5) * 260;
        long a = (long) Math.floor(wx / WIDE), c = (long) Math.floor(wz / WIDE);
        double best = Double.MAX_VALUE;
        Countries found = null;
        for (long i = a - 1; i <= a + 1; i++) for (long k = c - 1; k <= c + 1; k++) {
            long h = AbyssMap.mix(map.seed() ^ 0x434F554EL, i * 31 + slab, 5, k);
            double dx = (i + 0.15 + 0.7 * unit(h, 0)) * WIDE - wx, dz = (k + 0.15 + 0.7 * unit(h, 1)) * WIDE - wz, d = dx * dx + dz * dz;
            if (d < best) {
                best = d;
                // Laid out so that no country's neighbour to the side is another of the same, and a little shuffled between floors.
                found = all[(int) Math.floorMod(i + 2 * k + slab + (AbyssMap.mix(map.seed(), slab, 6, 0) & 3), (long) all.length)];
            }
        }
        return found;
    }
}
