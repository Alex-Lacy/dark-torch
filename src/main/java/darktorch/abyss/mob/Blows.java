package darktorch.abyss.mob;

import darktorch.abyss.AbyssNet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What the big fights share: how hard a blow lands, how much one can take, and what the ground does about it. */
public final class Blows {
    private Blows() {}

    /** Who the numbers are written for: a full set of netherite with Protection IV on every piece. */
    private static final float ARMOR = 20, TOUGHNESS = 12, PROTECTION = 16;
    /** Nobody, however little they wear, takes more than this many times what was written. */
    private static final float WORST = 1.5f;
    /** No single blow takes more than this share of a boss. */
    private static final float MOST = 1 / 6f;

    /** Hits somebody for so many hearts, as counted through the armour a player is expected to have here. */
    public static boolean hit(ServerLevel level, LivingEntity by, LivingEntity to, double hearts) {
        return hit(level, by.damageSources().mobAttack(by), to, hearts);
    }

    public static boolean hit(ServerLevel level, DamageSource source, LivingEntity to, double hearts) {
        float want = (float) hearts * 2, raw = solve(want, d -> through(to, source, d, ARMOR, TOUGHNESS, PROTECTION));
        float armor = to.getArmorValue(), tough = (float) to.getAttributeValue(Attributes.ARMOR_TOUGHNESS), guard = EnchantmentHelper.getDamageProtection(level, to, source);
        if (through(to, source, raw, armor, tough, guard) > want * WORST) raw = solve(want * WORST, d -> through(to, source, d, armor, tough, guard));
        // And nobody who was quite well dies of one blow, before they've seen what it was.
        float spare = to.getHealth() + to.getAbsorptionAmount() - 1;
        if (to instanceof Player && to.getHealth() >= to.getMaxHealth() - 0.5f && through(to, source, raw, armor, tough, guard) > spare) raw = solve(spare, d -> through(to, source, d, armor, tough, guard));
        return to.hurtServer(level, source, raw);
    }

    private static float through(LivingEntity to, DamageSource source, float raw, float armor, float tough, float guard) {
        return CombatRules.getDamageAfterMagicAbsorb(CombatRules.getDamageAfterAbsorb(to, raw, source, armor, tough), guard);
    }

    private static float solve(float want, it.unimi.dsi.fastutil.floats.FloatUnaryOperator lands) {
        float lo = 0, hi = 400;
        for (int k = 0; k < 24; k++) {
            float mid = (lo + hi) / 2;
            if (lands.apply(mid) < want) lo = mid;
            else hi = mid;
        }
        return hi;
    }

    /**
     * What's left of a blow once a boss has taken no more than its share. Past the game's health cap the blow is first
     * scaled to the boss's worth (BossHealth), so the share is of the health it was designed with.
     */
    public static float capped(LivingEntity boss, float amount) {
        return Math.min(darktorch.boss.BossHealth.take(boss, amount), boss.getMaxHealth() * MOST);
    }

    /** More to fight, more to get through. What it has lost so far stays lost, as a share. */
    static void grow(LivingEntity boss, double alone, double each, int fighters) {
        double most = alone * (1 + each * Math.max(0, fighters - 1));
        if (most <= darktorch.boss.BossHealth.worth(boss)) return;
        darktorch.boss.BossHealth.setWorth(boss, most);
    }

    public static void push(LivingEntity e, Vec3 way, double out, double up) {
        Vec3 flat = way.multiply(1, 0, 1);
        flat = flat.lengthSqr() < 1e-4 ? Vec3.ZERO : flat.normalize().scale(out);
        e.push(flat.x, up, flat.z);
        e.syncVelocity = true;
    }

    /** The ground lifts and settles in a ring going outward. Nothing breaks: it's only seen. */
    public static void ripple(ServerLevel level, Vec3 at, double radius, double high) {
        ripple(level, at, radius, high, Vec3.ZERO, -1);
    }

    /** The same, but only in the part of the ring whose cosine from a direction is more than this. */
    public static void ripple(ServerLevel level, Vec3 at, double radius, double high, Vec3 way, double within) {
        AbyssNet.ripple(level, at, radius, high, way, within);
        BlockPos under = BlockPos.containing(at.x, at.y - 0.5, at.z);
        BlockState s = level.getBlockState(under);
        if (!s.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.DUST_PILLAR, s), at.x, at.y + 0.1, at.z, (int) (12 + radius * 4), radius * 0.18, 0.1, radius * 0.18, 0.12);
    }

    public static boolean fair(Player p) {
        return p.isAlive() && (p instanceof net.minecraft.server.level.ServerPlayer s ? s.gameMode.getGameModeForPlayer().isSurvival() : !p.isSpectator() && !p.isCreative());
    }
}
