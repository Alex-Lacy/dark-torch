package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.abyss.mob.LocustSwarm;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** Netzach's air: the lamps of its camps, spores that never land, and the Swarm. */
final class NetzachSky {
    private NetzachSky() {}

    private static final int LOCUSTS = 900, SPORES = 110;

    static void air(SubmitCustomGeometryEvent event, Vec3 cam, Vec3 v, double time, float veil) {
        Minecraft mc = Minecraft.getInstance();
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.GLOW, (pose, out) -> {
            AbyssSky.camps(pose, out, v, veil);
            spores(pose, out, v, time, veil * AbyssSight.sight);
        });
        for (var e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LocustSwarm s)) continue;
            Vec3 at = s.getPosition(part).subtract(cam);
            event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (pose, out) -> swarm(pose, out, at, time, s.getId()));
        }
    }

    /** Pale green, and always drifting up a little. */
    private static void spores(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double time, float veil) {
        double box = 26;
        for (int k = 0; k < SPORES; k++) {
            Random r = new Random(k * 7919L);
            double x = wrap(r.nextDouble() * box + time * 0.004 * (r.nextDouble() - 0.5) - v.x, box), y = wrap(r.nextDouble() * box + time * 0.006 * (0.4 + r.nextDouble()) - v.y, box), z = wrap(r.nextDouble() * box + time * 0.004 * (r.nextDouble() - 0.5) - v.z, box);
            double d = Math.sqrt(x * x + y * y + z * z);
            float a = (float) (Math.clamp((13 - d) / 5, 0, 1) * Math.clamp((d - 1) / 2, 0, 1) * (0.35 + 0.25 * Math.sin(time * 0.05 + k))) * veil;
            if (a > 0.01f) AbyssSky.sprite(pose, out, x, y, z, 0.018 + d * 0.0012, 176, 208, 130, a);
        }
    }

    private static double wrap(double v, double box) {
        return v - Math.floor(v / box + 0.5) * box;
    }

    /** From outside, a dark moving stain with an edge that boils. From inside, wings. */
    private static void swarm(PoseStack.Pose pose, VertexConsumer out, Vec3 at, double time, int seed) {
        double far = at.length();
        Random r = new Random(seed);
        if (far > LocustSwarm.WIDE * 0.7) for (int k = 0; k < 16; k++) {
            double a = r.nextDouble() * Math.PI * 2 + time * 0.004 * (r.nextDouble() - 0.5), d = Math.sqrt(r.nextDouble()) * 0.75;
            double x = at.x + Math.cos(a) * d * LocustSwarm.WIDE, y = at.y + (r.nextDouble() - 0.5) * LocustSwarm.HIGH * 1.1, z = at.z + Math.sin(a) * d * LocustSwarm.WIDE;
            AbyssSky.halo(pose, out, x, y, z, 11 + r.nextDouble() * 7, 26, 28, 16, 0.42f);
        }
        for (int k = 0; k < LOCUSTS; k++) {
            double a = r.nextDouble() * Math.PI * 2, d = Math.cbrt(r.nextDouble()), up = r.nextDouble() * 2 - 1, own = r.nextDouble() * 60, flat = Math.sqrt(1 - up * up) * d;
            a += time * 0.02 * (0.5 + r.nextDouble());
            double x = at.x + Math.cos(a) * flat * LocustSwarm.WIDE + Math.sin(time * 0.31 + own) * 1.3, y = at.y + up * d * LocustSwarm.HIGH + Math.sin(time * 0.43 + own * 2) * 0.9, z = at.z + Math.sin(a) * flat * LocustSwarm.WIDE + Math.cos(time * 0.37 + own) * 1.3;
            double near = Math.sqrt(x * x + y * y + z * z);
            if (near < 0.5) continue;
            AbyssSky.sprite(pose, out, x, y, z, Math.max(0.07, near * 0.0016) * (0.7 + 0.5 * Math.abs(Math.sin(time * 1.7 + own))), 44 + (k & 15), 48 + (k & 15), 22, 0.95f);
        }
        // Inside, they're in your face, whichever way you turn.
        double within = Math.clamp((1 - Math.sqrt((at.x * at.x + at.z * at.z) / (LocustSwarm.WIDE * LocustSwarm.WIDE) + at.y * at.y / (LocustSwarm.HIGH * LocustSwarm.HIGH))) * 4, 0, 1);
        if (within > 0) for (int k = 0; k < 520; k++) {
            double own = r.nextDouble() * 60, box = 9, x = wrap(r.nextDouble() * box + at.x + time * 0.22 * (0.6 + r.nextDouble()), box), y = wrap(r.nextDouble() * box + at.y + Math.sin(time * 0.4 + own) * 0.5, box), z = wrap(r.nextDouble() * box + at.z + time * 0.15 * (r.nextDouble() - 0.3), box);
            if (x * x + y * y + z * z < 0.3) continue;
            int lit = 70 + (k & 63);
            AbyssSky.sprite(pose, out, x, y, z, 0.03 + 0.03 * Math.abs(Math.sin(time * 1.9 + own)), lit, lit, lit / 2, (float) within);
        }
    }
}
