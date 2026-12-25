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
                        .texOffs(216, 0).addBox(-4F, 0F, -4.5F, 8F, 12F, 9F)
                        .texOffs(214, 52).addBox(-4.5F, 9F, -6.5F, 9F, 3F, 12F)
                        .texOffs(58, 87).addBox(-3F, -2F, -3.5F, 6F, 3F, 7F),
                PartPose.offset(6.5F, -12F, 1F));
        body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(182, 29).addBox(-4F, 0F, -4.5F, 8F, 12F, 9F)
                        .texOffs(0, 72).addBox(-4.5F, 9F, -6.5F, 9F, 3F, 12F)
                        .texOffs(84, 87).addBox(-3F, -2F, -3.5F, 6F, 3F, 7F),
                PartPose.offset(-6.5F, -12F, 1F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(0, 52).addBox(-12F, -7F, -6F, 24F, 7F, 13F)
                        .texOffs(0, 87).addBox(-9F, -1F, -5F, 18F, 2F, 11F)
                        .texOffs(0, 0).addBox(-12F, -23F, -6F, 5F, 16F, 13F)
                        .texOffs(36, 0).addBox(7F, -23F, -6F, 5F, 16F, 13F)
                        .texOffs(216, 29).addBox(-7F, -23F, 1F, 14F, 16F, 5F)
                        .texOffs(74, 100).addBox(-7.4F, -8F, -6.4F, 15F, 1F, 8F)
                        .texOffs(102, 29).addBox(-13F, -31F, -7F, 26F, 8F, 14F)
                        .texOffs(190, 72).addBox(-10F, -33F, -6F, 20F, 2F, 12F)
                        .texOffs(0, 29).addBox(-10F, -28F, 6.4F, 20F, 21F, 2F)
                        .texOffs(72, 0).addBox(-11F, -29F, 6F, 1F, 23F, 3F)
                        .texOffs(80, 0).addBox(10F, -29F, 6F, 1F, 23F, 3F)
                        .texOffs(16, 110).addBox(-10F, -29.4F, 6F, 20F, 1F, 3F),
                PartPose.offset(0F, -12F, 0F));
        PartDefinition head = trunk.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(44, 29).addBox(-8.5F, -11F, -7F, 17F, 11F, 12F)
                        .texOffs(150, 52).addBox(-9.5F, -13F, -7.6F, 19F, 4F, 13F)
                        .texOffs(0, 110).addBox(-3F, -4F, -8.5F, 6F, 3F, 2F)
                        .texOffs(218, 100).addBox(-7F, -2F, -7.5F, 14F, 3F, 3F),
                PartPose.offset(0F, -29F, -5F));
        head.addOrReplaceChild("word",
                CubeListBuilder.create()
                        .texOffs(228, 87).addBox(-8.5F, 0F, -1F, 11F, 8F, 1F),
                PartPose.offset(0F, -9F, -7F));
        head.addOrReplaceChild("letter",
                CubeListBuilder.create()
                        .texOffs(120, 100).addBox(-3F, 0F, -1.4F, 6F, 8F, 1F),
                PartPose.offset(5.5F, -9F, -7F));
        PartDefinition armLeft = trunk.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(88, 0).addBox(-4F, -4F, -4.5F, 8F, 16F, 9F)
                        .texOffs(42, 72).addBox(-4.5F, -5F, -5F, 9F, 5F, 10F),
                PartPose.offsetAndRotation(16F, -28F, 0F, 0F, 0F, -0.069813F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(156, 0).addBox(-3.5F, 0F, -4F, 7F, 16F, 8F)
                        .texOffs(74, 52).addBox(-4.5F, 5F, -5F, 9F, 10F, 10F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -0.20944F, 0F, 0.034907F));
        foreLeft.addOrReplaceChild("fist_left",
                CubeListBuilder.create()
                        .texOffs(80, 72).addBox(-4.5F, 0F, -5F, 9F, 6F, 9F)
                        .texOffs(134, 100).addBox(-4.5F, 5F, -5.5F, 3F, 4F, 4F)
                        .texOffs(148, 100).addBox(-1.5F, 5F, -5.5F, 3F, 4F, 4F)
                        .texOffs(162, 100).addBox(1.5F, 5F, -5.5F, 3F, 4F, 4F),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition armRight = trunk.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(122, 0).addBox(-4F, -4F, -4.5F, 8F, 16F, 9F)
                        .texOffs(116, 72).addBox(-4.5F, -5F, -5F, 9F, 5F, 10F),
                PartPose.offsetAndRotation(-16F, -28F, 0F, 0F, 0F, 0.069813F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(186, 0).addBox(-3.5F, 0F, -4F, 7F, 16F, 8F)
                        .texOffs(112, 52).addBox(-4.5F, 5F, -5F, 9F, 10F, 10F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -0.20944F, 0F, -0.034907F));
        foreRight.addOrReplaceChild("fist_right",
                CubeListBuilder.create()
                        .texOffs(154, 72).addBox(-4.5F, 0F, -5F, 9F, 6F, 9F)
                        .texOffs(176, 100).addBox(-4.5F, 5F, -5.5F, 3F, 4F, 4F)
                        .texOffs(190, 100).addBox(-1.5F, 5F, -5.5F, 3F, 4F, 4F)
                        .texOffs(204, 100).addBox(1.5F, 5F, -5.5F, 3F, 4F, 4F),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition stack = trunk.addOrReplaceChild("stack",
                CubeListBuilder.create(),
                PartPose.offset(0F, -8F, -3F));
        stack.addOrReplaceChild("book_0",
                CubeListBuilder.create()
                        .texOffs(110, 87).addBox(-6.5F, -3F, -3.5F, 13F, 3F, 7F),
                PartPose.offset(0F, 0F, 0F));
        stack.addOrReplaceChild("book_1",
                CubeListBuilder.create()
                        .texOffs(150, 87).addBox(-6F, -3F, -3.5F, 12F, 3F, 7F),
                PartPose.offset(-0.5F, -3F, 0F));
        stack.addOrReplaceChild("book_2",
                CubeListBuilder.create()
                        .texOffs(188, 87).addBox(-6.5F, -3F, -3.5F, 13F, 3F, 7F),
                PartPose.offset(0.4F, -6F, 0F));
        stack.addOrReplaceChild("book_3",
                CubeListBuilder.create()
                        .texOffs(0, 100).addBox(-5.5F, -3F, -3.5F, 11F, 3F, 7F),
                PartPose.offset(0.8F, -9F, 0F));
        stack.addOrReplaceChild("book_4",
                CubeListBuilder.create()
                        .texOffs(36, 100).addBox(-6F, -3F, -3.5F, 12F, 3F, 7F),
                PartPose.offset(-0.6F, -12F, 0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
