package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.KeeperOfTheHornGateAnimations;
import darktorch.client.KeeperOfTheHornGateModel;
import darktorch.fight.Keeper;
import darktorch.fight.Keeper.Act;
import java.util.Arrays;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** The Keeper: a lean beast of horn, whose own horns are a gate. */
final class KeeperBody {
    private KeeperBody() {}

    private static final String HORN = "darktorch:abyss/horn", IVORY = "darktorch:abyss/ivory";

    static final Played.Look<Keeper> LOOK = new Played.Look<Keeper>("yesod/horn_gate_keeper", KeeperOfTheHornGateModel::createBodyLayer).sized(2, 1.4)
            .stands(KeeperOfTheHornGateAnimations.IDLE, KeeperOfTheHornGateAnimations.MOVE, 1)
            .on(Act.CROSSES, KeeperOfTheHornGateAnimations.CROSS).on(Act.CLOSES, KeeperOfTheHornGateAnimations.CLOSE).on(Act.SWINGS, KeeperOfTheHornGateAnimations.SWING)
            .on(Act.ALIGHTS, KeeperOfTheHornGateAnimations.ALIGHT).on(Act.OPENS, KeeperOfTheHornGateAnimations.OPEN).on(Act.TUSKS, KeeperOfTheHornGateAnimations.TUSKS)
            .on(Act.SHUTS, KeeperOfTheHornGateAnimations.SHUT).on(Act.ENDS, s -> s.age >= 70, KeeperOfTheHornGateAnimations.DEATH, 70, 0);

    /** What it's about to do, standing there before it does: the same body, with less in it. */
    static final class Ghost extends EntityModel<FightRenderers.PropState> {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/yesod/horn_gate_keeper.png");
        private static final AnimationDefinition[] DOES = {KeeperOfTheHornGateAnimations.CROSS, KeeperOfTheHornGateAnimations.CLOSE, KeeperOfTheHornGateAnimations.SWING, KeeperOfTheHornGateAnimations.ALIGHT, KeeperOfTheHornGateAnimations.OPEN};
        private final KeyframeAnimation[] does;
        private final KeyframeAnimation runs;

        Ghost(EntityRendererProvider.Context context) {
            super(context.bakeLayer(LOOK.layer));
            does = Arrays.stream(DOES).map(a -> a.bake(root())).toArray(KeyframeAnimation[]::new);
            runs = KeeperOfTheHornGateAnimations.MOVE.bake(root());
        }

        @Override
        public void setupAnim(FightRenderers.PropState s) {
            super.setupAnim(s);
            int kind = Math.min(s.state & 7, 4);
            // It runs there, and then it's as it will be when it has done it, and waits.
            float there = kind == Keeper.GATE ? 1 : Mth.clamp((s.since - 8) / 4, 0, 1);
            if (there < 1) runs.apply((long) (s.since * 65) % 1300, 1 - there);
            double at = kind == Keeper.GATE ? Math.min(0.9, s.since / 20) : Mth.clamp((s.since - 9) / 20, 0, kind == Keeper.LIGHT ? 0.3 : 0.35);
            does[kind].apply((long) (at * 1000), there);
        }

        void draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (!s.kind.equals("ghost")) return;
            int kind = s.state & 7, ran = s.state >> 5;
            boolean lie = (s.state & Keeper.FALSE) != 0, line = (s.state & Keeper.OUTLINE) != 0;
            float t = Math.min(1, s.since / 12), settles = lie ? 0 : (float) Math.exp(-Math.max(0, s.since - 12) * 0.35f) * t;
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(-s.yaw));
            if (kind == Keeper.CROSS) pose.translate(0, 0, -ran * (1 - t));
            else if (kind == Keeper.LIGHT) pose.translate(0, 12 * (1 - t * t), 0);
            else if (kind != Keeper.GATE) pose.translate(0, 0, -Math.min(ran, 8) * (1 - t));
            // A true one's weight goes into the ground.
            pose.scale(1 + settles * 0.08f, 1 - settles * 0.14f, 1 + settles * 0.08f);
            pose.rotate(Axis.YP.rotationDegrees(180));
            pose.scale(-2, -2, 2);
            pose.translate(0, -1.501f, 0);
            int alpha = (int) ((line ? 60 : 130) * Math.min(1, s.since / 6 + 0.3f));
            collector.submitModel(this, s, pose, RenderTypes.entityTranslucent(SKIN), 0xF000F0, OverlayTexture.NO_OVERLAY, alpha << 24 | 0xD4DCF4, null, s.outlineColor);
            pose.popPose();
        }
    }

    /** The arch over what it's going to do, and the shadow of it. */
    static void prop(Rig r, FightRenderers.PropState s) {
        boolean lie = (s.state & Keeper.FALSE) != 0, line = (s.state & Keeper.OUTLINE) != 0;
        r.bright(true);
        if (!lie) r.bright(false).tint(0x90000000).box("black_concrete", -1.1, 0.02, -1.9, 1.1, 0.03, 1.9);
        frame(r, Mth.clamp((s.since - (lie ? 4 : 8)) / 16, 0, 1), lie, line);
        r.plain();
    }

    /** Over a true one a pointed arch of horn closes, and over a false one two tusks cross, and it's open at the top. */
    private static void frame(Rig r, float grown, boolean lie, boolean line) {
        String of = lie ? IVORY : HORN;
        int n = (int) Math.ceil(grown * 12);
        r.bright(true).tint((line ? 0x70000000 : 0xFF000000) | (lie ? 0xFFFFFF : 0xF0C89A));
        for (int side = -1; side <= 1; side += 2) for (int k = 0; k < n; k++) {
            double a = k / 12.0, b = (k + 1) / 12.0;
            double x0 = side * across(a, lie), x1 = side * across(b, lie), y0 = a * 7.2, y1 = b * 7.2, w = 0.34 - a * 0.16;
            r.push().move(x0, y0, 0).lean((float) -Math.toDegrees(Math.atan2(x1 - x0, y1 - y0))).box(of, -w / 2, 0, -w / 2, w / 2, Math.hypot(x1 - x0, y1 - y0) + 0.05, w / 2).pop();
        }
    }

    private static double across(double t, boolean lie) {
        return lie ? 2.1 + 0.5 * Math.sin(t * 2.4) - 4.6 * t * t : 2.2 + 0.55 * Math.sin(t * 2.6) - 2.45 * t * t * t;
    }
}
