// Written by tools/sculpt.py from tools/creatures/obelus.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A pair of dividers, with a small clay face in the hinge. */
public class ObelusModel extends EntityModel<LivingEntityRenderState> {
    public ObelusModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, -58F, 0F));
        PartDefinition hinge = body.addOrReplaceChild("hinge",
                CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-7F, -7F, -4F, 14F, 14F, 8F)
                        .texOffs(64, 28).addBox(-8F, -4F, -3F, 16F, 8F, 6F)
                        .texOffs(0, 28).addBox(-4F, -8F, -3F, 8F, 16F, 6F),
                PartPose.offset(0F, 0F, 0F));
        hinge.addOrReplaceChild("face",
                CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-5F, -5F, -2F, 10F, 10F, 3F)
                        .texOffs(92, 63).addBox(-1F, -1F, -3F, 2F, 3F, 1F)
                        .texOffs(54, 72).addBox(-4F, -4F, -3F, 8F, 1F, 1F),
                PartPose.offset(0F, 0F, -4F));
        hinge.addOrReplaceChild("stem",
                CubeListBuilder.create()
                        .texOffs(108, 28).addBox(-1F, -7F, -1F, 2F, 7F, 2F)
                        .texOffs(26, 50).addBox(-3F, -13F, -3F, 6F, 6F, 6F)
                        .texOffs(110, 50).addBox(-2F, -15F, -2F, 4F, 2F, 4F),
                PartPose.offset(0F, -8F, 0F));
        hinge.addOrReplaceChild("drop",
                CubeListBuilder.create()
                        .texOffs(116, 28).addBox(-1F, 0F, -1F, 2F, 7F, 2F)
                        .texOffs(50, 50).addBox(-3F, 7F, -3F, 6F, 6F, 6F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition legLeft = body.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-2.5F, 3F, -2F, 7F, 22F, 5F)
                        .texOffs(74, 50).addBox(-3F, 25F, -2.5F, 8F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.24435F));
        PartDefinition shinLeft = legLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.5F, 0F, -2F, 5F, 24F, 4F)
                        .texOffs(28, 63).addBox(-3F, 23F, -2.5F, 6F, 3F, 5F),
                PartPose.offset(1F, 28F, 0.5F));
        PartDefinition legRight = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-4.5F, 3F, -3F, 7F, 22F, 5F)
                        .texOffs(0, 63).addBox(-5F, 25F, -3.5F, 8F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.24435F));
        PartDefinition shinRight = legRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(18, 0).addBox(-2.5F, 0F, -2F, 5F, 24F, 4F)
                        .texOffs(50, 63).addBox(-3F, 23F, -2.5F, 6F, 3F, 5F),
                PartPose.offset(-1F, 28F, -0.5F));
        PartDefinition arc = legLeft.addOrReplaceChild("arc",
                CubeListBuilder.create()
                        .texOffs(0, 72).addBox(-13F, -1F, -0.5F, 13F, 2F, 1F),
                PartPose.offsetAndRotation(1F, 18F, 0F, 0F, 0F, 0.069813F));
        arc.addOrReplaceChild("arc_end",
                CubeListBuilder.create()
                        .texOffs(28, 72).addBox(-12F, -1F, -0.5F, 12F, 2F, 1F),
                PartPose.offsetAndRotation(-13F, 0F, 0F, 0F, 0F, 0.31416F));
        legRight.addOrReplaceChild("screw",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-4F, -1.5F, -1.5F, 4F, 3F, 3F)
                        .texOffs(86, 63).addBox(-6F, -2.5F, -0.5F, 2F, 5F, 1F),
                PartPose.offset(-4.5F, 18F, 0F));
        PartDefinition needle = shinLeft.addOrReplaceChild("needle",
                CubeListBuilder.create()
                        .texOffs(48, 28).addBox(-1.5F, 0F, -1.5F, 3F, 16F, 3F),
                PartPose.offset(0F, 26F, 0F));
        needle.addOrReplaceChild("needle_tip",
                CubeListBuilder.create()
                        .texOffs(60, 28).addBox(-0.5F, 0F, -0.5F, 1F, 15F, 1F),
                PartPose.offset(0F, 16F, 0F));
        shinRight.addOrReplaceChild("nib_front",
                CubeListBuilder.create()
                        .texOffs(28, 28).addBox(-2F, 0F, -1F, 4F, 20F, 1F),
                PartPose.offsetAndRotation(0F, 26F, -1F, -0.043633F, 0F, 0F));
        shinRight.addOrReplaceChild("nib_back",
                CubeListBuilder.create()
                        .texOffs(38, 28).addBox(-2F, 0F, 0F, 4F, 20F, 1F),
                PartPose.offsetAndRotation(0F, 26F, 1F, 0.043633F, 0F, 0F));
        shinRight.addOrReplaceChild("nib_tip",
                CubeListBuilder.create()
                        .texOffs(102, 50).addBox(-1F, -1F, -1F, 2F, 7F, 2F)
                        .texOffs(124, 28).addBox(-0.5F, 6F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(0F, 46F, 0F));
        shinRight.addOrReplaceChild("nib_screw",
                CubeListBuilder.create()
                        .texOffs(98, 63).addBox(-3F, -1F, -1F, 6F, 2F, 2F),
                PartPose.offset(0F, 34F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
