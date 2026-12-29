package darktorch.relic;

import darktorch.DarkTorchMod;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * What is seen of the Sovereign of Belial at work. Call these on the server, and everyone near sees them. They only show: nothing here
 * decides whether a rule holds. The drawing is in darktorch.client.relic.SovereignChain.
 */
public final class SovereignSight {
    private SovereignSight() {}

    /** The wearer breaks or places a block on another's land: a chain runs from the crown to it, is pulled taut, and snaps. Under a second. */
    public static void chain(ServerPlayer wearer, BlockPos block) {
        show(wearer, new Chain(wearer.getId(), block));
    }

    /** A decree or a floor's rule fails to hold the wearer: two jaws of milk teeth close over the crown on nothing, and fly apart. */
    public static void bite(ServerPlayer wearer) {
        show(wearer, new Bite(wearer.getId()));
    }

    public record Chain(int wearer, BlockPos block) implements CustomPacketPayload {
        static final Type<Chain> TYPE = new Type<>(DarkTorchMod.id("sovereign_chain"));
        static final StreamCodec<RegistryFriendlyByteBuf, Chain> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Chain::wearer, BlockPos.STREAM_CODEC, Chain::block, Chain::new);

        @Override
        public Type<Chain> type() {
            return TYPE;
        }
    }

    public record Bite(int wearer) implements CustomPacketPayload {
        static final Type<Bite> TYPE = new Type<>(DarkTorchMod.id("sovereign_bite"));
        static final StreamCodec<RegistryFriendlyByteBuf, Bite> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Bite::wearer, Bite::new);

        @Override
        public Type<Bite> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static Consumer<Chain> chain = c -> {};
    public static Consumer<Bite> bite = b -> {};

    static void payloads(PayloadRegistrar net) {
        net.playToClient(Chain.TYPE, Chain.CODEC, (m, c) -> chain.accept(m));
        net.playToClient(Bite.TYPE, Bite.CODEC, (m, c) -> bite.accept(m));
    }

    private static void show(ServerPlayer wearer, CustomPacketPayload payload) {
        Vec3 at = wearer.position();
        for (ServerPlayer p : wearer.level().players()) if (p.distanceToSqr(at) < 64 * 64) RelicNet.send(p, payload);
    }
}
