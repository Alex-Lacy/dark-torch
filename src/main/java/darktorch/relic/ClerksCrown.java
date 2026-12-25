package darktorch.relic;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;

/**
 * The Clerk's Crown (relics/build-entries/09-hod.md): king of the rules. Press its key to give a decree, hold it to choose
 * the next. For 20 seconds nobody within 24 blocks of you may do that thing, you included; bosses obey for 8 seconds.
 * Once every 3 minutes. Provisional, for AL's review.
 */
public final class ClerksCrown extends RelicItem implements RelicItem.Power {
    public enum Decree { FLY, SHOOT, RUN, HEAL }
    public static final int LASTS = 20 * 20, BOSSES_OBEY = 8 * 20, EVERY = 3 * 60 * 20;
    public static final double WITHIN = 24;
    private static final String READY = "darktorch_clerks_crown_ready";
    /** In force: who gave it, which, from when to when. */
    private record Law(UUID king, Decree decree, long from, long until) {}
    private static final List<Law> LAWS = new ArrayList<>();

    public ClerksCrown(Properties properties) {
        super(properties, Grade.BRIAH, true);
    }

    public static Decree decree(ItemStack stack) {
        return Decree.values()[Math.floorMod(stack.getOrDefault(Relics.DECREE.get(), 0), Decree.values().length)];
    }

    @Override
    public boolean power(ServerPlayer p, ItemStack stack) {
        return give(p, decree(stack));
    }

    /** Held: the next decree. */
    @Override
    public boolean hold(ServerPlayer p, ItemStack stack) {
        stack.set(Relics.DECREE.get(), (decree(stack).ordinal() + 1) % Decree.values().length);
        p.sendOverlayMessage(Component.translatable("item.darktorch.clerks_crown.chosen", name(decree(stack))));
        p.level().playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8f, 1f);
        return true;
    }

    static Component name(Decree d) {
        return Component.translatable("item.darktorch.clerks_crown." + d.name().toLowerCase(Locale.ROOT));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> out, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        out.accept(Component.translatable("item.darktorch.clerks_crown.now", name(decree(stack))).withStyle(ChatFormatting.GRAY));
    }

    public static boolean give(ServerPlayer p, Decree d) {
        ServerLevel level = p.level();
        long now = level.getGameTime();
        if (now < p.getPersistentData().getLongOr(READY, 0)) return false;
        p.getPersistentData().putLong(READY, now + EVERY);
        LAWS.add(new Law(p.getUUID(), d, now, now + LASTS));
        level.playSound(null, p.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1f, 0.7f);
        Component said = Component.translatable("item.darktorch.clerks_crown.said." + d.name().toLowerCase(Locale.ROOT)).withStyle(ChatFormatting.GOLD);
        for (ServerPlayer other : level.players()) if (other.distanceToSqr(p) <= WITHIN * WITHIN) other.sendOverlayMessage(said);
        for (int i = 0; i < 48; i++) {
            double a = i * Math.PI * 2 / 48;
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, p.getX() + Math.cos(a) * WITHIN, p.getY() + 0.2, p.getZ() + Math.sin(a) * WITHIN, 1, 0, 0, 0, 0);
        }
        return true;
    }

    /** Whether a decree binds this one now. */
    public static boolean bound(Entity e, Decree d) {
        if (LAWS.isEmpty() || !(e.level() instanceof ServerLevel level)) return false;
        long now = level.getGameTime();
        LAWS.removeIf(l -> l.until <= now);
        boolean boss = e instanceof LivingEntity living && ClarentItem.great(living);
        for (Law l : LAWS) {
            if (l.decree != d || boss && now >= l.from + BOSSES_OBEY) continue;
            var king = level.getPlayerByUUID(l.king);
            if (king != null && king.level() == level && king.distanceToSqr(e) <= WITHIN * WITHIN) return true;
        }
        return false;
    }

    /** Every tick, for every player: none shall fly, none shall run. */
    static void binds(ServerPlayer p) {
        if (LAWS.isEmpty()) return;
        if (bound(p, Decree.FLY)) {
            if (p.getAbilities().flying) {
                p.getAbilities().flying = false;
                p.onUpdateAbilities();
            }
            if (p.isFallFlying() && p.getDeltaMovement().y > -0.1) p.setDeltaMovement(p.getDeltaMovement().multiply(0.9, 1, 0.9).add(0, -0.05, 0));
        }
        if (bound(p, Decree.RUN) && p.isSprinting()) p.setSprinting(false);
    }

    /** None shall shoot: nothing new leaves a bow, a hand or a mouth. Things already in the air fly on. */
    static void noShooting(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (LAWS.isEmpty() || !(event.getEntity() instanceof Projectile shot) || event.loadedFromDisk()) return;
        if (shot.getOwner() != null && bound(shot.getOwner(), Decree.SHOOT)) event.setCanceled(true);
    }

    /** None shall be healed. */
    static void noHealing(net.neoforged.neoforge.event.entity.living.LivingHealEvent event) {
        if (!LAWS.isEmpty() && bound(event.getEntity(), Decree.HEAL)) event.setCanceled(true);
    }

    public static void forgetAll() {
        LAWS.clear();
    }

    static boolean mayShoot(Player p) {
        return !bound(p, Decree.SHOOT);
    }
}
