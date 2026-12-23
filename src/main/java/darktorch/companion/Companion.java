package darktorch.companion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.ModEntities;
import darktorch.ModSounds;
import io.netty.buffer.ByteBuf;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Eleventh: a relic holding something small that thinks it is a sefirah. It learns by watching its owner, hears
 * the names of things in chat, and answers in chirps and pictures. Everything it needs is registered here.
 */
public final class Companion {
    private Companion() {}

    /** Which Eleventh this relic holds, how it looks from outside, and whether it is out. Only a hatched one has this. */
    public record Vessel(UUID id, int nature, boolean out) {
        public static final Codec<Vessel> CODEC = RecordCodecBuilder.create(i -> i.group(
                UUIDUtil.CODEC.fieldOf("id").forGetter(Vessel::id),
                Codec.intRange(0, Nature.values().length - 1).fieldOf("nature").forGetter(Vessel::nature),
                Codec.BOOL.fieldOf("out").forGetter(Vessel::out)).apply(i, Vessel::new));
        public static final StreamCodec<ByteBuf, Vessel> STREAM = StreamCodec.composite(UUIDUtil.STREAM_CODEC, Vessel::id,
                ByteBufCodecs.VAR_INT, Vessel::nature, ByteBufCodecs.BOOL, Vessel::out, Vessel::new);

        Vessel out(boolean now) {
            return new Vessel(id, nature, now);
        }
    }

    /** A sealed relic: how far it is cracked, when it will knock again, and what the one before it cared for. */
    public record Sealed(int cracks, long silentUntil, String before) {
        static final Sealed NEW = new Sealed(0, 0, "");
        public static final Codec<Sealed> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.optionalFieldOf("cracks", 0).forGetter(Sealed::cracks),
                Codec.LONG.optionalFieldOf("silent_until", 0L).forGetter(Sealed::silentUntil),
                Codec.STRING.optionalFieldOf("before", "").forGetter(Sealed::before)).apply(i, Sealed::new));
        public static final StreamCodec<ByteBuf, Sealed> STREAM = StreamCodec.composite(ByteBufCodecs.VAR_INT, Sealed::cracks,
                ByteBufCodecs.VAR_LONG, Sealed::silentUntil, ByteBufCodecs.STRING_UTF8, Sealed::before, Sealed::new);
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
            p -> p.stacksTo(1).fireResistant().rarity(Rarity.EPIC));
    static { ModBlocks.addToTab(ITEM); }

    /** Its voice, and the noises the relic makes. */
    public enum Voice {
        HELLO, CURIOUS, YES, NO, HAPPY, GIGGLE, SCARED, SAD, CROSS, EFFORT, AHA, SLEEPY, HURT, HUM, KNOCK, CRACK, HATCH, BURST;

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

    /** What it mourns, loves and will eat, by tag, so each floor can add its own. */
    public static final TagKey<EntityType<?>> MOURNS = TagKey.create(Registries.ENTITY_TYPE, DarkTorchMod.id("eleventh/mourns"));
    public static final TagKey<Item> LOVES = TagKey.create(Registries.ITEM, DarkTorchMod.id("eleventh/loves"));
    public static final TagKey<Item> TREATS = TagKey.create(Registries.ITEM, DarkTorchMod.id("eleventh/treats"));

    public static void register(IEventBus modBus, IEventBus gameBus) {
        COMPONENTS.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(ELEVENTH.get(), Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, Eleventh.HEALTH).add(Attributes.FLYING_SPEED, 0.6).build()));
        CompanionEvents.register(gameBus);
        CompanionGameTests.register(modBus);
    }

    /**
     * The relic a player is using, or empty. Until relic slots exist that is a hatched one anywhere in the inventory
     * that has been called out; when they do, only this method changes.
     */
    static ItemStack equipped(net.minecraft.world.entity.player.Player player) {
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            Vessel v = inv.getItem(i).get(VESSEL.get());
            if (v != null && v.out()) return inv.getItem(i);
        }
        return ItemStack.EMPTY;
    }
}
