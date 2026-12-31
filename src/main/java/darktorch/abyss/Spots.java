package darktorch.abyss;

import static darktorch.abyss.AbyssMap.mix;
import static darktorch.abyss.AbyssMap.unit;

import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.AbyssMap.Kind;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

/**
 * Where on its island each small thing is. AL, 26 December: they shouldn't stand stiffly as one thing in the exact middle, but add a bit to an
 * island and mix with each other. So each looks for a place of its own, off the middle, where the land is already near level, and some have
 * company: one or two more of their country's, or of what belongs with them.
 */
public final class Spots {
    private Spots() {}

    /** One thing and where its middle is, how much ground round it is level, and a hash of its own. */
    public record Spot(int find, double x, int y, double z, double level, long hash) {
        double to(double ax, double az) {
            return AbyssMap.hypot(ax - x, az - z);
        }
    }

    /** What goes well beside what, where it isn't simply something else from the same country. Those in {@link #ONLY} are never anywhere else. */
    private static final Map<String, String> FRIENDS = Map.ofEntries(
            Map.entry("keter_throne_ring", "outward_chairs kneeling half_stair censer"), Map.entry("keter_near_whole_ring", "crossed_shards gouged sundial dark_glyph"), Map.entry("keter_great_crown", "gold_drop white_cloth"),
            Map.entry("chokmah_observatory", "telescope feather_scale star_bucket framing_stone abacus"), Map.entry("chokmah_standing_ring", "framing_stone shepherds_staff pressed_bed"),
            Map.entry("chokmah_chart_court", "feather_scale lit_desk abacus chalk"), Map.entry("chokmah_burnt_library", "burned_shadow same_book glass_prints fused_armour"), Map.entry("chokmah_glass_crater", "glass_prints glass_tree melted_bell"),
            Map.entry("chokmah_great_orrery", "feather_scale axle mended_wheel great_feather"), Map.entry("chokmah_wheel_hub", "axle mended_wheel eye_bed"), Map.entry("chokmah_scholars_cell", "feather_scale telescope chalk spectacles abacus"),
            Map.entry("chokmah_ladder_tower", "telescope rope_ladder star_bucket"), Map.entry("chokmah_lit_desk", "spectacles same_book feather_scale chalk"),
            Map.entry("binah_lych_gate", "bell_grave fresh_flowers small_stones folded_coat"), Map.entry("binah_sextons_hut", "open_grave masons_stone empty_plinth lead_sundial"), Map.entry("binah_columbarium", "two_candles fresh_flowers veiled_one small_stones"),
            Map.entry("binah_wake_house", "two_candles folded_coat hair_harp wreath_gate yew_seat"), Map.entry("binah_drowned_colonnade", "sea_bench washed_trunk driftwood coin_net bottle"), Map.entry("binah_boat_shed", "sea_bench upturned_boat upright_oar cut_mooring coin_net"),
            Map.entry("binah_weepers_cloister", "hair_harp stone_child lamp_niche turned_mirror worn_cup"),
            Map.entry("chesed_open_tent", "bread_shelter picnic lamb shepherds_pipe"), Map.entry("chesed_rain_cistern", "rain_barrel lamb shepherds_pipe"), Map.entry("chesed_almshouses", "bread_shelter rain_barrel bee_hollow picnic"),
            Map.entry("chesed_frozen_hospice", "sled ice_pilgrim iced_bell"), Map.entry("chesed_frozen_mill", "sled fishing_hole snow_figure frozen_fall"), Map.entry("chesed_tithe_barn", "tithe_cairn loaf_scale tax_table poor_box"),
            Map.entry("chesed_boundary_ring", "hand_stone proclamation sleeping_deer"),
            Map.entry("gevurah_city_of_refuge", "caught_ram stake charcoal_tree brand"), Map.entry("gevurah_ordeal", "brand stake scorched_ring"), Map.entry("gevurah_gibbet_row", "open_pillory ajar_cage whipping_post"),
            Map.entry("gevurah_watch_tower", "ram_horn war_drum split_shields"), Map.entry("gevurah_great_forge", "great_bellows whetstone smiths_apron half_sword"), Map.entry("gevurah_armoury", "blade_rack whetstone half_sword heart_scale"),
            Map.entry("tiferet_quarry", "mallet feet no_face gold_vein"), Map.entry("tiferet_hunters_lodge", "true_sundial statues_lantern drum_table"), Map.entry("tiferet_cairn", "stone_pillow antlers"),
            Map.entry("tiferet_covered_well", "hung_bow wreath swing"),
            Map.entry("netzach_vineyard", "treaders_boots crowned_scarecrow last_bunch broken_cart"), Map.entry("netzach_feast_hall", "spilled_amphora one_place split_cask pan_pipes cup_wall"),
            Map.entry("netzach_triumphal_arch", "wreath_pile bare_standard chariot_wheel drum"), Map.entry("netzach_stone_tents", "spear_helmet tent_pegs boot_row drum sword_cross"),
            Map.entry("yesod_shepherds_fold", "black_sheep stuck_crook hares_form moon_trough"), Map.entry("yesod_bell_buoy", "lone_anchor shells_in_order ballast tide_gauge"),
            Map.entry("STACKS", "same_book lit_desk abacus feather_scale hourglass spectacles"));
    /** Only ever beside something else. */
    private static final java.util.Set<String> ONLY = java.util.Set.of("chokmah_feather_scale", "binah_sea_bench", "binah_hair_harp");

