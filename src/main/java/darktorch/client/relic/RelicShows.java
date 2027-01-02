package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.Shaders;
import darktorch.client.abyss.AbyssSky;
import darktorch.relic.ClerksCrown;
import darktorch.relic.RelicShow;
import darktorch.relic.Relics;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** Relics at work, as anyone near sees them ({@link RelicShow}). Everything is made of square things, like the world it's in. Needs Astra review. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class RelicShows {
    private RelicShows() {}

    private static final class Playing {
        final RelicShow.Show show;
        final RelicShow.Kind kind;
        final double from;
        double ends;
        /** Where what it stays with was last seen. */
        Vec3 at;
        float yaw, high = 1.8f, wide = 0.6f;
        /** What the Devourer's jaws are shutting on, for as long as it can still be seen. */
        net.minecraft.client.renderer.entity.state.EntityRenderState prey;
        /** How many of its sounds have been heard. */
        int heard;
        /** Where the Whole Armour's wearer has trodden, and when: x, y, z, time. */
        final List<double[]> trod = new ArrayList<>();
        /** How high the ground is along the last blow. */
        double @org.jspecify.annotations.Nullable [] ground;
        /** The chest a child's drawing was held to. */
        @org.jspecify.annotations.Nullable Vec3 chest;

        Playing(RelicShow.Show show, double from) {
            this.show = show;
            this.from = from;
            ends = from + show.ticks();
            kind = RelicShow.Kind.values()[show.kind()];
            at = show.from();
        }
    }

    private static final List<Playing> PLAYING = new ArrayList<>();
    /** How long after its time each still has something to show. */
    private static final int LINGERS = 24;

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        RelicShow.show = s -> {
            if (s.kind() < 0 || s.kind() >= RelicShow.Kind.values().length) return;
            if (s.kind() == RelicShow.Kind.WORKS.ordinal()) {
                // Told again while it works, it only goes on for longer.
                for (Playing p : PLAYING) if (p.kind == RelicShow.Kind.WORKS && p.show.entity() == s.entity() && p.show.with() == s.with() && now() < p.ends) {
                    p.ends = now() + s.ticks();
                    return;
                }
                PLAYING.removeIf(p -> p.kind == RelicShow.Kind.WORKS && p.show.entity() == s.entity() && p.show.with() == s.with());
                PLAYING.add(new Playing(s, now()));
                return;
            }
            if (s.kind() == RelicShow.Kind.BURN.ordinal()) for (Playing p : PLAYING) if (p.kind == RelicShow.Kind.BURN && p.show.entity() == s.entity() && now() < p.ends + 8) {
                p.ends = now() + s.ticks();
                return;
            }
            // A second one on the same thing takes the first one's place.
            if (s.entity() >= 0) PLAYING.removeIf(p -> p.show.entity() == s.entity() && p.show.kind() == s.kind());
            Playing playing = new Playing(s, now());
            if (s.kind() == RelicShow.Kind.GULP.ordinal()) playing.prey = prey(s.from());
            PLAYING.add(playing);
        };
    }

    /** The creature about to go, as it stood: the server takes it away in the same moment. */
    private static net.minecraft.client.renderer.entity.state.@org.jspecify.annotations.Nullable EntityRenderState prey(Vec3 at) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        Entity best = null;
        for (Entity e : mc.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at, at).inflate(1.5)))
            if (best == null || e.getBoundingBox().getCenter().distanceToSqr(at) < best.getBoundingBox().getCenter().distanceToSqr(at)) best = e;
        return best == null ? null : mc.getEntityRenderDispatcher().extractEntity(best, 1);
    }

    /** Whether one of these is playing on someone. */
    static boolean playing(Entity on, RelicShow.Kind kind) {
        for (Playing p : PLAYING) if (p.kind == kind && p.show.entity() == on.getId() && now() < p.ends) return true;
        return false;
    }

    private static double now() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0 : mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
    }

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || PLAYING.isEmpty()) return;
        double time = now();
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        PLAYING.removeIf(p -> time < p.from - 1 || time > p.ends + LINGERS);
        Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
        PoseStack pose = event.getPoseStack();
        SubmitNodeCollector out = event.getSubmitNodeCollector();
        for (Playing p : List.copyOf(PLAYING)) {
            double age = time - p.from, left = p.ends - time;
            if (p.show.entity() >= 0) {
                Entity e = mc.level.getEntity(p.show.entity());
                if (e != null && e.isAlive()) {
                    p.at = e.getPosition(part);
                    p.yaw = e instanceof LivingEntity l ? Mth.rotLerp(part, l.yBodyRotO, l.yBodyRot) : e.getViewYRot(part);
                    p.high = e.getBbHeight();
                    p.wide = e.getBbWidth();
                } else if (p.kind != RelicShow.Kind.OFFENDED) {
                    PLAYING.remove(p);
                    continue;
                }
            }
            Vec3 at = p.at.subtract(cam);
            Vec3 to = p.show.to();
            boolean own = p.show.entity() == (mc.player == null ? -2 : mc.player.getId()) && mc.options.getCameraType().isFirstPerson();
            switch (p.kind) {
                case BELL -> bell(pose, out, at, age, left);
                case GAS -> soft(pose, out, (l, v) -> gas(l, v, at, age, left));
                case HOLE -> {
                    soft(pose, out, (l, v) -> hole(l, v, at, age, left));
                    glow(pose, out, (l, v) -> rim(l, v, at, age, left));
                }
                case TAPE -> soft(pose, out, (l, v) -> tape(l, v, at, p, age, left));
                case SHOT -> {
                    // Your own goes off at the end of the barrel you're looking along, and small, being so near.
                    boolean near = mc.player != null && mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() == mc.player && p.show.from().distanceTo(mc.player.getEyePosition(part)) < 1.4;
                    Vec3 look = near ? mc.player.getViewVector(part) : to.subtract(p.show.from()).normalize(), right = side(look);
                    Vec3 muzzle = near ? look.add(right.scale(0.5)).add(right.cross(look).scale(-0.1)) : at.add(look.scale(0.25));
                    double size = near ? 0.17 : 0.36;
                    glow(pose, out, (l, v) -> shot(l, v, muzzle, to.subtract(cam), age));
                    soft(pose, out, (l, v) -> smoke(l, v, muzzle, look, size, age));
                    if (age < 4) out.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(FLASH), (l, v) -> flash(l, v, muzzle, size, (int) age));
                }
                case POISON -> {
                    // The fang goes first.
                    if (age > 3) glow(pose, out, (l, v) -> poison(l, v, at, age - 3, left));
                }
                case SLING -> glow(pose, out, (l, v) -> sling(l, v, at, to.subtract(cam), age));
                case ECHO -> burning(pose, out, (l, v) -> echo(l, v, at, to, age, left));
                case SHIELD -> glow(pose, out, (l, v) -> shield(l, v, at, to, age));
                case BLAST -> {
                    glow(pose, out, (l, v) -> blast(l, v, at, to, age));
                    soft(pose, out, (l, v) -> scorch(l, v, at, to, age));
                }
                case DECREE -> decree(pose, out, at, p.show.with(), age, left);
                case GLORY -> {
                    // The hand's own fingers burn while it's held. Put away, its flame stays at your side.
                    boolean held = mc.level.getEntity(p.show.entity()) instanceof LivingEntity l && l.isHolding(darktorch.relic.Relics.HAND_OF_GLORY.get());
                    if (!own && !held) glow(pose, out, (l, v) -> glory(l, v, at, p.yaw, age, left));
                }
                case ASH -> {
                    if (!own) soft(pose, out, (l, v) -> ash(l, v, at, p.yaw, age, left));
                    glow(pose, out, (l, v) -> embers(l, v, at, age, left));
                }
                case COIN -> coin(pose, out, at.add(0, p.high + 0.45, 0), age);
                case HORN -> glow(pose, out, (l, v) -> horn(l, v, at, age));
                case LADDER -> glow(pose, out, (l, v) -> ladder(l, v, at, to.y, age));
                case OFFENDED -> glow(pose, out, (l, v) -> offended(l, v, at.add(0, p.high * 0.6, 0), p.high, age));
                case STEP -> glow(pose, out, (l, v) -> step(l, v, at, age));
                case BURN -> {
                    if (!own) {
                        if (age > 8) soft(pose, out, (l, v) -> smoke(l, v, at, p.high, time, left));
                        burning(pose, out, (l, v) -> burn(l, v, at, p.yaw, p.high, p.wide, time, age, left));
                    }
                }
                case SWARM -> soft(pose, out, (l, v) -> swarm(l, v, at, p.yaw, p.high, time, left));
                case RIVER -> {
                    if (Math.floorMod(p.show.with(), 4) == 1) burning(pose, out, (l, v) -> river(l, v, at, p.show.with(), age));
                    else soft(pose, out, (l, v) -> river(l, v, at, p.show.with(), age));
                }
                case WORKS, HIND_SHUT, RISEN -> {}
                case COFFIN -> {
                    net.minecraft.core.BlockPos coffin = left > 0 ? CoffinLid.find(mc.level, p.show.from()) : null;
                    if (coffin != null) CoffinLid.draw(pose, out, cam, coffin, age, left);
                }
                case CHILDS_FAVOR -> {
                    if (p.chest == null) p.chest = chest(mc.level, p.show.from().add(0, p.high * 0.9, 0), to);
                    double fades = Math.clamp((left + 16) / 16, 0, 1);
                    if (fades > 0) out.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(DRAWING[(int) Math.clamp(age / 4, 0, 5)]), (l, v) -> drawing(l, v, p.chest.subtract(cam), age, fades));
                }
                case TURNING -> {
                    // Once the armour burns, the armour's own wheel goes on.
                    if (armour(p.show.entity()) == null) turning(pose, out, at, age, left, own);
                }
                case WHOLE_ARMOUR -> {
                    if (p.show.with() == ArchangelLook.LIT && age > ArchangelLook.WINGS) turning(pose, out, at, age - ArchangelLook.WINGS, left, own);
                    if (p.show.with() == ArchangelLook.LAST_BLOW) burning(pose, out, (l, v) -> lastBlow(l, v, p, cam, age));
                    if (p.show.with() == ArchangelLook.LIT && left > 0) {
                        burning(pose, out, (l, v) -> trodden(l, v, p, cam, time));
                        glow(pose, out, (l, v) -> lights(l, v, at, age));
                        if (age > ArchangelLook.BEATS[0]) soft(pose, out, (l, v) -> gust(l, v, at, age - ArchangelLook.BEATS[0]));
                    } else {
                        double out0 = p.show.with() == ArchangelLook.LAST_BLOW ? age - ArchangelLook.DARKENS : p.show.with() == ArchangelLook.OUT ? age : -left;
                        if (out0 > 0) soft(pose, out, (l, v) -> burntOut(l, v, at, p.high, out0));
                    }
                }
                case GULP -> {
                    eats(mc, p, age);
                    if (p.prey != null && age < 3.2) mc.getEntityRenderDispatcher().submit(p.prey, event.getLevelRenderState().cameraRenderState, p.prey.x - cam.x, p.prey.y - cam.y, p.prey.z - cam.z, pose, out);
                    soft(pose, out, (l, v) -> gulp(l, v, at, to.subtract(cam), p.show.with() / 100.0, age));
                }
                case SPIT -> soft(pose, out, (l, v) -> spit(l, v, at, to, age));
                case BREATH -> soft(pose, out, (l, v) -> breath(l, v, at, to, p.show.with(), age));
                case LANDING -> soft(pose, out, (l, v) -> landing(l, v, at, to, age));
            }
        }
    }

    /** What of a wearer's is at work, by its name, for how it's worn (WornShapes). */
    static java.util.Map<String, WornShapes.AtWork> works(int entity) {
        if (PLAYING.isEmpty()) return java.util.Map.of();
        double time = now();
        java.util.Map<String, WornShapes.AtWork> all = new java.util.HashMap<>();
        for (Playing p : PLAYING) {
            if (p.kind != RelicShow.Kind.WORKS || p.show.entity() != entity) continue;
            double age = time - p.from, over = time - p.ends;
            if (age < 0 || over > LINGERS) continue;
            // It draws back a little before it strikes, strikes as the work ends, and only then folds away.
            float strike = over < -10 || over > 8 ? 0 : over < -2 ? (float) (-0.25 * (over + 10) / 8) : over < 1 ? (float) (-0.25 + 1.25 * (over + 2) / 3) : (float) (1 - (over - 1) / 7);
            float rests = (float) Math.clamp((over - 6) / (LINGERS - 6), 0, 1);
            all.put(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(Item.byId(p.show.with())).getPath(),
                    new WornShapes.AtWork((float) Math.min(1, age / 9) * (1 - rests), strike, (float) (Math.min(time, p.ends + 6) - p.from), rests * rests * (3 - 2 * rests)));
        }
        return all;
    }

    /** The Whole Armour on somebody: how long since this part of it began, and which part (ArchangelLook). Null if it isn't burning. */
    static float @org.jspecify.annotations.Nullable [] armour(int entity) {
        for (Playing p : PLAYING) {
            if (p.kind != RelicShow.Kind.WHOLE_ARMOUR || p.show.entity() != entity) continue;
            double age = now() - p.from, over = now() - p.ends;
            if (age < 0 || p.show.with() != ArchangelLook.LIT && over > 0) continue;
            return over > 0 ? new float[] {(float) over, ArchangelLook.OUT} : new float[] {(float) age, p.show.with()};
        }
        return null;
    }

    private interface Shape {
        void draw(PoseStack.Pose pose, VertexConsumer out);
    }

    /** A thing, thick or thin, that gives no light. Shader packs draw our own soft type as light, so with one on it's drawn as a body is. */
    private static void soft(PoseStack pose, SubmitNodeCollector out, Shape s) {
        out.submitCustomGeometry(pose, Shaders.on() ? RenderTypes.entityTranslucent(Shaders.WHITE) : AbyssSky.CLOUD, s::draw);
    }

    /** Fire and ghosts, which do. */
    private static void burning(PoseStack pose, SubmitNodeCollector out, Shape s) {
        out.submitCustomGeometry(pose, AbyssSky.CLOUD, s::draw);
    }

    private static void glow(PoseStack pose, SubmitNodeCollector out, Shape s) {
        out.submitCustomGeometry(pose, AbyssSky.GLOW, s::draw);
    }

    // ---- The Passing Bell ----

    private static final ItemStackRenderState ITEM = new ItemStackRenderState();

    private static void item(PoseStack pose, SubmitNodeCollector out, Item item) {
        Minecraft mc = Minecraft.getInstance();
        ITEM.clear();
        mc.getItemModelResolver().updateForTopItem(ITEM, new ItemStack(item), ItemDisplayContext.FIXED, mc.level, null, 0);
        ITEM.submit(pose, out, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
    }

    /** It hangs from nothing, swings at every toll, and each toll goes out along the ground; the ninth bursts. */
    private static void bell(PoseStack pose, SubmitNodeCollector out, Vec3 at, double age, double left) {
        double since = age % 20, swing = Math.exp(-since * 0.09) * Math.sin(since * 0.62) * 24;
        if (left > 0) {
            Vec3 hangs = at.add(0, 1.15, 0);
            float facing = (float) Math.toDegrees(Math.atan2(-at.x, -at.z));
            float grown = (float) Math.min(1, age / 5);
            pose.pushPose();
            pose.translate(hangs.x, hangs.y, hangs.z);
            pose.rotate(Axis.YP.rotationDegrees(facing));
            pose.rotate(Axis.ZP.rotationDegrees((float) swing));
            pose.translate(0, -0.85f * grown, 0);
            pose.scale(1.7f * grown, 1.7f * grown, 1.7f * grown);
            // Its picture has it held aslant; hung, its mouth is down.
            pose.rotate(Axis.ZP.rotationDegrees(-45));
            item(pose, out, Relics.PASSING_BELL.get());
            pose.popPose();
        }
        glow(pose, out, (l, v) -> {
            Vec3 foot = at.add(0, -1.5, 0);
            for (int toll = 0; toll <= 8; toll++) {
                double k = (age - toll * 20) / (toll == 8 ? 16 : 30);
                if (k <= 0 || k >= 1) continue;
                double r = (toll == 8 ? 8 : 26) * (1 - (1 - k) * (1 - k));
                float a = (float) (1 - k);
                wave(l, v, foot, r, toll == 8 ? 2.2 : 0.9, toll == 8 ? 1.6 * a : 0.5 * a, toll == 8 ? 0xFFE9B0 : 0xD8B66A, a * (toll == 8 ? 0.9f : 0.45f));
                // In the air as well, close about the bell.
                if (k < 0.45) ringAt(l, v, at, 0.7 + r * 0.16, 0.07, 0xF6DFA0, (float) (0.45 - k) * 1.4f);
            }
        });
    }

    // ---- The Poison Cylinder ----

    private static final int PUFFS = 260;

    /** Yellow and low: square puffs that roll out from where it was opened, heave where they lie, and thin at the end. */
    private static void gas(PoseStack.Pose l, VertexConsumer out, Vec3 at, double age, double left) {
        double spread = 1 - Math.pow(1 - Math.min(1, age / 34), 3);
        float thin = (float) Math.clamp((left + LINGERS) / 60, 0, 1);
        for (int i = 0; i < PUFFS; i++) {
            double r = 11.2 * Math.sqrt((i + 0.5) / PUFFS) * spread, t = i * 2.39996 + age * 0.0035 * (i % 2 == 0 ? 1 : -1);
            double big = (0.5 + 0.45 * noise(i, 1)) * (0.4 + 0.6 * spread) * (1 + 0.1 * Math.sin(age * 0.07 + i));
            double lies = 0.3 + 1.7 * noise(i, 2) * (1 - r / 16) + 0.16 * Math.sin(age * 0.05 + i * 1.3);
            float a = thin * (0.24f + 0.16f * (float) noise(i, 3)) * (float) (1 - 0.35 * r / 12);
            int c = noise(i, 4) < 0.3 ? 0xB4A32A : noise(i, 4) < 0.75 ? 0xCFC03C : 0xE2D765;
            box(l, out, at.add(Math.cos(t) * r, lies, Math.sin(t) * r), big, big * 0.62, big, age * 0.01 + i, c, a);
        }
    }

    // ---- The Black Sun ----

    /** Black, facing whoever looks, with bits of black falling into it. */
    private static void hole(PoseStack.Pose l, VertexConsumer out, Vec3 at, double age, double left) {
        double r = open(age, left) * 1.7;
        if (r <= 0) return;
        Vec3 n = at.normalize(), u = side(n), w = u.cross(n);
        disc(l, out, at, u, w, r, 0xFF050308, 24, 0, age);
        for (int i = 0; i < 46; i++) {
            double k = (age * (0.022 + 0.014 * noise(i, 1)) + noise(i, 2)) % 1, d = 13 * (1 - k) * (1 - k) + r * 0.6;
            double t = noise(i, 3) * Math.PI * 2 + k * 2.6, up = (noise(i, 4) - 0.35) * 1.3;
            Vec3 way = new Vec3(Math.cos(t), up, Math.sin(t)).normalize();
            double big = 0.13 + 0.12 * noise(i, 5);
            box(l, out, at.add(way.scale(d)), big, big, big, t * 3, 0x120A1C, (float) (Math.min(1, k * 4) * Math.min(1, left / 8)));
        }
    }

    private static void rim(PoseStack.Pose l, VertexConsumer out, Vec3 at, double age, double left) {
        double r = open(age, left) * 1.7;
        if (r <= 0) return;
        Vec3 n = at.normalize(), u = side(n), w = u.cross(n), near = at.subtract(n.scale(0.02));
        int teeth = 36;
        for (int i = 0; i < teeth; i++) {
            double t0 = Math.PI * 2 * i / teeth, t1 = Math.PI * 2 * (i + 1) / teeth;
            double out_ = r * (1.1 + 0.32 * noise(i, 1 + (int) (age / 3)));
            Vec3 d0 = u.scale(Math.cos(t0)).add(w.scale(Math.sin(t0))), d1 = u.scale(Math.cos(t1)).add(w.scale(Math.sin(t1)));
            int c = i % 3 == 0 ? 0xFFF3DC : 0xD9B98A;
            quad(l, out, near.add(d0.scale(r)), near.add(d1.scale(r)), near.add(d1.scale(out_)), near.add(d0.scale(out_)), argb(c, 0.95f), argb(c, 0.25f));
        }
        // What light there was goes in after everything else.
        for (int i = 0; i < 14; i++) {
            double k = (age * 0.03 + noise(i, 7)) % 1, d = r + 9 * (1 - k), t = noise(i, 8) * Math.PI * 2 + k;
            Vec3 way = u.scale(Math.cos(t)).add(w.scale(Math.sin(t)));
            line(l, out, at.add(way.scale(d)), at.add(way.scale(Math.max(r, d - 1.6))), 0.05, argb(0xE9D2A6, 0), argb(0xE9D2A6, (float) k * 0.7f));
        }
    }

    private static double open(double age, double left) {
        double in = Math.min(1, age / 7), going = Math.clamp(left / 6, 0, 1);
        return (in < 1 ? in * in * (3 - 2 * in) * 1.12 : 1 + 0.05 * Math.sin(age * 0.5)) * going;
    }

    // ---- Red Tape ----

    /** Wound tight, a band at a time, and crossed over the front; at the end it springs off in pieces. */
    private static void tape(PoseStack.Pose l, VertexConsumer out, Vec3 at, Playing p, double age, double left) {
        double r = p.wide * 0.62 + 0.05, high = p.high;
        int bands = Math.max(3, (int) Math.round(high / 0.42));
        for (int i = 0; i < bands; i++) {
            double y = high * (0.18 + 0.7 * i / (bands - 1)), wound = Math.clamp((age - i * 2) / 3, 0, 1);
            if (wound <= 0) continue;
            double off = left > 0 ? 0 : -left * (0.05 + 0.04 * noise(i, 1)), fall = left > 0 ? 0 : 0.02 * left * left;
            float a = left > 0 ? 1 : (float) Math.max(0, 1 + left / 14);
            double tilt = (i % 2 == 0 ? 1 : -1) * 0.13, yaw = Math.toRadians(-p.yaw);
            int sides = 8, shown = (int) Math.ceil(sides * wound);
            for (int k = 0; k < shown; k++) {
                double t0 = yaw + Math.PI * 2 * (k - 0.5) / sides, t1 = t0 + Math.PI * 2 / sides, big = (r + off) / Math.cos(Math.PI / sides);
                Vec3 a0 = at.add(Math.sin(t0) * big, Math.max(0.02, y - fall + tilt * Math.cos(t0)), Math.cos(t0) * big), a1 = at.add(Math.sin(t1) * big, Math.max(0.02, y - fall + tilt * Math.cos(t1)), Math.cos(t1) * big), up = new Vec3(0, 0.13, 0);
                int c = argb(k % 2 == 0 ? 0xC4232B : 0xA81A24, a);
                quad(l, out, a0, a1, a1.add(up), a0.add(up), c, argb(0xDA3A3C, a));
                // Stamped along its length, in letters nobody can read.
                if (k % 2 == 0) quad(l, out, a0.lerp(a1, 0.25).scale(0.9985).add(0, 0.045, 0), a0.lerp(a1, 0.7).scale(0.9985).add(0, 0.045, 0), a0.lerp(a1, 0.7).scale(0.9985).add(0, 0.085, 0), a0.lerp(a1, 0.25).scale(0.9985).add(0, 0.085, 0), argb(0xF3D9C2, a * 0.8f), argb(0xF3D9C2, a * 0.8f));
            }
        }
    }

    // ---- A Child's Favor ----

    private static final net.minecraft.resources.Identifier[] DRAWING = new net.minecraft.resources.Identifier[6];
    static {
        for (int i = 0; i < 6; i++) DRAWING[i] = DarkTorchMod.id("textures/gui/relic/childs_favor_" + i + ".png");
    }

    /** The middle of the chest in front of them. */
    private static Vec3 chest(net.minecraft.world.level.Level level, Vec3 eye, Vec3 way) {
        for (double d = 0.5; d < 7; d += 0.1) {
            net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.containing(eye.add(way.scale(d)));
            if (!level.getBlockState(at).isAir()) return Vec3.atCenterOf(at);
        }
        return eye.add(way.scale(2));
    }

    /** Her drawing of it, drawn in the air over the chest, upright and facing whoever looks. It rocks a little, as paper does. */
    private static void drawing(PoseStack.Pose l, VertexConsumer out, Vec3 chest, double age, double fades) {
        Vec3 at = chest.add(0, 1.25 + 0.05 * Math.sin(age * 0.15) + 0.5 * (1 - fades), 0);
        double lean = 0.06 * Math.sin(age * 0.11), size = 0.6;
        Vec3 r = new Vec3(at.z, 0, -at.x).normalize(), u = new Vec3(0, 1, 0), right = r.scale(size * Math.cos(lean)).add(u.scale(size * Math.sin(lean))), up = u.scale(size * Math.cos(lean)).subtract(r.scale(size * Math.sin(lean)));
        for (int i = 0; i < 4; i++) {
            boolean east = i == 1 || i == 2, top = i > 1;
            Vec3 c = at.add(right.scale(east ? -1 : 1)).add(up.scale(top ? 1 : -1));
            out.addVertex(l, (float) c.x, (float) c.y, (float) c.z).setColor((int) (255 * fades) << 24 | 0xFFFFFF).setUv(east ? 1 : 0, top ? 0 : 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(l, 0, 1, 0);
        }
    }

    // ---- The Sidearm ----

    private static void shot(PoseStack.Pose l, VertexConsumer out, Vec3 from, Vec3 to, double age) {
        if (age < 5) {
            float a = (float) (1 - age / 5);
            line(l, out, from, to, 0.05 * a + 0.012, argb(0xFFE7A8, a), argb(0xFFC766, a * 0.6f));
        }
        // Where it struck: sparks.
        if (age < 7) for (int i = 0; i < 8; i++) {
            double k = age / 7;
            Vec3 d = new Vec3(noise(i, 1) - 0.5, noise(i, 2) * 0.9, noise(i, 3) - 0.5).scale(1.3 * k);
            box(l, out, to.add(d).add(0, -0.7 * k * k, 0), 0.05, 0.05, 0.05, i, 0xFFC45C, (float) (1 - k));
        }
    }

    private static final net.minecraft.resources.Identifier FLASH = darktorch.DarkTorchMod.id("textures/entity/python_flash.png");

    /** The burst at the muzzle, facing whoever looks: four pictures, one a tick. */
    private static void flash(PoseStack.Pose l, VertexConsumer out, Vec3 at, double size, int frame) {
        Vec3 n = at.normalize(), r = side(n).scale(size), u = r.cross(n);
        for (int i = 0; i < 4; i++) {
            boolean right = i == 1 || i == 2, up = i > 1;
            Vec3 c = at.add(r.scale(right ? 1 : -1)).add(u.scale(up ? 1 : -1));
            out.addVertex(l, (float) c.x, (float) c.y, (float) c.z).setColor(-1).setUv((frame + (right ? 1 : 0)) / 4f, up ? 0 : 1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                    .setLight(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT).setNormal(l, 0, 1, 0);
        }
    }

    /** A few small puffs of it, off the end of the barrel and up. */
    private static void smoke(PoseStack.Pose l, VertexConsumer out, Vec3 at, Vec3 way, double size, double age) {
        for (int i = 0; i < 5; i++) {
            double k = Math.clamp((age - 1 - i) / 20, 0, 1), s = size * (0.1 + 0.16 * k);
            if (k > 0 && k < 1) box(l, out, at.add(way.scale(size * (0.3 + 1.4 * k))).add((noise(i, 1) - 0.5) * size * k, size * (2 * k + i * 0.1), (noise(i, 2) - 0.5) * size * k), s, s, s, i + k, 0xB9B4AC, (float) (0.35 * (1 - k)));
        }
    }

    // ---- The Poisoner ----

    /** A sick green ring runs out to as far as it goes, and stays there with the wearer; crosses that should heal sink instead of rising. */
    private static void poison(PoseStack.Pose l, VertexConsumer out, Vec3 at, double age, double left) {
        float going = (float) Math.clamp(left / 12, 0, 1);
        double k = Math.min(1, age / 14), r = 16 * (1 - (1 - k) * (1 - k));
        if (k < 1) for (int i = 0; i < 3; i++) wave(l, out, at, Math.max(0.1, r - i * 1.4), 1.2, 1.1 * (1 - k), i == 1 ? 0xC9B33A : 0x7FBE36, (float) (1 - k) * 0.6f);
        wave(l, out, at, r, 0.5, 0.35 + 0.1 * Math.sin(age * 0.2), 0x86B932, going * 0.4f);
        for (int i = 0; i < 40; i++) {
            double t = noise(i, 1) * Math.PI * 2, d = Math.sqrt(noise(i, 2)) * r, f = (age * 0.02 + noise(i, 3)) % 1;
            Vec3 c = at.add(Math.cos(t) * d, 2.3 * (1 - f), Math.sin(t) * d);
            float a = going * (float) Math.sin(f * Math.PI) * 0.8f;
            Vec3 u = side(c.normalize());
            line(l, out, c.subtract(u.scale(0.15)), c.add(u.scale(0.15)), 0.09, argb(0x9CCB3C, a), argb(0x9CCB3C, a));
            line(l, out, c.add(0, -0.15, 0), c.add(0, 0.15, 0), 0.09, argb(0x9CCB3C, a), argb(0x9CCB3C, a));
        }
    }

    // ---- The Void Sling ----

    /** The way it went: a violet line thrown up like a pearl's, closing from behind. */
    private static void sling(PoseStack.Pose l, VertexConsumer out, Vec3 from, Vec3 to, double age) {
        double tail = Math.clamp((age - 2) / 14, 0, 1), far = to.subtract(from).length();
        float a = (float) Math.clamp((18 - age) / 10, 0, 1);
        int n = 28;
        Vec3 was = null;
        for (int i = 0; i <= n; i++) {
            double k = tail + (1 - tail) * i / n;
            Vec3 q = from.lerp(to, k).add(0, far * 0.14 * 4 * k * (1 - k), 0);
            if (was != null) {
                line(l, out, was, q, 0.16, argb(0x6B2FD0, a * 0.35f), argb(0x6B2FD0, a * 0.35f));
                line(l, out, was, q, 0.05, argb(0xC9A2FF, a), argb(0xC9A2FF, a));
            }
            if (i % 4 == 0) box(l, out, q.add(0, 0.12 * Math.sin(i + age), 0), 0.05, 0.05, 0.05, i + age * 0.2, 0xB07BFF, a);
            was = q;
        }
        for (Vec3 end : new Vec3[] {from, to}) ringAt(l, out, end, 0.25 + age * 0.09, 0.09, 0xA66BFF, a * 0.8f);
    }

    // ---- The Second Hand ----

    /** A grey arm, waiting drawn back at the place it will strike; it shakes a little at every second, and then it does. */
    private static void echo(PoseStack.Pose l, VertexConsumer out, Vec3 at, Vec3 way, double age, double left) {
        Vec3 n = new Vec3(way.x, 0, way.z).normalize();
        double yaw = Math.atan2(n.x, n.z), tick = Math.exp(-(age % 20) * 0.35), back = left > 5 ? 0.95 + 0.1 * tick : left > 0 ? 0.95 + (5 - left) * 0.06 : 0;
        float a = left > 0 ? (float) (0.22 + 0.4 * age / (age + left) + 0.25 * tick) : (float) Math.max(0, 0.85 + left / 12);
        if (left <= 0) back = Math.max(-0.15, 0.6 + left * 0.35);
        Vec3 fist = at.subtract(n.scale(back));
        int c = 0xA9ADB8;
        box(l, out, fist.subtract(n.scale(0.32)), 0.125, 0.125, 0.375, yaw, c, a);
        box(l, out, fist.add(n.scale(0.08)), 0.14, 0.14, 0.13, yaw, 0xD5D8DF, a);
        // A clock hand's marks round it, one gone every second.
        Vec3 u = n.cross(new Vec3(0, 1, 0));
        for (int i = 0; i < 4; i++) if (left > (3 - i) * 20 - 0.01 && left > 0) {
            double t = Math.PI / 2 - i * Math.PI / 2;
            Vec3 d = u.scale(Math.cos(t)).add(0, Math.sin(t), 0);
            line(l, out, at.add(d.scale(0.42)), at.add(d.scale(0.6)), 0.07, argb(0xE6E8EE, a), argb(0xE6E8EE, a));
        }
        if (left <= 0 && left > -7) for (int i = 0; i < 8; i++) {
            double t = i * Math.PI / 4, k = -left / 7;
            Vec3 d = u.scale(Math.cos(t)).add(0, Math.sin(t), 0);
            line(l, out, at.add(d.scale(0.2 + 0.7 * k)), at.add(d.scale(0.5 + 0.9 * k)), 0.08, argb(0xF4F5F8, (float) (1 - k)), argb(0xF4F5F8, 0));
        }
    }

    // ---- The Shield of Faith ----

    /** A shield of light opens on the side it came from. */
    private static void shield(PoseStack.Pose l, VertexConsumer out, Vec3 at, Vec3 way, double age) {
        double k = age / 14;
        if (k >= 1) return;
        Vec3 n = way.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : way.normalize(), u = side(n), w = n.cross(u);
        double r = 1.05 * Math.min(1, age / 2.5);
        float a = (float) (1 - k);
        Vec3 c = at.add(n.scale(0.85));
        // Six-sided, with a cross of brighter light and a rim.
        for (int i = 0; i < 6; i++) {
            double t0 = i * Math.PI / 3 + Math.PI / 6, t1 = t0 + Math.PI / 3;
            Vec3 d0 = u.scale(Math.cos(t0)).add(w.scale(Math.sin(t0))).scale(r), d1 = u.scale(Math.cos(t1)).add(w.scale(Math.sin(t1))).scale(r);
            quad(l, out, c, c, c.add(d1), c.add(d0), argb(0xFFF4CF, a * 0.55f), argb(0xF0B84A, a * 0.3f));
            quad(l, out, c.add(d0.scale(0.86)), c.add(d1.scale(0.86)), c.add(d1), c.add(d0), argb(0xFFE9A8, a), argb(0xFFF8E0, a));
        }
        for (int i = 0; i < 4; i++) {
            double t = i * Math.PI / 2;
            line(l, out, c, c.add(u.scale(Math.cos(t)).add(w.scale(Math.sin(t))).scale(r * 0.8)), 0.1, argb(0xFFFDF0, a), argb(0xFFE9A8, a * 0.4f));
        }
        ringOn(l, out, c, u, w, r + k * 1.1, 0.08, 0xFFE39A, a * 0.7f);
    }

    // ---- The Backblast ----

    private static void blast(PoseStack.Pose l, VertexConsumer out, Vec3 at, Vec3 way, double age) {
        double k = age / 11;
        if (k >= 1) return;
        Vec3 n = way.normalize(), u = side(n), w = n.cross(u);
        double reach = 8 * (1 - (1 - k) * (1 - k));
        for (int i = 0; i < 90; i++) {
            double f = noise(i, 1), d = 0.6 + reach * f, open = 0.48 * d * Math.sqrt(noise(i, 2)), t = noise(i, 3) * Math.PI * 2;
            double big = (0.16 + 0.34 * f) * (1 - 0.5 * k);
            int c = f < 0.3 ? 0xFFF1B8 : noise(i, 4) < 0.5 ? 0xFFA63C : 0xE5501C;
            box(l, out, at.add(n.scale(d)).add(u.scale(Math.cos(t) * open)).add(w.scale(Math.sin(t) * open)), big, big, big, i + age * 0.2, c, (float) (1 - k) * 0.75f);
        }
        ringOn(l, out, at.add(n.scale(0.7 + reach * 0.5)), u, w, 0.6 + reach * 0.42, 0.22, 0xFFD690, (float) (1 - k) * 0.6f);
    }

    /** Smoke where they stood, thrown out behind and hanging. */
    private static void scorch(PoseStack.Pose l, VertexConsumer out, Vec3 at, Vec3 way, double age) {
        Vec3 n = way.normalize(), u = side(n), w = n.cross(u);
        for (int i = 0; i < 26; i++) {
            double k = Math.clamp((age - noise(i, 1) * 8) / 52, 0, 1);
            if (k <= 0 || k >= 1) continue;
            double t = i * Math.PI * 2 / 26, r = 0.7 + 1.1 * Math.sqrt(k), big = 0.13 + 0.2 * k;
            box(l, out, at.add(u.scale(Math.cos(t) * r)).add(w.scale(Math.sin(t) * r)).add(0, 0.5 * k, 0), big, big, big, i + k, noise(i, 2) < 0.5 ? 0x3A3431 : 0x5A5048, (float) (0.6 * (1 - k)));
        }
    }

    // ---- The Clerk's Crown ----

    /** An orange stamp comes down on the ground as wide as the decree, and its words stand over the place in capitals. */
    private static void decree(PoseStack pose, SubmitNodeCollector out, Vec3 at, int which, double age, double left) {
        float going = (float) Math.clamp(left / 12, 0, 1);
        double k = Math.min(1, age / 6), r = 24 * (1.25 - 0.25 * k);
        glow(pose, out, (l, v) -> {
            float a = going * (float) k;
            wave(l, v, at, r, 0.9, k < 1 ? 1.2 * (1 - k) : 0.18, 0xE8772A, a * 0.6f);
            wave(l, v, at, r - 1.4, 0.35, 0, 0xE8772A, a * 0.55f);
            int marks = 48;
            for (int i = 0; i < marks; i++) {
                double t = i * Math.PI * 2 / marks, in = r - 2.2, big = i % 4 == 0 ? 1.7 : 0.8;
                Vec3 d = new Vec3(Math.cos(t), 0, Math.sin(t)), s = new Vec3(-d.z, 0, d.x).scale(i % 4 == 0 ? 0.16 : 0.09);
                Vec3 q0 = at.add(d.scale(in)).add(0, 0.07, 0), q1 = at.add(d.scale(in - big)).add(0, 0.07, 0);
                quad(l, v, q0.add(s), q0.subtract(s), q1.subtract(s), q1.add(s), argb(0xF08A34, a * 0.6f), argb(0xF08A34, a * 0.6f));
            }
        });
        ClerksCrown.Decree[] all = ClerksCrown.Decree.values();
        if (which < 0 || which >= all.length || at.length() > 60) return;
        Font font = Minecraft.getInstance().font;
        Component words = Component.translatable("item.darktorch.clerks_crown.said." + all[which].name().toLowerCase(Locale.ROOT));
        float size = (float) (0.075 * (1.8 - 0.8 * Math.min(1, age / 4)));
        int alpha = (int) (255 * going * Math.min(1, age / 3));
        if (alpha < 8) return;
        pose.pushPose();
        pose.translate(at.x, at.y + 4.1, at.z);
        pose.rotate(Axis.YP.rotationDegrees((float) Math.toDegrees(Math.atan2(-at.x, -at.z))));
        pose.rotate(Axis.ZP.rotationDegrees(-4));
        pose.scale(size, -size, size);
        out.submitText(pose, -font.width(words) / 2f, -4, words.getVisualOrderText(), false, Font.DisplayMode.NORMAL, LightCoordsUtil.FULL_BRIGHT, alpha << 24 | 0xF08A34, 0, 0);
        float w = font.width(words) / 2f + 6;
        glow(pose, out, (l, v) -> {
            for (int e = 0; e < 4; e++) {
                float x0 = e == 3 ? w - 1 : -w, x1 = e == 2 ? -w + 1 : w, y0 = e == 1 ? 7 : -9, y1 = e == 0 ? -8 : 8;
                quad(l, v, new Vec3(x0, y0, 0), new Vec3(x1, y0, 0), new Vec3(x1, y1, 0), new Vec3(x0, y1, 0), argb(0xF08A34, alpha / 255f), argb(0xF08A34, alpha / 255f));
            }
        });
        pose.popPose();
    }

    // ---- The Hand of Glory ----

    /** A small blue flame over the hand that holds it, leaning back as they walk. */
    private static void glory(PoseStack.Pose l, VertexConsumer out, Vec3 at, float yaw, double age, double left) {
        double t = Math.toRadians(yaw);
        Vec3 f = new Vec3(-Math.sin(t), 0, Math.cos(t)), r = new Vec3(-f.z, 0, f.x);
        Vec3 c = at.add(r.scale(0.37)).add(f.scale(0.62)).add(0, 1.12, 0);
        float a = (float) Math.clamp(Math.min(age / 4, (left + 6) / 6), 0, 1);
        double lick = 0.03 * Math.sin(age * 0.9) + 0.02 * Math.sin(age * 1.7);
        box(l, out, c, 0.055, 0.06, 0.055, 0.3, 0x3F7DFF, a * 0.9f);
        box(l, out, c.add(0, 0.1, 0), 0.04, 0.07 + lick, 0.04, 0.9, 0x79B4FF, a);
        box(l, out, c.add(0, 0.2 + lick, 0), 0.02, 0.05 + lick, 0.02, 0.2, 0xD6EBFF, a);
        ringAt(l, out, c.add(0, 0.05, 0), 0.24 + 0.02 * Math.sin(age * 0.5), 0.12, 0x2F63D8, a * 0.25f);
    }

    // ---- The Phoenix Feather ----

    /** Ash in the shape of somebody kneeling, which cracks and falls away as they rise. */
    private static void ash(PoseStack.Pose l, VertexConsumer out, Vec3 at, float yaw, double age, double left) {
        double t = Math.toRadians(-yaw), sheds = Math.clamp((age - 30) / 30, 0, 1);
        Vec3 f = new Vec3(Math.sin(t), 0, Math.cos(t)), r = new Vec3(f.z, 0, -f.x);
        // side, up, forward, half width, half height, half depth
        double[][] body = {{0, 0.95, 0, 0.3, 0.38, 0.18}, {0, 1.5, 0.12, 0.29, 0.27, 0.29}, {0.4, 0.9, 0.14, 0.13, 0.36, 0.15}, {-0.4, 0.9, 0.14, 0.13, 0.36, 0.15}, {0.17, 0.3, 0.2, 0.15, 0.32, 0.17}, {-0.17, 0.3, -0.05, 0.15, 0.32, 0.3}};
        for (int i = 0; i < body.length; i++) {
            double[] b = body[i];
            float a = (float) (Math.min(1, age / 3) * (1 - sheds));
            if (a > 0) box(l, out, at.add(r.scale(b[0])).add(0, b[1], 0).add(f.scale(b[2])), b[3] * 1.06, b[4] * 1.06, b[5] * 1.06, t, i % 2 == 0 ? 0x57504C : 0x4A4441, a);
        }
        for (int i = 0; i < 70; i++) {
            double k = Math.clamp((age - 24 - 22 * noise(i, 1)) / 24, 0, 1);
            if (k <= 0 || k >= 1) continue;
            double d = 0.3 + 0.9 * k, q = noise(i, 2) * Math.PI * 2;
            box(l, out, at.add(Math.cos(q) * d, Math.max(0.04, 1.8 * noise(i, 3) + 0.4 * k - 1.9 * k * k), Math.sin(q) * d), 0.06, 0.06, 0.06, i + k * 4, noise(i, 4) < 0.5 ? 0x5F5852 : 0x3B3633, (float) (1 - k * k));
        }
        // One red feather, down after it all, and gone before it lands.
        double k = Math.clamp((age - 40) / 42, 0, 1);
        if (k > 0 && k < 1) {
            Vec3 q = at.add(Math.sin(k * 11) * 0.5, 2.9 - 2.6 * k, Math.cos(k * 7) * 0.3), u = new Vec3(Math.cos(k * 11) * 0.22, 0.1, Math.sin(k * 5) * 0.12);
            line(l, out, q.subtract(u), q.add(u), 0.13, argb(0xD8331E, (float) Math.min(1, (1 - k) * 4)), argb(0xF2A03A, (float) Math.min(1, (1 - k) * 4)));
        }
    }

    private static void embers(PoseStack.Pose l, VertexConsumer out, Vec3 at, double age, double left) {
        // Cracks of fire show through the ash, and then it all goes up at once.
        double burst = age - 34;
        if (burst > 0 && burst < 16) {
            double k = burst / 16;
            wave(l, out, at, 6 * (1 - (1 - k) * (1 - k)), 1.6, 1.8 * (1 - k), 0xFF8A2C, (float) (1 - k) * 0.8f);
            for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 7; i++) {
                // Two wings of fire, open for a moment.
                double open = Math.sin(Math.min(1, k * 1.6) * Math.PI / 2), t = (0.15 + i * 0.16) * open;
                Vec3 u = side(at.normalize()).scale(side), tip = at.add(0, 1.3, 0).add(u.scale(Math.cos(t) * (2.5 - i * 0.13) * open)).add(0, Math.sin(t) * 2.4 * open, 0);
                line(l, out, at.add(0, 1.2, 0), tip, 0.32, argb(0xFFE3A0, (float) (1 - k)), argb(0xF0501A, (float) (1 - k) * 0.3f));
            }
        }
        for (int i = 0; i < 26; i++) {
            double k = (age * 0.035 + noise(i, 1)) % 1, q = noise(i, 2) * Math.PI * 2;
            box(l, out, at.add(Math.cos(q) * 0.55, 0.2 + 2.6 * k, Math.sin(q) * 0.55), 0.045, 0.045, 0.045, i, noise(i, 3) < 0.4 ? 0xFFD27A : 0xFF6A22, (float) ((1 - k) * Math.clamp((left + 10) / 20, 0, 1)));
        }
    }

    // ---- Twenty Pieces of Silver ----

    /** One of the coins turns over its head and drops into its pocket. */
    private static void coin(PoseStack pose, SubmitNodeCollector out, Vec3 at, double age) {
        double k = age / 26;
        if (k >= 1) return;
        double y = 0.2 + 1.5 * k - 2.4 * k * k, t = age * 0.6, r = 0.03 * Math.min(1, (1 - k) * 5);
        Vec3 u = new Vec3(Math.cos(t), 0, Math.sin(t)), n = new Vec3(-u.z, 0, u.x), c = at.add(0, y, 0);
        String[] coin = {"..rrrr..", ".rhffsr.", "rhfssffr", "rffssfdr", "rfsfsfdr", "rffssddr", ".rfdddr.", "..rrrr.."};
        // Its near face is drawn last, for see-through sheets don't sort themselves.
        double near = n.dot(c) < 0 ? 1 : -1;
        soft(pose, out, (l, v) -> {
            for (int face = -1; face <= 1; face++) for (int j = 0; j < 8; j++) for (int i = 0; i < 8; i++) {
                int rgb = switch (coin[j].charAt(i)) { case 'r' -> 0x8C94A0; case 'h' -> 0xFFFFFF; case 'f' -> 0xDCE1E8; case 's' -> 0x9AA2AE; case 'd' -> 0xB9C0CA; default -> -1; };
                if (rgb == -1) continue;
                double x = (i - 4) * r * 2;
                if (face == 0) rgb = shade(rgb, 0.7);
                Vec3 q = c.add(u.scale(x)).add(0, (4 - j) * r * 2, 0).add(n.scale(face * near * 0.035)), e = u.scale(r * 2), w = new Vec3(0, -r * 2, 0);
                quad(l, v, q, q.add(e), q.add(e).add(w), q.add(w), argb(rgb, 1), argb(rgb, 1));
                // Its edge, seen when it's side on.
                if (face == 0) for (Vec3 side : new Vec3[] {q, q.add(e)}) quad(l, v, side.add(n.scale(0.034)), side.subtract(n.scale(0.034)), side.subtract(n.scale(0.034)).add(w), side.add(n.scale(0.034)).add(w), argb(0x7C8490, 1), argb(0x7C8490, 1));
            }
        });
    }

    // ---- The Alicorn, Jacob's Ladder, the Offending Eye, the Winged Sandals ----

    /** White light goes round them from the feet up, in the horn's own twist. */
    private static void horn(PoseStack.Pose l, VertexConsumer out, Vec3 at, double age) {
        double k = age / 26;
        if (k >= 1) return;
        for (int s = 0; s < 2; s++) {
            Vec3 was = null;
            for (int i = 0; i <= 26; i++) {
                double f = k * 1.5 - i * 0.018;
                if (f < 0 || f > 1) { was = null; continue; }
                double t = f * 13 + s * Math.PI, r = 0.75 * (1 - 0.75 * f);
                Vec3 q = at.add(Math.cos(t) * r, f * 2.9, Math.sin(t) * r);
                if (was != null) line(l, out, was, q, 0.11, argb(0xFFFFFF, 1 - i / 27f), argb(0xDDEBFF, 1 - (i + 1) / 27f));
                was = q;
            }
        }
        wave(l, out, at, 0.4 + 2.2 * k, 0.5, 0.4 * (1 - k), 0xEAF2FF, (float) (1 - k) * 0.7f);
    }

    /** The light runs up it (or down) a moment before the eye does. */
    private static void ladder(PoseStack.Pose l, VertexConsumer out, Vec3 at, double tall, double age) {
        double k = age / 18, head = Math.min(1, k) * tall;
        float a = (float) Math.clamp((36 - age) / 16, 0, 1);
        for (int i = 0; i < 10; i++) {
            double y = head - Math.signum(tall) * i * 0.55;
            if (y * Math.signum(tall) < 0 || k > 1.3) continue;
            ringAt(l, out, at.add(0, y, 0), 0.55 + i * 0.05, 0.12, 0xFFE9A6, a * (1 - i / 10f));
        }
        Vec3 u = side(at.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : new Vec3(at.x, 0, at.z).normalize());
        for (int s = -1; s <= 1; s += 2) line(l, out, at.add(u.scale(0.45 * s)), at.add(u.scale(0.45 * s)).add(0, head, 0), 0.16, argb(0xFFDC8A, a * 0.7f), argb(0xFFF6D8, a * 0.7f));
        wave(l, out, at, 0.5 + 1.6 * Math.min(1, k), 0.5, 0.2, 0xFFE09A, a * 0.6f);
    }

    /** An eye stands open on whatever gave the offence, slit and all, and shuts on it. */
    private static void offended(PoseStack.Pose l, VertexConsumer out, Vec3 at, float high, double age) {
        double k = age / 22;
        if (k >= 1) return;
        Vec3 n = at.normalize(), u = side(n), w = u.cross(n);
        double wide = 0.75 * Math.max(1, high * 0.6), lid = Math.sin(Math.min(1, age / 4) * Math.PI / 2) * (age > 14 ? Math.max(0, 1 - (age - 14) / 6) : 1);
        Vec3 c = at.subtract(n.scale(high * 0.5 + 0.4));
        int steps = 12;
        for (int i = 0; i < steps; i++) {
            double x0 = -1 + 2.0 * i / steps, x1 = -1 + 2.0 * (i + 1) / steps, h0 = Math.floor((1 - x0 * x0) * 6) / 6 * 0.55 * lid, h1 = Math.floor((1 - x1 * x1) * 6) / 6 * 0.55 * lid;
            Vec3 a0 = c.add(u.scale(x0 * wide)), a1 = c.add(u.scale(x1 * wide)), up0 = w.scale(h0 * wide), up1 = w.scale(h1 * wide);
            quad(l, out, a0.subtract(up0), a1.subtract(up1), a1.add(up1), a0.add(up0), argb(0xA31414, 0.75f), argb(0xE0641E, 0.75f));
            line(l, out, a0.add(up0), a1.add(up1), 0.07, argb(0xFFB45A, 1), argb(0xFFB45A, 1));
            line(l, out, a0.subtract(up0), a1.subtract(up1), 0.07, argb(0xFFB45A, 1), argb(0xFFB45A, 1));
        }
        line(l, out, c.subtract(w.scale(0.5 * wide * lid)), c.add(w.scale(0.5 * wide * lid)), 0.2, argb(0xFFF6CF, 1), argb(0xFFF6CF, 1));
    }

    private static void step(PoseStack.Pose l, VertexConsumer out, Vec3 at, double age) {
        double k = age / 12;
        if (k >= 1) return;
        ringAt(l, out, at.add(0, 0.04, 0), 0.25 + 0.75 * k, 0.12, 0xE9F2FF, (float) (1 - k) * 0.9f);
        // Two small feathers knocked loose.
        for (int i = 0; i < 6; i++) {
            double t = i * Math.PI / 3 + 0.4;
            Vec3 d = new Vec3(Math.cos(t), 0, Math.sin(t)), q = at.add(d.scale(0.3 + 0.6 * k)).add(0, 0.1 - 0.5 * k * k, 0);
            line(l, out, q, q.add(d.scale(0.16)).add(0, 0.08, 0), 0.06, argb(0xFFFFFF, (float) (1 - k)), argb(0xBFD4F2, (float) (1 - k)));
        }
    }

    // ---- The Burner, the Silver Swarm, the Four Rivers, Moon Boots ----

    /** Ragged red flame, low about the legs and thin at the shoulders. {@code time} is the world's, so it burns on evenly however often it's told. */
    private static void burn(PoseStack.Pose l, VertexConsumer out, Vec3 at, float yaw, float high, float wide, double time, double age, double left) {
        // It starts at the hand that wears it, drops, and takes at the feet.
        if (age < 6) {
            double y0 = Math.toRadians(yaw), fall = Math.clamp((age - 1.5) / 3.5, 0, 1), big = 0.09 + 0.03 * Math.sin(age * 3);
            Vec3 hand = at.add(-Math.cos(y0) * 0.4 + Math.sin(y0) * -0.1, high * 0.4 * (1 - fall * fall) + 0.05, -Math.sin(y0) * 0.4 + Math.cos(y0) * 0.1);
            box(l, out, hand, big, big, big, age * 0.4, 0xFF7A24, 1);
            box(l, out, hand.add(0, big * 1.2, 0), big * 0.6, big * 0.6, big * 0.6, age * 0.6, 0xFFD98A, 1);
        }
        float going = (float) (Math.clamp((left + 10) / 10, 0, 1) * Math.clamp((age - 4) / 8, 0, 1));
        if (going <= 0) return;
        for (int i = 0; i < 64; i++) {
            double k = (time * (0.045 + 0.03 * noise(i, 1)) + noise(i, 2)) % 1, t = i * 2.39996 + 0.5 * Math.sin(time * 0.1 + i);
            double r = wide * (0.72 - 0.3 * k), y = Math.min(1, Math.max(0.1, (age - 4) / 10)) * high * (0.02 + 0.3 * noise(i, 3) * noise(i, 3) + 0.5 * k), big = (0.02 + 0.06 * (1 - k)) * (0.7 + 0.6 * noise(i, 4));
            // Shader packs brighten light, and these would burn out to white.
            int c = Shaders.on() ? k < 0.18 ? 0xD8761C : k < 0.5 ? 0xA8380A : 0x8A160C : k < 0.18 ? 0xFFD98A : k < 0.5 ? 0xFF7A24 : 0xD2281A;
            box(l, out, at.add(Math.cos(t) * r, y, Math.sin(t) * r), big, big * 1.9, big, t, c, going * (float) Math.min(1, (1 - k) * 2.2) * 0.92f);
        }
        ringAt(l, out, at.add(0, 0.05, 0), wide * (1.35 + 0.1 * Math.sin(time * 0.7)), wide * 0.6, 0x8E2412, going * 0.4f);
    }

    private static void smoke(PoseStack.Pose l, VertexConsumer out, Vec3 at, float high, double time, double left) {
        float going = (float) Math.clamp((left + 16) / 16, 0, 1);
        for (int i = 0; i < 16; i++) {
            double k = (time * 0.018 + noise(i, 5)) % 1, t = noise(i, 6) * Math.PI * 2 + k * 2, r = 0.12 + 0.4 * k, big = 0.07 + 0.17 * k;
            box(l, out, at.add(Math.cos(t) * r, high * 0.9 + 1.5 * k, Math.sin(t) * r), big, big, big, i + k, i % 3 == 0 ? 0x3B3230 : 0x1D1817, going * (float) (Math.min(1, k * 5) * (1 - k)) * 0.55f);
        }
    }

    /** Bright specks pour out of the vial at the hip and run over the whole body, a few always going back. */
    private static void swarm(PoseStack.Pose l, VertexConsumer out, Vec3 at, float yaw, float high, double time, double left) {
        float going = (float) Math.clamp((left + 12) / 12, 0, 1);
        double y0 = Math.toRadians(yaw);
        Vec3 r = new Vec3(-Math.cos(y0), 0, -Math.sin(y0)), f = new Vec3(-Math.sin(y0), 0, Math.cos(y0));
        for (int i = 0; i < 90; i++) {
            double k = (time * (0.008 + 0.007 * noise(i, 1)) + noise(i, 2)) % 1, t = noise(i, 3) * Math.PI * 2 + (i % 2 == 0 ? 9 : -9) * k;
            // Up from the hip, over the shoulders, and down to the feet: a body's own width at each height.
            double h = 0.5 + 0.47 * Math.sin(k * Math.PI * 2 + noise(i, 4) * 2), broad = h > 0.77 ? 0.29 : h > 0.4 ? 0.52 : 0.3, deep = h > 0.77 ? 0.29 : 0.19;
            double x = Math.cos(t), z = Math.sin(t), over = 1.04 / Math.max(Math.abs(x), Math.abs(z));
            Vec3 q = at.add(r.scale(x * over * broad)).add(f.scale(z * over * deep)).add(0, h * high, 0);
            boolean lit = noise(i, (int) (time / 4)) > 0.8;
            double big = lit ? 0.03 : 0.022;
            box(l, out, q, big, big, big, t, lit ? 0xFFFFFF : i % 3 == 0 ? 0x9FB0C2 : 0xD5DEE8, going);
        }
    }

    private static final int[][] WATERS = {{0x6B4A2C, 0x4E7A33}, {0xFFB24A, 0xE0341A}, {0x7CC8FF, 0x2A6BE0}, {0xF4FBFF, 0xA9D4E6}};

    /** The river that was turned to goes once round its wearer from the feet up: clods, fire, water or wind. */
    private static void river(PoseStack.Pose l, VertexConsumer out, Vec3 at, int which, double age) {
        int[] c = WATERS[Math.floorMod(which, 4)];
        double run = age / 44;
        for (int i = 0; i < 70; i++) {
            double f = run * 1.7 - i * 0.01;
            if (f <= 0 || f >= 1) continue;
            double t = f * 11, r = 0.72 + 0.12 * Math.sin(i * 1.7) - (which == 3 ? -0.35 * f : 0), y = 0.1 + 1.9 * f;
            float a = (float) ((1 - i / 70.0) * Math.min(1, (1 - f) * 5));
            double big = which == 0 ? 0.06 + 0.07 * noise(i, 1) : which == 3 ? 0.035 : 0.09 - i * 0.0008;
            // Earth is heavy, and drops as it goes.
            if (which == 0) y = Math.max(0.06, y * (1 - 0.7 * i / 70.0));
            double jump = which == 1 ? 0.13 * noise(i, (int) (age / 2)) : 0;
            box(l, out, at.add(Math.cos(t) * r, y + jump, Math.sin(t) * r), big, which == 3 ? 0.02 : big, big, t, noise(i, 2) < 0.55 ? c[0] : c[1], which == 0 ? Math.min(1, a * 2) : a);
        }
        // Where it goes under again.
        double k = age / 26;
        if (k < 1) wave(l, out, at, 0.5 + 1.8 * k, 0.4, which == 0 ? 0 : 0.35 * (1 - k), c[1], (float) (1 - k) * 0.7f);
    }

    /** Grey dust goes out in a ring and is slow to settle, as it is up there; two ridged prints stay a while. */
    private static void landing(PoseStack.Pose l, VertexConsumer out, Vec3 at, Vec3 way, double age) {
        for (int i = 0; i < 48; i++) {
            double k = Math.clamp(age / (44 + 30 * noise(i, 1)), 0, 1);
            if (k >= 1) continue;
            double t = i * Math.PI * 2 / 48 + noise(i, 2) * 0.2, far = 0.25 + (1 + 0.9 * noise(i, 3)) * (1 - (1 - k) * (1 - k)), y = 0.05 + 0.45 * (0.35 + 0.65 * noise(i, 4)) * Math.sin(Math.PI * Math.min(1, k * 1.15)), big = 0.045 + 0.05 * noise(i, 5);
            box(l, out, at.add(Math.cos(t) * far, y, Math.sin(t) * far), big, big, big, i, i % 3 == 0 ? 0xE4E6EA : 0xB4B8C0, (float) Math.min(1, (1 - k) * 2.5) * 0.9f);
        }
        float a = (float) Math.clamp((100 - age) / 40, 0, 1) * 0.6f;
        Vec3 f = new Vec3(way.x, 0, way.z).normalize(), r = new Vec3(-f.z, 0, f.x);
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 6; i++) {
            Vec3 c = at.add(r.scale(0.15 * s)).add(f.scale(-0.2 + 0.08 * i)).add(0, 0.045, 0), u = r.scale(i == 2 ? 0.08 : 0.11), w = f.scale(0.026);
            quad(l, out, c.subtract(u).subtract(w), c.add(u).subtract(w), c.add(u).add(w), c.subtract(u).add(w), argb(0x6B707C, a), argb(0x6B707C, a));
        }
    }

    // ---- The Devourer ----

    private record Block(Vec3 at, Vec3 x, Vec3 y, Vec3 z, int rgb) {}

    /** They snap shut, chew twice, and a moment after they're home it goes down. */
    private static final double[] EATEN = {3.5, 11, 16, 28};

    private static void eats(Minecraft mc, Playing p, double age) {
        while (p.heard < EATEN.length && age >= EATEN[p.heard]) {
            Vec3 at = p.heard == 3 ? p.show.to() : p.show.from();
            var sound = p.heard == 0 ? darktorch.abyss.AbyssSounds.DEVOURER_BITE : p.heard == 3 ? darktorch.abyss.AbyssSounds.DEVOURER_GULP : darktorch.abyss.AbyssSounds.DEVOURER_CHEW;
            mc.level.playLocalSound(at.x, at.y, at.z, sound.get(), net.minecraft.sounds.SoundSource.PLAYERS, 1, 1, false);
            p.heard++;
        }
    }

    /** Its own steel jaws, as big as what they shut on. They chew twice, and go back down the wearer's throat. */
    private static void gulp(PoseStack.Pose l, VertexConsumer out, Vec3 at, Vec3 mouth, double high, double age) {
        double back = Math.clamp((age - 17) / 8, 0, 1);
        if (back >= 1) return;
        double bite = age < 2.5 ? 0.35 + 0.8 * Math.min(1, age / 1.2) : age < 4 ? 1.15 * (1 - (age - 2.5) / 1.5) : age < 6 ? 0 : age < 16 ? 0.32 * Math.abs(Math.sin((age - 6) * Math.PI / 5)) : 0;
        Vec3 f = at.subtract(mouth).multiply(1, 0, 1);
        f = f.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : f.normalize();
        double shut = age < 4 ? 0 : Math.exp(-(age - 4) * 0.7) * 0.14;
        maw(l, out, at.lerp(mouth, back * back), f, high * 0.62 * (1 - 0.88 * back) * (1 + shut), bite);
        // What is left over.
        if (age > 3) for (int i = 0; i < 26; i++) {
            double t = (age - 3 - (i % 3) * 5) / 13;
            if (t <= 0 || t >= 1) continue;
            double w = noise(i, 1) * Math.PI * 2, r = high * 0.5 + t * (0.5 + noise(i, 2)), big = 0.03 + 0.035 * noise(i, 3);
            box(l, out, at.add(Math.cos(w) * r, (1 + noise(i, 4)) * t - 2.4 * t * t, Math.sin(w) * r), big, big, big, i, i % 4 == 0 ? 0x2B7BB4 : 0xE6D9BD, (float) Math.min(1, (1 - t) * 3));
        }
    }

    /** Wide open before the wearer's face, and shut again behind what flew out of it. */
    private static void spit(PoseStack.Pose l, VertexConsumer out, Vec3 at, Vec3 way, double age) {
        double big = 0.42 * Math.min(1, age / 2) * Math.clamp((15 - age) / 4, 0, 1);
        if (big > 0) maw(l, out, at.add(way.scale(0.55)), way.normalize(), big, age < 6 ? Math.min(1, age / 1.5) : Math.max(0, 1 - (age - 6) / 2));
        Vec3 s = side(way), u = s.cross(way);
        for (int i = 0; i < 24; i++) {
            double t = age / (12 + 10 * noise(i, 1)), a = i * 2.39996;
            if (t >= 1) continue;
            double r = 0.7 * noise(i, 2) * t;
            box(l, out, at.add(way.scale(0.7 + 3.4 * t * (0.4 + noise(i, 3)))).add(s.scale(Math.cos(a) * r)).add(u.scale(Math.sin(a) * r)).add(0, -1.5 * t * t, 0), 0.04, 0.04, 0.04, i, i % 3 == 0 ? 0xBFE3F2 : 0x3E93C6, (float) Math.min(1, (1 - t) * 2));
        }
    }

    /** Two jaws hung at the back, open by so much, with a tongue between them. way: where they open to. */
    private static void maw(PoseStack.Pose l, VertexConsumer out, Vec3 at, Vec3 way, double big, double open) {
        Vec3 r = side(way), up = r.cross(way), hinge = at.subtract(way.scale(big));
        List<Block> all = new ArrayList<>();
        for (int j = -1; j <= 1; j += 2) {
            double t = open * (j > 0 ? 0.95 : 0.6);
            Vec3 d = way.scale(Math.cos(t)).add(up.scale(j * Math.sin(t))), n = up.scale(j * Math.cos(t)).subtract(way.scale(Math.sin(t)));
            Vec3 plate = hinge.add(n.scale(big * 0.42));
            all.add(new Block(plate.add(d.scale(big)), r.scale(big * 0.95), n.scale(big * 0.13), d.scale(big), 0x7E95AE));
            all.add(new Block(plate.add(d.scale(big * 0.9)).add(n.scale(big * 0.2)), r.scale(big * 0.6), n.scale(big * 0.1), d.scale(big * 0.7), 0xA9BDD0));
            all.add(new Block(plate.add(d.scale(big)).subtract(n.scale(big * 0.15)), r.scale(big * 0.82), n.scale(big * 0.04), d.scale(big * 0.88), 0x1B2A3F));
            for (int i = 0; i < 13; i++) {
                // Three down each side, seven across the front; the two jaws' teeth go between each other's.
                double x = i < 6 ? (i % 2 == 0 ? -0.84 : 0.84) : (i - 9) * 0.27 + (j > 0 ? 0 : 0.1), z = i < 6 ? 0.55 + 0.42 * (i / 2) + (j > 0 ? 0 : 0.18) : 1.86;
                double tall = i == 7 || i == 11 ? 0.3 : 0.19 + 0.06 * noise(i, j + 3);
                all.add(new Block(plate.add(d.scale(big * z)).add(r.scale(big * x)).subtract(n.scale(big * (0.13 + tall))), r.scale(big * 0.1), n.scale(big * tall), d.scale(big * 0.1), i % 3 == 0 ? 0xD8C7A2 : 0xF1E7CF));
            }
        }
        double lies = open * 0.3;
        Vec3 d = way.scale(Math.cos(lies)).subtract(up.scale(Math.sin(lies)));
        all.add(new Block(hinge.add(d.scale(big * 0.85)).subtract(up.scale(big * 0.1)), r.scale(big * 0.4), up.scale(big * 0.07), d.scale(big * 0.75), 0x2B7BB4));
        all.sort(java.util.Comparator.comparingDouble(b -> -b.at.lengthSqr()));
        for (Block b : all) {
            sideOf(l, out, b.at, b.y, b.x, b.z, b.rgb, 1);
            sideOf(l, out, b.at, b.z, b.x, b.y, b.rgb, 0.82);
            sideOf(l, out, b.at, b.x, b.z, b.y, b.rgb, 0.66);
        }
    }

    /** Whichever of a block's two sides that way faces the eye. */
    private static void sideOf(PoseStack.Pose l, VertexConsumer out, Vec3 c, Vec3 n, Vec3 u, Vec3 w, int rgb, double lit) {
        Vec3 near = c.add(n).dot(n) < 0 ? c.add(n) : c.subtract(n).dot(n) > 0 ? c.subtract(n) : null;
        if (near == null) return;
        if (near.y < c.y - 1e-3 && lit == 1) lit = 0.6;
        int colour = argb(shade(rgb, lit), 1);
        quad(l, out, near.subtract(u).subtract(w), near.add(u).subtract(w), near.add(u).add(w), near.subtract(u).add(w), colour, colour);
    }

    // ---- The Beak ----

    /** The breath it kept, in the colour of the cloud it came from, as far as it reaches. */
    private static void breath(PoseStack.Pose l, VertexConsumer out, Vec3 at, Vec3 way, int rgb, double age) {
        Vec3 s = side(way), u = s.cross(way);
        for (int i = 0; i < 90; i++) {
            double t = (age - 9 * noise(i, 1)) / 26;
            if (t <= 0 || t >= 1) continue;
            double far = 8 * (1 - Math.pow(1 - t, 2.4)) * (0.55 + 0.45 * noise(i, 2)), a = i * 2.39996 + t, r = far * 0.5 * Math.sqrt(noise(i, 3));
            double big = 0.05 + (0.1 + 0.2 * noise(i, 4)) * Math.sqrt(t);
            box(l, out, at.add(way.scale(far)).add(s.scale(Math.cos(a) * r)).add(u.scale(Math.sin(a) * r)).add(0, 0.5 * t * t, 0), big, big * 0.75, big, i + t, shade(rgb, 0.8 + 0.45 * noise(i, 5)), (float) (0.5 * Math.min(1, (1 - t) * 2)));
        }
    }

    // ---- The Whole Armour ----

    private static final int WHITE = 0xFFF6DC, GOLD = 0xFFD068, AMBER = 0xF59A2C;

    /** An upright tongue of fire, broad below and fine above, standing on a point. */
    private static void tongue(PoseStack.Pose l, VertexConsumer out, Vec3 foot, double high, double wide, double yaw, float a) {
        if (high < 0.03) return;
        flare(l, out, foot.add(0, high * 0.16, 0), wide, high * 0.16, yaw, WHITE, a);
        flare(l, out, foot.add(0, high * 0.45, 0), wide * 0.74, high * 0.14, yaw, GOLD, a);
        flare(l, out, foot.add(0, high * 0.71, 0), wide * 0.48, high * 0.13, yaw, 0xFFBC4A, a);
        flare(l, out, foot.add(0, high * 0.92, 0), wide * 0.24, high * 0.1, yaw, AMBER, a);
    }

    /** A block of fire, which lights itself. */
    private static void flare(PoseStack.Pose l, VertexConsumer out, Vec3 c, double wide, double high, double yaw, int rgb, float a) {
        double s = Math.sin(yaw), k = Math.cos(yaw);
        Vec3 x = new Vec3(k * wide, 0, -s * wide), y = new Vec3(0, high, 0), z = new Vec3(s * wide, 0, k * wide);
        int front = argb(rgb, a), side = argb(shade(rgb, 0.93), a);
        face(l, out, c.add(y), x, z, front);
        face(l, out, c.add(z), x, y, front);
        face(l, out, c.subtract(z), x, y, front);
        face(l, out, c.add(x), z, y, side);
        face(l, out, c.subtract(x), z, y, side);
    }

    /** Light is drawn to the raised Sword in the silence; then a ring at each piece as it catches, and a great one for the wings. */
    private static void lights(PoseStack.Pose l, VertexConsumer out, Vec3 at, double age) {
        if (age < ArchangelLook.BEATS[0]) for (int i = 0; i < 46; i++) {
            double k = (age * 0.045 + noise(i, 31)) % 1, t = noise(i, 32) * Math.PI * 2 + k, r = 3.6 * (1 - k) * (1 - k), big = 0.02 + 0.03 * k;
            box(l, out, at.add(Math.cos(t) * r, Mth.lerp(k, 0.3 + 2.4 * noise(i, 33), 3.3), Math.sin(t) * r), big, big, big, t, k > 0.6 ? WHITE : GOLD, (float) (Math.min(1, age / 10) * Math.min(1, k * 4) * 0.8));
        }
        double[] high = {0.2, 0.85, 1.25, 1.1, 1.8};
        for (int i = 0; i < high.length; i++) {
            double k = (age - ArchangelLook.BEATS[i]) / 10;
            if (k < 0 || k > 1) continue;
            ringAt(l, out, at.add(0, high[i], 0), 0.4 + 1.7 * Math.sqrt(k), 0.5, GOLD, (float) (1 - k) * 0.9f);
            for (int j = 0; j < 18; j++) {
                double t = j * Math.PI / 9 + i, r = 0.4 + (1 + noise(j, 34)) * Math.sqrt(k), big = 0.055 * (1 - k);
                box(l, out, at.add(Math.cos(t) * r, high[i] + (noise(j, 35) - 0.2) * 1.3 * k, Math.sin(t) * r), big, big * 1.8, big, t, WHITE, 1);
            }
        }
        double w = (age - ArchangelLook.WINGS) / 16;
        if (w >= 0 && w <= 1) {
            ringAt(l, out, at.add(0, 1.3, 0), 0.6 + 5 * Math.sqrt(w), 1.6, WHITE, (float) (1 - w) * 0.7f);
            for (int j = 0; j < 40; j++) {
                double t = j * 2.39996, r = 0.6 + 4 * noise(j, 36) * Math.sqrt(w), big = 0.07 * (1 - w);
                box(l, out, at.add(Math.cos(t) * r, 1.2 + 2.6 * noise(j, 37) * Math.sqrt(w) - w, Math.sin(t) * r), big, big, big, t + w * 3, j % 3 == 0 ? WHITE : GOLD, 1);
            }
        }
        double lit = Math.clamp((age - ArchangelLook.BEATS[2]) / 30, 0, 1);
        if (lit > 0) {
            // The air about them is bright.
            Vec3 c = at.add(0, 1.2, 0), n = c.normalize(), u = side(n), w1 = u.cross(n);
            double r = 2.7 + 0.12 * Math.sin(age * 0.17);
            for (int i = 0; i < 20; i++) {
                double t0 = Math.PI * i / 10, t1 = Math.PI * (i + 1) / 10;
                quad(l, out, c, c, c.add(u.scale(Math.cos(t1) * r)).add(w1.scale(Math.sin(t1) * r)), c.add(u.scale(Math.cos(t0) * r)).add(w1.scale(Math.sin(t0) * r)), argb(GOLD, (float) lit * 0.34f), argb(GOLD, 0));
            }
        }
        if (age > ArchangelLook.WINGS) for (int i = 0; i < 10; i++) {
            double k = (age * 0.022 + noise(i, 38)) % 1, t = noise(i, 39) * Math.PI * 2 + k, r = 0.5 + 0.3 * noise(i, 40), big = 0.03 * (1 - k);
            box(l, out, at.add(Math.cos(t) * r, 0.3 + 2.4 * k, Math.sin(t) * r), big, big * 1.6, big, t, GOLD, (float) Math.min(1, k * 6));
        }
    }

    /** The Sword wheels about its bearer with its point out, turning every way as it goes, and drags its fire behind it. */
    private static void turning(PoseStack pose, SubmitNodeCollector out, Vec3 at, double age, double left, boolean own) {
        double grown = Math.clamp(age / 8, 0, 1) * Math.clamp((left + 4) / 8, 0, 1);
        if (grown <= 0) return;
        double turn = age * 0.42, tilt = own ? 0.1 : 0.34, sways = age * 0.06;
        Vec3 n = new Vec3(Math.sin(tilt) * Math.cos(sways), Math.cos(tilt), Math.sin(tilt) * Math.sin(sways)), u = side(n), w = u.cross(n), c = at.add(0, own ? 0.75 : 1.05, 0);
        Vec3 way = u.scale(Math.cos(turn)).add(w.scale(Math.sin(turn)));
        pose.pushPose();
        Vec3 hilt = c.add(way.scale(0.75 + 0.45 * grown));
        pose.translate(hilt.x, hilt.y, hilt.z);
        pose.rotate(new org.joml.Quaternionf().rotationTo(0, 1, 0, (float) way.x, (float) way.y, (float) way.z));
        pose.rotate(Axis.YP.rotation((float) (age * 0.23)));
        float big = (float) (0.4 + 0.75 * grown);
        pose.scale(big, big, big);
        pose.translate(0, 0.5, 0);
        ItemStack sword = new ItemStack(Relics.MICHAELS_SWORD.get());
        sword.set(net.minecraft.core.component.DataComponents.ITEM_MODEL, DarkTorchMod.id("michaels_sword_wheels"));
        Minecraft mc = Minecraft.getInstance();
        ITEM.clear();
        mc.getItemModelResolver().updateForTopItem(ITEM, sword, ItemDisplayContext.NONE, mc.level, null, 0);
        ITEM.submit(pose, out, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
        glow(pose, out, (l, v) -> {
            int parts = 26;
            for (int i = 0; i < parts; i++) {
                double t0 = turn - i * 0.13, t1 = turn - (i + 1) * 0.13, k = 1 - i / (double) parts, k1 = 1 - (i + 1) / (double) parts;
                Vec3 a = u.scale(Math.cos(t0)).add(w.scale(Math.sin(t0))), b = u.scale(Math.cos(t1)).add(w.scale(Math.sin(t1)));
                double near = 1.25, far = near + 1.75 * grown;
                int edge = argb(k > 0.8 ? WHITE : k > 0.45 ? GOLD : AMBER, (float) (k * k * 0.5 * grown)), next = argb(k1 > 0.8 ? WHITE : k1 > 0.45 ? GOLD : AMBER, (float) (k1 * k1 * 0.5 * grown));
                vertex(l, v, c.add(a.scale(far - 0.9 * k)), argb(GOLD, 0));
                vertex(l, v, c.add(b.scale(far - 0.9 * k1)), argb(GOLD, 0));
                vertex(l, v, c.add(b.scale(far)), next);
                vertex(l, v, c.add(a.scale(far)), edge);
            }
        });
        burning(pose, out, (l, v) -> {
            for (int i = 0; i < 16; i++) {
                double k = (i + (age * 0.5) % 1) / 16, t = turn - k * 2.6, r = 1.7 + 1.2 * noise(i, 59), big1 = 0.085 * (1 - k) * grown;
                Vec3 a = u.scale(Math.cos(t)).add(w.scale(Math.sin(t)));
                box(l, v, c.add(a.scale(r)).add(0, 0.5 * k + 0.1 * noise(i, 60), 0), big1, big1 * 1.7, big1, t, k < 0.3 ? WHITE : k < 0.65 ? GOLD : AMBER, 1);
            }
        });
    }

    /** The rush of wind that breaks the silence, ten blocks out along the ground. */
    private static void gust(PoseStack.Pose l, VertexConsumer out, Vec3 at, double age) {
        double k = age / 16;
        if (k > 1) return;
        double r = 10 * (1 - (1 - k) * (1 - k));
        wave(l, out, at, r, 3.2, 0.9 * (1 - k), 0xE9E4D6, (float) (1 - k) * 0.55f);
        for (int i = 0; i < 70; i++) {
            double t = i * 2.39996, d = r * (0.8 + 0.25 * noise(i, 41)), big = (0.04 + 0.07 * noise(i, 42)) * (1 - k * 0.6);
            box(l, out, at.add(Math.cos(t) * d, 0.1 + 0.9 * noise(i, 43) * Math.sin(k * Math.PI), Math.sin(t) * d), big, big, big, t + age, i % 2 == 0 ? 0xCFC8B6 : 0x9B9484, (float) (1 - k));
        }
    }

    /** Each step they take burns for a second behind them. */
    private static void trodden(PoseStack.Pose l, VertexConsumer out, Playing p, Vec3 cam, double time) {
        double[] last = p.trod.isEmpty() ? null : p.trod.getLast();
        Minecraft mc = Minecraft.getInstance();
        Entity e = mc.level == null ? null : mc.level.getEntity(p.show.entity());
        if (e != null && e.onGround() && time - p.from > ArchangelLook.BEATS[0] && (last == null || p.at.distanceToSqr(last[0], last[1], last[2]) > 0.55)) p.trod.add(new double[] {p.at.x, p.at.y, p.at.z, time});
        p.trod.removeIf(d -> time - d[3] > 24);
        for (int i = 0; i < p.trod.size(); i++) {
            double[] d = p.trod.get(i);
            double old = (time - d[3]) / 24, foot = Math.floorMod((long) (d[0] * 7 + d[2] * 11), 2L) == 0 ? 0.14 : -0.14;
            Vec3 at = new Vec3(d[0], d[1] + 0.02, d[2]).subtract(cam);
            for (int j = 0; j < 3; j++) tongue(l, out, at.add(foot + (noise(j, 44) - 0.5) * 0.3, 0, -foot + (noise(j, 45) - 0.5) * 0.3), (0.3 + 0.25 * noise(j, 46)) * (1 - old) * (0.85 + 0.15 * Math.sin(time * 0.8 + j * 2 + i)), 0.07 * (1 - old * 0.6), j, 1);
        }
    }

    /** All the fire runs up the Sword, and comes down in a line across the land. */
    private static void lastBlow(PoseStack.Pose l, VertexConsumer out, Playing p, Vec3 cam, double age) {
        Vec3 from = p.show.from(), way = p.show.to().subtract(from).multiply(1, 0, 1);
        double far = way.length();
        if (far < 1) return;
        Vec3 on = way.scale(1 / far);
        if (age < ArchangelLook.FALLS) {
            double up = Math.clamp(age / 9, 0, 1);
            for (int i = 0; i < 54; i++) {
                double k = (age * 0.11 + noise(i, 47)) % 1, t = i * 2.39996 + k * 5, y = Mth.lerp(k, 0.1, 2.2 + 3.4 * up), r = y < 2.2 ? 0.75 - 0.25 * k : 0.13 + 0.12 * noise(i, 48);
                tongue(l, out, p.at.subtract(cam).add(Math.cos(t) * r, y, Math.sin(t) * r), 0.3 + 0.4 * k * up, 0.06 + 0.04 * up, t, 1);
            }
            return;
        }
        int n = (int) Math.min(260, far * 2.6);
        if (p.ground == null) p.ground = lie(from, on, far, n);
        double since = age - ArchangelLook.FALLS, side = Math.atan2(on.x, on.z);
        for (int i = 1; i < n; i++) {
            double d = far * i / n, lit = since - d / 3.2;
            if (lit < 0 || lit > 26 || Double.isNaN(p.ground[i])) continue;
            double k = lit < 3 ? lit / 3 : Math.pow(1 - (lit - 3) / 23, 1.6), high = (1.5 + 2.9 * noise(i, 49) * noise(i, 58)) * (1 - 0.35 * d / far);
            Vec3 at = new Vec3(from.x + on.x * d, p.ground[i], from.z + on.z * d).subtract(cam);
            double off = (noise(i, 50) - 0.5) * 0.8;
            Vec3 foot = at.add(on.z * off, 0, -on.x * off);
            tongue(l, out, foot, high * k * (0.9 + 0.1 * Math.sin(age * 0.9 + i)), 0.2 * (0.4 + 0.6 * k), side + noise(i, 57), 1);
            for (int j = -1; j < 2; j += 2) tongue(l, out, at.add(on.z * j * (0.55 + 0.3 * noise(i, 51)), 0, -on.x * j * (0.55 + 0.3 * noise(i, 52))), high * (0.25 + 0.3 * noise(i, 61)) * k, 0.12 * k, side + j, 1);
        }
    }

    /** How high the ground is along a line, from a little above it to some way below. Where there's none, nothing burns. */
    private static double[] lie(Vec3 from, Vec3 on, double far, int n) {
        double[] at = new double[n];
        Minecraft mc = Minecraft.getInstance();
        double y = from.y;
        for (int i = 0; i < n; i++) {
            Vec3 top = new Vec3(from.x + on.x * far * i / n, y + 2.5, from.z + on.z * far * i / n);
            var hit = mc.level.clip(new net.minecraft.world.level.ClipContext(top, top.add(0, -7, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.ANY, net.minecraft.world.phys.shapes.CollisionContext.empty()));
            at[i] = hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? Double.NaN : hit.getLocation().y + 0.02;
            if (!Double.isNaN(at[i])) y = at[i];
        }
        return at;
    }

    /** It drops from them as ash. */
    private static void burntOut(PoseStack.Pose l, VertexConsumer out, Vec3 at, float high, double age) {
        for (int i = 0; i < 70; i++) {
            double k = age / 34 - noise(i, 53) * 0.3;
            if (k < 0 || k > 1) continue;
            double t = i * 2.39996 + k * 2, r = 0.35 + 0.9 * noise(i, 54) * Math.sqrt(k), big = 0.035 + 0.05 * noise(i, 55);
            box(l, out, at.add(Math.cos(t) * r, Math.max(0.03, high * (0.3 + 0.9 * noise(i, 56)) * (1 - k * k * 1.5)), Math.sin(t) * r), big, big * 0.5, big, t, k < 0.15 ? GOLD : i % 3 == 0 ? 0xC9C6BF : 0x85827C, (float) Math.min(1, (1 - k) * 3));
        }
    }

    // ---- Shapes: everything is where it is from the camera ----

    private static double noise(int i, int s) {
        long h = (i * 73428767L ^ s * 912931L) * 0x5DEECE66DL + 0xB;
        h ^= h >>> 17;
        h *= 0x9E3779B97F4A7C15L;
        return (h >>> 40 & 0xFFFF) / 65536.0;
    }

    private static int argb(int rgb, float a) {
        return Math.clamp((int) (a * 255), 0, 255) << 24 | rgb & 0xFFFFFF;
    }

    private static int shade(int rgb, double k) {
        return (int) Math.min(255, (rgb >> 16 & 255) * k) << 16 | (int) Math.min(255, (rgb >> 8 & 255) * k) << 8 | (int) Math.min(255, (rgb & 255) * k);
    }

    private static Vec3 side(Vec3 n) {
        Vec3 s = n.cross(new Vec3(0, 1, 0));
        return s.lengthSqr() < 1e-5 ? new Vec3(1, 0, 0) : s.normalize();
    }

    private static void quad(PoseStack.Pose l, VertexConsumer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int first, int last) {
        vertex(l, out, a, first);
        vertex(l, out, b, first);
        vertex(l, out, c, last);
        vertex(l, out, d, last);
    }

    private static void vertex(PoseStack.Pose l, VertexConsumer out, Vec3 p, int colour) {
        Shaders.finish(out.addVertex(l, (float) p.x, (float) p.y, (float) p.z).setColor(colour));
    }

    /** A line turned to face the eye. */
    private static void line(PoseStack.Pose l, VertexConsumer out, Vec3 a, Vec3 b, double wide, int ca, int cb) {
        Vec3 s = b.subtract(a).cross(a.add(b));
        s = s.lengthSqr() < 1e-12 ? new Vec3(0, wide / 2, 0) : s.normalize().scale(wide / 2);
        quad(l, out, a.add(s), a.subtract(s), b.subtract(s), b.add(s), ca, cb);
    }

    /** A block, turned about its height by yaw, with its faces lit from above as blocks are. */
    private static void box(PoseStack.Pose l, VertexConsumer out, Vec3 c, double hx, double hy, double hz, double yaw, int rgb, float a) {
        double s = Math.sin(yaw), k = Math.cos(yaw);
        Vec3 x = new Vec3(k * hx, 0, -s * hx), y = new Vec3(0, hy, 0), z = new Vec3(s * hz, 0, k * hz);
        face(l, out, c.add(y), x, z, argb(rgb, a));
        face(l, out, c.subtract(y), x, z, argb(shade(rgb, 0.5), a));
        face(l, out, c.add(z), x, y, argb(shade(rgb, 0.8), a));
        face(l, out, c.subtract(z), x, y, argb(shade(rgb, 0.8), a));
        face(l, out, c.add(x), z, y, argb(shade(rgb, 0.65), a));
        face(l, out, c.subtract(x), z, y, argb(shade(rgb, 0.65), a));
    }

    private static void face(PoseStack.Pose l, VertexConsumer out, Vec3 c, Vec3 u, Vec3 w, int colour) {
        // Only the ones that face the eye, or a see-through block would show its own back.
        Vec3 n = u.cross(w);
        if (n.dot(c) == 0) return;
        quad(l, out, c.subtract(u).subtract(w), c.add(u).subtract(w), c.add(u).add(w), c.subtract(u).add(w), colour, colour);
    }

    private static void disc(PoseStack.Pose l, VertexConsumer out, Vec3 c, Vec3 u, Vec3 w, double r, int colour, int n, double from, double age) {
        for (int i = 0; i < n; i++) {
            double t0 = Math.PI * 2 * i / n, t1 = Math.PI * 2 * (i + 1) / n;
            quad(l, out, c, c, c.add(u.scale(Math.cos(t1) * r)).add(w.scale(Math.sin(t1) * r)), c.add(u.scale(Math.cos(t0) * r)).add(w.scale(Math.sin(t0) * r)), colour, colour);
        }
    }

    private static void ringOn(PoseStack.Pose l, VertexConsumer out, Vec3 c, Vec3 u, Vec3 w, double r, double wide, int rgb, float a) {
        int n = 28;
        for (int i = 0; i < n; i++) {
            double t0 = Math.PI * 2 * i / n, t1 = Math.PI * 2 * (i + 1) / n;
            Vec3 d0 = u.scale(Math.cos(t0)).add(w.scale(Math.sin(t0))), d1 = u.scale(Math.cos(t1)).add(w.scale(Math.sin(t1)));
            quad(l, out, c.add(d0.scale(Math.max(0, r - wide))), c.add(d1.scale(Math.max(0, r - wide))), c.add(d1.scale(r)), c.add(d0.scale(r)), argb(rgb, 0), argb(rgb, a));
        }
    }

    /** A flat ring in the air. */
    private static void ringAt(PoseStack.Pose l, VertexConsumer out, Vec3 c, double r, double wide, int rgb, float a) {
        ringOn(l, out, c, new Vec3(1, 0, 0), new Vec3(0, 0, 1), r, wide, rgb, a);
    }

    /** A ring on the ground with a low curtain standing on its edge. */
    private static void wave(PoseStack.Pose l, VertexConsumer out, Vec3 c, double r, double wide, double high, int rgb, float a) {
        int n = Math.clamp((int) (r * 5), 24, 96);
        Vec3 up = new Vec3(0, high, 0), at = c.add(0, 0.07, 0);
        for (int i = 0; i < n; i++) {
            double t0 = Math.PI * 2 * i / n, t1 = Math.PI * 2 * (i + 1) / n, in = Math.max(0, r - wide);
            Vec3 d0 = new Vec3(Math.cos(t0), 0, Math.sin(t0)), d1 = new Vec3(Math.cos(t1), 0, Math.sin(t1));
            float b = a * (float) (0.75 + 0.25 * noise(i, 9));
            quad(l, out, at.add(d0.scale(in)), at.add(d1.scale(in)), at.add(d1.scale(r)), at.add(d0.scale(r)), argb(rgb, 0), argb(rgb, b));
            if (high > 0.01) quad(l, out, at.add(d0.scale(r)), at.add(d1.scale(r)), at.add(d1.scale(r)).add(up), at.add(d0.scale(r)).add(up), argb(rgb, b), argb(rgb, 0));
        }
    }
}
