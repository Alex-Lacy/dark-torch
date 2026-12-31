package darktorch.garden.makeshift;

import darktorch.DarkTorchMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Where everything the makeshifts bring to the game is registered. */
@Mod(DarkTorchMod.MODID)
public final class MakeshiftGarden {
    static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    /** Never kept with the chunk it stands in. */
    public static final DeferredHolder<EntityType<?>, EntityType<Makeshift>> MAKESHIFT = TYPES.register("garden_makeshift_makeshift",
            key -> EntityType.Builder.<Makeshift>of(Makeshift::new, MobCategory.MISC).sized(0.45f, 1.375f).eyeHeight(1.05f).fireImmune().noSave()
                    .clientTrackingRange(8).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public MakeshiftGarden(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(MAKESHIFT.get(), Makeshift.attributes().build()));
        modBus.addListener(MakeshiftTests::onRegister);
        NeoForge.EVENT_BUS.addListener(MakeshiftCommands::register);
        darktorch.garden.makeshift.parts.LifeParts.register(modBus);
        darktorch.garden.makeshift.parts.PlayParts.register(modBus);
        darktorch.garden.makeshift.parts.GameParts.register(modBus);
    }
}
