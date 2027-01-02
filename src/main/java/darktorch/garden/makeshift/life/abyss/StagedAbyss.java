package darktorch.garden.makeshift.life.abyss;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import java.io.Reader;
import java.util.List;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Abyss itself, for tests: a test server has no dimensions of its own, so this makes the real one from its own data file, with its own
 * generator. The server isn't told of it, since other tests count on there being none, so whoever uses it ticks it.
 */
final class StagedAbyss {
    private StagedAbyss() {}

    /** Chunks round a player that are made. The full distance would make many hundreds for each floor. */
    private static final int WIDE = 3;

    private static @Nullable ServerLevel level;

    static ServerLevel of(GameTestHelper h) {
        if (level != null) return level;
        MinecraftServer server = h.getLevel().getServer();
        try (Reader file = server.getResourceManager().openAsReader(DarkTorchMod.id("dimension/abyss.json"))) {
            LevelStem stem = LevelStem.CODEC.parse(server.registryAccess().createSerializationContext(JsonOps.INSTANCE), JsonParser.parseReader(file)).getOrThrow();
            var kept = MinecraftServer.class.getDeclaredField("storageSource");
            kept.setAccessible(true);
            ServerLevel made = new ServerLevel(server, Util.backgroundExecutor(), (LevelStorageSource.LevelStorageAccess) kept.get(server), new DerivedLevelData(server.getWorldData(), server.getWorldData().overworldData()), Abyss.LEVEL, stem, false,
                    BiomeManager.obfuscateSeed(server.getWorldGenSettings().options().seed()), List.of(), false);
            made.getChunkSource().setViewDistance(WIDE);
            made.getChunkSource().setSimulationDistance(WIDE);
            NeoForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> close());
            return level = made;
        } catch (Exception e) {
            throw h.assertionException(Component.literal("the Abyss couldn't be made: " + e));
        }
    }

    private static void close() {
        if (level == null) return;
        try {
            level.close();
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        } finally {
            level = null;
        }
    }

    /** Ticks it for as long as this test runs. */
    static ServerLevel ticking(GameTestHelper h) {
        ServerLevel abyss = of(h);
        h.onEachTick(() -> {
            for (int i = 0; i < 200 && abyss.getChunkSource().pollTask(); i++);
            abyss.tick(() -> true);
        });
        return abyss;
    }

    /** Stands a player somewhere, in whichever dimension. */
    static void put(ServerPlayer p, ServerLevel in, Vec3 at, float yaw) {
        if (p.level() != in) {
            p.level().removePlayerImmediately(p, Entity.RemovalReason.CHANGED_DIMENSION);
            p.revive();
            p.setServerLevel(in);
            p.snapTo(at.x, at.y, at.z, yaw, 0);
            in.addDuringTeleport(p);
        }
        p.snapTo(at.x, at.y, at.z, yaw, 0);
        p.setYHeadRot(yaw);
        p.setOnGround(true);
        in.getChunkSource().move(p);
    }
}
