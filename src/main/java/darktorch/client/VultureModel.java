package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class VultureModel extends EntityModel<LivingEntityRenderState> {
    public VultureModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -4F, -5F, 8F, 9F, 11F)
                .texOffs(38, 0).addBox(-3.5F, -3F, -6.2F, 7F, 7F, 3F)
                .texOffs(58, 0).addBox(-3F, -3.5F, 5F, 6F, 6F, 5F),
                PartPose.offset(0F, 14F, 0F));
        body.addOrReplaceChild("fan", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-2.94F, -1F, 0F, 6F, 2F, 6F)
                .texOffs(104, 0).addBox(-2F, -0.8F, 4F, 4F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 8F, -0.35F, 0F, 0F));
        body.addOrReplaceChild("collar", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-3.94F, -2.5F, -4F, 8F, 3F, 7F)
                .texOffs(30, 20).addBox(-3F, -1.5F, -4.6F, 6F, 3F, 3F),
                PartPose.offsetAndRotation(0F, -3F, -3F, 0.2F, 0F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(48, 20).addBox(-1.5F, -6F, -2.1F, 3F, 7F, 3F),
                PartPose.offset(0F, -3F, -4F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(60, 20).addBox(-2.5F, -2.5F, -3F, 5F, 5F, 5F)
                .texOffs(80, 20).addBox(-1.5F, -0.2F, -5.5F, 3F, 2F, 3F)
                .texOffs(92, 20).addBox(-1F, 0.4F, -6.4F, 2F, 3F, 2F),
                PartPose.offset(0F, -6F, -1F));
        head.addOrReplaceChild("mandible", CubeListBuilder.create()
                .texOffs(100, 20).addBox(-1.05F, 0F, -2.4F, 2F, 1F, 3F),
                PartPose.offset(0F, 1.42F, -2.7F));
        root.addOrReplaceChild("legLeft", CubeListBuilder.create()
                .texOffs(110, 20).addBox(-1.5F, -1F, -1.5F, 3F, 5F, 3F)
                .texOffs(0, 30).addBox(-1F, 2.85F, -1.12F, 2F, 4F, 2F)
                .texOffs(8, 30).addBox(-1.5F, 6F, -3F, 3F, 1F, 4F)
                .texOffs(22, 30).addBox(-1.45F, 5.95F, -3.8F, 1F, 1F, 2F)
                .texOffs(28, 30).addBox(0.45F, 5.95F, -3.8F, 1F, 1F, 2F),
                PartPose.offset(2.25F, 17F, 0F));
        PartDefinition wingLeft = body.addOrReplaceChild("wingLeft", CubeListBuilder.create()
                .texOffs(34, 30).addBox(-1.5F, -4F, -2F, 3F, 8F, 10F)
                .texOffs(60, 30).addBox(0.25F, -3.5F, -2.7F, 2F, 5F, 9F),
                PartPose.offset(4.25F, -1F, -1F));
        PartDefinition wristLeft = wingLeft.addOrReplaceChild("wristLeft", CubeListBuilder.create()
                .texOffs(82, 30).addBox(-1F, -3.4F, 0F, 2F, 7F, 6F)
                .texOffs(98, 30).addBox(0.35F, -3.6F, 1F, 1F, 4F, 6F),
                PartPose.offset(0F, 0F, 6F));
        wristLeft.addOrReplaceChild("tipLeft0", CubeListBuilder.create()
                .texOffs(112, 30).addBox(-0.5F, -1F, 0F, 1F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -2.85F, 5F, 0.0675F, 0F, 0F));
        wristLeft.addOrReplaceChild("tipLeft1", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-0.445F, -1F, 0F, 1F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -1F, 5F, 0.0225F, 0F, 0F));
        wristLeft.addOrReplaceChild("tipLeft2", CubeListBuilder.create()
                .texOffs(14, 48).addBox(-0.39F, -1F, 0F, 1F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 0.85F, 5F, -0.0225F, 0F, 0F));
        wristLeft.addOrReplaceChild("tipLeft3", CubeListBuilder.create()
                .texOffs(26, 48).addBox(-0.335F, -1F, 0F, 1F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 2.7F, 5F, -0.0675F, 0F, 0F));
        root.addOrReplaceChild("legRight", CubeListBuilder.create()
                .texOffs(34, 48).addBox(-1.5F, -1F, -1.5F, 3F, 5F, 3F)
                .texOffs(46, 48).addBox(-1F, 2.85F, -1.12F, 2F, 4F, 2F)
                .texOffs(54, 48).addBox(-1.5F, 6F, -3F, 3F, 1F, 4F)
                .texOffs(68, 48).addBox(-1.45F, 5.95F, -3.8F, 1F, 1F, 2F)
                .texOffs(74, 48).addBox(0.45F, 5.95F, -3.8F, 1F, 1F, 2F),
                PartPose.offset(-2.25F, 17F, 0F));
        PartDefinition wingRight = body.addOrReplaceChild("wingRight", CubeListBuilder.create()
                .texOffs(80, 48).addBox(-1.5F, -4F, -2F, 3F, 8F, 10F)
                .texOffs(106, 48).addBox(-2.25F, -3.5F, -2.7F, 2F, 5F, 9F),
                PartPose.offset(-4.25F, -1F, -1F));
        PartDefinition wristRight = wingRight.addOrReplaceChild("wristRight", CubeListBuilder.create()
                .texOffs(0, 66).addBox(-1F, -3.4F, 0F, 2F, 7F, 6F)
                .texOffs(16, 66).addBox(-1.35F, -3.6F, 1F, 1F, 4F, 6F),
                PartPose.offset(0F, 0F, 6F));
        wristRight.addOrReplaceChild("tipRight0", CubeListBuilder.create()
                .texOffs(30, 66).addBox(-0.5F, -1F, 0F, 1F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -2.85F, 5F, 0.0675F, 0F, 0F));
        wristRight.addOrReplaceChild("tipRight1", CubeListBuilder.create()
                .texOffs(42, 66).addBox(-0.445F, -1F, 0F, 1F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -1F, 5F, 0.0225F, 0F, 0F));
        wristRight.addOrReplaceChild("tipRight2", CubeListBuilder.create()
                .texOffs(56, 66).addBox(-0.39F, -1F, 0F, 1F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 0.85F, 5F, -0.0225F, 0F, 0F));
        wristRight.addOrReplaceChild("tipRight3", CubeListBuilder.create()
                .texOffs(68, 66).addBox(-0.335F, -1F, 0F, 1F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 2.7F, 5F, -0.0675F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
