package darktorch.abyss;

/** Those of Malkuth's finds that are one thing by itself. It's seen by torchlight from a few steps off, so it's pale against the dark, and its edges are what count. First drafts by Opus: they need Astra's review. */
final class MalkuthSights {
    private MalkuthSights() {}

    private static final String FLAG = "polished_kingdomstone", CARVED = "chiseled_kingdomstone", SLAB = "kingdomstone_brick_slab", WOOD = "olive_planks", LOG = "olive_log[axis=y]", PALE = "stripped_oak_wood", IRON = "iron_block", GOLD = "gold_block", BLACK = "black_concrete", ROPE = "white_terracotta";

    private static Model at(Kit k, double x, double y, double z, double yaw, double size) {
        return new Model(k, x, y, z, yaw, 0, 0, size);
    }

    /** A field half ploughed, and the plough where the furrow stops. */
    static void plough(Kit k) {
        for (int x = -5; x <= 1; x += 2) k.box(x, 0, -6, x, 0, x == 1 ? 0 : 6, "coarse_dirt").box(x + 1, 1, -6, x + 1, 1, x == 1 ? 0 : 6, "|dead_bush|edom_thorn||");
        Model m = at(k, 1.3, 1, 1.4, 0, 1);
        // Share and beam; two handles behind; and the yoke that nothing's in.
        m.rod(0, 0.9, 1.4, 0, 1.5, -4.4, 0.4, PALE).blade(0, 1.4, 1.2, 0, 0, -0.9, 0.4, 0.4, 0, PALE).blade(0, 0.7, 0.3, 0, -0.1, -1.6, 1, 0.2, 0, IRON).box(0.4, 0.6, 0.2, 0.2, 1, 1.5, 0, 0, 24, IRON);
        for (int s = -1; s <= 1; s += 2) m.line(0.28, 0.24, PALE, s * 0.12, 0.8, 1, s * 0.6, 2.2, 2.6, s * 0.75, 2.6, 3.5).box(s * 1.2, 1.35, -4.5, 0.24, 1.5, 0.24, PALE).box(s * 2.1, 1.35, -4.5, 0.24, 1.5, 0.24, PALE);
        m.rod(-0.6, 2.1, 2.5, 0.6, 2.1, 2.5, 0.2, PALE).rod(-2.6, 1.8, -4.4, 2.6, 1.8, -4.4, 0.4, PALE);
        Model.chain(m, 0.3, IRON, null, -1, 0, 1.4, -3.4, 0.9, 0.3, -3, 2.2, 0.2, -2);
    }

    /** Whatever number was on it has been cut away. */
    static void milestone(Kit k) {
        // The road that it belonged to: two ruts.
        for (int x = -8; x <= 8; x++) for (int z = 2; z <= 5; z++) k.set(x, 0, z, z == 3 || z == 5 ? "mud" : "dirt_path");
        k.box(-1, 0, -2, 1, 0, 1, "russet_sand").col(0, 0, 1, 2, FLAG).sign(0, 1, 1, "oak_wall_sign[facing=south]", "milestone", 2);
        Model m = at(k, 0, 1, -0.45, 0, 1);
        m.box(0, 0.2, 0, 2.3, 0.4, 2.1, FLAG).box(0, 1.5, -0.15, 1.9, 2.8, 1.5, FLAG).box(0, 3, -0.02, 2.1, 0.3, 1.9, FLAG).box(0, 3.3, -0.02, 1.4, 0.34, 1.2, FLAG);
        // Its face, and the hole in it.
        m.box(0, 2.62, 0.72, 1.9, 0.5, 0.36, FLAG).box(0, 0.75, 0.72, 1.9, 0.8, 0.36, FLAG).box(-0.8, 1.7, 0.72, 0.36, 1.5, 0.36, 0, 0, 5, FLAG).box(0.8, 1.7, 0.72, 0.36, 1.5, 0.36, 0, 0, -4, FLAG).box(0, 1.75, 0.6, 1.4, 1.4, 0.06, "gray_concrete");
        for (int j = 0; j < 8; j++) m.rod(-0.55 + j * 0.13, 1.2 + j * 5 % 3 * 0.12, 0.66, -0.35 + j * 0.13, 2.3 - j * 7 % 3 * 0.12, 0.66, 0.08, j % 2 == 0 ? "light_gray_concrete" : ROPE);
        for (int j = 0; j < 8; j++) m.box(-0.9 + j * 5 % 8 * 0.27, 0.08, 1.3 + j % 3 * 0.24, 0.34, 0.16, 0.26, j * 37, j * 11 % 20, 0, j % 2 == 0 ? FLAG : "light_gray_concrete");
        k.strew(6, 0.1, "russet_bone_grass");
    }

