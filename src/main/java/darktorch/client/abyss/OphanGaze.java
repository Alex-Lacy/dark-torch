package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.GreaterOphan;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/** Who the eyes of a broken wheel look at while a Greater Ophan nests in it, and the threads of light from those that guard it. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class OphanGaze {
    private OphanGaze() {}

    private static final Identifier THREAD = DarkTorchMod.id("textures/entity/chokmah/ophan_thread.png");
    /** How far off the eyes of its wheel can be, and how near someone must come to be looked at first. */
    private static final double WHEEL = 72;
    private static final int GOLD = 0xFFF0C0;
    /** Half the thread's width, the blocks its picture covers, and how long a pulse is and how many ticks it takes to run out. */
    private static final float HALF = 0.16f, TILE = 2, PULSE = 3, RUN = 10;

    private static final List<GreaterOphan> near = new ArrayList<>();

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        near.clear();
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        for (Entity e : level.entitiesForRendering()) if (e instanceof GreaterOphan o && o.isAlive()) near.add(o);
    }

    /** Where an eye here looks: at the Ophan, if it guards it or the Ophan is unwatched; at whoever stands right before it; or else at the viewer. */
    static Vec3 from(BlockPos eye, Vec3 camera, float partial) {
        Vec3 here = Vec3.atCenterOf(eye);
        for (GreaterOphan o : near) {
            boolean all = o.state() == GreaterOphan.SINKING || o.unwatched();
            if (o.watchedFrom(eye) || all && o.position().closerThan(here, WHEEL)) return middle(o, partial).subtract(camera);
        }
        Player thief = near.isEmpty() ? null : Minecraft.getInstance().level.getNearestPlayer(here.x, here.y, here.z, GreaterOphan.STEAL + 1, false);
        return thief == null ? Vec3.ZERO : thief.getEyePosition(partial).subtract(camera);
    }

    private static Vec3 middle(GreaterOphan o, float partial) {
        return o.getPosition(partial).add(0, o.getBbHeight() / 2, 0);
    }

    /** One thread: which way its eye lies from the Ophan's middle, and how much of it there is, from 0 at the Ophan to 1 at the eye. */
    record Line(Vec3 to, float near, float far) {}

    static List<Line> lines(GreaterOphan o, float partial) {
        List<Line> out = new ArrayList<>();
        for (GreaterOphan.Thread t : o.threads) {
            if (t.from == null) continue;
            // It reaches out from the eye, and snaps back to the Ophan.
            out.add(new Line(Vec3.atCenterOf(t.from).subtract(middle(o, partial)), 1 - Mth.lerp(partial, t.lastGrown, t.grown), 1 - Mth.lerp(partial, t.lastGone, t.gone)));
        }
        return out;
    }

    /** Draws them from the Ophan's middle, where the pose must be. A warning runs out along each, over and over, in the colour of what is coming. */
    static void draw(PoseStack pose, SubmitNodeCollector collector, List<Line> lines, float age, float warned, @Nullable Integer colour) {
        if (lines.isEmpty()) return;
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(THREAD), (p, out) -> {
            Vector3f seen = new Matrix4f(p.pose()).invert().transformPosition(new Vector3f());
            for (Line line : lines) {
                float length = (float) line.to.length(), from = Math.max(line.near * length, 1.2f), to = line.far * length;
                if (to <= from) continue;
                Vec3 way = line.to.normalize(), side = way.cross(new Vec3(0, 1, 0)), over;
                side = side.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : side.normalize();
                over = side.cross(way);
                // A strip's back is drawn darker than its face, so each is turned to face the camera.
                if (way.cross(side).dot(new Vec3(seen)) > 0) side = side.reverse();
                if (way.cross(over).dot(new Vec3(seen)) > 0) over = over.reverse();
                strips(p, out, way, side, over, from, to, HALF, age * 0.06f, colour == null ? GOLD : blend(GOLD, colour, 0.45f), 0.9f);
                if (colour == null) continue;
                float head = warned % RUN / RUN * (length + PULSE);
                strips(p, out, way, side, over, Math.max(from, head - PULSE), Math.min(to, head), HALF * 2.6f, age * 0.06f, colour, 1);
            }
        });
    }

    private static void strips(PoseStack.Pose p, VertexConsumer out, Vec3 way, Vec3 side, Vec3 over, float from, float to, float half, float run, int rgb, float alpha) {
        for (float at = from; at < to; ) {
            float v = Mth.positiveModulo(at / TILE + run, 1), step = Math.min(to - at, Math.max(0.01f, (1 - v) * TILE));
            for (Vec3 wide : new Vec3[] {side, over}) {
                corner(p, out, way.scale(at).add(wide.scale(half)), 0, v, rgb, alpha);
                corner(p, out, way.scale(at + step).add(wide.scale(half)), 0, v + step / TILE, rgb, alpha);
                corner(p, out, way.scale(at + step).add(wide.scale(-half)), 1, v + step / TILE, rgb, alpha);
                corner(p, out, way.scale(at).add(wide.scale(-half)), 1, v, rgb, alpha);
            }
            at += step;
        }
    }

    private static int blend(int a, int b, float t) {
        int out = 0;
        for (int k = 0; k <= 16; k += 8) out |= (int) Mth.lerp(t, a >> k & 255, b >> k & 255) << k;
        return out;
    }

    private static void corner(PoseStack.Pose p, VertexConsumer out, Vec3 at, float u, float v, int rgb, float alpha) {
        out.addVertex(p, (float) at.x, (float) at.y, (float) at.z).setColor((int) (alpha * 255) << 24 | rgb).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0);
    }
}
