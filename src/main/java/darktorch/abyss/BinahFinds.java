package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** Binah's small finds: what the grieving leave, and what is left of them. */
final class BinahFinds {
    private BinahFinds() {}

    private static final String BRICK = "nightstone_bricks", WOOD = "ebonwood_planks", LOG = "ebonwood_log";

    static void all() {
        // ---- The Yards ----
        whole("binah_yew_seat", k -> {
            k.bar(0, 0, 0, 0, 8, 0, 1.6, LOG + "[axis=y]").ball(0, 9, 0, 5.4, 3.4, 5.4, "dark_oak_leaves[persistent=true]").ball(0, 7, 0, 6, 1.4, 6, "dark_oak_leaves[persistent=true]|").box(-1, 1, 2, 1, 2, 2, "air").set(0, 1, 1, "air").set(0, 2, 1, "air").set(0, 1, 0, "ebonwood_stairs[facing=north]").set(0, 2, 0, "air");
        });

        // ---- The Shore ----
        whole("binah_widows_walk", k -> {
            for (int x = -3; x <= 3; x += 6) for (int z = -3; z <= 3; z += 6) k.col(x, z, 0, 8, LOG + "[axis=y]");
            k.box(-4, 9, -4, 4, 9, 4, WOOD).box(-4, 10, -4, 4, 10, -4, "ebonwood_fence").box(-4, 10, 4, 4, 10, 4, "ebonwood_fence").box(-4, 10, -3, -4, 10, 3, "ebonwood_fence").box(4, 10, -3, 4, 10, 3, "ebonwood_fence").col(3, 2, 1, 9, "ladder[facing=north]").box(0, 10, 3, 1, 10, 3, "ebonwood_stairs[facing=north]").set(-3, 10, 3, "ebonwood_fence").set(-3, 11, 3, "marah_lamp");
        });
        whole("binah_driftwood", k -> k.bar(-6, 1, -1, 4, 2, 1, 0.8, "bone_block[axis=x]").bar(1, 1, 0, 3, 6, -3, 0, "bone_block[axis=y]").bar(3, 6, -3, 6, 7, -3, 0, "bone_block[axis=x]").bar(-3, 1, 0, -5, 4, 3, 0, "bone_block[axis=y]").patch(0, 0, 6, 0, "black_sand"));

        // ---- The Weeping ----
        whole("binah_lamp_niche", k -> k.ball(0, 2, -2, 4.4, 5.6, 2.4, "nightstone|nightstone|obsidian").box(0, 2, -1, 0, 3, 1, "air").set(0, 2, -1, "black_candle[candles=1]").box(0, 1, 0, 0, 1, 1, "polished_nightstone").set(0, 2, 0, "air").set(0, 2, 1, "black_candle[candles=2]"));
        whole("binah_spire_room", k -> {
            // Bare, but for the chair and who's in it. AL, 29 December: a skeleton sitting in a small room, and by it a bottle, a pufferfish and a book or two.
            for (int y = 0; y < 17; y++) k.disc(0, 0, 4.4 - y * 0.23, y, "nightstone|nightstone|obsidian|crying_obsidian");
            k.box(-1, 1, -1, 1, 3, 1, "air").box(0, 1, 2, 0, 2, 4, "air").set(0, 1, 3, "dark_oak_door[half=lower,facing=north]").set(0, 2, 3, "dark_oak_door[half=upper,facing=north]").set(0, 1, -1, "ebonwood_stairs[facing=north]").set(1, 1, -1, "black_candle[candles=1,lit=true]");
            sitter(k);
            // What it drank is by it even where the room is only company, but then there's nothing of the floor's own with it.
            boolean company = k.company;
            k.company = false;
            k.chest(-1, 1, -1, Direction.SOUTH, company ? "binah_last_cup_alone" : "binah_last_cup");
            k.company = company;
        });

        // ---- Anywhere ----
        whole("binah_name_wall", k -> {
            k.box(-7, 0, -1, 7, 0, 1, BRICK).box(-7, 1, 0, 7, 4, 0, "polished_nightstone").box(-7, 5, 0, 7, 5, 0, "nightstone_brick_slab").box(-7, 1, 0, -7, 5, 0, "nightstone_pillar[axis=y]").box(7, 1, 0, 7, 5, 0, "nightstone_pillar[axis=y]");
            for (int j = 0; j < 40; j++) k.loose(-6 + j % 10 * 1.3 + j / 10 * 0.2, 1.8 + j / 10 * 0.75, 0.51, "marahstone", 0, 0, 0, 0.5 + j * 7 % 5 * 0.12, 0.07, 0.03);
            left(k);
        });
        whole("binah_well", Wells::shallow);
        add("binah_rest", k -> k.rest(LOG, "black_wool"));
    }

