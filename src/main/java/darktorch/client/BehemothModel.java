package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BehemothModel extends EntityModel<LivingEntityRenderState> {
    public BehemothModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-36F, -27F, -94F, 72F, 61F, 24F)
                .texOffs(0, 5).addBox(-47F, -45F, -71F, 94F, 81F, 24F)
                .texOffs(0, 10).addBox(-52F, -55F, -48F, 104F, 94F, 24F)
                .texOffs(0, 0).addBox(-51F, -56F, -25F, 102F, 98F, 24F)
                .texOffs(0, 5).addBox(-49F, -51F, -2F, 98F, 94F, 24F)
                .texOffs(0, 10).addBox(-48F, -44F, 21F, 96F, 84F, 24F)
                .texOffs(0, 0).addBox(-46F, -39F, 44F, 92F, 77F, 24F)
                .texOffs(0, 5).addBox(-39F, -32F, 67F, 78F, 66F, 24F),
                PartPose.offsetAndRotation(0F, -76F, 0F, 0F, 0F, 0F));

        body.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-36F, -16F, -27F, 72F, 32F, 54F)
                .texOffs(32, 18).addBox(-31F, -10F, 18F, 62F, 25F, 44F),
                PartPose.offsetAndRotation(0F, -48F, -20F, 0.12217F, 0F, 0F));

        body.addOrReplaceChild("right_crest_0", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-8F, -23F, -11.5F, 16F, 29F, 23F)
                .texOffs(0, 132).addBox(-6F, -29F, -8F, 12F, 11F, 18F),
                PartPose.offsetAndRotation(-22F, -49F, -52F, -0.33161F, 0F, -0.22689F));

        body.addOrReplaceChild("right_crest_1", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-8F, -25F, -11.5F, 16F, 31F, 23F)
                .texOffs(0, 132).addBox(-6F, -31F, -8F, 12F, 11F, 18F),
                PartPose.offsetAndRotation(-22F, -61F, -23F, -0.29671F, 0F, -0.22689F));

        body.addOrReplaceChild("right_crest_2", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-8F, -28F, -11.5F, 16F, 34F, 23F)
                .texOffs(0, 132).addBox(-6F, -34F, -8F, 12F, 11F, 18F),
                PartPose.offsetAndRotation(-22F, -58F, 6F, -0.2618F, 0F, -0.22689F));

        body.addOrReplaceChild("right_crest_3", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-8F, -21F, -11.5F, 16F, 27F, 23F)
                .texOffs(0, 132).addBox(-6F, -27F, -8F, 12F, 11F, 18F),
                PartPose.offsetAndRotation(-22F, -47F, 35F, -0.22689F, 0F, -0.22689F));

        body.addOrReplaceChild("right_crest_4", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-8F, -13F, -11.5F, 16F, 19F, 23F)
                .texOffs(0, 132).addBox(-6F, -19F, -8F, 12F, 11F, 18F),
                PartPose.offsetAndRotation(-22F, -39F, 64F, -0.19199F, 0F, -0.22689F));

        body.addOrReplaceChild("right_rib_0", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-6.5F, -5F, -7F, 13F, 49F, 14F)
                .texOffs(128, 132).addBox(-8.5F, -9F, -8.5F, 17F, 17F, 17F),
                PartPose.offsetAndRotation(-47F, -44F, -39F, 0.20944F, 0F, 0.19199F));

        body.addOrReplaceChild("right_return_0", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-5.5F, -5F, -6F, 11F, 32F, 12F),
                PartPose.offsetAndRotation(-55.31F, -1F, -29.004F, 0.13963F, 0F, -0.50615F));

        body.addOrReplaceChild("right_rib_1", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-6.5F, -5F, -7F, 13F, 61F, 14F)
                .texOffs(128, 132).addBox(-8.5F, -9F, -8.5F, 17F, 17F, 17F),
                PartPose.offsetAndRotation(-46F, -42F, -18F, 0.10472F, 0F, 0.19199F));

        body.addOrReplaceChild("right_return_1", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-5.5F, -5F, -6F, 11F, 32F, 12F),
                PartPose.offsetAndRotation(-56.59F, 13F, -11.778F, 0.05236F, 0F, -0.50615F));

        body.addOrReplaceChild("right_rib_2", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-6.5F, -5F, -7F, 13F, 57F, 14F)
                .texOffs(128, 132).addBox(-8.5F, -9F, -8.5F, 17F, 17F, 17F),
                PartPose.offsetAndRotation(-45F, -40F, 3F, 0F, 0F, 0.19199F));

        body.addOrReplaceChild("right_return_2", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-5.5F, -5F, -6F, 11F, 32F, 12F),
                PartPose.offsetAndRotation(-54.83F, 11F, 3F, -0.03491F, 0F, -0.50615F));

        body.addOrReplaceChild("right_rib_3", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-6.5F, -5F, -7F, 13F, 44F, 14F)
                .texOffs(128, 132).addBox(-8.5F, -9F, -8.5F, 17F, 17F, 17F),
                PartPose.offsetAndRotation(-44F, -38F, 24F, -0.10472F, 0F, 0.19199F));

        body.addOrReplaceChild("right_return_3", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-5.5F, -5F, -6F, 11F, 32F, 12F),
                PartPose.offsetAndRotation(-51.36F, 0F, 19.512F, -0.12217F, 0F, -0.50615F));

        root.addOrReplaceChild("right_fore", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-20F, -23F, -23F, 40F, 64F, 46F)
                .texOffs(32, 18).addBox(-17F, 28F, -19F, 34F, 35F, 38F)
                .texOffs(128, 132).addBox(-23.5F, -13F, -14F, 9F, 44F, 30F)
                .texOffs(0, 132).addBox(-26F, -5F, -4.5F, 6F, 28F, 13F),
                PartPose.offsetAndRotation(-38F, -69F, -62F, 0F, 0F, 0F));

        root.addOrReplaceChild("right_fore_foot", CubeListBuilder.create()
                .texOffs(64, 42).addBox(-16F, -49F, -18F, 32F, 44F, 36F)
                .texOffs(32, 18).addBox(-19F, -22F, -22F, 38F, 22F, 42F)
                .texOffs(128, 132).addBox(-17.5F, -29F, -14.5F, 35F, 10F, 29F)
                .texOffs(128, 132).addBox(-17.5F, -13F, -26F, 11F, 13F, 16F)
                .texOffs(128, 132).addBox(-5.5F, -13F, -29F, 11F, 13F, 16F)
                .texOffs(128, 132).addBox(6.5F, -13F, -26F, 11F, 13F, 16F),
                PartPose.offsetAndRotation(-40F, 24F, -62F, 0F, 0F, 0F));

        root.addOrReplaceChild("right_hind", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-20F, -23F, -23F, 40F, 64F, 46F)
                .texOffs(32, 18).addBox(-17F, 28F, -19F, 34F, 35F, 38F)
                .texOffs(128, 132).addBox(-23.5F, -13F, -14F, 9F, 44F, 30F)
                .texOffs(0, 132).addBox(-26F, -5F, -4.5F, 6F, 28F, 13F),
                PartPose.offsetAndRotation(-38F, -69F, 62F, 0F, 0F, 0F));

        root.addOrReplaceChild("right_hind_foot", CubeListBuilder.create()
                .texOffs(64, 42).addBox(-16F, -49F, -18F, 32F, 44F, 36F)
                .texOffs(32, 18).addBox(-19F, -22F, -22F, 38F, 22F, 42F)
                .texOffs(128, 132).addBox(-17.5F, -29F, -14.5F, 35F, 10F, 29F)
                .texOffs(128, 132).addBox(-17.5F, -13F, -26F, 11F, 13F, 16F)
                .texOffs(128, 132).addBox(-5.5F, -13F, -29F, 11F, 13F, 16F)
                .texOffs(128, 132).addBox(6.5F, -13F, -26F, 11F, 13F, 16F),
                PartPose.offsetAndRotation(-40F, 24F, 62F, 0F, 0F, 0F));

        body.addOrReplaceChild("left_crest_0", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-8F, -23F, -11.5F, 16F, 29F, 23F)
                .texOffs(0, 132).addBox(-6F, -29F, -8F, 12F, 11F, 18F),
                PartPose.offsetAndRotation(22F, -49F, -52F, -0.33161F, 0F, 0.22689F));

        body.addOrReplaceChild("left_crest_1", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-8F, -36F, -11.5F, 16F, 42F, 23F)
                .texOffs(0, 132).addBox(-6F, -42F, -8F, 12F, 11F, 18F),
                PartPose.offsetAndRotation(22F, -61F, -23F, -0.29671F, 0F, 0.22689F));

        body.addOrReplaceChild("left_crest_2", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-8F, -28F, -11.5F, 16F, 34F, 23F)
                .texOffs(0, 132).addBox(-6F, -34F, -8F, 12F, 11F, 18F),
                PartPose.offsetAndRotation(22F, -58F, 6F, -0.2618F, 0F, 0.22689F));

        body.addOrReplaceChild("left_crest_3", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-8F, -21F, -11.5F, 16F, 27F, 23F)
                .texOffs(0, 132).addBox(-6F, -27F, -8F, 12F, 11F, 18F),
                PartPose.offsetAndRotation(22F, -47F, 35F, -0.22689F, 0F, 0.22689F));

        body.addOrReplaceChild("left_crest_4", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-8F, -13F, -11.5F, 16F, 19F, 23F)
                .texOffs(0, 132).addBox(-6F, -19F, -8F, 12F, 11F, 18F),
                PartPose.offsetAndRotation(22F, -39F, 64F, -0.19199F, 0F, 0.22689F));

        body.addOrReplaceChild("left_rib_0", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-6.5F, -5F, -7F, 13F, 49F, 14F)
                .texOffs(128, 132).addBox(-8.5F, -9F, -8.5F, 17F, 17F, 17F),
                PartPose.offsetAndRotation(47F, -44F, -39F, 0.20944F, 0F, -0.19199F));

        body.addOrReplaceChild("left_return_0", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-5.5F, -5F, -6F, 11F, 32F, 12F),
                PartPose.offsetAndRotation(55.31F, -1F, -29.004F, 0.13963F, 0F, 0.50615F));

        body.addOrReplaceChild("left_rib_1", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-6.5F, -5F, -7F, 13F, 61F, 14F)
                .texOffs(128, 132).addBox(-8.5F, -9F, -8.5F, 17F, 17F, 17F),
                PartPose.offsetAndRotation(46F, -42F, -18F, 0.10472F, 0F, -0.19199F));

        body.addOrReplaceChild("left_return_1", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-5.5F, -5F, -6F, 11F, 32F, 12F),
                PartPose.offsetAndRotation(56.59F, 13F, -11.778F, 0.05236F, 0F, 0.50615F));

        body.addOrReplaceChild("left_rib_2", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-6.5F, -5F, -7F, 13F, 57F, 14F)
                .texOffs(128, 132).addBox(-8.5F, -9F, -8.5F, 17F, 17F, 17F),
                PartPose.offsetAndRotation(45F, -40F, 3F, 0F, 0F, -0.19199F));

        body.addOrReplaceChild("left_return_2", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-5.5F, -5F, -6F, 11F, 32F, 12F),
                PartPose.offsetAndRotation(54.83F, 11F, 3F, -0.03491F, 0F, 0.50615F));

        body.addOrReplaceChild("left_rib_3", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-6.5F, -5F, -7F, 13F, 44F, 14F)
                .texOffs(128, 132).addBox(-8.5F, -9F, -8.5F, 17F, 17F, 17F),
                PartPose.offsetAndRotation(44F, -38F, 24F, -0.10472F, 0F, -0.19199F));

        body.addOrReplaceChild("left_return_3", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-5.5F, -5F, -6F, 11F, 32F, 12F),
                PartPose.offsetAndRotation(51.36F, 0F, 19.512F, -0.12217F, 0F, 0.50615F));

        root.addOrReplaceChild("left_fore", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-20F, -23F, -23F, 40F, 64F, 46F)
                .texOffs(32, 18).addBox(-17F, 28F, -19F, 34F, 35F, 38F)
                .texOffs(128, 132).addBox(14.5F, -13F, -14F, 9F, 44F, 30F)
                .texOffs(0, 132).addBox(20F, -5F, -4.5F, 6F, 28F, 13F),
                PartPose.offsetAndRotation(38F, -69F, -62F, 0F, 0F, 0F));

        root.addOrReplaceChild("left_fore_foot", CubeListBuilder.create()
                .texOffs(64, 42).addBox(-16F, -49F, -18F, 32F, 44F, 36F)
                .texOffs(32, 18).addBox(-19F, -22F, -22F, 38F, 22F, 42F)
                .texOffs(128, 132).addBox(-17.5F, -29F, -14.5F, 35F, 10F, 29F)
                .texOffs(128, 132).addBox(-17.5F, -13F, -26F, 11F, 13F, 16F)
                .texOffs(128, 132).addBox(-5.5F, -13F, -29F, 11F, 13F, 16F)
                .texOffs(128, 132).addBox(6.5F, -13F, -26F, 11F, 13F, 16F),
                PartPose.offsetAndRotation(40F, 24F, -62F, 0F, 0F, 0F));

        root.addOrReplaceChild("left_hind", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-20F, -23F, -23F, 40F, 64F, 46F)
                .texOffs(32, 18).addBox(-17F, 28F, -19F, 34F, 35F, 38F)
                .texOffs(128, 132).addBox(14.5F, -13F, -14F, 9F, 44F, 30F)
                .texOffs(0, 132).addBox(20F, -5F, -4.5F, 6F, 28F, 13F),
                PartPose.offsetAndRotation(38F, -69F, 62F, 0F, 0F, 0F));

        root.addOrReplaceChild("left_hind_foot", CubeListBuilder.create()
                .texOffs(64, 42).addBox(-16F, -49F, -18F, 32F, 44F, 36F)
                .texOffs(32, 18).addBox(-19F, -22F, -22F, 38F, 22F, 42F)
                .texOffs(128, 132).addBox(-17.5F, -29F, -14.5F, 35F, 10F, 29F)
                .texOffs(128, 132).addBox(-17.5F, -13F, -26F, 11F, 13F, 16F)
                .texOffs(128, 132).addBox(-5.5F, -13F, -29F, 11F, 13F, 16F)
                .texOffs(128, 132).addBox(6.5F, -13F, -26F, 11F, 13F, 16F),
                PartPose.offsetAndRotation(40F, 24F, 62F, 0F, 0F, 0F));

        body.addOrReplaceChild("throat", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-33F, -33F, -34F, 66F, 66F, 60F)
                .texOffs(32, 18).addBox(-28F, -40F, -27.5F, 56F, 20F, 55F),
                PartPose.offsetAndRotation(0F, 5F, -83F, 0.43633F, 0F, 0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-30.5F, -29F, -53F, 61F, 49F, 60F)
                .texOffs(32, 18).addBox(-28F, -16F, -83.5F, 56F, 33F, 41F)
                .texOffs(64, 42).addBox(-22.5F, -38F, -50.5F, 45F, 17F, 51F)
                .texOffs(80, 212).addBox(-30F, -7F, -88F, 60F, 24F, 8F),
                PartPose.offsetAndRotation(0F, 11F, -99F, 0.38397F, 0F, 0F));

        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-25F, 0F, -56.5F, 50F, 17F, 61F)
                .texOffs(128, 132).addBox(-27F, 2F, -59F, 54F, 14F, 10F),
                PartPose.offsetAndRotation(0F, 16F, -28F, 0F, 0F, 0F));

        head.addOrReplaceChild("right_eyes", CubeListBuilder.create()
                .texOffs(0, 212).addBox(-6F, 0F, -12F, 12F, 9F, 24F),
                PartPose.offsetAndRotation(-31F, -9F, -45F, 0F, 0F, 0F));

        head.addOrReplaceChild("right_brow", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-10.5F, -12F, -20.5F, 21F, 13F, 41F)
                .texOffs(0, 132).addBox(-8.5F, -15F, -17F, 13F, 6F, 36F),
                PartPose.offsetAndRotation(-28F, -10F, -44F, -0.15708F, 0.13963F, -0.13963F));

        head.addOrReplaceChild("right_cheek", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-7F, -5F, -15.5F, 14F, 31F, 31F)
                .texOffs(0, 132).addBox(-5F, 21F, -11.5F, 10F, 16F, 23F),
                PartPose.offsetAndRotation(-29F, 5F, -26F, 0.31416F, 0F, 0.20944F));

        head.addOrReplaceChild("right_plough", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-5.5F, -6F, -19.5F, 11F, 13F, 39F),
                PartPose.offsetAndRotation(-31F, 9F, -70F, -0.38397F, -0.15708F, 0F));

        head.addOrReplaceChild("right_lip", CubeListBuilder.create()
                .texOffs(64, 42).addBox(-14F, 0F, -11F, 28F, 27F, 22F)
                .texOffs(128, 132).addBox(-8.5F, 3F, -13.5F, 17F, 9F, 5F),
                PartPose.offsetAndRotation(-15F, -13F, -79F, 0F, 0F, 0F));

        jaw.addOrReplaceChild("right_grinder", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-4.5F, -5F, -10F, 9F, 7F, 20F),
                PartPose.offsetAndRotation(-19F, 0F, -49F, 0F, 0F, 0F));

        head.addOrReplaceChild("left_eyes", CubeListBuilder.create()
                .texOffs(0, 212).addBox(-6F, 0F, -12F, 12F, 9F, 24F),
                PartPose.offsetAndRotation(31F, -9F, -45F, 0F, 0F, 0F));

        head.addOrReplaceChild("left_brow", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-10.5F, -12F, -20.5F, 21F, 13F, 41F)
                .texOffs(0, 132).addBox(-4.5F, -15F, -17F, 13F, 6F, 36F),
                PartPose.offsetAndRotation(28F, -10F, -44F, -0.15708F, -0.13963F, 0.13963F));

        head.addOrReplaceChild("left_cheek", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-7F, -5F, -15.5F, 14F, 31F, 31F)
                .texOffs(0, 132).addBox(-5F, 21F, -11.5F, 10F, 16F, 23F),
                PartPose.offsetAndRotation(29F, 5F, -26F, 0.31416F, 0F, -0.20944F));

        head.addOrReplaceChild("left_plough", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-5.5F, -6F, -19.5F, 11F, 13F, 39F),
                PartPose.offsetAndRotation(31F, 9F, -70F, -0.38397F, 0.15708F, 0F));

        head.addOrReplaceChild("left_lip", CubeListBuilder.create()
                .texOffs(64, 42).addBox(-14F, 0F, -11F, 28F, 27F, 22F)
                .texOffs(128, 132).addBox(-8.5F, 3F, -13.5F, 17F, 9F, 5F),
                PartPose.offsetAndRotation(15F, -13F, -79F, 0F, 0F, 0F));

        jaw.addOrReplaceChild("left_grinder", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-4.5F, -5F, -10F, 9F, 7F, 20F),
                PartPose.offsetAndRotation(19F, 0F, -49F, 0F, 0F, 0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(32, 18).addBox(-16.5F, -17F, -6.5F, 33F, 34F, 53F)
                .texOffs(128, 132).addBox(-14.5F, -18F, 28.5F, 29F, 37F, 11F),
                PartPose.offsetAndRotation(0F, -9F, 81F, -0.41888F, 0F, 0F));

        PartDefinition bough = tail.addOrReplaceChild("bough", CubeListBuilder.create()
                .texOffs(64, 42).addBox(-12F, -12F, -5F, 24F, 24F, 48F)
                .texOffs(0, 132).addBox(-13F, -14F, 23.5F, 26F, 28F, 9F),
                PartPose.offsetAndRotation(0F, 0F, 41F, -0.20944F, 0F, 0F));

        bough.addOrReplaceChild("tip", CubeListBuilder.create()
                .texOffs(128, 132).addBox(-7.5F, -8F, -4F, 15F, 16F, 42F)
                .texOffs(0, 132).addBox(-10.5F, -11F, 21.5F, 21F, 22F, 19F),
                PartPose.offsetAndRotation(0F, 0F, 38F, 0.24435F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
