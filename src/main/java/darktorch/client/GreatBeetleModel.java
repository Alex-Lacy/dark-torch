package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GreatBeetleModel extends EntityModel<LivingEntityRenderState> {
    public GreatBeetleModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-12F, -3F, -18F, 24F, 12F, 43F) // belly
                .texOffs(144, 76).addBox(-10F, -3.3F, 23F, 20F, 10F, 7F) // rump
                , PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
        PartDefinition mantle = body.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(134, 31).addBox(-10F, 0F, -7F, 20F, 10F, 15F) // shield
                , PartPose.offsetAndRotation(0F, -11F, -13F, -0.12217F, 0F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 55).addBox(-9F, -5F, -10.3F, 18F, 11F, 11F) // brow
                , PartPose.offsetAndRotation(0F, 0F, -19F, 0F, 0F, 0F));
        PartDefinition shovel = head.addOrReplaceChild("shovel", CubeListBuilder.create()
                .texOffs(70, 94).addBox(-12F, -1F, -10F, 24F, 3F, 11F) // blade
                , PartPose.offsetAndRotation(0F, 3F, -8F, -0.15708F, 0F, 0F));
        mantle.addOrReplaceChild("collar_left", CubeListBuilder.create()
                .texOffs(204, 31).addBox(0F, 0F, 0F, 10F, 9F, 14F) // pauldron
                , PartPose.offsetAndRotation(9F, 0.1F, -6F, 0F, -0.10472F, 0.64577F));
        head.addOrReplaceChild("temple_left", CubeListBuilder.create()
                .texOffs(0, 77).addBox(0F, 0F, 0F, 6F, 8F, 9F) // cheek
                , PartPose.offsetAndRotation(7F, -4.7F, -9F, 0F, -0.15708F, 0.69813F));
        head.addOrReplaceChild("eye_left", CubeListBuilder.create()
                .texOffs(0, 119).addBox(0F, 0F, 0F, 5F, 2F, 5F) // amber
                , PartPose.offsetAndRotation(7F, -3.6F, -10.9F, 0F, -0.20944F, 0.24435F));
        head.addOrReplaceChild("visor_left", CubeListBuilder.create()
                .texOffs(0, 107).addBox(0F, 0F, 0F, 7F, 4F, 8F) // shield
                , PartPose.offsetAndRotation(0.35F, 0.2F, -13F, 0.68068F, -0.12217F, 0.10472F));
        head.addOrReplaceChild("ridge_left", CubeListBuilder.create()
                .texOffs(30, 110).addBox(0F, 0F, 0F, 6F, 2F, 7F) // edge
                , PartPose.offsetAndRotation(5.5F, -5.7F, -11F, 0F, -0.22689F, 0.22689F));
        shovel.addOrReplaceChild("tooth0_left", CubeListBuilder.create()
                .texOffs(136, 110).addBox(0F, 0F, 0F, 3F, 2F, 6F) // ivory
                , PartPose.offsetAndRotation(0.8F, -0.15F, -14F, 0.15708F, 0F, 0F));
        shovel.addOrReplaceChild("tooth1_left", CubeListBuilder.create()
                .texOffs(136, 110).addBox(0F, 0F, 0F, 3F, 2F, 6F) // ivory
                , PartPose.offsetAndRotation(4.8F, -0.15F, -13F, 0.15708F, -0.08727F, 0F));
        shovel.addOrReplaceChild("tooth2_left", CubeListBuilder.create()
                .texOffs(136, 110).addBox(0F, 0F, 0F, 3F, 2F, 6F) // ivory
                , PartPose.offsetAndRotation(8.8F, -0.15F, -12F, 0.15708F, -0.17453F, 0F));
        shovel.addOrReplaceChild("lip_left", CubeListBuilder.create()
                .texOffs(0, 94).addBox(0F, 0F, 0F, 4F, 3F, 10F) // edge
                , PartPose.offsetAndRotation(10F, -0.5F, -11F, 0.12217F, -0.24435F, -0.43633F));
        PartDefinition feeler_left = head.addOrReplaceChild("feeler_left", CubeListBuilder.create()
                .texOffs(70, 108).addBox(0F, -1F, -9F, 2F, 2F, 10F) // reed
                , PartPose.offsetAndRotation(9F, 1F, -7F, -0.31416F, -0.92502F, 0F));
        feeler_left.addOrReplaceChild("fan0_left", CubeListBuilder.create()
                .texOffs(20, 119).addBox(0F, 0F, 0F, 3F, 1F, 6F) // gold
                , PartPose.offsetAndRotation(-1F, -3F, -14F, 0.13963F, 0.2618F, 0F));
        feeler_left.addOrReplaceChild("fan1_left", CubeListBuilder.create()
                .texOffs(20, 119).addBox(0F, 0F, 0F, 3F, 1F, 6F) // gold
                , PartPose.offsetAndRotation(-1F, -1.3F, -13F, -0.03491F, 0.2618F, 0F));
        feeler_left.addOrReplaceChild("fan2_left", CubeListBuilder.create()
                .texOffs(20, 119).addBox(0F, 0F, 0F, 3F, 1F, 6F) // gold
                , PartPose.offsetAndRotation(-1F, 0.4F, -12F, -0.20944F, 0.2618F, 0F));
        PartDefinition case_left = body.addOrReplaceChild("case_left", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0.14F, -7F, -5F, 0F, 0F, 0F));
        PartDefinition arch0_left = case_left.addOrReplaceChild("arch0_left", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0F, -3F, 0F, 0.38397F, 0F, 0F));
        arch0_left.addOrReplaceChild("tile00_left", CubeListBuilder.create()
                .texOffs(198, 92).addBox(0F, 0F, 0F, 9F, 5F, 12F) // crest
                , PartPose.offsetAndRotation(0F, 0F, 0.04F, 0F, 0F, 0.17453F));
        arch0_left.addOrReplaceChild("tile01_left", CubeListBuilder.create()
                .texOffs(30, 93).addBox(0F, 0F, 0F, 8F, 5F, 12F) // blue
                , PartPose.offsetAndRotation(8F, 1.37F, 0.22F, 0F, 0F, 0.66323F));
        arch0_left.addOrReplaceChild("tile02_left", CubeListBuilder.create()
                .texOffs(144, 93).addBox(0F, 0F, 0F, 9F, 5F, 12F) // rim
                , PartPose.offsetAndRotation(14F, 5.95F, 0.4F, 0F, 0F, 1.22173F));
        PartDefinition arch1_left = case_left.addOrReplaceChild("arch1_left", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0F, -7.35F, 10F, 0F, 0F, 0F));
        arch1_left.addOrReplaceChild("tile10_left", CubeListBuilder.create()
                .texOffs(204, 54).addBox(0F, 0F, 0F, 9F, 5F, 15F) // star
                , PartPose.offsetAndRotation(0F, 0F, 0.04F, 0F, 0F, 0.17453F));
        arch1_left.addOrReplaceChild("tile11_left", CubeListBuilder.create()
                .texOffs(58, 55).addBox(0F, 0F, 0F, 8F, 5F, 15F) // blue
                , PartPose.offsetAndRotation(8F, 1.37F, 0.22F, 0F, 0F, 0.66323F));
        arch1_left.addOrReplaceChild("tile12_left", CubeListBuilder.create()
                .texOffs(104, 56).addBox(0F, 0F, 0F, 9F, 5F, 15F) // rim
                , PartPose.offsetAndRotation(14F, 5.95F, 0.4F, 0F, 0F, 1.22173F));
        PartDefinition arch2_left = case_left.addOrReplaceChild("arch2_left", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0F, -7.3F, 24F, -0.62832F, 0F, 0F));
        arch2_left.addOrReplaceChild("tile20_left", CubeListBuilder.create()
                .texOffs(200, 74).addBox(0F, 0F, 0F, 9F, 5F, 13F) // crest
                , PartPose.offsetAndRotation(0F, 0F, 0.04F, 0F, 0F, 0.17453F));
        arch2_left.addOrReplaceChild("tile21_left", CubeListBuilder.create()
                .texOffs(58, 75).addBox(0F, 0F, 0F, 8F, 5F, 13F) // blue
                , PartPose.offsetAndRotation(8F, 1.37F, 0.22F, 0F, 0F, 0.66323F));
        arch2_left.addOrReplaceChild("tile22_left", CubeListBuilder.create()
                .texOffs(100, 76).addBox(0F, 0F, 0F, 9F, 5F, 13F) // rim
                , PartPose.offsetAndRotation(14F, 5.95F, 0.4F, 0F, 0F, 1.22173F));
        body.addOrReplaceChild("wing_left", CubeListBuilder.create()
                .texOffs(134, 0).addBox(0F, 0F, 0F, 10F, 1F, 30F) // lace
                .texOffs(94, 119).addBox(1F, 0.12F, 29F, 8F, 1F, 4F) // tip
                , PartPose.offsetAndRotation(3F, -4.6F, -4F, 0F, 0F, 0F));
        PartDefinition front_leg_left = body.addOrReplaceChild("front_leg_left", CubeListBuilder.create()
                , PartPose.offsetAndRotation(10F, 4F, -15F, 0F, 0F, 0F));
        PartDefinition front_swivel_left = front_leg_left.addOrReplaceChild("front_swivel_left", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.6435F, 0F));
        PartDefinition front_thigh_left = front_swivel_left.addOrReplaceChild("front_thigh_left", CubeListBuilder.create()
                .texOffs(94, 108).addBox(0F, -2.5F, -3F, 15F, 5F, 6F) // thigh
                , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.43838F));
        PartDefinition front_shin_left = front_thigh_left.addOrReplaceChild("front_shin_left", CubeListBuilder.create()
                .texOffs(136, 118).addBox(-1F, -2F, -2F, 18F, 4F, 4F) // shin
                .texOffs(186, 109).addBox(-1.2F, -2.6F, -2.5F, 6F, 5F, 5F) // cuff
                , PartPose.offsetAndRotation(14F, 0F, 0F, 0F, 0F, 1.59014F));
        front_shin_left.addOrReplaceChild("front_barb_left", CubeListBuilder.create()
                .texOffs(118, 119).addBox(0F, 0F, 0F, 6F, 2F, 3F) // edge2
                , PartPose.offsetAndRotation(10F, -1.9F, -1.5F, 0F, 0F, -0.45379F));
        front_shin_left.addOrReplaceChild("front_foot_left", CubeListBuilder.create()
                .texOffs(38, 119).addBox(-2F, -1.5F, -1.5F, 7F, 3F, 3F) // toe
                .texOffs(242, 99).addBox(4F, -0.7F, -1F, 4F, 2F, 2F) // claw
                , PartPose.offsetAndRotation(18F, 0F, 0F, 0F, 0F, -1.15176F));
        PartDefinition middle_leg_left = body.addOrReplaceChild("middle_leg_left", CubeListBuilder.create()
                , PartPose.offsetAndRotation(10F, 4F, 0F, 0F, 0F, 0F));
        PartDefinition middle_swivel_left = middle_leg_left.addOrReplaceChild("middle_swivel_left", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0F, 0F));
        PartDefinition middle_thigh_left = middle_swivel_left.addOrReplaceChild("middle_thigh_left", CubeListBuilder.create()
                .texOffs(94, 108).addBox(0F, -2.5F, -3F, 15F, 5F, 6F) // thigh
                , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.46585F));
        PartDefinition middle_shin_left = middle_thigh_left.addOrReplaceChild("middle_shin_left", CubeListBuilder.create()
                .texOffs(136, 118).addBox(-1F, -2F, -2F, 18F, 4F, 4F) // shin
                .texOffs(186, 109).addBox(-1.2F, -2.6F, -2.5F, 6F, 5F, 5F) // cuff
                , PartPose.offsetAndRotation(14F, 0F, 0F, 0F, 0F, 1.66767F));
        middle_shin_left.addOrReplaceChild("middle_barb_left", CubeListBuilder.create()
                .texOffs(118, 119).addBox(0F, 0F, 0F, 6F, 2F, 3F) // edge2
                , PartPose.offsetAndRotation(10F, -1.9F, -1.5F, 0F, 0F, -0.45379F));
        middle_shin_left.addOrReplaceChild("middle_foot_left", CubeListBuilder.create()
                .texOffs(38, 119).addBox(-2F, -1.5F, -1.5F, 7F, 3F, 3F) // toe
                .texOffs(242, 99).addBox(4F, -0.7F, -1F, 4F, 2F, 2F) // claw
                , PartPose.offsetAndRotation(18F, 0F, 0F, 0F, 0F, -1.20182F));
        PartDefinition hind_leg_left = body.addOrReplaceChild("hind_leg_left", CubeListBuilder.create()
                , PartPose.offsetAndRotation(10F, 4F, 16F, 0F, 0F, 0F));
        PartDefinition hind_swivel_left = hind_leg_left.addOrReplaceChild("hind_swivel_left", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.65285F, 0F));
        PartDefinition hind_thigh_left = hind_swivel_left.addOrReplaceChild("hind_thigh_left", CubeListBuilder.create()
                .texOffs(94, 108).addBox(0F, -2.5F, -3F, 15F, 5F, 6F) // thigh
                , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.3944F));
        hind_thigh_left.addOrReplaceChild("spur_left", CubeListBuilder.create()
                .texOffs(208, 109).addBox(0F, 0F, 0F, 10F, 3F, 7F) // spur
                , PartPose.offsetAndRotation(3F, -3.8F, -3.5F, 0F, 0F, 0.08727F));
        hind_thigh_left.addOrReplaceChild("pearl0_left", CubeListBuilder.create()
                .texOffs(242, 92).addBox(0F, 0F, 0F, 3F, 3F, 4F) // egg
                , PartPose.offsetAndRotation(1F, 1.6F, -1.7F, 0F, 0F, 0.15708F));
        hind_thigh_left.addOrReplaceChild("pearl1_left", CubeListBuilder.create()
                .texOffs(242, 92).addBox(0F, 0F, 0F, 3F, 3F, 4F) // egg
                , PartPose.offsetAndRotation(5F, 1.6F, -1.7F, 0F, 0F, 0.15708F));
        hind_thigh_left.addOrReplaceChild("pearl2_left", CubeListBuilder.create()
                .texOffs(242, 92).addBox(0F, 0F, 0F, 3F, 3F, 4F) // egg
                , PartPose.offsetAndRotation(9F, 1.6F, -1.7F, 0F, 0F, 0.15708F));
        PartDefinition hind_shin_left = hind_thigh_left.addOrReplaceChild("hind_shin_left", CubeListBuilder.create()
                .texOffs(136, 118).addBox(-1F, -2F, -2F, 18F, 4F, 4F) // shin
                .texOffs(186, 109).addBox(-1.2F, -2.6F, -2.5F, 6F, 5F, 5F) // cuff
                , PartPose.offsetAndRotation(14F, 0F, 0F, 0F, 0F, 1.47492F));
        hind_shin_left.addOrReplaceChild("hind_barb_left", CubeListBuilder.create()
                .texOffs(118, 119).addBox(0F, 0F, 0F, 6F, 2F, 3F) // edge2
                , PartPose.offsetAndRotation(10F, -1.9F, -1.5F, 0F, 0F, -0.45379F));
        hind_shin_left.addOrReplaceChild("hind_foot_left", CubeListBuilder.create()
                .texOffs(38, 119).addBox(-2F, -1.5F, -1.5F, 7F, 3F, 3F) // toe
                .texOffs(242, 99).addBox(4F, -0.7F, -1F, 4F, 2F, 2F) // claw
                , PartPose.offsetAndRotation(18F, 0F, 0F, 0F, 0F, -1.08051F));
        mantle.addOrReplaceChild("collar_right", CubeListBuilder.create()
                .texOffs(204, 31).addBox(-10F, 0F, 0F, 10F, 9F, 14F) // pauldron
                , PartPose.offsetAndRotation(-9F, 0.1F, -6F, 0F, 0.10472F, -0.64577F));
        head.addOrReplaceChild("temple_right", CubeListBuilder.create()
                .texOffs(0, 77).addBox(-6F, 0F, 0F, 6F, 8F, 9F) // cheek
                , PartPose.offsetAndRotation(-7F, -4.7F, -9F, 0F, 0.15708F, -0.69813F));
        head.addOrReplaceChild("eye_right", CubeListBuilder.create()
                .texOffs(0, 119).addBox(-5F, 0F, 0F, 5F, 2F, 5F) // amber
                , PartPose.offsetAndRotation(-7F, -3.6F, -10.9F, 0F, 0.20944F, -0.24435F));
        head.addOrReplaceChild("visor_right", CubeListBuilder.create()
                .texOffs(0, 107).addBox(-7F, 0F, 0F, 7F, 4F, 8F) // shield
                , PartPose.offsetAndRotation(-0.35F, 0.2F, -13F, 0.68068F, 0.12217F, -0.10472F));
        head.addOrReplaceChild("ridge_right", CubeListBuilder.create()
                .texOffs(30, 110).addBox(-6F, 0F, 0F, 6F, 2F, 7F) // edge
                , PartPose.offsetAndRotation(-5.5F, -5.7F, -11F, 0F, 0.22689F, -0.22689F));
        shovel.addOrReplaceChild("tooth0_right", CubeListBuilder.create()
                .texOffs(136, 110).addBox(-3F, 0F, 0F, 3F, 2F, 6F) // ivory
                , PartPose.offsetAndRotation(-0.8F, -0.15F, -14F, 0.15708F, 0F, 0F));
        shovel.addOrReplaceChild("tooth1_right", CubeListBuilder.create()
                .texOffs(136, 110).addBox(-3F, 0F, 0F, 3F, 2F, 6F) // ivory
                , PartPose.offsetAndRotation(-4.8F, -0.15F, -13F, 0.15708F, 0.08727F, 0F));
        shovel.addOrReplaceChild("tooth2_right", CubeListBuilder.create()
                .texOffs(136, 110).addBox(-3F, 0F, 0F, 3F, 2F, 6F) // ivory
                , PartPose.offsetAndRotation(-8.8F, -0.15F, -12F, 0.15708F, 0.17453F, 0F));
        shovel.addOrReplaceChild("lip_right", CubeListBuilder.create()
                .texOffs(0, 94).addBox(-4F, 0F, 0F, 4F, 3F, 10F) // edge
                , PartPose.offsetAndRotation(-10F, -0.5F, -11F, 0.12217F, 0.24435F, 0.43633F));
        PartDefinition feeler_right = head.addOrReplaceChild("feeler_right", CubeListBuilder.create()
                .texOffs(70, 108).addBox(-2F, -1F, -9F, 2F, 2F, 10F) // reed
                , PartPose.offsetAndRotation(-9F, 1F, -7F, -0.31416F, 0.92502F, 0F));
        feeler_right.addOrReplaceChild("fan0_right", CubeListBuilder.create()
                .texOffs(20, 119).addBox(-3F, 0F, 0F, 3F, 1F, 6F) // gold
                , PartPose.offsetAndRotation(1F, -3F, -14F, 0.13963F, -0.2618F, 0F));
        feeler_right.addOrReplaceChild("fan1_right", CubeListBuilder.create()
                .texOffs(20, 119).addBox(-3F, 0F, 0F, 3F, 1F, 6F) // gold
                , PartPose.offsetAndRotation(1F, -1.3F, -13F, -0.03491F, -0.2618F, 0F));
        feeler_right.addOrReplaceChild("fan2_right", CubeListBuilder.create()
                .texOffs(20, 119).addBox(-3F, 0F, 0F, 3F, 1F, 6F) // gold
                , PartPose.offsetAndRotation(1F, 0.4F, -12F, -0.20944F, -0.2618F, 0F));
        PartDefinition case_right = body.addOrReplaceChild("case_right", CubeListBuilder.create()
                , PartPose.offsetAndRotation(-0.14F, -7F, -5F, 0F, 0F, 0F));
        PartDefinition arch0_right = case_right.addOrReplaceChild("arch0_right", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0F, -3F, 0F, 0.38397F, 0F, 0F));
        arch0_right.addOrReplaceChild("tile00_right", CubeListBuilder.create()
                .texOffs(198, 92).addBox(-9F, 0F, 0F, 9F, 5F, 12F) // crest
                , PartPose.offsetAndRotation(0F, 0F, -0.04F, 0F, 0F, -0.17453F));
        arch0_right.addOrReplaceChild("tile01_right", CubeListBuilder.create()
                .texOffs(30, 93).addBox(-8F, 0F, 0F, 8F, 5F, 12F) // blue
                , PartPose.offsetAndRotation(-8F, 1.37F, 0.14F, 0F, 0F, -0.66323F));
        arch0_right.addOrReplaceChild("tile02_right", CubeListBuilder.create()
                .texOffs(144, 93).addBox(-9F, 0F, 0F, 9F, 5F, 12F) // rim
                , PartPose.offsetAndRotation(-14F, 5.95F, 0.32F, 0F, 0F, -1.22173F));
        PartDefinition arch1_right = case_right.addOrReplaceChild("arch1_right", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0F, -7.35F, 10F, 0F, 0F, 0F));
        arch1_right.addOrReplaceChild("tile10_right", CubeListBuilder.create()
                .texOffs(152, 56).addBox(-9F, 0F, 0F, 9F, 5F, 15F) // crest
                , PartPose.offsetAndRotation(0F, 0F, -0.04F, 0F, 0F, -0.17453F));
        arch1_right.addOrReplaceChild("tile11_right", CubeListBuilder.create()
                .texOffs(58, 55).addBox(-8F, 0F, 0F, 8F, 5F, 15F) // blue
                , PartPose.offsetAndRotation(-8F, 1.37F, 0.14F, 0F, 0F, -0.66323F));
        arch1_right.addOrReplaceChild("tile12_right", CubeListBuilder.create()
                .texOffs(104, 56).addBox(-9F, 0F, 0F, 9F, 5F, 15F) // rim
                , PartPose.offsetAndRotation(-14F, 5.95F, 0.32F, 0F, 0F, -1.22173F));
        PartDefinition arch2_right = case_right.addOrReplaceChild("arch2_right", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0F, -7.3F, 24F, -0.62832F, 0F, 0F));
        arch2_right.addOrReplaceChild("tile20_right", CubeListBuilder.create()
                .texOffs(200, 74).addBox(-9F, 0F, 0F, 9F, 5F, 13F) // crest
                , PartPose.offsetAndRotation(0F, 0F, -0.04F, 0F, 0F, -0.17453F));
        arch2_right.addOrReplaceChild("tile21_right", CubeListBuilder.create()
                .texOffs(58, 75).addBox(-8F, 0F, 0F, 8F, 5F, 13F) // blue
                , PartPose.offsetAndRotation(-8F, 1.37F, 0.14F, 0F, 0F, -0.66323F));
        arch2_right.addOrReplaceChild("tile22_right", CubeListBuilder.create()
                .texOffs(100, 76).addBox(-9F, 0F, 0F, 9F, 5F, 13F) // rim
                , PartPose.offsetAndRotation(-14F, 5.95F, 0.32F, 0F, 0F, -1.22173F));
        body.addOrReplaceChild("wing_right", CubeListBuilder.create()
                .texOffs(134, 0).addBox(-10F, 0F, 0F, 10F, 1F, 30F) // lace
                .texOffs(94, 119).addBox(-9F, 0.12F, 29F, 8F, 1F, 4F) // tip
                , PartPose.offsetAndRotation(-3F, -4.6F, -4F, 0F, 0F, 0F));
        PartDefinition front_leg_right = body.addOrReplaceChild("front_leg_right", CubeListBuilder.create()
                , PartPose.offsetAndRotation(-10F, 4F, -15F, 0F, 0F, 0F));
        PartDefinition front_swivel_right = front_leg_right.addOrReplaceChild("front_swivel_right", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.6435F, 0F));
        PartDefinition front_thigh_right = front_swivel_right.addOrReplaceChild("front_thigh_right", CubeListBuilder.create()
                .texOffs(94, 108).addBox(-15F, -2.5F, -3F, 15F, 5F, 6F) // thigh
                , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.43838F));
        PartDefinition front_shin_right = front_thigh_right.addOrReplaceChild("front_shin_right", CubeListBuilder.create()
                .texOffs(136, 118).addBox(-17F, -2F, -2F, 18F, 4F, 4F) // shin
                .texOffs(186, 109).addBox(-4.8F, -2.6F, -2.5F, 6F, 5F, 5F) // cuff
                , PartPose.offsetAndRotation(-14F, 0F, 0F, 0F, 0F, -1.59014F));
        front_shin_right.addOrReplaceChild("front_barb_right", CubeListBuilder.create()
                .texOffs(118, 119).addBox(-6F, 0F, 0F, 6F, 2F, 3F) // edge2
                , PartPose.offsetAndRotation(-10F, -1.9F, -1.5F, 0F, 0F, 0.45379F));
        front_shin_right.addOrReplaceChild("front_foot_right", CubeListBuilder.create()
                .texOffs(38, 119).addBox(-5F, -1.5F, -1.5F, 7F, 3F, 3F) // toe
                .texOffs(242, 99).addBox(-8F, -0.7F, -1F, 4F, 2F, 2F) // claw
                , PartPose.offsetAndRotation(-18F, 0F, 0F, 0F, 0F, 1.15176F));
        PartDefinition middle_leg_right = body.addOrReplaceChild("middle_leg_right", CubeListBuilder.create()
                , PartPose.offsetAndRotation(-10F, 4F, 0F, 0F, 0F, 0F));
        PartDefinition middle_swivel_right = middle_leg_right.addOrReplaceChild("middle_swivel_right", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition middle_thigh_right = middle_swivel_right.addOrReplaceChild("middle_thigh_right", CubeListBuilder.create()
                .texOffs(94, 108).addBox(-15F, -2.5F, -3F, 15F, 5F, 6F) // thigh
                , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.46585F));
        PartDefinition middle_shin_right = middle_thigh_right.addOrReplaceChild("middle_shin_right", CubeListBuilder.create()
                .texOffs(136, 118).addBox(-17F, -2F, -2F, 18F, 4F, 4F) // shin
                .texOffs(186, 109).addBox(-4.8F, -2.6F, -2.5F, 6F, 5F, 5F) // cuff
                , PartPose.offsetAndRotation(-14F, 0F, 0F, 0F, 0F, -1.66767F));
        middle_shin_right.addOrReplaceChild("middle_barb_right", CubeListBuilder.create()
                .texOffs(118, 119).addBox(-6F, 0F, 0F, 6F, 2F, 3F) // edge2
                , PartPose.offsetAndRotation(-10F, -1.9F, -1.5F, 0F, 0F, 0.45379F));
        middle_shin_right.addOrReplaceChild("middle_foot_right", CubeListBuilder.create()
                .texOffs(38, 119).addBox(-5F, -1.5F, -1.5F, 7F, 3F, 3F) // toe
                .texOffs(242, 99).addBox(-8F, -0.7F, -1F, 4F, 2F, 2F) // claw
                , PartPose.offsetAndRotation(-18F, 0F, 0F, 0F, 0F, 1.20182F));
        PartDefinition hind_leg_right = body.addOrReplaceChild("hind_leg_right", CubeListBuilder.create()
                , PartPose.offsetAndRotation(-10F, 4F, 16F, 0F, 0F, 0F));
        PartDefinition hind_swivel_right = hind_leg_right.addOrReplaceChild("hind_swivel_right", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.65285F, 0F));
        PartDefinition hind_thigh_right = hind_swivel_right.addOrReplaceChild("hind_thigh_right", CubeListBuilder.create()
                .texOffs(94, 108).addBox(-15F, -2.5F, -3F, 15F, 5F, 6F) // thigh
                , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.3944F));
        hind_thigh_right.addOrReplaceChild("spur_right", CubeListBuilder.create()
                .texOffs(208, 109).addBox(-10F, 0F, 0F, 10F, 3F, 7F) // spur
                , PartPose.offsetAndRotation(-3F, -3.8F, -3.5F, 0F, 0F, -0.08727F));
        hind_thigh_right.addOrReplaceChild("pearl0_right", CubeListBuilder.create()
                .texOffs(242, 92).addBox(-3F, 0F, 0F, 3F, 3F, 4F) // egg
                , PartPose.offsetAndRotation(-1F, 1.6F, -1.7F, 0F, 0F, -0.15708F));
        hind_thigh_right.addOrReplaceChild("pearl1_right", CubeListBuilder.create()
                .texOffs(242, 92).addBox(-3F, 0F, 0F, 3F, 3F, 4F) // egg
                , PartPose.offsetAndRotation(-5F, 1.6F, -1.7F, 0F, 0F, -0.15708F));
        hind_thigh_right.addOrReplaceChild("pearl2_right", CubeListBuilder.create()
                .texOffs(242, 92).addBox(-3F, 0F, 0F, 3F, 3F, 4F) // egg
                , PartPose.offsetAndRotation(-9F, 1.6F, -1.7F, 0F, 0F, -0.15708F));
        PartDefinition hind_shin_right = hind_thigh_right.addOrReplaceChild("hind_shin_right", CubeListBuilder.create()
                .texOffs(136, 118).addBox(-17F, -2F, -2F, 18F, 4F, 4F) // shin
                .texOffs(186, 109).addBox(-4.8F, -2.6F, -2.5F, 6F, 5F, 5F) // cuff
                , PartPose.offsetAndRotation(-14F, 0F, 0F, 0F, 0F, -1.47492F));
        hind_shin_right.addOrReplaceChild("hind_barb_right", CubeListBuilder.create()
                .texOffs(118, 119).addBox(-6F, 0F, 0F, 6F, 2F, 3F) // edge2
                , PartPose.offsetAndRotation(-10F, -1.9F, -1.5F, 0F, 0F, 0.45379F));
        hind_shin_right.addOrReplaceChild("hind_foot_right", CubeListBuilder.create()
                .texOffs(38, 119).addBox(-5F, -1.5F, -1.5F, 7F, 3F, 3F) // toe
                .texOffs(242, 99).addBox(-8F, -0.7F, -1F, 4F, 2F, 2F) // claw
                , PartPose.offsetAndRotation(-18F, 0F, 0F, 0F, 0F, 1.08051F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
