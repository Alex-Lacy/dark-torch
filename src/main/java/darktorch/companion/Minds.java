package darktorch.companion;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Every Eleventh's mind, saved with the world and keyed by its relic's id, so a copied item can't make a second one. */
public final class Minds extends SavedData {
    private final Map<UUID, Mind> minds = new HashMap<>();

    private static final Codec<Minds> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, CompoundTag.CODEC).xmap(saved -> {
        Minds m = new Minds();
        saved.forEach((id, tag) -> m.minds.put(id, Mind.load(tag)));
        return m;
    }, m -> {
        Map<UUID, CompoundTag> out = new HashMap<>();
        m.minds.forEach((id, mind) -> out.put(id, mind.save()));
        return out;
    });

    private static final SavedDataType<Minds> TYPE = new SavedDataType<>(DarkTorchMod.id("minds"), Minds::new, CODEC);

    public static Minds of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    /** The mind behind a relic, or a blank one of the given nature if the world has never met it. */
    Mind get(UUID id, Nature ifNew) {
        return minds.computeIfAbsent(id, k -> {
            setDirty();
            Mind m = new Mind();
            m.nature = ifNew;
            return m;
        });
    }

    /** Somebody new in place of one that was lost, who can do what that one could. */
    void reborn(UUID lost, UUID id, Nature as) {
        Mind was = minds.remove(lost);
        minds.put(id, was == null ? new Mind().reborn(as) : was.reborn(as));
        setDirty();
    }

    void forget(UUID id) {
        minds.remove(id);
        setDirty();
    }
}
