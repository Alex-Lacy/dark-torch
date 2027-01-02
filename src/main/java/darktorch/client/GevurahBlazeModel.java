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

/** Its rods have been forged into one sword. */
public class GevurahBlazeModel extends EntityModel<LivingEntityRenderState> {
    public GevurahBlazeModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, -4F, 0F));
        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(14, 0).addBox(-4F, -4F, -4F, 8F, 8F, 8F)
                        .texOffs(0, 18).addBox(-4.5F, -4.5F, -4.5F, 9F, 3F, 9F)
                        .texOffs(10, 30).addBox(-2F, -6F, -2F, 4F, 2F, 4F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition sword = body.addOrReplaceChild("sword",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition turned = sword.addOrReplaceChild("turned",
                CubeListBuilder.create()
                        .texOffs(26, 30).addBox(-1.5F, 4F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, 0F, 0F));
        turned.addOrReplaceChild("guard",
                CubeListBuilder.create()
                        .texOffs(0, 37).addBox(-7F, -1F, -1.5F, 14F, 2F, 3F)
                        .texOffs(52, 18).addBox(-8F, 0F, -1.5F, 2F, 4F, 3F)
                        .texOffs(0, 30).addBox(6F, 0F, -1.5F, 2F, 4F, 3F),
                PartPose.offset(0F, 7F, 0F));
        turned.addOrReplaceChild("blade",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.5F, 0F, -1F, 5F, 16F, 2F)
                        .texOffs(38, 30).addBox(-1.5F, 16F, -1F, 3F, 3F, 2F)
                        .texOffs(48, 30).addBox(-0.5F, 19F, -1F, 1F, 2F, 2F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition ring = body.addOrReplaceChild("ring",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        ring.addOrReplaceChild("rod0",
                CubeListBuilder.create()
                        .texOffs(46, 0).addBox(-1F, -3F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(5.65685F, -6F, 5.65685F, -0.098731F, 0F, 0.098731F));
        ring.addOrReplaceChild("rod1",
                CubeListBuilder.create()
                        .texOffs(54, 0).addBox(-1F, -3F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(5.65685F, -7.5F, -5.65685F, 0.098731F, 0F, 0.098731F));
        ring.addOrReplaceChild("rod2",
                CubeListBuilder.create()
                        .texOffs(36, 18).addBox(-1F, -3F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(-5.65685F, -6F, -5.65685F, 0.098731F, 0F, -0.098731F));
        ring.addOrReplaceChild("rod3",
                CubeListBuilder.create()
                        .texOffs(44, 18).addBox(-1F, -3F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(-5.65685F, -7.5F, 5.65685F, -0.098731F, 0F, -0.098731F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
