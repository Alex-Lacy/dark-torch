package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AstrologerShedModel extends EntityModel<LivingEntityRenderState> {
    public AstrologerShedModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition robe = root.addOrReplaceChild("robe",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8F, 0F, -3F, 16F, 14F, 6F)
                        .texOffs(44, 0).addBox(-10F, 12F, -3.6F, 20F, 9F, 6F)
                        .texOffs(96, 0).addBox(-8.5F, -0.06F, -3.3F, 17F, 2F, 6F)
                        .texOffs(142, 0).addBox(1F, 2F, -4F, 4F, 15F, 1F)
                        .texOffs(152, 0).addBox(1.06F, 16F, -4.2F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 21F, -8F, -1.5708F, 0F, 0F));
        PartDefinition back = root.addOrReplaceChild("back",
                CubeListBuilder.create()
                        .texOffs(162, 0).addBox(-7F, -1F, -9F, 14F, 2F, 18F)
                        .texOffs(0, 20).addBox(-9F, -3F, 6F, 18F, 4F, 4F)
                        .texOffs(44, 20).addBox(-9F, -3.1F, 5F, 18F, 4F, 1F),
                PartPose.offset(0F, 23F, 0F));
        PartDefinition light = back.addOrReplaceChild("light",
                CubeListBuilder.create()
                        .texOffs(82, 20).addBox(-5F, -0.55F, -7F, 10F, 1F, 12F),
                PartPose.offset(0F, -1F, 0F));
        PartDefinition lapelLeft = back.addOrReplaceChild("lapelLeft",
                CubeListBuilder.create()
                        .texOffs(126, 20).addBox(0F, -2F, -7F, 5F, 2F, 13F)
                        .texOffs(162, 20).addBox(4.08F, -2.13F, -6.94F, 1F, 2F, 13F),
                PartPose.offsetAndRotation(5F, -1F, -1F, 0F, 0F, -0.139626F));
        PartDefinition sleeveLeft = root.addOrReplaceChild("sleeveLeft",
                CubeListBuilder.create()
                        .texOffs(190, 20).addBox(-2.5F, -1F, -2.5F, 5F, 12F, 5F),
                PartPose.offsetAndRotation(8F, 21F, 8F, -1.5708F, -1.97222F, 0F));
        PartDefinition cuffLeft = sleeveLeft.addOrReplaceChild("cuffLeft",
                CubeListBuilder.create()
                        .texOffs(210, 20).addBox(-2F, -1F, -2F, 4F, 8F, 4F)
                        .texOffs(226, 20).addBox(-3F, 4F, -3F, 6F, 5F, 6F)
                        .texOffs(0, 37).addBox(-3.06F, 8.5F, -3.06F, 6F, 1F, 6F)
                        .texOffs(24, 37).addBox(-1.5F, 9F, -1.5F, 3F, 4F, 3F)
                        .texOffs(36, 37).addBox(-1F, 13F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0F, 0F, 0.558505F));
        PartDefinition lapelRight = back.addOrReplaceChild("lapelRight",
                CubeListBuilder.create()
                        .texOffs(126, 20).addBox(-5F, -2F, -7F, 5F, 2F, 13F)
                        .texOffs(162, 20).addBox(-5.08F, -2.13F, -6.94F, 1F, 2F, 13F),
                PartPose.offsetAndRotation(-5F, -1F, -1F, 0F, 0F, 0.418879F));
        PartDefinition sleeveRight = root.addOrReplaceChild("sleeveRight",
                CubeListBuilder.create()
                        .texOffs(44, 37).addBox(-2.5F, -1F, -2.5F, 5F, 17F, 5F),
                PartPose.offsetAndRotation(-8F, 21F, 8F, -1.5708F, 0.767945F, 0F));
        PartDefinition cuffRight = sleeveRight.addOrReplaceChild("cuffRight",
                CubeListBuilder.create()
                        .texOffs(210, 20).addBox(-2F, -1F, -2F, 4F, 8F, 4F)
                        .texOffs(226, 20).addBox(-3F, 4F, -3F, 6F, 5F, 6F)
                        .texOffs(0, 37).addBox(-3.06F, 8.5F, -3.06F, 6F, 1F, 6F)
                        .texOffs(24, 37).addBox(-1.5F, 9F, -1.5F, 3F, 4F, 3F)
                        .texOffs(64, 37).addBox(-1F, 13F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, -0.558505F));
        PartDefinition head = back.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(72, 37).addBox(-4F, -7F, -4F, 8F, 9F, 8F)
                        .texOffs(104, 37).addBox(-1F, -4F, -5F, 2F, 4F, 2F)
                        .texOffs(112, 37).addBox(-4.5F, -3.07F, 0.08F, 9F, 5F, 4F),
                PartPose.offsetAndRotation(0F, -4.7F, 12F, -1.5708F, 0F, -0.20944F));
        PartDefinition beard = head.addOrReplaceChild("beard",
                CubeListBuilder.create()
                        .texOffs(138, 37).addBox(-3.5F, -1F, -1F, 7F, 6F, 3F)
                        .texOffs(158, 37).addBox(-2.5F, 4F, -0.7F, 5F, 5F, 2F)
                        .texOffs(172, 37).addBox(-1.5F, 8F, -0.4F, 3F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 1F, -4F, 0.383972F, 0F, 0.506145F));
        PartDefinition cap = head.addOrReplaceChild("cap",
                CubeListBuilder.create()
                        .texOffs(182, 37).addBox(-4.5F, -2F, -4.5F, 9F, 3F, 9F)
                        .texOffs(0, 59).addBox(-5F, 0.3F, -5F, 10F, 1F, 10F)
                        .texOffs(40, 59).addBox(-3F, -4F, -3F, 6F, 2F, 6F)
                        .texOffs(64, 59).addBox(-0.5F, -10F, -0.5F, 1F, 7F, 1F)
                        .texOffs(68, 59).addBox(-1F, -11F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, -7F, 0F));
        PartDefinition halo0 = cap.addOrReplaceChild("halo0",
                CubeListBuilder.create()
                        .texOffs(76, 59).addBox(-6F, -0.5F, -6F, 12F, 1F, 1F)
                        .texOffs(76, 59).addBox(-6F, -0.5F, 5F, 12F, 1F, 1F)
                        .texOffs(102, 59).addBox(-6F, -0.5F, -5F, 1F, 1F, 10F)
                        .texOffs(102, 59).addBox(5F, -0.5F, -5F, 1F, 1F, 10F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.872665F, 0F, -0.401426F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
