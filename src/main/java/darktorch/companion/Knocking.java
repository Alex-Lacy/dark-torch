package darktorch.companion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.LongTable;
import darktorch.relic.RelicRegister;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * How the Eleventh is found (provisional). There is one in a world. While it hasn't been found, whoever is on the first
 * floor of the Abyss hears knocking from the nearest of the long tables: ten chairs, and room for an eleventh. The first
 * to come near one finds the sealed vessel standing there, and from then on nothing knocks from any other. If it is ever
 * destroyed or lost, it knocks again from another table, and somebody new hatches from it, who can do what
 * the last one could.
 */
final class Knocking extends SavedData {
    static final double CARRIES = 400;
    private static final double SETS_DOWN = 72;

    /** Tables it has stood on, or can't stand on any more. */
    private final Set<Long> used = new HashSet<>();
    /** Where it stands, waiting to be taken. */
    private @Nullable BlockPos standing;
    /** Who was in the relic that was lost, whose skills come back when it is found again. */
    private Companion.@Nullable Vessel lost;

    static final Codec<Knocking> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.LONG.listOf().optionalFieldOf("served", List.of()).forGetter(k -> List.copyOf(k.used)),
            BlockPos.CODEC.optionalFieldOf("standing").forGetter(k -> Optional.ofNullable(k.standing)),
            Companion.Vessel.CODEC.optionalFieldOf("lost").forGetter(k -> Optional.ofNullable(k.lost))).apply(i, (used, standing, lost) -> {
        Knocking k = new Knocking();
        k.used.addAll(used);
        k.standing = standing.orElse(null);
        k.lost = lost.orElse(null);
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

    /** Somebody took the vessel from here, wherever anyone else who hears it may be. */
    static void emptied(ServerLevel level, BlockPos at) {
        Knocking k = of(level.getServer());
        if (level.dimension() == Abyss.LEVEL && at.equals(k.standing)) k.taken();
    }

    void taken() {
        standing = null;
        setDirty();
    }

    /** The relic is gone from the world. The register has let go of it already; this keeps who was in it. */
    static void lost(MinecraftServer server, ItemStack relic) {
        Companion.Vessel who = relic.get(Companion.VESSEL.get());
        // One that was found again and never put on still has the last one's skills to come.
        if (who != null) of(server).loses(who);
    }

    void loses(Companion.@Nullable Vessel who) {
        lost = who;
        setDirty();
    }

    /** Whose skills whoever hatches next is to have: the one that was lost, or null. */
    static Companion.@Nullable Vessel returning(MinecraftServer server) {
        return of(server).returns();
    }

    Companion.@Nullable Vessel returns() {
        Companion.Vessel who = lost;
        if (who != null) loses(null);
        return who;
    }

    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 0 || p.level().dimension() != Abyss.LEVEL || p.isSpectator() || !p.isAlive()) return;
        of(p.level().getServer()).listen(p.level(), p);
    }

    private void listen(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        Ear ear = EARS.computeIfAbsent(p.getUUID(), id -> new Ear());
        if (now < ear.next) return;
        Vec3 from = p.getEyePosition();
        ear.place = from(level, from, ear.place);
        if (ear.place == null) {
            ear.next = now + 100;
            return;
        }
        double far = Math.sqrt(Vec3.atCenterOf(ear.place).distanceToSqr(from));
        if (far < SETS_DOWN && standing == null && !serve(level, ear.place)) return;
        // From every second and a half beside it to every ten at the edge of hearing.
        ear.next = now + 30 + (long) (170 * Math.min(1, far / CARRIES));
        knock(level, p, Vec3.atCenterOf(ear.place), far);
        if (!ear.told) {
            ear.told = true;
            p.sendSystemMessage(Component.translatable("message.darktorch.eleventh.knocking"), true);
        }
    }

    /** Where the knocking comes from for somebody here, or null if there is none to be heard. {@code before} is where it came from the last time. */
    private @Nullable BlockPos from(ServerLevel level, Vec3 ear, @Nullable BlockPos before) {
        if (standing != null) {
            if (level.isLoaded(standing) && !level.getBlockState(standing).is(Companion.BLOCK.get())) taken();
            else return near(ear, standing) ? standing : null;
        }
        if (RelicRegister.of(level).isOut(Companion.ITEM.get())) return null;
        return before != null && !used.contains(before.asLong()) && near(ear, before) ? before : LongTable.nearest(level, ear, CARRIES, at -> !used.contains(at.asLong()));
    }

    private static boolean near(Vec3 ear, BlockPos at) {
        return Vec3.atCenterOf(at).distanceToSqr(ear) < CARRIES * CARRIES;
    }

    /** Sets it down at this table, if it can stand there and there is still one to be found. */
    boolean serve(ServerLevel level, BlockPos at) {
        if (standing != null || !level.isLoaded(at) || !used.add(at.asLong())) return false;
        setDirty();
        // A candle or some ash gives way to it. If somebody has built here since, or broken the table, it knocks from another.
        var there = level.getBlockState(at);
        if (level.getBlockState(at.below()).isAir() || !there.isAir() && !there.is(Blocks.CANDLE) && !there.is(Blocks.FLOWER_POT) && !there.is(AbyssBlocks.PALE_ASH.get())) return false;
        if (!RelicRegister.of(level).claim(Companion.ITEM.get())) return false;
        level.setBlockAndUpdate(at, Companion.BLOCK.get().defaultBlockState());
        standing = at.immutable();
        return true;
    }

    /** Only they hear it. Far off it comes from nearer than it is, the right way but faint, or it wouldn't carry at all. */
    private static void knock(ServerLevel level, ServerPlayer p, Vec3 at, double far) {
        Vec3 from = p.getEyePosition(), heard = far < 12 ? at : from.add(at.subtract(from).scale(5 / far));
        float loud = far < 12 ? 1 : (float) (0.9 - 0.65 * Math.min(1, far / CARRIES));
        p.connection.send(new ClientboundSoundPacket(Holder.direct(Companion.sound(Companion.Voice.KNOCK)), SoundSource.NEUTRAL, heard.x, heard.y, heard.z, loud, 0.95f + level.getRandom().nextFloat() * 0.1f, level.getRandom().nextLong()));
        if (far < 48 && level.getBlockState(BlockPos.containing(at)).is(Companion.BLOCK.get()))
            level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 0.2, at.z, 3, 0.1, 0.05, 0.1, 0.02);
    }
}
