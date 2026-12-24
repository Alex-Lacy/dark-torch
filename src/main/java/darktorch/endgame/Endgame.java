package darktorch.endgame;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The endgame: everything here asks for things from every corner of the world, so on a Dominion server,
 * where each biome holds its own ores, woods and soils, it can only be reached by trade.
 *
 * - Essences: World (one of each ore), Grove (one log of each wood), Terra (one of each biome's soil).
 * - Essence Condenser: a stack of World Essence and sixteen each of Grove and Terra make Universal Essence.
 * - Abaddon, the Fallen Ophanim: press a Micro Sun into a Corrupted Singularity to call it down. A three-phase
 *   raid boss (see Abaddon); drops Angel Cores and the Eye of the Ophanim.
 * - Angel Core plus Universal Essence: the Solar and Abyssal Blades, the Halo of Flame, the Abyssal Halo
 *   and Divine Wings.
 * - On the side: Brightwater (holy water) and Blasphemous Soil (grows anything, in any light, and harvests it).
 */
public final class Endgame {
    private Endgame() {}

    public static final DeferredItem<Item> WORLD_ESSENCE = item("world_essence", Rarity.UNCOMMON, false);
    public static final DeferredItem<Item> GROVE_ESSENCE = item("grove_essence", Rarity.UNCOMMON, false);
    public static final DeferredItem<Item> TERRA_ESSENCE = item("terra_essence", Rarity.UNCOMMON, false);
    public static final DeferredItem<Item> UNIVERSAL_ESSENCE = item("universal_essence", Rarity.EPIC, true);
    /** Doesn't stack: each core is its own prize. */
    public static final DeferredItem<Item> ANGEL_CORE = ModBlocks.ITEMS.registerItem("angel_core", Item::new,
            p -> p.stacksTo(1).fireResistant().rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .component(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(java.util.List.of(net.minecraft.network.chat.Component.translatable("item.darktorch.angel_core.lore_1"), net.minecraft.network.chat.Component.translatable("item.darktorch.angel_core.lore_2")))));
    static { ModBlocks.addToTab(ANGEL_CORE); }
    /** Abaddon's trophy: held in the off-hand, it makes monsters within 24 blocks glow through walls. */
    public static final DeferredItem<Item> EYE_OF_THE_OPHANIM = ModBlocks.ITEMS.registerItem("eye_of_the_ophanim", Item::new,
            p -> p.stacksTo(1).fireResistant().rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    static { ModBlocks.addToTab(EYE_OF_THE_OPHANIM); }

    /** Universal Essence repairs the endgame gear. */
    public static final TagKey<Item> REPAIRS = TagKey.create(Registries.ITEM, DarkTorchMod.id("repairs_endgame_gear"));
    /** Beyond netherite: tougher, sharper, more enchantable. */
    public static final ToolMaterial CELESTIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 4062, 10.0f, 5.0f, 22, REPAIRS);

    public static final DeferredItem<BladeItem> SOLAR_BLADE = ModBlocks.ITEMS.registerItem("solar_blade", p -> new BladeItem(p, false),
            p -> p.sword(CELESTIAL, 3.0f, -2.2f).fireResistant().rarity(Rarity.EPIC));
    public static final DeferredItem<BladeItem> ABYSSAL_BLADE = ModBlocks.ITEMS.registerItem("abyssal_blade", p -> new BladeItem(p, true),
            p -> p.sword(CELESTIAL, 3.0f, -2.2f).fireResistant().rarity(Rarity.EPIC));
    public static final DeferredItem<Item> HALO_OF_FLAME = worn("halo_of_flame", EquipmentSlot.HEAD);
    public static final DeferredItem<Item> ABYSSAL_HALO = worn("abyssal_halo", EquipmentSlot.HEAD);
    public static final DeferredItem<Item> DIVINE_WINGS = worn("divine_wings", EquipmentSlot.CHEST);

    public static final DeferredBlock<CondenserBlock> ESSENCE_CONDENSER = block("essence_condenser",
            key -> new CondenserBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, key)).mapColor(MapColor.COLOR_PURPLE)
                    .strength(5.0f, 1200f).requiresCorrectToolForDrops().sound(SoundType.LODESTONE).lightLevel(CondenserBlock::light)), Rarity.EPIC);
    public static final DeferredBlock<BlasphemousSoilBlock> BLASPHEMOUS_SOIL = block("blasphemous_soil",
            key -> new BlasphemousSoilBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, key)).mapColor(MapColor.CRIMSON_NYLIUM)
                    .strength(0.6f).sound(SoundType.SOUL_SOIL)), Rarity.RARE);

    /** Where an Eclipse fireball lands: a short-lived piercing blackout (no item; it can't be held). */
    public static final DeferredBlock<BlackoutBlock> BLACKOUT = ModBlocks.BLOCKS.register("blackout", key -> new BlackoutBlock(BlockBehaviour.Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, key)).noCollision().noLootTable().replaceable().strength(-1f, 3600000f)
            .mapColor(MapColor.COLOR_BLACK)));

    public static final DeferredHolder<EntityType<?>, EntityType<Abaddon>> ABADDON = darktorch.ModEntities.TYPES.register("abaddon",
            key -> EntityType.Builder.<Abaddon>of(Abaddon::new, MobCategory.MONSTER).sized(1.68f, 3.84f).fireImmune().clientTrackingRange(16)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<WatchingEye>> WATCHING_EYE = darktorch.ModEntities.TYPES.register("watching_eye",
            key -> EntityType.Builder.<WatchingEye>of(WatchingEye::new, MobCategory.MONSTER).sized(1.5f, 1.5f).fireImmune().clientTrackingRange(16)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public static void register(IEventBus modBus, IEventBus gameBus) {
        modBus.addListener(Endgame::attributes);
        modBus.addListener(HeatGauge::payloads);
        modBus.addListener(WingGauge::payloads);
        EndgameEvents.register(gameBus);
        AbaddonGifts.register(gameBus);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(ABADDON.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, Abaddon.HEALTH).add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 64.0).build());
        event.put(WATCHING_EYE.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, WatchingEye.HEALTH).add(Attributes.ARMOR, 4.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.FOLLOW_RANGE, 32.0).build());
    }

    private static DeferredItem<Item> item(String id, Rarity rarity, boolean glint) {
        DeferredItem<Item> i = ModBlocks.ITEMS.registerItem(id, Item::new, p -> {
            p.rarity(rarity);
            if (glint) p.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true).fireResistant();
            return p;
        });
        ModBlocks.addToTab(i);
        return i;
    }

    @SuppressWarnings("unchecked")
    static ResourceKey<EquipmentAsset> asset(String id) {
        return ResourceKey.create((ResourceKey<net.minecraft.core.Registry<EquipmentAsset>>) (Object) EquipmentAssets.ROOT_ID, DarkTorchMod.id(id));
    }

    private static DeferredItem<Item> worn(String id, EquipmentSlot slot) {
        DeferredItem<Item> i = ModBlocks.ITEMS.registerItem(id, Item::new, p -> {
            if (slot == EquipmentSlot.CHEST) p.component(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(java.util.List.of(
                    net.minecraft.network.chat.Component.translatable("item.darktorch.divine_wings.worn").withStyle(net.minecraft.ChatFormatting.GRAY))));
            if (id.equals("halo_of_flame")) p.component(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(java.util.List.of(
                    darktorch.relic.Grade.YETZIRAH.title().withStyle(s -> s.withItalic(false)),
                    net.minecraft.network.chat.Component.translatable("item.darktorch.halo_of_flame.does").withStyle(net.minecraft.ChatFormatting.GRAY))));
            p.stacksTo(1).fireResistant().rarity(Rarity.EPIC).component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
                    .component(DataComponents.EQUIPPABLE, Equippable.builder(slot).setEquipSound(SoundEvents.ARMOR_EQUIP_NETHERITE).setAsset(asset(id)).build());
            if (slot == EquipmentSlot.CHEST) p.component(DataComponents.GLIDER, Unit.INSTANCE);
            return p;
        });
        ModBlocks.addToTab(i);
        return i;
    }

    private static <B extends Block> DeferredBlock<B> block(String id, java.util.function.Function<net.minecraft.resources.Identifier, B> factory, Rarity rarity) {
        DeferredBlock<B> b = ModBlocks.BLOCKS.register(id, factory);
        ModBlocks.addToTab(ModBlocks.ITEMS.registerItem(id, p -> new BlockItem(b.get(), p), p -> p.useBlockDescriptionPrefix().rarity(rarity)));
        return b;
    }

    /** Loads this class while the registers are open. */
    public static void init() {}
}
