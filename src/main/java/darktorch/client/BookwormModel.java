// Written by tools/sculpt.py from tools/creatures/archive.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It has eaten very good books. */
public class BookwormModel extends EntityModel<LivingEntityRenderState> {
    public BookwormModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition s3 = body.addOrReplaceChild("s3",
                CubeListBuilder.create()
                        .texOffs(16, 0).addBox(-3F, -3F, -2F, 6F, 6F, 4F)
                        .texOffs(0, 0).addBox(-2F, -3.5F, -2F, 4F, 7F, 4F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition s2 = s3.addOrReplaceChild("s2",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-3F, -3F, -4F, 6F, 6F, 4F)
                        .texOffs(0, 21).addBox(-3.5F, -2F, -4F, 7F, 4F, 4F),
                PartPose.offset(0F, 0F, -2F));
        PartDefinition s1 = s2.addOrReplaceChild("s1",
                CubeListBuilder.create()
                        .texOffs(0, 11).addBox(-2.5F, -2.8F, -4F, 5F, 6F, 4F)
                        .texOffs(14, 29).addBox(-2F, -3.2F, -3F, 4F, 1F, 2F),
                PartPose.offset(0F, 0.2F, -4F));
        PartDefinition head = s1.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(22, 21).addBox(-2.5F, -2.6F, -3F, 5F, 5F, 3F)
                        .texOffs(56, 0).addBox(-1.2F, 0.5F, -3.6F, 2F, 2F, 1F),
                PartPose.offset(0F, 0.4F, -4F));
        head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(60, 21).addBox(-0.6F, -0.6F, -0.4F, 1F, 1F, 1F)
                        .texOffs(50, 29).addBox(-0.2F, -0.2F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(1.4F, -0.8F, -3F));
        head.addOrReplaceChild("jaw_left",
                CubeListBuilder.create()
                        .texOffs(56, 11).addBox(-0.5F, -0.5F, -2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(1.4F, 1.4F, -3.6F, 0F, 0.24435F, 0F));
        head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(54, 29).addBox(-0.6F, -0.6F, -0.4F, 1F, 1F, 1F)
                        .texOffs(58, 29).addBox(-0.4F, -0.2F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-1.4F, -0.8F, -3F));
        head.addOrReplaceChild("jaw_right",
                CubeListBuilder.create()
                        .texOffs(26, 29).addBox(-0.5F, -0.5F, -2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-1.4F, 1.4F, -3.6F, 0F, -0.24435F, 0F));
        PartDefinition s4 = s3.addOrReplaceChild("s4",
                CubeListBuilder.create()
                        .texOffs(18, 11).addBox(-3F, -3F, 0F, 6F, 6F, 4F)
                        .texOffs(38, 21).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F),
                PartPose.offset(0F, 0F, 2F));
        PartDefinition s5 = s4.addOrReplaceChild("s5",
                CubeListBuilder.create()
                        .texOffs(38, 11).addBox(-2.5F, -2.8F, 0F, 5F, 6F, 4F)
                        .texOffs(32, 29).addBox(-2F, -3.2F, 1F, 4F, 1F, 2F),
                PartPose.offset(0F, 0.2F, 4F));
        s5.addOrReplaceChild("s6",
                CubeListBuilder.create()
                        .texOffs(0, 29).addBox(-2F, -2F, 0F, 4F, 4F, 3F)
                        .texOffs(44, 29).addBox(-1F, -0.8F, 3F, 2F, 2F, 1F),
                PartPose.offset(0F, 0.5F, 4F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
