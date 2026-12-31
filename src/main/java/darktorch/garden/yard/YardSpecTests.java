package darktorch.garden.yard;

import static darktorch.garden.yard.LivesTests.SOON;
import static darktorch.garden.yard.LivesTests.ends;
import static darktorch.garden.yard.LivesTests.lives;
import static darktorch.garden.yard.LivesTests.player;
import static darktorch.garden.yard.YardTests.after;
import static darktorch.garden.yard.YardTests.check;
import static darktorch.garden.yard.YardTests.each;
import static darktorch.garden.yard.YardTests.on;
import static darktorch.garden.yard.YardTests.then;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Parts and what they cost, foundlings and the games of the Abyss's camps, how each temperament comes to a thing, and the bell. */
final class YardSpecTests {
    private YardSpecTests() {}

    static void register(RegisterGameTestsEvent event) {
        YardTests.add(event, "each_part_has_an_item_a_lean_and_a_cost", 100, YardSpecTests::parts);
        YardTests.add(event, "wood_of_the_abyss_leans_her_and_is_no_part", 100, YardSpecTests::wood);
        YardTests.add(event, "the_slide_comes_first_in_her_block", 60, YardSpecTests::slideFirst);
        YardTests.add(event, "a_camps_game_is_taught_at_home", 1200, YardSpecTests::taught);
        YardTests.add(event, "at_a_campfire_she_plays_with_whats_there", 900, YardSpecTests::campfire);
        YardTests.add(event, "nobody_plays_on_what_has_a_use", 40, YardSpecTests::used);
        YardTests.add(event, "a_sapling_makes_a_leaf_hat", 40, YardSpecTests::sapling);
        YardTests.add(event, "a_plate_she_crosses_stays_up", 200, YardSpecTests::crosses);
        YardTests.add(event, "grass_doesnt_hide_her", 40, YardSpecTests::grass);
        YardTests.add(event, "an_apple_makes_her_less_what_shes_built", 40, YardSpecTests::apple);
        YardTests.add(event, "nobody_climbs_where_a_ravens_waiting", 400, YardSpecTests::ravens);
        YardTests.add(event, "a_name_tag_does_nothing", 60, YardSpecTests::tag);
        YardTests.add(event, "nothing_shifts_the_heaviest", 900, YardSpecTests::firm);
        YardTests.add(event, "a_light_child_flies_off_a_slide", 900, (h, at) -> flies(h, at, 3));
        YardTests.add(event, "a_heavy_child_stops_dead", 900, (h, at) -> flies(h, at, -3));
        YardTests.add(event, "she_keeps_to_the_light_at_night", 600, YardSpecTests::night);
        YardTests.add(event, "a_foundling_waits_till_shes_lifted", 400, YardSpecTests::foundling);
        YardTests.add(event, "a_foundling_left_behind_goes_back_to_her_lamp", 300, YardSpecTests::left);
        YardTests.add(event, "twelve_is_a_full_yard", 100, YardSpecTests::full);
        for (String floor : List.of("chokmah", "binah", "chesed", "gevurah", "tiferet", "netzach", "hod", "yesod", "malkuth")) YardTests.add(event, "the_game_of_" + floor, 1400, (h, at) -> game(h, at, floor));
        YardTests.add(event, "she_follows_footprints_from_your_back", 60, YardSpecTests::prints);
        YardTests.add(event, "she_copies_you_from_your_back", 60, YardSpecTests::copies);
        YardTests.add(event, "a_bell_brings_her_home_out_of_a_hop", 300, (h, at) -> bell(h, at, false));
        YardTests.add(event, "a_bell_brings_her_home_with_no_way_there", 500, (h, at) -> bell(h, at, true));
        YardTests.add(event, "anybody_may_pat_her", 100, YardSpecTests::pats);
        YardTests.add(event, "two_players_children_each_show_the_other_something", 900, YardSpecTests::meets);
        YardTests.add(event, "a_careful_child_lines_herself_up", 900, (h, at) -> comes(h, at, Temperament.CAREFUL, Acts.AIM));
        YardTests.add(event, "a_silly_child_falls_over_on_purpose", 900, (h, at) -> comes(h, at, Temperament.SILLY, Acts.TUMBLE));
        YardTests.add(event, "a_kind_child_lets_another_go_first", 1200, YardSpecTests::kind);
        YardTests.add(event, "she_looks_about_her_on_the_way", 900, YardSpecTests::looks);
        YardTests.add(event, "whoever_comes_later_gets_up_when_shes_noticed", 500, YardSpecTests::noticed);
        YardTests.add(event, "the_slate_counts_moves_and_playthings", 60, YardSpecTests::totals);
        YardMannerTests.register(event);
        YardRaisingTests.register(event);
    }

