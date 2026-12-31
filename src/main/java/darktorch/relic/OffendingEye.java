package darktorch.relic;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/**
 * The Offending Eye (relics/build-entries/08-netzach.md): any mob below a boss that hurts you dies; bosses and players take
 * back the damage they dealt you. The blow must land and cost health; a mob's thrown or shot harm counts, poison, fire and
 * falls don't. The price: you put out your own eye to wear it, holding use for 6 seconds (3 with the Knife of the Binding in
 * the other hand) for 5 hearts, and half your screen is black for good, even if the relic is later lost (OffendingSight).
 * It only works in an eye that was put out for it, so it can't be slipped into the slot from the inventory to skip the price.
 */
public final class OffendingEye extends RelicItem {
    static final int PUT_IN = 20 * 6, WITH_KNIFE = 20 * 3;
    static final float COSTS = 10;

    public OffendingEye(Properties properties) {
        super(properties, Grade.ATZILUTH, true);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (Relics.eyeOut(player)) return super.use(level, player, hand);
        if (player instanceof ServerPlayer sp) sp.sendOverlayMessage(Component.translatable("item.darktorch.offending_eye.warn").withStyle(ChatFormatting.DARK_RED));
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BRUSH;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        var knife = knife();
        boolean has = knife != net.minecraft.world.item.Items.AIR && (user.getOffhandItem().is(knife) || user.getMainHandItem().is(knife));
        return has ? WITH_KNIFE : PUT_IN;
    }

    /** It can't be stopped past halfway: let go after that and it finishes anyway. */
    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int remaining) {
        if (remaining <= getUseDuration(stack, user) / 2) {
            finishUsingItem(stack, level, user);
            return true;
        }
        return false;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!(user instanceof ServerPlayer p) || Relics.eyeOut(p)) return stack;
        putOut(p);
        level.playSound(null, p.blockPosition(), SoundEvents.HONEY_BLOCK_BREAK, SoundSource.PLAYERS, 1f, 0.5f);
        InteractionResult r = RelicItem.putOn(level, p, stack);
        return r instanceof InteractionResult.Success s && s.heldItemTransformedTo() != null ? s.heldItemTransformedTo() : stack;
    }

    /** The eye goes, for good. */
    public static void putOut(ServerPlayer p) {
        p.hurtServer(p.level(), p.damageSources().magic(), COSTS);
        Relics.putEyeOut(p);
    }

    /** The Knife of the Binding, once it exists; air until then. */
    private static net.minecraft.world.item.Item knife() {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(darktorch.DarkTorchMod.id("knife_of_the_binding"));
    }

    static boolean seeing(Player p) {
        return Relics.eyeOut(p) && Relics.isWorn(p, Relics.OFFENDING_EYE.get());
    }

    /** After a blow on a wearer has cost them health: a mob below a boss dies, and a boss or a player takes the blow back. */
    static void struck(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p) answer(p, event.getSource(), event.getHealthDamage());
    }

    /** What a blow that cost a wearer this much health brings back on whoever struck it. */
    public static void answer(ServerPlayer p, DamageSource source, float cost) {
        if (!seeing(p) || cost <= 0) return;
        if (source.is(net.minecraft.world.damagesource.DamageTypes.THORNS) || !(source.getEntity() instanceof LivingEntity by) || by == p || !by.isAlive() || source.getDirectEntity() == null) return;
        RelicShow.on(by, RelicShow.Kind.OFFENDED, 22);
        if (by instanceof Mob && !ClarentItem.great(by)) by.kill(p.level());
        else by.hurtServer(p.level(), p.damageSources().thorns(p), cost);
    }
}
