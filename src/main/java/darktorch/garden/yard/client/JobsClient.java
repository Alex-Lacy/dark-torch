package darktorch.garden.yard.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.YardCastleAnimations;
import darktorch.client.YardCastleModel;
import darktorch.client.YardMarkAnimations;
import darktorch.client.YardMarkModel;
import darktorch.garden.yard.Castle;
import darktorch.garden.yard.Mark;
import darktorch.garden.yard.YardToys;
import java.util.function.Function;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

/** How what the children leave about the yard is drawn, a castle and the mark to beat, and what a note of theirs sounds like with quiet sounds on: a tap, and the bell soft. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class JobsClient {
    private JobsClient() {}

    private static final ModelLayerLocation CASTLE = new ModelLayerLocation(DarkTorchMod.id("garden_yard_castle"), "main"), MARK = new ModelLayerLocation(DarkTorchMod.id("garden_yard_mark"), "main");
    /** As a child's smock-band is, from the heaviest to the lightest. */
    private static final int[] TONES = {0xFF2B2827, 0xFF4B4745, 0xFF6C6764, 0xFF95908B, 0xFFBDB8B2, 0xFFDEDAD4, 0xFFFFFFFF};

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CASTLE, YardCastleModel::createBodyLayer);
        event.registerLayerDefinition(MARK, YardMarkModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(YardToys.CASTLE.get(), Sand::new);
        event.registerEntityRenderer(YardToys.MARK.get(), Stick::new);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void sound(PlaySoundEvent e) {
        SoundInstance s = e.getOriginalSound();
        String of = s.getIdentifier().getPath();
        boolean bell = of.equals("garden_yard.ring");
        if (!bell && !of.startsWith("garden_yard.note.") || !YardSettings.quiet()) return;
        e.setSound(new SimpleSoundInstance((bell ? SoundEvents.NOTE_BLOCK_BELL.value() : SoundEvents.STONE_HIT).location(), s.getSource(), 0.15f, bell ? 0.9f : 1.4f, RandomSource.create(), false, 0, SoundInstance.Attenuation.LINEAR, s.getX(), s.getY(), s.getZ(), false));
    }

    static final class State extends LivingEntityRenderState {
        int size, tone, since;
        boolean red, flat;
        float yaw, into;
    }

    /** Everything of it but the cloth, or only that, which takes her colour. */
    private static void only(ModelPart root, boolean cloth, String... of) {
        Function<String, ModelPart> named = root.createPartLookup();
        root.getAllParts().forEach(p -> p.skipDraw = cloth);
        for (String n : of) named.apply(n).skipDraw = !cloth;
    }

    private static final class CastleBody extends YardCastleModel {
        private final KeyframeAnimation grow, plant, flutter, flat;
        private final ModelPart flag;
        private final ModelPart[] sizes;

        CastleBody(ModelPart root, boolean cloth) {
            super(root);
            only(root, cloth, "flag_cloth", "flag_end");
            grow = YardCastleAnimations.GROW.bake(root);
            plant = YardCastleAnimations.PLANT.bake(root);
            flutter = YardCastleAnimations.FLUTTER.bake(root);
            flat = YardCastleAnimations.FLAT.bake(root);
            Function<String, ModelPart> named = root.createPartLookup();
            flag = named.apply("flag");
            sizes = new ModelPart[] {named.apply("castle_1"), named.apply("castle_2"), named.apply("castle_3")};
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            State s = (State) state;
            for (int i = 0; i < 3; i++) sizes[i].visible = i == Mth.clamp(s.size, 1, 3) - 1;
            flag.visible = s.size >= 3;
            long ms = (long) (s.into * 50);
            if (s.flat) {
                flat.apply(ms, 1);
                return;
            }
            if (s.into < 10) grow.apply(ms, 1);
            if (s.size < 3) return;
            if (s.into < 10) plant.apply(ms, 1);
            else flutter.apply((long) (s.ageInTicks * 50), 1);
        }
    }

    private static final class MarkBody extends YardMarkModel {
        private final KeyframeAnimation plant, flutter;

        MarkBody(ModelPart root, boolean cloth) {
            super(root);
            only(root, cloth, "mark_rag", "rag_end");
            plant = YardMarkAnimations.PLANT.bake(root);
            flutter = YardMarkAnimations.FLUTTER.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (state.ageInTicks < 8) plant.apply((long) (state.ageInTicks * 50), 1);
            else flutter.apply((long) (state.ageInTicks * 50), 1);
        }
    }

    private static void upright(PoseStack pose, float yaw) {
        pose.rotate(Axis.YP.rotationDegrees(180 - yaw));
        pose.scale(-1, -1, 1);
        pose.translate(0, -1.501f, 0);
    }

    private static final class Sand extends EntityRenderer<Castle, State> {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/garden_yard/castle.png"), RED = DarkTorchMod.id("textures/entity/garden_yard/castle_red.png");
        private final CastleBody body, cloth;

        Sand(EntityRendererProvider.Context context) {
            super(context);
            body = new CastleBody(context.bakeLayer(CASTLE), false);
            cloth = new CastleBody(context.bakeLayer(CASTLE), true);
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(Castle c, State s, float partial) {
            super.extractRenderState(c, s, partial);
            s.size = c.size();
            s.tone = c.tone();
            s.red = c.red();
            s.flat = c.flat();
            s.into = c.since() + partial;
            s.yaw = c.getYRot();
        }

        @Override
        public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            Identifier skin = s.red ? RED : SKIN;
            pose.pushPose();
            upright(pose, s.yaw);
            collector.submitModel(body, s, pose, skin, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            if (s.size >= 3) collector.order(1).submitModel(cloth, s, pose, RenderTypes.entityCutout(skin), s.lightCoords, OverlayTexture.NO_OVERLAY, TONES[Mth.clamp(s.tone, 0, 6)], null, s.outlineColor);
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }
    }

    private static final class Stick extends EntityRenderer<Mark, State> {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/garden_yard/mark.png");
        private final MarkBody body, cloth;

        Stick(EntityRendererProvider.Context context) {
            super(context);
            body = new MarkBody(context.bakeLayer(MARK), false);
            cloth = new MarkBody(context.bakeLayer(MARK), true);
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(Mark m, State s, float partial) {
            super.extractRenderState(m, s, partial);
            s.tone = m.tone();
            s.yaw = m.getYRot();
        }

        @Override
        public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            upright(pose, s.yaw);
            collector.submitModel(body, s, pose, SKIN, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            collector.order(1).submitModel(cloth, s, pose, RenderTypes.entityCutout(SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, TONES[Mth.clamp(s.tone, 0, 6)], null, s.outlineColor);
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }
    }
}
