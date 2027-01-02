package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GevurahBlazeModel extends EntityModel<LivingEntityRenderState> {
    public GevurahBlazeModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(46, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                .texOffs(0, 15).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offset(0.0F, 5.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 7.0F, 8.0F)
                .texOffs(84, 0).addBox(-3.0F, 2.0F, -3.5F, 6.0F, 2.0F, 7.0F)
                .texOffs(16, 15).addBox(-1.0F, -6.0F, -2.0F, 2.0F, 2.0F, 5.0F),
                PartPose.offset(0.0F, -6.0F, 0.0F));

        PartDefinition arc = body.addOrReplaceChild("arc", CubeListBuilder.create(),
                PartPose.offset(0.0F, 2.0F, -2.0F));

        arc.addOrReplaceChild("blade", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-2.5F, 1.0F, -1.0F, 5.0F, 10.0F, 2.0F)
                .texOffs(42, 15).addBox(-1.5F, 11.0F, -1.0F, 3.0F, 3.0F, 2.0F)
                .texOffs(112, 15).addBox(-0.5F, 14.0F, -0.5F, 1.0F, 2.0F, 1.0F)
                .texOffs(52, 15).addBox(-4.0F, -1.0F, -1.5F, 8.0F, 2.0F, 3.0F)
                .texOffs(86, 15).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("leftProng", CubeListBuilder.create()
                .texOffs(110, 0).addBox(-1.0F, -5.0F, -1.5F, 2.0F, 5.0F, 3.0F)
                .texOffs(94, 15).addBox(-1.0F, -6.0F, -1.5F, 2.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(2.8F, -3.0F, 1.0F, -0.24435F, 0.0F, 0.24435F));

        body.addOrReplaceChild("leftFan", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 7.0F, 4.0F)
                .texOffs(94, 15).addBox(-1.0F, -1.0F, -1.5F, 2.0F, 1.0F, 3.0F)
                .texOffs(74, 15).addBox(-1.5F, 7.0F, -1.5F, 3.0F, 2.0F, 3.0F)
                .texOffs(30, 15).addBox(-1.0F, 9.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(6.4F, -3.0F, 1.0F, 0.13963F, 0.0F, -0.33161F));

        body.addOrReplaceChild("leftSpark", CubeListBuilder.create()
                .texOffs(104, 15).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(38, 15).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(10.0F, -3.0F, 4.5F, 0.0F, 0.0F, 0.20944F));

        head.addOrReplaceChild("rightProng", CubeListBuilder.create()
                .texOffs(110, 0).addBox(-1.0F, -5.0F, -1.5F, 2.0F, 5.0F, 3.0F)
                .texOffs(94, 15).addBox(-1.0F, -6.0F, -1.5F, 2.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(-2.8F, -3.0F, 1.0F, -0.24435F, 0.0F, -0.24435F));

        body.addOrReplaceChild("rightFan", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 7.0F, 4.0F)
                .texOffs(94, 15).addBox(-1.0F, -1.0F, -1.5F, 2.0F, 1.0F, 3.0F)
                .texOffs(74, 15).addBox(-1.5F, 7.0F, -1.5F, 3.0F, 2.0F, 3.0F)
                .texOffs(30, 15).addBox(-1.0F, 9.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-6.4F, -3.0F, 1.0F, 0.13963F, 0.0F, 0.33161F));

        body.addOrReplaceChild("rightSpark", CubeListBuilder.create()
                .texOffs(104, 15).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(38, 15).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-10.0F, -3.0F, 4.5F, 0.0F, 0.0F, -0.20944F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
