package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ConcordancerModel extends EntityModel<LivingEntityRenderState> {
    public ConcordancerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition robe = body.addOrReplaceChild("robe", CubeListBuilder.create()
            .texOffs(42, 0).addBox(-6.0F, -1.0F, -4.0F, 12.0F, 10.0F, 9.0F)
            .texOffs(0, 34).addBox(-7.0F, 8.0F, -5.0F, 14.0F, 7.0F, 11.0F)
            .texOffs(60, 34).addBox(-8.0F, 14.0F, -6.0F, 16.0F, 4.0F, 13.0F)
            .texOffs(50, 34).addBox(-2.0F, 0.0F, -6.1F, 4.0F, 17.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition shoe_right = body.addOrReplaceChild("shoe_right", CubeListBuilder.create()
            .texOffs(84, 52).addBox(-2.0F, 1.0F, -6.6F, 4.0F, 3.0F, 9.0F),
            PartPose.offsetAndRotation(-4.0F, 15.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition tail_right = robe.addOrReplaceChild("tail_right", CubeListBuilder.create()
            .texOffs(118, 34).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 16.0F, 1.0F),
            PartPose.offsetAndRotation(-5.0F, 0.0F, 5.0F, 0.10472F, 0.0F, 0.12217F));

        PartDefinition shoe_left = body.addOrReplaceChild("shoe_left", CubeListBuilder.create()
            .texOffs(84, 52).addBox(-2.0F, 1.0F, -6.6F, 4.0F, 3.0F, 9.0F),
            PartPose.offsetAndRotation(4.0F, 15.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition tail_left = robe.addOrReplaceChild("tail_left", CubeListBuilder.create()
            .texOffs(118, 34).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 16.0F, 1.0F),
            PartPose.offsetAndRotation(5.0F, 0.0F, 5.0F, 0.10472F, 0.0F, -0.12217F));

        PartDefinition chest = body.addOrReplaceChild("chest", CubeListBuilder.create()
            .texOffs(4, 0).addBox(-5.0F, -14.0F, -5.0F, 10.0F, 17.0F, 9.0F)
            .texOffs(84, 0).addBox(-7.0F, -16.0F, -6.0F, 14.0F, 7.0F, 12.0F)
            .texOffs(136, 0).addBox(-8.0F, -17.0F, -7.0F, 16.0F, 5.0F, 14.0F)
            .texOffs(180, 34).addBox(-6.1F, 0.1F, -5.5F, 12.0F, 3.0F, 11.0F)
            .texOffs(230, 65).addBox(-1.5F, 0.2F, -6.0F, 3.0F, 3.0F, 1.0F)
            .texOffs(226, 34).addBox(-2.0F, -13.0F, -6.2F, 4.0F, 13.0F, 1.0F)
            .texOffs(0, 75).addBox(-1.0F, -13.0F, -7.4F, 2.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition book = body.addOrReplaceChild("book", CubeListBuilder.create()
            .texOffs(110, 52).addBox(-3.0F, 0.0F, -1.0F, 6.0F, 8.0F, 3.0F)
            .texOffs(130, 65).addBox(-2.8F, 0.3F, -1.3F, 5.0F, 7.0F, 1.0F),
            PartPose.offsetAndRotation(4.0F, 0.0F, -6.0F, -0.29671F, -0.31416F, -0.15708F));

        PartDefinition bookmark = book.addOrReplaceChild("bookmark", CubeListBuilder.create()
            .texOffs(142, 65).addBox(-2.0F, -5.0F, -0.5F, 4.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 0.3F, 0.1F, 0.2618F, 0.0F, 0.08727F));

        PartDefinition cover = book.addOrReplaceChild("cover", CubeListBuilder.create()
            .texOffs(78, 65).addBox(0.0F, 0.0F, 0.0F, 6.0F, 8.0F, 1.0F)
            .texOffs(0, 75).addBox(4.2F, 3.0F, -0.4F, 2.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(-3.0F, 0.1F, -2.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition neck = chest.addOrReplaceChild("neck", CubeListBuilder.create()
            .texOffs(0, 52).addBox(-4.1F, -5.0F, -3.2F, 8.0F, 6.0F, 7.0F)
            .texOffs(128, 52).addBox(-5.0F, -4.0F, -1.3F, 10.0F, 4.0F, 7.0F),
            PartPose.offsetAndRotation(0.0F, -15.0F, -3.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(128, 34).addBox(-4.0F, -6.0F, -5.0F, 8.0F, 9.0F, 8.0F)
            .texOffs(204, 52).addBox(-4.5F, -6.4F, -3.0F, 9.0F, 3.0F, 7.0F)
            .texOffs(0, 65).addBox(-4.4F, -4.0F, 2.4F, 9.0F, 8.0F, 2.0F)
            .texOffs(174, 65).addBox(-1.0F, -2.0F, -7.0F, 2.0F, 4.0F, 2.0F)
            .texOffs(238, 65).addBox(-0.5F, 1.0F, -7.4F, 1.0F, 2.0F, 2.0F)
            .texOffs(30, 52).addBox(-5.2F, -4.5F, -3.6F, 2.0F, 9.0F, 4.0F)
            .texOffs(224, 65).addBox(-5.5F, -2.0F, -2.0F, 1.0F, 3.0F, 2.0F)
            .texOffs(30, 52).addBox(3.2F, -4.5F, -3.6F, 2.0F, 9.0F, 4.0F)
            .texOffs(224, 65).addBox(4.5F, -2.0F, -2.0F, 1.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, -3.0F, -4.0F, 0.20944F, 0.0F, 0.0F));

        PartDefinition brow1 = head.addOrReplaceChild("brow1", CubeListBuilder.create()
            .texOffs(6, 75).addBox(-2.0F, -0.7F, -1.1F, 4.0F, 1.0F, 2.0F),
            PartPose.offsetAndRotation(-2.2F, -3.0F, -5.0F, 0.0F, 0.0F, 0.20944F));

        PartDefinition whisker1 = head.addOrReplaceChild("whisker1", CubeListBuilder.create()
            .texOffs(152, 65).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 5.0F, 2.0F)
            .texOffs(182, 65).addBox(-1.0F, 4.0F, -0.6F, 2.0F, 5.0F, 1.0F),
            PartPose.offsetAndRotation(-2.0F, 2.0F, -4.8F, -0.33161F, 0.0F, 0.24435F));

        PartDefinition brow3 = head.addOrReplaceChild("brow3", CubeListBuilder.create()
            .texOffs(6, 75).addBox(-2.0F, -0.7F, -1.0F, 4.0F, 1.0F, 2.0F),
            PartPose.offsetAndRotation(2.2F, -3.0F, -5.0F, 0.0F, 0.0F, -0.20944F));

        PartDefinition whisker3 = head.addOrReplaceChild("whisker3", CubeListBuilder.create()
            .texOffs(152, 65).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 5.0F, 2.0F)
            .texOffs(182, 65).addBox(-1.0F, 4.0F, -0.6F, 2.0F, 5.0F, 1.0F),
            PartPose.offsetAndRotation(2.0F, 2.0F, -4.8F, -0.33161F, 0.0F, -0.24435F));

        PartDefinition beard = head.addOrReplaceChild("beard", CubeListBuilder.create()
            .texOffs(92, 65).addBox(-3.0F, 0.0F, -1.4F, 6.0F, 6.0F, 3.0F)
            .texOffs(110, 65).addBox(-2.0F, 4.0F, -1.0F, 4.0F, 7.0F, 2.0F)
            .texOffs(22, 65).addBox(-1.5F, 5.0F, -1.6F, 3.0F, 9.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 2.0F, -4.0F, -0.22689F, 0.0F, 0.0F));

        PartDefinition arm_left = chest.addOrReplaceChild("arm_left", CubeListBuilder.create()
            .texOffs(160, 34).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 11.0F, 5.0F)
            .texOffs(162, 52).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 5.0F, 6.0F)
            .texOffs(0, 75).addBox(-1.0F, 2.0F, -3.3F, 2.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(8.0F, -13.0F, -2.0F, -0.61087F, 0.0F, -0.20944F));

        PartDefinition fore_left = arm_left.addOrReplaceChild("fore_left", CubeListBuilder.create()
            .texOffs(42, 52).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 9.0F, 4.0F)
            .texOffs(30, 65).addBox(-3.0F, 5.0F, -3.0F, 6.0F, 4.0F, 6.0F)
            .texOffs(188, 65).addBox(-2.0F, 8.0F, -1.9F, 4.0F, 2.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, -1.13446F, 0.0F, 0.0F));

        PartDefinition hand_left = fore_left.addOrReplaceChild("hand_left", CubeListBuilder.create()
            .texOffs(162, 65).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 4.0F, 3.0F)
            .texOffs(238, 65).addBox(-2.1F, -1.0F, -1.8F, 1.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 1.74533F, 0.0F, 0.20944F));

        PartDefinition arm_right = chest.addOrReplaceChild("arm_right", CubeListBuilder.create()
            .texOffs(160, 34).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 11.0F, 5.0F)
            .texOffs(162, 52).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 5.0F, 6.0F)
            .texOffs(0, 75).addBox(-1.0F, 2.0F, -3.3F, 2.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(-8.0F, -13.0F, -2.0F, -0.43633F, 0.0F, 0.20944F));

        PartDefinition fore_right = arm_right.addOrReplaceChild("fore_right", CubeListBuilder.create()
            .texOffs(42, 52).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 9.0F, 4.0F)
            .texOffs(30, 65).addBox(-3.0F, 5.0F, -3.0F, 6.0F, 4.0F, 6.0F)
            .texOffs(188, 65).addBox(-2.0F, 8.0F, -1.9F, 4.0F, 2.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, -0.87266F, 0.0F, 0.0F));

        PartDefinition hand_right = fore_right.addOrReplaceChild("hand_right", CubeListBuilder.create()
            .texOffs(162, 65).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 4.0F, 3.0F)
            .texOffs(238, 65).addBox(1.1F, -1.0F, -1.8F, 1.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 2.00713F, 0.0F, 0.0F));

        PartDefinition glass = hand_left.addOrReplaceChild("glass", CubeListBuilder.create()
            .texOffs(54, 65).addBox(-0.5F, 4.0F, -0.5F, 1.0F, 9.0F, 1.0F)
            .texOffs(244, 65).addBox(-1.0F, 10.5F, -1.0F, 2.0F, 2.0F, 2.0F)
            .texOffs(58, 52).addBox(-5.5F, -5.5F, -1.0F, 11.0F, 11.0F, 2.0F)
            .texOffs(58, 65).addBox(-4.5F, -4.5F, -1.2F, 9.0F, 9.0F, 1.0F)
            .texOffs(0, 75).addBox(-1.0F, -6.4F, -0.5F, 2.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition iris = glass.addOrReplaceChild("iris", CubeListBuilder.create()
            .texOffs(204, 65).addBox(-2.5F, -2.5F, -0.1F, 5.0F, 5.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -1.3F, 0.0F, 0.0F, 0.0F));

        PartDefinition quill = hand_right.addOrReplaceChild("quill", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-0.5F, -23.0F, -0.5F, 1.0F, 33.0F, 1.0F)
            .texOffs(216, 65).addBox(-1.0F, -23.15F, -1.0F, 2.0F, 4.0F, 2.0F)
            .texOffs(122, 65).addBox(-0.5F, -29.0F, -1.5F, 1.0F, 6.0F, 3.0F)
            .texOffs(18, 75).addBox(-0.5F, -31.0F, -0.5F, 1.0F, 2.0F, 1.0F)
            .texOffs(244, 65).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 2.0F, 2.0F)
            .texOffs(244, 65).addBox(-1.0F, 3.0F, -1.0F, 2.0F, 2.0F, 2.0F)
            .texOffs(196, 0).addBox(-0.55F, 5.0F, -3.0F, 1.0F, 13.0F, 6.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition page = body.addOrReplaceChild("page", CubeListBuilder.create()
            .texOffs(186, 52).addBox(-4.0F, -5.0F, -0.5F, 8.0F, 10.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, -12.0F, -17.0F, 0.0F, 0.0F, 0.0F).scaled(0.01F));

        PartDefinition leaf = body.addOrReplaceChild("leaf", CubeListBuilder.create()
            .texOffs(186, 52).addBox(-4.0F, -5.0F, -0.5F, 8.0F, 10.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, -12.0F, -18.0F, 0.0F, 0.0F, 0.0F).scaled(0.01F));

        PartDefinition scrap = body.addOrReplaceChild("scrap", CubeListBuilder.create()
            .texOffs(186, 52).addBox(-4.0F, -5.0F, -0.5F, 8.0F, 10.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, -12.0F, -19.0F, 0.0F, 0.0F, 0.0F).scaled(0.01F));

        return LayerDefinition.create(mesh, 256, 128);
    }
}
