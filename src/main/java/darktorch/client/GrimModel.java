package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GrimModel extends EntityModel<LivingEntityRenderState> {
    public GrimModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -5.0F, -10.0F, 10.0F, 10.0F, 16.0F)
                .texOffs(52, 0).addBox(-4.5F, -4.8F, 4.0F, 9.0F, 9.0F, 7.0F)
                .texOffs(84, 0).addBox(-6.0F, -5.6F, -11.0F, 12.0F, 12.0F, 8.0F)
                .texOffs(124, 0).addBox(-4.0F, -3.0F, -12.0F, 8.0F, 9.0F, 4.0F)
                .texOffs(148, 0).addBox(5.6F, -4.0F, -8.0F, 3.0F, 1.0F, 4.0F)
                .texOffs(162, 0).addBox(5.7F, -2.0F, -6.0F, 2.0F, 1.0F, 2.0F)
                .texOffs(162, 0).addBox(5.5F, -1.0F, -9.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 9.0F, 0.0F));

        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(170, 0).addBox(-5.5F, -5.0F, -8.0F, 11.0F, 11.0F, 9.0F)
                .texOffs(210, 0).addBox(-4.5F, 4.0F, -7.0F, 9.0F, 4.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, -8.0F, -0.5934F, 0.0F, 0.0F));

        PartDefinition rope = neck.addOrReplaceChild("rope", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-5.8F, -5.3F, -1.0F, 12.0F, 12.0F, 2.0F)
                .texOffs(28, 26).addBox(-4.0F, 4.85F, -1.6F, 3.0F, 3.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, -5.0F));

        rope.addOrReplaceChild("fray", CubeListBuilder.create()
                .texOffs(40, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(-2.5F, 7.0F, 0.0F, 0.5411F, 0.0F, 0.2094F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(48, 26).addBox(-5.0F, -5.0F, -6.0F, 10.0F, 9.0F, 8.0F)
                .texOffs(84, 26).addBox(-3.0F, -0.4F, -12.0F, 6.0F, 3.0F, 7.0F)
                .texOffs(110, 26).addBox(-2.0F, -0.95F, -12.6F, 4.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.6807F, 0.0F, 0.0F));

        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(122, 26).addBox(-2.5F, 0.05F, -6.5F, 5.0F, 2.0F, 7.0F)
                .texOffs(146, 26).addBox(-2.0F, -0.9F, -6.0F, 4.0F, 1.0F, 5.0F),
                PartPose.offset(0.0F, 2.0F, -5.0F));

        head.addOrReplaceChild("earLeft", CubeListBuilder.create()
                .texOffs(164, 26).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 3.0F, 5.0F)
                .texOffs(182, 26).addBox(0.0F, -0.5F, -2.5F, 3.0F, 9.0F, 5.0F),
                PartPose.offsetAndRotation(4.0F, -4.0F, 0.0F, 0.2269F, 0.0F, -0.2443F));

        head.addOrReplaceChild("cheekLeft", CubeListBuilder.create()
                .texOffs(198, 26).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(4.0F, 0.0F, -3.0F, 0.2793F, 0.0F, -0.1571F));

        head.addOrReplaceChild("browLeft", CubeListBuilder.create()
                .texOffs(214, 26).addBox(-2.0F, -0.9F, -1.0F, 4.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(3.0F, -2.5F, -6.0F, 0.0F, 0.0F, -0.1396F));

        PartDefinition foreLeft = body.addOrReplaceChild("foreLeft", CubeListBuilder.create()
                .texOffs(226, 26).addBox(-2.4F, -2.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(0, 43).addBox(-1.9F, 4.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(4.0F, 0.0F, -8.0F, 0.5585F, 0.0F, 0.0F));

        PartDefinition foreLeftShin = foreLeft.addOrReplaceChild("foreLeftShin", CubeListBuilder.create()
                .texOffs(16, 43).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, -1.1868F, 0.0F, 0.0F));

        foreLeftShin.addOrReplaceChild("foreLeftPaw", CubeListBuilder.create()
                .texOffs(28, 43).addBox(-2.0F, -0.5F, -3.4F, 4.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.6283F, 0.0F, 0.0F));

        PartDefinition hindLeft = body.addOrReplaceChild("hindLeft", CubeListBuilder.create()
                .texOffs(46, 43).addBox(-2.5F, -3.0F, -3.5F, 5.0F, 9.0F, 7.0F)
                .texOffs(0, 43).addBox(-1.9F, 4.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(4.0F, 0.0F, 8.0F, -0.5585F, 0.0F, 0.0F));

        PartDefinition hindLeftShin = hindLeft.addOrReplaceChild("hindLeftShin", CubeListBuilder.create()
                .texOffs(16, 43).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 1.1868F, 0.0F, 0.0F));

        hindLeftShin.addOrReplaceChild("hindLeftPaw", CubeListBuilder.create()
                .texOffs(28, 43).addBox(-2.0F, -0.5F, -3.4F, 4.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.6283F, 0.0F, 0.0F));

        head.addOrReplaceChild("earRight", CubeListBuilder.create()
                .texOffs(164, 26).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 3.0F, 5.0F)
                .texOffs(182, 26).addBox(-3.0F, -0.5F, -2.5F, 3.0F, 9.0F, 5.0F),
                PartPose.offsetAndRotation(-4.0F, -4.0F, 0.0F, 0.2269F, 0.0F, 0.2443F));

        head.addOrReplaceChild("cheekRight", CubeListBuilder.create()
                .texOffs(198, 26).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(-4.0F, 0.0F, -3.0F, 0.2793F, 0.0F, 0.1571F));

        head.addOrReplaceChild("browRight", CubeListBuilder.create()
                .texOffs(214, 26).addBox(-2.0F, -0.9F, -1.0F, 4.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-3.0F, -2.5F, -6.0F, 0.0F, 0.0F, 0.1396F));

        PartDefinition foreRight = body.addOrReplaceChild("foreRight", CubeListBuilder.create()
                .texOffs(226, 26).addBox(-2.4F, -2.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(0, 43).addBox(-1.9F, 4.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(-4.0F, 0.0F, -8.0F, 0.5585F, 0.0F, 0.0F));

        PartDefinition foreRightShin = foreRight.addOrReplaceChild("foreRightShin", CubeListBuilder.create()
                .texOffs(16, 43).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, -1.1868F, 0.0F, 0.0F));

        foreRightShin.addOrReplaceChild("foreRightPaw", CubeListBuilder.create()
                .texOffs(28, 43).addBox(-2.0F, -0.5F, -3.4F, 4.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.6283F, 0.0F, 0.0F));

        PartDefinition hindRight = body.addOrReplaceChild("hindRight", CubeListBuilder.create()
                .texOffs(46, 43).addBox(-2.5F, -3.0F, -3.5F, 5.0F, 9.0F, 7.0F)
                .texOffs(0, 43).addBox(-1.9F, 4.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(-4.0F, 0.0F, 8.0F, -0.5585F, 0.0F, 0.0F));

        PartDefinition hindRightShin = hindRight.addOrReplaceChild("hindRightShin", CubeListBuilder.create()
                .texOffs(16, 43).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 1.1868F, 0.0F, 0.0F));

        hindRightShin.addOrReplaceChild("hindRightPaw", CubeListBuilder.create()
                .texOffs(28, 43).addBox(-2.0F, -0.5F, -3.4F, 4.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.6283F, 0.0F, 0.0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(70, 43).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 10.0F, -0.8378F, 0.0F, 0.0F));

        PartDefinition brush = tail.addOrReplaceChild("brush", CubeListBuilder.create()
                .texOffs(96, 43).addBox(-2.5F, -2.5F, -1.0F, 5.0F, 5.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, -0.4712F, 0.0F, 0.0F));

        brush.addOrReplaceChild("tip", CubeListBuilder.create()
                .texOffs(122, 43).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.8029F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 256, 128);
    }
}
