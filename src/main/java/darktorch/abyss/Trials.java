package darktorch.abyss;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import darktorch.abyss.Hearts.Heart;
import darktorch.abyss.mob.Malach;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The three courts of a living city. Light a court's bowl and its own angels step down to wrestle, inside a ring of
 * light that lets nobody go; put them all on their knees and one of the three lamps over the crypt's door is lit. With
 * all three lit, the door opens once.
 */
public final class Trials {
    private Trials() {}

    /** How long a lamp stays lit, how long the door stands open, and how long until a court will have you again. */
    private static final int LAMP_FOR = 72000, OPEN_FOR = 1200, LONGEST = 6000;
    private static final long AGAIN = 3L * 24 * 60 * 60 * 1000;
    private static final double RING = 14;
    private static final int RING_HIGH = 6;

    private static final class Trial {
        final BlockPos bowl;
        final Heart heart;
        final int court;
        final List<Malach> angels;
        final java.util.Set<java.util.UUID> wrestlers = new java.util.HashSet<>();
        int age;

        Trial(BlockPos bowl, Heart heart, int court, List<Malach> angels) {
            this.bowl = bowl;
            this.heart = heart;
            this.court = court;
            this.angels = angels;
        }
    }

    /** What outlasts a restart: when each lamp goes out (in game time), and when each player may try a court again (in real time). */
    static final class Ledger extends SavedData {
        private static final Codec<Ledger> CODEC = Codec.unboundedMap(Codec.STRING, Codec.LONG).xmap(Ledger::new, l -> Map.copyOf(l.times));
        private static final SavedDataType<Ledger> TYPE = new SavedDataType<>(DarkTorchMod.id("tiferet_trials"), () -> new Ledger(Map.of()), CODEC);
        private final Map<String, Long> times;

        private Ledger(Map<String, Long> times) {
            this.times = new HashMap<>(times);
        }

        static Ledger of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }

        long get(String key) {
            return times.getOrDefault(key, 0L);
        }

