package darktorch.relic;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** How great a relic is, by the four worlds of Kabbalah from the most material up, with the empty shells below them. */
public enum Grade {
    HUSK(0x9A948A), ASSIAH(0x8FBF7F), YETZIRAH(0x6FA8E8), BRIAH(0xB98AF0), ATZILUTH(0xF2C14E);

    /** The colour of its name and of its slot's border. */
    public final int colour;

    Grade(int colour) {
        this.colour = colour;
    }

    public MutableComponent title() {
        return Component.translatable("relic.darktorch.grade." + name().toLowerCase(java.util.Locale.ROOT)).withColor(colour);
    }

    /** A thing's grade if it is a relic, or null. */
    public static Grade of(net.minecraft.world.item.ItemStack s) {
        if (s.getItem() instanceof RelicItem r) return r.grade;
        if (s.getItem() instanceof PlacedRelicItem r) return r.grade;
        if (s.getItem() instanceof NehushtanItem) return ASSIAH;
        if (s.getItem() instanceof BreastplateItem) return BRIAH;
        return null;
    }
}
