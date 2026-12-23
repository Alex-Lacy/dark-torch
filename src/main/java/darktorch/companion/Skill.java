package darktorch.companion;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** What the Eleventh can learn by watching its owner do it. */
public enum Skill {
    CHOP(Items.OAK_LOG), DIG(Items.COAL), HARVEST(Items.WHEAT), LIGHT(Items.TORCH), FETCH(Items.STICK), FIGHT(Items.IRON_SWORD), GATHER(Items.COBBLESTONE), FISH(Items.COD);

    /** The picture that stands for it in a thought bubble. */
    public final Item icon;

    Skill(Item icon) {
        this.icon = icon;
    }

    /** Lang key of what this is called, as in "is learning ...". */
    String key() {
        return "companion.darktorch.skill." + name().toLowerCase(java.util.Locale.ROOT);
    }

    /** How many times it has to see a thing done before it understands. */
    public static final int WATCHES = 3;
    /** Jobs done before it is able, and before it has a style of its own. */
    public static final int ABLE = 5, OWN_STYLE = 20;

    /** 0 clumsy, 1 able, 2 its own style. */
    public static int stage(int jobs) {
        return jobs >= OWN_STYLE ? 2 : jobs >= ABLE ? 1 : 0;
    }
}
