package darktorch.court;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Gevurah's court: the Seraph and its coal, and (to come) the trial's Bailiff (and, to come, the Accuser and the Executioner). */
public final class Court {
    private Court() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, DarkTorchMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Seraph>> SERAPH = TYPES.register("seraph",
            key -> EntityType.Builder.of(Seraph::new, MobCategory.MONSTER).sized(1.4f, 2.6f).eyeHeight(2.2f).fireImmune().clientTrackingRange(10).updateInterval(1).notInPeaceful()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<SeraphCoal>> COAL = TYPES.register("seraphs_coal",
            key -> EntityType.Builder.<SeraphCoal>of(SeraphCoal::new, MobCategory.MISC).sized(0.5f, 0.5f).fireImmune().clientTrackingRange(8).updateInterval(2)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public static final DeferredHolder<EntityType<?>, EntityType<Bailiff>> BAILIFF = TYPES.register("bailiff",
            key -> EntityType.Builder.of(Bailiff::new, MobCategory.MONSTER).sized(0.7f, 2.1f).eyeHeight(1.8f).clientTrackingRange(10).notInPeaceful()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<BailiffHook>> HOOK = TYPES.register("bailiffs_hook",
            key -> EntityType.Builder.<BailiffHook>of(BailiffHook::new, MobCategory.MISC).sized(0.4f, 0.4f).clientTrackingRange(8).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<Stake>> STAKE = TYPES.register("bailiffs_stake",
            key -> EntityType.Builder.<Stake>of(Stake::new, MobCategory.MISC).sized(0.6f, 1.0f).clientTrackingRange(8).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public static final DeferredHolder<EntityType<?>, EntityType<Accuser>> ACCUSER = TYPES.register("accuser",
            key -> EntityType.Builder.of(Accuser::new, MobCategory.MONSTER).sized(0.8f, 2.8f).eyeHeight(2.5f).fireImmune().clientTrackingRange(10).updateInterval(1).notInPeaceful()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** The court's writing on the floor, for the eye alone. */
    public static final DeferredHolder<EntityType<?>, EntityType<FireMark>> FIRE_MARK = TYPES.register("fire_mark",
            key -> EntityType.Builder.<FireMark>of(FireMark::new, MobCategory.MISC).sized(0.1f, 0.1f).fireImmune().noSummon().clientTrackingRange(10).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public static final DeferredHolder<EntityType<?>, EntityType<Executioner>> EXECUTIONER = TYPES.register("executioner",
            key -> EntityType.Builder.of(Executioner::new, MobCategory.MONSTER).sized(2.0f, 5.0f).eyeHeight(4.4f).fireImmune().clientTrackingRange(10).updateInterval(1).notInPeaceful()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<Shackles>> SHACKLES = TYPES.register("executioners_shackles",
            key -> EntityType.Builder.<Shackles>of(Shackles::new, MobCategory.MISC).sized(0.7f, 0.5f).fireImmune().noSummon().clientTrackingRange(8).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** A live coal, left in the ash of a Seraph. Picked up bare-handed, it burns. What it is for is the Relics thread's. */
    public static final DeferredItem<Item> COAL_ITEM = AbyssBlocks.ITEMS.registerItem("seraphs_coal", Item::new, p -> p.fireResistant());
    private static final DeferredItem<SpawnEggItem> EGG = AbyssBlocks.ITEMS.registerItem("seraph_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(SERAPH.get()));
    private static final DeferredItem<SpawnEggItem> ACCUSER_EGG = AbyssBlocks.ITEMS.registerItem("accuser_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(ACCUSER.get()));
    private static final DeferredItem<SpawnEggItem> EXECUTIONER_EGG = AbyssBlocks.ITEMS.registerItem("executioner_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(EXECUTIONER.get()));
    private static final DeferredItem<SpawnEggItem> BAILIFF_EGG = AbyssBlocks.ITEMS.registerItem("bailiff_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(BAILIFF.get()));

    /** The coal has burst on you: for a while the bare face doesn't burn you. No icon; nothing in the game says so. */
    public static final DeferredHolder<MobEffect, MobEffect> CLEANSED = EFFECTS.register("cleansed", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xFFFFFF) {});

    static {
        AbyssBlocks.addToTab(COAL_ITEM);
        AbyssBlocks.addToTab(EGG);
        AbyssBlocks.addToTab(BAILIFF_EGG);
        AbyssBlocks.addToTab(ACCUSER_EGG);
        AbyssBlocks.addToTab(EXECUTIONER_EGG);
    }

    public static void register(IEventBus modBus, IEventBus gameBus) {
        TYPES.register(modBus);
        EFFECTS.register(modBus);
        modBus.addListener(Court::attributes);
        gameBus.addListener(Court::pickedUp);
        gameBus.addListener(Court::pearl);
        darktorch.court.trial.TrialBlocks.register(modBus);
        darktorch.court.trial.Trial.register(gameBus);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(SERAPH.get(), Seraph.createAttributes().build());
        event.put(BAILIFF.get(), Bailiff.createAttributes().build());
        event.put(ACCUSER.get(), Accuser.createAttributes().build());
        event.put(EXECUTIONER.get(), Executioner.createAttributes().build());
    }

    /** Picked up bare-handed, the Seraph's coal costs half a heart. */
    private static void pickedUp(ItemEntityPickupEvent.Post event) {
        if (event.getOriginalStack().is(COAL_ITEM.get()) && event.getPlayer().getMainHandItem().isEmpty() && event.getPlayer().level() instanceof net.minecraft.server.level.ServerLevel level)
            event.getPlayer().hurtServer(level, level.damageSources().inFire(), 1);
    }

    /** A pearl thrown past the chain's length lands at its end. */
    private static void pearl(EntityTeleportEvent.EnderPearl event) {
        Stake s = Stake.holding(event.getPlayer().level(), event.getPlayer());
        if (s == null) return;
        net.minecraft.world.phys.Vec3 from = s.anchor(), to = event.getTarget().add(0, event.getPlayer().getBbHeight() * 0.5, 0), out = to.subtract(from);
        if (out.length() <= s.length()) return;
        net.minecraft.world.phys.Vec3 end = from.add(out.normalize().scale(s.length())).subtract(0, event.getPlayer().getBbHeight() * 0.5, 0);
        event.setTargetX(end.x);
        event.setTargetY(end.y);
        event.setTargetZ(end.z);
    }
}
