package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.relic.CaughtStarItem;
import darktorch.relic.RelicItem;
import darktorch.relic.RelicSlot;
import darktorch.relic.Relics;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import java.util.List;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What the relics do, one by one, and how they're worn. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class RelicGameTests {
    private RelicGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("relics"));
        add(event, env, "are_put_on_by_use", RelicGameTests::putOn);
        add(event, env, "wings_go_over_armour", RelicGameTests::wings);
        add(event, env, "swap_when_the_place_is_taken", RelicGameTests::swap);
        add(event, env, "drop_on_death", RelicGameTests::drop);
        add(event, env, "the_lost_keeps_what_despawns", RelicGameTests::theLost);
        add(event, env, "the_lost_keeps_one_copy_of_a_unique_relic", RelicGameTests::theLostUnique);
        add(event, env, "scarabs_add_hearts", RelicGameTests::scarabs);
        add(event, env, "cestus_adds_a_point_to_every_blow", RelicGameTests::cestus);
        add(event, env, "albatross_never_drowns", RelicGameTests::albatross);
        add(event, env, "full_quiver_spends_no_plain_arrow", RelicGameTests::quiver);
        add(event, env, "phoenix_feather_burns_and_rises_once", RelicGameTests::phoenix);
        add(event, env, "gold_lacquer_mends_in_gold", RelicGameTests::lacquer);
        add(event, env, "moon_boots_lighten_you", RelicGameTests::moonBoots);
        add(event, env, "moon_mask_waxes_and_stays_on", RelicGameTests::moonMask);
        add(event, env, "bare_feet_mend_on_the_earth", RelicGameTests::bareFeet);
        add(event, env, "sidearm_fires_six_then_reloads", RelicGameTests::sidearm);
        add(event, env, "clerks_crown_decrees_bind_everyone", RelicGameTests::clerk);
        add(event, env, "beak_keeps_a_breath_and_breathes_it_out", RelicGameTests::beak);
        add(event, env, "second_hand_strikes_again_where_you_struck", RelicGameTests::secondHand);
        add(event, env, "water_of_lethe_forgets_the_way", RelicGameTests::lethe);
        add(event, env, "sleepwalker_walks_away_and_is_followed", RelicGameTests::sleepwalker);
        add(event, env, "folding_boat_sails_lava_and_folds", RelicGameTests::boat);
        add(event, env, "hermit_carries_works_and_shuts", RelicGameTests::hermit);
        add(event, env, "canary_stops_for_a_trap_and_a_shot", RelicGameTests::canary);
        add(event, env, "crown_of_tithes_takes_tribute_and_its_tenth", RelicGameTests::crownOfTithes);
        add(event, env, "divider_makes_two_halves", RelicGameTests::divider);
        add(event, env, "little_ark_takes_two_of_a_kind_and_packs_up", RelicGameTests::ark);
        add(event, env, "brass_choir_sings_and_closes_wings", RelicGameTests::choir);
        add(event, env, "battery_fires_at_what_moves_above", RelicGameTests::battery);
        add(event, env, "mustard_seed_halves_you", RelicGameTests::mustardSeed);
        add(event, env, "ogs_measure_swells_what_you_strike", RelicGameTests::ogsMeasure);
        add(event, env, "scrip_keeps_the_first_slot", RelicGameTests::scrip);
        add(event, env, "unspent_charge_comes_back", RelicGameTests::unspentCharge);
        add(event, env, "hindering_step_raises_walls", RelicGameTests::hinderingStep);
        add(event, env, "black_sun_pulls_and_crushes", RelicGameTests::blackSun);
        add(event, env, "carps_tail_flops_on_land", RelicGameTests::carp);
        add(event, env, "michaels_sword_burns_and_strikes_all_round", RelicGameTests::michaelsSword);
        add(event, env, "whole_armour_lights_and_goes_cold", RelicGameTests::wholeArmour);
        add(event, env, "unicorns_bridle_calls_and_sends", RelicGameTests::bridle);
        add(event, env, "crown_of_the_wood_challenger_and_handover", RelicGameTests::woodCrown);
        add(event, env, "fletchers_pattern_stays_and_makes_arrows", RelicGameTests::fletcher);
        add(event, env, "clear_marble_64_a_day", RelicGameTests::marbleDay);
        add(event, env, "mile_a_minute_vine_grows_toward_the_mark", RelicGameTests::kudzu);
        add(event, env, "belt_of_truth_gear_never_breaks", RelicGameTests::beltOfTruth);
        add(event, env, "devourer_eats_a_relic_and_swallows", RelicGameTests::devourer);
        add(event, env, "grim_lies_on_your_things", RelicGameTests::grim);
        add(event, env, "the_wick_burns_and_keeps_off_the_dark", RelicGameTests::wick);
        add(event, env, "hind_sight_sees_behind_until_music", RelicGameTests::hindSight);
        add(event, env, "ringing_shard_stops_a_blow_and_shows", RelicGameTests::ringingShard);
        add(event, env, "queequegs_coffin_wakes_you_in_it", RelicGameTests::coffin);
        add(event, env, "pickpockets_gloves_take_from_behind", RelicGameTests::pickpocket);
        add(event, env, "stone_child_follows_and_gives", RelicGameTests::stoneChild);
        add(event, env, "childs_favor_wishes_a_relic_into_a_chest", RelicGameTests::childsFavor);
        add(event, env, "weather_eye_sees_where_it_lands", RelicGameTests::weatherEye);
        add(event, env, "golden_chain_forged_and_hauls", RelicGameTests::goldenChain);
        add(event, env, "alukah_forms_a_tool_for_a_heart", RelicGameTests::alukah);
        add(event, env, "winged_sandals_step_eight_times", RelicGameTests::sandals);
        add(event, env, "poisoner_turns_healing_to_harm", RelicGameTests::poisoner);
        add(event, env, "fig_leaf_is_netherite_alone", RelicGameTests::figLeaf);
        add(event, env, "backblast_blasts_and_throws_you_back", RelicGameTests::backblast);
        add(event, env, "four_rivers_turn_in_order", RelicGameTests::fourRivers);
        add(event, env, "araphel_flies_and_breeds", RelicGameTests::araphel);
        add(event, env, "bad_dream_turns_a_mob_on_its_kind", RelicGameTests::badDream);
        add(event, env, "coat_of_many_colours_takes_less_of_the_same", RelicGameTests::coat);
        add(event, env, "silver_swarm_mends_to_half_for_hunger", RelicGameTests::swarm);
        add(event, env, "pectoral_halves_harm_from_the_unharmed", RelicGameTests::pectoral);
        add(event, env, "twenty_pieces_of_silver_turn_a_mob_on_its_kind", RelicGameTests::silver);
        add(event, env, "helmet_of_salvation_keeps_the_head_clear", RelicGameTests::helmet);
        add(event, env, "void_sling_throws_a_free_pearl_every_3_seconds", RelicGameTests::sling);
        add(event, env, "iron_road_lays_free_rails", RelicGameTests::ironRoad);
        add(event, env, "poison_cylinder_gasses_mobs", RelicGameTests::cylinder);
        add(event, env, "hand_of_glory_burns_until_you_strike", RelicGameTests::glory);
        add(event, env, "red_tape_ties_a_mob_once_in_10_seconds", RelicGameTests::redTape);
        add(event, env, "passing_bell_stuns_on_its_ninth_toll", RelicGameTests::bell);
        add(event, env, "wedjat_sees_and_is_seen", RelicGameTests::wedjat);
        add(event, env, "drop_of_gall_ends_what_is_failing", RelicGameTests::gall);
        add(event, env, "offending_eye_kills_what_hurts_you", RelicGameTests::offendingEye);
        add(event, env, "jacobs_ladder_rises_to_the_first_block_and_goes", RelicGameTests::ladder);
        add(event, env, "votive_candle_burns_the_undead_two_at_a_time", RelicGameTests::candle);
        add(event, env, "shield_of_faith_swallows_one_arrow", RelicGameTests::shieldOfFaith);
        add(event, env, "burner_burns_until_three_kills", RelicGameTests::burner);
        add(event, env, "cruse_flasks_are_worth_nothing", RelicGameTests::cruse);
        add(event, env, "shoes_of_peace_press_no_plate", RelicGameTests::shoes);
        add(event, env, "ouroboros_pays_back_half", RelicGameTests::ouroboros);
        add(event, env, "lot_cast_holds_on_its_floor", RelicGameTests::lot);
        add(event, env, "cupped_hand_carries_a_source", RelicGameTests::cupped);
        add(event, env, "greaves_halve_knockback", RelicGameTests::greaves);
        add(event, env, "sandal_walks_on_magma", RelicGameTests::sandal);
        add(event, env, "tear_heals_the_still", RelicGameTests::tear);
        add(event, env, "hiding_place_comes_once_while_none_is_out", RelicGameTests::hidingPlaceGift);
        add(event, env, "hiding_place_turns_you_to_stone_and_a_step_opens_it", RelicGameTests::hidingPlace);
        add(event, env, "caught_star_burns_all_but_its_holder", RelicGameTests::star);
        add(event, env, "caught_star_drinks_lava", RelicGameTests::lava);
        add(event, env, "hourglass_slows", RelicGameTests::hourglass);
        add(event, env, "thread_is_tied_with_its_key", RelicGameTests::thread);
        add(event, env, "pinion_softens_a_fall", RelicGameTests::pinion);
        add(event, env, "pages_can_be_read", RelicGameTests::pages);
        add(event, env, "veil_halves_the_deads_sight", RelicGameTests::veil);
        add(event, env, "unique_relics_come_back_when_destroyed", RelicGameTests::unique);
        add(event, env, "a_unique_relic_can_be_recalled", RelicGameTests::recall);
        add(event, env, "halo_of_flame_runs_on_heat", RelicGameTests::heat);
        add(event, env, "rings_of_iarchas_and_the_week", RelicGameTests::rings);
        add(event, env, "balm_heals_five_hearts", RelicGameTests::balm);
        add(event, env, "talion_strikes_back", RelicGameTests::talion);
        add(event, env, "chests_roll_relics_by_grade_and_floor", RelicGameTests::chestRolls);
        add(event, env, "quality_of_mercy_spares_once", RelicGameTests::mercy);
        add(event, env, "thunder_band_takes_the_shock", RelicGameTests::band);
        add(event, env, "alicorn_clears_harm", RelicGameTests::alicorn);
        add(event, env, "nehushtan_heals_the_looker", RelicGameTests::nehushtan);
        add(event, env, "polycrates_ring_comes_back", RelicGameTests::polycrates);
        add(event, env, "relics_double_only_what_an_ore_gives", RelicGameTests::naturalDrops);
        add(event, env, "keraunos_strikes_enemies_and_feeds_mobs", RelicGameTests::keraunos);
        add(event, env, "spear_raises_one_lasting_island_a_day", RelicGameTests::spear);
        add(event, env, "kept_heart_pays_for_a_death", RelicGameTests::keptHeart);
        add(event, env, "clarent_eats_what_it_kills", RelicGameTests::clarent);
        add(event, env, "gauntlet_seals_and_restores", RelicGameTests::gauntlet);
        add(event, env, "gauntlet_gives_back_what_was_set_down", RelicGameTests::gauntletGives);
        add(event, env, "gauntlet_gives_back_once", RelicGameTests::gauntletOnce);
        add(event, env, "owls_stay_potions_are_water_walls_hold", RelicGameTests::smallFixes);
        add(event, event.registerEnvironment(DarkTorchMod.id("relics_gauntlet_fair")), "gauntlet_turns_shots_back_and_pays_fairly", RelicGameTests::gauntletFair);
        add(event, env, "charge_and_grim_news_are_kept_with_the_world", RelicGameTests::keptWithTheWorld);
        add(event, env, "proxy_keeps_what_it_holds_when_unloaded", RelicGameTests::proxyKeeps);
        add(event, env, "charge_waits_for_the_living_and_is_owed_from_the_void", RelicGameTests::chargeWaits);
        add(event, env, "stars_give_back_tridents_and_holes_go_to_the_void", RelicGameTests::starsAndHoles);
        add(event, env, "lamp_room_in_and_out", RelicGameTests::lamp);
        add(event, env, "soot_jar_shapes_spend_and_return", RelicGameTests::sootJar);
        add(event, env, "pareidolia_learns_a_desire", RelicGameTests::pareidolia);
        add(event, env, "pareidolia_hoards", RelicGameTests::hoards);
        add(event, env, "red_death_marks_and_bleeds", RelicGameTests::redDeath);
        add(event, env, "breastplate_caps_a_blow_then_dulls", RelicGameTests::breastplate);
        add(event, env, "clarent_wants_a_death", RelicGameTests::clarentWants);
        add(event, env, "moon_fragment_draws_everything_in", RelicGameTests::moon);
        add(event, env, "moon_fragment_bends_shots", RelicGameTests::moonShots);
        add(event, env, "moon_fragment_is_cheap_among_fifty", RelicGameTests::moonTime);
        add(event, env, "astrolabe_is_only_the_astrologers", RelicGameTests::astrolabe);
        add(event, env, "wheel_mite_mines_a_little", RelicGameTests::wheelMite);
        add(event, env, "reading_glass_counts_and_grows", RelicGameTests::readingGlass);
        add(event, env, "chance_is_certain_by_twice_its_odds", RelicGameTests::chance);
        // Alone in its own batch, since it forgets what every relic is keeping.
        add(event, event.registerEnvironment(DarkTorchMod.id("relics_worlds_apart")), "keep_nothing_into_the_next_world", RelicGameTests::worldsApart);
    }

    /** What relics keep in memory goes with the server that stops: a mark, a hiding, a debt, an echo, a cloud, a bell, shut wings, a duel's changed blocks and a growing vine. */
    private static void worldsApart(GameTestHelper helper, ServerPlayer p) {
        net.minecraft.server.level.ServerLevel level = helper.getLevel();
        darktorch.relic.RedDeath.mark(level, p);
        darktorch.relic.Sleepwalker.walk(p);
        Relics.putOn(p, new net.minecraft.world.item.ItemStack(Relics.OUROBOROS.get()));
        darktorch.relic.Ouroboros.took(p, 4);
        darktorch.relic.SecondHand.remember(p, p.position(), 2);
        darktorch.relic.HodRelics.open(level, p);
        darktorch.relic.HodRelics.ring(level, p);
        darktorch.relic.Wings.close(p, 200);
        check(helper, darktorch.relic.RedDeath.marked(p), "the mark should be kept while the world runs");
        check(helper, darktorch.relic.Sleepwalker.hidden(p), "the hiding should be kept while the world runs");
        check(helper, darktorch.relic.Ouroboros.owed(p) != 0, "the debt should be kept while the world runs");
        check(helper, darktorch.relic.SecondHand.pending(p), "the echo should be kept while the world runs");
        check(helper, darktorch.relic.HodRelics.about(p), "the cloud and bell should be kept while the world runs");
        check(helper, darktorch.relic.Wings.closed(p), "shut wings should stay shut while the world runs");
        // A duel that changed a block, and a vine just sown.
        BlockPos stone = helper.absolutePos(new BlockPos(0, 1, 0));
        level.setBlock(stone, Blocks.STONE.defaultBlockState(), 3);
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
        var duel = darktorch.relic.GauntletItem.challenge(p, z);
        duel.remember(stone, Blocks.STONE.defaultBlockState());
        level.setBlock(stone, Blocks.AIR.defaultBlockState(), 3);
        BlockPos sown = helper.absolutePos(new BlockPos(1, 1, 0));
        var g = darktorch.relic.MileAMinute.start(level, p, sown, p.position().add(0, 3, 0));
        check(helper, g != null && level.getBlockState(sown).is(Relics.KUDZU.get()), "a vine should grow");
        // The server stopping, while its world can still be written: the duel ends and puts its block back, and the vine dries to go.
        darktorch.relic.GauntletItem.endAll();
        darktorch.relic.MileAMinute.clear();
        check(helper, level.getBlockState(stone).is(Blocks.STONE) && !duel.on() && darktorch.relic.GauntletItem.of(p) == null, "the duel should end and put its block back");
        check(helper, level.getBlockState(sown).getValue(darktorch.relic.MileAMinute.Kudzu.DRY) && level.getBlockTicks().hasScheduledTick(sown, Relics.KUDZU.get()), "the vine should dry and be due to go");
        // And once it has stopped, nothing is carried into the next world.
        darktorch.relic.WorldState.forget();
        check(helper, !darktorch.relic.RedDeath.marked(p), "the mark should not reach another world, where it would keep them from healing");
        check(helper, !darktorch.relic.Sleepwalker.hidden(p), "the hiding should not reach another world, where creatures would ignore them");
        check(helper, darktorch.relic.Ouroboros.owed(p) == 0, "the debt should not reach another world");
        check(helper, !darktorch.relic.SecondHand.pending(p), "the echo should not fall in another world");
        check(helper, !darktorch.relic.HodRelics.about(p), "the cloud and bell should not reach another world");
        check(helper, !darktorch.relic.Wings.closed(p), "shut wings should not stay shut in another world");
        z.discard();
    }

    private static double far(Entity e, ServerPlayer p) {
        return e.position().add(0, e.getBbHeight() / 2, 0).distanceTo(p.position().add(0, p.getBbHeight() / 2, 0));
    }

    /** The pull: walkers, items, pets and other players come in, fliers lose most of their steering, and bosses, sitting pets and things too far off don't move. */
    private static void moon(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        Relics.putOn(p, new net.minecraft.world.item.ItemStack(Relics.MOON_FRAGMENT.get()));
        check(helper, darktorch.relic.MoonFragment.pull(1) == 0 && darktorch.relic.MoonFragment.pull(12) == 0 && Math.abs(darktorch.relic.MoonFragment.pull(4) * 20 - 3.0) < 1e-9, "4.5 a second at the side, 3 at 4 blocks, nothing at 12");
        var walker = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(7, 1, 1));
        var item = new net.minecraft.world.entity.item.ItemEntity(level, p.getX() - 5, p.getY() + 0.5, p.getZ(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK), 0, 0, 0);
        level.addFreshEntity(item);
        var pet = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.WOLF, new BlockPos(1, 1, 7));
        pet.tame(p);
        var sitter = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.WOLF, new BlockPos(1, 1, -5));
        sitter.tame(p);
        sitter.setOrderedToSit(true);
        var boss = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.WARDEN, new BlockPos(-5, 1, 1));
        var beyond = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 16));
        var stand = helper.spawn(net.minecraft.world.entity.EntityTypes.ARMOR_STAND, new BlockPos(-4, 1, 5));
        var flier = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.PHANTOM, new BlockPos(6, 5, 6));
        flier.setNoGravity(true);
        ServerPlayer other = player(helper);
        other.snapTo(p.getX() + 4, p.getY(), p.getZ() + 4);
        other.setOnGround(true);
        other.setDeltaMovement(Vec3.ZERO);
        try {
            double w = far(walker, p), i = far(item, p), d = far(pet, p), s = far(sitter, p), b = far(boss, p), y = far(beyond, p), f = far(flier, p), a = far(stand, p);
            flier.setDeltaMovement(new Vec3(0.4, 0, 0));
            darktorch.relic.MoonFragment.draws(level, p);
            check(helper, flier.getDeltaMovement().length() < 0.11, "a flier keeps a quarter of its steering: " + flier.getDeltaMovement());
            Vec3 pushed = other.getDeltaMovement();
            check(helper, pushed.x < 0 && pushed.z < 0, "another player is drawn in too: " + pushed);
            for (int t = 1; t < 40; t++) darktorch.relic.MoonFragment.draws(level, p);
            check(helper, far(walker, p) < w - 2, "a walker comes in: " + w + " to " + far(walker, p));
            check(helper, far(item, p) < i - 2, "an item comes in: " + i + " to " + far(item, p));
            check(helper, far(pet, p) < d - 2, "a pet comes in: " + d + " to " + far(pet, p));
            check(helper, far(flier, p) < f - 2, "a flier comes in: " + f + " to " + far(flier, p));
            check(helper, Math.abs(far(sitter, p) - s) < 1e-6, "a pet told to sit stays");
            check(helper, Math.abs(far(boss, p) - b) < 1e-6, "a boss is spared");
            check(helper, Math.abs(far(beyond, p) - y) < 1e-6, "past 12 blocks nothing moves");
            check(helper, Math.abs(far(stand, p) - a) < 1e-6, "an armour stand is not a creature, and stays");
            // Inside the plot, where nothing is in the way: it comes in and stops about 1.5 blocks off.
            walker.snapTo(helper.absoluteVec(new Vec3(0.2, 1, 0.2)));
            for (int t = 0; t < 400; t++) darktorch.relic.MoonFragment.draws(level, p);
            check(helper, far(walker, p) >= 1.4 && far(walker, p) < 1.7, "it stops about 1.5 blocks off: " + far(walker, p));
            check(helper, walker.getHealth() == walker.getMaxHealth() && walker.fallDistance == 0, "it does no harm");
        } finally {
            level.getServer().getPlayerList().remove(other);
            for (Entity e : List.of(walker, item, pet, sitter, boss, beyond, flier, stand)) e.discard();
        }
    }

    /** A shot that would miss by 2 blocks or less bends onto the wearer; a wider one, or a boss's, flies straight. */
    private static void moonShots(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        Relics.putOn(p, new net.minecraft.world.item.ItemStack(Relics.MOON_FRAGMENT.get()));
        Vec3 mid = p.position().add(0, p.getBbHeight() / 2, 0);
        java.util.function.BiFunction<Double, Entity, net.minecraft.world.entity.projectile.arrow.Arrow> shoot = (off, owner) -> {
            var a = new net.minecraft.world.entity.projectile.arrow.Arrow(level, mid.x - 8, mid.y, mid.z + off, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), null);
            if (owner != null) a.setOwner(owner);
            a.setDeltaMovement(new Vec3(2, 0, 0));
            level.addFreshEntity(a);
            return a;
        };
        var near = shoot.apply(1.5, null);
        var wide = shoot.apply(3.5, null);
        var boss = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.WARDEN, new BlockPos(-6, 1, -3));
        var bosses = shoot.apply(1.5, boss);
        // In the corner of the box searched, but 14 blocks off, coming straight at them.
        var far = new net.minecraft.world.entity.projectile.arrow.Arrow(level, mid.x - 10, mid.y, mid.z - 10, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), null);
        far.setDeltaMovement(new Vec3(2, 0, 2.3));
        level.addFreshEntity(far);
        try {
            darktorch.relic.MoonFragment.draws(level, p);
            Vec3 to = mid.subtract(near.position()).normalize(), v = near.getDeltaMovement();
            check(helper, v.normalize().dot(to) > 0.999 && Math.abs(v.length() - 2) < 1e-6, "a near miss bends onto them: " + v);
            check(helper, wide.getDeltaMovement().equals(new Vec3(2, 0, 0)), "a wide one flies straight: " + wide.getDeltaMovement());
            check(helper, bosses.getDeltaMovement().equals(new Vec3(2, 0, 0)), "a boss's flies straight");
            check(helper, far.getDeltaMovement().equals(new Vec3(2, 0, 2.3)), "and one still past 12 blocks is not touched");
        } finally {
            for (Entity e : List.of(near, wide, boss, bosses, far)) e.discard();
        }
    }

    /** Fifty creatures round a wearer: what one tick of the pull costs. */
    private static void moonTime(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        Relics.putOn(p, new net.minecraft.world.item.ItemStack(Relics.MOON_FRAGMENT.get()));
        List<Entity> crowd = new java.util.ArrayList<>();
        for (int k = 0; k < 50; k++) crowd.add(helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1 + (k % 10) - 5, 1, 1 + (k / 10) * 2 - 5)));
        try {
            for (int t = 0; t < 50; t++) darktorch.relic.MoonFragment.draws(level, p);
            long from = System.nanoTime();
            int moved = 0;
            for (int t = 0; t < 200; t++) moved += darktorch.relic.MoonFragment.draws(level, p);
            double each = (System.nanoTime() - from) / 200.0 / 1e6;
            DarkTorchMod.LOGGER.info("The Moon, a fragment: {} ms a tick with 50 creatures round the wearer ({} moved a tick)", String.format("%.3f", each), moved / 200);
            check(helper, each < 2, "a tick of the pull among fifty should stay under 2 ms: " + each);
        } finally {
            crowd.forEach(Entity::discard);
        }
    }

    /** The Astrolabe is in no chest now, and anyone may have one. (The Astrologer's drop is checked in astrologer_heir_ends_on_the_last_star.) */
    private static void astrolabe(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        check(helper, !((darktorch.relic.RelicItem) Relics.MAZZAROTH_ASTROLABE.get()).unique, "it should not be unique");
        check(helper, darktorch.relic.RelicLoot.RELICS.stream().noneMatch(r -> r.item() == Relics.MAZZAROTH_ASTROLABE), "no chest pool should give it");
        var with = new net.minecraft.world.level.storage.loot.LootParams.Builder(level).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, p.position()).create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        for (String chest : new String[] {"chokmah_observatory", "chokmah_nest"}) {
            var table = level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, DarkTorchMod.id("chests/" + chest)));
            for (int k = 0; k < 300; k++) for (var s : table.getRandomItems(with)) check(helper, !s.is(Relics.MAZZAROTH_ASTROLABE.get()), "the " + chest + " should not hold it");
        }
    }

    private static void wheelMite(GameTestHelper helper, ServerPlayer p) {
        var speed = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_BREAK_SPEED);
        double was = speed.getValue();
        Relics.putOn(p, new net.minecraft.world.item.ItemStack(Relics.WHEEL_MITE.get()));
        darktorch.relic.WheelMite.mines(p);
        check(helper, Math.abs(speed.getValue() - was * 1.03) < 1e-6, "it should mine 3% faster: " + was + " to " + speed.getValue());
        check(helper, ((darktorch.relic.RelicItem) Relics.WHEEL_MITE.get()).grade == darktorch.relic.Grade.HUSK, "it should be a husk");
        Relics.takeOff(p, Relics.WHEEL_MITE.get());
        darktorch.relic.WheelMite.mines(p);
        check(helper, Math.abs(speed.getValue() - was) < 1e-6, "and no faster once it is off: " + speed.getValue());
    }

    private static void readingGlass(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var glass = new net.minecraft.world.item.ItemStack(Relics.READING_GLASS.get());
        var a = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
        for (int k = 0; k < 25; k++) darktorch.relic.ReadingGlass.counts(glass, a);
        check(helper, darktorch.relic.ReadingGlass.kills(glass, a) == 25 && Math.abs(darktorch.relic.ReadingGlass.more(glass, a) - 0.02) < 1e-9, "25 zombies should be 2% more: " + darktorch.relic.ReadingGlass.more(glass, a));
        check(helper, darktorch.relic.ReadingGlass.more(glass, p) == 0, "players are not a kind");
        for (int k = 0; k < 2000; k++) darktorch.relic.ReadingGlass.counts(glass, a);
        check(helper, Math.abs(darktorch.relic.ReadingGlass.more(glass, a) - 0.2) < 1e-9, "never more than 20%");
        // A blow without the glass and the same blow with it, on two zombies alike.
        var b = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(0, 1, 2));
        a.hurtServer(level, level.damageSources().playerAttack(p), 5);
        float plain = a.getMaxHealth() - a.getHealth();
        Relics.putOn(p, glass);
        b.hurtServer(level, level.damageSources().playerAttack(p), 5);
        float more = b.getMaxHealth() - b.getHealth();
        check(helper, plain > 0 && Math.abs(more - plain * 1.2f) < 1e-3, "it should strike a fifth harder: " + plain + " then " + more);
        // A kill counts, on the glass worn.
        b.damageCooldownTime = 0;
        b.hurtServer(level, level.damageSources().playerAttack(p), 1000);
        var worn = Relics.worn(p).stream().filter(s -> s.is(Relics.READING_GLASS.get())).findFirst().orElseThrow();
        check(helper, darktorch.relic.ReadingGlass.kills(worn, b) == 2026, "the kill should be counted on the glass: " + darktorch.relic.ReadingGlass.kills(worn, b));
        a.discard();
    }

    private static void chance(GameTestHelper helper, ServerPlayer p) {
        while (darktorch.fight.Chance.missed(p, "test") < 7) if (darktorch.fight.Chance.wins(p, "test", 1000)) continue;
        check(helper, p.getPersistentData().getCompoundOrEmpty(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).getIntOr("darktorch_misses_test", 0) == 7, "the count should be kept with what survives death");
        check(helper, darktorch.fight.Chance.wins(p, "test", 4), "the eighth win in a row without it should give it");
        check(helper, darktorch.fight.Chance.missed(p, "test") == 0, "and start the count again");
        int got = 0;
        for (int k = 0; k < 4000; k++) if (darktorch.fight.Chance.wins(p, "test", 4)) got++;
        check(helper, got > 1000 && got < 1400, "about one in four, a little more for the luck: " + got);
    }

    private static int has(ServerPlayer p, Item w) {
        int n = p.getInventory().countItem(w);
        for (var i : p.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(16), i -> i.getItem().is(w))) n += i.getItem().getCount();
        return n;
    }

    private static void put(ServerPlayer p, ItemStack w, BlockPos on) {
        p.setItemInHand(InteractionHand.MAIN_HAND, w);
        p.gameMode.useItemOn(p, p.level(), w, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(on).add(0, 0.5, 0), net.minecraft.core.Direction.UP, on, false));
    }

    /** In a duel: a trident thrown inside isn't destroyed, a drop inside stays inside, a block set where one was mined is given back, and torches on set-down blocks come back once each. (Co-review of 29 Dec, 2, 5, 7 and 8.) */
    private static void gauntletFair(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        p.getAbilities().instabuild = false;
        p.getInventory().clearContent();
        for (var i : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(20))) i.discard();
        java.util.Map<BlockPos, net.minecraft.world.level.block.state.BlockState> keep = new java.util.LinkedHashMap<>();
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = 0; y <= 2; y++) {
            BlockPos at = helper.absolutePos(new BlockPos(x, y, z));
            keep.put(at, level.getBlockState(at));
            level.setBlock(at, (y == 0 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
        }
        BlockPos gold = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(gold, Blocks.GOLD_BLOCK.defaultBlockState(), 3);
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(0, 1, 2));
        var duel = darktorch.relic.GauntletItem.challenge(p, z);
        List<Entity> made = new java.util.ArrayList<>(List.of(z));
        try {
            var t = new net.minecraft.world.entity.projectile.arrow.ThrownTrident(level, p, new ItemStack(net.minecraft.world.item.Items.TRIDENT));
            t.setNoGravity(true);
            level.addFreshEntity(t);
            var paper = new net.minecraft.world.entity.item.ItemEntity(level, p.getX() + 1, p.getY(), p.getZ(), new ItemStack(net.minecraft.world.item.Items.PAPER));
            level.addFreshEntity(paper);
            made.add(t);
            made.add(paper);
            darktorch.relic.GauntletItem.step();
            check(helper, !t.isRemoved(), "a trident thrown inside isn't destroyed");
            check(helper, paper.position().distanceTo(p.position()) < 2, "a drop inside stays inside: " + paper.position().distanceTo(p.position()));
            t.discard();
            paper.discard();
            // Mine the gold, set your own there: yours comes back.
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE));
            p.gameMode.destroyBlock(gold);
            put(p, new ItemStack(net.minecraft.world.item.Items.GOLD_BLOCK), gold.below());
            check(helper, level.getBlockState(gold).is(Blocks.GOLD_BLOCK) && has(p, net.minecraft.world.item.Items.GOLD_BLOCK) == 0, "their own gold stands where the old was");
            // Torches on blocks set down.
            int n = 0;
            for (int x = -3; x <= 3; x++) for (int k = -3; k <= -1; k++) {
                BlockPos g = helper.absolutePos(new BlockPos(x, 0, k));
                put(p, new ItemStack(net.minecraft.world.item.Items.IRON_BLOCK), g);
                put(p, new ItemStack(net.minecraft.world.item.Items.TORCH), g.above());
                if (level.getBlockState(g.above(2)).is(Blocks.TORCH)) n++;
            }
            p.getInventory().clearContent();
            darktorch.relic.GauntletItem.end(duel);
            check(helper, n > 10, "torches should have gone up: " + n);
            check(helper, has(p, net.minecraft.world.item.Items.GOLD_BLOCK) == 1 && level.getBlockState(gold).is(Blocks.GOLD_BLOCK), "their gold given back and the old put back: " + has(p, net.minecraft.world.item.Items.GOLD_BLOCK));
            check(helper, has(p, net.minecraft.world.item.Items.TORCH) == n && has(p, net.minecraft.world.item.Items.IRON_BLOCK) == n, "each torch and block once: " + n + " set, " + has(p, net.minecraft.world.item.Items.TORCH) + " torches, " + has(p, net.minecraft.world.item.Items.IRON_BLOCK) + " iron back");
        } finally {
            if (duel.on()) darktorch.relic.GauntletItem.end(duel);
            made.forEach(Entity::discard);
            for (var e : keep.entrySet()) level.setBlock(e.getKey(), e.getValue(), 2 | 16 | 32);
            for (var i : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(20))) i.discard();
        }
    }

    /** Co-review of 29 Dec: a Grey Owl told to stay isn't pulled by the Moon (11); only water puts out a star (12); a piston can't move a Hindering wall (15). */
    private static void smallFixes(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var owl = helper.spawn(darktorch.abyss.kin.QuietBeasts.GREY_OWL.get(), new BlockPos(1, 1, 1));
        try {
            owl.own(p);
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            owl.mobInteract(p, InteractionHand.MAIN_HAND);
            check(helper, owl.stays() && darktorch.relic.MoonFragment.spared(owl), "an owl told to stay should be spared the pull");
        } finally {
            owl.discard();
        }
        var water = new net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion(level, p, net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.SPLASH_POTION, net.minecraft.world.item.alchemy.Potions.WATER));
        var poison = new net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion(level, p, net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.SPLASH_POTION, net.minecraft.world.item.alchemy.Potions.POISON));
        check(helper, darktorch.fight.Astrologer.water(water) && !darktorch.fight.Astrologer.water(poison), "water puts a star out, poison doesn't");
        check(helper, Relics.HINDERING_WALL.get().defaultBlockState().getPistonPushReaction() == net.minecraft.world.level.material.PushReaction.IMMOVEABLE, "a piston can't move the wall");
    }

    /** A bed comes back as one bed, a slab set on a slab as one slab, and a Charge set down and broken again inside drops as it would anywhere. */
    private static void gauntletOnce(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
        BlockPos foot = helper.absolutePos(new BlockPos(0, 1, 0)), head = foot.south(), slab = helper.absolutePos(new BlockPos(2, 1, 0)), charge = helper.absolutePos(new BlockPos(2, 1, 1));
        var bottom = Blocks.STONE_SLAB.defaultBlockState();
        level.setBlock(slab, bottom, 3);
        var duel = darktorch.relic.GauntletItem.challenge(p, z);
        try {
            var bed = Blocks.STRAW_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.SOUTH);
            duel.setDown(foot, Blocks.AIR.defaultBlockState());
            duel.setDown(head, Blocks.AIR.defaultBlockState());
            level.setBlock(foot, bed, 18);
            level.setBlock(head, bed.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 18);
            duel.setDown(slab, bottom);
            level.setBlock(slab, bottom.setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.DOUBLE), 3);
            duel.setDown(charge, Blocks.AIR.defaultBlockState());
            level.setBlock(charge, Relics.UNSPENT_CHARGE_BLOCK.get().defaultBlockState(), 3);
            level.destroyBlock(charge, true, p);
            var dropped = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, helper.getBounds().inflate(2));
            check(helper, dropped.stream().anyMatch(i -> i.getItem().is(Relics.UNSPENT_CHARGE.get())), "a Charge set down and broken inside should drop: " + dropped);
            dropped.forEach(Entity::discard);
            darktorch.relic.GauntletItem.end(duel);
            var given = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, helper.getBounds().inflate(2));
            int beds = given.stream().filter(i -> i.getItem().is(net.minecraft.world.item.Items.STRAW_BED)).mapToInt(i -> i.getItem().getCount()).sum();
            int slabs = given.stream().filter(i -> i.getItem().is(net.minecraft.world.item.Items.STONE_SLAB)).mapToInt(i -> i.getItem().getCount()).sum();
            check(helper, beds == 1 && level.getBlockState(foot).isAir() && level.getBlockState(head).isAir(), "one bed given back, not " + beds);
            check(helper, slabs == 1 && level.getBlockState(slab).equals(bottom), "one slab given back and the old one put back, not " + slabs);
            check(helper, given.stream().noneMatch(i -> i.getItem().is(Relics.UNSPENT_CHARGE.get())), "and no second Charge: " + given);
        } finally {
            if (duel.on()) darktorch.relic.GauntletItem.end(duel);
            for (BlockPos at : List.of(head, foot, slab, charge)) level.setBlock(at, Blocks.AIR.defaultBlockState(), 2 | 16 | 32);
            for (var i : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, helper.getBounds().inflate(2))) i.discard();
            z.discard();
        }
    }

    /** A block set down inside a duel is given back when the ring ends, a relic block too; a shulker box broken inside spills what it held. */
    private static void gauntletGives(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
        var duel = darktorch.relic.GauntletItem.challenge(p, z);
        BlockPos stone = helper.absolutePos(new BlockPos(0, 1, 0)), charge = helper.absolutePos(new BlockPos(2, 1, 0)), box = helper.absolutePos(new BlockPos(0, 1, 2));
        try {
            duel.remember(stone, Blocks.AIR.defaultBlockState());
            level.setBlock(stone, Blocks.COBBLESTONE.defaultBlockState(), 3);
            duel.remember(charge, Blocks.AIR.defaultBlockState());
            level.setBlock(charge, Relics.UNSPENT_CHARGE_BLOCK.get().defaultBlockState(), 3);
            // A box that stood there before the duel, full, broken inside it.
            level.setBlock(box, Blocks.SHULKER_BOX.defaultBlockState(), 3);
            ((net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity) level.getBlockEntity(box)).setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND, 5));
            duel.remember(box, level.getBlockState(box));
            level.destroyBlock(box, true, p);
            var spilled = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(box).inflate(2));
            check(helper, spilled.stream().anyMatch(i -> i.getItem().is(net.minecraft.world.item.Items.DIAMOND) && i.getItem().getCount() == 5), "the box's diamonds should spill: " + spilled);
            check(helper, spilled.stream().noneMatch(i -> i.getItem().is(net.minecraft.world.item.Items.SHULKER_BOX)), "but not the box, which comes back");
            darktorch.relic.GauntletItem.end(duel);
            var given = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, helper.getBounds().inflate(2));
            check(helper, level.getBlockState(stone).isAir() && given.stream().anyMatch(i -> i.getItem().is(net.minecraft.world.item.Items.COBBLESTONE)), "the cobblestone set down should be given back");
            check(helper, level.getBlockState(charge).isAir() && given.stream().anyMatch(i -> i.getItem().is(Relics.UNSPENT_CHARGE.get())), "and the Charge, not lost: " + given);
            check(helper, level.getBlockState(box).is(Blocks.SHULKER_BOX), "the box is put back where it stood");
            given.forEach(Entity::discard);
        } finally {
            if (duel.on()) darktorch.relic.GauntletItem.end(duel);
            for (BlockPos at : List.of(stone, charge, box)) level.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
            for (var i : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, helper.getBounds().inflate(2))) i.discard();
            z.discard();
        }
    }

    /** A trident that hits a star falls back to be picked up (co-review 3); whatever drops down a void hole is marked to stay under the world (co-review 6; the floor crossing itself is only in the Abyss). */
    private static void starsAndHoles(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var t = new net.minecraft.world.entity.projectile.arrow.ThrownTrident(level, p, new ItemStack(net.minecraft.world.item.Items.TRIDENT));
        t.pickup = net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup.ALLOWED;
        level.addFreshEntity(t);
        darktorch.fight.Astrologer.spent(level, t);
        var back = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, t.getBoundingBox().inflate(2), i -> i.getItem().is(net.minecraft.world.item.Items.TRIDENT));
        check(helper, t.isRemoved() && back.size() == 1, "the trident should fall back as an item: " + back);
        back.forEach(Entity::discard);
        BlockPos hole = helper.absolutePos(new BlockPos(1, 0, 1));
        var was = level.getBlockState(hole);
        level.setBlock(hole, darktorch.fight.FightMobs.VOID_HOLE.get().defaultBlockState(), 3);
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 0, 1));
        try {
            z.snapTo(Vec3.atBottomCenterOf(hole));
            level.getBlockState(hole).entityInside(level, hole, z, net.minecraft.world.entity.InsideBlockEffectApplier.NOOP, true);
            check(helper, z.entityTags().contains(darktorch.fight.VoidHoleBlock.FELL) && z.getY() < level.getMinY(), "down the hole, under the world, and marked: " + z.getY());
        } finally {
            z.discard();
            level.setBlock(hole, was, 3);
        }
    }

    /** A Charge owed to somebody on the death screen waits until they're up (co-review 4); a lit one that's gone without going off is owed too (co-review 17). */
    private static void chargeWaits(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var server = level.getServer();
        var memory = darktorch.relic.RelicMemory.of(server);
        int before = memory.owed();
        var charge = new ItemStack(Relics.UNSPENT_CHARGE.get());
        p.getInventory().clearContent();
        // Far off, where nothing is loaded: it can only go to its owner.
        memory.owe(new darktorch.relic.RelicMemory.Charge(java.util.Optional.of(p.getUUID()), level.dimension(), new Vec3(3_000_000, 64, 3_000_000), 0));
        p.setHealth(0);
        darktorch.relic.UnspentCharge.back(server, false);
        check(helper, memory.owed() == before + 1 && !p.getInventory().contains(charge), "not into a dead player's pack");
        p.setHealth(20);
        darktorch.relic.UnspentCharge.back(server, false);
        check(helper, memory.owed() == before && p.getInventory().contains(charge), "but theirs once they're up");
        p.getInventory().clearContent();
        // Lit, and gone into the void before it went off.
        BlockPos at = helper.absolutePos(new BlockPos(1, 1, 1));
        var tnt = darktorch.relic.UnspentCharge.light(level, at, Relics.UNSPENT_CHARGE_BLOCK.get().defaultBlockState(), p);
        check(helper, tnt != null, "it should light");
        tnt.discard();
        check(helper, memory.owed() == before + 1, "one gone unexploded is owed back");
        darktorch.relic.UnspentCharge.back(server, true);
        for (var i : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, helper.getBounds().inflate(3))) i.discard();
        p.getInventory().clearContent();
    }

    /** What the Distant Proxy was holding for somebody when its ground unloaded is kept with the world and put down again once that's loaded (co-review 1). */
    private static void proxyKeeps(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var memory = darktorch.relic.RelicMemory.of(level.getServer());
        int before = memory.kept.size();
        var d = darktorch.fight.Fights.place(level, darktorch.fight.FightMobs.DISTANT_PROXY.get(), helper.absoluteVec(new Vec3(1.5, 1, 1.5)), 0);
        try {
            d.swallowed(new ItemStack(net.minecraft.world.item.Items.EMERALD, 3));
            d.onRemoval(Entity.RemovalReason.UNLOADED_TO_CHUNK);
            check(helper, memory.kept.size() == before + 1 && memory.isDirty(), "it should be kept in the world's memory");
            var k = memory.kept.getLast();
            var ops = level.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
            var again = darktorch.relic.RelicMemory.Kept.CODEC.encodeStart(ops, k).flatMap(t -> darktorch.relic.RelicMemory.Kept.CODEC.parse(ops, t)).getOrThrow();
            check(helper, again.items().size() == 1 && again.items().getFirst().is(net.minecraft.world.item.Items.EMERALD) && again.items().getFirst().getCount() == 3, "and read back the same: " + again);
            darktorch.relic.RelicMemory.putsDown(level.getServer());
            var down = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, d.getBoundingBox().inflate(4), i -> i.getItem().is(net.minecraft.world.item.Items.EMERALD));
            check(helper, memory.kept.size() == before && down.size() == 1, "and put down once its ground is loaded: " + down);
            down.forEach(Entity::discard);
        } finally {
            d.discard();
        }
    }

    /** A charge that has gone off, and a Grim's going home while its owner was away, are kept with the world, not in memory. */
    private static void keptWithTheWorld(GameTestHelper helper, ServerPlayer p) {
        var server = helper.getLevel().getServer();
        var memory = darktorch.relic.RelicMemory.of(server);
        int before = memory.owed();
        darktorch.relic.UnspentCharge.gone(helper.getLevel(), java.util.UUID.randomUUID(), p.getUUID(), p.position());
        check(helper, darktorch.relic.RelicMemory.of(server).owed() == before + 1 && memory.isDirty(), "the owed charge should be in the world's saved data");
        var c = new darktorch.relic.RelicMemory.Charge(java.util.Optional.of(p.getUUID()), helper.getLevel().dimension(), p.position(), 1234);
        var again = darktorch.relic.RelicMemory.Charge.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, c).flatMap(t -> darktorch.relic.RelicMemory.Charge.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, t)).getOrThrow();
        check(helper, again.equals(c), "and come back the same when read: " + again);
        // It's handed back at once, as its owner is here.
        darktorch.relic.UnspentCharge.back(server, true);
        check(helper, darktorch.relic.RelicMemory.of(server).owed() == before && p.getInventory().contains(new net.minecraft.world.item.ItemStack(Relics.UNSPENT_CHARGE.get())), "then handed back");
        darktorch.relic.Grim.has(p, true);
        darktorch.relic.Grim.wentHome(server, p.getUUID());
        check(helper, darktorch.relic.RelicMemory.of(server).waitsToTell(p.getUUID()), "the dog's going home should be kept for them");
        darktorch.relic.Grim.joins(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(p));
        check(helper, !darktorch.relic.Grim.hasOne(p) && !darktorch.relic.RelicMemory.of(server).waitsToTell(p.getUUID()), "and told when they come back, so they may tame another");
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, BiConsumer<GameTestHelper, ServerPlayer> body) {
        String id = "relics_" + name;
        Consumer<GameTestHelper> run = helper -> {
            var at = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
            boolean[] ran = {false};
            Runnable once = () -> {
                // Until its ground is awake nothing that looks for a creature there will find one.
                if (ran[0]) return;
                if (!helper.getLevel().isPositionEntityTicking(at)) {
                    java.util.concurrent.locks.LockSupport.parkNanos(5_000_000);
                    return;
                }
                ran[0] = true;
                ServerPlayer p = player(helper);
                try {
                    body.accept(helper, p);
                } finally {
                    p.level().getServer().getPlayerList().remove(p);
                }
                helper.succeed();
            };
            once.run();
            helper.onEachTick(once);
        };
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 100, 0, true, Rotation.NONE, false, 1, 1, false, 0), id, run));
    }

    /** A death's stacks that despawn are dealt half to its grave and half to the Lost; one picked up is not; anything else that despawns joins the Lost. */
    static void theLost(GameTestHelper helper, ServerPlayer p) {
        var server = p.level().getServer();
        darktorch.abyss.TheLost.clear(server);
        var l = darktorch.abyss.TheLost.of(server);
        net.minecraft.core.BlockPos stone = new net.minecraft.core.BlockPos(1, 2, 3);
        java.util.List<net.minecraft.world.entity.item.ItemEntity> drops = new java.util.ArrayList<>();
        for (int k = 0; k < 5; k++) {
            var e = new net.minecraft.world.entity.item.ItemEntity(p.level(), p.getX(), p.getY(), p.getZ(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_INGOT, k + 1));
            p.level().addFreshEntity(e);
            drops.add(e);
        }
        darktorch.abyss.TheLost.died(server, stone, drops);
        check(helper, l.waiting() == 1, "the death should wait on its stacks");
        // One is picked up: gone for good, and not dealt.
        darktorch.abyss.TheLost.recovered(drops.get(4));
        drops.get(4).discard();
        for (int k = 0; k < 4; k++) {
            darktorch.abyss.TheLost.expire(drops.get(k));
            drops.get(k).discard();
        }
        check(helper, l.size() == 0, "a death's own stacks must not join the Lost by the ordinary road");
        darktorch.abyss.TheLost.settle(server, false);
        check(helper, l.waiting() == 0, "with every stack accounted for, the death should be dealt");
        int grave = l.inGrave(stone).size();
        check(helper, grave == 2 && l.size() == 2, "four despawned stacks: two to the grave and two to the Lost, got " + grave + " and " + l.size());
        var stray = new net.minecraft.world.entity.item.ItemEntity(p.level(), p.getX(), p.getY(), p.getZ(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 7));
        darktorch.abyss.TheLost.expire(stray);
        check(helper, l.size() == 3, "an unmarked stack that despawns should join the Lost");
        var unique = new net.minecraft.world.entity.item.ItemEntity(p.level(), p.getX(), p.getY(), p.getZ(), new net.minecraft.world.item.ItemStack(darktorch.relic.Relics.GRAEAES_EYE.get()));
        darktorch.abyss.TheLost.expire(unique);
        check(helper, l.size() == 3, "a unique relic has its own way back and must not be copied into the Lost");
        int before = l.size();
        check(helper, !l.take(p.getRandom()).isEmpty() && l.size() == before - 1, "taking from the Lost should move a stack out");
        darktorch.abyss.TheLost.clear(server);
    }

    /** A unique relic a player dropped on dying that despawns goes to their grave or the Lost and stays the one there is; pushed out of a full Lost, it's gone. */
    static void theLostUnique(GameTestHelper helper, ServerPlayer p) {
        var server = p.level().getServer();
        // The test server has no Abyss: the event reaches the relics' own handler, and the Lost's is called after it, as it runs last.
        var abyss = p.level();
        var item = darktorch.relic.Relics.GRAEAES_EYE.get();
        var register = darktorch.relic.RelicRegister.of(p.level());
        darktorch.abyss.TheLost.clear(server);
        var l = darktorch.abyss.TheLost.of(server);
        try {
            for (net.minecraft.core.BlockPos stone : new net.minecraft.core.BlockPos[] {new net.minecraft.core.BlockPos(1, 2, 3), null}) {
                darktorch.abyss.TheLost.clear(server);
                register.lost(item);
                register.claim(item);
                var e = new net.minecraft.world.entity.item.ItemEntity(abyss, 0.5, 100, 0.5, new net.minecraft.world.item.ItemStack(item));
                darktorch.abyss.TheLost.died(server, stone, java.util.List.of(e));
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.item.ItemExpireEvent(e));
                darktorch.abyss.TheLost.expire(e);
                darktorch.abyss.TheLost.settle(server, false);
                long kept = (stone == null ? 0 : l.inGrave(stone).stream().filter(s -> s.is(item)).count()) + l.lostForTest().stream().filter(s -> s.is(item)).count();
                check(helper, kept == 1, "the relic should be kept once, in the grave or the Lost: " + kept);
                check(helper, register.isOut(item), "and stay the one there is, not go back to be found again as well");
            }
            for (int k = 0; k < darktorch.abyss.TheLost.MOST; k++) darktorch.abyss.TheLost.expire(new net.minecraft.world.entity.item.ItemEntity(abyss, 0.5, 100, 0.5, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE)));
            check(helper, l.lostForTest().stream().noneMatch(s -> s.is(item)), "a full Lost should push it out");
            check(helper, !register.isOut(item), "and then it's gone, and goes back to be found");
        } finally {
            darktorch.abyss.TheLost.clear(server);
            register.lost(item);
        }
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** Someone who can be hurt and doesn't have endless items, in the middle of the test. */
    @SuppressWarnings("removal")
    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.connection.markClientLoaded();
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        p.getAbilities().instabuild = false;
        p.getAbilities().invulnerable = false;
        p.snapTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1, 1.5)));
        return p;
    }

    /** The Halo of Flame keeps fire off for a gauge's worth of heat, then not, and fills again out of it. */
    private static void heat(GameTestHelper helper, ServerPlayer p) {
        p.getPersistentData().remove("darktorch_heat_gauge");
        p.setRemainingFireTicks(10000);
        for (int i = 0; i < 20; i++) darktorch.endgame.HeatGauge.tick(p, true);
        check(helper, p.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE), "a full halo should keep fire off");
        for (int i = 0; i < darktorch.endgame.HeatGauge.HEAT_TICKS; i++) darktorch.endgame.HeatGauge.tick(p, true);
        check(helper, darktorch.endgame.HeatGauge.left(p) == 0f, "90 seconds on fire should empty it, left " + darktorch.endgame.HeatGauge.left(p));
        p.removeAllEffects();
        for (int i = 0; i < 20; i++) darktorch.endgame.HeatGauge.tick(p, true);
        check(helper, !p.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE), "an empty halo should keep nothing off");
        p.clearFire();
        for (int i = 0; i < darktorch.endgame.HeatGauge.COOL_TICKS; i++) darktorch.endgame.HeatGauge.tick(p, true);
        check(helper, darktorch.endgame.HeatGauge.left(p) == 1f, "a minute out of the heat should fill it, left " + darktorch.endgame.HeatGauge.left(p));
    }

    private static void wings(GameTestHelper helper, ServerPlayer p) {
        ItemStack plate = new ItemStack(net.minecraft.world.item.Items.NETHERITE_CHESTPLATE), wings = new ItemStack(darktorch.endgame.Endgame.DIVINE_WINGS.get());
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, plate);
        p.setItemInHand(InteractionHand.MAIN_HAND, wings);
        p.gameMode.useItem(p, p.level(), wings, InteractionHand.MAIN_HAND);
        check(helper, p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(net.minecraft.world.item.Items.NETHERITE_CHESTPLATE), "the chestplate should stay on");
        check(helper, p.getMainHandItem().isEmpty() && Relics.isWorn(p, darktorch.endgame.Endgame.DIVINE_WINGS.get()), "the wings should go on the back");
    }

    private static void ticks(ServerPlayer p, int n) {
        for (int i = 0; i < n; i++) {
            p.setDeltaMovement(0, 0, 0);
            p.setNoGravity(true);
            p.tickCount++;
            net.neoforged.neoforge.event.EventHooks.firePlayerTickPost(p);
        }
    }

    private static ItemStack use(ServerPlayer p, ItemStack stack) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        p.gameMode.useItem(p, p.level(), stack, InteractionHand.MAIN_HAND);
        return p.getMainHandItem();
    }

    private static void wear(GameTestHelper helper, ServerPlayer p, Item item) {
        use(p, new ItemStack(item));
        check(helper, Relics.isWorn(p, item), item + " should go on when used");
    }

    static void putOn(GameTestHelper helper, ServerPlayer p) {
        for (Item i : new Item[] {Relics.HOLLOW_CROWN.get(), Relics.MOURNERS_VEIL.get(), Relics.GRAEAES_EYE.get(), Relics.SATURNS_HOURGLASS.get(), Relics.EMPEDOCLES_SANDAL.get(), Relics.ARIADNES_THREAD.get(), Relics.MOTHERS_TEAR.get()}) {
            wear(helper, p, i);
            check(helper, p.getMainHandItem().isEmpty(), "and leave the hand empty");
        }
        for (int i = 0; i < RelicSlot.PLACES.size(); i++) {
            ItemStack s = Relics.places(p).get(i);
            check(helper, s.isEmpty() || RelicSlot.PLACES.get(i).takes(s), s + " is in a place it doesn't fit");
        }
        check(helper, !Relics.wearable(new ItemStack(Relics.CAUGHT_STAR.get())), "the Caught Star is held, not worn");
    }

    static void swap(GameTestHelper helper, ServerPlayer p) {
        ItemStack old = new ItemStack(Relics.HOLLOW_CROWN.get());
        old.set(DataComponents.CUSTOM_NAME, Component.literal("old"));
        use(p, old);
        ItemStack back = use(p, new ItemStack(Relics.HOLLOW_CROWN.get()));
        check(helper, back.has(DataComponents.CUSTOM_NAME), "the crown that was on should come back to the hand, got " + back);
        check(helper, Relics.count(p, Relics.HOLLOW_CROWN.get()) == 1, "one crown at a time");
    }

    static void drop(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.HOLLOW_CROWN.get());
        p.kill(p.level());
        check(helper, !Relics.isWorn(p, Relics.HOLLOW_CROWN.get()), "death should take it off");
        check(helper, !p.level().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(4), e -> e.getItem().is(Relics.HOLLOW_CROWN.get())).isEmpty(), "and drop it");
    }

    static void scarabs(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.HEART_SCARAB.get());
        ticks(p, 20);
        check(helper, p.getMaxHealth() == 22, "one scarab should give 11 hearts, max health " + p.getMaxHealth());
        use(p, new ItemStack(Relics.HEART_SCARAB.get()));
        ticks(p, 20);
        check(helper, p.getMaxHealth() == 24, "two should give 12, max health " + p.getMaxHealth());
    }

    /** The Cestus of Eryx: one more damage, and it adds to Mars's ring rather than replacing it. */
    static void cestus(GameTestHelper helper, ServerPlayer p) {
        double damage = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        wear(helper, p, Relics.CESTUS_OF_ERYX.get());
        ticks(p, 20);
        check(helper, p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) == damage + 1, "the cestus should add 1 damage");
        wear(helper, p, Relics.RING_OF_MARS.get());
        ticks(p, 20);
        check(helper, p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) == damage + 2, "with Mars's ring it should be 2");
    }

    /** The Cupped Hand takes a water source up and puts the same source back where you look. */
    static void cupped(GameTestHelper helper, ServerPlayer p) {
        BlockPos water = helper.absolutePos(new BlockPos(1, 1, 1));
        helper.getLevel().setBlock(water.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        helper.getLevel().setBlock(water, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 3);
        p.snapTo(water.getX() + 0.5, water.getY() + 2, water.getZ() + 0.5, 0, 90);
        ItemStack hand = new ItemStack(Relics.CUPPED_HAND.get());
        var was = helper.getLevel().getBlockState(water);
        check(helper, darktorch.relic.CuppedHand.takeAt(p, hand, water), "it should take the water up: " + was + " in " + p.level().dimension() + " / " + helper.getLevel().dimension() + ", may build " + p.mayBuild() + ", may interact " + p.level().mayInteract(p, water));
        check(helper, helper.getLevel().getBlockState(water).isAir(), "the source should be gone");
        check(helper, hand.has(Relics.HANDFUL.get()), "and be held");
        check(helper, darktorch.relic.CuppedHand.pourAt(p, hand, water), "it should pour it");
        check(helper, helper.getLevel().getFluidState(water).isSource(), "a source should be back where it was");
        check(helper, !hand.has(Relics.HANDFUL.get()), "and the hand be empty");
    }

    /** Half of a hurt comes back 20 seconds later, and half of a healing is taken back, but never below half a heart. */
    static void ouroboros(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.OUROBOROS.get());
        p.setHealth(10);
        darktorch.relic.Ouroboros.took(p, 6);
        check(helper, darktorch.relic.Ouroboros.owed(p) == 3, "6 taken should owe 3 back, owes " + darktorch.relic.Ouroboros.owed(p));
        p.heal(4);
        check(helper, darktorch.relic.Ouroboros.owed(p) == 1, "4 healed should then owe 2 back, so 1 all told, owes " + darktorch.relic.Ouroboros.owed(p));
        float before = p.getHealth();
        darktorch.relic.Ouroboros.pay(p, helper.getLevel().getGameTime() + 401);
        check(helper, Math.abs(p.getHealth() - (before + 1)) < 0.01, "both paid: " + before + " should become " + (before + 1) + ", is " + p.getHealth());
    }

    /** A cast holds while you stay on the floor, and its stat is there. */
    static void lot(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.THE_LOT.get());
        darktorch.relic.TheLot.force(p, darktorch.relic.TheLot.Cast.HEART);
        ticks(p, 20);
        check(helper, darktorch.relic.TheLot.cast(p) == darktorch.relic.TheLot.Cast.HEART, "the cast should hold on the same floor");
        check(helper, p.getMaxHealth() == 22, "a heart more, max health " + p.getMaxHealth());
    }

    static void shoes(GameTestHelper helper, ServerPlayer p) {
        check(helper, !p.isIgnoringBlockTriggers(), "bare feet press plates");
        wear(helper, p, Relics.SHOES_OF_PEACE.get());
        check(helper, p.isIgnoringBlockTriggers(), "the shoes press none");
        p.setShiftKeyDown(true);
        check(helper, !p.isIgnoringBlockTriggers(), "unless you sneak");
        p.setShiftKeyDown(false);
        // Gevurah's trap tiles too: the crucible's loose stone tips nothing for them.
        var level = helper.getLevel();
        BlockPos plate = new BlockPos(2, 0, 2), pot = new BlockPos(2, 3, 2);
        helper.setBlock(plate, darktorch.abyss.AbyssBlocks.CRUCIBLE_PLATE.get());
        helper.setBlock(pot, darktorch.abyss.AbyssBlocks.CRUCIBLE.get());
        darktorch.abyss.AbyssBlocks.CRUCIBLE_PLATE.get().stepOn(level, helper.absolutePos(plate), helper.getBlockState(plate), p);
        check(helper, !helper.getBlockState(pot).getValue(darktorch.abyss.CrucibleBlock.EMPTY), "the shoes tip no crucible");
        helper.setBlock(pot, net.minecraft.world.level.block.Blocks.AIR);
        helper.setBlock(plate, net.minecraft.world.level.block.Blocks.AIR);
    }

    /** A full cruse gives a flask to hand, and that flask can't be offered to the Coffer. */
    static void cruse(GameTestHelper helper, ServerPlayer p) {
        ItemStack cruse = new ItemStack(Relics.WIDOWS_CRUSE.get());
        cruse.set(Relics.FLASKS.get(), 3);
        check(helper, ((darktorch.relic.WidowsCruse) cruse.getItem()).power(p, cruse), "it should give a flask");
        check(helper, cruse.getOrDefault(Relics.FLASKS.get(), 0) == 2, "two left");
        ItemStack flask = ItemStack.EMPTY;
        for (ItemStack s : p.getInventory()) if (s.is(darktorch.abyss.AbyssBlocks.ANOINTING_OIL.get())) flask = s;
        check(helper, !flask.isEmpty() && darktorch.king.Worth.of(flask) == 0, "a cruse's flask is worth nothing to the Coffer");
    }

    /** The shield swallows the first arrow, then lets the next through for 10 seconds. */
    static void shieldOfFaith(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.SHIELD_OF_FAITH.get());
        for (int n = 0; n < 2; n++) {
            var arrow = new net.minecraft.world.entity.projectile.arrow.Arrow(helper.getLevel(), p.getX(), p.getY() + 5, p.getZ(), new ItemStack(net.minecraft.world.item.Items.ARROW), null);
            helper.getLevel().addFreshEntity(arrow);
            var e = new net.neoforged.neoforge.event.entity.ProjectileImpactEvent(arrow, new net.minecraft.world.phys.EntityHitResult(p));
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(e);
            check(helper, e.isCanceled() == (n == 0), n == 0 ? "the first arrow should be swallowed" : "the second should get through while it's shut");
            arrow.discard();
        }
    }

    /** Lit, the Burner gives harder blows and blocks all healing; the third hostile kill puts it out. */
    static void burner(GameTestHelper helper, ServerPlayer p) {
        ItemStack ring = new ItemStack(Relics.BURNER.get());
        double damage = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        check(helper, ((darktorch.relic.Burner) ring.getItem()).power(p, ring), "it should light");
        ticks(p, 1);
        check(helper, p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) > damage * 1.5, "blows should be 60% harder");
        p.setHealth(10);
        p.heal(4);
        check(helper, p.getHealth() == 10, "nothing heals while it burns");
        for (int i = 0; i < 3; i++) {
            var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 2, 1));
            z.hurtServer(helper.getLevel(), p.damageSources().playerAttack(p), 1000);
        }
        check(helper, !darktorch.relic.Burner.burning(p), "three kills should put it out");
        ticks(p, 1);
        check(helper, Math.abs(p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) - damage) < 1e-6, "and its blows be plain again");
    }

    static void phoenix(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.PHOENIX_FEATHER.get());
        p.setHealth(1);
        var death = new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(p, p.damageSources().generic());
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(death);
        check(helper, death.isCanceled() && p.getHealth() == p.getMaxHealth(), "it should rise whole");
        check(helper, !Relics.isWorn(p, Relics.PHOENIX_FEATHER.get()), "and the feather be spent");
        var again = new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(p, p.damageSources().generic());
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(again);
        check(helper, !again.isCanceled(), "only once");
    }

    static void gall(GameTestHelper helper, ServerPlayer p) {
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Relics.DROP_OF_GALL.get()));
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        var hit = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(z, new net.neoforged.neoforge.common.damagesource.DamageContainer(p.damageSources().playerAttack(p), 2));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(hit);
        check(helper, hit.getAmount() == 2, "a healthy mob takes the plain blow, " + hit.getAmount());
        z.setHealth(4);
        var end = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(z, new net.neoforged.neoforge.common.damagesource.DamageContainer(p.damageSources().playerAttack(p), 2));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(end);
        check(helper, end.getAmount() >= 400, "at a quarter it dies outright, " + end.getAmount());
        check(helper, p.hasEffect(net.minecraft.world.effect.MobEffects.WITHER), "and the wielder withers");
    }

    static void offendingEye(GameTestHelper helper, ServerPlayer p) {
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        // Used, it only starts putting the eye out; slipped into the slot it goes straight on.
        Relics.putOn(p, new ItemStack(Relics.OFFENDING_EYE.get()));
        check(helper, Relics.isWorn(p, Relics.OFFENDING_EYE.get()), "it should be in the eye slot");
        darktorch.relic.OffendingEye.answer(p, p.damageSources().mobAttack(z), 3);
        check(helper, z.isAlive(), "slipped into the slot without the price, it does nothing");
        darktorch.relic.OffendingEye.putOut(p);
        check(helper, Relics.eyeOut(p), "the eye is out for good");
        darktorch.relic.OffendingEye.answer(p, p.damageSources().fall(), 3);
        darktorch.relic.OffendingEye.answer(p, p.damageSources().mobAttack(z), 3);
        check(helper, !z.isAlive(), "whatever hurts you dies");
    }

    static void wedjat(GameTestHelper helper, ServerPlayer p) {
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(3, 2, 3));
        var was = darktorch.relic.Wedjat.viewer;
        try {
            darktorch.relic.Wedjat.viewer = () -> p;
            check(helper, ((darktorch.relic.RelicItem) Relics.WEDJAT.get()).grade == darktorch.relic.Grade.YETZIRAH && darktorch.relic.Wedjat.DISPUTERS_IN == 4, "Yetzirah, and an Elder Disputer gives it 1 time in 4 (AL, 26 Dec)");
            check(helper, !darktorch.relic.Wedjat.outlined(z), "without it nothing is outlined");
            wear(helper, p, Relics.WEDJAT.get());
            check(helper, darktorch.relic.Wedjat.outlined(z), "with it the zombie shows through walls");
        } finally {
            darktorch.relic.Wedjat.viewer = was;
        }
        // A creative test player can't be targeted, so this checks who would come, not that they do.
        check(helper, darktorch.relic.Wedjat.seen(p).contains(z), "and the zombie knows where its wearer is");
    }

    private static float incoming(net.minecraft.world.entity.LivingEntity on, net.minecraft.world.damagesource.DamageSource source, float amount) {
        var e = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(on, new net.neoforged.neoforge.common.damagesource.DamageContainer(source, amount));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(e);
        return e.isCanceled() ? 0 : e.getAmount();
    }

    static void goldenChain(GameTestHelper helper, ServerPlayer p) {
        // Malkuth's three slabs are one floor, the next below Yesod: three floors up from it is Netzach.
        check(helper, darktorch.relic.GoldenChain.floor(darktorch.abyss.AbyssMap.MALKUTH) - darktorch.relic.GoldenChain.floor(darktorch.abyss.AbyssMap.YESOD) == 1
                && darktorch.relic.GoldenChain.floor(darktorch.abyss.AbyssMap.FALL) == darktorch.relic.GoldenChain.floor(darktorch.abyss.AbyssMap.MALKUTH)
                && darktorch.relic.GoldenChain.floor(darktorch.abyss.AbyssMap.MALKUTH) - darktorch.relic.GoldenChain.floor(darktorch.abyss.AbyssMap.NETZACH) == darktorch.relic.GoldenChain.FLOORS,
                "Malkuth counts as one floor below Yesod");
        var level = helper.getLevel();
        java.util.List<ItemStack> grid = new java.util.ArrayList<>(java.util.List.of(new ItemStack(Relics.GOLDEN_LINK_CHESED.get()), new ItemStack(Relics.GOLDEN_LINK_GEVURAH.get()), new ItemStack(Relics.GOLDEN_LINK_TIFERET.get()), new ItemStack(Relics.GOLDEN_LINK_YESOD.get())));
        var made = level.recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, net.minecraft.world.item.crafting.CraftingInput.of(2, 2, grid), level)
                .map(r -> r.value().assemble(net.minecraft.world.item.crafting.CraftingInput.of(2, 2, grid))).orElse(ItemStack.EMPTY);
        check(helper, made.is(Relics.GOLDEN_CHAIN.get()), "the four Links make the Chain: " + made);
        check(helper, !darktorch.relic.GoldenChain.lit(level, helper.absolutePos(new BlockPos(1, 0, 1))), "outside the Abyss there's no camp's light to staple to");
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 2));
        BlockPos top = helper.absolutePos(new BlockPos(1, 30, 1));
        darktorch.relic.GoldenChain.haul(level, p, top);
        check(helper, p.getY() > top.getY() && z.getY() > top.getY() - 1, "hauled up to the staple, with what stood near: " + p.getY() + ", " + z.getY());
        z.discard();
    }

    static void weatherEye(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var a = new net.minecraft.world.entity.projectile.arrow.Arrow(level, p.getX() + 1.2, p.getY() + 1.2, p.getZ(), new ItemStack(net.minecraft.world.item.Items.ARROW), null);
        a.setDeltaMovement(-0.6, 0, 0);
        var m = darktorch.relic.WeatherEye.land(a, p);
        check(helper, m != null && m.colour() == darktorch.relic.WeatherEye.RED, "an arrow coming at you is marked red: " + m);
        a.setDeltaMovement(0.5, 0, 0);
        m = darktorch.relic.WeatherEye.land(a, p);
        check(helper, m != null && m.ground() && m.colour() == darktorch.relic.WeatherEye.WHITE, "one going elsewhere is marked where it strikes: " + m);
    }

    static void grim(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var g = helper.spawnWithNoFreeWill(darktorch.abyss.mob.NetzachMobs.GRIM.get(), new BlockPos(1, 1, 1));
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.BONE));
        g.mobInteract(p, net.minecraft.world.InteractionHand.MAIN_HAND);
        check(helper, p.getUUID().equals(g.owner) && darktorch.relic.Grim.hasOne(p), "a bone, and it's yours");
        check(helper, darktorch.relic.Grim.of(p) == g, "it's the one that will guard");
        g.guard(level, p.position(), java.util.List.of(new ItemStack(net.minecraft.world.item.Items.DIAMOND, 3)));
        check(helper, g.guarding() && g.until - System.currentTimeMillis() > darktorch.relic.Grim.GUARDS - 60_000, "it lies down on your things, for 24 real hours");
        var zombie = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 2));
        g.hurtServer(level, level.damageSources().mobAttack(zombie), 1000);
        check(helper, g.guarding() && !g.isRemoved(), "creatures can't hurt it");
        zombie.discard();
        g.goHome(level, false);
        var left = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, g.getBoundingBox().inflate(2), e -> e.getItem().is(net.minecraft.world.item.Items.DIAMOND));
        check(helper, g.isRemoved() && !left.isEmpty() && !darktorch.relic.Grim.hasOne(p), "time up, it leaves them and goes home; you may find another");
        left.forEach(net.minecraft.world.entity.Entity::discard);
    }

    static void coffin(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var C = darktorch.relic.QueequegsCoffin.class;
        BlockPos floor = helper.absolutePos(new BlockPos(1, 0, 1));
        for (int x = 0; x < 5; x++) for (int z = 0; z < 4; z++) level.setBlockAndUpdate(floor.offset(x - 1, 0, z - 1), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        p.snapTo(floor.getX() + 0.5, floor.getY() + 1, floor.getZ() - 1.5, 0, 30);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Relics.QUEEQUEGS_COFFIN.get()));
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor).add(0, 0.5, 0), net.minecraft.core.Direction.UP, floor, false);
        var r = p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
        BlockPos foot = floor.above(), head = foot.south();
        check(helper, r.consumesAction() && darktorch.relic.QueequegsCoffin.isCoffin(level.getBlockState(foot)) && level.getBlockState(head).getValue(darktorch.relic.QueequegsCoffin.PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD && darktorch.relic.QueequegsCoffin.isCoffin(level.getBlockState(head)), "set down, two blocks long: " + r + " " + level.getBlockState(foot) + " " + level.getBlockState(head));
        check(helper, darktorch.relic.QueequegsCoffin.has(p) && head.equals(darktorch.relic.QueequegsCoffin.coffin(p, null)), "and it's theirs");
        check(helper, level.getBlockState(head).getDestroySpeed(level, head) < 0, "nothing breaks it");
        darktorch.abyss.StarRules.take(level, head);
        check(helper, darktorch.relic.QueequegsCoffin.isCoffin(level.getBlockState(head)), "not even a star");
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Relics.QUEEQUEGS_COFFIN.get()));
        BlockPos floor2 = helper.absolutePos(new BlockPos(3, 0, 1));
        var hit2 = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor2).add(0, 0.5, 0), net.minecraft.core.Direction.UP, floor2, false);
        p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, hit2));
        check(helper, !darktorch.relic.QueequegsCoffin.isCoffin(level.getBlockState(floor2.above())), "one to a player");
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        // Dying: they wake in it, and the spawn they had is kept.
        var before = new net.minecraft.world.level.portal.TeleportTransition(level, new net.minecraft.world.phys.Vec3(0, 100, 0), net.minecraft.world.phys.Vec3.ZERO, 0, 0, net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING);
        var e = new net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent(p, before, false);
        darktorch.relic.QueequegsCoffin.where(e);
        check(helper, e.getTeleportTransition().position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(head)) < 1.2 && e.copyOriginalSpawnPosition(), "they wake in it: " + e.getTeleportTransition().position());
        p.setHealth(2);
        darktorch.relic.QueequegsCoffin.wake(p);
        check(helper, p.getHealth() == p.getMaxHealth() && p.hasEffect(net.minecraft.world.effect.MobEffects.RESISTANCE), "at full health, with 10 safe seconds");
        check(helper, level.getBlockState(head).getValue(darktorch.relic.QueequegsCoffin.OPEN), "and the lid swings open");
        // Lifted, it's gone and they wake where they did before.
        darktorch.relic.QueequegsCoffin.lift(level, foot);
        check(helper, level.getBlockState(head).isAir() && level.getBlockState(foot).isAir() && !darktorch.relic.QueequegsCoffin.has(p), "lifted, both ends go");
        var e2 = new net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent(p, before, false);
        darktorch.relic.QueequegsCoffin.where(e2);
        check(helper, e2.getTeleportTransition() == before, "and they wake where they did before");
        p.removeEffect(net.minecraft.world.effect.MobEffects.RESISTANCE);
    }

    static void pickpocket(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        darktorch.relic.PickpocketsGloves.forget(p);
        p.getInventory().clearContent();
        var pig = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.PIG, new BlockPos(2, 1, 2));
        check(helper, darktorch.relic.PickpocketsGloves.steal(p, pig) == darktorch.relic.PickpocketsGloves.Why.NOT_WORN, "nothing without the gloves");
        wear(helper, p, Relics.PICKPOCKETS_GLOVES.get());
        pig.setYRot(0);
        pig.setYBodyRot(0);
        p.snapTo(pig.getX(), pig.getY(), pig.getZ() + 1.5, 180, 0);
        check(helper, darktorch.relic.PickpocketsGloves.steal(p, pig) == darktorch.relic.PickpocketsGloves.Why.NOT_BEHIND, "not from in front");
        p.snapTo(pig.getX(), pig.getY(), pig.getZ() - 1.5, 0, 0);
        var why = darktorch.relic.PickpocketsGloves.steal(p, pig);
        check(helper, why == darktorch.relic.PickpocketsGloves.Why.TAKEN && p.getInventory().contains(s -> s.is(net.minecraft.world.item.Items.PORKCHOP)), "from behind, an extra roll of its drops: " + why);
        check(helper, darktorch.relic.PickpocketsGloves.steal(p, pig) == darktorch.relic.PickpocketsGloves.Why.TOO_SOON, "10 seconds between thefts");
        darktorch.relic.PickpocketsGloves.forget(p);
        check(helper, darktorch.relic.PickpocketsGloves.steal(p, pig) == darktorch.relic.PickpocketsGloves.Why.ALREADY && darktorch.relic.CrownOfTithes.paid(pig), "once a day from a creature, and it's marked as paid");
        pig.discard();
        // A player: anything in the pack but what's in their hand, at most 16.
        var v = helper.makeMockServerPlayerInLevel();
        // A made-up player starts in creative, where nothing can be taken from them.
        v.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        v.snapTo(p.getX() + 4, p.getY(), p.getZ(), 0, 0);
        v.setYRot(0);
        v.getInventory().clearContent();
        v.getInventory().setSelectedSlot(0);
        v.getInventory().setItem(0, new ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
        v.getInventory().setItem(12, new ItemStack(net.minecraft.world.item.Items.GOLD_NUGGET, 40));
        v.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
        darktorch.relic.PickpocketsGloves.forget(p);
        p.snapTo(v.getX(), v.getY(), v.getZ() - 1.5, 0, 0);
        why = darktorch.relic.PickpocketsGloves.steal(p, v);
        if (level.isPvpAllowed() && !v.isCreative()) {
            check(helper, why == darktorch.relic.PickpocketsGloves.Why.TAKEN, "from a player's back: " + why);
            check(helper, v.getInventory().getItem(12).getCount() == 24 && p.getInventory().countItem(net.minecraft.world.item.Items.GOLD_NUGGET) == 16, "16 of the stack, not the sword in their hand or their helmet");
            p.getPersistentData().remove("darktorch_pickpocket_next");
            check(helper, darktorch.relic.PickpocketsGloves.steal(p, v) == darktorch.relic.PickpocketsGloves.Why.ALREADY, "once a real day for each thief and victim");
        }
        v.getInventory().clearContent();
        use(v, new ItemStack(Relics.BELT_OF_TRUTH.get()));
        v.getInventory().setItem(12, new ItemStack(net.minecraft.world.item.Items.GOLD_NUGGET, 40));
        darktorch.relic.PickpocketsGloves.forget(p);
        check(helper, darktorch.relic.PickpocketsGloves.steal(p, v) == darktorch.relic.PickpocketsGloves.Why.KEPT, "the Belt of Truth stops it");
        level.getServer().getPlayerList().remove(v);
        darktorch.relic.PickpocketsGloves.forget(p);
        p.getInventory().clearContent();
    }

    static void stoneChild(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        darktorch.relic.StoneChild.forget(p);
        darktorch.relic.StoneChild.goesWith(p, p.position().add(1, 0, 0));
        var c = darktorch.relic.StoneChild.of(p);
        check(helper, darktorch.relic.StoneChild.hasHer(p) && c != null, "the first to bring all fourteen home: she goes with them");
        int w = darktorch.relic.StoneChild.waits(p);
        check(helper, w >= darktorch.relic.StoneChild.SOONEST && w <= darktorch.relic.StoneChild.LATEST, "her first gift is 15 to 25 minutes off: " + w);
        c.offer(p);
        ItemStack gift = darktorch.relic.StoneChild.holding(p);
        check(helper, !gift.isEmpty() && ItemStack.isSameItemSameComponents(gift, c.getMainHandItem()), "she holds it up in both hands: " + gift);
        check(helper, c.take(p) && darktorch.relic.StoneChild.holding(p).isEmpty() && c.getMainHandItem().isEmpty(), "it's theirs");
        check(helper, p.getInventory().contains(s -> ItemStack.isSameItemSameComponents(s, gift)), "in their pack");
        check(helper, !darktorch.relic.StoneChild.walked(p), "the next only once they've walked 16 blocks from here");
        w = darktorch.relic.StoneChild.waits(p);
        check(helper, w >= darktorch.relic.StoneChild.SOONEST && w <= darktorch.relic.StoneChild.LATEST, "and 15 to 25 minutes after: " + w);
        // Her pool: nothing from Dominion's home-region list, nothing unique or above Assiah, and something new while any is left.
        for (int band = 0; band < 3; band++) {
            var pool = darktorch.relic.StoneChild.pool(p, band);
            check(helper, pool.size() >= (band == 0 ? 60 : 15), "band " + band + " has a large pool: " + pool.size());
            java.util.Set<Item> seen = new java.util.HashSet<>();
            for (int i = 0; i < Math.min(pool.size(), 30); i++) {
                ItemStack s = darktorch.relic.StoneChild.from(p, band, level.getRandom());
                check(helper, !s.isEmpty() && darktorch.relic.StoneChild.allowed(s.getItem()), "band " + band + " gave " + s);
                if (band == 0) check(helper, seen.add(s.getItem()), "she gives something she hasn't given before: " + s);
            }
        }
        check(helper, darktorch.relic.StoneChild.from(p, 2, level.getRandom()) != null, "fine things");
        check(helper, !darktorch.relic.StoneChild.allowed(net.minecraft.world.item.Items.IRON_INGOT) && !darktorch.relic.StoneChild.allowed(net.minecraft.world.item.Items.OAK_LOG), "no ingots, no logs");
        ItemStack favor = darktorch.relic.ChildsFavor.of(p);
        var who = favor.get(net.minecraft.core.component.DataComponents.PROFILE);
        check(helper, who != null && who.partialProfile().id().equals(p.getUUID()), "A Child's Favor is a drawing of them");
        // The rule of peace.
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 2));
        darktorch.relic.StoneChild.struck(p, z, level.getGameTime());
        check(helper, darktorch.relic.StoneChild.sulks(p), "strike something that hasn't struck you and she sits");
        p.hurtServer(level, level.damageSources().mobAttack(z), 0.5f);
        check(helper, !darktorch.relic.StoneChild.sulks(p), "until it strikes you back");
        darktorch.relic.StoneChild.struck(p, z, level.getGameTime());
        check(helper, !darktorch.relic.StoneChild.sulks(p), "striking back at what struck you is fine");
        var pig = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.PIG, new BlockPos(2, 1, 2));
        darktorch.relic.StoneChild.struck(p, pig, level.getGameTime());
        check(helper, darktorch.relic.StoneChild.sulks(p), "a pig that never struck you");
        z.discard();
        pig.discard();
        c.discard();
        darktorch.relic.StoneChild.forget(p);
    }

    static void childsFavor(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var reg = darktorch.relic.RelicRegister.of(level);
        BlockPos at = helper.absolutePos(new BlockPos(1, 1, 2));
        level.setBlockAndUpdate(at, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
        var chest = (net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(at);
        var mausoleum = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, DarkTorchMod.id("chests/binah_mausoleum"));
        check(helper, darktorch.relic.ChildsFavor.floor(level.getServer(), mausoleum) == darktorch.relic.RelicLoot.Floor.BINAH, "a Binah chest's table rolls for Binah");
        var barrel = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, DarkTorchMod.id("chests/binah_camp_barrel"));
        check(helper, darktorch.relic.ChildsFavor.floor(level.getServer(), barrel) == null, "a camp barrel rolls for no relic");
        chest.setLootTable(barrel, 1);
        check(helper, darktorch.relic.ChildsFavor.wish(level, p, chest, level.getRandom()).isEmpty() && chest.getLootTable() != null, "not spent on a chest that can't hold a relic, and the chest is untouched");
        chest.setLootTable(mausoleum, 2);
        darktorch.relic.Grade best = null;
        for (var g : darktorch.relic.Grade.values()) if (darktorch.relic.RelicLoot.chance(darktorch.relic.RelicLoot.Floor.BINAH, g) > 0 && darktorch.relic.RelicLoot.pool(darktorch.relic.RelicLoot.Floor.BINAH, g).stream().anyMatch(r -> !r.once() || !reg.isOut(r.item().get()))) best = g;
        ItemStack got = darktorch.relic.ChildsFavor.wish(level, p, chest, level.getRandom());
        // By the loot table's own list, since a placed relic (the coffin) is a block item, not a RelicItem.
        final var bestGrade = best;
        var gotRelic = darktorch.relic.RelicLoot.pool(darktorch.relic.RelicLoot.Floor.BINAH, best).stream().filter(r -> r.item().get() == got.getItem()).findFirst();
        check(helper, gotRelic.isPresent(), "one certain relic of the best grade Binah can still give (" + bestGrade + "): " + got);
        check(helper, chest.getLootTable() == null, "the chest is opened");
        boolean in = false;
        for (int i = 0; i < chest.getContainerSize(); i++) if (chest.getItem(i).is(got.getItem())) in = true;
        check(helper, in, "and it's in the chest");
        // Never one they hold: hold every one of that grade but one, and it gives the one.
        // Give back the first one before counting what's left, or a once-only first wish is missing from the count but can still come.
        if (gotRelic.get().once()) reg.lost(got.getItem());
        var pool = darktorch.relic.RelicLoot.pool(darktorch.relic.RelicLoot.Floor.BINAH, best).stream().filter(r -> !r.once() || !reg.isOut(r.item().get())).toList();
        if (pool.size() > 1) {
            var left = pool.get(0).item().get();
            p.getInventory().clearContent();
            for (var r : pool) if (r.item().get() != left) p.getInventory().add(new ItemStack(r.item().get()));
            chest.setLootTable(mausoleum, 3);
            ItemStack again = darktorch.relic.ChildsFavor.wish(level, p, chest, level.getRandom());
            check(helper, again.is(left), "never one they hold: " + again + ", not " + left);
            if (pool.get(0).once()) reg.lost(left);
            p.getInventory().clearContent();
        }
        level.removeBlock(at, false);
    }

    static void wick(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var lights = darktorch.relic.Wick.Lights.of(level);
        lights.clear();
        p.getInventory().clearContent();
        BlockPos floor = helper.absolutePos(new BlockPos(1, 0, 1));
        BlockPos candle = floor.above();
        level.setBlock(candle, net.minecraft.world.level.block.Blocks.CANDLE.defaultBlockState(), 3);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Relics.THE_WICK.get()));
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(candle), net.minecraft.core.Direction.UP, candle, false);
        Relics.THE_WICK.get().useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
        var LIT = net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
        check(helper, darktorch.relic.Wick.holds(level, candle) && level.getBlockState(candle).getValue(LIT) && p.getMainHandItem().isEmpty(), "the Wick goes into the candle, and it's lit");
        // Put out any way, it's lit again.
        level.setBlock(candle, level.getBlockState(candle).setValue(LIT, false), 3);
        darktorch.relic.Wick.steady(level);
        check(helper, level.getBlockState(candle).getValue(LIT), "it can never be put out");
        check(helper, !darktorch.abyss.SnuffedBlock.takes(level, candle), "the floor's dark can't snuff it");
        darktorch.abyss.Malkuth.out(level, candle, level.getBlockState(candle));
        check(helper, level.getBlockState(candle).getValue(LIT) && level.getBlockState(candle).is(net.minecraft.world.level.block.Blocks.CANDLE), "nor anything that eats lights");
        // One at a time.
        BlockPos lantern = candle.east(2);
        level.setBlock(lantern, net.minecraft.world.level.block.Blocks.LANTERN.defaultBlockState(), 3);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Relics.THE_WICK.get()));
        Relics.THE_WICK.get().useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(lantern), net.minecraft.core.Direction.UP, lantern, false)));
        check(helper, !darktorch.relic.Wick.holds(level, lantern) && !p.getMainHandItem().isEmpty(), "one at a time");
        p.getInventory().clearContent();
        // Nothing spawns within 8 blocks, but a boss's own call still comes.
        check(helper, darktorch.relic.Wick.near(level, candle.east(5)) && !darktorch.relic.Wick.near(level, candle.east(12)), "within 8 blocks");
        var z = net.minecraft.world.entity.EntityTypes.ZOMBIE.spawn(level, candle.east(4), net.minecraft.world.entity.EntitySpawnReason.NATURAL);
        check(helper, z == null, "nothing spawns near it");
        var called = net.minecraft.world.entity.EntityTypes.ZOMBIE.spawn(level, candle.east(4), net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        check(helper, called != null, "a summoned one still comes");
        called.discard();
        // Breaking the light gives it back.
        level.destroyBlock(candle, false);
        darktorch.relic.Wick.steady(level);
        boolean back = false;
        for (ItemStack s : p.getInventory()) if (s.is(Relics.THE_WICK.get())) back = true;
        check(helper, back && !darktorch.relic.Wick.holds(level, candle), "breaking the light gives it back");
        p.getInventory().clearContent();
        level.setBlock(lantern, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        lights.clear();
    }

    static void hindSight(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        darktorch.relic.HindSight.quiet();
        check(helper, !darktorch.relic.HindSight.open(p), "nothing without it");
        wear(helper, p, Relics.HIND_SIGHT.get());
        check(helper, darktorch.relic.HindSight.open(p), "worn, it sees");
        darktorch.relic.HindSight.played(level, p.blockPosition().offset(10, 0, 0));
        check(helper, !darktorch.relic.HindSight.open(p), "a note played 10 blocks off shuts it");
        darktorch.relic.HindSight.quiet();
        darktorch.relic.HindSight.played(level, p.blockPosition().offset(20, 0, 0));
        check(helper, darktorch.relic.HindSight.open(p), "20 blocks off it doesn't");
        darktorch.relic.HindSight.quiet();
        BlockPos box = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlockAndUpdate(box, net.minecraft.world.level.block.Blocks.BELL.defaultBlockState());
        if (level.getBlockEntity(box) instanceof net.minecraft.world.level.block.entity.BellBlockEntity b) {
            b.shaking = true;
            check(helper, !darktorch.relic.HindSight.open(p), "a ringing bell shuts it");
            b.shaking = false;
        }
        level.removeBlock(box, false);
        p.setYHeadRot(0);
        check(helper, darktorch.relic.HindSight.fromBehind(p, p.position().add(0, 0, -2)) && !darktorch.relic.HindSight.fromBehind(p, p.position().add(0, 0, 2)), "it knows behind from in front");
    }

    static void ringingShard(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        darktorch.relic.RingingShard.forget(p);
        wear(helper, p, Relics.RINGING_SHARD.get());
        p.setHealth(p.getMaxHealth());
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 1, 1));
        var hid = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.PIG, new BlockPos(3, 1, 3));
        hid.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY, 200));
        var plain = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.PIG, new BlockPos(4, 1, 3));
        check(helper, darktorch.relic.RingingShard.ready(p), "ready");
        p.setInvulnerableTime(0);
        p.hurtServer(level, level.damageSources().mobAttack(z), 4);
        check(helper, p.getHealth() == p.getMaxHealth(), "it stops one whole blow: " + p.getHealth());
        check(helper, hid.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING) && !plain.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING), "and shows what's hidden near, only that");
        check(helper, !darktorch.relic.RingingShard.ready(p), "then it's dull");
        check(helper, Relics.worn(p).stream().anyMatch(st -> st.is(Relics.RINGING_SHARD.get()) && st.getOrDefault(Relics.RESTS_UNTIL.get(), 0L) > level.getGameTime()), "and the worn shard shows it's dull, for everyone's client");
        p.setInvulnerableTime(0);
        p.hurtServer(level, level.damageSources().mobAttack(z), 2);
        check(helper, p.getHealth() < p.getMaxHealth(), "dull, the next blow lands");
        p.setHealth(p.getMaxHealth());
        darktorch.relic.RingingShard.forget(p);
        p.setInvulnerableTime(0);
        var ds = level.damageSources();
        check(helper, !darktorch.relic.RingingShard.stops(ds.onFire()) && !darktorch.relic.RingingShard.stops(ds.inFire()) && !darktorch.relic.RingingShard.stops(ds.fall()) && !darktorch.relic.RingingShard.stops(ds.magic()) && !darktorch.relic.RingingShard.stops(ds.fellOutOfWorld()), "fire, poison, falls and the void aren't blows it stops");
        p.hurtServer(level, ds.fall(), 4);
        check(helper, p.getHealth() < p.getMaxHealth() && darktorch.relic.RingingShard.ready(p), "a fall neither spends it nor is stopped: " + p.getHealth());
        p.setHealth(p.getMaxHealth());
        // Rung true: its key just before the blow, back in 45 seconds, not 90.
        ((darktorch.relic.RingingShard) Relics.RINGING_SHARD.get()).power(p, ItemStack.EMPTY);
        long now = level.getGameTime();
        p.setInvulnerableTime(0);
        p.hurtServer(level, level.damageSources().mobAttack(z), 4);
        long dull = p.getPersistentData().getLongOr("darktorch_shard_dull", 0) - now;
        check(helper, p.getHealth() == p.getMaxHealth() && dull <= darktorch.relic.RingingShard.TRUE && dull > darktorch.relic.RingingShard.TRUE - 5, "rung true, back in 45 seconds: " + dull);
        // A press that no blow follows dulls it for 20.
        darktorch.relic.RingingShard.forget(p);
        ((darktorch.relic.RingingShard) Relics.RINGING_SHARD.get()).power(p, ItemStack.EMPTY);
        p.getPersistentData().putLong("darktorch_shard_pressed", level.getGameTime() - darktorch.relic.RingingShard.READY - 1);
        darktorch.relic.RingingShard.tickForTests(p);
        dull = p.getPersistentData().getLongOr("darktorch_shard_dull", 0) - level.getGameTime();
        check(helper, !darktorch.relic.RingingShard.ready(p) && dull <= darktorch.relic.RingingShard.MISTIMED && dull > darktorch.relic.RingingShard.MISTIMED - 5, "mistimed, dull for 20: " + dull);
        darktorch.relic.RingingShard.forget(p);
        z.discard();
        hid.discard();
        plain.discard();
    }

    static void devourer(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        ItemStack mouth = new ItemStack(Relics.DEVOURER.get());
        check(helper, !darktorch.relic.Devourer.feed(mouth, new ItemStack(Relics.HALF_A_CROWN.get())), "it refuses Husks");
        check(helper, darktorch.relic.Devourer.feed(mouth, new ItemStack(Relics.OWLS_EYE.get())) && darktorch.relic.Devourer.swallows(mouth) == 30, "a Yetzirah relic feeds it 30 swallows");
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 2));
        check(helper, !darktorch.relic.Devourer.swallowable(z, p), "a mob at full health won't go down");
        z.setHealth(2);
        check(helper, darktorch.relic.Devourer.swallowable(z, p), "weakened, it will");
        darktorch.relic.Devourer.swallow(level, p, z);
        check(helper, z.isRemoved() && darktorch.relic.Devourer.full(p), "swallowed");
        var out = darktorch.relic.Devourer.spit(level, p, darktorch.relic.Devourer.inside(p));
        check(helper, out != null && out.isAlive() && !darktorch.relic.Devourer.full(p), "spat out alive");
        out.discard();
        var z2 = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 2));
        darktorch.relic.Devourer.swallow(level, p, z2);
        darktorch.relic.Devourer.digest(p);
        check(helper, p.getAbsorptionAmount() >= darktorch.relic.Devourer.HEARTS, "kept down, 5 hearts: " + p.getAbsorptionAmount());
    }

    static void beltOfTruth(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.BELT_OF_TRUTH.get());
        ItemStack sword = new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD);
        var sharp = helper.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS);
        sword.enchant(sharp, 3);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, sword);
        sword.hurtAndBreak(sword.getMaxDamage() + 50, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        check(helper, !sword.isEmpty() && sword.getDamageValue() == sword.getMaxDamage() - 1, "it stops at one: " + sword.getDamageValue());
        check(helper, net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(sharp, sword) == 0, "at one, no enchantment");
        double[] dmg = {0};
        sword.forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (a, m) -> {
            if (a.equals(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)) dmg[0] += m.amount();
        });
        check(helper, Math.abs(dmg[0] - 3) < 1e-6, "and half its damage: " + dmg[0]);
        sword.setDamageValue(0);
        check(helper, net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(sharp, sword) == 3, "mended, it's whole again");
        Relics.takeOff(p, Relics.BELT_OF_TRUTH.get());
        ItemStack bare = new ItemStack(net.minecraft.world.item.Items.WOODEN_SWORD);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, bare);
        bare.hurtAndBreak(bare.getMaxDamage() + 5, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        check(helper, bare.isEmpty(), "without it, gear breaks");
    }

    static void kudzu(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        BlockPos start = helper.absolutePos(new BlockPos(0, 2, 1));
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 1));
        var g = darktorch.relic.MileAMinute.start(level, p, start, net.minecraft.world.phys.Vec3.atCenterOf(start.east(6)));
        check(helper, g != null && level.getBlockState(start).is(Relics.KUDZU.get()), "it erupts where it lands");
        g.grow();
        g.grow();
        check(helper, g.vine.size() == 3 && g.vine.getLast().equals(start.east(2)), "it grows toward the mark: " + g.vine);
        for (BlockPos b : g.vine) check(helper, level.getBlockState(b).getValue(darktorch.relic.MileAMinute.Kudzu.AXIS) == net.minecraft.core.Direction.Axis.X, "its stem runs the way it grows: " + b);
        check(helper, z.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS), "and holds what it reaches");
        g.dies();
        for (BlockPos b : g.vine) check(helper, level.getChunkAt(b).getTicksForSerialization(level.getGameTime()).blocks().stream().anyMatch(t -> t.pos().equals(b) && t.delay() == darktorch.relic.MileAMinute.DRY), "the dry vine stands its ten minutes: " + b);
        check(helper, level.getBlockState(start).getValue(darktorch.relic.MileAMinute.Kudzu.DRY), "then it dries");
        for (BlockPos b : g.vine) level.removeBlock(b, false);
        z.discard();
    }

    static void marbleDay(GameTestHelper helper, ServerPlayer p) {
        for (int i = 0; i < darktorch.relic.ClearMarble.A_DAY; i++) check(helper, darktorch.relic.ClearMarble.chip(p), "64 a day");
        check(helper, !darktorch.relic.ClearMarble.chip(p) && darktorch.relic.ClearMarble.chipped(p) == 64, "and no more");
    }

    static void fletcher(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        ItemStack pattern = new ItemStack(Relics.FLETCHERS_PATTERN.get());
        var back = pattern.getItem().getCraftingRemainder(pattern);
        check(helper, back != null && back.item().value() == Relics.FLETCHERS_PATTERN.get(), "crafted with, it is handed back");
        java.util.List<ItemStack> grid = new java.util.ArrayList<>();
        grid.add(pattern);
        for (int i = 0; i < 6; i++) grid.add(new ItemStack(net.minecraft.world.item.Items.ARROW));
        grid.add(new ItemStack(net.minecraft.world.item.Items.IRON_INGOT));
        grid.add(new ItemStack(net.minecraft.world.item.Items.IRON_CHAIN));
        var made = level.recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, net.minecraft.world.item.crafting.CraftingInput.of(3, 3, grid), level)
                .map(r -> r.value().assemble(net.minecraft.world.item.crafting.CraftingInput.of(3, 3, grid))).orElse(ItemStack.EMPTY);
        check(helper, made.is(Relics.PINNING_ARROW.get()) && made.getCount() == 6, "pattern, arrows, iron and chain make Pinning arrows: " + made);
        var at = helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 2.5, 1.5));
        var shaft = (darktorch.relic.FletchersPattern.Shaft) Relics.SPLITTING_ARROW.get().createArrow(level, new ItemStack(Relics.SPLITTING_ARROW.get()), p, null);
        shaft.setPos(at.x, at.y, at.z);
        shaft.setNoGravity(true);
        level.addFreshEntity(shaft);
        shaft.splits(level);
        var three = level.getEntitiesOfClass(darktorch.relic.FletchersPattern.Shaft.class, new net.minecraft.world.phys.AABB(at, at).inflate(1));
        check(helper, three.size() == 3, "a Splitting arrow becomes three: " + three.size());
        three.forEach(net.minecraft.world.entity.Entity::discard);
        BlockPos lit = BlockPos.containing(at);
        check(helper, darktorch.relic.FletchersPattern.Light.put(level, lit, darktorch.relic.FletchersPattern.LIT) && level.getBlockState(lit).getLightEmission(level, lit) == 8, "a Lamp arrow gives true light");
        level.setBlock(lit, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
    }

    static void woodCrown(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        darktorch.relic.CrownOfTheWood.won(level, p);
        ItemStack crown = ItemStack.EMPTY;
        for (ItemStack s : p.getInventory()) if (s.is(Relics.CROWN_OF_THE_WOOD.get())) crown = s.copy();
        check(helper, !crown.isEmpty(), "beating the King gives the crown");
        p.getInventory().clearContent();
        Relics.putOn(p, crown.copy());
        check(helper, darktorch.relic.CrownOfTheWood.king(p), "worn, they're king");
        var a = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
        var b = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 2));
        var e = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(p, new net.neoforged.neoforge.common.damagesource.DamageContainer(p.damageSources().mobAttack(a), 10));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(e);
        check(helper, e.getAmount() == 10 && a.getUUID().equals(darktorch.relic.CrownOfTheWood.challenger(p)), "the first to strike is the challenger, at full harm");
        e = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(p, new net.neoforged.neoforge.common.damagesource.DamageContainer(p.damageSources().mobAttack(b), 10));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(e);
        check(helper, Math.abs(e.getAmount() - 4) < 1e-4, "anything else does 60% less: " + e.getAmount());
        darktorch.relic.CrownOfTheWood.won(level, p);
        check(helper, darktorch.relic.CrownOfTheWood.stale(level, crown), "won again elsewhere, the old copy is stale");
        darktorch.relic.CrownOfTheWood.pass(level, p, crown.copy(), p.damageSources().mobAttack(b));
        check(helper, b.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(Relics.CROWN_OF_THE_WOOD.get()) && b.isPersistenceRequired(), "a mob that kills the king wears it, and stays");
        a.discard();
        b.discard();
    }

    static void bridle(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        ItemStack b = new ItemStack(Relics.UNICORNS_BRIDLE.get());
        // It comes 2.2 blocks ahead. Face ground that ticks: a plot's edge can fall in a chunk that never wakes, and nothing finds a creature there.
        for (float yaw : new float[] {p.getYRot(), 0, 90, 180, 270})
            if (level.isPositionEntityTicking(net.minecraft.core.BlockPos.containing(p.position().add(Vec3.directionFromRotation(0, yaw).scale(2.2))))) {
                p.setYRot(yaw);
                break;
            }
        check(helper, darktorch.relic.UnicornsBridle.call(level, p, b, false), "it comes");
        var u = darktorch.relic.UnicornsBridle.out(level, darktorch.relic.UnicornsBridle.bond(b));
        check(helper, u != null && u.tame(), "a tame Unicorn, bound to the bridle" + (level.isPositionEntityTicking(net.minecraft.core.BlockPos.containing(p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(2.2)))) ? "" : " (it came on ground that doesn't tick)"));
        p.startRiding(u, true, false);
        check(helper, u.getControllingPassenger() == p, "it lets its caller ride");
        u.setOnGround(false);
        for (int i = 0; i < 10; i++) u.ridden();
        check(helper, u.airLeft() == darktorch.abyss.mob.Unicorn.AIR_RUN - 10, "air is spent off the ground: " + u.airLeft());
        u.setOnGround(true);
        for (int i = 0; i < darktorch.abyss.mob.Unicorn.GROUND_AGAIN; i++) u.ridden();
        check(helper, u.airLeft() == darktorch.abyss.mob.Unicorn.AIR_RUN, "2 seconds on the ground gives it back");
        p.stopRiding();
        check(helper, darktorch.relic.UnicornsBridle.call(level, p, b, false) && u.isRemoved() && darktorch.relic.UnicornsBridle.out(level, darktorch.relic.UnicornsBridle.bond(b)) == null, "it goes");
        darktorch.relic.UnicornsBridle.rest(p, level.getGameTime());
        check(helper, !darktorch.relic.UnicornsBridle.call(level, p, b, false), "dead, it won't come for an hour");
        p.getInventory().add(b);
        darktorch.relic.UnicornsBridle.fallsApart(level, p);
        check(helper, !p.getInventory().contains(s -> s.is(Relics.UNICORNS_BRIDLE.get())), "killing one, the bridle falls apart");
    }

    static void carp(GameTestHelper helper, ServerPlayer p) {
        ItemStack tail = new ItemStack(Relics.CARPS_TAIL.get());
        check(helper, tail.isEnchantable() && tail.getMaxDamage() > 0, "leggings that can be enchanted");
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, tail);
        float speed = (float) p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        darktorch.relic.CarpsTail.leftWater(p, helper.getLevel().getGameTime());
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        check(helper, darktorch.relic.CarpsTail.flopping(p) && p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) < speed, "just out of the water, it flops");
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, ItemStack.EMPTY);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        check(helper, Math.abs(p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) - speed) < 1e-6, "taken off, the legs come back");
    }

    /** 10 damage; what it hits burns; a full swing strikes all round at three quarters; the Turning can't be swung through, and burns what's near. */
    static void michaelsSword(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        ItemStack sword = new ItemStack(Relics.MICHAELS_SWORD.get());
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, sword);
        // What it gives in the hand (the player's own attributes only take it up on their next tick).
        double dmg = sword.getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS, net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY)
                .compute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 1, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        check(helper, Math.abs(dmg - 10) < 1e-3 && sword.has(net.minecraft.core.component.DataComponents.DAMAGE_RESISTANT) && sword.getMaxDamage() > 2031, "10 damage, fireproof, harder-wearing than netherite: " + dmg);
        var aimed = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.PIG, new BlockPos(1, 2, 1));
        var near = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.PIG, new BlockPos(2, 2, 1));
        aimed.setPos(p.getX() + 1, p.getY(), p.getZ());
        near.setPos(p.getX() - 1.5, p.getY(), p.getZ());
        aimed.hurtServer(level, p.damageSources().playerAttack(p), 1);
        check(helper, aimed.getRemainingFireTicks() > 0, "what it hits burns");
        float before = near.getHealth();
        darktorch.relic.WholeArmour.round(p, aimed);
        check(helper, near.getHealth() < before && near.getRemainingFireTicks() > 0, "a full swing strikes and burns what's round you");
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 2, 2));
        var e = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(z, new net.neoforged.neoforge.common.damagesource.DamageContainer(p.damageSources().playerAttack(p), 4));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(e);
        check(helper, Math.abs(e.getAmount() - 6) < 1e-3, "the undead take half again: " + e.getAmount());
        check(helper, sword.getItem().use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND).consumesAction(), "used, it turns");
        check(helper, p.getCooldowns().isOnCooldown(sword), "and then not for a minute");
        var swing = new net.neoforged.neoforge.event.entity.player.AttackEntityEvent(p, aimed);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(swing);
        check(helper, swing.isCanceled(), "it can't be swung while it wheels");
        aimed.discard();
        near.discard();
        z.discard();
        p.getPersistentData().remove("darktorch_michael_turns");
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    /** Five worn together for ten minutes and the Sword: it lights, burns as the best armour, locks on, and goes out cold. */
    static void wholeArmour(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        for (Item i : darktorch.relic.WholeArmour.pieces()) wear(helper, p, i);
        ItemStack sword = new ItemStack(Relics.MICHAELS_SWORD.get());
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, sword);
        p.setShiftKeyDown(true);
        long now = level.getGameTime();
        darktorch.relic.WholeArmour.tick(p, now);
        sword.getItem().use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
        check(helper, !darktorch.relic.WholeArmour.locked(p), "not before they've been worn together ten minutes");
        p.getPersistentData().putInt("darktorch_whole_together", darktorch.relic.WholeArmour.TOGETHER);
        darktorch.relic.WholeArmour.tick(p, now);
        sword.getItem().use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
        check(helper, darktorch.relic.WholeArmour.locked(p), "ready, sneaking and using the Sword lights it");
        long lit = p.getPersistentData().getLongOr("darktorch_whole_lit", 0L);
        // Burning, as if it were a little after the wind.
        p.getPersistentData().putLong("darktorch_whole_lit", level.getGameTime() - darktorch.relic.WholeArmour.SILENCE - 5);
        darktorch.relic.WholeArmour.tick(p, level.getGameTime());
        check(helper, darktorch.relic.WholeArmour.burning(p) && Math.abs(p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR) - 20) < 1e-3
                && p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE) >= 1, "lit: the best armour, and you stand");
        // Their own enchantments had taken 2 of 10: that's put back, and Protection IV's 64% taken instead.
        var hit = new net.neoforged.neoforge.common.damagesource.DamageContainer(p.damageSources().generic(), 10);
        hit.setReduction(net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction.ENCHANTMENTS, 2);
        var hurt = new net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre(p, hit);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(hurt);
        check(helper, Math.abs(hurt.getNewDamage() - 3.6f) < 1e-3, "and it takes what Protection IV would, in place of their own: " + hurt.getNewDamage());
        var kb = new net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent(p, 1, 1, 0);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(kb);
        check(helper, kb.isCanceled(), "nothing throws you back");
        // Burnt out.
        p.getPersistentData().putLong("darktorch_whole_lit", level.getGameTime() - darktorch.relic.WholeArmour.BURN);
        darktorch.relic.WholeArmour.tick(p, level.getGameTime());
        check(helper, !darktorch.relic.WholeArmour.locked(p) && p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR) < 20, "after 90 seconds it goes out");
        check(helper, !Relics.isWorn(p, Relics.BELT_OF_TRUTH.get()) && darktorch.relic.WholeArmour.worn(p) == 0, "cold, the pieces have no powers of their own");
        check(helper, darktorch.relic.WholeArmour.cold(p.getMainHandItem(), level.getGameTime()), "and the Sword is a plain sword");
        p.getPersistentData().putInt("darktorch_whole_together", darktorch.relic.WholeArmour.TOGETHER);
        p.getMainHandItem().getItem().use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
        check(helper, !darktorch.relic.WholeArmour.locked(p), "and it can't be lit again for now");
        check(helper, lit > 0, "lit at a time");
        check(helper, !darktorch.relic.Devourer.eats(new ItemStack(Relics.BELT_OF_TRUTH.get())) && !darktorch.relic.Devourer.eats(new ItemStack(Relics.MICHAELS_SWORD.get())), "no piece can be eaten");
        p.setShiftKeyDown(false);
        for (Item i : darktorch.relic.WholeArmour.pieces()) Relics.takeOff(p, i);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    static void blackSun(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        darktorch.relic.TiferetRelics.closeAll();
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        var at = z.position().add(0, z.getBbHeight() / 2, 0).add(0.5, 0, 0);
        var hole = darktorch.relic.TiferetRelics.open(level, at, p);
        float was = z.getHealth();
        var before = z.getDeltaMovement();
        // Ticks are counted down from 6 seconds; it crushes on whole seconds.
        darktorch.relic.TiferetRelics.tickOnce(hole);
        check(helper, z.getDeltaMovement().x > before.x, "it falls toward the hole");
        darktorch.relic.TiferetRelics.drawIn(hole, z, true);
        check(helper, was - z.getHealth() >= 7.9f, "at its heart it crushes for 4 hearts: " + (was - z.getHealth()));
        darktorch.relic.TiferetRelics.closeAll();
        darktorch.relic.TiferetRelics.rest(p, false);
        z.discard();
    }

    static void battery(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        darktorch.relic.Battery.forget(p);
        wear(helper, p, Relics.BATTERY.get());
        ItemStack pack = Relics.worn(p).stream().filter(s -> s.is(Relics.BATTERY.get())).findFirst().orElseThrow();
        pack.set(Relics.DRUM.get(), darktorch.relic.Battery.Drum.FULL);
        java.util.function.BiFunction<Double, Double, net.minecraft.world.entity.monster.zombie.Zombie> zombie = (up, off) -> {
            var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 2, 1));
            z.setNoGravity(true);
            z.setPos(p.getX() + off, p.getY() + up, p.getZ());
            darktorch.relic.Wings.forget(z);
            darktorch.relic.Battery.forgetSeen(z);
            return z;
        };
        Vec3 going = new Vec3(0.2, 0, 0), drifting = new Vec3(0.015, 0, 0);
        // Above the plot is a barrier roof, and above that whatever ground the plot was put in, which differs from plot to plot.
        // Open a shaft over the wearer for the while, keeping what was there to put back.
        java.util.Map<BlockPos, net.minecraft.world.level.block.state.BlockState> roof = new java.util.LinkedHashMap<>();
        for (BlockPos r : BlockPos.betweenClosed(p.blockPosition().offset(-1, 2, -1), p.blockPosition().offset(2, 8, 1)))
            if (!level.getBlockState(r).isAir()) {
                roof.put(r.immutable(), level.getBlockState(r));
                level.setBlock(r, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
            }
        // What stands still is left alone, and so is what moves at your level.
        var still = zombie.apply(5.0, 0.0);
        var low = zombie.apply(3.0, 1.0);
        darktorch.relic.Battery.saw(still, Vec3.ZERO);
        darktorch.relic.Battery.saw(low, going);
        check(helper, darktorch.relic.Battery.choose(p) == null, "nothing still or low is fired on, but " + darktorch.relic.Battery.choose(p));
        var z = zombie.apply(5.0, 1.0);
        darktorch.relic.Battery.saw(z, going);
        check(helper, darktorch.relic.Battery.choose(p) == z, "what moves above is fired on (in sight " + p.hasLineOfSight(z) + ", " + level.getBlockState(level.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(), z.getEyePosition(), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getBlockPos()) + " at " + level.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(), z.getEyePosition(), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getBlockPos().subtract(p.blockPosition()) + "), not " + darktorch.relic.Battery.choose(p));
        // A slow drift counts as moving: a fifth of a block a second and up.
        darktorch.relic.Battery.saw(z, drifting);
        check(helper, darktorch.relic.Battery.choose(p) == z, "what drifts slowly above is fired on too, not " + darktorch.relic.Battery.choose(p));
        darktorch.relic.Battery.saw(z, going);
        // (Whatever hunts you comes first: not checked here, as no mob will hunt a test's player, who is always in creative.)
        // A shot: one from the drum, the gun that fired it told, and a heart off its mark, the half second after a hurt notwithstanding.
        var shot = darktorch.relic.Battery.fire(level, p, pack, z, false, 0, false);
        check(helper, darktorch.relic.Battery.drum(pack).shots() == 59, "a shot spends one of 60: " + darktorch.relic.Battery.drum(pack));
        var laid = darktorch.relic.Battery.laid(p);
        check(helper, laid.target() == z.getId() && laid.shot() == level.getGameTime() && laid.gun() >= 1 && laid.gun() <= 9, "the guns are laid on it, and the shot told: " + laid);
        float was = z.getHealth();
        z.hurtServer(level, level.damageSources().generic(), 1);
        was = z.getHealth();
        shot.strike(z);
        check(helper, was - z.getHealth() > 1.8f && was - z.getHealth() <= 2.001f, "a shot wounds for 1 heart (less the zombie's own armour), straight after another hurt: " + (was - z.getHealth()));
        shot.discard();
        var other = helper.makeMockServerPlayerInLevel();
        check(helper, darktorch.relic.Battery.harm(p, other, false) == (p.canHarmPlayer(other) ? 1 : 0), "half a heart to a player, and none where players may not fight");
        // Flak: 2 hearts beside its mark; a second shell within 10 seconds closes its wings.
        for (int i = 0; i < 2; i++) {
            var shell = darktorch.relic.Battery.fire(level, p, pack, z, true, 0, false);
            check(helper, shell.shell(), "every third burst is a shell");
            shell.setPos(z.getBoundingBox().getCenter().add(1, 0, 0));
            was = z.getHealth();
            shell.burst();
            check(helper, was - z.getHealth() > 3.6f && was - z.getHealth() <= 4.001f, "a shell bursts for 2 hearts (less armour): " + (was - z.getHealth()));
            check(helper, darktorch.relic.Wings.closed(z) == (i == 1), "only the second shell closes its wings (shell " + (i + 1) + ")");
        }
        darktorch.relic.Wings.forget(z);
        // Which gun: the light one nearest the way to the mark; a heavy one for a shell.
        float yaw = p.yBodyRot * net.minecraft.util.Mth.DEG_TO_RAD;
        Vec3 left = new Vec3(net.minecraft.util.Mth.cos(yaw), 0.3, net.minecraft.util.Mth.sin(yaw)), right = new Vec3(-left.x, 0.3, -left.z);
        check(helper, darktorch.relic.Battery.gun(p, left, false, 0) == 9 && darktorch.relic.Battery.gun(p, right, false, 0) == 1 && darktorch.relic.Battery.gun(p, new Vec3(0, 1, 0), true, 0) == 5,
                "the nearest gun fires: " + darktorch.relic.Battery.gun(p, left, false, 0) + ", " + darktorch.relic.Battery.gun(p, right, false, 0) + ", " + darktorch.relic.Battery.gun(p, new Vec3(0, 1, 0), true, 0));
        // The drum: emptied, it fills all the way first; otherwise it fills only when the sky is clear.
        pack.set(Relics.DRUM.get(), new darktorch.relic.Battery.Drum(1, false));
        darktorch.relic.Battery.fire(level, p, pack, z, false, 0, false).discard();
        var d = darktorch.relic.Battery.drum(pack);
        check(helper, d.shots() == 0 && d.empty(), "the last shot leaves it empty: " + d);
        check(helper, darktorch.relic.Battery.reloaded(d, false).equals(new darktorch.relic.Battery.Drum(1, true)), "an empty drum fills under fire");
        check(helper, darktorch.relic.Battery.reloaded(new darktorch.relic.Battery.Drum(59, true), false).equals(darktorch.relic.Battery.Drum.FULL), "and fires again only when full");
        check(helper, darktorch.relic.Battery.laid(p).dry() == level.getGameTime(), "the last shot lays the guns down: " + darktorch.relic.Battery.laid(p));
        // Empty, it fires nothing at what moves above, and the guns stay down until it is full again.
        darktorch.relic.Battery.saw(z, going);
        long rounds = level.getEntities(Relics.ROUND.get(), r -> true).size();
        for (int i = 0; i < 6; i++) darktorch.relic.Battery.tick(p);
        check(helper, level.getEntities(Relics.ROUND.get(), r -> true).size() == rounds && darktorch.relic.Battery.drum(pack).empty(), "an empty drum fires nothing");
        check(helper, darktorch.relic.Battery.laid(p).dry() != 0, "the guns are still down while it fills: " + darktorch.relic.Battery.laid(p));
        pack.set(Relics.DRUM.get(), darktorch.relic.Battery.Drum.FULL);
        darktorch.relic.Battery.tick(p);
        check(helper, darktorch.relic.Battery.laid(p).dry() == 0, "full again, they come back up: " + darktorch.relic.Battery.laid(p));
        var half = new darktorch.relic.Battery.Drum(30, false);
        check(helper, darktorch.relic.Battery.reloaded(half, false).equals(half) && darktorch.relic.Battery.reloaded(half, true).shots() == 31, "a drum in use fills only once the sky is clear");
        for (var e : new net.minecraft.world.entity.LivingEntity[] {still, low, z}) e.discard();
        other.discard();
        roof.forEach((r, stood) -> level.setBlock(r, stood, 2 | 16));
        Relics.takeOff(p, Relics.BATTERY.get());
    }

    private static double scale(net.minecraft.world.entity.LivingEntity e) {
        return e.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.SCALE);
    }

    static void mustardSeed(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        double reach = p.blockInteractionRange();
        p.setDeltaMovement(Vec3.ZERO);
        p.knockback(0.5, 1.0, 0.0, p.damageSources().generic(), 1f);
        double bare = p.getDeltaMovement().horizontalDistance();
        wear(helper, p, Relics.MUSTARD_SEED.get());
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        check(helper, Math.abs(scale(p) - 0.5) < 1e-6 && Math.abs(p.blockInteractionRange() - reach / 2) < 1e-6, "half the size and half the reach: " + scale(p) + ", " + p.blockInteractionRange());
        check(helper, p.getBbHeight() < 1, "short enough for a gap a block high: " + p.getBbHeight());
        check(helper, Math.abs(p.maxUpStep() - 0.3f) < 1e-4, "and steps half as high: " + p.maxUpStep());
        p.setDeltaMovement(Vec3.ZERO);
        p.knockback(0.5, 1.0, 0.0, p.damageSources().generic(), 1f);
        check(helper, Math.abs(p.getDeltaMovement().horizontalDistance() - bare * 1.5) < 0.02, "knocked half again as far: " + p.getDeltaMovement().horizontalDistance() + " against " + bare);
        p.setDeltaMovement(Vec3.ZERO);
        // Taken off under a low roof, they're put where they fit.
        BlockPos roof = p.blockPosition().above();
        var was = level.getBlockState(roof);
        level.setBlockAndUpdate(roof, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        Relics.takeOff(p, Relics.MUSTARD_SEED.get());
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        boolean fits = level.noCollision(p, p.getBoundingBox());
        level.setBlockAndUpdate(roof, was);
        check(helper, scale(p) == 1 && fits, "full size again, and not in the stone: " + scale(p) + ", fits " + fits + " at " + p.blockPosition().subtract(roof));
    }

    static void ogsMeasure(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        wear(helper, p, Relics.OGS_MEASURE.get());
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
        z.hurtServer(level, p.damageSources().playerAttack(p), 1);
        check(helper, Math.abs(scale(z) - 1.5) < 1e-6, "struck, it swells to half again: " + scale(z));
        z.hurtServer(level, p.damageSources().generic(), 1);
        z.damageCooldownTime = 0;
        z.hurtServer(level, p.damageSources().playerAttack(p), 1);
        check(helper, Math.abs(scale(z) - 1.5) < 1e-6, "and doesn't grow more for another blow: " + scale(z));
        double speed = z.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        darktorch.relic.OgsMeasure.wane(z);
        double bare = z.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        check(helper, Math.abs(speed - bare * (1 - darktorch.relic.OgsMeasure.SLOWS)) < 1e-6, "swollen, its speed is a fifth less (its walk about a third slower): " + speed + " against " + bare);
        check(helper, scale(z) == 1, "it goes down again");
        // Only bosses by name are spared, not whatever has a lot of health.
        var golem = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.IRON_GOLEM, new BlockPos(1, 1, 1));
        check(helper, golem.getMaxHealth() >= 100 && darktorch.relic.OgsMeasure.swell(p, golem), "an iron golem, no boss for all its health, swells");
        darktorch.relic.OgsMeasure.wane(golem);
        golem.discard();
        var other = helper.makeMockServerPlayerInLevel();
        boolean grew = darktorch.relic.OgsMeasure.swell(p, other);
        check(helper, grew == p.canHarmPlayer(other) && (!grew || Math.abs(scale(other) - 1.25) < 1e-6), "a player grows by a quarter, only where they may fight: " + scale(other));
        check(helper, !grew || Math.abs(other.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) - 0.1 * 0.9) < 1e-6, "and a tenth slower: " + other.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED));
        darktorch.relic.OgsMeasure.wane(other);
        other.discard();
        z.discard();
        Relics.takeOff(p, Relics.OGS_MEASURE.get());
    }

    static void scrip(GameTestHelper helper, ServerPlayer p) {
        var inv = p.getInventory();
        int slot = darktorch.relic.Scrip.SLOT;
        wear(helper, p, Relics.SCRIP.get());
        inv.setItem(slot, new ItemStack(Relics.MUSTARD_SEED.get()));
        inv.setItem(slot + 1, new ItemStack(net.minecraft.world.item.Items.DIAMOND));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        darktorch.relic.Scrip.died(p);
        check(helper, inv.getItem(slot).isEmpty() && !inv.getItem(slot + 1).isEmpty(), "dying, the first slot is taken out to keep, and nothing else");
        var back = helper.makeMockServerPlayerInLevel();
        darktorch.relic.Scrip.back(p, back);
        check(helper, back.getInventory().getItem(slot).is(Relics.MUSTARD_SEED.get()), "back again, a relic is where it was: " + back.getInventory().getItem(slot));
        back.discard();
        // What's put in it within 10 seconds of a hurt isn't kept.
        inv.setItem(slot, ItemStack.EMPTY);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        darktorch.relic.Scrip.hurt(p);
        inv.setItem(slot, new ItemStack(net.minecraft.world.item.Items.DIAMOND));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        darktorch.relic.Scrip.died(p);
        check(helper, !inv.getItem(slot).isEmpty(), "swapped in under attack, it isn't kept");
        // A shulker box there isn't kept either.
        darktorch.relic.Scrip.forget(p);
        inv.setItem(slot, new ItemStack(net.minecraft.world.item.Items.SHULKER_BOX));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        darktorch.relic.Scrip.died(p);
        check(helper, !inv.getItem(slot).isEmpty(), "a shulker box isn't kept");
        inv.setItem(slot, ItemStack.EMPTY);
        inv.setItem(slot + 1, ItemStack.EMPTY);
        Relics.takeOff(p, Relics.SCRIP.get());
    }

    static void unspentCharge(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        BlockPos at = new BlockPos(2, 1, 2);
        helper.setBlock(at, Relics.UNSPENT_CHARGE_BLOCK.get());
        Relics.UNSPENT_CHARGE_BLOCK.get().setPlacedBy(level, helper.absolutePos(at), helper.getBlockState(at), p, ItemStack.EMPTY);
        check(helper, p.getUUID().equals(darktorch.relic.UnspentCharge.owner(level, helper.absolutePos(at))), "it knows whose it is");
        var tnt = darktorch.relic.UnspentCharge.light(level, helper.absolutePos(at), helper.getBlockState(at), p);
        check(helper, tnt != null && tnt.getBlockState().is(Relics.UNSPENT_CHARGE_BLOCK.get()), "lit, it's TNT that looks like itself");
        // Whose it is goes on the lit TNT itself, which is saved with the world, so it is still a charge after a restart.
        var copy = new net.minecraft.world.entity.item.PrimedTnt(net.minecraft.world.entity.EntityTypes.TNT, level);
        copy.getPersistentData().merge(tnt.getPersistentData());
        check(helper, darktorch.relic.UnspentCharge.isCharge(copy) && !darktorch.relic.UnspentCharge.isCharge(new net.minecraft.world.entity.item.PrimedTnt(net.minecraft.world.entity.EntityTypes.TNT, level)),
                "what's carried on it says it's a charge, and plain TNT isn't");
        copy.discard();
        // Set off by the edge of land its owner may not break, it breaks nothing inside that land: each block is asked for.
        BlockPos middle = helper.absolutePos(at);
        java.util.function.Consumer<net.neoforged.neoforge.event.level.block.BreakBlockEvent> claim = e -> {
            if (e.getPos().getX() > middle.getX()) e.setCanceled(true);
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.block.BreakBlockEvent.class, claim);
        BlockPos east = at.east(), west = at.west();
        helper.setBlock(east, net.minecraft.world.level.block.Blocks.DIRT);
        helper.setBlock(west, net.minecraft.world.level.block.Blocks.DIRT);
        // Lit, it has left its place, as it does in play (its own block would shield everything round it).
        helper.setBlock(at, net.minecraft.world.level.block.Blocks.AIR);
        try {
            level.explode(tnt, middle.getX() + 0.5, middle.getY() + 0.5, middle.getZ() + 0.5, 2f, net.minecraft.world.level.Level.ExplosionInteraction.TNT);
        } finally {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(claim);
        }
        check(helper, helper.getBlockState(east).is(net.minecraft.world.level.block.Blocks.DIRT) && helper.getBlockState(west).isAir(),
                "it breaks only outside the land it may not touch: east " + helper.getBlockState(east) + ", west " + helper.getBlockState(west));
        helper.setBlock(east, net.minecraft.world.level.block.Blocks.AIR);
        darktorch.relic.UnspentCharge.back(level.getServer(), true);
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).is(Relics.UNSPENT_CHARGE.get())) p.getInventory().setItem(i, ItemStack.EMPTY);
        helper.setBlock(at, Relics.UNSPENT_CHARGE_BLOCK.get());
        // It went off above (by hand), so its fuse is spent: taken away now it isn't one lost unexploded.
        tnt.setFuse(0);
        tnt.discard();
        int before = darktorch.relic.UnspentCharge.owed(helper.getLevel().getServer());
        darktorch.relic.UnspentCharge.gone(level, tnt.getUUID(), p.getUUID(), p.position());
        check(helper, darktorch.relic.UnspentCharge.owed(helper.getLevel().getServer()) == before + 1, "gone off, it's owed back");
        int had = p.getInventory().countItem(Relics.UNSPENT_CHARGE.get());
        darktorch.relic.UnspentCharge.back(level.getServer(), false);
        check(helper, p.getInventory().countItem(Relics.UNSPENT_CHARGE.get()) == had, "not before the minute is out");
        darktorch.relic.UnspentCharge.back(level.getServer(), true);
        check(helper, p.getInventory().countItem(Relics.UNSPENT_CHARGE.get()) == had + 1, "then it's in its owner's pack");
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).is(Relics.UNSPENT_CHARGE.get())) p.getInventory().setItem(i, ItemStack.EMPTY);
        helper.setBlock(at, net.minecraft.world.level.block.Blocks.AIR);
    }

    static void hinderingStep(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        darktorch.relic.HinderingStep.forget(p);
        // Ground under a row three wide at x 0, and room two high over it; whatever was there is put back after.
        java.util.Map<BlockPos, net.minecraft.world.level.block.state.BlockState> was = new java.util.LinkedHashMap<>();
        for (int z = 0; z < 3; z++) for (int y = 0; y < 3; y++) {
            BlockPos at = helper.absolutePos(new BlockPos(0, y, z));
            was.put(at, level.getBlockState(at));
            level.setBlock(at, (y == 0 ? net.minecraft.world.level.block.Blocks.STONE : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 2 | 16);
        }
        Vec3 stand = helper.absoluteVec(new Vec3(2.5, 1, 1.5));
        p.snapTo(stand.x, stand.y, stand.z, 0, 0);
        Vec3 east = new Vec3(1, 0, 0);
        try {
            check(helper, darktorch.relic.HinderingStep.raise(level, p, east), "running east, a wall rises behind");
            int walls = 0;
            for (int z = 0; z < 3; z++) for (int y = 1; y <= 2; y++) {
                BlockPos at = helper.absolutePos(new BlockPos(0, y, z));
                if (level.getBlockState(at).is(Relics.HINDERING_WALL.get()) && level.getBlockTicks().hasScheduledTick(at, Relics.HINDERING_WALL.get())) walls++;
            }
            check(helper, walls == 6, "three wide and two high, each to crumble: " + walls);
            check(helper, Relics.HINDERING_WALL.get().defaultBlockState().getDestroySpeed(level, BlockPos.ZERO) < 0.7f, "broken by hand in about a second");
            // It never replaces a block: the wall where it stands leaves no room for another.
            check(helper, !darktorch.relic.HinderingStep.raise(level, p, east), "no wall into a space that isn't empty");
            for (int z = 0; z < 3; z++) for (int y = 1; y <= 2; y++) level.setBlock(helper.absolutePos(new BlockPos(0, y, z)), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
            // Not over the void: a column with nothing under it, and there's no wall at all.
            level.setBlock(helper.absolutePos(new BlockPos(0, 0, 2)), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
            check(helper, !darktorch.relic.HinderingStep.raise(level, p, east), "no wall unless all three columns stand on ground");
            level.setBlock(helper.absolutePos(new BlockPos(0, 0, 2)), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2 | 16);
            // Not where a creature stands.
            var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(0, 1, 1));
            check(helper, !darktorch.relic.HinderingStep.raise(level, p, east), "no wall where a creature stands");
            z.discard();
            // Four at most at once.
            darktorch.relic.HinderingStep.forget(p);
            int rose = 0;
            for (int i = 0; i < 6; i++) {
                for (int zz = 0; zz < 3; zz++) for (int y = 1; y <= 2; y++) level.setBlock(helper.absolutePos(new BlockPos(0, y, zz)), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
                if (darktorch.relic.HinderingStep.raise(level, p, east)) rose++;
            }
            check(helper, rose == darktorch.relic.HinderingStep.AT_ONCE, "no more than four stand at once: " + rose);
        } finally {
            darktorch.relic.HinderingStep.forget(p);
            was.forEach((at, stood) -> level.setBlock(at, stood, 2 | 16));
        }
    }

    static void choir(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        darktorch.relic.BrassChoir.forget(p);
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        z.setNoGravity(true);
        z.setPos(p.getX(), p.getY() + 7, p.getZ());
        darktorch.relic.Wings.forget(z);
        float was = z.getHealth();
        darktorch.relic.BrassChoir.sing(level, p, z, 1, false);
        check(helper, Math.abs(was - z.getHealth() - 4) < 0.01 || was - z.getHealth() > 2, "a note wounds for 2 hearts: " + (was - z.getHealth()));
        check(helper, !darktorch.relic.Wings.closed(z), "an ordinary note doesn't close wings");
        darktorch.relic.BrassChoir.sing(level, p, z, 1, true);
        check(helper, darktorch.relic.Wings.closed(z), "the last note closes wings");
        darktorch.relic.Wings.forget(z);
        z.discard();
        // A player's closed wings hold them in a glide: out of flight, not climbing, sinking slowly, never dropped.
        var flier = helper.makeMockServerPlayerInLevel();
        // (A mock player is always in creative; what counts here is what the abilities say.)
        net.minecraft.world.level.GameType.SURVIVAL.updatePlayerAbilities(flier.getAbilities());
        flier.snapTo(p.getX(), p.getY() + 30, p.getZ(), 0, 0);
        flier.getAbilities().mayfly = true;
        flier.getAbilities().flying = true;
        flier.setDeltaMovement(0.3, 0.6, 0);
        flier.fallDistance = 20;
        flier.setOnGround(false);
        darktorch.relic.Wings.forget(flier);
        check(helper, darktorch.relic.Wings.close(flier, 80), "a player's wings close");
        double up = flier.getDeltaMovement().y;
        check(helper, !flier.getAbilities().flying, "out of flight");
        check(helper, up <= -0.05 && up >= -0.25, "held in a slow sink, not dropped or climbing: " + up);
        check(helper, flier.fallDistance == 0 && flier.getDeltaMovement().x == 0.3, "no fall is counted, and they keep going: " + flier.fallDistance);
        darktorch.relic.Wings.forget(flier);
        flier.discard();
    }

    static void ark(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        ItemStack folded = new ItemStack(Relics.LITTLE_ARK.get());
        p.setPos(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 5, 1.5)));
        var ark = darktorch.relic.LittleArk.setDown(level, p, helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1, 1.5)), folded, false);
        check(helper, ark != null && folded.isEmpty(), "it is set down");
        try {
            for (int i = 0; i < 3; i++) {
                var cow = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.COW, new BlockPos(1, 2, 1));
                if (ark.takes(cow)) ark.board(level, cow);
                else cow.discard();
            }
            check(helper, ark.count() == 2, "two of a kind, no more: " + ark.count());
            check(helper, ark.window(1) == darktorch.relic.LittleArk.Shape.WALKS && ark.window(2) == null, "a cow at each of two windows, the rest dark");
            var villager = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.VILLAGER, new BlockPos(1, 2, 1));
            check(helper, !darktorch.relic.LittleArk.mayCapture(villager, p), "no villagers");
            villager.discard();
            var out = ark.release(level, 0);
            check(helper, out != null && out.getType() == net.minecraft.world.entity.EntityTypes.COW && ark.count() == 1, "one comes out");
            out.discard();
            ItemStack packed = ark.pack(level);
            check(helper, ark.isRemoved() && darktorch.relic.LittleArk.aboard(packed) == 1, "packed up with the other aboard");
            var again = darktorch.relic.LittleArk.setDown(level, p, helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1, 1.5)), packed, false);
            check(helper, again != null && again.count() == 1, "set down again, the cow is still aboard");
            again.discard();
        } finally {
            if (ark != null) ark.discard();
        }
    }

    static void divider(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        darktorch.relic.Divider.rest(p, false);
        Relics.putOn(p, new ItemStack(Relics.DIVIDER.get()));
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        z.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
        z.setHealth(16);
        var twin = darktorch.relic.Divider.divide(level, z, p);
        check(helper, twin != null && twin.getType() == z.getType(), "it comes apart into two of a kind");
        check(helper, z.getHealth() == 8 && twin.getHealth() == 8, "each with half: " + z.getHealth() + ", " + twin.getHealth());
        check(helper, twin.getMainHandItem().isEmpty() && !z.getMainHandItem().isEmpty(), "the second has empty hands");
        check(helper, !darktorch.relic.Divider.divisible(z) && !darktorch.relic.Divider.divisible(twin), "neither divides again");
        check(helper, darktorch.relic.Divider.resting(p), "then it rests");
        check(helper, darktorch.relic.Divider.rests() == 400, "for 20 seconds: " + darktorch.relic.Divider.rests());
        // A slime: its second is its size, and the pieces either one breaks into are marked too.
        var slime = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.SLIME, new BlockPos(1, 2, 1));
        slime.setSize(4, true);
        float whole = slime.getHealth();
        check(helper, darktorch.relic.Divider.divisible(slime), "slimes can be divided");
        var other = (net.minecraft.world.entity.monster.cubemob.AbstractCubeMob) darktorch.relic.Divider.divide(level, slime, null);
        check(helper, other != null && other.getSize() == 4 && other.getHealth() == whole / 2, "the second slime is the same size, with half: " + (other == null ? "none" : other.getSize() + ", " + other.getHealth()));
        var ate = new java.util.ArrayList<net.minecraft.world.entity.Mob>();
        var splitting = new net.neoforged.neoforge.event.entity.living.MobSplitEvent(other, ate);
        var piece = net.minecraft.world.entity.EntityTypes.SLIME.create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        ate.add(piece);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(splitting);
        check(helper, darktorch.relic.Divider.divided(piece) && !darktorch.relic.Divider.divisible(piece), "a piece of a divided slime can't be divided");
        // A villager: its second is a nitwit. The wandering trader is refused.
        var villager = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.VILLAGER, new BlockPos(3, 2, 1));
        var nitwit = (net.minecraft.world.entity.npc.villager.Villager) darktorch.relic.Divider.divide(level, villager, null);
        check(helper, nitwit != null && nitwit.getVillagerData().profession().is(net.minecraft.world.entity.npc.villager.VillagerProfession.NITWIT), "a villager's second is a nitwit");
        var trader = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.WANDERING_TRADER, new BlockPos(3, 2, 3));
        check(helper, !darktorch.relic.Divider.divisible(trader), "the wandering trader is refused");
        check(helper, new ItemStack(net.minecraft.world.item.Items.SLIME_BALL).is(darktorch.relic.Divider.NEVER), "the second never drops slimeballs");
        // A zombie's second drops what zombies always drop, and not what only a player's kill brings.
        var drops = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>();
        drops.add(new net.minecraft.world.entity.item.ItemEntity(level, twin.getX(), twin.getY(), twin.getZ(), new ItemStack(net.minecraft.world.item.Items.IRON_INGOT)));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(twin, level.damageSources().generic(), drops, true));
        check(helper, drops.stream().noneMatch(d -> d.getItem().is(net.minecraft.world.item.Items.IRON_INGOT) || d.getItem().is(net.minecraft.world.item.Items.CARROT) || d.getItem().is(net.minecraft.world.item.Items.POTATO)),
                "no rare drop from the second: " + drops.stream().map(d -> d.getItem().toString()).toList());
        // The two halves are held fast, even in the air, and then step apart, the first to its right.
        var kept = z.position();
        z.setDeltaMovement(1, 1, 1);
        var tick = new net.neoforged.neoforge.event.tick.EntityTickEvent.Pre(z);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(tick);
        check(helper, tick.isCanceled() && z.position().equals(kept), "a mob coming apart should be held still");
        check(helper, twin.position().equals(kept) && twin.yBodyRot == z.yBodyRot, "both halves should start as one mob");
        for (var e : new net.minecraft.world.entity.Entity[] {z, twin, slime, other, piece, villager, nitwit, trader}) if (e != null) e.discard();
        darktorch.relic.Divider.rest(p, false);
        Relics.takeOff(p, Relics.DIVIDER.get());
    }

    static void crownOfTithes(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        darktorch.relic.CrownOfTithes.forget(p);
        ItemStack crown = new ItemStack(Relics.CROWN_OF_TITHES.get());
        crown.set(Relics.STUDS.get(), 9);
        Relics.putOn(p, crown);
        p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.DIAMOND, 10));
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        // (A mock player can't be set as a target, so the noticing is asked directly.)
        var asked = net.neoforged.neoforge.common.CommonHooks.onLivingChangeTarget(z, p, net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent.LivingTargetType.MOB_TARGET);
        check(helper, asked.isCanceled() && darktorch.relic.CrownOfTithes.paid(z), "the first mob to notice you kneels instead");
        check(helper, Relics.places(p).stream().anyMatch(s -> s.is(Relics.CROWN_OF_TITHES.get()) && darktorch.relic.CrownOfTithes.studs(s) == 0), "the tenth tribute empties the studs");
        check(helper, !p.getInventory().contains(new ItemStack(net.minecraft.world.item.Items.DIAMOND)), "and takes a Fair stack");
        check(helper, net.neoforged.neoforge.common.CommonHooks.onLivingChangeTarget(z, p, net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent.LivingTargetType.MOB_TARGET).isCanceled(), "a mob that paid leaves you alone");
        var z2 = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 2, 2));
        check(helper, !net.neoforged.neoforge.common.CommonHooks.onLivingChangeTarget(z2, p, net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent.LivingTargetType.MOB_TARGET).isCanceled(), "only once every 2 minutes");
        z.discard();
        z2.discard();
        // With nothing worth taking, it takes two hearts.
        float max = p.getMaxHealth();
        darktorch.relic.CrownOfTithes.tenth(p);
        check(helper, p.getMaxHealth() == max - 4, "with nothing Fair, two hearts: " + max + " -> " + p.getMaxHealth());
        darktorch.relic.CrownOfTithes.forget(p);
        Relics.takeOff(p, Relics.CROWN_OF_TITHES.get());
    }

    static void canary(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        darktorch.relic.GevurahRelics.unhush(p);
        Relics.putOn(p, new ItemStack(Relics.CANARY.get()));
        boolean before = darktorch.relic.GevurahRelics.danger(p);
        helper.setBlock(new BlockPos(2, 1, 2), net.minecraft.world.level.block.Blocks.TRIPWIRE_HOOK);
        boolean trap = darktorch.relic.GevurahRelics.danger(p);
        helper.setBlock(new BlockPos(2, 1, 2), net.minecraft.world.level.block.Blocks.AIR);
        darktorch.relic.GevurahRelics.canary(p);
        check(helper, trap, "it hears a trap within 8 blocks" + (before ? " (something was already near)" : ""));
        darktorch.relic.GevurahRelics.loud(level, p.position());
        darktorch.relic.GevurahRelics.canary(p);
        check(helper, Relics.places(p).stream().anyMatch(s -> s.is(Relics.CANARY.get()) && s.getOrDefault(Relics.HUSHED.get(), false)), "a shot hushes it, and it shows");
        darktorch.relic.GevurahRelics.unhush(p);
    }

    static void alukah(GameTestHelper helper, ServerPlayer p) {
        Relics.putOn(p, new ItemStack(Relics.ALUKAH.get()));
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        check(helper, darktorch.relic.GevurahRelics.shapeFor(stone).is(net.minecraft.world.item.Items.DIAMOND_PICKAXE), "stone forms a pick");
        check(helper, darktorch.relic.GevurahRelics.shapeFor(net.minecraft.world.level.block.Blocks.OAK_LOG.defaultBlockState()).is(net.minecraft.world.item.Items.DIAMOND_AXE), "wood forms an axe");
        float max = p.getMaxHealth();
        check(helper, darktorch.relic.GevurahRelics.formed(p) && p.getMaxHealth() == max - 2 && darktorch.relic.GevurahRelics.usesLeft(p) == 64, "forming costs a heart of the maximum, for 64 uses: " + p.getMaxHealth());
        check(helper, darktorch.relic.GevurahRelics.formed(p) && p.getMaxHealth() == max - 2, "formed, it costs nothing more");
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        float was = z.getHealth();
        z.hurtServer(helper.getLevel(), p.damageSources().playerAttack(p), 1);
        check(helper, was - z.getHealth() > 4, "a bare blow strikes like a diamond sword: " + (was - z.getHealth()));
        z.discard();
        Relics.takeOff(p, Relics.ALUKAH.get());
        p.getPersistentData().remove("darktorch_alukah_debts");
        p.getPersistentData().remove("darktorch_alukah_uses");
    }

    static void hermit(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        p.getPersistentData().remove(darktorch.relic.HermitCrab.OWNS);
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        var crab = darktorch.relic.HermitCrab.mine(level, p, helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1, 1.5)), null);
        try {
            check(helper, crab != null && crab.owner().equals(p.getUUID()), "a crab of your own");
            check(helper, darktorch.relic.HermitCrab.mine(level, p, crab.position(), null) == null, "one to a player");
            p.setItemInHand(hand, new ItemStack(net.minecraft.world.item.Items.CHEST));
            crab.interact(p, hand, crab.position());
            check(helper, crab.works() == darktorch.relic.HermitCrab.Works.CHEST && p.getItemInHand(hand).isEmpty(), "it takes the chest and wears it");
            crab.hold().setItem(0, new ItemStack(net.minecraft.world.item.Items.DIAMOND, 3));
            p.setItemInHand(hand, new ItemStack(net.minecraft.world.item.Items.FURNACE));
            crab.interact(p, hand, crab.position());
            check(helper, crab.works() == darktorch.relic.HermitCrab.Works.CHEST, "full, it won't move house");
            p.setItemInHand(hand, ItemStack.EMPTY);
            check(helper, crab.open(p) && crab.isUser(p), "its owner opens it");
            p.closeContainer();
            // Struck: shut for 10 seconds, then soft.
            float was = crab.getHealth();
            boolean first = crab.hurtServer(level, level.damageSources().playerAttack(p), 4);
            crab.tick();
            float after = crab.getHealth();
            boolean second = crab.hurtServer(level, level.damageSources().playerAttack(p), 4);
            check(helper, first && crab.shut() && !second && crab.getHealth() == after && after < was, "struck, it shuts itself up: first " + first + " shut " + crab.shut() + " second " + second + " health " + was + " > " + after + " > " + crab.getHealth());
            // The furnace works out of the world.
            crab.openUp();
            crab.hold().clearContent();
            p.setItemInHand(hand, new ItemStack(net.minecraft.world.item.Items.FURNACE));
            crab.interact(p, hand, crab.position());
            check(helper, crab.works() == darktorch.relic.HermitCrab.Works.FURNACE && crab.furnace() != null, "now it wears the furnace");
            var f = crab.furnace();
            f.setItem(0, new ItemStack(net.minecraft.world.item.Items.RAW_IRON));
            f.setItem(1, new ItemStack(net.minecraft.world.item.Items.COAL));
            for (int i = 0; i < 210; i++) crab.tick();
            check(helper, f.getItem(2).is(net.minecraft.world.item.Items.IRON_INGOT), "it smelts as it goes, got " + f.getItem(2));
            check(helper, level.getBlockState(crab.blockPosition().below()).isAir() || !level.getBlockState(crab.blockPosition().below()).is(net.minecraft.world.level.block.Blocks.FURNACE), "lighting it set no furnace in the world");
            // Killed, it spills what it held.
            f.setItem(0, new ItemStack(net.minecraft.world.item.Items.RAW_GOLD));
            crab.die(level.damageSources().generic());
            var spilt = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, crab.getBoundingBox().inflate(3));
            check(helper, spilt.stream().anyMatch(e -> e.getItem().is(net.minecraft.world.item.Items.IRON_INGOT)) && spilt.stream().anyMatch(e -> e.getItem().is(net.minecraft.world.item.Items.FURNACE)), "killed, it spills what it held");
            spilt.forEach(e -> e.discard());
            check(helper, p.getPersistentData().getStringOr(darktorch.relic.HermitCrab.OWNS, "").isEmpty(), "its death frees you for another");
        } finally {
            if (crab != null) crab.discard();
            p.getPersistentData().remove(darktorch.relic.HermitCrab.OWNS);
        }
    }

    static void boat(GameTestHelper helper, ServerPlayer p) {
        ItemStack folded = new ItemStack(Relics.FOLDING_BOAT.get());
        var at = helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1, 1.5));
        var made = darktorch.abyss.mob.NetzachMobs.FOLDING_BOAT.get().create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.SPAWN_ITEM_USE);
        check(helper, made != null, "the boat is made");
        made.setInitialPos(at.x, at.y, at.z);
        p.setPos(at.add(0, 3, 0));
        check(helper, helper.getLevel().noCollision(made, made.getBoundingBox()), "there is room for it at " + made.getBoundingBox());
        var boat = darktorch.relic.FoldingBoat.shakeOut(helper.getLevel(), p, at, folded);
        check(helper, boat != null && folded.isEmpty(), "it shakes out");
        check(helper, boat.canBoatInFluid(net.minecraft.world.level.material.Fluids.LAVA.defaultFluidState()) && boat.fireImmune(), "it sails lava, and doesn't burn");
        p.setShiftKeyDown(true);
        boat.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND, boat.position());
        check(helper, boat.isRemoved() && p.getInventory().contains(new ItemStack(Relics.FOLDING_BOAT.get())), "empty, it folds back up");
        p.setShiftKeyDown(false);
    }

    static void sleepwalker(GameTestHelper helper, ServerPlayer p) {
        p.setYRot(0);
        p.setXRot(0);
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        z.setTarget(p);
        var copy = darktorch.relic.Sleepwalker.walk(p);
        check(helper, copy != null && z.getTarget() == copy, "what hunts you follows the copy");
        check(helper, darktorch.relic.Sleepwalker.hidden(p), "and you are unseen");
        check(helper, darktorch.relic.Sleepwalker.walk(p) == null, "once every 90 seconds");
        double z0 = copy.getZ();
        for (int i = 0; i < 20; i++) copy.tick();
        check(helper, copy.getZ() > z0 + 1, "it walks on the way you faced: " + (copy.getZ() - z0));
        copy.discard();
    }

    static void lethe(GameTestHelper helper, ServerPlayer p) {
        ItemStack chart = new ItemStack(Relics.STAR_CHART.get());
        chart.set(Relics.AIM.get(), new Relics.Aim(p.level().dimension().identifier(), p.blockPosition(), Long.MAX_VALUE));
        p.getInventory().add(chart);
        check(helper, !darktorch.relic.WaterOfLethe.drink(p), "with no fruit eaten, nothing permanent is undone");
        check(helper, !chart.has(Relics.AIM.get()), "but the Star Chart goes blank");
    }

    static void secondHand(GameTestHelper helper, ServerPlayer p) {
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        darktorch.relic.SecondHand.remember(p, z.getBoundingBox().getCenter(), 5);
        float hp = z.getHealth();
        check(helper, darktorch.relic.SecondHand.fallNow(helper.getLevel()) >= 1 && z.getHealth() < hp, "the echo lands on whoever stands there: " + hp + " -> " + z.getHealth());
    }

    static void beak(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.BEAK.get());
        var level = helper.getLevel();
        var cloud = new net.minecraft.world.entity.AreaEffectCloud(level, p.getX(), p.getY(), p.getZ());
        cloud.setRadius(3);
        cloud.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 200, 1));
        level.addFreshEntity(cloud);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 200, 1), cloud);
        check(helper, !p.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS), "the cloud's effect doesn't take hold");
        ticks(p, 10);
        ItemStack beak = Relics.worn(p).stream().filter(s -> s.is(Relics.BEAK.get())).findFirst().orElseThrow();
        check(helper, darktorch.relic.Beak.breath(beak).hasEffects(), "it keeps a breath");
        cloud.discard();
        p.setYRot(0);
        p.setXRot(0);
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, BlockPos.containing(helper.relativeVec(p.position()).add(0, 0, 2)));
        ItemStack out = beak.copy();
        check(helper, Relics.BEAK.get().power(p, out) && z.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS) && !darktorch.relic.Beak.breath(out).hasEffects(), "and breathes it out");
    }

    static void clerk(GameTestHelper helper, ServerPlayer p) {
        ItemStack crown = new ItemStack(Relics.CLERKS_CROWN.get());
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        z.setHealth(10);
        Relics.CLERKS_CROWN.get().hold(p, crown);
        Relics.CLERKS_CROWN.get().hold(p, crown);
        Relics.CLERKS_CROWN.get().hold(p, crown);
        check(helper, darktorch.relic.ClerksCrown.decree(crown) == darktorch.relic.ClerksCrown.Decree.HEAL, "held three times, the fourth decree");
        check(helper, Relics.CLERKS_CROWN.get().power(p, crown), "given");
        z.heal(4);
        check(helper, z.getHealth() == 10 && darktorch.relic.ClerksCrown.bound(p, darktorch.relic.ClerksCrown.Decree.HEAL), "none shall be healed, the king too");
        check(helper, !Relics.CLERKS_CROWN.get().power(p, crown), "once every 3 minutes");
        darktorch.relic.ClerksCrown.forgetAll();
    }

    static void sidearm(GameTestHelper helper, ServerPlayer p) {
        p.setYRot(0);
        p.setXRot(0);
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, BlockPos.containing(helper.relativeVec(p.position()).add(0, 0, 2)));
        ItemStack gun = new ItemStack(Relics.SIDEARM.get());
        float hp = z.getHealth();
        var shot = darktorch.relic.HodArms.fire(p, gun, false);
        check(helper, shot == z && hp - z.getHealth() > 5, "3 hearts where you point: " + (hp - z.getHealth()) + ", hit " + shot);
        check(helper, darktorch.relic.HodArms.fire(p, gun, false) == null && darktorch.relic.HodArms.rounds(gun) == 5, "two shots a second at most");
        gun.set(Relics.ROUNDS.get(), 0);
        check(helper, darktorch.relic.HodArms.reload(p, gun) && darktorch.relic.HodArms.reloading(p), "it reloads");
    }

    static void sandals(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.WINGED_SANDALS.get());
        p.setOnGround(false);
        int n = 0;
        while (darktorch.relic.HodArms.airStep(p)) n++;
        check(helper, n == 8 && p.getDeltaMovement().y > 0.5, "eight steps of air, not " + n);
        p.setOnGround(true);
        ticks(p, 1);
        check(helper, darktorch.relic.HodArms.steps(p) == 8, "and all eight back on the ground");
    }

    static void poisoner(GameTestHelper helper, ServerPlayer p) {
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        z.setHealth(10);
        check(helper, darktorch.relic.HodArms.poison(p), "it starts");
        z.heal(4);
        check(helper, z.getHealth() == 6, "healing hurts: " + z.getHealth());
        check(helper, !darktorch.relic.HodArms.poison(p), "once every 2 minutes");
        darktorch.relic.HodArms.forgetAll();
    }

    static void bareFeet(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.BARE_FEET.get());
        check(helper, darktorch.relic.MalkuthRelics.natural(net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState()) && !darktorch.relic.MalkuthRelics.natural(net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState()), "dirt is earth, planks aren't");
        p.setOnGround(false);
        check(helper, incoming(p, p.damageSources().magic(), 4) == 6, "off the ground, half again");
    }

    static void figLeaf(GameTestHelper helper, ServerPlayer p) {
        double bare = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Relics.FIG_LEAF.get()));
        ticks(p, 10);
        check(helper, p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR) == bare + 20, "alone, it is netherite: " + p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR));
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(net.minecraft.world.item.Items.LEATHER_HELMET));
        ticks(p, 10);
        check(helper, p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR) <= bare + 1, "with anything else, it is a leaf: " + p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR));
    }

    static void backblast(GameTestHelper helper, ServerPlayer p) {
        p.setYRot(0);
        p.setXRot(0);
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, BlockPos.containing(helper.relativeVec(p.position()).add(0, 0, 3)));
        float hp = z.getHealth();
        check(helper, darktorch.relic.MalkuthRelics.blast(p) >= 1 && z.getHealth() < hp, "it blasts what is in front");
        check(helper, p.getDeltaMovement().z < -2, "and you go the other way: " + p.getDeltaMovement());
        check(helper, darktorch.relic.MalkuthRelics.blast(p) < 0, "once every 25 seconds");
    }

    static void fourRivers(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.FOUR_RIVERS.get());
        ItemStack cords = Relics.worn(p).stream().filter(s -> s.is(Relics.FOUR_RIVERS.get())).findFirst().orElseThrow();
        check(helper, darktorch.relic.MalkuthRelics.in(p) == darktorch.relic.MalkuthRelics.River.EARTH, "it starts at earth");
        ticks(p, 10);
        check(helper, p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH) == 0, "on earth you can't jump");
        check(helper, darktorch.relic.MalkuthRelics.turn(p, cords), "it turns");
        check(helper, !darktorch.relic.MalkuthRelics.turn(p, cords), "not again inside 8 seconds");
    }

    static void moonMask(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.MOON_MASK.get());
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        var face = darktorch.relic.YesodNight.face(p);
        float blow = incoming(z, p.damageSources().playerAttack(p), 4);
        float[] want = {6, 5, 4, 3, 2};
        check(helper, blow == want[face.ordinal()], "at " + face + " a blow of 4 should be " + want[face.ordinal()] + ", was " + blow);
        ticks(p, 20);
        check(helper, darktorch.relic.YesodNight.maskLocked(p), "once on, it locks for a turn");
        p.getInventory().add(Relics.takeOff(p, Relics.MOON_MASK.get()));
        check(helper, !Relics.isWorn(p, Relics.MOON_MASK.get()), "taken off");
        ticks(p, 20);
        check(helper, Relics.isWorn(p, Relics.MOON_MASK.get()), "it goes back on inside its turn");
    }

    static void araphel(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.ARAPHEL.get());
        ticks(p, 1);
        check(helper, p.getAbilities().mayfly, "it flies");
        // A rider and its mount are one thing: now and then the spider or the zombie that comes is a jockey.
        java.util.function.IntSupplier near = () -> helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(6), m -> !m.isPassenger()).size();
        int before = near.getAsInt();
        check(helper, darktorch.relic.YesodNight.breed(p), "the dark breeds");
        int after = near.getAsInt();
        check(helper, after == before + 1, "something is suddenly beside you: " + before + " -> " + after);
        helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(6)).forEach(m -> m.discard());
    }

    static void badDream(GameTestHelper helper, ServerPlayer p) {
        // A block apart, in the middle: a neighbouring test's zombie can never be nearer than its own kind here.
        var a = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        var b = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(3, 2, 2));
        check(helper, darktorch.relic.YesodNight.dream(p, a) == b && a.getTarget() == b && darktorch.relic.YesodNight.dreaming(a), "it dreams its own kind are you");
        darktorch.relic.YesodNight.dream(p, b);
        check(helper, !darktorch.relic.YesodNight.dreaming(a) && darktorch.relic.YesodNight.dreaming(b), "one at a time");
    }

    static void moonBoots(GameTestHelper helper, ServerPlayer p) {
        double gravity = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY);
        wear(helper, p, Relics.MOON_BOOTS.get());
        ticks(p, 1);
        check(helper, p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY) < gravity * 0.5, "you weigh what you would on the Moon");
        check(helper, p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FALL_DAMAGE_MULTIPLIER) == 0, "and land softly");
    }

    static void coat(GameTestHelper helper, ServerPlayer p) {
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Relics.COAT_OF_MANY_COLOURS.get()));
        check(helper, incoming(p, p.damageSources().inFire(), 10) == 10, "the first fire is whole");
        check(helper, Math.abs(incoming(p, p.damageSources().inFire(), 10) - 6.5f) < 0.01, "the second takes 35% less");
        check(helper, incoming(p, p.damageSources().magic(), 10) == 10 && darktorch.relic.YesodRelics.colour(p).equals("POISON"), "a new kind changes the colour");
        check(helper, "poison".equals(p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).get(Relics.COAT_COLOUR.get())), "and the coat itself carries it, to be seen");
    }

    static void swarm(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.SILVER_SWARM.get());
        p.setHealth(6);
        p.getFoodData().setFoodLevel(20);
        darktorch.relic.YesodRelics.wake(p);
        ticks(p, 20);
        check(helper, p.getHealth() == 8 && p.getFoodData().getFoodLevel() == 17, "a heart for three hunger: health " + p.getHealth() + ", food " + p.getFoodData().getFoodLevel());
        p.setHealth(9.5f);
        ticks(p, 20);
        check(helper, p.getHealth() == 10, "and no further than half, " + p.getHealth());
    }

    static void pectoral(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.PECTORAL_OF_RIGHTEOUSNESS.get());
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        check(helper, incoming(p, p.damageSources().mobAttack(z), 4) == 2, "the unharmed do half");
        incoming(z, p.damageSources().playerAttack(p), 1);
        check(helper, incoming(p, p.damageSources().mobAttack(z), 4) == 4, "struck once, that's over");
    }

    static void silver(GameTestHelper helper, ServerPlayer p) {
        var a = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        var b = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(3, 2, 2));
        check(helper, darktorch.relic.YesodRelics.buy(a, p) == b && a.getTarget() == b, "it should turn on its own kind");
        check(helper, darktorch.relic.YesodRelics.bought(a), "for 20 seconds");
    }

    static void helmet(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.HELMET_OF_SALVATION.get());
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 200));
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NAUSEA, 200));
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED, 200));
        check(helper, !p.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS) && !p.hasEffect(net.minecraft.world.effect.MobEffects.NAUSEA), "nothing should get into the head");
        check(helper, p.hasEffect(net.minecraft.world.effect.MobEffects.SPEED), "other effects still take");
    }

    static void sling(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        int before = level.getEntitiesOfClass(net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl.class, p.getBoundingBox().inflate(8)).size();
        check(helper, darktorch.relic.HodRelics.sling(p), "it should throw");
        check(helper, !darktorch.relic.HodRelics.sling(p), "and not again within 3 seconds");
        int after = level.getEntitiesOfClass(net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl.class, p.getBoundingBox().inflate(8)).size();
        check(helper, after == before + 1, "one pearl flies, " + before + " then " + after);
    }

    static void ironRoad(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        BlockPos ground = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlock(ground, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(ground.above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        check(helper, darktorch.relic.HodRelics.lay(level, p, ground.above()), "it should lay a rail");
        check(helper, level.getBlockState(ground.above()).is(net.minecraft.tags.BlockTags.RAILS), "a rail a cart can ride");
        level.destroyBlock(ground.above(), true);
        check(helper, level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(ground).inflate(2)).isEmpty(), "broken, it leaves nothing");
    }

    static void cylinder(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(3, 2, 3));
        // Other tests' gas can reach it first; a fresh hit mustn't be lost to its invulnerable ticks.
        z.damageCooldownTime = 0;
        z.setInvulnerableTime(0);
        float was = z.getHealth();
        darktorch.relic.HodRelics.breathe(level, darktorch.relic.HodRelics.cloudAt(level, p));
        check(helper, Math.abs(was - z.getHealth() - 6) < 0.01, "a mob loses 3 hearts a second, lost " + (was - z.getHealth()));
    }

    static void glory(GameTestHelper helper, ServerPlayer p) {
        check(helper, !darktorch.relic.HodRelics.glory(p), "unlit at first");
        darktorch.relic.HodRelics.light(p);
        check(helper, darktorch.relic.HodRelics.glory(p) && p.isIgnoringBlockTriggers(), "lit, no trap knows you're there");
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(z, new net.neoforged.neoforge.common.damagesource.DamageContainer(p.damageSources().playerAttack(p), 1)));
        check(helper, !darktorch.relic.HodRelics.glory(p), "striking puts the finger out");
    }

    static void redTape(GameTestHelper helper, ServerPlayer p) {
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        check(helper, darktorch.relic.HodRelics.tie(z) && darktorch.relic.HodRelics.tied(z), "it should be tied up");
        check(helper, !darktorch.relic.HodRelics.tie(z), "and not tied again so soon");
        var hit = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(p, new net.neoforged.neoforge.common.damagesource.DamageContainer(p.damageSources().mobAttack(z), 3));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(hit);
        check(helper, hit.isCanceled(), "tied up, it strikes nothing");
    }

    static void bell(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        darktorch.relic.HodRelics.toll(level, darktorch.relic.HodRelics.bellAt(level, p), darktorch.relic.HodRelics.TOLLS);
        check(helper, z.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS), "the ninth toll stuns what's near");
        check(helper, p.getInventory().contains(new ItemStack(Relics.PASSING_BELL.get())), "and the bell comes back to hand");
    }

    static void lacquer(GameTestHelper helper, ServerPlayer p) {
        ItemStack pick = new ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE);
        pick.setDamageValue(100);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, pick);
        p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new ItemStack(Relics.GOLD_LACQUER.get()));
        Relics.GOLD_LACQUER.get().use(p.level(), p, net.minecraft.world.InteractionHand.OFF_HAND);
        ItemStack mended = p.getMainHandItem();
        check(helper, mended.getDamageValue() == 0, "it should be mended whole, damage " + mended.getDamageValue());
        check(helper, Boolean.TRUE.equals(mended.get(Relics.LACQUERED.get())), "and show its gold seams");
    }

    static void ladder(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        BlockPos from = helper.absolutePos(new BlockPos(1, 1, 1)), roof = from.above(4);
        level.setBlock(from, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(roof, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        for (int k = 1; k < 4; k++) level.setBlock(from.above(k), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        int made = darktorch.relic.JacobsLadder.raise(level, p, from, net.minecraft.core.Direction.UP);
        check(helper, made == 3, "it should stop under the first block, made " + made);
        BlockPos rung = from.above(2);
        check(helper, level.getBlockState(rung).is(net.minecraft.tags.BlockTags.CLIMBABLE), "and be climbable");
        level.getBlockState(rung).tick(level, rung, level.getRandom());
        check(helper, level.getBlockState(rung).getValue(darktorch.relic.JacobsLadder.Rung.FADING), "it flickers before it goes");
        level.getBlockState(rung).tick(level, rung, level.getRandom());
        check(helper, level.getBlockState(rung).isAir(), "then it's gone");
    }

    static void candle(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
        level.setBlock(at, Relics.VOTIVE_CANDLE_BLOCK.get().defaultBlockState(), 3);
        check(helper, level.getBlockState(at).getLightEmission() >= 12, "it should give light");
        var z = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(3, 2, 1));
        level.getBlockState(at).tick(level, at, level.getRandom());
        check(helper, z.isOnFire(), "the undead near it should burn");
        BlockPos[] lit = {at, at.east(), at.south()};
        for (BlockPos b : lit) {
            level.setBlock(b, Relics.VOTIVE_CANDLE_BLOCK.get().defaultBlockState(), 3);
            darktorch.relic.VotiveCandle.lit(level, p.getUUID(), b);
        }
        check(helper, level.getBlockState(lit[0]).isAir() && level.getBlockState(lit[2]).is(Relics.VOTIVE_CANDLE_BLOCK.get()), "a third candle should put out the oldest");
        // Three minutes of seconds burn it down.
        BlockPos last = lit[2];
        for (int s = 0; s < 180 && !level.getBlockState(last).isAir(); s++) level.getBlockState(last).tick(level, last, level.getRandom());
        check(helper, level.getBlockState(last).isAir(), "and it's gone after three minutes");
    }

    static void quiver(GameTestHelper helper, ServerPlayer p) {
        ItemStack arrow = new ItemStack(net.minecraft.world.item.Items.ARROW), tipped = new ItemStack(net.minecraft.world.item.Items.SPECTRAL_ARROW);
        check(helper, !darktorch.relic.FullQuiver.free(p, arrow), "without it arrows are spent");
        wear(helper, p, Relics.FULL_QUIVER.get());
        check(helper, darktorch.relic.FullQuiver.free(p, arrow), "with it a plain arrow is free");
        check(helper, !darktorch.relic.FullQuiver.free(p, tipped), "and a special one is still spent");
    }

    static void albatross(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.ALBATROSS.get());
        p.setAirSupply(-10);
        ticks(p, 1);
        check(helper, p.getAirSupply() == p.getMaxAirSupply(), "air should be full, is " + p.getAirSupply());
    }

    static void greaves(GameTestHelper helper, ServerPlayer p) {
        double speed = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Relics.GOLIATHS_GREAVES.get()));
        ticks(p, 20);
        // The leggings' own netherite stats come from the item, applied when a real player ticks; ours come from the relic.
        double kb = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE);
        check(helper, Math.abs(kb - 0.4) < 1e-6 || Math.abs(kb - 0.5) < 1e-6, "four tenths from the relic (half with netherite's own), is " + kb);
        double[] armour = {0};
        new ItemStack(Relics.GOLIATHS_GREAVES.get()).forEachModifier(net.minecraft.world.entity.EquipmentSlot.LEGS, (a, m) -> {
            if (a.is(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR)) armour[0] += m.amount();
        });
        check(helper, armour[0] == 6, "netherite's armour, 6, got " + armour[0]);
        check(helper, Math.abs(p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) - speed * 0.95) < 1e-6, "5% slower");
    }

    /** Jupiter's ring gives a heart and Mars's a point of damage; the Week gives both, and a ring with the Week counts once. */
    static void rings(GameTestHelper helper, ServerPlayer p) {
        double damage = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        wear(helper, p, Relics.RING_OF_JUPITER.get());
        ticks(p, 20);
        check(helper, p.getMaxHealth() == 22, "Jupiter's ring should give 11 hearts, max health " + p.getMaxHealth());
        wear(helper, p, Relics.THE_WEEK.get());
        ticks(p, 20);
        check(helper, p.getMaxHealth() == 22, "Jupiter's ring and the Week together should still give one heart, max health " + p.getMaxHealth());
        check(helper, p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) == damage + 1, "the Week should carry Mars's point of damage");
        check(helper, p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE) > 0, "and Saturn's footing");
        float fire = 10;
        var burn = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(p, new net.neoforged.neoforge.common.damagesource.DamageContainer(p.level().damageSources().inFire(), fire));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(burn);
        check(helper, burn.getAmount() < fire, "and the Sun's ring should take some of the fire, " + burn.getAmount());
    }

    /** The Balm of Gilead heals 5 hearts over 10 seconds, and is used up. */
    static void balm(GameTestHelper helper, ServerPlayer p) {
        p.setHealth(4);
        ItemStack left = use(p, new ItemStack(Relics.BALM_OF_GILEAD.get(), 2));
        check(helper, left.getCount() == 1, "using the Balm should use one up, left " + left.getCount());
        ticks(p, 100);
        check(helper, p.getHealth() == 9, "halfway it should have healed 5 points, health " + p.getHealth());
        ticks(p, 140);
        check(helper, p.getHealth() == 14, "and 10 in all, health " + p.getHealth());
    }

    /** The Talion: a zombie that hits you takes a heart back. */
    static void talion(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.TALION.get());
        var zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new net.minecraft.core.BlockPos(1, 1, 1));
        float before = zombie.getHealth();
        zombie.doHurtTarget(p.level(), p);
        check(helper, zombie.getHealth() <= before - 1.5f, "the zombie should take a heart back (less its armour), health " + zombie.getHealth() + " of " + before);
    }

    /** The Quality of Mercy: outside Chesed, a killing blow leaves half a heart, once. */
    static void mercy(GameTestHelper helper, ServerPlayer p) {
        p.getPersistentData().remove("darktorch_mercy_until");
        wear(helper, p, Relics.QUALITY_OF_MERCY.get());
        p.hurtServer(p.level(), p.level().damageSources().generic(), 100);
        check(helper, p.isAlive() && p.getHealth() == 1, "the first killing blow should leave half a heart, health " + p.getHealth());
        check(helper, p.getPersistentData().getLongOr("darktorch_mercy_until", 0L) > p.level().getGameTime(), "and the mercy should be spent for ten minutes");
    }

    /** The Thunder Band: a bolt doesn't shock you, and a blow spends a charge as lightning on the next enemy. */
    static void band(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.THUNDER_BAND.get());
        darktorch.abyss.ChesedStorms.jolt(p.level(), p, 1);
        check(helper, !p.hasEffect(darktorch.abyss.ChesedStorms.SHOCKED), "the band should take the Shock");
        check(helper, darktorch.relic.ThunderBand.charges(p) == 3, "it should come with 3 charges");
        Zombie a = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 2)), b = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
        float was = b.getHealth();
        a.hurtServer(p.level(), p.damageSources().playerAttack(p), 2);
        check(helper, darktorch.relic.ThunderBand.charges(p) == 2, "a blow should spend one, left " + darktorch.relic.ThunderBand.charges(p));
        check(helper, b.getHealth() < was, "and the lightning should jump to the next zombie");
    }

    /** The Alicorn clears your own harm when used. */
    static void alicorn(GameTestHelper helper, ServerPlayer p) {
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.POISON, 200));
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.SPEED, 200));
        use(p, new ItemStack(Relics.ALICORN.get()));
        check(helper, !p.hasEffect(MobEffects.POISON) && p.hasEffect(MobEffects.SPEED), "the Alicorn should clear poison and leave speed");
    }

    /** Nehushtan: looking at it clears Shocked and poison, it draws bolts from 16 blocks, and an empty hand takes it up. */
    static void nehushtan(GameTestHelper helper, ServerPlayer p) {
        BlockPos rel = new BlockPos(1, 1, 3), at = helper.absolutePos(rel);
        helper.setBlock(rel, Relics.NEHUSHTAN_BLOCK.get().defaultBlockState());
        check(helper, darktorch.relic.NehushtanBlock.nearest(p.level(), at.offset(10, 0, 0)).equals(at), "it should draw a bolt from 10 blocks");
        check(helper, darktorch.relic.NehushtanBlock.nearest(p.level(), at.offset(20, 0, 0)) == null, "but not from 20");
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(darktorch.abyss.ChesedStorms.SHOCKED, 200));
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.POISON, 200));
        p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, net.minecraft.world.phys.Vec3.atCenterOf(at).add(0, 0.3, 0));
        darktorch.relic.NehushtanBlock.Pole.watch(p.level(), at);
        check(helper, !p.hasEffect(darktorch.abyss.ChesedStorms.SHOCKED) && !p.hasEffect(MobEffects.POISON), "looking at it should clear Shocked and poison");
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.POISON, 200));
        p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, p.getEyePosition().add(0, 0, -5));
        darktorch.relic.NehushtanBlock.Pole.watch(p.level(), at);
        check(helper, p.hasEffect(MobEffects.POISON), "but not looking away from it");
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        p.gameMode.useItemOn(p, p.level(), ItemStack.EMPTY, net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at), net.minecraft.core.Direction.SOUTH, at, false));
        check(helper, p.getMainHandItem().is(Relics.NEHUSHTAN.get()) && helper.getLevel().getBlockState(at).isAir(), "an empty hand should take it up");
        check(helper, darktorch.relic.NehushtanBlock.nearest(p.level(), at) == null, "and then it draws nothing");
    }

    /** Doubling relics copy an ore's gifts, never a block that drops itself, a Silk Touch ore, or a container; and Clarent's bosses are named, not weighed. */
    static void naturalDrops(GameTestHelper helper, ServerPlayer p) {
        var diamond = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND);
        check(helper, darktorch.relic.NaturalDrops.extra(net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState(), false, java.util.List.of(diamond)).size() == 1, "a diamond ore's diamond should double");
        check(helper, darktorch.relic.NaturalDrops.extra(net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState(), false,
                java.util.List.of(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_ORE))).isEmpty(), "a Silk Touch ore should not double");
        check(helper, darktorch.relic.NaturalDrops.extra(net.minecraft.world.level.block.Blocks.DIAMOND_BLOCK.defaultBlockState(), false,
                java.util.List.of(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_BLOCK))).isEmpty(), "a diamond block should not double");
        check(helper, darktorch.relic.NaturalDrops.extra(net.minecraft.world.level.block.Blocks.SHULKER_BOX.defaultBlockState(), true, java.util.List.of(diamond)).isEmpty(), "a shulker box should not double");
        var golem = net.minecraft.world.entity.EntityTypes.IRON_GOLEM.create(p.level(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        check(helper, !darktorch.relic.ClarentItem.great(golem), "an iron golem is not a boss");
        check(helper, darktorch.relic.ClarentItem.huge(golem), "but it is too big for the Soot Jar");
        var wither = net.minecraft.world.entity.EntityTypes.WITHER.create(p.level(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        check(helper, darktorch.relic.ClarentItem.great(wither), "the Wither is a boss");
        golem.discard();
        wither.discard();
        helper.succeed();
    }

    /** The Ring of Polycrates binds to its finder, and away from them it comes back with their next kill; the old copy vanishes. */
    static void polycrates(GameTestHelper helper, ServerPlayer p) {
        ItemStack ring = new ItemStack(Relics.RING_OF_POLYCRATES.get());
        darktorch.relic.PolycratesRing.bind(p, ring);
        check(helper, ring.has(Relics.BOND.get()), "the first to hold it should be bound");
        check(helper, darktorch.relic.PolycratesRing.away(p), "with it nowhere on them, it should be away");
        Zombie z = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 2));
        z.hurtServer(p.level(), p.damageSources().playerAttack(p), 1000);
        var back = p.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, z.getBoundingBox().inflate(3), e -> e.getItem().is(Relics.RING_OF_POLYCRATES.get()));
        check(helper, back.size() == 1, "their kill should drop it, found " + back.size());
        check(helper, darktorch.relic.PolycratesRing.stale(p.level(), ring), "and the copy left behind should now be stale");
        check(helper, !darktorch.relic.PolycratesRing.stale(p.level(), back.get(0).getItem()), "but not the one that came back");
        back.forEach(e -> e.discard());
    }

    /** The Keraunos: a raised storm strikes the nearest enemy, its rain heals mobs, and a carried rod keeps its bolts off you. */
    static void keraunos(GameTestHelper helper, ServerPlayer p) {
        use(p, new ItemStack(Relics.KERAUNOS.get()));
        check(helper, darktorch.relic.KeraunosItem.raging(p), "using it should raise the storm");
        // Two blocks off, on ground that ticks: a plot's edge can fall in a chunk that never wakes, and nothing finds a creature there.
        BlockPos spot = new BlockPos(1, 1, 3);
        for (BlockPos c : new BlockPos[] {new BlockPos(1, 1, 3), new BlockPos(1, 1, -1), new BlockPos(3, 1, 1), new BlockPos(-1, 1, 1)})
            if (helper.getLevel().isPositionEntityTicking(helper.absolutePos(c))) {
                spot = c;
                break;
            }
        Zombie z = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, spot);
        z.setHealth(10);
        darktorch.relic.KeraunosItem.rainOn(p);
        // Said in full, because this has failed now and then on CI and never here: which half failed, and what could have stopped it.
        String why = " (health " + z.getHealth() + " of " + z.getMaxHealth() + ", strength " + z.hasEffect(MobEffects.STRENGTH)
                + ", " + p.distanceTo(z) + " blocks off, healing held by the Clerk's Crown " + darktorch.relic.ClerksCrown.bound(z, darktorch.relic.ClerksCrown.Decree.HEAL)
                + ", the Poisoner " + darktorch.relic.HodArms.poisoned(z) + ", the Red Death " + darktorch.relic.RedDeath.marked(z)
                + (helper.getLevel().isPositionEntityTicking(z.blockPosition()) ? "" : ", on ground that doesn't tick") + ")";
        check(helper, z.hasEffect(MobEffects.STRENGTH), "its rain should charge the zombie" + why);
        check(helper, z.getHealth() > 10, "its rain should heal the zombie" + why);
        float was = z.getHealth();
        darktorch.relic.KeraunosItem.strikeNearest(p);
        check(helper, z.getHealth() < was, "a volley should strike the zombie");
        check(helper, !darktorch.relic.KeraunosItem.safe(p), "bare-handed it isn't safe to hold");
        p.getInventory().add(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("lightning_rod"))));
        check(helper, darktorch.relic.KeraunosItem.safe(p), "a carried lightning rod should make it safe");
    }

    /** The Spear: an island in open air, lasting the first time in a day and brief after. */
    static void spear(GameTestHelper helper, ServerPlayer p) {
        p.getPersistentData().remove("darktorch_spear_day");
        BlockPos top = helper.absolutePos(new BlockPos(1, 60, 1)), next = top.offset(0, 30, 0);
        check(helper, darktorch.relic.SpearItem.raise(p.level(), p, top), "it should raise an island in open air");
        check(helper, p.level().getBlockState(top).is(Relics.SALT_STONE.get()), "the first of the day should be lasting salt-stone");
        check(helper, !darktorch.relic.SpearItem.raise(p.level(), p, top.offset(5, 0, 0)), "but not within 8 blocks of other ground");
        check(helper, darktorch.relic.SpearItem.raise(p.level(), p, next), "a second, far enough away, should rise");
        check(helper, p.level().getBlockState(next).is(Relics.BRIEF_SALT_STONE.get()), "and be the brief kind");
        for (BlockPos q : BlockPos.betweenClosed(top.offset(-4, -3, -4), next.offset(4, 1, 4))) if (!p.level().getBlockState(q).isAir()) p.level().removeBlock(q, false);
    }

    /** The Kept Heart: takes a heart, and pays for a killing blow from what it holds. */
    static void keptHeart(GameTestHelper helper, ServerPlayer p) {
        BlockPos rel = new BlockPos(1, 1, 3), at = helper.absolutePos(rel);
        helper.setBlock(rel, Relics.KEPT_HEART_BLOCK.get().defaultBlockState());
        var cage = (darktorch.relic.KeptHeartBlock.Cage) p.level().getBlockEntity(at);
        cage.bind(p);
        check(helper, p.getMaxHealth() == 18, "it should take a heart, max " + p.getMaxHealth());
        cage.fill(40);
        check(helper, p.level().getBlockState(at).getValue(darktorch.relic.KeptHeartBlock.FULL) == 4, "full, it should look full");
        p.setHealth(18);
        p.hurtServer(p.level(), p.level().damageSources().generic(), 30);
        check(helper, p.isAlive() && p.getHealth() == 2, "it should pay for the blow and leave one heart, health " + p.getHealth());
        check(helper, cage.held() == 10, "and lose what the blow was worth, held " + cage.held());
        cage.broken(p.level(), p);
        check(helper, p.getMaxHealth() == 20 && !darktorch.relic.KeptHeartBlock.keeps(p), "broken by its owner, the heart should come back, max " + p.getMaxHealth());
    }

    /** Clarent: a kill by its blade is a soul, and at 100 it stirs. */
    static void clarent(GameTestHelper helper, ServerPlayer p) {
        ItemStack sword = new ItemStack(Relics.CLARENT.get());
        darktorch.relic.ClarentItem.feed(p, sword, 99);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, sword);
        Zombie z = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 2));
        z.hurtServer(p.level(), p.damageSources().playerAttack(p), 1000);
        check(helper, darktorch.relic.ClarentItem.souls(p.getMainHandItem()) == 100, "the kill should feed it, souls " + darktorch.relic.ClarentItem.souls(p.getMainHandItem()));
    }

    /** The Gauntlet: a duel holds both, ends when one dies, and puts back what was broken. */
    static void gauntlet(GameTestHelper helper, ServerPlayer p) {
        Zombie z = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 3));
        var duel = darktorch.relic.GauntletItem.challenge(p, z);
        check(helper, darktorch.relic.GauntletItem.of(p) == duel && darktorch.relic.GauntletItem.of(z) == duel, "both should be sealed in");
        BlockPos rel = new BlockPos(2, 1, 2), at = helper.absolutePos(rel);
        helper.setBlock(rel, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        duel.remember(at, p.level().getBlockState(at));
        helper.setBlock(rel, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        z.hurtServer(p.level(), p.damageSources().playerAttack(p), 1000);
        darktorch.relic.GauntletItem.step();
        check(helper, !duel.on(), "it should end when one of them dies");
        check(helper, helper.getLevel().getBlockState(at).is(net.minecraft.world.level.block.Blocks.STONE), "and put back the broken block");
        helper.setBlock(rel, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
    }

    /** The Soot Jar: a Shell takes its soot from the jar, takes a blow from the front, and gives back what's left. */
    static void sootJar(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.SOOT_JAR.get());
        var shell = darktorch.relic.SootJarItem.Shape.SHELL;
        check(helper, darktorch.relic.SootJarItem.toggle(p, shell), "it should make a Shell");
        check(helper, darktorch.relic.SootJarItem.held(p, shell) == 40, "holding 40 soot");
        int bits = 0;
        for (ItemStack s : Relics.worn(p)) if (s.is(Relics.SOOT_JAR.get())) bits = s.getOrDefault(Relics.SOOT_SHAPES.get(), 0);
        check(helper, bits == 2, "the worn jar should show the Shell is up, bits " + bits);
        Zombie z = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 3));
        p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, z.getEyePosition());
        float before = p.getHealth();
        p.hurtServer(p.level(), p.damageSources().mobAttack(z), 4);
        check(helper, p.getHealth() == before, "the Shell should take a blow from the front, health " + p.getHealth());
        check(helper, darktorch.relic.SootJarItem.held(p, shell) == 32, "and lose that much soot, held " + darktorch.relic.SootJarItem.held(p, shell));
        darktorch.relic.SootJarItem.toggle(p, shell);
        int left = 0;
        for (ItemStack s : Relics.worn(p)) if (s.is(Relics.SOOT_JAR.get())) left = darktorch.relic.SootJarItem.soot(s);
        check(helper, left == 92, "unmade, it should give back what's left, jar " + left);
    }

    /** Pareidolia: it counts kills toward killing, names that desire, and its boon strengthens blows. */
    static void pareidolia(GameTestHelper helper, ServerPlayer p) {
        darktorch.relic.PareidoliaItem.take(p);
        for (int i = 0; i < 3; i++) {
            Zombie z = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 2));
            z.hurtServer(p.level(), p.damageSources().playerAttack(p), 1000);
        }
        check(helper, darktorch.relic.PareidoliaItem.counted(p, darktorch.relic.PareidoliaItem.Desire.KILLING) == 3, "it should count three kills");
        check(helper, darktorch.relic.PareidoliaItem.read(p) == darktorch.relic.PareidoliaItem.Desire.KILLING, "and name killing as the desire");
        darktorch.relic.PareidoliaItem.grow(p, darktorch.relic.PareidoliaItem.GROW);
        Zombie z = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 2));
        z.setInvulnerableTime(0);
        float was = z.getHealth();
        z.hurtServer(p.level(), p.damageSources().playerAttack(p), 5);
        check(helper, was - z.getHealth() > 6, "at full boon a blow should be 40% harder, took " + (was - z.getHealth()));
        p.getPersistentData().remove("darktorch_pareidolia");
    }

    /** Pareidolia's hoarding boon: stacks hold half as much again at full boon, a row of pack opens at half, and what is in the row goes back to the pack when the boon goes. */
    static void hoards(GameTestHelper helper, ServerPlayer p) {
        var inv = p.getInventory();
        inv.clearContent();
        inv.add(new ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 96));
        check(helper, inv.getItem(0).getCount() == 64, "without the boon a stack should stop at 64, had " + inv.getItem(0).getCount());
        int extra = 0;
        for (var slot : p.inventoryMenu.slots) if (slot instanceof darktorch.relic.Hoard.Place) extra++;
        check(helper, extra == darktorch.relic.Hoard.ROW, "the inventory should carry the row's nine places, had " + extra);
        check(helper, p.inventoryMenu.slots.stream().noneMatch(s -> s instanceof darktorch.relic.Hoard.Place && s.isActive()), "the row should be shut without the boon");
        inv.clearContent();
        darktorch.relic.PareidoliaItem.take(p);
        darktorch.relic.PareidoliaItem.testDesire(p, darktorch.relic.PareidoliaItem.Desire.HOARDING);
        darktorch.relic.PareidoliaItem.grow(p, darktorch.relic.PareidoliaItem.GROW / 4);
        darktorch.relic.PareidoliaItem.applyNow(p);
        check(helper, !darktorch.relic.Hoard.rowOpen(p), "a quarter grown, the row should still be shut");
        inv.add(new ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 99));
        int quarter = (int) Math.floor(64 * (1 + darktorch.relic.Hoard.MORE * 0.25));
        check(helper, inv.getItem(0).getCount() == quarter, "a quarter grown, a stack should hold " + quarter + ", had " + inv.getItem(0).getCount());
        inv.clearContent();
        darktorch.relic.PareidoliaItem.grow(p, darktorch.relic.PareidoliaItem.GROW);
        darktorch.relic.PareidoliaItem.applyNow(p);
        inv.add(new ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 96));
        check(helper, inv.getItem(0).getCount() == 96, "at full boon a stack of 64 should hold 96, had " + inv.getItem(0).getCount());
        inv.add(new ItemStack(net.minecraft.world.item.Items.ENDER_PEARL, 24));
        check(helper, inv.getItem(1).getCount() == 24, "and a stack of 16 should hold 24, had " + inv.getItem(1).getCount());
        Slot pack = p.inventoryMenu.getSlot(9);
        check(helper, pack.getMaxStackSize(new ItemStack(net.minecraft.world.item.Items.COBBLESTONE)) == 96, "the inventory's own menu should agree, said " + pack.getMaxStackSize(new ItemStack(net.minecraft.world.item.Items.COBBLESTONE)));
        check(helper, darktorch.relic.Hoard.rowOpen(p), "at full boon the row should be open");
        Slot row = null;
        for (var slot : p.inventoryMenu.slots) if (slot instanceof darktorch.relic.Hoard.Place && row == null) row = slot;
        check(helper, row.isActive() && row.mayPlace(new ItemStack(net.minecraft.world.item.Items.DIAMOND)), "a place in the row should take things");
        row.set(new ItemStack(net.minecraft.world.item.Items.DIAMOND, 3));
        check(helper, darktorch.relic.Hoard.row(p).getItem(0).getCount() == 3, "what is put in the row should be kept with the player");
        // The desire turns: the row shuts and its diamonds go back to the pack, and stacks are ordinary again.
        darktorch.relic.PareidoliaItem.testDesire(p, darktorch.relic.PareidoliaItem.Desire.KILLING);
        darktorch.relic.PareidoliaItem.applyNow(p);
        check(helper, !darktorch.relic.Hoard.rowOpen(p) && darktorch.relic.Hoard.row(p).isEmpty(), "with the boon gone the row should shut and be empty");
        check(helper, inv.countItem(net.minecraft.world.item.Items.DIAMOND) == 3, "its diamonds should be back in the pack, found " + inv.countItem(net.minecraft.world.item.Items.DIAMOND));
        check(helper, pack.getMaxStackSize(new ItemStack(net.minecraft.world.item.Items.COBBLESTONE)) == 64, "stacks should be ordinary again");
        p.getPersistentData().remove("darktorch_pareidolia");
        darktorch.relic.PareidoliaItem.applyNow(p);
        inv.clearContent();
    }

    /** The Red Death: a hit marks the target, which can't mend and bleeds; the wearer can't mend either. */
    static void redDeath(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.RED_DEATH.get());
        Zombie z = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 3));
        z.hurtServer(p.level(), p.damageSources().playerAttack(p), 2);
        check(helper, darktorch.relic.RedDeath.marked(z), "a landed hit should mark the zombie");
        float was = z.getHealth();
        z.heal(1);
        check(helper, z.getHealth() == was, "a marked zombie shouldn't mend");
        Zombie fresh = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 1, 3));
        darktorch.relic.RedDeath.mark(p.level(), fresh);
        float full = fresh.getHealth();
        darktorch.relic.RedDeath.bleed(p.level(), fresh);
        check(helper, fresh.getHealth() < full, "and a marked one should bleed");
        p.setHealth(10);
        p.heal(1);
        check(helper, p.getHealth() == 10, "the wearer shouldn't mend by themselves");
        p.heal(4);
        check(helper, p.getHealth() == 14, "but an instant heal still works, health " + p.getHealth());
    }

    /** The Breastplate: a blow is capped at 4 hearts, then it is dull and caps nothing. */
    static void breastplate(GameTestHelper helper, ServerPlayer p) {
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Relics.BREASTPLATE_OF_JUDGMENT.get()));
        p.getPersistentData().remove("darktorch_breastplate_dull");
        p.setHealth(20);
        p.hurtServer(p.level(), p.level().damageSources().generic(), 15);
        check(helper, p.getHealth() == 12, "the blow should be capped at 4 hearts, health " + p.getHealth());
        check(helper, darktorch.relic.BreastplateItem.dull(p), "and the plate should then be dull");
        ServerPlayer q = player(helper);
        try {
            q.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Relics.BREASTPLATE_OF_JUDGMENT.get()));
            q.getPersistentData().putLong("darktorch_breastplate_dull", q.level().getGameTime() + 100);
            q.setHealth(20);
            q.hurtServer(q.level(), q.level().damageSources().generic(), 15);
            check(helper, q.getHealth() < 12, "dull, it caps nothing, health " + q.getHealth());
        } finally {
            q.level().getServer().getPlayerList().remove(q);
        }
    }

    /** Clarent names a death, and that death feeds it ten times over. */
    static void clarentWants(GameTestHelper helper, ServerPlayer p) {
        ItemStack sword = new ItemStack(Relics.CLARENT.get());
        darktorch.relic.ClarentItem.feed(p, sword, 0);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, sword);
        Zombie z = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 3));
        darktorch.relic.ClarentItem.name(p, z);
        z.hurtServer(p.level(), p.damageSources().playerAttack(p), 1000);
        check(helper, darktorch.relic.ClarentItem.souls(p.getMainHandItem()) == 10, "the wanted death should give ten souls, souls " + darktorch.relic.ClarentItem.souls(p.getMainHandItem()));
        check(helper, darktorch.relic.GauntletItem.mayChallenge(p, helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 1, 3))), "the Gauntlet may be thrown at a zombie on open ground");
    }

    static void sandal(GameTestHelper helper, ServerPlayer p) {
        var hot = p.level().damageSources().hotFloor();
        check(helper, p.hurtServer(p.level(), hot, 1), "magma should hurt bare feet");
        wear(helper, p, Relics.EMPEDOCLES_SANDAL.get());
        check(helper, !p.hurtServer(p.level(), hot, 5), "but not in the sandal");
        p.setRemainingFireTicks(100);
        ticks(p, 10);
        check(helper, p.getRemainingFireTicks() == 90, "it should take an extra tick of fire each tick, left " + p.getRemainingFireTicks());
    }

    static void hidingPlaceGift(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var register = darktorch.relic.RelicRegister.of(level);
        register.lost(Relics.HIDING_PLACE.get());
        check(helper, darktorch.relic.HidingPlace.gift(level).is(Relics.HIDING_PLACE.get()), "the first stones opened should give it");
        check(helper, darktorch.relic.HidingPlace.gift(level).isEmpty(), "and the next nothing, while it's out");
        register.lost(Relics.HIDING_PLACE.get());
        check(helper, !darktorch.relic.HidingPlace.gift(level).isEmpty(), "and it comes again once it's lost");
        register.lost(Relics.HIDING_PLACE.get());
    }

    static void hidingPlace(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.HIDING_PLACE.get());
        Zombie hunter = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 1, 1));
        hunter.setNoAi(true);
        hunter.setTarget(p);
        p.setShiftKeyDown(true);
        ticks(p, darktorch.relic.HidingPlace.CLOSES - 1);
        check(helper, !darktorch.relic.HidingPlace.shut(p), "not before three seconds still");
        ticks(p, 1);
        check(helper, darktorch.relic.HidingPlace.shut(p), "then stone");
        check(helper, hunter.getTarget() == null, "and what hunted you loses you");
        hunter.setTarget(p);
        check(helper, hunter.getTarget() == null, "and can't find you again");
        p.snapTo(p.position().add(0.3, 0, 0));
        ticks(p, 1);
        check(helper, !darktorch.relic.HidingPlace.shut(p), "a step opens it");
        ticks(p, darktorch.relic.HidingPlace.CLOSES);
        check(helper, darktorch.relic.HidingPlace.shut(p), "it closes again");
        p.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1);
        check(helper, !darktorch.relic.HidingPlace.shut(p), "harm opens it");
        ticks(p, darktorch.relic.HidingPlace.CLOSES);
        p.setShiftKeyDown(false);
        ticks(p, 5);
        check(helper, darktorch.relic.HidingPlace.shut(p), "standing up inside isn't a step");
        p.setShiftKeyDown(true);
        var other = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.AttackEntityEvent(other, p));
        if (other instanceof ServerPlayer o) o.level().getServer().getPlayerList().remove(o);
        check(helper, !darktorch.relic.HidingPlace.shut(p), "somebody striking the stone opens it");
        ticks(p, darktorch.relic.HidingPlace.CLOSES);
        p.setShiftKeyDown(false);
        Relics.takeOff(p, Relics.HIDING_PLACE.get());
        ticks(p, 1);
        check(helper, !darktorch.relic.HidingPlace.shut(p), "and taking it off opens it");
    }

    static void tear(GameTestHelper helper, ServerPlayer p) {
        wear(helper, p, Relics.MOTHERS_TEAR.get());
        p.setHealth(10);
        ticks(p, 95);
        check(helper, p.getHealth() == 10, "nothing before five seconds are up");
        ticks(p, 105);
        check(helper, p.getHealth() == 13, "then a half heart every two seconds, health " + p.getHealth());
        p.snapTo(p.position().add(1, 0, 0));
        ticks(p, 90);
        check(helper, p.getHealth() == 13, "moving starts the wait again");
    }

    static void star(GameTestHelper helper, ServerPlayer p) {
        Zombie near = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 1, 1));
        near.setNoAi(true);
        float health = p.getHealth();
        ItemStack left = use(p, new ItemStack(Relics.CAUGHT_STAR.get()));
        check(helper, near.isOnFire() && near.getHealth() < near.getMaxHealth(), "a flare should burn what's near");
        check(helper, p.getHealth() == health && !p.isOnFire(), "and never its holder");
        check(helper, left.getOrDefault(Relics.CHARGES, 0) == CaughtStarItem.MOST - 1, "and use one charge");
        check(helper, p.getCooldowns().isOnCooldown(left), "and need a rest");
    }

    static void lava(GameTestHelper helper, ServerPlayer p) {
        BlockPos at = new BlockPos(1, 1, 1);
        helper.setBlock(at, Blocks.LAVA);
        p.snapTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1, 1.5)), 0, 90);
        ItemStack star = new ItemStack(Relics.CAUGHT_STAR.get());
        star.set(Relics.CHARGES, 0);
        star = use(p, star);
        check(helper, star.getOrDefault(Relics.CHARGES, 0) == 1, "lava should give one flare, has " + star.get(Relics.CHARGES));
        check(helper, !helper.getBlockState(at).is(Blocks.LAVA), "and be used up");
    }

    static void hourglass(GameTestHelper helper, ServerPlayer p) {
        Zombie near = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 1, 1));
        near.setNoAi(true);
        ItemStack glass = new ItemStack(Relics.SATURNS_HOURGLASS.get());
        RelicItem.Power power = Relics.SATURNS_HOURGLASS.get();
        check(helper, power.power(p, glass), "it should turn");
        var slow = near.getEffect(MobEffects.SLOWNESS);
        check(helper, slow != null && slow.getAmplifier() == 3 && slow.getDuration() > 180, "mobs should be slowed heavily for ten seconds");
        check(helper, !p.hasEffect(MobEffects.SLOWNESS), "but not its wearer");
        check(helper, !power.power(p, glass), "and it should need a long rest");
    }

    static void thread(GameTestHelper helper, ServerPlayer p) {
        ItemStack thread = new ItemStack(Relics.ARIADNES_THREAD.get());
        ((RelicItem.Power) Relics.ARIADNES_THREAD.get()).power(p, thread);
        Relics.Aim aim = thread.get(Relics.AIM);
        check(helper, aim != null && aim.pos().equals(p.blockPosition()) && aim.dimension().equals(p.level().dimension().identifier()), "it should be tied where you stand");
        // Held, it pulls you back: used up, untied, and gone for ten minutes.
        check(helper, ((RelicItem.Power) Relics.ARIADNES_THREAD.get()).hold(p, thread), "holding its key should ride the thread back");
        check(helper, !thread.has(Relics.AIM) && thread.get(Relics.SPENT) != null && thread.get(Relics.SPENT) > p.level().getGameTime(), "and leave it spent and untied");
        check(helper, !((RelicItem.Power) Relics.ARIADNES_THREAD.get()).power(p, thread), "a spent thread can't be tied");
        check(helper, p.getPersistentData().getIntOr("darktorch_thread_ride", 0) > 0, "the ride should have begun");
    }

    static void pinion(GameTestHelper helper, ServerPlayer p) {
        ItemStack left = use(p, new ItemStack(Relics.GREY_OWLS_PINION.get(), 2));
        check(helper, p.hasEffect(MobEffects.SLOW_FALLING) && p.getEffect(MobEffects.SLOW_FALLING).getDuration() == 300, "fifteen seconds of slow falling");
        check(helper, left.getCount() == 1, "for one pinion");
    }

    static void pages(GameTestHelper helper, ServerPlayer p) {
        for (int i = 0; i < darktorch.relic.PageItem.PAGES; i++) {
            var page = darktorch.relic.PageItem.page(i).get(DataComponents.WRITTEN_BOOK_CONTENT);
            check(helper, page != null && page.pages().size() == 1, "page " + (i + 1) + " should have something on it");
        }
        check(helper, !new ItemStack(Relics.PAGE_OF_RAZIEL.get()).canBeHurtBy(p.level().damageSources().inFire()), "fire shouldn't take a page");
    }

    static void veil(GameTestHelper helper, ServerPlayer p) {
        Zombie dead = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 1, 1));
        var living = helper.spawn(EntityTypes.PILLAGER, new BlockPos(0, 1, 1));
        double was = p.getVisibilityPercent(p.level(), dead), alive = p.getVisibilityPercent(p.level(), living);
        wear(helper, p, Relics.MOURNERS_VEIL.get());
        check(helper, Math.abs(p.getVisibilityPercent(p.level(), dead) - was / 2) < 1e-6, "the dead should see you from half as far");
        check(helper, p.getVisibilityPercent(p.level(), living) == alive, "and the living as before");
    }

    static void unique(GameTestHelper helper, ServerPlayer p) {
        var register = darktorch.relic.RelicRegister.of(p.level());
        Item eye = Relics.GRAEAES_EYE.get();
        register.lost(eye);
        check(helper, register.claim(eye), "an unfound relic can be found");
        check(helper, !register.claim(eye), "but not twice");
        ItemEntity dropped = new ItemEntity(p.level(), p.getX(), p.getY(), p.getZ(), new ItemStack(eye));
        p.level().addFreshEntity(dropped);
        dropped.hurtServer(p.level(), p.level().damageSources().lava(), 100);
        check(helper, dropped.isRemoved(), "lava should destroy it");
        check(helper, register.claim(eye), "and then it can be found again");
        register.lost(eye);
    }

    /** Recalled, it's gone from whoever has it and from what lies about, and it can be found again. An old copy that turns up later goes, and the new one stays. */
    static void recall(GameTestHelper helper, ServerPlayer p) {
        var level = p.level();
        var register = darktorch.relic.RelicRegister.of(level);
        Item road = Relics.IRON_ROAD.get();
        register.lost(road);
        check(helper, register.claim(road), "it can be found");
        p.getInventory().setItem(5, new ItemStack(road));
        p.getEnderChestInventory().setItem(3, new ItemStack(road));
        ItemEntity lying = new ItemEntity(level, p.getX(), p.getY(), p.getZ(), new ItemStack(road));
        lying.setPickUpDelay(1000);
        level.addFreshEntity(lying);
        ItemStack hoarded = new ItemStack(road);
        check(helper, darktorch.relic.Recall.recall(level.getServer(), road), "it should be one of a kind");
        check(helper, p.getInventory().getItem(5).isEmpty(), "it's still in the pack");
        check(helper, p.getEnderChestInventory().getItem(3).isEmpty(), "it's still in the ender chest");
        check(helper, lying.isRemoved(), "it's still lying there");
        check(helper, register.claim(road), "it can't be found again");
        ItemStack found = register.again(road);
        p.getInventory().setItem(5, found);
        p.getInventory().setItem(6, hoarded);
        ticks(p, 20);
        check(helper, p.getInventory().getItem(5).is(road), "the new one was taken too");
        check(helper, p.getInventory().getItem(6).isEmpty(), "the old one, out of some chest, was let be");
        // One that was given as a plain item, as most finds give it: the first seen is it.
        darktorch.relic.Recall.recall(level.getServer(), road);
        check(helper, p.getInventory().getItem(5).isEmpty(), "recalled a second time it stayed");
        register.claim(road);
        p.getInventory().setItem(5, new ItemStack(road));
        ticks(p, 20);
        check(helper, p.getInventory().getItem(5).is(road), "a plain new one was taken for an old one");
        check(helper, !darktorch.relic.Recall.recall(level.getServer(), Relics.MOON_BOOTS.get()) || ((darktorch.relic.RelicItem) Relics.MOON_BOOTS.get()).unique, "one that isn't unique can't be recalled");
        darktorch.relic.Recall.recall(level.getServer(), road);
    }

    /** The Lamp: rubbed and kept still, in you go and it's left behind; its twin brings you out beside it; Briah relics come out too; lost, you come out at spawn. */
    private static void lamp(GameTestHelper helper, ServerPlayer p) {
        // The test server has no lamp dimension, so the room is built in the test level instead.
        if (helper.getLevel().getServer().getLevel(darktorch.relic.LampRoom.LEVEL) == null) darktorch.relic.LampRoom.standIn = helper.getLevel();
        try {
            lampIn(helper, p, darktorch.relic.LampRoom.room(helper.getLevel().getServer()));
        } finally {
            darktorch.relic.LampRoom.standIn = null;
        }
    }

    private static void lampIn(GameTestHelper helper, ServerPlayer p, net.minecraft.server.level.ServerLevel room) {
        var register = darktorch.relic.RelicRegister.of(helper.getLevel());
        var lamp = Relics.LAMP.get();
        register.lost(lamp);
        BlockPos stood = p.blockPosition();
        use(p, new ItemStack(lamp));
        check(helper, darktorch.relic.LampRoom.waiting(p), "rubbing it should start the wait");
        ticks(p, 30);
        check(helper, !darktorch.relic.LampRoom.isInside(p), "not yet in after 1.5 seconds");
        ticks(p, 40);
        check(helper, darktorch.relic.LampRoom.isInside(p), "in after 3 seconds still, but at " + p.blockPosition());
        check(helper, !Relics.carries(p, lamp), "the lamp should be left behind");
        boolean standing = helper.getLevel().getBlockState(stood).is(Relics.LAMP_BLOCK.get());
        boolean lying = !helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(stood).inflate(2), e -> e.getItem().is(lamp)).isEmpty();
        check(helper, standing || lying, "the lamp should stand or lie where they stood");
        check(helper, room.getBlockState(darktorch.relic.LampRoom.TWIN).is(Relics.LAMP_TWIN.get()), "the twin should stand in the middle");
        check(helper, room.getBlockState(darktorch.relic.LampRoom.TWIN.below()).is(Relics.LAMP_WALL.get()), "the floor should be built");
        // Something built inside stays.
        BlockPos mark = darktorch.relic.LampRoom.TWIN.east(5);
        room.setBlock(mark, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 3);
        if (room.getBlockEntity(mark) instanceof net.minecraft.world.Container c) c.setItem(0, new ItemStack(Relics.RED_DEATH.get()));
        var cobble = new ItemStack(net.minecraft.world.item.Items.COBBLESTONE);
        if (room.getBlockEntity(mark) instanceof net.minecraft.world.Container c) c.setItem(1, cobble);
        darktorch.relic.LampRoom.leave(p);
        check(helper, p.level() == helper.getLevel() && p.blockPosition().distManhattan(stood) <= 3, "out beside the lamp, but at " + p.blockPosition() + " in " + p.level().dimension().identifier());
        check(helper, Relics.carries(p, Relics.RED_DEATH.get()), "the Red Death left in a chest should come out with them");
        check(helper, room.getBlockEntity(mark) instanceof net.minecraft.world.Container c && c.getItem(1).is(net.minecraft.world.item.Items.COBBLESTONE), "ordinary things stay inside");
        // In again by the standing lamp (or after picking it up), then the lamp is lost: out at spawn.
        darktorch.relic.LampRoom.enter(p);
        check(helper, darktorch.relic.LampRoom.isInside(p), "in again");
        register.lost(lamp);
        check(helper, p.position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(darktorch.relic.LampRoom.TWIN)) > 4, "the lamp lost, they should be turned out at spawn");
        check(helper, room.getBlockState(mark).is(net.minecraft.world.level.block.Blocks.CHEST), "the room stays as it was");
        helper.getLevel().setBlock(stood, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        room.setBlock(mark, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
    }

    /**
     * The loot model (RelicLoot): a floor's chests give its relics and those of the floors above, never those below, about as
     * often as the table says, and a unique at most once.
     */
    static void chestRolls(GameTestHelper helper, ServerPlayer p) {
        var level = helper.getLevel();
        var reg = darktorch.relic.RelicRegister.of(level);
        java.util.Map<String, darktorch.relic.RelicLoot.Floor> tables = new java.util.LinkedHashMap<>();
        tables.put("chests/keter_find", darktorch.relic.RelicLoot.Floor.KETER);
        tables.put("chests/chokmah_wheel", darktorch.relic.RelicLoot.Floor.CHOKMAH);
        tables.put("chests/gevurah_small", darktorch.relic.RelicLoot.Floor.GEVURAH);
        tables.put("chests/binah_mausoleum", darktorch.relic.RelicLoot.Floor.BINAH);
        tables.put("chests/daat", darktorch.relic.RelicLoot.Floor.DAAT);
        tables.put("chests/chesed_hospice", darktorch.relic.RelicLoot.Floor.CHESED);
        tables.put("chests/gevurah_forge", darktorch.relic.RelicLoot.Floor.GEVURAH);
        tables.put("chests/tiferet_court", darktorch.relic.RelicLoot.Floor.TIFERET);
        // A big chest, which rolls at twice the chance.
        tables.put("chests/tiferet_reliquary", darktorch.relic.RelicLoot.Floor.TIFERET);
        tables.put("chests/netzach_tower", darktorch.relic.RelicLoot.Floor.NETZACH);
        tables.put("chests/hod_room", darktorch.relic.RelicLoot.Floor.HOD);
        tables.put("chests/yesod_temple", darktorch.relic.RelicLoot.Floor.YESOD);
        tables.put("chests/malkuth_city", darktorch.relic.RelicLoot.Floor.MALKUTH);
        int chests = 3000;
        for (var t : tables.entrySet()) {
            var floor = t.getValue();
            var table = level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, DarkTorchMod.id(t.getKey())));
            var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, helper.absoluteVec(new net.minecraft.world.phys.Vec3(1, 1, 1)))
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
            java.util.Map<Item, Integer> got = new java.util.HashMap<>();
            for (int i = 0; i < chests; i++) for (ItemStack s : table.getRandomItems(params)) got.merge(s.getItem(), 1, Integer::sum);
            double want = 0;
            int found = 0;
            for (var g : new darktorch.relic.Grade[] {darktorch.relic.Grade.ASSIAH, darktorch.relic.Grade.YETZIRAH, darktorch.relic.Grade.BRIAH, darktorch.relic.Grade.ATZILUTH})
            {
                var pool = darktorch.relic.RelicLoot.pool(floor, g);
                if (pool.isEmpty()) continue;
                // A grade whose every relic is unique runs dry once each has been found.
                double rolls = darktorch.relic.RelicLoot.chance(floor, g) * (t.getKey().endsWith("reliquary") ? 2 : 1) * chests;
                want += pool.stream().allMatch(darktorch.relic.RelicLoot.Relic::once) ? Math.min(rolls, pool.size()) : rolls;
            }
            for (var r : darktorch.relic.RelicLoot.RELICS) {
                int n = got.getOrDefault(r.item().get(), 0);
                found += n;
                check(helper, n == 0 || darktorch.relic.RelicLoot.pool(floor, r.grade()).contains(r), t.getKey() + " gave " + r.item().get() + ", which starts lower down");
                check(helper, !r.once() || n <= 1, t.getKey() + " gave " + n + " of the unique " + r.item().get());
                if (r.once() && n > 0) reg.lost(r.item().get());
            }
            // Uniques out after their first find make the count a little short of the table; 25% either way covers that and chance.
            check(helper, found > want * 0.75 && found < want * 1.25, t.getKey() + ": " + found + " relics in " + chests + " chests, the table says about " + (int) want);
        }
    }
}
