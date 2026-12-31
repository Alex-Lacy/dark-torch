package darktorch.garden.goat;

import darktorch.DarkTorchMod;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The scapegoats: kids that take on what happens to you, and wear it. Everything of theirs is in this package, and starts from here. */
@Mod(DarkTorchMod.MODID)
public final class Scapegoats {
    static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<Kid>> KID = TYPES.register("garden_goat_kid", key -> EntityType.Builder.of(Kid::new, MobCategory.MISC).sized(0.6f, 0.9f).eyeHeight(0.75f)
            .clientTrackingRange(8).fireImmune().noLootTable().noSave().noSummon().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DarkTorchMod.MODID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);
    static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DarkTorchMod.MODID);
    static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, DarkTorchMod.MODID);
    /** Whose knot a thread came off. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> OF = COMPONENTS.registerComponentType("garden_goat_of", b -> b.persistent(UUIDUtil.STRING_CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));
    public static final DeferredItem<GoatThread> THREAD = ITEMS.registerItem("garden_goat_thread", GoatThread::new, p -> p);
    /** As hard as a fence for its owner. Nobody else can break it ({@link GoatPost#getDestroyProgress}), and nor can a blast or a piston. */
    public static final DeferredBlock<GoatPost> POST = BLOCKS.registerBlock("garden_goat_post", GoatPost::new, p -> p.mapColor(MapColor.WOOD).strength(2, 3600000).sound(SoundType.WOOD).noLootTable().pushReaction(PushReaction.IMMOVEABLE));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoatPost.Knotted>> KNOTTED = ENTITIES.register("garden_goat_post", () -> new BlockEntityType<>(GoatPost.Knotted::new, POST.get()));

    public Scapegoats(IEventBus modBus) {
        TYPES.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        COMPONENTS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(THREAD.get());
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock e) -> Knots.uses(e));
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract e) -> Knots.uses(e));
        // Before anything else that using one does.
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, (PlayerInteractEvent.EntityInteract e) -> Bells.uses(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Open e) -> Knots.opens(e));
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(KID.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.SAFE_FALL_DISTANCE, 1000).build()));
        if (FMLEnvironment.getDist().isDedicatedServer()) GoatTests.register(modBus);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> {
            Moments.tick();
            if (e.getServer().getTickCount() % Views.EVERY == 0) Fold.of(e.getServer()).views.pass(e.getServer());
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> {
            Moments.clear();
            Bells.clear();
        });
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> GoatCommands.register(e.getDispatcher()));
    }
}
