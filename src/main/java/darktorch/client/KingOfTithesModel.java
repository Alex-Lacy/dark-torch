package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

public class KingOfTithesModel extends EntityModel<LivingEntityRenderState> {
    public KingOfTithesModel(ModelPart root) {
        super(root, RenderTypes::entityTranslucent); // his clouds are partly see-through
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

        PartDefinition storm = root.addOrReplaceChild("storm", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));

        PartDefinition cloud0 = storm.addOrReplaceChild("cloud0", CubeListBuilder.create()
                .texOffs(0, 76).addBox(-6F, -3F, -9F, 12F, 9F, 17F) // cloud
                .texOffs(148, 102).addBox(-6.97F, -8.97F, -4.97F, 8F, 10F, 12F) // mist
                .texOffs(164, 146).addBox(-0.94F, -6.94F, -7.94F, 9F, 7F, 12F) // mist
                .texOffs(204, 166).addBox(-7.91F, 3.09F, -4.91F, 14F, 5F, 12F) // vapor
                .texOffs(206, 146).addBox(-4.88F, 6.12F, -4.88F, 3F, 17F, 2F) // squall
                .texOffs(32, 201).addBox(-0.85F, 6.15F, -1.85F, 3F, 12F, 2F) // squall
                .texOffs(78, 184).addBox(2.18F, 6.18F, -5.82F, 3F, 14F, 2F) // squall
                .texOffs(216, 146).addBox(-4.79F, 6.21F, 3.21F, 8F, 17F, 2F) // squall
                .texOffs(108, 201).addBox(4.24F, 6.24F, 1.24F, 3F, 11F, 2F), // squall
                PartPose.offset(26.6F, 0F, 4.7F));
        cloud0.addOrReplaceChild("bolt", CubeListBuilder.create()
                .texOffs(166, 125).addBox(-4F, 4F, -1F, 9F, 20F, 1F), // flash
                PartPose.offset(0F, 0F, 0F));

        PartDefinition cloud1 = storm.addOrReplaceChild("cloud1", CubeListBuilder.create()
                .texOffs(60, 47).addBox(-7F, -3F, -9F, 13F, 9F, 18F) // cloud
                .texOffs(80, 125).addBox(-1.97F, -6.97F, -6.97F, 9F, 8F, 13F) // mist
                .texOffs(20, 184).addBox(-7.94F, -5.94F, -1.94F, 9F, 6F, 10F) // mist
                .texOffs(168, 201).addBox(-4.91F, 5.09F, -5.91F, 3F, 10F, 2F) // squall
                .texOffs(130, 215).addBox(-0.88F, 5.12F, -2.88F, 3F, 7F, 2F) // squall
                .texOffs(198, 201).addBox(3.15F, 5.15F, -5.85F, 3F, 9F, 2F) // squall
                .texOffs(178, 201).addBox(-3.82F, 5.18F, 4.18F, 8F, 10F, 2F), // squall
                PartPose.offset(-26.7F, 6F, 3.8F));
        cloud1.addOrReplaceChild("bolt", CubeListBuilder.create()
                .texOffs(118, 184).addBox(-4F, 4F, 0F, 9F, 14F, 1F), // flash
                PartPose.offset(0F, 0F, 0F));

        PartDefinition cloud2 = storm.addOrReplaceChild("cloud2", CubeListBuilder.create()
                .texOffs(116, 146).addBox(-5F, -3F, -6F, 11F, 7F, 13F) // cloud
                .texOffs(0, 201).addBox(-5.97F, -5.97F, -2.97F, 8F, 6F, 8F) // mist
                .texOffs(0, 215).addBox(0.06F, -4.94F, -4.94F, 8F, 5F, 5F) // mist
                .texOffs(108, 201).addBox(-2.91F, 3.09F, -2.91F, 3F, 11F, 2F) // squall
                .texOffs(198, 201).addBox(2.12F, 3.12F, 1.12F, 3F, 9F, 2F), // squall
                PartPose.offset(15.9F, 9F, 25.4F));
        cloud2.addOrReplaceChild("bolt", CubeListBuilder.create()
                .texOffs(58, 184).addBox(-4F, 2F, 2F, 9F, 15F, 1F), // flash
                PartPose.offset(0F, 0F, 0F));

        storm.addOrReplaceChild("cloud3", CubeListBuilder.create()
                .texOffs(46, 102).addBox(-5F, -3F, -7F, 11F, 8F, 14F) // cloud
                .texOffs(20, 184).addBox(-2.97F, -5.97F, -5.97F, 9F, 6F, 10F) // mist
                .texOffs(90, 215).addBox(-6.94F, -1.94F, 1.06F, 7F, 5F, 5F) // mist
                .texOffs(32, 201).addBox(-2.91F, 4.09F, -2.91F, 3F, 12F, 2F) // squall
                .texOffs(168, 201).addBox(2.12F, 4.12F, 2.12F, 3F, 10F, 2F), // squall
                PartPose.offset(-16.4F, 2F, 26.3F));

