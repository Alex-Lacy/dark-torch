package darktorch.mixin;

import com.mojang.math.Transformation;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** For moving the pieces of a find that comes to life. */
@Mixin(Display.class)
public interface DisplayAccessor {
    @Invoker("createTransformation")
    static Transformation darktorch$transformation(SynchedEntityData data) {
        throw new AssertionError();
    }

    @Invoker("setTransformation")
    void darktorch$transform(Transformation to);

    @Invoker("setTransformationInterpolationDuration")
    void darktorch$over(int ticks);

    @Invoker("setTransformationInterpolationDelay")
    void darktorch$after(int ticks);
}
