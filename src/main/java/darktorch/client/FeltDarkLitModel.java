// Written by tools/sculpt.py from tools/creatures/binah_bosses.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** The dark, with eight stolen flames for ribs. */
public class FeltDarkLitModel extends EntityModel<LivingEntityRenderState> {
    public FeltDarkLitModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition hem = body.addOrReplaceChild("hem",
                CubeListBuilder.create()
                        .texOffs(0, 38).addBox(-12F, -16F, -8F, 24F, 16F, 16F)
                        .texOffs(80, 38).addBox(-16F, -6F, -11F, 32F, 6F, 22F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition chest = hem.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(208, 70).addBox(-5F, -8F, -5F, 10F, 10F, 10F)
                        .texOffs(160, 0).addBox(-14F, -34F, 2F, 28F, 28F, 6F)
                        .texOffs(0, 94).addBox(-15F, -36F, -8F, 30F, 5F, 15F)
                        .texOffs(228, 0).addBox(-2F, -32F, 0F, 4F, 28F, 4F),
                PartPose.offset(0F, -15F, 0F));
        chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(188, 38).addBox(-7F, -12F, -7F, 14F, 13F, 13F)
                        .texOffs(90, 94).addBox(-5F, -16F, -5F, 10F, 5F, 9F)
                        .texOffs(148, 114).addBox(-5F, -8F, -9F, 10F, 6F, 3F),
                PartPose.offset(0F, -34F, -2F));
        chest.addOrReplaceChild("rib_0",
                CubeListBuilder.create()
                        .texOffs(12, 125).addBox(-13F, 0F, -1F, 13F, 2F, 2F)
                        .texOffs(200, 94).addBox(-13F, 0F, -9F, 2F, 2F, 9F)
                        .texOffs(42, 125).addBox(-13F, 0F, -10F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(-2F, -29F, 1F, 0F, 0F, -0.17453F));
        chest.addOrReplaceChild("flame_0",
                CubeListBuilder.create()
                        .texOffs(244, 94).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(246, 114).addBox(-0.5F, -7F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-6F, -26F, -4F));
        chest.addOrReplaceChild("rib_1",
                CubeListBuilder.create()
                        .texOffs(66, 125).addBox(0F, 0F, -1F, 13F, 2F, 2F)
                        .texOffs(222, 94).addBox(11F, 0F, -9F, 2F, 2F, 9F)
                        .texOffs(96, 125).addBox(3F, 0F, -10F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(2F, -29F, 1F, 0F, 0F, 0.17453F));
        chest.addOrReplaceChild("flame_1",
                CubeListBuilder.create()
                        .texOffs(174, 114).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(250, 114).addBox(-0.5F, -7F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(6F, -26F, -4F));
        chest.addOrReplaceChild("rib_2",
                CubeListBuilder.create()
                        .texOffs(120, 125).addBox(-13F, 0F, -1F, 13F, 2F, 2F)
                        .texOffs(0, 114).addBox(-13F, 0F, -9F, 2F, 2F, 9F)
                        .texOffs(150, 125).addBox(-13F, 0F, -10F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(-2F, -22F, 1F, 0F, 0F, -0.17453F));
        chest.addOrReplaceChild("flame_2",
                CubeListBuilder.create()
                        .texOffs(186, 114).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(174, 125).addBox(-0.5F, -7F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-6F, -19F, -4F));
        chest.addOrReplaceChild("rib_3",
                CubeListBuilder.create()
                        .texOffs(178, 125).addBox(0F, 0F, -1F, 13F, 2F, 2F)
                        .texOffs(22, 114).addBox(11F, 0F, -9F, 2F, 2F, 9F)
                        .texOffs(208, 125).addBox(3F, 0F, -10F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(2F, -22F, 1F, 0F, 0F, 0.17453F));
        chest.addOrReplaceChild("flame_3",
                CubeListBuilder.create()
                        .texOffs(198, 114).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(232, 125).addBox(-0.5F, -7F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(6F, -19F, -4F));
        chest.addOrReplaceChild("rib_4",
                CubeListBuilder.create()
                        .texOffs(0, 133).addBox(-13F, 0F, -1F, 13F, 2F, 2F)
                        .texOffs(44, 114).addBox(-13F, 0F, -9F, 2F, 2F, 9F)
                        .texOffs(30, 133).addBox(-13F, 0F, -10F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(-2F, -15F, 1F, 0F, 0F, -0.17453F));
        chest.addOrReplaceChild("flame_4",
                CubeListBuilder.create()
                        .texOffs(210, 114).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(236, 125).addBox(-0.5F, -7F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-6F, -12F, -4F));
        chest.addOrReplaceChild("rib_5",
                CubeListBuilder.create()
                        .texOffs(54, 133).addBox(0F, 0F, -1F, 13F, 2F, 2F)
                        .texOffs(66, 114).addBox(11F, 0F, -9F, 2F, 2F, 9F)
                        .texOffs(84, 133).addBox(3F, 0F, -10F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(2F, -15F, 1F, 0F, 0F, 0.17453F));
        chest.addOrReplaceChild("flame_5",
                CubeListBuilder.create()
                        .texOffs(222, 114).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(240, 125).addBox(-0.5F, -7F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(6F, -12F, -4F));
        chest.addOrReplaceChild("rib_6",
                CubeListBuilder.create()
                        .texOffs(108, 133).addBox(-13F, 0F, -1F, 13F, 2F, 2F)
                        .texOffs(88, 114).addBox(-13F, 0F, -9F, 2F, 2F, 9F)
                        .texOffs(138, 133).addBox(-13F, 0F, -10F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(-2F, -8F, 1F, 0F, 0F, -0.17453F));
        chest.addOrReplaceChild("flame_6",
                CubeListBuilder.create()
                        .texOffs(234, 114).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(244, 125).addBox(-0.5F, -7F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(-6F, -5F, -4F));
        chest.addOrReplaceChild("rib_7",
                CubeListBuilder.create()
                        .texOffs(162, 133).addBox(0F, 0F, -1F, 13F, 2F, 2F)
                        .texOffs(110, 114).addBox(11F, 0F, -9F, 2F, 2F, 9F)
                        .texOffs(192, 133).addBox(3F, 0F, -10F, 10F, 2F, 2F),
                PartPose.offsetAndRotation(2F, -8F, 1F, 0F, 0F, 0.17453F));
        chest.addOrReplaceChild("flame_7",
                CubeListBuilder.create()
                        .texOffs(0, 125).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(248, 125).addBox(-0.5F, -7F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(6F, -5F, -4F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5F, -5F, -5F, 10F, 28F, 10F)
                        .texOffs(0, 70).addBox(-7F, -7F, -7F, 14F, 10F, 14F),
                PartPose.offsetAndRotation(17F, -31F, 0F, -0.17453F, 0F, -0.27925F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(80, 0).addBox(-5F, 0F, -5F, 10F, 26F, 10F)
                        .texOffs(112, 70).addBox(-6F, 18F, -6F, 12F, 9F, 12F),
                PartPose.offsetAndRotation(0F, 21F, 0F, -0.41888F, 0F, 0.20944F));
        foreLeft.addOrReplaceChild("claw_left",
                CubeListBuilder.create()
                        .texOffs(128, 94).addBox(-6F, 0F, -2F, 3F, 10F, 3F)
                        .texOffs(244, 0).addBox(-2F, 0F, -3F, 3F, 12F, 3F)
                        .texOffs(140, 94).addBox(2F, 0F, -2F, 3F, 10F, 3F)
                        .texOffs(176, 94).addBox(-7F, -4F, -4F, 3F, 9F, 3F),
                PartPose.offset(0F, 26F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-5F, -5F, -5F, 10F, 28F, 10F)
                        .texOffs(56, 70).addBox(-7F, -7F, -7F, 14F, 10F, 14F),
                PartPose.offsetAndRotation(-17F, -31F, 0F, -0.17453F, 0F, 0.27925F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(120, 0).addBox(-5F, 0F, -5F, 10F, 26F, 10F)
                        .texOffs(160, 70).addBox(-6F, 18F, -6F, 12F, 9F, 12F),
                PartPose.offsetAndRotation(0F, 21F, 0F, -0.41888F, 0F, -0.20944F));
        PartDefinition clawRight = foreRight.addOrReplaceChild("claw_right",
                CubeListBuilder.create()
                        .texOffs(152, 94).addBox(-6F, 0F, -2F, 3F, 10F, 3F)
                        .texOffs(242, 38).addBox(-2F, 0F, -3F, 3F, 12F, 3F)
                        .texOffs(164, 94).addBox(2F, 0F, -2F, 3F, 10F, 3F)
                        .texOffs(188, 94).addBox(4F, -4F, -4F, 3F, 9F, 3F),
                PartPose.offset(0F, 26F, 0F));
        clawRight.addOrReplaceChild("drawn",
                CubeListBuilder.create()
                        .texOffs(132, 114).addBox(-2F, -7F, -2F, 4F, 7F, 4F)
                        .texOffs(248, 70).addBox(-1F, -10F, -1F, 2F, 4F, 2F),
                PartPose.offset(0F, 13F, -1F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
