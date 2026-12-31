package darktorch.garden.makeshift.life.client;

import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.life.Country;
import darktorch.garden.makeshift.life.Life;
import darktorch.garden.makeshift.life.PageMessage;
import darktorch.garden.makeshift.life.Totems;
import darktorch.garden.makeshift.life.Ways;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

/** The page: who you have met, what they have worn and been marked with, and how high they have stood, who holds on to whom, and the way to each of them and to each crew. Pictures first, with gaps where there is more to find. */
final class PageScreen extends Screen {
    private static final int WIDE = 300, MARGIN = 12, HEAD = 34, ROW = 11, GAP = 8, ACROSS = 10;
    private static final int PAPER = 0xFFEFE4CC, EDGE = 0xFF3A3230, INK = 0xFF2A2422, FAINT = 0xFF85776A, EMPTY = 0xFFD8CAAE, SOOT = Pictures.SOOT, CREAM = Pictures.CREAM;
    /** How many there are to meet. */
    private static final int EVERYBODY = Country.values().length;
    /** The ring of friends: how wide and high, and how big each of them is on it at most, and the room each takes. */
    private static final int RING_WIDE = 236, RING_HIGH = 76, RING_ROOM = 26;
    private static final float RING_BIG = 0.65f;
    /** The marks whose pictures come from the Abyss. */
    private static final int ABYSS = Mark.ECHO.ordinal();
    /** One block to stand for each family, in the families' own order. */
    private final List<Block> samples = java.util.Arrays.stream(Family.values()).map(Totems::sample).toList();

    /**
     * Each somebody's dots, in quarters of a pixel: the air between, then how wide and tall each is, and how much higher the left one sits. The
     * same twelve as it wears.
     */
    private static final int[][] DOTS = {{4, 6, 10, 6, 10, 0}, {4, 5, 7, 5, 7, 0}, {4, 5, 13, 5, 13, 0}, {4, 8, 7, 8, 7, 0}, {8, 5, 10, 5, 10, 0}, {8, 5, 7, 5, 7, 2},
            {4, 6, 10, 6, 10, 2}, {4, 5, 7, 6, 12, 0}, {4, 8, 10, 5, 7, 0}, {8, 5, 13, 5, 7, 0}, {4, 8, 7, 5, 12, 2}, {8, 5, 5, 5, 5, 0}};

    private static final int[] NOBODY = {};
    private final CompoundTag found;
    private final List<CompoundTag> all = new ArrayList<>(), crews = new ArrayList<>();
    private final long[] worn;
    private int left, top, tall, long_;
    private double scroll;

    PageScreen(CompoundTag found) {
        super(Component.translatable("garden_makeshift.life.page"));
        this.found = found;
        found.getListOrEmpty("somebodies").forEach(t -> t.asCompound().ifPresent(all::add));
        found.getListOrEmpty("crews").forEach(t -> t.asCompound().ifPresent(crews::add));
        long[] w = found.getLongArray("worn").orElse(new long[3]);
        worn = w.length == 3 ? w : new long[3];
    }

    @Override
    protected void init() {
        tall = Math.min(height - 16, 236);
        left = (width - WIDE) / 2;
        top = (height - tall) / 2;
        // The two switches come before anything else on it.
        addRenderableWidget(Checkbox.builder(ink("quiet"), font).pos(left + MARGIN, top + 9).selected(LifeConfig.QUIET.get()).onValueChange((b, on) -> {
            LifeConfig.QUIET.set(on);
            LifeConfig.SPEC.save();
        }).build());
        addRenderableWidget(Checkbox.builder(ink("no_pop"), font).pos(left + WIDE / 2, top + 9).selected(LifeConfig.NO_POP.get()).onValueChange((b, on) -> {
            LifeConfig.NO_POP.set(on);
            LifeConfig.SPEC.save();
        }).build());
    }

