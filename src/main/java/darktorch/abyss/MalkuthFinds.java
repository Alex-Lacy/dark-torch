package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** What lies about in the four quarters of Malkuth, eight things to each, and the few buildings that stand by themselves. Somebody lived here. */
final class MalkuthFinds {
    private MalkuthFinds() {}

    private static final String BRICK = "kingdomstone_bricks|kingdomstone_bricks|cracked_kingdomstone_bricks", FLAG = "polished_kingdomstone", SLAB = "kingdomstone_brick_slab", STAIR = "kingdomstone_brick_stairs", WALL = "kingdomstone_brick_wall";

    static void all() {
        plains();
        desert();
        fen();
        highland();
        works();
    }

    private static void plains() {
        // A field half ploughed, and the plough where the furrow stops.
        whole("malkuth_plough", k -> {
            for (int x = -5; x <= 1; x += 2) k.box(x, 0, -6, x, 0, x == 1 ? 0 : 6, "coarse_dirt").box(x + 1, 1, -6, x + 1, 1, x == 1 ? 0 : 6, "|dead_bush|edom_thorn||");
            k.loose(1, 1.7, 2, "olive_log", 0, 62, 0, 0.35, 2.6, 0.35).loose(0.6, 1.9, 3.4, "olive_planks", 0, 28, 0, 0.18, 0.18, 2.6).loose(1.4, 1.9, 3.4, "olive_planks", 0, 28, 0, 0.18, 0.18, 2.6).loose(1, 1.15, 1, "iron_block", 0, 40, 0, 0.3, 0.8, 0.2);
        });
        whole("malkuth_scarecrow", k -> k.col(0, 0, 1, 2, "olive_fence").stand(0, 2, 0.1, 180 * k.look, true, "carved_pumpkin", "leather_chestplate").loose(0, 3.4, 0, "olive_planks", 0, 0, 0, 2.2, 0.16, 0.16)
                .strew(6, 0.3, "edom_nettle|edom_thorn").show(1.6, 1.05, 1.2, "leather_boots", 40, 90, 0, 0.6));
        whole("malkuth_door", k -> k.box(-1, 0, -2, 1, 0, 3, FLAG).box(-1, 1, 0, -1, 3, 0, "olive_log").box(1, 1, 0, 1, 3, 0, "olive_log").box(-1, 4, 0, 1, 4, 0, "olive_log[axis=x]").set(0, 1, 0, "oak_door[half=lower,facing=south]").set(0, 2, 0, "oak_door[half=upper,facing=south]")
                .set(0, 3, 0, "olive_slab[type=top]").box(-6, 1, -5, -6, 1, 1, "|" + SLAB + "|" + BRICK).box(-5, 1, -6, 5, 1, -6, "|" + SLAB + "|" + BRICK).box(6, 1, -4, 6, 1, 0, "|" + SLAB + "|" + BRICK));
        add("malkuth_mound", k -> {
            k.ball(0, 0, -1, 6.4, 4.2, 6.4, "black_earth").box(-1, 1, 1, 1, 2, 6, "air").box(-2, 1, 4, -2, 2, 5, BRICK).box(2, 1, 4, 2, 2, 5, BRICK).box(-2, 3, 4, 2, 3, 5, FLAG).box(-1, 1, -2, 1, 2, 0, "air").box(-1, 0, -2, 1, 0, 6, FLAG);
            k.set(0, 1, -2, FLAG).show(0, 2.06, -2, "skeleton_skull", 180, 0, 0, 0.9).chest(-1, 1, -1, Direction.SOUTH);
        });
        add("malkuth_stones", k -> {
            for (int n = 0; n < 7; n++) {
                int h = 2 + (int) (k.roll(20 + n) * 4);
                k.col(-6 + n * 2, n % 2, 1, h, "kingdomstone").set(-6 + n * 2, n % 2, h + 1 > 5 ? h : h + 1, "" + "kingdomstone_slab");
            }
        });
        whole("malkuth_charcoal", k -> k.disc(0, 0, 4.5, 0, "coarse_dirt|black_earth|gravel").ball(0, 0, 0, 2.6, 3, 2.6, "coal_block|coarse_dirt|black_earth").col(0, 0, 3, 3, "campfire[lit=false]").set(4, 1, 1, "olive_log[axis=z]").set(4, 1, 2, "olive_log[axis=z]").set(4, 2, 2, "olive_log[axis=z]").barrel(-4, 1, 1)
                .show(3.2, 1.1, -1, "iron_axe", 30, 90, 0, 0.9));
        whole("malkuth_bone_cart", k -> {
            k.box(-1, 2, -2, 1, 2, 2, "olive_slab[type=top]").box(-1, 3, -2, -1, 3, 2, "olive_fence").box(1, 3, -2, 1, 3, 2, "olive_fence").box(0, 3, -2, 0, 3, 1, "bone_block[axis=z]|bone_block[axis=x]");
            for (int s = -1; s <= 1; s += 2) k.loose(1.75 * s, 1.95, 0, "olive_planks", 0, 0, 0, 0.2, 1.7, 0.45).loose(1.75 * s, 1.95, 0, "olive_planks", 0, 0, 0, 0.2, 0.45, 1.7);
            k.loose(-0.6, 1.7, 4, "olive_planks", 0, 12, 0, 0.18, 0.18, 3).loose(0.6, 1.7, 4, "olive_planks", 0, 12, 0, 0.18, 0.18, 3).show(2.6, 1.1, 2, "bone", 70, 90, 0, 0.8).show(-2.4, 1.1, -1.5, "bone", 20, 90, 0, 0.8);
        });
        whole("malkuth_dead_orchard", k -> {
            for (int x = -6; x <= 6; x += 4) for (int z = -5; z <= 5; z += 5) {
                int h = 2 + (int) (k.roll(30 + x * 3 + z) * 3);
                k.col(x, z, 1, h, "olive_log").set(x + 1, h, z, "|olive_log[axis=x]").set(x, h, z - 1, "|olive_log[axis=z]").set(x - 1, h - 1, z, "|olive_log[axis=x]|olive_fence");
            }
            k.set(1, 1, 2, "composter").show(1.5, 1.1, 3.4, "apple", 0, 90, 0, 0.5);
        });
    }

