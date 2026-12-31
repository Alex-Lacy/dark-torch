// Written by tools/sculpt.py from tools/creatures/garden_fledge_flier.py. Change that, not this.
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

/** A grown bird of the loft, with every mark one may have. Whoever draws it hides those it has not. */
public class FledgeFlierModel extends EntityModel<LivingEntityRenderState> {
    public FledgeFlierModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition bird = root.addOrReplaceChild("bird",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        bird.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(124, 15).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F)
                        .texOffs(76, 100).addBox(-1.5F, 3F, -2.8F, 3F, 1F, 4F),
                PartPose.offset(2F, -4F, 0F));
        bird.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(122, 28).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F)
                        .texOffs(90, 100).addBox(-1.5F, 3F, -2.8F, 3F, 1F, 4F),
                PartPose.offset(-2F, -4F, 0F));
        PartDefinition body = bird.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -7.6F, 1F, -0.43633F, 0F, 0F));
        body.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(66, 0).addBox(-4.5F, -3F, -4.5F, 9F, 6F, 7F)
                        .texOffs(0, 0).addBox(-3.5F, -4F, -4.5F, 7F, 8F, 7F)
                        .texOffs(82, 62).addBox(-3.5F, -2.6F, -6.5F, 7F, 6F, 3F)
                        .texOffs(54, 100).addBox(-2.5F, -1.4F, -7.4F, 5F, 4F, 2F)
                        .texOffs(102, 62).addBox(-3.5F, -3.4F, 1.5F, 7F, 6F, 3F)
                        .texOffs(38, 91).addBox(-2.5F, -3F, 3.5F, 5F, 4F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(0, 73).addBox(-2.5F, -1.6F, -2.5F, 5F, 4F, 5F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(0F, -2F, -5F, 0.43633F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, -0.5F));
        PartDefinition skull = head.addOrReplaceChild("skull",
                CubeListBuilder.create()
                        .texOffs(18, 62).addBox(-3.5F, -4.5F, -3F, 7F, 5F, 5F, new CubeDeformation(0.04F))
                        .texOffs(104, 15).addBox(-2.5F, -5.5F, -3F, 5F, 7F, 5F, new CubeDeformation(0.04F))
                        .texOffs(0, 28).addBox(-2.5F, -4.5F, -4F, 5F, 5F, 7F, new CubeDeformation(0.04F))
                        .texOffs(104, 100).addBox(-1F, -2.7F, -7F, 2F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        skull.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(114, 100).addBox(-1F, -1F, -1F, 2F, 2F, 2F)
                        .texOffs(0, 107).addBox(-1.38F, -1F, -0.6F, 2F, 2F, 2F, new CubeDeformation(0.33F)),
                PartPose.offset(2.68F, -2.55F, -3.18F));
        skull.addOrReplaceChild("eyelid_left",
                CubeListBuilder.create()
                        .texOffs(8, 107).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(1.3F, -2.55F, -2F));
        skull.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(16, 107).addBox(-1F, -1F, -1F, 2F, 2F, 2F)
                        .texOffs(24, 107).addBox(-0.62F, -1F, -0.6F, 2F, 2F, 2F, new CubeDeformation(0.33F)),
                PartPose.offset(-2.68F, -2.55F, -3.18F));
        skull.addOrReplaceChild("eyelid_right",
                CubeListBuilder.create()
                        .texOffs(32, 107).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(-1.3F, -2.55F, -2F));
        PartDefinition wings1 = body.addOrReplaceChild("wings1",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition wings1Left = wings1.addOrReplaceChild("wings1_left",
                CubeListBuilder.create()
                        .texOffs(0, 40).addBox(0F, -1F, -2F, 10F, 2F, 9F),
                PartPose.offsetAndRotation(4.9F, 1.6F, -4.4F, 1.0821F, -1.501F, 0.05236F));
        wings1Left.addOrReplaceChild("wings1_left_outer",
                CubeListBuilder.create()
                        .texOffs(20, 73).addBox(0F, -0.5F, -1.9F, 9F, 1F, 8F),
                PartPose.offset(3.6F, 0F, 0F));
        PartDefinition wings1Right = wings1.addOrReplaceChild("wings1_right",
                CubeListBuilder.create()
                        .texOffs(38, 40).addBox(-10F, -1F, -2F, 10F, 2F, 9F),
                PartPose.offsetAndRotation(-4.9F, 1.6F, -4.4F, 1.0821F, 1.501F, -0.05236F));
        wings1Right.addOrReplaceChild("wings1_right_outer",
                CubeListBuilder.create()
                        .texOffs(54, 73).addBox(-9F, -0.5F, -1.9F, 9F, 1F, 8F),
                PartPose.offset(-3.6F, 0F, 0F));
        PartDefinition wings2 = body.addOrReplaceChild("wings2",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition wings2Left = wings2.addOrReplaceChild("wings2_left",
                CubeListBuilder.create()
                        .texOffs(76, 40).addBox(0F, -1F, -2F, 10F, 2F, 9F),
                PartPose.offsetAndRotation(2.6F, -1.4F, -1.2F, -0.13963F, -0.66323F, -0.90757F));
        wings2Left.addOrReplaceChild("wings2_left_outer",
                CubeListBuilder.create()
                        .texOffs(88, 73).addBox(0F, -0.5F, -1.9F, 9F, 1F, 8F),
                PartPose.offset(3F, 0F, 0F));
        PartDefinition wings2Right = wings2.addOrReplaceChild("wings2_right",
                CubeListBuilder.create()
                        .texOffs(0, 51).addBox(-10F, -1F, -2F, 10F, 2F, 9F),
                PartPose.offsetAndRotation(-2.6F, -1.4F, -1.2F, -0.13963F, 0.66323F, 0.90757F));
        wings2Right.addOrReplaceChild("wings2_right_outer",
                CubeListBuilder.create()
                        .texOffs(0, 82).addBox(-9F, -0.5F, -1.9F, 9F, 1F, 8F),
                PartPose.offset(-3F, 0F, 0F));
        PartDefinition wings3 = body.addOrReplaceChild("wings3",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition wings3Left = wings3.addOrReplaceChild("wings3_left",
                CubeListBuilder.create()
                        .texOffs(38, 51).addBox(0F, -1F, -2F, 10F, 2F, 9F),
                PartPose.offsetAndRotation(6.8F, 6.80757F, -3.00449F, 2.2579F, -1.1229F, -1.327F));
        wings3Left.addOrReplaceChild("wings3_left_outer",
                CubeListBuilder.create()
                        .texOffs(34, 82).addBox(0F, -0.5F, -1.9F, 9F, 1F, 8F),
                PartPose.offset(3F, 0F, 0F));
        PartDefinition wings3Right = wings3.addOrReplaceChild("wings3_right",
                CubeListBuilder.create()
                        .texOffs(76, 51).addBox(-10F, -1F, -2F, 10F, 2F, 9F),
                PartPose.offsetAndRotation(-6.8F, 6.80757F, -3.00449F, 2.2579F, 1.1229F, 1.327F));
        wings3Right.addOrReplaceChild("wings3_right_outer",
                CubeListBuilder.create()
                        .texOffs(68, 82).addBox(-9F, -0.5F, -1.9F, 9F, 1F, 8F),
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
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        haloOwn.addOrReplaceChild("halo_own_1",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        haloOwn.addOrReplaceChild("halo_own_2",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        haloOwn.addOrReplaceChild("halo_own_3",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        haloOwn.addOrReplaceChild("halo_own_4",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        haloOwn.addOrReplaceChild("halo_own_5",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        haloOwn.addOrReplaceChild("halo_own_6",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        haloOwn.addOrReplaceChild("halo_own_7",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition haloKept = halo.addOrReplaceChild("halo_kept",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        haloKept.addOrReplaceChild("halo_kept_0",
                CubeListBuilder.create()
                        .texOffs(56, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        haloKept.addOrReplaceChild("halo_kept_1",
                CubeListBuilder.create()
                        .texOffs(72, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        haloKept.addOrReplaceChild("halo_kept_2",
                CubeListBuilder.create()
                        .texOffs(56, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        haloKept.addOrReplaceChild("halo_kept_3",
                CubeListBuilder.create()
                        .texOffs(72, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        haloKept.addOrReplaceChild("halo_kept_4",
                CubeListBuilder.create()
                        .texOffs(56, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        haloKept.addOrReplaceChild("halo_kept_5",
                CubeListBuilder.create()
                        .texOffs(72, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        haloKept.addOrReplaceChild("halo_kept_6",
                CubeListBuilder.create()
                        .texOffs(56, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        haloKept.addOrReplaceChild("halo_kept_7",
                CubeListBuilder.create()
                        .texOffs(72, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition crooked = head.addOrReplaceChild("crooked",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(4F, -9.9F, 0F, 0.10472F, 0F, -0.48869F));
        PartDefinition crookedOwn = crooked.addOrReplaceChild("crooked_own",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_0",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_1",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_2",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_3",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_4",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_5",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_6",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_7",
                CubeListBuilder.create()
                        .texOffs(40, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition crookedKept = crooked.addOrReplaceChild("crooked_kept",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_0",
                CubeListBuilder.create()
                        .texOffs(56, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_1",
                CubeListBuilder.create()
                        .texOffs(72, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_2",
                CubeListBuilder.create()
                        .texOffs(56, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_3",
                CubeListBuilder.create()
                        .texOffs(72, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_4",
                CubeListBuilder.create()
                        .texOffs(56, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_5",
                CubeListBuilder.create()
                        .texOffs(72, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_6",
                CubeListBuilder.create()
                        .texOffs(56, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_7",
                CubeListBuilder.create()
                        .texOffs(72, 107).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition cap = head.addOrReplaceChild("cap",
                CubeListBuilder.create(),
                PartPose.offset(0F, -6.5F, -0.5F));
        cap.addOrReplaceChild("cap_own",
                CubeListBuilder.create()
                        .texOffs(0, 15).addBox(-4.5F, -1.6F, -4.5F, 9F, 4F, 9F)
                        .texOffs(54, 91).addBox(-2.5F, -3.6F, -2.5F, 5F, 2F, 5F)
                        .texOffs(122, 62).addBox(-4.48F, 2.4F, -4.52F, 2F, 2F, 1F)
                        .texOffs(122, 73).addBox(-0.5F, 2.4F, -4.52F, 2F, 2F, 1F)
                        .texOffs(122, 100).addBox(2.48F, 2.4F, -4.52F, 2F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        cap.addOrReplaceChild("cap_kept",
                CubeListBuilder.create()
                        .texOffs(36, 15).addBox(-4.5F, -1.6F, -4.5F, 9F, 4F, 9F)
                        .texOffs(74, 91).addBox(-2.5F, -3.6F, -2.5F, 5F, 2F, 5F)
                        .texOffs(114, 107).addBox(-4.48F, 2.4F, -4.52F, 2F, 2F, 1F)
                        .texOffs(120, 107).addBox(-0.5F, 2.4F, -4.52F, 2F, 2F, 1F)
                        .texOffs(0, 111).addBox(2.48F, 2.4F, -4.52F, 2F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition shard = head.addOrReplaceChild("shard",
                CubeListBuilder.create(),
                PartPose.offset(-2.3F, -2.2F, -4.85F));
        shard.addOrReplaceChild("shard_own",
                CubeListBuilder.create()
                        .texOffs(114, 40).addBox(-3.2F, -4.7F, -0.6F, 6F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.34907F));
        shard.addOrReplaceChild("shard_own_side",
                CubeListBuilder.create()
                        .texOffs(98, 28).addBox(-1F, -3.4F, -0.4F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(-1.7F, -0.4F, 0.4F, -0.24435F, 0F, 0F));
        shard.addOrReplaceChild("shard_kept",
                CubeListBuilder.create()
                        .texOffs(114, 51).addBox(-3.2F, -4.7F, -0.6F, 6F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.34907F));
        shard.addOrReplaceChild("shard_kept_side",
                CubeListBuilder.create()
                        .texOffs(110, 28).addBox(-1F, -3.4F, -0.4F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(-1.7F, -0.4F, 0.4F, -0.24435F, 0F, 0F));
        shard.addOrReplaceChild("lid",
                CubeListBuilder.create()
                        .texOffs(6, 111).addBox(-1.5F, -0.6F, -0.6F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(4.6F, -0.26F, 0.18F, 0F, 0F, -0.45379F));
        tail.addOrReplaceChild("tail_stub",
                CubeListBuilder.create()
                        .texOffs(22, 91).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.68068F, 0F, 0F));
        PartDefinition tailCrescent = tail.addOrReplaceChild("tail_crescent",
                CubeListBuilder.create()
                        .texOffs(88, 107).addBox(-3F, -1F, -1F, 6F, 2F, 2F)
                        .texOffs(102, 82).addBox(-1F, -1F, -6F, 2F, 3F, 6F),
                PartPose.offsetAndRotation(0F, -1.5F, 5F, 0.13963F, 0F, 0F));
        PartDefinition crescentLeft = tailCrescent.addOrReplaceChild("crescent_left",
                CubeListBuilder.create()
                        .texOffs(118, 82).addBox(-1F, -5F, -0.95F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(2.5F, 0.6F, 0F, -0.50615F, 0F, 0.7854F));
        crescentLeft.addOrReplaceChild("crescent_horn_left",
                CubeListBuilder.create()
                        .texOffs(120, 91).addBox(-0.95F, -4F, -0.9F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -4.3F, 0F, 0F, 0F, -1.0821F));
        PartDefinition crescentRight = tailCrescent.addOrReplaceChild("crescent_right",
                CubeListBuilder.create()
                        .texOffs(94, 91).addBox(-1F, -5F, -0.95F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(-2.5F, 0.6F, 0F, -0.50615F, 0F, -0.7854F));
        crescentRight.addOrReplaceChild("crescent_horn_right",
                CubeListBuilder.create()
                        .texOffs(68, 100).addBox(-0.95F, -4F, -0.9F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -4.3F, 0F, 0F, 0F, 1.0821F));
        PartDefinition tailFish = tail.addOrReplaceChild("tail_fish",
                CubeListBuilder.create()
                        .texOffs(42, 62).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(0F, 0F, -1F, 0.13963F, 0F, 0F));
        tailFish.addOrReplaceChild("fish_up",
                CubeListBuilder.create()
                        .texOffs(98, 0).addBox(-1F, -2F, 0F, 2F, 4F, 9F),
                PartPose.offsetAndRotation(0F, 0F, 5.6F, 0.66323F, 0F, 0F));
        tailFish.addOrReplaceChild("fish_down",
                CubeListBuilder.create()
                        .texOffs(72, 15).addBox(-1F, -2F, 0F, 2F, 4F, 9F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 5.6F, -0.55851F, 0F, 0F));
        PartDefinition tailWheat = tail.addOrReplaceChild("tail_wheat",
                CubeListBuilder.create()
                        .texOffs(24, 28).addBox(-1F, -1F, 0F, 2F, 2F, 10F),
                PartPose.offsetAndRotation(0F, 0F, -1F, 0.66323F, 0F, 0F));
        tailWheat.addOrReplaceChild("wheat_ear",
                CubeListBuilder.create()
                        .texOffs(48, 28).addBox(-2.5F, -2F, 0F, 5F, 4F, 8F)
                        .texOffs(104, 107).addBox(-1.5F, -1F, 8F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 9.2F, -1.2566F, 0F, 0F));
        tail.addOrReplaceChild("tail_bob",
                CubeListBuilder.create()
                        .texOffs(0, 91).addBox(-3.5F, -2.5F, 0.5F, 7F, 5F, 4F)
                        .texOffs(0, 62).addBox(-2.5F, -3.5F, 0.53F, 5F, 7F, 4F)
                        .texOffs(74, 28).addBox(-2.47F, -2.47F, -0.5F, 5F, 5F, 7F),
                PartPose.offsetAndRotation(0F, -1.5F, -0.5F, 0.41888F, 0F, 0F));
        PartDefinition tailFan = tail.addOrReplaceChild("tail_fan",
                CubeListBuilder.create()
                        .texOffs(62, 62).addBox(-1.5F, -1F, -6F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, 4F, 0.20944F, 0F, 0F));
        tailFan.addOrReplaceChild("fan_0",
                CubeListBuilder.create()
                        .texOffs(120, 0).addBox(-1F, -9F, -0.5F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.24F, -0.83776F, 0F, -0.87266F));
        tailFan.addOrReplaceChild("fan_1",
                CubeListBuilder.create()
                        .texOffs(120, 0).addBox(-1F, -9F, -0.5F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.12F, -0.83776F, 0F, -0.43633F));
        tailFan.addOrReplaceChild("fan_2",
                CubeListBuilder.create()
                        .texOffs(120, 0).addBox(-1F, -9F, -0.5F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.83776F, 0F, 0F));
        tailFan.addOrReplaceChild("fan_3",
                CubeListBuilder.create()
                        .texOffs(120, 0).addBox(-1F, -9F, -0.5F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.12F, -0.83776F, 0F, 0.43633F));
        tailFan.addOrReplaceChild("fan_4",
                CubeListBuilder.create()
                        .texOffs(120, 0).addBox(-1F, -9F, -0.5F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.24F, -0.83776F, 0F, 0.87266F));
        PartDefinition tailPlumes = tail.addOrReplaceChild("tail_plumes",
                CubeListBuilder.create()
                        .texOffs(62, 62).addBox(-1.5F, -1F, -6F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, 4F, 0.20944F, 0F, 0F));
        tailPlumes.addOrReplaceChild("plume_0",
                CubeListBuilder.create()
                        .texOffs(94, 15).addBox(-1.5F, -11F, -1F, 3F, 11F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.94248F, 0F, -0.85521F));
        tailPlumes.addOrReplaceChild("plume_1",
                CubeListBuilder.create()
                        .texOffs(94, 15).addBox(-1.5F, -11F, -1F, 3F, 11F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0.15F, -0.54105F, 0F, 0F));
        tailPlumes.addOrReplaceChild("plume_2",
                CubeListBuilder.create()
                        .texOffs(94, 15).addBox(-1.5F, -11F, -1F, 3F, 11F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.94248F, 0F, 0.85521F));
        PartDefinition tailStreamer = tail.addOrReplaceChild("tail_streamer",
                CubeListBuilder.create()
                        .texOffs(102, 91).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.76794F, 0F, 0F));
        PartDefinition streamer1 = tailStreamer.addOrReplaceChild("streamer_1",
                CubeListBuilder.create()
                        .texOffs(0, 100).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 6F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 5.7F, -0.24435F, 0F, 0F));
        PartDefinition streamer2 = streamer1.addOrReplaceChild("streamer_2",
                CubeListBuilder.create()
                        .texOffs(18, 100).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 5.7F, -0.59341F, 0F, 0F));
        streamer2.addOrReplaceChild("streamer_3",
                CubeListBuilder.create()
                        .texOffs(36, 100).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 6F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 5.7F, -0.62832F, 0F, 0F));
        tail.addOrReplaceChild("tail_feather",
                CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 14F),
                PartPose.offsetAndRotation(0F, 0F, -0.5F, 0.55851F, 0.43633F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
