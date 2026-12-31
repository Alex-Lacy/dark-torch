package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.client.abyss.AbyssSky;
import darktorch.fight.Countenance;
import darktorch.fight.FaceOfTheDeep;
import darktorch.fight.FightMobs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The skin of the Face of the Deep, as it was sculpted. No light falls on anything in Da'at, so this draws what a lamp would show of it: a grey
 * pool round whoever has one in their hands. Awake, all of it can be seen a little by anybody and whatever light there is (AL, 30 December), and from
 * higher up more and more of it.
 */
final class FaceSkin {
    private FaceSkin() {}

    private static final int ACROSS = Countenance.ACROSS + 1, DOWN = Countenance.DOWN, AWAKE = 0x200, SINKING = 0x400, WEST = 8, BEADING = 0x1000, WET = 0x2000, NONE = -9;
    private static final double POOL = 10;
    /** How far in front of the sides of its blocks theirs are drawn. */
    private static final float OUT = 0.03f;

    /** Whichever is being shown: there's never more than one in sight. */
    private static int of = -1, read;
    private static final float[] PALE = new float[ACROSS * DOWN], BRIGHT = new float[ACROSS * DOWN];
    private static final byte[] HIGH = new byte[ACROSS * DOWN];
    private static final boolean[] BALL = new boolean[ACROSS * DOWN];
    private static float last;

    private static int cell(int x, int z) {
        return (z + DOWN / 2) * ACROSS + x + ACROSS / 2;
    }

    /** How bright all of it is, from so high over it. */
    static float shows(double high) {
        return 0.55f + 0.4f * (float) Math.clamp((high - 6) / 34, 0, 1);
    }

