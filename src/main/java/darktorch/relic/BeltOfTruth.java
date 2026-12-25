package darktorch.relic;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * The Belt of Truth (relics/build-entries/04-daat.md): what is yours is yours. Nothing may take what you wear, hold or carry (every
 * thief asks {@link #keeps}). Gear you wear or hold stops at one durability and never breaks; at one, until mended, it gives no
 * enchantment at all, and half its armour, damage and digging speed. Elytra don't glide at one, as in the plain game. Wrought's
 * items are left out until the Wrought thread says yes. Prices are still paid.
 */
public final class BeltOfTruth {
    private BeltOfTruth() {}

    /** Whether nothing may take from them. */
    public static boolean keeps(LivingEntity e) {
        return e instanceof Player p && Relics.isWorn(p, Relics.BELT_OF_TRUTH.get());
    }

    static boolean covered(ItemStack s) {
        return !s.isEmpty() && s.isDamageableItem() && !net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("wrought");
    }

    /** From ItemStackMixin: the damage it would take, held back at one left. */
    public static int spare(ItemStack s, int damage, LivingEntity by) {
        if (!keeps(by) || !covered(s) || damage < s.getMaxDamage() - 1) return damage;
        s.set(Relics.THIN.get(), true);
        return s.getMaxDamage() - 1;
    }

    /** Saved by the Belt and not yet mended. */
    public static boolean thin(ItemInstance s) {
        Integer max = s.get(DataComponents.MAX_DAMAGE), dmg = s.get(DataComponents.DAMAGE);
        return Boolean.TRUE.equals(s.get(Relics.THIN.get())) && max != null && dmg != null && dmg >= max - 1;
    }

    static void enchantments(GetEnchantmentLevelEvent event) {
        if (thin(event.getStack())) event.getEnchantments().removeIf(e -> true);
    }

    static void halves(ItemAttributeModifierEvent event) {
        if (!thin(event.getItemStack())) return;
        for (ItemAttributeModifiers.Entry e : java.util.List.copyOf(event.getModifiers())) {
            if (!e.attribute().equals(Attributes.ARMOR) && !e.attribute().equals(Attributes.ARMOR_TOUGHNESS) && !e.attribute().equals(Attributes.ATTACK_DAMAGE)) continue;
            AttributeModifier m = e.modifier();
            event.replaceModifier(e.attribute(), new AttributeModifier(m.id(), m.amount() / 2, m.operation()), e.slot());
        }
    }

    static void digs(PlayerEvent.BreakSpeed event) {
        if (thin(event.getEntity().getMainHandItem())) event.setNewSpeed(event.getNewSpeed() / 2);
    }
}
