package darktorch.garden.fledge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.garden.fledge.Grade;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * A bird on somebody's raised main arm, drawn on the arm and not in the world, so that it can't lag behind it. The catching game calls {@link #show} when a
 * bird is caught, and hides the body in the world for as long.
 */
final class FistBird {
    /** The first person's fist: across, down and forward from the eye (blocks). */
    private static final float ACROSS = 0.5f, BELOW = 0.5f, AHEAD = 1.5f;
    /** The arm gives this much under its weight (blocks), down in the first of these and up again in the second (ticks). */
    private static final float DIP = 4 / 16f, DIPS = 3, RECOVERS = 6, SPRING = 2.5f / 16, SETTLES = 17;
    /** Which way the first person's forearm runs, from the elbow to the fist. */
    private static final Vector3f FOREARM = new Vector3f(-0.35f, 0.45f, -0.82f).normalize();

    /** The bird is null for a fist that's only held up. The time is when its feet touched, as a game time, or before now if it has long been there. */
    private record Held(@Nullable BirdLook look, long since, Grade lands, boolean beat) {}

    record Drawn(@Nullable BirdState bird, float dip) {}

    private static final Map<UUID, Held> HELD = new HashMap<>();

    private FistBird() {}

    /** Puts a bird on a player's main arm, landing at that game time; or only raises the arm, for no bird. It stays until {@link #hide}. */
    static void show(UUID player, @Nullable BirdLook look, long since) {
        show(player, look, since, Grade.CLEAN, false);
    }

    /** The same for one that has flown there so well, and was caught on the beat or not. */
    static void show(UUID player, @Nullable BirdLook look, long since, Grade lands, boolean beat) {
        HELD.put(player, new Held(look, since, lands, beat));
    }

    static void hide(UUID player) {
        HELD.remove(player);
    }

    static void forget() {
        HELD.clear();
    }

    static @Nullable Drawn drawn(Player player, float partial) {
        Held held = HELD.get(player.getUUID());
        if (held == null) return null;
        if (held.look == null) return new Drawn(null, 0);
        double now = player.level().getGameTime() + (double) partial;
        // The arm waits for it.
        if (now < held.since) return new Drawn(null, 0);
        float into = (float) Math.max(0, now - held.since);
        BirdState s = new BirdState();
        s.look = held.look;
        s.does = s.before = Does.ON_FIST;
        s.into = s.beforeInto = into;
        s.clock = into;
        s.grade = held.lands;
        // On the beat the arm springs up again past where it was, and settles.
        float springs = held.beat ? SPRING * Mth.sin(Mth.PI * BirdArt.ramp(into, DIPS + RECOVERS - 2, SETTLES)) : 0;
        return new Drawn(s, DIP * (into < DIPS ? into / DIPS : 1 - BirdArt.ramp(into, DIPS, DIPS + RECOVERS)) - springs);
    }

    /** The first person's own arm and bird, in place of the empty hand. */
    static void hand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        Minecraft mc = Minecraft.getInstance();
        AvatarRenderState me = event.getPlayerState().avatarRenderState;
        Drawn fist = mc.player == null || me == null ? null : drawn(mc.player, event.getPartialTick());
        if (fist == null) return;
        event.setCanceled(true);
        boolean right = me.mainArm == HumanoidArm.RIGHT;
        float side = right ? 1 : -1;
        PoseStack pose = event.getPoseStack();
        SubmitNodeCollector collector = event.getSubmitNodeCollector();
        pose.pushPose();
        pose.translate(side * ACROSS, -BELOW - fist.dip, -AHEAD);
        arm(pose, collector, mc.getEntityRenderDispatcher().getRenderer(me), me, right);
        if (fist.bird != null) {
            pose.scale(-1, -1, 1);
            pose.rotateDegrees(Axis.YP, side * SlingLayer.FACES);
            pose.translate(0, -BirdArt.GROUND, 0);
            FledgeClient.birds().submit(fist.bird, pose, collector, BirdArt.dusk(event.getPackedLight()), 0);
        }
        pose.popPose();
    }

    /** The arm lies with the end of it under the bird's feet, which are where the pose starts. */
    private static void arm(PoseStack pose, SubmitNodeCollector collector, AvatarRenderer<?> renderer, AvatarRenderState me, boolean right) {
        float side = right ? 1 : -1;
        pose.pushPose();
        // Down by half its thickness.
        pose.translate(0, -2 / 16f, 0);
        pose.rotate(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(side * FOREARM.x, FOREARM.y, FOREARM.z)));
        // The arm hangs from its shoulder at 5, 2, and its wrist is 8.5 down from there and 1 out.
        pose.translate(side * 6 / 16f, -10.5f / 16, 0);
        if (right) renderer.renderRightHand(pose, collector, me.lightCoords, me.skin.body().texturePath(), me.showRightSleeve);
        else renderer.renderLeftHand(pose, collector, me.lightCoords, me.skin.body().texturePath(), me.showLeftSleeve);
        pose.popPose();
    }
}
