package darktorch.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** The King of Tithes once the storm has gone out of him: tall, narrow and wet through. The same parts as {@link KingOfTithesModel}, so the same movements fit him. */
public final class KingOfTithesThinModel {
    private KingOfTithesThinModel() {}

    /** Where the nine points of his crown catch light, in the order they do. */
    private static final float[][] POINTS = {{0F, -25F, -6.5F}, {0F, -25F, 6.5F}, {6.7F, -23F, -6.5F}, {-6.7F, -23F, 6.5F}, {-6.7F, -23F, -6.5F}, {6.7F, -23F, 6.5F}, {-6.7F, -22F, 0F}, {6.7F, -22F, 0F}, {0F, -29F, 0F}};

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition king = root.addOrReplaceChild("king", CubeListBuilder.create(),
                PartPose.offset(0F, -17F, 0F));
        PartDefinition body = king.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(114, 0).addBox(-7F, -21F, -4F, 14F, 23F, 8F) // wet
                .texOffs(24, 91).addBox(-7.5F, -4F, -4.5F, 15F, 3F, 9F) // belt
                .texOffs(100, 73).addBox(-8F, -22F, -5F, 16F, 5F, 10F) // yoke
                .texOffs(234, 73).addBox(-4.5F, -17F, -6F, 9F, 10F, 2F) // pectoral
                .texOffs(156, 104).addBox(-2F, -4.6F, -5.6F, 4F, 4F, 2F) // gem
                .texOffs(248, 0).addBox(-6.8F, -17F, -5.3F, 2F, 20F, 2F) // stole
                .texOffs(248, 0).addBox(4.8F, -17F, -5.3F, 2F, 20F, 2F), // stole
                PartPose.offset(0F, 0F, 0F));

        body.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-7.5F, 0F, 0.6F, 15F, 33F, 2F) // cling
                .texOffs(102, 104).addBox(-7F, 33F, 1.6F, 14F, 7F, 0F), // drip
                PartPose.offset(0F, -19F, 4F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-6F, -14F, -6F, 12F, 14F, 12F) // face
                .texOffs(158, 0).addBox(-6.5F, -11.5F, 2.8F, 13F, 26F, 5F) // hair
                .texOffs(66, 104).addBox(-1.5F, -8F, -8F, 3F, 5F, 3F) // nose
                .texOffs(120, 91).addBox(-5F, -2.7F, -8.2F, 10F, 6F, 4F) // beard
                .texOffs(224, 91).addBox(-3.5F, 3F, -8.6F, 7F, 6F, 3F) // beard
                .texOffs(130, 104).addBox(-2F, 9F, -8.2F, 4F, 5F, 2F) // beard
                .texOffs(48, 47).addBox(-7.5F, -10F, -4.6F, 3F, 20F, 6F) // hair
                .texOffs(48, 47).addBox(4.5F, -10F, -4.6F, 3F, 20F, 6F) // hair
                .texOffs(184, 104).addBox(-5.8F, -9F, -7.3F, 5F, 2F, 2F) // brow
                .texOffs(184, 104).addBox(0.8F, -9F, -7.3F, 5F, 2F, 2F), // brow
                PartPose.offset(0F, -21F, -1F));

        PartDefinition crown = head.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(112, 47).addBox(-8F, -16F, -7.5F, 16F, 6F, 15F) // band
                .texOffs(0, 73).addBox(-8.5F, -11.7F, -8F, 17F, 2F, 16F) // gold
                .texOffs(142, 104).addBox(-2.5F, -17F, -8.75F, 5F, 4F, 2F) // gem
                .texOffs(142, 104).addBox(-2.5F, -17F, 6.75F, 5F, 4F, 2F) // gem
                .texOffs(162, 73).addBox(-5F, -19F, -5F, 10F, 4F, 10F) // yoke
                .texOffs(96, 91).addBox(-1.5F, -27F, -1.5F, 3F, 9F, 3F) // spire
                .texOffs(108, 91).addBox(-1.5F, -23F, -8F, 3F, 8F, 3F) // spire
                .texOffs(108, 91).addBox(-1.5F, -23F, 5F, 3F, 8F, 3F) // spire
                .texOffs(244, 91).addBox(5.2F, -21F, -8F, 3F, 6F, 3F) // spire
                .texOffs(244, 91).addBox(-8.2F, -21F, 5F, 3F, 6F, 3F) // spire
                .texOffs(244, 91).addBox(-8.2F, -21F, -8F, 3F, 6F, 3F) // spire
                .texOffs(244, 91).addBox(5.2F, -21F, 5F, 3F, 6F, 3F) // spire
                .texOffs(244, 91).addBox(-8.2F, -20F, -1.5F, 3F, 6F, 3F) // spire
                .texOffs(244, 91).addBox(5.2F, -20F, -1.5F, 3F, 6F, 3F) // spire
                .texOffs(198, 104).addBox(-1F, -25F, -7.5F, 2F, 2F, 2F) // gold
                .texOffs(198, 104).addBox(-1F, -25F, 5.5F, 2F, 2F, 2F) // gold
                .texOffs(198, 104).addBox(5.7F, -23F, -7.5F, 2F, 2F, 2F) // gold
                .texOffs(198, 104).addBox(-7.7F, -23F, 5.5F, 2F, 2F, 2F) // gold
                .texOffs(198, 104).addBox(-7.7F, -23F, -7.5F, 2F, 2F, 2F) // gold
                .texOffs(198, 104).addBox(5.7F, -23F, 5.5F, 2F, 2F, 2F) // gold
                .texOffs(198, 104).addBox(-7.7F, -22F, -1F, 2F, 2F, 2F) // gold
                .texOffs(198, 104).addBox(5.7F, -22F, -1F, 2F, 2F, 2F) // gold
                .texOffs(198, 104).addBox(-1F, -29F, -1F, 2F, 2F, 2F), // gold
                PartPose.offset(0F, 0F, 0F));

        head.addOrReplaceChild("halo", CubeListBuilder.create(),
                PartPose.offset(0F, -18F, 0F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(84, 47).addBox(-3.5F, -2.5F, -3.5F, 7F, 16F, 7F) // wet
                .texOffs(202, 73).addBox(-4F, -4.3F, -4F, 8F, 5F, 8F), // yoke
                PartPose.offset(-11F, -18F, 0F));
        PartDefinition right_wrist = right_arm.addOrReplaceChild("right_wrist", CubeListBuilder.create()
                .texOffs(174, 47).addBox(-3F, -3F, -11F, 6F, 6F, 13F) // wet
                .texOffs(172, 91).addBox(-3.5F, -3.5F, -12F, 7F, 7F, 3F) // belt
                .texOffs(72, 91).addBox(-3F, -3F, -18F, 6F, 6F, 6F) // skin
                .texOffs(52, 104).addBox(1F, -3.5F, -16F, 3F, 4F, 4F) // skin
                .texOffs(244, 47).addBox(-2.5F, 3F, -9F, 5F, 15F, 0F) // drip
                .texOffs(66, 47).addBox(0F, 3F, -10F, 0F, 17F, 9F), // drip
                PartPose.offsetAndRotation(0F, 11F, 0F, 0F, 0.48F, 0F));

        PartDefinition right_thigh = king.addOrReplaceChild("right_thigh", CubeListBuilder.create()
                .texOffs(216, 0).addBox(-4F, -1F, -4.1F, 8F, 18F, 8F), // wet
                PartPose.offset(-3.8F, 0F, 0F));
        right_thigh.addOrReplaceChild("right_hem", CubeListBuilder.create()
                .texOffs(46, 0).addBox(-3.95F, -2F, -4.6F, 8F, 25F, 9F) // wet
                .texOffs(212, 47).addBox(-3F, 18F, -7F, 6F, 8F, 10F), // boot
                PartPose.offset(0F, 15F, 0F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(84, 47).addBox(-3.5F, -2.5F, -3.5F, 7F, 16F, 7F) // wet
                .texOffs(202, 73).addBox(-4F, -4.3F, -4F, 8F, 5F, 8F), // yoke
                PartPose.offset(11F, -18F, 0F));
        PartDefinition left_wrist = left_arm.addOrReplaceChild("left_wrist", CubeListBuilder.create()
                .texOffs(66, 73).addBox(-3F, -3F, -9F, 6F, 6F, 11F) // wet
                .texOffs(172, 91).addBox(-3.5F, -3.5F, -10F, 7F, 7F, 3F) // belt
                .texOffs(148, 91).addBox(-3F, -1.5F, -15F, 6F, 4F, 6F) // skin
                .texOffs(78, 104).addBox(-4F, -3F, -14F, 2F, 4F, 4F) // skin
                .texOffs(244, 47).addBox(-2.5F, 3F, -7F, 5F, 15F, 0F) // drip
                .texOffs(66, 47).addBox(0F, 3F, -8F, 0F, 17F, 9F), // drip
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.67F, -0.15F, 0F));
        left_wrist.addOrReplaceChild("fingers", CubeListBuilder.create()
                .texOffs(200, 91).addBox(-2.9F, -1.4F, -5F, 6F, 3F, 6F), // digits
                PartPose.offset(0F, 0.6F, -14F));

        PartDefinition left_thigh = king.addOrReplaceChild("left_thigh", CubeListBuilder.create()
                .texOffs(216, 0).addBox(-4F, -1F, -4.1F, 8F, 18F, 8F), // wet
                PartPose.offset(3.8F, 0F, 0.15F));
        left_thigh.addOrReplaceChild("left_hem", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-4.05F, -2.1F, -4.6F, 8F, 25F, 9F) // downpour
                .texOffs(194, 0).addBox(-2.5F, 3F, -3F, 5F, 23F, 6F), // downpour
                PartPose.offset(0F, 15F, 0F));

        right_wrist.addOrReplaceChild("sceptre", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -23F, -1.5F, 3F, 44F, 3F) // shaft
                .texOffs(36, 104).addBox(-2F, -8F, -2F, 4F, 4F, 4F) // gold
                .texOffs(16, 104).addBox(-2.5F, -38F, -2.5F, 5F, 3F, 5F) // gold
                .texOffs(36, 104).addBox(-2F, 4F, -2F, 4F, 4F, 4F) // gold
                .texOffs(16, 104).addBox(-2.5F, -22F, -2.5F, 5F, 3F, 5F) // gold
                .texOffs(0, 104).addBox(-2F, 20F, -2F, 4F, 5F, 4F) // gem
                .texOffs(0, 91).addBox(-3F, -32F, -3F, 6F, 7F, 6F) // core
                .texOffs(168, 104).addBox(2.8F, -32F, -1F, 2F, 4F, 2F) // gold
                .texOffs(168, 104).addBox(4.68F, -35F, -0.92F, 2F, 4F, 2F) // gold
                .texOffs(176, 104).addBox(3.66F, -38F, -0.84F, 2F, 4F, 2F) // bolt
                .texOffs(176, 104).addBox(5.54F, -41F, -0.76F, 2F, 4F, 2F) // bolt
                .texOffs(168, 104).addBox(2.8F, -28F, -1F, 2F, 4F, 2F) // gold
                .texOffs(168, 104).addBox(4.68F, -25F, -0.92F, 2F, 4F, 2F) // gold
                .texOffs(176, 104).addBox(3.66F, -22F, -0.84F, 2F, 4F, 2F) // bolt
                .texOffs(176, 104).addBox(5.54F, -19F, -0.76F, 2F, 4F, 2F) // bolt
                .texOffs(168, 104).addBox(-1F, -32F, 2.8F, 2F, 4F, 2F) // gold
                .texOffs(168, 104).addBox(-0.92F, -35F, 4.68F, 2F, 4F, 2F) // gold
                .texOffs(176, 104).addBox(-0.84F, -38F, 3.66F, 2F, 4F, 2F) // bolt
                .texOffs(176, 104).addBox(-0.76F, -41F, 5.54F, 2F, 4F, 2F) // bolt
                .texOffs(168, 104).addBox(-1F, -28F, 2.8F, 2F, 4F, 2F) // gold
                .texOffs(168, 104).addBox(-0.92F, -25F, 4.68F, 2F, 4F, 2F) // gold
                .texOffs(176, 104).addBox(-0.84F, -22F, 3.66F, 2F, 4F, 2F) // bolt
                .texOffs(176, 104).addBox(-0.76F, -19F, 5.54F, 2F, 4F, 2F) // bolt
                .texOffs(168, 104).addBox(-4.8F, -32F, -1F, 2F, 4F, 2F) // gold
                .texOffs(168, 104).addBox(-6.52F, -35F, -0.92F, 2F, 4F, 2F) // gold
                .texOffs(176, 104).addBox(-5.34F, -38F, -0.84F, 2F, 4F, 2F) // bolt
                .texOffs(176, 104).addBox(-7.06F, -41F, -0.76F, 2F, 4F, 2F) // bolt
                .texOffs(168, 104).addBox(-4.8F, -28F, -1F, 2F, 4F, 2F) // gold
                .texOffs(168, 104).addBox(-6.52F, -25F, -0.92F, 2F, 4F, 2F) // gold
                .texOffs(176, 104).addBox(-5.34F, -22F, -0.84F, 2F, 4F, 2F) // bolt
                .texOffs(176, 104).addBox(-7.06F, -19F, -0.76F, 2F, 4F, 2F) // bolt
                .texOffs(168, 104).addBox(-1F, -32F, -4.8F, 2F, 4F, 2F) // gold
                .texOffs(168, 104).addBox(-0.92F, -35F, -6.52F, 2F, 4F, 2F) // gold
                .texOffs(176, 104).addBox(-0.84F, -38F, -5.34F, 2F, 4F, 2F) // bolt
                .texOffs(176, 104).addBox(-0.76F, -41F, -7.06F, 2F, 4F, 2F) // bolt
                .texOffs(168, 104).addBox(-1F, -28F, -4.8F, 2F, 4F, 2F) // gold
                .texOffs(168, 104).addBox(-0.92F, -25F, -6.52F, 2F, 4F, 2F) // gold
                .texOffs(176, 104).addBox(-0.84F, -22F, -5.34F, 2F, 4F, 2F) // bolt
                .texOffs(176, 104).addBox(-0.76F, -19F, -7.06F, 2F, 4F, 2F) // bolt
                .texOffs(192, 91).addBox(-1F, -43.2F, -1F, 2F, 8F, 2F), // bolt
                PartPose.offsetAndRotation(0F, 0F, -15F, 0F, 0F, -0.19F));

        PartDefinition storm = root.addOrReplaceChild("storm", CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        for (int i = 0; i < 8; i++) storm.addOrReplaceChild("swirl" + i, CubeListBuilder.create(), PartPose.ZERO); // the clouds have gone out of him, but his movements still name them

        for (int i = 0; i < 9; i++) crown.addOrReplaceChild("lit" + i, CubeListBuilder.create()
                .texOffs(90, 104).addBox(-1.5F, -3F, -1.5F, 3F, 5F, 3F) // blaze
                .texOffs(91, 108).addBox(-0.5F, -5F, -0.5F, 1F, 2F, 1F), // tongue
                PartPose.offset(POINTS[i][0], POINTS[i][1], POINTS[i][2]));
        PartDefinition blaze = crown.addOrReplaceChild("blaze", CubeListBuilder.create(), PartPose.offset(0F, -17F, 0F));
        for (int i = 0; i < 8; i++) blaze.addOrReplaceChild("ray" + i, CubeListBuilder.create()
                .texOffs(152, 73).addBox(-2.5F, -15F, 0F, 5F, 15F, 0F), // ray
                PartPose.offsetAndRotation(9F * Mth.sin(i * 0.7854F), 0F, 9F * Mth.cos(i * 0.7854F), -0.25F, i * 0.7854F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
