package darktorch.raziel;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;

/** Something you can sit down at and type into: the Book, or the machine without one. Remembers who has its screen open. */
public abstract class Desk extends BlockEntity {
    /** How far past ordinary reach you may drift with the screen open. */
    private static final double DRIFT = 4;

    /** Those with its screen open, and who has been answering each since they opened it. */
    private final Map<UUID, Mode> listeners = new HashMap<>();

    Desk(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Whether it can still answer as this. The machine can't once a Book is seated in it. */
    public abstract boolean speaksAs(Mode mode);

    void open(ServerPlayer p, Keeper k, Mode mode) {
        listeners.put(p.getUUID(), mode);
        if (p.connection.hasChannel(Letters.Open.TYPE)) PacketDistributor.sendToPlayer(p, new Letters.Open(worldPosition, mode, Deeds.greeting(p, mode),
                Letters.said(k.said(p, mode)), k.thinking(p.getUUID(), mode), Letters.View.of(k, p, mode)));
    }

    /** Whether this player opened it (so the claim it stands in let them) and is still beside it. */
    boolean hears(ServerPlayer p) {
        Mode mode = listeners.get(p.getUUID());
        return mode != null && speaksAs(mode) && !isRemoved() && p.isAlive() && p.level() == level && p.isWithinBlockInteractionRange(worldPosition, DRIFT);
    }

    /** Who answers this player here, or null if they haven't opened it. */
    Mode answers(ServerPlayer p) {
        return listeners.get(p.getUUID());
    }

    void leave(ServerPlayer p) {
        listeners.remove(p.getUUID());
    }

    void sealBreaks() {}

    /** Forgets whoever has gone, and shows {@code each} of the others. */
    final void listening(Level level, Consumer<UUID> each) {
        listeners.keySet().removeIf(id -> !(level.getPlayerByUUID(id) instanceof ServerPlayer p) || !hears(p));
        listeners.keySet().forEach(each);
    }

    final boolean unattended() {
        return listeners.isEmpty();
    }
}
