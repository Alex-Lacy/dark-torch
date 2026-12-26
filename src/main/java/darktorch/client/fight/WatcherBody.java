package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.WatcherAnimations;
import darktorch.client.WatcherModel;
import darktorch.fight.FightMobs;
import darktorch.fight.Watcher;
import darktorch.fight.Watcher.Act;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Watcher, as still as a statue wherever it's seen: one moment cut out of a step, another each time, and never the moving from one to the next. */
final class WatcherBody {
    private WatcherBody() {}

    private static final String LIGHT = "darktorch:fight/light", DARK = "darktorch:fight/lampblack", FOOT = "darktorch:fight/watcher_foot", HAND = "darktorch:fight/watcher_hand";
    /** The pieces its ring has lost. */
    private static final int GONE = 6;

    static final Played.Look<Watcher> LOOK = new Played.Look<Watcher>("keter/watcher", WatcherModel::createBodyLayer).sized(1, 0)
            .poses(WatcherBody::pose)
            .tint(s -> s.is(Act.SITS) && s.dying < 0 ? 0xFFB4AEA4 : 0xFFE8E0D0)
            .thin(s -> Mth.clamp((s.dying - 0.7f) / 0.3f, 0, 0.95f))
            .reads((e, s) -> {
                boolean shown = s.is(Act.CAUGHT) || s.is(Act.TAKES) || s.is(Act.CHANGES) || s.is(Act.SITS) || s.is(Act.SHOWS) && !e.isInvisible() || s.dying >= 0;
                s.isInvisible = s.isInvisibleToPlayer = !shown;
                // Which moment it is hangs on where it was caught.
                s.more[1] = Mth.sin((float) (e.getX() * 0.7 + e.getZ() * 0.9) * 2.1f);
                // There's no light on it but the shard's, and there's no other here.
                s.lightCoords = 0xF000F0;
            }).shape((parts, s) -> {
                if (s.dying < 0) return;
                // Its ring closes, a piece at a time.
                for (int k = 0; k < GONE; k++) {
                    ModelPart gap = parts.apply("gap" + k);
                    gap.xScale = gap.yScale = gap.zScale = s.dying * 20 > k ? 1 : 0.001f;
                }
                // And then it's only what it's made of.
                float sinks = Mth.clamp((s.dying - 0.5f) / 0.5f, 0, 1);
                parts.apply("frame").y += 9 * sinks * sinks;
            });

    private static AnimationDefinition pose(FightState s) {
        AnimationDefinition walks = s.more[1] > 0 ? WatcherAnimations.STEP_LEFT : WatcherAnimations.STEP_RIGHT, crawls = s.more[1] > 0 ? WatcherAnimations.CRAWL : WatcherAnimations.REACH;
        if (s.dying >= 0) return s.dying < 0.45f ? WatcherAnimations.STAND : WatcherAnimations.FALL;
        if (s.is(Act.SITS)) return WatcherAnimations.SIT;
        if (s.is(Act.TAKES)) return WatcherAnimations.TAKE;
        if (s.is(Act.CHANGES)) return s.form == 1 && s.age > 16 ? crawls : walks;
        return s.form == 1 ? crawls : walks;
    }

    // ---- In the water ----

    /** It as the still pools show it: flat and black, with only its ring alight. */
    static final class Water {
        private static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("fight/watcher_water"), "main");
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/keter/watcher.png"), RING = DarkTorchMod.id("textures/entity/keter/watcher_glow.png");

        private static final class Body extends EntityModel<FightRenderers.PropState> {
            private final KeyframeAnimation left, right, crawl, reach;

            Body(ModelPart root) {
                super(root);
                left = WatcherAnimations.STEP_LEFT.bake(root);
                right = WatcherAnimations.STEP_RIGHT.bake(root);
                crawl = WatcherAnimations.CRAWL.bake(root);
                reach = WatcherAnimations.REACH.bake(root);
            }

