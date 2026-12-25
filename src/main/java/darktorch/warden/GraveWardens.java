package darktorch.warden;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Everything Binah's Grave Warden adds to the game: itself, its skeletons, its thrown scythe and its spawn egg. */
public final class GraveWardens {
    private GraveWardens() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    /** Sized as it rides; on foot it is narrower and shorter (see {@link GraveWarden}). */
    public static final DeferredHolder<EntityType<?>, EntityType<GraveWarden>> GRAVE_WARDEN = TYPES.register("grave_warden",
            key -> EntityType.Builder.of(GraveWarden::new, MobCategory.MONSTER).sized(1.6f, 3.8f).eyeHeight(3.3f).fireImmune().clientTrackingRange(10).updateInterval(1).notInPeaceful()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<GraveSkeleton>> GRAVE_SKELETON = TYPES.register("grave_skeleton",
            key -> EntityType.Builder.of(GraveSkeleton::new, MobCategory.MONSTER).sized(0.6f, 1.99f).eyeHeight(1.74f).clientTrackingRange(8).notInPeaceful()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<WardenScythe>> WARDEN_SCYTHE = TYPES.register("warden_scythe",
            key -> EntityType.Builder.<WardenScythe>of(WardenScythe::new, MobCategory.MISC).sized(2f, 0.5f).fireImmune().noSave().noSummon().clientTrackingRange(8).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DarkTorchMod.MODID);
    /** Has no item: it can't be taken. */
    public static final DeferredBlock<StandingScythe> STANDING_SCYTHE = ModBlocks.BLOCKS.register("standing_scythe", k -> new StandingScythe(BlockBehaviour.Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, k)).mapColor(MapColor.METAL).strength(-1, 3600000).noLootTable().noOcclusion().pushReaction(PushReaction.IMMOVEABLE).sound(SoundType.NETHERITE_BLOCK)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StandingScythe.Standing>> STANDING_SCYTHE_ENTITY =
            BLOCK_ENTITIES.register("standing_scythe", () -> new BlockEntityType<>(StandingScythe.Standing::new, STANDING_SCYTHE.get()));

    private static final DeferredItem<SpawnEggItem> EGG = ModBlocks.ITEMS.registerItem("grave_warden_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(GRAVE_WARDEN.get()));

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        WardenSounds.register(modBus);
        ModBlocks.addToTab(EGG);
        modBus.addListener(GraveWardens::attributes);
        modBus.addListener(GraveWardens::vanillaTabs);
        Grounding.register(NeoForge.EVENT_BUS);
        darktorch.boss.Routines.register();
        NeoForge.EVENT_BUS.addListener(GraveSkeleton::landed);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(GRAVE_WARDEN.get(), GraveWarden.createAttributes().build());
        event.put(GRAVE_SKELETON.get(), GraveSkeleton.createAttributes().build());
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) event.accept(EGG.get());
    }
}
