package darktorch.relic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.endgame.Worn;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** The relics, and the fourteen places a player wears them. With Curios installed its slots are used and these stay shut. */
public final class Relics {
    private Relics() {}

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, DarkTorchMod.MODID);
    private static final DeferredRegister<MapCodec<? extends LootItemFunction>> LOOT = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, DarkTorchMod.MODID);

    // ---- What a relic remembers ----

    /** Somewhere a relic points to, in one dimension, until a game time. */
    public record Aim(Identifier dimension, BlockPos pos, long until) {
        static final Codec<Aim> CODEC = RecordCodecBuilder.create(i -> i.group(Identifier.CODEC.fieldOf("dimension").forGetter(Aim::dimension),
                BlockPos.CODEC.fieldOf("pos").forGetter(Aim::pos), Codec.LONG.fieldOf("until").forGetter(Aim::until)).apply(i, Aim::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Aim> STREAM = StreamCodec.composite(Identifier.STREAM_CODEC, Aim::dimension, BlockPos.STREAM_CODEC, Aim::pos, ByteBufCodecs.VAR_LONG, Aim::until, Aim::new);
    }

    /** What the Astrolabe's needle or Ariadne's Thread leads to. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Aim>> AIM = COMPONENTS.registerComponentType("aim", b -> b.persistent(Aim.CODEC).networkSynchronized(Aim.STREAM));
    /** Until when a thread that was ridden back on is gone (game time). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> SPENT = COMPONENTS.registerComponentType("spent_until", b -> b.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PolycratesRing.Bond>> BOND = COMPONENTS.registerComponentType("polycrates_bond", b -> b.persistent(PolycratesRing.Bond.CODEC));
    /** The Whole Armour: a piece's own powers are cold until then; it can't be lit again until then; worn together long enough to light. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> COLD_UNTIL = COMPONENTS.registerComponentType("cold_until", b -> b.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> SET_COLD_UNTIL = COMPONENTS.registerComponentType("set_cold_until", b -> b.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> READY = COMPONENTS.registerComponentType("whole_armour_ready", b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SOOT = COMPONENTS.registerComponentType("soot", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** What a Reading-Glass has counted. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ReadingGlass.Count>> COUNTED = COMPONENTS.registerComponentType("counted", b -> b.persistent(ReadingGlass.Count.CODEC).networkSynchronized(ReadingGlass.Count.STREAM));
    /** The Breastplate of Judgment's stones are dark. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> DULL = COMPONENTS.registerComponentType("dull", b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    /** The colour of the Coat of Many Colours: the kind of harm it last met. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> COAT_COLOUR = COMPONENTS.registerComponentType("coat_colour", b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));
    /** The Soot Jar's shapes that are up, as bits: 1 Wings, 2 Shell, 4 Hand, 8 Cloud. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SOOT_SHAPES = COMPONENTS.registerComponentType("soot_shapes", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** Which copy of a one-of-a-kind relic this is, if it was ever recalled ({@link Recall}). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ISSUE = COMPONENTS.registerComponentType("issue", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** On the Lamp while anyone is inside its room. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> LIT = COMPONENTS.registerComponentType("lit", b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SOULS = COMPONENTS.registerComponentType("clarent_souls", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ClarentItem.Hold>> HOLD = COMPONENTS.registerComponentType("clarent_hold", b -> b.persistent(ClarentItem.Hold.CODEC));
    /** Flares left in the Caught Star. */
    /** What a Cupped Hand holds: a liquid's id. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.resources.Identifier>> HANDFUL = COMPONENTS.registerComponentType("handful", b -> b.persistent(net.minecraft.resources.Identifier.CODEC).networkSynchronized(net.minecraft.resources.Identifier.STREAM_CODEC));
    /** The Lot's cast as its wearer has it now, for its tooltip (-1 for none). */
    /** The Four Rivers: which river it's turned to (0 earth, 1 fire, 2 water, 3 air). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> RIVER = COMPONENTS.registerComponentType("river", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** The Beak's one kept breath. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.world.item.alchemy.PotionContents>> BREATH = COMPONENTS.registerComponentType("breath", b -> b.persistent(net.minecraft.world.item.alchemy.PotionContents.CODEC).networkSynchronized(net.minecraft.world.item.alchemy.PotionContents.STREAM_CODEC));
    /** The Clerk's Crown: which decree it will give (0 fly, 1 shoot, 2 run, 3 heal). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> DECREE = COMPONENTS.registerComponentType("decree", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** The Sidearm's rounds in the cylinder. */
    /** The Battery's drum. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Battery.Drum>> DRUM = COMPONENTS.registerComponentType("drum", b -> b.persistent(Battery.Drum.CODEC).networkSynchronized(Battery.Drum.STREAM));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ROUNDS = COMPONENTS.registerComponentType("rounds", b -> b.persistent(Codec.intRange(0, HodArms.ROUNDS)).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> LOT = COMPONENTS.registerComponentType("lot_cast", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** Flasks a Widow's Cruse holds, and the mark on the flasks it made (worth nothing to the Coffer). */
    /** The Divider: the game time its light comes back. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> RESTS_UNTIL = COMPONENTS.registerComponentType("divider_rests", b -> b.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));
    /** The Crown of Tithes: tributes taken toward the tenth. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> REIGN = COMPONENTS.registerComponentType("wood_reign", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> THIN = COMPONENTS.registerComponentType("belt_thin", b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STUDS = COMPONENTS.registerComponentType("tithe_studs", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** The Canary has stopped singing. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> HUSHED = COMPONENTS.registerComponentType("canary_hushed", b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> FLASKS = COMPONENTS.registerComponentType("cruse_flasks", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** Mended by Gold Lacquer: its gold seams stay for good. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> LACQUERED = COMPONENTS.registerComponentType("lacquered", b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> CRUSE_MADE = COMPONENTS.registerComponentType("cruse_made", b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    /** The camps a Pilgrim's Badge has seen. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CAMPS = COMPONENTS.registerComponentType("pilgrim_camps", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CHARGES = COMPONENTS.registerComponentType("charges", b -> b.persistent(Codec.intRange(0, CaughtStarItem.MOST)).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Who's in the Brazen Vessel. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BrazenVessel.Holds>> HOLDS = COMPONENTS.registerComponentType("vessel_holds", b -> b.persistent(BrazenVessel.Holds.CODEC).networkSynchronized(BrazenVessel.Holds.STREAM));
    /** Whose crown it is, and who made it. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CrownOfSacrifice.Offered>> OFFERED = COMPONENTS.registerComponentType("crown_offered", b -> b.persistent(CrownOfSacrifice.Offered.CODEC).networkSynchronized(CrownOfSacrifice.Offered.STREAM));

    static {
        LOOT.register("claim_relic", () -> ClaimRelic.CODEC);
        LOOT.register("relic_roll", () -> RelicLoot.Roll.CODEC);
    }

    // ---- The relics ----

    private static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DarkTorchMod.MODID);
    public static final DeferredItem<RelicItem> HOLLOW_CROWN = relic("hollow_crown", Grade.HUSK, false);
    public static final DeferredItem<RelicItem> EMPEDOCLES_SANDAL = relic("empedocles_sandal", Grade.ASSIAH, false);
    public static final DeferredItem<PageItem> PAGE_OF_RAZIEL = item("page_of_raziel", PageItem::new, p -> p.stacksTo(1).fireResistant());
    public static final DeferredItem<StarChartItem> STAR_CHART = item("star_chart", StarChartItem::new, p -> p.stacksTo(16));
    public static final DeferredItem<PinionItem> GREY_OWLS_PINION = item("grey_owls_pinion", PinionItem::new, p -> p.stacksTo(16));
    public static final DeferredItem<ThreadItem> ARIADNES_THREAD = item("ariadnes_thread", ThreadItem::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> GRAEAES_EYE = relic("graeaes_eye", Grade.YETZIRAH, true);
    public static final DeferredItem<CaughtStarItem> CAUGHT_STAR = item("caught_star", CaughtStarItem::new, p -> p.stacksTo(1).fireResistant().component(CHARGES, CaughtStarItem.MOST));
    public static final DeferredItem<AstrolabeItem> MAZZAROTH_ASTROLABE = item("mazzaroth_astrolabe", AstrolabeItem::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> MOURNERS_VEIL = relic("mourners_veil", Grade.ASSIAH, false);
    /** Two stones stacked, with somebody inside: from the stacked stones of Binah and below, while none is out ({@link HidingPlace#gift}). */
    public static final DeferredItem<RelicItem> HIDING_PLACE = relic("hiding_place", Grade.YETZIRAH, true);
    public static final DeferredItem<HourglassItem> SATURNS_HOURGLASS = item("saturns_hourglass", HourglassItem::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> MOTHERS_TEAR = relic("mothers_tear", Grade.YETZIRAH, true);
    public static final DeferredItem<RelicItem> HEART_SCARAB = relic("heart_scarab", Grade.ASSIAH, false);

    // The queue after AL's review of 24 December (relics-code-handoff-2026-12-24.md section 3).
    public static final DeferredItem<RelicItem> RING_OF_SATURN = relic("ring_of_saturn", Grade.ASSIAH, false), RING_OF_JUPITER = relic("ring_of_jupiter", Grade.ASSIAH, false),
            RING_OF_MARS = relic("ring_of_mars", Grade.ASSIAH, false), RING_OF_THE_SUN = relic("ring_of_the_sun", Grade.ASSIAH, false),
            RING_OF_VENUS = relic("ring_of_venus", Grade.ASSIAH, false), RING_OF_MERCURY = relic("ring_of_mercury", Grade.ASSIAH, false),
            RING_OF_THE_MOON = relic("ring_of_the_moon", Grade.ASSIAH, false), THE_WEEK = relic("the_week", Grade.YETZIRAH, false);
    public static final DeferredItem<BalmItem> BALM_OF_GILEAD = item("balm_of_gilead", BalmItem::new, p -> p.stacksTo(16));
    public static final DeferredItem<RelicItem> TALION = relic("talion", Grade.ASSIAH, false);
    public static final DeferredItem<RelicItem> QUALITY_OF_MERCY = relic("quality_of_mercy", Grade.BRIAH, true);
    public static final DeferredItem<RelicItem> OMER = relic("omer", Grade.ASSIAH, false);
    public static final DeferredItem<RelicItem> THUNDER_BAND = item("thunder_band", p -> new RelicItem(p, Grade.YETZIRAH, true), p -> p.stacksTo(1).component(CHARGES, CaughtStarItem.MOST));
    public static final DeferredItem<PolycratesRing> RING_OF_POLYCRATES = item("ring_of_polycrates", PolycratesRing::new, p -> p.stacksTo(1));
    public static final DeferredItem<KeraunosItem> KERAUNOS = item("keraunos", KeraunosItem::new, p -> p.stacksTo(1).fireResistant());
    public static final DeferredItem<SpearItem> SPEAR_THAT_STIRRED_THE_SEA = item("spear_that_stirred_the_sea", SpearItem::new, p -> p.stacksTo(1).durability(250));
    public static final net.neoforged.neoforge.registries.DeferredBlock<SaltStoneBlock> SALT_STONE = saltStone("salt_stone", false);
    public static final net.neoforged.neoforge.registries.DeferredBlock<SaltStoneBlock> BRIEF_SALT_STONE = saltStone("brief_salt_stone", true);
    /** The Hinderer's relic: won from it once for each player, found nowhere else, so not unique to the server. */
    public static final DeferredItem<RelicItem> HINDERING_STEP = relic("hindering_step", Grade.ASSIAH, false);
    /** The Moon, a fragment (relics/round-2026-12-28-b.md): everything near its wearer falls toward them. */
    public static final DeferredItem<RelicItem> MOON_FRAGMENT = relic("moon_fragment", Grade.BRIAH, true);
    /** The Concordancer's, one win in four (relics/round-2026-12-28-c.md section 4, form D). */
    public static final DeferredItem<ReadingGlass> READING_GLASS = item("reading_glass", ReadingGlass::new, p -> p.stacksTo(1));
    /** A wheel-mite's, one in fifty: a husk ring that helps a little with mining (round c section 8). */
    public static final DeferredItem<RelicItem> WHEEL_MITE = relic("wheel_mite", Grade.HUSK, false);
    /** The Hindering Step's wall: Chokmah's wheel stone, broken by hand in a second, gone in 8 seconds, dropping nothing. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<SaltStoneBlock> HINDERING_WALL = darktorch.ModBlocks.BLOCKS.register("hindering_wall", key -> new SaltStoneBlock(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key))
                    .mapColor(net.minecraft.world.level.material.MapColor.METAL).strength(0.66f, 3f).sound(net.minecraft.world.level.block.SoundType.NETHERITE_BLOCK).noLootTable()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.IMMOVEABLE), true));
    public static final DeferredItem<WholeArmour.Sword> MICHAELS_SWORD = item("michaels_sword", WholeArmour.Sword::new, p -> p.sword(WholeArmour.MATERIAL, WholeArmour.BASELINE, -2.4f).fireResistant());
    public static final DeferredItem<Wick> THE_WICK = item("the_wick", Wick::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> HIND_SIGHT = relic("hind_sight", Grade.YETZIRAH, false);
    public static final DeferredItem<RingingShard> RINGING_SHARD = item("the_ringing_shard", RingingShard::new, p -> p.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredBlock<QueequegsCoffin> QUEEQUEGS_COFFIN_BLOCK = darktorch.ModBlocks.BLOCKS.register("queequegs_coffin", key -> new QueequegsCoffin(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key))
                    .mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).strength(-1f, 3600000f).noLootTable().sound(net.minecraft.world.level.block.SoundType.WOOD).noOcclusion()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.IMMOVEABLE)));
    public static final DeferredItem<QueequegsCoffin.CoffinItem> QUEEQUEGS_COFFIN = item("queequegs_coffin", p -> new QueequegsCoffin.CoffinItem(QUEEQUEGS_COFFIN_BLOCK.get(), p), p -> p.stacksTo(1).useBlockDescriptionPrefix());
    public static final DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<QueequegsCoffin.Lid>> COFFIN_LID =
            BLOCK_ENTITIES.register("queequegs_coffin", () -> new net.minecraft.world.level.block.entity.BlockEntityType<>(QueequegsCoffin.Lid::new, QUEEQUEGS_COFFIN_BLOCK.get()));
    public static final DeferredItem<RelicItem> PICKPOCKETS_GLOVES = relic("pickpockets_gloves", Grade.YETZIRAH, false);
    public static final DeferredItem<ChildsFavor> CHILDS_FAVOR = item("childs_favor", ChildsFavor::new, p -> p.stacksTo(1));
    public static final DeferredItem<ClarentItem> CLARENT = item("clarent", ClarentItem::new, p -> p.sword(net.minecraft.world.item.ToolMaterial.NETHERITE, 4.0f, -2.4f).fireResistant());
    public static final DeferredItem<SootJarItem> SOOT_JAR = item("soot_jar", SootJarItem::new, p -> p.stacksTo(1).component(SOOT, SootJarItem.MOST));
    public static final DeferredItem<PareidoliaItem> PAREIDOLIA = item("pareidolia", PareidoliaItem::new, p -> p.stacksTo(1).fireResistant());
    public static final DeferredItem<RelicItem> RED_DEATH = relic("red_death", Grade.BRIAH, true);
    public static final DeferredItem<BreastplateItem> BREASTPLATE_OF_JUDGMENT = item("breastplate_of_judgment", BreastplateItem::new,
            p -> p.humanoidArmor(BreastplateItem.JUDGMENT, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE).fireResistant());
    public static final DeferredItem<RelicItem> RAVENS_TOKEN = relic("ravens_token", Grade.HUSK, false);
    public static final DeferredItem<GauntletItem> GAUNTLET_THROWN = item("gauntlet_thrown", GauntletItem::new, p -> p.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredBlock<KeptHeartBlock> KEPT_HEART_BLOCK = darktorch.ModBlocks.BLOCKS.register("kept_heart", key -> new KeptHeartBlock(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key))
                    .mapColor(net.minecraft.world.level.material.MapColor.COLOR_RED).strength(5f, 1200f).requiresCorrectToolForDrops().sound(net.minecraft.world.level.block.SoundType.ANVIL).noOcclusion()));
    public static final DeferredItem<PlacedRelicItem> KEPT_HEART = item("kept_heart", p -> new PlacedRelicItem(KEPT_HEART_BLOCK.get(), p, Grade.BRIAH), p -> p.stacksTo(1).useBlockDescriptionPrefix());
    public static final DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<KeptHeartBlock.Cage>> KEPT_HEART_CAGE =
            BLOCK_ENTITIES.register("kept_heart", () -> new net.minecraft.world.level.block.entity.BlockEntityType<>(KeptHeartBlock.Cage::new, KEPT_HEART_BLOCK.get()));
    public static final DeferredItem<AlicornItem> ALICORN = item("alicorn", AlicornItem::new, p -> p.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredBlock<NehushtanBlock> NEHUSHTAN_BLOCK = darktorch.ModBlocks.BLOCKS.register("nehushtan", key -> new NehushtanBlock(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key))
                    .mapColor(net.minecraft.world.level.material.MapColor.COLOR_ORANGE).strength(-1f, 3600000f).sound(net.minecraft.world.level.block.SoundType.COPPER).noOcclusion()));
    public static final DeferredItem<NehushtanItem> NEHUSHTAN = item("nehushtan", p -> new NehushtanItem(NEHUSHTAN_BLOCK.get(), p), p -> p.stacksTo(1).useBlockDescriptionPrefix());
    public static final DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<NehushtanBlock.Pole>> NEHUSHTAN_POLE =
            BLOCK_ENTITIES.register("nehushtan", () -> new net.minecraft.world.level.block.entity.BlockEntityType<>(NehushtanBlock.Pole::new, NEHUSHTAN_BLOCK.get()));

    public static final net.neoforged.neoforge.registries.DeferredBlock<LampBlock> LAMP_BLOCK = darktorch.ModBlocks.BLOCKS.register("lamp", key -> new LampBlock(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key))
                    .mapColor(net.minecraft.world.level.material.MapColor.GOLD).strength(-1f, 3600000f).sound(net.minecraft.world.level.block.SoundType.LANTERN).noOcclusion().noLootTable()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.IMMOVEABLE).lightLevel(s -> s.getValue(LampBlock.LIT) ? 7 : 0)));
    public static final net.neoforged.neoforge.registries.DeferredBlock<LampTwinBlock> LAMP_TWIN = darktorch.ModBlocks.BLOCKS.register("lamp_twin", key -> new LampTwinBlock(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key))
                    .mapColor(net.minecraft.world.level.material.MapColor.GOLD).strength(-1f, 3600000f).sound(net.minecraft.world.level.block.SoundType.LANTERN).noOcclusion().noLootTable()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.IMMOVEABLE).lightLevel(s -> 12)));
    /** The room's walls, floor and ceiling: they cannot be broken, and they give the room its light. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.Block> LAMP_WALL = darktorch.ModBlocks.BLOCKS.register("lamp_wall", key -> new net.minecraft.world.level.block.Block(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key))
                    .mapColor(net.minecraft.world.level.material.MapColor.SAND).strength(-1f, 3600000f).sound(net.minecraft.world.level.block.SoundType.STONE).noLootTable()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.IMMOVEABLE).isValidSpawn((st, l, pos, type) -> false).lightLevel(s -> 12)));
    public static final DeferredItem<PilgrimsBadge> PILGRIMS_BADGE = item("pilgrims_badge", PilgrimsBadge::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> CESTUS_OF_ERYX = relic("cestus_of_eryx", Grade.ASSIAH, false);
    public static final DeferredItem<RelicItem> OWLS_EYE = relic("owls_eye", Grade.YETZIRAH, false);
    public static final DeferredItem<CuppedHand> CUPPED_HAND = item("cupped_hand", CuppedHand::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> OUROBOROS = relic("ouroboros", Grade.BRIAH, true);
    public static final DeferredItem<TheLot> THE_LOT = item("the_lot", TheLot::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> SHOES_OF_PEACE = relic("shoes_of_peace", Grade.YETZIRAH, true);
    public static final DeferredItem<WidowsCruse> WIDOWS_CRUSE = item("widows_cruse", WidowsCruse::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> SHIELD_OF_FAITH = relic("shield_of_faith", Grade.YETZIRAH, true);
    public static final DeferredItem<Burner> BURNER = item("burner", Burner::new, p -> p.stacksTo(1).fireResistant());
    public static final DeferredItem<RelicItem> PEACOCK_FEATHER = relic("peacock_feather", Grade.ASSIAH, false);
    public static final DeferredItem<RelicItem> PHOENIX_FEATHER = relic("phoenix_feather", Grade.YETZIRAH, false);
    public static final DeferredItem<RelicItem> FULL_QUIVER = relic("full_quiver", Grade.YETZIRAH, true);
    public static final DeferredItem<RelicItem> WEDJAT = relic("wedjat", Grade.YETZIRAH, true);
    public static final DeferredItem<DropOfGall> DROP_OF_GALL = item("drop_of_gall", DropOfGall::new, p -> p.sword(net.minecraft.world.item.ToolMaterial.NETHERITE, 3.0f, -2.4f).fireResistant());
    public static final DeferredItem<OffendingEye> OFFENDING_EYE = item("offending_eye", OffendingEye::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> MOON_BOOTS = relic("moon_boots", Grade.YETZIRAH, true);
    public static final DeferredItem<RelicItem> COAT_OF_MANY_COLOURS = item("coat_of_many_colours", p -> new RelicItem(p, Grade.BRIAH, true),
            p -> p.humanoidArmor(YesodRelics.COAT_CLOTH, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE).fireResistant());
    public static final DeferredItem<RelicItem> SILVER_SWARM = relic("silver_swarm", Grade.BRIAH, true);
    public static final DeferredItem<RelicItem> PECTORAL_OF_RIGHTEOUSNESS = relic("pectoral_of_righteousness", Grade.BRIAH, true);
    public static final DeferredItem<GoldenChain> GOLDEN_CHAIN = item("golden_chain", GoldenChain::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> GOLDEN_LINK_CHESED = relic("golden_link_chesed", Grade.HUSK, true);
    public static final DeferredItem<RelicItem> GOLDEN_LINK_GEVURAH = relic("golden_link_gevurah", Grade.HUSK, true);
    public static final DeferredItem<RelicItem> GOLDEN_LINK_TIFERET = relic("golden_link_tiferet", Grade.HUSK, true);
    public static final DeferredItem<RelicItem> GOLDEN_LINK_YESOD = relic("golden_link_yesod", Grade.HUSK, true);
    public static final DeferredItem<RelicItem> WEATHER_EYE = relic("weather_eye", Grade.YETZIRAH, true);
    public static final DeferredItem<Devourer> DEVOURER = item("devourer", Devourer::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> BELT_OF_TRUTH = relic("belt_of_truth", Grade.YETZIRAH, true);
    public static final DeferredItem<MileAMinute> MILE_A_MINUTE_SEED = item("mile_a_minute_seed", MileAMinute::new, p -> p.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredBlock<MileAMinute.Kudzu> KUDZU = darktorch.ModBlocks.BLOCKS.register("kudzu", key -> new MileAMinute.Kudzu(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key))
                    .mapColor(net.minecraft.world.level.material.MapColor.PLANT).strength(0.4f).sound(net.minecraft.world.level.block.SoundType.CAVE_VINES).noLootTable().noOcclusion().ignitedByLava()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.POPPED)));
    public static final DeferredItem<FletchersPattern> FLETCHERS_PATTERN = item("fletchers_pattern", FletchersPattern::new, p -> p.stacksTo(1));
    public static final DeferredItem<FletchersPattern.Arrows> PINNING_ARROW = item("pinning_arrow", p -> new FletchersPattern.Arrows(p, FletchersPattern.Kind.PINNING), p -> p);
    public static final DeferredItem<FletchersPattern.Arrows> SPLITTING_ARROW = item("splitting_arrow", p -> new FletchersPattern.Arrows(p, FletchersPattern.Kind.SPLITTING), p -> p);
    public static final DeferredItem<FletchersPattern.Arrows> LAMP_ARROW = item("lamp_arrow", p -> new FletchersPattern.Arrows(p, FletchersPattern.Kind.LAMP), p -> p);
    public static final net.neoforged.neoforge.registries.DeferredBlock<FletchersPattern.Light> LAMP_LIGHT = darktorch.ModBlocks.BLOCKS.register("lamp_light", key -> new FletchersPattern.Light(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key))
                    .mapColor(net.minecraft.world.level.material.MapColor.NONE).strength(-1f, 0f).noLootTable().noCollision().noOcclusion().replaceable().air()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.POPPED).lightLevel(st -> 8)));
    public static final DeferredItem<CrownOfTheWood> CROWN_OF_THE_WOOD = item("crown_of_the_wood", CrownOfTheWood::new, p -> p.stacksTo(1));
    public static final DeferredItem<UnicornsBridle> UNICORNS_BRIDLE = item("unicorns_bridle", UnicornsBridle::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> CARPS_TAIL = item("carps_tail", p -> new RelicItem(p, Grade.YETZIRAH, true),
            p -> p.humanoidArmor(YesodRelics.KOI_SCALES, net.minecraft.world.item.equipment.ArmorType.LEGGINGS));
    public static final DeferredItem<RelicItem> HALF_A_CROWN = relic("half_a_crown", Grade.HUSK, false);
    public static final DeferredItem<TiferetRelics.BlackSun> BLACK_SUN = item("black_sun", TiferetRelics.BlackSun::new, p -> p.stacksTo(1));
    public static final DeferredItem<BrassChoir> BRASS_CHOIR = item("brass_choir", BrassChoir::new, p -> p.stacksTo(1));
    public static final DeferredItem<Battery> BATTERY = item("battery", Battery::new, p -> p.stacksTo(1));
    // First builds from AL's ideas of 26 December (relics/build-entries/16-first-builds-2026-12-27.md), for his review.
    public static final DeferredItem<RelicItem> MUSTARD_SEED = item("mustard_seed", p -> new RelicItem(p, Grade.YETZIRAH, false), p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> OGS_MEASURE = item("ogs_measure", p -> new RelicItem(p, Grade.YETZIRAH, false), p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> SCRIP = item("scrip", p -> new RelicItem(p, Grade.YETZIRAH, false), p -> p.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredBlock<UnspentCharge> UNSPENT_CHARGE_BLOCK = darktorch.ModBlocks.BLOCKS.register("unspent_charge", key -> new UnspentCharge(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key))
                    .mapColor(net.minecraft.world.level.material.MapColor.COLOR_GRAY).instabreak().explosionResistance(1200f).sound(net.minecraft.world.level.block.SoundType.METAL)));
    public static final DeferredItem<PlacedRelicItem> UNSPENT_CHARGE = item("unspent_charge", p -> new PlacedRelicItem(UNSPENT_CHARGE_BLOCK.get(), p, Grade.YETZIRAH), p -> p.stacksTo(1).useBlockDescriptionPrefix());
    public static final DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<UnspentCharge.Owned>> UNSPENT_CHARGE_OWNED =
            BLOCK_ENTITIES.register("unspent_charge", () -> new net.minecraft.world.level.block.entity.BlockEntityType<>(UnspentCharge.Owned::new, UNSPENT_CHARGE_BLOCK.get()));
    public static final DeferredItem<LittleArk.Folded> LITTLE_ARK = item("little_ark", LittleArk.Folded::new, p -> p.stacksTo(1));
    /** The Coverer's burial cloth, thrown over things and people. */
    public static final DeferredItem<Pall.Folded> PALL = item("pall", Pall.Folded::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> DIVIDER = relic("divider", Grade.YETZIRAH, true);
    public static final DeferredItem<CrownOfTithes> CROWN_OF_TITHES = item("crown_of_tithes", CrownOfTithes::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> CANARY = relic("canary", Grade.ASSIAH, false);
    public static final DeferredItem<RelicItem> ALUKAH = relic("alukah", Grade.YETZIRAH, true);
    public static final DeferredItem<HermitCrab.Curled> HERMIT = item("hermit", HermitCrab.Curled::new, p -> p.stacksTo(1));
    public static final DeferredItem<FoldingBoat.Folded> FOLDING_BOAT = item("folding_boat", FoldingBoat.Folded::new, p -> p.stacksTo(1).fireResistant());
    public static final DeferredItem<Sleepwalker.Cord> SLEEPWALKER = item("sleepwalker", Sleepwalker.Cord::new, p -> p.stacksTo(1));
    public static final DeferredItem<WaterOfLethe> WATER_OF_LETHE = item("water_of_lethe", WaterOfLethe::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> SECOND_HAND = relic("second_hand", Grade.BRIAH, true);
    public static final DeferredItem<Beak> BEAK = item("beak", Beak::new, p -> p.stacksTo(1));
    /** Where the Brazen Vessel is found. Breaking the lead takes five seconds with anything. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<SealedJar> SEALED_JAR = darktorch.abyss.AbyssBlocks.block("sealed_jar", SealedJar::new,
            p -> p.mapColor(net.minecraft.world.level.material.MapColor.GOLD).strength(3.33f, 1200).noOcclusion().noLootTable().lightLevel(s -> s.getValue(SealedJar.OPEN) ? 0 : 5).sound(net.minecraft.world.level.block.SoundType.COPPER));
    public static final DeferredItem<BrazenVessel> BRAZEN_VESSEL = item("brazen_vessel", BrazenVessel::new, p -> p.stacksTo(1).fireResistant());
    public static final DeferredItem<CrownOfSacrifice> CROWN_OF_SACRIFICE = item("crown_of_sacrifice", CrownOfSacrifice::new, p -> p.stacksTo(1).fireResistant());
    public static final DeferredItem<RelicItem> RAMS_CROWN = relic("rams_crown", Grade.BRIAH, false);
    public static final DeferredItem<ClerksCrown> CLERKS_CROWN = item("clerks_crown", ClerksCrown::new, p -> p.stacksTo(1));
    public static final DeferredItem<HodArms.Sidearm> SIDEARM = item("sidearm", HodArms.Sidearm::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> WINGED_SANDALS = relic("winged_sandals", Grade.BRIAH, true);
    public static final DeferredItem<HodArms.Poisoner> POISONER = item("poisoner", HodArms.Poisoner::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> BARE_FEET = relic("bare_feet", Grade.BRIAH, true);
    public static final DeferredItem<RelicItem> FIG_LEAF = item("fig_leaf", p -> new RelicItem(p, Grade.YETZIRAH, true),
            p -> p.stacksTo(1).component(net.minecraft.core.component.DataComponents.EQUIPPABLE, net.minecraft.world.item.equipment.Equippable.builder(net.minecraft.world.entity.EquipmentSlot.LEGS).build()));
    public static final DeferredItem<MalkuthRelics.Backblast> BACKBLAST = item("backblast", MalkuthRelics.Backblast::new, p -> p.stacksTo(1));
    public static final DeferredItem<MalkuthRelics.FourRivers> FOUR_RIVERS = item("four_rivers", MalkuthRelics.FourRivers::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> MOON_MASK = relic("moon_mask", Grade.BRIAH, true);
    public static final DeferredItem<RelicItem> ARAPHEL = relic("araphel", Grade.ATZILUTH, true);
    public static final DeferredItem<RelicItem> BAD_DREAM = relic("bad_dream", Grade.BRIAH, true);
    public static final DeferredItem<YesodRelics.Silver> TWENTY_PIECES_OF_SILVER = item("twenty_pieces_of_silver", YesodRelics.Silver::new, p -> p.durability(20));
    public static final DeferredItem<RelicItem> HELMET_OF_SALVATION = relic("helmet_of_salvation", Grade.YETZIRAH, true);
    public static final DeferredItem<HodRelics.VoidSling> VOID_SLING = item("void_sling", HodRelics.VoidSling::new, p -> p.stacksTo(1));
    public static final DeferredItem<RelicItem> IRON_ROAD = relic("iron_road", Grade.YETZIRAH, true);
    public static final net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.RailBlock> IRON_ROAD_RAIL = darktorch.ModBlocks.BLOCKS.register("iron_road_rail", key -> new net.minecraft.world.level.block.RailBlock(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key))
                    .noCollision().strength(0.7f).sound(net.minecraft.world.level.block.SoundType.METAL).noLootTable()));
    public static final DeferredItem<HodRelics.PoisonCylinder> POISON_CYLINDER = item("poison_cylinder", HodRelics.PoisonCylinder::new, p -> p.stacksTo(1));
    public static final DeferredItem<HodRelics.HandOfGlory> HAND_OF_GLORY = item("hand_of_glory", HodRelics.HandOfGlory::new, p -> p.durability(5));
    public static final DeferredItem<HodRelics.RedTape> RED_TAPE = item("red_tape", HodRelics.RedTape::new, p -> p.durability(8));
    public static final DeferredItem<HodRelics.PassingBell> PASSING_BELL = item("passing_bell", HodRelics.PassingBell::new, p -> p.stacksTo(1));
    public static final DeferredItem<GoldLacquer> GOLD_LACQUER = item("gold_lacquer", GoldLacquer::new, p -> p.stacksTo(16));
    public static final DeferredItem<JacobsLadder> JACOBS_LADDER = item("jacobs_ladder", JacobsLadder::new, p -> p.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredBlock<JacobsLadder.Rung> LIGHT_LADDER = darktorch.ModBlocks.BLOCKS.register("light_ladder", key -> new JacobsLadder.Rung(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key))
                    .mapColor(net.minecraft.world.level.material.MapColor.GOLD).strength(-1f, 3600000f).noCollision().noOcclusion().noLootTable().replaceable()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.POPPED).sound(net.minecraft.world.level.block.SoundType.AMETHYST)));
    public static final net.neoforged.neoforge.registries.DeferredBlock<VotiveCandle> VOTIVE_CANDLE_BLOCK = darktorch.ModBlocks.BLOCKS.register("votive_candle", key -> new VotiveCandle(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key))
                    .mapColor(net.minecraft.world.level.material.MapColor.COLOR_RED).instabreak().noOcclusion().noLootTable().sound(net.minecraft.world.level.block.SoundType.CANDLE)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.POPPED).lightLevel(st -> 12)));
    public static final DeferredItem<VotiveCandle.Candle> VOTIVE_CANDLE = item("votive_candle", p -> new VotiveCandle.Candle(VOTIVE_CANDLE_BLOCK.get(), p), p -> p.stacksTo(16).useBlockDescriptionPrefix());
    public static final DeferredItem<RelicItem> ALBATROSS = relic("albatross", Grade.ASSIAH, false);
    /** Netherite's leggings in all but look and weight (relics/build-entries/03-binah.md). Worn as armour, not in a relic place. */
    public static final DeferredItem<RelicItem> GOLIATHS_GREAVES = item("goliaths_greaves", p -> new RelicItem(p, Grade.YETZIRAH, false),
            p -> p.humanoidArmor(net.minecraft.world.item.equipment.ArmorMaterials.NETHERITE, net.minecraft.world.item.equipment.ArmorType.LEGGINGS).fireResistant());
    public static final DeferredItem<LampItem> LAMP = item("lamp", LampItem::new, p -> p.stacksTo(1).fireResistant());

    /** A planet's ring. */
    public static Item ring(Rings.Planet planet) {
        return switch (planet) {
            case SATURN -> RING_OF_SATURN.get();
            case JUPITER -> RING_OF_JUPITER.get();
            case MARS -> RING_OF_MARS.get();
            case SUN -> RING_OF_THE_SUN.get();
            case VENUS -> RING_OF_VENUS.get();
            case MERCURY -> RING_OF_MERCURY.get();
            case MOON -> RING_OF_THE_MOON.get();
        };
    }

    /** Changes a worn relic (the first of its kind), so that everyone hears of it. */
    public static void change(Player player, Item item, java.util.function.Consumer<ItemStack> how) {
        if (!ours()) {
            for (ItemStack s : worn(player))
                if (s.is(item)) {
                    how.accept(s);
                    return;
                }
            return;
        }
        List<ItemStack> places = places(player);
        for (int i = 0; i < places.size(); i++)
            if (places.get(i).is(item)) {
                ItemStack now = places.get(i).copy();
                how.accept(now);
                put(player, i, now);
                return;
            }
    }

    /** Whether someone has one of these anywhere in their inventory (a carried relic). */
    public static boolean carries(Player player, Item item) {
        for (ItemStack s : player.getInventory()) if (s.is(item)) return true;
        return false;
    }

    private static net.neoforged.neoforge.registries.DeferredBlock<SaltStoneBlock> saltStone(String id, boolean brief) {
        return darktorch.ModBlocks.BLOCKS.register(id, key -> new SaltStoneBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                .setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, key)).mapColor(net.minecraft.world.level.material.MapColor.QUARTZ)
                .strength(1.2f, 4f).sound(net.minecraft.world.level.block.SoundType.CALCITE).noLootTable(), brief));
    }

    private static DeferredItem<RelicItem> relic(String id, Grade grade, boolean unique) {
        return item(id, p -> new RelicItem(p, grade, unique), p -> p.stacksTo(1));
    }

    private static <I extends Item> DeferredItem<I> item(String id, Function<Item.Properties, I> make, UnaryOperator<Item.Properties> with) {
        DeferredItem<I> item = ITEMS.registerItem(id, make, () -> with.apply(new Item.Properties()));
        AbyssBlocks.addToTab(item);
        return item;
    }

    // ---- The places ----

    private static final int SIZE = RelicSlot.PLACES.size();

    private static List<ItemStack> bare() {
        return Collections.nCopies(SIZE, ItemStack.EMPTY);
    }

    /** A saved list from another version may be shorter or longer. */
    private static List<ItemStack> sized(List<ItemStack> in) {
        List<ItemStack> out = new ArrayList<>(bare());
        for (int i = 0; i < Math.min(SIZE, in.size()); i++) out.set(i, in.get(i));
        return List.copyOf(out);
    }

    private static final Supplier<AttachmentType<List<ItemStack>>> WORN = ATTACHMENTS.register("relics", () -> AttachmentType.builder(() -> bare())
            .serialize(ItemStack.OPTIONAL_CODEC.listOf().xmap(Relics::sized, l -> l).fieldOf("worn"), l -> l.stream().anyMatch(s -> !s.isEmpty()))
            .copyOnDeath().sync(ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()).map(Relics::sized, l -> l)).build());
    /** Whether someone is stone, under the Hiding Place: everybody near is told, so that they see two stones there. Not kept: logging out opens it. */
    public static final Supplier<AttachmentType<HidingPlace.Stone>> STONE = ATTACHMENTS.register("hiding_place", () -> AttachmentType.builder(() -> HidingPlace.Stone.OPEN)
            .sync(HidingPlace.Stone.STREAM).build());
    /** Who is under a Pall, for everyone who can see them. */
    public static final Supplier<AttachmentType<Pall.Over>> PALLED = ATTACHMENTS.register("palled", () -> AttachmentType.builder(() -> Pall.Over.NOTHING)
            .serialize(Pall.Over.CODEC, o -> o.since() >= 0).sync(Pall.Over.STREAM).build());

    /** What a Battery's guns are laid on, for everyone who sees its wearer. */
    public static final Supplier<AttachmentType<Battery.Laid>> LAID = ATTACHMENTS.register("battery_laid", () -> AttachmentType.builder(() -> Battery.Laid.NONE)
            .sync(Battery.Laid.STREAM).build());
    private static final DeferredRegister<net.minecraft.world.entity.EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    public static final DeferredHolder<net.minecraft.world.entity.EntityType<?>, net.minecraft.world.entity.EntityType<Battery.Round>> ROUND = TYPES.register("battery_round",
            key -> net.minecraft.world.entity.EntityType.Builder.<Battery.Round>of(Battery.Round::new, net.minecraft.world.entity.MobCategory.MISC).sized(0.25f, 0.25f)
                    .clientTrackingRange(6).updateInterval(1).build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public static final DeferredHolder<net.minecraft.world.entity.EntityType<?>, net.minecraft.world.entity.EntityType<Pall.Thrown>> THROWN_PALL = TYPES.register("thrown_pall",
            key -> net.minecraft.world.entity.EntityType.Builder.<Pall.Thrown>of(Pall.Thrown::new, net.minecraft.world.entity.MobCategory.MISC).noLootTable().sized(0.5f, 0.3f)
                    .clientTrackingRange(6).updateInterval(3).build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public static void register(IEventBus modBus, IEventBus gameBus) {
        ITEMS.register(modBus);
        TYPES.register(modBus);
        ATTACHMENTS.register(modBus);
        COMPONENTS.register(modBus);
        LOOT.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        modBus.addListener(RelicNet::payloads);
        modBus.addListener(LampRoom::tickets);
        RelicEvents.register(gameBus);
        if (!ours()) darktorch.compat.CuriosCompat.register(gameBus);
        Hoard.register(modBus, gameBus);
    }

    /** Whether the mod's own places are in use. */
    public static boolean ours() {
        return !Worn.curiosLoaded();
    }

    /** What a player wears in all fourteen places, in the order of RelicSlot.PLACES. Not to be changed: use put. */
    /** Whether someone has put out their eye for the Offending Eye: for good, through death, even if the relic is lost. */
    private static final Supplier<AttachmentType<Boolean>> EYE_OUT = ATTACHMENTS.register("eye_out", () -> AttachmentType.builder(() -> false)
            .serialize(Codec.BOOL.fieldOf("out"), b -> b).copyOnDeath().sync(ByteBufCodecs.BOOL.cast()).build());

    public static boolean eyeOut(Player player) {
        return player.getExistingData(EYE_OUT).orElse(false);
    }

    static void putEyeOut(Player player) {
        player.setData(EYE_OUT, true);
    }

    public static List<ItemStack> places(Player player) {
        return player.getExistingData(WORN).orElseGet(Relics::bare);
    }

    static void put(Player player, int place, ItemStack stack) {
        List<ItemStack> now = new ArrayList<>(places(player));
        now.set(place, stack);
        player.setData(WORN, List.copyOf(now));
    }

    /** Takes the first of a relic off, and returns it (or empty if it wasn't worn). */
    public static ItemStack takeOff(Player player, Item item) {
        List<ItemStack> now = places(player);
        for (int i = 0; i < now.size(); i++) {
            if (!now.get(i).is(item)) continue;
            ItemStack off = now.get(i);
            put(player, i, ItemStack.EMPTY);
            return off;
        }
        return ItemStack.EMPTY;
    }

    static void clear(Player player) {
        player.setData(WORN, bare());
    }

    // ---- Asking ----

    public static boolean isWorn(LivingEntity entity, Item item) {
        return count(entity, item) > 0;
    }

    /** How many of a relic someone wears. */
    public static int count(LivingEntity entity, Item item) {
        if (!(entity instanceof Player player)) return 0;
        int n = 0;
        long now = player.level().getGameTime();
        // A piece of the Whole Armour gone cold has no powers of its own for a while.
        for (ItemStack s : worn(player)) if (s.is(item) && !WholeArmour.cold(s, now)) n++;
        return n;
    }

    /** Everything worn, wherever it's worn. */
    public static List<ItemStack> worn(Player player) {
        return ours() ? places(player) : darktorch.compat.CuriosCompat.worn(player);
    }

    public static List<ItemStack> worn(Player player, RelicSlot slot) {
        return worn(player).stream().filter(s -> !s.isEmpty() && slot.takes(s)).toList();
    }

    public static boolean wearable(ItemStack stack) {
        for (RelicSlot s : RelicSlot.values()) if (s.takes(stack)) return true;
        return false;
    }

    /** Puts one relic on in the first empty place it fits, or in the first that fits if all are full. Returns what came off, or null if it fits nowhere. */
    public static ItemStack putOn(ServerPlayer player, ItemStack stack) {
        if (!ours()) return darktorch.compat.CuriosCompat.putOn(player, stack);
        List<ItemStack> now = places(player);
        int full = -1;
        for (int i = 0; i < SIZE; i++) {
            if (!RelicSlot.PLACES.get(i).takes(stack)) continue;
            if (now.get(i).isEmpty()) {
                put(player, i, stack);
                return ItemStack.EMPTY;
            }
            if (full < 0) full = i;
        }
        if (full < 0) return null;
        put(player, full, stack);
        return now.get(full);
    }
}
