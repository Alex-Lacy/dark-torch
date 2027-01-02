package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import darktorch.fight.BoarFlowers;
import darktorch.fight.Fight;
import darktorch.fight.FightMobs;
import darktorch.fight.Fights;
import darktorch.fight.FirstCup;
import darktorch.fight.GreatBoar;
import darktorch.fight.Lairs;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The later bosses: the rules each fight stands on. One at a time, each with a wide floor to itself. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class FightGameTests {
    private FightGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        add(event, "worth_more_than_the_game_allows", FightGameTests::worth);
        add(event, "body_faces_where_it_has_turned", FightGameTests::square);
        add(event, "boar_leaves_a_patch_for_each_wound", FightGameTests::patches);
        add(event, "boar_rises_from_what_is_left", FightGameTests::rises);
        add(event, "boar_ends_when_its_beds_are_burned", FightGameTests::burned);
        add(event, "boar_rooting_makes_no_more_flowers", FightGameTests::rooting);
        add(event, "boar_charge_sticks_in_stone", FightGameTests::stone);
        add(event, "boar_charge_can_be_stepped_out_of", FightGameTests::lane);
        add(event, "fire_runs_along_bramble", FightGameTests::fuse);
        add(event, "mother_arrow_cracks_and_then_breaks", MotherTests::breaks);
        add(event, "mother_block_stops_a_plumb_shot_only", MotherTests::roof);
        add(event, "mother_shield_saves_a_child", MotherTests::shield);
        add(event, "mother_seven_home_is_enough", MotherTests::seven);
        add(event, "mother_one_home_is_not", MotherTests::one);
        add(event, "mother_knows_who_was_first", MotherTests::fourteen);
        add(event, "mother_child_can_be_carried_home", MotherTests::carried);
        add(event, "keeper_does_what_its_ghost_showed", KeeperTests::shows);
        add(event, "keeper_three_kept_blows_land_as_one", KeeperTests::keeps);
        add(event, "keeper_no_chain_costs_over_seven", KeeperTests::costs);
        add(event, "keeper_lie_can_be_seen", KeeperTests::lies);
        add(event, "keeper_met_asleep", KeeperTests::asleep);
        add(event, "obelus_inks_where_it_pencilled", ObelusTests::inks);
        add(event, "obelus_struck_at_the_pencil_reels_at_the_ink", ObelusTests::reels);
        add(event, "obelus_placed_blocks_shut_nothing", ObelusTests::placed);
        add(event, "obelus_doubts_a_corner_with_somebody_in_it", ObelusTests::corner);
        add(event, "unicorn_struck_stands_at_bay", BayTests::struck);
        add(event, "unicorn_believes_you_once", BayTests::truce);
        add(event, "unicorn_takes_its_gifts_back_and_gives_them_again", BayTests::gifts);
        add(event, "unicorn_charge_takes_what_you_have", BayTests::charge);
        add(event, "hinderer_ignores_a_glance", HindererTests::glance);
        add(event, "hinderer_fooled_three_times_gives_up", HindererTests::fooled);
        add(event, "hinderer_turns_into_what_it_gives", HindererTests::shrinks);
        add(event, "hinderer_learns_once", HindererTests::trusts);
        add(event, "hinderer_stays_while_stood_on", HindererTests::stood);
        add(event, "kine_sixty_sheaves_hold_one_two_minutes", KineTests::sixty);
        add(event, "kine_never_two_at_a_door", KineTests::doors);
        add(event, "kine_swallow_a_stack_at_a_time", KineTests::bread);
        add(event, "kine_give_back_ten_sheaves_and_a_cow", KineTests::back);
        add(event, "kine_line_can_be_stood_out_of", KineTests::line);
        add(event, "hermit_sits_while_anybody_is_in", HermitTests::sits);
        add(event, "hermit_squeeze_spares_the_doorway", HermitTests::squeezes);
        add(event, "hermit_claw_gives_way", HermitTests::claw);
        add(event, "hermit_tail_is_worth_twice_its_shell", HermitTests::tail);
        add(event, "hermit_wears_every_house", HermitTests::houses);
        add(event, "hermit_raps_somebody_out", HermitTests::raps);
        add(event, "mill_sail_takes_somebody_to_its_cap", MillTests::rides);
        add(event, "mill_lattice_throws_flat", MillTests::lattice);
        add(event, "mill_hands_pass_somebody_round", MillTests::hands);
        add(event, "mill_chaff_stops_at_the_granary", MillTests::chaff);
        add(event, "mill_was_a_giant_if_hes_seen", MillTests::seen);
        add(event, "mill_was_a_mill_if_he_isnt", MillTests::unseen);
        add(event, "dragon_seal_wants_the_golden_chain", DragonTests::sealed);
        add(event, "beetle_starts_when_its_crust_is_struck", BeetleTests::struck);
        add(event, "hinderer_sits_in_a_doorway", HindererTests::doorway);
        VesselTests.register(event);
        add(event, "procession_edges", ProcessionTests::edges);
        add(event, "procession_crossings", ProcessionTests::crossings);
        add(event, "procession_loose", ProcessionTests::loose);
        add(event, "procession_rouses", ProcessionTests::rouses);
        add(event, "procession_rakes", ProcessionTests::rakes);
        add(event, "procession_lunges", ProcessionTests::lunges);
        add(event, "procession_goes_over", ProcessionTests::overs);
        add(event, "procession_snatches", ProcessionTests::snatches);
        add(event, "procession_lashes", ProcessionTests::lashes);
        add(event, "procession_swings", ProcessionTests::swings);
        add(event, "procession_plunges", ProcessionTests::plunges);
        add(event, "procession_cut", ProcessionTests::cut);
        add(event, "procession_hands", ProcessionTests::hands);
        add(event, "procession_takes", ProcessionTests::takes);
        add(event, "procession_changes", ProcessionTests::changes);
        add(event, "procession_rounds", ProcessionTests::rounds);
        add(event, "procession_dodges", ProcessionTests::dodges);
        add(event, "face_rises_before_it_wakes", FaceTests::rises);
        add(event, "face_counts_eyes_pupils_and_skin", FaceTests::counted);
        add(event, "face_blinks_on_who_stays", FaceTests::blinks);
        add(event, "face_shakes_off_a_pillar", FaceTests::pillar);
        add(event, "face_gale_and_its_nose", FaceTests::gale);
        add(event, "face_speaks_a_puff_a_word", FaceTests::words);
        add(event, "face_sinks_when_beaten", FaceTests::opened);
        add(event, "face_sinks_when_left", FaceTests::sinks);
        add(event, "watcher_comes_to_the_crowned", WatcherTests::sits);
        add(event, "watcher_is_caught_in_a_shards_light", WatcherTests::caught);
        add(event, "watcher_rings_one_shard_and_waits_by_none", WatcherTests::teaches);
        add(event, "watcher_takes_the_shorter_way", WatcherTests::crosses);
        add(event, "watcher_takes_their_last_hearts", WatcherTests::takes);
        add(event, "watcher_leaves_holes", WatcherTests::crumbles);
        add(event, "watcher_dies_wherever_its_shown", WatcherTests::last);
        add(event, "watcher_hauls_back_whoever_runs", WatcherTests::flees);
        add(event, "watcher_shards_ring_by_hand_and_arrow", WatcherTests::rings);
        add(event, "watcher_climbs_after_them", WatcherTests::climbs);
        add(event, "face_changes_at_half", FaceTests::changes);
        add(event, "face_calls_a_lamp", FaceTests::calls);
        add(event, "face_sinks_from_its_second_form", FaceTests::sunk);
        add(event, "face_has_room_to_rise", FaceTests::places);
        add(event, "lilith_counts_only_carried_light", LilithTests::counted);
        add(event, "lilith_minds_blows_and_meals", LilithTests::minds);
        add(event, "lilith_points_at_lights", LilithTests::points);
        add(event, "lilith_owl_steals", LilithTests::owl);
        add(event, "lilith_stands_at_88", LilithTests::stands);
        add(event, "lilith_mother_is_what_is_lit", LilithTests::parts);
        add(event, "lilith_sweep_has_two_ways_out", LilithTests::sweep);
        add(event, "lilith_stoops_on_the_strip", LilithTests::stoop);
        add(event, "lilith_turns_and_spits", LilithTests::turn);
        add(event, "lilith_boards_heal_four_times", LilithTests::boards);
        add(event, "lilith_kills_who_runs", LilithTests::runs);
        add(event, "lilith_friend_is_a_candle", LilithTests::friend);
        add(event, "lilith_all_of_it", LilithTests::whole);
        add(event, "hunter_sinks_with_no_ring", HunterTests::sinks);
        add(event, "chashmal_rain_washes_oil_off", ChashmalimTests::washed);
        add(event, "lairs_are_where_their_islands_are", FightGameTests::lairs);
        add(event, "boar_first_cup_is_owed", FightGameTests::firstCup);
        add(event, "dragon_is_stopped_at_the_end_of_its_chain", DragonTests::held);
        add(event, "dragon_is_bound_by_three_stakes", DragonTests::bound);
        add(event, "dragon_wounds_lift_one_notch", DragonTests::wounds);
        add(event, "dragon_heave_can_be_outrun", DragonTests::outrun);
        add(event, "dragon_worries_rings_near_and_far", DragonTests::worries);
        add(event, "dragon_sweep_spares_the_niches", DragonTests::niches);
        add(event, "vintner_cup_is_his_armour", VintnerTests::cup);
        add(event, "vintner_honours_one_cup_a_toast", VintnerTests::pledge);
        add(event, "vintner_guests_rise_unless_burned", VintnerTests::guests);
        add(event, "vintner_beam_empties_his_cup", VintnerTests::rope);
        add(event, "vintner_drinks_off_the_floor", VintnerTests::pools);
        add(event, "vintner_burns_in_three_places", VintnerTests::burns);
        add(event, "vintner_unburned_gets_up", VintnerTests::rises);
        add(event, "ziz_puts_strays_back_twice", ZizTests::strays);
        add(event, "ziz_catches_whoever_falls", ZizTests::falls);
        add(event, "ziz_burns_a_feather_a_rod", ZizTests::rods);
        add(event, "ziz_settles_and_leaves_two_hearts", ZizTests::settles);
        add(event, "ziz_lets_go_for_a_hurt_foot", ZizTests::foot);
        add(event, "swallower_keeps_one_mark_for_one_place", SwallowerTests::marks);
        add(event, "swallower_heave_finds_whoever_stayed", SwallowerTests::heaves);
        add(event, "swallower_stone_saves_what_came_before", SwallowerTests::stone);
        add(event, "swallower_costs_no_more_than_seven_hearts", SwallowerTests::inside);
        add(event, "swallower_back_takes_blows_at_once", SwallowerTests::back);
        add(event, "swallower_gives_back_six_bells", SwallowerTests::draught);
        add(event, "astrologer_wants_a_fire_in_the_cup", AstrologerTests::cup);
        add(event, "astrologer_loses_one_star_for_each_fall", AstrologerTests::star);
        add(event, "astrologer_hole_in_the_belt_is_open", AstrologerTests::belt);
        add(event, "astrologer_is_lost_the_first_time", AstrologerTests::lost);
        add(event, "astrologer_sky_rakes_the_arcs", AstrologerTests::rakes);
        add(event, "astrologer_every_gap_has_room", AstrologerTests::gaps);
        add(event, "astrologer_heir_is_fed", AstrologerTests::feeds);
        add(event, "astrologer_heir_ends_on_the_last_star", AstrologerTests::starves);
        add(event, "astrologer_hole_goes_under_the_world", AstrologerTests::hole);
        add(event, "astrologer_heir_pulls_everything_loose", AstrologerTests::tide);
        add(event, "astrologer_heir_eats_what_lies_about", AstrologerTests::eats);
        add(event, "astrologer_heir_burns_what_it_sees", AstrologerTests::flare);
        add(event, "astrologer_heir_throws_where_they_were", AstrologerTests::thrown);
        add(event, "astrologer_heir_stamps_the_floor_down", AstrologerTests::stamps);
        add(event, "astrologer_heir_never_thrice", AstrologerTests::thrice);
        add(event, "astrologer_no_blow_takes_much", AstrologerTests::blows);
        add(event, "astrologer_nor_off_him", AstrologerTests::struck);
        add(event, "astrologer_comes_back_whole", AstrologerTests::leaves);
        add(event, "astrologer_forgets_while_nothing_runs", AstrologerTests::stoodStill);
        add(event, "astrologer_heir_ebbs_once", AstrologerTests::ebbs);
        add(event, "felt_dark_is_smoke_in_lamplight", FeltDarkTests::hood);
        add(event, "felt_dark_puts_a_lamp_out", FeltDarkTests::snuffs);
        add(event, "felt_dark_bends_over_a_covered_lamp", FeltDarkTests::covered);
        add(event, "felt_dark_wall_can_be_stepped_out_of", FeltDarkTests::wall);
        add(event, "felt_dark_swallows_the_lamps", FeltDarkTests::takes);
        add(event, "felt_dark_flames_can_be_taken_home", FeltDarkTests::flames);
        add(event, "coverer_mounds_can_be_pulled", CovererTests::pulls);
        add(event, "coverer_arrows_find_the_unwatched", CovererTests::arrows);
        add(event, "coverer_covers_it_all_again", CovererTests::marks);
        add(event, "coverer_casts_a_pall", CovererTests::casts);
        add(event, "coverer_smothers_whoever_crowds_it", CovererTests::smothers);
        add(event, "coverer_has_nothing_under_it", CovererTests::ends);
        add(event, "frog_king_trades_a_sword_for_a_frog", FrogTests::trades);
        add(event, "frog_king_tongue_can_be_stepped_out_of", FrogTests::misses);
        add(event, "frog_king_sends_things_after_whoever_left", FrogTests::returns);
        add(event, "frog_king_plague_costs_one_go", FrogTests::plague);
        add(event, "frog_king_splits_at_half", FrogTests::splits);
        add(event, "frog_king_gives_everything_back", FrogTests::ends);
        add(event, "glutton_takes_bread_and_can_be_stopped", GluttonTests::feeds);
        add(event, "glutton_refused_comes_down", GluttonTests::refused);
        add(event, "glutton_never_eats_what_the_dead_had", GluttonTests::snatches);
        add(event, "glutton_sags_once_at_each_size", GluttonTests::sizes);
        add(event, "glutton_eats_the_second_rod", GluttonTests::rods);
        add(event, "glutton_spills_what_it_held", GluttonTests::ends);
        add(event, "ladon_a_sneaker_wakes_nothing", LadonTests::sneaks);
        add(event, "ladon_seven_can_be_carried_out", LadonTests::seven);
        add(event, "ladon_shuts_only_whoever_woke_the_last", LadonTests::eighth);
        add(event, "ladon_sees_whoever_stands_in_front", LadonTests::sees);
        add(event, "bosses_that_have_not_settled_stop_nobody_digging", FightGameTests::unsettled);
        add(event, "atalanta_catches_whoever_throws_nothing", AtalantaTests::nothing);
        add(event, "atalanta_is_beaten_with_three_apples", AtalantaTests::three);
        add(event, "atalanta_is_no_slower_for_the_quick", AtalantaTests::quick);
        add(event, "atalanta_takes_a_leg", AtalantaTests::lames);
        add(event, "rests_by_what_it_gives", FightGameTests::rests);
        add(event, "atalanta_stops_for_a_flier", AtalantaTests::flies);
        add(event, "general_is_never_beaten_twice_by_one_thing", GeneralTests::proves);
        add(event, "general_is_hurt_by_the_ground", GeneralTests::ground);
        add(event, "general_scorched_will_not_burn", GeneralTests::burns);
        add(event, "general_lunges_over_an_edge", GeneralTests::lunges);
        add(event, "argus_shuts_two_eyes_a_second", ArgusTests::pitch);
        add(event, "argus_can_be_robbed_asleep", ArgusTests::phrase);
        add(event, "argus_blind_side", ArgusTests::blind);
        add(event, "argus_silences", ArgusTests::silence);
        add(event, "argus_drives", ArgusTests::drive);
        add(event, "argus_brings_down_a_flier", ArgusTests::flier);
        add(event, "rider_knows_a_fight_from_a_pet", RiderTests::peace);
        add(event, "rider_has_a_safe_side", RiderTests::pass);
        add(event, "rider_goes_dark_once_in_a_while", RiderTests::dark);
        add(event, "rider_comes_in_off_the_air", RiderTests::comes);
        add(event, "hunter_hears_steps_and_not_sneaking", HunterTests::hears);
        add(event, "hunter_strikes_the_ring", HunterTests::strikes);
        add(event, "hunter_can_be_led_round_a_rib", HunterTests::led);
        add(event, "hunter_splits_and_then_joins", HunterTests::two);
        add(event, "hunter_must_be_stopped_at_the_last", HunterTests::ends);
        add(event, "eel_mother_comes_for_the_egg", EelMotherTests::egg);
        add(event, "eel_mother_lets_go_of_it", EelMotherTests::blows);
        add(event, "eel_mother_goes_home", EelMotherTests::home);
        add(event, "eel_mother_shoulders_a_hatch", EelMotherTests::hatch);
        add(event, "moon_man_comes_at_the_half", MoonManTests::called);
        add(event, "moon_man_is_put_out_a_quarter_at_a_time", MoonManTests::quarters);
        add(event, "moon_man_puts_out_only_moonstone", MoonManTests::dark);
        add(event, "moon_man_sits_when_its_all_burned", MoonManTests::burned);
        add(event, "calf_wakes_for_gold", CalfTests::dish);
        add(event, "calf_blow_comes_back_on_the_next_set", CalfTests::echo);
        add(event, "calf_strikes_where_theyre_looking", CalfTests::looks);
        add(event, "calf_dark_gold_takes_a_third", CalfTests::parts);
        add(event, "calf_is_ground_against_the_dance", CalfTests::ground);
        add(event, "amanuensis_starts_at_a_blow", AmanuensisTests::starts);
        add(event, "amanuensis_wet_word_smudges", AmanuensisTests::smudges);
        add(event, "amanuensis_echo_finds_the_next_line", AmanuensisTests::echo);
        add(event, "amanuensis_presses_only_fliers", AmanuensisTests::presses);
        add(event, "amanuensis_weighs_what_was_done", AmanuensisTests::weighs);
        add(event, "wrestler_leaves_whoever_lies_still", WrestlerTests::still);
        add(event, "wrestler_held_till_morning", WrestlerTests::morning);
        add(event, "wrestler_gets_out_of_a_door", WrestlerTests::door);
        add(event, "wrestler_lames_and_never_kills", WrestlerTests::lames);
        add(event, "wrestler_brings_down_fliers_and_shields", WrestlerTests::brings);
        add(event, "chashmalim_open_to_the_silent_one", ChashmalimTests::wakes);
        add(event, "concordancer_comes_for_your_own_book", ConcordancerTests::book);
        add(event, "concordancer_cites_the_blade", ConcordancerTests::blade);
        add(event, "concordancer_is_refuted", ConcordancerTests::refuted);
        add(event, "concordancer_keeps_you_from_eating", ConcordancerTests::meal);
        add(event, "concordancer_under_his_own_shelf", ConcordancerTests::shelf);
        add(event, "concordancer_brings_a_row_down", ConcordancerTests::falls);
        add(event, "unkindness_goes_into_the_next", UnkindnessTests::next);
        add(event, "unkindness_loses_two_at_a_time", UnkindnessTests::two);
        add(event, "unkindness_is_starved", UnkindnessTests::piece);
        add(event, "unkindness_stoops_where_you_stood", UnkindnessTests::stoops);
        add(event, "unkindness_sends_its_eyes", UnkindnessTests::eyes);
        add(event, "unkindness_mobs_who_it_cant_reach", UnkindnessTests::aloft);
        add(event, "chashmalim_take_turns", ChashmalimTests::turns);
        add(event, "chashmalim_only_so_much_in_a_silence", ChashmalimTests::most);
        add(event, "chashmalim_fence_and_the_pause_after", ChashmalimTests::fence);
        add(event, "chashmalim_last_word", ChashmalimTests::last);
        add(event, "abaddon_never_repeats_and_keeps_its_second_forms_back", AbaddonTests::chooses);
        add(event, "abaddon_sweep_is_stepped_through", AbaddonTests::sweeps);
        add(event, "abaddon_level_wheel_is_jumped", AbaddonTests::levels);
        add(event, "abaddon_stoop_lifts_straight_off", AbaddonTests::stoops);
        add(event, "abaddon_corona_is_stood_in", AbaddonTests::crowns);
        add(event, "abaddon_casts_them_against_a_wall", AbaddonTests::casts);
        add(event, "abaddon_minds_somebody_who_stands_still", AbaddonTests::minds);
        add(event, "lamp_eater_shadow_lets_mares_in", LampEaterTests::shadow);
        add(event, "lamp_eater_is_knocked_out_and_thrown_off", LampEaterTests::rings);
        add(event, "lamp_eater_stoops_at_a_lantern", LampEaterTests::stoops);
        add(event, "lamp_eater_is_the_lamp_in_the_end", LampEaterTests::lit);
        add(event, "separator_shows_each_their_side", SeparatorTests::sides);
        add(event, "separator_edge_bears_only_soft_steps", SeparatorTests::falls);
        add(event, "separator_foul_one_goes_out", SeparatorTests::foul);
        add(event, "separator_turns_the_edge", SeparatorTests::turns);
        add(event, "knight_rides_the_outermost_sound_lane", KnightTests::lanes);
        add(event, "knight_throws_and_sends_home", KnightTests::thrown);
        add(event, "knight_calls_a_foul", KnightTests::fouls);
        add(event, "knight_is_beaten_in_three", KnightTests::won);
        add(event, "beetle_long_turn_can_be_walked_against", BeetleTests::turn);
        add(event, "beetle_goes_by_a_little_sun", BeetleTests::sun);
        add(event, "beetle_miss_opens_a_rift", BeetleTests::rift);
        add(event, "beetle_fifth_rift_costs_a_fifth", BeetleTests::fifth);
        add(event, "beetle_can_be_stopped_mending", BeetleTests::mend);
        add(event, "beetle_runs_after_its_ember", BeetleTests::ember);
        add(event, "beetle_leaves_the_ember", BeetleTests::ends);
        add(event, "smith_blade_takes_three_cracks_well_apart", SmithTests::cracks);
        add(event, "smith_bar_can_be_spoiled_once", SmithTests::spoils);
        add(event, "smith_loses_no_more_than_his_share", SmithTests::share);
        add(event, "smith_answers_arrows_with_a_door", SmithTests::door);
        add(event, "smith_makes_his_last_of_what_broke", SmithTests::master);
        add(event, "smith_leaves_a_place_to_stand", SmithTests::safe);
    }

    static void add(RegisterGameTestsEvent event, String name, Consumer<GameTestHelper> body) {
        String id = "fight_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                event.registerEnvironment(DarkTorchMod.id(id)), Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 1600, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    interface Each<T> {
        void tick(T boss, ServerPlayer p, int since);
    }

    /** A wide earth floor, a boss in the middle of it, and somebody ten blocks south who can't be killed. {@code each} is run every tick from the first. */
    static <T extends Fight<?>> void ring(GameTestHelper helper, EntityType<T> type, int wide, Each<T> each) {
        ServerPlayer p = TiferetGameTests.hall(helper);
        TiferetGameTests.hold(helper, 2 + wide / 16);
        ServerLevel level = helper.getLevel();
        Vec3 middle = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
        BlockPos o = BlockPos.containing(middle);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-wide, -1, -wide), o.offset(wide, 10, wide))) level.setBlock(q, q.getY() < o.getY() ? Blocks.DIRT.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        Vec3 stands = middle.add(0, 0, 10);
        Object[] boss = new Object[1];
        int[] since = {0}, ticked = {0};
        helper.onEachTick(() -> {
            if (p.isRemoved()) return;
            p.setHealth(p.getMaxHealth());
            if (since[0] == 0) p.snapTo(stands.x, stands.y, stands.z);
            if (boss[0] == null) {
                if (level.isPositionEntityTicking(o) && helper.getTick() > 3) {
                    alone(level, p);
                    T b = Fights.place(level, type, middle, 0);
                    if (b.arena() != null) b.arena().now(level, o);
                    b.join(p);
                    boss[0] = b;
                }
                return;
            }
            @SuppressWarnings("unchecked") T b = (T) boss[0];
            // On a slow machine its ground can be late, and then it stands still while the test's clock goes on. This goes by its clock.
            if (since[0] > 0 && !b.isRemoved() && b.tickCount == ticked[0]) return;
            ticked[0] = b.tickCount;
            each.tick(b, p, since[0]++);
        });
    }

    /** Clears away whoever and whatever the tests before this one left standing about. Every fight test is a batch of its own, so nothing here is still in use. */
    static void alone(ServerLevel level, ServerPlayer p) {
        for (ServerPlayer o : List.copyOf(level.players())) if (o != p) o.discard();
        for (var e : level.getEntities(p, p.getBoundingBox().inflate(90), e -> !(e instanceof ServerPlayer))) e.discard();
    }

    static void done(GameTestHelper helper, Fight<?> boss, ServerPlayer p) {
        AABB all = boss.getBoundingBox().inflate(60);
        boss.discard();
        for (var e : helper.getLevel().getEntities(p, all, e -> !(e instanceof ServerPlayer))) e.discard();
        p.discard();
        helper.succeed();
    }

    /** Hits it past whatever would stop a second blow in the same moment. */
    static void wound(Fight<?> b, ServerPlayer p, double worth) {
        b.damageCooldownTime = 0;
        b.hurtServer((ServerLevel) b.level(), b.level().damageSources().playerAttack(p), (float) worth);
    }

    /** Beaten, the Smith leaves three chests' worth and is gone for as many days as his numbers say. */
    private static void rests(GameTestHelper helper) {
        int[] since = {0};
        ring(helper, FightMobs.SMITH.get(), 22, (b, p, t) -> {
            if (t == 1) b.lair("smith/test" + b.getId());
            if (t < 2) return;
            String key = "smith/test" + b.getId();
            if (t == 2) b.kill(helper.getLevel());
            if (!b.isRemoved()) return;
            double away = Lairs.away(helper.getLevel(), key);
            check(helper, away > 2.9 && away <= 3, "he should be gone three days: " + away);
            check(helper, !helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, b.getBoundingBox().inflate(6)).isEmpty(), "and leave something");
            done(helper, b, p);
        });
    }

    /** Whoever stands on a boss's island is on it as far as its boss is concerned: the map's coordinates aren't the world's. */
    private static void lairs(GameTestHelper helper) {
        AbyssMap map = new AbyssMap(5);
        for (Lairs.Lair l : Lairs.all()) {
            AbyssMap.Island is = null;
            for (int reach = 600; reach <= 9600 && is == null; reach *= 2)
                for (AbyssMap.Island i : map.islands(l.slab(), -reach, -reach, reach, reach, Slabs.MIN_Y, Slabs.MAX_Y)) if (l.has(i)) is = i;
            check(helper, is != null, l.name() + " has no island within 9,600 blocks");
            Vec3 real = new Vec3(is.x() + Slabs.realX(l.slab(), 0), is.y() + 1, is.z() + Slabs.realZ(l.slab(), 0));
            long hash = is.hash();
            check(helper, Lairs.about(map, l.slab(), real, 72, 40).stream().anyMatch(i -> i.hash() == hash && l.has(i) && Math.hypot(i.x() - real.x, i.z() - real.z) < 1), l.name() + " isn't found by somebody standing on its island at " + real);
        }
        helper.succeed();
    }

    /** Drunk, the Boar's called, and not at once. Poured, it never is. Only the first counts. */
    private static void firstCup(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_BOAR.get(), 20, (b, p, t) -> {
            if (t != 2) return;
            ServerLevel level = helper.getLevel();
            long now = level.getGameTime();
            String drunk = "first_cup/test" + now, poured = "first_cup/other" + now;
            check(helper, !FirstCup.up(level, drunk, now + 100_000), "nothing's owed till somebody drinks");
            check(helper, FirstCup.drinks(p, drunk) && !FirstCup.drinks(p, drunk), "only the first is owed");
            check(helper, !FirstCup.up(level, drunk, now + 1000) && FirstCup.up(level, drunk, now + 6000), "it should take from one minute to five");
            check(helper, !FirstCup.pours(p, drunk, p.blockPosition()), "it's too late to pour one then");
            check(helper, FirstCup.pours(p, poured, p.blockPosition()) && !FirstCup.drinks(p, poured), "once poured, the rest can be drunk");
            check(helper, !FirstCup.up(level, poured, now + 100_000), "and the Boar never comes");
            check(helper, b.act() == GreatBoar.Act.WASTES, "it shouldn't have woken yet: " + b.act());
            b.begins(level);
            check(helper, b.act() == GreatBoar.Act.CIRCLES, "called, it comes for them: " + b.act());
            done(helper, b, p);
        });
    }

    private static void worth(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_BOAR.get(), 20, (b, p, t) -> {
            if (t != 2) return;
            check(helper, b.pool() == 1200, "it should be worth 1200: " + b.pool());
            float had = b.left();
            wound(b, p, 60);
            check(helper, Math.abs(had - b.left() - 0.05) < 0.002, "sixty should be a twentieth of it: " + (had - b.left()));
            wound(b, p, 5000);
            check(helper, b.left() > 0.899, "it shouldn't lose more than a tenth in two seconds: " + b.left());
            done(helper, b, p);
        });
    }

    /** The body players see is worked out again on their side each tick, from the way it has turned: it can't lag behind the blow. */
    private static void square(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_BOAR.get(), 20, (b, p, t) -> {
            // Left to itself, as it is on a player's side: nothing here sets its body for it.
            if (t == 2) {
                b.setNoAi(true);
                b.yBodyRot = b.getYRot() + 70;
            }
            if (t != 4) return;
            float off = Math.abs(net.minecraft.util.Mth.wrapDegrees(b.yBodyRot - b.getYRot()));
            check(helper, off < 1, "standing still, its body should come round with it: " + off + " off");
            done(helper, b, p);
        });
    }

    private static void patches(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_BOAR.get(), 24, (b, p, t) -> {
            if (t < 2) return;
            if (t % 45 == 2) wound(b, p, 119);
            if (t < 100) return;
            int lost = (int) ((1 - b.left()) * 20 + 0.01);
            check(helper, lost >= 5 && b.beds().size() == lost, "a patch for each twentieth: lost " + lost + ", has " + b.beds().size());
            done(helper, b, p);
        });
    }

    private static void down(GreatBoar b, ServerPlayer p) {
        b.setHealth(b.getMaxHealth() * 0.05f);
        wound(b, p, 5000);
    }

    private static void rises(GameTestHelper helper) {
        int[] left = {0};
        ring(helper, FightMobs.GREAT_BOAR.get(), 24, (b, p, t) -> {
            if (t == 2) wound(b, p, 119);
            if (t == 4) {
                down(b, p);
                check(helper, b.act() == GreatBoar.Act.LIES && b.isAlive(), "it should lie down: " + b.act());
                left[0] = b.beds().size();
            }
            if (t == 100) {
                wound(b, p, 500);
                check(helper, b.act() == GreatBoar.Act.LIES, "nothing should reach it as petals: " + b.act());
            }
            if (t < 260) return;
            check(helper, b.form() == 1 && Math.abs(b.left() - left[0] / 20f) < 0.01, "it should be up with a twentieth for each of " + left[0] + ": " + b.left());
            check(helper, b.beds().isEmpty(), "it should have used them");
            done(helper, b, p);
        });
    }

    private static void burned(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_BOAR.get(), 24, (b, p, t) -> {
            if (t == 2) wound(b, p, 119);
            if (t == 4) down(b, p);
            if (t == 20) b.beds().forEach(BoarFlowers::light);
            if (t < 330) return;
            check(helper, b.isRemoved(), "with nothing left to rise from, it should be over: " + b.act());
            done(helper, b, p);
        });
    }

    private static void rooting(GameTestHelper helper) {
        int[] had = {0, 0};
        ring(helper, FightMobs.GREAT_BOAR.get(), 24, (b, p, t) -> {
            if (t < 2) return;
            // Nobody in front of it to be charged at.
            Vec3 behind = b.position().subtract(Vec3.directionFromRotation(0, b.getYRot()).scale(12));
            p.snapTo(behind.x, behind.y, behind.z);
            if (t % 45 == 2 && t < 180) wound(b, p, 119);
            if (b.act() == GreatBoar.Act.ROOTS && had[0] == 0) had[0] = b.beds().size();
            if (had[0] > 0 && b.act() != GreatBoar.Act.ROOTS && had[1]++ == 5) {
                check(helper, b.beds().size() == had[0], "there were " + had[0] + " and now " + b.beds().size());
                done(helper, b, p);
            }
            if (t > 180 && had[0] == 0 && t % 100 == 0) {
                // It hasn't gone to a bed yet: bring some together.
                Vec3 at = b.beds().getFirst().position();
                for (int k = 0; k < b.beds().size(); k++) b.beds().get(k).teleportTo(at.x + k % 3 * 3.2, at.y, at.z + k / 3 * 3.2);
                // And send it there, since how soon it would go by itself is up to chance.
                b.act(GreatBoar.Act.TENDS);
            }
        });
    }

    private static void charge(GreatBoar b, ServerPlayer p, int t) {
        if (t == 2) {
            wound(b, p, 10);
            b.does("CHARGE");
        }
    }

    private static void stone(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_BOAR.get(), 28, (b, p, t) -> {
            if (t == 1) for (BlockPos q : BlockPos.betweenClosed(p.blockPosition().offset(-9, 0, 5), p.blockPosition().offset(9, 5, 6))) helper.getLevel().setBlock(q, Blocks.STONE.defaultBlockState(), 2);
            charge(b, p, t);
            // Out from in front of it, once it can't turn.
            if (t == 2 + GreatBoar.LOCKS + 3) p.snapTo(p.getX() + 6, p.getY(), p.getZ());
            check(helper, t < 120, "it never stuck: " + b.act());
            if (b.act() == GreatBoar.Act.STUCK) done(helper, b, p);
        });
    }

    private static void lane(GameTestHelper helper) {
        float[] lost = {0, 0};
        int[] turn = {0, 0};
        ring(helper, FightMobs.GREAT_BOAR.get(), 28, (b, p, t) -> {
            charge(b, p, t);
            // Once it can't turn, whenever that is.
            if (b.act() == GreatBoar.Act.PAWS && ++turn[0] == GreatBoar.LOCKS + 3) p.snapTo(p.getX() + 5, p.getY(), p.getZ());
            if (b.act() == GreatBoar.Act.CHARGES) {
                turn[1]++;
                lost[1] = Math.max(lost[1], p.getMaxHealth() - p.getHealth());
            }
            // It can run as far as the next test's walls, and stick in those.
            if (b.act() == GreatBoar.Act.SKIDS || b.act() == GreatBoar.Act.BLOWN || b.act() == GreatBoar.Act.STUCK) {
                check(helper, turn[1] > 10, "it hardly ran: " + turn[1]);
                done(helper, b, p);
            }
            check(helper, b.act() != GreatBoar.Act.SWINGS, "it hit somebody five blocks to the side");
            check(helper, t < 150, "it never came to the end of its run: " + b.act());
        });
    }

    private static void fuse(GameTestHelper helper) {
        BoarFlowers[] all = new BoarFlowers[5];
        ring(helper, FightMobs.GREAT_BOAR.get(), 24, (b, p, t) -> {
            if (t == 2) {
                // Two patches sixteen blocks apart, with a charge's bramble between them.
                for (int k = 0; k < 5; k++) all[k] = BoarFlowers.lay(helper.getLevel(), b.position().add(-8 + k * 4, 0, -8), 0, k > 0 && k < 4);
                all[0].light();
            }
            if (t < 60) return;
            check(helper, all[4].isRemoved() || all[4].burning(), "the fire never got across");
            done(helper, b, p);
        });
    }

    /** One of each boss that has no place yet, as in land that's loaded but not ticking, while somebody digs beside them. */
    private static void unsettled(GameTestHelper helper) {
        var level = helper.getLevel();
        var p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        var at = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        level.setBlockAndUpdate(at, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState());
        List<net.minecraft.world.entity.Entity> all = new ArrayList<>();
        for (var type : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE) {
            if (!net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals(darktorch.DarkTorchMod.MODID)) continue;
            var e = type.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            if (!(e instanceof darktorch.fight.Fight<?>)) continue;
            e.snapTo(net.minecraft.world.phys.Vec3.atCenterOf(at));
            all.add(e);
        }
        check(helper, all.size() > 10, "bosses: " + all.size());
        var dir = net.minecraft.core.Direction.UP;
        net.neoforged.neoforge.common.CommonHooks.onLeftClickBlock(p, at, dir, net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
        boolean dug = p.gameMode.destroyBlock(at);
        all.forEach(net.minecraft.world.entity.Entity::discard);
        p.discard();
        check(helper, dug && level.getBlockState(at).isAir(), "the block should be dug");
        helper.succeed();
    }
}
