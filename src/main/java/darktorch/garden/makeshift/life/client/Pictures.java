package darktorch.garden.makeshift.life.client;

import darktorch.garden.makeshift.life.Ways;
import darktorch.garden.makeshift.life.abyss.Where;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The page's small drawings, made of the blocks' own pictures and of soot. */
final class Pictures {
    private Pictures() {}

    static final int SOOT = 0xFF1C1918, CREAM = 0xFFFFF8E6, EDGE = 0xFF3A3230, GOLD = 0xFFD9A520, FAINT = 0xFF85776A;

    // ---- A makeshift, and a pile of them ----

    /** How tall one is, standing, and what each block of it is, in the pixels of its own body. */
    static final int TALL = 22;
    private static final int SMALL = 6, BIG = 8, STUB = 2;

    private static TextureAtlasSprite sprite(Block b) {
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet().getParticleMaterial(b.defaultBlockState()).sprite();
    }

    private static void block(GuiGraphicsExtractor g, Block b, int x, int y, int wide, int high) {
        g.blitSprite(RenderPipelines.GUI_TEXTURED, sprite(b), x, y, wide, high);
    }

    /** One of them from the side, looking to the right, its feet on the ground at 0, 0. Sitting, they are out in front of it. */
    private static void somebody(GuiGraphicsExtractor g, List<Block> wears, boolean sits) {
        int low = sits ? 0 : STUB;
        if (sits) g.fill(SMALL / 2, -STUB, SMALL / 2 + 4, 0, SOOT);
        else {
            g.fill(-2, -STUB, 0, 0, SOOT);
            g.fill(1, -STUB, 3, 0, SOOT);
        }
        block(g, wears.get(0), -SMALL / 2, -low - SMALL, SMALL, SMALL);
        block(g, wears.get(1), -SMALL / 2, -low - 2 * SMALL, SMALL, SMALL);
        int brow = -low - 2 * SMALL - BIG;
        block(g, wears.get(2), -BIG / 2, brow, BIG, BIG);
        for (int k = 0; k < 2; k++) {
            int x = -2 + 3 * k;
            g.fill(x, brow + 2, x + 3, brow + 6, CREAM);
            g.fill(x + 1, brow + 3, x + 2, brow + 5, SOOT);
        }
    }

