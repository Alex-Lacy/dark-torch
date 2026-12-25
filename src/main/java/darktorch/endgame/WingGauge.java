package darktorch.endgame;

import darktorch.DarkTorchMod;
import it.unimi.dsi.fastutil.ints.Int2FloatOpenHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * The Divine Wings' flight gauge (abyss-relics.md 14.3, AL 2026-12-20): 20 seconds of powered flight, drained only
 * while flying under power, refilled only standing on solid ground (empty to full in 15 seconds). Empty, the wings
 * lock open and glide. Shocked stops the wings and neither drains nor refills. Kept as a share of a full gauge.
 */
public final class WingGauge {
    private WingGauge() {}

    /** Starting numbers for Balance. */
    public static final int FLIGHT_TICKS = 20 * 20, REFILL_TICKS = 15 * 20;
    private static final String KEY = "darktorch_wing_gauge", WING_FLIGHT = "darktorch_wing_flight";
    /** How far the gauge moves before watchers are told again. */
    private static final float STEP = 1f / 40;

    /** The client's copy, by entity id: what's left of each player's gauge it has been told of (full when not). */
    public static final Int2FloatOpenHashMap CLIENT = new Int2FloatOpenHashMap();

    static {
        CLIENT.defaultReturnValue(1f);
    }

    public static float left(Player p) {
        return p.getPersistentData().getFloatOr(KEY, 1f);
    }

    /** Sets what's left at once (a Weaver's web takes it all), and says so to whoever can see. */
    public static void set(Player p, float left) {
        float g = Math.clamp(left, 0f, 1f);
        p.getPersistentData().putFloat(KEY, g);
        p.getPersistentData().putFloat(KEY + "_sent", g);
        if (p instanceof ServerPlayer s && s.connection != null && s.connection.hasChannel(Gauge.TYPE)) PacketDistributor.sendToPlayersTrackingEntityAndSelf(s, new Gauge(s.getId(), g));
    }

    /**
     * Divine Wings let you fly, on a gauge (WingGauge); taking them off takes the flight away (unless something
     * else gave it). When the gauge runs dry in the air the wings lock open and you glide down.
     */
    public static void wings(Player player, boolean wearing) {
        wings(player, wearing, player.isCreative() || player.isSpectator());
    }

    /** {@code free}: creative or spectator, flying without the gauge. (Game tests' players always count as creative.) */
    public static void wings(Player player, boolean wearing, boolean free) {
        var abilities = player.getAbilities();
        boolean granted = player.getPersistentData().contains(WING_FLIGHT);
        // The Doorkeeper's light takes the push out of them, and leaves the glide.
        boolean charged = !wearing || free || !player.hasEffect(darktorch.abyss.Tiferet.LIT) && !player.hasEffect(darktorch.abyss.Tiferet.WINDED) && tick((net.minecraft.server.level.ServerPlayer) player, granted && abilities.flying) > 0f;
        if (wearing && charged && !abilities.mayfly) {
            abilities.mayfly = true;
            player.getPersistentData().putBoolean(WING_FLIGHT, true);
            player.onUpdateAbilities();
            if (!granted) player.level().playSound(null, player, net.minecraft.sounds.SoundEvents.ELYTRA_FLYING, net.minecraft.sounds.SoundSource.PLAYERS, 0.4f, 1.6f);
        } else if (wearing && !charged && granted && abilities.mayfly) {
            boolean aloft = abilities.flying && !player.onGround();
            abilities.mayfly = false;
            abilities.flying = false;
            player.onUpdateAbilities();
            if (aloft) player.startFallFlying();
        } else if (!wearing && granted) {
            player.getPersistentData().remove(WING_FLIGHT);
            if (!free) {
                abilities.mayfly = false;
                abilities.flying = false;
                player.onUpdateAbilities();
            }
        }
    }

    /** One server tick of a player wearing the wings. Returns what's left. */
    static float tick(ServerPlayer p, boolean flying) {
        var data = p.getPersistentData();
        float before = data.getFloatOr(KEY, 1f), g = before;
        boolean shocked = p.hasEffect(darktorch.abyss.ChesedStorms.SHOCKED);
        if (flying && !shocked) g = Math.max(0f, g - 1f / FLIGHT_TICKS);
        else if (!flying && !shocked && p.onGround() && !p.isInWater() && !p.onClimbable()) g = Math.min(1f, g + 1f / REFILL_TICKS);
        if (g != before) {
            data.putFloat(KEY, g);
            float sent = data.getFloatOr(KEY + "_sent", 1f);
            if (Math.abs(g - sent) >= STEP || g == 0f || g == 1f) {
                data.putFloat(KEY + "_sent", g);
                // (A game test's player has no client to tell.)
                if (p.connection.hasChannel(Gauge.TYPE)) PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new Gauge(p.getId(), g));
            }
        }
        return g;
    }

    record Gauge(int id, float left) implements CustomPacketPayload {
        static final Type<Gauge> TYPE = new Type<>(DarkTorchMod.id("wing_gauge"));
        static final StreamCodec<RegistryFriendlyByteBuf, Gauge> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Gauge::id, ByteBufCodecs.FLOAT, Gauge::left, Gauge::new);

        @Override
        public Type<Gauge> type() {
            return TYPE;
        }
    }

    static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Gauge.TYPE, Gauge.CODEC, (payload, context) -> CLIENT.put(payload.id(), payload.left()));
    }
}
