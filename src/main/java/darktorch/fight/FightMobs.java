package darktorch.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.boss.Routines;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The later bosses, and what belongs to their fights. */
public final class FightMobs {
    private FightMobs() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    private static final DeferredRegister<net.minecraft.world.effect.MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, DarkTorchMod.MODID);
    /** Every boss here, by name, for the command. */
    static final Map<String, DeferredHolder<EntityType<?>, ? extends EntityType<? extends Fight<?>>>> BOSSES = new LinkedHashMap<>();

    public static final DeferredHolder<EntityType<?>, EntityType<GreatBoar>> GREAT_BOAR = boss("great_boar", GreatBoar::new, 3.4f, 4.2f);
    public static final DeferredHolder<EntityType<?>, EntityType<BoarFlowers>> BOAR_FLOWERS = thing("boar_flowers", BoarFlowers::new, 3, 0.9f);

    public static final DeferredHolder<EntityType<?>, EntityType<Smith>> SMITH = boss("smith", Smith::new, 2, 4.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<WeepingMother>> WEEPING_MOTHER = boss("weeping_mother", WeepingMother::new, 1, 1);
    public static final DeferredHolder<EntityType<?>, EntityType<Keeper>> HORN_GATE = boss("horn_gate", Keeper::new, 2.4f, 4.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<AtBay>> UNICORN_AT_BAY = boss("unicorn_at_bay", AtBay::new, 1.3f, 1.9f);
    public static final DeferredHolder<EntityType<?>, EntityType<Hinderer>> HINDERER = boss("hinderer", Hinderer::new, 1.8f, 3);
    /** The yard, and the seven's one mind. */
    public static final DeferredHolder<EntityType<?>, EntityType<LeanKine>> LEAN_KINE = boss("lean_kine", LeanKine::new, 0.5f, 0.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<Kine>> KINE = boss("kine", Kine::new, 2.4f, 4.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<Hermit>> GREAT_HERMIT = boss("great_hermit", Hermit::new, 3.6f, 3);
    public static final DeferredHolder<EntityType<?>, EntityType<MillGiant>> MILL_GIANT = boss("mill_giant", MillGiant::new, 7, 10);
    public static final DeferredHolder<EntityType<?>, EntityType<ChainedDragon>> CHAINED_DRAGON = boss("chained_dragon", ChainedDragon::new, 10, 20);
    public static final DeferredHolder<EntityType<?>, EntityType<Vintner>> VINTNER = boss("lord_of_the_vintage", Vintner::new, 1.9f, 4);
    public static final DeferredHolder<EntityType<?>, EntityType<Reveller>> REVELLER = boss("reveller", Reveller::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<Ziz>> ZIZ = boss("ziz", Ziz::new, 6, 5.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<Swallower>> SWALLOWER = boss("swallower", Swallower::new, 7, 11);
    public static final DeferredHolder<EntityType<?>, EntityType<Astrologer>> ASTROLOGER = boss("astrologer", Astrologer::new, 1.2f, 3.5f);
    /** What was in him. It only ever comes out of him, so there's no egg of it. */
    public static final DeferredHolder<EntityType<?>, EntityType<DistantProxy>> DISTANT_PROXY = eggless("distant_proxy", DistantProxy::new, 0.6f, 1.8f);
    /** Where it went: a hole in the chart a hand wide, that goes down for ever. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.Block> WEIGHTS_END = AbyssBlocks.bare("weights_end", net.minecraft.world.level.block.Block::new, p -> p.mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).strength(-1, 3600000).noLootTable().noOcclusion().sound(net.minecraft.world.level.block.SoundType.DEEPSLATE_TILES));
    /** The same a block wide, and it can be fallen into. Which of the two it leaves is up to "hole" in its numbers. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<VoidHoleBlock> VOID_HOLE = AbyssBlocks.bare("void_hole", VoidHoleBlock::new, p -> p.mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).strength(-1, 3600000).noLootTable().noCollision().noOcclusion().isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false).pushReaction(net.minecraft.world.level.material.PushReaction.IMMOVEABLE).sound(net.minecraft.world.level.block.SoundType.DEEPSLATE_TILES));
    public static final DeferredHolder<EntityType<?>, EntityType<GreatBeetle>> GREAT_BEETLE = boss("great_beetle", GreatBeetle::new, 4.4f, 3.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<FeltDark>> FELT_DARK = boss("felt_dark", FeltDark::new, 2.6f, 3.9f);
    public static final DeferredHolder<EntityType<?>, EntityType<Coverer>> COVERER = boss("coverer", Coverer::new, 1.6f, 3.2f);
    public static final DeferredHolder<EntityType<?>, EntityType<FrogKing>> FROG_KING = boss("frog_king", FrogKing::new, 7.4f, 5);
    public static final DeferredHolder<EntityType<?>, EntityType<Glutton>> GLUTTON = boss("glutton", Glutton::new, 3.4f, 3.8f);
    public static final DeferredHolder<EntityType<?>, EntityType<Ladon>> LADON = boss("ladon", Ladon::new, 2.4f, 9);
    public static final DeferredHolder<EntityType<?>, EntityType<Atalanta>> ATALANTA = boss("atalanta", Atalanta::new, 0.8f, 2.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<General>> GENERAL = boss("victors_general", General::new, 0.9f, 3.1f);
    public static final DeferredHolder<EntityType<?>, EntityType<Argus>> ARGUS = boss("argus", Argus::new, 1.9f, 4.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<RedRider>> RED_RIDER = boss("red_rider", RedRider::new, 1.6f, 3.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<Lilith>> LILITH = boss("lilith", Lilith::new, 0.8f, 1.9f);
    /** This is only the middle of its face, where nobody can touch it. */
    public static final DeferredHolder<EntityType<?>, EntityType<FaceOfTheDeep>> FACE_OF_THE_DEEP = boss("face_of_the_deep", FaceOfTheDeep::new, 0.5f, 0.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<Watcher>> WATCHER = boss("watcher", Watcher::new, 0.9f, 3.5f);
    /** Its lids and lips, which are the Deep to look at but give back no light; its eyes, and the inside of its mouth. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.Block> DEEP_LID = AbyssBlocks.block("deep_lid", net.minecraft.world.level.block.Block::new, p -> p.mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).strength(-1, 3600000).noLootTable().sound(net.minecraft.world.level.block.SoundType.GLASS));
    public static final net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.Block> DEEP_EYE = AbyssBlocks.block("deep_eye", net.minecraft.world.level.block.Block::new, p -> p.mapColor(net.minecraft.world.level.material.MapColor.COLOR_LIGHT_GRAY).strength(-1, 3600000).noLootTable().sound(net.minecraft.world.level.block.SoundType.HONEY_BLOCK));
    public static final net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.Block> DEEP_FLESH = AbyssBlocks.block("deep_flesh", net.minecraft.world.level.block.Block::new, p -> p.mapColor(net.minecraft.world.level.material.MapColor.COLOR_GRAY).strength(-1, 3600000).noLootTable().sound(net.minecraft.world.level.block.SoundType.HONEY_BLOCK));
    /** Whatever of its skin has come up off the flat: brows, nose, lips, and lids over the ball of an eye. It's wet, and pale along its edges. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.Block> DEEP_FOLD = AbyssBlocks.block("deep_fold", net.minecraft.world.level.block.Block::new, p -> p.mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).strength(-1, 3600000).noLootTable().sound(net.minecraft.world.level.block.SoundType.GLASS));
    /** The ditch round an open eye, which its lashes make a ladder of. The lashes themselves are drawn with the lids. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.Block> DEEP_LASH = AbyssBlocks.block("deep_lash", p -> new net.minecraft.world.level.block.Block(p) {
        @Override
        protected net.minecraft.world.level.block.RenderShape getRenderShape(net.minecraft.world.level.block.state.BlockState state) {
            return net.minecraft.world.level.block.RenderShape.INVISIBLE;
        }
    }, p -> p.mapColor(net.minecraft.world.level.material.MapColor.NONE).strength(-1, 3600000).noLootTable().noCollision().noOcclusion().sound(net.minecraft.world.level.block.SoundType.HONEY_BLOCK));
    /** This is only its hinge. */
    public static final DeferredHolder<EntityType<?>, EntityType<Obelus>> OBELUS = boss("obelus", Obelus::new, 1.4f, 1.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<Prop>> PROP = thing("fight_prop", Prop::new, 1, 1);

    /** The game won't let anybody ride what it can't save, so this can be; but one that's loaded belongs to nobody, and goes. */
    public static final DeferredHolder<EntityType<?>, EntityType<Seat>> SEAT = TYPES.register("fight_seat", key -> EntityType.Builder.of(Seat::new, MobCategory.MISC).noLootTable().sized(0.2f, 0.2f).clientTrackingRange(8).updateInterval(1).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** The stones of its Court. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<RingingShardBlock> RINGING_SHARD = AbyssBlocks.bare("ringing_shard", RingingShardBlock::new, p -> p.mapColor(net.minecraft.world.level.material.MapColor.GOLD).strength(-1, 3600000).noLootTable().noOcclusion().sound(net.minecraft.world.level.block.SoundType.AMETHYST).pushReaction(net.minecraft.world.level.material.PushReaction.IMMOVEABLE));
    public static final DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<RingingShardBlock.Hung>> RINGING_SHARD_ENTITY = AbyssBlocks.BLOCK_ENTITIES.register("ringing_shard", () -> new net.minecraft.world.level.block.entity.BlockEntityType<>(RingingShardBlock.Hung::new, RINGING_SHARD.get()));
    public static final DeferredHolder<EntityType<?>, EntityType<SeatedCast>> SEATED_CAST = TYPES.register("seated_cast", key -> EntityType.Builder.of(SeatedCast::new, MobCategory.MISC).noLootTable().sized(0.8f, 1.4f).clientTrackingRange(8).updateInterval(20).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public static final DeferredHolder<EntityType<?>, EntityType<Hunter>> TIDE_HUNTER = boss("tide_hunter", Hunter::new, 3.6f, 3.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<WhiteKnight>> WHITE_KNIGHT = boss("white_knight", WhiteKnight::new, 1.6f, 3.4f);
    /** What his challenger rides. */
    public static final DeferredHolder<EntityType<?>, EntityType<Nag>> NAG = TYPES.register("fight_nag", key -> EntityType.Builder.of(Nag::new, MobCategory.MISC).noLootTable().sized(1.3f, 1.7f).clientTrackingRange(8).updateInterval(1).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<LampEater>> LAMP_EATER = boss("lamp_eater", LampEater::new, 3.4f, 6);
    public static final DeferredHolder<EntityType<?>, EntityType<EelMother>> EEL_MOTHER = boss("eel_mother", EelMother::new, 2.6f, 2.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<MoonMan>> MOON_MAN = boss("moon_man", MoonMan::new, 2, 5.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<MoltenCalf>> MOLTEN_CALF = boss("molten_calf", MoltenCalf::new, 3.4f, 4.6f);
    /** This is only the nib of its pen. */
    public static final DeferredHolder<EntityType<?>, EntityType<Chashmalim>> CHASHMALIM = boss("chashmalim", Chashmalim::new, 1, 1);
    public static final DeferredHolder<EntityType<?>, EntityType<Unkindness>> UNKINDNESS = boss("unkindness", Unkindness::new, 1, 1);
    public static final DeferredHolder<EntityType<?>, EntityType<Concordancer>> CONCORDANCER = boss("concordancer", Concordancer::new, 0.9f, 3);
    public static final DeferredHolder<EntityType<?>, EntityType<Wrestler>> WRESTLER = boss("wrestler", Wrestler::new, 0.9f, 2.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<Amanuensis>> AMANUENSIS = boss("amanuensis", Amanuensis::new, 1, 1);
    /** Ink deep enough to stand in. It doesn't run. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<InkBlock> STILL_INK = AbyssBlocks.block("still_ink", InkBlock::new, p -> p.mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).strength(-1, 3600000).noLootTable().noCollision().sound(net.minecraft.world.level.block.SoundType.HONEY_BLOCK));
    /** The bridge in Gevurah, and whoever is met on it. */
    public static final DeferredHolder<EntityType<?>, EntityType<Separator>> SEPARATOR = boss("separator", Separator::new, 0.9f, 2.5f);
    public static final net.neoforged.neoforge.registries.DeferredBlock<EdgeBlock> BEAM_EDGE = AbyssBlocks.block("beam_edge", EdgeBlock::new, p -> p.mapColor(net.minecraft.world.level.material.MapColor.METAL).strength(-1, 3600000).noLootTable().noOcclusion().dynamicShape().sound(net.minecraft.world.level.block.SoundType.IRON));
    /** This is only its head; see {@link Procession}. It's seen from as far off as there's land. */
    public static final DeferredHolder<EntityType<?>, EntityType<Procession>> PROCESSION = boss("procession", Procession::new, 2.8f, 2.4f);
    /** Moonstone that's there whatever the Moon does, and what his horse leaves of it. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.Block> FIRM_MOONSTONE = AbyssBlocks.block("firm_moonstone", net.minecraft.world.level.block.Block::new, p -> p.mapColor(net.minecraft.world.level.material.MapColor.SNOW).strength(2, 6).requiresCorrectToolForDrops().sound(net.minecraft.world.level.block.SoundType.CALCITE)),
            CRACKED_MOONSTONE = AbyssBlocks.block("cracked_moonstone", net.minecraft.world.level.block.Block::new, p -> p.mapColor(net.minecraft.world.level.material.MapColor.SNOW).strength(1, 3).lightLevel(s -> 5).requiresCorrectToolForDrops().sound(net.minecraft.world.level.block.SoundType.CALCITE));
    /** In their right mind: a mill is a mill. What's left to whoever loses to him. */
    public static final DeferredHolder<net.minecraft.world.effect.MobEffect, net.minecraft.world.effect.MobEffect> SANE = EFFECTS.register("sane", () -> new net.minecraft.world.effect.MobEffect(net.minecraft.world.effect.MobEffectCategory.NEUTRAL, 0xE8ECF4) {});

    /** The ordinary one, of which the Great Boar is the greatest. */
    public static final DeferredHolder<EntityType<?>, EntityType<Boar>> BOAR = TYPES.register("boar", key -> EntityType.Builder.of(Boar::new, MobCategory.MONSTER).sized(1.3f, 1.5f).eyeHeight(1.1f).clientTrackingRange(8).notInPeaceful().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** A cow out of the plenty, which the lean ones come for. */
    public static final DeferredHolder<EntityType<?>, EntityType<net.minecraft.world.entity.animal.cow.Cow>> FAT_KINE = TYPES.register("fat_kine", key -> EntityType.Builder.of(net.minecraft.world.entity.animal.cow.Cow::new, MobCategory.CREATURE).sized(1.8f, 1.9f).eyeHeight(1.6f).clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    static {
        AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem("boar_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(BOAR.get())));
    }

    /** What stands in the field round Pharaoh's granary. It takes a moment to reap. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<darktorch.abyss.AbyssPlantBlock> STANDING_WHEAT = AbyssBlocks.block("standing_wheat", darktorch.abyss.AbyssPlantBlock::new, p -> p.mapColor(net.minecraft.world.level.material.MapColor.SNOW).strength(0.9f).noCollision().noOcclusion().noLootTable().sound(net.minecraft.world.level.block.SoundType.CROP).pushReaction(net.minecraft.world.level.material.PushReaction.POPPED));
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.Item> SHEAF = AbyssBlocks.ITEMS.registerItem("moon_sheaf", net.minecraft.world.item.Item::new);

    /** What the Frog King leaves for anything he takes. Away from him it's gone by itself. */
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.Item> POOL_FROG = AbyssBlocks.ITEMS.registerItem("pool_frog", net.minecraft.world.item.Item::new, p -> p.stacksTo(16));

    /** Ladon's, and what's left of one when he has seen who took it. */
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.Item> EVENING_APPLE = AbyssBlocks.ITEMS.registerItem("evening_apple", net.minecraft.world.item.Item::new, p -> p.stacksTo(8).rarity(net.minecraft.world.item.Rarity.RARE)),
            DULL_APPLE = AbyssBlocks.ITEMS.registerItem("dull_apple", net.minecraft.world.item.Item::new, p -> p.stacksTo(8));

    /** The youngest of the Weeping Mother's children, found a long way from her. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.Block> STONE_CHILD = AbyssBlocks.block("stone_child", p -> new net.minecraft.world.level.block.Block(p) {
        private static final net.minecraft.world.phys.shapes.VoxelShape SHAPE = net.minecraft.world.level.block.Block.box(4, 0, 4, 12, 16, 12);

        @Override
        protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
            return SHAPE;
        }
    }, p -> p.mapColor(net.minecraft.world.level.material.MapColor.QUARTZ).strength(0.6f, 1200).noOcclusion().sound(net.minecraft.world.level.block.SoundType.CALCITE));

    private static <T extends Fight<?>> DeferredHolder<EntityType<?>, EntityType<T>> boss(String id, EntityType.EntityFactory<T> make, float w, float h) {
        DeferredHolder<EntityType<?>, EntityType<T>> type = eggless(id, make, w, h);
        AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(id + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
        return type;
    }

    private static <T extends Fight<?>> DeferredHolder<EntityType<?>, EntityType<T>> eggless(String id, EntityType.EntityFactory<T> make, float w, float h) {
        DeferredHolder<EntityType<?>, EntityType<T>> type = TYPES.register(id, key -> EntityType.Builder.of(make, MobCategory.MONSTER).noLootTable().sized(w, h).eyeHeight(h * 0.8f)
                .clientTrackingRange(id.equals("procession") ? 16 : 10).updateInterval(1).fireImmune().notInPeaceful().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
        BOSSES.put(id, type);
        return type;
    }

    private static <T extends net.minecraft.world.entity.Entity> DeferredHolder<EntityType<?>, EntityType<T>> thing(String id, EntityType.EntityFactory<T> make, float w, float h) {
        return TYPES.register(id, key -> EntityType.Builder.of(make, MobCategory.MISC).noLootTable().sized(w, h).clientTrackingRange(8).updateInterval(2).fireImmune().noSave().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        EFFECTS.register(modBus);
        FrogDebts.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> BOSSES.values().forEach(t -> e.put(t.get(), Fight.attributes().build())));
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(BOAR.get(), net.minecraft.world.entity.monster.Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 44).add(Attributes.ARMOR, 4).add(Attributes.MOVEMENT_SPEED, 0.26).add(Attributes.FOLLOW_RANGE, 28).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.STEP_HEIGHT, 1).build()));
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(FAT_KINE.get(), net.minecraft.world.entity.animal.cow.Cow.createAttributes().build()));
        modBus.addListener(FightNet::payloads);
        modBus.addListener(Watch::payloads);
        Routines.register();
    }
}
