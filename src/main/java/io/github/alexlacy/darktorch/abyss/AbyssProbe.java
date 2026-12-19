package io.github.alexlacy.darktorch.abyss;

import io.github.alexlacy.darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

/**
 * The prototype's measurements, run only on a dedicated server started with -Ddarktorch.abyssprobe=true (the CI
 * server job on the prototype branch): generation time against the Nether and the Overworld, memory for the
 * chunks a player keeps at render distance 12 and 32, whether a trunk lines up across a veil, and items
 * crossing a veil both ways. Logs "ABYSS ..." lines, then "ABYSS probe done" or "ABYSS probe failed".
 */
public final class AbyssProbe {
    private AbyssProbe() {}

    static final boolean ON = Boolean.getBoolean("darktorch.abyssprobe");
    private static final Logger LOG = DarkTorchMod.LOGGER;

    public static void register(IEventBus gameBus) {
        if (!ON) return;
        gameBus.addListener(AbyssProbe::started);
        gameBus.addListener(AbyssProbe::tick);
    }

    private static ItemEntity falling, rising;
    private static ChunkPos c0, c1;
    private static int wait = -1;
    private static final long VX = 1234, VZ = -567;

    private static void started(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        ServerLevel abyss = server.getLevel(Abyss.LEVEL);
        if (abyss == null) {
            LOG.error("ABYSS probe failed: the dimension isn't loaded");
            return;
        }
        // Items through the veil: one falling out of slab 0's bottom, one thrown up out of slab 1's top.
        double x0 = Slabs.realX(0, VX) + 0.5, z0 = Slabs.realZ(0, VZ) + 0.5, x1 = Slabs.realX(1, VX) + 0.5, z1 = Slabs.realZ(1, VZ) + 0.5;
        c0 = new ChunkPos((int) Math.floor(x0) >> 4, (int) Math.floor(z0) >> 4);
        c1 = new ChunkPos((int) Math.floor(x1) >> 4, (int) Math.floor(z1) >> 4);
        abyss.setChunkForced(c0.x(), c0.z(), true);
        abyss.setChunkForced(c1.x(), c1.z(), true);
        abyss.getChunk(c0.x(), c0.z());
        abyss.getChunk(c1.x(), c1.z());
        ready = 400;
    }

    private static int ready = -1;

    private static void tick(ServerTickEvent.Post event) {
        ServerLevel level = event.getServer().getLevel(Abyss.LEVEL);
        if (ready >= 0) {
            // Wait until both ends are simulated (entities only move in entity-ticking chunks).
            boolean on = level.isPositionEntityTicking(c0.getMiddleBlockPosition(0)) && level.isPositionEntityTicking(c1.getMiddleBlockPosition(0));
            if (!on && --ready > 0) return;
            LOG.info("ABYSS both ends entity-ticking: {} ({} ticks)", on, 400 - ready);
            ready = -1;
            spawnItems(level);
            return;
        }
        if (wait < 0 || --wait > 0) return;
        wait = -1;
        ServerLevel abyss = event.getServer().getLevel(Abyss.LEVEL);
        List<String> problems = new ArrayList<>();
        int slabF = Slabs.slabAt((long) Math.floor(falling.getX()), (long) Math.floor(falling.getZ()));
        LOG.info("ABYSS falling item: slab {}, virtual {} {}, y {}, moving {}", slabF, Slabs.virtualX((long) Math.floor(falling.getX())),
                Slabs.virtualZ((long) Math.floor(falling.getZ())), falling.getY(), falling.getDeltaMovement().y);
        if (falling.isRemoved() || slabF != 1) problems.add("the falling item isn't in slab 1");
        if (Math.abs(Slabs.virtualX((long) Math.floor(falling.getX())) - VX) > 1 || Math.abs(Slabs.virtualZ((long) Math.floor(falling.getZ())) - VZ) > 1)
            problems.add("the falling item lost its virtual x and z");
        if (falling.getY() <= Slabs.LAND_MAX_Y) problems.add("the falling item didn't come out at the top of slab 1");
        if (falling.getDeltaMovement().y > -1.5) problems.add("the falling item lost its speed");
        int slabR = Slabs.slabAt((long) Math.floor(rising.getX()), (long) Math.floor(rising.getZ()));
        LOG.info("ABYSS rising item: slab {}, y {}, moving {}", slabR, rising.getY(), rising.getDeltaMovement().y);
        if (rising.isRemoved() || slabR != 0) problems.add("the rising item isn't back in slab 0");
        if (rising.getY() >= Slabs.LAND_MIN_Y || rising.getDeltaMovement().y < 1.5) problems.add("the rising item didn't come out of slab 0's bottom still rising");
        falling.discard();
        rising.discard();
        abyss.setChunkForced(c0.x(), c0.z(), false);
        abyss.setChunkForced(c1.x(), c1.z(), false);
        if (problems.isEmpty()) LOG.info("ABYSS items cross the veil both ways");
        else LOG.error("ABYSS veil problems: {}", String.join("; ", problems));
        // Then the heavy measurements, once the veil check is safely in.
        try {
            measure(event.getServer(), abyss);
        } catch (RuntimeException e) {
            LOG.error("ABYSS measurement threw", e);
        }
        if (problems.isEmpty()) LOG.info("ABYSS probe done");
        else LOG.error("ABYSS probe failed: {}", String.join("; ", problems));
    }

