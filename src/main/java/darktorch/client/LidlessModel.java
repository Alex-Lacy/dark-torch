// Written by tools/sculpt.py from tools/creatures/beasts.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Specks in the dust that do not twinkle. */
public class LidlessModel extends EntityModel<LivingEntityRenderState> {
    public LidlessModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition hull = body.addOrReplaceChild("hull",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-10F, -3F, -9F, 20F, 5F, 18F)
                        .texOffs(0, 23).addBox(-8F, -5F, -7F, 16F, 3F, 14F)
                        .texOffs(60, 23).addBox(-12F, -2F, -5F, 24F, 3F, 10F)
                        .texOffs(76, 0).addBox(-7F, 1F, -6F, 14F, 3F, 12F),
                PartPose.offset(0F, -13F, 0F));
        hull.addOrReplaceChild("eye_0",
                CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-2F, -3F, -2F, 4F, 4F, 4F),
                PartPose.offset(0F, -6F, -4F));
        hull.addOrReplaceChild("eye_1",
                CubeListBuilder.create()
                        .texOffs(44, 40).addBox(-1.5F, -2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-5F, -5F, -2F));
        hull.addOrReplaceChild("eye_2",
                CubeListBuilder.create()
                        .texOffs(56, 40).addBox(-1.5F, -2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(5F, -5F, -3F));
        hull.addOrReplaceChild("eye_3",
                CubeListBuilder.create()
                        .texOffs(68, 40).addBox(-1.5F, -2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-3F, -6F, 3F));
        hull.addOrReplaceChild("eye_4",
                CubeListBuilder.create()
                        .texOffs(80, 40).addBox(-1.5F, -2F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(3F, -6F, 2F));
        hull.addOrReplaceChild("eye_5",
                CubeListBuilder.create()
                        .texOffs(120, 48).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(7F, -4F, 2F));
        hull.addOrReplaceChild("eye_6",
                CubeListBuilder.create()
                        .texOffs(30, 54).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-7F, -4F, 3F));
        hull.addOrReplaceChild("eye_7",
                CubeListBuilder.create()
                        .texOffs(38, 54).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, -6F, 6F));
        hull.addOrReplaceChild("eye_8",
                CubeListBuilder.create()
                        .texOffs(46, 54).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-1F, -4F, -8F));
        hull.addOrReplaceChild("eye_9",
                CubeListBuilder.create()
                        .texOffs(54, 54).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(4F, -4F, -7F));
        hull.addOrReplaceChild("eye_10",
                CubeListBuilder.create()
                        .texOffs(62, 54).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-5F, -4F, -7F));
        hull.addOrReplaceChild("maw",
                CubeListBuilder.create()
                        .texOffs(16, 40).addBox(-5F, -1F, -2F, 10F, 3F, 4F)
                        .texOffs(122, 40).addBox(-5F, 1F, -2F, 1F, 3F, 1F)
                        .texOffs(70, 54).addBox(-3F, 1F, -2F, 1F, 3F, 1F)
                        .texOffs(74, 54).addBox(-1F, 1F, -2F, 1F, 3F, 1F)
                        .texOffs(78, 54).addBox(1F, 1F, -2F, 1F, 3F, 1F)
                        .texOffs(82, 54).addBox(3F, 1F, -2F, 1F, 3F, 1F),
                PartPose.offset(0F, 3F, -7F));
        PartDefinition leg0Left = hull.addOrReplaceChild("leg_0_left",
                CubeListBuilder.create()
                        .texOffs(92, 40).addBox(0F, -1F, -1.5F, 12F, 3F, 3F),
                PartPose.offsetAndRotation(9F, 0F, -6F, 0F, 0.41888F, -0.59341F));
        PartDefinition shin0Left = leg0Left.addOrReplaceChild("shin_0_left",
                CubeListBuilder.create()
                        .texOffs(86, 54).addBox(0F, -1F, -1F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(11F, 0F, 0F, 0F, 0F, 1.1519F));
        shin0Left.addOrReplaceChild("toe_0_left",
                CubeListBuilder.create()
                        .texOffs(0, 64).addBox(0F, -0.5F, -0.5F, 10F, 1F, 1F),
                PartPose.offsetAndRotation(9F, 0F, 0F, 0F, 0F, 0.59341F));
        PartDefinition leg1Left = hull.addOrReplaceChild("leg_1_left",
                CubeListBuilder.create()
                        .texOffs(0, 48).addBox(0F, -1F, -1.5F, 12F, 3F, 3F),
                PartPose.offsetAndRotation(9F, 0F, 0F, 0F, 0F, -0.59341F));
        PartDefinition shin1Left = leg1Left.addOrReplaceChild("shin_1_left",
                CubeListBuilder.create()
                        .texOffs(0, 60).addBox(0F, -1F, -1F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(11F, 0F, 0F, 0F, 0F, 1.1519F));
        shin1Left.addOrReplaceChild("toe_1_left",
                CubeListBuilder.create()
                        .texOffs(22, 64).addBox(0F, -0.5F, -0.5F, 10F, 1F, 1F),
                PartPose.offsetAndRotation(9F, 0F, 0F, 0F, 0F, 0.59341F));
        PartDefinition leg2Left = hull.addOrReplaceChild("leg_2_left",
                CubeListBuilder.create()
                        .texOffs(30, 48).addBox(0F, -1F, -1.5F, 12F, 3F, 3F),
                PartPose.offsetAndRotation(9F, 0F, 6F, 0F, -0.41888F, -0.59341F));
        PartDefinition shin2Left = leg2Left.addOrReplaceChild("shin_2_left",
                CubeListBuilder.create()
                        .texOffs(24, 60).addBox(0F, -1F, -1F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(11F, 0F, 0F, 0F, 0F, 1.1519F));
        shin2Left.addOrReplaceChild("toe_2_left",
                CubeListBuilder.create()
                        .texOffs(44, 64).addBox(0F, -0.5F, -0.5F, 10F, 1F, 1F),
                PartPose.offsetAndRotation(9F, 0F, 0F, 0F, 0F, 0.59341F));
        PartDefinition leg0Right = hull.addOrReplaceChild("leg_0_right",
                CubeListBuilder.create()
                        .texOffs(60, 48).addBox(-12F, -1F, -1.5F, 12F, 3F, 3F),
                PartPose.offsetAndRotation(-9F, 0F, -6F, 0F, -0.41888F, 0.59341F));
        PartDefinition shin0Right = leg0Right.addOrReplaceChild("shin_0_right",
                CubeListBuilder.create()
                        .texOffs(48, 60).addBox(-10F, -1F, -1F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(-11F, 0F, 0F, 0F, 0F, -1.1519F));
        shin0Right.addOrReplaceChild("toe_0_right",
                CubeListBuilder.create()
                        .texOffs(66, 64).addBox(-10F, -0.5F, -0.5F, 10F, 1F, 1F),
                PartPose.offsetAndRotation(-9F, 0F, 0F, 0F, 0F, -0.59341F));
        PartDefinition leg1Right = hull.addOrReplaceChild("leg_1_right",
                CubeListBuilder.create()
                        .texOffs(90, 48).addBox(-12F, -1F, -1.5F, 12F, 3F, 3F),
                PartPose.offsetAndRotation(-9F, 0F, 0F, 0F, 0F, 0.59341F));
        PartDefinition shin1Right = leg1Right.addOrReplaceChild("shin_1_right",
                CubeListBuilder.create()
                        .texOffs(72, 60).addBox(-10F, -1F, -1F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(-11F, 0F, 0F, 0F, 0F, -1.1519F));
        shin1Right.addOrReplaceChild("toe_1_right",
                CubeListBuilder.create()
                        .texOffs(88, 64).addBox(-10F, -0.5F, -0.5F, 10F, 1F, 1F),
                PartPose.offsetAndRotation(-9F, 0F, 0F, 0F, 0F, -0.59341F));
        PartDefinition leg2Right = hull.addOrReplaceChild("leg_2_right",
                CubeListBuilder.create()
                        .texOffs(0, 54).addBox(-12F, -1F, -1.5F, 12F, 3F, 3F),
                PartPose.offsetAndRotation(-9F, 0F, 6F, 0F, 0.41888F, 0.59341F));
        PartDefinition shin2Right = leg2Right.addOrReplaceChild("shin_2_right",
                CubeListBuilder.create()
                        .texOffs(96, 60).addBox(-10F, -1F, -1F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(-11F, 0F, 0F, 0F, 0F, -1.1519F));
        shin2Right.addOrReplaceChild("toe_2_right",
                CubeListBuilder.create()
                        .texOffs(0, 66).addBox(-10F, -0.5F, -0.5F, 10F, 1F, 1F),
                PartPose.offsetAndRotation(-9F, 0F, 0F, 0F, 0F, -0.59341F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
