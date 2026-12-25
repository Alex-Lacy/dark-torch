package darktorch.relic;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The Balm of Gilead (abyss-relics.md 15.2): used up, it heals 5 hearts over 10 seconds, even where wounds don't close
 * (it sets health itself, so nothing that stops healing stops it).
 */
public final class BalmItem extends RelicItem {
    /** How long it works, in ticks, and how much it heals in all, in health points. */
    static final int LASTS = 200, HEALS = 10;
    private static final String LEFT = "darktorch_balm_left";

    BalmItem(Properties properties) {
        super(properties, Grade.ASSIAH, false);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);
        p.getPersistentData().putInt(LEFT, LASTS);
        if (!p.hasInfiniteMaterials()) stack.shrink(1);
        p.getCooldowns().addCooldown(stack, 20);
        level.playSound(null, p.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1f, 0.8f);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Every tick: while it works, a point of health each second. */
    static void tick(ServerPlayer p) {
        int left = p.getPersistentData().getIntOr(LEFT, 0);
        if (left <= 0) return;
        if (--left <= 0) p.getPersistentData().remove(LEFT);
        else p.getPersistentData().putInt(LEFT, left);
        if (left % (LASTS / HEALS) != 0 || p.getHealth() >= p.getMaxHealth()) return;
        p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + 1));
        p.level().sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1.2, p.getZ(), 2, 0.3, 0.4, 0.3, 0);
    }
}
