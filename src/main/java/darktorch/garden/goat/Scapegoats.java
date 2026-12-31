package darktorch.garden.goat;

import darktorch.DarkTorchMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The scapegoats: kids that take on what happens to you, and wear it. Everything of theirs is in this package, and starts from here. */
@Mod(DarkTorchMod.MODID)
public final class Scapegoats {
    static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<Kid>> KID = TYPES.register("garden_goat_kid", key -> EntityType.Builder.of(Kid::new, MobCategory.MISC).sized(0.6f, 0.9f).eyeHeight(0.75f)
            .clientTrackingRange(8).fireImmune().noLootTable().noSave().noSummon().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public Scapegoats(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(KID.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.SAFE_FALL_DISTANCE, 1000).build()));
        if (FMLEnvironment.getDist().isDedicatedServer()) GoatTests.register(modBus);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> {
            if (e.getServer().getTickCount() % Views.EVERY == 0) Fold.of(e.getServer()).views.pass(e.getServer());
        });
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> GoatCommands.register(e.getDispatcher()));
    }
}
