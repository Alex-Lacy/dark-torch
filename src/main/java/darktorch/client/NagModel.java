// Written by tools/sculpt.py from tools/creatures/nag.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Rocinante's opposite number. */
public class NagModel extends EntityModel<LivingEntityRenderState> {
    public NagModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition horse = root.addOrReplaceChild("horse",
                CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-5.5F, 0F, -14F, 11F, 12F, 11F)
                        .texOffs(86, 0).addBox(-5F, 1F, -4F, 10F, 11F, 11F)
                        .texOffs(0, 27).addBox(-5.5F, 0F, 6F, 11F, 11F, 10F)
                        .texOffs(42, 27).addBox(-4.5F, 10F, -9F, 9F, 3F, 17F)
                        .texOffs(52, 84).addBox(-4F, -1.4F, 7F, 8F, 3F, 8F)
                        .texOffs(64, 68).addBox(-3.5F, 2F, -16F, 7F, 9F, 4F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition neck = horse.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3F, -15F, -5F, 6F, 19F, 8F)
                        .texOffs(20, 68).addBox(-2.6F, -8F, -7F, 5F, 12F, 3F),
                PartPose.offsetAndRotation(0F, 4F, -12F, 0.66323F, 0F, 0F));
        neck.addOrReplaceChild("mane",
                CubeListBuilder.create()
                        .texOffs(72, 0).addBox(-1.5F, -3F, -2F, 3F, 19F, 4F)
                        .texOffs(28, 48).addBox(-1F, -1F, 1.6F, 2F, 16F, 3F),
                PartPose.offset(0F, -15F, 2.6F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(36, 68).addBox(-3F, -4F, -6F, 6F, 7F, 8F)
                        .texOffs(86, 68).addBox(-2.5F, -3F, -12F, 5F, 5F, 7F)
                        .texOffs(40, 106).addBox(-2.6F, -2.6F, -14F, 5F, 4F, 3F)
                        .texOffs(56, 106).addBox(-1.5F, -6F, -5F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -13F, -1F, -0.069813F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(0, 84).addBox(-2F, 0F, -10F, 4F, 2F, 10F)
                        .texOffs(104, 96).addBox(-2.5F, -0.5F, -3F, 5F, 3F, 5F),
                PartPose.offset(0F, 2F, -3F));
        head.addOrReplaceChild("bridle",
                CubeListBuilder.create()
                        .texOffs(70, 106).addBox(-3.3F, -3.4F, -8.6F, 7F, 6F, 1F)
                        .texOffs(88, 96).addBox(-3.3F, -4.3F, -1F, 7F, 8F, 1F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(116, 106).addBox(-1F, -4F, -0.5F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(2F, -4F, 0F, -0.24435F, 0F, 0.24435F));
        PartDefinition foreLeft = horse.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(102, 48).addBox(-2F, -2F, -3F, 4F, 10F, 6F)
                        .texOffs(0, 96).addBox(-1.6F, 6F, -2F, 3F, 6F, 4F),
                PartPose.offset(3.6F, 7F, -10F));
        PartDefinition foreShinLeft = foreLeft.addOrReplaceChild("fore_shin_left",
                CubeListBuilder.create()
                        .texOffs(86, 106).addBox(-1.7F, -1.5F, -1.8F, 3F, 3F, 4F)
                        .texOffs(14, 96).addBox(-1.3F, 0F, -1.4F, 3F, 7F, 3F),
                PartPose.offset(0F, 10.5F, 0F));
        foreShinLeft.addOrReplaceChild("fore_hoof_left",
                CubeListBuilder.create()
                        .texOffs(100, 106).addBox(-1.8F, -2F, -1.4F, 4F, 3F, 4F)
                        .texOffs(0, 114).addBox(-2F, 0.5F, -2.6F, 4F, 2F, 5F),
                PartPose.offset(0F, 6.5F, 0F));
        PartDefinition hindLeft = horse.addOrReplaceChild("hind_left",
                CubeListBuilder.create()
                        .texOffs(94, 27).addBox(-2.4F, -3F, -4F, 5F, 11F, 9F)
                        .texOffs(26, 96).addBox(-1.8F, 6F, -2.4F, 4F, 5F, 5F),
                PartPose.offset(3.8F, 5F, 11F));
        PartDefinition hindShinLeft = hindLeft.addOrReplaceChild("hind_shin_left",
                CubeListBuilder.create()
                        .texOffs(0, 106).addBox(-1.8F, -2F, -2F, 4F, 4F, 4F)
                        .texOffs(110, 68).addBox(-1.4F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0F, 11F, 0F));
        hindShinLeft.addOrReplaceChild("hind_hoof_left",
                CubeListBuilder.create()
                        .texOffs(18, 114).addBox(-1.8F, -2F, -1.4F, 4F, 3F, 4F)
                        .texOffs(34, 114).addBox(-2F, 0.5F, -2.6F, 4F, 2F, 5F),
                PartPose.offset(0F, 8.5F, 0F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(122, 106).addBox(-1F, -4F, -0.5F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(-2F, -4F, 0F, -0.24435F, 0F, -0.24435F));
        PartDefinition foreRight = horse.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(0, 68).addBox(-2F, -2F, -3F, 4F, 10F, 6F)
                        .texOffs(44, 96).addBox(-1.6F, 6F, -2F, 3F, 6F, 4F),
                PartPose.offset(-3.6F, 7F, -10F));
        PartDefinition foreShinRight = foreRight.addOrReplaceChild("fore_shin_right",
                CubeListBuilder.create()
                        .texOffs(52, 114).addBox(-1.7F, -1.5F, -1.8F, 3F, 3F, 4F)
                        .texOffs(58, 96).addBox(-1.3F, 0F, -1.4F, 3F, 7F, 3F),
                PartPose.offset(0F, 10.5F, 0F));
        foreShinRight.addOrReplaceChild("fore_hoof_right",
                CubeListBuilder.create()
                        .texOffs(66, 114).addBox(-1.8F, -2F, -1.4F, 4F, 3F, 4F)
                        .texOffs(82, 114).addBox(-2F, 0.5F, -2.6F, 4F, 2F, 5F),
                PartPose.offset(0F, 6.5F, 0F));
        PartDefinition hindRight = horse.addOrReplaceChild("hind_right",
                CubeListBuilder.create()
                        .texOffs(0, 48).addBox(-2.4F, -3F, -4F, 5F, 11F, 9F)
                        .texOffs(70, 96).addBox(-1.8F, 6F, -2.4F, 4F, 5F, 5F),
                PartPose.offset(-3.8F, 5F, 11F));
        PartDefinition hindShinRight = hindRight.addOrReplaceChild("hind_shin_right",
                CubeListBuilder.create()
                        .texOffs(16, 106).addBox(-1.8F, -2F, -2F, 4F, 4F, 4F)
                        .texOffs(28, 84).addBox(-1.4F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0F, 11F, 0F));
        hindShinRight.addOrReplaceChild("hind_hoof_right",
                CubeListBuilder.create()
                        .texOffs(100, 114).addBox(-1.8F, -2F, -1.4F, 4F, 3F, 4F)
                        .texOffs(0, 121).addBox(-2F, 0.5F, -2.6F, 4F, 2F, 5F),
                PartPose.offset(0F, 8.5F, 0F));
        PartDefinition tail = horse.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(40, 84).addBox(-1.5F, -1F, -1F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 1F, 16F, 0.41888F, 0F, 0F));
        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(86, 48).addBox(-2F, 0F, -1.5F, 4F, 13F, 4F),
                PartPose.offsetAndRotation(0F, 7F, 0F, -0.17453F, 0F, 0F));
        horse.addOrReplaceChild("rug",
                CubeListBuilder.create()
                        .texOffs(38, 48).addBox(-6.1F, -0.2F, -6F, 12F, 7F, 12F),
                PartPose.offset(0F, -1F, 0F));
        PartDefinition saddle = horse.addOrReplaceChild("saddle",
                CubeListBuilder.create()
                        .texOffs(84, 84).addBox(-4F, -1.4F, -4.5F, 8F, 2F, 9F)
                        .texOffs(18, 121).addBox(-3F, -3.4F, 3.4F, 6F, 3F, 2F)
                        .texOffs(116, 114).addBox(-1.4F, -3.4F, -5F, 3F, 3F, 2F),
                PartPose.offset(0F, -1F, 0F));
        saddle.addOrReplaceChild("stirrup_left",
                CubeListBuilder.create()
                        .texOffs(122, 27).addBox(-0.5F, 0F, -0.6F, 1F, 9F, 1F)
                        .texOffs(34, 121).addBox(-1F, 9F, -1.4F, 2F, 1F, 3F),
                PartPose.offset(4.6F, 0F, -1F));
        horse.addOrReplaceChild("ribs_left",
                CubeListBuilder.create()
                        .texOffs(122, 68).addBox(-0.3F, 0F, -2F, 1F, 7F, 1F)
                        .texOffs(118, 84).addBox(-0.3F, 0F, 0.6F, 1F, 7F, 1F)
                        .texOffs(122, 84).addBox(-0.3F, 0F, 3.2F, 1F, 7F, 1F),
                PartPose.offset(5.6F, 3F, 3F));
        saddle.addOrReplaceChild("stirrup_right",
                CubeListBuilder.create()
                        .texOffs(122, 48).addBox(-0.5F, 0F, -0.6F, 1F, 9F, 1F)
                        .texOffs(44, 121).addBox(-1F, 9F, -1.4F, 2F, 1F, 3F),
                PartPose.offset(-4.6F, 0F, -1F));
        horse.addOrReplaceChild("ribs_right",
                CubeListBuilder.create()
                        .texOffs(124, 96).addBox(-0.3F, 0F, -2F, 1F, 7F, 1F)
                        .texOffs(32, 106).addBox(-0.3F, 0F, 0.6F, 1F, 7F, 1F)
                        .texOffs(36, 106).addBox(-0.3F, 0F, 3.2F, 1F, 7F, 1F),
                PartPose.offset(-5.6F, 3F, 3F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
