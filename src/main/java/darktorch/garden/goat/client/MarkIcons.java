package darktorch.garden.goat.client;

import darktorch.DarkTorchMod;
import darktorch.garden.goat.Mark;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** The pictures on the goats' card and page. Where one hasn't been drawn yet there's a plain square with a letter. */
final class MarkIcons {
    static final int SIZE = 16, INK = 0xFF3A2A1C, GOLD = 0xFFFFC83A;
    /** The kinds of hop, in the order that the page has them, and a colour for each. */
    static final String[] HOPS = {"up", "far", "down", "round"};
    static final int[] COLOURS = {0xFF7A4A2A, 0xFF3F6B58, 0xFF5A5F8C, 0xFF8C3A4A};
    private final Map<Identifier, Boolean> drawn = new HashMap<>();

    static Identifier at(String name) {
        return DarkTorchMod.id("textures/gui/garden/goat/" + name + ".png");
    }

    boolean has(Identifier picture) {
        return drawn.computeIfAbsent(picture, i -> Minecraft.getInstance().getResourceManager().getResource(i).isPresent());
    }

    /** False if it hasn't been drawn yet. */
    boolean picture(GuiGraphicsExtractor g, String name, int x, int y) {
        Identifier picture = at(name);
        if (!has(picture)) return false;
        g.blit(RenderPipelines.GUI_TEXTURED, picture, x, y, 0, 0, SIZE, SIZE, SIZE, SIZE);
        return true;
    }

    void mark(GuiGraphicsExtractor g, Mark m, int x, int y) {
        if (picture(g, "mark_" + m.getSerializedName(), x, y)) return;
        int colour = 0xFF000000 | java.awt.Color.HSBtoRGB(m.ordinal() * 0.618f, 0.55f, 0.6f);
        g.fill(x, y, x + SIZE, y + SIZE, colour);
        g.centeredText(Minecraft.getInstance().font, m.name().substring(0, 1), x + SIZE / 2, y + 4, 0xFFFFFFFF);
    }

    /** At half its size. */
    void small(GuiGraphicsExtractor g, Mark m, int x, int y) {
        Identifier picture = at("mark_" + m.getSerializedName());
        if (has(picture)) g.blit(RenderPipelines.GUI_TEXTURED, picture, x, y, 0, 0, SIZE / 2, SIZE / 2, SIZE, SIZE, SIZE, SIZE);
    }

    /** The picture of a kind of hop, filled from the bottom as far as it's known, out of {@link darktorch.garden.goat.GoatNet#FULL}. A gold rim if it can be sure of it. */
    void hop(GuiGraphicsExtractor g, int kind, int x, int y, int known, boolean rim) {
        g.fill(x, y, x + SIZE, y + SIZE, rim ? GOLD : 0xFF5A4632);
        g.fill(x + 1, y + 1, x + SIZE - 1, y + SIZE - 1, 0xFFEBDCB8);
        g.fill(x + 1, y + SIZE - 1 - known, x + SIZE - 1, y + SIZE - 1, COLOURS[kind] & 0xFFFFFF | 0xB0000000);
        if (picture(g, "hop_" + HOPS[kind], x, y)) return;
        // An arrow until it's drawn: up, along, down, and round a corner.
        if (kind == 0 || kind == 2) {
            g.fill(x + 7, y + 4, x + 9, y + 12, INK);
            for (int k = 0; k < 4; k++) g.fill(x + 7 - k, y + (kind == 0 ? 3 + k : 12 - k), x + 9 + k, y + (kind == 0 ? 4 + k : 13 - k), INK);
        } else {
            g.fill(x + 3, y + 7, x + 12, y + 9, INK);
            if (kind == 3) g.fill(x + 3, y + 7, x + 5, y + 13, INK);
            for (int k = 0; k < 4; k++) g.fill(x + 12 - k, y + 7 - k, x + 13 - k, y + 9 + k, INK);
        }
    }

    void star(GuiGraphicsExtractor g, int x, int y, boolean on) {
        Identifier picture = at("lead_star");
        if (has(picture)) g.blit(RenderPipelines.GUI_TEXTURED, picture, x, y, 0, 0, SIZE, SIZE, SIZE, SIZE, on ? 0xFFFFFFFF : 0x40403020);
        else for (int k = 0; k < 6; k++) {
            int c = on ? 0xFFFFD24A : 0xFF5A5148;
            g.fill(x + 8 - k, y + 2 + k, x + 8 + k, y + 3 + k, c);
            g.fill(x + 8 - k, y + 13 - k, x + 8 + k, y + 14 - k, c);
        }
    }
}
