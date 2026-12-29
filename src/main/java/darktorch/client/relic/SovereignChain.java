package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.relic.SovereignSight;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.joml.Vector3f;

/**
 * The Sovereign of Belial's two sights. On another's land an iron chain runs from the crown to the block, comes taut, holds just long
 * enough to be seen, and snaps in the middle. When a rule fails, a mouth of milk teeth closes over the crown on nothing.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class SovereignChain {
    private SovereignChain() {}

    /** In ticks: when the chain has reached the block, when it snaps, and when the last of it has gone. */
    private static final float TAUT = 4, SNAPS = 11, GONE = 20;
    /** When the teeth meet, when they come apart, and when they have gone. */
    private static final float SHUTS = 8, PARTS = 11, OVER = 24;
    /** Half a link's size and the way from one to the next, in blocks. */
    private static final float LINK = 0.155f, STEP = 0.205f;
    /** The crown over the eyes, and how fast things fall, in blocks a tick each tick. */
    private static final double CROWN = 0.62, FALLS = 0.03;

    private static final Identifier WHOLE = skin("chain_link"), SPRUNG = skin("chain_broken"), FLECK = skin("gold_fleck"), JAW = skin("jaw");

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/sovereign/" + name + ".png");
    }

    /** One that is showing. From the snap on, {@code from} and {@code to} stay where they were. */
    private static final class Show {
        final int wearer;
        final BlockPos block;
        final double since;
        Vec3 from, to;
        boolean snapped;

        Show(int wearer, BlockPos block, double since) {
            this.wearer = wearer;
            this.block = block;
            this.since = since;
        }
    }

    private static final List<Show> SHOWS = new ArrayList<>();

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        SovereignSight.chain = c -> {
            // One chain a wearer until it has snapped, or fast digging would hang them with chains.
            if (SHOWS.stream().noneMatch(s -> s.block != null && s.wearer == c.wearer() && now() - s.since < SNAPS)) start(new Show(c.wearer(), c.block(), now()));
        };
        SovereignSight.bite = b -> {
            if (SHOWS.stream().noneMatch(s -> s.block == null && s.wearer == b.wearer())) start(new Show(b.wearer(), null, now()));
        };
    }

    private static void start(Show s) {
        SHOWS.add(s);
        Entity e = wearer(s);
        if (e != null && s.block != null) sound(e.getEyePosition(), SoundEvents.CHAIN_PLACE, 0.7f);
    }

    private static Entity wearer(Show s) {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? null : level.getEntity(s.wearer);
    }

    private static void sound(Vec3 at, SoundEvent what, float pitch) {
        Minecraft.getInstance().level.playLocalSound(at.x, at.y, at.z, what, SoundSource.PLAYERS, 0.8f, pitch, false);
    }

    private static double now() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0 : mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
    }

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        if (SHOWS.isEmpty()) return;
        Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
        double now = now();
        float part = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        SHOWS.removeIf(s -> now < s.since - 1 || now - s.since > (s.block == null ? OVER : GONE) || !s.snapped && wearer(s) == null);
        for (Show s : SHOWS) {
            float t = (float) (now - s.since);
            Entity e = wearer(s);
            if (s.block == null) {
                if (e != null) bite(event, e, part, t, cam);
            } else chain(event, s, e, part, t, cam);
        }
    }

    // ---- The chain ----

    private static void chain(SubmitCustomGeometryEvent event, Show s, Entity e, float part, float t, Vec3 cam) {
        if (!s.snapped && e != null) {
            s.from = e.getEyePosition(part).add(0, CROWN, 0).add(Vec3.directionFromRotation(0, e.getYHeadRot()).scale(0.25));
            Vec3 mid = Vec3.atCenterOf(s.block);
            s.to = mid.add(s.from.subtract(mid).normalize().scale(0.55));
        }
        if (s.from == null) return;
        Vec3 way = s.to.subtract(s.from);
        int links = Mth.clamp(Math.round((float) way.length() / STEP), 3, 60);
        Vec3 along = way.normalize();
        if (t >= SNAPS && !s.snapped) {
            s.snapped = true;
            sound(s.from.lerp(s.to, 0.5), SoundEvents.CHAIN_BREAK, 0.8f);
        }
        // It runs out to the block, hanging a little, and the last of the slack is pulled out of it as it bites.
        float out = Mth.clamp(t / (TAUT - 1), 0, 1), slack = 0.35f * (1 - Mth.clamp(t / TAUT, 0, 1));
        float strain = Mth.clamp((t - TAUT) / (SNAPS - TAUT), 0, 1), gone = Mth.clamp((t - SNAPS) / (GONE - SNAPS), 0, 1);
        int breaks = links / 2;
        List<Vector3f[]> whole = new ArrayList<>(), sprung = new ArrayList<>();
        Vector3f run = along.toVector3f(), side = new Vector3f(run).cross(0, 1, 0);
        if (side.lengthSquared() < 1e-3f) side.set(1, 0, 0);
        side.normalize();
        Vector3f up = new Vector3f(side).cross(run).normalize();
        for (int i = 0; i <= links; i++) {
            float u = (float) i / links;
            if (u > out) break;
            Vec3 at = s.from.lerp(s.to, u).add(0, -slack * 4 * u * (1 - u), 0);
            // The harder it's pulled, the more it shivers.
            float shiver = s.snapped ? 0 : 0.018f * strain * Mth.sin(t * 5 + i * 1.7f) * 4 * u * (1 - u);
            at = at.add(side.x * shiver, up.y * shiver, side.z * shiver);
            Vector3f r = new Vector3f(run), a = new Vector3f(side).fma(i % 2 == 0 ? 0.8f : -0.8f, up).normalize();
            float size = LINK;
            if (s.snapped) {
                float after = t - SNAPS, near = 1 - Math.min(1, Math.abs(i - breaks) / (links / 2f)), back = i <= breaks ? -1 : 1;
                // Each half springs back towards its own end, hardest beside the break, and then all of it drops.
                Vec3 to = along.scale(back * 0.10 * near).add(0, 0.05 * near, 0).add(side.x * 0.03 * Mth.sin(i * 2.3f), 0, side.z * 0.03 * Mth.sin(i * 2.3f)).add(run.x * 0.05, 0, run.z * 0.05);
                at = at.add(to.scale(after)).add(0, -FALLS * after * after / 2 * (1 + (i % 3) * 0.25), 0);
                float tumbles = after * (0.10f + 0.12f * near) * (i % 2 == 0 ? 1 : -1);
                r.rotateAxis(tumbles, side.x, side.y, side.z);
                a.rotateAxis(tumbles, side.x, side.y, side.z);
                size *= 1 - gone * gone * gone;
            }
            boolean ends = s.snapped && (i == breaks || i == breaks + 1);
            // A sprung link opens towards the break.
            if (ends && i == breaks + 1) r.negate();
            (ends ? sprung : whole).add(new Vector3f[] {at.subtract(cam).toVector3f(), r.mul(size), a.mul(size)});
        }
        int light = light(s.from.lerp(s.to, 0.5));
        quads(event, WHOLE, whole, light);
        quads(event, SPRUNG, sprung, light);
        if (s.snapped) {
            // A few flakes of old gold are shaken off the crown.
            float after = t - SNAPS;
            List<Vector3f[]> flecks = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                float a = i * 2.4f + 0.5f;
                Vec3 at = s.from.add(Mth.cos(a) * (0.12 + 0.035 * after), 0.05 * after - FALLS * after * after / 2, Mth.sin(a) * (0.12 + 0.035 * after));
                float size = 0.05f * (1 - gone * gone);
                flecks.add(new Vector3f[] {at.subtract(cam).toVector3f(), new Vector3f(Mth.cos(a + after * 0.4f), 0, Mth.sin(a + after * 0.4f)).mul(size), new Vector3f(0, size, 0)});
            }
            quads(event, FLECK, flecks, light);
        }
    }

    /** The light there, and never quite dark: it lasts less than a second, and has to be seen. */
    private static int light(Vec3 at) {
        int light = LightCoordsUtil.getLightCoords(Minecraft.getInstance().level, BlockPos.containing(at));
        return LightCoordsUtil.pack(Math.max(LightCoordsUtil.block(light), 11), LightCoordsUtil.sky(light));
    }

    private static void quads(SubmitCustomGeometryEvent event, Identifier skin, List<Vector3f[]> all, int light) {
        if (all.isEmpty()) return;
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), RenderTypes.entityCutout(skin), (pose, out) -> {
            for (Vector3f[] q : all) both(pose, out, q[0], q[1], q[2], 0, 1, light);
        });
    }

    /** A picture lying along {@code across} and {@code high}, half of each to either side of the middle, and seen from both sides. {@code u0} to {@code u1}: the part of it that's shown. */
    private static void both(PoseStack.Pose pose, VertexConsumer out, Vector3f mid, Vector3f across, Vector3f high, float u0, float u1, int light) {
        Vector3f n = new Vector3f(across).cross(high).normalize();
        for (int face = 1; face >= -1; face -= 2) for (int i = 0; i < 4; i++) {
            int k = face > 0 ? i : 3 - i;
            float x = k == 0 || k == 3 ? -1 : 1, y = k < 2 ? -1 : 1;
            Vector3f at = new Vector3f(mid).fma(x, across).fma(y, high).fma(face * 0.001f, n);
            out.addVertex(pose, at.x, at.y, at.z).setColor(-1).setUv(x < 0 ? u0 : u1, y < 0 ? 1 : 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, n.x * face, n.y * face, n.z * face);
        }
    }

    // ---- The bite ----

    private static void bite(SubmitCustomGeometryEvent event, Entity e, float part, float t, Vec3 cam) {
        float in = Mth.clamp(t / 3, 0, 1), shut = Mth.clamp((t - 3) / (SHUTS - 3), 0, 1), apart = Math.max(0, t - PARTS), gone = Mth.clamp((t - PARTS) / (OVER - PARTS), 0, 1);
        // It hangs open, closes faster and faster, meets with a click, and is thrown apart.
        float open = 0.6f * (1 - shut * shut * shut) + 0.2f;
        if (t >= SHUTS && t < PARTS) open += 0.02f * Mth.sin(t * 6);
        float size = 0.95f * in * (1 - gone * gone * gone);
        if (size <= 0.01f) return;
        Vec3 at = e.getEyePosition(part).add(0, CROWN + 0.45, 0).subtract(cam);
        float yaw = -e.getYHeadRot() * Mth.DEG_TO_RAD, gap = open;
        int light = light(e.getEyePosition().add(0, 1, 0));
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), RenderTypes.entityCutout(JAW), (pose, out) -> {
            for (int jaw = 1; jaw >= -1; jaw -= 2) {
                float tip = jaw * apart * 0.09f, away = apart * 0.045f, y = jaw * (gap + apart * 0.05f) - 0.012f * apart * apart / 2;
                // A horseshoe: the middle of the row in front, and its two ends bent back.
                Vector3f high = new Vector3f(0, jaw * size / 4, 0);
                piece(pose, out, at, yaw, tip, new Vector3f(0, y, size / 2 + away), new Vector3f(size / 2, 0, 0), high, 0.1f, 0.9f, light);
                piece(pose, out, at, yaw, tip, new Vector3f(-size / 2, y, away), new Vector3f(0, 0, size / 2), high, 0, 0.25f, light);
                piece(pose, out, at, yaw, tip, new Vector3f(size / 2, y, away), new Vector3f(0, 0, -size / 2), high, 0.75f, 1, light);
            }
        });
    }

    private static void piece(PoseStack.Pose pose, VertexConsumer out, Vec3 at, float yaw, float tip, Vector3f mid, Vector3f across, Vector3f high, float u0, float u1, int light) {
        Vector3f[] all = {mid, across, high};
        for (Vector3f v : all) v.rotateX(-tip).rotateY(yaw);
        both(pose, out, mid.add((float) at.x, (float) at.y, (float) at.z), across, high, u0, u1, light);
    }
}
