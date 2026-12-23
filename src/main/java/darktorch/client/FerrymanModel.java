package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** The Ferryman in his boat. The boxes come from tools/draw_ferryman.py, which also paints them: change them there. */
public class FerrymanModel extends EntityModel<LivingEntityRenderState> {
    public FerrymanModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition ferry = root.addOrReplaceChild("ferry", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition boat = ferry.addOrReplaceChild("boat", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        boat.addOrReplaceChild("hull", CubeListBuilder.create()
                .texOffs(0, 154).addBox(-11.0F, 1.0F, -27.0F, 22.0F, 2.0F, 46.0F)
                .texOffs(0, 105).addBox(-9.0F, 3.0F, -27.0F, 18.0F, 3.0F, 46.0F)
                .texOffs(8, 53).addBox(11.0F, -2.0F, -27.0F, 2.0F, 6.0F, 46.0F)
                .texOffs(104, 53).addBox(-13.0F, -2.0F, -27.0F, 2.0F, 6.0F, 46.0F)
                .texOffs(8, 0).addBox(12.0F, -7.0F, -28.0F, 2.0F, 5.0F, 48.0F)
                .texOffs(108, 0).addBox(-14.0F, -7.0F, -28.0F, 2.0F, 5.0F, 48.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        boat.addOrReplaceChild("prow", CubeListBuilder.create()
                .texOffs(136, 181).addBox(-9.0F, -1.0F, -7.0F, 18.0F, 6.0F, 7.0F)
                .texOffs(220, 149).addBox(-10.0F, -9.0F, -7.0F, 2.0F, 8.0F, 8.0F)
                .texOffs(156, 165).addBox(8.0F, -9.0F, -7.0F, 2.0F, 8.0F, 8.0F)
                .texOffs(176, 130).addBox(-6.0F, -10.0F, -12.0F, 12.0F, 13.0F, 5.0F), PartPose.offset(0.0F, 0.0F, -27.0F));
        PartDefinition stem = boat.addOrReplaceChild("stem", CubeListBuilder.create()
                .texOffs(208, 0).addBox(-2.0F, -20.0F, -2.0F, 4.0F, 24.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -36.8F, 0.22F, 0.0F, 0.0F));
        PartDefinition stemCurl = stem.addOrReplaceChild("stem_curl", CubeListBuilder.create()
                .texOffs(242, 49).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -19.0F, 0.0F, 0.75F, 0.0F, 0.0F));
        stemCurl.addOrReplaceChild("stem_tip", CubeListBuilder.create()
                .texOffs(246, 0).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.95F, 0.0F, 0.0F));
        boat.addOrReplaceChild("stern", CubeListBuilder.create()
                .texOffs(128, 105).addBox(-12.0F, -3.0F, 0.0F, 24.0F, 8.0F, 17.0F)
                .texOffs(208, 49).addBox(10.0F, -9.0F, 0.0F, 2.0F, 6.0F, 15.0F)
                .texOffs(200, 70).addBox(-12.0F, -9.0F, 0.0F, 2.0F, 6.0F, 15.0F)
                .texOffs(210, 131).addBox(-8.0F, -11.0F, 16.0F, 16.0F, 14.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 19.0F));
        boat.addOrReplaceChild("stern_post", CubeListBuilder.create()
                .texOffs(234, 70).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 14.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 36.5F, -0.3F, 0.0F, 0.0F));
        boat.addOrReplaceChild("bowl", CubeListBuilder.create()
                .texOffs(232, 191).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 3.0F, 6.0F)
                .texOffs(240, 160).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(6.0F, -3.0F, 24.0F, 0.0F, 0.35F, 0.0F));
        boat.addOrReplaceChild("rope", CubeListBuilder.create()
                .texOffs(186, 193).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(-6.0F, 1.0F, 12.0F, 0.0F, 0.3F, 0.0F));
        boat.addOrReplaceChild("lantern", CubeListBuilder.create()
                .texOffs(250, 15).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F)
                .texOffs(232, 200).addBox(-2.0F, 3.0F, -2.0F, 4.0F, 2.0F, 4.0F)
                .texOffs(222, 165).addBox(-3.0F, 5.0F, -3.0F, 6.0F, 7.0F, 6.0F)
                .texOffs(136, 176).addBox(-2.0F, 12.0F, -2.0F, 4.0F, 1.0F, 4.0F), PartPose.offset(0.0F, -34.0F, -49.3F));
        PartDefinition ferryman = ferry.addOrReplaceChild("ferryman", CubeListBuilder.create(), PartPose.offset(-3.0F, -3.0F, 29.0F));
        PartDefinition robe = ferryman.addOrReplaceChild("robe", CubeListBuilder.create()
                .texOffs(208, 28).addBox(-5.5F, -1.0F, -4.0F, 11.0F, 13.0F, 8.0F), PartPose.offset(0.0F, -19.0F, 0.0F));
        robe.addOrReplaceChild("hem", CubeListBuilder.create()
                .texOffs(210, 112).addBox(-6.5F, 0.0F, -5.0F, 13.0F, 9.0F, 10.0F), PartPose.offset(0.0F, 10.0F, 0.0F));
        robe.addOrReplaceChild("hem_front", CubeListBuilder.create()
                .texOffs(156, 149).addBox(-4.0F, 0.0F, -0.5F, 8.0F, 15.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 2.0F, -4.4F, -0.06F, 0.0F, 0.0F));
        robe.addOrReplaceChild("hem_back", CubeListBuilder.create()
                .texOffs(224, 0).addBox(-5.0F, 0.0F, -0.5F, 10.0F, 18.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 1.0F, 4.4F, 0.12F, 0.0F, 0.0F));
        PartDefinition torso = ferryman.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(210, 91).addBox(-5.0F, -13.0F, -3.5F, 10.0F, 14.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -18.0F, 0.0F, 0.32F, 0.0F, 0.0F));
        torso.addOrReplaceChild("sash", CubeListBuilder.create()
                .texOffs(0, 202).addBox(-5.5F, -1.5F, -4.0F, 11.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.12F));
        torso.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(176, 165).addBox(-7.0F, -1.5F, -4.5F, 14.0F, 6.0F, 9.0F), PartPose.offset(0.0F, -13.0F, 0.5F));
        torso.addOrReplaceChild("mantle_back", CubeListBuilder.create()
                .texOffs(196, 149).addBox(-5.5F, 0.0F, -0.5F, 11.0F, 15.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 4.8F, 0.1F, 0.0F, 0.0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(210, 191).addBox(-3.0F, -7.0F, -4.0F, 6.0F, 7.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -13.5F, -2.0F, -0.12F, 0.0F, 0.0F));
        PartDefinition hood = head.addOrReplaceChild("hood", CubeListBuilder.create()
                .texOffs(136, 194).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 2.0F, 10.0F)
                .texOffs(128, 130).addBox(-5.0F, -7.0F, -5.0F, 2.0F, 9.0F, 10.0F)
                .texOffs(152, 130).addBox(3.0F, -7.0F, -5.0F, 2.0F, 9.0F, 10.0F)
                .texOffs(240, 149).addBox(-3.0F, -7.0F, 3.0F, 6.0F, 9.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        hood.addOrReplaceChild("hood_brow", CubeListBuilder.create()
                .texOffs(190, 201).addBox(-4.0F, -1.0F, -1.5F, 8.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -8.5F, -5.0F, 0.3F, 0.0F, 0.0F));
        hood.addOrReplaceChild("hood_tail", CubeListBuilder.create()
                .texOffs(136, 166).addBox(-3.0F, -1.0F, -1.0F, 6.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -7.0F, 5.0F, 0.5F, 0.0F, 0.0F));
        PartDefinition beard = head.addOrReplaceChild("beard", CubeListBuilder.create()
                .texOffs(224, 19).addBox(-2.5F, 0.0F, -1.0F, 5.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -1.5F, -4.0F, -0.1F, 0.0F, 0.0F));
        beard.addOrReplaceChild("beard_tip", CubeListBuilder.create()
                .texOffs(246, 9).addBox(-1.5F, 0.0F, -0.5F, 3.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, 0.1F, 0.0F, 0.0F));
        PartDefinition leftArm = torso.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(176, 148).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 12.0F, 5.0F), PartPose.offset(6.0F, -11.5F, 0.0F));
        PartDefinition leftForearm = leftArm.addOrReplaceChild("left_forearm", CubeListBuilder.create()
                .texOffs(222, 178).addBox(-3.0F, -1.5F, -3.0F, 6.0F, 7.0F, 6.0F)
                .texOffs(238, 19).addBox(-1.5F, 5.5F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 9.5F, 0.0F));
        PartDefinition leftHand = leftForearm.addOrReplaceChild("left_hand", CubeListBuilder.create()
                .texOffs(242, 62).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 11.5F, 0.0F));
        leftHand.addOrReplaceChild("left_fingers", CubeListBuilder.create()
                .texOffs(246, 28).addBox(-1.5F, -0.5F, -1.0F, 3.0F, 4.0F, 1.0F), PartPose.offset(0.0F, 2.0F, -1.5F));
        PartDefinition rightArm = torso.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(136, 149).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 12.0F, 5.0F), PartPose.offset(-6.0F, -11.5F, 0.0F));
        PartDefinition rightForearm = rightArm.addOrReplaceChild("right_forearm", CubeListBuilder.create()
                .texOffs(186, 180).addBox(-3.0F, -1.5F, -3.0F, 6.0F, 7.0F, 6.0F)
                .texOffs(244, 88).addBox(-1.5F, 5.5F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 9.5F, 0.0F));
        PartDefinition rightHand = rightForearm.addOrReplaceChild("right_hand", CubeListBuilder.create()
                .texOffs(176, 201).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 11.5F, 0.0F));
        rightHand.addOrReplaceChild("right_fingers", CubeListBuilder.create()
                .texOffs(246, 33).addBox(-1.5F, -0.5F, -1.0F, 3.0F, 4.0F, 1.0F), PartPose.offset(0.0F, 2.0F, -1.5F));
        ferryman.addOrReplaceChild("pole", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -20.0F, -1.0F, 2.0F, 84.0F, 2.0F), PartPose.offset(-11.5F, -24.0F, -3.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
