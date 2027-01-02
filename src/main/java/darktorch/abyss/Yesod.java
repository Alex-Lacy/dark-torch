package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.YesodMobs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Yesod, the Moon's country: its clock, its tide and what they do to whoever is there. */
public final class Yesod {
    private Yesod() {}

    // ---- The Moon's clock ----

    /** How far the Moon's clock is set on from the world's, on the server and on this client, and what each last made of the time. */
    private static volatile long set, clientSet, last, clientLast;

    /** A dew lantern that's burning: where, and until when by the Moon's clock. */
    public record Lamp(double x, double y, double z, long until) {
        /** How far it holds the ground. */
        public static final double REACH = 5.5;

        public boolean holds(BlockPos pos) {
            double dx = pos.getX() + 0.5 - x, dy = pos.getY() + 0.5 - y, dz = pos.getZ() + 0.5 - z;
            return dx * dx + dy * dy + dz * dz < REACH * REACH;
        }
    }

    private static volatile Lamp[] lamps = {}, clientLamps = {};

    /** The time by the Moon's clock, for whichever side is asking. */
    public static long time(BlockGetter level) {
        if (level instanceof Level l) return l.isClientSide() ? clientLast = l.getGameTime() + clientSet : (last = l.getGameTime() + set);
        // A piece of the world cut out for a mob to find its way over, or for a chunk to be drawn from.
        return client(level) ? clientLast : last;
    }

    public static Lamp[] lamps(BlockGetter level) {
        return (level instanceof Level l ? l.isClientSide() : client(level)) ? clientLamps : lamps;
    }

    /** Set by the client: whether something that isn't a level is one of its own pieces of one. */
    public static java.util.function.Predicate<BlockGetter> drawn = l -> false;

    private static boolean client(BlockGetter level) {
        return drawn.test(level);
    }

    public static void setClient(long on) {
        clientSet = on;
    }

    public static void setClientLamps(Lamp[] now) {
        clientLamps = now;
    }

    static long set() {
        return set;
    }

    static void set(long on) {
        set = on;
    }

