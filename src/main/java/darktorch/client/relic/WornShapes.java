package darktorch.client.relic;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.relic.Relics;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** What relics look like on the body, for those that are only boxes hung on one part of it. Each is a file in assets/darktorch/worn, written by tools/worn.py and named after its item, or after its item and its state. */
public final class WornShapes {
    private static final Map<String, Shape> SHAPES = new HashMap<>();

    /** After a name: burnt out and grey, or about to burn. */
    static final String COLD = "#cold", READY = "#ready";

    static final ContextKey<List<String>> NAMES = new ContextKey<>(DarkTorchMod.id("worn_shapes"));

    /**
     * What a wearer's guns are doing. {@code at}: which way what they follow is, from between the shoulders, or null. {@code since}: ticks since the last shot. {@code gun}: which one fired it.
     */
    public record Guns(net.minecraft.world.phys.@org.jspecify.annotations.Nullable Vec3 at, float since, int gun, float dry) {}

    public static final ContextKey<Guns> GUNS = new ContextKey<>(DarkTorchMod.id("worn_guns"));
    /** How far a gun leaves the way it stands, in degrees, and how far a shot throws it back, in half pixels. */
    private static final float TURNS = 13, KICK = 3.2f, FLASH = 1.6f;
    /** With the drum empty the guns sink back this far, in degrees, over so many ticks, away from the head. */
    private static final float SINKS = 70, SINKING = 12;

    /** An eyelid comes down once in so many ticks, for so many: its upper half first, and that goes up last. */
    private static final float BLINKS = 83, SHUT = 7;

    private WornShapes() {}

    /** The file for a worn relic: its item's name, and after it the state it's in. */
    static String name(ItemStack stack, net.minecraft.world.entity.player.Player wearer) {
        String name = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (stack.is(Relics.WIDOWS_CRUSE.get())) {
            int flasks = stack.getOrDefault(Relics.FLASKS.get(), 0);
            return flasks > 0 ? name + "_" + Math.min(3, flasks) : name;
        }
        if (stack.is(Relics.PILGRIMS_BADGE.get())) {
            int lit = darktorch.relic.PilgrimsBadge.lit(stack);
            return lit > 0 ? name + "_" + lit : name;
        }
        if (stack.is(Relics.COAT_OF_MANY_COLOURS.get())) {
            String colour = stack.getOrDefault(Relics.COAT_COLOUR.get(), "");
            return colour.isEmpty() ? name : name + "_" + colour;
        }
        if (stack.is(Relics.FOUR_RIVERS.get())) return name + "_" + darktorch.relic.MalkuthRelics.river(stack).name().toLowerCase(java.util.Locale.ROOT);
        if (stack.is(Relics.DIVIDER.get()) && wearer != null && wearer.level().getGameTime() < stack.getOrDefault(Relics.RESTS_UNTIL.get(), 0L)) return name + "_resting";
        if (stack.is(Relics.BEAK.get()) && darktorch.relic.Beak.breath(stack).hasEffects()) return name + "_full";
        if (stack.is(Relics.CANARY.get()) && stack.getOrDefault(Relics.HUSHED.get(), false)) return name + "_asleep";
        if (stack.is(Relics.HIND_SIGHT.get()) && wearer != null && RelicShows.playing(wearer, darktorch.relic.RelicShow.Kind.HIND_SHUT)) return name + "_shut";
        if (stack.is(Relics.RINGING_SHARD.get()) && wearer != null && wearer.level().getGameTime() < stack.getOrDefault(Relics.RESTS_UNTIL.get(), 0L)) return name + "_dull";
        return name;
    }

    private record Piece(String on, float[] at, float[] rot, float[] over, float sway, float spin, float beat, float hem, boolean wide, int gun, boolean flash, Work work, ModelPart part) {}

    /** How a piece moves while its relic works, and what it hangs from. See tools/worn.py. */
    private record Work(int under, float[] open, float[] slide, float late, float[] strike, float @org.jspecify.annotations.Nullable [] coil, int blink) {}

    /** A relic at work on this wearer: how far it has opened, 0 to 1, how hard it's striking, and how many ticks it has gone. {@code rests}: how far it is back to rest. */
    public record AtWork(float open, float strike, float ran, float rests) {
        static final AtWork NOT = new AtWork(0, 0, 0, 1);
    }

