package io.github.alexlacy.darktorch.loot;

import io.github.alexlacy.darktorch.DarkTorchMod;
import io.github.alexlacy.darktorch.ModBlocks;
import io.github.alexlacy.darktorch.ModConfigs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * Darkness Matter drops. Any hostile mob a player kills has a small chance; mobs in the
 * darktorch:always_drops_darkness_matter tag (Dominion's biome token mobs, through Dominion's own
 * dominion:token_mobs tag as an optional entry, so it loads fine without Dominion and follows new token
 * mobs by itself) always drop it, however they die.
 * Datapacks can add or remove mobs from that tag.
 */
public final class DarknessDrops {
    private DarknessDrops() {}

    public static final TagKey<EntityType<?>> ALWAYS_DROPS =
            TagKey.create(Registries.ENTITY_TYPE, DarkTorchMod.id("always_drops_darkness_matter"));

    public static void register(IEventBus gameBus) {
        gameBus.addListener(DarknessDrops::onDrops);
    }

    static void onDrops(LivingDropsEvent event) {
        LivingEntity mob = event.getEntity();
        if (mob.level().isClientSide()) return;
        double chance;
        if (BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(mob.getType()).is(ALWAYS_DROPS)) {
            chance = ModConfigs.GUARANTEED_DROP_CHANCE.getAsDouble();
        } else if (mob instanceof Enemy && event.getSource().getEntity() instanceof Player) {
            chance = ModConfigs.DROP_CHANCE.getAsDouble();
        } else {
            return;
        }
        if (chance <= 0 || mob.getRandom().nextDouble() >= chance) return;
        ItemEntity drop = new ItemEntity(mob.level(), mob.getX(), mob.getY() + 0.5, mob.getZ(), new ItemStack(ModBlocks.DARKNESS_MATTER.get()));
        drop.setDefaultPickUpDelay();
        event.getDrops().add(drop);
    }
}
