package darktorch.garden.goat.client;

import darktorch.garden.goat.GoatNet;
import darktorch.garden.goat.GoatSettings;
import darktorch.garden.goat.Mark;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The plain page: everything somebody might worry about, said once, with the two switches. Its other side has the goats: how each hops, who its mothers were, and which three with the bell on stand in the fold. */
final class PageScreen extends Screen {
    private static final int WIDEST = 360, HIGH = 226, EDGE = 12, TEXT = 21, ICON = 18, BUTTON = 16;
    /** The paper: how big it's drawn on its sheet, and how much of its rim keeps its size when it's laid out bigger. */
    private static final int PAPER_WIDE = 176, PAPER_HIGH = 166, SHEET = 256, RIM = 12;
    /** Out of so many hops, and how high a line of goats is. */
    private static final int ALL = 40, LINE = 24;
    /** One with the bell on: how big its place is, and how many patches there's room for. */
    private static final int TILE_WIDE = 80, TILE_HIGH = 32, PATCHES = 8;
    private final MarkIcons icons = new MarkIcons();
    private GoatNet.OpenPage page;
    private boolean counted, family;
    /** Rows of those with the bell on that are out of sight above. */
    private int above;

    PageScreen(GoatNet.OpenPage page) {
        super(Component.translatable("garden_goat.games.page"));
        this.page = page;
        family = page.family();
    }

    /** The server says how it is now. */
    void is(GoatNet.OpenPage now) {
        page = now;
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
        if (!page.goats().isEmpty()) addRenderableWidget(Button.builder(Component.literal(family ? "<" : ">"), b -> {
            family = !family;
            rebuildWidgets();
        }).bounds(left() + wide() - EDGE - BUTTON, top() + 5, BUTTON, BUTTON).build());
        if (family) return;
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
        if (family) {
            goats(g, mx, my);
            return;
        }
        g.textWithWordWrap(font, Component.translatable("garden_goat.games.page.text"), x, y + TEXT, wide() - 2 * EDGE, MarkIcons.INK, false);
        // Down the left, what's waiting.
        int at = y + HIGH - EDGE - 3 * (BUTTON + 2);
        int n = page.waiting().size(), step = Math.min(ICON, (half() - MarkIcons.SIZE) / Math.max(1, n - 1));
        for (int k = 0; k < n; k++) {
            int m = page.waiting().get(k);
            if (m >= 0 && m < Mark.values().length) icons.mark(g, Mark.values()[m], x + k * step, at - ICON - 2);
        }
    }

    private List<GoatNet.Hops> with(boolean bell) {
        return page.goats().stream().filter(h -> h.elder() > 0 == bell).toList();
    }

