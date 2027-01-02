package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.relic.RelicShow;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.player.Player;

/**
 * Araphel in flight: the thin ring behind its wearer opens into a black sun, and the dark comes down over them as a hood and a long mantle.
 * It gathers close first, then pours out from the shoulders, and goes back the same way when they land.
 */
public final class AraphelLook {
    private AraphelLook() {}

    /** How long it takes to come or go, in ticks, and how far in the mantle starts to fall. */
    private static final float COMES = 18, FALLS = 0.35f;

    private static final class Dark {
        float at, up;
    }

    private static final Map<Player, Dark> DARK = new WeakHashMap<>();
    /** How far it has come, 0 to 1. */
    public static final ContextKey<Float> RISEN = new ContextKey<>(DarkTorchMod.id("araphel_risen"));

    static void state(Player p, AvatarRenderState state, List<String> worn) {
        if (!worn.contains("araphel") || p.isSpectator()) {
            DARK.remove(p);
            return;
        }
        // The game tells nobody else that a player flies, so the server does (YesodNight). Their own client knows at once.
        boolean flies = RelicShows.playing(p, RelicShow.Kind.RISEN) || p == Minecraft.getInstance().player && p.getAbilities().flying;
        Dark d = DARK.computeIfAbsent(p, q -> new Dark());
        float now = p.tickCount + state.partialTick, went = Mth.clamp(now - d.at, 0, 4);
        d.at = now;
        d.up = Mth.clamp(d.up + (flies ? went : -went) / COMES, 0, 1);
        if (d.up <= 0) return;
        worn.remove("araphel");
        state.setRenderData(RISEN, d.up);
    }

    /** They don't walk on the air: the legs hang together and trail a little, and the arms come away from the sides. */
    public static void pose(HumanoidModel<?> model, HumanoidRenderState state) {
        float up = state.getRenderDataOrDefault(RISEN, 0f);
        if (up <= 0 || state.isPassenger) return;
        float run = Math.min(1, state.walkAnimationSpeed), breath = Mth.sin(state.ageInTicks * 0.07f);
        model.leftLeg.xRot = Mth.lerp(up, model.leftLeg.xRot, 0.08f + 0.45f * run + 0.04f * breath);
        model.rightLeg.xRot = Mth.lerp(up, model.rightLeg.xRot, 0.14f + 0.5f * run - 0.04f * breath);
        if (state.swingAnimation > 0 || state.isUsingItem) return;
        float out = 0.22f + 0.05f * breath;
        model.leftArm.xRot = Mth.lerp(up, model.leftArm.xRot, 0.2f * run);
        model.rightArm.xRot = Mth.lerp(up, model.rightArm.xRot, 0.2f * run);
        model.leftArm.zRot = Mth.lerp(up, model.leftArm.zRot, -out);
        model.rightArm.zRot = Mth.lerp(up, model.rightArm.zRot, out);
    }

    static void submit(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> wearer, HumanoidRenderState s, boolean slim, int light) {
        float up = s.getRenderDataOrDefault(RISEN, 0f);
        if (up <= 0) return;
        if (up < 1) WornShapes.submit(pose, out, wearer, s, "araphel_risen_1", slim, light, 0.3f + 0.7f * Math.min(1, up / FALLS));
        float fall = Mth.clamp((up - FALLS) / (1 - FALLS), 0, 1);
        if (fall > 0) WornShapes.submit(pose, out, wearer, s, "araphel_risen", slim, light, fall * fall * (3 - 2 * fall));
    }
}
