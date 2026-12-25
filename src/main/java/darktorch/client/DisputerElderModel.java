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

public class DisputerElderModel extends EntityModel<LivingEntityRenderState> {
    public DisputerElderModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-6.0F, -13.8F, -3.5F, 12.0F, 14.0F, 7.0F)
            .texOffs(110, 0).addBox(-7.5F, -14.0F, -4.5F, 15.0F, 8.0F, 9.0F)
            .texOffs(148, 21).addBox(-7.0F, -15.0F, -5.0F, 14.0F, 2.0F, 10.0F)
            .texOffs(0, 46).addBox(-3.0F, -13.0F, -6.0F, 6.0F, 6.0F, 2.0F)
            .texOffs(0, 46).addBox(-3.0F, -13.0F, 4.0F, 6.0F, 6.0F, 2.0F)
            .texOffs(102, 21).addBox(-7.0F, -4.0F, -4.5F, 14.0F, 3.0F, 9.0F)
            .texOffs(156, 46).addBox(-2.0F, -5.15F, -5.4F, 4.0F, 4.0F, 1.0F)
            .texOffs(54, 35).addBox(-3.0F, -16.0F, -3.0F, 6.0F, 3.0F, 6.0F),
            PartPose.offsetAndRotation(0F, 5.0F, 0F, 0.0873F, 0F, 0F));

        root.addOrReplaceChild("tabard", CubeListBuilder.create()
            .texOffs(196, 21).addBox(-3.0F, 0F, -0.5F, 6.0F, 11.0F, 1.0F)
            .texOffs(214, 46).addBox(-2.0F, 10.0F, -0.68F, 4.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(0F, 3.0F, -5.0F, -0.2269F, 0F, 0F));

        body.addOrReplaceChild("mantle", CubeListBuilder.create()
            .texOffs(38, 0).addBox(-7.0F, 0F, -1.0F, 14.0F, 18.0F, 2.0F)
            .texOffs(52, 46).addBox(-6.0F, 17.0F, -1.5F, 12.0F, 4.0F, 3.0F),
            PartPose.offsetAndRotation(0F, -13.0F, 5.6F, 0.2443F, 0F, 0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(158, 0).addBox(-4.5F, -9.0F, -4.0F, 9.0F, 9.0F, 8.0F)
            .texOffs(128, 35).addBox(-4.0F, -10.0F, -3.1F, 8.0F, 2.0F, 7.0F)
            .texOffs(148, 46).addBox(-1.0F, -5.0F, -5.45F, 2.0F, 3.0F, 2.0F)
            .texOffs(196, 46).addBox(0.3F, -5.9F, -5.0F, 4.0F, 1.0F, 2.0F)
            .texOffs(60, 21).addBox(3.4F, -5.0F, -1.82F, 2.0F, 7.0F, 6.0F)
            .texOffs(208, 46).addBox(3.5F, -1.0F, -2.3F, 2.0F, 2.0F, 1.0F)
            .texOffs(196, 46).addBox(-4.3F, -5.9F, -5.0F, 4.0F, 1.0F, 2.0F)
            .texOffs(60, 21).addBox(-5.4F, -5.0F, -1.82F, 2.0F, 7.0F, 6.0F)
            .texOffs(208, 46).addBox(-5.5F, -1.0F, -2.3F, 2.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(0F, -15.0F, -0.5F, -0.1222F, 0F, 0F));

        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(192, 0).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 11.0F, 5.0F)
            .texOffs(0, 21).addBox(-3.5F, -3.0F, -4.0F, 7.0F, 6.0F, 8.0F)
            .texOffs(210, 21).addBox(-4.0F, 2.0F, -4.5F, 8.0F, 2.0F, 9.0F)
            .texOffs(200, 35).addBox(-2.4F, -4.0F, -3.0F, 6.0F, 2.0F, 6.0F)
            .texOffs(242, 35).addBox(3.1F, -1.9F, -2.0F, 1.0F, 4.0F, 4.0F),
            PartPose.offsetAndRotation(10.0F, -5.9581F, -0.9587F, -0.8212F, 0.25F, 0.2264F));

        root.addOrReplaceChild("left_bracer", CubeListBuilder.create()
            .texOffs(220, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 10.0F, 4.0F)
            .texOffs(0, 35).addBox(-2.5F, 1.0F, -2.5F, 5.0F, 6.0F, 5.0F)
            .texOffs(176, 35).addBox(-3.0F, 6.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offsetAndRotation(6.9354F, -0.159F, -7.5568F, -1.0738F, 0.4534F, 0.2333F));

        root.addOrReplaceChild("left_hand", CubeListBuilder.create()
            .texOffs(78, 35).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F)
            .texOffs(82, 46).addBox(-3.0F, -1.0F, -2.65F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(2.4251F, 3.3289F, -14.9086F, -0.4363F, 0F, -0.8203F));

        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(70, 0).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 11.0F, 6.0F)
            .texOffs(76, 21).addBox(-2.4F, 0F, -3.5F, 6.0F, 6.0F, 7.0F)
            .texOffs(98, 35).addBox(-2.9F, 5.08F, -4.0F, 7.0F, 1.0F, 8.0F),
            PartPose.offsetAndRotation(3.8F, 5.0F, 0F, -0.4619F, 0F, 0F));

        root.addOrReplaceChild("left_shin", CubeListBuilder.create()
            .texOffs(236, 0).addBox(-2.5F, 0F, -2.5F, 5.0F, 9.0F, 5.0F)
            .texOffs(224, 35).addBox(-3.0F, -2.1F, -2.66F, 6.0F, 5.0F, 3.0F, new CubeDeformation(0.06F))
            .texOffs(156, 46).addBox(-2.0F, -1.95F, -3.2F, 4.0F, 4.0F, 1.0F)
            .texOffs(176, 35).addBox(-3.0F, 6.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offsetAndRotation(3.8F, 13.0569F, -4.0107F, 0.1125F, 0F, 0F));

        root.addOrReplaceChild("left_foot", CubeListBuilder.create()
            .texOffs(30, 21).addBox(-3.0F, -2.0F, -6.0F, 6.0F, 4.0F, 9.0F)
            .texOffs(20, 35).addBox(-3.5F, 1.06F, -6.5F, 7.0F, 1.0F, 10.0F),
            PartPose.offsetAndRotation(4.3F, 22.0F, -3.0F, 0F, -0.1222F, 0F));

        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(192, 0).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 11.0F, 5.0F)
            .texOffs(0, 21).addBox(-3.5F, -3.0F, -4.0F, 7.0F, 6.0F, 8.0F)
            .texOffs(210, 21).addBox(-4.0F, 2.0F, -4.5F, 8.0F, 2.0F, 9.0F)
            .texOffs(200, 35).addBox(-3.6F, -4.0F, -3.0F, 6.0F, 2.0F, 6.0F)
            .texOffs(242, 35).addBox(-4.1F, -1.9F, -2.0F, 1.0F, 4.0F, 4.0F),
            PartPose.offsetAndRotation(-10.0F, -5.9581F, -0.9587F, -0.6867F, -0.2609F, -0.3048F));

        root.addOrReplaceChild("right_bracer", CubeListBuilder.create()
            .texOffs(220, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 10.0F, 4.0F)
            .texOffs(0, 35).addBox(-2.5F, 1.0F, -2.5F, 5.0F, 6.0F, 5.0F)
            .texOffs(176, 35).addBox(-3.0F, 6.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offsetAndRotation(-6.5072F, 0.2393F, -6.4716F, -1.4825F, -0.7401F, -0.0596F));

        root.addOrReplaceChild("right_hand", CubeListBuilder.create()
            .texOffs(78, 35).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F)
            .texOffs(82, 46).addBox(1.0F, -1.0F, -2.65F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(-0.4251F, 0.6711F, -13.0914F, -0.4363F, 0F, -0.8203F));

        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(70, 0).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 11.0F, 6.0F)
            .texOffs(76, 21).addBox(-3.6F, 0F, -3.5F, 6.0F, 6.0F, 7.0F)
            .texOffs(98, 35).addBox(-4.1F, 5.08F, -4.0F, 7.0F, 1.0F, 8.0F),
            PartPose.offsetAndRotation(-3.8F, 5.0F, 0F, -0.1125F, 0F, 0F));

        root.addOrReplaceChild("right_shin", CubeListBuilder.create()
            .texOffs(236, 0).addBox(-2.5F, 0F, -2.5F, 5.0F, 9.0F, 5.0F)
            .texOffs(224, 35).addBox(-3.0F, -2.1F, -2.66F, 6.0F, 5.0F, 3.0F, new CubeDeformation(0.06F))
            .texOffs(156, 46).addBox(-2.0F, -1.95F, -3.2F, 4.0F, 4.0F, 1.0F)
            .texOffs(176, 35).addBox(-3.0F, 6.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offsetAndRotation(-3.8F, 13.9431F, -1.0107F, 0.4619F, 0F, 0F));

        root.addOrReplaceChild("right_foot", CubeListBuilder.create()
            .texOffs(30, 21).addBox(-3.0F, -2.0F, -6.0F, 6.0F, 4.0F, 9.0F)
            .texOffs(20, 35).addBox(-3.5F, 1.06F, -6.5F, 7.0F, 1.0F, 10.0F),
            PartPose.offsetAndRotation(-4.3F, 22.0F, 3.0F, 0F, 0.1222F, 0F));

        root.addOrReplaceChild("sword", CubeListBuilder.create()
            .texOffs(212, 0).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 14.0F, 2.0F)
            .texOffs(36, 46).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 3.0F, 4.0F)
            .texOffs(114, 46).addBox(-7.0F, 5.0F, -1.5F, 14.0F, 2.0F, 3.0F)
            .texOffs(158, 35).addBox(-2.5F, 4.0F, -2.0F, 5.0F, 5.0F, 4.0F)
            .texOffs(94, 0).addBox(-3.0F, 7.0F, -1.0F, 6.0F, 15.0F, 2.0F)
            .texOffs(184, 46).addBox(-2.0F, 22.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(176, 46).addBox(-1.0F, 24.0F, -1.0F, 2.0F, 2.0F, 2.0F)
            .texOffs(106, 46).addBox(-6.85F, 6.0F, -1.0F, 2.0F, 3.0F, 2.0F)
            .texOffs(106, 46).addBox(4.85F, 6.0F, -1.0F, 2.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(1.0F, 2.0F, -14.0F, -0.4363F, 0F, -0.8203F));

        head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(16, 46).addBox(-3.5F, -0.1F, -2.1F, 7.0F, 4.0F, 3.0F)
            .texOffs(92, 46).addBox(-2.5F, 3.0F, -2.0F, 5.0F, 3.0F, 2.0F)
            .texOffs(166, 46).addBox(-1.5F, 5.0F, -1.85F, 3.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(0F, -2.0F, -3.0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
