package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.client.BridgeFairAnimations;
import darktorch.client.BridgeFairModel;
import darktorch.client.BridgeFoulAnimations;
import darktorch.client.BridgeFoulModel;
import darktorch.client.BridgeTurnedAnimations;
import darktorch.client.BridgeTurnedModel;
import darktorch.fight.Separator;
import darktorch.fight.Separator.Act;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;

/** Whoever is met on the bridge: the fair one, the one who won't turn round, and the foul one with its brands. None of them has a face. */
final class SeparatorBody extends EntityRenderer<Separator, FightState> {
    static final Played.Look<Separator> FAIR = new Played.Look<Separator>("gevurah/bridge_fair", BridgeFairModel::createBodyLayer).sized(1, 0.5)
            .stands(BridgeFairAnimations.IDLE, BridgeFairAnimations.MOVE, 1).reads(SeparatorBody::read).thin(s -> s.more[2]);

    static final Played.Look<Separator> TURNED = new Played.Look<Separator>("gevurah/bridge_turned", BridgeTurnedModel::createBodyLayer).sized(1, 0.5)
            .stands(BridgeTurnedAnimations.IDLE, BridgeTurnedAnimations.MOVE, 1).reads(SeparatorBody::read).thin(s -> s.more[2]);

    static final Played.Look<Separator> FOUL = new Played.Look<Separator>("gevurah/bridge_foul", BridgeFoulModel::createBodyLayer).sized(1, 0.5)
            .stands(BridgeFoulAnimations.IDLE, BridgeFoulAnimations.IDLE, 1)
            .on(Act.ARM, BridgeFoulAnimations.ARM, Separator.ARM, 0.9, Separator.ARM_ENDS, 2.1).on(Act.BOW, BridgeFoulAnimations.BOW, Separator.BOW, 1.2, Separator.BOW_ENDS, 2.5)
            .on(Act.HUNCHES, BridgeFoulAnimations.HUNCH, Separator.HUNCH, 1.5, Separator.HUNCH + 2 * Separator.STEP, 2.2, Separator.HUNCH_ENDS, 3.4)
            .on(Act.KNEELS, BridgeFoulAnimations.KNEEL, Separator.KNEEL, 2, Separator.KNEEL_ENDS, 4.4).on(Act.SINKS, BridgeFoulAnimations.SINK, Separator.SINK, 2.5)
            .reads(SeparatorBody::read).shape((p, s) -> {
                for (int k = 0; k < Separator.MOST; k++) {
                    p.apply("brand_" + k).visible = k < s.more[1];
                    p.apply("spent_" + k).visible = k >= s.more[1] && k < s.more[0];
                }
                p.apply("bow").visible = p.apply("shaft").visible = s.is(Act.BOW);
            });

    private static void read(Separator e, FightState s) {
        s.more[0] = e.brands();
        s.more[1] = (float) Math.ceil(e.brands() * e.left() - 0.02);
        s.more[2] = s.is(Act.FADES) ? s.t(0, Separator.FADE) : 0;
        s.isInvisible |= s.is(Act.EMPTY) || s.is(Act.OPEN) || s.more[2] >= 1;
    }

    static void load() {}

    private final Played<Separator> fair, turned, foul;

    SeparatorBody(EntityRendererProvider.Context context) {
        super(context);
        fair = new Played<>(context, FAIR);
        turned = new Played<>(context, TURNED);
        foul = new Played<>(context, FOUL);
    }

    private Played<Separator> of(int form) {
        return form == Separator.WIDE ? fair : form == Separator.NARROW ? turned : foul;
    }

    @Override
    public FightState createRenderState() {
        return new FightState();
    }

    @Override
    protected AABB getBoundingBoxForCulling(Separator e, float partial) {
        return e.getBoundingBox().inflate(16);
    }

    @Override
    public void extractRenderState(Separator e, FightState s, float partial) {
        of(e.form()).extractRenderState(e, s, partial);
    }

    @Override
    public void submit(FightState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        of(s.form).submit(s, pose, collector, camera);
    }

    static void prop(Rig r, FightRenderers.PropState s) {
        if (!s.kind.equals("post")) return;
        // It stands in front of the stone, and is seen from the way they come.
        r.stand("polished_blackstone", 0.7, 2.6, 0.36).move(0, 2.6, 0).stand("chiseled_polished_blackstone", 0.86, 0.3, 0.46).move(0, -2.6, 0);
        for (int k = 0; k < 30; k++) {
            boolean is = k < s.state;
            r.push().move(-0.24 + k % 5 * 0.12, 0.5 + k / 5 * 0.34, 0.185).lean(k % 5 == 4 ? 55 : 0).bright(is).tint(is ? 0xFFFF5A28 : 0xFF141012).round(is ? "magma" : "black_concrete", 0.045, 0.24, 0.02).pop();
        }
        r.plain();
    }
}