    /** One's hatched. The other's warm. */
    static void egg(Kit k) {
        k.ring(0, 0, 2.2, 3.4, 1, "russet_sand").strew(4.4, 0.2, "russet_bone_grass").disc(0, 0, 2.1, 1, "air");
        Model m = at(k, 0, 1, 0, 0, 1);
        for (int j = 0; j < 14; j++) m.rod(Math.cos(j * 0.45) * 2.4, 0.9 + j % 3 * 0.15, Math.sin(j * 0.45) * 2.4, Math.cos(j * 0.45 + 0.8) * 2.3, 1.1 + j % 2 * 0.2, Math.sin(j * 0.45 + 0.8) * 2.3, 0.2, j % 2 == 0 ? PALE : "stripped_dark_oak_wood");
        egg(m.part(-0.85, 0, 0.1, 0, 8, -10, 1), false);
        egg(m.part(1, 0, 0.3, 40, 0, 16, 1), true);
        k.set(0, 1, -1, "minecraft:light[level=4]").loose(1.4, 1.1, 1.9, "calcite", 40, 20, 0, 0.6, 0.1, 0.5).loose(0.4, 1.1, 1.7, "calcite", 10, 0, 20, 0.4, 0.1, 0.4);
    }

    private static void egg(Model m, boolean open) {
        double[] r = {0.62, 0.86, 0.95, 0.9, 0.74, 0.46};
        for (int j = 0; j < (open ? 3 : 6); j++) for (int q = 0; q < 2; q++) m.box(0, 0.24 + j * 0.44, 0, r[j] * 1.85, 0.46 - q * 0.01, r[j] * 1.85, q * 45, 0, 0, "calcite");
        for (int j = 0; j < 7; j++) if (!open || j < 3) m.box(Math.cos(j * 2.4) * 0.8, 0.5 + j * 0.27, Math.sin(j * 2.4) * 0.8, 0.34, 0.24, 0.34, j * 30, 0, 0, "brown_terracotta");
        if (open) {
            for (int j = 0; j < 8; j++) m.box(Math.cos(j * 0.785) * 0.82, 1.5 + j % 2 * 0.2, Math.sin(j * 0.785) * 0.82, 0.16, 0.56, 0.6, -j * 45, 0, 0, "calcite");
            for (int q = 0; q < 2; q++) m.box(0, 1.38, 0, 1.4, 0.05, 1.4, q * 45, 0, 0, BLACK);
        }
    }

    /** All four arms point the same way. */
    static void signpost(Kit k) {
        k.disc(0, 0, 1.4, 0, "russet_rock").col(0, 0, 1, 6, LOG);
        for (int n = 0; n < 4; n++) k.board(0.4, 3.1 + n * 1.05, 0.2 - n % 2 * 0.3, n * 5 - 8, n % 2 * 6 - 3, 3, n % 2 == 0 ? PALE : WOOD);
        // One arm's down. That's how it was pointing too.
        k.board(1, 1.15, 1.6, 4, 0, 2.4, PALE).strew(4, 0.1, "russet_bone_grass");
    }

    static void lampPost(Kit k) {
        k.disc(0, 0, 2, 0, FLAG).col(0, 0, 1, 6, LOG);
        Model m = at(k, 0, 1, 0, 0, 1);
        m.line(0.24, 0.2, IRON, 0, 5.4, 0, 1, 6.2, 0, 2, 6.1, 0, 2.2, 5.6, 0).box(0, 6.1, 0, 1.3, 0.24, 1.3, IRON);
        lantern(m.part(2.2, 3.4, 0, 0, 0, 0, 1), true);
        // The other one's glass is on the ground.
        for (int j = 0; j < 7; j++) m.box(1.6 + j % 3 * 0.5, 0.06, 0.7 + j * 0.23, 0.4, 0.06, 0.26, j * 47, 0, 8, "light_blue_stained_glass");
        lantern(new Model(k, -2, 1.7, 1.6, 30, 80, 0, 1), true);
    }

    private static void lantern(Model m, boolean out) {
        m.box(0, 0.08, 0, 1.3, 0.16, 1.3, IRON).box(0, 1.6, 0, 1.4, 0.16, 1.4, IRON).box(0, 1.8, 0, 0.8, 0.3, 0.8, IRON).box(0, 2, 0, 0.2, 0.3, 0.2, IRON);
        for (int j = 0; j < 4; j++) m.rod(j % 2 - 0.5, 0.1, j / 2 - 0.5, j % 2 - 0.5, 1.6, j / 2 - 0.5, 0.13, IRON);
        m.box(0, 0.4, 0, 0.3, 0.5, 0.3, out ? BLACK : "shroomlight");
    }

