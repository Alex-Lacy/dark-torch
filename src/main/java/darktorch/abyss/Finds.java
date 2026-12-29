package darktorch.abyss;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The small things to come across: a few blocks and one idea each, on one island in five to seventeen. Two thirds of them belong to one country
 * and the rest can be anywhere on their floor. This is only the list; {@link FindSites} builds them.
 */
public final class Finds {
    private Finds() {}

    /** One of them: its name with its floor's in front, the country it's kept to or null, how much level ground it stands on, and for a building ({@link Works}) the share of ordinary islands that have it, or 0. */
    public record Find(String name, int slab, Countries country, double level, double share) {}

    /** The share of a floor's ordinary islands that have one: more where little else stands on them (Balance, 25 December). */
    static double share(int slab) {
        return switch (slab) {
            case AbyssMap.BINAH, AbyssMap.GEVURAH -> 0.2;
            case AbyssMap.CHOKMAH, AbyssMap.CHESED, AbyssMap.TIFERET, AbyssMap.YESOD -> 0.14;
            default -> 0.06;
        };
    }

    /** By country, or by floor for those that can be anywhere; a number after a name is its level ground, if it isn't 6. */
    private static final String[][] LISTS = {
            {"keter_drifts", "kneeling toy burned_book staff sandal far_prints"},
            {"keter_thorn_brake", "harp white_cloth ash_nest 7 gold_drop thorn_ladder"},
            {"keter_shard_field", "lone_door sundial gouged shard_table crossed_shards 7 dark_glyph"},
            {"keter_feather_fall", "quill down_bed bowl_feather wing_bone feather_heap"},
            {"keter_court", "outward_chairs censer fallen_bell 9 trumpet 11 sky_well half_stair 7"},
            {"keter", "arch waymark rest fallen_pillar 12"},
            {"malkuth_black_plains", "plough scarecrow door 7 mound 7 stones 7 charcoal bone_cart dead_orchard 8"},
            {"malkuth_russet_desert", "milestone machine 7 dry_well egg packs 7 wind_arch 7 dry_boat signpost"},
            {"malkuth_olive_fen", "causeway 8 lamp_post snakeskin 9 seep shoe steps 7 drowned_tree 8 eel_traps"},
            {"malkuth_citrine_highland", "cairn den 6 small_throne last_stand set_table cell beacon"},
            {"daat", "laid_table made_bed open_door lit_window coat cradle chimney desks 8 well own_grave boat stair 7"},
            {"chokmah_starfields", "dead_star crater 8 rope_ladder great_ball shepherds_staff shy_ring 7 framing_stone childs_stars star_bucket pressed_bed 9 comet_trail 7"},
            {"chokmah", "great_lens floor_chart 8 lit_desk telescope 7 feather_scale hourglass same_book chalk 7 abacus spectacles"},
            {"chokmah_burning", "glass_tree burned_shadow melted_bell bloom_line fused_armour glass_prints"},
            {"chokmah_wheelyard", "fallen_eye wheel_eggs axle one_open 7 groove great_feather eye_bed spoke_bridge 9 mended_wheel"},
            {"chokmah", "arch waymark rest fallen_pillar 12"},
            {"binah_yards", "fresh_flowers open_grave empty_plinth two_candles lead_sundial small_stones wreath_gate bell_grave masons_stone folded_coat veiled_one yew_seat 8"},
            {"binah_shore", "sea_bench upturned_boat landing_bell widows_walk 7 left_lantern washed_trunk shoes upright_oar coin_net bottle driftwood 7 cut_mooring"},
            {"binah_weeping", "worn_cup stone_child caught_veil hooded_ring cradle lamp_niche hair_harp turned_mirror shroud_loom spire_room 7"},
            {"binah", "well name_wall 8 arch waymark rest fallen_pillar 12"},
            {"chesed_meadow", "rain_barrel umbrella bread_shelter lamb stone_hand 7 bee_hollow 7 oak_swing 7 picnic caught_kite 7 filled_boots shepherds_pipe rainbows_end 7 keel_mark 10"},
            {"chesed_ice", "ice_pilgrim burning_tree 7 fulgurite_stair 7 frozen_fire sled fishing_hole snow_figure iced_bell berry_trail coat_cairn ice_window 7 frozen_fall 8"},
            {"chesed_kings_land", "tithe_cairn tax_table hand_stone alms_bowls worn_king loaf_scale poor_box debtors_stocks proclamation sleeping_deer red_fountain broken_topiary"},
            {"chesed", "cloud_rope low_cloud 7 wishing_well arch waymark rest fallen_pillar 12"},
            {"gevurah_cinder", "brand lava_door 8 stake caught_ram charcoal_tree 7 scorched_ring 7 flow_sword shed_skin vent_chain"},
            {"gevurah_swords", "open_pillory ajar_cage two_swords split_shields helmet_row ram_horn war_drum judges_seat duel_ground whipping_post"},
            {"gevurah_works", "half_sword whetstone heart_scale great_bellows 8 great_mould 9 blade_rack cracked_bell one_gold_link smiths_apron"},
            {"gevurah", "arch waymark rest fallen_pillar 12"},
            {"tiferet_open_floor", "no_face mallet mosaic 7 feet gold_vein 7 drum_table true_sundial staff_and_shell fools_gold statues_lantern level_scales"},
            {"tiferet_lit_country", "hung_bow red_stew one_stump 11 antlers swing 7 wreath stone_pillow snare hounds_collar tree_door 7"},
            {"tiferet_black_country", "twelve_stones one_sandal ferry_rope 8 struggle 7 torn_coat laid_ladder stopped_well stones_end 8 fish_trap face_to_face limping_trail 8 buried_gods"},
            {"tiferet", "arch waymark rest fallen_pillar 12"},
            {"netzach_garden", "ivy_sundial nest_hands split_bench no_wall_gate 7 grown_barrow potted_helmet skull_rose birdbath shaggy_topiary 7 laid_tools"},
            {"netzach_vintage", "split_cask broken_cart cup_wall crowned_scarecrow spilled_amphora one_place treaders_boots dance_ring 9 pan_pipes stone_reveller last_bunch"},
            {"netzach_victory", "spear_helmet shield_tree chariot_wheel boot_row bare_standard wreath_pile sword_cross bone_horse drum victory_column 10 tent_pegs one_leaf 7"},
            {"netzach", "arch waymark rest fallen_pillar 12"},
            {"hod_reading_wing", "card_hall choir scriptorium chapter_room book_ossuary side_chapel reading_ring bindery sorting_hall tube_junction dead_letters sealing_room postmaster parcel_cage press_room drying_loft"},
            {"hod_records_wing", "court_room jury_room holding_cell robing_room counting_room strong_lobby abacus_room pay_window globe_room drafting_room plan_chests surveyors floor_map self_map"},
            {"hod_lost_wing", "seat_of_fire burnt_court burnt_choir ash_drift fallen_ceiling chained_aisle censer_room chained_desk endless_stair lead_vault"},
            {"hod", "warm_cup one_gap rattling_book wastepaper two_clocks spectacles spilled_ink chair_to_wall false_door pressed_flower city_seal judges_wig half_globe stub_count backward_type bricked_window last_reader book_lift paper_nest drip_bucket chess_game mouse_hole stopped_broom umbrella_stand left_hat tea_for_two book_tower pinned_moth half_letter key_on_nail fallen_shelf night_cot bookmould measuring_tape stopped_wall"},
            {"yesod_high", "scarecrow_knight lance_sail hares_form 7 poppy_ring 7 black_sheep moon_trough stuck_crook threshing_floor 7 burned_library inn_sign moon_milestone"},
            {"yesod_low", "lone_anchor drying_net shells_in_order drowned_bell tide_gauge boat_in_air 7 ballast mist_lantern vertebra eel_slick 8 single_boot"},
            {"yesod_ivory_country", "empty_mirror ivory_hare ivory_door wet_well two_shadows open_bed ivory_table tusk_gate 7 prints_that_stop ivory_garden 7 nobodys_farm 7"},
            {"yesod", "arch waymark rest fallen_pillar 12"},
            {"paradise", "ladder half_basket pruning_hook sandals full_cup second_chair carved_name swing 7 true_sundial unlit_lamp strung_harp little_bell hive bird_bath mended_wheel open_book sheaf own_footprints fishing_rod flower_crown"},
            // Dealt by themselves: see STONES.
            {"binah", "stacked_stones"},
            {"daat", "stacked_stones"},
            {"chesed", "stacked_stones"},
            {"gevurah", "stacked_stones"},
            {"tiferet", "stacked_stones"},
            {"netzach", "stacked_stones"},
            {"hod", "stacked_stones"},
            {"yesod", "stacked_stones"},
            {"malkuth", "stacked_stones"},
    };

