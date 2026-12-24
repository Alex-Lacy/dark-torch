package darktorch.endgame;

import darktorch.DarkTorchMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * The Halo of Flame's heat gauge (abyss-relics.md 15.4, AL: "Heat gauge agreed. 1 to 2 minutes (start at 90 seconds),
 * since fire resistance potions exist"). Worn, it keeps fire and lava off you for 90 seconds of being in them; out of
 * the heat it fills again in a minute. The fire aura it used to have belongs to the true halo, the Seraph's Halo.
 */
public final class HeatGauge {
    private HeatGauge() {}

    /** Ticks of heat a full gauge takes, and ticks out of the heat to fill it again. Builder's guesses for Balance. */
    public static final int HEAT_TICKS = 1800, COOL_TICKS = 1200;
    private static final String GAUGE = "darktorch_heat_gauge", SENT = "darktorch_heat_gauge_sent";

    public static float left(ServerPlayer p) {
        return p.getPersistentData().getFloatOr(GAUGE, 1f);
    }

    /** Every tick, for a player wearing the halo or not. */
    public static void tick(ServerPlayer p, boolean wearing) {
        float was = left(p), now = was;
        if (wearing) {
            boolean hot = p.isInLava() || p.isOnFire();
            now = hot ? Math.max(0f, was - 1f / HEAT_TICKS) : Math.min(1f, was + 1f / COOL_TICKS);
            if (now > 0f && p.tickCount % 10 == 0) p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 15, 0, true, false, true));
        } else now = Math.min(1f, was + 1f / COOL_TICKS);
        // Sums of small steps miss the ends by a hair: count those as the ends.
        if (now > 0.9995f) now = 1f;
        else if (now < 0.0005f) now = 0f;
        if (now != was) p.getPersistentData().putFloat(GAUGE, now);
        // Tell the client in steps of a hundredth, and at the ends.
        float sent = p.getPersistentData().getFloatOr(SENT, 1f);
        if (Math.abs(now - sent) >= 0.01f || (now != sent && (now == 0f || now == 1f))) {
            p.getPersistentData().putFloat(SENT, now);
            if (p.connection.hasChannel(Gauge.TYPE)) PacketDistributor.sendToPlayer(p, new Gauge(now));
        }
    }

    /** The gauge, to its wearer. */
    public record Gauge(float left) implements CustomPacketPayload {
        static final Type<Gauge> TYPE = new Type<>(DarkTorchMod.id("heat_gauge"));
        static final StreamCodec<RegistryFriendlyByteBuf, Gauge> CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, Gauge::left, Gauge::new);

        @Override
        public Type<Gauge> type() {
            return TYPE;
        }
    }

    /** The client's copy. */
    public static volatile float client = 1f;

    static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Gauge.TYPE, Gauge.CODEC, (payload, context) -> client = payload.left());
    }

    static boolean wearing(ServerPlayer p) {
        return Worn.has(p, Endgame.HALO_OF_FLAME.get(), EquipmentSlot.HEAD);
    }
}