    /** One, and it's a child's. */
    static void shoe(Kit k) {
        k.disc(0, 0, 1.6, 1, "olive_log[axis=x]").strew(6, 0.25, "fen_reeds|").box(-1, 2, -1, 1, 2, 1, "air").box(-1, 1, 2, 1, 1, 3, "air");
        Model m = at(k, 0, 2, 0.1, -52, 1.7);
        String red = "red_terracotta";
        m.box(0, 0.05, 0, 0.5, 0.1, 1.2, BLACK).box(0, 0.05, 0.62, 0.36, 0.1, 0.2, BLACK).box(0, 0.12, -0.42, 0.44, 0.12, 0.34, BLACK);
        // Round in front, up at the heel, and open as far down as the sole.
        m.box(0, 0.2, 0.36, 0.46, 0.2, 0.44, red).box(0, 0.19, 0.6, 0.34, 0.18, 0.2, red).box(0, 0.32, 0.34, 0.34, 0.1, 0.4, red).box(0, 0.42, -0.55, 0.42, 0.56, 0.1, red);
        for (int s = -1; s <= 1; s += 2) m.box(s * 0.21, 0.26, -0.1, 0.08, 0.32, 0.6, red).box(s * 0.21, 0.4, -0.45, 0.08, 0.52, 0.24, red).box(s * 0.2, 0.47, 0, 0.09, 0.2, 0.16, red);
        m.box(0, 0.16, -0.15, 0.34, 0.05, 0.72, ROPE).box(0, 0.56, 0, 0.48, 0.07, 0.15, red);
        for (int s = -1; s <= 1; s += 2) m.box(0.27, 0.46 + s * 0.12, 0, 0.06, 0.06, 0.3, GOLD).box(0.27, 0.46, s * 0.13, 0.06, 0.3, 0.06, GOLD);
    }

    /** It would fit somebody of about six. */
    static void smallThrone(Kit k) {
        k.disc(0, 0, 3, 0, FLAG).box(-1, 1, -1, 1, 1, 1, SLAB).set(0, 1, 0, FLAG);
        Model m = at(k, 0, 1.5, 0, 0, 1);
        m.box(0, 0.6, 0, 1.7, 0.7, 1.5, CARVED).box(0, 2, -0.7, 1.7, 3.4, 0.4, FLAG).box(0, 1.05, 0.1, 1.2, 0.24, 1.2, "red_wool").box(0, 2.3, -0.46, 1, 1.9, 0.12, "red_wool");
        for (int s = -1; s <= 1; s += 2) m.box(s * 0.85, 1.4, 0, 0.36, 0.3, 1.6, FLAG).box(s * 0.85, 0.9, 0.6, 0.3, 0.8, 0.3, FLAG).globe(s * 0.85, 1.7, 0.7, 0.44, GOLD).box(s * 0.75, 3.9, -0.7, 0.3, 0.6, 0.4, FLAG).globe(s * 0.75, 4.35, -0.7, 0.4, GOLD);
        m.box(0, 3.95, -0.7, 0.7, 0.7, 0.42, 0, 0, 45, FLAG).box(0, 3.95, -0.47, 0.3, 0.3, 0.1, 0, 0, 45, GOLD);
        // A doll has slid off it.
        Model d = new Model(k, 0.9, 0.7, 1.75, 30, -20, 0, 0.9);
        d.box(0.1, 1.5, 0, 0.4, 0.6, 0.3, "blue_wool").globe(0.1, 2, 0, 0.42, ROPE).rod(0, 1.2, 0.1, -0.05, 1.2, 0.75, 0.14, ROPE).rod(0.2, 1.2, 0.1, 0.3, 1.2, 0.75, 0.14, ROPE);
        k.set(-2, 1, 2, "spent_torch").set(2, 1, 2, "spent_torch");
    }

