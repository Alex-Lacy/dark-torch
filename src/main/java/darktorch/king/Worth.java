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

    public static int of(ItemStack s) {
        if (s.isEmpty()) return 0;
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
