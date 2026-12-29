package darktorch.abyss;

import darktorch.abyss.AbyssSites.Site;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Builds the small finds. Each floor's own are in a class of their own, by name. */
final class FindSites {
    private FindSites() {}

    /** Those with something put away beside them, besides the few that have a chest in the middle of what they are. */
    private static final java.util.Set<String> KEPT = java.util.Set.of("keter_toy", "keter_ash_nest", "keter_lone_door", "keter_down_bed", "keter_censer", "binah_folded_coat", "binah_left_lantern", "binah_driftwood", "binah_stone_child",
            "chesed_ice_pilgrim", "chesed_worn_king", "chesed_iced_bell", "malkuth_machine", "malkuth_drowned_tree", "tiferet_mallet", "tiferet_drum_table", "tiferet_hung_bow", "tiferet_snare", "tiferet_ferry_rope", "tiferet_laid_ladder", "tiferet_stopped_well");

    /**
     * About a third of the kinds that had no chest, by AL's word of 26 December, a sixth in Keter (floor-changes.md, R1): the ones where somebody might have
     * put something by. Those one meets often have it half the time. Their supplies are small.
     */
    static final java.util.Set<String> OFTEN = names("keter: rest quill", "chokmah: rest lit_desk hourglass same_book great_lens chalk waymark axle", "binah: rest well waymark name_wall masons_stone small_stones bell_grave",
            "chesed: rest wayside_shelter wishing_well waymark cloud_rope", "gevurah: rest waymark blade_rack judges_seat duel_ground great_mould ajar_cage",
            "tiferet: rest waymark staff_and_shell bell_tower quarry level_scales no_face", "netzach: rest vineyard triumphal_arch waymark", "yesod: rest waymark",
            "hod: tea_for_two night_cot stopped_broom fallen_shelf last_reader key_on_nail"),
            SELDOM = names("keter: gouged thorn_ladder sky_well", "chokmah: mended_wheel framing_stone rope_ladder star_bucket", "binah: open_grave shroud_loom landing_bell shoes coin_net bottle",
                    "chesed: tithe_cairn poor_box picnic sled open_tent fishing_hole filled_boots", "gevurah: great_bellows smiths_apron armoury great_forge", "tiferet: covered_well fish_trap buried_gods",
                    "netzach: boot_row grown_barrow treaders_boots laid_tools broken_cart split_cask tent_pegs", "yesod: drying_net ballast inn_sign open_bed lone_anchor single_boot burned_library",
                    "malkuth: packs cell bone_cart sweet_well lamp_post eel_traps set_table beacon"),
            /** In Da'at every one of its own has a chest by it. By these it's half the time a real one, and not one time in twelve. */
            REAL = names("daat: desks boat made_bed well");

    /** Where somebody took their things off and didn't come back for them. AL, 29 December: chests by the coat, the shoes and the small graves "should have things that imply death or suicide". */
    private static final java.util.Set<String> FAREWELL = names("binah: folded_coat shoes open_grave small_stones bell_grave");

    private static java.util.Set<String> names(String... floors) {
        java.util.Set<String> out = new java.util.HashSet<>();
        for (String f : floors) for (String n : f.substring(f.indexOf(' ') + 1).split(" ")) out.add(f.substring(0, f.indexOf(':')) + "_" + n);
        return java.util.Set.copyOf(out);
    }

    /** How often the chest by one of Da'at's own is there. */
    static double real(int find) {
        return REAL.contains(Finds.ALL.get(find).name()) ? 0.5 : 1 / 12.0;
    }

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
        KeterGames.all();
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
        for (int slab = 0; slab <= AbyssMap.PARADISE; slab++) if (Finds.stacked(slab) >= 0) whole(Finds.ALL.get(Finds.stacked(slab)).name(), Kit::walled);
        // One that has been drawn in a file stands in for the one written here.
        for (Finds.Find f : Finds.ALL) {
            Consumer<Kit> drawn = DrawnFinds.of(f.name());
            if (drawn != null) BUILD.put(f.name(), new Build(drawn, true));
        }
    }

    /** What builds a find, for the tests. */
    static Consumer<Kit> builder(String name) {
        return BUILD.get(name).build;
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
        build(s, s.i.find(), true);
    }

    /** One of them at a place. Only what an island was given first has anything put away beside it, so company costs nobody's floor its balance. */
    static void build(Site s, int find, boolean first) {
        String name = Finds.ALL.get(find).name(), floor = AbyssMap.floorKey(s.i.slab());
        Build b = BUILD.get(name);
        Kit k = new Kit(s);
        k.find(name);
        k.company = !first;
        b.build.accept(k);
        if (find == Finds.stacked(s.i.slab())) {
            // Nothing is left by them and nothing grows on them: they are only two stones.
            k.placed();
            return;
        }
        if (first) if (FAREWELL.contains(name)) {
            if (KEPT.contains(name) || SELDOM.contains(name) || k.roll(560) < 0.5) k.tuck("binah_farewell");
        } else if (KEPT.contains(name)) k.tuck(floor + "_find");
        else if (SELDOM.contains(name) || OFTEN.contains(name) && k.roll(560) < 0.5) k.tuck(floor.equals("keter") ? "keter_find" : floor + "_small");
        String[] since = SINCE.get(s.i.slab());
        k.done(b.whole, since[0], since[1]);
    }
}
