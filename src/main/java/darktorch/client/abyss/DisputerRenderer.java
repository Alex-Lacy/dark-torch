package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.mob.Disputer;
import darktorch.abyss.mob.Disputer.Act;
import darktorch.client.DisputerElderAnimations;
import darktorch.client.DisputerElderModel;
import darktorch.client.DisputerYoungerAnimations;
import darktorch.client.DisputerYoungerModel;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** The two of them. Whatever he was doing runs into what he does next, over a few ticks. */
final class DisputerRenderer extends MobRenderer<Disputer, DisputerRenderer.State, EntityModel<LivingEntityRenderState>> {
    static final ModelLayerLocation ELDER = new ModelLayerLocation(DarkTorchMod.id("disputer_elder"), "main"), YOUNGER = new ModelLayerLocation(DarkTorchMod.id("disputer_younger"), "main");
    private static final float RUNS_ON = 4;

    private final Identifier skin;

    static final class State extends LivingEntityRenderState {
        Act act = Act.SIT, before = Act.SIT;
        float age, beforeFor, flinch;
    }

    /** The movements, whoever's they are. */
    private static final class Moves {
        private final Map<Act, KeyframeAnimation> by = new EnumMap<>(Act.class);
        private final Map<Act, Integer> lasts = new EnumMap<>(Act.class);
        private final KeyframeAnimation walk, flinch;
        private final ModelPart root;

        Moves(ModelPart root, AnimationDefinition walk, AnimationDefinition flinch) {
            this.root = root;
            this.walk = walk.bake(root);
            this.flinch = flinch.bake(root);
        }

        Moves with(Act act, AnimationDefinition a) {
            by.put(act, a.bake(root));
            lasts.put(act, a.looping() ? 0 : (int) (a.lengthInSeconds() * 1000) - 10);
            return this;
        }

        /** The movement that a turn on another one is made out of. */
        private static Act plain(Act act) {
            return switch (act) {
                case RETURN -> Act.CLEAVE;
                case HANG -> Act.LEAP;
                case ROW -> Act.REBUKE;
                case SECONDED_TWICE -> Act.SECONDED;
                case POINT_TWICE -> Act.POINT;
                default -> act;
            };
        }

        /** And how far into it he is. */
        private static float time(Act act, float age) {
            int cut = Disputer.SECOND_CUT;
            return switch (act) {
                // Back the way it came.
                case RETURN -> Math.max(0, age < Disputer.BACK_LANDS + 2 ? Disputer.BACK_FROM - age * 0.8f : Disputer.BACK_FROM - (Disputer.BACK_LANDS + 2) * 0.8f - (age - Disputer.BACK_LANDS - 2) * 0.6f);
                case HANG -> Disputer.leapt(act, age);
                case ROW -> age < Disputer.BOLT ? age : age < Disputer.BOLT + 2 * Disputer.ROW ? Disputer.BOLT + (age - Disputer.BOLT) * Disputer.BETWEEN / Disputer.ROW : age - 2 * (Disputer.ROW - Disputer.BETWEEN);
                case SECONDED_TWICE -> age < cut + 3 ? age : age < cut + 8 ? cut + 3 - (age - cut - 3) * 2.4f : age < cut + Disputer.SECOND_AGAIN ? Mth.lerp((age - cut - 8) / (Disputer.SECOND_AGAIN - 8), cut - 9, cut) : age - Disputer.SECOND_AGAIN;
                case POINT_TWICE -> age < cut ? age : Math.max(cut, age - Disputer.SECOND_AGAIN);
                default -> age;
            };
        }

        private void apply(Act act, float age, State s, float weight) {
            age = time(act, age);
            act = plain(act);
            KeyframeAnimation a = by.get(act);
            long now = (long) (s.ageInTicks * 50);
            if (a != null && act != Act.IDLE) {
                int end = lasts.get(act);
                a.apply(end == 0 ? now : Math.min((long) (age * 50), end), weight);
                return;
            }
            float go = Mth.clamp(s.walkAnimationSpeed * 2.5f, 0, 1);
            by.get(Act.IDLE).apply(now, weight * (1 - go));
            walk.apply(now, weight * go);
        }

