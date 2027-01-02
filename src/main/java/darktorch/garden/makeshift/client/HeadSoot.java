package darktorch.garden.makeshift.client;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.garden.makeshift.Mark;
import net.minecraft.client.renderer.SubmitNodeCollector;

/** The soot on a head that is off its body: the same dots and the same mark, for whoever draws it. Sizes are in pixels. */
public final class HeadSoot {
    private HeadSoot() {}

    /** On the front of a head whose bottom middle the pose is at. {@code shut} is 0 with its dots wide and 1 with them closed. */
    public static void face(PoseStack pose, SubmitNodeCollector to, int light, int dots, Mark mark, float shut, float lookX, float lookY) {
        Body b = new Body();
        b.stand();
        b.shut = shut;
        b.lookX = lookX;
        b.lookY = lookY;
        Soot.dots(pose, to, light, dots, Body.SIZE[Body.HEAD], b, 0, false, false, 0);
        Soot.mark(pose, to, light, mark, Body.SIZE[Body.HEAD]);
    }

    /** A block of soot from corner to corner. */
    public static void nub(PoseStack pose, SubmitNodeCollector to, int light, float x0, float y0, float z0, float x1, float y1, float z1) {
        Soot.nub(pose, to, light, x0, y0, z0, x1, y1, z1);
    }
}
