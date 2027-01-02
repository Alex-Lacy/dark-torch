package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.relic.RelicRegister;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jspecify.annotations.Nullable;

/** What a star does to the world as it lives and dies ({@link StarLife}): its heat, its blast, its pull, and what becomes of land and buildings it swallows. */
public final class StarRules {
    private StarRules() {}

    /** Blocks nothing in Chokmah was ever made with, so that wherever they are, a player brought them. For what was built before anybody kept count. */
    private static final TagKey<Block> BROUGHT = TagKey.create(Registries.BLOCK, DarkTorchMod.id("abyss/only_players_bring"));
    /** How far off a star is looked after, from any player. */
    private static final double NEAR = 200;

    /** What players have put down in a chunk within reach of a star, and when that was last held against what the star has been doing. */
    private record Built(Set<Long> at, long looked) {
        static final Codec<Built> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.LONG.listOf().fieldOf("at").forGetter(b -> List.copyOf(b.at)), Codec.LONG.fieldOf("looked").forGetter(Built::looked))
                .apply(i, (at, looked) -> new Built(new HashSet<>(at), looked)));
    }

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    private static final Supplier<AttachmentType<Built>> BUILT = ATTACHMENTS.register("built_by_a_star", () -> AttachmentType.builder(() -> new Built(new HashSet<>(), 0)).serialize(Built.CODEC.fieldOf("built")).build());

    static void register(IEventBus modBus, IEventBus gameBus) {
        ATTACHMENTS.register(modBus);
        gameBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, StarRules::placed);
        // Last of all, once whatever else a player had on them has been added.
        gameBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, StarRules::died);
        gameBus.addListener((net.neoforged.neoforge.event.level.PistonEvent.Post e) -> {
            if (e.getLevel() instanceof ServerLevel level && inChokmah(level, e.getPos())) pushed(level, e.getPos(), e.getPistonMoveType().isExtend ? e.getDirection() : e.getDirection().getOpposite());
        });
        gameBus.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> {
            if (e.getEntity() instanceof FallingBlockEntity f && e.getLevel() instanceof ServerLevel level && inChokmah(level, f.blockPosition())) falls(level, f);
        });
        gameBus.addListener((net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e) -> {
            if (e.getEntity() instanceof FallingBlockEntity f && e.getLevel() instanceof ServerLevel level && inChokmah(level, f.blockPosition())) landed(level, f);
        });
    }

    static void clear() {
        WARNED.clear();
    }

    // ---- The clock ----

    /** How far on the stars have been set, for as long as the world lasts, and when count began to be kept in it of what they swallow. */
    private static final class Almanac extends SavedData {
        private static final Codec<Almanac> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("on").forGetter(a -> a.on), Codec.LONG.optionalFieldOf("since", -1L).forGetter(a -> a.since)).apply(i, Almanac::new));
        private static final SavedDataType<Almanac> TYPE = new SavedDataType<>(DarkTorchMod.id("chokmah_stars"), () -> new Almanac(0, -1), CODEC);
        private long on, since;

        private Almanac(long on, long since) {
            this.on = on;
            this.since = since;
        }
    }

    private static long since(ServerLevel abyss) {
        Almanac a = abyss.getDataStorage().computeIfAbsent(Almanac.TYPE);
        if (a.since < 0) {
            a.since = abyss.getGameTime();
            a.setDirty();
        }
        return a.since;
    }

    static long set(@Nullable ServerLevel abyss) {
        return abyss == null ? 0 : abyss.getDataStorage().computeIfAbsent(Almanac.TYPE).on;
    }

    /** Sets every star on, so that the one nearest whoever asks is at the start of a stage. */
    static int command(CommandSourceStack source, String stage) {
        ServerLevel level = source.getServer().getLevel(Abyss.LEVEL);
        StarLife.Stage to = null;
        for (StarLife.Stage s : StarLife.Stage.values()) if (s.name().equalsIgnoreCase(stage)) to = s;
        AbyssMap map = level == null ? null : AbyssLight.map(level);
        Vec3 v = Slabs.virtual(source.getPosition());
        AbyssMap.Star star = map == null || source.getLevel() != level ? null : map.nearestStar(Slabs.slabAt((long) source.getPosition().x, (long) source.getPosition().z), v.x, v.y, v.z, 900);
        if (to == null || star == null) {
            source.sendFailure(Component.literal(to == null ? "A star's stages are star, swelling, giant, collapse, neutron, inert and dust." : "There's no star near here."));
            return 0;
        }
        StarLife.Now now = StarLife.now(map, star, level.getGameTime());
        Almanac a = level.getDataStorage().computeIfAbsent(Almanac.TYPE);
        a.on = Math.floorMod(a.on + to.start() - (long) (now.stage().start() + now.in()), (long) StarLife.LIFE);
        a.setDirty();
        map.starSet = a.on;
        for (ServerPlayer p : source.getServer().getPlayerList().getPlayers()) AbyssNet.stars(p, a.on);
        String said = to.name().toLowerCase(java.util.Locale.ROOT);
        Vec3 at = real(star.x(), star.y(), star.z());
        source.sendSuccess(() -> Component.literal(String.format("The nearest star, at %.0f %.0f %.0f, begins its stage \"%s\".", at.x, at.y, at.z, said)), false);
        return 1;
    }

    /** A place in the shared coordinates of the map, in the world. */
    static Vec3 real(double x, double y, double z) {
        return new Vec3(Slabs.realX(AbyssMap.CHOKMAH, 0) + x, y, Slabs.realZ(AbyssMap.CHOKMAH, 0) + z);
    }

    // ---- Every tick ----

    static void tick(ServerLevel level, AbyssMap map) {
        long time = level.getGameTime();
        map.clock = time;
        if (time % 100 == 0 || map.starSet == 0) map.starSet = set(level);
        Set<AbyssMap.Star> near = new HashSet<>();
        for (ServerPlayer p : level.players()) {
            if (AbyssRules.slab(p) != AbyssMap.CHOKMAH) continue;
            Vec3 v = Slabs.virtual(p.position());
            near.addAll(map.stars(AbyssMap.CHOKMAH, v.x - NEAR, v.y - NEAR, v.z - NEAR, v.x + NEAR, v.y + NEAR, v.z + NEAR));
        }
        for (AbyssMap.Star s : near) {
            StarLife.Now n = StarLife.now(map, s, time);
            if (n.is(StarLife.Stage.NEUTRON) && n.in() < StarLife.BLOWN + 1) blast(level, s, n.in());
            if (StarLife.pull(n, 1) > 0) pull(level, s, n);
            if (StarLife.heat(s, n, time) > StarLife.BURN && !n.is(StarLife.Stage.STAR)) scorch(level, map, s, StarLife.radius(s, n) + 5);
            if ((time + s.hash()) % 20 == 0) consume(level, map, s, n, time);
        }
    }

    /** Whoever is in a fight of its own, what was stood here with the land, and the Eleventh, who can't be harmed. Everything else takes its chances, name tag or not. */
    public static boolean spared(Entity e) {
        return e instanceof darktorch.fight.Fight<?> || e instanceof darktorch.abyss.mob.GreaterOphan || e instanceof ArmorStand a && !a.showBasePlate()
                || e instanceof darktorch.abyss.mob.ChokmahMobs.GreyZombie z && z.reads() || e instanceof darktorch.companion.Eleventh;
    }

    /** Twice a second for everything near a star. Fire resistance (or being fireproof) keeps you safe, as it does in lava. */
    static void burn(ServerLevel level, AbyssMap map, Entity e, long time) {
        if (spared(e) || e.fireImmune() && !(e instanceof LivingEntity)) return;
        Vec3 at = Slabs.virtual(e.position()).add(0, e.getBbHeight() * 0.5, 0);
        AbyssMap.Star star = StarLife.burning(map, at.x, at.y, at.z, 0, time);
        if (star == null) return;
        StarLife.Now n = StarLife.now(map, star, time);
        double d = at.distanceTo(new Vec3(star.x(), star.y(), star.z())), open = Math.max(StarLife.BURN, StarLife.radius(star, n));
        // Further off than a star at rest burns, rock keeps the heat out: nobody is burnt in a cave or a house by a flare.
        if (d > open && sheltered(level, e.position().add(0, e.getBbHeight() * 0.5, 0), real(star.x(), star.y(), star.z()), StarLife.radius(star, n))) return;
        if (e instanceof ItemEntity item) {
            if (item.getItem().canBeHurtBy(level.damageSources().inFire())) {
                level.sendParticles(ParticleTypes.FLAME, e.getX(), e.getY() + 0.2, e.getZ(), 6, 0.1, 0.1, 0.1, 0.02);
                RelicRegister.vanished(item);
                e.discard();
            }
            return;
        }
        if (e instanceof net.minecraft.world.entity.vehicle.VehicleEntity) {
            if (d <= StarLife.radius(star, n)) e.discard();
            return;
        }
        if (!e.fireImmune()) e.igniteForSeconds(4);
        // Nothing stands on a neutron star.
        if (n.is(StarLife.Stage.NEUTRON) && d < 2.5) e.hurtServer(level, level.damageSources().inWall(), 8f);
        if (d <= StarLife.radius(star, n) + 1.5) e.hurtServer(level, level.damageSources().lava(), 4f);
        else if (time % 20 == 0) e.hurtServer(level, level.damageSources().inFire(), 1f);
    }

    // ---- The blast ----

    /** Goes out from the middle over two seconds, and harms whatever it passes that has no rock between. */
    private static void blast(ServerLevel level, AbyssMap.Star s, double in) {
        double to = StarLife.BLAST * in / StarLife.BLOWN, from = StarLife.BLAST * (in - 1) / StarLife.BLOWN;
        Vec3 middle = real(s.x(), s.y(), s.z());
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(middle, middle).inflate(to), e -> AbyssRules.canHurt(e) && !spared(e))) {
            Vec3 at = e.getBoundingBox().getCenter(), away = at.subtract(middle);
            double d = away.length();
            if (d > to || d <= from || sheltered(level, at, middle, 1)) continue;
            float share = (float) (1 - d / StarLife.BLAST);
            e.hurtServer(level, level.damageSources().explosion(null, null), 4 + 56 * share);
            e.push(away.normalize().scale(0.4 + share).add(0, 0.25, 0));
            e.syncVelocity = true;
        }
    }

    /** Whether there's anything solid on the way to a star of a size, within 48 blocks. */
    public static boolean sheltered(ServerLevel level, Vec3 at, Vec3 star, double size) {
        Vec3 way = star.subtract(at);
        double d = way.length();
        way = way.scale(1 / d);
        BlockPos last = null;
        for (double t = 1; t < Math.min(48, d - size); t += 0.5) {
            BlockPos p = BlockPos.containing(at.add(way.scale(t)));
            if (p.equals(last) || !level.isLoaded(p)) continue;
            last = p;
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) return true;
        }
        return false;
    }

    // ---- The pull ----

    /** On what somebody had when they died. */
    public static final String DROPPED = "darktorch_died_with";

    private static void died(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        if (event.getEntity() instanceof Player) event.getDrops().forEach(i -> i.getPersistentData().putBoolean(DROPPED, true));
    }

    /** Draws mobs in, and whatever lies about loose. Each player's own game does it to them ({@code StarSky}). What can't burn is let lie, and so is all that somebody had on them when they died. */
    private static void pull(ServerLevel level, AbyssMap.Star s, StarLife.Now n) {
        Vec3 middle = real(s.x(), s.y(), s.z());
        for (Entity e : level.getEntities((Entity) null, new net.minecraft.world.phys.AABB(middle, middle).inflate(StarLife.PULL), e -> e instanceof LivingEntity || e instanceof ItemEntity || e instanceof net.minecraft.world.entity.projectile.Projectile)) {
            if (spared(e) || e.isPassenger()) continue;
            Vec3 way = middle.subtract(e.getBoundingBox().getCenter());
            double d = way.length(), a = StarLife.pull(n, d);
            if (a <= 0 || d > StarLife.FIRM && e.onGround()) continue;
            if (e instanceof ServerPlayer p) {
                // Held up by nothing the server knows of.
                p.connection.resetFlyingTicks();
                continue;
            }
            if (e instanceof ItemEntity item && (item.getPersistentData().getBooleanOr(DROPPED, false) || !item.getItem().canBeHurtBy(level.damageSources().inFire()))) continue;
            e.setDeltaMovement(e.getDeltaMovement().add(way.scale(a / d)));
        }
    }

    // ---- Land ----

    /** Burns the top of the land in a giant's heat, here and there, until all of it is. It heals by itself ({@link BurntBlock}). */
    private static void scorch(ServerLevel level, AbyssMap map, AbyssMap.Star s, double reach) {
        List<AbyssMap.Island> all = map.islands(AbyssMap.CHOKMAH, s.x() - reach, s.z() - reach, s.x() + reach, s.z() + reach, s.y() - reach, s.y() + reach);
        if (all.isEmpty()) return;
        RandomSource r = level.getRandom();
        for (int k = 0; k < 12; k++) {
            double x = Math.floor(s.x() + (r.nextDouble() * 2 - 1) * reach) + 0.5, z = Math.floor(s.z() + (r.nextDouble() * 2 - 1) * reach) + 0.5, off = AbyssMap.hypot(x - s.x(), z - s.z());
            if (off <= reach) for (AbyssMap.Island i : all) {
                int[] c = AbyssMap.column(i, x, z);
                if (c == null || AbyssMap.hypot(off, c[0] - s.y()) > reach) continue;
                BlockPos p = BlockPos.containing(real(x, c[0], z));
                if (!level.isLoaded(p)) continue;
                BlockState burnt = BurntBlock.of(level.getBlockState(p));
                if (burnt != null) level.setBlock(p, burnt, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    // ---- What players built ----

    private static final Map<UUID, Long> WARNED = new HashMap<>();

    private static boolean inChokmah(ServerLevel level, BlockPos p) {
        return level.dimension() == Abyss.LEVEL && Slabs.slabAt(p.getX(), p.getZ()) == AbyssMap.CHOKMAH;
    }

    /** Whether it's known that a player put down what's here. */
    public static boolean counted(ServerLevel level, BlockPos p) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(p.getX() >> 4, p.getZ() >> 4);
        Built had = chunk == null ? null : chunk.getExistingDataOrNull(BUILT);
        return had != null && had.at.contains(p.asLong());
    }

    public static void count(ServerLevel level, BlockPos p) {
        count(level, AbyssLight.map(level), p, level.getGameTime());
    }

    /** As count, with the map and the time given: for the tests. */
    public static void count(ServerLevel level, @Nullable AbyssMap map, BlockPos p, long time) {
        LevelChunk chunk = level.getChunkAt(p);
        Built had = chunk.getExistingDataOrNull(BUILT);
        Set<Long> now = had == null ? new HashSet<>() : new HashSet<>(had.at);
        // What's already here is first held against what the stars did since it was last looked at, so a block put down now isn't held against a giant that's already gone.
        if (!now.isEmpty() && had.looked < time && map != null) now = settle(level, map, chunk, now, had.looked, time, p.getY());
        now.add(p.asLong());
        chunk.setData(BUILT, new Built(now, now.size() == 1 ? time : map == null ? had.looked : time));
    }

    private static void uncount(ServerLevel level, BlockPos p) {
        LevelChunk chunk = level.getChunkAt(p);
        Built had = chunk.getExistingDataOrNull(BUILT);
        Set<Long> now = new HashSet<>(had.at);
        now.remove(p.asLong());
        chunk.setData(BUILT, new Built(now, had.looked));
    }

    /** What a piston has just begun to move is still theirs where it ends up. */
    public static void pushed(ServerLevel level, BlockPos piston, Direction way) {
        List<BlockPos> moved = new ArrayList<>();
        // It can move 12 blocks, and slime takes them sideways too.
        for (int x = piston.getX() - 14 >> 4; x <= piston.getX() + 14 >> 4; x++) for (int z = piston.getZ() - 14 >> 4; z <= piston.getZ() + 14 >> 4; z++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
            Built built = chunk == null ? null : chunk.getExistingDataOrNull(BUILT);
            if (built != null) for (long l : built.at) {
                BlockPos p = BlockPos.of(l);
                if (p.closerThan(piston, 20) && level.getBlockEntity(p.relative(way)) instanceof PistonMovingBlockEntity m && !m.isSourcePiston() && m.getMovementDirection() == way) moved.add(p);
            }
        }
        for (BlockPos p : moved) uncount(level, p);
        for (BlockPos p : moved) count(level, p.relative(way));
    }

    /** On a block that falls, if it was theirs. */
    private static final String THEIRS = "darktorch_built";

    public static void falls(ServerLevel level, FallingBlockEntity f) {
        if (!counted(level, f.blockPosition())) return;
        uncount(level, f.blockPosition());
        f.getPersistentData().putBoolean(THEIRS, true);
    }

    public static void landed(ServerLevel level, FallingBlockEntity f) {
        if (f.getPersistentData().getBooleanOr(THEIRS, false) && level.isLoaded(f.blockPosition()) && level.getBlockState(f.blockPosition()).is(f.getBlockState().getBlock())) count(level, f.blockPosition());
    }

    private static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL || !(event.getEntity() instanceof Player p) || Slabs.slabAt(event.getPos().getX(), event.getPos().getZ()) != AbyssMap.CHOKMAH) return;
        AbyssMap map = AbyssLight.map(level);
        Vec3 v = Slabs.virtual(Vec3.atCenterOf(event.getPos()));
        AbyssMap.Star s = map.nearestStar(AbyssMap.CHOKMAH, v.x, v.y, v.z, StarLife.GIANT + 2);
        if (s == null) return;
        List<BlockPos> all = new ArrayList<>(List.of(event.getPos()));
        if (event instanceof BlockEvent.EntityMultiPlaceEvent many) many.getReplacedBlockSnapshots().forEach(b -> all.add(b.getPos()));
        long time = level.getGameTime();
        for (BlockPos at : all) count(level, at);
        long left = StarLife.until(map, s, new Vec3(s.x(), s.y(), s.z()).distanceTo(v), time);
        Long warned = WARNED.get(p.getUUID());
        if (left < 0 || warned != null && time - warned < 5 * 1200 && time >= warned || !(p instanceof ServerPlayer sp)) return;
        WARNED.put(p.getUUID(), time);
        sp.sendOverlayMessage(Component.translatable("message.darktorch.star.reach", Math.max(1, Math.round(left / 1200.0))));
    }

    /** Whatever players built that the star has reached since this was last asked is gone: also what it reached with nobody there. */
    private static void consume(ServerLevel level, AbyssMap map, AbyssMap.Star s, StarLife.Now n, long time) {
        Vec3 middle = real(s.x(), s.y(), s.z());
        double now = StarLife.radius(s, n);
        int cx = (int) Math.floor(middle.x) >> 4, cz = (int) Math.floor(middle.z) >> 4, r = (int) StarLife.GIANT / 16 + 1;
        for (int x = cx - r; x <= cx + r; x++) for (int z = cz - r; z <= cz + r; z++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
            if (chunk == null) continue;
            Built built = chunk.getExistingDataOrNull(BUILT);
            // What was here before count was kept is held against all the stars have done since then, once, and from then on against what they do.
            long looked = built == null ? since(level) : built.looked;
            if (built != null && built.at.isEmpty() && time - looked < 1200) {
                if (now > 5) brought(level, chunk, middle, now);
                continue;
            }
            chunk.setData(BUILT, new Built(settle(level, map, chunk, built == null ? Set.of() : built.at, looked, time, middle.y), time));
        }
    }

    /** For the tests: what every star did to a chunk from when it was last looked at until a time, as a star's own look does. y is the height of the star asking. */
    public static void lookAt(ServerLevel level, AbyssMap map, BlockPos p, double y, long time) {
        LevelChunk chunk = level.getChunkAt(p);
        Built built = chunk.getExistingDataOrNull(BUILT);
        if (built != null) chunk.setData(BUILT, new Built(settle(level, map, chunk, built.at, built.looked, time, y), time));
    }

    /** As far as any star's fire goes from its middle, and half a chunk more. */
    private static final double FAR = 8 + Math.max(StarLife.GIANT, StarLife.FLARE);

    /** What's left in a chunk once every star that reaches it has done what it did from looked to time. More than one star can reach a chunk, and it's looked at for all of them at once: every star near enough to what's built, however far above or below the one asking. */
    private static Set<Long> settle(ServerLevel level, AbyssMap map, LevelChunk chunk, Set<Long> built, long looked, long time, double y) {
        // Chokmah's own ground, put back where its stars are (the same as Slabs.virtual there).
        double mx = chunk.getPos().getMiddleBlockX() - Slabs.realX(AbyssMap.CHOKMAH, 0), mz = chunk.getPos().getMiddleBlockZ() - Slabs.realZ(AbyssMap.CHOKMAH, 0);
        Set<Long> left = new HashSet<>(built);
        double lo = y - 400, hi = y + 400;
        for (long l : left) {
            int by = BlockPos.getY(l);
            lo = Math.min(lo, by - FAR);
            hi = Math.max(hi, by + FAR);
        }
        for (AbyssMap.Star o : map.stars(AbyssMap.CHOKMAH, mx - FAR, lo, mz - FAR, mx + FAR, hi, mz + FAR)) {
            Vec3 at = real(o.x(), o.y(), o.z());
            double most = StarLife.most(map, o, looked, time);
            left.removeIf(l -> {
                BlockPos p = BlockPos.of(l);
                if (chunk.getBlockState(p).isAir()) return true;
                if (Vec3.atCenterOf(p).distanceTo(at) > most) return false;
                take(level, p);
                return true;
            });
            if (most > 5) brought(level, chunk, at, most);
        }
        return left;
    }

    private static void brought(ServerLevel level, LevelChunk chunk, Vec3 middle, double reach) {
        LevelChunkSection[] sections = chunk.getSections();
        int low = Math.max(0, chunk.getSectionIndex((int) (middle.y - reach))), high = Math.min(sections.length - 1, chunk.getSectionIndex((int) (middle.y + reach)));
        for (int k = low; k <= high; k++) {
            if (sections[k].hasOnlyAir() || !sections[k].maybeHas(b -> b.is(BROUGHT))) continue;
            int y0 = chunk.getSectionYFromSectionIndex(k) << 4;
            for (int j = 0; j < 4096; j++) {
                if (!sections[k].getBlockState(j & 15, j >> 8, j >> 4 & 15).is(BROUGHT)) continue;
                BlockPos p = chunk.getPos().getBlockAt(j & 15, y0 + (j >> 8), j >> 4 & 15);
                if (Vec3.atCenterOf(p).distanceTo(middle) <= reach) take(level, p);
            }
        }
    }

    /** One block of theirs, and what was in it: all of it burns but what can't, which is left lying where it was. */
    public static void take(ServerLevel level, BlockPos p) {
        // Queequeg's Coffin is the one thing set down that nothing breaks (relics/round-2026-12-30-a.md).
        if (darktorch.relic.QueequegsCoffin.isCoffin(level.getBlockState(p))) return;
        if (level.getBlockEntity(p) instanceof Container c) for (int k = 0; k < c.getContainerSize(); k++) {
            ItemStack stack = c.removeItemNoUpdate(k);
            if (stack.isEmpty()) continue;
            ItemEntity item = new ItemEntity(level, p.getX() + 0.5, p.getY() + 0.3, p.getZ() + 0.5, stack, 0, 0, 0);
            if (stack.canBeHurtBy(level.damageSources().inFire())) RelicRegister.vanished(item);
            else level.addFreshEntity(item);
        }
        level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
        level.sendParticles(ParticleTypes.FLAME, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.02);
    }
}