    /** Where its skin is now, from its blocks. */
    private static void reads(ClientLevel level, BlockPos home) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int z = -DOWN / 2; z < DOWN / 2; z++) for (int x = -ACROSS / 2; x <= ACROSS / 2; x++) {
            int c = cell(x, z), high = 0;
            BALL[c] = false;
            for (BlockState on = level.getBlockState(p.setWithOffset(home, x, 0, z)); high < 5 && (on.is(FightMobs.DEEP_FOLD.get()) || on.is(FightMobs.DEEP_EYE.get())); on = level.getBlockState(p.setWithOffset(home, x, ++high, z))) BALL[c] = on.is(FightMobs.DEEP_EYE.get());
            if (high == 0) {
                BlockState under = level.getBlockState(p.setWithOffset(home, x, -1, z));
                while (high > -4 && !under.isSolidRender() && !under.is(FightMobs.DEEP_LID.get())) under = level.getBlockState(p.setWithOffset(home, x, --high - 1, z));
                BALL[c] = under.is(FightMobs.DEEP_EYE.get());
                if (under.is(FightMobs.DEEP_FLESH.get())) high = NONE;
            }
            HIGH[c] = (byte) high;
        }
    }

    static void draw(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || s.at == null) return;
        boolean fresh = of != s.seed;
        if (fresh || s.age < last || s.age - read > 3) {
            reads(mc.level, BlockPos.containing(s.at));
            read = (int) s.age;
        }
        float slow = fresh ? 1 : Mth.clamp((s.age - last) * 0.09f, 0, 1);
        of = s.seed;
        last = s.age;
        boolean awake = (s.state & AWAKE) != 0, sinks = (s.state & SINKING) != 0;
        // It isn't seen before it's awake, and is as it'll be then, so that it takes over from its picture as it comes.
        int mood = awake ? s.state & 7 : sinks ? Countenance.ASLEEP : 0, side = (s.state & WEST) != 0 ? -1 : 1;
        Vec3 eye = mc.gameRenderer.mainCamera().position().subtract(s.at);
        // It goes back down into the dark from its edges in.
        float gone = sinks ? Mth.clamp(s.since / (FaceOfTheDeep.SINK - 10), 0, 1) : 0, all = awake || sinks ? shows(eye.y) : 0;
        List<float[]> pools = new ArrayList<>();
        for (Player p : mc.level.players()) {
            Vec3 at = p.getPosition(1).subtract(s.at);
            int lamp = FaceOfTheDeep.lamp(p);
            FaceOfTheDeep face = lamp == 0 || p.isSpectator() || at.y > POOL || at.y < -5 ? null : FaceOfTheDeep.under(p, 40);
            if (face != null && !face.dark(p)) pools.add(new float[] {(float) at.x, (float) at.y, (float) at.z, lamp / 15f * (awake ? 1 : 0)});
        }
        FaceOfTheDeep whole = FaceOfTheDeep.under(mc.gameRenderer.mainCamera().entity(), 90);
        float blench = whole == null ? 0 : whole.blench(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        // Its eyes cloud over as it's hurt, the first two until it changes, and whatever it has after that from the beginning again.
        float hurt = whole == null || !awake ? 0 : (1 - whole.left()) * 2 - (whole.second() ? 1 : 0), clouded = 0.62f * Mth.clamp(hurt, 0, 1);
        boolean any = false;
        for (int z = -DOWN / 2; z < DOWN / 2; z++) for (int x = -ACROSS / 2; x <= ACROSS / 2; x++) {
            int c = cell(x, z);
            float pale = Countenance.pale(x, z, mood, side);
            if (pale < 0) {
                BRIGHT[c] = PALE[c] = 0;
                continue;
            }
            PALE[c] = Mth.lerp(slow, PALE[c], pale);
            float b = all;
            for (float[] p : pools) {
                float d = Mth.sqrt(Mth.square(x - p[0]) + Mth.square(z - p[2]) + Mth.square(HIGH[c] - p[1]));
                if (d < POOL) b += p[3] * Mth.square(1 - d / (float) POOL) * 1.15f;
            }
            if (sinks) b *= Mth.clamp(1.6f - 2.6f * gone + 1.6f * gone * (1 - Mth.sqrt(Mth.square(x / 36f) + Mth.square(z / 48f))), 0, 1) * (1 - Mth.square(gone));
            // The ball of an eye is wet, and is seen sooner than anything else.
            BRIGHT[c] = BALL[c] && !sinks ? Math.min(1, Math.min(1, 0.2f + b) * 0.75f + 0.6f * blench) : Math.min(1, b) * PALE[c];
            if (BALL[c]) {
                float own = Mth.sin(x * 91.7f + z * 47.3f) * 43.7f;
                if (own - Mth.floor(own) < clouded) BRIGHT[c] *= 0.34f;
            }
            if (z > FaceOfTheDeep.WET_Z && (s.state & (BEADING | WET)) != 0) {
                // Beads standing here and there, and then water going over all of it.
                float own = Mth.sin(x * 12.99f + z * 78.2f) * 43.7f, runs = 0.5f + 0.5f * Mth.sin(x * 0.5f + s.age * 0.16f + 1.7f * Mth.sin(z * 0.4f - s.age * 0.11f));
                if ((s.state & WET) != 0) BRIGHT[c] = BRIGHT[c] * (0.35f + 0.5f * runs) + 0.05f * runs * runs;
                else if (own - Mth.floor(own) > 0.8f) BRIGHT[c] += 0.22f * (0.6f + 0.4f * Mth.sin(s.age * 0.9f + own));
            }
            any |= BRIGHT[c] > 0.012f;
        }
        if (!any) return;
        TextureAtlasSprite skin = Rig.sprite("darktorch:abyss/deep_skin"), ball = Rig.sprite("darktorch:abyss/deep_eye");
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (at, out) -> faces(at, out, skin, ball));
        // From far off the haze would hide it, so it has a little light of its own there, as it has when it comes.
        float far = (float) Math.clamp((eye.length() - 28) / 45, 0, 1) * 0.4f;
        if (far > 0.01f && (awake || sinks)) collector.order(1).submitCustomGeometry(pose, AbyssSky.GLOW, (at, out) -> {
            for (int z = -DOWN / 2; z < DOWN / 2; z++) for (int x = -ACROSS / 2; x <= ACROSS / 2; x++) {
                int c = cell(x, z);
                if (BRIGHT[c] < 0.08f || HIGH[c] == NONE) continue;
                float y = HIGH[c] + 0.02f, b = BRIGHT[c] * far;
                AbyssSky.vertex(at, out, x - 0.5, y, z + 0.5, 225, 228, 235, b);
                AbyssSky.vertex(at, out, x + 0.5, y, z + 0.5, 225, 228, 235, b);
                AbyssSky.vertex(at, out, x + 0.5, y, z - 0.5, 225, 228, 235, b);
                AbyssSky.vertex(at, out, x - 0.5, y, z - 0.5, 225, 228, 235, b);
            }
        });
    }

    private static int high(int x, int z) {
        if (x < -ACROSS / 2 || x > ACROSS / 2 || z < -DOWN / 2 || z >= DOWN / 2) return 0;
        int h = HIGH[cell(x, z)];
        return h == NONE ? -1 : h;
    }

    private static void faces(PoseStack.Pose at, VertexConsumer out, TextureAtlasSprite skin, TextureAtlasSprite ball) {
        for (int z = -DOWN / 2; z < DOWN / 2; z++) for (int x = -ACROSS / 2; x <= ACROSS / 2; x++) {
            int c = cell(x, z), h = HIGH[c];
            float b = BRIGHT[c];
            if (b < 0.012f || h == NONE) continue;
            float y = h + 0.006f, x0 = x - 0.5f, x1 = x + 0.5f, z0 = z - 0.5f, z1 = z + 0.5f;
            quad(at, out, BALL[c] ? ball : skin, b, (x * 31 + z * 17) & 3, x0, y, z1, x1, y, z1, x1, y, z0, x0, y, z0);
            for (int k = high(x, z + 1); k < h; k++) quad(at, out, skin, b * 0.62f, 0, x0, k, z1 + OUT, x1, k, z1 + OUT, x1, k + 1, z1 + OUT, x0, k + 1, z1 + OUT);
            for (int k = high(x, z - 1); k < h; k++) quad(at, out, skin, b * 0.85f, 0, x1, k, z0 - OUT, x0, k, z0 - OUT, x0, k + 1, z0 - OUT, x1, k + 1, z0 - OUT);
            for (int k = high(x + 1, z); k < h; k++) quad(at, out, skin, b * 0.5f, 0, x1 + OUT, k, z1, x1 + OUT, k, z0, x1 + OUT, k + 1, z0, x1 + OUT, k + 1, z1);
            for (int k = high(x - 1, z); k < h; k++) quad(at, out, skin, b * 0.75f, 0, x0 - OUT, k, z0, x0 - OUT, k, z1, x0 - OUT, k + 1, z1, x0 - OUT, k + 1, z0);
        }
    }

    static void quad(PoseStack.Pose at, VertexConsumer out, TextureAtlasSprite of, float b, int turned, float... p) {
        int g = Mth.clamp((int) (b * 255), 0, 255), colour = 0xFF000000 | g << 16 | g << 8 | Math.min(255, g + 2);
        for (int k = 0; k < 4; k++) {
            int n = k + turned & 3;
            out.addVertex(at, p[k * 3], p[k * 3 + 1], p[k * 3 + 2]).setColor(colour).setUv(n == 0 || n == 3 ? of.getU0() : of.getU1(), n < 2 ? of.getV1() : of.getV0())
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(at, 0, 1, 0);
        }
    }
}