    /** The buildings: a country or a floor, then each one's name, its level ground, and how many of a thousand ordinary islands there have it. */
    private static final String[][] WORKS = {
            {"keter_court", "throne_ring 23 6"},
            {"keter_shard_field", "near_whole_ring 13 6"},
            {"keter_thorn_brake", "great_crown 19 6"},
            {"keter", "ring_made_whole 16 2 pool_remembers 13 2 run 8 2"},
            {"chokmah_starfields", "observatory 21 5 standing_ring 16 6 chart_court 16 5"},
            {"chokmah_burning", "burnt_library 18 7 glass_crater 16 6"},
            {"chokmah_wheelyard", "great_orrery 15 6 wheel_hub 12 7"},
            {"chokmah", "scholars_cell 9 5 ladder_tower 8 4"},
            {"binah_yards", "lych_gate 9 6 sextons_hut 11 5 columbarium 11 5 wake_house 12 4"},
            {"binah_shore", "drowned_colonnade 21 7 boat_shed 14 6"},
            {"binah_weeping", "weepers_cloister 17 8"},
            {"chesed_meadow", "open_tent 14 5 rain_cistern 13 6 almshouses 15 5"},
            {"chesed_ice", "frozen_hospice 17 6 frozen_mill 12 6"},
            {"chesed_kings_land", "tithe_barn 14 6 boundary_ring 15 6"},
            {"chesed", "wayside_shelter 8 7 storms_eye 19 0.1"},
            {"gevurah_cinder", "city_of_refuge 30 5 ordeal 13 7"},
            {"gevurah_swords", "gibbet_row 18 7 watch_tower 8 7"},
            {"gevurah_works", "great_forge 23 6 armoury 13 7"},
            {"gevurah", "cell_block 12 5"},
            {"tiferet_open_floor", "quarry 22 5 hunters_lodge 11 6"},
            {"tiferet_lit_country", "cairn 12 8 covered_well 9 7"},
            {"tiferet", "bell_tower 8 5"},
            {"netzach_vintage", "vineyard 19 30 great_press 22 7 feast_hall 18 8"},
            {"netzach_victory", "triumphal_arch 14 9 stone_tents 15 10"},
            {"malkuth_black_plains", "threshing_floor 15 5"},
            {"malkuth_russet_desert", "caravanserai 21 6"},
            {"malkuth_olive_fen", "stilt_house 9 7"},
            {"malkuth_citrine_highland", "wind_fort 13 5"},
            {"malkuth", "sweet_well 9 3"},
            {"yesod_high", "shepherds_fold 14 8"},
            {"yesod_low", "bell_buoy 8 8"},
            {"paradise", "bright_place 13 1 garden_wall 15 1 threshing_floor 10 1 clean_press 10 1 dovecote 8 1 fig_bench 8 1"},
    };

