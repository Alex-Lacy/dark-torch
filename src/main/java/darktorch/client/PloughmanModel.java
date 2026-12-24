package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PloughmanModel extends EntityModel<LivingEntityRenderState> {
    public PloughmanModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition waist = root.addOrReplaceChild("waist", CubeListBuilder.create(),
                PartPose.offset(0F, 12F, 2F));
        PartDefinition body = waist.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(16, 14).addBox(-2.5F, -6F, -2F, 5F, 7F, 4F)
                .texOffs(32, 0).addBox(-3.5F, -10F, -3F, 7F, 6F, 6F)
                .texOffs(20, 26).addBox(-3F, -1F, -2.5F, 6F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.628319F, 0.0F, 0.0F));
        PartDefinition head = waist.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -3F, -4F, 8F, 6F, 8F)
                .texOffs(58, 0).addBox(-4.5F, -4F, -4.5F, 9F, 3F, 9F)
                .texOffs(116, 26).addBox(-1F, -1.2F, -5F, 2F, 4F, 2F),
                PartPose.offset(0F, -6F, -8F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(42, 26).addBox(-3F, 0F, -5.5F, 6F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 2F, 1F, 0.139626F, 0.0F, 0.0F));
        head.addOrReplaceChild("crest", CubeListBuilder.create()
                .texOffs(34, 14).addBox(-1F, -4F, -3F, 2F, 5F, 6F)
                .texOffs(64, 26).addBox(-1.5F, -3.4F, 2.7F, 3F, 3F, 5F)
                .texOffs(0, 35).addBox(-0.9F, -3F, 7.5F, 2F, 2F, 4F),
                PartPose.offsetAndRotation(0F, -4F, 0F, -0.174533F, 0.0F, 0.0F));
        body.addOrReplaceChild("leftSword", CubeListBuilder.create()
                .texOffs(96, 26).addBox(-1F, -6.1F, -0.5F, 2F, 6F, 1F)
                .texOffs(42, 35).addBox(-3F, -7F, -1F, 6F, 1F, 2F)
                .texOffs(22, 35).addBox(-0.5F, -10.95F, -0.5F, 1F, 4F, 1F)
                .texOffs(58, 35).addBox(-1F, -11.88F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(2F, -7F, 2F, -0.959931F, 0.244346F, 0.575959F));
        PartDefinition leftArm = waist.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F)
                .texOffs(50, 14).addBox(-3F, -2F, -3F, 6F, 5F, 6F),
                PartPose.offsetAndRotation(6F, -5F, -4F, 0.558505F, 0.0F, -0.959931F));
        leftArm.addOrReplaceChild("leftBlade", CubeListBuilder.create()
                .texOffs(80, 26).addBox(-2F, -1F, -2F, 4F, 4F, 4F)
                .texOffs(106, 0).addBox(-1F, 2.9F, -1.95F, 2F, 8F, 4F)
                .texOffs(12, 35).addBox(-0.95F, 10.8F, -2F, 2F, 3F, 3F)
                .texOffs(26, 35).addBox(-0.5F, 13.7F, -2.1F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 8F, 0F, -1.518436F, 0.418879F, 0.174533F));
        PartDefinition leftLeg = waist.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-2F, -1F, -2F, 4F, 8F, 4F),
                PartPose.offsetAndRotation(2.6F, 0F, 0F, -0.733038F, 0.0F, -0.087266F));
        PartDefinition leftShin = leftLeg.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(98, 14).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F)
                .texOffs(102, 26).addBox(-1.35F, -1F, -2F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 1.361357F, 0.0F, 0.0F));
        leftShin.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-2F, -1F, -4F, 4F, 3F, 6F)
                .texOffs(32, 35).addBox(-1.5F, 0F, -6F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 7F, 0F, -0.628319F, 0.0F, 0.0F));
        body.addOrReplaceChild("rightSword", CubeListBuilder.create()
                .texOffs(96, 26).addBox(-1F, -6.1F, -0.5F, 2F, 6F, 1F)
                .texOffs(42, 35).addBox(-3F, -7F, -1F, 6F, 1F, 2F)
                .texOffs(22, 35).addBox(-0.5F, -10.95F, -0.5F, 1F, 4F, 1F)
                .texOffs(58, 35).addBox(-1F, -11.88F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(-2F, -7F, 2F, -0.959931F, -0.244346F, -0.575959F));
        PartDefinition rightArm = waist.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F)
                .texOffs(74, 14).addBox(-3F, -2F, -3F, 6F, 5F, 6F),
                PartPose.offsetAndRotation(-6F, -5F, -4F, 0.558505F, 0.0F, 0.959931F));
        rightArm.addOrReplaceChild("rightBlade", CubeListBuilder.create()
                .texOffs(80, 26).addBox(-2F, -1F, -2F, 4F, 4F, 4F)
                .texOffs(106, 0).addBox(-1F, 2.9F, -1.95F, 2F, 8F, 4F)
                .texOffs(12, 35).addBox(-0.95F, 10.8F, -2F, 2F, 3F, 3F)
                .texOffs(26, 35).addBox(-0.5F, 13.7F, -2.1F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 8F, 0F, -1.518436F, -0.418879F, -0.174533F));
        PartDefinition rightLeg = waist.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-2F, -1F, -2F, 4F, 8F, 4F),
                PartPose.offsetAndRotation(-2.6F, 0F, 0F, -0.733038F, 0.0F, 0.087266F));
        PartDefinition rightShin = rightLeg.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(98, 14).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F)
                .texOffs(102, 26).addBox(-1.35F, -1F, -2F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 1.361357F, 0.0F, 0.0F));
        rightShin.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-2F, -1F, -4F, 4F, 3F, 6F)
                .texOffs(32, 35).addBox(-1.5F, 0F, -6F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 7F, 0F, -0.628319F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
