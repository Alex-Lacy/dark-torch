package darktorch.garden.dim.client;

import darktorch.DarkTorchMod;
import darktorch.garden.dim.Arrivals;
import darktorch.garden.dim.DimSounds;
import darktorch.garden.dim.Drinking;
import darktorch.garden.dim.Kind;
import darktorch.garden.dim.Knacks;
import darktorch.garden.dim.PageNet;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

/**
 * The page (the Dark Room spec, section 11): plain sentences on what can and can't happen, who lives with you, and two
 * sliders, for how loud the Dims are and how bright they flash. The sliders are this player's own and are kept in
 * config/darktorch-garden-dim.properties.
 */
public final class DimPage extends Screen {
    private static final String KEY = "page.darktorch.garden_dim.";
    /** What can and can't happen; and, over the five shapes, how they come about. */
    private static final List<String> SENTENCES = List.of("safe", "stays", "waits", "away", "closed", "play", "carry", "drink", "sips", "run", "watch"), SHAPING = List.of("steer", "greet", "only");
    /** Ink on paper, the same paper your Dim holds up to the glass. */
    private static final int PAPER = 0xFFF1E6CB, SHEET = 0xFFE3D3B0, RIM = 0xFF6E5648, INK = 0xFF43324A, HEAD = 0xFF9A4A1C, FAINT = 0xFF8F7C78, RULE = 0x40705850, KNOB = 0xFFD6543C, LINE = 9, GAP = 5;

    // ---- The two settings ----

    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("darktorch-garden-dim.properties");
    private static float sound = 1;
    /** Less than 0 until the player has set it. */
    private static float flash = -1;

    static {
        if (Files.exists(FILE)) {
            Properties p = new Properties();
            try (Reader in = Files.newBufferedReader(FILE)) {
                p.load(in);
                sound = read(p, "sound", 1);
                flash = read(p, "flash", -1);
            } catch (IOException | IllegalArgumentException e) {
                DarkTorchMod.LOGGER.warn("Couldn't read {}; Dims are at full sound and flash", FILE, e);
            }
        }
    }

    private static float read(Properties p, String what, float unset) {
        String at = p.getProperty(what);
        float v = at == null ? unset : Float.parseFloat(at);
        return v >= 0 && v <= 1 ? v : unset;
    }

    /** Where the flash slider starts for a player who has Minecraft's own "Hide Lightning Flashes" on (section 16.4). */
    private static final float GENTLE = 0.6f;

    /** How much brighter than usual a flare burns for this player: 1 all of it, 0 none, so that the belly only closes. All of it until they turn it down. */
    public static float flash() {
        return flash >= 0 ? flash : Minecraft.getInstance().options.hideLightningFlash().get() ? GENTLE : 1;
    }

    /** How loud the Dims are for this player, from 0 to 1. The game's own slider for friendly creatures counts too. */
    public static float sound() {
        return sound;
    }

