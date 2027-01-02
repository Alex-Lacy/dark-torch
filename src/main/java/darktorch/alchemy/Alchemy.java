package darktorch.alchemy;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.ModParticles;
import darktorch.abyss.AbyssBlocks;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Alchemy, called the Pot (alchemy-spec.md): any cauldron of water over a fire cooks what's put in it. What a thing is decides
 * what it does; whose blood is in it decides who it works on; and how it's cooked decides how good it is. This is its first slice.
 */
public final class Alchemy {
    private Alchemy() {}

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DarkTorchMod.MODID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, DarkTorchMod.MODID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);

    /** What a bottle or an arrow was brewed as. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Brew>> BREW = COMPONENTS.registerComponentType("brew", b -> b.persistent(Brew.CODEC).networkSynchronized(Brew.STREAM));
    /** Whose blood a phial holds. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Blood>> BLOOD = COMPONENTS.registerComponentType("blood", b -> b.persistent(Blood.CODEC).networkSynchronized(Blood.STREAM));
    /** Which great work a page is for. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Identifier>> RECEIPT_OF = COMPONENTS.registerComponentType("receipt", b -> b.persistent(Identifier.CODEC).networkSynchronized(Identifier.STREAM_CODEC));

    public static final Identifier BALM = DarkTorchMod.id("balm_of_gilead");

    public static final DeferredBlock<PotBlock> POT = ModBlocks.BLOCKS.register("pot", key -> new PotBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER_CAULDRON).setId(ResourceKey.create(Registries.BLOCK, key))
            .overrideLootTable(Blocks.CAULDRON.getLootTable()).pushReaction(PushReaction.IMMOVEABLE).lightLevel(s -> s.getValue(PotBlock.BRIGHT) ? 15 : 0)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PotBlockEntity>> POT_ENTITY = BLOCK_ENTITIES.register("pot", () -> new BlockEntityType<>(PotBlockEntity::new, POT.get()));
    /** The light round somebody Shining. */
    public static final DeferredBlock<ShiningBlock> SHINING_LIGHT = ModBlocks.BLOCKS.register("shining_light", key -> new ShiningBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, key))
            .mapColor(MapColor.NONE).strength(-1f, 0f).noLootTable().noCollision().noOcclusion().replaceable().air().pushReaction(PushReaction.POPPED).lightLevel(s -> s.getValue(ShiningBlock.LIGHT))));

    public static final DeferredItem<PhialItem> PHIAL = ITEMS.registerItem("phial_of_blood", PhialItem::new, p -> p.stacksTo(16));
    public static final DeferredItem<ReceiptItem> RECEIPT = ITEMS.registerItem("receipt", ReceiptItem::new, () -> new net.minecraft.world.item.Item.Properties().stacksTo(1).component(RECEIPT_OF, BALM));

    /** Steam with nothing in it, and each virtue's own, so that two colours are never confused. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> STEAM = ModParticles.PARTICLES.register("pot_steam", () -> new SimpleParticleType(false));
    /** What tells how the brew is coming along to somebody who can't see over the rim: a column of steam in its colour, sparks at its bright moment, and its bubbles. */
    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> COLUMN = coloured("pot_column"), SPARK = coloured("pot_spark"), BUBBLE = coloured("pot_bubble");

    private static DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> coloured(String id) {
        return ModParticles.PARTICLES.register(id, () -> new ParticleType<ColorParticleOption>(false) {
            @Override
            public MapCodec<ColorParticleOption> codec() {
                return ColorParticleOption.codec(this);
            }

            @Override
            public StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, ColorParticleOption> streamCodec() {
                return ColorParticleOption.streamCodec(this);
            }
        });
    }

    private static final Map<Virtue, DeferredHolder<ParticleType<?>, SimpleParticleType>> STEAMS = new EnumMap<>(Virtue.class);

    static {
        for (Virtue v : Virtue.values()) STEAMS.put(v, ModParticles.PARTICLES.register("steam_" + v.getSerializedName(), () -> new SimpleParticleType(false)));
        Scent.attachments(ATTACHMENTS);
    }

    public static SimpleParticleType steam(Virtue v) {
        return STEAMS.get(v).get();
    }

    /** The ingredient table, for a client. */
    public record Table(List<Ingredients.Line> lines) implements CustomPacketPayload {
        static final Type<Table> TYPE = new Type<>(DarkTorchMod.id("alchemy_table"));
        static final StreamCodec<FriendlyByteBuf, Table> CODEC = StreamCodec.composite(Ingredients.Line.STREAM.apply(ByteBufCodecs.list()), Table::lines, Table::new);

        @Override
        public Type<Table> type() {
            return TYPE;
        }
    }

    public static void register(IEventBus modBus, IEventBus gameBus) {
        ITEMS.register(modBus);
        AbyssBlocks.addToTab(RECEIPT);
        BLOCK_ENTITIES.register(modBus);
        COMPONENTS.register(modBus);
        ATTACHMENTS.register(modBus);
        AlchemyEffects.register(modBus, gameBus);
        PotSounds.register(modBus);
        modBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1").playToClient(Table.TYPE, Table.CODEC, (m, c) -> Ingredients.received(m.lines)));
        gameBus.addListener((AddServerReloadListenersEvent e) -> {
            e.addListener(DarkTorchMod.id("alchemy_ingredients"), new Ingredients.Listener());
            e.addListener(DarkTorchMod.id("alchemy_receipts"), new Receipts.Listener());
        });
        gameBus.addListener((OnDatapackSyncEvent e) -> e.getRelevantPlayers().forEach(p -> {
            if (p.connection.hasChannel(Table.TYPE)) PacketDistributor.sendToPlayer(p, new Table(Ingredients.all()));
        }));
        // Low priority: a claim or protection mod that refuses the click gets to cancel it first.
        gameBus.addListener(EventPriority.LOW, Pots::onCauldron);
        gameBus.addListener(EventPriority.LOW, PhialItem::prick);
        gameBus.addListener(Pots::thrown);
        gameBus.addListener(Brewing::explain);
        gameBus.addListener(Scent::drunk);
        gameBus.addListener(Scent::gone);
        gameBus.addListener(Scent::taken);
        gameBus.addListener(ShiningBlock::carry);
        gameBus.addListener(ShiningBlock::left);
        gameBus.addListener((ServerStoppedEvent e) -> ShiningBlock.forgetWorld());
    }
}
