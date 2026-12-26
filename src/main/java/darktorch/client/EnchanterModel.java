// Written by tools/sculpt.py from tools/creatures/folk.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** He is no longer sure which parts were his. */
public class EnchanterModel extends EntityModel<LivingEntityRenderState> {
    public EnchanterModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition hips = body.addOrReplaceChild("hips",
                CubeListBuilder.create()
                        .texOffs(14, 18).addBox(-4F, -2F, -2.5F, 8F, 5F, 5F),
                PartPose.offset(0F, -17F, 0F));
        PartDefinition legLeft = hips.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(114, 0).addBox(-1.5F, 0F, -1.5F, 3F, 8F, 3F),
                PartPose.offset(2.5F, 2F, 0F));
        legLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(8, 29).addBox(-1.2F, 0F, -1.2F, 2F, 6F, 2F)
                        .texOffs(16, 29).addBox(-1.6F, 5F, -4F, 3F, 2F, 6F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition legRight = hips.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(40, 18).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F),
                PartPose.offset(-2.5F, 2F, 0F));
        legRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(34, 29).addBox(-1F, 0F, -1F, 2F, 6F, 2F)
                        .texOffs(102, 38).addBox(-1.6F, 1F, -1.6F, 3F, 1F, 3F)
                        .texOffs(16, 38).addBox(-2F, 6F, -2F, 4F, 2F, 4F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition trunk = hips.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, -12F, -3F, 9F, 12F, 6F)
                        .texOffs(30, 0).addBox(-5F, -12.4F, -3.4F, 5F, 9F, 7F)
                        .texOffs(40, 45).addBox(0.6F, -10F, -3.7F, 1F, 1F, 1F)
                        .texOffs(44, 45).addBox(0.6F, -7F, -3.7F, 1F, 1F, 1F)
                        .texOffs(48, 45).addBox(0.6F, -4F, -3.7F, 1F, 1F, 1F)
                        .texOffs(52, 45).addBox(0.6F, -1F, -3.7F, 1F, 1F, 1F),
                PartPose.offset(0F, -2F, 0F));
        trunk.addOrReplaceChild("tails",
                CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-4.5F, 0F, 0F, 4F, 11F, 1F)
                        .texOffs(52, 18).addBox(0.5F, 0F, 0F, 4F, 9F, 1F),
                PartPose.offsetAndRotation(0F, -0.5F, 2F, 0.17453F, 0F, 0F));
        PartDefinition ruff = trunk.addOrReplaceChild("ruff",
                CubeListBuilder.create()
                        .texOffs(62, 18).addBox(-5F, -1.6F, -4F, 10F, 2F, 8F),
                PartPose.offset(0F, -12F, 0F));
        PartDefinition head = ruff.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(54, 0).addBox(0F, -8F, -3F, 3F, 8F, 6F)
                        .texOffs(64, 38).addBox(-0.2F, -4.6F, -5.4F, 1F, 2F, 3F)
                        .texOffs(98, 18).addBox(0.4F, -8.5F, -1.2F, 3F, 5F, 5F)
                        .texOffs(108, 29).addBox(-3F, -2F, -2.6F, 3F, 2F, 5F),
                PartPose.offset(0F, -1F, 0F));
        head.addOrReplaceChild("half",
                CubeListBuilder.create()
                        .texOffs(72, 0).addBox(-3.4F, -8.4F, -3.3F, 3F, 8F, 6F)
                        .texOffs(32, 38).addBox(-3.7F, -9.2F, -2F, 3F, 1F, 5F)
                        .texOffs(114, 38).addBox(-2.4F, -12F, 0.2F, 1F, 3F, 1F)
                        .texOffs(56, 45).addBox(-3.6F, -11.6F, 0.3F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -2F, 0F, 0F, 0F, -0.087266F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(0, 45).addBox(-1.2F, 0F, -2.2F, 3F, 1F, 3F),
                PartPose.offset(0.8F, -1F, -1F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(42, 29).addBox(0F, -5F, -1F, 1F, 6F, 2F),
                PartPose.offsetAndRotation(3.2F, -4.5F, 0F, 0F, 0F, 0.59341F));
        trunk.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(118, 38).addBox(-1.1F, -1.6F, -0.9F, 2F, 3F, 1F)
                        .texOffs(24, 45).addBox(-0.5F, -0.9F, -1.1F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-2.6F, -7.4F, -3.2F, 0F, 0F, 0.24435F));
        PartDefinition armLeft = trunk.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(100, 0).addBox(-1F, -1.5F, -1.8F, 3F, 8F, 4F),
                PartPose.offset(5F, -10.5F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(0, 29).addBox(-1.2F, 0F, -1.2F, 2F, 7F, 2F)
                        .texOffs(72, 38).addBox(-1.6F, 0F, -1.6F, 3F, 2F, 3F),
                PartPose.offset(0.6F, 6.5F, 0F));
        PartDefinition handLeft = foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(12, 45).addBox(-1F, 0F, -1F, 2F, 2F, 2F)
                        .texOffs(84, 38).addBox(-1.4F, 1.6F, -0.6F, 1F, 4F, 1F)
                        .texOffs(124, 38).addBox(-0.4F, 1.6F, 0.2F, 1F, 3F, 1F)
                        .texOffs(88, 38).addBox(0.6F, 1.6F, -0.6F, 1F, 4F, 1F)
                        .texOffs(20, 45).addBox(1.6F, 1.6F, 0.2F, 1F, 3F, 1F),
                PartPose.offset(0F, 7F, 0F));
        handLeft.addOrReplaceChild("hat",
                CubeListBuilder.create()
                        .texOffs(48, 29).addBox(-3.5F, -0.6F, -3.5F, 7F, 1F, 7F)
                        .texOffs(0, 38).addBox(-2F, 0.4F, -2F, 4F, 3F, 4F)
                        .texOffs(124, 29).addBox(1.6F, 0F, 0F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0.2F, 5F, 0.2F, 0.13963F, 0F, -0.24435F));
        PartDefinition armRight = trunk.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-2.4F, -1.5F, -1.8F, 3F, 7F, 4F),
                PartPose.offset(-5F, -10.5F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(114, 18).addBox(-1.4F, 0F, -1.4F, 3F, 7F, 3F)
                        .texOffs(48, 38).addBox(-1.8F, 5F, -1.8F, 4F, 2F, 4F),
                PartPose.offset(-0.6F, 5.5F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(92, 38).addBox(-1.4F, 0F, -1F, 3F, 3F, 2F)
                        .texOffs(28, 45).addBox(-1.4F, 2.6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(32, 45).addBox(-0.4F, 2.6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(36, 45).addBox(0.6F, 2.6F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, 7F, 0F));
        handLeft.addOrReplaceChild("one",
                CubeListBuilder.create()
                        .texOffs(76, 29).addBox(-2F, -2F, -2F, 4F, 4F, 4F),
                PartPose.offset(0F, 6F, 0F));
        handRight.addOrReplaceChild("two",
                CubeListBuilder.create()
                        .texOffs(92, 29).addBox(-2F, -2F, -2F, 4F, 4F, 4F),
                PartPose.offset(0F, 5F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
