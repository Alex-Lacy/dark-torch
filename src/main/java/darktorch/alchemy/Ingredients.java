package darktorch.alchemy;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * What each thing is in the pot, and how many make a measure: data/(any namespace)/alchemy/ingredients.json, so that Balance
 * and other mods can change it without code. Clients are told, so that they know which clicks are for the pot.
 */
public final class Ingredients {
    private Ingredients() {}

    /** One line of the table: an item, or a tag with # in front; its virtue, or null for ash; and its count. */
    public record Line(String item, @Nullable Virtue virtue, int count) {
        static final StreamCodec<FriendlyByteBuf, Line> STREAM = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Line::item, ByteBufCodecs.STRING_UTF8, l -> l.virtue == null ? ASH : l.virtue.getSerializedName(), ByteBufCodecs.VAR_INT, Line::count,
                (item, virtue, count) -> new Line(item, Virtue.named(virtue), count));

        boolean is(ItemStack stack) {
            return item.startsWith("#") ? stack.is(TagKey.create(Registries.ITEM, Identifier.parse(item.substring(1)))) : BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(item);
        }

        public boolean ash() {
            return virtue == null;
        }
    }

    private static final String ASH = "ash";
    private static volatile List<Line> lines = List.of();

    public static List<Line> all() {
        return lines;
    }

    static void received(List<Line> sent) {
        lines = List.copyOf(sent);
    }

    /** What this is in the pot, or null if it has no virtue. An item named outright comes before a tag it's in. */
    public static @Nullable Line of(ItemStack stack) {
        if (stack.isEmpty()) return null;
        Line tagged = null;
        for (Line l : lines) {
            if (!l.is(stack)) continue;
            if (!l.item.startsWith("#")) return l;
            if (tagged == null) tagged = l;
        }
        return tagged;
    }

    static final class Listener extends SimplePreparableReloadListener<List<Line>> {
        @Override
        protected List<Line> prepare(ResourceManager manager, ProfilerFiller profiler) {
            List<Line> out = new ArrayList<>();
            for (String space : manager.getNamespaces())
                for (Resource r : manager.getResource(Identifier.fromNamespaceAndPath(space, "alchemy/ingredients.json")).stream().toList())
                    try (var in = r.openAsReader()) {
                        for (JsonElement e : JsonParser.parseReader(in).getAsJsonObject().getAsJsonArray("ingredients")) line(out, e.getAsJsonObject());
                    } catch (java.io.IOException | RuntimeException e) {
                        DarkTorchMod.LOGGER.error("Can't read {}:alchemy/ingredients.json", space, e);
                    }
            return out;
        }

        private static void line(List<Line> out, JsonObject o) {
            String item = o.get("item").getAsString(), virtue = o.get("virtue").getAsString();
            Virtue v = Virtue.named(virtue);
            if (v == null && !virtue.equals(ASH)) DarkTorchMod.LOGGER.warn("Alchemy: {} has a virtue nobody knows, {}", item, virtue);
            else if (!item.startsWith("#") && !BuiltInRegistries.ITEM.containsKey(Identifier.parse(item))) DarkTorchMod.LOGGER.warn("Alchemy: there is no item {}", item);
            else out.add(new Line(item, v, Math.max(1, o.get("count").getAsInt())));
        }

        @Override
        protected void apply(List<Line> read, ResourceManager manager, ProfilerFiller profiler) {
            lines = List.copyOf(read);
        }
    }
}
