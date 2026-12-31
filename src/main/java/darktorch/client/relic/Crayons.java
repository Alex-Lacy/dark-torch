package darktorch.client.relic;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.relic.ChildsDrawing;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/** A Child's Favor: a player as a small child draws them in crayon, from the skin they wear, hand in hand with herself. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class Crayons {
    private Crayons() {}

    public static final int W = 128, H = 96;
    /** The box of crayons. */
    private static final int[][] BOX = {{40, 36, 40}, {96, 92, 98}, {150, 146, 150}, {206, 202, 200}, {250, 247, 240}, {92, 54, 34}, {140, 88, 52}, {190, 130, 82}, {232, 184, 142}, {248, 214, 184}, {196, 44, 44}, {236, 98, 84},
            {242, 140, 48}, {250, 206, 64}, {166, 196, 72}, {64, 142, 72}, {38, 92, 60}, {72, 186, 186}, {96, 168, 228}, {52, 96, 190}, {40, 52, 120}, {128, 78, 172}, {196, 136, 210}, {238, 140, 176}, {166, 34, 84}, {74, 34, 34},
            {226, 164, 108}, {160, 190, 146}, {120, 132, 84}, {172, 184, 198}};

    // ---- Whose skin ----

    /** Skins that came from outside, as they came in. */
    private static final Map<Identifier, int[]> KEPT = new ConcurrentHashMap<>();
    private static final Map<Identifier, Drawing> DRAWN = new HashMap<>();
    private static int made;

    /** A finished drawing, and the one crayon used most for each part of the player: hair, face, top, legs, shoes. */
    private record Drawing(Identifier texture, int[] parts) {}

    public static void keep(Identifier texture, NativeImage skin) {
        if (skin.getWidth() == 64 && skin.getHeight() == 64) KEPT.put(texture, skin.getPixels());
    }

    /** Until a skin has come in, this draws the one the game itself shows for that player. */
    private static @Nullable Drawing of(ResolvableProfile who) {
        Minecraft mc = Minecraft.getInstance();
        Identifier skin = mc.playerSkinRenderCache().getOrDefault(who).playerSkin().body().texturePath();
        Drawing done = DRAWN.get(skin);
        if (done != null || DRAWN.containsKey(skin)) return done;
        DRAWN.put(skin, null);
        CompletableFuture.supplyAsync(() -> {
            int[] px = KEPT.get(skin);
            if (px == null) try (InputStream in = mc.getResourceManager().open(skin); NativeImage im = NativeImage.read(in)) {
                if (im.getWidth() == 64 && im.getHeight() == 64) px = im.getPixels();
            } catch (java.io.IOException e) {
                DarkTorchMod.LOGGER.warn("No crayon drawing of {}: {}", skin, e.toString());
            }
            return px == null ? null : new Page().draw(px);
        }, Util.backgroundExecutor()).thenAcceptAsync(page -> {
            if (page == null) return;
            NativeImage im = new NativeImage(W, H, false);
            for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) im.setPixel(x, y, 0xFF000000 | page.px[y * W + x]);
            Identifier id = DarkTorchMod.id("childs_drawing/" + made++);
            mc.getTextureManager().register(id, new DynamicTexture(() -> "crayon drawing", im));
            DRAWN.put(skin, new Drawing(id, page.parts));
        }, mc);
        return null;
    }

    // ---- In the pack ----

    @SubscribeEvent
    static void tooltips(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(ChildsDrawing.class, Shown::new);
    }

    @SubscribeEvent
    static void tints(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(DarkTorchMod.id("crayon"), Tint.CODEC);
    }

    private record Shown(ChildsDrawing drawing) implements ClientTooltipComponent {
        @Override
        public int getHeight(Font font) {
            return H + 4;
        }

        @Override
        public int getWidth(Font font) {
            return W;
        }

        @Override
        public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor g) {
            Drawing d = of(drawing.who());
            if (d != null) g.blit(RenderPipelines.GUI_TEXTURED, d.texture(), x, y + 1, 0, 0, W, H, W, H);
        }
    }

    /** The small picture's player: 0 hair, 1 face, 2 top, 3 legs, 4 shoes. */
    private record Tint(int part) implements ItemTintSource {
        static final MapCodec<Tint> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Codec.intRange(0, 4).fieldOf("part").forGetter(Tint::part)).apply(i, Tint::new));
        private static final int[] PLAIN = {0x5C3622, 0xBE8252, 0x48BABA, 0x283478, 0x605C62};

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            ResolvableProfile who = stack.get(DataComponents.PROFILE);
            Drawing d = who == null ? null : of(who);
            return 0xFF000000 | (d == null ? PLAIN : d.parts())[part];
        }

        @Override
        public MapCodec<? extends ItemTintSource> type() {
            return CODEC;
        }
    }

    // ---- Held up, or hung on a wall ----

    @SubscribeEvent
    static void sheets(RegisterSpecialModelRendererEvent event) {
        event.register(DarkTorchMod.id("childs_drawing"), Unbaked.CODEC);
    }

    record Unbaked() implements SpecialModelRenderer.Unbaked<Identifier> {
        static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<Identifier> bake(SpecialModelRenderer.BakingContext context) {
            return new Sheet();
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }

    /** The sheet itself, a block wide, with the drawing before and bare paper behind. */
    private static final class Sheet implements SpecialModelRenderer<Identifier> {
        private static final float LOW = 0.125f, HIGH = 0.875f, THIN = 0.004f;

        @Override
        public @Nullable Identifier extractArgument(ItemStack stack) {
            ResolvableProfile who = stack.get(DataComponents.PROFILE);
            Drawing d = who == null ? null : of(who);
            return d == null ? null : d.texture();
        }

        @Override
        public void submit(@Nullable Identifier drawing, PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
            if (drawing == null) return;
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(drawing), (at, out) -> {
                for (int side = 0; side < 2; side++) for (int n = 0; n < 4; n++) {
                    boolean right = side == 0 ? n == 1 || n == 2 : n == 0 || n == 3, up = n > 1;
                    // Behind, a bare corner of the same paper.
                    float u = side == 0 ? right ? 1 : 0 : right ? 0.62f : 0.55f, v = side == 0 ? up ? 0 : 1 : up ? 0.05f : 0.14f;
                    out.addVertex(at, right ? 1 : 0, up ? HIGH : LOW, 0.5f + (side == 0 ? THIN : -THIN)).setColor(-1).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(at, 0, 0, side == 0 ? 1 : -1);
                }
            });
        }

        @Override
        public void getExtents(Consumer<Vector3fc> out) {
            for (int n = 0; n < 4; n++) out.accept(new Vector3f(n & 1, n > 1 ? HIGH : LOW, 0.5f));
        }
    }

    // ---- The drawing ----

    static double hash(long x, long y, long s) {
        int n = (int) (x * 374761393L + y * 668265263L + s * 1274126177L);
        n = (n ^ n >>> 13) * 1274126177;
        return ((n ^ n >>> 16) & 0xffff) / 65536.0;
    }

    static double noise(double x, double y, int s) {
        long a = (long) Math.floor(x), b = (long) Math.floor(y);
        double u = x - a, v = y - b;
        u = u * u * (3 - 2 * u);
        v = v * v * (3 - 2 * v);
        return (hash(a, b, s) * (1 - u) + hash(a + 1, b, s) * u) * (1 - v) + (hash(a, b + 1, s) * (1 - u) + hash(a + 1, b + 1, s) * u) * v;
    }

    /** The nearest crayon in the box, minding the hue more than how light it is. */
    private static int snap(int argb) {
        int r = argb >> 16 & 255, g = argb >> 8 & 255, b = argb & 255, best = 0;
        double least = Double.MAX_VALUE;
        for (int n = 0; n < BOX.length; n++) {
            int[] k = BOX[n];
            double m = (r + k[0]) / 2.0, x = r - k[0], y = g - k[1], z = b - k[2], l = x * 0.3 + y * 0.59 + z * 0.11, d = (2 + m / 256) * x * x + 4 * y * y + (2 + (255 - m) / 256) * z * z - 2.2 * l * l;
            if (d < least) {
                least = d;
                best = n;
            }
        }
        return best;
    }

    /** Where a point lies in a shape: how far across and how far down it, from 0 to 1, or null outside it. */
    private interface Shape {
        double @Nullable [] at(double x, double y);
    }

    private static final class Page {
        final int[] px = new int[W * H], parts = new int[5];
        private final double[] grain = new double[W * H];
        private int[] skin;

        Page() {
            for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
                double gr = grain[y * W + x] = hash(x, y, 1) * 0.55 + noise(x / 1.7, y / 1.7, 2) * 0.45, k = 1 - 0.05 * noise(x / 9.0, y / 9.0, 3) - 0.03 * gr;
                int e = Math.min(Math.min(x, y), Math.min(W - 1 - x, H - 1 - y));
                if (e < 3) k -= 0.05 * (3 - e) * noise(x / 3.0, y / 3.0, 4);
                // Where it was folded.
                for (int f : new int[] {x - W / 2, y - H / 2}) k += f == 0 ? -0.09 : f == 1 ? 0.03 : 0;
                px[y * W + x] = Math.min(255, (int) (246 * k)) << 16 | Math.min(255, (int) (238 * k)) << 8 | Math.min(255, (int) (216 * k));
            }
        }

        /** Crayon takes on the high places of the paper only, the more the harder it's pressed. */
        private void wax(int x, int y, int[] c, double press) {
            if (x < 0 || x >= W || y < 0 || y >= H || grain[y * W + x] > press) return;
            double a = 0.72 + 0.28 * (press - grain[y * W + x]);
            int o = px[y * W + x], out = 0;
            for (int i = 0; i < 3; i++) out = out << 8 | Math.min(255, (int) ((o >> 16 - 8 * i & 255) * (1 - a) + c[i] * a));
            px[y * W + x] = out;
        }

        private void line(double[] at, int[] c, double wide, double press, int seed) {
            Set<Integer> on = new HashSet<>();
            for (int n = 0; n + 3 < at.length; n += 2) {
                double x0 = at[n], y0 = at[n + 1], x1 = at[n + 2], y1 = at[n + 3];
                int steps = Math.max(1, (int) (Math.hypot(x1 - x0, y1 - y0) * 2));
                for (int i = 0; i <= steps; i++) {
                    double k = (double) i / steps, x = x0 + (x1 - x0) * k, y = y0 + (y1 - y0) * k;
                    x += (noise(x / 7, y / 7, 20 + seed) - 0.5) * 2.2;
                    y += (noise(x / 7, y / 7, 40 + seed) - 0.5) * 2.2;
                    double r = wide * (0.8 + 0.4 * noise(x / 5, y / 5, 60 + seed));
                    for (int b = (int) Math.floor(y - r); b <= Math.ceil(y + r); b++) for (int a = (int) Math.floor(x - r); a <= Math.ceil(x + r); a++)
                        if (Math.hypot(a - x, b - y) <= r && a >= 0 && a < W && b >= 0 && b < H) on.add(b * W + a);
                }
            }
            for (int p : on) wax(p % W, p / W, c, press);
        }

        /** Scribbled back and forth, with the crayon each place asks for: a grid of them, the shape's own width and height. */
        private void fill(Shape shape, int[][] grid, double angle, int seed, double press) {
            double ca = Math.cos(angle), sa = Math.sin(angle);
            for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
                double[] at = shape.at(x + (noise(x / 6.0, y / 6.0, seed) - 0.5) * 3, y + (noise(x / 6.0, y / 6.0, seed + 1) - 0.5) * 3);
                if (at == null) continue;
                int[] row = grid[Math.clamp((int) (at[1] * grid.length), 0, grid.length - 1)];
                double q = (x * ca + y * sa) / 2.7 + noise(x / 14.0, y / 14.0, seed + 2) * 1.6, f = q - Math.floor(q);
                wax(x, y, BOX[row[Math.clamp((int) (at[0] * row.length), 0, row.length - 1)]], f > 0.16 ? press * (0.72 + 0.42 * hash((long) Math.floor(q), seed, 5)) : press * 0.42);
            }
        }

        private int pixel(int x, int y, int ox, int oy) {
            int over = skin[oy * 64 + ox];
            return over >>> 24 > 127 ? over : skin[y * 64 + x];
        }

        /** One face of the skin with what's worn over it, in crayons. A child sees areas, not pixels: each place takes the crayon that most of its neighbours have. */
        private int[][] part(int x, int y, int w, int h, int ox, int oy, int calm) {
            int[][] s = new int[h][w];
            for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) s[j][i] = snap(pixel(x + i, y + j, ox + i, oy + j));
            for (; calm > 0; calm--) {
                int[][] t = new int[h][w];
                for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) {
                    Map<Integer, Double> n = new LinkedHashMap<>();
                    for (int b = -1; b <= 1; b++) for (int a = -1; a <= 1; a++) if (j + b >= 0 && j + b < h && i + a >= 0 && i + a < w) n.merge(s[j + b][i + a], a == 0 && b == 0 ? 2 : a * b == 0 ? 1.25 : 0.25, Double::sum);
                    t[j][i] = most(n);
                }
                s = t;
            }
            return s;
        }

        private static int most(Map<Integer, Double> n) {
            int best = 0;
            double top = -1;
            for (var e : n.entrySet()) if (e.getValue() > top) {
                top = e.getValue();
                best = e.getKey();
            }
            return best;
        }

        private static int common(int[][] g, int from, int to) {
            Map<Integer, Double> n = new LinkedHashMap<>();
            for (int j = from; j < to; j++) for (int c : g[j]) n.merge(c, 1.0, Double::sum);
            return most(n);
        }

        private static int[] dark(int c) {
            return Arrays.stream(BOX[c]).map(v -> (int) (v * 0.45)).toArray();
        }

        private static int rgb(int c) {
            return BOX[c][0] << 16 | BOX[c][1] << 8 | BOX[c][2];
        }

        /** An arm, a leg or a body: straight, with its own width at each end, and a dark line round it. */
        private void limb(int[][] g, double x0, double y0, double x1, double y1, double w0, double w1, double angle, int seed) {
            double len = Math.hypot(x1 - x0, y1 - y0), ux = (x1 - x0) / len, uy = (y1 - y0) / len;
            fill((x, y) -> {
                double a = ((x - x0) * ux + (y - y0) * uy) / len, b = (x - x0) * uy - (y - y0) * ux, half = (w0 + (w1 - w0) * a) / 2;
                return a < 0 || a >= 1 || Math.abs(b) >= half ? null : new double[] {b / half / 2 + 0.5, a};
            }, g, angle, seed, 0.74);
            double ax = uy * w0 / 2, ay = -ux * w0 / 2, bx = uy * w1 / 2, by = -ux * w1 / 2;
            line(new double[] {x0 - ax, y0 - ay, x1 - bx, y1 - by, x1 + bx, y1 + by, x0 + ax, y0 + ay, x0 - ax, y0 - ay}, dark(common(g, 0, g.length)), 0.75, 0.8, seed);
        }

        private static final double[] HERE = {0, 0};

        private static Shape disc(double cx, double cy, double rx, double ry) {
            return (x, y) -> (x - cx) * (x - cx) / rx / rx + (y - cy) * (y - cy) / ry / ry < 1 ? HERE : null;
        }

        private static int[][] one(int c) {
            return new int[][] {{c}};
        }

        Page draw(int[] from) {
            skin = from;
            ground();
            boolean slim = skin[20 * 64 + 54] >>> 24 == 0;
            int aw = slim ? 3 : 4;
            int[][] head = part(8, 8, 8, 8, 40, 8, 1), body = part(20, 20, 8, 12, 20, 36, 2), right = part(44, 20, aw, 12, 44, 36, 2), left = part(36, 52, aw, 12, 52, 52, 2), legR = part(4, 20, 4, 12, 4, 36, 2), legL = part(20, 52, 4, 12, 4, 52, 2);
            int hair = snap(pixel(11, 8, 43, 8)), flesh = snap(pixel(12, 13, 44, 13));
            int[] of = {hair, flesh, common(body, 0, 12), common(legR, 0, 9), common(legR, 9, 12)};
            for (int i = 0; i < 5; i++) parts[i] = rgb(of[i]);
            // A great head, a short body, arms like sausages: one hand up, and one in hers.
            limb(legR, 36, 64, 34, 85, 9, 10, 0.3, 101);
            limb(legL, 48, 64, 50, 85, 9, 10, -0.2, 102);
            limb(right, 32, 46, 17, 34, 7, 8, 0.9, 103);
            limb(left, 52, 47, 70, 63, 7, 7, 0.7, 104);
            limb(body, 42, 43, 42, 66, 19, 23, 0.5, 105);
            fill((x, y) -> {
                double a = (x - 41) / 18.5, b = (y - 27) / 16.5;
                return Math.pow(Math.abs(a), 3.2) + Math.pow(Math.abs(b), 3.2) < 1 ? new double[] {a / 2 + 0.5, b / 2 + 0.5} : null;
            }, head, 0.75, 106, 0.74);
            double[] round = new double[58];
            for (int i = 0; i < 29; i++) {
                double t = i / 28.0 * Math.PI * 2, c = Math.cos(t), s = Math.sin(t), r = Math.pow(Math.pow(Math.abs(c), 3.2) + Math.pow(Math.abs(s), 3.2), -1 / 3.2);
                round[2 * i] = 41 + c * r * 18.5;
                round[2 * i + 1] = 27 + s * r * 16.5;
            }
            line(round, dark(hair), 0.9, 0.85, 107);
            // Its eyes, and the smile she gives everyone.
            for (double ex : new double[] {33.5, 48.5}) {
                fill(disc(ex, 29, 4.4, 4.4), one(4), 0.2, 110, 1.1);
                double[] rim = new double[24];
                for (int i = 0; i < 12; i++) {
                    rim[2 * i] = ex + Math.cos(i * 0.6) * 4.4;
                    rim[2 * i + 1] = 29 + Math.sin(i * 0.6) * 4.4;
                }
                line(rim, BOX[0], 0.55, 0.9, 111);
                line(new double[] {ex + 0.4, 29, ex + 0.6, 30.4}, BOX[iris(ex < 40 ? 1 : 5)], 1.8, 1.1, 112);
            }
            line(new double[] {34, 37.5, 38, 40.5, 43, 41, 48, 37.5}, BOX[flesh == 10 || flesh == 11 ? 0 : 10], 0.95, 1, 113);
            herself();
            return this;
        }

        /** The strongest colour about where an eye is, that isn't skin and isn't the white of it. The two needn't match. */
        private int iris(int from) {
            int flesh = pixel(11, 12, 43, 12), best = 0;
            double far = 3000;
            for (int y = 3; y < 5; y++) for (int x = from; x < from + 2; x++) {
                int c = pixel(8 + x, 8 + y, 40 + x, 8 + y), r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
                double d = Mth.square(r - (flesh >> 16 & 255)) + Mth.square(g - (flesh >> 8 & 255)) + Mth.square(b - (flesh & 255));
                if (Math.min(r, Math.min(g, b)) < 190 && d > far) {
                    far = d;
                    best = snap(c);
                }
            }
            return best;
        }

        /** The ground, and a sun, though she has never seen one. */
        private void ground() {
            line(new double[] {4, 87, 30, 85, 62, 88, 95, 85, 124, 88}, BOX[15], 1.4, 0.8, 3);
            for (int i = 0; i < 22; i++) {
                double x = 5 + i * 5.6;
                line(new double[] {x, 88, x + 1.5 + hash(i, 1, 0) * 2, 82 + hash(i, 2, 0) * 3}, BOX[i % 3 != 0 ? 15 : 14], 0.8, 0.8, i);
            }
            fill(disc(116, 10, 10, 10), one(13), 0.6, 9, 0.85);
            for (int i = 0; i < 5; i++) {
                double a = 1.75 + i * 0.42, c = Math.cos(a), s = Math.sin(a);
                line(new double[] {116 + c * 14, 10 + s * 14, 116 + c * 21, 10 + s * 21}, BOX[i % 2 != 0 ? 13 : 12], 1, 0.9, i);
            }
        }

        /** Grey, with two plaits, and her other hand shut. */
        private void herself() {
            limb(one(1), 88, 78, 87, 86, 4, 5, 0.4, 121);
            limb(one(1), 95, 78, 96, 86, 4, 5, 0.4, 122);
            limb(one(2), 85, 65, 72, 64, 4, 5, 0.8, 123);
            limb(one(2), 98, 65, 106, 72, 4, 4, 0.8, 124);
            limb(one(3), 91.5, 61, 91.5, 80, 7, 20, 0.6, 125);
            for (int s = -1; s <= 1; s += 2) {
                double x = 91.5 + s * 11;
                line(new double[] {x, 47, x + s * 3, 53, x + s * 2, 60}, BOX[1], 1.9, 0.85, 126 + s);
                line(new double[] {x + s, 60, x + s * 4, 61}, BOX[10], 1, 0.95, 128 + s);
            }
            Shape face = disc(91.5, 51, 11.5, 10.5);
            fill(face, one(2), 0.9, 130, 0.74);
            fill((x, y) -> y < 46 + Math.abs(x - 91.5) * 0.25 ? face.at(x, y) : null, one(1), 1.4, 131, 0.9);
            double[] round = new double[38];
            for (int i = 0; i < 19; i++) {
                round[2 * i] = 91.5 + Math.cos(i / 18.0 * Math.PI * 2) * 11.5;
                round[2 * i + 1] = 51 + Math.sin(i / 18.0 * Math.PI * 2) * 10.5;
            }
            line(round, BOX[1], 0.8, 0.85, 132);
            for (double ex : new double[] {87, 96}) line(new double[] {ex, 51, ex + 0.3, 52.2}, BOX[0], 1.3, 1.1, 133);
            line(new double[] {87, 55.5, 90, 57.5, 93, 57.5, 96, 55.5}, BOX[10], 0.8, 1, 134);
        }
    }
}
