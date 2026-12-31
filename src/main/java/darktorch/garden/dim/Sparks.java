package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/**
 * What your Dim keeps of the Abyss (the Dark Room spec, section 10): each floor's light-thing, fed to it, leaves a spark
 * of that floor circling its tuft for good. To any Dim it is also a food with a colour of its own.
 */
final class Sparks {
    private Sparks() {}

    /** Each floor's thing and the belly it gives, Keter 0 to Malkuth 10. */
    private record Floor(String item, int belly) {}

    private static final List<Floor> FLOORS = List.of(new Floor("ash", 0xF4F4FA), new Floor("star_speck", 0xC8D0FF), new Floor("pale_fish", 0x7898B8),
            new Floor("obol", 0x908C98), new Floor("raindrop_lamp", 0x4898F8), new Floor("emberwood_log", 0xF04028), new Floor("heart_gold", 0xFFC838),
            new Floor("bough_fruit", 0x48D870), new Floor("hall_lamp", 0xF8ECD0), new Floor("moondew", 0xD0C8F0), new Floor("lamp_fungus", 0xF8A050));

    static final int COUNT = FLOORS.size();

    /** The floor an item is the light-thing of, or -1. */
    static int floor(ItemStack s) {
        var id = BuiltInRegistries.ITEM.getKey(s.getItem());
        if (!id.getNamespace().equals(DarkTorchMod.MODID)) return -1;
        for (int i = 0; i < COUNT; i++) if (FLOORS.get(i).item.equals(id.getPath())) return i;
        return -1;
    }

    /** The colour a floor's thing turns a belly, or -1 for anything else. */
    static int food(ItemStack s) {
        int floor = floor(s);
        return floor < 0 ? -1 : FLOORS.get(floor).belly;
    }

    /** A thing has been fed to a Dim: your own keeps a spark of its floor. */
    static void fed(Resident r, ItemStack s) {
        int floor = floor(s);
        if (floor >= 0 && r.kind == Kind.STUB) keep(r, r.sparks | 1 << floor);
    }

    static void keep(Resident r, int sparks) {
        r.sparks = sparks;
        if (r.body() != null) r.body.sparks(sparks);
    }
}