    private static MutableComponent words(String key, Object... with) {
        return Component.translatable("garden_makeshift.life." + key, with);
    }

    /** Dark, on paper, so without the shadow a switch's words would have. */
    private static Component ink(String key) {
        return words(key).withStyle(s -> s.withColor(INK & 0xFFFFFF).withShadowColor(0));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double across, double down) {
        scroll = Mth.clamp(scroll - down * 20, 0, Math.max(0, long_ - (tall - HEAD - MARGIN)));
        return true;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
        super.extractBackground(g, mx, my, a);
        g.fill(left - 2, top - 2, left + WIDE + 2, top + tall + 2, EDGE);
        g.fill(left, top, left + WIDE, top + tall, PAPER);
        g.fill(left + MARGIN, top + HEAD - 3, left + WIDE - MARGIN, top + HEAD - 2, EMPTY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
        super.extractRenderState(g, mx, my, a);
        g.enableScissor(left, top + HEAD, left + WIDE, top + tall - 4);
        int x = left + MARGIN, from = top + HEAD + 2 - (int) scroll, y = from;
        for (String line : new String[] {"hurts", "stays", "leaves"}) y = say(g, words(line), x, y, INK, WIDE - 2 * MARGIN);
        Pictures.sit(g, left + (WIDE - Pictures.SIT_WIDE) / 2, y + 2, Util.getMillis());
        y += Pictures.SIT_HIGH + 2;
        y = title(g, words("somebodies", Math.min(EVERYBODY, met()), EVERYBODY), x, y + GAP);
        y = friends(g, x, y);
        for (CompoundTag s : all) y = somebody(g, s, x, y);
        // The rest, as so many gaps.
        for (int i = 0; i < EVERYBODY - met(); i++) g.outline(x + i * 23, y, 20, 14, EMPTY);
        if (met() < EVERYBODY) y += 18;
        y = title(g, words("worn"), x, y + GAP);
        String[] places = {"feet", "belly", "head"};
        for (int i = 0; i < 3; i++) {
            // Drawn as it stands: head at the top.
            int place = 2 - i;
            g.text(font, words(places[place]), x, y + 5, FAINT, false);
            for (int f = 0; f < samples.size(); f++) {
                int at = x + 44 + f % ACROSS * 20, down = y + f / ACROSS * 18;
                if ((worn[place] >> f & 1) != 0) g.item(new ItemStack(samples.get(f)), at, down);
                else g.outline(at + 1, down + 1, 14, 14, EMPTY);
            }
            y += 18 * Mth.positiveCeilDiv(samples.size(), ACROSS);
        }
        y = title(g, words("marks"), x, y + GAP);
        y = marks(g, x, y, "above", 1, ABYSS);
        y = marks(g, x, y, "abyss", ABYSS, Mark.values().length);
        y = title(g, words("crews", Integer.bitCount(found.getIntOr("crews_beaten", 0)), crews.size()), x, y + GAP);
        y = crews(g, x, y) + GAP;
        y = say(g, words("tallest", found.getIntOr("tallest", 0)), x, y, INK, WIDE - 2 * MARGIN);
        y = say(g, words("stars", found.getIntOr("stars", 0)), x, y, INK, WIDE - 2 * MARGIN);
        g.disableScissor();
        long_ = y - from + 4;
        int view = tall - HEAD - MARGIN;
        if (long_ > view) {
            int bar = view * view / long_, at = (int) (scroll * (view - bar) / Math.max(1, long_ - view));
            g.fill(left + WIDE - 5, top + HEAD + at, left + WIDE - 3, top + HEAD + at + bar, FAINT);
        }
    }

    /** How many of the twelve. One given by an operator isn't one of them. */
    private int met() {
        return (int) all.stream().filter(s -> s.getIntOr("from", -1) >= 0).mapToInt(s -> s.getIntOr("from", -1)).distinct().count();
    }

    private int say(GuiGraphicsExtractor g, Component c, int x, int y, int colour, int wide) {
        for (FormattedCharSequence line : font.split(c, wide)) {
            g.text(font, line, x, y, colour, false);
            y += ROW - 1;
        }
        return y + 1;
    }

    private int title(GuiGraphicsExtractor g, Component c, int x, int y) {
        g.text(font, c, x, y, FAINT, false);
        g.fill(x, y + ROW - 1, left + WIDE - MARGIN, y + ROW, EMPTY);
        return y + ROW + 4;
    }

    private int somebody(GuiGraphicsExtractor g, CompoundTag s, int x, int y) {
        int start = y, at = x + 64, wide = WIDE - 2 * MARGIN - 64;
        dots(g, x, y, s.getIntOr("dots", 0));
        if (s.getBooleanOr("star", false)) Pictures.star(g, x + 29, y + 3);
        if (s.getBooleanOr("star_last", false)) Pictures.star(g, x + 2, y + 3);
        // One that sits has its feet out.
        if (s.getBooleanOr("sits", false)) for (int k = 0; k < 2; k++) g.fill(x + 8 + 12 * k, y + 17, x + 14 + 12 * k, y + 20, SOOT);
        s.getCompound("where").ifPresent(w -> where(g, w, x + 38, start));
        String name = s.getStringOr("name", "");
        if (!name.isEmpty()) y = say(g, Component.literal(name), at, y, INK, wide);
        y = say(g, words("habit." + Math.floorMod(s.getIntOr("habit", 0), Makeshift.HABITS)), at, y, INK, wide);
        long learned = s.getLongOr("learned", 0);
        if (learned != 0) {
            MutableComponent list = Component.empty();
            boolean first = true;
            for (int i = 0; i < Long.SIZE; i++) if ((learned >> i & 1) != 0) {
                if (!first) list.append(", ");
                list.append(Component.translatableWithFallback("garden_makeshift.life.move." + i, "?"));
                first = false;
            }
            y = say(g, words("learned", list), at, y, FAINT, wide);
        }
        if (s.getIntOr("won", 0) + s.getIntOr("lost", 0) + s.getIntOr("rally", 0) > 0) y = say(g, words("heads", s.getIntOr("won", 0), s.getIntOr("lost", 0), s.getIntOr("rally", 0)), at, y, FAINT, wide);
        if (s.contains("friend")) {
            String friend = s.getStringOr("friend_name", "");
            g.text(font, words("friend", friend), at, y + 5, FAINT, false);
            dots(g, at + font.width(words("friend", friend)) + 6, y, s.getIntOr("friend", 0));
            y += 19;
        }
        return Math.max(y, start + 19) + 4;
    }

    /** In their pack, off that way, or somewhere else altogether. */
    private static void where(GuiGraphicsExtractor g, CompoundTag place, int x, int y) {
        Vec3 at = Pictures.at(place);
        if (at == null) g.item(new ItemStack(Life.ITEM.get()), x, y);
        else if (Pictures.near(place)) Pictures.points(g, x + 8, y + 8, at, SOOT);
        else Pictures.place(g, x, y, place.getStringOr("in", ""), place.getIntOr("floor", -1));
    }

    /** All of them in a ring, with a line between every two who hold on to each other. Nothing until there are two who do. */
    private int friends(GuiGraphicsExtractor g, int x, int y) {
        if (all.stream().allMatch(s -> s.getIntArray("grips").orElse(NOBODY).length == 0)) return y;
        float[][] ring = Ways.ring(all.size(), RING_WIDE, RING_HIGH);
        float midX = left + WIDE / 2f, midY = y + RING_HIGH / 2f + 8, big = Math.min(RING_BIG, RING_BIG * (RING_WIDE + RING_HIGH) * 1.6f / (all.size() * RING_ROOM));
        for (int i = 0; i < all.size(); i++) for (int o : all.get(i).getIntArray("grips").orElse(NOBODY))
            if (o >= 0 && o < i) Pictures.line(g, midX + ring[i][0], midY + ring[i][1], midX + ring[o][0], midY + ring[o][1], INK);
        for (int i = 0; i < all.size(); i++) {
            g.pose().pushMatrix();
            g.pose().translate(midX + ring[i][0], midY + ring[i][1]);
            g.pose().scale(big);
            dots(g, -17, -8, all.get(i).getIntOr("dots", 0));
            g.pose().popMatrix();
        }
        return y + RING_HIGH + 20;
    }

    /** Every crew as its totem, bigger the nearer it is, with a star if it is beaten, and beside it the way there, or a picture of where it belongs. */
    private int crews(GuiGraphicsExtractor g, int x, int y) {
        if (crews.isEmpty()) return y;
        int ground = y + Pictures.HIGHEST + 2, room = (WIDE - 2 * MARGIN) / crews.size();
        for (int k = 0; k < crews.size(); k++) {
            CompoundTag c = crews.get(k), place = c.getCompoundOrEmpty("where");
            int at = x + k * room;
            Vec3 to = Pictures.at(place);
            boolean near = to != null && Pictures.near(place);
            var player = minecraft.player;
            float grows = Ways.grows(near && player != null ? player.position().distanceTo(to) : Double.MAX_VALUE);
            Pictures.totem(g, c.read("wears", PageMessage.BLOCKS).orElse(List.of()), at + 8, ground, grows);
            g.fill(at, ground, at + 17, ground + 1, EMPTY);
            // The way to one that is beaten is only for whoever wants to see them again.
            if (near) Pictures.points(g, at + 27, ground - 8, to, c.getBooleanOr("beaten", false) ? FAINT : SOOT);
            else Pictures.place(g, at + 19, ground - 16, to != null ? place.getStringOr("in", "") : "minecraft:overworld", to != null ? place.getIntOr("floor", -1) : c.getIntOr("home", -1));
            if (c.getBooleanOr("beaten", false)) {
                g.pose().pushMatrix();
                g.pose().translate(at + 27, ground - 27);
                g.pose().scale(3);
                Pictures.star(g, -1, -1);
                g.pose().popMatrix();
            }
        }
        return ground + 4;
    }

    /** A pair of dots on a chip of their own, four times the size of life. */
    private static void dots(GuiGraphicsExtractor g, int x, int y, int shape) {
        g.fill(x, y, x + 34, y + 17, 0xFFB9A98C);
        int[] s = DOTS[Math.floorMod(shape, DOTS.length)];
        int at = x + (34 - s[0] - s[1] - s[3]) / 2, mid = y + 9;
        for (int k = 0; k < 2; k++) {
            int w = s[1 + 2 * k], h = s[2 + 2 * k], up = k == 0 ? s[5] : 0;
            g.fill(at - 2, mid - up - h / 2 - 2, at + w + 2, mid - up - h / 2 + h + 2, CREAM);
            g.fill(at, mid - up - h / 2, at + w, mid - up - h / 2 + h, SOOT);
            at += w + s[0];
        }
    }

    private int marks(GuiGraphicsExtractor g, int x, int y, String where, int from, int to) {
        g.text(font, words(where), x, y + 5, FAINT, false);
        long had = found.getLongOr("marks", 0) | Integer.toUnsignedLong(found.getIntOr("stamps", 0));
        for (int i = from; i < to; i++) {
            int at = x + 64 + (i - from) * 21;
            // First draft by Opus: needs Astra review
            if ((had >> i & 1) != 0) g.blit(DarkTorchMod.id("textures/entity/garden_makeshift_mark_" + Mark.of(i).id() + ".png"), at, y, at + 16, y + 16, 0, 1, 0, 1);
            else g.outline(at + 1, y + 1, 14, 14, EMPTY);
        }
        return y + 19;
    }
}
