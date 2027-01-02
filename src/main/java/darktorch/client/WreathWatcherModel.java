package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WreathWatcherModel extends EntityModel<LivingEntityRenderState> {
    public WreathWatcherModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition vine = root.addOrReplaceChild("vine", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, -0.15708F));
        vine.addOrReplaceChild("stock", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition shoot = vine.addOrReplaceChild("shoot", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -6.6F, 0.0F, 0.0F, 0.0F, 0.314159F));
        shoot.addOrReplaceChild("stalk", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-1.45F, -7.5F, -1.1F, 3.0F, 8.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition wreath = shoot.addOrReplaceChild("wreath", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-3.0F, -1.0F, -1.5F, 6.0F, 2.0F, 3.0F)
                .texOffs(72, 10).addBox(-1.0F, -1.4F, -2.0F, 2.0F, 2.0F, 1.0F)
                .texOffs(78, 10).addBox(3.2F, -2.3F, -1.7F, 1.0F, 1.0F, 1.0F)
                .texOffs(82, 10).addBox(-4.2F, -2.3F, -1.7F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, -0.15708F));
        root.addOrReplaceChild("leftRoot", CubeListBuilder.create()
                .texOffs(22, 0).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(1.0F, 23.0F, 0.0F, 0.0F, 0.523599F, 1.134464F));
        shoot.addOrReplaceChild("leftFrond", CubeListBuilder.create()
                .texOffs(30, 0).addBox(-1.0F, -5.0F, -0.5F, 2.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, -3.0F, 0.0F, -0.349066F, 0.0F, 1.012291F));
        wreath.addOrReplaceChild("leftTie", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, 0.0F, 0.1F, 0.0F, 0.0F, -0.331613F));
        PartDefinition leftArc0 = wreath.addOrReplaceChild("leftArc0", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-0.5F, -3.6F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.855211F));
        leftArc0.addOrReplaceChild("leftLaurel0", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-1.0F, -3.7F, -0.5F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.6F, -0.55F, 0.10472F, 0.0F, 0.453786F));
        leftArc0.addOrReplaceChild("leftBud0", CubeListBuilder.create()
                .texOffs(36, 10).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.43F, 0.0F, 0.0F, -0.436332F));
        PartDefinition leftArc1 = wreath.addOrReplaceChild("leftArc1", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-0.5F, -3.6F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, -2.0F, 0.075F, 0.0F, 0.0F, 0.20944F));
        leftArc1.addOrReplaceChild("leftLaurel1", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-1.0F, -3.7F, -0.5F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.6F, -0.55F, 0.10472F, 0.0F, 0.453786F));
        leftArc1.addOrReplaceChild("leftBud1", CubeListBuilder.create()
                .texOffs(42, 10).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.43F, 0.0F, 0.0F, -0.436332F));
        PartDefinition leftArc2 = wreath.addOrReplaceChild("leftArc2", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-0.5F, -3.6F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(4.6F, -5.0F, 0.15F, 0.0F, 0.0F, -0.226893F));
        leftArc2.addOrReplaceChild("leftLaurel2", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-1.0F, -3.7F, -0.5F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.6F, -0.55F, 0.10472F, 0.0F, 0.453786F));
        leftArc2.addOrReplaceChild("leftBud2", CubeListBuilder.create()
                .texOffs(48, 10).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.43F, 0.0F, 0.0F, -0.436332F));
        PartDefinition leftArc3 = wreath.addOrReplaceChild("leftArc3", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-0.5F, -3.6F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(3.6F, -8.0F, 0.225F, 0.0F, 0.0F, -0.942478F));
        leftArc3.addOrReplaceChild("leftLaurel3", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.0F, -3.7F, -0.5F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.6F, -0.55F, 0.10472F, 0.0F, 0.453786F));
        root.addOrReplaceChild("rightRoot", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-1.0F, 23.0F, 0.0F, 0.0F, -0.523599F, -1.134464F));
        vine.addOrReplaceChild("rightFrond", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-1.0F, -5.0F, -0.5F, 2.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, -3.0F, 0.0F, -0.349066F, 0.0F, -1.012291F));
        wreath.addOrReplaceChild("rightTie", CubeListBuilder.create()
                .texOffs(114, 0).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, 0.0F, 0.1F, 0.0F, 0.0F, 0.331613F));
        PartDefinition rightArc0 = wreath.addOrReplaceChild("rightArc0", CubeListBuilder.create()
                .texOffs(120, 0).addBox(-0.5F, -3.6F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.855211F));
        rightArc0.addOrReplaceChild("rightLaurel0", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-1.0F, -3.7F, -0.5F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.6F, -0.55F, -0.10472F, 0.0F, -0.453786F));
        rightArc0.addOrReplaceChild("rightBud0", CubeListBuilder.create()
                .texOffs(54, 10).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.43F, 0.0F, 0.0F, 0.436332F));
        PartDefinition rightArc1 = wreath.addOrReplaceChild("rightArc1", CubeListBuilder.create()
                .texOffs(6, 10).addBox(-0.5F, -3.6F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, -2.0F, 0.075F, 0.0F, 0.0F, -0.20944F));
        rightArc1.addOrReplaceChild("rightLaurel1", CubeListBuilder.create()
                .texOffs(10, 10).addBox(-1.0F, -3.7F, -0.5F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.6F, -0.55F, -0.10472F, 0.0F, -0.453786F));
        rightArc1.addOrReplaceChild("rightBud1", CubeListBuilder.create()
                .texOffs(60, 10).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.43F, 0.0F, 0.0F, 0.436332F));
        PartDefinition rightArc2 = wreath.addOrReplaceChild("rightArc2", CubeListBuilder.create()
                .texOffs(16, 10).addBox(-0.5F, -3.6F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-4.6F, -5.0F, 0.15F, 0.0F, 0.0F, 0.226893F));
        rightArc2.addOrReplaceChild("rightLaurel2", CubeListBuilder.create()
                .texOffs(20, 10).addBox(-1.0F, -3.7F, -0.5F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.6F, -0.55F, -0.10472F, 0.0F, -0.453786F));
        rightArc2.addOrReplaceChild("rightBud2", CubeListBuilder.create()
                .texOffs(66, 10).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.43F, 0.0F, 0.0F, 0.436332F));
        PartDefinition rightArc3 = wreath.addOrReplaceChild("rightArc3", CubeListBuilder.create()
                .texOffs(26, 10).addBox(-0.5F, -3.6F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-3.6F, -8.0F, 0.225F, 0.0F, 0.0F, 0.942478F));
        rightArc3.addOrReplaceChild("rightLaurel3", CubeListBuilder.create()
                .texOffs(30, 10).addBox(-1.0F, -3.7F, -0.5F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.6F, -0.55F, -0.10472F, 0.0F, -0.453786F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
