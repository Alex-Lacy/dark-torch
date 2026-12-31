// Written by tools/sculpt.py from tools/creatures/garden_goat_kid.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It wants what happened to you. */
public class GoatKidModel extends EntityModel<LivingEntityRenderState> {
    public GoatKidModel(ModelPart root) {
        super(root);
        named = root.createPartLookup();
        findHorns();
        findFamily();
    }

    private static final String[][] DRESSINGS = {
            {"struck", "prongs_1_left prongs_1_right prongs_2_left prongs_2_right prongs_3_left prongs_3_right prongs_4_left prongs_4_right spires_1_left spires_1_right "
                    + "spires_2_left spires_2_right spires_3_left spires_3_right spires_4_left spires_4_right sabres_1_left sabres_1_right sabres_2_left sabres_2_right "
                    + "sabres_3_left sabres_3_right sabres_4_left sabres_4_right curls_1_left curls_1_right curls_2_left curls_2_right curls_3_left curls_3_right "
                    + "curls_4_left curls_4_right corkscrews_1_left corkscrews_1_right corkscrews_2_left corkscrews_2_right corkscrews_3_left corkscrews_3_right "
                    + "corkscrews_4_left corkscrews_4_right"},
            {"thrown", "prongs_1_left prongs_1_right prongs_2_left prongs_2_right prongs_3_left prongs_3_right prongs_4_left prongs_4_right spires_1_left spires_1_right "
                    + "spires_2_left spires_2_right spires_3_left spires_3_right spires_4_left spires_4_right sabres_1_left sabres_1_right sabres_2_left sabres_2_right "
                    + "sabres_3_left sabres_3_right sabres_4_left sabres_4_right sabres_4a_left sabres_4a_right curls_1_left curls_1_right curls_1a_left curls_1a_right "
                    + "curls_2_left curls_2_right curls_2a_left curls_2a_right curls_3_left curls_3_right curls_3a_left curls_3a_right curls_4_left curls_4_right "
                    + "curls_4a_left curls_4a_right curls_4b_left curls_4b_right corkscrews_1_left corkscrews_1_right corkscrews_1a_left corkscrews_1a_right "
                    + "corkscrews_2_left corkscrews_2_right corkscrews_2a_left corkscrews_2a_right corkscrews_3_left corkscrews_3_right corkscrews_3a_left "
                    + "corkscrews_3a_right corkscrews_4_left corkscrews_4_right"},
            {"pricked", "prongs_1_left prongs_1_right prongs_flower_1 prongs_2_left prongs_2_right prongs_flower_2 prongs_3_left prongs_3_right prongs_flower_3 prongs_4_left "
                    + "prongs_4_right prongs_flower_4 spires_1_left spires_1_right spires_flower_1 spires_2_left spires_2_right spires_flower_2 spires_3_left spires_3_right "
                    + "spires_flower_3 spires_4_left spires_4_right spires_flower_4 sabres_1_left sabres_1_right sabres_flower_1 sabres_2_left sabres_2_right sabres_flower_2 "
                    + "sabres_3_left sabres_3_right sabres_flower_3 sabres_4_left sabres_4_right sabres_4a_left sabres_4a_right sabres_flower_4 curls_1_left curls_1_right "
                    + "curls_1a_left curls_1a_right curls_flower_1 curls_2_left curls_2_right curls_2a_left curls_2a_right curls_flower_2 curls_3_left curls_3_right "
                    + "curls_3a_left curls_3a_right curls_flower_3 curls_4_left curls_4_right curls_4a_left curls_4a_right curls_4b_left curls_4b_right curls_flower_4 "
                    + "corkscrews_1_left corkscrews_1_right corkscrews_1a_left corkscrews_1a_right corkscrews_flower_1 corkscrews_2_left corkscrews_2_right "
                    + "corkscrews_2a_left corkscrews_2a_right corkscrews_flower_2 corkscrews_3_left corkscrews_3_right corkscrews_3a_left corkscrews_3a_right "
                    + "corkscrews_flower_3 corkscrews_4_left corkscrews_4_right corkscrews_flower_4"},
            {"netzach", "prongs_1_left prongs_1_right prongs_blossom_1 prongs_2_left prongs_2_right prongs_blossom_2 prongs_3_left prongs_3_right prongs_blossom_3 "
                    + "prongs_4_left prongs_4_right prongs_blossom_4 spires_1_left spires_1_right spires_blossom_1 spires_2_left spires_2_right spires_blossom_2 "
                    + "spires_3_left spires_3_right spires_blossom_3 spires_4_left spires_4_right spires_blossom_4 sabres_1_left sabres_1_right sabres_blossom_1 "
                    + "sabres_2_left sabres_2_right sabres_blossom_2 sabres_3_left sabres_3_right sabres_blossom_3 sabres_4_left sabres_4_right sabres_4a_left "
                    + "sabres_4a_right sabres_blossom_4 curls_1_left curls_1_right curls_1a_left curls_1a_right curls_blossom_1 curls_2_left curls_2_right curls_2a_left "
                    + "curls_2a_right curls_blossom_2 curls_3_left curls_3_right curls_3a_left curls_3a_right curls_blossom_3 curls_4_left curls_4_right curls_4a_left "
                    + "curls_4a_right curls_4b_left curls_4b_right curls_blossom_4 corkscrews_1_left corkscrews_1_right corkscrews_1a_left corkscrews_1a_right "
                    + "corkscrews_blossom_1 corkscrews_2_left corkscrews_2_right corkscrews_2a_left corkscrews_2a_right corkscrews_blossom_2 corkscrews_3_left "
                    + "corkscrews_3_right corkscrews_3a_left corkscrews_3a_right corkscrews_blossom_3 corkscrews_4_left corkscrews_4_right corkscrews_blossom_4"}};
    private static final String[] SHAPES = {"prongs", "spires", "sabres", "curls", "corkscrews"};
    /** For each shape, where the wheel hangs at each of the four lengths, and where the arrow goes through: in units from the middle of her head. */
    private static final float[][] WHEEL = {{-4.6F, -6.7F, -5.4F, -5F, -7.8F, -6.8F, -5.4F, -8.9F, -8.2F, -5.9F, -10.3F, -10F}, {-5.5F, -6.4F, -2.4F, -5.5F, -9.6F, -2.4F, -5.5F, -13.4F, -2.4F, -5.5F, -18F, -2.4F}, {-6.2F, -9.5F, 1F, -7.8F, -10.6F, 4F, -9.2F, -10.5F, 7.4F, -11.2F, -7.9F, 12.2F}, {-4.6F, -9.5F, -2.6F, -4.6F, -9.5F, -2.6F, -4.6F, -9.5F, -2.6F, -4.6F, -9.5F, -2.6F}, {-4.8F, -2.6F, -0.3F, -7.6F, -4.9F, -4.4F, -10.5F, -7F, -0.4F, -13.6F, -7.6F, -3.6F}}, ARROW = {{-0.4F, -8F, -5.2F}, {0F, -9.4F, -2.4F}, {0.4F, -8.2F, 1.6F}, {1F, -7.2F, -2.6F}, {0.4F, -7.6F, -2.2F}}, LEANS = {{0.733F, 0F, 0.105F, 1.25F}, {0F, 0F, -0.07F, 1.5F}, {-0.768F, 0F, 0.454F, 1.3F}, {0.384F, 0F, 1.431F, 1.35F}, {0F, 0F, 0.838F, 1.4F}};

    /** One of the parts of her own horns: which shape it's for, or -1 for all; which length only, or 0 for all; and whose mark puts it there. */
    private record Grown(ModelPart part, int shape, int only, String mark) {}

    private final java.util.List<Grown> grown = new java.util.ArrayList<>();
    private final java.util.function.Function<String, ModelPart> named;
    private final ModelPart[] shapes = new ModelPart[SHAPES.length], feet = new ModelPart[SHAPES.length * 2], next = new ModelPart[SHAPES.length * 6], rings = new ModelPart[18], buds = new ModelPart[3];
    private final java.util.Map<String, ModelPart> instead = new java.util.HashMap<>();

    /** Finds the parts of her own horns, and puts them out of sight until growHorns is called. */
    private void findHorns() {
        for (int i = 0; i < SHAPES.length; i++) {
            shapes[i] = named.apply("horns_" + SHAPES[i]);
            for (int k = 0; k < 2; k++) {
                String side = k == 0 ? "_left" : "_right";
                feet[i * 2 + k] = named.apply("horn_" + SHAPES[i] + "_1" + side);
                for (int n = 2; n <= 4; n++) next[i * 6 + (n - 2) * 2 + k] = named.apply("horn_" + SHAPES[i] + "_" + n + side);
                for (int n = 1; n <= 4; n++) grown.add(new Grown(named.apply("horn_" + SHAPES[i] + "_end_" + n + side), i, n, null));
            }
        }
        for (String[] d : DRESSINGS) for (String n : d[1].split(" ")) grown.add(new Grown(named.apply("dress_" + d[0] + "_" + n), -1, 0, d[0]));
        String[] kinds = {"up", "long", "drop", "twist"};
        for (int k = 0; k < 2; k++) {
            String side = k == 0 ? "_left" : "_right";
            rings[k] = named.apply("horn_bands" + side);
            for (int i = 0; i < 4; i++) {
                rings[2 + k * 8 + i] = named.apply("horn_band_" + kinds[i] + side);
                rings[6 + k * 8 + i] = named.apply("horn_gold_" + kinds[i] + side);
            }
            buds[k] = named.apply("bud" + side);
        }
        for (String m : new String[] {"struck", "thrown", "pricked", "tiferet", "netzach", "wheel", "shot"}) instead.put(m, named.apply("mark_" + m));
        for (String h : new String[] {"horns_buds", "horns_grown", "horns_old"}) instead.put(h, named.apply(h));
        for (Grown p : grown) p.part.visible = false;
        for (ModelPart p : shapes) p.visible = false;
        for (ModelPart p : rings) p.visible = false;
    }

    /**
     * Gives her horns of her own, instead of buds or whatever else is on her head. Call it last, each time, after the marks are shown or hidden.
     *
     * @param shape  0 prongs, 1 spires, 2 sabres, 3 curls, 4 corkscrews; less than 0 for none, which puts them away and touches nothing else
     * @param length 1 to 4
     * @param mark   the horn mark she wears, as it's saved ("struck"), or null
     * @param bands  a bit for each kind she can be sure of: 1 up, 2 long, 4 drop, 8 twist
     * @param gold   the same for each that she is sure of
     */
    public void growHorns(int shape, int length, String mark, int bands, int gold) {
        for (int i = 0; i < shapes.length; i++) shapes[i].visible = i == shape;
        for (int k = 0; k < 2; k++) rings[k].visible = shape >= 0 && (bands | gold) != 0;
        if (shape < 0) return;
        for (Grown g : grown) if (g.shape < 0 || g.shape == shape) g.part.visible = (g.only == 0 || g.only == length) && (g.mark == null || g.mark.equals(mark));
        for (int n = 2; n <= 4; n++) for (int k = 0; k < 2; k++) next[shape * 6 + (n - 2) * 2 + k].visible = n <= length;
        instead.forEach((name, p) -> p.visible = name.equals(mark) && (name.equals("wheel") || name.equals("shot")));
        if ("wheel".equals(mark)) {
            float[] at = WHEEL[shape];
            instead.get("wheel").setPos(at[length * 3 - 3], at[length * 3 - 2], at[length * 3 - 1]);
        }
        if ("shot".equals(mark)) instead.get("shot").setPos(ARROW[shape][0], ARROW[shape][1], ARROW[shape][2]);
        for (int k = 0; k < 2; k++) {
            ModelPart all = rings[k], foot = feet[shape * 2 + k], from = shapes[shape];
            all.setPos(from.x + foot.x, from.y + foot.y, from.z + foot.z);
            all.setRotation(foot.xRot, foot.yRot, foot.zRot);
            all.xScale = all.zScale = "thrown".equals(mark) ? shape == 1 ? 1.02F : 1.56F : shape == 1 ? 0.86F : 1;
            for (int i = 0; i < 4; i++) {
                rings[6 + k * 8 + i].visible = (gold >> i & 1) != 0;
                rings[2 + k * 8 + i].visible = (bands >> i & 1) != 0 && (gold >> i & 1) == 0;
            }
        }
    }

    /** Leans her buds towards the shape she's heading for. much: 0 not at all, 1 as far as they go. */
    public void leanBuds(int shape, float much) {
        if (shape < 0) return;
        float[] to = LEANS[shape];
        for (int k = 0; k < 2; k++) {
            int s = k == 0 ? 1 : -1;
            buds[k].xRot += to[0] * much;
            buds[k].yRot += to[1] * much * s;
            buds[k].zRot += to[2] * much * s;
            buds[k].yScale *= 1 + (to[3] - 1) * much;
        }
    }

    private static final String[] FAMILY = {"elder_beard", "elder_grizzle", "elder_bell", "patch_1", "patch_2", "patch_3", "patch_4", "patch_5", "patch_6", "patch_7", "patch_1_stitch", "patch_2_stitch", "patch_3_stitch", "patch_4_stitch", "patch_5_stitch", "patch_6_stitch", "patch_7_stitch", "ripe_ear_tufts_1_left", "ripe_ear_tufts_2_left", "ripe_ear_tufts_1_right", "ripe_ear_tufts_2_right", "ripe_tail_plume_1", "ripe_tail_plume_2", "ripe_belly_fringe_1", "ripe_belly_fringe_2", "ripe_cheek_tufts_1", "ripe_cheek_tufts_2", "ripe_blasted_2", "ripe_blasted_2_head", "ripe_blasted_2_tail", "ripe_blasted_3", "ripe_blasted_3_head", "ripe_blasted_3_tail"};

    /** The elder's things, the patches and the ripened marks, out of sight until they're asked for. */
    private void findFamily() {
        for (String n : FAMILY) named.apply(n).visible = false;
    }

    /**
     * What her line has given her. Call it each time, after the marks are shown or hidden. The patches hang from the blanket and go when it does.
     *
     * @param elder    whether she has taken the bell: beard, grizzled muzzle, strap and bell. Hiding the blanket is for whoever calls this
     * @param patches  how many, up to seven
     * @param stitched a bit for each patch with gold round it: 1 for the first, 2 for the second, 4 for the third
     * @param puffed   whether she wears Blasted, which the patches have to get over
     */
    public void wearFamily(boolean elder, int patches, int stitched, boolean puffed) {
        for (String n : new String[] {"elder_beard", "elder_grizzle", "elder_bell"}) named.apply(n).visible = elder;
        for (int n = 1; n <= 7; n++) {
            named.apply("patch_" + n).visible = n <= patches;
            named.apply("patch_" + n + "_stitch").visible = (stitched >> n - 1 & 1) != 0;
        }
        if (puffed) {
            ModelPart quilt = named.apply("quilt");
            quilt.zScale *= PUFF;
            quilt.y -= 1.4F;
        }
    }

    private static final float PUFF = 2.3F;

