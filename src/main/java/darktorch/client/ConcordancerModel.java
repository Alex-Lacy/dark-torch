// Written by tools/sculpt.py from tools/creatures/upper_bosses.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** He has read you already. */
public class ConcordancerModel extends EntityModel<LivingEntityRenderState> {
    public ConcordancerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition robe = body.addOrReplaceChild("robe",
                CubeListBuilder.create()
                        .texOffs(54, 0).addBox(-6F, -2F, -4F, 12F, 14F, 9F)
                        .texOffs(0, 41).addBox(-7F, 8F, -5F, 14F, 12F, 11F)
                        .texOffs(0, 64).addBox(-8F, 16F, -6F, 16F, 4F, 13F)
                        .texOffs(68, 97).addBox(-6F, 18F, 6F, 12F, 2F, 7F),
                PartPose.offset(0F, -20F, 0F));
        PartDefinition chest = robe.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(16, 0).addBox(-6F, -16F, -3F, 12F, 17F, 7F)
                        .texOffs(12, 81).addBox(-8F, -17F, -3.5F, 16F, 7F, 8F)
                        .texOffs(96, 0).addBox(-2F, -10F, -4F, 4F, 20F, 1F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.34907F, 0F, 0F));
        PartDefinition neck = chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(0, 97).addBox(-2F, -6F, -2F, 4F, 8F, 4F),
                PartPose.offsetAndRotation(0F, -16F, 0F, 0.27925F, 0F, 0F));
        neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(66, 41).addBox(-4F, -10F, -5F, 8F, 10F, 8F)
                        .texOffs(16, 97).addBox(-4.5F, -11F, -4F, 9F, 4F, 8F)
                        .texOffs(0, 109).addBox(-1F, -5F, -7F, 2F, 4F, 2F)
                        .texOffs(108, 81).addBox(-3F, -1F, -5.5F, 6F, 11F, 2F),
                PartPose.offsetAndRotation(0F, -5F, -1F, -0.34907F, 0F, 0F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(106, 0).addBox(-2F, -2F, -2F, 4F, 15F, 4F)
                        .texOffs(58, 64).addBox(-3F, 4F, -3F, 6F, 10F, 7F),
                PartPose.offsetAndRotation(7.5F, -14F, 0F, -0.45379F, 0F, -0.13963F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(110, 64).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F)
                        .texOffs(60, 81).addBox(-3F, -1F, -2.5F, 6F, 9F, 6F),
                PartPose.offsetAndRotation(0F, 12F, 0F, -0.76794F, 0F, 0.10472F));
        PartDefinition handLeft = foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(8, 109).addBox(-2F, 0F, -1F, 4F, 4F, 2F)
                        .texOffs(40, 109).addBox(-2F, 4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(124, 81).addBox(-0.65F, 4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(124, 97).addBox(0.7F, 4F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(0F, 13F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(50, 41).addBox(-2F, -2F, -2F, 4F, 15F, 4F)
                        .texOffs(84, 64).addBox(-3F, 4F, -3F, 6F, 10F, 7F),
                PartPose.offsetAndRotation(-7.5F, -14F, 0F, -0.45379F, 0F, 0.13963F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(0, 81).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F)
                        .texOffs(84, 81).addBox(-3F, -1F, -2.5F, 6F, 9F, 6F),
                PartPose.offsetAndRotation(0F, 12F, 0F, -0.76794F, 0F, -0.10472F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(20, 109).addBox(-2F, 0F, -1F, 4F, 4F, 2F)
                        .texOffs(44, 109).addBox(-2F, 4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(32, 109).addBox(-0.65F, 4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(36, 109).addBox(0.7F, 4F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(0F, 13F, 0F));
        handLeft.addOrReplaceChild("glass",
                CubeListBuilder.create()
                        .texOffs(120, 41).addBox(-0.5F, -2F, -0.5F, 1F, 7F, 1F)
                        .texOffs(52, 109).addBox(-4F, -10F, -0.5F, 8F, 1F, 1F)
                        .texOffs(70, 109).addBox(-4F, -3F, -0.5F, 8F, 1F, 1F)
                        .texOffs(124, 41).addBox(-5F, -9F, -0.5F, 1F, 6F, 1F)
                        .texOffs(122, 64).addBox(4F, -9F, -0.5F, 1F, 6F, 1F)
                        .texOffs(106, 97).addBox(-4F, -9F, -0.2F, 8F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 3F, -1F, -1.0472F, 0F, 0F));
        handRight.addOrReplaceChild("quill",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.5F, -26F, -0.5F, 1F, 40F, 1F)
                        .texOffs(4, 0).addBox(-2.5F, -26F, 0F, 5F, 26F, 1F)
                        .texOffs(48, 109).addBox(-0.5F, 13F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 4F, -1F, -0.34907F, 0F, 0F));
        robe.addOrReplaceChild("book",
                CubeListBuilder.create()
                        .texOffs(98, 41).addBox(-1.5F, 0F, -4F, 3F, 10F, 8F)
                        .texOffs(122, 0).addBox(-1F, 0.5F, -4.5F, 2F, 9F, 1F),
                PartPose.offsetAndRotation(-7F, 0F, -2F, 0F, 0F, 0.13963F));
        chest.addOrReplaceChild("page",
                CubeListBuilder.create()
                        .texOffs(50, 97).addBox(-4F, -5F, 0F, 8F, 10F, 1F),
                PartPose.offset(0F, -4F, -8F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
