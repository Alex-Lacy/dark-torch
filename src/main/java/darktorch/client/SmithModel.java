package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SmithModel extends EntityModel<LivingEntityRenderState> {
    public SmithModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(196, 133).addBox(-11F, -15F, -8F, 22F, 18F, 17F) /* hide */
                .texOffs(400, 81).addBox(-15F, -33F, -12F, 30F, 20F, 22F) /* hide */
                .texOffs(232, 173).addBox(-13F, -38F, -7F, 26F, 11F, 19F) /* char */
                .texOffs(188, 205).addBox(-12F, -6F, -10F, 24F, 6F, 21F) /* belt */
                .texOffs(230, 301).addBox(-5F, -7.2F, -12.15F, 10F, 7F, 3F) /* brass */
                .texOffs(228, 233).addBox(-10F, -29F, -14F, 20F, 22F, 3F) /* bib */
                .texOffs(18, 314).addBox(-8F, -24F, -15F, 6F, 2F, 2F) /* coal */
                .texOffs(274, 133).addBox(-11F, -34F, -13.2F, 4F, 11F, 24F) /* belt */
                .texOffs(372, 301).addBox(-10.5F, -27F, -15.9F, 3F, 4F, 3F) /* brass */
                .texOffs(330, 133).addBox(7F, -34F, -13.2F, 4F, 11F, 24F) /* belt */
                .texOffs(408, 301).addBox(7.5F, -27F, -15.9F, 3F, 4F, 3F) /* brass */,
            PartPose.offsetAndRotation(0F, -10F, 0F, 0F, 0F, 0F));

        body.addOrReplaceChild("stack0", CubeListBuilder.create()
                .texOffs(326, 233).addBox(-4F, -13F, -4F, 8F, 16F, 8F) /* iron */
                .texOffs(404, 283).addBox(-5F, -14F, -5F, 10F, 4F, 10F) /* rim */
                .texOffs(384, 301).addBox(-3F, -14.3F, -3F, 6F, 1F, 6F) /* vent */,
            PartPose.offsetAndRotation(-10F, -31F, 7F, -0.3665191F, 0F, -0.2443461F));

        body.addOrReplaceChild("stack2", CubeListBuilder.create()
                .texOffs(358, 233).addBox(-4F, -13F, -4F, 8F, 16F, 8F) /* iron */
                .texOffs(444, 283).addBox(-5F, -14F, -5F, 10F, 4F, 10F) /* rim */
                .texOffs(420, 301).addBox(-3F, -14.3F, -3F, 6F, 1F, 6F) /* vent */,
            PartPose.offsetAndRotation(10F, -31F, 7F, -0.3665191F, 0F, 0.2443461F));

        body.addOrReplaceChild("apron", CubeListBuilder.create()
                .texOffs(274, 233).addBox(-11.5F, 0F, -3.25F, 23F, 22F, 3F) /* skirt */
                .texOffs(444, 301).addBox(-11F, 21F, -2.8F, 14F, 5F, 2F) /* skirt */
                .texOffs(0, 314).addBox(4F, 21F, -2.7F, 7F, 3F, 2F) /* skirt */,
            PartPose.offsetAndRotation(0F, -1F, -9F, -0.2094395F, 0F, 0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(140, 173).addBox(-9F, -10F, -8F, 18F, 16F, 15F) /* char */
                .texOffs(192, 259).addBox(-10F, -11F, -10F, 20F, 7F, 16F) /* iron */
                .texOffs(44, 283).addBox(-11F, -7F, -12F, 22F, 3F, 14F) /* rim */
                .texOffs(264, 283).addBox(-8F, -1F, -11F, 16F, 10F, 6F) /* mask */
                .texOffs(492, 133).addBox(-1.5F, -5F, -13.2F, 3F, 11F, 3F) /* brass */,
            PartPose.offsetAndRotation(0F, -34F, -10F, 0F, 0F, 0F));

        head.addOrReplaceChild("eyes", CubeListBuilder.create()
                .texOffs(476, 301).addBox(-7.5F, -2F, -1.1F, 15F, 4F, 3F) /* eyes */,
            PartPose.offsetAndRotation(0F, -2F, -10F, 0F, 0F, 0F));

        head.addOrReplaceChild("cheek0", CubeListBuilder.create()
                .texOffs(478, 259).addBox(-2F, 0F, -3F, 4F, 11F, 7F) /* rim */
                .texOffs(500, 259).addBox(-1F, 8F, -2F, 2F, 6F, 4F) /* brass */,
            PartPose.offsetAndRotation(-8.65F, -4F, -9F, -0.1570796F, 0F, -0.1570796F));

        head.addOrReplaceChild("grille0", CubeListBuilder.create()
                .texOffs(504, 81).addBox(-0.5F, -2F, -1.2F, 1F, 5F, 2F) /* iron */,
            PartPose.offsetAndRotation(-4F, -2F, -11F, 0F, 0F, 0F));

        head.addOrReplaceChild("cheek2", CubeListBuilder.create()
                .texOffs(0, 283).addBox(-2F, 0F, -3F, 4F, 11F, 7F) /* rim */
                .texOffs(256, 301).addBox(-1F, 8F, -2F, 2F, 6F, 4F) /* brass */,
            PartPose.offsetAndRotation(8.65F, -4F, -9F, -0.1570796F, 0F, 0.1570796F));

        head.addOrReplaceChild("grille2", CubeListBuilder.create()
                .texOffs(504, 133).addBox(-0.5F, -2F, -1.2F, 1F, 5F, 2F) /* iron */,
            PartPose.offsetAndRotation(4F, -2F, -11F, 0F, 0F, 0F));

        PartDefinition rightThigh = root.addOrReplaceChild("rightThigh", CubeListBuilder.create()
                .texOffs(382, 173).addBox(-6F, 0F, -6F, 12F, 17F, 12F) /* char */,
            PartPose.offsetAndRotation(-8F, -10F, 0F, 0F, 0F, 0F));

        PartDefinition rightShin = rightThigh.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(278, 205).addBox(-5F, -1F, -5.2F, 10F, 16F, 11F) /* belt */
                .texOffs(0, 301).addBox(-5.5F, -3F, -8.1F, 11F, 8F, 5F) /* iron */
                .texOffs(116, 283).addBox(-6F, 8F, -6F, 12F, 4F, 13F) /* rim */,
            PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));

        rightShin.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(390, 233).addBox(-6F, 0F, -11F, 12F, 6F, 18F) /* char */
                .texOffs(84, 301).addBox(-6.5F, 0.85F, -12F, 13F, 5F, 7F) /* rim */,
            PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));

        PartDefinition leftThigh = root.addOrReplaceChild("leftThigh", CubeListBuilder.create()
                .texOffs(430, 173).addBox(-6F, 0F, -6F, 12F, 17F, 12F) /* char */,
            PartPose.offsetAndRotation(8F, -10F, 0F, 0F, 0F, 0F));

        PartDefinition leftShin = leftThigh.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(320, 205).addBox(-5F, -1F, -5.2F, 10F, 16F, 11F) /* belt */
                .texOffs(32, 301).addBox(-5.5F, -3F, -8.1F, 11F, 8F, 5F) /* iron */
                .texOffs(166, 283).addBox(-6F, 8F, -6F, 12F, 4F, 13F) /* rim */,
            PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));

        leftShin.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(450, 233).addBox(-6F, 0F, -11F, 12F, 6F, 18F) /* char */
                .texOffs(124, 301).addBox(-6.5F, 0.85F, -12F, 13F, 5F, 7F) /* rim */,
            PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));

        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(328, 81).addBox(-9F, -6F, -9.3F, 18F, 25F, 18F) /* hide */
                .texOffs(0, 173).addBox(-10F, -9F, -10F, 20F, 12F, 20F) /* char */
                .texOffs(0, 205).addBox(-11F, -5F, -11.1F, 22F, 6F, 22F) /* rim */
                .texOffs(0, 259).addBox(-8F, 6F, -10.2F, 16F, 4F, 20F) /* brass */,
            PartPose.offsetAndRotation(-21F, -28F, -3F, 0F, 0F, 0.1570796F));

        PartDefinition rightElbow = rightArm.addOrReplaceChild("rightElbow", CubeListBuilder.create()
                .texOffs(64, 133).addBox(-8.85F, -2F, -9F, 18F, 20F, 18F) /* hide */
                .texOffs(386, 133).addBox(-10F, 2F, -10F, 20F, 13F, 20F) /* iron */
                .texOffs(0, 233).addBox(-11F, 1F, -11F, 22F, 4F, 22F) /* rim */
                .texOffs(88, 233).addBox(-11F, 13F, -11F, 22F, 4F, 22F) /* rim */,
            PartPose.offsetAndRotation(0F, 17F, 0F, -0.3141593F, 0F, 0F));

        PartDefinition rightWrist = rightElbow.addOrReplaceChild("rightWrist", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0F, 22F, 0F, 0.3141593F, 0F, -0.1570796F));

        PartDefinition rightFist = rightWrist.addOrReplaceChild("rightFist", CubeListBuilder.create()
                .texOffs(362, 205).addBox(-8F, -6F, -7F, 16F, 13F, 14F) /* char */
                .texOffs(264, 259).addBox(-9F, -4F, -6.1F, 5F, 10F, 12F) /* belt */
                .texOffs(378, 283).addBox(5F, -5F, -8F, 5F, 7F, 8F) /* hide */,
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        rightFist.addOrReplaceChild("hammer", CubeListBuilder.create()
                .texOffs(94, 81).addBox(-2F, -2F, -33F, 4F, 4F, 46F) /* haft */
                .texOffs(208, 301).addBox(-3F, -3F, 10F, 6F, 6F, 5F) /* brass */
                .texOffs(0, 133).addBox(-8F, -12F, -39F, 16F, 24F, 16F) /* iron */
                .texOffs(72, 259).addBox(-9F, 8F, -40F, 18F, 6F, 18F) /* rim */
                .texOffs(382, 259).addBox(-7F, -16F, -38F, 14F, 5F, 14F) /* rim */
                .texOffs(422, 205).addBox(-9F, -5F, -40F, 18F, 9F, 18F) /* brass */
                .texOffs(348, 301).addBox(-5F, -4F, -41.1F, 10F, 7F, 2F) /* vent */,
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(472, 0).addBox(-5F, -5F, -5F, 10F, 23F, 10F) /* hide */
                .texOffs(216, 283).addBox(-6F, 3F, -6F, 12F, 5F, 12F) /* belt */,
            PartPose.offsetAndRotation(18F, -28F, -4F, 0F, 0F, -0.1745329F));

        PartDefinition leftElbow = leftArm.addOrReplaceChild("leftElbow", CubeListBuilder.create()
                .texOffs(478, 173).addBox(-4F, 0F, -4F, 8F, 17F, 8F) /* hide */
                .texOffs(320, 259).addBox(-5.1F, 6F, -5.1F, 10F, 11F, 10F) /* belt */
                .texOffs(308, 283).addBox(-6F, 14F, -6F, 12F, 4F, 12F) /* brass */,
            PartPose.offsetAndRotation(0F, 16F, 0F, -0.4886922F, 0F, 0F));

        PartDefinition leftWrist = leftElbow.addOrReplaceChild("leftWrist", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0F, 20F, 0F, 0.3490659F, 0F, 0.1745329F));

        PartDefinition leftFist = leftWrist.addOrReplaceChild("leftFist", CubeListBuilder.create()
                .texOffs(438, 259).addBox(-5F, -4F, -5F, 10F, 9F, 10F) /* char */
                .texOffs(494, 205).addBox(-6F, -3F, -6.1F, 3F, 5F, 6F) /* hide */,
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        leftFist.addOrReplaceChild("bar", CubeListBuilder.create()
                .texOffs(366, 0).addBox(-2.25F, -2.25F, -41F, 4F, 4F, 49F) /* bar */,
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        leftFist.addOrReplaceChild("blade", CubeListBuilder.create()
                .texOffs(144, 259).addBox(-1.55F, -1.55F, -11.7F, 3F, 3F, 21F) /* haft */
                .texOffs(268, 301).addBox(-3F, -3F, 7.8F, 6F, 6F, 4F) /* brass */
                .texOffs(298, 259).addBox(-3.5F, -9F, -12.2F, 7F, 18F, 4F) /* rim */
                .texOffs(254, 0).addBox(-1.5F, -5F, -64F, 3F, 10F, 53F) /* edge */
                .texOffs(64, 301).addBox(-1.4F, -3.2F, -70F, 3F, 6F, 7F) /* edge */,
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        leftFist.addOrReplaceChild("reach", CubeListBuilder.create()
                .texOffs(176, 233).addBox(-1.65F, -1.65F, -12.7F, 3F, 3F, 23F) /* haft */
                .texOffs(288, 301).addBox(-2.88F, -2.88F, 8.8F, 6F, 6F, 4F) /* brass */
                .texOffs(360, 259).addBox(-3.37F, -8F, -13.2F, 7F, 16F, 4F) /* rim */
                .texOffs(0, 0).addBox(-1.9F, -1.9F, -89F, 4F, 4F, 77F) /* iron */
                .texOffs(164, 301).addBox(-3.1F, -3.1F, -86F, 6F, 6F, 6F) /* brass */
                .texOffs(88, 205).addBox(-1F, -4.1F, -105F, 2F, 8F, 20F) /* edge */
                .texOffs(188, 301).addBox(-0.9F, -2F, -112F, 2F, 4F, 8F) /* edge */,
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        leftFist.addOrReplaceChild("door", CubeListBuilder.create()
                .texOffs(132, 205).addBox(-1.75F, -1.75F, -13.7F, 3F, 3F, 25F) /* haft */
                .texOffs(308, 301).addBox(-2.76F, -2.76F, 9.8F, 6F, 6F, 4F) /* brass */
                .texOffs(22, 283).addBox(-3.24F, -7F, -14.2F, 7F, 14F, 4F) /* rim */
                .texOffs(162, 0).addBox(-2.5F, -16F, -54F, 5F, 32F, 41F) /* edge */
                .texOffs(0, 81).addBox(-3.6F, -6.1F, -55F, 7F, 12F, 40F) /* iron */
                .texOffs(466, 133).addBox(-4F, -13F, -50F, 8F, 26F, 5F) /* rim */
                .texOffs(206, 173).addBox(-4F, -13F, -23F, 8F, 26F, 5F) /* rim */,
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        leftFist.addOrReplaceChild("master", CubeListBuilder.create()
                .texOffs(322, 173).addBox(-1.85F, -1.85F, -14.7F, 3F, 3F, 27F) /* haft */
                .texOffs(328, 301).addBox(-2.64F, -2.64F, 10.8F, 6F, 6F, 4F) /* brass */
                .texOffs(356, 283).addBox(-3.11F, -6F, -15.2F, 7F, 12F, 4F) /* rim */
                .texOffs(194, 81).addBox(-2.1F, -8.75F, -41.9F, 4F, 18F, 29F) /* weld */
                .texOffs(260, 81).addBox(-2.1F, -6.75F, -71.9F, 4F, 14F, 30F) /* weld */
                .texOffs(136, 133).addBox(-2.1F, -5.75F, -97.9F, 4F, 12F, 26F) /* weld */
                .texOffs(484, 283).addBox(-2.1F, -2.75F, -105.9F, 4F, 6F, 8F) /* weld */
                .texOffs(80, 173).addBox(-3.25F, -4F, -38F, 6F, 8F, 24F) /* brass */,
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        return LayerDefinition.create(mesh, 512, 512);
    }
}
