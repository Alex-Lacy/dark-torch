package darktorch.garden.goat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import darktorch.DarkTorchMod;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** What the goats are for: the troubles they take, their card, their page and their game. Their bodies are {@link Scapegoats}. Everything here starts from here. */
@Mod(DarkTorchMod.MODID)
public final class GoatGames {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    static final Supplier<AttachmentType<Kept>> KEPT = ATTACHMENTS.register("garden_goat_troubles", () -> AttachmentType.builder(() -> Kept.NONE).serialize(Kept.CODEC, k -> !k.equals(Kept.NONE)).copyOnDeath().build());
    /** They've died since they were last at home with their goats. */
    static final Supplier<AttachmentType<Boolean>> DIED = ATTACHMENTS.register("garden_goat_died", () -> AttachmentType.builder(() -> false).serialize(com.mojang.serialization.Codec.BOOL.fieldOf("died"), d -> d).copyOnDeath().build());
    /** The earth in a chunk that somebody placed: nothing comes up on that. */
    static final Supplier<AttachmentType<List<Integer>>> PLACED = ATTACHMENTS.register("garden_goat_placed",
            () -> AttachmentType.<List<Integer>>builder(() -> List.of()).serialize(com.mojang.serialization.Codec.INT.listOf().fieldOf("earth"), l -> !l.isEmpty()).build());
    /** Ticks between one look at a player and the next. */
    private static final int EVERY = 10;

    /** Which goats each player's game was last told are theirs. */
    private static final Map<UUID, List<String>> TOLD = new HashMap<>();

