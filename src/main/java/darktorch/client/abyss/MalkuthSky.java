package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Hearts;
import darktorch.abyss.Kingdom;
import darktorch.abyss.Slabs;
import net.minecraft.world.phys.Vec3;

/** What can be seen from far off in Malkuth, and from a long way above it: the fires at the altars, the burning heads of their rivers, and the temples' own. */
final class MalkuthSky {
    private MalkuthSky() {}

    /** How far off an altar's fires show, from the air and from the ground, a temple's, and the one at the foot of a root, which is the way home. Nothing is drawn beyond the game's far plane, so what's further is drawn at this distance and scaled. */
    private static final double HIGH = 3200, ALTAR = 1100, TEMPLE = 420, ROOT = 1100, REACH = 110;

    static void fires(PoseStack.Pose pose, VertexConsumer out, AbyssMap map, int slab, Vec3 v, double time) {
        // The ground's own height, as if it were in the slab the eye is in.
        double ground = Slabs.yAt(slab, Slabs.depth(AbyssMap.MALKUTH, Kingdom.LEVEL)), up = v.y - ground;
        if (up > HIGH) return;
        // Coming down, they come out of the black over the last ten seconds or so.
        float down = (float) Math.clamp((1500 - up) / 800, 0, 1) * (1 - darktorch.client.fight.LilithDark.gone());
        double far = ALTAR + Math.clamp((up - 40) * 8, 0, HIGH - ALTAR);
        for (int cx = -1; cx <= 1; cx++) for (int cz = -1; cz <= 1; cz++) {
            Kingdom.Altar a = map.kingdom.altar(v.x + cx * Kingdom.ALTARS * 0.8, v.z + cz * Kingdom.ALTARS * 0.8);
            if (cx != 0 || cz != 0) if (a.equals(map.kingdom.altar(v.x, v.z))) continue;
            double d = Math.hypot(a.x() - v.x, a.z() - v.z);
            // The pits are broad and dull where the altars are small and sharp, and the great one is seen from a very long way off.
            for (Kingdom.Pit p : map.kingdom.pits(a)) {
                double px = p.x() + 0.5 - v.x, pz = p.z() + 0.5 - v.z, off = Math.hypot(px, pz), seen = (p.great() ? 1350 : 420) + Math.clamp((up - 40) * 8, 0, HIGH);
                if (off > seen) continue;
                float b = down * (float) Math.clamp((seen - off) / 200, 0, 1) * flicker(time * 0.4, p.x() & 63);
                for (int k = -1; k <= 1; k += 2) for (int j = -1; j <= 1; j += 2) square(pose, out, px + k * p.half() * 0.45, ground + 4 - v.y, pz + j * p.half() * 0.45, p.half() * 1.25, 150, 38, 14, b * 0.42f);
            }
            if (d > far) continue;
            float k = down * (float) Math.clamp((far - d) / 300, 0, 1);
            for (int river = 0; river < 4; river++) {
                double[] at = Kingdom.river(a, river, 16.5);
                fire(pose, out, at[0] - v.x, ground + 3 - v.y, at[1] - v.z, 3.2, 255, 138, 60, k * flicker(time, river));
                for (double along = 24; along < 190; along += 11) {
                    double[] run = Kingdom.river(a, river, along);
                    fire(pose, out, run[0] - v.x, ground + 0.5 - v.y, run[1] - v.z, 5.5, 214, 62, 24, k * 0.55f * (float) (1 - along / 210) * flicker(time, (int) along + river));
                }
            }
        }
        for (int cx = -1; cx <= 1; cx++) for (int cz = -1; cz <= 1; cz++) {
            int[] at = map.kingdom.hearth(map.hearts.at((long) Math.floor(v.x / Hearts.CELL) + cx, (long) Math.floor(v.z / Hearts.CELL) + cz));
            double x = at[0] + 0.5 - v.x, y = ground + at[1] - Kingdom.LEVEL + 3 - v.y, z = at[2] + 0.5 - v.z, d = Math.sqrt(x * x + y * y + z * z);
            fire(pose, out, x, y, z, 4.2, 255, 214, 140, down * (float) (Math.clamp((ROOT - d) / 250, 0, 1) * Math.clamp((d - 14) / 26, 0, 1)) * flicker(time, at[0] & 31));
        }
        if (up > 700) return;
        for (Kingdom.Site s : map.kingdom.sites(v.x - TEMPLE, v.z - TEMPLE, v.x + TEMPLE, v.z + TEMPLE)) {
            if (s.kind() != Kingdom.Kind.TEMPLE) continue;
            double x = s.x() + 0.5 - v.x, y = ground + s.y() - Kingdom.LEVEL + 4 - v.y, z = s.z() + 0.5 - v.z, d = Math.sqrt(x * x + y * y + z * z);
            fire(pose, out, x, y, z, 3.4, 255, 196, 110, down * (float) (Math.clamp((TEMPLE - d) / 120, 0, 1) * Math.clamp((d - 20) / 30, 0, 1)) * flicker(time, s.x() & 31));
        }
    }

    private static void square(PoseStack.Pose pose, VertexConsumer out, double x, double y, double z, double r, int cr, int cg, int cb, float a) {
        double d = Math.sqrt(x * x + y * y + z * z), k = Math.min(1, REACH / d);
        AbyssSky.halo(pose, out, x * k, y * k, z * k, (r + d * 0.02) * k, cr, cg, cb, a * (float) Math.clamp((d - r) / 60, 0, 1));
    }

    private static float flicker(double time, int n) {
        return (float) (0.86 + 0.09 * Math.sin(time * 0.31 + n * 2.3) + 0.05 * Math.sin(time * 0.83 + n * 5.1));
    }

    /** A soft glow, and a point in the middle of it once it's too far off to be anything else. Close to, the blocks themselves shine. */
    private static void fire(PoseStack.Pose pose, VertexConsumer out, double x, double y, double z, double r, int cr, int cg, int cb, float a) {
        double d = Math.sqrt(x * x + y * y + z * z), k = Math.min(1, REACH / d);
        a *= (float) Math.clamp((d - 6) / 26, 0, 1);
        if (a <= 0.01f) return;
        AbyssSky.halo(pose, out, x * k, y * k, z * k, (r + d * 0.012) * k, cr, cg, cb, a * 0.5f);
        if (d > 70) AbyssSky.sprite(pose, out, x * k, y * k, z * k, Math.max(0.6, d * 0.0021) * k, cr, Math.min(255, cg + 40), cb, a * (float) Math.clamp((d - 70) / 60, 0, 1));
    }
}
