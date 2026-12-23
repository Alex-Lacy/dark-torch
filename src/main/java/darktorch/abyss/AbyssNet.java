package darktorch.abyss;

import darktorch.DarkTorchMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Tells each client the Abyss's seed as it joins, so it can work out its stars, light and landmarks for itself. */
final class AbyssNet {
    private AbyssNet() {}

    record MapSeed(long seed) implements CustomPacketPayload {
        static final Type<MapSeed> TYPE = new Type<>(DarkTorchMod.id("abyss_map"));
        static final StreamCodec<RegistryFriendlyByteBuf, MapSeed> CODEC = StreamCodec.composite(ByteBufCodecs.LONG, MapSeed::seed, MapSeed::new);

        @Override
        public Type<MapSeed> type() {
            return TYPE;
        }
    }

    static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(MapSeed.TYPE, MapSeed.CODEC, (payload, context) -> AbyssLight.setClient(payload.seed()));
    }

    static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && p.connection.hasChannel(MapSeed.TYPE)) PacketDistributor.sendToPlayer(p, new MapSeed(AbyssMap.abyssSeed(p.level().getServer().overworld().getSeed())));
    }
}
