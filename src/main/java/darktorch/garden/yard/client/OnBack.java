package darktorch.garden.yard.client;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.client.YardChildModel;
import darktorch.garden.yard.Carry;
import darktorch.garden.yard.Part;
import darktorch.garden.yard.YardChild;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.level.LightLayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/** A child on her owner's back: small, tucked up behind their shoulders, and looking about her. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class OnBack extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final ContextKey<YardChildRenderer.State> CHILD = new ContextKey<>(DarkTorchMod.id("garden_yard_carried"));
    /** How big she is there, how far down the back her feet are and how far behind it her middle is, in units; and further if there's something on their chest. */
    private static final float SIZE = 0.62f, FEET = 10.5f, BEHIND = 7.8f, CLEAR = 1;
    /** Ticks a shake of the head lasts, and the light it's too dark for her under (open ground at midnight is 4). */
    private static final int SHAKES = 20, ACTS = 40, DARK = 5;

    private final YardChildRenderer.Body child, band;

    private OnBack(RenderLayerParent<AvatarRenderState, PlayerModel> parent, YardChildRenderer.Body child, YardChildRenderer.Body band) {
        super(parent);
        this.child = child;
        this.band = band;
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            AvatarRenderer<AbstractClientPlayer> player = event.getPlayerRenderer(skin);
            var bake = event.getContext();
            if (player != null) player.addLayer(new OnBack(player, new YardChildRenderer.Body(bake.bakeLayer(YardChildRenderer.LAYER), false), new YardChildRenderer.Body(bake.bakeLayer(YardChildRenderer.LAYER), true)));
        }
    }

    @SubscribeEvent
    static void states(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
                Carry.Carried c = avatar instanceof Player p ? Carry.looks(p) : null;
                state.setRenderData(CHILD, c == null ? null : of(avatar, c, state));
            }
        });
    }

    /** All that can be seen of her that's hers, wherever she is. */
    static void looks(YardChildRenderer.State s, Carry.Carried c) {
        s.freed = c.freed();
        s.face = c.face();
        s.build = c.lean();
        s.stone = c.stone();
        s.calling = YardChild.unpacked(c.smock() & 15);
        s.trim = YardChild.unpacked(c.smock() >> 4);
        for (Part.Place p : Part.Place.values()) {
            s.worn[p.ordinal()] = c.worn(p);
            s.size[p.ordinal()] = c.size(p);
        }
    }

    private static YardChildRenderer.State of(Avatar on, Carry.Carried c, AvatarRenderState player) {
        YardChildRenderer.State s = new YardChildRenderer.State();
        s.ageInTicks = player.ageInTicks;
        s.act = s.was = ActMoves.RIDE;
        s.into = s.wasInto = player.ageInTicks;
        s.rides = true;
        looks(s, c);
        s.seat = c.plinth();
        s.duck = on.hurtTime <= 0 ? 0 : Mth.sin(Mth.clamp((on.hurtTime - player.partialTick) / 10, 0, 1) * Mth.PI);
        boolean dark = on.level().getBrightness(LightLayer.BLOCK, on.blockPosition()) < DARK && on.level().getRawBrightness(on.blockPosition(), on.level().getSkyDarken()) < DARK;
        s.hide = dark && c.worn(Part.Place.HEAD) != Part.SCARF ? 1 : 0;
        float since = c.refused() < 0 ? SHAKES : on.level().getGameTime() - c.refused() + player.partialTick;
        s.shake = since >= 0 && since < SHAKES ? since * 16 / SHAKES : -1;
        float doing = c.act() == 0 ? ACTS : on.level().getGameTime() - c.since() + player.partialTick;
        if (doing >= 0 && doing < ACTS) {
            s.act = c.act();
            s.into = doing;
        } else if (doing >= ACTS && doing < ACTS + 3) {
            s.was = c.act();
            s.wasInto = doing;
            s.into = doing - ACTS;
        }
        return s;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState player, float yRot, float xRot) {
        YardChildRenderer.State s = player.getRenderData(CHILD);
        if (s == null || player.isInvisible) return;
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        pose.translate(0, (FEET - 24 * SIZE) / 16, (BEHIND + (player.chestEquipment.isEmpty() ? 0 : CLEAR)) / 16);
        pose.scale(SIZE, SIZE, SIZE);
        collector.submitModel(child, s, pose, YardChildRenderer.skin(s), light, OverlayTexture.NO_OVERLAY, player.outlineColor);
        collector.order(1).submitModel(band, s, pose, RenderTypes.entityCutout(YardChildRenderer.skin(s)), light, LivingEntityRenderer.getOverlayCoords(player, 0), YardChildRenderer.tone(s), null, player.outlineColor);
        RenderType glows = YardChildRenderer.glow(s);
        if (glows != null) collector.order(2).submitModel(child, s, pose, glows, light, OverlayTexture.NO_OVERLAY, -1, null, player.outlineColor);
        pose.popPose();
    }
}
