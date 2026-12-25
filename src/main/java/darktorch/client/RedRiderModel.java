package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class RedRiderModel extends EntityModel<LivingEntityRenderState> {
    public RedRiderModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Keep the spin above the body pitch so the hooves turn in the ground plane.
        PartDefinition turn = root.addOrReplaceChild("turn", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition horse = turn.addOrReplaceChild("horse", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-7.0F, -7.0F, -14.0F, 14.0F, 13.0F, 28.0F)
            .texOffs(60, 61).addBox(-6.0F, -5.5F, -16.0F, 12.0F, 10.0F, 5.0F)
            .texOffs(126, 41).addBox(-6.0F, -6.5F, 11.0F, 12.0F, 11.0F, 6.0F)
            .texOffs(100, 0).addBox(-7.5F, -7.3F, -6.0F, 15.0F, 15.0F, 17.0F)
            .texOffs(162, 41).addBox(-8.0F, -7.56F, -4.12F, 16.0F, 14.0F, 3.0F)
            .texOffs(212, 61).addBox(-6.0F, -9.1F, -4.0F, 12.0F, 3.0F, 10.0F)
            .texOffs(84, 101).addBox(-6.5F, -10.0F, 5.0F, 13.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition tail = horse.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(200, 41).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 11.0F, 5.0F),
            PartPose.offsetAndRotation(0.0F, -4.0F, 15.0F, 0.5236F, 0.0F, 0.0F));
        tail.addOrReplaceChild("switchTail", CubeListBuilder.create()
            .texOffs(96, 41).addBox(-2.5F, 0.0F, -2.0F, 5.0F, 13.0F, 5.0F)
            .texOffs(52, 101).addBox(-1.5F, 12.0F, -1.0F, 3.0F, 4.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, -0.36652F, 0.0F, 0.0F));
        PartDefinition neck = horse.addOrReplaceChild("neck", CubeListBuilder.create()
            .texOffs(164, 0).addBox(-4.0F, -15.0F, -5.0F, 8.0F, 17.0F, 10.0F)
            .texOffs(200, 0).addBox(-2.0F, -18.0F, 4.0F, 4.0F, 19.0F, 4.0F)
            .texOffs(116, 41).addBox(-1.0F, -17.0F, 7.0F, 2.0F, 15.0F, 3.0F)
            .texOffs(100, 77).addBox(-4.5F, -14.0F, -5.5F, 9.0F, 3.0F, 9.0F)
            .texOffs(100, 77).addBox(-4.5F, -10.0F, -5.73F, 9.0F, 3.0F, 9.0F)
            .texOffs(100, 77).addBox(-4.5F, -6.0F, -5.96F, 9.0F, 3.0F, 9.0F),
            PartPose.offsetAndRotation(0.0F, -4.0F, -10.0F, 0.55851F, 0.0F, 0.0F));
        PartDefinition poll = neck.addOrReplaceChild("poll", CubeListBuilder.create()
            .texOffs(0, 41).addBox(-4.06F, -5.0F, -8.0F, 8.0F, 10.0F, 10.0F)
            .texOffs(94, 61).addBox(-3.0F, -3.15F, -15.0F, 6.0F, 7.0F, 8.0F)
            .texOffs(232, 77).addBox(-3.5F, -3.5F, -16.0F, 7.0F, 7.0F, 4.0F)
            .texOffs(142, 61).addBox(-4.5F, -5.5F, -9.0F, 9.0F, 4.0F, 10.0F)
            .texOffs(98, 90).addBox(-1.5F, -5.2F, -14.2F, 3.0F, 3.0F, 7.0F)
            .texOffs(0, 90).addBox(-4.0F, -4.0F, -12.0F, 8.0F, 9.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, -14.0F, -1.0F, -0.03491F, 0.0F, 0.0F));
        poll.addOrReplaceChild("earR", CubeListBuilder.create()
            .texOffs(228, 90).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F),
            PartPose.offsetAndRotation(-2.0F, -5.0F, 0.0F, -0.41888F, 0.0F, -0.24435F));
        poll.addOrReplaceChild("eyeR", CubeListBuilder.create()
            .texOffs(114, 101).addBox(-1.0F, -0.74F, -2.12F, 2.0F, 2.0F, 4.0F)
            .texOffs(126, 101).addBox(-1.2F, -0.1F, -1.15F, 2.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(-4.0F, -0.8F, -7.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition frontR = horse.addOrReplaceChild("frontR", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-2.5F, -5.0F, -3.2F, 5.0F, 13.0F, 7.0F)
            .texOffs(118, 90).addBox(-2.45F, 6.0F, -2.5F, 5.0F, 5.0F, 5.0F),
            PartPose.offsetAndRotation(-5.16F, 2.0F, -11.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition frontRShin = frontR.addOrReplaceChild("frontRShin", CubeListBuilder.create()
            .texOffs(0, 77).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F)
            .texOffs(134, 101).addBox(-2.0F, 7.0F, -2.0F, 4.0F, 2.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        frontRShin.addOrReplaceChild("frontRFoot", CubeListBuilder.create()
            .texOffs(198, 90).addBox(-2.5F, -0.1F, -3.5F, 5.0F, 3.0F, 6.0F),
            PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition hindR = horse.addOrReplaceChild("hindR", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-2.5F, -5.0F, -3.2F, 5.0F, 13.0F, 7.0F)
            .texOffs(118, 90).addBox(-2.45F, 6.0F, -2.5F, 5.0F, 5.0F, 5.0F),
            PartPose.offsetAndRotation(-5.16F, 2.0F, 12.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition hindRShin = hindR.addOrReplaceChild("hindRShin", CubeListBuilder.create()
            .texOffs(0, 77).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F)
            .texOffs(134, 101).addBox(-2.0F, 7.0F, -2.0F, 4.0F, 2.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        hindRShin.addOrReplaceChild("hindRFoot", CubeListBuilder.create()
            .texOffs(198, 90).addBox(-2.5F, -0.1F, -3.5F, 5.0F, 3.0F, 6.0F),
            PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        poll.addOrReplaceChild("earL", CubeListBuilder.create()
            .texOffs(228, 90).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F),
            PartPose.offsetAndRotation(2.0F, -5.0F, 0.0F, -0.41888F, 0.0F, 0.24435F));
        poll.addOrReplaceChild("eyeL", CubeListBuilder.create()
            .texOffs(114, 101).addBox(-1.0F, -0.74F, -2.12F, 2.0F, 2.0F, 4.0F)
            .texOffs(126, 101).addBox(-1.2F, -0.1F, -1.15F, 2.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(4.0F, -0.8F, -7.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition frontL = horse.addOrReplaceChild("frontL", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-2.5F, -5.0F, -3.2F, 5.0F, 13.0F, 7.0F)
            .texOffs(118, 90).addBox(-2.45F, 6.0F, -2.5F, 5.0F, 5.0F, 5.0F),
            PartPose.offsetAndRotation(5.16F, 2.0F, -11.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition frontLShin = frontL.addOrReplaceChild("frontLShin", CubeListBuilder.create()
            .texOffs(0, 77).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F)
            .texOffs(134, 101).addBox(-2.0F, 7.0F, -2.0F, 4.0F, 2.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        frontLShin.addOrReplaceChild("frontLFoot", CubeListBuilder.create()
            .texOffs(198, 90).addBox(-2.5F, -0.1F, -3.5F, 5.0F, 3.0F, 6.0F),
            PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition hindL = horse.addOrReplaceChild("hindL", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-2.5F, -5.0F, -3.2F, 5.0F, 13.0F, 7.0F)
            .texOffs(118, 90).addBox(-2.45F, 6.0F, -2.5F, 5.0F, 5.0F, 5.0F),
            PartPose.offsetAndRotation(5.16F, 2.0F, 12.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition hindLShin = hindL.addOrReplaceChild("hindLShin", CubeListBuilder.create()
            .texOffs(0, 77).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F)
            .texOffs(134, 101).addBox(-2.0F, 7.0F, -2.0F, 4.0F, 2.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        hindLShin.addOrReplaceChild("hindLFoot", CubeListBuilder.create()
            .texOffs(198, 90).addBox(-2.5F, -0.1F, -3.5F, 5.0F, 3.0F, 6.0F),
            PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        // The saddle carries the rider. He can counter the pitch and slide free on death.
        PartDefinition rider = horse.addOrReplaceChild("rider", CubeListBuilder.create()
            .texOffs(12, 77).addBox(-5.5F, -4.0F, -4.0F, 11.0F, 5.0F, 8.0F),
            PartPose.offsetAndRotation(0.0F, -9.0F, 1.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition thighR = rider.addOrReplaceChild("thighR", CubeListBuilder.create()
            .texOffs(122, 61).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 10.0F, 5.0F),
            PartPose.offsetAndRotation(-5.0F, -1.0F, 0.0F, -0.61087F, 0.0F, 0.40143F));
        thighR.addOrReplaceChild("bootR", CubeListBuilder.create()
            .texOffs(180, 61).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F)
            .texOffs(236, 90).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 4.0F, 4.0F)
            .texOffs(138, 90).addBox(-2.5F, 8.0F, -5.15F, 5.0F, 3.0F, 7.0F),
            PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.76794F, 0.0F, -0.36652F));
        PartDefinition thighL = rider.addOrReplaceChild("thighL", CubeListBuilder.create()
            .texOffs(122, 61).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 10.0F, 5.0F),
            PartPose.offsetAndRotation(5.0F, -1.0F, 0.0F, -0.61087F, 0.0F, -0.40143F));
        thighL.addOrReplaceChild("bootL", CubeListBuilder.create()
            .texOffs(180, 61).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F)
            .texOffs(236, 90).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 4.0F, 4.0F)
            .texOffs(138, 90).addBox(-2.5F, 8.0F, -5.15F, 5.0F, 3.0F, 7.0F),
            PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.76794F, 0.0F, 0.36652F));
        PartDefinition chest = rider.addOrReplaceChild("chest", CubeListBuilder.create()
            .texOffs(216, 0).addBox(-5.0F, -14.0F, -3.5F, 10.0F, 14.0F, 7.0F)
            .texOffs(20, 90).addBox(-5.5F, -13.0F, -4.6F, 11.0F, 3.0F, 8.0F)
            .texOffs(20, 90).addBox(-5.5F, -9.0F, -4.29F, 11.0F, 3.0F, 8.0F)
            .texOffs(20, 90).addBox(-5.5F, -5.0F, -3.98F, 11.0F, 3.0F, 8.0F)
            .texOffs(136, 77).addBox(-1.0F, -13.5F, -5.0F, 2.0F, 10.0F, 2.0F)
            .texOffs(50, 77).addBox(-6.0F, -16.0F, -4.0F, 12.0F, 4.0F, 9.0F),
            PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition cape = chest.addOrReplaceChild("cape", CubeListBuilder.create()
            .texOffs(218, 41).addBox(-6.12F, 0.15F, 0.0F, 12.0F, 14.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, -14.0F, 4.0F, 0.43633F, 0.0F, 0.0F));
        cape.addOrReplaceChild("hem", CubeListBuilder.create()
            .texOffs(144, 77).addBox(-6.1F, 0.0F, -1.0F, 12.0F, 10.0F, 2.0F)
            .texOffs(150, 101).addBox(-5.0F, 9.0F, -0.9F, 4.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 13.0F, 1.0F, 0.55851F, 0.0F, 0.0F));
        PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(60, 41).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 10.0F, 9.0F)
            .texOffs(172, 77).addBox(-5.0F, -7.0F, -5.5F, 10.0F, 6.0F, 6.0F)
            .texOffs(58, 90).addBox(-5.5F, -8.0F, -6.0F, 11.0F, 2.0F, 9.0F)
            .texOffs(220, 90).addBox(-1.0F, -6.5F, -6.15F, 2.0F, 7.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, -15.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("crest", CubeListBuilder.create()
            .texOffs(0, 61).addBox(-1.5F, -5.0F, -3.0F, 3.0F, 6.0F, 10.0F)
            .texOffs(162, 90).addBox(-1.0F, -4.0F, 6.0F, 2.0F, 4.0F, 6.0F),
            PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, -0.41888F, 0.0F, 0.0F));
        rider.addOrReplaceChild("armR", CubeListBuilder.create()
            .texOffs(196, 61).addBox(-2.06F, -1.0F, -2.0F, 4.0F, 10.0F, 4.0F)
            .texOffs(204, 77).addBox(-3.5F, -2.5F, -3.5F, 7.0F, 5.0F, 7.0F)
            .texOffs(0, 101).addBox(-3.0F, 2.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offsetAndRotation(-7.0F, -14.0F, 0.0F, 0.24998F, 0.0F, 0.54042F));
        rider.addOrReplaceChild("forearmR", CubeListBuilder.create()
            .texOffs(180, 61).addBox(-1.93F, -1.0F, -2.0F, 4.0F, 10.0F, 4.0F)
            .texOffs(64, 101).addBox(-2.5F, 5.0F, -2.5F, 5.0F, 2.0F, 5.0F),
            PartPose.offsetAndRotation(-10.98803F, -7.35328F, 1.97907F, -1.13828F, 0.28068F, 0.0F));

        // Grip supplies yaw, fistR supplies roll. The blade edges run along local Z.
        PartDefinition grip = rider.addOrReplaceChild("grip", CubeListBuilder.create(),
            PartPose.offsetAndRotation(-13.0F, -4.0F, -5.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition fistR = grip.addOrReplaceChild("fistR", CubeListBuilder.create()
            .texOffs(178, 90).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8203F));
        rider.addOrReplaceChild("armL", CubeListBuilder.create()
            .texOffs(196, 61).addBox(-2.06F, -1.0F, -2.0F, 4.0F, 10.0F, 4.0F)
            .texOffs(204, 77).addBox(-3.5F, -2.5F, -3.5F, 7.0F, 5.0F, 7.0F)
            .texOffs(0, 101).addBox(-3.0F, 2.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offsetAndRotation(7.0F, -14.0F, -0.0F, -0.34434F, -0.44407F, 0.0F));
        rider.addOrReplaceChild("forearmL", CubeListBuilder.create()
            .texOffs(180, 61).addBox(-1.93F, -1.0F, -2.0F, 4.0F, 10.0F, 4.0F)
            .texOffs(64, 101).addBox(-2.5F, 5.0F, -2.5F, 5.0F, 2.0F, 5.0F),
            PartPose.offsetAndRotation(8.16023F, -6.46961F, -2.43868F, -1.2381F, 0.0F, 0.97341F));
        PartDefinition fistL = rider.addOrReplaceChild("fistL", CubeListBuilder.create()
            .texOffs(178, 90).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F),
            PartPose.offsetAndRotation(6.0F, -5.0F, -10.0F, 0.0F, 0.0F, 0.0F));
        fistL.addOrReplaceChild("index", CubeListBuilder.create()
            .texOffs(126, 101).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(-1.0F, -0.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        fistR.addOrReplaceChild("sword", CubeListBuilder.create()
            .texOffs(92, 77).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 11.0F, 2.0F)
            .texOffs(162, 101).addBox(-1.58F, -8.0F, -1.62F, 3.0F, 3.0F, 3.0F)
            .texOffs(26, 61).addBox(-1.43F, 3.0F, -7.0F, 3.0F, 2.0F, 14.0F)
            .texOffs(24, 101).addBox(-2.0F, 3.3F, -2.0F, 4.0F, 4.0F, 4.0F)
            .texOffs(84, 0).addBox(-1.0F, 5.0F, -3.0F, 2.0F, 34.0F, 6.0F)
            .texOffs(40, 101).addBox(-0.95F, 39.0F, -2.0F, 2.0F, 4.0F, 4.0F)
            .texOffs(174, 101).addBox(-0.95F, 43.0F, -1.0F, 2.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