    /** By the relic's item name. */
    public static final ContextKey<Map<String, AtWork>> WORK = new ContextKey<>(DarkTorchMod.id("worn_work"));

    private record Shape(Identifier skin, Identifier glow, List<Piece> pieces) {}

    static void load(ResourceManager files) {
        SHAPES.clear();
        files.listResources("worn", f -> f.getNamespace().equals(DarkTorchMod.MODID) && f.getPath().endsWith(".json")).forEach((at, file) -> {
            String name = at.getPath().substring(5, at.getPath().length() - 5);
            try (var in = file.openAsReader()) {
                SHAPES.put(name, read(name, JsonParser.parseReader(in).getAsJsonObject()));
            } catch (java.io.IOException | RuntimeException e) {
                DarkTorchMod.LOGGER.warn("Can't read how {} is worn", at, e);
            }
        });
    }

    private static Shape read(String name, JsonObject file) {
        JsonArray sheet = file.getAsJsonArray("sheet");
        List<Piece> pieces = new ArrayList<>();
        for (var each : file.getAsJsonArray("pieces")) {
            JsonObject p = each.getAsJsonObject();
            CubeListBuilder boxes = CubeListBuilder.create();
            for (var one : p.getAsJsonArray("boxes")) {
                float[] b = numbers(one.getAsJsonArray());
                boxes.texOffs((int) b[6], (int) b[7]).addBox(b[0], b[1], b[2], b[3], b[4], b[5], new CubeDeformation(b[8]));
            }
            MeshDefinition mesh = new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("it", boxes, PartPose.ZERO);
            pieces.add(new Piece(p.get("on").getAsString(), numbers(p.getAsJsonArray("at")), three(p, "rot"), three(p, "over"), one(p, "sway"), one(p, "spin"), one(p, "beat"), one(p, "hem"), p.has("wide"), (int) one(p, "gun"), p.has("flash"),
                    new Work(p.has("under") ? p.get("under").getAsInt() : -1, three(p, "open"), three(p, "slide"), one(p, "late"), three(p, "strike"), p.has("coil") ? numbers(p.getAsJsonArray("coil")) : null, p.has("blink") ? (int) one(p, "blink") : 0),
                    LayerDefinition.create(mesh, sheet.get(0).getAsInt(), sheet.get(1).getAsInt()).bakeRoot()));
        }
        return new Shape(DarkTorchMod.id("textures/entity/worn/" + name + ".png"), file.has("glow") ? DarkTorchMod.id("textures/entity/worn/" + name + "_glow.png") : null, pieces);
    }

    private static float[] numbers(JsonArray of) {
        float[] out = new float[of.size()];
        for (int i = 0; i < out.length; i++) out[i] = of.get(i).getAsFloat();
        return out;
    }

    private static float[] three(JsonObject p, String name) {
        return p.has(name) ? numbers(p.getAsJsonArray(name)) : new float[3];
    }

    private static float one(JsonObject p, String name) {
        return p.has(name) ? p.get(name).getAsFloat() : 0;
    }

    static boolean has(Item item) {
        return SHAPES.containsKey(BuiltInRegistries.ITEM.getKey(item).getPath());
    }

    /** Draws a relic by its name, if there is such a file. {@code slim}: the wearer has thin arms. */
    static void submit(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, String name, boolean slim, int light) {
        submit(pose, out, model, s, name, slim, light, 1);
    }

    /** The same, so many times its size. */
    static void submit(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, String name, boolean slim, int light, float grown) {
        int mark = name.indexOf('#');
        Shape shape = SHAPES.get(mark < 0 ? name : name.substring(0, mark));
        if (shape != null) submit(pose, out, model, s, name, shape, slim, light, grown);
    }

    /** Part of the way from one shape to another that has the same pieces in the same order, as wings open. It keeps the first one's skin. */
    static void between(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, String from, String to, float way, int light, float grown) {
        Shape a = SHAPES.get(from), b = SHAPES.get(to);
        if (a == null || b == null || a.pieces.size() != b.pieces.size()) return;
        List<Piece> pieces = new ArrayList<>();
        for (int i = 0; i < a.pieces.size(); i++) {
            Piece p = a.pieces.get(i), q = b.pieces.get(i);
            pieces.add(new Piece(p.on, part(p.at, q.at, way), part(p.rot, q.rot, way), p.over, p.sway, p.spin, p.beat, p.hem, p.wide, p.gun, p.flash, p.work, p.part));
        }
        submit(pose, out, model, s, from, new Shape(a.skin, a.glow, pieces), false, light, grown);
    }

