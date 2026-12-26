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

    static final ContextKey<List<String>> NAMES = new ContextKey<>(DarkTorchMod.id("worn_shapes"));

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
        if (stack.is(Relics.CANARY.get()) && stack.getOrDefault(Relics.HUSHED.get(), false)) return name + "_asleep";
        return name;
    }

    private record Piece(String on, float[] at, float[] rot, float[] over, float sway, float spin, float beat, float hem, boolean wide, ModelPart part) {}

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
            pieces.add(new Piece(p.get("on").getAsString(), numbers(p.getAsJsonArray("at")), three(p, "rot"), three(p, "over"), one(p, "sway"), one(p, "spin"), one(p, "beat"), one(p, "hem"), p.has("wide"),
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
        Shape shape = SHAPES.get(name);
        if (shape == null) return;
        float run = Math.min(1, s.walkAnimationSpeed);
        for (Piece p : shape.pieces) {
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
            pose.translate((p.at[0] + over * p.over[0]) / 16, (p.at[1] + over * p.over[1]) / 16, (p.at[2] + over * p.over[2]) / 16);
            pose.rotate(Axis.ZP.rotationDegrees(p.rot[2] + p.spin * s.ageInTicks));
            pose.rotate(Axis.YP.rotationDegrees(p.rot[1]));
            pose.rotate(Axis.XP.rotationDegrees(p.rot[0] + p.sway * run * Mth.sin(s.walkAnimationPos * 0.66f + 0.6f) + p.hem * run + (p.sway + p.hem) * 0.06f * Mth.sin(s.ageInTicks * 0.09f)));
            float size = 0.5f * (1 + p.beat * (0.5f + 0.5f * Mth.sin(s.ageInTicks * 0.13f)));
            pose.scale(size, size, size);
            out.order(1).submitModelPart(p.part, pose, RenderTypes.entityCutout(shape.skin), light, OverlayTexture.pack(0, s.hasRedOverlay ? 3 : 10), null);
            if (shape.glow != null) out.order(2).submitModelPart(p.part, pose, RenderTypes.entityTranslucentEmissive(shape.glow), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, null);
            pose.popPose();
        }
    }

    private static boolean armoured(HumanoidRenderState s, EquipmentSlot slot) {
        return HumanoidArmorLayer.shouldRender(switch (slot) {
            case HEAD -> s.headEquipment;
            case LEGS -> s.legsEquipment;
            default -> s.chestEquipment;
        }, slot);
    }
}
