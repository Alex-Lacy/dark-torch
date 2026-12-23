package darktorch.companion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.LongTable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * How the Eleventh is found (provisional). On the first floor of the Abyss, whoever has never had one hears knocking
 * from the nearest of the long tables: ten chairs, and a sealed vessel standing where the eleventh would be. The
 * knocking comes from the way the table lies, louder and quicker the nearer it is, so it can be followed by ear, or by
 * the arrow beside its caption.
 */
final class Knocking extends SavedData {
    static final double CARRIES = 400;
    private static final double SETS_DOWN = 72;

    private final Set<UUID> met = new HashSet<>();
    /** Tables that have already had a vessel on them. */
    private final Set<Long> served = new HashSet<>();

    private static final Codec<Knocking> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.listOf().fieldOf("met").forGetter(k -> List.copyOf(k.met)),
            Codec.LONG.listOf().fieldOf("served").forGetter(k -> List.copyOf(k.served))).apply(i, (met, served) -> {
        Knocking k = new Knocking();
        k.met.addAll(met);
        k.served.addAll(served);
        return k;
    }));
    private static final SavedDataType<Knocking> TYPE = new SavedDataType<>(DarkTorchMod.id("eleventh_knocking"), Knocking::new, CODEC);

    private static Knocking of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    /** Which table each player hears, and when the next knock is due. */
    private static final class Ear {
        BlockPos place;
        long next;
        boolean told;
    }

    private static final Map<UUID, Ear> EARS = new HashMap<>();

    static void register(IEventBus bus) {
        bus.addListener(Knocking::tick);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> EARS.remove(e.getEntity().getUUID()));
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> EARS.remove(e.getEntity().getUUID()));
    }

    /** This player has one now, or has had. Nothing knocks for them again. */
    static void met(ServerPlayer p) {
        Knocking k = of(p.level().getServer());
        if (k.met.add(p.getUUID())) k.setDirty();
        EARS.remove(p.getUUID());
    }

    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 0 || p.level().dimension() != Abyss.LEVEL || p.isSpectator() || !p.isAlive()) return;
        Knocking k = of(p.level().getServer());
        if (!k.met.contains(p.getUUID())) k.listen(p.level(), p);
    }

    private void listen(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        Ear ear = EARS.computeIfAbsent(p.getUUID(), id -> new Ear());
        // With one in the pack there's nothing left out there to listen for.
        if (now < ear.next || p.getInventory().hasAnyMatching(s -> s.is(Companion.ITEM.get()))) return;
        Vec3 from = p.getEyePosition();
        if (ear.place == null || Vec3.atCenterOf(ear.place).distanceToSqr(from) > CARRIES * CARRIES || taken(level, ear.place)) {
            ear.place = LongTable.nearest(level, from, CARRIES, at -> !taken(level, at));
            if (ear.place == null) {
                ear.next = now + 100;
                return;
            }
        }
        double far = Math.sqrt(Vec3.atCenterOf(ear.place).distanceToSqr(from));
        if (far < SETS_DOWN) serve(level, ear.place);
        // From every second and a half beside it to every ten at the edge of hearing.
        ear.next = now + 30 + (long) (170 * Math.min(1, far / CARRIES));
        knock(level, p, Vec3.atCenterOf(ear.place), far);
        if (!ear.told) {
            ear.told = true;
            p.sendSystemMessage(Component.translatable("message.darktorch.eleventh.knocking"), true);
        }
    }

    private boolean taken(ServerLevel level, BlockPos at) {
        return served.contains(at.asLong()) && level.isLoaded(at) && !level.getBlockState(at).is(Companion.BLOCK.get());
    }

    private void serve(ServerLevel level, BlockPos at) {
        if (!level.isLoaded(at) || !served.add(at.asLong())) return;
        level.setBlockAndUpdate(at, Companion.BLOCK.get().defaultBlockState());
        setDirty();
    }

    /** Only they hear it. Far off it comes from nearer than it is, the right way but faint, or it wouldn't carry at all. */
    private static void knock(ServerLevel level, ServerPlayer p, Vec3 at, double far) {
        Vec3 from = p.getEyePosition(), heard = far < 12 ? at : from.add(at.subtract(from).scale(5 / far));
        float loud = far < 12 ? 1 : (float) (0.9 - 0.65 * Math.min(1, far / CARRIES));
        p.connection.send(new ClientboundSoundPacket(Holder.direct(Companion.sound(Companion.Voice.KNOCK)), SoundSource.NEUTRAL, heard.x, heard.y, heard.z, loud, 0.95f + level.getRandom().nextFloat() * 0.1f, level.getRandom().nextLong()));
        if (far < 48 && level.getBlockState(BlockPos.containing(at)).is(Companion.BLOCK.get()))
            level.sendParticles(new DustParticleOptions(0xFFE9A8, 0.7f), at.x, at.y + 0.3, at.z, 5, 0.15, 0.1, 0.15, 0.02);
    }

    /** For the game tests. */
    static boolean hasMet(ServerPlayer p) {
        return of(p.level().getServer()).met.contains(p.getUUID());
    }
}
