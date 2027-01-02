package darktorch.garden.makeshift.life;

import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.life.abyss.Floors;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** What living with makeshifts registers: the item one folds up into, who is in it, the page's message, and what happens each morning and each second. */
public final class Life {
    private Life() {}

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, DarkTorchMod.MODID);

    public static final DeferredItem<SomebodyItem> ITEM = ITEMS.registerItem("garden_makeshift_makeshift", SomebodyItem::new, p -> p.stacksTo(1));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SomebodyItem.Who>> WHO = COMPONENTS.registerComponentType("garden_makeshift_who",
            b -> b.persistent(SomebodyItem.Who.CODEC).networkSynchronized(SomebodyItem.Who.STREAM));
    /** How a blank stamp is made, if there is such a recipe. */
    public static final ResourceKey<Recipe<?>> STAMP = ResourceKey.create(Registries.RECIPE, DarkTorchMod.id("garden_makeshift_blank_stamp"));

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        COMPONENTS.register(modBus);
        modBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1").optional().playToClient(PageMessage.TYPE, PageMessage.CODEC, (m, c) -> PageMessage.opens.accept(m.found()))
                .playToServer(SitMessage.TYPE, SitMessage.CODEC, (m, c) -> {
                    if (c.player() instanceof ServerPlayer p) Sitting.held(p, m.body());
                }));
        modBus.addListener(LifeTests::onRegister);
        modBus.addListener(LifeTwoTests::onRegister);
        Floors.register(modBus);
        NeoForge.EVENT_BUS.addListener((PlayerWakeUpEvent e) -> Arrivals.morning(e));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> {
            if (e.getServer().getTickCount() % 20 == 0) Bodies.keep(e.getServer());
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> Bodies.clear());
        // Before any other of the makeshifts' commands: what is added under a name keeps the rules of whoever used the name first.
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, LifeCommands::register);
    }
}
