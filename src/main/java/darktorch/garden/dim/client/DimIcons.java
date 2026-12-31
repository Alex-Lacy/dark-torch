package darktorch.garden.dim.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.client.Shaders;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/**
 * What a Dim draws in the air in chalk while it asks for something (the Dark Room spec, section 17.5), and its paw's print on the glass. The numbers are
 * those of {@link darktorch.garden.dim.Dim#ASK}. First draft art; needs Astra review.
 */
final class DimIcons {
    private DimIcons() {}

    private static final int CHALK = 0xFFE8C4;
    /** c chalk, d fainter chalk, y and o the colours of a fire, r and b two flags, e an eye, w white. */
    private static final String[][] ICONS = {
            // A Run: two flags crossed.
            {
                    ".rrrrc.....cbbbb.",
                    "rrrrrc.....cbbbbb",
                    ".rrrrrc...cbbbbb.",
                    "rrrrrrc...cbbbbbb",
                    ".rr..c.c.c.c..bb.",
                    ".......ccc.......",
                    "........c........",
                    ".......c.c.......",
                    "......c...c......",
                    ".....c.....c....."},
            // A ride: somebody's eyes in a lantern.
            {
                    ".....ccc.....",
                    "....c...c....",
                    "...ccccccc...",
                    "..c.......c..",
                    "..c..yy...c..",
                    "..c.e..e..c..",
                    "..c.e..e..c..",
                    "..c..oo...c..",
                    "..c.oooo..c..",
                    "..ccccccccc.."},
            // A show: a torch.
            {
                    "..y....y....y..",
                    "...y..yyy..y...",
                    "......yoy......",
                    ".yy..yooy..yy..",
                    "......ooo......",
                    "......ccc......",
                    "...y..ccc..y...",
                    "..y...ccc...y..",
                    "......ccc......",
                    "......ccc......"},
            // Its flame passed on: a candle, not lit yet. It stands on the floor of the next cell.
            {
                    "...y...",
                    "..y.y..",
                    "..y.y..",
                    "...y...",
                    "...d...",
                    ".ccccc.",
                    ".c...c.",
                    ".cc..c.",
                    ".cc..c.",
                    ".c...c.",
                    ".c...c.",
                    ".c...c.",
                    ".ccccc."},
            // A note block.
            {
                    ".............ww..",
                    ".............w.w.",
                    "ccccccccccc..w...",
                    "c.........c.ww...",
                    "c....cc...c.ww...",
                    "c....c.c..c......",
                    "c....c....c......",
                    "c..ccc....c......",
                    "c..ccc....c......",
                    "ccccccccccc......"},
            // A lectern, with a book open on it.
            {
                    ".wwwwww.wwwwww.",
                    "wwddddwwwddddww",
                    "wwwwwwwwwwwwwww",
                    "wwddddwwwddddww",
                    "wwwwwww.wwwwwww",
                    "..ccccccccccc..",
                    "......ccc......",
                    "......ccc......",
                    "....ccccccc...."},
            // A lesson: a small one, an arrow, and one jumping high.
            {
                    "........www",
                    "........w.w",
                    "........www",
                    "...........",
                    "....y...c.c",
                    "ww...y...c.",
                    "ww.yyyy....",
                    ".....y.....",
                    "....y......"},
            // What a caller wants of a course. Three low dark lights in a row, and the jump over them.
            {
                    "..d...d...d.....",
                    ".d.d.d.d.d.d....",
                    "d...d...d...d...",
                    "............d.d.",
                    ".............d..",
                    "................",
                    "..ppp.ppp.ppp...",
                    "..pPp.pPp.pPp...",
                    "..ppp.ppp.ppp...",
                    "...c...c...c....",
                    "...c...c...c....",
                    "...c...c...c...."},
            // Two lit torches to stop at.
            {
                    "..y.......y..",
                    "y...y...y...y",
                    "..y.......y..",
                    ".yoy.....yoy.",
                    ".yoy.....yoy.",
                    ".ooo.....ooo.",
                    "..c.......c..",
                    "..c.......c..",
                    "..c.......c..",
                    "..c.......c..",
                    "..c.......c.."},
            // A stretch where nothing shines: two eyes in it.
            {
                    ".cccccccccccc.",
                    "cppppppppppppc",
                    "cppppppppppppc",
                    "cppppppppppppc",
                    "cppeeppppeeppc",
                    "cppeeppppeeppc",
                    "cppppppppppppc",
                    "cppppppppppppc",
                    "cppppppppppppc",
                    ".cccccccccccc."},
            // One of each: a dark light, a torch, water, and the dark.
            {
                    "..ppp.......y....",
                    "..pPp......yoy...",
                    "..ppp......yoy...",
                    "...c.......ooo...",
                    "...c........c....",
                    "...c........c....",
                    "...c........c....",
                    ".................",
                    "........d........",
                    ".................",
                    ".b..b..b.ccccccc.",
                    "b.bb.bb..cpppppc.",
                    ".........cpepepc.",
                    ".b..b..b.cpepepc.",
                    "b.bb.bb..cpppppc.",
                    ".........ccccccc."}};
    /** A paw on glass. */
    private static final String[] PAW = {
            "...##..##...",
            ".#.##..##.#.",
            "##.......###",
            "##..####..##",
            "...######...",
            "..########..",
            "..########..",
            "...######..."};

