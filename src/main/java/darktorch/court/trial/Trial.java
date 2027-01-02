package darktorch.court.trial;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import darktorch.abyss.Gevurah;
import darktorch.abyss.mob.GevurahMobs;
import darktorch.court.Accuser;
import darktorch.court.Court;
import darktorch.court.Executioner;
import darktorch.court.Seraph;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.MinecartItem;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Gevurah's trial by combat (abyss-gevurah-spec.md section 11, gevurah-boss-trial.md section 0). Strike a ring's gong and you alone go into an arena
 * of your own, in a small level that holds only arenas, one cell to a fight. Five seconds to get your bearings, then round one. Between rounds the
 * gates stay shut and a gong and an open door appear: the gong for the next round, the door to leave with your winnings, which wait in the chest by
 * the ring's gong for you alone. Die, or leave the game, and every winning is lost; what you carried comes out at the ring. No way out mid-round.
 *
 * <p>Rounds 1 to 3 are built. Rounds 4 and 5 (the Accuser and the Executioner) come with the bosses.
 */
public final class Trial {
    private Trial() {}

    public static final ResourceKey<Level> ARENA = ResourceKey.create(Registries.DIMENSION, DarkTorchMod.id("trial"));
    /** Ticks to get your bearings; ticks between round 3's arrivals; the last round there is yet. */
    public static final int LOAD = 100, TRICKLE = 60, LAST = 5, CELL = 256, ARENA_Y = 100;
    /** How long until the same player may try the same ring again: 7 real days. */
    public static final long AGAIN = 7L * 24 * 60 * 60 * 1000;
    public static final String TAG = "darktorch_trial", FROM = "darktorch_trial_from";

    public static final int LOADING = 0, FALLING = 1, FIGHTING = 2, BETWEEN = 3;

    /** One player's trial. */
    public static final class Fight {
        public final UUID who;
        public final Arena arena;
        final ResourceKey<Level> ringLevel;
        final BlockPos gong;
        final int cell;
        int round, phase = LOADING, ticks;
        boolean dead;
        final List<ItemStack> winnings = new ArrayList<>();
        final Set<UUID> mobs = new HashSet<>(), wave = new HashSet<>();
        int waves, spawned, gateTurn;
        long nextSpawn;
        /** Round 4: the Accuser, his next husk and Seraph, and when the living Seraph came. */
        @Nullable Accuser accuser;
        long nextHusk, nextSeraph, seraphSince;
        /** Blocks placed in rounds 4 and 5, and when. */
        final Map<BlockPos, Long> placed = new HashMap<>();

        Fight(UUID who, Arena arena, ResourceKey<Level> ringLevel, BlockPos gong, int cell) {
            this.who = who;
            this.arena = arena;
            this.ringLevel = ringLevel;
            this.gong = gong.immutable();
            this.cell = cell;
        }

        public int round() { return round; }
        @Nullable Executioner executioner;
        /** The round's boss while he lives. Held by the fight itself, so he is found even before his chunk is fully loaded. */
        @Nullable public Executioner executioner() { return executioner != null && executioner.isAlive() && !executioner.isRemoved() ? executioner : null; }
        @Nullable public Accuser accuser() { return accuser != null && accuser.isAlive() && !accuser.isRemoved() ? accuser : null; }
        public int phase() { return phase; }
        public List<ItemStack> winnings() { return List.copyOf(winnings); }
    }

    private static final Map<UUID, Fight> FIGHTS = new LinkedHashMap<>();

    @Nullable
    public static Fight of(Player p) {
        return FIGHTS.get(p.getUUID());
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(Trial::tick);
        gameBus.addListener(Trial::looking);
        gameBus.addListener(Trial::died);
        gameBus.addListener(Trial::placed);
        gameBus.addListener(Trial::usingItem);
        gameBus.addListener(Trial::usingOnBlock);
        gameBus.addListener(Trial::drops);
        gameBus.addListener(Trial::loggedOut);
        gameBus.addListener(Trial::loggedIn);
    }