    private static void keep() {
        Properties p = new Properties();
        p.setProperty("sound", Float.toString(sound));
        if (flash >= 0) p.setProperty("flash", Float.toString(flash));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            p.store(out, "Dark Torch, the Dark Room: how loud Dims are and how brightly they flash, from 0 to 1");
        } catch (IOException e) {
            DarkTorchMod.LOGGER.warn("Couldn't keep {}", FILE, e);
        }
    }

    // ---- The screen ----

    private static final int HOW = 0, SHAPE = 1, HOME = 2, TRIED = 3, RAISED = 4;
    private static final List<String> TABS = List.of("tab.how", "tab.shape", "tab.home", "tab.tried", "tab.raised");
    /** As they stand from left to right. */
    private static final int[] ORDER = {HOW, RAISED, SHAPE, HOME, TRIED};

    private record Line(FormattedCharSequence text, int colour, int x, int y) {}

    /** A resident's portrait with its name and what drew it, or a pair that was tried; tip is said when it's pointed at. */
    private record Card(@Nullable Identifier portrait, @Nullable Component name, int colour, List<ItemStack> lights, Component tip, int x, int y, int wide, int high) {}

    /** The five shapes, longest first: torso and belly, wide by high, and the top of the head, as the Dims themselves are built (section 2). */
    private static final int[][] SHAPES = {{12, 16, 6, 13, 26}, {14, 14, 6, 11, 24}, {20, 11, 12, 8, 21}, {26, 13, 18, 10, 23}, {28, 15, 20, 12, 25}};
    private static final int SHAPES_HIGH = 66, PORTRAIT = 32, CARD = 36, PAIR = 19, BODY = 0xFF77698C, BELLY = 0xFFFF9A20, TUFT = 0xFFF07818;

    private List<PageNet.Row> residents;
    private List<PageNet.Pair> tried;
    private List<PageNet.Odd> odd;
    private List<PageNet.Life> line;
    private PageNet.Raised raised;
    private int stage;
    private final List<Line> lines = new ArrayList<>();
    private final List<Card> cards = new ArrayList<>();
    private final double[] scrolled = new double[TABS.size()];
    /** What the tab about the reader's own Dim draws, and where to point for a word on it. */
    private final List<Drawn> drawn = new ArrayList<>();
    private int tab, shapesAt = -1;
    private boolean counted, numbers;
    private int left, wide, top, bottom, long_;

    DimPage(PageNet.Open open) {
        super(Component.translatable(KEY + "title"));
        tells(open);
        // What it is all about comes first; after that, whoever lives here, or what your Dim is asking you to look at.
        tab = !PageNet.seen || residents.isEmpty() ? HOW : raised.starts().isEmpty() ? HOME : RAISED;
    }

    private void tells(PageNet.Open open) {
        residents = open.residents();
        tried = open.tried();
        odd = open.odd();
        stage = open.stage();
        line = open.line();
        raised = open.raised();
    }

    /** The server has sent it again while it is open: something on it has changed. */
    void again(PageNet.Open open) {
        tells(open);
        write();
    }

    @Override
    protected void init() {
        wide = Math.min(348, width - 24);
        left = (width - wide) / 2;
        top = 44;
        bottom = height - 40;
        int half = (wide - 10) / 2, words = 0, at = left;
        for (String t : TABS) words += font.width(Component.translatable(KEY + t));
        int each = Math.max(4, (wide - words) / TABS.size());
        for (int i : ORDER) {
            int to = i, across = font.width(Component.translatable(KEY + TABS.get(i))) + each;
            at += across;
            if (i == TRIED && tried.isEmpty() || i == HOME && residents.isEmpty() || i == RAISED && line.isEmpty()) continue;
            addRenderableWidget(new Tab(at - across, 24, across - 2, i, b -> {
                tab = to;
                write();
            }));
        }
        addRenderableWidget(new Slide(left, height - 34, half - 26, "sound", sound()) {
            @Override
            protected void applyValue() {
                sound = (float) value;
            }
        });
        addRenderableWidget(new Slide(left + half - 16, height - 34, half - 26, "flash", flash()) {
            @Override
            protected void applyValue() {
                flash = (float) value;
            }
        });
        addRenderableWidget(new Paper(left + wide - 44, height - 32, 44, 16, CommonComponents.GUI_DONE, b -> onClose()));
        write();
        // The sliders are on the screen now, which is all the server needs to know.
        PageNet.seen = true;
        ClientPacketDistributor.sendToServer(new PageNet.Seen());
    }

    /** Lays the open tab out for this width. */
    private void write() {
        lines.clear();
        cards.clear();
        drawn.clear();
        long_ = 2;
        shapesAt = -1;
        for (var w : List.copyOf(children())) if (w instanceof Lying) removeWidget(w);
        if (tab == HOW) for (String s : SENTENCES) if (Drinking.ON || !s.equals("drink") && !s.equals("sips")) line(Component.translatable(KEY + s), INK);
        if (tab == SHAPE) {
            shapesAt = long_;
            long_ += SHAPES_HIGH;
            for (String s : SHAPING) line(Component.translatable(KEY + s), INK);
        }
        if (tab == HOME) home();
        if (tab == TRIED) pairs();
        if (tab == RAISED) raised();
        if (tab == HOW) {
            // Off until it is pressed.
            if (counted) line(Component.translatable(KEY + "kinds.shown", Kind.values().length), HEAD);
            else addRenderableWidget(new Lying(left, font.width(Component.translatable(KEY + "kinds")) + 12, 16, Component.translatable(KEY + "kinds"), long_ + 2, () -> {
                counted = true;
                write();
                scrolled[tab] = furthest();
            }));
            if (!counted) long_ += 22;
        }
        scrolled[tab] = Mth.clamp(scrolled[tab], 0, furthest());
    }

    private void home() {
        int across = Math.max(1, (wide - 6) / 112), each = (wide - 6) / across, n = 0;
        for (PageNet.Row r : residents) {
            Kind k = Kind.of(r.kind());
            Component kind = Component.translatable(kind(k)), who = r.name().isEmpty() ? kind : Component.literal(r.name());
            Component came = Component.translatable(kind(k) + ".came");
            List<ItemStack> lights = Arrivals.drawnBy(k);
            // An odd one says what draws it in this world.
            for (PageNet.Odd o : odd) if (o.kind() == r.kind()) {
                lights = List.of(Arrivals.light(Kind.of(o.a())), Arrivals.light(Kind.of(o.b())));
                came = Component.translatable(KEY + "odd", light(o.a()), light(o.b()), Component.translatable(KEY + "odd." + Arrivals.Want.values()[o.want()].name().toLowerCase(Locale.ROOT)));
            }
            Component tip = Component.translatable(KEY + "row", r.name().isEmpty() ? kind : Component.translatable(KEY + "named", r.name(), kind), came);
            cards.add(new Card(portrait(k), who, INK, lights, tip, n % across * each, long_ + n / across * CARD, each - 4, CARD - 3));
            n++;
        }
        long_ += (n + across - 1) / across * CARD;
    }

    /** Those that drew somebody first, and then the rest. */
    private void pairs() {
        int each = (wide - 6) / 2, n = 0;
        for (int pass = 0; pass < 2; pass++) for (PageNet.Pair p : tried) {
            if (p.came() < 0 != (pass == 1)) continue;
            Component came = p.came() < 0 ? Component.translatable(KEY + "tried.nobody") : Component.translatable(kind(Kind.of(p.came())));
            cards.add(new Card(p.came() < 0 ? null : portrait(Kind.of(p.came())), came, p.came() < 0 ? FAINT : INK, List.of(Arrivals.light(Kind.of(p.a())), Arrivals.light(Kind.of(p.b()))),
                    Component.translatable(KEY + "tried.row", light(p.a()), light(p.b()), came), n % 2 * each, long_ + n / 2 * PAIR, each - 4, PAIR - 2));
            n++;
        }
        long_ += (n + 1) / 2 * PAIR;
    }

    // ---- Your Dim (section 17) ----

    /** A part of the tab that draws itself, and says something when it's pointed at. */
    private record Drawn(int x, int y, int wide, int high, @Nullable Component tip, Draws draws) {}

    private interface Draws {
        void at(GuiGraphicsExtractor g, int x, int y);
    }

    private static final List<String> KNACKS = List.of("spring", "glow", "slip", "thirst"), FIRSTS = List.of("tag", "seek", "drink", "ride", "run", "five", "show"), DEEDS = List.of("learned", "raced", "elder"),
            BODIES = List.of("young", "leaper", "beacon", "cowl", "cask", "flicker", "geyser", "lighthouse", "corona"), FLAMES = List.of("none", "warm", "cold", "strange"),
            CALLERS = List.of("hopper", "bright_one", "shy_one", "sponge", "pair", "unlit");
    /** The knacks' colours, and how tall the longest wick can be. */
    private static final int[] COLOURS = {0xFFE0604A, 0xFFF0B030, 0xFF7088B0, 0xFF30A8A0};
    private static final int WICK = 44, WICKS_HIGH = 82, LIFE = 38;

    private void raised() {
        PageNet.Life mine = null;
        for (PageNet.Life l : line) if (l.yours()) mine = l;
        if (mine == null) return;
        wicks(mine);
        if (!raised.starts().isEmpty()) passing(mine);
        if (mine.grown() == 0) firsts(mine);
        heading("line.title");
        for (PageNet.Life l : line) life(l);
        if (line.size() > 1) line(Component.translatable(KEY + "line.choose"), INK);
    }

    private void heading(String what) {
        line(Component.translatable(KEY + what), HEAD);
        long_ -= GAP - 2;
    }

    private void wicks(PageNet.Life mine) {
        int cap = Knacks.cap(mine.lives()), all = mine.knacks().stream().mapToInt(i -> i).sum(), across = (wide - 8) / 4;
        boolean full = all >= cap && !mine.elder();
        heading(mine.elder() ? "wicks.elder" : full ? "wicks.full" : "wicks");
        int y = long_;
        for (int i = 0; i < 4; i++) {
            int k = i, points = mine.knacks().get(i);
            Component tip = Component.translatable(KEY + "knack." + KNACKS.get(i));
            drawn.add(new Drawn(across * i, y, across - 4, WICKS_HIGH - 18, tip, (g, x, top) -> {
                wick(g, x + across / 2 - 2, top + WICK + 8, points, mine.lives(), COLOURS[k]);
                picture(g, "knack_" + KNACKS.get(k), x + across / 2 - 10, top + WICK + 8, 16, COLOURS[k]);
                if (numbers) middle(g, Component.literal(points + " / " + Knacks.single(mine.lives())), x + across / 2 + 20, top + WICK - 2, HEAD);
            }));
            Component name = Component.translatable(KEY + "knack." + KNACKS.get(i) + ".name");
            if (full && points > 0) addRenderableWidget(new Lying(left + across * i + 4, across - 12, 14, Component.translatable(KEY + "wicks.shorten"), y + WICKS_HIGH - 16, () -> ClientPacketDistributor.sendToServer(new PageNet.Shorten(k))));
            else drawn.add(new Drawn(across * i, y + WICKS_HIGH - 14, across - 4, 9, null, (g, x, top) -> middle(g, name, x + across / 2 - 2, top, INK)));
        }
        long_ += WICKS_HIGH + 4;
        if (numbers) line(Component.translatable(KEY + "wicks.numbers.shown", all, cap), INK);
        else {
            addRenderableWidget(new Lying(left, font.width(Component.translatable(KEY + "wicks.numbers")) + 12, 16, Component.translatable(KEY + "wicks.numbers"), long_, () -> {
                numbers = true;
                write();
            }));
            long_ += 22;
        }
    }

    /** One wick, standing on y: as long as its points, against the most this life could have, which is marked. */
    private void wick(GuiGraphicsExtractor g, int x, int y, int points, int lives, int colour) {
        int most = Knacks.single(lives), high = Math.round(WICK * points / (float) most);
        g.fill(x - 5, y - WICK, x + 6, y - WICK + 1, RULE);
        g.fill(x - 6, y - 1, x + 7, y, FAINT);
        g.fill(x - 1, y - Math.max(2, high), x + 2, y - 1, 0xFF5A4038);
        if (points == 0) return;
        // A flame at its tip, bent as the Dim's own is.
        int top = y - Math.max(2, high);
        g.fill(x - 2, top - 4, x + 3, top, colour);
        g.fill(x - 1, top - 6, x + 3, top - 4, colour);
        g.fill(x + 1, top - 8, x + 3, top - 6, colour);
        g.fill(x, top - 3, x + 2, top, 0xFFFFF4D8);
    }

    private void firsts(PageNet.Life mine) {
        boolean first = mine.lives() == 0;
        List<String> which = first ? FIRSTS : DEEDS;
        heading(raised.ready() ? "firsts.ready" : first ? "firsts" : "deeds");
        int across = Math.min(PORTRAIT + 10, (wide - 6) / which.size());
        for (int i = 0; i < which.size(); i++) {
            boolean done = (raised.firsts() & 1 << i) != 0;
            String name = (first ? "first_" : "deed_") + which.get(i);
            drawn.add(new Drawn(across * i, long_, PORTRAIT + 2, PORTRAIT + 2, Component.translatable(KEY + name), (g, x, y) -> {
                sheet(g, x, y, x + PORTRAIT + 2, y + PORTRAIT + 2, done ? 0xFFFFF6DE : SHEET);
                Identifier at = picture(name);
                if (at != null) g.blit(RenderPipelines.GUI_TEXTURED, at, x + 1, y + 1, 0, 0, PORTRAIT, PORTRAIT, 16, 16, 16, 16, done ? -1 : 0x38FFFFFF);
                else if (done) g.fill(x + 10, y + 10, x + PORTRAIT - 8, y + PORTRAIT - 8, TUFT);
                if (done) tick(g, x + PORTRAIT - 7, y + PORTRAIT - 6);
            }));
        }
        long_ += PORTRAIT + 8;
    }

    private static void tick(GuiGraphicsExtractor g, int x, int y) {
        for (int i = 0; i < 3; i++) g.fill(x + i, y + i + 1, x + i + 1, y + i + 3, HEAD);
        for (int i = 0; i < 5; i++) g.fill(x + 2 + i, y + 3 - i, x + 3 + i, y + 5 - i, HEAD);
    }

    /** Both of them side by side, before the player does anything: what the elder keeps, what the young one starts with, and that there is no going back. */
    private void passing(PageNet.Life mine) {
        heading("pass");
        int half = (wide - 10) / 2, y = long_;
        for (int side = 0; side < 2; side++) {
            boolean young = side == 1;
            List<FormattedCharSequence> says = font.split(Component.translatable(KEY + (young ? "pass.young" : "pass.elder"), Knacks.cap(mine.lives() + 1)), half - 46);
            List<Integer> has = young ? raised.starts() : mine.knacks();
            drawn.add(new Drawn((half + 4) * side, y, half, 78, null, (g, x, top) -> {
                sheet(g, x, top, x + half, top + 78, young ? 0xFFFFF6DE : SHEET);
                body(g, young ? 0 : mine.grown(), x + 3, top + 3);
                rings(g, mine.lives() + (young ? 1 : 0), x + 3, top + PORTRAIT + 6);
                if (young) g.fill(x + 3, top + PORTRAIT + 12, x + PORTRAIT + 3, top + PORTRAIT + 15, 0xFF000000 | raised.streak());
                for (int i = 0; i < 4; i++) {
                    int high = Math.round(20f * has.get(i) / Knacks.single(mine.lives() + 1));
                    g.fill(x + 4 + i * 8, top + 73, x + 10 + i * 8, top + 74, FAINT);
                    g.fill(x + 5 + i * 8, top + 73 - high, x + 9 + i * 8, top + 73, COLOURS[i]);
                }
                for (int i = 0; i < Math.min(8, says.size()); i++) g.text(font, says.get(i), x + 42, top + 4 + i * LINE, INK, false);
            }));
        }
        long_ += 84;
        line(Component.translatable(KEY + "pass.how"), INK);
        line(Component.translatable(KEY + "pass.undone"), KNOB);
    }

    /** One of the line: its body, a dot for each life before it, its name, and the pennants of the callers it beat. */
    private void life(PageNet.Life l) {
        int body = l.grown() & 15;
        Component is = Component.translatable(KEY + "body." + BODIES.get(body)), who = l.name().isEmpty() ? is : Component.literal(l.name());
        Component tip = Component.translatable(KEY + "life", l.lives() + 1, l.name().isEmpty() ? is : Component.translatable(KEY + "named", l.name(), is), Component.translatable(KEY + (l.elder() ? "life.elder" : l.grown() == 0 ? "life.young" : "life.grown")));
        drawn.add(new Drawn(0, long_, wide - 8, LIFE - 3, tip, (g, x, y) -> {
            sheet(g, x + 1, y + 1, x + wide - 8, y + LIFE - 3, l.yours() ? 0xFFFFF6DE : SHEET);
            body(g, l.grown(), x + 2, y + 1);
            g.text(font, who, x + PORTRAIT + 8, y + 5, l.yours() ? HEAD : INK, false);
            if (l.yours()) g.text(font, Component.translatable(KEY + "yours"), x + PORTRAIT + 14 + font.width(who), y + 5, FAINT, false);
            rings(g, l.lives(), x + PORTRAIT + 8, y + 17);
            g.fill(x + PORTRAIT + 8, y + 24, x + PORTRAIT + 16, y + 31, 0xFF000000 | l.belly());
            if ((l.grown() >> 4 & 3) != 0) picture(g, "flame_" + FLAMES.get(l.grown() >> 4 & 3), x + PORTRAIT + 20, y + 16, 16, TUFT);
            for (int i = 0; i < CALLERS.size(); i++) if ((l.beat() & 1 << i) != 0) picture(g, "pennant_" + CALLERS.get(i), x + wide - 116 + i * 17, y + 10, 16, COLOURS[i % 4]);
        }));
        long_ += LIFE;
    }

    private void body(GuiGraphicsExtractor g, int grown, int x, int y) {
        g.fill(x, y, x + PORTRAIT, y + PORTRAIT, 0xFF2A2030);
        Identifier at = picture("body_" + BODIES.get(Math.min(8, grown & 15)));
        // Until its own is painted, the Stub's.
        if (at == null) at = portrait(Kind.STUB);
        if (at != null) g.blit(RenderPipelines.GUI_TEXTURED, at, x, y, 0, 0, PORTRAIT, PORTRAIT, 16, 16, 16, 16);
    }

    /** A dot for each life before this one, as the rings on its wick. */
    private static void rings(GuiGraphicsExtractor g, int lives, int x, int y) {
        for (int i = 0; i < Math.min(lives, 12); i++) g.fill(x + i * 5, y, x + i * 5 + 3, y + 3, HEAD);
    }

    /** One of the small pictures of this tab, or a square of a colour until it is painted. */
    private static void picture(GuiGraphicsExtractor g, String name, int x, int y, int size, int colour) {
        Identifier at = picture(name);
        if (at != null) g.blit(RenderPipelines.GUI_TEXTURED, at, x, y, 0, 0, size, size, 16, 16, 16, 16);
        else g.fill(x + size / 4, y + size / 4, x + size * 3 / 4, y + size * 3 / 4, colour);
    }

    private static @Nullable Identifier picture(String name) {
        Identifier at = DarkTorchMod.id("textures/gui/garden/dim/" + name + ".png");
        return Minecraft.getInstance().getResourceManager().getResource(at).isPresent() ? at : null;
    }

    private static String kind(Kind k) {
        return "kind.darktorch.garden_dim." + k.name().toLowerCase(Locale.ROOT);
    }

    private static Component light(int family) {
        return Component.translatable("light.darktorch.garden_dim." + Kind.of(family).name().toLowerCase(Locale.ROOT));
    }

    /** A kind's picture, or null if nobody has painted it yet. */
    private static @Nullable Identifier portrait(Kind k) {
        Identifier at = DarkTorchMod.id("textures/gui/garden/dim/" + k.name().toLowerCase(Locale.ROOT) + ".png");
        return Minecraft.getInstance().getResourceManager().getResource(at).isPresent() ? at : null;
    }

    private void line(Component text, int colour) {
        for (FormattedCharSequence part : font.split(text, wide - 10)) {
            lines.add(new Line(part, colour, 0, long_));
            long_ += LINE;
        }
        long_ += GAP;
    }

    private int furthest() {
        return Math.max(0, long_ - GAP - (bottom - top));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double across, double up) {
        scrolled[tab] = Mth.clamp(scrolled[tab] - up * LINE * 2, 0, furthest());
        return true;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
        extractTransparentBackground(g);
        // The sheet, a little worn at the corners, with another under it.
        int x0 = left - 10, x1 = left + wide + 10, y0 = 4, y1 = height - 6;
        sheet(g, x0 + 3, y0 + 3, x1 + 3, y1 + 3, 0xFFC9B48E);
        sheet(g, x0, y0, x1, y1, PAPER);
        g.fill(left - 2, bottom + 2, left + wide + 2, bottom + 3, RULE);
    }

    private static void sheet(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int colour) {
        g.fill(x0 + 2, y0 - 1, x1 - 2, y1 + 1, RIM);
        g.fill(x0 - 1, y0 + 2, x1 + 1, y1 - 2, RIM);
        g.fill(x0, y0 + 1, x1, y1 - 1, RIM);
        g.fill(x0 + 2, y0, x1 - 2, y1, colour);
        g.fill(x0, y0 + 2, x1, y1 - 2, colour);
        g.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, colour);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
        int off = (int) scrolled[tab];
        for (var w : children()) if (w instanceof Lying c) {
            c.setY(top + c.at - off);
            c.visible = c.getY() >= top && c.getY() + c.getHeight() <= bottom;
        }
        super.extractRenderState(g, mx, my, a);
        middle(g, title, width / 2, 10, HEAD);
        g.enableScissor(left - 4, top, left + wide + 4, bottom);
        for (Line l : lines) {
            int y = top + l.y - off;
            if (y > top - LINE && y < bottom) g.text(font, l.text, left + l.x, y, l.colour, false);
        }
        Card pointed = null;
        for (Card c : cards) {
            int x = left + c.x, y = top + c.y - off;
            if (y <= top - c.high || y >= bottom) continue;
            boolean at = mx >= x && mx < x + c.wide && my >= Math.max(top, y) && my < Math.min(bottom, y + c.high);
            if (at) pointed = c;
            if (tab == HOME) resident(g, c, x, y, at);
            else pair(g, c, x, y, at);
        }
        Component said = null;
        for (Drawn d : drawn) {
            int x = left + d.x, y = top + d.y - off;
            if (y <= top - d.high || y >= bottom) continue;
            d.draws.at(g, x, y);
            if (d.tip != null && mx >= x && mx < x + d.wide && my >= Math.max(top, y) && my < Math.min(bottom, y + d.high)) said = d.tip;
        }
        if (shapesAt >= 0) shapes(g, top + shapesAt - off);
        g.disableScissor();
        if (said != null) g.setTooltipForNextFrame(font, font.split(said, 200), mx, my);
        if (pointed != null) g.setTooltipForNextFrame(font, font.split(pointed.tip, 200), mx, my);
        if (furthest() > 0) {
            int room = bottom - top, high = Math.max(12, room * room / long_), at = top + (int) ((room - high) * scrolled[tab] / furthest());
            g.fill(left + wide + 1, top, left + wide + 3, bottom, RULE);
            g.fill(left + wide, at, left + wide + 4, at + high, FAINT);
        }
    }

    private void resident(GuiGraphicsExtractor g, Card c, int x, int y, boolean pointed) {
        sheet(g, x + 1, y + 1, x + c.wide, y + c.high, pointed ? 0xFFFFF6DE : SHEET);
        // Every picture on a dark ground, as behind its glass.
        g.fill(x + 1, y + 1, x + PORTRAIT + 1, y + c.high, 0xFF2A2030);
        if (c.portrait != null) g.blit(RenderPipelines.GUI_TEXTURED, c.portrait, x + 1, y + 1, 0, 0, PORTRAIT, PORTRAIT, 16, 16, 16, 16);
        g.text(font, font.split(c.name, c.wide - PORTRAIT - 6).getFirst(), x + PORTRAIT + 5, y + 5, c.colour, false);
        for (int i = 0; i < c.lights.size(); i++) g.item(c.lights.get(i), x + PORTRAIT + 4 + i * 16, y + 15);
    }

    private void pair(GuiGraphicsExtractor g, Card c, int x, int y, boolean pointed) {
        if (pointed) g.fill(x, y, x + c.wide, y + c.high, 0xFFFFF6DE);
        for (int i = 0; i < 2; i++) g.item(c.lights.get(i), x + 1 + i * 18, y);
        g.fill(x + 40, y + 8, x + 46, y + 9, FAINT);
        g.fill(x + 44, y + 7, x + 45, y + 10, FAINT);
        if (c.portrait != null) {
            g.fill(x + 50, y, x + 66, y + 16, 0xFF2A2030);
            g.blit(RenderPipelines.GUI_TEXTURED, c.portrait, x + 50, y, 0, 0, 16, 16, 16, 16);
        }
        g.text(font, c.name, x + (c.portrait != null ? 70 : 51), y + 5, c.colour, false);
    }

    private void middle(GuiGraphicsExtractor g, Component text, int x, int y, int colour) {
        g.text(font, text, x - font.width(text) / 2, y, colour, false);
    }

    /** The five shapes in a row, drawn as chalk outlines but for the reader's own, with an arrow each way that says what goes there. */
    private void shapes(GuiGraphicsExtractor g, int y) {
        if (y > bottom || y < top - SHAPES_HIGH) return;
        int step = (wide - 8) / 5, floor = y + 35;
        for (int i = 0; i < 5; i++) {
            int[] s = SHAPES[i];
            int mid = left + step * i + step / 2, line = stage == i - 2 ? 0xFF3A2C46 : FAINT, head = floor - s[4], neck = floor - s[1];
            for (int pass = 0; pass < 2; pass++) {
                // The line first, and whatever is inside it over that.
                int in = pass, c = pass == 0 ? line : stage == i - 2 ? BODY : PAPER;
                g.fill(mid - s[0] / 2 + in, neck + (s[0] > 18 ? in : 0), mid + s[0] / 2 - in, floor - in, c);
                g.fill(mid - 9 + in, head + in, mid + 9 - in, neck + 2 - (s[0] > 18 ? 0 : in), c);
                g.fill(mid - 2 + in, head - 5 + in, mid + 2 - in, head + (pass == 0 ? 1 : 0), pass == 1 && stage == i - 2 ? TUFT : c);
                g.fill(mid + in, head - 8 + in, mid + 5 - in, head - 4 - (pass == 0 ? 0 : 1), pass == 1 && stage == i - 2 ? TUFT : c);
            }
            g.fill(mid - s[2] / 2, floor - s[3], mid + s[2] / 2, floor - 1, stage == i - 2 ? BELLY : 0x30FF9A20);
            for (int e = -1; e <= 1; e += 2) g.fill(mid + e * 4 - 1, head + 5, mid + e * 4 + 1, head + 9, stage == i - 2 ? 0xFFFFF4D8 : FAINT);
            if (stage == i - 2) middle(g, Component.translatable(KEY + "yours"), mid, floor + 3, HEAD);
        }
        Component tap = Component.translatable(KEY + "longer"), knock = Component.translatable(KEY + "rounder");
        g.fill(left + 4, floor + 13, left + wide - 12, floor + 14, RULE);
        g.text(font, tap, left, floor + 16, INK, false);
        g.text(font, knock, left + wide - 8 - font.width(knock), floor + 16, INK, false);
    }

    @Override
    public Component getNarrationMessage() {
        List<Component> all = new ArrayList<>(List.of(title));
        for (String s : SENTENCES) if (Drinking.ON || !s.equals("drink") && !s.equals("sips")) all.add(Component.translatable(KEY + s));
        for (String s : SHAPING) all.add(Component.translatable(KEY + s));
        if (!raised.starts().isEmpty()) for (String s : List.of("pass", "pass.how", "pass.undone")) all.add(Component.translatable(KEY + s));
        return CommonComponents.joinForNarration(all.toArray(Component[]::new));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        keep();
    }

    /** A button cut from the same paper. */
    private class Paper extends Button {
        Paper(int x, int y, int wide, int high, Component text, OnPress does) {
            super(x, y, wide, high, text, does, DEFAULT_NARRATION);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g, int mx, int my, float a) {
            sheet(g, getX() + 1, getY() + 1, getX() + getWidth() - 1, getY() + getHeight() - 1, isHoveredOrFocused() ? 0xFFFFF6DE : SHEET);
            middle(g, getMessage(), getX() + getWidth() / 2, getY() + (getHeight() - 8) / 2, isHoveredOrFocused() ? HEAD : INK);
        }
    }

    /** One of the headings at the top; the open one is underlined. */
    private final class Tab extends Paper {
        private final int which;

        Tab(int x, int y, int wide, int which, OnPress does) {
            super(x, y, wide, 15, Component.translatable(KEY + TABS.get(which)), does);
            this.which = which;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g, int mx, int my, float a) {
            boolean open = tab == which;
            middle(g, getMessage(), getX() + getWidth() / 2, getY() + 3, open ? HEAD : isHoveredOrFocused() ? INK : FAINT);
            g.fill(getX() + 6, getY() + 14, getX() + getWidth() - 6, getY() + (open ? 16 : 15), open ? HEAD : RULE);
        }
    }

    /** A button that lies among the lines and goes up and down with them, such as the one that says how many kinds there are. */
    private final class Lying extends Paper {
        final int at;

        Lying(int x, int wide, int high, Component text, int at, Runnable does) {
            super(x, 0, wide, high, text, b -> does.run());
            this.at = at;
        }
    }

    /** One of the two sliders: a line and a knob, as on the page your Dim holds up. What it's set to counts at once. */
    private abstract class Slide extends AbstractSliderButton {
        private final String what;

        Slide(int x, int y, int wide, String what, float at) {
            super(x, y, wide, 20, Component.empty(), at);
            this.what = what;
            updateMessage();
        }

        @Override
        public void extractWidgetRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
            int x = getX() + 4 + (int) (value * (getWidth() - 8)), y = getY() + 14;
            g.text(font, getMessage(), getX(), getY() + 1, isHoveredOrFocused() ? HEAD : INK, false);
            g.fill(getX(), y, getX() + getWidth(), y + 2, 0xFFB9A48C);
            g.fill(getX(), y, x, y + 2, FAINT);
            sheet(g, x - 3, y - 3, x + 3, y + 5, isHoveredOrFocused() ? 0xFFF07858 : KNOB);
            handleCursor(g);
        }

        @Override
        protected void updateMessage() {
            int much = (int) Math.round(value * 100);
            setMessage(Component.translatable(KEY + what, much == 0 ? Component.translatable(KEY + "off") : Component.literal(much + "%")));
        }
    }

    // ---- What the client hears ----

    @EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
    static final class Hears {
        @SubscribeEvent
        static void setUp(FMLClientSetupEvent event) {
            PageNet.page = o -> {
                if (Minecraft.getInstance().gui.screen() instanceof DimPage open) open.again(o);
                else Minecraft.getInstance().gui.setScreen(new DimPage(o));
            };
        }

        /** Whether a sound comes from a window: one of ours, or a block's own in a cell (a light set down, a bucket poured, a fire that crackles). */
        private static boolean ours(SoundInstance s) {
            if (s.getIdentifier().getNamespace().equals(DimSounds.NAMESPACE)) return true;
            var level = Minecraft.getInstance().level;
            return level != null && (s.getSource() == SoundSource.BLOCKS || s.getSource() == SoundSource.NEUTRAL) && !s.isRelative() && darktorch.garden.dim.Nook.front(level, net.minecraft.core.BlockPos.containing(s.getX(), s.getY(), s.getZ())) != null;
        }

        /** Every sound of a window is turned down by the slider, or left out at nothing. */
        @SubscribeEvent
        static void onSound(PlaySoundEvent event) {
            SoundInstance s = event.getSound();
            float much = sound();
            if (s == null || much >= 1 || !ours(s)) return;
            event.setSound(much <= 0 ? null : new Quieter(s, much));
        }
    }

    /** A sound at part of its loudness. */
    private record Quieter(SoundInstance of, float much) implements SoundInstance {
        @Override public Identifier getIdentifier() { return of.getIdentifier(); }
        @Override public @Nullable WeighedSoundEvents getOrResolve(SoundManager m) { return of.getOrResolve(m); }
        @Override public @Nullable Sound getSound() { return of.getSound(); }
        @Override public @Nullable WeighedSoundEvents getSoundEvent() { return of.getSoundEvent(); }
        @Override public SoundSource getSource() { return of.getSource(); }
        @Override public boolean isLooping() { return of.isLooping(); }
        @Override public boolean isRelative() { return of.isRelative(); }
        @Override public int getDelay() { return of.getDelay(); }
        @Override public float getVolume() { return of.getVolume() * much; }
        @Override public float getPitch() { return of.getPitch(); }
        @Override public double getX() { return of.getX(); }
        @Override public double getY() { return of.getY(); }
        @Override public double getZ() { return of.getZ(); }
        @Override public Attenuation getAttenuation() { return of.getAttenuation(); }
        @Override public boolean canStartSilent() { return of.canStartSilent(); }
        @Override public boolean canPlaySound() { return of.canPlaySound(); }
        @Override public java.util.concurrent.CompletableFuture<AudioStream> getStream(SoundBufferLibrary b, Sound s, boolean loops) { return of.getStream(b, s, loops); }
    }
}
