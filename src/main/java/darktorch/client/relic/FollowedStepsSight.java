package darktorch.client.relic;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import darktorch.DarkTorchMod;
import darktorch.client.abyss.AbyssSky;
import darktorch.relic.FollowedSteps;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/**
 * Followed Steps' prints, as everyone near sees them: pale ash soles for 10 minutes, the wearer's own and a larger pair. Drawn by each
 * player's own game, the oldest dropped first. First draft, for Astra's eye.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class FollowedStepsSight {
    private FollowedStepsSight() {}

    private static final int MOST = 20000, SEEN = 48;
    private record Laid(FollowedSteps.Step step, long born) {}
    private static final List<Laid> LAID = new ArrayList<>();
    private static long ticks;

    static {
        FollowedSteps.seen = s -> {
            LAID.add(new Laid(s, ticks));
            if (LAID.size() > MOST) LAID.subList(0, LAID.size() - MOST).clear();
        };
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            LAID.clear();
            return;
        }
        if (mc.isPaused()) return;
        ticks++;
        if (ticks % 20 == 0) LAID.removeIf(l -> ticks - l.born > FollowedSteps.LASTS);
    }

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (LAID.isEmpty() || mc.level == null) return;
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        List<Laid> near = new ArrayList<>();
        for (Laid l : LAID) if (l.step.at().distanceToSqr(eye) < SEEN * SEEN) near.add(l);
        if (near.isEmpty()) return;
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (p, out) -> {
            for (Laid l : near) sole(p, out, l, eye);
        });
    }

    /** One sole: a narrow oval of ash on the ground, turned the way they went, a little to the side of the foot it is. */
    private static void sole(PoseStack.Pose p, VertexConsumer out, Laid l, Vec3 eye) {
        var s = l.step;
        boolean big = s.kind() != FollowedSteps.OWN;
        double size = big ? 1.2 : 1, half = 0.075 * size, length = 0.16 * size, aside = (s.left() ? -0.12 : 0.12) * size;
        float age = (ticks - l.born) / (float) FollowedSteps.LASTS, fade = age < 0.8f ? 1 : Math.max(0, (1 - age) / 0.2f);
        float a = fade * (s.kind() == FollowedSteps.OWN ? 0.55f : s.kind() == FollowedSteps.CARRYING ? 0.5f : 0.32f);
        double yaw = Math.toRadians(s.yaw()), fx = -Math.sin(yaw), fz = Math.cos(yaw), rx = -fz, rz = fx;
        double cx = s.at().x + rx * aside - eye.x, cz = s.at().z + rz * aside - eye.z, y = s.at().y + 0.02 - eye.y;
        int r = 0xDC, g = 0xD8, b = 0xCE;
        AbyssSky.vertex(p, out, cx - fx * length - rx * half, y, cz - fz * length - rz * half, r, g, b, a);
        AbyssSky.vertex(p, out, cx - fx * length + rx * half, y, cz - fz * length + rz * half, r, g, b, a);
        AbyssSky.vertex(p, out, cx + fx * length + rx * half * 1.2, y, cz + fz * length + rz * half * 1.2, r, g, b, a);
        AbyssSky.vertex(p, out, cx + fx * length - rx * half * 1.2, y, cz + fz * length - rz * half * 1.2, r, g, b, a);
    }
}
