package darktorch.abyss;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The small things to come across: a few blocks and one idea each, on about one island in seventeen. Two thirds of them belong to one country
 * and the rest can be anywhere on their floor. This is only the list; {@link FindSites} builds them.
 */
public final class Finds {
    private Finds() {}

    /** One of them: its name with its floor's in front, the country it's kept to or null, and how much level ground it stands on. */
    public record Find(String name, int slab, Countries country, double level) {}

    /** The share of ordinary islands that have one. */
    static final double SHARE = 0.06;

    /** By country, or by floor for those that can be anywhere; a number after a name is its level ground, if it isn't 6. */
    private static final String[][] LISTS = {
            {"keter_drifts", "kneeling toy burned_book staff sandal far_prints"},
            {"keter_thorn_brake", "harp white_cloth ash_nest 7 gold_drop thorn_ladder small_crown"},
            {"keter_shard_field", "lone_door sundial gouged shard_table crossed_shards 7 dark_glyph"},
            {"keter_feather_fall", "wings 9 quill down_bed bowl_feather wing_bone 8 feather_heap"},
            {"keter_court", "outward_thrones 9 censer fallen_bell 7 trumpet 9 sky_well half_stair 7"},
            {"keter", "arch waymark rest fallen_pillar 10"},
            {"chokmah_starfields", "dead_star 7 crater 8 rope_ladder great_ball 8 broken_ball shepherds_staff shy_ring 7 framing_stone childs_stars star_bucket pressed_bed 9 comet_trail 7"},
            {"chokmah", "orrery 9 great_lens floor_chart 8 lit_desk telescope feather_scale hourglass same_book chalk 7 abacus spectacles"},
            {"chokmah_burning", "glass_tree 7 burned_shadow melted_bell bloom_line fused_armour glass_prints"},
            {"chokmah_wheelyard", "fallen_eye weeping_rim 9 wheel_eggs axle 7 one_open 7 groove 9 great_feather 8 eye_bed spoke_bridge 9 mended_wheel 7"},
            {"chokmah", "arch waymark rest fallen_pillar 10"},
            {"binah_yards", "fresh_flowers open_grave empty_plinth two_candles lead_sundial small_stones 8 wreath_gate bell_grave masons_stone folded_coat veiled_one yew_seat 8"},
            {"binah_shore", "sea_bench upturned_boat landing_bell widows_walk 7 left_lantern washed_trunk shoes upright_oar coin_net bottle driftwood 7 sunk_boats 8 cut_mooring"},
            {"binah_weeping", "worn_cup 7 stone_child caught_veil 7 hooded_ring 8 cradle lamp_niche hair_harp turned_mirror shroud_loom spire_room 7"},
            {"binah", "well name_wall 8 arch waymark rest fallen_pillar 10"},
            {"chesed_meadow", "rain_barrel umbrella bread_shelter lamb stone_hand 7 bee_hollow 7 oak_swing 7 picnic caught_kite 7 filled_boots shepherds_pipe rainbows_end 7"},
            {"chesed_ice", "ice_pilgrim burning_tree 7 fulgurite_stair 7 frozen_fire sled fishing_hole snow_figure iced_bell berry_trail coat_cairn ice_window 7 frozen_fall 8"},
            {"chesed_kings_land", "tithe_cairn tax_table hand_stone alms_bowls worn_king 7 loaf_scale poor_box debtors_stocks proclamation sleeping_deer red_fountain broken_topiary"},
            {"chesed", "cloud_rope low_cloud 7 wishing_well arch waymark rest fallen_pillar 10"},
            {"gevurah_cinder", "brand lava_door 8 stake caught_ram charcoal_tree 7 scorched_ring 7 melted_pot flow_sword 7 shed_skin vent_chain"},
            {"gevurah_swords", "open_pillory ajar_cage two_swords split_shields helmet_row 7 ram_horn war_drum judges_seat 7 duel_ground 7 whipping_post"},
            {"gevurah_works", "half_sword whetstone heart_scale great_bellows 8 great_mould 9 blade_rack 7 quench_trough cracked_bell 7 one_gold_link smiths_apron"},
            {"gevurah", "arch waymark rest fallen_pillar 10"},
            {"netzach_garden", "ivy_sundial nest_hands split_bench no_wall_gate 7 grown_barrow potted_helmet skull_rose birdbath shaggy_topiary 7 laid_tools"},
            {"netzach_vintage", "split_cask broken_cart cup_wall crowned_scarecrow spilled_amphora one_place 7 treaders_boots dance_ring 9 pan_pipes stone_reveller last_bunch"},
            {"netzach_victory", "spear_helmet shield_tree 7 chariot_wheel boot_row 7 bare_standard wreath_pile sword_cross bone_horse drum victory_column 10 tent_pegs one_leaf 7"},
            {"netzach", "arch waymark rest fallen_pillar 10"},
            {"yesod_high", "scarecrow_knight barbers_basin lance_sail 7 hares_form 7 poppy_ring 7 black_sheep 7 moon_trough stuck_crook threshing_floor 7 burned_library inn_sign moon_milestone"},
            {"yesod_low", "lone_anchor drying_net 7 shells_in_order drowned_bell 7 tide_gauge boat_in_air 7 ballast figurehead 7 mist_lantern vertebra eel_slick 8 single_boot"},
            {"yesod_ivory_country", "empty_mirror ivory_hare ivory_door wet_well two_shadows open_bed ivory_table tusk_gate 7 prints_that_stop ivory_garden 7 nobodys_farm 7"},
            {"yesod", "arch waymark rest fallen_pillar 10"},
    };

