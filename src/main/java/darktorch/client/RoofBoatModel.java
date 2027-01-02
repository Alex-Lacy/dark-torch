package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class RoofBoatModel extends EntityModel<LivingEntityRenderState> {
    public RoofBoatModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition hull = root.addOrReplaceChild("hull", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-8F, -2F, -18F, 16F, 2F, 36F)
            .texOffs(0, 38).addBox(-5F, 2F, 4F, 10F, 1F, 8F),
            PartPose.offsetAndRotation(0F, 17.8F, 0F, 0F, 0F, 0F));

        PartDefinition port = hull.addOrReplaceChild("port", CubeListBuilder.create(),
            PartPose.offsetAndRotation(-8F, -1F, 0F, 0F, 0F, -0.20944F));

        hull.addOrReplaceChild("portBow", CubeListBuilder.create()
            .texOffs(68, 0).addBox(-1F, -9F, -8F, 2F, 9F, 8F)
            .texOffs(14, 23).addBox(-1.45F, -10F, -8F, 3F, 1F, 8F),
            PartPose.offsetAndRotation(-8.7F, -1F, -15F, 0F, -0.453786F, -0.174533F));

        hull.addOrReplaceChild("portStern", CubeListBuilder.create()
            .texOffs(68, 0).addBox(-1F, -9F, 0F, 2F, 9F, 8F)
            .texOffs(14, 23).addBox(-1.45F, -10F, 0F, 3F, 1F, 8F),
            PartPose.offsetAndRotation(-8.7F, -1F, 15F, 0F, 0.453786F, -0.174533F));

        PartDefinition starboard = hull.addOrReplaceChild("starboard", CubeListBuilder.create(),
            PartPose.offsetAndRotation(8F, -1F, 0F, 0F, 0F, 0.20944F));

        hull.addOrReplaceChild("starboardBow", CubeListBuilder.create()
            .texOffs(68, 0).addBox(-1F, -9F, -8F, 2F, 9F, 8F)
            .texOffs(14, 23).addBox(-1.45F, -10F, -8F, 3F, 1F, 8F),
            PartPose.offsetAndRotation(8.7F, -1F, -15F, 0F, 0.453786F, 0.174533F));

        hull.addOrReplaceChild("starboardStern", CubeListBuilder.create()
            .texOffs(68, 0).addBox(-1F, -9F, 0F, 2F, 9F, 8F)
            .texOffs(14, 23).addBox(-1.45F, -10F, 0F, 3F, 1F, 8F),
            PartPose.offsetAndRotation(8.7F, -1F, 15F, 0F, -0.453786F, 0.174533F));

        hull.addOrReplaceChild("thwarts", CubeListBuilder.create()
            .texOffs(28, 38).addBox(-9F, -6F, -9F, 18F, 2F, 5F)
            .texOffs(28, 38).addBox(-9F, -6F, 5F, 18F, 2F, 5F)
            .texOffs(58, 46).addBox(-5.5F, -2.1F, -22F, 11F, 2F, 4F)
            .texOffs(68, 22).addBox(-6F, -10F, -21.95F, 12F, 9F, 2F)
            .texOffs(58, 46).addBox(-5.5F, -2.1F, 18F, 11F, 2F, 4F)
            .texOffs(68, 22).addBox(-6F, -10F, 19.95F, 12F, 9F, 2F)
            .texOffs(68, 39).addBox(-6.5F, -10.2F, -22F, 13F, 1F, 6F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        hull.addOrReplaceChild("nest", CubeListBuilder.create()
            .texOffs(30, 45).addBox(-4F, -1F, -3F, 8F, 1F, 6F)
            .texOffs(0, 32).addBox(-4F, -3F, -3.5F, 8F, 2F, 2F)
            .texOffs(0, 32).addBox(-4F, -3F, 1.5F, 8F, 2F, 2F)
            .texOffs(93, 4).addBox(-4.5F, -2.8F, -1.5F, 2F, 2F, 3F)
            .texOffs(93, 4).addBox(2.5F, -2.8F, -1.5F, 2F, 2F, 3F)
            .texOffs(68, 0).addBox(-2F, -3.4F, -1F, 2F, 3F, 2F)
            .texOffs(68, 0).addBox(0.4F, -3.1F, -0.6F, 2F, 3F, 2F),
            PartPose.offsetAndRotation(0F, -10.2F, -19F, 0F, 0.15708F, 0F));

        PartDefinition oar = hull.addOrReplaceChild("oar", CubeListBuilder.create()
            .texOffs(116, 0).addBox(-1.5F, -1.5F, -19F, 3F, 3F, 3F)
            .texOffs(78, 7).addBox(-0.5F, -2.5F, 11F, 1F, 5F, 10F)
            .texOffs(116, 6).addBox(-1.5F, -1.5F, -2F, 4F, 3F, 2F),
            PartPose.offsetAndRotation(-11.6F, -8F, 1F, -0.20944F, -0.10472F, 0F));

        PartDefinition knot = hull.addOrReplaceChild("knot", CubeListBuilder.create()
            .texOffs(80, 0).addBox(-2F, -1F, -2F, 4F, 3F, 4F),
            PartPose.offsetAndRotation(-4F, -10F, -22.5F, 0F, 0F, 0F));

        PartDefinition line = knot.addOrReplaceChild("line", CubeListBuilder.create()
            .texOffs(22, 0).addBox(-1F, 0F, -1F, 2F, 10F, 2F),
            PartPose.offsetAndRotation(0F, 1F, -1.45F, -0.15708F, 0F, -0.802851F));

        line.addOrReplaceChild("strand0", CubeListBuilder.create()
            .texOffs(80, 0).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
            PartPose.offsetAndRotation(-0.5F, 10F, 0F, 0F, 0F, -0.418879F));

        line.addOrReplaceChild("strand1", CubeListBuilder.create()
            .texOffs(30, 0).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
            PartPose.offsetAndRotation(0.5F, 10F, 0.1F, 0F, 0F, 0.261799F));

        hull.addOrReplaceChild("hullPlank1", CubeListBuilder.create()
            .texOffs(104, 0).addBox(0F, 0F, 0F, 4F, 36F, 2F),
            PartPose.offsetAndRotation(-2F, 2F, -18F, 1.5707964F, 0F, 0F));

        port.addOrReplaceChild("portPlank0", CubeListBuilder.create()
            .texOffs(108, 30).addBox(0F, 0F, 0F, 2F, 30F, 8F),
            PartPose.offsetAndRotation(-1F, 0F, -15F, 1.5707964F, 0F, 0F));

        port.addOrReplaceChild("portPlank1", CubeListBuilder.create()
            .texOffs(0, 0).addBox(0F, 0F, 0F, 3F, 30F, 1F),
            PartPose.offsetAndRotation(-1.5F, -8F, -15F, 1.5707964F, 0F, 0F));

        port.addOrReplaceChild("portPlank2", CubeListBuilder.create()
            .texOffs(16, 0).addBox(0F, 0F, 0F, 2F, 29F, 1F),
            PartPose.offsetAndRotation(-1.15F, -2F, -14.5F, 1.5707964F, 0F, 0F));

        starboard.addOrReplaceChild("starboardPlank0", CubeListBuilder.create()
            .texOffs(108, 30).addBox(0F, 0F, 0F, 2F, 30F, 8F),
            PartPose.offsetAndRotation(-1F, 0F, -15F, 1.5707964F, 0F, 0F));

        starboard.addOrReplaceChild("starboardPlank1", CubeListBuilder.create()
            .texOffs(0, 0).addBox(0F, 0F, 0F, 3F, 30F, 1F),
            PartPose.offsetAndRotation(-1.5F, -8F, -15F, 1.5707964F, 0F, 0F));

        starboard.addOrReplaceChild("starboardPlank2", CubeListBuilder.create()
            .texOffs(16, 0).addBox(0F, 0F, 0F, 2F, 29F, 1F),
            PartPose.offsetAndRotation(-0.85F, -2F, -14.5F, 1.5707964F, 0F, 0F));

        oar.addOrReplaceChild("oarPlank0", CubeListBuilder.create()
            .texOffs(8, 0).addBox(0F, 0F, 0F, 2F, 29F, 2F),
            PartPose.offsetAndRotation(-1F, 1F, -18F, 1.5707964F, 0F, 0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
