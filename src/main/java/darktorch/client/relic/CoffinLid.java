package darktorch.client.relic;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.relic.QueequegsCoffin;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

/**
 * The lid of Queequeg's Coffin as its owner wakes: thrown back on its side and, when they're up, let fall. While it's open the block
 * is drawn without a lid, and this is the lid, from the block's own two models, turning on the coffin's left edge.
 */
final class CoffinLid {
    private CoffinLid() {}

    private record Side(float[][] at, float[] uv, Direction way) {}

    private static List<Side> sides;
    /** How far back it goes, and how long it takes to get there and to fall. */
    private static final double BACK = 112, UP = 9, FALL = 7;

    static BlockPos find(ClientLevel level, Vec3 near) {
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(near.add(-2, -2, -2)), BlockPos.containing(near.add(2, 1, 2)))) {
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof QueequegsCoffin && s.getValue(QueequegsCoffin.PART) == BedPart.HEAD && s.getValue(QueequegsCoffin.OPEN)) return p.immutable();
        }
        return null;
    }

    static void draw(PoseStack pose, SubmitNodeCollector out, Vec3 cam, BlockPos head, double age, double left) {
        ClientLevel level = Minecraft.getInstance().level;
        double up = Math.clamp(age / UP, 0, 1), down = Math.clamp(1 - left / FALL, 0, 1);
        // It goes up fast, knocks once against its own weight, and comes down faster and faster.
        double turn = BACK * (1 - Math.pow(1 - up, 3)) + (up >= 1 ? 5 * Math.sin((age - UP) * 0.9) * Math.exp(-(age - UP) * 0.3) : 0);
        turn *= 1 - down * down;
        if (sides == null) sides = read();
        int light = net.minecraft.util.LightCoordsUtil.getLightCoords(level, head.above());
        pose.pushPose();
        pose.translate(head.getX() - cam.x + 0.5, head.getY() - cam.y, head.getZ() - cam.z + 0.5);
        pose.rotate(Axis.YP.rotationDegrees(180 - level.getBlockState(head).getValue(HorizontalDirectionalBlock.FACING).toYRot()));
        pose.translate(-0.5, 9 / 16f, -0.5);
        pose.rotate(Axis.ZP.rotationDegrees((float) turn));
        pose.translate(0, -9 / 16f, 0);
        out.submitCustomGeometry(pose, RenderTypes.entityCutout(DarkTorchMod.id("textures/block/relic/coffin.png")), (l, v) -> {
            for (Side s : sides) for (int i = 0; i < 4; i++) corner(l, v, s, i, light);
        });
        pose.popPose();
    }

    private static void corner(PoseStack.Pose l, VertexConsumer out, Side s, int i, int light) {
        float[] a = s.at[i];
        out.addVertex(l, a[0], a[1], a[2]).setColor(-1).setUv(i == 0 || i == 1 ? s.uv[0] : s.uv[2], i == 0 || i == 3 ? s.uv[1] : s.uv[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(l, s.way.getStepX(), s.way.getStepY(), s.way.getStepZ());
    }

    /** Both halves of the lid, the head's at the origin and the foot's behind it. */
    private static List<Side> read() {
        List<Side> all = new ArrayList<>();
        for (int half = 0; half < 2; half++) try (Reader in = Minecraft.getInstance().getResourceManager().openAsReader(DarkTorchMod.id("models/block/relic/coffin_lid_" + (half == 0 ? "head" : "foot") + ".json"))) {
            for (var e : JsonParser.parseReader(in).getAsJsonObject().getAsJsonArray("elements")) {
                JsonObject o = e.getAsJsonObject();
                float[] a = new float[3], b = new float[3];
                for (int i = 0; i < 3; i++) {
                    a[i] = o.getAsJsonArray("from").get(i).getAsFloat() / 16 + (i == 2 ? half : 0);
                    b[i] = o.getAsJsonArray("to").get(i).getAsFloat() / 16 + (i == 2 ? half : 0);
                }
                for (var f : o.getAsJsonObject("faces").entrySet()) {
                    var uv = f.getValue().getAsJsonObject().getAsJsonArray("uv");
                    float[] t = new float[4];
                    for (int i = 0; i < 4; i++) t[i] = uv.get(i).getAsFloat() / 16;
                    Direction way = Direction.byName(f.getKey());
                    all.add(new Side(corners(way, a, b), t, way));
                }
            }
        } catch (java.io.IOException e) {
            DarkTorchMod.LOGGER.warn("The coffin's lid can't be read", e);
        }
        return all;
    }

    /** Top left, bottom left, bottom right, top right, as a block's picture lies on that side. */
    private static float[][] corners(Direction way, float[] a, float[] b) {
        float x = a[0], y = a[1], z = a[2], X = b[0], Y = b[1], Z = b[2];
        return switch (way) {
            case UP -> new float[][] {{x, Y, z}, {x, Y, Z}, {X, Y, Z}, {X, Y, z}};
            case DOWN -> new float[][] {{x, y, Z}, {x, y, z}, {X, y, z}, {X, y, Z}};
            case NORTH -> new float[][] {{X, Y, z}, {X, y, z}, {x, y, z}, {x, Y, z}};
            case SOUTH -> new float[][] {{x, Y, Z}, {x, y, Z}, {X, y, Z}, {X, Y, Z}};
            case WEST -> new float[][] {{x, Y, z}, {x, y, z}, {x, y, Z}, {x, Y, Z}};
            case EAST -> new float[][] {{X, Y, Z}, {X, y, Z}, {X, y, z}, {X, Y, z}};
        };
    }
}
