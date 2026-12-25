// Written by tools/sculpt.py from tools/creatures/lilith.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Where there is no light she is everywhere, and when there is a little she is there. */
public class LilithMotherModel extends EntityModel<LivingEntityRenderState> {
    public LilithMotherModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(60, 128).addBox(-6.5F, -3F, -4.5F, 13F, 6F, 9F),
                PartPose.offset(0F, -26F, 0F));
        PartDefinition skirt = body.addOrReplaceChild("skirt",
                CubeListBuilder.create()
                        .texOffs(112, 104).addBox(-7F, -2F, -5F, 14F, 12F, 10F)
                        .texOffs(160, 72).addBox(-8.5F, 6F, -6.5F, 17F, 13F, 13F),
                PartPose.offset(0F, 1F, 0F));
        PartDefinition skirtB = skirt.addOrReplaceChild("skirt_b",
                CubeListBuilder.create()
                        .texOffs(36, 72).addBox(-10.2F, -1F, -8.2F, 20F, 12F, 16F)
                        .texOffs(102, 38).addBox(-12F, 7F, -9.8F, 24F, 13F, 20F),
                PartPose.offset(0F, 15F, 0F));
        skirtB.addOrReplaceChild("skirt_c",
                CubeListBuilder.create()
                        .texOffs(0, 38).addBox(-14F, -1F, -11.5F, 28F, 11F, 23F)
                        .texOffs(0, 0).addBox(-16F, 6F, -13.2F, 32F, 12F, 26F),
                PartPose.offset(0F, 16F, 0.4F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(160, 104).addBox(-5.6F, -12F, -4F, 11F, 13F, 8F)
                        .texOffs(198, 104).addBox(-7.4F, -21F, -4.8F, 15F, 11F, 10F)
                        .texOffs(104, 128).addBox(-10F, -22F, -4.2F, 20F, 5F, 8F)
                        .texOffs(160, 128).addBox(-6.4F, -1.4F, -4.6F, 13F, 2F, 9F),
                PartPose.offset(0F, -2F, 0F));
        chest.addOrReplaceChild("cape",
                CubeListBuilder.create()
                        .texOffs(116, 0).addBox(-10.6F, 0F, -0.4F, 21F, 34F, 1F),
                PartPose.offsetAndRotation(0F, -20F, 4.4F, 0.15708F, 0F, 0F));
        PartDefinition neck = chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(236, 38).addBox(-2.2F, -8F, -2.2F, 4F, 9F, 4F),
                PartPose.offset(0F, -21F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(72, 104).addBox(-5F, -12F, -5F, 10F, 13F, 10F),
                PartPose.offset(0F, -7.4F, -0.4F));
        PartDefinition hair = head.addOrReplaceChild("hair",
                CubeListBuilder.create()
                        .texOffs(0, 104).addBox(-5.8F, -1.6F, -4.4F, 12F, 13F, 11F),
                PartPose.offset(0F, -11F, 0F));
        PartDefinition hairB = hair.addOrReplaceChild("hair_b",
                CubeListBuilder.create()
                        .texOffs(220, 72).addBox(-6.6F, 0F, -0.6F, 13F, 22F, 2F),
                PartPose.offsetAndRotation(0F, 10F, 4.6F, 0.13963F, 0F, 0F));
        hairB.addOrReplaceChild("hair_c",
                CubeListBuilder.create()
                        .texOffs(46, 104).addBox(-5.4F, 0F, -0.6F, 11F, 22F, 2F),
                PartPose.offsetAndRotation(0F, 17F, 0.6F, 0.10472F, 0F, 0F));
        hair.addOrReplaceChild("lock_left",
                CubeListBuilder.create()
                        .texOffs(240, 0).addBox(-1F, 0F, -1.6F, 2F, 24F, 3F),
                PartPose.offsetAndRotation(5.4F, 8F, -2F, 0F, 0F, -0.05236F));
        hair.addOrReplaceChild("lock_right",
                CubeListBuilder.create()
                        .texOffs(226, 38).addBox(-1F, 0F, -1.6F, 2F, 24F, 3F),
                PartPose.offsetAndRotation(-5.4F, 8F, -2F, 0F, 0F, 0.05236F));
        PartDefinition crown = head.addOrReplaceChild("crown",
                CubeListBuilder.create()
                        .texOffs(0, 128).addBox(-7F, -15F, -7F, 14F, 15F, 1F)
                        .texOffs(30, 128).addBox(-7F, -15F, 6F, 14F, 15F, 1F)
                        .texOffs(108, 72).addBox(-7F, -15F, -6F, 1F, 15F, 12F)
                        .texOffs(134, 72).addBox(6F, -15F, -6F, 1F, 15F, 12F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0.087266F, 0F, 0F));
        crown.addOrReplaceChild("gem",
                CubeListBuilder.create()
                        .texOffs(28, 144).addBox(-1.5F, -2F, -0.7F, 3F, 4F, 1F),
                PartPose.offset(0F, -2F, -7F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(160, 0).addBox(-3F, -2.4F, -3F, 6F, 29F, 6F),
                PartPose.offset(8.8F, -19F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(208, 0).addBox(-2F, -1.6F, -2F, 4F, 28F, 4F)
                        .texOffs(190, 38).addBox(-4.4F, -1F, -4.4F, 9F, 23F, 9F),
                PartPose.offset(0F, 26F, 0F));
        PartDefinition handLeft = foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(204, 128).addBox(-2.4F, -1F, -1.2F, 5F, 6F, 2F),
                PartPose.offset(0F, 26F, 0F));
        PartDefinition f0Left = handLeft.addOrReplaceChild("f0_left",
                CubeListBuilder.create()
                        .texOffs(252, 128).addBox(-0.55F, 0F, -0.55F, 1F, 5F, 1F),
                PartPose.offset(1.9F, 4.8F, 0F));
        f0Left.addOrReplaceChild("t0_left",
                CubeListBuilder.create()
                        .texOffs(0, 144).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(0F, 4.8F, 0F));
        PartDefinition f1Left = handLeft.addOrReplaceChild("f1_left",
                CubeListBuilder.create()
                        .texOffs(250, 0).addBox(-0.55F, 0F, -0.55F, 1F, 6F, 1F),
                PartPose.offset(0.65F, 4.8F, 0F));
        f1Left.addOrReplaceChild("t1_left",
                CubeListBuilder.create()
                        .texOffs(252, 38).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                PartPose.offset(0F, 5.6F, 0F));
        PartDefinition f2Left = handLeft.addOrReplaceChild("f2_left",
                CubeListBuilder.create()
                        .texOffs(250, 72).addBox(-0.55F, 0F, -0.55F, 1F, 6F, 1F),
                PartPose.offset(-0.65F, 4.8F, 0F));
        f2Left.addOrReplaceChild("t2_left",
                CubeListBuilder.create()
                        .texOffs(248, 104).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                PartPose.offset(0F, 5.4F, 0F));
        PartDefinition f3Left = handLeft.addOrReplaceChild("f3_left",
                CubeListBuilder.create()
                        .texOffs(4, 144).addBox(-0.55F, 0F, -0.55F, 1F, 5F, 1F),
                PartPose.offset(-1.9F, 4.8F, 0F));
        f3Left.addOrReplaceChild("t3_left",
                CubeListBuilder.create()
                        .texOffs(8, 144).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(0F, 4.4F, 0F));
        handLeft.addOrReplaceChild("thumb_left",
                CubeListBuilder.create()
                        .texOffs(252, 104).addBox(-0.6F, 0F, -0.6F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(-2.2F, 1.2F, -0.6F, -0.24435F, 0F, 0.66323F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-3F, -2.4F, -3F, 6F, 29F, 6F),
                PartPose.offset(-8.8F, -19F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(224, 0).addBox(-2F, -1.6F, -2F, 4F, 28F, 4F)
                        .texOffs(0, 72).addBox(-4.4F, -1F, -4.4F, 9F, 23F, 9F),
                PartPose.offset(0F, 26F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(218, 128).addBox(-2.4F, -1F, -1.2F, 5F, 6F, 2F),
                PartPose.offset(0F, 26F, 0F));
        PartDefinition f0Right = handRight.addOrReplaceChild("f0_right",
                CubeListBuilder.create()
                        .texOffs(12, 144).addBox(-0.55F, 0F, -0.55F, 1F, 5F, 1F),
                PartPose.offset(-1.9F, 4.8F, 0F));
        f0Right.addOrReplaceChild("t0_right",
                CubeListBuilder.create()
                        .texOffs(16, 144).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(0F, 4.8F, 0F));
        PartDefinition f1Right = handRight.addOrReplaceChild("f1_right",
                CubeListBuilder.create()
                        .texOffs(232, 128).addBox(-0.55F, 0F, -0.55F, 1F, 6F, 1F),
                PartPose.offset(-0.65F, 4.8F, 0F));
        f1Right.addOrReplaceChild("t1_right",
                CubeListBuilder.create()
                        .texOffs(236, 128).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                PartPose.offset(0F, 5.6F, 0F));
        PartDefinition f2Right = handRight.addOrReplaceChild("f2_right",
                CubeListBuilder.create()
                        .texOffs(240, 128).addBox(-0.55F, 0F, -0.55F, 1F, 6F, 1F),
                PartPose.offset(0.65F, 4.8F, 0F));
        f2Right.addOrReplaceChild("t2_right",
                CubeListBuilder.create()
                        .texOffs(244, 128).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                PartPose.offset(0F, 5.4F, 0F));
        PartDefinition f3Right = handRight.addOrReplaceChild("f3_right",
                CubeListBuilder.create()
                        .texOffs(20, 144).addBox(-0.55F, 0F, -0.55F, 1F, 5F, 1F),
                PartPose.offset(1.9F, 4.8F, 0F));
        f3Right.addOrReplaceChild("t3_right",
                CubeListBuilder.create()
                        .texOffs(24, 144).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(0F, 4.4F, 0F));
        handRight.addOrReplaceChild("thumb_right",
                CubeListBuilder.create()
                        .texOffs(248, 128).addBox(-0.6F, 0F, -0.6F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(2.2F, 1.2F, -0.6F, -0.24435F, 0F, -0.66323F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
