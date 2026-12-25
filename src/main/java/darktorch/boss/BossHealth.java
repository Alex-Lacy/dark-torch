package darktorch.boss;

import net.minecraft.world.entity.LivingEntity;

/**
 * Health past the game's cap. Minecraft clamps any mob's max health at {@link #CAP}, so a boss written with more
 * (the Executioner's 1,500, the Smith's 3,000) would quietly fight at 1,024. Instead its health is set to what the game
 * allows, and each blow takes a matching smaller share: the same number of blows to kill it, the same boss bar. This
 * is how Abaddon already did it (its healthWorth and toll); this is the same sum, for every boss.
 *
 * <pre>
 *   attributes: .add(Attributes.MAX_HEALTH, BossHealth.attribute(WORTH))
 *   hurtServer: amount = BossHealth.take(this, WORTH, amount);   // before any cap measured in health
 * </pre>
 * Thresholds should be shares of getMaxHealth() (2/3, 1/3), which then come out right on their own.
 */
public final class BossHealth {
    private BossHealth() {}

    /** The most max health the game allows any living thing. */
    public static final double CAP = 1024;

    /** What to give the max-health attribute for a boss worth this much. */
    public static double attribute(double worth) {
        return Math.min(worth, CAP);
    }

    /** The share of a blow that lands on a boss worth this much, out of the health it really has. */
    public static float toll(double has, double worth) {
        return worth <= has ? 1 : (float) (has / worth);
    }

    /** A blow of this much, scaled so the boss fights as if it had {@code worth} health. */
    public static float take(LivingEntity boss, double worth, float amount) {
        return amount * toll(boss.getMaxHealth(), worth);
    }
}
