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

public class LampHandModel extends EntityModel<LivingEntityRenderState> {
    public LampHandModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition reach = root.addOrReplaceChild("reach", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition forearm = reach.addOrReplaceChild("forearm", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6F, 0F, -5.5F, 12F, 15F, 11F)
                .texOffs(46, 0).addBox(-5.45F, 14F, -5F, 11F, 12F, 10F)
                .texOffs(88, 0).addBox(-4.9F, 25F, -4.45F, 10F, 11F, 9F)
                .texOffs(126, 0).addBox(-4.1F, 35F, -4F, 8F, 14F, 8F)
                .texOffs(158, 0).addBox(-3F, 20F, -5.35F, 3F, 12F, 2F)
                .texOffs(168, 0).addBox(1F, 29F, -4.7F, 2F, 10F, 2F)
                .texOffs(176, 0).addBox(-5F, 36F, -5F, 10F, 9F, 10F)
                .texOffs(216, 0).addBox(-2F, 39F, -6.45F, 5F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, -1.117011F));
        PartDefinition binding = forearm.addOrReplaceChild("binding", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-5.45F, -2F, -5.5F, 11F, 4F, 11F),
                PartPose.offsetAndRotation(0F, 40F, 0F, 0.05236F, 0.0F, 0.174533F));
        PartDefinition fray = forearm.addOrReplaceChild("fray", CubeListBuilder.create()
                .texOffs(44, 26).addBox(-1F, -1F, -0.9F, 3F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 41F, -6F, -0.296706F, 0.0F, 0.331613F));
        PartDefinition level = forearm.addOrReplaceChild("level", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 48F, 0F, 0.0F, 0.0F, 1.117011F));
        PartDefinition palm = level.addOrReplaceChild("palm", CubeListBuilder.create()
                .texOffs(52, 26).addBox(-0.8F, -6F, -2.15F, 8F, 12F, 6F)
                .texOffs(80, 26).addBox(5.6F, -7.07F, -1.7F, 5F, 14F, 5F)
                .texOffs(100, 26).addBox(0.4F, -5.6F, -3.55F, 5F, 7F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition finger_1 = palm.addOrReplaceChild("finger_1", CubeListBuilder.create()
                .texOffs(118, 26).addBox(-0.32F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.09F)),
                PartPose.offsetAndRotation(10F, -5.22F, 0F, 0.0F, 1.553343F, 0.0F));
        PartDefinition finger_1_middle = finger_1.addOrReplaceChild("finger_1_middle", CubeListBuilder.create()
                .texOffs(118, 26).addBox(-0.32F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.14F)),
                PartPose.offsetAndRotation(5F, 0F, 0F, 0.0F, 0.226893F, 0.0F));
        PartDefinition finger_1_tip = finger_1_middle.addOrReplaceChild("finger_1_tip", CubeListBuilder.create()
                .texOffs(134, 26).addBox(-0.7F, -1.5F, -1.5F, 6F, 3F, 3F, new CubeDeformation(-0.05F))
                .texOffs(152, 26).addBox(1.93F, -1F, 1.16F, 3F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(5.02F, 0F, 0F, 0.0F, 0.767945F, 0.0F));
        PartDefinition finger_2 = palm.addOrReplaceChild("finger_2", CubeListBuilder.create()
                .texOffs(118, 26).addBox(-0.32F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.09F)),
                PartPose.offsetAndRotation(10F, -1.74F, 0F, 0.0F, 0.174533F, 0.0F));
        PartDefinition finger_2_middle = finger_2.addOrReplaceChild("finger_2_middle", CubeListBuilder.create()
                .texOffs(118, 26).addBox(-0.32F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.14F)),
                PartPose.offsetAndRotation(5F, 0F, 0F, 0.0F, 0.296706F, 0.0F));
        PartDefinition finger_2_tip = finger_2_middle.addOrReplaceChild("finger_2_tip", CubeListBuilder.create()
                .texOffs(134, 26).addBox(-0.7F, -1.5F, -1.5F, 6F, 3F, 3F, new CubeDeformation(-0.05F))
                .texOffs(152, 26).addBox(1.93F, -1F, 1.16F, 3F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(5.02F, 0F, 0F, 0.0F, 0.401426F, 0.0F));
        PartDefinition finger_3 = palm.addOrReplaceChild("finger_3", CubeListBuilder.create()
                .texOffs(118, 26).addBox(-0.32F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.09F)),
                PartPose.offsetAndRotation(10F, 1.74F, 0F, 0.0F, 0.069813F, 0.0F));
        PartDefinition finger_3_middle = finger_3.addOrReplaceChild("finger_3_middle", CubeListBuilder.create()
                .texOffs(118, 26).addBox(-0.32F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.14F)),
                PartPose.offsetAndRotation(5F, 0F, 0F, 0.0F, 0.314159F, 0.0F));
        PartDefinition finger_3_tip = finger_3_middle.addOrReplaceChild("finger_3_tip", CubeListBuilder.create()
                .texOffs(134, 26).addBox(-0.7F, -1.5F, -1.5F, 6F, 3F, 3F, new CubeDeformation(-0.05F))
                .texOffs(152, 26).addBox(1.93F, -1F, 1.16F, 3F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(5.02F, 0F, 0F, 0.0F, 0.453786F, 0.0F));
        PartDefinition finger_4 = palm.addOrReplaceChild("finger_4", CubeListBuilder.create()
                .texOffs(118, 26).addBox(-0.32F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.09F)),
                PartPose.offsetAndRotation(10F, 5.22F, 0F, 0.0F, -0.087266F, 0.0F));
        PartDefinition finger_4_middle = finger_4.addOrReplaceChild("finger_4_middle", CubeListBuilder.create()
                .texOffs(118, 26).addBox(-0.32F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.14F)),
                PartPose.offsetAndRotation(5F, 0F, 0F, 0.0F, 0.418879F, 0.0F));
        PartDefinition finger_4_tip = finger_4_middle.addOrReplaceChild("finger_4_tip", CubeListBuilder.create()
                .texOffs(134, 26).addBox(-0.7F, -1.5F, -1.5F, 6F, 3F, 3F, new CubeDeformation(-0.05F))
                .texOffs(152, 26).addBox(1.93F, -1F, 1.16F, 3F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(5.02F, 0F, 0F, 0.0F, 0.488692F, 0.0F));
        PartDefinition thumb = palm.addOrReplaceChild("thumb", CubeListBuilder.create()
                .texOffs(160, 26).addBox(-0.32F, -1.5F, -1.5F, 4F, 3F, 3F, new CubeDeformation(0.09F)),
                PartPose.offsetAndRotation(2F, -1.25F, -2.5F, 0.0F, 1.53589F, 0.0F));
        PartDefinition thumb_middle = thumb.addOrReplaceChild("thumb_middle", CubeListBuilder.create()
                .texOffs(160, 26).addBox(-0.32F, -1.5F, -1.5F, 4F, 3F, 3F, new CubeDeformation(0.14F)),
                PartPose.offsetAndRotation(4F, 0F, 0F, 0.0F, 0.191986F, 0.0F));
        PartDefinition thumb_tip = thumb_middle.addOrReplaceChild("thumb_tip", CubeListBuilder.create()
                .texOffs(174, 26).addBox(-0.7F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(-0.05F))
                .texOffs(152, 26).addBox(0.93F, -1F, 1.16F, 3F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(4.02F, 0F, 0F, 0.0F, 0.366519F, 0.0F));

        // Follow the same arc until release, then keep the lamp on the floor.
        PartDefinition carrier = root.addOrReplaceChild("carrier", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition swing = carrier.addOrReplaceChild("swing", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, -1.117011F));
        PartDefinition upright = swing.addOrReplaceChild("upright", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 48F, 0F, 0.0F, 0.0F, 1.117011F));
        PartDefinition bail = upright.addOrReplaceChild("bail", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition lamp = bail.addOrReplaceChild("lamp", CubeListBuilder.create()
                .texOffs(190, 26).addBox(-2.5F, -1F, -2F, 5F, 6F, 4F)
                .texOffs(208, 26).addBox(-3F, -2.1F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.09F))
                .texOffs(208, 26).addBox(-3F, 5F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.08F))
                .texOffs(230, 26).addBox(-2.5F, 5.9F, -2F, 5F, 1F, 4F)
                .texOffs(0, 45).addBox(-2F, -2.9F, -1.5F, 4F, 1F, 3F)
                .texOffs(14, 45).addBox(-3.5F, -7.75F, -0.5F, 7F, 1F, 1F, new CubeDeformation(0.04F))
                .texOffs(30, 45).addBox(-3.49F, -7.27F, -0.48F, 1F, 5F, 1F, new CubeDeformation(0.025F))
                .texOffs(30, 45).addBox(2.49F, -7.27F, -0.48F, 1F, 5F, 1F, new CubeDeformation(0.025F))
                .texOffs(34, 45).addBox(-3F, -1.2F, -2.56F, 1F, 7F, 1F, new CubeDeformation(-0.08F))
                .texOffs(34, 45).addBox(-3F, -1.2F, 1.56F, 1F, 7F, 1F, new CubeDeformation(-0.08F))
                .texOffs(34, 45).addBox(2F, -1.2F, -2.56F, 1F, 7F, 1F, new CubeDeformation(-0.08F))
                .texOffs(34, 45).addBox(2F, -1.2F, 1.56F, 1F, 7F, 1F, new CubeDeformation(-0.08F)),
                PartPose.offsetAndRotation(9.5F, 0F, -5.9F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
