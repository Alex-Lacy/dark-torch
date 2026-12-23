package darktorch.client.relic;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/** A Star Chart held open: what's worth finding within a thousand blocks of where it was drawn, seen from above. */
final class StarChartScreen extends Screen {
    private static final int REACH = 1000, R = 100;
    /** Things further above or below than this are drawn as mere points. */
    private static final int NEAR = 260;

    private record Mark(AbyssMap.Kind kind, double x, double y, double z) {}

    private final int slab;
    private final Vec3 centre;
    private final CompletableFuture<List<Mark>> marks;

    StarChartScreen(BlockPos drawn) {
        super(Component.translatable("item.darktorch.star_chart"));
        slab = Slabs.slabAt(drawn.getX(), drawn.getZ());
        centre = Slabs.virtual(Vec3.atCenterOf(drawn));
        AbyssMap map = AbyssLight.client();
        // Weighing up a floor's islands takes a moment, so it's done aside while the chart opens.
        marks = map == null ? CompletableFuture.completedFuture(List.of()) : CompletableFuture.supplyAsync(() -> find(map));
    }

    private List<Mark> find(AbyssMap map) {
        List<Mark> out = new ArrayList<>();
        for (AbyssMap.Island i : map.islands(slab, centre.x - REACH, centre.z - REACH, centre.x + REACH, centre.z + REACH, centre.y - REACH, centre.y + REACH)) {
            boolean worth = switch (i.kind()) {
                case REMNANT, WHEEL, STACKS, CAMP, ARRIVAL -> true;
                default -> false;
            };
            if (worth && centre.distanceTo(new Vec3(i.x(), i.y(), i.z())) <= REACH) out.add(new Mark(i.kind(), i.x(), i.y(), i.z()));
        }
        return out;
    }

    private static int colour(AbyssMap.Kind kind) {
        return switch (kind) {
            case CAMP -> 0xFFB347;
            case STACKS -> 0x8FC3FF;
            case WHEEL -> 0xF2D27A;
            case ARRIVAL -> 0xFFFFFF;
            default -> 0xD9C7F2;
        };
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
        super.extractRenderState(g, mx, my, a);
        int cx = width / 2, cy = height / 2 - 6;
        for (int y = -R - 5; y <= R + 5; y++) {
            int w = (int) Math.sqrt((R + 5) * (R + 5) - y * y), v = (int) Math.sqrt(Math.max(0, (R + 2) * (R + 2) - y * y));
            g.fill(cx - w, cy + y, cx + w, cy + y + 1, 0xFF8A6A34);
            if (Math.abs(y) <= R + 2) g.fill(cx - v, cy + y, cx + v, cy + y + 1, 0xFF11152A);
        }
        for (int r = 25; r <= R; r += 25) circle(g, cx, cy, r, r == R ? 0xFF6B5630 : 0x40A8B4E0);
        for (int k = 0; k < 12; k++)
            for (int r = 26; r < R; r += 4) {
                double t = Math.PI * k / 6;
                dot(g, cx + (int) Math.round(Math.cos(t) * r), cy + (int) Math.round(Math.sin(t) * r), 0x28A8B4E0);
            }
        // Dust between the marks, the same every time the chart is opened.
        for (int k = 0; k < 170; k++) {
            double t = k * 2.399963, r = R * Math.sqrt((k + 0.5) / 170) * 0.98;
            dot(g, cx + (int) (Math.cos(t * 1.3 + centre.x) * r), cy + (int) (Math.sin(t * 1.3 + centre.x) * r), (k % 5 == 0 ? 0x70 : 0x30) << 24 | 0xDDE4FF);
        }
        g.centeredText(font, "N", cx, cy - R - 3, 0xFFF4E3B8);
        List<Mark> list = marks.getNow(List.of());
        List<Mark> near = list.stream().filter(m -> Math.abs(m.y - centre.y) <= NEAR).toList();
        for (Mark m : list) if (Math.abs(m.y - centre.y) > NEAR) dot(g, px(cx, m), pz(cy, m), 0x90000000 | colour(m.kind));
        // Each mark is joined to the nearest one before it, as constellations are.
        for (int i = 1; i < near.size(); i++) {
            Mark m = near.get(i), to = null;
            double least = 260;
            for (int j = 0; j < i; j++) {
                double d = Math.hypot(near.get(j).x - m.x, near.get(j).z - m.z);
                if (d < least) {
                    least = d;
                    to = near.get(j);
                }
            }
            if (to != null) line(g, px(cx, m), pz(cy, m), px(cx, to), pz(cy, to));
        }
        Mark over = null;
        double least = 7;
        for (Mark m : near) {
            int x = px(cx, m), y = pz(cy, m);
            mark(g, x, y, m.kind);
            double d = Math.hypot(mx - x, my - y);
            if (d < least) {
                least = d;
                over = m;
            }
        }
        you(g, cx, cy);
        legend(g, cx, cy + R + 10);
        if (over != null) tip(g, over, mx, my);
    }

