package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.abyss.AbyssEyes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.RandomSource;

/**
 * The eyes that grow on someone (abyss-eyes-spec.md section 1), placed by rule: each on a random spot of a random face of one of the
 * body's boxes, at least so far from the others, small or now and then large, one in twenty of another colour. Where they go comes
 * from the body's own seed, so every client places them alike, and a new one never moves the old. Closed ones are shut lids.
 */
@net.neoforged.fml.common.EventBusSubscriber(modid = darktorch.DarkTorchMod.MODID, value = net.neoforged.api.distmarker.Dist.CLIENT)
public final class BodyEyes {
    private BodyEyes() {}

    /** Past this the body is left bare of them. */
    public static final double SHOWN = 48;
    /** How many spots are tried for one eye before the body counts as full. */
    static final int TRIES = 30;
    static final float SMALL = 1.4f, LARGE = 2.3f, GAP = 0.6f;

    /** One eye: which part, where on it in model pixels, which way it faces, how big, and whether its iris is the odd one. */
    public record Eye(int part, float x, float y, float z, float yaw, float pitch, float r, boolean odd, long hash) {}

    /** A box's face: which part, the box, and its outward normal (model space, y down). */
    private record Face(int part, float x0, float y0, float z0, float x1, float y1, float z1, int axis, int sign, float out) {
        float area() {
            float w = x1 - x0, h = y1 - y0, d = z1 - z0;
            return axis == 0 ? h * d : axis == 1 ? w * d : w * h;
        }
    }

    /** The player's boxes, as in the player model, and the faces of them that show. The skin's outer layer sits over them. */
    private static List<Face> faces(boolean slim) {
        List<Face> out = new ArrayList<>();
        float aw = slim ? 3 : 4;
        float[][] boxes = {{-4, -8, -4, 4, 0, 4}, {-4, 0, -2, 4, 12, 2}, {1 - aw, -2, -2, 1, 10, 2}, {-1, -2, -2, -1 + aw, 10, 2}, {-2, 0, -2, 2, 12, 2}, {-2, 0, -2, 2, 12, 2}};
        float[] over = {0.6f, 0.35f, 0.35f, 0.35f, 0.35f, 0.35f};
        for (int part = 0; part < 6; part++) {
            float[] b = boxes[part];
            for (int axis = 0; axis < 3; axis++) for (int sign = -1; sign <= 1; sign += 2) {
                // Hidden: the underside of the head, the top and bottom of the body, the tops and soles of the legs, the undersides of the arms.
                if (axis == 1 && (part == 1 || part >= 4 || sign > 0)) continue;
                out.add(new Face(part, b[0], b[1], b[2], b[3], b[4], b[5], axis, sign, over[part]));
            }
        }
        return out;
    }

    private static final Map<Long, List<Eye>> LAID = new ConcurrentHashMap<>();

    /** Where the first n eyes of a body with this seed go: the same every time, and no eye moves as more come. */
    public static List<Eye> layout(long seed, boolean slim, int n) {
        long key = seed * 31 + (slim ? 1 : 0);
        List<Eye> had = LAID.get(key);
        if (had != null && had.size() >= Math.min(n, AbyssEyes.MOST)) return had.subList(0, Math.min(n, had.size()));
        List<Eye> eyes = new ArrayList<>();
        List<Face> faces = faces(slim);
        float total = 0;
        for (Face f : faces) total += f.area();
        RandomSource r = RandomSource.create(seed);
        for (int k = 0; k < AbyssEyes.MOST; k++) {
            boolean large = r.nextInt(8) == 0, odd = r.nextInt(20) == 0;
            float size = large ? LARGE : SMALL;
            Eye placed = null;
            for (int t = 0; t < TRIES && placed == null; t++) {
                float pick = r.nextFloat() * total;
                Face f = faces.getLast();
                for (Face g : faces) {
                    pick -= g.area();
                    if (pick <= 0) {
                        f = g;
                        break;
                    }
                }
                Eye e = on(f, size, r, odd, seed * 1_000_003L + k);
                if (e == null) continue;
                boolean room = true;
                for (Eye o : eyes) if (o.part == e.part && dist(o, e) < o.r + e.r + GAP) room = false;
                if (room) placed = e;
            }
            // Full: the rest have nowhere to go.
            if (placed == null) break;
            eyes.add(placed);
        }
        LAID.put(key, eyes);
        return eyes.subList(0, Math.min(n, eyes.size()));
    }

