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

/** Clay over a frame of shelves, with the word for truth on its brow. */
public class ShelverModel extends EntityModel<LivingEntityRenderState> {
    public ShelverModel(ModelPart root) {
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
                        .texOffs(200, 0).addBox(-4F, 0F, -4.5F, 8F, 12F, 9F)
                        .texOffs(210, 51).addBox(-4.5F, 9F, -6.5F, 9F, 3F, 12F)
                        .texOffs(94, 88).addBox(-3F, -2F, -3.5F, 6F, 3F, 7F),
                PartPose.offset(6.5F, -12F, 1F));
        body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(160, 29).addBox(-4F, 0F, -4.5F, 8F, 12F, 9F)
                        .texOffs(170, 71).addBox(-4.5F, 9F, -6.5F, 9F, 3F, 12F)
                        .texOffs(120, 88).addBox(-3F, -2F, -3.5F, 6F, 3F, 7F),
                PartPose.offset(-6.5F, -12F, 1F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(0, 51).addBox(-12F, -7F, -6F, 24F, 7F, 13F)
                        .texOffs(36, 88).addBox(-9F, -1F, -5F, 18F, 2F, 11F)
                        .texOffs(0, 0).addBox(-12F, -23F, -6F, 5F, 16F, 13F)
                        .texOffs(36, 0).addBox(7F, -23F, -6F, 5F, 16F, 13F)
                        .texOffs(194, 29).addBox(-7F, -23F, 1F, 14F, 16F, 5F)
                        .texOffs(114, 103).addBox(-7.4F, -8F, -6.4F, 15F, 1F, 8F)
                        .texOffs(0, 29).addBox(-15F, -31F, -7F, 30F, 8F, 14F)
                        .texOffs(0, 71).addBox(-15.4F, -32F, -7.4F, 31F, 2F, 15F)
                        .texOffs(88, 0).addBox(-10F, -28F, 6.4F, 20F, 21F, 2F)
                        .texOffs(72, 0).addBox(-11F, -29F, 6F, 1F, 23F, 3F)
                        .texOffs(80, 0).addBox(10F, -29F, 6F, 1F, 23F, 3F)
                        .texOffs(60, 113).addBox(-10F, -29.4F, 6F, 20F, 1F, 3F)
                        .texOffs(216, 103).addBox(-8F, -26F, 7F, 5F, 4F, 2F)
                        .texOffs(106, 113).addBox(-7F, -27F, 7F, 3F, 1F, 2F)
                        .texOffs(248, 0).addBox(-7F, -25.6F, 8.6F, 3F, 3F, 1F)
                        .texOffs(230, 103).addBox(3F, -19F, 7F, 5F, 4F, 2F)
                        .texOffs(116, 113).addBox(4F, -20F, 7F, 3F, 1F, 2F)
                        .texOffs(248, 71).addBox(4F, -18.6F, 8.6F, 3F, 3F, 1F)
                        .texOffs(0, 113).addBox(-3F, -12F, 7F, 5F, 4F, 2F)
                        .texOffs(126, 113).addBox(-2F, -13F, 7F, 3F, 1F, 2F)
                        .texOffs(244, 103).addBox(-2F, -11.6F, 8.6F, 3F, 3F, 1F),
                PartPose.offset(0F, -12F, 0F));
        PartDefinition head = trunk.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(88, 29).addBox(-12F, -9F, -7F, 24F, 10F, 12F)
                        .texOffs(92, 71).addBox(-13F, -11F, -7.6F, 26F, 3F, 13F)
                        .texOffs(14, 113).addBox(-10F, -1F, -7.6F, 20F, 2F, 3F),
                PartPose.offset(0F, -32F, -4F));
        head.addOrReplaceChild("word",
                CubeListBuilder.create()
                        .texOffs(232, 29).addBox(-8.5F, 0F, -1F, 11F, 8F, 1F),
                PartPose.offset(0F, -9F, -7F));
        head.addOrReplaceChild("letter",
                CubeListBuilder.create()
                        .texOffs(234, 0).addBox(-3F, 0F, -1.4F, 6F, 8F, 1F),
                PartPose.offset(5.5F, -9F, -7F));
        PartDefinition armLeft = trunk.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(132, 0).addBox(-3.6F, -3F, -4.5F, 8F, 14F, 9F),
                PartPose.offsetAndRotation(18.6F, -28F, 0F, 0F, 0F, -0.05236F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(74, 51).addBox(-3.5F, 0F, -4F, 7F, 12F, 8F)
                        .texOffs(134, 51).addBox(-4.5F, 3F, -5F, 9F, 9F, 10F),
                PartPose.offsetAndRotation(0F, 9.6F, 0F, -0.20944F, 0F, 0.034907F));
        foreLeft.addOrReplaceChild("fist_left",
                CubeListBuilder.create()
                        .texOffs(212, 71).addBox(-4.5F, 0F, -5F, 9F, 6F, 9F)
                        .texOffs(224, 88).addBox(-4.5F, 5F, -5.5F, 3F, 4F, 4F)
                        .texOffs(238, 88).addBox(-1.5F, 5F, -5.5F, 3F, 4F, 4F)
                        .texOffs(160, 103).addBox(1.5F, 5F, -5.5F, 3F, 4F, 4F),
                PartPose.offset(0F, 11.6F, 0F));
        PartDefinition armRight = trunk.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(166, 0).addBox(-3.6F, -3F, -4.5F, 8F, 14F, 9F),
                PartPose.offsetAndRotation(-18.6F, -28F, 0F, 0F, 0F, 0.05236F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(104, 51).addBox(-3.5F, 0F, -4F, 7F, 12F, 8F)
                        .texOffs(172, 51).addBox(-4.5F, 3F, -5F, 9F, 9F, 10F),
                PartPose.offsetAndRotation(0F, 9.6F, 0F, -0.20944F, 0F, -0.034907F));
        foreRight.addOrReplaceChild("fist_right",
                CubeListBuilder.create()
                        .texOffs(0, 88).addBox(-4.5F, 0F, -5F, 9F, 6F, 9F)
                        .texOffs(174, 103).addBox(-4.5F, 5F, -5.5F, 3F, 4F, 4F)
                        .texOffs(188, 103).addBox(-1.5F, 5F, -5.5F, 3F, 4F, 4F)
                        .texOffs(202, 103).addBox(1.5F, 5F, -5.5F, 3F, 4F, 4F),
                PartPose.offset(0F, 11.6F, 0F));
        PartDefinition stack = trunk.addOrReplaceChild("stack",
                CubeListBuilder.create(),
                PartPose.offset(0F, -8F, -3F));
        stack.addOrReplaceChild("book_0",
                CubeListBuilder.create()
                        .texOffs(146, 88).addBox(-6.5F, -3F, -3.5F, 13F, 3F, 7F),
                PartPose.offset(0F, 0F, 0F));
        stack.addOrReplaceChild("book_1",
                CubeListBuilder.create()
                        .texOffs(186, 88).addBox(-6F, -3F, -3.5F, 12F, 3F, 7F),
                PartPose.offset(-0.5F, -3F, 0F));
        stack.addOrReplaceChild("book_2",
                CubeListBuilder.create()
                        .texOffs(0, 103).addBox(-6.5F, -3F, -3.5F, 13F, 3F, 7F),
                PartPose.offset(0.4F, -6F, 0F));
        stack.addOrReplaceChild("book_3",
                CubeListBuilder.create()
                        .texOffs(40, 103).addBox(-5.5F, -3F, -3.5F, 11F, 3F, 7F),
                PartPose.offset(0.8F, -9F, 0F));
        stack.addOrReplaceChild("book_4",
                CubeListBuilder.create()
                        .texOffs(76, 103).addBox(-6F, -3F, -3.5F, 12F, 3F, 7F),
                PartPose.offset(-0.6F, -12F, 0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
