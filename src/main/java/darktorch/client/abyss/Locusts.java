package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.LocustSwarm;
import darktorch.client.LocustAnimations;
import darktorch.client.LocustModel;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The Swarm close to: the ones near enough to have legs, on the wing and on the ground. Further off they're specks (NetzachSky). */
final class Locusts {
    private Locusts() {}

    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("locust"), "main");
    /** How far off they still have legs, how many of those there are, and how many places on the ground are looked at for the ones that feed. */
    private static final double NEAR = 13;
    private static final int FLYING = 260, PATCH = 13;

    static void draw(SubmitNodeCollector to, PoseStack pose, Vec3 cam, Vec3 swarm, double time) {
        ClientLevel level = Minecraft.getInstance().level;
        double off = swarm.distanceTo(cam);
        if (level == null || off > LocustSwarm.WIDE + NEAR) return;
        Body[] flying = bodies(LocustAnimations.FLY), feeding = bodies(LocustAnimations.EAT);
        for (int k = 0; k < flying.length; k++) {
            // Tenths of a second apart, so that no two beside each other beat together.
            flying[k].at(time + k * 1.4);
            feeding[k].at(time + k * 3.6);
        }
        BlockPos eye = BlockPos.containing(cam);
        int light = net.minecraft.util.LightCoordsUtil.pack(level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, eye), level.getBrightness(net.minecraft.world.level.LightLayer.SKY, eye));
        to.submitCustomGeometry(pose, RenderTypes.entityCutout(NetzachRenderers.skin("locust")), (p, out) -> {
            PoseStack own = new PoseStack();
            own.last().set(p);
            Random r = new Random(41);
            for (int k = 0; k < FLYING; k++) {
                double box = NEAR * 2, speed = 0.24 + 0.2 * r.nextDouble(), sway = r.nextDouble() * 60;
                double x = wrap(r.nextDouble() * box + time * speed - cam.x, box), y = wrap(r.nextDouble() * box + Math.sin(time * 0.13 + sway) * 1.4 - cam.y, box), z = wrap(r.nextDouble() * box + Math.sin(time * 0.09 + sway) * 1.7 - cam.z, box);
                double d = Math.sqrt(x * x + y * y + z * z);
                if (d < 0.9 || d > NEAR || inside(cam, swarm, x, y, z) <= 0) continue;
                own.pushPose();
                own.translate(x, y, z);
                own.rotate(Axis.YP.rotationDegrees(-90 + (float) Math.sin(time * 0.09 + sway) * 24));
                own.rotate(Axis.XP.rotationDegrees((float) Math.cos(time * 0.13 + sway) * 14));
                flying[k & 3].draw(own, out, light, 0.9f);
                own.popPose();
            }
            // By the dozen, on whatever's under them.
            BlockPos mid = BlockPos.containing(cam);
            for (int i = -PATCH; i <= PATCH; i++) for (int j = -PATCH; j <= PATCH; j++) {
                int bx = mid.getX() + i, bz = mid.getZ() + j, h = Mth.murmurHash3Mixer(bx * 31 + bz * 7919);
                if ((h & 3) != 0 || i * i + j * j > PATCH * PATCH) continue;
                double top = floor(level, bx, mid.getY() + 3, bz);
                if (Double.isNaN(top)) continue;
                double x = bx + 0.2 + (h >> 4 & 15) / 25.0 - cam.x, y = top - cam.y, z = bz + 0.2 + (h >> 8 & 15) / 25.0 - cam.z;
                if (inside(cam, swarm, x, y, z) <= 0) continue;
                own.pushPose();
                own.translate(x, y, z);
                own.rotate(Axis.YP.rotationDegrees(h >> 12 & 511));
                feeding[h >> 20 & 3].draw(own, out, light, 0.9f);
                own.popPose();
            }
        });
    }

    private static double inside(Vec3 cam, Vec3 swarm, double x, double y, double z) {
        double a = (cam.x + x - swarm.x) / LocustSwarm.WIDE, b = (cam.y + y - swarm.y) / LocustSwarm.HIGH, c = (cam.z + z - swarm.z) / LocustSwarm.WIDE;
        return 1 - (a * a + b * b + c * c);
    }

    /** The top of the first thing that could be stood on, going down. */
    private static double floor(ClientLevel level, int x, int from, int z) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(x, from, z);
        boolean open = false;
        for (int k = 0; k < 14; k++, at.move(0, -1, 0)) {
            BlockState s = level.getBlockState(at);
            var shape = s.isAir() ? null : s.getCollisionShape(level, at);
            if (shape == null || shape.isEmpty()) open = true;
            else if (open) return at.getY() + shape.max(net.minecraft.core.Direction.Axis.Y);
        }
        return Double.NaN;
    }

    private static double wrap(double v, double box) {
        return v - Math.floor(v / box + 0.5) * box;
    }

    private static final class Body {
        private final net.minecraft.client.model.geom.ModelPart root;
        private final net.minecraft.client.animation.KeyframeAnimation does;

        Body(AnimationDefinition does) {
            root = Minecraft.getInstance().getEntityModels().bakeLayer(LAYER);
            this.does = does.bake(root);
        }

        void at(double ticks) {
            root.getAllParts().forEach(net.minecraft.client.model.geom.ModelPart::resetPose);
            does.apply((long) (ticks * 50), 1);
        }

        void draw(PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer out, int light, float size) {
            pose.scale(-size, -size, size);
            pose.translate(0, -1.501f, 0);
            root.render(pose, out, light, OverlayTexture.NO_OVERLAY);
        }
    }

    private static Body[] fly, eat;
    private static Object of;

    /** Four of each, at four points in what they're doing. Made again when the models are loaded again. */
    private static Body[] bodies(AnimationDefinition does) {
        Object now = Minecraft.getInstance().getEntityModels();
        if (of != now || fly == null) {
            of = now;
            fly = new Body[4];
            eat = new Body[4];
            for (int k = 0; k < 4; k++) {
                fly[k] = new Body(LocustAnimations.FLY);
                eat[k] = new Body(LocustAnimations.EAT);
            }
        }
        return does == LocustAnimations.FLY ? fly : eat;
    }
}
