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
 * The eleven patterns a belly can have from things of the Abyss (the Dark Room spec, section 10), one for each floor, Keter 1 to Malkuth
 * 11: worked out pixel by pixel as they move, over whatever colour the belly is. Those that flicker are turned down by the player's own
 * flash slider. First draft art; needs Astra review.
 */
final class DimBelly {
    private DimBelly() {}

    static final int ASH = 1, FRECKLES = 2, TIDE = 3, DRAINED = 4, WET = 5, FLAME = 6, HEART = 7, CREEPER = 8, RULED = 9, MOON = 10, LAMP = 11, LEVEL = 12;
    private static final String[] HEARTS = {".##.##.", "#######", "#######", ".#####.", "..###..", "...#..."};

    /** Draws it on a belly so many pixels wide and high, whose front is that far forward of the middle of the body. */
    static void draw(SubmitNodeCollector collector, PoseStack pose, PoseStack.Pose at, DimRenderer.State s, int wide, int high, float front) {
        int[] ink = new int[wide * high];
        for (int y = 0; y < high; y++) {
            int row = high - 1 - y, in = row == high - 1 ? wide > 8 ? 3 : 2 : row >= high - (wide > 8 ? 3 : 2) ? 1 : 0;
            for (int x = 0; x < wide; x++) {
                if (x < in || x >= wide - in) continue;
                // How many pixels in from the edge of the belly it is. The floor isn't an edge.
                int edge = Math.min(Math.min(x - in, wide - 1 - in - x), y == 0 || in > 0 && (x < in + 2 || x >= wide - in - 2) ? 0 : y);
                ink[y * wide + x] = DimLook.lit(colour(s, x, y, wide, high, edge), s.bright);
            }
        }
        for (int pass = 0; pass < 2; pass++) {
            var type = pass == 0 ? RenderTypes.entityCutout(Shaders.WHITE) : RenderTypes.eyes(Shaders.WHITE);
            collector.order(pass * 5).submitCustomGeometry(pose, type, (p, vc) -> {
                for (int i = 0; i < ink.length; i++) {
                    if (ink[i] == 0) continue;
                    float x = (i % wide - wide / 2f) / 16, y = (i / wide - high) / 16f, z = -(front + 0.12f) / 16, d = 1 / 16f;
                    corner(at, vc, x, y, z, ink[i]);
                    corner(at, vc, x, y + d, z, ink[i]);
                    corner(at, vc, x + d, y + d, z, ink[i]);
                    corner(at, vc, x + d, y, z, ink[i]);
                }
            });
        }
    }

