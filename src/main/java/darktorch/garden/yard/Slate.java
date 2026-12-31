package darktorch.garden.yard;

import darktorch.DarkTorchMod;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jspecify.annotations.Nullable;

/** The slate that leans on the first child's block: her picture on the front, and on the back all there is to know, and three switches. */
public final class Slate extends Item {
    Slate(Properties p) {
        super(p);
    }

    /** Set by the client. */
    public static Runnable opens = () -> {};
    public static Consumer<Totals> totals = t -> {};

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) opens.run();
        else if (player instanceof ServerPlayer p) PacketDistributor.sendToPlayer(p, count(p));
        return InteractionResult.SUCCESS;
    }

    /** The slate's been turned over, with its one switch that isn't only for their own game. */
    public record Turned(boolean still) implements CustomPacketPayload {
        public static final Type<Turned> TYPE = new Type<>(DarkTorchMod.id("garden_yard_slate"));
        static final StreamCodec<RegistryFriendlyByteBuf, Turned> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Turned::still, Turned::new);

        @Override
        public Type<Turned> type() {
            return TYPE;
        }
    }

    /** How many of {@link #ALL} a player's children have between them. */
    public record Totals(List<Integer> yours) implements CustomPacketPayload {
        public static final Type<Totals> TYPE = new Type<>(DarkTorchMod.id("garden_yard_totals"));
        static final StreamCodec<RegistryFriendlyByteBuf, Totals> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(16)), Totals::yours, Totals::new);
        public static final List<String> NAMES = List.of("children", "temperaments", "playthings", "parts", "builds", "moves", "tricks", "schools");
        public static final List<Integer> ALL = List.of(12, 5, 11, 32, 7, 3, 53, 8);

        @Override
        public Type<Totals> type() {
            return TYPE;
        }
    }

    static Totals count(ServerPlayer p) {
        List<Life> all = Lives.of(p.level().getServer()).ofOwner(p.getUUID());
        Set<Object> kinds = new HashSet<>(), things = new HashSet<>(), parts = new HashSet<>(), builds = new HashSet<>(), tricks = new HashSet<>(), moves = new HashSet<>();
        for (Life l : all) {
            kinds.add(l.temperament);
            builds.add(l.lean);
            parts.addAll(l.gifts.keySet());
            tricks.addAll(l.tricks);
            for (String s : List.of("slide", "perch", "gate", "pond", "sand", "hide", "climb", "bell", "flowers", "tune", "plate")) if (l.done.contains(s)) things.add(s);
            if (l.done.contains("trick_" + Tricks.HOOP)) things.add("gate");
            if (l.done.contains("cannonball")) moves.add(-3);
            if (l.done.contains("fence_walk") || l.done.contains("long_glide")) moves.add(3);
            if (l.done.contains("piggyback")) moves.add(0);
        }
        // Sitting by a fire isn't a trick.
        tricks.remove("camp_fire");
        // Nor is watering, which is only a knack.
        tricks.remove(Watering.NAME);
        FieldDays.Sheet days = FieldDays.of(p.level().getServer()).sheet(p.getUUID());
        return new Totals(List.of(all.size(), kinds.size(), things.size(), parts.size(), builds.size(), moves.size(), Math.min(Totals.ALL.get(6), tricks.size()), Math.min(School.values().length, days.won()) + (days.mirror() ? 1 : 0)));
    }

    static void payloads(RegisterPayloadHandlersEvent event) {
        var net = event.registrar("1");
        net.playToServer(Turned.TYPE, Turned.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Keeper.of(p).sets(m.still).to(p);
        });
        net.playToClient(Totals.TYPE, Totals.CODEC, (m, c) -> totals.accept(m));
    }

    /** Whether a child has to keep still now, for an owner who wants nobody moving behind them. */
    static boolean holds(YardChild child, @Nullable UUID owner) {
        Player p = owner == null ? null : child.level().getPlayerByUUID(owner);
        return p != null && Keeper.of(p).still() && !Arrival.sees(p, child.position());
    }
}
