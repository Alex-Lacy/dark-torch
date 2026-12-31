package darktorch.relic;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Second Hand (relics/build-entries/09-hod.md), built to the draft: every full-strength blow you land is struck again
 * 4 seconds later, in the same place, by a faint outline of your arm, on whoever stands there by then: your enemy, your
 * friend or you. One echo at a time. Contested: AL to settle. Provisional, for AL's review.
 */
public final class SecondHand {
    private SecondHand() {}

    public static final int LATER = 4 * 20;
    static final double REACH = 1.2, NEAR = 4.5;
    /** How long before the echo the worn hand begins to reach, to look at only. */
    static final int REACHES = 9;
    record Echo(ResourceKey<Level> level, Vec3 at, float harm, UUID by, long when) {}
    private static final List<Echo> ECHOES = new ArrayList<>();
    /** While an echo falls, its own blows aren't echoed. */
    private static boolean falling;

    public static boolean pending(Player p) {
        for (Echo e : ECHOES) if (e.by.equals(p.getUUID())) return true;
        return false;
    }

    /** A full-strength blow by a wearer, remembered for its echo. */
    static void struck(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || event.getSource().getDirectEntity() != p || !Relics.isWorn(p, Relics.SECOND_HAND.get())) return;
        if (falling || p.getAttackStrengthScale(0.5f) < 0.9f || pending(p)) return;
        remember(p, event.getEntity().getBoundingBox().getCenter(), event.getOriginalDamage());
    }

    public static void remember(ServerPlayer p, Vec3 at, float harm) {
        ECHOES.add(new Echo(p.level().dimension(), at, harm, p.getUUID(), p.level().getGameTime() + LATER));
        RelicShow.at((ServerLevel) p.level(), RelicShow.Kind.ECHO, at, p.getViewVector(1), LATER);
    }

    /** Every tick: the outline shows where it will fall, and then it falls. */
    static void tick(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || ECHOES.isEmpty()) return;
        long now = level.getGameTime();
        for (Echo e : List.copyOf(ECHOES)) {
            if (e.level != level.dimension()) continue;
            // The hand reaches out with the echo, if you're still near enough for it to be yours.
            if (e.when - now == REACHES && level.getPlayerByUUID(e.by) instanceof ServerPlayer p && p.position().distanceToSqr(e.at) < NEAR * NEAR) RelicShow.works(p, Relics.SECOND_HAND.get(), REACHES);
            if (now < e.when) continue;
            ECHOES.remove(e);
            fall(level, e);
        }
    }

    /** Returns how many it struck. */
    static int fall(ServerLevel level, Echo e) {
        Player by = level.getPlayerByUUID(e.by);
        int n = 0;
        falling = true;
        try {
            for (LivingEntity there : level.getEntitiesOfClass(LivingEntity.class, new AABB(e.at, e.at).inflate(REACH), x -> x.isAlive() && !x.isSpectator())) {
                // Struck by your own arm's outline: as a blow from you, even on you.
                there.setInvulnerableTime(0);
                there.damageCooldownTime = 0;
                there.hurtServer(level, by == null ? level.damageSources().magic() : level.damageSources().playerAttack(by), e.harm);
                n++;
            }
        } finally {
            falling = false;
        }
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK, e.at.x, e.at.y, e.at.z, 1, 0, 0, 0, 0);
        level.playSound(null, e.at.x, e.at.y, e.at.z, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 0.7f, 0.6f);
        return n;
    }

    /** For tests: let every waiting echo fall now. */
    public static int fallNow(ServerLevel level) {
        int n = 0;
        for (Echo e : List.copyOf(ECHOES)) {
            ECHOES.remove(e);
            if (e.level == level.dimension()) n += fall(level, e);
        }
        return n;
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        ECHOES.clear();
    }
}
