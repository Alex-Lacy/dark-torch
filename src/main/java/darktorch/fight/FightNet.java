package darktorch.fight;

import darktorch.DarkTorchMod;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Tells players' screens where a blow is about to land. */
public final class FightNet {
    private FightNet() {}

    /** A mark on the ground that closes for so many ticks and then goes. */
    public record Mark(Zone zone, int ticks, int colour) implements CustomPacketPayload {
        static final Type<Mark> TYPE = new Type<>(DarkTorchMod.id("fight_mark"));
        static final StreamCodec<RegistryFriendlyByteBuf, Mark> CODEC = StreamCodec.of((buf, m) -> {
            Zone z = m.zone;
            buf.writeEnum(z.kind());
            buf.writeDouble(z.at().x);
            buf.writeDouble(z.at().y);
            buf.writeDouble(z.at().z);
            buf.writeFloat(z.yaw());
            buf.writeFloat((float) z.a());
            buf.writeFloat((float) z.b());
            buf.writeVarInt(m.ticks);
            buf.writeInt(m.colour);
        }, buf -> new Mark(new Zone(buf.readEnum(Zone.Kind.class), new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readFloat(), buf.readFloat(), buf.readFloat(), 0, 0), buf.readVarInt(), buf.readInt()));

        @Override
        public Type<Mark> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static Consumer<Mark> mark = m -> {};

    static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Mark.TYPE, Mark.CODEC, (payload, context) -> mark.accept(payload));
    }

    public static void mark(ServerLevel level, Zone zone, int ticks, int colour) {
        Mark m = new Mark(zone, ticks, colour);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(zone.at()) < 96 * 96 && p.connection.hasChannel(Mark.TYPE)) PacketDistributor.sendToPlayer(p, m);
    }
}
