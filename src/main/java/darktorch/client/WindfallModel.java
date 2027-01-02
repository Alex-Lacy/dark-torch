package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WindfallModel extends EntityModel<LivingEntityRenderState> {
    public WindfallModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition stem = root.addOrReplaceChild("stem", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition skin = stem.addOrReplaceChild("skin", CubeListBuilder.create(),
                PartPose.offset(0.0F, 3.0F, 0.0F));
        skin.addOrReplaceChild("leftSkin", CubeListBuilder.create()
                .texOffs(0, 8).addBox(0.0F, 0.0F, -2.0F, 2.0F, 3.0F, 4.0F, new CubeDeformation(0.0F, -0.012F, 0.0F))
                .texOffs(0, 16).addBox(0.0F, 3.0F, -3.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F, -0.012F, 0.0F))
                .texOffs(0, 26).addBox(0.0F, 6.0F, -5.0F, 5.0F, 3.0F, 10.0F, new CubeDeformation(0.0F, -0.012F, 0.0F))
                .texOffs(0, 40).addBox(0.0F, 9.0F, -6.0F, 6.0F, 6.0F, 12.0F, new CubeDeformation(0.0F, -0.012F, 0.0F))
                .texOffs(0, 60).addBox(0.0F, 15.0F, -4.0F, 4.0F, 3.0F, 8.0F, new CubeDeformation(0.0F, -0.012F, 0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        skin.addOrReplaceChild("rightSkin", CubeListBuilder.create().mirror()
                .texOffs(0, 8).addBox(-2.0F, 0.0F, -2.0F, 2.0F, 3.0F, 4.0F, new CubeDeformation(0.0F, -0.012F, 0.0F))
                .texOffs(0, 16).addBox(-3.0F, 3.0F, -3.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F, -0.012F, 0.0F))
                .texOffs(0, 26).addBox(-5.0F, 6.0F, -5.0F, 5.0F, 3.0F, 10.0F, new CubeDeformation(0.0F, -0.012F, 0.0F))
                .texOffs(0, 40).addBox(-6.0F, 9.0F, -6.0F, 6.0F, 6.0F, 12.0F, new CubeDeformation(0.0F, -0.012F, 0.0F))
                .texOffs(0, 60).addBox(-4.0F, 15.0F, -4.0F, 4.0F, 3.0F, 8.0F, new CubeDeformation(0.0F, -0.012F, 0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition husk = stem.addOrReplaceChild("husk", CubeListBuilder.create(),
                PartPose.offset(0.0F, 3.0F, 0.0F));
        husk.addOrReplaceChild("leftHusk", CubeListBuilder.create()
                .texOffs(40, 8).addBox(0.0F, 0.0F, -2.0F, 2.0F, 3.0F, 4.0F, new CubeDeformation(-0.16F, -0.085F, -0.16F))
                .texOffs(40, 16).addBox(0.0F, 3.0F, -3.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(-0.16F, -0.085F, -0.16F))
                .texOffs(40, 26).addBox(0.0F, 6.0F, -5.0F, 5.0F, 3.0F, 10.0F, new CubeDeformation(-0.16F, -0.085F, -0.16F))
                .texOffs(40, 40).addBox(0.0F, 9.0F, -6.0F, 6.0F, 6.0F, 12.0F, new CubeDeformation(-0.16F, -0.085F, -0.16F))
                .texOffs(40, 60).addBox(0.0F, 15.0F, -4.0F, 4.0F, 3.0F, 8.0F, new CubeDeformation(-0.16F, -0.085F, -0.16F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.76794F));
        husk.addOrReplaceChild("rightHusk", CubeListBuilder.create().mirror()
                .texOffs(40, 8).addBox(-2.0F, 0.0F, -2.0F, 2.0F, 3.0F, 4.0F, new CubeDeformation(-0.16F, -0.085F, -0.16F))
                .texOffs(40, 16).addBox(-3.0F, 3.0F, -3.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(-0.16F, -0.085F, -0.16F))
                .texOffs(40, 26).addBox(-5.0F, 6.0F, -5.0F, 5.0F, 3.0F, 10.0F, new CubeDeformation(-0.16F, -0.085F, -0.16F))
                .texOffs(40, 40).addBox(-6.0F, 9.0F, -6.0F, 6.0F, 6.0F, 12.0F, new CubeDeformation(-0.16F, -0.085F, -0.16F))
                .texOffs(40, 60).addBox(-4.0F, 15.0F, -4.0F, 4.0F, 3.0F, 8.0F, new CubeDeformation(-0.16F, -0.085F, -0.16F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.76794F));
        PartDefinition beetle = stem.addOrReplaceChild("beetle", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-3.0F, -2.0F, 0.0F, 6.0F, 4.0F, 5.0F)
                .texOffs(80, 10).addBox(-2.5F, -1.6F, -1.88F, 5.0F, 3.0F, 2.0F)
                .texOffs(80, 16).addBox(-2.0F, -1.3F, -3.4F, 4.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.2618F, 0.0F, 0.0F));
        PartDefinition leftJaw = beetle.addOrReplaceChild("leftJaw", CubeListBuilder.create()
                .texOffs(80, 22).addBox(-0.5F, -0.5F, -1.93F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.11F, -0.13F, 0.0F)),
                PartPose.offsetAndRotation(1.48F, 0.0F, -2.85F, 0.20944F, 0.27925F, 0.0F));
        leftJaw.addOrReplaceChild("leftHook", CubeListBuilder.create()
                .texOffs(88, 22).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.18F, -0.21F, 0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -1.8F, -0.2618F, 0.45379F, 0.0F));
        PartDefinition leftFore = beetle.addOrReplaceChild("leftFore", CubeListBuilder.create()
                .texOffs(80, 28).addBox(0.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, -0.12F, -0.12F)),
                PartPose.offsetAndRotation(2.15F, 0.4F, -1.35F, 0.0F, 0.45379F, 0.50615F));
        leftFore.addOrReplaceChild("leftForeFoot", CubeListBuilder.create()
                .texOffs(88, 28).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.18F, -0.18F, 0.0F)),
                PartPose.offsetAndRotation(1.86F, 0.0F, 0.0F, -0.36652F, -0.45379F, 0.0F));
        PartDefinition leftMiddle = beetle.addOrReplaceChild("leftMiddle", CubeListBuilder.create()
                .texOffs(80, 28).addBox(0.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, -0.12F, -0.12F)),
                PartPose.offsetAndRotation(2.15F, 0.4F, 0.65F, 0.0F, 0.0F, 0.50615F));
        leftMiddle.addOrReplaceChild("leftMiddleFoot", CubeListBuilder.create()
                .texOffs(88, 28).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.18F, -0.18F, 0.0F)),
                PartPose.offsetAndRotation(1.86F, 0.0F, 0.0F, -0.36652F, -0.31416F, 0.0F));
        PartDefinition leftHind = beetle.addOrReplaceChild("leftHind", CubeListBuilder.create()
                .texOffs(80, 28).addBox(0.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, -0.12F, -0.12F)),
                PartPose.offsetAndRotation(2.15F, 0.4F, 3.0F, 0.0F, -0.40143F, 0.50615F));
        leftHind.addOrReplaceChild("leftHindFoot", CubeListBuilder.create()
                .texOffs(88, 28).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.18F, -0.18F, 0.0F)),
                PartPose.offsetAndRotation(1.86F, 0.0F, 0.0F, -0.36652F, 2.53073F, 0.0F));
        PartDefinition rightJaw = beetle.addOrReplaceChild("rightJaw", CubeListBuilder.create()
                .texOffs(80, 22).addBox(-0.5F, -0.5F, -1.93F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.11F, -0.13F, 0.0F)),
                PartPose.offsetAndRotation(-1.48F, 0.0F, -2.85F, 0.20944F, -0.27925F, 0.0F));
        rightJaw.addOrReplaceChild("rightHook", CubeListBuilder.create()
                .texOffs(88, 22).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.18F, -0.21F, 0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -1.8F, -0.2618F, -0.45379F, 0.0F));
        PartDefinition rightFore = beetle.addOrReplaceChild("rightFore", CubeListBuilder.create()
                .texOffs(80, 28).addBox(-2.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, -0.12F, -0.12F)),
                PartPose.offsetAndRotation(-2.15F, 0.4F, -1.35F, 0.0F, -0.45379F, -0.50615F));
        rightFore.addOrReplaceChild("rightForeFoot", CubeListBuilder.create()
                .texOffs(88, 28).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.18F, -0.18F, 0.0F)),
                PartPose.offsetAndRotation(-1.86F, 0.0F, 0.0F, -0.36652F, 0.45379F, 0.0F));
        PartDefinition rightMiddle = beetle.addOrReplaceChild("rightMiddle", CubeListBuilder.create()
                .texOffs(80, 28).addBox(-2.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, -0.12F, -0.12F)),
                PartPose.offsetAndRotation(-2.15F, 0.4F, 0.65F, 0.0F, 0.0F, -0.50615F));
        rightMiddle.addOrReplaceChild("rightMiddleFoot", CubeListBuilder.create()
                .texOffs(88, 28).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.18F, -0.18F, 0.0F)),
                PartPose.offsetAndRotation(-1.86F, 0.0F, 0.0F, -0.36652F, 0.31416F, 0.0F));
        PartDefinition rightHind = beetle.addOrReplaceChild("rightHind", CubeListBuilder.create()
                .texOffs(80, 28).addBox(-2.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, -0.12F, -0.12F)),
                PartPose.offsetAndRotation(-2.15F, 0.4F, 3.0F, 0.0F, 0.40143F, -0.50615F));
        rightHind.addOrReplaceChild("rightHindFoot", CubeListBuilder.create()
                .texOffs(88, 28).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.18F, -0.18F, 0.0F)),
                PartPose.offsetAndRotation(-1.86F, 0.0F, 0.0F, -0.36652F, -2.53073F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