        void put(String key, long time) {
            if (time == 0) times.remove(key);
            else times.put(key, time);
            setDirty();
        }
    }

    private static final Map<ServerLevel, Map<BlockPos, Trial>> RUNNING = new WeakHashMap<>();
    private static final Map<ServerLevel, Map<Heart, Long>> OPEN = new WeakHashMap<>();

    private static Map<BlockPos, Trial> running(ServerLevel level) {
        return RUNNING.computeIfAbsent(level, l -> new HashMap<>());
    }

    private static String lamp(Heart h, int court) {
        return "lamp " + h.key() + " " + court;
    }

    private static String done(Player p, Heart h, int court) {
        return "done " + p.getStringUUID() + " " + h.key() + " " + court;
    }

    static boolean lit(ServerLevel level, Heart h, int court) {
        return !Nights.out(level, h, court) && Ledger.of(level).get(lamp(h, court)) > level.getGameTime();
    }

    /** The court a position is in or beside: 0 to 2, or -1. */
    static int court(Heart h, BlockPos pos) {
        Vec3 v = Slabs.virtual(Vec3.atCenterOf(pos));
        double[] in = h.in(v.x - 0.5, v.z - 0.5);
        for (CityPlan.Lot l : CityPlan.of(h).lots) if (l.type() == CityPlan.Type.COURT && Math.hypot(l.u() - in[0], l.v() - in[1]) < 18) return l.number();
        return -1;
    }

    static boolean won(ServerLevel level, Player p, Heart h, BlockPos near) {
        int court = court(h, near);
        return court >= 0 && Ledger.of(level).get(done(p, h, court)) > 0;
    }

    static boolean won(ServerLevel level, Player p, Heart h, int court) {
        return Ledger.of(level).get(done(p, h, court)) > 0;
    }

    /** Somebody has held on till morning, and the door in the floor opens to them without being knocked at. */
    static void opens(ServerLevel level, Heart h) {
        for (int k = 0; k < 3; k++) Ledger.of(level).put(lamp(h, k), 0);
        OPEN.computeIfAbsent(level, l -> new HashMap<>()).put(h, level.getGameTime() + OPEN_FOR);
        swing(level, h, true);
        level.playSound(null, door(h), SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.2f, 0.7f);
    }

    private static void say(Player p, String what, Object... with) {
        p.sendOverlayMessage(Component.translatable("message.darktorch.tiferet." + what, with));
    }

    // ---- The trial ----

    static void light(ServerLevel level, BlockPos bowl, Player player) {
        Heart h = Tiferet.country(level, Vec3.atCenterOf(bowl));
        int court = h == null ? -1 : court(h, bowl);
        if (court < 0 || !h.alive()) {
            say(player, "bowl_dead");
            level.playSound(null, bowl, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7f, 0.8f);
            return;
        }
        if (!player.isCreative() && Ledger.of(level).get(done(player, h, court)) > System.currentTimeMillis()) {
            say(player, "bowl_done");
            return;
        }
        List<Malach> angels = new ArrayList<>(level.getEntitiesOfClass(Malach.class, new net.minecraft.world.phys.AABB(bowl).inflate(18, 8, 18), m -> m.court() == court && m.wear() < 2));
        if (angels.isEmpty() || Tiferet.isThief(player, h)) {
            say(player, angels.isEmpty() ? "bowl_dead" : "bowl_thief");
            return;
        }
        Trial t = new Trial(bowl.immutable(), h, court, angels);
        running(level).put(t.bowl, t);
        level.setBlock(bowl, level.getBlockState(bowl).setValue(BrazenBowlBlock.LIT, true), Block.UPDATE_ALL);
        ring(level, bowl, true);
        angels.forEach(Malach::wrestle);
        level.playSound(null, bowl, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.6f, 0.6f);
        level.playSound(null, bowl, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 3f, 0.6f);
        for (Player p : inside(level, bowl)) say(p, "begins");
    }

    /** Whether a place is in a court while its bowl burns. */
    public static boolean burning(ServerLevel level, Vec3 at) {
        for (Trial t : running(level).values()) if (Math.hypot(at.x - t.bowl.getX() - 0.5, at.z - t.bowl.getZ() - 0.5) < RING + 1.2 && Math.abs(at.y - t.bowl.getY()) < 16) return true;
        return false;
    }

    private static List<ServerPlayer> inside(ServerLevel level, BlockPos bowl) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (!p.isSpectator() && p.isAlive() && Math.hypot(p.getX() - bowl.getX() - 0.5, p.getZ() - bowl.getZ() - 0.5) < RING + 1.2 && p.getY() > bowl.getY() - 3 && p.getY() < bowl.getY() + 16) out.add(p);
        return out;
    }

    private static @Nullable Trial of(ServerLevel level, Malach m) {
        for (Trial t : running(level).values()) if (t.angels.contains(m)) return t;
        return null;
    }

    /** How many come at once, in the order they're listed. The rest keep to their plinths until one of those is on its knees. */
    private static final int AT_ONCE = 2;

    static boolean turn(ServerLevel level, Malach m) {
        Trial t = of(level, m);
        if (t == null) return true;
        int before = 0;
        for (Malach a : t.angels) {
            if (a == m) return true;
            if (a.arms() != CityPlan.Arms.TRUMPET && !a.beaten() && ++before == AT_ONCE) return false;
        }
        return true;
    }

    static @Nullable Vec3 middle(ServerLevel level, Malach m) {
        Trial t = of(level, m);
        return t == null ? null : Vec3.atBottomCenterOf(t.bowl);
    }

    static @Nullable Player wrestler(ServerLevel level, Malach m) {
        for (Trial t : running(level).values()) {
            if (!t.angels.contains(m)) continue;
            Player best = null;
            for (ServerPlayer p : inside(level, t.bowl)) if (AbyssRules.canHurt(p) && (best == null || p.distanceToSqr(m) < best.distanceToSqr(m))) best = p;
            return best;
        }
        return null;
    }

    /** Raises the low wall of light, or takes it away. */
    private static void ring(ServerLevel level, BlockPos bowl, boolean up) {
        BlockState light = AbyssBlocks.WRESTLING_LIGHT.get().defaultBlockState();
        int r = (int) RING + 1;
        for (int x = -r; x <= r; x++)
            for (int z = -r; z <= r; z++) {
                double d = Math.hypot(x, z);
                if (d < RING + 0.1 || d > RING + 1.05) continue;
                for (int y = -1; y < RING_HIGH; y++) {
                    BlockPos at = bowl.offset(x, y, z);
                    BlockState now = level.getBlockState(at);
                    if (up && now.isAir()) level.setBlock(at, light, Block.UPDATE_CLIENTS);
                    else if (!up && now.is(light.getBlock())) level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
    }

    private static void end(ServerLevel level, Trial t, boolean won) {
        ring(level, t.bowl, false);
        BlockState bowl = level.getBlockState(t.bowl);
        if (bowl.is(AbyssBlocks.BRAZEN_BOWL.get())) level.setBlock(t.bowl, bowl.setValue(BrazenBowlBlock.LIT, false), Block.UPDATE_ALL);
        for (Malach m : t.angels) if (m.isAlive()) m.rest(true);
        if (!won) {
            level.playSound(null, t.bowl, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.4f, 0.6f);
            return;
        }
        Ledger ledger = Ledger.of(level);
        ledger.put(lamp(t.heart, t.court), level.getGameTime() + LAMP_FOR);
        int lamps = 0;
        for (int k = 0; k < 3; k++) if (lit(level, t.heart, k)) lamps++;
        for (ServerPlayer p : inside(level, t.bowl)) {
            if (!t.wrestlers.contains(p.getUUID())) continue;
            ledger.put(done(p, t.heart, t.court), System.currentTimeMillis() + AGAIN);
            p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 6000, 1));
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
            say(p, "won_" + lamps);
        }
        level.playSound(null, t.bowl, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 1f, 0.8f);
        level.sendParticles(ParticleTypes.END_ROD, t.bowl.getX() + 0.5, t.bowl.getY() + 1.5, t.bowl.getZ() + 0.5, 120, 2, 1.5, 2, 0.12);
    }

    // ---- The door ----

    /** The middle of the door in the crypt's floor, and one of the lamps over it. */
    static BlockPos door(Heart h) {
        return BlockPos.containing(Tiferet.real(h, 0, CityBuilder.crypt(h), -CityBuilder.SHAFT));
    }

    private static BlockPos lampAt(Heart h, int court) {
        return BlockPos.containing(Tiferet.real(h, (court - 1) * 3, CityBuilder.crypt(h) + 4, -16));
    }

    static void knock(ServerLevel level, BlockPos pos, Player player) {
        Heart h = Tiferet.country(level, Vec3.atCenterOf(pos));
        if (h == null || Nights.on(level, h)) return;
        if (!h.alive() && pos.getY() < CityBuilder.crypt(h) - 4) {
            // The door in the floor of the Disputers' hall. Nobody opens that one but them.
            level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.8f, 0.4f);
            say(player, "door_root");
            return;
        }
        int lamps = 0;
        for (int k = 0; k < 3; k++) if (lit(level, h, k)) lamps++;
        level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.8f, 0.5f);
        boolean key = h.alive() && lamps < 3 && Keepers.turnKey(player);
        if (h.alive() && lamps < 3 && !key) {
            say(player, "door_" + lamps);
            Keepers.knocked(level, h, player);
        } else {
            if (h.alive() && !key) for (int k = 0; k < 3; k++) Ledger.of(level).put(lamp(h, k), 0);
            OPEN.computeIfAbsent(level, l -> new HashMap<>()).put(h, level.getGameTime() + OPEN_FOR);
            swing(level, h, true);
            level.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.2f, 0.7f);
            for (ServerPlayer p : level.players()) if (p.blockPosition().closerThan(pos, 24)) say(p, h.alive() ? "door_open" : "door_dead");
        }
    }

    private static void swing(ServerLevel level, Heart h, boolean open) {
        BlockState door = AbyssBlocks.CRYPT_DOOR.get().defaultBlockState(), air = Blocks.AIR.defaultBlockState();
        for (BlockPos p : BlockPos.betweenClosed(door(h).offset(-2, 0, -2), door(h).offset(2, 0, 2))) {
            BlockState now = level.getBlockState(p);
            if (open ? now.is(door.getBlock()) : now.isAir()) level.setBlock(p, open ? air : door, Block.UPDATE_ALL);
        }
    }

    // ---- Every tick ----

    static void tick(ServerLevel level) {
        for (Iterator<Trial> all = running(level).values().iterator(); all.hasNext(); ) {
            Trial t = all.next();
            t.age++;
            if (!level.isLoaded(t.bowl)) {
                all.remove();
                continue;
            }
            List<ServerPlayer> in = inside(level, t.bowl);
            in.forEach(p -> t.wrestlers.add(p.getUUID()));
            boolean won = t.age > 30 && t.angels.stream().allMatch(Malach::beaten);
            if (!won && !in.isEmpty() && t.age < LONGEST) continue;
            all.remove();
            end(level, t, won && !in.isEmpty());
        }
        if (level.getGameTime() % 20 != 0) return;
        for (ServerPlayer p : level.players()) {
            Heart h = Tiferet.country(level, p.position());
            if (h == null) continue;
            lamps(level, h);
            // A bowl left burning by a server that stopped in the middle of it.
            for (CityPlan.Lot l : CityPlan.of(h).lots) if (l.type() == CityPlan.Type.COURT) {
                BlockPos bowl = BlockPos.containing(Tiferet.real(h, l.u(), h.ground(l.tier()) + 1, l.v()));
                if (!level.isLoaded(bowl) || running(level).containsKey(bowl)) continue;
                BlockState s = level.getBlockState(bowl);
                if (!s.is(AbyssBlocks.BRAZEN_BOWL.get()) || !s.getValue(BrazenBowlBlock.LIT)) continue;
                ring(level, bowl, false);
                level.setBlock(bowl, s.setValue(BrazenBowlBlock.LIT, false), Block.UPDATE_ALL);
            }
        }
    }

    /** Keeps the lamps and the door as the ledger has them. */
    private static void lamps(ServerLevel level, Heart h) {
        BlockPos door = door(h);
        if (!level.isLoaded(door)) return;
        for (int k = 0; k < 3; k++) {
            BlockPos at = lampAt(h, k);
            BlockState s = level.getBlockState(at);
            if (s.is(AbyssBlocks.TRIAL_LAMP.get()) && s.getValue(CryptDoorBlock.Lamp.LIT) != lit(level, h, k)) level.setBlock(at, s.setValue(CryptDoorBlock.Lamp.LIT, lit(level, h, k)), Block.UPDATE_ALL);
        }
        Map<Heart, Long> open = OPEN.computeIfAbsent(level, l -> new HashMap<>());
        if (open.getOrDefault(h, 0L) > level.getGameTime()) return;
        open.remove(h);
        if (level.getBlockState(door).isAir()) swing(level, h, false);
    }
}
