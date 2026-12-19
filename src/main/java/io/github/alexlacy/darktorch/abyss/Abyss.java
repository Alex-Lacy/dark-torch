package io.github.alexlacy.darktorch.abyss;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.serialization.MapCodec;
import io.github.alexlacy.darktorch.DarkTorchMod;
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
 * The Abyss prototype: the dimension's chunk generator, the veil crossing between slabs, and the /darktorch abyss
 * debug command. Not for release.
 */
public final class Abyss {
    private Abyss() {}

    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, DarkTorchMod.id("abyss"));

    private static final DeferredRegister<MapCodec<? extends ChunkGenerator>> GENERATORS = DeferredRegister.create(Registries.CHUNK_GENERATOR, DarkTorchMod.MODID);

    static {
        GENERATORS.register("abyss", () -> AbyssGenerator.CODEC);
    }

    /** How far ahead of a veil the far side's chunks are loaded, and how wide. */
    public static final int PRELOAD = 256, PRELOAD_RADIUS = 4;

    public static void register(IEventBus modBus, IEventBus gameBus) {
        GENERATORS.register(modBus);
        AbyssProbe.register(gameBus);
        gameBus.addListener(Abyss::tick);
        gameBus.addListener(Abyss::commands);
    }

    // ---- The veil ----

    /** Same speed, same facing: only the position moves. */
    private static final Set<Relative> KEEP = EnumSet.of(Relative.DELTA_X, Relative.DELTA_Y, Relative.DELTA_Z, Relative.Y_ROT, Relative.X_ROT);

    private static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != LEVEL) return;
        boolean preload = level.getGameTime() % 20 == 0;
        List<Entity> crossing = new ArrayList<>();
        for (Entity e : level.getAllEntities()) {
            if (e.isPassenger() || !(e instanceof Player || e instanceof ItemEntity || e.hasControllingPassenger() || hasPlayerPassenger(e))) continue;
            int slab = Slabs.slabAt((long) Math.floor(e.getX()), (long) Math.floor(e.getZ()));
            if (slab < 0) continue;
            double y = e.getY();
            if (Slabs.crossesDown(slab, y) || Slabs.crossesUp(slab, y)) crossing.add(e);
            else if (preload && e instanceof Player) {
                // Approaching a veil: have the far side ready before we get there.
                if (y < Slabs.DOWN_AT + PRELOAD && slab < Slabs.COUNT - 1) ticket(level, e, slab + 1);
                else if (y > Slabs.UP_AT - PRELOAD && slab > 0) ticket(level, e, slab - 1);
            }
        }
        for (Entity e : crossing) cross(level, e);
    }

    private static boolean hasPlayerPassenger(Entity e) {
        for (Entity p : e.getIndirectPassengers()) if (p instanceof Player) return true;
        return false;
    }

    private static void ticket(ServerLevel level, Entity e, int toSlab) {
        long vx = Slabs.virtualX((long) Math.floor(e.getX())), vz = Slabs.virtualZ((long) Math.floor(e.getZ()));
        ChunkPos at = new ChunkPos((int) (Slabs.realX(toSlab, vx) >> 4), (int) (Slabs.realZ(toSlab, vz) >> 4));
        level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, at, PRELOAD_RADIUS);
    }

    /** Moves an entity (with whatever rides it) through the veil to the next slab down or up. */
    public static void cross(ServerLevel level, Entity e) {
        long fx = (long) Math.floor(e.getX()), fz = (long) Math.floor(e.getZ());
        int slab = Slabs.slabAt(fx, fz);
        int to = Slabs.crossesDown(slab, e.getY()) ? slab + 1 : slab - 1;
        double dy = (to > slab ? 1 : -1) * Slabs.PERIOD;
        double dx = (Slabs.cellX(to) - Slabs.cellX(slab)) * (double) Slabs.SPACING, dz = (Slabs.cellZ(to) - Slabs.cellZ(slab)) * (double) Slabs.SPACING;
        Vec3 dest = new Vec3(e.getX() + dx, e.getY() + dy, e.getZ() + dz);
        ticket(level, e, to);
        e.teleport(new TeleportTransition(level, dest, Vec3.ZERO, 0, 0, KEEP, TeleportTransition.DO_NOTHING));
        if (e instanceof ServerPlayer p) DarkTorchMod.LOGGER.debug("Abyss: {} crossed from slab {} to {}", p.getName().getString(), slab, to);
    }

    // ---- /darktorch abyss ----

    private static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("abyss")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("enter").executes(c -> enter(c.getSource(), 0))
                        .then(Commands.argument("slab", IntegerArgumentType.integer(0, Slabs.COUNT - 1)).executes(c -> enter(c.getSource(), IntegerArgumentType.getInteger(c, "slab")))))
                .then(Commands.literal("where").executes(c -> where(c.getSource())))));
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

    private static int where(CommandSourceStack source) {
        Vec3 p = source.getPosition();
        long x = (long) Math.floor(p.x), z = (long) Math.floor(p.z);
        int slab = Slabs.slabAt(x, z);
        String text = slab < 0 ? "Off the slab grid."
                : String.format("Slab %d of %d. Real %d %.1f %d, virtual %d %.1f %d, depth %d. Crossing down below y %d, up above y %d.",
                        slab, Slabs.COUNT, x, p.y, z, Slabs.virtualX(x), p.y, Slabs.virtualZ(z), Slabs.depth(slab, p.y), Slabs.DOWN_AT, Slabs.UP_AT);
        source.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