    private static float[] part(float[] a, float[] b, float way) {
        float[] c = new float[a.length];
        for (int i = 0; i < c.length; i++) c[i] = Mth.lerp(way, a[i], b[i]);
        return c;
    }

    private static void submit(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> model, HumanoidRenderState s, String name, Shape shape, boolean slim, int light, float grown) {
        boolean cold = name.endsWith(COLD), ready = name.endsWith(READY);
        float run = Math.min(1, s.walkAnimationSpeed);
        Guns guns = s.getRenderData(GUNS);
        AtWork at = s.getRenderDataOrDefault(WORK, Map.<String, AtWork>of()).getOrDefault(name, AtWork.NOT);
        for (Piece p : shape.pieces) {
            boolean fired = guns != null && p.gun > 0 && guns.gun == p.gun;
            if (p.on.endsWith("_leg") && s.getRenderData(CarpsTailLook.TAIL) != null) continue;
            if (p.flash && (!fired || guns.since > FLASH) || p.work.blink > 0 && Math.abs(s.ageInTicks % BLINKS - SHUT / 2) > SHUT / 2 - (p.work.blink - 1) * 2) continue;
            ModelPart body;
            EquipmentSlot slot;
            switch (p.on) {
                case "head" -> { body = model.head; slot = EquipmentSlot.HEAD; }
                case "right_arm" -> { body = model.rightArm; slot = EquipmentSlot.CHEST; }
                case "left_arm" -> { body = model.leftArm; slot = EquipmentSlot.CHEST; }
                case "right_leg" -> { body = model.rightLeg; slot = EquipmentSlot.LEGS; }
                case "left_leg" -> { body = model.leftLeg; slot = EquipmentSlot.LEGS; }
                default -> { body = model.body; slot = EquipmentSlot.CHEST; }
            }
            float over = armoured(s, slot) ? 1 : 0;
            pose.pushPose();
            body.translateAndRotate(pose);
            if (slim && !p.wide && p.on.endsWith("_arm")) {        // The inner side of the arm stays where it is, and the rest comes in to meet it.
                float inner = (p.on.startsWith("right") ? 1 : -1) / 16f;
                pose.translate(inner, 0, 0);
                pose.scale(0.76f, 1, 1);
                pose.translate(-inner, 0, 0);
            }
            pose.translate(over * p.over[0] / 16, over * p.over[1] / 16, over * p.over[2] / 16);
            hung(pose, shape, p, at, s.ageInTicks, grown);
            if (guns != null && p.gun > 0 && guns.dry > 0) {
                float t = Math.min(1, guns.dry / SINKING);
                pose.rotate(Axis.XP.rotationDegrees(-SINKS * t * t * (3 - 2 * t)));
            } else if (guns != null && p.gun > 0 && guns.at != null) pose.rotate(turned(p, guns.at, s.bodyRot));
            turn(pose, p, at, p.spin * s.ageInTicks,
                    p.sway * run * Mth.sin(s.walkAnimationPos * 0.66f + 0.6f) + p.hem * run + (p.sway + p.hem) * 0.06f * Mth.sin(s.ageInTicks * 0.09f));
            float size = 0.5f * grown * (1 + p.beat * (0.5f + 0.5f * Mth.sin(s.ageInTicks * 0.13f)));
            pose.scale(size, size, size);
            if (fired) pose.translate(0, KICK / 16 * Math.min(1, guns.since * 1.5f) * (float) Math.exp(-Math.max(0, guns.since - 0.7f) * 0.45f), 0);
            out.order(1).submitModelPart(p.part, pose, RenderTypes.entityCutout(shape.skin), p.flash ? LightCoordsUtil.FULL_BRIGHT : light, OverlayTexture.pack(0, s.hasRedOverlay ? 3 : 10), null, cold ? 0xFF77777E : -1);
            if (ready) out.order(2).submitModelPart(p.part, pose, RenderTypes.entityTranslucentEmissive(shape.skin), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, null, (int) (115 + 95 * Mth.sin(s.ageInTicks * 0.09f)) << 24 | 0xFFF1CC);
            if (shape.glow != null && !cold) out.order(2).submitModelPart(p.part, pose, RenderTypes.entityTranslucentEmissive(shape.glow), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, null);
            pose.popPose();
        }
    }

