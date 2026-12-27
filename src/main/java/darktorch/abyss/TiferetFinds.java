package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** Tiferet's small finds: what the masons left on the open floor, what the hunters left in the lit country's groves, and at the dead fords, what is left of Jacob's road. */
final class TiferetFinds {
    private TiferetFinds() {}

    private static final String STONE = "bethel_stone", BRICK = "bethel_bricks", POLISHED = "polished_bethel_stone", LOG = "heartwood_log", BARE = "stripped_heartwood_log", WOOD = "heartwood_planks", LEAF = "heartwood_leaves",
            MUD = "mud|packed_mud|mud", TURF = "sun_moss|grass_block|sun_moss";

    /** One box of a figure that's turned about its own middle: {@code x} is to its left, {@code z} is out in front of it. */
    private record Figure(Kit k, double x, double y, double z, double yaw, double size) {
        Figure box(double bx, double by, double bz, double w, double h, double d, double pitch, double roll, String of) {
            double c = Math.cos(Math.toRadians(yaw)), s = Math.sin(Math.toRadians(yaw));
            k.loose(x + (bx * c - bz * s) * size, y + by * size, z + (bx * s + bz * c) * size, of, yaw, pitch, roll, w * size, h * size, d * size);
            return this;
        }
    }

    /** A robed angel in stone with its wings shut, 2.4 high for a size of 1, facing south for a yaw of 0. {@code arm} is how far its right arm is lifted, in degrees. */
    private static void statue(Kit k, double x, double y, double z, double yaw, double size, String robe, boolean head, double arm) {
        String skin = robe.equals(STONE) ? "smooth_sandstone" : robe, trim = robe.equals(STONE) ? "gilded_tiles" : robe;
        Figure f = new Figure(k, x, y, z, yaw, size);
        // The robe: wide at the hem, in folds, and drawn in at a girdle.
        f.box(0, 0.14, 0, 0.86, 0.28, 0.66, 0, 0, robe).box(0, 0.5, 0, 0.72, 0.5, 0.54, 0, 0, robe).box(0, 0.94, 0, 0.6, 0.44, 0.42, 0, 0, robe).box(0, 1.18, 0, 0.62, 0.08, 0.44, 0, 0, trim);
        for (int j = -2; j <= 2; j++) f.box(j * 0.15, 0.6, 0.27 - Math.abs(j) * 0.02, 0.06, 0.98, 0.09, -5, 0, skin);
        f.box(0, 1.46, 0, 0.62, 0.5, 0.38, 0, 0, robe).box(0, 1.52, 0.18, 0.2, 0.42, 0.06, 0, 0, skin).box(0, 1.72, 0, 0.76, 0.14, 0.36, 0, 0, robe);
        for (int side = -1; side <= 1; side += 2) {
            double lift = side < 0 ? arm : 12, up = Math.toRadians(lift), sx = side * 0.4;
            f.box(sx, 1.68 - Math.cos(up) * 0.22, Math.sin(up) * 0.22, 0.24, 0.5, 0.26, -lift, 0, robe).box(sx, 1.68 - Math.cos(up) * 0.56, Math.sin(up) * 0.56, 0.16, 0.36, 0.17, -lift, 0, skin);
            for (int q = 0; q < 4; q++) f.box(side * (0.16 + q * 0.11), 1.28 - q * 0.05 + (q == 3 ? 0.12 : 0), -0.27 - q * 0.03, 0.13, 1.5 - q * 0.24, 0.07, 5, -side * (3 + q * 4), q % 2 == 0 ? skin : robe);
        }
        if (head) f.box(0, 1.86, 0, 0.18, 0.14, 0.18, 0, 0, skin).box(0, 2.1, 0.02, 0.34, 0.38, 0.34, 8, 0, skin).box(0, 2.18, -0.05, 0.4, 0.34, 0.34, 8, 0, robe).box(0, 2.31, 0.02, 0.4, 0.06, 0.42, 8, 0, trim);
    }

    /** An oak of the groves: how high its trunk is, and how wide its leaves. */
    private static void oak(Kit k, int x, int z, int high, double wide) {
        k.ball(x, high + 1, z, wide, wide * 0.62, wide, LEAF + "|" + LEAF + "|" + LEAF + "|").col(x, z, 0, high, LOG + "[axis=y]").set(x + 1, 1, z, LOG + "[axis=x]|").set(x, 1, z - 1, LOG + "[axis=z]|");
    }

