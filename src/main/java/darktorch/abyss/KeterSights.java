package darktorch.abyss;

import net.minecraft.core.Direction;

/**
 * Those of Keter's finds that are one thing by itself on an island. The ground here is nearly white, so each of them has something dark or something
 * coloured in it, and is big enough to be known from the next island over. First drafts by Opus: they need Astra's review.
 */
final class KeterSights {
    private KeterSights() {}

    private static final String BRICK = "crownstone_bricks", POLISHED = "polished_crownstone", HALO = "halo_stone", ASH = "pale_ash[layers=3]|pale_ash[layers=5]|pale_ash[layers=2]", GOLD = "gold_block";

    /** Whoever this was, they burned where they knelt, and the light behind their head has set hard. */
    static void kneeling(Kit k) {
        k.chest(0, 1, 5, Direction.SOUTH).disc(0, 0, 4.4, 0, "packed_ash").ring(0, 0, 3.6, 5.2, 1, ASH + "|").disc(0, 0, 1, 1, "smooth_basalt");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 6.6);
        Model.kneeling(m, 13, "smooth_basalt", "light_gray_concrete", "polished_basalt[axis=y]");
        // Where it still glows.
        for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 4; j++) m.box(s * (0.2 + j % 2 * 0.07), 0.62 - j * 0.09, 0.06 + j * 0.03, 0.1, 0.03, 0.12, j * 40, 20, s * (20 + j * 12), "black_concrete_powder").box(s * (0.19 + j % 2 * 0.05), 0.59 - j * 0.09, 0.1 + j * 0.03, 0.09, 0.016, 0.1, j * 40, 20, s * (20 + j * 12), "magma_block");
        // What came off them, behind.
        for (int j = 0; j < 11; j++) m.box((j - 5) * 0.075, 0.012 + j % 3 * 0.006, -0.72 - Math.cos((j - 5) * 0.3) * 0.12, 0.09, 0.03, 0.3, (j - 5) * -14, 0, 0, j % 2 == 0 ? "black_concrete_powder" : "gray_concrete_powder");
        m.box(0.1, 0.42, 0.2, 0.03, 0.3, 0.02, 0, 13, 14, "magma_block").box(-0.16, 0.14, 0.215, 0.2, 0.03, 0.02, 0, 0, 12, "magma_block");
        Model h = m.part(0, 0.84, -0.02, 0, 104, 0, 1);
        h.hoop(0, 0, 0, 0.36, 0, 360, 16, 0.07, 0.05, GOLD);
        for (int j = 0; j < 12; j++) h.box(Math.cos(j * Math.PI / 6) * 0.49, 0, Math.sin(j * Math.PI / 6) * 0.49, j == 2 || j == 7 ? 0.08 : 0.17, 0.03, 0.03, -30 * j, 0, 0, GOLD);
    }

    /** The thorn bleeds. It has been doing it for so long that there's a pool. */
    static void goldDrop(Kit k) {
        k.bar(0, 0, -4, 0, 8, -3, 1.3, "crownwood_log[axis=y]").bar(0, 8, -3, 0, 12, 0, 1, "crownwood_log[axis=z]").bar(0, 12, 0, 0, 11, 3, 0.5, "crownwood_log[axis=z]").set(0, 10, 3, "crownwood_thorn[facing=down]").set(-1, 5, -4, "crownwood_thorn[facing=west]").set(1, 8, -3, "crownwood_thorn[facing=east]").set(0, 13, -1, "crownwood_thorn[facing=up]");
        k.disc(0, 3, 3.6, 0, "crownstone").disc(0, 3, 2.6, 0, "crownstone_brick_slab");
        // About to fall: round below, and drawn out to a thread above.
        Model m = new Model(k, 0, 6.6, 3, 0, 0, 0, 1);
        m.globe(0, 0, 0, 2, GOLD).box(0, 0.95, 0, 1.2, 0.8, 1.2, 45, 0, 0, GOLD).box(0, 1.6, 0, 0.75, 0.9, 0.75, GOLD).box(0, 2.4, 0, 0.4, 1, 0.4, 45, 0, 0, GOLD).rod(0, 2.6, 0, 0, 3.8, 0, 0.18, GOLD).box(-0.52, 0.3, 0.86, 0.3, 0.5, 0.3, "white_concrete");
        // The pool, the rings on it, and a splash.
        for (int j = 0; j < 4; j++) k.loose(0, 0.82, 3, GOLD, j * 22.5, 0, 0, 5, 0.1 + j * 0.002, 2.1);
        Model p = new Model(k, 0, 0.92, 3, 0, 0, 0, 1);
        p.hoop(0, 0, 0, 1.2, 0, 360, 12, 0.14, 0.14, "yellow_concrete").hoop(0, 0, 0, 2.1, 0, 360, 16, 0.12, 0.1, "yellow_concrete");
        for (int j = 0; j < 6; j++) p.globe(Math.cos(j * 1.05) * 0.75, 0.6 + j % 3 * 0.35, Math.sin(j * 1.05) * 0.75, 0.24, GOLD);
    }

    /** Swung once more, and never put out. */
    static void censer(Kit k) {
        k.disc(0, 0, 3.6, 0, POLISHED).ring(0, 0, 2.7, 3.6, 0, BRICK).box(-4, 1, -1, -2, 1, 1, BRICK).col(-3, 0, 2, 9, "crownstone_pillar[axis=y]").set(-3, 10, 0, HALO).box(-2, 10, 0, 0, 10, 0, HALO).set(-2, 9, 0, "crownstone_brick_stairs[facing=west,half=top]");
        Model m = new Model(k, 0, 10, 0, 0, 0, 13, 1);
        for (int j = 0; j < 3; j++) {
            double a = j * Math.PI * 2 / 3 + 0.5;
            m.rod(0, 0, 0, Math.cos(a) * 1.2, -4.4, Math.sin(a) * 1.2, 0.5, "iron_chain[axis=y]");
        }
        m.rod(0, 0, 0, 0, -3, 0, 0.5, "iron_chain[axis=y]");
        // The lid, the fire that shows between, and the bowl on its foot.
        m.globe(0, -3, 0, 0.4, GOLD).box(0, -3.4, 0, 0.8, 0.5, 0.8, 45, 0, 0, GOLD).box(0, -3.85, 0, 1.6, 0.5, 1.6, GOLD).box(0, -3.85, 0, 1.6, 0.48, 1.6, 45, 0, 0, GOLD);
        m.box(0, -4.35, 0, 1.6, 0.55, 1.6, "shroomlight").box(0, -4.35, 0, 1.6, 0.53, 1.6, 45, 0, 0, "magma_block");
        m.hoop(0, -4.65, 0, 1.25, 0, 360, 10, 0.3, 0.3, GOLD).box(0, -5.1, 0, 2, 0.8, 2, GOLD).box(0, -5.1, 0, 2, 0.78, 2, 45, 0, 0, GOLD).box(0, -5.6, 0, 1.2, 0.4, 1.2, GOLD).box(0, -5.9, 0, 1.6, 0.2, 1.6, 45, 0, 0, GOLD);
        k.set(-1, 5, 0, "minecraft:light[level=13]").set(1, 1, 0, "campfire[lit=true,signal_fire=true]").set(-1, 1, 2, "candle[candles=3,lit=true]");
    }
}
