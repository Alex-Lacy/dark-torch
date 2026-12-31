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
    static final int SIZE = 16, INK = 0xFF3A2A1C;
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