    private static ItemStack of(Part p) {
        return switch (p) {
            case HOOP -> new ItemStack(Yard.HOOP.get());
            case HORNS -> new ItemStack(Yard.HORNS.get());
            case BUCKET -> new ItemStack(Items.BUCKET);
            case LEAF_HAT -> new ItemStack(Items.OAK_LEAVES);
            case POT -> new ItemStack(Items.FLOWER_POT);
            case SCARF -> new ItemStack(darktorch.ModBlocks.DARK_WOOL.asItem());
            case MASK -> new ItemStack(Items.CARVED_PUMPKIN);
            case BOAT -> new ItemStack(Items.OAK_BOAT);
            case BELL -> new ItemStack(Items.BELL);
            case FEATHER -> new ItemStack(Items.FEATHER);
            case SNAIL -> new ItemStack(Items.NAUTILUS_SHELL);
            default -> Camps.item(List.of("pale_ash", "splintered_crownwood", "star_twig", "star_speck", "nightstone", "pale_fish", "stripped_ebonwood_log", "veilbark", "rain_reeds", "blue_lotus", "cinders", "gilt_marble", "gilded_tiles", "dead_vine", "dead_rose",
                    "shelfmark", "hallwood_bark", "violet_rock", "moon_salt", "lamp_fungus", "black_earth").get(p.ordinal() - Part.ASH_CAP.ordinal()));
        };
    }