    private static void desert() {
        // Whatever number was on it has been cut away.
        whole("malkuth_milestone", k -> k.box(-1, 0, -1, 1, 0, 1, "russet_sand").box(0, 1, 0, 0, 2, 0, "chiseled_kingdomstone").set(0, 3, 0, SLAB).sign(0, 2, 1, "oak_wall_sign[facing=south]", "milestone", 2));
        add("malkuth_machine", k -> {
            // Too old for anybody to say what it did.
            k.box(-4, 1, -2, 4, 3, 2, "weathered_copper|oxidized_copper|exposed_copper|polished_blackstone").box(-3, 2, -1, 3, 2, 1, "air").disc(-2, 0, 2.2, 4, "cut_copper|oxidized_cut_copper").col(2, 0, 4, 8, "polished_blackstone|weathered_copper").col(3, 1, 4, 6, "lightning_rod");
            for (int z = -3; z <= 3; z += 6) k.ring(0, z, 0, 0.6, 2, "polished_blackstone").loose(-2, 2, z, "polished_blackstone", 0, 0, 20, 3.4, 0.4, 0.5).loose(-2, 2, z, "polished_blackstone", 0, 0, 110, 3.4, 0.4, 0.5).loose(2.5, 2, z, "polished_blackstone", 0, 0, 50, 3.4, 0.4, 0.5).loose(2.5, 2, z, "polished_blackstone", 0, 0, 140, 3.4, 0.4, 0.5);
            k.strew(7, 0.05, "copper_grate|iron_bars|" + "gravel");
        });
        whole("malkuth_dry_well", k -> {
            for (int y = -7; y <= 1; y++) k.ring(0, 0, 1.2, 2.2, y, y == 1 ? SLAB : BRICK).disc(0, 0, 1.2, y, y == -7 ? "russet_sand" : "air");
            k.col(-2, 0, 1, 3, "olive_fence").col(2, 0, 1, 3, "olive_fence").box(-2, 4, 0, 2, 4, 0, "olive_slab").box(0, 0, 0, 0, 3, 0, "iron_chain").show(0.4, -5.9, 0.3, "bucket", 30, 90, 0, 0.7).show(-0.5, -5.9, -0.4, "skeleton_skull", 0, 0, 80, 0.7).barrel(3, 1, 2);
        });
        whole("malkuth_egg", k -> k.ring(0, 0, 1.6, 2.6, 1, "russet_sand").loose(0, 1.6, 0, "bone_block", 0, 8, 6, 0.9, 1.2, 0.9).loose(0.9, 1.4, 0.7, "bone_block", 30, 20, 60, 0.8, 1, 0.8).set(-1, 1, -1, "russet_bone_grass").set(1, 1, -1, "russet_bone_grass").show(-1, 1.06, 1, "feather", 50, 90, 0, 0.9));
        whole("malkuth_packs", k -> {
            // A line of beasts lay down here in their harness.
            for (int n = 0; n < 3; n++) {
                int x = -5 + n * 5, z = n % 2;
                for (int j = 0; j < 4; j++) k.set(x, 1, z - 2 + j, "bone_block[axis=z]").set(x + 1, 1, z - 2 + j, j % 2 == 0 ? WALL : "").set(x - 1, 1, z - 2 + j, j % 2 == 0 ? WALL : "");
                k.show(x, 1.5, z + 2.6, "skeleton_skull", 180, 0, 0, 1.2).set(x, 2, z - 1, "brown_carpet").set(x + 2, 1, z + 1, n == 1 ? "" : "hay_block");
            }
            k.barrel(2, 1, 1);
        });
        whole("malkuth_wind_arch", k -> {
            k.box(-6, 1, -1, -4, 6, 1, "russet_rock").box(4, 1, -1, 6, 6, 1, "russet_rock").box(-5, 6, -1, 5, 8, 1, "russet_rock").box(-3, 6, -1, 3, 6, 1, "air").box(-1, 7, -1, 1, 7, 1, "").box(-6, 1, -1, -6, 2, 1, "|russet_rock").box(6, 6, -1, 6, 8, 1, "|air").box(-6, 7, -1, -6, 8, 1, "air");
            k.strew(6, 0.05, "russet_bone_grass");
        });
        whole("malkuth_dry_boat", k -> {
            k.box(-1, 1, -4, 1, 1, 3, "olive_planks").set(0, 1, -5, "olive_planks").set(0, 2, -5, "olive_fence");
            for (int s = -1; s <= 1; s += 2) k.box(2 * s, 2, -3, 2 * s, 2, 3, "olive_planks|olive_planks|").set(s, 2, -4, "olive_planks").set(2 * s, 1, 0, "olive_stairs[half=top,facing=" + (s < 0 ? "east" : "west") + "]");
            k.box(-1, 2, 4, 1, 2, 4, "olive_planks").col(0, 0, 2, 7, "olive_log").loose(1.6, 6, 0, "white_wool", 0, 0, 14, 2.6, 2.2, 0.08).chest(0, 2, 2, Direction.NORTH);
        });
        whole("malkuth_signpost", k -> {
            k.col(0, 0, 1, 4, "olive_fence");
            // All four arms point the same way.
            for (int n = 0; n < 4; n++) k.loose(0.95, 2.4 + n * 0.62, 0, "olive_planks", 0, 0, 0, 1.9, 0.42, 0.14);
            k.show(-1.1, 1.05, 0.8, "stick", 20, 90, 0, 1);
        });
    }

