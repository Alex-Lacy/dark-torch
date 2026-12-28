package darktorch.abyss;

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
        whole("tiferet_rest", k -> k.rest(BARE, "yellow_wool"));
        whole("tiferet_fallen_pillar", k -> k.fallen("bethel_pillar", "chiseled_bethel_stone"));
    }

    // ---- The open floor: the Marble ----

    private static void marble() {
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
        whole("tiferet_gold_vein", k -> k.ball(0, 1, -2, 5, 5, 3, STONE + "|" + STONE + "|" + BRICK).box(-1, 1, -1, 1, 3, 2, "air").bar(-3, 5, -1, 1, 1, -3, 0, "gold_ore").bar(-2, 5, -1, 2, 2, -2, 0, "gold_ore|" + STONE).set(-1, 1, 1, "rail[shape=north_south]").set(-1, 1, 2, "rail[shape=north_south]").box(-1, 0, 0, -1, 0, 3, STONE).set(1, 1, 1, "barrel[facing=up]").barrel(1, 1, 1)
                .loose(0.2, 1.7, -0.5, WOOD, 0, 28, 0, 0.1, 1.5, 0.1).show(0.2, 2.3, -0.8, "iron_pickaxe", 90, 0, 45, 1));
        whole("tiferet_true_sundial", k -> {
            // The only one in the Abyss that tells the time: there's a sun here to tell it by.
            k.disc(0, 0, 5, 0, POLISHED).ring(0, 0, 4.2, 5, 0, "gilded_tiles").disc(0, 0, 0.5, 0, "gold_block");
            for (int j = 0; j < 12; j++) k.loose(Math.cos(j * Math.PI / 6) * 3.6, 1.03, Math.sin(j * Math.PI / 6) * 3.6, "gold_block", j * 30, 0, 0, j % 3 == 0 ? 0.9 : 0.5, 0.06, 0.16);
            k.loose(0, 2.1, -0.6, "gold_block", 0, 40, 0, 0.16, 3, 0.4).loose(0, 1.6, 0.4, "gold_block", 0, 0, 0, 0.1, 1.2, 0.3);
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
        whole("tiferet_one_stump", k -> {
            k.patch(0, 0, 9, 0, TURF);
            for (int j = 1; j < 7; j++) oak(k, (int) Math.round(Math.cos(j * Math.PI * 2 / 7) * 7), (int) Math.round(Math.sin(j * Math.PI * 2 / 7) * 7), 6 + j % 3, 2.8);
            k.set(7, 1, 0, BARE + "[axis=y]").show(7, 2.3, 0, "iron_axe", 30, 0, 200, 1).strew(8, 0.16, "short_grass|short_grass|poppy");
        });
        whole("tiferet_swing", k -> {
            k.patch(0, 0, 5, 0, TURF);
            oak(k, -3, 0, 7, 4);
            k.bar(-3, 6, 0, 3, 6, 0, 0, LOG + "[axis=x]").col(1, 0, 3, 5, "iron_chain[axis=y]").col(3, 0, 3, 5, "iron_chain[axis=y]").box(1, 2, 0, 3, 2, 0, "heartwood_slab[type=top]").strew(5, 0.2, "short_grass|dandelion|cornflower");
        });
        whole("tiferet_tree_door", k -> k.patch(0, 0, 4.6, 0, TURF).ball(0, 11, 0, 5, 3.6, 5, LEAF + "|" + LEAF + "|" + LEAF + "|").disc(0, 0, 2.5, 1, LOG + "[axis=y]").disc(0, 0, 2.5, 2, LOG + "[axis=y]").disc(0, 0, 2.5, 3, LOG + "[axis=y]").disc(0, 0, 2.3, 4, LOG + "[axis=y]").disc(0, 0, 2, 5, LOG + "[axis=y]").disc(0, 0, 1.5, 6, LOG + "[axis=y]").col(0, 0, 7, 11, LOG + "[axis=y]").box(-1, 1, -1, 1, 3, 1, "air").box(-1, 0, -1, 1, 0, 1, WOOD).set(0, 1, 2, "heartwood_door[facing=north,half=lower]").set(0, 2, 2, "heartwood_door[facing=north,half=upper]")
                .set(-1, 1, 0, "yellow_bed[facing=north,part=foot]").set(-1, 1, -1, "yellow_bed[facing=north,part=head]").set(0, 3, 0, "lantern[hanging=true]").chest(1, 1, -1, Direction.WEST).strew(5.4, 0.2, "short_grass|poppy|dandelion"));
    }

    // ---- The black country: the Fords ----

    private static void fords() {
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
        whole("tiferet_stones_end", k -> {
            k.patch(0, 0, 6.6, 0, "water").patch(0, 0, 5.4, -1, "gravel").disc(0, 0, 1.5, -1, "black_concrete");
            for (int j = 0; j < 5; j++) k.set(-6 + j * 2 - (j == 4 ? 1 : 0), 0, j % 2, POLISHED);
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
    }
}
