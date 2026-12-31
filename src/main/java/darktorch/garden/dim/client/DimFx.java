package darktorch.garden.dim.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.client.Shaders;
import darktorch.client.abyss.AbyssSky;
import darktorch.garden.dim.Dim;
import darktorch.garden.dim.DimGarden;
import darktorch.garden.dim.DimNet.Fx;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/**
 * What shows on and through a nook's glass (the Dark Room spec, sections 6 and 8.2): a tap's ring, nose-prints, smears, and light streaming
 * in. All of it is drawn in pixels of the game's own kind, 32 to a block, and only where there is Dusk Glass. First draft art; needs
 * Astra review.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class DimFx {
    private DimFx() {}

    private static final int PIXELS = 32, RING = 14, STREAM = 16, FAINT = 100, FLASH = 16, WIPED = 6;
    /** Drawn after every Dim: light keeps whatever is drawn later from showing behind it. */
    static final int LAST = 60;
    private static final double NOSE_HIGH = 0.72;
    private static final float OFF = 0.504f;
    /** The end of a nose pressed flat on glass: round and wide, with * where it shines and - for the nostrils. */
    private static final String[] NOSE = {
            "...#######...",
            ".###########.",
            "##***########",
            "##**#########",
            "#############",
            "##--#####--##",
            ".#--#####--#.",
            "...#######..."};
    /** How far its breath reaches over the glass, in pixels. */
    private static final double FOG_TO = 9;
    /** A tap that found nobody. */
    private static final String[] SMUDGE = {
            "..........##..",
            ".......####...",
            "....#####..##.",
            "..####...###..",
            ".##...#####...",
            "...#####......",
            ".####....##...",
            ".#....####....",
            "...###........"};

    private static final class Mark {
        final Fx fx;
        final Direction face;
        int age, wiped = -1, flashed = -1, brighter = -1, times;

        Mark(Fx fx) {
            this.fx = fx;
            face = Direction.from2DDataValue(fx.face());
        }

        boolean over() {
            return wiped >= 0 && age - wiped > WIPED || switch (fx.kind()) {
                case Fx.CHEER -> age > RING;
                case Fx.RING -> age > RING + 3 * Math.abs(fx.arg());
                case Fx.FAINT_PRINT -> age > FAINT;
                case Fx.STREAM, Fx.TORCH_STREAM -> age > STREAM + 2;
                default -> false;
            };
        }
    }

    private static final List<Mark> MARKS = new ArrayList<>();

    static void add(Fx f) {
        if (f.kind() == Fx.LEVEL) {
            DimDrunk.level(f);
            return;
        }
        if (f.kind() == Fx.PENNANTS) {
            // What hangs there already goes on hanging; only what is new drops in.
            int had = 0;
            for (Mark m : MARKS) if (m.fx.kind() == Fx.PENNANTS && m.fx.pane().equals(f.pane()) && m.fx.face() == f.face()) had = m.fx.arg();
            MARKS.removeIf(m -> m.fx.kind() == Fx.PENNANTS && m.fx.pane().equals(f.pane()) && m.fx.face() == f.face());
            Mark m = new Mark(f);
            m.times = had;
            MARKS.add(m);
            return;
        }
        if (f.kind() == Fx.TORCH_STREAM) DimDrunk.SIPS.put(f.arg(), f.pane());
        for (Mark m : MARKS) {
            if (!m.fx.pane().equals(f.pane()) || m.fx.face() != f.face() || m.wiped >= 0) continue;
            boolean print = m.fx.kind() == Fx.PRINT;
            if (f.kind() == Fx.CLEAR && (print || m.fx.kind() == Fx.SMEAR || m.fx.kind() == Fx.FAINT_PRINT)) m.wiped = m.age;
            else if (f.kind() == Fx.FLASH && print) m.flashed = m.age;
            else if (f.kind() == Fx.PRINT && print) {
                m.brighter = m.age;
                m.times++;
                return;
            }
        }
        if (f.kind() != Fx.CLEAR && f.kind() != Fx.FLASH && MARKS.size() < 200) MARKS.add(new Mark(f));
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) MARKS.clear();
        else if (!mc.isPaused()) MARKS.removeIf(m -> {
            m.age++;
            // The invitation is taken: your Dim is off, and its faint print goes.
            if (m.fx.kind() == Fx.FAINT_PRINT && m.wiped < 0 && played(mc.level, m)) m.wiped = m.age;
            // Pennants come down with the note block they hang before.
            if (m.fx.kind() == Fx.PENNANTS && mc.level.isLoaded(m.fx.pane()) && !mc.level.getBlockState(m.fx.pane().relative(m.face.getOpposite())).is(net.minecraft.world.level.block.Blocks.NOTE_BLOCK)) return true;
            boolean onGlass = m.fx.kind() != Fx.TORCH_STREAM;
            return m.over() || onGlass && mc.level.isLoaded(m.fx.pane()) && !glass(mc.level, m.fx.pane());
        });
    }

    /** Whether the Dim that left a faint print has gone from there, or gone dark, or is burning a flare. */
    private static boolean played(ClientLevel level, Mark m) {
        BlockPos cell = m.fx.pane().relative(m.face.getOpposite());
        for (darktorch.garden.dim.Dim d : level.getEntitiesOfClass(darktorch.garden.dim.Dim.class, new net.minecraft.world.phys.AABB(cell).inflate(16, 0, 16)))
            if (d.is(darktorch.garden.dim.Dim.YOURS) && d.front() == m.face && (!DimRenderer.cell(d).equals(cell) || d.is(darktorch.garden.dim.Dim.HIDING) || d.flareTick() != 0 && d.now() - d.flareTick() < m.age)) return true;
        return false;
    }

    private static boolean glass(ClientLevel level, BlockPos p) {
        return level.getBlockState(p).is(DimGarden.DUSK_GLASS.get());
    }

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (MARKS.isEmpty() || level == null) return;
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        PoseStack pose = event.getPoseStack();
        List<Mark> now = List.copyOf(MARKS);
        event.getSubmitNodeCollector().order(LAST).submitCustomGeometry(pose, AbyssSky.CLOUD, (p, out) -> {
            for (Mark m : now) solid(new Ink(p, out, eye, true), level, m, m.age + part);
        });
        Shaders.light(event.getSubmitNodeCollector().order(LAST), pose, (p, out) -> {
            for (Mark m : now) glow(new Ink(p, out, eye, false), level, m, m.age + part);
        });
    }

    /** Draws small squares, either laid on or as added light. */
    record Ink(PoseStack.Pose pose, VertexConsumer out, Vec3 eye, boolean laid) {
        void corner(Vec3 v, int rgb, float a) {
            float x = (float) (v.x - eye.x), y = (float) (v.y - eye.y), z = (float) (v.z - eye.z);
            if (laid) AbyssSky.vertex(pose, out, x, y, z, rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, a);
            else out.addVertex(pose, x, y, z).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, Math.clamp((int) (a * 255), 0, 255));
        }

        void square(Vec3 at, Vec3 across, Vec3 up, int rgb, float a) {
            if (a <= 0.004f) return;
            corner(at, rgb, a);
            corner(at.add(across), rgb, a);
            corner(at.add(across).add(up), rgb, a);
            corner(at.add(up), rgb, a);
        }
    }

    private static Vec3 across(Mark m) {
        return Vec3.atLowerCornerOf(m.face.getCounterClockWise().getUnitVec3i());
    }

    /** The bottom left of a pane's face, just off the glass. */
    private static Vec3 corner(Mark m) {
        return Vec3.atCenterOf(m.fx.pane()).add(Vec3.atLowerCornerOf(m.face.getUnitVec3i()).scale(OFF)).subtract(across(m).scale(0.5)).subtract(0, 0.5, 0);
    }

    static int pale(int rgb, float k) {
        return DimLook.lit(rgb, 1 + 4 * k) & 0xFFFFFF;
    }

    private static void solid(Ink ink, ClientLevel level, Mark m, float age) {
        Fx f = m.fx;
        float going = m.wiped < 0 ? 1 : Math.clamp(1 - (age - m.wiped) / WIPED, 0, 1);
        switch (f.kind()) {
            case Fx.PRINT, Fx.FAINT_PRINT -> {
                boolean faint = f.kind() == Fx.FAINT_PRINT;
                // It lands large and draws in.
                float size = 0.8f * (faint ? 1 : DimPose.keys(age, 0, 1.6f, 3, 0.9f, 5, 1));
                if (m.brighter >= 0) size *= 1 + 0.25f * Math.max(0, 1 - (age - m.brighter) / 5);
                if (m.flashed >= 0) size *= 1 + 0.35f * DimPose.during(age - m.flashed, 0, FLASH, 4);
                float a = faint ? 0.42f * Math.clamp((FAINT - age) / 18, 0, 1) : 0.95f;
                float white = Math.max(Math.max(0, 1 - age / 5) * (faint ? 0 : 1), m.flashed >= 0 ? DimPage.flash() * DimPose.during(age - m.flashed, 0, FLASH, 3) : 0) * 0.3f + Math.min(0.09f, 0.03f * m.times);
                fog(ink, m, faint ? 0.6f * a : (float) Math.min(1, age / 9), going, f.colour());
                stamp(ink, m, NOSE, size, pale(f.colour(), white), a * going);
            }
            case Fx.SMEAR -> stamp(ink, m, SMUDGE, 1, 0x9A98A4, 0.45f * going * Math.min(1, age / 2));
            case Fx.RING -> ring(ink, level, m, age);
            case Fx.CHEER -> cheer(ink, m, age);
            case Fx.PENNANTS -> pennants(ink, m, age);
            case Fx.STREAM, Fx.TORCH_STREAM -> stream(ink, level, m, age);
            default -> { }
        }
    }

    private static void glow(Ink ink, ClientLevel level, Mark m, float age) {
        Fx f = m.fx;
        if (f.kind() == Fx.PRINT) {
            float going = m.wiped < 0 ? 1 : Math.clamp(1 - (age - m.wiped) / WIPED, 0, 1);
            float flash = m.flashed >= 0 ? DimPage.flash() * DimPose.during(age - m.flashed, 0, FLASH, 4) : 0, much = (0.2f + 0.07f * Math.min(4, m.times) + 0.5f * DimPage.flash() * Math.max(0, 1 - age / 7) + 0.5f * flash) * going;
            disc(ink, corner(m).add(across(m).scale(f.u())).add(0, NOSE_HIGH, 0).add(Vec3.atLowerCornerOf(m.face.getUnitVec3i()).scale(-0.002)), across(m), new Vec3(0, 1, 0), 0.24f + 0.2f * flash, f.colour(), much);
        } else if (f.kind() == Fx.CHEER && f.arg() == 1)
            disc(ink, corner(m).add(across(m).scale(0.5)).add(0, 0.5, 0), across(m), new Vec3(0, 1, 0), 0.3f + 0.05f * age, f.colour(), 0.7f * (0.3f + 0.7f * DimPage.flash()) * Math.max(0, 1 - age / 9));
        else if (f.kind() == Fx.STREAM || f.kind() == Fx.TORCH_STREAM) stream(ink, level, m, age);
        else if (f.kind() == Fx.RING && age < 6)
            disc(ink, corner(m).add(across(m).scale(f.u())).add(0, f.v(), 0), across(m), new Vec3(0, 1, 0), 0.16f + 0.03f * age, f.colour(), 0.6f * (0.3f + 0.7f * DimPage.flash()) * (1 - age / 6));
    }

    /** A picture on the glass with its middle where the touch was. */
    private static void stamp(Ink ink, Mark m, String[] picture, float size, int rgb, float a) {
        Vec3 across = across(m), up = new Vec3(0, 1, 0);
        int w = picture[0].length(), h = picture.length;
        double px = size / PIXELS;
        // Kept wholly on its pane, and on the pane's own pixels. A nose-print goes above the eyes of whoever sits there next.
        double u = Math.round(Math.clamp(m.fx.u(), 0.28, 0.72) * PIXELS) / (double) PIXELS, v = Math.round((picture == NOSE ? NOSE_HIGH : Math.clamp(m.fx.v(), 0.22, 0.78)) * PIXELS) / (double) PIXELS;
        Vec3 from = corner(m).add(across.scale(u - w / 2 * px)).add(0, v + h * px / 2, 0);
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) {
            char c = picture[j].charAt(i);
            if (c == '.') continue;
            boolean top = j == 0 || picture[j - 1].charAt(i) == '.', low = picture == NOSE && (j == h - 1 || picture[j + 1].charAt(i) == '.');
            ink.square(from.add(across.scale(i * px)).add(0, -(j + 1) * px, 0), across.scale(px), up.scale(px), c == '*' ? pale(rgb, 0.4f) : c == '-' ? DimLook.lit(rgb, 0.42f) & 0xFFFFFF : low ? DimLook.lit(rgb, 0.72f) & 0xFFFFFF : top ? pale(rgb, 0.12f) : rgb, a);
        }
    }

    /** The breath round a nose, thickest next to it and more of it below, where a nose breathes out. */
    private static void fog(Ink ink, Mark m, float grown, float going, int rgb) {
        Vec3 across = across(m), up = new Vec3(0, 1, 0), from = corner(m).add(Vec3.atLowerCornerOf(m.face.getUnitVec3i()).scale(-0.001));
        double px = 1.0 / PIXELS, to = 5 + (FOG_TO - 5) * grown;
        int cu = (int) Math.round(Math.clamp(m.fx.u(), 0.28, 0.72) * PIXELS), cv = (int) Math.round(NOSE_HIGH * PIXELS), breath = pale(rgb, 0.4f), odd = m.fx.pane().getX() * 7 + m.fx.pane().getZ();
        for (int i = cu - 11; i < cu + 11; i++) for (int j = cv - 11; j < Math.min(PIXELS, cv + 9); j++) {
            double x = i + 0.5 - cu, y = j + 0.5 - cv, far = Math.hypot(x * 0.88, y > 0 ? y * 1.15 : y * 0.95) + 0.35 * Math.sin(Math.atan2(y, x) * 3 + odd);
            if (far > to) continue;
            // It thins out in steps, the last of them only every other pixel.
            double thin = 1 - far / to;
            float a = thin > 0.3 ? 0.42f : thin > 0.12 ? 0.3f : Math.floorMod(i + j, 2) == 0 ? 0.24f : 0.08f;
            ink.square(from.add(across.scale(i * px)).add(0, j * px, 0), across.scale(px), up.scale(px), breath, a * going);
        }
    }

    /** Spreads from the touch, over this pane and its neighbours, or runs along the glass to a pane further on. */
    private static void ring(Ink ink, ClientLevel level, Mark m, float age) {
        Fx f = m.fx;
        int run = f.arg();
        float along = Math.clamp(age / Math.max(1, 3 * Math.abs(run)), 0, 1), spread = run == 0 ? age / RING : Math.clamp((age - 2.4f * Math.abs(run)) / RING, 0, 1);
        float r = 0.07f + 0.8f * (1 - (1 - spread) * (1 - spread)), thick = 0.075f * (1 - 0.6f * spread), a = 1 - spread * spread;
        Vec3 across = across(m), up = new Vec3(0, 1, 0), from = corner(m);
        double px = 1.0 / PIXELS, cu = f.u() + run * along, cv = f.v();
        int reach = (int) Math.ceil((r + thick) * PIXELS) + 1, mu = (int) Math.floor(cu * PIXELS), mv = (int) Math.floor(cv * PIXELS);
        for (int i = mu - reach; i <= mu + reach; i++) {
            int pane = Math.floorDiv(i, PIXELS);
            for (int j = Math.max(0, mv - reach); j <= Math.min(PIXELS - 1, mv + reach); j++) {
                double d = Math.hypot((i + 0.5) * px - cu, (j + 0.5) * px - cv);
                if (Math.abs(d - r) > thick || !glass(level, m.fx.pane().relative(m.face.getCounterClockWise(), pane))) continue;
                ink.square(from.add(across.scale(i * px)).add(0, j * px, 0), across.scale(px), up.scale(px), pale(f.colour(), d > r ? 0.02f : 0.12f), a * 0.92f);
            }
        }
    }

    /** The colours of the six callers' pennants, and what is on each: a spring, a sun, a pot, a drop, two halves, a burnt wick. */
    static final int[] PENNANT = {0xF05040, 0xFFE878, 0x7894C8, 0x40D0C0, 0xF08CC8, 0x6C6080};
    private static final String[][] SIGNS = {{"###", "#..", "###", "..#", "###"}, {"#.#", ".#.", "###", ".#.", "#.#"}, {"###", ".#.", "...", "#.#", "..."}, {".#.", ".#.", "###", "###", ".#."}, {"#.#", "#.#", "#.#", "###", ".#."}, {".#.", "..#", ".#.", ".#.", "###"}};

    /** The pennants a household has won, on a cord along the top of the note block's pane. */
    private static void pennants(Ink ink, Mark m, float age) {
        Vec3 across = across(m), up = new Vec3(0, 1, 0), from = corner(m), out = Vec3.atLowerCornerOf(m.face.getUnitVec3i());
        double px = 1.0 / PIXELS;
        // The corner is the viewer's left, since that is where across starts.
        for (int i = 0; i < PIXELS; i++) ink.square(from.add(across.scale(i * px)).add(0, (30 - Math.round(1.6 * Math.sin(Math.PI * i / 31))) * px, 0), across.scale(px), up.scale(px), 0xC8A878, 0.9f);
        for (int k = 0; k < 6; k++) {
            if ((m.fx.arg() >> k & 1) == 0) continue;
            boolean fresh = (m.times >> k & 1) == 0;
            // A new one drops onto the cord and swings there.
            double fall = fresh ? 9 * Math.max(0, 1 - age / 5.0) : 0, swing = (fresh && age > 4 ? 2.4 * DimPose.ring(age - 4, 15, 60) : 0) + 0.45 * DimPose.wave(age + k * 9, 70);
            double x0 = 1 + k * 5, y0 = 29 - Math.round(1.6 * Math.sin(Math.PI * (x0 + 2) / 31)) + fall;
            for (int j = 0; j < 12; j++) {
                int half = j < 7 ? 0 : (j - 6) / 2, dx = (int) Math.round(swing * j / 11);
                for (int i = half; i < 5 - half; i++) {
                    boolean sign = j > 0 && j < 6 && i > 0 && i < 4 && SIGNS[k][j - 1].charAt(i - 1) == '#';
                    int rgb = sign ? 0xFFF8E8 : i == 4 - half || j == 11 ? DimLook.lit(PENNANT[k], 0.7f) & 0xFFFFFF : PENNANT[k];
                    if ((k == Dim.UNLIT || k == Dim.BRIGHT_ONE) && sign) rgb = 0x201828;
                    ink.square(from.add(across.scale((x0 + i + dx) * px)).add(0, (y0 - j) * px, 0).add(out.scale(0.002)), across.scale(px), up.scale(px), rgb, 0.97f);
                }
            }
        }
    }

    /** A cheer: in time, eight strokes burst out of the pane's middle as from a clap; out of time, only a dull little ring. */
    private static void cheer(Ink ink, Mark m, float age) {
        boolean good = m.fx.arg() == 1;
        Vec3 across = across(m), up = new Vec3(0, 1, 0), from = corner(m).add(across.scale(0.5)).add(0, 0.5, 0);
        double px = 1.0 / PIXELS, k = age / RING;
        if (!good) {
            double r = 3 + 3 * k;
            for (int i = -7; i <= 7; i++) for (int j = -7; j <= 7; j++) if (Math.abs(Math.hypot(i, j) - r) < 0.7) ink.square(from.add(across.scale(i * px)).add(0, j * px, 0), across.scale(px), up.scale(px), 0x8A8794, (float) (0.6 * (1 - k)));
            return;
        }
        for (int i = 0; i < 8; i++) {
            double a = Math.PI / 8 + i * Math.PI / 4, near = 5 + 11 * Math.sqrt(k), far = Math.min(16, near + 5 * (1 - k) + 1);
            for (double r = near; r < far; r += 0.7)
                ink.square(from.add(across.scale(Math.round(Math.cos(a) * r) * px)).add(0, Math.round(Math.sin(a) * r) * px, 0), across.scale(2 * px), up.scale(2 * px), pale(m.fx.colour(), 0.25f), (float) (1 - k * k));
        }
    }

    /** Light in small pieces, bending down from where it starts to the belly it goes to. */
    private static void stream(Ink ink, ClientLevel level, Mark m, float age) {
        Fx f = m.fx;
        Entity to = level.getEntity(f.arg());
        if (to == null) return;
        Direction face = m.face;
        Vec3 a = f.kind() == Fx.TORCH_STREAM ? Vec3.atBottomCenterOf(f.pane()).add(0, 0.62, 0) : corner(m).add(across(m).scale(f.u())).add(0, f.v(), 0);
        if (to instanceof darktorch.garden.dim.Dim dim) {
            face = dim.front();
            if (f.kind() == Fx.TORCH_STREAM && DimDrunk.inWindow(level, dim, f.pane())) {
                straw(ink, level, dim, m, age);
                return;
            }
        }
        Vec3 b = to.position().add(0, 0.16, 0).add(Vec3.atLowerCornerOf(face.getUnitVec3i()).scale(0.3)), mid = a.add(b).scale(0.5).add(0, 0.12 + 0.12 * a.distanceTo(b), 0);
        Vec3 view = b.add(a).scale(0.5).subtract(ink.eye).normalize(), side = view.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(view);
        int n = 26;
        for (int i = 0; i < n; i++) {
            float t = (age - i * 0.36f) / 6.5f;
            if (t <= 0 || t >= 1) continue;
            float q = 1 - t;
            double off = Math.sin(i * 2.4) * 0.07 * Math.sin(t * Math.PI), off2 = Math.cos(i * 1.7) * 0.07 * Math.sin(t * Math.PI);
            Vec3 at = a.scale(q * q).add(mid.scale(2 * q * t)).add(b.scale(t * t)).add(side.scale(off)).add(up.scale(off2));
            double big = (ink.laid ? 0.035 : 0.2) * (0.7 + 0.5 * Mth.sin(i * 5f)) * (0.6 + 0.6 * Math.sin(t * Math.PI));
            if (ink.laid) ink.square(at.subtract(side.scale(big / 2)).subtract(up.scale(big / 2)), side.scale(big), up.scale(big), pale(f.colour(), 0.1f * DimPage.flash()), 1);
            else disc(ink, at.add(view.scale(0.1)), side, up, (float) Math.abs(big) * 0.7f + 0.03f, f.colour(), 0.08f + 0.22f * DimPage.flash());
        }
    }

    /** A sip: one unbroken straw of light out of the lamp and into its mouth, with the gulps going down it. */
    private static void straw(Ink ink, ClientLevel level, darktorch.garden.dim.Dim dim, Mark m, float age) {
        BlockPos cell = m.fx.pane();
        Vec3 out = Vec3.atLowerCornerOf(dim.front().getUnitVec3i()), right = Vec3.atLowerCornerOf(dim.front().getCounterClockWise().getUnitVec3i());
        Vec3 from = Vec3.atBottomCenterOf(cell), to = Vec3.atBottomCenterOf(DimRenderer.cell(dim));
        double way = Math.signum(from.subtract(to).dot(right)), far = Math.abs(from.subtract(to).dot(right));
        Vec3 a = from.add(0, DimDrunk.height(level, cell), 0).add(out.scale(0.24)).subtract(right.scale(way * 0.06)), b = to.add(0, 0.37, 0).add(out.scale(0.46)).add(right.scale(way * 0.27));
        // Over the heads of whoever sits between, under the ceiling.
        Vec3 mid = a.lerp(b, far > 1.5 ? 0.5 : 0.35).add(0, Math.min(0.95, 0.12 + 0.3 * far), 0).add(out.scale(0.08));
        if (far > 1.5) mid = new Vec3(mid.x, 2 * (cell.getY() + 0.93) - (a.y + b.y) / 2, mid.z);
        Vec3 view = b.add(a).scale(0.5).subtract(ink.eye).normalize(), side = view.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(view);
        // Out from the light to the lips in four ticks, and the end of it is swallowed.
        float tip = Math.clamp(age / 4, 0, 1), tail = Math.clamp((age - 12) / 5, 0, 1), flash = DimPage.flash();
        int n = (int) (22 + 16 * far);
        for (int i = 0; i <= n; i++) {
            float t = i / (float) n;
            if (t > tip || t < tail) continue;
            float q = 1 - t, gulp = Math.max(0, Mth.sin((t * (float) (1.2 + far) * 1.6f - age * 0.32f) * Mth.TWO_PI) - 0.45f) / 0.55f;
            Vec3 at = a.scale(q * q).add(mid.scale(2 * q * t)).add(b.scale(t * t));
            double big = 0.05 + 0.045 * gulp;
            if (ink.laid) ink.square(at.subtract(side.scale(big / 2)).subtract(up.scale(big / 2)), side.scale(big), up.scale(big), pale(m.fx.colour(), 0.05f + 0.2f * gulp), 1);
            else if (i % 2 == 0) disc(ink, at.add(view.scale(0.12)), side, up, 0.07f + 0.07f * gulp, m.fx.colour(), 0.1f + 0.16f * flash * (0.5f + gulp));
        }
    }

    static void disc(Ink ink, Vec3 at, Vec3 side, Vec3 up, float r, int rgb, float a) {
        for (int i = 0; i < 12; i++) {
            double c = i * Math.PI / 6, d = (i + 1) * Math.PI / 6;
            Vec3 e = at.add(side.scale(Math.cos(c) * r)).add(up.scale(Math.sin(c) * r)), g = at.add(side.scale(Math.cos(d) * r)).add(up.scale(Math.sin(d) * r));
            // Both windings, since only one side of a shape made of light is drawn.
            ink.corner(at, rgb, a);
            ink.corner(at, rgb, a);
            ink.corner(e, rgb, 0);
            ink.corner(g, rgb, 0);
            ink.corner(g, rgb, 0);
            ink.corner(e, rgb, 0);
            ink.corner(at, rgb, a);
            ink.corner(at, rgb, a);
        }
    }
}
