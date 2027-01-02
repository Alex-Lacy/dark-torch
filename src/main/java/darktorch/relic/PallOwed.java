package darktorch.relic;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Palls that were on a creature the world doesn't keep (a Sleepwalker) when its chunk was put away, while whoever threw them was away. By then
 * the chunk is already written, so a cloth dropped there would never be saved: it's kept here instead, and given back when they come.
 */
public final class PallOwed extends SavedData {
    private static final Codec<PallOwed> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, ItemStack.CODEC.listOf()).xmap(PallOwed::new, o -> Map.copyOf(o.owed));
    private static final SavedDataType<PallOwed> TYPE = new SavedDataType<>(DarkTorchMod.id("pall_owed"), () -> new PallOwed(Map.of()), CODEC);

    private final Map<UUID, List<ItemStack>> owed = new HashMap<>();

    private PallOwed(Map<UUID, List<ItemStack>> owed) {
        owed.forEach((k, v) -> this.owed.put(k, new ArrayList<>(v)));
    }

    public static PallOwed of(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public synchronized void owe(UUID thrower, ItemStack pall) {
        owed.computeIfAbsent(thrower, k -> new ArrayList<>()).add(pall.copy());
        setDirty();
    }

    /** How many are kept for someone. */
    public synchronized int owedTo(UUID thrower) {
        return owed.getOrDefault(thrower, List.of()).size();
    }

    /** Gives back what's kept for them: into the pack, or at their feet. */
    public synchronized void giveBack(ServerPlayer p) {
        List<ItemStack> back = owed.remove(p.getUUID());
        if (back == null) return;
        setDirty();
        for (ItemStack s : back) if (!p.getInventory().add(s)) Pall.drop(p.level(), p.blockPosition(), s);
    }
}
