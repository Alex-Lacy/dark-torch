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

/** It waits for your torch to go out. */
public class JackalModel extends EntityModel<LivingEntityRenderState> {
    public JackalModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-3F, -3F, -9F, 6F, 8F, 8F)
                        .texOffs(104, 0).addBox(-2.4F, -2.4F, -1.4F, 5F, 5F, 7F)
                        .texOffs(46, 21).addBox(-2.7F, -2.8F, 5F, 5F, 6F, 5F)
                        .texOffs(0, 0).addBox(-3.3F, -3.6F, -8.6F, 7F, 4F, 17F)
                        .texOffs(76, 0).addBox(-1F, -4.4F, -8F, 2F, 2F, 12F),
                PartPose.offset(0F, 9F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(0, 21).addBox(-2.2F, -2.4F, -6F, 4F, 5F, 7F)
                        .texOffs(0, 33).addBox(-2.6F, -3F, -4F, 5F, 4F, 5F),
                PartPose.offsetAndRotation(0F, -1F, -8F, -0.59341F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(108, 21).addBox(-2.4F, -2.6F, -4.4F, 5F, 5F, 5F)
                        .texOffs(52, 33).addBox(-1.2F, -0.7F, -9.6F, 2F, 2F, 6F)
                        .texOffs(64, 42).addBox(-0.8F, -1F, -10F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -0.4F, -5.4F, 0.5236F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(68, 33).addBox(-1F, 0F, -6.4F, 2F, 1F, 7F)
                        .texOffs(102, 33).addBox(-0.9F, -0.7F, -6.2F, 2F, 1F, 5F),
                PartPose.offset(0F, 1.1F, -2.6F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(116, 33).addBox(-1.5F, -3.6F, -0.5F, 3F, 4F, 1F)
                        .texOffs(48, 42).addBox(-1F, -5.6F, -0.4F, 2F, 2F, 1F)
                        .texOffs(124, 33).addBox(-0.5F, -7.2F, -0.3F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1.6F, -2F, -0.6F, -0.10472F, -0.31416F, 0.20944F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(0, 42).addBox(-1.5F, -3.6F, -0.5F, 3F, 4F, 1F)
                        .texOffs(54, 42).addBox(-1F, -5.6F, -0.4F, 2F, 2F, 1F)
                        .texOffs(60, 42).addBox(-0.5F, -7.2F, -0.3F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1.6F, -2F, -0.6F, -0.10472F, 0.31416F, -0.20944F));
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(86, 33).addBox(-1.2F, -1F, -1F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -1.6F, 9.4F, -0.90757F, 0F, 0F));
        tail.addOrReplaceChild("brush",
                CubeListBuilder.create()
                        .texOffs(66, 21).addBox(-1.7F, -1.6F, -0.6F, 3F, 3F, 8F),
                PartPose.offsetAndRotation(0F, 0.2F, 4.4F, -0.24435F, 0F, 0F));
        PartDefinition fLeft = body.addOrReplaceChild("f_left",
                CubeListBuilder.create()
                        .texOffs(88, 21).addBox(-1.2F, -2.4F, -1.7F, 2F, 8F, 3F),
                PartPose.offset(2F, 2F, -6.6F));
        PartDefinition fLowLeft = fLeft.addOrReplaceChild("f_low_left",
                CubeListBuilder.create()
                        .texOffs(20, 33).addBox(-0.9F, -0.6F, -0.9F, 2F, 7F, 2F),
                PartPose.offset(0F, 6.6F, 0F));
        fLowLeft.addOrReplaceChild("f_paw_left",
                CubeListBuilder.create()
                        .texOffs(8, 42).addBox(-1.1F, -0.4F, -2.2F, 2F, 1F, 3F),
                PartPose.offset(0F, 6.4F, 0F));
        PartDefinition hLeft = body.addOrReplaceChild("h_left",
                CubeListBuilder.create()
                        .texOffs(22, 21).addBox(-1.2F, -2.4F, -2F, 2F, 8F, 4F),
                PartPose.offset(2F, 1.6F, 7.6F));
        PartDefinition hLowLeft = hLeft.addOrReplaceChild("h_low_left",
                CubeListBuilder.create()
                        .texOffs(28, 33).addBox(-0.9F, -0.6F, -0.9F, 2F, 7F, 2F),
                PartPose.offset(0F, 6.8F, 0F));
        hLowLeft.addOrReplaceChild("h_paw_left",
                CubeListBuilder.create()
                        .texOffs(18, 42).addBox(-1.1F, -0.4F, -2.2F, 2F, 1F, 3F),
                PartPose.offset(0F, 6.8F, 0F));
        PartDefinition fRight = body.addOrReplaceChild("f_right",
                CubeListBuilder.create()
                        .texOffs(98, 21).addBox(-1.2F, -2.4F, -1.7F, 2F, 8F, 3F),
                PartPose.offset(-2F, 2F, -6.6F));
        PartDefinition fLowRight = fRight.addOrReplaceChild("f_low_right",
                CubeListBuilder.create()
                        .texOffs(36, 33).addBox(-0.9F, -0.6F, -0.9F, 2F, 7F, 2F),
                PartPose.offset(0F, 6.6F, 0F));
        fLowRight.addOrReplaceChild("f_paw_right",
                CubeListBuilder.create()
                        .texOffs(28, 42).addBox(-1.1F, -0.4F, -2.2F, 2F, 1F, 3F),
                PartPose.offset(0F, 6.4F, 0F));
        PartDefinition hRight = body.addOrReplaceChild("h_right",
                CubeListBuilder.create()
                        .texOffs(34, 21).addBox(-1.2F, -2.4F, -2F, 2F, 8F, 4F),
                PartPose.offset(-2F, 1.6F, 7.6F));
        PartDefinition hLowRight = hRight.addOrReplaceChild("h_low_right",
                CubeListBuilder.create()
                        .texOffs(44, 33).addBox(-0.9F, -0.6F, -0.9F, 2F, 7F, 2F),
                PartPose.offset(0F, 6.8F, 0F));
        hLowRight.addOrReplaceChild("h_paw_right",
                CubeListBuilder.create()
                        .texOffs(38, 42).addBox(-1.1F, -0.4F, -2.2F, 2F, 1F, 3F),
                PartPose.offset(0F, 6.8F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
