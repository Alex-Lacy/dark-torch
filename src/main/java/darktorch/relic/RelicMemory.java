package darktorch.relic;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import darktorch.DarkTorchMod;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;

/**
 * What relics owe that must outlast the server, even one that is killed: Unspent Charges that have gone off and are due back,
 * and owners whose Grim went home while they were away. Saved with the world, so it stays with that world and no other.
 */
public final class RelicMemory extends SavedData {
    /** A charge that went off, due back to its owner, or where it went off, at a game time. */
    public record Charge(Optional<UUID> owner, ResourceKey<Level> where, Vec3 at, long due) {
        public static final Codec<Charge> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.CODEC.optionalFieldOf("owner").forGetter(Charge::owner),
                ResourceKey.codec(Registries.DIMENSION).fieldOf("where").forGetter(Charge::where), Vec3.CODEC.fieldOf("at").forGetter(Charge::at),
                Codec.LONG.fieldOf("due").forGetter(Charge::due)).apply(i, Charge::new));
    }

    private static final Codec<RelicMemory> CODEC = RecordCodecBuilder.create(i -> i.group(
            Charge.CODEC.listOf().optionalFieldOf("charges", List.of()).forGetter(m -> List.copyOf(m.charges)),
            UUIDUtil.CODEC.listOf().optionalFieldOf("freed", List.of()).forGetter(m -> List.copyOf(m.freed))).apply(i, RelicMemory::new));
    private static final SavedDataType<RelicMemory> TYPE = new SavedDataType<>(DarkTorchMod.id("relic_memory"), () -> new RelicMemory(List.of(), List.of()), CODEC);

    final List<Charge> charges;
    final Set<UUID> freed;

    private RelicMemory(List<Charge> charges, List<UUID> freed) {
        this.charges = new ArrayList<>(charges);
        this.freed = new HashSet<>(freed);
    }

    public static RelicMemory of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public void owe(Charge c) {
        charges.add(c);
        setDirty();
    }

    public int owed() {
        return charges.size();
    }

    void free(UUID owner) {
        if (freed.add(owner)) setDirty();
    }

    boolean told(UUID owner) {
        if (!freed.remove(owner)) return false;
        setDirty();
        return true;
    }

    public boolean waitsToTell(UUID owner) {
        return freed.contains(owner);
    }
}