    /** The prints of somebody lame, going off to the north. */
    private static void prints(Kit k, double x, double z, int n) {
        for (int j = 0; j < n; j++) {
            boolean left = j % 2 == 0;
            // The lame foot is dragged after the good one.
            k.loose(x + (left ? -0.22 : 0.22), 1.016, z - j * 0.62 + (left ? 0.3 : 0), "brown_concrete", left ? 24 : 0, 0, 0, 0.2, 0.03, left ? 0.95 : 0.4);
        }
    }

    static void all() {
        marble();
        groves();
        fords();
        whole("tiferet_arch", k -> k.arch(BRICK, "chiseled_bethel_stone", "bethel_brick_stairs").strew(7, 0.25, "short_grass|poppy"));
        whole("tiferet_waymark", k -> k.waymark(POLISHED, "bethel_pillar[axis=y]", "gilded_tiles", WOOD).set(0, 9, 0, "lantern"));
        whole("tiferet_rest", k -> k.rest(BARE, "yellow_wool"));
        whole("tiferet_fallen_pillar", k -> k.fallen("bethel_pillar", "chiseled_bethel_stone"));
    }

    // ---- The open floor: the Marble ----

    private static void marble() {
        whole("tiferet_no_face", k -> {
            k.disc(0, 0, 2.6, 0, POLISHED).box(-1, 1, -1, 1, 1, 1, "chiseled_bethel_stone");
            statue(k, 0, 2, 0, 0, 1.4, STONE, true, 10);
            // Everything is finished but the face, which is still a block.
            k.loose(0, 4.95, 0.1, STONE, 9, 0, 0, 0.76, 0.8, 0.74).set(2, 1, 1, "scaffolding").set(2, 2, 1, "scaffolding").set(2, 3, 1, "scaffolding").strew(4, 0.25, "stone_button[face=floor]");
        });
        whole("tiferet_mallet", k -> k.disc(0, 0, 3, 0, STONE).box(-1, 1, -1, 1, 2, 1, STONE).set(1, 2, 1, "air").set(-1, 2, 1, "bethel_brick_stairs[facing=north]").loose(0.4, 3.24, 0.1, WOOD, 25, 0, 90, 0.44, 0.8, 0.44).loose(0.1, 3.24, 0.75, BARE, 25, 90, 0, 0.13, 1.1, 0.13)
                .loose(-0.5, 3.4, -0.3, "iron_block", 0, 12, 14, 0.1, 0.9, 0.1).strew(4, 0.2, "stone_button[face=floor]"));
        whole("tiferet_mosaic", k -> {
            k.disc(0, 0, 6, 0, POLISHED);
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
                double d = Math.sqrt(x * x + z * z), a = Math.atan2(z, x);
                if (d > 5.4) continue;
                boolean ray = Math.cos(a * 8) > 0.2;
                k.set(x, 0, z, d < 1.8 ? "gold_block" : d < 4.4 ? ray ? "yellow_terracotta" : "blue_terracotta" : "bethel_bricks");
            }
            k.set(2, 0, 0, "air").set(2, -1, 0, "dirt").set(2, 0, 0, "polished_bethel_stone_slab[type=bottom]");
        });
        whole("tiferet_feet", k -> {
            k.disc(0, 0, 2.6, 0, POLISHED).box(-1, 1, -1, 1, 1, 1, "chiseled_bethel_stone").box(-1, 2, -1, 1, 2, 1, POLISHED);
            for (int side = -1; side <= 1; side += 2) {
                k.loose(side * 0.42, 3.2, 0.1, "smooth_sandstone", side * 8, 0, 0, 0.44, 0.4, 0.8).loose(side * 0.42, 3.62, -0.16, "smooth_sandstone", side * 8, 0, side * 5, 0.36, side < 0 ? 0.9 : 0.5, 0.38);
                for (int t = 0; t < 4; t++) k.loose(side * 0.42 + (t - 1.5) * 0.11, 3.1, 0.6 + (side < 0 ? t : 3 - t) * 0.03, "smooth_sandstone", side * 8, 0, 0, 0.09, 0.2, 0.26);
            }
            // The rest of it is gone, but for the hem of a robe.
            k.loose(0, 3.12, -0.62, STONE, 0, 0, 0, 1.6, 0.24, 0.3).loose(1.5, 1.2, 1.7, STONE, 30, 20, 40, 0.6, 0.5, 0.4).loose(-1.9, 1.15, 1.1, "smooth_sandstone", 70, 0, 12, 0.3, 0.3, 0.8);
        });
        whole("tiferet_turned_away", k -> {
            k.disc(0, 0, 4.4, 0, POLISHED).box(-3, 1, 0, -2, 1, 1, "chiseled_bethel_stone").box(2, 1, 0, 3, 1, 1, "chiseled_bethel_stone");
            statue(k, -2.5, 2, 0.5, 90, 1.2, STONE, true, 4);
            statue(k, 2.5, 2, 0.5, -90, 1.2, STONE, true, 4);
            k.set(0, 1, 0, "short_grass");
        });
        whole("tiferet_gold_vein", k -> k.ball(0, 1, -2, 5, 5, 3, STONE + "|" + STONE + "|" + BRICK).box(-1, 1, -1, 1, 3, 2, "air").bar(-3, 5, -1, 1, 1, -3, 0, "gold_ore").bar(-2, 5, -1, 2, 2, -2, 0, "gold_ore|" + STONE).set(-1, 1, 1, "rail[shape=north_south]").set(-1, 1, 2, "rail[shape=north_south]").box(-1, 0, 0, -1, 0, 3, STONE).set(1, 1, 1, "barrel[facing=up]").barrel(1, 1, 1)
                .loose(0.2, 1.7, -0.5, WOOD, 0, 28, 0, 0.1, 1.5, 0.1).show(0.2, 2.3, -0.8, "iron_pickaxe", 90, 0, 45, 1));
        whole("tiferet_drum_table", k -> k.disc(0, 0, 3.4, 0, POLISHED).box(-1, 1, -1, 1, 1, 1, "bethel_pillar[axis=y]").set(-1, 1, -1, "air").set(1, 1, 1, "air").set(1, 1, -1, "air").set(-1, 1, 1, "air").set(0, 1, 2, "bethel_brick_stairs[facing=south]").set(0, 1, -2, "bethel_brick_stairs[facing=north]").show(0.3, 2.06, 0.2, "bread", 20, 90, 0, 0.7).show(-0.4, 2.06, -0.2, "bowl", 0, 90, 0, 0.6).loose(0.6, 2.2, -0.5, "terracotta", 15, 0, 0, 0.26, 0.4, 0.26).show(0, 2.06, 0.6, "paper", 60, 90, 0, 0.7));
        whole("tiferet_true_sundial", k -> {
            // The only one in the Abyss that tells the time: there's a sun here to tell it by.
            k.disc(0, 0, 5, 0, POLISHED).ring(0, 0, 4.2, 5, 0, "gilded_tiles").disc(0, 0, 0.5, 0, "gold_block");
            for (int j = 0; j < 12; j++) k.loose(Math.cos(j * Math.PI / 6) * 3.6, 1.03, Math.sin(j * Math.PI / 6) * 3.6, "gold_block", j * 30, 0, 0, j % 3 == 0 ? 0.9 : 0.5, 0.06, 0.16);
            k.loose(0, 2.1, -0.6, "gold_block", 0, 40, 0, 0.16, 3, 0.4).loose(0, 1.6, 0.4, "gold_block", 0, 0, 0, 0.1, 1.2, 0.3);
        });
        whole("tiferet_staff_and_shell", k -> k.disc(0, 0, 1.8, 0, STONE).ball(0, 1, 0, 1.4, 1, 1.1, STONE).loose(0.9, 2.2, 0.6, BARE, 20, 14, 8, 0.12, 2.6, 0.12).show(-0.1, 2.1, 0.2, "nautilus_shell", 40, 90, 0, 0.6).loose(0.75, 3.1, 0.85, "terracotta", 20, 14, 8, 0.24, 0.4, 0.24));
        whole("tiferet_fools_gold", k -> {
            k.patch(0, 0, 3.6, 0, STONE + "|gravel");
            for (int j = 0; j < 26; j++) {
                double a = j * 2.4, r = 2 - j * 0.07;
                k.loose(Math.cos(a) * r, 1.1 + j * 0.045, Math.sin(a) * r, j % 5 == 0 ? "raw_iron_block" : "raw_gold_block", j * 47, j * 23, j * 31, 0.36, 0.3, 0.34);
            }
            k.loose(2.6, 1.6, 0.5, "brown_wool", 20, 0, 70, 0.7, 1.1, 0.7);
        });
        whole("tiferet_statues_lantern", k -> {
            k.disc(0, 0, 2.4, 0, POLISHED).box(-1, 1, -1, 1, 1, 1, "chiseled_bethel_stone");
            statue(k, 0, 2, 0, 0, 1.4, STONE, true, 90);
            // A real one, gone out.
            k.loose(-0.56, 3.72, 0.98, "tinted_glass", 0, 0, 0, 0.36, 0.42, 0.36).loose(-0.56, 3.98, 0.98, "black_concrete", 0, 0, 0, 0.44, 0.1, 0.44).loose(-0.56, 4.1, 0.98, "black_concrete", 0, 0, 0, 0.2, 0.2, 0.2).loose(-0.56, 3.48, 0.98, "black_concrete", 0, 0, 0, 0.44, 0.08, 0.44);
        });
        whole("tiferet_level_scales", k -> {
            k.disc(0, 0, 3, 0, POLISHED).set(0, 1, 0, "chiseled_bethel_stone").col(0, 0, 2, 5, "bethel_brick_wall").loose(0, 6.1, 0, "gold_block", 0, 0, 0, 4.6, 0.16, 0.16).loose(0, 6.35, 0, "gold_block", 45, 0, 45, 0.3, 0.3, 0.3);
            for (int side = -1; side <= 1; side += 2) k.loose(side * 2.2, 5.2, 0, "gold_block", 0, 0, side * 14, 0.05, 1.7, 0.05).loose(side * 2.2, 5.2, 0, "gold_block", 0, 0, -side * 14, 0.05, 1.7, 0.05).loose(side * 2.2, 4.3, 0, "gold_block", 0, 0, 0, 1.3, 0.12, 1.3);
            // One feather against one stone, and it's level.
            k.show(-2.2, 4.4, 0, "feather", 30, 90, 0, 0.8).loose(2.2, 4.55, 0, STONE, 30, 0, 0, 0.42, 0.36, 0.4);
        });
    }

    // ---- The lit country: the Groves ----

    private static void groves() {
        whole("tiferet_hung_bow", k -> {
            k.patch(0, 0, 4.4, 0, TURF);
            oak(k, 0, 0, 6, 4);
            k.bar(0, 4, 0, 3, 4, 1, 0, LOG + "[axis=x]").show(2.4, 3.3, 1, "bow", 20, 0, 45, 1.1).show(1.2, 1.06, 1.6, "arrow", 70, 90, 0, 0.8).show(1.5, 1.06, 2, "arrow", 100, 90, 0, 0.8).set(-2, 1, 1, LOG + "[axis=z]").strew(5, 0.2, "short_grass|poppy|dandelion");
        });
        whole("tiferet_red_stew", k -> {
            // It was worth a birthright while it was hot.
            k.patch(0, 0, 3.4, 0, TURF).set(0, 1, 0, "campfire[lit=false]").set(-2, 1, 0, BARE + "[axis=z]").set(2, 1, 0, BARE + "[axis=z]").loose(0, 1.75, 0, "black_concrete", 0, 0, 0, 0.7, 0.5, 0.7).loose(0, 2.01, 0, "red_concrete", 0, 0, 0, 0.58, 0.02, 0.58).loose(-2, 2.12, 0, WOOD, 20, 0, 0, 0.46, 0.22, 0.46).loose(-2, 2.24, 0, "red_concrete", 20, 0, 0, 0.36, 0.02, 0.36).show(-1.9, 2.06, 0.6, "bread", 60, 90, 0, 0.6).show(2, 2.06, 0, "bow", 90, 90, 0, 0.9);
        });
        whole("tiferet_goat_glove", k -> k.patch(0, 0, 2.6, 0, TURF).box(-1, 1, 0, 1, 1, 0, LOG + "[axis=x]").loose(0.2, 2.12, 0, "brown_wool", 30, 0, 0, 0.4, 0.24, 0.7).loose(0.42, 2.12, 0.42, "brown_wool", 34, 0, 0, 0.1, 0.18, 0.34).loose(0.28, 2.12, 0.5, "brown_wool", 30, 0, 0, 0.1, 0.18, 0.36).loose(0.12, 2.12, 0.5, "brown_wool", 26, 0, 0, 0.1, 0.18, 0.34).loose(-0.16, 2.12, 0.18, "brown_wool", 70, 0, 0, 0.1, 0.18, 0.28).loose(0.05, 2.12, -0.3, "white_wool", 30, 0, 0, 0.46, 0.28, 0.12).mob(2, 1, 2, "minecraft:goat"));
        whole("tiferet_one_stump", k -> {
            k.patch(0, 0, 9, 0, TURF);
            for (int j = 1; j < 7; j++) oak(k, (int) Math.round(Math.cos(j * Math.PI * 2 / 7) * 7), (int) Math.round(Math.sin(j * Math.PI * 2 / 7) * 7), 6 + j % 3, 2.8);
            k.set(7, 1, 0, BARE + "[axis=y]").show(7, 2.3, 0, "iron_axe", 30, 0, 200, 1).strew(8, 0.16, "short_grass|short_grass|poppy");
        });
        whole("tiferet_antlers", k -> {
            k.patch(0, 0, 2.4, 0, TURF).col(0, 0, 1, 3, BARE + "[axis=y]").loose(0, 3.6, 0.56, "bone_block", 0, 0, 0, 0.34, 0.6, 0.2);
            for (int side = -1; side <= 1; side += 2) k.loose(side * 0.42, 4.1, 0.6, "bone_block", 0, 0, -side * 48, 0.1, 0.9, 0.1).loose(side * 0.86, 4.75, 0.6, "bone_block", 0, 0, -side * 12, 0.09, 0.9, 0.09).loose(side * 0.55, 4.6, 0.6, "bone_block", 0, 0, side * 6, 0.08, 0.6, 0.08).loose(side * 1.1, 4.6, 0.6, "bone_block", 0, 0, -side * 60, 0.07, 0.6, 0.07);
        });
        whole("tiferet_swing", k -> {
            k.patch(0, 0, 5, 0, TURF);
            oak(k, -3, 0, 7, 4);
            k.bar(-3, 6, 0, 3, 6, 0, 0, LOG + "[axis=x]").col(1, 0, 3, 5, "iron_chain[axis=y]").col(3, 0, 3, 5, "iron_chain[axis=y]").box(1, 2, 0, 3, 2, 0, "heartwood_slab[type=top]").strew(5, 0.2, "short_grass|dandelion|cornflower");
        });
        whole("tiferet_wreath", k -> {
            k.patch(0, 0, 2, 0, TURF).set(0, 1, 0, POLISHED).set(0, 2, 0, "polished_bethel_stone_slab");
            for (int j = 0; j < 14; j++) k.loose(Math.cos(j * Math.PI / 7) * 0.5, 2.6 + (j % 2) * 0.06, Math.sin(j * Math.PI / 7) * 0.5, j % 3 == 2 ? "white_wool" : "heartwood_leaves", -j * 25.7 + 20, 0, 0, j % 3 == 2 ? 0.1 : 0.2, 0.14, j % 3 == 2 ? 0.1 : 0.32);
        });
        whole("tiferet_peeled_rods", k -> {
            // Striped, spotted and plain, set where the flocks come to drink.
            k.patch(0, 0, 4, 0, TURF).box(-2, 1, 0, 2, 1, 0, "water_cauldron[level=3]");
            for (int j = 0; j < 3; j++) {
                double x = -1.5 + j * 1.5;
                for (int q = 0; q < 7; q++) k.loose(x + q * 0.05, 1.7 + q * 0.28, 0.3 - q * 0.07, j == 2 || (j == 0 ? q % 2 == 0 : q % 3 != 1) ? BARE : "white_concrete", 0, -14, -10, 0.12, 0.3, 0.12);
            }
            k.mob(-1, 1, 2, "minecraft:sheep").mob(2, 1, 3, "minecraft:sheep").strew(5, 0.15, "short_grass");
        });
        whole("tiferet_stone_pillow", k -> k.patch(0, 0, 3.4, 0, TURF).loose(0, 1.2, -1.3, STONE, 8, 0, 0, 0.9, 0.42, 0.55).loose(0, 1.05, 0.2, "brown_wool", 4, 0, 0, 1.3, 0.1, 2.4).loose(0.1, 1.12, 0.9, "brown_wool", 12, 0, 0, 1.2, 0.12, 0.9).loose(1.1, 1.06, -0.6, BARE, 6, 90, 0, 0.1, 2.2, 0.1).set(-2, 1, -1, "bethel_pillar[axis=y]").loose(-2, 2.04, -1, "honey_block", 0, 0, 0, 0.8, 0.06, 0.8));
        whole("tiferet_snare", k -> {
            k.patch(0, 0, 3.4, 0, TURF).bar(-2, 1, 0, -1, 4, 0, 0, "heartwood_fence");
            k.loose(-0.4, 4.6, 0, BARE, 0, 0, -65, 0.12, 1.8, 0.12).loose(0.4, 3.4, 0, "white_wool", 0, 0, 0, 0.04, 3, 0.04);
            for (int j = 0; j < 10; j++) k.loose(0.4 + Math.cos(j * Math.PI / 5) * 0.5, 1.35, Math.sin(j * Math.PI / 5) * 0.5, "white_wool", -j * 36, 0, 0, 0.05, 0.05, 0.34);
            k.show(0.4, 1.06, 0, "carrot", 40, 90, 0, 0.6).show(1.6, 1.06, 1, "rabbit_hide", 0, 90, 0, 0.6).strew(4, 0.35, "short_grass|fern");
        });
        whole("tiferet_hounds_collar", k -> {
            k.patch(0, 0, 2.6, 0, TURF).col(0, 0, 1, 2, BARE + "[axis=y]").loose(0.6, 1.7, 0.6, "iron_chain", 45, 0, 60, 1, 1.4, 1);
            // Whatever it was round had a neck like a horse's.
            for (int j = 0; j < 12; j++) k.loose(1.9 + Math.cos(j * Math.PI / 6) * 0.75, 1.14, 1.3 + Math.sin(j * Math.PI / 6) * 0.75, j % 3 == 0 ? "gold_block" : "brown_terracotta", -j * 30, 0, 0, 0.12, 0.26, 0.42);
            k.loose(1.9, 1.05, 2.2, "gold_block", 10, 90, 0, 0.3, 0.3, 0.05);
        });
        whole("tiferet_tree_door", k -> k.patch(0, 0, 4.6, 0, TURF).ball(0, 11, 0, 5, 3.6, 5, LEAF + "|" + LEAF + "|" + LEAF + "|").disc(0, 0, 2.5, 1, LOG + "[axis=y]").disc(0, 0, 2.5, 2, LOG + "[axis=y]").disc(0, 0, 2.5, 3, LOG + "[axis=y]").disc(0, 0, 2.3, 4, LOG + "[axis=y]").disc(0, 0, 2, 5, LOG + "[axis=y]").disc(0, 0, 1.5, 6, LOG + "[axis=y]").col(0, 0, 7, 11, LOG + "[axis=y]").box(-1, 1, -1, 1, 3, 1, "air").box(-1, 0, -1, 1, 0, 1, WOOD).set(0, 1, 2, "heartwood_door[facing=north,half=lower]").set(0, 2, 2, "heartwood_door[facing=north,half=upper]")
                .set(-1, 1, 0, "yellow_bed[facing=north,part=foot]").set(-1, 1, -1, "yellow_bed[facing=north,part=head]").set(0, 3, 0, "lantern[hanging=true]").chest(1, 1, -1, Direction.WEST).strew(5.4, 0.2, "short_grass|poppy|dandelion"));
    }

    // ---- The black country: the Fords ----

    private static void fords() {
        whole("tiferet_twelve_stones", k -> {
            // One for each of them, carried up out of the river bed.
            k.patch(0, 0, 4, 0, MUD);
            double[][] at = {{-1, 0, -0.6}, {0, 0, -0.9}, {1, 0, -0.5}, {-1.1, 0, 0.5}, {0, 0, 0.6}, {1.1, 0, 0.5}, {-0.5, 0.8, -0.4}, {0.55, 0.8, -0.3}, {0, 0.8, 0.5}, {-0.3, 1.55, 0}, {0.4, 1.55, 0.1}, {0, 2.2, 0}};
            for (int j = 0; j < 12; j++) k.loose(at[j][0], 1.4 + at[j][1], at[j][2], j % 3 == 1 ? "cobblestone" : STONE, j * 41, j * 3 % 8, j * 5 % 9, 0.95 - at[j][1] * 0.12, 0.75, 0.85 - at[j][1] * 0.1);
        });
        whole("tiferet_one_sandal", k -> k.patch(0, 0, 4, 0, MUD).patch(0, 0, 2.6, 0, "water").patch(0, 0, 2, -1, "gravel").loose(0.4, 0.98, 0.2, "brown_terracotta", 30, 0, 6, 0.34, 0.07, 0.8).loose(0.4, 1.08, 0, "brown_wool", 30, 0, 6, 0.4, 0.14, 0.08).loose(0.52, 1.08, 0.3, "brown_wool", 30, 0, 6, 0.4, 0.14, 0.08).strew(4.4, 0.2, "dead_bush"));
        whole("tiferet_ferry_rope", k -> {
            k.patch(0, 0, 6, 0, MUD).box(-6, 0, -2, 6, 0, 2, "water").box(-6, -1, -2, 6, -1, 2, "gravel").col(0, -4, 1, 3, BARE + "[axis=y]").col(0, 4, 1, 3, BARE + "[axis=y]");
            for (int j = 0; j < 9; j++) k.loose(0, 3.2 - Math.sin(j * Math.PI / 8) * 1, -3.6 + j * 0.9, "brown_wool", 0, Math.cos(j * Math.PI / 8) * 22, 0, 0.1, 0.1, 1);
            k.set(2, 1, 4, WOOD).loose(2, 2.3, 4, "bell", 0, 0, 0, 0.7, 0.7, 0.7);
        });
        whole("tiferet_struggle", k -> {
            // Two of them, all night, and nobody else's prints.
            k.disc(0, 0, 5.4, 0, MUD);
            for (int j = 0; j < 34; j++) {
                double a = j * 2.4, r = 0.6 + j % 9 * 0.42;
                k.loose(Math.cos(a) * r, 1.012 + j % 3 * 0.004, Math.sin(a) * r, "brown_concrete", j * 71, 0, 0, 0.22, 0.03, j % 4 == 0 ? 1.1 : 0.42);
            }
            for (int j = 0; j < 26; j++) k.loose(Math.cos(j * 0.242) * 5.6, 1.12, Math.sin(j * 0.242) * 5.6, "hay_block", -j * 13.9 + 90, 84, 0, 0.12, 1.5, 0.12);
            k.show(1.8, 1.06, -1, "feather", 60, 90, 0, 0.9);
        });
        whole("tiferet_torn_coat", k -> {
            k.patch(0, 0, 3, 0, MUD).col(-1, 0, 1, 2, "heartwood_fence");
            String[] c = {"red_wool", "yellow_wool", "blue_wool", "green_wool", "purple_wool", "orange_wool", "white_wool", "light_blue_wool"};
            for (int j = 0; j < 8; j++) k.loose(-0.6 + j * 0.27, 1.06 + (j == 0 ? 0.3 : 0), 0.1 * (j % 3), c[j], 6, 0, j == 0 ? 50 : 0, 0.28, 0.07, 1.9 - Math.abs(j - 3) * 0.24 - (j == 5 ? 0.7 : 0));
            k.loose(0.2, 1.06, -1.15, "blue_wool", 40, 0, 0, 0.9, 0.07, 0.3).loose(0.5, 1.11, 0.5, "red_concrete_powder", 25, 0, 0, 0.7, 0.03, 0.5);
        });
        whole("tiferet_laid_ladder", k -> {
            k.patch(0, 0, 5, 0, STONE + "|" + POLISHED + "|gravel");
            for (int side = -1; side <= 1; side += 2) k.loose(0, 1.2, side * 0.6, "gold_block", 8, 0, 90, 0.2, 9, 0.2);
            for (int j = 0; j < 11; j++) if (j != 7) k.loose(-4 + j * 0.8, 1.2, (-4 + j * 0.8) * Math.tan(Math.toRadians(8)), "gilded_tiles", 8, 0, 0, 0.16, 0.14, 1.2);
        });
        whole("tiferet_stopped_well", k -> k.patch(0, 0, 4, 0, STONE + "|gravel|" + MUD).ring(0, 0, 1.1, 2.3, 1, BRICK).disc(0, 0, 1.05, 0, "water").disc(0, 0, 1.05, -1, "water").loose(0.2, 2.45, 0.1, STONE, 12, 0, 3, 3.6, 0.9, 3.5).loose(0.3, 3, 0.2, BRICK, 30, 0, 3, 2.4, 0.3, 2.5).set(3, 1, 1, "water_cauldron[level=1]").set(3, 1, 0, "cauldron"));
        whole("tiferet_stones_end", k -> {
            k.patch(0, 0, 6.6, 0, "water").patch(0, 0, 5.4, -1, "gravel").disc(0, 0, 1.5, -1, "black_concrete");
            for (int j = 0; j < 5; j++) k.set(-6 + j * 2 - (j == 4 ? 1 : 0), 0, j % 2, POLISHED);
        });
        whole("tiferet_fish_trap", k -> {
            k.patch(0, 0, 3.6, 0, "water").patch(0, 0, 3, -1, "gravel");
            for (int j = 0; j < 10; j++) k.loose(0.1, 1.25 + Math.sin(j * Math.PI / 5) * 0.42, Math.cos(j * Math.PI / 5) * 0.42, "hay_block", 0, 0, 90, 0.07, 2, 0.07);
            for (int j = 0; j < 4; j++) for (int q = 0; q < 8; q++) k.loose(-0.8 + j * 0.6, 1.25 + Math.sin(q * Math.PI / 4) * 0.46, Math.cos(q * Math.PI / 4) * 0.46, BARE, 0, 90 - q * 45, 0, 0.08, 0.06, 0.38);
            k.show(0.1, 1.2, 0, "cod", 90, 0, 45, 0.7).loose(1.6, 1.1, 0.7, "white_wool", 30, 0, 0, 1.6, 0.05, 0.05).col(3, 1, 0, 2, "heartwood_fence");
        });
        whole("tiferet_face_to_face", k -> {
            k.patch(0, 0, 3.6, 0, MUD);
            for (int side = -1; side <= 1; side += 2) for (int f = -1; f <= 1; f += 2) k.loose(f * 0.22, 1.016, side * 0.55, "brown_concrete", f * 6, 0, 0, side < 0 ? 0.32 : 0.2, 0.03, side < 0 ? 0.66 : 0.42);
        });
        whole("tiferet_limping_trail", k -> {
            k.box(-1, 0, -7, 1, 0, 7, MUD).patch(0, 6, 2.4, 0, MUD);
            prints(k, 0, 6.4, 21);
            k.loose(0.7, 1.05, -6.6, BARE, 30, 90, 0, 0.1, 1.7, 0.1);
        });
        whole("tiferet_buried_gods", k -> {
            // Under the oak at Shechem: every foreign god they had, and the rings out of their ears.
            k.patch(0, 0, 4.4, 0, "coarse_dirt|dirt|" + MUD).ball(0, 0, 2, 1.6, 1.2, 1.4, "air").disc(0, 2, 1.8, -2, "dirt").col(0, -2, 0, 6, "dead_heartwood_log[axis=y]").bar(0, 6, -2, 4, 9, -3, 0, "dead_heartwood_log").bar(0, 5, -2, -3, 8, -1, 0, "dead_heartwood_log").bar(0, 6, -2, 0, 10, -4, 0, "dead_heartwood_log");
            statue(k, -0.5, -0.9, 2, 30, 0.34, "gold_block", true, 60);
            statue(k, 0.4, -0.95, 2.3, 200, 0.3, "terracotta", true, 10);
            statue(k, 0.1, -0.9, 1.4, 100, 0.36, "oxidized_copper", false, 80);
            for (int j = 0; j < 9; j++) k.show(-0.7 + j * 37 % 11 * 0.13, -0.85, 1.5 + j * 23 % 7 * 0.15, "gold_nugget", j * 50, 90, 0, 0.34);
        });
    }
}
