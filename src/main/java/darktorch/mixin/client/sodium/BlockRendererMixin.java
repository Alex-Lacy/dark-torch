package darktorch.mixin.client.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import darktorch.client.Abyss;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The abyssal blackout in Sodium's chunk builder (which Iris shaders run on): each quad is shaded from the
 * cell its face looks into as its vertex colours are written. One renderer per build thread, so the
 * per-block and per-quad state lives on the instance. Only applies when Sodium is installed; the mod
 * doesn't compile against Sodium, so the quad's face is read through a method handle.
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer")
abstract class BlockRendererMixin {
    @Unique private BlockState darktorch$state;
    @Unique private BlockPos darktorch$pos;
    @Unique private float[] darktorch$keep;

    @Unique private static volatile MethodHandle darktorch$nominalFace;

    @Inject(method = "renderModel", at = @At("HEAD"))
    private void darktorch$block(BlockStateModel model, BlockState state, BlockPos pos, BlockPos origin, CallbackInfo ci) {
        darktorch$state = state;
        darktorch$pos = pos.immutable();
    }

    @Inject(method = "processQuad", at = @At("HEAD"))
    private void darktorch$quad(@Coerce Object quad, CallbackInfo ci) {
        darktorch$keep = darktorch$state == null ? null : Abyss.keep(darktorch$state, darktorch$pos, darktorch$face(quad));
    }

    @Unique
    private static Direction darktorch$face(Object quad) {
        try {
            MethodHandle h = darktorch$nominalFace;
            if (h == null) {
                // The quad's own class may not be public: look the method up on the first public class above it.
                Class<?> c = quad.getClass();
                while (c != null && !java.lang.reflect.Modifier.isPublic(c.getModifiers())) c = c.getSuperclass();
                if (c == null) return null;
                h = MethodHandles.publicLookup().findVirtual(c, "getNominalFace", MethodType.methodType(Direction.class))
                        .asType(MethodType.methodType(Direction.class, Object.class));
                darktorch$nominalFace = h;
            }
            return (Direction) h.invokeExact(quad);
        } catch (Throwable t) {
            return null;
        }
    }

    @WrapOperation(method = "bufferQuad", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/api/util/ColorARGB;toABGR(I)I"))
    private int darktorch$colour(int argb, Operation<Integer> original) {
        return original.call(darktorch$keep == null ? argb : Abyss.scale(argb, darktorch$keep));
    }
}
