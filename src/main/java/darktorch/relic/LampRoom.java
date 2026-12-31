package darktorch.relic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The Lamp's room (abyss-relics.md 27.3, with AL's notes of 24 December): one room in its own small dimension,
 * darktorch:lamp, 64 blocks each way, with walls that cannot be broken. There is only ever one lamp, so there is one
 * room, and it stays as it was left even when the lamp is lost and found again by someone else.
 *
 * <p>Going in: rub the lamp (use it), or use it where it stands, and keep still and unhurt for 3 seconds. Whoever rubs
 * it goes in, and the lamp is left standing (or lying) where they stood. Coming out: use the lamp's twin in the middle
 * of the room, and you come out beside wherever the lamp is now. Whoever holds the lamp while others are inside can rub
 * it to turn them all out at their feet. If the lamp is lost (to the void, to fire, to despawning), everyone inside is
 * turned out at their own spawn.
 *
 * <p>The room keeps running (crops, furnaces, machines) while someone is inside or the lamp's last-seen place is loaded.
 * No relic of Briah or above can stay inside: each time someone leaves, any such relic not carried by a player is pushed
 * out with them.
 *
 * <p>PROVISIONAL, not yet confirmed by AL or Balance: 3 seconds, the room's height, its light. Not built: growth inside
 * following Dominion's growth lock (needs AL's OK for Dominion), and tracking the lamp while a mob carries it (its last
 * sighting stands instead).
 */
