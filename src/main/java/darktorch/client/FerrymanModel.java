package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class FerrymanModel extends EntityModel<LivingEntityRenderState> {
    public FerrymanModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition ferry = root.addOrReplaceChild("ferry", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));

        PartDefinition boat = ferry.addOrReplaceChild("boat", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-12F, 23F, -34F, 24F, 5F, 37F) // deck
                .texOffs(8, 0).addBox(-15F, 17F, -34F, 3F, 10F, 37F) // hull
                .texOffs(88, 42).addBox(-15.5F, 15F, -34F, 4F, 2F, 37F) // rail
                .texOffs(170, 42).addBox(-16F, 21F, -34F, 1F, 2F, 37F) // strake
                .texOffs(8, 0).addBox(12F, 17F, -34F, 3F, 10F, 37F) // hull
                .texOffs(88, 42).addBox(11.5F, 15F, -34F, 4F, 2F, 37F) // rail
                .texOffs(170, 42).addBox(15F, 21F, -34F, 1F, 2F, 37F) // strake
                .texOffs(88, 0).addBox(-12F, 23F, 3F, 24F, 5F, 37F) // deck
                .texOffs(8, 0).addBox(-15F, 17F, 3F, 3F, 10F, 37F) // hull
                .texOffs(88, 42).addBox(-15.5F, 15F, 3F, 4F, 2F, 37F) // rail
                .texOffs(170, 42).addBox(-16F, 21F, 3F, 1F, 2F, 37F) // strake
                .texOffs(8, 0).addBox(12F, 17F, 3F, 3F, 10F, 37F) // hull
                .texOffs(88, 42).addBox(11.5F, 15F, 3F, 4F, 2F, 37F) // rail
                .texOffs(170, 42).addBox(15F, 21F, 3F, 1F, 2F, 37F) // strake
                .texOffs(250, 42).addBox(-11.9F, 17F, -33F, 1F, 6F, 2F) // rib
                .texOffs(118, 123).addBox(-16F, 14.5F, -33.5F, 5F, 4F, 3F) // binding
                .texOffs(250, 42).addBox(-11.9F, 17F, -16F, 1F, 6F, 2F) // rib
                .texOffs(118, 123).addBox(-16F, 14.5F, -16.5F, 5F, 4F, 3F) // binding
                .texOffs(250, 42).addBox(-11.9F, 17F, 1F, 1F, 6F, 2F) // rib
                .texOffs(118, 123).addBox(-16F, 14.5F, 0.5F, 5F, 4F, 3F) // binding
                .texOffs(250, 42).addBox(-11.9F, 17F, 18F, 1F, 6F, 2F) // rib
                .texOffs(118, 123).addBox(-16F, 14.5F, 17.5F, 5F, 4F, 3F) // binding
                .texOffs(250, 42).addBox(-11.9F, 17F, 36F, 1F, 6F, 2F) // rib
                .texOffs(118, 123).addBox(-16F, 14.5F, 35.5F, 5F, 4F, 3F) // binding
                .texOffs(178, 81).addBox(-12F, 14F, -40F, 4F, 12F, 6F) // hull
                .texOffs(0, 119).addBox(-12.5F, 12F, -40F, 5F, 2F, 6F) // rail
                .texOffs(198, 81).addBox(-9F, 11F, -44F, 4F, 14F, 4F) // hull
                .texOffs(0, 127).addBox(-9.5F, 9F, -44F, 5F, 2F, 4F) // rail
                .texOffs(250, 42).addBox(10.9F, 17F, -33F, 1F, 6F, 2F) // rib
                .texOffs(118, 123).addBox(11F, 14.5F, -33.5F, 5F, 4F, 3F) // binding
                .texOffs(250, 42).addBox(10.9F, 17F, -16F, 1F, 6F, 2F) // rib
                .texOffs(118, 123).addBox(11F, 14.5F, -16.5F, 5F, 4F, 3F) // binding
                .texOffs(250, 42).addBox(10.9F, 17F, 1F, 1F, 6F, 2F) // rib
                .texOffs(118, 123).addBox(11F, 14.5F, 0.5F, 5F, 4F, 3F) // binding
                .texOffs(250, 42).addBox(10.9F, 17F, 18F, 1F, 6F, 2F) // rib
                .texOffs(118, 123).addBox(11F, 14.5F, 17.5F, 5F, 4F, 3F) // binding
                .texOffs(250, 42).addBox(10.9F, 17F, 36F, 1F, 6F, 2F) // rib
                .texOffs(118, 123).addBox(11F, 14.5F, 35.5F, 5F, 4F, 3F) // binding
                .texOffs(178, 81).addBox(8F, 14F, -40F, 4F, 12F, 6F) // hull
                .texOffs(0, 119).addBox(7.5F, 12F, -40F, 5F, 2F, 6F) // rail
                .texOffs(198, 81).addBox(5F, 11F, -44F, 4F, 14F, 4F) // hull
                .texOffs(0, 127).addBox(4.5F, 9F, -44F, 5F, 2F, 4F) // rail
                .texOffs(40, 114).addBox(-8F, 23F, -40F, 16F, 4F, 6F) // deck
                .texOffs(206, 122).addBox(-5F, 22F, -44F, 10F, 4F, 4F) // deck
                .texOffs(0, 145).addBox(-5F, 11F, -46F, 10F, 14F, 2F) // hull
                .texOffs(24, 145).addBox(-5.5F, 9F, -46F, 11F, 2F, 2F) // rail
                .texOffs(50, 145).addBox(-3F, 10F, -48F, 6F, 14F, 2F) // hull
                .texOffs(66, 145).addBox(-3.5F, 8F, -48F, 7F, 2F, 2F) // rail
                .texOffs(48, 100).addBox(-13F, 17F, 40F, 26F, 10F, 4F) // hull
                .texOffs(178, 130).addBox(-13.5F, 15F, 40F, 27F, 2F, 4F) // rail

                .texOffs(8, 47).addBox(4.5F, -11F, -39F, 3F, 34F, 3F) // post
                .texOffs(190, 114).addBox(4F, 14F, -39.5F, 4F, 5F, 4F) // binding
                .texOffs(134, 123).addBox(4F, -12F, -39.5F, 4F, 3F, 4F) // brass
                .texOffs(22, 119).addBox(5.1F, -11F, -45F, 2F, 2F, 6F) // post
                .texOffs(82, 131).addBox(-1F, -11F, -47F, 8F, 2F, 2F) // post
                .texOffs(18, 127).addBox(4.9F, -9F, -43F, 2F, 2F, 4F), // brass
                PartPose.offset(0F, 0F, 0F));

        boat.addOrReplaceChild("cutwater", CubeListBuilder.create()
                .texOffs(84, 145).addBox(-1.5F, -17F, -2F, 3F, 18F, 4F) // strake
                .texOffs(98, 145).addBox(-2F, -16F, -2.5F, 4F, 3F, 5F) // binding
                .texOffs(116, 145).addBox(-1.4F, -19F, -2.1F, 3F, 3F, 4F), // rail
                PartPose.offsetAndRotation(0F, 24F, -46F, 0.185F, 0F, 0F));

        boat.addOrReplaceChild("lantern", CubeListBuilder.create()
                .texOffs(152, 130).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F) // brass
                .texOffs(30, 131).addBox(-2F, 3F, -2F, 4F, 1F, 4F) // brass
                .texOffs(38, 124).addBox(-3F, 4F, -3F, 6F, 1F, 6F) // metal
                .texOffs(150, 100).addBox(-2.5F, 5F, -2.5F, 5F, 7F, 5F) // glass
                .texOffs(250, 50).addBox(-3F, 5F, -3F, 1F, 7F, 1F) // brass
                .texOffs(250, 50).addBox(-3F, 5F, 2F, 1F, 7F, 1F) // brass
                .texOffs(250, 50).addBox(2F, 5F, -3F, 1F, 7F, 1F) // brass
                .texOffs(250, 50).addBox(2F, 5F, 2F, 1F, 7F, 1F) // brass
                .texOffs(38, 124).addBox(-3F, 12F, -3F, 6F, 1F, 6F) // metal
                .texOffs(30, 131).addBox(-2F, 13F, -2F, 4F, 1F, 4F), // brass
                PartPose.offset(0F, -9F, -45F));

        PartDefinition ferryman = ferry.addOrReplaceChild("ferryman", CubeListBuilder.create()
                .texOffs(20, 70).addBox(-6.5F, -10F, -5F, 13F, 10F, 11F) // robe
                .texOffs(98, 81).addBox(-5.5F, -18F, -4.5F, 11F, 9F, 10F) // robe
                .texOffs(246, 0).addBox(-3F, -15F, -5.4F, 4F, 14F, 1F) // strip
                .texOffs(246, 15).addBox(1F, -16F, 5.2F, 3F, 13F, 1F), // strip
                PartPose.offset(0F, 23F, 29F));

        ferryman.addOrReplaceChild("rags", CubeListBuilder.create()
                .texOffs(212, 145).addBox(-5.3F, -11F, -5.3F, 2F, 8F, 1F) // strip
                .texOffs(218, 145).addBox(1.1F, -10.2F, -5.2F, 1F, 10F, 1F) // strip
                .texOffs(222, 145).addBox(-4F, -13.2F, 5.5F, 2F, 12F, 1F) // strip
                .texOffs(0, 175).addBox(-6F, -13F, -5.1F, 12F, 3F, 11F), // wrap
                PartPose.offset(0F, 0F, 0F));

        PartDefinition drive = ferryman.addOrReplaceChild("drive", CubeListBuilder.create(), PartPose.offset(0F, -15F, 0F));
        PartDefinition spine = drive.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(20, 47).addBox(-5F, -14F, -4F, 10F, 15F, 8F) // robe
                .texOffs(0, 107).addBox(-5.5F, -3F, -4.5F, 11F, 3F, 9F) // binding
                .texOffs(0, 91).addBox(-7F, -15F, -5F, 14F, 6F, 10F) // mantle
                .texOffs(108, 100).addBox(-6F, -10F, -4.4F, 12F, 4F, 9F) // mantle
                .texOffs(246, 29).addBox(-2F, -12F, 4.8F, 4F, 12F, 1F) // strip
                .texOffs(102, 131).addBox(-1.5F, -9F, 5.7F, 3F, 3F, 1F) // brass
                .texOffs(178, 99).addBox(-6F, -17F, -5.6F, 12F, 4F, 11F) // wrap
                .texOffs(102, 131).addBox(-4F, -14F, -6.2F, 3F, 3F, 1F) // brass
                .texOffs(250, 58).addBox(-4F, -11F, -5.5F, 2F, 7F, 1F), // strip
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.15708F, 0.17453F, -0.06981F));

        spine.addOrReplaceChild("sash", CubeListBuilder.create()
                .texOffs(198, 145).addBox(-2F, 0F, -0.5F, 4F, 15F, 1F) // wrap
                .texOffs(208, 145).addBox(1.9F, 1F, -0.3F, 1F, 11F, 1F), // strip
                PartPose.offsetAndRotation(4F, -15F, -5.85F, 0.04F, 0F, 0.51F));

        spine.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(140, 81).addBox(-5F, -10F, -4F, 10F, 10F, 9F) // hood
                .texOffs(108, 113).addBox(-4F, -11F, -4.5F, 8F, 2F, 8F) // hood
                .texOffs(84, 114).addBox(-4F, -9F, -5F, 8F, 9F, 1F) // shadow
                .texOffs(234, 122).addBox(-3F, -7F, -5.5F, 6F, 6F, 2F) // skin
                .texOffs(0, 133).addBox(-3.5F, -7.1F, -6F, 7F, 2F, 1F) // blind
                .texOffs(110, 131).addBox(-1F, -5F, -6.1F, 2F, 2F, 2F) // skin
                .texOffs(130, 145).addBox(-3.25F, -3.4F, -5.9F, 6F, 4F, 2F) // veil
                .texOffs(146, 145).addBox(-3.2F, 0.4F, -5.6F, 2F, 5F, 1F) // veil
                .texOffs(152, 145).addBox(0.1F, 0.5F, -5.4F, 2F, 3F, 1F) // veil
                .texOffs(158, 145).addBox(-5.6F, -9.1F, -7.6F, 11F, 2F, 3F) // hood
                .texOffs(186, 145).addBox(-5.2F, -6.2F, -6.9F, 2F, 11F, 1F) // strip
                .texOffs(192, 145).addBox(3.35F, -6.5F, -6.8F, 2F, 7F, 1F) // strip
                .texOffs(62, 124).addBox(-5.1F, -10.3F, -7F, 10F, 3F, 4F) // hood
                .texOffs(224, 96).addBox(-5.5F, -8F, -6.5F, 2F, 9F, 5F) // hood
                .texOffs(224, 96).addBox(3.5F, -8F, -6.5F, 2F, 9F, 5F), // hood
                PartPose.offsetAndRotation(0F, -15F, -2F, -0.10472F, -0.20944F, 0.05236F));

        PartDefinition left_arm = spine.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(224, 110).addBox(0F, -3F, -3F, 7F, 6F, 6F) // mantle
                .texOffs(170, 114).addBox(6F, -2.5F, -2.5F, 5F, 5F, 5F) // robe
                .texOffs(102, 123).addBox(10F, -2F, -2F, 4F, 4F, 4F), // wrap
                PartPose.offsetAndRotation(6F, -12F, 0F, 0F, 0.47124F, -0.05236F));

        // The pole swivels inside the fist, inheriting the entire reach.

        PartDefinition grip = left_arm.addOrReplaceChild("grip", CubeListBuilder.create()
                .texOffs(150, 123).addBox(-1.5F, -2.1F, -1.5F, 3F, 4F, 3F) // skin
                .texOffs(16, 133).addBox(-1.8F, -1F, -2F, 2F, 2F, 1F), // skin
                PartPose.offsetAndRotation(15F, 0F, 0F, 0F, -0.64577F, 0F));

        PartDefinition pole = grip.addOrReplaceChild("pole", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0.17453F, 0F, -0.15708F));

        pole.addOrReplaceChild("staff", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1F, -19F, -1F, 2F, 63F, 2F) // shaft
                .texOffs(58, 131).addBox(-1.5F, -20F, -1.5F, 3F, 2F, 3F) // brass
                .texOffs(190, 123).addBox(-1.5F, 26F, -1.5F, 3F, 4F, 3F) // binding
                .texOffs(90, 124).addBox(-1.5F, 42F, -1.5F, 3F, 4F, 3F), // metal
                PartPose.offset(0F, 0F, 0F));

        PartDefinition right_arm = spine.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(224, 81).addBox(-2.5F, -2F, -3F, 5F, 9F, 6F), // mantle
                PartPose.offsetAndRotation(-7F, -12F, 0F, -0.20944F, 0F, 0.15708F));

        PartDefinition elbow = right_arm.addOrReplaceChild("elbow", CubeListBuilder.create()
                .texOffs(150, 112).addBox(-2.6F, -0.5F, -2.5F, 5F, 6F, 5F) // robe
                .texOffs(162, 124).addBox(-2F, 5F, -2F, 4F, 3F, 4F), // wrap
                PartPose.offsetAndRotation(0F, 6F, 0F, -0.45379F, 0F, 0F));

        PartDefinition palm = elbow.addOrReplaceChild("palm", CubeListBuilder.create()
                .texOffs(70, 131).addBox(-2.1F, 0F, -1F, 4F, 3F, 2F) // skin
                .texOffs(156, 130).addBox(1.8F, 0.3F, -1.6F, 1F, 2F, 2F), // skin
                PartPose.offsetAndRotation(0F, 8F, 0F, 0.08727F, 0F, 0F));

        palm.addOrReplaceChild("obols", CubeListBuilder.create()
                .texOffs(46, 175).addBox(-1.99F, -0.5F, -0.5F, 2F, 2F, 1F) // coin
                .texOffs(52, 175).addBox(0.01F, -1.3F, -0.55F, 2F, 2F, 1F), // coin
                PartPose.offset(0F, 1.45F, 0F));

        PartDefinition fingers = palm.addOrReplaceChild("fingers", CubeListBuilder.create()
                .texOffs(162, 131).addBox(-1.5F, 0F, -0.4F, 3F, 3F, 1F), // skin
                PartPose.offsetAndRotation(0F, 3F, -0.8F, -0.95993F, 0F, 0F));

        fingers.addOrReplaceChild("tips", CubeListBuilder.create()
                .texOffs(22, 133).addBox(-1.4F, 0F, -0.5F, 3F, 2F, 1F), // skin
                PartPose.offsetAndRotation(0F, 3F, 0F, -0.7854F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
