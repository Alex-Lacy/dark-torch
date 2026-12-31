package darktorch.companion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.ModEntities;
import darktorch.ModSounds;
import io.netty.buffer.ByteBuf;
import darktorch.relic.RelicSlot;
import darktorch.relic.Relics;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Eleventh: a relic holding something small that thinks it is a sefirah. It learns by watching its owner, hears
 * the names of things in chat, and answers in chirps and pictures. Everything it needs is registered here.
 */
public final class Companion {
    private Companion() {}

    /** Which Eleventh this relic holds, and how it looks from outside. Only a hatched one has this. */
    public record Vessel(UUID id, int nature) {
        public static final Codec<Vessel> CODEC = RecordCodecBuilder.create(i -> i.group(
                UUIDUtil.CODEC.fieldOf("id").forGetter(Vessel::id),
                Codec.intRange(0, Nature.values().length - 1).fieldOf("nature").forGetter(Vessel::nature)).apply(i, Vessel::new));
        public static final StreamCodec<ByteBuf, Vessel> STREAM = StreamCodec.composite(UUIDUtil.STREAM_CODEC, Vessel::id,
                ByteBufCodecs.VAR_INT, Vessel::nature, Vessel::new);
    }

    /** A sealed relic: how far it is cracked, when it will knock again, and what the one before it cared for. */
    public record Sealed(long silentUntil, String before) {
        static final Sealed NEW = new Sealed(0, "");
        public static final Codec<Sealed> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.LONG.optionalFieldOf("silent_until", 0L).forGetter(Sealed::silentUntil),
                Codec.STRING.optionalFieldOf("before", "").forGetter(Sealed::before)).apply(i, Sealed::new));
        public static final StreamCodec<ByteBuf, Sealed> STREAM = StreamCodec.composite(ByteBufCodecs.VAR_LONG, Sealed::silentUntil, ByteBufCodecs.STRING_UTF8, Sealed::before, Sealed::new);
    }

    private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, DarkTorchMod.MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Vessel>> VESSEL = COMPONENTS.register("eleventh",
            () -> new DataComponentType.Builder<Vessel>().persistent(Vessel.CODEC).networkSynchronized(Vessel.STREAM).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Sealed>> SEALED = COMPONENTS.register("eleventh_sealed",
            () -> new DataComponentType.Builder<Sealed>().persistent(Sealed.CODEC).networkSynchronized(Sealed.STREAM).build());

    public static final DeferredHolder<EntityType<?>, EntityType<Eleventh>> ELEVENTH = ModEntities.TYPES.register("eleventh",
            key -> EntityType.Builder.<Eleventh>of(Eleventh::new, MobCategory.MISC).sized(0.6f, 0.6f).eyeHeight(0.32f).fireImmune().noSave().noSummon()
                    .clientTrackingRange(8).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public static final DeferredItem<EleventhItem> ITEM = ModBlocks.ITEMS.registerItem("the_eleventh", EleventhItem::new,
            p -> p.stacksTo(1).fireResistant());
    static { ModBlocks.addToTab(ITEM); }

    /** The sealed relic as it's found, sitting in the open. */
    public static final DeferredBlock<VesselBlock> BLOCK = ModBlocks.BLOCKS.registerBlock("the_eleventh_vessel", VesselBlock::new,
            p -> p.mapColor(MapColor.TERRACOTTA_WHITE).strength(0.4f, 1200).sound(SoundType.DECORATED_POT).lightLevel(s -> 5).noOcclusion().pushReaction(PushReaction.IMMOVEABLE));

    /** Its voice, and the noises the relic makes. */
    public enum Voice {
        HELLO, CURIOUS, YES, NO, HAPPY, GIGGLE, SCARED, ALARM, SAD, CROSS, EFFORT, AHA, SLEEPY, HURT, HUM, KNOCK, CRACK, HATCH, BURST, WHOOSH;

        String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** Its sounds and words live in a folder of their own. */
    public static final String ASSETS = "darktorch_companion";

    private static final Map<Voice, DeferredHolder<SoundEvent, SoundEvent>> VOICES = new EnumMap<>(Voice.class);

    static {
        for (Voice v : Voice.values()) {
            String id = "entity.eleventh." + v.id();
            VOICES.put(v, ModSounds.SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(ASSETS, v.id()))));
        }
    }

    public static SoundEvent sound(Voice v) {
        return VOICES.get(v).get();
    }

    /** What it mourns, loves, digs up for you and will eat, by tag, so each floor can add its own. */
    public static final TagKey<EntityType<?>> MOURNS = TagKey.create(Registries.ENTITY_TYPE, DarkTorchMod.id("eleventh/mourns"));
    public static final TagKey<Item> LOVES = TagKey.create(Registries.ITEM, DarkTorchMod.id("eleventh/loves"));
    public static final TagKey<Item> GIFTS = TagKey.create(Registries.ITEM, DarkTorchMod.id("eleventh/gifts"));
    /** What the floors of the Abyss are made of, before anybody has worked it. */
    public static final TagKey<net.minecraft.world.level.block.Block> ABYSS_WOOD = TagKey.create(Registries.BLOCK, DarkTorchMod.id("eleventh/abyss_wood")),
            ABYSS_STONE = TagKey.create(Registries.BLOCK, DarkTorchMod.id("eleventh/abyss_stone")), ABYSS_EARTH = TagKey.create(Registries.BLOCK, DarkTorchMod.id("eleventh/abyss_earth"));
    public static final TagKey<Item> TREATS = TagKey.create(Registries.ITEM, DarkTorchMod.id("eleventh/treats"));

    /** The relic is being taken back from wherever it is ({@link darktorch.relic.Recall}): first the jar, if it's standing somewhere, then any copy. */
    public static void recalled(net.minecraft.server.MinecraftServer server) {
        Knocking.takeUp(server);
    }

    /** One copy was taken from whoever had it. Who was in it isn't lost: their skills come back with the next. */
    public static void stripped(net.minecraft.server.MinecraftServer server, ItemStack copy) {
        if (copy.is(ITEM.get())) Knocking.lost(server, copy);
    }

    public static void register(IEventBus modBus, IEventBus gameBus) {
        COMPONENTS.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(ELEVENTH.get(), Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, Eleventh.HEALTH).add(Attributes.FLYING_SPEED, 0.6).build()));
        CompanionEvents.register(gameBus);
        Claude.register();
        Tryout.register(gameBus);
        Agreeing.register(gameBus);
        Knocking.register(gameBus);
        CompanionGameTests.register(modBus);
    }

    /** The relic a player wears, whether or not anything has come out of it yet, or empty. */
    static ItemStack worn(Player player) {
        for (ItemStack worn : Relics.worn(player, RelicSlot.CHARM)) if (worn.is(ITEM.get())) return worn;
        return ItemStack.EMPTY;
    }

    /** The hatched relic a player is using, or empty: one that is worn, or else one held in a hand. */
    static ItemStack equipped(Player player) {
        for (ItemStack worn : Relics.worn(player, RelicSlot.CHARM)) if (worn.has(VESSEL.get())) return worn;
        if (player.getMainHandItem().has(VESSEL.get())) return player.getMainHandItem();
        return player.getOffhandItem().has(VESSEL.get()) ? player.getOffhandItem() : ItemStack.EMPTY;
    }
}