    /** To where a piece is, by way of whatever it hangs from. */
    private static void hung(PoseStack pose, Shape shape, Piece p, AtWork at, float age, float grown) {
        float far = 1;
        if (p.work.under >= 0) {
            far = grown;        // What hangs from a smaller piece hangs nearer to it, so they never come apart.
            Piece from = shape.pieces.get(p.work.under);
            hung(pose, shape, from, at, age, grown);
            turn(pose, from, at, from.spin * age, 0);
        }
        float open = opened(p, at);
        pose.translate(far * (p.at[0] + open * p.work.slide[0]) / 16, far * (p.at[1] + open * p.work.slide[1]) / 16, far * (p.at[2] + open * p.work.slide[2]) / 16);
        float[] c = p.work.coil;
        if (c == null) return;
        // Once it rests it goes on to the end of the round it's in, so it never jumps back.
        float ran = c[4] * (c[5] > 0 ? age : at.ran), whole = Mth.ceil(ran / 360) * 360;
        float t = (c[0] + (c[5] > 0 ? ran : Mth.lerp(at.rests, ran, whole))) * Mth.DEG_TO_RAD, x = Mth.cos(t), z = Mth.sin(t);
        // Round something square, or round nothing.
        float r = c[1] / (c[5] > 0 ? 1 : Math.max(Math.abs(x), Math.abs(z)) * 0.8f + 0.2f);
        float creep = c[5] > 0 ? 0 : c[3] * (0.5f - 0.5f * Mth.cos(at.ran * 0.045f)) * at.open;
        pose.translate(x * r / 16, (Mth.sin(t) * r * Mth.sin(c[2] * Mth.DEG_TO_RAD) + creep) / 16, z * r / 16);
        if (c[1] > 1) pose.rotate(Axis.YP.rotation(-t));
    }

    private static float opened(Piece p, AtWork at) {
        float k = Mth.clamp(at.open * (1 + p.work.late) - p.work.late, 0, 1);
        return k * k * (3 - 2 * k);
    }

    private static void turn(PoseStack pose, Piece p, AtWork at, float spun, float swung) {
        float open = opened(p, at);
        pose.rotate(Axis.ZP.rotationDegrees(p.rot[2] + spun + open * p.work.open[2] + at.strike * p.work.strike[2]));
        pose.rotate(Axis.YP.rotationDegrees(p.rot[1] + open * p.work.open[1] + at.strike * p.work.strike[1]));
        pose.rotate(Axis.XP.rotationDegrees(p.rot[0] + swung + open * p.work.open[0] + at.strike * p.work.strike[0]));
    }

    /** The turn that brings a gun from where it stands towards what it follows: only so far, and never in towards the wearer's head. */
    private static org.joml.Quaternionf turned(Piece p, net.minecraft.world.phys.Vec3 at, float bodyRot) {
        org.joml.Vector3f stands = new org.joml.Vector3f(0, -1, 0).rotateX(p.rot[0] * Mth.DEG_TO_RAD).rotateY(p.rot[1] * Mth.DEG_TO_RAD).rotateZ(p.rot[2] * Mth.DEG_TO_RAD);
        float yaw = bodyRot * Mth.DEG_TO_RAD, sin = Mth.sin(yaw), cos = Mth.cos(yaw);
        org.joml.Vector3f to = new org.joml.Vector3f((float) (at.x * cos + at.z * sin), (float) -at.y, (float) (at.x * sin - at.z * cos)).normalize();
        float side = Math.signum(stands.x);
        to.z = Math.max(to.z, stands.z);
        to.x = side * Math.max(side * to.x, side * stands.x - 0.06f);
        to.normalize();
        float angle = stands.angle(to), most = TURNS * Mth.DEG_TO_RAD;
        org.joml.Quaternionf turn = new org.joml.Quaternionf().rotationTo(stands, to);
        return angle > most ? new org.joml.Quaternionf().slerp(turn, most / angle) : turn;
    }

    private static boolean armoured(HumanoidRenderState s, EquipmentSlot slot) {
        return HumanoidArmorLayer.shouldRender(switch (slot) {
            case HEAD -> s.headEquipment;
            case LEGS -> s.legsEquipment;
            default -> s.chestEquipment;
        }, slot);
    }
}
