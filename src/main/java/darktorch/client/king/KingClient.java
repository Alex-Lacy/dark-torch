package darktorch.client.king;

import darktorch.DarkTorchMod;
import darktorch.client.KingOfTithesAnimations;
import darktorch.client.KingOfTithesModel;
import darktorch.king.CofferMenu;
import darktorch.king.King;
import darktorch.king.KingOfTithes;
import darktorch.king.Worth;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** How the King of Tithes and his Coffer look: his model and movements, and the Coffer's screen with its Offer button. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class KingClient {
    private KingClient() {}

    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("king_of_tithes"), "main");

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, KingOfTithesModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(King.KING.get(), Draw::new);
    }

    @SubscribeEvent
    static void screens(RegisterMenuScreensEvent event) {
        // The Coffer's screen is a chest's screen, which only knows the chest's menu.
        @SuppressWarnings("unchecked")
        net.minecraft.world.inventory.MenuType<net.minecraft.world.inventory.ChestMenu> type = (net.minecraft.world.inventory.MenuType<net.minecraft.world.inventory.ChestMenu>) (net.minecraft.world.inventory.MenuType<?>) King.COFFER_MENU.get();
        event.register(type, (net.minecraft.world.inventory.ChestMenu menu, Inventory inventory, Component title) -> new CofferScreen((CofferMenu) menu, inventory, title));
    }

    static final class State extends LivingEntityRenderState {
        int action, last, form;
        float age, lastAge, walk, walkTime;
        boolean bare;
    }

    /** His movements, blended one into the next. */
    static final class Moves extends KingOfTithesModel {
        private static final float BLEND = 5;
        private final ModelPart storm;
        private final KeyframeAnimation sit, rise, idle, walk, call, sweep, stormy;

        Moves(ModelPart root) {
            super(root);
            storm = root.getChild("storm");
            sit = bake(root, KingOfTithesAnimations.SIT);
            rise = bake(root, KingOfTithesAnimations.RISE);
            idle = bake(root, KingOfTithesAnimations.IDLE);
            walk = bake(root, KingOfTithesAnimations.WALK);
            call = bake(root, KingOfTithesAnimations.CALL);
            sweep = bake(root, KingOfTithesAnimations.SWEEP);
            stormy = bake(root, KingOfTithesAnimations.STORM);
        }

        private static KeyframeAnimation bake(ModelPart root, AnimationDefinition move) { return move.bake(root); }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            resetPose();
            State s = (State) state;
            boolean seated = s.action == KingOfTithes.SEATED || s.action == KingOfTithes.GATHER;
            drift(storm, s.ageInTicks / 20f, s.walk, seated ? 1 : 0);
            // In his last form the storm has gone out of him; while his clouds are over the hall, they're not round him.
            storm.visible = s.form < 3 && !s.bare;
            float k = Mth.clamp(s.age / BLEND, 0, 1);
            if (k < 1) play(s, s.last, s.lastAge + s.age, 1 - k);
            play(s, s.action, s.age, k);
        }

        private void play(State s, int action, float age, float weight) {
            switch (action) {
                case KingOfTithes.GATHER, KingOfTithes.SEATED -> at(sit, s.ageInTicks, weight);
                case KingOfTithes.RISE -> at(rise, age, weight);
                case KingOfTithes.WALKING, KingOfTithes.TO_THRONE, KingOfTithes.STRIDING -> at(walk, s.walkTime, weight);
                case KingOfTithes.SWEEPING, KingOfTithes.GROUNDING -> at(sweep, age, weight);
                case KingOfTithes.RECKONING, KingOfTithes.ANOINTING, KingOfTithes.DEMANDING, KingOfTithes.SUMMONING -> at(call, age, weight);
                case KingOfTithes.STORM_BREAKS -> at(stormy, age, weight);
                default -> {
                    at(idle, s.ageInTicks, weight * (1 - s.walk));
                    if (s.walk > 0) at(walk, s.walkTime, weight * s.walk);
                }
            }
        }

        private static void at(KeyframeAnimation move, float ticks, float weight) {
            if (weight > 0) move.apply((long) (ticks * 50), weight);
        }
    }

    static final class Draw extends MobRenderer<KingOfTithes, LivingEntityRenderState, KingOfTithesModel> {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/chesed/king_of_tithes.png");
        private static final Identifier GLOW = DarkTorchMod.id("textures/entity/chesed/king_of_tithes_glow.png");

        Draw(EntityRendererProvider.Context context) {
            super(context, new Moves(context.bakeLayer(LAYER)), 1.4f);
            addLayer(new RenderLayer<>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                    if (state.isInvisible) return;
                    collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(GLOW), light,
                            OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
                }
            });
        }

        @Override public Identifier getTextureLocation(LivingEntityRenderState state) { return SKIN; }
        @Override public LivingEntityRenderState createRenderState() { return new State(); }

        @Override
        public void extractRenderState(KingOfTithes king, LivingEntityRenderState state, float partial) {
            super.extractRenderState(king, state, partial);
            State s = (State) state;
            s.action = king.action();
            s.last = king.lastAction();
            s.age = king.actionAge(partial);
            s.lastAge = king.lastActionAge();
            s.form = king.form();
            s.bare = king.bare();
            s.walk = Mth.clamp(state.walkAnimationSpeed * 1.5f, 0, 1);
            s.walkTime = state.walkAnimationPos * 0.5f;
        }

        @Override protected float getFlipDegrees() { return 0; }

        /** His clouds reach far round him. */
        @Override protected AABB getBoundingBoxForCulling(KingOfTithes king, float partial) { return super.getBoundingBoxForCulling(king, partial).inflate(3); }
    }

    /** The Coffer's screen: a chest's 27 places, what the offering is called, and the Offer button. */
    static final class CofferScreen extends ContainerScreen {
        private final CofferMenu coffer;

        CofferScreen(CofferMenu menu, Inventory inventory, Component title) {
            super(menu, inventory, title);
            coffer = menu;
        }

        @Override
        protected void init() {
            super.init();
            addRenderableWidget(Button.builder(Component.translatable("gui.darktorch.tithe.offer"), b -> {
                var mc = Minecraft.getInstance();
                if (mc.gameMode != null) mc.gameMode.handleInventoryButtonClick(coffer.containerId, 0);
            }).bounds(leftPos + imageWidth - 58, topPos + 3, 52, 12).build());
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
            super.extractLabels(g, mouseX, mouseY);
            int worth = coffer.worth();
            if (coffer.getContainer().isEmpty()) return;
            Worth.Word w = Worth.word(worth);
            g.text(font, Component.translatable("gui.darktorch.tithe.worth", w.title(), worth), inventoryLabelX + 60, inventoryLabelY, w == Worth.Word.INSULT ? 0xFFB03030 : 0xFF6A4A10, false);
        }
    }
}
