package darktorch.relic;

import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** What anyone near sees when a relic works. It is told once, and the client draws it (client/relic/RelicShows): it changes nothing but the look. */
public final class RelicShow {
    private RelicShow() {}

    /** BELL and the rest: a place, or something it stays with, and how long it lasts. */
    public enum Kind { BELL, GAS, HOLE, TAPE, SHOT, POISON, SLING, ECHO, SHIELD, BLAST, DECREE, GLORY, ASH, COIN, HORN, LADDER, OFFENDED, STEP, BURN, SWARM, RIVER, LANDING, WORKS, GULP, SPIT, BREATH, WHOLE_ARMOUR, TURNING, CHILDS_FAVOR, COFFIN, HIND_SHUT, RISEN }

    /** entity: what it stays with, or -1. from, to: where, and which way or how far. with: a number of the kind's own. */
    public record Show(int kind, int entity, Vec3 from, Vec3 to, int ticks, int with) implements CustomPacketPayload {
        static final Type<Show> TYPE = RelicNet.type("relic_show");
        static final StreamCodec<RegistryFriendlyByteBuf, Show> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Show::kind, ByteBufCodecs.VAR_INT, Show::entity,
                Vec3.STREAM_CODEC, Show::from, Vec3.STREAM_CODEC, Show::to, ByteBufCodecs.VAR_INT, Show::ticks, ByteBufCodecs.VAR_INT, Show::with, Show::new);

        @Override
        public Type<Show> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static Consumer<Show> show = s -> {};

    static void payloads(PayloadRegistrar net) {
        net.playToClient(Show.TYPE, Show.CODEC, (m, c) -> show.accept(m));
    }

    static void at(ServerLevel level, Kind kind, Vec3 from, Vec3 to, int ticks) {
        tell(level, new Show(kind.ordinal(), -1, from, to, ticks, 0));
    }

    static void at(ServerLevel level, Kind kind, Vec3 at, int ticks) {
        at(level, kind, at, at, ticks);
    }

    static void on(Entity e, Kind kind, int ticks, int with) {
        if (e.level() instanceof ServerLevel level) tell(level, new Show(kind.ordinal(), e.getId(), e.position(), e.getViewVector(1), ticks, with));
    }

    static void on(Entity e, Kind kind, int ticks) {
        on(e, kind, ticks, 0);
    }

    /** A worn relic is at work for so long, and whoever is near sees it on its wearer (client/relic/WornShapes). */
    static void works(ServerPlayer p, net.minecraft.world.item.Item relic, int ticks) {
        on(p, Kind.WORKS, ticks, net.minecraft.world.item.Item.getId(relic));
    }

    /** The Whole Armour on somebody: lit for so long (0), going out (1, 20 ticks), or going out in one last blow along a line to {@code to} (2, 50 ticks). See client/relic/ArchangelLook for its beats. */
    public static void armour(ServerPlayer p, int part, Vec3 to, int ticks) {
        if (p.level() instanceof ServerLevel level) tell(level, new Show(Kind.WHOLE_ARMOUR.ordinal(), p.getId(), p.position(), to, ticks, part));
    }

    /** From here to there, with a number of the kind's own. */
    static void at(ServerLevel level, Kind kind, Vec3 from, Vec3 to, int ticks, int with) {
        tell(level, new Show(kind.ordinal(), -1, from, to, ticks, with));
    }

    private static void tell(ServerLevel level, Show s) {
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(s.from) < 96 * 96) RelicNet.send(p, s);
    }
}
