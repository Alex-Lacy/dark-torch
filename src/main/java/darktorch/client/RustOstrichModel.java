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

/** She scorneth the horse and his rider. */
public class RustOstrichModel extends EntityModel<LivingEntityRenderState> {
    public RustOstrichModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.6F, -6.6F, -8F, 11F, 10F, 16F)
                        .texOffs(0, 26).addBox(-4.6F, -8F, -6F, 9F, 2F, 13F)
                        .texOffs(44, 26).addBox(-4.6F, 3F, -6F, 9F, 3F, 12F)
                        .texOffs(0, 55).addBox(-3.6F, -5F, -10F, 7F, 7F, 3F),
                PartPose.offset(0F, -4F, 0F));
        body.addOrReplaceChild("rump",
                CubeListBuilder.create()
                        .texOffs(68, 41).addBox(-3.4F, -4F, 0F, 7F, 7F, 5F)
                        .texOffs(52, 41).addBox(-2F, -8F, 2F, 4F, 9F, 4F)
                        .texOffs(114, 26).addBox(-4.4F, -6F, 1.4F, 2F, 9F, 3F)
                        .texOffs(92, 41).addBox(2.2F, -5F, 1.4F, 2F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -3.6F, 7F, -0.59341F, 0F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(86, 26).addBox(-1.4F, -9.4F, -1.4F, 3F, 11F, 3F)
                        .texOffs(20, 55).addBox(-2.8F, -1.6F, -2.6F, 6F, 4F, 6F),
                PartPose.offsetAndRotation(0F, -3F, -8.4F, 0.41888F, 0F, 0F));
        PartDefinition neckB = neck.addOrReplaceChild("neck_b",
                CubeListBuilder.create()
                        .texOffs(102, 41).addBox(-1.2F, -9.4F, -1.2F, 2F, 10F, 2F),
                PartPose.offsetAndRotation(0F, -9F, 0F, -0.55851F, 0F, 0F));
        neck.addOrReplaceChild("lump",
                CubeListBuilder.create()
                        .texOffs(110, 41).addBox(-2.2F, -2.4F, -2.4F, 4F, 5F, 5F)
                        .texOffs(82, 65).addBox(-1.4F, -3.4F, -1.7F, 3F, 1F, 3F)
                        .texOffs(54, 65).addBox(-1.7F, 2.2F, -1.9F, 3F, 1F, 4F),
                PartPose.offset(0F, -8F, 0F));
        neck.addOrReplaceChild("lit",
                CubeListBuilder.create()
                        .texOffs(44, 55).addBox(-2.32F, -2.52F, -2.52F, 5F, 5F, 5F),
                PartPose.offset(0F, -8F, 0F));
        PartDefinition head = neckB.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(64, 55).addBox(-2.4F, -3.4F, -3F, 5F, 4F, 6F)
                        .texOffs(0, 65).addBox(-2F, -4.2F, -1.6F, 4F, 2F, 4F)
                        .texOffs(16, 65).addBox(-1.7F, -1.3F, -7F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(0F, -8.8F, 0F, 0.13963F, 0F, 0F));
        head.addOrReplaceChild("crest",
                CubeListBuilder.create()
                        .texOffs(122, 0).addBox(-0.5F, -4.4F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, -3.6F, 0.6F, -0.76794F, 0F, 0.34907F));
        head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(118, 55).addBox(-1.2F, -1.2F, -1.2F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(2.3F, -2.5F, -2.2F, 0F, -0.34907F, 0F));
        head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(94, 65).addBox(-1.2F, -1.2F, -1.2F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-2.3F, -2.5F, -2.2F, 0F, 0.34907F, 0F));
        head.addOrReplaceChild("beak",
                CubeListBuilder.create()
                        .texOffs(68, 65).addBox(-1.5F, 0F, -4F, 3F, 1F, 4F),
                PartPose.offset(0F, 0.1F, -2.6F));
        body.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(54, 0).addBox(-1F, -1F, -1F, 2F, 8F, 11F)
                        .texOffs(98, 26).addBox(0.3F, 1F, 6F, 1F, 7F, 7F),
                PartPose.offsetAndRotation(5.8F, -4.6F, -4.4F, 0.10472F, 0F, -0.15708F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(0, 41).addBox(-1.9F, -1F, -2.4F, 4F, 9F, 5F),
                PartPose.offset(3.2F, 3F, 0.6F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(106, 0).addBox(-1F, -1F, -1.1F, 2F, 13F, 2F)
                        .texOffs(30, 65).addBox(-1.4F, -1.4F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, 8.4F, 0F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(86, 55).addBox(-1.2F, 0F, -4.6F, 2F, 2F, 6F)
                        .texOffs(102, 65).addBox(0.8F, 0.2F, -2.6F, 1F, 1F, 3F)
                        .texOffs(118, 65).addBox(-0.7F, 0.3F, -5.8F, 1F, 1F, 2F),
                PartPose.offset(0F, 11.6F, 0F));
        body.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(80, 0).addBox(-1F, -1F, -1F, 2F, 8F, 11F)
                        .texOffs(18, 41).addBox(-1.3F, 1F, 6F, 1F, 7F, 7F),
                PartPose.offsetAndRotation(-5.8F, -4.6F, -4.4F, 0.10472F, 0F, 0.15708F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(34, 41).addBox(-1.9F, -1F, -2.4F, 4F, 9F, 5F),
                PartPose.offset(-3.2F, 3F, 0.6F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(114, 0).addBox(-1F, -1F, -1.1F, 2F, 13F, 2F)
                        .texOffs(42, 65).addBox(-1.4F, -1.4F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, 8.4F, 0F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(102, 55).addBox(-1.2F, 0F, -4.6F, 2F, 2F, 6F)
                        .texOffs(110, 65).addBox(-2F, 0.2F, -2.6F, 1F, 1F, 3F)
                        .texOffs(0, 71).addBox(-0.7F, 0.3F, -5.8F, 1F, 1F, 2F),
                PartPose.offset(0F, 11.6F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