    static boolean only(String name) {
        return ONLY.contains(name);
    }

    /** The floors where things are spread about like this. On the rest they stand in the middle, as they did. */
    static boolean on(int slab) {
        return switch (slab) {
            case AbyssMap.KETER, AbyssMap.CHOKMAH, AbyssMap.BINAH, AbyssMap.CHESED, AbyssMap.GEVURAH, AbyssMap.TIFERET, AbyssMap.NETZACH, AbyssMap.YESOD -> true;
            default -> false;
        };
    }

    /** Those with a fight in them, or weather of their own, that count on being in the middle of an island they have to themselves. */
    private static final java.util.Set<String> WHOLE = java.util.Set.of("netzach_great_press", "chesed_storms_eye");

    private static final java.util.Set<Island> MIDDLE = ConcurrentHashMap.newKeySet();

    /** For showing one of them by itself: it stands in the middle, alone. */
    static Island alone(Island i) {
        MIDDLE.add(i);
        return i;
    }

    private static final int KEEP = 1 << 14;
    private static final ConcurrentHashMap<Island, List<Spot>> KNOWN = new ConcurrentHashMap<>();

    /** Everything small that's on an island: what it was given first, if there was room for it, and then its company. */
    public static List<Spot> of(Island i) {
        List<Spot> had = KNOWN.get(i);
        if (had != null) return had;
        if (KNOWN.size() > KEEP) KNOWN.clear();
        KNOWN.put(i, had = List.copyOf(work(i)));
        return had;
    }

    private static List<Spot> work(Island i) {
        List<Spot> all = new ArrayList<>();
        if (i.find() >= 0) {
            double level = Finds.ALL.get(i.find()).level();
            boolean alone = MIDDLE.contains(i) || Finds.adrift(i.find()) || WHOLE.contains(Finds.ALL.get(i.find()).name());
            Spot first = on(i.slab()) && !alone ? place(i, i.find(), i.hash(), 0, all) : new Spot(i.find(), i.x(), (int) Math.floor(i.y()), i.z(), level, i.hash());
            if (first == null) return all;
            all.add(first);
            if (alone) return all;
        }
        if (!on(i.slab()) || i.country() == null || i.scorched() || i.form().odd()) return all;
        double roll = unit(i.hash(), 330);
        String host = i.find() >= 0 ? Finds.ALL.get(i.find()).name() : i.kind().name();
        int more = i.kind() == Kind.STACKS ? 2 + (int) (roll * 2) : i.kind() == Kind.CAMP || i.kind() == Kind.REMNANT ? roll < 0.5 ? 1 : 0
                : i.find() < 0 ? 0 : Finds.ALL.get(i.find()).share() > 0 ? 1 + (int) (roll * 2) : roll < 0.25 ? 0 : roll < 0.75 ? 1 : 2;
        int[] from = friends(i, host);
        for (int n = 0, at = (int) (unit(i.hash(), 331) * from.length); n < from.length && more > 0; n++) {
            int stones = Finds.stacked(i.slab()), find = stones >= 0 && Finds.stoned(unit(mix(i.hash(), n, 337, 0), 0), i.slab()) ? stones : from[(at + n) % from.length];
            if (all.stream().anyMatch(s -> s.find() == find)) continue;
            Spot s = place(i, find, mix(i.hash(), n, 332, find), n + 1, all);
            if (s == null) continue;
            all.add(s);
            more--;
        }
        return all;
    }

    private static int[] friends(Island i, String host) {
        String own = FRIENDS.get(host);
        String floor = AbyssMap.floorKey(i.slab()) + "_";
        if (own != null) {
            List<String> names = List.of(own.split(" "));
            return IntStream.range(0, Finds.ALL.size()).filter(k -> Finds.ALL.get(k).name().startsWith(floor) && names.contains(Finds.ALL.get(k).name().substring(floor.length()))).toArray();
        }
        return IntStream.of(Finds.in(i.country())).filter(k -> Finds.ALL.get(k).level() <= 7 && !ONLY.contains(Finds.ALL.get(k).name())).toArray();
    }

