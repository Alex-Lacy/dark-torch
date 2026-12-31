package darktorch.garden.fledge.client;

import darktorch.DarkTorchMod;
import darktorch.garden.fledge.FledgePage;
import darktorch.garden.fledge.Order;
import darktorch.garden.fledge.Settings;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

/** The loft's page (spec 12), and the card that asks once about sounds and flashes. Plain text and buttons. */
final class PageScreen extends Screen {
    private static final int WIDE = 300, BUTTON = 20, SEND = 60;
    private static final Identifier ICON = DarkTorchMod.id("textures/gui/garden_fledge_page.png");
    private static final int ICON_SIZE = 16;
    private static final List<String> KINDS = List.of("downs", "crowns", "wings", "tails");
    /** The page's paragraphs, each with its lines. A line begins with a few words in bold. */
    private static final List<List<String>> TEXT = List.of(List.of("hurt", "lost", "permanent", "change", "leave"), List.of("trip"), List.of("down", "crown", "crooked", "wings", "tail"), List.of("egg", "catch"));

    private final FledgePage.Page page;
    private HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private @Nullable ScrollableLayout scroll;
    private boolean quiet, gentle, flock, totals;
    /** How far down it was when it was last made. */
    private double at;

    private double at() {
        return scroll == null ? at : scroll.getScrollAmount();
    }

    PageScreen(FledgePage.Page page, @Nullable PageScreen before) {
        super(text(page.first() ? "ask" : "title"));
        this.page = page;
        quiet = page.settings().quiet();
        gentle = page.settings().gentle();
        flock = page.settings().flock();
        totals = before != null && before.totals;
        at = before == null ? 0 : before.at();
    }

    private static MutableComponent text(String key, Object... with) {
        return Component.translatable("garden_fledge.darktorch.page." + key, with);
    }

    @Override
    protected void init() {
        // It is made again when the totals are asked for, or a bird is sent up. Whoever is reading stays where they were.
        at = at();
        layout = new HeaderAndFooterLayout(this);
        LinearLayout head = LinearLayout.horizontal().spacing(6);
        head.defaultCellSetting().alignVerticallyMiddle();
        head.addChild(ImageWidget.texture(ICON_SIZE, ICON_SIZE, ICON, ICON_SIZE, ICON_SIZE));
        head.addChild(new StringWidget(title, font));
        layout.addToHeader(head);
        LinearLayout rows = LinearLayout.vertical().spacing(6);
        if (page.first()) {
            paragraph(rows, text("ask.why"));
            switches(rows);
        } else {
            for (List<String> part : TEXT) paragraph(rows, CommonComponents.joinLines(part.stream().map(PageScreen::line).toList()));
            seen(rows);
            switches(rows);
            if (page.mine()) birds(rows);
        }
        scroll = new ScrollableLayout(minecraft, rows, layout.getContentHeight());
        layout.addToContents(scroll);
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).width(200).build());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
        scroll.visitChildren(c -> {
            if (c instanceof AbstractScrollArea area) area.setScrollAmount(at);
        });
    }

    @Override
    protected void repositionElements() {
        if (scroll == null) return;
        scroll.arrangeElements();
        scroll.setMaxHeight(layout.getContentHeight());
        layout.arrangeElements();
    }

    /** Its first words, and the rest of it if there is any. */
    private static Component line(String key) {
        MutableComponent all = text(key + ".bold").withStyle(ChatFormatting.BOLD);
        return Language.getInstance().has("garden_fledge.darktorch.page." + key) ? Component.empty().append(all).append(" ").append(text(key, FledgePage.numbers())) : all;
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
        paragraph(rows, text("seen", page.seen().stream().mapToInt(Integer::intValue).sum()).withStyle(ChatFormatting.BOLD));
        List<Order> orders = page.named();
        if (!orders.isEmpty()) paragraph(rows, text("seen.orders", orders.stream().map(o -> name("order", o).getString()).collect(Collectors.joining(", "))));
        if (totals) {
            List<Component> all = new ArrayList<>(IntStream.range(0, KINDS.size()).mapToObj(i -> text("seen_of." + KINDS.get(i), page.seen().get(i), FledgePage.all().get(i))).toList());
            all.add(text("seen_of.orders", orders.size(), Order.values().length));
            paragraph(rows, CommonComponents.joinLines(all));
        } else rows.addChild(Button.builder(text("totals"), b -> {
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
            row.addChild(new MultiLineTextWidget(text(knows.isEmpty() || r.chick() ? "row" : "row.knows", where, what, knows), font).setMaxWidth(WIDE - SEND - 6));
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
