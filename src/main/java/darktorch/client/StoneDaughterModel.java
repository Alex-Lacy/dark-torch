// Written by tools/sculpt.py from tools/creatures/binah_bosses.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** One of the Weeping Mother's children. */
public class StoneDaughterModel extends EntityModel<LivingEntityRenderState> {
    public StoneDaughterModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        body.addOrReplaceChild("plinth",
                CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-5F, -2F, -5F, 10F, 2F, 10F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition torso = body.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-3F, -7F, -2F, 6F, 8F, 4F),
                PartPose.offsetAndRotation(0F, -11F, 0F, 0.17453F, 0F, 0F));
        torso.addOrReplaceChild("dress",
                CubeListBuilder.create()
                        .texOffs(68, 23).addBox(-4F, 0F, -3F, 8F, 5F, 6F)
                        .texOffs(84, 0).addBox(-5F, 4F, -4F, 10F, 4F, 8F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.069813F, 0F, 0F));
        PartDefinition head = torso.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 23).addBox(-3F, -6F, -3F, 6F, 6F, 6F),
                PartPose.offsetAndRotation(0F, -7F, 0F, -0.41888F, 0F, 0F));
        head.addOrReplaceChild("veil",
                CubeListBuilder.create()
                        .texOffs(0, 35).addBox(-3.5F, -0.5F, -3F, 7F, 2F, 7F)
                        .texOffs(4, 0).addBox(-3.5F, 1F, 1F, 7F, 10F, 3F)
                        .texOffs(96, 23).addBox(-3.5F, 1F, -2F, 1F, 7F, 4F)
                        .texOffs(106, 23).addBox(2.5F, 1F, -2F, 1F, 7F, 4F),
                PartPose.offset(0F, -6F, 0F));
        PartDefinition armLeft = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(40, 35).addBox(-1F, -1F, -1F, 2F, 5F, 2F),
                PartPose.offset(3.6F, -6F, 0F));
        armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(48, 35).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition legLeft = body.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(116, 23).addBox(-1.2F, 0F, -1.2F, 3F, 5F, 3F),
                PartPose.offset(1.6F, -11F, 0F));
        legLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(56, 35).addBox(-1F, 0F, -1F, 2F, 5F, 2F)
                        .texOffs(96, 35).addBox(-1F, 4F, -2F, 2F, 1F, 3F),
                PartPose.offset(0F, 5F, 0F));
        PartDefinition armRight = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(64, 35).addBox(-1F, -1F, -1F, 2F, 5F, 2F),
                PartPose.offset(-3.6F, -6F, 0F));
        armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(72, 35).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition legRight = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(28, 35).addBox(-1.2F, 0F, -1.2F, 3F, 5F, 3F),
                PartPose.offset(-1.6F, -11F, 0F));
        legRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(80, 35).addBox(-1F, 0F, -1F, 2F, 5F, 2F)
                        .texOffs(106, 35).addBox(-1F, 4F, -2F, 2F, 1F, 3F),
                PartPose.offset(0F, 5F, 0F));
        torso.addOrReplaceChild("cracks",
                CubeListBuilder.create()
                        .texOffs(24, 23).addBox(-3F, -7F, -2F, 6F, 8F, 4F, new CubeDeformation(0.06F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("cracks_head",
                CubeListBuilder.create()
                        .texOffs(44, 23).addBox(-3F, -6F, -3F, 6F, 6F, 6F, new CubeDeformation(0.06F)),
                PartPose.offset(0F, 0F, 0F));
        torso.addOrReplaceChild("shaft",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.5F, -22F, -0.5F, 1F, 22F, 1F)
                        .texOffs(88, 35).addBox(-1.5F, -24F, 0F, 3F, 6F, 1F)
                        .texOffs(120, 0).addBox(0F, -24F, -1.5F, 1F, 6F, 3F),
                PartPose.offsetAndRotation(0.5F, -5F, 0F, -0.17453F, 0F, 0.10472F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
