package darktorch.garden.fledge;

import darktorch.DarkTorchMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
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

    /**
     * With an empty hand, they pressed use to hold up their fist. One press sends one of these, however long it's held.
     *
     * @param approach which approach they saw coming ({@link FledgeBird#approach}), or 0 for none
     * @param seen how many ticks into it their screen showed
     */
    public record Lift(long approach, int seen) implements CustomPacketPayload {
        static final Type<Lift> TYPE = new Type<>(DarkTorchMod.id("garden_fledge_lift"));
        static final StreamCodec<ByteBuf, Lift> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_LONG, Lift::approach, ByteBufCodecs.VAR_INT, Lift::seen, Lift::new);

        @Override
        public Type<Lift> type() {
            return TYPE;
        }
    }

    /** With an empty hand, they pressed use at the bird under their crosshair, crouching or not. The server looks for itself whether they can. */
    public record At(int id) implements CustomPacketPayload {
        static final Type<At> TYPE = new Type<>(DarkTorchMod.id("garden_fledge_at"));
        static final StreamCodec<ByteBuf, At> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, At::id, At::new);

        @Override
        public Type<At> type() {
            return TYPE;
        }
    }

    static void payloads(RegisterPayloadHandlersEvent event) {
        FledgePage.payloads(event.registrar("1"));
        event.registrar("1").playToServer(Lift.TYPE, Lift.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Play.lift(p, m.approach, m.seen);
        });
        event.registrar("1").playToServer(At.TYPE, At.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Lofts.of(p.level().getServer()).at(p, m.id);
        });
        event.registrar("1").playToServer(LetGo.TYPE, LetGo.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Lofts.of(p.level().getServer()).letGo(p);
        });
    }
}
