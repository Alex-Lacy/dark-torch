package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * What your Dim keeps of the Abyss (the Dark Room spec, section 10): each floor's light-thing, fed to it, leaves a spark
 * of that floor circling its tuft for good. To any Dim it is also a food with a colour and a pattern of its own, and
 * lying in a cell it draws that floor's deep kind.
 */
final class Sparks {
    private Sparks() {}

    /** Each floor's thing and the belly it gives, Keter 0 to Malkuth 10. */
    private record Floor(String item, int belly, @Nullable Kind draws) {}

    private static final List<Floor> FLOORS = List.of(new Floor("ash", 0xF4F4FA, null), new Floor("star_speck", 0xC8D0FF, Kind.STAR_COUNTER), new Floor("pale_fish", 0x7898B8, Kind.SITTER),
            new Floor("obol", 0x908C98, null), new Floor("raindrop_lamp", 0x4898F8, Kind.DRIP), new Floor("emberwood_log", 0xF04028, Kind.CINDER), new Floor("heart_gold", 0xFFC838, Kind.LITTLE_SUN),
            new Floor("bough_fruit", 0x48D870, Kind.SPROUT), new Floor("hall_lamp", 0xF8ECD0, Kind.ECHO), new Floor("moondew", 0xD0C8F0, Kind.MOON_CALF), new Floor("lamp_fungus", 0xF8A050, Kind.LAST_ONE));

    static final int COUNT = FLOORS.size();

    /** The floor an item is the light-thing of, or -1. */
    static int floor(ItemStack s) {
        var id = BuiltInRegistries.ITEM.getKey(s.getItem());
        if (!id.getNamespace().equals(DarkTorchMod.MODID)) return -1;
        for (int i = 0; i < COUNT; i++) if (FLOORS.get(i).item.equals(id.getPath())) return i;
        return -1;
    }

    /** One of a floor's thing. */
    static ItemStack thing(int floor) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(DarkTorchMod.id(FLOORS.get(floor).item)));
    }

    /** The deep kind a floor's thing draws when it lies in a cell, or null for Keter's and Da'at's. */
    static @Nullable Kind draws(int floor) {
        return FLOORS.get(floor).draws;
    }

    /** The colour a floor's thing turns a belly, or -1 for anything else. */
    static int food(ItemStack s) {
        int floor = floor(s);
        return floor < 0 ? -1 : FLOORS.get(floor).belly;
    }

    /** A thing has been fed to a Dim: its belly takes the floor's pattern, and your own keeps a spark. */
    static void fed(Resident r, ItemStack s) {
        int floor = floor(s);
        if (floor >= 0) r.pattern(floor + 1);
        if (floor >= 0 && r.kind == Kind.STUB) keep(r, r.sparks | 1 << floor);
    }

    static void keep(Resident r, int sparks) {
        r.sparks = sparks;
        if (r.body() != null) r.body.sparks(sparks);
    }
}