    private static void corner(PoseStack.Pose at, VertexConsumer vc, float x, float y, float z, int argb) {
        vc.addVertex(at, x, y, z).setColor(argb).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.pack(15, 15)).setNormal(at, 0, 0, -1);
    }

    private static int mix(int a, int b, float k) {
        k = Mth.clamp(k, 0, 1);
        int out = 0;
        for (int i = 16; i >= 0; i -= 8) out = out << 8 | (int) Mth.lerp(k, a >> i & 255, b >> i & 255);
        return out;
    }

    private static int dim(int a, float k) {
        return mix(0, a, k);
    }

    /** x from the viewer's left and y from the top, in pixels. */
    private static int colour(DimRenderer.State s, int x, int y, int w, int h, int edge) {
        float t = s.of.now + s.of.id * 13 % 97, flash = DimPage.flash(), up = (h - y - 0.5f) / h, mid = x + 0.5f - w / 2f;
        int own = dim(s.belly, edge == 0 ? 0.76f : edge == 1 ? 0.9f : 1);
        switch (s.pattern == 0 ? LEVEL : s.pattern) {
            case ASH -> {
                // White, with a rim as dark as Keter's sky, and ash coming down inside it.
                if (edge == 0) return 0x241C34;
                for (int i = 0; i < 5; i++) {
                    float fall = (t / 9 + i * 37) % (h + 3) - 1;
                    if ((int) fall == y && Math.floorMod(i * 5 + (int) (t / 31 + i) % 2, w - 2) + 1 == x) return 0x8C869C;
                }
                return edge == 1 ? 0xC9C4DA : 0xF6F4FF;
            }
            case FRECKLES -> {
                for (int i = 0; i < 9; i++) {
                    int fx = 1 + (int) (DimPose.chance(i, 3) * (w - 2.01f)), fy = 1 + (int) (DimPose.chance(i, 8) * (h - 1.5f));
                    float lit = Math.max(0, DimPose.wave(t + i * 29, 46 + i * 7)), star = lit * lit;
                    int far = Math.abs(fx - x) + Math.abs(fy - y);
                    if (far == 0) return mix(0xC4CEE8, 0xFFFFFF, star);
                    if (far == 1 && star > 0.55f) return mix(own, 0xFFFFFF, 0.75f * star * (0.4f + 0.6f * flash));
                }
                return dim(own, 0.82f);
            }
            case TIDE -> {
                float level = 0.48f + 0.3f * DimPose.wave(t, 210) + 0.05f * DimPose.wave(t + x * 7, 60) + 0.03f * DimPose.wave(t - x * 11, 37);
                if (Math.abs(up - level) < 0.6f / h) return 0xE4F0FF;
                if (up > level) return own;
                return mix(dim(own, 0.5f), 0x587CA8, 0.72f + 0.1f * DimPose.wave(t + x * 9 + y * 23, 70));
            }
            case DRAINED -> {
                // The colour runs out at the bottom, stays away, and comes back up.
                float c = t % 220, level = c < 70 ? 1 - c / 70 : c < 110 ? -0.1f : c < 180 ? (c - 110) / 70 : 1.1f;
                float grey = ((own >> 16 & 255) * 0.3f + (own >> 8 & 255) * 0.59f + (own & 255) * 0.11f) / 255;
                int gone = dim(0xB4B0BC, 0.42f + 0.4f * grey);
                float wob = level + 0.05f * DimPose.wave(x * 13 + t, 40);
                return up < wob ? Math.abs(up - wob) < 0.7f / h ? mix(own, 0xFFFFFF, 0.35f) : own : gone;
            }
            case WET -> {
                float sheen = (x + y * 1.5f - t * 0.42f) % 26;
                if (sheen < 0) sheen += 26;
                int c = sheen < 2 ? mix(own, 0xFFFFFF, 0.72f) : sheen > 4 && sheen < 5 ? mix(own, 0xFFFFFF, 0.4f) : mix(own, 0x3070E0, 0.24f);
                for (int i = 0; i < 3; i++) {
                    int dx = (int) ((i + 0.5f) * w / 3) + (i == 1 ? 1 : -1);
                    float drop = (t / 7 + i * 9.3f) % (h + 7) - 2, tail = drop - y;
                    if (x == dx && tail >= 0 && tail < 4) return tail < 1 ? 0xF0FAFF : mix(0xA0D8FF, c, tail / 5);
                    if (x == dx + 1 && tail >= 0 && tail < 1) return 0x90C8FF;
                }
                return c;
            }
            case FLAME -> {
                float go = t * (0.35f + 0.65f * flash), high = 0.62f + (0.1f + 0.1f * flash) * DimPose.wave(go + x * 9, 13) + (0.05f + 0.09f * flash) * DimPose.wave(go - x * 17, 7.3f) - 0.34f * Math.abs(mid) / (w / 2f);
                if (up < high * 0.42f) return mix(own, 0xFFF6C0, 0.86f);
                if (up < high * 0.74f) return mix(own, 0xFFB030, 0.62f);
                if (up < high) return mix(own, 0xFF4A20, 0.6f);
                return mix(dim(own, 0.34f), 0x601020, 0.45f);
            }
            case HEART -> {
                // Two beats and a rest.
                float c = t % 44, beat = Math.max(DimPose.during(c, 0, 8, 3), 0.7f * DimPose.during(c, 10, 18, 3)), big = (h >= 10 && w >= 12 ? 1.25f : w < 8 ? 0.72f : 1) * (0.92f + 0.26f * beat);
                int hx = Mth.floor(mid / big + 3.5f), hy = Mth.floor((y - h * 0.54f + 0.5f) / big + 3);
                if (hy >= 0 && hy < 6 && hx >= 0 && hx < 7 && HEARTS[hy].charAt(hx) == '#') return mix(0xFFC428, 0xFFF4B8, beat * (0.4f + 0.6f * flash) + (hy < 2 && hx == 1 ? 0.5f : 0));
                return mix(dim(own, 0.62f), own, beat);
            }
            case CREEPER -> {
                // It creeps up from both corners, and at the top of its time is cut back, a row at a time.
                float c = t % 260, grown = c < 200 ? c / 200 : Math.max(0, 1 - (int) ((c - 200) / 8) * 0.2f), side = Math.abs(mid) / (w / 2f);
                float reach = grown * (0.35f + 0.75f * side) + 0.1f * DimPose.wave(x * 23, 31) * grown;
                if (up < reach) {
                    boolean leaf = (x * 5 + y * 3) % 7 < 2;
                    if (up > reach - 1f / h) return c > 200 ? 0xF0FFD8 : 0xA8F070;
                    return leaf ? 0x7CDC4C : 0x2F9A3C;
                }
                return own;
            }
            case RULED -> {
                // Paper, ruled in the belly's own colour, and a line of writing that fills in along the rules.
                int gap = 3, line = y / gap, rows = Math.max(1, h / gap);
                if (edge == 0) return own;
                if (y % gap == gap - 1) return own;
                float pen = t / 5 % ((w + 4) * rows + 40);
                int here = line * (w + 4) + x;
                if (y % gap == 1 && here < pen && (x * 7 + line * 5) % 9 > 3 && x > 1 && x < w - 2) return here > pen - 2 ? 0x201828 : 0x6A5C78;
                return mix(own, 0xFBF6E8, 0.93f);
            }
            case MOON -> {
                // The moon outside, as it is tonight, in a sky of the belly's own colour.
                float r = Math.min(w * 0.44f, h * 0.42f), dy = y + 0.5f - h * 0.5f, far = mid * mid + dy * dy;
                if (far > r * r) {
                    boolean star = (x * 11 + y * 17) % 23 == 0 && DimPose.wave(t + x * 31, 80) > -0.3f;
                    return star ? 0xF4F0FF : dim(own, 0.5f);
                }
                // 0 is full and 4 new. It loses its light from the viewer's left, and gets it back from there.
                float half = Mth.sqrt(Math.max(0, r * r - dy * dy)), side = (float) Math.cos(s.moon * Math.PI / 4) * half;
                boolean bright = s.moon == 0 || s.moon != 4 && (s.moon < 4 ? mid > -side : mid < side);
                if (!bright) return mix(dim(own, 0.28f), 0x3C3854, 0.6f);
                return (x * 3 + y * 5) % 11 == 0 ? 0xCFC8E0 : 0xF8F4FF;
            }
            case LAMP -> {
                // A lamp: hot in the middle, and it pushes light out into the cell. The halo behind it is made larger to match.
                float far = (float) Math.hypot(mid / (w / 2f), (y + 0.5f - h * 0.5f) / (h / 2f)), push = 0.5f + 0.5f * DimPose.wave(t - far * 16, 64);
                return mix(mix(own, 0xFFF6DC, 0.95f - 0.75f * far), 0xFFD890, 0.35f * push * far);
            }
            case LEVEL -> {
                // What it has drunk, up to a line that slops about as it moves (17.1, Thirst).
                float line = s.level + 0.012f * s.p.roll * mid / w * 4 + 0.025f * DimPose.wave(t + x * 9, 34);
                if (Math.abs(up - line) < 0.6f / h) return mix(own, 0xFFFFFF, 0.6f);
                return up > line ? mix(dim(own, 0.3f), 0x2C2438, 0.35f) : own;
            }
            default -> {
                return own;
            }
        }
    }
}
