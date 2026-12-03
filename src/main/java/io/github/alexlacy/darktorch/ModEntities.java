package io.github.alexlacy.darktorch;

import io.github.alexlacy.darktorch.entity.AbyssalCreeper;
import io.github.alexlacy.darktorch.entity.AbyssalSheep;
import io.github.alexlacy.darktorch.entity.DarkCreeper;
import io.github.alexlacy.darktorch.entity.DarkSheep;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Dark and abyssal sheep (their own species) and dark and abyssal creepers. */
public final class ModEntities {
    private ModEntities() {}

    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<DarkSheep>> DARK_SHEEP = TYPES.register("dark_sheep",
            key -> EntityType.Builder.of(DarkSheep::new, MobCategory.CREATURE).sized(0.9f, 1.3f).eyeHeight(1.235f).clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssalSheep>> ABYSSAL_SHEEP = TYPES.register("abyssal_sheep",
            key -> EntityType.Builder.of(AbyssalSheep::new, MobCategory.CREATURE).sized(0.9f, 1.3f).eyeHeight(1.235f).clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<DarkCreeper>> DARK_CREEPER = TYPES.register("dark_creeper",
            key -> EntityType.Builder.of(DarkCreeper::new, MobCategory.MONSTER).sized(0.6f, 1.7f).clientTrackingRange(8).notInPeaceful()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssalCreeper>> ABYSSAL_CREEPER = TYPES.register("abyssal_creeper",
            key -> EntityType.Builder.of(AbyssalCreeper::new, MobCategory.MONSTER).sized(0.6f, 1.7f).clientTrackingRange(8).notInPeaceful()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    private static final java.util.List<net.neoforged.neoforge.registries.DeferredItem<SpawnEggItem>> EGGS = new java.util.ArrayList<>();

    static {
        egg("dark_sheep_spawn_egg", DARK_SHEEP);
        egg("abyssal_sheep_spawn_egg", ABYSSAL_SHEEP);
        egg("dark_creeper_spawn_egg", DARK_CREEPER);
        egg("abyssal_creeper_spawn_egg", ABYSSAL_CREEPER);
    }

    /** Vanilla creepers move at 0.25; dark ones are a touch quicker. */
    public static final double CREEPER_SPEED = 0.3;

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(ModEntities::attributes);
        modBus.addListener(ModEntities::vanillaTabs);
    }

    /** Also list the eggs with vanilla's spawn eggs, and the wool with the coloured blocks. */
    private static void vanillaTabs(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.SPAWN_EGGS) EGGS.forEach(e -> event.accept(e.get()));
        if (event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.COLORED_BLOCKS) {
            event.accept(ModBlocks.DARK_WOOL.get());
            event.accept(ModBlocks.ABYSSAL_WOOL.get());
        }
    }

    public static final double DARK_FOLLOW_RANGE = 24, ABYSSAL_FOLLOW_RANGE = 32;

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(DARK_SHEEP.get(), Sheep.createAttributes().build());
        event.put(ABYSSAL_SHEEP.get(), Sheep.createAttributes().build());
        // They notice you from further off than a creeper (16 blocks): dark 24, abyssal 32.
        event.put(DARK_CREEPER.get(), Creeper.createAttributes().add(Attributes.MOVEMENT_SPEED, CREEPER_SPEED).add(Attributes.FOLLOW_RANGE, DARK_FOLLOW_RANGE).build());
        event.put(ABYSSAL_CREEPER.get(), Creeper.createAttributes().add(Attributes.MOVEMENT_SPEED, CREEPER_SPEED).add(Attributes.FOLLOW_RANGE, ABYSSAL_FOLLOW_RANGE).build());
    }

    private static void egg(String id, DeferredHolder<EntityType<?>, ? extends EntityType<?>> type) {
        var egg = ModBlocks.ITEMS.registerItem(id, SpawnEggItem::new, p -> p.spawnEgg(type.get()));
        EGGS.add(egg);
        ModBlocks.addToTab(egg);
    }
}