    /** A line for each young one, and under them a picture of each with the bell on. */
    private void goats(GuiGraphicsExtractor g, int mx, int my) {
        int x = left() + EDGE, right = left() + wide() - EDGE, at = top() + TEXT + 4;
        Component says = null;
        for (GoatNet.Hops goat : with(false)) {
            g.text(font, font.plainSubstrByWidth(goat.name(), wide() - 2 * EDGE - 4 * ICON - 30 - PATCHES * 10), x, at + 4, MarkIcons.INK, false);
            int hx = right - 4 * ICON;
            String best = String.valueOf(goat.best());
            g.text(font, best, hx - 6 - font.width(best), at + 4, 0xFFB03A2E, false);
            line(g, goat, hx - 28 - PATCHES * 10, at + 4);
            for (int k = 0; k < Math.min(4, Math.min(goat.known().size(), goat.kinds().size())); k++) {
                int kx = hx + k * ICON;
                icons.hop(g, k, kx, at, Math.clamp(goat.known().get(k), 0, GoatNet.FULL), (goat.sure() >> k & 1) != 0);
                // How much of its last forty that was, which is how its horns lean.
                g.fill(kx, at + 17, kx + MarkIcons.SIZE, at + 19, 0x30000000);
                g.fill(kx, at + 17, kx + Math.min(MarkIcons.SIZE, goat.kinds().get(k) * MarkIcons.SIZE / ALL), at + 19, MarkIcons.COLOURS[k]);
                // What stopped it last time it was tried.
                if (goat.stopped() == k) g.outline(kx - 1, at - 1, MarkIcons.SIZE + 2, MarkIcons.SIZE + 2, 0xFFB03A2E);
                if (over(mx, my, kx, at, MarkIcons.SIZE, 19)) {
                    says = Component.translatable("garden_goat.games.page." + MarkIcons.HOPS[k]);
                    if (goat.stopped() == k) says = says.copy().append(" - ").append(Component.translatable("garden_goat.games.page.stopped"));
                }
            }
            at += LINE;
        }
        Component horns = Component.translatable("garden_goat.games.page.horns");
        g.textWithWordWrap(font, horns, x, at + 2, wide() - 2 * EDGE, MarkIcons.INK, false);
        at += 6 + font.lineHeight * font.split(horns, wide() - 2 * EDGE).size();
        List<GoatNet.Hops> elders = with(true);
        if (!elders.isEmpty()) {
            Component pick = Component.translatable("garden_goat.games.page.elders");
            g.textWithWordWrap(font, pick, x, at, wide() - 2 * EDGE, MarkIcons.INK, false);
            at += 3 + font.lineHeight * font.split(pick, wide() - 2 * EDGE).size();
        }
        tiles = at;
        for (int k = above * across(); k < elders.size(); k++) {
            int tx = tileX(k), ty = tileY(k);
            if (ty + TILE_HIGH > top() + HIGH - 8) break;
            GoatNet.Hops goat = elders.get(k);
            boolean stands = goat.elder() > 1;
            g.fill(tx, ty, tx + TILE_WIDE, ty + TILE_HIGH, stands ? 0x40FFFFFF : 0x18000000);
            g.outline(tx, ty, TILE_WIDE, TILE_HIGH, goat.elder() == 3 ? 0xFFFFFFFF : stands ? 0xFFB03A2E : 0x60402818);
            String best = String.valueOf(goat.best());
            g.text(font, font.plainSubstrByWidth(goat.name(), TILE_WIDE - 10 - font.width(best)), tx + 4, ty + 4, MarkIcons.INK, false);
            g.text(font, best, tx + TILE_WIDE - 4 - font.width(best), ty + 4, 0xFFB03A2E, false);
            line(g, goat, tx + 4, ty + 18);
            if (goat.elder() == 3 && over(mx, my, tx, ty, TILE_WIDE, TILE_HIGH)) says = Component.translatable("garden_goat.games.page.away");
        }
        if (says != null) g.setTooltipForNextFrame(says, mx, my);
    }

    /** The founder's mark, and then as many of the latest as there's room for, stitched round with gold where their kids have passed. */
    private void line(GuiGraphicsExtractor g, GoatNet.Hops goat, int x, int y) {
        int n = goat.line().size(), shown = Math.min(7, n);
        for (int k = 0; k < shown; k++) {
            int patch = goat.line().get(k == 0 ? 0 : n - shown + k), m = patch >> 1;
            if (m < 0 || m >= Mark.values().length) continue;
            g.fill(x + k * 10 - 1, y - 1, x + k * 10 + 9, y + 9, (patch & 1) != 0 ? MarkIcons.GOLD : 0xFF5A4632);
            icons.small(g, Mark.values()[m], x + k * 10, y);
        }
    }

    /** Where the first of the tiles is, as last drawn. */
    private int tiles;

    private int across() {
        return Math.max(1, (wide() - 2 * EDGE + 4) / (TILE_WIDE + 4));
    }

    private int tileX(int k) {
        return left() + EDGE + k % across() * (TILE_WIDE + 4);
    }

    private int tileY(int k) {
        return tiles + (k / across() - above) * (TILE_HIGH + 4);
    }

    private static boolean over(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        List<GoatNet.Hops> elders = with(true);
        if (family) for (int k = above * across(); k < elders.size(); k++) {
            GoatNet.Hops goat = elders.get(k);
            if (tileY(k) + TILE_HIGH > top() + HIGH - 8 || !over(e.x(), e.y(), tileX(k), tileY(k), TILE_WIDE, TILE_HIGH)) continue;
            // One that's away keeps its place. The server has the last word, and shows the page again.
            if (goat.elder() < 3) ClientPacketDistributor.sendToServer(new GoatNet.Stand(goat.id(), goat.elder() == 1));
            return true;
        }
        return super.mouseClicked(e, twice);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        int rows = (with(true).size() + across() - 1) / across();
        if (!family || rows < 2) return super.mouseScrolled(mx, my, dx, dy);
        above = Math.clamp(above - (int) Math.signum(dy), 0, rows - 1);
        return true;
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
