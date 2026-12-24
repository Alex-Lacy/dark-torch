package darktorch.client.raziel;

import darktorch.DarkTorchMod;
import darktorch.raziel.Letters;
import darktorch.raziel.Mode;
import darktorch.raziel.RazielConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** The face of the Book: he greets you, you type, he answers. */
final class RazielScreen extends Screen {
    private static final int WIDTH = 304, HEIGHT = 216, COLUMN = 272, MARGIN = 16;
    private static final int HEAD = 24, FOOT = 40;
    private static final int LONGEST = 300;
    /** Between one exchange and the next, and between a question and its answer. */
    private static final int GAP = 6, HALF_GAP = 2;
    private static final int LETTERS = 0xFFA9D0FF, EDGE = 0xFF5F93E0, DEEP = 0xFF2A55A8, DIM = 0xFF6C86B5, GOLD = 0xFFFFD36B;
    private static final double TOO_FAR = 9;
    private static final Identifier TABLET = panel("tablet"), TERMINAL = panel("terminal");
    /** The machine's case is this much taller: keys and lamps, under the same page. */
    private static final int KEYS = 24;
    private static final int LAMP = 0xFFFFD36B, UNLIT = 0xFF3A3222, LABEL = 0xFF8A7742;

    private static Identifier panel(String name) {
        return Identifier.fromNamespaceAndPath("darktorch_raziel", "textures/gui/" + name + ".png");
    }

    /** What you were typing, kept if the screen closes on you. */
    private static String draft = "";

    private final Letters.Open opened;
    /** Whether the machine frames it, and whether the machine itself answers. */
    private final boolean framed, machine;
    private Letters.View view;
    private final List<Page> pages = new ArrayList<>();
    private boolean thinking, notice;
    private long nextAt;
    private EditBox box;
    private Button accept, decline, plead;
    /** The seal that what is typed next is a plea for, or null for an ordinary question. */
    private Letters.Seal pleading;
    /** Lines on the page still in glyphs, by seal. */
    private final Map<String, Page> sealed = new HashMap<>();
    private int left, top;
    /** Where the page is scrolled to, in pixels, and where the last question starts, so a long answer opens at its beginning. */
    private double scroll;
    private int lastAsked;
    private int hurt;

    RazielScreen(Letters.Open m) {
        super(m.mode() == Mode.ALONE ? Component.translatable("raziel.title") : Component.translatable(m.mode() == Mode.MACHINE ? "raziel.title.machine" : "raziel.title.seated")
                .append(" // ").append(Component.translatable(m.mode() == Mode.MACHINE ? "raziel.socket.empty" : "raziel.socket.seated")));
        opened = m;
        framed = m.mode() != Mode.ALONE;
        machine = m.mode() == Mode.MACHINE;
        thinking = m.thinking();
        see(m.view());
    }

    private void see(Letters.View v) {
        view = v;
        nextAt = System.currentTimeMillis() + v.waitSeconds() * 1000L;
    }

    /** A line of glyphs for each shut seal come up against, and the words of any that has opened since. */
    private void writeSeals() {
        for (Letters.Seal s : view.seals()) {
            if (s.canPlead() && !sealed.containsKey(s.id())) {
                Page p = new Page(font, Page.Hand.SEALED, Component.translatable("raziel.seal.line", s.label()).getString(), List.of(), COLUMN, 0);
                sealed.put(s.id(), p);
                pages.add(p);
                write(Page.Hand.NOTE, Component.translatable("raziel.seal.how", s.label()).getString(), List.of());
            } else if (s.open() && sealed.containsKey(s.id()) && sealed.get(s.id()).sealed()) sealed.get(s.id()).breaks(System.currentTimeMillis());
        }
    }

