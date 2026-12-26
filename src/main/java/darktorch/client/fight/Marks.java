package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.client.abyss.AbyssSky;
import darktorch.fight.FightNet;
import darktorch.fight.Zone;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/**
 * Where a blow is about to land, laid over the ground and following its ups and downs. Its edge is there from the first, and it fills
 * from where the blow comes from; when it's full, the blow lands.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class Marks {
    private Marks() {}

    private static final int GOES = 5;

    /** A corner of it: where it is, and how far through the filling it's reached. */
    private record Corner(double x, double y, double z, float when) {}

    private static final class Laid {
        final FightNet.Mark mark;
        /** Rows along the way it fills, each the same number of corners. */
        final Corner[][] rows;
        final boolean round;
        int age;

        Laid(ClientLevel level, FightNet.Mark m) {
            mark = m;
            Zone z = m.zone();
            round = z.kind() == Zone.Kind.DISC;
            boolean lane = z.kind() == Zone.Kind.LANE;
            int out = Math.clamp((int) Math.ceil(lane ? z.a() : (z.a() - (round ? z.b() : 0)) * 1.2), 2, 48), across = lane ? Math.clamp((int) Math.ceil(z.b()), 2, 12) : Math.clamp((int) Math.ceil(z.a() * 5), 16, 48);
            rows = new Corner[out + 1][across + 1];
            Vec3 way = z.way();
            for (int k = 0; k <= out; k++) for (int j = 0; j <= across; j++) {
                double t = (double) k / out, s = (double) j / across, x, zz;
                if (lane) {
                    double side = (s - 0.5) * z.b();
                    x = z.at().x + way.x * z.a() * t + way.z * side;
                    zz = z.at().z + way.z * z.a() * t - way.x * side;
                } else {
                    double r = round ? z.b() + (z.a() - z.b()) * t : z.kind() == Zone.Kind.ARC ? z.a() * (1 + 2 * t) / 3 : z.a() * t, a = Math.toRadians(round ? s * 360 : z.yaw() - z.b() + 2 * z.b() * s);
                    x = z.at().x - Math.sin(a) * r;
                    zz = z.at().z + Math.cos(a) * r;
                }
                rows[k][j] = new Corner(x, height(level, x, z.at().y, zz), zz, (float) t);
            }
        }

        private static double height(ClientLevel level, double x, double y, double z) {
            BlockPos.MutableBlockPos p = BlockPos.containing(x, y + 1.2, z).mutable();
            // Where the ground's higher than that, it lies on top, if the top is near.
            int up = 0;
            while (up < 4 && !level.getBlockState(p).getCollisionShape(level, p).isEmpty()) {
                p.move(0, 1, 0);
                up++;
            }
            if (up == 4) p.move(0, -4, 0);
            for (int k = 0; k < 9; k++, p.move(0, -1, 0)) {
                if (up == 0 && k == 5) break;
                var shape = level.getBlockState(p).getCollisionShape(level, p);
                if (!shape.isEmpty()) return p.getY() + shape.max(Direction.Axis.Y) + 0.05;
                // It lies on a pool, not at the bottom of it.
                var fluid = level.getFluidState(p);
                if (!fluid.isEmpty()) return p.getY() + fluid.getHeight(level, p) + 0.05;
            }
            return y + 0.05;
        }
    }

    private static final List<Laid> LAID = new ArrayList<>();

    static {
        darktorch.fight.Prop.dives = () -> {
            var p = Minecraft.getInstance().player;
            return p != null && !p.onGround() && p.getDeltaMovement().y < -0.62;
        };
        FightNet.mark = m -> {
            ClientLevel level = Minecraft.getInstance().level;
            if (level != null && LAID.size() < 40) LAID.add(new Laid(level, m));
        };
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) LAID.clear();
        if (!mc.isPaused()) LAID.removeIf(l -> ++l.age > l.mark.ticks() + GOES);
    }

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (LAID.isEmpty() || mc.level == null) return;
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        List<Laid> now = List.copyOf(LAID);
        PoseStack pose = event.getPoseStack();
        event.getSubmitNodeCollector().submitCustomGeometry(pose, AbyssSky.CLOUD, (p, out) -> {
            for (Laid l : now) draw(p, out, l, eye, l.age + part);
        });
    }

    private static void draw(PoseStack.Pose p, VertexConsumer out, Laid l, Vec3 eye, float age) {
        float t = Math.min(1, age / l.mark.ticks()), going = Math.clamp(1 - (age - l.mark.ticks()) / GOES, 0, 1), come = Math.min(1, age / 3);
        int rows = l.rows.length - 1, across = l.rows[0].length - 1;
        for (int k = 0; k < rows; k++) for (int j = 0; j < across; j++) {
            Corner a = l.rows[k][j], b = l.rows[k + 1][j], c = l.rows[k + 1][j + 1], d = l.rows[k][j + 1];
            boolean edge = k == rows - 1 || !l.round && (j == 0 || j == across - 1) || l.round && k == 0 && l.mark.zone().b() > 0;
            float alpha = come * going * (edge ? 0.62f : 0.16f), full = come * going * 0.5f;
            quad(p, out, l.mark.colour(), eye, a, b, c, d, a.when <= t ? Math.max(alpha, full) : alpha, b.when <= t ? Math.max(alpha, full) : alpha);
        }
    }

    private static void quad(PoseStack.Pose p, VertexConsumer out, int colour, Vec3 eye, Corner a, Corner b, Corner c, Corner d, float near, float far) {
        int r = colour >> 16 & 255, g = colour >> 8 & 255, bl = colour & 255;
        // Up a step it goes with the ground. Over a whole block it's laid from the top of it, and up a wall it stays at the foot.
        double low = Math.min(Math.min(a.y, b.y), Math.min(c.y, d.y)), high = Math.max(Math.max(a.y, b.y), Math.max(c.y, d.y));
        boolean flat = high - low > 0.9;
        if (high - low < 1.1) low = high;
        AbyssSky.vertex(p, out, a.x - eye.x, (flat ? low : a.y) - eye.y, a.z - eye.z, r, g, bl, near);
        AbyssSky.vertex(p, out, b.x - eye.x, (flat ? low : b.y) - eye.y, b.z - eye.z, r, g, bl, far);
        AbyssSky.vertex(p, out, c.x - eye.x, (flat ? low : c.y) - eye.y, c.z - eye.z, r, g, bl, far);
        AbyssSky.vertex(p, out, d.x - eye.x, (flat ? low : d.y) - eye.y, d.z - eye.z, r, g, bl, near);
    }
}
