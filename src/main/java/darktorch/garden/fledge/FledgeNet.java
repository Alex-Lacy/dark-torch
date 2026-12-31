package darktorch.garden.fledge;

import darktorch.DarkTorchMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What a player's own screen asks of the loft. */
public final class FledgeNet {
    private FledgeNet() {}

    /** Crouching, with an empty hand and nothing in reach, they pressed use: let the riding flier go. It says nothing more, because the server knows the rest. */
    public record LetGo() implements CustomPacketPayload {
        public static final LetGo NOW = new LetGo();
        static final Type<LetGo> TYPE = new Type<>(DarkTorchMod.id("garden_fledge_let_go"));
        static final StreamCodec<ByteBuf, LetGo> CODEC = StreamCodec.unit(NOW);

        @Override
        public Type<LetGo> type() {
            return TYPE;
        }
    }

    static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(LetGo.TYPE, LetGo.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Lofts.of(p.level().getServer()).letGo(p);
        });
    }
}
