package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;

/** One Ophan's eye, open in someone's skin, for other renderers to place. */
public final class OpenEye {
    private OpenEye() {}

    /** Draws an eye flat in the pose's own space, facing +z, with half-width r. */
    public static void submit(OrderedSubmitNodeCollector out, PoseStack pose, float r, double time, long hash, int light) {
        out.submitCustomGeometry(pose, AbyssSky.SOLID, (p, v) -> EyeArt.draw(p, v, EyeArt.Look.of(hash), r, time, hash, true, EyeArt.SKIN, light));
    }
}
