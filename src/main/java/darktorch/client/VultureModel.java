// Written by tools/sculpt.py from tools/creatures/malkuth_beasts.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** They do not attack. They are early. */
public class VultureModel extends EntityModel<LivingEntityRenderState> {
    public VultureModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.6F, -7F, -3F, 7F, 9F, 7F)
                        .texOffs(90, 16).addBox(-4F, -8F, -2F, 8F, 4F, 7F)
                        .texOffs(36, 28).addBox(-3F, 1F, -1.6F, 6F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 13F, 0F, 0.48869F, 0F, 0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 28).addBox(-2.6F, 0F, -0.6F, 5F, 8F, 1F),
                PartPose.offsetAndRotation(0F, 1.6F, 3.4F, 0.20944F, 0F, 0F));
        PartDefinition ruff = body.addOrReplaceChild("ruff",
                CubeListBuilder.create()
                        .texOffs(12, 28).addBox(-3.2F, -1.6F, -2.8F, 6F, 3F, 6F),
                PartPose.offsetAndRotation(0F, -7F, -1.6F, 0.13963F, 0F, 0F));
        PartDefinition neck = ruff.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(118, 0).addBox(-1F, -4.6F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, -0.6F, -0.6F, 0.76794F, 0F, 0F));
        PartDefinition neckB = neck.addOrReplaceChild("neck_b",
                CubeListBuilder.create()
                        .texOffs(120, 16).addBox(-0.9F, -3.6F, -0.9F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -4.4F, 0F, 0.20944F, 0F, 0F));
        neckB.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(58, 28).addBox(-1.6F, -2F, -3F, 3F, 3F, 4F)
                        .texOffs(104, 28).addBox(-0.9F, -1.4F, -6F, 2F, 2F, 3F)
                        .texOffs(14, 37).addBox(-0.6F, -0.4F, -6.8F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 0F, -1.0472F, 0F, 0F));
        PartDefinition wingLeft = body.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-0.6F, -0.6F, -2F, 9F, 1F, 11F),
                PartPose.offset(3.4F, -6.6F, 0.6F));
        wingLeft.addOrReplaceChild("tip_left",
                CubeListBuilder.create()
                        .texOffs(68, 0).addBox(-0.4F, -0.5F, -1.6F, 14F, 1F, 11F),
                PartPose.offset(7.4F, 0.1F, -0.4F));
        PartDefinition legLeft = body.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(72, 28).addBox(-1.3F, -1F, -1.4F, 3F, 4F, 3F)
                        .texOffs(96, 28).addBox(-0.6F, 2F, -0.6F, 1F, 5F, 1F),
                PartPose.offset(1.9F, 3.4F, 0.6F));
        legLeft.addOrReplaceChild("claw_left",
                CubeListBuilder.create()
                        .texOffs(114, 28).addBox(-1.4F, 0F, -2.8F, 3F, 1F, 4F)
                        .texOffs(18, 37).addBox(-0.5F, 0F, 0.4F, 1F, 1F, 2F),
                PartPose.offset(0F, 6.4F, 0F));
        PartDefinition wingRight = body.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-8F, -0.6F, -2F, 9F, 1F, 11F),
                PartPose.offset(-3.4F, -6.6F, 0.6F));
        wingRight.addOrReplaceChild("tip_right",
                CubeListBuilder.create()
                        .texOffs(40, 16).addBox(-13.6F, -0.5F, -1.6F, 14F, 1F, 11F),
                PartPose.offset(-7.4F, 0.1F, -0.4F));
        PartDefinition legRight = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(84, 28).addBox(-1.3F, -1F, -1.4F, 3F, 4F, 3F)
                        .texOffs(100, 28).addBox(-0.6F, 2F, -0.6F, 1F, 5F, 1F),
                PartPose.offset(-1.9F, 3.4F, 0.6F));
        legRight.addOrReplaceChild("claw_right",
                CubeListBuilder.create()
                        .texOffs(0, 37).addBox(-1.4F, 0F, -2.8F, 3F, 1F, 4F)
                        .texOffs(24, 37).addBox(-0.5F, 0F, 0.4F, 1F, 1F, 2F),
                PartPose.offset(0F, 6.4F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
