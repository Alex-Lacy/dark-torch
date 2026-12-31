package darktorch.garden.goat;

import darktorch.DarkTorchMod;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What the goats' card and page ask of the server, and what the server shows. A client only ever asks: {@link Card} and {@link Colours} decide. */
public final class GoatNet {
    private GoatNet() {}

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String id) {
        return new CustomPacketPayload.Type<>(DarkTorchMod.id("garden_goat_" + id));
    }

    /**
     * Opens a goat's card, or brings an open one up to date: everything it carries and what it wears, by number, as {@link GoatRecord#packed} has it.
     * For each thing it carries there's the stage that's reached, and four times the one that's shown.
     * The laden bits are 1 if it has carried every floor, and then 2 and 4 if it wears that on its horns and in its eyes.
     * The tricks are those its owner's goats know, a bit to each, and then the one it ends a route with, or -1.
     */
    public record OpenCard(int kid, String name, List<Integer> carried, List<Integer> stages, int worn, int lead, int laden, int tricks, int trick) implements CustomPacketPayload {
        public static final Type<OpenCard> TYPE = GoatNet.type("open_card");
        static final StreamCodec<RegistryFriendlyByteBuf, OpenCard> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, OpenCard::kid, ByteBufCodecs.STRING_UTF8, OpenCard::name,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(64)), OpenCard::carried, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(64)), OpenCard::stages, ByteBufCodecs.INT, OpenCard::worn, ByteBufCodecs.VAR_INT, OpenCard::lead, ByteBufCodecs.VAR_INT, OpenCard::laden,
                ByteBufCodecs.VAR_INT, OpenCard::tricks, ByteBufCodecs.VAR_INT, OpenCard::trick, OpenCard::new);

        @Override
        public Type<OpenCard> type() {
            return TYPE;
        }
    }

    /**
     * One goat on the page: its record, and how many of its last forty hops went up, far, down and round. Then how well it knows each of those, out of
     * {@link #FULL}, and a bit for each that it can be sure of.
     *
     * @param stopped the hop that was too much for it in its last trial, or -1
     * @param elder   0 for one without the bell, 1 for one with it that's in from the fold, 2 for one that stands there, and 3 for one that's away
     * @param line    a patch for each mother before it: twice the mark's number, and one more if it's stitched
     */
    public record Hops(java.util.UUID id, String name, int best, List<Integer> kinds, List<Integer> known, int sure, int stopped, int elder, List<Integer> line) {
        static final StreamCodec<RegistryFriendlyByteBuf, Hops> CODEC = StreamCodec.composite(net.minecraft.core.UUIDUtil.STREAM_CODEC, Hops::id, ByteBufCodecs.STRING_UTF8, Hops::name, ByteBufCodecs.VAR_INT, Hops::best,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(8)), Hops::kinds, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(8)), Hops::known, ByteBufCodecs.VAR_INT, Hops::sure, ByteBufCodecs.VAR_INT, Hops::stopped,
                ByteBufCodecs.VAR_INT, Hops::elder, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(64)), Hops::line, Hops::new);
    }

    /** What a hop picture's full at. */
    public static final int FULL = 14;
    /** Goats of one owner that the page has room to be told of. */
    static final int GOATS = 256;

    /** Opens the page, with the troubles that are waiting and whoever opens it's own goats, or straight at the side with the goats on. */
    public record OpenPage(List<Integer> waiting, List<Hops> goats, boolean family) implements CustomPacketPayload {
        public static final Type<OpenPage> TYPE = GoatNet.type("open_page");
        static final StreamCodec<RegistryFriendlyByteBuf, OpenPage> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(64)), OpenPage::waiting, Hops.CODEC.apply(ByteBufCodecs.list(GOATS)), OpenPage::goats, ByteBufCodecs.BOOL, OpenPage::family, OpenPage::new);

        @Override
        public Type<OpenPage> type() {
            return TYPE;
        }
    }

    /** Which goats are the player's own, so that only other people's names are hidden. */
    public record Own(List<String> goats) implements CustomPacketPayload {
        public static final Type<Own> TYPE = GoatNet.type("own");
        static final StreamCodec<RegistryFriendlyByteBuf, Own> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(64)), Own::goats, Own::new);

        @Override
        public Type<Own> type() {
            return TYPE;
        }
    }

    /** In place of a mark's number: the seven horns, or the seven eyes, of a goat that has carried every floor. It's no mark, and is counted nowhere. */
    public static final int LADEN = 64;

    /** Whether those are what's seen at a place. */
    public static boolean laden(int bits, Mark.Place place) {
        return (bits & 1) != 0 && (place == Mark.Place.HORNS && (bits & 2) != 0 || place == Mark.Place.EYES && (bits & 4) != 0);
    }

    /** Asks for a mark to be worn at a place, or {@link #LADEN}, or for what's there to be taken off (-1). */
    public record Wear(int kid, int place, int mark) implements CustomPacketPayload {
        public static final Type<Wear> TYPE = GoatNet.type("wear");
        static final StreamCodec<RegistryFriendlyByteBuf, Wear> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Wear::kid, ByteBufCodecs.VAR_INT, Wear::place, ByteBufCodecs.VAR_INT, Wear::mark, Wear::new);

        @Override
        public Type<Wear> type() {
            return TYPE;
        }
    }

    /** Asks for a place to lead. */
    public record Lead(int kid, int place) implements CustomPacketPayload {
        public static final Type<Lead> TYPE = GoatNet.type("lead");
        static final StreamCodec<RegistryFriendlyByteBuf, Lead> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Lead::kid, ByteBufCodecs.VAR_INT, Lead::place, Lead::new);

        @Override
        public Type<Lead> type() {
            return TYPE;
        }
    }

    /** Asks for a mark to be seen at a stage it has reached. */
    public record Stage(int kid, int mark, int stage) implements CustomPacketPayload {
        public static final Type<Stage> TYPE = GoatNet.type("stage");
        static final StreamCodec<RegistryFriendlyByteBuf, Stage> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Stage::kid, ByteBufCodecs.VAR_INT, Stage::mark, ByteBufCodecs.VAR_INT, Stage::stage, Stage::new);

        @Override
        public Type<Stage> type() {
            return TYPE;
        }
    }

    /** Asks for a goat that has the bell on to stand in the fold, or not to. */
    public record Stand(java.util.UUID goat, boolean is) implements CustomPacketPayload {
        public static final Type<Stand> TYPE = GoatNet.type("stand");
        static final StreamCodec<RegistryFriendlyByteBuf, Stand> CODEC = StreamCodec.composite(net.minecraft.core.UUIDUtil.STREAM_CODEC, Stand::goat, ByteBufCodecs.BOOL, Stand::is, Stand::new);

        @Override
        public Type<Stand> type() {
            return TYPE;
        }
    }

    /** Asks for the trick a goat ends its routes with, or for any it knows (-1). */
    public record Trick(int kid, int trick) implements CustomPacketPayload {
        public static final Type<Trick> TYPE = GoatNet.type("trick");
        static final StreamCodec<RegistryFriendlyByteBuf, Trick> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Trick::kid, ByteBufCodecs.VAR_INT, Trick::trick, Trick::new);

        @Override
        public Type<Trick> type() {
            return TYPE;
        }
    }

    /** The three colours of a player's skin: hair, top and legs. */
    public record Skin(int hair, int top, int legs) implements CustomPacketPayload {
        public static final Type<Skin> TYPE = GoatNet.type("skin");
        static final StreamCodec<RegistryFriendlyByteBuf, Skin> CODEC = StreamCodec.composite(ByteBufCodecs.INT, Skin::hair, ByteBufCodecs.INT, Skin::top, ByteBufCodecs.INT, Skin::legs, Skin::new);

        @Override
        public Type<Skin> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static Consumer<OpenCard> card = c -> {};
    public static Consumer<OpenPage> page = p -> {};
    public static Consumer<Own> own = o -> {};

    static void send(ServerPlayer p, CustomPacketPayload payload) {
        if (p.connection.hasChannel(payload.type())) PacketDistributor.sendToPlayer(p, payload);
    }

    static void payloads(RegisterPayloadHandlersEvent event) {
        var net = event.registrar("1");
        net.playToClient(OpenCard.TYPE, OpenCard.CODEC, (m, c) -> card.accept(m));
        net.playToClient(OpenPage.TYPE, OpenPage.CODEC, (m, c) -> page.accept(m));
        net.playToClient(Own.TYPE, Own.CODEC, (m, c) -> own.accept(m));
        net.playToServer(Wear.TYPE, Wear.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Card.asked(p, m.kid, kid -> Card.wears(p, kid, m.place, m.mark));
        });
        net.playToServer(Lead.TYPE, Lead.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Card.asked(p, m.kid, kid -> Card.leads(p, kid, m.place));
        });
        net.playToServer(Stage.TYPE, Stage.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Card.asked(p, m.kid, kid -> Card.shown(p, kid, m.mark, m.stage));
        });
        net.playToServer(Stand.TYPE, Stand.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Page.asked(p, m.goat, m.is);
        });
        net.playToServer(Trick.TYPE, Trick.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Card.asked(p, m.kid, kid -> Card.ends(p, kid, m.trick));
        });
        net.playToServer(Skin.TYPE, Skin.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Colours.asked(p, m.hair, m.top, m.legs);
        });
    }
}
