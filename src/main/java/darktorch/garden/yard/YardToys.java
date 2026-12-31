package darktorch.garden.yard;

import com.mojang.brigadier.Command;
import darktorch.DarkTorchMod;
import java.util.Comparator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Yard's games with you in them: the hoop and Statues. */
@Mod(DarkTorchMod.MODID)
public final class YardToys {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    /** A block wide, so that it's easy to hit. What it bumps into things with is thinner: see {@link Roll}. */
    public static final DeferredHolder<EntityType<?>, EntityType<RollingHoop>> HOOP = TYPES.register("garden_yard_hoop_rolling",
            key -> EntityType.Builder.<RollingHoop>of(RollingHoop::new, MobCategory.MISC).sized(1, 0.85f).fireImmune().noSave().noSummon().clientTrackingRange(6).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<GateRing>> RING = TYPES.register("garden_yard_ring",
            key -> EntityType.Builder.<GateRing>of(GateRing::new, MobCategory.MISC).sized(0.5f, 0.1f).fireImmune().noSave().noSummon().clientTrackingRange(6).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public static final DeferredHolder<EntityType<?>, EntityType<Scratch>> SCRATCH = TYPES.register("garden_yard_scratch",
            key -> EntityType.Builder.<Scratch>of(Scratch::new, MobCategory.MISC).sized(0.9f, 0.05f).fireImmune().noSave().noSummon().clientTrackingRange(6)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<Toy>> TOY = TYPES.register("garden_yard_toy",
            key -> EntityType.Builder.<Toy>of(Toy::new, MobCategory.MISC).sized(0.4f, 0.4f).fireImmune().noSave().noSummon().clientTrackingRange(6).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public YardToys(IEventBus modBus) {
        TYPES.register(modBus);
        Activities.add((child, level) -> {
            if (!child.wears(Part.HOOP) || HoopGame.of(child) != null) return null;
            for (Gate g : Gate.round(level, child.home() == null ? child.position() : child.home(), Playthings.REACH - 2))
                if (HoopGame.at(level, g) == null) return java.util.List.of(Steps.then(() -> HoopGame.start(level, child, g, null)));
            return null;
        }, 4, Part.HOOP);
        Activities.add(Statues::choose, 1);
        Plays.register();
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post e) -> {
            if (!(e.getLevel() instanceof ServerLevel level)) return;
            HoopGame.tick(level);
            Statues.tick(level);
            if (level == level.getServer().overworld()) Plays.tick();
        });
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> {
            if (e.getEntity() instanceof ServerPlayer p) Statues.crouches(p);
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> HoopGame.stop());
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> {
            HoopGame.clear();
            Statues.clear();
            Plays.clear();
        });
        NeoForge.EVENT_BUS.addListener(YardToys::taps);
        NeoForge.EVENT_BUS.addListener(YardToys::commands);
    }

    /** A gate's post, tapped with an empty hand, asks a child with a hoop over. */
    private static void taps(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !e.getItemStack().isEmpty() || !(e.getEntity() instanceof ServerPlayer p) || p.isSecondaryUseActive() || p.isSpectator()) return;
        if (!Gate.post(p.level(), e.getPos()) || !HoopGame.asked((ServerLevel) p.level(), e.getPos(), p)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS_SERVER);
    }

    // ---- /darktorch garden_yard, for trying things out and for filming ----

    private static void commands(RegisterCommandsEvent event) {
        var does = Commands.literal("does");
        Plays.ALL.keySet().forEach(name -> does.then(Commands.literal(name).executes(c -> does(c.getSource(), name))));
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_yard").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("hoop").executes(c -> hoop(c.getSource()))).then(Commands.literal("statues").executes(c -> statues(c.getSource()))).then(does)));
    }

    /** Gives the nearest child a hoop, and off she goes with it. */
    private static int hoop(CommandSourceStack from) {
        YardChild c = from.getLevel().getEntitiesOfClass(YardChild.class, AABB.ofSize(from.getPosition(), 64, 64, 64), x -> x.isAlive() && !x.airborne() && HoopGame.of(x) == null).stream()
                .min(Comparator.comparingDouble(x -> x.distanceToSqr(from.getPosition()))).orElse(null);
        if (c == null) return fails(from, Component.translatable("command.darktorch.garden_yard.nobody"));
        c.wear(Part.Place.HANDS, Part.HOOP, 1);
        if (HoopGame.start(from.getLevel(), c, null, from.getPlayer()) == null) return fails(from, Component.translatable("command.darktorch.garden_yard.nothing", "gate"));
        return off(from);
    }

    private static int statues(CommandSourceStack from) {
        if (from.getPlayer() == null || Statues.start(from.getPlayer()) == null) return fails(from, Component.translatable("command.darktorch.garden_yard.nobody"));
        return off(from);
    }

    /** Sets the nearest child who can on one of {@link Plays}. */
    private static int does(CommandSourceStack from, String what) {
        for (YardChild c : from.getLevel().getEntitiesOfClass(YardChild.class, AABB.ofSize(from.getPosition(), 64, 64, 64), x -> x.awake() && !x.airborne()).stream()
                .sorted(Comparator.comparingDouble(x -> x.distanceToSqr(from.getPosition()))).toList()) {
            var steps = Plays.ALL.get(what).choose(c, from.getLevel());
            if (steps != null && c.starts(steps, null)) return off(from);
        }
        return fails(from, Component.translatable("command.darktorch.garden_yard.nothing", what));
    }

    private static int fails(CommandSourceStack from, Component why) {
        from.sendFailure(why);
        return 0;
    }

    private static int off(CommandSourceStack from) {
        from.sendSuccess(() -> Component.translatable("command.darktorch.garden_yard.off"), false);
        return Command.SINGLE_SUCCESS;
    }
}
