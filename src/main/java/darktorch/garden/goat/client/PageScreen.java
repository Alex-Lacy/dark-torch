package darktorch.garden.goat.client;

import darktorch.garden.goat.GoatNet;
import darktorch.garden.goat.GoatSettings;
import darktorch.garden.goat.Mark;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The plain page: everything somebody might worry about, said once, with the two switches. */
final class PageScreen extends Screen {
    private static final int WIDE = 256, HIGH = 216, EDGE = 14, TEXT = 24, ICON = 18;
    private final MarkIcons icons = new MarkIcons();
    private final GoatNet.OpenPage page;
    private boolean counted;

    PageScreen(GoatNet.OpenPage page) {
        super(Component.translatable("garden_goat.games.page"));
        this.page = page;
    }

    private int left() {
        return (width - WIDE) / 2;
    }

    private int top() {
        return (height - HIGH) / 2;
    }

    @Override
    protected void init() {
        int x = left() + EDGE, y = top() + HIGH;
        // How many there are is only for those who ask.
        addRenderableWidget(Button.builder(count(), b -> {
            counted = true;
            b.setMessage(count());
        }).bounds(x, y - 74, WIDE - 2 * EDGE, 20).build());
        toggle(x, y - 48, "quiet", GoatSettings.QUIET);
        toggle(x, y - 28, "names", GoatSettings.NAMELESS);
    }

    private Component count() {
        return counted ? Component.literal(String.valueOf(Mark.values().length)) : Component.translatable("garden_goat.games.page.count");
    }

    private void toggle(int x, int y, String key, ModConfigSpec.BooleanValue setting) {
        addRenderableWidget(Checkbox.builder(Component.translatable("garden_goat.games.page." + key), font).pos(x, y).selected(setting.get()).onValueChange((box, on) -> {
            setting.set(on);
            setting.save();
        }).build());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
        super.extractBackground(g, mx, my, a);
        int x = left(), y = top();
        Identifier back = MarkIcons.at("page");
        if (icons.has(back)) g.blit(RenderPipelines.GUI_TEXTURED, back, x, y, 0, 0, WIDE, HIGH, WIDE, HIGH, WIDE, HIGH);
        else {
            g.fill(x, y, x + WIDE, y + HIGH, 0xFF6B5630);
            g.fill(x + 2, y + 2, x + WIDE - 2, y + HIGH - 2, 0xF8241D1A);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
        super.extractRenderState(g, mx, my, a);
        int x = left() + EDGE, y = top();
        g.centeredText(font, title, width / 2, y + 9, 0xFFE8DCC0);
        int down = y + TEXT + g.textWithWordWrap(font, Component.translatable("garden_goat.games.page.text"), x, y + TEXT, WIDE - 2 * EDGE, 0xFFE8DCC0, false);
        if (page.waiting().isEmpty()) return;
        g.text(font, Component.translatable("garden_goat.games.page.waiting"), x, down + 5, 0xFFC8B890, false);
        int n = page.waiting().size(), step = Math.min(ICON, (WIDE - 2 * EDGE - MarkIcons.SIZE) / Math.max(1, n - 1));
        for (int k = 0; k < n; k++) {
            int m = page.waiting().get(k);
            if (m >= 0 && m < Mark.values().length) icons.mark(g, Mark.values()[m], x + k * step, down + 16);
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
