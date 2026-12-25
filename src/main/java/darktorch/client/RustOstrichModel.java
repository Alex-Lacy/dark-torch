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

/** She scorneth the horse and his rider. */
public class RustOstrichModel extends EntityModel<LivingEntityRenderState> {
    public RustOstrichModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5F, -5F, -7F, 10F, 10F, 14F)
                        .texOffs(18, 24).addBox(-4F, -6.6F, -5F, 8F, 2F, 11F)
                        .texOffs(56, 24).addBox(-4F, 4F, -5F, 8F, 3F, 10F)
                        .texOffs(58, 38).addBox(-4F, -4F, -9F, 8F, 7F, 3F),
                PartPose.offset(0F, -4F, 0F));
        body.addOrReplaceChild("rump",
                CubeListBuilder.create()
                        .texOffs(92, 24).addBox(-3F, -4F, 0F, 6F, 8F, 5F)
                        .texOffs(0, 38).addBox(-2F, -7F, 2F, 4F, 8F, 4F)
                        .texOffs(114, 24).addBox(-4F, -5F, 1.4F, 2F, 9F, 3F)
                        .texOffs(16, 38).addBox(2F, -5F, 1.4F, 2F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -3F, 6F, -0.41888F, 0F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(114, 0).addBox(-1.4F, -8F, -1.4F, 3F, 10F, 3F)
                        .texOffs(80, 38).addBox(-2F, -2F, -2F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(0F, -2F, -7.6F, 0.5236F, 0F, 0F));
        PartDefinition neckB = neck.addOrReplaceChild("neck_b",
                CubeListBuilder.create()
                        .texOffs(26, 38).addBox(-1.1F, -8F, -1.1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -7.6F, 0F, -0.41888F, 0F, 0F));
        PartDefinition head = neckB.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(96, 38).addBox(-1.9F, -3.2F, -2.4F, 4F, 4F, 4F)
                        .texOffs(36, 50).addBox(-1.4F, -1F, -5.4F, 3F, 1F, 3F)
                        .texOffs(76, 50).addBox(-1.4F, -5F, -1F, 1F, 2F, 1F)
                        .texOffs(124, 24).addBox(0.2F, -5.6F, 0F, 1F, 3F, 1F)
                        .texOffs(80, 50).addBox(1F, -4.8F, -1.4F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -7.6F, 0F, -0.069813F, 0F, 0F));
        head.addOrReplaceChild("beak",
                CubeListBuilder.create()
                        .texOffs(48, 50).addBox(-1.3F, 0F, -3.2F, 3F, 1F, 3F),
                PartPose.offset(0F, 0.2F, -2F));
        body.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-0.6F, 0F, -2F, 1F, 7F, 7F)
                        .texOffs(34, 38).addBox(-0.1F, 4F, 1F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(5F, -3F, -3F, 0.34907F, 0F, -0.17453F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(80, 0).addBox(-1.9F, -1F, -2.4F, 4F, 9F, 5F),
                PartPose.offset(3.2F, 3F, 0.6F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-1F, -1F, -1.1F, 2F, 13F, 2F)
                        .texOffs(16, 50).addBox(-1.2F, -1.2F, -1.3F, 2F, 2F, 3F),
                PartPose.offset(0F, 8.4F, 0F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(112, 38).addBox(-1.2F, 0F, -4.6F, 2F, 2F, 6F)
                        .texOffs(60, 50).addBox(0.8F, 0.2F, -2.6F, 1F, 1F, 3F)
                        .texOffs(84, 50).addBox(-0.7F, 0.3F, -5.8F, 1F, 1F, 2F),
                PartPose.offset(0F, 11.6F, 0F));
        body.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(98, 0).addBox(-0.6F, 0F, -2F, 1F, 7F, 7F)
                        .texOffs(46, 38).addBox(-0.9F, 4F, 1F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(-5F, -3F, -3F, 0.34907F, 0F, 0.17453F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-1.9F, -1F, -2.4F, 4F, 9F, 5F),
                PartPose.offset(-3.2F, 3F, 0.6F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-1F, -1F, -1.1F, 2F, 13F, 2F)
                        .texOffs(26, 50).addBox(-1.2F, -1.2F, -1.3F, 2F, 2F, 3F),
                PartPose.offset(0F, 8.4F, 0F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-1.2F, 0F, -4.6F, 2F, 2F, 6F)
                        .texOffs(68, 50).addBox(-2F, 0.2F, -2.6F, 1F, 1F, 3F)
                        .texOffs(90, 50).addBox(-0.7F, 0.3F, -5.8F, 1F, 1F, 2F),
                PartPose.offset(0F, 11.6F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
