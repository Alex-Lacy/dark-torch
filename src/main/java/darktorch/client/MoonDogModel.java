// Written by tools/sculpt.py from tools/creatures/folk.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Bold when the Moon is full. */
public class MoonDogModel extends EntityModel<LivingEntityRenderState> {
    public MoonDogModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3F, -4F, -8F, 6F, 9F, 8F)
                        .texOffs(66, 0).addBox(-2.5F, -4F, 0F, 5F, 6F, 9F)
                        .texOffs(28, 0).addBox(-2F, -5F, -7F, 4F, 2F, 15F),
                PartPose.offset(0F, -15F, 0F));
        PartDefinition neck = trunk.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(94, 0).addBox(-2F, -6F, -2F, 4F, 8F, 4F),
                PartPose.offsetAndRotation(0F, -2F, -7F, 0.5236F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(38, 17).addBox(-2.5F, -3F, -3F, 5F, 5F, 5F)
                        .texOffs(80, 29).addBox(-1.5F, -1F, -8F, 3F, 2F, 5F)
                        .texOffs(122, 29).addBox(-1F, -1.4F, -8.4F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -5F, -0.5F, -0.5236F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(96, 29).addBox(-1F, 0F, -4.6F, 2F, 1F, 5F),
                PartPose.offset(0F, 1F, -3F));
        neck.addOrReplaceChild("ray_0",
                CubeListBuilder.create()
                        .texOffs(32, 29).addBox(-1.5F, -9F, 0F, 3F, 7F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 1F, 0.10472F, 0F, 0F));
        neck.addOrReplaceChild("ray_1",
                CubeListBuilder.create()
                        .texOffs(70, 17).addBox(-1.5F, -10F, 0F, 3F, 8F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 1F, 0.10472F, 0F, 0.5236F));
        neck.addOrReplaceChild("ray_2",
                CubeListBuilder.create()
                        .texOffs(40, 29).addBox(-1.5F, -9F, 0F, 3F, 7F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 1F, 0.10472F, 0F, 1.0472F));
        neck.addOrReplaceChild("ray_3",
                CubeListBuilder.create()
                        .texOffs(78, 17).addBox(-1.5F, -10F, 0F, 3F, 8F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 1F, 0.10472F, 0F, 1.5708F));
        neck.addOrReplaceChild("ray_4",
                CubeListBuilder.create()
                        .texOffs(48, 29).addBox(-1.5F, -9F, 0F, 3F, 7F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 1F, 0.10472F, 0F, 2.0944F));
        neck.addOrReplaceChild("ray_5",
                CubeListBuilder.create()
                        .texOffs(86, 17).addBox(-1.5F, -10F, 0F, 3F, 8F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 1F, 0.10472F, 0F, 2.618F));
        neck.addOrReplaceChild("ray_6",
                CubeListBuilder.create()
                        .texOffs(56, 29).addBox(-1.5F, -9F, 0F, 3F, 7F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 1F, 0.10472F, 0F, 3.1416F));
        neck.addOrReplaceChild("ray_7",
                CubeListBuilder.create()
                        .texOffs(94, 17).addBox(-1.5F, -10F, 0F, 3F, 8F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 1F, 0.10472F, 0F, 3.6652F));
        neck.addOrReplaceChild("ray_8",
                CubeListBuilder.create()
                        .texOffs(64, 29).addBox(-1.5F, -9F, 0F, 3F, 7F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 1F, 0.10472F, 0F, 4.1888F));
        neck.addOrReplaceChild("ray_9",
                CubeListBuilder.create()
                        .texOffs(102, 17).addBox(-1.5F, -10F, 0F, 3F, 8F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 1F, 0.10472F, 0F, 4.7124F));
        neck.addOrReplaceChild("ray_10",
                CubeListBuilder.create()
                        .texOffs(72, 29).addBox(-1.5F, -9F, 0F, 3F, 7F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 1F, 0.10472F, 0F, 5.236F));
        neck.addOrReplaceChild("ray_11",
                CubeListBuilder.create()
                        .texOffs(110, 17).addBox(-1.5F, -10F, 0F, 3F, 8F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 1F, 0.10472F, 0F, 5.7596F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(110, 29).addBox(-1F, -5F, -0.5F, 2F, 5F, 1F),
                PartPose.offsetAndRotation(1.8F, -2.6F, 0.5F, -0.13963F, 0F, 0.20944F));
        PartDefinition legFrontLeft = trunk.addOrReplaceChild("leg_front_left",
                CubeListBuilder.create()
                        .texOffs(14, 17).addBox(-1.5F, -2F, -1.5F, 3F, 8F, 3F),
                PartPose.offset(2F, 2F, -6F));
        legFrontLeft.addOrReplaceChild("shin_front_left",
                CubeListBuilder.create()
                        .texOffs(118, 17).addBox(-1F, 0F, -1F, 2F, 7F, 2F)
                        .texOffs(0, 38).addBox(-1.5F, 6F, -2F, 3F, 1F, 3F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition legBackLeft = trunk.addOrReplaceChild("leg_back_left",
                CubeListBuilder.create()
                        .texOffs(110, 0).addBox(-1.5F, -2F, -2F, 3F, 8F, 4F),
                PartPose.offset(2F, 2F, 7F));
        legBackLeft.addOrReplaceChild("shin_back_left",
                CubeListBuilder.create()
                        .texOffs(0, 29).addBox(-1F, 0F, -1F, 2F, 7F, 2F)
                        .texOffs(12, 38).addBox(-1.5F, 6F, -2F, 3F, 1F, 3F),
                PartPose.offset(0F, 6F, 0F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(116, 29).addBox(-1F, -5F, -0.5F, 2F, 5F, 1F),
                PartPose.offsetAndRotation(-1.8F, -2.6F, 0.5F, -0.13963F, 0F, -0.20944F));
        PartDefinition legFrontRight = trunk.addOrReplaceChild("leg_front_right",
                CubeListBuilder.create()
                        .texOffs(26, 17).addBox(-1.5F, -2F, -1.5F, 3F, 8F, 3F),
                PartPose.offset(-2F, 2F, -6F));
        legFrontRight.addOrReplaceChild("shin_front_right",
                CubeListBuilder.create()
                        .texOffs(8, 29).addBox(-1F, 0F, -1F, 2F, 7F, 2F)
                        .texOffs(24, 38).addBox(-1.5F, 6F, -2F, 3F, 1F, 3F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition legBackRight = trunk.addOrReplaceChild("leg_back_right",
                CubeListBuilder.create()
                        .texOffs(0, 17).addBox(-1.5F, -2F, -2F, 3F, 8F, 4F),
                PartPose.offset(-2F, 2F, 7F));
        legBackRight.addOrReplaceChild("shin_back_right",
                CubeListBuilder.create()
                        .texOffs(16, 29).addBox(-1F, 0F, -1F, 2F, 7F, 2F)
                        .texOffs(36, 38).addBox(-1.5F, 6F, -2F, 3F, 1F, 3F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition tail = trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(24, 29).addBox(-1F, 0F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, -3F, 9F, 0.69813F, 0F, 0F));
        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(58, 17).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0.34907F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
