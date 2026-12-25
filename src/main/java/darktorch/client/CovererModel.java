// Written by tools/sculpt.py from tools/creatures/binah_bosses.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Something under a cloth, that puts other things under cloths. */
public class CovererModel extends EntityModel<LivingEntityRenderState> {
    public CovererModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition skirt = body.addOrReplaceChild("skirt",
                CubeListBuilder.create()
                        .texOffs(152, 0).addBox(-10F, 0F, -8F, 20F, 20F, 16F)
                        .texOffs(104, 77).addBox(-13F, 8F, -11F, 26F, 12F, 22F)
                        .texOffs(96, 112).addBox(-15F, 16F, -13F, 30F, 4F, 26F),
                PartPose.offset(0F, -20F, 1F));
        PartDefinition back = body.addOrReplaceChild("back",
                CubeListBuilder.create()
                        .texOffs(112, 40).addBox(-9F, -20F, -7F, 18F, 22F, 14F)
                        .texOffs(176, 40).addBox(-11F, -20F, -5F, 22F, 14F, 13F),
                PartPose.offsetAndRotation(0F, -20F, 1F, 0.41888F, 0F, 0F));
        PartDefinition head = back.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(200, 77).addBox(-6F, -10F, -8F, 12F, 12F, 13F)
                        .texOffs(192, 145).addBox(-7F, -4F, -9F, 14F, 10F, 14F)
                        .texOffs(80, 236).addBox(-4F, -11F, -6F, 8F, 2F, 9F),
                PartPose.offsetAndRotation(0F, -18F, -3F, 0.31416F, 0F, 0F));
        head.addOrReplaceChild("veil",
                CubeListBuilder.create()
                        .texOffs(194, 196).addBox(-7F, 0F, -1F, 14F, 16F, 1F),
                PartPose.offsetAndRotation(0F, 2F, -8F, -0.5236F, 0F, 0F));
        skirt.addOrReplaceChild("train",
                CubeListBuilder.create()
                        .texOffs(0, 172).addBox(-12F, 0F, 0F, 24F, 4F, 20F)
                        .texOffs(192, 217).addBox(-9F, 2F, 18F, 18F, 2F, 14F),
                PartPose.offsetAndRotation(0F, 16F, 11F, -0.034907F, 0F, 0F));
        PartDefinition armLeft = back.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(224, 0).addBox(-3F, -3F, -3F, 6F, 18F, 6F)
                        .texOffs(212, 172).addBox(-4F, -4F, -4F, 8F, 10F, 9F),
                PartPose.offsetAndRotation(10F, -15F, -2F, -0.97738F, 0F, -0.24435F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(232, 112).addBox(-2.5F, 0F, -2.5F, 5F, 15F, 5F)
                        .texOffs(224, 196).addBox(-3F, 2F, 1F, 6F, 16F, 1F),
                PartPose.offsetAndRotation(0F, 14F, 0F, -0.34907F, 0F, 0.17453F));
        foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(114, 236).addBox(-3F, 0F, -1.5F, 6F, 6F, 3F)
                        .texOffs(248, 0).addBox(-3F, 6F, -1F, 1F, 6F, 2F)
                        .texOffs(246, 40).addBox(-1.3F, 6F, -1F, 1F, 6F, 2F)
                        .texOffs(250, 77).addBox(0.4F, 6F, -1F, 1F, 6F, 2F)
                        .texOffs(248, 145).addBox(2.1F, 6F, -1F, 1F, 6F, 2F)
                        .texOffs(246, 172).addBox(-4.2F, 1F, -1F, 1F, 6F, 2F),
                PartPose.offsetAndRotation(0F, 14F, 0F, 0.27925F, 0F, 0F));
        PartDefinition armRight = back.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(208, 112).addBox(-3F, -3F, -3F, 6F, 18F, 6F)
                        .texOffs(96, 196).addBox(-4F, -4F, -4F, 8F, 10F, 9F),
                PartPose.offsetAndRotation(-10F, -15F, -2F, -0.97738F, 0F, 0.24435F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(192, 172).addBox(-2.5F, 0F, -2.5F, 5F, 15F, 5F)
                        .texOffs(238, 196).addBox(-3F, 2F, 1F, 6F, 16F, 1F),
                PartPose.offsetAndRotation(0F, 14F, 0F, -0.34907F, 0F, -0.17453F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(132, 236).addBox(-3F, 0F, -1.5F, 6F, 6F, 3F)
                        .texOffs(150, 236).addBox(-3F, 6F, -1F, 1F, 6F, 2F)
                        .texOffs(156, 236).addBox(-1.3F, 6F, -1F, 1F, 6F, 2F)
                        .texOffs(162, 236).addBox(0.4F, 6F, -1F, 1F, 6F, 2F)
                        .texOffs(168, 236).addBox(2.1F, 6F, -1F, 1F, 6F, 2F)
                        .texOffs(174, 236).addBox(3.2F, 1F, -1F, 1F, 6F, 2F),
                PartPose.offsetAndRotation(0F, 14F, 0F, 0.27925F, 0F, 0F));
        handRight.addOrReplaceChild("bundle",
                CubeListBuilder.create()
                        .texOffs(0, 236).addBox(-5F, -6F, -5F, 10F, 3F, 10F)
                        .texOffs(80, 217).addBox(-7F, -3F, -7F, 14F, 3F, 14F)
                        .texOffs(136, 217).addBox(-7F, 0F, -7F, 14F, 3F, 14F)
                        .texOffs(40, 236).addBox(-5F, 3F, -5F, 10F, 3F, 10F),
                PartPose.offset(3F, 6F, -4F));
        body.addOrReplaceChild("mound",
                CubeListBuilder.create()
                        .texOffs(130, 196).addBox(-8F, -16F, -8F, 16F, 3F, 16F)
                        .texOffs(0, 145).addBox(-8F, -13F, -12F, 16F, 3F, 24F)
                        .texOffs(0, 217).addBox(-12F, -13F, -8F, 24F, 3F, 16F)
                        .texOffs(0, 112).addBox(-9F, -10F, -15F, 18F, 3F, 30F)
                        .texOffs(0, 196).addBox(-15F, -10F, -9F, 30F, 3F, 18F)
                        .texOffs(0, 77).addBox(-10F, -7F, -16F, 20F, 3F, 32F)
                        .texOffs(88, 172).addBox(-16F, -7F, -10F, 32F, 3F, 20F)
                        .texOffs(0, 40).addBox(-11F, -4F, -17F, 22F, 3F, 34F)
                        .texOffs(80, 145).addBox(-17F, -4F, -11F, 34F, 3F, 22F)
                        .texOffs(0, 0).addBox(-19F, -2F, -19F, 38F, 2F, 38F),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
