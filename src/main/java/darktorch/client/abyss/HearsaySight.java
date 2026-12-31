package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.Shaders;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/**
 * Hearsay: something you once said, in the air of Da'at. Each letter hangs by itself, some nearer and some farther, and only from where you were
 * when it came do they stand in a row. They come as other letters of the same line and settle on the right one, and go wrong again as they leave.
 * Whoever falls has it fall beside them until it lets go.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class HearsaySight {
    private HearsaySight() {}

    /** How long the letters take to have all come, to settle, and to be gone, how long a line stays, and how long it keeps by somebody falling, in ticks. */
    private static final int COMES = 24, SETTLES = 16, GOES = 26, STAYS = 220, READS = 62;
    /** How far before and behind the row they hang, how near anybody can come, and how fast a falling line is come up on, in blocks and blocks a tick. */
    private static final double DEEP = 3, NEAR = 5, GAINS = 0.7;

    private static final class Letter {
        String right;
        /** Others of the line that it is for a moment on its way in, and out. */
        String[] wrong;
        Vec3 at, drift, axis;
        float size, turns;
        int comes, goes;
    }

    private static final class Line {
        final List<Letter> letters = new ArrayList<>();
        Vec3 middle, facing, gone = Vec3.ZERO, was = Vec3.ZERO, going = Vec3.ZERO;
        float yaw, pitch, dim;
        int age, left = -1;
    }

    private static final List<Line> LINES = new ArrayList<>();

    /** Puts a line in the air before somebody's eyes, so far away, in letters so many blocks high. */
    public static void show(String text, Vec3 eye, Vec3 look, double far, float high, long seed) {
        Random r = new Random(seed);
        Font font = Minecraft.getInstance().font;
        Line line = new Line();
        look = look.normalize();
        Vec3 side = Math.abs(look.y) > 0.98 ? new Vec3(1, 0, 0) : look.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(look);
        line.facing = look;
        line.middle = eye.add(look.scale(far));
        line.yaw = (float) (Mth.atan2(-look.x, -look.z) * Mth.RAD_TO_DEG);
        line.pitch = (float) (Math.asin(look.y) * Mth.RAD_TO_DEG);
        // Shader packs lay their own fog over text, so there it's brighter the farther off it is.
        line.dim = (float) (Shaders.on() ? Mth.clamp(0.8 + far / 28, 1, 1.7) : Mth.clamp(1.12 - far / 85, 0.45, 1));
        float scale = high / 8, wide = font.width(text) * scale;
        // By whole characters: some take two of a string's places.
        int[] all = text.codePoints().toArray(), own = java.util.Arrays.stream(all).filter(c -> !Character.isWhitespace(c)).toArray();
        float x = -wide / 2;
        // As people talk: a line that long is never quite level.
        double tilt = (r.nextDouble() - 0.5) * 0.1;
        for (int one : all) {
            String c = Character.toString(one);
            float w = font.width(c) * scale;
            if (!c.isBlank()) {
                Letter l = new Letter();
                l.right = c;
                l.wrong = new String[4];
                for (int k = 0; k < 4; k++) l.wrong[k] = Character.toString(own[r.nextInt(own.length)]);
                double deep = 1 + (r.nextDouble() * 2 - 1) * Math.min(DEEP, far * 0.3) / far, across = x + w / 2;
                Vec3 ray = look.scale(far).add(side.scale(across)).add(up.scale(across * tilt + (r.nextDouble() - 0.5) * high * 0.16));
                l.at = eye.add(ray.scale(deep));
                l.size = (float) (scale * deep);
                l.comes = r.nextInt(COMES);
                l.goes = r.nextInt(14);
                l.drift = new Vec3(r.nextGaussian(), r.nextGaussian() * 0.7 + 0.5, r.nextGaussian()).scale(0.028 * Math.max(1, high));
                l.turns = (float) (r.nextGaussian() * 5);
                l.axis = new Vec3(r.nextGaussian(), r.nextGaussian(), r.nextGaussian()).normalize();
                line.letters.add(l);
            }
            x += w;
        }
        LINES.add(line);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        // Nothing of Da'at's comes away with you.
        if (mc.level == null || mc.player == null || mc.level.dimension() != darktorch.abyss.Abyss.LEVEL || darktorch.abyss.Slabs.slabAt(mc.player.getBlockX(), mc.player.getBlockZ()) != darktorch.abyss.AbyssMap.DAAT) LINES.clear();
        if (LINES.isEmpty() || mc.isPaused()) return;
        Vec3 eye = mc.gameRenderer.mainCamera().position(), moves = mc.player == null ? Vec3.ZERO : mc.player.position().subtract(mc.player.xo, mc.player.yo, mc.player.zo);
        LINES.removeIf(l -> {
            l.age++;
            // Nobody can read what they fall past. It falls beside them, a little slower, and when it lets go it's left behind.
            double speed = moves.length();
            if (l.left >= 0) l.going = l.going.scale(0.86);
            else if (moves.y > -0.4) l.going = l.going.scale(0.7);
            else {
                // Beside them for as long as it takes to read, and then more and more slowly than they fall, so that it comes apart as they go through it.
                double gains = Mth.clamp((l.age - READS) / 30.0, 0, 1) * GAINS;
                l.going = moves.scale((speed - gains) / speed);
            }
            l.was = l.gone;
            l.gone = l.gone.add(l.going);
            Vec3 now = l.middle.add(l.gone), to = now.subtract(eye);
            boolean lands = l.going.lengthSqr() > 0.1 && !mc.level.getBlockState(net.minecraft.core.BlockPos.containing(now.add(l.going.scale(12)))).isAir();
            if (l.left < 0 && (l.age > STAYS || lands || l.age > 10 && (to.length() < NEAR || to.dot(l.facing) < NEAR * 0.6))) l.left = l.age;
            return l.left >= 0 && l.age > l.left + 14 + GOES;
        });
    }

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (LINES.isEmpty() || mc.level == null) return;
        Vec3 eye = event.getLevelRenderState().cameraRenderState.pos;
        float part = mc.isPaused() ? 0 : mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        PoseStack pose = event.getPoseStack();
        for (Line line : LINES) for (Letter l : line.letters) {
            float time = line.age + part, in = (time - l.comes) / SETTLES, out = line.left < 0 ? 0 : (time - line.left - l.goes) / GOES;
            if (in <= 0 || out >= 1) continue;
            in = Math.min(1, in);
            out = Math.max(0, out);
            // Wrong quickly, then more slowly, then right.
            int k = (int) (4.4 * (1 - (1 - in) * (1 - in)));
            String c = out > 0.08 ? l.wrong[Math.min(3, (int) (out * 5))] : k < 4 && in < 1 ? l.wrong[Math.min(3, k)] : l.right;
            float shown = Mth.clamp(in * 1.6f, 0, 1) * (1 - out * out);
            int alpha = (int) (255 * shown);
            if (alpha < 8) continue;
            int grey = (int) (150 * line.dim * (0.82 + 0.18 * in));
            double since = out * GOES, sinks = (1 - in) * (1 - in);
            Vec3 at = l.at.add(line.was.lerp(line.gone, part)).add(l.drift.scale(since * (0.3 + out))).subtract(eye);
            pose.pushPose();
            pose.translate(at.x, at.y - sinks * 0.25 * l.size * 8, at.z);
            pose.rotate(Axis.YP.rotationDegrees(line.yaw));
            pose.rotate(Axis.XP.rotationDegrees(line.pitch));
            if (out > 0) pose.rotate(Axis.of(l.axis.toVector3f()).rotationDegrees((float) (l.turns * since * (0.4 + out))));
            pose.scale(l.size, -l.size, l.size);
            event.getSubmitNodeCollector().submitText(pose, -mc.font.width(c) / 2f, -4, FormattedCharSequence.forward(c, Style.EMPTY), false, Font.DisplayMode.NORMAL,
                    LightCoordsUtil.FULL_BRIGHT, alpha << 24 | grey << 16 | grey << 8 | grey, 0, 0);
            pose.popPose();
        }
    }
}