    private static int colour(char c) {
        return switch (c) {
            case 'y' -> 0xFFE070;
            case 'o' -> 0xFF9A30;
            case 'r' -> 0xFF6A50;
            case 'b' -> 0x60B8FF;
            case 'e' -> 0xFFFFFF;
            case 'w' -> 0xF4F0FF;
            case 'd' -> 0x9C8A78;
            case 'p' -> 0x5A2C8C;
            case 'P' -> 0x1A0A30;
            default -> CHALK;
        };
    }

    /** The drawing of its ask. The pose is in the middle of the floor of its cell, facing the room, one block to one. */
    static void draw(DimPose p, PoseStack pose, SubmitNodeCollector collector) {
        if (p.icon < 0 || p.icon >= ICONS.length || p.iconLit < 0.03f) return;
        String[] of = ICONS[p.icon];
        int w = of[0].length(), h = of.length, all = 0;
        for (String row : of) for (int i = 0; i < w; i++) if (row.charAt(i) != '.') all++;
        int shown = Math.round(all * p.iconDrawn), last = shown;
        boolean low = p.icon == 3 || p.icon > DimRaised.LESSON;
        // One in the next cell stands on the floor of it; the rest hang over its head, under the ceiling.
        float px = low ? 1.7f : p.icon == DimRaised.LESSON ? 1.2f : 1.42f, top = low ? h * px + 0.5f : 31;
        for (int pass = 0; pass < 2; pass++) {
            var type = pass == 0 ? RenderTypes.entityCutout(Shaders.WHITE) : RenderTypes.eyes(Shaders.WHITE);
            collector.order(5 + pass).submitCustomGeometry(pose, type, (at, vc) -> {
                int n = 0;
                // Down each column in turn, as a paw going across would draw it.
                for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) {
                    char c = of[j].charAt(i);
                    if (c == '.' || n++ >= last) continue;
                    square(at, vc, p.iconX + (i - (w - 1) / 2f) * px, top - (j + 0.5f) * px, px * 1.02f, DimLook.lit(colour(c), p.iconLit * (last - n < 4 && p.iconDrawn < 1 ? 1.5f : 0.95f)), low ? -0.3f : -0.47f);
                }
            });
        }
    }

    /** What a paw leaves on the glass, in the colour of its belly; still warm while the paw is there. */
    static void print(DimRenderer.State s, PoseStack pose, SubmitNodeCollector collector, float front) {
        float much = s.p.print;
        if (much < 0.03f) return;
        int rgb = s.belly;
        Shaders.light(collector.order(DimFx.LAST), pose, (at, vc) -> {
            // It is only seen whole once the paw has gone from it.
            float x = 0.37f, y = 0.5f, z = -front, px = 1.15f / 32, bare = s.of.into > 44 ? 1 : 0.55f;
            for (int j = 0; j < PAW.length; j++) for (int i = 0; i < PAW[j].length(); i++) if (PAW[j].charAt(i) == '#') {
                float cx = x + (i - 5.5f) * px, cy = y + (3.5f - j) * px, h = px / 2;
                quad(at, vc, cx - h, cy - h, cx + h, cy + h, z, DimGrown.mix(rgb, 0xFFFFFF, 0.45f), (int) (225 * much * bare));
            }
            for (int i = 0; i < 16; i++) for (int v = 0; v < 8; v++) {
                int j = v < 4 ? v : 7 - v;
                float c = (i + (j == 1 || j == 2 ? 1 : 0)) * Mth.TWO_PI / 16, r = j < 2 ? 0 : 0.3f;
                vc.addVertex(at, -(x + Mth.cos(c) * r), y + Mth.sin(c) * r, z + 0.002f).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, j < 2 ? (int) (100 * much) : 0);
            }
        });
    }

    private static void quad(PoseStack.Pose at, VertexConsumer vc, float x0, float y0, float x1, float y1, float z, int rgb, int a) {
        for (int v = 0; v < 8; v++) {
            int j = v < 4 ? v : 7 - v;
            vc.addVertex(at, -(j == 1 || j == 2 ? x1 : x0), j > 1 ? y1 : y0, z).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, a);
        }
    }

    private static void square(PoseStack.Pose at, VertexConsumer vc, float x, float y, float big, int argb, float z) {
        float h = big / 2;
        for (int i = 0; i < 4; i++) {
            float cx = x + (i == 0 || i == 1 ? -h : h), cy = y + (i == 1 || i == 2 ? h : -h);
            vc.addVertex(at, -cx / 32, cy / 32, z).setColor(argb).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.pack(15, 15)).setNormal(at, 0, 0, -1);
        }
    }
}
