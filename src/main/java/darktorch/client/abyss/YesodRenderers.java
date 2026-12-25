package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssNet;
import darktorch.abyss.Lashes;
import darktorch.abyss.mob.Dulcinea;
import darktorch.abyss.mob.YesodMobs;
import darktorch.client.DulcineaAnimations;
import darktorch.client.DulcineaModel;
import darktorch.client.HermitCrabAnimations;
import darktorch.client.HermitCrabModel;
import darktorch.client.MareAnimations;
import darktorch.client.MareModel;
import darktorch.client.MoonHareAnimations;
import darktorch.client.MoonHareModel;
import darktorch.client.SeleniteAnimations;
import darktorch.client.SeleniteModel;
import darktorch.client.TideEelAnimations;
import darktorch.client.TideEelModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** How Yesod's creatures look, and what a sleeper sees. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class YesodRenderers {
    private YesodRenderers() {}

    private static final ModelLayerLocation CRAB = layer("hermit_crab"), HARE = layer("moon_hare"), SELENITE = layer("selenite"), EEL = layer("tide_eel"), MARE = layer("mare"), DULCINEA = layer("dulcinea");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(DarkTorchMod.id(name), "main");
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CRAB, HermitCrabModel::createBodyLayer);
        event.registerLayerDefinition(HARE, MoonHareModel::createBodyLayer);
        event.registerLayerDefinition(SELENITE, SeleniteModel::createBodyLayer);
        event.registerLayerDefinition(EEL, TideEelModel::createBodyLayer);
        event.registerLayerDefinition(MARE, MareModel::createBodyLayer);
        event.registerLayerDefinition(DULCINEA, DulcineaModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(darktorch.abyss.mob.NetzachMobs.HERMIT.get(), c -> new Pet(c, new PetBody(c.bakeLayer(CRAB))));
        event.registerEntityRenderer(YesodMobs.CRAB.get(), c -> new Beast<>(c, new CrabBody(c.bakeLayer(CRAB)), "hermit_crab", 0.6f, YesodRenderers::crab));
        event.registerEntityRenderer(YesodMobs.HARE.get(), c -> new Beast<>(c, new HareBody(c.bakeLayer(HARE)), "moon_hare", 0.4f, YesodRenderers::hare));
        event.registerEntityRenderer(YesodMobs.SELENITE.get(), c -> new Beast<>(c, new SeleniteBody(c.bakeLayer(SELENITE)), "selenite", 0.8f, YesodRenderers::selenite));
        // The ivory gate's copies have no shadow.
        event.registerEntityRenderer(YesodMobs.IVORY_HARE.get(), c -> new Beast<>(c, new HareBody(c.bakeLayer(HARE)), "ivory_hare", 0, YesodRenderers::hare));
        event.registerEntityRenderer(YesodMobs.IVORY_SELENITE.get(), c -> new Beast<>(c, new SeleniteBody(c.bakeLayer(SELENITE)), "ivory_selenite", 0, YesodRenderers::selenite));
        event.registerEntityRenderer(YesodMobs.EEL.get(), c -> new Beast<>(c, new EelBody(c.bakeLayer(EEL)), "tide_eel", 0, YesodRenderers::eel));
        event.registerEntityRenderer(YesodMobs.MARE.get(), c -> new Beast<>(c, new MareBody(c.bakeLayer(MARE)), "mare", 0.7f, YesodRenderers::mare));
        event.registerEntityRenderer(YesodMobs.DULCINEA.get(), Lady::new);
        event.registerEntityRenderer(YesodMobs.ENDERMAN.get(), c -> new EndermanRenderer(c) {
            private static final Identifier SKIN = skin("pale_enderman"), SHINES = skin("pale_enderman_glow");

            {
                model = new Grown.Enderman(c.bakeLayer(Grown.ENDERMAN));
                layers.removeIf(l -> l instanceof net.minecraft.client.renderer.entity.layers.EnderEyesLayer);
                addLayer(NetzachRenderers.glow(this, s -> s.deathTime > 0 ? null : SHINES));
            }

            @Override
            public Identifier getTextureLocation(EndermanRenderState state) {
                return SKIN;
            }
        });
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/yesod/" + name + ".png");
    }

    /** What one of them is doing. The times are milliseconds into it, or less than 0 if it isn't. */
    private static final class Doing extends Ends.State {
        long striking, changing;
        /** Lying still as a stone; on its way; wild with the Moon. */
        boolean still, going, wild;
        /** How far it's drawn above where it is, in blocks, and which way up or down it's pointed. */
        float up, pitch;
    }

    private interface Reads<T> {
        void read(T e, Doing state);
    }

    private static final class Beast<T extends Mob> extends MobRenderer<T, Doing, EntityModel<LivingEntityRenderState>> {
        private final Identifier skin;
        private final Reads<T> reads;

        Beast(EntityRendererProvider.Context context, EntityModel<LivingEntityRenderState> model, String name, float shadow, Reads<T> reads) {
            super(context, model, shadow);
            skin = skin(name);
            this.reads = reads;
            Identifier shines = skin(name + "_glow");
            // The hares' eyes are only lit by a full Moon.
            addLayer(NetzachRenderers.glow(this, s -> s.dying >= 0 || !s.wild ? null : shines));
        }

        @Override
        public Doing createRenderState() {
            return new Doing();
        }

        @Override
        public void extractRenderState(T e, Doing state, float partial) {
            super.extractRenderState(e, state, partial);
            state.striking = state.changing = -1;
            state.up = state.pitch = 0;
            state.still = state.going = false;
            state.wild = true;
            reads.read(e, state);
            // The eel never stops swimming.
            state.readEnds(e, e instanceof YesodMobs.Eel || state.stands() && !state.still && !state.going);
        }

        @Override
        protected void setupRotations(Doing state, PoseStack pose, float bodyRot, float scale) {
            pose.translate(0, state.up, 0);
            super.setupRotations(state, pose, bodyRot, scale);
            if (state.pitch == 0) return;
            pose.translate(0, EEL_MIDDLE, 0);
            pose.rotate(Axis.XP.rotationDegrees(-state.pitch));
            pose.translate(0, -EEL_MIDDLE, 0);
        }

        @Override
        public Identifier getTextureLocation(Doing state) {
            return skin;
        }
    }

    /** Milliseconds since a tick, or -1 if that's longer ago than it lasts. */
    private static long into(Doing state, int began, int lasts) {
        float t = state.ageInTicks - began;
        return t >= 0 && t < lasts ? (long) (t * 50) : -1;
    }

    private static final float EEL_MIDDLE = 0.75f;

    private static void crab(YesodMobs.Crab e, Doing s) {
        float t = s.ageInTicks - e.since;
        s.striking = into(s, e.struck, 15);
        switch (e.does()) {
            case LIES_UNDER -> {
                s.still = true;
                s.up = -1.02f;
            }
            case LIES -> s.still = true;
            case CLIMBS -> {
                s.changing = (long) Math.min(t * 50, 1199);
                s.up = Math.min(0, t / 14 - 1);
            }
            case RISES -> s.changing = (long) Math.min(t * 50, 1199);
            case SETTLES -> s.changing = (long) Math.max(0, 1199 - t * 50);
            default -> {}
        }
    }

    private static void hare(YesodMobs.Hare e, Doing s) {
        s.striking = into(s, e.struck, 19);
        s.wild = e.wild();
        s.changing = (long) ((s.ageInTicks - e.left) * 50);
        s.going = !e.onGround() || s.walkAnimationSpeed > 0.15f;
    }

    private static void selenite(YesodMobs.Selenite e, Doing s) {
        float t = s.ageInTicks - e.since;
        s.striking = into(s, e.struck, 20);
        if (e.does() == YesodMobs.Selenite.Does.EMERGES) s.changing = (long) Math.min(t * 50, 1799);
        else if (e.does() == YesodMobs.Selenite.Does.RETURNS) s.changing = (long) Math.max(0, 1799 - t * 50);
    }

    private static void eel(YesodMobs.Eel e, Doing s) {
        s.striking = into(s, e.struck, 20);
        s.changing = into(s, e.leapt, 36);
        s.up = e.getBbHeight() / 2 - EEL_MIDDLE;
        s.pitch = s.xRot;
    }

    private static void mare(YesodMobs.Mare e, Doing s) {
        s.striking = into(s, e.struck, 24);
        // It starts half a block up, on whoever it was sitting on.
        if (!e.sits()) return;
        s.changing = (long) Math.min(s.ageInTicks * 50, 1359);
        s.up = -0.45f * Math.max(0, 1 - s.ageInTicks / 18);
    }

    private static float going(LivingEntityRenderState s) {
        return Mth.clamp(s.walkAnimationSpeed * 2.5f, 0, 1);
    }

    private static final class CrabBody extends HermitCrabModel {
        private final Ends ends;
        private final KeyframeAnimation hide, up, walk, pinch;

        CrabBody(ModelPart root) {
            super(root);
            ends = new Ends(root, HermitCrabAnimations.DEATH, HermitCrabAnimations.FIDGET);
            hide = HermitCrabAnimations.HIDE.bake(root);
            up = HermitCrabAnimations.GET_UP.bake(root);
            walk = HermitCrabAnimations.WALK.bake(root);
            pinch = HermitCrabAnimations.PINCH.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof Doing s) || ends.dies(s)) return;
            if (s.still) hide.apply(0, 1);
            else if (s.changing >= 0) up.apply(s.changing, 1);
            else if (s.striking >= 0) pinch.apply(s.striking, 1);
            else walk.apply((long) (s.ageInTicks * 70), going(s) * ends.rests(s));
        }
    }

    private static final class HareBody extends MoonHareModel {
        private final Ends ends;
        private final KeyframeAnimation idle, run, mad, kick;
        private final ModelPart head;

        HareBody(ModelPart root) {
            super(root);
            ends = new Ends(root, MoonHareAnimations.DEATH, MoonHareAnimations.FIDGET);
            idle = MoonHareAnimations.IDLE.bake(root);
            run = MoonHareAnimations.RUN.bake(root);
            mad = MoonHareAnimations.MAD.bake(root);
            kick = MoonHareAnimations.KICK.bake(root);
            head = root.createPartLookup().apply("head");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof Doing s) || ends.dies(s)) return;
            if (s.striking >= 0) {
                kick.apply(s.striking, 1);
                return;
            }
            // Each bound starts when it leaves the ground.
            if (s.going) run.apply((s.changing + 330) % 420, 1);
            else (s.wild ? mad : idle).apply((long) (s.ageInTicks * 50), ends.rests(s));
            head.yRot += Mth.clamp(s.yRot, -50, 50) * Mth.DEG_TO_RAD * 0.6f;
        }
    }

    private static final class SeleniteBody extends SeleniteModel {
        private final Ends ends;
        private final KeyframeAnimation emerge, idle, move, strike;
        private final ModelPart head;

        SeleniteBody(ModelPart root) {
            super(root);
            ends = new Ends(root, SeleniteAnimations.DEATH, SeleniteAnimations.FIDGET);
            emerge = SeleniteAnimations.EMERGE.bake(root);
            idle = SeleniteAnimations.IDLE.bake(root);
            move = SeleniteAnimations.MOVE.bake(root);
            strike = SeleniteAnimations.STRIKE.bake(root);
            head = root.createPartLookup().apply("head");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof Doing s) || ends.dies(s)) return;
            if (s.changing >= 0) {
                emerge.apply(s.changing, 1);
                return;
            }
            if (s.striking >= 0) {
                strike.apply(s.striking, 1);
                return;
            }
            long now = (long) (s.ageInTicks * 50);
            idle.apply(now, (1 - going(s)) * ends.rests(s));
            move.apply(now, going(s));
            head.yRot += Mth.clamp(s.yRot, -40, 40) * Mth.DEG_TO_RAD * 0.5f;
        }
    }

    private static final class EelBody extends TideEelModel {
        private final Ends ends;
        private final KeyframeAnimation swim, strike, leap;

        EelBody(ModelPart root) {
            super(root);
            ends = new Ends(root, TideEelAnimations.DEATH, TideEelAnimations.FIDGET);
            swim = TideEelAnimations.SWIM.bake(root);
            strike = TideEelAnimations.STRIKE.bake(root);
            leap = TideEelAnimations.LEAP.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof Doing s) || ends.dies(s)) return;
            if (s.changing >= 0) leap.apply(s.changing, 1);
            else if (s.striking >= 0) strike.apply(s.striking, 1);
            else swim.apply((long) (s.ageInTicks * 50), ends.rests(s));
        }
    }

    private static final class MareBody extends MareModel {
        private final Ends ends;
        private final KeyframeAnimation off, idle, move, strike;
        private final ModelPart head;

        MareBody(ModelPart root) {
            super(root);
            ends = new Ends(root, MareAnimations.DEATH, MareAnimations.FIDGET);
            off = MareAnimations.GET_OFF.bake(root);
            idle = MareAnimations.IDLE.bake(root);
            move = MareAnimations.MOVE.bake(root);
            strike = MareAnimations.STRIKE.bake(root);
            head = root.createPartLookup().apply("head");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof Doing s) || ends.dies(s)) return;
            if (s.changing >= 0) {
                off.apply(s.changing, 1);
                return;
            }
            if (s.striking >= 0) {
                strike.apply(s.striking, 1);
                return;
            }
            long now = (long) (s.ageInTicks * 50);
            idle.apply(now, (1 - going(s)) * ends.rests(s));
            move.apply(now, going(s));
            head.yRot += Mth.clamp(s.yRot, -40, 40) * Mth.DEG_TO_RAD * 0.5f;
        }
    }

    // ---- The girl in the wheat ----

    /** Which of the two this player sees, and how far she is into saying something. */
    private static final class LadyState extends LivingEntityRenderState {
        boolean lady;
        long speaking;
    }

    private static final class LadyBody extends DulcineaModel {
        private final KeyframeAnimation winnow, speak, still;
        private final ModelPart girl, lady;

        LadyBody(ModelPart root) {
            super(root);
            winnow = DulcineaAnimations.WINNOW.bake(root);
            speak = DulcineaAnimations.SPEAK.bake(root);
            still = DulcineaAnimations.LADY.bake(root);
            girl = root.getChild("girl");
            lady = root.getChild("lady");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof LadyState s)) return;
            girl.visible = !s.lady;
            lady.visible = s.lady;
            long now = (long) (s.ageInTicks * 50);
            if (s.lady) still.apply(now, 1);
            else if (s.speaking >= 0) speak.apply(s.speaking, 1);
            else winnow.apply(now, 1);
        }
    }

    private static final class Lady extends MobRenderer<Dulcinea, LadyState, LadyBody> {
        private static final Identifier SKIN = skin("dulcinea"), GLOW = skin("dulcinea_glow");

        Lady(EntityRendererProvider.Context context) {
            super(context, new LadyBody(context.bakeLayer(DULCINEA)), 0.4f);
            // Lit by nothing but herself, or half her face would be in shadow.
            addLayer(new RenderLayer<>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LadyState state, float yRot, float xRot) {
                    if (state.lady && !state.isInvisible) collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.eyes(GLOW), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            });
        }

        @Override
        public LadyState createRenderState() {
            return new LadyState();
        }

        @Override
        public void extractRenderState(Dulcinea e, LadyState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.lady = Lashes.lady(Lashes.mine, e.level(), e.blockPosition());
            float t = state.ageInTicks - e.spoke;
            state.speaking = t >= 0 && t < Dulcinea.SPEAKS ? (long) (t * 50) : -1;
        }

        @Override
        public Identifier getTextureLocation(LadyState state) {
            return SKIN;
        }
    }

    // ---- Dreams ----

    private static final long SHOWN = 5000, FADE = 700;
    private static AbyssNet.Dream now;
    private static long since;

    @SubscribeEvent
    public static void overlay(RegisterGuiLayersEvent event) {
        darktorch.abyss.YourBook.show = pages -> Minecraft.getInstance().gui.setScreen(new net.minecraft.client.gui.screens.inventory.BookViewScreen(new net.minecraft.client.gui.screens.inventory.BookViewScreen.BookAccess(pages)));
        AbyssNet.dream = d -> {
            now = d;
            since = System.currentTimeMillis();
        };
        event.registerAbove(VanillaGuiLayers.SLEEP_OVERLAY, DarkTorchMod.id("dream"), (g, delta) -> {
            if (now == null) return;
            long at = System.currentTimeMillis() - since;
            if (at > SHOWN || Minecraft.getInstance().level == null) {
                now = null;
                return;
            }
            float shut = Math.clamp(Math.min(at, SHOWN - at) / (float) FADE, 0, 1), seen = Math.clamp(Math.min(at - FADE, SHOWN - FADE / 2f - at) / (float) FADE, 0, 1);
            int w = g.guiWidth(), h = g.guiHeight();
            g.fill(0, 0, w, h, (int) (shut * 255) << 24 | 0x08060F);
            if (seen <= 0) return;
            int high = Math.min(h * 3 / 4, w * 9 / 16 * 3 / 4), wide = high * 16 / 9, x = (w - wide) / 2, y = (h - high) / 2;
            // What it came through: horn is brown and you can nearly see through it, ivory is white.
            int[] rim = now.horn() ? new int[] {0x5A3A1E, 0x8A5E34, 0xB98A56} : new int[] {0xA89E88, 0xD8D0BC, 0xF6F1E4};
            for (int k = 0; k < 3; k++) g.fill(x - 7 + k * 2, y - 7 + k * 2, x + wide + 7 - k * 2, y + high + 7 - k * 2, (int) (seen * 255) << 24 | rim[k]);
            g.blit(RenderPipelines.GUI_TEXTURED, DarkTorchMod.id("textures/gui/dream/" + now.of() + ".png"), x, y, 0, 0, wide, high, wide, high, (int) (seen * 255) << 24 | 0xFFFFFF);
        });
    }

    /** The Hermit, a crab of your own: the wild crab's body with whatever block it wears in place of its stone. */
    static final class PetState extends LivingEntityRenderState {
        final net.minecraft.client.renderer.block.BlockModelRenderState shell = new net.minecraft.client.renderer.block.BlockModelRenderState();
        boolean shut;
    }

    private static final class PetBody extends HermitCrabModel {
        private final KeyframeAnimation hide, walk;

        PetBody(ModelPart root) {
            super(root);
            hide = HermitCrabAnimations.HIDE.bake(root);
            walk = HermitCrabAnimations.WALK.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            // Its own shell is the block it wears, or nothing.
            root().getChild("shell").visible = false;
            if (state instanceof PetState s && s.shut) hide.apply(0, 1);
            else walk.apply((long) (state.ageInTicks * 70), going(state));
        }
    }

    private static final class Pet extends MobRenderer<darktorch.relic.HermitCrab, PetState, EntityModel<LivingEntityRenderState>> {
        private final net.minecraft.client.renderer.block.BlockModelResolver blocks;

        Pet(EntityRendererProvider.Context context, PetBody model) {
            super(context, model, 0.6f);
            blocks = context.getBlockModelResolver();
            addLayer(new net.minecraft.client.renderer.entity.layers.RenderLayer<>(this) {
                @Override
                public void submit(PoseStack pose, net.minecraft.client.renderer.SubmitNodeCollector collector, int light, PetState state, float yRot, float xRot) {
                    if (state.shell.isEmpty()) return;
                    pose.pushPose();
                    getParentModel().root().getChild("shell").translateAndRotate(pose);
                    pose.scale(-1, -1, 1);
                    pose.translate(-0.5f, -0.5f, -0.5f);
                    state.shell.submit(pose, collector, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, state.outlineColor);
                    pose.popPose();
                }
            });
        }

        @Override
        public PetState createRenderState() {
            return new PetState();
        }

        @Override
        public void extractRenderState(darktorch.relic.HermitCrab e, PetState state, float partial) {
            super.extractRenderState(e, state, partial);
            state.shut = e.shut();
            var b = e.wears();
            if (b != null) blocks.update(state.shell, b, net.minecraft.client.renderer.entity.EndermanRenderer.BLOCK_DISPLAY_CONTEXT);
            else state.shell.clear();
        }

        @Override
        public net.minecraft.resources.Identifier getTextureLocation(PetState state) {
            return skin("hermit_crab");
        }
    }
}
