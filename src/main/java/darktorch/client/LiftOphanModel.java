package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LiftOphanModel extends EntityModel<LivingEntityRenderState> {
    public LiftOphanModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition ophan = mesh.getRoot().addOrReplaceChild("ophan", CubeListBuilder.create(),
                PartPose.offset(0, 12, 0));
        PartDefinition wheel = ophan.addOrReplaceChild("wheel", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 24; i++) {
            PartDefinition ray = wheel.addOrReplaceChild("ray" + i, CubeListBuilder.create(),
                    PartPose.rotation(0, i * 0.2617994F, 0));
            int band = 0;
            if (i < 9) band = 12;
            if (i < 5) band = 24;
            CubeListBuilder link = CubeListBuilder.create()
                    .texOffs(0, band).addBox(-8.5F, -1.5F, -2.5F, 17, 3, 5)
                    .texOffs(48, band).addBox(-2.5F, -2, -3.5F, 5, 4, 7);
            if (i < 7 && i != 3) {
                link.texOffs(76, 0).addBox(-7.5F, -3.1F, 5, 15, 2, 3)
                        .texOffs(76, 8).addBox(-1.5F, -2.7F, 3, 3, 3, 3);
            }
            PartDefinition rim = ray.addOrReplaceChild("rim" + i, link, PartPose.offset(0, 0, -69));
            if (i % 6 == 3) hand(rim, i);
            if (i % 6 == 0) {
                ray.addOrReplaceChild("thread" + i, CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-1, -1, -25, 2, 2, 50)
                        .texOffs(112, 40).addBox(-2, -2, 13, 4, 4, 7)
                        .texOffs(112, 54).addBox(-1.5F, -1.5F, 7, 3, 3, 3),
                        PartPose.offset(0, 0, -41.5F));
            }
            if (i % 2 == 0) {
                ray.addOrReplaceChild("socket" + i, CubeListBuilder.create()
                        .texOffs(112, 65).addBox(-3.5F, -2.5F, -1.5F, 7, 5, 3),
                        PartPose.offset(0, 0, -15));
            }
        }
        PartDefinition eye = ophan.addOrReplaceChild("eye", CubeListBuilder.create()
                .texOffs(0, 100).addBox(-8.5F, -3, -8.5F, 17, 6, 17)
                .texOffs(72, 100).addBox(-7.5F, -5, -7.5F, 15, 2, 15)
                .texOffs(136, 100).addBox(-6.5F, 3, -6.5F, 13, 3, 13)
                .texOffs(196, 100).addBox(-4.5F, 6, -4.5F, 9, 2, 9), PartPose.ZERO);
        eye.addOrReplaceChild("iris", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-5.5F, -1, -5.5F, 11, 1, 11),
                PartPose.offset(0, -5, 0));
        return LayerDefinition.create(mesh, 256, 256);
    }

    // The wrists hang from every sixth clasp. Local +Z points in toward the eye.
    private static void hand(PartDefinition rim, int i) {
        rim.addOrReplaceChild("cuff" + i, CubeListBuilder.create()
                .texOffs(120, 0).addBox(-3.5F, -2.5F, 2, 7, 5, 7), PartPose.ZERO);
        PartDefinition palm = rim.addOrReplaceChild("palm" + i, CubeListBuilder.create()
                .texOffs(152, 0).addBox(-5.5F, -1.5F, 0, 11, 3, 9),
                PartPose.offsetAndRotation(0, 0, 8, -1.49F, 0, 0));
        palm.addOrReplaceChild("thumb" + i, CubeListBuilder.create()
                .texOffs(200, 0).addBox(-1.5F, -1, 0, 3, 2, 7),
                PartPose.offsetAndRotation(5, -0.7F, 3, 0.35F, 0.47F, 0));
        PartDefinition fingers = palm.addOrReplaceChild("fingers" + i, CubeListBuilder.create(),
                PartPose.offset(0, 0, 8.8F));
        for (int j = 0; j < 4; j++) {
            int length = 5;
            if (j == 0) length = 3;
            if (j == 2) length = 6;
            float x = -4.5F + j * 3;
            fingers.addOrReplaceChild("digit" + i + "_" + j, CubeListBuilder.create()
                    .texOffs(152, 16 + j * 10).addBox(-1, -1, 0, 2, 2, length),
                    PartPose.offset(x, 0, 0));
            fingers.addOrReplaceChild("tip" + i + "_" + j, CubeListBuilder.create()
                    .texOffs(176, 16).addBox(-1, -1, 0, 2, 2, 4),
                    PartPose.offsetAndRotation(x, 0, length - 0.2F, 0.16F, 0, 0));
        }
    }
}
