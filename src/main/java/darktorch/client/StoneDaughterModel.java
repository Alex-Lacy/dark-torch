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
                PartPose.offset(0.0F, 24.0F, 0.0F));

        body.addOrReplaceChild("plinth",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -2.0F, -5.22F, 10.0F, 2.0F, 5.0F)
                        .texOffs(30, 0).addBox(-0.08F, -1.93F, -1.12F, 5.0F, 2.0F, 6.0F, new CubeDeformation(-0.08F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition torso = body.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-3.0F, -6.75F, -2.0F, 6.0F, 7.0F, 4.0F, new CubeDeformation(-0.16F))
                        .texOffs(72, 0).addBox(-3.0F, -1.55F, -2.0F, 6.0F, 1.0F, 4.0F, new CubeDeformation(0.09F))
                        .texOffs(92, 0).addBox(-1.5F, -8.5F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.17453F, 0.0F, 0.0F));

        PartDefinition dress = torso.addOrReplaceChild("dress",
                CubeListBuilder.create()
                        .texOffs(104, 0).addBox(-3.5F, -0.62F, -2.5F, 7.0F, 3.0F, 5.0F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.069813F, 0.0F, 0.0F));

        dress.addOrReplaceChild("train_cut",
                CubeListBuilder.create()
                        .texOffs(0, 11).addBox(-4.0F, -4.5F, -1.5F, 8.0F, 9.0F, 3.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(0.0F, 4.02F, 2.03F, 0.384F, 0.0F, 0.0F));

        dress.addOrReplaceChild("fold_1_cut",
                CubeListBuilder.create()
                        .texOffs(22, 11).addBox(-1.0F, -4.5F, -2.0F, 2.0F, 9.0F, 4.0F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-3.0F, 3.84F, 1.26F, 0.4538F, 0.0F, 0.1571F));

        dress.addOrReplaceChild("pleat_1_cut",
                CubeListBuilder.create()
                        .texOffs(34, 11).addBox(-1.5F, -2.0F, -1.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-1.65F, 1.2F, -1.76F, -0.1571F, -0.17453F, 0.17453F));

        dress.addOrReplaceChild("fold1_cut",
                CubeListBuilder.create()
                        .texOffs(44, 11).addBox(-1.0F, -4.5F, -2.0F, 2.0F, 9.0F, 4.0F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(3.0F, 3.84F, 1.26F, 0.4538F, 0.0F, -0.1571F));

        dress.addOrReplaceChild("pleat1_cut",
                CubeListBuilder.create()
                        .texOffs(56, 11).addBox(-1.5F, -2.0F, -1.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(1.65F, 1.2F, -1.76F, -0.1571F, 0.17453F, -0.17453F));

        PartDefinition head = torso.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(66, 11).addBox(-3.5F, -7.14F, -3.5F, 7.0F, 7.0F, 7.0F, new CubeDeformation(-0.47F))
                        .texOffs(94, 11).addBox(-1.5F, -1.86F, -3.49F, 3.0F, 2.0F, 4.0F, new CubeDeformation(-0.29F)),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, -0.41888F, 0.0F, 0.0F));

        PartDefinition veil = head.addOrReplaceChild("veil",
                CubeListBuilder.create()
                        .texOffs(48, 25).addBox(-3.5F, -0.68F, -3.23F, 7.0F, 2.0F, 7.0F, new CubeDeformation(-0.04F))
                        .texOffs(76, 25).addBox(-3.0F, -1.37F, -2.65F, 6.0F, 2.0F, 6.0F, new CubeDeformation(-0.18F))
                        .texOffs(100, 25).addBox(-3.5F, 0.64F, 0.95F, 7.0F, 4.0F, 3.0F, new CubeDeformation(-0.14F)),
                PartPose.offset(0.0F, -6.0F, 0.0F));

        veil.addOrReplaceChild("temple_1_cut",
                CubeListBuilder.create()
                        .texOffs(0, 34).addBox(-1.0F, -1.5F, -2.5F, 2.0F, 3.0F, 5.0F, new CubeDeformation(-0.19F)),
                PartPose.offsetAndRotation(-2.98F, 1.86F, -0.51F, 0.0F, -0.10472F, -0.1396F));

        veil.addOrReplaceChild("wave_1_cut",
                CubeListBuilder.create()
                        .texOffs(14, 34).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(-0.14F)),
                PartPose.offsetAndRotation(-1.73F, 0.71F, -2.77F, 0.0F, 0.2094F, -0.41888F));

        veil.addOrReplaceChild("lock_1_cut",
                CubeListBuilder.create()
                        .texOffs(26, 34).addBox(-1.0F, -3.5F, -1.5F, 2.0F, 7.0F, 3.0F, new CubeDeformation(-0.09F)),
                PartPose.offsetAndRotation(-2.52F, 5.28F, 3.48F, 0.4189F, -0.1396F, 0.1396F));

        veil.addOrReplaceChild("temple1_cut",
                CubeListBuilder.create()
                        .texOffs(36, 34).addBox(-1.0F, -1.5F, -2.5F, 2.0F, 3.0F, 5.0F, new CubeDeformation(-0.19F)),
                PartPose.offsetAndRotation(2.98F, 1.86F, -0.51F, 0.0F, 0.10472F, 0.1396F));

        veil.addOrReplaceChild("wave1_cut",
                CubeListBuilder.create()
                        .texOffs(50, 34).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(-0.14F)),
                PartPose.offsetAndRotation(1.73F, 0.71F, -2.77F, 0.0F, -0.2094F, 0.4189F));

        veil.addOrReplaceChild("lock1_cut",
                CubeListBuilder.create()
                        .texOffs(62, 34).addBox(-1.0F, -4.5F, -1.5F, 2.0F, 9.0F, 3.0F, new CubeDeformation(-0.09F)),
                PartPose.offsetAndRotation(2.52F, 5.28F, 3.48F, 0.4189F, 0.1396F, -0.1396F));

        veil.addOrReplaceChild("tresses_cut",
                CubeListBuilder.create()
                        .texOffs(72, 34).addBox(-2.5F, -4.5F, -1.5F, 5.0F, 9.0F, 3.0F, new CubeDeformation(-0.18F)),
                PartPose.offsetAndRotation(-0.25F, 5.99F, 4.28F, 0.5061F, 0.0F, 0.1571F));

        veil.addOrReplaceChild("strand_cut",
                CubeListBuilder.create()
                        .texOffs(88, 34).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(1.3F, 7.04F, 5.32F, 0.6283F, 0.0F, -0.17453F));

        head.addOrReplaceChild("cracks_head",
                CubeListBuilder.create()
                        .texOffs(92, 59).addBox(-3.5F, -7.14F, -3.5F, 7.0F, 7.0F, 7.0F, new CubeDeformation(-0.43F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("nose_cut",
                CubeListBuilder.create()
                        .texOffs(112, 11).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.16F)),
                PartPose.offsetAndRotation(0.0F, -2.03F, -3.13F, -0.2443F, 0.0F, 0.0F));

        head.addOrReplaceChild("brow_1_cut",
                CubeListBuilder.create()
                        .texOffs(0, 100).addBox(-2.0F, -1.5F, -1.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(-0.89F)),
                PartPose.offsetAndRotation(-1.36F, -2.91F, -3.06F, 0.0F, 0.0F, -0.0873F));

        head.addOrReplaceChild("lid_1_cut",
                CubeListBuilder.create()
                        .texOffs(0, 25).addBox(-1.5F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.34F)),
                PartPose.offsetAndRotation(-1.36F, -3.55F, -3.12F, 0.3316F, 0.0F, -0.0873F));

        head.addOrReplaceChild("cheek_1_cut",
                CubeListBuilder.create()
                        .texOffs(8, 25).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.16F)),
                PartPose.offsetAndRotation(-2.13F, -1.61F, -2.21F, 0.0F, 0.384F, 0.0F));

        head.addOrReplaceChild("ear_1_cut",
                CubeListBuilder.create()
                        .texOffs(16, 25).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.07F)),
                PartPose.offsetAndRotation(-3.0F, -2.36F, -0.16F, 0.0F, 0.0F, -0.1571F));

        head.addOrReplaceChild("brow1_cut",
                CubeListBuilder.create()
                        .texOffs(12, 100).addBox(-2.0F, -1.5F, -1.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(-0.89F)),
                PartPose.offsetAndRotation(1.36F, -2.91F, -3.06F, 0.0F, 0.0F, 0.0873F));

        head.addOrReplaceChild("lid1_cut",
                CubeListBuilder.create()
                        .texOffs(28, 25).addBox(-1.5F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.34F)),
                PartPose.offsetAndRotation(1.36F, -3.55F, -3.12F, 0.3316F, 0.0F, 0.0873F));

        head.addOrReplaceChild("cheek1_cut",
                CubeListBuilder.create()
                        .texOffs(36, 25).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.16F)),
                PartPose.offsetAndRotation(2.13F, -1.61F, -2.21F, 0.0F, -0.384F, 0.0F));

        head.addOrReplaceChild("ear1_cut",
                CubeListBuilder.create()
                        .texOffs(44, 25).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.07F)),
                PartPose.offsetAndRotation(3.0F, -2.36F, -0.16F, 0.0F, 0.0F, 0.1571F));

        PartDefinition arm_left = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(96, 46).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(-0.04F)),
                PartPose.offset(3.6F, -6.0F, 0.0F));

        PartDefinition fore_left = arm_left.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(104, 46).addBox(-1.0F, -0.54F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.18F)),
                PartPose.offset(0.0F, 4.0F, 0.0F));

        fore_left.addOrReplaceChild("hand1_cut",
                CubeListBuilder.create()
                        .texOffs(112, 46).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.32F)),
                PartPose.offsetAndRotation(0.0F, 3.96F, -0.1F, -0.2094F, 0.0F, 0.1222F));

        fore_left.addOrReplaceChild("thumb1_cut",
                CubeListBuilder.create()
                        .texOffs(120, 46).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.19F)),
                PartPose.offsetAndRotation(-0.46F, 3.53F, -0.79F, -0.384F, 0.0F, 0.0F));

        arm_left.addOrReplaceChild("sleeve1_cut",
                CubeListBuilder.create()
                        .texOffs(84, 46).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.19F)),
                PartPose.offsetAndRotation(0.0F, 0.02F, 0.0F, 0.0F, 0.0F, -0.1571F));

        PartDefinition arm_right = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(108, 34).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(-0.04F)),
                PartPose.offset(-3.6F, -6.0F, 0.0F));

        PartDefinition fore_right = arm_right.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(116, 34).addBox(-1.0F, -0.54F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.18F)),
                PartPose.offset(0.0F, 4.0F, 0.0F));

        fore_right.addOrReplaceChild("hand_1_cut",
                CubeListBuilder.create()
                        .texOffs(0, 46).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.32F)),
                PartPose.offsetAndRotation(0.0F, 3.96F, -0.1F, -0.2094F, 0.0F, -0.1222F));

        fore_right.addOrReplaceChild("thumb_1_cut",
                CubeListBuilder.create()
                        .texOffs(8, 46).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.19F)),
                PartPose.offsetAndRotation(0.46F, 3.53F, -0.79F, -0.384F, 0.0F, 0.0F));

        arm_right.addOrReplaceChild("sleeve_1_cut",
                CubeListBuilder.create()
                        .texOffs(96, 34).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.19F)),
                PartPose.offsetAndRotation(0.0F, 0.02F, 0.0F, 0.0F, 0.0F, 0.1571F));

        torso.addOrReplaceChild("cracks",
                CubeListBuilder.create()
                        .texOffs(72, 59).addBox(-3.0F, -6.75F, -2.0F, 6.0F, 7.0F, 4.0F, new CubeDeformation(-0.12F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        torso.addOrReplaceChild("shaft",
                CubeListBuilder.create()
                        .texOffs(120, 59).addBox(-0.5F, -22.0F, -0.5F, 1.0F, 22.0F, 1.0F, new CubeDeformation(-0.12F))
                        .texOffs(0, 82).addBox(-1.5F, -24.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(-0.23F))
                        .texOffs(8, 82).addBox(-0.5F, -24.0F, -1.5F, 1.0F, 6.0F, 3.0F, new CubeDeformation(-0.23F)),
                PartPose.offsetAndRotation(0.5F, -5.0F, 0.0F, -0.17453F, 0.0F, 0.10472F));

        PartDefinition leg_left = body.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(0, 59).addBox(-1.5F, -0.61F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(-0.29F))
                        .texOffs(12, 59).addBox(-1.79F, -0.59F, -2.5F, 4.0F, 8.0F, 5.0F, new CubeDeformation(-0.22F)),
                PartPose.offset(1.6F, -11.0F, 0.0F));

        PartDefinition shin_left = leg_left.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(30, 59).addBox(-1.0F, -0.33F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(-0.06F))
                        .texOffs(38, 59).addBox(-1.5F, -0.95F, -1.27F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.37F))
                        .texOffs(50, 59).addBox(-1.0F, 3.77F, -2.69F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.08F)),
                PartPose.offset(0.0F, 5.0F, 0.0F));

        shin_left.addOrReplaceChild("arch1_cut",
                CubeListBuilder.create()
                        .texOffs(62, 59).addBox(-1.0F, -0.5F, -1.5F, 2.0F, 1.0F, 3.0F, new CubeDeformation(-0.09F)),
                PartPose.offsetAndRotation(0.0F, 3.81F, -0.61F, 0.3316F, 0.0F, 0.0F));

        PartDefinition leg_right = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(12, 46).addBox(-1.5F, -0.61F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(-0.29F))
                        .texOffs(24, 46).addBox(-2.21F, -0.59F, -2.5F, 4.0F, 8.0F, 5.0F, new CubeDeformation(-0.22F)),
                PartPose.offset(-1.6F, -11.0F, 0.0F));

        PartDefinition shin_right = leg_right.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(42, 46).addBox(-1.0F, -0.33F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(-0.06F))
                        .texOffs(50, 46).addBox(-1.5F, -0.95F, -1.27F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.37F))
                        .texOffs(62, 46).addBox(-1.0F, 3.77F, -2.69F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.08F)),
                PartPose.offset(0.0F, 5.0F, 0.0F));

        shin_right.addOrReplaceChild("arch_1_cut",
                CubeListBuilder.create()
                        .texOffs(74, 46).addBox(-1.0F, -0.5F, -1.5F, 2.0F, 1.0F, 3.0F, new CubeDeformation(-0.09F)),
                PartPose.offsetAndRotation(0.0F, 3.81F, -0.61F, 0.3316F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