public final class LampRoom {
    private LampRoom() {}

    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, DarkTorchMod.id("lamp"));
    /** The room's inside is x and z from LOW to HIGH, and y from FLOOR + 1 to CEILING - 1. */
    public static final int LOW = 1, HIGH = 64, FLOOR = 64, CEILING = 129;
    /** The twin stands in the middle of the floor. */
    public static final BlockPos TWIN = new BlockPos(32, FLOOR + 1, 32);
    /** How long you keep still to go in. */
    public static final int ENTER_TICKS = 60;

    /** For the game tests, whose server has no lamp dimension: the room is built in this level instead, at the same place. */
    public static ServerLevel standIn;

    /** The level the room is in, or null if there is none. */
    public static ServerLevel room(MinecraftServer server) {
        return standIn != null ? standIn : server.getLevel(LEVEL);
    }

    private static final AABB INSIDE = new AABB(LOW - 1, FLOOR, LOW - 1, HIGH + 2, CEILING + 1, HIGH + 2);

    static final TicketController TICKETS = new TicketController(DarkTorchMod.id("lamp"));
    private static final BlockPos OWNER = BlockPos.ZERO;
    private static Boolean forced;

    static void tickets(RegisterTicketControllersEvent event) {
        event.register(TICKETS);
    }

    // ---- What the world remembers ----

    static final class State extends SavedData {
        static final Codec<State> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.BOOL.fieldOf("built").forGetter(s -> s.built),
                Codec.STRING.fieldOf("dimension").forGetter(s -> s.dimension),
                Codec.LONG.fieldOf("pos").forGetter(s -> s.pos)).apply(i, State::new));
        static final SavedDataType<State> TYPE = new SavedDataType<>(DarkTorchMod.id("lamp"), () -> new State(false, "", 0L), CODEC);

        boolean built;
        /** Where the lamp was last seen; an empty dimension when it is lost. */
        String dimension;
        long pos;

        State(boolean built, String dimension, long pos) {
            this.built = built;
            this.dimension = dimension;
            this.pos = pos;
        }
    }

    static State state(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(State.TYPE);
    }

    /** The lamp was seen here: in someone's pack, lying, or standing. */
    public static void seen(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel sl) || level.dimension() == LEVEL || level == standIn && INSIDE.contains(Vec3.atCenterOf(pos))) return;
        State s = state(sl.getServer());
        String dim = level.dimension().identifier().toString();
        long at = pos.asLong();
        if (at == s.pos && dim.equals(s.dimension)) return;
        s.dimension = dim;
        s.pos = at;
        s.setDirty();
    }

    /** Where the lamp was last seen, or null if it is lost. */
    public static Where where(MinecraftServer server) {
        State s = state(server);
        if (s.dimension.isEmpty()) return null;
        Identifier id = Identifier.tryParse(s.dimension);
        ServerLevel level = id == null ? null : server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
        return level == null ? null : new Where(level, BlockPos.of(s.pos));
    }

    public record Where(ServerLevel level, BlockPos pos) {}

    /** The lamp is gone from the world: everyone inside comes out at their own spawn. */
    static void lost(MinecraftServer server) {
        if (server == null) return;
        State s = state(server);
        s.dimension = "";
        s.setDirty();
        for (ServerPlayer p : inside(server)) leave(p);
    }

    public static List<ServerPlayer> inside(MinecraftServer server) {
        ServerLevel room = room(server);
        return room == null ? List.of() : room.players().stream().filter(LampRoom::isInside).toList();
    }

    public static boolean isInside(Player p) {
        if (p.level().dimension() == LEVEL) return true;
        return standIn != null && p.level() == standIn && INSIDE.contains(p.position());
    }

    // ---- Going in ----

    /** Who is waiting to go in: where they stood, how long they've kept still, and the standing lamp they used, if any. */
    private record Waiting(Vec3 at, int since, BlockPos stand) {}

    private static final Map<UUID, Waiting> WAITING = new HashMap<>();

    /** Starts the 3 seconds of keeping still. The stand is the placed lamp used, or null if it was rubbed in the hand. */
    static void begin(ServerPlayer p, BlockPos stand) {
        if (isInside(p) || WAITING.containsKey(p.getUUID())) return;
        WAITING.put(p.getUUID(), new Waiting(p.position(), p.tickCount, stand));
        p.sendOverlayMessage(Component.translatable("message.darktorch.lamp.still"));
        p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.6f, 1.6f);
    }

    public static boolean waiting(Player p) {
        return WAITING.containsKey(p.getUUID());
    }

    static void tick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 20 == 0) keep(event.getServer());
    }

    /** Each tick of someone waiting to go in: moved or hurt, it's broken; 3 seconds still, they go in. */
    static void step(ServerPlayer p) {
        Waiting w = WAITING.get(p.getUUID());
        if (w == null) return;
        if (p.position().distanceToSqr(w.at) > 0.01 || p.hurtTime > 0 || isInside(p)) {
            WAITING.remove(p.getUUID());
            p.sendOverlayMessage(Component.translatable("message.darktorch.lamp.broken"));
            return;
        }
        int held = p.tickCount - w.since;
        if (held % 5 == 0) {
            Vec3 spout = w.stand != null ? Vec3.atCenterOf(w.stand) : p.position().add(p.getLookAngle().scale(0.6)).add(0, 1.1, 0);
            p.level().sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, p.getX(), p.getY() + 1, p.getZ(), 4, 0.4, 0.5, 0.4, 0);
            p.level().sendParticles(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME, spout.x, spout.y, spout.z, 1, 0.05, 0.05, 0.05, 0);
        }
        if (held < ENTER_TICKS) return;
        WAITING.remove(p.getUUID());
        if (w.stand != null ? p.level().getBlockState(w.stand).is(Relics.LAMP_BLOCK.get()) : setDown(p)) enter(p);
    }

    /** The lamp rubbed in the hand: it's left standing where the player stood if it can stand there, or lying there. */
    private static boolean setDown(ServerPlayer p) {
        ItemStack lamp = ItemStack.EMPTY;
        for (ItemStack s : p.getInventory()) if (s.is(Relics.LAMP.get())) lamp = s;
        if (lamp.isEmpty()) return false;
        lamp.shrink(1);
        ServerLevel level = p.level();
        BlockPos at = p.blockPosition();
        if (level.getBlockState(at).canBeReplaced() && level.getBlockState(at.below()).isFaceSturdy(level, at.below(), net.minecraft.core.Direction.UP)) {
            level.setBlock(at, Relics.LAMP_BLOCK.get().defaultBlockState(), Block.UPDATE_ALL);
        } else {
            ItemEntity lying = new ItemEntity(level, p.getX(), p.getY() + 0.2, p.getZ(), RelicRegister.of(level).again(Relics.LAMP.get()));
            lying.setUnlimitedLifetime();
            lying.setPickUpDelay(40);
            level.addFreshEntity(lying);
        }
        seen(level, at);
        return true;
    }

    /** Takes the standing lamp away from wherever it is ({@link Recall}). */
    static void takeUp(MinecraftServer server) {
        Where w = where(server);
        if (w != null && w.level().getBlockState(w.pos()).is(Relics.LAMP_BLOCK.get())) w.level().removeBlock(w.pos(), false);
    }

    public static void enter(ServerPlayer p) {
        ServerLevel room = room(p.level().getServer());
        if (room == null) return;
        build(room);
        p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8f, 1.4f);
        p.teleport(new TeleportTransition(room, new Vec3(TWIN.getX() + 0.5, TWIN.getY(), TWIN.getZ() - 2.5), Vec3.ZERO, 0, 0, TeleportTransition.DO_NOTHING));
        room.playSound(null, TWIN, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.6f, 0.6f);
    }

    /** Builds the walls, floor, ceiling and twin the first time anyone goes in. */
    static void build(ServerLevel room) {
        State s = state(room.getServer());
        if (s.built && room.getBlockState(TWIN).is(Relics.LAMP_TWIN.get())) return;
        BlockState wall = Relics.LAMP_WALL.get().defaultBlockState();
        int lo = LOW - 1, hi = HIGH + 1;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int x = lo; x <= hi; x++)
            for (int z = lo; z <= hi; z++) {
                room.setBlock(at.set(x, FLOOR, z), wall, Block.UPDATE_CLIENTS);
                room.setBlock(at.set(x, CEILING, z), wall, Block.UPDATE_CLIENTS);
                if (x == lo || x == hi || z == lo || z == hi)
                    for (int y = FLOOR + 1; y < CEILING; y++) room.setBlock(at.set(x, y, z), wall, Block.UPDATE_CLIENTS);
            }
        room.setBlock(TWIN, Relics.LAMP_TWIN.get().defaultBlockState(), Block.UPDATE_ALL);
        s.built = true;
        s.setDirty();
    }

    // ---- Coming out ----

    /** Out beside wherever the lamp is now, or at their own spawn if it is lost. Relics of Briah and above come too. */
    public static void leave(ServerPlayer p) {
        WAITING.remove(p.getUUID());
        ServerLevel room = p.level();
        boolean wasInside = isInside(p);
        Where w = where(p.level().getServer());
        if (w == null) {
            p.teleport(p.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING));
        } else {
            BlockPos out = w.pos();
            // Beside a chest or the standing lamp, not inside it: the first spot above with room to stand.
            for (int i = 0; i < 8 && !(w.level().getBlockState(out).getCollisionShape(w.level(), out).isEmpty() && w.level().getBlockState(out.above()).getCollisionShape(w.level(), out.above()).isEmpty()); i++)
                out = out.above();
            w.level().getChunkAt(out);
            p.teleport(new TeleportTransition(w.level(), Vec3.atBottomCenterOf(out), Vec3.ZERO, p.getYRot(), p.getXRot(), TeleportTransition.DO_NOTHING));
        }
        p.level().playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.6f, 1.2f);
        if (wasInside) sweep(room, p);
    }

    /** Everyone inside comes out at the feet of whoever holds the lamp. */
    static void turnOut(ServerPlayer holder) {
        seen(holder.level(), holder.blockPosition());
        for (ServerPlayer p : inside(holder.level().getServer())) leave(p);
    }

    /** The room is not a vault: relics of Briah and above, lying or in containers, go out with whoever leaves. */
    static void sweep(ServerLevel room, ServerPlayer with) {
        List<ItemStack> out = new ArrayList<>();
        for (ItemEntity e : room.getEntitiesOfClass(ItemEntity.class, INSIDE, e -> high(e.getItem()))) {
            out.add(e.getItem().copy());
            e.discard();
        }
        for (int cx = (LOW - 1) >> 4; cx <= (HIGH + 1) >> 4; cx++)
            for (int cz = (LOW - 1) >> 4; cz <= (HIGH + 1) >> 4; cz++) {
                LevelChunk chunk = room.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (var be : chunk.getBlockEntities().values())
                    if (be instanceof Container c)
                        for (int i = 0; i < c.getContainerSize(); i++)
                            if (high(c.getItem(i))) {
                                out.add(c.getItem(i).copy());
                                c.setItem(i, ItemStack.EMPTY);
                                c.setChanged();
                            }
            }
        for (ItemStack s : out) if (!with.getInventory().add(s)) with.drop(s, false, net.minecraft.util.Prediction.SERVER_ONLY);
    }

    static boolean high(ItemStack s) {
        Grade g = grade(s);
        return g != null && g.compareTo(Grade.BRIAH) >= 0;
    }

    static Grade grade(ItemStack s) {
        if (s.getItem() instanceof RelicItem r) return r.grade;
        if (s.getItem() instanceof PlacedRelicItem r) return r.grade;
        if (s.getItem() instanceof BreastplateItem) return Grade.BRIAH;
        return null;
    }

    // ---- Keeping it running ----

    /** Every second: the room ticks while anyone is inside or the lamp's place is loaded, and a standing lamp glows while anyone is inside. */
    private static void keep(MinecraftServer server) {
        ServerLevel room = server.getLevel(LEVEL);
        if (room == null) return;
        Where w = where(server);
        boolean someone = !inside(server).isEmpty();
        boolean want = someone || w != null && w.level().isLoaded(w.pos());
        if (w != null && w.level().isLoaded(w.pos())) {
            BlockState b = w.level().getBlockState(w.pos());
            if (b.is(Relics.LAMP_BLOCK.get()) && b.getValue(LampBlock.LIT) != someone) w.level().setBlock(w.pos(), b.setValue(LampBlock.LIT, someone), Block.UPDATE_ALL);
        }
        if (forced != null && forced == want) return;
        forced = want;
        for (int cx = (LOW - 1) >> 4; cx <= (HIGH + 1) >> 4; cx++)
            for (int cz = (LOW - 1) >> 4; cz <= (HIGH + 1) >> 4; cz++) TICKETS.forceChunk(room, OWNER, cx, cz, want, false);
    }

    /** Whether the room is being kept running now, for the tests. */
    public static boolean running() {
        return forced != null && forced;
    }

    static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        forced = null;
        WAITING.clear();
    }
}
