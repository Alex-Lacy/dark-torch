package darktorch.companion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Tables;
import darktorch.relic.RelicRegister;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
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
 * How the Eleventh is found. There is one in a world, and until somebody has it, its jar may stand on any table the Abyss
 * made, on any floor (see Tables). A table is tried once, when somebody first comes by, and mostly there is nothing on it.
 * What is in the jar can be heard knocking from close by, and that is all that is said about it. A jar everybody went past
 * is gone again after a while, so that it can turn up elsewhere. If the relic is ever destroyed or lost, tables nobody has
 * been to may hold it again, and somebody new hatches from it, who can do what the last one could.
 */
final class Knocking extends SavedData {
    /** How far off it can be heard, and how near somebody has to be for a table to be tried: well before they could see it. */
    static final double CARRIES = 20;
    private static final double SETS_DOWN = 72, LEFT_BEHIND = 110;
    private static final int WAITS = 6000;

    /** Where it stands, waiting to be taken. */
    private Tables.@Nullable Place standing;
    /** When somebody was last near it. */
    private long passed;
    /** Who was in the relic that was lost, whose skills come back when it is found again. */
    private Companion.@Nullable Vessel lost;

    static final Codec<Knocking> CODEC = RecordCodecBuilder.create(i -> i.group(
            Tables.Place.CODEC.optionalFieldOf("on").forGetter(k -> Optional.ofNullable(k.standing)),
            Companion.Vessel.CODEC.optionalFieldOf("lost").forGetter(k -> Optional.ofNullable(k.lost))).apply(i, (standing, lost) -> {
        Knocking k = new Knocking();
        k.standing = standing.orElse(null);
        k.lost = lost.orElse(null);
        return k;
    }));
    private static final SavedDataType<Knocking> TYPE = new SavedDataType<>(DarkTorchMod.id("eleventh_knocking"), Knocking::new, CODEC);

    private static Knocking of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    /** When each player is next to hear something, or to come by a table. */
    private static final Map<UUID, Long> NEXT = new HashMap<>();

    static void register(IEventBus bus) {
        bus.addListener(Knocking::tick);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> NEXT.remove(e.getEntity().getUUID()));
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> NEXT.remove(e.getEntity().getUUID()));
    }

    /** Somebody took the vessel from here, wherever anyone else who hears it may be. */
    static void emptied(ServerLevel level, BlockPos at) {
        Knocking k = of(level.getServer());
        if (level.dimension() == Abyss.LEVEL && k.standing != null && at.equals(k.standing.at())) k.taken();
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
        if (now < NEXT.getOrDefault(p.getUUID(), 0L)) return;
        NEXT.put(p.getUUID(), now + 20);
        Vec3 from = p.getEyePosition();
        if (standing == null) {
            comesBy(level, from);
            return;
        }
        BlockPos at = standing.at();
        if (level.isLoaded(at) && !level.getBlockState(at).is(Companion.BLOCK.get())) {
            taken();
            return;
        }
        double far = Math.sqrt(Vec3.atCenterOf(at).distanceToSqr(from));
        if (far < LEFT_BEHIND || passed == 0 || passed > now) passed = now;
        else if (now - passed > WAITS) goesAgain(level);
        if (far > CARRIES) return;
        // From every second and a half beside it to every five at the edge of hearing.
        NEXT.put(p.getUUID(), now + 30 + (long) (70 * far / CARRIES));
        knock(level, p, Vec3.atCenterOf(at), far);
    }

    /** Somebody is here. Every table round them that nobody has been to is tried, unless the jar is somewhere already. */
    void comesBy(ServerLevel level, Vec3 from) {
        if (standing != null || RelicRegister.of(level).isOut(Companion.ITEM.get())) return;
        for (Tables.Place t : Tables.take(level, from, SETS_DOWN, t -> true)) if (level.getRandom().nextInt(Math.max(1, t.oneIn())) == 0 && serve(level, t)) return;
    }

    /** Sets it down on this table, if it can stand there and there is still one to be found. */
    boolean serve(ServerLevel level, Tables.Place table) {
        BlockPos at = table.at();
        if (standing != null || !level.isLoaded(at)) return false;
        // A candle or some ash gives way to it. If somebody has built here since, or broken the table, it isn't here.
        var there = level.getBlockState(at);
        if (level.getBlockState(at.below()).isAir() || !there.isAir() && !there.is(Blocks.CANDLE) && !there.is(Blocks.FLOWER_POT) && !there.is(AbyssBlocks.PALE_ASH.get())) return false;
        if (!RelicRegister.of(level).claim(Companion.ITEM.get())) return false;
        level.setBlockAndUpdate(at, Companion.BLOCK.get().defaultBlockState());
        standing = table;
        passed = level.getGameTime();
        setDirty();
        return true;
    }

    /** Everybody went past it. This table may be tried again, like any nobody has been to. */
    void goesAgain(ServerLevel level) {
        Tables.Place table = standing;
        if (table == null) return;
        // Before the block goes, so that it doesn't count as somebody taking it.
        taken();
        var chunk = level.getChunkAt(table.at());
        if (!level.getBlockState(table.at()).is(Companion.BLOCK.get())) return;
        level.removeBlock(table.at(), false);
        Tables.add(chunk, table);
        RelicRegister.of(level).lost(Companion.ITEM.get());
    }

    /** Wherever it stands waiting, it's taken away. */
    static void takeUp(MinecraftServer server) {
        ServerLevel level = server.getLevel(Abyss.LEVEL);
        if (level != null) of(server).goesAgain(level);
    }

    /** Only they hear it. */
    private static void knock(ServerLevel level, ServerPlayer p, Vec3 at, double far) {
        // Further off than a sound like this would carry by itself, it comes from a little nearer, and fainter.
        Vec3 from = p.getEyePosition(), heard = far < 12 ? at : from.add(at.subtract(from).scale(10 / far));
        float loud = far < 12 ? 1 : 0.5f;
        p.connection.send(new ClientboundSoundPacket(Holder.direct(Companion.sound(Companion.Voice.KNOCK)), SoundSource.NEUTRAL, heard.x, heard.y, heard.z, loud, 0.95f + level.getRandom().nextFloat() * 0.1f, level.getRandom().nextLong()));
        if (level.getBlockState(BlockPos.containing(at)).is(Companion.BLOCK.get()))
            level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 0.2, at.z, 3, 0.1, 0.05, 0.1, 0.02);
    }
}