        storm.addOrReplaceChild("cloud4", CubeListBuilder.create()
                .texOffs(62, 215).addBox(-4F, -2F, -3F, 8F, 4F, 6F) // cloud
                .texOffs(90, 215).addBox(-1.97F, -3.97F, -2.97F, 7F, 5F, 5F), // mist
                PartPose.offset(38F, 10F, 0F));

        storm.addOrReplaceChild("cloud5", CubeListBuilder.create()
                .texOffs(194, 184).addBox(-4F, -2F, -4F, 9F, 5F, 9F) // cloud
                .texOffs(0, 215).addBox(-2.97F, -3.97F, -2.97F, 8F, 5F, 5F), // mist
                PartPose.offset(-27.6F, -10F, 23.1F));

        storm.addOrReplaceChild("cloud6", CubeListBuilder.create()
                .texOffs(0, 201).addBox(-4F, -3F, -4F, 8F, 6F, 8F) // mist
                .texOffs(62, 215).addBox(-6.97F, -0.97F, -1.97F, 8F, 4F, 6F), // cloud
                PartPose.offset(-14F, 15F, -38.5F));

        storm.addOrReplaceChild("cloud7", CubeListBuilder.create()
                .texOffs(96, 102).addBox(-5F, -2F, -8F, 10F, 6F, 16F) // vapor
                .texOffs(90, 215).addBox(-2.97F, -4.97F, -3.97F, 7F, 5F, 5F) // mist
                .texOffs(62, 215).addBox(-5.94F, -2.94F, 2.06F, 8F, 4F, 6F), // cloud
                PartPose.offset(5F, -24F, 28.6F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    // How each cloud wanders: angle in degrees around him, how far it sways, distance, height, seconds for one wander.
    // A cloud with no sway goes all the way round. The big ones keep to his sides and back, so his legs stay in sight.
    private static final float[][] CLOUDS = {
        {10F, 24F, 27F, 0F, 11F},
        {172F, 22F, 27F, 6F, 13F},
        {58F, 26F, 30F, 9F, 9.5F},
        {122F, 28F, 31F, 2F, 14.5F},
        {0F, 0F, 38F, 0F, 21F},
        {140F, 0F, 36F, -10F, -29F},
        {250F, 0F, 41F, 5F, 37F},
        {80F, 38F, 29F, -24F, 17F},
    };

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        drift(root().getChild("storm"), state.ageInTicks / 20F, state.walkAnimationSpeed, 0F);
    }

    /**
     * Moves the storm. It runs on its own clock, so it never starts over when he changes what he is doing.
     *
     * @param walking   0 standing to 1 walking: the clouds fall behind him
     * @param enthroned 0 standing to 1 seated: the clouds spread to either side of the throne, clear of its arms and back
     */
    public static void drift(ModelPart storm, float seconds, float walking, float enthroned) {
        for (int i = 0; i < CLOUDS.length; i++) {
            float[] c = CLOUDS[i];
            ModelPart cloud = storm.getChild("cloud" + i);
            float turn = seconds / c[4] * Mth.TWO_PI + i * 2.4F;
            float angle = c[0] * Mth.DEG_TO_RAD + (c[1] == 0F ? turn : c[1] * Mth.DEG_TO_RAD * Mth.sin(turn));
            float far = c[2] + 3.5F * Mth.sin(turn * 1.7F + i);
            boolean small = i > 3;
            if (c[1] != 0F) {
                float side = angle < Mth.HALF_PI ? angle * 0.35F : Mth.PI - (Mth.PI - angle) * 0.35F;
                angle = Mth.lerp(enthroned, angle, side);
            }
            far += 15F * enthroned;
            // the light ones are left behind most when he walks
            float trail = Math.min(walking, 1F) * (small ? 16F : 9F);
            cloud.x = far * Mth.cos(angle);
            cloud.y = c[3] + (small ? 4F : 2.5F) * Mth.sin(seconds * (0.9F + 0.13F * i) + i) - trail * 0.15F;
            cloud.z = far * Mth.sin(angle) + trail;
            cloud.yRot = 0.5F * Mth.sin(turn * 0.8F + i * 1.3F);
            cloud.xRot = trail * 0.012F;
            cloud.zRot = 0.07F * Mth.sin(seconds * 0.7F + i * 2F);
            float swell = 1F + 0.07F * Mth.sin(seconds * 1.1F + i * 1.9F);
            cloud.xScale = swell;
            cloud.yScale = 2F - swell;
            cloud.zScale = swell;
            if (cloud.hasChild("bolt")) {
                // lightning inside a cloud: two or three quick flickers, then dark for a few seconds
                float since = (seconds + i * 1.7F) % (3.1F + i * 0.9F);
                cloud.getChild("bolt").visible = since < 0.5F && since % 0.18F < 0.11F;
            }
        }
    }
}
