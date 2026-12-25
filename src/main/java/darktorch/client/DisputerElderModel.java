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
            .texOffs(78, 0).addBox(-7.5F, -14.0F, -4.5F, 15.0F, 8.0F, 9.0F)
            .texOffs(118, 21).addBox(-7.0F, -15.0F, -5.0F, 14.0F, 2.0F, 10.0F)
            .texOffs(28, 45).addBox(-3.0F, -13.0F, -6.0F, 6.0F, 6.0F, 2.0F)
            .texOffs(28, 45).addBox(-3.0F, -13.0F, 4.0F, 6.0F, 6.0F, 2.0F)
            .texOffs(72, 21).addBox(-7.0F, -4.0F, -4.5F, 14.0F, 3.0F, 9.0F)
            .texOffs(212, 45).addBox(-2.0F, -5.15F, -5.4F, 4.0F, 4.0F, 1.0F)
            .texOffs(54, 34).addBox(-3.0F, -16.0F, -3.0F, 6.0F, 3.0F, 6.0F),
            PartPose.offsetAndRotation(0F, 5.0F, 0F, 0.0873F, 0F, 0F));

        root.addOrReplaceChild("tabard", CubeListBuilder.create()
            .texOffs(166, 21).addBox(-3.0F, 0F, -0.5F, 6.0F, 11.0F, 1.0F)
            .texOffs(26, 53).addBox(-2.0F, 10.0F, -0.68F, 4.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(0F, 3.0F, -5.0F, -0.2269F, 0F, 0F));

        PartDefinition mantle = body.addOrReplaceChild("mantle", CubeListBuilder.create()
            .texOffs(44, 45).addBox(-7.0F, -0.14F, -1.0F, 14.0F, 6.0F, 2.0F, new CubeDeformation(-0.04F))
            .texOffs(116, 45).addBox(-5.0F, -0.06F, 0.62F, 2.0F, 6.0F, 1.0F, new CubeDeformation(-0.04F))
            .texOffs(116, 45).addBox(3.0F, -0.06F, 0.62F, 2.0F, 6.0F, 1.0F, new CubeDeformation(-0.04F)),
            PartPose.offsetAndRotation(0F, -13.0F, 5.65F, 0.1222F, 0F, 0F));

        PartDefinition drape = mantle.addOrReplaceChild("drape", CubeListBuilder.create()
            .texOffs(44, 45).addBox(-7.0F, -0.14F, -1.0F, 14.0F, 6.0F, 2.0F, new CubeDeformation(-0.08F))
            .texOffs(116, 45).addBox(-5.0F, -0.06F, 0.62F, 2.0F, 6.0F, 1.0F, new CubeDeformation(-0.08F))
            .texOffs(116, 45).addBox(3.0F, -0.06F, 0.62F, 2.0F, 6.0F, 1.0F, new CubeDeformation(-0.08F)),
            PartPose.offsetAndRotation(0F, 5.12F, 0F, -0.0646F, 0F, 0F));

        PartDefinition folds = drape.addOrReplaceChild("folds", CubeListBuilder.create()
            .texOffs(44, 45).addBox(-7.0F, -0.14F, -1.0F, 14.0F, 6.0F, 2.0F, new CubeDeformation(-0.12F))
            .texOffs(116, 45).addBox(-5.0F, -0.06F, 0.62F, 2.0F, 6.0F, 1.0F, new CubeDeformation(-0.12F))
            .texOffs(116, 45).addBox(3.0F, -0.06F, 0.62F, 2.0F, 6.0F, 1.0F, new CubeDeformation(-0.12F)),
            PartPose.offsetAndRotation(0F, 5.12F, 0F, -0.0454F, 0F, 0F));

        folds.addOrReplaceChild("hem", CubeListBuilder.create()
            .texOffs(146, 34).addBox(-7.0F, -0.14F, -1.0F, 14.0F, 6.0F, 2.0F, new CubeDeformation(-0.16F))
            .texOffs(116, 45).addBox(-5.0F, -0.06F, 0.62F, 2.0F, 6.0F, 1.0F, new CubeDeformation(-0.16F))
            .texOffs(116, 45).addBox(3.0F, -0.06F, 0.62F, 2.0F, 6.0F, 1.0F, new CubeDeformation(-0.16F)),
            PartPose.offsetAndRotation(0F, 5.12F, 0F, -0.075F, 0F, 0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(126, 0).addBox(-4.5F, -9.0F, -4.0F, 9.0F, 9.0F, 8.0F)
            .texOffs(202, 34).addBox(-3.5F, -9.7F, -2.15F, 7.0F, 2.0F, 6.0F)
            .texOffs(204, 45).addBox(-1.0F, -5.0F, -5.45F, 2.0F, 3.0F, 2.0F)
            .texOffs(8, 53).addBox(0.3F, -5.9F, -5.0F, 4.0F, 1.0F, 2.0F)
            .texOffs(30, 21).addBox(3.4F, -5.0F, -1.82F, 2.0F, 7.0F, 6.0F)
            .texOffs(20, 53).addBox(3.5F, -1.0F, -2.3F, 2.0F, 2.0F, 1.0F)
            .texOffs(8, 53).addBox(-4.3F, -5.9F, -5.0F, 4.0F, 1.0F, 2.0F)
            .texOffs(30, 21).addBox(-5.4F, -5.0F, -1.82F, 2.0F, 7.0F, 6.0F)
            .texOffs(20, 53).addBox(-5.5F, -1.0F, -2.3F, 2.0F, 2.0F, 1.0F)
            .texOffs(96, 45).addBox(-2.5F, -10.05F, -1.5F, 5.0F, 2.0F, 5.0F)
            .texOffs(34, 34).addBox(-4.0F, -8.7F, 3.0F, 8.0F, 8.0F, 2.0F)
            .texOffs(0, 53).addBox(-3.7F, -9.55F, -2.85F, 2.0F, 2.0F, 2.0F)
            .texOffs(0, 53).addBox(1.55F, -9.42F, -2.9F, 2.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(0F, -15.0F, -0.5F, -0.1222F, 0F, 0F));

        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(160, 0).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 11.0F, 5.0F)
            .texOffs(224, 0).addBox(-3.5F, -3.0F, -4.0F, 7.0F, 6.0F, 8.0F)
            .texOffs(0, 34).addBox(-4.0F, 2.0F, -4.5F, 8.0F, 2.0F, 9.0F)
            .texOffs(228, 34).addBox(-2.4F, -4.0F, -3.0F, 6.0F, 2.0F, 6.0F)
            .texOffs(18, 45).addBox(3.1F, -1.9F, -2.0F, 1.0F, 4.0F, 4.0F),
            PartPose.offsetAndRotation(10.0F, -5.9581F, -0.9587F, -0.8212F, 0.25F, 0.2264F));

        root.addOrReplaceChild("left_bracer", CubeListBuilder.create()
            .texOffs(188, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 10.0F, 4.0F)
            .texOffs(214, 21).addBox(-2.5F, 1.0F, -2.5F, 5.0F, 6.0F, 5.0F)
            .texOffs(178, 34).addBox(-3.0F, 6.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offsetAndRotation(6.9354F, -0.159F, -7.5568F, -1.0738F, 0.4534F, 0.2333F));

        root.addOrReplaceChild("left_hand", CubeListBuilder.create()
            .texOffs(108, 34).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F)
            .texOffs(138, 45).addBox(-3.0F, -1.0F, -2.65F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(2.4251F, 3.3289F, -14.9086F, -0.4363F, 0F, -0.8203F));

        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(38, 0).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 11.0F, 6.0F)
            .texOffs(46, 21).addBox(-2.4F, 0F, -3.5F, 6.0F, 6.0F, 7.0F)
            .texOffs(78, 34).addBox(-2.9F, 5.08F, -4.0F, 7.0F, 1.0F, 8.0F),
            PartPose.offsetAndRotation(3.8F, 5.0F, 0F, -0.4619F, 0F, 0F));

        root.addOrReplaceChild("left_shin", CubeListBuilder.create()
            .texOffs(204, 0).addBox(-2.5F, 0F, -2.5F, 5.0F, 9.0F, 5.0F)
            .texOffs(0, 45).addBox(-3.0F, -2.1F, -2.66F, 6.0F, 5.0F, 3.0F, new CubeDeformation(0.06F))
            .texOffs(212, 45).addBox(-2.0F, -1.95F, -3.2F, 4.0F, 4.0F, 1.0F)
            .texOffs(178, 34).addBox(-3.0F, 6.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offsetAndRotation(3.8F, 13.0569F, -4.0107F, 0.1125F, 0F, 0F));

        root.addOrReplaceChild("left_foot", CubeListBuilder.create()
            .texOffs(0, 21).addBox(-3.0F, -2.0F, -6.0F, 6.0F, 4.0F, 9.0F)
            .texOffs(180, 21).addBox(-3.5F, 1.06F, -6.5F, 7.0F, 1.0F, 10.0F),
            PartPose.offsetAndRotation(4.3F, 22.0F, -3.0F, 0F, -0.1222F, 0F));

        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(160, 0).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 11.0F, 5.0F)
            .texOffs(224, 0).addBox(-3.5F, -3.0F, -4.0F, 7.0F, 6.0F, 8.0F)
            .texOffs(0, 34).addBox(-4.0F, 2.0F, -4.5F, 8.0F, 2.0F, 9.0F)
            .texOffs(228, 34).addBox(-3.6F, -4.0F, -3.0F, 6.0F, 2.0F, 6.0F)
            .texOffs(18, 45).addBox(-4.1F, -1.9F, -2.0F, 1.0F, 4.0F, 4.0F),
            PartPose.offsetAndRotation(-10.0F, -5.9581F, -0.9587F, -0.6867F, -0.2609F, -0.3048F));

        root.addOrReplaceChild("right_bracer", CubeListBuilder.create()
            .texOffs(188, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 10.0F, 4.0F)
            .texOffs(214, 21).addBox(-2.5F, 1.0F, -2.5F, 5.0F, 6.0F, 5.0F)
            .texOffs(178, 34).addBox(-3.0F, 6.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offsetAndRotation(-6.5072F, 0.2393F, -6.4716F, -1.4825F, -0.7401F, -0.0596F));

        root.addOrReplaceChild("right_hand", CubeListBuilder.create()
            .texOffs(108, 34).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F)
            .texOffs(138, 45).addBox(1.0F, -1.0F, -2.65F, 2.0F, 2.0F, 3.0F),
            PartPose.offsetAndRotation(-0.4251F, 0.6711F, -13.0914F, -0.4363F, 0F, -0.8203F));

        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(38, 0).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 11.0F, 6.0F)
            .texOffs(46, 21).addBox(-3.6F, 0F, -3.5F, 6.0F, 6.0F, 7.0F)
            .texOffs(78, 34).addBox(-4.1F, 5.08F, -4.0F, 7.0F, 1.0F, 8.0F),
            PartPose.offsetAndRotation(-3.8F, 5.0F, 0F, -0.1125F, 0F, 0F));

        root.addOrReplaceChild("right_shin", CubeListBuilder.create()
            .texOffs(204, 0).addBox(-2.5F, 0F, -2.5F, 5.0F, 9.0F, 5.0F)
            .texOffs(0, 45).addBox(-3.0F, -2.1F, -2.66F, 6.0F, 5.0F, 3.0F, new CubeDeformation(0.06F))
            .texOffs(212, 45).addBox(-2.0F, -1.95F, -3.2F, 4.0F, 4.0F, 1.0F)
            .texOffs(178, 34).addBox(-3.0F, 6.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offsetAndRotation(-3.8F, 13.9431F, -1.0107F, 0.4619F, 0F, 0F));

        root.addOrReplaceChild("right_foot", CubeListBuilder.create()
            .texOffs(0, 21).addBox(-3.0F, -2.0F, -6.0F, 6.0F, 4.0F, 9.0F)
            .texOffs(180, 21).addBox(-3.5F, 1.06F, -6.5F, 7.0F, 1.0F, 10.0F),
            PartPose.offsetAndRotation(-4.3F, 22.0F, 3.0F, 0F, 0.1222F, 0F));

        PartDefinition sword = root.addOrReplaceChild("sword", CubeListBuilder.create()
            .texOffs(180, 0).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 14.0F, 2.0F)
            .texOffs(122, 45).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 3.0F, 4.0F),
            PartPose.offsetAndRotation(1.0F, 2.0F, -14.0F, -0.4363F, 0F, -0.8203F));

        // Apart from the grip, so that he can turn it in his hands and lead with the edge.
        sword.addOrReplaceChild("blade", CubeListBuilder.create()
            .texOffs(170, 45).addBox(-7.0F, 5.0F, -1.5F, 14.0F, 2.0F, 3.0F)
            .texOffs(128, 34).addBox(-2.5F, 4.0F, -2.0F, 5.0F, 5.0F, 4.0F)
            .texOffs(0, 60).addBox(-3.0F, 7.0F, -1.0F, 6.0F, 24.0F, 2.0F)
            .texOffs(240, 45).addBox(-2.0F, 31.0F, -1.0F, 4.0F, 2.0F, 2.0F)
            .texOffs(232, 45).addBox(-1.0F, 33.0F, -1.0F, 2.0F, 2.0F, 2.0F)
            .texOffs(162, 45).addBox(-6.85F, 6.0F, -1.0F, 2.0F, 3.0F, 2.0F)
            .texOffs(162, 45).addBox(4.85F, 6.0F, -1.0F, 2.0F, 3.0F, 2.0F),
            PartPose.ZERO);

        head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(76, 45).addBox(-3.5F, -0.1F, -2.1F, 7.0F, 4.0F, 3.0F)
            .texOffs(148, 45).addBox(-2.5F, 3.0F, -2.0F, 5.0F, 3.0F, 2.0F)
            .texOffs(222, 45).addBox(-1.5F, 5.0F, -1.85F, 3.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(0F, -2.0F, -3.0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
