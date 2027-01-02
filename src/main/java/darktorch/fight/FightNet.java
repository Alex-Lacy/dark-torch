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

    /** More of the line that something long goes along, from one place on it: see {@link Track}. */
    public record Line(int of, int from, java.util.List<Track.At> line) implements CustomPacketPayload {
        static final Type<Line> TYPE = new Type<>(DarkTorchMod.id("fight_line"));
        static final StreamCodec<RegistryFriendlyByteBuf, Line> CODEC = StreamCodec.of((buf, l) -> {
            buf.writeVarInt(l.of);
            buf.writeVarInt(l.from);
            buf.writeVarInt(l.line.size());
            Vec3 o = l.line.isEmpty() ? Vec3.ZERO : l.line.getFirst().pos();
            buf.writeDouble(o.x);
            buf.writeDouble(o.y);
            buf.writeDouble(o.z);
            for (Track.At a : l.line) {
                buf.writeFloat((float) (a.pos().x - o.x));
                buf.writeFloat((float) (a.pos().y - o.y));
                buf.writeFloat((float) (a.pos().z - o.z));
                buf.writeByte((int) Math.round(a.up().x * 127));
                buf.writeByte((int) Math.round(a.up().y * 127));
                buf.writeByte((int) Math.round(a.up().z * 127));
            }
        }, buf -> {
            int of = buf.readVarInt(), from = buf.readVarInt(), n = Math.min(4096, buf.readVarInt());
            Vec3 o = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
            java.util.List<Track.At> line = new java.util.ArrayList<>(n);
            for (int k = 0; k < n; k++) line.add(new Track.At(o.add(buf.readFloat(), buf.readFloat(), buf.readFloat()), new Vec3(buf.readByte(), buf.readByte(), buf.readByte()).normalize()));
            return new Line(of, from, line);
        });

        @Override
        public Type<Line> type() {
            return TYPE;
        }
    }

    static void track(ServerLevel level, Procession of, int from, java.util.List<Track.At> line) {
        // A little further than it can be seen from. Whoever comes to see it later is told all of it then.
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(of) < 320 * 320) track(p, of, from, line);
    }

    static void track(ServerPlayer p, Procession of, int from, java.util.List<Track.At> line) {
        if (p.connection.hasChannel(Line.TYPE)) PacketDistributor.sendToPlayer(p, new Line(of.getId(), from, line));
    }

    /** Set by the client. */
    public static Consumer<Mark> mark = m -> {};

    static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Mark.TYPE, Mark.CODEC, (payload, context) -> mark.accept(payload));
        event.registrar("1").playToClient(Line.TYPE, Line.CODEC, (l, context) -> {
            if (context.player().level().getEntity(l.of) instanceof Procession p) p.told(l.from, l.line);
        });
    }

    public static void mark(ServerLevel level, Zone zone, int ticks, int colour) {
        Mark m = new Mark(zone, ticks, colour);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(zone.at()) < 96 * 96 && p.connection.hasChannel(Mark.TYPE)) PacketDistributor.sendToPlayer(p, m);
    }
}
