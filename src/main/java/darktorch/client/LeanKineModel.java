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

/** A cow four blocks high that has eaten everything and is no fatter: hide hung wet on a rack of bones. */
public class LeanKineModel extends EntityModel<LivingEntityRenderState> {
    public LeanKineModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, -2F, 0F));
        PartDefinition fore = body.addOrReplaceChild("fore",
                CubeListBuilder.create()
                        .texOffs(78, 0).addBox(-3.5F, -4F, -2F, 7F, 10F, 10F)
                        .texOffs(0, 44).addBox(-4.5F, -5F, -4F, 9F, 11F, 5F)
                        .texOffs(0, 60).addBox(-1F, -7F, -3F, 2F, 3F, 11F)
                        .texOffs(118, 93).addBox(-1.5F, -7.7F, -2F, 3F, 2F, 1F)
                        .texOffs(16, 99).addBox(-1.5F, -7.7F, 1F, 3F, 2F, 1F)
                        .texOffs(24, 99).addBox(-1.5F, -7.7F, 4F, 3F, 2F, 1F)
                        .texOffs(32, 99).addBox(-1.5F, -7.7F, 7F, 3F, 2F, 1F)
                        .texOffs(84, 74).addBox(-4F, 5F, -1F, 8F, 7F, 1F)
                        .texOffs(122, 44).addBox(3.2F, -4F, 1.5F, 1F, 10F, 1F)
                        .texOffs(106, 60).addBox(-4.2F, -4F, 1.5F, 1F, 10F, 1F)
                        .texOffs(24, 74).addBox(3.2F, -3.6F, 4.5F, 1F, 9F, 1F)
                        .texOffs(28, 74).addBox(-4.2F, -3.6F, 4.5F, 1F, 9F, 1F)
                        .texOffs(48, 74).addBox(3.2F, -3.2F, 7.5F, 1F, 8F, 1F)
                        .texOffs(52, 74).addBox(-4.2F, -3.2F, 7.5F, 1F, 8F, 1F),
                PartPose.offset(0F, 0F, -8F));
        PartDefinition aft = body.addOrReplaceChild("aft",
                CubeListBuilder.create()
                        .texOffs(76, 24).addBox(-3F, -4F, -8F, 6F, 8F, 9F)
                        .texOffs(26, 60).addBox(-4F, -4F, 0F, 8F, 8F, 5F)
                        .texOffs(28, 44).addBox(-1F, -7F, -8F, 2F, 3F, 13F)
                        .texOffs(40, 99).addBox(-1.5F, -7.7F, -7F, 3F, 2F, 1F)
                        .texOffs(48, 99).addBox(-1.5F, -7.7F, -4F, 3F, 2F, 1F)
                        .texOffs(56, 99).addBox(-1.5F, -7.7F, -1F, 3F, 2F, 1F)
                        .texOffs(64, 99).addBox(-1.5F, -7.7F, 2F, 3F, 2F, 1F)
                        .texOffs(60, 86).addBox(-7F, -5F, 0F, 14F, 3F, 3F)
                        .texOffs(42, 93).addBox(-6F, -4.5F, 3F, 12F, 2F, 2F)
                        .texOffs(56, 74).addBox(2.8F, -3.5F, -7F, 1F, 8F, 1F)
                        .texOffs(60, 74).addBox(-3.8F, -3.5F, -7F, 1F, 8F, 1F)
                        .texOffs(102, 74).addBox(2.8F, -3F, -4F, 1F, 7F, 1F)
                        .texOffs(106, 74).addBox(-3.8F, -3F, -4F, 1F, 7F, 1F),
                PartPose.offset(0F, 0F, 8F));
        aft.addOrReplaceChild("flap_left",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(0F, 0F, -7F, 1F, 13F, 11F),
                PartPose.offsetAndRotation(6.4F, -3F, 1F, 0F, 0F, -0.087266F));
        aft.addOrReplaceChild("flap_right",
                CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-0.1F, 0F, -7F, 1F, 13F, 11F),
                PartPose.offsetAndRotation(-6.4F, -3F, 1F, 0F, 0F, 0.087266F));
        fore.addOrReplaceChild("skirt_left",
                CubeListBuilder.create()
                        .texOffs(0, 24).addBox(0F, 0F, -3F, 1F, 11F, 9F),
                PartPose.offsetAndRotation(4.4F, 2F, 2F, 0F, 0F, -0.069813F));
        fore.addOrReplaceChild("skirt_right",
                CubeListBuilder.create()
                        .texOffs(20, 24).addBox(-0.1F, 0F, -3F, 1F, 11F, 9F),
                PartPose.offsetAndRotation(-4.4F, 2F, 2F, 0F, 0F, 0.069813F));
        PartDefinition tail = aft.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(122, 24).addBox(-0.5F, 0F, 0F, 1F, 12F, 1F),
                PartPose.offsetAndRotation(0F, -4F, 5F, 0.20944F, 0F, 0F));
        tail.addOrReplaceChild("tuft",
                CubeListBuilder.create()
                        .texOffs(110, 74).addBox(-1F, 0F, -0.5F, 2F, 5F, 2F),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition neck = fore.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(40, 24).addBox(-2F, -3F, -13F, 4F, 6F, 14F)
                        .texOffs(58, 44).addBox(-0.5F, -4F, -12F, 1F, 2F, 13F)
                        .texOffs(48, 0).addBox(-0.05F, 2F, -12F, 1F, 7F, 14F),
                PartPose.offsetAndRotation(0F, -3F, -3F, 0.31416F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(52, 60).addBox(-3F, -3F, -6F, 6F, 6F, 7F)
                        .texOffs(0, 74).addBox(-2F, -2.2F, -13F, 4F, 4F, 8F)
                        .texOffs(94, 86).addBox(-2.5F, -2.6F, -14F, 5F, 4F, 2F)
                        .texOffs(70, 93).addBox(-3.4F, -3.6F, -4F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -0.5F, -12F, 0.20944F, 0F, 0F));
        head.addOrReplaceChild("stump_left",
                CubeListBuilder.create()
                        .texOffs(118, 74).addBox(0F, -2F, -1F, 2F, 2F, 2F)
                        .texOffs(122, 86).addBox(1F, -3F, -1F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(2.8F, -3F, -1F, 0F, 0F, 0.24435F));
        head.addOrReplaceChild("stump_right",
                CubeListBuilder.create()
                        .texOffs(88, 93).addBox(-2F, -2F, -1F, 2F, 2F, 2F)
                        .texOffs(96, 93).addBox(-2F, -3F, -1F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-2.8F, -3F, -1F, 0F, 0F, -0.24435F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(102, 93).addBox(0F, -0.5F, -1F, 5F, 1F, 3F),
                PartPose.offsetAndRotation(3F, -1.5F, 0F, 0F, -0.24435F, 0.55851F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(0, 99).addBox(-5F, -0.5F, -1F, 5F, 1F, 3F),
                PartPose.offsetAndRotation(-3F, -1.5F, 0F, 0F, 0.24435F, -0.55851F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(78, 60).addBox(-1.6F, 0F, -10F, 3F, 2F, 11F)
                        .texOffs(82, 99).addBox(-1.4F, -0.8F, -9.8F, 1F, 1F, 1F)
                        .texOffs(86, 99).addBox(-0.4F, -0.8F, -9.8F, 1F, 1F, 1F)
                        .texOffs(90, 99).addBox(0.6F, -0.8F, -9.8F, 1F, 1F, 1F),
                PartPose.offset(0F, 2F, -3F));
        head.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(64, 74).addBox(-1F, -0.5F, -8F, 2F, 1F, 8F)
                        .texOffs(72, 99).addBox(-1.5F, -0.6F, -9F, 3F, 1F, 2F),
                PartPose.offset(0F, 1.6F, -9F));
        PartDefinition frontLegLeft = fore.addOrReplaceChild("front_leg_left",
                CubeListBuilder.create()
                        .texOffs(86, 44).addBox(-1.5F, -2F, -1.5F, 3F, 12F, 3F)
                        .texOffs(110, 44).addBox(1F, -2F, -1F, 1F, 11F, 2F),
                PartPose.offset(3.2F, 5F, -1F));
        PartDefinition frontLegRight = fore.addOrReplaceChild("front_leg_right",
                CubeListBuilder.create()
                        .texOffs(98, 44).addBox(-1.5F, -2F, -1.5F, 3F, 12F, 3F)
                        .texOffs(116, 44).addBox(-2F, -2F, -1F, 1F, 11F, 2F),
                PartPose.offset(-3.2F, 5F, -1F));
        frontLegLeft.addOrReplaceChild("front_shin_left",
                CubeListBuilder.create()
                        .texOffs(0, 86).addBox(-2F, -1.5F, -2F, 4F, 3F, 4F)
                        .texOffs(32, 74).addBox(-1F, 1F, -1F, 2F, 8F, 2F)
                        .texOffs(108, 86).addBox(-1.5F, 9F, -2F, 3F, 2F, 4F),
                PartPose.offset(0F, 10F, 0F));
        frontLegRight.addOrReplaceChild("front_shin_right",
                CubeListBuilder.create()
                        .texOffs(16, 86).addBox(-2F, -1.5F, -2F, 4F, 3F, 4F)
                        .texOffs(40, 74).addBox(-1F, 1F, -1F, 2F, 8F, 2F)
                        .texOffs(0, 93).addBox(-1.5F, 9F, -2F, 3F, 2F, 4F),
                PartPose.offset(0F, 10F, 0F));
        PartDefinition hindLegLeft = aft.addOrReplaceChild("hind_leg_left",
                CubeListBuilder.create()
                        .texOffs(112, 0).addBox(-1.5F, -3F, -2.5F, 3F, 12F, 5F),
                PartPose.offsetAndRotation(3.6F, 3F, 1F, -0.24435F, 0F, 0F));
        PartDefinition hindLegRight = aft.addOrReplaceChild("hind_leg_right",
                CubeListBuilder.create()
                        .texOffs(106, 24).addBox(-1.5F, -3F, -2.5F, 3F, 12F, 5F),
                PartPose.offsetAndRotation(-3.6F, 3F, 1F, -0.24435F, 0F, 0F));
        hindLegLeft.addOrReplaceChild("hind_shin_left",
                CubeListBuilder.create()
                        .texOffs(32, 86).addBox(-1.5F, -1F, -1.5F, 3F, 3F, 4F)
                        .texOffs(110, 60).addBox(-1F, 1F, -0.5F, 2F, 9F, 2F)
                        .texOffs(14, 93).addBox(-1.5F, 10F, -2F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 8.5F, 1F, 0.24435F, 0F, 0F));
        hindLegRight.addOrReplaceChild("hind_shin_right",
                CubeListBuilder.create()
                        .texOffs(46, 86).addBox(-1.5F, -1F, -1.5F, 3F, 3F, 4F)
                        .texOffs(118, 60).addBox(-1F, 1F, -0.5F, 2F, 9F, 2F)
                        .texOffs(28, 93).addBox(-1.5F, 10F, -2F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(0F, 8.5F, 1F, 0.24435F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
