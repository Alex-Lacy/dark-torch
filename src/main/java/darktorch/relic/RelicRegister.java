package darktorch.relic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Which of the one-of-a-kind relics are already somewhere in this world, and which have been told of. */
public final class RelicRegister extends SavedData {
    private static final Codec<RelicRegister> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.listOf().fieldOf("held").forGetter(r -> List.copyOf(r.held)),
            Codec.STRING.listOf().fieldOf("told").forGetter(r -> List.copyOf(r.told))).apply(i, RelicRegister::new));
    private static final SavedDataType<RelicRegister> TYPE = new SavedDataType<>(DarkTorchMod.id("relics"), () -> new RelicRegister(List.of(), List.of()), CODEC);

    private final Set<String> held, told;

    private RelicRegister(List<String> held, List<String> told) {
        this.held = new HashSet<>(held);
        this.told = new HashSet<>(told);
    }

    public static RelicRegister of(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    private static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    /** Takes a relic out of the pool. False if it's already out in the world somewhere. */
    public synchronized boolean claim(Item item) {
        if (!held.add(id(item))) return false;
        setDirty();
        return true;
    }

    /** Whether it's already out in the world somewhere. */
    public synchronized boolean isOut(Item item) {
        return held.contains(id(item));
    }

    /** Destroyed or gone: it goes back to where it's first found, and is told of again when it turns up. */
    public synchronized void lost(Item item) {
        if (held.remove(id(item)) | told.remove(id(item))) setDirty();
        // Anyone inside the Lamp's room comes out at their own spawn.
        if (item == Relics.LAMP.get()) LampRoom.lost(net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer());
    }

    /** Call when an item entity is about to vanish without being destroyed the ordinary way. */
    public static void vanished(net.minecraft.world.entity.item.ItemEntity entity) {
        if (entity.level() instanceof ServerLevel level && entity.getItem().getItem() instanceof RelicItem r && r.unique) of(level).lost(r);
    }

    /** True the first time a found relic is seen in someone's hands. */
    public synchronized boolean tell(Item item) {
        held.add(id(item));
        if (!told.add(id(item))) return false;
        setDirty();
        return true;
    }
}
