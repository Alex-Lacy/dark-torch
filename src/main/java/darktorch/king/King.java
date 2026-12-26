package darktorch.king;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Malki-Tzedek, the King of Tithes (abyss-chesed-spec.md section 10, and chesed-boss-king-of-tithes.md for his fight):
 * his palaces' throne halls, the Tithe Coffer, the King's Due, his Favour, his tribute and his hoard.
 */
public final class King {
    private King() {}

    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, DarkTorchMod.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DarkTorchMod.MODID);

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, DarkTorchMod.MODID);

    /** About 2.2 wide and 5.2 tall standing: his clouds reach far past it, but they can't be struck. */
    public static final DeferredHolder<EntityType<?>, EntityType<KingOfTithes>> KING = TYPES.register("king_of_tithes",
            key -> EntityType.Builder.of(KingOfTithes::new, MobCategory.MONSTER).sized(2.2f, 5.2f).eyeHeight(4.6f).fireImmune().clientTrackingRange(12).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** One of his clouds, out over the hall. */
    public static final DeferredHolder<EntityType<?>, EntityType<KingCloud>> CLOUD = TYPES.register("king_cloud",
            key -> EntityType.Builder.<KingCloud>of(KingCloud::new, MobCategory.MISC).sized(2f, 1f).fireImmune().noSave().noSummon().clientTrackingRange(8)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** Anointed: the oil holds wings down. */
    public static final DeferredHolder<MobEffect, MobEffect> OILED = EFFECTS.register("anointed", () -> new MobEffect(MobEffectCategory.HARMFUL, 0xE8C25A) {});

    private static BlockBehaviour.Properties stone(ResourceKey<Block> key) {
        return BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.QUARTZ).sound(SoundType.CALCITE);
    }

    public static final DeferredBlock<TitheCofferBlock> COFFER = ModBlocks.BLOCKS.register("tithe_coffer", key -> new TitheCofferBlock(
            stone(ResourceKey.create(Registries.BLOCK, key)).mapColor(MapColor.GOLD).strength(6f, 1200f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()
                    .lightLevel(s -> s.getValue(TitheCofferBlock.LIT) ? 14 : 0)
                    .pushReaction(PushReaction.IMMOVEABLE)));
    /** The great empty throne. Break any block of it and he comes at once. */
    public static final DeferredBlock<ThroneMarbleBlock> THRONE = ModBlocks.BLOCKS.register("throne_marble", key -> new ThroneMarbleBlock(
            stone(ResourceKey.create(Registries.BLOCK, key)).strength(4f, 1200f).requiresCorrectToolForDrops().noOcclusion().pushReaction(PushReaction.IMMOVEABLE)));
    /** A window in the wall round the throne: lit while the storm in his hall still has that charge. */
    public static final DeferredBlock<HallWindowBlock> WINDOW = ModBlocks.BLOCKS.register("hall_window", key -> new HallWindowBlock(
            stone(ResourceKey.create(Registries.BLOCK, key)).strength(-1f, 3600000f).noLootTable().pushReaction(PushReaction.IMMOVEABLE)
                    .lightLevel(s -> s.getValue(HallWindowBlock.LIT) ? 12 : 0)));
    /** The rack of lightning rods beside the gate: use it to take one. */
    public static final DeferredBlock<RodRackBlock> RACK = ModBlocks.BLOCKS.register("rod_rack", key -> new RodRackBlock(
            stone(ResourceKey.create(Registries.BLOCK, key)).strength(-1f, 3600000f).noLootTable().noOcclusion().pushReaction(PushReaction.IMMOVEABLE)));

    /** The bread and the cup he sets out on his knee. Eat, and he is spared. */
    public static final DeferredBlock<BreadAndWineBlock> BREAD = ModBlocks.BLOCKS.register("bread_and_wine", key -> new BreadAndWineBlock(
            stone(ResourceKey.create(Registries.BLOCK, key)).mapColor(MapColor.WOOD).strength(-1f, 3600000f).noLootTable().noOcclusion().sound(SoundType.WOOD)
                    .pushReaction(PushReaction.IMMOVEABLE).lightLevel(s -> 6)));

    public static final DeferredItem<BlockItem> COFFER_ITEM = item("tithe_coffer", COFFER);
    public static final DeferredItem<BlockItem> THRONE_ITEM = item("throne_marble", THRONE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TitheCofferBlock.Coffer>> COFFER_ENTITY =
            BLOCK_ENTITIES.register("tithe_coffer", () -> new BlockEntityType<>(TitheCofferBlock.Coffer::new, COFFER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RodRackBlock.Rack>> RACK_ENTITY =
            BLOCK_ENTITIES.register("rod_rack", () -> new BlockEntityType<>(RodRackBlock.Rack::new, RACK.get()));

    public static final DeferredHolder<MenuType<?>, MenuType<CofferMenu>> COFFER_MENU = MENUS.register("tithe_coffer", () -> IMenuTypeExtension.create((id, inv, buf) -> new CofferMenu(id, inv)));

    private static DeferredItem<BlockItem> item(String id, DeferredBlock<? extends Block> block) {
        DeferredItem<BlockItem> item = ModBlocks.ITEMS.registerItem(id, p -> new BlockItem(block.get(), p), p -> p.useBlockDescriptionPrefix());
        darktorch.abyss.AbyssBlocks.addToTab(item);
        return item;
    }

    public static void register(IEventBus modBus, IEventBus gameBus) {
        MENUS.register(modBus);
        TYPES.register(modBus);
        EFFECTS.register(modBus);
        modBus.addListener(King::attributes);
        gameBus.addListener(KingFight::placed);
        // A fight the server stopped in the middle of lets go of its King, and of his world with him.
        gameBus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> KingFight.FIGHTS.clear());
        gameBus.addListener(King::oiled);
        BLOCK_ENTITIES.register(modBus);
        gameBus.addListener(KingsDue::tick);
        gameBus.addListener(ThroneHall::broken);
        gameBus.addListener(Tithes::commands);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(KING.get(), KingOfTithes.createAttributes().build());
    }

    /** The oil holds wings down: no elytra lift and no flight while it lasts. */
    private static void oiled(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.hasEffect(OILED)) return;
        boolean fell = false;
        if (p.isFallFlying()) {
            p.stopFallFlying();
            fell = true;
        }
        if (p.getAbilities().flying && !p.isCreative() && !p.isSpectator()) {
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
            fell = true;
        }
        if (fell) p.sendOverlayMessage(Component.translatable("message.darktorch.king.oiled"));
    }
}