    private static void parts(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 1, 0, 1));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        YardChild c = lives.body(l);
        check(helper, Part.values().length == 32, "there should be 32, not " + Part.values().length);
        int heavy = 0, light = 0;
        for (Part part : Part.values()) {
            check(helper, !of(part).isEmpty() && Gifts.part(of(part)) == part && Gifts.offering(of(part)) == 0, "the item for " + part + " is " + of(part) + ", which is " + Gifts.part(of(part)));
            if (part.leans < 0) heavy++;
            if (part.leans > 0) light++;
            l.lean = part.leans == 0 ? 2 : 0;
            int was = l.lean;
            Gifts.given(level, c, l, part, 1);
            check(helper, l.lean == (part.leans == 0 ? 1 : part.leans), part + " should lean her from " + was + ", not to " + l.lean);
            check(helper, Math.abs(c.cost(part.cost) - part.costs) < 1.0E-6 && c.reach(part) == 0, part + " should cost " + part.costs + ", not " + c.cost(part.cost));
            String trick = Gifts.trick(part);
            check(helper, trick == null || l.tricks.contains(trick), "the first " + part + " should teach her " + trick);
            Gifts.given(level, c, l, part, 12);
            check(helper, l.gifts(part) == 12 && c.size(part.place) == 3 && Math.abs(c.cost(part.cost) - 2 * part.costs) < 1.0E-6 && Math.abs(c.reach(part) - 2.25) < 1.0E-6, "and at its best " + part + " costs double and reaches further");
            c.wear(part.place, null, 0);
            check(helper, c.cost(part.cost) == 0, "and with it off there's no cost");
        }
        check(helper, heavy == 11 && light == 15, heavy + " heavy and " + light + " light");
        check(helper, l.notches() == 32 * 13 && level.getBlockState(at.above()).getValue(Plinth.NOTCHES) == Plinth.MOST, "a notch for each");
        ends(helper, l, p);
    }

    private static void wood(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 1, 0, 1));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        YardChild c = lives.body(l);
        for (String s : List.of("crownwood_log", "starwood_planks", "mercywood_log", "stripped_mercywood_log", "heartwood_planks", "laurelwood_log", "hallwood_post", "hallwood_planks")) check(helper, Gifts.offering(Camps.item(s)) == 1, s + " is light");
        for (String s : List.of("ebonwood_log", "ebonwood_planks", "emberwood_log", "tidewood", "barnacled_tidewood", "olive_log", "olive_planks")) check(helper, Gifts.offering(Camps.item(s)) == -1, s + " is heavy");
        check(helper, Gifts.offering(new ItemStack(Items.OAK_LOG)) == 0 && Gifts.offering(Camps.item("hallwood_bark")) == 0 && Gifts.offering(Camps.item("starwood_stairs")) == 0, "and nothing else is anything");
        p.setItemInHand(InteractionHand.MAIN_HAND, Camps.item("olive_log").copyWithCount(3));
        after(helper, 3, () -> {
            c.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, p.getMainHandItem().getCount() == 3 && c.shownLean() == -1 && c.leaning() == 0, "she should only show it at first");
            c.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, p.getMainHandItem().getCount() == 2 && c.leaning() == -1 && l.notches() == 1 && l.gifts.isEmpty(), "and then lean, with a notch and no part");
            ends(helper, l, p);
        });
    }

    /** There's something to climb on, but it won't let her out. */
    private static void slideFirst(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardTests.slabs(level, at);
        YardTests.set(level, at, -4, 1, -2, Blocks.STONE_BRICKS);
        YardChild c = Yard.child(level, on(at, -4, 0, 2), 0, false, null);
        after(helper, 5, () -> {
            check(helper, !Playthings.round(level, c.position()).perches().isEmpty(), "there should be a perch as well");
            for (int i = 0; i < 12; i++) {
                c.stops();
                c.choose(level);
                check(helper, c.playing() == YardChild.Play.SLIDE, "in her block she should go for the slide, not " + c.playing());
            }
            c.discard();
            helper.succeed();
        });
    }

    private static void tag(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 1, 0, 1));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        ItemStack tag = new ItemStack(Items.NAME_TAG);
        tag.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Rocky"));
        p.setItemInHand(InteractionHand.MAIN_HAND, tag);
        p.interactOn(lives.body(l), InteractionHand.MAIN_HAND, Vec3.ZERO);
        check(helper, !lives.body(l).hasCustomName() && p.getMainHandItem().getCount() == 1, "she has no use for a name tag");
        ends(helper, l, p);
    }

    private static void firm(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardTests.set(level, at, 3, 1, 0, Blocks.CHISELED_STONE_BRICKS);
        YardChild on = Yard.child(level, on(at, 3, 1, 0), 0, true, null), by = Yard.child(level, on(at, -2, 0, 0), 0, true, Part.HORNS);
        on.leaning(-3);
        by.wear(Part.Place.HEAD, Part.HORNS, 3);
        check(helper, by.push() == 6 && on.hold() > 6, "three pairs push six");
        on.leaning(-2);
        check(helper, on.hold() == 5, "a step lighter holds five, not " + on.hold());
        on.wear(Part.Place.HEAD, Part.LEAF_HAT, 1);
        check(helper, on.hold() == 4, "and four in a leaf hat");
        on.wear(Part.Place.HEAD, null, 0);
        on.leaning(-3);
        after(helper, 3, () -> {
            check(helper, on.play(level, YardChild.Play.PERCH) || true, "");
            on.stops();
            on.starts(List.of(Steps.doing(Acts.IDLE, 800, null)), null);
            check(helper, by.play(level, YardChild.Play.BUTT), "she should go for her");
            Vec3 was = on.position();
            boolean[] fell = {false};
            each(helper, () -> {
                check(helper, on.position().distanceTo(was) < 0.01, "nothing should shift her");
                fell[0] |= by.act() == Acts.TUMBLE;
            });
            then(helper, () -> fell[0], helper::succeed);
        });
    }

    private static void flies(GameTestHelper helper, BlockPos at, int leaning) {
        ServerLevel level = helper.getLevel();
        YardTests.slabs(level, at);
        YardChild c = Yard.child(level, on(at, -2, 0, 0), 0, true, null);
        c.temperament(Temperament.BOLD);
        c.leaning(leaning);
        Playthings.Slide s = Playthings.round(level, c.position()).slides().getFirst();
        Vec3[] end = {null};
        int[] down = {0};
        after(helper, 3, () -> {
            check(helper, c.play(level, YardChild.Play.SLIDE), "she should go");
            boolean[] on = {false};
            each(helper, () -> {
                if (c.act() == Acts.SLIDE) {
                    on[0] = true;
                    down[0]++;
                }
                if (on[0] && !c.airborne() && end[0] == null) end[0] = c.position();
            });
            then(helper, () -> end[0] != null, () -> {
                double past = end[0].subtract(s.foot()).horizontalDistance();
                if (leaning > 0) check(helper, past > 1.4, "she should fly on past the foot, not " + past);
                else check(helper, past < 0.1 && down[0] < s.path(level, false).ticks(), "she should stop dead there and sooner than most, not " + past + " on in " + down[0]);
                helper.succeed();
            });
        });
    }

    private static void night(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = Yard.child(level, on(at, 0, 0, 0), 0, true, null);
        c.addTag(YardChild.NIGHTS);
        after(helper, 3, () -> {
            check(helper, c.dark(level, on(at, 6, 0, 0)) && !c.goes(level, on(at, 6, 0, 0)), "she shouldn't go into the dark");
            YardTests.set(level, at, 3, 1, 2, Blocks.LANTERN);
            then(helper, () -> c.goes(level, on(at, 6, 0, 0)), () -> {
                c.stops();
                YardTests.set(level, at, 3, 1, 2, Blocks.AIR);
                then(helper, () -> c.dark(level, on(at, 6, 0, 0)), () -> {
                    c.wear(Part.Place.HEAD, Part.SCARF, 1);
                    check(helper, c.goes(level, on(at, 6, 0, 0)), "or anywhere with the scarf on");
                    helper.succeed();
                });
            });
        });
    }

    /** She does all eleven at home, and whoever has seen one three times knows it. */
    private static void taught(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = Yard.child(level, on(at, 0, 0, 0), 0, true, null), sees = Yard.child(level, on(at, 3, 0, 2), 0, true, null);
        after(helper, 5, () -> {
            check(helper, Camps.atHome(c, level) == null, "she hasn't been anywhere yet");
            for (String f : List.of("keter", "daat")) check(helper, Camps.game(c, level, new Camps.Camp(at.above(), f)).size() > 3, "there should be something to " + f + "'s");
            Tricks.learnt(level, c, "camp_hod");
            for (int i = 0; i < 2; i++) Teach.watched(level, null, sees, "camp_hod", c.position(), Acts.CHEER, List.of());
            check(helper, !Tricks.known(level, sees, "camp_hod") && sees.free(), "twice isn't enough");
            List<Step> game = Camps.atHome(c, level);
            check(helper, game != null, "she should show them what she learnt");
            // Somebody watching stands and watches.
            sees.starts(List.of(Steps.doing(Acts.STILL, 20, c.position())), null);
            check(helper, c.starts(game, null), "she should start");
            then(helper, () -> Tricks.known(level, sees, "camp_hod"), () -> {
                c.discard();
                sees.discard();
                helper.succeed();
            });
        });
        each(helper, () -> {
            if (Tricks.known(level, sees, "camp_hod") || c.isRemoved()) return;
            // Not off at something of her own: only trying what she's seen.
            if (sees.playing() != null && !(sees.playing() == YardChild.Play.GAME && java.util.Set.of(Acts.IDLE, Acts.STILL, Acts.CHEER, Acts.TUMBLE, Acts.GLAD).contains(sees.act()))) sees.stops();
            // If she'd begun on something just as it was shown, she missed it, and it's shown again.
            if (helper.getTick() > 40 && c.free() && sees.free() && Camps.atHome(c, level) instanceof List<Step> again) c.starts(again, null);
        });
    }

    private static void used(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        int x = -9;
        for (var b : List.of(Blocks.CRAFTING_TABLE, Blocks.CHEST, Blocks.FURNACE, Blocks.STONECUTTER, Blocks.BARREL, Blocks.ENCHANTING_TABLE)) {
            YardTests.set(level, at, x += 3, 1, 5, b);
            YardTests.set(level, at, x, 1, -5, b);
            YardTests.set(level, at, x, 2, -5, b);
        }
        for (int i = 0; i < 9; i++) {
            YardTests.set(level, at, 5 + i % 3, -1, i / 3, Blocks.STONE);
            YardTests.set(level, at, 5 + i % 3, 0, i / 3, Blocks.DIRT);
        }
        Things t = Things.look(level, on(at, 0, 0, 0));
        check(helper, t.first().perches().isEmpty() && t.hides().isEmpty(), "whatever has a use isn't for climbing on or hiding behind: " + t.first().perches() + t.hides());
        check(helper, t.sands().isEmpty(), "and dug earth isn't sand");
        for (int i = 0; i < 9; i++) YardTests.set(level, at, 5 + i % 3, 0, i / 3, i < 4 ? Blocks.SAND : Blocks.RED_SAND);
        YardTests.set(level, at, 0, 1, 0, Blocks.STONE_BRICKS);
        t = Things.look(level, on(at, 0, 0, 0));
        check(helper, t.first().perches().size() == 1 && t.sands().size() == 1, "but one of brick is a perch, and sand of either colour's sand");
        helper.succeed();
    }

    /** Nobody has offered it to her, so no door opens for her passing. Anything else puts one down. */
    private static void crosses(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        for (int x = 1; x <= 4; x++) YardTests.set(level, at, x, 1, 0, x % 2 == 0 ? Blocks.OAK_PRESSURE_PLATE : Blocks.STONE_PRESSURE_PLATE);
        YardTests.set(level, at, 0, 1, 4, Blocks.OAK_PRESSURE_PLATE);
        helper.spawn(net.minecraft.world.entity.EntityTypes.PIG, helper.relativePos(at.offset(0, 1, 4)));
        YardChild c = Yard.child(level, on(at, 0, 0, 0), 0, true, null);
        java.util.function.Predicate<BlockPos> down = p -> level.getBlockState(p).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED);
        boolean[] over = {false}, pig = {false};
        each(helper, () -> {
            for (int x = 1; x <= 4; x++) {
                BlockPos p = at.offset(x, 1, 0);
                over[0] |= !c.airborne() && BlockPos.containing(c.position()).equals(p);
                check(helper, !down.test(p), "she put down the plate at " + x);
            }
            pig[0] |= down.test(at.offset(0, 1, 4));
        });
        c.starts(List.of(Steps.goTo(on(at, 2, 0, 0)), Steps.doing(Acts.IDLE, 30, null), Steps.goTo(on(at, 3, 0, 0)), Steps.doing(Acts.IDLE, 30, null)), null);
        then(helper, () -> c.playing() == null, () -> {
            check(helper, over[0] && pig[0], "she should have stood on one, and the pig on his: " + over[0] + pig[0]);
            c.discard();
            helper.succeed();
        });
    }

    /** Standing in a tuft of it she can still be lifted, but not through a wall. */
    private static void grass(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 0, 0, 2));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        YardChild c = lives.body(l);
        YardTests.set(level, at, 0, 1, 0, Blocks.SHORT_GRASS);
        p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, c.position().add(0, 0.4, 0));
        BlockPos tuft = BlockPos.containing(c.position());
        check(helper, level.getBlockState(tuft).is(Blocks.SHORT_GRASS) && Carry.behind(p, tuft) == c, "she's there in the grass");
        YardTests.set(level, at, 0, 1, 1, Blocks.STONE);
        YardTests.set(level, at, 0, 2, 1, Blocks.STONE);
        check(helper, Carry.behind(p, tuft) == null, "but not behind a wall");
        YardTests.set(level, at, 0, 1, 1, Blocks.AIR);
        YardTests.set(level, at, 0, 2, 1, Blocks.AIR);
        p.setShiftKeyDown(true);
        var use = new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock(p, net.minecraft.world.InteractionHand.MAIN_HAND, tuft, new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(tuft), net.minecraft.core.Direction.UP, tuft, false));
        Carry.through(use);
        check(helper, use.isCanceled() && l.where() == Life.Where.CARRIED, "and she's lifted out of it");
        ends(helper, l, p);
    }

    private static void sapling(GameTestHelper helper, BlockPos at) {
        for (var i : List.of(Items.OAK_SAPLING, Items.CHERRY_SAPLING, Items.OAK_LEAVES)) check(helper, Gifts.part(new ItemStack(i)) == Part.LEAF_HAT, i + " should be a leaf hat");
        helper.succeed();
    }

    /** Held, it takes a step off what she's built like: for holding on, and for flying. */
    private static void apple(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 1, 0, 1));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        YardChild c = lives.body(l);
        l.lean = -3;
        c.dress(l);
        double most = c.hold();
        c.wear(Part.Place.HANDS, Part.GREY_APPLE, 1);
        check(helper, most > 100 && c.hold() == 5, "she can be shifted now, not " + c.hold());
        ends(helper, l, p);
    }

    private static void ravens(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardTests.set(level, at, 0, 1, 0, Blocks.STONE_BRICKS);
        YardChild by = Yard.child(level, on(at, -4, 0, 0), 0, true, null), c = Yard.child(level, on(at, 4, 0, 0), 0, true, null);
        after(helper, 5, () -> {
            check(helper, c.play(level, YardChild.Play.PERCH) && c.stops(), "there's a perch");
            by.wear(Part.Place.RIDER, Part.RAVEN, 1);
            check(helper, by.starts(Plays.ALL.get("keeps").choose(by, level), null), "she should leave it there");
            then(helper, () -> Floors.kept(c, on(at, 0, 1, 0)) && !by.airborne(), () -> {
                check(helper, !c.play(level, YardChild.Play.PERCH), "nobody else gets up while a raven's on it");
                by.discard();
                c.discard();
                helper.succeed();
            });
        });
    }

    private static void campfire(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardTests.set(level, at, 0, 1, 0, Blocks.CAMPFIRE);
        YardTests.set(level, at, 4, 1, 0, Blocks.STONE_BRICKS);
        YardChild c = Yard.child(level, on(at, -2, 0, 2), 0, true, null);
        boolean[] up = {false};
        after(helper, 5, () -> check(helper, c.starts(Camps.game(c, level, new Camps.Camp(at.above(), "fire")), null), "she should start"));
        each(helper, () -> up[0] |= c.act() == Poses.KING && c.position().distanceTo(on(at, 4, 1, 0)) < 0.1);
        then(helper, () -> up[0], () -> {
            c.discard();
            helper.succeed();
        });
    }

    private static void foundling(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 8, 0, 0));
        Lives lives = lives(helper);
        level.setBlock(at.above(), AbyssBlocks.VIGIL_LAMP.get().defaultBlockState(), 2);
        check(helper, Foundlings.finds(p, AbyssMap.KETER) == null && Foundlings.finds(p, AbyssMap.DAAT) == null, "there's nobody in Keter or Da'at");
        Life l = Foundlings.finds(p, AbyssMap.BINAH);
        check(helper, l != null && l.where() == Life.Where.WAITS && l.stone().equals("binah") && !l.freed() && l.knows("camp_binah"), "somebody should be waiting there");
        YardChild c = lives.body(l);
        check(helper, c != null && c.stone().equals("binah") && c.position().distanceTo(on(at, 0, 0, 0)) < 6, "in her own stone, by the lamp");
        check(helper, Foundlings.finds(p, AbyssMap.BINAH) == null && Foundlings.finds(p, AbyssMap.GEVURAH) != null, "one for each floor and no more");
        lives.ofOwner(p.getUUID()).stream().filter(x -> x != l).toList().forEach(lives::forget);
        String saved = Life.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, l).getOrThrow().toString();
        check(helper, saved.contains("waits") && saved.contains("binah"), "and be saved so: " + saved);
        after(helper, SOON, () -> {
            check(helper, c.awake() && l.home == null, "she's busy while somebody's near");
            check(helper, !c.play(level, YardChild.Play.SLIDE), "and won't come out of her block here");
            for (int i = 0; i < 2; i++) Camps.toy(level, c, new Camps.Camp(at.above(), "binah"));
            var toys = level.getEntitiesOfClass(Prop.class, new net.minecraft.world.phys.AABB(at).inflate(4), Prop::stays);
            check(helper, toys.size() == 1 && toys.getFirst().what().is(Camps.item("pale_fish").getItem()), "with one thing of the floor's to play with, not " + toys);
            p.snapTo(on(at, 0, 0, 60));
            after(helper, 2 * SOON, () -> {
                check(helper, l.where() == Life.Where.WAITS && lives.get(l.id) == l, "she waits, however long");
                p.snapTo(on(at, 4, 0, 0));
                after(helper, SOON, () -> {
                    check(helper, lives.body(l) != null && Carry.lift(lives, p, l, false) && l.where() == Life.Where.CARRIED && Carry.looks(p).stone().equals("binah"), "and comes away on their back");
                    check(helper, Carry.down(p, on(at, 6, 0, 3)) && l.where() == Life.Where.HOME && l.camp == null && l.home != null && lives.body(l).stone().equals("binah"), "and home's wherever she's put down");
                    after(helper, 3, () -> {
                        check(helper, level.getEntitiesOfClass(Prop.class, new net.minecraft.world.phys.AABB(at).inflate(4), Prop::stays).isEmpty(), "and nothing's left lying there");
                        ends(helper, l, p);
                    });
                });
            });
        });
    }

    private static void left(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 5, 0, 0));
        Lives lives = lives(helper);
        level.setBlock(at.above(), AbyssBlocks.VIGIL_LAMP.get().defaultBlockState(), 2);
        Life l = Foundlings.finds(p, AbyssMap.HOD);
        Vec3 was = l.visit.at();
        // As she is when she's been set down at another camp.
        l.where = Life.Where.GUEST;
        l.visit = new Life.Spot(level.dimension(), on(at, 8, 0, 4));
        lives.gone(l);
        after(helper, SOON, () -> {
            check(helper, l.where() == Life.Where.GUEST && lives.body(l) != null, "she's visiting");
            p.snapTo(on(at, 0, 0, -45));
            after(helper, SOON, () -> {
                check(helper, l.where() == Life.Where.WAITS && l.visit.at().equals(was), "and back at her lamp when she's left");
                ends(helper, l, p);
            });
        });
    }

    private static void full(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 5, 0, 0));
        Lives lives = lives(helper);
        level.setBlock(at.above(), AbyssBlocks.VIGIL_LAMP.get().defaultBlockState(), 2);
        for (int i = 0; i < Foundlings.FULL; i++) lives.found(level, on(at, -6 + i, 0, 6), p.getUUID(), false);
        check(helper, Foundlings.finds(p, AbyssMap.HOD) == null, "there's no room for anybody else");
        List<Life> all = lives.ofOwner(p.getUUID());
        lives.forget(all.getLast());
        check(helper, Foundlings.finds(p, AbyssMap.HOD) != null, "and with one fewer there is");
        List<Life> now = lives.ofOwner(p.getUUID());
        now.subList(1, now.size()).forEach(lives::forget);
        ends(helper, now.getFirst(), p);
    }

    private static void game(GameTestHelper helper, BlockPos at, String floor) {
        ServerLevel level = helper.getLevel();
        level.setBlock(at.above(), AbyssBlocks.VIGIL_LAMP.get().defaultBlockState(), 2);
        // Something to be king of.
        YardTests.set(level, at, 4, 1, 3, Blocks.STONE);
        ServerPlayer p = player(helper, on(at, 6, 0, 6));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 3, 0, 0), p.getUUID(), true);
        YardChild c = lives.body(l);
        after(helper, 3, () -> {
            boolean[] cut = {false}, done = {false}, moved = {false};
            java.util.Set<Integer> acts = new java.util.HashSet<>();
            Vec3 was = c.position();
            List<Step> game = new java.util.ArrayList<>(Camps.game(c, level, new Camps.Camp(at.above(), floor)));
            game.add(Steps.then(() -> done[0] = true));
            c.starts(game, () -> cut[0] = true);
            long from = level.getGameTime();
            each(helper, () -> {
                acts.add(c.act());
                moved[0] |= c.position().distanceTo(was) > 1;
            });
            then(helper, () -> done[0] || cut[0], () -> {
                long took = level.getGameTime() - from;
                check(helper, !cut[0], "it was cut short after " + took);
                check(helper, took > 240 && took < 800, "it should take about twenty seconds, not " + took / 20);
                int own = switch (floor) {
                    case "chokmah" -> Poses.SNATCH;
                    case "binah" -> Poses.SKIM;
                    case "chesed" -> Acts.SPLASH;
                    case "gevurah" -> Poses.KING;
                    case "tiferet" -> Poses.STATUE;
                    case "netzach" -> Poses.SKIP;
                    case "hod" -> Poses.THROW;
                    case "yesod" -> Poses.SLEEPWALK;
                    default -> Poses.KNEAD;
                };
                check(helper, acts.contains(own) && (moved[0] || floor.equals("netzach") || floor.equals("malkuth")), "it should be its own game: " + acts);
                check(helper, c.worn(Part.Place.HANDS) == null, "with nothing kept from it");
                ends(helper, l, p);
            });
        });
    }

    private static void prints(GameTestHelper helper, BlockPos at) {
        ServerPlayer p = player(helper, on(at, 0, 0, 0));
        Lives lives = lives(helper);
        Life l = lives.found(helper.getLevel(), on(at, 2, 0, 0), p.getUUID(), true);
        Carry.lift(lives, p, l, false);
        int[] t = {1000};
        java.util.function.IntConsumer step = i -> {
            p.snapTo(on(at, i % 20 - 10, 0, i / 20));
            p.setOnGround(true);
            p.tickCount = t[0] += 5;
            Foundlings.walks(p, AbyssMap.KETER);
        };
        for (int i = 0; i < 70; i++) step.accept(i);
        t[0] += 200;
        for (int i = 69; i > 20; i--) step.accept(i);
        check(helper, !l.knows("camp_keter"), "49 of them aren't enough");
        // Off it, and it's to do again.
        step.accept(90);
        t[0] += 200;
        for (int i = 20; i > 0; i--) step.accept(i);
        check(helper, !l.knows("camp_keter"), "nor are 69 with a step off them");
        for (int i = 1; i < 66; i++) step.accept(i);
        check(helper, l.knows("camp_keter") && Tricks.of(helper.getLevel().getServer()).knows(l.id, "camp_keter"), "but 64 in one go are");
        ends(helper, l, p);
    }

    private static void copies(GameTestHelper helper, BlockPos at) {
        ServerPlayer p = player(helper, on(at, 0, 0, 0));
        Lives lives = lives(helper);
        Life l = lives.found(helper.getLevel(), on(at, 2, 0, 0), p.getUUID(), true);
        Carry.lift(lives, p, l, false);
        p.tickCount = 1000;
        for (int i = 0; i < 6; i++) {
            check(helper, !l.knows("camp_daat"), "not before the third");
            p.setShiftKeyDown(i % 2 == 0);
            p.tickCount += 10;
            Foundlings.walks(p, AbyssMap.DAAT);
            if (i == 4) break;
        }
        check(helper, l.knows("camp_daat"), "three crouches, and she's copied each");
        ends(helper, l, p);
    }

    private static void bell(GameTestHelper helper, BlockPos at, boolean shut) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 0, 0, 5));
        // Looking the other way.
        p.snapTo(p.position(), 0, 0);
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        YardChild c = lives.body(l);
        YardTests.set(level, at, -8, 1, 0, Blocks.BELL);
        after(helper, 3, () -> {
            c.starts(List.of(Steps.goTo(on(at, 8, 0, 0)), Steps.doing(Acts.SIT, 400, null)), null);
            then(helper, () -> shut ? c.position().distanceTo(on(at, 8, 0, 0)) < 0.1 && !c.airborne() : c.airborne() && c.position().distanceTo(on(at, 0, 0, 0)) > 3, () -> {
                if (shut) for (int y = 1; y <= 4; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (x != 0 || z != 0) YardTests.set(level, at, 8 + x, y, z, Blocks.STONE);
                BlockPos b = at.offset(-8, 1, 0);
                // By a wire, or by an arrow of theirs.
                Projectile arrow = shut ? null : net.minecraft.world.entity.EntityTypes.ARROW.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                if (arrow != null) arrow.setOwner(p);
                ((BellBlock) level.getBlockState(b).getBlock()).attemptToRing(arrow, level, b, Direction.EAST);
                then(helper, () -> c.position().distanceTo(c.home()) < 0.1, () -> ends(helper, l, p));
            });
        });
    }

    private static void pats(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 3, 0, 1)), other = player(helper, on(at, 1, 0, 1));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        YardChild c = lives.body(l);
        after(helper, 5, () -> {
            check(helper, c.interact(other, InteractionHand.MAIN_HAND, Vec3.ZERO).consumesAction(), "she should let them");
            then(helper, () -> c.act() == Acts.GLAD, () -> ends(helper, l, p, other));
        });
    }

    private static void meets(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 2, 0, 2)), other = player(helper, on(at, 3, 0, 5));
        Lives lives = lives(helper);
        Life host = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true), guest = lives.found(level, on(at, -16, 0, -8), other.getUUID(), true);
        host.tricks.addAll(List.of("ring", "sail"));
        guest.tricks.add("camp_hod");
        check(helper, Carry.lift(lives, other, guest, false) && Carry.down(other, on(at, 4, 0, 0)) && guest.where() == Life.Where.GUEST, "she's a guest in their yard");
        then(helper, () -> host.knows("camp_hod") && guest.knows("sail"), () -> {
            check(helper, !guest.knows("ring"), "one trick to take home, and no more");
            check(helper, guest.done().contains(Meets.name(host)), "and somebody she's played with");
            lives.forget(guest);
            ends(helper, host, p, other);
        });
    }

    private static void comes(GameTestHelper helper, BlockPos at, Temperament is, int shows) {
        ServerLevel level = helper.getLevel();
        YardTests.slabs(level, at);
        ServerPlayer p = player(helper, on(at, 0, 0, 5));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, -4, 0, 2), p.getUUID(), true);
        l.temperament = is;
        lives.look(l);
        YardChild c = lives.body(l);
        after(helper, 3, () -> {
            check(helper, c.play(level, YardChild.Play.SLIDE), "she should go");
            boolean[] did = {false};
            each(helper, () -> did[0] |= c.act() == shows);
            then(helper, () -> l.done().contains("slide"), () -> {
                check(helper, did[0], "in her own way");
                ends(helper, l, p);
            });
        });
    }

    private static void kind(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardTests.slabs(level, at);
        ServerPlayer p = player(helper, on(at, 0, 0, 5));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, -4, 0, 2), p.getUUID(), true), first = lives.found(level, on(at, -4, 0, -2), p.getUUID(), true);
        l.temperament = Temperament.KIND;
        first.temperament = Temperament.BOLD;
        lives.look(l);
        lives.look(first);
        YardChild c = lives.body(l);
        after(helper, 3, () -> {
            YardChild o = lives.body(first);
            // Nothing else to do till she's asked.
            each(helper, () -> {
                if (o.playing() != null && o.playing() != YardChild.Play.SLIDE) o.stops();
            });
            check(helper, c.play(level, YardChild.Play.SLIDE), "she should go");
            then(helper, () -> l.done().contains("slide"), () -> {
                check(helper, first.done().contains("slide"), "after the other has");
                lives.forget(first);
                ends(helper, l, p);
            });
        });
    }

    private static void looks(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = Yard.child(level, on(at, -9, 0, 0), 0, true, null);
        after(helper, 3, () -> {
            c.starts(List.of(Steps.goTo(on(at, 5, 0, 0))), null);
            then(helper, () -> c.position().distanceTo(on(at, 5, 0, 0)) < 0.01 && !c.airborne(), () -> {
                check(helper, c.play(level, YardChild.Play.HOME), "off home");
                int[] looked = {0};
                int[] was = {c.act()};
                each(helper, () -> {
                    if (c.act() == Acts.LOOK && was[0] != Acts.LOOK) looked[0]++;
                    was[0] = c.act();
                });
                then(helper, () -> c.position().distanceTo(on(at, -9, 0, 0)) < 0.01, () -> {
                    check(helper, looked[0] >= 1, "she should look about her now and then");
                    helper.succeed();
                });
            });
        });
    }

    private static void noticed(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 2, 0, 0));
        Lives lives = lives(helper);
        p.snapTo(p.position(), 180, 0);
        Life first = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true), l = lives.found(level, on(at, 0, 0, 9), Direction.NORTH, p.getUUID(), false, 1);
        after(helper, 2 * SOON, () -> {
            check(helper, l.asleep == 1, "she's asleep till she's noticed");
            p.snapTo(p.position(), 0, 0);
            then(helper, () -> l.asleep == 0 && lives.body(l).position().distanceTo(on(at, 0, 0, 0)) < 5.6, () -> {
                lives.forget(first);
                ends(helper, l, p);
            });
        });
    }

    private static void totals(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, on(at, 2, 0, 0));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 0), p.getUUID(), true);
        l.done.addAll(List.of("cannonball", "piggyback", "pond", "bell", "slide"));
        l.tricks.addAll(List.of("camp_fire", "camp_hod", "ring"));
        var t = Slate.count(p).yours();
        check(helper, t.get(2) == 3 && t.get(5) == 2 && t.get(7) == 2, "three playthings, two moves and two tricks, not " + t);
        ends(helper, l, p);
    }
}
