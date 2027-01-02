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
                .texOffs(0, 0).addBox(-3.6F, 3F, -2.35F, 7F, 34F, 5F)
                .texOffs(24, 0).addBox(-3.1F, 31F, -3.1F, 6F, 18F, 6F)
                .texOffs(48, 0).addBox(-4F, 36F, -4F, 8F, 9F, 8F)
                .texOffs(80, 0).addBox(-2F, 39F, -5.6F, 5F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, -1.117011F));
        PartDefinition elbow = forearm.addOrReplaceChild("elbow", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-5F, -5F, -4.5F, 10F, 11F, 9F)
                .texOffs(134, 0).addBox(-7F, -2F, -3.3F, 5F, 6F, 7F)
                .texOffs(158, 0).addBox(1F, -1.15F, -5.25F, 5F, 7F, 10F),
                PartPose.offsetAndRotation(-1F, 1F, 0F, 0.087266F, -0.15708F, -0.314159F));
        PartDefinition ulna = forearm.addOrReplaceChild("ulna", CubeListBuilder.create()
                .texOffs(188, 0).addBox(-2F, 0F, -3.8F, 4F, 33F, 8F)
                .texOffs(212, 0).addBox(-2.8F, -0.15F, -4.4F, 5F, 8F, 9F),
                PartPose.offsetAndRotation(-4.2F, 3F, 0F, 0.0F, -0.069813F, -0.069813F));
        PartDefinition radius = forearm.addOrReplaceChild("radius", CubeListBuilder.create()
                .texOffs(0, 41).addBox(-1.8F, 0F, -3.75F, 4F, 32F, 7F)
                .texOffs(22, 41).addBox(-2.5F, 26F, -4.15F, 5F, 7F, 8F),
                PartPose.offsetAndRotation(4.6F, 4F, 0F, 0.0F, 0.10472F, 0.087266F));
        PartDefinition flexor = forearm.addOrReplaceChild("flexor", CubeListBuilder.create()
                .texOffs(48, 41).addBox(-2.6F, 0F, -4.8F, 6F, 13F, 10F)
                .texOffs(80, 41).addBox(-2F, 11F, -4.2F, 5F, 9F, 9F),
                PartPose.offsetAndRotation(3.8F, 4F, 0F, -0.017453F, 0.069813F, 0.15708F));
        PartDefinition extensor = forearm.addOrReplaceChild("extensor", CubeListBuilder.create()
                .texOffs(108, 41).addBox(-2.9F, 0F, -4.7F, 5F, 12F, 10F),
                PartPose.offsetAndRotation(-3.6F, 6F, 0F, -0.034907F, 0.087266F, -0.10472F));
        PartDefinition outer_cord = forearm.addOrReplaceChild("outer_cord", CubeListBuilder.create()
                .texOffs(138, 41).addBox(-0.6F, 0F, -0.6F, 1F, 24F, 2F),
                PartPose.offsetAndRotation(-3F, 13F, -4.55F, 0.034907F, 0.0F, -0.087266F));
        PartDefinition inner_cord = forearm.addOrReplaceChild("inner_cord", CubeListBuilder.create()
                .texOffs(138, 41).addBox(-0.6F, 0F, -0.6F, 1F, 24F, 2F),
                PartPose.offsetAndRotation(3.6F, 14F, -4.4F, 0.034907F, 0.0F, 0.069813F));
        PartDefinition styloid = forearm.addOrReplaceChild("styloid", CubeListBuilder.create()
                .texOffs(144, 41).addBox(-2F, -2F, -3F, 4F, 5F, 6F),
                PartPose.offsetAndRotation(-2.6F, 45F, -0.6F, -0.139626F, 0.191986F, 0.296706F));
        PartDefinition binding = forearm.addOrReplaceChild("binding", CubeListBuilder.create()
                .texOffs(164, 41).addBox(-4.45F, -2F, -4.5F, 9F, 4F, 9F),
                PartPose.offsetAndRotation(0F, 40F, 0F, 0.05236F, 0.0F, 0.174533F));
        PartDefinition fray = forearm.addOrReplaceChild("fray", CubeListBuilder.create()
                .texOffs(200, 41).addBox(-1F, -1F, -0.9F, 3F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 41F, -5.3F, -0.296706F, 0.0F, 0.331613F));
        PartDefinition level = forearm.addOrReplaceChild("level", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 48F, 0F, 0.0F, 0.0F, 1.117011F));
        PartDefinition palm = level.addOrReplaceChild("palm", CubeListBuilder.create()
                .texOffs(208, 41).addBox(-0.8F, -6F, -2.15F, 8F, 12F, 6F)
                .texOffs(236, 41).addBox(5.6F, -7.07F, -1.7F, 5F, 14F, 5F)
                .texOffs(0, 80).addBox(0.4F, -5.6F, -3.55F, 5F, 7F, 4F)
                .texOffs(18, 80).addBox(2.25F, 3.72F, -7.4F, 4F, 3F, 7F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition finger_1 = palm.addOrReplaceChild("finger_1", CubeListBuilder.create()
                .texOffs(40, 80).addBox(-0.24F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.09F)),
                PartPose.offsetAndRotation(10F, -5.22F, 0F, 0.0F, 1.448623F, 0.0F));
        PartDefinition finger_1_middle = finger_1.addOrReplaceChild("finger_1_middle", CubeListBuilder.create()
                .texOffs(40, 80).addBox(-0.24F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.025F)),
                PartPose.offsetAndRotation(5F, 0F, 0F, 0.0F, 0.523599F, 0.0F));
        PartDefinition finger_1_tip = finger_1_middle.addOrReplaceChild("finger_1_tip", CubeListBuilder.create()
                .texOffs(56, 80).addBox(-0.7F, -1.5F, -1.5F, 6F, 3F, 3F, new CubeDeformation(-0.05F))
                .texOffs(74, 80).addBox(1.93F, -1F, 1.16F, 3F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(5.02F, 0F, 0F, 0.0F, 0.680678F, 0.0F));
        PartDefinition finger_2 = palm.addOrReplaceChild("finger_2", CubeListBuilder.create()
                .texOffs(40, 80).addBox(-0.24F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.09F)),
                PartPose.offsetAndRotation(10F, -1.74F, 0F, 0.0F, 1.466077F, 0.0F));
        PartDefinition finger_2_middle = finger_2.addOrReplaceChild("finger_2_middle", CubeListBuilder.create()
                .texOffs(40, 80).addBox(-0.24F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.025F)),
                PartPose.offsetAndRotation(5F, 0F, 0F, 0.0F, 0.453786F, 0.0F));
        PartDefinition finger_2_tip = finger_2_middle.addOrReplaceChild("finger_2_tip", CubeListBuilder.create()
                .texOffs(56, 80).addBox(-0.7F, -1.5F, -1.5F, 6F, 3F, 3F, new CubeDeformation(-0.05F))
                .texOffs(74, 80).addBox(1.93F, -1F, 1.16F, 3F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(5.02F, 0F, 0F, 0.0F, 0.715585F, 0.0F));
        PartDefinition finger_3 = palm.addOrReplaceChild("finger_3", CubeListBuilder.create()
                .texOffs(40, 80).addBox(-0.24F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.09F)),
                PartPose.offsetAndRotation(10F, 1.74F, 0F, 0.0F, 0.244346F, 0.0F));
        PartDefinition finger_3_middle = finger_3.addOrReplaceChild("finger_3_middle", CubeListBuilder.create()
                .texOffs(40, 80).addBox(-0.24F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.025F)),
                PartPose.offsetAndRotation(5F, 0F, 0F, 0.0F, 0.314159F, 0.0F));
        PartDefinition finger_3_tip = finger_3_middle.addOrReplaceChild("finger_3_tip", CubeListBuilder.create()
                .texOffs(56, 80).addBox(-0.7F, -1.5F, -1.5F, 6F, 3F, 3F, new CubeDeformation(-0.05F))
                .texOffs(74, 80).addBox(1.93F, -1F, 1.16F, 3F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(5.02F, 0F, 0F, 0.0F, 0.261799F, 0.0F));
        PartDefinition finger_4 = palm.addOrReplaceChild("finger_4", CubeListBuilder.create()
                .texOffs(40, 80).addBox(-0.24F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.09F)),
                PartPose.offsetAndRotation(10F, 5.22F, 0F, 0.0F, 0.034907F, 0.0F));
        PartDefinition finger_4_middle = finger_4.addOrReplaceChild("finger_4_middle", CubeListBuilder.create()
                .texOffs(40, 80).addBox(-0.24F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.025F)),
                PartPose.offsetAndRotation(5F, 0F, 0F, 0.0F, 0.314159F, 0.0F));
        PartDefinition finger_4_tip = finger_4_middle.addOrReplaceChild("finger_4_tip", CubeListBuilder.create()
                .texOffs(56, 80).addBox(-0.7F, -1.5F, -1.5F, 6F, 3F, 3F, new CubeDeformation(-0.05F))
                .texOffs(74, 80).addBox(1.93F, -1F, 1.16F, 3F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(5.02F, 0F, 0F, 0.0F, 0.331613F, 0.0F));
        PartDefinition thumb = palm.addOrReplaceChild("thumb", CubeListBuilder.create()
                .texOffs(82, 80).addBox(-0.24F, -1.5F, -1.5F, 4F, 3F, 3F, new CubeDeformation(0.09F)),
                PartPose.offsetAndRotation(2F, -1.25F, -2.5F, 0.0F, 1.53589F, 0.0F));
        PartDefinition thumb_middle = thumb.addOrReplaceChild("thumb_middle", CubeListBuilder.create()
                .texOffs(82, 80).addBox(-0.24F, -1.5F, -1.5F, 4F, 3F, 3F, new CubeDeformation(0.025F)),
                PartPose.offsetAndRotation(4F, 0F, 0F, 0.0F, 0.191986F, 0.0F));
        PartDefinition thumb_tip = thumb_middle.addOrReplaceChild("thumb_tip", CubeListBuilder.create()
                .texOffs(96, 80).addBox(-0.7F, -1.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(-0.05F))
                .texOffs(74, 80).addBox(0.93F, -1F, 1.16F, 3F, 2F, 1F, new CubeDeformation(-0.12F)),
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
        PartDefinition pendulum = bail.addOrReplaceChild("pendulum", CubeListBuilder.create(),
                PartPose.offsetAndRotation(9.5F, -6.8F, -5.9F, 0.0F, 0.0F, 0.0F));
        PartDefinition lamp = pendulum.addOrReplaceChild("lamp", CubeListBuilder.create()
                .texOffs(112, 80).addBox(-2.5F, 0.57F, -2F, 5F, 5F, 4F)
                .texOffs(130, 80).addBox(-3F, -0.37F, -2.5F, 6F, 1F, 5F, new CubeDeformation(-0.06F))
                .texOffs(152, 80).addBox(-3F, 5.34F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.05F))
                .texOffs(174, 80).addBox(-2.5F, 5.9F, -2F, 5F, 1F, 4F)
                .texOffs(192, 80).addBox(-4F, -7.75F, -0.5F, 8F, 1F, 1F, new CubeDeformation(0.04F))
                .texOffs(210, 80).addBox(-3.79F, -7.19F, -0.48F, 1F, 8F, 1F, new CubeDeformation(0.025F))
                .texOffs(210, 80).addBox(2.79F, -7.19F, -0.48F, 1F, 8F, 1F, new CubeDeformation(0.025F))
                .texOffs(214, 80).addBox(-3F, -1.2F, -2.56F, 1F, 7F, 1F, new CubeDeformation(-0.08F))
                .texOffs(214, 80).addBox(-3F, -1.2F, 1.56F, 1F, 7F, 1F, new CubeDeformation(-0.08F))
                .texOffs(214, 80).addBox(2F, -1.2F, -2.56F, 1F, 7F, 1F, new CubeDeformation(-0.08F))
                .texOffs(214, 80).addBox(2F, -1.2F, 1.56F, 1F, 7F, 1F, new CubeDeformation(-0.08F)),
                PartPose.offsetAndRotation(0F, 6.8F, 0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
