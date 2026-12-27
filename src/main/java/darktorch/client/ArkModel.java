package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ArkModel extends EntityModel<LivingEntityRenderState> {
    public ArkModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        CubeListBuilder hull = CubeListBuilder.create();

        // Clinker hull and transom
        hull.texOffs(404, 142).addBox(-9.5F, 21F, -10.5F, 19, 3, 21);
        hull.texOffs(64, 224).addBox(-4.5F, 21F, 10.5F, 9, 3, 3);
        hull.texOffs(192, 224).addBox(-1.5F, 21F, 13.5F, 3, 3, 2);
        hull.texOffs(88, 224).addBox(-5F, 21F, -13.5F, 10, 3, 3);
        hull.texOffs(0, 185).addBox(-14F, 17F, -13.5F, 28, 4, 27);
        hull.texOffs(292, 216).addBox(-9F, 17F, 13.5F, 18, 4, 3);
        hull.texOffs(114, 224).addBox(-6F, 17F, 16.5F, 12, 4, 2);
        hull.texOffs(334, 216).addBox(-9.5F, 17F, -16.5F, 19, 4, 3);
        hull.texOffs(114, 224).addBox(-6F, 17F, -18.5F, 12, 4, 2);
        hull.texOffs(270, 142).addBox(-17.5F, 12F, -16F, 35, 5, 32);
        hull.texOffs(298, 185).addBox(-12.5F, 12F, 16F, 25, 5, 3);
        hull.texOffs(378, 216).addBox(-9.5F, 12F, 19F, 19, 5, 2);
        hull.texOffs(354, 185).addBox(-13F, 12F, -19F, 26, 5, 3);
        hull.texOffs(378, 216).addBox(-9.5F, 12F, -21F, 19, 5, 2);
        hull.texOffs(112, 142).addBox(-21F, 7F, -18.5F, 42, 5, 37);
        hull.texOffs(412, 185).addBox(-16F, 7F, 18.5F, 32, 5, 3);
        hull.texOffs(420, 216).addBox(-13F, 7F, 21.5F, 26, 5, 2);
        hull.texOffs(0, 216).addBox(-16.5F, 7F, -21.5F, 33, 5, 3);
        hull.texOffs(420, 216).addBox(-13F, 7F, -23.5F, 26, 5, 2);
        hull.texOffs(140, 0).addBox(-23F, 2F, -20F, 46, 5, 40);
        hull.texOffs(72, 216).addBox(-18F, 2F, 20F, 36, 5, 3);
        hull.texOffs(0, 224).addBox(-15F, 2F, 23F, 30, 5, 2);
        hull.texOffs(150, 216).addBox(-18.5F, 2F, -23F, 37, 5, 3);
        hull.texOffs(0, 224).addBox(-15F, 2F, -25F, 30, 5, 2);
        hull.texOffs(312, 0).addBox(-24F, 0F, -21.5F, 48, 2, 43);
        hull.texOffs(202, 224).addBox(-19F, 0F, 21.5F, 38, 2, 3);
        hull.texOffs(394, 224).addBox(-16F, 0F, 24.5F, 32, 2, 2);
        hull.texOffs(284, 224).addBox(-19.5F, 0F, -24.5F, 39, 2, 3);
        hull.texOffs(394, 224).addBox(-16F, 0F, -26.5F, 32, 2, 2);

        // Bow opening and jambs
        hull.texOffs(440, 98).addBox(-8.5F, 5F, -24.8F, 17, 18, 11);
        hull.texOffs(432, 53).addBox(-11.5F, 4F, -25.2F, 3, 19, 13);
        hull.texOffs(496, 185).addBox(-12F, 6F, -25.55F, 4, 2, 4);
        hull.texOffs(496, 185).addBox(-12F, 19F, -25.55F, 4, 2, 4);
        hull.texOffs(432, 53).addBox(8.5F, 4F, -25.2F, 3, 19, 13);
        hull.texOffs(496, 185).addBox(8F, 6F, -25.55F, 4, 2, 4);
        hull.texOffs(496, 185).addBox(8F, 19F, -25.55F, 4, 2, 4);
        hull.texOffs(230, 216).addBox(-13.5F, 2F, -26.7F, 27, 4, 4);

        // Gallery
        hull.texOffs(0, 0).addBox(-15F, -13F, -20F, 30, 13, 40);
        hull.texOffs(494, 53).addBox(-16.5F, -13F, -20.5F, 3, 13, 1);
        hull.texOffs(494, 53).addBox(-16.5F, -13F, -10.5F, 3, 13, 1);
        hull.texOffs(494, 53).addBox(-16.5F, -13F, -0.5F, 3, 13, 1);
        hull.texOffs(494, 53).addBox(-16.5F, -13F, 9.5F, 3, 13, 1);
        hull.texOffs(494, 53).addBox(-16.5F, -13F, 19.5F, 3, 13, 1);
        hull.texOffs(340, 53).addBox(-17F, -1.9F, -21F, 4, 2, 42);
        hull.texOffs(498, 216).addBox(-23.5F, -1F, -17F, 3, 2, 4);
        hull.texOffs(368, 224).addBox(-24F, -2F, -17F, 4, 1, 4);
        hull.texOffs(482, 185).addBox(-21F, -3F, -21F, 3, 4, 4);
        hull.texOffs(368, 224).addBox(-21.5F, -4F, -21F, 4, 1, 4);
        hull.texOffs(284, 185).addBox(-18.5F, -5F, -25F, 3, 6, 4);
        hull.texOffs(368, 224).addBox(-19F, -6F, -25F, 4, 1, 4);
        hull.texOffs(498, 216).addBox(-23.5F, -1F, 13F, 3, 2, 4);
        hull.texOffs(368, 224).addBox(-24F, -2F, 13F, 4, 1, 4);
        hull.texOffs(482, 185).addBox(-21F, -3F, 17F, 3, 4, 4);
        hull.texOffs(368, 224).addBox(-21.5F, -4F, 17F, 4, 1, 4);
        hull.texOffs(284, 185).addBox(-18.5F, -5F, 21F, 3, 6, 4);
        hull.texOffs(368, 224).addBox(-19F, -6F, 21F, 4, 1, 4);
        hull.texOffs(494, 53).addBox(13.5F, -13F, -20.5F, 3, 13, 1);
        hull.texOffs(494, 53).addBox(13.5F, -13F, -10.5F, 3, 13, 1);
        hull.texOffs(494, 53).addBox(13.5F, -13F, -0.5F, 3, 13, 1);
        hull.texOffs(494, 53).addBox(13.5F, -13F, 9.5F, 3, 13, 1);
        hull.texOffs(494, 53).addBox(13.5F, -13F, 19.5F, 3, 13, 1);
        hull.texOffs(340, 53).addBox(13F, -1.9F, -21F, 4, 2, 42);
        hull.texOffs(498, 216).addBox(20.5F, -1F, -17F, 3, 2, 4);
        hull.texOffs(368, 224).addBox(20F, -2F, -17F, 4, 1, 4);
        hull.texOffs(482, 185).addBox(18F, -3F, -21F, 3, 4, 4);
        hull.texOffs(368, 224).addBox(17.5F, -4F, -21F, 4, 1, 4);
        hull.texOffs(284, 185).addBox(15.5F, -5F, -25F, 3, 6, 4);
        hull.texOffs(368, 224).addBox(15F, -6F, -25F, 4, 1, 4);
        hull.texOffs(498, 216).addBox(20.5F, -1F, 13F, 3, 2, 4);
        hull.texOffs(368, 224).addBox(20F, -2F, 13F, 4, 1, 4);
        hull.texOffs(482, 185).addBox(18F, -3F, 17F, 3, 4, 4);
        hull.texOffs(368, 224).addBox(17.5F, -4F, 17F, 4, 1, 4);
        hull.texOffs(284, 185).addBox(15.5F, -5F, 21F, 3, 6, 4);
        hull.texOffs(368, 224).addBox(15F, -6F, 21F, 4, 1, 4);

        // Barrel roof, flashing and ridge
        hull.texOffs(0, 53).addBox(-17.5F, -15F, -21F, 35, 3, 42);
        hull.texOffs(0, 98).addBox(-19F, -17F, -21F, 38, 2, 42);
        hull.texOffs(160, 98).addBox(-16F, -19F, -21F, 32, 2, 42);
        hull.texOffs(308, 98).addBox(-12F, -21F, -21F, 24, 2, 42);
        hull.texOffs(0, 142).addBox(-7F, -22F, -21F, 14, 1, 42);
        hull.texOffs(154, 53).addBox(-2F, -23.4F, -21.5F, 4, 2, 43);
        hull.texOffs(248, 53).addBox(-19.5F, -15.5F, -21.5F, 3, 2, 43);
        hull.texOffs(462, 224).addBox(-19.3F, -17.25F, -19F, 5, 2, 2);
        hull.texOffs(462, 224).addBox(-16.3F, -19.25F, -19F, 5, 2, 2);
        hull.texOffs(462, 224).addBox(-12.3F, -21.25F, -19F, 5, 2, 2);
        hull.texOffs(476, 224).addBox(-7.3F, -22.25F, -19F, 5, 1, 2);
        hull.texOffs(462, 224).addBox(-19.3F, -17.25F, -1F, 5, 2, 2);
        hull.texOffs(462, 224).addBox(-16.3F, -19.25F, -1F, 5, 2, 2);
        hull.texOffs(462, 224).addBox(-12.3F, -21.25F, -1F, 5, 2, 2);
        hull.texOffs(476, 224).addBox(-7.3F, -22.25F, -1F, 5, 1, 2);
        hull.texOffs(462, 224).addBox(-19.3F, -17.25F, 17F, 5, 2, 2);
        hull.texOffs(462, 224).addBox(-16.3F, -19.25F, 17F, 5, 2, 2);
        hull.texOffs(462, 224).addBox(-12.3F, -21.25F, 17F, 5, 2, 2);
        hull.texOffs(476, 224).addBox(-7.3F, -22.25F, 17F, 5, 1, 2);
        hull.texOffs(248, 53).addBox(16.5F, -15.5F, -21.5F, 3, 2, 43);
        hull.texOffs(462, 224).addBox(14.3F, -17.25F, -19F, 5, 2, 2);
        hull.texOffs(462, 224).addBox(11.3F, -19.25F, -19F, 5, 2, 2);
        hull.texOffs(462, 224).addBox(7.3F, -21.25F, -19F, 5, 2, 2);
        hull.texOffs(476, 224).addBox(2.3F, -22.25F, -19F, 5, 1, 2);
        hull.texOffs(462, 224).addBox(14.3F, -17.25F, -1F, 5, 2, 2);
        hull.texOffs(462, 224).addBox(11.3F, -19.25F, -1F, 5, 2, 2);
        hull.texOffs(462, 224).addBox(7.3F, -21.25F, -1F, 5, 2, 2);
        hull.texOffs(476, 224).addBox(2.3F, -22.25F, -1F, 5, 1, 2);
        hull.texOffs(462, 224).addBox(14.3F, -17.25F, 17F, 5, 2, 2);
        hull.texOffs(462, 224).addBox(11.3F, -19.25F, 17F, 5, 2, 2);
        hull.texOffs(462, 224).addBox(7.3F, -21.25F, 17F, 5, 2, 2);
        hull.texOffs(476, 224).addBox(2.3F, -22.25F, 17F, 5, 1, 2);

        // Sternpost, steering blade and rising stem
        hull.texOffs(494, 0).addBox(-2.5F, -8F, 24F, 5, 24, 3);
        hull.texOffs(502, 53).addBox(-1.5F, 8F, 26.5F, 3, 12, 2);
        hull.texOffs(142, 224).addBox(-3F, -8.5F, 23.8F, 6, 2, 4);
        hull.texOffs(142, 224).addBox(-3F, 2F, 23.8F, 6, 2, 4);
        hull.texOffs(142, 224).addBox(-3F, 12F, 23.8F, 6, 2, 4);
        hull.texOffs(464, 53).addBox(-3F, -10F, -28F, 6, 13, 9);
        hull.texOffs(224, 185).addBox(-3.5F, -12F, -28.5F, 7, 4, 10);
        hull.texOffs(258, 185).addBox(-2.5F, -15F, -27F, 5, 4, 8);
        hull.texOffs(476, 216).addBox(-3F, -16F, -27.5F, 6, 2, 5);

        // A living shoot on the prow
        hull.texOffs(496, 98).addBox(-1F, -24F, -26F, 2, 9, 2);
        hull.texOffs(162, 224).addBox(-5.5F, -22F, -26.5F, 5, 3, 3);
        hull.texOffs(384, 224).addBox(-6.5F, -24F, -26.25F, 3, 3, 2);
        hull.texOffs(178, 224).addBox(0.5F, -25F, -26.25F, 4, 3, 3);
        hull.texOffs(384, 224).addBox(2.5F, -27F, -26F, 3, 3, 2);

        PartDefinition ark = mesh.getRoot().addOrReplaceChild("ark", hull, PartPose.ZERO);
        ark.addOrReplaceChild("door", CubeListBuilder.create()
                .texOffs(190, 185).addBox(-8F, -17F, -1F, 16, 17, 1), PartPose.offset(0, 23, -25));

        for (int i = 0; i < 4; i++) {
            window(ark, 2 * i, 15, -19.5F + 10 * i, 0);
            window(ark, 2 * i + 1, -15, -10.5F + 10 * i, 3.1415927F);
        }
        return LayerDefinition.create(mesh, 512, 512);
    }

    private static void window(PartDefinition ark, int index, float x, float z, float yaw) {
        PartDefinition pane = ark.addOrReplaceChild("window_" + index, CubeListBuilder.create()
                .texOffs(484, 142).addBox(0F, 0F, 0F, 1, 10, 9), PartPose.offsetAndRotation(x, -12, z, 0, yaw, 0));
        pane.addOrReplaceChild("walks_" + index, CubeListBuilder.create()
                .texOffs(110, 185).addBox(0F, 0F, 0F, 1, 10, 9), PartPose.offset(0.05F, 0, 0));
        pane.addOrReplaceChild("stands_" + index, CubeListBuilder.create()
                .texOffs(130, 185).addBox(0F, 0F, 0F, 1, 10, 9), PartPose.offset(0.05F, 0, 0));
        pane.addOrReplaceChild("crawls_" + index, CubeListBuilder.create()
                .texOffs(150, 185).addBox(0F, 0F, 0F, 1, 10, 9), PartPose.offset(0.05F, 0, 0));
        pane.addOrReplaceChild("flies_" + index, CubeListBuilder.create()
                .texOffs(170, 185).addBox(0F, 0F, 0F, 1, 10, 9), PartPose.offset(0.05F, 0, 0));
    }
}
