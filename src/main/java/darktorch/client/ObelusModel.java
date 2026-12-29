package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A pair of dividers, with an eye for a pivot. */
public class ObelusModel extends EntityModel<LivingEntityRenderState> {
    public ObelusModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0.0F, -58.0F, 0.0F));

        PartDefinition hinge = body.addOrReplaceChild("hinge", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, -7.0F, -3.5F, 14.0F, 14.0F, 7.0F)
                .texOffs(86, 0).addBox(-6.0F, -6.0F, -4.5F, 12.0F, 12.0F, 2.0F)
                .texOffs(115, 0).addBox(-8.0F, -4.0F, -4.6F, 16.0F, 8.0F, 2.0F)
                .texOffs(152, 0).addBox(-4.0F, -8.0F, -4.7F, 8.0F, 16.0F, 2.0F)
                .texOffs(173, 0).addBox(-6.0F, -6.0F, 2.5F, 12.0F, 12.0F, 2.0F)
                .texOffs(202, 0).addBox(-8.0F, -4.0F, 2.6F, 16.0F, 8.0F, 2.0F)
                .texOffs(0, 22).addBox(-4.0F, -8.0F, 2.7F, 8.0F, 16.0F, 2.0F)
                .texOffs(21, 22).addBox(-3.5F, -4.0F, 3.25F, 7.0F, 8.0F, 2.0F)
                .texOffs(40, 22).addBox(-2.0F, -2.0F, 5.0F, 4.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        hinge.addOrReplaceChild("face", CubeListBuilder.create()
                .texOffs(51, 22).addBox(-3.5F, -4.0F, -1.45F, 7.0F, 8.0F, 1.0F)
                .texOffs(68, 22).addBox(-5.0F, -2.0F, -2.05F, 10.0F, 4.0F, 1.0F)
                .texOffs(110, 110).addBox(-2.5F, -21.8F, 0.2F, 5.0F, 5.0F, 3.0F)
                .texOffs(130, 110).addBox(-2.5F, 14.4F, 6.85F, 5.0F, 5.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, -4.0F));

        hinge.addOrReplaceChild("stem", CubeListBuilder.create()
                .texOffs(91, 22).addBox(-1.0F, -8.7F, -1.0F, 2.0F, 9.0F, 2.0F)
                .texOffs(100, 22).addBox(-3.0F, -14.0F, -2.5F, 6.0F, 6.0F, 5.0F)
                .texOffs(123, 22).addBox(-2.0F, -13.0F, -3.0F, 4.0F, 4.0F, 6.0F)
                .texOffs(144, 22).addBox(-2.5F, -15.8F, -6.0F, 5.0F, 2.0F, 12.0F),
                PartPose.offset(0.0F, -8.0F, 0.0F));

        hinge.addOrReplaceChild("drop", CubeListBuilder.create()
                .texOffs(179, 22).addBox(-1.0F, 0.0F, -4.9F, 2.0F, 9.0F, 2.0F)
                .texOffs(188, 22).addBox(-3.0F, 6.0F, -5.75F, 6.0F, 6.0F, 3.0F)
                .texOffs(207, 22).addBox(-2.0F, 7.0F, -6.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 7.0F, 0.0F));

        hinge.addOrReplaceChild("flange", CubeListBuilder.create()
                .texOffs(43, 0).addBox(-6.5F, -6.5F, -4.0F, 13.0F, 13.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));

        PartDefinition legLeft = body.addOrReplaceChild("leg_left", CubeListBuilder.create()
                .texOffs(224, 22).addBox(-0.5F, 5.0F, -1.5F, 5.0F, 20.0F, 4.0F)
                .texOffs(243, 22).addBox(4.0F, 8.0F, -1.0F, 1.0F, 14.0F, 3.0F)
                .texOffs(0, 47).addBox(-1.7F, 23.0F, -2.0F, 6.0F, 3.0F, 5.0F)
                .texOffs(23, 47).addBox(-2.5F, 25.8F, -2.5F, 7.0F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.24435F));

        PartDefinition shinLeft = legLeft.addOrReplaceChild("shin_left", CubeListBuilder.create()
                .texOffs(50, 47).addBox(-2.0F, -0.35F, -2.0F, 4.0F, 14.0F, 4.0F)
                .texOffs(67, 47).addBox(-1.5F, 13.4F, -1.5F, 3.0F, 10.0F, 3.0F)
                .texOffs(80, 47).addBox(-2.5F, 22.0F, -2.5F, 5.0F, 3.0F, 5.0F)
                .texOffs(101, 47).addBox(-3.0F, 24.8F, -3.0F, 6.0F, 1.0F, 6.0F),
                PartPose.offset(1.0F, 28.0F, 0.5F));

        PartDefinition needle = shinLeft.addOrReplaceChild("needle", CubeListBuilder.create()
                .texOffs(155, 72).addBox(-1.5F, -0.4F, -1.5F, 3.0F, 10.0F, 3.0F)
                .texOffs(168, 72).addBox(-1.0F, 9.4F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offset(0.0F, 26.0F, 0.0F));

        needle.addOrReplaceChild("needle_tip", CubeListBuilder.create()
                .texOffs(177, 72).addBox(-0.5F, -0.8F, -0.5F, 1.0F, 16.0F, 1.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        PartDefinition arc = legLeft.addOrReplaceChild("arc", CubeListBuilder.create()
                .texOffs(25, 72).addBox(-1.0F, -1.5F, -4.5F, 2.0F, 3.0F, 9.0F)
                .texOffs(48, 72).addBox(-13.0F, -1.0F, 3.0F, 13.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, 18.0F, 0.0F, 0.0F, 0.0F, 0.069813F));

        PartDefinition arcEnd = arc.addOrReplaceChild("arc_end", CubeListBuilder.create()
                .texOffs(77, 72).addBox(-6.9F, -1.0F, 3.1F, 7.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-13.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.31416F));

        arcEnd.addOrReplaceChild("bow", CubeListBuilder.create()
                .texOffs(94, 72).addBox(-5.8F, -1.0F, 3.0F, 6.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-6.6F, 0.0F, 0.0F, 0.0F, 0.0F, 0.32F));

        PartDefinition legRight = body.addOrReplaceChild("leg_right", CubeListBuilder.create()
                .texOffs(126, 47).addBox(-4.5F, 5.0F, -2.5F, 5.0F, 20.0F, 4.0F)
                .texOffs(145, 47).addBox(-5.0F, 8.0F, -2.0F, 1.0F, 14.0F, 3.0F)
                .texOffs(154, 47).addBox(-4.3F, 23.0F, -3.0F, 6.0F, 3.0F, 5.0F)
                .texOffs(177, 47).addBox(-4.5F, 25.8F, -3.5F, 7.0F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.24435F));

        PartDefinition shinRight = legRight.addOrReplaceChild("shin_right", CubeListBuilder.create()
                .texOffs(204, 47).addBox(-2.0F, -0.35F, -2.0F, 4.0F, 14.0F, 4.0F)
                .texOffs(221, 47).addBox(-1.5F, 13.4F, -1.5F, 3.0F, 10.0F, 3.0F)
                .texOffs(234, 47).addBox(-2.5F, 22.0F, -2.5F, 5.0F, 3.0F, 5.0F)
                .texOffs(0, 72).addBox(-3.0F, 24.8F, -3.0F, 6.0F, 1.0F, 6.0F),
                PartPose.offset(-1.0F, 28.0F, -0.5F));

        shinRight.addOrReplaceChild("nib_front", CubeListBuilder.create()
                .texOffs(182, 72).addBox(-2.5F, -0.4F, -1.5F, 5.0F, 8.0F, 2.0F)
                .texOffs(197, 72).addBox(-3.5F, 7.4F, -1.6F, 7.0F, 6.0F, 2.0F)
                .texOffs(216, 72).addBox(-2.5F, 13.2F, -1.4F, 5.0F, 4.0F, 2.0F)
                .texOffs(231, 72).addBox(-1.5F, 17.0F, -1.2F, 3.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 26.0F, -1.0F, -0.043633F, 0.0F, 0.0F));

        shinRight.addOrReplaceChild("nib_back", CubeListBuilder.create()
                .texOffs(242, 72).addBox(-2.5F, -0.4F, -0.5F, 5.0F, 8.0F, 2.0F)
                .texOffs(0, 90).addBox(-3.5F, 7.4F, -0.4F, 7.0F, 6.0F, 2.0F)
                .texOffs(19, 90).addBox(-2.5F, 13.2F, -0.6F, 5.0F, 4.0F, 2.0F)
                .texOffs(34, 90).addBox(-1.5F, 17.0F, -0.8F, 3.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 26.0F, 1.0F, 0.043633F, 0.0F, 0.0F));

        shinRight.addOrReplaceChild("nib_tip", CubeListBuilder.create()
                .texOffs(81, 90).addBox(-1.0F, -1.4F, -2.0F, 2.0F, 8.0F, 4.0F)
                .texOffs(94, 90).addBox(-0.5F, 6.1F, -1.0F, 1.0F, 5.0F, 2.0F),
                PartPose.offset(0.0F, 46.0F, 0.0F));

        shinRight.addOrReplaceChild("nib_screw", CubeListBuilder.create()
                .texOffs(45, 90).addBox(-4.5F, -1.0F, -1.4F, 9.0F, 2.0F, 3.0F)
                .texOffs(70, 90).addBox(-1.5F, -1.5F, -3.0F, 3.0F, 3.0F, 2.0F),
                PartPose.offset(0.0F, 34.0F, 0.0F));

        PartDefinition screw = legRight.addOrReplaceChild("screw", CubeListBuilder.create()
                .texOffs(109, 72).addBox(-3.0F, -1.5F, -0.5F, 4.0F, 3.0F, 5.0F)
                .texOffs(128, 72).addBox(-5.0F, -1.0F, 1.0F, 4.0F, 2.0F, 2.0F),
                PartPose.offset(-4.5F, 18.0F, 0.0F));

        screw.addOrReplaceChild("wing_lower", CubeListBuilder.create()
                .texOffs(141, 72).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, 0.0F, 2.0F, 0.0F, 0.0F, 0.4F));

        screw.addOrReplaceChild("wing_upper", CubeListBuilder.create()
                .texOffs(148, 72).addBox(-1.0F, -4.0F, -0.5F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, 0.0F, 2.0F, 0.0F, 0.0F, -0.4F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
