package darktorch.garden.yard;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import darktorch.compat.Claims;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Every yard child in the world, saved with it, and the bodies of those that somebody's near enough to see. A body is never saved: it's made again from here. */
public final class Lives extends SavedData {
    /** Blocks: how near anybody has to be for her to be seen, how far round the first plinth its owner has to be for them to play, and how far off sends a visitor home. */
    static final int SEEN = 48, YARD = 16, BELOW = 1, ABOVE = 7, VISITS = 32, STAYS = 16, WAKES = 4;
    /** Ticks between one look round and the next. */
    static final int EVERY = 10;

    /** In the order they were found. */
    private final Map<UUID, Life> lives = new LinkedHashMap<>();
    /** The same, by whose they are. */
    private final Map<UUID, List<Life>> owned = new LinkedHashMap<>();
    private final Map<UUID, YardChild> bodies = new HashMap<>();

    static final Codec<Lives> CODEC = Life.CODEC.listOf().xmap(saved -> {
        Lives all = new Lives();
        saved.forEach(all::keeps);
        return all;
    }, all -> List.copyOf(all.lives.values()));

    private static final SavedDataType<Lives> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_yard"), Lives::new, CODEC);

    public static Lives of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public @Nullable Life get(@Nullable UUID id) {
        return id == null ? null : lives.get(id);
    }

    private void keeps(Life l) {
        if (lives.put(l.id, l) == null) owned.computeIfAbsent(l.owner, o -> new java.util.ArrayList<>()).add(l);
    }

    public List<Life> ofOwner(UUID owner) {
        return List.copyOf(owned.getOrDefault(owner, List.of()));
    }

    /** Everybody who has any. */
    java.util.Set<UUID> owners() {
        return java.util.Set.copyOf(owned.keySet());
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
        return found(level, at, Direction.NORTH, owner, freed, 0);
    }

    /** Somebody new, whose home is where she's put, facing that way. asleep: 2 if there's only a block to be seen yet, 1 if she's asleep in it. */
    public Life found(ServerLevel level, Vec3 at, Direction faces, UUID owner, boolean freed, int asleep) {
        Life l = fresh(level, owner);
        l.freed = freed;
        l.asleep = asleep;
        l.faces = faces;
        Vec3 to = Hops.nearest(level, at, 2, v -> true);
        l.home = new Life.Spot(level.dimension(), to == null ? at : to);
        keeps(l);
        setDirty();
        tend(level.getServer(), l);
        return l;
    }

    /** Somebody who waits by a lamp, of that floor's stone, to be taken home. */
    Life waits(ServerLevel level, Vec3 at, Direction faces, UUID owner, String stone) {
        Life l = fresh(level, owner);
        l.stone = stone;
        l.faces = faces;
        l.where = Life.Where.WAITS;
        l.camp = l.visit = new Life.Spot(level.dimension(), at);
        keeps(l);
        setDirty();
        tend(level.getServer(), l);
        return l;
    }

    private Life fresh(ServerLevel level, UUID owner) {
        Life l = new Life(UUID.randomUUID(), owner);
        // None twice till they've had one of each.
        List<Temperament> kinds = new java.util.ArrayList<>(List.of(Temperament.values()));
        Map<Temperament, Long> had = ofOwner(owner).stream().collect(java.util.stream.Collectors.groupingBy(x -> x.temperament, java.util.stream.Collectors.counting()));
        long least = kinds.stream().mapToLong(k -> had.getOrDefault(k, 0L)).min().orElse(0);
        kinds.removeIf(k -> had.getOrDefault(k, 0L) > least);
        l.temperament = kinds.get(level.getRandom().nextInt(kinds.size()));
        return l;
    }

    void forget(Life l) {
        gone(l);
        lives.remove(l.id);
        owned.getOrDefault(l.owner, new java.util.ArrayList<>()).remove(l);
        if (owned.getOrDefault(l.owner, List.of()).isEmpty()) owned.remove(l.owner);
        setDirty();
    }

    // ---- Coming and going ----

    void tick(MinecraftServer server) {
        if (server.getTickCount() % EVERY == 0) for (Life l : List.copyOf(lives.values())) tend(server, l);
    }

    private void tend(MinecraftServer server, Life l) {
        follows(server, l, false);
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
        if (l.where == Life.Where.SCHOOL) {
            // There's only her plinth to see to, if anybody's by it.
            gone(l);
            ServerLevel there = l.home == null ? null : server.getLevel(l.home.dimension());
            if (there != null && there.isLoaded(l.home.pos()) && there.players().stream().anyMatch(p -> p.position().distanceTo(l.home.at()) <= SEEN)) plinth(there, l);
            return;
        }
        if (l.where == Life.Where.GUEST && (l.visit == null || !within(owner, l.visit, VISITS))) {
            goesHome(l);
            body = null;
        }
        boolean away = l.where != Life.Where.HOME;
        Life.Spot at = away ? l.visit : l.home;
        ServerLevel level = at == null ? null : server.getLevel(at.dimension());
        if (level == null) return;
        if (level.players().stream().noneMatch(p -> p.position().distanceTo(at.at()) <= SEEN)) {
            gone(l);
            return;
        }
        if (!level.isLoaded(at.pos())) return;
        if (l.freed && l.where == Life.Where.HOME) plinth(level, l);
        if (body == null || body.level() != level) body = appears(level, l, null, l.faces.toYRot());
        if (l.asleep > 0) {
            sleeps(level, owner, l, body);
            return;
        }
        body.wakes(level, away ? within(owner, l.visit, STAYS) : plays(owner, l));
        if (away && body.awake()) {
            if (l.where == Life.Where.GUEST) Meets.look(level, body, l);
            Camps.plays(level, body, l);
        }
    }

