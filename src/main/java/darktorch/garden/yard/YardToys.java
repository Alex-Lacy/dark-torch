package darktorch.garden.yard;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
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
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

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

    public static final DeferredHolder<EntityType<?>, EntityType<Pennant>> PENNANT = TYPES.register("garden_yard_pennant",
            key -> EntityType.Builder.<Pennant>of(Pennant::new, MobCategory.MISC).sized(0.4f, 2.6f).fireImmune().noSummon().clientTrackingRange(8)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<Guest>> GUEST = TYPES.register("garden_yard_guest",
            key -> EntityType.Builder.<Guest>of(Guest::new, MobCategory.MISC).sized(0.5f, 1.1f).fireImmune().noSave().noSummon().clientTrackingRange(8)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<Castle>> CASTLE = TYPES.register("garden_yard_castle",
            key -> EntityType.Builder.<Castle>of(Castle::new, MobCategory.MISC).sized(0.9f, 0.7f).fireImmune().noSave().noSummon().clientTrackingRange(6)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<Mark>> MARK = TYPES.register("garden_yard_mark",
            key -> EntityType.Builder.<Mark>of(Mark::new, MobCategory.MISC).sized(0.6f, 0.9f).fireImmune().noSave().noSummon().clientTrackingRange(6)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);
    public static final DeferredItem<Pennant.Plain> PENNANT_ITEM = ITEMS.registerItem("garden_yard_pennant", Pennant.Plain::new, p -> p.stacksTo(16));

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DarkTorchMod.MODID);
    /** Only ever made by a child with a clod: there's no item of it. */
    public static final DeferredBlock<MudPie> MUD_PIE = BLOCKS.registerBlock("garden_yard_mud_pie", MudPie::new, p -> p.mapColor(MapColor.TERRACOTTA_CYAN).strength(0.3f).sound(SoundType.MUD).noLootTable().pushReaction(PushReaction.POPPED));

    public YardToys(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        FieldDay.ATTACHMENTS.register(modBus);
        TYPES.register(modBus);
        Activities.add((child, level) -> {
            if (!child.wears(Part.HOOP) || HoopGame.of(child) != null || HoopGame.rests(child)) return null;
            for (Gate g : Gate.round(level, child.home() == null ? child.position() : child.home(), Playthings.REACH - 2))
                if (HoopGame.at(level, g) == null) return java.util.List.of(Steps.then(() -> HoopGame.start(level, child, g, null)));
            return null;
        }, 4, Part.HOOP);
        Activities.add(Statues::choose, 1);
        Plays.register();
        Jobs.register();
        Deeds.register();
        Callings.register();
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post e) -> {
            if (!(e.getLevel() instanceof ServerLevel level)) return;
            HoopGame.tick(level);
            Statues.tick(level);
            HideSeek.tick(level);
            FieldDay.tick(level);
            Jobs.tick(level);
            Callings.tick(level);
            if (level == level.getServer().overworld()) Plays.tick();
            if (level.getGameTime() % 40 == 0) Bands.tick(level);
            if (level.getGameTime() % 10 == 5) for (ServerPlayer p : java.util.List.copyOf(level.players())) Founders.tick(p);
            if (level.getGameTime() % OldFriends.EVERY == 0) OldFriends.tick(level);
        });
        // Before any of them stirs, whatever she's been set on since.
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Pre e) -> {
            if (!(e.getLevel() instanceof ServerLevel level)) return;
            java.util.List<? extends YardChild> all = level.getEntities(Yard.CHILD.get(), c -> c.isAlive() && c.awake());
            if (all.isEmpty()) return;
            Caps.tick(level, java.util.List.copyOf(all));
            Calls.owls(level, java.util.List.copyOf(all));
            Calls.tuned(level);
            Jobs.tick(level, java.util.List.copyOf(all));
            if (level.getGameTime() % 10 == 0) {
                Joins.tick(level, java.util.List.copyOf(all));
                Floors.tick(level, java.util.List.copyOf(all));
                Deeds.rains(level, java.util.List.copyOf(all));
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            Statues.crouches(p);
            Calls.falls(p);
            if (p.tickCount % 10 == 0) Dressing.tick(p);
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> HoopGame.stop());
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> {
            HoopGame.clear();
            Statues.clear();
            Plays.clear();
            HideSeek.clear();
            Floors.clear();
            Bands.clear();
            OldFriends.clear();
            Calls.clear();
            Costs.clear();
            FieldDay.clear();
            Guest.clear();
            Caps.clear();
            Jobs.clear();
            Deeds.clear();
            Callings.clear();
            Dressing.clear();
            Founders.clear();
        });
        NeoForge.EVENT_BUS.addListener(YardToys::taps);
        // After slides and perches have been asked for.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, Calls::used);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, Dressing::taps);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, YardToys::dresses);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, YardToys::gives);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, FieldDay::setsDown);
        NeoForge.EVENT_BUS.addListener((LivingEvent.LivingJumpEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) FieldDay.cheers(p);
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p && e.getTo() == Abyss.LEVEL) FieldDays.of(p.level().getServer()).abyss(p.getUUID());
        });
        NeoForge.EVENT_BUS.addListener(YardToys::commands);
    }

    /** A gate's post, tapped with an empty hand, asks a child with a hoop over. */
    private static void taps(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !e.getItemStack().isEmpty() || !(e.getEntity() instanceof ServerPlayer p) || p.isSecondaryUseActive() || p.isSpectator()) return;
        if (!Gate.post(p.level(), e.getPos()) || !HoopGame.asked((ServerLevel) p.level(), e.getPos(), p)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS_SERVER);
    }

    /** What a child wears is as it was from when the third's set down for a Field Day, and where her plinth stands is for the whole of it. */
    static void dresses(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(p.level().getBlockState(e.getPos()).getBlock() instanceof Plinth) || !(p.isSecondaryUseActive() ? FieldDay.locks(p.getUUID()) : FieldDay.dressed(p.getUUID()))) return;
        // Whoever's at school may always be told she's wanted.
        Life l = Lives.of(p.level().getServer()).at(p.level(), e.getPos());
        if (l != null && l.where() == Life.Where.SCHOOL) return;
        Gifts.says(p, "day_locked");
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.CONSUME);
    }

    static void gives(PlayerInteractEvent.EntityInteract e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getTarget() instanceof YardChild) || Gifts.part(e.getItemStack()) == null || !FieldDay.dressed(p.getUUID())) return;
        Gifts.says(p, "day_locked");
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.CONSUME);
    }

    // ---- /darktorch garden_yard, for trying things out and for filming ----

    private static void commands(RegisterCommandsEvent event) {
        var does = Commands.literal("does");
        Plays.ALL.keySet().forEach(name -> does.then(Commands.literal(name).executes(c -> does(c.getSource(), name))));
        var day = Commands.literal("field_day").executes(c -> day(c.getSource(), null, false)).then(Commands.literal("mirror").executes(c -> day(c.getSource(), null, true)));
        // Their own day, as if they'd beaten every school and the first child here had signed: she's signed if she hasn't.
        day.then(Commands.literal("founders").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            FieldDays all = FieldDays.of(c.getSource().getServer());
            FieldDays.Sheet s = all.sheet(p.getUUID());
            Life l = Founders.first(c.getSource().getServer(), p.getUUID());
            if (l == null) return fails(c.getSource(), Component.translatable("command.darktorch.garden_yard.nobody"));
            if (!s.founding().fixed()) {
                if (!l.raised.signed()) {
                    if (l.raised.calling == null) l.raised.calling = l.raised.most();
                    l.raised.stage = Raising.Stage.SIGNED;
                    Lives.of(c.getSource().getServer()).look(l);
                }
            }
            all.set(p.getUUID(), new FieldDays.Sheet(School.values().length, true, s.best(), s.rally(), s.mirror(), s.founding()));
            // The first time they've to be chalked before anybody can come.
            Founders.tick(p);
            return Founders.chalked(p.getUUID()).isEmpty() ? off(c.getSource()) : day(c.getSource(), null, false);
        }));
        for (School s : School.values()) day.then(Commands.literal(s.id()).executes(c -> day(c.getSource(), s, false)));
        day.then(Commands.literal("team").executes(c -> dayOn(c.getSource(), FieldDay::picks))).then(Commands.literal("rings").then(Commands.argument("n", IntegerArgumentType.integer(0, 99)).executes(c -> dayOn(c.getSource(), d -> {
            d.rallied(IntegerArgumentType.getInteger(c, "n"));
            return true;
        })))).then(Commands.literal("won").then(Commands.argument("n", IntegerArgumentType.integer(0, 7)).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            FieldDays all = FieldDays.of(c.getSource().getServer());
            FieldDays.Sheet s = all.sheet(p.getUUID());
            all.set(p.getUUID(), new FieldDays.Sheet(IntegerArgumentType.getInteger(c, "n"), s.abyss(), s.best(), s.rally(), s.mirror(), s.founding()));
            return off(c.getSource());
        }))).then(Commands.literal("off").executes(c -> dayOn(c.getSource(), d -> {
            d.off();
            return true;
        })));
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_yard").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("hoop").executes(c -> hoop(c.getSource()))).then(Commands.literal("statues").executes(c -> statues(c.getSource()))).then(does).then(day).then(Commands.literal("guest").executes(c -> {
                    Guest.put(c.getSource().getLevel(), c.getSource().getPosition(), c.getSource().getRotation().y);
                    return off(c.getSource());
                }))));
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

    /** At their own pennant, or one that's put up where they stand. */
    private static int day(CommandSourceStack from, @Nullable School school, boolean mirror) throws CommandSyntaxException {
        ServerPlayer p = from.getPlayerOrException();
        FieldDay on = FieldDay.of(p.getUUID());
        if (on != null) on.off();
        Pennant at = from.getLevel().getEntitiesOfClass(Pennant.class, AABB.ofSize(from.getPosition(), 48, 24, 48)).stream().min(Comparator.comparingDouble(x -> x.distanceToSqr(p))).orElse(null);
        if (at == null) {
            net.minecraft.world.phys.Vec3 to = Hops.nearest(from.getLevel(), from.getPosition(), 3, v -> v.distanceTo(from.getPosition()) > 1.5);
            at = Pennant.put(from.getLevel(), p, to == null ? from.getPosition() : to);
        }
        return FieldDay.begins(p, at, school, mirror) == null ? 0 : off(from);
    }

    private static int dayOn(CommandSourceStack from, java.util.function.Predicate<FieldDay> does) throws CommandSyntaxException {
        FieldDay d = FieldDay.of(from.getPlayerOrException().getUUID());
        return d != null && does.test(d) ? off(from) : fails(from, Component.translatable("command.darktorch.garden_yard.no_day"));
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
