package darktorch.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Random ticks in the Abyss, done as the game does them but only in the sections that have something to tick. Its chunks are
 * 254 sections tall and nearly all air, and looking at every one of them every tick cost about a sixth of a tick.
 */
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {
    @Inject(method = "tickChunk", at = @At("HEAD"), cancellable = true)
    private void darktorch$abyssTicks(LevelChunk chunk, int tickSpeed, CallbackInfo ci) {
        ServerLevel self = (ServerLevel) (Object) this;
        if (self.dimension() != darktorch.abyss.Abyss.LEVEL) return;
        ci.cancel();
        int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();
        ProfilerFiller profiler = Profiler.get();
        profiler.push("iceandsnow");
        for (int i = 0; i < tickSpeed; i++) if (self.getRandom().nextInt(48) == 0) self.tickPrecipitation(self.getBlockRandomPos(minX, 0, minZ, 15));
        profiler.popPush("tickBlocks");
        if (tickSpeed > 0) {
            LevelChunkSection[] sections = chunk.getSections();
            for (int index : ((darktorch.abyss.TickingSections) chunk).darktorch$ticking(self.getGameTime())) {
                LevelChunkSection section = sections[index];
                if (!section.isRandomlyTicking()) continue;
                int minY = net.minecraft.core.SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(index));
                for (int i = 0; i < tickSpeed; i++) {
                    BlockPos pos = self.getBlockRandomPos(minX, minY, minZ, 15);
                    profiler.push("randomTick");
                    BlockState state = section.getBlockState(pos.getX() - minX, pos.getY() - minY, pos.getZ() - minZ);
                    if (state.isRandomlyTicking()) state.randomTick(self, pos, self.getRandom());
                    FluidState fluid = state.getFluidState();
                    if (fluid.isRandomlyTicking()) fluid.randomTick(self, pos, self.getRandom());
                    profiler.pop();
                }
            }
        }
        profiler.pop();
    }
}
