package darktorch.garden.yard;

import darktorch.DarkTorchMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** The Yard: small stone children who play on what you build. Everything of theirs is registered here. */
@Mod(DarkTorchMod.MODID)
public final class Yard {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DarkTorchMod.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);

    /** She's sent every tick, so that a hop is drawn along the very line that was tried for room. */
    public static final DeferredHolder<EntityType<?>, EntityType<YardChild>> CHILD = TYPES.register("garden_yard_child",
            key -> EntityType.Builder.of(YardChild::new, MobCategory.MISC).sized(Hops.WIDE, Hops.TALL).eyeHeight(0.85f).fireImmune().noSave().clientTrackingRange(8).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    /** What they play with at a camp. */
    public static final DeferredHolder<EntityType<?>, EntityType<Prop>> PROP = TYPES.register("garden_yard_prop",
            key -> EntityType.Builder.<Prop>of(Prop::new, MobCategory.MISC).sized(0.3f, 0.3f).fireImmune().noSave().noSummon().clientTrackingRange(6).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    /** What she came out of. Its looks are a stand-in, to be replaced by the artist's. */
    public static final DeferredBlock<Plinth> PLINTH = BLOCKS.registerBlock("garden_yard_plinth", Plinth::new, p -> p.mapColor(MapColor.STONE).strength(-1, 3600000).noLootTable().pushReaction(PushReaction.IMMOVEABLE).sound(SoundType.STONE).noOcclusion());

    public static final DeferredItem<Item> HOOP = ITEMS.registerSimpleItem("garden_yard_hoop"), HORNS = ITEMS.registerSimpleItem("garden_yard_horns");
    public static final DeferredItem<Slate> SLATE = ITEMS.registerItem("garden_yard_slate", Slate::new, p -> p.stacksTo(1));

    public Yard(IEventBus modBus) {
        TYPES.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        Keeper.init();
        Carry.ATTACHMENTS.register(modBus);
        modBus.addListener(Slate::payloads);
        Statues.wanted = p -> !Keeper.of(p).still();
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(CHILD.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0).build()));
        NeoForge.EVENT_BUS.addListener(YardCommands::register);
        NeoForge.EVENT_BUS.addListener(Plinth::broken);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, Carry::through);
        NeoForge.EVENT_BUS.addListener(Carry::used);
        NeoForge.EVENT_BUS.addListener(Asks::used);
        NeoForge.EVENT_BUS.addListener(Asks::rung);
        Activities.add(Camps::atHome, 1);
        NeoForge.EVENT_BUS.addListener(Arrival::slept);
        NeoForge.EVENT_BUS.addListener(Arrival::placed);
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            Arrival.tick(p);
            Foundlings.tick(p);
        });
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> Lives.of(e.getServer()).tick(e.getServer()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> Foundlings.clear());
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) Carry.joined(p);
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            Carry.dropped(p);
            Lives.of(p.level().getServer()).settles(p.level().getServer(), p.getUUID());
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) Carry.dropped(p);
        });
    }

    /** A child of nobody's, who isn't remembered, for trying things out. Her home is where she's put. {@link Lives#found} makes one that's kept. */
    public static YardChild child(ServerLevel level, Vec3 at, float yaw, boolean freed, @Nullable Part head) {
        YardChild c = CHILD.get().create(level, EntitySpawnReason.COMMAND);
        Vec3 to = Hops.nearest(level, at, 2, v -> true);
        c.snapTo(to == null ? at : to, yaw, 0);
        c.yBodyRot = c.yHeadRot = yaw;
        c.freed(freed);
        if (head != null) c.wear(head.place, head, 1);
        c.temperament(Temperament.values()[level.getRandom().nextInt(Temperament.values().length)]);
        level.addFreshEntity(c);
        return c;
    }
}
