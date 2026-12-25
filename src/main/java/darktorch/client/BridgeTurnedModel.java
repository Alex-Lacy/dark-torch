// Written by tools/sculpt.py from tools/creatures/separator.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Its back is to you, and it's the same all the way round. */
public class BridgeTurnedModel extends EntityModel<LivingEntityRenderState> {
    public BridgeTurnedModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(42, 25).addBox(-4.4F, -2F, -2.8F, 9F, 9F, 6F)
                        .texOffs(52, 56).addBox(-4.8F, -1.4F, -3.2F, 10F, 2F, 6F),
                PartPose.offset(0F, 4F, 0F));
        body.addOrReplaceChild("front",
                CubeListBuilder.create()
                        .texOffs(50, 0).addBox(-5F, 0F, -1.2F, 10F, 19F, 2F)
                        .texOffs(98, 0).addBox(-1.5F, 0F, -1.9F, 3F, 17F, 1F),
                PartPose.offset(0F, 0.5F, -2.6F));
        body.addOrReplaceChild("back",
                CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-5F, 0F, -0.8F, 10F, 19F, 2F)
                        .texOffs(104, 25).addBox(-4F, 8F, 0.6F, 8F, 11F, 2F),
                PartPose.offset(0F, 0.5F, 2.6F));
        body.addOrReplaceChild("gore_left",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.6F, 0F, -3F, 2F, 19F, 6F),
                PartPose.offset(3.8F, 0.5F, 0F));
        body.addOrReplaceChild("gore_right",
                CubeListBuilder.create()
                        .texOffs(16, 0).addBox(-1.4F, 0F, -3F, 2F, 19F, 6F),
                PartPose.offset(-3.8F, 0.5F, 0F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(16, 25).addBox(-4F, -11.4F, -2.7F, 8F, 12F, 5F)
                        .texOffs(60, 43).addBox(-1.5F, -11F, -3.3F, 3F, 11F, 1F),
                PartPose.offset(0F, -1.6F, 0F));
        chest.addOrReplaceChild("mantle",
                CubeListBuilder.create()
                        .texOffs(0, 56).addBox(-6F, -1.4F, -3.6F, 12F, 3F, 7F)
                        .texOffs(68, 43).addBox(-6.6F, 1.4F, -4F, 13F, 4F, 8F),
                PartPose.offset(0F, -11F, 0F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(112, 56).addBox(-1.4F, -2F, -1.4F, 3F, 3F, 3F)
                        .texOffs(0, 43).addBox(-2.9F, -8.6F, -3F, 6F, 7F, 6F),
                PartPose.offset(0F, -12F, 0F));
        PartDefinition veil = head.addOrReplaceChild("veil",
                CubeListBuilder.create()
                        .texOffs(84, 56).addBox(-3.6F, -0.9F, -3.6F, 7F, 1F, 7F)
                        .texOffs(106, 0).addBox(-4F, 0F, -3.8F, 1F, 11F, 7F)
                        .texOffs(0, 25).addBox(3F, 0F, -3.8F, 1F, 11F, 7F)
                        .texOffs(20, 66).addBox(-3.4F, 0F, -4.1F, 7F, 2F, 1F),
                PartPose.offset(0F, -8.6F, 0F));
        veil.addOrReplaceChild("fall",
                CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-3.9F, -0.4F, -0.5F, 8F, 21F, 1F),
                PartPose.offset(0F, 0F, 3.4F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(72, 25).addBox(-1.8F, -1.2F, -2F, 4F, 10F, 4F),
                PartPose.offset(5F, -10F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(88, 25).addBox(-2.2F, -1.2F, -2F, 4F, 10F, 4F),
                PartPose.offset(-5F, -10F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(24, 43).addBox(-2F, -1.2F, -2.3F, 4F, 8F, 5F)
                        .texOffs(110, 43).addBox(-1.8F, 5.8F, -0.6F, 4F, 7F, 3F),
                PartPose.offset(0F, 8.6F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(42, 43).addBox(-2F, -1.2F, -2.3F, 4F, 8F, 5F)
                        .texOffs(38, 56).addBox(-2.2F, 5.8F, -0.6F, 4F, 7F, 3F),
                PartPose.offset(0F, 8.6F, 0F));
        foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(0, 66).addBox(-0.9F, -0.8F, -1.4F, 2F, 3F, 3F)
                        .texOffs(122, 0).addBox(-0.8F, 1.8F, -1.4F, 1F, 3F, 1F)
                        .texOffs(124, 25).addBox(-0.8F, 1.8F, -0.2F, 1F, 3F, 1F)
                        .texOffs(36, 66).addBox(-0.8F, 1.8F, 1F, 1F, 2F, 1F),
                PartPose.offset(0F, 7.4F, 0F));
        foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(10, 66).addBox(-1.1F, -0.8F, -1.4F, 2F, 3F, 3F)
                        .texOffs(124, 43).addBox(-0.2F, 1.8F, -1.4F, 1F, 3F, 1F)
                        .texOffs(124, 56).addBox(-0.2F, 1.8F, -0.2F, 1F, 3F, 1F)
                        .texOffs(40, 66).addBox(-0.2F, 1.8F, 1F, 1F, 2F, 1F),
                PartPose.offset(0F, 7.4F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
