package darktorch.garden.yard;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Every yard child in the world, saved with it, and the bodies of those that somebody's near enough to see. A body is never saved: it's made again from here. */
public final class Lives extends SavedData {
    /** Blocks: how near anybody has to be for her to be seen, how far round the first plinth its owner has to be for them to play, and how far off sends a visitor home. */
    static final int SEEN = 48, YARD = 16, HIGH = 4, VISITS = 32;
    /** Ticks between one look round and the next. */
    static final int EVERY = 10;

    /** In the order they were found. */
    private final Map<UUID, Life> lives = new LinkedHashMap<>();
    private final Map<UUID, YardChild> bodies = new HashMap<>();

    static final Codec<Lives> CODEC = Life.CODEC.listOf().xmap(saved -> {
        Lives all = new Lives();
        saved.forEach(l -> all.lives.put(l.id, l));
        return all;
    }, all -> List.copyOf(all.lives.values()));

    private static final SavedDataType<Lives> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_yard"), Lives::new, CODEC);

    public static Lives of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public @Nullable Life get(@Nullable UUID id) {
        return id == null ? null : lives.get(id);
    }

    public List<Life> ofOwner(UUID owner) {
        return lives.values().stream().filter(l -> l.owner.equals(owner)).toList();
    }

    Collection<Life> all() {
        return lives.values();
    }

    /** Her body, if she has one now. */
    public @Nullable YardChild body(Life l) {
        YardChild c = bodies.get(l.id);
        return c == null || c.isRemoved() ? null : c;
    }

    /** Whose plinth it is, or null if it's nobody's. */
    public @Nullable Life at(ServerLevel level, BlockPos plinth) {
        for (Life l : lives.values()) if (l.freed && l.home != null && l.home.dimension() == level.dimension() && l.home.pos().equals(plinth)) return l;
        return null;
    }

    public Life found(ServerLevel level, Vec3 at, UUID owner, boolean freed) {
        return found(level, at, Direction.NORTH, owner, freed);
    }

    /** Somebody new, whose home is where she's put, facing that way. */
    public Life found(ServerLevel level, Vec3 at, Direction faces, UUID owner, boolean freed) {
        Life l = new Life(UUID.randomUUID(), owner);
        l.temperament = Temperament.values()[level.getRandom().nextInt(Temperament.values().length)];
        l.freed = freed;
        l.faces = faces;
        Vec3 to = Hops.nearest(level, at, 2, v -> true);
        l.home = new Life.Spot(level.dimension(), to == null ? at : to);
        lives.put(l.id, l);
        setDirty();
        tend(level.getServer(), l);
        return l;
    }

    void forget(Life l) {
        gone(l);
        lives.remove(l.id);
        setDirty();
    }

    // ---- Coming and going ----

    void tick(MinecraftServer server) {
        if (server.getTickCount() % EVERY == 0) for (Life l : List.copyOf(lives.values())) tend(server, l);
    }

    private void tend(MinecraftServer server, Life l) {
        YardChild body = body(l);
        ServerPlayer owner = server.getPlayerList().getPlayer(l.owner);
        if (body != null && !Objects.equals(body.getCustomName(), l.name)) {
            l.name = body.getCustomName();
            setDirty();
        }
        if (l.where == Life.Where.CARRIED) {
            gone(l);
            if (owner != null) Carry.matches(this, owner, l);
            return;
        }
        if (l.where == Life.Where.GUEST && (l.visit == null || !within(owner, l.visit, VISITS, VISITS))) {
            goesHome(l);
            body = null;
        }
        Life.Spot at = l.where == Life.Where.GUEST ? l.visit : l.home;
        ServerLevel level = at == null ? null : server.getLevel(at.dimension());
        if (level == null) return;
        if (level.players().stream().noneMatch(p -> p.position().distanceTo(at.at()) <= SEEN)) {
            gone(l);
            return;
        }
        if (!level.isLoaded(at.pos())) return;
        if (l.freed && l.where == Life.Where.HOME) plinth(level, l);
        if (body == null || body.level() != level) body = appears(level, l, null, l.faces.toYRot());
        body.wakes(level, l.where == Life.Where.GUEST || plays(owner, l));
    }

