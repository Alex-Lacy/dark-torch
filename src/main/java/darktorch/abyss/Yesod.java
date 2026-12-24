package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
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

    static void setLamps(Lamp[] now) {
        lamps = now;
    }

    static long set() {
        return set;
    }

    static void set(long on) {
        set = on;
    }

    /** What has to be remembered: how far on the Moon's clock has been set. */
    private static final class Almanac extends SavedData {
        private static final Codec<Almanac> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("set").forGetter(a -> a.on)).apply(i, Almanac::new));
        private static final SavedDataType<Almanac> TYPE = new SavedDataType<>(DarkTorchMod.id("yesod"), () -> new Almanac(0), CODEC);
        private long on;

        private Almanac(long on) {
            this.on = on;
        }

        static Almanac of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }
    }

    static void load(ServerLevel level) {
        set = Almanac.of(level).on;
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

    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL) return;
        long now = time(level);
        for (ServerPlayer p : level.players()) {
            if (AbyssRules.slab(p) != AbyssMap.YESOD) continue;
            if ((now + p.getId()) % 20 == 0 && p.getY() < Slabs.LAND_MAX_Y + 30) {
                var advancement = level.getServer().getAdvancements().get(DarkTorchMod.id("moons_country"));
                if (advancement != null) p.getAdvancements().award(advancement, "reached");
            }
        }
    }

    // ---- The tide ----

    /** How fast you sink in it, and how fast you can swim up, in blocks a tick. */
    private static final double SINK = 0.05, SWIM = 0.075;

    /** How far something's middle is under the face of the tide, or less than nothing above it. */
    public static double under(net.minecraft.world.entity.Entity e) {
        return e.level().dimension() == Abyss.LEVEL && Slabs.slabAt((long) Math.floor(e.getX()), (long) Math.floor(e.getZ())) == AbyssMap.YESOD ? Moon.tide(time(e.level())) - e.getY() - e.getBbHeight() * 0.5 : -1;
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
        return false;
    }

    static void sleep(net.minecraft.server.level.ServerPlayer p, BlockPos cot) {}
}
