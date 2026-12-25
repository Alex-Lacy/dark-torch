// Written by tools/sculpt.py from tools/creatures/beasts.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Two steady points on a pale bough. */
public class GreyOwlModel extends EntityModel<LivingEntityRenderState> {
    public GreyOwlModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4F, -10F, -3F, 8F, 10F, 7F)
                        .texOffs(0, 17).addBox(-3F, -9F, -4F, 6F, 8F, 2F)
                        .texOffs(40, 27).addBox(-3F, -1F, -2F, 6F, 2F, 5F),
                PartPose.offset(0F, -2F, 0F));
        trunk.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(30, 0).addBox(-4.5F, -7F, -4F, 9F, 7F, 8F)
                        .texOffs(38, 37).addBox(-4F, -6.5F, -4.6F, 8F, 6F, 1F)
                        .texOffs(56, 17).addBox(-0.5F, -4F, -5.6F, 1F, 2F, 2F),
                PartPose.offset(0F, -9F, 0F));
        PartDefinition wingLeft = trunk.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(16, 17).addBox(0F, -0.5F, -3F, 11F, 1F, 9F)
                        .texOffs(0, 55).addBox(0F, -1F, -4F, 11F, 2F, 2F),
                PartPose.offset(4F, -8F, 0F));
        wingLeft.addOrReplaceChild("tip_left",
                CubeListBuilder.create()
                        .texOffs(0, 37).addBox(0F, -0.5F, -3F, 11F, 1F, 8F),
                PartPose.offset(11F, 0F, 0F));
        trunk.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(56, 37).addBox(-1F, 0F, -1F, 2F, 1F, 2F)
                        .texOffs(26, 55).addBox(-1.5F, 1F, -2F, 3F, 1F, 3F),
                PartPose.offset(2F, 1F, 0F));
        PartDefinition wingRight = trunk.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(0, 27).addBox(-11F, -0.5F, -3F, 11F, 1F, 9F)
                        .texOffs(38, 55).addBox(-11F, -1F, -4F, 11F, 2F, 2F),
                PartPose.offset(-4F, -8F, 0F));
        wingRight.addOrReplaceChild("tip_right",
                CubeListBuilder.create()
                        .texOffs(0, 46).addBox(-11F, -0.5F, -3F, 11F, 1F, 8F),
                PartPose.offset(-11F, 0F, 0F));
        trunk.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(12, 59).addBox(-1F, 0F, -1F, 2F, 1F, 2F)
                        .texOffs(0, 59).addBox(-1.5F, 1F, -2F, 3F, 1F, 3F),
                PartPose.offset(-2F, 1F, 0F));
        trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(38, 46).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 6F),
                PartPose.offsetAndRotation(0F, -1F, 4F, -1.0472F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
