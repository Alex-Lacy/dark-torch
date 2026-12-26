package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Something put together out of boxes, posed as it is drawn: what a boss throws, carries or leaves lying. Boxes are in blocks, with y up and z
 * the way it faces, and x to its left. They're named by the game's own blocks, and each of those is painted as what a boss would have of it.
 */
public final class Rig {
    private record Face(Vector3f a, Vector3f b, Vector3f c, Vector3f d, Vector3f normal, TextureAtlasSprite sprite, float u, float v, boolean bright, int colour) {}

    private final PoseStack pose = new PoseStack();
    private final List<Face> solid = new ArrayList<>(), clear = new ArrayList<>();
    /** The flat pictures, which have a face each way in one place. Only the one that's toward you may be drawn, or the two flicker through each other. */
    private final List<Face> flatSolid = new ArrayList<>(), flatClear = new ArrayList<>();
    private boolean picture;
    private int colour = -1;
    private boolean bright;

    public Rig push() {
        pose.pushPose();
        return this;
    }

    public Rig pop() {
        pose.popPose();
        return this;
    }

    public Rig move(double x, double y, double z) {
        pose.translate(x, y, z);
        return this;
    }

    /** Nods forward, in degrees. */
    public Rig nod(float by) {
        pose.rotate(Axis.XP.rotationDegrees(by));
        return this;
    }

    /** Turns to its left. */
    public Rig turn(float by) {
        pose.rotate(Axis.YP.rotationDegrees(by));
        return this;
    }

    /** Leans to its right. */
    public Rig lean(float by) {
        pose.rotate(Axis.ZP.rotationDegrees(by));
        return this;
    }

    public Rig size(float x, float y, float z) {
        pose.scale(x, y, z);
        return this;
    }

    /** What's drawn from here on is tinted, and see-through if the tint is. */
    public Rig tint(int argb) {
        colour = argb;
        return this;
    }

    public Rig plain() {
        colour = -1;
        bright = false;
        return this;
    }

    /** What's drawn from here on is lit by itself. */
    public Rig bright(boolean is) {
        bright = is;
        return this;
    }

    /** Ours first, and after it what it's called by. They're drawn by tools/draw_fight_materials.py. */
    private static final Map<String, String> MADE_OF = new HashMap<>(Map.of("dead_bush", "darktorch:abyss/briar", "bookshelf", "darktorch:abyss/archive_shelf", "mud", "darktorch:abyss/fen_mud"));

    static {
        for (String line : new String[] {
            "beaten_gold gold_block", "gold_filings raw_gold_block", "gilt_iron gilded_blackstone", "forged_iron iron_block", "black_iron netherite_block anvil", "bronze copper_block chiseled_copper exposed_copper", "bronze_plates cut_copper", "bronze_worn weathered_copper", "verdigris oxidized_copper",
            "linen white_wool", "red_cloth red_wool", "brown_cloth brown_wool", "black_cloth black_wool", "grey_cloth gray_wool", "pale_cloth light_gray_wool", "blue_cloth blue_wool",
            "light white_concrete", "lampblack black_concrete black_concrete_powder coal_block", "sealing_wax red_concrete red_nether_bricks", "bruise purple_concrete", "thorn cactus_side dried_kelp_side", "live_coal magma", "furnace_light shroomlight", "lamplight ochre_froglight_side",
            "old_oak dark_oak_planks", "brown_board spruce_planks", "pale_board birch_planks", "dark_bark dark_oak_log", "dark_shaft stripped_dark_oak_log stripped_spruce_log", "brown_shaft stripped_oak_log", "pale_shaft stripped_birch_log stripped_pale_oak_log",
            "millstone deepslate_bricks deepslate_tiles", "dark_stone polished_deepslate smooth_basalt", "cut_stone stone smooth_stone", "soot_stone blackstone polished_blackstone chiseled_polished_blackstone", "jar_clay terracotta", "old_bone bone_block_side", "eggshell quartz_block_top", "amber honey_block_side", "thin_ice packed_ice", "straw_rope hay_block_side", "forged_chain iron_chain",
            "red_anemone oxeye_daisy", "white_anemone white_tulip"}) {
            String[] names = line.split(" ");
            for (int k = 1; k < names.length; k++) MADE_OF.put(names[k], "darktorch:fight/" + names[0]);
        }
    }

    static TextureAtlasSprite sprite(String called) {
        String name = MADE_OF.getOrDefault(called, called);
        Identifier id = name.contains(":") ? Identifier.parse(name) : Identifier.withDefaultNamespace(name);
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(id.withPrefix("block/"));
    }

    /** A box so wide, high and deep, standing on the middle of its foot here. */
    public Rig stand(String of, double w, double h, double d) {
        return box(of, -w / 2, 0, -d / 2, w / 2, h, d / 2);
    }

    /** The same, hanging from the middle of its top. */
    public Rig hang(String of, double w, double h, double d) {
        return box(of, -w / 2, -h, -d / 2, w / 2, 0, d / 2);
    }

    /** The same, going out from here the way it faces. */
    public Rig reach(String of, double w, double h, double d) {
        return box(of, -w / 2, -h / 2, 0, w / 2, h / 2, d);
    }

    /** The same, all round here. */
    public Rig round(String of, double w, double h, double d) {
        return box(of, -w / 2, -h / 2, -d / 2, w / 2, h / 2, d / 2);
    }