    /** Only a block till dawn, then asleep in it till her owner's by her. */
    private void sleeps(ServerLevel level, @Nullable ServerPlayer owner, Life l, YardChild body) {
        if (l.asleep == 2 && Arrival.day(level)) {
            l.asleep = 1;
            look(l);
        }
        // Any but the first is up as soon as she's noticed, with her head just showing at the edge of the yard.
        boolean noticed = l != first(l.owner) && owner != null && owner.level() == level && Arrival.sees(owner, l.home.at()) && owner.position().distanceTo(l.home.at()) < 2 * YARD;
        if (l.asleep == 2 || !noticed && !within(owner, l.home, WAKES)) {
            body.wakes(level, false);
            return;
        }
        l.asleep = 0;
        look(l);
        body.wakes(level, true);
        List<Step> up = new java.util.ArrayList<>(List.of(Steps.doing(Acts.WAKE, 30, null), Steps.doing(Acts.WAVE, 24, owner.position())));
        Life.Spot yard = noticed ? yard(l.owner) : null;
        // And in she comes.
        if (yard != null) up.add(Moves.beside(c -> yard.at(), 2, 5));
        body.starts(up, null);
    }

    /** Her body shows whatever's changed of her. */
    void look(Life l) {
        YardChild body = body(l);
        if (body != null) body.dress(l);
        setDirty();
    }

    /** The slate's left where it was leaning. */
    void leaves(ServerLevel level, Life l, Vec3 at) {
        if (!l.slate) return;
        l.slate = false;
        ItemEntity slate = new ItemEntity(level, at.x + 0.6 * l.faces.getStepX(), at.y + 0.2, at.z + 0.6 * l.faces.getStepZ(), new ItemStack(Yard.SLATE.get()), 0, 0, 0);
        slate.setUnlimitedLifetime();
        level.addFreshEntity(slate);
        look(l);
    }

    /** They play while their owner's in the yard, which is round the first plinth there was. */
    private boolean plays(@Nullable ServerPlayer owner, Life l) {
        return owner != null && inYard(l.owner, owner.level(), owner.blockPosition());
    }

    /** The first of a player's children, whose plinth their yard is round. */
    @Nullable Life first(UUID owner) {
        for (Life l : owned.getOrDefault(owner, List.of())) if (l.camp == null) return l;
        return null;
    }

    /** The middle of a player's yard, or null if they've none now. */
    Life.@Nullable Spot yard(UUID owner) {
        for (Life l : owned.getOrDefault(owner, List.of())) if (l.home != null) return l.home;
        return null;
    }

    boolean inYard(UUID owner, Level level, BlockPos at) {
        Life.Spot y = yard(owner);
        return y != null && inYard(y, level, at);
    }

    static boolean inYard(Life.Spot y, Level level, BlockPos at) {
        if (y.dimension() != level.dimension()) return false;
        BlockPos d = at.subtract(y.pos());
        return Math.abs(d.getX()) <= YARD && Math.abs(d.getZ()) <= YARD && d.getY() >= -BELOW && d.getY() <= ABOVE;
    }

    boolean inAnyYard(Level level, BlockPos at) {
        return owned.keySet().stream().anyMatch(o -> inYard(o, level, at));
    }

    private static boolean within(@Nullable ServerPlayer who, Life.Spot at, int far) {
        if (who == null || who.level().dimension() != at.dimension()) return false;
        BlockPos d = who.blockPosition().subtract(at.pos());
        return Math.abs(d.getX()) <= far && Math.abs(d.getZ()) <= far && Math.abs(d.getY()) <= far;
    }

    /** Takes her body away, and leaves the rest of her. */
    void gone(Life l) {
        YardChild body = bodies.remove(l.id);
        if (body != null && !body.isRemoved()) body.discard();
    }

    /** Off with a school that's leaving. Her plinth and her place are kept, and she has no body till {@link #goesHome}. */
    void goesToSchool(Life l, School to) {
        gone(l);
        l.where = Life.Where.SCHOOL;
        l.visit = null;
        l.raised.school = to.name();
        setDirty();
    }

