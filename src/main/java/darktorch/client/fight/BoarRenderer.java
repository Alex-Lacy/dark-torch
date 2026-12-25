package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.client.GreatBoarAnimations;
import darktorch.client.GreatBoarFightAnimations;
import darktorch.client.GreatBoarModel;
import darktorch.abyss.Bodies;
import darktorch.fight.Boar;
import darktorch.fight.GreatBoar;
import darktorch.fight.GreatBoar.Act;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** The Great Boar's picture. While it lies as petals there's nothing of it to see but its flowers. */
final class BoarRenderer extends MobRenderer<GreatBoar, FightState, BoarRenderer.Body> {
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/netzach/great_boar.png"), EYES = DarkTorchMod.id("textures/entity/netzach/great_boar_glow.png");
    private static final float SIZE = 2.5f;

    BoarRenderer(EntityRendererProvider.Context context) {
        super(context, new Body(context.bakeLayer(FightRenderers.BOAR)), 1.8f);
        addLayer(darktorch.client.abyss.NetzachRenderers.glow(this, s -> s.dying >= 0 ? null : EYES));
    }

    static final class Body extends GreatBoarModel {
        private final KeyframeAnimation idle, move, charge, paw, skid, gore, death, rise, stuck, blown, drop, plough, fell, swing;
        /** Each to its right and to its left. */
        private final KeyframeAnimation[] lean, roll, belly;

        Body(ModelPart root) {
            super(root);
            idle = GreatBoarAnimations.IDLE.bake(root);
            move = GreatBoarAnimations.MOVE.bake(root);
            charge = GreatBoarAnimations.CHARGE.bake(root);
            paw = GreatBoarAnimations.PAW.bake(root);
            skid = GreatBoarAnimations.SKID.bake(root);
            gore = GreatBoarAnimations.GORE.bake(root);
            death = GreatBoarAnimations.DEATH.bake(root);
            rise = GreatBoarAnimations.RISE.bake(root);
            stuck = GreatBoarFightAnimations.STUCK.bake(root);
            blown = GreatBoarFightAnimations.BLOWN.bake(root);
            drop = GreatBoarFightAnimations.DROP.bake(root);
            plough = GreatBoarFightAnimations.ROOT.bake(root);
            fell = GreatBoarFightAnimations.FELL.bake(root);
            swing = GreatBoarFightAnimations.SWING.bake(root);
            lean = new KeyframeAnimation[]{GreatBoarFightAnimations.LEAN_RIGHT.bake(root), GreatBoarFightAnimations.LEAN_LEFT.bake(root)};
            roll = new KeyframeAnimation[]{GreatBoarFightAnimations.ROLL_RIGHT.bake(root), GreatBoarFightAnimations.ROLL_LEFT.bake(root)};
            belly = new KeyframeAnimation[]{GreatBoarFightAnimations.BELLY_RIGHT.bake(root), GreatBoarFightAnimations.BELLY_LEFT.bake(root)};
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof FightState s)) return;
            long at = (long) (s.age * 50), now = (long) (s.ageInTicks * 50);
            if (s.dying >= 0) {
                death.apply((long) (s.dying * 3000), 1);
                return;
            }
            if (!(s.act instanceof Act act)) {
                switch ((int) s.more[1]) {
                    case Boar.PAWS -> paw.apply(at, 1);
                    case Boar.RUNS -> charge.apply(at, 1);
                    default -> walks(s, now);
                }
                return;
            }
            int way = s.more[0] < 0 ? 1 : 0;
            switch (act) {
                case PAWS -> paw.apply(at, 1);
                case DROPS -> drop.apply(at, 1);
                case CHARGES, RUSHES, RETURNS -> charge.apply(at, 1);
                case SKIDS -> skid.apply(at, 1);
                case STUCK -> stuck.apply(at, 1);
                case GORES -> gore.apply(at, 1);
                case SWINGS -> swing.apply(at, 1);
                case ROOTS -> plough.apply(at, s.t(0, 4));
                case FELLS -> fell.apply(at, 1);
                case LEANS -> lean[way].apply(at, 1);
                case ROLLS -> roll[way].apply(at, 1);
                case BELLY -> belly[way].apply(at, 1);
                case RISES -> rise.apply(at, 1);
                case BLOWN -> blown.apply(at, 1);
                default -> walks(s, now);
            }
        }

        private void walks(FightState s, long now) {
            float going = Mth.clamp(s.walkAnimationSpeed * 2.5f, 0, 1);
            idle.apply(now, 1 - going);
            move.apply(now, going);
        }
    }

    /** The ordinary one. On the ground it's nothing but flowers. */
    static final class Small extends MobRenderer<Boar, FightState, Body> {
        Small(EntityRendererProvider.Context context) {
            super(context, new Body(context.bakeLayer(FightRenderers.BOAR)), 0.7f);
            addLayer(darktorch.client.abyss.NetzachRenderers.glow(this, s -> s.dying >= 0 ? null : EYES));
        }

        @Override
        public FightState createRenderState() {
            return new FightState();
        }

        @Override
        public void extractRenderState(Boar e, FightState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.act = null;
            s.age = e.age(partial);
            s.more[1] = e.does();
            s.dying = e.deathTime > 0 ? Math.min(1, (e.deathTime + partial) / 20) : -1;
            s.deathTime = 0;
            Bodies.Body b = Bodies.of(e);
            s.more[2] = b != null && b.does() == Bodies.Does.LIES ? 1 : 0;
            s.more[3] = b != null && b.does() == Bodies.Does.RISES ? Math.clamp((b.until() - e.level().getGameTime() - partial) / Bodies.RISES, 0, 1) : 0;
        }

        @Override
        protected void scale(FightState s, PoseStack pose) {
            pose.scale(0.9f, 0.9f * (1 - s.more[3] * 0.9f), 0.9f);
        }

        @Override
        public void submit(FightState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            if (s.more[2] + s.more[3] > 0) {
                Rig r = new Rig();
                r.push().size(0.75f, 1, 0.75f);
                FightRenderers.Growing.flowers(r, 40);
                r.pop().submit(pose, collector, s.lightCoords, false);
            }
            if (s.more[2] == 0) super.submit(s, pose, collector, camera);
        }

        @Override
        public Identifier getTextureLocation(FightState s) {
            return SKIN;
        }
    }

    @Override
    public FightState createRenderState() {
        return new FightState();
    }

    @Override
    protected AABB getBoundingBoxForCulling(GreatBoar e, float partial) {
        return e.getBoundingBox().inflate(6);
    }

    @Override
    public void extractRenderState(GreatBoar e, FightState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.read(e, partial, 60);
        s.more[0] = e.side();
        if (s.is(Act.LIES)) s.isInvisible = true;
    }

    @Override
    protected void scale(FightState s, PoseStack pose) {
        pose.scale(SIZE, SIZE, SIZE);
    }

    @Override
    public Identifier getTextureLocation(FightState s) {
        return SKIN;
    }
}
