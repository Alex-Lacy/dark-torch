package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class MoonManModel extends EntityModel<LivingEntityRenderState> {
    public MoonManModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition stride = root.addOrReplaceChild("stride", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0F, -25F, 0F, 0F, 0F, 0F));

        PartDefinition stoop = stride.addOrReplaceChild("stoop", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition back = stoop.addOrReplaceChild("back", CubeListBuilder.create()
            .texOffs(78, 80).addBox(-9F, -14F, -7F, 18F, 17F, 14F)
            .texOffs(92, 154).addBox(-10F, -7F, -8F, 20F, 5F, 16F)
            .texOffs(54, 125).addBox(-12F, -29F, -13F, 24F, 17F, 11F)
            .texOffs(56, 211).addBox(-10F, -31F, -13F, 20F, 2F, 10F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition hipRight = back.addOrReplaceChild("hipRight", CubeListBuilder.create()
            .texOffs(16, 80).addBox(-4F, 0F, -5F, 8F, 23F, 10F),
            PartPose.offsetAndRotation(-7F, 0F, 0F, 0F, 0F, 0F));

        hipRight.addOrReplaceChild("shinRight", CubeListBuilder.create()
            .texOffs(52, 80).addBox(-3F, 0F, -3F, 6F, 26F, 7F)
            .texOffs(0, 176).addBox(-4F, 23F, -10.5F, 8F, 5F, 14F),
            PartPose.offsetAndRotation(0F, 21F, 0F, 0F, 0F, 0F));

        PartDefinition ribRight = back.addOrReplaceChild("ribRight", CubeListBuilder.create()
            .texOffs(142, 80).addBox(-2F, -18F, -5F, 4F, 19F, 11F)
            .texOffs(226, 125).addBox(-2.5F, -17F, -6F, 5F, 14F, 3F),
            PartPose.offsetAndRotation(-10F, -12F, 0F, 0.20944F, 0F, -0.0872665F));

        ribRight.addOrReplaceChild("spurRight0", CubeListBuilder.create()
            .texOffs(232, 80).addBox(-1.5F, -14F, -1.5F, 3F, 15F, 3F)
            .texOffs(192, 211).addBox(-1F, -19F, -1F, 2F, 6F, 2F),
            PartPose.offsetAndRotation(-1F, -5F, 2F, 0.733038F, 0F, -0.226893F));

        ribRight.addOrReplaceChild("spurRight1", CubeListBuilder.create()
            .texOffs(232, 80).addBox(-1.5F, -14F, -1.5F, 3F, 15F, 3F)
            .texOffs(192, 211).addBox(-1F, -19F, -1F, 2F, 6F, 2F),
            PartPose.offsetAndRotation(-1F, -10F, 2F, 0.802851F, 0F, -0.226893F));

        ribRight.addOrReplaceChild("spurRight2", CubeListBuilder.create()
            .texOffs(232, 80).addBox(-1.5F, -14F, -1.5F, 3F, 15F, 3F)
            .texOffs(192, 211).addBox(-1F, -19F, -1F, 2F, 6F, 2F),
            PartPose.offsetAndRotation(-1F, -15F, 2F, 0.872665F, 0F, -0.226893F));

        PartDefinition hipLeft = back.addOrReplaceChild("hipLeft", CubeListBuilder.create()
            .texOffs(16, 80).addBox(-4F, 0F, -5F, 8F, 23F, 10F),
            PartPose.offsetAndRotation(7F, 0F, 0F, 0F, 0F, 0F));

        hipLeft.addOrReplaceChild("shinLeft", CubeListBuilder.create()
            .texOffs(52, 80).addBox(-3F, 0F, -3F, 6F, 26F, 7F)
            .texOffs(0, 176).addBox(-4F, 23F, -10.5F, 8F, 5F, 14F),
            PartPose.offsetAndRotation(0F, 21F, 0F, 0F, 0F, 0F));

        PartDefinition ribLeft = back.addOrReplaceChild("ribLeft", CubeListBuilder.create()
            .texOffs(142, 80).addBox(-2F, -18F, -5F, 4F, 19F, 11F)
            .texOffs(226, 125).addBox(-2.5F, -17F, -6F, 5F, 14F, 3F),
            PartPose.offsetAndRotation(10F, -12F, 0F, 0.20944F, 0F, 0.0872665F));

        ribLeft.addOrReplaceChild("spurLeft0", CubeListBuilder.create()
            .texOffs(232, 80).addBox(-1.5F, -14F, -1.5F, 3F, 15F, 3F)
            .texOffs(192, 211).addBox(-1F, -19F, -1F, 2F, 6F, 2F),
            PartPose.offsetAndRotation(1F, -5F, 2F, 0.733038F, 0F, 0.226893F));

        ribLeft.addOrReplaceChild("spurLeft1", CubeListBuilder.create()
            .texOffs(232, 80).addBox(-1.5F, -14F, -1.5F, 3F, 15F, 3F)
            .texOffs(192, 211).addBox(-1F, -19F, -1F, 2F, 6F, 2F),
            PartPose.offsetAndRotation(1F, -10F, 2F, 0.802851F, 0F, 0.226893F));

        ribLeft.addOrReplaceChild("spurLeft2", CubeListBuilder.create()
            .texOffs(232, 80).addBox(-1.5F, -14F, -1.5F, 3F, 15F, 3F)
            .texOffs(192, 211).addBox(-1F, -19F, -1F, 2F, 6F, 2F),
            PartPose.offsetAndRotation(1F, -15F, 2F, 0.872665F, 0F, 0.226893F));

        PartDefinition bundle = back.addOrReplaceChild("bundle", CubeListBuilder.create()
            .texOffs(156, 0).addBox(-12F, -17F, -7F, 24F, 34F, 14F)
            .texOffs(0, 154).addBox(-14F, -9F, -9F, 28F, 4F, 18F)
            .texOffs(0, 154).addBox(-14F, 9F, -9F, 28F, 4F, 18F),
            PartPose.offsetAndRotation(0F, -20F, 11F, 0.436332F, 0F, 0F));

        PartDefinition briar0 = bundle.addOrReplaceChild("briar0", CubeListBuilder.create()
            .texOffs(0, 80).addBox(-2F, -22F, -2F, 4F, 41F, 4F),
            PartPose.offsetAndRotation(-12.5F, 0F, -6F, 0.15708F, 0F, -0.316341F));

        briar0.addOrReplaceChild("thorn0", CubeListBuilder.create()
            .texOffs(242, 125).addBox(-1F, -12F, -1F, 2F, 13F, 2F),
            PartPose.offsetAndRotation(0F, -14F, 0F, -0.541052F, 0F, -0.558505F));

        PartDefinition briar1 = bundle.addOrReplaceChild("briar1", CubeListBuilder.create()
            .texOffs(76, 0).addBox(-2F, -29F, -2F, 4F, 49F, 4F),
            PartPose.offsetAndRotation(-7.5F, 0F, -6F, -0.191986F, 0F, -0.189805F));

        briar1.addOrReplaceChild("thorn1", CubeListBuilder.create()
            .texOffs(242, 125).addBox(-1F, -12F, -1F, 2F, 13F, 2F),
            PartPose.offsetAndRotation(0F, -21F, 0F, -0.541052F, 0F, -0.558505F));

        PartDefinition briar2 = bundle.addOrReplaceChild("briar2", CubeListBuilder.create()
            .texOffs(232, 0).addBox(-2F, -23F, -2F, 4F, 44F, 4F),
            PartPose.offsetAndRotation(-2.5F, 0F, -6F, 0.0174533F, 0F, -0.0632682F));

        briar2.addOrReplaceChild("thorn2", CubeListBuilder.create()
            .texOffs(242, 125).addBox(-1F, -12F, -1F, 2F, 13F, 2F),
            PartPose.offsetAndRotation(0F, -15F, 0F, -0.541052F, 0F, -0.558505F));

        PartDefinition briar3 = bundle.addOrReplaceChild("briar3", CubeListBuilder.create()
            .texOffs(44, 0).addBox(-2F, -30F, -2F, 4F, 52F, 4F),
            PartPose.offsetAndRotation(2.5F, 0F, -6F, 0.122173F, 0F, 0.0632682F));

        briar3.addOrReplaceChild("thorn3", CubeListBuilder.create()
            .texOffs(242, 125).addBox(-1F, -12F, -1F, 2F, 13F, 2F),
            PartPose.offsetAndRotation(0F, -22F, 0F, -0.541052F, 0F, 0.558505F));

        PartDefinition briar4 = bundle.addOrReplaceChild("briar4", CubeListBuilder.create()
            .texOffs(108, 0).addBox(-2F, -24F, -2F, 4F, 47F, 4F),
            PartPose.offsetAndRotation(7.5F, 0F, -6F, -0.0872665F, 0F, 0.189805F));

        briar4.addOrReplaceChild("thorn4", CubeListBuilder.create()
            .texOffs(242, 125).addBox(-1F, -12F, -1F, 2F, 13F, 2F),
            PartPose.offsetAndRotation(0F, -16F, 0F, -0.541052F, 0F, 0.558505F));

        PartDefinition briar5 = bundle.addOrReplaceChild("briar5", CubeListBuilder.create()
            .texOffs(60, 0).addBox(-2F, -31F, -2F, 4F, 50F, 4F),
            PartPose.offsetAndRotation(12.5F, 0F, -6F, 0.15708F, 0F, 0.316341F));

        briar5.addOrReplaceChild("thorn5", CubeListBuilder.create()
            .texOffs(242, 125).addBox(-1F, -12F, -1F, 2F, 13F, 2F),
            PartPose.offsetAndRotation(0F, -23F, 0F, -0.541052F, 0F, 0.558505F));

        PartDefinition briar6 = bundle.addOrReplaceChild("briar6", CubeListBuilder.create()
            .texOffs(140, 0).addBox(-2F, -25F, -2F, 4F, 45F, 4F),
            PartPose.offsetAndRotation(-10.5F, 0F, 7F, -0.191986F, 0F, -0.265726F));

        briar6.addOrReplaceChild("thorn6", CubeListBuilder.create()
            .texOffs(242, 125).addBox(-1F, -12F, -1F, 2F, 13F, 2F),
            PartPose.offsetAndRotation(0F, -17F, 0F, 0.541052F, 0F, -0.558505F));

        PartDefinition briar7 = bundle.addOrReplaceChild("briar7", CubeListBuilder.create()
            .texOffs(28, 0).addBox(-2F, -32F, -2F, 4F, 53F, 4F),
            PartPose.offsetAndRotation(-5.5F, 0F, 7F, 0.0174533F, 0F, -0.13919F));

        briar7.addOrReplaceChild("thorn7", CubeListBuilder.create()
            .texOffs(242, 125).addBox(-1F, -12F, -1F, 2F, 13F, 2F),
            PartPose.offsetAndRotation(0F, -24F, 0F, 0.541052F, 0F, -0.558505F));

        PartDefinition briar8 = bundle.addOrReplaceChild("briar8", CubeListBuilder.create()
            .texOffs(92, 0).addBox(-2F, -26F, -2F, 4F, 48F, 4F),
            PartPose.offsetAndRotation(-0.5F, 0F, 7F, 0.122173F, 0F, -0.0126536F));

        briar8.addOrReplaceChild("thorn8", CubeListBuilder.create()
            .texOffs(242, 125).addBox(-1F, -12F, -1F, 2F, 13F, 2F),
            PartPose.offsetAndRotation(0F, -18F, 0F, 0.541052F, 0F, -0.558505F));

        PartDefinition briar9 = bundle.addOrReplaceChild("briar9", CubeListBuilder.create()
            .texOffs(12, 0).addBox(-2F, -33F, -2F, 4F, 56F, 4F),
            PartPose.offsetAndRotation(4.5F, 0F, 7F, -0.0872665F, 0F, 0.113883F));

        briar9.addOrReplaceChild("thorn9", CubeListBuilder.create()
            .texOffs(242, 125).addBox(-1F, -12F, -1F, 2F, 13F, 2F),
            PartPose.offsetAndRotation(0F, -25F, 0F, 0.541052F, 0F, 0.558505F));

        PartDefinition briar10 = bundle.addOrReplaceChild("briar10", CubeListBuilder.create()
            .texOffs(124, 0).addBox(-2F, -27F, -2F, 4F, 46F, 4F),
            PartPose.offsetAndRotation(9.5F, 0F, 7F, 0.15708F, 0F, 0.240419F));

        briar10.addOrReplaceChild("thorn10", CubeListBuilder.create()
            .texOffs(242, 125).addBox(-1F, -12F, -1F, 2F, 13F, 2F),
            PartPose.offsetAndRotation(0F, -19F, 0F, 0.541052F, 0F, 0.558505F));

        PartDefinition skull = stoop.addOrReplaceChild("skull", CubeListBuilder.create()
            .texOffs(116, 176).addBox(-6F, -6F, -6F, 12F, 10F, 7F)
            .texOffs(172, 80).addBox(-8F, -11F, -16F, 16F, 16F, 14F)
            .texOffs(66, 195).addBox(-5F, 4F, -16.5F, 10F, 5F, 10F)
            .texOffs(214, 195).addBox(-2F, -4.3F, -20F, 4F, 9F, 5F)
            .texOffs(232, 176).addBox(-3F, 7F, -18.3F, 6F, 10F, 5F),
            PartPose.offsetAndRotation(0F, -26F, -12F, 0F, 0F, 0F));

        skull.addOrReplaceChild("brow1", CubeListBuilder.create()
            .texOffs(216, 211).addBox(-4F, -1F, -2F, 8F, 2F, 3F)
            .texOffs(0, 211).addBox(-3F, 9F, -0.5F, 6F, 9F, 4F),
            PartPose.offsetAndRotation(-4.2F, -5F, -16.16F, 0F, 0F, -0.174533F));

        skull.addOrReplaceChild("brow3", CubeListBuilder.create()
            .texOffs(216, 211).addBox(-4F, -1F, -2F, 8F, 2F, 3F)
            .texOffs(0, 211).addBox(-3F, 9F, -0.5F, 6F, 9F, 4F),
            PartPose.offsetAndRotation(4.2F, -5F, -15.84F, 0F, 0F, 0.174533F));

        skull.addOrReplaceChild("whistle", CubeListBuilder.create()
            .texOffs(232, 195).addBox(-1F, 0F, -1F, 2F, 12F, 2F)
            .texOffs(142, 211).addBox(-2F, 11F, -2F, 4F, 6F, 4F),
            PartPose.offsetAndRotation(0F, 6F, -10F, -0.279253F, 0F, 0F));

        PartDefinition fork_arm = stoop.addOrReplaceChild("fork_arm", CubeListBuilder.create()
            .texOffs(156, 125).addBox(-5F, -5F, -5F, 10F, 13F, 11F)
            .texOffs(164, 154).addBox(-4F, -4.5F, -4.5F, 10F, 11F, 10F)
            .texOffs(198, 125).addBox(-3.5F, 7F, -3.5F, 7F, 17F, 7F),
            PartPose.offsetAndRotation(-14F, -24F, -7F, 0.10472F, 0F, 0.279253F));

        PartDefinition elbow0 = fork_arm.addOrReplaceChild("elbow0", CubeListBuilder.create()
            .texOffs(124, 125).addBox(-4F, -1F, -4F, 8F, 18F, 8F)
            .texOffs(20, 211).addBox(-4.5F, 11F, -4.5F, 9F, 4F, 9F),
            PartPose.offsetAndRotation(0F, 22F, 0F, -0.890118F, 0F, 0F));

        PartDefinition grip0 = elbow0.addOrReplaceChild("grip0", CubeListBuilder.create()
            .texOffs(44, 176).addBox(-5F, -4F, -5F, 10F, 9F, 10F),
            PartPose.offsetAndRotation(0F, 19F, 0F, 1.11471F, 0.196158F, -0.20005F));

        PartDefinition lantern_arm = stoop.addOrReplaceChild("lantern_arm", CubeListBuilder.create()
            .texOffs(156, 125).addBox(-5F, -5F, -5F, 10F, 13F, 11F)
            .texOffs(164, 154).addBox(-6F, -4.5F, -4.5F, 10F, 11F, 10F)
            .texOffs(198, 125).addBox(-3.5F, 7F, -3.5F, 7F, 17F, 7F),
            PartPose.offsetAndRotation(14F, -24F, -7F, 0.10472F, 0F, -0.279253F));

        PartDefinition elbow1 = lantern_arm.addOrReplaceChild("elbow1", CubeListBuilder.create()
            .texOffs(124, 125).addBox(-4F, -1F, -4F, 8F, 18F, 8F)
            .texOffs(20, 211).addBox(-4.5F, 11F, -4.5F, 9F, 4F, 9F),
            PartPose.offsetAndRotation(0F, 22F, 0F, -0.890118F, 0F, 0F));

        PartDefinition grip1 = elbow1.addOrReplaceChild("grip1", CubeListBuilder.create()
            .texOffs(44, 176).addBox(-5F, -4F, -5F, 10F, 9F, 10F),
            PartPose.offsetAndRotation(0F, 19F, 0F, 0.765641F, -0.196158F, 0.20005F));

        grip0.addOrReplaceChild("hook", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-1.5F, -39F, -1.5F, 3F, 77F, 3F)
            .texOffs(216, 176).addBox(-2.1F, -41F, -2F, 4F, 12F, 4F)
            .texOffs(0, 195).addBox(-2F, -42F, -13F, 4F, 4F, 12F)
            .texOffs(244, 154).addBox(-1.5F, -41F, -15F, 3F, 12F, 3F)
            .texOffs(142, 211).addBox(-2F, 34F, -2F, 4F, 6F, 4F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition lantern = grip1.addOrReplaceChild("lantern", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0F));

        lantern.addOrReplaceChild("links", CubeListBuilder.create()
            .texOffs(244, 80).addBox(-1F, 0F, -1F, 2F, 15F, 2F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        lantern.addOrReplaceChild("cage", CubeListBuilder.create()
            .texOffs(106, 195).addBox(-6F, 14F, -6F, 12F, 3F, 12F)
            .texOffs(204, 154).addBox(-5F, 17F, -5F, 10F, 11F, 10F)
            .texOffs(154, 195).addBox(-6F, 28F, -6F, 12F, 3F, 12F)
            .texOffs(252, 80).addBox(-5.2F, 16F, -5.2F, 1F, 13F, 1F)
            .texOffs(252, 80).addBox(-5.2F, 16F, 4.2F, 1F, 13F, 1F)
            .texOffs(252, 80).addBox(4.2F, 16F, -5.2F, 1F, 13F, 1F)
            .texOffs(252, 80).addBox(4.2F, 16F, 4.2F, 1F, 13F, 1F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        bundle.addOrReplaceChild("switchWood", CubeListBuilder.create()
            .texOffs(248, 0).addBox(-1F, -16F, -1F, 2F, 31F, 2F)
            .texOffs(192, 211).addBox(0F, -12F, -0.8F, 2F, 6F, 2F),
            PartPose.offsetAndRotation(4F, 0F, -7.2F, 0F, 0F, 0.10472F));

        PartDefinition dog = root.addOrReplaceChild("dog", CubeListBuilder.create()
            .texOffs(0, 125).addBox(-3F, -4F, -11F, 6F, 8F, 21F)
            .texOffs(84, 176).addBox(-4F, -5F, -12F, 8F, 11F, 8F),
            PartPose.offsetAndRotation(42F, 11F, 10F, 0F, 0F, 0F));

        dog.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(154, 176).addBox(-1F, 0F, 0F, 2F, 2F, 15F),
            PartPose.offsetAndRotation(0F, -1F, 9F, 0.680678F, 0F, 0F));

        PartDefinition hound = dog.addOrReplaceChild("hound", CubeListBuilder.create()
            .texOffs(188, 176).addBox(-3.5F, -9F, -4F, 7F, 10F, 7F)
            .texOffs(158, 211).addBox(-4.5F, -7F, -4.5F, 9F, 2F, 8F),
            PartPose.offsetAndRotation(0F, -2F, -9F, -0.471239F, 0F, 0F));

        hound.addOrReplaceChild("sniff", CubeListBuilder.create()
            .texOffs(32, 195).addBox(-4F, -4F, -6F, 8F, 7F, 9F)
            .texOffs(116, 211).addBox(-2.5F, 0F, -13F, 5F, 4F, 8F)
            .texOffs(238, 211).addBox(-2F, -1F, -14F, 4F, 3F, 2F)
            .texOffs(240, 195).addBox(-4.35F, -2F, -3F, 2F, 8F, 4F)
            .texOffs(240, 195).addBox(2.35F, -2F, -3F, 2F, 8F, 4F),
            PartPose.offsetAndRotation(0F, -10F, 0F, 0.471239F, 0F, 0F));

        dog.addOrReplaceChild("paw0", CubeListBuilder.create()
            .texOffs(202, 195).addBox(-1F, 0F, -2F, 2F, 11F, 4F)
            .texOffs(200, 211).addBox(-1.5F, 10F, -3.3F, 3F, 2F, 5F),
            PartPose.offsetAndRotation(-2.6F, 1F, -9.4F, 0F, 0F, 0F));

        dog.addOrReplaceChild("paw1", CubeListBuilder.create()
            .texOffs(202, 195).addBox(-1F, 0F, -2F, 2F, 11F, 4F)
            .texOffs(200, 211).addBox(-1.5F, 10F, -3.3F, 3F, 2F, 5F),
            PartPose.offsetAndRotation(-2.6F, 1F, 7.7F, 0F, 0F, 0F));

        dog.addOrReplaceChild("paw2", CubeListBuilder.create()
            .texOffs(202, 195).addBox(-1F, 0F, -2F, 2F, 11F, 4F)
            .texOffs(200, 211).addBox(-1.5F, 10F, -3.3F, 3F, 2F, 5F),
            PartPose.offsetAndRotation(2.6F, 1F, -9.4F, 0F, 0F, 0F));

        dog.addOrReplaceChild("paw3", CubeListBuilder.create()
            .texOffs(202, 195).addBox(-1F, 0F, -2F, 2F, 11F, 4F)
            .texOffs(200, 211).addBox(-1.5F, 10F, -3.3F, 3F, 2F, 5F),
            PartPose.offsetAndRotation(2.6F, 1F, 7.7F, 0F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
