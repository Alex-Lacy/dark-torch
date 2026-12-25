package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HornKeeperModel extends EntityModel<LivingEntityRenderState> {
    public HornKeeperModel(ModelPart root) {
        super(root);
        root.getChild("body").getChild("tusks").visible = false;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(262, 0).addBox(-11.5F, -12.5F, -11F, 23F, 23F, 24F)
            .texOffs(358, 0).addBox(-9F, -11.5F, -33F, 18F, 17F, 28F)
            .texOffs(148, 0).addBox(-13.5F, -15.5F, -56.5F, 27F, 27F, 29F),
            PartPose.offsetAndRotation(0F, -24F, 24F, 0F, 0F, 0F));

        body.addOrReplaceChild("withers", CubeListBuilder.create()
            .texOffs(34, 63).addBox(-8.5F, -5F, -14.5F, 17F, 10F, 29F),
            PartPose.offsetAndRotation(0F, -12F, -39F, -0.20944F, 0F, 0F));

        body.addOrReplaceChild("neck", CubeListBuilder.create()
            .texOffs(42, 0).addBox(-9.5F, -19.5F, -16.5F, 19F, 27F, 33F),
            PartPose.offsetAndRotation(0F, -7F, -51F, 0.62832F, 0F, 0F));

        body.addOrReplaceChild("throat", CubeListBuilder.create()
            .texOffs(36, 105).addBox(-5F, -10F, -4.5F, 10F, 20F, 9F),
            PartPose.offsetAndRotation(0F, -5F, -59F, 0.55851F, 0F, 0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(180, 63).addBox(-10F, -9F, -11F, 20F, 18F, 16F)
            .texOffs(232, 105).addBox(-6.5F, 1F, -21.5F, 13F, 10F, 13F)
            .texOffs(228, 137).addBox(-7F, 2.5F, -23.5F, 14F, 7F, 5F)
            .texOffs(410, 105).addBox(-5.5F, 7.5F, -20.5F, 11F, 5F, 15F)
            .texOffs(124, 137).addBox(-2.5F, -10F, -14F, 5F, 14F, 4F)
            .texOffs(320, 137).addBox(4.3F, -3.3F, -12.5F, 6F, 4F, 3F)
            .texOffs(320, 137).addBox(-10.3F, -3.3F, -12.5F, 6F, 4F, 3F),
            PartPose.offsetAndRotation(0F, -16F, -64F, 0F, 0F, 0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(76, 105).addBox(-3F, -1.5F, -3F, 6F, 23F, 6F),
            PartPose.offsetAndRotation(0F, -6F, 11F, 0.89012F, 0F, 0F));

        tail.addOrReplaceChild("brush", CubeListBuilder.create()
            .texOffs(446, 63).addBox(-4.5F, -2.5F, -4.5F, 9F, 21F, 9F),
            PartPose.offsetAndRotation(0F, 20F, 0F, -0.48869F, 0F, 0F));

        PartDefinition gate = body.addOrReplaceChild("gate", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0F, -22F, -63F, 0F, 0F, 0F));

        PartDefinition crown = gate.addOrReplaceChild("crown", CubeListBuilder.create(), PartPose.ZERO);

        PartDefinition tusks = body.addOrReplaceChild("tusks", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0F, 0F, -25F, 0F, 0F, 0F));

        head.addOrReplaceChild("ear_left", CubeListBuilder.create()
            .texOffs(374, 105).addBox(-2.5F, -14F, -2.5F, 5F, 16F, 5F),
            PartPose.offsetAndRotation(9F, -4F, 1F, -0.50615F, 0F, 0.97738F));

        head.addOrReplaceChild("brow_left", CubeListBuilder.create()
            .texOffs(268, 137).addBox(-5.5F, -2.5F, -3F, 11F, 5F, 6F),
            PartPose.offsetAndRotation(7F, -6F, -11.3F, 0F, 0F, -0.29671F));

        head.addOrReplaceChild("cheek_left", CubeListBuilder.create()
            .texOffs(170, 105).addBox(-2F, -4.5F, -5F, 4F, 15F, 10F),
            PartPose.offsetAndRotation(9F, 3F, -6F, -0.31416F, 0F, 0.20944F));

        body.addOrReplaceChild("mantle_left0", CubeListBuilder.create()
            .texOffs(254, 63).addBox(-3F, -11.5F, -5.5F, 6F, 23F, 11F),
            PartPose.offsetAndRotation(13F, -7F, -49F, 0.66323F, 0F, -0.20944F));

        body.addOrReplaceChild("mantle_left1", CubeListBuilder.create()
            .texOffs(360, 63).addBox(-3F, -10.5F, -5.5F, 6F, 21F, 11F),
            PartPose.offsetAndRotation(12F, -4F, -41F, 0.66323F, 0F, -0.20944F));

        body.addOrReplaceChild("mantle_left2", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-3F, -9.5F, -5.5F, 6F, 19F, 11F),
            PartPose.offsetAndRotation(11F, -1F, -33F, 0.66323F, 0F, -0.20944F));

        PartDefinition fore_left = body.addOrReplaceChild("fore_left", CubeListBuilder.create()
            .texOffs(128, 63).addBox(-5.5F, -7F, -7F, 11F, 24F, 14F)
            .texOffs(286, 105).addBox(-4F, 11.5F, -5F, 8F, 13F, 10F),
            PartPose.offsetAndRotation(11F, 0F, -46F, 0.4297F, 0F, 0F));

        PartDefinition shin_fore_left = fore_left.addOrReplaceChild("shin_fore_left", CubeListBuilder.create()
            .texOffs(82, 137).addBox(-4.5F, -3F, -5.5F, 9F, 8F, 11F)
            .texOffs(142, 105).addBox(-3F, 3.5F, -3.5F, 6F, 19F, 7F),
            PartPose.offsetAndRotation(0F, 22F, 0F, -0.8594F, 0F, 0F));

        shin_fore_left.addOrReplaceChild("hoof_fore_left", CubeListBuilder.create()
            .texOffs(324, 105).addBox(-5F, 0F, -9F, 10F, 8F, 14F)
            .texOffs(192, 137).addBox(-4F, -2F, -4.5F, 8F, 4F, 9F),
            PartPose.offsetAndRotation(0F, 22F, 0F, 0.4297F, 0F, 0F));

        PartDefinition hind_left = body.addOrReplaceChild("hind_left", CubeListBuilder.create()
            .texOffs(452, 0).addBox(-6F, -7F, -8.5F, 12F, 24F, 17F)
            .texOffs(286, 105).addBox(-4F, 11.5F, -5F, 8F, 13F, 10F),
            PartPose.offsetAndRotation(10F, 0F, 0F, -0.4297F, 0F, 0F));

        PartDefinition shin_hind_left = hind_left.addOrReplaceChild("shin_hind_left", CubeListBuilder.create()
            .texOffs(82, 137).addBox(-4.5F, -3F, -5.5F, 9F, 8F, 11F)
            .texOffs(142, 105).addBox(-3F, 3.5F, -3.5F, 6F, 19F, 7F),
            PartPose.offsetAndRotation(0F, 22F, 0F, 0.8594F, 0F, 0F));

        shin_hind_left.addOrReplaceChild("hoof_hind_left", CubeListBuilder.create()
            .texOffs(324, 105).addBox(-5F, 0F, -9F, 10F, 8F, 14F)
            .texOffs(192, 137).addBox(-4F, -2F, -4.5F, 8F, 4F, 9F),
            PartPose.offsetAndRotation(0F, 22F, 0F, -0.4297F, 0F, 0F));

        PartDefinition hinge_left = crown.addOrReplaceChild("hinge_left", CubeListBuilder.create(),
            PartPose.offsetAndRotation(11.51F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition leaf_left = hinge_left.addOrReplaceChild("leaf_left", CubeListBuilder.create()
            .texOffs(396, 63).addBox(-5.5F, -18F, -6.5F, 11F, 19F, 13F)
            .texOffs(0, 137).addBox(-6.5F, -6.5F, -7.5F, 13F, 5F, 15F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.41888F));

        leaf_left.addOrReplaceChild("arc_left1", CubeListBuilder.create()
            .texOffs(290, 63).addBox(-5F, -22F, -5.5F, 10F, 23F, 11F),
            PartPose.offsetAndRotation(0F, -17F, 0F, 0F, 0F, -0.27925F));

        leaf_left.addOrReplaceChild("arc_left2", CubeListBuilder.create()
            .texOffs(102, 105).addBox(-4.5F, -17F, -5F, 9F, 18F, 10F)
            .texOffs(144, 137).addBox(-5.5F, -6.5F, -6F, 11F, 5F, 12F),
            PartPose.offsetAndRotation(-5.78838F, -37.1865F, 0F, 0F, 0F, -0.54105F));

        leaf_left.addOrReplaceChild("arc_left3", CubeListBuilder.create()
            .texOffs(200, 105).addBox(-3.5F, -15F, -4F, 7F, 16F, 8F),
            PartPose.offsetAndRotation(-14.02899F, -50.90117F, 0F, 0F, 0F, -0.8203F));

        leaf_left.addOrReplaceChild("arc_left4", CubeListBuilder.create()
            .texOffs(58, 137).addBox(-2.5F, -13F, -3F, 5F, 14F, 6F),
            PartPose.offsetAndRotation(-24.26795F, -60.44915F, 0F, 0F, 0F, -1.09956F));

        leaf_left.addOrReplaceChild("arc_left5", CubeListBuilder.create()
            .texOffs(304, 137).addBox(-1.5F, -7F, -2F, 3F, 7F, 4F),
            PartPose.offsetAndRotation(-34.96002F, -65.89704F, 0F, 0F, 0F, -1.309F));

        tusks.addOrReplaceChild("ivory_left0", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-5F, -50.5F, -5F, 10F, 51F, 10F),
            PartPose.offsetAndRotation(-26F, 18F, 6F, 0F, 0F, 0.57596F));

        tusks.addOrReplaceChild("ivory_left1", CubeListBuilder.create()
            .texOffs(0, 63).addBox(-4F, -31.5F, -4F, 8F, 32F, 8F),
            PartPose.offsetAndRotation(1.23195F, -23.93353F, 6F, 0F, 0F, 0.89012F));

        tusks.addOrReplaceChild("ivory_left2", CubeListBuilder.create()
            .texOffs(334, 63).addBox(-3F, -27.5F, -3F, 6F, 28F, 6F),
            PartPose.offsetAndRotation(25.32348F, -43.44246F, 6F, 0F, 0F, 0.34907F));

        tusks.addOrReplaceChild("ivory_left3", CubeListBuilder.create()
            .texOffs(396, 105).addBox(-1.5F, -17.5F, -1.5F, 3F, 18F, 3F),
            PartPose.offsetAndRotation(34.55802F, -68.81416F, 6F, 0F, 0F, 0.2618F));

        head.addOrReplaceChild("ear_right", CubeListBuilder.create()
            .texOffs(374, 105).addBox(-2.5F, -14F, -2.5F, 5F, 16F, 5F),
            PartPose.offsetAndRotation(-9F, -4F, 1F, -0.50615F, 0F, -0.97738F));

        head.addOrReplaceChild("brow_right", CubeListBuilder.create()
            .texOffs(268, 137).addBox(-5.5F, -2.5F, -3F, 11F, 5F, 6F),
            PartPose.offsetAndRotation(-7F, -6F, -11.3F, 0F, 0F, 0.29671F));

        head.addOrReplaceChild("cheek_right", CubeListBuilder.create()
            .texOffs(170, 105).addBox(-2F, -4.5F, -5F, 4F, 15F, 10F),
            PartPose.offsetAndRotation(-9F, 3F, -6F, -0.31416F, 0F, -0.20944F));

        body.addOrReplaceChild("mantle_right0", CubeListBuilder.create()
            .texOffs(254, 63).addBox(-3F, -11.5F, -5.5F, 6F, 23F, 11F),
            PartPose.offsetAndRotation(-13F, -7F, -49F, 0.66323F, 0F, 0.20944F));

        body.addOrReplaceChild("mantle_right1", CubeListBuilder.create()
            .texOffs(360, 63).addBox(-3F, -10.5F, -5.5F, 6F, 21F, 11F),
            PartPose.offsetAndRotation(-12F, -4F, -41F, 0.66323F, 0F, 0.20944F));

        body.addOrReplaceChild("mantle_right2", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-3F, -9.5F, -5.5F, 6F, 19F, 11F),
            PartPose.offsetAndRotation(-11F, -1F, -33F, 0.66323F, 0F, 0.20944F));

        PartDefinition fore_right = body.addOrReplaceChild("fore_right", CubeListBuilder.create()
            .texOffs(128, 63).addBox(-5.5F, -7F, -7F, 11F, 24F, 14F)
            .texOffs(286, 105).addBox(-4F, 11.5F, -5F, 8F, 13F, 10F),
            PartPose.offsetAndRotation(-11F, 0F, -46F, 0.4297F, 0F, 0F));

        PartDefinition shin_fore_right = fore_right.addOrReplaceChild("shin_fore_right", CubeListBuilder.create()
            .texOffs(82, 137).addBox(-4.5F, -3F, -5.5F, 9F, 8F, 11F)
            .texOffs(142, 105).addBox(-3F, 3.5F, -3.5F, 6F, 19F, 7F),
            PartPose.offsetAndRotation(0F, 22F, 0F, -0.8594F, 0F, 0F));

        shin_fore_right.addOrReplaceChild("hoof_fore_right", CubeListBuilder.create()
            .texOffs(324, 105).addBox(-5F, 0F, -9F, 10F, 8F, 14F)
            .texOffs(192, 137).addBox(-4F, -2F, -4.5F, 8F, 4F, 9F),
            PartPose.offsetAndRotation(0F, 22F, 0F, 0.4297F, 0F, 0F));

        PartDefinition hind_right = body.addOrReplaceChild("hind_right", CubeListBuilder.create()
            .texOffs(452, 0).addBox(-6F, -7F, -8.5F, 12F, 24F, 17F)
            .texOffs(286, 105).addBox(-4F, 11.5F, -5F, 8F, 13F, 10F),
            PartPose.offsetAndRotation(-10F, 0F, 0F, -0.4297F, 0F, 0F));

        PartDefinition shin_hind_right = hind_right.addOrReplaceChild("shin_hind_right", CubeListBuilder.create()
            .texOffs(82, 137).addBox(-4.5F, -3F, -5.5F, 9F, 8F, 11F)
            .texOffs(142, 105).addBox(-3F, 3.5F, -3.5F, 6F, 19F, 7F),
            PartPose.offsetAndRotation(0F, 22F, 0F, 0.8594F, 0F, 0F));

        shin_hind_right.addOrReplaceChild("hoof_hind_right", CubeListBuilder.create()
            .texOffs(324, 105).addBox(-5F, 0F, -9F, 10F, 8F, 14F)
            .texOffs(192, 137).addBox(-4F, -2F, -4.5F, 8F, 4F, 9F),
            PartPose.offsetAndRotation(0F, 22F, 0F, -0.4297F, 0F, 0F));

        PartDefinition hinge_right = crown.addOrReplaceChild("hinge_right", CubeListBuilder.create(),
            PartPose.offsetAndRotation(-11.51F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition leaf_right = hinge_right.addOrReplaceChild("leaf_right", CubeListBuilder.create()
            .texOffs(396, 63).addBox(-5.5F, -18F, -6.5F, 11F, 19F, 13F)
            .texOffs(0, 137).addBox(-6.5F, -6.5F, -7.5F, 13F, 5F, 15F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.41888F));

        leaf_right.addOrReplaceChild("arc_right1", CubeListBuilder.create()
            .texOffs(290, 63).addBox(-5F, -22F, -5.5F, 10F, 23F, 11F),
            PartPose.offsetAndRotation(0F, -17F, 0F, 0F, 0F, 0.27925F));

        leaf_right.addOrReplaceChild("arc_right2", CubeListBuilder.create()
            .texOffs(102, 105).addBox(-4.5F, -17F, -5F, 9F, 18F, 10F)
            .texOffs(144, 137).addBox(-5.5F, -6.5F, -6F, 11F, 5F, 12F),
            PartPose.offsetAndRotation(5.78838F, -37.1865F, 0F, 0F, 0F, 0.54105F));

        leaf_right.addOrReplaceChild("arc_right3", CubeListBuilder.create()
            .texOffs(200, 105).addBox(-3.5F, -15F, -4F, 7F, 16F, 8F),
            PartPose.offsetAndRotation(14.02899F, -50.90117F, 0F, 0F, 0F, 0.8203F));

        leaf_right.addOrReplaceChild("arc_right4", CubeListBuilder.create()
            .texOffs(58, 137).addBox(-2.5F, -13F, -3F, 5F, 14F, 6F),
            PartPose.offsetAndRotation(24.26795F, -60.44915F, 0F, 0F, 0F, 1.09956F));

        leaf_right.addOrReplaceChild("arc_right5", CubeListBuilder.create()
            .texOffs(304, 137).addBox(-1.5F, -7F, -2F, 3F, 7F, 4F),
            PartPose.offsetAndRotation(34.96002F, -65.89704F, 0F, 0F, 0F, 1.309F));

        tusks.addOrReplaceChild("ivory_right0", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-5F, -50.5F, -5F, 10F, 51F, 10F),
            PartPose.offsetAndRotation(26F, 18F, -6F, 0F, 0F, -0.57596F));

        tusks.addOrReplaceChild("ivory_right1", CubeListBuilder.create()
            .texOffs(0, 63).addBox(-4F, -31.5F, -4F, 8F, 32F, 8F),
            PartPose.offsetAndRotation(-1.23195F, -23.93353F, -6F, 0F, 0F, -0.89012F));

        tusks.addOrReplaceChild("ivory_right2", CubeListBuilder.create()
            .texOffs(334, 63).addBox(-3F, -27.5F, -3F, 6F, 28F, 6F),
            PartPose.offsetAndRotation(-25.32348F, -43.44246F, -6F, 0F, 0F, -0.34907F));

        tusks.addOrReplaceChild("ivory_right3", CubeListBuilder.create()
            .texOffs(396, 105).addBox(-1.5F, -17.5F, -1.5F, 3F, 18F, 3F),
            PartPose.offsetAndRotation(-34.55802F, -68.81416F, -6F, 0F, 0F, -0.2618F));

        return LayerDefinition.create(mesh, 512, 512);
    }
}
