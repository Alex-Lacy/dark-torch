package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.Doorkeeper;
import darktorch.abyss.mob.Doorkeeper.Act;
import darktorch.abyss.mob.LightDoor;
import darktorch.client.DoorkeeperAnimations;
import darktorch.client.DoorkeeperModel;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The Doorkeeper, the light it carries, and the doors it comes through. */
final class DoorkeeperRenderer extends MobRenderer<Doorkeeper, DoorkeeperRenderer.State, DoorkeeperModel> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("doorkeeper"), "main");
    private static final Identifier SKIN = skin("doorkeeper"), GOLD = skin("doorkeeper_glow"), WHITE = skin("doorkeeper_glow_white");
    /** Rays round the edge of the light, and the colours it burns. */
    private static final int RAYS = 40;
    private static final int[] AMBER = {255, 190, 84}, PALE = {226, 234, 255};

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/tiferet/" + name + ".png");
    }

    static final class State extends LivingEntityRenderState {
        Act act = Act.SEEK;
        float age, open, dying;
        boolean dark, white, bent, hidden;
        /** The lantern, and where each ray ends, from the feet: the edge of the light, then a ring halfway in, then the middle. */
        Vec3 lantern = Vec3.ZERO;
        final Vec3[] ends = new Vec3[RAYS * 2 + 1];
        /** How bright it still is where each ray ends: something if it lies on a wall, and nothing where it's run out. */
        final float[] lies = new float[RAYS * 2 + 1];
    }

    static final class Body extends DoorkeeperModel {
        private final KeyframeAnimation idle, walk, stare, staff, flash, lights, shutter, door, death;
        private final ModelPart lid;

        Body(ModelPart root) {
            super(root);
            idle = DoorkeeperAnimations.IDLE.bake(root);
            walk = DoorkeeperAnimations.WALK.bake(root);
            stare = DoorkeeperAnimations.STARE.bake(root);
            staff = DoorkeeperAnimations.STAFF_BLOW.bake(root);
            flash = DoorkeeperAnimations.FLASH.bake(root);
            lights = DoorkeeperAnimations.LIGHTS_OUT.bake(root);
            shutter = DoorkeeperAnimations.SHUTTER.bake(root);
            door = DoorkeeperAnimations.DOOR_BLOW.bake(root);
            death = DoorkeeperAnimations.DEATH.bake(root);
            lid = root.createPartLookup().apply("shutter");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof State s)) return;
            long at = (long) (s.age * 50), now = (long) (s.ageInTicks * 50);
            if (s.dying > 0) {
                death.apply(Math.min((long) (s.dying * 50), 2990), 1);
                return;
            }
            switch (s.act) {
                case STAFF -> staff.apply(Math.min(at, 2790), 1);
                case FLASH, FLASHES -> flash.apply(Math.min((long) (flash(s.act, s.age) * 50), 2190), 1);
                case DRAG -> {
                    // The staff stays where it came down. All of it leans one way, and then goes round the other.
                    float t = s.age, back = Mth.clamp((t - 24) / 16, 0, 1), wind = Mth.clamp(t / 7, 0, 1), goes = Mth.clamp((t - Doorkeeper.DRAG_LANDS + 5) / 7, 0, 1);
                    goes = goes * goes * (3 - 2 * goes);
                    staff.apply(Math.min((long) ((Doorkeeper.STAFF_LANDS + 2 + Math.max(0, t - 24)) * 50), 2790), 1);
                    root().yRot += (Mth.lerp(goes, -0.75f * wind, 1.2f)) * (1 - back);
                    root().zRot += (Mth.lerp(goes, 0.22f * wind, -0.16f)) * (1 - back);
                }
                case SHUT -> lights.apply(Math.min(at, 1490), 1);
                case BLOW -> door.apply(Math.min(at, 2490), 1);
                // The same way in, but the staff isn't raised at the end of it.
                case THROUGH -> door.apply(Math.min(at, 730), 1);
                case LEAVE -> door.apply(Math.max(0, 730 - at), 1);
                case STARE, POINT -> stare.apply(now, 1);
                default -> {
                    float go = Mth.clamp(s.walkAnimationSpeed * 2.5f, 0, 1);
                    if (s.bent) {
                        door.apply(520, 1);
                        return;
                    }
                    if (s.dark) {
                        shutter.apply(now, 1 - go * 0.5f);
                        walk.apply(now, go * 0.5f);
                    } else {
                        idle.apply(now, 1 - go);
                        walk.apply(now, go);
                    }
                }
            }
            if (s.dark && s.act != Act.SHUT) lid.xRot = 0;
        }
    }

    /** How far into a flash it is. For the second of two, it thrusts the lantern out again. */
    private static float flash(Act act, float age) {
        return act != Act.FLASHES || age < Doorkeeper.FLASH_GOES + 6 ? age : Math.max(Doorkeeper.FLASH_GOES - 6, age - Doorkeeper.FLASH_AGAIN_AT);
    }

    DoorkeeperRenderer(EntityRendererProvider.Context context) {
        super(context, new Body(context.bakeLayer(LAYER)), 0.9f);
        addLayer(NetzachRenderers.glow(this, s -> !(s instanceof State k) || k.dark || k.dying > 16 ? null : k.white ? WHITE : GOLD));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return SKIN;
    }

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    protected AABB getBoundingBoxForCulling(Doorkeeper e, float partial) {
        return e.unseen() ? super.getBoundingBoxForCulling(e, partial) : super.getBoundingBoxForCulling(e, partial).inflate(Doorkeeper.BEAM);
    }

    @Override
    public void extractRenderState(Doorkeeper e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.act = e.act();
        s.age = e.age(partial);
        s.dark = e.dark();
        s.white = e.white();
        s.bent = e.bent();
        s.dying = e.deathTime > 0 ? e.deathTime + partial : 0;
        s.hidden = e.unseen();
        s.deathTime = 0;
        s.hasRedOverlay = e.hurtTime > 0 && s.dying == 0;
        // How much of the light is out. The flash sinks to an ember first.
        s.open = s.hidden || s.dark || s.dying > 0 || s.act == Act.LEAVE ? 0 : s.act == Act.THROUGH ? Mth.clamp((s.age - 16) / 6, 0, 1) : (s.act == Act.FLASH || s.act == Act.FLASHES) && flash(s.act, s.age) < Doorkeeper.FLASH_GOES ? Mth.clamp(1 - s.age / 14, 0.12f, 1)
                : s.act == Act.SHUT ? Mth.clamp(1 - s.age / 20, 0, 1) : 1;
        if (s.open <= 0) return;
        Vec3 at = e.getPosition(partial);
        float yaw = e.getYRot(partial), pitch = e.getXRot(partial);
        Vec3 from = Doorkeeper.lantern(at, yaw), way = Vec3.directionFromRotation(pitch, yaw), side = Vec3.directionFromRotation(0, yaw + 90), up = side.cross(way);
        s.lantern = from.subtract(at);
        for (int k = 0; k <= RAYS * 2; k++) {
            double a = k * Math.PI * 2 / RAYS, off = k == RAYS * 2 ? 0 : k < RAYS ? Doorkeeper.HALF_ANGLE : Doorkeeper.HALF_ANGLE * 0.55, wide = Math.sin(off), on = Math.cos(off);
            Vec3 ray = way.scale(on).add(side.scale(Math.cos(a) * wide)).add(up.scale(Math.sin(a) * wide)).scale(Doorkeeper.BEAM);
            s.lies[k] = 0;
            if (!s.white) {
                var hit = e.level().clip(new ClipContext(from, from.add(ray), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, e));
                if (hit.getType() != HitResult.Type.MISS) {
                    ray = hit.getLocation().subtract(from).scale(0.99);
                    s.lies[k] = 1 - (float) (ray.length() / Doorkeeper.BEAM) * 0.8f;
                }
            }
            s.ends[k] = s.lantern.add(ray);
        }
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (s.hidden) return;
        super.submit(s, pose, collector, camera);
        if (s.open <= 0.02f) return;
        // The flash: one ramp up and one long one down, never a flicker.
        float in = flash(s.act, s.age) - Doorkeeper.FLASH_GOES, flash = (s.act == Act.FLASH || s.act == Act.FLASHES) && in >= 0 ? Mth.clamp(in / 2, 0, 1) * Mth.clamp(1 - (in - 2) / 12, 0, 1) : 0;
        float a = (0.085f + 0.4f * flash) * s.open;
        int[] c = s.white ? PALE : AMBER;
        collector.submitCustomGeometry(pose, AbyssSky.GLOW, (p, out) -> {
            for (int k = 0; k < RAYS; k++) {
                int n = (k + 1) % RAYS;
                shell(p, out, s, k, n, c, a);
                // Inside the shell, a thinner one, so there's some body to it. Where they lie on something, a pool.
                shell(p, out, s, RAYS + k, RAYS + n, c, a * 0.5f);
                pool(p, out, s, RAYS + k, RAYS + n, n, k, c, a);
                pool(p, out, s, RAYS * 2, RAYS * 2, RAYS + n, RAYS + k, c, a);
            }
        });
    }

    private static void shell(PoseStack.Pose p, VertexConsumer out, State s, int one, int two, int[] c, float a) {
        v(p, out, s.lantern, c, a * 3);
        v(p, out, s.lantern, c, a * 3);
        v(p, out, s.ends[two], c, a * 0.8f * s.lies[two]);
        v(p, out, s.ends[one], c, a * 0.8f * s.lies[one]);
    }

    private static void pool(PoseStack.Pose p, VertexConsumer out, State s, int one, int two, int three, int four, int[] c, float a) {
        for (int k : new int[] {one, two, three, four}) if (s.lies[k] <= 0) return;
        for (int k : new int[] {one, two, three, four}) v(p, out, s.ends[k], c, a * (k < RAYS ? 0.7f : k < RAYS * 2 ? 2.6f : 3.2f) * s.lies[k]);
    }

    private static void v(PoseStack.Pose p, VertexConsumer out, Vec3 at, int[] c, float a) {
        AbyssSky.vertex(p, out, at.x, at.y, at.z, c[0], c[1], c[2], a);
    }

    // ---- The doors ----

    static final class DoorState extends EntityRenderState {
        float yaw, open, shows;
        boolean real, aloft;
    }

    /** Light, in the shape of a door, and the light that falls out of it with somebody's shadow in it. */
    static final class Door extends EntityRenderer<LightDoor, DoorState> {
        private static final double W = 0.95, H = 2.75;
        private static final int[] LIGHT = {255, 206, 112}, FRAME = {255, 236, 176};

        Door(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public DoorState createRenderState() {
            return new DoorState();
        }

        @Override
        protected AABB getBoundingBoxForCulling(LightDoor e, float partial) {
            return e.getBoundingBox().inflate(9);
        }

        @Override
        public void extractRenderState(LightDoor e, DoorState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.yaw = e.getYRot();
            s.real = e.real();
            s.aloft = e.aloft();
            float t = e.tickCount + partial, left = e.lasts() - t;
            s.shows = Mth.clamp(t / 4, 0, 1) * Mth.clamp(left / 6, 0, 1);
            s.open = ease(Mth.clamp((t - 2) / LightDoor.SWING, 0, 1)) * ease(Mth.clamp((left - 5) / LightDoor.SWING, 0, 1));
        }

        private static float ease(float t) {
            return t * t * (3 - 2 * t);
        }

        @Override
        public void submit(DoorState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            if (s.shows <= 0) return;
            pose.pushPose();
            // Its own front is +z from here.
            pose.rotateDegrees(com.mojang.math.Axis.YP, -s.yaw);
            float a = s.shows, open = s.open;
            double w = s.real ? 0.42 : W, h = s.real ? 1.95 : H;
            collector.submitCustomGeometry(pose, AbyssSky.GLOW, (p, out) -> {
                // What's behind it: nothing but light, seen through as much of it as is open.
                double edge = -w + 2 * w * open;
                quad(p, out, LIGHT, a * 0.95f, a * 0.95f, -w, 0, 0, edge, 0, 0, edge, h, 0, -w, h, 0);
                // Whiter towards the middle, and spilling out into the dark.
                double mid = (edge - w) / 2, in = (edge + w) / 2;
                for (int side = -1; side <= 1; side += 2) quad(p, out, FRAME, a * open, 0, mid, h * 0.05, 0.01, mid + side * in, h * 0.05, 0.01, mid + side * in, h * 0.95, 0.01, mid, h * 0.95, 0.01);
                for (int k = 0; k <= 6; k++) {
                    double at = -w + (edge + w) * k / 6, to = at * 1.9, most = s.aloft ? 3 : 5.5;
                    quad(p, out, LIGHT, a * open * 0.16f, 0, at, 0.03, 0.05, to, 0.03, most, to, h * 1.15, most, at, h, 0.05);
                }
                if (!s.real) {
                    for (int side = -1; side <= 1; side += 2) quad(p, out, FRAME, a, a, side * w - 0.07, 0, 0.02, side * w + 0.07, 0, 0.02, side * w + 0.07, h, 0.02, side * w - 0.07, h, 0.02);
                    quad(p, out, FRAME, a, a, -w - 0.07, h - 0.07, 0.02, w + 0.07, h - 0.07, 0.02, w + 0.07, h + 0.07, 0.02, -w - 0.07, h + 0.07, 0.02);
                    // The leaf, swinging towards you on its left side.
                    double turn = open * 1.9, lx = -w + Math.cos(turn) * 2 * w * -1 * -1, lz = Math.sin(turn) * 2 * w;
                    quad(p, out, LIGHT, a * 0.5f, a * 0.35f, w, 0, 0.03, w - (lx + w), 0, lz, w - (lx + w), h, lz, w, h, 0.03);
                    for (int k = 1; k < 4; k++) quad(p, out, FRAME, a * 0.8f, a * 0.5f, w, h * k / 4 - 0.03, 0.05, w - (lx + w), h * k / 4 - 0.03, lz, w - (lx + w), h * k / 4 + 0.03, lz, w, h * k / 4 + 0.03, 0.05);
                }
                // The bar of light it throws. In the air there's a sill to stand on, and nothing under it.
                double far = s.aloft ? 3.2 : 8, spread = s.aloft ? 0.25 : 1.1;
                quad(p, out, LIGHT, a * open, a * open * 0.1f, -w, 0.03, 0.05, -w - spread, 0.03, far, w + spread, 0.03, far, w, 0.03, 0.05);
                if (s.aloft) quad(p, out, FRAME, a, a * 0.3f, -w - 0.3, 0.02, -0.4, -w - 0.4, 0.02, 3.2, w + 0.4, 0.02, 3.2, w + 0.3, 0.02, -0.4);
            });
            // A figure in it, stooping.
            if (!s.aloft && open > 0.3f) collector.submitCustomGeometry(pose, AbyssSky.CLOUD, (p, out) -> {
                float d = a * (open - 0.3f) * 1.1f;
                int[] none = {10, 7, 4};
                quad(p, out, none, d, d * 0.6f, -0.34, 0.05, 0.1, -0.5, 0.05, 4.2, 0.5, 0.05, 4.2, 0.34, 0.05, 0.1);
                quad(p, out, none, d * 0.6f, d * 0.2f, -0.3, 0.05, 4.2, -0.36, 0.05, 5.4, 0.36, 0.05, 5.4, 0.3, 0.05, 4.2);
                quad(p, out, none, d * 0.7f, d * 0.4f, 0.55, 0.05, 1.2, 0.7, 0.05, 6.2, 0.86, 0.05, 6.2, 0.66, 0.05, 1.2);
            });
            pose.popPose();
        }

        /** The first two and last two points by how bright each end is: the light runs from a0 to a1. */
        private static void quad(PoseStack.Pose p, VertexConsumer out, int[] c, float a0, float a1, double... q) {
            for (int i = 0; i < 4; i++) AbyssSky.vertex(p, out, q[i * 3], q[i * 3 + 1], q[i * 3 + 2], c[0], c[1], c[2], i == 0 || i == 3 ? a0 : a1);
        }
    }
}
