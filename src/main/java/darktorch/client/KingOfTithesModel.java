package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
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

    /** Where the nine points of his crown catch light, in the order they do: front and back by turns, so that the count shows from anywhere, and the great one last. */
    private static final float[][] POINTS = {{0F, -24F, -7.5F}, {0F, -24F, 7.5F}, {8.2F, -22F, -7.5F}, {-8.2F, -22F, 7.5F}, {-8.2F, -22F, -7.5F}, {8.2F, -22F, 7.5F}, {-8.2F, -22F, 0F}, {8.2F, -22F, 0F}, {0F, -29F, 0F}};

    /** A light for each point of a crown ("lit0" to "lit8"), and the rays round it when all nine burn ("blaze"). */
    private static void light(PartDefinition crown, float[][] points, CubeListBuilder flame, CubeListBuilder ray) {
        for (int i = 0; i < points.length; i++) crown.addOrReplaceChild("lit" + i, flame, PartPose.offset(points[i][0], points[i][1], points[i][2]));
        PartDefinition blaze = crown.addOrReplaceChild("blaze", CubeListBuilder.create(), PartPose.offset(0F, -17F, 0F));
        for (int i = 0; i < 8; i++) {
            float a = i * Mth.HALF_PI / 2F;
            blaze.addOrReplaceChild("ray" + i, ray, PartPose.offsetAndRotation(9F * Mth.sin(a), 0F, 9F * Mth.cos(a), -0.25F, a, 0F));
        }
    }

    /** Lights as many points of his crown as he has counted. The newest flares as it catches; at nine they all burn high and the rays turn. */
    public static void crown(ModelPart root, int lit, float since, float seconds) {
        ModelPart crown = root.getChild("king").getChild("body").getChild("head").getChild("crown");
        boolean due = lit >= POINTS.length;
        for (int i = 0; i < POINTS.length; i++) {
            ModelPart flame = crown.getChild("lit" + i);
            flame.visible = i < lit;
            float flicker = 0.12F * Mth.sin(seconds * 9F + i * 2.3F);
            float flare = i == lit - 1 ? 1.2F * Math.max(0F, 1F - since * 2.5F) : 0F;
            flame.xScale = flame.zScale = 1F + flare + (due ? 0.35F : 0F);
            flame.yScale = 1F + flicker + flare + (due ? 0.7F : 0F);
        }
        ModelPart blaze = crown.getChild("blaze");
        blaze.visible = due;
        blaze.yRot = seconds * 0.8F;
        blaze.yScale = Math.min(1F, since * 3F) * (1F + 0.12F * Mth.sin(seconds * 5F));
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

        PartDefinition crown = head.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(58, 76).addBox(-10F, -16F, -9F, 20F, 6F, 18F) // band
                .texOffs(150, 225).addBox(-9.2F, -23F, -1F, 2F, 2F, 2F) // gold
                .texOffs(150, 225).addBox(7.2F, -23F, -1F, 2F, 2F, 2F) // gold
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
                PartPose.offset(-5.6F, 0F, 0F));

        right_thigh.addOrReplaceChild("right_hem", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-5.45F, -2F, -7F, 11F, 23F, 14F) // shreds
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
                PartPose.offset(5.6F, 0F, 0F));

        left_thigh.addOrReplaceChild("left_hem", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-5.45F, -2F, -7F, 11F, 23F, 14F) // downpour
                .texOffs(176, 0).addBox(-4F, 4F, -5F, 8F, 22F, 9F), // downpour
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

        PartDefinition swirl0 = storm.addOrReplaceChild("swirl0", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition cloud0 = swirl0.addOrReplaceChild("cloud0", CubeListBuilder.create(), PartPose.offset(26.59F, 0F, 4.69F));
        cloud0.addOrReplaceChild("puff0", CubeListBuilder.create()
                .texOffs(0, 76).addBox(-6F, -4.5F, -8.5F, 12F, 9F, 17F), // cloud
                PartPose.offset(0F, 1.5F, -0.5F));
        cloud0.addOrReplaceChild("puff1", CubeListBuilder.create()
                .texOffs(148, 102).addBox(-4F, -5F, -6F, 8F, 10F, 12F), // mist
                PartPose.offset(-2.97F, -3.97F, 1.03F));
        cloud0.addOrReplaceChild("puff2", CubeListBuilder.create()
                .texOffs(164, 146).addBox(-4.5F, -3.5F, -6F, 9F, 7F, 12F), // mist
                PartPose.offset(3.56F, -3.44F, -1.94F));
        cloud0.addOrReplaceChild("puff3", CubeListBuilder.create()
                .texOffs(204, 166).addBox(-7F, -2.5F, -6F, 14F, 5F, 12F), // vapor
                PartPose.offset(-0.91F, 5.59F, 1.09F));
        cloud0.addOrReplaceChild("rain", CubeListBuilder.create()
                .texOffs(206, 146).addBox(-5F, 0F, -5F, 3F, 17F, 2F) // squall
                .texOffs(32, 201).addBox(-0.97F, 0.03F, -1.97F, 3F, 12F, 2F) // squall
                .texOffs(78, 184).addBox(2.06F, 0.06F, -5.94F, 3F, 14F, 2F) // squall
                .texOffs(216, 146).addBox(-4.91F, 0.09F, 3.09F, 8F, 17F, 2F) // squall
                .texOffs(108, 201).addBox(4.12F, 0.12F, 1.12F, 3F, 11F, 2F), // squall
                PartPose.offset(0F, 6F, 0F));
        cloud0.addOrReplaceChild("bolt", CubeListBuilder.create()
                .texOffs(166, 125).addBox(-4F, 0F, -1F, 9F, 20F, 1F), // flash
                PartPose.offset(0F, 4F, 0F));

        PartDefinition swirl1 = storm.addOrReplaceChild("swirl1", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition cloud1 = swirl1.addOrReplaceChild("cloud1", CubeListBuilder.create(), PartPose.offset(-26.74F, 6F, 3.76F));
        cloud1.addOrReplaceChild("puff0", CubeListBuilder.create()
                .texOffs(60, 47).addBox(-6.5F, -4.5F, -9F, 13F, 9F, 18F), // cloud
                PartPose.offset(-0.5F, 1.5F, 0F));
        cloud1.addOrReplaceChild("puff1", CubeListBuilder.create()
                .texOffs(80, 125).addBox(-4.5F, -4F, -6.5F, 9F, 8F, 13F), // mist
                PartPose.offset(2.53F, -2.97F, -0.47F));
        cloud1.addOrReplaceChild("puff2", CubeListBuilder.create()
                .texOffs(20, 184).addBox(-4.5F, -3F, -5F, 9F, 6F, 10F), // mist
                PartPose.offset(-3.44F, -2.94F, 3.06F));
        cloud1.addOrReplaceChild("rain", CubeListBuilder.create()
                .texOffs(168, 201).addBox(-5F, 0F, -6F, 3F, 10F, 2F) // squall
                .texOffs(130, 215).addBox(-0.97F, 0.03F, -2.97F, 3F, 7F, 2F) // squall
                .texOffs(198, 201).addBox(3.06F, 0.06F, -5.94F, 3F, 9F, 2F) // squall
                .texOffs(178, 201).addBox(-3.91F, 0.09F, 4.09F, 8F, 10F, 2F), // squall
                PartPose.offset(0F, 5F, 0F));
        cloud1.addOrReplaceChild("bolt", CubeListBuilder.create()
                .texOffs(118, 184).addBox(-4F, 0F, 0F, 9F, 14F, 1F), // flash
                PartPose.offset(0F, 4F, 0F));

        PartDefinition swirl2 = storm.addOrReplaceChild("swirl2", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition cloud2 = swirl2.addOrReplaceChild("cloud2", CubeListBuilder.create(), PartPose.offset(15.9F, 9F, 25.44F));
        cloud2.addOrReplaceChild("puff0", CubeListBuilder.create()
                .texOffs(116, 146).addBox(-5.5F, -3.5F, -6.5F, 11F, 7F, 13F), // cloud
                PartPose.offset(0.5F, 0.5F, 0.5F));
        cloud2.addOrReplaceChild("puff1", CubeListBuilder.create()
                .texOffs(0, 201).addBox(-4F, -3F, -4F, 8F, 6F, 8F), // mist
                PartPose.offset(-1.97F, -2.97F, 1.03F));
        cloud2.addOrReplaceChild("puff2", CubeListBuilder.create()
                .texOffs(0, 215).addBox(-4F, -2.5F, -2.5F, 8F, 5F, 5F), // mist
                PartPose.offset(4.06F, -2.44F, -2.44F));
        cloud2.addOrReplaceChild("rain", CubeListBuilder.create()
                .texOffs(108, 201).addBox(-3F, 0F, -3F, 3F, 11F, 2F) // squall
                .texOffs(198, 201).addBox(2.03F, 0.03F, 1.03F, 3F, 9F, 2F), // squall
                PartPose.offset(0F, 3F, 0F));
        cloud2.addOrReplaceChild("bolt", CubeListBuilder.create()
                .texOffs(58, 184).addBox(-4F, 0F, 2F, 9F, 15F, 1F), // flash
                PartPose.offset(0F, 2F, 0F));

        PartDefinition swirl3 = storm.addOrReplaceChild("swirl3", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition cloud3 = swirl3.addOrReplaceChild("cloud3", CubeListBuilder.create(), PartPose.offset(-16.43F, 2F, 26.29F));
        cloud3.addOrReplaceChild("puff0", CubeListBuilder.create()
                .texOffs(46, 102).addBox(-5.5F, -4F, -7F, 11F, 8F, 14F), // cloud
                PartPose.offset(0.5F, 1F, 0F));
        cloud3.addOrReplaceChild("puff1", CubeListBuilder.create()
                .texOffs(20, 184).addBox(-4.5F, -3F, -5F, 9F, 6F, 10F), // mist
                PartPose.offset(1.53F, -2.97F, -0.97F));
        cloud3.addOrReplaceChild("puff2", CubeListBuilder.create()
                .texOffs(90, 215).addBox(-3.5F, -2.5F, -2.5F, 7F, 5F, 5F), // mist
                PartPose.offset(-3.44F, 0.56F, 3.56F));
        cloud3.addOrReplaceChild("rain", CubeListBuilder.create()
                .texOffs(32, 201).addBox(-3F, 0F, -3F, 3F, 12F, 2F) // squall
                .texOffs(168, 201).addBox(2.03F, 0.03F, 2.03F, 3F, 10F, 2F), // squall
                PartPose.offset(0F, 4F, 0F));

        PartDefinition swirl4 = storm.addOrReplaceChild("swirl4", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition cloud4 = swirl4.addOrReplaceChild("cloud4", CubeListBuilder.create(), PartPose.offset(38F, 10F, 0F));
        cloud4.addOrReplaceChild("puff0", CubeListBuilder.create()
                .texOffs(62, 215).addBox(-4F, -2F, -3F, 8F, 4F, 6F), // cloud
                PartPose.offset(0F, 0F, 0F));
        cloud4.addOrReplaceChild("puff1", CubeListBuilder.create()
                .texOffs(90, 215).addBox(-3.5F, -2.5F, -2.5F, 7F, 5F, 5F), // mist
                PartPose.offset(1.53F, -1.47F, -0.47F));

        PartDefinition swirl5 = storm.addOrReplaceChild("swirl5", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition cloud5 = swirl5.addOrReplaceChild("cloud5", CubeListBuilder.create(), PartPose.offset(-27.58F, -10F, 23.14F));
        cloud5.addOrReplaceChild("puff0", CubeListBuilder.create()
                .texOffs(194, 184).addBox(-4.5F, -2.5F, -4.5F, 9F, 5F, 9F), // cloud
                PartPose.offset(0.5F, 0.5F, 0.5F));
        cloud5.addOrReplaceChild("puff1", CubeListBuilder.create()
                .texOffs(0, 215).addBox(-4F, -2.5F, -2.5F, 8F, 5F, 5F), // mist
                PartPose.offset(1.03F, -1.47F, -0.47F));

        PartDefinition swirl6 = storm.addOrReplaceChild("swirl6", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition cloud6 = swirl6.addOrReplaceChild("cloud6", CubeListBuilder.create(), PartPose.offset(-14.02F, 15F, -38.53F));
        cloud6.addOrReplaceChild("puff0", CubeListBuilder.create()
                .texOffs(0, 201).addBox(-4F, -3F, -4F, 8F, 6F, 8F), // mist
                PartPose.offset(0F, 0F, 0F));
        cloud6.addOrReplaceChild("puff1", CubeListBuilder.create()
                .texOffs(62, 215).addBox(-4F, -2F, -3F, 8F, 4F, 6F), // cloud
                PartPose.offset(-2.97F, 1.03F, 1.03F));

        PartDefinition swirl7 = storm.addOrReplaceChild("swirl7", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition cloud7 = swirl7.addOrReplaceChild("cloud7", CubeListBuilder.create(), PartPose.offset(5.04F, -24F, 28.56F));
        cloud7.addOrReplaceChild("puff0", CubeListBuilder.create()
                .texOffs(96, 102).addBox(-5F, -3F, -8F, 10F, 6F, 16F), // vapor
                PartPose.offset(0F, 1F, 0F));
        cloud7.addOrReplaceChild("puff1", CubeListBuilder.create()
                .texOffs(90, 215).addBox(-3.5F, -2.5F, -2.5F, 7F, 5F, 5F), // mist
                PartPose.offset(0.53F, -2.47F, -1.47F));
        cloud7.addOrReplaceChild("puff2", CubeListBuilder.create()
                .texOffs(62, 215).addBox(-4F, -2F, -3F, 8F, 4F, 6F), // cloud
                PartPose.offset(-1.94F, -0.94F, 5.06F));

        crown.addOrReplaceChild("finial", CubeListBuilder.create()
                .texOffs(40, 166).addBox(-6F, -20F, -6F, 12F, 6F, 12F) // yoke
                .texOffs(152, 201).addBox(-2F, -28F, -2F, 4F, 8F, 4F) // spire
                .texOffs(150, 225).addBox(-1F, -30F, -1F, 2F, 2F, 2F), // gold
                PartPose.ZERO);
        light(crown, POINTS, CubeListBuilder.create()
                .texOffs(0, 235).addBox(-1.5F, -3F, -1.5F, 3F, 5F, 3F) // blaze
                .texOffs(1, 239).addBox(-0.5F, -5F, -0.5F, 1F, 2F, 1F), // tongue
            CubeListBuilder.create()
                .texOffs(16, 235).addBox(-2.5F, -15F, 0F, 5F, 15F, 0F)); // ray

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
     * Call it after the pose is reset and before a movement plays: his attacks fling each cloud by its "swirl".
     *
     * @param walking   0 standing to 1 walking: the clouds fall behind him
     * @param enthroned 0 standing to 1 seated: the clouds spread to either side of the throne, clear of its arms and back
     */
    public static void drift(ModelPart storm, float seconds, float walking, float enthroned) {
        for (int i = 0; i < CLOUDS.length; i++) {
            float[] c = CLOUDS[i];
            ModelPart cloud = storm.getChild("swirl" + i).getChild("cloud" + i);
            float turn = seconds / c[4] * Mth.TWO_PI + i * 2.4F;
            // two waves that never line up, so no wander is the same as the last
            float wander = 0.7F * Mth.sin(turn) + 0.3F * Mth.sin(turn * 2.37F + i);
            float angle = c[0] * Mth.DEG_TO_RAD + (c[1] == 0F ? turn + 0.35F * Mth.sin(turn * 1.6F) : c[1] * Mth.DEG_TO_RAD * wander);
            if (c[1] != 0F) {
                float side = angle < Mth.HALF_PI ? angle * 0.35F : Mth.PI - (Mth.PI - angle) * 0.35F;
                angle = Mth.lerp(enthroned, angle, side);
            }
            float far = c[2] + 4.5F * Mth.sin(turn * 1.7F + i) + 15F * enthroned;
            boolean small = i > 3;
            // the light ones are left behind most when he walks
            float trail = Math.min(walking, 1F) * (small ? 16F : 9F);
            cloud.x = far * Mth.cos(angle);
            cloud.y = c[3] + (small ? 4F : 2.5F) * (Mth.sin(seconds * (0.9F + 0.13F * i) + i) + 0.4F * Mth.sin(seconds * 2.1F + i * 3F)) - trail * 0.15F;
            cloud.z = far * Mth.sin(angle) + trail * (1F + 0.2F * Mth.sin(seconds * 2.3F + i));
            cloud.yRot = 0.6F * Mth.sin(turn * 0.8F + i * 1.3F);
            cloud.xRot = trail * 0.012F;
            cloud.zRot = 0.1F * Mth.sin(seconds * 0.7F + i * 2F);
            billow(cloud, seconds, i, trail);
            if (cloud.hasChild("bolt")) {
                // lightning inside a cloud: two or three quick flickers, then dark for a few seconds
                float since = (seconds + i * 1.7F) % (3.1F + i * 0.9F);
                cloud.getChild("bolt").visible = since < 0.5F && since % 0.18F < 0.11F;
            }
        }
    }

    /** The parts of one cloud swell, sink and slide past one another, and its rain sways. */
    public static void billow(ModelPart cloud, float seconds, int i, float trail) {
        // each cloud billows: its parts swell, sink and slide past one another
        for (int j = 0; cloud.hasChild("puff" + j); j++) {
            ModelPart puff = cloud.getChild("puff" + j);
            float roll = seconds * (0.8F + 0.17F * j) + i * 1.9F + j * 2.1F;
            puff.x += 1.6F * Mth.sin(roll);
            puff.y += 1.1F * Mth.sin(roll * 1.31F + 1F);
            puff.z += 1.6F * Mth.cos(roll * 0.87F);
            puff.yRot += 0.16F * Mth.sin(roll * 0.7F);
            float swell = 1F + 0.12F * Mth.sin(roll * 0.93F + j);
            puff.xScale = swell;
            puff.yScale = 2F - swell;
            puff.zScale = 1F + 0.12F * Mth.sin(roll * 0.93F + j + 0.9F);
        }
        if (cloud.hasChild("rain")) {
            ModelPart rain = cloud.getChild("rain");
            rain.xRot = 0.05F * Mth.sin(seconds * 1.3F + i) + trail * 0.02F;
            rain.zRot = 0.07F * Mth.sin(seconds * 1.7F + i * 2F);
            rain.yScale = 1F + 0.14F * Mth.sin(seconds * 2.9F + i);
        }
    }
}