    /** What people have left along the foot of the wall: never the same twice, thickest under the names that are still visited. */
    private static void left(Kit k) {
        double much = 0.25 + 0.35 * k.roll(610);
        int kept = (int) (k.roll(611) * 11) - 5;
        for (int x = -6; x <= 6; x++) {
            double r = k.s.roll(x, 1, 612), near = Math.abs(x - kept) < 3 ? 0.35 : 0;
            if (r > much + near) continue;
            int n = 1 + (int) (k.s.roll(x, 1, 613) * 4);
            String light = k.s.roll(x, 1, 614) < 0.35 + near ? ",lit=true" : "";
            double what = k.s.roll(x, 1, 615);
            if (what < 0.5) k.set(x, 1, 1, (what < 0.12 ? "white_candle" : "black_candle") + "[candles=" + n + light + "]");
            else if (what < 0.72) k.set(x, 1, 1, "asphodel");
            else {
                // Cut ones, laid against the stone, and some of them long dead.
                String[] cut = {"oxeye_daisy", "white_tulip", "wither_rose", "dead_bush", "lily_of_the_valley", "azure_bluet"};
                for (int j = 0; j < 1 + n / 2; j++) k.show(x - 0.25 + j * 0.24, 1.05, 0.8 + 0.3 * k.s.roll(x, j, 616), cut[(int) (k.s.roll(x, j, 617) * cut.length)], k.s.roll(x, j, 618) * 140 - 70, 84, 0, 0.7);
            }
        }
        if (k.roll(619) < 0.4) k.set(kept, 1, 2, "black_candle[candles=2,lit=true]");
    }

    /** Somebody who sat down in the ebonwood chair at (0, 1, -1), facing the door, and drank. Bones, with the head gone forward and an arm hanging. */
    private static void sitter(Kit k) {
        String bone = "bone_block[axis=y]", along = "bone_block[axis=z]";
        double z = -1.05;
        k.loose(0, 1.6, z + 0.02, bone, 0, 0, 0, 0.36, 0.14, 0.2);
        k.loose(0, 1.88, z - 0.06, bone, 0, 8, 0, 0.09, 0.5, 0.09);
        for (int j = 0; j < 3; j++) k.loose(0, 1.86 + j * 0.13, z - 0.03 + j * 0.02, "bone_block[axis=x]", 0, 8, 0, 0.34 + j * 0.06, 0.07, 0.26);
        k.loose(0, 2.22, z + 0.02, "bone_block[axis=x]", 0, 0, 4, 0.5, 0.07, 0.1);
        k.show(0.03, 2.37, z + 0.08, "minecraft:skeleton_skull", 0, 26, 9, 0.6);
        for (int side = -1; side <= 1; side += 2) {
            // Thighs along the seat, shins down from its edge, feet.
            k.loose(side * 0.13, 1.58, z + 0.32, along, side * 6, 0, 0, 0.1, 0.1, 0.52);
            k.loose(side * 0.16, 1.32, z + 0.58, bone, 0, side * 5, 0, 0.09, 0.5, 0.09);
            k.loose(side * 0.17, 1.05, z + 0.67, along, side * 12, 0, 0, 0.11, 0.07, 0.26);
        }
        // One hand in its lap, and the other let go of the bottle.
        k.loose(-0.27, 2.0, z + 0.04, bone, 0, 0, 0, 0.08, 0.42, 0.08).loose(-0.2, 1.78, z + 0.2, along, -22, 0, 0, 0.07, 0.07, 0.38);
        k.loose(0.28, 2.0, z + 0.02, bone, 0, 0, 0, 0.08, 0.44, 0.08).loose(0.3, 1.64, z + 0.05, bone, 0, -8, 0, 0.07, 0.4, 0.07);
        k.show(0.5, 1.04, z + 0.62, "minecraft:glass_bottle", 70, 90, 0, 0.45);
    }
}
