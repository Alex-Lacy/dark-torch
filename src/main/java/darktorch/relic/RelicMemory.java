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
import net.minecraft.world.item.ItemStack;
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

    /** What a fight was keeping for somebody when its ground was unloaded or the server stopped: to be put down where it was, once that's loaded again. */
    public record Kept(ResourceKey<Level> where, Vec3 at, List<ItemStack> items) {
        public static final Codec<Kept> CODEC = RecordCodecBuilder.create(i -> i.group(ResourceKey.codec(Registries.DIMENSION).fieldOf("where").forGetter(Kept::where),
                Vec3.CODEC.fieldOf("at").forGetter(Kept::at), ItemStack.CODEC.listOf().fieldOf("items").forGetter(Kept::items)).apply(i, Kept::new));
    }

    private static final Codec<RelicMemory> CODEC = RecordCodecBuilder.create(i -> i.group(
            Charge.CODEC.listOf().optionalFieldOf("charges", List.of()).forGetter(m -> List.copyOf(m.charges)),
            UUIDUtil.CODEC.listOf().optionalFieldOf("freed", List.of()).forGetter(m -> List.copyOf(m.freed)),
            Kept.CODEC.listOf().optionalFieldOf("kept", List.of()).forGetter(m -> List.copyOf(m.kept))).apply(i, RelicMemory::new));
    private static final SavedDataType<RelicMemory> TYPE = new SavedDataType<>(DarkTorchMod.id("relic_memory"), () -> new RelicMemory(List.of(), List.of(), List.of()), CODEC);

    final List<Charge> charges;
    final Set<UUID> freed;
    public final List<Kept> kept;

    private RelicMemory(List<Charge> charges, List<UUID> freed, List<Kept> kept) {
        this.charges = new ArrayList<>(charges);
        this.freed = new HashSet<>(freed);
        this.kept = new ArrayList<>(kept);
    }

    /** Keeps these until where they were is loaded. */
    public void keep(ResourceKey<Level> where, Vec3 at, List<ItemStack> items) {
        if (items.isEmpty()) return;
        kept.add(new Kept(where, at, items.stream().map(ItemStack::copy).toList()));
        setDirty();
    }

    /** Puts down whatever was kept where it's loaded again. */
    public static void putsDown(MinecraftServer server) {
        RelicMemory m = of(server);
        if (m.kept.isEmpty()) return;
        for (var it = m.kept.iterator(); it.hasNext(); ) {
            Kept k = it.next();
            var level = server.getLevel(k.where());
            if (level != null && !level.isPositionEntityTicking(net.minecraft.core.BlockPos.containing(k.at()))) continue;
            if (level != null) for (ItemStack s : k.items()) {
                var i = new net.minecraft.world.entity.item.ItemEntity(level, k.at().x, k.at().y, k.at().z, s.copy());
                i.setExtendedLifetime();
                level.addFreshEntity(i);
            }
            it.remove();
            m.setDirty();
        }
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
