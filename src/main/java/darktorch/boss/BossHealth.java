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

    private static final String WORTH = "darktorch_health_worth";

    /**
     * Sets what a boss is worth now, for one more fighter say: its health becomes as much of that as the game allows,
     * and what it has lost stays lost as a share. Blows then take the matching share (see {@link #take(LivingEntity, float)}).
     */
    public static void setWorth(LivingEntity boss, double worth) {
        var health = boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        if (health == null) return;
        float share = boss.getMaxHealth() > 0 ? boss.getHealth() / boss.getMaxHealth() : 1;
        health.setBaseValue(attribute(worth));
        boss.getPersistentData().putDouble(WORTH, worth);
        boss.setHealth(boss.getMaxHealth() * share);
    }

    /** What a boss is worth, as last set; its max health if never set. */
    public static double worth(LivingEntity boss) {
        return Math.max(boss.getMaxHealth(), boss.getPersistentData().getDoubleOr(WORTH, 0));
    }

    /** A blow of this much on a boss whose worth was set with {@link #setWorth}. Shares of max health stay right on their own. */
    public static float take(LivingEntity boss, float amount) {
        return take(boss, worth(boss), amount);
    }

    /** A blow of this much, scaled so the boss fights as if it had {@code worth} health. */
    public static float take(LivingEntity boss, double worth, float amount) {
        return amount * toll(boss.getMaxHealth(), worth);
    }
}
