// Written by tools/sculpt.py from tools/creatures/beasts.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It cries out when a statue stirs. */
public class PeacockModel extends EntityModel<LivingEntityRenderState> {
    public PeacockModel(ModelPart root) {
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
                        .texOffs(12, 23).addBox(-3F, -4F, -4F, 6F, 6F, 8F)
                        .texOffs(0, 43).addBox(-2.5F, -4F, 3F, 5F, 5F, 4F)
                        .texOffs(92, 23).addBox(-3.5F, -3F, -2F, 7F, 4F, 7F),
                PartPose.offset(0F, -10F, 0F));
        PartDefinition neck = trunk.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(80, 23).addBox(-1.5F, -8F, -2F, 3F, 9F, 3F)
                        .texOffs(18, 43).addBox(-2F, -2F, -2.5F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(0F, -2F, -3F, 0.20944F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(34, 43).addBox(-1.5F, -3F, -3F, 3F, 3F, 4F)
                        .texOffs(94, 43).addBox(-0.5F, -1.5F, -5F, 1F, 1F, 2F)
                        .texOffs(120, 23).addBox(-1F, -6F, -0.5F, 1F, 3F, 1F)
                        .texOffs(124, 23).addBox(0F, -6F, -1.5F, 1F, 3F, 1F)
                        .texOffs(66, 43).addBox(1F, -6F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -7F, -0.5F, -0.20944F, 0F, 0F));
        head.addOrReplaceChild("beak",
                CubeListBuilder.create()
                        .texOffs(100, 43).addBox(-0.5F, 0F, -1.6F, 1F, 1F, 2F),
                PartPose.offset(0F, -0.6F, -3F));
        trunk.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(40, 23).addBox(-0.5F, 0F, 0F, 1F, 5F, 9F),
                PartPose.offset(3.5F, -3F, -2F));
        trunk.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(120, 0).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F)
                        .texOffs(70, 43).addBox(-1.5F, 7F, -2.5F, 3F, 1F, 3F),
                PartPose.offset(1.6F, 2F, 0F));
        trunk.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(60, 23).addBox(-0.5F, 0F, 0F, 1F, 5F, 9F),
                PartPose.offset(-3.5F, -3F, -2F));
        trunk.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(124, 0).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F)
                        .texOffs(82, 43).addBox(-1.5F, 7F, -2.5F, 3F, 1F, 3F),
                PartPose.offset(-1.6F, 2F, 0F));
        PartDefinition train = trunk.addOrReplaceChild("train",
                CubeListBuilder.create()
                        .texOffs(48, 43).addBox(-2F, -1F, 0F, 4F, 2F, 5F),
                PartPose.offset(0F, -3F, 6F));
        train.addOrReplaceChild("plume_0",
                CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-2F, -19F, 0F, 5F, 19F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 2F, -1.6406F, 0F, 0F));
        train.addOrReplaceChild("plume_1",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2F, -22F, 0.05F, 5F, 22F, 1F),
                PartPose.offsetAndRotation(0F, 0.02F, 2F, -1.6406F, 0F, 0F));
        train.addOrReplaceChild("plume_2",
                CubeListBuilder.create()
                        .texOffs(72, 0).addBox(-2F, -19F, 0.1F, 5F, 19F, 1F),
                PartPose.offsetAndRotation(0F, 0.04F, 2F, -1.6406F, 0F, 0F));
        train.addOrReplaceChild("plume_3",
                CubeListBuilder.create()
                        .texOffs(12, 0).addBox(-2F, -22F, 0.15F, 5F, 22F, 1F),
                PartPose.offsetAndRotation(0F, 0.06F, 2F, -1.6406F, 0F, 0F));
        train.addOrReplaceChild("plume_4",
                CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-2F, -19F, 0.2F, 5F, 19F, 1F),
                PartPose.offsetAndRotation(0F, 0.08F, 2F, -1.6406F, 0F, 0F));
        train.addOrReplaceChild("plume_5",
                CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-2F, -22F, 0.25F, 5F, 22F, 1F),
                PartPose.offsetAndRotation(0F, 0.1F, 2F, -1.6406F, 0F, 0F));
        train.addOrReplaceChild("plume_6",
                CubeListBuilder.create()
                        .texOffs(96, 0).addBox(-2F, -19F, 0.3F, 5F, 19F, 1F),
                PartPose.offsetAndRotation(0F, 0.12F, 2F, -1.6406F, 0F, 0F));
        train.addOrReplaceChild("plume_7",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-2F, -22F, 0.35F, 5F, 22F, 1F),
                PartPose.offsetAndRotation(0F, 0.14F, 2F, -1.6406F, 0F, 0F));
        train.addOrReplaceChild("plume_8",
                CubeListBuilder.create()
                        .texOffs(108, 0).addBox(-2F, -19F, 0.4F, 5F, 19F, 1F),
                PartPose.offsetAndRotation(0F, 0.16F, 2F, -1.6406F, 0F, 0F));
        train.addOrReplaceChild("plume_9",
                CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-2F, -22F, 0.45F, 5F, 22F, 1F),
                PartPose.offsetAndRotation(0F, 0.18F, 2F, -1.6406F, 0F, 0F));
        train.addOrReplaceChild("plume_10",
                CubeListBuilder.create()
                        .texOffs(0, 23).addBox(-2F, -19F, 0.5F, 5F, 19F, 1F),
                PartPose.offsetAndRotation(0F, 0.2F, 2F, -1.6406F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
