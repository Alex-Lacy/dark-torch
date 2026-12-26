package darktorch.client.relic;

import darktorch.relic.Mines;
import darktorch.relic.VesselNet;
import darktorch.relic.Wicks;
import java.util.Arrays;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** The board worked at from inside the Vessel. The world goes on behind it, and it can be put away. */
final class VesselScreen extends Screen {
    private static final int[] NUMBERS = {0, 0xFF6FA8FF, 0xFF7ED08A, 0xFFFF7A6B, 0xFFB08CFF, 0xFFE0A050, 0xFF62D0C8, 0xFFFFFFFF, 0xFFB0B0B0};
    /** Where they think there's one. Only they need to know. */
    private static final boolean[] FLAGS = new boolean[Mines.SIDE * Mines.SIDE];
    private static int opened;

    VesselScreen() {
        super(Component.translatable("item.darktorch.brazen_vessel"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** The world behind it stays as clear as it was: they're watching it. */
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {}

    private boolean set() {
        return VesselSight.board != null && VesselSight.board.state() == VesselNet.SET;
    }

    private int side() {
        return set() ? Wicks.SIDE : Mines.SIDE;
    }

    private int cell() {
        return set() ? 26 : Math.clamp((height - 60) / Mines.SIDE, 9, 13);
    }

    private int left() {
        return (width - side() * cell()) / 2;
    }

    private int top() {
        return (height - side() * cell()) / 2 + 4;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
        super.extractRenderState(g, mx, my, a);
        int n = side(), c = cell(), x0 = left(), y0 = top(), wide = n * c;
        // Brass, with a dark inside.
        g.fill(x0 - 7, y0 - 20, x0 + wide + 7, y0 + wide + 7, 0xF06B4A1C);
        g.fill(x0 - 6, y0 - 19, x0 + wide + 6, y0 + wide + 6, 0xF0A87B32);
        g.fill(x0 - 4, y0 - 4, x0 + wide + 4, y0 + wide + 4, 0xF01A120A);
        var b = VesselSight.board;
        int waits = VesselSight.waits();
        Component head = Component.translatable(set() ? b.done() >= 4 ? "gui.darktorch.vessel.over" : "gui.darktorch.vessel.altar" : "gui.darktorch.vessel.jar", set() ? b.done() : Mines.MINES - flags());
        g.centeredText(font, head, width / 2, y0 - 15, 0xFFFFE9B8);
        if (b == null || b.cells().length != n * n) {
            g.centeredText(font, Component.translatable("gui.darktorch.vessel.wait", waits / 20 + 1), width / 2, y0 + wide / 2 - 4, 0xFFC8A060);
        } else for (int k = 0; k < n * n; k++) {
            int x = x0 + k % n * c, y = y0 + k / n * c, is = b.cells()[k];
            boolean over = mx >= x && mx < x + c && my >= y && my < y + c;
            if (set()) {
                g.fill(x + 1, y + 1, x + c - 1, y + c - 1, over ? 0xFF3A2A18 : 0xFF2A1E12);
                g.fill(x + c / 2 - 2, y + c / 2 - 2, x + c / 2 + 2, y + c - 4, 0xFFE9DDC4);
                if (is == 1) {
                    g.fill(x + c / 2 - 4, y + 3, x + c / 2 + 4, y + c / 2 - 2, 0x80FF8A2C);
                    g.fill(x + c / 2 - 2, y + 4, x + c / 2 + 2, y + c / 2 - 2, 0xFFFFE08A);
                }
                continue;
            }
            boolean closed = is == Mines.CLOSED;
            g.fill(x, y, x + c - 1, y + c - 1, closed ? over ? 0xFFD9AE5C : 0xFFB98A3C : 0xFF2E2112);
            if (closed) {
                g.fill(x, y, x + c - 1, y + 1, 0xFFE8C77E);
                g.fill(x, y, x + 1, y + c - 1, 0xFFE8C77E);
                if (FLAGS[k]) {
                    g.fill(x + c / 2 - 1, y + 2, x + c / 2, y + c - 3, 0xFF2A1A0C);
                    g.fill(x + c / 2, y + 2, x + c / 2 + 3, y + 5, 0xFFC03028);
                }
            } else if (is == Mines.MINE) g.fill(x + 2, y + 2, x + c - 3, y + c - 3, 0xFFC03028);
            else if (is > 0) g.centeredText(font, String.valueOf(is), x + c / 2, y + (c - 8) / 2, NUMBERS[is]);
        }
        g.centeredText(font, Component.translatable("gui.darktorch.vessel.away", minecraft.options.keyInventory.getTranslatedKeyMessage()), width / 2, Math.min(height - 10, y0 + wide + 10), 0xFFC8B890);
    }

    private static int flags() {
        int n = 0;
        for (boolean f : FLAGS) if (f) n++;
        return n;
    }

    @Override
    public void tick() {
        var b = VesselSight.board;
        if (!VesselSight.in()) minecraft.gui.setScreen(null);
        // A new board has none of the old one's marks.
        int now = 0;
        if (b != null) for (byte c : b.cells()) if (c != Mines.CLOSED) now++;
        if (now < opened) Arrays.fill(FLAGS, false);
        opened = now;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        int n = side(), c = cell(), x = (int) Math.floor((e.x() - left()) / c), y = (int) Math.floor((e.y() - top()) / c);
        var b = VesselSight.board;
        if (x < 0 || y < 0 || x >= n || y >= n || b == null || b.cells().length != n * n) return super.mouseClicked(e, twice);
        int k = x + y * n;
        if (set()) ClientPacketDistributor.sendToServer(new VesselNet.Touch(k));
        else if (e.button() == 1) {
            if (b.cells()[k] == Mines.CLOSED) FLAGS[k] ^= true;
        } else if (!FLAGS[k]) {
            // One that's open, with as many marked round it as it says, opens the rest round it.
            if (b.cells()[k] > 0 && b.cells()[k] < Mines.CLOSED) {
                int marked = 0;
                for (int d = 0; d < 9; d++) if (at(x + d % 3 - 1, y + d / 3 - 1) >= 0 && FLAGS[at(x + d % 3 - 1, y + d / 3 - 1)]) marked++;
                if (marked == b.cells()[k]) for (int d = 0; d < 9; d++) {
                    int j = at(x + d % 3 - 1, y + d / 3 - 1);
                    if (j >= 0 && !FLAGS[j] && b.cells()[j] == Mines.CLOSED) ClientPacketDistributor.sendToServer(new VesselNet.Touch(j));
                }
            } else ClientPacketDistributor.sendToServer(new VesselNet.Touch(k));
        }
        return true;
    }

    private static int at(int x, int y) {
        return x < 0 || y < 0 || x >= Mines.SIDE || y >= Mines.SIDE ? -1 : x + y * Mines.SIDE;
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
