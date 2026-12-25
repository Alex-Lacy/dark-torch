package darktorch.mixin;

import darktorch.darkness.DarknessField;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tells the darkness field about block changes, on both sides (the client hears of them from the server here too). */
@Mixin(LevelChunk.class)
abstract class LevelChunkMixin implements darktorch.abyss.TickingSections {
    @Shadow @Final Level level;
    @Unique private DarknessField darktorch$field;
    /** Which sections tick at random, and when that was last looked at (see TickingSections). */
    @Unique private int[] darktorch$ticking;
    @Unique private long darktorch$scanned = Long.MIN_VALUE;

    /** Looked at again every 5 seconds, or at once after a block that ticks is placed. */
    @Unique private static final int DARKTORCH$RESCAN = 100;

    @Override
    public int[] darktorch$ticking(long now) {
        if (darktorch$ticking == null || now - darktorch$scanned >= DARKTORCH$RESCAN || now < darktorch$scanned) {
            var sections = ((LevelChunk) (Object) this).getSections();
            int n = 0;
            int[] found = new int[sections.length];
            for (int i = 0; i < sections.length; i++) if (sections[i].isRandomlyTicking()) found[n++] = i;
            darktorch$ticking = java.util.Arrays.copyOf(found, n);
            darktorch$scanned = now;
        }
        return darktorch$ticking;
    }

    @Inject(method = "setBlockState", at = @At("RETURN"))
    private void darktorch$changed(BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<BlockState> cir) {
        BlockState old = cir.getReturnValue();
        if (old == null || old == state) return;
        if (state.isRandomlyTicking() || state.getFluidState().isRandomlyTicking()) darktorch$ticking = null;
        if (darktorch$field == null) darktorch$field = DarknessField.of(level);
        darktorch$field.blockChanged(pos, old, state);
    }
}
