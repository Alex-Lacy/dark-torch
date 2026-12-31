package darktorch.relic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Which of the one-of-a-kind relics are already somewhere in this world, and which have been told of. */
public final class RelicRegister extends SavedData {
    private static final Codec<RelicRegister> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.listOf().fieldOf("held").forGetter(r -> List.copyOf(r.held)),
            Codec.STRING.listOf().fieldOf("told").forGetter(r -> List.copyOf(r.told)),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("recalled", Map.of()).forGetter(r -> Map.copyOf(r.recalled)),
            Codec.STRING.listOf().optionalFieldOf("fresh", List.of()).forGetter(r -> List.copyOf(r.fresh)),
            Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("eaters", Map.of()).forGetter(r -> Map.copyOf(r.eaters))).apply(i, RelicRegister::new));
    private static final SavedDataType<RelicRegister> TYPE = new SavedDataType<>(DarkTorchMod.id("relics"), () -> new RelicRegister(List.of(), List.of(), Map.of(), List.of(), Map.of()), CODEC);

    private final Set<String> held, told;
    /** How often each has been recalled ({@link Recall}). */
    private final Map<String, Integer> recalled;
    /** Those claimed since, whose copy nobody has seen yet: the first one seen is it. */
    private final Set<String> fresh;
    /** Who ate each of the fruits. */
    private final Map<String, String> eaters;

    private RelicRegister(List<String> held, List<String> told, Map<String, Integer> recalled, List<String> fresh, Map<String, String> eaters) {
        this.recalled = new HashMap<>(recalled);
        this.fresh = new HashSet<>(fresh);
        this.eaters = new HashMap<>(eaters);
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
        if (recalled.containsKey(id(item))) fresh.add(id(item));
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

    // ---- Recalling (see Recall) ----

    synchronized void recalled(Item item) {
        lost(item);
        recalled.merge(id(item), 1, Integer::sum);
        fresh.remove(id(item));
        eaters.remove(id(item));
        setDirty();
    }

    boolean anyRecalled() {
        return !recalled.isEmpty();
    }

    /** How often a relic has been recalled. */
    synchronized int issue(Item item) {
        return recalled.getOrDefault(id(item), 0);
    }

    /** The relic there is, made into an item again after having been a block or a creature for a while. */
    public ItemStack again(Item item) {
        return mark(new ItemStack(item));
    }

    /** Marks a copy as the one there is now. */
    ItemStack mark(ItemStack s) {
        int issue = issue(s.getItem());
        if (issue > 0) {
            s.set(Relics.ISSUE.get(), issue);
            if (fresh.remove(id(s.getItem()))) setDirty();
        }
        return s;
    }

    /** Whether a copy is from before the relic was last recalled. */
    boolean old(ItemStack s) {
        if (s.isEmpty() || !(s.getItem() instanceof RelicItem r) || !r.unique) return false;
        int issue = issue(r);
        return issue > 0 && s.getOrDefault(Relics.ISSUE.get(), 0) != issue;
    }

    /** The same, but the first unmarked copy seen since it was claimed again is the new one, and is marked. */
    synchronized boolean stale(ItemStack s) {
        if (!old(s)) return false;
        if (s.has(Relics.ISSUE.get()) || !fresh.contains(id(s.getItem()))) return true;
        mark(s);
        return false;
    }

    /** Someone has eaten a fruit there's one of. */
    public synchronized void eaten(Item item, Player by) {
        eaters.put(id(item), by.getStringUUID());
        setDirty();
    }

    /** Whether what someone ate has been taken back from them since. */
    public synchronized boolean uneaten(Item item, Player by) {
        return recalled.containsKey(id(item)) && !by.getStringUUID().equals(eaters.get(id(item)));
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
