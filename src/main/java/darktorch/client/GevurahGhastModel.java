// Written by tools/sculpt.py from tools/creatures/burners.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A chimney that came loose and went up. */
public class GevurahGhastModel extends EntityModel<LivingEntityRenderState> {
    public GevurahGhastModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 13F, 0F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8F, -2F, -8F, 16F, 10F, 16F)
                        .texOffs(64, 0).addBox(-6F, -8F, -6F, 12F, 6F, 12F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition chimney = head.addOrReplaceChild("chimney",
                CubeListBuilder.create()
                        .texOffs(16, 37).addBox(-4F, -5F, -4F, 8F, 5F, 2F)
                        .texOffs(36, 37).addBox(-4F, -5F, 2F, 8F, 5F, 2F)
                        .texOffs(72, 26).addBox(-4F, -5F, -2F, 2F, 5F, 4F)
                        .texOffs(84, 26).addBox(2F, -5F, -2F, 2F, 5F, 4F)
                        .texOffs(56, 37).addBox(-2F, -3F, -2F, 4F, 3F, 4F),
                PartPose.offset(0F, -8F, 0F));
        chimney.addOrReplaceChild("lid",
                CubeListBuilder.create()
                        .texOffs(0, 26).addBox(-4.5F, -2F, -7.5F, 9F, 2F, 9F)
                        .texOffs(40, 45).addBox(-1.5F, -3F, -4.5F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, -5F, 3F, 0.12217F, 0F, 0F));
        chimney.addOrReplaceChild("puff0",
                CubeListBuilder.create()
                        .texOffs(80, 37).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -2F, 0F));
        chimney.addOrReplaceChild("puff1",
                CubeListBuilder.create()
                        .texOffs(92, 37).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -2F, 0F));
        chimney.addOrReplaceChild("puff2",
                CubeListBuilder.create()
                        .texOffs(104, 37).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -2F, 0F));
        head.addOrReplaceChild("eyes",
                CubeListBuilder.create()
                        .texOffs(52, 45).addBox(-6.5F, -1F, -0.3F, 4F, 3F, 1F)
                        .texOffs(62, 45).addBox(2.5F, -1F, -0.3F, 4F, 3F, 1F),
                PartPose.offset(0F, 0F, -8F));
        head.addOrReplaceChild("mouth",
                CubeListBuilder.create()
                        .texOffs(16, 45).addBox(-2.5F, -2F, -0.4F, 5F, 4F, 1F),
                PartPose.offset(0F, 5F, -8F));
        PartDefinition root0 = body.addOrReplaceChild("root0",
                CubeListBuilder.create()
                        .texOffs(116, 37).addBox(-1F, -1F, -1F, 2F, 4F, 2F),
                PartPose.offset(-5.5F, 8F, -5F));
        root0.addOrReplaceChild("tip0",
                CubeListBuilder.create()
                        .texOffs(28, 45).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                PartPose.offset(0F, 3F, 0F));
        PartDefinition root1 = body.addOrReplaceChild("root1",
                CubeListBuilder.create()
                        .texOffs(96, 26).addBox(-1F, -1F, -1F, 2F, 6F, 2F),
                PartPose.offset(-1F, 8F, -6F));
        root1.addOrReplaceChild("tip1",
                CubeListBuilder.create()
                        .texOffs(124, 26).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                PartPose.offset(0F, 5F, 0F));
        PartDefinition root2 = body.addOrReplaceChild("root2",
                CubeListBuilder.create()
                        .texOffs(104, 26).addBox(-1.5F, -1F, -1.5F, 3F, 5F, 3F),
                PartPose.offset(5F, 8F, -5.5F));
        root2.addOrReplaceChild("tip2",
                CubeListBuilder.create()
                        .texOffs(0, 45).addBox(-1F, 0F, -1F, 2F, 4F, 2F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition root3 = body.addOrReplaceChild("root3",
                CubeListBuilder.create()
                        .texOffs(60, 26).addBox(-1.5F, -1F, -1.5F, 3F, 7F, 3F),
                PartPose.offset(-6F, 8F, 1F));
        root3.addOrReplaceChild("tip3",
                CubeListBuilder.create()
                        .texOffs(116, 26).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition root4 = body.addOrReplaceChild("root4",
                CubeListBuilder.create()
                        .texOffs(112, 0).addBox(-2F, -1F, -2F, 4F, 9F, 4F),
                PartPose.offset(0F, 8F, 0F));
        root4.addOrReplaceChild("tip4",
                CubeListBuilder.create()
                        .texOffs(36, 26).addBox(-1.5F, 0F, -1.5F, 3F, 8F, 3F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition root5 = body.addOrReplaceChild("root5",
                CubeListBuilder.create()
                        .texOffs(8, 45).addBox(-1F, -1F, -1F, 2F, 4F, 2F),
                PartPose.offset(6F, 8F, 0.5F));
        root5.addOrReplaceChild("tip5",
                CubeListBuilder.create()
                        .texOffs(32, 45).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                PartPose.offset(0F, 3F, 0F));
        PartDefinition root6 = body.addOrReplaceChild("root6",
                CubeListBuilder.create()
                        .texOffs(72, 37).addBox(-1F, -1F, -1F, 2F, 5F, 2F),
                PartPose.offset(-4F, 8F, 6F));
        root6.addOrReplaceChild("tip6",
                CubeListBuilder.create()
                        .texOffs(36, 45).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition root7 = body.addOrReplaceChild("root7",
                CubeListBuilder.create()
                        .texOffs(48, 26).addBox(-1.5F, -1F, -1.5F, 3F, 8F, 3F),
                PartPose.offset(1F, 8F, 6F));
        root7.addOrReplaceChild("tip7",
                CubeListBuilder.create()
                        .texOffs(0, 37).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition root8 = body.addOrReplaceChild("root8",
                CubeListBuilder.create()
                        .texOffs(8, 37).addBox(-1F, -1F, -1F, 2F, 6F, 2F),
                PartPose.offset(5.5F, 8F, 5.5F));
        root8.addOrReplaceChild("tip8",
                CubeListBuilder.create()
                        .texOffs(124, 37).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(0F, 5F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