    /** The same, this many times as big as life, with its feet at a place. */
    private static void somebody(GuiGraphicsExtractor g, List<Block> wears, boolean sits, float x, float y, float big) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(big);
        somebody(g, wears, sits);
        g.pose().popMatrix();
    }

    /** How high the tallest totem is drawn, and how big its blocks can be at most however few are in it. */
    static final int HIGHEST = 120;
    private static final float BIGGEST = 1;

    /** A crew's totem, on the ground at a place, {@code grows} of as big as it can be. How high it is. */
    static float totem(GuiGraphicsExtractor g, List<Block> wears, int x, int y, float grows) {
        int many = wears.size() / 3;
        if (many == 0) return 0;
        float big = Math.min(BIGGEST, HIGHEST / (float) (TALL * many)) * grows;
        for (int i = 0; i < many; i++) somebody(g, wears.subList(3 * i, 3 * i + 3), false, x, y - i * TALL * big, big);
        return many * TALL * big;
    }

    // ---- Sit, and stay ----

    /** How big the picture is. */
    static final int SIT_WIDE = 170, SIT_HIGH = 46;
    private static final float LIFE = 1.5f;
    private static final int PIPS = 10, AROUND = 6;
    /** Milliseconds a hand is seen held on it, and then lifted for. */
    private static final int HELD = 1000, LIFTED = 800;
    private static final List<Block> WEARS = List.of(Blocks.HAY_BLOCK, Blocks.OAK_LOG, Blocks.PUMPKIN);

    /** A hand held on one until the ring is full, which sits it down, and on one that sits, which gets it up. */
    static void sit(GuiGraphicsExtractor g, int x, int y, long millis) {
        int ground = y + SIT_HIGH - 3, apart = 82;
        long t = millis % (HELD + LIFTED);
        int full = t < HELD ? (int) (t * PIPS / HELD) : PIPS;
        for (int k = 0; k < 2; k++) {
            int at = x + 34 + k * (apart + 14);
            g.fill(at - 16, ground, at + 20, ground + 1, FAINT);
            somebody(g, WEARS, k == 1, at, ground, LIFE);
            hand(g, at - 9, ground - (k == 0 ? 17 : 14));
            ring(g, at - 22, ground - 30, full);
        }
        // From one to the other, and back.
        int mid = x + 34 + apart / 2 + 3;
        arrow(g, mid, ground - 24, 90, SOOT);
        arrow(g, mid, ground - 10, -90, SOOT);
    }

    /** A player's hand, from the left, and the end of the sleeve. */
    private static void hand(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x - 14, y - 4, x + 5, y + 4, EDGE);
        g.fill(x - 13, y - 3, x - 8, y + 3, FAINT);
        g.fill(x - 8, y - 3, x + 4, y + 3, 0xFFD8A47F);
    }

    /** So much of a second gone. */
    private static void ring(GuiGraphicsExtractor g, int x, int y, int full) {
        for (int i = 0; i < PIPS; i++) {
            float a = Mth.TWO_PI * i / PIPS;
            int px = x + Math.round(Mth.sin(a) * AROUND), py = y - Math.round(Mth.cos(a) * AROUND);
            g.fill(px - 1, py - 1, px + 1, py + 1, i < full ? SOOT : 0xFFC9B994);
        }
    }

    // ---- Which way ----

    /** An arrow about its own middle, turned this far to the right from straight up. */
    static void arrow(GuiGraphicsExtractor g, int x, int y, float turned, int colour) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().rotate(turned * Mth.DEG_TO_RAD);
        for (int i = 0; i < 5; i++) g.fill(-1 - i, -6 + i, 1 + i, -5 + i, colour);
        g.fill(-1, -1, 1, 6, colour);
        g.pose().popMatrix();
    }

    /** Whether a place, as the page was told of it, is where the player is now: in the same dimension, and on the same floor of the Abyss. */
    static boolean near(CompoundTag place) {
        LocalPlayer p = Minecraft.getInstance().player;
        return p != null && p.level().dimension().identifier().toString().equals(place.getStringOr("in", "")) && Where.floor(p.level().dimension(), p.getX(), p.getZ()) == place.getIntOr("floor", -1);
    }

    static @Nullable Vec3 at(CompoundTag place) {
        return place.read("at", Vec3.CODEC).orElse(null);
    }

    /** From where they stand, and as they turn: an arrow, with a mark beside it if it is well above them or well below; or a spot, if it is right here. */
    static void points(GuiGraphicsExtractor g, int x, int y, Vec3 to, int colour) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return;
        double dx = to.x - p.getX(), dy = to.y - p.getY(), dz = to.z - p.getZ();
        if (Ways.here(dx, dz)) g.fill(x - 2, y - 2, x + 2, y + 2, colour);
        else arrow(g, x, y, Ways.turned(p.getX(), p.getZ(), p.getYRot(), to.x, to.z), colour);
        int steep = Ways.steep(dx, dy, dz);
        if (steep != 0) for (int i = 0; i < 3; i++) {
            int row = y - steep * (4 - i);
            g.fill(x + 10 - i, row, x + 11 - i, row + 1, colour);
            g.fill(x + 10 + i, row, x + 11 + i, row + 1, colour);
        }
    }

    // ---- Somewhere else ----

    private record Look(String block, int high, int low) {}

    /** The ground and the sky of each floor of the Abyss, in the order of their numbers. */
    private static final Look[] FLOORS = {new Look("darktorch:crownstone", 0xFFF4F1EA, 0xFFD9D4CB), new Look("darktorch:starry_sagestone", 0xFF0B1030, 0xFF35457F), new Look("darktorch:nightstone", 0xFF07070C, 0xFF2A2536),
            new Look("minecraft:stone", 0xFF55555A, 0xFF8B8B90), new Look("darktorch:mercystone", 0xFF7FB0D8, 0xFFD5E8F2), new Look("darktorch:wrathstone", 0xFF3A0A08, 0xFFB03A1E), new Look("darktorch:gilt_marble", 0xFFE0A93A, 0xFFFBE6A8),
            new Look("darktorch:dry_moss", 0xFFC07A8E, 0xFFEBC9A0), new Look("darktorch:hall_flagstone", 0xFF4A2C1C, 0xFFB57C46), new Look("darktorch:violet_rock", 0xFF241848, 0xFF8D74C4),
            new Look("darktorch:kingdomstone", 0xFF2B2430, 0xFF9A7B52), new Look("darktorch:kingdomstone", 0xFF2B2430, 0xFF9A7B52), new Look("darktorch:kingdomstone", 0xFF2B2430, 0xFF9A7B52), new Look("minecraft:moss_block", 0xFF8FCBE8, 0xFFFFF4CF)};
    private static final Look OVERWORLD = new Look("minecraft:moss_block", 0xFF6FA8E8, 0xFFBFDCF5), NETHER = new Look("minecraft:netherrack", 0xFF260505, 0xFF6E1B12), END = new Look("minecraft:end_stone", 0xFF0B0712, 0xFF2A2036),
            ELSEWHERE = new Look("minecraft:stone", 0xFF777777, 0xFFBBBBBB);
    /** How big these are, frame and all. */
    static final int PLACE = 16;

    /** A small picture of a floor of the Abyss, or, for -1, of another dimension. */
    static void place(GuiGraphicsExtractor g, int x, int y, String dimension, int floor) {
        Look l = floor >= 0 ? FLOORS[Math.min(floor, FLOORS.length - 1)] : switch (dimension) {
            case "minecraft:overworld" -> OVERWORLD;
            case "minecraft:the_nether" -> NETHER;
            case "minecraft:the_end" -> END;
            default -> ELSEWHERE;
        };
        g.fill(x, y, x + PLACE, y + PLACE, EDGE);
        g.fillGradient(x + 1, y + 1, x + PLACE - 1, y + 8, l.high, l.low);
        Block ground = BuiltInRegistries.BLOCK.getValue(Identifier.parse(l.block));
        for (int k = 0; k < 2; k++) block(g, ground, x + 1 + 7 * k, y + 8, 7, 7);
    }

    // ---- Friends ----

    static void line(GuiGraphicsExtractor g, float x, float y, float toX, float toY, int colour) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().rotate((float) Math.atan2(toY - y, toX - x));
        g.fill(0, 0, Math.round((float) Math.hypot(toX - x, toY - y)), 1, colour);
        g.pose().popMatrix();
    }

    static void star(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x + 1, y, x + 2, y + 3, GOLD);
        g.fill(x, y + 1, x + 3, y + 2, GOLD);
    }
}