    /**
     * Two stones like those around, one on the other, with somebody inside. AL, 29 December: "start floor binah, all floors have a rare small find". None
     * is dealt out with the others: how often is in {@link #seldom}.
     */
    private static final String STONES = "_stacked_stones";

    /** They turn up once for so many of any one other kind of small thing on their floor (Balance, relics/35). Yesod and Malkuth have less to come across. Hod's are in {@link HodFinds}. */
    static int seldom(int slab) {
        return slab == AbyssMap.YESOD || slab == AbyssMap.MALKUTH ? 4 : 7;
    }

    public static final List<Find> ALL = new ArrayList<>();
    private static final Map<Countries, int[]> BUILT = new EnumMap<>(Countries.class);
    private static final Map<Countries, int[]> IN = new EnumMap<>(Countries.class);
    /** Paradise's, small and built. */
    static final int[] GARDEN, GARDEN_WORKS;

    static {
        for (String[] list : LISTS) {
            Countries country = java.util.Arrays.stream(Countries.values()).filter(c -> c.key.equals(list[0])).findFirst().orElse(null);
            int slab = country != null ? country.slab : slab(list[0]);
            String[] words = list[1].split("\\s+");
            for (int k = 0; k < words.length; k++) {
                boolean sized = k + 1 < words.length && Character.isDigit(words[k + 1].charAt(0));
                ALL.add(new Find(AbyssMap.floorKey(slab) + "_" + words[k], slab, country, sized ? Double.parseDouble(words[k + 1]) : 6, 0));
                if (sized) k++;
            }
        }
        for (String[] list : WORKS) {
            Countries country = java.util.Arrays.stream(Countries.values()).filter(c -> c.key.equals(list[0])).findFirst().orElse(null);
            int slab = country != null ? country.slab : slab(list[0]);
            String[] words = list[1].split("\\s+");
            for (int k = 0; k < words.length; k += 3) ALL.add(new Find(AbyssMap.floorKey(slab) + "_" + words[k], slab, country, Double.parseDouble(words[k + 1]), Double.parseDouble(words[k + 2]) / 1000));
        }
        GARDEN = java.util.stream.IntStream.range(0, ALL.size()).filter(k -> ALL.get(k).slab == AbyssMap.PARADISE && ALL.get(k).share == 0).toArray();
        GARDEN_WORKS = java.util.stream.IntStream.range(0, ALL.size()).filter(k -> ALL.get(k).slab == AbyssMap.PARADISE && ALL.get(k).share > 0).toArray();
        for (Countries c : Countries.values()) {
            BUILT.put(c, java.util.stream.IntStream.range(0, ALL.size()).filter(k -> ALL.get(k).share > 0 && (ALL.get(k).country == c || ALL.get(k).country == null && ALL.get(k).slab == c.slab)).toArray());
            // Those of the country first, then the floor's, dealt in among them.
            List<Integer> own = new ArrayList<>(), any = new ArrayList<>();
            for (int k = 0; k < ALL.size(); k++) if (ALL.get(k).slab == c.slab && ALL.get(k).share == 0) if (Spots.only(ALL.get(k).name) || ALL.get(k).name.endsWith(STONES)) continue; else if (ALL.get(k).country == c) own.add(k); else if (ALL.get(k).country == null) any.add(k);
            for (int k = 0; k < any.size(); k++) own.add(Math.min(own.size(), k * 4 + 2), any.get(k));
            IN.put(c, own.stream().mapToInt(Integer::intValue).toArray());
        }
    }

