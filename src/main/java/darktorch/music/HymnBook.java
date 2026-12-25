package darktorch.music;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Hymns of the Fall: a book with a short note on every track of the Abyss's music, by floor (sound/music-book-and-discs-spec.md).
 * The notes are data, {@code data/darktorch/music_book/liner_notes.json}, in the order they're read: a new track needs only a new entry.
 * The book opens as a written book; its first page lists the floors, and each floor's name turns to its first page.
 */
public final class HymnBook {
    private HymnBook() {}

    public static final String NOTES = "/data/darktorch/music_book/liner_notes.json";

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);
    public static final DeferredItem<Book> HYMNS_OF_THE_FALL = ITEMS.registerItem("hymns_of_the_fall", Book::new,
            () -> new Item.Properties().stacksTo(1).component(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.WRITTEN_BOOK_CONTENT, true)));

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        AbyssBlocks.addToTab(HYMNS_OF_THE_FALL);
    }

    /** One track's note. */
    public record Entry(String section, String event, String title, String note) {
        /** The floor it's under: the section's name up to its first comma or colon. */
        public String floor() {
            int cut = section.length();
            for (char c : new char[] {',', ':'}) if (section.indexOf(c) >= 0) cut = Math.min(cut, section.indexOf(c));
            return section.substring(0, cut).trim();
        }
    }

    private static List<Entry> entries;

    /** Every note, in reading order. */
    public static synchronized List<Entry> entries() {
        if (entries != null) return entries;
        List<Entry> out = new ArrayList<>();
        try (InputStream in = HymnBook.class.getResourceAsStream(NOTES)) {
            if (in == null) throw new IllegalStateException("missing " + NOTES);
            JsonArray sections = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
            for (JsonElement s : sections) {
                JsonObject section = s.getAsJsonObject();
                for (JsonElement e : section.getAsJsonArray("entries")) {
                    JsonObject o = e.getAsJsonObject();
                    out.add(new Entry(section.get("section").getAsString(), o.get("event").getAsString(), o.get("title").getAsString(), o.get("note").getAsString()));
                }
            }
        } catch (java.io.IOException | RuntimeException ex) {
            DarkTorchMod.LOGGER.error("The music book's notes didn't load", ex);
        }
        return entries = List.copyOf(out);
    }

    /** The page for one note: where it's heard, then its title and note. */
    public static Component page(Entry e) {
        return Component.empty()
                .append(Component.literal(e.section()).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)).append("\n")
                .append(Component.literal(e.title()).withStyle(ChatFormatting.BOLD)).append("\n\n")
                .append(Component.literal(e.note()));
    }

    /** The whole book: the floors, then a page for each note. */
    public static List<Component> pages() {
        List<Entry> all = entries();
        Map<String, Integer> firstPage = new LinkedHashMap<>();
        for (int i = 0; i < all.size(); i++) firstPage.putIfAbsent(all.get(i).floor(), i + 2);
        MutableComponent contents = Component.literal("Hymns of the Fall").withStyle(ChatFormatting.BOLD).append(Component.literal("\n\n").withStyle(s -> s.withBold(false)));
        for (var floor : firstPage.entrySet())
            contents.append(Component.literal(floor.getKey()).withStyle(s -> s.withBold(false).withUnderlined(true).withClickEvent(new ClickEvent.ChangePage(floor.getValue()))))
                    .append(Component.literal(", page " + floor.getValue() + "\n").withStyle(s -> s.withBold(false)));
        List<Component> pages = new ArrayList<>();
        pages.add(contents);
        for (Entry e : all) pages.add(page(e));
        return pages;
    }

    public static ItemStack book(ItemStack stack) {
        stack.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough("Hymns of the Fall"), "", 0,
                pages().stream().map(Filterable::passThrough).toList(), true));
        return stack;
    }

    // ---- whether a page fits ----

    /** A book page's text: 114 pixels wide and 14 lines of 9. The GUI scale enlarges the page and its text alike. */
    public static final int WIDTH = 114, LINES = 14;

    /** About how wide a character is in Minecraft's own font, with its gap; bold adds one. */
    static int width(char c, boolean bold) {
        int w = switch (c) {
            case 'i', '!', '.', ',', ':', ';', '|', '\'' -> 2;
            case 'l', '`' -> 3;
            case 'I', 't', '[', ']', ' ' -> 4;
            case '(', ')', '"', '*', '<', '>', 'f', 'k', '{', '}' -> 5;
            case '@', '~' -> 7;
            default -> c > 126 ? 9 : 6;
        };
        return w + (bold && c != ' ' ? 1 : 0);
    }

    /** How many lines a piece of text takes when wrapped at word breaks. */
    static int lines(String text, boolean bold) {
        int lines = 0;
        for (String para : text.split("\n", -1)) {
            lines++;
            int x = 0;
            for (String word : para.split(" ")) {
                int w = 0;
                for (char c : word.toCharArray()) w += width(c, bold);
                int space = x == 0 ? 0 : width(' ', bold);
                if (x > 0 && x + space + w > WIDTH) { lines++; x = 0; space = 0; }
                while (w > WIDTH) { lines++; w -= WIDTH; }
                x += space + w;
            }
        }
        return lines;
    }

    /** About how many lines a note's page takes. */
    public static int lines(Entry e) {
        return lines(e.section(), false) + lines(e.title(), true) + 1 + lines(e.note(), false);
    }

    public static final class Book extends Item {
        Book(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (player instanceof ServerPlayer p) {
                book(p.getItemInHand(hand));
                p.openItemGui(p.getItemInHand(hand), hand);
            }
            return InteractionResult.SUCCESS;
        }
    }
}
