package darktorch.garden.goat.client;

import darktorch.garden.goat.GoatNet;
import darktorch.garden.goat.Mark;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** A goat's card: a row of pictures for its horns, fleece, legs and eyes. A click wears one, and the picture beside a row, with its star, makes that place lead. The goat changes in the world behind it. */
final class CardScreen extends Screen {
    private static final int WIDE = 176, HIGH = 166, SHEET = 256;
    /** Where the sheet has its rows: the picture of the place, which is also the star's, and the strip the marks lie on. */
    private static final int TOP = 22, ROW = 34, TALL = 28, FIRST = 36, ACROSS = 128, STEP = 18;
    private final MarkIcons icons = new MarkIcons();
    private GoatNet.OpenCard card;

    CardScreen(GoatNet.OpenCard card) {
        super(Component.literal(card.name()));
        this.card = card;
    }

    int kid() {
        return card.kid();
    }

    /** The server says how the goat is now. */
    void is(GoatNet.OpenCard now) {
        card = now;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** The goat is what there is to look at. */
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {}

    private int left() {
        // To one side, so that the goat can be seen.
        return Math.max(4, width / 2 - WIDE - 24);
    }

    private int top() {
        return (height - HIGH) / 2;
    }

    private List<Mark> row(Mark.Place place) {
        List<Mark> out = new ArrayList<>();
        for (int k : card.carried()) if (k >= 0 && k < Mark.values().length && Mark.values()[k].place == place) out.add(Mark.values()[k]);
        return out;
    }

    /** A long row is laid closer. */
    private static int step(int n) {
        return n < 2 ? STEP : Math.min(STEP, (ACROSS - MarkIcons.SIZE) / (n - 1));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
        super.extractRenderState(g, mx, my, a);
        int x = left(), y = top();
        Identifier back = MarkIcons.at("card");
        if (icons.has(back)) g.blit(RenderPipelines.GUI_TEXTURED, back, x, y, 0, 0, WIDE, HIGH, SHEET, SHEET);
        else {
            g.fill(x, y, x + WIDE, y + HIGH, 0xFF6B4A2A);
            g.fill(x + 2, y + 2, x + WIDE - 2, y + HIGH - 2, 0xFFD9C49A);
        }
        g.text(font, title, x + (WIDE - font.width(title)) / 2, y + 9, MarkIcons.INK, false);
        for (Mark.Place place : Mark.Place.values()) {
            int r = place.ordinal(), ry = y + TOP + r * ROW;
            Mark worn = Mark.worn(card.worn(), place);
            if (worn != null) icons.star(g, x + 1, ry - 5, card.lead() == r);
            List<Mark> row = row(place);
            int step = step(row.size());
            for (int k = 0; k < row.size(); k++) {
                int ix = x + FIRST + k * step;
                if (row.get(k) == worn) g.outline(ix - 2, ry + 4, MarkIcons.SIZE + 4, MarkIcons.SIZE + 4, 0xFFB03A2E);
                icons.mark(g, row.get(k), ix, ry + 6);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        int x = left();
        for (Mark.Place place : Mark.Place.values()) {
            int r = place.ordinal(), ry = top() + TOP + r * ROW;
            if (e.y() < ry || e.y() >= ry + TALL) continue;
            Mark worn = Mark.worn(card.worn(), place);
            if (worn != null && e.x() >= x && e.x() < x + FIRST - 6) {
                ClientPacketDistributor.sendToServer(new GoatNet.Lead(card.kid(), r));
                return true;
            }
            List<Mark> row = row(place);
            // The last drawn is on top.
            for (int k = row.size() - 1; k >= 0; k--) {
                int ix = x + FIRST + k * step(row.size());
                if (e.x() < ix || e.x() >= ix + MarkIcons.SIZE) continue;
                ClientPacketDistributor.sendToServer(new GoatNet.Wear(card.kid(), r, row.get(k) == worn ? -1 : row.get(k).ordinal()));
                return true;
            }
        }
        return super.mouseClicked(e, twice);
    }

    @Override
    public void tick() {
        if (minecraft.level == null || minecraft.level.getEntity(card.kid()) == null) minecraft.gui.setScreen(null);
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