    /** The one with a storm standing round it that never moves off. */
    static final int STORMS_EYE = java.util.stream.IntStream.range(0, ALL.size()).filter(k -> ALL.get(k).name.equals("chesed_storms_eye")).findFirst().orElseThrow();

    private static final int[] DAAT = java.util.stream.IntStream.range(0, ALL.size()).filter(k -> ALL.get(k).slab == AbyssMap.DAAT && !ALL.get(k).name.endsWith(STONES)).toArray(),
            OTHERS = java.util.stream.IntStream.range(0, ALL.size()).filter(k -> ALL.get(k).slab > AbyssMap.DAAT && ALL.get(k).level >= 6.5 || ALL.get(k).slab == AbyssMap.BINAH && ALL.get(k).level >= 6.5).toArray();

    /** The two stones of each floor, or -1. */
    private static final int[] STACKED = java.util.stream.IntStream.rangeClosed(0, AbyssMap.PARADISE).map(s -> java.util.stream.IntStream.range(0, ALL.size()).filter(k -> ALL.get(k).slab == s && ALL.get(k).name.endsWith(STONES)).findFirst().orElse(-1)).toArray();

    static int stacked(int slab) {
        return STACKED[slab];
    }

    /** How many kinds of small thing each floor deals out, without them. */
    private static final int[] KINDS = java.util.stream.IntStream.rangeClosed(0, AbyssMap.PARADISE).map(s -> (int) ALL.stream().filter(f -> f.slab == s && f.share == 0 && !f.name.endsWith(STONES) && !Spots.only(f.name)).count()).toArray();