    private static void fen() {
        whole("malkuth_causeway", k -> {
            for (int z = -8; z <= 8; z++) k.box(-1, 0, z, 1, 0, z, Math.abs(z) == 3 ? "" : "|olive_log[axis=x]|olive_log[axis=x]|olive_log[axis=x]").set(z % 4 == 0 ? 2 : -9, 1, z, z % 4 == 0 ? "olive_fence" : "");
            k.set(2, 2, 4, "spent_torch");
        });
        whole("malkuth_lamp_post", k -> k.disc(0, 0, 1.4, 0, FLAG).col(0, 0, 1, 5, "olive_fence").set(1, 5, 0, "olive_fence").set(1, 4, 0, "iron_bars").set(0, 6, 0, SLAB).show(0.8, 1.05, 1, "glass", 15, 40, 20, 0.6).show(1.3, 1.05, 0.2, "flint_and_steel", 60, 90, 0, 0.6));
        whole("malkuth_snakeskin", k -> {
            // As long as a house, and as empty.
            for (int n = 0; n < 17; n++) {
                double z = -8 + n, x = Math.sin(n * 0.55) * 2.6, turn = Math.toDegrees(Math.atan(Math.cos(n * 0.55) * 1.43)), wide = 1.7 * Math.sin((n + 1.5) / 18.5 * Math.PI) + 0.25;
                k.loose(x, 1.08 + wide * 0.18, z, n % 2 == 0 ? "bone_block" : "calcite", -turn, 0, 0, wide, wide * 0.36, 1.25);
            }
            k.loose(Math.sin(9.35) * 2.6, 1.3, 9.1, "bone_block", 0, 0, 0, 1.2, 0.5, 1.4);
        });
        add("malkuth_seep", k -> k.disc(0, 0, 3.4, 0, "pitch").patch(1, 1, 5, 0, "fen_mud|pitch|fen_mud").set(0, 0, 0, "burning_pitch").set(-1, 0, 1, "burning_pitch").set(-3, 1, -2, "campfire[lit=false]").col(3, -3, 1, 2, "olive_fence").show(-2.4, 1.1, 2.6, "bucket", 40, 90, 0, 0.7));
        whole("malkuth_shoe", k -> k.disc(0, 0, 1.3, 1, "olive_log[axis=x]").set(0, 2, 0, "").show(0, 2.06, 0, "leather_boots", 200, 90, 0, 0.45).col(-3, 1, 1, 2, "fen_reeds").strew(6, 0.25, "fen_reeds|"));
        whole("malkuth_steps", k -> {
            k.disc(0, 0, 6.6, 0, "water").disc(0, 0, 6.6, -1, "fen_mud");
            for (int n = -3; n <= 3; n++) k.set(n * 2, 0, (int) Math.round(Math.sin(n) * 1.6), "polished_kingdomstone").set(n * 2, -1, (int) Math.round(Math.sin(n) * 1.6), "kingdomstone");
            k.set(0, 1, 3, "").show(0, 0.95, 3.6, "lily_pad", 0, 90, 0, 1);
        });
        add("malkuth_drowned_tree", k -> {
            k.bar(-6, 1, 2, 5, 3, -2, 1.1, "olive_log[axis=x]").bar(4, 3, -2, 7, 7, -5, 0.6, "olive_log").bar(3, 2, -1, 6, 4, 3, 0.6, "olive_log[axis=x]").set(-7, 1, 3, "olive_log").set(-7, 2, 1, "olive_log").set(-7, 0, 2, "fen_mud").strew(7, 0.12, "fen_reeds|");
        });
        whole("malkuth_eel_traps", k -> {
            for (int n = 0; n < 4; n++) k.set(-4 + n * 3, 1, n % 2, "olive_fence").set(-4 + n * 3, 2, n % 2, n == 2 ? "" : "composter");
            k.barrel(4, 1, 3).show(-1, 1.06, 2.4, "cod", 40, 90, 0, 0.8).show(0.4, 1.06, 2.9, "cod", 90, 90, 0, 0.8);
        });
    }

