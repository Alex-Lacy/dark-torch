package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.GevurahFires;
import darktorch.client.Shaders;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** The one line of flame that Gevurah's blaze strikes: as tall and thin as a cut, there all at once, and burnt away from its near end. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class FlameStroke {
    private FlameStroke() {}

    /** How far it reaches, how many ticks it takes to get there and to be gone, and how long a piece of it is. */
    private static final double REACH = 24, RUNS = 1.5, LASTS = 11, PIECE = 0.25;
    /** From its edges in. Shader packs brighten light, and would burn the first three out to white. */
    private static final int[] PLAIN = {0xC8321A, 0xFF922C, 0xFFF2B4}, PACK = {0x4A0A06, 0x7A220A, 0xB8641C};

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
        for (var e : mc.level.entitiesForRendering()) {
            if (!(e instanceof GevurahFires.WarBlaze b) || b.act() != GevurahFires.STRIKE) continue;
            double age = b.tickCount - b.since() + part;
            if (age > LASTS) continue;
            // It looks at a place on the line, which starts lower than its eyes.
            Vec3 from = b.getPosition(part).add(0, 1.1, 0), along = b.getEyePosition(part).add(b.getViewVector(part).scale(8)).subtract(from).normalize();
            double far = mc.level.clip(new ClipContext(from, from.add(along.scale(REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, b)).getLocation().distanceTo(from);
            Vec3 at = from.subtract(cam);
            int seed = b.getId();
            event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (pose, out) -> stroke(pose, out, at, along, far, age, seed));
        }
    }

    private static void stroke(PoseStack.Pose pose, VertexConsumer out, Vec3 at, Vec3 along, double far, double age, int seed) {
        int[] colours = Shaders.on() ? PACK : PLAIN;
        Vec3 side = new Vec3(-along.z, 0, along.x).normalize(), up = side.cross(along);
        double reached = far * Math.min(1, age / RUNS);
        for (int i = 3; i * PIECE < reached; i++) {
            double k = i * PIECE / REACH, gone = Mth.clamp((age - 2.5 - 4.5 * k) / 4, 0, 1);
            if (gone >= 1) continue;
            // A curved blade's outline, with its edges licking.
            double lick = 0.16 * Mth.frac(Math.sin(i * 12.9898 + seed + Math.floor(age) * 4.1) * 43758.5453), high = (0.62 * Math.sqrt(Math.sin(Math.PI * Math.min(1, 0.12 + 0.88 * k))) + lick) * (1 - gone);
            Vec3 c = at.add(along.scale(i * PIECE)).add(up.scale(0.35 * gone));
            for (int n = 0; n < 3; n++) {
                double h = Math.round(high * (1 - 0.36 * n) * 16) / 16.0;
                if (h > 0) box(pose, out, c, along.scale(PIECE / 2), up.scale(h), side.scale(0.015 + 0.02 * (n + 1) * (1 - gone)), (n == 0 ? 0xB0000000 : 0xFF000000) | colours[n]);
            }
        }
    }

    /** One piece of it, open toward the next on either side: seen through the flame, those ends would be bars across it. */
    private static void box(PoseStack.Pose pose, VertexConsumer out, Vec3 c, Vec3 x, Vec3 y, Vec3 z, int colour) {
        for (int s = -1; s <= 1; s += 2) {
            face(pose, out, c.add(z.scale(s)), x, y, colour);
            face(pose, out, c.add(y.scale(s)), x, z, colour);
        }
    }

    private static void face(PoseStack.Pose pose, VertexConsumer out, Vec3 c, Vec3 a, Vec3 b, int colour) {
        vertex(pose, out, c.subtract(a).subtract(b), colour);
        vertex(pose, out, c.add(a).subtract(b), colour);
        vertex(pose, out, c.add(a).add(b), colour);
        vertex(pose, out, c.subtract(a).add(b), colour);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, Vec3 p, int colour) {
        Shaders.finish(out.addVertex(pose, (float) p.x, (float) p.y, (float) p.z).setColor(colour));
    }
}
