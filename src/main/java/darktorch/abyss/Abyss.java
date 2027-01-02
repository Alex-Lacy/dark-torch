package darktorch.abyss;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Abyss: the dimension's chunk generator, the veil crossing between slabs, and the /darktorch abyss debug command.
 */
public final class Abyss {
    private Abyss() {}

    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, DarkTorchMod.id("abyss"));

    private static final DeferredRegister<MapCodec<? extends ChunkGenerator>> GENERATORS = DeferredRegister.create(Registries.CHUNK_GENERATOR, DarkTorchMod.MODID);

    private static final DeferredRegister<MapCodec<? extends net.minecraft.world.level.biome.BiomeSource>> BIOMES = DeferredRegister.create(Registries.BIOME_SOURCE, DarkTorchMod.MODID);

    static {
        GENERATORS.register("abyss", () -> AbyssGenerator.CODEC);
        BIOMES.register("abyss", () -> AbyssBiomes.CODEC);
        GENERATORS.register("paradise", () -> GardenGenerator.CODEC);
        BIOMES.register("paradise", () -> GardenGenerator.Lands.CODEC);
    }

    /** The Abyss never sends or simulates more than this many chunks round a player: the fog hides anything further. */
    public static final int VIEW_DISTANCE = 8;

    /** How far ahead of a veil the far side's chunks are loaded, and how wide. */
    public static final int PRELOAD = Slabs.VEIL_HALF + 80, PRELOAD_RADIUS = VIEW_DISTANCE + 1;
    /** So close to where a veil is crossed that the far side is made ready whichever way anyone is going. */
    private static final int AT_THE_VEIL = 24;

    public static void register(IEventBus modBus, IEventBus gameBus) {
        GENERATORS.register(modBus);
        BIOMES.register(modBus);
        AbyssEyes.register(modBus);
        darktorch.abyss.mob.ChokmahMobs.register(modBus);
        darktorch.abyss.mob.BinahMobs.register(modBus);
        darktorch.abyss.mob.ChesedMobs.register(modBus);
        darktorch.abyss.mob.GevurahMobs.register(modBus);
        darktorch.abyss.mob.GevurahFires.register(modBus);
        darktorch.abyss.mob.GevurahBeasts.register(modBus);
        darktorch.abyss.mob.ChesedBeasts.register(modBus);
        ChesedOil.TYPES.register(modBus);
        AshRunner.TYPES.register(modBus);
        Immured.TYPES.register(modBus);
        FindPart.TYPES.register(modBus);
        darktorch.abyss.mob.TiferetMobs.register(modBus);
        darktorch.abyss.mob.NetzachMobs.register(modBus);
        darktorch.abyss.kin.MalkuthMobs.register(modBus);
        darktorch.abyss.kin.MalkuthBeasts.register(modBus);
        darktorch.abyss.kin.UpperMobs.register(modBus);
        darktorch.abyss.kin.BeastMobs.register(modBus);
        darktorch.abyss.kin.QuietBeasts.register(modBus);
        darktorch.abyss.kin.ArchiveMobs.register(modBus);
        darktorch.abyss.mob.YesodMobs.register(modBus);
        darktorch.abyss.mob.Voices.init();
        AbyssSounds.init();
        Gevurah.EFFECTS.register(modBus);
        ChesedStorms.EFFECTS.register(modBus);
        Netzach.EFFECTS.register(modBus);
        Keepsakes.load();
        // Its type has to be on the list before entities are registered, server or client.
        java.util.Objects.requireNonNull(KeepsakeSeat.TYPE);
        AbyssBlocks.register(modBus);
        Tables.register(modBus);
        modBus.addListener(AbyssNet::payloads);
        gameBus.addListener(AbyssNet::login);
        darktorch.abyss.mob.FloorDamage.register(gameBus);
        gameBus.addListener(AbyssNet::respawn);
        gameBus.addListener(darktorch.abyss.mob.AbyssSpawner::helped);
        gameBus.addListener(AbyssRules::tick);
        gameBus.addListener(Tiferet::tick);
        gameBus.addListener(Daat::slows);
        gameBus.addListener(Daat::forget);
        gameBus.addListener(Netzach::tick);
        gameBus.addListener(Yesod::tick);
        gameBus.addListener(Hod::tick);
        gameBus.addListener(Hod::lands);
        Echoes.register(gameBus);
        gameBus.addListener(Malkuth::tick);
        gameBus.addListener(Malkuth::placed);
        gameBus.addListener(Yesod::held);
        gameBus.addListener(Lashes::hurt);
        gameBus.addListener(Yesod::placed);
        gameBus.addListener(Netzach::held);
        gameBus.addListener(Netzach::grows);
        gameBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, Netzach::taken);
        Bodies.register(modBus, gameBus);
        StarRules.register(modBus, gameBus);
        gameBus.addListener(Tiferet::broken);
        gameBus.addListener(Tiferet::opened);
        Grove.register(gameBus);
        DisputersHall.register(gameBus);
        Eden.register(modBus, gameBus);
        Faces.register(modBus);
        YourBook.register(modBus, gameBus);
        Paradise.register(modBus, gameBus);
        Hearsay.register(modBus, gameBus);
        Mire.register(gameBus);
        gameBus.addListener(Keepers::died);
        gameBus.addListener(Keepers::stopped);
        gameBus.addListener(Keepers::used);
        gameBus.addListener(Keepers::rocket);
        gameBus.addListener(Abyss::tick);
        gameBus.addListener(Abyss::commands);
        gameBus.addListener(GateBlock::use);
        gameBus.addListener(ChesedStorms::mercy);
        gameBus.addListener(ChesedStorms::opened);
        gameBus.addListener(BoltArrowItem::landed);
        gameBus.addListener(ChesedStorms::exploded);
        gameBus.addListener(Gevurah::exploded);
        gameBus.addListener(Gevurah::hit);
        gameBus.addListener(Gevurah::burnt);
        gameBus.addListener(Gevurah::died);
        gameBus.addListener(Gevurah::drops);
        gameBus.addListener(Gevurah::experience);
        gameBus.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> Graves.died(e.getEntity()));
        TheLost.register(gameBus);
        gameBus.addListener((net.neoforged.neoforge.event.level.ChunkEvent.Load e) -> {
            if (e.getLevel() instanceof ServerLevel level && level.dimension() == LEVEL) Graves.loaded(level, e.getChunk().getPos());
        });
        gameBus.addListener(Abyss::noBreaking);
        gameBus.addListener(Abyss::noPlacing);
        gameBus.addListener((net.neoforged.neoforge.event.server.ServerAboutToStartEvent e) -> AbyssBiomes.seed(e.getServer().getWorldGenSettings().options().seed()));
        gameBus.addListener(Abyss::levelLoad);
        gameBus.addListener(Abyss::levelUnload);
    }

    private static void levelLoad(net.neoforged.neoforge.event.level.LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == LEVEL) {
            capView(level);
            Yesod.load(level);
        }
    }

    private static void levelUnload(net.neoforged.neoforge.event.level.LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level && level.dimension() == LEVEL) {
            AbyssLight.forget(level);
            if (level instanceof ServerLevel s) {
                ChesedStorms.clear(s);
                Netzach.clear();
                Yesod.clear();
                SecondTrail.clear();
                KeterGames.clear();
                StarRules.clear();
                Malkuth.clear();
            }
        }
    }

    /** Called on load and each second, in case the server's own view distance is changed while it runs. */
    private static void capView(ServerLevel level) {
        var server = level.getServer();
        int view = Math.min(VIEW_DISTANCE, server.getPlayerList().getViewDistance());
        int sim = Math.min(VIEW_DISTANCE, server.getPlayerList().getSimulationDistance());
        level.getChunkSource().setViewDistance(view);
        level.getChunkSource().setSimulationDistance(sim);
    }

    // ---- The core of the veil: nothing built or broken there ----

    private static boolean inCore(net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos) {
        if (!(level instanceof Level l) || l.dimension() != LEVEL) return false;
        int slab = Slabs.slabAt(pos.getX(), pos.getZ());
        return slab >= 0 && Slabs.inCore(slab, pos.getY() + 0.5);
    }

    private static void noBreaking(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (inCore(event.getLevel(), event.getPos())) event.setCanceled(true);
    }

    private static void noPlacing(net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent event) {
        if (inCore(event.getLevel(), event.getPos())) event.setCanceled(true);
    }

    // ---- The veil ----

    /** Same speed, same facing: only the position moves. */
    private static final Set<Relative> KEEP = EnumSet.of(Relative.DELTA_X, Relative.DELTA_Y, Relative.DELTA_Z, Relative.Y_ROT, Relative.X_ROT);

    private static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != LEVEL) return;
        boolean preload = level.getGameTime() % 20 == 0;
        if (preload) capView(level);
        List<Entity> crossing = new ArrayList<>();
        List<Entity> lost = new ArrayList<>(), dropping = new ArrayList<>(), climbed = new ArrayList<>();
        for (Entity e : level.getAllEntities()) {
            // Arrows and other projectiles vanish in the whiteout instead of hanging at the seam.
            if (e instanceof net.minecraft.world.entity.projectile.Projectile) {
                int s = Slabs.slabAt((long) Math.floor(e.getX()), (long) Math.floor(e.getZ()));
                if (s >= 0 && Slabs.inCore(s, e.getY())) lost.add(e);
                // A pearl goes out before it gets far in Da'at.
                if (s == AbyssMap.DAAT && e instanceof net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl pearl && pearl.getOwner() != null && pearl.distanceTo(pearl.getOwner()) > 32) lost.add(e);
                continue;
            }
            if (e.isPassenger() || !(e instanceof Player || e instanceof ItemEntity || e.hasControllingPassenger() || hasPlayerPassenger(e))) continue;
            int slab = Slabs.slabAt((long) Math.floor(e.getX()), (long) Math.floor(e.getZ()));
            if (slab < 0) continue;
            double y = e.getY();
            if (slab == AbyssMap.YESOD && Wells.takes(level, e)) {
                dropping.add(e);
                continue;
            }
            if (e instanceof ServerPlayer p && Malkuth.climbing(p, slab)) {
                if (Malkuth.inTheDark(slab, y)) climbed.add(e);
                else if (preload && Malkuth.inTheDark(slab, y + 90)) Wells.expect(level, p);
            }
            // Down a void hole: under the world it stays, and the void has it, not the floor below.
            if (e.entityTags().contains(darktorch.fight.VoidHoleBlock.FELL)) {
                if (y < level.getMinY()) continue;
                e.removeTag(darktorch.fight.VoidHoleBlock.FELL);
            }
            if (Slabs.crossesDown(slab, y) || Slabs.crossesUp(slab, y)) crossing.add(e);
            else if (preload && e instanceof Player) {
                // Approaching a veil: have the far side ready before we get there. Someone flying level near one isn't on the way through it, and
                // making a second floor all along their way leaves the one they're on behind.
                double rise = e.getKnownMovement().y, down = y - Slabs.downAt(slab), up = Slabs.UP_AT - y;
                if ((down < PRELOAD && (rise < -0.05 || down < AT_THE_VEIL) || slab == AbyssMap.MALKUTH - 1 && e.getDeltaMovement().y < 0) && slab < Slabs.COUNT - 1) ticket(level, e, AbyssMap.below(slab));
                else if (up < PRELOAD && (rise > 0.05 || up < AT_THE_VEIL) && slab > 0) ticket(level, e, AbyssMap.above(slab));
            }
        }
        for (Entity e : crossing) cross(level, e);
        for (Entity e : dropping) Wells.down(level, e);
        for (Entity e : climbed) if (e.level() == level && Wells.up(level, e)) {
            ((ServerPlayer) e).addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 50, 0, false, false, false));
            ascended(e, AbyssMap.FALL);
        }
        for (Entity e : lost) {
            if (e instanceof ItemEntity item) darktorch.relic.RelicRegister.vanished(item);
            e.discard();
        }
    }

    private static boolean hasPlayerPassenger(Entity e) {
        if (!e.isVehicle()) return false;
        for (Entity p : e.getIndirectPassengers()) if (p instanceof Player) return true;
        return false;
    }

    static void ticket(ServerLevel level, Entity e, int toSlab) {
        long vx = Slabs.virtualX((long) Math.floor(e.getX())), vz = Slabs.virtualZ((long) Math.floor(e.getZ()));
        double[] hall = Hod.landing(level, e, toSlab);
        if (hall != null) {
            vx = (long) hall[0];
            vz = (long) hall[1];
        }
        ChunkPos at = new ChunkPos((int) (Slabs.realX(toSlab, vx) >> 4), (int) (Slabs.realZ(toSlab, vz) >> 4));
        level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, at, e instanceof Player || hasPlayerPassenger(e) ? PRELOAD_RADIUS : 2);
    }

    /** Moved out past the trunk that stands over a Well, if it would be inside that, or on it. */
    private static Vec3 clear(ServerLevel level, Vec3 at) {
        AbyssMap map = AbyssLight.map(level);
        if (map == null || Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z)) != AbyssMap.YESOD) return at;
        Vec3 v = Slabs.virtual(at);
        Hearts.Heart h = map.hearts.at((long) Math.floor(v.x / Hearts.CELL), (long) Math.floor(v.z / Hearts.CELL));
        double dx = v.x - Math.floor(h.x()), dz = v.z - Math.floor(h.z()), d = AbyssMap.hypot(dx, dz);
        if (d > YesodLand.CLEAR) return at;
        double out = YesodLand.CLEAR - d;
        return d < 0.5 ? at.add(out, 0, 0) : at.add(dx / d * out, 0, dz / d * out);
    }

    /** Moves an entity (with whatever rides it) through the veil to the next slab down or up. */
    public static void cross(ServerLevel level, Entity e) {
        long fx = (long) Math.floor(e.getX()), fz = (long) Math.floor(e.getZ());
        int slab = Slabs.slabAt(fx, fz);
        int to = Slabs.crossesDown(slab, e.getY()) ? AbyssMap.below(slab) : AbyssMap.above(slab);
        // Da'at isn't fallen into or out of: the sea has a bed, and the Deep has a floor.
        if (slab == AbyssMap.CHESED && to < slab) {
            if (Daat.rise(level, e)) ascended(e, slab);
            return;
        }
        if (slab == AbyssMap.DAAT && to > slab) {
            Daat.through(level, e);
            return;
        }
        if (slab == AbyssMap.DAAT || slab == AbyssMap.BINAH && to > slab) {
            Daat.Landing far = Daat.across(level, e.position());
            if (far == null) return;
            Daat.putDown(level, java.util.List.of(e), far);
            // Up out of Da'at through its veil (the Ferryman's crossing takes his fare instead of a heart, and leaves the same blank).
            if (slab == AbyssMap.DAAT) ascended(e, slab);
            return;
        }
        if (slab == AbyssMap.FALL && to < slab) {
            if (Wells.up(level, e)) ascended(e, slab);
            return;
        }
        // There's nothing under Yesod but the top of it again. The way down is the wells.
        if (slab == AbyssMap.YESOD && to > slab || to >= AbyssMap.FLOORS) {
            ticket(level, e, slab);
            e.teleport(new TeleportTransition(level, clear(level, e.position().add(0, Slabs.period(slab), 0)), Vec3.ZERO, 0, 0, KEEP, TeleportTransition.DO_NOTHING));
            if (slab != AbyssMap.YESOD) AbyssRules.turnedBack(e);
            else {
                if (e instanceof ServerPlayer p) p.sendSystemMessage(Component.translatable("message.darktorch.abyss.round_again"), true);
                if (darktorch.ModConfigs.YESOD_LOOP_PRICE.get()) AbyssRules.roundAgain(e);
            }
            return;
        }
        double dy = to > slab ? Slabs.period(slab) : -Slabs.period(to);
        double dx = (Slabs.cellX(to) - Slabs.cellX(slab)) * (double) Slabs.SPACING, dz = (Slabs.cellZ(to) - Slabs.cellZ(slab)) * (double) Slabs.SPACING;
        Vec3 dest = new Vec3(e.getX() + dx, e.getY() + dy, e.getZ() + dz);
        ticket(level, e, to);
        double[] hall = Hod.landing(level, e, to);
        if (hall != null) dest = new Vec3(Slabs.realX(to, 0) + hall[0], dest.y, Slabs.realZ(to, 0) + hall[1]);
        if (to == AbyssMap.HOD && to > slab) Hod.falling(e);
        e.teleport(new TeleportTransition(level, dest, Vec3.ZERO, 0, 0, KEEP, TeleportTransition.DO_NOTHING));
        if (to < slab) ascended(e, slab);
    }

    /** Charges whoever came up through a veil, riding or ridden, the price of the floor they left. */
    private static void ascended(Entity e, int from) {
        if (e instanceof ServerPlayer p) AbyssRules.ascended(p, from);
        for (Entity r : e.getIndirectPassengers()) if (r instanceof ServerPlayer p) AbyssRules.ascended(p, from);
    }

    // ---- /darktorch abyss ----

    private static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("abyss")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("enter").executes(c -> arrive(c.getSource()))
                        .then(Commands.argument("slab", IntegerArgumentType.integer(0, Slabs.COUNT - 1)).executes(c -> enter(c.getSource(), IntegerArgumentType.getInteger(c, "slab")))))
                .then(Commands.literal("veil").executes(c -> veil(c.getSource(), 0))
                        .then(Commands.argument("slab", IntegerArgumentType.integer(0, Slabs.COUNT - 2)).executes(c -> veil(c.getSource(), IntegerArgumentType.getInteger(c, "slab")))))
                .then(Commands.literal("goto").then(Commands.argument("place", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.stream.Stream.concat(AbyssPlaces.names().stream(), darktorch.fight.Lairs.all().stream().map(darktorch.fight.Lairs.Lair::name)).distinct(), b))
                        .executes(c -> go(c.getSource(), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "place")))))
                .then(Commands.literal("paradise").executes(c -> {
                    Paradise.visit(c.getSource().getPlayerOrException());
                    return 1;
                }).then(Commands.literal("open").executes(c -> {
                    Paradise.open(c.getSource().getPlayerOrException());
                    return 1;
                })))
                .then(Commands.literal("ruins").then(Commands.argument("seed", IntegerArgumentType.integer(0)).executes(c -> FindsGallery.ruins(c.getSource(), IntegerArgumentType.getInteger(c, "seed")))))
                .then(Commands.literal("gallery").then(Commands.argument("floor", com.mojang.brigadier.arguments.StringArgumentType.word()).then(Commands.argument("look", IntegerArgumentType.integer(0, 3))
                        .executes(c -> FindsGallery.show(c.getSource(), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "floor"), IntegerArgumentType.getInteger(c, "look"))))))
                .then(Commands.literal("moon").then(Commands.argument("phase", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(0, 7.999)).executes(c -> Yesod.moon(c.getSource(), com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c, "phase")))))
                .then(Commands.literal("star").then(Commands.argument("stage", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(c -> StarRules.command(c.getSource(), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "stage")))))
                // For trying it out: hangs whatever is typed here, near, middle or far, for whoever typed it. It keeps nothing, and shows nobody's lines.
                .then(Commands.literal("hearsay").then(Commands.argument("band", IntegerArgumentType.integer(0, 2)).then(Commands.argument("line", com.mojang.brigadier.arguments.StringArgumentType.greedyString()).executes(c -> {
                    int band = IntegerArgumentType.getInteger(c, "band");
                    Hearsay.hangs(c.getSource().getPlayerOrException(), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "line"), band == 0 ? 0 : band == 1 ? 0.99 : HearsayRules.NEAR.chance() + 0.01);
                    return 1;
                }))))
                .then(Commands.literal("lashes").then(Commands.argument("taken", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, Lashes.ALL)).executes(c -> Lashes.set(c.getSource(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "taken")))))
                .then(Commands.literal("trail").executes(c -> SecondTrail.look(c.getSource().getLevel(), c.getSource().getPlayerOrException())))
                .then(Commands.literal("play").executes(c -> KeterGames.look(c.getSource().getLevel(), c.getSource().getPlayerOrException())))
                .then(Commands.literal("mire").executes(c -> Mire.back(c.getSource().getLevel(), c.getSource().getPosition()) ? 1 : 0))
                .then(Commands.literal("disputers").executes(c -> DisputersHall.back(c.getSource().getLevel(), c.getSource().getPosition()) ? 1 : 0))
                .then(Commands.literal("overstay").then(Commands.argument("bells", IntegerArgumentType.integer(0, 3)).executes(c -> Keepers.overstay(c.getSource().getLevel(), c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "bells")) ? 1 : 0)))
                .then(Commands.literal("leave").executes(c -> {
                    AbyssRules.leave(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("where").executes(c -> where(c.getSource())))));
    }

    private static int arrive(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if (AbyssRules.enter(source.getPlayerOrException())) return 1;
        source.sendFailure(Component.literal("The Abyss dimension isn't loaded."));
        return 0;
    }

    private static int enter(CommandSourceStack source, int slab) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel abyss = source.getServer().getLevel(LEVEL);
        if (abyss == null) {
            source.sendFailure(Component.literal("The Abyss dimension isn't loaded."));
            return 0;
        }
        // Near the top of the slab, over virtual 0 0, so there's a long fall ahead.
        Vec3 dest = new Vec3(Slabs.realX(slab, 0) + 0.5, Slabs.LAND_MAX_Y + 40, Slabs.realZ(slab, 0) + 0.5);
        player.teleport(new TeleportTransition(abyss, dest, Vec3.ZERO, player.getYRot(), player.getXRot(), TeleportTransition.DO_NOTHING));
        source.sendSuccess(() -> Component.literal("Entered the Abyss, slab " + slab + "."), false);
        return 1;
    }

    /** Puts you just above the cloud at the bottom of a slab (below the lowest island), over the slab's centre, to fall, fly or hover through. */
    private static int veil(CommandSourceStack source, int slab) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel abyss = source.getServer().getLevel(LEVEL);
        if (abyss == null) {
            source.sendFailure(Component.literal("The Abyss dimension isn't loaded."));
            return 0;
        }
        double y = Slabs.downAt(slab) + Slabs.VEIL_HALF + 14;
        Vec3 dest = new Vec3(Slabs.realX(slab, 0) + 0.5, y, Slabs.realZ(slab, 0) + 0.5);
        player.teleport(new TeleportTransition(abyss, dest, Vec3.ZERO, player.getYRot(), 30f, TeleportTransition.DO_NOTHING));
        source.sendSuccess(() -> Component.literal("Above the veil at the bottom of slab " + slab + ". The cloud starts 14 blocks down, the whiteout "
                + (Slabs.RAMP + 14) + ", and you cross " + (Slabs.VEIL_HALF + 14) + " blocks down."), false);
        return 1;
    }

    private static int go(CommandSourceStack source, String place) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if (place.startsWith("paradise_")) return Paradise.go(source, player, place);
        ServerLevel abyss = source.getServer().getLevel(LEVEL);
        AbyssPlaces.Place at = abyss == null ? null : AbyssPlaces.find(AbyssLight.map(abyss), abyss.getGameTime(), place, player.level() == abyss ? player.position() : Vec3.ZERO);
        if (at == null && abyss != null) at = lair(abyss, place, player.level() == abyss ? player.position() : Vec3.ZERO);
        if (at == null) {
            source.sendFailure(Component.literal("Nothing called " + place + ". Try one of: " + String.join(", ", AbyssPlaces.names())));
            return 0;
        }
        player.teleport(new TeleportTransition(abyss, at.stand(), Vec3.ZERO, at.yaw(), at.pitch(), TeleportTransition.DO_NOTHING));
        // Whoever can fly is flying, or they'd have dropped out of sight of it before the land had loaded. Da'at's isn't even solid.
        if (player.isCreative()) {
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
        } else if (!player.isSpectator()) player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 600));
        Vec3 middle = at.middle();
        source.sendSuccess(() -> Component.literal(String.format("The nearest %s: %.0f %.0f %.0f.", place, middle.x, middle.y, middle.z)), false);
        return 1;
    }

    /** Where to stand for the nearest lair of a boss that has islands or buildings of its own, or null. */
    private static AbyssPlaces.@org.jspecify.annotations.Nullable Place lair(ServerLevel abyss, String boss, Vec3 from) {
        for (darktorch.fight.Lairs.Lair l : darktorch.fight.Lairs.all()) {
            if (!l.name().equals(boss)) continue;
            boolean here = Slabs.slabAt((long) Math.floor(from.x), (long) Math.floor(from.z)) == l.slab();
            Vec3 v = here ? from : Vec3.ZERO.add(Slabs.realX(l.slab(), 0), 0, Slabs.realZ(l.slab(), 0));
            for (double within = 300; within <= 4800; within *= 2) {
                List<AbyssMap.Island> its = new java.util.ArrayList<>(darktorch.fight.Lairs.about(AbyssLight.map(abyss), l.slab(), v, within, Slabs.HEIGHT));
                its.removeIf(i -> !l.has(i));
                its.sort(java.util.Comparator.comparingDouble(i -> v.distanceToSqr(i.x(), i.y(), i.z())));
                for (AbyssMap.Island i : its) {
                    Vec3 at = l.place().at(abyss, i);
                    if (at != null) return new AbyssPlaces.Place(at, at.add(0, 2, 12), 180, 5);
                }
            }
        }
        return null;
    }

    private static int where(CommandSourceStack source) {
        Vec3 p = source.getPosition();
        long x = (long) Math.floor(p.x), z = (long) Math.floor(p.z);
        int slab = Slabs.slabAt(x, z);
        String text = slab < 0 ? "Off the slab grid."
                : String.format("Slab %d of %d. Real %d %.1f %d, virtual %d %.1f %d, depth %d, %.0f blocks from a crossing, cloud %.0f%%. Crossing down below y %d, up above y %d.",
                        slab, Slabs.COUNT, x, p.y, z, Slabs.virtualX(x), p.y, Slabs.virtualZ(z), Slabs.depth(slab, p.y), Slabs.fromSeam(slab, p.y),
                        Slabs.cloud(slab, p.y) * 100, Slabs.downAt(slab), Slabs.UP_AT);
        source.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
