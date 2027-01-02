package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WormwoodModel extends EntityModel<LivingEntityRenderState> {
    public WormwoodModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition spike = root.addOrReplaceChild("spike", CubeListBuilder.create()
                .texOffs(0, 41).addBox(-5.0F, -29.0F, -5.0F, 10.0F, 2.0F, 10.0F)
                .texOffs(0, 107).addBox(-3.5F, -27.2F, -3.5F, 7.0F, 2.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        spike.addOrReplaceChild("forge0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -3.5F, -4.0F, 8.0F, 7.0F, 8.0F),
                PartPose.offsetAndRotation(1.45F, -3.4F, 0.4F, 0.06981F, 0.05236F, 0.12217F));
        spike.addOrReplaceChild("forge1", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 6.0F, 7.0F),
                PartPose.offsetAndRotation(1.87F, -8.4F, 0.25F, 0.06981F, 0.33161F, -0.06981F));
        spike.addOrReplaceChild("forge2", CubeListBuilder.create()
                .texOffs(0, 53).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F),
                PartPose.offsetAndRotation(1.12F, -13.0F, 0.0F, 0.06981F, 0.64577F, -0.24435F));
        spike.addOrReplaceChild("forge3", CubeListBuilder.create()
                .texOffs(0, 65).addBox(-2.5F, -3.0F, -2.5F, 5.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(-0.16F, -17.6F, -0.33F, 0.06981F, 0.97738F, -0.2618F));
        spike.addOrReplaceChild("forge4", CubeListBuilder.create()
                .texOffs(0, 116).addBox(-2.0F, -2.5F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(-0.85F, -21.35F, -0.4F, 0.06981F, 1.32645F, -0.03491F));
        spike.addOrReplaceChild("forge5", CubeListBuilder.create()
                .texOffs(4, 76).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-0.48F, -24.5F, -0.18F, 0.06981F, 1.71042F, 0.24435F));
        spike.addOrReplaceChild("claw0", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-1.0F, -10.0F, 4.8F, 2.0F, 11.0F, 2.0F)
                .texOffs(20, 65).addBox(-0.5F, -12.0F, 4.2F, 1.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -28.0F, 0.0F, 0.0F, 0.57596F, 0.0F));
        spike.addOrReplaceChild("claw1", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-1.0F, -10.0F, 4.8F, 2.0F, 11.0F, 2.0F)
                .texOffs(20, 65).addBox(-0.5F, -12.0F, 4.2F, 1.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -28.0F, 0.0F, 0.0F, 2.14675F, 0.0F));
        spike.addOrReplaceChild("claw2", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-1.0F, -10.0F, 4.8F, 2.0F, 11.0F, 2.0F)
                .texOffs(20, 65).addBox(-0.5F, -12.0F, 4.2F, 1.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -28.0F, 0.0F, 0.0F, 3.71755F, 0.0F));
        spike.addOrReplaceChild("claw3", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-1.0F, -10.0F, 4.8F, 2.0F, 11.0F, 2.0F)
                .texOffs(20, 65).addBox(-0.5F, -12.0F, 4.2F, 1.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -28.0F, 0.0F, 0.0F, 5.28835F, 0.0F));
        PartDefinition star = spike.addOrReplaceChild("star", CubeListBuilder.create()
                .texOffs(20, 83).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -34.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        star.addOrReplaceChild("rays", CubeListBuilder.create()
                .texOffs(0, 76).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 10.0F, 1.0F)
                .texOffs(0, 125).addBox(-4.5F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F)
                .texOffs(0, 87).addBox(-0.5F, -0.5F, -4.5F, 1.0F, 1.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7854F));
        PartDefinition bearing0 = root.addOrReplaceChild("bearing0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.64577F, 0.0F));
        bearing0.addOrReplaceChild("soil0", CubeListBuilder.create()
                .texOffs(0, 97).addBox(-3.0F, -3.0F, -1.0F, 6.0F, 4.0F, 6.0F)
                .texOffs(16, 76).addBox(-2.0F, -5.0F, -1.2F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -1.22F, 2.0F, -0.27925F, 0.0F, 0.0F));
        bearing0.addOrReplaceChild("stake0", CubeListBuilder.create()
                .texOffs(8, 28).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -1.65F, 22.0F, 0.24435F, 0.0F, 0.12217F));
        bearing0.addOrReplaceChild("chain0", CubeListBuilder.create()
                .texOffs(16, 116).addBox(-0.5F, -4.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -7.0F, -0.5F, 3.0F, 4.0F, 1.0F)
                .texOffs(16, 116).addBox(-0.5F, -10.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -13.0F, -0.5F, 3.0F, 4.0F, 1.0F)
                .texOffs(16, 116).addBox(-0.5F, -16.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -19.0F, -0.5F, 3.0F, 4.0F, 1.0F)
                .texOffs(16, 116).addBox(-0.5F, -22.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -25.0F, -0.5F, 3.0F, 4.0F, 1.0F)
                .texOffs(16, 116).addBox(-0.5F, -28.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -31.0F, -0.5F, 3.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.65F, 22.0F, 0.60563F, 0.0F, 0.0F));
        PartDefinition bearing1 = root.addOrReplaceChild("bearing1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 2.74017F, 0.0F));
        bearing1.addOrReplaceChild("soil1", CubeListBuilder.create()
                .texOffs(0, 97).addBox(-3.0F, -3.0F, -1.0F, 6.0F, 4.0F, 6.0F)
                .texOffs(16, 76).addBox(-2.0F, -5.0F, -1.2F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -1.22F, 2.0F, -0.27925F, 0.0F, 0.0F));
        bearing1.addOrReplaceChild("stake1", CubeListBuilder.create()
                .texOffs(8, 28).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -1.65F, 22.0F, 0.24435F, 0.0F, 0.12217F));
        bearing1.addOrReplaceChild("chain1", CubeListBuilder.create()
                .texOffs(16, 116).addBox(-0.5F, -4.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -7.0F, -0.5F, 3.0F, 4.0F, 1.0F)
                .texOffs(16, 116).addBox(-0.5F, -10.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -13.0F, -0.5F, 3.0F, 4.0F, 1.0F)
                .texOffs(16, 116).addBox(-0.5F, -16.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -19.0F, -0.5F, 3.0F, 4.0F, 1.0F)
                .texOffs(16, 116).addBox(-0.5F, -22.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -25.0F, -0.5F, 3.0F, 4.0F, 1.0F)
                .texOffs(16, 116).addBox(-0.5F, -28.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -31.0F, -0.5F, 3.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.65F, 22.0F, 0.60563F, 0.0F, 0.0F));
        PartDefinition bearing2 = root.addOrReplaceChild("bearing2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 4.83456F, 0.0F));
        bearing2.addOrReplaceChild("soil2", CubeListBuilder.create()
                .texOffs(0, 97).addBox(-3.0F, -3.0F, -1.0F, 6.0F, 4.0F, 6.0F)
                .texOffs(16, 76).addBox(-2.0F, -5.0F, -1.2F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -1.22F, 2.0F, -0.27925F, 0.0F, 0.0F));
        bearing2.addOrReplaceChild("stake2", CubeListBuilder.create()
                .texOffs(8, 28).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -1.65F, 22.0F, 0.24435F, 0.0F, 0.12217F));
        bearing2.addOrReplaceChild("chain2", CubeListBuilder.create()
                .texOffs(16, 116).addBox(-0.5F, -4.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -7.0F, -0.5F, 3.0F, 4.0F, 1.0F)
                .texOffs(16, 116).addBox(-0.5F, -10.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -13.0F, -0.5F, 3.0F, 4.0F, 1.0F)
                .texOffs(16, 116).addBox(-0.5F, -16.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -19.0F, -0.5F, 3.0F, 4.0F, 1.0F)
                .texOffs(16, 116).addBox(-0.5F, -22.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -25.0F, -0.5F, 3.0F, 4.0F, 1.0F)
                .texOffs(16, 116).addBox(-0.5F, -28.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(8, 36).addBox(-1.5F, -31.0F, -0.5F, 3.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.65F, 22.0F, 0.60563F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
