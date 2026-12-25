// Written by tools/sculpt.py from tools/creatures/amanuensis.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It writes, and what it writes happens. */
public class AmanuensisModel extends EntityModel<LivingEntityRenderState> {
    public AmanuensisModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition desk = root.addOrReplaceChild("desk",
                CubeListBuilder.create()
                        .texOffs(0, 142).addBox(-25F, -19F, 9F, 50F, 19F, 20F)
                        .texOffs(300, 181).addBox(-29F, -5F, 7F, 58F, 5F, 25F)
                        .texOffs(0, 55).addBox(-64F, -27F, -21F, 128F, 4F, 42F)
                        .texOffs(144, 101).addBox(-62F, -23F, -19F, 124F, 2F, 38F)
                        .texOffs(0, 0).addBox(-60F, -21F, -17F, 30F, 21F, 34F)
                        .texOffs(128, 0).addBox(30F, -21F, -17F, 30F, 21F, 34F)
                        .texOffs(316, 241).addBox(-30F, -21F, -12F, 60F, 18F, 3F)
                        .texOffs(340, 55).addBox(-62F, -3F, -19F, 34F, 3F, 38F)
                        .texOffs(0, 101).addBox(28F, -3F, -19F, 34F, 3F, 38F)
                        .texOffs(242, 265).addBox(-57F, -20F, -18F, 24F, 8F, 1F)
                        .texOffs(292, 265).addBox(-57F, -11F, -18F, 24F, 8F, 1F)
                        .texOffs(342, 265).addBox(33F, -20F, -18F, 24F, 8F, 1F)
                        .texOffs(392, 265).addBox(33F, -11F, -18F, 24F, 8F, 1F)
                        .texOffs(506, 0).addBox(-46F, -17F, -19.4F, 2F, 2F, 1F)
                        .texOffs(506, 181).addBox(-46F, -8F, -19.4F, 2F, 2F, 1F)
                        .texOffs(506, 241).addBox(44F, -17F, -19.4F, 2F, 2F, 1F)
                        .texOffs(184, 282).addBox(44F, -8F, -19.4F, 2F, 2F, 1F),
                PartPose.offset(0F, 24F, 0F));
        desk.addOrReplaceChild("sheet",
                CubeListBuilder.create()
                        .texOffs(0, 181).addBox(-23F, -0.6F, -22F, 46F, 1F, 30F)
                        .texOffs(74, 241).addBox(-23F, -0.6F, -22.6F, 46F, 22F, 1F),
                PartPose.offset(0F, -27F, 0F));
        desk.addOrReplaceChild("ledgers",
                CubeListBuilder.create()
                        .texOffs(0, 212).addBox(-9F, -5F, -11F, 19F, 5F, 24F)
                        .texOffs(80, 282).addBox(-8.4F, -4.3F, -11.6F, 18F, 4F, 1F)
                        .texOffs(384, 212).addBox(-8F, -9F, -9F, 16F, 4F, 21F)
                        .texOffs(152, 282).addBox(-7.4F, -8.4F, -9.6F, 15F, 3F, 1F),
                PartPose.offsetAndRotation(47F, -27F, 3F, 0F, 0.15708F, 0F));
        desk.addOrReplaceChild("inkwell",
                CubeListBuilder.create()
                        .texOffs(466, 181).addBox(-5F, -7F, -5F, 10F, 7F, 10F)
                        .texOffs(460, 265).addBox(-3F, -8.4F, -3F, 6F, 2F, 6F)
                        .texOffs(118, 282).addBox(-2F, -8.8F, -2F, 4F, 1F, 4F)
                        .texOffs(116, 265).addBox(-9F, -1F, -7F, 18F, 1F, 14F),
                PartPose.offset(-47F, -27F, -3F));
        desk.addOrReplaceChild("lamp",
                CubeListBuilder.create()
                        .texOffs(484, 265).addBox(-3F, -1F, -3F, 6F, 1F, 6F)
                        .texOffs(234, 265).addBox(-1F, -9F, -1F, 2F, 8F, 2F)
                        .texOffs(206, 265).addBox(-3F, -12F, -4F, 6F, 3F, 8F)
                        .texOffs(134, 282).addBox(-1F, -13F, -6F, 2F, 2F, 3F)
                        .texOffs(144, 282).addBox(-1F, -16F, -6.4F, 2F, 3F, 2F),
                PartPose.offset(57F, -27F, -13F));
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(256, 0).addBox(-19F, -30F, -9F, 38F, 34F, 19F)
                        .texOffs(140, 142).addBox(-27F, -9F, -11F, 54F, 12F, 23F)
                        .texOffs(216, 212).addBox(-33F, -4F, -9F, 66F, 10F, 18F)
                        .texOffs(86, 212).addBox(-24F, -34F, -8F, 48F, 12F, 17F)
                        .texOffs(442, 241).addBox(-9F, -37F, -7F, 18F, 5F, 14F)
                        .texOffs(486, 0).addBox(-4F, -31F, -10F, 8F, 26F, 2F),
                PartPose.offset(0F, -1F, 15F));
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(468, 101).addBox(-5F, -7F, -5F, 10F, 10F, 10F),
                PartPose.offsetAndRotation(0F, -35F, -1F, 0.27925F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(294, 142).addBox(-9F, -17F, -10F, 18F, 18F, 17F)
                        .texOffs(32, 282).addBox(-10F, -12F, -11.6F, 20F, 3F, 4F)
                        .texOffs(488, 142).addBox(-2.5F, -10F, -14F, 5F, 9F, 5F)
                        .texOffs(0, 241).addBox(-10F, -19F, -8F, 20F, 7F, 17F)
                        .texOffs(458, 212).addBox(-7F, -21F, -5F, 14F, 3F, 12F)
                        .texOffs(0, 282).addBox(-6F, -1F, -9.4F, 12F, 4F, 4F),
                PartPose.offsetAndRotation(0F, -5F, -1F, 0.24435F, 0F, 0F));
        head.addOrReplaceChild("eyes",
                CubeListBuilder.create()
                        .texOffs(190, 282).addBox(-7F, -8.6F, -10.4F, 4F, 2F, 1F)
                        .texOffs(200, 282).addBox(3F, -8.6F, -10.4F, 4F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("glass",
                CubeListBuilder.create()
                        .texOffs(442, 265).addBox(-3.5F, -3.5F, -2F, 7F, 7F, 2F)
                        .texOffs(210, 282).addBox(-8F, -4.4F, 1F, 14F, 1F, 1F),
                PartPose.offset(5F, -8F, -11F));
        head.addOrReplaceChild("quill",
                CubeListBuilder.create()
                        .texOffs(180, 265).addBox(-0.6F, -1F, -9F, 1F, 1F, 12F)
                        .texOffs(484, 55).addBox(-0.6F, -3F, 0F, 1F, 4F, 11F),
                PartPose.offsetAndRotation(-10F, -9F, 2F, 0.27925F, -0.10472F, 0F));
        PartDefinition armLeft = body.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(370, 0).addBox(-7F, -6F, -7F, 14F, 26F, 15F),
                PartPose.offset(22F, -28F, 0F));
        armLeft.addOrReplaceChild("sleeve_left",
                CubeListBuilder.create()
                        .texOffs(364, 142).addBox(-7.5F, -4F, -8F, 15F, 18F, 16F)
                        .texOffs(152, 181).addBox(-8.5F, 12F, -10F, 17F, 11F, 20F)
                        .texOffs(168, 241).addBox(-8.5F, 12F, -10F, 17F, 3F, 20F)
                        .texOffs(0, 265).addBox(-6.5F, 21F, -8F, 13F, 1F, 16F),
                PartPose.offset(0F, 18F, 0F));
        PartDefinition armRight = body.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(428, 0).addBox(-7F, -6F, -7F, 14F, 26F, 15F),
                PartPose.offset(-22F, -28F, 0F));
        armRight.addOrReplaceChild("sleeve_right",
                CubeListBuilder.create()
                        .texOffs(426, 142).addBox(-7.5F, -4F, -8F, 15F, 18F, 16F)
                        .texOffs(226, 181).addBox(-8.5F, 12F, -10F, 17F, 11F, 20F)
                        .texOffs(242, 241).addBox(-8.5F, 12F, -10F, 17F, 3F, 20F)
                        .texOffs(58, 265).addBox(-6.5F, 21F, -8F, 13F, 1F, 16F),
                PartPose.offset(0F, 18F, 0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
