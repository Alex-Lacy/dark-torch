package darktorch.fight;

import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Somebody who can only look on. They see from a place that isn't their own, can do nothing and can't be hurt, and afterwards they're back
 * where they stood. Where that was is kept with them, so that a server which stops in the middle of it can't leave them there.
 */
public final class Watch {
    private Watch() {}

    private static final String KEPT = "darktorch_watch";
    private static final Map<UUID, Entity> FROM = new HashMap<>();

    /** Whoever sees from a candle is holding down the button, or has let go. */
    public record Flare(boolean on) implements CustomPacketPayload {
        public static final Type<Flare> TYPE = new Type<>(DarkTorchMod.id("lilith_flare"));
        static final StreamCodec<RegistryFriendlyByteBuf, Flare> CODEC = StreamCodec.of((buf, f) -> buf.writeBoolean(f.on), buf -> new Flare(buf.readBoolean()));

        @Override
        public Type<Flare> type() {
            return TYPE;
        }
    }

    static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(Flare.TYPE, Flare.CODEC, (f, context) -> {
            if (context.player() instanceof ServerPlayer p && Lilith.in(p.level()) instanceof Lilith l) l.flare(p.getUUID(), f.on);
        });
    }

    static void register(IEventBus bus) {
        bus.addListener((net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || !(p.getPersistentData().contains(KEPT))) return;
            Entity from = FROM.get(p.getUUID());
            if (from == null || from.isRemoved() || from.level() != p.level()) release(p);
            // Sneaking would let go of it.
            else if (p.getCamera() != from) p.setCamera(from);
        });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> FROM.remove(e.getEntity().getUUID()));
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> FROM.clear());
    }

    public static boolean watches(ServerPlayer p) {
        return p.getPersistentData().contains(KEPT);
    }

    /** They see from there until they're let go, or it's gone. */
    public static void hold(ServerPlayer p, Entity from) {
        if (!watches(p)) {
            CompoundTag was = new CompoundTag();
            was.putDouble("x", p.getX());
            was.putDouble("y", p.getY());
            was.putDouble("z", p.getZ());
            was.putFloat("yaw", p.getYRot());
            was.putFloat("pitch", p.getXRot());
            was.putString("mode", p.gameMode.getGameModeForPlayer().getName());
            p.getPersistentData().put(KEPT, was);
        }
        FROM.put(p.getUUID(), from);
        p.stopRiding();
        p.closeContainer();
        p.setGameMode(GameType.SPECTATOR);
        p.setCamera(from);
    }

    public static void release(ServerPlayer p) {
        FROM.remove(p.getUUID());
        CompoundTag was = p.getPersistentData().getCompoundOrEmpty(KEPT);
        if (was.isEmpty()) return;
        p.getPersistentData().remove(KEPT);
        p.setCamera(p);
        p.teleportTo(was.getDoubleOr("x", p.getX()), was.getDoubleOr("y", p.getY()), was.getDoubleOr("z", p.getZ()));
        p.setYRot(was.getFloatOr("yaw", 0));
        p.setXRot(was.getFloatOr("pitch", 0));
        p.setGameMode(GameType.byName(was.getStringOr("mode", "survival"), GameType.SURVIVAL));
        p.resetFallDistance();
    }

    /** Set by the client. */
    public static Consumer<Boolean> flares = on -> {};
}
