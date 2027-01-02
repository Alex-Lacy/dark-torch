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
                        .texOffs(0, 0).addBox(-8F, 0F, -1F, 16F, 14F, 1F)
                        .texOffs(34, 0).addBox(-8.5F, -0.06F, -1.52F, 17F, 2F, 1F)
                        .texOffs(70, 0).addBox(1F, 2F, -1.79F, 4F, 15F, 1F)
                        .texOffs(80, 0).addBox(1.06F, 16F, -1.93F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 24F, -8F, -1.5708F, 0F, 0F));
        PartDefinition hem = robe.addOrReplaceChild("hem",
                CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-10F, 0F, -1.19F, 20F, 9F, 1F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, -0.10472F));
        PartDefinition pleat = robe.addOrReplaceChild("pleat",
                CubeListBuilder.create()
                        .texOffs(132, 0).addBox(-1F, 0F, -1.9F, 3F, 16F, 1F),
                PartPose.offsetAndRotation(-6F, 1F, 0F, 0F, 0F, -0.191986F));
        PartDefinition back = root.addOrReplaceChild("back",
                CubeListBuilder.create()
                        .texOffs(140, 0).addBox(-8.06F, -0.76F, -9F, 16F, 1F, 18F)
                        .texOffs(208, 0).addBox(-9F, -1.2F, 6F, 18F, 1F, 4F)
                        .texOffs(0, 19).addBox(-9.04F, -1.42F, 4.94F, 18F, 1F, 1F),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition light = back.addOrReplaceChild("light",
                CubeListBuilder.create()
                        .texOffs(38, 19).addBox(-5F, -0.55F, -7.19F, 10F, 1F, 12F),
                PartPose.offset(0F, -0.85F, 0F));
        PartDefinition lapelLeft = back.addOrReplaceChild("lapelLeft",
                CubeListBuilder.create()
                        .texOffs(82, 19).addBox(-5F, -0.5F, -7.16F, 5F, 1F, 13F)
                        .texOffs(118, 19).addBox(-5.06F, -0.62F, -7.11F, 1F, 1F, 13F),
                PartPose.offsetAndRotation(9F, -1.25F, -1F, 0F, 0F, 0.314159F));
        PartDefinition sleeveLeft = root.addOrReplaceChild("sleeveLeft",
                CubeListBuilder.create()
                        .texOffs(146, 19).addBox(-3F, -1F, -1.08F, 6F, 12F, 1F),
                PartPose.offsetAndRotation(8F, 24F, 8F, -1.5708F, -2.3911F, 0F));
        PartDefinition creaseLeft = sleeveLeft.addOrReplaceChild("creaseLeft",
                CubeListBuilder.create()
                        .texOffs(160, 19).addBox(-3.5F, -1F, -1.84F, 7F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 7F, 0F, 0F, 0F, -0.279253F));
        PartDefinition cuffLeft = sleeveLeft.addOrReplaceChild("cuffLeft",
                CubeListBuilder.create()
                        .texOffs(176, 19).addBox(-2.5F, -2F, -1.29F, 5F, 8F, 1F)
                        .texOffs(188, 19).addBox(-3.5F, 4F, -1.58F, 7F, 5F, 1F)
                        .texOffs(204, 19).addBox(-3.56F, 8.5F, -1.82F, 7F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0F, 0F, 0.890118F));
        PartDefinition lapelRight = back.addOrReplaceChild("lapelRight",
                CubeListBuilder.create()
                        .texOffs(82, 19).addBox(0F, -0.5F, -7.16F, 5F, 1F, 13F)
                        .texOffs(118, 19).addBox(4.06F, -0.62F, -7.11F, 1F, 1F, 13F),
                PartPose.offsetAndRotation(-9F, -1.25F, -1F, 0F, 0F, -0.314159F));
        PartDefinition sleeveRight = root.addOrReplaceChild("sleeveRight",
                CubeListBuilder.create()
                        .texOffs(220, 19).addBox(-3F, -1F, -1.08F, 6F, 17F, 1F),
                PartPose.offsetAndRotation(-8F, 24F, 8F, -1.5708F, 0.767945F, 0F));
        PartDefinition creaseRight = sleeveRight.addOrReplaceChild("creaseRight",
                CubeListBuilder.create()
                        .texOffs(160, 19).addBox(-3.5F, -1F, -1.84F, 7F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0.279253F));
        PartDefinition cuffRight = sleeveRight.addOrReplaceChild("cuffRight",
                CubeListBuilder.create()
                        .texOffs(176, 19).addBox(-2.5F, -2F, -1.29F, 5F, 8F, 1F)
                        .texOffs(188, 19).addBox(-3.5F, 4F, -1.58F, 7F, 5F, 1F)
                        .texOffs(204, 19).addBox(-3.56F, 8.5F, -1.82F, 7F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, -0.680678F));
        PartDefinition head = back.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 37).addBox(-4F, -7F, -4F, 8F, 9F, 8F)
                        .texOffs(32, 37).addBox(-1F, -4F, -5F, 2F, 4F, 2F)
                        .texOffs(40, 37).addBox(-4.5F, -3.07F, 0.08F, 9F, 5F, 4F),
                PartPose.offsetAndRotation(0F, -5.7F, 12.12F, -1.5708F, 0F, -0.20944F));
        PartDefinition beard = head.addOrReplaceChild("beard",
                CubeListBuilder.create()
                        .texOffs(66, 37).addBox(-3.5F, -1F, -1F, 7F, 6F, 3F)
                        .texOffs(86, 37).addBox(-2.5F, 4F, -0.7F, 5F, 5F, 2F)
                        .texOffs(100, 37).addBox(-1.5F, 8F, -0.4F, 3F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 1F, -4F, 0.383972F, 0F, 0.506145F));
        PartDefinition cap = head.addOrReplaceChild("cap",
                CubeListBuilder.create()
                        .texOffs(110, 37).addBox(-4.5F, -2F, -4.5F, 9F, 3F, 9F)
                        .texOffs(146, 37).addBox(-5F, 0.3F, -5F, 10F, 1F, 10F)
                        .texOffs(186, 37).addBox(-3F, -4F, -3F, 6F, 2F, 6F)
                        .texOffs(210, 37).addBox(-0.5F, -10F, -0.5F, 1F, 7F, 1F)
                        .texOffs(214, 37).addBox(-1F, -11F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, -7F, 0F));
        PartDefinition halo0 = cap.addOrReplaceChild("halo0",
                CubeListBuilder.create()
                        .texOffs(222, 37).addBox(-6F, -0.5F, -6F, 12F, 1F, 1F)
                        .texOffs(222, 37).addBox(-6F, -0.5F, 5F, 12F, 1F, 1F)
                        .texOffs(0, 54).addBox(-6F, -0.5F, -5F, 1F, 1F, 10F)
                        .texOffs(0, 54).addBox(5F, -0.5F, -5F, 1F, 1F, 10F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.872665F, 0F, -0.401426F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
