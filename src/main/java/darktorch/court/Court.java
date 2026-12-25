package darktorch.court;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Gevurah's court: the Seraph and its coal, and (to come) the trial's Bailiff, Accuser and Executioner. */
public final class Court {
    private Court() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, DarkTorchMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Seraph>> SERAPH = TYPES.register("seraph",
            key -> EntityType.Builder.of(Seraph::new, MobCategory.MONSTER).sized(1.4f, 2.6f).eyeHeight(2.2f).fireImmune().clientTrackingRange(10).updateInterval(1).notInPeaceful()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<SeraphCoal>> COAL = TYPES.register("seraphs_coal",
            key -> EntityType.Builder.<SeraphCoal>of(SeraphCoal::new, MobCategory.MISC).sized(0.5f, 0.5f).fireImmune().clientTrackingRange(8).updateInterval(2)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** A live coal, left in the ash of a Seraph. Picked up bare-handed, it burns. What it is for is the Relics thread's. */
    public static final DeferredItem<Item> COAL_ITEM = AbyssBlocks.ITEMS.registerItem("seraphs_coal", Item::new, p -> p.fireResistant());
    private static final DeferredItem<SpawnEggItem> EGG = AbyssBlocks.ITEMS.registerItem("seraph_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(SERAPH.get()));

    /** The coal has burst on you: for a while the bare face doesn't burn you. No icon; nothing in the game says so. */
    public static final DeferredHolder<MobEffect, MobEffect> CLEANSED = EFFECTS.register("cleansed", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xFFFFFF) {});

    static {
        AbyssBlocks.addToTab(COAL_ITEM);
        AbyssBlocks.addToTab(EGG);
    }

    public static void register(IEventBus modBus, IEventBus gameBus) {
        TYPES.register(modBus);
        EFFECTS.register(modBus);
        modBus.addListener(Court::attributes);
        gameBus.addListener(Court::pickedUp);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(SERAPH.get(), Seraph.createAttributes().build());
    }

    /** Picked up bare-handed, the Seraph's coal costs half a heart. */
    private static void pickedUp(ItemEntityPickupEvent.Post event) {
        if (event.getOriginalStack().is(COAL_ITEM.get()) && event.getPlayer().getMainHandItem().isEmpty() && event.getPlayer().level() instanceof net.minecraft.server.level.ServerLevel level)
            event.getPlayer().hurtServer(level, level.damageSources().inFire(), 1);
    }
}
