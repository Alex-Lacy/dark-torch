package darktorch.relic;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Followed Steps (relics/round-2026-12-28-a.md section 2; the wording AL has not yet read). Worn on the feet. Each step on solid
 * ground leaves a pale footprint for 10 minutes, and a second, larger pair is left a block to the right (to the left against a
 * wall), in step, on the air if need be. Walking within a block of your own prints over 30 seconds old you are 30% quicker and
 * unheard. Brought below 3 hearts by a blow you live through, you are carried for 8 seconds: your own prints stop, the larger pair
 * goes on alone in your line, and you can't be slowed or knocked back, and are 30% quicker. Not again for 3 minutes, nor until you
 * have been above 3 hearts. While the Watcher follows you, the second pair shows only when you are carried. Mobs don't follow it.
 */
public final class FollowedSteps {
    private FollowedSteps() {}

    public static final double STEP = 0.8, SIDE = 1, NEAR = 1, QUICK = 0.3;
    public static final int LASTS = 20 * 60 * 10, OLD = 20 * 30, CARRIED = 20 * 8, REST = 20 * 60 * 3, MOST = 6000;
    public static final float LOW = 6;
    private static final Identifier SPEED = darktorch.DarkTorchMod.id("followed_steps"), STEADY = darktorch.DarkTorchMod.id("followed_steps_carried");

    /** A print, where and when. */
    record Print(double x, double y, double z, long at) {}

    static final class Trail {
        final ArrayDeque<Print> mine = new ArrayDeque<>();
        Vec3 last;
        long carried = Long.MIN_VALUE / 2, rests = Long.MIN_VALUE / 2;
        boolean armed = true, quick, hushed, left;
    }

    private static final Map<UUID, Trail> TRAILS = new HashMap<>();

    /** A print to draw: OWN, the larger pair BESIDE, or the larger pair alone, CARRYING. */
    public static final int OWN = 0, BESIDE = 1, CARRYING = 2;

    public record Step(Vec3 at, float yaw, int kind, boolean left) implements CustomPacketPayload {
        public static final Type<Step> TYPE = new Type<>(darktorch.DarkTorchMod.id("followed_step"));
        static final StreamCodec<RegistryFriendlyByteBuf, Step> CODEC = StreamCodec.composite(Vec3.STREAM_CODEC, Step::at, ByteBufCodecs.FLOAT, Step::yaw, ByteBufCodecs.VAR_INT, Step::kind, ByteBufCodecs.BOOL, Step::left, Step::new);

        @Override
        public Type<Step> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static Consumer<Step> seen = s -> {};

    static void payloads(net.neoforged.neoforge.network.registration.PayloadRegistrar net) {
        net.playToClient(Step.TYPE, Step.CODEC, (m, c) -> seen.accept(m));
    }

    static boolean wears(Player p) {
        return Relics.isWorn(p, Relics.FOLLOWED_STEPS.get());
    }

    public static boolean carried(Entity e) {
        Trail t = e instanceof Player p ? TRAILS.get(p.getUUID()) : null;
        return t != null && e.level().getGameTime() < t.carried;
    }

    public static boolean quick(Player p) {
        Trail t = TRAILS.get(p.getUUID());
        return t != null && t.quick;
    }