    private static void highland() {
        add("malkuth_cairn", k -> k.disc(0, 0, 2.6, 1, "citrine_rock").disc(0, 0, 1.7, 2, "citrine_rock").disc(0, 0, 1.2, 3, "citrine_rock").col(0, 0, 4, 5, "citrine_rock").set(0, 6, 0, SLAB).set(2, 1, 2, "citrine_rock").show(1.4, 2.6, 1.4, "feather", 40, 60, 0, 0.8));
        whole("malkuth_den", k -> {
            // Something shiny has been carried home.
            k.ball(0, 0, -2, 5.4, 4, 4.6, "citrine_rock").box(-1, 1, -3, 1, 1, 3, "air").box(0, 2, -2, 0, 2, 3, "air").box(-2, 1, -4, 2, 2, -2, "air").strew(6, 0.05, "bone_block[axis=x]|");
            k.show(0, 1.08, -3, "gold_nugget", 0, 90, 0, 0.6).show(1.2, 1.08, -2.4, "golden_helmet", 40, 70, 0, 0.7).show(-1, 1.08, -2.2, "bone", 10, 90, 0, 0.8).chest(1, 1, -4, Direction.SOUTH);
        });
        whole("malkuth_small_throne", k -> k.disc(0, 0, 1.8, 0, FLAG).set(0, 1, 0, "polished_kingdomstone_stairs[facing=north]").box(-1, 1, 0, -1, 1, 0, SLAB).box(1, 1, 0, 1, 1, 0, SLAB).box(0, 1, -1, 0, 3, -1, FLAG).set(0, 4, -1, SLAB).set(0, 1, 2, "white_carpet"));
        whole("malkuth_last_stand", k -> {
            // They set a torch down, and another, and the ring got smaller.
            for (int n = 0; n < 18; n++) k.set((int) Math.round(Math.cos(n * Math.PI / 9) * 5.4), 1, (int) Math.round(Math.sin(n * Math.PI / 9) * 5.4), "spent_torch");
            for (int n = 0; n < 9; n++) k.set((int) Math.round(Math.cos(n * Math.PI / 4.5) * 2.6), 1, (int) Math.round(Math.sin(n * Math.PI / 4.5) * 2.6), "spent_torch");
            k.set(0, 1, 0, "spent_torch").show(0.7, 1.06, 0.4, "iron_sword", 30, 90, 0, 1).show(-0.8, 1.06, 0.5, "shield", 80, 90, 0, 0.9).show(0, 1.06, -0.9, "skeleton_skull", 200, 0, 30, 0.8).chest(-1, 1, -1, Direction.SOUTH);
        });
        whole("malkuth_set_table", k -> {
            // Laid for one, with the dust on it. There's another like it, a long way from here, that is clean.
            k.box(-1, 1, 0, 1, 1, 0, "olive_fence").box(-1, 2, 0, 1, 2, 0, "light_gray_carpet").set(0, 1, 2, "olive_stairs[facing=south]").show(0, 2.08, 0.1, "bowl", 0, 90, 0, 0.6).show(-0.6, 2.08, 0.1, "iron_shovel", 0, 90, 135, 0.5).set(1, 3, 0, "candle[candles=1]").disc(0, 0, 3.4, 0, FLAG + "|citrine_rock|" + FLAG);
        });
        whole("malkuth_burned_crown", k -> k.disc(0, 0, 2.8, 0, "coal_block|coarse_dirt|gray_concrete_powder").set(0, 1, 0, SLAB).show(0, 1.66, 0, "golden_helmet", 25, 0, 14, 1.1).strew(4, 0.06, "spent_torch"));
        add("malkuth_cell", k -> {
            // One room, one window, and marks on the wall for the days.
            k.box(-3, 1, -3, 3, 4, 3, BRICK).box(-2, 1, -2, 2, 3, 2, "air").box(-3, 5, -3, 3, 5, 3, SLAB).box(0, 1, 3, 0, 2, 3, "air").set(3, 2, 0, "iron_bars").box(-2, 0, -2, 2, 0, 2, FLAG).box(-2, 1, -2, -2, 1, -1, "white_carpet").set(2, 1, -2, "lectern[facing=west]").set(2, 1, 2, "candle[candles=4]").set(-3, 2, 0, "chiseled_kingdomstone").set(-3, 2, 1, "chiseled_kingdomstone");
            k.barrel(-2, 1, 2);
        });
        add("malkuth_beacon", k -> k.box(-2, 1, -2, 2, 2, 2, BRICK).box(-1, 3, -1, 1, 4, 1, BRICK).box(-2, 3, -2, 2, 3, 2, "").set(0, 5, 0, "campfire[lit=false]").set(-1, 5, -1, WALL).set(1, 5, -1, WALL).set(-1, 5, 1, WALL).set(1, 5, 1, WALL).set(0, 1, 3, STAIR + "[facing=north]").set(0, 2, 2, STAIR + "[facing=north]").set(0, 3, 2, SLAB).set(0, 3, 1, STAIR + "[facing=north]").set(4, 1, 0, "olive_log[axis=z]").set(4, 1, 1, "olive_log[axis=z]"));
    }

