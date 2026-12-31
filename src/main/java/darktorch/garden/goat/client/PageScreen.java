package darktorch.garden.goat.client;

import darktorch.garden.goat.GoatNet;
import darktorch.garden.goat.GoatSettings;
import darktorch.garden.goat.Mark;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The plain page: everything somebody might worry about, said once, with the two switches. */
final class PageScreen extends Screen {
    private static final int WIDEST = 360, HIGH = 226, EDGE = 12, TEXT = 21, ICON = 18, BUTTON = 16;
    /** The paper: how big it's drawn on its sheet, and how much of its rim keeps its size when it's laid out bigger. */
    private static final int PAPER_WIDE = 176, PAPER_HIGH = 166, SHEET = 256, RIM = 12;
    /** Out of so many hops, and how long the bar for all of them is. */
    private static final int ALL = 40, BAR = 40;
    private static final int[] BARS = {0xFF7A4A2A, 0xFF3F6B58, 0xFF5A5F8C, 0xFF8C3A4A};
    private static final String[] KINDS = {"up", "far", "down", "round"};
    private final MarkIcons icons = new MarkIcons();
    private final GoatNet.OpenPage page;
    private boolean counted;

    PageScreen(GoatNet.OpenPage page) {
        super(Component.translatable("garden_goat.games.page"));
        this.page = page;
    }

    private int wide() {
        return Math.min(WIDEST, width - 8);
    }

    private int left() {
        return (width - wide()) / 2;
    }

    private int top() {
        return Math.max(2, (height - HIGH) / 2);
    }

    private int half() {
        return wide() / 2 - EDGE - 4;
    }

    @Override
    protected void init() {
        int x = left() + wide() / 2 + 4, y = top() + HIGH - EDGE - 3 * (BUTTON + 2);
        // How many there are is only for those who ask.
        addRenderableWidget(Button.builder(count(), b -> {
            counted = true;
            b.setMessage(count());
        }).bounds(x, y, half(), BUTTON).build());
        toggle(x, y + BUTTON + 2, "quiet", GoatSettings.QUIET);
        toggle(x, y + 2 * (BUTTON + 2), "names", GoatSettings.NAMELESS);
    }

    private Component count() {
        return counted ? Component.literal(String.valueOf(Mark.values().length)) : Component.translatable("garden_goat.games.page.count");
    }

    private void toggle(int x, int y, String key, ModConfigSpec.BooleanValue setting) {
        addRenderableWidget(Button.builder(says(key, setting), b -> {
            setting.set(!setting.get());
            setting.save();
            b.setMessage(says(key, setting));
        }).bounds(x, y, half(), BUTTON).build());
    }

    private static Component says(String key, ModConfigSpec.BooleanValue setting) {
        return Component.translatable("options.generic_value", Component.translatable("garden_goat.games.page." + key), Component.translatable(setting.get() ? "options.on" : "options.off"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
        super.extractBackground(g, mx, my, a);
        int x = left(), y = top(), w = wide();
        Identifier paper = MarkIcons.at("page");
        if (!icons.has(paper)) {
            g.fill(x, y, x + w, y + HIGH, 0xFF6B4A2A);
            g.fill(x + 2, y + 2, x + w - 2, y + HIGH - 2, 0xFFD9C49A);
            return;
        }
        int[] to = {0, RIM, w - RIM, w}, down = {0, RIM, HIGH - RIM, HIGH}, u = {0, RIM, PAPER_WIDE - RIM, PAPER_WIDE}, v = {0, RIM, PAPER_HIGH - RIM, PAPER_HIGH};
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++)
            g.blit(RenderPipelines.GUI_TEXTURED, paper, x + to[i], y + down[j], u[i], v[j], to[i + 1] - to[i], down[j + 1] - down[j], u[i + 1] - u[i], v[j + 1] - v[j], SHEET, SHEET);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
        super.extractRenderState(g, mx, my, a);
        int x = left() + EDGE, y = top();
        g.text(font, title, (width - font.width(title)) / 2, y + 9, MarkIcons.INK, false);
        g.textWithWordWrap(font, Component.translatable("garden_goat.games.page.text"), x, y + TEXT, wide() - 2 * EDGE, MarkIcons.INK, false);
        // Down the left, what's waiting and how each goat has been hopping.
        int at = y + HIGH - EDGE - 3 * (BUTTON + 2);
        int n = page.waiting().size(), step = Math.min(ICON, (half() - MarkIcons.SIZE) / Math.max(1, n - 1));
        for (int k = 0; k < n; k++) {
            int m = page.waiting().get(k);
            if (m >= 0 && m < Mark.values().length) icons.mark(g, Mark.values()[m], x + k * step, at - ICON - 2);
        }
        for (GoatNet.Hops goat : page.goats()) {
            g.text(font, font.plainSubstrByWidth(goat.name(), half() - 2 * BAR - 30), x, at + 4, MarkIcons.INK, false);
            String best = String.valueOf(goat.best());
            g.text(font, best, x + half() - 2 * BAR - 10 - font.width(best), at + 4, 0xFFB03A2E, false);
            for (int k = 0; k < Math.min(BARS.length, goat.kinds().size()); k++) {
                int bx = x + half() - 2 * BAR - 4 + k % 2 * (BAR + 4), by = at + 3 + k / 2 * 6;
                g.fill(bx, by, bx + BAR, by + 4, 0x30000000);
                g.fill(bx, by, bx + Math.min(BAR, goat.kinds().get(k) * BAR / ALL), by + 4, BARS[k]);
                if (mx >= bx && mx < bx + BAR && my >= by - 1 && my < by + 5) g.setTooltipForNextFrame(Component.translatable("garden_goat.games.page." + KINDS[k]), mx, my);
            }
            at += BUTTON + 2;
        }
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (minecraft.options.keyInventory.matches(e)) {
            onClose();
            return true;
        }
        return super.keyPressed(e);
    }
}