    /** Whether a level is the arenas' own. */
    public static boolean arena(Level level) {
        return level.dimension() == ARENA;
    }

    // ---- The ring ----

    /** When each player last tried each ring, in real time. */
    static final class Ledger extends SavedData {
        private static final Codec<Ledger> CODEC = Codec.unboundedMap(Codec.STRING, Codec.LONG).xmap(Ledger::new, l -> Map.copyOf(l.times));
        private static final SavedDataType<Ledger> TYPE = new SavedDataType<>(DarkTorchMod.id("gevurah_trials"), () -> new Ledger(Map.of()), CODEC);
        private final Map<String, Long> times;

        private Ledger(Map<String, Long> times) {
            this.times = new HashMap<>(times);
        }

        static Ledger of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }

        static String key(Player p, BlockPos gong) {
            return p.getStringUUID() + " " + gong.toShortString();
        }

        long get(String key) { return times.getOrDefault(key, 0L); }

        void put(String key, long time) {
            times.put(key, time);
            setDirty();
        }
    }

    /** Whether a ring's gong has its trial running. */
    public static boolean inSession(ResourceKey<Level> level, BlockPos gong) {
        return FIGHTS.values().stream().anyMatch(f -> f.ringLevel == level && f.gong.equals(gong));
    }

    /** A gong is struck: at a ring, to begin; in an arena between rounds, for the next round. */
    static void struck(ServerLevel level, BlockPos pos, ServerPlayer p) {
        Fight mine = of(p);
        if (mine != null && mine.arena.level == level && mine.arena.inside(Vec3.atCenterOf(pos))) {
            if (mine.phase == BETWEEN && mine.round < LAST) begin(mine, mine.round + 1);
            return;
        }
        if (mine != null) return;
        if (inSession(level.dimension(), pos)) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.trial.session"));
            return;
        }
        long last = Ledger.of(level).get(Ledger.key(p, pos)), wait = last + AGAIN - System.currentTimeMillis();
        if (last > 0 && wait > 0) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.trial.wait", Math.max(1, wait / 3_600_000)));
            return;
        }
        ServerLevel arenas = level.getServer().getLevel(ARENA);
        if (arenas == null) return;
        int cell = 0;
        while (cellTaken(cell)) cell++;
        start(p, level, pos, arenas, new BlockPos(cell * CELL, ARENA_Y, 0), cell);
    }

    private static boolean cellTaken(int cell) {
        return FIGHTS.values().stream().anyMatch(f -> f.cell == cell && arena(f.arena.level));
    }

    /** Begins a trial: builds the arena, takes the player in, and starts the 5 seconds' grace. Public for tests, which use any level. */
    public static Fight start(ServerPlayer p, ServerLevel ring, BlockPos gong, ServerLevel arenas, BlockPos middle, int cell) {
        Arena a = new Arena(arenas, middle);
        a.wipe();
        a.build();
        Fight f = new Fight(p.getUUID(), a, ring.dimension(), gong, cell);
        FIGHTS.put(p.getUUID(), f);
        Vec3 back = back(ring, gong);
        CompoundTag from = new CompoundTag();
        from.putString("level", ring.dimension().identifier().toString());
        from.putDouble("x", back.x);
        from.putDouble("y", back.y);
        from.putDouble("z", back.z);
        p.getPersistentData().put(FROM, from);
        ring.playSound(null, gong, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2f, 0.5f);
        Vec3 in = a.entry();
        p.teleportTo(arenas, in.x, in.y, in.z, Set.of(), 180, 0, true);
        p.sendSystemMessage(Component.translatable("message.darktorch.trial.begin"), true);
        return f;
    }

    /** Where someone stands again at the ring: beside the gong, on clear ground. */
    static Vec3 back(ServerLevel ring, BlockPos gong) {
        for (int r = 2; r <= 4; r++)
            for (BlockPos at : List.of(gong.south(r), gong.north(r), gong.east(r), gong.west(r)))
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos p = at.above(dy);
                    if (ring.getBlockState(p).isAir() && ring.getBlockState(p.above()).isAir() && !ring.getBlockState(p.below()).getCollisionShape(ring, p.below()).isEmpty())
                        return Vec3.atBottomCenterOf(p);
                }
        return Vec3.atBottomCenterOf(gong.above());
    }

    /** For tests: the door out, and a gong struck. */
    public static void leaveForTest(ServerPlayer p) { leave(p); }
    public static void strikeForTest(ServerLevel level, BlockPos pos, ServerPlayer p) { struck(level, pos, p); }

    /** The door out, between rounds. */
    static void leave(ServerPlayer p) {
        Fight f = of(p);
        if (f == null) return;
        // Before the kneeling Executioner the door stands open too: walking out leaves round 5 unwon, with the earlier winnings kept.
        boolean declined = f.round == 5 && f.executioner() != null && f.executioner().kneeling();
        if (f.phase != BETWEEN && !declined) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.trial.no_way_out"));
            return;
        }
        end(p.level().getServer(), f, true);
    }

    /** Ends a trial. Won (walked out between rounds): the winnings go in the ring's chest, and the ring waits 7 days for them. */
    public static void end(MinecraftServer server, Fight f, boolean won) {
        FIGHTS.remove(f.who);
        ServerPlayer p = server.getPlayerList().getPlayer(f.who);
        ServerLevel ring = server.getLevel(f.ringLevel);
        if (won && ring != null) {
            Ledger.of(ring).put(f.who + " " + f.gong.toShortString(), System.currentTimeMillis());
            TrialBlocks.Rewards box = rewards(ring, f.gong);
            if (box != null && !f.winnings.isEmpty()) box.add(f.who, f.winnings);
            if (box == null) forfeit(f);
        } else forfeit(f);
        if (p != null && p.isAlive() && p.level() == f.arena.level && ring != null) {
            Vec3 back = back(ring, f.gong);
            p.teleportTo(ring, back.x, back.y, back.z, Set.of(), p.getYRot(), p.getXRot(), true);
            if (won) p.sendSystemMessage(Component.translatable(f.winnings.isEmpty() ? "message.darktorch.trial.left" : "message.darktorch.trial.won"), true);
        }
        if (p != null) {
            p.getPersistentData().remove(FROM);
            TrialMusic.over(p);
        }
        f.arena.wipe();
    }

    /** The rewards chest beside a ring's gong. */
    @Nullable
    static TrialBlocks.Rewards rewards(ServerLevel ring, BlockPos gong) {
        for (BlockPos at : BlockPos.betweenClosed(gong.offset(-4, -2, -4), gong.offset(4, 2, 4)))
            if (ring.getBlockEntity(at) instanceof TrialBlocks.Rewards r) return r;
        return null;
    }

    // ---- The rounds ----

    static void begin(Fight f, int round) {
        f.round = round;
        f.ticks = 0;
        f.mobs.clear();
        f.wave.clear();
        f.waves = f.spawned = 0;
        f.arena.clearBetween();
        f.phase = round >= 2 ? FALLING : FIGHTING;
        if (f.phase == FIGHTING) opening(f);
    }

    /** Starts a round at once, as if the earlier ones were fought: for tests. */
    public static void skipTo(Fight f, int round) {
        f.arena.fallTo(round);
        f.round = round;
        f.ticks = 0;
        f.mobs.clear();
        f.wave.clear();
        f.waves = f.spawned = 0;
        f.arena.clearBetween();
        f.phase = FIGHTING;
        if (round == 2) f.arena.channels();
        opening(f);
    }

    /** What comes at the start of a round. */
    private static void opening(Fight f) {
        ServerLevel level = f.arena.level;
        level.playSound(null, f.arena.middle, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 2f, 0.7f);
        switch (f.round) {
            case 1 -> wave(f);
            case 2 -> {
                // One Wither Archer at the far side, three blazes on the perches.
                Player p = player(f);
                int far = 0;
                double best = -1;
                for (int k = 0; k < Arena.GATES; k++) {
                    double d = p == null ? k : f.arena.gate(k).distanceTo(p.position());
                    if (d > best) {
                        best = d;
                        far = k;
                    }
                }
                spawn(f, GevurahMobs.ARCHER.get(), f.arena.gate(far), 0);
                for (int k : Arena.PERCHES) spawn(f, darktorch.abyss.mob.GevurahFires.BLAZE.get(), f.arena.perch(k), 30);
            }
            case 3 -> {
                spawn(f, Court.BAILIFF.get(), f.arena.gate(0), 0);
                spawn(f, Court.BAILIFF.get(), f.arena.gate(2), 0);
                spawn(f, GevurahMobs.CREEPER.get(), f.arena.gate(1), 0);
                spawn(f, GevurahMobs.CREEPER.get(), f.arena.gate(3), 0);
                f.nextSpawn = f.arena.level.getGameTime() + TRICKLE;
            }
            case 4 -> {
                // He stands behind the block with his back to you, and turns on the third knock.
                Accuser a = (Accuser) spawn(f, Court.ACCUSER.get(), Vec3.atBottomCenterOf(f.arena.middle).add(0, 0, -2.5), 0);
                a.court(f.arena);
                Player p = player(f);
                if (p != null) a.accuse(p);
                f.accuser = a;
                long now = level.getGameTime();
                f.nextHusk = now + WITNESS_EVERY;
                f.nextSeraph = now + SERAPH_EVERY;
            }
            case 5 -> {
                // The gate chain, then footsteps that shake the floor. He calls nothing.
                Player p = player(f);
                int far = 0;
                double best = -1;
                for (int k = 0; k < Arena.GATES; k++) {
                    double d = p == null ? k : f.arena.gate(k).distanceTo(p.position());
                    if (d > best) {
                        best = d;
                        far = k;
                    }
                }
                level.playSound(null, BlockPos.containing(f.arena.gate(far)), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2.4f, 0.4f);
                // The axe in the block is his.
                level.setBlockAndUpdate(f.arena.middle, TrialBlocks.CHOPPING_BLOCK.get().defaultBlockState().setValue(TrialBlocks.ChoppingBlock.AXE, false));
                Executioner e = (Executioner) spawn(f, Court.EXECUTIONER.get(), f.arena.gate(far), 0);
                e.court(f.arena);
                if (p != null) e.accuse(p);
                f.executioner = e;
            }
            default -> {}
        }
    }

    /** Round 4's witnesses: a War Husk every 4 s, at most 8; a Seraph every 40 s, at most one, and while it lives no husk for up to 25 s. */
    public static final int WITNESS_EVERY = 80, WITNESSES = 8, SERAPH_EVERY = 800, SERAPH_HUSH = 500, BURN_PLACED = 80;

    private static void witnesses(Fight f, long now) {
        ServerLevel level = f.arena.level;
        int husks = 0;
        Seraph seraph = null;
        for (UUID id : f.mobs)
            if (level.getEntity(id) instanceof Mob m && m.isAlive()) {
                if (m instanceof Seraph s) seraph = s;
                else if (!(m instanceof Accuser)) husks++;
            }
        if (seraph == null && now >= f.nextSeraph) {
            spawn(f, Court.SERAPH.get(), f.arena.gate(f.gateTurn++ % Arena.GATES), 0);
            f.seraphSince = now;
            f.nextSeraph = now + SERAPH_EVERY;
            return;
        }
        boolean hushed = seraph != null && now - f.seraphSince < SERAPH_HUSH;
        if (now >= f.nextHusk && husks < WITNESSES && !hushed) {
            spawn(f, GevurahMobs.HUSK.get(), f.arena.gate(f.gateTurn++ % Arena.GATES), 0);
            f.nextHusk = now + WITNESS_EVERY;
        }
    }

    /** For tests: the witnesses are due now. */
    public static void witnessesNow(Fight f) {
        f.nextHusk = f.nextSeraph = f.arena.level.getGameTime();
    }

    /** For tests: a block placed by the challenger. */
    public static void placeForTest(ServerPlayer p, BlockPos at, net.minecraft.world.level.block.state.BlockState state) {
        p.level().setBlock(at, state, 3);
        if (of(p) != null && of(p).round >= 4 && of(p).phase == FIGHTING) of(p).placed.put(at.immutable(), p.level().getGameTime());
    }

    /** Placed blocks burn away 4 s after placing, in rounds 4 and 5. */
    private static void burnOld(Fight f, long now) {
        f.placed.entrySet().removeIf(e -> {
            if (now - e.getValue() < BURN_PLACED) return false;
            burn(f.arena.level, e.getKey());
            return true;
        });
    }

    private static void burn(ServerLevel level, BlockPos at) {
        if (level.getBlockState(at).isAir()) return;
        level.removeBlock(at, false);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 8, 0.3, 0.3, 0.3, 0.01);
        level.playSound(null, at, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.4f);
    }

    /** A pillar or a chain goes through placed blocks and destroys them. */
    public static void burnPlaced(ServerLevel level, Vec3 at, double r, double top) {
        for (Fight f : FIGHTS.values())
            if (f.arena.level == level)
                f.placed.keySet().removeIf(b -> {
                    boolean in = Math.hypot(b.getX() + 0.5 - at.x, b.getZ() + 0.5 - at.z) <= r + 0.5 && b.getY() >= at.y - 1 && b.getY() <= top;
                    if (in) burn(level, b);
                    return in;
                });
    }

    /** Round 1's waves: 8 War Husks from all five gates. */
    private static void wave(Fight f) {
        f.wave.clear();
        for (int n = 0; n < 8; n++) f.wave.add(spawn(f, GevurahMobs.HUSK.get(), f.arena.gate(f.gateTurn++ % Arena.GATES), 0).getUUID());
        f.waves++;
    }

    /** Round 3's trickle, in this order, with a Seraph as the eighth. */
    private static EntityType<? extends Mob> trickle(int n) {
        if (n == 7) return Court.SERAPH.get();
        return switch (n % 4) {
            case 0, 2 -> GevurahMobs.HUSK.get();
            case 1 -> Court.BAILIFF.get();
            default -> GevurahMobs.CREEPER.get();
        };
    }

    public static final int TRICKLE_COUNT = 12;

    /** What round 3's trickle sends as its nth arrival, from 0. */
    public static EntityType<? extends Mob> trickleAt(int n) {
        return trickle(n);
    }

    private static Mob spawn(Fight f, EntityType<? extends Mob> type, Vec3 at, double health) {
        ServerLevel level = f.arena.level;
        Mob m = type.create(level, EntitySpawnReason.TRIGGERED);
        if (m == null) throw new IllegalStateException("no " + type);
        Vec3 to = Vec3.atBottomCenterOf(f.arena.middle).subtract(at);
        float yaw = (float) (Math.atan2(to.z, to.x) * 180 / Math.PI) - 90;
        if (type == Court.SERAPH.get()) at = at.add(0, 8, 0);
        m.snapTo(at.x, at.y, at.z, yaw, 0);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(m.blockPosition()), EntitySpawnReason.TRIGGERED, null);
        if (health > 0) {
            m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
            m.setHealth(m.getMaxHealth());
        }
        m.setPersistenceRequired();
        m.addTag(TAG);
        level.addFreshEntity(m);
        Player p = player(f);
        if (p != null) m.setTarget(p);
        f.mobs.add(m.getUUID());
        level.playSound(null, BlockPos.containing(at), SoundEvents.IRON_DOOR_OPEN, SoundSource.HOSTILE, 1f, 0.6f);
        return m;
    }

    @Nullable
    private static ServerPlayer player(Fight f) {
        return f.arena.level.getServer().getPlayerList().getPlayer(f.who);
    }

    private static int alive(Fight f, Set<UUID> of) {
        int n = 0;
        for (UUID id : of) if (f.arena.level.getEntity(id) instanceof Mob m && m.isAlive()) n++;
        return n;
    }

    /** Living things the round waits for: its own, and any Golachab raised in it. */
    public static int left(Fight f) {
        int n = alive(f, f.mobs);
        for (Entity e : f.arena.level.getEntities((Entity) null, f.arena.box(), e -> e instanceof Mob && e.isAlive() && Gevurah.burner(e) && !e.entityTags().contains(TAG))) n++;
        return n;
    }

    private static void tickFight(MinecraftServer server, Fight f) {
        ServerPlayer p = server.getPlayerList().getPlayer(f.who);
        if (f.dead || p == null || !p.isAlive() || p.level() != f.arena.level) {
            end(server, f, false);
            return;
        }
        f.ticks++;
        TrialMusic.tick(f, p);
        ServerLevel level = f.arena.level;
        if (f.ticks % 20 == 0) Gevurah.arena(p);
        // Nobody gets out over the wall or under the floor.
        if (!f.arena.inside(p.position())) {
            Vec3 in = f.arena.entry();
            p.teleportTo(level, in.x, in.y, in.z, Set.of(), p.getYRot(), p.getXRot(), true);
        }
        switch (f.phase) {
            case LOADING -> {
                if (f.ticks >= LOAD) begin(f, 1);
            }
            case FALLING -> {
                f.arena.rumble(f.round, f.ticks);
                if (f.ticks >= Arena.FALL_WARNING) {
                    f.arena.fall(f.round);
                    if (f.round == 2) f.arena.channels();
                    f.phase = FIGHTING;
                    f.ticks = 0;
                    opening(f);
                }
            }
            case FIGHTING -> {
                long now = level.getGameTime();
                if (f.round == 1 && f.waves < 3 && alive(f, f.wave) <= 4) wave(f);
                if (f.round == 3 && f.spawned < TRICKLE_COUNT && (now >= f.nextSpawn || left(f) == 0)) {
                    spawn(f, trickle(f.spawned), f.arena.gate(f.gateTurn++ % Arena.GATES), 0);
                    f.spawned++;
                    f.nextSpawn = now + TRICKLE;
                }
                if (f.round == 4 && f.accuser() != null) witnesses(f, now);
                if (f.round >= 4) burnOld(f, now);
                boolean more = f.round == 1 ? f.waves < 3 : f.round == 3 ? f.spawned < TRICKLE_COUNT : f.round == 4 ? f.accuser() != null : f.round == 5 && f.executioner() != null;
                if (!more && left(f) == 0) won(f, p);
            }
            default -> {}
        }
    }

    /** A round won: its winnings are added, and the gong and the door appear. */
    private static void won(Fight f, ServerPlayer p) {
        f.phase = BETWEEN;
        ServerLevel level = f.arena.level;
        var table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, DarkTorchMod.id("trial/round" + f.round)));
        f.winnings.addAll(table.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(f.arena.middle)).create(LootContextParamSets.CHEST)));
        // The Arrest is the round of the Bailiffs' chains, and sometimes a link of another chain is among them.
        if (f.round == 3 && level.getRandom().nextFloat() < LINK) link(f);
        f.arena.between(f.round < LAST);
        level.playSound(null, f.arena.middle, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 2f, 0.8f);
        p.sendSystemMessage(Component.translatable(f.round < LAST ? "message.darktorch.trial.round_won" : "message.darktorch.trial.last_won", f.round), false);
    }

    /** How often the third round's winnings have Gevurah's Link of the Golden Chain in them, while nobody has it. */
    private static final float LINK = 0.5f;
    private static final Identifier GOLDEN_LINK = DarkTorchMod.id("golden_link_gevurah");

    private static void link(Fight f) {
        net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(GOLDEN_LINK).filter(i -> darktorch.relic.RelicRegister.of(f.arena.level).claim(i)).ifPresent(i -> f.winnings.add(darktorch.relic.RelicRegister.of(f.arena.level).again(i)));
    }

    /** Winnings that are lost: a relic among them can be found again. */
    private static void forfeit(Fight f) {
        for (ItemStack s : f.winnings) if (s.getItem() instanceof darktorch.relic.RelicItem r && r.unique) darktorch.relic.RelicRegister.of(f.arena.level).lost(r);
    }

    // ---- Events ----

    private static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        for (Fight f : List.copyOf(FIGHTS.values())) tickFight(server, f);
        ServerLevel arenas = server.getLevel(ARENA);
        // The Golachabs raised in an arena rise there.
        if (arenas != null && FIGHTS.values().stream().anyMatch(f -> f.arena.level == arenas)) Gevurah.tick(arenas);
    }

    /** Over the gong: "Begin trial by combat?", or "A trial is in session." */
    private static void looking(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || (p.tickCount + p.getId()) % 5 != 0) return;
        if (!(p.pick(4.5, 1, false) instanceof BlockHitResult hit) || !p.level().getBlockState(hit.getBlockPos()).is(TrialBlocks.GONG.get())) return;
        Fight f = of(p);
        String says = f != null ? (f.phase == BETWEEN ? "message.darktorch.trial.next" : "message.darktorch.trial.session")
                : inSession(p.level().dimension(), hit.getBlockPos()) ? "message.darktorch.trial.session" : "message.darktorch.trial.ask";
        p.sendOverlayMessage(Component.translatable(says));
    }

    private static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && of(p) != null) of(p).dead = true;
        // Round 4: every witness you kill is a charge against you.
        if (event.getEntity().entityTags().contains(TAG) && !(event.getEntity() instanceof Accuser) && event.getSource().getEntity() instanceof ServerPlayer p && of(p) != null
                && of(p).round == 4 && of(p).accuser() instanceof Accuser a) a.charged(p, event.getEntity());
    }

    /** In rounds 4 and 5 what you place burns away after 4 s. */
    private static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || of(p) == null || of(p).round < 4 || of(p).phase != FIGHTING) return;
        of(p).placed.put(event.getPos().immutable(), p.level().getGameTime());
    }

    /** No liquids, boats or minecarts in an arena. */
    private static boolean banned(ItemStack stack) {
        return stack.getItem() instanceof BucketItem || stack.getItem() instanceof BoatItem || stack.getItem() instanceof MinecartItem
                || stack.getItem() instanceof net.minecraft.world.item.SolidBucketItem || stack.getItem() instanceof net.minecraft.world.item.MobBucketItem;
    }

    private static void usingItem(PlayerInteractEvent.RightClickItem event) {
        if (of(event.getEntity()) != null && banned(event.getItemStack())) event.setCanceled(true);
    }

    private static void usingOnBlock(PlayerInteractEvent.RightClickBlock event) {
        if (of(event.getEntity()) != null && banned(event.getItemStack())) event.setCanceled(true);
    }

    /** What you carried comes out at the ring. */
    private static void drops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || of(p) == null) return;
        Fight f = of(p);
        ServerLevel ring = p.level().getServer().getLevel(f.ringLevel);
        if (ring == null) return;
        Vec3 back = back(ring, f.gong);
        for (ItemEntity drop : event.getDrops()) ring.addFreshEntity(new ItemEntity(ring, back.x, back.y + 0.5, back.z, drop.getItem().copy()));
        event.getDrops().clear();
    }

    /** Leaving the game in a trial loses it. */
    private static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && of(p) != null) end(p.level().getServer(), of(p), false);
    }

    /** Back in the game after a trial that ended without you: you come back at the ring. */
    private static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || of(p) != null) return;
        CompoundTag from = p.getPersistentData().getCompoundOrEmpty(FROM);
        if (from.isEmpty()) return;
        p.getPersistentData().remove(FROM);
        ServerLevel ring = p.level().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(from.getStringOr("level", "minecraft:overworld"))));
        if (ring != null) p.teleportTo(ring, from.getDoubleOr("x", 0), from.getDoubleOr("y", 100), from.getDoubleOr("z", 0), Set.of(), p.getYRot(), p.getXRot(), true);
    }
}
