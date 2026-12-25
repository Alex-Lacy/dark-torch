package darktorch.abyss.kin;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Creatures with bodies and movements of their own, floor by floor. */
public final class BeastMobs {
    private BeastMobs() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    /** Netzach. */
    public static final DeferredHolder<EntityType<?>, EntityType<Boar>> BOAR = type("boar", Boar::new, MobCategory.MONSTER, 1.5f, 1.8f, 1.3f);
    /** Da'at. Whoever plants the tree puts it there: it never comes by itself. */
    public static final DeferredHolder<EntityType<?>, EntityType<TreeSerpent>> TREE_SERPENT = type("tree_serpent", TreeSerpent::new, MobCategory.MISC, 1.8f, 5, 1);

    static {
        for (var type : List.of(BOAR, TREE_SERPENT)) AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> type(String id, EntityType.EntityFactory<T> make, MobCategory kind, float w, float h, float eye) {
        return TYPES.register(id, key -> {
            var of = EntityType.Builder.of(make, kind).sized(w, h).eyeHeight(eye).clientTrackingRange(8);
            return (kind == MobCategory.MONSTER ? of.notInPeaceful() : of).build(ResourceKey.create(Registries.ENTITY_TYPE, key));
        });
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(BeastMobs::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(BOAR.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 70).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.ARMOR, 6).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.STEP_HEIGHT, 1.1).build());
        event.put(TREE_SERPENT.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 20).build());
    }
}
