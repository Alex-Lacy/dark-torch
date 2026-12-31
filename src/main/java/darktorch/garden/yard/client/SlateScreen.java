package darktorch.garden.yard.client;

import darktorch.DarkTorchMod;
import darktorch.garden.yard.Keeper;
import darktorch.garden.yard.Part;
import darktorch.garden.yard.Raising;
import darktorch.garden.yard.Slate;
import darktorch.garden.yard.Yard;
import java.util.List;
import java.util.Locale;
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
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The slate: her picture first, then what's written on the back, with its switches, and the totals behind a button that's shut to begin with. */
final class SlateScreen extends Screen {
    private static final Identifier PICTURE = DarkTorchMod.id("textures/item/garden_yard_slate.png");
    private static final int WIDE = 300, HIGH = 226, MARGIN = 12, STONE = 0xFF3C4046, EDGE = 0xFF23262A, CHALK = 0xFFE6E4DC, FAINT = 0xFFA9ABAB;

    static List<Integer> yours = List.of();

    private static List<Slate.Page> children = List.of();

    private enum Face {PICTURE, PAGE, TOTALS, CHILD}

    private Face face = Face.PICTURE;
    private boolean still;
    /** Whose page it's open at. */
    private int at;

    /** They come a moment after it's opened. */
    static void has(Slate.Pages pages) {
        children = pages.all();
        if (Minecraft.getInstance().gui.screen() instanceof SlateScreen s) {
            s.at = 0;
            s.rebuildWidgets();
        }
    }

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
            case PICTURE -> {
                button(text("turn"), children.isEmpty() ? x + w / 2 - 60 : x, foot, children.isEmpty() ? 120 : w / 2 - 2, () -> {
                    turns(Face.PAGE);
                    sends();
                });
                if (!children.isEmpty()) button(text("children"), x + w / 2 + 2, foot, w / 2 - 2, () -> turns(Face.CHILD));
            }
            case CHILD -> {
                button(text("back"), x + w / 2 - 40, foot, 80, () -> turns(Face.PICTURE));
                if (children.size() > 1) {
                    button(text("before"), x, foot, 60, () -> goes(-1));
                    button(text("after"), x + w - 60, foot, 60, () -> goes(1));
                }
            }
            case PAGE -> {
                toggle("quiet", x, foot - 40, w / 2 - 2, YardSettings.QUIET);
                toggle("no_flashes", x + w / 2 + 2, foot - 40, w / 2 - 2, YardSettings.NO_FLASHES);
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

    private void goes(int by) {
        at = Math.floorMod(at + by, children.size());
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
        if (face == Face.PAGE) y -= 5;
        if (face == Face.PAGE) for (int i = 1; i <= 5; i++) {
            for (FormattedCharSequence line : font.split(text("page_" + i), w)) {
                g.text(font, line, x, y, CHALK, false);
                y += 9;
            }
            y += 2;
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
        if (face == Face.CHILD && at < children.size()) child(g, children.get(at), x, y, w, a);
    }

    /** Which picture goes with which row, from the top. */
    private static final Raising.Tally[] ROWS = Raising.Tally.values();
    private static final int SIDE = 16, ROW = 24, STROKES = 5, APART = 11, DRAWN = 104;

    /** Her on one side; on the other her strokes, and under them how many different things she's done. */
    private void child(GuiGraphicsExtractor g, Slate.Page her, int x, int y, int w, float a) {
        YardChildRenderer.State s = new YardChildRenderer.State();
        s.entityType = Yard.CHILD.get();
        s.boundingBoxWidth = s.entityType.getWidth();
        s.boundingBoxHeight = s.entityType.getHeight();
        s.scale = 1;
        s.ageInTicks = Minecraft.getInstance().player == null ? 0 : Minecraft.getInstance().player.tickCount + a;
        s.into = s.wasInto = s.ageInTicks;
        s.bodyRot = 180 + 24;
        OnBack.looks(s, her.looks());
        g.entity(s, 50, new Vector3f(0, s.boundingBoxHeight / 2 + 0.83f, 0), new Quaternionf().rotateZ((float) Math.PI), new Quaternionf(), x, y, x + DRAWN, y + 160);

        int left = x + DRAWN + 16, down = y + 2;
        for (int i = 0; i < ROWS.length; i++, down += ROW) {
            tally(g, ROWS[i], left, down);
            // Cut one at a time, and no two quite the same.
            for (int n = 0; n < Math.min(STROKES, her.ranks().get(i)); n++) {
                int sx = left + SIDE + 16 + n * APART, up = (n * 7 + i * 3) % 3, on = (n + i) % 2;
                g.fill(sx + on, down + up, sx + on + 2, down + 8, CHALK);
                g.fill(sx, down + 8, sx + 2, down + SIDE - (up + n) % 3, CHALK);
            }
        }
        g.text(font, her.of() == 0 ? Component.literal(String.valueOf(her.things())) : text("of", Math.min(her.things(), her.of()), her.of()), left, down + 6, CHALK, false);

        // Those above hers first, as they stand on her plinth, and hers beside them.
        down = y + 146;
        for (Slate.Handed h : her.above()) {
            tally(g, ROWS[(h.mark() - 1) / 15 % ROWS.length], left, down);
            Part with = h.with();
            if (with != null) g.text(font, Component.translatable("garden_yard.darktorch.part." + with.id()), left + SIDE + 4, down + 4, FAINT, false);
            down += SIDE + 2;
        }
        if (her.mark() > 0) tally(g, ROWS[(her.mark() - 1) / 15 % ROWS.length], x + w - SIDE, y + 146);
    }

    private static void tally(GuiGraphicsExtractor g, Raising.Tally of, int x, int y) {
        g.blit(RenderPipelines.GUI_TEXTURED, DarkTorchMod.id("textures/gui/garden_yard/tally_" + of.name().toLowerCase(Locale.ROOT) + ".png"), x, y, 0, 0, SIDE, SIDE, SIDE, SIDE);
    }
}
