package darktorch.garden.dim.client;

import darktorch.DarkTorchMod;
import darktorch.garden.dim.DimSounds;
import darktorch.garden.dim.Kind;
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
    private static final List<String> SENTENCES = List.of("safe", "stays", "waits", "away", "closed", "play", "steer", "greet");
    private static final int TEXT = 0xFFECE4F6, HEAD = 0xFFFFC870, LINE = 10, GAP = 5;

    // ---- The two settings ----

    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("darktorch-garden-dim.properties");
    private static float sound = 1, flash = 1;

    static {
        if (Files.exists(FILE)) {
            Properties p = new Properties();
            try (Reader in = Files.newBufferedReader(FILE)) {
                p.load(in);
                sound = read(p, "sound");
                flash = read(p, "flash");
            } catch (IOException | IllegalArgumentException e) {
                DarkTorchMod.LOGGER.warn("Couldn't read {}; Dims are at full sound and flash", FILE, e);
            }
        }
    }

    private static float read(Properties p, String what) {
        float v = Float.parseFloat(p.getProperty(what, "1"));
        return v >= 0 && v <= 1 ? v : 1;
    }

    /** How much brighter than usual a flare burns for this player: 1 all of it, 0 none, so that the belly only closes. None until they have had these sliders before them. */
    public static float flash() {
        return PageNet.seen ? flash : 0;
    }

    /** How loud the Dims are for this player, from 0 to 1. */
    public static float sound() {
        return sound;
    }

    private static void keep() {
        Properties p = new Properties();
        p.setProperty("sound", Float.toString(sound));
        p.setProperty("flash", Float.toString(flash));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            p.store(out, "Dark Torch, the Dark Room: how loud Dims are and how brightly they flash, from 0 to 1");
        } catch (IOException e) {
            DarkTorchMod.LOGGER.warn("Couldn't keep {}", FILE, e);
        }
    }

    // ---- The screen ----

    private record Line(FormattedCharSequence text, int colour, int x, int y) {}

    private record Picture(Identifier of, int y) {}

    /** The five shapes, longest first: torso and belly, wide by high, as the Dims themselves are built (section 2). */
    private static final int[][] SHAPES = {{6, 12, 3, 8}, {7, 12, 3, 7}, {10, 9, 6, 4}, {13, 9, 9, 5}, {14, 10, 10, 6}};
    private static final int SHAPES_HIGH = 52, PORTRAIT = 16, TORSO = 0xFF6A5C84, EDGE = 0xFF9C8CB8, BELLY = 0xFFFFA028, EYE = 0xFFFFF4D8, FAINT = 0xFF9088A0;

    private final List<PageNet.Row> residents;
    private final List<PageNet.Pair> tried;
    private final int stage;
    private final List<Line> lines = new ArrayList<>();
    private final List<Picture> pictures = new ArrayList<>();
    private int shapesAt;
    private boolean counted;
    private int left, wide, top, bottom, long_;
    private double scrolled;

    DimPage(PageNet.Open open) {
        super(Component.translatable(KEY + "title"));
        residents = open.residents();
        tried = open.tried();
        stage = open.stage();
    }

    @Override
    protected void init() {
        wide = Math.min(340, width - 24);
        left = (width - wide) / 2;
        top = 26;
        bottom = height - 58;
        int half = (wide - 6) / 2;
        addRenderableWidget(new Slide(left, height - 52, half, "sound", sound) {
            @Override
            protected void applyValue() {
                sound = (float) value;
            }
        });
        addRenderableWidget(new Slide(left + half + 6, height - 52, half, "flash", flash) {
            @Override
            protected void applyValue() {
                flash = (float) value;
            }
        });
        Button kinds = addRenderableWidget(Button.builder(Component.translatable(KEY + "kinds"), b -> {
            counted = true;
            b.active = false;
            write();
            scrolled = furthest();
        }).bounds(left, height - 28, half, 20).build());
        kinds.active = !counted;
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).bounds(left + half + 6, height - 28, half, 20).build());
        write();
        // The sliders are on the screen now, which is all the server needs to know.
        PageNet.seen = true;
        ClientPacketDistributor.sendToServer(new PageNet.Seen());
    }

    /** Lays the sentences out for this width. */
    private void write() {
        lines.clear();
        long_ = 0;
        pictures.clear();
        for (String s : SENTENCES) line(Component.translatable(KEY + s), TEXT);
        shapesAt = long_;
        long_ += SHAPES_HIGH + GAP;
        if (!residents.isEmpty()) {
            line(Component.translatable(KEY + "home"), HEAD);
            for (PageNet.Row r : residents) {
                String kind = "kind.darktorch.garden_dim." + Kind.of(r.kind()).name().toLowerCase(Locale.ROOT);
                Component who = r.name().isEmpty() ? Component.translatable(kind) : Component.translatable(KEY + "named", r.name(), Component.translatable(kind));
                // A kind nobody has painted yet has only its line.
                Identifier portrait = DarkTorchMod.id("textures/gui/garden/dim/" + Kind.of(r.kind()).name().toLowerCase(Locale.ROOT) + ".png");
                boolean painted = Minecraft.getInstance().getResourceManager().getResource(portrait).isPresent();
                int from = long_;
                if (painted) pictures.add(new Picture(portrait, from));
                line(Component.translatable(KEY + "row", who, Component.translatable(kind + ".came")), TEXT, painted ? PORTRAIT + 5 : 0);
                if (painted) long_ = Math.max(long_, from + PORTRAIT + GAP);
            }
        }
        if (!tried.isEmpty()) {
            line(Component.translatable(KEY + "tried"), HEAD);
            for (PageNet.Pair p : tried) {
                Component came = p.came() < 0 ? Component.translatable(KEY + "tried.nobody") : Component.translatable("kind.darktorch.garden_dim." + Kind.of(p.came()).name().toLowerCase(Locale.ROOT));
                line(Component.translatable(KEY + "tried.row", light(p.a()), light(p.b()), came), p.came() < 0 ? FAINT : TEXT);
            }
        }
        if (counted) line(Component.translatable(KEY + "kinds.shown", Kind.values().length), HEAD);
        scrolled = Mth.clamp(scrolled, 0, furthest());
    }

    private static Component light(int family) {
        return Component.translatable("light.darktorch.garden_dim." + Kind.of(family).name().toLowerCase(Locale.ROOT));
    }

    private void line(Component text, int colour) {
        line(text, colour, 0);
    }

    private void line(Component text, int colour, int in) {
        for (FormattedCharSequence part : font.split(text, wide - 8 - in)) {
            lines.add(new Line(part, colour, in, long_ + (in == 0 ? 0 : 4)));
            long_ += LINE;
        }
        long_ += GAP;
    }

    private int furthest() {
        return Math.max(0, long_ - GAP - (bottom - top));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double across, double up) {
        scrolled = Mth.clamp(scrolled - up * LINE * 2, 0, furthest());
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
        super.extractRenderState(g, mx, my, a);
        g.centeredText(font, title, width / 2, 10, HEAD);
        g.enableScissor(left, top, left + wide, bottom);
        for (Line l : lines) {
            int y = top + l.y - (int) scrolled;
            if (y > top - LINE && y < bottom) g.text(font, l.text, left + l.x, y, l.colour);
        }
        for (Picture p : pictures) {
            int y = top + p.y - (int) scrolled;
            if (y > top - PORTRAIT && y < bottom) g.blit(RenderPipelines.GUI_TEXTURED, p.of, left, y, 0, 0, PORTRAIT, PORTRAIT, PORTRAIT, PORTRAIT);
        }
        shapes(g, top + shapesAt - (int) scrolled);
        g.disableScissor();
        if (furthest() > 0) {
            int room = bottom - top, high = Math.max(12, room * room / long_), at = top + (int) ((room - high) * scrolled / furthest());
            g.fill(left + wide - 3, top, left + wide, bottom, 0x40FFFFFF);
            g.fill(left + wide - 3, at, left + wide, at + high, 0xFFB0A0C8);
        }
    }

    /** The five shapes in a row, the reader's own marked, with an arrow each way that says what goes there. */
    private void shapes(GuiGraphicsExtractor g, int y) {
        if (y > bottom || y < top - SHAPES_HIGH) return;
        int step = (wide - 8) / 5, floor = y + 26;
        for (int i = 0; i < 5; i++) {
            int[] s = SHAPES[i];
            int mid = left + step * i + step / 2;
            g.fill(mid - s[0], floor - s[1] * 2, mid + s[0], floor, EDGE);
            g.fill(mid - s[0] + 1, floor - s[1] * 2 + 1, mid + s[0] - 1, floor, TORSO);
            g.fill(mid - s[2], floor - s[3] * 2, mid + s[2], floor, BELLY);
            for (int e = -1; e <= 1; e += 2) g.fill(mid + e * 3 - 1, floor - s[1] * 2 + 2, mid + e * 3 + 1, floor - s[1] * 2 + 5, EYE);
            if (stage == i - 2) {
                g.fill(mid - 16, floor + 2, mid + 16, floor + 3, HEAD);
                g.centeredText(font, Component.translatable(KEY + "yours"), mid, floor + 5, HEAD);
            }
        }
        Component tap = Component.translatable(KEY + "longer"), knock = Component.translatable(KEY + "rounder");
        g.text(font, tap, left, floor + 16, FAINT);
        g.text(font, knock, left + wide - 8 - font.width(knock), floor + 16, FAINT);
    }

    @Override
    public Component getNarrationMessage() {
        List<Component> all = new ArrayList<>(List.of(title));
        for (String s : SENTENCES) all.add(Component.translatable(KEY + s));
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

    /** One of the two sliders. What it's set to counts at once. */
    private abstract static class Slide extends AbstractSliderButton {
        private final String what;

        Slide(int x, int y, int wide, String what, float at) {
            super(x, y, wide, 20, Component.empty(), at);
            this.what = what;
            updateMessage();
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
            PageNet.page = o -> Minecraft.getInstance().gui.setScreen(new DimPage(o));
        }

        /** Every sound of ours is turned down by the slider, or left out at nothing. */
        @SubscribeEvent
        static void onSound(PlaySoundEvent event) {
            SoundInstance s = event.getSound();
            if (s == null || sound >= 1 || !s.getIdentifier().getNamespace().equals(DimSounds.NAMESPACE)) return;
            event.setSound(sound <= 0 ? null : new Quieter(s, sound));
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
