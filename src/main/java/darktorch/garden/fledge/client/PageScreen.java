package darktorch.garden.fledge.client;

import darktorch.garden.fledge.FledgePage;
import darktorch.garden.fledge.Order;
import darktorch.garden.fledge.Settings;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

/** The loft's page (spec 12), and the card that asks once about sounds and flashes. Plain text and buttons. */
final class PageScreen extends Screen {
    private static final int WIDE = 300, BUTTON = 20, SEND = 60;
    private static final List<String> KINDS = List.of("downs", "crowns", "wings", "tails");
    private static final List<String> LINES = List.of("hurt", "stays", "leaves", "down", "crown", "wings", "tail", "catch", "egg", "hop", "overhead");

    private final FledgePage.Page page;
    private HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private @Nullable ScrollableLayout scroll;
    private boolean quiet, gentle, flock, totals;

    PageScreen(FledgePage.Page page, @Nullable PageScreen before) {
        super(text(page.first() ? "ask" : "title"));
        this.page = page;
        quiet = page.settings().quiet();
        gentle = page.settings().gentle();
        flock = page.settings().flock();
        totals = before != null && before.totals;
    }

    private static MutableComponent text(String key, Object... with) {
        return Component.translatable("garden_fledge.darktorch.page." + key, with);
    }

    @Override
    protected void init() {
        // It is made again when the totals are asked for.
        layout = new HeaderAndFooterLayout(this);
        layout.addTitleHeader(title, font);
        LinearLayout rows = LinearLayout.vertical().spacing(6);
        if (page.first()) {
            paragraph(rows, text("ask.why"));
            switches(rows);
        } else {
            for (String line : LINES) paragraph(rows, text(line, FledgePage.numbers()));
            seen(rows);
            switches(rows);
            if (page.mine()) birds(rows);
        }
        scroll = new ScrollableLayout(minecraft, rows, layout.getContentHeight());
        layout.addToContents(scroll);
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).width(200).build());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
    }

    @Override
    protected void repositionElements() {
        if (scroll == null) return;
        scroll.arrangeElements();
        scroll.setMaxHeight(layout.getContentHeight());
        layout.arrangeElements();
    }

    private void paragraph(LinearLayout rows, Component text) {
        rows.addChild(new MultiLineTextWidget(text, font).setMaxWidth(WIDE));
    }

    private void switches(LinearLayout rows) {
        rows.addChild(CycleButton.onOffBuilder(quiet).create(0, 0, WIDE, BUTTON, text("quiet"), (b, on) -> {
            quiet = on;
            tell();
        }));
        rows.addChild(CycleButton.onOffBuilder(gentle).create(0, 0, WIDE, BUTTON, text("no_flashes"), (b, on) -> {
            gentle = on;
            tell();
        }));
        if (page.mine() && !page.first()) rows.addChild(CycleButton.onOffBuilder(flock).create(0, 0, WIDE, BUTTON, text("flock"), (b, on) -> {
            flock = on;
            tell();
        }));
    }

    /** What they have had. How much there is to have is told only to whoever asks. */
    private void seen(LinearLayout rows) {
        for (int i = 0; i < KINDS.size(); i++) paragraph(rows, totals ? text("seen_of." + KINDS.get(i), page.seen().get(i), FledgePage.all().get(i)) : text("seen." + KINDS.get(i), page.seen().get(i)));
        List<Order> orders = page.named();
        if (!orders.isEmpty() || totals) paragraph(rows, totals ? text("seen_of.orders", orders.size(), Order.values().length) : text("seen.orders", orders.size()));
        if (!orders.isEmpty()) paragraph(rows, Component.literal(orders.stream().map(o -> name("order", o).getString()).collect(Collectors.joining(", "))));
        if (!totals) rows.addChild(Button.builder(text("totals"), b -> {
            totals = true;
            rebuildWidgets();
        }).width(WIDE).build());
    }

    private void birds(LinearLayout rows) {
        for (FledgePage.Row r : page.birds()) {
            // The button is first, so that they stand in a column.
            LinearLayout row = LinearLayout.horizontal().spacing(6);
            Component what = r.stray() ? text("stray") : text("bird", name("down", r.marks().down()), name("crown", r.marks().crown()), name("wings", r.marks().wings()), name("tail", r.marks().tail()));
            String knows = r.knows().stream().map(m -> name("manoeuvre", m).getString()).collect(Collectors.joining(", "));
            Component where = text(r.chick() ? "chick" : r.overhead() ? "up" : r.home() ? "home" : "out");
            if (!r.chick() && (r.home() || r.overhead())) {
                Button send = Button.builder(text(r.overhead() ? "call_down" : "send_up"), b -> ClientPacketDistributor.sendToServer(new FledgePage.Send(r.id(), !r.overhead()))).width(SEND).build();
                send.active = !r.overhead() || !page.full();
                row.addChild(send);
            }
            row.addChild(new MultiLineTextWidget(text(knows.isEmpty() || r.chick() ? "row" : "row.knows", r.number(), where, what, knows), font).setMaxWidth(WIDE - SEND - 6));
            rows.addChild(row);
        }
    }

    private static Component name(String kind, Enum<?> e) {
        return Component.translatable("garden_fledge.darktorch." + kind + "." + e.name().toLowerCase(Locale.ROOT));
    }

    private void tell() {
        if (!page.first()) send();
    }

    private void send() {
        if (minecraft.getConnection() != null) ClientPacketDistributor.sendToServer(new FledgePage.Set(new Settings(quiet, gentle, flock)));
    }

    /** However the card is closed, that's an answer, and the stray comes. */
    @Override
    public void removed() {
        if (page.first()) send();
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