    public GoatGames(IEventBus modBus, ModContainer container) {
        ATTACHMENTS.register(modBus);
        container.registerConfig(ModConfig.Type.CLIENT, GoatSettings.SPEC, "darktorch-garden-goat-client.toml");
        modBus.addListener(GoatNet::payloads);
        if (FMLEnvironment.getDist().isDedicatedServer()) {
            GoatGamesTests.register(modBus);
            GoatPlayTests.register(modBus);
            GoatTroubleTests.register(modBus);
        }
        IEventBus bus = NeoForge.EVENT_BUS;
        Troubles.register(bus);
        Uses.register(bus);
        bus.addListener((RegisterCommandsEvent e) -> commands(e.getDispatcher()));
        bus.addListener((PlayerTickEvent.Post e) -> {
            if (e.getEntity() instanceof ServerPlayer p) Troubles.climbs(p);
        });
        bus.addListener((LivingEvent.LivingJumpEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) {
                Follow.jumped(p);
                Attempt.jumped(p);
                Habits.echoes(p, true);
            }
        });
        bus.addListener((net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderPearl e) -> {
            Follow.pearls(e.getPlayer());
            Attempt.carried(e.getPlayer());
        });
        // Its name is over it like anybody else's, for whoever looks at it. The page has a switch for those of other people's.
        bus.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> {
            if (e.getEntity() instanceof Kid kid && !e.getLevel().isClientSide()) named(kid);
        });
        bus.addListener((BlockEvent.EntityPlaceEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) Follow.placed(p, e.getPos());
        });
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, (BlockEvent.EntityPlaceEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) Rains.placed(p.level(), e.getPos());
        });
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, (net.neoforged.neoforge.event.level.block.BreakBlockEvent e) -> {
            if (e.getLevel() instanceof net.minecraft.server.level.ServerLevel level) Rains.broken(level, e.getPos());
        });
        bus.addListener((PlayerEvent.PlayerRespawnEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p && !e.isEndConquered()) Homecoming.respawned(p);
        });
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) Homecoming.wasAway(p);
        });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            UUID who = e.getEntity().getUUID();
            Troubles.left(who);
            Homecoming.left(who);
            Colours.left(who);
            TOLD.remove(who);
        });
        bus.addListener((ServerTickEvent.Post e) -> tick(e.getServer()));
        bus.addListener((ServerStoppedEvent e) -> {
            Troubles.clear();
            Homecoming.clear();
            Lick.clear();
            Follow.clear();
            Attempt.clear();
            Elders.clear();
            Colours.clear();
            Uses.clear();
            TOLD.clear();
        });
    }

    private static void tick(MinecraftServer server) {
        Lick.tick(server);
        Follow.tick(server);
        Attempt.tick(server);
        Uses.tick();
        if (server.getTickCount() % EVERY != 0) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            Homecoming.pass(p);
            Colours.pass(p);
            Lick.notices(p);
            Follow.offers(p, EVERY);
            tells(p);
        }
    }

    static void named(Kid kid) {
        if (kid.goat() != null) kid.setCustomName(Component.literal(kid.goat().name));
    }

    private static void tells(ServerPlayer p) {
        List<String> own = Fold.of(p.level().getServer()).of(p.getUUID()).stream().map(g -> g.id.toString()).toList();
        if (own.equals(TOLD.getOrDefault(p.getUUID(), List.of()))) return;
        TOLD.put(p.getUUID(), own);
        GoatNet.send(p, new GoatNet.Own(own));
    }

    // ---- For the camera ----

    private static final SimpleCommandExceptionType NO_GOAT = new SimpleCommandExceptionType(Component.literal("None of your goats can be seen here")), NOTHING = new SimpleCommandExceptionType(Component.literal("Nothing to do"));

    private static void commands(CommandDispatcher<CommandSourceStack> to) {
        to.register(Commands.literal("darktorch").then(Commands.literal("garden_goat").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("trouble").then(Commands.argument("mark", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Mark.values()).map(Mark::getSerializedName), b)).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    String name = StringArgumentType.getString(c, "mark");
                    Mark mark = Arrays.stream(Mark.values()).filter(m -> m.getSerializedName().equals(name)).findFirst().orElseThrow(NOTHING::create);
                    Kept.waits(p, new Kept.Trouble(mark, false, 6, p.level().getGameTime(), false));
                    return says(c.getSource(), "Waiting to be licked off: " + Kept.marks(p));
                })))
                .then(Commands.literal("lick").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    if (!Lick.begins(p, kid(p))) throw NOTHING.create();
                    return 1;
                }))
                .then(Commands.literal("card").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    if (!Card.opens(p, kid(p))) throw NOTHING.create();
                    return 1;
                }))
                .then(Commands.literal("page").executes(c -> {
                    Page.opens(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("follow").then(Commands.literal("offer").executes(c -> follow(c.getSource(), true))).then(Commands.literal("start").executes(c -> follow(c.getSource(), false)))
                        .then(Commands.literal("stop").executes(c -> {
                            Follow.Game game = Follow.game(c.getSource().getPlayerOrException());
                            if (game == null || !Follow.stops(game.kid)) throw NOTHING.create();
                            return 1;
                        })))
                .then(Commands.literal("trial").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    Kid kid = kid(p), leader = OldGoat.body(p);
                    Trial trial = leader == null ? null : Trial.of(leader.goat().floor);
                    if (trial == null || kid.goat() == null) throw NOTHING.create();
                    int[] tries = kid.goat().tries;
                    if (Attempt.starts(p, kid, leader, trial, k -> k == HopKind.PLAIN || tries[k.ordinal()] >= HopKind.CLEAN, k -> k == HopKind.PLAIN || tries[k.ordinal()] >= HopKind.CLEAN + 24, o -> says(c.getSource(), "Trial " + o)) instanceof Attempt a)
                        return says(c.getSource(), "It can't do " + a.missing + " of " + trial);
                    throw NOTHING.create();
                }))
                .then(Commands.literal("route").executes(c -> {
                    Follow.Game game = Follow.game(c.getSource().getPlayerOrException());
                    if (game == null) throw NOTHING.create();
                    return says(c.getSource(), "Route " + game.phase + " " + game.run.next + " of " + String.join(" ", game.route.stream().map(q -> q.getX() + "," + q.getY() + "," + q.getZ()).toList()));
                }))
                .then(Commands.literal("practise").then(Commands.argument("kind", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(HopKind.values()).map(k -> k.name().toLowerCase(Locale.ROOT)), b))
                        .then(Commands.argument("n", IntegerArgumentType.integer(1, 100)).executes(c -> {
                            GoatRecord g = kid(c.getSource().getPlayerOrException()).goat();
                            HopKind kind = HopKind.named(StringArgumentType.getString(c, "kind"));
                            if (kind == null) throw NOTHING.create();
                            for (int n = IntegerArgumentType.getInteger(c, "n"); n > 0; n--) kind.tries(g);
                            Fold.of(c.getSource().getServer()).setDirty();
                            return says(c.getSource(), "Tries of each kind: " + Arrays.toString(g.tries) + ", the last " + g.practised.size() + ": " + g.practised);
                        }))))
                .then(Commands.literal("colours").then(Commands.argument("a", IntegerArgumentType.integer(0, 0xFFFFFF)).then(Commands.argument("b", IntegerArgumentType.integer(0, 0xFFFFFF)).then(Commands.argument("c", IntegerArgumentType.integer(0, 0xFFFFFF)).executes(c -> {
                    Colours.set(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "a"), IntegerArgumentType.getInteger(c, "b"), IntegerArgumentType.getInteger(c, "c"));
                    return 1;
                })))))));
    }

    private static Kid kid(ServerPlayer p) throws CommandSyntaxException {
        Kid kid = GoatCommands.picked(p) instanceof Kid k ? k : Lick.nearest(p);
        if (kid == null) throw NO_GOAT.create();
        return kid;
    }

    private static int follow(CommandSourceStack source, boolean asks) throws CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        if (Follow.starts(p, kid(p), asks) == null) throw NOTHING.create();
        return 1;
    }

    private static int says(CommandSourceStack source, String what) {
        source.sendSuccess(() -> Component.literal(what), false);
        return 1;
    }
}