    private static void spawnItems(ServerLevel abyss) {
        double x0 = Slabs.realX(0, VX) + 0.5, z0 = Slabs.realZ(0, VZ) + 0.5, x1 = Slabs.realX(1, VX) + 0.5, z1 = Slabs.realZ(1, VZ) + 0.5;
        falling = new ItemEntity(abyss, x0, Slabs.DOWN_AT + 1.5, z0, new ItemStack(Items.STONE));
        falling.setDeltaMovement(0, -2.5, 0);
        falling.setNeverPickUp();
        abyss.addFreshEntity(falling);
        rising = new ItemEntity(abyss, x1, Slabs.UP_AT - 1.5, z1, new ItemStack(Items.DIRT));
        rising.setDeltaMovement(0, 2.5, 0);
        rising.setNoGravity(true);
        rising.setNeverPickUp();
        abyss.addFreshEntity(rising);
        wait = 10;
        LOG.info("ABYSS items set off through the veil");
    }

    private static void measure(MinecraftServer server, ServerLevel abyss) {
        LOG.info("ABYSS overworld generator: {}", server.overworld().getChunkSource().getGenerator().getClass().getSimpleName());
        LOG.info("ABYSS gen 64 abyss chunks: {} ms", genMillis(abyss, 4000, 4000, 8));
        LOG.info("ABYSS gen 64 abyss chunks (warm): {} ms", genMillis(abyss, 4100, 4100, 8));
        ServerLevel nether = server.getLevel(Level.NETHER);
        if (nether != null) LOG.info("ABYSS gen 64 nether chunks: {} ms", genMillis(nether, 6000, 6000, 8));
        LOG.info("ABYSS gen 64 overworld chunks: {} ms", genMillis(server.overworld(), 9000, 9000, 8));
        LOG.info("ABYSS gen 64 overworld chunks (warm): {} ms", genMillis(server.overworld(), 9100, 9100, 8));

        // A trunk across the veil: a trunk column at the bottom of slab 0, and the same virtual column at the top of slab 1.
        String trunk;
        long[] t = AbyssGenerator.firstTrunk(abyss.getSeed());
        if (t == null) trunk = "no trunk in the cells searched";
        else {
            StringBuilder sb = new StringBuilder("trunk at virtual " + t[0] + " " + t[1] + ":");
            for (int slab = 0; slab < 3; slab++) {
                long x = Slabs.realX(slab, t[0]), z = Slabs.realZ(slab, t[1]);
                var chunk = abyss.getChunk((int) (x >> 4), (int) (z >> 4));
                for (int y : new int[] {Slabs.MAX_Y - 1, Slabs.UP_AT, Slabs.DOWN_AT, Slabs.MIN_Y + 1})
                    sb.append(" slab ").append(slab).append(" y ").append(y).append(' ')
                            .append(chunk.getBlockState(new BlockPos((int) x, y, (int) z)).is(Blocks.POLISHED_BASALT) ? "trunk" : "MISSING");
            }
            trunk = sb.toString();
        }
        LOG.info("ABYSS {}", trunk);

        // Memory for the chunks a player keeps at render distance 12 and 32 (25 x 25 and 65 x 65).
        Runtime rt = Runtime.getRuntime();
        LOG.info("ABYSS max heap {} MB", rt.maxMemory() >> 20);
        chunkMemory(abyss, "abyss", 12, 20000);
        chunkMemory(server.overworld(), "overworld", 12, 30000);
        chunkMemory(abyss, "abyss", 32, 24000);
    }

    private static void chunkMemory(ServerLevel level, String name, int radius, int origin) {
        Runtime rt = Runtime.getRuntime();
        int n = (2 * radius + 1) * (2 * radius + 1);
        long before = used(rt);
        long t = System.nanoTime();
        List<Object> keep = new ArrayList<>(n);
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) keep.add(level.getChunk(origin + x, origin + z));
            long spent = (System.nanoTime() - t) / 1_000_000;
            if ((x + radius) % 8 == 7) LOG.info("ABYSS ... {} radius {}: {} chunks after {} ms", name, radius, keep.size(), spent);
            if (spent > 150_000) {
                LOG.info("ABYSS {} radius {}: stopped early, out of time after {} chunks", name, radius, keep.size());
                break;
            }
            if (rt.maxMemory() - (rt.totalMemory() - rt.freeMemory()) < 512L << 20 && rt.maxMemory() - used(rt) < 256L << 20) {
                LOG.info("ABYSS {} radius {}: stopped early, heap nearly full after {} chunks", name, radius, keep.size());
                break;
            }
        }
        long ms = (System.nanoTime() - t) / 1_000_000;
        long after = used(rt);
        LOG.info("ABYSS {} radius {}: {} chunks in {} ms, heap grew {} MB ({} KB a chunk)", name, radius, keep.size(), ms, (after - before) >> 20,
                ((after - before) >> 10) / Math.max(1, keep.size()));
        keep.clear();
    }

    private static long genMillis(ServerLevel level, int cx0, int cz0, int side) {
        long t = System.nanoTime();
        for (int x = 0; x < side; x++) for (int z = 0; z < side; z++) level.getChunk(cx0 + x, cz0 + z);
        return (System.nanoTime() - t) / 1_000_000;
    }

    private static long used(Runtime rt) {
        for (int i = 0; i < 3; i++) System.gc();
        return rt.totalMemory() - rt.freeMemory();
    }
}
