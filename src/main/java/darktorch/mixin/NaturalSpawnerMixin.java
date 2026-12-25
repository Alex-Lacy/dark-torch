package darktorch.mixin;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Abyss's biomes list no creatures: everything there is spawned by our own spawners. The game's spawner would still try
 * every chunk every tick, picking heights across 4,064 blocks and looking up biomes to find nothing (about a sixth of a tick on Netzach).
 */
@Mixin(NaturalSpawner.class)
abstract class NaturalSpawnerMixin {
    @Inject(method = "spawnForChunk", at = @At("HEAD"), cancellable = true)
    private static void darktorch$notInTheAbyss(ServerLevel level, LevelChunk chunk, NaturalSpawner.SpawnState state, List<MobCategory> categories, CallbackInfo ci) {
        if (level.dimension() == darktorch.abyss.Abyss.LEVEL) ci.cancel();
    }
}
