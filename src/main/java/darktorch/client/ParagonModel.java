package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ParagonModel extends EntityModel<LivingEntityRenderState> {
    public ParagonModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition thorax = root.addOrReplaceChild("thorax", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 4.0F, 8.0F)
                .texOffs(28, 0).addBox(-3.5F, -1.7F, -1.0F, 7.0F, 3.0F, 7.0F)
                .texOffs(80, 0).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 1.0F, 5.0F)
                .texOffs(114, 0).addBox(-1.5F, -4.0F, 0.8F, 3.0F, 2.0F, 3.0F)
                .texOffs(56, 0).addBox(-2.5F, -5.5F, -1.0F, 5.0F, 2.0F, 7.0F)
                .texOffs(106, 12).addBox(-1.5F, -5.3F, -2.0F, 3.0F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 20.0F, 0.0F));
        PartDefinition mask = thorax.addOrReplaceChild("mask", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-2.0F, -1.12F, -3.0F, 4.0F, 3.0F, 3.0F)
                .texOffs(72, 12).addBox(-0.5F, 0.55F, -4.0F, 1.0F, 1.0F, 2.0F)
                .texOffs(114, 12).addBox(0.95F, 0.25F, -3.2F, 1.0F, 1.0F, 1.0F)
                .texOffs(8, 17).addBox(-1.95F, 0.25F, -3.2F, 1.0F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, -2.0F));
        thorax.addOrReplaceChild("leaf", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-3.0F, 0.0F, -4.0F, 6.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 3.0F, -3.0F));
        mask.addOrReplaceChild("leftHorn", CubeListBuilder.create()
                .texOffs(78, 12).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.45F, -0.6F, -1.9F, -0.488692F, 0.0F, 0.418879F));
        thorax.addOrReplaceChild("leftMid", CubeListBuilder.create()
                .texOffs(118, 12).addBox(-0.2F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F)
                .texOffs(40, 12).addBox(1.9F, 0.0F, -0.6F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(2.6F, 1.0F, 0.1F, 0.0F, -0.261799F, 0.0F));
        thorax.addOrReplaceChild("leftRear", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-0.2F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F)
                .texOffs(44, 12).addBox(1.9F, 0.0F, -0.6F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(2.6F, 1.0F, 3.1F, 0.0F, 0.261799F, 0.0F));
        thorax.addOrReplaceChild("leftMallet", CubeListBuilder.create()
                .texOffs(20, 12).addBox(-0.5F, -0.5F, -3.8F, 1.0F, 1.0F, 4.0F)
                .texOffs(48, 12).addBox(-1.42F, -0.8F, -4.6F, 2.0F, 2.0F, 2.0F)
                .texOffs(82, 12).addBox(-1.98F, 1.15F, -4.58F, 3.0F, 1.0F, 2.0F),
                PartPose.offset(2.7F, 0.35F, -2.0F));
        mask.addOrReplaceChild("rightHorn", CubeListBuilder.create()
                .texOffs(92, 12).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.45F, -0.6F, -1.9F, -0.488692F, 0.0F, -0.418879F));
        thorax.addOrReplaceChild("rightMid", CubeListBuilder.create()
                .texOffs(12, 17).addBox(-2.8F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F)
                .texOffs(56, 12).addBox(-2.9F, 0.0F, -0.6F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-2.6F, 1.0F, 0.1F, 0.0F, 0.261799F, 0.0F));
        thorax.addOrReplaceChild("rightRear", CubeListBuilder.create()
                .texOffs(20, 17).addBox(-2.8F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F)
                .texOffs(60, 12).addBox(-2.9F, 0.0F, -0.6F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-2.6F, 1.0F, 3.1F, 0.0F, -0.261799F, 0.0F));
        thorax.addOrReplaceChild("rightMallet", CubeListBuilder.create()
                .texOffs(30, 12).addBox(-0.5F, -0.5F, -3.8F, 1.0F, 1.0F, 4.0F)
                .texOffs(64, 12).addBox(-0.58F, -0.8F, -4.6F, 2.0F, 2.0F, 2.0F)
                .texOffs(96, 12).addBox(-1.02F, 1.15F, -4.58F, 3.0F, 1.0F, 2.0F),
                PartPose.offset(-2.7F, 0.35F, -2.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
