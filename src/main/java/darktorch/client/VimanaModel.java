package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class VimanaModel extends EntityModel<LivingEntityRenderState> {
    public VimanaModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("hull", CubeListBuilder.create()
                .texOffs(0, 39).addBox(-12F, 6F, -28F, 24F, 2F, 28F)
                .texOffs(156, 0).addBox(-11F, 8F, -28F, 22F, 5F, 28F)
                .texOffs(0, 69).addBox(-12F, 13F, -28F, 24F, 1F, 28F)
                .texOffs(156, 33).addBox(-9F, 14F, -28F, 18F, 3F, 28F)
                .texOffs(104, 64).addBox(-7.5F, 17F, -28F, 15F, 1F, 28F)
                .texOffs(0, 39).addBox(-12F, 6F, 0F, 24F, 2F, 28F)
                .texOffs(156, 0).addBox(-11F, 8F, 0F, 22F, 5F, 28F)
                .texOffs(0, 69).addBox(-12F, 13F, 0F, 24F, 1F, 28F)
                .texOffs(156, 33).addBox(-9F, 14F, 0F, 18F, 3F, 28F)
                .texOffs(104, 64).addBox(-7.5F, 17F, 0F, 15F, 1F, 28F)
                .texOffs(190, 83).addBox(10.5F, 3F, -28F, 1F, 1F, 14F)
                .texOffs(142, 124).addBox(10F, 4F, -22F, 2F, 2F, 2F)
                .texOffs(190, 83).addBox(10.5F, 3F, -14F, 1F, 1F, 14F)
                .texOffs(142, 124).addBox(10F, 4F, -8F, 2F, 2F, 2F)
                .texOffs(190, 83).addBox(10.5F, 3F, 0F, 1F, 1F, 14F)
                .texOffs(142, 124).addBox(10F, 4F, 6F, 2F, 2F, 2F)
                .texOffs(190, 83).addBox(10.5F, 3F, 14F, 1F, 1F, 14F)
                .texOffs(142, 124).addBox(10F, 4F, 20F, 2F, 2F, 2F)
                .texOffs(250, 118).addBox(10F, 2F, -27.3F, 2F, 4F, 1F)
                .texOffs(244, 110).addBox(10.15F, 7.5F, -27.8F, 2F, 6F, 2F)
                .texOffs(250, 118).addBox(10F, 2F, -14.5F, 2F, 4F, 1F)
                .texOffs(244, 110).addBox(10.15F, 7.5F, -15F, 2F, 6F, 2F)
                .texOffs(250, 118).addBox(10F, 2F, -0.5F, 2F, 4F, 1F)
                .texOffs(244, 110).addBox(10.15F, 7.5F, -1F, 2F, 6F, 2F)
                .texOffs(250, 118).addBox(10F, 2F, 13.5F, 2F, 4F, 1F)
                .texOffs(244, 110).addBox(10.15F, 7.5F, 13F, 2F, 6F, 2F)
                .texOffs(250, 118).addBox(10F, 2F, 26.3F, 2F, 4F, 1F)
                .texOffs(244, 110).addBox(10.15F, 7.5F, 25.8F, 2F, 6F, 2F)
                .texOffs(168, 110).addBox(12F, 6F, -24.5F, 4F, 2F, 7F)
                .texOffs(16, 124).addBox(12.5F, 4F, -22.5F, 3F, 2F, 3F)
                .texOffs(78, 0).addBox(10.5F, 9F, -17F, 3F, 3F, 36F)
                .texOffs(250, 33).addBox(4.5F, -4F, -32.5F, 1F, 10F, 1F)
                .texOffs(250, 33).addBox(4.5F, -4F, -25.5F, 1F, 10F, 1F)
                .texOffs(250, 33).addBox(4.5F, -4F, 26.9F, 1F, 10F, 1F)
                .texOffs(228, 110).addBox(4.5F, -5F, 26.5F, 1F, 1F, 7F)
                .texOffs(190, 83).addBox(-11.5F, 3F, -28F, 1F, 1F, 14F)
                .texOffs(142, 124).addBox(-12F, 4F, -22F, 2F, 2F, 2F)
                .texOffs(190, 83).addBox(-11.5F, 3F, -14F, 1F, 1F, 14F)
                .texOffs(142, 124).addBox(-12F, 4F, -8F, 2F, 2F, 2F)
                .texOffs(190, 83).addBox(-11.5F, 3F, 0F, 1F, 1F, 14F)
                .texOffs(142, 124).addBox(-12F, 4F, 6F, 2F, 2F, 2F)
                .texOffs(190, 83).addBox(-11.5F, 3F, 14F, 1F, 1F, 14F)
                .texOffs(142, 124).addBox(-12F, 4F, 20F, 2F, 2F, 2F)
                .texOffs(250, 118).addBox(-12F, 2F, -27.3F, 2F, 4F, 1F)
                .texOffs(244, 110).addBox(-12.15F, 7.5F, -27.8F, 2F, 6F, 2F)
                .texOffs(250, 118).addBox(-12F, 2F, -14.5F, 2F, 4F, 1F)
                .texOffs(244, 110).addBox(-12.15F, 7.5F, -15F, 2F, 6F, 2F)
                .texOffs(250, 118).addBox(-12F, 2F, -0.5F, 2F, 4F, 1F)
                .texOffs(244, 110).addBox(-12.15F, 7.5F, -1F, 2F, 6F, 2F)
                .texOffs(250, 118).addBox(-12F, 2F, 13.5F, 2F, 4F, 1F)
                .texOffs(244, 110).addBox(-12.15F, 7.5F, 13F, 2F, 6F, 2F)
                .texOffs(250, 118).addBox(-12F, 2F, 26.3F, 2F, 4F, 1F)
                .texOffs(244, 110).addBox(-12.15F, 7.5F, 25.8F, 2F, 6F, 2F)
                .texOffs(168, 110).addBox(-16F, 6F, -24.5F, 4F, 2F, 7F)
                .texOffs(16, 124).addBox(-15.5F, 4F, -22.5F, 3F, 2F, 3F)
                .texOffs(78, 0).addBox(-13.5F, 9F, -17F, 3F, 3F, 36F)
                .texOffs(250, 33).addBox(-5.5F, -4F, -32.5F, 1F, 10F, 1F)
                .texOffs(250, 33).addBox(-5.5F, -4F, -25.5F, 1F, 10F, 1F)
                .texOffs(250, 33).addBox(-5.5F, -4F, 26.9F, 1F, 10F, 1F)
                .texOffs(228, 110).addBox(-5.5F, -5F, 26.5F, 1F, 1F, 7F)
                .texOffs(114, 132).addBox(-10F, 3.5F, 25.5F, 20F, 1F, 1F)
                .texOffs(190, 110).addBox(-6.5F, 6F, -34F, 13F, 2F, 6F)
                .texOffs(214, 98).addBox(-6F, 8F, -34F, 12F, 6F, 6F)
                .texOffs(230, 124).addBox(-4.5F, 14F, -32F, 9F, 1F, 4F)
                .texOffs(62, 125).addBox(-2.5F, 4F, -31F, 5F, 2F, 2F)
                .texOffs(128, 128).addBox(-2F, 2F, -31F, 4F, 2F, 2F)
                .texOffs(0, 98).addBox(-7.5F, -5F, -34.5F, 15F, 1F, 12F)
                .texOffs(172, 98).addBox(-5.5F, -7F, -33.5F, 11F, 2F, 10F)
                .texOffs(54, 110).addBox(-4.5F, -8F, -32.5F, 9F, 1F, 8F)
                .texOffs(32, 118).addBox(-3F, -10F, -31F, 6F, 2F, 5F)
                .texOffs(142, 124).addBox(-1F, -12F, -29.5F, 2F, 2F, 2F)
                .texOffs(198, 130).addBox(-4.5F, -5F, 27.5F, 9F, 1F, 1F)
                .texOffs(92, 108).addBox(-5.5F, 6F, 28F, 11F, 6F, 4F)
                .texOffs(28, 125).addBox(-6.5F, 5F, 28F, 13F, 1F, 4F)
                .texOffs(32, 111).addBox(-3.5F, 8.5F, 32F, 7F, 3F, 4F)
                .texOffs(142, 106).addBox(-4F, -2F, -38.5F, 8F, 6F, 5F)
                .texOffs(152, 117).addBox(-2.5F, 0.5F, -40.5F, 5F, 3F, 3F)
                .texOffs(0, 125).addBox(-1.5F, 2.5F, -40.8F, 3F, 3F, 1F)
                .texOffs(16, 119).addBox(3.5F, 0F, -38.3F, 1F, 2F, 3F)
                .texOffs(16, 119).addBox(-4.5F, 0F, -38.3F, 1F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        // Emerald bed, rim-lit hatch and the four hanging wing-root lamps.
        root.addOrReplaceChild("keel", CubeListBuilder.create()
                .texOffs(0, 136).addBox(-6.5F, 18F, -24F, 13F, 2F, 48F)
                .texOffs(124, 136).addBox(-7.5F, 20F, -7.5F, 15F, 3F, 15F)
                .texOffs(186, 136).addBox(9.5F, 13.7F, -18F, 4F, 6F, 6F)
                .texOffs(186, 136).addBox(9.5F, 13.7F, 12F, 4F, 6F, 6F)
                .texOffs(186, 136).addBox(-13.5F, 13.7F, -18F, 4F, 6F, 6F)
                .texOffs(186, 136).addBox(-13.5F, 13.7F, 12F, 4F, 6F, 6F),
                PartPose.offset(0F, 0F, 0F));

        root.addOrReplaceChild("leftPetal", CubeListBuilder.create()
                .texOffs(0, 190).addBox(-4.5F, -1F, 0F, 9F, 2F, 11F),
                PartPose.offsetAndRotation(4F, 21.6F, 0F, 0.436332F, 1.570796F, 0F));

        root.addOrReplaceChild("leftAftCrown", CubeListBuilder.create()
                .texOffs(42, 190).addBox(-3.5F, -1F, 0F, 7F, 2F, 13F),
                PartPose.offsetAndRotation(3F, 21.4F, 4F, 0.383972F, 0.942478F, 0F));

        root.addOrReplaceChild("leftAftFan", CubeListBuilder.create()
                .texOffs(84, 190).addBox(-3.5F, -1F, 0F, 7F, 2F, 16F),
                PartPose.offsetAndRotation(2.5F, 20.8F, 8F, 0.279253F, 0.593412F, 0F));

        root.addOrReplaceChild("leftAftBud", CubeListBuilder.create()
                .texOffs(132, 190).addBox(-3.5F, -1F, 0F, 7F, 2F, 12F),
                PartPose.offsetAndRotation(3F, 19.8F, 15F, 0.279253F, 0.506145F, 0F));

        root.addOrReplaceChild("leftForeCrown", CubeListBuilder.create()
                .texOffs(42, 190).addBox(-3.5F, -1F, 0F, 7F, 2F, 13F),
                PartPose.offsetAndRotation(3F, 21.4F, -4F, 0.383972F, 2.199115F, 0F));

        root.addOrReplaceChild("leftForeFan", CubeListBuilder.create()
                .texOffs(84, 190).addBox(-3.5F, -1F, 0F, 7F, 2F, 16F),
                PartPose.offsetAndRotation(2.5F, 20.8F, -8F, 0.279253F, 2.548181F, 0F));

        root.addOrReplaceChild("leftForeBud", CubeListBuilder.create()
                .texOffs(132, 190).addBox(-3.5F, -1F, 0F, 7F, 2F, 12F),
                PartPose.offsetAndRotation(3F, 19.8F, -15F, 0.279253F, 2.635447F, 0F));

        root.addOrReplaceChild("sternBloom", CubeListBuilder.create()
                .texOffs(172, 190).addBox(-4.5F, -1F, 0F, 9F, 2F, 22F),
                PartPose.offsetAndRotation(0F, 21.8F, 5F, 0.174533F, 0.000000F, 0F));

        root.addOrReplaceChild("rightPetal", CubeListBuilder.create()
                .texOffs(0, 190).addBox(-4.5F, -1F, 0F, 9F, 2F, 11F),
                PartPose.offsetAndRotation(-4F, 21.6F, 0F, 0.436332F, -1.570796F, 0F));

        root.addOrReplaceChild("rightAftCrown", CubeListBuilder.create()
                .texOffs(42, 190).addBox(-3.5F, -1F, 0F, 7F, 2F, 13F),
                PartPose.offsetAndRotation(-3F, 21.4F, 4F, 0.383972F, -0.942478F, 0F));

        root.addOrReplaceChild("rightAftFan", CubeListBuilder.create()
                .texOffs(84, 190).addBox(-3.5F, -1F, 0F, 7F, 2F, 16F),
                PartPose.offsetAndRotation(-2.5F, 20.8F, 8F, 0.279253F, -0.593412F, 0F));

        root.addOrReplaceChild("rightAftBud", CubeListBuilder.create()
                .texOffs(132, 190).addBox(-3.5F, -1F, 0F, 7F, 2F, 12F),
                PartPose.offsetAndRotation(-3F, 19.8F, 15F, 0.279253F, -0.506145F, 0F));

        root.addOrReplaceChild("rightForeCrown", CubeListBuilder.create()
                .texOffs(42, 190).addBox(-3.5F, -1F, 0F, 7F, 2F, 13F),
                PartPose.offsetAndRotation(-3F, 21.4F, -4F, 0.383972F, -2.199115F, 0F));

        root.addOrReplaceChild("rightForeFan", CubeListBuilder.create()
                .texOffs(84, 190).addBox(-3.5F, -1F, 0F, 7F, 2F, 16F),
                PartPose.offsetAndRotation(-2.5F, 20.8F, -8F, 0.279253F, -2.548181F, 0F));

        root.addOrReplaceChild("rightForeBud", CubeListBuilder.create()
                .texOffs(132, 190).addBox(-3.5F, -1F, 0F, 7F, 2F, 12F),
                PartPose.offsetAndRotation(-3F, 19.8F, -15F, 0.279253F, -2.635447F, 0F));

        root.addOrReplaceChild("prowBloom", CubeListBuilder.create()
                .texOffs(172, 190).addBox(-4.5F, -1F, 0F, 9F, 2F, 22F),
                PartPose.offsetAndRotation(0F, 21.8F, -5F, 0.174533F, 3.141593F, 0F));

        root.addOrReplaceChild("left_gun", CubeListBuilder.create()
                .texOffs(0, 119).addBox(-2F, -2F, -2F, 4F, 2F, 4F)
                .texOffs(128, 124).addBox(1.5F, -2.5F, -1F, 5F, 2F, 2F)
                .texOffs(88, 118).addBox(6F, -3F, -1.5F, 1F, 3F, 3F),
                PartPose.offsetAndRotation(14F, 4F, -21F, 0F, 0F, 0F));

        PartDefinition left_wing = root.addOrReplaceChild("left_wing", CubeListBuilder.create(),
                PartPose.offsetAndRotation(13F, 10.5F, 0F, 0F, 0F, 0F));

        PartDefinition left_tip = left_wing.addOrReplaceChild("left_tip", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.3F, -1.5F, -11F, 3F, 3F, 36F),
                PartPose.offsetAndRotation(10F, 0F, 0F, 0F, 0F, 0F));

        left_wing.addOrReplaceChild("leftFan0", CubeListBuilder.create()
                .texOffs(218, 118).addBox(0F, -0.5F, -2.5F, 11F, 1F, 5F)
                .texOffs(140, 129).addBox(0.12F, -1F, -2.59F, 11F, 2F, 1F),
                PartPose.offsetAndRotation(0.2F, 0F, -14F, 0F, -0.523599F, 0F));

        left_tip.addOrReplaceChild("leftFeather0", CubeListBuilder.create()
                .texOffs(96, 118).addBox(0F, -0.5F, -2.5F, 7F, 1F, 5F)
                .texOffs(0, 129).addBox(0.12F, -1F, -2.59F, 7F, 2F, 1F)
                .texOffs(76, 125).addBox(7F, -0.5F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0.4F, 0F, -8F, 0F, -0.523599F, 0F));

        left_wing.addOrReplaceChild("leftFan1", CubeListBuilder.create()
                .texOffs(218, 118).addBox(0F, -0.5F, -2.5F, 11F, 1F, 5F)
                .texOffs(140, 129).addBox(0.12F, -1F, -2.59F, 11F, 2F, 1F),
                PartPose.offsetAndRotation(0.2F, 0F, -8F, 0F, -0.523599F, 0F));

        left_tip.addOrReplaceChild("leftFeather1", CubeListBuilder.create()
                .texOffs(54, 119).addBox(0F, -0.5F, -2.5F, 12F, 1F, 5F)
                .texOffs(230, 129).addBox(0.12F, -1F, -2.59F, 12F, 2F, 1F)
                .texOffs(76, 125).addBox(12F, -0.5F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0.4F, 0F, -2F, 0F, -0.523599F, 0F));

        left_wing.addOrReplaceChild("leftFan2", CubeListBuilder.create()
                .texOffs(218, 118).addBox(0F, -0.5F, -2.5F, 11F, 1F, 5F)
                .texOffs(140, 129).addBox(0.12F, -1F, -2.59F, 11F, 2F, 1F),
                PartPose.offsetAndRotation(0.2F, 0F, -2F, 0F, -0.523599F, 0F));

        left_tip.addOrReplaceChild("leftFeather2", CubeListBuilder.create()
                .texOffs(88, 124).addBox(0F, -0.5F, -2.5F, 15F, 1F, 5F)
                .texOffs(82, 130).addBox(0.12F, -1F, -2.59F, 15F, 2F, 1F)
                .texOffs(76, 125).addBox(15F, -0.5F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0.4F, 0F, 4F, 0F, -0.523599F, 0F));

        left_wing.addOrReplaceChild("leftFan3", CubeListBuilder.create()
                .texOffs(218, 118).addBox(0F, -0.5F, -2.5F, 11F, 1F, 5F)
                .texOffs(140, 129).addBox(0.12F, -1F, -2.59F, 11F, 2F, 1F),
                PartPose.offsetAndRotation(0.2F, 0F, 4F, 0F, -0.523599F, 0F));

        left_tip.addOrReplaceChild("leftFeather3", CubeListBuilder.create()
                .texOffs(188, 124).addBox(0F, -0.5F, -2.5F, 16F, 1F, 5F)
                .texOffs(164, 130).addBox(0.12F, -1F, -2.59F, 16F, 2F, 1F)
                .texOffs(76, 125).addBox(16F, -0.5F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0.4F, 0F, 10F, 0F, -0.523599F, 0F));

        left_wing.addOrReplaceChild("leftFan4", CubeListBuilder.create()
                .texOffs(218, 118).addBox(0F, -0.5F, -2.5F, 11F, 1F, 5F)
                .texOffs(140, 129).addBox(0.12F, -1F, -2.59F, 11F, 2F, 1F),
                PartPose.offsetAndRotation(0.2F, 0F, 10F, 0F, -0.523599F, 0F));

        left_tip.addOrReplaceChild("leftFeather4", CubeListBuilder.create()
                .texOffs(152, 123).addBox(0F, -0.5F, -2.5F, 13F, 1F, 5F)
                .texOffs(16, 130).addBox(0.12F, -1F, -2.59F, 13F, 2F, 1F)
                .texOffs(76, 125).addBox(13F, -0.5F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0.4F, 0F, 16F, 0F, -0.523599F, 0F));

        left_wing.addOrReplaceChild("leftFan5", CubeListBuilder.create()
                .texOffs(218, 118).addBox(0F, -0.5F, -2.5F, 11F, 1F, 5F)
                .texOffs(140, 129).addBox(0.12F, -1F, -2.59F, 11F, 2F, 1F),
                PartPose.offsetAndRotation(0.2F, 0F, 16F, 0F, -0.523599F, 0F));

        left_tip.addOrReplaceChild("leftFeather5", CubeListBuilder.create()
                .texOffs(190, 118).addBox(0F, -0.5F, -2.5F, 9F, 1F, 5F)
                .texOffs(62, 129).addBox(0.12F, -1F, -2.59F, 9F, 2F, 1F)
                .texOffs(76, 125).addBox(9F, -0.5F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0.4F, 0F, 22F, 0F, -0.523599F, 0F));

        root.addOrReplaceChild("leftLamp", CubeListBuilder.create()
                .texOffs(252, 44).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F)
                .texOffs(122, 117).addBox(-1.5F, 4F, -1.5F, 3F, 4F, 3F)
                .texOffs(8, 125).addBox(-1F, 8F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(5F, -4F, 32F, 0F, 0F, 0F));

        root.addOrReplaceChild("right_gun", CubeListBuilder.create()
                .texOffs(0, 119).addBox(-2F, -2F, -2F, 4F, 2F, 4F)
                .texOffs(128, 124).addBox(-6.5F, -2.5F, -1F, 5F, 2F, 2F)
                .texOffs(88, 118).addBox(-7F, -3F, -1.5F, 1F, 3F, 3F),
                PartPose.offsetAndRotation(-14F, 4F, -21F, 0F, 0F, 0F));

        PartDefinition right_wing = root.addOrReplaceChild("right_wing", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-13F, 10.5F, 0F, 0F, 0F, 0F));

        PartDefinition right_tip = right_wing.addOrReplaceChild("right_tip", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.7F, -1.5F, -11F, 3F, 3F, 36F),
                PartPose.offsetAndRotation(-10F, 0F, 0F, 0F, 0F, 0F));

        right_wing.addOrReplaceChild("rightFan0", CubeListBuilder.create()
                .texOffs(218, 118).addBox(-11F, -0.5F, -2.5F, 11F, 1F, 5F)
                .texOffs(140, 129).addBox(-11.12F, -1F, -2.59F, 11F, 2F, 1F),
                PartPose.offsetAndRotation(-0.2F, 0F, -14F, 0F, 0.523599F, 0F));

        right_tip.addOrReplaceChild("rightFeather0", CubeListBuilder.create()
                .texOffs(96, 118).addBox(-7F, -0.5F, -2.5F, 7F, 1F, 5F)
                .texOffs(0, 129).addBox(-7.12F, -1F, -2.59F, 7F, 2F, 1F)
                .texOffs(76, 125).addBox(-9F, -0.5F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(-0.4F, 0F, -8F, 0F, 0.523599F, 0F));

        right_wing.addOrReplaceChild("rightFan1", CubeListBuilder.create()
                .texOffs(218, 118).addBox(-11F, -0.5F, -2.5F, 11F, 1F, 5F)
                .texOffs(140, 129).addBox(-11.12F, -1F, -2.59F, 11F, 2F, 1F),
                PartPose.offsetAndRotation(-0.2F, 0F, -8F, 0F, 0.523599F, 0F));

        right_tip.addOrReplaceChild("rightFeather1", CubeListBuilder.create()
                .texOffs(54, 119).addBox(-12F, -0.5F, -2.5F, 12F, 1F, 5F)
                .texOffs(230, 129).addBox(-12.12F, -1F, -2.59F, 12F, 2F, 1F)
                .texOffs(76, 125).addBox(-14F, -0.5F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(-0.4F, 0F, -2F, 0F, 0.523599F, 0F));

        right_wing.addOrReplaceChild("rightFan2", CubeListBuilder.create()
                .texOffs(218, 118).addBox(-11F, -0.5F, -2.5F, 11F, 1F, 5F)
                .texOffs(140, 129).addBox(-11.12F, -1F, -2.59F, 11F, 2F, 1F),
                PartPose.offsetAndRotation(-0.2F, 0F, -2F, 0F, 0.523599F, 0F));

        right_tip.addOrReplaceChild("rightFeather2", CubeListBuilder.create()
                .texOffs(88, 124).addBox(-15F, -0.5F, -2.5F, 15F, 1F, 5F)
                .texOffs(82, 130).addBox(-15.12F, -1F, -2.59F, 15F, 2F, 1F)
                .texOffs(76, 125).addBox(-17F, -0.5F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(-0.4F, 0F, 4F, 0F, 0.523599F, 0F));

        right_wing.addOrReplaceChild("rightFan3", CubeListBuilder.create()
                .texOffs(218, 118).addBox(-11F, -0.5F, -2.5F, 11F, 1F, 5F)
                .texOffs(140, 129).addBox(-11.12F, -1F, -2.59F, 11F, 2F, 1F),
                PartPose.offsetAndRotation(-0.2F, 0F, 4F, 0F, 0.523599F, 0F));

        right_tip.addOrReplaceChild("rightFeather3", CubeListBuilder.create()
                .texOffs(188, 124).addBox(-16F, -0.5F, -2.5F, 16F, 1F, 5F)
                .texOffs(164, 130).addBox(-16.12F, -1F, -2.59F, 16F, 2F, 1F)
                .texOffs(76, 125).addBox(-18F, -0.5F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(-0.4F, 0F, 10F, 0F, 0.523599F, 0F));

        right_wing.addOrReplaceChild("rightFan4", CubeListBuilder.create()
                .texOffs(218, 118).addBox(-11F, -0.5F, -2.5F, 11F, 1F, 5F)
                .texOffs(140, 129).addBox(-11.12F, -1F, -2.59F, 11F, 2F, 1F),
                PartPose.offsetAndRotation(-0.2F, 0F, 10F, 0F, 0.523599F, 0F));

        right_tip.addOrReplaceChild("rightFeather4", CubeListBuilder.create()
                .texOffs(152, 123).addBox(-13F, -0.5F, -2.5F, 13F, 1F, 5F)
                .texOffs(16, 130).addBox(-13.12F, -1F, -2.59F, 13F, 2F, 1F)
                .texOffs(76, 125).addBox(-15F, -0.5F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(-0.4F, 0F, 16F, 0F, 0.523599F, 0F));

        right_wing.addOrReplaceChild("rightFan5", CubeListBuilder.create()
                .texOffs(218, 118).addBox(-11F, -0.5F, -2.5F, 11F, 1F, 5F)
                .texOffs(140, 129).addBox(-11.12F, -1F, -2.59F, 11F, 2F, 1F),
                PartPose.offsetAndRotation(-0.2F, 0F, 16F, 0F, 0.523599F, 0F));

        right_tip.addOrReplaceChild("rightFeather5", CubeListBuilder.create()
                .texOffs(190, 118).addBox(-9F, -0.5F, -2.5F, 9F, 1F, 5F)
                .texOffs(62, 129).addBox(-9.12F, -1F, -2.59F, 9F, 2F, 1F)
                .texOffs(76, 125).addBox(-11F, -0.5F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(-0.4F, 0F, 22F, 0F, 0.523599F, 0F));

        root.addOrReplaceChild("rightLamp", CubeListBuilder.create()
                .texOffs(252, 44).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F)
                .texOffs(122, 117).addBox(-1.5F, 4F, -1.5F, 3F, 4F, 3F)
                .texOffs(8, 125).addBox(-1F, 8F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(-5F, -4F, 32F, 0F, 0F, 0F));

        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(134, 117).addBox(-2F, -1F, -0.5F, 4F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 10F, 35F, -0.383972F, 0F, 0F));

        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(220, 83).addBox(-3.5F, -9F, -2.5F, 7F, 10F, 5F),
                PartPose.offsetAndRotation(0F, 10F, -32F, 0.471239F, 0F, 0F));

        root.addOrReplaceChild("leftCrest", CubeListBuilder.create()
                .texOffs(122, 108).addBox(-1F, -1F, -0.5F, 2F, 2F, 7F),
                PartPose.offsetAndRotation(3.14F, -2F, -38F, 0.418879F, 0F, 0F));

        root.addOrReplaceChild("rightCrest", CubeListBuilder.create()
                .texOffs(122, 108).addBox(-1F, -1F, -0.5F, 2F, 2F, 7F),
                PartPose.offsetAndRotation(-3.14F, -2F, -38F, 0.418879F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
