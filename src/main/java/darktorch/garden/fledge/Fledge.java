package darktorch.garden.fledge;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** The loft and its birds: everything they register, and when they are thought about. A second entry point of the mod, so that nothing outside this package names it. */
@Mod(DarkTorchMod.MODID)
public final class Fledge {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    private static final DeferredRegister<MapCodec<? extends GameTestInstance>> TESTS = DeferredRegister.create(Registries.TEST_INSTANCE_TYPE, DarkTorchMod.MODID);

    /** Moves every tick, along a curve, so it's sent every tick; and it's seen from further off than it first appears. */
    public static final DeferredHolder<EntityType<?>, EntityType<FledgeBird>> BIRD = TYPES.register("garden_fledge_bird",
            key -> EntityType.Builder.<FledgeBird>of(FledgeBird::new, MobCategory.MISC).sized(0.5f, 0.6f).eyeHeight(0.45f).clientTrackingRange(8).updateInterval(1)
                    .noSave().noSummon().noLootTable().fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** What's drawn on a player's back. It's worked out again from {@link Lofts} each second, and kept through death so it doesn't blink out. */
    public static final Supplier<AttachmentType<Sling>> SLING = ATTACHMENTS.register("garden_fledge_sling", () -> AttachmentType.builder(() -> Sling.EMPTY)
            .serialize(Sling.CODEC, s -> !s.empty()).copyOnDeath().sync(Sling.STREAM.cast()).build());

    /** The way a body is on, sent whole when it sets off. */
    private static final DeferredRegister<EntityDataSerializer<?>> SENT = DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, DarkTorchMod.MODID);
    static final Supplier<EntityDataSerializer<Optional<Course>>> COURSE = SENT.register("garden_fledge_course", () -> EntityDataSerializer.forValueType(ByteBufCodecs.optional(Course.CODEC)));

    /** What each bird overhead looks like. */
    static final Supplier<EntityDataSerializer<List<Long>>> LOOKS = SENT.register("garden_fledge_looks", () -> EntityDataSerializer.forValueType(ByteBufCodecs.VAR_LONG.apply(ByteBufCodecs.<io.netty.buffer.ByteBuf, Long>list(Numbers.FLOCK_DRAWN))));

    public static final DeferredHolder<EntityType<?>, EntityType<FledgeFlock>> FLOCK = TYPES.register("garden_fledge_flock",
            key -> EntityType.Builder.<FledgeFlock>of(FledgeFlock::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(10).updateInterval(200)
                    .noSave().noSummon().noLootTable().fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** A fist held up, and the bird on it. It isn't saved: a bird on a fist goes home when its owner does. */
    public static final Supplier<AttachmentType<Fist>> FIST = ATTACHMENTS.register("garden_fledge_fist", () -> AttachmentType.builder(() -> Fist.DOWN).sync(Fist.STREAM.cast()).build());

    /** A bit of down, let fall by an egg as its trip begins. */
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, DarkTorchMod.MODID);
    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> DOWN = PARTICLES.register("garden_fledge_down", () -> new ParticleType<ColorParticleOption>(false) {
        @Override
        public MapCodec<ColorParticleOption> codec() {
            return ColorParticleOption.codec(this);
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, ColorParticleOption> streamCodec() {
            return ColorParticleOption.streamCodec(this);
        }
    });

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DarkTorchMod.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DarkTorchMod.MODID);
    private static final float HARDNESS = 2;

    private static BlockBehaviour.Properties wood(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.WOOD).sound(SoundType.WOOD).strength(HARDNESS, LoftBlock.BLAST_PROOF).noOcclusion().pushReaction(PushReaction.IMMOVEABLE);
    }

    public static final DeferredBlock<NestBoxBlock> NEST_BOX = BLOCKS.registerBlock("garden_fledge_nest_box", NestBoxBlock::new, Fledge::wood);
    public static final DeferredBlock<PerchBlock> PERCH = BLOCKS.registerBlock("garden_fledge_perch", PerchBlock::new, Fledge::wood);
    static final DeferredItem<LoftItem> NEST_BOX_ITEM = ITEMS.registerItem("garden_fledge_nest_box", p -> new LoftItem(NEST_BOX.get(), p), p -> p.useBlockDescriptionPrefix());
    static final DeferredItem<LoftItem> PERCH_ITEM = ITEMS.registerItem("garden_fledge_perch", p -> new LoftItem(PERCH.get(), p), p -> p.useBlockDescriptionPrefix());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NestBox>> NEST_BOX_ENTITY = BLOCK_ENTITIES.register("garden_fledge_nest_box", () -> new BlockEntityType<>(NestBox::new, NEST_BOX.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Perch>> PERCH_ENTITY = BLOCK_ENTITIES.register("garden_fledge_perch", () -> new BlockEntityType<>(Perch::new, PERCH.get()));

    static {
        TESTS.register("garden_fledge_test", () -> FledgeTests.Instance.CODEC);
    }

    public Fledge(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.LOCAL, FledgeConfig.SPEC, "darktorch-garden-fledge.toml");
        TYPES.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        ATTACHMENTS.register(modBus);
        PARTICLES.register(modBus);
        SENT.register(modBus);
        TESTS.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(BIRD.get(), Mob.createMobAttributes().build()));
        modBus.addListener(FledgeNet::payloads);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() != CreativeModeTabs.FUNCTIONAL_BLOCKS) return;
            e.accept(NEST_BOX_ITEM.get());
            e.accept(PERCH_ITEM.get());
        });
        modBus.addListener(FledgeTests::register);
        IEventBus gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(FledgeCommand::register);
        gameBus.addListener(LoftBlock::breaks);
        gameBus.addListener((PlayerInteractEvent.RightClickBlock e) -> LoftBlock.full(e));
        gameBus.addListener((PlayerInteractEvent.EntityInteract e) -> LoftBlock.full(e));
        Deeds.listen(gameBus);
        gameBus.addListener((ServerTickEvent.Post e) -> {
            Lofts.tick(e.getServer());
            Play.tick(e.getServer());
        });
        gameBus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) Lofts.left(p);
        });
        gameBus.addListener((ServerStoppedEvent e) -> {
            Lofts.forget();
            Deeds.forget();
            Play.forget();
        });
    }
}
