package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AccuserModel extends EntityModel<LivingEntityRenderState> {
    public AccuserModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition mantle = root.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5F, -11F, -3F, 10F, 9F, 6F)
                .texOffs(33, 0).addBox(-7F, -11.5F, -3.5F, 14F, 2F, 7F)
                .texOffs(76, 0).addBox(-4F, -3F, -2.5F, 8F, 5F, 5F)
                .texOffs(103, 0).addBox(-4.5F, 1F, -3F, 9F, 2F, 6F)
                .texOffs(134, 0).addBox(-2F, -14F, -2F, 4F, 4F, 4F)
                .texOffs(151, 0).addBox(-3F, -10F, -4F, 6F, 10F, 1F)
                .texOffs(166, 0).addBox(-2F, -10F, -5F, 4F, 4F, 1F)
                .texOffs(177, 0).addBox(-2F, -12F, 3.6F, 4F, 15F, 2F),
                PartPose.offsetAndRotation(0F, -3F, 0F, 0F, 0F, 0F));

        mantle.addOrReplaceChild("collarRight", CubeListBuilder.create()
                .texOffs(190, 0).addBox(-3F, -10F, 1.2F, 6F, 12F, 1F)
                .texOffs(205, 0).addBox(-3.5F, -11F, 1F, 7F, 1F, 2F)
                .texOffs(224, 0).addBox(-2F, -8F, -2F, 4F, 9F, 3F)
                .texOffs(0, 18).addBox(-2.5F, -9F, -2.5F, 5F, 2F, 6F),
                PartPose.offsetAndRotation(-5F, -10F, 2F, 0.32F, 0F, -0.56F));

        mantle.addOrReplaceChild("tailRight", CubeListBuilder.create()
                .texOffs(23, 18).addBox(-3F, 0F, -2F, 6F, 24F, 4F)
                .texOffs(44, 18).addBox(-2F, 2F, -3F, 4F, 19F, 1F),
                PartPose.offsetAndRotation(-3F, 2F, 1F, 0.12F, 0F, 0.19F));

        mantle.addOrReplaceChild("trainRight", CubeListBuilder.create()
                .texOffs(55, 18).addBox(-2F, 0F, 0F, 4F, 26F, 1F),
                PartPose.offsetAndRotation(-2F, 1F, 3F, 0.34F, 0F, 0.36F));

        root.addOrReplaceChild("armRight", CubeListBuilder.create()
                .texOffs(66, 18).addBox(-2.5F, -2F, -2.5F, 5F, 5F, 5F)
                .texOffs(87, 18).addBox(-1.5F, 2F, -1.5F, 3F, 16F, 3F)
                .texOffs(100, 18).addBox(-2F, 9F, -2F, 4F, 7F, 4F)
                .texOffs(117, 18).addBox(-2.5F, 15F, -2.5F, 5F, 2F, 5F),
                PartPose.offsetAndRotation(-6F, -12F, 0F, -1.01F, 0.785F, 0F));

        root.addOrReplaceChild("handRight", CubeListBuilder.create()
                .texOffs(134, 0).addBox(-2F, -2.2F, -0.8F, 4F, 4F, 4F)
                .texOffs(138, 18).addBox(-2.5F, -1.9F, -2.2F, 5F, 3F, 2F)
                .texOffs(153, 18).addBox(1F, 0.2F, -1.3F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(-15F, -4F, -9F, 0F, 0F, 0F));

        mantle.addOrReplaceChild("collarLeft", CubeListBuilder.create()
                .texOffs(190, 0).addBox(-3F, -10F, 1.2F, 6F, 12F, 1F)
                .texOffs(205, 0).addBox(-3.5F, -11F, 1F, 7F, 1F, 2F)
                .texOffs(224, 0).addBox(-2F, -8F, -2F, 4F, 9F, 3F)
                .texOffs(0, 18).addBox(-2.5F, -9F, -2.5F, 5F, 2F, 6F),
                PartPose.offsetAndRotation(5F, -10F, 2F, 0.32F, 0F, 0.56F));

        mantle.addOrReplaceChild("tailLeft", CubeListBuilder.create()
                .texOffs(23, 18).addBox(-3F, 0F, -2F, 6F, 24F, 4F)
                .texOffs(44, 18).addBox(-2F, 2F, -3F, 4F, 19F, 1F),
                PartPose.offsetAndRotation(3F, 2F, 1F, 0.12F, 0F, -0.19F));

        mantle.addOrReplaceChild("trainLeft", CubeListBuilder.create()
                .texOffs(55, 18).addBox(-2F, 0F, 0F, 4F, 26F, 1F),
                PartPose.offsetAndRotation(2F, 1F, 3F, 0.34F, 0F, -0.36F));

        root.addOrReplaceChild("armLeft", CubeListBuilder.create()
                .texOffs(66, 18).addBox(-2.5F, -2F, -2.5F, 5F, 5F, 5F)
                .texOffs(87, 18).addBox(-1.5F, 2F, -1.5F, 3F, 16F, 3F)
                .texOffs(100, 18).addBox(-2F, 9F, -2F, 4F, 7F, 4F)
                .texOffs(117, 18).addBox(-2.5F, 15F, -2.5F, 5F, 2F, 5F),
                PartPose.offsetAndRotation(6F, -12F, 0F, -1.01F, -0.785F, 0F));

        PartDefinition handLeft = root.addOrReplaceChild("handLeft", CubeListBuilder.create()
                .texOffs(134, 0).addBox(-2F, -2.2F, -0.8F, 4F, 4F, 4F)
                .texOffs(138, 18).addBox(-2.5F, -1.9F, -2.2F, 5F, 3F, 2F)
                .texOffs(153, 18).addBox(-3F, 0.2F, -1.3F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(15F, -4F, -9F, 0F, 0F, 0F));

        handLeft.addOrReplaceChild("nib", CubeListBuilder.create()
                .texOffs(164, 18).addBox(-1F, -2F, -8F, 2F, 2F, 7F)
                .texOffs(183, 18).addBox(-0.5F, -1.8F, -9F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        mantle.addOrReplaceChild("lapel", CubeListBuilder.create()
                .texOffs(190, 18).addBox(-2F, 0F, -1F, 4F, 18F, 1F)
                .texOffs(201, 18).addBox(-1.5F, 17F, -1.4F, 3F, 3F, 2F)
                .texOffs(212, 18).addBox(-0.5F, 19F, -1F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 2F, -2.2F, 0F, 0F, 0F));

        PartDefinition head = mantle.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(217, 18).addBox(-4F, -10F, -3F, 8F, 9F, 7F)
                .texOffs(0, 47).addBox(-4.5F, -11F, -4.2F, 9F, 2F, 8F)
                .texOffs(35, 47).addBox(-4.5F, -9F, -4F, 9F, 6F, 2F)
                .texOffs(58, 47).addBox(-5F, -8F, -5F, 10F, 2F, 2F)
                .texOffs(83, 47).addBox(-3.5F, -3F, -4.1F, 7F, 1F, 2F)
                .texOffs(102, 47).addBox(-2F, -12F, 1F, 4F, 10F, 4F),
                PartPose.offsetAndRotation(0F, -12F, -1F, 0F, 0F, 0F));

        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(119, 47).addBox(-3F, -0.1F, -4.2F, 6F, 2F, 5F)
                .texOffs(142, 47).addBox(-2.5F, -0.3F, -4.4F, 5F, 1F, 1F)
                .texOffs(155, 47).addBox(-2F, 1F, -4F, 4F, 2F, 3F),
                PartPose.offsetAndRotation(0F, -2F, 0F, 0F, 0F, 0F));

        PartDefinition docket = root.addOrReplaceChild("docket", CubeListBuilder.create()
                .texOffs(170, 47).addBox(-11F, -1F, -1F, 22F, 2F, 2F),
                PartPose.offsetAndRotation(-15F, -4F, -11F, 0F, 0F, 0F));

        PartDefinition rolled = docket.addOrReplaceChild("rolled", CubeListBuilder.create()
                .texOffs(0, 62).addBox(-9F, -2F, -2F, 18F, 4F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        rolled.addOrReplaceChild("seal_1", CubeListBuilder.create()
                .texOffs(45, 62).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F)
                .texOffs(50, 62).addBox(-2F, 4F, -1F, 4F, 4F, 2F),
                PartPose.offsetAndRotation(-8F, 1F, 0F, 0F, 0F, 0F));

        rolled.addOrReplaceChild("seal_2", CubeListBuilder.create()
                .texOffs(63, 62).addBox(-0.5F, 0F, -0.5F, 1F, 9F, 1F)
                .texOffs(50, 62).addBox(-2F, 8F, -1F, 4F, 4F, 2F),
                PartPose.offsetAndRotation(-4.8F, 1F, 0F, 0F, 0F, 0F));

        rolled.addOrReplaceChild("seal_3", CubeListBuilder.create()
                .texOffs(45, 62).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F)
                .texOffs(50, 62).addBox(-2F, 4F, -1F, 4F, 4F, 2F),
                PartPose.offsetAndRotation(-1.6F, 1F, 0F, 0F, 0F, 0F));

        rolled.addOrReplaceChild("seal_4", CubeListBuilder.create()
                .texOffs(63, 62).addBox(-0.5F, 0F, -0.5F, 1F, 9F, 1F)
                .texOffs(50, 62).addBox(-2F, 8F, -1F, 4F, 4F, 2F),
                PartPose.offsetAndRotation(1.6F, 1F, 0F, 0F, 0F, 0F));

        rolled.addOrReplaceChild("seal_5", CubeListBuilder.create()
                .texOffs(45, 62).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F)
                .texOffs(50, 62).addBox(-2F, 4F, -1F, 4F, 4F, 2F),
                PartPose.offsetAndRotation(4.8F, 1F, 0F, 0F, 0F, 0F));

        rolled.addOrReplaceChild("seal_6", CubeListBuilder.create()
                .texOffs(63, 62).addBox(-0.5F, 0F, -0.5F, 1F, 9F, 1F)
                .texOffs(50, 62).addBox(-2F, 8F, -1F, 4F, 4F, 2F),
                PartPose.offsetAndRotation(8F, 1F, 0F, 0F, 0F, 0F));

        PartDefinition open = docket.addOrReplaceChild("open", CubeListBuilder.create()
                .texOffs(68, 62).addBox(-9.5F, -1.5F, -1.5F, 19F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0.15F, 0F, 0F, 0F));

        PartDefinition leaf0 = open.addOrReplaceChild("leaf0", CubeListBuilder.create()
                .texOffs(113, 62).addBox(-8F, 0F, -0.5F, 16F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 1.1F, 0F, 0F, 0F, 0F));

        PartDefinition leaf1 = leaf0.addOrReplaceChild("leaf1", CubeListBuilder.create()
                .texOffs(148, 62).addBox(-8F, 0F, -0.5F, 16F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 7F, 0F, 0F, 0F, 0F));

        PartDefinition leaf2 = leaf1.addOrReplaceChild("leaf2", CubeListBuilder.create()
                .texOffs(183, 62).addBox(-8F, 0F, -0.5F, 16F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 7F, 0F, 0F, 0F, 0F));

        PartDefinition leaf3 = leaf2.addOrReplaceChild("leaf3", CubeListBuilder.create()
                .texOffs(218, 62).addBox(-8F, 0F, -0.5F, 16F, 7F, 1F)
                .texOffs(0, 73).addBox(-9F, 6F, -1.5F, 18F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 7F, 0F, 0F, 0F, 0F));

        leaf0.addOrReplaceChild("ember0", CubeListBuilder.create()
                .texOffs(43, 73).addBox(-7.5F, -1F, -0.4F, 15F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 5.9F, 0F, 0F, 0F, 0F));

        leaf1.addOrReplaceChild("ember1", CubeListBuilder.create()
                .texOffs(43, 73).addBox(-7.5F, -1F, -0.4F, 15F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 5.9F, 0F, 0F, 0F, 0F));

        leaf2.addOrReplaceChild("ember2", CubeListBuilder.create()
                .texOffs(43, 73).addBox(-7.5F, -1F, -0.4F, 15F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 5.9F, 0F, 0F, 0F, 0F));

        leaf3.addOrReplaceChild("ember3", CubeListBuilder.create()
                .texOffs(43, 73).addBox(-7.5F, -1F, -0.4F, 15F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 5.9F, 0F, 0F, 0F, 0F));

        root.addOrReplaceChild("iron", CubeListBuilder.create()
                .texOffs(76, 73).addBox(-1F, -26F, -1F, 2F, 45F, 2F)
                .texOffs(85, 73).addBox(-1.5F, 17F, -1.5F, 3F, 3F, 3F)
                .texOffs(98, 73).addBox(-2F, -23F, -2F, 4F, 3F, 4F)
                .texOffs(115, 73).addBox(-1.5F, -8F, -1.5F, 3F, 15F, 3F)
                .texOffs(128, 73).addBox(-5.5F, -35F, -2F, 11F, 11F, 4F)
                .texOffs(159, 73).addBox(-3F, -25F, -1.5F, 6F, 2F, 3F),
                PartPose.offsetAndRotation(15F, -4F, -9F, 0F, 0F, 0F));

        root.addOrReplaceChild("planted", CubeListBuilder.create()
                .texOffs(76, 73).addBox(-1F, -26F, -1F, 2F, 45F, 2F)
                .texOffs(85, 73).addBox(-1.5F, 17F, -1.5F, 3F, 3F, 3F)
                .texOffs(98, 73).addBox(-2F, -23F, -2F, 4F, 3F, 4F)
                .texOffs(115, 73).addBox(-1.5F, -8F, -1.5F, 3F, 15F, 3F)
                .texOffs(128, 73).addBox(-5.5F, -35F, -2F, 11F, 11F, 4F)
                .texOffs(159, 73).addBox(-3F, -25F, -1.5F, 6F, 2F, 3F),
                PartPose.offsetAndRotation(18F, 4F, -7.9F, 0F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