    /** Whether the two stones have the place of whatever small thing would be somewhere, by a number in 0..1. */
    static boolean stoned(double roll, int slab) {
        return roll * seldom(slab) * KINDS[slab] < 1;
    }

    /** What stands on one of Da'at's bare islands: one of its own twelve. */
    static int doubt(double roll) {
        if (stoned(roll * DAAT.length % 1, AbyssMap.DAAT)) return STACKED[AbyssMap.DAAT];
        return DAAT[(int) (roll * DAAT.length)];
    }

    /** Something of another floor's that stands on a false island of a size: any of theirs that fits. */
    static int borrowed(double roll, double r) {
        int[] fit = java.util.stream.IntStream.of(OTHERS).filter(k -> ALL.get(k).level * 1.3 <= r).toArray();
        return fit[(int) (roll * fit.length)];
    }

    private static int slab(String floor) {
        // From the bottom, because the Fall is named after Malkuth too.
        for (int s = AbyssMap.PARADISE; s >= 0; s--) if (AbyssMap.floorKey(s).equals(floor)) return s;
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

    /** Those that hang in the open air with no island under them. */
    private static final java.util.Set<String> ADRIFT = java.util.Set.of("chokmah_dead_star", "chokmah_great_ball");

    static boolean adrift(int find) {
        return ADRIFT.contains(ALL.get(find).name);
    }

    /** Those that two times in three give up their turn to something else. */
    private static final java.util.Set<String> RARE = java.util.Set.of("keter_censer");

    /** Which of its country's finds an island has. They're dealt out over the cells in turn, so that no two alike are near each other. */
    static int pick(Countries c, long ix, int row, long iz, double r, double roll) {
        int[] all = IN.get(c);
        if (all.length == 0) return -1;
        if (STACKED[c.slab] >= 0 && stoned(roll, c.slab)) return STACKED[c.slab];
        int step = all.length > 8 ? all.length * 5 / 13 : 2;
        int at = (int) Math.floorMod(ix + iz * step + row * 3L, (long) all.length), f = all[at];
        if (RARE.contains(ALL.get(f).name) && Math.floorMod(ix * 31 + iz * 17 + row * 7L, 3L) != 0) f = all[(at + all.length / 2) % all.length];
        return ALL.get(f).level > r * 0.6 ? -1 : f;
    }

    /** Which small thing one of Malkuth's places has: dealt out in turn, so that no two alike are near each other. */
    static int next(Countries c, long cx, long cz, double roll) {
        int[] all = IN.get(c);
        if (stoned(roll, c.slab)) return STACKED[c.slab];
        return all[(int) Math.floorMod(cx + cz * (all.length * 5L / 13), (long) all.length)];
    }

    /** One of a country's buildings, each as often as its share says. */
    static int work(Countries c, double roll) {
        double all = 0;
        for (int k : BUILT.get(c)) all += ALL.get(k).share;
        return building(c, roll * all);
    }

    /** Which building an ordinary island of a country has, by a number in 0..1, or -1 for none. */
    static int building(Countries c, double roll) {
        for (int k : BUILT.get(c)) if ((roll -= ALL.get(k).share) < 0) return k;
        return -1;
    }

    /** What's the matter with any of them: no builder, or made of something that doesn't exist. For the tests. */
    public static List<String> wrong() {
        AbyssMap.Island any = new AbyssMap(1).islands(AbyssMap.CHOKMAH, -300, -300, 300, 300, Slabs.MIN_Y, Slabs.MAX_Y).getFirst();
        return java.util.stream.Stream.concat(java.util.stream.Stream.concat(ALL.stream().map(f -> FindSites.wrong(f, any)), HodHalls.names().stream().map(n -> HodHalls.wrong(n, any))), CountryLand.wrong(any).stream()).filter(java.util.Objects::nonNull).toList();
    }
}