    /** What has to be remembered: how far on the Moon's clock has been set, the lanterns that are lit, and what's been built on the Moon's stone. */
    private static final class Almanac extends SavedData {
        private static final Codec<Lamp> LAMP = RecordCodecBuilder.create(i -> i.group(Codec.DOUBLE.fieldOf("x").forGetter(Lamp::x), Codec.DOUBLE.fieldOf("y").forGetter(Lamp::y), Codec.DOUBLE.fieldOf("z").forGetter(Lamp::z), Codec.LONG.fieldOf("until").forGetter(Lamp::until)).apply(i, Lamp::new));
        private static final Codec<Almanac> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("set").forGetter(a -> a.on), LAMP.listOf().optionalFieldOf("lamps", List.of()).forGetter(a -> List.of(lamps)),
                Codec.LONG.listOf().optionalFieldOf("built", List.of()).forGetter(a -> List.copyOf(a.built))).apply(i, Almanac::new));
        private static final SavedDataType<Almanac> TYPE = new SavedDataType<>(DarkTorchMod.id("yesod"), () -> new Almanac(0, List.of(), List.of()), CODEC);
        private long on;
        private final List<Lamp> lit;
        private final Set<Long> built;

        private Almanac(long on, List<Lamp> lit, List<Long> built) {
            this.on = on;
            this.lit = lit;
            this.built = new HashSet<>(built);
        }

        static Almanac of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }
    }

    static void load(ServerLevel level) {
        Almanac a = Almanac.of(level);
        set = a.on;
        lamps = a.lit.toArray(Lamp[]::new);
    }

    /** Forgets everything that belongs to one running world. */
    static void clear() {
        lamps = new Lamp[0];
        phase = -1;
        DOWN.clear();
        HEARD.clear();
        THREADS.clear();
        MARES.clear();
        DREAMT.clear();
        Lashes.clear();
    }

    /** Sets the Moon on to a phase, for whoever is testing: 0 is full, 4 new, and 1.5 halfway through the second. */
    static int moon(CommandSourceStack source, double phase) {
        ServerLevel level = source.getServer().getLevel(Abyss.LEVEL);
        if (level == null) return 0;
        set += Math.floorMod((long) (phase * Moon.PHASE) - time(level), (long) Moon.CYCLE);
        Almanac a = Almanac.of(level);
        a.on = set;
        a.setDirty();
        for (ServerPlayer p : source.getServer().getPlayerList().getPlayers()) AbyssNet.moon(p);
        source.sendSuccess(() -> Component.literal("The Moon is at phase " + phase + "."), false);
        return 1;
    }

    // ---- Each tick ----

    /** The phase at the last tick, or -1 if there hasn't been one. */
    private static int phase = -1;

    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL) return;
        long now = time(level);
        int was = phase;
        phase = Moon.phase(now);
        if (now % 20 == 0) burn(level, now);
        for (ServerPlayer p : level.players()) {
            if (AbyssRules.slab(p) != AbyssMap.YESOD) {
                DOWN.remove(p.getUUID());
                continue;
            }
            if ((now + p.getId()) % 20 == 0 && p.getY() < Slabs.LAND_MAX_Y + 30) {
                var advancement = level.getServer().getAdvancements().get(DarkTorchMod.id("moons_country"));
                if (advancement != null) p.getAdvancements().award(advancement, "reached");
            }
            if (p.isSpectator() || !p.isAlive()) continue;
            darktorch.abyss.mob.AbyssSpawner.tick(level, AbyssLight.map(level), p);
            if (was >= 0 && was != phase) wake(level, p);
            // Where the hunter is it's the hunter's, and in the Eel-mother's hulk it's hers.
            if (!darktorch.fight.Hunter.about(p) && !darktorch.fight.EelMother.about(p)) {
                drowning(level, p);
                if ((now + p.getId()) % 40 == 0) skimming(level, p);
            }
            thread(level, p, now);
            if (now % 5 == 0) nests(level, p, now);
            if ((now + p.getId()) % 20 == 0) Wells.tend(level, p, now);
            if (phase == Moon.NEW && (now + p.getId()) % 300 == 0) phantoms(level, p);
        }
        if (phase == Moon.NEW && now % 40 == 0) crumble(level);
    }

    /** What lived in the rock comes out of it when the rock goes: onto the nearest ground that's still there. */
    private static void nests(ServerLevel level, ServerPlayer p, long now) {
        int next = phase + 1;
        if (next < 2 || next > 4 || Moon.left(now) > Moon.TURNING || level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL || !level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.SPAWN_MONSTERS) || !level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.SPAWN_MOBS)) return;
        var r = level.getRandom();
        for (int k = 0; k < 150; k++) {
            BlockPos at = p.blockPosition().offset(r.nextInt(49) - 24, r.nextInt(21) - 12, r.nextInt(49) - 24);
            if (!AbyssRules.ready(level, at)) continue;
            BlockState s = level.getBlockState(at);
            if (!(s.getBlock() instanceof MoonBlock.Bright b) || s.getValue(MoonBlock.LIES) == Moon.DOOR || b.state(s, at, now, lamps).solid() || !b.state(s, at, now - 10, lamps).solid()) continue;
            if (level.getEntitiesOfClass(YesodMobs.Selenite.class, p.getBoundingBox().inflate(48)).size() >= 4) return;
            BlockPos on = ledge(level, at, now);
            if (on == null || on.distSqr(p.blockPosition()) < 25) continue;
            YesodMobs.SELENITE.get().spawn(level, on, net.minecraft.world.entity.EntitySpawnReason.EVENT);
            return;
        }
    }

    /** Somewhere to stand within a few blocks, on stone that's staying. */
    private static @org.jspecify.annotations.Nullable BlockPos ledge(ServerLevel level, BlockPos near, long now) {
        for (BlockPos at : BlockPos.withinManhattan(near, 5)) {
            BlockState s = level.getBlockState(at);
            if (s.getBlock() instanceof MoonBlock.Bright b && b.state(s, at, now, lamps) == Moon.State.SOLID && level.noCollision(YesodMobs.SELENITE.get().getSpawnAABB(at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5))) return at.above();
        }
        return null;
    }

    /** They're up while there's no Moon at all, and only then. */
    private static void phantoms(ServerLevel level, ServerPlayer p) {
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL || p.isCreative() || p.isSpectator() || !level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.SPAWN_MONSTERS) || !level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.SPAWN_MOBS)) return;
        if (level.getEntitiesOfClass(net.minecraft.world.entity.monster.Phantom.class, p.getBoundingBox().inflate(80)).size() >= 3 || level.getRandom().nextInt(2) == 0) return;
        BlockPos at = p.blockPosition().offset(level.getRandom().nextInt(21) - 10, 22, level.getRandom().nextInt(21) - 10);
        if (level.isEmptyBlock(at)) net.minecraft.world.entity.EntityTypes.PHANTOM.spawn(level, at, net.minecraft.world.entity.EntitySpawnReason.NATURAL);
    }

    // ---- Dew lanterns ----

    static void light(ServerLevel level, BlockPos pos, int ticks) {
        List<Lamp> all = new ArrayList<>(List.of(lamps));
        all.removeIf(l -> BlockPos.containing(l.x, l.y, l.z).equals(pos));
        all.add(new Lamp(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, time(level) + ticks));
        lit(level, all);
    }

    /** Puts out the ones that are spent, and forgets the ones that aren't there. */
    private static void burn(ServerLevel level, long now) {
        if (lamps.length == 0) return;
        List<Lamp> all = new ArrayList<>(List.of(lamps));
        if (all.removeIf(l -> {
            BlockPos pos = BlockPos.containing(l.x, l.y, l.z);
            if (!AbyssRules.ready(level, pos)) return false;
            if (l.until <= now) {
                DewLanternBlock.out(level, pos);
                return true;
            }
            BlockState s = level.getBlockState(pos);
            return !s.is(AbyssBlocks.DEW_LANTERN.get()) || !s.getValue(DewLanternBlock.LIT);
        })) lit(level, all);
    }

    private static void lit(ServerLevel level, List<Lamp> all) {
        lamps = all.toArray(Lamp[]::new);
        Almanac.of(level).setDirty();
        for (ServerPlayer p : level.players()) AbyssNet.lamps(p);
    }

    // ---- What's built on the Moon's stone ----

    private static final int MOST_BUILT = 20000;

    /** Remembers what somebody puts down with nothing under it but the Moon's stone, or something else that's only standing on that. */
    static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL || !(event.getEntity() instanceof Player) || !here(level, event.getPos())) return;
        Almanac a = Almanac.of(level);
        BlockPos pos = event.getPos();
        a.built.remove(pos.asLong());
        BlockState below = level.getBlockState(pos.below());
        boolean firm = !below.isAir() && !(below.getBlock() instanceof MoonBlock) && !a.built.contains(pos.below().asLong());
        if (firm || a.built.size() > MOST_BUILT) return;
        for (Direction d : Direction.values()) if (a.built.contains(pos.relative(d).asLong()) || level.getBlockState(pos.relative(d)).getBlock() instanceof MoonBlock) {
            a.built.add(pos.asLong());
            a.setDirty();
            return;
        }
    }

    /** At the new Moon it all comes down, a little at a time. */
    private static void crumble(ServerLevel level) {
        Almanac a = Almanac.of(level);
        int most = 24;
        for (var it = a.built.iterator(); it.hasNext() && most > 0; ) {
            BlockPos pos = BlockPos.of(it.next());
            if (!AbyssRules.ready(level, pos)) continue;
            it.remove();
            a.setDirty();
            if (level.getBlockState(pos).getBlock() instanceof MoonBlock || level.isEmptyBlock(pos) || darktorch.relic.QueequegsCoffin.isCoffin(level.getBlockState(pos))) continue;
            level.destroyBlock(pos, true);
            most--;
        }
    }

    // ---- Hermit crabs ----

    private static final int ROUND = 44, AWAKE = 26;

    /** Gets up the crabs round a player, each colony going its own way. */
    private static void wake(ServerLevel level, ServerPlayer p) {
        int up = 0;
        BlockPos at = p.blockPosition();
        for (int cx = at.getX() - ROUND >> 4; cx <= at.getX() + ROUND >> 4; cx++) for (int cz = at.getZ() - ROUND >> 4; cz <= at.getZ() + ROUND >> 4; cz++) {
            var chunk = level.getChunkSource().getChunkNow(cx, cz);
            if (chunk == null) continue;
            for (int n = 0; n < chunk.getSectionsCount(); n++) {
                var section = chunk.getSection(n);
                int y0 = level.getSectionYFromSectionIndex(n) << 4;
                if (Math.abs(y0 + 8 - at.getY()) > 40 || section.hasOnlyAir() || !section.maybeHas(s -> s.is(AbyssBlocks.HERMIT_CRAB_SHELL.get()))) continue;
                for (int k = 0; k < 4096 && up < AWAKE; k++) {
                    if (!section.getBlockState(k & 15, k >> 8, k >> 4 & 15).is(AbyssBlocks.HERMIT_CRAB_SHELL.get())) continue;
                    BlockPos shell = new BlockPos((cx << 4) + (k & 15), y0 + (k >> 8), (cz << 4) + (k >> 4 & 15));
                    if (Moon.tide(time(level)) > shell.getY() || !level.getBlockState(shell.above()).isAir()) continue;
                    // One way for all of a colony, and another next time.
                    int way = (int) (AbyssMap.unit(AbyssMap.mix(time(level) / Moon.PHASE, shell.getX() >> 5, 3, shell.getZ() >> 5), 0) * 4);
                    YesodMobs.Crab.rise(level, shell, Direction.from2DDataValue(way), 10 + level.getRandom().nextInt(120));
                    up++;
                }
            }
        }
    }

    /** What the land is at a place, if nothing had been done to it: moonstone or violet rock inside an island, and otherwise air. */
    public static BlockState land(ServerLevel level, BlockPos pos) {
        AbyssMap map = AbyssLight.map(level);
        if (map == null) return Blocks.AIR.defaultBlockState();
        double x = Slabs.virtualX(pos.getX()) + 0.5, z = Slabs.virtualZ(pos.getZ()) + 0.5;
        for (AbyssMap.Island i : map.islands(AbyssMap.YESOD, x, z, x, z, pos.getY() - 30, pos.getY() + 30)) {
            int[] c = AbyssMap.column(i, x, z);
            if (c != null && pos.getY() <= c[0] && pos.getY() >= c[1]) return AbyssMap.hypot(i.x() - x, i.z() - z) < AbyssMap.flat(i) + 4 ? AbyssBlocks.VIOLET_ROCK.get().defaultBlockState() : AbyssBlocks.MOONSTONE.get().defaultBlockState();
        }
        YesodMap.Blob low = YesodMap.best(YesodMap.blobs(map, x, z, x, z), x, z);
        return low != null && YesodMap.land(low, x, z) > 0.2 && pos.getY() <= YesodMap.low(map, low, x, z) && pos.getY() > YesodMap.low(map, low, x, z) - 5 ? AbyssBlocks.VIOLET_ROCK.get().defaultBlockState() : Blocks.AIR.defaultBlockState();
    }

    // ---- What's in the tide ----

    private static final ResourceKey<DamageType> LEVIATHAN = ResourceKey.create(Registries.DAMAGE_TYPE, DarkTorchMod.id("leviathan"));
    /** How long each player has been under, in ticks. It runs back twice as fast as it runs on. */
    private static final Map<UUID, Integer> DOWN = new HashMap<>();
    /** When the eels come, when the other thing is there, how often it's heard on its way, and how long it leaves you over and above the swim up. */
    private static final int EELS = 600, TAKEN = 1200, HEARD_EVERY = 120, SPARE = 240;
    /** Who has heard it. */
    private static final Set<UUID> HEARD = new HashSet<>();

    private static void drowning(ServerLevel level, ServerPlayer p) {
        int down = DOWN.getOrDefault(p.getUUID(), 0);
        if (!AbyssRules.canHurt(p) || under(p) <= 0) {
            HEARD.remove(p.getUUID());
            if (down > 0) DOWN.put(p.getUUID(), Math.max(0, AbyssRules.canHurt(p) ? down - 2 : 0));
            return;
        }
        DOWN.put(p.getUUID(), ++down);
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
        if (down >= EELS && down % 100 == 0 && level.getEntitiesOfClass(YesodMobs.Eel.class, p.getBoundingBox().inflate(40)).size() < 5) {
            double a = level.getRandom().nextDouble() * Math.PI * 2;
            BlockPos at = BlockPos.containing(p.getX() + Math.cos(a) * 16, Math.min(p.getY() + 2, Moon.tide(time(level)) - 3), p.getZ() + Math.sin(a) * 16);
            if (level.isEmptyBlock(at)) YesodMobs.EEL.get().spawn(level, at, net.minecraft.world.entity.EntitySpawnReason.EVENT);
        }
        // First while there's still time to swim up from however deep they are.
        boolean first = TAKEN - down <= under(p) / SWIM + SPARE && HEARD.add(p.getUUID());
        if (first || HEARD.contains(p.getUUID()) && down % HEARD_EVERY == 0) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.yesod.leviathan"));
            p.playSound(net.minecraft.sounds.SoundEvents.WARDEN_HEARTBEAT, 2, 0.5f);
            level.playSound(null, p.getX(), p.getY() - 12, p.getZ(), darktorch.abyss.mob.Voices.LEVIATHAN_NEAR.get(), net.minecraft.sounds.SoundSource.HOSTILE, 4, 0.5f);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 160, 0, false, false));
        }
        if (down >= TAKEN) {
            DOWN.remove(p.getUUID());
            HEARD.remove(p.getUUID());
            level.playSound(null, p.blockPosition(), darktorch.abyss.mob.Voices.LEVIATHAN_STRIKE.get(), net.minecraft.sounds.SoundSource.HOSTILE, 4, 0.4f);
            p.hurtServer(level, new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(LEVIATHAN)), 1000);
        }
    }

    /** Whoever goes low over the tide on wings has eels come up under where they're going. */
    private static void skimming(ServerLevel level, ServerPlayer p) {
        double over = p.getY() - Moon.tide(time(level));
        if (!p.isFallFlying() || over < 0 || over > 8 || !AbyssRules.canHurt(p) || level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
        if (level.getRandom().nextInt(3) != 0 || level.getEntitiesOfClass(YesodMobs.Eel.class, p.getBoundingBox().inflate(48)).size() >= 3) return;
        Vec3 ahead = p.position().add(p.getKnownMovement().scale(30));
        BlockPos at = BlockPos.containing(ahead.x, Moon.tide(time(level)) - 3, ahead.z);
        if (AbyssRules.ready(level, at) && level.isEmptyBlock(at)) YesodMobs.EEL.get().spawn(level, at, net.minecraft.world.entity.EntitySpawnReason.EVENT);
    }

    // ---- The tide ----

    /** How fast you sink in it, and how fast you can swim up, in blocks a tick. */
    private static final double SINK = 0.09, SWIM = 0.075;

    /** How far something's middle is under the face of the tide, or less than nothing above it. */
    public static double under(net.minecraft.world.entity.Entity e) {
        return e.level().dimension() == Abyss.LEVEL && e.getY() > Moon.bed(time(e.level())) && Slabs.slabAt((long) Math.floor(e.getX()), (long) Math.floor(e.getZ())) == AbyssMap.YESOD ? Moon.tide(time(e.level())) - e.getY() - e.getBbHeight() * 0.5 : -1;
    }

    /** Both sides: it's felt where the moving is done. */
    static void held(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.isCreative() || p.isSpectator() || p.isPassenger()) return;
        double deep = under(p);
        if (deep <= 0) return;
        if (p instanceof ServerPlayer s && (p.isFallFlying() || p.getAbilities().flying)) Netzach.ground(s);
        Vec3 v = p.getDeltaMovement();
        p.fallDistance = 0;
        double y = p.isJumping() ? Math.min(Math.min(SWIM, deep * 0.3), v.y + 0.12) : p.onGround() ? v.y : Math.max(v.y * 0.7, -SINK);
        if (p.isJumping() && p.onGround()) y = 0.32;
        p.setDeltaMovement(v.x * 0.86, y, v.z * 0.86);
    }

    /** Whether a place is in Yesod. */
    public static boolean here(BlockGetter level, BlockPos pos) {
        return (!(level instanceof Level l) || l.dimension() == Abyss.LEVEL) && Slabs.slabAt(pos.getX(), pos.getZ()) == AbyssMap.YESOD;
    }

    /** Whether a place is in the country of the ivory gate, where nothing the Moon is said to be doing can be believed. */
    public static boolean ivory(BlockGetter level, BlockPos pos) {
        if (!(level instanceof Level l) || !here(level, pos)) return false;
        AbyssMap map = AbyssLight.map(l);
        return map != null && ivory(map, Slabs.virtualX(pos.getX()), pos.getY(), Slabs.virtualZ(pos.getZ()));
    }

    /** How far the ivory gate's country goes. */
    private static final double COUNTRY = 105;

    public static boolean ivory(AbyssMap map, double x, double y, double z) {
        for (AbyssMap.Island i : map.islands(AbyssMap.YESOD, x - COUNTRY, z - COUNTRY, x + COUNTRY, z + COUNTRY, y - 26, y + 26)) if (i.kind() == AbyssMap.Kind.IVORY && AbyssMap.hypot(i.x() - x, i.z() - z) < COUNTRY && Math.abs(i.y() - y) < 30) return true;
        return false;
    }

    // ---- Dreams ----

    /** A silver thread, to somewhere, for a while. */
    private record Thread(Vec3 to, long until) {}

    private static final Map<UUID, Thread> THREADS = new HashMap<>();
    /** The turn of the Moon each sleeper last dreamt in. */
    private static final Map<UUID, Long> DREAMT = new HashMap<>();
    private static final double DREAMS_REACH = 600;
    /** How long a dream is, and how long its thread lasts. */
    private static final int DREAM = 100, LASTS = 3600;
    private static final Set<AbyssMap.Kind> DREAMT_OF = Set.of(AbyssMap.Kind.GRANARIES, AbyssMap.Kind.STEPWELL, AbyssMap.Kind.DREAMING, AbyssMap.Kind.OBSERVATORY, AbyssMap.Kind.MILLS, AbyssMap.Kind.MOUNT);

    /** Somewhere worth dreaming of: what it is, and where in the real world. */
    record Place(String of, Vec3 at) {}

    /** Somewhere real, not too near. Nothing but the Moon and the sleeper decides which. */
    static @org.jspecify.annotations.Nullable Place place(AbyssMap map, double x, double y, double z, long turn) {
        List<AbyssMap.Island> all = new ArrayList<>();
        for (AbyssMap.Island i : map.islands(AbyssMap.YESOD, x - DREAMS_REACH, z - DREAMS_REACH, x + DREAMS_REACH, z + DREAMS_REACH, Slabs.LAND_MAX_Y - 200, Slabs.LAND_MAX_Y)) {
            double d = AbyssMap.hypot(i.x() - x, i.z() - z);
            if (DREAMT_OF.contains(i.kind()) && d > 90 && d < DREAMS_REACH) all.add(i);
        }
        long h = AbyssMap.mix(map.seed() ^ turn, (long) x, (long) y, (long) z);
        if (all.isEmpty()) return null;
        AbyssMap.Island i = all.get((int) (AbyssMap.unit(h, 2) * all.size()));
        return new Place(i.kind().name().toLowerCase(java.util.Locale.ROOT), new Vec3(i.x() + Slabs.realX(AbyssMap.YESOD, 0), i.y() + 2, i.z() + Slabs.realZ(AbyssMap.YESOD, 0)));
    }

    private static final String FIRST_DREAM = "darktorch_dreamt_of_a_well";

    /** The nearest well that's open now, and will be when somebody has got to it if there's one like that. One that's higher up, or down under the tide's reach, or will have shut by then, counts as further off. */
    private static @org.jspecify.annotations.Nullable Place openWell(ServerLevel level, AbyssMap map, double x, double y, double z) {
        long now = time(level);
        return YesodMap.wells(map, x, z, DREAMS_REACH * 1.5).stream().filter(w -> w.state(now).solid() && AbyssMap.hypot(w.x() - x, w.z() - z) > 24)
                .min(java.util.Comparator.comparingDouble((YesodMap.Well w) -> AbyssMap.hypot(w.x() - x, w.z() - z) + 4 * Math.max(0, w.y() - y) + (w.on() == YesodMap.On.LOW ? 300 : 0) + (w.on() != YesodMap.On.ROCK && !w.state(now + LASTS / 2).solid() ? 400 : 0)))
                .map(w -> new Place("well", new Vec3(w.x() + 0.5 + Slabs.realX(AbyssMap.YESOD, 0), w.y() + 3, w.z() + 0.5 + Slabs.realZ(AbyssMap.YESOD, 0)))).orElse(null);
    }

    /** What a dial says to someone who reads it, who gets a thread to follow there too. */
    static Component dial(ServerPlayer p, ServerLevel level, BlockPos pos, int phase) {
        Component moon = Component.translatable("message.darktorch.yesod.dial." + phase);
        AbyssMap map = AbyssLight.map(level);
        double x = Slabs.virtualX(pos.getX()), z = Slabs.virtualZ(pos.getZ());
        Place well = map == null ? null : openWell(level, map, x, pos.getY(), z);
        if (well == null) return Component.translatable("message.darktorch.yesod.dial.none", moon);
        Vec3 to = well.at.subtract(Vec3.atCenterOf(pos));
        if (ivory(level, pos)) to = to.yRot((float) Math.PI * 0.75f);
        THREADS.put(p.getUUID(), new Thread(Vec3.atCenterOf(pos).add(to), time(level) + LASTS));
        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_RESONATE, net.minecraft.sounds.SoundSource.BLOCKS, 1, 0.8f);
        return Component.translatable("message.darktorch.yesod.dial.well" + (to.y > 24 ? ".up" : to.y < -24 ? ".down" : ""), moon, AbyssRules.about(to.horizontalDistance()), AbyssRules.way(to.x, to.z));
    }

    /** Whether a place is on one of the islands people camp on. The hares keep off those. */
    public static boolean camp(ServerLevel level, BlockPos pos) {
        AbyssMap map = AbyssLight.map(level);
        if (map == null || !here(level, pos)) return false;
        double x = Slabs.virtualX(pos.getX()) + 0.5, z = Slabs.virtualZ(pos.getZ()) + 0.5;
        for (AbyssMap.Island i : map.islands(AbyssMap.YESOD, x - 24, z - 24, x + 24, z + 24, pos.getY() - 24, pos.getY() + 24))
            if (i.kind() == AbyssMap.Kind.CAMP && AbyssMap.hypot(i.x() - x, i.z() - z) < AbyssMap.flat(i) + 4) return true;
        return false;
    }

    /** You can only sleep in a camp, or in the temples that were built for it. */
    private static boolean bed(AbyssMap map, BlockPos cot) {
        double x = Slabs.virtualX(cot.getX()) + 0.5, z = Slabs.virtualZ(cot.getZ()) + 0.5;
        for (AbyssMap.Island i : map.islands(AbyssMap.YESOD, x - 24, z - 24, x + 24, z + 24, cot.getY() - 24, cot.getY() + 24))
            if ((i.kind() == AbyssMap.Kind.CAMP || i.kind() == AbyssMap.Kind.DREAMING || i.kind() == AbyssMap.Kind.IVORY) && AbyssMap.hypot(i.x() - x, i.z() - z) < AbyssMap.flat(i) + 4) return true;
        return false;
    }

    static void sleep(ServerPlayer p, BlockPos cot) {
        ServerLevel level = p.level();
        AbyssMap map = AbyssLight.map(level);
        if (map == null || !here(level, cot)) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.cot.nothing"));
            return;
        }
        if (darktorch.fight.LampEater.slept(p, cot)) return;
        if (!bed(map, cot)) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.cot.restless"));
            return;
        }
        darktorch.fight.WhiteKnight.slept(p, cot);
        if (darktorch.fight.Keeper.dream(p, cot)) return;
        long turn = Math.floorDiv(time(level), (long) Moon.PHASE);
        if (Long.valueOf(turn).equals(DREAMT.get(p.getUUID()))) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.cot.dreamt"));
            return;
        }
        double x = Slabs.virtualX(cot.getX()), z = Slabs.virtualZ(cot.getZ());
        boolean ivory = ivory(level, cot);
        // The first anyone has on this floor is always of a well that's open.
        Place well = ivory || p.getPersistentData().getCompoundOrEmpty(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).getBooleanOr(FIRST_DREAM, false) ? null : openWell(level, map, x, cot.getY(), z);
        Place at = well != null ? well : place(map, x, cot.getY(), z, turn);
        if (at == null) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.cot.nothing"));
            return;
        }
        if (well != null) {
            net.minecraft.nbt.CompoundTag kept = p.getPersistentData().getCompoundOrEmpty(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG);
            kept.putBoolean(FIRST_DREAM, true);
            p.getPersistentData().put(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG, kept);
        }
        DREAMT.put(p.getUUID(), turn);
        Vec3 to = at.at;
        if (ivory) {
            // Somewhere there isn't anything, as sure as the others.
            double a = AbyssMap.unit(AbyssMap.mix(turn, cot.getX(), cot.getY(), cot.getZ()), 5) * Math.PI * 2;
            to = Vec3.atCenterOf(cot).add(Math.cos(a) * 420, 0, Math.sin(a) * 420);
        }
        p.teleportTo(cot.getX() + 0.5, cot.getY() + 0.55, cot.getZ() + 0.5);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, DREAM, 6, false, false));
        THREADS.put(p.getUUID(), new Thread(to, time(level) + DREAM + LASTS));
        AbyssNet.dream(p, ivory ? "mount" : at.of, !ivory);
        level.playSound(null, cot, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_RESONATE, net.minecraft.sounds.SoundSource.BLOCKS, 1, 0.6f);
        if (ivory) MARES.put(p.getUUID(), time(level) + DREAM);
    }

    /** Sleepers in the wrong country, and when they wake up. */
    private static final Map<UUID, Long> MARES = new HashMap<>();
    private static final DustParticleOptions SILVER = new DustParticleOptions(0xA9B8FF, 0.95f);

    private static void thread(ServerLevel level, ServerPlayer p, long now) {
        Long mare = MARES.get(p.getUUID());
        if (mare != null && now >= mare) {
            MARES.remove(p.getUUID());
            if (level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL) YesodMobs.Mare.on(level, p);
        }
        Thread t = THREADS.get(p.getUUID());
        if (t == null || now % 3 != 0) return;
        Vec3 from = p.getEyePosition().add(0, -0.1, 0), way = t.to.subtract(from);
        if (now > t.until || way.horizontalDistance() < 16) {
            THREADS.remove(p.getUUID());
            return;
        }
        if (t.until - now > LASTS) return;
        // It hangs in the air ahead of you, and sways: at the height of the eyes, where there is sky behind it and not white ground.
        Vec3 dir = way.normalize(), side = new Vec3(-dir.z, 0, dir.x).normalize();
        for (int k = 0; k < 16; k++) {
            double d = 1.6 + k * 0.7 + now % 9 / 9.0 * 0.7, sway = Math.sin(now * 0.05 + d * 0.8) * 0.12 * Math.min(1, d / 5);
            Vec3 at = from.add(dir.scale(d)).add(side.scale(sway)).add(0, Math.sin(d * 0.5 + now * 0.03) * 0.1, 0);
            level.sendParticles(p, SILVER, true, false, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
    }
}
