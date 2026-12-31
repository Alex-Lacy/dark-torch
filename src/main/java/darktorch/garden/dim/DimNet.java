package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What the server shows on and through a nook's glass: rings, nose-prints, smears and streams of light (spec sections 6 and 8). */
public final class DimNet {
    private DimNet() {}

    /**
     * One thing to draw at a pane. {@code face} is the side of the pane that looks into the room, as
     * {@link net.minecraft.core.Direction#get2DDataValue()}; {@code u} and {@code v} are where on that face
     * (0 to 1, from the viewer's left and from the bottom); {@code arg} depends on the kind.
     */
    public record Fx(int kind, BlockPos pane, int face, float u, float v, int colour, int arg) implements CustomPacketPayload {
        /** A ring spreading across the glass from a tap. arg: how many panes it runs to the side (signed), 0 for a plain tap. */
        public static final int RING = 0;
        /** A bright nose-print left on a pane, which stays until cleared. arg: 0 new, 1 brightened. */
        public static final int PRINT = 1;
        /** The opening rap's faint print, which fades by itself in two seconds. */
        public static final int FAINT_PRINT = 2;
        /** A grey smear where a tap missed, which stays until cleared. */
        public static final int SMEAR = 3;
        /** Wipes every print and smear on this pane. */
        public static final int CLEAR = 4;
        /** The pane's print flashes (a win). */
        public static final int FLASH = 5;
        /** Light streams from the point on the glass to the Dim whose entity id is arg, for 16 ticks. */
        public static final int STREAM = 6;
        /** Light streams from the block at pane (a torch in the room, not a pane) to the Dim whose entity id is arg, for 16 ticks. */
        public static final int TORCH_STREAM = 7;
        /** How much an ordinary light in a cell has left to be drunk (spec 16.3): pane is that cell's pane, arg the sips left, 12 full to 0 gone dark. The client remembers it and draws the level on the light. */
        public static final int LEVEL = 8;
        /** The pennants on a course's note block (spec 17.2): pane is the note block's pane, arg one bit for each caller beaten, the Hopper 1 to the Unlit 32. The client remembers it and draws them. */
        public static final int PENNANTS = 9;
        /** A cheer in a Run: pane is the one tapped, arg 1 in time (a clean ring), 0 not. */
        public static final int CHEER = 10;

        static final Type<Fx> TYPE = new Type<>(DarkTorchMod.id("garden_dim_fx"));
        static final StreamCodec<RegistryFriendlyByteBuf, Fx> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Fx::kind, BlockPos.STREAM_CODEC, Fx::pane,
                ByteBufCodecs.VAR_INT, Fx::face, ByteBufCodecs.FLOAT, Fx::u, ByteBufCodecs.FLOAT, Fx::v, ByteBufCodecs.INT, Fx::colour, ByteBufCodecs.INT, Fx::arg, Fx::new);

        @Override
        public Type<Fx> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static Consumer<Fx> fx = f -> {};

    /**
     * On a client: the owners whose Dims do not know this player yet (section 12). The renderer draws a Dim whose
     * {@link Dim#owner()} is in here as eyes only. The server keeps it current with a message of its own.
     */
    public static final java.util.Set<java.util.UUID> strangers = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /**
     * On a client: the Dim carried in this player's dark lantern (section 10), as kind ordinal, stage, belly and
     * sparks, or null when none is carried. The client draws its eyes inside the held lantern.
     */
    public static volatile int @org.jspecify.annotations.Nullable [] carried;

    /** Shows it to everyone near enough to see the pane. */
    public static void show(ServerLevel level, Fx f) {
        for (ServerPlayer p : level.players())
            if (p.blockPosition().closerThan(f.pane(), 48) && p.connection.hasChannel(Fx.TYPE)) PacketDistributor.sendToPlayer(p, f);
    }

    static void payloads(RegisterPayloadHandlersEvent event) {
        var net = event.registrar("1");
        net.playToClient(Fx.TYPE, Fx.CODEC, (m, c) -> fx.accept(m));
    }
}
