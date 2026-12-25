package darktorch.abyss;

import darktorch.DarkTorchMod;
import darktorch.ModConfigs;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

/**
 * Hod's rule: everything there happens twice. A blow that lands does so again eight seconds later, in the same place and as hard, on whoever is
 * standing there by then. A white outline of it swings, and in the last second it can be heard coming. Echoes have no echo.
 */
public final class Echoes {
    private Echoes() {}

    /** How long it takes to come back, and how long before that it's seen and heard coming, in ticks. */
    public static final int LATER = 160, WARNS = 30;
    /** The most that may be waiting, and the most of one player's swings at nothing. */
    private static final int MOST = 200, SWINGS = 3;
    /** How near the place a blow landed is still in its way. */
    private static final double WIDE = 1.15;
    private static final ResourceKey<DamageType> ECHO = ResourceKey.create(Registries.DAMAGE_TYPE, DarkTorchMod.id("echo"));

    /** What a blow will do again: from whom and where, to where, how hard, and when. A swing that hit nothing goes from a player's body to the end of their reach. */
    private record Blow(ServerLevel level, @Nullable UUID by, Vec3 from, Vec3 to, float hard, long at, boolean swing) {}

    /** Something heard, to be heard again from round about. */
    private record Heard(ServerLevel level, Vec3 at, SoundEvent sound, float loud, float pitch, long when) {}

    private static final List<Blow> BLOWS = new ArrayList<>();
    private static final List<Heard> SOUNDS = new ArrayList<>();
    private static boolean echoing;

    static void register(IEventBus gameBus) {
        gameBus.addListener(EventPriority.LOWEST, Echoes::landed);
        gameBus.addListener(EventPriority.LOWEST, Echoes::broke);
        gameBus.addListener(Echoes::tick);
        gameBus.addListener((ServerStoppedEvent e) -> {
            BLOWS.clear();
            SOUNDS.clear();
        });
    }

    private static boolean here(Entity e) {
        return e.level().dimension() == Abyss.LEVEL && AbyssRules.slab(e) == AbyssMap.HOD;
    }

    private static void landed(LivingDamageEvent.Post event) {
        LivingEntity hit = event.getEntity();
        if (echoing || !(hit.level() instanceof ServerLevel level) || !here(hit) || event.getHealthDamage() <= 0 || BLOWS.size() >= MOST) return;
        // A blow is something somebody did: a hit, or a thing thrown that lands. Falling or burning isn't one.
        Entity by = event.getSource().getEntity(), with = event.getSource().getDirectEntity();
        if (!(by instanceof LivingEntity) || with == null || with != by && !(with instanceof Projectile)) return;
        Vec3 to = hit.getBoundingBox().getCenter(), from = with == by ? by.getBoundingBox().getCenter() : to.subtract(with.getDeltaMovement().normalize().scale(2.5));
        BLOWS.add(new Blow(level, by.getUUID(), from, to, event.getHealthDamage(), level.getGameTime() + LATER, false));
    }

