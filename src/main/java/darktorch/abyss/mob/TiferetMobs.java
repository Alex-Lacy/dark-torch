package darktorch.abyss.mob;

import darktorch.DarkTorchMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Tiferet's own creatures. */
public final class TiferetMobs {
    private TiferetMobs() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    /** Scenery until something wakes it, so it isn't counted as a monster and Peaceful leaves it standing. */
    public static final DeferredHolder<EntityType<?>, EntityType<Malach>> MALACH = TYPES.register("malach", key -> EntityType.Builder.of(Malach::new, MobCategory.MISC).sized(1.3f, 4.8f).eyeHeight(4.2f)
            .clientTrackingRange(8).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(MALACH.get(), Malach.createAttributes().build()));
    }
}
