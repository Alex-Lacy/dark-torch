package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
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
                .texOffs(62, 0).addBox(-10F, -21F, -6F, 20F, 23F, 12F) // robe
                .texOffs(0, 116).addBox(-10.5F, -4F, -6.5F, 21F, 4F, 13F) // belt
                .texOffs(0, 96).addBox(-12F, -22F, -7F, 24F, 6F, 14F) // yoke
                .texOffs(152, 116).addBox(-6.5F, -19F, -8F, 13F, 13F, 2F) // pectoral
                .texOffs(100, 146).addBox(-2F, -5F, -7.5F, 4F, 4F, 2F) // gem
                .texOffs(106, 116).addBox(-9.5F, -18F, -7.3F, 3F, 14F, 2F) // stole
                .texOffs(68, 116).addBox(-16F, -24.4F, 1F, 10F, 8F, 9F) // cloud
                .texOffs(156, 96).addBox(-12.2F, -25F, 3.3F, 12F, 10F, 8F) // mist
                .texOffs(106, 116).addBox(6.5F, -18F, -7.3F, 3F, 14F, 2F) // stole
                .texOffs(68, 116).addBox(6F, -24.4F, 1F, 10F, 8F, 9F) // cloud
                .texOffs(156, 96).addBox(0.2F, -25F, 3.3F, 12F, 10F, 8F), // mist
                PartPose.offset(0F, 0F, 0F));

        body.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-12F, 0F, -1F, 24F, 22F, 4F) // cape
                .texOffs(0, 133).addBox(-14F, 16.3F, -1.4F, 8F, 7F, 6F) // cloud
                .texOffs(120, 133).addBox(-12F, 22.3F, 0.6F, 4F, 11F, 1F) // rain
                .texOffs(0, 133).addBox(-9F, 14.3F, -1.7F, 8F, 7F, 6F) // cloud
                .texOffs(120, 133).addBox(-7F, 20.3F, 0.8F, 4F, 11F, 1F) // rain
                .texOffs(0, 133).addBox(-4F, 12.3F, -2F, 8F, 7F, 6F) // cloud
                .texOffs(120, 133).addBox(-2F, 18.3F, 1F, 4F, 11F, 1F) // rain
                .texOffs(0, 133).addBox(1F, 14.3F, -1.7F, 8F, 7F, 6F) // cloud
                .texOffs(120, 133).addBox(3F, 20.3F, 1.2F, 4F, 11F, 1F) // rain
                .texOffs(0, 133).addBox(6F, 16.3F, -1.4F, 8F, 7F, 6F) // cloud
                .texOffs(120, 133).addBox(8F, 22.3F, 1.4F, 4F, 11F, 1F), // rain
                PartPose.offset(0F, -18F, 8F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(172, 0).addBox(-8F, -15F, -7F, 16F, 15F, 14F) // face
                .texOffs(54, 73).addBox(-8.5F, -12.2F, 2.8F, 17F, 15F, 6F) // hair
                .texOffs(16, 146).addBox(-1.5F, -8F, -9F, 3F, 5F, 3F) // nose
                .texOffs(158, 133).addBox(-6F, -3F, -9.2F, 12F, 6F, 4F) // beard
                .texOffs(28, 146).addBox(-4F, 2F, -10F, 8F, 5F, 3F) // beard
                .texOffs(172, 47).addBox(-9.5F, -11F, -5.3F, 4F, 13F, 10F) // hair
                .texOffs(244, 133).addBox(-9F, -9F, -6F, 2F, 7F, 2F) // gold
                .texOffs(142, 146).addBox(-9F, -2F, -6.4F, 2F, 3F, 2F) // ice
                .texOffs(158, 146).addBox(-7F, -9F, -8.3F, 6F, 2F, 2F) // brow
                .texOffs(172, 47).addBox(5.5F, -11F, -5.3F, 4F, 13F, 10F) // hair
                .texOffs(244, 133).addBox(7F, -9F, -6F, 2F, 7F, 2F) // gold
                .texOffs(142, 146).addBox(7F, -2F, -6.4F, 2F, 3F, 2F) // ice
                .texOffs(158, 146).addBox(1F, -9F, -8.3F, 6F, 2F, 2F), // brow
                PartPose.offset(0F, -21F, -1F));

        head.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(96, 47).addBox(-10F, -16F, -9F, 20F, 6F, 18F) // band
                .texOffs(100, 73).addBox(-10.5F, -11.7F, -9.5F, 21F, 2F, 19F) // gold
                .texOffs(190, 133).addBox(-10.2F, -21F, -9.5F, 4F, 6F, 4F) // spire
                .texOffs(174, 146).addBox(-9.2F, -23F, -8.5F, 2F, 2F, 2F) // gold
                .texOffs(130, 133).addBox(-2F, -23F, -9.5F, 4F, 8F, 4F) // spire
                .texOffs(174, 146).addBox(-1F, -25F, -8.5F, 2F, 2F, 2F) // gold
                .texOffs(190, 133).addBox(6.2F, -21F, -9.5F, 4F, 6F, 4F) // spire
                .texOffs(174, 146).addBox(7.2F, -23F, -8.5F, 2F, 2F, 2F) // gold
                .texOffs(190, 133).addBox(-10.2F, -21F, -2F, 4F, 6F, 4F) // spire
                .texOffs(112, 146).addBox(-2.5F, -17F, -10.25F, 5F, 4F, 2F) // gem
                .texOffs(190, 133).addBox(-10.2F, -21F, 5.5F, 4F, 6F, 4F) // spire
                .texOffs(174, 146).addBox(-9.2F, -23F, 6.5F, 2F, 2F, 2F) // gold
                .texOffs(130, 133).addBox(-2F, -23F, 5.5F, 4F, 8F, 4F) // spire
                .texOffs(174, 146).addBox(-1F, -25F, 6.5F, 2F, 2F, 2F) // gold
                .texOffs(190, 133).addBox(6.2F, -21F, 5.5F, 4F, 6F, 4F) // spire
                .texOffs(174, 146).addBox(7.2F, -23F, 6.5F, 2F, 2F, 2F) // gold
                .texOffs(190, 133).addBox(6.2F, -21F, -2F, 4F, 6F, 4F) // spire
                .texOffs(112, 146).addBox(-2.5F, -17F, 8.25F, 5F, 4F, 2F), // gem
                PartPose.offset(0F, 0F, 0F));

        head.addOrReplaceChild("halo", CubeListBuilder.create()
                .texOffs(150, 146).addBox(14F, -2F, -1F, 2F, 3F, 2F) // drop
                .texOffs(182, 146).addBox(13.27F, -1F, 3.64F, 2F, 2F, 2F) // drop
                .texOffs(150, 146).addBox(11.14F, -2F, 7.82F, 2F, 3F, 2F) // drop
                .texOffs(182, 146).addBox(7.82F, -1F, 11.14F, 2F, 2F, 2F) // drop
                .texOffs(150, 146).addBox(3.64F, -2F, 13.27F, 2F, 3F, 2F) // drop
                .texOffs(182, 146).addBox(-1F, -1F, 14F, 2F, 2F, 2F) // drop
                .texOffs(150, 146).addBox(-5.64F, -2F, 13.27F, 2F, 3F, 2F) // drop
                .texOffs(182, 146).addBox(-9.82F, -1F, 11.14F, 2F, 2F, 2F) // drop
                .texOffs(150, 146).addBox(-13.14F, -2F, 7.82F, 2F, 3F, 2F) // drop
                .texOffs(182, 146).addBox(-15.27F, -1F, 3.64F, 2F, 2F, 2F) // drop
                .texOffs(150, 146).addBox(-16F, -2F, -1F, 2F, 3F, 2F) // drop
                .texOffs(182, 146).addBox(-15.27F, -1F, -5.64F, 2F, 2F, 2F) // drop
                .texOffs(150, 146).addBox(-13.14F, -2F, -9.82F, 2F, 3F, 2F) // drop
                .texOffs(182, 146).addBox(-9.82F, -1F, -13.14F, 2F, 2F, 2F) // drop
                .texOffs(150, 146).addBox(-5.64F, -2F, -15.27F, 2F, 3F, 2F) // drop
                .texOffs(182, 146).addBox(-1F, -1F, -16F, 2F, 2F, 2F) // drop
                .texOffs(150, 146).addBox(3.64F, -2F, -15.27F, 2F, 3F, 2F) // drop
                .texOffs(182, 146).addBox(7.82F, -1F, -13.14F, 2F, 2F, 2F) // drop
                .texOffs(150, 146).addBox(11.14F, -2F, -9.82F, 2F, 3F, 2F) // drop
                .texOffs(182, 146).addBox(13.27F, -1F, -5.64F, 2F, 2F, 2F), // drop
                PartPose.offset(0F, -18F, 0F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(56, 47).addBox(-5F, -3F, -5F, 10F, 16F, 10F) // robe
                .texOffs(196, 96).addBox(-6F, -4.2F, -6F, 12F, 6F, 12F) // yoke
                .texOffs(28, 133).addBox(-5.2F, -6.3F, -4.4F, 10F, 4F, 9F), // mist
                PartPose.offset(-16F, -18F, 0F));

        PartDefinition right_wrist = right_arm.addOrReplaceChild("right_wrist", CubeListBuilder.create()
                .texOffs(200, 47).addBox(-4.5F, -4.5F, -11F, 9F, 9F, 14F) // sleeve
                .texOffs(182, 116).addBox(-5F, -5F, -12F, 10F, 10F, 4F) // belt
                .texOffs(210, 116).addBox(-3.5F, -3.5F, -18F, 7F, 7F, 7F) // skin
                .texOffs(50, 146).addBox(1.5F, -4F, -16F, 3F, 4F, 4F), // skin
                PartPose.offsetAndRotation(0F, 11F, 0F, 0F, 0.48F, 0F));

        PartDefinition right_thigh = king.addOrReplaceChild("right_thigh", CubeListBuilder.create()
                .texOffs(126, 0).addBox(-5.5F, -1F, -6.1F, 11F, 18F, 12F), // robe
                PartPose.offset(-5.6F, 0F, 0F));

        right_thigh.addOrReplaceChild("right_hem", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-5.45F, -2F, -7F, 11F, 22F, 14F) // skirt
                .texOffs(76, 96).addBox(-4F, 18F, -8F, 8F, 8F, 12F) // boot
                .texOffs(0, 73).addBox(-5.4F, 10F, -8.3F, 11F, 7F, 16F) // cloud
                .texOffs(116, 96).addBox(-9F, 7F, -6F, 8F, 7F, 12F) // mist
                .texOffs(116, 116).addBox(-12F, 12F, -5F, 8F, 6F, 10F) // cloud
                .texOffs(66, 133).addBox(-12.5F, 10F, -3.7F, 7F, 5F, 8F) // mist
                .texOffs(206, 133).addBox(-15F, 14.5F, -3F, 6F, 4F, 6F) // cloud
                .texOffs(230, 133).addBox(-3F, 15F, -9.2F, 2F, 9F, 1F) // rain
                .texOffs(152, 133).addBox(-5.7F, 15F, -9.04F, 2F, 10F, 1F) // rain
                .texOffs(146, 133).addBox(-8.4F, 15F, -8.88F, 2F, 11F, 1F) // rain
                .texOffs(230, 133).addBox(-11.1F, 15F, -5.12F, 2F, 9F, 1F) // rain
                .texOffs(152, 133).addBox(-13.8F, 15F, -3.96F, 2F, 10F, 1F) // rain
                .texOffs(146, 133).addBox(-16.5F, 15F, -2.8F, 2F, 11F, 1F), // rain
                PartPose.offset(0F, 15F, 0F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(56, 47).addBox(-5F, -3F, -5F, 10F, 16F, 10F) // robe
                .texOffs(196, 96).addBox(-6F, -4.2F, -6F, 12F, 6F, 12F) // yoke
                .texOffs(28, 133).addBox(-5.2F, -6.3F, -4.4F, 10F, 4F, 9F), // mist
                PartPose.offset(16F, -18F, 0F));

        left_arm.addOrReplaceChild("left_wrist", CubeListBuilder.create()
                .texOffs(180, 73).addBox(-4.5F, -4.5F, -9F, 9F, 9F, 12F) // sleeve
                .texOffs(182, 116).addBox(-5F, -5F, -10F, 10F, 10F, 4F) // belt
                .texOffs(210, 116).addBox(-3.5F, -3.5F, -16F, 7F, 7F, 7F) // skin
                .texOffs(50, 146).addBox(-4.5F, -4F, -14F, 3F, 4F, 4F), // skin
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.67F, -0.15F, 0F));

        PartDefinition left_thigh = king.addOrReplaceChild("left_thigh", CubeListBuilder.create()
                .texOffs(126, 0).addBox(-5.5F, -1F, -6.1F, 11F, 18F, 12F), // robe
                PartPose.offset(5.6F, 0F, 0F));

        left_thigh.addOrReplaceChild("left_hem", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-5.45F, -2F, -7F, 11F, 22F, 14F) // skirt
                .texOffs(76, 96).addBox(-4F, 18F, -8F, 8F, 8F, 12F) // boot
                .texOffs(0, 73).addBox(-5.4F, 10F, -8.3F, 11F, 7F, 16F) // cloud
                .texOffs(116, 96).addBox(1F, 7F, -6F, 8F, 7F, 12F) // mist
                .texOffs(116, 116).addBox(4F, 12F, -5F, 8F, 6F, 10F) // cloud
                .texOffs(66, 133).addBox(5.5F, 10F, -3.7F, 7F, 5F, 8F) // mist
                .texOffs(206, 133).addBox(9F, 14.5F, -3F, 6F, 4F, 6F) // cloud
                .texOffs(230, 133).addBox(1F, 15F, -9.2F, 2F, 9F, 1F) // rain
                .texOffs(152, 133).addBox(3.7F, 15F, -9.04F, 2F, 10F, 1F) // rain
                .texOffs(146, 133).addBox(6.4F, 15F, -8.88F, 2F, 11F, 1F) // rain
                .texOffs(230, 133).addBox(9.1F, 15F, -5.12F, 2F, 9F, 1F) // rain
                .texOffs(152, 133).addBox(11.8F, 15F, -3.96F, 2F, 10F, 1F) // rain
                .texOffs(146, 133).addBox(14.5F, 15F, -2.8F, 2F, 11F, 1F), // rain
                PartPose.offset(0F, 15F, 0F));

        right_wrist.addOrReplaceChild("sceptre", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -23F, -1.5F, 3F, 44F, 3F) // shaft
                .texOffs(64, 146).addBox(-2F, -8F, -2F, 4F, 4F, 4F) // gold
                .texOffs(80, 146).addBox(-2.5F, -38F, -2.5F, 5F, 3F, 5F) // gold
                .texOffs(64, 146).addBox(-2F, 4F, -2F, 4F, 4F, 4F) // gold
                .texOffs(80, 146).addBox(-2.5F, -22F, -2.5F, 5F, 3F, 5F) // gold
                .texOffs(0, 146).addBox(-2F, 20F, -2F, 4F, 5F, 4F) // gem
                .texOffs(96, 133).addBox(-3F, -32F, -3F, 6F, 7F, 6F) // core
                .texOffs(126, 146).addBox(2.8F, -32F, -1F, 2F, 4F, 2F) // gold
                .texOffs(126, 146).addBox(4.68F, -35F, -0.92F, 2F, 4F, 2F) // gold
                .texOffs(134, 146).addBox(3.66F, -38F, -0.84F, 2F, 4F, 2F) // bolt
                .texOffs(134, 146).addBox(5.54F, -41F, -0.76F, 2F, 4F, 2F) // bolt
                .texOffs(126, 146).addBox(2.8F, -28F, -1F, 2F, 4F, 2F) // gold
                .texOffs(126, 146).addBox(4.68F, -25F, -0.92F, 2F, 4F, 2F) // gold
                .texOffs(134, 146).addBox(3.66F, -22F, -0.84F, 2F, 4F, 2F) // bolt
                .texOffs(134, 146).addBox(5.54F, -19F, -0.76F, 2F, 4F, 2F) // bolt
                .texOffs(126, 146).addBox(-1F, -32F, 2.8F, 2F, 4F, 2F) // gold
                .texOffs(126, 146).addBox(-0.92F, -35F, 4.68F, 2F, 4F, 2F) // gold
                .texOffs(134, 146).addBox(-0.84F, -38F, 3.66F, 2F, 4F, 2F) // bolt
                .texOffs(134, 146).addBox(-0.76F, -41F, 5.54F, 2F, 4F, 2F) // bolt
                .texOffs(126, 146).addBox(-1F, -28F, 2.8F, 2F, 4F, 2F) // gold
                .texOffs(126, 146).addBox(-0.92F, -25F, 4.68F, 2F, 4F, 2F) // gold
                .texOffs(134, 146).addBox(-0.84F, -22F, 3.66F, 2F, 4F, 2F) // bolt
                .texOffs(134, 146).addBox(-0.76F, -19F, 5.54F, 2F, 4F, 2F) // bolt
                .texOffs(126, 146).addBox(-4.8F, -32F, -1F, 2F, 4F, 2F) // gold
                .texOffs(126, 146).addBox(-6.52F, -35F, -0.92F, 2F, 4F, 2F) // gold
                .texOffs(134, 146).addBox(-5.34F, -38F, -0.84F, 2F, 4F, 2F) // bolt
                .texOffs(134, 146).addBox(-7.06F, -41F, -0.76F, 2F, 4F, 2F) // bolt
                .texOffs(126, 146).addBox(-4.8F, -28F, -1F, 2F, 4F, 2F) // gold
                .texOffs(126, 146).addBox(-6.52F, -25F, -0.92F, 2F, 4F, 2F) // gold
                .texOffs(134, 146).addBox(-5.34F, -22F, -0.84F, 2F, 4F, 2F) // bolt
                .texOffs(134, 146).addBox(-7.06F, -19F, -0.76F, 2F, 4F, 2F) // bolt
                .texOffs(126, 146).addBox(-1F, -32F, -4.8F, 2F, 4F, 2F) // gold
                .texOffs(126, 146).addBox(-0.92F, -35F, -6.52F, 2F, 4F, 2F) // gold
                .texOffs(134, 146).addBox(-0.84F, -38F, -5.34F, 2F, 4F, 2F) // bolt
                .texOffs(134, 146).addBox(-0.76F, -41F, -7.06F, 2F, 4F, 2F) // bolt
                .texOffs(126, 146).addBox(-1F, -28F, -4.8F, 2F, 4F, 2F) // gold
                .texOffs(126, 146).addBox(-0.92F, -25F, -6.52F, 2F, 4F, 2F) // gold
                .texOffs(134, 146).addBox(-0.84F, -22F, -5.34F, 2F, 4F, 2F) // bolt
                .texOffs(134, 146).addBox(-0.76F, -19F, -7.06F, 2F, 4F, 2F) // bolt
                .texOffs(236, 133).addBox(-1F, -43.2F, -1F, 2F, 8F, 2F), // bolt
                PartPose.offsetAndRotation(0F, 0F, -15F, 0F, 0F, -0.19F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