    private int px(int cx, Mark m) {
        return cx + (int) Math.round((m.x - centre.x) * R / REACH);
    }

    private int pz(int cy, Mark m) {
        return cy + (int) Math.round((m.z - centre.z) * R / REACH);
    }

    private void you(GuiGraphicsExtractor g, int cx, int cy) {
        var p = minecraft.player;
        if (p == null || p.level().dimension() != Abyss.LEVEL || Slabs.slabAt(p.getBlockX(), p.getBlockZ()) != slab) return;
        Vec3 at = Slabs.virtual(p.position()).subtract(centre);
        double d = Math.hypot(at.x, at.z), k = d > REACH ? REACH / d : 1;
        int x = cx + (int) Math.round(at.x * k * R / REACH), y = cy + (int) Math.round(at.z * k * R / REACH);
        g.fill(x - 3, y, x + 4, y + 1, 0xFFE0344A);
        g.fill(x, y - 3, x + 1, y + 4, 0xFFE0344A);
        dot(g, x, y, 0xFFFFFFFF);
    }

    private void tip(GuiGraphicsExtractor g, Mark m, int mx, int my) {
        var p = minecraft.player;
        Vec3 from = p != null && p.level().dimension() == Abyss.LEVEL && Slabs.slabAt(p.getBlockX(), p.getBlockZ()) == slab ? Slabs.virtual(p.position()) : centre;
        int across = (int) Math.round(Math.hypot(m.x - from.x, m.z - from.z)), high = (int) Math.round(m.y - from.y);
        List<net.minecraft.util.FormattedCharSequence> lines = List.of(name(m.kind).withColor(colour(m.kind)).getVisualOrderText(),
                Component.translatable(high > 0 ? "relic.darktorch.astrolabe.up" : "relic.darktorch.astrolabe.down", across, Math.abs(high)).getVisualOrderText());
        g.setTooltipForNextFrame(lines, mx, my);
    }

    private static net.minecraft.network.chat.MutableComponent name(AbyssMap.Kind kind) {
        return Component.translatable("relic.darktorch.chart." + kind.name().toLowerCase(java.util.Locale.ROOT));
    }

    private void legend(GuiGraphicsExtractor g, int cx, int y) {
        AbyssMap.Kind[] kinds = slab == AbyssMap.KETER ? new AbyssMap.Kind[] {AbyssMap.Kind.ARRIVAL, AbyssMap.Kind.REMNANT} : new AbyssMap.Kind[] {AbyssMap.Kind.CAMP, AbyssMap.Kind.STACKS, AbyssMap.Kind.WHEEL};
        int wide = 0;
        for (AbyssMap.Kind k : kinds) wide += font.width(name(k)) + 22;
        int x = cx - wide / 2 + 6;
        for (AbyssMap.Kind k : kinds) {
            mark(g, x, y + 4, k);
            g.text(font, name(k), x + 7, y, 0xFFE4DCC8);
            x += font.width(name(k)) + 22;
        }
    }

    /** Each kind's own small sign. */
    private static void mark(GuiGraphicsExtractor g, int x, int y, AbyssMap.Kind kind) {
        int c = 0xFF000000 | colour(kind);
        switch (kind) {
            case WHEEL -> {
                circle(g, x, y, 3, c);
                dot(g, x, y, c);
            }
            case STACKS -> {
                g.fill(x - 2, y - 2, x, y + 3, c);
                g.fill(x + 1, y - 2, x + 3, y + 3, c);
            }
            case CAMP -> {
                g.fill(x - 1, y - 3, x + 2, y + 4, c);
                g.fill(x - 3, y - 1, x + 4, y + 2, c);
                g.fill(x - 1, y - 1, x + 2, y + 2, 0xFFFFF3D0);
            }
            default -> {
                g.fill(x - 2, y, x + 3, y + 1, c);
                g.fill(x, y - 2, x + 1, y + 3, c);
            }
        }
    }

    private static void circle(GuiGraphicsExtractor g, int cx, int cy, int r, int colour) {
        int n = Math.max(12, (int) (r * 6.3));
        int lastX = Integer.MIN_VALUE, lastY = 0;
        for (int i = 0; i < n; i++) {
            int x = cx + (int) Math.round(Math.cos(Math.PI * 2 * i / n) * r), y = cy + (int) Math.round(Math.sin(Math.PI * 2 * i / n) * r);
            if (x == lastX && y == lastY) continue;
            dot(g, lastX = x, lastY = y, colour);
        }
    }

    private static void line(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1) {
        int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 4; i < n - 3; i += 2) dot(g, x0 + (x1 - x0) * i / n, y0 + (y1 - y0) * i / n, 0x60C8D2FF);
    }

    private static void dot(GuiGraphicsExtractor g, int x, int y, int colour) {
        g.fill(x, y, x + 1, y + 1, colour);
    }
}