            @Override
            public void setupAnim(FightRenderers.PropState s) {
                super.setupAnim(s);
                // Another step each time it has gone so far, and none while it stands.
                boolean one = (Mth.floor((s.at.x + s.at.z) * 1.25) & 1) == 0;
                (s.state == 1 ? one ? crawl : reach : one ? left : right).apply(0, 1);
            }
        }

        private final Body body;

        Water(EntityRendererProvider.Context context) {
            body = new Body(context.bakeLayer(LAYER));
        }

        /**
         * How it stands in the water, from where you're looking: feet to its feet and head towards you. It's laid on the water and not hung under it,
         * because brightwater hides all that's in it.
         */
        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.WATCHER.get() || !s.kind.equals("image")) return false;
            var mc = net.minecraft.client.Minecraft.getInstance();
            Vec3 eye = mc.gameRenderer.mainCamera().position(), to = eye.subtract(s.at).multiply(1, 0, 1);
            double far = Math.max(0.5, to.length()), high = Math.max(0.5, eye.y - s.at.y), all = Math.min(3.6, far * 3.6 / (high + 3.6)), room = 0;
            Vec3 way = to.scale(1 / far);
            while (room < all && mc.level != null && mc.level.getFluidState(BlockPos.containing(s.at.x + way.x * room, s.at.y - 0.3, s.at.z + way.z * room)).isSource()) room += 0.1;
            if (room < 0.3) return true;
            for (int ring = 0; ring < 2; ring++) {
                pose.pushPose();
                // The light in its ring lies over the rest of it.
                pose.translate(0, 0.27f + ring * 0.02f, 0);
                pose.rotate(Axis.YP.rotation((float) Math.atan2(way.x, way.z)));
                pose.scale(1, 0.03f, (float) (room / 3.6));
                pose.rotate(Axis.XP.rotationDegrees(90));
                pose.rotate(Axis.YP.rotationDegrees(180));
                pose.scale(-1, -1, 1);
                pose.translate(0, -1.501f, 0);
                if (ring == 0) collector.submitModel(body, s, pose, body.renderType(SKIN), 0xF000F0, OverlayTexture.NO_OVERLAY, 0xFF1E1C1F, null, s.outlineColor);
                else collector.order(1).submitModel(body, s, pose, RenderTypes.entityTranslucentEmissive(RING), 0xF000F0, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
                pose.popPose();
            }
            return true;
        }
    }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(Water.LAYER, WatcherModel::createBodyLayer);
    }

    // ---- What it leaves ----

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "print" -> print(r, s);
            case "shard" -> shard(r, s);
            case "goal" -> {
                // Where it can be ended.
                r.bright(true).tint(gold(0.75f + 0.25f * Mth.sin(s.age * 0.25f)));
                for (int k = 0; k < 28; k++) r.push().turn(k * 360f / 28 + s.age).move(0, 0.04, 3.4).box(LIGHT, -0.22, 0, -0.05, 0.22, 0.02, 0.05).pop();
                r.plain();
            }
            case "hands" -> {
                float down = Mth.clamp(s.age / 5, 0, 1);
                for (int side = -1; side <= 1; side += 2) {
                    r.push().move(side * 0.55, 0, 0).turn(side * -7).size(1.9f * down, 1, 1.9f * down);
                    pressed(r, HAND, 1, 1, side);
                    r.pop();
                }
            }
            default -> {}
        }
    }

    private static void print(Rig r, FightRenderers.PropState s) {
        int side = (s.state & 1) == 0 ? 1 : -1;
        if (s.state >= 8) {
            // Where they crossed their own way, what was between goes up in gold.
            float t = s.since / 16;
            r.push().move(0, t * 0.5, 0).size(1 - t, 1, 1 - t).bright(true).tint(0xFFFFD98A).box(LIGHT, -0.1, 0.02, -0.2, 0.1, 0.03, 0.2).plain().pop();
            return;
        }
        if (s.state < 2) {
            r.bright(true).tint(0xFF5E5B57).box("darktorch:abyss/packed_ash", -0.1, 0.012, -0.24, 0.1, 0.016, -0.08).box("darktorch:abyss/packed_ash", -0.12, 0.012, -0.03, 0.12, 0.016, 0.24).plain();
            return;
        }
        float fades = 1 - Mth.clamp((s.since - 110) / 50, 0, 1), gold = 1 - Mth.clamp(s.since / 40, 0, 1);
        if (fades <= 0) return;
        r.push().size(0.4f + 0.6f * fades, 1, 0.4f + 0.6f * fades);
        if (s.state < 4) pressed(r, FOOT, 0.74, gold, side);
        else pressed(r, HAND, 0.85, gold, side);
        r.pop();
    }

    private static int gold(float how) {
        int a = (int) (255 * how), g = (int) (217 * how), b = (int) (138 * how);
        return 0xFF000000 | a << 16 | g << 8 | b;
    }

    /** One of its prints, so many blocks square. Both are drawn as its right, with the toes and the fingers away from you. */
    private static void pressed(Rig r, String of, double wide, float gold, int side) {
        fresh(r, gold);
        r.push().turn(180).size((float) wide * -side, 1, (float) wide).move(0, 0.03, 0).lie(of).pop().plain();
    }

    /** A new print is gold, and cools like iron. There's no light in the Court but what's in the prints and the pools. */
    private static void fresh(Rig r, float gold) {
        r.bright(true).tint(gold(0.24f + 0.76f * gold));
    }

    /** What's on a shard: nothing until it's rung, then a line of light down it and a round of it on the ash; and black while it's spent. */
    private static void shard(Rig r, FightRenderers.PropState s) {
        if (s.state == 0) return;
        if (s.state == 2) {
            for (int k = 0; k < 4; k++) r.push().turn(k * 90).tint(0xFF1C1B1A).box(DARK, -0.06, 0.3, 0.5, 0.06, 4.7, 0.51).plain().pop();
            return;
        }
        if (s.state == 4) {
            // Strike it now.
            float beats = 0.72f + 0.28f * Mth.sin(s.age * 0.9f);
            for (int k = 0; k < 4; k++) r.push().turn(k * 90).bright(true).tint(gold(beats)).box(LIGHT, -0.22, 0.1, 0.5, 0.22, 4.9, 0.515).plain().pop();
            // And as far as its light would go, beating.
            for (int k = 0; k < 40; k++) r.push().turn(k * 9).move(0, 0, 4.7 + 0.3 * beats).bright(true).tint(gold(beats)).box(LIGHT, -0.2, 0.02, -0.03, 0.2, 0.026, 0.03).plain().pop();
            return;
        }
        if (s.state == 3) {
            // It's somewhere near.
            float hums = 0.55f + 0.25f * Mth.sin(s.age * 0.3f);
            for (int k = 0; k < 4; k++) r.push().turn(k * 90).bright(true).tint(gold(hums)).box(LIGHT, -0.05, 0.3, 0.5, 0.05, 4.7, 0.51).plain().pop();
            return;
        }
        float t = Mth.clamp(s.since / 5, 0, 1), left = 1 - Mth.clamp((s.since - 104) / 16, 0, 1);
        for (int k = 0; k < 4; k++) r.push().turn(k * 90).bright(true).tint(0xFFFFEDC4).box(LIGHT, -0.16, 0.1, 0.5, 0.16, 4.9, 0.52).plain().pop();
        // As far as its light goes.
        for (int k = 0; k < 40; k++) r.push().turn(k * 9 + s.age * 0.6f).move(0, 0, 5 * t).bright(true).tint(gold(0.35f + 0.65f * left)).box(LIGHT, -0.22, 0.02, -0.05, 0.22, 0.028, 0.05).plain().pop();
    }
}