        void apply(State s) {
            float in = Mth.clamp(s.age / RUNS_ON, 0, 1), hurt = Mth.clamp(Math.min(s.flinch / 2, (12 - s.flinch) / 3), 0, 1);
            in = in * in * (3 - 2 * in);
            if (s.act != Act.IDLE && s.act != Act.WAIT && s.act != Act.CLOSE && s.act != Act.FETCH) hurt = 0;
            if (in < 1) apply(s.before, s.beforeFor + s.age, s, (1 - in) * (1 - hurt));
            apply(s.act, s.age, s, in * (1 - hurt));
            if (hurt > 0) flinch.apply((long) (s.flinch * 50), hurt);
        }
    }

    private static final class Elder extends DisputerElderModel {
        private final Moves moves;

        Elder(ModelPart root) {
            super(root);
            moves = new Moves(root, DisputerElderAnimations.WALK, DisputerElderAnimations.FLINCH).with(Act.SIT, DisputerElderAnimations.SIT).with(Act.RISE, DisputerElderAnimations.RISE).with(Act.IDLE, DisputerElderAnimations.IDLE)
                    .with(Act.WAIT, DisputerElderAnimations.WAIT).with(Act.CLEAVE, DisputerElderAnimations.CLEAVE).with(Act.LEAP, DisputerElderAnimations.LEAP).with(Act.THRONE, DisputerElderAnimations.THRONE)
                    .with(Act.CHARGE, DisputerElderAnimations.CHARGE).with(Act.SECONDED, DisputerElderAnimations.SECONDED).with(Act.STAGGER, DisputerElderAnimations.STAGGER).with(Act.KNEEL, DisputerElderAnimations.KNEEL).with(Act.DEATH, DisputerElderAnimations.DEATH);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (state instanceof State s) moves.apply(s);
        }
    }

    private static final class Younger extends DisputerYoungerModel {
        private final Moves moves;

        Younger(ModelPart root) {
            super(root);
            moves = new Moves(root, DisputerYoungerAnimations.WALK, DisputerYoungerAnimations.FLINCH).with(Act.SIT, DisputerYoungerAnimations.SIT).with(Act.RISE, DisputerYoungerAnimations.RISE).with(Act.IDLE, DisputerYoungerAnimations.IDLE)
                    .with(Act.WAIT, DisputerYoungerAnimations.WAIT).with(Act.REBUKE, DisputerYoungerAnimations.REBUKE).with(Act.OBJECTION, DisputerYoungerAnimations.OBJECTION).with(Act.APPEAL, DisputerYoungerAnimations.APPEAL)
                    .with(Act.POINT, DisputerYoungerAnimations.POINT).with(Act.STAGGER, DisputerYoungerAnimations.STAGGER).with(Act.KNEEL, DisputerYoungerAnimations.KNEEL).with(Act.DEATH, DisputerYoungerAnimations.DEATH);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (state instanceof State s) moves.apply(s);
        }
    }

    DisputerRenderer(EntityRendererProvider.Context context, boolean elder) {
        super(context, elder ? new Elder(context.bakeLayer(ELDER)) : new Younger(context.bakeLayer(YOUNGER)), 0.8f);
        String name = elder ? "disputer_elder" : "disputer_younger";
        skin = DarkTorchMod.id("textures/entity/tiferet/" + name + ".png");
        Identifier glow = DarkTorchMod.id("textures/entity/tiferet/" + name + "_glow.png");
        addLayer(NetzachRenderers.glow(this, s -> glow));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return skin;
    }

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    public void extractRenderState(Disputer e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.act = e.act();
        s.age = e.age(partial);
        s.before = e.before();
        s.beforeFor = e.beforeFor();
        s.flinch = e.flinch(partial);
        s.deathTime = 0;
        s.hasRedOverlay = e.hurtTime > 0 && s.act != Act.KNEEL && s.act != Act.DEATH;
    }
}
