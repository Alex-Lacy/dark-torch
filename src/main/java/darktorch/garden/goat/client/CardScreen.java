package darktorch.garden.goat.client;

import darktorch.garden.goat.Flourish;
import darktorch.garden.goat.GoatNet;
import darktorch.garden.goat.Mark;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** A goat's card: a row of pictures for its horns, fleece, legs and eyes. A click wears one, and the picture beside a row, with its star, makes that place lead. Under it is a strip with the tricks it knows, once it knows any: the one that's chosen ends its routes. The goat changes in the world behind it. */
final class CardScreen extends Screen {
    private static final int WIDE = 176, HIGH = 166, SHEET = 256;
    /** Where the sheet has its rows: the picture of the place, which is also the star's, and the strip the marks lie on. */
    private static final int TOP = 22, ROW = 34, TALL = 28, FIRST = 36, STEP = 18;
    /** Pictures to a line, and how far down the second line is. */
    private static final int LINE = 8, DOWN = 14;
    /** The strip: how far under the card it is, how high, and where its pictures begin. */
    private static final int BELOW = 2, STRIP = 26, IN = 7;
    private static final int CHOSEN = 0xFFB03A2E;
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
        return Math.max(2, (height - HIGH - (tricks().isEmpty() ? 0 : BELOW + STRIP)) / 2);
    }

    /** What's in the strip: the fold's own first, and then floor by floor on the way down. */
    private List<Flourish> tricks() {
        List<Flourish> out = new ArrayList<>();
        for (Flourish f : Flourish.values()) if ((card.tricks() >> f.ordinal() & 1) != 0) out.add(f);
        return out;
    }

    /** What there is to wear at a place: marks by their numbers, and last the seven of a goat that has carried every floor. */
    private List<Integer> row(Mark.Place place) {
        List<Integer> out = new ArrayList<>();
        for (int k : card.carried()) if (k >= 0 && k < Mark.values().length && Mark.values()[k].place == place) out.add(k);
        if ((card.laden() & 1) != 0 && (place == Mark.Place.HORNS || place == Mark.Place.EYES)) out.add(GoatNet.LADEN);
        return out;
    }

    /** Which of those is seen on it now, or -1. */
    private int worn(Mark.Place place) {
        Mark worn = Mark.worn(card.worn(), place);
        return GoatNet.laden(card.laden(), place) ? GoatNet.LADEN : worn == null ? -1 : worn.ordinal();
    }

    /** The stage a mark has reached, and four times the one that's shown. */
    private int stage(int mark) {
        int k = card.carried().indexOf(mark);
        return k < 0 || k >= card.stages().size() ? 0 : card.stages().get(k);
    }

    /** Where one of so many in a row is drawn. There are eight to a line, and two lines at most. */
    private int across(int k, int n) {
        return left() + FIRST + k % LINE * (n < LINE ? STEP : MarkIcons.SIZE);
    }

    private int down(int k, int n) {
        return n > LINE ? k / LINE * DOWN - 1 : 6;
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
            if (Mark.worn(card.worn(), place) != null) icons.star(g, x + 1, ry - 5, card.lead() == r);
            List<Integer> row = row(place);
            for (int k = 0; k < row.size(); k++) {
                int ix = across(k, row.size()), iy = ry + down(k, row.size()), what = row.get(k);
                if (what == GoatNet.LADEN) icons.picture(g, place == Mark.Place.HORNS ? "mark_laden_horns" : "mark_laden_eyes", ix, iy);
                else {
                    icons.mark(g, Mark.values()[what], ix, iy);
                    // A dot for each stage it has reached, with those that are shown filled in.
                    int ripe = stage(what) & 3, shown = stage(what) >> 2;
                    for (int s = 0; ripe > 0 && s <= ripe; s++) {
                        g.fill(ix + 4 + s * 4, iy + 12, ix + 7 + s * 4, iy + 15, MarkIcons.INK);
                        g.fill(ix + 5 + s * 4, iy + 13, ix + 6 + s * 4, iy + 14, s <= shown ? MarkIcons.GOLD : 0xFF7A6A58);
                    }
                }
            }
            // Over the rest, for they're close together.
            int on = row.indexOf(worn(place));
            if (on >= 0) g.outline(across(on, row.size()) - 1, ry + down(on, row.size()) - 1, MarkIcons.SIZE + 2, MarkIcons.SIZE + 2, CHOSEN);
        }
        List<Flourish> tricks = tricks();
        if (tricks.isEmpty()) return;
        int sy = y + HIGH + BELOW;
        // The top and the bottom of the same card, without what's between.
        if (icons.has(back)) {
            g.blit(RenderPipelines.GUI_TEXTURED, back, x, sy, 0, 0, WIDE, STRIP / 2, SHEET, SHEET);
            g.blit(RenderPipelines.GUI_TEXTURED, back, x, sy + STRIP / 2, 0, HIGH - STRIP / 2, WIDE, STRIP / 2, SHEET, SHEET);
        } else g.fill(x, sy, x + WIDE, sy + STRIP, 0xFFD9C49A);
        for (int k = 0; k < tricks.size(); k++) {
            int ix = x + IN + k * STEP;
            Flourish f = tricks.get(k);
            icons.picture(g, "trick_" + f.name().toLowerCase(Locale.ROOT), ix, sy + 5);
            if (f.ordinal() == card.trick()) g.outline(ix - 1, sy + 4, MarkIcons.SIZE + 2, MarkIcons.SIZE + 2, CHOSEN);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        int x = left();
        for (Mark.Place place : Mark.Place.values()) {
            int r = place.ordinal(), ry = top() + TOP + r * ROW;
            if (e.y() < ry - 1 || e.y() >= ry + TALL + 1) continue;
            if (Mark.worn(card.worn(), place) != null && e.x() >= x && e.x() < x + FIRST - 6) {
                ClientPacketDistributor.sendToServer(new GoatNet.Lead(card.kid(), r));
                return true;
            }
            List<Integer> row = row(place);
            // The last drawn is on top.
            for (int k = row.size() - 1; k >= 0; k--) {
                int ix = across(k, row.size()), iy = ry + down(k, row.size());
                if (e.x() < ix || e.x() >= ix + MarkIcons.SIZE || e.y() < iy || e.y() >= iy + MarkIcons.SIZE) continue;
                // The other button, or the shift key, goes through the stages of one that has ripened.
                int ripe = stage(row.get(k)) & 3;
                if (e.button() == 1 || e.hasShiftDown()) {
                    if (ripe > 0) ClientPacketDistributor.sendToServer(new GoatNet.Stage(card.kid(), row.get(k), ((stage(row.get(k)) >> 2) + 1) % (ripe + 1)));
                    return true;
                }
                ClientPacketDistributor.sendToServer(new GoatNet.Wear(card.kid(), r, row.get(k) == worn(place) ? -1 : row.get(k)));
                return true;
            }
        }
        int sy = top() + HIGH + BELOW;
        List<Flourish> tricks = tricks();
        for (int k = 0; k < tricks.size(); k++) {
            int ix = x + IN + k * STEP, f = tricks.get(k).ordinal();
            if (e.x() < ix || e.x() >= ix + MarkIcons.SIZE || e.y() < sy + 5 || e.y() >= sy + 5 + MarkIcons.SIZE) continue;
            ClientPacketDistributor.sendToServer(new GoatNet.Trick(card.kid(), f == card.trick() ? -1 : f));
            return true;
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