    private static float dist(Eye a, Eye b) {
        float dx = a.x - b.x, dy = a.y - b.y, dz = a.z - b.z;
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** A spot on a face, kept its own size from the edges, or null if the face is too small for it. */
    private static Eye on(Face f, float size, RandomSource r, boolean odd, long hash) {
        float m = size + 0.2f;
        float[] lo = {f.x0 + m, f.y0 + m, f.z0 + m}, hi = {f.x1 - m, f.y1 - m, f.z1 - m};
        float[] at = new float[3];
        for (int a = 0; a < 3; a++) {
            if (a == f.axis) {
                at[a] = (f.sign < 0 ? new float[] {f.x0, f.y0, f.z0}[a] : new float[] {f.x1, f.y1, f.z1}[a]) + f.sign * f.out;
                continue;
            }
            if (hi[a] < lo[a]) return null;
            at[a] = lo[a] + r.nextFloat() * (hi[a] - lo[a]);
        }
        float yaw = f.axis == 0 ? f.sign * 90 : f.axis == 2 ? (f.sign > 0 ? 0 : 180) : 0, pitch = f.axis == 1 ? 90 : 0;
        return new Eye(f.part, at[0], at[1], at[2], yaw, pitch, size, odd, hash);
    }

    /**
     * Whether eyes show over armour as glowing points (spec section 1, point 6), or stay under it on the skin. Held for AL: off until
     * AL picks, and /darktorch_eyes_over_armour flips it on a client for the comparison.
     */
    public static volatile boolean overArmour;

    /** How far out the armour stands on each part, in model pixels: a helmet, chestplate and boots at 1, leggings at a half. */
    private static float armour(int part, boolean[] worn) {
        return switch (part) {
            case 0 -> worn[0] ? 1.05f : 0;
            case 1, 2, 3 -> worn[1] ? 1.05f : 0;
            default -> worn[3] ? 1.05f : worn[2] ? 0.55f : 0;
        };
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void commands(net.neoforged.neoforge.client.event.RegisterClientCommandsEvent event) {
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("darktorch_eyes_over_armour").executes(c -> {
            overArmour = !overArmour;
            c.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("Eyes over armour: " + overArmour), false);
            return 1;
        }));
    }

    /** Draws someone's eyes: the open ones first in their order, then the closed ones. Worn is helmet, chest, legs, feet. */
    public static void draw(PoseStack pose, SubmitNodeCollector collector, HumanoidModel<?> model, AbyssEyes.Eyes eyes, long seed, boolean slim, double time, int light, boolean[] worn) {
        if (eyes.all() <= 0) return;
        ModelPart[] parts = {model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg};
        List<Eye> all = layout(seed, slim, eyes.all());
        for (int i = 0; i < all.size(); i++) {
            Eye e = all.get(i);
            float lift = armour(e.part, worn);
            // Under armour they're hidden, unless they're to show over it.
            if (!parts[e.part].visible || lift > 0 && !overArmour) continue;
            pose.pushPose();
            parts[e.part].translateAndRotate(pose);
            // Over armour, an eye stands out on the metal and glows, so it can be seen in the dark too.
            float nx = 0, ny = 0, nz = 0;
            if (lift > 0) {
                if (e.pitch != 0) ny = -lift;
                else if (Math.abs(e.yaw) == 90) nx = Math.signum(e.yaw) * lift;
                else nz = e.yaw == 0 ? lift : -lift;
            }
            pose.translate((e.x + nx) / 16, (e.y + ny) / 16, (e.z + nz) / 16);
            pose.rotate(Axis.YP.rotationDegrees(e.yaw));
            pose.rotate(Axis.XP.rotationDegrees(e.pitch));
            pose.rotate(Axis.ZP.rotationDegrees(180));
            OpenEye.submit(collector.order(2), pose, e.r / 16, time, e.hash, lift > 0 ? net.minecraft.util.LightCoordsUtil.FULL_BRIGHT : light, i >= eyes.open(), e.odd);
            pose.popPose();
        }
    }
}