    /** Laid for one, with the dust on it. There's another like it, a long way from here, that is clean. */
    static void setTable(Kit k) {
        k.disc(0, 0, 3.6, 0, FLAG + "|citrine_rock|" + FLAG).box(-1, 1, 0, 1, 1, 0, WOOD);
        Model m = at(k, 0, 1, 0.4, 0, 1);
        m.box(0, 1.3, 0, 3.6, 0.2, 2, WOOD).box(0, 1.42, 0, 3.7, 0.08, 2.1, "light_gray_wool").box(0, 0.95, 1.06, 3.7, 0.9, 0.08, "light_gray_wool");
        for (int q = 0; q < 2; q++) m.box(0, 1.54, 0.3, 1, 0.14, 1, q * 45, 0, 0, ROPE).box(0, 1.64, 0.3, 0.7, 0.06, 0.7, q * 45, 0, 0, "gray_concrete_powder").box(0.16, 1.47, 0.34, 1.02, 0.03, 1.02, q * 45, 0, 0, WOOD);
        // Something has spun from the cup to the chair.
        for (int j = 0; j < 4; j++) m.rod(1, 2.08 - j * 0.12, -0.2, 0.55, 2.8 - j * 0.3, 2.75, 0.03, "white_wool");
        for (int j = 0; j < 3; j++) m.rod(0.9 - j * 0.12, 2.2 + j * 0.16, 0.5 + j * 0.7, 0.86 - j * 0.12, 1.84 + j * 0.05, 0.5 + j * 0.7, 0.025, "white_wool");
        m.rod(-0.8, 1.52, 0, -0.8, 1.52, 0.8, 0.1, IRON).box(0.8, 1.52, 0.3, 0.14, 0.06, 0.9, IRON).box(1, 1.8, -0.4, 0.5, 0.6, 0.5, ROPE).box(-1.1, 1.75, -0.4, 0.24, 0.6, 0.24, ROPE).box(-1.1, 1.5, -0.4, 0.5, 0.12, 0.5, IRON);
        Model c = m.part(0, 0, 2.3, 180, 0, 0, 1);
        c.box(0, 1, 0, 1.4, 0.2, 1.4, WOOD).box(0, 2.6, -0.6, 1.4, 0.6, 0.2, WOOD).box(0, 1.8, -0.6, 1.4, 0.3, 0.2, WOOD);
        for (int j = 0; j < 4; j++) c.rod(j % 2 * 1.2 - 0.6, 0, j / 2 * 1.2 - 0.6, j % 2 * 1.2 - 0.6, j / 2 == 0 ? 3 : 1, j / 2 * 1.2 - 0.6, 0.2, WOOD);
    }

    static void burnedCrown(Kit k) {
        k.disc(0, 0, 3, 0, "coal_block|coarse_dirt|gray_concrete_powder").strew(4, 0.06, "spent_torch").box(-1, 1, -1, 1, 2, 1, "air").set(0, 1, 0, CARVED);
        Model m = new Model(k, 0, 2.1, 0, 14, 10, 8, 1);
        // Half of it's still gold.
        for (int j = 0; j < 12; j++) {
            double a = j * 0.5236;
            String of = j > 1 && j < 7 ? GOLD : j == 1 || j == 7 ? "raw_gold_block" : "coal_block";
            m.box(Math.cos(a) * 1.1, 0.35, Math.sin(a) * 1.1, 0.26, 0.7, 0.66, -j * 30, 0, 0, of);
            if (j % 2 == 0 && j != 10) m.box(Math.cos(a) * 1.1, 0.95, Math.sin(a) * 1.1, 0.22, 0.8, 0.36, -j * 30, 0, 0, of).globe(Math.cos(a) * 1.1, 1.45, Math.sin(a) * 1.1, 0.3, j > 1 && j < 7 ? "red_concrete" : "coal_block");
        }
    }

    static void eelTraps(Kit k) {
        k.patch(0, 0, 4.6, 0, "fen_mud|water|fen_mud").col(-4, 0, 1, 3, LOG).col(4, 0, 1, 3, LOG).box(-4, 4, 0, 4, 4, 0, "olive_log[axis=x]");
        Model m = at(k, 0, 1, 0, 0, 1);
        // Long baskets, narrow at the neck, hung up to dry; and one still full.
        double[] r = {0.62, 0.7, 0.66, 0.5, 0.3, 0.44};
        for (int n = 0; n < 3; n++) {
            Model t = n == 2 ? new Model(k, 1.2, 1.7, 2.6, 0, 0, -84, 1) : m.part(-2.2 + n * 2.6, 0.4, 0, 0, 0, n * 8 - 4, 1);
            for (int j = 0; j < 6; j++) for (int q = 0; q < 8; q++) if ((q + j) % 4 != 3) t.box(Math.cos(q * 0.785) * r[j], 0.25 + j * 0.46, Math.sin(q * 0.785) * r[j], 0.12, 0.46, r[j] * 0.85, -q * 45, 0, 0, j % 2 == 0 ? "hay_block" : PALE);
            if (n < 2) t.rod(0, 2.6, 0, 0, 3.2, 0, 0.1, ROPE);
        }
        m.line(0.34, 0.2, "gray_concrete", -2.6, 0.17, 3.2, -1.9, 0.17, 2.6, -1.1, 0.17, 3.1, -0.3, 0.17, 2.6, 0.3, 0.17, 2.9).box(-2.7, 0.24, 3.3, 0.5, 0.34, 0.5, 40, 0, 0, "gray_concrete").box(-2.75, 0.4, 3.45, 0.1, 0.1, 0.1, "yellow_concrete");
        k.barrel(4, 1, 2);
    }
}