    // ---- Opening and closing ----

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT - (framed ? KEYS : 0)) / 2;
        if (pages.isEmpty()) {
            write(Page.Hand.HIS, opened.greeting().getString(), machine ? List.of() : numbers(opened.greeting().getString()));
            for (Letters.Said s : opened.said()) {
                asked(s.question());
                pages.add(new Page(font, Page.Hand.HIS, s.answer(), s.marked(), COLUMN, 0, machine));
            }
            writeSeals();
            follow();
        }
        box = new EditBox(font, left + MARGIN + 10, top + HEIGHT - FOOT + 8, COLUMN - 62, 12, box, Component.translatable("raziel.box"));
        box.setMaxLength(LONGEST);
        box.setBordered(false);
        box.setTextColor(LETTERS);
        box.setTextShadow(false);
        box.setValue(draft);
        box.setResponder(s -> draft = s);
        addRenderableWidget(box);
        accept = addRenderableWidget(Button.builder(Component.translatable("raziel.notice.accept"), b -> answerNotice(true)).bounds(left + MARGIN, top + HEIGHT - FOOT - 26, 132, 20).build());
        decline = addRenderableWidget(Button.builder(Component.translatable("raziel.notice.decline"), b -> answerNotice(false)).bounds(left + WIDTH - MARGIN - 132, top + HEIGHT - FOOT - 26, 132, 20).build());
        plead = addRenderableWidget(Button.builder(Component.translatable("raziel.plead"), b -> nextPlea()).bounds(left + WIDTH - MARGIN - 40, top + HEIGHT - FOOT + 4, 40, 16).build());
        pleadFor(pleading);
        showNotice(notice);
    }

    // ---- Pleading ----

    private List<Letters.Seal> pleadable() {
        return view.seals().stream().filter(Letters.Seal::canPlead).toList();
    }

    /** What is typed next is for this seal, or an ordinary question if there is none. */
    private void pleadFor(Letters.Seal seal) {
        pleading = seal;
        Component hint = seal == null ? Component.translatable("raziel.hint") : Component.translatable("raziel.plead.hint");
        box.setHint(hint.copy().withStyle(Style.EMPTY.withColor(DIM & 0xFFFFFF)));
        box.setTextColor(seal == null ? LETTERS : GOLD);
        plead.visible = !pleadable().isEmpty() && !view.asleep();
        plead.setMessage(Component.translatable(seal == null ? "raziel.plead" : "raziel.plead.back"));
    }

    /** Each press goes on to the next seal there is to plead for, then back to asking. */
    private void nextPlea() {
        List<Letters.Seal> all = pleadable();
        int next = pleading == null ? 0 : all.stream().map(Letters.Seal::id).toList().indexOf(pleading.id()) + 1;
        pleadFor(next < all.size() ? all.get(next) : null);
        if (pleading == null) return;
        write(Page.Hand.NOTE, Component.translatable("raziel.plead.for", pleading.label()).getString(), List.of());
        scroll = farthest();
    }

    @Override
    protected void setInitialFocus() {
        // The box is ready to type in, unless there is a notice to read first.
        if (!view.notice()) setInitialFocus(box);
    }

    @Override
    public void tick() {
        var p = minecraft.player;
        if (p == null) return;
        // Hurt, gone from beside it, or it was broken or had its Book taken out or put in: the screen closes, and keeps what you had typed.
        if (!(p.level().getBlockEntity(opened.book()) instanceof darktorch.raziel.Desk d) || !d.speaksAs(opened.mode()) || p.hurtTime > hurt || p.position().distanceTo(Vec3.atCenterOf(opened.book())) > TOO_FAR) onClose();
        hurt = p.hurtTime;
        long now = System.currentTimeMillis();
        for (Page page : pages) if (page.newlyStruck(now) > 0) sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.2f + 0.3f * (float) Math.random());
    }

    @Override
    public void removed() {
        if (minecraft.getConnection() != null) ClientPacketDistributor.sendToServer(new Letters.Close(opened.book()));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    // ---- The notice, before anything typed is sent anywhere ----

    private void showNotice(boolean show) {
        notice = show;
        accept.visible = decline.visible = show;
        box.setEditable(!show && !thinking);
        if (show) setFocused(null);
    }

    private void answerNotice(boolean yes) {
        if (yes) {
            ClientPacketDistributor.sendToServer(new Letters.Accept(opened.book()));
            view = new Letters.View(view.asleep(), false, view.left(), view.pleas(), view.waitSeconds(), view.seals());
        }
        showNotice(false);
        if (yes) setFocused(box);
    }

    // ---- Asking and answering ----

    private static List<String> numbers(String s) {
        return darktorch.raziel.core.Oracle.numbers(s);
    }

    private void write(Page.Hand hand, String text, List<String> marked) {
        pages.add(new Page(font, hand, text, marked, COLUMN, hand != Page.Hand.HIS || RazielConfig.PLAIN_TEXT.get() ? 0 : System.currentTimeMillis(), machine));
    }

    private void asked(String question) {
        lastAsked = contentHeight() - (pages.isEmpty() ? 0 : HALF_GAP);
        pages.add(new Page(font, Page.Hand.YOURS, minecraft.getUser().getName() + (framed ? "> " : ": ") + question, List.of(), COLUMN, 0));
    }

    private int waitSeconds() {
        return (int) Math.max(0, (nextAt - System.currentTimeMillis() + 999) / 1000);
    }

    private void send() {
        String text = box.getValue().strip();
        if (text.isEmpty() || thinking || waitSeconds() > 0) return;
        for (Page p : pages) p.settle();
        asked(text);
        thinking = true;
        box.setValue("");
        box.setEditable(false);
        follow();
        sound(machine ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.BOOK_PAGE_TURN, 1f);
        ClientPacketDistributor.sendToServer(pleading == null ? new Letters.Ask(opened.book(), text) : new Letters.Plead(opened.book(), pleading.id(), text));
        if (pleading != null) pleadFor(null);
    }

    void reply(Letters.Reply r) {
        thinking = false;
        see(r.view());
        box.setEditable(!notice);
        if (!r.outcome().equals("answer")) write(Page.Hand.NOTE, Letters.words(r.outcome(), opened.mode(), r.title(), r.view().waitSeconds()).getString(), List.of());
        if (!r.text().isEmpty()) write(Page.Hand.HIS, r.text(), r.marked());
        writeSeals();
        pleadFor(null);
        follow();
        sound(machine ? SoundEvents.NOTE_BLOCK_BIT.value() : SoundEvents.ENCHANTMENT_TABLE_USE, machine ? 0.7f : 1.4f);
        if (r.outcome().equals("notice")) showNotice(true);
    }

    private void sound(net.minecraft.sounds.SoundEvent s, float pitch) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, 0.6f));
    }

    // ---- Keys and mouse ----

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (e.isConfirmation() && getFocused() == box) {
            send();
            return true;
        }
        return super.keyPressed(e);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        if (view.notice() && !notice && box.isMouseOver(e.x(), e.y())) {
            showNotice(true);
            return true;
        }
        // A click on the page skips the glyphs.
        if (!super.mouseClicked(e, twice)) for (Page p : pages) p.settle();
        // Whatever was clicked, what you type next goes in the box.
        if (!view.notice()) setFocused(box);
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent e) {
        if (view.notice() && !notice) {
            showNotice(true);
            return true;
        }
        return super.charTyped(e);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        scroll = Mth.clamp(scroll - sy * Page.LINE * 2, 0, farthest());
        return true;
    }

    // ---- The page ----

    private int gapAfter(int i) {
        return i + 1 < pages.size() && pages.get(i + 1).hand() != Page.Hand.YOURS ? HALF_GAP : GAP;
    }

    private int contentHeight() {
        int h = 0;
        for (int i = 0; i < pages.size(); i++) h += pages.get(i).height() + gapAfter(i);
        return h;
    }

    private int farthest() {
        return Math.max(0, contentHeight() + (thinking ? Page.LINE : 0) - (HEIGHT - HEAD - FOOT - 4));
    }

    /** To the end of the page, or to the last question if what follows is longer than the page. */
    private void follow() {
        scroll = opened.said().isEmpty() && lastAsked == 0 ? 0 : Math.min(farthest(), lastAsked);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        super.extractBackground(g, mouseX, mouseY, a);
        g.blit(RenderPipelines.GUI_TEXTURED, framed ? TERMINAL : TABLET, left, top, 0, 0, WIDTH, HEIGHT + (framed ? KEYS : 0), 512, 256);
        if (framed) drawLamps(g);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        super.extractRenderState(g, mouseX, mouseY, a);
        long now = System.currentTimeMillis();
        int x = left + MARGIN, bodyTop = top + HEAD, bodyBottom = top + HEIGHT - FOOT;
        g.text(font, title, x, top + 9, LETTERS, false);
        if (view.asleep()) {
            Component sleeps = Component.translatable(machine ? "raziel.sleeps.machine" : "raziel.sleeps");
            g.text(font, sleeps, left + WIDTH - MARGIN - font.width(sleeps), top + 9, DIM, false);
        } else drawSeals(g, mouseX, mouseY);
        if (notice) drawNotice(g, x, bodyTop + 4);
        else {
            g.enableScissor(left, bodyTop, left + WIDTH, bodyBottom - 1);
            int y = bodyTop + 4 - (int) scroll;
            for (int i = 0; i < pages.size(); i++) {
                pages.get(i).draw(g, font, x, y, bodyTop, bodyBottom, now);
                y += pages.get(i).height() + gapAfter(i);
            }
            if (thinking) drawThinking(g, x, y - GAP + HALF_GAP, now);
            g.disableScissor();
            drawScrollbar(g, bodyTop + 2, bodyBottom - 3);
        }
        g.text(font, ">", x, top + HEIGHT - FOOT + 8, pleading == null ? EDGE : GOLD, false);
        int wait = waitSeconds();
        String count = wait > 0 && !thinking ? Component.translatable("raziel.wait", wait).getString() : box.getValue().length() + " / " + LONGEST;
        g.text(font, count, left + WIDTH - MARGIN - font.width(count), top + HEIGHT - 14, DIM, false);
        if (!view.asleep()) drawTally(g, x, top + HEIGHT - 14);
    }

    private void drawNotice(GuiGraphicsExtractor g, int x, int y) {
        for (FormattedCharSequence line : font.split(Component.translatable("raziel.notice"), COLUMN)) {
            g.text(font, line, x, y, 0xFFDCEBFF, false);
            y += Page.LINE;
        }
    }

    private void drawLamps(GuiGraphicsExtractor g) {
        int x = left + MARGIN, y = top + HEIGHT + 13;
        x = lamp(g, x, y, Component.translatable("raziel.lamp.power"), !view.asleep());
        x = lamp(g, x, y, Component.translatable("raziel.lamp.book"), !machine);
        long open = view.seals().stream().filter(Letters.Seal::open).count();
        lamp(g, x, y, machine ? Component.translatable("raziel.lamp.seal") : Component.translatable("raziel.lamp.seals", open, view.seals().size()), open > 0);
    }

    private int lamp(GuiGraphicsExtractor g, int x, int y, Component label, boolean lit) {
        disc(g, x, y - 1, 2, lit ? LAMP : UNLIT);
        g.text(font, label, x + 11, y, LABEL, false);
        return x + 11 + font.width(label) + 10;
    }

    /** While he looks for it: a row of glyphs that won't settle. The machine runs a light along a row of cells. */
    private void drawThinking(GuiGraphicsExtractor g, int x, int y, long now) {
        for (int i = 0; machine && i < 16; i++) g.fill(x + i * 6, y, x + i * 6 + 4, y + 7, Math.floorMod(now / 70 - i, 16) < 5 ? EDGE : DEEP & 0x60FFFFFF);
        if (machine) return;
        for (int i = 0; i < 24; i++) {
            float wave = 0.5f + 0.5f * Mth.sin(now / 180f - i * 0.45f);
            int alpha = (int) (60 + 195 * wave);
            g.text(font, Page.glyph((char) ('a' + Math.floorMod((i * 31L + now / 120) * 2654435761L >> 8, 26))), x + i * 7, y, alpha << 24 | EDGE & 0xFFFFFF, false);
        }
    }

    private void drawScrollbar(GuiGraphicsExtractor g, int from, int to) {
        int far = farthest();
        if (far == 0) return;
        int track = to - from, bar = Math.max(12, track * track / (track + far)), at = from + (int) ((track - bar) * scroll / far);
        g.fill(left + WIDTH - 9, from, left + WIDTH - 7, to, DEEP & 0x60FFFFFF);
        g.fill(left + WIDTH - 9, at, left + WIDTH - 7, at + bar, EDGE);
    }

    /** A mark for each seal there is, from the right: a ring if shut, filled with light if open, a second ring if great, "?" if not yet met. */
    private void drawSeals(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int x = left + WIDTH - MARGIN - 9, y = top + 8;
        for (int i = view.seals().size() - 1; i >= 0; i--, x -= 13) {
            Letters.Seal s = view.seals().get(i);
            if (!s.met()) g.text(font, "?", x + 2, y + 1, DIM, false);
            else {
                int c = s.open() ? GOLD : EDGE;
                disc(g, x, y, 0, c);
                disc(g, x, y, 1, s.open() ? c : 0xFF0D1A3F);
                if (s.great()) disc(g, x, y, 2, s.open() ? 0xFF0D1A3F : c);
                if (s.great()) disc(g, x, y, 3, s.open() ? c : 0xFF0D1A3F);
            }
            if (mouseX < x || mouseX >= x + 9 || mouseY < y || mouseY >= y + 9) continue;
            List<Component> about = new ArrayList<>();
            about.add(s.met() ? Component.literal(s.label()) : Component.translatable("raziel.seal.unmet"));
            for (String line : Component.translatable(!s.met() ? "raziel.seal.unmet.how" : s.open() ? "raziel.seal.open" : s.canPlead() ? "raziel.seal.shut.plead" : "raziel.seal.shut").getString().split("\n"))
                about.add(Component.literal(line).withStyle(Style.EMPTY.withColor(DIM & 0xFFFFFF)));
            if (!s.first().isEmpty()) about.add(Component.translatable("raziel.seal.first", s.first()).withStyle(Style.EMPTY.withColor(DIM & 0xFFFFFF)));
            g.setTooltipForNextFrame(font, about, java.util.Optional.empty(), mouseX, mouseY);
        }
    }

    /** A disc 9 across, less {@code in} from each side. */
    private static void disc(GuiGraphicsExtractor g, int x, int y, int in, int colour) {
        int size = 9 - 2 * in, cut = size > 5 ? 2 : 1;
        for (int row = 0; row < size; row++) {
            int gap = Math.max(0, cut - Math.min(row, size - 1 - row));
            g.fill(x + in + gap, y + in + row, x + 9 - in - gap, y + in + row + 1, colour);
        }
    }

    /** Questions left today, or pleas, cut as tally marks in fives. */
    private void drawTally(GuiGraphicsExtractor g, int x, int y) {
        Component today = Component.translatable(pleading == null ? "raziel.today" : "raziel.pleas");
        int left = pleading == null ? view.left() : view.pleas();
        g.text(font, today, x, y, DIM, false);
        x += font.width(today) + 5;
        if (left > 40 || left == 0) {
            g.text(font, String.valueOf(left), x, y, LETTERS, false);
            return;
        }
        for (int i = 0; i < left; i++) {
            if (i % 5 < 4) g.fill(x + i % 5 * 2, y, x + i % 5 * 2 + 1, y + 7, LETTERS);
            else {
                for (int s = 0; s < 9; s++) g.fill(x - 1 + s, y + 5 - s / 2, x + s, y + 6 - s / 2, LETTERS);
                x += 13;
            }
        }
    }
}
