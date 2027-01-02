package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ChariotOfFireModel extends EntityModel<LivingEntityRenderState> {
    public ChariotOfFireModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition chariot = root.addOrReplaceChild("chariot", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
        PartDefinition car = chariot.addOrReplaceChild("car", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10F, 2F, -4F, 20F, 2F, 30F)
                .texOffs(82, 32).addBox(-6F, -14.5F, -6.5F, 12F, 17F, 3F)
                .texOffs(24, 85).addBox(-6.5F, -16F, -7F, 13F, 2F, 4F)
                .texOffs(224, 59).addBox(-4.5F, -11.5F, -8F, 9F, 9F, 2F)
                .texOffs(84, 85).addBox(-6.5F, -1F, -7.5F, 13F, 2F, 3F)
                .texOffs(162, 75).addBox(-14.5F, -1.5F, 7.5F, 29F, 3F, 3F)
                .texOffs(134, 85).addBox(-9F, -12.8F, -3F, 18F, 1F, 2F)
                .texOffs(54, 32).addBox(9F, -7F, -1F, 2F, 10F, 12F)
                .texOffs(112, 32).addBox(9F, -2.5F, 11F, 2F, 5F, 14F)
                .texOffs(100, 0).addBox(8.5F, 3F, -2.5F, 3F, 2F, 29F)
                .texOffs(118, 59).addBox(8.82F, -11.7F, -0.8F, 2F, 12F, 2F)
                .texOffs(118, 59).addBox(8.82F, -11.7F, 20F, 2F, 12F, 2F)
                .texOffs(0, 32).addBox(9F, -12F, -1.23F, 2F, 2F, 25F)
                .texOffs(226, 75).addBox(8.5F, -12.5F, -1.5F, 3F, 3F, 3F)
                .texOffs(226, 75).addBox(8.5F, -12.5F, 19.5F, 3F, 3F, 3F)
                .texOffs(202, 120).addBox(-9F, 3.65F, 20F, 18F, 2F, 2F)
                .texOffs(54, 32).addBox(-11F, -7F, -1F, 2F, 10F, 12F)
                .texOffs(112, 32).addBox(-11F, -2.5F, 11F, 2F, 5F, 14F)
                .texOffs(100, 0).addBox(-11.5F, 3F, -2.5F, 3F, 2F, 29F)
                .texOffs(118, 59).addBox(-10.82F, -11.7F, -0.8F, 2F, 12F, 2F)
                .texOffs(118, 59).addBox(-10.82F, -11.7F, 20F, 2F, 12F, 2F)
                .texOffs(0, 32).addBox(-11F, -12F, -1.23F, 2F, 2F, 25F)
                .texOffs(226, 75).addBox(-11.5F, -12.5F, -1.5F, 3F, 3F, 3F)
                .texOffs(226, 75).addBox(-11.5F, -12.5F, 19.5F, 3F, 3F, 3F)
                .texOffs(202, 120).addBox(-9F, 3.65F, 0F, 18F, 2F, 2F)
                .texOffs(0, 120).addBox(-8F, 3.85F, 3F, 16F, 1F, 16F)
                .texOffs(58, 85).addBox(9F, -15F, 20F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        car.addOrReplaceChild("cheekL", CubeListBuilder.create()
                .texOffs(144, 32).addBox(-3.5F, -7.5F, -1.5F, 7F, 15F, 3F)
                .texOffs(0, 85).addBox(-4F, -9F, -2F, 8F, 2F, 4F),
                PartPose.offsetAndRotation(8F, -5.33F, -3F, 0F, -0.750492F, 0F));
        PartDefinition wheelL = chariot.addOrReplaceChild("wheelL", CubeListBuilder.create()
                .texOffs(20, 75).addBox(-2.5F, -2.5F, -2.5F, 5F, 5F, 5F)
                .texOffs(106, 75).addBox(2F, -2F, -2F, 2F, 4F, 4F),
                PartPose.offsetAndRotation(14F, 0F, 9F, 0F, 0F, 0F));
        wheelL.addOrReplaceChild("rimL0", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        wheelL.addOrReplaceChild("eyeL0", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-2F, -2F, -3F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(4F, -10F, 0F, 0F, 0F, 0F));
        wheelL.addOrReplaceChild("rimL1", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2.16F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.523599F, 0F, 0F));
        wheelL.addOrReplaceChild("rimL2", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.047198F, 0F, 0F));
        wheelL.addOrReplaceChild("eyeL1", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-2F, -2F, -3F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(4F, -5F, -8.660254F, 0F, 0F, 0F));
        wheelL.addOrReplaceChild("rimL3", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2.16F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.570796F, 0F, 0F));
        wheelL.addOrReplaceChild("rimL4", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 2.094395F, 0F, 0F));
        wheelL.addOrReplaceChild("eyeL2", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-2F, -2F, -3F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(4F, 5F, -8.660254F, 0F, 0F, 0F));
        wheelL.addOrReplaceChild("rimL5", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2.16F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 2.617994F, 0F, 0F));
        wheelL.addOrReplaceChild("rimL6", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 3.141593F, 0F, 0F));
        wheelL.addOrReplaceChild("eyeL3", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-2F, -2F, -3F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(4F, 10F, 0F, 0F, 0F, 0F));
        wheelL.addOrReplaceChild("rimL7", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2.16F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 3.665191F, 0F, 0F));
        wheelL.addOrReplaceChild("rimL8", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 4.18879F, 0F, 0F));
        wheelL.addOrReplaceChild("eyeL4", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-2F, -2F, -3F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(4F, 5F, 8.660254F, 0F, 0F, 0F));
        wheelL.addOrReplaceChild("rimL9", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2.16F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 4.712389F, 0F, 0F));
        wheelL.addOrReplaceChild("rimL10", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 5.235988F, 0F, 0F));
        wheelL.addOrReplaceChild("eyeL5", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-2F, -2F, -3F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(4F, -5F, 8.660254F, 0F, 0F, 0F));
        wheelL.addOrReplaceChild("rimL11", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2.16F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 5.759587F, 0F, 0F));
        wheelL.addOrReplaceChild("rayL0", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-1F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.261799F, 0F, 0F));
        wheelL.addOrReplaceChild("rayL1", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-0.88F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.047198F, 0F, 0F));
        wheelL.addOrReplaceChild("rayL2", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-1F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.832596F, 0F, 0F));
        wheelL.addOrReplaceChild("rayL3", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-0.88F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 2.617994F, 0F, 0F));
        wheelL.addOrReplaceChild("rayL4", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-1F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 3.403392F, 0F, 0F));
        wheelL.addOrReplaceChild("rayL5", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-0.88F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 4.18879F, 0F, 0F));
        wheelL.addOrReplaceChild("rayL6", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-1F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 4.974188F, 0F, 0F));
        wheelL.addOrReplaceChild("rayL7", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-0.88F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 5.759587F, 0F, 0F));
        chariot.addOrReplaceChild("wakeL", CubeListBuilder.create()
                .texOffs(62, 59).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 12F)
                .texOffs(178, 59).addBox(-0.3F, 2F, -1F, 2F, 2F, 10F),
                PartPose.offsetAndRotation(14F, -6F, 17F, 0.15708F, 0F, 0F));
        PartDefinition flareL = chariot.addOrReplaceChild("flareL", CubeListBuilder.create()
                .texOffs(154, 96).addBox(-1F, -2.5F, -2F, 2F, 5F, 14F),
                PartPose.offsetAndRotation(16F, -5F, -1F, 0.628319F, 0.366519F, -0.314159F));
        flareL.addOrReplaceChild("spurL", CubeListBuilder.create()
                .texOffs(146, 120).addBox(-0.5F, -1.5F, -1F, 1F, 3F, 10F),
                PartPose.offsetAndRotation(0.9F, 0F, 2F, -0.349066F, 0.087266F, 0F));
        flareL.addOrReplaceChild("fleckL", CubeListBuilder.create()
                .texOffs(64, 120).addBox(-1F, -2F, -1F, 2F, 4F, 12F),
                PartPose.offsetAndRotation(-1.8F, 10F, -5F, -0.244346F, -0.15708F, 0F));
        PartDefinition draftL = car.addOrReplaceChild("draftL", CubeListBuilder.create()
                .texOffs(0, 96).addBox(-2F, -2.5F, -18.5F, 4F, 5F, 19F),
                PartPose.offsetAndRotation(6F, -3F, -6F, -0.663225F, -0.087266F, 0F));
        draftL.addOrReplaceChild("heartL", CubeListBuilder.create()
                .texOffs(84, 96).addBox(-1.5F, -2F, -13.5F, 3F, 4F, 15F),
                PartPose.offsetAndRotation(-0.5F, 1F, -5F, -0.20944F, 0F, 0F));
        PartDefinition crestL = draftL.addOrReplaceChild("crestL", CubeListBuilder.create()
                .texOffs(118, 120).addBox(-1.63F, -2.5F, -8F, 4F, 5F, 10F),
                PartPose.offsetAndRotation(0F, 0F, -16F, 0.418879F, 0F, 0F));
        PartDefinition curlL = crestL.addOrReplaceChild("curlL", CubeListBuilder.create()
                .texOffs(92, 120).addBox(-1F, -2.5F, -9.5F, 2F, 4F, 11F),
                PartPose.offsetAndRotation(0F, 0F, -5F, 0.453786F, 0F, 0F));
        crestL.addOrReplaceChild("forkL", CubeListBuilder.create()
                .texOffs(168, 120).addBox(-1F, -1F, -7.5F, 2F, 2F, 9F),
                PartPose.offsetAndRotation(-0.6F, 1F, -4F, 0.837758F, 0F, 0F));
        PartDefinition plumeL = crestL.addOrReplaceChild("plumeL", CubeListBuilder.create()
                .texOffs(46, 96).addBox(-1.5F, -2.5F, -2F, 3F, 5F, 16F),
                PartPose.offsetAndRotation(0F, -1F, -4F, 0.733038F, 0.401426F, 0F));
        plumeL.addOrReplaceChild("rakeL", CubeListBuilder.create()
                .texOffs(186, 96).addBox(-0.5F, -1.5F, -1.5F, 1F, 3F, 15F),
                PartPose.offsetAndRotation(0.8F, 1F, 4F, -0.244346F, 0.15708F, 0F));
        draftL.addOrReplaceChild("lickL", CubeListBuilder.create()
                .texOffs(120, 96).addBox(-1F, -2F, -1.5F, 2F, 4F, 15F),
                PartPose.offsetAndRotation(1.6F, -1F, -14F, 0.733038F, 0.174533F, 0F));
        curlL.addOrReplaceChild("emberL", CubeListBuilder.create()
                .texOffs(190, 120).addBox(-0.5F, -1.5F, -1.5F, 1F, 3F, 5F),
                PartPose.offsetAndRotation(0.5F, -1F, -7F, 2.6529F, 0.20944F, 0F));
        car.addOrReplaceChild("cheekR", CubeListBuilder.create()
                .texOffs(144, 32).addBox(-3.5F, -7.5F, -1.5F, 7F, 15F, 3F)
                .texOffs(0, 85).addBox(-4F, -9F, -2F, 8F, 2F, 4F),
                PartPose.offsetAndRotation(-8F, -5.33F, -3F, 0F, 0.750492F, 0F));
        PartDefinition wheelR = chariot.addOrReplaceChild("wheelR", CubeListBuilder.create()
                .texOffs(20, 75).addBox(-2.5F, -2.5F, -2.5F, 5F, 5F, 5F)
                .texOffs(106, 75).addBox(-4F, -2F, -2F, 2F, 4F, 4F),
                PartPose.offsetAndRotation(-14F, 0F, 9F, 0F, 0F, 0F));
        wheelR.addOrReplaceChild("rimR0", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        wheelR.addOrReplaceChild("eyeR0", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-2F, -2F, -3F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(-4F, -10F, 0F, 0F, 0F, 0F));
        wheelR.addOrReplaceChild("rimR1", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-1.84F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.523599F, 0F, 0F));
        wheelR.addOrReplaceChild("rimR2", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.047198F, 0F, 0F));
        wheelR.addOrReplaceChild("eyeR1", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-2F, -2F, -3F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(-4F, -5F, -8.660254F, 0F, 0F, 0F));
        wheelR.addOrReplaceChild("rimR3", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-1.84F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.570796F, 0F, 0F));
        wheelR.addOrReplaceChild("rimR4", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 2.094395F, 0F, 0F));
        wheelR.addOrReplaceChild("eyeR2", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-2F, -2F, -3F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(-4F, 5F, -8.660254F, 0F, 0F, 0F));
        wheelR.addOrReplaceChild("rimR5", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-1.84F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 2.617994F, 0F, 0F));
        wheelR.addOrReplaceChild("rimR6", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 3.141593F, 0F, 0F));
        wheelR.addOrReplaceChild("eyeR3", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-2F, -2F, -3F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(-4F, 10F, 0F, 0F, 0F, 0F));
        wheelR.addOrReplaceChild("rimR7", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-1.84F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 3.665191F, 0F, 0F));
        wheelR.addOrReplaceChild("rimR8", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 4.18879F, 0F, 0F));
        wheelR.addOrReplaceChild("eyeR4", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-2F, -2F, -3F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(-4F, 5F, 8.660254F, 0F, 0F, 0F));
        wheelR.addOrReplaceChild("rimR9", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-1.84F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 4.712389F, 0F, 0F));
        wheelR.addOrReplaceChild("rimR10", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-2F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 5.235988F, 0F, 0F));
        wheelR.addOrReplaceChild("eyeR5", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-2F, -2F, -3F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(-4F, -5F, 8.660254F, 0F, 0F, 0F));
        wheelR.addOrReplaceChild("rimR11", CubeListBuilder.create()
                .texOffs(68, 75).addBox(-1.84F, -11.8F, -3F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 5.759587F, 0F, 0F));
        wheelR.addOrReplaceChild("rayR0", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-1F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.261799F, 0F, 0F));
        wheelR.addOrReplaceChild("rayR1", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-0.88F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.047198F, 0F, 0F));
        wheelR.addOrReplaceChild("rayR2", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-1F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.832596F, 0F, 0F));
        wheelR.addOrReplaceChild("rayR3", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-0.88F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 2.617994F, 0F, 0F));
        wheelR.addOrReplaceChild("rayR4", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-1F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 3.403392F, 0F, 0F));
        wheelR.addOrReplaceChild("rayR5", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-0.88F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 4.18879F, 0F, 0F));
        wheelR.addOrReplaceChild("rayR6", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-1F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 4.974188F, 0F, 0F));
        wheelR.addOrReplaceChild("rayR7", CubeListBuilder.create()
                .texOffs(40, 75).addBox(-0.88F, -10F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 5.759587F, 0F, 0F));
        chariot.addOrReplaceChild("wakeR", CubeListBuilder.create()
                .texOffs(62, 59).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 12F)
                .texOffs(178, 59).addBox(-1.7F, 2F, -1F, 2F, 2F, 10F),
                PartPose.offsetAndRotation(-14F, -6F, 17F, 0.15708F, 0F, 0F));
        PartDefinition flareR = chariot.addOrReplaceChild("flareR", CubeListBuilder.create()
                .texOffs(154, 96).addBox(-1F, -2.5F, -2F, 2F, 5F, 14F),
                PartPose.offsetAndRotation(-16F, -5F, -1F, 0.628319F, -0.366519F, 0.314159F));
        flareR.addOrReplaceChild("spurR", CubeListBuilder.create()
                .texOffs(146, 120).addBox(-0.5F, -1.5F, -1F, 1F, 3F, 10F),
                PartPose.offsetAndRotation(-0.9F, 0F, 2F, -0.349066F, -0.087266F, 0F));
        flareR.addOrReplaceChild("fleckR", CubeListBuilder.create()
                .texOffs(64, 120).addBox(-1F, -2F, -1F, 2F, 4F, 12F),
                PartPose.offsetAndRotation(1.8F, 10F, -5F, -0.244346F, 0.15708F, 0F));
        PartDefinition draftR = car.addOrReplaceChild("draftR", CubeListBuilder.create()
                .texOffs(0, 96).addBox(-2F, -2.5F, -18.5F, 4F, 5F, 19F),
                PartPose.offsetAndRotation(-6F, -3F, -6F, -0.663225F, 0.087266F, 0F));
        draftR.addOrReplaceChild("heartR", CubeListBuilder.create()
                .texOffs(84, 96).addBox(-1.5F, -2F, -13.5F, 3F, 4F, 15F),
                PartPose.offsetAndRotation(0.5F, 1F, -5F, -0.20944F, 0F, 0F));
        PartDefinition crestR = draftR.addOrReplaceChild("crestR", CubeListBuilder.create()
                .texOffs(118, 120).addBox(-2.37F, -2.5F, -8F, 4F, 5F, 10F),
                PartPose.offsetAndRotation(0F, 0F, -16F, 0.418879F, 0F, 0F));
        PartDefinition curlR = crestR.addOrReplaceChild("curlR", CubeListBuilder.create()
                .texOffs(92, 120).addBox(-1F, -2.5F, -9.5F, 2F, 4F, 11F),
                PartPose.offsetAndRotation(0F, 0F, -5F, 0.453786F, 0F, 0F));
        crestR.addOrReplaceChild("forkR", CubeListBuilder.create()
                .texOffs(168, 120).addBox(-1F, -1F, -7.5F, 2F, 2F, 9F),
                PartPose.offsetAndRotation(0.6F, 1F, -4F, 0.837758F, 0F, 0F));
        PartDefinition plumeR = crestR.addOrReplaceChild("plumeR", CubeListBuilder.create()
                .texOffs(46, 96).addBox(-1.5F, -2.5F, -2F, 3F, 5F, 16F),
                PartPose.offsetAndRotation(0F, -1F, -4F, 0.733038F, -0.401426F, 0F));
        plumeR.addOrReplaceChild("rakeR", CubeListBuilder.create()
                .texOffs(186, 96).addBox(-0.5F, -1.5F, -1.5F, 1F, 3F, 15F),
                PartPose.offsetAndRotation(-0.8F, 1F, 4F, -0.244346F, -0.15708F, 0F));
        draftR.addOrReplaceChild("lickR", CubeListBuilder.create()
                .texOffs(120, 96).addBox(-1F, -2F, -1.5F, 2F, 4F, 15F),
                PartPose.offsetAndRotation(-1.6F, -1F, -14F, 0.733038F, -0.174533F, 0F));
        curlR.addOrReplaceChild("emberR", CubeListBuilder.create()
                .texOffs(190, 120).addBox(-0.5F, -1.5F, -1.5F, 1F, 3F, 5F),
                PartPose.offsetAndRotation(-0.5F, -1F, -7F, 2.6529F, -0.20944F, 0F));
        PartDefinition gun = car.addOrReplaceChild("gun", CubeListBuilder.create()
                .texOffs(48, 75).addBox(-2.5F, -2F, -2.5F, 5F, 4F, 5F)
                .texOffs(124, 85).addBox(-4.5F, -0.5F, 0F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(10F, -16F, 21F, 0F, 0F, 0F));
        gun.addOrReplaceChild("barrel", CubeListBuilder.create()
                .texOffs(202, 59).addBox(-1.5F, -1.5F, -10F, 3F, 3F, 8F)
                .texOffs(148, 75).addBox(-2F, -2F, -11.5F, 4F, 4F, 3F)
                .texOffs(116, 85).addBox(-1F, -1F, -13F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
