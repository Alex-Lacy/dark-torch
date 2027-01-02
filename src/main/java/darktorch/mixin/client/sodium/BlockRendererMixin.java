package darktorch.mixin.client.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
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
 * doesn't compile against Sodium, so the quad's face is read through a method handle. Each hook is left off if its
 * target has changed, and {@link darktorch.client.SodiumCheck} tells the player.
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer")
abstract class BlockRendererMixin {
    @Unique private BlockState darktorch$state;
    @Unique private BlockPos darktorch$pos;
    @Unique private float[] darktorch$keep;
    /** The quad's corners painted down for a shader pack's sunlight (see Abyss.sunKeep). */
    @Unique private final float[] darktorch$sun = {1f, 1f, 1f, 1f};

    @Unique private static volatile MethodHandle darktorch$nominalFace;
    @Unique private static volatile MethodHandle[] darktorch$corner;

    @Inject(method = "renderModel", at = @At("HEAD"), require = 0)
    private void darktorch$block(BlockStateModel model, BlockState state, BlockPos pos, BlockPos origin, CallbackInfo ci) {
        darktorch$state = state;
        darktorch$pos = pos.immutable();
    }

    @Inject(method = "processQuad", at = @At("HEAD"), require = 0)
    private void darktorch$quad(@Coerce Object quad, CallbackInfo ci) {
        Direction face = darktorch$state == null ? null : darktorch$face(quad);
        darktorch$keep = darktorch$state == null ? null : Abyss.keep(darktorch$state, darktorch$pos, face);
        for (int i = 0; i < 4; i++) {
            darktorch$sun[i] = darktorch$state == null ? 1f : Abyss.sunKeep(darktorch$state, darktorch$pos, face,
                    darktorch$corner(quad, 0, i), darktorch$corner(quad, 1, i), darktorch$corner(quad, 2, i));
        }
    }

    /** One coordinate (x, y or z) of a quad's corner within its block, or the middle if it can't be read. */
    @Unique
    private static float darktorch$corner(Object quad, int axis, int i) {
        try {
            MethodHandle[] h = darktorch$corner;
            if (h == null) {
                Class<?> c = darktorch$public(quad);
                if (c == null) return 0.5f;
                h = new MethodHandle[3];
                String[] names = {"sodium$getX", "sodium$getY", "sodium$getZ"};
                for (int k = 0; k < 3; k++) {
                    h[k] = MethodHandles.publicLookup().findVirtual(c, names[k], MethodType.methodType(float.class, int.class))
                            .asType(MethodType.methodType(float.class, Object.class, int.class));
                }
                darktorch$corner = h;
            }
            return (float) h[axis].invokeExact(quad, i);
        } catch (Throwable t) {
            return 0.5f;
        }
    }

    /** The first public class at or above the quad's own, which may not be public: its methods are looked up there. */
    @Unique
    private static Class<?> darktorch$public(Object quad) {
        Class<?> c = quad.getClass();
        while (c != null && !java.lang.reflect.Modifier.isPublic(c.getModifiers())) c = c.getSuperclass();
        return c;
    }

    @Unique
    private static Direction darktorch$face(Object quad) {
        try {
            MethodHandle h = darktorch$nominalFace;
            if (h == null) {
                Class<?> c = darktorch$public(quad);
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

    @WrapOperation(method = "bufferQuad", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/api/util/ColorARGB;toABGR(I)I"), require = 0)
    private int darktorch$colour(int argb, Operation<Integer> original, @Local(ordinal = 1) int corner) {
        return original.call(Abyss.scale(darktorch$keep == null ? argb : Abyss.scale(argb, darktorch$keep), darktorch$sun[corner]));
    }
}
