package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Daat;
import darktorch.abyss.Faces;
import darktorch.fight.FaceOfTheDeep;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The lamps in the Deep, which come up to meet whoever comes down. Nothing in them says that the Deep has a Face. Once it's awake one
 * splits where an eye is about to open, and has a dimmer twin that sinks a block for each twentieth of itself
 * the Face has lost.
 */
final class Mirror {
    private Mirror() {}

    static void draw(PoseStack.Pose pose, VertexConsumer out, Vec3 v, double time, float veil) {
        Minecraft mc = Minecraft.getInstance();
        double high = v.y - Daat.DEEP_Y - 1;
        if (high * 2 > 380) return;
        Vec3 cam = mc.gameRenderer.mainCamera().position();
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for (Player p : mc.level.players()) {
            boolean me = p == mc.player;
            if (FaceOfTheDeep.lamp(p) == 0 || p.isSpectator() || !me && p.distanceToSqr(cam) > 64 * 64) continue;
            // Out in front of whoever's looking, where their hand is.
            Vec3 at = me && mc.options.getCameraType().isFirstPerson() ? Vec3.directionFromRotation(0, p.getViewYRot(part)).scale(0.7).add(0, -0.4, 0) : p.getPosition(part).add(0, 1.2, 0).subtract(cam);
            one(pose, out, mc.level, p, cam, at, high, time, me, veil, part);
        }
    }

    private static void one(PoseStack.Pose pose, VertexConsumer out, ClientLevel level, Player p, Vec3 cam, Vec3 at, double high, double time, boolean me, float veil, float part) {
        FaceOfTheDeep face = FaceOfTheDeep.under(p, 400);
        boolean awake = face != null && face.awake();
        if (awake && face.dark(p)) return;
        // Water gives nothing back.
        if (awake && face.wet() && p.getZ() > face.getZ() + FaceOfTheDeep.WET_Z) return;
        Vec3 to = cam.add(at);
        double up = high + at.y, foot = -high, x = to.x - cam.x, z = to.z - cam.z;
        if (up < -1.5) return;
        up = Math.max(up, 0.4);
        BlockState under = level.getBlockState(BlockPos.containing(to.x, Daat.DEEP_Y + 0.5, to.z));
        // Nothing but the Deep gives anything back until its Face is awake.
        if (!awake && !under.is(AbyssBlocks.DEEP.get()) && up < 120) return;
        double y = foot - up, d = Math.sqrt(x * x + y * y + z * z);
        float a = (float) Math.clamp((380 - d) / 160, 0, 1) * veil;
        double split = awake ? split(face, to.x, to.z, part) : 0;
        for (int side = split > 0 ? -1 : 0; side <= (split > 0 ? 1 : 0); side += 2) lamp(pose, out, high, x, y, z + side * split, d, a, split > 0 ? 0.6 : 1);
        if (awake) {
            double sunk = 20 * (1 - face.left());
            // A bead for every block of the way down, so that it can be counted, and the twin at the end of them.
            for (int k = 1; k < sunk; k++) deep(pose, out, false, high, x, y - k, z + 0.01, k % 5 == 0 ? 0.05 : 0.025, 200, 200, 200, a * (k % 5 == 0 ? 0.8f : 0.45f));
            if (sunk > 0.05) lamp(pose, out, high, x, y - sunk, z, Math.sqrt(x * x + (y - sunk) * (y - sunk) + z * z), a * 0.45f, 0.8);
        }
        float called = awake ? face.calls(p) : 0;
        if (called > 0) {
            // It closes round the lamp, and stays there while it's called.
            double wide = Math.max(0.35, d * 0.05) * (called < 1 ? 1 + 7 * (1 - called) : 1 + 0.08 * Math.sin(time * 0.2));
            for (int k = 0; k < 56; k++) {
                double t = Math.PI * 2 * k / 56 - time * 0.02;
                deep(pose, out, false, high, x + Math.cos(t) * wide, y, z + Math.sin(t) * wide, Math.max(0.03, d * (called < 1 ? 0.002 : 0.003)), 215, 215, 215, a * (called < 1 ? 0.35f + 0.5f * called : 0.9f));
            }
        }
        // Whoever has beaten it has a ring round theirs from then on, and nobody else sees it.
        if (me && Faces.known(p) && !awake) for (int k = 0; k < 40; k++) {
            double t = Math.PI * 2 * k / 40 + time * 0.01, wide = Math.max(0.6, d * 0.02);
            deep(pose, out, false, high, x + Math.cos(t) * wide, y, z + Math.sin(t) * wide, Math.max(0.03, d * 0.0012), 200, 200, 200, a * 0.7f);
        }
    }

    private static void lamp(PoseStack.Pose pose, VertexConsumer out, double high, double x, double y, double z, double d, float a, double big) {
        deep(pose, out, false, high, x, y, z + 0.01, Math.max(0.05, d * 0.0024), 230, 230, 230, a);
        deep(pose, out, true, high, x, y, z + 0.01, Math.max(0.9, d * 0.022) * big, 170, 170, 170, a * 0.5f);
    }

    /** Something under the Deep, drawn where it's seen: on the face of it, between there and whoever looks, or the Deep itself would hide it. */
    private static void deep(PoseStack.Pose pose, VertexConsumer out, boolean halo, double high, double x, double y, double z, double r, int cr, int cg, int cb, float a) {
        double k = (high - 0.04) / -y;
        if (k <= 0 || k > 1) return;
        if (halo) {
            // Laid flat on the face of the Deep: stood up, a glow sinks into the floor and ends in a straight line.
            for (int i = 0; i < 24; i += 2) {
                double[] t = {i * Math.PI / 12, (i + 1) * Math.PI / 12, (i + 2) * Math.PI / 12};
                AbyssSky.vertex(pose, out, x * k, y * k, z * k, cr, cg, cb, a);
                for (int n = 2; n >= 0; n--) AbyssSky.vertex(pose, out, x * k + Math.cos(t[n]) * r * k, y * k, z * k + Math.sin(t[n]) * r * k, cr, cg, cb, 0);
            }
        } else AbyssSky.sprite(pose, out, x * k, y * k, z * k, r * k, cr, cg, cb, a);
    }

    /** How far apart the two halves of a lamp are, over a seam. */
    private static double split(FaceOfTheDeep face, double x, double z, float part) {
        for (int k = 0; k < 2; k++) {
            if (Math.abs(x - face.getX() - (k * 2 - 1) * FaceOfTheDeep.EYES) > 6.5 || Math.abs(z - face.getZ() - FaceOfTheDeep.EYE_Z) > 3.5) continue;
            float t = face.seam(k, part);
            if (t >= 0) return 0.05 + 0.6 * Math.min(1, t / FaceOfTheDeep.SEAM);
        }
        return 0;
    }
}
