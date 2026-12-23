package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class KingOfTithesModel extends EntityModel<LivingEntityRenderState> {
    public KingOfTithesModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition king = partdefinition.addOrReplaceChild("king", CubeListBuilder.create(), PartPose.offset(0.0F, -19.0F, 0.0F));

        PartDefinition body = king.addOrReplaceChild("body", CubeListBuilder.create().texOffs(64, 0).addBox(-12.0F, -18.0F, -7.0F, 24.0F, 20.0F, 14.0F, new CubeDeformation(0.0F))
                .texOffs(0, 103).addBox(-13.0F, -3.0F, -8.0F, 26.0F, 4.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(90, 53).addBox(-15.0F, -19.0F, -8.5F, 30.0F, 6.0F, 17.0F, new CubeDeformation(0.0F))
                .texOffs(28, 123).addBox(-6.5F, -16.0F, -10.0F, 13.0F, 12.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(140, 0).addBox(-5.0F, -18.0F, 8.0F, 10.0F, 26.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(164, 0).addBox(-8.0F, -13.0F, -8.0F, 16.0F, 14.0F, 14.0F, new CubeDeformation(0.0F))
                .texOffs(176, 138).addBox(-1.0F, -6.0F, -10.3F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(120, 123).addBox(-6.0F, -2.5F, -12.0F, 12.0F, 9.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(102, 138).addBox(-4.0F, 5.5F, -12.5F, 8.0F, 5.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(120, 103).addBox(-9.0F, -11.5F, 4.2F, 18.0F, 13.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(224, 0).addBox(-9.5F, -11.0F, -6.8F, 3.0F, 14.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(78, 138).addBox(-11.0F, -6.5F, -7.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(224, 0).addBox(6.5F, -11.0F, -6.8F, 3.0F, 14.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(78, 138).addBox(9.0F, -6.5F, -7.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -19.0F, -1.0F));

        PartDefinition crown = head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(0, 80).addBox(-10.0F, -2.5F, -9.0F, 20.0F, 5.0F, 18.0F, new CubeDeformation(0.0F))
                .texOffs(208, 123).addBox(-2.5F, -10.0F, -8.73F, 5.0F, 8.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(184, 138).addBox(-1.5F, -12.0F, -8.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(208, 123).addBox(-2.5F, -10.0F, 5.27F, 5.0F, 8.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(184, 138).addBox(-1.5F, -12.0F, 6.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(224, 123).addBox(-10.32F, -8.5F, -9.23F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(204, 138).addBox(-9.32F, -10.5F, -8.23F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(224, 123).addBox(-10.32F, -8.5F, 4.77F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(204, 138).addBox(-9.32F, -10.5F, 5.77F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(44, 138).addBox(-10.86F, -8.0F, -2.23F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(224, 123).addBox(6.32F, -8.5F, -9.23F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(204, 138).addBox(7.32F, -10.5F, -8.23F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(224, 123).addBox(6.32F, -8.5F, 4.77F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(204, 138).addBox(7.32F, -10.5F, 5.77F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(44, 138).addBox(7.86F, -8.0F, -2.23F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -12.0F, -1.0F));

        PartDefinition halo = head.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(246, 138).addBox(15.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(242, 138).addBox(14.95F, -2.0F, 3.38F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(246, 138).addBox(13.36F, -0.5F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(242, 138).addBox(10.81F, -2.0F, 10.11F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(246, 138).addBox(7.5F, -0.5F, 12.49F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(242, 138).addBox(3.64F, -2.0F, 13.99F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(246, 138).addBox(-0.5F, -0.5F, 14.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(242, 138).addBox(-4.64F, -2.0F, 13.99F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(246, 138).addBox(-8.5F, -0.5F, 12.49F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(242, 138).addBox(-11.81F, -2.0F, 10.11F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(246, 138).addBox(-14.36F, -0.5F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(242, 138).addBox(-15.95F, -2.0F, 3.38F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(246, 138).addBox(-16.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(242, 138).addBox(-15.95F, -2.0F, -4.38F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(246, 138).addBox(-14.36F, -0.5F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(242, 138).addBox(-11.81F, -2.0F, -11.11F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(246, 138).addBox(-8.5F, -0.5F, -13.49F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(242, 138).addBox(-4.64F, -2.0F, -14.99F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(246, 138).addBox(-0.5F, -0.5F, -15.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(242, 138).addBox(3.64F, -2.0F, -14.99F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(246, 138).addBox(7.5F, -0.5F, -13.49F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(242, 138).addBox(10.81F, -2.0F, -11.11F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(246, 138).addBox(13.36F, -0.5F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(242, 138).addBox(14.95F, -2.0F, -4.38F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -17.0F, -1.0F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 53).addBox(-5.0F, -1.0F, -5.5F, 10.0F, 16.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(76, 80).addBox(-6.5F, -3.5F, -7.15F, 13.0F, 7.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(-18.0F, -15.0F, 0.0F));

        PartDefinition right_wrist = right_arm.addOrReplaceChild("right_wrist", CubeListBuilder.create().texOffs(130, 80).addBox(-9.0F, -4.5F, -12.0F, 12.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(58, 123).addBox(-8.5F, -3.5F, -18.5F, 7.0F, 7.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(124, 138).addBox(-2.0F, -3.0F, -17.0F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.0F, 0.0F));

        PartDefinition sceptre = right_wrist.addOrReplaceChild("sceptre", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -19.0F, -1.5F, 3.0F, 50.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(58, 138).addBox(-2.5F, 28.5F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(156, 138).addBox(-1.5F, 33.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(136, 138).addBox(-2.5F, 4.5F, -2.5F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(136, 138).addBox(-2.5F, -7.5F, -2.5F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(136, 138).addBox(-2.5F, -16.5F, -2.5F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(136, 138).addBox(-2.5F, -25.5F, -2.5F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(86, 138).addBox(-2.0F, -23.5F, -2.32F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(216, 138).addBox(-6.42F, -17.0F, -1.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(168, 138).addBox(-6.84F, -15.5F, -0.84F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(230, 138).addBox(-6.76F, -11.0F, -0.92F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(168, 138).addBox(-4.68F, -9.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(216, 138).addBox(-6.42F, -25.0F, -1.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(168, 138).addBox(-6.84F, -29.5F, -0.84F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(230, 138).addBox(-6.76F, -31.0F, -0.92F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(168, 138).addBox(-4.68F, -35.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(240, 123).addBox(-2.0F, -13.5F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(212, 138).addBox(-0.1F, -7.0F, -0.82F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(216, 138).addBox(1.58F, -17.0F, -1.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(168, 138).addBox(5.16F, -15.5F, -0.84F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(230, 138).addBox(3.24F, -11.0F, -0.92F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(168, 138).addBox(3.32F, -9.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(216, 138).addBox(1.58F, -25.0F, -1.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(168, 138).addBox(5.16F, -29.5F, -0.84F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(230, 138).addBox(3.24F, -31.0F, -0.92F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(168, 138).addBox(3.32F, -35.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(240, 123).addBox(-2.0F, -33.5F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(212, 138).addBox(-0.1F, -37.0F, -0.82F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, 0.0F, -15.0F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 53).addBox(-5.0F, -1.0F, -5.5F, 10.0F, 16.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(76, 80).addBox(-6.5F, -3.5F, -7.15F, 13.0F, 7.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(18.0F, -15.0F, 0.0F));

        PartDefinition left_wrist = left_arm.addOrReplaceChild("left_wrist", CubeListBuilder.create().texOffs(178, 80).addBox(-4.5F, -1.0F, -4.5F, 9.0F, 12.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(0, 123).addBox(-3.5F, 10.0F, -3.5F, 7.0F, 8.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(194, 138).addBox(-4.5F, 11.0F, -5.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.0F, 0.0F));

        PartDefinition right_thigh = king.addOrReplaceChild("right_thigh", CubeListBuilder.create().texOffs(42, 53).addBox(-6.05F, -1.0F, -6.0F, 12.0F, 14.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(234, 53).addBox(-2.1F, 0.5F, -7.6F, 6.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.0F, 0.0F, 0.0F));

        PartDefinition right_shin = right_thigh.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(12, 0).addBox(-7.1286F, -0.5F, -6.5F, 13.0F, 23.0F, 13.0F, new CubeDeformation(0.0F))
                .texOffs(184, 53).addBox(-5.0F, 23.0F, -9.5F, 10.0F, 8.0F, 15.0F, new CubeDeformation(0.0F))
                .texOffs(164, 103).addBox(-7.0F, 12.0F, -10.5F, 12.0F, 8.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(84, 103).addBox(-11.0F, 10.0F, -7.91F, 8.0F, 8.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(214, 80).addBox(-10.5F, 15.5F, 0.18F, 11.0F, 9.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(86, 123).addBox(-4.0F, 9.5F, 3.77F, 10.0F, 7.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(0, 138).addBox(0.5F, 11.0F, -10.14F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(20, 138).addBox(-10.0F, 18.5F, -8.55F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(202, 103).addBox(-14.0F, 17.8F, -3.05F, 8.0F, 6.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(152, 123).addBox(-6.5F, 6.5F, -9.25F, 7.0F, 7.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(178, 123).addBox(-4.0F, 21.5F, -9.15F, 8.0F, 5.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(234, 53).addBox(-2.0F, 0.0F, -8.0F, 6.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition right_rain = right_shin.addOrReplaceChild("right_rain", CubeListBuilder.create().texOffs(252, 103).addBox(2.3F, 0.9F, -10.3F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(248, 103).addBox(-2.7F, -0.6F, -11.3F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(244, 103).addBox(-7.7F, -2.1F, -12.3F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(240, 103).addBox(-12.7F, -3.6F, -10.3F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(236, 103).addBox(-1.7F, -1.1F, -11.3F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(250, 53).addBox(-6.7F, -2.6F, -12.3F, 1.0F, 13.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(252, 103).addBox(-11.7F, -1.1F, 7.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(248, 103).addBox(-0.7F, -2.6F, 8.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(244, 103).addBox(-5.7F, -0.1F, 9.5F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(240, 103).addBox(-10.7F, -1.6F, 7.5F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(236, 103).addBox(0.3F, -3.1F, 8.5F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.0F, 0.0F));

        PartDefinition left_thigh = king.addOrReplaceChild("left_thigh", CubeListBuilder.create().texOffs(42, 53).addBox(-5.95F, -1.0F, -6.0F, 12.0F, 14.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(234, 53).addBox(-3.9F, 0.5F, -7.6F, 6.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, 0.0F, 0.0F));

        PartDefinition left_shin = left_thigh.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(12, 0).addBox(-5.8714F, -0.5F, -6.5F, 13.0F, 23.0F, 13.0F, new CubeDeformation(0.0F))
                .texOffs(184, 53).addBox(-5.0F, 23.0F, -9.5F, 10.0F, 8.0F, 15.0F, new CubeDeformation(0.0F))
                .texOffs(164, 103).addBox(-5.0F, 12.0F, -10.5F, 12.0F, 8.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(84, 103).addBox(3.0F, 8.0F, -7.91F, 8.0F, 8.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(214, 80).addBox(-0.5F, 11.5F, 0.18F, 11.0F, 9.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(86, 123).addBox(-6.0F, 9.5F, 3.77F, 10.0F, 7.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(0, 138).addBox(-5.5F, 9.0F, -10.14F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(20, 138).addBox(4.0F, 14.5F, -8.55F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(202, 103).addBox(6.0F, 9.8F, -3.05F, 8.0F, 6.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(152, 123).addBox(-0.5F, 6.5F, -9.25F, 7.0F, 7.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(178, 123).addBox(-4.0F, 15.5F, -9.15F, 8.0F, 5.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(234, 53).addBox(-4.0F, 0.0F, -8.0F, 6.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition left_rain = left_shin.addOrReplaceChild("left_rain", CubeListBuilder.create().texOffs(252, 103).addBox(-3.3F, 0.9F, -10.3F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(248, 103).addBox(1.7F, -0.6F, -11.3F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(244, 103).addBox(6.7F, -2.1F, -12.3F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(240, 103).addBox(11.7F, -3.6F, -10.3F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(236, 103).addBox(0.7F, -1.1F, -11.3F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(250, 53).addBox(5.7F, -2.6F, -12.3F, 1.0F, 13.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(252, 103).addBox(10.7F, -1.1F, 7.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(248, 103).addBox(-0.3F, -2.6F, 8.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(244, 103).addBox(4.7F, -0.1F, 9.5F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(240, 103).addBox(9.7F, -1.6F, 7.5F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(236, 103).addBox(-1.3F, -3.1F, 8.5F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 256, 256);
    }
}
