// Written by tools/sculpt.py from tools/creatures/malkuth_beasts.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It threw itself from trees, they said, like a javelin. */
public class ArrowSnakeModel extends EntityModel<LivingEntityRenderState> {
    public ArrowSnakeModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 22.6F, -24F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.3F, -1.1F, -3.6F, 3F, 2F, 4F)
                        .texOffs(10, 18).addBox(-0.9F, -0.8F, -5.6F, 2F, 1F, 2F)
                        .texOffs(18, 18).addBox(-1.5F, -1.3F, -2F, 3F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(14, 0).addBox(-1F, 0F, -4.6F, 2F, 1F, 5F),
                PartPose.offset(0F, 0.6F, -0.6F));
        head.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(56, 12).addBox(-0.4F, 0F, -2.6F, 1F, 1F, 3F),
                PartPose.offset(0F, 0.4F, -5F));
        PartDefinition s0 = body.addOrReplaceChild("s0",
                CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-1F, -1F, -0.3F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition s1 = s0.addOrReplaceChild("s1",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-1F, -1F, -0.3F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 3.6F));
        PartDefinition s2 = s1.addOrReplaceChild("s2",
                CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-1.2F, -1.2F, -0.3F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 3.6F));
        PartDefinition s3 = s2.addOrReplaceChild("s3",
                CubeListBuilder.create()
                        .texOffs(0, 6).addBox(-1.2F, -1.2F, -0.3F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 3.6F));
        PartDefinition s4 = s3.addOrReplaceChild("s4",
                CubeListBuilder.create()
                        .texOffs(12, 6).addBox(-1.2F, -1.2F, -0.3F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 3.6F));
        PartDefinition s5 = s4.addOrReplaceChild("s5",
                CubeListBuilder.create()
                        .texOffs(24, 6).addBox(-1.2F, -1.2F, -0.3F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 3.6F));
        PartDefinition s6 = s5.addOrReplaceChild("s6",
                CubeListBuilder.create()
                        .texOffs(36, 6).addBox(-1.2F, -1.2F, -0.3F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 3.6F));
        PartDefinition s7 = s6.addOrReplaceChild("s7",
                CubeListBuilder.create()
                        .texOffs(48, 6).addBox(-1.2F, -1.2F, -0.3F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 3.6F));
        PartDefinition s8 = s7.addOrReplaceChild("s8",
                CubeListBuilder.create()
                        .texOffs(0, 12).addBox(-1.08F, -1.08F, -0.3F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 3.6F));
        PartDefinition s9 = s8.addOrReplaceChild("s9",
                CubeListBuilder.create()
                        .texOffs(12, 12).addBox(-0.96F, -0.96F, -0.3F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 3.6F));
        PartDefinition s10 = s9.addOrReplaceChild("s10",
                CubeListBuilder.create()
                        .texOffs(24, 12).addBox(-0.84F, -0.84F, -0.3F, 2F, 2F, 4F),
                PartPose.offset(0F, 0F, 3.6F));
        PartDefinition s11 = s10.addOrReplaceChild("s11",
                CubeListBuilder.create()
                        .texOffs(36, 12).addBox(-0.72F, -0.72F, -0.3F, 1F, 1F, 4F),
                PartPose.offset(0F, 0F, 3.6F));
        PartDefinition s12 = s11.addOrReplaceChild("s12",
                CubeListBuilder.create()
                        .texOffs(46, 12).addBox(-0.6F, -0.6F, -0.3F, 1F, 1F, 4F),
                PartPose.offset(0F, 0F, 3.6F));
        s12.addOrReplaceChild("s13",
                CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-0.48F, -0.48F, -0.3F, 1F, 1F, 4F),
                PartPose.offset(0F, 0F, 3.6F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
