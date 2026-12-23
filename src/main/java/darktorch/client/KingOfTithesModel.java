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
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition king = root.addOrReplaceChild("king", CubeListBuilder.create(),
                PartPose.offset(0F, -17F, 0F));

        PartDefinition body = king.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-10F, -21F, -6F, 20F, 23F, 12F) // robe
                .texOffs(98, 166).addBox(-10.5F, -4F, -6.5F, 21F, 4F, 13F) // belt
                .texOffs(0, 146).addBox(-12F, -22F, -7F, 24F, 6F, 14F) // yoke
                .texOffs(88, 184).addBox(-6.5F, -19F, -8F, 13F, 13F, 2F) // pectoral
                .texOffs(46, 225).addBox(-2F, -5F, -7.5F, 4F, 4F, 2F) // gem
                .texOffs(10, 184).addBox(-9.5F, -18F, -7.3F, 3F, 14F, 2F) // stole
                .texOffs(166, 166).addBox(-16F, -24.4F, 1F, 10F, 8F, 9F) // cloud
                .texOffs(0, 166).addBox(-12.2F, -25F, 3.3F, 12F, 10F, 8F) // mist
                .texOffs(10, 184).addBox(6.5F, -18F, -7.3F, 3F, 14F, 2F) // stole
                .texOffs(166, 166).addBox(6F, -24.4F, 1F, 10F, 8F, 9F) // cloud
                .texOffs(0, 166).addBox(0.2F, -25F, 3.3F, 12F, 10F, 8F), // mist
                PartPose.offset(0F, 0F, 0F));

        body.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(122, 47).addBox(-12F, 0F, -1F, 24F, 22F, 4F) // cape
                .texOffs(42, 201).addBox(-14F, 16.3F, -1.4F, 8F, 7F, 6F) // cloud
                .texOffs(142, 201).addBox(-12F, 22.3F, 0.6F, 4F, 11F, 1F) // rain
                .texOffs(42, 201).addBox(-9F, 14.3F, -1.7F, 8F, 7F, 6F) // cloud
                .texOffs(142, 201).addBox(-7F, 20.3F, 0.8F, 4F, 11F, 1F) // rain
                .texOffs(42, 201).addBox(-4F, 12.3F, -2F, 8F, 7F, 6F) // cloud
                .texOffs(142, 201).addBox(-2F, 18.3F, 1F, 4F, 11F, 1F) // rain
                .texOffs(42, 201).addBox(1F, 14.3F, -1.7F, 8F, 7F, 6F) // cloud
                .texOffs(142, 201).addBox(3F, 20.3F, 1.2F, 4F, 11F, 1F) // rain
                .texOffs(42, 201).addBox(6F, 16.3F, -1.4F, 8F, 7F, 6F) // cloud
                .texOffs(142, 201).addBox(8F, 22.3F, 1.4F, 4F, 11F, 1F), // rain
                PartPose.offset(0F, -18F, 8F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-8F, -15F, -7F, 16F, 15F, 14F) // face
                .texOffs(188, 102).addBox(-8.5F, -12.2F, 2.8F, 17F, 15F, 6F) // hair
                .texOffs(182, 215).addBox(-1.5F, -8F, -9F, 3F, 5F, 3F) // nose
                .texOffs(208, 201).addBox(-6F, -2.7F, -9.2F, 12F, 6F, 4F) // beard
                .texOffs(194, 215).addBox(-4F, 2F, -10F, 8F, 5F, 3F) // beard
                .texOffs(190, 76).addBox(-9.5F, -11F, -5.3F, 4F, 13F, 10F) // hair
                .texOffs(122, 215).addBox(-9F, -9F, -6F, 2F, 7F, 2F) // gold
                .texOffs(118, 225).addBox(-9F, -2F, -6.4F, 2F, 3F, 2F) // ice
                .texOffs(134, 225).addBox(-7F, -9F, -8.3F, 6F, 2F, 2F) // brow
                .texOffs(190, 76).addBox(5.5F, -11F, -5.3F, 4F, 13F, 10F) // hair
                .texOffs(122, 215).addBox(7F, -9F, -6F, 2F, 7F, 2F) // gold
                .texOffs(118, 225).addBox(7F, -2F, -6.4F, 2F, 3F, 2F) // ice
                .texOffs(134, 225).addBox(1F, -9F, -8.3F, 6F, 2F, 2F), // brow
                PartPose.offset(0F, -21F, -1F));

        head.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(58, 76).addBox(-10F, -16F, -9F, 20F, 6F, 18F) // band
                .texOffs(0, 125).addBox(-10.5F, -11.7F, -9.5F, 21F, 2F, 19F) // gold
                .texOffs(240, 201).addBox(-10.2F, -21F, -9.5F, 4F, 6F, 4F) // spire
                .texOffs(150, 225).addBox(-9.2F, -23F, -8.5F, 2F, 2F, 2F) // gold
                .texOffs(152, 201).addBox(-2F, -23F, -9.5F, 4F, 8F, 4F) // spire
                .texOffs(150, 225).addBox(-1F, -25F, -8.5F, 2F, 2F, 2F) // gold
                .texOffs(240, 201).addBox(6.2F, -21F, -9.5F, 4F, 6F, 4F) // spire
                .texOffs(150, 225).addBox(7.2F, -23F, -8.5F, 2F, 2F, 2F) // gold
                .texOffs(240, 201).addBox(-10.2F, -21F, -2F, 4F, 6F, 4F) // spire
                .texOffs(58, 225).addBox(-2.5F, -17F, -10.25F, 5F, 4F, 2F) // gem
                .texOffs(240, 201).addBox(-10.2F, -21F, 5.5F, 4F, 6F, 4F) // spire
                .texOffs(150, 225).addBox(-9.2F, -23F, 6.5F, 2F, 2F, 2F) // gold
                .texOffs(152, 201).addBox(-2F, -23F, 5.5F, 4F, 8F, 4F) // spire
                .texOffs(150, 225).addBox(-1F, -25F, 6.5F, 2F, 2F, 2F) // gold
                .texOffs(240, 201).addBox(6.2F, -21F, 5.5F, 4F, 6F, 4F) // spire
                .texOffs(150, 225).addBox(7.2F, -23F, 6.5F, 2F, 2F, 2F) // gold
                .texOffs(240, 201).addBox(6.2F, -21F, -2F, 4F, 6F, 4F) // spire
                .texOffs(58, 225).addBox(-2.5F, -17F, 8.25F, 5F, 4F, 2F), // gem
                PartPose.offset(0F, 0F, 0F));

        head.addOrReplaceChild("halo", CubeListBuilder.create()
                .texOffs(126, 225).addBox(14F, -2F, -1F, 2F, 3F, 2F) // drop
                .texOffs(158, 225).addBox(13.27F, -1F, 3.64F, 2F, 2F, 2F) // drop
                .texOffs(126, 225).addBox(11.14F, -2F, 7.82F, 2F, 3F, 2F) // drop
                .texOffs(158, 225).addBox(7.82F, -1F, 11.14F, 2F, 2F, 2F) // drop
                .texOffs(126, 225).addBox(3.64F, -2F, 13.27F, 2F, 3F, 2F) // drop
                .texOffs(158, 225).addBox(-1F, -1F, 14F, 2F, 2F, 2F) // drop
                .texOffs(126, 225).addBox(-5.64F, -2F, 13.27F, 2F, 3F, 2F) // drop
                .texOffs(158, 225).addBox(-9.82F, -1F, 11.14F, 2F, 2F, 2F) // drop
                .texOffs(126, 225).addBox(-13.14F, -2F, 7.82F, 2F, 3F, 2F) // drop
                .texOffs(158, 225).addBox(-15.27F, -1F, 3.64F, 2F, 2F, 2F) // drop
                .texOffs(126, 225).addBox(-16F, -2F, -1F, 2F, 3F, 2F) // drop
                .texOffs(158, 225).addBox(-15.27F, -1F, -5.64F, 2F, 2F, 2F) // drop
                .texOffs(126, 225).addBox(-13.14F, -2F, -9.82F, 2F, 3F, 2F) // drop
                .texOffs(158, 225).addBox(-9.82F, -1F, -13.14F, 2F, 2F, 2F) // drop
                .texOffs(126, 225).addBox(-5.64F, -2F, -15.27F, 2F, 3F, 2F) // drop
                .texOffs(158, 225).addBox(-1F, -1F, -16F, 2F, 2F, 2F) // drop
                .texOffs(126, 225).addBox(3.64F, -2F, -15.27F, 2F, 3F, 2F) // drop
                .texOffs(158, 225).addBox(7.82F, -1F, -13.14F, 2F, 2F, 2F) // drop
                .texOffs(126, 225).addBox(11.14F, -2F, -9.82F, 2F, 3F, 2F) // drop
                .texOffs(158, 225).addBox(13.27F, -1F, -5.64F, 2F, 2F, 2F), // drop
                PartPose.offset(0F, -18F, 0F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(178, 47).addBox(-5F, -3F, -5F, 10F, 16F, 10F) // robe
                .texOffs(40, 166).addBox(-6F, -4.2F, -6F, 12F, 6F, 12F) // yoke
                .texOffs(70, 201).addBox(-5.2F, -6.3F, -4.4F, 10F, 4F, 9F), // mist
                PartPose.offset(-16F, -18F, 0F));

        PartDefinition right_wrist = right_arm.addOrReplaceChild("right_wrist", CubeListBuilder.create()
                .texOffs(0, 102).addBox(-4.5F, -4.5F, -11F, 9F, 9F, 14F) // sleeve
                .texOffs(138, 184).addBox(-5F, -5F, -12F, 10F, 10F, 4F) // belt
                .texOffs(166, 184).addBox(-3.5F, -3.5F, -18F, 7F, 7F, 7F) // skin
                .texOffs(216, 215).addBox(1.5F, -4F, -16F, 3F, 4F, 4F), // skin
                PartPose.offsetAndRotation(0F, 11F, 0F, 0F, 0.48F, 0F));

        PartDefinition right_thigh = king.addOrReplaceChild("right_thigh", CubeListBuilder.create()
                .texOffs(210, 0).addBox(-5.5F, -1F, -6.1F, 11F, 18F, 12F), // folds
                PartPose.offset(-6F, 0F, 0F));

        right_thigh.addOrReplaceChild("right_hem", CubeListBuilder.create()
                .texOffs(210, 0).addBox(-5.5F, 1F, -6F, 11F, 18F, 12F, new CubeDeformation(-2F, -0.7F, -1.4F)) // folds
                .texOffs(12, 0).addBox(-5.45F, -2F, -7F, 11F, 23F, 14F, new CubeDeformation(-1.2F, 0F, -0.6F)) // shreds
                .texOffs(76, 146).addBox(-4F, 18F, -8F, 8F, 8F, 12F), // boot
                PartPose.offset(0F, 15F, 0F));

        king.addOrReplaceChild("right_bank", CubeListBuilder.create()
                .texOffs(60, 47).addBox(-23.48F, 4.98F, -9.98F, 13F, 9F, 18F) // cloud
                .texOffs(80, 125).addBox(-24.47F, 0.97F, -8.37F, 9F, 8F, 13F) // mist
                .texOffs(46, 102).addBox(-25.45F, 5.95F, 6.25F, 11F, 8F, 14F) // cloud
                .texOffs(20, 184).addBox(-30.43F, 4.93F, -5.43F, 9F, 6F, 10F) // mist
                .texOffs(194, 184).addBox(-35.41F, 9.91F, -3.92F, 9F, 5F, 9F) // cloud
                .texOffs(96, 102).addBox(-16.9F, 9.9F, 8.6F, 10F, 6F, 16F) // vapor
                .texOffs(0, 215).addBox(-19.88F, 3.88F, -10.88F, 8F, 5F, 5F) // mist
                .texOffs(168, 201).addBox(-16.36F, 12.86F, -9.56F, 3F, 10F, 2F) // squall
                .texOffs(36, 225).addBox(-19.35F, 12.85F, -8.61F, 3F, 5F, 2F) // squall
                .texOffs(130, 215).addBox(-22.33F, 12.83F, -7.65F, 3F, 7F, 2F) // squall
                .texOffs(198, 201).addBox(-25.31F, 12.81F, -6.69F, 3F, 9F, 2F) // squall
                .texOffs(72, 225).addBox(-28.3F, 12.8F, -5.74F, 3F, 4F, 2F) // squall
                .texOffs(230, 215).addBox(-31.28F, 12.78F, -4.78F, 3F, 6F, 2F) // squall
                .texOffs(26, 215).addBox(-34.26F, 12.76F, -3.82F, 3F, 8F, 2F) // squall
                .texOffs(178, 201).addBox(-27.74F, 12.74F, 3.65F, 8F, 10F, 2F) // squall
                .texOffs(118, 184).addBox(-30.23F, 9.73F, -7.83F, 9F, 14F, 1F) // flash
                .texOffs(58, 184).addBox(-25.21F, 6.71F, 7.69F, 9F, 15F, 1F), // flash
                PartPose.offset(0F, 15F, 0F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(178, 47).addBox(-5F, -3F, -5F, 10F, 16F, 10F) // robe
                .texOffs(40, 166).addBox(-6F, -4.2F, -6F, 12F, 6F, 12F) // yoke
                .texOffs(70, 201).addBox(-5.2F, -6.3F, -4.4F, 10F, 4F, 9F), // mist
                PartPose.offset(16F, -18F, 0F));

        PartDefinition left_wrist = left_arm.addOrReplaceChild("left_wrist", CubeListBuilder.create()
                .texOffs(124, 125).addBox(-4.5F, -4.5F, -9F, 9F, 9F, 12F) // sleeve
                .texOffs(138, 184).addBox(-5F, -5F, -10F, 10F, 10F, 4F) // belt
                .texOffs(36, 215).addBox(-3.5F, -1.5F, -15F, 7F, 4F, 6F) // skin
                .texOffs(240, 215).addBox(-4.5F, -3F, -14F, 2F, 4F, 4F) // skin
                .texOffs(82, 225).addBox(-2.5F, -2.6F, -15.5F, 5F, 1F, 5F), // tithe
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.67F, -0.15F, 0F));

        left_wrist.addOrReplaceChild("fingers", CubeListBuilder.create()
                .texOffs(140, 215).addBox(-3.38F, -1.4F, -5F, 7F, 3F, 6F), // digits
                PartPose.offset(0F, 0.6F, -14F));

        PartDefinition left_thigh = king.addOrReplaceChild("left_thigh", CubeListBuilder.create()
                .texOffs(210, 0).addBox(-5.5F, -1F, -6.1F, 11F, 18F, 12F), // folds
                PartPose.offset(6F, 0F, 0F));

        left_thigh.addOrReplaceChild("left_hem", CubeListBuilder.create()
                .texOffs(210, 0).addBox(-5.5F, 1F, -6F, 11F, 18F, 12F, new CubeDeformation(-2F, -0.7F, -1.4F)) // folds
                .texOffs(12, 0).addBox(-5.45F, -2F, -7F, 11F, 23F, 14F, new CubeDeformation(-1.2F, 0F, -0.6F)) // shreds
                .texOffs(76, 146).addBox(-4F, 18F, -8F, 8F, 8F, 12F), // boot
                PartPose.offset(0F, 15F, 0F));

        king.addOrReplaceChild("left_bank", CubeListBuilder.create()
                .texOffs(148, 102).addBox(17.02F, -11.02F, -7.28F, 8F, 10F, 12F) // mist
                .texOffs(0, 76).addBox(13.03F, -5.03F, -8.97F, 12F, 9F, 17F) // cloud
                .texOffs(164, 146).addBox(19.55F, -6.05F, 1.65F, 9F, 7F, 12F) // mist
                .texOffs(116, 146).addBox(22.57F, -2.07F, -5.33F, 11F, 7F, 13F) // cloud
                .texOffs(0, 201).addBox(27.09F, -5.08F, -3.92F, 8F, 6F, 8F) // mist
                .texOffs(62, 215).addBox(31.1F, 0.9F, -2.5F, 8F, 4F, 6F) // cloud
                .texOffs(134, 76).addBox(4.12F, 3.88F, 8.32F, 10F, 6F, 18F) // cloud
                .texOffs(204, 166).addBox(17.14F, 3.86F, -7.86F, 14F, 5F, 12F) // vapor
                .texOffs(90, 215).addBox(14.65F, -4.15F, -9.85F, 7F, 5F, 5F) // mist
                .texOffs(206, 146).addBox(14.67F, 5.83F, -9.53F, 3F, 17F, 2F) // squall
                .texOffs(32, 201).addBox(17.69F, 5.81F, -8.57F, 3F, 12F, 2F) // squall
                .texOffs(78, 184).addBox(20.7F, 5.8F, -7.62F, 3F, 14F, 2F) // squall
                .texOffs(88, 166).addBox(23.72F, 5.78F, -6.66F, 3F, 16F, 2F) // squall
                .texOffs(108, 201).addBox(26.74F, 5.76F, -5.7F, 3F, 11F, 2F) // squall
                .texOffs(0, 184).addBox(29.76F, 3.75F, -4.75F, 3F, 15F, 2F) // squall
                .texOffs(206, 146).addBox(32.77F, 3.73F, -3.79F, 3F, 17F, 2F) // squall
                .texOffs(216, 146).addBox(21.29F, 3.71F, 3.69F, 8F, 17F, 2F) // squall
                .texOffs(166, 125).addBox(18.81F, 1.69F, -10.29F, 9F, 20F, 1F) // flash
                .texOffs(58, 184).addBox(26.82F, 0.68F, 7.72F, 9F, 15F, 1F), // flash
                PartPose.offset(0F, 15F, 0F));

        right_wrist.addOrReplaceChild("sceptre", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -23F, -1.5F, 3F, 44F, 3F) // shaft
                .texOffs(0, 225).addBox(-2F, -8F, -2F, 4F, 4F, 4F) // gold
                .texOffs(16, 225).addBox(-2.5F, -38F, -2.5F, 5F, 3F, 5F) // gold
                .texOffs(0, 225).addBox(-2F, 4F, -2F, 4F, 4F, 4F) // gold
                .texOffs(16, 225).addBox(-2.5F, -22F, -2.5F, 5F, 3F, 5F) // gold
                .texOffs(166, 215).addBox(-2F, 20F, -2F, 4F, 5F, 4F) // gem
                .texOffs(118, 201).addBox(-3F, -32F, -3F, 6F, 7F, 6F) // core
                .texOffs(102, 225).addBox(2.8F, -32F, -1F, 2F, 4F, 2F) // gold
                .texOffs(102, 225).addBox(4.68F, -35F, -0.92F, 2F, 4F, 2F) // gold
                .texOffs(110, 225).addBox(3.66F, -38F, -0.84F, 2F, 4F, 2F) // bolt
                .texOffs(110, 225).addBox(5.54F, -41F, -0.76F, 2F, 4F, 2F) // bolt
                .texOffs(102, 225).addBox(2.8F, -28F, -1F, 2F, 4F, 2F) // gold
                .texOffs(102, 225).addBox(4.68F, -25F, -0.92F, 2F, 4F, 2F) // gold
                .texOffs(110, 225).addBox(3.66F, -22F, -0.84F, 2F, 4F, 2F) // bolt
                .texOffs(110, 225).addBox(5.54F, -19F, -0.76F, 2F, 4F, 2F) // bolt
                .texOffs(102, 225).addBox(-1F, -32F, 2.8F, 2F, 4F, 2F) // gold
                .texOffs(102, 225).addBox(-0.92F, -35F, 4.68F, 2F, 4F, 2F) // gold
                .texOffs(110, 225).addBox(-0.84F, -38F, 3.66F, 2F, 4F, 2F) // bolt
                .texOffs(110, 225).addBox(-0.76F, -41F, 5.54F, 2F, 4F, 2F) // bolt
                .texOffs(102, 225).addBox(-1F, -28F, 2.8F, 2F, 4F, 2F) // gold
                .texOffs(102, 225).addBox(-0.92F, -25F, 4.68F, 2F, 4F, 2F) // gold
                .texOffs(110, 225).addBox(-0.84F, -22F, 3.66F, 2F, 4F, 2F) // bolt
                .texOffs(110, 225).addBox(-0.76F, -19F, 5.54F, 2F, 4F, 2F) // bolt
                .texOffs(102, 225).addBox(-4.8F, -32F, -1F, 2F, 4F, 2F) // gold
                .texOffs(102, 225).addBox(-6.52F, -35F, -0.92F, 2F, 4F, 2F) // gold
                .texOffs(110, 225).addBox(-5.34F, -38F, -0.84F, 2F, 4F, 2F) // bolt
                .texOffs(110, 225).addBox(-7.06F, -41F, -0.76F, 2F, 4F, 2F) // bolt
                .texOffs(102, 225).addBox(-4.8F, -28F, -1F, 2F, 4F, 2F) // gold
                .texOffs(102, 225).addBox(-6.52F, -25F, -0.92F, 2F, 4F, 2F) // gold
                .texOffs(110, 225).addBox(-5.34F, -22F, -0.84F, 2F, 4F, 2F) // bolt
                .texOffs(110, 225).addBox(-7.06F, -19F, -0.76F, 2F, 4F, 2F) // bolt
                .texOffs(102, 225).addBox(-1F, -32F, -4.8F, 2F, 4F, 2F) // gold
                .texOffs(102, 225).addBox(-0.92F, -35F, -6.52F, 2F, 4F, 2F) // gold
                .texOffs(110, 225).addBox(-0.84F, -38F, -5.34F, 2F, 4F, 2F) // bolt
                .texOffs(110, 225).addBox(-0.76F, -41F, -7.06F, 2F, 4F, 2F) // bolt
                .texOffs(102, 225).addBox(-1F, -28F, -4.8F, 2F, 4F, 2F) // gold
                .texOffs(102, 225).addBox(-0.92F, -25F, -6.52F, 2F, 4F, 2F) // gold
                .texOffs(110, 225).addBox(-0.84F, -22F, -5.34F, 2F, 4F, 2F) // bolt
                .texOffs(110, 225).addBox(-0.76F, -19F, -7.06F, 2F, 4F, 2F) // bolt
                .texOffs(114, 215).addBox(-1F, -43.2F, -1F, 2F, 8F, 2F), // bolt
                PartPose.offsetAndRotation(0F, 0F, -15F, 0F, 0F, -0.19F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
