package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class CentipedeArmModel extends EntityModel<LivingEntityRenderState> {
    public CentipedeArmModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition shoulder = root.addOrReplaceChild("shoulder", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-2F, -2.5F, -3F, 14F, 6F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition elbow = shoulder.addOrReplaceChild("elbow", CubeListBuilder.create()
                .texOffs(204, 0).addBox(-0.5F, -2.5F, -2.5F, 8F, 5F, 5F)
                .texOffs(234, 0).addBox(7F, -2F, -2F, 5F, 4F, 4F),
                PartPose.offsetAndRotation(11F, 0F, 0F, 0F, 0F, 0.20944F));
        PartDefinition wrist = elbow.addOrReplaceChild("wrist", CubeListBuilder.create()
                .texOffs(180, 0).addBox(0F, -2F, -3F, 6F, 4F, 6F)
                .texOffs(122, 0).addBox(2F, -1.5F, -4F, 5F, 3F, 8F),
                PartPose.offsetAndRotation(11F, 0F, 0F, 0F, 0F, -0.20944F));
        PartDefinition index = wrist.addOrReplaceChild("index", CubeListBuilder.create()
                .texOffs(242, 8).addBox(-0.8F, -1F, -0.9F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(6F, 1F, -3.225F, 0F, 0F, 0.139626F));
        index.addOrReplaceChild("index_tip", CubeListBuilder.create()
                .texOffs(148, 10).addBox(-1F, -0.5F, -0.95F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 2.7F, 0F, 0F, 0F, 1.3439F));
        PartDefinition middle = wrist.addOrReplaceChild("middle", CubeListBuilder.create()
                .texOffs(242, 8).addBox(-0.8F, -1F, -0.9F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(6F, 1F, -1.075F, 0F, 0F, 0.139626F));
        middle.addOrReplaceChild("middle_tip", CubeListBuilder.create()
                .texOffs(242, 8).addBox(-1F, -0.5F, -0.95F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 2.7F, 0F, 0F, 0F, 1.3439F));
        PartDefinition ring = wrist.addOrReplaceChild("ring", CubeListBuilder.create()
                .texOffs(242, 8).addBox(-0.8F, -1F, -0.9F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(6F, 1F, 1.075F, 0F, 0F, 0.139626F));
        ring.addOrReplaceChild("ring_tip", CubeListBuilder.create()
                .texOffs(242, 8).addBox(-1F, -0.5F, -0.95F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 2.7F, 0F, 0F, 0F, 1.3439F));
        PartDefinition little = wrist.addOrReplaceChild("little", CubeListBuilder.create()
                .texOffs(148, 10).addBox(-0.8F, -1F, -0.9F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(6F, 1F, 3.225F, 0F, 0F, 0.139626F));
        little.addOrReplaceChild("little_tip", CubeListBuilder.create()
                .texOffs(148, 10).addBox(-1F, -0.5F, -0.95F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 1.9F, 0F, 0F, 0F, 1.3439F));
        PartDefinition thumb = wrist.addOrReplaceChild("thumb", CubeListBuilder.create()
                .texOffs(230, 8).addBox(-1F, 0F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(1F, 0F, -3F, 0.20944F, 0F, -0.20944F));
        thumb.addOrReplaceChild("thumb_tip", CubeListBuilder.create()
                .texOffs(242, 8).addBox(-1F, -1F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0.5F, 3F, 0F, 0F, 0F, -0.959931F));
        PartDefinition lamp = wrist.addOrReplaceChild("lamp", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-0.5F, -0.5F, -5F, 1F, 1F, 10F)
                .texOffs(252, 0).addBox(-0.5F, 0.5F, -5F, 1F, 4F, 1F)
                .texOffs(252, 0).addBox(-0.5F, 0.5F, 4F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(3.5F, 2.7F, 0F, 0F, 0F, 0F));
        lamp.addOrReplaceChild("lantern", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-4F, 0F, -5F, 8F, 2F, 10F)
                .texOffs(0, 0).addBox(-3F, 2F, -3F, 6F, 6F, 6F)
                .texOffs(148, 0).addBox(-4F, 8F, -4F, 8F, 2F, 8F)
                .texOffs(230, 0).addBox(-3.5F, 1.5F, -3.5F, 1F, 7F, 1F)
                .texOffs(230, 0).addBox(-3.5F, 1.5F, 2.5F, 1F, 7F, 1F)
                .texOffs(230, 0).addBox(2.5F, 1.5F, -3.5F, 1F, 7F, 1F)
                .texOffs(230, 0).addBox(2.5F, 1.5F, 2.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 4.5F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