    /** They play while their owner's in the yard, which is round the first plinth there was. */
    private boolean plays(@Nullable ServerPlayer owner, Life l) {
        for (Life first : lives.values()) if (first.owner.equals(l.owner) && first.home != null) return within(owner, first.home, YARD, HIGH);
        return false;
    }

    private static boolean within(@Nullable ServerPlayer who, Life.Spot at, int far, int high) {
        if (who == null || who.level().dimension() != at.dimension()) return false;
        BlockPos d = who.blockPosition().subtract(at.pos());
        return Math.abs(d.getX()) <= far && Math.abs(d.getZ()) <= far && Math.abs(d.getY()) <= high;
    }

    /** Takes her body away, and leaves the rest of her. */
    void gone(Life l) {
        YardChild body = bodies.remove(l.id);
        if (body != null && !body.isRemoved()) body.discard();
    }

    /** From a visit, or from wherever she's got to. False if she has no home to go to. */
    boolean goesHome(Life l) {
        if (l.home == null) return false;
        YardChild body = body(l);
        if (body != null) body.puff((ServerLevel) body.level());
        gone(l);
        l.where = Life.Where.HOME;
        l.visit = null;
        setDirty();
        return true;
    }

    /** Where she stands when she's at home: on her plinth, or wherever she sits in her block. */
    private static Vec3 stand(ServerLevel level, Life l, Life.Spot at) {
        if (!l.freed || at != l.home) return at.at();
        double top = level.getBlockState(at.pos()).getCollisionShape(level, at.pos()).max(Direction.Axis.Y);
        return at.at().add(0, Math.max(0, top), 0);
    }

    /** Makes her body, where she belongs or somewhere near there. */
    YardChild appears(ServerLevel level, Life l, @Nullable Vec3 from, float yaw) {
        gone(l);
        YardChild c = Yard.CHILD.get().create(level, EntitySpawnReason.COMMAND);
        c.dress(l);
        Vec3 home = stand(level, l, l.where == Life.Where.GUEST ? l.visit : l.home), to = Hops.nearest(level, from == null ? home : from, 4, v -> true);
        c.livesAt(home);
        c.snapTo(to == null ? home : to, yaw, 0);
        c.yBodyRot = c.yHeadRot = yaw;
        bodies.put(l.id, c);
        level.addFreshEntity(c);
        return c;
    }

    // ---- Her plinth ----

    /** Puts it back if it's gone, with as many notches as she's had gifts. If something's been built in its place, it's beside that. */
    void plinth(ServerLevel level, Life l) {
        BlockPos p = l.home.pos();
        BlockState want = Yard.PLINTH.get().defaultBlockState().setValue(Plinth.NOTCHES, Mth.clamp(l.notches, 0, Plinth.MOST)).setValue(Plinth.FACING, l.faces), is = level.getBlockState(p);
        if (is == want) return;
        if (!is.is(Yard.PLINTH.get()) && !is.canBeReplaced()) {
            Vec3 near = Hops.nearest(level, Vec3.atBottomCenterOf(p), 4, v -> v.y == Math.floor(v.y) && level.getBlockState(BlockPos.containing(v)).canBeReplaced());
            if (near != null) p = BlockPos.containing(near);
            else while (p.getY() < level.getMaxY() && !level.getBlockState(p).canBeReplaced()) p = p.above();
            homeAt(level, l, p);
        }
        level.setBlock(p, want, Block.UPDATE_ALL);
        YardChild body = body(l);
        if (body != null) body.livesAt(stand(level, l, l.home));
    }

    void homeAt(ServerLevel level, Life l, BlockPos plinth) {
        l.home = new Life.Spot(level.dimension(), Vec3.atBottomCenterOf(plinth));
        setDirty();
    }

    /** She's out of her block, which is her plinth now. */
    void out(ServerLevel level, YardChild c, @Nullable BlockPos left) {
        Life l = get(c.life());
        if (l == null) return;
        l.freed = true;
        l.faces = c.getDirection();
        homeAt(level, l, left == null ? l.home.pos() : left);
        plinth(level, l);
    }

}
