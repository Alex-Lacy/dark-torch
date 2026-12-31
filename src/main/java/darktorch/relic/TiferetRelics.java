package darktorch.relic;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/** Tiferet's relics, second batch (relics/build-entries/07-tiferet.md): Half a Crown and the Black Sun. Provisional, for AL's review. */
public final class TiferetRelics {
    private TiferetRelics() {}

    /** The Disputers, both beaten: the crown splits, and each player there gets a left half; and 1 time in 8, the Black Sun. */
    public static final int BLACK_SUN_IN = 8;
    public static final double THERE = 48;

    static void disputersDrop(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof darktorch.abyss.mob.Disputer d) || !d.isElder() || !(d.level() instanceof ServerLevel level)) return;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.distanceToSqr(d) > THERE * THERE) continue;
            ItemStack half = new ItemStack(Relics.HALF_A_CROWN.get());
            if (!p.getInventory().add(half)) p.spawnAtLocation(level, half);
        }
        if (level.getRandom().nextInt(BLACK_SUN_IN) == 0 && RelicRegister.of(level).claim(Relics.BLACK_SUN.get()))
            event.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(level, d.getX(), d.getY() + 1, d.getZ(), RelicRegister.of(level).again(Relics.BLACK_SUN.get())));
    }

    // ---- The Black Sun ----

    public static final double THROWN = 24, PULLS = 16, HEART = 1.5;
    public static final int OPEN = 20 * 6, RESTS = 20 * 90, MOST = 100;
    public static final float CRUSH = 8;
    private static final String RESTED = "darktorch_black_sun_rested";

    public record Hole(ServerLevel level, Vec3 at, UUID by, long closes) {}
    private static final List<Hole> HOLES = new ArrayList<>();

    public static final class BlackSun extends RelicItem implements RelicItem.Power {
        public BlackSun(Properties properties) {
            super(properties, Grade.BRIAH, true);
        }

        @Override
        public boolean power(ServerPlayer p, ItemStack stack) {
            ServerLevel level = p.level();
            if (level.getGameTime() < p.getPersistentData().getLongOr(RESTED, Long.MIN_VALUE / 2)) return false;
            Vec3 eye = p.getEyePosition(), end = eye.add(p.getViewVector(1).scale(THROWN));
            var hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            Vec3 at = hit.getLocation().subtract(p.getViewVector(1).scale(0.5));
            // It won't open in a claim that isn't yours.
            if (!level.mayInteract(p, net.minecraft.core.BlockPos.containing(at))) return false;
            open(level, at, p);
            return true;
        }
    }

    public static Hole open(ServerLevel level, Vec3 at, ServerPlayer by) {
        by.getPersistentData().putLong(RESTED, level.getGameTime() + RESTS);
        Hole h = new Hole(level, at, by.getUUID(), level.getGameTime() + OPEN);
        HOLES.add(h);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 2f, 0.4f);
        return h;
    }

    /** Every server tick: everything loose falls toward each hole, and at its heart is crushed. */
    static void holes(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (HOLES.isEmpty()) return;
        for (Iterator<Hole> it = HOLES.iterator(); it.hasNext(); ) {
            Hole h = it.next();
            if (h.level.getGameTime() >= h.closes) {
                it.remove();
                continue;
            }
            pull(h);
        }
    }

    static void pull(Hole h) {
        ServerLevel level = h.level;
        long left = h.closes - level.getGameTime();
        boolean crushes = left % 20 == 0;
        int n = 0;
        for (Entity e : level.getEntities((Entity) null, new AABB(h.at, h.at).inflate(PULLS), e -> e.isAlive() && !e.isSpectator() && e.distanceToSqr(h.at) <= PULLS * PULLS)) {
            if (n++ >= MOST) break;
            if (!caught(level, h, e)) continue;
            drawIn(h, e, crushes);
        }
        // The thrower falls toward it however far they stand.
        if (level.getEntity(h.by) instanceof ServerPlayer by && by.distanceToSqr(h.at) > PULLS * PULLS) drawIn(h, by, false);
        if (level.getGameTime() % 2 == 0) {
            double r = 1 + left / (double) OPEN;
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8 + level.getGameTime() * 0.2;
                level.sendParticles(ParticleTypes.SQUID_INK, h.at.x + Math.cos(a) * r, h.at.y, h.at.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
            }
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, h.at.x, h.at.y, h.at.z, 8, PULLS / 3, PULLS / 3, PULLS / 3, -0.2);
        }
    }

    /** Not pets, players only where fighting is allowed, and nothing it may not move. */
    static boolean caught(ServerLevel level, Hole h, Entity e) {
        if (e.getUUID().equals(h.by)) return true;
        Player by = level.getPlayerByUUID(h.by);
        if (e instanceof Player p) return by != null && by.canHarmPlayer(p) && !p.isCreative();
        if (e instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerReference() != null && (by == null || !o.getOwnerReference().matches(by))) return false;
        return by == null || level.mayInteract(by, e.blockPosition());
    }

    public static void drawIn(Hole h, Entity e, boolean crushes) {
        boolean boss = e instanceof LivingEntity l && ClarentItem.great(l);
        Vec3 to = h.at.subtract(e.position().add(0, e.getBbHeight() / 2, 0));
        double d = Math.max(0.5, to.length());
        double strength = (boss ? 0.25 : 1) * Math.min(0.45, 2.4 / d);
        e.setDeltaMovement(e.getDeltaMovement().scale(0.8).add(to.normalize().scale(strength)));
        e.needsSync = true;
        // A player's own game must be told too, or the hole never pulls them on their screen.
        if (e instanceof Player) e.syncVelocity = true;
        e.fallDistance = 0;
        if (e instanceof LivingEntity l) {
            if (l instanceof Player) l.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0, false, false));
            if (crushes && d <= HEART) {
                l.setInvulnerableTime(0);
                l.damageCooldownTime = 0;
                l.hurtServer(h.level, h.level.damageSources().magic(), boss ? CRUSH / 2 : CRUSH);
            }
        }
    }

    /** For tests. */
    public static void closeAll() {
        HOLES.clear();
    }

    public static void rest(Player p, boolean on) {
        if (!on) p.getPersistentData().remove(RESTED);
    }

    public static void tickOnce(Hole h) {
        pull(h);
    }
}
