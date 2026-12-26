// Written by tools/sculpt.py from tools/creatures/malkuth_beasts.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** The word they turned into screech owl is a name. */
public class ScreechOwlModel extends EntityModel<LivingEntityRenderState> {
    public ScreechOwlModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4F, -7.6F, -3.4F, 8F, 12F, 7F)
                        .texOffs(84, 19).addBox(-3.4F, 3F, -2.8F, 7F, 3F, 6F)
                        .texOffs(46, 31).addBox(-3.6F, -9F, -3F, 7F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 14F, 0F, 0.17453F, 0F, 0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(104, 0).addBox(-2.6F, -0.6F, -0.6F, 5F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 4F, 3F, 0.24435F, 0F, 0F));
        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(30, 0).addBox(-5F, -8F, -4F, 10F, 9F, 8F)
                        .texOffs(72, 31).addBox(-4F, -9F, -3.4F, 8F, 2F, 7F)
                        .texOffs(102, 31).addBox(-0.8F, -4.4F, -5.4F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -8F, -0.4F, -0.17453F, 0F, 0F));
        PartDefinition wingLeft = body.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(66, 0).addBox(-0.6F, -0.6F, -2F, 8F, 1F, 11F),
                PartPose.offset(3.8F, -7F, 0.4F));
        wingLeft.addOrReplaceChild("tip_left",
                CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-0.4F, -0.5F, -1.6F, 12F, 1F, 11F),
                PartPose.offset(6.6F, 0.1F, -0.4F));
        PartDefinition legLeft = body.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(116, 0).addBox(-1.3F, -1F, -1.3F, 3F, 5F, 3F),
                PartPose.offset(2F, 4.4F, -0.4F));
        PartDefinition clawLeft = legLeft.addOrReplaceChild("claw_left",
                CubeListBuilder.create()
                        .texOffs(110, 31).addBox(-1.5F, 0F, -1.6F, 3F, 1F, 3F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition toe0Left = clawLeft.addOrReplaceChild("toe0_left",
                CubeListBuilder.create()
                        .texOffs(0, 43).addBox(-0.5F, -0.2F, -2.6F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(-1.1F, 0.3F, -1.3F, 0F, 0.27925F, 0F));
        toe0Left.addOrReplaceChild("nail0_left",
                CubeListBuilder.create()
                        .texOffs(122, 19).addBox(-0.4F, -0.1F, -2F, 1F, 1F, 2F),
                PartPose.offset(0F, 0F, -2.5F));
        PartDefinition toe1Left = clawLeft.addOrReplaceChild("toe1_left",
                CubeListBuilder.create()
                        .texOffs(8, 43).addBox(-0.5F, -0.2F, -3F, 1F, 1F, 3F),
                PartPose.offset(0F, 0.3F, -1.3F));
        toe1Left.addOrReplaceChild("nail1_left",
                CubeListBuilder.create()
                        .texOffs(122, 31).addBox(-0.4F, -0.1F, -2F, 1F, 1F, 2F),
                PartPose.offset(0F, 0F, -2.9F));
        PartDefinition toe2Left = clawLeft.addOrReplaceChild("toe2_left",
                CubeListBuilder.create()
                        .texOffs(16, 43).addBox(-0.5F, -0.2F, -2.6F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(1.1F, 0.3F, -1.3F, 0F, -0.27925F, 0F));
        toe2Left.addOrReplaceChild("nail2_left",
                CubeListBuilder.create()
                        .texOffs(76, 43).addBox(-0.4F, -0.1F, -2F, 1F, 1F, 2F),
                PartPose.offset(0F, 0F, -2.5F));
        clawLeft.addOrReplaceChild("thumb_left",
                CubeListBuilder.create()
                        .texOffs(24, 43).addBox(-0.5F, -0.2F, -0.2F, 1F, 1F, 3F),
                PartPose.offset(0F, 0.3F, 0.9F));
        PartDefinition wingRight = body.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(46, 19).addBox(-7F, -0.6F, -2F, 8F, 1F, 11F),
                PartPose.offset(-3.8F, -7F, 0.4F));
        wingRight.addOrReplaceChild("tip_right",
                CubeListBuilder.create()
                        .texOffs(0, 31).addBox(-11.6F, -0.5F, -1.6F, 12F, 1F, 11F),
                PartPose.offset(-6.6F, 0.1F, -0.4F));
        PartDefinition legRight = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(110, 19).addBox(-1.3F, -1F, -1.3F, 3F, 5F, 3F),
                PartPose.offset(-2F, 4.4F, -0.4F));
        PartDefinition clawRight = legRight.addOrReplaceChild("claw_right",
                CubeListBuilder.create()
                        .texOffs(32, 43).addBox(-1.5F, 0F, -1.6F, 3F, 1F, 3F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition toe0Right = clawRight.addOrReplaceChild("toe0_right",
                CubeListBuilder.create()
                        .texOffs(44, 43).addBox(-0.5F, -0.2F, -2.6F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(-1.1F, 0.3F, -1.3F, 0F, 0.27925F, 0F));
        toe0Right.addOrReplaceChild("nail0_right",
                CubeListBuilder.create()
                        .texOffs(82, 43).addBox(-0.4F, -0.1F, -2F, 1F, 1F, 2F),
                PartPose.offset(0F, 0F, -2.5F));
        PartDefinition toe1Right = clawRight.addOrReplaceChild("toe1_right",
                CubeListBuilder.create()
                        .texOffs(52, 43).addBox(-0.5F, -0.2F, -3F, 1F, 1F, 3F),
                PartPose.offset(0F, 0.3F, -1.3F));
        toe1Right.addOrReplaceChild("nail1_right",
                CubeListBuilder.create()
                        .texOffs(88, 43).addBox(-0.4F, -0.1F, -2F, 1F, 1F, 2F),
                PartPose.offset(0F, 0F, -2.9F));
        PartDefinition toe2Right = clawRight.addOrReplaceChild("toe2_right",
                CubeListBuilder.create()
                        .texOffs(60, 43).addBox(-0.5F, -0.2F, -2.6F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(1.1F, 0.3F, -1.3F, 0F, -0.27925F, 0F));
        toe2Right.addOrReplaceChild("nail2_right",
                CubeListBuilder.create()
                        .texOffs(94, 43).addBox(-0.4F, -0.1F, -2F, 1F, 1F, 2F),
                PartPose.offset(0F, 0F, -2.5F));
        clawRight.addOrReplaceChild("thumb_right",
                CubeListBuilder.create()
                        .texOffs(68, 43).addBox(-0.5F, -0.2F, -0.2F, 1F, 1F, 3F),
                PartPose.offset(0F, 0.3F, 0.9F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
