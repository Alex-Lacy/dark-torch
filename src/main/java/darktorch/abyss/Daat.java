package darktorch.abyss;

import darktorch.abyss.mob.BinahMobs;
import darktorch.abyss.mob.Ferryman;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Da'at, the floor that isn't counted, and the two ways out of it: the Ferryman's rock at the top, across from a landing
 * on Binah's sea, and the hollows at the trunks' feet, which open on Chesed. Nothing flies here.
 */
public final class Daat {
    private Daat() {}

    /** The Face of the Deep: the floor of it all. */
    public static final int DEEP_Y = Slabs.landMinY(AbyssMap.DAAT);
    /** The height of the Ferryman's rock, and of the sea's bed seen from below. */
    public static final int ROCK_Y = Slabs.LAND_MAX_Y - 14, ROOF_Y = Slabs.LAND_MAX_Y + 14;
    /** One level of experience goes this often. */
    private static final int FORGETS = 1200;
    private static final double SEARCH = 6000;

    /** A pier at a trunk: the trunk, the height of its deck, and which way it runs out. */
    public record Landing(AbyssMap.Trunk trunk, int slab, int y, int dx, int dz) {
        /** A virtual position on the pier's middle line, so far out from the trunk's bark. */
        public Vec3 at(double out, double up) {
            double d = trunk.r() * 1.15 + out;
            return new Vec3(trunk.x() + dx * d, y + up, trunk.z() + dz * d);
        }

        public Vec3 real(double out, double up) {
            Vec3 v = at(out, up);
            return v.add(Slabs.realX(slab, 0), 0, Slabs.realZ(slab, 0));
        }

        public float yaw() {
            return (float) Math.toDegrees(Math.atan2(-dx, dz));
        }
    }

    /** How far out along its pier the boat lies, and where its passengers get off. */
    public static final double BOAT = 14, OFF = 10;

    static Landing landing(AbyssMap.Trunk t, int slab) {
        int side = (int) (AbyssMap.unit(t.hash(), 90) * 4);
        return new Landing(t, slab, slab == AbyssMap.BINAH ? AbyssMap.SEA_Y : ROCK_Y, side == 0 ? 1 : side == 1 ? -1 : 0, side == 2 ? 1 : side == 3 ? -1 : 0);
    }

    /** The nearest landing in Binah or Da'at to a virtual position, or null if there's none within the distance. */
    public static Landing nearest(AbyssMap map, int slab, double x, double z, double within) {
        AbyssMap.Trunk t = map.trunk(slab, slab == AbyssMap.BINAH ? AbyssMap.SEA_Y : ROCK_Y, x, z, within);
        return t == null ? null : landing(t, slab);
    }

    // ---- Each tick ----

