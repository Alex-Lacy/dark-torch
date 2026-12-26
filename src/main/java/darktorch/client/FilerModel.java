// Written by tools/sculpt.py from tools/creatures/archive.py. Change that, not this.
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

/** Clay the size of an inkwell, with a paper tag for a face. You were untidy. */
public class FilerModel extends EntityModel<LivingEntityRenderState> {
    public FilerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        body.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(48, 10).addBox(-1F, 0F, -1F, 2F, 3F, 2F)
                        .texOffs(24, 17).addBox(-1F, 2F, -2F, 2F, 1F, 3F),
                PartPose.offset(1.6F, -3F, 0F));
        body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(56, 10).addBox(-1F, 0F, -1F, 2F, 3F, 2F)
                        .texOffs(34, 17).addBox(-1F, 2F, -2F, 2F, 1F, 3F),
                PartPose.offset(-1.6F, -3F, 0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(22, 0).addBox(-3F, -4F, -2F, 6F, 5F, 4F)
                        .texOffs(42, 0).addBox(-2.5F, -1.5F, -2.5F, 5F, 2F, 5F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition head = trunk.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3F, -5F, -2.5F, 6F, 5F, 5F)
                        .texOffs(0, 17).addBox(-2F, -6F, -2F, 4F, 1F, 4F),
                PartPose.offset(0F, -4F, 0F));
        PartDefinition tag = head.addOrReplaceChild("tag",
                CubeListBuilder.create()
                        .texOffs(0, 10).addBox(-2.5F, 0F, -0.5F, 5F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -5.6F, -2.6F, -0.087266F, 0F, 0F));
        head.addOrReplaceChild("string",
                CubeListBuilder.create()
                        .texOffs(12, 10).addBox(-3F, -0.5F, -2.8F, 6F, 1F, 6F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -5F, 0F));
        tag.addOrReplaceChild("knot",
                CubeListBuilder.create()
                        .texOffs(60, 17).addBox(-0.5F, -1.6F, -0.3F, 1F, 2F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offset(0F, 0.5F, -0.5F));
        head.addOrReplaceChild("pencil",
                CubeListBuilder.create()
                        .texOffs(36, 10).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(3.2F, -3.4F, 0F, -0.24435F, 0.10472F, 0F));
        PartDefinition armLeft = trunk.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(16, 17).addBox(-0.5F, -0.5F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(3.4F, -3.4F, 0F, -0.17453F, 0F, -0.24435F));
        armLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(44, 17).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 3.2F, 0F));
        PartDefinition armRight = trunk.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(20, 17).addBox(-0.5F, -0.5F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(-3.4F, -3.4F, 0F, -0.17453F, 0F, 0.24435F));
        armRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(52, 17).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 3.2F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
