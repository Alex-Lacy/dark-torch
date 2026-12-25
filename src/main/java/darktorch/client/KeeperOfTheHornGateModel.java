// Written by tools/sculpt.py from tools/creatures/horn_gate_and_kine.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A lean beast of horn, whose own horns go up and meet: head on, it is a gate. */
public class KeeperOfTheHornGateModel extends EntityModel<LivingEntityRenderState> {
    public KeeperOfTheHornGateModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(58, 0).addBox(-5F, -7F, -14F, 10F, 13F, 13F)
                        .texOffs(0, 29).addBox(-3.5F, -4F, -2F, 7F, 8F, 10F)
                        .texOffs(34, 29).addBox(-4.5F, -6F, 7F, 9F, 10F, 8F)
                        .texOffs(0, 0).addBox(-1F, -8.5F, -13F, 2F, 2F, 27F)
                        .texOffs(76, 47).addBox(4.6F, -5.5F, -12.5F, 1F, 11F, 1F)
                        .texOffs(80, 47).addBox(-5.6F, -5.5F, -12.5F, 1F, 11F, 1F)
                        .texOffs(108, 47).addBox(4.6F, -5.5F, -9.5F, 1F, 10F, 1F)
                        .texOffs(112, 47).addBox(-5.6F, -5.5F, -9.5F, 1F, 10F, 1F)
                        .texOffs(116, 47).addBox(4.6F, -5.5F, -6.5F, 1F, 9F, 1F)
                        .texOffs(120, 47).addBox(-5.6F, -5.5F, -6.5F, 1F, 9F, 1F)
                        .texOffs(124, 47).addBox(4.6F, -5.5F, -3.5F, 1F, 8F, 1F)
                        .texOffs(110, 62).addBox(-5.6F, -5.5F, -3.5F, 1F, 8F, 1F)
                        .texOffs(22, 62).addBox(-2F, 5F, -13F, 4F, 2F, 8F),
                PartPose.offset(0F, -1F, 0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 47).addBox(-0.5F, 0F, -0.5F, 1F, 14F, 1F),
                PartPose.offsetAndRotation(0F, -4F, 14F, 0.34907F, 0F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(104, 0).addBox(-2.5F, -13F, -3F, 5F, 15F, 6F)
                        .texOffs(4, 47).addBox(-3.5F, -4F, -3.5F, 7F, 7F, 7F),
                PartPose.offsetAndRotation(0F, -4F, -12F, 0.41888F, 0F, 0F));
        neck.addOrReplaceChild("throat",
                CubeListBuilder.create()
                        .texOffs(84, 47).addBox(-1.5F, -11F, -0.4F, 3F, 11F, 1F),
                PartPose.offset(0F, 0F, -3F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(32, 47).addBox(-3F, -4F, -4F, 6F, 6F, 8F)
                        .texOffs(0, 62).addBox(-2F, -2F, -10F, 4F, 4F, 7F)
                        .texOffs(0, 82).addBox(-1.5F, -2.6F, -9F, 3F, 1F, 6F),
                PartPose.offsetAndRotation(0F, -12F, 0F, -0.10472F, 0F, 0F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(50, 89).addBox(0F, -0.5F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(3F, -2F, 2F, 0F, -0.34907F, -0.27925F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(62, 89).addBox(-4F, -0.5F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(-3F, -2F, 2F, 0F, 0.34907F, 0.27925F));
        PartDefinition leafLeft = head.addOrReplaceChild("leaf_left",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(2.4F, -4F, 0F, -0.31416F, 0F, 0F));
        leafLeft.addOrReplaceChild("horn_0_left",
                CubeListBuilder.create()
                        .texOffs(46, 62).addBox(-2F, -5.55948F, -2F, 4F, 6F, 4F),
                PartPose.offsetAndRotation(0F, -0F, 0F, 0F, 0F, 0.81923F));
        leafLeft.addOrReplaceChild("horn_1_left",
                CubeListBuilder.create()
                        .texOffs(62, 62).addBox(-2F, -5.25442F, -2F, 4F, 6F, 4F),
                PartPose.offsetAndRotation(3.69654F, -3.45455F, 0F, 0F, 0F, 0.75744F));
        leafLeft.addOrReplaceChild("horn_2_left",
                CubeListBuilder.create()
                        .texOffs(0, 73).addBox(-2F, -4.73902F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(6.96314F, -6.90909F, 0F, 0F, 0F, 0.61817F));
        leafLeft.addOrReplaceChild("horn_3_left",
                CubeListBuilder.create()
                        .texOffs(114, 62).addBox(-1.5F, -4.19788F, -1.5F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(9.41984F, -10.3636F, 0F, 0F, 0F, 0.3648F));
        leafLeft.addOrReplaceChild("horn_4_left",
                CubeListBuilder.create()
                        .texOffs(18, 82).addBox(-1.5F, -3.95574F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(10.7391F, -13.8182F, 0F, 0F, 0F, -0.026256F));
        leafLeft.addOrReplaceChild("horn_5_left",
                CubeListBuilder.create()
                        .texOffs(32, 73).addBox(-1.5F, -4.02789F, -1.5F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(10.6484F, -17.2727F, 0F, 0F, 0F, -0.20427F));
        leafLeft.addOrReplaceChild("horn_6_left",
                CubeListBuilder.create()
                        .texOffs(44, 73).addBox(-1.5F, -4.15906F, -1.5F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(9.93274F, -20.7273F, 0F, 0F, 0F, -0.33592F));
        leafLeft.addOrReplaceChild("horn_7_left",
                CubeListBuilder.create()
                        .texOffs(30, 82).addBox(-1F, -4.37855F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(8.72658F, -24.1818F, 0F, 0F, 0F, -0.47196F));
        leafLeft.addOrReplaceChild("horn_8_left",
                CubeListBuilder.create()
                        .texOffs(38, 82).addBox(-1F, -4.6932F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(6.96326F, -27.6364F, 0F, 0F, 0F, -0.60263F));
        leafLeft.addOrReplaceChild("horn_9_left",
                CubeListBuilder.create()
                        .texOffs(56, 73).addBox(-1F, -5.10143F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(4.58649F, -31.0909F, 0F, 0F, 0F, -0.72159F));
        leafLeft.addOrReplaceChild("horn_10_left",
                CubeListBuilder.create()
                        .texOffs(64, 73).addBox(-1F, -5.59636F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(1.54687F, -34.5455F, 0F, 0F, 0F, -0.82597F));
        PartDefinition leafRight = head.addOrReplaceChild("leaf_right",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-2.4F, -4F, 0F, -0.31416F, 0F, 0F));
        leafRight.addOrReplaceChild("horn_0_right",
                CubeListBuilder.create()
                        .texOffs(78, 62).addBox(-2F, -5.55948F, -2F, 4F, 6F, 4F),
                PartPose.offsetAndRotation(-0F, -0F, 0F, 0F, 0F, -0.81923F));
        leafRight.addOrReplaceChild("horn_1_right",
                CubeListBuilder.create()
                        .texOffs(94, 62).addBox(-2F, -5.25442F, -2F, 4F, 6F, 4F),
                PartPose.offsetAndRotation(-3.69654F, -3.45455F, 0F, 0F, 0F, -0.75744F));
        leafRight.addOrReplaceChild("horn_2_right",
                CubeListBuilder.create()
                        .texOffs(16, 73).addBox(-2F, -4.73902F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(-6.96314F, -6.90909F, 0F, 0F, 0F, -0.61817F));
        leafRight.addOrReplaceChild("horn_3_right",
                CubeListBuilder.create()
                        .texOffs(72, 73).addBox(-1.5F, -4.19788F, -1.5F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(-9.41984F, -10.3636F, 0F, 0F, 0F, -0.3648F));
        leafRight.addOrReplaceChild("horn_4_right",
                CubeListBuilder.create()
                        .texOffs(46, 82).addBox(-1.5F, -3.95574F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-10.7391F, -13.8182F, 0F, 0F, 0F, 0.026256F));
        leafRight.addOrReplaceChild("horn_5_right",
                CubeListBuilder.create()
                        .texOffs(84, 73).addBox(-1.5F, -4.02789F, -1.5F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(-10.6484F, -17.2727F, 0F, 0F, 0F, 0.20427F));
        leafRight.addOrReplaceChild("horn_6_right",
                CubeListBuilder.create()
                        .texOffs(96, 73).addBox(-1.5F, -4.15906F, -1.5F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(-9.93274F, -20.7273F, 0F, 0F, 0F, 0.33592F));
        leafRight.addOrReplaceChild("horn_7_right",
                CubeListBuilder.create()
                        .texOffs(58, 82).addBox(-1F, -4.37855F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(-8.72658F, -24.1818F, 0F, 0F, 0F, 0.47196F));
        leafRight.addOrReplaceChild("horn_8_right",
                CubeListBuilder.create()
                        .texOffs(66, 82).addBox(-1F, -4.6932F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(-6.96326F, -27.6364F, 0F, 0F, 0F, 0.60263F));
        leafRight.addOrReplaceChild("horn_9_right",
                CubeListBuilder.create()
                        .texOffs(108, 73).addBox(-1F, -5.10143F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(-4.58649F, -31.0909F, 0F, 0F, 0F, 0.72159F));
        leafRight.addOrReplaceChild("horn_10_right",
                CubeListBuilder.create()
                        .texOffs(116, 73).addBox(-1F, -5.59636F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(-1.54687F, -34.5455F, 0F, 0F, 0F, 0.82597F));
        PartDefinition frontLegLeft = body.addOrReplaceChild("front_leg_left",
                CubeListBuilder.create()
                        .texOffs(100, 29).addBox(-1.5F, -3F, -2F, 3F, 13F, 4F),
                PartPose.offset(3.4F, 3F, -10F));
        PartDefinition frontLegRight = body.addOrReplaceChild("front_leg_right",
                CubeListBuilder.create()
                        .texOffs(114, 29).addBox(-1.5F, -3F, -2F, 3F, 13F, 4F),
                PartPose.offset(-3.4F, 3F, -10F));
        frontLegLeft.addOrReplaceChild("front_shin_left",
                CubeListBuilder.create()
                        .texOffs(26, 89).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F)
                        .texOffs(92, 47).addBox(-1F, 1F, -1F, 2F, 10F, 2F)
                        .texOffs(74, 82).addBox(-1.5F, 10.5F, -2F, 3F, 2F, 4F),
                PartPose.offset(0F, 9.5F, 0F));
        frontLegRight.addOrReplaceChild("front_shin_right",
                CubeListBuilder.create()
                        .texOffs(38, 89).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F)
                        .texOffs(100, 47).addBox(-1F, 1F, -1F, 2F, 10F, 2F)
                        .texOffs(88, 82).addBox(-1.5F, 10.5F, -2F, 3F, 2F, 4F),
                PartPose.offset(0F, 9.5F, 0F));
        PartDefinition hindLegLeft = body.addOrReplaceChild("hind_leg_left",
                CubeListBuilder.create()
                        .texOffs(68, 29).addBox(-1.5F, -4F, -2.5F, 3F, 13F, 5F),
                PartPose.offsetAndRotation(3.2F, 2F, 11F, -0.27925F, 0F, 0F));
        PartDefinition hindLegRight = body.addOrReplaceChild("hind_leg_right",
                CubeListBuilder.create()
                        .texOffs(84, 29).addBox(-1.5F, -4F, -2.5F, 3F, 13F, 5F),
                PartPose.offsetAndRotation(-3.2F, 2F, 11F, -0.27925F, 0F, 0F));
        hindLegLeft.addOrReplaceChild("hind_shin_left",
                CubeListBuilder.create()
                        .texOffs(102, 82).addBox(-1.5F, -1F, -1.5F, 3F, 3F, 3F)
                        .texOffs(60, 47).addBox(-1F, 1F, -1F, 2F, 11F, 2F)
                        .texOffs(114, 82).addBox(-1.5F, 11.3F, -2F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 9F, 1F, 0.27925F, 0F, 0F));
        hindLegRight.addOrReplaceChild("hind_shin_right",
                CubeListBuilder.create()
                        .texOffs(0, 89).addBox(-1.5F, -1F, -1.5F, 3F, 3F, 3F)
                        .texOffs(68, 47).addBox(-1F, 1F, -1F, 2F, 11F, 2F)
                        .texOffs(12, 89).addBox(-1.5F, 11.3F, -2F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 9F, 1F, 0.27925F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
