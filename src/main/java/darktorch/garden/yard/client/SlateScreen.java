package darktorch.garden.yard.client;

import darktorch.DarkTorchMod;
import darktorch.garden.yard.Keeper;
import darktorch.garden.yard.Slate;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The slate: her picture first, then what's written on the back, with its switches, and the totals behind a button that's shut to begin with. */
final class SlateScreen extends Screen {
    private static final Identifier PICTURE = DarkTorchMod.id("textures/item/garden_yard_slate.png");
    private static final int WIDE = 300, HIGH = 226, MARGIN = 12, STONE = 0xFF3C4046, EDGE = 0xFF23262A, CHALK = 0xFFE6E4DC, FAINT = 0xFFA9ABAB;

    static List<Integer> yours = List.of();

    private enum Face {PICTURE, PAGE, TOTALS}

    private Face face = Face.PICTURE;
    private boolean still;

    SlateScreen() {
        super(Component.translatable("item.darktorch.garden_yard_slate"));
        var player = Minecraft.getInstance().player;
        still = player != null && Keeper.of(player).still();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int left() {
        return (width - WIDE) / 2;
    }

    private int top() {
        return (height - HIGH) / 2;
    }

    private static Component text(String key, Object... with) {
        return Component.translatable("gui.darktorch.garden_yard." + key, with);
    }

    @Override
    protected void init() {
        int x = left() + MARGIN, w = WIDE - 2 * MARGIN, foot = top() + HIGH - 28;
        switch (face) {
            case PICTURE -> button(text("turn"), x + w / 2 - 60, foot, 120, () -> {
                turns(Face.PAGE);
                sends();
            });
            case PAGE -> {
                toggle("quiet", x, foot - 60, w, YardSettings.QUIET);
                toggle("no_flashes", x, foot - 40, w, YardSettings.NO_FLASHES);
                button(text("still", text(still ? "on" : "off")), x, foot - 20, w, () -> {
                    still = !still;
                    sends();
                    rebuildWidgets();
                });
                button(text("totals"), x, foot + 3, w / 2 - 2, () -> turns(Face.TOTALS));
                button(text("back"), x + w / 2 + 2, foot + 3, w / 2 - 2, () -> turns(Face.PICTURE));
            }
            case TOTALS -> button(text("back"), x + w / 2 - 60, foot, 120, () -> turns(Face.PAGE));
        }
    }

    private void button(Component says, int x, int y, int w, Runnable does) {
        addRenderableWidget(Button.builder(says, b -> does.run()).bounds(x, y, w, 18).build());
    }

    private void toggle(String key, int x, int y, int w, ModConfigSpec.BooleanValue of) {
        button(text(key, text(of.get() ? "on" : "off")), x, y, w, () -> {
            of.set(!of.get());
            of.save();
            rebuildWidgets();
        });
    }

    private void turns(Face to) {
        face = to;
        rebuildWidgets();
    }

    private void sends() {
        ClientPacketDistributor.sendToServer(new Slate.Turned(still));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
        super.extractBackground(g, mx, my, a);
        int x = left(), y = top();
        g.fill(x - 3, y - 3, x + WIDE + 3, y + HIGH + 3, EDGE);
        g.fill(x, y, x + WIDE, y + HIGH, STONE);
        if (face == Face.PICTURE) {
            int side = 176;
            g.blit(RenderPipelines.GUI_TEXTURED, PICTURE, x + (WIDE - side) / 2, y + 10, 0, 0, side, side, 16, 16, 16, 16);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
        super.extractRenderState(g, mx, my, a);
        int x = left() + MARGIN, y = top() + MARGIN, w = WIDE - 2 * MARGIN;
        if (face == Face.PAGE) for (int i = 1; i <= 4; i++) {
            for (FormattedCharSequence line : font.split(text("page_" + i), w)) {
                g.text(font, line, x, y, CHALK, false);
                y += 9;
            }
            y += 3;
        }
        if (face == Face.TOTALS) {
            for (int i = 0; i < Slate.Totals.ALL.size(); i++) {
                String name = Slate.Totals.NAMES.get(i);
                g.text(font, text("total_" + name), x, y, CHALK, false);
                Component n = text("of", i < yours.size() ? yours.get(i) : 0, Slate.Totals.ALL.get(i));
                g.text(font, n, x + w - font.width(n), y, FAINT, false);
                y += 16;
            }
        }
    }
}
