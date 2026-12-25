package darktorch.king;

import darktorch.DarkTorchMod;
import darktorch.relic.Grade;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * What an offering is worth (abyss-chesed-spec.md 10.3), by item tags, not item by item: darktorch:tithe/(kind). Insults
 * count against you; common blocks count nothing; then food, metals, manna, gems and rare goods in rising steps. Relics
 * by grade.
 *
 * <p>PROVISIONAL numbers, for Balance: every value and threshold here.
 */
public final class Worth {
    private Worth() {}

    /** Each one of a kind is worth this much. The first kind a thing is tagged with, in this order, counts. */
    public enum Kind {
        RARE(40), GEM(12), MANNA(8), METAL(4), FOOD(1), INSULT(-5);

        public final int each;
        public final TagKey<Item> tag;

        Kind(int each) {
            this.each = each;
            this.tag = TagKey.create(Registries.ITEM, DarkTorchMod.id("tithe/" + name().toLowerCase(java.util.Locale.ROOT)));
        }
    }

    /** A relic by its grade, each. */
    public static int relic(Grade g) {
        return switch (g) {
            case HUSK -> 5;
            case ASSIAH -> 40;
            case YETZIRAH -> 300;
            case BRIAH -> 1_500;
            case ATZILUTH -> 6_000;
        };
    }

    /** The word for a total, from the bottom up. */
    public enum Word {
        INSULT, PALTRY, FAIR, GENEROUS, ROYAL;

        public Component title() {
            return Component.translatable("tithe.darktorch." + name().toLowerCase(java.util.Locale.ROOT));
        }
    }

    /** About a Fair offering; Generous; Royal. */
    public static final int FAIR = 50, GENEROUS = 200, GENEROUS_MORE = 600, ROYAL = 1_500;

    /** A packed block is worth nine of what it packs (Balance, 25 December), so packing never loses or gains. */
    private static final java.util.Map<Item, Item> PACKED = new java.util.IdentityHashMap<>();

    private static java.util.Map<Item, Item> packed() {
        if (PACKED.isEmpty()) {
            Item[][] pairs = {
                    {net.minecraft.world.item.Items.DIAMOND_BLOCK, net.minecraft.world.item.Items.DIAMOND},
                    {net.minecraft.world.item.Items.EMERALD_BLOCK, net.minecraft.world.item.Items.EMERALD},
                    {net.minecraft.world.item.Items.GOLD_BLOCK, net.minecraft.world.item.Items.GOLD_INGOT},
                    {net.minecraft.world.item.Items.IRON_BLOCK, net.minecraft.world.item.Items.IRON_INGOT},
                    {net.minecraft.world.item.Items.COPPER_BLOCK.weathering().unaffected(), net.minecraft.world.item.Items.COPPER_INGOT},
                    {net.minecraft.world.item.Items.LAPIS_BLOCK, net.minecraft.world.item.Items.LAPIS_LAZULI},
                    {net.minecraft.world.item.Items.RAW_IRON_BLOCK, net.minecraft.world.item.Items.RAW_IRON},
                    {net.minecraft.world.item.Items.RAW_GOLD_BLOCK, net.minecraft.world.item.Items.RAW_GOLD},
                    {net.minecraft.world.item.Items.RAW_COPPER_BLOCK, net.minecraft.world.item.Items.RAW_COPPER},
                    {net.minecraft.world.item.Items.NETHERITE_BLOCK, net.minecraft.world.item.Items.NETHERITE_INGOT}};
            for (Item[] pair : pairs) PACKED.put(pair[0], pair[1]);
        }
        return PACKED;
    }

    public static int of(ItemStack s) {
        if (s.isEmpty() || s.has(darktorch.relic.Relics.CRUSE_MADE.get())) return 0;
        Item inner = packed().get(s.getItem());
        if (inner != null) return 9 * of(new ItemStack(inner)) * s.getCount();
        Grade g = Grade.of(s);
        if (g != null) return relic(g) * s.getCount();
        for (Kind k : Kind.values()) if (s.is(k.tag)) return k.each * s.getCount();
        return 0;
    }

    public static int of(Container c) {
        int total = 0;
        for (int i = 0; i < c.getContainerSize(); i++) total += of(c.getItem(i));
        return total;
    }

    public static Word word(int total) {
        if (total < 0) return Word.INSULT;
        if (total < FAIR) return Word.PALTRY;
        if (total < GENEROUS) return Word.FAIR;
        if (total < ROYAL) return Word.GENEROUS;
        return Word.ROYAL;
    }

    /** The King's Favour an offering earns: none, or a strength from 1 to 3 (section 10.3, [C8]). */
    public static int favour(int total) {
        if (total < GENEROUS) return 0;
        if (total < GENEROUS_MORE) return 1;
        if (total < ROYAL) return 2;
        return 3;
    }
}