    /** How ripe each of her four marks is as she wears it: 0 for none, then 1 to 3. The second stage adds a piece, and the third keeps it. */
    public void ripen(int horns, int fleece, int legs, int eyes, boolean blasted) {
        for (int c = 1; c <= 2; c++) {
            named.apply("ripe_ear_tufts_" + c + "_left").visible = named.apply("ripe_ear_tufts_" + c + "_right").visible = horns > 1;
            named.apply("ripe_tail_plume_" + c).visible = fleece > 1 && !blasted;
            named.apply("ripe_belly_fringe_" + c).visible = legs > 1;
            named.apply("ripe_cheek_tufts_" + c).visible = eyes > 1;
        }
        for (int n = 2; n <= 3; n++) for (String at : new String[] {"", "_head", "_tail"}) named.apply("ripe_blasted_" + n + at).visible = blasted && fleece >= n;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -5F, -8F, 7F, 7F, 9F, new CubeDeformation(0.05F))
                        .texOffs(32, 0).addBox(-4F, -4F, -7.4F, 8F, 5F, 8F, new CubeDeformation(0.05F))
                        .texOffs(148, 16).addBox(-2.5F, -5.8F, -7.2F, 5F, 1F, 8F, new CubeDeformation(0.05F))
                        .texOffs(188, 50).addBox(-2.5F, -4F, 0.6F, 5F, 5F, 1F, new CubeDeformation(0.05F))
                        .texOffs(156, 35).addBox(-3F, -4.2F, -8.8F, 6F, 5F, 2F, new CubeDeformation(0.05F))
                        .texOffs(172, 35).addBox(-3F, 1.4F, -6.6F, 6F, 1F, 6F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, -6F, 3.5F));
        PartDefinition blanket = trunk.addOrReplaceChild("blanket",
                CubeListBuilder.create()
                        .texOffs(204, 0).addBox(-4F, -6F, -3F, 8F, 5F, 6F, new CubeDeformation(0.3F)),
                PartPose.offset(0F, 0F, -3.5F));
        PartDefinition tail = trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(56, 69).addBox(-1F, -3F, -0.4F, 2F, 3F, 2F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, -3.6F, 1F, -0.55851F, 0F, 0F));
        PartDefinition legFrontLeft = trunk.addOrReplaceChild("leg_front_left",
                CubeListBuilder.create()
                        .texOffs(196, 35).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(2.2F, 1F, -6.4F));
        PartDefinition legFrontRight = trunk.addOrReplaceChild("leg_front_right",
                CubeListBuilder.create()
                        .texOffs(204, 35).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-2.2F, 1F, -6.4F));
        PartDefinition legBackLeft = body.addOrReplaceChild("leg_back_left",
                CubeListBuilder.create()
                        .texOffs(212, 35).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(2.2F, -5F, 3F));
        PartDefinition legBackRight = body.addOrReplaceChild("leg_back_right",
                CubeListBuilder.create()
                        .texOffs(220, 35).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-2.2F, -5F, 3F));
        PartDefinition head = trunk.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-4F, -5F, -5F, 8F, 6F, 6F)
                        .texOffs(64, 69).addBox(-1.5F, -5.9F, -5.5F, 3F, 3F, 2F, new CubeDeformation(0.05F))
                        .texOffs(192, 85).addBox(-3F, -5.6F, -1.2F, 6F, 1F, 3F, new CubeDeformation(0.05F))
                        .texOffs(74, 69).addBox(-2F, -0.9F, -7.2F, 4F, 2F, 3F),
                PartPose.offset(0F, -4F, -7.5F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(210, 85).addBox(-1.5F, 0.05F, -2.2F, 3F, 1F, 3F),
                PartPose.offset(0F, 1F, -4.6F));
        head.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(222, 85).addBox(-1F, -0.2F, -2.4F, 2F, 1F, 3F),
                PartPose.offset(0F, 0.4F, -4.6F));
        PartDefinition earLeft = head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(232, 85).addBox(0F, -1.2F, -0.5F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(3.7F, -3.4F, -1.4F, 0F, 0.20944F, 0.069813F));
        PartDefinition earRight = head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(242, 85).addBox(-4F, -1.2F, -0.5F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(-3.7F, -3.4F, -1.4F, 0F, -0.20944F, -0.069813F));
        PartDefinition earTipLeft = earLeft.addOrReplaceChild("ear_tip_left",
                CubeListBuilder.create()
                        .texOffs(0, 90).addBox(0F, 0F, -0.5F, 4F, 3F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(3.8F, -1.2F, 0F, 0F, 0F, 0.66323F));
        PartDefinition earTipRight = earRight.addOrReplaceChild("ear_tip_right",
                CubeListBuilder.create()
                        .texOffs(10, 90).addBox(-4F, 0F, -0.5F, 4F, 3F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(-3.8F, -1.2F, 0F, 0F, 0F, -0.66323F));
        PartDefinition eyeLeft = head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(200, 50).addBox(-1.5F, -2F, -1.4F, 4F, 4F, 2F),
                PartPose.offset(2.6F, -1.9F, -4F));
        PartDefinition eyeRight = head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(212, 50).addBox(-2.5F, -2F, -1.4F, 4F, 4F, 2F),
                PartPose.offset(-2.6F, -1.9F, -4F));
        head.addOrReplaceChild("lid_left",
                CubeListBuilder.create()
                        .texOffs(224, 50).addBox(-2.3F, -2F, -1.4F, 4F, 4F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(2.1F, -1.9F, -2.8F));
        head.addOrReplaceChild("lid_right",
                CubeListBuilder.create()
                        .texOffs(236, 50).addBox(-1.7F, -2F, -1.4F, 4F, 4F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(-2.1F, -1.9F, -2.8F));
        PartDefinition hornsBuds = head.addOrReplaceChild("horns_buds",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        hornsBuds.addOrReplaceChild("bud_left",
                CubeListBuilder.create()
                        .texOffs(20, 90).addBox(-1F, -1.9F, -1F, 2F, 2F, 2F)
                        .texOffs(210, 105).addBox(-0.4F, -2.9F, -0.2F, 1F, 1F, 1F),
                PartPose.offset(1.6F, 0F, 0F));
        hornsBuds.addOrReplaceChild("bud_right",
                CubeListBuilder.create()
                        .texOffs(28, 90).addBox(-1F, -1.9F, -1F, 2F, 2F, 2F)
                        .texOffs(214, 105).addBox(-0.6F, -2.9F, -0.2F, 1F, 1F, 1F),
                PartPose.offset(-1.6F, 0F, 0F));
        PartDefinition hornsGrown = head.addOrReplaceChild("horns_grown",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition grownLeft = hornsGrown.addOrReplaceChild("grown_left",
                CubeListBuilder.create()
                        .texOffs(88, 69).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.2F, 0F, -0.17453F, 0F, 0.17453F));
        PartDefinition grownRight = hornsGrown.addOrReplaceChild("grown_right",
                CubeListBuilder.create()
                        .texOffs(96, 69).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.2F, 0F, -0.17453F, 0F, -0.17453F));
        PartDefinition grownBendLeft = grownLeft.addOrReplaceChild("grown_bend_left",
                CubeListBuilder.create()
                        .texOffs(104, 69).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.66323F, 0F, 0.13963F));
        PartDefinition grownBendRight = grownRight.addOrReplaceChild("grown_bend_right",
                CubeListBuilder.create()
                        .texOffs(112, 69).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.66323F, 0F, -0.13963F));
        grownBendLeft.addOrReplaceChild("grown_tip_left",
                CubeListBuilder.create()
                        .texOffs(252, 85).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.6F, 0F, -0.73304F, 0F, 0.13963F));
        grownBendRight.addOrReplaceChild("grown_tip_right",
                CubeListBuilder.create()
                        .texOffs(36, 90).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.6F, 0F, -0.73304F, 0F, -0.13963F));
        PartDefinition markStruck = head.addOrReplaceChild("mark_struck",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition struckLeft = markStruck.addOrReplaceChild("struck_left",
                CubeListBuilder.create()
                        .texOffs(248, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.2F, 0F, 0F, 0F, 0.41888F));
        PartDefinition struckRight = markStruck.addOrReplaceChild("struck_right",
                CubeListBuilder.create()
                        .texOffs(0, 57).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.2F, 0F, 0F, 0F, -0.41888F));
        struckLeft.addOrReplaceChild("struck_up_left",
                CubeListBuilder.create()
                        .texOffs(8, 57).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(36, 98).addBox(-0.5F, -6.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, -0.59341F));
        struckRight.addOrReplaceChild("struck_up_right",
                CubeListBuilder.create()
                        .texOffs(12, 57).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(40, 98).addBox(-0.5F, -6.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, 0.59341F));
        struckLeft.addOrReplaceChild("struck_out_left",
                CubeListBuilder.create()
                        .texOffs(252, 63).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(44, 98).addBox(-0.5F, -5.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0.4F, -2.6F, 0F, 0F, 0F, 0.80285F));
        struckRight.addOrReplaceChild("struck_out_right",
                CubeListBuilder.create()
                        .texOffs(120, 69).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(48, 98).addBox(-0.5F, -5.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(-0.4F, -2.6F, 0F, 0F, 0F, -0.80285F));
        PartDefinition markShot = head.addOrReplaceChild("mark_shot",
                CubeListBuilder.create()
                        .texOffs(218, 105).addBox(-7F, -0.5F, -0.5F, 14F, 1F, 1F, new CubeDeformation(0.3F))
                        .texOffs(16, 57).addBox(-10F, -2.5F, -0.5F, 6F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(30, 57).addBox(-10F, -0.5F, -2.5F, 6F, 1F, 5F, new CubeDeformation(-0.1F))
                        .texOffs(124, 69).addBox(7F, -1.5F, -1F, 2F, 3F, 2F)
                        .texOffs(248, 105).addBox(9F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-0.6F, -8F, -2.6F, 0F, -0.41888F, 0.22689F));
        markShot.addOrReplaceChild("shot_stub",
                CubeListBuilder.create()
                        .texOffs(228, 35).addBox(-0.5F, -5F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.3F))
                        .texOffs(132, 69).addBox(-2.5F, -7.6F, -0.5F, 5F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(174, 16).addBox(-0.5F, -7.6F, -2.5F, 1F, 4F, 5F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(3F, 0.6F, 0.4F, -0.27925F, 0.34907F, 0.27925F));
        PartDefinition thread = head.addOrReplaceChild("thread",
                CubeListBuilder.create()
                        .texOffs(52, 98).addBox(-1F, -0.6F, -1F, 2F, 1F, 2F, new CubeDeformation(0.32F))
                        .texOffs(0, 108).addBox(1.1F, -0.9F, -0.4F, 2F, 1F, 1F),
                PartPose.offset(1.6F, -5.2F, -2.4F));
        PartDefinition threadEnd = thread.addOrReplaceChild("thread_end",
                CubeListBuilder.create()
                        .texOffs(40, 90).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(2.75F, 0F, 0.17F, 0F, 0F, -0.24435F));
        thread.addOrReplaceChild("bead",
                CubeListBuilder.create()
                        .texOffs(44, 90).addBox(-1F, -0.4F, -1F, 2F, 2F, 2F),
                PartPose.offset(2.9F, 0.9F, 0.2F));
        PartDefinition threadLow = threadEnd.addOrReplaceChild("thread_low",
                CubeListBuilder.create(),
                PartPose.offset(0F, 5.6F, 0F));
        threadEnd.addOrReplaceChild("bead_1",
                CubeListBuilder.create()
                        .texOffs(252, 105).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.28F)),
                PartPose.offset(0F, 2.4F, 0F));
        threadEnd.addOrReplaceChild("bead_2",
                CubeListBuilder.create()
                        .texOffs(6, 108).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 3.65F, 0F));
        threadEnd.addOrReplaceChild("bead_3",
                CubeListBuilder.create()
                        .texOffs(10, 108).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.28F)),
                PartPose.offset(0F, 4.9F, 0F));
        threadLow.addOrReplaceChild("bead_4",
                CubeListBuilder.create()
                        .texOffs(14, 108).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.55F, 0F));
        threadLow.addOrReplaceChild("bead_5",
                CubeListBuilder.create()
                        .texOffs(18, 108).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.28F)),
                PartPose.offset(0F, 1.8F, 0F));
        threadLow.addOrReplaceChild("bead_6",
                CubeListBuilder.create()
                        .texOffs(22, 108).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 3.05F, 0F));
        threadLow.addOrReplaceChild("bead_7",
                CubeListBuilder.create()
                        .texOffs(26, 108).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.28F)),
                PartPose.offset(0F, 4.3F, 0F));
        trunk.addOrReplaceChild("mark_blasted",
                CubeListBuilder.create()
                        .texOffs(92, 0).addBox(-5F, -7F, -9.6F, 10F, 9F, 3F)
                        .texOffs(120, 26).addBox(-6F, -5.6F, -9F, 12F, 6F, 2F)
                        .texOffs(118, 0).addBox(-5F, -7F, -0.4F, 10F, 9F, 3F)
                        .texOffs(148, 26).addBox(-6F, -5.6F, 0F, 12F, 6F, 2F)
                        .texOffs(186, 16).addBox(-4F, -5.6F, 2F, 8F, 7F, 2F)
                        .texOffs(0, 16).addBox(-4.6F, -0.4F, -6.8F, 9F, 3F, 7F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("mark_blasted_head",
                CubeListBuilder.create()
                        .texOffs(32, 16).addBox(-4.5F, -3.4F, -1.2F, 9F, 6F, 4F)
                        .texOffs(144, 69).addBox(-3F, -4.8F, -0.8F, 6F, 2F, 3F)
                        .texOffs(0, 43).addBox(-5.3F, -2F, -0.6F, 11F, 4F, 3F),
                PartPose.offset(0F, -5F, 0F));
        tail.addOrReplaceChild("mark_blasted_tail",
                CubeListBuilder.create()
                        .texOffs(176, 26).addBox(-2F, -2.4F, -2F, 4F, 4F, 4F),
                PartPose.offset(0F, -2F, 0.6F));
        trunk.addOrReplaceChild("bristles",
                CubeListBuilder.create()
                        .texOffs(60, 98).addBox(-2.8F, -2.6F, -3F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(60, 98).addBox(-0.5F, -2.6F, -3.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(60, 98).addBox(1.8F, -2.6F, -3F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(60, 98).addBox(-2.8F, -2.6F, 2F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(60, 98).addBox(-0.5F, -2.6F, 2.6F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(60, 98).addBox(1.8F, -2.6F, 2F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(60, 98).addBox(-1.6F, -2.6F, 3F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(60, 98).addBox(0.7F, -2.6F, -3.2F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(60, 98).addBox(-2.6F, 0.6F, -2.8F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(60, 98).addBox(1.6F, 0.6F, -1F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(60, 98).addBox(-2.4F, 0.6F, 0.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(60, 98).addBox(1.8F, 0.6F, 2.2F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(60, 98).addBox(-0.6F, 0.6F, -2.6F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(60, 98).addBox(-0.2F, 0.6F, 1.6F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(30, 108).addBox(-3.3F, -1.6F, -3.2F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(30, 108).addBox(-3.3F, 0.2F, -2.4F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(30, 108).addBox(-3.3F, 1.2F, -0.6F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(30, 108).addBox(-3.3F, 0.6F, 1.2F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(30, 108).addBox(-3.3F, -1.4F, 2.4F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(30, 108).addBox(-3.3F, 1F, 2.6F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(30, 108).addBox(1.3F, -1.6F, -3.2F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(30, 108).addBox(1.3F, 0.2F, -2.4F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(30, 108).addBox(1.3F, 1.2F, -0.6F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(30, 108).addBox(1.3F, 0.6F, 1.2F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(30, 108).addBox(1.3F, -1.4F, 2.4F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(30, 108).addBox(1.3F, 1F, 2.6F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(64, 98).addBox(-2.4F, -1.4F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(64, 98).addBox(-0.6F, -0.4F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(64, 98).addBox(1.4F, -1.6F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(64, 98).addBox(-1.6F, 1F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(64, 98).addBox(0.8F, 1.2F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(64, 98).addBox(-2.4F, -1.4F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(64, 98).addBox(-0.6F, -0.4F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(64, 98).addBox(1.4F, -1.6F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(64, 98).addBox(-1.6F, 1F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(64, 98).addBox(0.8F, 1.2F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, -1.6F, -3.5F));
        PartDefinition markFellFrontLeft = legFrontLeft.addOrReplaceChild("mark_fell_front_left",
                CubeListBuilder.create()
                        .texOffs(162, 69).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellFrontLeft.addOrReplaceChild("fell_wing_front_left",
                CubeListBuilder.create()
                        .texOffs(174, 69).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(52, 57).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(182, 69).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(1.4F, 0.4F, 0.2F, 0.20944F, 0.83776F, 0F));
        PartDefinition markFellFrontRight = legFrontRight.addOrReplaceChild("mark_fell_front_right",
                CubeListBuilder.create()
                        .texOffs(192, 69).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellFrontRight.addOrReplaceChild("fell_wing_front_right",
                CubeListBuilder.create()
                        .texOffs(204, 69).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(62, 57).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(212, 69).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-1.4F, 0.4F, 0.2F, 0.20944F, -0.83776F, 0F));
        PartDefinition markFellBackLeft = legBackLeft.addOrReplaceChild("mark_fell_back_left",
                CubeListBuilder.create()
                        .texOffs(222, 69).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellBackLeft.addOrReplaceChild("fell_wing_back_left",
                CubeListBuilder.create()
                        .texOffs(234, 69).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(72, 57).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(242, 69).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(1.4F, 0.4F, 0.2F, 0.20944F, 0.83776F, 0F));
        PartDefinition markFellBackRight = legBackRight.addOrReplaceChild("mark_fell_back_right",
                CubeListBuilder.create()
                        .texOffs(0, 75).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellBackRight.addOrReplaceChild("fell_wing_back_right",
                CubeListBuilder.create()
                        .texOffs(12, 75).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(82, 57).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(20, 75).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-1.4F, 0.4F, 0.2F, 0.20944F, -0.83776F, 0F));
        PartDefinition markWebbed = trunk.addOrReplaceChild("mark_webbed",
                CubeListBuilder.create()
                        .texOffs(36, 108).addBox(-3F, 3.4F, -6.9F, 6F, 1F, 1F, new CubeDeformation(-0.24F))
                        .texOffs(50, 108).addBox(-3F, 5F, 0.6F, 6F, 1F, 1F, new CubeDeformation(-0.24F))
                        .texOffs(192, 26).addBox(2.3F, 3.2F, -6F, 1F, 1F, 7F, new CubeDeformation(-0.24F))
                        .texOffs(208, 26).addBox(-3.3F, 4.4F, -6F, 1F, 1F, 7F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition webBehind = markWebbed.addOrReplaceChild("web_behind",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(2.2F, -3.6F, 0.6F, 0.069813F, 0.45379F, 0F));
        webBehind.addOrReplaceChild("web_behind_out_0",
                CubeListBuilder.create()
                        .texOffs(144, 0).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 11F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_0_0",
                CubeListBuilder.create()
                        .texOffs(70, 98).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 3.6F, 1.8859F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_0_1",
                CubeListBuilder.create()
                        .texOffs(52, 90).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 6.4F, 1.8859F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_0_2",
                CubeListBuilder.create()
                        .texOffs(30, 75).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 9.2F, 1.8859F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_out_1",
                CubeListBuilder.create()
                        .texOffs(58, 16).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 9F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.45379F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_1_0",
                CubeListBuilder.create()
                        .texOffs(76, 98).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -1.57814F, 3.23566F, 2.3396F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_1_1",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -2.80558F, 5.75228F, 2.3396F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_1_2",
                CubeListBuilder.create()
                        .texOffs(40, 75).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -4.03301F, 8.26891F, 2.3396F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_out_2",
                CubeListBuilder.create()
                        .texOffs(232, 0).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 10F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.90757F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_2_0",
                CubeListBuilder.create()
                        .texOffs(82, 98).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -2.83684F, 2.21638F, 2.7934F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_2_1",
                CubeListBuilder.create()
                        .texOffs(68, 90).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -5.04327F, 3.94023F, 2.7934F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_2_2",
                CubeListBuilder.create()
                        .texOffs(50, 75).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -7.2497F, 5.66409F, 2.7934F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_out_3",
                CubeListBuilder.create()
                        .texOffs(168, 0).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 11F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.3614F, 0F, 0F));
        webBehind.addOrReplaceChild("web_spider",
                CubeListBuilder.create()
                        .texOffs(252, 69).addBox(-0.5F, -1F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(76, 90).addBox(-1F, 2.4F, -1F, 2F, 2F, 2F)
                        .texOffs(64, 108).addBox(-2F, 2.9F, -0.5F, 4F, 1F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(60, 75).addBox(-0.5F, 2.9F, -2F, 1F, 1F, 4F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, 0.6F, 10F));
        legFrontLeft.addOrReplaceChild("mark_webbed_front_left",
                CubeListBuilder.create()
                        .texOffs(70, 75).addBox(-1.5F, 1F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition markWebbedFrontRight = legFrontRight.addOrReplaceChild("mark_webbed_front_right",
                CubeListBuilder.create()
                        .texOffs(82, 75).addBox(-1.5F, 2F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        legBackLeft.addOrReplaceChild("mark_webbed_back_left",
                CubeListBuilder.create()
                        .texOffs(94, 75).addBox(-1.5F, 1F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        legBackRight.addOrReplaceChild("mark_webbed_back_right",
                CubeListBuilder.create()
                        .texOffs(106, 75).addBox(-1.5F, 2F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition webBefore = markWebbedFrontRight.addOrReplaceChild("web_before",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-1.2F, 0.8F, 0F, 0F, -1.2566F, 0F));
        webBefore.addOrReplaceChild("web_before_out_0",
                CubeListBuilder.create()
                        .texOffs(232, 35).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 6F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_across_0_0",
                CubeListBuilder.create()
                        .texOffs(74, 108).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 2.6F, 1.9342F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_across_0_1",
                CubeListBuilder.create()
                        .texOffs(84, 90).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 4.6F, 1.9342F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_out_1",
                CubeListBuilder.create()
                        .texOffs(118, 75).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 4F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.59341F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_across_1_0",
                CubeListBuilder.create()
                        .texOffs(78, 108).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -1.4539F, 2.1555F, 2.5276F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_across_1_1",
                CubeListBuilder.create()
                        .texOffs(92, 90).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -2.57229F, 3.81357F, 2.5276F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_out_2",
                CubeListBuilder.create()
                        .texOffs(92, 57).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 5F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.1868F, 0F, 0F));
        eyeLeft.addOrReplaceChild("mark_dark_left",
                CubeListBuilder.create()
                        .texOffs(28, 43).addBox(-1.55F, -2.2F, -2F, 4F, 4F, 3F)
                        .texOffs(88, 98).addBox(-0.5F, -4.1F, -1.5F, 1F, 2F, 1F)
                        .texOffs(82, 108).addBox(2.3F, -3.1F, -1.5F, 1F, 1F, 1F)
                        .texOffs(86, 108).addBox(3.2F, -4F, -1.5F, 1F, 1F, 1F)
                        .texOffs(90, 108).addBox(2.3F, -0.7F, -1.5F, 2F, 1F, 1F)
                        .texOffs(96, 108).addBox(2.3F, 1.7F, -1.5F, 1F, 1F, 1F)
                        .texOffs(100, 108).addBox(3.2F, 2.6F, -1.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        eyeLeft.addOrReplaceChild("mark_dizzy_left",
                CubeListBuilder.create()
                        .texOffs(104, 57).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F),
                PartPose.offset(0.6F, -0.1F, -2.1F));
        eyeLeft.addOrReplaceChild("mark_hungry_left",
                CubeListBuilder.create()
                        .texOffs(224, 26).addBox(-1.6F, -2.8F, -2.1F, 5F, 5F, 3F),
                PartPose.offset(0F, 0F, 0F));
        eyeRight.addOrReplaceChild("mark_dark_right",
                CubeListBuilder.create()
                        .texOffs(42, 43).addBox(-2.45F, -2.2F, -2F, 4F, 4F, 3F)
                        .texOffs(92, 98).addBox(-0.5F, -4.1F, -1.5F, 1F, 2F, 1F)
                        .texOffs(104, 108).addBox(-3.3F, -3.1F, -1.5F, 1F, 1F, 1F)
                        .texOffs(108, 108).addBox(-4.2F, -4F, -1.5F, 1F, 1F, 1F)
                        .texOffs(112, 108).addBox(-4.3F, -0.7F, -1.5F, 2F, 1F, 1F)
                        .texOffs(118, 108).addBox(-3.3F, 1.7F, -1.5F, 1F, 1F, 1F)
                        .texOffs(122, 108).addBox(-4.2F, 2.6F, -1.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        eyeRight.addOrReplaceChild("mark_dizzy_right",
                CubeListBuilder.create()
                        .texOffs(56, 43).addBox(-2.5F, -2.5F, -1F, 5F, 5F, 2F, new CubeDeformation(-0.4F)),
                PartPose.offset(-0.5F, 0.2F, -2F));
        eyeRight.addOrReplaceChild("mark_hungry_right",
                CubeListBuilder.create()
                        .texOffs(240, 26).addBox(-3.4F, -2.8F, -2.1F, 5F, 5F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition markThrown = head.addOrReplaceChild("mark_thrown",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2F));
        PartDefinition thrownLeft = markThrown.addOrReplaceChild("thrown_left",
                CubeListBuilder.create()
                        .texOffs(206, 16).addBox(-2F, -4F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(1.4F, 0.6F, 0F, 0F, 0F, 1.1519F));
        PartDefinition thrownRight = markThrown.addOrReplaceChild("thrown_right",
                CubeListBuilder.create()
                        .texOffs(222, 16).addBox(-2F, -4F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(-1.4F, 0.6F, 0F, 0F, 0F, -1.1519F));
        PartDefinition thrown0Left = thrownLeft.addOrReplaceChild("thrown_0_left",
                CubeListBuilder.create()
                        .texOffs(238, 16).addBox(-2F, -5F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.48869F, 0F, -1.0123F));
        PartDefinition thrown0Right = thrownRight.addOrReplaceChild("thrown_0_right",
                CubeListBuilder.create()
                        .texOffs(0, 26).addBox(-2F, -5F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.48869F, 0F, 1.0123F));
        PartDefinition thrown1Left = thrown0Left.addOrReplaceChild("thrown_1_left",
                CubeListBuilder.create()
                        .texOffs(16, 26).addBox(-2F, -5F, -2F, 4F, 5F, 4F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.90757F, 0F, 0.087266F));
        PartDefinition thrown1Right = thrown0Right.addOrReplaceChild("thrown_1_right",
                CubeListBuilder.create()
                        .texOffs(32, 26).addBox(-2F, -5F, -2F, 4F, 5F, 4F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.90757F, 0F, -0.087266F));
        PartDefinition thrown2Left = thrown1Left.addOrReplaceChild("thrown_2_left",
                CubeListBuilder.create()
                        .texOffs(0, 35).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.90757F, 0F, 0.087266F));
        PartDefinition thrown2Right = thrown1Right.addOrReplaceChild("thrown_2_right",
                CubeListBuilder.create()
                        .texOffs(12, 35).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.90757F, 0F, -0.087266F));
        PartDefinition thrown3Left = thrown2Left.addOrReplaceChild("thrown_3_left",
                CubeListBuilder.create()
                        .texOffs(24, 35).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.94248F, 0F, 0.087266F));
        PartDefinition thrown3Right = thrown2Right.addOrReplaceChild("thrown_3_right",
                CubeListBuilder.create()
                        .texOffs(36, 35).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.94248F, 0F, -0.087266F));
        PartDefinition thrown4Left = thrown3Left.addOrReplaceChild("thrown_4_left",
                CubeListBuilder.create()
                        .texOffs(116, 57).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.97738F, 0F, 0.087266F));
        PartDefinition thrown4Right = thrown3Right.addOrReplaceChild("thrown_4_right",
                CubeListBuilder.create()
                        .texOffs(124, 57).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.97738F, 0F, -0.087266F));
        PartDefinition thrown5Left = thrown4Left.addOrReplaceChild("thrown_5_left",
                CubeListBuilder.create()
                        .texOffs(132, 57).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.97738F, 0F, 0.087266F));
        PartDefinition thrown5Right = thrown4Right.addOrReplaceChild("thrown_5_right",
                CubeListBuilder.create()
                        .texOffs(140, 57).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.97738F, 0F, -0.087266F));
        thrown5Left.addOrReplaceChild("thrown_6_left",
                CubeListBuilder.create()
                        .texOffs(100, 90).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.76794F, 0F, 0.087266F));
        thrown5Right.addOrReplaceChild("thrown_6_right",
                CubeListBuilder.create()
                        .texOffs(104, 90).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.76794F, 0F, -0.087266F));
        PartDefinition markPricked = head.addOrReplaceChild("mark_pricked",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        markPricked.addOrReplaceChild("pricked_left",
                CubeListBuilder.create()
                        .texOffs(70, 43).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F)
                        .texOffs(128, 75).addBox(-1F, -6.5F, -1F, 2F, 3F, 2F)
                        .texOffs(126, 108).addBox(1.2F, -4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(108, 90).addBox(2.2F, -6F, -0.5F, 1F, 3F, 1F)
                        .texOffs(132, 108).addBox(-2.3F, -5F, -0.4F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(136, 108).addBox(-0.4F, -3.6F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(140, 108).addBox(-0.6F, -5.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(144, 108).addBox(1.1F, -1.9F, -0.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(1.7F, 0.3F, 0F, -0.10472F, 0F, 0.27925F));
        PartDefinition prickedRight = markPricked.addOrReplaceChild("pricked_right",
                CubeListBuilder.create()
                        .texOffs(82, 43).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F)
                        .texOffs(136, 75).addBox(-1F, -6.5F, -1F, 2F, 3F, 2F)
                        .texOffs(148, 108).addBox(-3.2F, -4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(112, 90).addBox(-3.2F, -6F, -0.5F, 1F, 3F, 1F)
                        .texOffs(154, 108).addBox(1.3F, -5F, -0.4F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(158, 108).addBox(-0.6F, -3.6F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(162, 108).addBox(-0.4F, -5.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(166, 108).addBox(-2.1F, -1.9F, -0.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(-1.7F, 0.3F, 0F, -0.10472F, 0F, -0.27925F));
        prickedRight.addOrReplaceChild("pricked_flower",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -6.5F, 0F));
        PartDefinition markTiferet = head.addOrReplaceChild("mark_tiferet",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition tiferetLeft = markTiferet.addOrReplaceChild("tiferet_left",
                CubeListBuilder.create()
                        .texOffs(94, 43).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(1.7F, 0.3F, 0F, -0.13963F, 0F, 0.27925F));
        PartDefinition tiferetRight = markTiferet.addOrReplaceChild("tiferet_right",
                CubeListBuilder.create()
                        .texOffs(106, 43).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-1.7F, 0.3F, 0F, -0.13963F, 0F, -0.27925F));
        PartDefinition tiferetBendLeft = tiferetLeft.addOrReplaceChild("tiferet_bend_left",
                CubeListBuilder.create()
                        .texOffs(168, 57).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, -0.59341F, 0F, 0.17453F));
        PartDefinition tiferetBendRight = tiferetRight.addOrReplaceChild("tiferet_bend_right",
                CubeListBuilder.create()
                        .texOffs(176, 57).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, -0.59341F, 0F, -0.17453F));
        tiferetBendLeft.addOrReplaceChild("tiferet_tip_left",
                CubeListBuilder.create()
                        .texOffs(144, 75).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, 0.5236F, 0F, -0.24435F));
        tiferetBendRight.addOrReplaceChild("tiferet_tip_right",
                CubeListBuilder.create()
                        .texOffs(148, 75).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, 0.5236F, 0F, 0.24435F));
        PartDefinition markWheel = head.addOrReplaceChild("mark_wheel",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5F, -9.4F, -2.9F, 0F, 0.24435F, -0.17453F));
        markWheel.addOrReplaceChild("wheel_rim",
                CubeListBuilder.create()
                        .texOffs(78, 16).addBox(-4.5F, -4.5F, -0.5F, 9F, 9F, 1F)
                        .texOffs(170, 108).addBox(-2.5F, -5.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(174, 108).addBox(2F, -5.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(178, 108).addBox(4.4F, -2.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(182, 108).addBox(4.5F, 1.6F, -0.5F, 1F, 1F, 1F)
                        .texOffs(186, 108).addBox(1.5F, 4.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(190, 108).addBox(-2.4F, 4.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(194, 108).addBox(-5.4F, 1.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(198, 108).addBox(-5.5F, -2.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        markWheel.addOrReplaceChild("wheel_eye",
                CubeListBuilder.create()
                        .texOffs(152, 75).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition markNetzach = head.addOrReplaceChild("mark_netzach",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition netzachLeft = markNetzach.addOrReplaceChild("netzach_left",
                CubeListBuilder.create()
                        .texOffs(184, 57).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(202, 108).addBox(0.8F, -2.6F, -0.5F, 2F, 1F, 1F)
                        .texOffs(208, 108).addBox(-0.5F, -3.4F, -2F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1.6F, 0.5F, 0F, -0.10472F, 0F, 0.5236F));
        PartDefinition netzachRight = markNetzach.addOrReplaceChild("netzach_right",
                CubeListBuilder.create()
                        .texOffs(192, 57).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(212, 108).addBox(-2.8F, -2.6F, -0.5F, 2F, 1F, 1F)
                        .texOffs(218, 108).addBox(-0.5F, -3.4F, -2F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-1.6F, 0.5F, 0F, -0.10472F, 0F, -0.5236F));
        PartDefinition netzachBendLeft = netzachLeft.addOrReplaceChild("netzach_bend_left",
                CubeListBuilder.create()
                        .texOffs(200, 57).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.12F))
                        .texOffs(222, 108).addBox(-2.4F, -2.2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(96, 98).addBox(-0.5F, -3F, 0.8F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, -0.73304F));
        PartDefinition netzachBendRight = netzachRight.addOrReplaceChild("netzach_bend_right",
                CubeListBuilder.create()
                        .texOffs(208, 57).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.12F))
                        .texOffs(228, 108).addBox(0.4F, -2.2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(102, 98).addBox(-0.5F, -3F, 0.8F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, 0.73304F));
        netzachBendLeft.addOrReplaceChild("netzach_arch_left",
                CubeListBuilder.create()
                        .texOffs(216, 57).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(234, 108).addBox(0.3F, -2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(108, 98).addBox(-0.5F, -3.6F, -2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.5236F, 0F, 1.117F));
        netzachBendRight.addOrReplaceChild("netzach_arch_right",
                CubeListBuilder.create()
                        .texOffs(220, 57).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(240, 108).addBox(-2.3F, -2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(114, 98).addBox(-0.5F, -3.6F, -2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.5236F, 0F, -1.117F));
        netzachLeft.addOrReplaceChild("netzach_shoot_left",
                CubeListBuilder.create()
                        .texOffs(162, 75).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(120, 98).addBox(-0.5F, -3F, 0.2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0.6F, -2F, 0F, 0.34907F, 0F, 0.90757F));
        netzachRight.addOrReplaceChild("netzach_shoot_right",
                CubeListBuilder.create()
                        .texOffs(166, 75).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(126, 98).addBox(-0.5F, -3F, 0.2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.6F, -2F, 0F, 0.34907F, 0F, -0.90757F));
        netzachBendRight.addOrReplaceChild("netzach_blossom",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-0.2F, -3.6F, -0.6F, 0.66323F, 0F, -0.069813F));
        PartDefinition markHod = trunk.addOrReplaceChild("mark_hod",
                CubeListBuilder.create()
                        .texOffs(98, 16).addBox(3.7F, -0.8F, -8.6F, 1F, 1F, 9F, new CubeDeformation(-0.2F))
                        .texOffs(118, 16).addBox(-4.7F, -0.8F, -8.6F, 1F, 1F, 9F, new CubeDeformation(-0.2F))
                        .texOffs(8, 110).addBox(-4.4F, -0.8F, -9.4F, 9F, 1F, 1F, new CubeDeformation(-0.2F))
                        .texOffs(28, 110).addBox(-4.4F, -0.8F, 1.2F, 9F, 1F, 1F, new CubeDeformation(-0.2F)),
                PartPose.offset(0F, 0F, 0F));
        markHod.addOrReplaceChild("hod_tag_1",
                CubeListBuilder.create()
                        .texOffs(182, 75).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(48, 110).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(52, 110).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(4.7F, -5F, -5F, -0.13963F, 1.5708F, -0.087266F));
        markHod.addOrReplaceChild("hod_tag_2",
                CubeListBuilder.create()
                        .texOffs(192, 75).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(56, 110).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(60, 110).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(4.6F, -0.6F, -6.6F, -0.24435F, 1.5708F, 0.10472F));
        markHod.addOrReplaceChild("hod_tag_3",
                CubeListBuilder.create()
                        .texOffs(202, 75).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(64, 110).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(68, 110).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(4.6F, -0.6F, -1.8F, -0.24435F, 1.5708F, -0.10472F));
        markHod.addOrReplaceChild("hod_tag_4",
                CubeListBuilder.create()
                        .texOffs(212, 75).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(72, 110).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(76, 110).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-4.7F, -5F, -4.6F, -0.13963F, -1.5708F, 0.087266F));
        markHod.addOrReplaceChild("hod_tag_5",
                CubeListBuilder.create()
                        .texOffs(222, 75).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(80, 110).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(84, 110).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-4.6F, -0.6F, -6.4F, -0.24435F, -1.5708F, -0.12217F));
        markHod.addOrReplaceChild("hod_tag_6",
                CubeListBuilder.create()
                        .texOffs(232, 75).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(88, 110).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(92, 110).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-4.6F, -0.6F, -1.6F, -0.24435F, -1.5708F, 0.10472F));
        markHod.addOrReplaceChild("hod_tag_7",
                CubeListBuilder.create()
                        .texOffs(242, 75).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(96, 110).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(100, 110).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-2F, -0.6F, 2F, -0.24435F, 3.1416F, 0.12217F));
        markHod.addOrReplaceChild("hod_tag_8",
                CubeListBuilder.create()
                        .texOffs(0, 80).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(104, 110).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(108, 110).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0.4F, -0.8F, -9.4F, -0.17453F, 0F, -0.087266F));
        markHod.addOrReplaceChild("hod_tag_9",
                CubeListBuilder.create()
                        .texOffs(244, 57).addBox(-2F, 2.8F, -0.5F, 4F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(112, 110).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(128, 90).addBox(-0.5F, 0.4F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(4.2F, -4.8F, -8.4F, -0.90757F, 0.83776F, 0F));
        markHod.addOrReplaceChild("hod_tag_10",
                CubeListBuilder.create()
                        .texOffs(0, 63).addBox(-2F, 2.8F, -0.5F, 4F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(116, 110).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(132, 90).addBox(-0.5F, 0.4F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-4.2F, -4.8F, -8.2F, -0.90757F, -0.83776F, 0F));
        markHod.addOrReplaceChild("hod_tag_11",
                CubeListBuilder.create()
                        .texOffs(10, 63).addBox(-2F, 2.8F, -0.5F, 4F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(120, 110).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(136, 90).addBox(-0.5F, 0.4F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(3.4F, -4.8F, 1.4F, -0.97738F, 2.4086F, 0F));
        markHod.addOrReplaceChild("hod_tag_12",
                CubeListBuilder.create()
                        .texOffs(20, 63).addBox(-2F, 2.8F, -0.5F, 4F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(124, 110).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(140, 90).addBox(-0.5F, 0.4F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-3.4F, -4.8F, 1.4F, -0.87266F, -2.4086F, 0F));
        eyeRight.addOrReplaceChild("mark_yesod",
                CubeListBuilder.create()
                        .texOffs(118, 43).addBox(-2.5F, -2.5F, -1F, 5F, 5F, 2F),
                PartPose.offset(-0.5F, 0F, -1.3F));
        PartDefinition markDrowned = trunk.addOrReplaceChild("mark_drowned",
                CubeListBuilder.create()
                        .texOffs(140, 98).addBox(-4.6F, -6.9F, -1F, 9F, 1F, 2F)
                        .texOffs(162, 98).addBox(-4.4F, -6.8F, 2.6F, 9F, 1F, 2F)
                        .texOffs(132, 43).addBox(-1F, -7.7F, -2F, 1F, 1F, 6F)
                        .texOffs(10, 80).addBox(1.4F, -7.7F, -1F, 1F, 1F, 4F)
                        .texOffs(192, 0).addBox(4.5F, -6.6F, -1.4F, 1F, 10F, 2F)
                        .texOffs(246, 35).addBox(4.2F, -3F, 4.6F, 1F, 5F, 2F)
                        .texOffs(48, 26).addBox(4.6F, -6.4F, 2.8F, 1F, 7F, 2F)
                        .texOffs(138, 16).addBox(-5.5F, -6.6F, -1F, 1F, 8F, 2F)
                        .texOffs(54, 26).addBox(-5.2F, -4F, 4.6F, 1F, 7F, 2F)
                        .texOffs(198, 0).addBox(-5.6F, -6.4F, 2.8F, 1F, 10F, 2F)
                        .texOffs(48, 35).addBox(3.7F, -4F, -4.6F, 1F, 6F, 2F)
                        .texOffs(146, 43).addBox(-4.7F, -4F, -4.6F, 1F, 5F, 2F),
                PartPose.offset(0F, 0F, -4F));
        markDrowned.addOrReplaceChild("drowned_drip",
                CubeListBuilder.create()
                        .texOffs(144, 90).addBox(2.8F, 2.4F, -2.4F, 1F, 3F, 1F, new CubeDeformation(0.1F))
                        .texOffs(184, 98).addBox(-3.4F, 2.4F, 1.2F, 1F, 2F, 1F, new CubeDeformation(0.1F))
                        .texOffs(148, 90).addBox(0.4F, 2.4F, 3.4F, 1F, 3F, 1F, new CubeDeformation(0.1F))
                        .texOffs(188, 98).addBox(-1.6F, 2.4F, -3.4F, 1F, 2F, 1F, new CubeDeformation(0.1F))
                        .texOffs(192, 98).addBox(1.6F, 2.4F, 0.6F, 1F, 2F, 1F, new CubeDeformation(0.1F))
                        .texOffs(152, 90).addBox(-3F, 2.4F, -1.6F, 1F, 3F, 1F, new CubeDeformation(0.1F))
                        .texOffs(196, 98).addBox(3F, 2.4F, 2.6F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, 0F, 0F));
        markDrowned.addOrReplaceChild("drowned_bone",
                CubeListBuilder.create()
                        .texOffs(152, 43).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F)
                        .texOffs(156, 90).addBox(-0.5F, -1.5F, 0.4F, 1F, 3F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(252, 75).addBox(-0.5F, -2F, 2.2F, 1F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(160, 90).addBox(-0.5F, -1.5F, 4F, 1F, 3F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(200, 98).addBox(-0.5F, -1.5F, 5.4F, 1F, 1F, 2F)
                        .texOffs(206, 98).addBox(-0.5F, 0.5F, 5.4F, 1F, 1F, 2F)
                        .texOffs(164, 90).addBox(-1F, -1.2F, -2F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-0.6F, -7.2F, 2.4F, 0.48869F, 0.41888F, 0F));
        markDrowned.addOrReplaceChild("drowned_star",
                CubeListBuilder.create()
                        .texOffs(128, 110).addBox(-2.5F, 0F, -0.5F, 5F, 1F, 1F)
                        .texOffs(30, 63).addBox(-0.5F, 0F, -2.5F, 1F, 1F, 5F)
                        .texOffs(212, 98).addBox(-1F, -0.4F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(3.4F, -7.2F, -0.6F, -0.24435F, 0.34907F, 0.45379F));
        trunk.addOrReplaceChild("mark_frozen",
                CubeListBuilder.create()
                        .texOffs(220, 98).addBox(-3.2F, 1.8F, -5F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(172, 90).addBox(-2.4F, 1.8F, -2.6F, 1F, 3F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(176, 90).addBox(2.4F, 1.8F, -4F, 1F, 3F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(224, 98).addBox(1.9F, 1.8F, -1F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(228, 98).addBox(-1.6F, 1.8F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(232, 98).addBox(-2F, -6.6F, -0.4F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        jaw.addOrReplaceChild("mark_frozen_beard",
                CubeListBuilder.create()
                        .texOffs(180, 90).addBox(-1.5F, 0F, -1F, 3F, 2F, 2F)
                        .texOffs(190, 90).addBox(-1.6F, 1.8F, -0.8F, 1F, 3F, 1F)
                        .texOffs(42, 63).addBox(-0.4F, 1.8F, -0.9F, 1F, 5F, 1F)
                        .texOffs(244, 98).addBox(0.8F, 1.8F, -0.6F, 1F, 2F, 1F),
                PartPose.offset(0F, 1F, -1F));
        legFrontLeft.addOrReplaceChild("mark_binah_front_left",
                CubeListBuilder.create()
                        .texOffs(194, 90).addBox(-1.5F, 0.7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.2F))
                        .texOffs(206, 90).addBox(0.4F, 1.6F, -1.9F, 1F, 3F, 1F)
                        .texOffs(248, 98).addBox(1F, 1.6F, 0.4F, 1F, 2F, 1F)
                        .texOffs(140, 110).addBox(-1.6F, 1.6F, 1F, 1F, 1F, 1F)
                        .texOffs(210, 90).addBox(0.2F, -0.4F, -1.6F, 2F, 2F, 2F, new CubeDeformation(-0.3F)),
                PartPose.offset(0F, 0F, 0F));
        legFrontLeft.addOrReplaceChild("mark_mauled_front_left",
                CubeListBuilder.create()
                        .texOffs(166, 43).addBox(-2F, 1.1F, -2F, 4F, 3F, 4F, new CubeDeformation(-0.1F))
                        .texOffs(218, 90).addBox(0.3F, -0.1F, -1F, 2F, 2F, 2F)
                        .texOffs(252, 98).addBox(-1.6F, 1.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(0, 102).addBox(0.6F, 1.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(4, 102).addBox(1.2F, 1.6F, -1.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(8, 102).addBox(1.2F, 1.6F, 0.7F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        legFrontRight.addOrReplaceChild("mark_binah_front_right",
                CubeListBuilder.create()
                        .texOffs(226, 90).addBox(-1.5F, 0.7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.2F))
                        .texOffs(12, 102).addBox(-1.4F, 1.6F, -1.9F, 1F, 2F, 1F)
                        .texOffs(238, 90).addBox(-2F, 1.6F, -0.9F, 1F, 3F, 1F)
                        .texOffs(16, 102).addBox(0.6F, 1.6F, 1F, 1F, 2F, 1F)
                        .texOffs(242, 90).addBox(-2.2F, -0.4F, 0.2F, 2F, 2F, 2F, new CubeDeformation(-0.3F)),
                PartPose.offset(0F, 0F, 0F));
        legFrontRight.addOrReplaceChild("mark_mauled_front_right",
                CubeListBuilder.create()
                        .texOffs(54, 35).addBox(-2F, 0.1F, -2F, 4F, 4F, 4F, new CubeDeformation(-0.1F))
                        .texOffs(0, 94).addBox(-2.3F, -1.1F, -1F, 2F, 2F, 2F)
                        .texOffs(20, 102).addBox(-1.6F, 0.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 102).addBox(0.6F, 0.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(28, 102).addBox(-2.2F, 0.6F, -1.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(32, 102).addBox(-2.2F, 0.6F, 0.7F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        legBackLeft.addOrReplaceChild("mark_binah_back_left",
                CubeListBuilder.create()
                        .texOffs(8, 94).addBox(-1.5F, 0.7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.2F))
                        .texOffs(36, 102).addBox(0.4F, 1.6F, -1.9F, 1F, 2F, 1F)
                        .texOffs(250, 90).addBox(1F, 1.6F, 0.8F, 1F, 3F, 1F)
                        .texOffs(40, 102).addBox(-1.6F, 1.6F, 1F, 1F, 2F, 1F)
                        .texOffs(20, 94).addBox(0.2F, -0.4F, -0.4F, 2F, 2F, 2F, new CubeDeformation(-0.3F)),
                PartPose.offset(0F, 0F, 0F));
        legBackLeft.addOrReplaceChild("mark_mauled_back_left",
                CubeListBuilder.create()
                        .texOffs(70, 35).addBox(-2F, 0.1F, -2F, 4F, 4F, 4F, new CubeDeformation(-0.1F))
                        .texOffs(28, 94).addBox(0.3F, -1.1F, -1F, 2F, 2F, 2F)
                        .texOffs(44, 102).addBox(-1.6F, 0.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(48, 102).addBox(0.6F, 0.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(52, 102).addBox(1.2F, 0.6F, -1.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(56, 102).addBox(1.2F, 0.6F, 0.7F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        legBackRight.addOrReplaceChild("mark_binah_back_right",
                CubeListBuilder.create()
                        .texOffs(36, 94).addBox(-1.5F, 0.7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.2F))
                        .texOffs(48, 94).addBox(-1.4F, 1.6F, -1.9F, 1F, 3F, 1F)
                        .texOffs(60, 102).addBox(-2F, 1.6F, -0.2F, 1F, 2F, 1F)
                        .texOffs(144, 110).addBox(0.6F, 1.6F, 1F, 1F, 1F, 1F)
                        .texOffs(52, 94).addBox(-2.2F, -0.4F, -1.2F, 2F, 2F, 2F, new CubeDeformation(-0.3F)),
                PartPose.offset(0F, 0F, 0F));
        legBackRight.addOrReplaceChild("mark_mauled_back_right",
                CubeListBuilder.create()
                        .texOffs(182, 43).addBox(-2F, 1.1F, -2F, 4F, 3F, 4F, new CubeDeformation(-0.1F))
                        .texOffs(60, 94).addBox(-2.3F, -0.1F, -1F, 2F, 2F, 2F)
                        .texOffs(64, 102).addBox(-1.6F, 1.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(68, 102).addBox(0.6F, 1.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(72, 102).addBox(-2.2F, 1.6F, -1.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(76, 102).addBox(-2.2F, 1.6F, 0.7F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        trunk.addOrReplaceChild("mark_chesed",
                CubeListBuilder.create()
                        .texOffs(68, 94).addBox(-2.6F, -6.8F, -0.4F, 4F, 2F, 2F)
                        .texOffs(80, 94).addBox(1.4F, -5.4F, -8F, 3F, 2F, 2F)
                        .texOffs(20, 80).addBox(-4.8F, -2F, -8.4F, 2F, 3F, 2F)
                        .texOffs(28, 80).addBox(3.4F, -0.6F, -0.8F, 2F, 3F, 2F)
                        .texOffs(46, 63).addBox(-4.8F, 0F, -3.4F, 1F, 3F, 3F)
                        .texOffs(80, 102).addBox(-1.2F, -8.4F, 0.2F, 1F, 2F, 1F)
                        .texOffs(84, 102).addBox(-1.7F, -9.2F, -0.3F, 2F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition cloud = root.addOrReplaceChild("cloud",
                CubeListBuilder.create()
                        .texOffs(198, 43).addBox(-4F, -2F, -2.5F, 8F, 2F, 5F)
                        .texOffs(54, 63).addBox(-2.5F, -3.5F, -2F, 5F, 2F, 4F)
                        .texOffs(90, 94).addBox(-5F, -1.4F, -1.5F, 10F, 1F, 3F)
                        .texOffs(92, 102).addBox(0.4F, -4.2F, -0.8F, 2F, 1F, 2F),
                PartPose.offset(0F, 3.5F, 3F));
        cloud.addOrReplaceChild("cloud_rain",
                CubeListBuilder.create()
                        .texOffs(252, 35).addBox(-3.6F, 0F, -1.6F, 1F, 6F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(224, 43).addBox(-1.4F, 0F, 0.8F, 1F, 6F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(228, 43).addBox(0.6F, 0F, -1.4F, 1F, 6F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(232, 43).addBox(2.6F, 0F, 0.6F, 1F, 6F, 1F, new CubeDeformation(-0.28F)),
                PartPose.offset(0F, 0.4F, 0F));
        PartDefinition markChokmah = head.addOrReplaceChild("mark_chokmah",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-2F, -2.5F, -0.7F, 4F, 5F, 1F),
                PartPose.offset(0F, -5F, -5.4F));
        markChokmah.addOrReplaceChild("chokmah_speck",
                CubeListBuilder.create()
                        .texOffs(116, 94).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 1F, new CubeDeformation(-0.2F))
                        .texOffs(148, 110).addBox(-0.5F, -0.5F, -0.4F, 1F, 1F, 1F),
                PartPose.offset(0.5F, 0F, -0.95F));
        PartDefinition ladenHorns = head.addOrReplaceChild("laden_horns",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        ladenHorns.addOrReplaceChild("laden_horn_1",
                CubeListBuilder.create()
                        .texOffs(236, 43).addBox(-1F, -5F, -1F, 2F, 5F, 2F)
                        .texOffs(100, 102).addBox(-0.5F, -6.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, 0.4F, -0.9F));
        ladenHorns.addOrReplaceChild("laden_horn_2",
                CubeListBuilder.create()
                        .texOffs(82, 63).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(104, 102).addBox(-0.5F, -5.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1.9F, 0.4F, -0.6F, -0.069813F, 0F, 0.31416F));
        ladenHorns.addOrReplaceChild("laden_horn_3",
                CubeListBuilder.create()
                        .texOffs(90, 63).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(108, 102).addBox(-0.5F, -5.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1.9F, 0.4F, -0.6F, -0.069813F, 0F, -0.31416F));
        ladenHorns.addOrReplaceChild("laden_horn_4",
                CubeListBuilder.create()
                        .texOffs(36, 80).addBox(-1F, -3F, -1F, 2F, 3F, 2F)
                        .texOffs(112, 102).addBox(-0.5F, -4.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(3.2F, 0.4F, 0.9F, -0.20944F, 0F, 0.69813F));
        ladenHorns.addOrReplaceChild("laden_horn_5",
                CubeListBuilder.create()
                        .texOffs(44, 80).addBox(-1F, -3F, -1F, 2F, 3F, 2F)
                        .texOffs(116, 102).addBox(-0.5F, -4.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-3.2F, 0.4F, 0.9F, -0.20944F, 0F, -0.69813F));
        ladenHorns.addOrReplaceChild("laden_horn_6",
                CubeListBuilder.create()
                        .texOffs(52, 80).addBox(-1F, -3F, -1F, 2F, 3F, 2F)
                        .texOffs(120, 102).addBox(-0.5F, -4.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1.8F, 0.4F, 2.6F, -0.62832F, 0F, 0.34907F));
        ladenHorns.addOrReplaceChild("laden_horn_7",
                CubeListBuilder.create()
                        .texOffs(60, 80).addBox(-1F, -3F, -1F, 2F, 3F, 2F)
                        .texOffs(124, 102).addBox(-0.5F, -4.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1.8F, 0.4F, 2.6F, -0.62832F, 0F, -0.34907F));
        PartDefinition ladenEyes = head.addOrReplaceChild("laden_eyes",
                CubeListBuilder.create()
                        .texOffs(128, 102).addBox(-3F, 0F, -7.3F, 6F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        ladenEyes.addOrReplaceChild("laden_eye_1",
                CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(142, 102).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, -5.3F, -5.2F));
        ladenEyes.addOrReplaceChild("laden_eye_2",
                CubeListBuilder.create()
                        .texOffs(14, 50).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(148, 102).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(2.9F, -4.9F, -4.7F, 0F, -0.10472F, 0.17453F));
        ladenEyes.addOrReplaceChild("laden_eye_3",
                CubeListBuilder.create()
                        .texOffs(28, 50).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(154, 102).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(-2.9F, -4.9F, -4.7F, 0F, 0.10472F, -0.17453F));
        ladenEyes.addOrReplaceChild("laden_eye_4",
                CubeListBuilder.create()
                        .texOffs(42, 50).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(160, 102).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(3.2F, 1.1F, -4.6F, 0F, -0.13963F, -0.13963F));
        ladenEyes.addOrReplaceChild("laden_eye_5",
                CubeListBuilder.create()
                        .texOffs(56, 50).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(166, 102).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(-3.2F, 1.1F, -4.6F, 0F, 0.13963F, 0.13963F));
        PartDefinition hornsOld = head.addOrReplaceChild("horns_old",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.2F));
        PartDefinition oldHornLeft = hornsOld.addOrReplaceChild("old_horn_left",
                CubeListBuilder.create()
                        .texOffs(244, 43).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(1.7F, 0.6F, 0F, -0.48869F, 0F, 0.24435F));
        PartDefinition oldHorn1Left = oldHornLeft.addOrReplaceChild("old_horn_1_left",
                CubeListBuilder.create()
                        .texOffs(70, 50).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, 0.087266F));
        PartDefinition oldHorn2Left = oldHorn1Left.addOrReplaceChild("old_horn_2_left",
                CubeListBuilder.create()
                        .texOffs(98, 63).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, 0.087266F));
        PartDefinition oldHorn3Left = oldHorn2Left.addOrReplaceChild("old_horn_3_left",
                CubeListBuilder.create()
                        .texOffs(106, 63).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, 0.087266F));
        oldHorn3Left.addOrReplaceChild("old_horn_4_left",
                CubeListBuilder.create()
                        .texOffs(68, 80).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.27925F, 0F, 0.087266F));
        PartDefinition oldHornRight = hornsOld.addOrReplaceChild("old_horn_right",
                CubeListBuilder.create()
                        .texOffs(82, 50).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-1.7F, 0.6F, 0F, -0.48869F, 0F, -0.24435F));
        PartDefinition oldHorn1Right = oldHornRight.addOrReplaceChild("old_horn_1_right",
                CubeListBuilder.create()
                        .texOffs(94, 50).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, -0.087266F));
        PartDefinition oldHorn2Right = oldHorn1Right.addOrReplaceChild("old_horn_2_right",
                CubeListBuilder.create()
                        .texOffs(114, 63).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, -0.087266F));
        oldHorn2Right.addOrReplaceChild("old_horn_3_right",
                CubeListBuilder.create()
                        .texOffs(122, 63).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, -0.087266F));
        PartDefinition bell = trunk.addOrReplaceChild("bell",
                CubeListBuilder.create()
                        .texOffs(124, 94).addBox(-3.5F, -0.5F, -0.6F, 7F, 1F, 3F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -2.4F, -8.6F));
        bell.addOrReplaceChild("bell_swings",
                CubeListBuilder.create()
                        .texOffs(152, 110).addBox(-0.5F, 0F, -0.4F, 1F, 1F, 1F)
                        .texOffs(72, 80).addBox(-1.5F, 0.8F, -1.4F, 3F, 2F, 3F)
                        .texOffs(84, 80).addBox(-2F, 2.6F, -1.9F, 4F, 1F, 4F)
                        .texOffs(156, 110).addBox(-0.5F, 3.4F, -0.4F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.4F, -0.5F));
        jaw.addOrReplaceChild("beard_old",
                CubeListBuilder.create()
                        .texOffs(130, 63).addBox(-1.5F, 0F, -1F, 3F, 4F, 2F)
                        .texOffs(100, 80).addBox(-1F, 3F, -0.6F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 0.8F, -1.2F, -0.13963F, 0F, 0F));
        head.addOrReplaceChild("brows_old",
                CubeListBuilder.create()
                        .texOffs(172, 102).addBox(1F, -0.6F, -0.8F, 4F, 1F, 2F)
                        .texOffs(144, 94).addBox(3.6F, -0.1F, -0.6F, 1F, 2F, 2F)
                        .texOffs(184, 102).addBox(-4.6F, -0.6F, -0.8F, 4F, 1F, 2F)
                        .texOffs(150, 94).addBox(-4.6F, -0.1F, -0.6F, 1F, 2F, 2F),
                PartPose.offset(0F, -4F, -5.4F));
        ownHorns(head);
        elder(jaw, head, trunk);
        quilt(blanket);
        ripe(earTipLeft, earTipRight, tail, trunk, head);
        return LayerDefinition.create(mesh, 256, 128);
    }

    private static void ownHorns(PartDefinition head) {
        PartDefinition hornsProngs = head.addOrReplaceChild("horns_prongs",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornProngs1Left = hornsProngs.addOrReplaceChild("horn_prongs_1_left",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.5F)),
                PartPose.offsetAndRotation(1.6F, 0.4F, -0.2F, 0.79363F, -0.064372F, 0.15337F));
        PartDefinition hornProngs1Right = hornsProngs.addOrReplaceChild("horn_prongs_1_right",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.5F)),
                PartPose.offsetAndRotation(-1.6F, 0.4F, -0.2F, 0.79363F, 0.064372F, -0.15337F));
        hornProngs1Left.addOrReplaceChild("dress_thrown_prongs_1_left",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.4F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.15F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs1Right.addOrReplaceChild("dress_thrown_prongs_1_right",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.4F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.15F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs1Left.addOrReplaceChild("dress_pricked_prongs_1_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 1.3F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-2.3F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(1.3F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs1Right.addOrReplaceChild("dress_pricked_prongs_1_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 1.3F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(1.3F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-2.3F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs1Left.addOrReplaceChild("dress_netzach_prongs_1_left",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.92F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.6F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.6F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornProngs1Right.addOrReplaceChild("dress_netzach_prongs_1_right",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.92F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.6F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.6F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornProngsEnd1Left = hornProngs1Left.addOrReplaceChild("horn_prongs_end_1_left",
                CubeListBuilder.create()
                        .texOffs(196, 102).addBox(-1F, -0.7F, -1F, 2F, 1F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -3.93573F, 0F));
        PartDefinition hornProngsEnd1Right = hornProngs1Right.addOrReplaceChild("horn_prongs_end_1_right",
                CubeListBuilder.create()
                        .texOffs(196, 102).addBox(-1F, -0.7F, -1F, 2F, 1F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -3.93573F, 0F));
        hornProngsEnd1Left.addOrReplaceChild("dress_struck_prongs_1_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngsEnd1Right.addOrReplaceChild("dress_struck_prongs_1_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngsEnd1Right.addOrReplaceChild("dress_pricked_prongs_flower_1",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornProngsEnd1Right.addOrReplaceChild("dress_netzach_prongs_blossom_1",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornProngs2Left = hornProngs1Left.addOrReplaceChild("horn_prongs_2_left",
                CubeListBuilder.create()
                        .texOffs(156, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.4F)),
                PartPose.offsetAndRotation(0F, -3.93573F, 0F, 0.09408F, -0.0035323F, 0.075F));
        PartDefinition hornProngs2Right = hornProngs1Right.addOrReplaceChild("horn_prongs_2_right",
                CubeListBuilder.create()
                        .texOffs(156, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.4F)),
                PartPose.offsetAndRotation(0F, -3.93573F, 0F, 0.09408F, 0.0035323F, -0.075F));
        hornProngs2Left.addOrReplaceChild("dress_thrown_prongs_2_left",
                CubeListBuilder.create()
                        .texOffs(122, 80).addBox(-1.5F, -1.8F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.3F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs2Right.addOrReplaceChild("dress_thrown_prongs_2_right",
                CubeListBuilder.create()
                        .texOffs(122, 80).addBox(-1.5F, -1.8F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.3F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs2Left.addOrReplaceChild("dress_pricked_prongs_2_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-2.2F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -2.2F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs2Right.addOrReplaceChild("dress_pricked_prongs_2_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(1.2F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -2.2F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs2Left.addOrReplaceChild("dress_netzach_prongs_2_left",
                CubeListBuilder.create()
                        .texOffs(164, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.82F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornProngs2Right.addOrReplaceChild("dress_netzach_prongs_2_right",
                CubeListBuilder.create()
                        .texOffs(164, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.82F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornProngsEnd2Left = hornProngs2Left.addOrReplaceChild("horn_prongs_end_2_left",
                CubeListBuilder.create()
                        .texOffs(196, 102).addBox(-1F, -0.7F, -1F, 2F, 1F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -1.82483F, 0F));
        PartDefinition hornProngsEnd2Right = hornProngs2Right.addOrReplaceChild("horn_prongs_end_2_right",
                CubeListBuilder.create()
                        .texOffs(196, 102).addBox(-1F, -0.7F, -1F, 2F, 1F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -1.82483F, 0F));
        hornProngsEnd2Left.addOrReplaceChild("dress_struck_prongs_2_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngsEnd2Right.addOrReplaceChild("dress_struck_prongs_2_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngsEnd2Right.addOrReplaceChild("dress_pricked_prongs_flower_2",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornProngsEnd2Right.addOrReplaceChild("dress_netzach_prongs_blossom_2",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornProngs3Left = hornProngs2Left.addOrReplaceChild("horn_prongs_3_left",
                CubeListBuilder.create()
                        .texOffs(156, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -1.82483F, 0F, -6.5919e-17F, -5.5511e-17F, 8.3267e-17F));
        PartDefinition hornProngs3Right = hornProngs2Right.addOrReplaceChild("horn_prongs_3_right",
                CubeListBuilder.create()
                        .texOffs(156, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -1.82483F, 0F, -6.5919e-17F, 5.5511e-17F, -8.3267e-17F));
        hornProngs3Left.addOrReplaceChild("dress_thrown_prongs_3_left",
                CubeListBuilder.create()
                        .texOffs(122, 80).addBox(-1.5F, -1.8F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.15F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs3Right.addOrReplaceChild("dress_thrown_prongs_3_right",
                CubeListBuilder.create()
                        .texOffs(122, 80).addBox(-1.5F, -1.8F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.15F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs3Left.addOrReplaceChild("dress_pricked_prongs_3_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -2.05F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(1.05F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs3Right.addOrReplaceChild("dress_pricked_prongs_3_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -2.05F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-2.05F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs3Left.addOrReplaceChild("dress_netzach_prongs_3_left",
                CubeListBuilder.create()
                        .texOffs(164, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.67F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.35F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornProngs3Right.addOrReplaceChild("dress_netzach_prongs_3_right",
                CubeListBuilder.create()
                        .texOffs(164, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.67F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.35F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornProngsEnd3Left = hornProngs3Left.addOrReplaceChild("horn_prongs_end_3_left",
                CubeListBuilder.create()
                        .texOffs(196, 102).addBox(-1F, -0.7F, -1F, 2F, 1F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -1.82483F, 0F));
        PartDefinition hornProngsEnd3Right = hornProngs3Right.addOrReplaceChild("horn_prongs_end_3_right",
                CubeListBuilder.create()
                        .texOffs(196, 102).addBox(-1F, -0.7F, -1F, 2F, 1F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -1.82483F, 0F));
        hornProngsEnd3Left.addOrReplaceChild("dress_struck_prongs_3_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngsEnd3Right.addOrReplaceChild("dress_struck_prongs_3_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngsEnd3Right.addOrReplaceChild("dress_pricked_prongs_flower_3",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornProngsEnd3Right.addOrReplaceChild("dress_netzach_prongs_blossom_3",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornProngs4Left = hornProngs3Left.addOrReplaceChild("horn_prongs_4_left",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -1.82483F, 0F, 0.0052261F, 1.2334e-05F, -0.00472F));
        PartDefinition hornProngs4Right = hornProngs3Right.addOrReplaceChild("horn_prongs_4_right",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -1.82483F, 0F, 0.0052261F, -1.2334e-05F, 0.00472F));
        hornProngs4Left.addOrReplaceChild("dress_thrown_prongs_4_left",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F)
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.25F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs4Right.addOrReplaceChild("dress_thrown_prongs_4_right",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F)
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.25F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs4Left.addOrReplaceChild("dress_pricked_prongs_4_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.9F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.9F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs4Right.addOrReplaceChild("dress_pricked_prongs_4_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.9F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.9F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngs4Left.addOrReplaceChild("dress_netzach_prongs_4_left",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.52F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.2F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornProngs4Right.addOrReplaceChild("dress_netzach_prongs_4_right",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.52F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.2F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornProngsEnd4Left = hornProngs4Left.addOrReplaceChild("horn_prongs_end_4_left",
                CubeListBuilder.create()
                        .texOffs(196, 102).addBox(-1F, -0.7F, -1F, 2F, 1F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -2.33452F, 0F));
        PartDefinition hornProngsEnd4Right = hornProngs4Right.addOrReplaceChild("horn_prongs_end_4_right",
                CubeListBuilder.create()
                        .texOffs(196, 102).addBox(-1F, -0.7F, -1F, 2F, 1F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -2.33452F, 0F));
        hornProngsEnd4Left.addOrReplaceChild("dress_struck_prongs_4_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngsEnd4Right.addOrReplaceChild("dress_struck_prongs_4_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornProngsEnd4Right.addOrReplaceChild("dress_pricked_prongs_flower_4",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornProngsEnd4Right.addOrReplaceChild("dress_netzach_prongs_blossom_4",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornsSpires = head.addOrReplaceChild("horns_spires",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornSpires1Left = hornsSpires.addOrReplaceChild("horn_spires_1_left",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(1.9F, 0.4F, 0F));
        PartDefinition hornSpires1Right = hornsSpires.addOrReplaceChild("horn_spires_1_right",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(-1.9F, 0.4F, 0F));
        hornSpires1Left.addOrReplaceChild("dress_thrown_spires_1_left",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.15F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.15F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires1Right.addOrReplaceChild("dress_thrown_spires_1_right",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.15F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.15F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires1Left.addOrReplaceChild("dress_pricked_spires_1_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 0.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.9F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, -1.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.9F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires1Right.addOrReplaceChild("dress_pricked_spires_1_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 0.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.9F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, -1.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.9F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires1Left.addOrReplaceChild("dress_netzach_spires_1_left",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.52F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.2F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.2F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornSpires1Right.addOrReplaceChild("dress_netzach_spires_1_right",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.52F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.2F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.2F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornSpiresEnd1Left = hornSpires1Left.addOrReplaceChild("horn_spires_end_1_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.8F, 0F));
        PartDefinition hornSpiresEnd1Right = hornSpires1Right.addOrReplaceChild("horn_spires_end_1_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.8F, 0F));
        hornSpiresEnd1Left.addOrReplaceChild("dress_struck_spires_1_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpiresEnd1Right.addOrReplaceChild("dress_struck_spires_1_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpiresEnd1Right.addOrReplaceChild("dress_pricked_spires_flower_1",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornSpiresEnd1Right.addOrReplaceChild("dress_netzach_spires_blossom_1",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornSpires2Left = hornSpires1Left.addOrReplaceChild("horn_spires_2_left",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -3.8F, 0F));
        PartDefinition hornSpires2Right = hornSpires1Right.addOrReplaceChild("horn_spires_2_right",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -3.8F, 0F));
        hornSpires2Left.addOrReplaceChild("dress_thrown_spires_2_left",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.15F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.15F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires2Right.addOrReplaceChild("dress_thrown_spires_2_right",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.15F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.15F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires2Left.addOrReplaceChild("dress_pricked_spires_2_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.9F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -1.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.9F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -3.3F, 0.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires2Right.addOrReplaceChild("dress_pricked_spires_2_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.9F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -1.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.9F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -3.3F, 0.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires2Left.addOrReplaceChild("dress_netzach_spires_2_left",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.52F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.2F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.2F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornSpires2Right.addOrReplaceChild("dress_netzach_spires_2_right",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.52F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.2F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.2F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornSpiresEnd2Left = hornSpires2Left.addOrReplaceChild("horn_spires_end_2_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.2F, 0F));
        PartDefinition hornSpiresEnd2Right = hornSpires2Right.addOrReplaceChild("horn_spires_end_2_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.2F, 0F));
        hornSpiresEnd2Left.addOrReplaceChild("dress_struck_spires_2_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpiresEnd2Right.addOrReplaceChild("dress_struck_spires_2_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpiresEnd2Right.addOrReplaceChild("dress_pricked_spires_flower_2",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornSpiresEnd2Right.addOrReplaceChild("dress_netzach_spires_blossom_2",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornSpires3Left = hornSpires2Left.addOrReplaceChild("horn_spires_3_left",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F),
                PartPose.offset(0F, -3.2F, 0F));
        PartDefinition hornSpires3Right = hornSpires2Right.addOrReplaceChild("horn_spires_3_right",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F),
                PartPose.offset(0F, -3.2F, 0F));
        hornSpires3Left.addOrReplaceChild("dress_thrown_spires_3_left",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F)
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.25F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.25F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires3Right.addOrReplaceChild("dress_thrown_spires_3_right",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F)
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.25F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.25F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires3Left.addOrReplaceChild("dress_pricked_spires_3_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, 0.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.8F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires3Right.addOrReplaceChild("dress_pricked_spires_3_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, 0.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.8F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires3Left.addOrReplaceChild("dress_netzach_spires_3_left",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.42F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.1F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.1F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornSpires3Right.addOrReplaceChild("dress_netzach_spires_3_right",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.42F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.1F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.1F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornSpiresEnd3Left = hornSpires3Left.addOrReplaceChild("horn_spires_end_3_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.8F, 0F));
        PartDefinition hornSpiresEnd3Right = hornSpires3Right.addOrReplaceChild("horn_spires_end_3_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.8F, 0F));
        hornSpiresEnd3Left.addOrReplaceChild("dress_struck_spires_3_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpiresEnd3Right.addOrReplaceChild("dress_struck_spires_3_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpiresEnd3Right.addOrReplaceChild("dress_pricked_spires_flower_3",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornSpiresEnd3Right.addOrReplaceChild("dress_netzach_spires_blossom_3",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornSpires4Left = hornSpires3Left.addOrReplaceChild("horn_spires_4_left",
                CubeListBuilder.create()
                        .texOffs(118, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, -3.8F, 0F));
        PartDefinition hornSpires4Right = hornSpires3Right.addOrReplaceChild("horn_spires_4_right",
                CubeListBuilder.create()
                        .texOffs(118, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, -3.8F, 0F));
        hornSpires4Left.addOrReplaceChild("dress_thrown_spires_4_left",
                CubeListBuilder.create()
                        .texOffs(86, 35).addBox(-1.5F, -4.8F, -1.5F, 3F, 5F, 3F, new CubeDeformation(-0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.35F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires4Right.addOrReplaceChild("dress_thrown_spires_4_right",
                CubeListBuilder.create()
                        .texOffs(86, 35).addBox(-1.5F, -4.8F, -1.5F, 3F, 5F, 3F, new CubeDeformation(-0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.35F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires4Left.addOrReplaceChild("dress_pricked_spires_4_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.7F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.7F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.7F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -3.3F, -1.7F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.7F, -4.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires4Right.addOrReplaceChild("dress_pricked_spires_4_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.7F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.7F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.7F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -3.3F, -1.7F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.7F, -4.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpires4Left.addOrReplaceChild("dress_netzach_spires_4_left",
                CubeListBuilder.create()
                        .texOffs(126, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.32F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornSpires4Right.addOrReplaceChild("dress_netzach_spires_4_right",
                CubeListBuilder.create()
                        .texOffs(126, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.32F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornSpiresEnd4Left = hornSpires4Left.addOrReplaceChild("horn_spires_end_4_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4.6F, 0F));
        PartDefinition hornSpiresEnd4Right = hornSpires4Right.addOrReplaceChild("horn_spires_end_4_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4.6F, 0F));
        hornSpiresEnd4Left.addOrReplaceChild("dress_struck_spires_4_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpiresEnd4Right.addOrReplaceChild("dress_struck_spires_4_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSpiresEnd4Right.addOrReplaceChild("dress_pricked_spires_flower_4",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornSpiresEnd4Right.addOrReplaceChild("dress_netzach_spires_blossom_4",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornsSabres = head.addOrReplaceChild("horns_sabres",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornSabres1Left = hornsSabres.addOrReplaceChild("horn_sabres_1_left",
                CubeListBuilder.create()
                        .texOffs(118, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(1.8F, 0.4F, 0.4F, -0.76104F, 0.23953F, 0.58445F));
        PartDefinition hornSabres1Right = hornsSabres.addOrReplaceChild("horn_sabres_1_right",
                CubeListBuilder.create()
                        .texOffs(118, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(-1.8F, 0.4F, 0.4F, -0.76104F, -0.23953F, -0.58445F));
        hornSabres1Left.addOrReplaceChild("dress_thrown_sabres_1_left",
                CubeListBuilder.create()
                        .texOffs(86, 35).addBox(-1.5F, -4.8F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.75F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.5F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.5F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres1Right.addOrReplaceChild("dress_thrown_sabres_1_right",
                CubeListBuilder.create()
                        .texOffs(86, 35).addBox(-1.5F, -4.8F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.75F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.5F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.5F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres1Left.addOrReplaceChild("dress_pricked_sabres_1_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 1.1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-2.1F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, -2.1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(1.1F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -4.3F, 1.1F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres1Right.addOrReplaceChild("dress_pricked_sabres_1_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 1.1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(1.1F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, -2.1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-2.1F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -4.3F, 1.1F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres1Left.addOrReplaceChild("dress_netzach_sabres_1_left",
                CubeListBuilder.create()
                        .texOffs(126, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.72F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.4F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.4F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornSabres1Right.addOrReplaceChild("dress_netzach_sabres_1_right",
                CubeListBuilder.create()
                        .texOffs(126, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.72F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.4F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.4F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornSabresEnd1Left = hornSabres1Left.addOrReplaceChild("horn_sabres_end_1_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4.47772F, 0F));
        PartDefinition hornSabresEnd1Right = hornSabres1Right.addOrReplaceChild("horn_sabres_end_1_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4.47772F, 0F));
        hornSabresEnd1Left.addOrReplaceChild("dress_struck_sabres_1_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabresEnd1Right.addOrReplaceChild("dress_struck_sabres_1_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabresEnd1Right.addOrReplaceChild("dress_pricked_sabres_flower_1",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornSabresEnd1Right.addOrReplaceChild("dress_netzach_sabres_blossom_1",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornSabres2Left = hornSabres1Left.addOrReplaceChild("horn_sabres_2_left",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -4.47772F, 0F, -0.28181F, -0.00019771F, -0.0013939F));
        PartDefinition hornSabres2Right = hornSabres1Right.addOrReplaceChild("horn_sabres_2_right",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -4.47772F, 0F, -0.28181F, 0.00019771F, 0.0013939F));
        hornSabres2Left.addOrReplaceChild("dress_thrown_sabres_2_left",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.6F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.35F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres2Right.addOrReplaceChild("dress_thrown_sabres_2_right",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.6F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.35F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres2Left.addOrReplaceChild("dress_pricked_sabres_2_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.95F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -1.95F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.95F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -3.3F, 0.95F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres2Right.addOrReplaceChild("dress_pricked_sabres_2_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.95F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -1.95F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.95F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -3.3F, 0.95F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres2Left.addOrReplaceChild("dress_netzach_sabres_2_left",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.57F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.25F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.25F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornSabres2Right.addOrReplaceChild("dress_netzach_sabres_2_right",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.57F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.25F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.25F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornSabresEnd2Left = hornSabres2Left.addOrReplaceChild("horn_sabres_end_2_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.57351F, 0F));
        PartDefinition hornSabresEnd2Right = hornSabres2Right.addOrReplaceChild("horn_sabres_end_2_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.57351F, 0F));
        hornSabresEnd2Left.addOrReplaceChild("dress_struck_sabres_2_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabresEnd2Right.addOrReplaceChild("dress_struck_sabres_2_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabresEnd2Right.addOrReplaceChild("dress_pricked_sabres_flower_2",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornSabresEnd2Right.addOrReplaceChild("dress_netzach_sabres_blossom_2",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornSabres3Left = hornSabres2Left.addOrReplaceChild("horn_sabres_3_left",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.57351F, 0F, -0.33666F, 0.017877F, 0.1051F));
        PartDefinition hornSabres3Right = hornSabres2Right.addOrReplaceChild("horn_sabres_3_right",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.57351F, 0F, -0.33666F, -0.017877F, -0.1051F));
        hornSabres3Left.addOrReplaceChild("dress_thrown_sabres_3_left",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.45F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.2F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres3Right.addOrReplaceChild("dress_thrown_sabres_3_right",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.45F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.2F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres3Left.addOrReplaceChild("dress_pricked_sabres_3_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, 0.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.8F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres3Right.addOrReplaceChild("dress_pricked_sabres_3_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, 0.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.8F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres3Left.addOrReplaceChild("dress_netzach_sabres_3_left",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.42F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.1F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.1F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornSabres3Right.addOrReplaceChild("dress_netzach_sabres_3_right",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.42F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.1F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.1F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornSabresEnd3Left = hornSabres3Left.addOrReplaceChild("horn_sabres_end_3_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.67831F, 0F));
        PartDefinition hornSabresEnd3Right = hornSabres3Right.addOrReplaceChild("horn_sabres_end_3_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.67831F, 0F));
        hornSabresEnd3Left.addOrReplaceChild("dress_struck_sabres_3_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabresEnd3Right.addOrReplaceChild("dress_struck_sabres_3_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabresEnd3Right.addOrReplaceChild("dress_pricked_sabres_flower_3",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornSabresEnd3Right.addOrReplaceChild("dress_netzach_sabres_blossom_3",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornSabres4Left = hornSabres3Left.addOrReplaceChild("horn_sabres_4_left",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -3.67831F, 0F, -0.24982F, 0.017212F, 0.13686F));
        PartDefinition hornSabres4Right = hornSabres3Right.addOrReplaceChild("horn_sabres_4_right",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -3.67831F, 0F, -0.24982F, -0.017212F, -0.13686F));
        hornSabres4Left.addOrReplaceChild("dress_thrown_sabres_4_left",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0.3F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres4Right.addOrReplaceChild("dress_thrown_sabres_4_right",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0.3F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres4Left.addOrReplaceChild("dress_pricked_sabres_4_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.65F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.65F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.65F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres4Right.addOrReplaceChild("dress_pricked_sabres_4_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.65F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.65F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.65F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres4Left.addOrReplaceChild("dress_netzach_sabres_4_left",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.27F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -1.95F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornSabres4Right.addOrReplaceChild("dress_netzach_sabres_4_right",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.27F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -1.95F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornSabres4aLeft = hornSabres4Left.addOrReplaceChild("horn_sabres_4a_left",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.92746F, 0F, -0.22175F, 0.023044F, 0.20626F));
        PartDefinition hornSabres4aRight = hornSabres4Right.addOrReplaceChild("horn_sabres_4a_right",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.92746F, 0F, -0.22175F, -0.023044F, -0.20626F));
        hornSabres4aLeft.addOrReplaceChild("dress_thrown_sabres_4a_left",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0.3F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres4aRight.addOrReplaceChild("dress_thrown_sabres_4a_right",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0.3F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres4aLeft.addOrReplaceChild("dress_pricked_sabres_4a_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.65F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.65F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.65F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres4aRight.addOrReplaceChild("dress_pricked_sabres_4a_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.65F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.65F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.65F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabres4aLeft.addOrReplaceChild("dress_netzach_sabres_4a_left",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.27F))
                        .texOffs(164, 110).addBox(0.95F, -1.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornSabres4aRight.addOrReplaceChild("dress_netzach_sabres_4a_right",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.27F))
                        .texOffs(164, 110).addBox(-1.95F, -1.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornSabresEnd4Left = hornSabres4aLeft.addOrReplaceChild("horn_sabres_end_4_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.95466F, 0F));
        PartDefinition hornSabresEnd4Right = hornSabres4aRight.addOrReplaceChild("horn_sabres_end_4_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.95466F, 0F));
        hornSabresEnd4Left.addOrReplaceChild("dress_struck_sabres_4_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabresEnd4Right.addOrReplaceChild("dress_struck_sabres_4_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornSabresEnd4Right.addOrReplaceChild("dress_pricked_sabres_flower_4",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornSabresEnd4Right.addOrReplaceChild("dress_netzach_sabres_blossom_4",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornsCurls = head.addOrReplaceChild("horns_curls",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornCurls1Left = hornsCurls.addOrReplaceChild("horn_curls_1_left",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.2F)),
                PartPose.offsetAndRotation(1.6F, 0.4F, 0F, 0.059598F, -0.03675F, 1.105F));
        PartDefinition hornCurls1Right = hornsCurls.addOrReplaceChild("horn_curls_1_right",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.2F)),
                PartPose.offsetAndRotation(-1.6F, 0.4F, 0F, 0.059598F, 0.03675F, -1.105F));
        hornCurls1Left.addOrReplaceChild("dress_thrown_curls_1_left",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.3F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls1Right.addOrReplaceChild("dress_thrown_curls_1_right",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.3F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls1Left.addOrReplaceChild("dress_pricked_curls_1_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-2F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, -2F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(1F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls1Right.addOrReplaceChild("dress_pricked_curls_1_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(1F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, -2F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-2F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls1Left.addOrReplaceChild("dress_netzach_curls_1_left",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.42F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls1Right.addOrReplaceChild("dress_netzach_curls_1_right",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.42F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCurls1aLeft = hornCurls1Left.addOrReplaceChild("horn_curls_1a_left",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.2F)),
                PartPose.offsetAndRotation(0F, -3.36006F, 0F, 0.13772F, -0.099321F, 1.2489F));
        PartDefinition hornCurls1aRight = hornCurls1Right.addOrReplaceChild("horn_curls_1a_right",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.2F)),
                PartPose.offsetAndRotation(0F, -3.36006F, 0F, 0.13772F, 0.099321F, -1.2489F));
        hornCurls1aLeft.addOrReplaceChild("dress_thrown_curls_1a_left",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.3F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls1aRight.addOrReplaceChild("dress_thrown_curls_1a_right",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.3F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls1aLeft.addOrReplaceChild("dress_pricked_curls_1a_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-2F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, -2F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(1F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls1aRight.addOrReplaceChild("dress_pricked_curls_1a_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(1F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, -2F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-2F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls1aLeft.addOrReplaceChild("dress_netzach_curls_1a_left",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.42F))
                        .texOffs(164, 110).addBox(1.3F, -1.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls1aRight.addOrReplaceChild("dress_netzach_curls_1a_right",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.42F))
                        .texOffs(164, 110).addBox(-2.3F, -1.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCurlsEnd1Left = hornCurls1aLeft.addOrReplaceChild("horn_curls_end_1_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.34813F, 0F));
        PartDefinition hornCurlsEnd1Right = hornCurls1aRight.addOrReplaceChild("horn_curls_end_1_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.34813F, 0F));
        hornCurlsEnd1Left.addOrReplaceChild("dress_struck_curls_1_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.066318F, -0.066624F, -1.5754F));
        hornCurlsEnd1Right.addOrReplaceChild("dress_struck_curls_1_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.066318F, 0.066624F, 1.5754F));
        hornCurlsEnd1Right.addOrReplaceChild("dress_pricked_curls_flower_1",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, -0.8F, 0F, -0.066318F, 0.066624F, 1.5754F));
        hornCurlsEnd1Right.addOrReplaceChild("dress_netzach_curls_blossom_1",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0.6F, 0F, -0.066318F, 0.066624F, 1.5754F));
        PartDefinition hornCurls2Left = hornCurls1aLeft.addOrReplaceChild("horn_curls_2_left",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.34813F, 0F, 0.055977F, -0.013247F, 0.46463F));
        PartDefinition hornCurls2Right = hornCurls1aRight.addOrReplaceChild("horn_curls_2_right",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.34813F, 0F, 0.055977F, 0.013247F, -0.46463F));
        hornCurls2Left.addOrReplaceChild("dress_thrown_curls_2_left",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.2F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls2Right.addOrReplaceChild("dress_thrown_curls_2_right",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.2F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls2Left.addOrReplaceChild("dress_pricked_curls_2_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.9F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -1.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.9F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -3.3F, 0.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls2Right.addOrReplaceChild("dress_pricked_curls_2_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.9F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -1.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.9F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -3.3F, 0.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls2Left.addOrReplaceChild("dress_netzach_curls_2_left",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.32F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.2F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls2Right.addOrReplaceChild("dress_netzach_curls_2_right",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.32F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.2F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCurls2aLeft = hornCurls2Left.addOrReplaceChild("horn_curls_2a_left",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.46121F, 0F, 0.37917F, -0.021802F, 0.1135F));
        PartDefinition hornCurls2aRight = hornCurls2Right.addOrReplaceChild("horn_curls_2a_right",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.46121F, 0F, 0.37917F, 0.021802F, -0.1135F));
        hornCurls2aLeft.addOrReplaceChild("dress_thrown_curls_2a_left",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0.2F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls2aRight.addOrReplaceChild("dress_thrown_curls_2a_right",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0.2F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls2aLeft.addOrReplaceChild("dress_pricked_curls_2a_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.9F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -1.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.9F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls2aRight.addOrReplaceChild("dress_pricked_curls_2a_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.9F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -1.9F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.9F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls2aLeft.addOrReplaceChild("dress_netzach_curls_2a_left",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.32F))
                        .texOffs(164, 110).addBox(1.2F, -1.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls2aRight.addOrReplaceChild("dress_netzach_curls_2a_right",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.32F))
                        .texOffs(164, 110).addBox(-2.2F, -1.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCurlsEnd2Left = hornCurls2aLeft.addOrReplaceChild("horn_curls_end_2_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.64764F, 0F));
        PartDefinition hornCurlsEnd2Right = hornCurls2aRight.addOrReplaceChild("horn_curls_end_2_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.64764F, 0F));
        hornCurlsEnd2Left.addOrReplaceChild("dress_struck_curls_2_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.14585F, 0.25738F, -2.1137F));
        hornCurlsEnd2Right.addOrReplaceChild("dress_struck_curls_2_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.14585F, -0.25738F, 2.1137F));
        hornCurlsEnd2Right.addOrReplaceChild("dress_pricked_curls_flower_2",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, -0.8F, 0F, 0.14585F, -0.25738F, 2.1137F));
        hornCurlsEnd2Right.addOrReplaceChild("dress_netzach_curls_blossom_2",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0.6F, 0F, 0.14585F, -0.25738F, 2.1137F));
        PartDefinition hornCurls3Left = hornCurls2aLeft.addOrReplaceChild("horn_curls_3_left",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -2.64764F, 0F, 0.83306F, 0.09988F, -0.22499F));
        PartDefinition hornCurls3Right = hornCurls2aRight.addOrReplaceChild("horn_curls_3_right",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -2.64764F, 0F, 0.83306F, -0.09988F, 0.22499F));
        hornCurls3Left.addOrReplaceChild("dress_thrown_curls_3_left",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.15F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls3Right.addOrReplaceChild("dress_thrown_curls_3_right",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.15F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls3Left.addOrReplaceChild("dress_pricked_curls_3_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, 0.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls3Right.addOrReplaceChild("dress_pricked_curls_3_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, 0.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls3Left.addOrReplaceChild("dress_netzach_curls_3_left",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.22F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.1F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls3Right.addOrReplaceChild("dress_netzach_curls_3_right",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.22F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.1F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCurls3aLeft = hornCurls3Left.addOrReplaceChild("horn_curls_3a_left",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -2.69444F, 0F, 0.68579F, 0.075357F, -0.21041F));
        PartDefinition hornCurls3aRight = hornCurls3Right.addOrReplaceChild("horn_curls_3a_right",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -2.69444F, 0F, 0.68579F, -0.075357F, 0.21041F));
        hornCurls3aLeft.addOrReplaceChild("dress_thrown_curls_3a_left",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.15F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls3aRight.addOrReplaceChild("dress_thrown_curls_3a_right",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.15F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls3aLeft.addOrReplaceChild("dress_pricked_curls_3a_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, 0.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls3aRight.addOrReplaceChild("dress_pricked_curls_3a_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, 0.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls3aLeft.addOrReplaceChild("dress_netzach_curls_3a_left",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.22F))
                        .texOffs(164, 110).addBox(1.1F, -1.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls3aRight.addOrReplaceChild("dress_netzach_curls_3a_right",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.22F))
                        .texOffs(164, 110).addBox(-2.1F, -1.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCurlsEnd3Left = hornCurls3aLeft.addOrReplaceChild("horn_curls_end_3_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.68328F, 0F));
        PartDefinition hornCurlsEnd3Right = hornCurls3aRight.addOrReplaceChild("horn_curls_end_3_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.68328F, 0F));
        hornCurlsEnd3Left.addOrReplaceChild("dress_struck_curls_3_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.29541F, 0.17812F, -1.081F));
        hornCurlsEnd3Right.addOrReplaceChild("dress_struck_curls_3_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.29541F, -0.17812F, 1.081F));
        hornCurlsEnd3Right.addOrReplaceChild("dress_pricked_curls_flower_3",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, -0.8F, 0F, 0.29541F, -0.17812F, 1.081F));
        hornCurlsEnd3Right.addOrReplaceChild("dress_netzach_curls_blossom_3",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0.6F, 0F, 0.29541F, -0.17812F, 1.081F));
        PartDefinition hornCurls4Left = hornCurls3aLeft.addOrReplaceChild("horn_curls_4_left",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0F, -2.68328F, 0F, 0.59406F, 0.068131F, -0.22176F));
        PartDefinition hornCurls4Right = hornCurls3aRight.addOrReplaceChild("horn_curls_4_right",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0F, -2.68328F, 0F, 0.59406F, -0.068131F, 0.22176F));
        hornCurls4Left.addOrReplaceChild("dress_thrown_curls_4_left",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4Right.addOrReplaceChild("dress_thrown_curls_4_right",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4Left.addOrReplaceChild("dress_pricked_curls_4_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.6F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.6F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.6F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4Right.addOrReplaceChild("dress_pricked_curls_4_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.6F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.6F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.6F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4Left.addOrReplaceChild("dress_netzach_curls_4_left",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.02F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -1.9F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4Right.addOrReplaceChild("dress_netzach_curls_4_right",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.02F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -1.9F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCurls4aLeft = hornCurls4Left.addOrReplaceChild("horn_curls_4a_left",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0F, -2.68328F, 0F, 0.99532F, 0.15632F, -0.28635F));
        PartDefinition hornCurls4aRight = hornCurls4Right.addOrReplaceChild("horn_curls_4a_right",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0F, -2.68328F, 0F, 0.99532F, -0.15632F, 0.28635F));
        hornCurls4aLeft.addOrReplaceChild("dress_thrown_curls_4a_left",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4aRight.addOrReplaceChild("dress_thrown_curls_4a_right",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4aLeft.addOrReplaceChild("dress_pricked_curls_4a_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.6F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.6F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.6F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4aRight.addOrReplaceChild("dress_pricked_curls_4a_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.6F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.6F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.6F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4aLeft.addOrReplaceChild("dress_netzach_curls_4a_left",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.02F))
                        .texOffs(164, 110).addBox(0.9F, -1.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4aRight.addOrReplaceChild("dress_netzach_curls_4a_right",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.02F))
                        .texOffs(164, 110).addBox(-1.9F, -1.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCurls4bLeft = hornCurls4aLeft.addOrReplaceChild("horn_curls_4b_left",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0F, -2.30434F, 0F, 0.99806F, 0.15388F, -0.28103F));
        PartDefinition hornCurls4bRight = hornCurls4aRight.addOrReplaceChild("horn_curls_4b_right",
                CubeListBuilder.create()
                        .texOffs(134, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0F, -2.30434F, 0F, 0.99806F, -0.15388F, 0.28103F));
        hornCurls4bLeft.addOrReplaceChild("dress_thrown_curls_4b_left",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4bRight.addOrReplaceChild("dress_thrown_curls_4b_right",
                CubeListBuilder.create()
                        .texOffs(160, 63).addBox(-1.5F, -2.8F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.1F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4bLeft.addOrReplaceChild("dress_pricked_curls_4b_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.6F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.6F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.6F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4bRight.addOrReplaceChild("dress_pricked_curls_4b_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.6F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.6F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.6F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4bLeft.addOrReplaceChild("dress_netzach_curls_4b_left",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.02F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, 0.9F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        hornCurls4bRight.addOrReplaceChild("dress_netzach_curls_4b_right",
                CubeListBuilder.create()
                        .texOffs(142, 80).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.02F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, 0.9F, 1F, 1F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCurlsEnd4Left = hornCurls4bLeft.addOrReplaceChild("horn_curls_end_4_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.11187F, 0F));
        PartDefinition hornCurlsEnd4Right = hornCurls4bRight.addOrReplaceChild("horn_curls_end_4_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.11187F, 0F));
        hornCurlsEnd4Left.addOrReplaceChild("dress_struck_curls_4_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, -1.4912F, -0.52383F, -0.56505F));
        hornCurlsEnd4Right.addOrReplaceChild("dress_struck_curls_4_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, -1.4912F, 0.52383F, 0.56505F));
        hornCurlsEnd4Right.addOrReplaceChild("dress_pricked_curls_flower_4",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, -0.8F, 0F, -1.4912F, 0.52383F, 0.56505F));
        hornCurlsEnd4Right.addOrReplaceChild("dress_netzach_curls_blossom_4",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0.6F, 0F, -1.4912F, 0.52383F, 0.56505F));
        PartDefinition hornsCorkscrews = head.addOrReplaceChild("horns_corkscrews",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornCorkscrews1Left = hornsCorkscrews.addOrReplaceChild("horn_corkscrews_1_left",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(1.6F, 0.3F, 0F, -0.64182F, 0.39359F, 1.0806F));
        PartDefinition hornCorkscrews1Right = hornsCorkscrews.addOrReplaceChild("horn_corkscrews_1_right",
                CubeListBuilder.create()
                        .texOffs(140, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(-1.6F, 0.3F, 0F, -0.64182F, -0.39359F, -1.0806F));
        hornCorkscrews1Left.addOrReplaceChild("dress_thrown_corkscrews_1_left",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.75F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.5F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.5F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews1Right.addOrReplaceChild("dress_thrown_corkscrews_1_right",
                CubeListBuilder.create()
                        .texOffs(106, 50).addBox(-1.5F, -3.8F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.75F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.5F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.5F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews1Left.addOrReplaceChild("dress_pricked_corkscrews_1_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 1.1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-2.1F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, -2.1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(1.1F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews1Right.addOrReplaceChild("dress_pricked_corkscrews_1_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 1.1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(1.1F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, -2.1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-2.1F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews1Left.addOrReplaceChild("dress_netzach_corkscrews_1_left",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.72F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.4F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.4F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews1Right.addOrReplaceChild("dress_netzach_corkscrews_1_right",
                CubeListBuilder.create()
                        .texOffs(148, 63).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.72F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.4F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.4F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCorkscrews1aLeft = hornCorkscrews1Left.addOrReplaceChild("horn_corkscrews_1a_left",
                CubeListBuilder.create()
                        .texOffs(156, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(0F, -3.43657F, 0F, 0.60042F, 0.29269F, -0.88877F));
        PartDefinition hornCorkscrews1aRight = hornCorkscrews1Right.addOrReplaceChild("horn_corkscrews_1a_right",
                CubeListBuilder.create()
                        .texOffs(156, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(0F, -3.43657F, 0F, 0.60042F, -0.29269F, 0.88877F));
        hornCorkscrews1aLeft.addOrReplaceChild("dress_thrown_corkscrews_1a_left",
                CubeListBuilder.create()
                        .texOffs(122, 80).addBox(-1.5F, -1.8F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.75F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.5F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews1aRight.addOrReplaceChild("dress_thrown_corkscrews_1a_right",
                CubeListBuilder.create()
                        .texOffs(122, 80).addBox(-1.5F, -1.8F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.75F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.5F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews1aLeft.addOrReplaceChild("dress_pricked_corkscrews_1a_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 1.1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-2.1F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews1aRight.addOrReplaceChild("dress_pricked_corkscrews_1a_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, 1.1F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(1.1F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews1aLeft.addOrReplaceChild("dress_netzach_corkscrews_1a_left",
                CubeListBuilder.create()
                        .texOffs(164, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.72F))
                        .texOffs(164, 110).addBox(1.4F, -1.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews1aRight.addOrReplaceChild("dress_netzach_corkscrews_1a_right",
                CubeListBuilder.create()
                        .texOffs(164, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.72F))
                        .texOffs(164, 110).addBox(-2.4F, -1.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCorkscrewsEnd1Left = hornCorkscrews1aLeft.addOrReplaceChild("horn_corkscrews_end_1_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -1.95192F, 0F));
        PartDefinition hornCorkscrewsEnd1Right = hornCorkscrews1aRight.addOrReplaceChild("horn_corkscrews_end_1_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -1.95192F, 0F));
        hornCorkscrewsEnd1Left.addOrReplaceChild("dress_struck_corkscrews_1_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrewsEnd1Right.addOrReplaceChild("dress_struck_corkscrews_1_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrewsEnd1Right.addOrReplaceChild("dress_pricked_corkscrews_flower_1",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornCorkscrewsEnd1Right.addOrReplaceChild("dress_netzach_corkscrews_blossom_1",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornCorkscrews2Left = hornCorkscrews1aLeft.addOrReplaceChild("horn_corkscrews_2_left",
                CubeListBuilder.create()
                        .texOffs(118, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -1.95192F, 0F, 1.1516F, -0.40164F, 0.60774F));
        PartDefinition hornCorkscrews2Right = hornCorkscrews1aRight.addOrReplaceChild("horn_corkscrews_2_right",
                CubeListBuilder.create()
                        .texOffs(118, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -1.95192F, 0F, 1.1516F, 0.40164F, -0.60774F));
        hornCorkscrews2Left.addOrReplaceChild("dress_thrown_corkscrews_2_left",
                CubeListBuilder.create()
                        .texOffs(86, 35).addBox(-1.5F, -4.8F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.6F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.35F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews2Right.addOrReplaceChild("dress_thrown_corkscrews_2_right",
                CubeListBuilder.create()
                        .texOffs(86, 35).addBox(-1.5F, -4.8F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.6F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.35F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews2Left.addOrReplaceChild("dress_pricked_corkscrews_2_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.95F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -1.95F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.95F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -3.3F, 0.95F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.95F, -4.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews2Right.addOrReplaceChild("dress_pricked_corkscrews_2_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.95F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -1.95F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.95F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -3.3F, 0.95F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.95F, -4.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews2Left.addOrReplaceChild("dress_netzach_corkscrews_2_left",
                CubeListBuilder.create()
                        .texOffs(126, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.57F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.25F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.25F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews2Right.addOrReplaceChild("dress_netzach_corkscrews_2_right",
                CubeListBuilder.create()
                        .texOffs(126, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.57F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.25F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.25F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCorkscrews2aLeft = hornCorkscrews2Left.addOrReplaceChild("horn_corkscrews_2a_left",
                CubeListBuilder.create()
                        .texOffs(156, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -4.52217F, 0F, -0.86469F, -0.32196F, -0.67671F));
        PartDefinition hornCorkscrews2aRight = hornCorkscrews2Right.addOrReplaceChild("horn_corkscrews_2a_right",
                CubeListBuilder.create()
                        .texOffs(156, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -4.52217F, 0F, -0.86469F, 0.32196F, 0.67671F));
        hornCorkscrews2aLeft.addOrReplaceChild("dress_thrown_corkscrews_2a_left",
                CubeListBuilder.create()
                        .texOffs(122, 80).addBox(-1.5F, -1.8F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.6F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews2aRight.addOrReplaceChild("dress_thrown_corkscrews_2a_right",
                CubeListBuilder.create()
                        .texOffs(122, 80).addBox(-1.5F, -1.8F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.6F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.35F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews2aLeft.addOrReplaceChild("dress_pricked_corkscrews_2a_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.95F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -1.95F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews2aRight.addOrReplaceChild("dress_pricked_corkscrews_2a_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.95F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, -1.95F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews2aLeft.addOrReplaceChild("dress_netzach_corkscrews_2a_left",
                CubeListBuilder.create()
                        .texOffs(164, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.57F))
                        .texOffs(164, 110).addBox(1.25F, -1.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews2aRight.addOrReplaceChild("dress_netzach_corkscrews_2a_right",
                CubeListBuilder.create()
                        .texOffs(164, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.57F))
                        .texOffs(164, 110).addBox(-2.25F, -1.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCorkscrewsEnd2Left = hornCorkscrews2aLeft.addOrReplaceChild("horn_corkscrews_end_2_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -1.86815F, 0F));
        PartDefinition hornCorkscrewsEnd2Right = hornCorkscrews2aRight.addOrReplaceChild("horn_corkscrews_end_2_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -1.86815F, 0F));
        hornCorkscrewsEnd2Left.addOrReplaceChild("dress_struck_corkscrews_2_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrewsEnd2Right.addOrReplaceChild("dress_struck_corkscrews_2_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrewsEnd2Right.addOrReplaceChild("dress_pricked_corkscrews_flower_2",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornCorkscrewsEnd2Right.addOrReplaceChild("dress_netzach_corkscrews_blossom_2",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornCorkscrews3Left = hornCorkscrews2aLeft.addOrReplaceChild("horn_corkscrews_3_left",
                CubeListBuilder.create()
                        .texOffs(118, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, -1.86815F, 0F, -1.3379F, 0.34849F, 0.43818F));
        PartDefinition hornCorkscrews3Right = hornCorkscrews2aRight.addOrReplaceChild("horn_corkscrews_3_right",
                CubeListBuilder.create()
                        .texOffs(118, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, -1.86815F, 0F, -1.3379F, -0.34849F, -0.43818F));
        hornCorkscrews3Left.addOrReplaceChild("dress_thrown_corkscrews_3_left",
                CubeListBuilder.create()
                        .texOffs(86, 35).addBox(-1.5F, -4.8F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.45F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.2F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews3Right.addOrReplaceChild("dress_thrown_corkscrews_3_right",
                CubeListBuilder.create()
                        .texOffs(86, 35).addBox(-1.5F, -4.8F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.45F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.2F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews3Left.addOrReplaceChild("dress_pricked_corkscrews_3_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, 0.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.8F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -4.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews3Right.addOrReplaceChild("dress_pricked_corkscrews_3_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -2.3F, 0.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.8F, -3.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -4.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews3Left.addOrReplaceChild("dress_netzach_corkscrews_3_left",
                CubeListBuilder.create()
                        .texOffs(126, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.42F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.1F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.1F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews3Right.addOrReplaceChild("dress_netzach_corkscrews_3_right",
                CubeListBuilder.create()
                        .texOffs(126, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.42F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -2.1F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 1.1F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCorkscrews3aLeft = hornCorkscrews3Left.addOrReplaceChild("horn_corkscrews_3a_left",
                CubeListBuilder.create()
                        .texOffs(156, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -4.56618F, 0F, 1.0259F, 0.31467F, -0.5491F));
        PartDefinition hornCorkscrews3aRight = hornCorkscrews3Right.addOrReplaceChild("horn_corkscrews_3a_right",
                CubeListBuilder.create()
                        .texOffs(156, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -4.56618F, 0F, 1.0259F, -0.31467F, 0.5491F));
        hornCorkscrews3aLeft.addOrReplaceChild("dress_thrown_corkscrews_3a_left",
                CubeListBuilder.create()
                        .texOffs(122, 80).addBox(-1.5F, -1.8F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.45F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews3aRight.addOrReplaceChild("dress_thrown_corkscrews_3a_right",
                CubeListBuilder.create()
                        .texOffs(122, 80).addBox(-1.5F, -1.8F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.45F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews3aLeft.addOrReplaceChild("dress_pricked_corkscrews_3a_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews3aRight.addOrReplaceChild("dress_pricked_corkscrews_3a_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-0.5F, -0.3F, -1.8F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews3aLeft.addOrReplaceChild("dress_netzach_corkscrews_3a_left",
                CubeListBuilder.create()
                        .texOffs(164, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.42F))
                        .texOffs(164, 110).addBox(1.1F, -1.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews3aRight.addOrReplaceChild("dress_netzach_corkscrews_3a_right",
                CubeListBuilder.create()
                        .texOffs(164, 94).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.42F))
                        .texOffs(164, 110).addBox(-2.1F, -1.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCorkscrewsEnd3Left = hornCorkscrews3aLeft.addOrReplaceChild("horn_corkscrews_end_3_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -1.75784F, 0F));
        PartDefinition hornCorkscrewsEnd3Right = hornCorkscrews3aRight.addOrReplaceChild("horn_corkscrews_end_3_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -1.75784F, 0F));
        hornCorkscrewsEnd3Left.addOrReplaceChild("dress_struck_corkscrews_3_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrewsEnd3Right.addOrReplaceChild("dress_struck_corkscrews_3_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrewsEnd3Right.addOrReplaceChild("dress_pricked_corkscrews_flower_3",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornCorkscrewsEnd3Right.addOrReplaceChild("dress_netzach_corkscrews_blossom_3",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornCorkscrews4Left = hornCorkscrews3aLeft.addOrReplaceChild("horn_corkscrews_4_left",
                CubeListBuilder.create()
                        .texOffs(118, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -1.75784F, 0F, 0.91261F, -0.40652F, 0.79507F));
        PartDefinition hornCorkscrews4Right = hornCorkscrews3aRight.addOrReplaceChild("horn_corkscrews_4_right",
                CubeListBuilder.create()
                        .texOffs(118, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -1.75784F, 0F, 0.91261F, 0.40652F, -0.79507F));
        hornCorkscrews4Left.addOrReplaceChild("dress_thrown_corkscrews_4_left",
                CubeListBuilder.create()
                        .texOffs(86, 35).addBox(-1.5F, -4.8F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.3F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews4Right.addOrReplaceChild("dress_thrown_corkscrews_4_right",
                CubeListBuilder.create()
                        .texOffs(86, 35).addBox(-1.5F, -4.8F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.3F))
                        .texOffs(106, 80).addBox(-2F, -1.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F))
                        .texOffs(106, 80).addBox(-2F, -3.4F, -2F, 4F, 1F, 4F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews4Left.addOrReplaceChild("dress_pricked_corkscrews_4_left",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(0.65F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.65F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.65F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -3.3F, -1.65F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.65F, -4.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews4Right.addOrReplaceChild("dress_pricked_corkscrews_4_right",
                CubeListBuilder.create()
                        .texOffs(160, 110).addBox(-1.65F, -0.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -1.3F, 0.65F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(0.65F, -2.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-0.5F, -3.3F, -1.65F, 1F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 110).addBox(-1.65F, -4.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews4Left.addOrReplaceChild("dress_netzach_corkscrews_4_left",
                CubeListBuilder.create()
                        .texOffs(126, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.27F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -1.95F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 0.95F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrews4Right.addOrReplaceChild("dress_netzach_corkscrews_4_right",
                CubeListBuilder.create()
                        .texOffs(126, 50).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(0.27F))
                        .texOffs(164, 110).addBox(-0.5F, -1.4F, -1.95F, 1F, 1F, 1F)
                        .texOffs(164, 110).addBox(-0.5F, -3.4F, 0.95F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornCorkscrewsEnd4Left = hornCorkscrews4Left.addOrReplaceChild("horn_corkscrews_end_4_left",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4.49555F, 0F));
        PartDefinition hornCorkscrewsEnd4Right = hornCorkscrews4Right.addOrReplaceChild("horn_corkscrews_end_4_right",
                CubeListBuilder.create()
                        .texOffs(208, 102).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4.49555F, 0F));
        hornCorkscrewsEnd4Left.addOrReplaceChild("dress_struck_corkscrews_4_left",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(0.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(1.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrewsEnd4Right.addOrReplaceChild("dress_struck_corkscrews_4_right",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.3F))
                        .texOffs(168, 110).addBox(-2.4F, -2.6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.05F))
                        .texOffs(204, 102).addBox(-2.8F, -4.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hornCorkscrewsEnd4Right.addOrReplaceChild("dress_pricked_corkscrews_flower_4",
                CubeListBuilder.create()
                        .texOffs(148, 57).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(116, 90).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -0.8F, 0F));
        hornCorkscrewsEnd4Right.addOrReplaceChild("dress_netzach_corkscrews_blossom_4",
                CubeListBuilder.create()
                        .texOffs(170, 75).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(224, 57).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(132, 98).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(246, 108).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 108).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 110).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(4, 110).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.6F, 0F));
        PartDefinition hornBandsLeft = head.addOrReplaceChild("horn_bands_left",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        hornBandsLeft.addOrReplaceChild("horn_band_up_left",
                CubeListBuilder.create()
                        .texOffs(150, 80).addBox(-2F, -1.5F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsLeft.addOrReplaceChild("horn_gold_up_left",
                CubeListBuilder.create()
                        .texOffs(166, 80).addBox(-2F, -1.5F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsLeft.addOrReplaceChild("horn_band_long_left",
                CubeListBuilder.create()
                        .texOffs(150, 80).addBox(-2F, -2.3F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsLeft.addOrReplaceChild("horn_gold_long_left",
                CubeListBuilder.create()
                        .texOffs(166, 80).addBox(-2F, -2.3F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsLeft.addOrReplaceChild("horn_band_drop_left",
                CubeListBuilder.create()
                        .texOffs(150, 80).addBox(-2F, -3.1F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsLeft.addOrReplaceChild("horn_gold_drop_left",
                CubeListBuilder.create()
                        .texOffs(166, 80).addBox(-2F, -3.1F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsLeft.addOrReplaceChild("horn_band_twist_left",
                CubeListBuilder.create()
                        .texOffs(150, 80).addBox(-2F, -3.9F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsLeft.addOrReplaceChild("horn_gold_twist_left",
                CubeListBuilder.create()
                        .texOffs(166, 80).addBox(-2F, -3.9F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hornBandsRight = head.addOrReplaceChild("horn_bands_right",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        hornBandsRight.addOrReplaceChild("horn_band_up_right",
                CubeListBuilder.create()
                        .texOffs(150, 80).addBox(-2F, -1.5F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsRight.addOrReplaceChild("horn_gold_up_right",
                CubeListBuilder.create()
                        .texOffs(166, 80).addBox(-2F, -1.5F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsRight.addOrReplaceChild("horn_band_long_right",
                CubeListBuilder.create()
                        .texOffs(150, 80).addBox(-2F, -2.3F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsRight.addOrReplaceChild("horn_gold_long_right",
                CubeListBuilder.create()
                        .texOffs(166, 80).addBox(-2F, -2.3F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsRight.addOrReplaceChild("horn_band_drop_right",
                CubeListBuilder.create()
                        .texOffs(150, 80).addBox(-2F, -3.1F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsRight.addOrReplaceChild("horn_gold_drop_right",
                CubeListBuilder.create()
                        .texOffs(166, 80).addBox(-2F, -3.1F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsRight.addOrReplaceChild("horn_band_twist_right",
                CubeListBuilder.create()
                        .texOffs(150, 80).addBox(-2F, -3.9F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        hornBandsRight.addOrReplaceChild("horn_gold_twist_right",
                CubeListBuilder.create()
                        .texOffs(166, 80).addBox(-2F, -3.9F, -2F, 4F, 1F, 4F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
    }

    private static void elder(PartDefinition jaw, PartDefinition head, PartDefinition trunk) {
        PartDefinition elderBeard = jaw.addOrReplaceChild("elder_beard",
                CubeListBuilder.create()
                        .texOffs(172, 63).addBox(-2F, 0F, -1.2F, 4F, 3F, 3F, new CubeDeformation(0.1F))
                        .texOffs(172, 94).addBox(-1.5F, 2.8F, -0.9F, 3F, 2F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0.6F, -1.2F, -0.17453F, 0F, 0F));
        elderBeard.addOrReplaceChild("elder_beard_end",
                CubeListBuilder.create()
                        .texOffs(182, 94).addBox(-0.5F, -0.2F, -0.4F, 1F, 3F, 1F, new CubeDeformation(0.2F)),
                PartPose.offsetAndRotation(0F, 4.2F, 0F, 0.27925F, 0F, 0F));
        PartDefinition elderGrizzle = head.addOrReplaceChild("elder_grizzle",
                CubeListBuilder.create()
                        .texOffs(212, 102).addBox(-2F, -1.35F, -0.95F, 4F, 1F, 2F, new CubeDeformation(-0.2F)),
                PartPose.offset(0F, 0.2F, -6.4F));
        elderGrizzle.addOrReplaceChild("elder_whisker_left",
                CubeListBuilder.create()
                        .texOffs(174, 110).addBox(0F, -0.6F, -0.5F, 3F, 1F, 1F, new CubeDeformation(0.15F))
                        .texOffs(224, 102).addBox(2.8F, 0.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(1.8F, 0.2F, -0.2F, 0F, -0.24435F, 0.55851F));
        elderGrizzle.addOrReplaceChild("elder_whisker_right",
                CubeListBuilder.create()
                        .texOffs(182, 110).addBox(-3F, -0.6F, -0.5F, 3F, 1F, 1F, new CubeDeformation(0.15F))
                        .texOffs(228, 102).addBox(-3.8F, 0.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(-1.8F, 0.2F, -0.2F, 0F, 0.24435F, -0.55851F));
        PartDefinition elderBell = trunk.addOrReplaceChild("elder_bell",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -2.2F, -7F, -0.73304F, 0F, 0F));
        elderBell.addOrReplaceChild("elder_strap_1",
                CubeListBuilder.create()
                        .texOffs(144, 16).addBox(3.7F, -4.5F, -1.5F, 1F, 9F, 1F)
                        .texOffs(144, 16).addBox(-4.7F, -4.5F, -1.5F, 1F, 9F, 1F)
                        .texOffs(190, 110).addBox(-3.7F, -4.6F, -1.5F, 7F, 1F, 1F, new CubeDeformation(0.2F))
                        .texOffs(190, 110).addBox(-3.7F, 3.7F, -1.5F, 7F, 1F, 1F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        elderBell.addOrReplaceChild("elder_strap_2",
                CubeListBuilder.create()
                        .texOffs(144, 16).addBox(3.7F, -4.5F, -0.5F, 1F, 9F, 1F)
                        .texOffs(144, 16).addBox(-4.7F, -4.5F, -0.5F, 1F, 9F, 1F)
                        .texOffs(190, 110).addBox(-3.7F, -4.6F, -0.5F, 7F, 1F, 1F, new CubeDeformation(0.2F))
                        .texOffs(190, 110).addBox(-3.7F, 3.7F, -0.5F, 7F, 1F, 1F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        elderBell.addOrReplaceChild("elder_strap_3",
                CubeListBuilder.create()
                        .texOffs(144, 16).addBox(3.7F, -4.5F, 0.5F, 1F, 9F, 1F)
                        .texOffs(144, 16).addBox(-4.7F, -4.5F, 0.5F, 1F, 9F, 1F)
                        .texOffs(190, 110).addBox(-3.7F, -4.6F, 0.5F, 7F, 1F, 1F, new CubeDeformation(0.2F))
                        .texOffs(190, 110).addBox(-3.7F, 3.7F, 0.5F, 7F, 1F, 1F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        elderBell.addOrReplaceChild("elder_bell_swings",
                CubeListBuilder.create()
                        .texOffs(206, 110).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.2F))
                        .texOffs(186, 94).addBox(-1.5F, 0.4F, -1.5F, 3F, 1F, 3F)
                        .texOffs(134, 50).addBox(-2.5F, 1.2F, -2.5F, 5F, 2F, 5F)
                        .texOffs(154, 50).addBox(-3F, 3F, -3F, 6F, 1F, 6F)
                        .texOffs(210, 110).addBox(-0.5F, 3.8F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.2F)),
                PartPose.offsetAndRotation(2.3F, 4.3F, -1F, 0.73304F, 0F, 0F));
    }

    private static void quilt(PartDefinition blanket) {
        PartDefinition quilt = blanket.addOrReplaceChild("quilt",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5.8F, 3.1F));
        PartDefinition patch1 = quilt.addOrReplaceChild("patch_1",
                CubeListBuilder.create()
                        .texOffs(232, 102).addBox(-2.5F, -1F, 0F, 5F, 1F, 2F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.069813F, 0F, 0F));
        patch1.addOrReplaceChild("patch_1_stitch",
                CubeListBuilder.create()
                        .texOffs(214, 110).addBox(-2.5F, -1.45F, -0.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(226, 110).addBox(-2.5F, -1.45F, 1.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(246, 102).addBox(-2.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F))
                        .texOffs(0, 105).addBox(1.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition patch2 = patch1.addOrReplaceChild("patch_2",
                CubeListBuilder.create()
                        .texOffs(6, 105).addBox(-2.5F, -1F, 0F, 5F, 1F, 2F),
                PartPose.offsetAndRotation(0.6F, 0F, 2F, -0.90757F, 0F, 0F));
        patch2.addOrReplaceChild("patch_2_stitch",
                CubeListBuilder.create()
                        .texOffs(238, 110).addBox(-2.5F, -1.45F, -0.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(0, 112).addBox(-2.5F, -1.45F, 1.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(20, 105).addBox(-2.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F))
                        .texOffs(26, 105).addBox(1.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition patch3 = patch2.addOrReplaceChild("patch_3",
                CubeListBuilder.create()
                        .texOffs(32, 105).addBox(-2.5F, -1F, 0F, 5F, 1F, 2F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(-1F, 0F, 2F, -0.59341F, 0F, 0F));
        patch3.addOrReplaceChild("patch_3_stitch",
                CubeListBuilder.create()
                        .texOffs(12, 112).addBox(-2.5F, -1.45F, -0.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(24, 112).addBox(-2.5F, -1.45F, 1.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(46, 105).addBox(-2.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F))
                        .texOffs(52, 105).addBox(1.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition patch4 = patch3.addOrReplaceChild("patch_4",
                CubeListBuilder.create()
                        .texOffs(58, 105).addBox(-2.5F, -1F, 0F, 5F, 1F, 2F),
                PartPose.offset(0.9F, 0F, 2F));
        patch4.addOrReplaceChild("patch_4_stitch",
                CubeListBuilder.create()
                        .texOffs(36, 112).addBox(-2.5F, -1.45F, -0.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(48, 112).addBox(-2.5F, -1.45F, 1.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(72, 105).addBox(-2.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F))
                        .texOffs(78, 105).addBox(1.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition patch5 = patch4.addOrReplaceChild("patch_5",
                CubeListBuilder.create()
                        .texOffs(84, 105).addBox(-2.5F, -1F, 0F, 5F, 1F, 2F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(-0.8F, 0F, 2F, 0.069813F, 0F, 0F));
        patch5.addOrReplaceChild("patch_5_stitch",
                CubeListBuilder.create()
                        .texOffs(60, 112).addBox(-2.5F, -1.45F, -0.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(72, 112).addBox(-2.5F, -1.45F, 1.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(98, 105).addBox(-2.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F))
                        .texOffs(104, 105).addBox(1.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition patch6 = patch5.addOrReplaceChild("patch_6",
                CubeListBuilder.create()
                        .texOffs(110, 105).addBox(-2.5F, -1F, 0F, 5F, 1F, 2F),
                PartPose.offsetAndRotation(0.7F, 0F, 2F, 0.17453F, 0F, 0F));
        patch6.addOrReplaceChild("patch_6_stitch",
                CubeListBuilder.create()
                        .texOffs(84, 112).addBox(-2.5F, -1.45F, -0.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(96, 112).addBox(-2.5F, -1.45F, 1.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(124, 105).addBox(-2.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F))
                        .texOffs(130, 105).addBox(1.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition patch7 = patch6.addOrReplaceChild("patch_7",
                CubeListBuilder.create()
                        .texOffs(136, 105).addBox(-2.5F, -1F, 0F, 5F, 1F, 2F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(-0.8F, 0F, 2F, 0.24435F, 0F, 0F));
        patch7.addOrReplaceChild("patch_7_stitch",
                CubeListBuilder.create()
                        .texOffs(108, 112).addBox(-2.5F, -1.45F, -0.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(120, 112).addBox(-2.5F, -1.45F, 1.2F, 5F, 1F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(150, 105).addBox(-2.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F))
                        .texOffs(156, 105).addBox(1.7F, -1.45F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.28F)),
                PartPose.offset(0F, 0F, 0F));
    }

    private static void ripe(PartDefinition earTipLeft, PartDefinition earTipRight, PartDefinition tail, PartDefinition trunk, PartDefinition head) {
        earTipLeft.addOrReplaceChild("ripe_ear_tufts_1_left",
                CubeListBuilder.create()
                        .texOffs(182, 80).addBox(-0.4F, -1.6F, -1F, 2F, 3F, 2F)
                        .texOffs(250, 110).addBox(1.2F, -1.2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(132, 112).addBox(1F, 0.4F, -0.5F, 2F, 1F, 1F),
                PartPose.offset(3.6F, 1.5F, 0F));
        earTipLeft.addOrReplaceChild("ripe_ear_tufts_2_left",
                CubeListBuilder.create()
                        .texOffs(138, 112).addBox(2.8F, -1.8F, -0.5F, 2F, 1F, 1F)
                        .texOffs(144, 112).addBox(1.4F, -0.4F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.1F))
                        .texOffs(150, 112).addBox(2.6F, 0.9F, -0.5F, 2F, 1F, 1F),
                PartPose.offset(3.6F, 1.5F, 0F));
        earTipRight.addOrReplaceChild("ripe_ear_tufts_1_right",
                CubeListBuilder.create()
                        .texOffs(190, 80).addBox(-1.6F, -1.6F, -1F, 2F, 3F, 2F)
                        .texOffs(156, 112).addBox(-3.2F, -1.2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(162, 112).addBox(-3F, 0.4F, -0.5F, 2F, 1F, 1F),
                PartPose.offset(-3.6F, 1.5F, 0F));
        earTipRight.addOrReplaceChild("ripe_ear_tufts_2_right",
                CubeListBuilder.create()
                        .texOffs(168, 112).addBox(-4.8F, -1.8F, -0.5F, 2F, 1F, 1F)
                        .texOffs(174, 112).addBox(-3.4F, -0.4F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.1F))
                        .texOffs(180, 112).addBox(-4.6F, 0.9F, -0.5F, 2F, 1F, 1F),
                PartPose.offset(-3.6F, 1.5F, 0F));
        tail.addOrReplaceChild("ripe_tail_plume_1",
                CubeListBuilder.create()
                        .texOffs(98, 35).addBox(-1.5F, -4F, -1.5F, 3F, 5F, 3F)
                        .texOffs(186, 63).addBox(-2F, -5.6F, -1F, 4F, 3F, 3F)
                        .texOffs(198, 94).addBox(-2.4F, -3F, -0.8F, 5F, 2F, 2F),
                PartPose.offset(0F, -1.6F, 0.6F));
        tail.addOrReplaceChild("ripe_tail_plume_2",
                CubeListBuilder.create()
                        .texOffs(198, 80).addBox(-1.5F, -7.2F, -0.4F, 3F, 2F, 3F)
                        .texOffs(212, 94).addBox(-1F, -7.6F, 2F, 2F, 2F, 2F)
                        .texOffs(252, 102).addBox(-0.5F, -6F, 3F, 1F, 2F, 1F)
                        .texOffs(162, 105).addBox(-2.8F, -5.8F, 0F, 1F, 2F, 1F)
                        .texOffs(166, 105).addBox(1.8F, -5.8F, 0F, 1F, 2F, 1F),
                PartPose.offset(0F, -1.6F, 0.6F));
        trunk.addOrReplaceChild("ripe_belly_fringe_1",
                CubeListBuilder.create()
                        .texOffs(220, 94).addBox(3.4F, 0.6F, -8F, 1F, 3F, 1F, new CubeDeformation(0.12F))
                        .texOffs(220, 94).addBox(-4.4F, 0.6F, -8F, 1F, 3F, 1F, new CubeDeformation(0.12F))
                        .texOffs(220, 94).addBox(3.4F, 0.6F, -5.8F, 1F, 3F, 1F, new CubeDeformation(0.12F))
                        .texOffs(220, 94).addBox(-4.4F, 0.6F, -5.8F, 1F, 3F, 1F, new CubeDeformation(0.12F))
                        .texOffs(220, 94).addBox(3.4F, 0.6F, -3.6F, 1F, 3F, 1F, new CubeDeformation(0.12F))
                        .texOffs(220, 94).addBox(-4.4F, 0.6F, -3.6F, 1F, 3F, 1F, new CubeDeformation(0.12F))
                        .texOffs(220, 94).addBox(3.4F, 0.6F, -1.4F, 1F, 3F, 1F, new CubeDeformation(0.12F))
                        .texOffs(220, 94).addBox(-4.4F, 0.6F, -1.4F, 1F, 3F, 1F, new CubeDeformation(0.12F))
                        .texOffs(220, 94).addBox(-0.4F, 0.4F, -9F, 1F, 3F, 1F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        trunk.addOrReplaceChild("ripe_belly_fringe_2",
                CubeListBuilder.create()
                        .texOffs(170, 105).addBox(3.4F, 0.6F, -6.9F, 1F, 2F, 1F, new CubeDeformation(0.12F))
                        .texOffs(170, 105).addBox(-4.4F, 0.6F, -6.9F, 1F, 2F, 1F, new CubeDeformation(0.12F))
                        .texOffs(170, 105).addBox(3.4F, 0.6F, -4.7F, 1F, 2F, 1F, new CubeDeformation(0.12F))
                        .texOffs(170, 105).addBox(-4.4F, 0.6F, -4.7F, 1F, 2F, 1F, new CubeDeformation(0.12F))
                        .texOffs(170, 105).addBox(3.4F, 0.6F, -2.5F, 1F, 2F, 1F, new CubeDeformation(0.12F))
                        .texOffs(170, 105).addBox(-4.4F, 0.6F, -2.5F, 1F, 2F, 1F, new CubeDeformation(0.12F))
                        .texOffs(170, 105).addBox(3.4F, 0.6F, -0.3F, 1F, 2F, 1F, new CubeDeformation(0.12F))
                        .texOffs(170, 105).addBox(-4.4F, 0.6F, -0.3F, 1F, 2F, 1F, new CubeDeformation(0.12F))
                        .texOffs(170, 105).addBox(-2.4F, 0.4F, -9F, 1F, 2F, 1F, new CubeDeformation(0.12F))
                        .texOffs(170, 105).addBox(1.6F, 0.4F, -9F, 1F, 2F, 1F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("ripe_cheek_tufts_1",
                CubeListBuilder.create()
                        .texOffs(210, 80).addBox(3.6F, -1.4F, -3.4F, 2F, 3F, 2F)
                        .texOffs(218, 80).addBox(-5.6F, -1.4F, -3.4F, 2F, 3F, 2F)
                        .texOffs(174, 105).addBox(5.2F, -0.8F, -2.8F, 2F, 2F, 1F)
                        .texOffs(180, 105).addBox(-7.2F, -0.8F, -2.8F, 2F, 2F, 1F)
                        .texOffs(186, 105).addBox(3.6F, 1F, -3F, 2F, 2F, 1F)
                        .texOffs(192, 105).addBox(-5.6F, 1F, -3F, 2F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("ripe_cheek_tufts_2",
                CubeListBuilder.create()
                        .texOffs(186, 112).addBox(7F, -1.4F, -2.8F, 1F, 1F, 1F)
                        .texOffs(190, 112).addBox(-8F, -1.4F, -2.8F, 1F, 1F, 1F)
                        .texOffs(194, 112).addBox(6.6F, 0.4F, -2.8F, 2F, 1F, 1F)
                        .texOffs(200, 112).addBox(-8.6F, 0.4F, -2.8F, 2F, 1F, 1F)
                        .texOffs(198, 105).addBox(4.8F, 1.6F, -2.9F, 2F, 2F, 1F)
                        .texOffs(204, 105).addBox(-6.8F, 1.6F, -2.9F, 2F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        trunk.addOrReplaceChild("ripe_blasted_2",
                CubeListBuilder.create()
                        .texOffs(60, 26).addBox(-6.6F, -6.6F, -10.4F, 13F, 7F, 2F)
                        .texOffs(226, 80).addBox(-3F, -8.4F, -9.4F, 6F, 2F, 3F)
                        .texOffs(0, 85).addBox(-7.4F, -4F, -9F, 15F, 3F, 2F)
                        .texOffs(34, 85).addBox(-3.4F, 1.6F, -9.4F, 7F, 2F, 3F)
                        .texOffs(90, 26).addBox(-6.6F, -6.4F, 1.4F, 13F, 7F, 2F)
                        .texOffs(200, 63).addBox(-3F, -8.6F, 0F, 6F, 2F, 4F)
                        .texOffs(54, 85).addBox(-7.4F, -4F, 0.6F, 15F, 3F, 2F)
                        .texOffs(110, 35).addBox(-4F, -5F, 3.6F, 8F, 6F, 2F)
                        .texOffs(244, 80).addBox(-2F, -3.6F, 5F, 4F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("ripe_blasted_2_head",
                CubeListBuilder.create()
                        .texOffs(88, 85).addBox(-3.4F, -5.6F, 0F, 3F, 3F, 2F)
                        .texOffs(220, 63).addBox(0.6F, -6.4F, 0.2F, 3F, 4F, 2F)
                        .texOffs(224, 94).addBox(-6.4F, -2.4F, 0F, 13F, 2F, 2F)
                        .texOffs(130, 35).addBox(-1.4F, -5F, 2F, 3F, 6F, 2F),
                PartPose.offset(0F, -5F, 0F));
        tail.addOrReplaceChild("ripe_blasted_2_tail",
                CubeListBuilder.create()
                        .texOffs(140, 35).addBox(-2.5F, -4F, -1.5F, 5F, 5F, 3F)
                        .texOffs(0, 98).addBox(-1F, -5.4F, -0.5F, 2F, 2F, 2F),
                PartPose.offset(0F, -2F, 0.6F));
        trunk.addOrReplaceChild("ripe_blasted_3",
                CubeListBuilder.create()
                        .texOffs(98, 85).addBox(-8F, -8F, -8.4F, 3F, 3F, 2F)
                        .texOffs(230, 63).addBox(5F, -8.6F, -8.4F, 3F, 4F, 2F)
                        .texOffs(108, 85).addBox(-9F, -2.4F, -9.4F, 3F, 3F, 2F)
                        .texOffs(8, 98).addBox(6.4F, -2F, -9.4F, 3F, 2F, 2F)
                        .texOffs(118, 85).addBox(-2F, -10F, -8.8F, 3F, 3F, 2F)
                        .texOffs(128, 85).addBox(-4.6F, 1.8F, -10F, 2F, 3F, 2F)
                        .texOffs(18, 98).addBox(2.8F, 1.8F, -10F, 2F, 2F, 2F)
                        .texOffs(136, 85).addBox(-8.4F, -8F, 1F, 3F, 3F, 2F)
                        .texOffs(146, 85).addBox(5.4F, -8.4F, 1F, 3F, 3F, 2F)
                        .texOffs(26, 98).addBox(-9F, -2F, 1.4F, 3F, 2F, 2F)
                        .texOffs(156, 85).addBox(6.4F, -2.8F, 1.4F, 3F, 3F, 2F)
                        .texOffs(166, 85).addBox(-1.4F, -10.4F, 1.2F, 3F, 3F, 2F)
                        .texOffs(240, 63).addBox(-5F, -1F, 4.4F, 3F, 3F, 3F)
                        .texOffs(0, 69).addBox(2F, -5.6F, 4.6F, 3F, 3F, 3F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("ripe_blasted_3_head",
                CubeListBuilder.create()
                        .texOffs(178, 50).addBox(-1.6F, -9F, 0.6F, 3F, 5F, 2F)
                        .texOffs(12, 69).addBox(-5.6F, -6.4F, 0.4F, 2F, 4F, 2F)
                        .texOffs(20, 69).addBox(3.8F, -6.8F, 0.4F, 2F, 4F, 2F)
                        .texOffs(176, 85).addBox(-7.6F, -3.6F, 0.6F, 2F, 3F, 2F)
                        .texOffs(184, 85).addBox(5.8F, -3.8F, 0.6F, 2F, 3F, 2F),
                PartPose.offset(0F, -5F, 0F));
        tail.addOrReplaceChild("ripe_blasted_3_tail",
                CubeListBuilder.create()
                        .texOffs(28, 69).addBox(-3.4F, -5.4F, -1F, 2F, 4F, 2F)
                        .texOffs(36, 69).addBox(1.4F, -5.8F, -1F, 2F, 4F, 2F)
                        .texOffs(44, 69).addBox(-1.5F, -7.4F, -0.8F, 3F, 3F, 3F),
                PartPose.offset(0F, -2F, 0.6F));
    }
}
