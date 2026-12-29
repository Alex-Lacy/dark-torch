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
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));

        hem.addOrReplaceChild("cloth11_r1",
                CubeListBuilder.create()
                        .texOffs(238, 0).addBox(-2.5F, -8.5F, -2.0F, 5.0F, 17.0F, 4.0F),
                PartPose.offsetAndRotation(-7.4359F, -9.5F, 5.3576F, 0.2404F, 5.5552F, 0.4441F));

        hem.addOrReplaceChild("cloth10_r1",
                CubeListBuilder.create()
                        .texOffs(48, 69).addBox(-2.5F, -5.5F, -2.0F, 5.0F, 11.0F, 4.0F),
                PartPose.offsetAndRotation(-10.8497F, -8.5F, 1.2092F, 0.0543F, 4.8608F, 0.5871F));

        hem.addOrReplaceChild("cloth9_r1",
                CubeListBuilder.create()
                        .texOffs(238, 21).addBox(-2.5F, -8.0F, -2.0F, 5.0F, 16.0F, 4.0F),
                PartPose.offsetAndRotation(-9.6563F, -8.0F, -3.5048F, -0.1573F, 4.1664F, 0.5371F));

        hem.addOrReplaceChild("cloth8_r1",
                CubeListBuilder.create()
                        .texOffs(0, 35).addBox(-2.5F, -6.5F, -2.0F, 5.0F, 13.0F, 4.0F),
                PartPose.offsetAndRotation(-4.414F, -10.5F, -6.5794F, -0.2953F, 3.472F, 0.3175F));

        hem.addOrReplaceChild("cloth7_r1",
                CubeListBuilder.create()
                        .texOffs(42, 186).addBox(-2.5F, -9.0F, -2.0F, 5.0F, 12.0F, 4.0F)
                        .texOffs(42, 140).addBox(-2.25F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(2.4252F, -10.0F, -6.5766F, -0.2952F, 2.7776F, 0.0311F));

        hem.addOrReplaceChild("cloth6_r1",
                CubeListBuilder.create()
                        .texOffs(204, 27).addBox(-2.5F, -7.5F, -2.0F, 5.0F, 15.0F, 4.0F),
                PartPose.offsetAndRotation(7.6622F, -9.5F, -3.4976F, -0.157F, 2.0832F, -0.1883F));

        hem.addOrReplaceChild("cloth5_r1",
                CubeListBuilder.create()
                        .texOffs(38, 50).addBox(-2.5F, -6.0F, -2.0F, 5.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(8.8476F, -9.0F, 1.2174F, 0.0546F, 1.3888F, -0.238F));

        hem.addOrReplaceChild("cloth4_r1",
                CubeListBuilder.create()
                        .texOffs(0, 186).addBox(-2.5F, -9.5F, -2.0F, 5.0F, 15.0F, 4.0F)
                        .texOffs(0, 140).addBox(-0.75F, 2.5F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offsetAndRotation(5.4269F, -9.5F, 5.3629F, 0.2407F, 0.6944F, -0.0947F));

        hem.addOrReplaceChild("cloth3_r1",
                CubeListBuilder.create()
                        .texOffs(40, 32).addBox(-2.5F, -7.0F, -2.0F, 5.0F, 14.0F, 4.0F),
                PartPose.offsetAndRotation(-1.0F, -9.0F, 7.0F, 0.3142F, 0.0F, 0.1745F));

        hem.addOrReplaceChild("cloth2_r1",
                CubeListBuilder.create()
                        .texOffs(128, 54).addBox(-5.0F, -6.0F, -4.5F, 10.0F, 12.0F, 9.0F),
                PartPose.offsetAndRotation(4.0F, -8.0F, -3.0F, -0.2793F, 0.0F, -0.4712F));

        hem.addOrReplaceChild("cloth1_r1",
                CubeListBuilder.create()
                        .texOffs(208, 69).addBox(-5.5F, -5.0F, -5.0F, 11.0F, 10.0F, 10.0F),
                PartPose.offsetAndRotation(-5.0F, -6.0F, 3.0F, 0.2443F, 0.0F, 0.4189F));

        hem.addOrReplaceChild("cloth0_r1",
                CubeListBuilder.create()
                        .texOffs(148, 27).addBox(-8.0F, -7.5F, -6.0F, 16.0F, 15.0F, 12.0F),
                PartPose.offsetAndRotation(-2.0F, -11.0F, 1.0F, 0.1571F, 0.0F, -0.2443F));

        PartDefinition chest = hem.addOrReplaceChild("chest",
                CubeListBuilder.create(),
                PartPose.offset(0F, -15F, 0F));

        chest.addOrReplaceChild("cloth45_r1",
                CubeListBuilder.create()
                        .texOffs(66, 0).addBox(-2.5F, -12.5F, -2.0F, 5.0F, 25.0F, 4.0F),
                PartPose.offsetAndRotation(6.0F, -25.0F, 9.0F, 0.1222F, 0.0F, -0.3491F));

        chest.addOrReplaceChild("cloth44_r1",
                CubeListBuilder.create()
                        .texOffs(118, 91).addBox(-7.5F, -3.5F, -6.0F, 15.0F, 7.0F, 12.0F),
                PartPose.offsetAndRotation(10.0F, -34.0F, 0.0F, 0.0F, 0.0F, 0.5061F));

        chest.addOrReplaceChild("cloth43_r1",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-3.5F, -13.0F, -3.0F, 7.0F, 26.0F, 6.0F),
                PartPose.offsetAndRotation(10.0F, -21.0F, 6.0F, 0.0873F, 0.0F, 0.2443F));

        chest.addOrReplaceChild("cloth27_r1",
                CubeListBuilder.create()
                        .texOffs(66, 0).addBox(-2.5F, -12.5F, -2.0F, 5.0F, 25.0F, 4.0F),
                PartPose.offsetAndRotation(-6.0F, -25.0F, 9.0F, 0.1222F, 0.0F, 0.3491F));

        chest.addOrReplaceChild("cloth26_r1",
                CubeListBuilder.create()
                        .texOffs(118, 91).addBox(-7.5F, -3.5F, -6.0F, 15.0F, 7.0F, 12.0F),
                PartPose.offsetAndRotation(-10.0F, -34.0F, 0.0F, 0.0F, 0.0F, -0.5061F));

        chest.addOrReplaceChild("cloth25_r1",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-3.5F, -13.0F, -3.0F, 7.0F, 26.0F, 6.0F),
                PartPose.offsetAndRotation(-10.0F, -21.0F, 6.0F, 0.0873F, 0.0F, -0.2443F));

        chest.addOrReplaceChild("cloth24_r1",
                CubeListBuilder.create()
                        .texOffs(172, 91).addBox(-12.0F, -3.0F, -5.0F, 24.0F, 6.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, -33.0F, 1.3F, 0.0F, 0.0F, 0.0524F));

        chest.addOrReplaceChild("cloth23_r1",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.5F, -15.0F, -2.5F, 15.0F, 30.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -19.0F, 5.0F, 0.0F, 0.0F, -0.0698F));

        chest.addOrReplaceChild("cloth22_r1",
                CubeListBuilder.create()
                        .texOffs(204, 46).addBox(-6.0F, -7.0F, -4.5F, 12.0F, 14.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, -4.0F, 2.0F, 0.0F, 0.0F, 0.2094F));

        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create(),
                PartPose.offset(0F, -34F, -2F));

        head.addOrReplaceChild("cloth21_r1",
                CubeListBuilder.create()
                        .texOffs(84, 33).addBox(-3.5F, -7.0F, -2.0F, 7.0F, 14.0F, 4.0F),
                PartPose.offsetAndRotation(-2.0F, 0.0F, 6.0F, -0.384F, 0.0F, -0.4189F));

        head.addOrReplaceChild("cloth20_r1",
                CubeListBuilder.create()
                        .texOffs(58, 49).addBox(-2.5F, -6.5F, -3.5F, 5.0F, 13.0F, 7.0F),
                PartPose.offsetAndRotation(5.0F, 0.0F, 3.0F, -0.192F, 0.0F, -0.6458F));

        head.addOrReplaceChild("cloth19_r1",
                CubeListBuilder.create()
                        .texOffs(18, 35).addBox(-1.5F, -6.5F, -3.5F, 3.0F, 13.0F, 7.0F),
                PartPose.offsetAndRotation(-8.0F, -4.0F, -2.0F, 0.2967F, 0.0F, -0.2269F));

        head.addOrReplaceChild("cloth18_r1",
                CubeListBuilder.create()
                        .texOffs(116, 32).addBox(-2.0F, -7.0F, -3.0F, 4.0F, 14.0F, 6.0F),
                PartPose.offsetAndRotation(3.0F, -4.0F, -4.0F, 0.3316F, 0.0F, -0.4363F));

        head.addOrReplaceChild("void17_r1",
                CubeListBuilder.create()
                        .texOffs(48, 84).addBox(-4.0F, -4.5F, -2.0F, 8.0F, 9.0F, 4.0F),
                PartPose.offsetAndRotation(-3.0F, -6.0F, -6.0F, 0.1396F, 0.0F, -0.1745F));

        head.addOrReplaceChild("cloth16_r1",
                CubeListBuilder.create()
                        .texOffs(0, 89).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(-5.0F, -11.0F, -12.0F, -0.2443F, 0.0F, -0.3142F));

        head.addOrReplaceChild("cloth15_r1",
                CubeListBuilder.create()
                        .texOffs(38, 97).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F),
                PartPose.offsetAndRotation(-6.0F, -15.0F, -10.0F, -0.2443F, 0.0F, 0.3665F));

        head.addOrReplaceChild("cloth14_r1",
                CubeListBuilder.create()
                        .texOffs(72, 96).addBox(-3.5F, -2.5F, -4.0F, 7.0F, 5.0F, 8.0F),
                PartPose.offsetAndRotation(-6.0F, -15.0F, -6.0F, 0.5934F, 0.0F, -0.3142F));

        head.addOrReplaceChild("cloth13_r1",
                CubeListBuilder.create()
                        .texOffs(78, 77).addBox(-5.0F, -4.5F, -5.0F, 10.0F, 9.0F, 10.0F),
                PartPose.offsetAndRotation(-4.0F, -11.0F, -3.0F, 0.4538F, 0.0F, -0.5061F));

        head.addOrReplaceChild("cloth12_r1",
                CubeListBuilder.create()
                        .texOffs(0, 66).addBox(-6.5F, -6.0F, -5.5F, 13.0F, 12.0F, 11.0F),
                PartPose.offsetAndRotation(-1.0F, -5.0F, 0.0F, 0.3316F, 0.0F, -0.2967F));

        PartDefinition rib_0 = chest.addOrReplaceChild("rib_0",
                CubeListBuilder.create()
                        .texOffs(0, 99).addBox(-12.0F, -1.5F, -1.0F, 12.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-2F, -29F, 1F, 0F, 0F, -0.17453F));

        rib_0.addOrReplaceChild("lip63_r1",
                CubeListBuilder.create()
                        .texOffs(28, 107).addBox(-4.0F, -1.0F, -1.5F, 8.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(-6.0F, 1.0F, -9.0F, 0.0F, 0.2094F, 0.4363F));

        rib_0.addOrReplaceChild("bone62_r1",
                CubeListBuilder.create()
                        .texOffs(0, 106).addBox(-1.5F, -1.5F, -5.5F, 3.0F, 3.0F, 11.0F),
                PartPose.offsetAndRotation(-9.0F, 1.0F, -4.0F, 0.0F, -0.1745F, -0.1571F));

        PartDefinition flame_0 = chest.addOrReplaceChild("flame_0",
                CubeListBuilder.create()
                        .texOffs(102, 96).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(-6F, -26F, -4F));

        flame_0.addOrReplaceChild("tip65_r1",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(1.5F, -5.65F, -5.0F, 0.0F, 0.0F, -0.3316F));

        PartDefinition rib_1 = chest.addOrReplaceChild("rib_1",
                CubeListBuilder.create()
                        .texOffs(0, 99).addBox(0.0F, -1.5F, -1.0F, 12.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(2F, -29F, 1F, 0F, 0F, 0.17453F));

        rib_1.addOrReplaceChild("lip68_r1",
                CubeListBuilder.create()
                        .texOffs(28, 107).addBox(-4.0F, -1.0F, -1.5F, 8.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(6.0F, 3.3F, -9.0F, 0.0F, -0.2094F, -0.4363F));

        rib_1.addOrReplaceChild("bone67_r1",
                CubeListBuilder.create()
                        .texOffs(0, 106).addBox(-1.5F, -1.5F, -5.5F, 3.0F, 3.0F, 11.0F),
                PartPose.offsetAndRotation(9.0F, 1.0F, -4.0F, 0.0F, 0.1745F, 0.1571F));

        PartDefinition flame_1 = chest.addOrReplaceChild("flame_1",
                CubeListBuilder.create()
                        .texOffs(102, 96).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(6F, -26F, -4F));

        flame_1.addOrReplaceChild("tip70_r1",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-0.5F, -3.35F, -5.0F, 0.0F, 0.0F, 0.3316F));

        PartDefinition rib_2 = chest.addOrReplaceChild("rib_2",
                CubeListBuilder.create()
                        .texOffs(0, 99).addBox(-12.0F, -1.5F, -1.0F, 12.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-2F, -22F, 1F, 0F, 0F, -0.17453F));

        rib_2.addOrReplaceChild("lip73_r1",
                CubeListBuilder.create()
                        .texOffs(28, 107).addBox(-4.0F, -1.0F, -1.5F, 8.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(-9.0F, 0.49F, -9.0F, 0.0F, 0.2094F, 0.4363F));

        rib_2.addOrReplaceChild("bone72_r1",
                CubeListBuilder.create()
                        .texOffs(0, 106).addBox(-1.5F, -1.5F, -5.5F, 3.0F, 3.0F, 11.0F),
                PartPose.offsetAndRotation(-12.0F, 1.0F, -4.0F, 0.0F, -0.1745F, -0.1571F));

        PartDefinition flame_2 = chest.addOrReplaceChild("flame_2",
                CubeListBuilder.create()
                        .texOffs(102, 96).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(-6F, -19F, -4F));

        flame_2.addOrReplaceChild("tip75_r1",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-1.5F, -5.65F, -5.0F, 0.0F, 0.0F, -0.3316F));

        PartDefinition rib_3 = chest.addOrReplaceChild("rib_3",
                CubeListBuilder.create()
                        .texOffs(0, 99).addBox(0.0F, -1.5F, -1.0F, 12.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(2F, -22F, 1F, 0F, 0F, 0.17453F));

        rib_3.addOrReplaceChild("lip78_r1",
                CubeListBuilder.create()
                        .texOffs(28, 107).addBox(-4.0F, -1.0F, -1.5F, 8.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(9.0F, 2.79F, -9.0F, 0.0F, -0.2094F, -0.4363F));

        rib_3.addOrReplaceChild("bone77_r1",
                CubeListBuilder.create()
                        .texOffs(0, 106).addBox(-1.5F, -1.5F, -5.5F, 3.0F, 3.0F, 11.0F),
                PartPose.offsetAndRotation(12.0F, 1.0F, -4.0F, 0.0F, 0.1745F, 0.1571F));

        PartDefinition flame_3 = chest.addOrReplaceChild("flame_3",
                CubeListBuilder.create()
                        .texOffs(102, 96).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(6F, -19F, -4F));

        flame_3.addOrReplaceChild("tip80_r1",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(2.5F, -3.35F, -5.0F, 0.0F, 0.0F, 0.3316F));

        PartDefinition rib_4 = chest.addOrReplaceChild("rib_4",
                CubeListBuilder.create()
                        .texOffs(0, 99).addBox(-12.0F, -1.5F, -1.0F, 12.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-2F, -15F, 1F, 0F, 0F, -0.17453F));

        rib_4.addOrReplaceChild("lip83_r1",
                CubeListBuilder.create()
                        .texOffs(28, 107).addBox(-4.0F, -1.0F, -1.5F, 8.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(-8.0F, 0.66F, -9.0F, 0.0F, 0.2094F, 0.4363F));

        rib_4.addOrReplaceChild("bone82_r1",
                CubeListBuilder.create()
                        .texOffs(0, 106).addBox(-1.5F, -1.5F, -5.5F, 3.0F, 3.0F, 11.0F),
                PartPose.offsetAndRotation(-11.0F, 1.0F, -4.0F, 0.0F, -0.1745F, -0.1571F));

        PartDefinition flame_4 = chest.addOrReplaceChild("flame_4",
                CubeListBuilder.create()
                        .texOffs(102, 96).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(-6F, -12F, -4F));

        flame_4.addOrReplaceChild("tip85_r1",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-0.5F, -5.65F, -5.0F, 0.0F, 0.0F, -0.3316F));

        PartDefinition rib_5 = chest.addOrReplaceChild("rib_5",
                CubeListBuilder.create()
                        .texOffs(0, 99).addBox(0.0F, -1.5F, -1.0F, 12.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(2F, -15F, 1F, 0F, 0F, 0.17453F));

        rib_5.addOrReplaceChild("lip88_r1",
                CubeListBuilder.create()
                        .texOffs(28, 107).addBox(-4.0F, -1.0F, -1.5F, 8.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(8.0F, 2.96F, -9.0F, 0.0F, -0.2094F, -0.4363F));

        rib_5.addOrReplaceChild("bone87_r1",
                CubeListBuilder.create()
                        .texOffs(0, 106).addBox(-1.5F, -1.5F, -5.5F, 3.0F, 3.0F, 11.0F),
                PartPose.offsetAndRotation(11.0F, 1.0F, -4.0F, 0.0F, 0.1745F, 0.1571F));

        PartDefinition flame_5 = chest.addOrReplaceChild("flame_5",
                CubeListBuilder.create()
                        .texOffs(102, 96).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(6F, -12F, -4F));

        flame_5.addOrReplaceChild("tip90_r1",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(1.5F, -3.35F, -5.0F, 0.0F, 0.0F, 0.3316F));

        PartDefinition rib_6 = chest.addOrReplaceChild("rib_6",
                CubeListBuilder.create()
                        .texOffs(0, 99).addBox(-12.0F, -1.5F, -1.0F, 12.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-2F, -8F, 1F, 0F, 0F, -0.17453F));

        rib_6.addOrReplaceChild("lip93_r1",
                CubeListBuilder.create()
                        .texOffs(28, 107).addBox(-4.0F, -1.0F, -1.5F, 8.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(-5.0F, 1.17F, -9.0F, 0.0F, 0.2094F, 0.4363F));

        rib_6.addOrReplaceChild("bone92_r1",
                CubeListBuilder.create()
                        .texOffs(0, 106).addBox(-1.5F, -1.5F, -5.5F, 3.0F, 3.0F, 11.0F),
                PartPose.offsetAndRotation(-8.0F, 1.0F, -4.0F, 0.0F, -0.1745F, -0.1571F));

        PartDefinition flame_6 = chest.addOrReplaceChild("flame_6",
                CubeListBuilder.create()
                        .texOffs(102, 96).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(-6F, -5F, -4F));

        flame_6.addOrReplaceChild("tip95_r1",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(2.5F, -5.65F, -5.0F, 0.0F, 0.0F, -0.3316F));

        PartDefinition rib_7 = chest.addOrReplaceChild("rib_7",
                CubeListBuilder.create()
                        .texOffs(0, 99).addBox(0.0F, -1.5F, -1.0F, 12.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(2F, -8F, 1F, 0F, 0F, 0.17453F));

        rib_7.addOrReplaceChild("lip98_r1",
                CubeListBuilder.create()
                        .texOffs(28, 107).addBox(-4.0F, -1.0F, -1.5F, 8.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(5.0F, 3.47F, -9.0F, 0.0F, -0.2094F, -0.4363F));

        rib_7.addOrReplaceChild("bone97_r1",
                CubeListBuilder.create()
                        .texOffs(0, 106).addBox(-1.5F, -1.5F, -5.5F, 3.0F, 3.0F, 11.0F),
                PartPose.offsetAndRotation(8.0F, 1.0F, -4.0F, 0.0F, 0.1745F, 0.1571F));

        PartDefinition flame_7 = chest.addOrReplaceChild("flame_7",
                CubeListBuilder.create()
                        .texOffs(102, 96).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(6F, -5F, -4F));

        flame_7.addOrReplaceChild("tip100_r1",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-1.5F, -3.35F, -5.0F, 0.0F, 0.0F, 0.3316F));

        PartDefinition arm_left = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(17F, -31F, 0F, -0.17453F, 0F, -0.27925F));

        arm_left.addOrReplaceChild("cloth50_r1",
                CubeListBuilder.create()
                        .texOffs(66, 29).addBox(-2.0F, -7.5F, -2.5F, 4.0F, 15.0F, 5.0F),
                PartPose.offsetAndRotation(3.0F, 16.0F, 3.3F, 0.0F, 0.0F, 0.2094F));

        arm_left.addOrReplaceChild("cloth49_r1",
                CubeListBuilder.create()
                        .texOffs(84, 218).addBox(-2.5F, -9.0F, -2.0F, 5.0F, 15.0F, 4.0F)
                        .texOffs(84, 164).addBox(-2.25F, 3.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(3.0F, 9.0F, -4.0F, 0.1571F, 0.0F, 0.2269F));

        arm_left.addOrReplaceChild("cloth48_r1",
                CubeListBuilder.create()
                        .texOffs(42, 218).addBox(-2.5F, -9.0F, -4.5F, 5.0F, 12.0F, 9.0F)
                        .texOffs(42, 164).addBox(-0.75F, 0.0F, -4.0F, 3.0F, 9.0F, 8.0F),
                PartPose.offsetAndRotation(5.0F, 6.0F, 1.0F, 0.0F, 0.0F, -0.2094F));

        arm_left.addOrReplaceChild("cloth47_r1",
                CubeListBuilder.create()
                        .texOffs(82, 52).addBox(-5.5F, -6.5F, -6.0F, 11.0F, 13.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.4712F));

        arm_left.addOrReplaceChild("cloth46_r1",
                CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-4.0F, -12.5F, -4.0F, 8.0F, 25.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0698F));

        PartDefinition fore_left = arm_left.addOrReplaceChild("fore_left",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 21F, 0F, -0.41888F, 0F, 0.20944F));

        fore_left.addOrReplaceChild("cloth54_r1",
                CubeListBuilder.create()
                        .texOffs(168, 218).addBox(-2.5F, -8.0F, -2.0F, 5.0F, 11.0F, 4.0F)
                        .texOffs(168, 164).addBox(-2.25F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offsetAndRotation(-3.0F, 17.0F, -4.0F, -0.1571F, 0.0F, 0.2094F));

        fore_left.addOrReplaceChild("cloth53_r1",
                CubeListBuilder.create()
                        .texOffs(126, 218).addBox(-2.5F, -9.5F, -4.0F, 5.0F, 15.0F, 8.0F)
                        .texOffs(126, 164).addBox(-0.5F, 5.5F, -3.0F, 3.0F, 4.0F, 7.0F),
                PartPose.offsetAndRotation(4.0F, 13.0F, 2.0F, 0.0F, 0.0F, -0.2269F));

        fore_left.addOrReplaceChild("cloth52_r1",
                CubeListBuilder.create()
                        .texOffs(166, 69).addBox(-5.5F, -6.0F, -5.0F, 11.0F, 12.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

        fore_left.addOrReplaceChild("cloth51_r1",
                CubeListBuilder.create()
                        .texOffs(116, 0).addBox(-4.0F, -12.0F, -4.0F, 8.0F, 24.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, -0.0873F));

        PartDefinition claw_left = fore_left.addOrReplaceChild("claw_left",
                CubeListBuilder.create(),
                PartPose.offset(0F, 26F, 0F));

        claw_left.addOrReplaceChild("cloth60_r1",
                CubeListBuilder.create()
                        .texOffs(240, 89).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(2.0F, 10.0F, 2.25F, 0.0F, 0.0F, 0.4538F));

        claw_left.addOrReplaceChild("cloth59_r1",
                CubeListBuilder.create()
                        .texOffs(66, 69).addBox(-1.5F, -5.5F, -1.5F, 3.0F, 11.0F, 3.0F),
                PartPose.offsetAndRotation(2.0F, 4.0F, 2.0F, 0.0F, 0.0F, -0.1571F));

        claw_left.addOrReplaceChild("cloth58_r1",
                CubeListBuilder.create()
                        .texOffs(12, 89).addBox(-1.0F, -3.0F, -1.5F, 2.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(4.0F, 10.0F, -2.3F, 0.0F, 0.0F, 0.6458F));

        claw_left.addOrReplaceChild("cloth57_r1",
                CubeListBuilder.create()
                        .texOffs(128, 75).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 10.0F, 4.0F),
                PartPose.offsetAndRotation(4.0F, 4.0F, -2.3F, 0.0F, 0.0F, -0.2094F));

        claw_left.addOrReplaceChild("cloth56_r1",
                CubeListBuilder.create()
                        .texOffs(12, 89).addBox(-1.0F, -3.0F, -1.5F, 2.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(-5.0F, 9.0F, -1.0F, 0.0F, 0.0F, -0.5585F));

        claw_left.addOrReplaceChild("cloth55_r1",
                CubeListBuilder.create()
                        .texOffs(144, 75).addBox(-1.5F, -4.5F, -2.0F, 3.0F, 9.0F, 4.0F),
                PartPose.offsetAndRotation(-5.0F, 3.0F, -1.0F, 0.0F, 0.0F, 0.2793F));

        PartDefinition arm_right = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-17F, -31F, 0F, -0.17453F, 0F, 0.27925F));

        arm_right.addOrReplaceChild("cloth32_r1",
                CubeListBuilder.create()
                        .texOffs(66, 29).addBox(-2.0F, -7.5F, -2.5F, 4.0F, 15.0F, 5.0F),
                PartPose.offsetAndRotation(-3.0F, 16.0F, 3.3F, 0.0F, 0.0F, -0.2094F));

        arm_right.addOrReplaceChild("cloth31_r1",
                CubeListBuilder.create()
                        .texOffs(126, 186).addBox(-2.5F, -9.0F, -2.0F, 5.0F, 15.0F, 4.0F)
                        .texOffs(126, 140).addBox(-2.25F, 3.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(-3.0F, 9.0F, -4.0F, 0.1571F, 0.0F, -0.2269F));

        arm_right.addOrReplaceChild("cloth30_r1",
                CubeListBuilder.create()
                        .texOffs(84, 186).addBox(-2.5F, -9.0F, -4.5F, 5.0F, 13.0F, 9.0F)
                        .texOffs(84, 140).addBox(-0.75F, 1.0F, -4.0F, 3.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(-5.0F, 6.0F, 1.0F, 0.0F, 0.0F, 0.2094F));

        arm_right.addOrReplaceChild("cloth29_r1",
                CubeListBuilder.create()
                        .texOffs(82, 52).addBox(-5.5F, -6.5F, -6.0F, 11.0F, 13.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4712F));

        arm_right.addOrReplaceChild("cloth28_r1",
                CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-4.0F, -12.5F, -4.0F, 8.0F, 25.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, -0.0698F));

        PartDefinition fore_right = arm_right.addOrReplaceChild("fore_right",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 21F, 0F, -0.41888F, 0F, -0.20944F));

        fore_right.addOrReplaceChild("cloth36_r1",
                CubeListBuilder.create()
                        .texOffs(0, 218).addBox(-2.5F, -8.0F, -2.0F, 5.0F, 12.0F, 4.0F)
                        .texOffs(0, 164).addBox(-2.25F, 1.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offsetAndRotation(3.0F, 17.0F, -4.0F, -0.1571F, 0.0F, -0.2094F));

        fore_right.addOrReplaceChild("cloth35_r1",
                CubeListBuilder.create()
                        .texOffs(168, 186).addBox(-2.5F, -9.5F, -4.0F, 5.0F, 14.0F, 8.0F)
                        .texOffs(168, 140).addBox(-2.5F, 4.5F, -3.0F, 3.0F, 5.0F, 7.0F),
                PartPose.offsetAndRotation(-4.0F, 13.0F, 2.0F, 0.0F, 0.0F, 0.2269F));

        fore_right.addOrReplaceChild("cloth34_r1",
                CubeListBuilder.create()
                        .texOffs(166, 69).addBox(-5.5F, -6.0F, -5.0F, 11.0F, 12.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, 0.0F, 0.0F, -0.1745F));

        fore_right.addOrReplaceChild("cloth33_r1",
                CubeListBuilder.create()
                        .texOffs(116, 0).addBox(-4.0F, -12.0F, -4.0F, 8.0F, 24.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0873F));

        PartDefinition claw_right = fore_right.addOrReplaceChild("claw_right",
                CubeListBuilder.create(),
                PartPose.offset(0F, 26F, 0F));

        claw_right.addOrReplaceChild("cloth42_r1",
                CubeListBuilder.create()
                        .texOffs(240, 89).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-2.0F, 10.0F, 2.25F, 0.0F, 0.0F, -0.4538F));

        claw_right.addOrReplaceChild("cloth41_r1",
                CubeListBuilder.create()
                        .texOffs(66, 69).addBox(-1.5F, -5.5F, -1.5F, 3.0F, 11.0F, 3.0F),
                PartPose.offsetAndRotation(-2.0F, 4.0F, 2.0F, 0.0F, 0.0F, 0.1571F));

        claw_right.addOrReplaceChild("cloth40_r1",
                CubeListBuilder.create()
                        .texOffs(12, 89).addBox(-1.0F, -3.0F, -1.5F, 2.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(-4.0F, 10.0F, -2.3F, 0.0F, 0.0F, -0.6458F));

        claw_right.addOrReplaceChild("cloth39_r1",
                CubeListBuilder.create()
                        .texOffs(128, 75).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 10.0F, 4.0F),
                PartPose.offsetAndRotation(-4.0F, 4.0F, -2.3F, 0.0F, 0.0F, 0.2094F));

        claw_right.addOrReplaceChild("cloth38_r1",
                CubeListBuilder.create()
                        .texOffs(12, 89).addBox(-1.0F, -3.0F, -1.5F, 2.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(5.0F, 9.0F, -1.0F, 0.0F, 0.0F, 0.5585F));

        claw_right.addOrReplaceChild("cloth37_r1",
                CubeListBuilder.create()
                        .texOffs(144, 75).addBox(-1.5F, -4.5F, -2.0F, 3.0F, 9.0F, 4.0F),
                PartPose.offsetAndRotation(5.0F, 3.0F, -1.0F, 0.0F, 0.0F, -0.2793F));

        PartDefinition drawn = claw_right.addOrReplaceChild("drawn",
                CubeListBuilder.create()
                        .texOffs(22, 89).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(0F, 13F, -1F));

        drawn.addOrReplaceChild("tip102_r1",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.5F, -7.0F, 0.0F, 0.0F, 0.0F, 0.2793F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