    /** From a visit, from school, or from wherever she's got to. False if she has no home to go to. */
    boolean goesHome(Life l) {
        if (l.home == null && l.camp == null) return false;
        YardChild body = body(l);
        if (body != null) body.puff((ServerLevel) body.level());
        gone(l);
        // With no home yet, it's back to where she was found.
        l.where = l.home == null ? Life.Where.WAITS : Life.Where.HOME;
        l.visit = l.home == null ? l.camp : null;
        l.raised.school = "";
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
        Vec3 home = stand(level, l, l.where != Life.Where.HOME ? l.visit : l.home), to = Hops.nearest(level, from == null ? home : from, 4, v -> true);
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
            Vec3 near = Hops.nearest(level, Vec3.atBottomCenterOf(p), 4, v -> v.y == Math.floor(v.y) && Claims.mayTake(level, BlockPos.containing(v), l.owner) && level.getBlockState(BlockPos.containing(v)).canBeReplaced());
            if (near != null) p = BlockPos.containing(near);
            else while (p.getY() < level.getMaxY() && !level.getBlockState(p).canBeReplaced()) p = p.above();
            homeAt(level, l, p);
        }
        // Nothing's put where its owner may not build. She'll stand on the ground there till it can be.
        if (Claims.mayTake(level, p, l.owner)) level.setBlock(p, want, Block.UPDATE_ALL);
        YardChild body = body(l);
        if (body != null) body.livesAt(stand(level, l, l.home));
    }

    /** Her plinth goes back to where it was picked up. */
    void putBack(MinecraftServer server, Life l) {
        if (l.where != Life.Where.CARRIED || !l.freed || l.home != null || l.was == null) return;
        l.home = l.was;
        l.was = null;
        l.where = Life.Where.HOME;
        setDirty();
        ServerPlayer owner = server.getPlayerList().getPlayer(l.owner);
        if (owner != null) owner.setData(Carry.CARRIED, Carry.Carried.NOBODY);
    }

    /** The first plinth has been moved, so the others that were round it come too, as far from it as they were, or as near to that as there's ground. */
    void follow(ServerLevel level, Life first, Life.Spot was) {
        if (first(first.owner) != first || was.dimension() != level.dimension()) return;
        BlockPos by = first.home.pos().subtract(was.pos());
        if (by.equals(BlockPos.ZERO)) return;
        for (Life l : ofOwner(first.owner)) {
            if (l == first || l.home == null) continue;
            // It may have been moved twice before she's gone once.
            Following already = following.get(l.id);
            Vec3 at = already != null && already.from.equals(l.home.pos()) ? already.want : l.home.at();
            if (!inYard(was, level, BlockPos.containing(at))) continue;
            following.put(l.id, new Following(l.home.pos(), at.add(by.getX(), by.getY(), by.getZ()), first.home.at(), level.getServer().getTickCount()));
            follows(level.getServer(), l, false);
        }
    }

    private void moves(ServerLevel level, Life l, Following f) {
        if (level.getBlockState(l.home.pos()).is(Yard.PLINTH.get())) level.setBlock(l.home.pos(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        Vec3 want = f.want;
        java.util.function.Predicate<Vec3> bare = v -> v.y == Math.floor(v.y) && Claims.mayTake(level, BlockPos.containing(v), l.owner) && level.getBlockState(BlockPos.containing(v)).canBeReplaced();
        Vec3 to = Hops.nearest(level, want, 6, bare);
        if (to == null) to = Hops.nearest(level, f.yard.add(2, 0, 0), 6, bare);
        homeAt(level, l, BlockPos.containing(to == null ? want : to));
        if (l.where == Life.Where.HOME) gone(l);
        if (l.freed) plinth(level, l);
    }

    /** One that's to follow the first plinth as soon as nobody's looking at where she is or at where she'll be. from: where she lived when it was moved. */
    private record Following(BlockPos from, Vec3 want, Vec3 yard, int since) {}

    private final Map<UUID, Following> following = new HashMap<>();
    /** Ticks after which she goes whoever's looking: nobody stands about for ever where they can see both. */
    private static final int LOOKED_AT = 1200;

    /** now: whether to wait no longer. */
    private void follows(MinecraftServer server, Life l, boolean now) {
        Following f = following.get(l.id);
        if (f == null) return;
        ServerLevel level = l.home == null ? null : server.getLevel(l.home.dimension());
        // Moved by herself since, or on somebody's back.
        if (level == null || !l.home.pos().equals(f.from)) {
            following.remove(l.id);
            return;
        }
        YardChild body = body(l);
        if (!now && server.getTickCount() - f.since < LOOKED_AT && (body != null && body.airborne() || l.where == Life.Where.HOME && body != null && Arrival.seen(level, body.position()) || Arrival.seen(level, l.home.at()) || Arrival.seen(level, f.want))) return;
        following.remove(l.id);
        moves(level, l, f);
    }

    /** Whoever hasn't followed yet does now: their owner's going. */
    void settles(MinecraftServer server, UUID owner) {
        for (Life l : ofOwner(owner)) follows(server, l, true);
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
        leaves(level, l, c.position());
        l.faces = c.getDirection();
        homeAt(level, l, left == null ? l.home.pos() : left);
        plinth(level, l);
    }

}
