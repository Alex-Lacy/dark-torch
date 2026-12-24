package darktorch.relic;

import darktorch.DarkTorchMod;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * The Breastplate of Judgment (abyss-relics.md 30.2): Briah, unique, worn in the chestplate slot. No single blow takes
 * more than 4 hearts from its wearer, after armour and enchantments. After it caps a blow it is dull for 20 seconds and
 * caps nothing. Not capped: the void, and costs the wearer pays themselves (the Kept Heart breaking, and harm marked as a
 * price through {@link #paying}). Works the same on a mob wearing it.
 *
 * <p>PROVISIONAL, not yet confirmed by Balance: diamond's armour with netherite's durability, no knockback resistance,
 * not part of the abyssal set, 4 hearts, 20 seconds.
 */
public final class BreastplateItem extends Item {
    public static final float CAP = 8;
    public static final int DULL = 400;
    static final String DULL_UNTIL = "darktorch_breastplate_dull";
    /** Set while a relic makes its wearer pay a price, so the Breastplate lets it through. */
    public static boolean paying;

    static final ArmorMaterial JUDGMENT = new ArmorMaterial(ArmorMaterials.NETHERITE.durability(), ArmorMaterials.DIAMOND.defense(), ArmorMaterials.DIAMOND.enchantmentValue(),
            SoundEvents.ARMOR_EQUIP_GOLD, ArmorMaterials.DIAMOND.toughness(), 0, ArmorMaterials.GOLD.repairIngredient(),
            ResourceKey.create(EquipmentAssets.ROOT_ID, DarkTorchMod.id("judgment")));

    BreastplateItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withColor(Grade.BRIAH.colour);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        out.accept(Grade.BRIAH.title().append(Component.translatable("relic.darktorch.unique").withStyle(ChatFormatting.GRAY)));
        out.accept(Component.translatable(getDescriptionId() + ".does").withStyle(ChatFormatting.GRAY));
        out.accept(Component.translatable(getDescriptionId() + ".lore").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    /** Keeps the worn plate's DULL flag in step, so its stones can go dark for everyone who sees it. */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, net.minecraft.world.entity.Entity holder, EquipmentSlot slot) {
        if (slot != EquipmentSlot.CHEST || !(holder instanceof LivingEntity e)) return;
        boolean dull = dull(e);
        if (stack.getOrDefault(Relics.DULL.get(), false) != dull) stack.set(Relics.DULL.get(), dull);
    }

    public static boolean dull(LivingEntity e) {
        return e.getPersistentData().getLongOr(DULL_UNTIL, 0L) > e.level().getGameTime();
    }

    /** Caps a blow at 4 hearts, then dulls. Runs late, after the other relics have had their say. */
    static void cap(LivingDamageEvent.Pre event) {
        LivingEntity e = event.getEntity();
        if (!e.getItemBySlot(EquipmentSlot.CHEST).is(Relics.BREASTPLATE_OF_JUDGMENT.get()) || paying) return;
        if (event.getNewDamage() <= CAP || dull(e)) return;
        var src = event.getSource();
        if (src.is(DamageTypes.FELL_OUT_OF_WORLD) || src.is(DamageTypes.GENERIC_KILL) || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        event.setNewDamage(CAP);
        e.getPersistentData().putLong(DULL_UNTIL, e.level().getGameTime() + DULL);
        e.getItemBySlot(EquipmentSlot.CHEST).set(Relics.DULL.get(), true);
        if (e.level() instanceof ServerLevel level) {
            level.playSound(null, e.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.8f, 1.6f);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.WAX_ON, e.getX(), e.getY() + 1.2, e.getZ(), 12, 0.3, 0.3, 0.3, 0.05);
        }
    }
}