    /** Looks for somewhere to put it: ground enough all round, as near level as it comes, not in the middle and not in the way of the others. */
    private static Spot place(Island i, int find, long hash, int turn, List<Spot> others) {
        // Off the old kingdom's roads and out of its houses if there's room anywhere else.
        Spot s = i.slab() == AbyssMap.CHESED ? place(i, find, hash, turn, others, true) : null;
        return s != null ? s : place(i, find, hash, turn, others, false);
    }

    private static Spot place(Island i, int find, long hash, int turn, List<Spot> others, boolean off) {
        double level = Finds.ALL.get(find).level(), least = Double.MAX_VALUE, keep = i.find() < 0 ? AbyssMap.flat(i.kind()) : 0;
        // The small ones were given more ground than they stand on.
        if (level <= 7) level *= 0.8;
        Spot best = null;
        for (int t = 0; t < 36; t++) {
            double a = unit(mix(hash, t, turn, 333), 0) * Math.PI * 2, out = i.r() * 0.95 * Math.sqrt(unit(mix(hash, t, turn, 334), 0));
            double x = Math.floor(i.x() + Math.cos(a) * out) + 0.5, z = Math.floor(i.z() + Math.sin(a) * out) + 0.5;
            if (keep > 0 && out < keep + level + 3) continue;
            boolean room = true;
            // Close enough to belong together, and not on top of each other.
            double near = 0;
            for (Spot s : others) {
                double gap = s.to(x, z) - s.level() - level;
                room &= gap > 2;
                near = Math.max(near, gap - 9);
            }
            if (!room || off && OldKingdom.clear(i, x, z) < level + 1) continue;
            int[] middle = AbyssMap.wild(i, x, z);
            if (middle == null) continue;
            int low = middle[0], high = middle[0];
            for (int k = 0; k < 18 && room; k++) {
                double q = k * Math.PI / 6, r = k < 12 ? level + 1.5 : level * 0.5;
                int[] c = AbyssMap.wild(i, x + Math.cos(q) * r, z + Math.sin(q) * r);
                room = c != null && c[0] - c[1] >= 2;
                if (!room) break;
                low = Math.min(low, c[0]);
                high = Math.max(high, c[0]);
            }
            if (!room || high - low > 5 + level * 0.35) continue;
            double score = high - low + near * 0.4 + (out < i.r() * 0.25 ? 7 : 0) + unit(mix(hash, t, turn, 335), 0) * 3;
            if (score >= least) continue;
            least = score;
            best = new Spot(find, x, (low + high) / 2, z, level, hash);
        }
        return best;
    }

    /** How far outside the nearest thing's own ground a place is: below nothing when it's on it. */
    static double clear(Island i, double x, double z) {
        double least = i.slab() == AbyssMap.CHESED ? OldKingdom.clear(i, x, z) : Double.MAX_VALUE;
        for (Spot s : of(i)) least = Math.min(least, s.to(x, z) - s.level());
        return least;
    }

    /** The same, for the small things only: those that lie on the ground rather than being built into it. */
    static double clearOfSmall(Island i, double x, double z) {
        double least = Double.MAX_VALUE;
        for (Spot s : of(i)) if (Finds.ALL.get(s.find()).level() <= 7) least = Math.min(least, s.to(x, z) - s.level());
        return least;
    }

    /** Whether anything growing keeps off a place: out of the middle of what's there, but in among the rest of it. In Gevurah some of what grows is fire, which keeps right off. */
    static boolean kept(Island i, double x, double z) {
        for (Spot s : of(i)) if (s.to(x, z) < s.level() * (i.slab() == AbyssMap.GEVURAH ? 1.1 : on(i.slab()) ? 0.55 : 1)) return true;
        return false;
    }

    /** Whether a worn path between two of an island's things goes over a place. It wavers, and a good deal of it is gone. */
    static boolean path(Island i, double x, double z) {
        List<Spot> all = of(i);
        for (int n = 1; n < all.size() + (i.find() < 0 ? 1 : 0); n++) {
            Spot to = all.get(i.find() < 0 ? n - 1 : n);
            double fx = i.find() < 0 ? i.x() : all.getFirst().x(), fz = i.find() < 0 ? i.z() : all.getFirst().z(), dx = to.x() - fx, dz = to.z() - fz, long_ = AbyssMap.hypot(dx, dz);
            double along = ((x - fx) * dx + (z - fz) * dz) / long_, side = ((z - fz) * dx - (x - fx) * dz) / long_;
            if (along < 0 || along > long_) continue;
            double bend = Math.sin(along / long_ * Math.PI) * (unit(to.hash(), 336) - 0.5) * 9 + (AbyssMap.noise(to.hash(), along / 5, 0) - 0.5) * 2;
            if (Math.abs(side - bend) < 1.1 && AbyssMap.noise(to.hash() + 1, x / 2.2, z / 2.2) > 0.42) return true;
        }
        return false;
    }
}