    private static void works() {
        // Four long rooms round a yard, one gate, and a trough. The stalls are all on the inside.
        add("malkuth_caravanserai", k -> {
            k.box(-15, 0, -13, 15, 0, 13, FLAG + "|russet_sand|" + FLAG + "|" + BRICK).box(-15, 1, -13, 15, 6, 13, BRICK).box(-14, 1, -12, 14, 6, 12, "air").box(-9, 1, -7, 9, 5, 7, BRICK).box(-8, 1, -6, 8, 6, 6, "air");
            for (int x = -7; x <= 7; x += 7) for (int s = -1; s <= 1; s += 2) k.box(x - 1, 1, 7 * s, x + 1, 3, 7 * s, "air").set(x, 4, 7 * s, "air");
            for (int z = -3; z <= 3; z += 6) for (int s = -1; s <= 1; s += 2) k.box(9 * s, 1, z - 1, 9 * s, 3, z + 1, "air").set(9 * s, 4, z, "air");
            k.box(-14, 6, -12, 14, 6, -8, "olive_planks|olive_planks|olive_planks|").box(-14, 6, 8, 14, 6, 12, "olive_planks|olive_planks|olive_planks|").box(-14, 6, -7, -10, 6, 7, "olive_planks|olive_planks|olive_planks|").box(10, 6, -7, 14, 6, 7, "olive_planks|olive_planks|olive_planks|");
            for (int x = -10; x <= 10; x += 5) k.box(x, 1, -12, x, 4, -10, BRICK);
            // The gate, taller than the rest, big enough for a loaded beast.
            k.box(-4, 1, 11, 4, 10, 14, BRICK).box(-2, 1, 7, 2, 6, 14, "air").set(0, 7, 14, "chiseled_kingdomstone").box(-4, 11, 11, 4, 11, 14, SLAB + "|").box(-2, 1, 8, 2, 5, 10, "air");
            k.box(-2, 1, -1, 2, 1, 1, "polished_kingdomstone").box(-1, 1, 0, 1, 1, 0, "water_cauldron[level=1]|cauldron").col(6, 0, 1, 3, "olive_fence").set(5, 1, -4, "hay_block").set(6, 1, -4, "hay_block").set(5, 2, -4, "|hay_block").show(-4, 1.06, 3, "lead", 40, 90, 0, 0.8).show(3, 1.06, 4, "saddle", 10, 90, 0, 0.9);
            k.set(-12, 1, -10, "campfire[lit=false]").set(-13, 1, -8, "brown_carpet").set(-12, 1, -8, "brown_carpet").barrel(-14, 1, -12).chest(13, 1, -11, Direction.WEST, "malkuth_town").barrel(13, 1, 11);
        });
        // Up on legs out of the wet, with the ladder pulled half up.
        add("malkuth_stilt_house", k -> {
            for (int x = -4; x <= 4; x += 4) for (int z = -3; z <= 3; z += 3) k.col(x, z, -2, 4, "olive_log");
            k.box(-6, 5, -5, 6, 5, 5, "olive_planks").box(-4, 6, -3, 4, 8, 3, "olive_planks").box(-3, 6, -2, 3, 8, 2, "air").box(4, 6, 0, 4, 7, 0, "air").set(-4, 7, 0, "air").box(-6, 6, -5, 6, 6, -5, "olive_fence").box(-6, 6, 5, 6, 6, 5, "olive_fence").box(-6, 6, -4, -6, 6, 4, "olive_fence").box(6, 6, -4, 6, 6, 4, "olive_fence").set(6, 6, 2, "air");
            for (int j = 0; j < 4; j++) k.box(-5, 9 + j, -4 + j, 5, 9 + j, -4 + j, "olive_stairs[facing=south]").box(-5, 9 + j, 4 - j, 5, 9 + j, 4 - j, "olive_stairs[facing=north]");
            k.box(-5, 13, 0, 5, 13, 0, "olive_slab").box(-4, 9, -2, -4, 11, 2, "olive_planks").box(4, 9, -2, 4, 11, 2, "olive_planks").box(7, 3, 2, 7, 5, 2, "ladder[facing=east]");
            k.set(-3, 6, -2, "crafting_table").set(-3, 6, 2, "brown_carpet").set(-2, 6, 2, "brown_carpet").set(3, 6, -2, "candle[candles=2]").chest(-1, 6, -2, Direction.SOUTH).barrel(-3, 6, 0).show(1.2, 6.06, 1, "fishing_rod", 40, 90, 0, 0.9);
        });
        // Where the grain was beaten, and the mill beside it that ground it.
        add("malkuth_threshing_floor", k -> {
            k.disc(-3, 1, 7.4, 0, FLAG).ring(-3, 1, 6.8, 7.6, 1, SLAB + "|" + SLAB + "|").loose(-3, 1.7, 1, "kingdomstone", 25, 0, 0, 1.4, 1.4, 2.4).loose(-1.2, 1.8, 2.2, "olive_planks", 115, 0, 0, 0.2, 0.2, 3).set(-7, 1, 3, "hay_block").set(-7, 1, 4, "hay_block").set(-6, 1, 4, "|hay_block");
            k.box(6, 1, -8, 12, 5, -2, BRICK).box(7, 1, -7, 11, 5, -3, "air").box(6, 1, -5, 6, 2, -5, "air").box(7, 0, -7, 11, 0, -3, FLAG).box(8, 1, -6, 10, 1, -4, "polished_kingdomstone").set(9, 2, -5, "grindstone[face=floor,facing=north]");
            Works.roof(k, 6, -8, 12, -2, 6, "olive_stairs", "olive_planks", "olive_planks");
            k.barrel(11, 1, -7).barrel(11, 1, -3);
        });
        // Somebody watched the pass from here until there was nobody left to tell.
        whole("malkuth_wind_fort", k -> {
            k.box(-9, 1, -7, 9, 5, 7, BRICK).box(-8, 1, -6, 8, 5, 6, "air").box(-9, 0, -7, 9, 0, 7, FLAG);
            for (int x = -9; x <= 9; x += 2) k.set(x, 6, -7, WALL).set(x, 6, 7, WALL);
            k.box(-2, 1, 7, 2, 4, 7, "air").box(4, 1, -6, 8, 13, -2, BRICK).box(5, 1, -5, 7, 13, -3, "air").box(5, 1, -2, 6, 2, -2, "air");
            k.box(5, 1, -5, 5, 12, -5, "ladder[facing=south]").box(4, 13, -6, 8, 13, -2, "olive_planks").set(5, 13, -5, "ladder[facing=south]").box(4, 14, -6, 8, 14, -6, WALL).box(4, 14, -2, 8, 14, -2, WALL).box(8, 14, -5, 8, 14, -3, WALL).box(4, 14, -5, 4, 14, -3, WALL).set(7, 14, -3, "campfire[lit=false]");
            k.box(-8, 1, -6, -4, 1, -6, "olive_slab").set(-8, 1, 0, "campfire[lit=false]").box(-8, 1, 3, -8, 1, 4, "red_carpet").box(-6, 1, 3, -6, 1, 4, "red_carpet").chest(7, 14, -5, Direction.SOUTH, "malkuth_tower").barrel(-8, 1, -4);
        });
        // The only sweet water in the lower Abyss.
        whole("malkuth_sweet_well", k -> {
            k.disc(0, 0, 6.6, 0, FLAG + "|" + BRICK);
            for (int y = -5; y <= 1; y++) k.ring(0, 0, 2.3, 3.4, y, y == 1 ? "clean_marble_trim" : "clean_marble").disc(0, 0, 2.3, y, y == -5 ? "clean_marble" : y <= 0 ? "water" : "air");
            for (int[] at : new int[][] {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}}) k.col(at[0], at[1], 1, 4, "clean_marble").set(at[0], 5, at[1], "clean_marble_trim");
            k.box(-4, 5, -4, 4, 5, -4, "olive_log[axis=x]|olive_log[axis=x]|").box(-4, 5, 4, 4, 5, 4, "olive_log[axis=x]|olive_log[axis=x]|").strew(7, 0.1, "short_grass|white_tulip|").show(2.9, 2.06, 0, "glass_bottle", 30, 90, 0, 0.6);
        });
    }
}