    private static void broke(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p) || !here(p) || SOUNDS.size() >= MOST) return;
        BlockState was = event.getState();
        hear(p.level(), Vec3.atCenterOf(event.getPos()), was.getSoundType(p.level(), event.getPos(), p).getBreakSound(), 1, 0.8f);
    }

    /** Every sound is heard twice, and the second time from somewhere else. */
    static void hear(ServerLevel level, Vec3 at, SoundEvent sound, float loud, float pitch) {
        SOUNDS.add(new Heard(level, at, sound, loud, pitch, level.getGameTime() + LATER));
    }

    /** A player swung as hard as they could and hit nothing, or a wall that doesn't give. */
    static void swung(ServerPlayer p) {
        if (!here(p) || p.isSpectator() || !p.isAlive() || BLOWS.size() >= MOST) return;
        long mine = BLOWS.stream().filter(b -> b.swing && p.getUUID().equals(b.by)).count();
        // The client is only believed so far as how often anybody can swing.
        if (mine >= SWINGS || BLOWS.stream().anyMatch(b -> b.swing && p.getUUID().equals(b.by) && b.at - LATER > p.level().getGameTime() - 4)) return;
        Vec3 from = p.getBoundingBox().getCenter(), to = p.getEyePosition().add(p.getLookAngle().scale(p.entityInteractionRange()));
        float hard = (float) (p.getAttributeValue(Attributes.ATTACK_DAMAGE) * ModConfigs.HOD_SWING_ECHO.get());
        BLOWS.add(new Blow(p.level(), p.getUUID(), from, to, hard, p.level().getGameTime() + LATER, true));
        hear(p.level(), from, SoundEvents.PLAYER_ATTACK_SWEEP, 0.7f, 0.8f);
    }

    private static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL || BLOWS.isEmpty() && SOUNDS.isEmpty()) return;
        long now = level.getGameTime();
        for (Heard h : List.copyOf(SOUNDS)) if (h.level != level || h.when <= now) {
            SOUNDS.remove(h);
            if (h.level != level) continue;
            double a = level.getRandom().nextDouble() * Math.PI * 2, r = 6 + level.getRandom().nextDouble() * 8;
            level.playSound(null, h.at.x + Math.cos(a) * r, h.at.y, h.at.z + Math.sin(a) * r, h.sound, SoundSource.AMBIENT, h.loud, h.pitch);
        }
        for (Blow b : List.copyOf(BLOWS)) {
            if (b.level != level || b.at < now) {
                BLOWS.remove(b);
                continue;
            }
            if (b.at - now == WARNS) {
                Shown s = new Shown(b.from, b.to, b.swing && b.hard <= 0);
                for (ServerPlayer p : level.players()) if (p.distanceToSqr(b.to) < 48 * 48 && p.connection.hasChannel(Shown.TYPE)) PacketDistributor.sendToPlayer(p, s);
            }
            if (b.at - now < 20 && (b.at - now) % 5 == 0 && b.at > now) level.playSound(null, b.to.x, b.to.y, b.to.z, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.HOSTILE, b.swing ? 0.35f : 0.6f, 0.7f + (20 - (b.at - now)) * 0.05f);
            if (b.at == now) {
                BLOWS.remove(b);
                land(level, b);
            }
        }
    }

    /** Shows everybody near the white outline of a blow that's about to land again, for what keeps count of its own. */
    public static void show(ServerLevel level, Vec3 from, Vec3 to) {
        Shown s = new Shown(from, to, false);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(to) < 48 * 48 && p.connection.hasChannel(Shown.TYPE)) PacketDistributor.sendToPlayer(p, s);
    }

    private static void land(ServerLevel level, Blow b) {
        level.playSound(null, b.to.x, b.to.y, b.to.z, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, b.swing ? 0.5f : 1, 0.6f);
        if (b.hard <= 0) return;
        Entity by = b.by == null ? null : level.getEntity(b.by);
        DamageSource source = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ECHO), null, by, b.to);
        AABB round = b.swing ? new AABB(b.from, b.to).inflate(0.6) : new AABB(b.to, b.to).inflate(WIDE, 1.3, WIDE);
        echoing = true;
        try {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, round, LivingEntity::isAlive)) {
                AABB box = e.getBoundingBox().inflate(b.swing ? 0.25 : 0);
                if (b.swing && !box.contains(b.from) && box.clip(b.from, b.to).isEmpty()) continue;
                // A swing at nothing can cost whoever swung it, but not their last half heart.
                float hard = b.swing && e == by ? Math.min(b.hard, e.getHealth() - 1) : b.hard;
                if (hard <= 0) continue;
                // It neither waits for the half second of safety after a hit nor gives one.
                int safe = e.getInvulnerableTime();
                e.hurtServer(level, source, hard);
                e.setInvulnerableTime(safe);
            }
        } finally {
            echoing = false;
        }
    }

    /** Tells the server a full swing hit nothing. */
    public record Swung() implements CustomPacketPayload {
        public static final Type<Swung> TYPE = new Type<>(DarkTorchMod.id("swung"));
        static final StreamCodec<RegistryFriendlyByteBuf, Swung> CODEC = StreamCodec.unit(new Swung());

        @Override
        public Type<Swung> type() {
            return TYPE;
        }
    }

    /** An echo that's about to land, to be drawn. */
    public record Shown(Vec3 from, Vec3 to, boolean faint) implements CustomPacketPayload {
        static final Type<Shown> TYPE = new Type<>(DarkTorchMod.id("echo"));
        static final StreamCodec<RegistryFriendlyByteBuf, Shown> CODEC = StreamCodec.composite(Vec3.STREAM_CODEC, Shown::from, Vec3.STREAM_CODEC, Shown::to, ByteBufCodecs.BOOL, Shown::faint, Shown::new);

        @Override
        public Type<Shown> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static java.util.function.Consumer<Shown> shown = s -> {};

    /** For the tests: how many blows are on their way back. */
    public static int waiting() {
        return BLOWS.size();
    }
}