    public static final List<Find> ALL = new ArrayList<>();
    private static final Map<Countries, int[]> IN = new EnumMap<>(Countries.class);

    static {
        for (String[] list : LISTS) {
            Countries country = java.util.Arrays.stream(Countries.values()).filter(c -> c.key.equals(list[0])).findFirst().orElse(null);
            int slab = country != null ? country.slab : slab(list[0]);
            String[] words = list[1].split("\\s+");
            for (int k = 0; k < words.length; k++) {
                boolean sized = k + 1 < words.length && Character.isDigit(words[k + 1].charAt(0));
                ALL.add(new Find(AbyssMap.floorKey(slab) + "_" + words[k], slab, country, sized ? Double.parseDouble(words[k + 1]) : 6));
                if (sized) k++;
            }
        }
        for (Countries c : Countries.values()) {
            // Those of the country first, then the floor's, dealt in among them.
            List<Integer> own = new ArrayList<>(), any = new ArrayList<>();
            for (int k = 0; k < ALL.size(); k++) if (ALL.get(k).slab == c.slab) if (ALL.get(k).country == c) own.add(k); else if (ALL.get(k).country == null) any.add(k);
            for (int k = 0; k < any.size(); k++) own.add(Math.min(own.size(), k * 4 + 2), any.get(k));
            IN.put(c, own.stream().mapToInt(Integer::intValue).toArray());
        }
    }

    private static int slab(String floor) {
        for (int s = 0; s < AbyssMap.FLOORS; s++) if (AbyssMap.floorKey(s).equals(floor)) return s;
        throw new IllegalArgumentException("No floor or country called " + floor);
    }

    /** What a country has, as places in {@link #ALL}. */
    public static int[] in(Countries c) {
        return IN.get(c);
    }

    /** Which of its two looks the find on an island has. */
    public static int look(AbyssMap.Island i) {
        return Kit.look(i.hash());
    }

    /** Which of its country's finds an island has. They're dealt out over the cells in turn, so that no two alike are near each other. */
    static int pick(Countries c, long ix, int row, long iz, double r) {
        int[] all = IN.get(c);
        if (all.length == 0) return -1;
        int step = all.length > 8 ? all.length * 5 / 13 : 2;
        int f = all[(int) Math.floorMod(ix + iz * step + row * 3L, (long) all.length)];
        return ALL.get(f).level > r * 0.6 ? -1 : f;
    }

    /** What's the matter with any of them: no builder, or made of something that doesn't exist. For the tests. */
    public static List<String> wrong() {
        AbyssMap.Island any = new AbyssMap(1).islands(AbyssMap.CHOKMAH, -300, -300, 300, 300, Slabs.MIN_Y, Slabs.MAX_Y).getFirst();
        return ALL.stream().map(f -> FindSites.wrong(f, any)).filter(java.util.Objects::nonNull).toList();
    }
}
