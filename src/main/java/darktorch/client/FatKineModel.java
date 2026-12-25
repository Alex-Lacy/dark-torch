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

/** A cow out of the plenty: as round as a cow can be. */
public class FatKineModel extends EntityModel<LivingEntityRenderState> {
    public FatKineModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(204, 0).addBox(-5F, -8F, -7F, 10F, 2F, 14F)
                        .texOffs(0, 26).addBox(-7F, -6F, -10F, 14F, 2F, 20F)
                        .texOffs(0, 0).addBox(-5F, -4F, -12F, 10F, 2F, 24F)
                        .texOffs(136, 26).addBox(-9F, -4F, -8F, 18F, 2F, 16F)
                        .texOffs(68, 0).addBox(-5F, -2F, -12F, 10F, 2F, 24F)
                        .texOffs(0, 48).addBox(-9F, -2F, -8F, 18F, 2F, 16F)
                        .texOffs(136, 0).addBox(-5F, 0F, -12F, 10F, 2F, 24F)
                        .texOffs(68, 48).addBox(-9F, 0F, -8F, 18F, 2F, 16F)
                        .texOffs(68, 26).addBox(-7F, 2F, -10F, 14F, 2F, 20F)
                        .texOffs(204, 26).addBox(-5F, 4F, -7F, 10F, 2F, 14F)
                        .texOffs(54, 66).addBox(-3F, 6F, 4F, 6F, 2F, 5F)
                        .texOffs(252, 26).addBox(-2F, 7.6F, 5F, 1F, 2F, 1F)
                        .texOffs(188, 66).addBox(-2F, 7.6F, 7F, 1F, 2F, 1F)
                        .texOffs(192, 66).addBox(1F, 7.6F, 5F, 1F, 2F, 1F)
                        .texOffs(196, 66).addBox(1F, 7.6F, 7F, 1F, 2F, 1F),
                PartPose.offset(0F, 13F, 0F));
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(252, 0).addBox(-0.5F, 0F, 0F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -5F, 12F, 0.20944F, 0F, 0F));
        tail.addOrReplaceChild("tuft",
                CubeListBuilder.create()
                        .texOffs(242, 48).addBox(-1F, 0F, -0.5F, 2F, 5F, 2F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(136, 48).addBox(-3.5F, -3F, -6F, 7F, 8F, 8F)
                        .texOffs(16, 66).addBox(-1.5F, 4F, -5F, 3F, 3F, 6F),
                PartPose.offset(0F, -3F, -10F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(166, 48).addBox(-3.5F, -4F, -6F, 7F, 7F, 7F)
                        .texOffs(34, 66).addBox(-3F, -1F, -9F, 6F, 4F, 4F),
                PartPose.offset(0F, -1F, -5F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(76, 66).addBox(-2.5F, 0F, -4F, 5F, 1F, 6F),
                PartPose.offset(0F, 2.6F, -4F));
        head.addOrReplaceChild("horn_left",
                CubeListBuilder.create()
                        .texOffs(168, 66).addBox(0F, -1F, -1F, 3F, 2F, 2F)
                        .texOffs(250, 48).addBox(2F, -3F, -1F, 1F, 3F, 2F),
                PartPose.offset(3F, -3.5F, -2F));
        head.addOrReplaceChild("horn_right",
                CubeListBuilder.create()
                        .texOffs(178, 66).addBox(-3F, -1F, -1F, 3F, 2F, 2F)
                        .texOffs(162, 66).addBox(-3F, -3F, -1F, 1F, 3F, 2F),
                PartPose.offset(-3F, -3.5F, -2F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(200, 66).addBox(0F, -0.5F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(3.4F, -2F, -1F, 0F, -0.17453F, 0.34907F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(212, 66).addBox(-4F, -0.5F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(-3.4F, -2F, -1F, 0F, 0.17453F, -0.34907F));
        body.addOrReplaceChild("front_leg_left",
                CubeListBuilder.create()
                        .texOffs(194, 48).addBox(-2F, 0F, -2F, 4F, 6F, 4F)
                        .texOffs(98, 66).addBox(-2F, 5F, -2F, 4F, 2F, 4F),
                PartPose.offset(5F, 4F, -7F));
        body.addOrReplaceChild("front_leg_right",
                CubeListBuilder.create()
                        .texOffs(210, 48).addBox(-2F, 0F, -2F, 4F, 6F, 4F)
                        .texOffs(114, 66).addBox(-2F, 5F, -2F, 4F, 2F, 4F),
                PartPose.offset(-5F, 4F, -7F));
        body.addOrReplaceChild("hind_leg_left",
                CubeListBuilder.create()
                        .texOffs(226, 48).addBox(-2F, 0F, -2F, 4F, 6F, 4F)
                        .texOffs(130, 66).addBox(-2F, 5F, -2F, 4F, 2F, 4F),
                PartPose.offset(5F, 4F, 7F));
        body.addOrReplaceChild("hind_leg_right",
                CubeListBuilder.create()
                        .texOffs(0, 66).addBox(-2F, 0F, -2F, 4F, 6F, 4F)
                        .texOffs(146, 66).addBox(-2F, 5F, -2F, 4F, 2F, 4F),
                PartPose.offset(-5F, 4F, 7F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