    static void tick(ServerLevel level, AbyssMap map, ServerPlayer p, int slab) {
        long now = level.getGameTime();
        if ((now + p.getId()) % 20 == 0) keeper(level, map, p, slab);
        if (slab == AbyssMap.DAAT && (now + p.getId()) % 40 == 0) Eden.tend(level, map, Slabs.virtual(p.position()));
        if (slab != AbyssMap.DAAT || p.isCreative()) {
            FELL.remove(p.getUUID());
            return;
        }
        if (p.hasEffect(MobEffects.SLOW_FALLING)) p.removeEffect(MobEffects.SLOW_FALLING);
        drop(level, p);
        if (!p.isAlive()) return;
        if (p.isFallFlying()) p.stopFallFlying();
        if (p.getAbilities().flying) {
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
        if ((now + p.getId()) % FORGETS == 0 && p.experienceLevel > 0 && !Eden.ate(p, Eden.Tree.KNOWLEDGE)) p.giveExperienceLevels(-1);
    }

    // ---- The long fall ----

    /** A fall of more than this onto the Deep kills, whatever anyone carries (AL, 31 December: "Long falls kill"). */
    public static final double KILLS = 64;
    public static final ResourceKey<DamageType> DEEP = ResourceKey.create(Registries.DAMAGE_TYPE, darktorch.DarkTorchMod.id("deep"));

    /** Where someone last had hold of anything, or the highest they've been since, and where they were a tick ago. */
    private record Fell(double from, double y, boolean held) {}

    private static final Map<UUID, Fell> FELL = new HashMap<>();

    /** Water, a boat and a cushion all break a fall as the game counts it, so this counts for itself. */
    private static void drop(ServerLevel level, ServerPlayer p) {
        double y = p.getY();
        Fell was = FELL.get(p.getUUID());
        boolean landed = y < DEEP_Y + 3 && (p.onGround() || p.isInWater() || p.isPassenger());
        // Someone moved in one tick, as by a pearl or the way up out of Chesed, didn't fall there, unless they were falling already.
        double from = was == null || was.held && Math.abs(y - was.y) > 12 ? y : Math.max(was.from, y);
        if (landed && from - y > KILLS) {
            FELL.remove(p.getUUID());
            p.hurtServer(level, level.damageSources().source(DEEP), Float.MAX_VALUE);
            return;
        }
        boolean held = p.onGround() || p.isPassenger() || AbyssRules.onVeilbark(p);
        FELL.put(p.getUUID(), new Fell(held ? y : from, y, held));
    }

    /** For the tests: one tick of it, as if they were at that height, and whether it killed them. */
    public static boolean dropped(ServerLevel level, ServerPlayer p) {
        drop(level, p);
        return !p.isAlive();
    }

    /** Nothing makes anyone fall slowly here, so nobody thinks they're safe. */
    static void slows(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance() != null && event.getEffectInstance().is(MobEffects.SLOW_FALLING) && event.getEntity().level().dimension() == Abyss.LEVEL && AbyssRules.slab(event.getEntity()) == AbyssMap.DAAT)
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    static void forget(PlayerEvent.PlayerLoggedOutEvent event) {
        FELL.remove(event.getEntity().getUUID());
    }

    /** Puts the Ferryman back at his pier whenever someone's near enough to see it. */
    private static void keeper(ServerLevel level, AbyssMap map, ServerPlayer p, int slab) {
        Vec3 v = Slabs.virtual(p.position());
        Landing l = nearest(map, slab, v.x, v.z, 130);
        if (l == null || Math.abs(v.y - l.y) > 130) return;
        Vec3 at = l.real(BOAT, 0.95);
        // Until the water he floats on is ticking he can't be found there, and another would be put on top of him.
        if (!AbyssRules.ready(level, net.minecraft.core.BlockPos.containing(at)) || !level.isPositionEntityTicking(net.minecraft.core.BlockPos.containing(at))) return;
        var there = level.getEntitiesOfClass(Ferryman.class, new AABB(at, at).inflate(60));
        if (!there.isEmpty()) {
            for (Ferryman spare : there.subList(1, there.size())) if (spare.state() == Ferryman.State.WAIT && !spare.isVehicle()) spare.discard();
            return;
        }
        Ferryman f = BinahMobs.FERRYMAN.get().create(level, EntitySpawnReason.STRUCTURE);
        if (f == null) return;
        f.snapTo(at.x, at.y, at.z, l.yaw(), 0);
        f.moor(at, l.yaw());
        level.addFreshEntity(f);
    }

    // ---- Across ----

    /** Where the Ferryman puts you down on the far side, in real coordinates, and which way you face. */
    public static Landing across(ServerLevel level, Vec3 from) {
        int slab = Slabs.slabAt((long) Math.floor(from.x), (long) Math.floor(from.z)) == AbyssMap.BINAH ? AbyssMap.DAAT : AbyssMap.BINAH;
        Vec3 v = Slabs.virtual(from);
        return nearest(AbyssLight.map(level), slab, v.x, v.z, SEARCH);
    }

    /** The landing nearest a real position, on its own floor. */
    public static Landing here(ServerLevel level, Vec3 at) {
        int slab = Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z));
        Vec3 v = Slabs.virtual(at);
        return slab == AbyssMap.BINAH || slab == AbyssMap.DAAT ? nearest(AbyssLight.map(level), slab, v.x, v.z, SEARCH) : null;
    }

    /** Starts the far side loading while they're still on the water. */
    public static void ready(ServerLevel level, Landing to) {
        ticket(level, to.real(OFF, 2.05), 4);
    }

    /** Everyone who was in the boat, one behind another down the pier. */
    public static void putDown(ServerLevel level, List<Entity> aboard, Landing to) {
        for (int k = 0; k < aboard.size(); k++) putDown(level, aboard.get(k), to, OFF - k);
    }

    private static void putDown(ServerLevel level, Entity e, Landing to, double off) {
        go(level, e, to.real(off, 2.05), to.yaw() + 180);
        if (to.slab == AbyssMap.DAAT && e instanceof ServerPlayer p) p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.daat"), true);
    }

    /** Into a hollow, and out beside the same trunk in the cloud at the top of Chesed. */
    static void through(ServerLevel level, Entity e) {
        Vec3 v = Slabs.virtual(e.position());
        AbyssMap.Trunk here = AbyssLight.map(level).trunk(AbyssMap.DAAT, DEEP_Y + 2, v.x, v.z, SEARCH);
        AbyssMap.Trunk t = here == null ? null : AbyssLight.map(level).trunk(AbyssMap.CHESED, Slabs.ARRIVE_Y, here.x(), here.z(), 200);
        if (t == null) return;
        double[] d = out(v.x - here.x(), v.z - here.z());
        double r = t.r() * 1.2 + 1.6;
        go(level, e, new Vec3(t.x() + d[0] * r + Slabs.realX(AbyssMap.CHESED, 0), Slabs.ARRIVE_Y, t.z() + d[1] * r + Slabs.realZ(AbyssMap.CHESED, 0)), e.getYRot());
    }

    /** Up out of Chesed: you come out of a hollow, onto the Deep. */
    /** Returns whether it went up: with no trunk near, nothing happens. */
    static boolean rise(ServerLevel level, Entity e) {
        Vec3 v = Slabs.virtual(e.position());
        AbyssMap.Trunk t = AbyssLight.map(level).trunk(AbyssMap.DAAT, DEEP_Y + 2, v.x, v.z, SEARCH);
        if (t == null) return false;
        double[] d = out(v.x - t.x(), v.z - t.z());
        double r = t.r() * 1.2 + 12;
        go(level, e, new Vec3(t.x() + d[0] * r + Slabs.realX(AbyssMap.DAAT, 0), DEEP_Y + 1.05, t.z() + d[1] * r + Slabs.realZ(AbyssMap.DAAT, 0)), (float) Math.toDegrees(Math.atan2(-d[0], d[1])));
        return true;
    }

    /** The compass direction nearest a way out from a trunk: hollows open on all four. */
    private static double[] out(double x, double z) {
        return Math.abs(x) > Math.abs(z) ? new double[] {Math.signum(x), 0} : new double[] {0, z == 0 ? 1 : Math.signum(z)};
    }

    private static void ticket(ServerLevel level, Vec3 to, int radius) {
        level.getChunkSource().addTicketWithRadius(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos((int) Math.floor(to.x) >> 4, (int) Math.floor(to.z) >> 4), radius);
    }

    private static void go(ServerLevel level, Entity e, Vec3 to, float yaw) {
        ticket(level, to, e instanceof Player ? 4 : 2);
        e.fallDistance = 0;
        e.teleport(new TeleportTransition(level, to, Vec3.ZERO, yaw, 0, TeleportTransition.DO_NOTHING));
    }
}
