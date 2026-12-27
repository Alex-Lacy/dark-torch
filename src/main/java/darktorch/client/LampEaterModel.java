package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LampEaterModel extends EntityModel<LivingEntityRenderState> {
    public LampEaterModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(100, 210).addBox(-10F, -9F, -15F, 20F, 18F, 25F)
                .texOffs(68, 150).addBox(-12F, -11F, -15.5F, 24F, 21F, 11F)
                .texOffs(0, 205).addBox(-7F, -13F, -14F, 14F, 4F, 8F),
                PartPose.offset(0F, -16F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(138, 150).addBox(-8F, -7F, -11F, 16F, 14F, 12F)
                .texOffs(190, 183).addBox(-6F, -9F, -10F, 12F, 4F, 9F),
                PartPose.offset(0F, 0F, -15F));
        body.addOrReplaceChild("abdomen", CubeListBuilder.create()
                .texOffs(0, 150).addBox(-8F, -7F, -1F, 16F, 15F, 18F)
                .texOffs(0, 183).addBox(-9F, -8F, 0F, 18F, 17F, 5F)
                .texOffs(46, 183).addBox(-6F, -5F, 16F, 12F, 12F, 9F)
                .texOffs(148, 183).addBox(-4F, -4F, 24F, 8F, 9F, 5F),
                PartPose.offset(0F, -0.25F, 9F));
        PartDefinition tongue = head.addOrReplaceChild("tongue", CubeListBuilder.create()
                .texOffs(62, 205).addBox(-1F, -0.25F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(0F, 4F, -10F, -0.314159F, 0F, 0F));
        PartDefinition coil1 = tongue.addOrReplaceChild("coil1", CubeListBuilder.create()
                .texOffs(62, 205).addBox(-1F, -0.25F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(0.12F, 5F, 0F, -0.942478F, 0F, 0F));
        PartDefinition coil2 = coil1.addOrReplaceChild("coil2", CubeListBuilder.create()
                .texOffs(62, 205).addBox(-1F, -0.25F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(-0.12F, 5F, 0F, -0.942478F, 0F, 0F));
        PartDefinition coil3 = coil2.addOrReplaceChild("coil3", CubeListBuilder.create()
                .texOffs(62, 205).addBox(-1F, -0.25F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(0.12F, 5F, 0F, -0.942478F, 0F, 0F));
        PartDefinition coil4 = coil3.addOrReplaceChild("coil4", CubeListBuilder.create()
                .texOffs(62, 205).addBox(-1F, -0.25F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(-0.12F, 5F, 0F, -0.942478F, 0F, 0F));
        coil4.addOrReplaceChild("coil5", CubeListBuilder.create()
                .texOffs(70, 205).addBox(-1F, -0.25F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(0.12F, 5F, 0F, -0.942478F, 0F, 0F));
        head.addOrReplaceChild("eye_left", CubeListBuilder.create()
                .texOffs(88, 183).addBox(-4F, -4F, -5F, 8F, 9F, 8F)
                .texOffs(44, 205).addBox(-2F, 4F, -4F, 4F, 5F, 5F),
                PartPose.offsetAndRotation(6F, -1F, -8F, 0F, -0.383972F, 0F));
        head.addOrReplaceChild("feeler_left", CubeListBuilder.create()
                .texOffs(194, 150).addBox(-4F, -23F, -1F, 9F, 23F, 2F)
                .texOffs(216, 150).addBox(-0.5F, -23.3F, -1.25F, 1F, 24F, 1F),
                PartPose.offsetAndRotation(4F, -7F, -6F, 0.610865F, 0F, 0.750492F));
        head.addOrReplaceChild("cheek_left", CubeListBuilder.create()
                .texOffs(120, 183).addBox(-4F, -2F, -3F, 8F, 10F, 6F),
                PartPose.offsetAndRotation(7F, 2F, -4F, -0.279253F, 0F, -0.523599F));
        body.addOrReplaceChild("lock_left", CubeListBuilder.create()
                .texOffs(120, 183).addBox(-4F, -2F, -3F, 8F, 10F, 6F),
                PartPose.offsetAndRotation(9F, 2F, -9F, 0.558505F, 0F, -0.471239F));
        body.addOrReplaceChild("bib_left", CubeListBuilder.create()
                .texOffs(120, 183).addBox(-4F, -2F, -4F, 8F, 10F, 6F),
                PartPose.offsetAndRotation(6F, 6F, -13F, 0.349066F, 0F, -0.349066F));
        PartDefinition leg_left0 = body.addOrReplaceChild("leg_left0", CubeListBuilder.create()
                .texOffs(174, 183).addBox(-2F, 0F, -2F, 4F, 10F, 4F),
                PartPose.offsetAndRotation(6F, 6F, -10F, -0.541052F, 0F, -0.418879F));
        leg_left0.addOrReplaceChild("foot_left0", CubeListBuilder.create()
                .texOffs(232, 183).addBox(-1F, 0F, -1F, 2F, 11F, 2F)
                .texOffs(78, 205).addBox(-1.5F, 10F, -1.2F, 3F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 0.872665F, 0F, 0.610865F));
        PartDefinition leg_left1 = body.addOrReplaceChild("leg_left1", CubeListBuilder.create()
                .texOffs(174, 183).addBox(-2F, 0F, -2F, 4F, 10F, 4F),
                PartPose.offsetAndRotation(6F, 6F, -2F, -0.034907F, 0F, -0.418879F));
        leg_left1.addOrReplaceChild("foot_left1", CubeListBuilder.create()
                .texOffs(232, 183).addBox(-1F, 0F, -1F, 2F, 11F, 2F)
                .texOffs(78, 205).addBox(-1.5F, 10F, -1.2F, 3F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 0.872665F, 0F, 0.610865F));
        PartDefinition leg_left2 = body.addOrReplaceChild("leg_left2", CubeListBuilder.create()
                .texOffs(174, 183).addBox(-2F, 0F, -2F, 4F, 10F, 4F),
                PartPose.offsetAndRotation(6F, 6F, 6F, 0.610865F, 0F, -0.418879F));
        leg_left2.addOrReplaceChild("foot_left2", CubeListBuilder.create()
                .texOffs(232, 183).addBox(-1F, 0F, -1F, 2F, 11F, 2F)
                .texOffs(78, 205).addBox(-1.5F, 10F, -1.2F, 3F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 0.872665F, 0F, 0.610865F));
        PartDefinition wing_left = body.addOrReplaceChild("wing_left", CubeListBuilder.create()
                .texOffs(0, 0).addBox(0F, -0.5F, -36F, 20F, 1F, 72F),
                PartPose.offsetAndRotation(9F, -6F, 0F, 0F, 0F, -0.349066F));
        wing_left.addOrReplaceChild("down_left0", CubeListBuilder.create()
                .texOffs(153, 0).addBox(0F, -1.5F, 10F, 20F, 3F, 31F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition fan_left = wing_left.addOrReplaceChild("fan_left", CubeListBuilder.create()
                .texOffs(40, 0).addBox(0F, -0.5F, -36F, 20F, 1F, 72F),
                PartPose.offsetAndRotation(20F, 0F, 0F, 0F, 0F, 0.174533F));
        fan_left.addOrReplaceChild("down_left1", CubeListBuilder.create()
                .texOffs(153, 34).addBox(0F, -1.5F, 10F, 20F, 3F, 31F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition silk_left = fan_left.addOrReplaceChild("silk_left", CubeListBuilder.create()
                .texOffs(0, 73).addBox(0F, -0.5F, -36F, 20F, 1F, 72F),
                PartPose.offsetAndRotation(20F, 0F, 0F, 0F, 0F, 0.244346F));
        silk_left.addOrReplaceChild("down_left2", CubeListBuilder.create()
                .texOffs(153, 73).addBox(0F, -1.5F, 10F, 20F, 3F, 31F),
                PartPose.offset(0F, 0F, 0F));
        silk_left.addOrReplaceChild("hem_left", CubeListBuilder.create()
                .texOffs(40, 73).addBox(0F, -0.5F, -36F, 20F, 1F, 72F),
                PartPose.offsetAndRotation(20F, 0F, 0F, 0F, 0F, 0.15708F));
        head.addOrReplaceChild("eye_right", CubeListBuilder.create()
                .texOffs(88, 183).addBox(-4F, -4F, -5F, 8F, 9F, 8F)
                .texOffs(44, 205).addBox(-2F, 4F, -4F, 4F, 5F, 5F),
                PartPose.offsetAndRotation(-6F, -1F, -8F, 0F, 0.383972F, 0F));
        head.addOrReplaceChild("feeler_right", CubeListBuilder.create()
                .texOffs(194, 150).mirror().addBox(-4F, -23F, -1F, 9F, 23F, 2F)
                .texOffs(216, 150).addBox(-0.5F, -23.3F, -1.25F, 1F, 24F, 1F),
                PartPose.offsetAndRotation(-4F, -7F, -6F, 0.610865F, 0F, -0.750492F));
        head.addOrReplaceChild("cheek_right", CubeListBuilder.create()
                .texOffs(120, 183).addBox(-4F, -2F, -3F, 8F, 10F, 6F),
                PartPose.offsetAndRotation(-7F, 2F, -4F, -0.279253F, 0F, 0.523599F));
        body.addOrReplaceChild("lock_right", CubeListBuilder.create()
                .texOffs(120, 183).addBox(-4F, -2F, -3F, 8F, 10F, 6F),
                PartPose.offsetAndRotation(-9F, 2F, -9F, 0.558505F, 0F, 0.471239F));
        body.addOrReplaceChild("bib_right", CubeListBuilder.create()
                .texOffs(120, 183).addBox(-4F, -2F, -4F, 8F, 10F, 6F),
                PartPose.offsetAndRotation(-6F, 6F, -13F, 0.349066F, 0F, 0.349066F));
        PartDefinition leg_right0 = body.addOrReplaceChild("leg_right0", CubeListBuilder.create()
                .texOffs(174, 183).addBox(-2F, 0F, -2F, 4F, 10F, 4F),
                PartPose.offsetAndRotation(-6F, 6F, -10F, -0.541052F, 0F, 0.418879F));
        leg_right0.addOrReplaceChild("foot_right0", CubeListBuilder.create()
                .texOffs(232, 183).addBox(-1F, 0F, -1F, 2F, 11F, 2F)
                .texOffs(78, 205).addBox(-1.5F, 10F, -1.2F, 3F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 0.872665F, 0F, -0.610865F));
        PartDefinition leg_right1 = body.addOrReplaceChild("leg_right1", CubeListBuilder.create()
                .texOffs(174, 183).addBox(-2F, 0F, -2F, 4F, 10F, 4F),
                PartPose.offsetAndRotation(-6F, 6F, -2F, -0.034907F, 0F, 0.418879F));
        leg_right1.addOrReplaceChild("foot_right1", CubeListBuilder.create()
                .texOffs(232, 183).addBox(-1F, 0F, -1F, 2F, 11F, 2F)
                .texOffs(78, 205).addBox(-1.5F, 10F, -1.2F, 3F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 0.872665F, 0F, -0.610865F));
        PartDefinition leg_right2 = body.addOrReplaceChild("leg_right2", CubeListBuilder.create()
                .texOffs(174, 183).addBox(-2F, 0F, -2F, 4F, 10F, 4F),
                PartPose.offsetAndRotation(-6F, 6F, 6F, 0.610865F, 0F, 0.418879F));
        leg_right2.addOrReplaceChild("foot_right2", CubeListBuilder.create()
                .texOffs(232, 183).addBox(-1F, 0F, -1F, 2F, 11F, 2F)
                .texOffs(78, 205).addBox(-1.5F, 10F, -1.2F, 3F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 0.872665F, 0F, -0.610865F));
        PartDefinition wing_right = body.addOrReplaceChild("wing_right", CubeListBuilder.create()
                .texOffs(0, 0).mirror().addBox(-20F, -0.5F, -36F, 20F, 1F, 72F),
                PartPose.offsetAndRotation(-9F, -6F, 0F, 0F, 0F, 0.349066F));
        wing_right.addOrReplaceChild("down_right0", CubeListBuilder.create()
                .texOffs(153, 0).mirror().addBox(-20F, -1.5F, 10F, 20F, 3F, 31F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition fan_right = wing_right.addOrReplaceChild("fan_right", CubeListBuilder.create()
                .texOffs(40, 0).mirror().addBox(-20F, -0.5F, -36F, 20F, 1F, 72F),
                PartPose.offsetAndRotation(-20F, 0F, 0F, 0F, 0F, -0.174533F));
        fan_right.addOrReplaceChild("down_right1", CubeListBuilder.create()
                .texOffs(153, 34).mirror().addBox(-20F, -1.5F, 10F, 20F, 3F, 31F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition silk_right = fan_right.addOrReplaceChild("silk_right", CubeListBuilder.create()
                .texOffs(0, 73).mirror().addBox(-20F, -0.5F, -36F, 20F, 1F, 72F),
                PartPose.offsetAndRotation(-20F, 0F, 0F, 0F, 0F, -0.244346F));
        silk_right.addOrReplaceChild("down_right2", CubeListBuilder.create()
                .texOffs(153, 73).mirror().addBox(-20F, -1.5F, 10F, 20F, 3F, 31F),
                PartPose.offset(0F, 0F, 0F));
        silk_right.addOrReplaceChild("hem_right", CubeListBuilder.create()
                .texOffs(40, 73).mirror().addBox(-20F, -0.5F, -36F, 20F, 1F, 72F),
                PartPose.offsetAndRotation(-20F, 0F, 0F, 0F, 0F, -0.15708F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
