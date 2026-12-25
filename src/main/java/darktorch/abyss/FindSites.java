package darktorch.abyss;

import darktorch.abyss.AbyssSites.Site;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Builds the small finds. Each floor's own are in a class of their own, by name. */
final class FindSites {
    private FindSites() {}

    /** Those with something put away beside them, besides the few that have a chest in the middle of what they are. */
    private static final java.util.Set<String> KEPT = java.util.Set.of("keter_toy", "keter_ash_nest", "keter_lone_door", "keter_down_bed", "keter_censer", "binah_folded_coat", "binah_left_lantern", "binah_driftwood", "binah_stone_child", "binah_spire_room",
            "chesed_ice_pilgrim", "chesed_worn_king", "chesed_iced_bell", "malkuth_machine", "malkuth_drowned_tree", "tiferet_mallet", "tiferet_drum_table", "tiferet_hung_bow", "tiferet_snare", "tiferet_ferry_rope", "tiferet_laid_ladder", "tiferet_stopped_well");

    private record Build(Consumer<Kit> build, boolean whole) {}

    private static final Map<String, Build> BUILD = new HashMap<>();
    /** What grows over a find in its second look, and what somebody leaves by it, by floor. */
    private static final Map<Integer, String[]> SINCE = new HashMap<>(Map.of(
            AbyssMap.KETER, new String[] {"ash_lichen[down=true]||pale_ash[layers=2]|pale_ash[layers=3]", "candle[candles=2]"},
            AbyssMap.CHOKMAH, new String[] {"stargrass|stargrass|comet_thistle", "candle[candles=2,lit=true]"},
            AbyssMap.BINAH, new String[] {"asphodel||moss_carpet", "black_candle[candles=2]"},
            AbyssMap.DAAT, new String[] {"dead_bush||", "candle[candles=2]"},
            AbyssMap.CHESED, new String[] {"dew_moss_carpet|short_grass|blue_orchid", "light_blue_candle[candles=2,lit=true]"},
            AbyssMap.GEVURAH, new String[] {"fire||cinders", "red_candle[candles=2,lit=true]"},
            AbyssMap.TIFERET, new String[] {"short_grass|poppy|", "yellow_candle[candles=2,lit=true]"},
            AbyssMap.NETZACH, new String[] {"dead_rose|briar|", "green_candle[candles=2]"},
            AbyssMap.MALKUTH, new String[] {"edom_thorn|edom_nettle|", "spent_torch"},
            AbyssMap.YESOD, new String[] {"short_grass|white_tulip|", "white_candle[candles=2,lit=true]"}));

    /** One that a second look may break, if it stands tall enough to. The name is its floor's and its own: "keter_toy 7" with the ground it needs is in {@link Finds}. */
    static void add(String name, Consumer<Kit> build) {
        put(name, build, false);
    }

    /** One that would make no sense broken. */
    static void whole(String name, Consumer<Kit> build) {
        put(name, build, true);
    }

    private static void put(String name, Consumer<Kit> build, boolean whole) {
        if (BUILD.put(name, new Build(build, whole)) != null) throw new IllegalStateException("Two finds called " + name);
    }

    static {
        SINCE.put(AbyssMap.HOD, new String[] {"loose_paper||", "loose_paper"});
        SINCE.put(AbyssMap.PARADISE, new String[] {"short_grass|dandelion|", "short_grass"});
        KeterFinds.all();
        ChokmahFinds.all();
        BinahFinds.all();
        DaatFinds.all();
        ChesedFinds.all();
        GevurahFinds.all();
        TiferetFinds.all();
        NetzachFinds.all();
        HodFinds.all();
        YesodFinds.all();
        MalkuthFinds.all();
        GardenFinds.all();
        Works.all();
    }

    static boolean known(String name) {
        return BUILD.containsKey(name);
    }

    /** Whether a find can be made at all: that it has a builder, and that all it's made of exists. */
    static String wrong(Finds.Find f, AbyssMap.Island any) {
        if (!known(f.name())) return f.name() + " has nobody to build it";
        try {
            BUILD.get(f.name()).build.accept(new Kit(new Site(null, any)));
            return null;
        } catch (RuntimeException e) {
            return f.name() + ": " + e.getMessage();
        }
    }

    static void build(Site s) {
        Build b = BUILD.get(Finds.ALL.get(s.i.find()).name());
        Kit k = new Kit(s);
        b.build.accept(k);
        if (KEPT.contains(Finds.ALL.get(s.i.find()).name())) k.tuck();
        String[] since = SINCE.get(s.i.slab());
        k.done(b.whole, since[0], since[1]);
    }
}
