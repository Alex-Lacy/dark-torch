package darktorch.relic;

import darktorch.DarkTorchMod;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What the relic panel and keys ask of the server, and what the server shows back. */
public final class RelicNet {
    private RelicNet() {}

    static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String id) {
        return new CustomPacketPayload.Type<>(DarkTorchMod.id(id));
    }

    /** A click on a place in the panel: swaps it with what's on the cursor, or (quick) sends it to the inventory. */
    public record Click(int place, boolean quick) implements CustomPacketPayload {
        static final Type<Click> TYPE = RelicNet.type("relic_click");
        static final StreamCodec<RegistryFriendlyByteBuf, Click> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Click::place, ByteBufCodecs.BOOL, Click::quick, Click::new);

        @Override
        public Type<Click> type() {
            return TYPE;
        }
    }

    /** In creative the cursor belongs to the client, so it says outright what a place now holds. */
    public record Set(int place, ItemStack stack) implements CustomPacketPayload {
        static final Type<Set> TYPE = RelicNet.type("relic_set");
        static final StreamCodec<RegistryFriendlyByteBuf, Set> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Set::place, ItemStack.OPTIONAL_STREAM_CODEC, Set::stack, Set::new);

        @Override
        public Type<Set> type() {
            return TYPE;
        }
    }

    /** Puts on the relic in a slot of the inventory screen. */
    public record Wear(int slot) implements CustomPacketPayload {
        static final Type<Wear> TYPE = RelicNet.type("relic_wear");
        static final StreamCodec<RegistryFriendlyByteBuf, Wear> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Wear::slot, Wear::new);

        @Override
        public Type<Wear> type() {
            return TYPE;
        }
    }

    /** One of the three relic keys. */
    /** Ticks a relic key is held for its second kind of use. */
    public static final int HOLD = 40;

    /** A relic key pressed (0 to 2), or held for two seconds (3 to 5). */
    public record Use(int key) implements CustomPacketPayload {
        static final Type<Use> TYPE = RelicNet.type("relic_use");
        static final StreamCodec<RegistryFriendlyByteBuf, Use> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Use::key, Use::new);

        @Override
        public Type<Use> type() {
            return TYPE;
        }
    }

    /** The unopened chests the Graeae's Eye sees. */
    public record Chests(List<BlockPos> at) implements CustomPacketPayload {
        static final Type<Chests> TYPE = RelicNet.type("relic_chests");
        static final StreamCodec<RegistryFriendlyByteBuf, Chests> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list(256)), Chests::at, Chests::new);

        @Override
        public Type<Chests> type() {
            return TYPE;
        }
    }

    /** A burst to draw: the Caught Star's flare, or the Hourglass's ring. */
    public record Burst(Vec3 at, int kind) implements CustomPacketPayload {
        public static final int STAR = 0, SAND = 1, KING = 2;
        static final Type<Burst> TYPE = RelicNet.type("relic_burst");
        static final StreamCodec<RegistryFriendlyByteBuf, Burst> CODEC = StreamCodec.composite(Vec3.STREAM_CODEC, Burst::at, ByteBufCodecs.VAR_INT, Burst::kind, Burst::new);

        @Override
        public Type<Burst> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static Consumer<List<BlockPos>> chests = l -> {};
    public static Consumer<Burst> burst = b -> {};

    /** Shows a burst to someone and everyone who can see them. */
    static void burst(ServerPlayer from, Vec3 at, int kind) {
        Burst b = new Burst(at, kind);
        for (ServerPlayer p : from.level().players())
            if (p.distanceToSqr(at) < 96 * 96) send(p, b);
    }

    static void send(ServerPlayer p, CustomPacketPayload payload) {
        if (p.connection.hasChannel(payload.type())) PacketDistributor.sendToPlayer(p, payload);
    }

    static void payloads(RegisterPayloadHandlersEvent event) {
        var net = event.registrar("1");
        net.playToServer(Click.TYPE, Click.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) click(p, m);
        });
        net.playToServer(Set.TYPE, Set.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p && open(p, m.place) && p.hasInfiniteMaterials() && (m.stack.isEmpty() || RelicSlot.PLACES.get(m.place).takes(m.stack)))
                Relics.put(p, m.place, m.stack.isEmpty() ? ItemStack.EMPTY : m.stack.copyWithCount(1));
        });
        net.playToServer(Wear.TYPE, Wear.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) wear(p, m.slot);
        });
        net.playToServer(Use.TYPE, Use.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) RelicEvents.use(p, m.key);
        });
        VesselNet.payloads(event);
        Divider.payloads(net);
        SovereignSight.payloads(net);
        MoonFragment.payloads(net);
        RelicShow.payloads(net);
        net.playToClient(Chests.TYPE, Chests.CODEC, (m, c) -> chests.accept(m.at));
        net.playToClient(Burst.TYPE, Burst.CODEC, (m, c) -> burst.accept(m));
    }

    private static boolean open(ServerPlayer p, int place) {
        return Relics.ours() && p.isAlive() && !p.isSpectator() && place >= 0 && place < RelicSlot.PLACES.size();
    }

    private static void click(ServerPlayer p, Click m) {
        if (!open(p, m.place) || p.containerMenu != p.inventoryMenu) return;
        ItemStack on = Relics.places(p).get(m.place), held = p.containerMenu.getCarried();
        // Lit, none of the Whole Armour comes off.
        if (WholeArmour.locked(p) && WholeArmour.piece(on)) return;
        if (m.quick) {
            if (on.isEmpty()) return;
            ItemStack off = on.copy();
            // Nowhere to put it: it stays on.
            if (!p.getInventory().add(off)) return;
            Relics.put(p, m.place, ItemStack.EMPTY);
        } else if (held.isEmpty()) {
            if (on.isEmpty()) return;
            p.containerMenu.setCarried(on.copy());
            Relics.put(p, m.place, ItemStack.EMPTY);
        } else {
            if (!RelicSlot.PLACES.get(m.place).takes(held) || held.getCount() > 1 && !on.isEmpty()) return;
            Relics.put(p, m.place, held.copyWithCount(1));
            p.containerMenu.setCarried(on.isEmpty() ? held.copyWithCount(held.getCount() - 1) : on.copy());
            worn(p);
        }
        p.containerMenu.broadcastChanges();
    }

    private static void wear(ServerPlayer p, int slot) {
        if (!open(p, 0) || p.containerMenu != p.inventoryMenu || slot < 0 || slot >= p.inventoryMenu.slots.size() || WholeArmour.locked(p)) return;
        var from = p.inventoryMenu.getSlot(slot);
        ItemStack stack = from.getItem();
        if (from.container != p.getInventory() || !Relics.wearable(stack) || stack.getCount() != 1) return;
        ItemStack back = Relics.putOn(p, stack.copy());
        if (back == null) return;
        from.set(back.copy());
        worn(p);
        p.containerMenu.broadcastChanges();
    }

    private static void worn(ServerPlayer p) {
        p.level().playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_GOLD.value(), SoundSource.PLAYERS, 0.8f, 1.2f);
    }
}
