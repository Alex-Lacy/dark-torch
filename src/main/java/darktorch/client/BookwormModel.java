package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BookwormModel extends EntityModel<LivingEntityRenderState> {
    public BookwormModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition belly = root.addOrReplaceChild("belly",
                CubeListBuilder.create().texOffs(86, 0).addBox(-3F, -2.93F, -1.5F, 6F, 6F, 3F),
                PartPose.offsetAndRotation(0F, 20.9F, 0F, 0F, 0F, 0F));
        PartDefinition crop = belly.addOrReplaceChild("crop",
                CubeListBuilder.create().texOffs(50, 0).addBox(-3.5F, -3.03F, -2.85F, 7F, 6F, 3F),
                PartPose.offsetAndRotation(0F, 0F, -1.3F, 0F, 0.0873F, 0F));
        PartDefinition collar = crop.addOrReplaceChild("collar",
                CubeListBuilder.create().texOffs(16, 0).addBox(-3F, -2.93F, -2.85F, 6F, 6F, 3F),
                PartPose.offsetAndRotation(0F, 0F, -2.65F, 0F, 0.1047F, 0F));
        PartDefinition head = collar.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -2.03F, -2.85F, 5F, 5F, 3F),
                PartPose.offsetAndRotation(0F, 0F, -2.65F, 0F, 0.0873F, 0F));
        PartDefinition collarRight = collar.addOrReplaceChild("collarRight",
                CubeListBuilder.create().texOffs(34, 0).addBox(-1F, 0F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(-2.56F, 2F, -1.5F, 0F, 0F, -0.1571F));
        PartDefinition collarLeft = collar.addOrReplaceChild("collarLeft",
                CubeListBuilder.create().texOffs(42, 0).addBox(-1F, 0F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(2.56F, 2F, -1.5F, 0F, 0F, 0.1571F));
        PartDefinition cropRight = crop.addOrReplaceChild("cropRight",
                CubeListBuilder.create().texOffs(70, 0).addBox(-1F, 0F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(-3.06F, 2F, -1.5F, 0F, 0F, -0.1571F));
        PartDefinition cropLeft = crop.addOrReplaceChild("cropLeft",
                CubeListBuilder.create().texOffs(78, 0).addBox(-1F, 0F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(3.06F, 2F, -1.5F, 0F, 0F, 0.1571F));
        PartDefinition gut = belly.addOrReplaceChild("gut",
                CubeListBuilder.create().texOffs(104, 0).addBox(-3.5F, -3.03F, -0.15F, 7F, 6F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 1.3F, 0F, 0.0698F, 0F));
        PartDefinition gutRight = gut.addOrReplaceChild("gutRight",
                CubeListBuilder.create().texOffs(0, 9).addBox(-1F, 0F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(-3.06F, 2F, 1.5F, 0F, 0F, -0.1571F));
        PartDefinition gutLeft = gut.addOrReplaceChild("gutLeft",
                CubeListBuilder.create().texOffs(8, 9).addBox(-1F, 0F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(3.06F, 2F, 1.5F, 0F, 0F, 0.1571F));
        PartDefinition rump = gut.addOrReplaceChild("rump",
                CubeListBuilder.create().texOffs(16, 9).addBox(-3F, -1.93F, -0.15F, 6F, 5F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 2.65F, 0F, 0.1222F, 0F));
        PartDefinition rumpRight = rump.addOrReplaceChild("rumpRight",
                CubeListBuilder.create().texOffs(34, 9).addBox(-1F, 0F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(-2.56F, 2F, 1.5F, 0F, 0F, -0.1571F));
        PartDefinition rumpLeft = rump.addOrReplaceChild("rumpLeft",
                CubeListBuilder.create().texOffs(42, 9).addBox(-1F, 0F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(2.56F, 2F, 1.5F, 0F, 0F, 0.1571F));
        PartDefinition tail = rump.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(50, 9).addBox(-2.5F, -2.03F, -0.15F, 5F, 5F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 2.65F, 0F, 0.0873F, 0F));
        PartDefinition tip = tail.addOrReplaceChild("tip",
                CubeListBuilder.create().texOffs(66, 9).addBox(-2F, -0.93F, -0.15F, 4F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 2.65F, 0F, 0.0349F, 0F));
        PartDefinition jawRight = head.addOrReplaceChild("jawRight",
                CubeListBuilder.create().texOffs(80, 9).addBox(-0.5F, -1F, -1.8F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-1.66F, 1F, -2.5F, 0F, -0.3316F, 0F));
        PartDefinition palpRight = head.addOrReplaceChild("palpRight",
                CubeListBuilder.create().texOffs(86, 9).addBox(-0.5F, -0.5F, -2.7F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(-1.4F, -1.26F, -2.25F, -0.5411F, 0.4189F, 0F));
        PartDefinition jawLeft = head.addOrReplaceChild("jawLeft",
                CubeListBuilder.create().texOffs(94, 9).addBox(-0.5F, -1F, -1.8F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(1.66F, 1F, -2.5F, 0F, 0.3316F, 0F));
        PartDefinition palpLeft = head.addOrReplaceChild("palpLeft",
                CubeListBuilder.create().texOffs(100, 9).addBox(-0.5F, -0.5F, -2.7F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(1.4F, -1.26F, -2.25F, -0.5411F, -0.4189F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
