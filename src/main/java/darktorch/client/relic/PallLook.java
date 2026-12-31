package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.relic.Pall;
import darktorch.relic.Relics;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/** The living under a Pall: the cloth comes down in their shape, and stays. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class PallLook {
    private PallLook() {}

    /** A cloth over somebody, which throw it's from, and the way they faced. */
    private record Lying(PallCloth cloth, long since, float turn) {}

    private record Shown(Lying lying, float age, int ground) {}

    private static final Map<LivingEntity, Lying> OVER = new WeakHashMap<>();
    private static final ContextKey<Shown> SHOWN = new ContextKey<>(DarkTorchMod.id("palled"));

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Relics.THROWN_PALL.get(), c -> new ThrownItemRenderer<>(c, 1.6f, false));
    }

    @SubscribeEvent
    static void leaves(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        OVER.clear();
        darktorch.abyss.CoveredBlock.forget();
    }

    /** Its hem takes the colour of the ground it lies on. */
    @SubscribeEvent
    static void tints(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(java.util.List.of(new net.minecraft.client.color.block.BlockTintSource() {
            @Override
            public int color(net.minecraft.world.level.block.state.BlockState state) {
                return 0xFF8A8A8A;
            }

            @Override
            public int colorInWorld(net.minecraft.world.level.block.state.BlockState state, net.minecraft.client.renderer.block.BlockAndTintGetter level, net.minecraft.core.BlockPos pos) {
                var ground = level.getBlockState(pos.below());
                if (ground.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)) return net.minecraft.client.renderer.BiomeColors.getAverageGrassColor(level, pos) | 0xFF000000;
                // (A floor's black stone is darker on a map than underfoot.)
                return net.minecraft.util.ARGB.srgbLerp(0.4f, ground.getMapColor(level, pos.below()).col | 0xFF000000, 0xFF8A8A8A);
            }
        }), darktorch.abyss.AbyssBlocks.COVERED.get());
    }

    /** Cut to their shape once, as it's thrown, and not while they're being drawn. */
    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        var level = Minecraft.getInstance().level;
        if (level == null) {
            OVER.clear();
            return;
        }
        for (var e : level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity who) || !who.hasData(Relics.PALLED)) continue;
            long since = Pall.over(who).since();
            Lying is = OVER.get(who);
            if (since < 0) OVER.remove(who);
            else if (is == null || is.since != since) OVER.put(who, new Lying(PallCloth.over(who), since, who.yBodyRot));
        }
    }

    @SubscribeEvent
    static void states(RegisterRenderStateModifiersEvent event) {
        event.<LivingEntity, LivingEntityRenderState>registerEntityModifier(new com.google.common.reflect.TypeToken<LivingEntityRenderer<? extends LivingEntity, ? extends LivingEntityRenderState, ?>>() {}, (e, state) -> {
            Lying is = OVER.get(e);
            if (is == null || !Pall.covered(e)) return;
            var mc = Minecraft.getInstance();
            float age = mc.level.getGameTime() - is.since + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            state.setRenderData(SHOWN, new Shown(is, age, PallCloth.ground(mc.level, e.getBlockPosBelowThatAffectsMyMovement())));
        });
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    static void drawn(RenderLivingEvent.Pre<?, ?, ?> event) {
        LivingEntityRenderState state = event.getRenderState();
        Shown s = state.getRenderData(SHOWN);
        if (s == null) return;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.rotate(Axis.YP.rotationDegrees(-s.lying.turn));
        boolean there = s.lying.cloth.draw(pose, event.getSubmitNodeCollector(), s.age, state.lightCoords, s.ground);
        pose.popPose();
        if (there && s.lying.cloth.hides(s.age)) event.setCanceled(true);
    }
}
