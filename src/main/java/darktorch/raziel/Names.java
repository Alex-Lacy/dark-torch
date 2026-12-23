package darktorch.raziel;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

/** What everything in the game is called, every mod's things included. */
final class Names {
    private Names() {}

    static Set<String> all(RegistryAccess registries) {
        Set<String> all = new HashSet<>();
        BuiltInRegistries.ITEM.forEach(i -> all.add(i.getDefaultInstance().getHoverName().getString()));
        BuiltInRegistries.BLOCK.forEach(b -> all.add(b.getName().getString()));
        BuiltInRegistries.ENTITY_TYPE.forEach(e -> {
            String name = e.getDescription().getString();
            all.add(name);
            // "Abaddon, the Fallen Ophanim" is mostly just Abaddon.
            all.add(name.split(",")[0]);
        });
        BuiltInRegistries.MOB_EFFECT.forEach(e -> all.add(e.getDisplayName().getString()));
        registries.lookupOrThrow(Registries.ENCHANTMENT).forEach(e -> all.add(e.description().getString()));
        registries.lookupOrThrow(Registries.BIOME).keySet().forEach(id -> all.add(Component.translatable(Util.makeDescriptionId("biome", id)).getString()));
        return all;
    }
}
