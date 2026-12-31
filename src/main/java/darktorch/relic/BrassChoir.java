package darktorch.relic;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Brass Choir (relics/build-entries/06-gevurah.md, with the council's fix): nine pipes that sing at anything hostile more than
 * 5 blocks above you and within 40, in plain sight. The pipes turn for a full second first; then nine notes, two a second, each
 * 2 hearts (1 against players), the last closing its wings. Then it draws breath for 15 seconds. Sneak for a second and press its
 * key: all nine at once at what you look at above you. Everything within 48 blocks hears it; no wings while it is worn.
 * Provisional, for AL's review.
 */
public final class BrassChoir extends RelicItem implements RelicItem.Power {
    public static final double ABOVE = 5, REACH = 40, HEARD = 48;
    public static final int TURNS = 20, NOTES = 9, BETWEEN = 10, BREATH = 20 * 15, BRACE = 20;
    public static final float NOTE = 4, NOTE_PLAYER = 2;
    public static final int CLOSES = 80;

    private record Song(UUID at, long began) {}
    private static final Map<UUID, Song> SINGING = new HashMap<>();
    private static final Map<UUID, Long> BREATHES = new HashMap<>(), CROUCHED = new HashMap<>();

    /** Game times from one world mean nothing in the next one opened. */
    static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        SINGING.clear();
        BREATHES.clear();
        CROUCHED.clear();
    }

    public BrassChoir(Properties properties) {
        super(properties, Grade.BRIAH, true);
    }

    /** Hostile, high enough, near enough and in plain sight. Players only where fighting is allowed; never pets. */
    static boolean sungAt(ServerPlayer p, LivingEntity e) {
        if (!e.isAlive() || e == p || e.getY() - p.getY() <= ABOVE || e.distanceToSqr(p) > REACH * REACH || !p.hasLineOfSight(e)) return false;
        if (e instanceof OwnableEntity o && o.getOwnerReference() != null) return false;
        if (e instanceof Player other) return p.canHarmPlayer(other) && !other.isSpectator() && !other.isCreative();
        return e instanceof Enemy;
    }

    static @Nullable LivingEntity choose(ServerPlayer p) {
        LivingEntity best = null;
        double near = Double.MAX_VALUE;
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(REACH), e -> sungAt(p, e))) {
            double d = e.distanceToSqr(p);
            if (d < near) {
                near = d;
                best = e;
            }
        }
        return best;
    }

    public static boolean breathing(ServerPlayer p) {
        return p.level().getGameTime() < BREATHES.getOrDefault(p.getUUID(), Long.MIN_VALUE / 2);
    }

    /** Every tick for a wearer: no wings; choose, turn, sing, breathe. */
    static void tick(ServerPlayer p) {
        if (!Relics.isWorn(p, Relics.BRASS_CHOIR.get())) {
            SINGING.remove(p.getUUID());
            return;
        }
        if (p.isFallFlying()) p.stopFallFlying();
        if (p.getAbilities().flying && !p.isCreative() && !p.isSpectator()) {
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
        ServerLevel level = p.level();
        long now = level.getGameTime();
        if (p.isShiftKeyDown()) CROUCHED.putIfAbsent(p.getUUID(), now);
        else CROUCHED.remove(p.getUUID());
        Song song = SINGING.get(p.getUUID());
        if (song == null) {
            if (breathing(p) || p.tickCount % 5 != 0) return;
            LivingEntity e = choose(p);
            if (e == null) return;
            SINGING.put(p.getUUID(), new Song(e.getUUID(), now));
            RelicShow.works(p, Relics.BRASS_CHOIR.get(), TURNS + NOTES * BETWEEN);
            level.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), SoundSource.PLAYERS, 2f, 0.5f);
            return;
        }
        long t = now - song.began;
        if (t < TURNS || (t - TURNS) % BETWEEN != 0) return;
        int note = (int) ((t - TURNS) / BETWEEN);
        LivingEntity at = level.getEntity(song.at) instanceof LivingEntity l && sungAt(p, l) ? l : null;
        if (at == null || note >= NOTES) {
            SINGING.remove(p.getUUID());
            BREATHES.put(p.getUUID(), now + BREATH);
            return;
        }
        sing(level, p, at, 1, note == NOTES - 1);
    }

    /** {@code count} notes at once; the closing one shuts wings. */
    public static void sing(ServerLevel level, ServerPlayer p, LivingEntity at, int count, boolean closes) {
        Vec3 from = p.position().add(0, 1.6, 0), to = at.getBoundingBox().getCenter();
        DustParticleOptions gold = new DustParticleOptions(0xE8B83A, 1.4f);
        for (int i = 0; i <= 16; i++) {
            Vec3 c = from.lerp(to, i / 16.0);
            level.sendParticles(gold, c.x, c.y, c.z, 3 * count, 0.15, 0.15, 0.15, 0);
        }
        level.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.PLAYERS, (float) (HEARD / 16), 0.6f + 0.1f * level.getRandom().nextInt(9));
        GevurahRelics.loud(level, p.position());
        at.setInvulnerableTime(0);
        at.damageCooldownTime = 0;
        at.hurtServer(level, level.damageSources().indirectMagic(p, p), (at instanceof Player ? NOTE_PLAYER : NOTE) * count);
        if (closes) Wings.close(at, CLOSES);
    }

    /** Braced: sneak for a second, then all nine at once at what you look at above you. */
    @Override
    public boolean power(ServerPlayer p, ItemStack stack) {
        long now = p.level().getGameTime();
        if (breathing(p) || !p.isShiftKeyDown() || now - CROUCHED.getOrDefault(p.getUUID(), now) < BRACE) return false;
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getViewVector(1).scale(REACH));
        LivingEntity hit = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, new AABB(eye, end).inflate(1), e -> sungAt(p, e))) {
            var through = e.getBoundingBox().inflate(0.5).clip(eye, end);
            if (through.isPresent() && eye.distanceToSqr(through.get()) < best) {
                best = eye.distanceToSqr(through.get());
                hit = e;
            }
        }
        if (hit == null) return false;
        SINGING.remove(p.getUUID());
        sing(p.level(), p, hit, NOTES, true);
        RelicShow.works(p, Relics.BRASS_CHOIR.get(), 20);
        BREATHES.put(p.getUUID(), now + BREATH);
        return true;
    }

    /** For tests. */
    public static void forget(ServerPlayer p) {
        SINGING.remove(p.getUUID());
        BREATHES.remove(p.getUUID());
        CROUCHED.remove(p.getUUID());
    }

    public static boolean singing(ServerPlayer p) {
        return SINGING.containsKey(p.getUUID());
    }
}