    /** Every tick, for everyone. */
    static void tick(ServerPlayer p) {
        Trail t = TRAILS.get(p.getUUID());
        if (!wears(p)) {
            if (t != null) {
                off(p, t);
                TRAILS.remove(p.getUUID());
            }
            return;
        }
        if (t == null) TRAILS.put(p.getUUID(), t = new Trail());
        ServerLevel level = p.level();
        long now = level.getGameTime();
        boolean carried = now < t.carried;
        if (p.getHealth() >= LOW) t.armed = true;
        while (!t.mine.isEmpty() && (now - t.mine.peekFirst().at > LASTS || t.mine.size() > MOST)) t.mine.removeFirst();
        if (p.tickCount % 5 == 0) t.quick = !carried && onOld(t, p.position(), now);
        Rings.set(p, Attributes.MOVEMENT_SPEED, SPEED, t.quick || carried ? QUICK : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        Rings.set(p, Attributes.KNOCKBACK_RESISTANCE, STEADY, carried ? 1 : 0, AttributeModifier.Operation.ADD_VALUE);
        if (t.quick != t.hushed) {
            p.setSilent(t.quick);
            t.hushed = t.quick;
        }
        boolean walks = p.onGround() && !p.isSwimming() && !p.isInWater() && !p.isPassenger() && !p.isFallFlying() && !p.getAbilities().flying && !p.isSpectator();
        if (t.last == null || !walks && !carried) {
            t.last = p.position();
            return;
        }
        Vec3 went = p.position().subtract(t.last);
        Vec3 flat = new Vec3(went.x, 0, went.z);
        if (flat.length() < STEP) return;
        t.last = p.position();
        t.left = !t.left;
        Vec3 way = flat.normalize(), right = new Vec3(-way.z, 0, way.x);
        float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
        if (!carried) {
            if (!walks) return;
            t.mine.addLast(new Print(p.getX(), p.getY(), p.getZ(), now));
            show(level, p, new Step(p.position(), yaw, OWN, t.left));
            if (darktorch.fight.Watcher.follows(level, p)) return;
            Vec3 side = p.position().add(right.scale(SIDE));
            if (!level.getBlockState(BlockPos.containing(side.x, p.getY() + 0.2, side.z)).getCollisionShape(level, BlockPos.containing(side.x, p.getY() + 0.2, side.z)).isEmpty()) side = p.position().subtract(right.scale(SIDE));
            show(level, p, new Step(side, yaw, BESIDE, t.left));
        } else show(level, p, new Step(p.position(), yaw, CARRYING, t.left));
    }

    private static boolean onOld(Trail t, Vec3 at, long now) {
        for (Print q : t.mine) {
            if (now - q.at <= OLD) break;
            double dx = q.x - at.x, dz = q.z - at.z;
            if (dx * dx + dz * dz <= NEAR * NEAR && Math.abs(q.y - at.y) < 1.5) return true;
        }
        return false;
    }

    /** Every player near sees them. */
    private static void show(ServerLevel level, ServerPlayer p, Step s) {
        for (ServerPlayer o : level.players()) if (o.distanceToSqr(p) < 96 * 96) RelicNet.send(o, s);
    }

    private static void off(ServerPlayer p, Trail t) {
        Rings.set(p, Attributes.MOVEMENT_SPEED, SPEED, 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        Rings.set(p, Attributes.KNOCKBACK_RESISTANCE, STEADY, 0, AttributeModifier.Operation.ADD_VALUE);
        if (t.hushed) p.setSilent(false);
    }

    /** Brought low by a blow and living: carried. */
    static void struck(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.isAlive() || p.getHealth() >= LOW || !wears(p)) return;
        carry(p);
    }

    public static boolean carry(ServerPlayer p) {
        Trail t = TRAILS.computeIfAbsent(p.getUUID(), u -> new Trail());
        long now = p.level().getGameTime();
        if (!t.armed || now < t.rests) return false;
        t.carried = now + CARRIED;
        t.rests = now + REST;
        t.armed = false;
        p.removeEffect(MobEffects.SLOWNESS);
        return true;
    }

    /** Carried, nothing slows them. */
    static void unslowed(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable event) {
        if (carried(event.getEntity()) && event.getEffectInstance().getEffect().is(MobEffects.SLOWNESS))
            event.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    /** For tests: a tick, with its every-few-ticks checks due. */
    public static void tickForTest(ServerPlayer p) {
        p.tickCount = 0;
        tick(p);
    }

    /** For tests: how many of their own prints are kept. */
    public static int prints(Player p) {
        Trail t = TRAILS.get(p.getUUID());
        return t == null ? 0 : t.mine.size();
    }

    /** For tests: as if they'd walked here so long ago. */
    public static void walked(Player p, Vec3 at, long ago) {
        TRAILS.computeIfAbsent(p.getUUID(), u -> new Trail()).mine.addFirst(new Print(at.x, at.y, at.z, p.level().getGameTime() - ago));
    }

    static void forgetWorld() {
        TRAILS.clear();
    }
}