    public Rig box(String of, double x0, double y0, double z0, double x1, double y1, double z1) {
        TextureAtlasSprite s = sprite(of);
        side(s, x0, y0, z1, x1 - x0, 0, 0, y1 - y0, 0, 0, 1);
        side(s, x1, y0, z0, x0 - x1, 0, 0, y1 - y0, 0, 0, -1);
        side(s, x1, y0, z1, 0, z0 - z1, 0, y1 - y0, 1, 0, 0);
        side(s, x0, y0, z0, 0, z1 - z0, 0, y1 - y0, -1, 0, 0);
        flat(s, x0, y1, z1, x1 - x0, z0 - z1, 1);
        flat(s, x0, y0, z0, x1 - x0, z1 - z0, -1);
        return this;
    }

    /** A picture lying face up, a block square, with its top away from where it faces. */
    public Rig lie(String of) {
        flat(sprite(of), -0.5, 0, 0.5, 1, -1, 1);
        return this;
    }

    /** Both faces of an upright picture, as wide and high as that. */
    public Rig sheet(String of, double w, double h) {
        TextureAtlasSprite s = sprite(of);
        picture = true;
        add(s, new Vector3f((float) -w / 2, 0, 0), new Vector3f((float) w, 0, 0), new Vector3f(0, (float) h, 0), new Vector3f(0, 1, 0), 1, 1);
        add(s, new Vector3f((float) w / 2, 0, 0), new Vector3f((float) -w, 0, 0), new Vector3f(0, (float) h, 0), new Vector3f(0, 1, 0), 1, 1);
        picture = false;
        return this;
    }

    private void side(TextureAtlasSprite s, double x, double y, double z, double dx, double dz, double none, double h, int nx, int ny, int nz) {
        double wide = Math.abs(dx) + Math.abs(dz);
        int n = Math.max(1, (int) Math.ceil(wide - 0.01)), m = Math.max(1, (int) Math.ceil(h - 0.01));
        for (int i = 0; i < n; i++) for (int j = 0; j < m; j++) {
            double a = i / wide, b = Math.min(1, (i + 1) / wide), lo = j, hi = Math.min(h, j + 1.0);
            add(s, new Vector3f((float) (x + dx * a), (float) (y + lo), (float) (z + dz * a)), new Vector3f((float) (dx * (b - a)), 0, (float) (dz * (b - a))), new Vector3f(0, (float) (hi - lo), 0), new Vector3f(nx, ny, nz), (float) (wide * (b - a)), (float) (hi - lo));
        }
    }

    private void flat(TextureAtlasSprite s, double x, double y, double z, double dx, double dz, int up) {
        double wide = Math.abs(dx), deep = Math.abs(dz);
        int n = Math.max(1, (int) Math.ceil(wide - 0.01)), m = Math.max(1, (int) Math.ceil(deep - 0.01));
        for (int i = 0; i < n; i++) for (int j = 0; j < m; j++) {
            double a = i / wide, b = Math.min(1, (i + 1) / wide), lo = j / deep, hi = Math.min(1, (j + 1) / deep);
            add(s, new Vector3f((float) (x + dx * a), (float) y, (float) (z + dz * lo)), new Vector3f((float) (dx * (b - a)), 0, 0), new Vector3f(0, 0, (float) (dz * (hi - lo))), new Vector3f(0, up, 0), (float) (wide * (b - a)), (float) (deep * (hi - lo)));
        }
    }

    private void add(TextureAtlasSprite s, Vector3f at, Vector3f along, Vector3f up, Vector3f normal, float u, float v) {
        Matrix4f m = pose.last().pose();
        Vector3f a = m.transformPosition(new Vector3f(at)), b = m.transformPosition(new Vector3f(at).add(along)), c = m.transformPosition(new Vector3f(at).add(along).add(up)), d = m.transformPosition(new Vector3f(at).add(up));
        Vector3f n = m.transformDirection(new Vector3f(normal)).normalize();
        boolean through = (colour >>> 24) < 255;
        (picture ? through ? flatClear : flatSolid : through ? clear : solid).add(new Face(a, b, c, d, n, s, u, v, bright, colour));
    }

    /** Draws all of it at a place. */
    public void submit(PoseStack at, SubmitNodeCollector collector, int light, boolean hurt) {
        int overlay = OverlayTexture.pack(0, hurt);
        if (!solid.isEmpty()) collector.submitCustomGeometry(at, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (p, out) -> faces(p, out, solid, light, overlay));
        if (!flatSolid.isEmpty()) collector.submitCustomGeometry(at, RenderTypes.entityCutoutCull(TextureAtlas.LOCATION_BLOCKS), (p, out) -> faces(p, out, flatSolid, light, overlay));
        if (!clear.isEmpty()) collector.order(1).submitCustomGeometry(at, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), (p, out) -> faces(p, out, clear, light, overlay));
        if (!flatClear.isEmpty()) collector.order(1).submitCustomGeometry(at, RenderTypes.entityTranslucentCull(TextureAtlas.LOCATION_BLOCKS), (p, out) -> faces(p, out, flatClear, light, overlay));
    }

    private static void faces(PoseStack.Pose p, VertexConsumer out, List<Face> all, int light, int overlay) {
        for (Face f : all) {
            int lit = f.bright ? LightCoordsUtil.FULL_BRIGHT : light;
            corner(p, out, f, f.a, 0, f.v, lit, overlay);
            corner(p, out, f, f.b, f.u, f.v, lit, overlay);
            corner(p, out, f, f.c, f.u, 0, lit, overlay);
            corner(p, out, f, f.d, 0, 0, lit, overlay);
        }
    }

    private static void corner(PoseStack.Pose p, VertexConsumer out, Face f, Vector3f at, float u, float v, int light, int overlay) {
        out.addVertex(p, at.x, at.y, at.z).setColor(f.colour).setUv(f.sprite.getU(u), f.sprite.getV(v)).setOverlay(overlay).setLight(light).setNormal(p, f.normal.x, f.normal.y, f.normal.z);
    }
}
