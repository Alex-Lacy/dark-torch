package darktorch.abyss.mob;

import static darktorch.abyss.mob.Twin.Role.*;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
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

    public static final DeferredHolder<EntityType<?>, EntityType<Javelin>> JAVELIN = TYPES.register("javelin", key -> EntityType.Builder.<Javelin>of(Javelin::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.5f)
            .clientTrackingRange(4).updateInterval(20).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** What the archers shoot, what a Malach shoots, and what a Hierophant calls up. */
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssArrow>> PORCELAIN_ARROW = arrow("porcelain_arrow"), ANGEL_ARROW = arrow("angel_arrow");
    public static final DeferredHolder<EntityType<?>, EntityType<StoneJaw>> STONE_JAW = TYPES.register("stone_jaw", key -> EntityType.Builder.<StoneJaw>of(StoneJaw::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.8f)
            .clientTrackingRange(6).updateInterval(2).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    private static DeferredHolder<EntityType<?>, EntityType<AbyssArrow>> arrow(String name) {
        return TYPES.register(name, key -> EntityType.Builder.<AbyssArrow>of(AbyssArrow::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.5f).eyeHeight(0.13f)
                .clientTrackingRange(4).updateInterval(20).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    }

    public static final DeferredHolder<EntityType<?>, EntityType<Doorkeeper>> DOORKEEPER = TYPES.register("doorkeeper", key -> EntityType.Builder.of(Doorkeeper::new, MobCategory.MONSTER).noLootTable().sized(1.5f, 5.6f).eyeHeight(5)
            .clientTrackingRange(8).fireImmune().notInPeaceful().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<LightDoor>> LIGHT_DOOR = TYPES.register("light_door", key -> EntityType.Builder.<LightDoor>of(LightDoor::new, MobCategory.MISC).noLootTable().sized(1.6f, 2.8f)
            .clientTrackingRange(6).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public static final DeferredHolder<EntityType<?>, EntityType<WoodKing>> WOOD_KING = TYPES.register("wood_king", key -> EntityType.Builder.of(WoodKing::new, MobCategory.MONSTER).noLootTable().sized(0.6f, 1.8f).eyeHeight(1.62f)
            .clientTrackingRange(8).updateInterval(1).notInPeaceful().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<GroveSpear>> GROVE_SPEAR = TYPES.register("grove_spear", key -> EntityType.Builder.<GroveSpear>of(GroveSpear::new, MobCategory.MISC).noLootTable().sized(0.3f, 2f)
            .clientTrackingRange(6).updateInterval(1).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** The two halves of a dead king, and what's in their hall. */
    public static final DeferredHolder<EntityType<?>, EntityType<Disputer>> DISPUTER_ELDER = TYPES.register("disputer_elder", key -> EntityType.Builder.of(Disputer::new, MobCategory.MONSTER).noLootTable().sized(1.0f, 2.8f)
            .clientTrackingRange(8).updateInterval(1).fireImmune().eyeHeight(2.5f).notInPeaceful().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<Disputer>> DISPUTER_YOUNGER = TYPES.register("disputer_younger", key -> EntityType.Builder.of(Disputer::new, MobCategory.MONSTER).noLootTable().sized(0.8f, 2.8f)
            .clientTrackingRange(8).updateInterval(1).fireImmune().eyeHeight(2.5f).notInPeaceful().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<GreatScales>> GREAT_SCALES = TYPES.register("great_scales", key -> EntityType.Builder.<GreatScales>of(GreatScales::new, MobCategory.MISC).noLootTable().sized(1f, 1f)
            .clientTrackingRange(8).updateInterval(1).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<ScalePan>> SCALE_PAN = TYPES.register("scale_pan", key -> EntityType.Builder.<ScalePan>of(ScalePan::new, MobCategory.MISC).noLootTable().sized(4.4f, 0.5f)
            .clientTrackingRange(8).updateInterval(1).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<HallThrone>> HALL_THRONE = TYPES.register("hall_throne", key -> EntityType.Builder.<HallThrone>of(HallThrone::new, MobCategory.MISC).noLootTable().sized(1.8f, 3.4f)
            .clientTrackingRange(8).updateInterval(1).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<RebukeBolt>> REBUKE_BOLT = TYPES.register("rebuke_bolt", key -> EntityType.Builder.<RebukeBolt>of(RebukeBolt::new, MobCategory.MISC).noLootTable().sized(0.4f, 0.4f)
            .clientTrackingRange(8).updateInterval(1).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** The pairs, one type for each of the two where they differ. */
    public static final Map<Twin.Role, DeferredHolder<EntityType<?>, EntityType<Twin>>> TWINS = new EnumMap<>(Twin.Role.class);

    static {
        AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem("doorkeeper_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(DOORKEEPER.get())));
        for (Twin.Role role : Twin.Role.values()) {
            float w = role == Twin.Role.PUTTO ? 0.5f : role == Twin.Role.HOUND ? 0.8f : 0.65f, h = role == Twin.Role.PUTTO ? 0.95f : role == Twin.Role.HOUND ? 1.2f : 2.1f;
            var type = TYPES.<EntityType<Twin>>register(role.name().toLowerCase(Locale.ROOT).replace("shield", "shield_bearer").replace("spear", "spear_bearer"), key -> EntityType.Builder.<Twin>of((t, level) -> new Twin(t, level, role), MobCategory.MONSTER)
                    .sized(w, h).eyeHeight(h * 0.88f).clientTrackingRange(8).notInPeaceful().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
            TWINS.put(role, type);
            AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
        }
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(MALACH.get(), Malach.createAttributes().build());
            e.put(DISPUTER_ELDER.get(), Disputer.createAttributes().build());
            e.put(DISPUTER_YOUNGER.get(), Disputer.createAttributes().build());
            e.put(WOOD_KING.get(), WoodKing.createAttributes().build());
            e.put(DOORKEEPER.get(), Doorkeeper.createAttributes().build());
            TWINS.forEach((role, type) -> e.put(type.get(), Twin.attributes(role).build()));
        });
        NeoForge.EVENT_BUS.addListener(Twin::corded);
    }

    private static final Twin.Role[][] PAIRS = {{DIOSCURUS, DIOSCURUS}, {HUNTER, HOUND}, {SHIELD, SPEAR}, {PUTTO, PUTTO}, {HIEROPHANT, HIEROPHANT}, {ACOLYTE, ACOLYTE}};
    private static final int[] OFTEN = {16, 18, 22, 10, 12, 22};

    /** Puts a pair on the ground there. They're never apart, so if there isn't room for two, nothing comes. */
    static boolean spawn(ServerLevel level, BlockPos at, RandomSource r, int room) {
        if (room < 2) return false;
        int k = r.nextInt(100), which = 0;
        while (k >= OFTEN[which]) k -= OFTEN[which++];
        return pair(level, at, PAIRS[which]);
    }

    /** A pair of one kind or another. */
    public static boolean pair(ServerLevel level, BlockPos at, Twin.Role... roles) {
        Twin one = TWINS.get(roles[0]).get().spawn(level, at, EntitySpawnReason.NATURAL), two = TWINS.get(roles[1]).get().spawn(level, at, EntitySpawnReason.NATURAL);
        if (one != null && two != null) one.with(two);
        return one != null || two != null;
    }
}
