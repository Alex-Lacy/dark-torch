package darktorch.relic;

import darktorch.DarkTorchMod;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What passes between somebody in the Brazen Vessel and the world. */
public final class VesselNet {
    private VesselNet() {}

    public static final int OUT = 0, CARRIED = 1, SET = 2;

    /** Where they see from: whoever carries the Vessel, by id, or a place if there's nobody (-1). */
    public record Seat(int state, int carrier, Vec3 at) implements CustomPacketPayload {
        public static final Type<Seat> TYPE = new Type<>(DarkTorchMod.id("vessel_seat"));
        static final StreamCodec<RegistryFriendlyByteBuf, Seat> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Seat::state, ByteBufCodecs.VAR_INT, Seat::carrier, Vec3.STREAM_CODEC, Seat::at, Seat::new);

        @Override
        public Type<Seat> type() {
            return TYPE;
        }
    }

    /** The board as it stands, how many ticks till there's a new one, and how many of the altar's have counted. */
    public record Board(int state, byte[] cells, int waits, int done) implements CustomPacketPayload {
        public static final Type<Board> TYPE = new Type<>(DarkTorchMod.id("vessel_board"));
        static final StreamCodec<RegistryFriendlyByteBuf, Board> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Board::state, ByteBufCodecs.byteArray(256), Board::cells, ByteBufCodecs.VAR_INT, Board::waits, ByteBufCodecs.VAR_INT, Board::done, Board::new);

        @Override
        public Type<Board> type() {
            return TYPE;
        }
    }

    /** A place on the board touched. */
    public record Touch(int cell) implements CustomPacketPayload {
        public static final Type<Touch> TYPE = new Type<>(DarkTorchMod.id("vessel_touch"));
        static final StreamCodec<RegistryFriendlyByteBuf, Touch> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Touch::cell, Touch::new);

        @Override
        public Type<Touch> type() {
            return TYPE;
        }
    }

    /** What colours their skin is, for the gem: only their own game knows. */
    public record Colours(int light, int dark) implements CustomPacketPayload {
        public static final Type<Colours> TYPE = new Type<>(DarkTorchMod.id("vessel_colours"));
        static final StreamCodec<RegistryFriendlyByteBuf, Colours> CODEC = StreamCodec.composite(ByteBufCodecs.INT, Colours::light, ByteBufCodecs.INT, Colours::dark, Colours::new);

        @Override
        public Type<Colours> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static Consumer<Seat> seat = s -> {};
    public static Consumer<Board> board = b -> {};

    static void payloads(RegisterPayloadHandlersEvent event) {
        var net = event.registrar("1");
        net.playToClient(Seat.TYPE, Seat.CODEC, (m, c) -> seat.accept(m));
        net.playToClient(Board.TYPE, Board.CODEC, (m, c) -> board.accept(m));
        net.playToServer(Touch.TYPE, Touch.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Captives.touched(p, m.cell);
        });
        net.playToServer(Colours.TYPE, Colours.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Captives.coloured(p, m.light & 0xFFFFFF, m.dark & 0xFFFFFF);
        });
    }
}
