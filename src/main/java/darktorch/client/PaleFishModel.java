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

/** Skin where the eye would be. */
public class PaleFishModel extends EntityModel<LivingEntityRenderState> {
    public PaleFishModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 20F, 0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(16, 0).addBox(-1.5F, -2.5F, -4F, 3F, 5F, 6F)
                        .texOffs(44, 15).addBox(-1F, -1.5F, -6F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition back = trunk.addOrReplaceChild("back_",
                CubeListBuilder.create()
                        .texOffs(50, 0).addBox(-1F, -2F, 0F, 2F, 4F, 5F),
                PartPose.offset(0F, 0F, 2F));
        back.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(0F, -4F, 0F, 1F, 8F, 7F),
                PartPose.offset(0F, 0F, 5F));
        trunk.addOrReplaceChild("sail",
                CubeListBuilder.create()
                        .texOffs(34, 0).addBox(0F, -4F, 0F, 1F, 4F, 7F),
                PartPose.offset(0F, -2.5F, -2F));
        trunk.addOrReplaceChild("fin_left",
                CubeListBuilder.create()
                        .texOffs(0, 15).addBox(0F, 0F, 0F, 6F, 1F, 5F),
                PartPose.offsetAndRotation(1.5F, 1F, -2F, 0F, 0F, 0.41888F));
        trunk.addOrReplaceChild("fin_right",
                CubeListBuilder.create()
                        .texOffs(22, 15).addBox(-6F, 0F, 0F, 6F, 1F, 5F),
                PartPose.offsetAndRotation(-1.5F, 1F, -2F, 0F, 0F, -0.41888F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
