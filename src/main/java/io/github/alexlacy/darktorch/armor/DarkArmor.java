package io.github.alexlacy.darktorch.armor;

import com.mojang.serialization.Codec;
import io.github.alexlacy.darktorch.DarkTorchMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Dark and abyssal armor: any armor piece (vanilla or modded) darkened at the crafting table. The tier
 * rides on the stack as a data component, so the piece keeps its material, damage, enchantments and
 * trims, and the darkness goes with it onto armor stands. Each worn piece makes the wearer a bigger
 * source of darkness, more for tougher materials (full leather about 7 blocks, full netherite 15); a full dark
 * set gives night vision, and a full abyssal set also lets you see through abyssal cores (but not a
 * corrupted singularity's).
 */
public final class DarkArmor {
    private DarkArmor() {}

    public static final int DARK = 1, ABYSSAL = 2;
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    /**
     * How much darkness each darkened piece adds, by its material: the tougher the armor, the wider the
     * shadow. Four leather pieces darken about 7 blocks out, iron 12, diamond 14 (a dark torch), netherite 15.
     */
    private static final java.util.Map<String, Double> WEIGHT = java.util.Map.of("leather", 2.0, "gold", 2.5, "chainmail", 3.0,
            "copper", 3.0, "turtle_scute", 3.0, "iron", 3.5, "diamond", 4.0, "netherite", 4.5);
    /** Modded armor, whose material isn't known: about iron's. */
    private static final double OTHER_WEIGHT = 3.0;

    public static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, DarkTorchMod.MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TIER = COMPONENTS.register("darkened",
            () -> new DataComponentType.Builder<Integer>().persistent(Codec.intRange(DARK, ABYSSAL)).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, DarkTorchMod.MODID);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DarkenArmorRecipe>> DARKEN_ARMOR = SERIALIZERS.register("darken_armor", () -> DarkenArmorRecipe.SERIALIZER);

    public static void register(IEventBus modBus, IEventBus gameBus) {
        COMPONENTS.register(modBus);
        SERIALIZERS.register(modBus);
        gameBus.addListener(DarkArmor::nightVision);
        gameBus.addListener(DarkArmor::tooltip);
    }

    private static final java.util.Set<String> ENDGAME_HINTS = java.util.Set.of("eye_of_the_ophanim", "world_essence", "grove_essence", "terra_essence", "universal_essence",
            "angel_core", "essence_condenser", "solar_blade", "abyssal_blade", "halo_of_flame", "abyssal_halo", "divine_wings", "blasphemous_soil", "brightwater_bucket");

    /** A how-to line for the ingredients whose use isn't shown by any recipe book. */
    private static String hint(ItemStack stack) {
        if (stack.is(io.github.alexlacy.darktorch.ModBlocks.DARKNESS_SINGULARITY.get().asItem())) return "tooltip.darktorch.singularity_hint";
        if (stack.is(io.github.alexlacy.darktorch.ModBlocks.MICRO_SUN.get().asItem())) return "tooltip.darktorch.sun_hint";
        if (stack.is(io.github.alexlacy.darktorch.ModBlocks.CORRUPTED_SINGULARITY.get().asItem())) return "tooltip.darktorch.corrupted_hint";
        var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (key != null && key.getNamespace().equals(io.github.alexlacy.darktorch.DarkTorchMod.MODID) && ENDGAME_HINTS.contains(key.getPath()))
            return "tooltip.darktorch." + key.getPath();
        return null;
    }

    /** Darkened copies of every vanilla armor set, for the creative tab (and so JEI lists them). */
    public static java.util.List<ItemStack> examples() {
        java.util.List<ItemStack> out = new java.util.ArrayList<>();
        String[] sets = {"leather", "chainmail", "copper", "golden", "iron", "diamond", "netherite"};
        String[] pieces = {"helmet", "chestplate", "leggings", "boots"};
        for (int tier : new int[] {DARK, ABYSSAL}) {
            for (String set : sets) {
                for (String piece : pieces) add(out, set + "_" + piece, tier);
            }
            add(out, "turtle_helmet", tier);
        }
        return out;
    }

    private static void add(java.util.List<ItemStack> out, String id, int tier) {
        var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(Identifier.withDefaultNamespace(id));
        if (item.isEmpty()) return;
        ItemStack stack = new ItemStack(item.get());
        darken(stack, tier);
        out.add(stack);
    }

    /** The vanilla armor looks that have dark and abyssal versions (assets/darktorch/equipment/dark_*.json, abyssal_*.json). */
    private static final java.util.Map<ResourceKey<EquipmentAsset>, String> LOOKS = java.util.Map.of(
            EquipmentAssets.LEATHER, "leather", EquipmentAssets.COPPER, "copper", EquipmentAssets.CHAINMAIL, "chainmail",
            EquipmentAssets.IRON, "iron", EquipmentAssets.GOLD, "gold", EquipmentAssets.DIAMOND, "diamond",
            EquipmentAssets.TURTLE_SCUTE, "turtle_scute", EquipmentAssets.NETHERITE, "netherite");
    /** Every dark or abyssal look, back to the vanilla name it was made from. */
    private static final java.util.Map<ResourceKey<EquipmentAsset>, String> DARK_LOOKS = new java.util.HashMap<>();

    static {
        for (String name : LOOKS.values()) {
            DARK_LOOKS.put(look("dark_" + name), name);
            DARK_LOOKS.put(look("abyssal_" + name), name);
        }
    }

    private static ResourceKey<EquipmentAsset> look(String path) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(DarkTorchMod.MODID, path));
    }

    /**
     * Darkens a piece to a tier: the tier component, and (for vanilla materials) the dark or abyssal look when
     * worn. Everything else on the stack (enchantments, trims, damage, name) stays as it was.
     */
    public static void darken(ItemStack stack, int tier) {
        stack.set(TIER.get(), tier);
        Equippable e = stack.get(DataComponents.EQUIPPABLE);
        if (e == null || e.assetId().isEmpty()) return;
        String name = LOOKS.get(e.assetId().get());
        if (name == null) name = DARK_LOOKS.get(e.assetId().get());
        if (name == null) return;   // modded armor keeps its own look
        Identifier id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        if ("minecraft".equals(id.getNamespace()))
            stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(DarkTorchMod.MODID, (tier == ABYSSAL ? "abyssal_" : "dark_") + id.getPath()));
        stack.set(DataComponents.EQUIPPABLE, new Equippable(e.slot(), e.equipSound(), java.util.Optional.of(look((tier == ABYSSAL ? "abyssal_" : "dark_") + name)),
                e.cameraOverlay(), e.allowedEntities(), e.dispensable(), e.swappable(), e.damageOnHurt(), e.equipOnInteract(), e.canBeSheared(), e.shearingSound()));
    }

    /**
     * Pieces darkened before the dark looks existed kept vanilla's worn look while their icons changed: gives
     * them their dark or abyssal look (worn pieces and the inventory, every half second).
     */
    public static void refreshLooks(Player player) {
        for (EquipmentSlot s : SLOTS) refreshLook(player.getItemBySlot(s));
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) refreshLook(inv.getItem(i));
    }

    private static void refreshLook(ItemStack stack) {
        int tier = tier(stack);
        if (tier == 0) return;
        Equippable e = stack.get(DataComponents.EQUIPPABLE);
        if (e == null || e.assetId().isEmpty()) return;
        Identifier model = stack.get(DataComponents.ITEM_MODEL);
        boolean vanillaIcon = model != null && "minecraft".equals(model.getNamespace());
        if (LOOKS.containsKey(e.assetId().get()) || (DARK_LOOKS.containsKey(e.assetId().get()) && vanillaIcon))
            darken(stack, tier);
    }

    /**
     * True for armor worn in a head, chest, legs or feet slot. Not for things that merely sit in those slots:
     * gliders (elytra, Divine Wings), placeable heads and pumpkins, and Dark Torch's own worn gear.
     */
    public static boolean isArmor(ItemStack stack) {
        Equippable e = stack.get(DataComponents.EQUIPPABLE);
        if (e == null || stack.has(DataComponents.GLIDER) || stack.getItem() instanceof net.minecraft.world.item.BlockItem) return false;
        if (io.github.alexlacy.darktorch.DarkTorchMod.MODID.equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace())) return false;
        for (EquipmentSlot s : SLOTS) if (e.slot() == s) return true;
        return false;
    }

    /**
     * 0 for ordinary items, else {@link #DARK} or {@link #ABYSSAL}. The Abyssal Halo is an abyssal piece
     * of its own. Anything else that isn't armor counts for nothing, even if an older version darkened it.
     */
    public static int tier(ItemStack stack) {
        if (stack.is(io.github.alexlacy.darktorch.endgame.Endgame.ABYSSAL_HALO.get())) return ABYSSAL;
        Integer t = stack.get(TIER.get());
        return t == null || !isArmor(stack) ? 0 : t;
    }

    /** Darkened pieces worn (0..4). */
    public static int pieces(LivingEntity entity) {
        int n = 0;
        for (EquipmentSlot s : SLOTS) if (tier(entity.getItemBySlot(s)) > 0) n++;
        return n;
    }

    /** The lowest tier over all four slots: {@link #ABYSSAL} only for a full abyssal set. */
    public static int setTier(LivingEntity entity) {
        int min = ABYSSAL;
        for (EquipmentSlot s : SLOTS) min = Math.min(min, tier(entity.getItemBySlot(s)));
        return min;
    }

    /** Abyssal pieces worn (0..4). */
    public static int abyssalPieces(LivingEntity entity) {
        int n = 0;
        for (EquipmentSlot s : SLOTS) if (tier(entity.getItemBySlot(s)) == ABYSSAL) n++;
        return n;
    }

    public static boolean anyAbyssal(LivingEntity entity) {
        for (EquipmentSlot s : SLOTS) if (tier(entity.getItemBySlot(s)) == ABYSSAL) return true;
        return false;
    }

    /** Darkness strength the entity's armor gives it (0 if none). */
    public static int strength(LivingEntity entity) {
        double sum = 0;
        for (EquipmentSlot s : SLOTS) {
            ItemStack stack = entity.getItemBySlot(s);
            if (tier(stack) > 0) sum += weight(stack);
        }
        return Math.min(15, (int) Math.round(sum * 0.85));
    }

    private static double weight(ItemStack stack) {
        Equippable e = stack.get(DataComponents.EQUIPPABLE);
        if (e == null || e.assetId().isEmpty()) return OTHER_WEIGHT;
        String name = LOOKS.get(e.assetId().get());
        if (name == null) name = DARK_LOOKS.get(e.assetId().get());
        return name == null ? OTHER_WEIGHT : WEIGHT.getOrDefault(name, OTHER_WEIGHT);
    }

    private static void nightVision(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0 || setTier(player) < DARK) return;
        // Topped up every second, and kept past ten seconds so the screen doesn't flicker as it would near the end.
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
    }

    private static void tooltip(ItemTooltipEvent event) {
        String hint = hint(event.getItemStack());
        if (hint != null) event.getToolTip().add(Component.translatable(hint).withStyle(ChatFormatting.GRAY));
        int t = tier(event.getItemStack());
        if (t == 0) return;
        var lines = event.getToolTip();
        int at = Math.min(1, lines.size());
        lines.add(at, Component.translatable(t == ABYSSAL ? "tooltip.darktorch.abyssal_armor" : "tooltip.darktorch.dark_armor")
                .withStyle(t == ABYSSAL ? ChatFormatting.DARK_PURPLE : ChatFormatting.DARK_GRAY));
    }
}
