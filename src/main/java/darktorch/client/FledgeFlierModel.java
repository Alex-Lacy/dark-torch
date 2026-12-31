// Written by tools/sculpt.py from tools/creatures/garden_fledge_flier.py. Change that, not this.
package darktorch.client;

import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A grown bird of the loft, with every mark one may have. Whoever draws it hides those it has not. */
public class FledgeFlierModel extends EntityModel<LivingEntityRenderState> {
    /** Every tail it may have, on the part "tail". Show one. */
    public static final List<String> TAILS = List.of(
            "tail_stub", "tail_crescent", "tail_fish", "tail_wheat", "tail_bob", "tail_fan",
            "tail_plumes", "tail_streamer", "tail_feather", "tail_keter_plume", "tail_chokmah_star", "tail_binah_veil",
            "tail_daat_fork", "tail_chesed_lotus", "tail_gevurah_blade", "tail_tiferet_twin", "tail_netzach_stem", "tail_hod_zigzag",
            "tail_yesod_horns", "tail_malkuth_links", "tail_paradise_sprig");

    public FledgeFlierModel(ModelPart root) {
        super(root);
        ModelPart tail = root.getChild("bird").getChild("body").getChild("tail");
        for (String t : TAILS) tail.getChild(t).visible = t.equals("tail_stub");
        root.getChild("bird").getChild("body").getChild("neck").getChild("hackles").visible = false;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition bird = root.addOrReplaceChild("bird",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        bird.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(250, 0).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F)
                        .texOffs(200, 83).addBox(-1.5F, 3F, -2.8F, 3F, 1F, 4F),
                PartPose.offset(2F, -4F, 0F));
        bird.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(252, 21).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F)
                        .texOffs(214, 83).addBox(-1.5F, 3F, -2.8F, 3F, 1F, 4F),
                PartPose.offset(-2F, -4F, 0F));
        PartDefinition body = bird.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -7.6F, 1F, -0.43633F, 0F, 0F));
        body.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(160, 0).addBox(-4.5F, -3F, -4.5F, 9F, 6F, 7F)
                        .texOffs(46, 0).addBox(-3.5F, -4F, -4.5F, 7F, 8F, 7F)
                        .texOffs(222, 45).addBox(-3.5F, -2.6F, -6.5F, 7F, 6F, 3F)
                        .texOffs(138, 83).addBox(-2.5F, -1.4F, -7.4F, 5F, 4F, 2F)
                        .texOffs(0, 56).addBox(-3.5F, -3.4F, 1.5F, 7F, 6F, 3F)
                        .texOffs(162, 74).addBox(-2.5F, -3F, 3.5F, 5F, 4F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(20, 56).addBox(-2.5F, -1.6F, -2.5F, 5F, 4F, 5F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(0F, -2F, -5F, 0.43633F, 0F, 0F));
        neck.addOrReplaceChild("throat",
                CubeListBuilder.create()
                        .texOffs(72, 74).addBox(-2F, -1.4F, -1.9F, 4F, 4F, 4F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hackles = neck.addOrReplaceChild("hackles",
                CubeListBuilder.create(),
                PartPose.offset(0F, -0.6F, 1.7F));
        hackles.addOrReplaceChild("hackle_middle",
                CubeListBuilder.create()
                        .texOffs(244, 56).addBox(-2F, -6F, -0.5F, 4F, 6F, 1F)
                        .texOffs(250, 34).addBox(-1F, -8F, -0.5F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -0.35F, 0.25F, -0.97738F, 0F, 0F));
        hackles.addOrReplaceChild("hackle_left",
                CubeListBuilder.create()
                        .texOffs(244, 56).addBox(-2F, -5F, -0.5F, 4F, 5F, 1F)
                        .texOffs(250, 34).addBox(-1F, -7F, -0.5F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(1.6F, 0.5F, -0.1F, -1.0123F, 0F, 0.59341F));
        hackles.addOrReplaceChild("hackle_right",
                CubeListBuilder.create()
                        .texOffs(244, 56).addBox(-2F, -5F, -0.5F, 4F, 5F, 1F)
                        .texOffs(250, 34).addBox(-1F, -7F, -0.5F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(-1.6F, 0.5F, -0.1F, -1.0123F, 0F, -0.59341F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, -0.5F));
        PartDefinition skull = head.addOrReplaceChild("skull",
                CubeListBuilder.create()
                        .texOffs(10, 45).addBox(-3.5F, -4.5F, -3F, 7F, 5F, 5F, new CubeDeformation(0.04F))
                        .texOffs(66, 21).addBox(-2.5F, -5.5F, -3F, 5F, 7F, 5F, new CubeDeformation(0.06F))
                        .texOffs(86, 21).addBox(-2.5F, -4.5F, -4F, 5F, 5F, 7F, new CubeDeformation(0.02F))
                        .texOffs(228, 83).addBox(-1F, -2.7F, -7F, 2F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        skull.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(248, 83).addBox(-1F, -1F, -1F, 2F, 2F, 2F)
                        .texOffs(20, 90).addBox(-1.38F, -1F, -0.6F, 2F, 2F, 2F, new CubeDeformation(0.33F)),
                PartPose.offset(2.68F, -2.55F, -3.18F));
        skull.addOrReplaceChild("eyelid_left",
                CubeListBuilder.create()
                        .texOffs(28, 90).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(1.3F, -2.55F, -2F));
        skull.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(36, 90).addBox(-1F, -1F, -1F, 2F, 2F, 2F)
                        .texOffs(44, 90).addBox(-0.62F, -1F, -0.6F, 2F, 2F, 2F, new CubeDeformation(0.33F)),
                PartPose.offset(-2.68F, -2.55F, -3.18F));
        skull.addOrReplaceChild("eyelid_right",
                CubeListBuilder.create()
                        .texOffs(52, 90).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(-1.3F, -2.55F, -2F));
        PartDefinition wings1 = body.addOrReplaceChild("wings1",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition wings1Left = wings1.addOrReplaceChild("wings1_left",
                CubeListBuilder.create()
                        .texOffs(0, 34).addBox(0F, -1F, -2F, 10F, 2F, 9F),
                PartPose.offsetAndRotation(4.9F, 1.6F, -4.4F, 1.0821F, -1.501F, 0.05236F));
        wings1Left.addOrReplaceChild("wings1_left_outer",
                CubeListBuilder.create()
                        .texOffs(40, 56).addBox(0F, -0.5F, -1.9F, 9F, 1F, 8F),
                PartPose.offset(3.6F, 0F, 0F));
        PartDefinition wings1Right = wings1.addOrReplaceChild("wings1_right",
                CubeListBuilder.create()
                        .texOffs(38, 34).addBox(-10F, -1F, -2F, 10F, 2F, 9F),
                PartPose.offsetAndRotation(-4.9F, 1.6F, -4.4F, 1.0821F, 1.501F, -0.05236F));
        wings1Right.addOrReplaceChild("wings1_right_outer",
                CubeListBuilder.create()
                        .texOffs(74, 56).addBox(-9F, -0.5F, -1.9F, 9F, 1F, 8F),
                PartPose.offset(-3.6F, 0F, 0F));
        PartDefinition wings2 = body.addOrReplaceChild("wings2",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition wings2Left = wings2.addOrReplaceChild("wings2_left",
                CubeListBuilder.create()
                        .texOffs(76, 34).addBox(0F, -1F, -2F, 10F, 2F, 9F),
                PartPose.offsetAndRotation(2.6F, -1.4F, -1.2F, -0.13963F, -0.66323F, -0.90757F));
        wings2Left.addOrReplaceChild("wings2_left_outer",
                CubeListBuilder.create()
                        .texOffs(108, 56).addBox(0F, -0.5F, -1.9F, 9F, 1F, 8F),
                PartPose.offset(3F, 0F, 0F));
        PartDefinition wings2Right = wings2.addOrReplaceChild("wings2_right",
                CubeListBuilder.create()
                        .texOffs(114, 34).addBox(-10F, -1F, -2F, 10F, 2F, 9F),
                PartPose.offsetAndRotation(-2.6F, -1.4F, -1.2F, -0.13963F, 0.66323F, 0.90757F));
        wings2Right.addOrReplaceChild("wings2_right_outer",
                CubeListBuilder.create()
                        .texOffs(142, 56).addBox(-9F, -0.5F, -1.9F, 9F, 1F, 8F),
                PartPose.offset(-3F, 0F, 0F));
        PartDefinition wings3 = body.addOrReplaceChild("wings3",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition wings3Left = wings3.addOrReplaceChild("wings3_left",
                CubeListBuilder.create()
                        .texOffs(152, 34).addBox(0F, -1F, -2F, 10F, 2F, 9F),
                PartPose.offsetAndRotation(6.8F, 6.80757F, -3.00449F, 2.2579F, -1.1229F, -1.327F));
        wings3Left.addOrReplaceChild("wings3_left_outer",
                CubeListBuilder.create()
                        .texOffs(176, 56).addBox(0F, -0.5F, -1.9F, 9F, 1F, 8F),
                PartPose.offset(3F, 0F, 0F));
        PartDefinition wings3Right = wings3.addOrReplaceChild("wings3_right",
                CubeListBuilder.create()
                        .texOffs(190, 34).addBox(-10F, -1F, -2F, 10F, 2F, 9F),
                PartPose.offsetAndRotation(-6.8F, 6.80757F, -3.00449F, 2.2579F, 1.1229F, 1.327F));
        wings3Right.addOrReplaceChild("wings3_right_outer",
                CubeListBuilder.create()
                        .texOffs(210, 56).addBox(-9F, -0.5F, -1.9F, 9F, 1F, 8F),
                PartPose.offset(-3F, 0F, 0F));
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -1.4F, 6F, 0.43633F, 0F, 0F));
        PartDefinition halo = head.addOrReplaceChild("halo",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -9.5F, 0F, 0.2618F, 0F, 0F));
        PartDefinition haloOwn = halo.addOrReplaceChild("halo_own",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        haloOwn.addOrReplaceChild("halo_own_0",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        haloOwn.addOrReplaceChild("halo_own_1",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        haloOwn.addOrReplaceChild("halo_own_2",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        haloOwn.addOrReplaceChild("halo_own_3",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        haloOwn.addOrReplaceChild("halo_own_4",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        haloOwn.addOrReplaceChild("halo_own_5",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        haloOwn.addOrReplaceChild("halo_own_6",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        haloOwn.addOrReplaceChild("halo_own_7",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition haloKept = halo.addOrReplaceChild("halo_kept",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        haloKept.addOrReplaceChild("halo_kept_0",
                CubeListBuilder.create()
                        .texOffs(76, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        haloKept.addOrReplaceChild("halo_kept_1",
                CubeListBuilder.create()
                        .texOffs(92, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        haloKept.addOrReplaceChild("halo_kept_2",
                CubeListBuilder.create()
                        .texOffs(76, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        haloKept.addOrReplaceChild("halo_kept_3",
                CubeListBuilder.create()
                        .texOffs(92, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        haloKept.addOrReplaceChild("halo_kept_4",
                CubeListBuilder.create()
                        .texOffs(76, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        haloKept.addOrReplaceChild("halo_kept_5",
                CubeListBuilder.create()
                        .texOffs(92, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        haloKept.addOrReplaceChild("halo_kept_6",
                CubeListBuilder.create()
                        .texOffs(76, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        haloKept.addOrReplaceChild("halo_kept_7",
                CubeListBuilder.create()
                        .texOffs(92, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition crooked = head.addOrReplaceChild("crooked",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(4F, -9.9F, 0F, 0.10472F, 0F, -0.48869F));
        PartDefinition crookedOwn = crooked.addOrReplaceChild("crooked_own",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_0",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_1",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_2",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_3",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_4",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_5",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_6",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_7",
                CubeListBuilder.create()
                        .texOffs(60, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition crookedKept = crooked.addOrReplaceChild("crooked_kept",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_0",
                CubeListBuilder.create()
                        .texOffs(76, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_1",
                CubeListBuilder.create()
                        .texOffs(92, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_2",
                CubeListBuilder.create()
                        .texOffs(76, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_3",
                CubeListBuilder.create()
                        .texOffs(92, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_4",
                CubeListBuilder.create()
                        .texOffs(76, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_5",
                CubeListBuilder.create()
                        .texOffs(92, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_6",
                CubeListBuilder.create()
                        .texOffs(76, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_7",
                CubeListBuilder.create()
                        .texOffs(92, 90).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition cap = head.addOrReplaceChild("cap",
                CubeListBuilder.create(),
                PartPose.offset(0F, -6.5F, -0.5F));
        cap.addOrReplaceChild("cap_own",
                CubeListBuilder.create()
                        .texOffs(192, 0).addBox(-4.5F, -1.6F, -4.5F, 9F, 4F, 9F)
                        .texOffs(178, 74).addBox(-2.5F, -3.6F, -2.5F, 5F, 2F, 5F)
                        .texOffs(250, 45).addBox(-4.48F, 2.4F, -4.52F, 2F, 2F, 1F)
                        .texOffs(82, 95).addBox(-0.5F, 2.4F, -4.52F, 2F, 2F, 1F)
                        .texOffs(88, 95).addBox(2.48F, 2.4F, -4.52F, 2F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        cap.addOrReplaceChild("cap_kept",
                CubeListBuilder.create()
                        .texOffs(0, 21).addBox(-4.5F, -1.6F, -4.5F, 9F, 4F, 9F)
                        .texOffs(198, 74).addBox(-2.5F, -3.6F, -2.5F, 5F, 2F, 5F)
                        .texOffs(94, 95).addBox(-4.48F, 2.4F, -4.52F, 2F, 2F, 1F)
                        .texOffs(100, 95).addBox(-0.5F, 2.4F, -4.52F, 2F, 2F, 1F)
                        .texOffs(106, 95).addBox(2.48F, 2.4F, -4.52F, 2F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition shard = head.addOrReplaceChild("shard",
                CubeListBuilder.create(),
                PartPose.offset(-2.3F, -2.2F, -4.85F));
        PartDefinition shardOwn = shard.addOrReplaceChild("shard_own",
                CubeListBuilder.create()
                        .texOffs(0, 65).addBox(-2.7F, -3.9F, -0.65F, 5F, 4F, 5F)
                        .texOffs(108, 90).addBox(-1.9F, -4.9F, 0.6F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.12217F));
        PartDefinition shardOwnSide = shard.addOrReplaceChild("shard_own_side",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.12217F));
        shardOwn.addOrReplaceChild("shard_own_point_0",
                CubeListBuilder.create()
                        .texOffs(238, 83).addBox(-1.5F, -1.5F, -0.97F, 3F, 3F, 2F),
                PartPose.offsetAndRotation(-1.15F, -0.05F, 0.35F, 0F, 0F, 0.7854F));
        shardOwn.addOrReplaceChild("shard_own_point_1",
                CubeListBuilder.create()
                        .texOffs(120, 90).addBox(-1F, -1F, -0.97F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(1.15F, -0.35F, 0.35F, 0F, 0F, 0.7854F));
        shardOwnSide.addOrReplaceChild("shard_own_side_point_0",
                CubeListBuilder.create()
                        .texOffs(128, 90).addBox(-0.97F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.7F, 0F, 1.4F, 0.7854F, 0F, 0F));
        shardOwnSide.addOrReplaceChild("shard_own_side_point_1",
                CubeListBuilder.create()
                        .texOffs(152, 83).addBox(-0.95F, -1.5F, -1.5F, 2F, 3F, 3F),
                PartPose.offsetAndRotation(-1.7F, -0.3F, 3.3F, 0.7854F, 0F, 0F));
        PartDefinition shardKept = shard.addOrReplaceChild("shard_kept",
                CubeListBuilder.create()
                        .texOffs(20, 65).addBox(-2.7F, -3.9F, -0.65F, 5F, 4F, 5F)
                        .texOffs(136, 90).addBox(-1.9F, -4.9F, 0.6F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.12217F));
        PartDefinition shardKeptSide = shard.addOrReplaceChild("shard_kept_side",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.12217F));
        shardKept.addOrReplaceChild("shard_kept_point_0",
                CubeListBuilder.create()
                        .texOffs(0, 90).addBox(-1.5F, -1.5F, -0.97F, 3F, 3F, 2F),
                PartPose.offsetAndRotation(-1.15F, -0.05F, 0.35F, 0F, 0F, 0.7854F));
        shardKept.addOrReplaceChild("shard_kept_point_1",
                CubeListBuilder.create()
                        .texOffs(148, 90).addBox(-1F, -1F, -0.97F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(1.15F, -0.35F, 0.35F, 0F, 0F, 0.7854F));
        shardKeptSide.addOrReplaceChild("shard_kept_side_point_0",
                CubeListBuilder.create()
                        .texOffs(156, 90).addBox(-0.97F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.7F, 0F, 1.4F, 0.7854F, 0F, 0F));
        shardKeptSide.addOrReplaceChild("shard_kept_side_point_1",
                CubeListBuilder.create()
                        .texOffs(162, 83).addBox(-0.95F, -1.5F, -1.5F, 2F, 3F, 3F),
                PartPose.offsetAndRotation(-1.7F, -0.3F, 3.3F, 0.7854F, 0F, 0F));
        shard.addOrReplaceChild("lid",
                CubeListBuilder.create()
                        .texOffs(128, 95).addBox(-1.5F, -0.6F, -0.6F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(4.6F, -0.26F, 0.4F, 0F, 0F, -0.45379F));
        tail.addOrReplaceChild("tail_stub",
                CubeListBuilder.create()
                        .texOffs(88, 74).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.68068F, 0F, 0F));
        PartDefinition tailCrescent = tail.addOrReplaceChild("tail_crescent",
                CubeListBuilder.create()
                        .texOffs(164, 90).addBox(-3F, -1F, -1F, 6F, 2F, 2F)
                        .texOffs(40, 65).addBox(-1F, -1F, -6F, 2F, 3F, 6F),
                PartPose.offsetAndRotation(0F, -1.5F, 5F, 0.13963F, 0F, 0F));
        PartDefinition crescentLeft = tailCrescent.addOrReplaceChild("crescent_left",
                CubeListBuilder.create()
                        .texOffs(218, 74).addBox(-1F, -5F, -0.95F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(2.5F, 0.6F, 0F, -0.50615F, 0F, 0.7854F));
        crescentLeft.addOrReplaceChild("crescent_horn_left",
                CubeListBuilder.create()
                        .texOffs(172, 83).addBox(-0.95F, -4F, -0.9F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -4.3F, 0F, 0F, 0F, -1.0821F));
        PartDefinition crescentRight = tailCrescent.addOrReplaceChild("crescent_right",
                CubeListBuilder.create()
                        .texOffs(226, 74).addBox(-1F, -5F, -0.95F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(-2.5F, 0.6F, 0F, -0.50615F, 0F, -0.7854F));
        crescentRight.addOrReplaceChild("crescent_horn_right",
                CubeListBuilder.create()
                        .texOffs(180, 83).addBox(-0.95F, -4F, -0.9F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -4.3F, 0F, 0F, 0F, 1.0821F));
        PartDefinition tailFish = tail.addOrReplaceChild("tail_fish",
                CubeListBuilder.create()
                        .texOffs(34, 45).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(0F, 0F, -1F, 0.13963F, 0F, 0F));
        tailFish.addOrReplaceChild("fish_up",
                CubeListBuilder.create()
                        .texOffs(228, 0).addBox(-1F, -2F, 0F, 2F, 4F, 9F),
                PartPose.offsetAndRotation(0F, 0F, 5.6F, 0.66323F, 0F, 0F));
        tailFish.addOrReplaceChild("fish_down",
                CubeListBuilder.create()
                        .texOffs(36, 21).addBox(-1F, -2F, 0F, 2F, 4F, 9F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 5.6F, -0.55851F, 0F, 0F));
        PartDefinition tailWheat = tail.addOrReplaceChild("tail_wheat",
                CubeListBuilder.create()
                        .texOffs(110, 21).addBox(-1F, -1F, 0F, 2F, 2F, 10F),
                PartPose.offsetAndRotation(0F, 0F, -1F, 0.66323F, 0F, 0F));
        tailWheat.addOrReplaceChild("wheat_ear",
                CubeListBuilder.create()
                        .texOffs(134, 21).addBox(-2.5F, -2F, 0F, 5F, 4F, 8F)
                        .texOffs(180, 90).addBox(-1.5F, -1F, 8F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 9.2F, -1.2566F, 0F, 0F));
        tail.addOrReplaceChild("tail_bob",
                CubeListBuilder.create()
                        .texOffs(56, 65).addBox(-3.5F, -2.5F, 0.5F, 7F, 5F, 4F)
                        .texOffs(222, 21).addBox(-2.5F, -3.5F, 0.53F, 5F, 7F, 4F)
                        .texOffs(160, 21).addBox(-2.47F, -2.47F, -0.5F, 5F, 5F, 7F),
                PartPose.offsetAndRotation(0F, -1.5F, -0.5F, 0.41888F, 0F, 0F));
        PartDefinition tailFan = tail.addOrReplaceChild("tail_fan",
                CubeListBuilder.create()
                        .texOffs(54, 45).addBox(-1.5F, -1F, -6F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, 4F, 0.20944F, 0F, 0F));
        tailFan.addOrReplaceChild("fan_0",
                CubeListBuilder.create()
                        .texOffs(122, 0).addBox(-1F, -12F, -0.5F, 2F, 12F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.24F, -0.45379F, 0F, -0.94248F));
        tailFan.addOrReplaceChild("fan_1",
                CubeListBuilder.create()
                        .texOffs(122, 0).addBox(-1F, -12F, -0.5F, 2F, 12F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.12F, -0.66323F, 0F, -0.47124F));
        tailFan.addOrReplaceChild("fan_2",
                CubeListBuilder.create()
                        .texOffs(122, 0).addBox(-1F, -12F, -0.5F, 2F, 12F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.80285F, 0F, 0F));
        tailFan.addOrReplaceChild("fan_3",
                CubeListBuilder.create()
                        .texOffs(122, 0).addBox(-1F, -12F, -0.5F, 2F, 12F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.12F, -0.66323F, 0F, 0.47124F));
        tailFan.addOrReplaceChild("fan_4",
                CubeListBuilder.create()
                        .texOffs(122, 0).addBox(-1F, -12F, -0.5F, 2F, 12F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.24F, -0.45379F, 0F, 0.94248F));
        PartDefinition tailPlumes = tail.addOrReplaceChild("tail_plumes",
                CubeListBuilder.create()
                        .texOffs(54, 45).addBox(-1.5F, -1F, -6F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, 4F, 0.20944F, 0F, 0F));
        tailPlumes.addOrReplaceChild("plume_0",
                CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-1.5F, -13F, -1F, 3F, 13F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.47124F, 0F, -0.87266F));
        tailPlumes.addOrReplaceChild("plume_1",
                CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-1.5F, -13F, -1F, 3F, 13F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.15F, -0.7854F, 0F, 0.034907F));
        tailPlumes.addOrReplaceChild("plume_2",
                CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-1.5F, -13F, -1F, 3F, 13F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -1.0821F, 0F, 0.97738F));
        PartDefinition tailStreamer = tail.addOrReplaceChild("tail_streamer",
                CubeListBuilder.create()
                        .texOffs(234, 74).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.76794F, 0F, 0F));
        PartDefinition streamer1 = tailStreamer.addOrReplaceChild("streamer_1",
                CubeListBuilder.create()
                        .texOffs(0, 83).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 6F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 5.7F, -0.24435F, 0F, 0F));
        PartDefinition streamer2 = streamer1.addOrReplaceChild("streamer_2",
                CubeListBuilder.create()
                        .texOffs(18, 83).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 5.7F, -0.59341F, 0F, 0F));
        streamer2.addOrReplaceChild("streamer_3",
                CubeListBuilder.create()
                        .texOffs(36, 83).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 6F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 5.7F, -0.62832F, 0F, 0F));
        tail.addOrReplaceChild("tail_feather",
                CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 14F),
                PartPose.offsetAndRotation(0F, 0F, -0.5F, 0.55851F, 0.43633F, 0F));
        PartDefinition tailKeterPlume = tail.addOrReplaceChild("tail_keter_plume",
                CubeListBuilder.create()
                        .texOffs(54, 83).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F)
                        .texOffs(78, 65).addBox(-1F, -1F, 2F, 2F, 2F, 7F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.80285F, 0F, 0F));
        PartDefinition keter1 = tailKeterPlume.addOrReplaceChild("keter_1",
                CubeListBuilder.create()
                        .texOffs(74, 45).addBox(-0.95F, -0.95F, 0F, 2F, 2F, 8F),
                PartPose.offsetAndRotation(0F, 0F, 8.6F, -0.83776F, 0F, 0F));
        keter1.addOrReplaceChild("keter_2",
                CubeListBuilder.create()
                        .texOffs(104, 74).addBox(-3.5F, -1F, 1F, 7F, 2F, 6F)
                        .texOffs(94, 45).addBox(-2.5F, -0.94F, 0F, 5F, 2F, 8F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 7.6F, -0.41888F, 0F, 0.66323F));
        PartDefinition tailChokmahStar = tail.addOrReplaceChild("tail_chokmah_star",
                CubeListBuilder.create()
                        .texOffs(54, 83).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F)
                        .texOffs(68, 83).addBox(-1F, -1F, 2F, 2F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.69813F, 0F, 0F));
        PartDefinition chokmahStar = tailChokmahStar.addOrReplaceChild("chokmah_star",
                CubeListBuilder.create()
                        .texOffs(190, 90).addBox(-5.5F, -1F, -1F, 11F, 2F, 2F)
                        .texOffs(58, 21).addBox(-1F, -5.5F, -1F, 2F, 11F, 2F, new CubeDeformation(-0.05F))
                        .texOffs(228, 34).addBox(-1F, -1F, -4.5F, 2F, 2F, 9F, new CubeDeformation(-0.1F))
                        .texOffs(130, 74).addBox(-2F, -2F, -2F, 4F, 4F, 4F, new CubeDeformation(-0.35F)),
                PartPose.offsetAndRotation(0F, 0F, 7.6F, -0.34907F, 0.34907F, 0F));
        chokmahStar.addOrReplaceChild("chokmah_rays",
                CubeListBuilder.create()
                        .texOffs(216, 90).addBox(-5F, -1F, -1F, 10F, 2F, 2F, new CubeDeformation(-0.15F))
                        .texOffs(184, 21).addBox(-1F, -5F, -1F, 2F, 10F, 2F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7854F));
        PartDefinition tailBinahVeil = tail.addOrReplaceChild("tail_binah_veil",
                CubeListBuilder.create()
                        .texOffs(54, 83).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.45379F, 0F, 0F));
        PartDefinition binahArmLeft = tailBinahVeil.addOrReplaceChild("binah_arm_left",
                CubeListBuilder.create()
                        .texOffs(120, 45).addBox(-1F, -1F, 0F, 2F, 2F, 8F),
                PartPose.offsetAndRotation(1F, -0.2F, 1.6F, 0.48869F, 0.73304F, 0F));
        binahArmLeft.addOrReplaceChild("binah_fall_left",
                CubeListBuilder.create()
                        .texOffs(192, 21).addBox(-2.5F, -1F, 0F, 5F, 2F, 10F),
                PartPose.offsetAndRotation(0F, 0F, 7F, -2.1293F, 0F, 0F));
        PartDefinition binahArmRight = tailBinahVeil.addOrReplaceChild("binah_arm_right",
                CubeListBuilder.create()
                        .texOffs(140, 45).addBox(-1F, -1F, 0F, 2F, 2F, 8F),
                PartPose.offsetAndRotation(-1F, -0.2F, 1.6F, 0.48869F, -0.73304F, 0F));
        binahArmRight.addOrReplaceChild("binah_fall_right",
                CubeListBuilder.create()
                        .texOffs(192, 21).addBox(-2.5F, -1F, 0F, 5F, 2F, 10F),
                PartPose.offsetAndRotation(0F, 0F, 7F, -2.1293F, 0F, 0F));
        PartDefinition tailDaatFork = tail.addOrReplaceChild("tail_daat_fork",
                CubeListBuilder.create()
                        .texOffs(54, 45).addBox(-1.5F, -1F, -6F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, 4F, 0.20944F, 0F, 0F));
        tailDaatFork.addOrReplaceChild("daat_solid",
                CubeListBuilder.create()
                        .texOffs(130, 0).addBox(-3F, -12F, -1F, 5F, 12F, 2F),
                PartPose.offsetAndRotation(-1.3F, 0F, 0F, -0.76794F, 0F, -0.59341F));
        tailDaatFork.addOrReplaceChild("daat_hollow",
                CubeListBuilder.create()
                        .texOffs(144, 0).addBox(-2F, -12F, -1F, 2F, 12F, 2F)
                        .texOffs(152, 0).addBox(2F, -12F, -1F, 2F, 12F, 2F)
                        .texOffs(240, 90).addBox(0F, -12F, -1F, 2F, 2F, 2F)
                        .texOffs(248, 90).addBox(0F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(1.3F, 0F, 0.1F, -0.76794F, 0F, 0.59341F));
        PartDefinition tailChesedLotus = tail.addOrReplaceChild("tail_chesed_lotus",
                CubeListBuilder.create()
                        .texOffs(54, 45).addBox(-1.5F, -1F, -6F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, 4F, 0.20944F, 0F, 0F));
        tailChesedLotus.addOrReplaceChild("chesed_0",
                CubeListBuilder.create()
                        .texOffs(240, 21).addBox(-2F, -9F, -1F, 4F, 9F, 2F)
                        .texOffs(112, 95).addBox(-1F, -10F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.54105F, 0F, -1.6232F));
        tailChesedLotus.addOrReplaceChild("chesed_1",
                CubeListBuilder.create()
                        .texOffs(240, 21).addBox(-2F, -9F, -1F, 4F, 9F, 2F)
                        .texOffs(112, 95).addBox(-1F, -10F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.07F, -0.66323F, 0F, -1.0821F));
        tailChesedLotus.addOrReplaceChild("chesed_2",
                CubeListBuilder.create()
                        .texOffs(240, 21).addBox(-2F, -9F, -1F, 4F, 9F, 2F)
                        .texOffs(112, 95).addBox(-1F, -10F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.14F, -0.7854F, 0F, -0.54105F));
        tailChesedLotus.addOrReplaceChild("chesed_3",
                CubeListBuilder.create()
                        .texOffs(240, 21).addBox(-2F, -9F, -1F, 4F, 9F, 2F)
                        .texOffs(112, 95).addBox(-1F, -10F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.21F, -0.90757F, 0F, 0F));
        tailChesedLotus.addOrReplaceChild("chesed_4",
                CubeListBuilder.create()
                        .texOffs(240, 21).addBox(-2F, -9F, -1F, 4F, 9F, 2F)
                        .texOffs(112, 95).addBox(-1F, -10F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.28F, -0.7854F, 0F, 0.54105F));
        tailChesedLotus.addOrReplaceChild("chesed_5",
                CubeListBuilder.create()
                        .texOffs(240, 21).addBox(-2F, -9F, -1F, 4F, 9F, 2F)
                        .texOffs(112, 95).addBox(-1F, -10F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.35F, -0.66323F, 0F, 1.0821F));
        tailChesedLotus.addOrReplaceChild("chesed_6",
                CubeListBuilder.create()
                        .texOffs(240, 21).addBox(-2F, -9F, -1F, 4F, 9F, 2F)
                        .texOffs(112, 95).addBox(-1F, -10F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.42F, -0.54105F, 0F, 1.6232F));
        tailChesedLotus.addOrReplaceChild("chesed_in_0",
                CubeListBuilder.create()
                        .texOffs(82, 83).addBox(-2F, -5F, -1F, 4F, 5F, 2F)
                        .texOffs(120, 95).addBox(-1F, -6F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.4F, 1F, -1.1868F, 0F, -0.73304F));
        tailChesedLotus.addOrReplaceChild("chesed_in_1",
                CubeListBuilder.create()
                        .texOffs(82, 83).addBox(-2F, -5F, -1F, 4F, 5F, 2F)
                        .texOffs(120, 95).addBox(-1F, -6F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.4F, 1.07F, -1.1868F, 0F, 0F));
        tailChesedLotus.addOrReplaceChild("chesed_in_2",
                CubeListBuilder.create()
                        .texOffs(82, 83).addBox(-2F, -5F, -1F, 4F, 5F, 2F)
                        .texOffs(120, 95).addBox(-1F, -6F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.4F, 1.14F, -1.1868F, 0F, 0.73304F));
        PartDefinition tailGevurahBlade = tail.addOrReplaceChild("tail_gevurah_blade",
                CubeListBuilder.create()
                        .texOffs(54, 83).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F)
                        .texOffs(10, 90).addBox(-1F, -1F, 2F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.8203F, 0F, 0F));
        tailGevurahBlade.addOrReplaceChild("gevurah_blade",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1F, -2.5F, 1F, 2F, 5F, 16F)
                        .texOffs(0, 45).addBox(-1.5F, -4.5F, 0F, 3F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 4.5F, 0F, 0F, 0.55851F));
        PartDefinition tailTiferetTwin = tail.addOrReplaceChild("tail_tiferet_twin",
                CubeListBuilder.create()
                        .texOffs(54, 45).addBox(-1.5F, -1F, -6F, 3F, 3F, 7F)
                        .texOffs(0, 95).addBox(-4.3F, -0.75F, -0.8F, 9F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -1F, 4F, 0.20944F, 0F, 0F));
        tailTiferetTwin.addOrReplaceChild("tiferet_left",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.5F, -14F, -1F, 3F, 14F, 2F),
                PartPose.offsetAndRotation(3.3F, 0F, 0F, -0.5236F, 0F, 0F));
        tailTiferetTwin.addOrReplaceChild("tiferet_right",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.5F, -14F, -1F, 3F, 14F, 2F),
                PartPose.offsetAndRotation(-3.3F, 0F, 0F, -0.5236F, 0F, 0F));
        PartDefinition tailNetzachStem = tail.addOrReplaceChild("tail_netzach_stem",
                CubeListBuilder.create()
                        .texOffs(54, 83).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.66323F, 0F, 0F));
        PartDefinition netzach0 = tailNetzachStem.addOrReplaceChild("netzach_0",
                CubeListBuilder.create()
                        .texOffs(242, 45).addBox(-1F, -6F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 2F, -1.3614F, 0F, 0F));
        PartDefinition netzachLeft = netzach0.addOrReplaceChild("netzach_left",
                CubeListBuilder.create()
                        .texOffs(94, 83).addBox(-0.95F, -5F, -0.95F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, -5.3F, 0F, 0.20944F, 0F, 0.73304F));
        netzachLeft.addOrReplaceChild("netzach_left_up",
                CubeListBuilder.create()
                        .texOffs(102, 83).addBox(-0.9F, -5F, -0.9F, 2F, 5F, 2F)
                        .texOffs(188, 83).addBox(-1.5F, -7F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, 0.59341F, 0F, 0.38397F));
        netzachLeft.addOrReplaceChild("netzach_left_down",
                CubeListBuilder.create()
                        .texOffs(102, 83).addBox(-0.9F, -5F, -0.9F, 2F, 5F, 2F)
                        .texOffs(188, 83).addBox(-1.5F, -7F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.59341F, 0F, -0.38397F));
        PartDefinition netzachRight = netzach0.addOrReplaceChild("netzach_right",
                CubeListBuilder.create()
                        .texOffs(110, 83).addBox(-0.95F, -5F, -0.95F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, -5.3F, 0F, 0.20944F, 0F, -0.73304F));
        netzachRight.addOrReplaceChild("netzach_right_up",
                CubeListBuilder.create()
                        .texOffs(102, 83).addBox(-0.9F, -5F, -0.9F, 2F, 5F, 2F)
                        .texOffs(188, 83).addBox(-1.5F, -7F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, 0.59341F, 0F, -0.38397F));
        netzachRight.addOrReplaceChild("netzach_right_down",
                CubeListBuilder.create()
                        .texOffs(102, 83).addBox(-0.9F, -5F, -0.9F, 2F, 5F, 2F)
                        .texOffs(188, 83).addBox(-1.5F, -7F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.59341F, 0F, 0.38397F));
        PartDefinition tailHodZigzag = tail.addOrReplaceChild("tail_hod_zigzag",
                CubeListBuilder.create()
                        .texOffs(54, 83).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.5236F, 0F, 0F));
        PartDefinition hod0 = tailHodZigzag.addOrReplaceChild("hod_0",
                CubeListBuilder.create()
                        .texOffs(96, 65).addBox(-3F, -1F, 0F, 6F, 2F, 7F),
                PartPose.offsetAndRotation(0F, 0F, 2F, 0.73304F, 0F, 0F));
        PartDefinition hod1 = hod0.addOrReplaceChild("hod_1",
                CubeListBuilder.create()
                        .texOffs(122, 65).addBox(-3F, -1F, 0F, 6F, 2F, 7F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 6.2F, -1.9548F, 0F, 0F));
        PartDefinition hod2 = hod1.addOrReplaceChild("hod_2",
                CubeListBuilder.create()
                        .texOffs(148, 65).addBox(-3F, -1F, 0F, 6F, 2F, 7F),
                PartPose.offsetAndRotation(0F, 0F, 6.2F, 1.9548F, 0F, 0F));
        hod2.addOrReplaceChild("hod_3",
                CubeListBuilder.create()
                        .texOffs(174, 65).addBox(-3F, -1F, 0F, 6F, 2F, 7F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 6.2F, -1.9548F, 0F, 0F));
        PartDefinition tailYesodHorns = tail.addOrReplaceChild("tail_yesod_horns",
                CubeListBuilder.create()
                        .texOffs(54, 83).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.34907F, 0F, 0F));
        PartDefinition yesodLeft = tailYesodHorns.addOrReplaceChild("yesod_left",
                CubeListBuilder.create()
                        .texOffs(160, 45).addBox(-2F, -2F, 0F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(1F, 0F, 1F, -0.24435F, 1.0123F, 0F));
        PartDefinition yesodLeft1 = yesodLeft.addOrReplaceChild("yesod_left_1",
                CubeListBuilder.create()
                        .texOffs(200, 65).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0.2F, 4.8F, 0.97738F, -0.59341F, 0F));
        yesodLeft1.addOrReplaceChild("yesod_left_2",
                CubeListBuilder.create()
                        .texOffs(146, 74).addBox(-1F, -1F, 0F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 5F, 0.62832F, 0F, 0F));
        PartDefinition yesodRight = tailYesodHorns.addOrReplaceChild("yesod_right",
                CubeListBuilder.create()
                        .texOffs(160, 45).addBox(-2F, -2F, 0F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(-1F, 0F, 1F, -0.24435F, -1.0123F, 0F));
        PartDefinition yesodRight1 = yesodRight.addOrReplaceChild("yesod_right_1",
                CubeListBuilder.create()
                        .texOffs(200, 65).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0.2F, 4.8F, 0.97738F, 0.59341F, 0F));
        yesodRight1.addOrReplaceChild("yesod_right_2",
                CubeListBuilder.create()
                        .texOffs(146, 74).addBox(-1F, -1F, 0F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 5F, 0.62832F, 0F, 0F));
        PartDefinition tailMalkuthLinks = tail.addOrReplaceChild("tail_malkuth_links",
                CubeListBuilder.create()
                        .texOffs(54, 83).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 1.0123F, 0F, 0F));
        PartDefinition malkuth1 = tailMalkuthLinks.addOrReplaceChild("malkuth_1",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 2F, -1.0472F, 0F, 0F));
        PartDefinition malkuth2 = malkuth1.addOrReplaceChild("malkuth_2",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 4.4F, -0.62832F, 0F, 0F));
        PartDefinition malkuth3 = malkuth2.addOrReplaceChild("malkuth_3",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 4.4F, -0.5236F, 0F, 0F));
        malkuth1.addOrReplaceChild("malkuth_link_1",
                CubeListBuilder.create()
                        .texOffs(218, 65).addBox(-3.5F, -1F, 0F, 2F, 2F, 7F)
                        .texOffs(236, 65).addBox(1.5F, -1F, 0F, 2F, 2F, 7F)
                        .texOffs(22, 95).addBox(-1.5F, -1F, 0F, 3F, 2F, 2F)
                        .texOffs(32, 95).addBox(-1.5F, -1F, 5F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.20944F));
        malkuth2.addOrReplaceChild("malkuth_link_2",
                CubeListBuilder.create()
                        .texOffs(0, 74).addBox(-3.5F, -1F, 0F, 2F, 2F, 7F)
                        .texOffs(18, 74).addBox(1.5F, -1F, 0F, 2F, 2F, 7F)
                        .texOffs(42, 95).addBox(-1.5F, -1F, 0F, 3F, 2F, 2F)
                        .texOffs(52, 95).addBox(-1.5F, -1F, 5F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.7802F));
        malkuth3.addOrReplaceChild("malkuth_link_3",
                CubeListBuilder.create()
                        .texOffs(36, 74).addBox(-3.5F, -1F, 0F, 2F, 2F, 7F)
                        .texOffs(54, 74).addBox(1.5F, -1F, 0F, 2F, 2F, 7F)
                        .texOffs(62, 95).addBox(-1.5F, -1F, 0F, 3F, 2F, 2F)
                        .texOffs(72, 95).addBox(-1.5F, -1F, 5F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.20944F));
        PartDefinition tailParadiseSprig = tail.addOrReplaceChild("tail_paradise_sprig",
                CubeListBuilder.create()
                        .texOffs(54, 83).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 4F)
                        .texOffs(180, 45).addBox(-1F, -1F, 2F, 2F, 2F, 8F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.97738F, 0F, 0F));
        tailParadiseSprig.addOrReplaceChild("paradise_left",
                CubeListBuilder.create()
                        .texOffs(200, 45).addBox(-1.5F, -1F, 0F, 3F, 2F, 8F)
                        .texOffs(118, 83).addBox(-2.5F, -0.95F, 1.5F, 5F, 2F, 5F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 9.2F, 0.34907F, 1.0472F, -0.27925F));
        tailParadiseSprig.addOrReplaceChild("paradise_right",
                CubeListBuilder.create()
                        .texOffs(200, 45).addBox(-1.5F, -1F, 0F, 3F, 2F, 8F)
                        .texOffs(118, 83).addBox(-2.5F, -0.95F, 1.5F, 5F, 2F, 5F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 9.2F, 0.34907F, -1.0472F, 0.27925F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
