package darktorch.alchemy;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** A phial of blood, or of whatever it has instead. Drawn with an empty bottle (alchemy-spec.md section 6.1). */
public final class PhialItem extends Item {
    /** Ticks between one draw and the next, and what it takes: half a heart. */
    public static final int WAIT = 100;
    private static final float TAKES = 1;
    private static final String PRICKED = "darktorch_pricked_at";

    PhialItem(Properties properties) {
        super(properties);
    }

    public static ItemStack of(Blood blood) {
        ItemStack s = new ItemStack(Alchemy.PHIAL.get());
        s.set(Alchemy.BLOOD, blood);
        // The colour of the glass's inside: the item model reads it here.
        s.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(), List.of(0xFF000000 | blood.substance().colour)));
        return s;
    }

    @Override
    public Component getName(ItemStack stack) {
        Blood b = stack.get(Alchemy.BLOOD);
        return b == null ? super.getName(stack) : Component.translatable("item.darktorch.phial." + b.substance().name().toLowerCase(java.util.Locale.ROOT), b.title());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        out.accept(Component.translatable("item.darktorch.phial.does").withStyle(ChatFormatting.GRAY));
    }

    /** An empty bottle used on a living creature. Not on a player yet. */
    static void prick(PlayerInteractEvent.EntityInteract event) {
        ItemStack bottle = event.getItemStack();
        if (!bottle.is(Items.GLASS_BOTTLE) || !(event.getTarget() instanceof LivingEntity from) || from instanceof Player || from instanceof ArmorStand || !from.isAlive() || from.isInvulnerable()) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        ItemStack phial = draw(p, from);
        if (phial.isEmpty()) {
            p.level().playSound(null, p.blockPosition(), SoundEvents.GLASS_HIT, SoundSource.PLAYERS, 0.6f, 1.6f);
            return;
        }
        p.setItemInHand(event.getHand(), ItemUtils.createFilledResult(bottle, p, phial, false));
    }

    static ItemStack draw(ServerPlayer p, LivingEntity from) {
        ServerLevel level = p.level();
        long now = level.getGameTime(), last = p.getPersistentData().getLongOr(PRICKED, Long.MIN_VALUE / 2);
        if (now - last < WAIT && now >= last) return ItemStack.EMPTY;
        Blood blood = Blood.drawn(from, p.getUUID());
        // A creature that has just been struck can still be pricked.
        int shielded = from.getInvulnerableTime();
        from.setInvulnerableTime(0);
        boolean hurt = from.hurtServer(level, p.damageSources().playerAttack(p), TAKES);
        from.setInvulnerableTime(Math.max(shielded, from.getInvulnerableTime()));
        if (!hurt) return ItemStack.EMPTY;
        p.getPersistentData().putLong(PRICKED, now);
        level.playSound(null, from.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1f, 0.7f);
        level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(blood.substance().colour, 1f), from.getX(), from.getY() + from.getBbHeight() * 0.6, from.getZ(), 8, 0.2, 0.2, 0.2, 0);
        return of(blood);
    }
}
